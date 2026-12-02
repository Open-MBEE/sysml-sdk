"""TypeScript backend of the SDK generator.

Hierarchy strategy for single-inheritance languages: the metaclass
hierarchy becomes *interfaces* (TS interfaces support multiple
`extends`), all elements share one runtime representation (a Proxy),
and narrowing is done with one typed guard `is(el, "PartUsage")` whose
K→type mapping is the generated ClassMap.

Member naming (tools/naming.py): properties are properties under the
specification name (read-only unless an edit sets them, below); operations are methods under theirs, except an
operation that shares its name with a property (`instantiatedType`) or with
a key the Proxy answers itself (`valueOf`), which becomes
`instantiatedTypeOp()` / `valueOfOp()`. Every interface declares its whole
catalogue, operations included.

Edits (edit-metamodel.json): the properties a metaclass sets through an edit (its settable properties,
its relationship ends, and the end aliases that name them) are writable in its interface, typed by what
the setter takes; every other property stays readonly. The changes called on elements are methods of the
interfaces of the metaclasses they apply to (EDIT_METHODS).

Emits into ts/:
  meta.mjs      runtime metadata: PROPS, OPS, HIERARCHY (ancestor sets), ABSTRACT, FINDS, SETTERS,
                FACTORIES
  classes.d.ts  the interface hierarchy + ClassMap (compile-time surface)
"""

import json
import sys

from naming import (MM, ROOT, TS_RUNTIME_NAMES, as_meta, convenience_doc, convenience_runtime, flat_ops, op_member,
                    ref_target, spelling, unlimited_result, wrap)

CONVENIENCE = json.loads((ROOT / "convenience.json").read_text(encoding="utf-8"))["members"]
EDIT = json.loads((ROOT / "edit-metamodel.json").read_text(encoding="utf-8"))

# The types classes.d.ts takes from the hand-written typings (index.d.ts) for the edit members.
EDIT_IMPORTS = ["EditOptions", "Libraries", "MemberOptions", "Real", "Value", "ValueOptions"]


def setter_names(cls: str) -> list[str]:
    """The properties an edit sets on the metaclass: its settable properties, its relationship ends, and
    the end aliases (setting one sets the end it names)."""
    e = EDIT["classes"][cls]
    return sorted(set(e["settable"]) | set(e["ends"]) | set(e["endAliases"]))


def setter_type(cls: str, prop: str) -> str:
    """What the setter of a property takes: an element of the end's metaclass (for an alias, the end it
    names), or a value of the property's type; null where the property is optional and the binding
    library takes null (strings and enumeration literals)."""
    e = EDIT["classes"][cls]
    target = e["endAliases"].get(prop, prop)
    ty = e["types"][target]
    if target in e["ends"]:
        return "AnyElement" if ty == "Element" else ty
    if ty in EDIT["enums"]:
        base, nullable = ty, True
    elif ty == "String":
        base, nullable = "string", True
    elif ty == "Boolean":
        base, nullable = "boolean", False
    elif ty == "Integer":
        base, nullable = "number | bigint", False
    elif ty == "Real":
        base, nullable = "number | Real", False
    else:
        sys.exit(f"{cls}.{prop}: no TypeScript type for a settable {ty}")
    shape = MM[cls]["props"][prop]["shape"]
    if shape == "A":
        return f"readonly ({base})[]" if " " in base else f"readonly {base}[]"
    return f"{base} | null" if nullable and shape == "N" else base


def prop_lines(cls: str, prop: str, meta: dict) -> list[str]:
    """A property's declaration: readonly, or, for one an edit sets, writable with the setter's type (a
    getter and a setter where the two types differ)."""
    read = ts_type(meta)
    if prop not in SETTERS.get(cls, ()):
        return [f"  readonly {prop}: {read};"]
    write = setter_type(cls, prop)
    if write == read:
        return [f"  {prop}: {read};"]
    return [f"  get {prop}(): {read};", f"  set {prop}(value: {write});"]


def doc_lines(text: str, tags: list[str]) -> list[str]:
    """A member's JSDoc comment: the summary, then the tags."""
    out = ["  /**", *wrap(text, 100, "   * ", "   * ")]
    for t in tags:
        out += wrap(t, 100, "   * ", "   *   ")
    return out + ["   */"]


