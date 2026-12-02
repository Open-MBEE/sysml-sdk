"""The edit contract's examples (edit-examples.toml) on the SysML Toolkit backend.

Each example starts from its model as written. The change is collected in an edit and committed; what the
contract says the change makes true is read back from the model (edit_reads: the value the feature has in its
context, its kind, the new name), and the commit reports the rules the example lists, and no others. Every element held before the commit is the same element after it
(the same metaclass, and the same declared name unless the example renames it), or is gone: none comes to
denote another element. An example with a `note` is one the SysML Toolkit does not make yet: it answers
NotAnswered, and the model is unchanged.

The examples' text lines (`after`, `removed`) document what a backend that writes text writes; they are checked
separately (test_documented_text_is_current), to keep the documentation current, not as the example's verdict.

Skips when the binding library or the release's standard library is not at hand.
"""

from __future__ import annotations

import json
from collections import Counter
from decimal import Decimal
from pathlib import Path

import edit_reads
import pytest
from conftest import toolkit_library

ROOT = Path(__file__).resolve().parents[2]
RELEASE_LIBRARY = ROOT.parent / "sysml-toolkit" / "spec-refs" / "SysML-v2-Release" / "sysml.library"
# The examples as edit.json carries them (generated from edit-examples.toml), as the other languages read them.
EXAMPLES = json.loads((ROOT / "edit.json").read_text(encoding="utf-8"))

pytestmark = [
    pytest.mark.skipif(toolkit_library() is None, reason="binding library not built (abi/)"),
    pytest.mark.skipif(not RELEASE_LIBRARY.is_dir(), reason="sysml-toolkit checkout with spec-refs/SysML-v2-Release not beside this repository"),
]


def _open(model_name: str):
    from sysml import Model

    text = EXAMPLES["models"][model_name]["text"]
    return Model.from_toolkit(sources={f"{model_name}.sysml": text}, library_dir=str(RELEASE_LIBRARY)), text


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


def _apply(text: str, edits) -> str:
    data = text.encode("utf-8")
    for e in sorted(edits, key=lambda e: e.start, reverse=True):
        data = data[: e.start] + e.text.encode("utf-8") + data[e.end :]
    return data.decode("utf-8")


def _label(ex) -> str:
    return f"{ex['change']} {ex['at']} {ex.get('args', {})}"


@pytest.mark.parametrize("ex", EXAMPLES["examples"], ids=_label)
def test_edit_example(ex):
    from sysml import NotAnswered, Refused
    from sysml.base import Element

    model, text = _open(ex["model"])
    held = {}
    for e in model.elements_of_type(Element):
        held[e] = (e.metaclass_name, e.get_raw("declaredName"))
    edit = model.edit()
    if ex.get("refused"):
        with pytest.raises(Refused):
            _stage(edit, model, ex)
            edit.commit()
        edit.abort()
        return
    if "note" in ex:
        with pytest.raises(NotAnswered) as refusal:
            _stage(edit, model, ex)
            edit.commit()
        assert not isinstance(refusal.value, Refused), "the contract allows this change; the backend cannot make it"
        edit.abort()
        return
    pre = edit_reads.before(model, ex)
    _stage(edit, model, ex)
    dry = edit.check()
    report = edit.commit()
    assert sorted(dry.removed) == sorted(report.removed), "check reports what commit removes"
    edit_reads.check(model, ex, pre)
    assert sorted(f.rule for f in report.findings) == sorted(ex.get("findings", [])), [f.message for f in report.findings]
    renamed = ex["at"] if ex["change"] == "setDeclaredName" else None
    for e, (mc, name) in held.items():
        try:
            now_mc, now_name = e.metaclass_name, e.get_raw("declaredName")
        except Exception as gone:  # Gone: removed by the commit
            from sysml import Gone

            assert isinstance(gone, Gone), gone
            continue
        assert now_mc == mc, f"a handle now denotes a {now_mc}, before a {mc}"
        if name is not None and renamed is None:
            assert now_name == name, f"{name} is now {now_name}"


@pytest.mark.parametrize("ex", [ex for ex in EXAMPLES["examples"] if "after" in ex and "note" not in ex and not ex.get("refused")], ids=_label)
def test_documented_text_is_current(ex):
    """The text lines an example documents (`after`, `removed`) are what the SysML Toolkit writes: a failure
    here means the documentation is out of date, not that the change is wrong (test_edit_example decides that)."""
    model, text = _open(ex["model"])
    with model.edit() as edit:
        _stage(edit, model, ex)
    after = _apply(text, edit.report.text_edits)
    if ex.get("same"):
        assert after == text, "the documentation is out of date: the text changed"
        return
    new, old = Counter(after.splitlines()), Counter(text.splitlines())
    added = sorted(l.strip() for l in (new - old).elements())
    gone = sorted(l.strip() for l in (old - new).elements())
    assert added == sorted(ex["after"]), f"the documentation is out of date: lines added {added}"
    if "removed" in ex:
        assert gone == sorted(ex["removed"]), f"the documentation is out of date: lines gone {gone}"
    else:
        assert len(gone) == len(added), f"the documentation is out of date: lines gone {gone}"


