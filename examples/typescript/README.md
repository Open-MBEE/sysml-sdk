# JavaScript and TypeScript

Read SysML v2 and KerML models from JavaScript or TypeScript, in Node or in a browser. Every
metaclass of the specification has its TypeScript type, and every property and operation keeps its
specification name: `ownedFeature`, `qualifiedName`, `effectiveName()`.

A model is read through one of three backends, with the same elements over all of them:

- **the OpenMBEE SysML Toolkit** reads your `.sysml` and `.kerml` text, resolves names and
  computes derived properties. It runs as WebAssembly, the same in Node and in a browser;
- **the SysML v2 Pilot Implementation** reads them too, in a Java process (Node only), and
  computes every value with its own code;
- **a payload** is a model exported as full-form interchange JSON by any SysML v2 tool, read in
  plain JavaScript.

## Install

Node 20 or newer, or a browser. Download the package from the release and install it:

```sh
npm install ./sysml-0.3.0.tgz
```

The package carries the SysML Toolkit as WebAssembly and the standard library models; nothing else
is needed. Type declarations are included. An application that only reads payloads can import from
`sysml/json` instead of `sysml`: the same runtime, without the SysML Toolkit, the standard library
loader and the Pilot, so a browser bundler finds no Node modules to warn about. The code below is plain JavaScript (`.mjs`); in
TypeScript, narrow what `resolve` returns (an element or `null`) before using it, with
`is(el, "PartDefinition")` or a non-null assertion.

## First: the standard library

Most models refer to the KerML and SysML standard library: `ScalarValues::Real`, `ISQ::mass`, and
implicitly `Parts::parts` and the like. Get it once, at the start of your program, in the form your
backend reads (Node):

```js
import { standardLibrary, standardLibraryJson } from "sysml";

const libraryDir = await standardLibrary();        // the library's models the package carries, for the SysML Toolkit
const libraryJson = await standardLibraryJson();   // the library as JSON, for payloads
```

- `standardLibraryJson()` downloads the JSON (about 11 MB) from this version's GitHub release on its
  first call, checks it against the SHA-256 GitHub states for the file, and keeps it in your user
  cache (`SYSML_CACHE_DIR` moves it); later calls, from any SDK language, read the cache. Nothing is
  downloaded unless you call it.
- Without access to GitHub, download `sysml_library-0.3.0.zip` from the release, unpack it, and set
  `SYSML_LIBRARY_JSON` to the `sysml.library.full.json` it holds. Its `sysml.library/` directory is
  the same models the package carries.
- In a browser there is no file system: serve the library's files and pass them as
  `librarySources`, and a library JSON you host yourself to `PayloadLibrary`.
- The library is under the Eclipse Public License 2.0: see the LICENSE and NOTICE beside it.

## Read a model through the SysML Toolkit

Copy this, and put in your file names:

<!-- test: toolkit -->
```js
import { readFileSync, writeFileSync } from "node:fs";
import { ToolkitBackend, Model, NotImplementedInToolkit, UnresolvedReference, elementsOfType, is, standardLibrary } from "sysml";

const files = ["model.sysml"];                 // your model: one or more .sysml / .kerml files
const model = new Model(await ToolkitBackend.open({
  sources: Object.fromEntries(files.map((f) => [f, readFileSync(f, "utf8")])),
  libraryDir: await standardLibrary(),         // the standard library
}));

// ... your code here ...
```

- `sources` maps a file name to its text, so text you hold in memory works the same way.
- In a browser, pass the library's files as `librarySources` (each file's name, without its
  directories, to its text) instead of `libraryDir`, and the WebAssembly module as `library: await ToolkitLibrary.load(await fetch(url))`,
  where `url` serves `sysmlv2_abi.wasm` from the package.
- Without the library the model loads faster, but its references into the standard library
  do not resolve, and reading one throws `UnresolvedReference`.

## Read a model from a JSON export

A payload is the full-form interchange JSON of a model: one array of elements, each an object with
its `@id`, its `@type` and its properties. The SysML Toolkit writes one with
`sysmlv2 convert model.sysml --to full-json --lib sysml.library > model.json`, and so can other SysML
v2 tools. Its references into the standard library resolve against the library JSON:

<!-- test: payload -->
```js
import { readFileSync } from "node:fs";
import { Model, NotImplementedInToolkit, PayloadLibrary, UnresolvedReference, elementsOfType, is, standardLibraryJson } from "sysml";

const readJson = (path) => JSON.parse(readFileSync(path, "utf8"));
const library = new PayloadLibrary(readJson(await standardLibraryJson()));   // the standard library; read once, share it
const model = Model.fromFullJson(readJson("model.json"), { library });     // your export

// ... your code here ...
```

A payload answers with what its writer wrote and nothing else. Operations need the SysML Toolkit:
on a payload they throw `NotImplementedInToolkit`.

## Read a model through the Pilot Implementation

The SysML v2 Pilot Implementation is the open-source implementation developed alongside the
specifications. It runs in a Java process the SDK starts, in Node, and needs a Java 21 or newer
runtime (`JAVA_HOME`, or `java` on the path):

```js
import { BackendError, Model, PilotBackend } from "sysml";

const pilot = await PilotBackend.open({ paths: ["model.sysml"] });  // your .sysml / .kerml files
const model = new Model(pilot);

// ... your code here ...

pilot.close();    // stops the Java process
```

- The first use downloads the Pilot (about 130 MB) into your user cache, checked against its pinned
  SHA-256; later uses, from any SDK language, find it there. `SYSML_PILOT_HOME` names a Pilot you
  already have instead: a directory with the Pilot's jar and its `sysml.library`. The Pilot is
  under the Eclipse Public License 2.0; the SDK does not carry it.
- Opening takes seconds even for a small model: the Pilot loads its standard library (it always
  reads with its own) and adds the implied relationships, which `elaborate: false` skips.
- The Pilot answers rather than refuses, with its own reading of the specification: where it and
  the SysML Toolkit differ, each is one implementation's answer. A failure inside the Pilot, an
  operation it does not have, or a Pilot that cannot be found or started raises `BackendError`.
- Text in memory: `PilotBackend.open({ sources: { "model.sysml": text } })`. A large model needs a
  larger Java heap: `heap: "8g"` (4 GB by default).

## Find and read elements

The snippets below go where `// ... your code here ...` is, with either backend. They read the
example model [`examples/vehicle.sysml`](../vehicle.sysml); put in your own qualified names.

<!-- test: queries -->
```js
// An element by its qualified name (null when there is none).
const vehicle = model.resolve("Vehicles::Vehicle");
console.log(vehicle.qualifiedName, "is a", vehicle.$metaclass);            // Vehicles::Vehicle is a PartDefinition

// The top-level packages.
for (const root of model.roots()) {
  for (const member of root.ownedMember) console.log("top level:", member.qualifiedName);
}

// Every element of a metaclass, its subclasses included.
for (const part of elementsOfType(model, "PartUsage")) {
  console.log("part:", part.qualifiedName ?? "(unnamed)", part.$metaclass);
}

// Properties keep their specification names. A list property is an array, a single one an
// element, a string, a boolean, a number or null.
console.log(vehicle.declaredName, vehicle.isAbstract, vehicle.documentation.map((doc) => doc.body.trim()));
for (const feature of vehicle.ownedFeature) console.log("  feature:", feature.declaredName, feature.$metaclass);

// is() follows the specification's generalizations, and narrows the type in TypeScript.
console.log(is(vehicle, "Definition"), is(vehicle, "Type"), is(vehicle, "Usage"));
```

## When the SysML Toolkit does not answer

The SysML Toolkit answers a property only where it can derive it completely. Where it cannot
yet, reading the property throws `NotImplementedInToolkit` with the SysML Toolkit's reason,
instead of returning a value that might be wrong; nothing is silently empty. Catch it where your
code can go on.

The relationships a derived property is computed from are part of the model, and the SysML Toolkit
answers them: a feature's types are the `type` of its `ownedTyping` relationships, a definition's
supertypes the `superclassifier` of its `ownedSubclassification`s, what a feature subsets the
`subsettedFeature` of its `ownedSubsetting`s.

<!-- test: queries -->
```js
const wheels = model.resolve("Vehicles::Vehicle::wheels");
let types;
try {
  types = wheels.type;                                          // derived: the SysML Toolkit may refuse it
} catch (refusal) {
  if (!(refusal instanceof NotImplementedInToolkit)) throw refusal;
  console.log("not answered:", refusal.message);
  types = wheels.ownedTyping.map((typing) => typing.type);     // what the model states
}
console.log("wheels:", types.map((t) => t.qualifiedName));    // [ 'Vehicles::Wheel' ]

const sports = model.resolve("Vehicles::SportsCar");
console.log("SportsCar specializes", sports.ownedSubclassification.map((s) => s.superclassifier.qualifiedName));
try {
  console.log("SportsCar inherits", sports.inheritedFeature.filter((f) => !f.isLibraryElement).map((f) => f.declaredName));
} catch (refusal) {
  if (!(refusal instanceof NotImplementedInToolkit)) throw refusal;
  console.log("not answered:", refusal.message);
}
```