def union_type(name: str, doc: str, members: list[str]) -> list[str]:
    """`export type name = "a" | "b" | ...;` with its doc comment, wrapped."""
    union = " | ".join(json.dumps(m) for m in members)
    doc = [f"/** {doc} */"] if len(doc) <= 92 else ["/**", *wrap(doc, 100, " * ", " * "), " */"]
    if len(f"export type {name} = {union};") <= 100:
        return [*doc, f"export type {name} = {union};"]
    body = wrap(union, 100, "  ", "  ")
    return [*doc, f"export type {name} =", *body[:-1], body[-1] + ";"]


def enum_types() -> list[str]:
    """The enumerations whose literals a setter takes, as literal types."""
    out = []
    for name, literals in sorted(EDIT["enums"].items()):
        out += union_type(name, f"The literals of the enumeration {name}, by name, as a setter takes them.", literals)
    return out + [""]


def factory_types() -> list[str]:
    """The metaclasses the factories create, as literal types (edit-metamodel.json, factories)."""
    owning = sorted(n for n in EDIT["factories"]["ownedRelationship"]
                    if n == "OwningMembership" or "OwningMembership" in ancestors(n, set()))
    return [
        *union_type("OwnedRelationshipMetaclass", "The metaclasses newOwnedRelationship creates: the concrete "
                    "relationship metaclasses.", sorted(EDIT["factories"]["ownedRelationship"])),
        *union_type("OwnedRelatedElementMetaclass", "The metaclasses newOwnedRelatedElement and createMember "
                    "create: the concrete metaclasses.", sorted(EDIT["factories"]["ownedRelatedElement"])),
        *union_type("OwningMembershipMetaclass", "The memberships createMember makes: the concrete metaclasses "
                    "of owning memberships.", owning),
        "",
    ]


def settable_map(concrete: list[str]) -> list[str]:
    """SettableMap: per concrete metaclass, the properties a factory sets on a new element of it."""
    out = [
        "/** Per concrete metaclass, the properties a factory sets on a new element of it (newOwnedRelationship,",
        " * newOwnedRelatedElement, createMember): its settable properties and relationship ends, by name, each",
        " * as its setter takes it. */",
        "export interface SettableMap {",
    ]
    for n in concrete:
        out.append(f"  {n}: {{")
        out += [f"    {p}?: {setter_type(n, p)};" for p in SETTERS[n]]
        out.append("  };")
    return out + ["}", ""]


_EDIT_OPTION = ("@param options `edit`: the edit to collect the change into, an edit of this element's model; "
                "omitted, the model's open edit.")
_NO_OPEN_EDIT = ("@throws {NoOpenEdit} Without `edit`, when the model has no edit open (ReadOnly on a model that "
                 "does not edit).")


def method(name: str, summary: str, tags: list[str], signature: str) -> tuple[str, list[str]]:
    """An edit member: its name, and its declaration with its doc comment."""
    assert signature.startswith(name), (name, signature)
    return name, doc_lines(summary, tags) + [f"  {signature}"]


