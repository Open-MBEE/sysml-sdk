# Java

Read SysML v2 and KerML models from Java. Every metaclass of the specification is a Java
interface, so `instanceof` follows the specification's generalizations. Properties are read through
getters, `get` and the specification name (`getOwnedFeature()`, `getQualifiedName()`, and for
Booleans `getIsAbstract()`); operations keep their specification names (`effectiveName()`).

A model is read through one of three backends, with the same interfaces over all of them:

- **the OpenMBEE SysML Toolkit** reads your `.sysml` and `.kerml` files, resolves names and
  computes derived properties, through the binding library (a native library, called with the
  foreign function API);
- **the SysML v2 Pilot Implementation** reads them too, in your Java process, and computes every
  value with its own code;
- **a payload** is a model exported as full-form interchange JSON by any SysML v2 tool, read in
  plain Java.

## Install

JDK 21 or newer; the jar has no dependencies. Download from the release:

- `sysml-sdk-0.3.0.jar`, to put on the class path. It carries the binding library
  for Windows x64, Linux x64, and macOS on Apple silicon and on Intel, and copies the one for your
  platform into the temporary directory on first use. It also carries the standard library models.

Compile and run against the jar. On JDK 21 the foreign function API is a preview, so add
`--enable-preview` (and `--release 21` to `javac`); from JDK 22 on, leave both out.
`--enable-native-access=ALL-UNNAMED` silences the JDK's warning about native access.

```sh
javac --enable-preview --release 21 -cp sysml-sdk-0.3.0.jar ReadModel.java
java --enable-preview --enable-native-access=ALL-UNNAMED -cp sysml-sdk-0.3.0.jar:. ReadModel    # ; instead of : on Windows
```

## First: the standard library

Most models refer to the KerML and SysML standard library: `ScalarValues::Real`, `ISQ::mass`, and
implicitly `Parts::parts` and the like. Get it once, at the start of your program, in the form your
backend reads:

```java
Path libraryDir = StandardLibrary.directory();   // the library's models the jar carries, for the SysML Toolkit
Path libraryJson = StandardLibrary.json();       // the library as JSON, for payloads
```

- `StandardLibrary.directory()` copies the models out of the jar into your user cache on its first
  call (a session reads a directory).
- `StandardLibrary.json()` downloads the JSON (about 11 MB) from this version's GitHub release on its
  first call, checks it against the SHA-256 GitHub states for the file, and keeps it in your user
  cache (`SYSML_CACHE_DIR` moves it); later calls, from any SDK language, read the cache. Nothing is
  downloaded unless you call it.
- Without access to GitHub, download `sysml_library-0.3.0.zip` from the release, unpack it, and set
  `SYSML_LIBRARY_JSON` to the `sysml.library.full.json` it holds. Its `sysml.library/` directory is
  the same models the jar carries.
- The library is under the Eclipse Public License 2.0: see the LICENSE and NOTICE beside it.

## Read a model through the SysML Toolkit

Copy this, and put in your file names:

<!-- test: toolkit -->
```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.openmbee.sysml.*;
import org.openmbee.sysml.classes.*;

public class ReadModel {
    public static void main(String[] args) throws Exception {
        try (ToolkitBackend toolkit = ToolkitBackend.open(ToolkitBackend.library(),   // the jar's binding library, or SYSMLV2_ABI's
                List.of("model.sysml"),      // your model: one or more .sysml / .kerml files
                null,                        // or in-memory sources: a Map from file name to text
                StandardLibrary.directory().toString())) {   // the standard library
            Model model = new Model(toolkit);

            // ... your code here ...
        }
    }
}
```

- `ToolkitBackend.open(List.of("a.sysml", "b.sysml"))` opens files without the standard library,
  `ToolkitBackend.openSources(Map.of("model.sysml", text))` text you hold in memory.
