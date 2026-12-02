# C#

Read SysML v2 and KerML models from C# (.NET 8). Every metaclass of the specification is a C#
interface, so `is` and casts follow the specification's generalizations, and every property and
operation keeps its specification name: `ownedFeature`, `qualifiedName`, `effectiveName()`.

A model is read through one of three backends, with the same interfaces over all of them:

- **the OpenMBEE SysML Toolkit** reads your `.sysml` and `.kerml` files, resolves names and
  computes derived properties, through the binding library (a native library, called with P/Invoke);
- **the SysML v2 Pilot Implementation** reads them too, in a Java process, and computes every
  value with its own code;
- **a payload** is a model exported as full-form interchange JSON by any SysML v2 tool, read in
  plain C#.

## Install

.NET 8 or newer. Download from the release:

- `OpenMBEE.SysML.0.3.0.nupkg`, and add it to your project from the folder that holds it:
  `dotnet add package OpenMBEE.SysML --version 0.3.0 --source <that folder>`. It carries the
  binding library for Windows x64, Linux x64, and macOS on Apple silicon and on
  Intel, and .NET puts the one for your platform beside your program. It also carries the standard
  library models.

## First: the standard library

Most models refer to the KerML and SysML standard library: `ScalarValues::Real`, `ISQ::mass`, and
implicitly `Parts::parts` and the like. Get it once, at the start of your program, in the form your
backend reads:

```csharp
var libraryDir = StandardLibrary.Directory();   // the library's models the package carries, for the SysML Toolkit
var libraryJson = StandardLibrary.Json();       // the library as JSON, for payloads
```

- `StandardLibrary.Directory()` copies the models out of the package into your user cache on its
  first call (a session reads a directory).
- `StandardLibrary.Json()` downloads the JSON (about 11 MB) from this version's GitHub release on its
  first call, checks it against the SHA-256 GitHub states for the file, and keeps it in your user
  cache (`SYSML_CACHE_DIR` moves it); later calls, from any SDK language, read the cache. Nothing is
  downloaded unless you call it.
- Without access to GitHub, download `sysml_library-0.3.0.zip` from the release, unpack it, and set
  `SYSML_LIBRARY_JSON` to the `sysml.library.full.json` it holds. Its `sysml.library/` directory is
  the same models the package carries.
- The library is under the Eclipse Public License 2.0: see the LICENSE and NOTICE beside it.

## Read a model through the SysML Toolkit

Copy this into `Program.cs`, and put in your file names:

<!-- test: toolkit -->
```csharp
using OpenMBEE.SysML;
using SpecType = OpenMBEE.SysML.Type;     // the metaclass Type, beside System.Type

using var toolkit = ToolkitBackend.Open(ToolkitBackend.DefaultLibrary,   // the package's binding library, or SYSMLV2_ABI's
    new[] { "model.sysml" },     // your model: one or more .sysml / .kerml files
    null,                        // or in-memory sources: file name to text
    StandardLibrary.Directory());   // the standard library
var model = new Model(toolkit);

// ... your code here ...
```

- `ToolkitBackend.Open("a.sysml", "b.sysml")` opens files without the standard library,
  `ToolkitBackend.OpenSources(new Dictionary<string, string> { ["model.sysml"] = text })` text you
  hold in memory.
- To use another build of the binding library, point the environment variable `SYSMLV2_ABI` at
  it, or name it in code: `new ToolkitBackend.Library(path)` in place of
  `ToolkitBackend.DefaultLibrary`.
- Without the standard library the model loads faster, but its references into it do not resolve,
  and reading one throws `UnresolvedReferenceException`.

## Read a model from a JSON export

A payload is the full-form interchange JSON of a model: one array of elements, each an object with
its `@id`, its `@type` and its properties. The SysML Toolkit writes one with
`sysmlv2 convert model.sysml --to full-json --lib sysml.library > model.json`, and so can other SysML
v2 tools. Its references into the standard library resolve against the library JSON:

<!-- test: payload -->
```csharp
using OpenMBEE.SysML;
using SpecType = OpenMBEE.SysML.Type;     // the metaclass Type, beside System.Type

var library = PayloadLibrary.FromJson(File.ReadAllText(StandardLibrary.Json()));   // the standard library; read once, share it
var model = Model.FromFullJson(File.ReadAllText("model.json"), library);             // your export

// ... your code here ...
```

A payload answers with what its writer wrote and nothing else. Operations need the SysML Toolkit:
on a payload they throw `NotImplementedInToolkitException`.

The snippets assume the project's implicit usings (`System`, `System.IO`, `System.Linq`, ...), which
`dotnet new console` turns on.

