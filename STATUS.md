# Status

Release 0.3.1, a preview, on the OpenMBEE SysML Toolkit release `Open-MBEE/sysml-toolkit` `v0.13.1`
(0.3.0 was on `v0.13.0`), with the SysML v2 Pilot Implementation
(`Systems-Modeling/SysML-v2-Pilot-Implementation`, release `2026-09.1`, version 0.63.1) as a third
backend, the convenience members, and edits on both the
SysML Toolkit and the Pilot Implementation.

## What is there

- **Five languages, three backends.** Python, JavaScript/TypeScript, Java, C# and C++ each read a
  model through the SysML Toolkit, through the Pilot Implementation, or from a full-form interchange
  JSON payload, with the same generated surface over all three.
- **The convenience members.** 318 `find` members beside the specification's (features by kind,
  definitions, lookups by name, typing, values, multiplicities, behaviour, cases and requirements), each defined in OCL over
  the specification in the contract `convenience.toml`, and checked on 491 examples on both the
  SysML Toolkit and the Pilot Implementation in every language. The Pilot Implementation answers
  every example (four of its answers are listed as deviations from the specification); the SysML
  Toolkit refuses 20, where it cannot derive what a member reads yet.
- **The whole metamodel.** 175 KerML and SysML metaclasses with their hierarchy; every property of
  every class (13,311 class-property pairs, inherited ones included) under its specification name
  and type; every operation (103 declarations) with typed parameters. Redefinitions are recorded,
  for properties and for operations. Table `metamodel.json`, from the specification's XMI of
  2025-02-01.
- **The SysML Toolkit backend**, through the binding library in `abi/`: one C function per member.
  Every property is read through the SysML Toolkit's checked reader by specification name, so what
  the SysML Toolkit can derive reaches every language without a change here, and what it cannot is
  refused with its reason. Every operation goes through the SysML Toolkit's operation entry point;
  the SysML Toolkit evaluates 103 of the 103 operation declarations, and refuses a call where it lacks the
  evidence for its answer.
- **Platforms.** Native libraries for Windows x64, Linux x64, macOS on Apple silicon and on Intel,
  built and tested by CI on each; a WebAssembly build for JavaScript in Node and browsers.
- **Packages** for every language, built and installed from scratch by CI before each release,
  with each language's guide run against them.

## How far the SysML Toolkit goes

On the specification's own example, the Annex A vehicle model with the standard library, every
property of every one of its 7,117 elements was read through the SysML Toolkit (402,285 reads):

| Outcome | Reads |
|---|---|
| a value | 177,159 |
| empty (no value in the model, or an empty list) | 214,420 |
| refused: the SysML Toolkit cannot derive the member completely yet | 10,620 |
| a reference that does not resolve | 83 |
| ill-typed: the SysML Toolkit built this part of the model against the metamodel | 3 |

The refusals are concentrated in a few derived properties, and the relationships those derive from
are answered; both are listed under **Known limitations** below, with what the SysML Toolkit answers
differently from the specification. These numbers are pinned in the test suite
(`python/tests/toolkit_gaps.py`); a new SysML Toolkit release that answers more changes them, and the
table moves with the pin.

## Known limitations

Rechecked on the SysML Toolkit `v0.13.1`. What the SysML Toolkit cannot derive completely is refused
(`NotImplementedInToolkit`), never answered with an invented value; where it answers differently from
the specification, it is listed here.

The SysML Toolkit backend:

- **Some derived properties are refused**: 2.6 % of all reads on the Annex A model (12.7 % on
  `v0.10.0`). A feature's `featuringType` (on every feature), `isImpliedIncluded` and
  `directedFeature` on many types, `parameter` (on every behavior, and on the steps that are not
  expressions), `type` and `definition`
  on some features and usages, `isModelLevelEvaluable` (on every expression), an occurrence usage's
  `individualDefinition`, the owned lists of feature reference, feature chain, invocation and most
  operator expressions, and the `result` of literals and of some constraints, calculations and
  requirements. The inherited and imported member lists (`inheritedMembership`, `inheritedFeature`,
  `importedMembership`, `membership`, `member`, `feature`) are refused on 149 of that model's 2,869
  namespaces, and on models read without the standard library. The relationships these derive from are
  answered: `ownedTyping`, `ownedSubclassification`, `ownedSubsetting`, `ownedRedefinition`,
  `ownedFeature` and `ownedMember` (the guides show how to read them).
