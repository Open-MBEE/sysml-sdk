"""Create and remove elements across the metamodel, on one backend, and sort the cases as tools/edit_sweep.py does:
applied (what the change makes true reads back), refused by the contract (Refused), not answered by the backend
(NotAnswered, with its reason), wrong (a read disagrees), failed (any other exception).

Usage: python tools/edit_sweep_structure.py --backend toolkit|pilot --out structure.json [--part creation,removal]
                                            [--library DIR] [--only REGEX] [--limit N] [--list] [--hours H] [--fresh]

A run can stop and go on, as tools/edit_sweep.py's: the same command goes on where a stopped run left off.

Creation, two parts:
- general: every rule of the ownership typing at its most general concrete metaclasses. For each concrete
  relationship metaclass, the owners the typing allows (the concrete metaclasses that satisfy the types its
  required owner-side properties give, and have no concrete ancestor that does) and, for a relationship that must
  own an element, the members it allows (the same, for its required owned-side properties). From the
  specification's XMI: the properties that redefine or subset Relationship::owningRelatedElement or
  ownedRelatedElement, through any chain; a property with lower bound 0 does not constrain.
- natural: each concrete metaclass created where the fixture has its element: through the same kind of
  membership in the same namespace, or as an owned relationship of the same element.
A created element is given every relationship end its metaclass requires, set to a fixture element of the end's
type. Read back: the new elements are reported created, with their metaclass and owner.

Removal (each three ways: no cleanup, remove_referrer, remove_referring_member):
- R1 every metaclass's fixture element;
- R2 every kind of reference the fixture has (the referrer's metaclass and the property), its target removed;
- R3 the same kinds, the target's owning namespace removed (the reference points into what is removed);
- R4 a relationship owning two elements (a specialization with a feature chain at each end), one chain removed.
Read back: what the removal removes (edit.toml removedWith) is reported removed and gone.

After every commit, two reads over the whole model: no relationship end points at a removed element, and every
owning membership owns exactly one element. Not part of the tests: run it by hand.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
import time
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import edit_sweep as S  # noqa: E402
from sysml import Gone, NotAnswered, Refused, remove_referrer, remove_referring_member  # noqa: E402

CLEANUPS = {"none": None, "removeReferrer": remove_referrer, "removeReferringMember": remove_referring_member}


# ---------------------------------------------------------------- the ownership typing, from the XMI

def _ref(e):
    for k, v in e.attrib.items():
        if k.endswith("idref"):
            return v
        if k == "href":
            return v.split("#", 1)[-1]
    return None


def _typing():
    """For each concrete relationship metaclass: (required owner types, required owned types)."""
    classes, props, ids = {}, {}, {}
    xtype = lambda e: next((v for k, v in e.attrib.items() if k.endswith("}type")), None)  # noqa: E731
    xid = lambda e: next((v for k, v in e.attrib.items() if k.endswith("}id")), None)  # noqa: E731
    refs = S.spec_refs()
    for f in ("KerML.xmi", "SysML.xmi"):
        for c in ET.parse(refs / f).getroot().iter("packagedElement"):
            if xtype(c) != "uml:Class":
                continue
            ids[xid(c)] = c.get("name")
            entry = {"generals": [], "props": []}
            for g in c.findall("generalization"):
                entry["generals"].append(g.get("general") or (_ref(g.find("general")) if g.find("general") is not None else None))
            for a in c.findall("ownedAttribute"):
                lo = a.find("lowerValue")
                p = {"id": xid(a), "name": a.get("name"), "owner": c.get("name"),
                     "type": a.get("type") or (_ref(a.find("type")) if a.find("type") is not None else None),
                     "lower": int(lo.get("value", "0")) if lo is not None else 1,
                     "links": [_ref(r) for r in a.findall("redefinedProperty")] + [_ref(s) for s in a.findall("subsettedProperty")]
                              + (a.get("redefinedProperty") or "").split() + (a.get("subsettedProperty") or "").split()}
                entry["props"].append(p)
                props[p["id"]] = p
            classes[c.get("name")] = entry
    for p in props.values():
        p["type"] = ids.get(p["type"], p["type"])

    def reaches(p, target, seen=None):
        seen = seen or set()
        for r in p["links"]:
            if r == target:
                return True
            if r in props and r not in seen:
                seen.add(r)
                if reaches(props[r], target, seen):
                    return True
        return False

    rel = next(p for p in classes["Relationship"]["props"] if p["name"] == "owningRelatedElement")["id"]
    owned = next(p for p in classes["Relationship"]["props"] if p["name"] == "ownedRelatedElement")["id"]
    out = {}
    for r in S.CONCRETE:
        if "Relationship" not in S.ancestors(r):
            continue
        ps = [p for c in [r] + sorted(S.ancestors(r)) for p in classes.get(c, {"props": []})["props"]]
        owner_types = {p["type"] for p in ps if p["id"] != rel and reaches(p, rel) and p["lower"] >= 1}
        owned_types = {p["type"] for p in ps if p["id"] != owned and reaches(p, owned) and p["lower"] >= 1}
        out[r] = (sorted(owner_types), sorted(owned_types))
    return out


def most_general(types) -> list[str]:
    """The concrete metaclasses that conform to every type and have no concrete ancestor that does."""
    cs = [c for c in S.CONCRETE if all(c == t or t in S.ancestors(c) for t in types)]
    return [c for c in cs if not any(a in cs for a in S.ancestors(c))]


# ---------------------------------------------------------------- cases

_LOWS: dict = {}


def required_ends(mc: str) -> list[tuple[str, str]]:
    """The relationship ends the metaclass requires (lower bound 1): (property, type)."""
    if not _LOWS:
        _LOWS.update(S.lower_bounds())
    lows = _LOWS
    entry = S.EDIT["classes"].get(mc, {"ends": [], "endAliases": {}, "types": {}})
    out = []
    for p in entry["ends"]:
        if p in entry["endAliases"]:
            continue
        low = min((lows.get((d, p), 1) for d in S.declaring(mc, p)), default=1)
        if low >= 1:
            out.append((p, entry["types"][p]))
    return out


def creation_cases(typing) -> list[dict]:
    out = []
    for r, (owner_types, owned_types) in sorted(typing.items()):
        members = most_general(owned_types) if owned_types else [None]
        for o in most_general(owner_types):
            for m in members:
                out.append({"part": "creation", "kind": "general", "relationship": r, "owner": o, "member": m,
                            "id": f"create:{o}.{r}" + (f"[{m}]" if m else "")})
    for x in S.CONCRETE:
        out.append({"part": "creation", "kind": "natural", "metaclass": x, "id": f"create:natural:{x}"})
    return out


def removal_cases(probe, elements, changed) -> list[dict]:
    out = []
    for x in S.CONCRETE:
        if x in changed:
            for c in CLEANUPS:
                out.append({"part": "removal", "kind": "R1", "position": changed[x], "id": f"remove:R1:{x}:{c}", "cleanup": c})
    # the kinds of reference the fixture has: the first target of each, and the first owner that holds a target
    kinds: dict[str, dict] = {}
    position = {e: i for i, e in enumerate(elements)}
    for i, el in enumerate(elements):
        if S.implied(el):
            continue
        try:
            refs = probe._backend.references_to(el.backend_handle)
        except Exception:  # noqa: BLE001
            continue
        for ref, prop in refs:
            referrer = probe.element(ref)
            k = f"{referrer.metaclass_name}.{prop}"
            if k not in kinds:
                kinds[k] = {"target": i}
            owner = el.owningNamespace
            if "owner" not in kinds[k] and owner is not None and owner.owningNamespace is not None and owner in position:
                inside, x = False, referrer
                while x is not None:
                    if x == owner:
                        inside = True
                        break
                    x = S.up(x)
                if not inside:
                    kinds[k]["owner"] = position[owner]
    for k, v in sorted(kinds.items()):
        for c in CLEANUPS:
            out.append({"part": "removal", "kind": "R2", "position": v["target"], "id": f"remove:R2:{k}:{c}", "cleanup": c})
            if "owner" in v:
                out.append({"part": "removal", "kind": "R3", "position": v["owner"], "id": f"remove:R3:{k}:{c}", "cleanup": c})
    chained = next((i for i, e in enumerate(elements) if e.metaclass_name == "Specialization" and e.declaredName == "Chained"), None)
    if chained is not None:
        first_chain = elements[chained].ownedRelatedElement[0]
        for c in CLEANUPS:
            out.append({"part": "removal", "kind": "R4", "position": position[first_chain], "id": f"remove:R4:chain:{c}", "cleanup": c})
    return out


# ---------------------------------------------------------------- reads after a commit

def ends_point_at_live_elements(model) -> None:
    """No relationship end in the model points at a removed element."""
    for e in model.all():
        entry = S.EDIT["classes"].get(e.metaclass_name)
        if not entry:
            continue
        for p in entry["ends"]:
            try:
                v = getattr(e, p)
            except (NotAnswered, AttributeError):
                continue
            for x in (v if isinstance(v, list) else [v]):
                if x is not None and hasattr(x, "metaclass_name"):
                    try:
                        x.declaredName
                    except Gone:
                        raise AssertionError(f"{e.metaclass_name}.{p} points at a removed element")


def memberships_own_one(model) -> None:
    for e in model.all():
        if S.implied(e):
            continue
        if isinstance(e, getattr(__import__("sysml").classes, "OwningMembership")):
            n = len(list(e.ownedRelatedElement or []))
            assert n == 1, f"an owning membership owns {n} elements"


def removed_with(e) -> list:
    out, i = [e], 0
    while i < len(out):
        x = out[i]
        for r in x.ownedRelationship or []:
            if not getattr(r, "isImplied", False) and r not in out:
                out.append(r)
        for c in getattr(x, "ownedRelatedElement", None) or []:
            if c not in out:
                out.append(c)
        i += 1
    owning = e.owningRelationship
    if owning is not None and len(list(owning.ownedRelatedElement or [])) == 1:
        out.insert(0, owning)
    return out


# ---------------------------------------------------------------- running a case

def _element_of_type(t: str, elements, targets):
    for mc in S.conforming(t):
        if mc in targets:
            return elements[targets[mc]]
    return None


def required_attributes(mc: str) -> dict:
    """The attributes the metaclass requires (lower bound 1) that have no default of their own (not a Boolean),
    with the values the setter sweep uses: a fitting string, an enumeration's first literal, a number."""
    from decimal import Decimal

    if not _LOWS:
        _LOWS.update(S.lower_bounds())
    entry = S.EDIT["classes"].get(mc, {"settable": [], "types": {}})
    out = {}
    for p in entry["settable"]:
        t = entry["types"][p]
        if t == "Boolean" or p == "aliasIds":
            continue
        if min((_LOWS.get((d, p), 1) for d in S.declaring(mc, p)), default=1) < 1:
            continue
        if t in S.EDIT["enums"]:
            out[p] = S.EDIT["enums"][t][0]
        elif t == "Integer":
            out[p] = 7
        elif t == "Real":
            out[p] = Decimal("2.5")
        else:
            out[p] = S.STRINGS.get(p) or ("+" if p == "operator" else "edited")
    return out