## Read a model through the Pilot Implementation

The SysML v2 Pilot Implementation is the open-source implementation developed alongside the
specifications. It runs in a Java process the SDK starts and needs a Java 21 or newer runtime
(`JAVA_HOME`, or `java` on the path):

```csharp
using OpenMBEE.SysML;

using var pilot = PilotBackend.Open(new[] { "model.sysml" });    // your .sysml / .kerml files
var model = new Model(pilot);

// ... your code here ...
```

- The first use downloads the Pilot (about 130 MB) into your user cache, checked against its pinned
  SHA-256; later uses, from any SDK language, find it there. `SYSML_PILOT_HOME` names a Pilot you
  already have instead: a directory with the Pilot's jar and its `sysml.library`. The Pilot is
  under the Eclipse Public License 2.0; the SDK does not carry it.
- Opening takes seconds even for a small model: the Pilot loads its standard library (it always
  reads with its own) and adds the implied relationships, which `Elaborate = false` skips.
- The Pilot answers rather than refuses, with its own reading of the specification: where it and
  the SysML Toolkit differ, each is one implementation's answer. A failure inside the Pilot, an
  operation it does not have, or a Pilot that cannot be found or started raises `BackendException`.
- Text in memory: `PilotBackend.OpenSources(new Dictionary<string, string> { ["model.sysml"] = text })`.
  Options: `new PilotOptions { Heap = "8g", Elaborate = false }` (a large model needs a larger Java
  heap; 4 GB by default).

## Find and read elements

The snippets below go where `// ... your code here ...` is, with either backend. They read the
example model [`examples/vehicle.sysml`](../vehicle.sysml); put in your own qualified names.

<!-- test: queries -->
```csharp
// An element by its qualified name (null when there is none), cast to its metaclass.
var vehicle = (PartDefinition)model.Resolve("Vehicles::Vehicle")!;
Console.WriteLine($"{vehicle.qualifiedName} is a {vehicle.MetaclassName}");     // Vehicles::Vehicle is a PartDefinition

// The top-level packages.
foreach (var root in model.Roots())
    foreach (var member in ((Namespace)root).ownedMember) Console.WriteLine($"top level: {member.qualifiedName}");

// Every element of a metaclass, its subclasses included.
foreach (var part in model.ElementsOfType<PartUsage>())
    Console.WriteLine($"part: {part.qualifiedName ?? "(unnamed)"} {part.MetaclassName}");

// Properties keep their specification names. A list property is an IReadOnlyList, a single one an
// element, a string, a bool?, a long?, a double? or null.
Console.WriteLine($"{vehicle.declaredName} {vehicle.isAbstract} {string.Join("; ", vehicle.documentation.Select(doc => doc.body?.Trim()))}");
foreach (var feature in vehicle.ownedFeature) Console.WriteLine($"  feature: {feature.declaredName} {feature.MetaclassName}");

// The interfaces form the specification's generalization hierarchy.
Console.WriteLine($"{vehicle is Definition} {vehicle is SpecType} {model.Resolve("Vehicles::myCar") is Usage}");
```

## When the SysML Toolkit does not answer

The SysML Toolkit answers a property only where it can derive it completely. Where it cannot yet,
reading the property throws `NotImplementedInToolkitException` with the SysML Toolkit's reason,
instead of returning a value that might be wrong; nothing is silently empty. Catch it where your
code can go on.

The relationships a derived property is computed from are part of the model, and the SysML Toolkit
answers them: a feature's types are the `type` of its `ownedTyping` relationships, a definition's
supertypes the `superclassifier` of its `ownedSubclassification`s, what a feature subsets the
`subsettedFeature` of its `ownedSubsetting`s.

<!-- test: queries -->
```csharp
var wheels = (PartUsage)model.Resolve("Vehicles::Vehicle::wheels")!;
IEnumerable<SpecType> types;
try
{
    types = wheels.type.ToList();                                   // derived: the SysML Toolkit may refuse it
}
catch (NotImplementedInToolkitException refusal)
{
    Console.WriteLine($"not answered: {refusal.Message}");
    types = wheels.ownedTyping.Select(typing => typing.type!);      // what the model states
}
Console.WriteLine($"wheels: {string.Join(", ", types.Select(t => t.qualifiedName))}");   // Vehicles::Wheel

var sports = (PartDefinition)model.Resolve("Vehicles::SportsCar")!;
Console.WriteLine($"SportsCar specializes {string.Join(", ", sports.ownedSubclassification.Select(s => s.superclassifier!.qualifiedName))}");
try
{
    Console.WriteLine($"SportsCar inherits {string.Join(", ", sports.inheritedFeature.Where(f => f.isLibraryElement != true).Select(f => f.declaredName))}");
}
catch (NotImplementedInToolkitException refusal)
{
    Console.WriteLine($"not answered: {refusal.Message}");
}
```

