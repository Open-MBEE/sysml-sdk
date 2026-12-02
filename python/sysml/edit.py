"""Edits: changing a model, the edit contract (edit.toml) in Python.

    with model.edit() as e:
        e.create_value(vehicle, mass, Quantity(1500, kilogram))   # Vehicle's own mass
        e.create_value(car, mass, 1800)                          # car's mass, which car inherits
        e.set(vehicle, "declaredName", "Truck")
    print(e.report.text_edits)

Each change is also a method of the element it is called on, as an extension method would be, and a
property setter is an assignment; without `edit=`, they go into the model's open edit:

    with model.edit():
        car.create_value(mass, 1800)        # or: mass.create_value_in(car, 1800)
        vehicle.declaredName = "Truck"

Creating elements. The metamodel layer creates what an element owns, as the specification stores it:
`new_owned_relationship` on any element, `new_owned_related_element` on a relationship, each with the new
element's properties. The convenience layer creates a member and its membership in one call:

    with model.edit():
        engine = vehicles.create_member(sysml.PartDefinition, declaredName="Engine")
        part = vehicle.create_member(sysml.PartUsage, declaredName="engine")
        part.new_owned_relationship(sysml.FeatureTyping, type=engine)

A new element is pending until the edit commits: changes may name it (set its properties, create in it,
refer to it), and reading it raises `Pending`. After the commit it is the element created; after an abort,
`Gone`. What each metaclass sets and creates is the contract's table (`edit-metamodel.json`).

Removing elements. `remove` takes an element out of the model, with everything it owns and the membership
that declares it. What refers to it goes through a cleanup, a function called as
`cleanup(edit, referrer, property, removed)` for each element that refers to a removed one (deepest first):
it removes the referrer, removes what holds it, or changes it. Without one, a removal of an element that
is referred to is refused at the commit. Two cleanups come with the SDK:

    with model.edit():
        engine.remove(cleanup=sysml.remove_referring_member)   # the members that refer to it go too
        old.remove(cleanup=sysml.remove_referrer)              # the typings and the like go; members stay

An edit collects changes; `check()` reports what committing them would do, `commit()` applies all of
them or none, `abort()` drops them. Used with `with`, the edit commits when the block ends and aborts
when it raises. Reads during an edit see the model as it was before it. One edit is open per model at a
time; a change called on an element without `edit=` while none is open raises `NoOpenEdit`.

Values are data, never text: ``int``, ``float`` or ``decimal.Decimal`` (a real, written exactly as its
text), ``bool``, ``str``, ``None`` (null), a `Quantity` (a number and a unit: an element, or a unit as `find_quantity()` reads it), or an element (a
reference to a feature). After a commit every element held before it is the same element, or raises
`Gone` when the commit removed it.
"""

from __future__ import annotations

import enum
import json
import math
from dataclasses import dataclass, field
from decimal import Decimal
from typing import Any, Optional, Union

from .base import Element, Quantity, ReadOnly, SdkError
from .edit_table import END_ALIASES, ENDS, NEW_OWNED_RELATED_ELEMENT, NEW_OWNED_RELATIONSHIP, SETTABLE

Number = Union[int, float, Decimal]


class NoOpenEdit(SdkError):
    """A change called on an element without `edit=`, while its model has no edit open."""


def settable(metaclass: str, prop: str) -> bool:
    """Whether the metaclass sets the property (edit-metamodel.json): a settable property, or a
    relationship end (by its name, or by the name of an end it redefines)."""
    return (prop in SETTABLE.get(metaclass, ()) or prop in ENDS.get(metaclass, ())
            or prop in END_ALIASES.get(metaclass, {}))


def _metaclass(m: Any, where: str) -> str:
    """A metaclass given as a generated class (sysml.PartUsage) or by its name."""
    if isinstance(m, type) and issubclass(m, Element):
        return m.__name__
    if isinstance(m, str):
        return m
    raise TypeError(f"{where}: a metaclass is a class of sysml (sysml.PartUsage) or its name, not {m!r}")


def edit_for(element: Element, edit: Optional["Edit"], where: str) -> "Edit":
    """The edit a change called on `element` goes into: `edit` if given (an edit of the element's
    model), else the model's open edit."""
    if edit is not None:
        if not isinstance(edit, Edit) or edit._model is not element._model:
            raise TypeError(f"{where}: an edit of this element's model, not {edit!r}")
        return edit
    if not hasattr(element._model._backend, "edit_begin"):
        raise ReadOnly(f"{where}: {type(element._model._backend).__name__}: this backend does not edit")
    open_edit = getattr(element._model, "_open_edit", None)
    if open_edit is None:
        raise NoOpenEdit(f"{where}: no edit is open on the model; open one (with model.edit(): ...) or pass edit=")
    return open_edit


