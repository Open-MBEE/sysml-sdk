"""Differential test: the same model through the SysML Toolkit backend and through the
SysML Toolkit's own closure-level full-form JSON export read by the payload backend. Every property
of every element must agree, except where the export writes something the SysML Toolkit does not
hold (EXPORT_DIFFERENCES in toolkit_gaps.py, each with its reason).

Disagreements are findings in the SysML Toolkit, never the model's fault: either the
SysML Toolkit's answer or its emitter is wrong, and the failure message names the member so it can
be reported.

Skips when the binding library is not built.
"""

from __future__ import annotations

import json

import pytest
from conftest import toolkit_library
from toolkit_gaps import EXPORT_DIFFERENCES

pytestmark = pytest.mark.skipif(toolkit_library() is None, reason="binding library not built (abi/)")

SOURCE = """
package Vehicles {
    part def Wheel { attribute radius : Real; }
    part def Engine;
    part def Car {
        part wheels : Wheel[4];
        part engine : Engine;
        attribute mass : Real;
        port fuelPort;
    }
    part def SportsCar :> Car { part spoiler; }
    part myCar : SportsCar;
}
"""


@pytest.fixture(scope="module")
def pair():
    from sysml.base import Model
    from sysml.toolkit import ToolkitBackend

    be = ToolkitBackend.open(sources={"vehicles.sysml": SOURCE})
    toolkit = Model(be)
    payload = Model.from_full_json(json.loads(be.full_json()))
    yield toolkit, payload
    be.close()


def _norm(v):
    if isinstance(v, list):
        return sorted(_norm(x) for x in v)
    if hasattr(v, "element_id"):
        return v.element_id
    return v


def _read(element, prop):
    from sysml import NotImplementedInToolkit, UnresolvedReference

    try:
        return "value", _norm(getattr(element, prop))
    except NotImplementedInToolkit:
        return "refused", None
    except UnresolvedReference:
        return "unresolved", None


def test_every_property_agrees_with_the_closure_level_export(pair):
    from sysml.base import Element, P

    toolkit, payload = pair
    by_id = {e.element_id: e for e in payload.elements_of_type(Element)}
    disagreements, compared, observed, answered = [], 0, set(), set()
    for k in toolkit.elements_of_type(Element):
        p = by_id.get(k.element_id)
        assert p is not None, f"SysML Toolkit element {k.element_id} ({type(k).__name__}) missing from its own JSON export"
        assert type(p).__name__ == type(k).__name__, f"metaclass differs for {k.element_id}"
        for m in sorted({n for c in type(k).__mro__ for n, d in vars(c).items() if isinstance(d, P)}):
            kv = _read(k, m)
            if kv[0] == "refused":
                continue  # the SysML Toolkit says it has no answer; the export's fill-in is listed in EXPORT_DIFFERENCES
            pv = _read(p, m)
            compared += 1
            qualified = f"{type(k).__name__}.{m}"
            answered.update((m, qualified))
            if kv != pv:
                known = qualified if qualified in EXPORT_DIFFERENCES else m
                if known in EXPORT_DIFFERENCES:
                    observed.add(known)
                    continue
                disagreements.append(
                    f"{type(k).__name__}({k.qualifiedName or k.element_id}).{m}: toolkit={kv!r} payload={pv!r}"
                )
    assert compared > 1500, "the model is too small to mean anything"
    assert not disagreements, "NEW findings in the SysML Toolkit, report them:\n  " + "\n  ".join(disagreements)
    # A known difference is gone only where the SysML Toolkit answered the property and agreed;
    # where it refuses the property everywhere, there is nothing to compare.
    healed = (set(EXPORT_DIFFERENCES) & answered) - observed
    assert not healed, (
        "these known differences no longer show; the SysML Toolkit may have fixed them, "
        f"remove them from EXPORT_DIFFERENCES: {sorted(healed)}"
    )


def test_the_owned_side_export_leaves_the_closures_empty(pair):
    from sysml.base import Model

    toolkit, _ = pair
    owned = Model.from_full_json(json.loads(toolkit._backend.full_json(closures=False)))
    sports = owned.resolve("Vehicles::SportsCar")
    assert sports.inheritedFeature == []
    assert [f.declaredName for f in toolkit.resolve("Vehicles::SportsCar").inheritedFeature] == [
        "wheels", "engine", "mass", "fuelPort"]


def test_operations_the_toolkit_answers(pair):
    toolkit, _ = pair
    car = toolkit.resolve("Vehicles::Car")
    sports = toolkit.resolve("Vehicles::SportsCar")
    # The specification defines the derived names as these operations.
    assert car.effectiveName() == car.name == "Car"
    assert car.effectiveShortName() is None
    # Inherited memberships are Membership relationships; memberName on an OwningMembership is
    # its ownedMemberName, which it redefines.
    inherited = sports.inheritedMemberships([], [], False)
    assert all(m.metaclass_name.endswith("Membership") for m in inherited)
    names = sorted(m.memberName for m in inherited)
    assert "wheels" in names and "engine" in names
    # Excluding a namespace's imports (KerML 8.3.3.1.10): Car imports nothing, so nothing changes.
    assert sports.inheritedMemberships([car], [], False) == inherited


def test_the_conformance_and_resolution_operations(pair):
    toolkit, _ = pair
    car = toolkit.resolve("Vehicles::Car")
    sports = toolkit.resolve("Vehicles::SportsCar")
    wheels = toolkit.resolve("Vehicles::Car::wheels")
    assert sports.isCompatibleWith(car)
    # supertypes(False) includes the implied library bases, so it needs the standard library, which
    # this model is read without; test_annex_a.py checks it.
    assert car.resolve("wheels").memberElement == wheels
    assert car.resolveLocal("wheels").memberElement == wheels


def test_operations_refuse_on_payload(pair):
    from sysml.base import NotImplementedInToolkit

    _, payload = pair
    car = payload.resolve("Vehicles::Car")
    with pytest.raises(NotImplementedInToolkit):
        car.effectiveName()


ILL_TYPED = "package P { part def A :> P; part x : P; part def B { part z :>> A; } }"


@pytest.mark.parametrize("backend", ["toolkit", "payload"])
def test_a_reference_to_the_wrong_kind_of_element_is_an_invalid_model(backend):
    """A specialization of a package, a typing by a package, and a redefinition of a definition: on
    both backends the read raises InvalidModel, which names the property."""
    from sysml import InvalidModel
    from sysml.base import Model
    from sysml.toolkit import ToolkitBackend

    be = ToolkitBackend.open(sources={"p.sysml": ILL_TYPED})
    try:
        m = Model(be) if backend == "toolkit" else Model.from_full_json(json.loads(be.full_json()))
        [specialization] = m.resolve("P::A").ownedSubclassification
        [typing] = m.resolve("P::x").ownedTyping
        [redefinition] = m.resolve("P::B::z").ownedRedefinition
        with pytest.raises(InvalidModel, match="superclassifier"):
            specialization.superclassifier
        with pytest.raises(InvalidModel, match="type"):
            typing.type
        with pytest.raises(InvalidModel, match="redefinedFeature"):
            redefinition.redefinedFeature
    finally:
        be.close()