A reference that does not resolve throws `UnresolvedReferenceException`, a reference to an element
of the wrong metaclass (a model that breaks the metamodel, such as a specialization of a package)
`InvalidModelException`, and an element that is no longer there `GoneException`. All four derive
from `SdkException`.

## Convenience members

Beside the specification's members, the interfaces have `Find` members for what takes several
steps in the specification: the parts of a definition, with the inherited ones or without, a member
by name, the definitions a package owns, a value as a number. The SDK defines each one over the
specification's properties and operations, and the SysML Toolkit and the Pilot Implementation
answer them alike; a payload does not (`NotAnsweredException`). Your editor shows each member's
definition on hover.

<!-- test: queries toolkit -->
```csharp
// vehicle, sports and wheels are the elements found above.
var vehicles = (Namespace)model.Resolve("Vehicles")!;
string NameOf(IElement e) => e.name ?? e.MetaclassName;

// The features of one kind that a type owns: parts here; attributes, ports, actions, states and the
// other kinds alike. A connection is a part too; the exact list leaves the subkinds out.
Console.WriteLine(string.Join(", ", vehicle.FindParts().Select(NameOf)));        // wheels, engine, tank, ConnectionUsage
Console.WriteLine(string.Join(", ", vehicle.FindPartsExact().Select(NameOf)));   // wheels, engine, tank
Console.WriteLine(sports.FindPart("spoiler")!.qualifiedName);                    // Vehicles::SportsCar::spoiler

// The definitions a namespace owns, as a list, or by name (a dictionary).
Console.WriteLine(string.Join(", ", vehicles.FindPartDefs().Select(NameOf)));    // Wheel, Engine, FuelTank, Vehicle, SportsCar
Console.WriteLine(vehicles.FindPartDefsByName()["Engine"].qualifiedName);        // Vehicles::Engine

// A list carries the same members, asked of each element in turn: the ports of every part definition.
Console.WriteLine(string.Join(", ", vehicles.FindPartDefs().FindPorts().Select(p => p.qualifiedName)));
// Vehicles::Engine::fuelIn, Vehicles::FuelTank::fuelOut

// Types, multiplicities, values and documentation. A literal's value, and a bound, is a Literal: an
// integer, a real, a Boolean, a string, or unbounded (*); AsLong() and the like read it, and a
// switch over its cases tells them apart.
Console.WriteLine($"{string.Join(", ", wheels.FindDeclaredTypes().Select(NameOf))} "
    + $"{wheels.FindLowerBound()!.AsLong()} {wheels.FindUpperBound()!.AsLong()}");   // Wheel 4 4
var mass = (Feature)model.Resolve("Vehicles::myCar::mass")!;
long kilograms = mass.FindValue()!.FindLiteral<long>();                          // or FindLiteral().AsLong()
Console.WriteLine($"{kilograms} {mass.FindRedefinitionRoot()!.qualifiedName}");   // 1400 Vehicles::Vehicle::mass
Console.WriteLine(string.Join(" | ", vehicle.FindDocText().Select(text => text.Trim())));   // The general vehicle: four wheels, one engine, one tank.

// The inherited members too: Scope.Inherited, or Scope.All for both (Scope.Owned is the default).
try
{
    Console.WriteLine(string.Join(", ", sports.FindParts(Scope.All).Select(NameOf)));
    // spoiler, wheels, engine, tank, ConnectionUsage
}
catch (NotAnsweredException refusal)
{
    Console.WriteLine($"not answered: {refusal.Message}");   // where the backend cannot derive the inherited members
}
```

- Every list takes `scope`, `visibility` (`VisibilityFilter.Public`, `VisibilityFilter.Protected`
  for public and protected; `VisibilityFilter.Any` by default) and `libraries`: what the libraries
  contribute, `Libraries.User` by default (a user's library packages are kept, the standard
  library's types and packages left out), `Libraries.None` (the model's own elements only) or
  `Libraries.All`. `element.FindLibraryKind()` says which kind of library an element is in:
  `"none"`, `"user"`, or `"standard"`.
- A list of elements carries the members its elements have (extension methods on
  `IEnumerable<T>`), so calls chain.
- For each of 27 kinds of feature: `FindParts()`, `FindPart(name)`, `FindPartsSemantic()` (the
  features typed by a part definition, whatever their metaclass) and, for most, `FindPartsExact()`.
  On a namespace, for each kind of definition: `FindPartDefs()`, `FindPartDef(name)` and
  `FindPartDefsByName()`, and the usages it has through any membership, `FindMemberParts()`.
