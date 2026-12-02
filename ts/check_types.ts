// Compile-time gate: the generated interface hierarchy must type-check,
// including every multiple-inheritance diamond, and the ClassMap-keyed
// guard must narrow. Run: npx -p typescript tsc --noEmit --strict check_types.ts
import type {
  ActionUsage, AnyElement, Classifier, Feature, FlowUsage, Namespace,
  PartDefinition, PartUsage, TransitionUsage, Type, TypeMap, Usage,
} from "./classes.d.ts";

declare function is<K extends keyof TypeMap>(el: AnyElement, kind: K): el is TypeMap[K];
declare const el: AnyElement;

if (is(el, "PartDefinition")) {
  const d: PartDefinition = el;                 // narrowing works
  const c: Classifier = d;                      // upcast through the hierarchy
  const t: Type = d;
  const n: Namespace = d;
  const feats: Feature[] = d.ownedFeature;      // element-typed collection
  const name: string | null = d.declaredName;   // typed nullable scalar
  const abstract: boolean | null = d.isAbstract;
  void [c, t, n, feats, name, abstract];
}

if (is(el, "FlowUsage")) {
  // the diamond that broke Python C3: Connector × Step × Usage
  const u: Usage = el;
  const f: FlowUsage = el;
  void [u, f];
}

if (is(el, "TransitionUsage")) {
  const src: ActionUsage | null = el.source;    // element-typed reference
  void src;
}

if (is(el, "Classifier")) {
  const c: Classifier = el;                     // abstract kinds narrow too
  const t: Type = c;
  void t;
}

declare const pu: PartUsage;
const asUsage: Usage = pu;                       // interface extends chain
// @ts-expect-error — Definition is not assignable from PartUsage
const notDef: PartDefinition = pu;
void [asUsage, notDef];

// A payload model with the standard library as JSON: the library is optional and shared.
import type { Model, PayloadLibrary } from "./index.d.ts";
declare const ModelClass: typeof Model;
declare const LibraryClass: typeof PayloadLibrary;
declare const elements: Record<string, unknown>[];
const library: PayloadLibrary = new LibraryClass(elements);
const libraryCount: number = library.size;
const withLibrary: Model = ModelClass.fromFullJson(elements, { library });
const withoutLibrary: Model = ModelClass.fromFullJson(elements);
// @ts-expect-error — the library is a PayloadLibrary, not an element array
ModelClass.fromFullJson(elements, { library: elements });
void [libraryCount, withLibrary, withoutLibrary];
// find: an element by qualified name, whatever its visibility; resolve: from the root or a context.
const found: AnyElement | null = withLibrary.find("Scopes::Base::b");
const inherited: AnyElement | null = withLibrary.find("Scopes::Derived::b", true);
const resolved: AnyElement | null = withLibrary.resolve("b", found);
const fromRoot: AnyElement | null = withLibrary.resolve("Scopes::Base::a");
void [inherited, resolved, fromRoot];

// Convenience lists: a member applies to a list of a conforming type, and chains; element lists from the
// members are ElementLists.
import type { ElementList as Lists, PortUsage } from "./classes.d.ts";
declare const pdef: PartDefinition;
const pdefParts: Lists<PartUsage> = pdef.findParts("all");
const pdefOwnOnly: Lists<PartUsage> = pdef.findParts("all", "any", "none");
// @ts-expect-error — the libraries argument is "none", "user", or "all", not a Boolean
pdef.findParts("all", "any", true);
const pdefPorts: Lists<PortUsage> = pdefParts.findPorts();
const docs: string[] = pdefParts.findDocText();
declare const namespaces: Lists<Namespace>;
// @ts-expect-error — findParts applies to lists of types; a namespace is not one
namespaces.findParts();
void [pdefPorts, docs];

// Edits: the scoped form returns the report, the plain form the Edit; factories take a metaclass by name and
// return its interface; the properties an edit sets are writable, typed by what their setters take.
import type {
  AttributeUsage, Documentation, FeatureTyping, FeatureValue, LiteralInteger, LiteralRational, Membership,
  OwningMembership, Package, Redefinition,
} from "./classes.d.ts";
import type { Edit, EditReport, Finding, Quantity as QuantityType, Real as RealType, TextEdit } from "./index.d.ts";
declare const QuantityClass: typeof QuantityType;
declare const RealClass: typeof RealType;
declare const pkg: Package;
declare const vehicle: PartDefinition;
declare const mass: AttributeUsage;
declare const kilogram: AnyElement;
declare const twelve: bigint;                   // (no bigint literal: the check also runs for ES5)
declare const asyncBody: (e: Edit) => Promise<void>;