def test_survivors_keep_their_elements():
    """The handles of the examples' `survive` elements, taken before the commit, read the same element
    after it: its metaclass, and its name (the new one for the renamed element)."""
    for ex in EXAMPLES["examples"]:
        if "survive" not in ex:
            continue
        model, _ = _open(ex["model"])
        kept = {qn: model.find(qn) for qn in ex["survive"]}
        before = {qn: (e.metaclass_name, e.declaredName) for qn, e in kept.items()}
        with model.edit() as edit:
            _stage(edit, model, ex)
        for qn, e in kept.items():
            mc, name = before[qn]
            assert e.metaclass_name == mc, f"{_label(ex)}: {qn}"
            expected = ex["args"]["value"] if ex["change"] == "setDeclaredName" and qn == ex["at"] else name
            assert e.declaredName == expected, f"{_label(ex)}: {qn} reads {e.declaredName}"


def _value_in(feature, place):
    """The literal value `feature` has in `place`, read from the model (None: no value)."""
    fv = edit_reads.feature_value(edit_reads.value_holder(feature, place))
    return None if fv is None else fv.value.find_literal()


def _holders(feature, place) -> list:
    """The members of `place` that are or redefine `feature`."""
    return [x for x in (place.ownedMember or []) if feature in edit_reads._all_redefined(x)]


def test_an_edit_is_all_or_nothing():
    """A refused commit leaves the model as it was, and the edit open; abort closes it."""
    from sysml import Refused, SdkError

    model, text = _open("Edits")
    vehicle, mass = model.find("Edits::Vehicle"), model.find("Edits::Vehicle::mass")
    edit = model.edit()
    edit.create_value(vehicle, mass, 7)
    with pytest.raises(Refused):
        edit.set(model.find("Edits::Vehicle::ratio"), "declaredName", "label")
    edit.commit()
    assert _value_in(mass, vehicle) == 7
    assert model.find("Edits::Vehicle::ratio").declaredName == "ratio", "the refused change is not made"
    with pytest.raises(SdkError):
        edit.create_value(vehicle, mass, 8)
    kg = model.find("SI::kilogram")
    with pytest.raises(Refused):
        model.edit().create_value(kg.owningNamespace, kg, 1)


def test_a_later_change_replaces_an_earlier_one():
    """In one edit, the last change of a feature's value, or of an element's name, is the one made."""
    model, text = _open("Edits")
    mass, ratio, vehicle = (model.find(q) for q in ("Edits::Vehicle::mass", "Edits::Vehicle::ratio", "Edits::Vehicle"))
    with model.edit() as edit:
        edit.create_value(vehicle, mass, 1)
        edit.create_value(vehicle, mass, 2)
        edit.create_value(vehicle, ratio, 3)
        edit.clear_value(vehicle, ratio)
        edit.set(vehicle, "declaredName", "Car")
        vehicle.declaredName = "Truck"
    assert _value_in(mass, vehicle) == 2
    assert _value_in(ratio, vehicle) is None
    assert vehicle.declaredName == "Truck"
    assert model.find("Edits::car").type == [vehicle], "car's typing follows the rename"


def test_values_in_one_place_go_in_together():
    """Values for several inherited features of one usage, in one edit: one new member each, written
    together; a later value for the same feature in the same place replaces the earlier one."""
    model, text = _open("Overrides")
    car = model.find("Overrides::car")
    mass, count = model.find("Overrides::Vehicle::mass"), model.find("Overrides::Vehicle::wheelCount")
    with model.edit() as edit:
        edit.create_value(car, mass, 1)
        edit.create_value(car, count, 6)
        edit.create_value(car, mass, 1800)
    assert len(_holders(mass, car)) == 1 and len(_holders(count, car)) == 1, "one new member each"
    assert _value_in(mass, car) == 1800 and _value_in(count, car) == 6


