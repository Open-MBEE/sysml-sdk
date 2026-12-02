"""Java backend of the SDK generator.

Hierarchy strategy: interfaces with *default methods* —
every property and operation carries its body on the interface; one
package-private empty class per concrete metaclass (all in Impls.java —
one file may hold many non-public top-level classes) makes
`el instanceof Classifier` real Java narrowing.

Collision rule (Java): runtime members are $-prefixed ($id, $handle,
$metaclass, $model, $raw) — legal in mechanically generated Java source,
and spec camelCase can never start with $. Enforced by check_collisions()
below, together with the flattened-catalog superset invariant that Java's
default-method diamond rule requires (a class inheriting the same default
from two unrelated interfaces is a compile error; a full own catalog on
every interface makes the own declaration most specific everywhere).

Operations are answered by the model's backend (Model.call): the
SysML Toolkit answers the ones it can and refuses the others; a payload
refuses them all.

Member naming (tools/naming.py): every property is read through a getter,
`get` + the specification name (`getQualifiedName()`); operations keep their
specification names, so the two never collide. Every interface declares its
whole catalogue, operations included, which also keeps the default-method
diamond rule satisfied for operations.

The edit contract (edit.toml, edit-metamodel.json): every property a metaclass
sets (its `settable`, `ends` and `endAliases`) gets a setter, `set` + the
specification name (`setDeclaredName(String)`), which calls the runtime's
`$set` into the model's open edit. A setter one interface declares is
inherited by its subinterfaces, where the metaclass may not set the property
(a derived redefinition, a member fixed by ownership): there the subinterface
re-declares it as a setter that throws UnsupportedOperationException. Every
interface declares the setters of its whole ancestry this way, which keeps
the default-method diamond rule satisfied for setters too. The generated
Namespace and Relationship interfaces also extend the runtime's
NamespaceEdits and RelationshipEdits (createMember, newOwnedRelatedElement),
and EditTable.java carries the table the runtime checks a change against.

Emits into java/src/<package>/classes/ (wiped first — everything in that
package is generated): one interface file per metaclass, Impls.java,
ClassMap.java, EditTable.java. The package comes from tools/naming.py.
"""

import json
import re
import sys

from naming import (JAVA_PACKAGE, JAVA_SRC, MM, ROOT, as_meta, convenience_doc, convenience_generic_doc,
                    convenience_runtime, flat_ops, getter,
                    op_member, ref_target, spelling, unlimited_result, wrap)

CONVENIENCE = json.loads((ROOT / "convenience.json").read_text(encoding="utf-8"))["members"]
EDIT = json.loads((ROOT / "edit-metamodel.json").read_text(encoding="utf-8"))

OUT = JAVA_SRC / "classes"

# The edit contract's changes on a namespace and on a relationship: runtime interfaces the generated
# Namespace and Relationship interfaces extend.
EDIT_MIXINS = {"Namespace": f"{JAVA_PACKAGE}.NamespaceEdits", "Relationship": f"{JAVA_PACKAGE}.RelationshipEdits"}

# The edit members of the runtime (Element, NamespaceEdits, RelationshipEdits); no generated member may
# take one of these names.
EDIT_MEMBERS = {"createValue", "createValueIn", "clearValue", "clearValueIn", "newOwnedRelationship",
                "newOwnedRelatedElement", "createMember", "remove"}

JAVA_KEYWORDS = set(
    "abstract assert boolean break byte case catch char class const continue "
    "default do double else enum extends final finally float for goto if "
    "implements import instanceof int interface long native new package private "
    "protected public return short static strictfp super switch synchronized "
    "this throw throws transient try void volatile while true false null "
    "var yield record sealed permits".split()
)

RUNTIME_TYPES = {"Element", "El", "Backend", "PayloadBackend", "Model", "Json",
                 "UnresolvedRef", "ClassMap", "Impls", "EditTable", "Edit", "EditBackend", "EditReport",
                 "TextEdit", "Finding", "Quantity", "NamespaceEdits", "RelationshipEdits"}

# Methods every Java object has; no generated member may take one of these names.
OBJECT_METHODS = {"getClass", "hashCode", "equals", "toString", "notify", "notifyAll",
                  "wait", "clone", "finalize"}

