// Hand-written typings for the runtime (runtime.mjs / index.mjs).
// The generated interface surface lives in classes.d.ts.
import type {
  AnyElement, ClassMap, Feature, Namespace, OwnedRelatedElementMetaclass, OwnedRelationshipMetaclass,
  OwningMembershipMetaclass, Relationship, SettableMap, TypeMap, VisibilityKind,
} from "./classes.d.ts";

export type {
  AnyElement, ClassMap, FeatureDirectionKind, OwnedRelatedElementMetaclass, OwnedRelationshipMetaclass,
  OwningMembershipMetaclass, PortionKind, RequirementConstraintKind, SettableMap, StateSubactionKind,
  TransitionFeatureKind, TriggerKind, TypeMap, VisibilityKind,
} from "./classes.d.ts";

export class NotComputed extends Error {}
/** A specification member the backend does not answer for this element: the SysML Toolkit's
 * refusals (NotImplementedInToolkit), and an engine's. */
export class NotAnswered extends Error {}
export class NotImplementedInToolkit extends NotAnswered {}
/** A convenience member that gives no answer for this element by its contract (`invalid` in its OCL). */
export class Refused extends NotAnswered {}
/** The scopes of the convenience lists (a literal type and its constants). */
export type Scope = import("./classes.d.ts").Scope;
export declare const Scope: { readonly OWNED: "owned"; readonly INHERITED: "inherited"; readonly ALL: "all" };
/** The visibility filters of the convenience lists (a literal type and its constants). */
export type VisibilityFilter = import("./classes.d.ts").VisibilityFilter;
export declare const VisibilityFilter: { readonly ANY: "any"; readonly PROTECTED: "protected"; readonly PUBLIC: "public" };
/** Which libraries count (a literal type and its constants). For a convenience list, whose contributions
 * it keeps: none (the model's own elements only), user (a user's library packages too; the default), or
 * all (the standard library too). For an edit (`model.edit({ libraries })`), which library elements it
 * may change: none (the default), user (those of a user's library packages), or all (the standard
 * library's too). */
export type Libraries = "none" | "user" | "all";
export declare const Libraries: { readonly NONE: "none"; readonly USER: "user"; readonly ALL: "all" };
/** A literal's value from its tagged JSON; `*` is Infinity. */
export function decodeLiteral(raw: unknown): number | boolean | string;
/** A qualified name's segments as [written, name] pairs: separated by `::`, quoted names unescaped. */
export function splitQualifiedName(qualifiedName: string): [string, string][];
export class Gone extends Error {}
/** The engine behind a backend could not answer: it failed while computing a value, or it is not
 * available (not installed, not downloadable, or no suitable runtime). */
export class BackendError extends Error {}
/** Unresolved reference (SysML Toolkit @ref passthrough or dangling @id):
 * typed navigation throws — the SDK requires resolved models. */
export class UnresolvedReference extends Error {}
/** A change on a model whose backend does not edit (a payload model, an engine). */
export class ReadOnly extends Error {}
/** A read of an element the open edit creates: it is read after the edit commits. Within the edit,
 * changes may name it: set its properties, create elements in it, refer to it. */
export class Pending extends Error {}
/** A change called on an element without an `edit` option, or a property assigned, while the element's
 * model has no edit open. Nothing is collected. */
export class NoOpenEdit extends Error {}

/**
 * A real number as exact decimal text ("0.5", "1.5E3"), for a feature's value or a property's: written as
 * given. From a number, its shortest round-trip text; from a bigint, its digits; a whole number gets ".0"
 * (`new Real(2)` is the real 2.0, where the number 2 is the integer 2).
 */
export class Real {
  /** Decimal text, a finite number, or a bigint. */
  constructor(value: string | number | bigint);
  /** The decimal text, as the backend writes it. */
  readonly text: string;
  /** The decimal text. */
  toString(): string;
}