def test_changes_called_on_elements():
    """Each change is also a method of the element it is called on: ctx.create_value(feature, value),
    feature.create_value_in(ctx, value), ctx.clear_value(feature), feature.clear_value_in(ctx),
    element.declaredName = name (the setter); into the given edit, or the model's open edit, or NoOpenEdit."""
    from sysml import NoOpenEdit

    model, text = _open("Overrides")
    car, van, truck_def = model.find("Overrides::car"), model.find("Overrides::van"), model.find("Overrides::Truck")
    mass, count, label = (model.find(f"Overrides::Vehicle::{n}") for n in ("mass", "wheelCount", "label"))
    with pytest.raises(NoOpenEdit):
        car.create_value(mass, 1800)
    with model.edit() as edit:
        car.create_value(mass, 1800)
        count.create_value_in(car, 6)
        mass.clear_value_in(van)
        truck_def.declaredName = "Lorry"
    assert _value_in(mass, car) == 1800 and _value_in(count, car) == 6
    assert len(_holders(mass, van)) == 1 and _value_in(mass, van) is None, "van's member stays, without a value"
    assert truck_def.declaredName == "Lorry"
    assert model.find("Overrides::truck").type == [truck_def]
    with pytest.raises(NoOpenEdit):
        van.clear_value(mass)
    other, _ = _open("Overrides")
    explicit = model.edit()
    with pytest.raises(TypeError):
        car.create_value(mass, 1, edit=other.edit())
    car.create_value(label, "racer", edit=explicit)
    report = explicit.commit()
    assert [f.rule for f in report.findings] == ["validateFeatureValueOverriding"]


def test_a_with_block_whose_commit_is_refused_closes_its_edit():
    """`with model.edit()` ends the edit whatever the commit does: a refusal propagates, the model is
    unchanged, and the next edit opens."""
    from sysml import NotAnswered

    model, text = _open("Engines")
    torque, engine = model.find("Engines::Engine::maxTorque"), model.find("Engines::Car::engine")
    with pytest.raises(NotAnswered):
        with model.edit() as edit:
            edit.create_value(engine, torque, 300)
    with model.edit() as edit:
        edit.create_value(model.find("Engines::Engine"), torque, 250)
    assert _value_in(torque, model.find("Engines::Engine")) == 250


def test_declared_name_is_set_by_assignment():
    """Assigning declaredName within an edit is the contract's setter; outside one it raises NoOpenEdit;
    the properties the contract has no setter for, derived or managed by the backend, are not assigned.
    isAbstract has a setter, which the SysML Toolkit does not make on an existing declaration yet."""
    from sysml import NoOpenEdit, NotAnswered

    model, text = _open("Edits")
    vehicle = model.find("Edits::Vehicle")
    with pytest.raises(NoOpenEdit):
        vehicle.declaredName = "Truck"
    with pytest.raises(AttributeError, match="derived"):
        vehicle.qualifiedName = "Edits::Truck"
    with pytest.raises(AttributeError, match="not set through an edit"):
        vehicle.elementId = "x"
    with model.edit() as edit:
        vehicle.declaredName = "Truck"
        assert vehicle.declaredName == "Vehicle"  # reads see the model before the edit
        with pytest.raises(NotAnswered, match="existing element"):
            vehicle.isAbstract = True
        with pytest.raises(AttributeError):
            edit.set(vehicle, "qualifiedName", "Edits::Truck")
    assert vehicle.declaredName == "Truck"
    assert model.find("Edits::car").type == [vehicle], "car's typing follows the rename"


def test_a_value_given_and_cleared_in_one_edit_leaves_nothing():
    model, _ = _open("Overrides")
    car, mass = model.find("Overrides::car"), model.find("Overrides::Vehicle::mass")
    with model.edit() as edit:
        edit.create_value(car, mass, 1)
        edit.clear_value(car, mass)
    assert _holders(mass, car) == [], "no member of car redefines mass"
    assert edit.report.created == [] and edit.report.removed == []


def test_a_new_member_is_reported_and_reads_back():
    """The member added for a value in a usage is among the report's created elements, owned by the
    usage, redefining the feature, with the value."""
    model, _ = _open("Overrides")
    car, mass = model.find("Overrides::car"), model.find("Overrides::Vehicle::mass")
    with model.edit() as edit:
        edit.create_value(car, mass, 1800)
    new = [e for e in edit.report.created if e.metaclass_name == "AttributeUsage"]
    assert len(new) == 1, [e.metaclass_name for e in edit.report.created]
    m = new[0]
    assert m.owningType == car
    assert [r.redefinedFeature for r in m.ownedRedefinition] == [mass]
    assert m.find_value().find_literal() == 1800
    assert mass.find_value() is None


def test_reads_during_an_edit_see_the_model_before_it():
    model, _ = _open("Edits")
    count = model.find("Edits::Vehicle::wheelCount")
    with model.edit() as edit:
        edit.create_value(model.find("Edits::Vehicle"), count, 6)
        assert count.find_value().find_literal() == 4
    assert count.find_value().find_literal() == 6


def test_payload_models_do_not_edit():
    import json

    from sysml import Model, ReadOnly

    model, _ = _open("Edits")
    payload = Model.from_full_json(json.loads(model._backend.full_json()))
    with pytest.raises(ReadOnly):
        payload.edit()