HEADER = "// Generated — do not edit. Source: metamodel.json via tools/gen_classes_java.py."


def java_sig(meta, qualifier=""):
    """Table row -> (return type, $-converter) for typed getters (0.5.0).
    Enum values are lowercase spec strings, typed String. `qualifier` prefixes
    metaclass types, for code outside the classes package."""
    k, t = meta["kind"], meta["type"]
    if k == "element":
        base, helper = (f"{JAVA_PACKAGE}.Element" if t == "Element" else qualifier + t), "$ref"
    elif t == "Boolean":
        base, helper = "Boolean", "$bool"
    elif t == "Integer":
        base, helper = "Long", "$int"
    elif t == "Real":
        base, helper = "Double", "$real"
    else:
        base, helper = "String", "$string"
    if meta["shape"] == "A":
        return f"java.util.List<{base}>", "$list"
    return base, helper


def ancestors(name, acc):
    for b in MM[name]["bases"]:
        if b not in acc:
            acc.add(b)
            ancestors(b, acc)
    return acc


def check_collisions():
    bad = []
    if set(EDIT["classes"]) != set(MM):
        bad.append("edit-metamodel.json and metamodel.json list different metaclasses; rerun tools/gen_edit_metamodel.py")
    for cls, info in MM.items():
        if cls != "Element" and (cls in RUNTIME_TYPES or f"{cls}El" in MM):
            bad.append(f"class name {cls} shadows a runtime type or impl name")
        for nm in list(info["props"]) + [o["name"] for o in info["ops"] if o["name"]]:
            if nm.startswith("$"):
                bad.append(f"spec name {cls}.{nm} starts with '$'")
        ops = {op_member(op["name"], "java") for _, op in flat_ops(cls)}
        getters = {getter(p) for p in info["props"]}
        setters = {setter(p) for c in [cls, *ancestors(cls, set())] for p in own_setters(c)}
        for nm in ops:
            if nm in JAVA_KEYWORDS:
                bad.append(f"operation {cls}.{nm} is a Java keyword (no escape exists)")
        for nm in (ops | getters | setters) & OBJECT_METHODS:
            bad.append(f"member {cls}.{nm} would override a java.lang.Object method")
        for nm in ops & getters:
            bad.append(f"operation {cls}.{nm} collides with a property getter")
        for nm in setters & (ops | getters):
            bad.append(f"setter {cls}.{nm} collides with an operation or a property getter")
        for nm in (ops | getters | setters) & EDIT_MEMBERS:
            bad.append(f"member {cls}.{nm} collides with an edit member of the runtime")
        # Java diamond rule: the own catalog must cover every ancestor's
        own = set(info["props"])
        for a in ancestors(cls, set()):
            if a == "Element":
                continue  # spec root merges into the runtime Element interface
            missing = set(MM[a]["props"]) - own
            if missing:
                bad.append(
                    f"{cls} lacks {sorted(missing)} declared by ancestor {a} — "
                    f"default-method diamonds become possible"
                )
    for nm in {spelling(m["name"], "java") for m in CONVENIENCE} & EDIT_MEMBERS:
        bad.append(f"convenience member {nm} collides with an edit member of the runtime")
    if bad:
        sys.exit("collision rule violated:\n  " + "\n  ".join(bad))


def member_lines(name, qualifier=""):
    """The default methods of a metaclass: a getter per property, then its operations."""
    props, ops = [], []
    for p, meta in sorted(MM[name]["props"].items()):
        rtype, conv = java_sig(meta, qualifier)
        kind = f", {qualifier}{ref_target(meta)}.class" if ref_target(meta) else ""
        props.append(f'    default {rtype} {getter(p)}() {{ return {conv}($model().read(this, "{p}"{kind})); }}')
    for decl, op in flat_ops(name):
        oname = op["name"]
        names = [a + "_" if a in JAVA_KEYWORDS else a for a in op["params"]]
        params = ", ".join(
            f"{java_sig(as_meta(tr), qualifier)[0]} {a}" for a, tr in zip(names, op["paramTypes"])
        )
        call = f'$model().call(this, "{oname}", new Object[] {{{", ".join(names)}}})'
        if unlimited_result(op):
            # an UnlimitedNatural, as the convenience members' bounds: a Literal, `*` unbounded
            rtype, body = f"{JAVA_PACKAGE}.Literal", f"return $unlimited({call});"
        elif op["returns"]:
            rtype, conv = java_sig(as_meta(op["returns"]), qualifier)
            body = f"return {conv}({call});"
        else:
            rtype, body = "Object", f"return {call};"
        ops.append(f"    default {rtype} {op_member(oname, 'java')}({params}) {{ {body} }}")
    return props, ops


