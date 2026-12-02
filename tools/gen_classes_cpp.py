"""C++ backend of the SDK generator.

Hierarchy strategy: every metaclass is a struct that *virtually*
inherits its bases with the runtime Element as the single virtual root;
structs carry methods only, never data, so any element object is
{core, handle} regardless of static type and as<T>() re-views the same
state after a table check (no C++ RTTI).

Operations are answered by the model's backend (Element::call_): the
SysML Toolkit answers the ones it can and refuses the others; a payload
refuses them all.

Member naming (tools/naming.py): every property is read through a getter,
`get` + the specification name (`getQualifiedName()`); operations keep their
specification names. Every struct declares its whole catalogue, operations
included, so name lookup never reaches two virtual bases.

Collision rule (C++): runtime members are multi-word snake_case; spec
names are lowerCamelCase without underscores, and so are the getters.
C++ keywords among operation names would get a trailing underscore; the
guard hard-codes the allowed rename set (empty since properties became
getters: `operator` is a property, read as `getOperator()`) so any new
collision fails generation. Single-word runtime members that carry no
underscore (`as`) are reserved outright.

Edits (edit-metamodel.json, the edit contract's metamodel layer): every
property a metaclass sets through an edit (its settable properties, its
relationship ends, and the names of the ends those redefine) gets a setter,
`set` + the specification name (`setDeclaredName(...)`), declared on every
struct that has it, like the getters. The factories of the containment
properties keep the specification's names: `newOwnedRelationship` is a
runtime member of Element, `newOwnedRelatedElement` is declared on
Relationship, `create_member` (the SDK's own) on Namespace. Setters and
factories pass the same collision guard.

Emits cpp/include/sysml/classes.g.hpp: 174 structs, the spec
hierarchy table, the edit table, and the out-of-line Element::is_kind definition.
"""

import json
import sys

from naming import (MM, ROOT, as_meta, convenience_doc, convenience_runtime, flat_ops, getter, op_member, spelling,
                    unlimited_result, wrap)

CONVENIENCE = json.loads((ROOT / "convenience.json").read_text(encoding="utf-8"))["members"]
EDIT = json.loads((ROOT / "edit-metamodel.json").read_text(encoding="utf-8"))
# The shape of a settable property by (name, type): "A" for a list (aliasIds), else a single value.
EDIT_SHAPES = {(e["property"], e["type"]): e["shape"] for e in EDIT["settable"]}
# The factories' names (the specification's containment properties) and the SDK's own member.
FACTORIES = {"newOwnedRelationship", "newOwnedRelatedElement", "create_member"}

OUT = ROOT / "cpp" / "include" / "sysml"

CPP_KEYWORDS = set(
    "alignas alignof and and_eq asm auto bitand bitor bool break case catch "
    "char char8_t char16_t char32_t class compl concept const consteval "
    "constexpr constinit const_cast continue co_await co_return co_yield "
    "decltype default delete do double dynamic_cast else enum explicit export "
    "extern false float for friend goto if inline int long mutable namespace "
    "new noexcept not not_eq nullptr operator or or_eq private protected "
    "public register reinterpret_cast requires return short signed sizeof "
    "static static_assert static_cast struct switch template this thread_local "
    "throw true try typedef typeid typename union unsigned using virtual void "
    "volatile wchar_t while xor xor_eq".split()
)
ALLOWED_RENAMES: set[str] = set()  # operation names emitted with a trailing underscore
RESERVED_SINGLE = {"as"}  # runtime members without an underscore


def esc(name: str) -> str:
    return f"{name}_" if name in CPP_KEYWORDS else name


def cpp_sig(cls, prop, meta):
    """Table row -> (return type, converter call) for typed getters
    (0.5.0). Enum values are lowercase spec strings, typed string."""
    k, t = meta["kind"], meta["type"]
    if meta["shape"] == "A":
        if k == "element":
            return f"std::vector<{t}>", f"read_list_<{t}>"
        if t != "String":
            sys.exit(f"{cls}.{prop}: unexpected primitive array of {t} — "
                     f"add a converter before generating")
        return "std::vector<std::string>", "read_string_list_"
    if k == "element":
        return f"std::optional<{t}>", f"read_ref_<{t}>"
    if t == "Boolean":
        return "std::optional<bool>", "read_bool_"
    if t == "Integer":
        return "std::optional<std::int64_t>", "read_int_"
    if t == "Real":
        return "std::optional<double>", "read_real_"
    return "std::optional<std::string>", "read_string_"


