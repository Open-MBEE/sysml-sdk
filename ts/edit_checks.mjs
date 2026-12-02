// The edit contract (edit.json) through JavaScript, on the SysML Toolkit's WebAssembly build: every
// example (a change on a model as written: the text the commit writes, the rules it reports, the handles
// that survive it), every script (several changes in one edit, creating elements among them, and what
// reads give after the commit), and the behaviors of the edit layer itself: pending elements, abort and
// check, NoOpenEdit and ReadOnly, setters and element methods, the scoped form, refusals, and values. Each
// case starts from its model as written. Skips itself when the module or the release library is not at
// hand; SYSML_REQUIRE_TOOLKIT=1 makes the skip a failure.
import { existsSync, readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { Gone, Libraries, Model, NoOpenEdit, NotAnswered, Pending, Quantity, ReadOnly, Real, Refused, is, removeReferrer, removeReferringMember } from "./index.mjs";
import { ToolkitBackend, ToolkitLibrary } from "./toolkit.mjs";

const here = dirname(fileURLToPath(import.meta.url));
const root = join(here, "..");
const wasm = process.env.SYSMLV2_ABI_WASM || join(root, "abi", "target", "wasm32-unknown-unknown", "release", "sysmlv2_abi.wasm");
const libraryDir = join(root, "..", "sysml-toolkit", "spec-refs", "SysML-v2-Release", "sysml.library");

for (const [path, what] of [[wasm, "the wasm build of the binding library"], [libraryDir, "the release library"]]) {
  if (existsSync(path)) continue;
  if (process.env.SYSML_REQUIRE_TOOLKIT === "1") {
    console.error(`SYSML_REQUIRE_TOOLKIT=1 but ${what} is not at ${path}`);
    process.exit(1);
  }
  console.log(`edit checks skipped: ${what} not present`);
  process.exit(0);
}

const table = JSON.parse(readFileSync(join(root, "edit.json"), "utf8"));
const library = await ToolkitLibrary.load(wasm);

// ---------------------------------------------------------------- helpers

class CheckFailed extends Error {}

function check(cond, what) {
  if (!cond) throw new CheckFailed(what);
}

/** The error `body` throws, which must be a `kind` whose message contains `match` (when given). */
function throws(kind, body, what, match) {
  try {
    body();
  } catch (x) {
    return caught(x, kind, what, match);
  }
  throw new CheckFailed(`${what}: no ${kind.name} thrown`);
}

async function throwsAsync(kind, body, what, match) {
  try {
    await body();
  } catch (x) {
    return caught(x, kind, what, match);
  }
  throw new CheckFailed(`${what}: no ${kind.name} thrown`);
}

function caught(x, kind, what, match) {
  if (x instanceof CheckFailed) throw x;
  if (!(x instanceof kind)) throw new CheckFailed(`${what}: ${x?.constructor?.name} (${x?.message}), not ${kind.name}`);
  if (match !== undefined && !x.message.includes(match))
    throw new CheckFailed(`${what}: the ${kind.name} says ${JSON.stringify(x.message)}, not ${JSON.stringify(match)}`);
  return x;
}

const same = (a, b) => JSON.stringify(a) === JSON.stringify(b);
/** Elements by identity, a list item by item, anything else by value. */
const equal = (a, b) => (Array.isArray(b)
  ? Array.isArray(a) && a.length === b.length && a.every((x, i) => x === b[i])
  : a === b);

function describe(v) {
  if (Array.isArray(v)) return `[${v.map(describe).join(", ")}]`;
  if (v?.$metaclass) {
    try { return v.qualifiedName ?? `<${v.$metaclass} ${v.$handle}>`; } catch { return `<${v.$metaclass} ${v.$handle}>`; }
  }
  return JSON.stringify(v);
}

const sessions = [];

/** A model read by the SysML Toolkit with the release library, from one source. */
async function openText(text, file) {
  const backend = await ToolkitBackend.open({ sources: { [file]: text }, libraryDir, library });
  sessions.push(backend);
  return new Model(backend);
}

/** A model of the table, as written, and its text. */
async function open(name) {
  const m = table.models[name];
  return [await openText(m.text, m.file ?? `${name}.sysml`), m.text];
}

function closeSessions() {
  for (const backend of sessions.splice(0)) backend.close();
}

/** The element a qualified name names (Model.find); the check fails when there is none. */
function found(model, qn) {
  const e = model.find(qn);
  check(e != null, `${qn} is not in the model`);
  return e;
}

/** The text with the report's text edits applied, as an editor applies them (UTF-8 byte offsets). */
function apply(text, edits) {
  let data = Buffer.from(text, "utf8");
  for (const t of [...edits].sort((a, b) => b.start - a.start))
    data = Buffer.concat([data.subarray(0, t.start), Buffer.from(t.text, "utf8"), data.subarray(t.end)]);
  return data.toString("utf8");
}

/** A text's lines, as Python's str.splitlines gives them. */
function splitLines(s) {
  const lines = s.split(/\r\n|[\n\r\v\f\x1c-\x1e\x85\u2028\u2029]/);
  if (lines.length && lines[lines.length - 1] === "") lines.pop();
  return lines;
}

/** The lines of `a` that `b` does not have, as multisets: trimmed and sorted. */
function linesMinus(a, b) {
  const left = new Map();
  for (const l of b) left.set(l, (left.get(l) ?? 0) + 1);
  const out = [];
  for (const l of a) {
    const n = left.get(l) ?? 0;
    if (n > 0) left.set(l, n - 1);
    else out.push(l.trim());
  }
  return out.sort();
}

/** The lines the report adds to the text and those it takes away (multisets of lines, trimmed, sorted). */
function lineChanges(text, report) {
  const before = splitLines(text), after = splitLines(apply(text, report.textEdits));
  return [linesMinus(after, before), linesMinus(before, after)];
}

const rulesOf = (report) => report.findings.map((f) => f.rule).sort();

/** The rules reported against what a case expects (`findings`). */
function expectFindings(report, c) {
  check(same(rulesOf(report), [...(c.findings ?? [])].sort()),
    `findings: ${JSON.stringify(report.findings.map((f) => f.message))}`);
}

/** The text lines a case documents (`after`, `removed`, `same`) against the text the backend wrote: a mismatch
 * means the documentation is out of date, not that the change is wrong (the reads decide that). */
function documentation(text, report, c) {
  if (c.same) {
    check(apply(text, report.textEdits) === text, "the documentation is out of date: the text changed");
    return;
  }
  if (!("after" in c)) return;
  const [added, gone] = lineChanges(text, report);
  check(same(added, [...c.after].sort()), `the documentation is out of date: lines added ${JSON.stringify(added)}`);
  if ("removed" in c) check(same(gone, [...c.removed].sort()), `the documentation is out of date: lines gone ${JSON.stringify(gone)}`);
  else check(gone.length === added.length, `the documentation is out of date: lines gone ${JSON.stringify(gone)}`);
}

// ---------------------------------------------------------------- what a change makes true, read from the model

const sameEl = (a, b) => a != null && b != null && a.$handle === b.$handle;
const list = (v) => (Array.isArray(v) ? v : v == null ? [] : [...v]);

/** The feature and every feature it redefines, transitively (KerML: allRedefinedFeatures). */
function allRedefined(f) {
  const out = [f];
  for (let i = 0; i < out.length; i++)
    for (const r of list(out[i].ownedRedefinition)) {
      const x = r.redefinedFeature;
      if (x != null && !out.some((y) => sameEl(y, x))) out.push(x);
    }
  return out;
}
const redefinesOrIs = (x, f) => allRedefined(x).some((y) => sameEl(y, f));

/** featureIn: the feature of `place`, owned or inherited, that is `feature` or redefines it; an owned one first. */
function featureIn(feature, place) {
  const seen = list(place.feature).filter((x) => redefinesOrIs(x, feature));
  return seen.find((x) => sameEl(x.owningType, place)) ?? seen[0] ?? null;
}

/** valueHolder: `feature` when `place` owns it; else the member `place` owns that is or redefines it. */
function valueHolder(feature, place) {
  if (sameEl(place, feature.owningNamespace)) return feature;
  return list(place.ownedMember).find((x) => is(x, "Feature") && redefinesOrIs(x, feature)) ?? null;
}

/** featureValue: the feature's own value relationship. */
const featureValue = (g) => (g == null ? null : list(g.ownedRelationship).find((r) => is(r, "FeatureValue")) ?? null);

/** The value `feature` has in `place`, read from the model: the literal, its metaclass, and the value's
 * kind (null: no value). */
function valueIn(feature, place) {
  const fv = featureValue(valueHolder(feature, place));
  if (fv == null) return null;
  return { literal: fv.value?.findLiteral() ?? null, metaclass: fv.value?.$metaclass ?? null,
    isDefault: Boolean(fv.isDefault), isInitial: Boolean(fv.isInitial) };
}

/** The value `feature` has in `place` is the literal `literal`, a `metaclass`, bound unless the flags say
 * otherwise. */
function valueReads(feature, place, literal, metaclass, { isDefault = false, isInitial = false } = {}) {
  const got = valueIn(feature, place), want = { literal, metaclass, isDefault, isInitial };
  check(same(got, want), `${feature.declaredName} in ${place.declaredName} reads ${JSON.stringify(got)}, not ${JSON.stringify(want)}`);
}

/** The members of `place` that are or redefine `feature`. */
const holders = (feature, place) => list(place.ownedMember).filter((x) => is(x, "Feature") && redefinesOrIs(x, feature));

/** `e` is a new `metaclass` named `name` whose owning namespace is `owner`. */
function declared(e, metaclass, name, owner) {
  check(e.$metaclass === metaclass, `${describe(e)} is a ${e.$metaclass}, not a ${metaclass}`);
  check(e.declaredName === name, `${describe(e)}: declaredName reads ${e.declaredName}, not ${name}`);
  check(sameEl(e.owningNamespace, owner), `${describe(e)} is in ${describe(e.owningNamespace)}, not ${describe(owner)}`);
}

function placeOf(model, ex) {
  const at = found(model, ex.at);
  const args = ex.args ?? {};
  return [at, "ctx" in args ? found(model, args.ctx) : at.owningNamespace];
}

/** What the postcondition compares with, read before the edit. */
function before(model, ex) {
  const [at, place] = placeOf(model, ex);
  if (ex.change !== "createValue" && ex.change !== "clearValue") return { at };
  const g = valueHolder(at, place), fv = featureValue(g);
  const over = sameEl(place, at.owningNamespace) ? null : featureIn(at, place);
  return { at, holder: g, isDefault: fv == null ? null : Boolean(fv.isDefault), isInitial: fv == null ? null : Boolean(fv.isInitial),
    overridden: over, overriddenMetaclass: over?.$metaclass ?? null };
}

/** The value kinds' denotes (edit.toml [values]). */
function denotes(model, v, e) {
  const [[kind, x]] = Object.entries(v);
  if (["integer", "real", "boolean", "string"].includes(kind)) {
    if (e == null || !e.findIsLiteral()) return false;
    const lit = e.findLiteral();
    if (kind === "integer") return String(lit) === String(x);
    if (kind === "real") return Number(String(lit)) === Number(String(x));
    return lit === x;
  }
  if (kind === "null") return is(e, "NullExpression");
  if (kind === "reference") return is(e, "FeatureReferenceExpression") && sameEl(e.referent, found(model, x));
  if (kind === "quantity") {
    const q = e?.findQuantity();
    if (q == null || Number(String(q.number)) !== Number(String(x.number))) return false;
    const unit = found(model, x.unit), u = q.unit;
    return sameEl(u, unit) || (is(u, "FeatureReferenceExpression") && sameEl(u.referent, unit));
  }
  throw new Error(`a value of kind ${kind}`);
}

/** The postcondition of the example's change, read from the model after the commit. */
function postcondition(model, ex, pre) {
  const args = ex.args ?? {};
  if (ex.change === "setDeclaredName") {
    check(pre.at.declaredName === args.value, `declaredName reads ${pre.at.declaredName}`);
    return;
  }
  const [at, place] = placeOf(model, ex);
  const g = valueHolder(at, place), fv = featureValue(g);
  if (ex.change === "clearValue") {
    check(g == null || fv == null, "the feature still has a value");
    return;
  }
  check(g != null, "no feature of the context holds the value");
  check(fv != null, "the feature has no value");
  check(denotes(model, args.value, fv.value), `the value does not denote ${JSON.stringify(args.value)}`);
  for (const flag of ["isDefault", "isInitial"]) {
    const want = args[flag] ?? pre[flag] ?? false;
    check(Boolean(fv[flag]) === want, `${flag} reads ${fv[flag]}, the contract says ${want}`);
  }
  if (pre.holder == null) {
    check(sameEl(g.owningType, place), "the new member is not owned by the context");
    check(g.$metaclass === pre.overriddenMetaclass, `the new member is a ${g.$metaclass}`);
    check(list(g.ownedRedefinition).some((r) => sameEl(r.redefinedFeature, pre.overridden)), "the new member does not redefine the feature");
  }
}

/** edit.toml removedWith: the element, what it owns at any depth (not the relationships the backend implies),
 * and its owning relationship when that owns nothing else. */
function removedWith(e) {
  const out = [e];
  const add = (x) => { if (!out.some((y) => sameEl(y, x))) out.push(x); };
  for (let i = 0; i < out.length; i++) {
    const x = out[i];
    for (const r of list(x.ownedRelationship)) if (!r.isImplied) add(r);
    if (is(x, "Relationship")) for (const c of list(x.ownedRelatedElement)) add(c);
  }
  const owning = e.owningRelationship;
  if (owning != null && list(owning.ownedRelatedElement).length === 1) out.unshift(owning);
  return out;
}

/** The abstract syntax's multiplicity over the whole model after a commit: every owning membership owns exactly
 * one element. A removal that takes a member and leaves its membership breaks it. */
function memberships(model) {
  for (const e of model.all())
    if (is(e, "OwningMembership")) {
      const n = list(e.ownedRelatedElement).length;
      check(n === 1, `an owning membership owns ${n} elements`);
    }
}

/** One of a script's reads: { of, property, is | metaclass } or { valueOf, in, is, isDefault, isInitial }. */
function read(model, made, r) {
  if (Object.hasOwn(r, "valueOf")) {  // every object inherits a valueOf method: the read's own key only
    const feature = element(model, made, r.valueOf);
    const place = Object.hasOwn(r, "in") ? element(model, made, r.in) : feature.owningNamespace;
    const fv = featureValue(valueHolder(feature, place));
    check(fv != null, `${JSON.stringify(r)}: no value`);
    check(denotes(model, r.is, fv.value), `${JSON.stringify(r)}: the value does not denote it`);
    for (const flag of ["isDefault", "isInitial"]) if (flag in r) check(Boolean(fv[flag]) === r[flag], `${JSON.stringify(r)}: ${flag}`);
    return;
  }
  const got = element(model, made, r.of)[r.property];
  if ("metaclass" in r) {
    check(got?.$metaclass === r.metaclass, `${r.property} reads a ${got?.$metaclass}, not a ${r.metaclass}`);
  } else {
    const want = Array.isArray(r.is) ? r.is.map((w) => data(model, made, w)) : data(model, made, r.is);
    check(equal(got, want), `${r.property} reads ${describe(got)}, not ${describe(want)}`);
  }
}

/** A value as the table writes it (a one-key object) as this SDK takes it. */
function value(model, v) {
  const [[kind, x]] = Object.entries(v);
  switch (kind) {
    case "integer": return typeof x === "number" && Number.isSafeInteger(x) ? x : BigInt(x);
    case "real": return new Real(String(x));
    case "boolean": case "string": return x;
    case "null": return null;
    case "reference": return found(model, x);
    case "quantity": return new Quantity(typeof x.number === "string" ? new Real(x.number) : x.number, found(model, x.unit));
    default: throw new Error(`a value of kind ${kind}`);
  }
}

// ---------------------------------------------------------------- examples

/** An example's change, collected into the edit. */
function stage(edit, model, ex) {
  const at = found(model, ex.at);
  const args = ex.args ?? {};
  const ctx = "ctx" in args ? found(model, args.ctx) : at.owningNamespace;
  if (ex.change === "createValue")
    edit.createValue(ctx, at, value(model, args.value), { isDefault: args.isDefault, isInitial: args.isInitial });
  else if (ex.change === "clearValue") edit.clearValue(ctx, at);
  else if (ex.change === "setDeclaredName") edit.set(at, "declaredName", args.value);
  else throw new Error(`a change ${ex.change}`);
}

/** One example: the change is collected and committed (or refused, or not answered, as the example says);
 * check reports what commit does; every element held before the commit is the same element after it, or
 * gone. */
async function example(ex) {
  const [model, text] = await open(ex.model);
  const held = new Map([...model.all()].map((e) => [e, [e.$metaclass, e.$raw("declaredName")]]));
  const edit = model.edit({ libraries: ex.libraries ?? "none" });
  if (ex.refused) {
    throws(Refused, () => { stage(edit, model, ex); edit.commit(); }, "the change");
    edit.abort();
    return "passed";
  }
  if ("note" in ex) {
    const x = throws(NotAnswered, () => { stage(edit, model, ex); edit.commit(); }, "the change");
    check(!(x instanceof Refused), `the contract allows this change; the backend cannot make it: ${x.message}`);
    edit.abort();
    return "not answered, as noted";
  }
  const pre = before(model, ex);
  stage(edit, model, ex);
  const dry = edit.check();
  const report = edit.commit();
  check(JSON.stringify([...dry.removed].sort()) === JSON.stringify([...report.removed].sort()), "check reports what commit removes");
  postcondition(model, ex, pre);
  expectFindings(report, ex);
  documentation(text, report, ex);
  const renamed = ex.change === "setDeclaredName";
  for (const [e, [mc, name]] of held) {
    let nowMc, nowName;
    try {
      nowMc = model.backend.metaclass(e.$handle);
      nowName = e.$raw("declaredName");
    } catch (x) {
      check(x instanceof Gone, `a held element: ${x?.constructor?.name}: ${x?.message}`);
      continue;
    }
    check(nowMc === mc, `a handle now denotes a ${nowMc}, before a ${mc}`);
    if (name != null && !renamed) check(nowName === name, `${name} is now ${nowName}`);
  }
  return "passed";
}

// ---------------------------------------------------------------- scripts

/** An element a script names: { find }, { new }, either with { first }: a property, or a path of them, each
 *  step its first value (a single value as it is). */
function element(model, made, ref) {
  let e = "find" in ref ? model.find(ref.find) : made[ref.new];
  check(e != null, `no element ${JSON.stringify(ref)}`);
  if ("first" in ref) {
    for (const p of [].concat(ref.first)) {
      const v = e[p];
      e = Array.isArray(v) ? v[0] : v;
    }
  }
  return e;
}

/** A property value a script gives: an element, or the value itself. */
const data = (model, made, v) => (v !== null && typeof v === "object" && !Array.isArray(v) ? element(model, made, v) : v);

const CLEANUPS = { removeReferrer, removeReferringMember };

function step(edit, model, made, s) {
  const props = Object.fromEntries(Object.entries(s.props ?? {}).map(([k, v]) => [k, data(model, made, v)]));
  switch (s.do) {
    case "createMember":
      return edit.createMember(element(model, made, s.on), s.metaclass,
        { membership: s.membership, visibility: s.visibility, properties: props });
    case "newOwnedRelationship": return edit.newOwnedRelationship(element(model, made, s.on), s.metaclass, props);
    case "newOwnedRelatedElement": return edit.newOwnedRelatedElement(element(model, made, s.on), s.metaclass, props);
    case "set": return edit.set(element(model, made, s.on), s.property, data(model, made, s.value));
    case "createValue":
      return edit.createValue(element(model, made, s.ctx), element(model, made, s.feature), value(model, s.value),
        { isDefault: s.isDefault, isInitial: s.isInitial });
    case "remove":
      return edit.remove(element(model, made, s.on), s.cleanup == null ? undefined : CLEANUPS[s.cleanup]);
    default: throw new Error(`a step ${s.do}`);
  }
}

/** One script: its steps in one edit, then the commit (or the refusal, or the backend's NotAnswered, as the
 * script says), the text it writes, the rules it reports, the elements it creates, and the reads after it. */
async function script(sc) {
  const [model, text] = await open(sc.model);
  const gone = (sc.gone ?? []).map((g) => element(model, {}, g));
  // What each removal removes (edit.toml removedWith), read before the edit: gone after the commit too.
  for (const s of sc.steps)
    if (s.do === "remove" && !Object.hasOwn(s, "refused") && Object.hasOwn(s.on, "find"))
      for (const x of removedWith(element(model, {}, s.on))) if (!gone.some((g) => sameEl(g, x))) gone.push(x);
  const goneIds = gone.map((g) => g.elementId);
  const edit = model.edit({ libraries: sc.libraries ?? "none" });
  check(edit.libraries === (sc.libraries ?? "none"), `the edit's libraries reads ${edit.libraries}`);
  const made = {};
  for (const s of sc.steps) {
    if ("refused" in s) {
      throws(Refused, () => step(edit, model, made, s), `the step ${s.do}`, s.refused);
      edit.abort();
      return "passed";
    }
    let e;
    try {
      e = step(edit, model, made, s);
    } catch (x) {
      // A backend may answer NotAnswered when the change is staged, not only at the commit.
      if (!(x instanceof NotAnswered)) throw x;
      check(sc.notAnswered || "note" in sc, `the backend does not make a step: ${x.message}`);
      check(!(x instanceof Refused), `the contract allows this; the backend cannot make it: ${x.message}`);
      edit.abort();
      return "note" in sc ? "not answered, as noted" : "passed";
    }
    if ("as" in s) made[s.as] = e;
  }
  if ("refused" in sc) {
    throws(Refused, () => edit.commit(), "the commit", sc.refused);
    check(edit.isOpen, "a refused commit leaves the edit open");
    edit.abort();
    check(model.find(sc.model) != null, "the model is unchanged");
    return "passed";
  }
  if (sc.notAnswered || "note" in sc) {
    const x = throws(NotAnswered, () => edit.commit(), "the commit");
    check(!(x instanceof Refused), `the contract allows this; the backend cannot make it: ${x.message}`);
    edit.abort();
    return "note" in sc ? "not answered, as noted" : "passed";
  }
  const dry = edit.check();
  const report = edit.commit();
  check(JSON.stringify([...dry.removed].sort()) === JSON.stringify([...report.removed].sort()), "check reports what commit removes");
  check(goneIds.every((i) => report.removed.includes(i)), `removed ${report.removed}`);
  for (const g of gone) throws(Gone, () => g.declaredName, "a removed element");
  memberships(model);
  expectFindings(report, sc);
  for (const e of Object.values(made))
    check(report.created.includes(e), `${e.$metaclass} is not among the elements the commit created`);
  for (const r of sc.reads ?? []) read(model, made, r);
  documentation(text, report, sc);
  return "passed";
}

// ---------------------------------------------------------------- behaviors

const VEHICLES = `package Vehicles {
    part def Vehicle {
        attribute mass;
        doc /* A vehicle. */
    }
    part def OldEngine;
    part def Motor;
    part car : Vehicle {
        part engine : OldEngine;
    }
}
`;

const vehicles = () => openText(VEHICLES, "Vehicles.sysml");

const behaviors = [
  ["a cleanup of one's own: called with the edit, the referrer, the property and the removed element", async () => {
    const [model] = await open("Removing");
    const engine = found(model, "Removing::Engine"), unused = found(model, "Removing::Unused");
    const usage = found(model, "Removing::Vehicle::engine");
    const calls = [];
    model.edit((edit) => edit.remove(engine, (e, referrer, property, removed) => {
      calls.push(`${referrer.$metaclass} ${property} ${removed === engine || removed.$handle === engine.$handle}`);
      e.set(referrer, property, unused);
    }));
    check(JSON.stringify(calls) === JSON.stringify(["FeatureTyping type true"]), `calls ${calls}`);
    check(usage.type.length === 1 && usage.type[0].$handle === unused.$handle, "retyped");
  }],
  ["removal: both call forms, check changes nothing, the removed elements are gone", async () => {
    const [model] = await open("Removing");
    const unused = found(model, "Removing::Unused"), mass = found(model, "Removing::Vehicle::mass");
    const ids = [unused.elementId, mass.elementId];
    const edit = model.edit();
    mass.remove({ cleanup: removeReferringMember });
    edit.remove(unused);
    const dry = edit.check();
    check(unused.declaredName === "Unused", "check leaves the model as it was");
    const report = edit.commit();
    check(JSON.stringify([...dry.removed].sort()) === JSON.stringify([...report.removed].sort()), "check reports what commit removes");
    check(ids.every((i) => report.removed.includes(i)), `removed ${report.removed}`);
    throws(Gone, () => unused.declaredName, "a removed element");
    throws(Gone, () => mass.declaredName, "a removed element");
  }],
  ["a removal of an element still referred to is refused at the commit, the edit left open", async () => {
    const [model] = await open("Removing");
    const engine = found(model, "Removing::Engine");
    const edit = model.edit();
    engine.remove();
    throws(Refused, () => edit.commit(), "the commit", "still referred to");
    check(edit.isOpen, "the edit stays open");
    edit.abort();
    check(engine.declaredName === "Engine", "the model is unchanged");
  }],
  ["an element the edit creates is taken back with discard, not removed", async () => {
    const [model] = await open("Removing");
    const pkg = found(model, "Removing");
    const edit = model.edit();
    const fresh = pkg.createMember("PartDefinition", { properties: { declaredName: "Fresh" } });
    throws(Refused, () => fresh.remove(), "the removal", "discard");
    edit.abort();
  }],
  ["the handles of the examples' surviving elements keep their elements", async () => {
    for (const ex of table.examples.filter((e) => "survive" in e)) {
      const [model] = await open(ex.model);
      const kept = ex.survive.map((qn) => [qn, found(model, qn)]);
      const before = new Map(kept.map(([qn, e]) => [qn, [e.$metaclass, e.declaredName]]));
      model.edit((edit) => stage(edit, model, ex));
      for (const [qn, e] of kept) {
        const [mc, name] = before.get(qn);
        check(model.backend.metaclass(e.$handle) === mc, `${ex.change} ${ex.at}: ${qn} changed its metaclass`);
        const expected = ex.change === "setDeclaredName" && qn === ex.at ? ex.args.value : name;
        check(e.declaredName === expected, `${ex.change} ${ex.at}: ${qn} reads ${e.declaredName}`);
      }
      closeSessions();
    }
  }],

  ["an edit is all or nothing: a refused change leaves the rest; a commit closes the edit", async () => {
    const [model] = await open("Edits");
    const vehicle = found(model, "Edits::Vehicle"), mass = found(model, "Edits::Vehicle::mass");
    const edit = model.edit();
    check(model.openEdit === edit && edit.isOpen, "the model's open edit");
    edit.createValue(vehicle, mass, 7);
    throws(Refused, () => edit.set(found(model, "Edits::Vehicle::ratio"), "declaredName", "label"), "a name another member has");
    const report = edit.commit();
    valueReads(mass, vehicle, 7, "LiteralInteger");
    check(found(model, "Edits::Vehicle::ratio").declaredName === "ratio", "the refused change is not made");
    check(edit.report === report && !edit.isOpen && model.openEdit === null, "the commit closes the edit");
    throws(Error, () => edit.createValue(vehicle, mass, 8), "a change in a committed edit", "closed");
    const kg = found(model, "SI::kilogram");
    const next = model.edit();
    throws(Refused, () => next.createValue(kg.owningNamespace, kg, 1), "a value of a library element");
    next.abort();
  }],

  ["the edit's libraries setting: none by default, checked, read back, and taken by both forms", async () => {
    const [model] = await open("Shelf");
    const crate = found(model, "Shelf::Crate");
    throws(TypeError, () => model.edit({ libraries: "standard" }), "a setting that is not one", "none, user, all");
    throws(TypeError, () => model.edit({ library: true }), "an option that is not one", "no option library");
    check(model.openEdit === null, "a refused setting opens no edit");
    const edit = model.edit();
    check(edit.libraries === "none", `the default setting reads ${edit.libraries}`);
    throws(Refused, () => { crate.declaredName = "Box"; }, "a user's library element, libraries none", "user's library");
    edit.abort();
    const report = model.edit(() => { crate.declaredName = "Box"; }, { libraries: Libraries.USER });
    check(report.textEdits.length > 0 && crate.declaredName === "Box", "libraries user edits a user's library package");
    const real = found(model, "ScalarValues::Real");
    check(real.findLibraryKind() === "standard" && crate.findLibraryKind() === "user"
      && found(model, "Store::c").findLibraryKind() === "none", "findLibraryKind");
    const all = model.edit({ libraries: "all" });
    check(all.libraries === "all", "the setting reads back");
    all.abort();
  }],

  ["one edit is open on a model at a time", async () => {
    const [model] = await open("Edits");
    const edit = model.edit();
    throws(Refused, () => model.edit(), "a second edit");
    check(model.openEdit === edit, "the first edit stays the open one");
    edit.abort();
    model.edit().abort();
  }],

  ["a later change replaces an earlier one", async () => {
    const [model] = await open("Edits");
    const [mass, ratio, vehicle] = ["Edits::Vehicle::mass", "Edits::Vehicle::ratio", "Edits::Vehicle"].map((q) => found(model, q));
    model.edit((edit) => {
      edit.createValue(vehicle, mass, 1);
      edit.createValue(vehicle, mass, 2);
      edit.createValue(vehicle, ratio, 3);
      edit.clearValue(vehicle, ratio);
      edit.set(vehicle, "declaredName", "Car");
      vehicle.declaredName = "Truck";
    });
    valueReads(mass, vehicle, 2, "LiteralInteger");
    check(valueIn(ratio, vehicle) === null, `ratio reads ${JSON.stringify(valueIn(ratio, vehicle))}, not no value`);
    check(vehicle.declaredName === "Truck", `the name reads ${vehicle.declaredName}`);
    check(equal(found(model, "Edits::car").type, [vehicle]), "car's typing follows the rename");
  }],

  ["values in one place go in together", async () => {
    const [model] = await open("Overrides");
    const car = found(model, "Overrides::car");
    const mass = found(model, "Overrides::Vehicle::mass"), count = found(model, "Overrides::Vehicle::wheelCount");
    model.edit((edit) => {
      edit.createValue(car, mass, 1);
      edit.createValue(car, count, 6);
      edit.createValue(car, mass, 1800);
    });
    for (const f of [mass, count]) {
      const h = holders(f, car);
      check(h.length === 1 && h[0].$metaclass === "AttributeUsage", `car's members for ${f.declaredName}: ${describe(h)}`);
    }
    valueReads(mass, car, 1800, "LiteralInteger");
    valueReads(count, car, 6, "LiteralInteger");
  }],

  ["changes called on elements go into the given edit or the model's open one", async () => {
    const [model] = await open("Overrides");
    const [car, van, truckDef] = ["Overrides::car", "Overrides::van", "Overrides::Truck"].map((q) => found(model, q));
    const [mass, count, label] = ["mass", "wheelCount", "label"].map((n) => found(model, `Overrides::Vehicle::${n}`));
    throws(NoOpenEdit, () => car.createValue(mass, 1800), "a change without an open edit");
    model.edit(() => {
      car.createValue(mass, 1800);
      count.createValueIn(car, 6);
      mass.clearValueIn(van);
      truckDef.declaredName = "Lorry";
    });
    valueReads(mass, car, 1800, "LiteralInteger");
    valueReads(count, car, 6, "LiteralInteger");
    check(holders(mass, van).length === 1 && valueIn(mass, van) === null, "van's member stays, without a value");
    check(truckDef.declaredName === "Lorry", `the name reads ${truckDef.declaredName}`);
    check(equal(found(model, "Overrides::truck").type, [truckDef]), "truck's typing follows the rename");
    throws(NoOpenEdit, () => van.clearValue(mass), "a change after the edit");
    const [other] = await open("Overrides");
    const explicit = model.edit();
    throws(TypeError, () => car.createValue(mass, 1, { edit: other.edit() }), "an edit of another model");
    car.createValue(label, "racer", { edit: explicit });
    const committed = explicit.commit();
    check(same(committed.findings.map((f) => f.rule), ["validateFeatureValueOverriding"]), "the rule reported");
  }],

  ["a scoped edit whose commit is refused closes its edit", async () => {
    const [model] = await open("Engines");
    const torque = found(model, "Engines::Engine::maxTorque"), engine = found(model, "Engines::Car::engine");
    throws(NotAnswered, () => model.edit((edit) => edit.createValue(engine, torque, 300)), "the commit");
    check(model.openEdit === null, "the edit is closed");
    check(holders(torque, engine).length === 0, "the refused value is not made");
    const engineDef = found(model, "Engines::Engine");
    model.edit((edit) => edit.createValue(engineDef, torque, 250));
    valueReads(torque, engineDef, 250, "LiteralInteger");
    check(holders(torque, found(model, "Engines::Car::engine")).length === 0, "only the value in Engine is made");
  }],

  ["the scoped form with an asynchronous body commits when it resolves and aborts when it rejects", async () => {
    const [model] = await open("Edits");
    const vehicle = found(model, "Edits::Vehicle"), mass = found(model, "Edits::Vehicle::mass");
    const report = await model.edit(async (edit) => {
      await null;
      edit.createValue(vehicle, mass, 3);
    });
    check(report != null && model.openEdit === null, "the resolved body's edit is committed");
    valueReads(mass, vehicle, 3, "LiteralInteger");
    await throwsAsync(RangeError, () => model.edit(async (edit) => {
      edit.createValue(vehicle, mass, 4);
      await null;
      throw new RangeError("stop");
    }), "a rejecting body", "stop");
    check(model.openEdit === null, "the rejected body's edit is aborted");
    valueReads(mass, vehicle, 3, "LiteralInteger");
    const empty = model.edit(() => {});
    check(empty.created.length === 0 && empty.removed.length === 0, "the next edit opens, and an empty one commits nothing");
    valueReads(mass, vehicle, 3, "LiteralInteger");
    throws(RangeError, () => model.edit(() => { throw new RangeError("stop"); }), "a throwing body", "stop");
    check(model.openEdit === null, "the throwing body's edit is aborted");
    check(model.edit((edit) => edit.abort()) === null, "a body that aborts its edit gives no report");
  }],

  ["declaredName is set by assignment, within an edit", async () => {
    const [model] = await open("Edits");
    const vehicle = found(model, "Edits::Vehicle");
    throws(NoOpenEdit, () => { vehicle.declaredName = "Truck"; }, "an assignment without an open edit");
    throws(TypeError, () => { vehicle.qualifiedName = "Edits::Truck"; }, "a derived property", "derived");
    throws(TypeError, () => { vehicle.elementId = "x"; }, "a property the backend manages", "not set through an edit");
    let edit;
    const report = model.edit((e) => {
      edit = e;
      vehicle.declaredName = "Truck";
      check(vehicle.declaredName === "Vehicle", "reads see the model before the edit");
      throws(NotAnswered, () => { vehicle.isAbstract = true; }, "isAbstract of an existing declaration", "existing element");
      throws(TypeError, () => e.set(vehicle, "qualifiedName", "Edits::Truck"), "set of a derived property");
    });
    check(edit.report === report && vehicle.declaredName === "Truck", "the name after the commit");
    check(equal(found(model, "Edits::car").type, [vehicle]), "car's typing follows the rename");
  }],

  ["a value given and cleared in one edit leaves nothing", async () => {
    const [model] = await open("Overrides");
    const car = found(model, "Overrides::car"), mass = found(model, "Overrides::Vehicle::mass");
    const report = model.edit((edit) => {
      edit.createValue(car, mass, 1);
      edit.clearValue(car, mass);
    });
    check(holders(mass, car).length === 0, `no member of car redefines mass: ${describe(holders(mass, car))}`);
    check(report.created.length === 0 && report.removed.length === 0,
      `created ${report.created.map((e) => e.$metaclass)}, removed ${report.removed}`);
  }],

  ["a new member is reported and reads back", async () => {
    const [model] = await open("Overrides");
    const car = found(model, "Overrides::car"), mass = found(model, "Overrides::Vehicle::mass");
    const report = model.edit((edit) => edit.createValue(car, mass, 1800));
    const made = report.created.filter((e) => e.$metaclass === "AttributeUsage");
    check(made.length === 1, `created: ${report.created.map((e) => e.$metaclass)}`);
    const [m] = made;
    check(m.owningType === car, "owned by the usage");
    check(equal(m.ownedRedefinition.map((r) => r.redefinedFeature), [mass]), "redefining the feature");
    check(m.findValue().findLiteral() === 1800, "with the value");
    check(mass.findValue() === null, "the feature keeps having no value");
  }],

  ["reads during an edit see the model before it", async () => {
    const [model] = await open("Edits");
    const count = found(model, "Edits::Vehicle::wheelCount");
    model.edit((edit) => {
      edit.createValue(found(model, "Edits::Vehicle"), count, 6);
      check(count.findValue().findLiteral() === 4, "the value before the commit");
    });
    check(count.findValue().findLiteral() === 6, "the value after the commit");
  }],

  ["payload models do not edit", async () => {
    const [model] = await open("Edits");
    const payload = Model.fromFullJson(JSON.parse(model.backend.fullJson()));
    throws(ReadOnly, () => payload.edit(), "an edit of a payload model");
    const vehicle = payload.find("Edits::Vehicle"), mass = payload.find("Edits::Vehicle::mass");
    throws(ReadOnly, () => { vehicle.declaredName = "Truck"; }, "an assignment on a payload model");
    throws(ReadOnly, () => vehicle.createValue(mass, 1), "a change called on a payload model's element");
  }],

  ["values from JavaScript: whole numbers and bigints are integers, other numbers and Reals reals", async () => {
    const [model] = await open("Edits");
    const [vehicle, mass, ratio, active, speed] = ["", "::mass", "::ratio", "::active", "::speed"]
      .map((s) => found(model, `Edits::Vehicle${s}`));
    model.edit((edit) => {
      edit.createValue(vehicle, mass, 12n);
      edit.createValue(vehicle, ratio, 0.25);
      edit.createValue(vehicle, active, new Real(2));
      edit.createValue(vehicle, speed, new Real("1.50"));
      throws(TypeError, () => edit.createValue(vehicle, mass), "no value", "not a value");
      throws(RangeError, () => edit.createValue(vehicle, mass, NaN), "NaN", "no literal");
      throws(TypeError, () => edit.createValue(vehicle, mass, new Quantity(true, vehicle)), "a Boolean as a quantity's number");
      throws(TypeError, () => edit.createValue(vehicle, mass, 1, { isdefault: true }), "an unknown option", "no option isdefault");
      throws(TypeError, () => edit.createValue(vehicle, mass, 1, { isDefault: "yes" }), "a non-Boolean kind", "isDefault is a Boolean");
      throws(TypeError, () => new Real("1,5"), "decimal text with a comma", "not a decimal number");
    });
    valueReads(mass, vehicle, 12, "LiteralInteger");
    valueReads(ratio, vehicle, 0.25, "LiteralRational");
    valueReads(active, vehicle, 2, "LiteralRational");
    valueReads(speed, vehicle, 1.5, "LiteralRational", { isInitial: true });  // keeps the kind of the value replaced
  }],

  ["the changes called on elements are on the metaclasses the contract names", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), vehicle = found(model, "Vehicles::Vehicle"), mass = found(model, "Vehicles::Vehicle::mass");
    const typing = found(model, "Vehicles::car::engine").ownedTyping[0];
    for (const [el, member, has] of [
      [pkg, "createMember", true], [vehicle, "createValue", true], [mass, "createValueIn", true], [mass, "clearValueIn", true],
      [typing, "newOwnedRelatedElement", true], [typing, "newOwnedRelationship", true], [pkg, "newOwnedRelationship", true],
      [vehicle, "newOwnedRelatedElement", false], [typing, "createMember", false], [typing, "createValue", false],
      [vehicle, "createValueIn", false], [pkg, "clearValueIn", false],
    ]) {
      check((member in el) === has && (typeof el[member] === "function") === has,
        `${el.$metaclass}.${member} ${has ? "missing" : "present"}`);
    }
  }],

  ["a definition created in a package: pending until the commit, then the element created", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles");
    let engine;
    const report = model.edit(() => {
      engine = pkg.createMember("PartDefinition", { properties: { declaredName: "Engine", isAbstract: true } });
      check(is(engine, "PartDefinition") && engine.$metaclass === "PartDefinition", "a pending element's class is its metaclass");
      throws(Pending, () => engine.declaredName, "a read of a pending element");
      check(String(engine) === `<PartDefinition ${engine.$handle}>`, `a pending element prints: ${String(engine)}`);
    });
    check(report.created.includes(engine), "among the elements created");
    declared(engine, "PartDefinition", "Engine", pkg);
    check(list(engine.ownedMember).length === 0, `Engine has members: ${describe(list(engine.ownedMember))}`);
    check(engine.declaredName === "Engine" && engine.isAbstract === true && engine.qualifiedName === "Vehicles::Engine",
      "reads after the commit");
    check(engine.owningMembership.$metaclass === "OwningMembership", "in an owning membership");
    check(model.find("Vehicles::Engine") === engine, "found by its name");
  }],

  ["a typed feature refers to a new definition", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), vehicle = found(model, "Vehicles::Vehicle");
    let engine, part, typing;
    const report = model.edit(() => {
      engine = pkg.createMember("PartDefinition", { properties: { declaredName: "Engine" } });
      part = vehicle.createMember("PartUsage", { properties: { declaredName: "engine" } });
      typing = part.newOwnedRelationship("FeatureTyping", { type: engine });
    });
    declared(engine, "PartDefinition", "Engine", pkg);
    declared(part, "PartUsage", "engine", vehicle);
    check(sameEl(part.owningType, vehicle), "the part is a feature of Vehicle");
    check(part.owningMembership.$metaclass === "FeatureMembership", "a feature in a type has a feature membership");
    check(equal(part.type, [engine]) && typing.type === engine && typing.typedFeature === part, "the typing reads back");
    check(same(rulesOf(report), ["validateNamespaceDistinguishibility"]), `findings: ${rulesOf(report)}`);
  }],

  ["values of new features", async () => {
    const model = await vehicles();
    const vehicle = found(model, "Vehicles::Vehicle");
    let wheels, doors;
    const report = model.edit(() => {
      wheels = vehicle.createMember("AttributeUsage", { properties: { declaredName: "wheels" } });
      wheels.createValueIn(vehicle, 4);
      doors = vehicle.createMember("AttributeUsage", { properties: { declaredName: "doors" } });
      const value = doors.newOwnedRelationship("FeatureValue", { isDefault: true });
      value.newOwnedRelatedElement("LiteralInteger", { value: 5 });
    });
    for (const [f, name] of [[wheels, "wheels"], [doors, "doors"]]) {
      declared(f, "AttributeUsage", name, vehicle);
      check(report.created.includes(f), `${name} is among the elements created`);
    }
    valueReads(wheels, vehicle, 4, "LiteralInteger");
    valueReads(doors, vehicle, 5, "LiteralInteger", { isDefault: true });
    check(wheels.findValue().value === 4 && doors.findValue().value === 5, "the values read back");
    check(same(doors.ownedRelationship.filter((r) => is(r, "FeatureValue")).map((r) => r.isDefault), [true]), "a default");
  }],

  ["a value on a feature of the model", async () => {
    const model = await vehicles();
    const vehicle = found(model, "Vehicles::Vehicle"), mass = found(model, "Vehicles::Vehicle::mass");
    model.edit(() => {
      mass.newOwnedRelationship("FeatureValue").newOwnedRelatedElement("LiteralRational", { value: 1500.5 });
    });
    valueReads(mass, vehicle, 1500.5, "LiteralRational");
  }],

  ["an end of an existing relationship is respelled, by its name or an end it redefines", async () => {
    const model = await vehicles();
    const engine = found(model, "Vehicles::car::engine"), motor = found(model, "Vehicles::Motor");
    const typing = engine.ownedTyping[0];
    model.edit(() => { typing.type = motor; });
    check(equal(engine.type, [motor]) && typing.type === motor, "the end reads back");
    check(equal(engine.ownedTyping, [typing]), "the same typing, respelled, not another one");
    const old = found(model, "Vehicles::OldEngine");
    model.edit(() => { typing.general = old; });
    check(typing.type === old, "general is the typing's type");
  }],

  ["an end retargeted to a new element", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), engine = found(model, "Vehicles::car::engine");
    let made;
    const typing = engine.ownedTyping[0];
    const report = model.edit(() => {
      made = pkg.createMember("PartDefinition", { properties: { declaredName: "NewEngine" } });
      typing.type = made;
    });
    check(report.created.includes(made), "among the elements created");
    declared(made, "PartDefinition", "NewEngine", pkg);
    check(equal(engine.type, [made]), "the new type reads back");
    check(equal(engine.ownedTyping, [typing]) && typing.type === made, "the same typing, retargeted");
  }],

  ["documentation created, and a body set", async () => {
    const model = await vehicles();
    const motor = found(model, "Vehicles::Motor");
    let made;
    const report = model.edit(() => { made = motor.createMember("Documentation", { properties: { body: "Turns energy into motion." } }); });
    check(report.created.includes(made), "among the elements created");
    check(made.$metaclass === "Documentation" && sameEl(made.owningNamespace, motor), `${describe(made)} in ${describe(made.owningNamespace)}`);
    check(equal(list(motor.documentation), [made]), `Motor's documentation: ${describe(list(motor.documentation))}`);
    check(motor.documentation[0].body === "Turns energy into motion.", "the body reads back");
    const doc = found(model, "Vehicles::Vehicle").documentation[0];
    const edit = model.edit();
    doc.body = "A thing that moves.";
    throws(NotAnswered, () => edit.commit(), "a body the SysML Toolkit writes otherwise", "reads back");
    edit.abort();
  }],

  ["aliases and imports", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), motor = found(model, "Vehicles::Motor");
    let alias, users, imported;
    const report = model.edit(() => {
      alias = pkg.newOwnedRelationship("Membership", { memberName: "Drive", memberElement: motor });
      users = pkg.createMember("Package", { properties: { declaredName: "Users" } });
      imported = users.newOwnedRelationship("NamespaceImport", { importedNamespace: pkg, visibility: "private" });
    });
    for (const e of [alias, users, imported]) check(report.created.includes(e), `${e.$metaclass} is not among the elements created`);
    check(alias.$metaclass === "Membership" && alias.memberName === "Drive" && alias.memberElement === motor,
      `the alias reads ${alias.$metaclass} ${alias.memberName} for ${describe(alias.memberElement)}`);
    check(list(pkg.ownedRelationship).includes(alias), "the alias is a relationship of the package");
    check(model.find("Vehicles::Drive") === motor, "the alias names the element");
    declared(users, "Package", "Users", pkg);
    check(imported.$metaclass === "NamespaceImport" && imported.importedNamespace === pkg && imported.visibility === "private",
      `the import reads ${imported.$metaclass} of ${describe(imported.importedNamespace)}, ${imported.visibility}`);
    check(equal(list(users.ownedImport), [imported]), `Users imports: ${describe(list(users.ownedImport))}`);
  }],

  ["an abort leaves new elements gone", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles");
    const edit = model.edit();
    const nope = pkg.createMember("PartDefinition", { properties: { declaredName: "Nope" } });
    edit.abort();
    check(!edit.isOpen && model.openEdit === null, "the abort closes the edit");
    throws(Gone, () => nope.declaredName, "a read of an aborted element");
    check(model.find("Vehicles::Nope") === null, "not in the model");
  }],

  ["check reports, and leaves elements pending", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles");
    let engine, dry;
    const report = model.edit((edit) => {
      engine = pkg.createMember("PartDefinition", { properties: { declaredName: "Engine" } });
      dry = edit.check();
      check(dry.created.length === 0, "check's report: nothing is created yet");
      check(edit.isOpen, "check leaves the edit open");
      throws(Pending, () => engine.declaredName, "a read after check");
      check(model.find("Vehicles::Engine") === null, "check leaves the model as it was");
    });
    check(same([...dry.removed].sort(), [...report.removed].sort()) && same(rulesOf(dry), rulesOf(report)),
      "check reports what the commit removes and finds");
    check(report.created.includes(engine), "among the elements the commit created");
    declared(engine, "PartDefinition", "Engine", pkg);
  }],

  ["an incomplete structure is refused at the commit, and the edit stays open", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), vehicle = found(model, "Vehicles::Vehicle");
    let edit = model.edit();
    pkg.newOwnedRelationship("OwningMembership");
    throws(Refused, () => edit.commit(), "a membership without its member", "ownedMemberElement");
    edit.abort();
    edit = model.edit();
    const part = vehicle.createMember("PartUsage", { properties: { declaredName: "p" } });
    part.newOwnedRelationship("FeatureTyping");
    throws(Refused, () => edit.commit(), "a typing without its type", "FeatureTyping::type [1]");
    check(edit.isOpen && model.openEdit === edit, "a refused commit leaves the edit open");
    throws(Pending, () => part.declaredName, "its elements pending");
    edit.abort();
  }],

  ["what the contract refuses when it is collected; a refused member leaves nothing behind", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), vehicle = found(model, "Vehicles::Vehicle");
    const members = (ns) => list(ns.ownedRelationship).map((r) => `${r.$metaclass} ${describe(list(r.ownedRelatedElement))}`);
    const pkgBefore = members(pkg);
    // The refused member in an edit of its own, committed: had its membership stayed, the commit would make
    // it, or refuse a membership without its member.
    const report = model.edit((edit) => {
      throws(TypeError, () => pkg.newOwnedRelationship("PartDefinition"), "a definition as a relationship", "concrete relationship");
      check(vehicle.newOwnedRelatedElement === undefined, "only a relationship owns related elements");
      throws(TypeError, () => edit.set(vehicle, "elementId", "x"), "a property the backend manages", "not set through an edit");
      throws(TypeError, () => pkg.createMember("PartDefinition", { properties: { declaredName: "Bad", isAbstract: "yes" } }),
        "a property of the wrong type", "isAbstract is a Boolean");
    });
    check(report.created.length === 0 && report.removed.length === 0,
      `the refused member and its membership are taken back: created ${report.created.map((e) => e.$metaclass)}, removed ${report.removed}`);
    check(same(members(pkg), pkgBefore) && model.find("Vehicles::Bad") === null, `the package reads ${JSON.stringify(members(pkg))}`);
    const aborted = model.edit((edit) => {
      const part = vehicle.createMember("PartUsage", { properties: { declaredName: "p" } });
      throws(Refused, () => part.newOwnedRelationship("FeatureTyping", { type: pkg }), "a package as a type", "Type, not a Package");
      edit.abort();
    });
    check(aborted === null, "the body aborted its edit");
  }],

  ["what the notation does not write is not answered", async () => {
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), vehicle = found(model, "Vehicles::Vehicle");
    const cases = [
      ["a KerML metaclass in a SysML file", () => pkg.createMember("Class", { properties: { declaredName: "C" } })],
      ["a feature of a definition through an OwningMembership",
        () => vehicle.createMember("PartUsage", { membership: "OwningMembership", properties: { declaredName: "p" } })],
      ["a name on an owned typing", () => vehicle.createMember("PartUsage", { properties: { declaredName: "q" } })
        .newOwnedRelationship("FeatureTyping", { declaredName: "t", type: found(model, "Vehicles::Motor") })],
    ];
    for (const [what, change] of cases) {
      const edit = model.edit();
      change();
      throws(NotAnswered, () => edit.commit(), what);
      edit.abort();
    }
  }],

  ["a reference to an unnamed new element is not answered", async () => {
    // The contract allows it; the SysML Toolkit writes text, which names what it refers to.
    const model = await vehicles();
    const pkg = found(model, "Vehicles"), vehicle = found(model, "Vehicles::Vehicle");
    const edit = model.edit();
    const anonymous = pkg.createMember("PartDefinition");
    vehicle.createMember("PartUsage", { properties: { declaredName: "p" } }).newOwnedRelationship("FeatureTyping", { type: anonymous });
    const x = throws(NotAnswered, () => edit.commit(), "the commit", "without a declaredName");
    check(!(x instanceof Refused), "not a contract refusal");
    edit.abort();
  }],

  ["a feature membership belongs in a type", async () => {
    const model = await vehicles();
    const edit = model.edit();
    found(model, "Vehicles").createMember("PartUsage", { membership: "FeatureMembership", properties: { declaredName: "p" } });
    throws(Refused, () => edit.commit(), "the commit", "owningType");
    edit.abort();
  }],
];

// ---------------------------------------------------------------- run

const failures = [];

async function run(section, cases, label, body) {
  const counts = { passed: 0, "not answered, as noted": 0, failed: 0 };
  for (const c of cases) {
    try {
      counts[await body(c)]++;
    } catch (x) {
      counts.failed++;
      const why = x instanceof CheckFailed ? x.message : `${x?.constructor?.name}: ${x?.message}`;
      failures.push(`${section}: ${label(c)}: ${why}`);
    } finally {
      closeSessions();
    }
  }
  if (counts["not answered, as noted"] === 0) delete counts["not answered, as noted"];
  console.log(`edit ${section} on the SysML Toolkit (JavaScript): ${JSON.stringify(counts)}`);
}

await run("examples", table.examples, (ex) => `${ex.change} ${ex.at} ${JSON.stringify(ex.args ?? {})}`, example);
await run("scripts", table.scripts, (sc) => sc.name, script);
await run("behaviors", behaviors, ([name]) => name, async ([, body]) => { await body(); return "passed"; });
if (failures.length) {
  console.error(failures.join("\n"));
  process.exit(1);
}
console.log("ALL JS EDIT CHECKS PASSED");