/** A number with a unit. createValue writes it: the unit an element of the library (SI::kilogram), or a unit
 * as findQuantity reads it, written by the backend in its notation (1500 [kg]); without a unit, the number
 * alone. findQuantity reads it: the number and the unit as written, the expression `kg` (a reference whose
 * referent is SI::kilogram) or `m/s`; null for a number without a unit. */
export class Quantity {
  constructor(number: number | bigint | Real, unit: AnyElement | null);
  /** The number: a number, a bigint or a Real, as for a value (a number, read). */
  readonly number: number | bigint | Real;
  /** The unit: an element of the library, or the unit as written, an expression; null for none. */
  readonly unit: AnyElement | null;
}

/** What a feature's value can be set to (createValue), each written by the backend in its notation: an
 * integer (a whole number up to 2^53, or a bigint), a real (any other number, or a Real), a Boolean, a
 * string, null, a Quantity, or an element (a reference to a feature). */
export type Value = number | bigint | Real | boolean | string | null | Quantity | AnyElement;

/** What a property is set to (Edit.set, an assignment, a new element's properties): a string, a Boolean, a
 * number, a bigint, a Real, an enumeration literal's name, null where the property may be absent, a list of
 * strings (aliasIds), or an element (for a relationship end). */
export type PropertyValue = string | boolean | number | bigint | Real | null | readonly string[] | AnyElement;

/** The edit a change called on an element goes into. */
export interface EditOptions {
  /** An edit of the element's model; omitted, the model's open edit (NoOpenEdit when there is none). */
  edit?: Edit | null;
}

/** The options of an edit (`model.edit`, `new Edit`). */
export interface OpenEditOptions {
  /** Which library elements the edit may change: "none" (the model's own elements only; the default),
   * "user" (a user's library packages too), or "all" (the standard library too). A change to any other
   * library element is refused. */
  libraries?: Libraries;
}

/** The kind of a value createValue gives. */
export interface ValueOptions {
  /** Whether the value is a default (`default =`); omitted, as the value replaced, or false for a new value. */
  isDefault?: boolean | null;
  /** Whether the value is initial (`:=`); omitted, as the value replaced, or false for a new value. */
  isInitial?: boolean | null;
}

/** The membership and the properties of a member createMember creates. */
export interface MemberOptions<K extends OwnedRelatedElementMetaclass = OwnedRelatedElementMetaclass> {
  /** The owning membership's concrete metaclass; omitted, a FeatureMembership for a feature in a type,
   * else an OwningMembership. */
  membership?: OwningMembershipMetaclass | null;
  /** The membership's visibility; omitted, the notation's default (public). */
  visibility?: VisibilityKind | null;
  /** The member's settable properties and ends. */
  properties?: SettableMap[K];
}

/** A change to a file's text, as an editor applies it: `start` and `end` are UTF-8 byte offsets into the
 * file's text before the commit (`start === end` for an insertion). */
export class TextEdit {
  constructor(file: string, start: number, end: number, text: string);
  /** The file (source unit) the edit is in. */
  readonly file: string;
  /** Where the replaced text starts, in UTF-8 bytes. */
  readonly start: number;
  /** Where the replaced text ends (exclusive). */
  readonly end: number;
  /** The text that replaces it. */
  readonly text: string;
}

/** A validation rule the changed model breaks that it did not break before: by its specification name where
 * it has one (`validateFeatureValueOverriding`). */
export class Finding {
  constructor(rule: string, element: AnyElement | null, message: string);
  /** The rule. */
  readonly rule: string;
  /** The element it concerns, when the backend names one. */
  readonly element: AnyElement | null;
  /** The backend's message. */
  readonly message: string;
}

/** A reference the commit moved to another element: a redefinition that comes to redefine the feature a
 * created redefinition puts in its place (references stay on their elements; redefinition is the one exception). */