def ancestors(name, acc):
    for b in MM[name]["bases"]:
        if b not in acc:
            acc.add(b)
            ancestors(b, acc)
    return acc


def pruned_bases(name):
    bases = MM[name]["bases"]
    keep = []
    for b in bases:
        others = set()
        for o in bases:
            if o != b:
                ancestors(o, others)
        if b not in others:
            keep.append(b)
    return keep


def topo_order():
    seen, order = set(), []

    def visit(n):
        if n in seen:
            return
        seen.add(n)
        for b in MM[n]["bases"]:
            visit(b)
        order.append(n)

    for n in sorted(MM):
        visit(n)
    return order


def setter(prop: str) -> str:
    """A property's setter: `set` + the specification name, first letter capitalized (as `getter`)."""
    return "set" + prop[0].upper() + prop[1:]


def edit_names(name: str) -> list[str]:
    """What a metaclass sets through an edit (edit-metamodel.json): its settable properties, its
    relationship ends, and the names of the ends those redefine, sorted."""
    c = EDIT["classes"][name]
    return sorted(set(c["settable"]) | set(c["ends"]) | set(c["endAliases"]))


def check_collisions():
    bad = []
    if set(EDIT["classes"]) != set(MM):
        bad.append("edit-metamodel.json and metamodel.json list different metaclasses; regenerate the edit table")
    for cls, info in MM.items():
        for nm in list(info["props"]) + [o["name"] for o in info["ops"] if o["name"]]:
            if "_" in nm:
                bad.append(f"spec name {cls}.{nm} contains an underscore")
        ops = {op_member(op["name"], "cpp") for _, op in flat_ops(cls)}
        getters = {getter(p) for p in info["props"]}
        setters = {setter(p) for p in edit_names(cls)} if cls in EDIT["classes"] else set()
        for nm in ops:
            if nm in CPP_KEYWORDS and nm not in ALLOWED_RENAMES:
                bad.append(
                    f"operation {cls}.{nm} is a C++ keyword outside the allowed "
                    f"rename set — decide its rename consciously"
                )
        for nm in ops | getters | setters:
            if nm in RESERVED_SINGLE:
                bad.append(f"member {cls}.{nm} collides with runtime member")
            if nm in FACTORIES:
                bad.append(f"member {cls}.{nm} collides with an edit factory")
        for nm in ops & getters:
            bad.append(f"operation {cls}.{nm} collides with a property getter")
        for nm in (ops | getters) & setters:
            bad.append(f"member {cls}.{nm} collides with a property setter")
        for p in edit_names(cls) if cls in EDIT["classes"] else []:
            if p not in info["props"]:
                bad.append(f"{cls}.{p} is set through an edit but is not a property of {cls}")
    if bad:
        sys.exit("collision rule violated:\n  " + "\n  ".join(bad))


def members(name):
    """A metaclass's getters and operations: (declarations for its struct body, inline
    definitions to follow once every struct is complete). Typed getters reference later-defined
    structs, so a struct only declares them (std::optional/vector member instantiation needs the
    complete type)."""
    decls, defs = [], []
    for p, meta in sorted(MM[name]["props"].items()):
        rtype, conv = cpp_sig(name, p, meta)
        decls.append(f"    {rtype} {getter(p)}() const;")
        defs.append(f'inline {rtype} {name}::{getter(p)}() const {{ return {conv}("{p}"); }}')
    for decl, op in flat_ops(name):
        oname = op["name"]
        member = esc(op_member(oname, "cpp"))
        params = ", ".join(
            f"const {cpp_sig(name, oname, as_meta(tr))[0]}& {esc(a)}"
            for a, tr in zip(op["params"], op["paramTypes"])
        )
        call = (f'call_("{oname}", {{{", ".join(f"detail::arg({esc(a)})" for a in op["params"])}}})'
                if op["params"] else f'call_("{oname}", {{}})')
        if unlimited_result(op):
            # an UnlimitedNatural, as the convenience members' bounds: a Literal, `*` unbounded
            rtype, body = "std::optional<Literal>", f"return as_unlimited_({call});"
        elif op["returns"]:
            rtype, conv = cpp_sig(name, oname, as_meta(op["returns"]))
            body = f"return {conv.replace('read_', 'as_', 1)}({call});"
        else:
            rtype, body = "Value", f"return {call};"
        decls.append(f"    {rtype} {member}({params}) const;")
        defs.append(f"inline {rtype} {name}::{member}({params}) const {{ {body} }}")
    for p in edit_names(name):
        ptype = setter_param(name, p)
        decls += wrap(setter_doc(name, p), 100, "    /// ", "    /// ")
        decls.append(f"    void {setter(p)}({ptype} value) const;")
        defs.append(f'inline void {name}::{setter(p)}({ptype} value) const {{ set_("{p}", value); }}')
    return decls, defs


