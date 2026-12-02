// Edits: changing a model, the edit contract (edit.toml) in JavaScript.
//
//   const report = model.edit((e) => {
//     e.createValue(vehicle, mass, new Quantity(1500, kilogram));  // Vehicle's own mass
//     e.createValue(car, mass, 1800);                               // car's mass, which car inherits
//     e.set(vehicle, "declaredName", "Truck");
//   });
//   console.log(report.textEdits);
//
// Each change is also a method of the element it is called on, and a property setter is an assignment;
// without the `edit` option, they go into the model's open edit:
//
//   model.edit(() => {
//     car.createValue(mass, 1800);       // or: mass.createValueIn(car, 1800)
//     vehicle.declaredName = "Truck";
//   });
//
// Creating elements. The metamodel layer creates what an element owns, as the specification stores it:
// `newOwnedRelationship` on any element, `newOwnedRelatedElement` on a relationship, each with the new
// element's properties. The convenience layer creates a member and its membership in one call:
//
//   model.edit(() => {
//     const engine = vehicles.createMember("PartDefinition", { properties: { declaredName: "Engine" } });
//     const part = vehicle.createMember("PartUsage", { properties: { declaredName: "engine" } });
//     part.newOwnedRelationship("FeatureTyping", { type: engine });
//   });
//
// A new element is pending until the edit commits: changes may name it (set its properties, create in it,
// refer to it), and reading it throws Pending. After the commit it is the element created; after an abort,
// Gone. What each metaclass sets and creates is the contract's table (edit-metamodel.json; SETTERS and
// FACTORIES in meta.mjs). A metaclass is given by its name.
//
// An edit changes the model's own elements only, unless it is opened with a wider `libraries` setting:
// `model.edit({ libraries: "user" })` may also change the elements of a user's library packages,
// `{ libraries: "all" }` the standard library's too. A change to any other library element is refused.
//
// An edit collects changes; `check()` reports what committing them would do, `commit()` applies all of
// them or none, `abort()` drops them. The scoped form, `model.edit(body)`, commits when the body returns
// and aborts when it throws. Reads during an edit see the model as it was before it. One edit is open per
// model at a time; a change called on an element without the `edit` option while none is open throws
// NoOpenEdit.
//
// Values are data, never text: a number (a whole one, up to 2^53, is an integer; any other a real), a
// bigint (an integer), a Real (a real, written exactly as its text), a Boolean, a string, null, a Quantity
// (a number and a unit element), or an element (a reference to a feature). After a commit every element
// held before it is the same element, or throws Gone when the commit removed it.

import { FACTORIES, HIERARCHY, NOT_CREATED, SETTERS } from "./meta.mjs";
// This module and the runtime import each other; the runtime's bindings are used only when called.
import { Libraries, Model, NoOpenEdit, Pending, Quantity, ReadOnly, is } from "./runtime.mjs";

const SETS = new Map(Object.entries(SETTERS).map(([mc, names]) => [mc, new Set(names)]));
// What each call takes: what it creates, and what the contract refuses to create (the backend refuses it).
const CREATES = {
  ownedRelationship: new Set([...FACTORIES.ownedRelationship, ...NOT_CREATED.ownedRelationship]),
  ownedRelatedElement: new Set([...FACTORIES.ownedRelatedElement, ...NOT_CREATED.ownedRelatedElement]),
};

/** Whether the metaclass sets the property through an edit (edit-metamodel.json): a settable property, or
 * a relationship end (by its name, or by the name of an end it redefines). */
export function settable(metaclass, property) {
  return SETS.get(metaclass)?.has(property) ?? false;
}

const isElement = (v) => v !== null && typeof v === "object" && v.$model instanceof Model && typeof v.$handle === "string";

/** A value as an error message names it (an element by its metaclass and handle: one the open edit creates
 * has no name to read yet). */
function what(v) {
  if (isElement(v)) return `a ${v.$metaclass} (element ${v.$handle})`;
  if (typeof v === "string") return JSON.stringify(v);
  if (typeof v === "bigint") return `${v}n`;
  if (v === null || typeof v !== "object") return String(v);
  return v.constructor?.name ? `a ${v.constructor.name}` : "an object";
}