def setter(prop: str) -> str:
    """A property's setter: `set` + the specification name, first letter capitalized, as the getter is `get` + it."""
    return "set" + prop[0].upper() + prop[1:]


def own_setters(cls: str) -> dict:
    """The properties the metaclass sets (edit-metamodel.json: its settable properties, its ends, and the
    names of the ends another of its ends redefines), each with its type."""
    e = EDIT["classes"][cls]
    return {p: e["types"][p] for p in [*e["settable"], *e["ends"], *e["endAliases"]]}


def setter_params(cls: str, prop: str, ty: str, qualifier: str = "") -> list[str]:
    """The Java types a setter takes for a property of type `ty`: a Boolean as boolean, an Integer as long, a
    Real as double and, written exactly, as a BigDecimal, a String or an enumeration literal's name as String
    (the getters read an enumeration literal by its name), an end as an element of its metaclass; a property
    of many values as a list."""
    if ty == "Boolean":
        base = ["boolean"]
    elif ty == "Integer":
        base = ["long"]
    elif ty == "Real":
        base = ["double", "java.math.BigDecimal"]
    elif ty == "String" or ty in EDIT["enums"]:
        base = ["String"]
    elif ty in MM:
        base = [f"{JAVA_PACKAGE}.Element" if ty == "Element" else qualifier + ty]
    else:
        raise SystemExit(f"{cls}.{prop}: no Java type for a setter of {ty}")
    if MM[cls]["props"].get(prop, {}).get("shape") == "A":
        boxed = {"boolean": "Boolean", "long": "Long", "double": "Double"}
        return [f"java.util.List<{boxed.get(t, t)}>" for t in base[:1]]
    return base


def doc_line(text: str) -> list[str]:
    """A Javadoc comment of plain text (its tags written as given): one line where it fits in 100 columns."""
    one = f"    /** {text} */"
    if len(one) <= 100:
        return [one]
    return ["    /**", *wrap(text, 100, "     * ", "     * "), "     */"]


def setter_lines(name: str, qualifier: str = "") -> list[str]:
    """The setters of a metaclass: one per property it sets, calling the runtime's $set into the model's open
    edit; and, for a property an ancestor sets and this metaclass does not, a setter that throws
    UnsupportedOperationException (so that every interface declares the setters of its whole ancestry)."""
    own = own_setters(name)
    edit = EDIT["classes"][name]
    sigs: dict[tuple[str, str], str] = {}
    for c in [name, *sorted(ancestors(name, set()))]:
        for p, ty in own_setters(c).items():
            for t in setter_params(c, p, ty, qualifier):
                sigs.setdefault((p, t), ty)
    out = []
    tail = "in the model's open edit (NoOpenEditException without one)"
    for (p, t) in sorted(sigs):
        if p in own:
            if p in edit["endAliases"]:
                text = f"Sets the end {{@code {edit['endAliases'][p]}}}, which redefines {{@code {p}}}, {tail}."
            elif p in edit["ends"]:
                text = f"Makes this relationship relate {{@code value}} at its end {{@code {p}}}, {tail}."
            elif t == "java.math.BigDecimal":
                text = f"Sets {{@code {p}}} to the decimal given, exactly, {tail}."
            else:
                text = f"Sets {{@code {p}}} {tail}."
            body = f'$set("{p}", value);'
        else:
            why = "derived" if MM[name]["props"].get(p, {}).get("derived") else "not set through an edit"
            text = (f"The metaclass {name} does not set {{@code {p}}}: it is {why} here (edit-metamodel.json). "
                    "Throws UnsupportedOperationException.")
            body = f'throw new UnsupportedOperationException("{name}.{p} is {why} (edit-metamodel.json)");'
        out += doc_line(text)
        out.append(f"    default void {setter(p)}({t} value) {{ {body} }}")
    return out