def setter_param(cls: str, prop: str) -> str:
    """The value type of a setter: the property's type in the edit table (an end takes an element of
    its metaclass; an enumeration, a literal's name; aliasIds, a list of strings)."""
    t = EDIT["classes"][cls]["types"][prop]
    if t == "String":
        return "const std::vector<std::string>&" if EDIT_SHAPES.get((prop, t)) == "A" else "const std::string&"
    if t in ("Boolean", "Integer", "Real"):
        return {"Boolean": "bool", "Integer": "std::int64_t", "Real": "double"}[t]
    if t in EDIT["enums"]:
        return "const std::string&"
    if t in MM:
        return f"const {t}&"
    sys.exit(f"{cls}.{prop}: a setter for a value of type {t} — add its C++ type before generating")


def setter_doc(cls: str, prop: str) -> str:
    """A setter's doc comment: what it sets, into which edit."""
    c = EDIT["classes"][cls]
    t = c["types"][prop]
    if prop in c["endAliases"]:
        what = f"the end {c['endAliases'][prop]}, which redefines {prop}: the relationship relates the element given"
    elif prop in c["ends"]:
        what = f"the end {prop}: the relationship relates the element given"
    elif t in EDIT["enums"]:
        what = f"{prop}, by its literal's name ({', '.join(EDIT['enums'][t])})"
    else:
        what = prop
    return f"Sets {what}, within the model's open edit (Edit::set); no_open_edit when none is open."


