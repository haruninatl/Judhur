#!/usr/bin/env python3
"""Validate the review-only CAMeL-to-sarf candidate register."""
from __future__ import annotations
import argparse
import json
from pathlib import Path

VALID_FORMS = set(range(2, 11))
REQUIRED_APPROVAL_FIELDS = ("reviewer", "reviewed_on", "independent_reference", "approved_scope")


def validate(path: Path) -> tuple[list[str], dict]:
    data = json.loads(path.read_text(encoding="utf-8"))
    errors = []
    if data.get("schema_version") != 1:
        errors.append("schema_version must be 1")
    if "not app data" not in data.get("purpose", ""):
        errors.append("purpose must explicitly state that this is not app data")
    candidates = data.get("candidates")
    if not isinstance(candidates, list) or not candidates:
        errors.append("candidates must be a non-empty list")
        candidates = []
    seen = set()
    for index, item in enumerate(candidates):
        label = f"candidate[{index}]"
        pattern = item.get("pattern_abstract_bw", "")
        if not pattern or pattern in seen:
            errors.append(f"{label}: pattern must be non-empty and unique")
        seen.add(pattern)
        form = item.get("traditional_form_candidate")
        if form not in VALID_FORMS:
            errors.append(f"{label}: candidate form must be an integer from II through X")
        if item.get("status") not in {"pending_review", "approved", "rejected"}:
            errors.append(f"{label}: invalid status")
        if not item.get("evidence"):
            errors.append(f"{label}: at least one source-row evidence item is required")
        for evidence in item.get("evidence", []):
            if not evidence.get("file", "").startswith("MSA-Verb-LEX-"):
                errors.append(f"{label}: evidence file must identify a CAMeL verb lexicon")
            if not isinstance(evidence.get("source_line_id"), int) or evidence["source_line_id"] < 1:
                errors.append(f"{label}: evidence source_line_id must be a positive CAMeL LINE identifier")
            for field in ("root_bw", "lemma_bw", "gloss"):
                if not evidence.get(field):
                    errors.append(f"{label}: evidence {field} is required")
        if item.get("status") == "approved":
            for field in REQUIRED_APPROVAL_FIELDS:
                if not item.get(field):
                    errors.append(f"{label}: approved mapping requires {field}")
    return errors, {
        "candidates": len(candidates),
        "pending_review": sum(x.get("status") == "pending_review" for x in candidates),
        "approved": sum(x.get("status") == "approved" for x in candidates),
        "rejected": sum(x.get("status") == "rejected" for x in candidates),
        "app_data": False,
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("path", type=Path, nargs="?", default=Path(__file__).with_name("camel_pattern_candidates.json"))
    args = parser.parse_args()
    errors, stats = validate(args.path)
    print(json.dumps(stats, ensure_ascii=False, indent=2))
    if errors:
        for error in errors:
            print(f"ERROR: {error}")
        raise SystemExit(1)


if __name__ == "__main__":
    main()