export class MovedReference {
  constructor(referrer: AnyElement, property: string, oldTarget: AnyElement, newTarget: AnyElement | null);
  /** The element that carries the reference (a Redefinition). */
  readonly referrer: AnyElement;
  /** The property that holds it (redefinedFeature). */
  readonly property: string;
  /** The element it referred to before the commit. */
  readonly oldTarget: AnyElement;
  /** The element it refers to after the commit; from `check`, null where the commit creates it. */
  readonly newTarget: AnyElement | null;
}

/** What a commit did (or, from `check`, would do). */
export class EditReport {
  constructor(textEdits: TextEdit[], created: AnyElement[], removed: string[], findings: Finding[], moved?: MovedReference[]);
  /** The changes to the model's text, file by file, as an editor applies them. */
  readonly textEdits: TextEdit[];
  /** The elements the commit created (from `check`: none; they do not exist yet). */
  readonly created: AnyElement[];
  /** The elementIds of the elements the commit removed; their handles are gone. */
  readonly removed: string[];
  /** The validation rules the changed model breaks that it did not break before; the commit went through. */
  readonly findings: Finding[];
  /** The references the commit moved to another element. */
  readonly moved: MovedReference[];
}

/**
 * An open edit on a model (`Model.edit()`): collects changes, then checks, commits or aborts them. A new
 * element is pending until the commit: changes may name it, and reads of it throw Pending; after an abort
 * it is gone. Elements are given by the objects of this model, metaclasses by name.
 */
export class Edit {
  /** Open an edit on `model`, as `model.edit()` does. Throws ReadOnly on a backend that does not edit. */
  constructor(model: Model, options?: OpenEditOptions);
  /** The model this edit changes. */
  readonly model: Model;
  /** Which library elements the edit may change (none, user, or all). */
  readonly libraries: Libraries;
  /** Whether the edit collects changes: until it commits or aborts (a refused commit leaves it open). */
  readonly isOpen: boolean;
  /** The commit's report, once the edit has committed; null before. */
  readonly report: EditReport | null;
  /** Give `feature` its value in `ctx`, replacing the one there; only the value clause changes. `ctx` the
   * feature's owner: its own value; a definition or usage that has the feature: the value of its member
   * that redefines the feature, a new one if it has none. Omit `isDefault` and `isInitial` to keep the
   * kind of the value replaced (bound for a new value). */
  createValue(ctx: Namespace, feature: Feature, value: Value, options?: ValueOptions): void;
  /** Remove `feature`'s value in `ctx` (its own value when `ctx` is its owner); nothing, where it has none.
   * A member of `ctx` that held it stays. */
  clearValue(ctx: Namespace, feature: Feature): void;
  /** Set a property or a relationship end of `element`, as assigning it does (`element.declaredName =
   * "Truck"`); only the properties its metaclass sets (SETTERS), else a TypeError. */
  set(element: AnyElement, property: string, value: PropertyValue): void;
  /** Create a relationship `owner` owns (its new last ownedRelationship), with these properties; pending
   * until the commit. */
  newOwnedRelationship<K extends OwnedRelationshipMetaclass>(owner: AnyElement, metaclass: K, properties?: SettableMap[K]): ClassMap[K];
  /** Create an element the relationship `owner` owns (its new last ownedRelatedElement), with these
   * properties; pending until the commit. */
  newOwnedRelatedElement<K extends OwnedRelatedElementMetaclass>(owner: Relationship, metaclass: K, properties?: SettableMap[K]): ClassMap[K];
  /** Create a member of `ns`: a membership `ns` owns and the member in it. Returns the member, pending until
   * the commit; when the member is refused, the membership is taken back. */
  createMember<K extends OwnedRelatedElementMetaclass>(ns: Namespace, metaclass: K, options?: MemberOptions<K>): ClassMap[K];
  /** Remove `element`, with everything it owns and the membership that declares it. `cleanup` is called for
   * each element that refers to a removed one (references to what it owns first); without one, a removal of
   * an element that is referred to is refused at the commit. */
  remove(element: AnyElement, cleanup?: Cleanup): void;
  /** What committing would do, without changing the model; the edit stays open. */
  check(): EditReport;
  /** Apply every change, or none: on a refusal the model is unchanged and the edit stays open. */
  commit(): EditReport;
  /** Drop the changes and close the edit; the elements it was creating are gone. */
  abort(): void;
}
/** What a removal does with an element that refers to a removed one: called with the edit, the referrer (the
 * relationship that carries the reference), the property that holds it, and the removed element. It removes
 * the referrer, removes what holds it, or sets the property to another element. */