@dataclass(frozen=True)
class TextEdit:
    """A change to a file's text, as an editor applies it: `start` and `end` are UTF-8 byte offsets into
    the file's text before the commit (`start == end` for an insertion)."""

    file: str
    start: int
    end: int
    text: str


@dataclass(frozen=True)
class Finding:
    """A validation rule the changed model breaks that it did not break before: by its specification name
    where it has one (`validateFeatureValueOverriding`)."""

    rule: str
    element: Optional[Element]
    message: str


@dataclass(frozen=True)
class MovedReference:
    """A reference the commit moved to another element: a redefinition that comes to redefine the feature a
    created redefinition puts in its place (references stay on their elements; redefinition is the one
    exception). `new_target` is None from `check` where the commit creates it."""

    referrer: Element
    property: str
    old_target: Element
    new_target: Optional[Element]


@dataclass(frozen=True)
class EditReport:
    """What a commit did (or, from `check`, would do)."""

    text_edits: list[TextEdit]
    created: list[Element]
    removed: list[str]
    findings: list[Finding]
    moved: list[MovedReference] = field(default_factory=list)


def _real_text(text: str) -> str:
    # A real literal: a whole number gets a fraction, so that it is written as a real.
    return text if any(c in text for c in ".eE") else text + ".0"


def _number(n: Any, where: str) -> dict:
    if isinstance(n, bool):
        raise TypeError(f"{where}: a Boolean is not a number")
    if isinstance(n, int):
        return {"integer": str(n)}
    if isinstance(n, float):
        if not math.isfinite(n):
            raise ValueError(f"{where}: {n} has no literal")
        return {"real": _real_text(repr(n))}
    if isinstance(n, Decimal):
        if not n.is_finite():
            raise ValueError(f"{where}: {n} has no literal")
        return {"real": _real_text(str(n))}
    raise TypeError(f"{where}: a number is an int, a float or a Decimal, not {type(n).__name__}")


def _value(v: Any) -> dict:
    """A value as the binding library takes it: JSON, elements by handle."""
    if v is None:
        return {"null": True}
    if isinstance(v, bool):
        return {"boolean": v}
    if isinstance(v, (int, float, Decimal)):
        return _number(v, "create_value")
    if isinstance(v, str):
        return {"string": v}
    if isinstance(v, Quantity) and v.unit is None:
        return _number(v.number, "create_value: Quantity")
    if isinstance(v, Quantity):
        return {"quantity": {"number": _number(v.number, "create_value: Quantity"), "unit": v.unit.backend_handle}}
    if isinstance(v, Element):
        return {"reference": v.backend_handle}
    raise TypeError(f"create_value: not a value: {v!r} (a number, a bool, a str, None, a Quantity or an element)")


def remove_referrer(edit: "Edit", referrer: Element, prop: str, removed: Element) -> None:
    """A cleanup: remove the referring element (the typing, the specialization, the redefinition, the
    import), with this same cleanup; the declaration around it stays (`part car : Vehicle` becomes `part car`)."""
    edit.remove(referrer, cleanup=remove_referrer)


def referring_member(e: Element) -> Element:
    """The member declaration that holds `e`: from `e` upward (through the relationships that own it), the
    nearest that is an import, or a membership that owns nothing (an alias), owned by a namespace other than an
    expression; or that is not an expression and is owned through an owning membership other than a feature
    value or a parameter membership (a feature, a definition, a comment, a dependency, a specialization declared
    on its own; not a feature chain a relationship owns, and not an end of a connector, which its connector
    declares). edit.toml: referringMember."""
    from . import classes

    def kind(x: Optional[Element], name: str) -> bool:
        return x is not None and isinstance(x, getattr(classes, name))

    x: Optional[Element] = e
    while x is not None:
        owner = x.owningRelatedElement if kind(x, "Relationship") else None
        if (kind(x, "Import") or (kind(x, "Membership") and not kind(x, "OwningMembership"))) and kind(owner, "Namespace") and not kind(owner, "Expression"):
            return x
        rel = x.owningRelationship
        connector_end = kind(rel, "EndFeatureMembership") and kind(rel.owningRelatedElement, "Connector")
        if not kind(x, "Expression") and kind(rel, "OwningMembership") and not kind(rel, "FeatureValue") \
                and not kind(rel, "ParameterMembership") and not connector_end:
            return x
        x = owner if owner is not None else rel
    raise SdkError(f"remove: no member declaration holds {e!r}")


def remove_referring_member(edit: "Edit", referrer: Element, prop: str, removed: Element) -> None:
    """A cleanup: remove the member declaration that holds the reference (the feature typed by the removed
    element, the definition that specializes it, the member whose value refers to it, the import), with this
    same cleanup."""
    edit.remove(referring_member(referrer), cleanup=remove_referring_member)