def write_edit_table() -> int:
    """EditTable.java: the edit contract's metamodel layer for the runtime (edit-metamodel.json): per metaclass,
    the properties it sets, the ends it retargets and the end names it sets them by; the metaclasses each
    containment property creates."""
    classes = EDIT["classes"]

    def names(field: str) -> list[str]:
        return [f'        m.put("{c}", names("{" ".join(classes[c][field])}"));' for c in sorted(classes) if classes[c][field]]

    def creatable(field: str) -> str:
        # what the call takes: what it creates, and what the contract refuses to create (the backend refuses it)
        return f'names("{" ".join(sorted(EDIT["factories"][field] + EDIT["notCreated"][field]))}")'

    aliases = [f'        m.put("{c}", aliases("{" ".join(f"{k}={v}" for k, v in sorted(classes[c]["endAliases"].items()))}"));'
               for c in sorted(classes) if classes[c]["endAliases"]]
    lines = [
        "// Generated — do not edit. Source: edit-metamodel.json via tools/gen_classes_java.py.",
        f"package {JAVA_PACKAGE}.classes;",
        "",
        "import java.util.Collections;",
        "import java.util.LinkedHashMap;",
        "import java.util.Map;",
        "import java.util.Set;",
        "",
        "/** The metamodel layer of the edit contract (edit-metamodel.json), as the runtime checks a change against",
        " * it: per metaclass, the properties an edit sets and the relationship ends it retargets, and the",
        " * metaclasses each containment property creates. */",
        "public final class EditTable {",
        "    private EditTable() { }",
        "",
        "    /** Per metaclass, the properties an edit sets (its {@code settable}). */",
        "    public static final Map<String, Set<String>> SETTABLE = settable();",
        "",
        "    /** Per metaclass, the relationship ends an edit retargets (its {@code ends}). */",
        "    public static final Map<String, Set<String>> ENDS = ends();",
        "",
        "    /** Per metaclass, the names an end is also set by, each to the end that redefines it (its",
        "     * {@code endAliases}: on a FeatureTyping, {@code general} is its {@code type}). */",
        "    public static final Map<String, Map<String, String>> END_ALIASES = endAliases();",
        "",
        "    /** The metaclasses an element's new owned relationship can be: the concrete relationships. */",
        f"    public static final Set<String> NEW_OWNED_RELATIONSHIP = {creatable('ownedRelationship')};",
        "",
        "    /** The metaclasses a relationship's new owned related element can be: the concrete metaclasses. */",
        f"    public static final Set<String> NEW_OWNED_RELATED_ELEMENT = {creatable('ownedRelatedElement')};",
        "",
        "    /** Whether the metaclass sets the property: a settable property, or a relationship end (by its name,",
        "     * or by the name of an end it redefines). */",
        "    public static boolean settable(String metaclass, String property) {",
        "        return SETTABLE.getOrDefault(metaclass, Set.of()).contains(property)",
        "            || ENDS.getOrDefault(metaclass, Set.of()).contains(property)",
        "            || END_ALIASES.getOrDefault(metaclass, Map.of()).containsKey(property);",
        "    }",
        "",
        "    private static Set<String> names(String spaced) {",
        "        return spaced.isEmpty() ? Set.of() : Set.of(spaced.split(\" \"));",
        "    }",
        "",
        "    private static Map<String, String> aliases(String spaced) {",
        "        Map<String, String> m = new LinkedHashMap<>();",
        "        for (String pair : spaced.split(\" \")) {",
        "            int eq = pair.indexOf('=');",
        "            m.put(pair.substring(0, eq), pair.substring(eq + 1));",
        "        }",
        "        return Collections.unmodifiableMap(m);",
        "    }",
        "",
        "    private static Map<String, Set<String>> settable() {",
        "        Map<String, Set<String>> m = new LinkedHashMap<>();",
        *names("settable"),
        "        return Collections.unmodifiableMap(m);",
        "    }",
        "",
        "    private static Map<String, Set<String>> ends() {",
        "        Map<String, Set<String>> m = new LinkedHashMap<>();",
        *names("ends"),
        "        return Collections.unmodifiableMap(m);",
        "    }",
        "",
        "    private static Map<String, Map<String, String>> endAliases() {",
        "        Map<String, Map<String, String>> m = new LinkedHashMap<>();",
        *aliases,
        "        return Collections.unmodifiableMap(m);",
        "    }",
        "}",
        "",
    ]
    (OUT / "EditTable.java").write_text("\n".join(lines), encoding="utf-8", newline="\n")
    return len(classes)


