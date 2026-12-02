"""The edit contract's examples (edit-examples.toml) on the Pilot Implementation backend.

The Pilot's edits are made on its model itself (EMF objects). Each example and script is checked as on any
backend, by reading the model (edit_reads): what the contract says the change makes true (the value the feature
has in its context and its kind, the new name; a script's reads), the elements it removes gone, the findings the
example lists, every element held before the commit the same element after it or gone, and a change the
contract refuses refused. Nothing is compared with text.

Needs the Pilot (a Java runtime, SYSML_PILOT_HOME or one in the cache); skips otherwise.
"""

from __future__ import annotations

import json
import os
from decimal import Decimal
from pathlib import Path

import edit_reads
import pytest
from conftest import pilot_at_hand, pilot_server

ROOT = Path(__file__).resolve().parents[2]
EXAMPLES = json.loads((ROOT / "edit.json").read_text(encoding="utf-8"))

SKIP = pilot_at_hand()
pytestmark = [
    pytest.mark.skipif(SKIP is not None, reason=SKIP or ""),
]


@pytest.fixture(scope="module", autouse=True)
def engine(tmp_path_factory):
    os.environ.setdefault("SYSML_PILOT_SERVER", pilot_server(tmp_path_factory.mktemp("pilot-server")))


def _pilot(model_name: str, text: str | None = None):
    from sysml import Model
    from sysml.pilot import PilotBackend

    text = text if text is not None else EXAMPLES["models"][model_name]["text"]
    return Model(PilotBackend.open(sources={f"{model_name}.sysml": text}, transport="process", heap="2g"))


def _value(model, v: dict):
    from sysml import Quantity

    ((kind, x),) = v.items()
    if kind == "integer":
        return int(x)
    if kind == "real":
        return Decimal(x)
    if kind in ("boolean", "string"):
        return x
    if kind == "null":
        return None
    if kind == "reference":
        return model.find(x)
    if kind == "quantity":
        n = x["number"]
        return Quantity(Decimal(n) if isinstance(n, str) else n, model.find(x["unit"]))
    raise ValueError(kind)


def _stage(edit, model, ex):
    at = model.find(ex["at"])
    assert at is not None, f"{ex['at']} not in the model"
    args = ex.get("args", {})
    ctx = at.owningNamespace
    if "ctx" in args:
        ctx = model.find(args["ctx"])
        assert ctx is not None, f"{args['ctx']} not in the model"
    if ex["change"] == "createValue":
        edit.create_value(ctx, at, _value(model, args["value"]), is_default=args.get("isDefault"),
                          is_initial=args.get("isInitial"))
    elif ex["change"] == "clearValue":
        edit.clear_value(ctx, at)
    elif ex["change"] == "setDeclaredName":
        edit.set(at, "declaredName", args["value"])
    else:
        raise ValueError(ex["change"])


def _label(ex) -> str:
    return f"{ex['change']} {ex['at']} {ex.get('args', {})}"


# The findings are the rules a backend's validator reports, and the examples list the SysML Toolkit's. Where the
# Pilot's validator reports a rule on the example's expected text itself (read from the text, without the SDK),
# it is a finding of the change on the Pilot: by example, each checked by running the Pilot's validator on the
# expected text and on the model before it.
PILOT_FINDINGS = {
    # attribute mass = 1500 [SI::kilogram];
    "createValue Edits::Vehicle::mass {'value': {'quantity': {'number': 1500, 'unit': 'SI::kilogram'}}}":
        ["validateSubsettingFeaturingTypes"],
    # attribute color : Color = Color::red;
    "createValue Edits::Vehicle::color {'value': {'reference': 'Edits::Color::red'}}": ["validateSubsettingFeaturingTypes"],
    # part car : Vehicle { attribute :>> color = Color::red; }
    "createValue Overrides::Vehicle::color {'value': {'reference': 'Overrides::Color::red'}, 'ctx': 'Overrides::car'}":
        ["validateSubsettingFeaturingTypes"],
}