class Edit:
    """An open edit on a model (`Model.edit()`)."""

    def __init__(self, model, libraries=None):
        from .base import Libraries

        backend = model._backend
        if not hasattr(backend, "edit_begin"):
            raise ReadOnly(f"{type(backend).__name__}: this backend does not edit")
        self._model = model
        self._backend = backend
        self._open = True
        self.report: Optional[EditReport] = None
        # The elements the edit removes (with what they own), so that a cleanup is not called for a
        # reference from one of them and a removal inside one is not staged again.
        self._removing: set = set()
        self.libraries = Libraries(libraries or Libraries.NONE)
        backend.edit_begin(self.libraries.value)
        model._open_edit = self

    def _close(self) -> None:
        self._open = False
        if getattr(self._model, "_open_edit", None) is self:
            self._model._open_edit = None

    def _require_open(self) -> None:
        if not self._open:
            raise SdkError("the edit is closed (committed or aborted)")

    def _element(self, e: Element, where: str) -> Any:
        if not isinstance(e, Element) or e._model is not self._model:
            raise TypeError(f"{where}: an element of this model, not {e!r}")
        return e.backend_handle

    def create_value(self, ctx: Element, feature: Element, value: Any, *, is_default: Optional[bool] = None,
                  is_initial: Optional[bool] = None) -> None:
        """Give `feature` its value in `ctx`, replacing the one there; only the value clause changes.
        `ctx` the feature's owner: the feature's own value. `ctx` a definition or usage that has the
        feature (owned or inherited): `ctx`'s member that redefines the feature takes the value, or a new
        one is added (`attribute :>> mass = 1800;`). Omit `is_default` and `is_initial` to keep the kind of
        the value replaced (bound for a new value)."""
        self._require_open()
        c = self._element(ctx, "create_value")
        h = self._element(feature, "create_value")
        self._backend.edit_create_value(h, json.dumps(_value(value)), is_default, is_initial, c)

    def clear_value(self, ctx: Element, feature: Element) -> None:
        """Remove `feature`'s value in `ctx` (its own value when `ctx` is its owner); nothing, where it
        has none. A member of `ctx` that held it stays, as a redefinition without a value."""
        self._require_open()
        c = self._element(ctx, "clear_value")
        self._backend.edit_clear_value(self._element(feature, "clear_value"), c)

    def _data(self, value: Any, where: str) -> Any:
        """A property's value as the binding library takes it: JSON, an element as {"@id": handle}."""
        if isinstance(value, Element):
            return {"@id": self._element(value, where)}
        if isinstance(value, enum.Enum):
            return value.value
        if isinstance(value, Decimal):
            return str(value)
        if isinstance(value, (list, tuple)):
            return [self._data(v, where) for v in value]
        if value is None or isinstance(value, (bool, int, float, str)):
            return value
        raise TypeError(f"{where}: not a property value: {value!r}")

    def set(self, element: Element, prop: str, value: Any) -> None:
        """Set a property of `element` (the contract's setters): what assigning it within an edit does,
        `element.declaredName = "Truck"`, `typing.type = engine`. A settable property takes a string, a
        Boolean, a number or an enumeration literal's name; an end takes an element, which may be one the
        edit creates. On an element of the model, renaming makes the references to it follow."""
        self._require_open()
        mc = element.metaclass_name if isinstance(element, Element) else type(element).__name__
        if not settable(mc, prop):
            raise AttributeError(f"{mc}.{prop} is not set through an edit (edit-metamodel.json)")
        self._backend.edit_set(self._element(element, "set"), prop, json.dumps(self._data(value, f"set {prop}")))

    def _new(self, owner: Element, containment: str, metaclass: Any, properties: dict, where: str) -> Element:
        self._require_open()
        mc = _metaclass(metaclass, where)
        h = self._element(owner, where)
        props = {k: self._data(v, f"{where} {k}") for k, v in properties.items()}
        return self._model.element(self._backend.edit_new_owned(h, containment, mc, json.dumps(props)))

    def new_owned_relationship(self, owner: Element, metaclass: Any, **properties: Any) -> Element:
        """Create a relationship `owner` owns (its new last ownedRelationship): a concrete relationship
        metaclass (a membership, a typing, a specialization, an import), with these properties and ends.
        Pending until the commit; a structure the edit leaves incomplete (a membership without its member)
        is refused at the commit."""
        mc = _metaclass(metaclass, "new_owned_relationship")
        if mc not in NEW_OWNED_RELATIONSHIP:
            raise TypeError(f"new_owned_relationship: {mc} is not a concrete relationship metaclass")
        return self._new(owner, "ownedRelationship", mc, properties, "new_owned_relationship")

    def new_owned_related_element(self, owner: Element, metaclass: Any, **properties: Any) -> Element:
        """Create an element the relationship `owner` owns (its new last ownedRelatedElement): the
        member of a membership, the value of a feature value. Pending until the commit."""
        mc = _metaclass(metaclass, "new_owned_related_element")
        if mc not in NEW_OWNED_RELATED_ELEMENT:
            raise TypeError(f"new_owned_related_element: {mc} is not a concrete metaclass")
        return self._new(owner, "ownedRelatedElement", mc, properties, "new_owned_related_element")

    def create_member(self, ns: Element, metaclass: Any, *, membership: Any = None, visibility: Any = None,
                      **properties: Any) -> Element:
        """Create a member of the namespace `ns`, with these properties: a membership `ns` owns and the
        member in it (new_owned_relationship, then new_owned_related_element). `membership` omitted: the one
        the textual notation gives, a FeatureMembership for a feature in a type, else an OwningMembership.
        `visibility`: the membership's (omitted, the notation's default). Returns the member, pending until
        the commit; when the member is refused, the membership is taken back."""
        from .classes import REGISTRY

        mc = _metaclass(metaclass, "create_member")
        if membership is None:
            feature = issubclass(REGISTRY.get(mc, Element), REGISTRY["Feature"])
            membership = "FeatureMembership" if feature and isinstance(ns, REGISTRY["Type"]) else "OwningMembership"
        props = {} if visibility is None else {"visibility": visibility}
        m = self.new_owned_relationship(ns, membership, **props)
        try:
            return self.new_owned_related_element(m, mc, **properties)
        except BaseException:
            self._backend.edit_discard(m.backend_handle)
            raise

    def remove(self, element: Element, cleanup: Optional[Any] = None) -> None:
        """Remove `element`, with everything it owns and the membership that declares it. For each element
        that refers to a removed one and stays, `cleanup(edit, referrer, property, removed)` is called first
        (for the references to what `element` owns, deepest first, then for those to `element`); it changes
        the edit as it wants (`remove_referrer`, `remove_referring_member`, or code of its own). Without a
        cleanup, a reference left to a removed element refuses the commit. A removal inside an element the
        edit already removes changes nothing."""
        self._require_open()
        h = self._element(element, "remove")
        if element in self._removing:
            return
        from .base import Pending

        try:
            gone = self._removed_with(element)
        except Pending:
            # An element the edit creates: the backend refuses it (take it back with discard).
            self._backend.edit_remove(h)
            raise
        self._removing.update(gone)
        if cleanup is not None:
            for x in reversed(gone):
                for ref, prop in self._backend.references_to(x.backend_handle):
                    referrer = self._model.element(ref)
                    if referrer not in self._removing:
                        cleanup(self, referrer, prop, x)
        self._backend.edit_remove(h)

    def _removed_with(self, element: Element) -> list[Element]:
        """What removing `element` removes, parents before children: the element, what it owns (not the
        relationships the backend implies), and its owning relationship when that owns only it."""
        out = [element]
        i = 0
        while i < len(out):
            x = out[i]
            for r in getattr(x, "ownedRelationship", None) or []:
                if not getattr(r, "isImplied", False) and r not in out:
                    out.append(r)
            for c in getattr(x, "ownedRelatedElement", None) or []:
                if c not in out:
                    out.append(c)
            i += 1
        owning = getattr(element, "owningRelationship", None)
        if owning is not None and len(list(owning.ownedRelatedElement or [])) == 1:
            out.insert(0, owning)
        return out

    def _report(self, raw: str) -> EditReport:
        r = json.loads(raw)
        m = self._model
        return EditReport(
            text_edits=[TextEdit(t["file"], t["start"], t["end"], t["text"]) for t in r["textEdits"]],
            created=[m.element(h) for h in r["created"]],
            removed=list(r["removed"]),
            findings=[Finding(f["rule"], None if f.get("element") is None else m.element(f["element"]), f["message"])
                      for f in r["findings"]],
            moved=[MovedReference(m.element(x["referrer"]), x["property"], m.element(x["oldTarget"]),
                                  None if x.get("newTarget") is None else m.element(x["newTarget"]))
                   for x in r.get("moved", [])],
        )

    def check(self) -> EditReport:
        """What committing would do, without changing the model; the edit stays open."""
        self._require_open()
        return self._report(self._backend.edit_check())

    def commit(self) -> EditReport:
        """Apply every change, or none: on a refusal the model is unchanged and the edit stays open."""
        self._require_open()
        self.report = self._report(self._backend.edit_commit())
        self._close()
        return self.report

    def abort(self) -> None:
        """Drop the changes and close the edit."""
        if self._open:
            self._backend.edit_abort()
            self._close()

    def __enter__(self) -> "Edit":
        return self

    def __exit__(self, exc_type, exc, tb) -> None:
        if exc_type is not None:
            self.abort()
        elif self._open:
            # The block is over: a refused commit closes the edit too, and the refusal propagates.
            try:
                self.commit()
            except BaseException:
                self.abort()
                raise
