"""The edit contract's metamodel layer (edit.toml: set, newOwnedRelationship, newOwnedRelatedElement) and
createMember, on the SysML Toolkit backend.

A factory's element is pending until the commit: its metaclass is known, every read raises Pending, and
changes may name it. At the commit it becomes the element created (the same handle, the same object);
after an abort it is gone. A structure the edit leaves incomplete is refused at the commit, and the edit
stays open. Skips when the binding library or the release's standard library is not at hand.
"""

from __future__ import annotations

from pathlib import Path

import pytest
from conftest import toolkit_library

ROOT = Path(__file__).resolve().parents[2]
RELEASE_LIBRARY = ROOT.parent / "sysml-toolkit" / "spec-refs" / "SysML-v2-Release" / "sysml.library"

pytestmark = [
    pytest.mark.skipif(toolkit_library() is None, reason="binding library not built (abi/)"),
    pytest.mark.skipif(not RELEASE_LIBRARY.is_dir(), reason="sysml-toolkit checkout with spec-refs/SysML-v2-Release not beside this repository"),
]

TEXT = """package Vehicles {
    part def Vehicle {
        attribute mass;
        doc /* A vehicle. */
    }
    part def OldEngine;
    part def Motor;
    part car : Vehicle {
        part engine : OldEngine;
    }
}
"""


def _open(text: str = TEXT, name: str = "Vehicles.sysml"):
    from sysml import Model

    return Model.from_toolkit(sources={name: text}, library_dir=str(RELEASE_LIBRARY))


def _members(ns) -> int:
    return len(list(ns.ownedMember or []))


def test_a_definition_created_in_a_package():
    import sysml

    model = _open()
    pkg = model.find("Vehicles")
    n = _members(pkg)
    with model.edit() as edit:
        engine = pkg.create_member(sysml.PartDefinition, declaredName="Engine", isAbstract=True)
        assert isinstance(engine, sysml.PartDefinition) and engine.metaclass_name == "PartDefinition"
        with pytest.raises(sysml.Pending):
            engine.declaredName
    assert engine in edit.report.created
    assert engine.owningNamespace == pkg and _members(pkg) == n + 1
    assert (engine.declaredName, engine.isAbstract, engine.qualifiedName) == ("Engine", True, "Vehicles::Engine")
    assert type(engine.owningMembership).__name__ == "OwningMembership"
    assert model.find("Vehicles::Engine") == engine


def test_a_typed_feature_refers_to_a_new_definition():
    import sysml

    model = _open()
    pkg, vehicle = model.find("Vehicles"), model.find("Vehicles::Vehicle")
    with model.edit() as edit:
        engine = pkg.create_member(sysml.PartDefinition, declaredName="Engine")
        part = vehicle.create_member(sysml.PartUsage, declaredName="engine")
        typing = part.new_owned_relationship(sysml.FeatureTyping, type=engine)
    assert engine.metaclass_name == "PartDefinition" and engine.declaredName == "Engine" and not engine.isAbstract
    assert engine.owningNamespace == pkg and part.owningNamespace == vehicle and part.declaredName == "engine"
    assert engine in edit.report.created and part in edit.report.created
    assert type(part.owningMembership).__name__ == "FeatureMembership"  # a feature in a type
    assert part.type == [engine] and typing.type == engine and typing.typedFeature == part
    # car's own engine does not redefine the inherited one: the specification's rule says so.
    assert [f.rule for f in edit.report.findings] == ["validateNamespaceDistinguishibility"]


def test_values_of_new_features():
    import sysml

    model = _open()
    vehicle = model.find("Vehicles::Vehicle")
    with model.edit() as edit:
        wheels = vehicle.create_member(sysml.AttributeUsage, declaredName="wheels")
        wheels.create_value_in(vehicle, 4)
        doors = vehicle.create_member(sysml.AttributeUsage, declaredName="doors")
        value = doors.new_owned_relationship(sysml.FeatureValue, isDefault=True)
        value.new_owned_related_element(sysml.LiteralInteger, value=5)
    assert wheels.owningNamespace == vehicle and doors.owningNamespace == vehicle
    assert wheels.find_value().value == 4 and doors.find_value().value == 5
    assert [(r.isDefault, r.isInitial) for r in wheels.ownedRelationship if isinstance(r, sysml.FeatureValue)] == [(False, False)]
    assert [(r.isDefault, r.isInitial) for r in doors.ownedRelationship if isinstance(r, sysml.FeatureValue)] == [(True, False)]


def test_a_value_on_a_feature_of_the_model():
    import sysml

    model = _open()
    mass = model.find("Vehicles::Vehicle::mass")
    with model.edit() as edit:
        value = mass.new_owned_relationship(sysml.FeatureValue)
        value.new_owned_related_element(sysml.LiteralRational, value=1500.5)
    assert mass.find_value().find_literal() == 1500.5
    assert [r.isDefault for r in mass.ownedRelationship if isinstance(r, sysml.FeatureValue)] == [False]