/** A handle as the binding library's JSON takes it: a number. */
const jsonHandle = (h) => (/^\d+$/.test(h) ? h : JSON.stringify(h));

/** The options object of a change: absent, or an object with no other keys than `allowed`. */
function options(opts, allowed, where) {
  if (opts == null) return {};
  if (typeof opts !== "object" || Array.isArray(opts) || isElement(opts))
    throw new TypeError(`${where}: the options are an object, not ${what(opts)}`);
  for (const k of Object.keys(opts))
    if (!allowed.includes(k)) throw new TypeError(`${where}: no option ${k} (${allowed.join(", ")})`);
  return opts;
}

/** A Boolean option, or null when omitted. */
function flag(v, name, where) {
  if (v == null) return null;
  if (typeof v !== "boolean") throw new TypeError(`${where}: ${name} is a Boolean, not ${what(v)}`);
  return v;
}

/** A metaclass given by its name ("PartUsage"). */
function metaclassName(m, where) {
  if (typeof m !== "string") throw new TypeError(`${where}: a metaclass is given by its name ("PartUsage"), not ${what(m)}`);
  return m;
}

const DECIMAL = /^-?(?:\d+(?:\.\d+)?|\.\d+)(?:[eE][+-]?\d+)?$/;

/** A real literal's text: a whole number gets a fraction, so that it is written as a real. */
const realText = (text) => (/[.eE]/.test(text) ? text : `${text}.0`);

/**
 * A real number as exact decimal text ("0.5", "1.5E3"), for a feature's value or a property's: written as
 * given. From a number, its shortest round-trip text; from a bigint, its digits; a whole number gets ".0"
 * (`new Real(2)` is the real 2.0, where the number 2 is the integer 2).
 */
export class Real {
  /** @param {string | number | bigint} value Decimal text, a finite number, or a bigint. */
  constructor(value) {
    let text;
    if (typeof value === "string") {
      if (!DECIMAL.test(value)) throw new TypeError(`Real: not a decimal number: ${JSON.stringify(value)}`);
      text = value;
    } else if (typeof value === "number") {
      if (!Number.isFinite(value)) throw new RangeError(`Real: ${value} has no literal`);
      text = String(value);
    } else if (typeof value === "bigint") {
      text = value.toString();
    } else {
      throw new TypeError(`Real: decimal text, a number or a bigint, not ${what(value)}`);
    }
    /** The decimal text, as the backend writes it. */
    this.text = realText(text);
    Object.freeze(this);
  }

  /** The decimal text. */
  toString() { return this.text; }
}

/** A change to a file's text, as an editor applies it: `start` and `end` are UTF-8 byte offsets into the
 * file's text before the commit (`start === end` for an insertion). */
export class TextEdit {
  constructor(file, start, end, text) {
    /** The file (source unit) the edit is in. */
    this.file = file;
    /** Where the replaced text starts, in UTF-8 bytes. */
    this.start = start;
    /** Where the replaced text ends (exclusive). */
    this.end = end;
    /** The text that replaces it. */
    this.text = text;
    Object.freeze(this);
  }
}

/** A validation rule the changed model breaks that it did not break before: by its specification name
 * where it has one (`validateFeatureValueOverriding`). */
export class Finding {
  constructor(rule, element, message) {
    /** The rule. */
    this.rule = rule;
    /** The element it concerns, when the backend names one; else null. */
    this.element = element;
    /** The backend's message. */
    this.message = message;
    Object.freeze(this);
  }
}

/** What a commit did (or, from `check`, would do). */
/** A reference the commit moved to another element: a redefinition that comes to redefine the feature a
 * created redefinition puts in its place (references stay on their elements; redefinition is the one
 * exception). `newTarget` is null from `check` where the commit creates it. */
export class MovedReference {
  constructor(referrer, property, oldTarget, newTarget) {
    this.referrer = referrer;
    this.property = property;
    this.oldTarget = oldTarget;
    this.newTarget = newTarget;
    Object.freeze(this);
  }
}

