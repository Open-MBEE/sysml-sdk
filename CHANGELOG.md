# Changelog

## 0.3.2

On the SysML Toolkit `v0.14.0` (0.3.1 was on `v0.13.1`).

### Changed

- Built and tested against the SysML Toolkit's release `v0.14.0`, which answers more. On the
  specification's Annex A model, 2.2 % of the reads are refused (2.6 % on `v0.13.1`): `type`,
  `definition`, `behavior`, and `parameter` on action, state, calculation, case, and flow usages and
  their definitions, with the definition lists filtered from them (`actionDefinition`,
  `stateDefinition`, `calculationDefinition`, and their kin); the ends of associations and connection
  and interface definitions and the types they relate; the roles of requirements and cases
  (`actorParameter`, `stakeholderParameter`, `framedConcern`, `objectiveRequirement`); a flow's source
  output and target input features; and a viewpoint's stakeholders. Of the convenience examples, the
  SysML Toolkit answers 485 of 491 (471 before): every semantic list (`findActionsSemantic`,
  `findStatesSemantic`, and their kin) and the `findIsSemantic` tests answer now; the six still
  refused read the member lists of a definition with a public import in its body.
- A list of three or more values is built as KerML's sequence expression shapes it, right-nested pairs of
  `,` expressions, and its `argument` keeps every value (on `v0.13.1` a list was one `,` expression
  whose `argument` held only its first two values). The interchange ids of a list's values from the second
  on change with it, so a payload exported on an earlier release differs from one exported now wherever
  the model holds such a list: export the payloads again, and move the tools that exchange ids with the
  SDK to `v0.14.0` together.
- The skills' lists of what the SysML Toolkit refuses follow `v0.14.0`.
- Edits on the SysML Toolkit: members added to a KerML file are written (they answered `NotAnswered`,
  the toolkit having parsed the member text as SysML). The references the toolkit writes are spelled from
  the scope around the declaration that holds them, so they can come out qualified where a shorter name
  would resolve: an alias declared in `Creating` writes `alias Drive for Creating::Motor;`, a member
  added to a KerML class writes `class B :> Kernel::A`. The edit contract's documented text follows it.

## 0.3.1

On the SysML Toolkit `v0.13.1` (0.3.0 was on `v0.13.0`).

### Changed

- Built and tested against the SysML Toolkit's release `v0.13.1`, which answers more. On the
  specification's Annex A model, 2.6 % of the reads are refused (3.6 % on `v0.13.0`): `result` on
  every function and expression, the lists derived from an expression's owned relationships
  (`ownedElement`, `ownedFeature`, and their kin), `parameter` on expressions, and eleven derived
  properties wherever the property they are derived from answers (`step`, `flowEnd`, `allocation`,
  `view`, `individualDefinition`, a metadata usage's `metaclass` and `metadataDefinition`,
  `allocationDefinition`, `concernDefinition`, `renderingDefinition`, and `viewDefinition`).
  Of the convenience examples, the SysML Toolkit answers 471 of 491 (465 before):
  `findAllocationsSemantic`, `findAppliedMetadata`, `findMemberMetadata`, and `findTypeArgument`
  answer on every example now.
- The Python distributions on PyPI are the files attached to the GitHub release: publishing uploads
  them instead of building them again.
- Each language's skill describes editing in full: the calls on the edit and on the elements, values
  and their kinds, removal with cleanups, the errors, and what each backend does not write yet. The
  SysML Toolkit's edit limits in `STATUS.md` add two: a value keeps its kind on a declaration that
  exists, and a change that moves a reference is not written.

## 0.3.0

On the SysML Toolkit `v0.13.0` (0.2.0 was on `v0.12.0`) and the Pilot Implementation 0.63.1 (0.2.0 was on
0.62.0).

### Added

- Edits, in every language, on the SysML Toolkit backend. `model.edit()` opens an edit (one per
  model; reads during it see the model as it was before it); `check()` reports what a commit would do,
  `commit()` applies every change or none, `abort()` drops them; a scoped form commits when its block
  ends and aborts when it fails. The report gives the text edits, the elements created, the ids of the
  elements removed, and the validation rules the changed model breaks that it did not break before.
  After a commit, every element held before it is the same element, or raises `Gone`. A payload model
  raises `ReadOnly`; a change called on an element while no edit is open raises `NoOpenEdit`.
