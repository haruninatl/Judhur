#!/usr/bin/env python3
"""Tests for the source-aware lexical intermediate-format validator."""
import csv
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from tools.lexical_data import validate_lexical_entries  # noqa: E402

FIELDS = [
    "entry_id", "lemma", "search_form", "root", "part_of_speech", "verb_form",
    "gloss_en", "definition_ar", "usage_note", "source_title", "source_edition",
    "source_entry_id", "source_url", "source_license", "attribution",
    "dataset_version", "review_status",
]
BASE = {
    "entry_id": "kitab-k-t-b",
    "lemma": "كِتَاب",
    "search_form": "كتاب",
    "root": "كتب",
    "part_of_speech": "noun",
    "verb_form": "",
    "gloss_en": "book",
    "definition_ar": "",
    "usage_note": "",
    "source_title": "Example dictionary",
    "source_edition": "1",
    "source_entry_id": "كتب",
    "source_url": "https://example.org/entry/كتب",
    "source_license": "CC BY 4.0",
    "attribution": "Example author",
    "dataset_version": "2026-01",
    "review_status": "human-verified",
}


class LexicalEntryValidatorTests(unittest.TestCase):
    def write_csv(self, rows, fields=None):
        temporary = tempfile.NamedTemporaryFile(
            mode="w", encoding="utf-8", newline="", suffix=".csv", delete=False
        )
        with temporary:
            writer = csv.DictWriter(temporary, fieldnames=fields or FIELDS)
            writer.writeheader()
            writer.writerows(rows)
        self.addCleanup(Path(temporary.name).unlink, missing_ok=True)
        return Path(temporary.name)

    def test_accepts_valid_source_attributed_entry(self):
        path = self.write_csv([BASE])
        errors, stats = validate_lexical_entries.validate(path)
        self.assertEqual([], errors)
        self.assertEqual(1, stats["entries"])

    def test_rejects_missing_required_provenance_column(self):
        fields = [field for field in FIELDS if field != "source_license"]
        row = {key: value for key, value in BASE.items() if key != "source_license"}
        errors, _ = validate_lexical_entries.validate(self.write_csv([row], fields))
        self.assertTrue(any("Missing required columns: source_license" in e for e in errors))

    def test_rejects_duplicate_ids(self):
        rows = [BASE, {**BASE, "lemma": "كِتَابَة"}]
        errors, _ = validate_lexical_entries.validate(self.write_csv(rows))
        self.assertTrue(any("duplicate entry_id" in e for e in errors))

    def test_rejects_non_arabic_lemma_and_invalid_source_url(self):
        row = {**BASE, "lemma": "kitab", "source_url": "not-a-url"}
        errors, _ = validate_lexical_entries.validate(self.write_csv([row]))
        self.assertTrue(any("'lemma' must contain Arabic text" in e for e in errors))
        self.assertTrue(any("absolute HTTP(S) URL" in e for e in errors))

    def test_rejects_unknown_review_status(self):
        row = {**BASE, "review_status": "approved"}
        errors, _ = validate_lexical_entries.validate(self.write_csv([row]))
        self.assertTrue(any("review_status must be one of" in e for e in errors))

    def test_rejects_empty_dataset(self):
        errors, _ = validate_lexical_entries.validate(self.write_csv([]))
        self.assertIn("CSV contains no lexical entries", errors)


if __name__ == "__main__":
    unittest.main()