def test_an_end_of_an_existing_relationship_is_respelled():
    import sysml

    model = _open()
    engine = model.find("Vehicles::car::engine")
    typing = engine.ownedTyping[0]
    motor = model.find("Vehicles::Motor")
    with model.edit() as edit:
        typing.type = motor
    assert engine.type == [motor] and typing.type == motor and engine.declaredName == "engine"
    # `general` is the typing's `type` (it redefines it): setting either sets the same end.
    old = model.find("Vehicles::OldEngine")
    with model.edit():
        typing.general = old
    assert typing.type == old


def test_an_end_retargeted_to_a_new_element():
    import sysml

    model = _open()
    pkg = model.find("Vehicles")
    engine = model.find("Vehicles::car::engine")
    with model.edit() as edit:
        new = pkg.create_member(sysml.PartDefinition, declaredName="NewEngine")
        engine.ownedTyping[0].type = new
    assert new.declaredName == "NewEngine" and new.owningNamespace == pkg and new in edit.report.created
    assert engine.type == [new]


def test_documentation_created_and_a_body_set():
    import sysml

    model = _open()
    motor = model.find("Vehicles::Motor")
    with model.edit() as edit:
        doc = motor.create_member(sysml.Documentation, body="Turns energy into motion.")
    assert motor.documentation == [doc] and doc.body == "Turns energy into motion."
    # The SysML Toolkit writes a body it sets as `/* body */`, which reads back with a space after it.
    doc = model.find("Vehicles::Vehicle").documentation[0]
    edit = model.edit()
    doc.body = "A thing that moves."
    with pytest.raises(sysml.NotAnswered, match="reads back"):
        edit.commit()
    edit.abort()


def test_aliases_and_imports():
    import sysml

    model = _open()
    pkg, motor = model.find("Vehicles"), model.find("Vehicles::Motor")
    with model.edit() as edit:
        pkg.new_owned_relationship(sysml.Membership, memberName="Drive", memberElement=motor)
        user = pkg.create_member(sysml.Package, declaredName="Users")
        user.new_owned_relationship(sysml.NamespaceImport, importedNamespace=pkg, visibility="private")
    [alias] = [m for m in pkg.ownedMembership if m.metaclass_name == "Membership"]
    assert alias.memberName == "Drive" and alias.memberElement == motor
    assert user.owningNamespace == pkg and user.declaredName == "Users"
    [imp] = user.ownedImport
    assert imp.metaclass_name == "NamespaceImport" and imp.importedNamespace == pkg and getattr(imp.visibility, "value", imp.visibility) == "private"
    assert model.find("Vehicles::Drive") == motor


def test_an_abort_leaves_new_elements_gone():
    import sysml

    model = _open()
    pkg = model.find("Vehicles")
    edit = model.edit()
    nope = pkg.create_member(sysml.PartDefinition, declaredName="Nope")
    edit.abort()
    with pytest.raises(sysml.Gone):
        nope.declaredName
    assert model.find("Vehicles::Nope") is None


def test_check_reports_and_leaves_elements_pending():
    import sysml

    model = _open()
    pkg = model.find("Vehicles")
    with model.edit() as edit:
        engine = pkg.create_member(sysml.PartDefinition, declaredName="Engine")
        report = edit.check()
        assert report.created == [] and report.removed == [] and report.findings == []
        assert model.find("Vehicles::Engine") is None, "check changes nothing"
        with pytest.raises(sysml.Pending):
            engine.declaredName
    assert engine.declaredName == "Engine" and engine in edit.report.created and engine.owningNamespace == pkg


def test_an_incomplete_structure_is_refused_at_the_commit():
    import sysml

    model = _open()
    pkg = model.find("Vehicles")
    edit = model.edit()
    pkg.new_owned_relationship(sysml.OwningMembership)
    with pytest.raises(sysml.Refused, match="ownedMemberElement"):
        edit.commit()
    edit.abort()
    # A typing without its type.
    vehicle = model.find("Vehicles::Vehicle")
    edit = model.edit()
    part = vehicle.create_member(sysml.PartUsage, declaredName="p")
    part.new_owned_relationship(sysml.FeatureTyping)
    with pytest.raises(sysml.Refused, match=r"FeatureTyping::type \[1\]"):
        edit.commit()
    with pytest.raises(sysml.Pending):  # a refused commit leaves the edit open, its elements pending
        part.declaredName
    edit.abort()