- Feature values as data: `create_value(ctx, feature, value)` and `clear_value(ctx, feature)` (`createValue`
  in Java and JavaScript, `CreateValue` in C#), also called on the context or, with `In`, on the
  feature. In the feature's owner, the feature's own value; in a definition or usage that inherits it,
  the value of its member that redefines the feature, added when there is none. Values are integers,
  reals (as exact decimal text), Booleans, strings, null, quantities (a number and a unit element) and
  references to features; bound, default or initial. A quantity's unit is a unit element, or a unit as
  `find_quantity()` reads it (a reference to a unit, or an expression of units such as `m / s`, written
  again); a quantity without a unit writes its number, so what `find_quantity()` reads is written back.
- The metamodel layer of edits: a setter for every property the specification stores and an edit can
  set, and for every relationship end (`vehicle.declaredName = "Truck"`, `typing.type = engine`;
  `setDeclaredName` in Java and C++); `new_owned_relationship` on every element and
  `new_owned_related_element` on a relationship (`newOwnedRelationship` in Java, JavaScript and C++),
  each with the new element's properties; and `create_member` on a namespace, which creates a member
  and its membership. A new element is pending until the commit: changes may name it, and reading it
  raises `Pending`. What each metaclass sets and creates is `edit-metamodel.json`, generated from
  `metamodel.json`.
- Edits on the Pilot Implementation backend, in every language: the same calls, made on the Pilot's model
  itself (its objects, not text). The Pilot writes no SysML text, so a commit's report has no text edits
  and the model changes in memory only. What a change touches is elaborated again as the Pilot elaborates
  a model (its implied relationships), new elements are completed as the Pilot's parser completes the
  elements it reads (a usage's composite default, a default multiplicity), elements keep their ids, and the
  findings are the Pilot validator's rules (`validateFeatureValueOverriding`). Every property an edit can
  set is set, and every kind of value (bound, default, initial) is written. The engine protocol gains the edit requests (`editBegin` to
  `editAbort`) and the error kind `pending`; an engine without them answers the first as a request it does
  not define, and the model raises `ReadOnly`.
- Removing elements, in every language and on both editing backends: `element.remove(cleanup=...)` or
  `edit.remove(element, cleanup)` (`remove` in Java, JavaScript and C++, `Remove` in C#) takes the element
  out with everything it owns and the membership that declares it. A cleanup is called for each element that
  refers to a removed one, the references to what the element owns first: a function of the edit, the
  referrer (the relationship that carries the reference), the property it feeds and the removed element,
  which removes the referrer, removes what holds it, or changes it. Two come with the SDK:
  `remove_referrer` (the typing, specialization, redefinition or import goes, the declaration stays) and
  `remove_referring_member` (the member declaration holding the reference goes). Without a cleanup, a
  removal of an element that is referred to is refused at the commit ("still referred to"); `check` shows
  what a removal would take with it. The engine protocol gains `editRemove` and `referencesTo`.
- The edit contract as data: `edit.toml` (the changes, their pre- and post-conditions in OCL), with
  `edit-examples.toml` (33 examples and 51 scripts, each a model, changes, and what follows), exported for
  the other languages as `edit.json`. Every language runs them on every backend that edits, and decides by
  reading the model back: the contract's postconditions for the examples, each script's reads (among them
  `{ valueOf, in, is }`, the value a feature has in a place), the elements a removal takes with it, and that
  every owning membership owns one element. The text lines an example or script lists are what a backend
  that writes text writes; they are checked there as documentation, which a mismatch marks as out of date.
- `tools/edit_sweep.py`: sets every property the edit layer sets, and every relationship end to an element
  of every metaclass its type allows, on an element of every concrete metaclass (the models in
  `data/edit-suite`, one SysML and one KerML file), each case on a model opened afresh, and sorts the
  outcomes: applied (read back equal), refused, not answered (with the backend's reason), wrong, failed.
  It counts coverage by metaclass and property, value, multiplicity and target. It runs by hand, not in
  the tests. `tools/edit_sweep_structure.py` does the same for creating and removing: every rule of the
  ownership typing (which elements may own which relationships, what a membership must own) at its most
  general concrete metaclasses, each concrete metaclass created where the models have one, and every
  metaclass, every kind of reference, and an owner of a referenced element removed, each without a cleanup
  and with each standard one. Both need the specification's `KerML.xmi` and `SysML.xmi` (`SYSML_SPEC_REFS`). A run can stop and go on later: each case is
  recorded as it finishes, and the same command goes on where a stopped run left off (`--hours` bounds a sitting,
  `--fresh` starts over); on the Pilot Implementation a run keeps one engine.
- The commit report's `moved` (`MovedReference`: the referrer, the property, and the old and the new target): the
  references a commit moved to another element. References stay on the elements they refer to; the one
  exception is a redefinition. When an edit creates a redefinition, so that a type owns a feature redefining a
  feature F, a redefinition of F by a feature of a type that specializes it, where F is no longer inherited,
  comes to redefine the new feature (redefinition takes the redefined feature out of what is inherited, KerML
  8.3.3.3.8). The Pilot Implementation moves it; the SysML Toolkit answers `NotAnswered` for such a change.
- Convenience members for cases and requirements: `findSubject()` and `findObjective()` (the subject, or the
  objective, owned or inherited, from the library at the latest: the specification's `subjectParameter` and
  `objectiveRequirement`), and `findActors()` and `findStakeholders()`, scoped like the kind lists (with
  scope all and libraries all, `actorParameter` and `stakeholderParameter`); `find_subject` and so on in Python
  and C++, `FindSubject` in C#. They read the memberships that declare them, which both backends answer: on
  the SysML Toolkit they answer where it refuses the specification's `objectiveRequirement`, `actorParameter`,
  and `stakeholderParameter`. 18 examples, on a model of cases and requirements.
- The edit contract refuses a new relationship whose owner would be its source end and is not of that end's type in
  the relationship's metaclass: a type that owns a specialization is its specific, so a subclassification owned by a
  feature is refused (its subclassifier is a classifier). `edit-metamodel.json` gives each relationship's source
  end (`sourceEnd`). A port definition's conjugate (`ConjugatedPortDefinition`, `PortConjugation`) is not created:
  it is implied and comes with its port definition (`notCreated`).
- On the Pilot Implementation, a feature takes at most one value: a second `FeatureValue` is refused, as on the
  SysML Toolkit.
- `findLibraryKind()` (`find_library_kind` in Python and C++, `FindLibraryKind` in C#) on every element: which
  kind of library package it is in, `none` (the model's own), `user` (a user's library package), or `standard`, as
  a string. It is the first convenience member that answers an enumeration literal.
- An edit's libraries: `model.edit(libraries=...)` (`Libraries`: `none` by default, the model's own elements
  only; `user`, a user's library packages too; `all`, the standard library too). A change to a library element
  the edit's setting does not cover is refused, naming the setting that would allow it. The binding library
  gains `sysmlv2_edit_set_libraries`, and the engine protocol's `editBegin` the field `libraries`.
- The engine protocol gains `unload` (optional): the engine drops its model and waits for another `open`. The
  Pilot engine keeps its standard library loaded for the next model, so a client that reads model after model
  (the edit sweeps, case after case) starts one engine, not one per model.
- Java: the jar is an OSGi bundle, `org.openmbee.sysml`: it exports its three packages (`org.openmbee.sysml`,
  `org.openmbee.sysml.classes`, `org.openmbee.sysml.pilot`), imports nothing outside the JDK, and needs Java 21.
  Checked in an OSGi framework (Apache Felix 7.0.5): the bundle starts, and both the SysML Toolkit backend and the
  Pilot backend open and read a model through it.
- JavaScript: the entry point `sysml/json`, for an application that only reads models from interchange JSON:
  the runtime and the generated tables, without the SysML Toolkit backend, the standard library loader, the
  engine and the Pilot. Those reach Node's modules where they run in Node, and a browser bundler warns about
  them even when they are never called; `sysml` itself is unchanged and still runs the SysML Toolkit in a
  browser.
- `InvalidModel` (`InvalidModelException` in Java and C#, `invalid_model` in C++): a reference to an
  element of the wrong metaclass, such as a specialization of a package or a typing by one, raises it on
  every backend, naming the property and the reason. The SysML Toolkit refuses such a reference, which
  raised `NotImplementedInToolkit` as if the read were not implemented; the binding library now reports
  it with its own status, 11. A typed read checks that a reference is to an element of the property's
  type, so a payload raises it too, where it returned the element (Python and JavaScript), threw a cast
  error (Java and C#), or threw `wrong_kind` (C++).
- `findQuantity()` (`find_quantity` in Python and C++, `FindQuantity` in C#), a convenience member on an
  expression: a number with the unit it is written in, as a `Quantity` of the number and the unit as
  `findUnit` gives it. `1500 [kg]` gives 1500 and the reference `kg`; `-5 [kg]` gives -5 (the sign is
  folded into the number); `3 [m/s]` gives 3 and the expression `m/s`; a number without a unit (`0.5`)
  gives no unit. It refuses anything that is not a number literal (`2 * x`, `count [kg]`, a string). The
  number is an `int` or `float` in Python, a `number` in JavaScript, a `Long` or `Double` in Java, a
  `long` or `double` in C#, and a `Literal` in C++. The engine protocol carries it as
  `{"number": <a literal>, "unit": <an element or null>}`.

### Changed

- The convenience lists' `library` argument (a Boolean) is `libraries` (`Libraries`: `none`, `user`, `all`):
  `library=True` is `libraries="all"`, and `library=False`, the default, is `libraries="user"`; `none` is new,
  the model's own elements only, leaving out what a user's library packages contribute too. The definition
  lists (`find_part_defs()` and their kin) take it as well, and by default now leave out the standard
  library's definitions a namespace imports, as the other lists leave out what the standard library's types
  contribute: `libraries="all"` brings them back.
- A user's library package is not edited by default on the SysML Toolkit either, as the edit contract says
  and the Pilot Implementation did: `model.edit(libraries="user")` edits it.
- Built and tested against the SysML Toolkit's release `v0.13.0` (was `v0.12.0`). Nothing the SDK
  reads changed: the Annex A reads by outcome and the operations the SysML Toolkit runs are the same.

- The Pilot Implementation backend runs the Pilot's release `2026-09.1`, version 0.63.1 (was `2026-08`,
  0.62.0): the SDK downloads `jupyter-sysml-kernel-0.63.1.zip` into the user's cache on first use, beside
  any 0.62.0 copy there.

- `findUnit()` gives the unit as written: the expression in the brackets, where it gave the element a
  single unit reference names. `1500 [kg]` gives the reference `kg`, whose `referent` is `SI::kilogram`
  (the old answer); `3 [m/s]` gives the expression `m/s`, where it refused; and a unit written on a
  value that is not a number literal (`count [kg]`) is given too. A value without a unit answers as
  before: none for a literal, refused for anything else. Its type is an `Expression` in every language.

- In Java, C# and C++, `MultiplicityRange::valueOf` returns a `Literal`, as `findUpperBound` does, so
  that it can answer `*`: `Literal.Unbounded` (`Unbounded` in C++), else the bound's integer. It
  returned a `Long`, a `long?` and a `std::optional<std::int64_t>`.

- `setDeclaredName` (and the `declaredName` setter) accepts an empty name (`''` is a name, KerML 8.2.2.3) and
  no name (`declaredName` is `[0..1]`), where it refused both. The SysML Toolkit answers `NotAnswered` for them.
- On the SysML Toolkit, an edit the toolkit cannot write is not answered (`NotAnswered`), where it was
  refused as if the contract forbade it: a reference to an element without a name, a change to an element
  the text does not write so as to allow it, an empty name, a comment body holding `*/`, text the toolkit
  writes for a value, type or redefined feature that it does not parse back, and a reference the toolkit
  cannot spell so that it reaches its target, or that the change would make another reference's name
  resolve to another element in the text (the model itself is consistent). A removal that would leave an
  element referring to a removed one is still refused.

### Fixed

- `remove_referring_member` (`removeReferringMember`) removes the declaration that refers: an alias, not
  the package around it; a dependency or a specialization declared on its own, where it failed with "no
  member declaration holds"; the usage that subsets or redefines a feature chain (`part x :> y.z`), not the
  chain alone; and a connector whose end refers (`connection c connect a to b`), not the end alone.
- On the Pilot Implementation: a removal's cleanup gets each reference once, by the property an edit sets
  (a typing's `type`, not `target` or `general`), and only the references the specification stores: the
  Pilot keeps some derived values in stored fields (a connection definition's `source` and `target`, from
  its ends' types), which made `remove_referring_member` take a whole connection definition with an end
  typed by the removed element; setting an enumeration attribute that had no value (a
  `direction`, a `portionKind`) works, where the commit failed, and so does creating a parameter or an
  expression, whose direction the Pilot sets as it completes it; removing a relationship declared as a member
  (a dependency, a specialization declared on its own) removes its membership too; and a commit that fails
  reports the original error.
- `MultiplicityRange::valueOf` answers on the SysML Toolkit, where every call failed with an internal
  error, and gives `*` on the Pilot Implementation, where it answered -1 for `*` and -2 for no value.
  `*` is `math.inf` in Python and `Infinity` in JavaScript, as in the convenience members' bounds.
- `evaluate(target)` raises `NotImplementedInToolkit`, naming the values, where the SysML Toolkit gives
  its result as values rather than as the literal expressions the specification describes; it failed
  with an internal error.
- The known limitations are current, in `STATUS.md`, rechecked on the SysML Toolkit `v0.13.0`; the
  README pointed to the list in this changelog, which describes `v0.10.0`.

### The SysML Toolkit backend, for now

- The toolkit edits text through a few operations. Until it takes values and members as data, the
  binding library builds them as the toolkit's own syntax, has its printer write them, and inserts the
  text; after the commit it reads every new element back, and answers `NotAnswered` where the toolkit
  wrote something else. Until the toolkit reports a complete change map, the binding library pairs the
  elements before and after a commit by their declarations' places in the text.
- On an element of the model, the toolkit sets the declared name, a comment's body and a relationship
  end written as a name; setting another property answers `NotAnswered`. A body it sets reads back with
  white space after it (`NotAnswered`), and member text for a KerML file is not taken (`NotAnswered`).

## 0.2.0

On the SysML Toolkit `v0.12.0` (0.1.1 was on `v0.10.2`).

### Added

- The convenience contract as data, in preparation of the `find` members: `convenience.toml` gives
  the members by kind (features, and members through any membership) and by definition kind as three
  templates, and the others one by one, each with its signature and its semantics in OCL over
  specification properties and operations;
  `tools/extract_convenience.py` expands them into `convenience.json` (312 members), checks every name
  their OCL uses against `metamodel.json`, and spells each member in every language.
  `convenience-examples.toml` gives every member an example (456, over ten small models, with the
  answer); a test checks on each backend that the elements the examples name are in their models.
- The convenience members in every language, beside the specification's: `find_parts()`,
  `find_part_defs(scope)`, `find_upper_bound()` and the others (`findParts` in Java and JavaScript,
  `FindParts` in C#), with `Scope` (owned, inherited, all) and `VisibilityFilter` (any, protected,
  public) arguments and the contract's defaults. The SysML Toolkit answers them through the binding
  library, and the Pilot Implementation through the SDK's Pilot engine, each by the member's OCL over
  its own model; a payload backend does not answer them (`NotAnswered`). Where the contract gives no
  answer (the literal of an expression that is not one), a member raises `Refused`
  (`RefusedException` in Java and C#, `refused` in C++), a kind of `NotAnswered`. On the examples, the
  Pilot Implementation answers all 456; the SysML Toolkit answers 430 and does not answer 26, where it
  does not answer what the members read: `type` on action, state, calculation, case, allocation and
  flow usages and on enumeration values (15), a metadata usage's `metaclass` (4), the member lists of
  a definition with a public import in its body (6), and an operator expression's `ownedFeature` (1).
  Where an answer from the Pilot Implementation contradicts
  the specification, the examples list it as that backend's deviation (`deviates`), with the
  reason: four, where its `supertypes()` keeps implied specializations or gives a conjugated type
  none. The engine protocol has the `find` request and
  the `invalid` error for them.
  - A definition list (`find_part_defs(Scope.ALL)` and the others) gives each definition once, as
    the specification's `member` does, though an alias or a second import makes it a member again.
    Outside the owned scope a member or definition list is in the backend's order: it reads the
    specification's `membership` or `member`, whose order the specification does not define, and
    the backends differ (the SysML Toolkit gives the owned memberships first, the Pilot
    Implementation the imported ones).
  - A list of features with the inherited scope gives the inherited features whose owning type the
    type specializes (`specializes()`, which the SysML Toolkit does not answer yet): a feature that a
    supertype imports is inherited by name (the member lists have it) but is not a feature of the
    type, as the specification's `featureMembership` since KERML11-191. The all scope
    is the owned features followed by the inherited ones. A conjugated port definition's features
    are its original's.
  - Converting a value into another unit is not part of the members yet.
  - Name-keyed definition maps, one per definition kind: `find_part_defs_by_name(scope)`
    (`findPartDefsByName` in Java and JavaScript, `FindPartDefsByName` in C#) gives the part
    definitions under every name and short name they are members by, an alias's included, in the
    backend's order of `membership`: a `dict` in Python, a `Map` in JavaScript, a `java.util.Map` in Java, an
    `IReadOnlyDictionary` (a `NameMap<T>`) in C#, and a `NameMap<T>` in C++ (a vector of name and
    element pairs, with `find` and `contains`). A name that names two different definitions (a
    connection definition and a view definition with one name, which the backends load) is refused,
    naming both. The engine protocol carries a map as `[name, element]` pairs.
  - In Java, C# and C++, a literal's value (`findLiteral`) and the bounds (`findLowerBound`,
    `findUpperBound`) are a `Literal`: an integer, a real, a Boolean, a string, or the unbounded `*`
    (a sealed interface of records in Java, a record with nested cases in C#, a `std::variant` with
    `Unbounded` in C++), read by kind (`asLong()`, `AsLong()`) or by a switch over the cases; an
    absent bound is null. Java's `findLiteral(Long.class)` and C#'s `FindLiteral<long>()` read the
    value as the type given. Python and JavaScript answer their own values (`*` is `math.inf` and
    `Infinity`).
  - Every member carries its contract as a doc comment, so that editors show it on hover: Javadoc,
    C# XML documentation, JSDoc in `classes.d.ts`, docstrings in the Python stubs, and Doxygen. It
    says what the member answers, each parameter with its default, the shape of the answer, and when
    the member is refused: by its contract (`Refused`) where its definition can give no answer, and by
    the backend (`NotAnswered`) where the backend cannot answer what it reads.
- Convenience members over lists: every element list a convenience member returns carries the
  members of its elements, so calls chain (`pkg.find_part_defs(Scope.ALL).find_parts()`). The list's
  answer is the elements' answers in list order, list results concatenated and absent single results
  dropped; if the member refuses for one element, the call refuses. Members that answer a Boolean, a
  number or a literal stay on the elements. Python and JavaScript have `ElementList`, a list (an
  `Array`) subclass; Java a typed list per element class (`PartUsageList`, …, on `ElementList`); C#
  extension methods on `IEnumerable` of each member's class (`ElementLists`); C++ the template
  `ElementList<T>`, a `std::vector<T>`. Any list of elements lifts into one (`ElementList(xs)`,
  `ElementList.from(xs)`, `new TypeList(types)`). The backends answer a list together where they can:
  the engine protocol has the `findEach` request, one round trip per list.
- The convenience members in the documentation: each language's guide has a section on them, run
  against the release packages like the rest of the guide's code; the README introduces them; and the
  skills for coding agents teach them, and the Pilot backend, with what each backend answers. Each
  release carries the convenience reference, `sysml-sdk-reference-<version>.html`: every member with
  its signature in the five languages, its definition in OCL, its examples, and what each backend
  answers on them.
- `Model.find(qualifiedName, inherited)`: the element a qualified name names, whatever its visibility,
  the same on every backend: each segment a member of the namespace before it through its owned
  memberships (aliases included) and, with `inherited`, its inherited ones; quoted names with KerML's
  escapes. `Model.resolve(name, context)`: name resolution from a namespace, the specification's
  `Namespace::resolve`; without a context, `resolve` is the backend's resolution from the root, as
  before. `Model.split_qualified_name` (`splitQualifiedName`, `SplitQualifiedName`) splits a qualified
  name into its segments. The convenience members' internal entry point on the model is now
  `findMember` in Java, JavaScript and C#.
- A third backend in every language: the SysML v2 Pilot Implementation
  (`Systems-Modeling/SysML-v2-Pilot-Implementation`, release `2026-08`, version 0.62.0), run in
  Java. It reads `.sysml` and `.kerml` files and in-memory sources with its own standard library, adds
  the implied relationships and implicit elements to both (or not, with `elaborate` false; the
  Pilot's own elaboration leaves the library out, so the engine elaborates it, once per library
  loaded), and computes
  properties and operations with its own code, behind the same classes as the other backends:
  `Model.from_pilot` and `sysml.pilot.PilotBackend` in Python, `PilotBackend.open` in JavaScript
  (Node) and Java, `PilotBackend.Open` in C#, `PilotBackend::open` in C++ (`<sysml/pilot.hpp>`). On
  the specification's Annex A model it reads every property the SDK declares for each of the 30,220
  elements of the elaborated model without a failure.
- Where the Pilot runs: in the program's process in Java (in a class loader of its own), in Python
  through JPype (the `pilot` extra: `pip install "sysml[pilot]"`), and in C++ through JNI when
  compiled with `SYSML_PILOT_JNI`; otherwise in a Java process the backend starts and exchanges one
  JSON request and answer per line with. The SDK's Pilot engine that serves both,
  `sysml-pilot-server.jar`, is inside the Java SDK and carried by the Python, npm, NuGet and C++
  packages.
- The Pilot is not part of any package. `SYSML_PILOT_HOME` names one (a Pilot jar and its
  `sysml.library`); otherwise the release the SDK is pinned to is downloaded on the first use (about
  130 MB), checked against its pinned SHA-256, and kept in the user's cache, which all languages
  share. It needs a Java 21 or newer runtime.
- The Pilot reads its standard library once per Java runtime: a closed model's Pilot instance, with
  the model taken out of it, serves the next model opened with the same Pilot and library. Opening a
  small model then takes well under a second instead of about ten. This applies where models share a
  runtime (in Java, through JPype, and through JNI); with a Java process per backend, each process
  reads the library again. The answers are those of a fresh Pilot, except where the Pilot's
  elaboration of a model added an element inside a library feature, which later models then see
  (rare). `SYSML_PILOT_KEEP_LIBRARY=0` gives every model a fresh library.
- The Pilot engine can answer the convenience members through a plugin jar compiled against the
  Pilot (`SYSML_PILOT_PLUGIN`), whose bodies read the Pilot's own properties and utilities where they
  give a member's answer, or run the plugin's bodies beside its own and refuse a call, naming both
  answers, wherever the two differ (`SYSML_PILOT_CONVENIENCE=compare`). Without a plugin it answers
  as before. The engine protocol has the `diagnostics` request; the Pilot engine answers it with how
  it answers the members and, in compare mode, the counts per member, which it also writes to the
  file `SYSML_PILOT_DIAGNOSTICS` names.
- `BackendError` (`BackendException` in Java and C#, `backend_error` in C++): the engine behind a
  backend failed, or is not available.
- `EngineBackend` in every language: any engine that speaks the SDK's engine protocol (one JSON request
  and answer per line over its standard input and output, `docs/engine-protocol.md`) runs as a
  process behind the same classes. The Pilot backend is built on it.
- `NotAnswered` (`NotAnsweredException` in Java and C#, `not_answered` in C++): a member the backend
  does not answer for this element. `NotImplementedInToolkit` is now a kind of it, so one handler
  covers every backend's refusals; code that catches `NotImplementedInToolkit` is unchanged.

### Changed

- Built and tested against the SysML Toolkit's release `v0.12.0` (was `v0.10.2`). On the
  specification's Annex A model 3.6 % of all property reads are refused (12.8 % on `v0.10.2`): the
  inherited and imported member lists, `type`, connector ends, the `subjectParameter` of requirements
  and cases and the results of operator and invocation expressions are answered now. Every one of
  the 103 operation declarations has a body (33 before), among them `specializes`,
  `isCompatibleWith`, `allSupertypes` and `supertypes(...)`; a call still refuses where the SysML
  Toolkit lacks the evidence for its answer.
- Interchange-visible changes of the SysML Toolkit `v0.12.0` that reach the SDK's models: a usage that
  declares no multiplicity, where SysML gives it the default `[1..1]`, owns a `Multiplicity` member
  without bounds whose subsetting of `Base::exactlyOne` is implied (an `individual` definition one of
  `Base::zeroOrOne`), as the Pilot Implementation writes it; operator and invocation expressions own
  their result parameter, an implied relationship, and are typed by the invoked function; the trigger
  of `accept ... at`, `after` and `when` is the payload parameter's value. The query examples read
  such a default multiplicity member as no declaration, so their answers are unchanged.
- The specification's XMI files are no longer in the repository. `tools/extract_metamodel.py`
  downloads them from the OMG on its first run, checks them against the hashes in
  `vendor/sysml-toolkit/PIN.json`, and keeps them in `vendor/sysml-toolkit/spec-refs/`, which git
  ignores. `metamodel.json` and everything generated from it are unchanged.
- The SysML Toolkit backend keeps a library directory's standard library loaded for the rest of the
  process once a model has been opened with it, so opening models one after another no longer loads
  the library again each time: on small models an open takes about 0.01 s instead of 0.16 s, and the
  first read of a model's implied relationships about half as long. This needs the SysML Toolkit's
  library cache, which it keeps in `SYSMLV2_CACHE_DIR`, `$XDG_CACHE_HOME/sysmlv2` or
  `$HOME/.cache/sysmlv2`; on Windows, where `HOME` is usually not set, set `SYSMLV2_CACHE_DIR`. The
  library stays in memory (about 110 MB) until the process ends.
- The SysML Toolkit backend, in every language, keeps each answer it has read until the model is
  closed: a property read, or an operation call with the same arguments, asked again is answered from
  memory (a refusal is asked again). An open model does not change, so the answers stay right.
  Members that ask one question per element pay for each element once: the
  `find_..._defs_semantic(scope)` members call `specializes` on every type they consider, and on the
  specification's Annex A model `find_attribute_defs_semantic(Scope.ALL)` on `SimpleVehicleModel`
  takes about 2 s the first time and no measurable time when asked again.

### Fixed

- `resolve` without a context, on the SysML Toolkit and in every language, finds only the names the
  model gives. It found an unnamed element under the name of what it references (an unnamed
  `satisfy spec by v` as `v::spec`), through the toolkit's compatibility lookup; the binding library
  now uses the toolkit's semantic one.

## 0.1.1

On the SysML Toolkit `v0.10.2` (0.1.0 was on `v0.10.0`).

### Changed

- The SysML Toolkit backend runs on `Open-MBEE/sysml-toolkit` `v0.10.2`. Sessions on the standard
  library build and answer sooner, and the SysML Toolkit's fixes reach the SDK: an unnamed usage that
  only references another feature (`satisfy R by x;`, `assert c;`) no longer answers a simple name; a
  feature with no value of its own takes the value of a feature it subsets when the two must be
  equal; `satisfy requirement : R by x;` is checked against `R`'s constraints; a valued redefinition
  of a feature chain (`attribute :>> chassis.mass = 2.5 [kg];`) supplies its value when the chain is
  read through the redefining part. The answers and refusals the SDK reports for the specification's
  Annex A model are the same as with `v0.10.0`.

## 0.1.0

The first release.

### Added

- The SDK for Python, JavaScript/TypeScript, Java, C# and C++, generated from one table of the
  KerML and SysML metamodels (175 metaclasses, every property and every operation under its
  specification name).
- Two backends in every language: the OpenMBEE SysML Toolkit (`Open-MBEE/sysml-toolkit`
  `v0.10.0`), through the binding library, and full-form interchange JSON payloads.
- Properties are read through the SysML Toolkit's checked reader, by their specification names,
  owned or derived. It answers what it can derive completely and refuses the rest with its
  reason, raised as `NotImplementedInToolkit`; a value the SysML Toolkit cannot vouch for is
  never passed on.
- Specification operations are evaluated through the SysML Toolkit's operation entry point, by
  their declaration. Their parameters and results have the specification's types in every language
  (an element list, one element, a Boolean, text); `resolve` returns the Membership the
  specification defines.
- The binding library for Windows x64, Linux x64, macOS on Apple silicon and on Intel, and
  WebAssembly.
- A full-form JSON export of a model read by the SysML Toolkit, at the closure level (inherited and
  imported members included) or the owned-side level.
- Packages: a Python wheel per platform with the binding library inside, and an sdist; an npm
  package with the WebAssembly build inside; a jar for JDK 21 and later, a NuGet package and a C++
  header archive, each with the binding library of Windows x64, Linux x64 and macOS (Apple silicon
  and Intel) inside; the binding library per platform on its own. The jar copies its library out
  on first use, .NET finds the NuGet package's, and a C++ program the one beside its executable;
  `SYSMLV2_ABI` overrides them all. Every package that carries the binding library also carries the
  notices of what it compiles in: `THIRD-PARTY-NOTICES.txt` for the SysML Toolkit and the Rust
  crates, and `RUST-STANDARD-LIBRARY-NOTICES.html` for the Rust standard library.
- The same runtime surface in every language: the members of the metaclass `Element` on any element
  (`name`, `owner`, `qualifiedName`, ..., `effectiveName()`), a model's elements (`all()`), those of
  one metaclass, and its top-level namespaces; the elements of one model compare and hash by their
  element id. The SysML Toolkit backend reads the standard library from a directory in every
  language, and in JavaScript also from the library's files given as sources, in a browser as well.
  A model file or library directory that does not exist is named in the error.
- The standard library at hand in every language, as the first step of a program: every package
  carries its models (`standard_library()` in Python, `standardLibrary()` in JavaScript,
  `StandardLibrary.directory()` in Java, `StandardLibrary.Directory()` in C#, and in C++
  `sysml::standard_library()` for the archive's `sysml.library/` copied beside the program), and
  `standard_library_json()` and its counterparts download the library JSON from the release on their
  first call, check it against the SHA-256 GitHub states for it, and keep it in a cache all languages
  share (C++ reads the cache, and downloads nothing). `SYSML_LIBRARY_JSON`, `SYSML_LIBRARY_DIR` (C++)
  and `SYSML_CACHE_DIR` name other places. The packages that carry the models declare their license
  as Apache-2.0 AND EPL-2.0.
- The standard library, `sysml_library-<version>.zip`, in the two forms the backends read: the
  library models as the SysML v2 release has them (`sysml.library/`, for the SysML Toolkit), and the
  library as full-form JSON written by the SysML Toolkit under the element ids KerML 9.1 and
  SysML 9.1 prescribe for the library (`sysml.library.full.json`), with `PayloadLibrary` in every
  language: read it once and pass it with a payload model, and the model's references into the
  library resolve against it. Its elements are not listed as the model's. Both are licensed under
  the Eclipse Public License 2.0, as the library models are, not under the SDK's Apache-2.0; the
  archive's NOTICE names the source and the copyright holders.
- A guide per language (`examples/<language>/README.md`) with the code that reads a model through
  the SysML Toolkit and from a JSON export, ready to copy, and the first queries; the package checks
  run that code against the installed packages.
- A skill per language for coding agents (`skills/`), with tested helper functions that read what
  the model states where the SysML Toolkit refuses a derived property (types, inherited features,
  bound values, multiplicities, connector ends, subjects, initial and reachable states).
- Query examples (`examples/queries/`): reachable states and shortest trigger sequences, bills of
  materials, attribute roll-ups, connectivity and requirement checks over two example models and the
  specification's Annex A vehicle, in every language, each printing the same report. Through the
  SysML Toolkit a report stops at the first read the SysML Toolkit refuses and says so; through a
  payload it runs in full.
- Tests: where the SysML Toolkit does not answer a member yet, the test that needs it is an expected
  failure, listed with the member and the reason in `python/tests/toolkit_gaps.py`; it fails when it
  starts to pass, and when it stops on anything else.

### Known limitations

What the SysML Toolkit does not compute completely is refused with `NotImplementedInToolkit`;
nothing in this list returns an invented value through the SysML Toolkit backend. Where the
SysML Toolkit answers differently from the specification, it is listed here.

The SysML Toolkit backend:

- **Much of what builds on inheritance is refused.** The checked reader does not answer yet the
  inherited and computed member lists (`feature`, `inheritedFeature`, `inheritedMembership`,
  `featureMembership`, `member`, `membership`, `importedMembership`, `endFeature`, `input`, `output`,
  `usage` and the usage lists built on them), a feature's `type` and `featuringType` in most cases,
  `definition` and the kind-specific definitions (`partDefinition`, `itemDefinition`, ...),
  `parameter`, connector ends (`sourceFeature`, `targetFeature`, `connectorEnd`), the parameters of
  requirements and cases (`subjectParameter`, `actorParameter`, `stakeholderParameter`), and the
  `result` of expressions and functions. On the specification's Annex A
  model with the library, 12.7 % of all property reads are refused. The relationships these are
  derived from are answered: `ownedTyping`, `ownedSubclassification`, `ownedSubsetting`,
  `ownedRedefinition`, `ownedFeature` and `ownedMember` (the guides show how to read them).
- **A part of the specification operations is evaluated:** 33 of the 103 operation declarations,
  among them `resolve`, `resolveLocal`, `resolveGlobal`, `resolveVisible`, `effectiveName()`,
  `effectiveShortName()`, `inheritedMemberships(...)`, `supertypes(...)` and `evaluate(...)`. The
  others, such as `isCompatibleWith`, `specializes` and `allSupertypes`, raise
  `NotImplementedInToolkit`.
- **Some references do not resolve** that should, in the specification's own example model among
  others (19 references there): names that meet through recursive imports. Reading them raises
  `UnresolvedReference`.
- **`isVariable` and `mayTimeVary` of many features, and `isConstant` of some, are refused.**
- **Conditional operands are built as the expressions themselves.** The second operand of `and`,
  `or`, `implies` and `??`, and the branches of `if`, are the operand expressions, where the
  specification wraps each in a reference to it.

A payload, and the SysML Toolkit's JSON export:

- **A payload holds what its writer wrote.** The SysML Toolkit's export is written by its
  compatibility path, not by the checked reader: it writes a value for properties the checked
  reader refuses, and where the SysML Toolkit has no value, a stand-in the payload backend reads as
  the answer (null or an empty list). Only the SysML Toolkit backend can say that a member is not
  computed.
- **An alias hides the membership of the feature it names from inheritance:** in the export, a
  specialization of a type that has a feature `x` and `alias ax for x;` inherits the membership
  `ax`, but not the membership of `x` itself.
- **Exports made with the SysML Toolkit's command-line tool** are written at the owned-side level:
  the inherited and imported member lists are empty and the inheritance-aware properties list only
  what an element owns. The SDK's own export writes the closure level by default.
- **An unresolved reference in an export** is carried by elements the SysML Toolkit adds for it,
  which appear in the owner's `ownedRelationship`.
- **An export contains the model's own elements, not the standard library's.** Reading a reference
  into the library raises `UnresolvedReference` unless the payload model is given the library JSON.
  A model exported without the library loaded refers to library names by ids that resolve nowhere.
- **The library JSON holds each library element's own side.** Its inherited and imported member
  lists are empty, and properties such as `feature` list owned members only: the SysML Toolkit
  exports the library only as a compact array, and its full-form completion of that array writes the
  owned side. References inside the library that do not resolve carry the SysML Toolkit's recovery
  annotations.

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