# Examples the Pilot backend is expected to fail, with the reason (none now: a redefinition that a new redefining
# member takes the place of moves to it, as edit.toml says, so the example's finding is reported).
OPEN_QUESTIONS: dict[str, str] = {}


def _findings(ex, label: str | None = None) -> list:
    return sorted(ex.get("findings", []) + PILOT_FINDINGS.get(label or _label(ex), []))


# ---------------------------------------------------------------- the model, compared

ATTRIBUTES = ("declaredName", "declaredShortName", "value", "operator", "isDefault", "isInitial", "direction",
              "visibility", "isComposite", "isAbstract", "isReference")


def prop(e, name):
    """A property by its specification name, or None where the element's metaclass has none."""
    try:
        return getattr(e, name)
    except (AttributeError, NotImplementedError):
        return None


def _implied(rel) -> bool:
    if prop(rel, "isImplied"):
        return True
    if rel.metaclass_name in ("OwningMembership", "FeatureMembership"):
        return any(m.metaclass_name == "BindingConnector" and prop(m, "isImplied")
                   for m in (prop(rel, "ownedRelatedElement") or []))
    return False


def _name(e) -> str:
    q = prop(e, "qualifiedName")
    return q if q else f"<{e.metaclass_name}>"


def canon(e) -> str:
    """The element as text: its metaclass and attributes, where its relationships point, and what it owns
    (implied relationships left out; owned relationships in order inside an expression, sorted elsewhere)."""
    from sysml.base import Element

    parts = [e.metaclass_name]
    for a in ATTRIBUTES:
        v = prop(e, a)
        if hasattr(v, "value") and not isinstance(v, Element):  # an enumeration literal
            v = v.value
        absent = v is None or v is False or v == "" or isinstance(v, (list, Element))  # 0 is a value
        if not absent:
            parts.append(f"{a}={v}")
    kids = []
    owned = []
    for r in prop(e, "ownedRelationship") or []:
        if _implied(r):
            continue
        owned.append(r)
    for r in owned:
        kids.append(canon(r))
    if prop(e, "ownedRelatedElement") is not None:  # a relationship: its ends, and what it owns
        own = list(prop(e, "ownedRelatedElement") or [])
        targets = [t for t in (prop(e, "target") or []) if t not in own]
        if targets:
            parts.append("-> " + ",".join(sorted(_name(t) for t in targets)))
        kids.extend(canon(x) for x in own)
    ordered = e.metaclass_name.endswith("Expression")
    body = kids if ordered else sorted(kids)
    return "(" + " ".join(parts) + ("" if not body else " [" + " ".join(body) + "]") + ")"


def model_canon(model) -> str:
    return " ".join(sorted(canon(r) for r in model.roots))


# ---------------------------------------------------------------- the examples

@pytest.mark.parametrize("ex", [pytest.param(ex, marks=pytest.mark.xfail(reason=OPEN_QUESTIONS[_label(ex)], strict=True))
                                if _label(ex) in OPEN_QUESTIONS else ex for ex in EXAMPLES["examples"]], ids=_label)
def test_edit_example_on_the_pilot(ex):
    from sysml import Gone, Refused
    from sysml.base import Element

    model = _pilot(ex["model"])
    try:
        held = {e: (e.metaclass_name, e.get_raw("declaredName")) for e in model.elements_of_type(Element)}
        edit = model.edit()
        if ex.get("refused"):
            with pytest.raises(Refused):
                _stage(edit, model, ex)
                edit.commit()
            edit.abort()
            return
        pre = edit_reads.before(model, ex)
        _stage(edit, model, ex)
        dry = edit.check()
        report = edit.commit()
        assert sorted(dry.removed) == sorted(report.removed), "check reports what commit removes"
        assert sorted(f.rule for f in report.findings) == _findings(ex), [f.message for f in report.findings]
        renamed = ex["at"] if ex["change"] == "setDeclaredName" else None
        for e, (mc, name) in held.items():
            try:
                now_mc, now_name = e.metaclass_name, e.get_raw("declaredName")
            except Gone:
                continue
            assert now_mc == mc, f"a handle now denotes a {now_mc}, before a {mc}"
            if name is not None and renamed is None:
                assert now_name == name, f"{name} is now {now_name}"
        edit_reads.check(model, ex, pre)
    finally:
        model._backend.close()