A reference that does not resolve throws `UnresolvedReference`, a reference to an element of the
wrong metaclass (a model that breaks the metamodel, such as a specialization of a package)
`InvalidModel`, and an element that is no longer there `Gone`.

## Convenience members

Beside the specification's members, the classes have `find` members for what takes several steps
in the specification: the parts of a definition, with the inherited ones or without, a member by
name, the definitions a package owns, a value as a number. The SDK defines each one over the
specification's properties and operations, and the SysML Toolkit and the Pilot Implementation
answer them alike; a payload does not (`NotAnswered`). Your editor shows each member's definition
on hover.

<!-- test: queries toolkit -->
```js
import { NotAnswered, Scope } from "sysml";

const vehicles = model.resolve("Vehicles");    // vehicle, sports and wheels are the elements found above
const nameOf = (e) => e.name ?? e.$metaclass;

// The features of one kind that a type owns: parts here; attributes, ports, actions, states and the
// other kinds alike. A connection is a part too; the exact list leaves the subkinds out.
console.log(vehicle.findParts().map(nameOf));             // [ 'wheels', 'engine', 'tank', 'ConnectionUsage' ]
console.log(vehicle.findPartsExact().map(nameOf));        // [ 'wheels', 'engine', 'tank' ]
console.log(sports.findPart("spoiler").qualifiedName);    // Vehicles::SportsCar::spoiler

// The definitions a namespace owns, as a list, or by name (a Map).
console.log(vehicles.findPartDefs().map(nameOf));         // [ 'Wheel', 'Engine', 'FuelTank', 'Vehicle', 'SportsCar' ]
console.log(vehicles.findPartDefsByName().get("Engine").qualifiedName);    // Vehicles::Engine

// A list carries the same members, asked of each element in turn: the ports of every part definition.
console.log(vehicles.findPartDefs().findPorts().map((p) => p.qualifiedName));
// [ 'Vehicles::Engine::fuelIn', 'Vehicles::FuelTank::fuelOut' ]

// Types, multiplicities, values and documentation.
console.log(wheels.findDeclaredTypes().map(nameOf), wheels.findLowerBound(), wheels.findUpperBound());    // [ 'Wheel' ] 4 4
const mass = model.resolve("Vehicles::myCar::mass");
console.log(mass.findValue().findLiteral(), mass.findRedefinitionRoot().qualifiedName);    // 1400 Vehicles::Vehicle::mass
console.log(vehicle.findDocText().map((text) => text.trim()));    // [ 'The general vehicle: four wheels, one engine, one tank.' ]

// The inherited members too: Scope.INHERITED, or Scope.ALL for both (Scope.OWNED is the default).
try {
  console.log(sports.findParts(Scope.ALL).map(nameOf));
  // [ 'spoiler', 'wheels', 'engine', 'tank', 'ConnectionUsage' ]
} catch (refusal) {
  if (!(refusal instanceof NotAnswered)) throw refusal;
  console.log("not answered:", refusal.message);    // where the backend cannot derive the inherited members
}
```

- Every list takes `scope`, `visibility` (`VisibilityFilter.PUBLIC`, `VisibilityFilter.PROTECTED`
  for public and protected; `VisibilityFilter.ANY` by default) and `libraries`: what the libraries
  contribute, `Libraries.USER` by default (a user's library packages are kept, the standard
  library's types and packages left out), `Libraries.NONE` (the model's own elements only), or
  `Libraries.ALL`; the strings `"user"`, `"none"`, and `"all"` do the same.
  `element.findLibraryKind()` says which kind of library an element is in: `"none"`, `"user"`, or
  `"standard"`.
- For each of 27 kinds of feature: `findParts()`, `findPart(name)`, `findPartsSemantic()` (the
  features typed by a part definition, whatever their metaclass) and, for most, `findPartsExact()`.
  On a namespace, for each kind of definition: `findPartDefs()`, `findPartDef(name)` and
  `findPartDefsByName()`, and the usages it has through any membership, `findMemberParts()`.