- To use another build of the binding library, point the environment variable `SYSMLV2_ABI` at
  it, or name it in code: `new ToolkitBackend.Library(Path.of(...))` in place of
  `ToolkitBackend.library()`.
- Without the standard library the model loads faster, but its references into it do not resolve,
  and reading one throws `UnresolvedReferenceException`.

## Read a model from a JSON export

A payload is the full-form interchange JSON of a model: one array of elements, each an object with
its `@id`, its `@type` and its properties. The SysML Toolkit writes one with
`sysmlv2 convert model.sysml --to full-json --lib sysml.library > model.json`, and so can other SysML
v2 tools. Its references into the standard library resolve against the library JSON:

<!-- test: payload -->
```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.openmbee.sysml.*;
import org.openmbee.sysml.classes.*;

public class ReadExport {
    public static void main(String[] args) throws Exception {
        PayloadLibrary library = PayloadLibrary.fromJson(Files.readString(StandardLibrary.json()));   // the standard library; read once, share it
        Model model = Model.fromFullJson(Files.readString(Path.of("model.json")), library);                    // your export

        // ... your code here ...
    }
}
```

A payload answers with what its writer wrote and nothing else. Operations need the SysML Toolkit:
on a payload they throw `NotImplementedInToolkitException`.

`org.openmbee.sysml.classes` has a `Class` and a `Package`, as `java.lang` does: to use
the metaclasses, import them by name (`import org.openmbee.sysml.classes.Package;`),
which takes precedence over `java.lang`.

## Read a model through the Pilot Implementation

The SysML v2 Pilot Implementation is the open-source implementation developed alongside the
specifications. It runs in your program's Java process, in a class loader of its own (its
libraries never meet yours), and needs Java 21 or newer:

```java
import java.util.List;

import org.openmbee.sysml.*;
import org.openmbee.sysml.classes.*;

public class Main {
    public static void main(String[] args) {
        try (PilotBackend pilot = PilotBackend.open(List.of("model.sysml"))) {  // your .sysml / .kerml files
            Model model = new Model(pilot);

            // ... your code here ...
        }
    }
}
```

- The first use downloads the Pilot (about 130 MB) into your user cache, checked against its pinned
  SHA-256; later uses, from any SDK language, find it there. `SYSML_PILOT_HOME` names a Pilot you
  already have instead: a directory with the Pilot's jar and its `sysml.library`. The Pilot is
  under the Eclipse Public License 2.0; the SDK does not carry it.
- Opening takes seconds even for a small model: the Pilot loads its standard library (it always
  reads with its own) and adds the implied relationships, which `elaborate` false skips.
- The Pilot answers rather than refuses, with its own reading of the specification: where it and
  the SysML Toolkit differ, each is one implementation's answer. A failure inside the Pilot, an
  operation it does not have, or a Pilot that cannot be found or started raises `BackendException`.
- Text in memory: `PilotBackend.openSources(Map.of("model.sysml", text))`; a Pilot of your own,
  or no elaboration: `PilotBackend.open(Pilot.at(Path.of(jar), Path.of(library)), paths, sources,
  elaborate)` (`Pilot` is `org.openmbee.sysml.pilot.Pilot`; `null` for the Pilot the SDK finds). A large
  model needs a larger heap: run with `-Xmx4g` or more.

## Find and read elements

The snippets below go where `// ... your code here ...` is, with either backend. They read the
example model [`examples/vehicle.sysml`](../vehicle.sysml); put in your own qualified names.