def find_const(name: str) -> str:
    """The Finds constant of a convenience member: FIND_PARTS for findParts."""
    return re.sub(r"(?<!^)(?=[A-Z])", "_", name).upper()


def javadoc(m: dict, over_list: bool = False, params: list | None = None) -> list[str]:
    """A convenience member's doc comment (tools/naming.py, convenience_doc) as Javadoc, its text
    escaped for HTML; `params`, the parameters an overload takes."""
    return javadoc_text(convenience_doc(m, "java", over_list, params))


def javadoc_text(d: dict) -> list[str]:
    """A doc comment in convenience_doc's form as Javadoc, its text escaped for HTML."""

    def x(text: str) -> str:
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("@", "&#64;")

    out = ["    /**", *wrap(x(d["summary"]), 100, "     * ", "     * "), "     *"]
    tags = [f"@param {n} {x(t)}" for n, t in d["params"]] + [f"@return {x(d['returns'])}"]
    tags += [f"@throws {e if e.startswith('java.') else JAVA_PACKAGE + '.' + e} {x(t)}" for e, t in d["throws"]]
    for t in tags:
        out += wrap(t, 100, "     * ", "     *     ")
    return out + ["     */"]


def find_lines(name, qualifier=""):
    """The default methods of the convenience members declared on a metaclass: the member with every
    parameter, and an overload for each run of trailing parameters left at their defaults."""
    rt = f"{JAVA_PACKAGE}."
    out = []
    for m in CONVENIENCE:
        if m["on"] != name:
            continue

        def ptype(t):
            if t["kind"] == "element":
                return f"{JAVA_PACKAGE}.Element" if t["type"] == "Element" else qualifier + t["type"]
            if t["kind"] == "enum":
                return rt + t["type"]
            return {"Boolean": "boolean", "String": "String"}[t["type"]]

        def default(p):
            t = p["type"]
            if t["kind"] == "enum":
                return f"{rt}{t['type']}.{p['default'].upper()}"
            return "true" if p["default"] is True else "false" if p["default"] is False else json.dumps(p["default"])

        r = m["returns"]
        _, result = convenience_runtime(m)
        if result == "map":
            rtype, conv = f"java.util.Map<String, {qualifier + r['type']}>", "$map"
        elif result == "quantity":
            rtype, conv = f"{JAVA_PACKAGE}.Quantity", f"({JAVA_PACKAGE}.Quantity) "
        elif r["kind"] == "element":
            base = f"{JAVA_PACKAGE}.Element" if r["type"] == "Element" else qualifier + r["type"]
            if r["many"]:
                rtype = list_class(r["type"], qualifier)
                made = rtype if r["type"] != "Element" else f"{JAVA_PACKAGE}.ElementList<>"
                conv = f"new {made}($list"
            else:
                rtype, conv = base, "$ref"
        else:
            lit = f"{JAVA_PACKAGE}.Literal"
            rtype, conv = {"bool": ("boolean", "Boolean.TRUE.equals"), "int": (lit, f"({lit}) "),
                           "unlimited": (lit, f"({lit}) "), "real": ("Double", "(Double) "),
                           "strings": ("java.util.List<String>", "$list"), "literal": (lit, f"({lit}) "),
                           "enum": ("String", "$enum")}[result]
        method = spelling(m["name"], "java")
        params = m["params"]
        names = [p["name"] for p in params]
        decl = ", ".join(f"{ptype(p['type'])} {p['name']}" for p in params)
        args = "".join(f", {n}" for n in names)
        call = f"$model().findMember(this, {JAVA_PACKAGE}.classes.Finds.{find_const(m['name'])}{args})"
        out += javadoc(m)
        closing = "))" if conv.startswith("new ") else ")"
        out.append(f"    default {rtype} {method}({decl}) {{ return {conv}({call}{closing}; }}")
        first_default = next((i for i, p in enumerate(params) if p["default"] is not None), len(params))
        for k in range(len(params) - 1, first_default - 1, -1):
            head = ", ".join(f"{ptype(p['type'])} {p['name']}" for p in params[:k])
            passed = ", ".join(names[:k] + [default(p) for p in params[k:]])
            out += javadoc(m, params=params[:k])
            out.append(f"    default {rtype} {method}({head}) {{ return {method}({passed}); }}")
        if result == "literal" and not r["optional"]:
            # The generic shortcut: the value read as the class given (Literal.as).
            if params:
                raise SystemExit(f"{m['name']}: a literal member with parameters has no generic overload yet")
            out += javadoc_text(convenience_generic_doc(m, "java"))
            out.append(f"    default <T> T {method}(java.lang.Class<T> type) {{ return {method}().as(type); }}")
    return out