- One by one: the types and supertypes as written, what a feature subsets, redefines or references
  (`FindRedefinitionRoot()` follows its redefinitions to the first), values and literals, the bounds
  of a multiplicity, the parameters, inputs and outputs of a behavior, what an accept action or a
  transition accepts, applied metadata, documentation.
- Where a member's definition gives no answer, it throws `RefusedException`: `FindLiteral()` of an
  expression that is not a literal (`2 * x`, a value with a unit). Where the backend cannot answer
  something the member reads, it throws `NotAnsweredException`, naming what. Today the SysML Toolkit
  answers 465 of the members' 491 examples; it does not answer `type` on action, state, and other
  behavioral usages and on enumeration values (which the semantic lists of those kinds read), a
  metadata usage's `metaclass`, nor the member lists of a definition with a public import in its
  body.
- A member or definition list outside the owned scope is in the backend's order: the specification
  does not define the order of a namespace's memberships.
- Every member, with its definition, its signature in each language and its examples: the release's
  `sysml-sdk-reference-<version>.html`.

## Operations

The specification's operations are methods under their own names, with the specification's
parameter and result types (`effectiveName()`, `resolve`, `resolveGlobal`, `visibleMemberships`,
`supertypes`, `allSupertypes()`, `specializes`, `isCompatibleWith`, `directionOf`, `evaluate`, ...).
The SysML Toolkit evaluates every one of them, and answers a call only where its evidence for your
model is complete; otherwise the call throws `NotImplementedInToolkitException`, as a property read
does: catch the refusal where your code can go on. The backends' answers can differ:
`allSupertypes()` includes the type itself on the SysML Toolkit, as the specification says, and
leaves it out on the Pilot Implementation. One operation name is suffixed so it cannot collide with
a property: `instantiatedTypeOp()`.

<!-- test: queries toolkit -->
```csharp
Console.WriteLine(vehicle.effectiveName());                                          // Vehicle
var membership = ((Namespace)model.Resolve("Vehicles")!).resolve("Vehicle")!;       // Namespace::resolve
Console.WriteLine($"{membership.MetaclassName} {membership.memberElement!.qualifiedName}");
```

## Write a model out as JSON

The SysML Toolkit writes the model as full-form interchange JSON, with the inherited and imported
members filled in (`FullJson(false)` writes each element's own side only, as the command-line
tool does):

<!-- test: queries toolkit -->
```csharp
File.WriteAllText("model.full.json", toolkit.FullJson());
```

## Edit a model

The SysML Toolkit and the Pilot Implementation backends edit their model. An edit collects changes
and applies all of them or none: `Commit()` applies them, `Abort()` drops them, and the scoped form
`model.Edit(edit => ...)` commits when its block ends and aborts if it throws. Values are data,
never text: the backend writes its own notation, and spells each reference where it writes it.

<!-- test: queries toolkit -->
```csharp
// vehicle and sports are the elements found above.
var myCar = (PartUsage)model.Resolve("Vehicles::myCar")!;
var vehicleMass = (Feature)model.Resolve("Vehicles::Vehicle::mass")!;
var spoiler = (PartUsage)model.Resolve("Vehicles::SportsCar::spoiler")!;

var edit = model.Edit();                                    // one edit open per model at a time
edit.CreateValue(myCar, vehicleMass, 1500);                 // myCar's mass, which it redefines: 1500 now
spoiler.declaredName = "wing";                              // a setter goes into the model's open edit
var trim = edit.CreateMember<AttributeUsage>(sports, properties: new Dictionary<string, object?> { ["declaredName"] = "trim" });
edit.Remove(model.Resolve("Vehicles::Vehicle::tank")!, Cleanups.RemoveReferringMember);   // and its connection
var preview = edit.Check();                                 // what the commit will do; nothing changes yet
var report = edit.Commit();                                 // what the commit did

Console.WriteLine($"{myCar.FindAttribute("mass", Scope.All)!.FindValue()!.FindLiteral().AsLong()} {spoiler.declaredName}");   // 1500 wing
Console.WriteLine($"{trim.qualifiedName} {string.Join(", ", vehicle.FindParts().Select(p => p.name))}");
// Vehicles::SportsCar::trim wheels, engine
Console.WriteLine($"{report.Created.Count} created, {report.Removed.Count} removed, {report.Findings.Count} findings; "
    + $"the check foresaw {preview.Removed.Count} removed");

// The SysML Toolkit changed the model's text: apply its edits to your files, the last offset first
// (UTF-8 byte offsets into each file's text before the commit).
var bytes = File.ReadAllBytes("model.sysml");
foreach (var change in report.TextEdits.Where(t => t.File == "model.sysml").OrderByDescending(t => t.Start))
    bytes = bytes[..change.Start].Concat(System.Text.Encoding.UTF8.GetBytes(change.Text)).Concat(bytes[change.End..]).ToArray();
var edited = System.Text.Encoding.UTF8.GetString(bytes);   // File.WriteAllBytes("model.sysml", bytes) saves it
Console.WriteLine($"{edited.Contains("part wing;")} {edited.Contains("attribute trim;")}");   // True True

try
{
    model.Edit(_ => model.Resolve("ScalarValues::Real")!.declaredName = "Number");
}
catch (RefusedException refusal)                            // the standard library is not edited
{
    Console.WriteLine(refusal.Message);
}
```

