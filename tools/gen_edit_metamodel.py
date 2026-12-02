"""Generate the metamodel layer of the edit contract from metamodel.json: edit-metamodel.json (the table the
contract's generic changes refer to) and python/sysml/edit_table.py (the same, for the Python runtime).

The metamodel layer sets and creates what the specification stores:
- settable properties: the stored (non-derived) properties of a primitive or enumeration type, except those the
  backend manages (an element's id, whether a relationship is implied, whether an export includes implied
  relationships);
- settable ends: the stored, single-valued, element-valued properties of a relationship that are, by
  redefinition, its target (`FeatureTyping::type`, `Subsetting::subsettedFeature`, `Membership::memberElement`,
  ...). A relationship's source end and the containment properties are not set: what an element owns, and
  what owns it, change by creating, moving or removing. Nor is a stored property in a class where a derived
  property redefines it (an owning membership's memberElement is its derived ownedMemberElement);
- factories: every concrete metaclass can be created as an owned related element of a relationship (the member
  of a membership, the value of a feature value, ...); the concrete relationships can also be created as owned
  relationships of an element. Not a ConjugatedPortDefinition or a PortConjugation: a port definition's conjugate
  is implied and comes with it.

Per metaclass the table also gives each settable property's and end's type (`types`: a property's type
can differ between metaclasses, as a literal's `value`), and the ends another end of the metaclass redefines
(`endAliases`: on a FeatureTyping, `general` is its `type`), and a relationship's stored source end (`sourceEnd`:
its property and type in the metaclass, and the type at which an owner becomes it: a subclassification's
subclassifier is a Classifier, and a Type that owns one is its specific). The enumerations' literals come from the
specification's XMI, as for the convenience contract.

Usage: python tools/gen_edit_metamodel.py
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BACKEND_MANAGED = ("elementId", "isImplied", "isImpliedIncluded")
CONTAINMENT = ("ownedRelationship", "owningRelationship", "ownedRelatedElement", "owningRelatedElement")


def ancestors(classes: dict, c: str) -> list[str]:
    out, todo = [], [c]
    while todo:
        x = todo.pop()
        for b in classes[x]["bases"]:
            if b not in out:
                out.append(b)
                todo.append(b)
    return out


def chain(classes: dict, cls: str, prop: str, seen=None) -> set[str]:
    """Every `Class::prop` the property redefines, directly or indirectly, the property itself included."""
    seen = seen if seen is not None else set()
    key = f"{cls}::{prop}"
    if key in seen:
        return seen
    seen.add(key)
    for r in classes[cls]["props"][prop]["redefines"]:
        rc, rp = r.split("::")
        if rc in classes and rp in classes[rc]["props"]:
            chain(classes, rc, rp, seen)
        else:
            seen.add(r)
    return seen


def source_end(classes: dict, cls: str) -> dict | None:
    """A relationship's stored source end, as this metaclass types it, and the type at which an owner becomes it:
    {property, type, ownerType}. The end is the most specific stored property that redefines Relationship::source
    (a subclassification's subclassifier : Classifier); ownerType is the type of the least specific one (a
    specialization's specific : Type), the type of the owning end that subsets it (owningType : Type {subsets
    specific}): an owner of that type is the source end. None where no stored property redefines source."""
    props = classes[cls]["props"]
    found = []
    for name, d in props.items():
        if name == "source" or d["derived"] or d["kind"] != "element":
            continue
        c = chain(classes, cls, name)
        if "Relationship::source" in c:
            found.append((len(c), name, d["type"]))
    if not found:
        return None
    found.sort()
    return {"property": found[-1][1], "type": found[-1][2], "ownerType": found[0][2]}


# Metaclasses the metamodel layer does not create: a port definition's conjugate is implied, one per port definition
# (SysML validatePortDefinitionConjugatedPortDefinition), and comes with it, with its PortConjugation.
NOT_CREATED = ("ConjugatedPortDefinition", "PortConjugation")


def main() -> None:
    meta = json.loads((ROOT / "metamodel.json").read_text(encoding="utf-8"))
    classes = meta["classes"]
    settable: dict[tuple[str, str], dict] = {}
    ends: dict[str, dict] = {}
    by_class: dict[str, dict] = {}
    for cls in sorted(classes):
        props = classes[cls]["props"]
        own_settable, own_ends, types = [], [], {}
        # A stored property that a derived property of this class redefines is determined there (an owning
        # membership's memberElement is its ownedMemberElement, fixed by ownership): not set in this class.
        fixed = {r.split("::")[1] for p, d in props.items() if d["derived"] for r in chain(classes, cls, p) if "::" in r}
        for name in sorted(props):
            d = props[name]
            if d["derived"] or name in BACKEND_MANAGED or name in CONTAINMENT or name in fixed:
                continue
            if d["kind"] in ("primitive", "enum"):
                own_settable.append(name)
                types[name] = d["type"]
                entry = settable.setdefault((name, d["type"]), {"property": name, "kind": d["kind"], "type": d["type"],
                                                                 "shape": d["shape"], "on": [], "redefines": []})
                for r in d["redefines"]:
                    if r not in entry["redefines"]:
                        entry["redefines"].append(r)
            elif d["kind"] == "element" and d["shape"] in ("R", "N") and "Relationship::target" in chain(classes, cls, name):
                own_ends.append(name)
                types[name] = d["type"]
                entry = ends.setdefault(name, {"property": name, "type": d["type"], "shape": d["shape"], "on": [],
                                               "redefines": []})
                for r in d["redefines"]:
                    if r not in entry["redefines"]:
                        entry["redefines"].append(r)
        # An end another end of the class redefines is that end: on a FeatureTyping, `general` is `type`.
        aliases = {}
        for e in own_ends:
            redefined = {r.split("::")[1] for r in chain(classes, cls, e) if "::" in r} - {e}
            for n in own_ends:
                if n in redefined and len(chain(classes, cls, e)) > len(chain(classes, cls, aliases.get(n, n))):
                    aliases[n] = e
        by_class[cls] = {"settable": own_settable, "ends": own_ends, "types": types, "endAliases": aliases}
        source = source_end(classes, cls)
        if source:
            by_class[cls]["sourceEnd"] = source
    # Where each property is declared: the classes that have it (with that type) and whose bases do not.
    def has(c: str, key: str, name: str, ty: str | None) -> bool:
        return name in by_class[c][key] and (ty is None or by_class[c]["types"][name] == ty)
    for (name, ty), entry in settable.items():
        entry["on"] = sorted(c for c in classes if has(c, "settable", name, ty)
                             and not any(has(b, "settable", name, ty) for b in classes[c]["bases"]))
    for name, entry in ends.items():
        entry["on"] = sorted(c for c in classes if has(c, "ends", name, None)
                             and not any(has(b, "ends", name, None) for b in classes[c]["bases"]))
    concrete = sorted(c for c, v in classes.items() if not v.get("abstract") and c not in NOT_CREATED)
    relationships = sorted(c for c in concrete if "Relationship" in ancestors(classes, c) or c == "Relationship")
    # The calls take these too, and the contract refuses them (a backend answers Refused: not created here).
    not_created = {"ownedRelatedElement": sorted(NOT_CREATED),
                   "ownedRelationship": sorted(c for c in NOT_CREATED if "Relationship" in ancestors(classes, c))}
    sys.path.insert(0, str(ROOT / "tools"))
    from extract_convenience import spec_enums
    enum_types = sorted({e["type"] for e in settable.values() if e["kind"] == "enum"})
    literals = spec_enums()
    out = {
        "tableFormat": "2",
        "metamodelTable": meta["meta"]["table"],
        "specRefs": meta["meta"]["specRefs"],
        "backendManaged": list(BACKEND_MANAGED),
        "settable": [settable[k] for k in sorted(settable)],
        "ends": [ends[k] for k in sorted(ends)],
        "enums": {t: literals[t] for t in enum_types},
        "factories": {"ownedRelatedElement": concrete, "ownedRelationship": relationships},
        "notCreated": not_created,
        "classes": by_class,
    }
    (ROOT / "edit-metamodel.json").write_bytes((json.dumps(out, indent=1) + "\n").encode("utf-8"))
    py = ROOT / "python" / "sysml" / "edit_table.py"
    lines = [
        '"""Generated by tools/gen_edit_metamodel.py from metamodel.json - do not edit. The metamodel layer of the',
        'edit contract: per metaclass, the properties it can set and the relationship ends it can retarget; the',
        'metaclasses each containment property can create; the type of each property, the ends another end',
        'redefines, and the literals of the enumerations."""',
        "",
        "SETTABLE = {",
    ]
    for cls in sorted(by_class):
        lines.append(f"    {cls!r}: frozenset({by_class[cls]['settable']!r}),")
    lines += ["}", "", "ENDS = {"]
    for cls in sorted(by_class):
        if by_class[cls]["ends"]:
            lines.append(f"    {cls!r}: frozenset({by_class[cls]['ends']!r}),")
    lines += ["}", "", "TYPES = {"]
    for cls in sorted(by_class):
        if by_class[cls]["types"]:
            lines.append(f"    {cls!r}: {by_class[cls]['types']!r},")
    lines += ["}", "", "END_ALIASES = {"]
    for cls in sorted(by_class):
        if by_class[cls]["endAliases"]:
            lines.append(f"    {cls!r}: {by_class[cls]['endAliases']!r},")
    lines += ["}", "", f"ENUMS = {out['enums']!r}"]
    lines += ["", "# The metaclasses each call takes: those it creates, and those the contract refuses to (notCreated).",
              f"NEW_OWNED_RELATED_ELEMENT = frozenset({sorted(concrete + not_created['ownedRelatedElement'])!r})",
              f"NEW_OWNED_RELATIONSHIP = frozenset({sorted(relationships + not_created['ownedRelationship'])!r})", ""]
    py.write_bytes("\n".join(lines).encode("utf-8"))
    print(f"edit-metamodel.json: {len(settable)} settable properties, {len(ends)} settable ends, "
          f"{len(concrete)} creatable metaclasses ({len(relationships)} relationships)")


if __name__ == "__main__":
    sys.exit(main())