<!-- test: queries -->
```java
// An element by its qualified name (null when there is none), cast to its metaclass.
PartDefinition vehicle = (PartDefinition) model.resolve("Vehicles::Vehicle");
System.out.println(vehicle.getQualifiedName() + " is a " + vehicle.$metaclass());   // Vehicles::Vehicle is a PartDefinition

// The top-level packages.
for (Element root : model.roots()) {
    for (Element member : ((Namespace) root).getOwnedMember()) System.out.println("top level: " + member.getQualifiedName());
}

// Every element of a metaclass, its subclasses included.
for (PartUsage part : model.elementsOfType(PartUsage.class)) {
    System.out.println("part: " + part.getQualifiedName() + " " + part.$metaclass());
}

// Properties keep their specification names behind get. A list property is a List, a single one
// an element, a String, a Boolean, a Long, a Double or null.
System.out.println(vehicle.getDeclaredName() + " " + vehicle.getIsAbstract()
    + " " + vehicle.getDocumentation().stream().map(doc -> doc.getBody().trim()).toList());
for (Feature feature : vehicle.getOwnedFeature()) {
    System.out.println("  feature: " + feature.getDeclaredName() + " " + feature.$metaclass());
}

// The interfaces form the specification's generalization hierarchy.
System.out.println((vehicle instanceof Definition) + " " + (vehicle instanceof Type) + " " + (model.resolve("Vehicles::myCar") instanceof Usage));
```

## When the SysML Toolkit does not answer

The SysML Toolkit answers a property only where it can derive it completely. Where it cannot yet,
reading the property throws `NotImplementedInToolkitException` with the SysML Toolkit's reason,
instead of returning a value that might be wrong; nothing is silently empty. Catch it where your
code can go on.

The relationships a derived property is computed from are part of the model, and the SysML Toolkit
answers them: a feature's types are the `getType()` of its `getOwnedTyping()` relationships, a
definition's supertypes the `getSuperclassifier()` of its `getOwnedSubclassification()`s, what a
feature subsets the `getSubsettedFeature()` of its `getOwnedSubsetting()`s.

<!-- test: queries -->
```java
PartUsage wheels = (PartUsage) model.resolve("Vehicles::Vehicle::wheels");
List<Type> types;
try {
    types = wheels.getType();                                                   // derived: the SysML Toolkit may refuse it
} catch (NotImplementedInToolkitException refusal) {
    System.out.println("not answered: " + refusal.getMessage());
    types = wheels.getOwnedTyping().stream().map(FeatureTyping::getType).toList();   // what the model states
}
System.out.println("wheels: " + types.stream().map(Type::getQualifiedName).toList());   // [Vehicles::Wheel]

PartDefinition sports = (PartDefinition) model.resolve("Vehicles::SportsCar");
System.out.println("SportsCar specializes "
    + sports.getOwnedSubclassification().stream().map(s -> s.getSuperclassifier().getQualifiedName()).toList());
try {
    System.out.println("SportsCar inherits " + sports.getInheritedFeature().stream()
        .filter(f -> !Boolean.TRUE.equals(f.getIsLibraryElement())).map(Feature::getDeclaredName).toList());
} catch (NotImplementedInToolkitException refusal) {
    System.out.println("not answered: " + refusal.getMessage());
}
```

A reference that does not resolve throws `UnresolvedReferenceException`, a reference to an element
of the wrong metaclass (a model that breaks the metamodel, such as a specialization of a package)
`InvalidModelException`, and an element that is no longer there `GoneException`. All four derive
from `SdkException`, an unchecked exception.

## Convenience members

Beside the specification's members, the interfaces have `find` members for what takes several
steps in the specification: the parts of a definition, with the inherited ones or without, a member
by name, the definitions a package owns, a value as a number. The SDK defines each one over the
specification's properties and operations, and the SysML Toolkit and the Pilot Implementation
answer them alike; a payload does not (`NotAnsweredException`). Your editor shows each member's
definition in its Javadoc.