export class EditReport {
  constructor(textEdits, created, removed, findings, moved = []) {
    /** The changes to the model's text, file by file, as an editor applies them. */
    this.textEdits = textEdits;
    /** The elements the commit created (from `check`: none; they do not exist yet). */
    this.created = created;
    /** The elementIds of the elements the commit removed; their handles are gone. */
    this.removed = removed;
    /** The validation rules the changed model breaks that it did not break before; the commit went through. */
    this.findings = findings;
    /** The references the commit moved to another element (MovedReference). */
    this.moved = moved;
    Object.freeze(this);
  }
}

/** A number's value as the binding library takes it: an integer or a real, as text. */
function numberJson(n, where) {
  if (typeof n === "bigint") return `{"integer":"${n}"}`;
  if (n instanceof Real) return `{"real":${JSON.stringify(n.text)}}`;
  if (typeof n !== "number") throw new TypeError(`${where}: a number is a number, a bigint or a Real, not ${what(n)}`);
  if (!Number.isFinite(n)) throw new RangeError(`${where}: ${n} has no literal`);
  if (Number.isSafeInteger(n)) return `{"integer":"${n}"}`;
  return `{"real":${JSON.stringify(realText(String(n)))}}`;
}

/** A handle in the report: a number in the binding library's JSON, a decimal string in this SDK. */
function reportHandle(h) {
  if (typeof h === "string") return h;
  if (!Number.isSafeInteger(h) || h < 0) throw new Error(`an edit report names the element ${h}, which is not a handle`);
  return String(h);
}

/** An open edit on a model (`Model.edit()`): collects changes, then checks, commits or aborts them. */
/** A cleanup: remove the referring element (the typing, the specialization, the redefinition, the import),
 * with this same cleanup; the declaration around it stays (`part car : Vehicle` becomes `part car`). */
export function removeReferrer(edit, referrer, property, removed) {
  edit.remove(referrer, removeReferrer);
}

/** The member declaration that holds `e`: from `e` upward, the nearest that is an import owned by a
 * namespace, or that is not a relationship, not an expression, and not owned through a feature value or a
 * parameter membership (edit.toml: referringMember). */
export function referringMember(e) {
  let x = e;
  while (x != null) {
    const owner = is(x, "Relationship") ? x.owningRelatedElement : null;
    if ((is(x, "Import") || (is(x, "Membership") && !is(x, "OwningMembership")))
        && owner != null && is(owner, "Namespace") && !is(owner, "Expression")) return x;
    const rel = x.owningRelationship;
    const connectorEnd = rel != null && is(rel, "EndFeatureMembership") && rel.owningRelatedElement != null
      && is(rel.owningRelatedElement, "Connector");
    if (!is(x, "Expression") && rel != null && is(rel, "OwningMembership") && !is(rel, "FeatureValue")
        && !is(rel, "ParameterMembership") && !connectorEnd) return x;
    x = owner ?? rel;
  }
  throw new Error(`remove: no member declaration holds ${what(e)}`);
}

/** A cleanup: remove the member declaration that holds the reference (the feature typed by the removed
 * element, the definition that specializes it, the member whose value refers to it, the import), with this
 * same cleanup. */
export function removeReferringMember(edit, referrer, property, removed) {
  edit.remove(referringMember(referrer), removeReferringMember);
}

export class Edit {
  #model;
  #backend;
  #open = true;
  #report = null;
  #libraries = "none";
  /** The handles of the elements the edit removes (with what they own): a cleanup is not called for a
   * reference from one of them, and a removal inside one is not staged again. */
  #removing = new Set();

  /** Open an edit on `model`, as `model.edit()` does, with its options (`libraries`: which library elements
   * it may change, "none" by default). Throws ReadOnly on a backend that does not edit. */
  constructor(model, opts) {
    if (!(model instanceof Model)) throw new TypeError(`Edit: an edit is opened on a Model, not ${what(model)}`);
    const { libraries = "none" } = options(opts, ["libraries"], "edit");
    if (!Object.values(Libraries).includes(libraries))
      throw new TypeError(`edit: libraries is one of ${Object.values(Libraries).join(", ")}, not ${what(libraries)}`);
    const backend = model.backend;
    if (typeof backend?.editBegin !== "function")
      throw new ReadOnly(`${backend?.constructor?.name ?? "this backend"}: this backend does not edit`);
    this.#model = model;
    this.#backend = backend;
    this.#libraries = libraries;
    backend.editBegin(libraries);
    model.openEdit = this;
  }

