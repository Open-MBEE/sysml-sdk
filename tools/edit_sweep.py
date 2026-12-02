"""Set every property the edit layer sets, on an element of every concrete metaclass, on one backend, and
sort the cases: applied (read back equal), refused by the contract (Refused), not answered by the backend
(NotAnswered, with its reason), wrong (read back different), failed (any other exception).

Usage: python tools/edit_sweep.py --backend toolkit|pilot --out sweep.json [--library DIR] [--only REGEX]
                                  [--limit N] [--list] [--hours H] [--fresh]

A run can stop and go on: each finished case is written to `<out>.partial` as it finishes, and running the same
command again goes on where it stopped (after Ctrl+C, a closed terminal, or --hours). --fresh starts over.

The cases come from edit-metamodel.json and are run on the fixture in data/edit-suite (an element of every
concrete metaclass a textual notation writes), each on a model opened afresh:

- every settable property: every enumeration literal, both Boolean values, one string (one that fits the
  property: a name, a locale, an operator), one integer, one real; no value, where the property may have
  none; for a list (aliasIds), no, one and several values;
- every relationship end: an element of every concrete metaclass the end's type allows.

Coverage is counted by the levels of the interchange test suite of the SysML v2 conformance tests (CLASS,
VALUE, CARDINALITY, TARGET, without its extreme values): a case counts when it runs, whatever its outcome.
A metaclass no textual notation writes (AnnotatingElement, LiteralExpression) has no element in the
fixture: its cases are listed as such. With --list, the cases and the coverage are printed, nothing runs.
The SysML Toolkit needs the binding library (SYSMLV2_ABI) and a release library (--library, by default the
one beside this repository). Not part of the tests: run it by hand.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
import time
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from decimal import Decimal
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "python"))

from sysml import Model, NotAnswered, Refused  # noqa: E402

RELEASE_LIBRARY = ROOT.parent / "sysml-toolkit" / "spec-refs" / "SysML-v2-Release" / "sysml.library"
FIXTURE = ROOT / "data" / "edit-suite"
EDIT = json.loads((ROOT / "edit-metamodel.json").read_text(encoding="utf-8"))
META = json.loads((ROOT / "metamodel.json").read_text(encoding="utf-8"))["classes"]
CONCRETE = sorted(c for c in EDIT["classes"] if not META[c]["abstract"])

# The strings a property takes: one that fits it (an operator of the same arity, a locale).
STRINGS = {
    "declaredName": "edited",
    "declaredShortName": "ed",
    "memberName": "edited",
    "memberShortName": "ed",
    "reqId": "R9",
    "body": "edited text",
    "language": "natural",
    "locale": "en_US",
    "operator": None,  # by the expression's operator, below
}
OTHER_OPERATOR = {"+": "-", "-": "+", "*": "/", "/": "*", ">": "<", "<": ">", ">=": "<=", "<=": ">=",
                  "==": "!=", "!=": "==", "and": "or", "or": "and"}


def ancestors(c: str) -> set[str]:
    out, todo = set(), [c]
    while todo:
        for b in META[todo.pop()]["bases"]:
            if b not in out:
                out.add(b)
                todo.append(b)
    return out


def conforming(t: str) -> list[str]:
    """The concrete metaclasses of type t."""
    return [c for c in CONCRETE if c == t or t in ancestors(c)]


def spec_refs() -> Path:
    """The folder with the specification's KerML.xmi and SysML.xmi: SYSML_SPEC_REFS, else the spec-refs of the
    toolkit checkout beside this repository. Stops when neither has them (a release before the XMI was vendored)."""
    import os

    for refs in (os.environ.get("SYSML_SPEC_REFS"), ROOT.parent / "sysml-toolkit" / "spec-refs"):
        if refs and all((Path(refs) / f).is_file() for f in ("KerML.xmi", "SysML.xmi")):
            return Path(refs)
    raise SystemExit("KerML.xmi and SysML.xmi not found: set SYSML_SPEC_REFS to a folder that has them "
                     "(the SysML Toolkit's spec-refs on its develop branch)")


def lower_bounds() -> dict[tuple[str, str], int]:
    """(declaring metaclass, property) -> lower bound, from the specification's XMI (spec_refs); a property it
    does not list counts as required."""
    out: dict[tuple[str, str], int] = {}
    refs = spec_refs()
    for f in ("KerML.xmi", "SysML.xmi"):
        for cls in ET.parse(refs / f).getroot().iter("packagedElement"):
            if next((v for k, v in cls.attrib.items() if k.endswith("}type")), None) != "uml:Class":
                continue
            for a in cls.findall("ownedAttribute"):
                lo = a.find("lowerValue")
                out[(cls.get("name"), a.get("name"))] = int(lo.get("value", "0")) if lo is not None else 1
    return out


def declaring(mc: str, prop: str) -> list[str]:
    rows = [r for r in EDIT["settable"] + EDIT["ends"] if r["property"] == prop]
    return [o for r in rows for o in r["on"] if o == mc or o in ancestors(mc)]


def cases() -> list[dict]:
    """Every case: {id, metaclass, property, level tags, value spec}."""
    lows = lower_bounds()
    out = []
    for mc in CONCRETE:
        entry = EDIT["classes"][mc]
        for p in entry["settable"]:
            t = entry["types"][p]
            low = min((lows.get((d, p), 1) for d in declaring(mc, p)), default=1)
            base = {"metaclass": mc, "property": p, "type": t}
            if p == "aliasIds":
                for n, label in ((0, "none"), (1, "one"), (2, "several")):
                    out.append({**base, "value": {"list": n}, "label": label, "levels": ["CARDINALITY"]})
                continue
            if t in EDIT["enums"]:
                for lit in EDIT["enums"][t]:
                    out.append({**base, "value": {"literal": lit}, "label": lit, "levels": ["VALUE"]})
            elif t == "Boolean":
                for b in (True, False):
                    out.append({**base, "value": {"boolean": b}, "label": str(b).lower(), "levels": ["VALUE"]})
            elif t == "Integer":
                out.append({**base, "value": {"integer": 7}, "label": "7", "levels": ["VALUE"]})
            elif t == "Real":
                out.append({**base, "value": {"real": "2.5"}, "label": "2.5", "levels": ["VALUE"]})
            else:
                out.append({**base, "value": {"string": STRINGS.get(p, "edited")}, "label": "string",
                            "levels": ["VALUE"]})
            if low == 0:
                out.append({**base, "value": {"none": True}, "label": "none", "levels": ["CARDINALITY"]})
        for p in entry["ends"]:
            if p in entry["endAliases"]:
                continue
            t = entry["types"][p]
            for x in conforming(t):
                out.append({"metaclass": mc, "property": p, "type": t, "value": {"element": x}, "label": x,
                            "levels": ["TARGET"]})
    for c in out:
        c["id"] = f"{c['metaclass']}.{c['property']}={c['label']}"
    return out


def coverage(all_cases: list[dict], ran: set[str], unwritable: set[str]) -> dict:
    """Per level: the items, those a case reached, those no textual notation can reach."""
    items: dict[str, dict[str, str]] = defaultdict(dict)  # level -> item -> status
    for c in all_cases:
        status = "reached" if c["id"] in ran else "open"
        if c["metaclass"] in unwritable or c["value"].get("element") in unwritable:
            status = "no textual form"
        keys = {"CLASS": f"{c['metaclass']}.{c['property']}"}
        for lv in c["levels"]:
            keys[lv] = c["id"]
        for lv, k in keys.items():
            prev = items[lv].get(k)
            if prev != "reached":
                items[lv][k] = status if prev is None or status == "reached" else prev
    return {lv: dict(Counter(v.values())) | {"items": len(v)} for lv, v in items.items()}


def fixture_sources() -> dict[str, str]:
    return {f.name: f.read_text(encoding="utf-8") for f in sorted(FIXTURE.iterdir()) if f.suffix in (".sysml", ".kerml")}


# One Pilot engine for the whole run: each case unloads the model before it and reads the fixture again, and the
# engine keeps the standard library loaded (a new engine per case loads it each time, about half a minute).
_PILOT = None


def open_model(backend: str, library: str) -> Model:
    """The fixture, opened afresh: a new SysML Toolkit session, or the run's Pilot engine with the model read again."""
    global _PILOT
    if backend == "toolkit":
        return Model.from_toolkit(sources=fixture_sources(), library_dir=library)
    if backend == "pilot":
        from sysml.pilot import PilotBackend

        if _PILOT is not None and _PILOT._t is not None:
            try:
                _PILOT._ask("unload")
                _PILOT._open((), fixture_sources(), True, None)
                return Model(_PILOT)
            except Exception:  # noqa: BLE001 - a broken engine is replaced, not reused
                _PILOT.close()
        _PILOT = PilotBackend.open(sources=fixture_sources(), transport="process", heap="2g")
        return Model(_PILOT)
    raise SystemExit(f"unknown backend {backend!r}: toolkit or pilot")