- One by one: the types and supertypes as written, what a feature subsets, redefines or references
  (`findRedefinitionRoot()` follows its redefinitions to the first), values and literals (a number,
  a boolean or a string; `*` is `Infinity`), the bounds of a multiplicity, the parameters, inputs
  and outputs of a behavior, what an accept action or a transition accepts, applied metadata,
  documentation.
- Where a member's definition gives no answer, it throws `Refused`: `findLiteral()` of an expression
  that is not a literal (`2 * x`, a value with a unit). Where the backend cannot answer something
  the member reads, it throws `NotAnswered`, naming what. Today the SysML Toolkit answers 465 of the
  members' 491 examples; it does not answer `type` on action, state, and other behavioral usages and
  on enumeration values (which the semantic lists of those kinds read), a metadata usage's
  `metaclass`, nor the member lists of a definition with a public import in its body.
- A member or definition list outside the owned scope is in the backend's order: the specification
  does not define the order of a namespace's memberships.
- Every member, with its definition, its signature in each language and its examples: the release's
  `sysml-sdk-reference-<version>.html`.

## Operations

The specification's operations are methods under their own names, with the specification's
parameters (`effectiveName()`, `resolve`, `resolveGlobal`, `visibleMemberships`, `supertypes`,
`allSupertypes()`, `specializes`, `isCompatibleWith`, `directionOf`, `evaluate`, ...). The SysML
Toolkit evaluates every one of them, and answers a call only where its evidence for your model is
complete; otherwise the call throws `NotImplementedInToolkit`, as a property read does: catch the
refusal where your code can go on. The backends' answers can differ: `allSupertypes()` includes the
type itself on the SysML Toolkit, as the specification says, and leaves it out on the Pilot
Implementation. Two operation names are suffixed so they cannot collide: `instantiatedTypeOp()` and
`MultiplicityRange.valueOfOp()`.

<!-- test: queries toolkit -->
```js
console.log(vehicle.effectiveName());                           // Vehicle
const membership = model.resolve("Vehicles").resolve("Vehicle");   // Namespace::resolve: a Membership
console.log(membership.$metaclass, membership.memberElement.qualifiedName);
```

## Write a model out as JSON

The SysML Toolkit writes the model as full-form interchange JSON, with the inherited and imported
members filled in (`{ closures: false }` writes each element's own side only, as the command-line
tool does):

<!-- test: queries toolkit -->
```js
const backend = await ToolkitBackend.open({ sources: { "model.sysml": readFileSync("model.sysml", "utf8") }, libraryDir: await standardLibrary() });
writeFileSync("model.full.json", backend.fullJson());
const exported = new Model(backend);                            // the same session, as a model
```

## Edit a model

The SysML Toolkit and the Pilot Implementation backends edit their model. An edit collects changes
and applies all of them or none: `model.edit(body)` calls `body(edit)` and commits when it returns
(when the promise it returns resolves), and drops the changes if it throws. Values are data, never
text: the backend writes its own notation, and spells each reference where it writes it.

<!-- test: queries toolkit -->
```js
import { Refused, removeReferringMember } from "sysml";

const myCar = model.resolve("Vehicles::myCar");
const vehicleMass = model.resolve("Vehicles::Vehicle::mass");
const spoiler = model.resolve("Vehicles::SportsCar::spoiler");

let trim, preview;
const report = model.edit((edit) => {                          // the commit's report
  edit.createValue(myCar, vehicleMass, 1500);                  // myCar's mass, which it redefines: 1500 now
  spoiler.declaredName = "wing";                               // a setter, inside an edit
  trim = edit.createMember(sports, "AttributeUsage", { properties: { declaredName: "trim" } });
  edit.remove(model.resolve("Vehicles::Vehicle::tank"), removeReferringMember);    // and its connection
  preview = edit.check();                                      // what the commit will do; nothing changes yet
});

console.log(myCar.findAttribute("mass", Scope.ALL).findValue().findLiteral(), spoiler.declaredName);    // 1500 wing
console.log(trim.qualifiedName, vehicle.findParts().map(nameOf));
// Vehicles::SportsCar::trim [ 'wheels', 'engine' ]
console.log(report.textEdits.length > 0, report.created.includes(trim), report.removed.length === preview.removed.length);
// true true true

// The SysML Toolkit changed the model's text: apply its edits to your files, the last offset first
// (UTF-8 byte offsets into each file's text before the commit).
function applied(text, edits) {
  for (const e of [...edits].sort((a, b) => b.start - a.start))
    text = Buffer.concat([text.subarray(0, e.start), Buffer.from(e.text, "utf8"), text.subarray(e.end)]);
  return text;
}
const edited = applied(readFileSync("model.sysml"), report.textEdits.filter((e) => e.file === "model.sysml")).toString("utf8");
console.log(edited.includes("part wing;"), edited.includes("attribute trim;"));    // true true

const real = model.resolve("ScalarValues::Real");
console.log(real.findLibraryKind());                           // standard
try {
  model.edit(() => { real.declaredName = "Number"; });
} catch (refusal) {                                            // the standard library is not edited
  if (!(refusal instanceof Refused)) throw refusal;
  console.log(refusal.message);
}
```