export type Cleanup = (edit: Edit, referrer: AnyElement, property: string, removed: AnyElement) => void;
/** A cleanup: remove the referrer, with this same cleanup (the declaration around it stays). */
export declare function removeReferrer(edit: Edit, referrer: AnyElement, property: string, removed: AnyElement): void;
/** A cleanup: remove the member declaration that holds the reference, with this same cleanup. */
export declare function removeReferringMember(edit: Edit, referrer: AnyElement, property: string, removed: AnyElement): void;
/** The member declaration that holds an element (edit.toml: referringMember). */
export declare function referringMember(element: AnyElement): AnyElement;
/** The model breaks the metamodel where a value is read: a reference to an element of the wrong
 * metaclass, such as a specialization whose general type is a package. Every backend throws it alike. */
export class InvalidModel extends Error {}

/**
 * The backend contract: everything the generated surface needs.
 * The protocol is defined over opaque per-backend element handles; an
 * id-keyed backend (payload, REST) uses element ids as its handles,
 * which is why this payload-backed runtime types them as string.
 */
export interface Backend {
  get(handle: string, prop: string): unknown;
  metaclass(handle: string): string;
  elementId(handle: string): string;
  resolve(qualifiedName: string): string | null | undefined;
  allHandles(): Iterable<string>;
  /** A specification operation by name, with its arguments; throws NotImplementedInToolkit when
   * the backend cannot evaluate it. */
  call(handle: string, op: string, args: readonly unknown[]): unknown;
  /** A convenience member (`member` is its FINDS row) with its arguments, defaults filled in;
   * throws NotAnswered when the backend cannot answer it, Refused when its contract gives none. */
  find(handle: string, member: readonly unknown[], args: readonly unknown[]): unknown;
  /** `find` on each element, a result per handle in order, for the members of an ElementList; a
   * backend without it is called once per element. */
  findEach?(handles: readonly string[], member: readonly unknown[], args: readonly unknown[]): unknown[];
  /** Open an edit (Edit) that may change the library elements `libraries` covers (default "none"); a
   * backend without it does not edit (ReadOnly). The edit calls below take values, properties, and reports
   * as the binding library's JSON text. */
  editBegin?(libraries?: Libraries): void;
  /** Drop the open edit's changes and close it. */
  editAbort?(): void;
  /** Collect a value of the feature `handle` in the context `place`. */
  editCreateValue?(handle: string, value: string, isDefault: boolean | null, isInitial: boolean | null, place: string | null): void;
  /** Collect the removal of the feature's value in the context `place`. */
  editClearValue?(handle: string, place: string | null): void;
  /** Collect the setting of a property or an end of the element. */
  editSet?(handle: string, property: string, value: string): void;
  /** Create an element `owner` owns through `containment`; its handle, pending until the commit. */
  editNewOwned?(owner: string, containment: "ownedRelationship" | "ownedRelatedElement", metaclass: string, properties: string): string;
  /** Take back the element the open edit created last. */
  editDiscard?(handle: string): void;
  /** What committing would do, as the report's JSON. */
  editCheck?(): string;
  /** Commit the open edit; the report's JSON. */
  editCommit?(): string;
}

/** A list of elements carrying the convenience members of its elements (generated in classes.d.ts):
 * `xs.findPorts()` is the elements' `findPorts()` in list order, list results concatenated (duplicates
 * kept), absent single results dropped. Every element list a convenience member returns is one; lift
 * any array with `ElementList.from(xs)`. `map` and `filter` give plain arrays. */