def edit_factories(name):
    """The edit factories a struct declares: create_member on Namespace, newOwnedRelatedElement on
    Relationship (Element's newOwnedRelationship is the runtime's). (Declarations with their doc
    comments and the template forms, inline definitions.)"""
    opt = "const std::optional<std::string>&"
    if name == "Namespace":
        params = f"{opt} membership = {{}}, {opt} visibility = {{}}, const Properties& properties = {{}}"
        decls = [
            "    /// Create a member of this namespace, with these properties: a membership this namespace owns and",
            "    /// the member in it (newOwnedRelationship, then newOwnedRelatedElement), into the model's open edit",
            "    /// (Edit::create_member). The member is pending until the edit commits: changes may name it, reads",
            "    /// throw pending.",
            "    /// @param metaclass The member's concrete metaclass, by name (\"PartDefinition\").",
            "    /// @param membership The membership's concrete metaclass; omitted, the one the textual notation",
            "    ///     gives: a FeatureMembership for a feature in a type, else an OwningMembership.",
            "    /// @param visibility The membership's visibility (\"private\", \"protected\", \"public\"); omitted, the",
            "    ///     notation's default.",
            "    /// @param properties The member's settable properties and ends, as Edit::set takes them.",
            "    /// @return The member.",
            "    /// @throws no_open_edit When the model has no edit open (read_only on a backend that does not edit).",
            f"    Element create_member(const std::string& metaclass, {params}) const;",
            "    /// The same, into `edit`.",
            f"    Element create_member(Edit& edit, const std::string& metaclass, {params}) const;",
            "    /// The same, the member's metaclass given as T (create_member<PartDefinition>()); returns it as a T.",
            "    template <class T>",
            f"    T create_member({params}) const {{",
            "        return create_member(std::string(T::kind_name), membership, visibility, properties).template as<T>();",
            "    }",
            "    /// The same, into `edit`, the member's metaclass given as T.",
            "    template <class T>",
            f"    T create_member(Edit& edit, {params}) const {{",
            "        return create_member(edit, std::string(T::kind_name), membership, visibility, properties).template as<T>();",
            "    }",
        ]
        dparams = f"{opt} membership, {opt} visibility, const Properties& properties"
        defs = [
            f"inline Element Namespace::create_member(const std::string& metaclass, {dparams}) const {{\n"
            f'    return edit_(nullptr, "create_member").create_member(*this, metaclass, membership, visibility, properties);\n}}',
            f"inline Element Namespace::create_member(Edit& edit, const std::string& metaclass, {dparams}) const {{\n"
            f'    return edit_(&edit, "create_member").create_member(*this, metaclass, membership, visibility, properties);\n}}',
        ]
        return decls, defs
    if name == "Relationship":
        decls = [
            "    /// Create an element this relationship owns (its new last ownedRelatedElement), with these",
            "    /// properties: the member of a membership, the value of a feature value. Into the model's open edit",
            "    /// (Edit::newOwnedRelatedElement). The element is pending until the edit commits.",
            "    /// @param metaclass A concrete metaclass, by name (\"LiteralInteger\").",
            "    /// @param properties The new element's settable properties and ends, as Edit::set takes them.",
            "    /// @return The new element.",
            "    /// @throws no_open_edit When the model has no edit open (read_only on a backend that does not edit).",
            "    Element newOwnedRelatedElement(const std::string& metaclass, const Properties& properties = {}) const;",
            "    /// The same, into `edit`.",
            "    Element newOwnedRelatedElement(Edit& edit, const std::string& metaclass, const Properties& properties = {}) const;",
            "    /// The same, the metaclass given as T (newOwnedRelatedElement<LiteralInteger>()); returns it as a T.",
            "    template <class T>",
            "    T newOwnedRelatedElement(const Properties& properties = {}) const {",
            "        return newOwnedRelatedElement(std::string(T::kind_name), properties).template as<T>();",
            "    }",
            "    /// The same, into `edit`, the metaclass given as T.",
            "    template <class T>",
            "    T newOwnedRelatedElement(Edit& edit, const Properties& properties = {}) const {",
            "        return newOwnedRelatedElement(edit, std::string(T::kind_name), properties).template as<T>();",
            "    }",
        ]
        defs = [
            "inline Element Relationship::newOwnedRelatedElement(const std::string& metaclass, const Properties& properties) const {\n"
            '    return edit_(nullptr, "newOwnedRelatedElement").newOwnedRelatedElement(*this, metaclass, properties);\n}',
            "inline Element Relationship::newOwnedRelatedElement(Edit& edit, const std::string& metaclass, const Properties& properties) const {\n"
            '    return edit_(&edit, "newOwnedRelatedElement").newOwnedRelatedElement(*this, metaclass, properties);\n}',
        ]
        return decls, defs
    return [], []


def doxygen(m: dict, over_list: bool = False) -> list[str]:
    """A convenience member's doc comment (tools/naming.py, convenience_doc) as Doxygen."""
    d = convenience_doc(m, "cpp", over_list)
    out = wrap(d["summary"], 100, "    /// ", "    /// ")
    tags = [f"@param {n} {t}" for n, t in d["params"]] + [f"@return {d['returns']}"]
    tags += [f"@throws {e} {t}" for e, t in d["throws"]]
    for t in tags:
        out += wrap(t, 100, "    /// ", "    ///     ")
    return out