# The edit contract's changes called on elements, by the metaclass whose interface declares them (the
# runtime offers each on the elements of that metaclass and its subclasses: ELEMENT_EDITS in ts/edit.mjs).
EDIT_METHODS = {
    "Element": [
        method("newOwnedRelationship",
               "Create a relationship this element owns, its new last ownedRelationship (a membership, a typing, a "
               "specialization, an import), with these properties: `Edit.newOwnedRelationship(this, ...)`. The new "
               "relationship is pending until the edit commits: changes may name it, and reads throw Pending. A "
               "structure the edit leaves incomplete (a membership without its member) is refused at the commit.",
               ["@param metaclass A concrete relationship metaclass, by name.",
                "@param properties The new relationship's settable properties and ends, as `Edit.set` takes them.",
                _EDIT_OPTION, "@returns The new relationship, pending until the commit.", _NO_OPEN_EDIT],
               "newOwnedRelationship<K extends OwnedRelationshipMetaclass>(metaclass: K, properties?: SettableMap[K], "
               "options?: EditOptions): ClassMap[K];"),
        method("remove",
               "Remove this element, with everything it owns and the membership that declares it: "
               "`Edit.remove(this, options.cleanup)`. The cleanup is called for each element that refers to a "
               "removed one (`removeReferrer`, `removeReferringMember`, or a function of your own); without one, "
               "a removal of an element that is referred to is refused at the commit.",
               ["@param options `cleanup`, and `edit`: the edit to collect the change into, an edit of this "
                "element's model (omitted, the model's open edit).", _NO_OPEN_EDIT],
               "remove(options?: { cleanup?: import(\"./index.d.ts\").Cleanup } & EditOptions): void;"),
    ],
    "Namespace": [
        method("createValue",
               "In this namespace (the context), give the feature the value, replacing the one there: "
               "`Edit.createValue(this, feature, value)`. The context is the feature's owner: the feature's own "
               "value; a definition or usage that has the feature (owned or inherited): the value of its member "
               "that redefines the feature, a new one if it has none. Only the value clause changes.",
               ["@param feature The feature.",
                "@param value A number, a bigint, a Real, a Boolean, a string, null, a Quantity, or an element (a "
                "reference to a feature).",
                "@param options `isDefault` and `isInitial`: the kind of the value (omitted, the kind of the value "
                "replaced, bound for a new value); `edit`: the edit to collect the change into, an edit of this "
                "element's model (omitted, the model's open edit).", _NO_OPEN_EDIT],
               "createValue(feature: Feature, value: Value, options?: ValueOptions & EditOptions): void;"),
        method("clearValue",
               "In this namespace (the context), remove the feature's value: its own value when this is its owner, "
               "else the value of this namespace's member that redefines it, which stays: "
               "`Edit.clearValue(this, feature)`. Where there is no such value, nothing changes.",
               ["@param feature The feature.", _EDIT_OPTION, _NO_OPEN_EDIT],
               "clearValue(feature: Feature, options?: EditOptions): void;"),
        method("createMember",
               "Create a member of this namespace: a membership this namespace owns and the member in it, "
               "`Edit.createMember(this, ...)`. The membership: `options.membership`, else a FeatureMembership for "
               "a feature in a type, else an OwningMembership; its visibility `options.visibility` (omitted, the "
               "notation's default); the member's properties `options.properties`. When the member is refused, "
               "the membership is taken back.",
               ["@param metaclass The member's concrete metaclass, by name.",
                "@param options `membership`, `visibility`, `properties`, and `edit`: the edit to collect the change "
                "into, an edit of this element's model (omitted, the model's open edit).",
                "@returns The new member, pending until the commit.", _NO_OPEN_EDIT],
               "createMember<K extends OwnedRelatedElementMetaclass>(metaclass: K, options?: MemberOptions<K> & "
               "EditOptions): ClassMap[K];"),
    ],
    "Feature": [
        method("createValueIn",
               "Give this feature the value in the namespace `ctx`: `ctx.createValue(this, value)`.",
               ["@param ctx The context: the feature's owner, or a definition or usage that has the feature.",
                "@param value As `createValue` takes it.",
                "@param options `isDefault`, `isInitial` and `edit`, as `createValue` takes them.", _NO_OPEN_EDIT],
               "createValueIn(ctx: Namespace, value: Value, options?: ValueOptions & EditOptions): void;"),
        method("clearValueIn",
               "Remove this feature's value in the namespace `ctx`: `ctx.clearValue(this)`.",
               ["@param ctx The context: the feature's owner, or a definition or usage that has the feature.",
                _EDIT_OPTION, _NO_OPEN_EDIT],
               "clearValueIn(ctx: Namespace, options?: EditOptions): void;"),
    ],
    "Relationship": [
        method("newOwnedRelatedElement",
               "Create an element this relationship owns, its new last ownedRelatedElement (the member of a "
               "membership, the value of a feature value), with these properties: "
               "`Edit.newOwnedRelatedElement(this, ...)`. The new element is pending until the edit commits.",
               ["@param metaclass A concrete metaclass, by name.",
                "@param properties The new element's settable properties and ends, as `Edit.set` takes them.",
                _EDIT_OPTION, "@returns The new element, pending until the commit.", _NO_OPEN_EDIT],
               "newOwnedRelatedElement<K extends OwnedRelatedElementMetaclass>(metaclass: K, properties?: "
               "SettableMap[K], options?: EditOptions): ClassMap[K];"),
    ],
}
EDIT_MEMBERS = {name for methods in EDIT_METHODS.values() for name, _ in methods}
SETTERS = {cls: setter_names(cls) for cls in EDIT["classes"]}


def finds_of(name: str) -> list[dict]:
    """The convenience members a metaclass has: those of its own context and its ancestors'."""
    classes = {name} | ancestors(name, set())
    return [m for m in CONVENIENCE if m["on"] in classes]


