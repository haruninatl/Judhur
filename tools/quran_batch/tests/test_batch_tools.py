#!/usr/bin/env python3
"""Regression tests for Qur'an word-study batch validation and generation."""
import csv
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from tools.quran_batch import generate_kotlin, validate_batch, validate_counts  # noqa: E402

FIELDS = list(validate_batch.REQUIRED_COLUMNS)
BASE_ROW = {
    "reference": "111:3",
    "surah_name": "Al-Masad",
    "verse_text": "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ",
    "token_order": "1",
    "arabic": "نَارًا",
    "gloss": "a fire",
    "root": "نور",
    "grammar": "noun",
    "source_name": "Qur'an",
    "source_url": "https://quran.com/111/3",
    "review_status": "reviewed",
    "bank": "PRIMARY",
}


class BatchValidatorTests(unittest.TestCase):
    def write_csv(self, directory, rows, fields=None):
        path = Path(directory) / "batch.csv"
        with path.open("w", encoding="utf-8", newline="") as handle:
            writer = csv.DictWriter(handle, fieldnames=fields or FIELDS)
            writer.writeheader()
            writer.writerows(rows)
        return path

    def test_rejects_missing_bank_column(self):
        fields = [field for field in FIELDS if field != "bank"]
        row = {key: value for key, value in BASE_ROW.items() if key != "bank"}
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, [row], fields)
            self.assertTrue(any("Missing required columns: bank" in error
                                for error in validate_batch.validate(path)))

    def test_rejects_blank_bank(self):
        row = {**BASE_ROW, "bank": ""}
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, [row])
            self.assertTrue(any("'bank' must not be blank" in error
                                for error in validate_batch.validate(path)))

    def test_rejects_invalid_bank(self):
        row = {**BASE_ROW, "bank": "CORE"}
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, [row])
            self.assertTrue(any("bank must be exactly 'PRIMARY' or 'EXPANDED'"
                                in error for error in validate_batch.validate(path)))

    def test_accepts_primary_and_expanded_rows(self):
        rows = [
            {**BASE_ROW, "bank": "PRIMARY", "token_order": "1"},
            {**BASE_ROW, "bank": "EXPANDED", "token_order": "2"},
        ]
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, rows)
            self.assertEqual([], validate_batch.validate(path))

    def test_generator_emits_explicit_bank_enum_for_each_row(self):
        rows = [
            {**BASE_ROW, "bank": "PRIMARY", "token_order": "1"},
            {**BASE_ROW, "bank": "EXPANDED", "token_order": "2"},
        ]
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, rows)
            loaded = generate_kotlin.read_rows([path])
            output = generate_kotlin.render(loaded)
            self.assertIn("bank = QuranWordStudyBank.PRIMARY", output)
            self.assertIn("bank = QuranWordStudyBank.EXPANDED", output)
            self.assertIn("tokenOrder = 1", output)
            self.assertIn("tokenOrder = 2", output)

    def test_generator_rejects_invalid_bank_before_rendering(self):
        row = {**BASE_ROW, "bank": "CORE"}
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, [row])
            with self.assertRaisesRegex(ValueError, "failed validation"):
                generate_kotlin.read_rows([path])


class BatchCountManifestTests(unittest.TestCase):
    def write_fixture(self, directory, rows_by_name, expected_counts, expected_total,
                      expected_bank_counts=None):
        batch_dir = Path(directory) / "batches"
        batch_dir.mkdir()
        for name, rows in rows_by_name.items():
            with (batch_dir / name).open("w", encoding="utf-8", newline="") as handle:
                writer = csv.DictWriter(handle, fieldnames=FIELDS)
                writer.writeheader()
                writer.writerows(rows)
        manifest_path = Path(directory) / "manifest.json"
        actual_bank_counts = {"PRIMARY": 0, "EXPANDED": 0}
        for rows in rows_by_name.values():
            for row in rows:
                bank = row.get("bank", "")
                if bank in actual_bank_counts:
                    actual_bank_counts[bank] += 1
        manifest_path.write_text(
            __import__("json").dumps({
                "version": 1,
                "expected_total_rows": expected_total,
                "expected_bank_counts": expected_bank_counts or actual_bank_counts,
                "batches": expected_counts,
            }),
            encoding="utf-8",
        )
        return manifest_path, batch_dir

    def test_manifest_accepts_exact_batch_and_total_counts(self):
        rows = [{**BASE_ROW, "token_order": "1"}, {**BASE_ROW, "token_order": "2"}]
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            manifest, batches = self.write_fixture(
                directory, {"sample.csv": rows}, {"sample.csv": 2}, 2
            )
            self.assertEqual([], validate_counts.validate(manifest, batches))

    def test_manifest_detects_deleted_rows(self):
        rows = [{**BASE_ROW, "token_order": "1"}]
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            manifest, batches = self.write_fixture(
                directory, {"sample.csv": rows}, {"sample.csv": 2}, 2
            )
            errors = validate_counts.validate(manifest, batches)
            self.assertTrue(any("expected 2 word rows, found 1" in e for e in errors))
            self.assertTrue(any("Total word rows: expected 2, found 1" in e for e in errors))

    def test_manifest_detects_primary_bank_loss_even_when_total_is_unchanged(self):
        rows = [
            {**BASE_ROW, "bank": "PRIMARY", "token_order": "1"},
            {**BASE_ROW, "bank": "EXPANDED", "token_order": "2"},
        ]
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            manifest, batches = self.write_fixture(
                directory, {"sample.csv": rows}, {"sample.csv": 2}, 2,
                {"PRIMARY": 2, "EXPANDED": 0}
            )
            errors = validate_counts.validate(manifest, batches)
            self.assertTrue(any(
                "PRIMARY bank rows: expected 2, found 1" in error for error in errors
            ))
            self.assertTrue(any(
                "EXPANDED bank rows: expected 0, found 1" in error for error in errors
            ))

    def test_manifest_detects_missing_and_untracked_batch_files(self):
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            manifest, batches = self.write_fixture(
                directory, {"extra.csv": [{**BASE_ROW}]},
                {"missing.csv": 1}, 1
            )
            errors = validate_counts.validate(manifest, batches)
            self.assertTrue(any("Missing batch file: missing.csv" in e for e in errors))
            self.assertTrue(any("Untracked batch file: extra.csv" in e for e in errors))


if __name__ == "__main__":
    unittest.main()