export type ElementList<T extends AnyElement = AnyElement> = import("./classes.d.ts").ElementList<T>;
export declare const ElementList: {
  new <T extends AnyElement = AnyElement>(...items: T[]): ElementList<T>;
  from<T extends AnyElement>(items: Iterable<T> | ArrayLike<T>): ElementList<T>;
  readonly prototype: ElementList;
};

/** A standard library read from a full-form interchange element array, such as the library JSON
 * published with the SDK. Index it once and pass it to any number of payload models: their
 * references into the library then resolve by the library's normative ids. */
export class PayloadLibrary {
  constructor(elements: ReadonlyArray<Record<string, unknown>>);
  /** The number of library elements. */
  readonly size: number;
}

/** With a library, an id or qualified name the payload does not hold is looked up in the library;
 * the library's elements are not the model's, so `allHandles` lists the payload's only. */
export class PayloadBackend implements Backend {
  constructor(elements: ReadonlyArray<Record<string, unknown>>, library?: PayloadLibrary | null);
  get(handle: string, prop: string): unknown;
  metaclass(handle: string): string;
  elementId(handle: string): string;
  resolve(qualifiedName: string): string | null;
  allHandles(): Iterable<string>;
  call(handle: string, op: string, args: readonly unknown[]): never;
  /** A payload answers no convenience member: throws NotAnswered. */
  find(handle: string, member: readonly unknown[], args: readonly unknown[]): never;
  findEach(handles: readonly string[], member: readonly unknown[], args: readonly unknown[]): never;
}

/** The SysML Toolkit, reached through the WebAssembly build of the binding library (abi/). */
export class ToolkitLibrary {
  /** Bytes, a fetch Response (browser), or a file path (Node). */
  static load(source: BufferSource | Response | string): Promise<ToolkitLibrary>;
  /** SYSMLV2_ABI_WASM, else the module the package carries, else the repository's build. Node only. */
  static loadDefault(): Promise<ToolkitLibrary>;
}

export class ToolkitError extends Error {}

export class ToolkitBackend implements Backend {
  /** Open a session over in-memory sources: unit name to text. The standard library, if the model
   * needs it: `librarySources` (its files, file name without directories to text) or, in Node, `libraryDir` (its
   * directory). It loads as a library: its elements are not among the model's and report
   * `isLibraryElement`. `library` is the WebAssembly module, by default the packaged one. */
  static open(options: {
    sources: Record<string, string>;
    librarySources?: Record<string, string>;
    libraryDir?: string;
    library?: ToolkitLibrary;
  }): Promise<ToolkitBackend>;
  close(): void;
  /** The model as full-form interchange JSON, from the SysML Toolkit's own emitter. With
   * `closures` (the default) the inheritance-aware properties carry the specification's values;
   * without, the owned side only, as the SysML Toolkit's command-line export writes them. */
  fullJson(options?: { closures?: boolean }): string;
  roots(): string[];
  get(handle: string, prop: string): unknown;
  metaclass(handle: string): string;
  elementId(handle: string): string;
  resolve(qualifiedName: string): string | null;
  allHandles(): Iterable<string>;
  call(handle: string, op: string, args: readonly unknown[]): unknown;
  find(handle: string, member: readonly unknown[], args: readonly unknown[]): unknown;
  findEach(handles: readonly string[], member: readonly unknown[], args: readonly unknown[]): unknown[];
  /** The edit calls (Edit uses them): the binding library collects the changes in the session's open edit. */
  editBegin(libraries?: Libraries): void;
  editAbort(): void;
  editCreateValue(handle: string, value: string, isDefault: boolean | null, isInitial: boolean | null, place: string | null): void;
  editClearValue(handle: string, place: string | null): void;
  editSet(handle: string, property: string, value: string): void;
  editNewOwned(owner: string, containment: "ownedRelationship" | "ownedRelatedElement", metaclass: string, properties: string): string;
  editDiscard(handle: string): void;
  editCheck(): string;
  editCommit(): string;
}