def release(model: Model) -> None:
    """Done with a case's model: a SysML Toolkit session is closed; the run's Pilot engine stays, for the next case."""
    if model._backend is _PILOT:
        return
    close = getattr(model._backend, "close", None)
    if close:
        close()


def up(x):
    """What contains the element: a relationship's owning related element, else the element's owner."""
    return getattr(x, "owningRelatedElement", None) or x.owner


def implied(e) -> bool:
    """Whether the element is, or is inside, a relationship the backend implies (not in the text)."""
    x = e
    while x is not None:
        if getattr(x, "isImplied", False):
            return True
        r = x.owningRelationship
        if r is not None and getattr(r, "isImplied", False):
            return True
        x = up(x)
    return False


def in_spare(e) -> bool:
    x = up(e)
    while x is not None:
        if x.metaclass_name in ("Package", "LibraryPackage") and getattr(x, "declaredName", None) == "Spare":
            return True
        x = up(x)
    return False


def index(model: Model) -> tuple[dict[str, int], dict[str, int]]:
    """Metaclass -> the position (in model.all()) of the element a case changes: the last of the metaclass the
    fixture writes, one in a package named Spare (nothing refers there) before any other; and metaclass -> the
    position of the element an end is set to: the last named one, else the last."""
    changed: dict[str, tuple[bool, int]] = {}
    target: dict[str, tuple[bool, int]] = {}
    for i, e in enumerate(model.all()):
        if implied(e):
            continue
        mc = e.metaclass_name
        spare = in_spare(e)
        if mc not in changed or spare or not changed[mc][0]:
            changed[mc] = (spare, i)
        named = e.qualifiedName is not None
        if mc not in target or named or not target[mc][0]:
            target[mc] = (named, i)
    return {k: v[1] for k, v in changed.items()}, {k: v[1] for k, v in target.items()}