def find_entry(m: dict) -> list:
    """FINDS row: [name, binding symbol suffix, params, result] (tools/naming.py, convenience_runtime)."""
    params, result = convenience_runtime(m)
    return [m["name"], spelling(m["name"], "python"), params, result]


def jsdoc(m: dict, over_list: bool = False) -> list[str]:
    """A convenience member's doc comment (tools/naming.py, convenience_doc) as JSDoc."""
    d = convenience_doc(m, "ts", over_list)
    out = ["  /**", *wrap(d["summary"], 100, "   * ", "   * ")]
    tags = [f"@param {n} {t}" for n, t in d["params"]] + [f"@returns {d['returns']}"]
    tags += [f"@throws {{{e}}} {t}" for e, t in d["throws"]]
    for t in tags:
        out += wrap(t, 100, "   * ", "   *   ")
    return out + ["   */"]


def find_params(m: dict) -> str:
    def ty(t):
        if t["kind"] == "element":
            return t["type"] if t["type"] != "Element" else "AnyElement"
        if t["kind"] == "enum":
            return t["type"]
        return {"Boolean": "boolean", "String": "string"}[t["type"]]
    return ", ".join(f"{p['name']}{'' if p['default'] is None else '?'}: {ty(p['type'])}" for p in m["params"])


def element_list_interface() -> list[str]:
    """ElementList: every member a list carries (element and string results), with a `this` parameter
    bounded by the member's context, so it can be called only on a list of a conforming type; a member
    with several contexts has a signature per context."""
    by_name: dict[str, list[dict]] = {}
    for m in CONVENIENCE:
        if convenience_runtime(m)[1] in ("elements", "element", "strings"):
            by_name.setdefault(m["name"], []).append(m)
    out = [
        "/** A list of elements carrying the convenience members of its elements: `xs.findPorts()` is the",
        " * elements' `findPorts()` in list order, list results concatenated, absent single results dropped. */",
        "export interface ElementList<T extends AnyElement = AnyElement> extends Array<T> {",
    ]
    for name in sorted(by_name):
        for m in by_name[name]:
            ctx = "AnyElement" if m["on"] == "Element" else m["on"]
            r = m["returns"]
            ret = "string[]" if r["kind"] == "primitive" else f"ElementList<{'AnyElement' if r['type'] == 'Element' else r['type']}>"
            params = find_params(m)
            out += jsdoc(m, over_list=True)
            out.append(f"  {name}<U extends {ctx}>(this: ElementList<U>{', ' + params if params else ''}): {ret};")
    out += ["}", ""]
    return out


def find_signature(m: dict) -> str:
    params = find_params(m)
    r = m["returns"]
    if r["kind"] == "map":
        ret = f"Map<string, {r['type']}>"
    elif r["kind"] == "element":
        base = r["type"] if r["type"] != "Element" else "AnyElement"
        ret = f"ElementList<{base}>" if r["many"] else f"{base} | null"
    elif r["kind"] == "literal":
        ret = "number | boolean | string"
    elif r["kind"] == "enum":  # an enumeration literal's name
        ret = "string"
    elif r["kind"] == "quantity":
        ret = 'import("./index.d.ts").Quantity'
    elif r["type"] == "String":
        ret = "string[]"
    elif r["type"] == "Boolean":
        ret = "boolean"
    else:
        ret = "number | null"
    return f"  {m['name']}({params}): {ret};"

OUT = ROOT / "ts"
OUT.mkdir(exist_ok=True)

def ts_type(meta):
    """Table row -> TS type (typed getters, table 0.5.0). Enum values are
    lowercase spec strings, typed as string for now."""
    if meta["kind"] == "element":
        base = meta["type"] if meta["type"] != "Element" else "AnyElement"
    elif meta["type"] == "Boolean":
        base = "boolean"
    elif meta["type"] in ("Integer", "Real"):
        base = "number"
    else:
        base = "string"
    return f"{base}[]" if meta["shape"] == "A" else f"{base} | null"

# Collision rule (TS backend): runtime members are $-prefixed
# ($id, $metaclass, $raw) and spec camelCase can never start with $. The
# Proxy additionally intercepts these keys before the member lookup —
# keep in sync with SPECIAL in ts/runtime.mjs.
PROXY_INTERCEPTED = set(TS_RUNTIME_NAMES)


