#!/usr/bin/env python3
"""Inspect CAMeL Morph verb lexicon CSVs without copying data into Judhur.

Usage:
  python inspect_camel_verbs.py --pv MSA-Verb-LEX-PV.csv --iv MSA-Verb-LEX-IV.csv --cv MSA-Verb-LEX-CV.csv

Coverage assessment only. CAMeL Morph is an MSA resource, not a Classical
Arabic dictionary or a substitute for verification against classical sources.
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

    roots = {r["ROOT"].strip() for r in rows if r.get("ROOT", "").strip()}
    lemma_pairs = {
        (r["ROOT"].strip(), r["LEMMA"].strip())
        for r in rows
        if r.get("ROOT", "").strip() and r.get("LEMMA", "").strip()
    }
    patterns = {r["PATTERN_LEMMA"].strip() for r in rows if r["PATTERN_LEMMA"].strip()}
    root_classes = Counter(r["ROOT_CLASS"].strip() for r in rows if r["ROOT_CLASS"].strip())
    bw_tags = Counter(r["BW"].strip() for r in rows if r["BW"].strip())

    # Preliminary marker only: do not treat this as a scholarly weak-verb
    # classification until mapped and checked against the source conventions.
    weak_marked = sum(
        count for label, count in root_classes.items()
        if "w" in label or "y" in label
    )

    return {
        "file": path.name,
        "rows": len(rows),
        "distinct_roots": len(roots),
        "distinct_root_lemma_pairs": len(lemma_pairs),
        "distinct_lemma_patterns": len(patterns),
        "BW_tags": dict(bw_tags),
        "rows_missing_root": sum(not r.get("ROOT", "").strip() for r in rows),
        "rows_missing_lemma": sum(not r.get("LEMMA", "").strip() for r in rows),
        "rows_missing_gloss": sum(not r.get("GLOSS", "").strip() for r in rows),
        "rows_with_w_or_y_in_root_class_label_preliminary": weak_marked,
        "top_root_classes": root_classes.most_common(20),
    }


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--pv", type=Path, required=True, help="Past-verb lexicon CSV")
    parser.add_argument("--iv", type=Path, required=True, help="Imperfect-verb lexicon CSV")
    parser.add_argument("--cv", type=Path, required=True, help="Conjugated-verb lexicon CSV")
    args = parser.parse_args()
    print(json.dumps([inspect(args.pv), inspect(args.iv), inspect(args.cv)],
                     ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