def list_class(type_name: str, qualifier: str = "") -> str:
    """The typed list of a metaclass: PartUsageList; ElementList<Element> for Element."""
    if type_name == "Element":
        return f"{JAVA_PACKAGE}.ElementList<{JAVA_PACKAGE}.Element>"
    return f"{qualifier}{type_name}List"


def list_contexts() -> list[str]:
    return sorted({m["on"] for m in CONVENIENCE})


def list_types() -> list[str]:
    """The metaclasses that get a typed list: every element result type of a member, and every
    context class (so that a list of it can be lifted), Element excepted (ElementList itself)."""
    types = {m["returns"]["type"] for m in CONVENIENCE if m["returns"]["kind"] == "element"}
    types |= set(list_contexts())
    return sorted(types - {"Element"})


def list_member_lines(m: dict) -> list[str]:
    """A member on a list (ElementList): the member with every parameter and the overloads for its
    defaults, answered by Model.findAll over the list's elements."""
    rt = f"{JAVA_PACKAGE}."

    def ptype(t):
        if t["kind"] == "element":
            return f"{JAVA_PACKAGE}.Element" if t["type"] == "Element" else t["type"]
        if t["kind"] == "enum":
            return rt + t["type"]
        return {"Boolean": "boolean", "String": "String"}[t["type"]]

    def default(p):
        t = p["type"]
        if t["kind"] == "enum":
            return f"{rt}{t['type']}.{p['default'].upper()}"
        return "true" if p["default"] is True else "false" if p["default"] is False else json.dumps(p["default"])

    r = m["returns"]
    passed_all = "".join(f", {p['name']}" for p in m["params"])
    find_all = f"{JAVA_PACKAGE}.Model.findAll($elements(), Finds.{find_const(m['name'])}{passed_all})"
    if r["kind"] == "element":
        rtype = list_class(r["type"])
        made = rtype if r["type"] != "Element" else f"{JAVA_PACKAGE}.ElementList<>"
        body = f"new {made}({find_all})"
    else:
        rtype, body = "java.util.List<String>", find_all
    method = spelling(m["name"], "java")
    params = m["params"]
    names = [p["name"] for p in params]
    decl = ", ".join(f"{ptype(p['type'])} {p['name']}" for p in params)
    out = javadoc(m, over_list=True) + [f"    default {rtype} {method}({decl}) {{ return {body}; }}"]
    first_default = next((i for i, p in enumerate(params) if p["default"] is not None), len(params))
    for k in range(len(params) - 1, first_default - 1, -1):
        head = ", ".join(f"{ptype(p['type'])} {p['name']}" for p in params[:k])
        passed = ", ".join(names[:k] + [default(p) for p in params[k:]])
        out += javadoc(m, over_list=True, params=params[:k])
        out.append(f"    default {rtype} {method}({head}) {{ return {method}({passed}); }}")
    return out