def finds(name):
    """The convenience members declared on a metaclass: (declarations with default arguments and their
    doc comments, inline definitions)."""
    decls, defs = [], []
    for m in CONVENIENCE:
        if m["on"] != name:
            continue

        def ptype(t):
            if t["kind"] == "element":
                return f"const {'Element' if t['type'] == 'Element' else t['type']}&"
            if t["kind"] == "enum":
                return t["type"]
            return {"Boolean": "bool", "String": "const std::string&"}[t["type"]]

        def default(p):
            d = p["default"]
            if d is None:
                return ""
            if p["type"]["kind"] == "enum":
                return f" = {p['type']['type']}::{d[0].upper() + d[1:]}"
            return " = true" if d is True else " = false"

        params, result = convenience_runtime(m)
        r = m["returns"]
        if result == "map":
            rtype, conv = f"NameMap<{r['type']}>", f"as_map_<{r['type']}>"
        elif result == "quantity":
            rtype, conv = "Quantity", "as_quantity_"
        elif r["kind"] == "element":
            base = "Element" if r["type"] == "Element" else r["type"]
            rtype, conv = (f"ElementList<{base}>", f"as_list_<{base}>") if r["many"] else (f"std::optional<{base}>", f"as_ref_<{base}>")
        else:
            rtype, conv = {"bool": ("bool", "as_bool_"), "int": ("std::optional<Literal>", "as_bound_"),
                           "unlimited": ("std::optional<Literal>", "as_bound_"), "real": ("std::optional<double>", "as_real_"),
                           "strings": ("std::vector<std::string>", "as_string_list_"), "literal": ("Literal", "as_literal_"),
                           "enum": ("std::string", "as_enum_")}[result]
        member = spelling(m["name"], "cpp")
        decl_params = ", ".join(f"{ptype(p['type'])} {p['name']}{default(p)}" for p in m["params"])
        def_params = ", ".join(f"{ptype(p['type'])} {p['name']}" for p in m["params"])
        pnames = ", ".join(json.dumps(p[0]) for p in params)
        kinds = ", ".join(json.dumps(p[1]) for p in params)
        args = ", ".join(f"detail::arg({p['name']})" for p in m["params"])
        descriptor = (f'static const Find f{{"{m["name"]}", "{spelling(m["name"], "python")}", {{{pnames}}}, '
                      f'{{{kinds}}}, "{result}"}};')
        if result == "literal":
            body = f"return as_literal_(find_raw_(f, {{{args}}}));"
        elif result == "quantity":
            body = f"return as_quantity_(find_raw_(f, {{{args}}}));"
        elif result in ("int", "unlimited"):
            body = f"return as_bound_(find_raw_(f, {{{args}}}), {'true' if result == 'unlimited' else 'false'});"
        elif result == "bool":
            body = f"return as_bool_(find_(f, {{{args}}})).value_or(false);"
        else:
            body = f"return {conv}(find_(f, {{{args}}}));"
        decls += doxygen(m)
        decls.append(f"    {rtype} {member}({decl_params}) const;")
        defs.append(f"inline {rtype} {name}::{member}({def_params}) const {{\n    {descriptor}\n    {body}\n}}")
    return decls, defs


def element_list() -> list[str]:
    """The ElementList template: every member a list carries (element and string results) as a member
    template enabled when the elements' class derives from the member's context, so it can be called only
    on a list of a conforming type; a member with several contexts is a template per context."""
    out = [
        "/// A list of elements carrying the convenience members of its elements: `xs.find_ports()` is the",
        "/// elements' `find_ports()` in list order, list results concatenated (duplicates kept), absent single",
        "/// results dropped; if the member refuses for one element, the call refuses. Members that answer a",
        "/// Boolean, a number or a literal stay on the elements. A std::vector: any vector of elements",
        "/// converts to one.",
        "template <class T>",
        "class ElementList : public std::vector<T> {",
        "public:",
        "    ElementList() = default;",
        "    ElementList(std::vector<T> elements) : std::vector<T>(std::move(elements)) {}",
        "",
    ]
    for m in CONVENIENCE:
        params, result = convenience_runtime(m)
        if result not in ("elements", "element", "strings"):
            continue

        def ptype(t):
            if t["kind"] == "element":
                return f"const {'Element' if t['type'] == 'Element' else t['type']}&"
            if t["kind"] == "enum":
                return t["type"]
            return {"Boolean": "bool", "String": "const std::string&"}[t["type"]]

        def default(p):
            d = p["default"]
            if d is None:
                return ""
            if p["type"]["kind"] == "enum":
                return f" = {p['type']['type']}::{d[0].upper() + d[1:]}"
            return " = true" if d is True else " = false"

        r = m["returns"]
        member = spelling(m["name"], "cpp")
        decl_params = ", ".join(f"{ptype(p['type'])} {p['name']}{default(p)}" for p in m["params"])
        pnames = ", ".join(json.dumps(p[0]) for p in params)
        kinds = ", ".join(json.dumps(p[1]) for p in params)
        args = ", ".join(f"detail::arg({p['name']})" for p in m["params"])
        descriptor = (f'static const Find f{{"{m["name"]}", "{spelling(m["name"], "python")}", {{{pnames}}}, '
                      f'{{{kinds}}}, "{result}"}};')
        if result == "strings":
            rtype, body = "std::vector<std::string>", f"return Element::find_all_strings_(*this, f, {{{args}}});"
        else:
            item = "Element" if r["type"] == "Element" else r["type"]
            rtype, body = f"ElementList<{item}>", f"return Element::find_all_<{item}>(*this, f, {{{args}}});"
        ctx = m["on"]
        out += doxygen(m, over_list=True)
        out.append(f"    template <class U = T, std::enable_if_t<std::is_base_of_v<{ctx}, U>, int> = 0>")
        out.append(f"    {rtype} {member}({decl_params}) const {{")
        out.append(f"        {descriptor}")
        out.append(f"        {body}")
        out.append("    }")
    out += ["};", ""]
    return out


