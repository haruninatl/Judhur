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

from tools.quran_batch import generate_kotlin, validate_batch  # noqa: E402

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

    def test_generator_rejects_invalid_bank_before_rendering(self):
        row = {**BASE_ROW, "bank": "CORE"}
        with tempfile.TemporaryDirectory(dir=ROOT / "tools/quran_batch/tests") as directory:
            path = self.write_csv(directory, [row])
            with self.assertRaisesRegex(ValueError, "failed validation"):
                generate_kotlin.read_rows([path])


if __name__ == "__main__":
    unittest.main()