- **Changes.** `edit.CreateValue(context, feature, value)` and `edit.ClearValue(context, feature)`
  set or clear a feature's value: its own in its owner, or, in a definition or usage that has the
  feature, the value of its member that redefines it (added when there is none). A value is an
  integer (`long`, `int`, any integral type), a real (`double`, `float`, or `decimal`, written
  exactly), a `bool`, a `string`, `null`, a `Quantity(number, unit)`, or a feature. Assigning a
  stored property (`declaredName`, `isAbstract`, a typing's `type`) inside an edit sets it;
  `edit.Set(element, "property", value)` does the same by name. `edit.NewOwnedRelationship<T>(owner,
  properties)` and `edit.NewOwnedRelatedElement<T>(relationship, properties)` create what an element
  owns; `edit.CreateMember<T>(namespace, properties: ...)` creates a member with its membership.
  `edit.Remove(element, cleanup)` removes an element with what it owns; the cleanup is called for
  each element that refers to a removed one: `Cleanups.RemoveReferrer` removes the referring
  relationship (`part car : Vehicle` becomes `part car`), `Cleanups.RemoveReferringMember` the
  member declaration that holds the reference. Without a cleanup, removing an element something
  refers to is refused at the commit.
- **On the elements.** Each change is also an extension method of the element it is called on
  (`myCar.CreateValue(vehicleMass, 1500)`, `vehicleMass.CreateValueIn(myCar, 1500)`,
  `sports.CreateMember<AttributeUsage>(...)`, `tank.Remove(...)`); like a setter, it goes into the
  model's open edit, or the one its `edit:` argument names. With no edit open it throws
  `NoOpenEditException`.
- **New elements are pending** until the commit: later changes in the same edit may use them, and
  reading one throws `PendingException`. After the commit, every element held before it is the same
  element, or throws `GoneException` when the commit removed it. Reads during an edit see the model
  as it was before it.
- **The report** (`edit.Check()`, or `edit.Commit()` and then `edit.Report`) gives the text edits
  (`TextEdits`: file, start, end, and text), the elements created (`Created`; none from `Check()`),
  the ids of the elements removed (`Removed`), the validation rules the changed model breaks that it
  did not break before (`Findings`: reported, not refused), and the references the commit moved
  (`Moved`: a redefinition that comes to redefine a new redefining member).
- **Refusals.** `RefusedException`: the edit contract does not allow the change, and the message
  says why. `NotAnsweredException`: the backend cannot make a change the contract allows (the SysML
  Toolkit writes text, and does not write everything yet; the message says what). A refused or not
  answered commit leaves the model unchanged and the edit open: `Abort()` it, or change it and
  commit again.
- **Libraries.** An edit changes the model's own elements only. `model.Edit(Libraries.User)` edits
  a user's library packages too, and `model.Edit(Libraries.All)` the standard library too (the
  scoped form takes it as its second argument).
- **The backends.** The SysML Toolkit writes the model's text (the report's text edits) and reads it
  back. The Pilot Implementation changes its model in memory: its report has no text edits, and
  nothing is written to your files.
- A payload model does not edit: `model.Edit()` throws `ReadOnlyException`.

## Next

- [Tutorial.cs](Tutorial.cs), a runnable walk through the example model with both backends:
  `dotnet run --project examples/csharp` (payload) or `-- --toolkit`.
- [../queries/](../queries/README.md): parametric queries over whole models (reachable states,
  bills of materials, connectivity, requirements), the same in every language.
- The names of every class and member are the specification's; see
  [Names](../../README.md#names) for the rules.
- [skills/sysml-sdk-csharp](../../skills/sysml-sdk-csharp/SKILL.md) teaches a coding agent the
  same.