<!-- test: queries toolkit -->
```java
// vehicle, sports and wheels are the elements found above.
Namespace vehicles = (Namespace) model.resolve("Vehicles");
java.util.function.Function<Element, String> nameOf = e -> e.getName() != null ? e.getName() : e.$metaclass();

// The features of one kind that a type owns: parts here; attributes, ports, actions, states and the
// other kinds alike. A connection is a part too; the exact list leaves the subkinds out.
System.out.println(vehicle.findParts().stream().map(nameOf).toList());        // [wheels, engine, tank, ConnectionUsage]
System.out.println(vehicle.findPartsExact().stream().map(nameOf).toList());   // [wheels, engine, tank]
System.out.println(sports.findPart("spoiler").getQualifiedName());            // Vehicles::SportsCar::spoiler

// The definitions a namespace owns, as a list, or by name (a Map).
System.out.println(vehicles.findPartDefs().stream().map(nameOf).toList());    // [Wheel, Engine, FuelTank, Vehicle, SportsCar]
System.out.println(vehicles.findPartDefsByName().get("Engine").getQualifiedName());   // Vehicles::Engine

// A list carries the same members, asked of each element in turn: the ports of every part definition.
System.out.println(vehicles.findPartDefs().findPorts().stream().map(PortUsage::getQualifiedName).toList());
// [Vehicles::Engine::fuelIn, Vehicles::FuelTank::fuelOut]

// Types, multiplicities, values and documentation. A literal's value, and a bound, is a Literal: an
// integer, a real, a Boolean, a string, or unbounded (*); asLong() and the like read it, and a
// switch over its cases tells them apart.
System.out.println(wheels.findDeclaredTypes().stream().map(nameOf).toList()
    + " " + wheels.findLowerBound().asLong() + " " + wheels.findUpperBound().asLong());   // [Wheel] 4 4
Feature mass = (Feature) model.resolve("Vehicles::myCar::mass");
long kilograms = mass.findValue().findLiteral(Long.class);                    // or findLiteral().asLong()
System.out.println(kilograms + " " + mass.findRedefinitionRoot().getQualifiedName());   // 1400 Vehicles::Vehicle::mass
System.out.println(vehicle.findDocText().stream().map(String::strip).toList());   // [The general vehicle: four wheels, one engine, one tank.]

// The inherited members too: Scope.INHERITED, or Scope.ALL for both (Scope.OWNED is the default).
try {
    System.out.println(sports.findParts(Scope.ALL).stream().map(nameOf).toList());
    // [spoiler, wheels, engine, tank, ConnectionUsage]
} catch (NotAnsweredException refusal) {
    System.out.println("not answered: " + refusal.getMessage());   // where the backend cannot derive the inherited members
}
```

- Every list takes `scope`, `visibility` (`VisibilityFilter.PUBLIC`, `VisibilityFilter.PROTECTED`
  for public and protected; `VisibilityFilter.ANY` by default) and `libraries`: what the libraries
  contribute, `Libraries.USER` by default (a user's library packages are kept, the standard
  library's types and packages left out), `Libraries.NONE` (the model's own elements only), or
  `Libraries.ALL`; the shorter overloads leave the rest at their defaults.
  `element.findLibraryKind()` says which kind of library an element is in: `"none"`, `"user"`, or
  `"standard"`.
- A list of elements is a typed list (`PartUsageList`, a `List<PartUsage>`) that carries the members
  its elements have, so calls chain and your IDE offers only those.
- For each of 27 kinds of feature: `findParts()`, `findPart(name)`, `findPartsSemantic()` (the
  features typed by a part definition, whatever their metaclass) and, for most, `findPartsExact()`.
  On a namespace, for each kind of definition: `findPartDefs()`, `findPartDef(name)` and
  `findPartDefsByName()`, and the usages it has through any membership, `findMemberParts()`.
- One by one: the types and supertypes as written, what a feature subsets, redefines or references
  (`findRedefinitionRoot()` follows its redefinitions to the first), values and literals, the bounds
  of a multiplicity, the parameters, inputs and outputs of a behavior, what an accept action or a
  transition accepts, applied metadata, documentation.
- Where a member's definition gives no answer, it throws `RefusedException`: `findLiteral()` of an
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
leaves it out on the Pilot Implementation.

