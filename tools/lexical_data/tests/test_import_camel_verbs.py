#!/usr/bin/env python3
"""Tests for the CAMeL MSA verb lexicon JSONL adapter."""
import csv
import json
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from tools.lexical_data import import_camel_verbs  # noqa: E402

FIELDS = [
    "LINE", "ROOT", "ROOT_CLASS", "PATTERN_ABSTRACT", "PATTERN_LEMMA",
    "PATTERN", "DEFINE", "CLASS", "LEMMA", "FORM", "BW", "GLOSS",
    "FEAT", "COND-T", "COND-S", "COMMENTS", "STATUS",
]


class CamelVerbImporterTests(unittest.TestCase):
    def make_source_dir(self):
        directory = Path(tempfile.mkdtemp())
        self.addCleanup(lambda: __import__("shutil").rmtree(directory, ignore_errors=True))
        rows = {
            "PV": ["k.t.b", "sound", "katab", "katab", "katab",
                   "LEXICON", "trans", "katab", "katab", "PV", "write",
                   "pos:verb per:3 asp:p vox:a mod:i gen:m num:s", "", "", "", ""],
            "IV": ["k.t.b", "sound", "yaktub", "yaktub", "yaktub",
                   "LEXICON", "trans", "katab", "yaktub", "IV",
                   "write", "pos:verb per:3 asp:i vox:a mod:i gen:m num:s",
                   "", "", "", ""],
            "CV": ["k.t.b", "sound", "uktub", "uktub", "uktub",
                   "LEXICON", "trans", "katab", "uktub", "CV",
                   "write", "pos:verb per:2 asp:i vox:a mod:i gen:m num:s",
                   "", "", "", ""],
        }
        for layer, filename in import_camel_verbs.FILES.items():
            with (directory / filename).open("w", encoding="utf-8", newline="") as handle:
                writer = csv.writer(handle)
                writer.writerow(FIELDS)
                writer.writerow(["1", *rows[layer]])
        return directory

    def test_converts_three_layers_without_claiming_classical_status(self):
        source = self.make_source_dir()
        with tempfile.TemporaryDirectory() as temp:
            output = Path(temp) / "camel.jsonl"
            report = Path(temp) / "report.json"
            stats = import_camel_verbs.convert(source, output, report)
            records = [json.loads(line) for line in output.read_text(encoding="utf-8").splitlines()]
            self.assertEqual(3, len(records))
            self.assertEqual({"PV", "IV", "CV"}, {r["layer"] for r in records})
            self.assertTrue(all(r["language_scope"] == "Modern Standard Arabic (MSA)" for r in records))
            self.assertTrue(all(r["encoding"].startswith("Buckwalter") for r in records))
            self.assertTrue(all(r["review_status"] == "machine-mapped" for r in records))
            self.assertTrue(all(r["scholarly_verification"] == "not-reviewed" for r in records))
            self.assertEqual(1, stats["distinct_roots_bw"])
            self.assertEqual(1, stats["distinct_root_lemma_pairs_bw"])
            self.assertEqual(3, stats["distinct_form_stem_values_raw"])
            self.assertEqual("katab", stats["sample_records_raw"][0]["lemma_bw"])
            self.assertEqual("katab", records[0]["pattern_abstract_bw"])
            self.assertEqual(3, stats["distinct_pattern_abstract_values_raw"])
            self.assertEqual("katab", stats["sample_records_raw"][0]["pattern_abstract_bw"])
            self.assertIn("top_pattern_abstract_to_lemma_pairs_raw", stats)
            self.assertIn("representative_records_by_pattern_abstract_raw", stats)
            self.assertEqual(3, len(stats["representative_records_by_pattern_abstract_raw"]))
            self.assertEqual("katab", stats["representative_records_by_pattern_abstract_raw"]["katab"][0]["lemma_bw"])
            self.assertIn("top_pattern_lemma_values_raw", stats)

    def test_pattern_samples_cover_each_layer(self):
        source = self.make_source_dir()
        for layer, filename in import_camel_verbs.FILES.items():
            path = source / filename
            with path.open(encoding="utf-8", newline="") as handle:
                rows = list(csv.DictReader(handle))
            rows[0]["PATTERN_ABSTRACT"] = "shared-pattern"
            rows[0]["FORM"] = f"form-{layer}"
            with path.open("w", encoding="utf-8", newline="") as handle:
                writer = csv.DictWriter(handle, fieldnames=FIELDS)
                writer.writeheader()
                writer.writerows(rows)
        with tempfile.TemporaryDirectory() as temp:
            stats = import_camel_verbs.convert(
                source, Path(temp) / "out.jsonl", Path(temp) / "report.json"
            )
        samples = stats["representative_records_by_pattern_abstract_raw"]["shared-pattern"]
        self.assertEqual({"PV", "IV", "CV"}, {sample["layer"] for sample in samples})
        coverage = stats["pattern_abstract_coverage_raw"]["shared-pattern"]
        self.assertEqual({"PV": 1, "IV": 1, "CV": 1}, coverage["records_by_layer"])
        self.assertEqual(1, coverage["distinct_roots"])
        self.assertNotIn("form_field_values_raw", coverage)
        self.assertEqual({"form-CV", "form-IV", "form-PV"}, {sample["form_field_raw"] for sample in samples})
        self.assertEqual({"form-CV", "form-IV", "form-PV"}, {value for value, _ in stats["top_form_stem_values_raw"]})

    def test_root_class_inventory_preserves_raw_values_and_layer_counts(self):
        source = self.make_source_dir()
        with tempfile.TemporaryDirectory() as temp:
            stats = import_camel_verbs.convert(
                source, Path(temp) / "out.jsonl", Path(temp) / "report.json"
            )
        inventory = stats["root_class_inventory_raw"]
        self.assertEqual(1, len(inventory))
        self.assertEqual("sound", inventory[0]["root_class_raw"])
        self.assertEqual(3, inventory[0]["record_count"])
        self.assertEqual({"CV": 1, "IV": 1, "PV": 1}, inventory[0]["records_by_layer"])
        self.assertEqual({"CV", "IV", "PV"}, {e["layer"] for e in inventory[0]["examples"]})
        self.assertIn("not a", stats["root_class_interpretation_warning"])

    def test_rejects_wrong_layer_tag(self):
        source = self.make_source_dir()
        path = source / import_camel_verbs.FILES["PV"]
        with path.open(encoding="utf-8", newline="") as handle:
            rows = list(csv.DictReader(handle))
        rows[0]["BW"] = "IV"
        with path.open("w", encoding="utf-8", newline="") as handle:
            writer = csv.DictWriter(handle, fieldnames=FIELDS)
            writer.writeheader()
            writer.writerows(rows)
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaisesRegex(ValueError, "expected BW layer"):
                import_camel_verbs.convert(source, Path(temp) / "out.jsonl", Path(temp) / "report.json")

    def test_rejects_missing_source_columns(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / "bad.csv"
            path.write_text("ROOT,LEMMA\nk.t.b,katab\n", encoding="utf-8")
            with self.assertRaisesRegex(ValueError, "missing required columns"):
                import_camel_verbs.read_layer(path, "PV")


if __name__ == "__main__":
    unittest.main()