- **`isVariable`, `mayTimeVary` and `isConstant` are refused on some features**: 21, 21 and 174 of
  the Annex A model's.
- **An operation is refused where the SysML Toolkit lacks the evidence for its answer**, though every
  one of the 103 declarations has a body: `inheritedMemberships(...)` on a model read without the
  standard library, for instance.
- **`evaluate(target)` is refused where the SysML Toolkit gives its result as values** rather than
  as the literal expressions the specification describes, such as for a reference to a feature whose
  value is a literal; the message names the values.
- **`evaluate(target)` answers an empty list where the expression is not model-level evaluable**,
  where it should refuse (its precondition, KerML 8.3.4.7.3): a reference to a feature that has
  featuring types, and the expressions over one. `isModelLevelEvaluable` itself is refused, so the
  precondition cannot be checked first.
- **20 of the 491 convenience examples are refused**, where the SysML Toolkit does not answer what
  the members read: `type` on action, state, calculation, case, and flow usages and on enumeration
  values (14), and the member lists of a definition with a public import in its body (6).
- **Names the model makes ambiguous do not resolve.** In the Annex A model, the recursive import
  `VehicleConfiguration_b::**` brings in three elements named `vehicle_b`, so `vehicle_b` and the names
  reached through it (`engine`, `mass`, `providePower`, `ignitionCmdPort`, `vehicleToRoadPort`) raise
  `UnresolvedReference` (83 reads). The SysML Toolkit leaves out imported memberships whose names
  collide, as the description of `Namespace::importedMemberships` (KerML 8.3.2.4.5) says; its OCL keeps
  them, an inconsistency the OMG has open (KERML11-75), and the Pilot Implementation picks one of them.
- **Conditional operands are built as the expressions themselves.** The second operand of `and`,
  `or`, `implies` and `??`, and the branches of `if`, are the operand expressions, where the
  specification wraps each in a reference to it.
- **Prefix metadata on a dependency is built as a membership.** `#refinement dependency a to b;`
  gives the dependency an `OwningMembership` of the metadata usage, where the grammar gives it an
  `Annotation`. A dependency is not a namespace, so reading that membership's
  `membershipOwningNamespace` and `source`, and the metadata usage's `owningNamespace`, raises
  `InvalidModel` (the three ill-typed reads of the Annex A model).
- **A property derived over an ill-typed relationship is refused** where a payload of the same model
  raises `InvalidModel`: the `type` of a feature typed by a package, for instance. The relationship's
  own reference raises `InvalidModel` on both.

Edits on the SysML Toolkit backend:

- **Values and members are written as text.** Until the SysML Toolkit takes them as data, the binding
  library builds them in the toolkit's own syntax, has its printer write them, inserts the text, and
  reads every new element back after the commit; where the toolkit wrote something else, the change
  answers `NotAnswered`. Elements before and after a commit are paired by their declarations' places in
  the text, until the toolkit reports a complete change map.
- **On an element of the model, three properties are set**: the declared name, a comment's body and a
  relationship end written as a name; setting another property answers `NotAnswered`. A body set reads
  back with white space after it (`NotAnswered`), and member text for a KerML file is not taken
  (`NotAnswered`).
- **A relationship is removed only with its member declaration.** Removing a typing, a specialization, a
  redefinition or an import on its own (and so the cleanup `remove_referrer`) answers `NotAnswered`; removing
  the member that holds it (`remove_referring_member`) works.
- **Most new relationships in an existing declaration are not written yet.** New members of every kind are
  written, and an import, a typing where none is written, and a value; a new specialization, conjugation,
  dependency, feature chaining, or the like in an element that already exists answers `NotAnswered`.
- **A connection's ends are written with it.** When an edit changes one end of a `connect a to b`, the
  connection keeps its identity, and both its ends come back as new elements: handles to the old ends raise
  `Gone`, and the report lists them removed and created.