def write_fragment(name, comment, body, sources="metamodel.json"):
    header = [f"// Generated — do not edit. Source: {sources} via tools/gen_classes_cpp.py."]
    header += [f"// {line}" for line in comment]
    (OUT / name).write_text("\n".join(header + body) + "\n", encoding="utf-8", newline="\n")


def main():
    check_collisions()
    OUT.mkdir(parents=True, exist_ok=True)
    order = [n for n in topo_order() if n != "Element"]
    write_fragment("forward.g.hpp", [
        "Included by sdk.hpp inside namespace sysml, ahead of Element: the metaclass structs,",
        "declared, as Element's own members and the structs' getters name one another.",
    ], [f"struct {name};" for name in sorted(order)])
    # The spec root merges into the runtime Element: its members are declared inside that class
    # by a fragment, and defined below with everything else.
    element_decls, defs = members("Element")
    element_finds, element_find_defs = finds("Element")
    element_decls += element_finds
    defs += element_find_defs
    write_fragment("element_members.g.hpp", [
        "Included by sdk.hpp inside class Element: the members of the metaclass Element, which",
        "every element has. Defined in classes.g.hpp.",
    ], [line.strip() for line in element_decls], "metamodel.json and edit-metamodel.json")
    n_props, n_ops = len(MM["Element"]["props"]), len(flat_ops("Element"))
    n_setters = len(edit_names("Element"))

    lines = [
        "// Generated — do not edit. Source: metamodel.json and edit-metamodel.json via",
        "// tools/gen_classes_cpp.py. Virtual-inheritance metaclass hierarchy over the SDK",
        "// runtime (sdk.hpp): every struct is a view of the same element.",
        "#pragma once",
        "",
        '#include "sdk.hpp"',
        "",
        "namespace sysml {",
        "",
    ]
    for name in order:
        info = MM[name]
        bases = pruned_bases(name) or ["Element"]
        base_list = ", ".join(f"public virtual {b}" for b in bases)
        kind = "abstract" if info["abstract"] else "concrete"
        layer = {"kerml": "KerML", "sysml": "SysML"}[info["language"]]
        lines.append(f"/// {kind} — {layer} 20250201.")
        lines.append(f"struct {name} : {base_list} {{")
        lines.append(
            f'    static constexpr std::string_view kind_name = "{name}";'
        )
        # copy-only, like Element: a defaulted move-assign would move the
        # shared virtual base once per inheritance path (gcc
        # -Wvirtual-move-assign); copies are idempotent
        lines.append(f"    {name}() = default;")
        lines.append(f"    {name}(const {name}&) = default;")
        lines.append(f"    {name}& operator=(const {name}&) = default;")
        decls, struct_defs = members(name)
        find_decls, find_defs = finds(name)
        factory_decls, factory_defs = edit_factories(name)
        lines += decls + find_decls + factory_decls
        defs += struct_defs + find_defs + factory_defs
        n_props += len(info["props"])
        n_ops += len(flat_ops(name))
        n_setters += len(edit_names(name))
        lines.append("};")
        lines.append("")
    lines.extend(element_list())
    lines.append("// --- typed getter definitions (all structs complete) ---")
    lines.extend(defs)
    lines.append("")

    lines.append("namespace detail {")
    lines.append("")
    lines.append("/// Metaclass name -> all spec ancestors (Element included).")
    lines.append("inline const std::unordered_map<std::string_view,")
    lines.append("    std::vector<std::string_view>>& spec_hierarchy() {")
    lines.append("    static const std::unordered_map<std::string_view,")
    lines.append("        std::vector<std::string_view>> h = {")
    for name in sorted(MM):
        if name == "Element":
            continue
        anc = ", ".join(f'"{a}"' for a in sorted(ancestors(name, set())))
        lines.append(f'        {{"{name}", {{{anc}}}}},')
    lines.append("    };")
    lines.append("    return h;")
    lines.append("}")
    lines.append("")
    lines.append("inline bool conforms(std::string_view metaclass, std::string_view kind) {")
    lines.append('    if (kind == "Element" || metaclass == kind)')
    lines.append("        return true;")
    lines.append("    const auto& h = spec_hierarchy();")
    lines.append("    auto it = h.find(metaclass);")
    lines.append("    if (it == h.end())")
    lines.append("        return false;")
    lines.append("    for (std::string_view a : it->second)")
    lines.append("        if (a == kind)")
    lines.append("            return true;")
    lines.append("    return false;")
    lines.append("}")
    lines.append("")
    lines += edit_tables()
    lines.append("}  // namespace detail")
    lines.append("")
    lines.append("inline bool Element::is_kind(std::string_view kind) const {")
    lines.append("    return detail::conforms(metaclass_name(), kind);")
    lines.append("}")
    lines.append("")
    lines.append("}  // namespace sysml")
    lines.append("")

    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "classes.g.hpp").write_text("\n".join(lines), encoding="utf-8",
                                      newline="\n")
    print(
        f"cpp backend: {len(MM) - 1} structs, {n_props} property members, "
        f"{n_ops} operation members, {n_setters} setters"
    )


