#!/usr/bin/env python3
"""Guard the reviewed Qur'an word-study dataset against accidental row loss."""
import argparse
import csv
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = ROOT / "tools/quran_batch/batch_counts.json"
BATCH_DIR = ROOT / "tools/quran_batch/batches"


def validate(manifest_path: Path = MANIFEST, batch_dir: Path = BATCH_DIR) -> list[str]:
    errors: list[str] = []
    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (OSError, UnicodeError, json.JSONDecodeError) as exc:
        return [f"Could not read count manifest: {exc}"]

    expected = manifest.get("batches")
    if not isinstance(expected, dict) or not expected:
        return ["Manifest must contain a non-empty 'batches' object."]

    expected_names = set(expected)
    actual_paths = {path.name: path for path in batch_dir.glob("*.csv")}
    actual_names = set(actual_paths)

    for name in sorted(expected_names - actual_names):
        errors.append(f"Missing batch file: {name}")
    for name in sorted(actual_names - expected_names):
        errors.append(f"Untracked batch file: {name}")

    actual_total = 0
    for name in sorted(expected_names & actual_names):
        try:
            with actual_paths[name].open("r", encoding="utf-8-sig", newline="") as handle:
                row_count = sum(1 for _ in csv.DictReader(handle))
        except (OSError, UnicodeError, csv.Error) as exc:
            errors.append(f"Could not count {name}: {exc}")
            continue
        actual_total += row_count
        expected_count = expected[name]
        if not isinstance(expected_count, int) or expected_count < 0:
            errors.append(f"Manifest row count for {name} must be a non-negative integer.")
        elif row_count != expected_count:
            errors.append(
                f"{name}: expected {expected_count} word rows, found {row_count}."
            )

    expected_total = manifest.get("expected_total_rows")
    if not isinstance(expected_total, int) or expected_total < 0:
        errors.append("Manifest expected_total_rows must be a non-negative integer.")
    elif actual_total != expected_total:
        errors.append(
            f"Total word rows: expected {expected_total}, found {actual_total}."
        )

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, default=MANIFEST)
    parser.add_argument("--batch-dir", type=Path, default=BATCH_DIR)
    args = parser.parse_args()
    errors = validate(args.manifest, args.batch_dir)
    if errors:
        print("FAIL: Qur'an word-study batch counts")
        for error in errors:
            print(f" - {error}")
        return 1
    manifest = json.loads(args.manifest.read_text(encoding="utf-8"))
    print(
        f"PASS: {len(manifest['batches'])} batches; "
        f"{manifest['expected_total_rows']} word rows match the count manifest."
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