  /** The model this edit changes. */
  get model() { return this.#model; }

  /** Which library elements the edit may change: "none" (the model's own elements only), "user" (a user's
   * library packages too), or "all" (the standard library too). */
  get libraries() { return this.#libraries; }

  /** Whether the edit collects changes: until it commits or aborts (a refused commit leaves it open). */
  get isOpen() { return this.#open; }

  /** The commit's report, once the edit has committed; null before. */
  get report() { return this.#report; }

  #close() {
    this.#open = false;
    if (this.#model.openEdit === this) this.#model.openEdit = null;
  }

  #requireOpen() {
    if (!this.#open) throw new Error("the edit is closed (committed or aborted)");
  }

  #handle(e, where) {
    if (!isElement(e) || e.$model !== this.#model) throw new TypeError(`${where}: an element of this model, not ${what(e)}`);
    return e.$handle;
  }

  /** A feature's value as the binding library takes it: JSON, elements by handle. */
  #value(v) {
    const where = "createValue";
    if (v === null) return '{"null":true}';
    if (typeof v === "boolean") return `{"boolean":${v}}`;
    if (typeof v === "string") return `{"string":${JSON.stringify(v)}}`;
    if (typeof v === "number" || typeof v === "bigint" || v instanceof Real) return numberJson(v, where);
    if (v instanceof Quantity && v.unit == null) return numberJson(v.number, `${where}: Quantity`);
    if (v instanceof Quantity) {
      const unit = jsonHandle(this.#handle(v.unit, `${where}: Quantity's unit`));
      return `{"quantity":{"number":${numberJson(v.number, `${where}: Quantity`)},"unit":${unit}}}`;
    }
    if (isElement(v)) return `{"reference":${jsonHandle(this.#handle(v, where))}}`;
    throw new TypeError(`${where}: not a value: ${what(v)} (a number, a bigint, a Real, a Boolean, a string, null, ` +
      "a Quantity or an element)");
  }

  /** A property's value as the binding library takes it: JSON, an element as {"@id": handle}. */
  #data(v, where) {
    if (v === null) return "null";
    if (typeof v === "boolean" || typeof v === "string") return JSON.stringify(v);
    if (typeof v === "number") {
      if (!Number.isFinite(v)) throw new RangeError(`${where}: ${v} has no literal`);
      return JSON.stringify(v);
    }
    if (typeof v === "bigint") return v.toString();
    if (v instanceof Real) return JSON.stringify(v.text);
    if (Array.isArray(v)) return `[${v.map((x) => this.#data(x, where)).join(",")}]`;
    if (isElement(v)) return `{"@id":${jsonHandle(this.#handle(v, where))}}`;
    throw new TypeError(`${where}: not a property value: ${what(v)}`);
  }

  /** A new element's properties as the binding library takes them: a JSON object (an undefined value is
   * left out). */
  #properties(properties, where) {
    if (properties == null) return "{}";
    if (typeof properties !== "object" || Array.isArray(properties) || isElement(properties))
      throw new TypeError(`${where}: the properties are an object of property names and values, not ${what(properties)}`);
    const entries = Object.entries(properties).filter(([, v]) => v !== undefined);
    return `{${entries.map(([k, v]) => `${JSON.stringify(k)}:${this.#data(v, `${where} ${k}`)}`).join(",")}}`;
  }

  /**
   * Give `feature` its value in `ctx`, replacing the one there; only the value clause changes. `ctx` the
   * feature's owner: the feature's own value. `ctx` a definition or usage that has the feature (owned or
   * inherited): `ctx`'s member that redefines the feature takes the value, or a new one is added
   * (`attribute :>> mass = 1800;`). Omit `isDefault` and `isInitial` to keep the kind of the value
   * replaced (bound for a new value).
   */
  createValue(ctx, feature, value, opts) {
    const { isDefault, isInitial } = options(opts, ["isDefault", "isInitial"], "createValue");
    this.#requireOpen();
    const c = this.#handle(ctx, "createValue");
    const h = this.#handle(feature, "createValue");
    this.#backend.editCreateValue(h, this.#value(value), flag(isDefault, "isDefault", "createValue"),
      flag(isInitial, "isInitial", "createValue"), c);
  }

  /** Remove `feature`'s value in `ctx` (its own value when `ctx` is its owner); nothing, where it has none.
   * A member of `ctx` that held it stays, as a redefinition without a value. */
  clearValue(ctx, feature) {
    this.#requireOpen();
    const c = this.#handle(ctx, "clearValue");
    this.#backend.editClearValue(this.#handle(feature, "clearValue"), c);
  }

  /**
   * Set a property of `element` (the contract's setters): what assigning it within an edit does,
   * `element.declaredName = "Truck"`, `typing.type = engine`. A settable property takes a string, a
   * Boolean, a number, a bigint, a Real, an enumeration literal's name, or null where it may be absent
   * (`aliasIds` a list of strings); an end takes an element, which may be one the edit creates. Renaming
   * an element of the model makes the references to it follow.
   */
  set(element, property, value) {
    this.#requireOpen();
    const h = this.#handle(element, "set");
    if (typeof property !== "string" || !settable(element.$metaclass, property))
      throw new TypeError(`${element.$metaclass}.${String(property)} is not set through an edit (edit-metamodel.json)`);
    this.#backend.editSet(h, property, this.#data(value, `set ${property}`));
  }

  #new(owner, containment, mc, properties, where) {
    this.#requireOpen();
    const h = this.#handle(owner, where);
    return this.#model.element(this.#backend.editNewOwned(h, containment, mc, this.#properties(properties, where)));
  }

  /**
   * Create a relationship `owner` owns (its new last ownedRelationship): a concrete relationship metaclass
   * (a membership, a typing, a specialization, an import), by name, with these properties and ends.
   * Pending until the commit; a structure the edit leaves incomplete (a membership without its member) is
   * refused at the commit.
   */
  newOwnedRelationship(owner, metaclass, properties) {
    const mc = metaclassName(metaclass, "newOwnedRelationship");
    if (!CREATES.ownedRelationship.has(mc))
      throw new TypeError(`newOwnedRelationship: ${mc} is not a concrete relationship metaclass`);
    return this.#new(owner, "ownedRelationship", mc, properties, "newOwnedRelationship");
  }

  /** Create an element the relationship `owner` owns (its new last ownedRelatedElement): the member of a
   * membership, the value of a feature value; a concrete metaclass, by name. Pending until the commit. */
  newOwnedRelatedElement(owner, metaclass, properties) {
    const mc = metaclassName(metaclass, "newOwnedRelatedElement");
    if (!CREATES.ownedRelatedElement.has(mc))
      throw new TypeError(`newOwnedRelatedElement: ${mc} is not a concrete metaclass`);
    return this.#new(owner, "ownedRelatedElement", mc, properties, "newOwnedRelatedElement");
  }

  /**
   * Create a member of the namespace `ns`: a membership `ns` owns and the member in it
   * (newOwnedRelationship, then newOwnedRelatedElement), the member with `properties`. `membership`
   * omitted: the one the textual notation gives, a FeatureMembership for a feature in a type, else an
   * OwningMembership. `visibility`: the membership's (omitted, the notation's default). Returns the member,
   * pending until the commit; when the member is refused, the membership is taken back.
   */
  createMember(ns, metaclass, opts) {
    const { membership, visibility, properties } = options(opts, ["membership", "visibility", "properties"], "createMember");
    const mc = metaclassName(metaclass, "createMember");
    let kind = membership;
    if (kind == null) {
      const feature = mc === "Feature" || (HIERARCHY[mc] ?? []).includes("Feature");
      kind = feature && is(ns, "Type") ? "FeatureMembership" : "OwningMembership";
    }
    const m = this.newOwnedRelationship(ns, kind, visibility == null ? {} : { visibility });
    try {
      return this.newOwnedRelatedElement(m, mc, properties);
    } catch (x) {
      this.#backend.editDiscard(m.$handle);
      throw x;
    }
  }

  /** Remove `element`, with everything it owns and the membership that declares it. For each element that
   * refers to a removed one and stays, `cleanup(edit, referrer, property, removed)` is called first (for the
   * references to what the element owns, deepest first, then for those to the element); it changes the edit
   * as it wants (`removeReferrer`, `removeReferringMember`, or code of its own). Without a cleanup, a
   * reference left to a removed element refuses the commit. A removal inside an element the edit already
   * removes changes nothing. */
  remove(element, cleanup) {
    this.#requireOpen();
    const h = this.#handle(element, "remove");
    if (cleanup != null && typeof cleanup !== "function")
      throw new TypeError(`remove: a cleanup is a function (edit, referrer, property, removed), not ${what(cleanup)}`);
    if (this.#removing.has(h)) return;
    let gone;
    try {
      gone = removedWith(element);
    } catch (x) {
      // An element the edit creates: the backend refuses it (take it back with discard).
      if (x instanceof Pending) this.#backend.editRemove(h);
      throw x;
    }
    for (const g of gone) this.#removing.add(g.$handle);
    if (cleanup != null) {
      for (let i = gone.length - 1; i >= 0; i--) {
        const x = gone[i];
        for (const r of JSON.parse(this.#backend.referencesTo(x.$handle))) {
          const referrer = this.#model.element(reportHandle(r.referrer));
          if (this.#removing.has(referrer.$handle)) continue;
          cleanup(this, referrer, r.property, x);
        }
      }
    }
    this.#backend.editRemove(h);
  }

  #reportOf(raw) {
    const r = JSON.parse(raw);
    const element = (h) => this.#model.element(reportHandle(h));
    return new EditReport(
      (r.textEdits ?? []).map((t) => new TextEdit(t.file, t.start, t.end, t.text)),
      (r.created ?? []).map(element),
      [...(r.removed ?? [])],
      (r.findings ?? []).map((f) => new Finding(f.rule, f.element == null ? null : element(f.element), f.message)),
      (r.moved ?? []).map((x) => new MovedReference(element(x.referrer), x.property, element(x.oldTarget),
        x.newTarget == null ? null : element(x.newTarget))),
    );
  }

  /** What committing would do, without changing the model; the edit stays open. */
  check() {
    this.#requireOpen();
    return this.#reportOf(this.#backend.editCheck());
  }

  /** Apply every change, or none: on a refusal the model is unchanged and the edit stays open. On success
   * the edit closes; its report is also `report`. */
  commit() {
    this.#requireOpen();
    const raw = this.#backend.editCommit();
    this.#close();
    this.#report = this.#reportOf(raw);
    return this.#report;
  }

  /** Drop the changes and close the edit; the elements it was creating are gone. Nothing, once closed. */
  abort() {
    if (!this.#open) return;
    try {
      this.#backend.editAbort();
    } finally {
      this.#close();
    }
  }
}

/** What removing `element` removes, parents before children: the element, what it owns (not the
 * relationships the backend implies), and its owning relationship when that owns only it. */
function removedWith(element) {
  const out = [element];
  const seen = new Set([element.$handle]);
  for (let i = 0; i < out.length; i++) {
    const x = out[i];
    for (const r of x.ownedRelationship ?? []) {
      if (r.isImplied === true || seen.has(r.$handle)) continue;
      seen.add(r.$handle);
      out.push(r);
    }
    if (is(x, "Relationship"))
      for (const c of x.ownedRelatedElement ?? []) {
        if (seen.has(c.$handle)) continue;
        seen.add(c.$handle);
        out.push(c);
      }
  }
  const owning = element.owningRelationship;
  if (owning != null && (owning.ownedRelatedElement ?? []).length === 1) out.unshift(owning);
  return out;
}

/** The edit a change called on `element` goes into: `edit` if given (an edit of the element's model), else
 * the model's open edit. */
export function editFor(element, edit, where) {
  if (!isElement(element)) throw new TypeError(`${where}: called on ${what(element)}, not an element`);
  const model = element.$model;
  if (edit != null) {
    if (!(edit instanceof Edit) || edit.model !== model)
      throw new TypeError(`${where}: an edit of this element's model, not ${what(edit)}`);
    return edit;
  }
  if (typeof model.backend?.editBegin !== "function")
    throw new ReadOnly(`${where}: ${model.backend?.constructor?.name ?? "this backend"}: this backend does not edit`);
  if (model.openEdit == null)
    throw new NoOpenEdit(`${where}: no edit is open on the model; open one (model.edit(...)) or pass the edit option`);
  return model.openEdit;
}

/** The scoped form of `Model.edit(body)`: commits when `body` returns (or the promise it returns resolves),
 * aborts when it throws (or the promise rejects), and aborts and rethrows when the commit is refused. The
 * commit's report; null when the body closed the edit by aborting it. */
export function runEdit(edit, body) {
  let result;
  try {
    result = body(edit);
  } catch (x) {
    edit.abort();
    throw x;
  }
  if (result !== null && (typeof result === "object" || typeof result === "function") && typeof result.then === "function")
    return Promise.resolve(result).then(() => finishEdit(edit), (x) => { edit.abort(); throw x; });
  return finishEdit(edit);
}

function finishEdit(edit) {
  if (!edit.isOpen) return edit.report;
  try {
    return edit.commit();
  } catch (x) {
    edit.abort();
    throw x;
  }
}

/** The changes called on elements, by name: the metaclass whose elements (and its subclasses') have the
 * change, and the change with the element first. Each goes into the `edit` option, else the model's open
 * edit. */
export const ELEMENT_EDITS = new Map([
  ["createValue", ["Namespace", (ctx, feature, value, opts) => {
    const { edit, isDefault, isInitial } = options(opts, ["edit", "isDefault", "isInitial"], "createValue");
    editFor(ctx, edit, "createValue").createValue(ctx, feature, value, { isDefault, isInitial });
  }]],
  ["createValueIn", ["Feature", (feature, ctx, value, opts) => {
    const { edit, isDefault, isInitial } = options(opts, ["edit", "isDefault", "isInitial"], "createValueIn");
    editFor(feature, edit, "createValueIn").createValue(ctx, feature, value, { isDefault, isInitial });
  }]],
  ["clearValue", ["Namespace", (ctx, feature, opts) => {
    const { edit } = options(opts, ["edit"], "clearValue");
    editFor(ctx, edit, "clearValue").clearValue(ctx, feature);
  }]],
  ["clearValueIn", ["Feature", (feature, ctx, opts) => {
    const { edit } = options(opts, ["edit"], "clearValueIn");
    editFor(feature, edit, "clearValueIn").clearValue(ctx, feature);
  }]],
  ["newOwnedRelationship", ["Element", (owner, metaclass, properties, opts) => {
    const { edit } = options(opts, ["edit"], "newOwnedRelationship");
    return editFor(owner, edit, "newOwnedRelationship").newOwnedRelationship(owner, metaclass, properties);
  }]],
  ["newOwnedRelatedElement", ["Relationship", (owner, metaclass, properties, opts) => {
    const { edit } = options(opts, ["edit"], "newOwnedRelatedElement");
    return editFor(owner, edit, "newOwnedRelatedElement").newOwnedRelatedElement(owner, metaclass, properties);
  }]],
  ["remove", ["Element", (element, opts) => {
    const { edit, cleanup } = options(opts, ["edit", "cleanup"], "remove");
    editFor(element, edit, "remove").remove(element, cleanup);
  }]],
  ["createMember", ["Namespace", (ns, metaclass, opts) => {
    const { edit, membership, visibility, properties } =
      options(opts, ["edit", "membership", "visibility", "properties"], "createMember");
    return editFor(ns, edit, "createMember").createMember(ns, metaclass, { membership, visibility, properties });
  }]],
]);
