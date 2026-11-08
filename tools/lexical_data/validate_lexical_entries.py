#!/usr/bin/env python3
"""Validate normalized, source-attributed Judhur lexical-entry CSV files.

This validates the intermediate format only. It does not acquire source data,
grant redistribution rights, or convert morphology records into dictionary
entries.
"""
from __future__ import annotations

import argparse
import csv
import re
import sys
from pathlib import Path
from urllib.parse import urlparse

REQUIRED_COLUMNS = {
    "entry_id", "lemma", "search_form", "part_of_speech", "gloss_en",
    "source_title", "source_url", "source_license", "attribution",
    "dataset_version", "review_status",
}
ALLOWED_REVIEW_STATUSES = {"unreviewed", "machine-mapped", "human-verified"}
ENTRY_ID_RE = re.compile(r"^[a-z0-9][a-z0-9._:-]*$")
ARABIC_RE = re.compile(r"[\u0600-\u06ff\u0750-\u077f\u08a0-\u08ff]")


def validate(path: Path) -> tuple[list[str], dict]:
    errors: list[str] = []
    with Path(path).open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        columns = set(reader.fieldnames or [])
        missing = sorted(REQUIRED_COLUMNS - columns)
        if missing:
            return ([f"Missing required columns: {', '.join(missing)}"], {})
        rows = list(reader)

    if not rows:
        errors.append("CSV contains no lexical entries")

    seen_ids: dict[str, int] = {}
    for line_number, row in enumerate(rows, 2):
        def value(field: str) -> str:
            return (row.get(field) or "").strip()

        for field in sorted(REQUIRED_COLUMNS):
            if not value(field):
                errors.append(f"Line {line_number}: '{field}' must not be blank")

        entry_id = value("entry_id")
        if entry_id:
            if not ENTRY_ID_RE.fullmatch(entry_id):
                errors.append(
                    f"Line {line_number}: entry_id must use lowercase ASCII "
                    "letters, digits, dot, underscore, colon, or hyphen"
                )
            if entry_id in seen_ids:
                errors.append(
                    f"Line {line_number}: duplicate entry_id {entry_id!r} "
                    f"(first used on line {seen_ids[entry_id]})"
                )
            else:
                seen_ids[entry_id] = line_number

        for field in ("lemma", "search_form"):
            if value(field) and not ARABIC_RE.search(value(field)):
                errors.append(f"Line {line_number}: '{field}' must contain Arabic text")

        if value("root") and not ARABIC_RE.search(value("root")):
            errors.append(f"Line {line_number}: 'root' must contain Arabic text when supplied")

        status = value("review_status")
        if status and status not in ALLOWED_REVIEW_STATUSES:
            errors.append(
                f"Line {line_number}: review_status must be one of "
                f"{', '.join(sorted(ALLOWED_REVIEW_STATUSES))}"
            )

        source_url = value("source_url")
        if source_url:
            parsed = urlparse(source_url)
            if parsed.scheme not in {"http", "https"} or not parsed.netloc:
                errors.append(f"Line {line_number}: source_url must be an absolute HTTP(S) URL")

    stats = {
        "entries": len(rows),
        "distinct_entry_ids": len(seen_ids),
        "review_statuses": {
            status: sum((row.get("review_status") or "").strip() == status for row in rows)
            for status in sorted(ALLOWED_REVIEW_STATUSES)
        },
    }
    return errors, stats


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("csv_file", type=Path, help="Normalized lexical-entry CSV")
    args = parser.parse_args()
    errors, stats = validate(args.csv_file)
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        raise SystemExit(1)
    for key, value in stats.items():
        print(f"{key}: {value}")
    print("PASS: lexical-entry CSV structure and provenance checks")


if __name__ == "__main__":
    main()