def edit_tables() -> list[str]:
    """The edit table (edit-metamodel.json) as the runtime reads it: what each metaclass sets through
    an edit, and the metaclasses each containment property creates."""
    lines = [
        "/// What each metaclass sets through an edit (edit-metamodel.json): its settable properties, its",
        "/// relationship ends, and the names of the ends those redefine.",
        "inline const std::unordered_map<std::string_view,",
        "    std::vector<std::string_view>>& edit_settable_table() {",
        "    static const std::unordered_map<std::string_view,",
        "        std::vector<std::string_view>> t = {",
    ]
    for name in sorted(EDIT["classes"]):
        names = ", ".join(f'"{p}"' for p in edit_names(name))
        lines.append(f'        {{"{name}", {{{names}}}}},')
    lines += [
        "    };",
        "    return t;",
        "}",
        "",
        "inline bool edit_settable(std::string_view metaclass, std::string_view property) {",
        "    const auto& t = edit_settable_table();",
        "    auto it = t.find(metaclass);",
        "    if (it == t.end())",
        "        return false;",
        "    for (std::string_view p : it->second)",
        "        if (p == property)",
        "            return true;",
        "    return false;",
        "}",
        "",
        "inline bool edit_creates(std::string_view containment, std::string_view metaclass) {",
    ]
    for containment in ("ownedRelationship", "ownedRelatedElement"):
        # what the call takes: what it creates, and what the contract refuses to create (the backend refuses it)
        names = sorted(EDIT["factories"][containment] + EDIT["notCreated"][containment])
        lines.append(f"    static const std::unordered_set<std::string_view> {containment} = {{")
        for i in range(0, len(names), 6):
            lines.append("        " + " ".join(f'"{n}",' for n in names[i:i + 6]))
        lines.append("    };")
    lines += [
        '    if (containment == "ownedRelationship")',
        "        return ownedRelationship.count(metaclass) != 0;",
        '    if (containment == "ownedRelatedElement")',
        "        return ownedRelatedElement.count(metaclass) != 0;",
        "    return false;",
        "}",
        "",
    ]
    return lines


if __name__ == "__main__":
    main()