# ---------------------------------------------------------------- the scripts

def _open_script(sc):
    m = EXAMPLES["models"][sc["model"]]
    return m.get("file", f"{sc['model']}.sysml"), m["text"]


def _element(model, new: dict, ref: dict):
    e = model.find(ref["find"]) if "find" in ref else new[ref["new"]]
    assert e is not None, f"no element {ref}"
    if "first" in ref:  # a property, or a path of them: each step its first value (a single value as it is)
        for prop in [ref["first"]] if isinstance(ref["first"], str) else ref["first"]:
            v = getattr(e, prop)
            e = v[0] if isinstance(v, list) else v
    return e


def _data(model, new: dict, v):
    return _element(model, new, v) if isinstance(v, dict) else v


def _script_value(model, v: dict):
    (kind, x), = v.items()
    if kind == "integer":
        return int(x)
    if kind in ("boolean", "string"):
        return x
    if kind == "null":
        return None
    if kind == "reference":
        return model.find(x)
    raise ValueError(kind)


def _step(edit, model, new: dict, s: dict):
    props = {k: _data(model, new, v) for k, v in s.get("props", {}).items()}
    do = s["do"]
    if do == "createMember":
        return edit.create_member(_element(model, new, s["on"]), s["metaclass"], membership=s.get("membership"),
                                  visibility=s.get("visibility"), **props)
    if do == "newOwnedRelationship":
        return edit.new_owned_relationship(_element(model, new, s["on"]), s["metaclass"], **props)
    if do == "newOwnedRelatedElement":
        return edit.new_owned_related_element(_element(model, new, s["on"]), s["metaclass"], **props)
    if do == "set":
        return edit.set(_element(model, new, s["on"]), s["property"], _data(model, new, s["value"]))
    if do == "createValue":
        return edit.create_value(_element(model, new, s["ctx"]), _element(model, new, s["feature"]),
                                 _script_value(model, s["value"]), is_default=s.get("isDefault"),
                                 is_initial=s.get("isInitial"))
    if do == "remove":
        import sysml

        cleanups = {"removeReferrer": sysml.remove_referrer, "removeReferringMember": sysml.remove_referring_member}
        return edit.remove(_element(model, new, s["on"]), cleanup=cleanups[s["cleanup"]] if "cleanup" in s else None)
    raise ValueError(do)


def _pilot_text(file: str, text: str):
    from sysml import Model
    from sysml.pilot import PilotBackend

    return Model(PilotBackend.open(sources={file: text}, transport="process", heap="2g"))


def _run(edit, model, sc):
    """The script's steps; the refusal a step meets (its message), or None."""
    from sysml import Refused

    new: dict = {}
    for s in sc["steps"]:
        try:
            e = _step(edit, model, new, s)
        except Refused as r:
            return new, str(r)
        if "as" in s:
            new[s["as"]] = e
    return new, None


@pytest.mark.parametrize("sc", EXAMPLES["scripts"], ids=lambda sc: sc["name"])
def test_edit_script_on_the_pilot(sc):
    from sysml import Gone, Refused

    file, text = _open_script(sc)
    model = _pilot_text(file, text)
    try:
        gone = [_element(model, {}, g) for g in sc.get("gone", [])]
        gone_ids = [g.element_id for g in gone]
        removing = [(x, x.element_id) for x in edit_reads.removals(model, sc["steps"], lambda ref: _element(model, {}, ref))]
        edit = model.edit(libraries=sc.get("libraries", "none"))
        new, refusal = _run(edit, model, sc)
        step_refused = next((s["refused"] for s in sc["steps"] if "refused" in s), None)
        if step_refused:
            assert refusal is not None and step_refused in refusal, refusal
            edit.abort()
            return
        assert refusal is None, refusal
        if "refused" in sc:
            with pytest.raises(Refused, match=__import__("re").escape(sc["refused"])):
                edit.commit()
            edit.abort()
            return
        dry = edit.check()
        report = edit.commit()
        assert set(gone_ids) <= set(dry.removed) and set(gone_ids) <= set(report.removed), report.removed
        for g in gone:
            with pytest.raises(Gone):
                g.declaredName
        assert sorted(f.rule for f in report.findings) == _findings(sc, sc["name"]), [f.message for f in report.findings]
        for e in new.values():
            assert e in report.created, f"{e.metaclass_name} is not among the elements the commit created"
        edit_reads.check_removed(report, removing)
        edit_reads.check_memberships(model)
        for r in sc.get("reads", []):
            edit_reads.script_read(model, r, lambda ref: _element(model, new, ref), lambda v: _data(model, new, v))
    finally:
        model._backend.close()


