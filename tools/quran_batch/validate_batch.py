#!/usr/bin/env python3
"""Validate a reviewed Qur'an word-study CSV batch before it is added to Judhur.

This tool checks structure and provenance; it does not verify Qur'anic text,
roots, glosses, or grammatical analysis. Those still require human review.
"""
import argparse
import csv
import re
import sys
from collections import defaultdict
from pathlib import Path

REQUIRED_COLUMNS = (
    "reference",
    "surah_name",
    "verse_text",
    "token_order",
    "arabic",
    "gloss",
    "root",
    "grammar",
    "source_name",
    "source_url",
    "review_status",
)
REFERENCE_RE = re.compile(r"^([1-9][0-9]{0,2}):([1-9][0-9]{0,2})$")
ALLOWED_STATUS = {"reviewed"}


def validate(path: Path) -> list[str]:
    errors: list[str] = []
    try:
        with path.open("r", encoding="utf-8-sig", newline="") as handle:
            reader = csv.DictReader(handle)
            headers = reader.fieldnames or []
            missing = [column for column in REQUIRED_COLUMNS if column not in headers]
            if missing:
                return [f"Missing required columns: {', '.join(missing)}"]
            rows = list(reader)
    except (OSError, UnicodeError, csv.Error) as exc:
        return [f"Could not read CSV: {exc}"]

    if not rows:
        return ["Batch contains no word rows. Add at least one reviewed token."]

    verse_texts: dict[str, str] = {}
    token_orders: dict[str, set[int]] = defaultdict(set)
    arabic_tokens: dict[str, set[str]] = defaultdict(set)

    for line_number, row in enumerate(rows, start=2):
        label = f"line {line_number}"
        values = {key: (row.get(key) or "").strip() for key in REQUIRED_COLUMNS}

        for field in ("reference", "surah_name", "verse_text", "token_order",
                      "arabic", "gloss", "grammar", "source_name", "source_url",
                      "review_status"):
            if not values[field]:
                errors.append(f"{label}: '{field}' must not be blank.")

        match = REFERENCE_RE.fullmatch(values["reference"])
        if values["reference"] and not match:
            errors.append(f"{label}: reference must use surah:ayah format, e.g. 111:3.")

        if values["token_order"]:
            try:
                order = int(values["token_order"])
                if order < 1:
                    raise ValueError
                if values["reference"] and order in token_orders[values["reference"]]:
                    errors.append(f"{label}: duplicate token_order {order} in {values['reference']}.")
                if values["reference"]:
                    token_orders[values["reference"]].add(order)
            except ValueError:
                errors.append(f"{label}: token_order must be a positive integer.")

        if values["reference"] and values["verse_text"]:
            previous = verse_texts.setdefault(values["reference"], values["verse_text"])
            if previous != values["verse_text"]:
                errors.append(f"{label}: verse_text differs within {values['reference']}.")

        if values["reference"] and values["arabic"]:
            if values["arabic"] in arabic_tokens[values["reference"]]:
                errors.append(f"{label}: duplicate Arabic token in {values['reference']}: {values['arabic']}.")
            arabic_tokens[values["reference"]].add(values["arabic"])

        if values["root"] and len(values["root"]) != 3:
            errors.append(f"{label}: root must be three Arabic letters or blank when no root is assigned.")

        if values["source_url"] and not values["source_url"].startswith("https://"):
            errors.append(f"{label}: source_url must use HTTPS.")

        if values["review_status"] and values["review_status"] not in ALLOWED_STATUS:
            errors.append(f"{label}: review_status must be 'reviewed' before import.")

    for reference, orders in token_orders.items():
        if orders and orders != set(range(1, max(orders) + 1)):
            errors.append(f"{reference}: token_order values must be consecutive starting at 1.")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("csv_file", type=Path, help="CSV batch file to validate")
    args = parser.parse_args()
    errors = validate(args.csv_file)
    if errors:
        print(f"FAIL: {args.csv_file}")
        for error in errors:
            print(f" - {error}")
        return 1
    print(f"PASS: {args.csv_file} is structurally valid.")
    print("Reminder: validation does not replace scholarly review of the Arabic or analysis.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
