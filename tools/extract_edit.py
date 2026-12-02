"""Export the edit contract (edit.toml) and its examples (edit-examples.toml) as edit.json, for the
languages that read JSON: the changes (name, receiver, parameters, the property a setter sets), the errors,
and the examples' models, examples and scripts, as edit-examples.toml writes them.

Usage: python tools/extract_edit.py
"""

from __future__ import annotations

import json
import sys
import tomllib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CHANGE_KEYS = ("name", "on", "alsoOn", "sets", "setter", "returns", "params")


def nulls(scripts: list[dict]) -> list[dict]:
    """TOML has no null: an example's value, a script's set step's value, or what a read reads, written
    `{ none = true }`, is null."""
    def none(v):
        return None if v == {"none": True} else v

    for sc in scripts:
        if "args" in sc and "value" in sc["args"]:  # an example's value (setDeclaredName)
            sc["args"]["value"] = none(sc["args"]["value"])
        for s in sc.get("steps", []):
            if "value" in s:
                s["value"] = none(s["value"])
        for r in sc.get("reads", []):
            if "is" in r:
                r["is"] = none(r["is"])
    return scripts


def main() -> None:
    contract = tomllib.loads((ROOT / "edit.toml").read_text(encoding="utf-8"))
    examples = tomllib.loads((ROOT / "edit-examples.toml").read_text(encoding="utf-8"))
    out = {
        "contractVersion": contract["meta"]["version"],
        "specRefs": contract["meta"]["specRefs"],
        "errors": contract["errors"],
        "changes": [{k: c[k] for k in CHANGE_KEYS if k in c} for c in contract["change"]],
        "models": examples["models"],
        "examples": nulls(examples["example"]),
        "scripts": nulls(examples["script"]),
    }
    (ROOT / "edit.json").write_bytes((json.dumps(out, indent=1, ensure_ascii=False) + "\n").encode("utf-8"))
    print(f"edit.json: {len(out['changes'])} changes, {len(out['examples'])} examples, {len(out['scripts'])} scripts")


if __name__ == "__main__":
    sys.exit(main())
