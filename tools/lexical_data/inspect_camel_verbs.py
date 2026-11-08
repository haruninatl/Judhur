#!/usr/bin/env python3
"""Inspect CAMeL Morph verb lexicon CSVs without copying data into Judhur.

Usage:
  python inspect_camel_verbs.py --pv MSA-Verb-LEX-PV.csv --iv MSA-Verb-LEX-IV.csv --cv MSA-Verb-LEX-CV.csv

The report is for coverage assessment only. CAMeL Morph is an MSA resource;
its glosses and generated forms are not a Classical Arabic dictionary or
a substitute for verification against classical sources.
"""
from __future__ import annotations

import argparse
import csv
import json
from collections import Counter
from pathlib import Path


REQUIRED = {"ROOT", "ROOT_CLASS", "LEMMA", "BW", "GLOSS", "PATTERN_LEMMA", "CLASS"}


def inspect(path: Path) -> dict:
    with path.open("r", encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        fields = set(reader.fieldnames or [])
        missing = sorted(REQUIRED - fields)
        if missing:
            raise ValueError(f"{path}: missing expected columns: {', '.join(missing)}")

        rows = list(reader)

    roots = {row["ROOT"].strip() for row in rows if row.get("ROOT", "").strip()}
    lemmas = {
        (row["ROOT"].strip(), row["LEMMA"].strip())
        for row in rows
        if row.get("ROOT", "").strip() and row.get("LEMMA", "").strip()
    }
    patterns = {row["PATTERN_LEMMA"].strip() for row in rows if row.get("PATTERN_LEMMA", "").strip()}
    root_classes = Counter(row["ROOT_CLASS"].strip() for row in rows if row.get("ROOT_CLASS", "").strip())
    missing_gloss = sum(not row.get("GLOSS", "").strip() for row in rows)
    missing_root = sum(not row.get("ROOT", "").strip() for row in rows)
    missing_lemma = sum(not row.get("LEMMA", "").strip() for row in rows)

    # CAMeL's root-class notation uses w/y and other symbols to describe
    # consonant positions/classes. This is a preliminary flag only, not a
    # scholarly classification of Arabic weak verbs.
    weak_marked = sum(
        count for label, count in root_classes.items()
        if "w" in label or "y" in label
    )

    return {
        "file": path.name,
        "rows": len(rows),
        "distinct_roots": len(roots),
        "distinct_root_lemma_pairs": len(lemmas),
        "distinct_lemma_patterns": len(patterns),\n        "BW_tags": dict(bw_tags),
        "rows_missing_root": missing_root,
        "rows_missing_lemma": missing_lemma,
        "rows_missing_gloss": missing_gloss,\n        "top_root_classes": root_classes.most_common(20),
        "rows_with_w_or_y_in_root_class_label_preliminary": weak_marked,
        "top_root_classes": root_classes.most_common(20),
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--pv", type=Path, required=True, help="Past-verb lexicon CSV")
    parser.add_argument("--iv", type=Path, required=True, help="Imperfect-verb lexicon CSV")
    parser.add_argument("--cv", type=Path, required=True, help="Conjugated-verb lexicon CSV")
    args = parser.parse_args()

    reports = [inspect(args.pv), inspect(args.iv), inspect(args.cv)]
    print(json.dumps(reports, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
