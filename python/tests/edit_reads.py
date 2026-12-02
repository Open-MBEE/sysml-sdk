"""What an edit example's change makes true, checked by reading the model: the contract's postconditions
(edit.toml) for createValue, clearValue and setDeclaredName, with its helpers valueHolder, featureValue,
featureIn and the values' `denotes`. Backend-independent: nothing here reads text.

`before(model, ex)` reads what a postcondition compares with (`@pre`); `check(model, ex, pre)` asserts the
postcondition after the commit.
"""
from __future__ import annotations

from decimal import Decimal


def _kind(x, name: str) -> bool:
    from sysml import classes

    return x is not None and isinstance(x, getattr(classes, name))


def _all_redefined(f) -> list:
    """The feature and every feature it redefines, transitively (KerML: allRedefinedFeatures)."""
    out, i = [f], 0
    while i < len(out):
        for r in out[i].ownedRedefinition or []:
            x = r.redefinedFeature
            if x is not None and x not in out:
                out.append(x)
        i += 1
    return out


def feature_in(feature, place):
    """featureIn: the feature of `place`, owned or inherited, that is `feature` or redefines it; an owned one first."""
    seen = [x for x in (place.feature or []) if feature in _all_redefined(x)]
    own = [x for x in seen if x.owningType == place]
    return own[0] if own else (seen[0] if seen else None)


def value_holder(feature, place):
    """valueHolder: `feature` when `place` is its owner; else the member `place` owns that is or redefines it."""
    if place == feature.owningNamespace:
        return feature
    return next((x for x in (place.ownedMember or []) if _kind(x, "Feature") and feature in _all_redefined(x)), None)


def feature_value(g):
    """featureValue: the feature's own value relationship (at most one)."""
    if g is None:
        return None
    return next((r for r in (g.ownedRelationship or []) if _kind(r, "FeatureValue")), None)


def _place(model, ex):
    at = model.find(ex["at"])
    args = ex.get("args", {})
    return at, (model.find(args["ctx"]) if "ctx" in args else at.owningNamespace)


def before(model, ex) -> dict:
    """What the postcondition compares with, read before the edit."""
    at, place = _place(model, ex)
    if ex["change"] not in ("createValue", "clearValue"):
        return {"at": at}
    g = value_holder(at, place)
    fv = feature_value(g)
    over = feature_in(at, place) if place != at.owningNamespace else None
    return {
        "at": at,
        "holder": g,
        "isDefault": None if fv is None else bool(fv.isDefault),
        "isInitial": None if fv is None else bool(fv.isInitial),
        "overridden": over,
        "overriddenMetaclass": None if over is None else over.metaclass_name,
    }


def denotes(model, v: dict, e) -> bool:
    """The value kinds' `denotes` (edit.toml [values])."""
    ((kind, x),) = v.items()
    if kind in ("integer", "real", "boolean", "string"):
        if e is None or not e.find_is_literal():
            return False
        lit = e.find_literal()
        if kind == "integer":
            return lit == int(x)
        if kind == "real":
            return Decimal(str(lit)) == Decimal(x)
        return lit == x
    if kind == "null":
        return _kind(e, "NullExpression")
    if kind == "reference":
        return _kind(e, "FeatureReferenceExpression") and e.referent == model.find(x)
    if kind == "quantity":
        q = e.find_quantity() if e is not None else None
        if q is None:
            return False
        n = x["number"]
        if Decimal(str(q.number)) != Decimal(str(n)):
            return False
        unit = model.find(x["unit"])
        u = q.unit
        return u == unit or (_kind(u, "FeatureReferenceExpression") and u.referent == unit)
    raise ValueError(kind)