const report: EditReport | null = withLibrary.edit((e) => {
  e.createValue(vehicle, mass, new QuantityClass(1500, kilogram));
  e.createValue(pu, mass, 1800, { isDefault: true });
  e.createValue(vehicle, mass, new RealClass("0.5"));
  e.createValue(vehicle, mass, twelve);
  e.createValue(vehicle, mass, null);
  e.clearValue(pu, mass);
  e.set(vehicle, "declaredName", "Truck");
  // @ts-expect-error — the context is a namespace
  e.createValue(mass.owningMembership!, mass, 1);
});
const edits: TextEdit[] = report?.textEdits ?? [];
const findings: Finding[] = report?.findings ?? [];
const later: Promise<EditReport | null> = withLibrary.edit(asyncBody);
const open: Edit = withLibrary.edit();
const current: Edit | null = withLibrary.openEdit;
void [edits, findings, later, current];
// The edit's libraries setting: an option of both forms, read back from the edit.
import type { Libraries } from "./index.d.ts";
const wider: Edit = withLibrary.edit({ libraries: "user" });
const widerSetting: Libraries = wider.libraries;
const widerReport: EditReport | null = withLibrary.edit((e) => { e.abort(); }, { libraries: "all" });
const widerLater: Promise<EditReport | null> = withLibrary.edit(asyncBody, { libraries: "none" });
// @ts-expect-error — the libraries setting is none, user, or all
withLibrary.edit({ libraries: "standard" });
const libraryKind: string = pkg.findLibraryKind();
void [widerSetting, widerReport, widerLater, libraryKind];

const engine: PartDefinition = pkg.createMember("PartDefinition", { properties: { declaredName: "Engine", isAbstract: true } });
const part: PartUsage = vehicle.createMember("PartUsage", { properties: { declaredName: "engine" }, visibility: "private" });
const typing: FeatureTyping = part.newOwnedRelationship("FeatureTyping", { type: engine });
const member: OwningMembership = open.newOwnedRelationship(pkg, "OwningMembership", { visibility: "protected" });
const alias: Membership = pkg.newOwnedRelationship("Membership", { memberName: "Drive", memberElement: engine }, { edit: open });
const doc: Documentation = open.newOwnedRelatedElement(member, "Documentation", { body: "A part." });
const value: FeatureValue = mass.newOwnedRelationship("FeatureValue", { isDefault: true });
const literal: LiteralInteger = value.newOwnedRelatedElement("LiteralInteger", { value: 5 });
const rational: LiteralRational = value.newOwnedRelatedElement("LiteralRational", { value: new RealClass(2) });
const redefinition: Redefinition = mass.newOwnedRelationship("Redefinition", { redefinedFeature: mass });
mass.createValueIn(vehicle, 4, { edit: open });
mass.clearValueIn(vehicle);
pu.clearValue(mass);
void [alias, doc, literal, rational, redefinition];

vehicle.declaredName = "Truck";                 // a setter: an assignment within an edit
vehicle.declaredName = null;
vehicle.aliasIds = ["T"];
vehicle.isAbstract = true;
part.direction = "inout";                       // an enumeration literal by name
typing.type = engine;                           // an end takes an element of its type
typing.general = engine;                        // an end alias sets the end it names
redefinition.general = mass;                    // ... with the type of the end it names
const typeRead: Type | null = typing.type;      // reads keep their types
// @ts-expect-error — qualifiedName is derived: no setter
vehicle.qualifiedName = "Vehicles::Truck";
// @ts-expect-error — elementId is managed by the backend: no setter
vehicle.elementId = "x";
// @ts-expect-error — isAbstract is a Boolean
vehicle.isAbstract = "yes";
// @ts-expect-error — not a literal of FeatureDirectionKind
part.direction = "sideways";
// @ts-expect-error — a FeatureTyping's type is a Type, a package is not one
typing.type = pkg;
// @ts-expect-error — a Redefinition's general is the redefined feature: a Feature, a definition is not one
redefinition.general = vehicle;
// @ts-expect-error — isAbstract is a Boolean
pkg.createMember("PartDefinition", { properties: { declaredName: "Bad", isAbstract: "yes" } });
// @ts-expect-error — PartDefinition sets no such property
pkg.createMember("PartDefinition", { properties: { declaredNam: "Bad" } });
// @ts-expect-error — a part definition is not a relationship
pkg.newOwnedRelationship("PartDefinition");
// @ts-expect-error — only a relationship owns related elements
vehicle.newOwnedRelatedElement("LiteralInteger");
// @ts-expect-error — only a namespace creates members; a typing is a relationship, not a namespace
typing.createMember("PartUsage");
// @ts-expect-error — the membership of a member is an owning membership
pkg.createMember("PartUsage", { membership: "Membership" });
void typeRead;

// A value with its unit: findQuantity gives the number and the unit as written (an expression, or null);
// findUnit gives that expression alone.
import type { Expression } from "./classes.d.ts";
import type { Quantity } from "./index.d.ts";
declare const valueExpr: Expression;
const quantity: Quantity = valueExpr.findQuantity();
const amount: number | bigint | RealType = quantity.number;
const unitWritten: AnyElement | null = quantity.unit;
const unitAlone: Expression | null = valueExpr.findUnit();
void [amount, unitWritten, unitAlone];