def value_of(model: Model, el, case: dict, targets: dict[str, int], elements: list):
    v = case["value"]
    if "literal" in v:
        return v["literal"]
    if "boolean" in v:
        return v["boolean"]
    if "integer" in v:
        return v["integer"]
    if "real" in v:
        return Decimal(v["real"])
    if "none" in v:
        return None
    if "list" in v:
        return [f"alias{i + 1}" for i in range(v["list"])]
    if "element" in v:
        return elements[targets[v["element"]]]
    s = v["string"]
    if s is None:  # an operator of the same arity as the expression's
        return OTHER_OPERATOR.get(el.operator, "+")
    return s


def same(read, want) -> bool:
    if isinstance(want, list):
        return list(read or []) == want
    if isinstance(want, Decimal):
        try:
            return Decimal(str(read)) == want
        except Exception:  # noqa: BLE001
            return False
    if hasattr(read, "value") and isinstance(want, str) and not hasattr(want, "value"):
        return read.value == want or getattr(read, "name", None) == want
    return read == want


def run_case(backend: str, library: str, case: dict) -> tuple[str, str]:
    model = open_model(backend, library)
    try:
        elements = list(model.all())
        changed, targets = index(model)
        el = elements[changed[case["metaclass"]]]
        owner = el.owner
        want = value_of(model, el, case, targets, elements)
        try:
            with model.edit() as e:
                e.set(el, case["property"], want)
        except Refused as x:
            return "refused by the contract", str(x)[:300]
        except NotAnswered as x:
            return "not answered by the backend", str(x)[:300]
        try:
            read = getattr(el, case["property"])
        except NotAnswered as x:
            return "not answered by the backend", "read back: " + str(x)[:280]
        if not same(read, want):
            return "wrong", f"read back {read!r}, set {want!r}"[:300]
        if el.metaclass_name != case["metaclass"] or (owner is not None and owner.metaclass_name is None):
            return "wrong", "a handle held before the commit denotes another element"
        return "applied", ""
    except Exception as x:  # noqa: BLE001 - every failure is the point
        return "failed", f"{type(x).__name__}: {x}"[:300]
    finally:
        release(model)


# ---------------------------------------------------------------- running in sittings