def check(model, ex, pre: dict) -> None:
    """Assert the postcondition of the example's change, read from the model after the commit."""
    args = ex.get("args", {})
    if ex["change"] == "setDeclaredName":
        at = pre["at"]  # held from before: the name it was found by is gone
        assert at.declaredName == args["value"], f"declaredName reads {at.declaredName!r}"
        return
    at, place = _place(model, ex)
    g = value_holder(at, place)
    fv = feature_value(g)
    if ex["change"] == "clearValue":
        assert g is None or fv is None, f"{g.qualifiedName} still has a value"
        return
    assert g is not None, f"no feature of {place.qualifiedName} holds {at.qualifiedName}'s value"
    assert fv is not None, f"{g.qualifiedName} has no value"
    assert denotes(model, args["value"], fv.value), f"the value of {g.qualifiedName} does not denote {args['value']}"
    for flag in ("isDefault", "isInitial"):
        want = args.get(flag)
        if want is None:
            want = pre[flag] if pre[flag] is not None else False
        assert bool(getattr(fv, flag)) == want, f"{flag} reads {getattr(fv, flag)}, the contract says {want}"
    if pre["holder"] is None:  # a new member of place, overriding the feature place has
        assert g.owningType == place, "the new member is not owned by the context"
        assert g.metaclass_name == pre["overriddenMetaclass"], f"the new member is a {g.metaclass_name}"
        assert pre["overridden"] in [r.redefinedFeature for r in g.ownedRedefinition or []], "the new member does not redefine the feature"


def script_read(model, r: dict, element, data) -> None:
    """Assert one of a script's reads: { of, property, is | metaclass } or { valueOf, in, is, isDefault,
    isInitial }. `element` resolves an element reference of the script, `data` a property value."""
    if "valueOf" in r:
        feature = element(r["valueOf"])
        place = element(r["in"]) if "in" in r else feature.owningNamespace
        g = value_holder(feature, place)
        fv = feature_value(g)
        assert fv is not None, f"{feature.qualifiedName} has no value in {place.qualifiedName}"
        assert denotes(model, r["is"], fv.value), f"the value of {g.qualifiedName} does not denote {r['is']}"
        for flag in ("isDefault", "isInitial"):
            if flag in r:
                assert bool(getattr(fv, flag)) == r[flag], f"{flag} reads {getattr(fv, flag)}, not {r[flag]}"
        return
    got = getattr(element(r["of"]), r["property"])
    if "metaclass" in r:
        assert got.metaclass_name == r["metaclass"], (r, got.metaclass_name)
        return
    want = r["is"]
    want = [data(w) for w in want] if isinstance(want, list) else data(want)
    assert (list(got) if isinstance(want, list) else got) == want, (r, got)


def removed_with(e) -> list:
    """edit.toml removedWith: the element, everything it owns at any depth (not the relationships the backend
    implies), and its owning relationship when that relationship owns nothing else."""
    out, i = [e], 0
    while i < len(out):
        x = out[i]
        for r in x.ownedRelationship or []:
            if not getattr(r, "isImplied", False) and r not in out:
                out.append(r)
        if _kind(x, "Relationship"):
            for c in x.ownedRelatedElement or []:
                if c not in out:
                    out.append(c)
        i += 1
    owning = e.owningRelationship
    if owning is not None and len(list(owning.ownedRelatedElement or [])) == 1:
        out.insert(0, owning)
    return out


def removals(model, steps, element) -> list:
    """What the script's removals remove, read before the edit: removed_with of each removed element the
    script finds in the model (`element` resolves a step's element reference)."""
    out = []
    for s in steps:
        if s.get("do") == "remove" and "refused" not in s and "find" in s["on"]:
            out.extend(removed_with(element(s["on"])))
    return out


def check_removed(report, before: list) -> None:
    """Every element a removal removes is gone after the commit, and the report lists it."""
    from sysml import Gone

    for x, eid in before:
        assert eid in report.removed, f"{x} is not among the elements the commit removed"
        try:
            x.declaredName
        except Gone:
            continue
        raise AssertionError(f"{x} reads after its removal")


def check_memberships(model) -> None:
    """The abstract syntax's multiplicity, read over the whole model after a commit: every owning membership owns
    exactly one element (OwningMembership::ownedMemberElement [1]). A removal that takes the member and leaves its
    membership breaks it, whatever removed it (the change itself or a cleanup)."""
    for e in model.all():
        if _kind(e, "OwningMembership"):
            n = len(list(e.ownedRelatedElement or []))
            assert n == 1, f"an owning membership in {e.owningRelatedElement} owns {n} elements"
