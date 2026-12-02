"""The edit contract's scripts (edit-examples.toml, `[[script]]`) on the SysML Toolkit backend: several
changes in one edit, among them creating elements, and what follows.

Each script starts from its model as written and runs its steps in one edit. A step's new element is
pending until the commit. After the commit, the reads give what the script says and the elements it lists as
gone are gone (edit_reads); the commit reports the rules the script lists and no others. The scripts' text
lines (`after`, `removed`) document what the SysML Toolkit writes; test_documented_script_text_is_current
checks them, to keep the documentation current, not as the script's verdict. A script that is refused, or not answered, leaves the model unchanged. Skips when the binding library
or the release's standard library is not at hand.
"""

from __future__ import annotations

import json
from collections import Counter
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


def _open(name: str):
    from sysml import Model

    m = EXAMPLES["models"][name]
    text = m["text"]
    return Model.from_toolkit(sources={m.get("file", f"{name}.sysml"): text}, library_dir=str(RELEASE_LIBRARY)), text


def _element(model, new: dict, ref: dict):
    e = model.find(ref["find"]) if "find" in ref else new[ref["new"]]
    assert e is not None, f"no element {ref}"
    if "first" in ref:  # a property, or a path of them: each step its first value (a single value as it is)
        for prop in [ref["first"]] if isinstance(ref["first"], str) else ref["first"]:
            v = getattr(e, prop)
            e = v[0] if isinstance(v, list) else v
    return e


def _data(model, new: dict, v):
    if isinstance(v, dict):
        return _element(model, new, v)
    return v


def _value(model, new: dict, v: dict):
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
                                 _value(model, new, s["value"]), is_default=s.get("isDefault"), is_initial=s.get("isInitial"))
    if do == "remove":
        return edit.remove(_element(model, new, s["on"]), cleanup=CLEANUPS[s["cleanup"]] if "cleanup" in s else None)
    raise ValueError(do)


def _cleanups():
    import sysml

    return {"removeReferrer": sysml.remove_referrer, "removeReferringMember": sysml.remove_referring_member}


CLEANUPS = _cleanups()


def _apply(text: str, edits) -> str:
    data = text.encode("utf-8")
    for e in sorted(edits, key=lambda e: e.start, reverse=True):
        data = data[: e.start] + e.text.encode("utf-8") + data[e.end :]
    return data.decode("utf-8")


@pytest.mark.parametrize("sc", EXAMPLES["scripts"], ids=lambda sc: sc["name"])
def test_edit_script(sc):
    from sysml import NotAnswered, Refused

    from sysml import Gone

    model, text = _open(sc["model"])
    gone = [_element(model, {}, g) for g in sc.get("gone", [])]
    gone_ids = sorted(g.element_id for g in gone)
    removing = [(x, x.element_id) for x in edit_reads.removals(model, sc["steps"], lambda ref: _element(model, {}, ref))]
    edit = model.edit(libraries=sc.get("libraries", "none"))
    new: dict = {}
    for s in sc["steps"]:
        if "refused" in s:
            with pytest.raises(Refused, match=__import__("re").escape(s["refused"])):
                _step(edit, model, new, s)
            edit.abort()
            return
        try:
            e = _step(edit, model, new, s)
        except NotAnswered as x:
            # A backend may answer NotAnswered when the change is staged, not only at the commit.
            assert sc.get("notAnswered") or "note" in sc, f"the backend does not make a step: {x}"
            assert not isinstance(x, Refused), f"the contract allows this; the backend cannot make it: {x}"
            edit.abort()
            return
        if "as" in s:
            new[s["as"]] = e
    if "refused" in sc:
        with pytest.raises(Refused, match=__import__("re").escape(sc["refused"])):
            edit.commit()
        edit.abort()
        assert model.find(sc["model"]) is not None
        return
    if sc.get("notAnswered") or "note" in sc:
        with pytest.raises(NotAnswered) as refusal:
            edit.commit()
        assert not isinstance(refusal.value, Refused), f"the contract allows this; the backend cannot make it: {refusal.value}"
        edit.abort()
        return
    dry = edit.check()
    report = edit.commit()
    assert sorted(dry.removed) == sorted(report.removed), "check reports what commit removes"
    assert set(gone_ids) <= set(report.removed), f"removed: {report.removed}"
    for g in gone:
        with pytest.raises(Gone):
            g.declaredName
    assert sorted(f.rule for f in report.findings) == sorted(sc.get("findings", [])), [f.message for f in report.findings]
    for e in new.values():
        assert e in report.created, f"{e.metaclass_name} is not among the elements the commit created"
    edit_reads.check_removed(report, removing)
    edit_reads.check_memberships(model)
    for r in sc.get("reads", []):
        edit_reads.script_read(model, r, lambda ref: _element(model, new, ref), lambda v: _data(model, new, v))


@pytest.mark.parametrize("sc", [sc for sc in EXAMPLES["scripts"] if "after" in sc and not sc.get("notAnswered")
                                and "note" not in sc and "refused" not in sc], ids=lambda sc: sc["name"])
def test_documented_script_text_is_current(sc):
    """A script's text lines (`after`, `removed`) are what the SysML Toolkit writes: a failure here means the
    documentation is out of date, not that the edit is wrong (test_edit_script decides that)."""
    model, text = _open(sc["model"])
    edit = model.edit(libraries=sc.get("libraries", "none"))
    new: dict = {}
    for s in sc["steps"]:
        e = _step(edit, model, new, s)
        if "as" in s:
            new[s["as"]] = e
    report = edit.commit()
    after = _apply(text, report.text_edits)
    now, was = Counter(after.splitlines()), Counter(text.splitlines())
    added = sorted(ln.strip() for ln in (now - was).elements())
    gone = sorted(ln.strip() for ln in (was - now).elements())
    assert added == sorted(sc["after"]), f"the documentation is out of date: lines added {added}"
    if "removed" in sc:
        assert gone == sorted(sc["removed"]), f"the documentation is out of date: lines gone {gone}"
    else:
        assert len(gone) == len(added), f"the documentation is out of date: lines gone {gone}"