/** An engine that speaks the SDK's engine protocol (docs/engine-protocol.md), in a process (Node
 * only). Errors: a property the element's metaclass lacks reads as absent; a member the engine does
 * not answer throws NotAnswered; a reference it could not resolve throws UnresolvedReference; an
 * unknown element throws Gone; a failure inside the engine, an operation the metaclass does not
 * have, or an engine that cannot start throws BackendError. */
export class EngineBackend implements Backend {
  /** Start the engine `command` (the program and its arguments) and read a model with it: files and
   * directories (`paths`) and in-memory `sources` (unit name to text). `elaborate` asks for the
   * implied relationships; `library` names a standard library directory (default: the engine's). */
  static start(command: readonly string[], options?: {
    paths?: readonly string[];
    sources?: Record<string, string>;
    elaborate?: boolean;
    library?: string | null;
  }): Promise<EngineBackend>;
  /** The engine's name and version, as it announced them. */
  readonly engine: string;
  readonly version: string;
  /** What the engine said about opening the model (engine-specific). */
  readonly stats: Record<string, unknown>;
  /** Stop the engine's process. */
  close(): void;
  get(handle: string, prop: string): unknown;
  metaclass(handle: string): string;
  elementId(handle: string): string;
  resolve(qualifiedName: string): string | null;
  allHandles(): Iterable<string>;
  call(handle: string, op: string, args: readonly unknown[]): unknown;
  find(handle: string, member: readonly unknown[], args: readonly unknown[]): unknown;
  findEach(handles: readonly string[], member: readonly unknown[], args: readonly unknown[]): unknown[];
}

/** The SysML v2 Pilot Implementation, in a Java process (Node only): an EngineBackend. Its answers
 * are the Pilot's: the two implementations differ in places. */
export class PilotBackend extends EngineBackend {
  /** Read a model: files and directories of .sysml and .kerml files (`paths`), and in-memory
   * `sources` (unit name to text). With `elaborate` (the default), the Pilot adds the implied
   * relationships and implicit elements. The Pilot is SYSML_PILOT_HOME's, else the copy in the
   * user's cache, else the pinned release, downloaded there on the first use (about 130 MB);
   * `pilotHome`, or `pilotJar` and `pilotLibrary` together, name another. A Java 21 or newer
   * runtime runs it: `java`, else JAVA_HOME's, else the PATH's; `heap` is its maximum heap.
   * `server` names the SDK's Pilot engine jar (default: SYSML_PILOT_SERVER, else the package's). */
  static open(options?: {
    paths?: readonly string[];
    sources?: Record<string, string>;
    elaborate?: boolean;
    java?: string;
    heap?: string;
    pilotHome?: string;
    pilotJar?: string;
    pilotLibrary?: string;
    server?: string;
  }): Promise<PilotBackend>;
  /** The version of the Pilot that reads the model. */
  readonly pilotVersion: string;
  /** What opening took: the Pilot's version (`pilot`), `libraryMs`, `modelMs`, `resources`. */
  readonly stats: { pilot: string; libraryMs: number; modelMs: number; resources: number };
}

/** The standard library is not at hand: this copy carries no models, or the JSON could not be
 * downloaded and checked. */
export class LibraryUnavailable extends Error {}

/** The directory of the standard library models the npm package carries, for `libraryDir`. Node only. */
export function standardLibrary(): Promise<string>;

/** The standard library as full-form JSON, for PayloadLibrary: the file SYSML_LIBRARY_JSON names,
 * else the cached copy, downloaded from this version's GitHub release on the first call and checked
 * against the SHA-256 GitHub states for it. Resolves to the file's path. Node only. */
export function standardLibraryJson(options?: {
  version?: string;
  cacheDir?: string;
  fetch?: typeof globalThis.fetch;
}): Promise<string>;