def write_lists() -> int:
    """The typed lists: a …ListOps interface per class that declares convenience members, with the
    members a list carries (element and string results) as default methods; and a …List class per
    metaclass of list_types(), implementing the …ListOps of the classes its elements conform to
    (Element's through ElementList)."""
    for ctx in list_contexts():
        members = [m for m in CONVENIENCE
                   if m["on"] == ctx and convenience_runtime(m)[1] in ("elements", "element", "strings")]
        lines = [
            HEADER,
            f"package {JAVA_PACKAGE}.classes;",
            "",
            f"/** The convenience members of {ctx} over a list of {ctx} elements (see {JAVA_PACKAGE}.ElementList). */",
            f"public interface {ctx}ListOps {{",
            "    /** The list's elements. */",
            f"    java.util.List<? extends {JAVA_PACKAGE}.Element> $elements();",
            "",
        ]
        for m in members:
            lines += list_member_lines(m)
        lines += ["}", ""]
        (OUT / f"{ctx}ListOps.java").write_text("\n".join(lines), encoding="utf-8", newline="\n")
    contexts = set(list_contexts())
    for t in list_types():
        ops = sorted(c for c in contexts if c != "Element" and (c == t or c in ancestors(t, set())))
        implements = f" implements {', '.join(c + 'ListOps' for c in ops)}" if ops else ""
        lines = [
            HEADER,
            f"package {JAVA_PACKAGE}.classes;",
            "",
            f"/** A list of {t} elements carrying their convenience members (see {JAVA_PACKAGE}.ElementList). */",
            f"public final class {t}List extends {JAVA_PACKAGE}.ElementList<{t}>{implements} {{",
            f"    public {t}List(java.util.Collection<? extends {t}> elements) {{",
            "        super(elements);",
            "    }",
            "}",
            "",
        ]
        (OUT / f"{t}List.java").write_text("\n".join(lines), encoding="utf-8", newline="\n")
    return len(list_types())


def write_finds():
    """Finds.java: one Find descriptor per convenience member name."""
    seen = {}
    for m in CONVENIENCE:
        seen.setdefault(m["name"], m)
    lines = [
        HEADER,
        f"package {JAVA_PACKAGE}.classes;",
        "",
        f"import {JAVA_PACKAGE}.Find;",
        "",
        "/** The convenience members' descriptors (convenience.json), one per member name. */",
        "public final class Finds {",
        "    private Finds() { }",
        "",
    ]
    for name, m in sorted(seen.items()):
        params, result = convenience_runtime(m)
        pnames = ", ".join(json.dumps(p[0]) for p in params)
        kinds = ", ".join(json.dumps(p[1]) for p in params)
        lines.append(f'    public static final Find {find_const(name)} = new Find("{name}", "{spelling(name, "python")}", '
                     f'new String[] {{{pnames}}}, new String[] {{{kinds}}}, "{result}");')
    lines += ["}", ""]
    (OUT / "Finds.java").write_text("\n".join(lines), encoding="utf-8", newline="\n")
    return len(seen)


def write_runtime_element():
    """The members of the metaclass Element, written into the runtime Element interface between
    its marker lines: every element has them, whatever its class."""
    path = JAVA_SRC / "Element.java"
    text = path.read_text(encoding="utf-8")
    begin, end = "    // BEGIN GENERATED\n", "    // END GENERATED\n"
    head, rest = text.split(begin)
    _, tail = rest.split(end)
    qualifier = f"{JAVA_PACKAGE}.classes."
    props, ops = member_lines("Element", qualifier)
    setters = setter_lines("Element", qualifier)
    body = "".join(line + "\n" for line in props + ops + find_lines("Element", qualifier) + setters)
    path.write_text(head + begin + body + end + tail, encoding="utf-8", newline="\n")
    return len(props), len(ops), sum(1 for line in setters if line.startswith("    default "))