<!-- test: queries toolkit -->
```java
System.out.println(vehicle.effectiveName());                                            // Vehicle
Membership membership = ((Namespace) model.resolve("Vehicles")).resolve("Vehicle");     // Namespace::resolve
System.out.println(membership.$metaclass() + " " + membership.getMemberElement().getQualifiedName());
```

## Write a model out as JSON

The SysML Toolkit writes the model as full-form interchange JSON, with the inherited and imported
members filled in (`fullJson(false)` writes each element's own side only, as the command-line
tool does):

<!-- test: queries toolkit -->
```java
Files.writeString(Path.of("model.full.json"), toolkit.fullJson());
```

## Edit a model

The SysML Toolkit and the Pilot Implementation backends edit their model. An edit collects changes
and applies all of them or none: `model.edit()` opens one, `check()` says what committing would do,
`commit()` applies the changes, and `abort()` drops them. Values are data, never text: the backend
writes its own notation, and spells each reference where it writes it.

<!-- test: queries toolkit -->
```java
// vehicle and sports are the elements found above.
PartUsage myCar = (PartUsage) model.resolve("Vehicles::myCar");
Feature vehicleMass = (Feature) model.resolve("Vehicles::Vehicle::mass");
PartUsage spoiler = (PartUsage) model.resolve("Vehicles::SportsCar::spoiler");

Edit edit = model.edit();
edit.createValue(myCar, vehicleMass, 1500);                  // myCar's mass, which it redefines: 1500 now
spoiler.setDeclaredName("wing");                              // a setter, into the model's open edit
AttributeUsage trim = edit.createMember(sports, AttributeUsage.class, java.util.Map.of("declaredName", "trim"));
edit.remove(model.resolve("Vehicles::Vehicle::tank"), Cleanup::removeReferringMember);   // and its connection
EditReport preview = edit.check();                            // what the commit will do; nothing changes yet
EditReport report = edit.commit();                            // what the commit did

System.out.println(myCar.findAttribute("mass", Scope.ALL).findValue().findLiteral(Long.class)
    + " " + spoiler.getDeclaredName());                       // 1500 wing
System.out.println(trim.getQualifiedName() + " " + vehicle.findParts().stream().map(nameOf).toList());
// Vehicles::SportsCar::trim [wheels, engine]
System.out.println(report.created().size() + " created, " + report.removed().size() + " removed, "
    + report.findings().size() + " findings, " + report.moved().size() + " moved");

// The SysML Toolkit changed the model's text: apply its edits to your files, the last offset first
// (UTF-8 byte offsets into each file's text before the commit).
byte[] source = Files.readAllBytes(Path.of("model.sysml"));
List<TextEdit> textEdits = report.textEdits().stream().filter(t -> t.file().equals("model.sysml"))
    .sorted(java.util.Comparator.comparingLong(TextEdit::start).reversed()).toList();
for (TextEdit t : textEdits) {
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    out.write(source, 0, (int) t.start());
    out.writeBytes(t.text().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    out.write(source, (int) t.end(), source.length - (int) t.end());
    source = out.toByteArray();
}
String edited = new String(source, java.nio.charset.StandardCharsets.UTF_8);
System.out.println(edited.contains("part wing;") + " " + edited.contains("attribute trim;"));   // true true

Element real = model.resolve("ScalarValues::Real");
System.out.println(real.findLibraryKind());                   // standard
try {
    model.edit(e -> real.setDeclaredName("Number"));          // commits when the lambda returns, aborts if it throws
} catch (RefusedException refusal) {                          // the standard library is not edited
    System.out.println(refusal.getMessage());
}
```