def check_collisions():
    bad = []
    for cls, info in MM.items():
        for nm in list(info["props"]) + [o["name"] for o in info["ops"] if o["name"]]:
            if nm.startswith("$"):
                bad.append(f"spec name {cls}.{nm} starts with '$'")
        ops = {op_member(op["name"], "ts") for _, op in flat_ops(cls)}
        for nm in set(info["props"]) | ops:
            if nm in PROXY_INTERCEPTED:
                bad.append(f"spec member {cls}.{nm} is masked by the Proxy runtime")
        for nm in ops & set(info["props"]):
            bad.append(f"operation {cls}.{nm} collides with a property")
        # The edit members the runtime offers on elements are looked up after the specification's.
        for nm in (set(info["props"]) | ops) & EDIT_MEMBERS:
            bad.append(f"spec member {cls}.{nm} collides with an edit member")
    for m in CONVENIENCE:
        if m["name"] in EDIT_MEMBERS:
            bad.append(f"convenience member {m['name']} collides with an edit member")
    for name in EDIT_IMPORTS + ["OwnedRelationshipMetaclass", "OwnedRelatedElementMetaclass",
                                "OwningMembershipMetaclass", "SettableMap", "Scope", "VisibilityFilter"]:
        if name in MM:
            bad.append(f"metaclass {name} collides with a type classes.d.ts declares or imports")
    for name in EDIT["enums"]:
        if name in MM or name in EDIT_IMPORTS:
            bad.append(f"enumeration {name} collides with a metaclass or an imported type")
    if set(EDIT["classes"]) != set(MM):
        bad.append("edit-metamodel.json and metamodel.json name different metaclasses")
    concrete = {n for n, i in MM.items() if not i["abstract"]}
    for containment, names in EDIT["factories"].items():
        for n in set(names) - concrete:
            bad.append(f"factory {containment} creates {n}, which is not a concrete metaclass")
    for cls in EDIT["classes"]:
        for p in SETTERS[cls]:
            if p not in MM[cls]["props"]:
                bad.append(f"{cls}.{p} is set through an edit but is not a property of {cls}")
    if bad:
        sys.exit("collision rule violated:\n  " + "\n  ".join(bad))


def ancestors(name, acc):
    for b in MM[name]["bases"]:
        if b not in acc:
            acc.add(b)
            ancestors(b, acc)
    return acc


