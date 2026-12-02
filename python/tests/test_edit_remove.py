"""Removing elements (edit.toml: remove) on the SysML Toolkit backend, beyond the contract's scripts: a cleanup
of one's own, what a cleanup is called with, both call forms, and what check and refusals leave behind."""

from __future__ import annotations

import json
from pathlib import Path

import pytest
from conftest import toolkit_library

ROOT = Path(__file__).resolve().parents[2]
RELEASE_LIBRARY = ROOT.parent / "sysml-toolkit" / "spec-refs" / "SysML-v2-Release" / "sysml.library"
TEXT = json.loads((ROOT / "edit.json").read_text(encoding="utf-8"))["models"]["Removing"]["text"]

pytestmark = [
    pytest.mark.skipif(toolkit_library() is None, reason="binding library not built (abi/)"),
    pytest.mark.skipif(not RELEASE_LIBRARY.is_dir(), reason="sysml-toolkit checkout with spec-refs/SysML-v2-Release not beside this repository"),
]


def _open():
    from sysml import Model

    return Model.from_toolkit(sources={"Removing.sysml": TEXT}, library_dir=str(RELEASE_LIBRARY))


def test_a_cleanup_of_ones_own_retargets_the_reference():
    model = _open()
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
    import sysml

    with pytest.raises(sysml.Gone):
        engine.declaredName


def test_both_call_forms_and_check_change_nothing():
    import sysml

    model = _open()
    unused, mass = model.find("Removing::Unused"), model.find("Removing::Vehicle::mass")
    ids = {"unused": unused.element_id, "mass": mass.element_id}
    edit = model.edit()
    mass.remove(cleanup=sysml.remove_referring_member)          # into the model's open edit
    edit.remove(unused)                                         # on the edit, the element first
    dry = edit.check()
    assert model.find("Removing::Unused") is unused and unused.declaredName == "Unused"
    report = edit.commit()
    assert sorted(dry.removed) == sorted(report.removed)
    assert {ids["unused"], ids["mass"]} <= set(report.removed), report.removed
    for gone in (unused, mass):
        with pytest.raises(sysml.Gone):
            gone.declaredName


def test_a_refused_removal_leaves_the_edit_open_and_the_model_unchanged():
    from sysml import Refused

    model = _open()
    engine = model.find("Removing::Engine")
    edit = model.edit()
    engine.remove()
    with pytest.raises(Refused, match="still referred to"):
        edit.commit()
    edit.abort()
    assert model.find("Removing::Engine") is engine and engine.declaredName == "Engine"


def test_an_element_the_edit_creates_is_taken_back_with_discard():
    import sysml

    model = _open()
    with pytest.raises(sysml.Refused, match="discard"):
        with model.edit():
            fresh = model.find("Removing").create_member(sysml.PartDefinition, declaredName="Fresh")
            fresh.remove()


def test_a_cleanup_is_not_called_for_references_from_what_goes():
    import sysml

    model = _open()
    vehicle = model.find("Removing::Vehicle")
    seen = []

    def record(edit, referrer, prop, removed):
        seen.append((referrer, removed.declaredName))
        sysml.remove_referring_member(edit, referrer, prop, removed)

    with model.edit():
        vehicle.remove(cleanup=record)
    # Truck's mass (inside Truck) is reached through Vehicle's mass first, Truck itself through Vehicle; no
    # reference from inside Vehicle (its engine's typing is to Engine, which stays) reaches the cleanup.
    assert [name for _, name in seen].count("Vehicle") == 2, seen
    assert all(name in ("mass", "Vehicle") for _, name in seen), seen