- **Changes.** `edit.createValue(context, feature, value)` and `edit.clearValue(context, feature)`
  set or clear a feature's value: its own in its owner, or, in a definition or usage that has the
  feature, the value of its member that redefines it (added when there is none). A value is an
  integer (`Integer`, `Long`, `BigInteger`), a real (`Double`, `BigDecimal`), a `Boolean`, a
  `String`, null, a `Quantity(number, unit)`, or a feature. A property's setter (`setDeclaredName`,
  `setIsAbstract`, a typing's `setType`) sets it in the model's open edit;
  `edit.set(element, "declaredName", value)` does the same by name.
  `edit.newOwnedRelationship(owner, metaclass, properties)` and
  `edit.newOwnedRelatedElement(relationship, metaclass, properties)` create what an element owns;
  `edit.createMember(namespace, metaclass, properties)` creates a member with its membership
  (`properties` is a `Map` from property name to value). `edit.remove(element, cleanup)` removes an
  element with what it owns; the cleanup is called for each element that refers to a removed one:
  `Cleanup::removeReferrer` removes the referring relationship (`part car : Vehicle` becomes
  `part car`), `Cleanup::removeReferringMember` the member declaration that holds the reference, and
  a lambda `(edit, referrer, property, removed) -> ...` can do anything else. Without a cleanup,
  removing an element something refers to is refused.
- **On the element.** Each change is also a method of the element it is called on, into the model's
  open edit (`ctx.createValue(feature, value)`, `element.remove(Cleanup::removeReferrer)`,
  `namespace.createMember(AttributeUsage.class)`), or into an edit passed as the last argument.
- **The lambda form.** `model.edit(e -> ...)` opens an edit, runs the lambda, and commits when it
  returns; when it throws, or the commit is refused, the edit is aborted and the exception
  propagates. It returns the commit's report.
- **New elements are pending** until the commit: later changes in the same edit may use them, and
  reading one throws `PendingException`. After the commit, every element held before it is the same
  element, or throws `GoneException` when the commit removed it.
- **The report** (`EditReport`, from `check()`, `commit()`, or `edit.report()` after the commit):
  `textEdits()` (each a `TextEdit`: the file, the start and end byte offsets, the new text),
  `created()` (the elements created), `removed()` (the ids of the elements removed), `findings()`
  (the validation rules the changed model breaks that it did not break before: reported, not
  refused), and `moved()` (the references the commit moved: a redefinition that comes to redefine a
  new redefining member).
- **Errors.** `RefusedException`: the edit contract does not allow the change, and the message says
  why. `NotAnsweredException`: the backend cannot make a change the contract allows (the SysML
  Toolkit writes text, and does not write everything yet; the message says what). A refused or not
  answered commit leaves the model unchanged and the edit open. `RefusedException` is a
  `NotAnsweredException`: catch it first. `PendingException` and `GoneException` are above;
  `ReadOnlyException`: the backend does not edit (a payload); `NoOpenEditException`: a change called
  on an element while no edit is open; `IllegalArgumentException`: an argument of the wrong kind (a
  property the metaclass does not set, a value of the wrong type, an element of another model).
- **Libraries.** An edit changes the model's own elements only. `model.edit(Libraries.USER)` edits a
  user's library packages too, and `model.edit(Libraries.ALL)` the standard library too
  (`model.edit(Libraries.USER, e -> ...)` in the lambda form).
- **The backends.** The SysML Toolkit writes the model's text (the report's text edits) and reads it
  back. The Pilot Implementation changes its model in memory: its report has no text edits, and
  nothing is written to your files.

## Next

- [Tutorial.java](Tutorial.java), a runnable walk through the example model with both backends; its
  header has the commands.
- [EditModel.java](EditModel.java), a runnable edit of a small model held as a string: a value, a
  rename, a new member, and a removal, its report, and the text the edits give.
- [../queries/](../queries/README.md): parametric queries over whole models (reachable states,
  bills of materials, connectivity, requirements), the same in every language.
- The names of every class and member are the specification's; see
  [Names](../../README.md#names) for the rules.
- [skills/sysml-sdk-java](../../skills/sysml-sdk-java/SKILL.md) teaches a coding agent the
  same.