def main():
    check_collisions()
    OUT.mkdir(parents=True, exist_ok=True)
    for old in OUT.glob("*.java"):
        old.unlink()

    n_props, n_ops, n_setters = write_runtime_element()
    n_finds = write_finds()
    n_lists = write_lists()
    write_edit_table()
    for name in sorted(MM):
        if name == "Element":
            continue  # the spec root merges into the runtime Element interface
        info = MM[name]
        bases = info["bases"] or ["Element"]
        base_list = ", ".join([f"{JAVA_PACKAGE}.Element" if b == "Element" else b for b in bases]
                              + ([EDIT_MIXINS[name]] if name in EDIT_MIXINS else []))
        kind = "abstract" if info["abstract"] else "concrete"
        layer = {"kerml": "KerML", "sysml": "SysML"}[info["language"]]
        lines = [
            HEADER,
            f"package {JAVA_PACKAGE}.classes;",
            "",
        ]
        lines.append(f"/** {kind} — {layer} 20250201. */")
        lines.append(f"public interface {name} extends {base_list} {{")
        props, ops = member_lines(name)
        setters = setter_lines(name)
        lines += props + ops + find_lines(name) + setters
        n_props += len(props)
        n_ops += len(ops)
        n_setters += sum(1 for line in setters if line.startswith("    default "))
        lines.append("}")
        lines.append("")
        (OUT / f"{name}.java").write_text("\n".join(lines), encoding="utf-8",
                                          newline="\n")

    concrete = sorted(n for n in MM if not MM[n]["abstract"])
    impls = [
        HEADER,
        "// One file may hold many non-public top-level classes; every impl",
        "// is an empty shell — behavior lives on the interfaces.",
        f"package {JAVA_PACKAGE}.classes;",
        "",
        f"import {JAVA_PACKAGE}.El;",
        f"import {JAVA_PACKAGE}.Model;",
        "",
    ]
    for name in concrete:
        impls.append(f"final class {name}El extends El implements {name} {{")
        impls.append(f"    {name}El(Model model, String handle) {{ super(model, handle); }}")
        impls.append("}")
        impls.append("")
    (OUT / "Impls.java").write_text("\n".join(impls), encoding="utf-8", newline="\n")

    cm = [
        HEADER,
        f"package {JAVA_PACKAGE}.classes;",
        "",
        "import java.util.Collections;",
        "import java.util.LinkedHashMap;",
        "import java.util.Map;",
        "import java.util.function.BiFunction;",
        "",
        f"import {JAVA_PACKAGE}.Element;",
        f"import {JAVA_PACKAGE}.Model;",
        "",
        "/** Generated maps: metaclass name to interface (all classes) and to",
        " * element factory (concrete only). java.lang.Class is qualified",
        " * throughout — bare Class here is the KerML metaclass interface. */",
        "public final class ClassMap {",
        "    private ClassMap() { }",
        "",
        "    public static final Map<String, java.lang.Class<?>> TYPE_MAP = typeMap();",
        "",
        "    public static final Map<String, BiFunction<Model, String, Element>>",
        "        FACTORIES = factories();",
        "",
        "    private static Map<String, java.lang.Class<?>> typeMap() {",
        "        Map<String, java.lang.Class<?>> m = new LinkedHashMap<>();",
        '        m.put("Element", Element.class);',
    ]
    for name in sorted(n for n in MM if n != "Element"):
        cm.append(f'        m.put("{name}", {name}.class);')
    cm += [
        "        return Collections.unmodifiableMap(m);",
        "    }",
        "",
        "    private static Map<String, BiFunction<Model, String, Element>> factories() {",
        "        Map<String, BiFunction<Model, String, Element>> m = new LinkedHashMap<>();",
    ]
    for name in concrete:
        cm.append(f'        m.put("{name}", {name}El::new);')
    cm += [
        "        return Collections.unmodifiableMap(m);",
        "    }",
        "}",
        "",
    ]
    (OUT / "ClassMap.java").write_text("\n".join(cm), encoding="utf-8", newline="\n")

    print(
        f"java backend: {len(MM) - 1} interfaces, {n_props} property members, "
        f"{n_ops} operation members, {n_finds} convenience members, {n_setters} setters, "
        f"{len(concrete)} element classes, {n_lists} typed lists"
    )


if __name__ == "__main__":
    main()