def test_what_the_contract_refuses_when_collected():
    import sysml

    model = _open()
    pkg, vehicle = model.find("Vehicles"), model.find("Vehicles::Vehicle")
    with model.edit() as edit:
        with pytest.raises(TypeError, match="concrete relationship"):
            pkg.new_owned_relationship(sysml.PartDefinition)
        with pytest.raises(AttributeError):  # only a relationship owns related elements
            vehicle.new_owned_related_element
        with pytest.raises(AttributeError, match="not set through an edit"):
            edit.set(vehicle, "elementId", "x")
        # A property of the wrong type takes the new member back, with its membership.
        with pytest.raises(TypeError, match="isAbstract is a Boolean"):
            pkg.create_member(sysml.PartDefinition, declaredName="Bad", isAbstract="yes")
        # The member refused took its membership back: the edit checks (an incomplete membership is refused).
        assert edit.check().findings == []
        part = vehicle.create_member(sysml.PartUsage, declaredName="p")
        with pytest.raises(sysml.Refused, match="Type, not a Package"):
            part.new_owned_relationship(sysml.FeatureTyping, type=pkg)
        edit.abort()


def test_what_the_notation_does_not_write_is_not_answered():
    import sysml

    model = _open()
    pkg, vehicle = model.find("Vehicles"), model.find("Vehicles::Vehicle")
    cases = [
        # A KerML metaclass in a SysML file.
        lambda: pkg.create_member(sysml.Class, declaredName="C"),
        # A feature of a definition through an OwningMembership.
        lambda: vehicle.create_member(sysml.PartUsage, membership=sysml.OwningMembership, declaredName="p"),
        # A name on an owned typing.
        lambda: vehicle.create_member(sysml.PartUsage, declaredName="q").new_owned_relationship(
            sysml.FeatureTyping, declaredName="t", type=model.find("Vehicles::Motor")),
    ]
    for case in cases:
        edit = model.edit()
        case()
        with pytest.raises(sysml.NotAnswered):
            edit.commit()
        edit.abort()


def test_a_reference_to_an_unnamed_new_element_is_not_answered():
    # The contract allows it; the SysML Toolkit writes text, which names what it refers to.
    import sysml

    model = _open()
    pkg, vehicle = model.find("Vehicles"), model.find("Vehicles::Vehicle")
    edit = model.edit()
    anon = pkg.create_member(sysml.PartDefinition)
    vehicle.create_member(sysml.PartUsage, declaredName="p").new_owned_relationship(sysml.FeatureTyping, type=anon)
    with pytest.raises(sysml.NotAnswered, match="without a declaredName") as e:
        edit.commit()
    assert not isinstance(e.value, sysml.Refused)
    edit.abort()


def test_a_feature_membership_belongs_in_a_type():
    import sysml

    model = _open()
    pkg = model.find("Vehicles")
    edit = model.edit()
    pkg.create_member(sysml.PartUsage, membership=sysml.FeatureMembership, declaredName="p")
    with pytest.raises(sysml.Refused, match="owningType"):
        edit.commit()
    edit.abort()


@pytest.mark.xfail(raises=__import__("sysml").NotAnswered, strict=True,
                   reason="the SysML Toolkit parses inserted member text as SysML in a KerML file")
def test_kerml_elements_in_a_kerml_file():
    import sysml

    text = "package P {\n    classifier A;\n}\n"
    model = _open(text, "P.kerml")
    p, a = model.find("P"), model.find("P::A")
    with model.edit() as edit:
        b = p.create_member(sysml.Class, declaredName="B")
        b.new_owned_relationship(sysml.Subclassification, superclassifier=a)
        f = b.create_member(sysml.Feature, declaredName="f", isComposite=True)
        f.new_owned_relationship(sysml.FeatureTyping, type=a)
    assert b.owningNamespace == p and f.owningNamespace == b
    assert f.isComposite is True and f.type == [a] and b.ownedSubclassification[0].superclassifier == a


QUANTITIES = """package Q {
    private import SI::*;
    part def Source { attribute mass = 1500 [kg]; attribute ratio = 0.5; attribute speed = 3 [m/s]; }
    part def Target { attribute mass; attribute ratio; attribute speed; }
}
"""


def test_a_quantity_read_with_find_quantity_is_written_back():
    """What find_quantity() reads, create_value() writes: a unit read as written (a reference to a unit)
    writes the unit it refers to, a unit written as an expression of units is written again, and a number
    without a unit writes the number alone."""
    model = _open(QUANTITIES, "Q.sysml")
    source, target = model.find("Q::Source"), model.find("Q::Target")
    mass, ratio, speed = (source.find_feature(n).find_value().find_quantity() for n in ("mass", "ratio", "speed"))
    with model.edit() as edit:
        for name, q in (("mass", mass), ("ratio", ratio), ("speed", speed)):
            target.create_value(target.find_feature(name), q)
    target = model.find("Q::Target")
    after = {n: target.find_feature(n).find_value().find_quantity() for n in ("mass", "ratio", "speed")}
    assert after["mass"].number == 1500 and after["mass"].unit.referent == mass.unit.referent
    assert after["ratio"].number == 0.5 and after["ratio"].unit is None
    s = after["speed"]
    assert s.number == 3 and s.unit.metaclass_name == "OperatorExpression" and s.unit.operator == "/"
    assert [a.referent for a in s.unit.argument] == [a.referent for a in speed.unit.argument]