export class Model {
  constructor(backend: Backend);
  /** A model read from a full-form interchange element array. With `library`, references into the
   * standard library resolve against it; its elements are not listed as the model's. */
  static fromFullJson(
    elements: ReadonlyArray<Record<string, unknown>>,
    options?: { library?: PayloadLibrary | null },
  ): Model;
  readonly backend: Backend;
  /** The edit open on this model, if any: the one changes called on its elements go into. */
  readonly openEdit: Edit | null;
  /** Open an edit on this model and return it: collect changes, then `check()` or `commit()` them, all
   * or none. One edit is open per model at a time; reads during it see the model as it was before it.
   * Throws ReadOnly on a backend that does not edit. `options.libraries`: which library elements the edit
   * may change (default "none": the model's own elements only). */
  edit(options?: OpenEditOptions): Edit;
  /** The scoped form with an asynchronous body: commits when the promise it returns resolves, aborts when
   * it rejects (or the body throws), and aborts and rethrows when the commit is refused. Resolves to the
   * commit's report; null when the body aborted the edit itself. */
  edit(body: (edit: Edit) => Promise<unknown>, options?: OpenEditOptions): Promise<EditReport | null>;
  /** The scoped form: calls `body(edit)`, commits when it returns, aborts when it throws, and aborts and
   * rethrows when the commit is refused. Returns the commit's report; null when the body aborted the edit
   * itself. */
  edit(body: (edit: Edit) => unknown, options?: OpenEditOptions): EditReport | null;
  element(id: string): AnyElement;
  /** Name resolution with visibility: from `context` (a namespace) by the specification's
   * Namespace::resolve, else the backend's resolution from the root. */
  resolve(name: string, context?: AnyElement | null): AnyElement | null;
  wrap(raw: unknown, at?: string): unknown;
  call(handle: string, metaclass: string, op: string, args: readonly unknown[]): unknown;
  /** A convenience member (`member` is its FINDS row), answered by the backend. */
  findMember(handle: string, metaclass: string, member: readonly unknown[], args: readonly unknown[]): unknown;
  /** The element a qualified name names, whatever its visibility, the same on every backend; with
   * `inherited`, also through inherited memberships. */
  find(qualifiedName: string, inherited?: boolean): AnyElement | null;
  /** A convenience member's arguments, checked, with their defaults filled in. */
  bind(member: readonly unknown[], args: readonly unknown[]): unknown[];
  /** A convenience member's answer from the backend's (element lists as ElementLists). */
  convert(member: readonly unknown[], raw: unknown, at: string): unknown;
  all(): IterableIterator<AnyElement>;
  /** The top-level namespaces: the elements without an owner that are namespaces. */
  roots(): AnyElement[];
}

/** Typed narrowing over the generated hierarchy: metaclass or ancestor. */
export function is<K extends keyof TypeMap>(
  el: unknown,
  kind: K,
): el is TypeMap[K];

export function elementsOfType<K extends keyof TypeMap>(
  model: Model,
  kind: K,
): TypeMap[K][];

export declare const PROPS: Record<
  string,
  Record<string, [shape: string, derived: 0 | 1]>
>;
/** Per metaclass: operation member name to [declaring class, specification name]. */
export declare const OPS: Record<
  string,
  Record<string, [declaringClass: string, specName: string]>
>;
export declare const HIERARCHY: Record<string, string[]>;
/** Per metaclass: convenience member name to [name, binding symbol suffix, params, result]. */
export declare const FINDS: Record<string, Record<string, [string, string, [string, string, unknown][], string]>>;
export declare const ABSTRACT: string[];
/** Per metaclass: the properties an edit sets (its settable properties, relationship ends and end aliases). */
export declare const SETTERS: Record<string, string[]>;
/** Per containment property: the metaclasses an edit creates in it (newOwnedRelationship,
 * newOwnedRelatedElement). */
export declare const FACTORIES: { ownedRelationship: OwnedRelationshipMetaclass[]; ownedRelatedElement: OwnedRelatedElementMetaclass[] };