# ---------------------------------------------------------------- what the Pilot's grammar adds, and explicit values


def test_new_elements_get_the_members_the_grammar_gives_and_keep_explicit_values():
    model = _pilot_text("p.sysml", "package P { part def Vehicle; }")
    try:
        pkg = model.find("P")
        with model.edit() as e:
            port = pkg.create_member("PortDefinition", declaredName="Plug")
            earth = pkg.create_member("PartDefinition", declaredName="Earth", isIndividual=True)
            kinds = pkg.create_member("PartDefinition", declaredName="Kinds", isVariation=True, isAbstract=False)
        # a port definition owns its conjugated port definition, which conjugates it
        conjugated = port.conjugatedPortDefinition
        assert conjugated is not None and conjugated in e.report.created
        assert conjugated.ownedPortConjugator.originalPortDefinition == port
        # an individual definition owns an empty multiplicity
        assert earth.multiplicity is not None and earth.multiplicity.metaclass_name == "Multiplicity"
        # a value the edit gives stands over the one the Pilot's post-processing sets (a variation is abstract)
        assert kinds.isAbstract is False
    finally:
        model._backend.close()


def test_a_cleanup_of_ones_own_retargets_the_reference_on_the_pilot():
    text = EXAMPLES["models"]["Removing"]["text"]
    model = _pilot_text("Removing.sysml", text)
    try:
        engine, unused = model.find("Removing::Engine"), model.find("Removing::Unused")
        usage = model.find("Removing::Vehicle::engine")
        calls = []

        def retype(edit, referrer, prop, removed):
            calls.append((referrer.metaclass_name, prop, removed))
            edit.set(referrer, prop, unused)

        with model.edit() as e:
            e.remove(engine, cleanup=retype)
        assert calls == [("FeatureTyping", "type", engine)]
        assert [t.type for t in usage.ownedTyping] == [unused]
        assert e.report.findings == [], [f.message for f in e.report.findings]
    finally:
        model._backend.close()


def test_a_redefinition_moved_by_a_new_member_is_reported_on_the_pilot():
    """References stay on their elements; redefinition is the one exception: a member a change creates in engine,
    redefining Engine::maxTorque, takes the place of what sportEngine's redefinition named, and the report lists
    the reference moved (check: its new target unknown yet)."""
    model = _pilot("Engines")
    try:
        torque, engine = model.find("Engines::Engine::maxTorque"), model.find("Engines::Car::engine")
        sport = model.find("Engines::Car::sportEngine::maxTorque")
        redefinition = sport.ownedRedefinition[0]
        edit = model.edit()
        edit.create_value(engine, torque, 300)
        dry = edit.check()
        assert [(m.referrer, m.property, m.old_target, m.new_target) for m in dry.moved] == [(redefinition, "redefinedFeature", torque, None)]
        report = edit.commit()
        new = model.find("Engines::Car::engine::maxTorque")
        assert new is not None and new.owningType == engine
        assert [(m.referrer, m.property, m.old_target, m.new_target) for m in report.moved] == [(redefinition, "redefinedFeature", torque, new)]
        assert redefinition.redefinedFeature == new
    finally:
        model._backend.close()