def _ends(mc: str, elements, targets) -> dict:
    """What a new element of the metaclass is given: its required ends (fixture elements of their types) and its
    required attributes."""
    props = required_attributes(mc)
    for p, t in required_ends(mc):
        x = _element_of_type(t, elements, targets)
        if x is not None:
            props[p] = x
    return props


def run_case(backend: str, library: str, case: dict, typing) -> tuple[str, str]:
    model = S.open_model(backend, library)
    try:
        elements = list(model.all())
        changed, targets = S.index(model)
        try:
            with model.edit() as e:
                made = []
                if case["part"] == "creation" and case["kind"] == "general":
                    # the owner metaclass itself, else one that conforms to it (a bare AnnotatingElement has
                    # no textual form; a comment stands in for it)
                    owner = _element_of_type(case["owner"], elements, changed)
                    if owner is None:
                        return "no textual form", f"no element of {case['owner']} or a subtype in the fixture"
                    rel = e.new_owned_relationship(owner, case["relationship"], **_ends(case["relationship"], elements, targets))
                    made.append((rel, case["relationship"], ("owningRelatedElement", owner)))
                    if case["member"]:
                        m = e.new_owned_related_element(rel, case["member"], **_ends(case["member"], elements, targets))
                        made.append((m, case["member"], ("owningRelationship", rel)))
                elif case["part"] == "creation":
                    x = case["metaclass"]
                    if x not in changed:
                        return "no textual form", "no element of it in the fixture"
                    here = elements[changed[x]]
                    owning = here.owningRelationship
                    if owning is not None and S.implied(owning):
                        return "no textual form", "the fixture's element is implied"
                    if owning is not None and isinstance(owning, getattr(__import__("sysml").classes, "OwningMembership")):
                        ns = owning.owningRelatedElement
                        new = e.create_member(ns, x, membership=owning.metaclass_name, **_ends(x, elements, targets))
                        made.append((new, x, ("owningNamespace", ns)))
                    elif owning is None and getattr(here, "owningRelatedElement", None) is not None:
                        owner = here.owningRelatedElement
                        new = e.new_owned_relationship(owner, x, **_ends(x, elements, targets))
                        made.append((new, x, ("owningRelatedElement", owner)))
                    elif owning is not None:
                        new = e.new_owned_related_element(owning, x, **_ends(x, elements, targets))
                        made.append((new, x, ("owningRelationship", owning)))
                    else:
                        return "no textual form", "a root namespace: nothing owns it"
                    owned_types = typing.get(x, ([], []))[1]
                    if owned_types:  # a relationship that must own an element gets one
                        m = most_general(owned_types)[0]
                        made.append((e.new_owned_related_element(new, m, **_ends(m, elements, targets)), m, ("owningRelationship", new)))
                else:
                    target = elements[case["position"]]
                    before = [(x, x.element_id) for x in removed_with(target)]
                    e.remove(target, cleanup=CLEANUPS[case["cleanup"]])
        except Refused as x:
            return "refused by the contract", str(x)[:300]
        except NotAnswered as x:
            return "not answered by the backend", str(x)[:300]
        report = e.report
        if case["part"] == "creation":
            for el, mc, (prop, owner) in made:
                if el not in report.created:
                    return "wrong", f"a new {mc} is not among the elements created"
                if el.metaclass_name != mc:
                    return "wrong", f"created a {el.metaclass_name}, not a {mc}"
                if getattr(el, prop) != owner:
                    return "wrong", f"the new {mc}'s {prop} is not where it was created"
        else:
            for x, eid in before:
                if eid not in report.removed:
                    return "wrong", f"a {x.metaclass_name} the removal takes is not reported removed"
                try:
                    x.declaredName
                    return "wrong", f"a {x.metaclass_name} the removal takes still reads"
                except Gone:
                    pass
        try:
            ends_point_at_live_elements(model)
            memberships_own_one(model)
        except AssertionError as x:
            return "wrong", str(x)[:300]
        return "applied", ""
    except Exception as x:  # noqa: BLE001 - every failure is the point
        return "failed", f"{type(x).__name__}: {x}"[:300]
    finally:
        S.release(model)


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--backend", default="toolkit")
    ap.add_argument("--out")
    ap.add_argument("--part", default="creation,removal")
    ap.add_argument("--library", default=str(S.RELEASE_LIBRARY))
    ap.add_argument("--only")
    ap.add_argument("--limit", type=int)
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--hours", type=float, help="stop after this many hours; the same --out goes on later")
    ap.add_argument("--fresh", action="store_true", help="start over: drop what a stopped run left")
    a = ap.parse_args()

    typing = _typing()
    probe = S.open_model(a.backend, a.library)
    elements = list(probe.all())
    changed, _ = S.index(probe)
    cases = []
    if "creation" in a.part:
        cases += creation_cases(typing)
    if "removal" in a.part:
        cases += removal_cases(probe, elements, changed)
    S.release(probe)
    if a.only:
        cases = [c for c in cases if re.search(a.only, c["id"])]
    if a.limit:
        cases = cases[: a.limit]
    print(f"{len(cases)} cases: {dict(Counter((c['part'], c['kind']) for c in cases))}")
    if a.list:
        return
    progress = S.Progress(a.out, "structure", a.backend, a.fresh)
    finished = S.run_in_sittings(progress, cases, lambda c: run_case(a.backend, a.library, c, typing),
                                 lambda c, o, d: {"id": c["id"], "part": c["part"], "kind": c["kind"], "outcome": o,
                                                  "detail": d},
                                 a.hours)
    if not finished:
        return
    rows = [r for r in progress.done if r["id"] in {c["id"] for c in cases}]
    outcomes = Counter(r["outcome"] for r in rows)
    by = Counter((r["part"], r["kind"], r["outcome"]) for r in rows)
    if a.out:
        Path(a.out).write_text(json.dumps({
            "backend": a.backend, "fixture": sorted(S.fixture_sources()), "outcomes": outcomes,
            "byPart": [[p, k, o, n] for (p, k, o), n in sorted(by.items())], "cases": rows,
        }, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
        progress.finish()
        print(f"wrote {a.out}")


if __name__ == "__main__":
    main()