def main():
    check_collisions()
    # ---- meta.mjs ----------------------------------------------------------
    props = {}
    ops = {}
    hier = {}
    for name, info in MM.items():
        if info["props"]:
            # [shape, derived], and the metaclass a reference must be an instance of (ref_target)
            props[name] = {
                p: [m["shape"], int(m["derived"])] + ([ref_target(m)] if ref_target(m) else [])
                for p, m in sorted(info["props"].items())
            }
        # member name -> [declaring class, specification name], and "unlimited" for an UnlimitedNatural result
        flat = flat_ops(name)
        if flat:
            ops[name] = {op_member(op["name"], "ts"): [decl, op["name"]] + (["unlimited"] if unlimited_result(op) else [])
                         for decl, op in flat}
        hier[name] = sorted(ancestors(name, set()))
    finds = {name: {m["name"]: find_entry(m) for m in finds_of(name)} for name in sorted(MM)}
    finds = {k: v for k, v in finds.items() if v}
    meta = [
        "// Generated — do not edit. Sources: metamodel.json, edit-metamodel.json",
        f"export const PROPS = {json.dumps(props)};",
        f"export const OPS = {json.dumps(ops)};",
        f"export const HIERARCHY = {json.dumps(hier)};",
        f"export const ABSTRACT = {json.dumps(sorted(n for n, i in MM.items() if i['abstract']))};",
        "// Per metaclass: convenience member name to [name, binding symbol suffix, params, result].",
        f"export const FINDS = {json.dumps(finds)};",
        "// Per metaclass: the properties an edit sets (settable properties, relationship ends, end aliases).",
        f"export const SETTERS = {json.dumps({n: SETTERS[n] for n in sorted(SETTERS)})};",
        "// Per containment property: the metaclasses an edit creates in it.",
        f"export const FACTORIES = {json.dumps({k: sorted(v) for k, v in sorted(EDIT['factories'].items())})};",
        "// Per containment property: the metaclasses an edit does not create (the contract refuses them).",
        f"export const NOT_CREATED = {json.dumps({k: sorted(v) for k, v in sorted(EDIT['notCreated'].items())})};",
    ]
    (OUT / "meta.mjs").write_text("\n".join(meta), encoding="utf-8", newline="\n")

    # ---- classes.d.ts ------------------------------------------------------
    lines = [
        "// Generated — do not edit. Sources: metamodel.json, edit-metamodel.json",
        "// The metaclass hierarchy as interfaces (multiple extends is legal",
        "// in TS); runtime representation is a Proxy — narrow with is().",
        "// Unresolved references THROW UnresolvedReference at access time",
        "// (the SDK requires resolved models), so reference types are clean.",
        "// The properties an edit sets are writable, typed by what their setters take.",
        "",
        f'import type {{ {", ".join(EDIT_IMPORTS)} }} from "./index.d.ts";',
        "",
        "/** Which members a convenience list reads: the element's own, those it inherits (for a",
        " * namespace's members, imported ones too), or both. A list of features gives its own first; a list",
        " * of members or definitions, outside the owned scope, is in the backend's order. */",
        'export type Scope = "owned" | "inherited" | "all";',
        "/** Which visibilities a convenience list keeps: every one, public and protected, or public. */",
        'export type VisibilityFilter = "any" | "protected" | "public";',
        "",
        *enum_types(),
        *factory_types(),
        "// Any element: the runtime members, and the members of the metaclass Element, which",
        "// every element has.",
        "export interface AnyElement {",
        "  readonly $id: string;      // runtime members are $-prefixed:",
        "  readonly $handle: string;  // spec camelCase can never collide",
        "  readonly $metaclass: string;",
        '  readonly $model: import("./index.d.ts").Model;',
        "  $raw(prop: string): unknown;",
    ]
    for p, m in sorted(MM["Element"]["props"].items()):
        lines += prop_lines("Element", p, m)
    for _, op in flat_ops("Element"):
        args = ", ".join(f"{a}: {ts_type(as_meta(tr))}" for a, tr in zip(op["params"], op["paramTypes"]))
        ret = ts_type(as_meta(op["returns"])) if op["returns"] else "unknown"
        lines.append(f"  {op_member(op['name'], 'ts')}({args}): {ret};")
    for m in CONVENIENCE:
        if m["on"] == "Element":
            lines += jsdoc(m)
            lines.append(find_signature(m))
    for _, decl in EDIT_METHODS.get("Element", []):
        lines += decl
    lines += ["}", ""]
    n_props = 0
    for name, info in sorted(MM.items()):
        if name == "Element":
            continue
        bases = [b if b != "Element" else "AnyElement" for b in info["bases"]] or [
            "AnyElement"
        ]
        lines.append(f"export interface {name} extends {', '.join(bases)} {{")
        for p, m in sorted(info["props"].items()):
            # re-declaring inherited props identically is legal; keep flat
            lines += prop_lines(name, p, m)
            n_props += 1
        for _, op in flat_ops(name):
            args = ", ".join(f"{a}: {ts_type(as_meta(tr))}"
                             for a, tr in zip(op["params"], op["paramTypes"]))
            ret = ts_type(as_meta(op["returns"])) if op["returns"] else "unknown"
            lines.append(f"  {op_member(op['name'], 'ts')}({args}): {ret};")
        for m in CONVENIENCE:
            if m["on"] == name:
                lines += jsdoc(m)
                lines.append(find_signature(m))
        for _, decl in EDIT_METHODS.get(name, []):
            lines += decl
        lines.append("}")
        lines.append("")
    conc = sorted(n for n, i in MM.items() if not i["abstract"])
    lines.append("// Concrete metaclasses only — the mintable @type values.")
    lines.append("export interface ClassMap {")
    for n in conc:
        lines.append(f"  {n}: {n};")
    lines.append("}")
    lines.append("")
    lines += settable_map(conc)
    lines.extend(element_list_interface())
    lines.append("// Every metaclass, abstract included — the narrowable kinds")
    lines.append("// (is(el, \"Classifier\") narrows to an abstract interface).")
    lines.append("export interface TypeMap {")
    for n in sorted(MM):
        lines.append(f"  {n}: {'AnyElement' if n == 'Element' else n};")
    lines.append("}")
    lines.append("")
    (OUT / "classes.d.ts").write_text("\n".join(lines), encoding="utf-8", newline="\n")
    print(f"ts backend: {len(MM) - 1} interfaces, {n_props} property rows, "
          f"{len(conc)} in ClassMap")


if __name__ == "__main__":
    main()