class Progress:
    """A run that can stop and go on: each finished case is a line of `<out>.partial` (JSON lines, written as it
    finishes); a run with the same --out goes on from there. The first line names the sweep, the backend and the
    fixture's digest, and a run that differs in any of them stops (--fresh starts over). When every case has run,
    the result is written to --out and the partial file is removed."""

    def __init__(self, out: str | None, sweep: str, backend: str, fresh: bool):
        import hashlib

        self.path = Path(out + ".partial") if out else None
        digest = hashlib.sha256(json.dumps(sorted(fixture_sources().items())).encode("utf-8")).hexdigest()[:16]
        self.header = {"sweep": sweep, "backend": backend, "fixture": digest}
        self.done: list[dict] = []
        if self.path is None:
            return
        if fresh and self.path.exists():
            self.path.unlink()
        if self.path.exists():
            lines = [ln for ln in self.path.read_text(encoding="utf-8").splitlines() if ln.strip()]
            rows = []
            for ln in lines:
                try:
                    rows.append(json.loads(ln))
                except json.JSONDecodeError:
                    pass  # the line a stopped run was writing
            if not rows or rows[0] != self.header:
                raise SystemExit(f"{self.path} is from another run ({rows[0] if rows else 'no header'}); "
                                 f"pass --fresh to start over")
            self.done = rows[1:]
        # rewritten whole: a line cut short by a stop would otherwise join the next one
        self.path.write_text("".join(json.dumps(r, ensure_ascii=False) + "\n" for r in [self.header, *self.done]),
                             encoding="utf-8")

    def todo(self, cases: list[dict]) -> list[dict]:
        done = {r["id"] for r in self.done}
        return [c for c in cases if c["id"] not in done]

    def record(self, row: dict) -> None:
        self.done.append(row)
        if self.path is not None:
            with self.path.open("a", encoding="utf-8") as f:
                f.write(json.dumps(row, ensure_ascii=False) + "\n")

    def finish(self) -> None:
        if self.path is not None and self.path.exists():
            self.path.unlink()


def run_in_sittings(progress: Progress, cases: list[dict], run, row, hours: float | None) -> bool:
    """Run the cases not done yet, recording each; stop after `hours`, or on Ctrl+C. Whether every case has run."""
    todo = progress.todo(cases)
    if progress.done:
        print(f"going on: {len(progress.done)} cases done, {len(todo)} to run", flush=True)
    outcomes = Counter(r["outcome"] for r in progress.done)
    t0 = time.time()
    try:
        for i, c in enumerate(todo):
            if hours is not None and time.time() - t0 > hours * 3600:
                print(f"stopped after {hours} h: {len(progress.done)} done, {len(todo) - i} to run; "
                      f"run again with the same --out to go on", flush=True)
                return False
            outcome, detail = run(c)
            outcomes[outcome] += 1
            progress.record(row(c, outcome, detail))
            if i and i % 100 == 0:
                print(f"  {len(progress.done)} cases, {time.time() - t0:.0f}s: {dict(outcomes)}", flush=True)
    except KeyboardInterrupt:
        print(f"\nstopped: {len(progress.done)} done; run again with the same --out to go on", flush=True)
        return False
    print(f"ran in {time.time() - t0:.0f}s: {dict(outcomes)}")
    return True


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--backend", default="toolkit")
    ap.add_argument("--out")
    ap.add_argument("--library", default=str(RELEASE_LIBRARY))
    ap.add_argument("--only", help="run the cases whose id matches this regular expression")
    ap.add_argument("--limit", type=int)
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--hours", type=float, help="stop after this many hours; the same --out goes on later")
    ap.add_argument("--fresh", action="store_true", help="start over: drop what a stopped run left")
    a = ap.parse_args()

    all_cases = cases()
    probe = open_model(a.backend, a.library)
    present = set(index(probe)[0])
    release(probe)
    unwritable = set(CONCRETE) - present
    todo = [c for c in all_cases if c["metaclass"] in present and c["value"].get("element", c["metaclass"]) in present]
    if a.only:
        todo = [c for c in todo if re.search(a.only, c["id"])]
    if a.limit:
        todo = todo[: a.limit]
    print(f"{len(all_cases)} cases, {len(todo)} to run; no textual form: {', '.join(sorted(unwritable))}")
    if a.list:
        print(json.dumps(coverage(all_cases, {c["id"] for c in todo}, unwritable), indent=1))
        return

    progress = Progress(a.out, "setters", a.backend, a.fresh)
    finished = run_in_sittings(progress, todo, lambda c: run_case(a.backend, a.library, c),
                               lambda c, o, d: {"id": c["id"], "levels": c["levels"], "outcome": o, "detail": d},
                               a.hours)
    if not finished:
        return
    rows = [r for r in progress.done if r["id"] in {c["id"] for c in todo}]
    outcomes = Counter(r["outcome"] for r in rows)
    result = {
        "backend": a.backend,
        "fixture": sorted(fixture_sources()),
        "outcomes": outcomes,
        "coverage": coverage(all_cases, {r["id"] for r in rows}, unwritable),
        "noTextualForm": sorted(unwritable),
        "cases": rows,
    }
    if a.out:
        Path(a.out).write_text(json.dumps(result, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
        progress.finish()
        print(f"wrote {a.out}")


if __name__ == "__main__":
    main()