- **A value keeps its kind on a declaration that exists.** Replacing a value keeps the kind of the one it
  replaces, and a value added to a declaration that has none is bound (`=`): asking for a default
  (`default =`) or an initial value (`:=`) there answers `NotAnswered`. A redefining member the edit adds
  takes any kind.
- **A change that moves a reference answers `NotAnswered`**: a new redefinition that would make another
  redefinition redefine the new member (the report's `moved`).
- **Moving and the `create` families are not there yet.**

Edits on the Pilot Implementation backend:

- **The model changes in memory only.** The Pilot writes no SysML text: a commit reports no text edits, and
  what an edit changed is not saved to the model's files.
- **New elements take the textual notation's defaults.** The Pilot completes a new element as its parser
  completes one it reads: a usage is composite unless its kind, a direction, being an end or its place makes it
  referential, a usage without a redefinition gets the default multiplicity, and a relationship's ends left
  out are its owner's. A port definition owns its conjugated port definition, and an individual definition an
  empty multiplicity, as the notation gives them. A property the edit gives stands over these defaults.
- **An integer literal is a 32-bit integer** in the Pilot: a larger integer value answers `NotAnswered`.
- **A value refers to elements of the model**: a reference or a unit naming an element the open edit creates
  raises `Pending`, and a feature the edit creates takes a value in its own namespace only (`NotAnswered`
  elsewhere).

A payload, and the SysML Toolkit's JSON export:

- **A payload holds what its writer wrote.** The SysML Toolkit's export writes the result parameter
  an expression inherits from the library as its `result`, which the SysML Toolkit's reader refuses,
  and writes `isVariable` and `mayTimeVary` as null where the SysML Toolkit answers their default.
  Only the SysML Toolkit backend can say that a member is not computed.
- **An unresolved reference in an export** is carried by elements the SysML Toolkit adds for it,
  with a recovery note in the unit's root namespace through a membership the model does not have.
- **An export contains the model's own elements, not the standard library's.** Reading a reference
  into the library raises `UnresolvedReference` unless the payload model is given the library JSON.
  A model exported without the library loaded refers to library names by ids that resolve nowhere.
- **The library JSON holds each library element's own side.** Its inherited and imported member
  lists are empty, and properties such as `feature` list owned members only.
- **The SysML Toolkit's command-line export writes the owned side by default** (`--closures
  passthrough`): its inherited and imported member lists are empty. `--closures closure` writes the
  specification's values, as the SDK's own export does by default.

Platforms and packages:

- Java needs `--enable-preview` on JDK 21; from JDK 22 on it does not.
- The Linux library is linked against glibc 2.28, so it loads on distributions with glibc 2.28 or
  later (for example RHEL 8, Debian 10, Ubuntu 20.04 and newer); CI tests it on Ubuntu 24.04.
- The C++ package is tested with GCC on Linux and with Apple Clang on macOS in CI, and with MinGW GCC
  on Windows by hand.
- On macOS a library downloaded through a web browser is quarantined; remove the attribute with
  `xattr -d com.apple.quarantine`.
- Python is on PyPI (`pip install sysml`); the other packages are release assets, not on their
  language registries yet.

## Testing

- Generated conformance checks per language: every class, property and operation of the table is
  present, typed and dispatched.
- SysML Toolkit checks per language, on every CI platform, which fail rather than skip in CI.
- The Annex A regression test: invariants of the specification that hold whatever the SysML Toolkit
  computes, and the SysML Toolkit's known gaps, each with its reason.
- A differential test: every property of every element through the SysML Toolkit against its own
  closure-level export read as a payload.
- Expected failures: a test that meets a refusal by the SysML Toolkit is listed with the refused
  member; it fails when it starts to pass.
- The convenience examples: each of the 491 on the SysML Toolkit and the Pilot Implementation, in
  every language, against the contract's answer; a known deviation of a backend is listed with its
  reason, and fails when the backend starts to agree.
- Package checks: each package installed somewhere empty, read through, and its language's guide
  run against it.

## Next

- Newer SysML Toolkit releases, as they answer more (the procedure is in `abi/README.md`).
- Newer Pilot Implementation releases (the pin is `RELEASE`, `VERSION` and `ASSET_SHA256` in
  `java/src/org/openmbee/sysml/pilot/Pilot.java`).
- Publication on the other languages' registries (Python is on PyPI).