- **Changes.** `createValue(context, feature, value)` and `clearValue(context, feature)` set or
  clear a feature's value: its own in its owner, or, in a definition or usage that has the feature,
  the value of its member that redefines it (added when there is none); `{ isDefault, isInitial }`
  give the value's kind. A value is a number (a whole one is an integer, any other a real), a
  `bigint`, a `Real` (exact decimal text), a boolean, a string, `null`, a `Quantity(number, unit)`,
  or a feature. Assigning a stored property (`declaredName`, `isAbstract`, a typing's `type`) inside
  an edit sets it; `edit.set(element, "property", value)` does the same by name.
  `newOwnedRelationship(owner, metaclass, properties)` and `newOwnedRelatedElement(relationship,
  metaclass, properties)` create what an element owns; `createMember(namespace, metaclass, {
  properties, membership, visibility })` creates a member with its membership. Metaclasses are given
  by name. `remove(element, cleanup)` removes an element with what it owns; the cleanup is called for
  each element that refers to a removed one: `removeReferrer` removes the referring relationship
  (`part car : Vehicle` becomes `part car`), `removeReferringMember` the member declaration that
  holds the reference. Without a cleanup, removing an element something refers to is refused.
- **Each change is also a method of its element** (`myCar.createValue(vehicleMass, 1500)`,
  `vehicleMass.createValueIn(myCar, 1500)`, `sports.createMember(...)`, `tank.remove({ cleanup })`);
  it goes into the model's open edit, or the one its `edit` option names. With no edit open, it
  throws `NoOpenEdit`, as assigning a property does.
- **Without a body**, `model.edit()` returns the open edit: call `check()`, then `commit()` (all or
  none; a refused commit leaves the edit open) or `abort()`. One edit is open on a model at a time,
  and reads during it see the model as it was before it.
- **New elements are pending** until the commit: later changes in the same edit may use them, and
  reading one throws `Pending`. After the commit, every element held before it is the same element,
  or throws `Gone` when the commit removed it.
- **The report** (`check()`, the commit's result, or `edit.report` after it) gives the text edits
  (`textEdits`: `file`, `start`, `end`, `text`), the elements created (`created`), the ids of the
  elements removed (`removed`), the validation rules the changed model breaks that it did not break
  before (`findings`: reported, not refused), and the references the commit moved (`moved`: a
  redefinition that comes to redefine a new redefining member).
- **Refusals.** `Refused`: the edit contract does not allow the change, and the message says why.
  `NotAnswered`: the backend cannot make a change the contract allows (the SysML Toolkit writes text,
  and does not write everything yet; the message says what). A refused or not answered commit leaves
  the model unchanged.
- **Libraries.** An edit changes the model's own elements only. `model.edit({ libraries: "user" })`
  (or `model.edit(body, { libraries: "user" })`) edits a user's library packages too, and
  `libraries: "all"` the standard library too; `Libraries.NONE`, `Libraries.USER` and
  `Libraries.ALL` name the same settings.
- **The backends.** The SysML Toolkit writes the model's text (the report's text edits) and reads it
  back. The Pilot Implementation changes its model in memory: its report has no text edits, and
  nothing is written to your files.
- A payload model does not edit: `model.edit()` throws `ReadOnly`.

## Next

- [tutorial.mjs](tutorial.mjs), a runnable walk through the example model with both backends:
  `node examples/typescript/tutorial.mjs` (payload) or `--toolkit`.
- [../queries/](../queries/README.md): parametric queries over whole models (reachable states,
  bills of materials, connectivity, requirements), the same in every language.
- The names of every class and member are the specification's; see
  [Names](../../README.md#names) for the rules.
- [skills/sysml-sdk-typescript](../../skills/sysml-sdk-typescript/SKILL.md) teaches a coding
  agent the same.
