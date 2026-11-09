#!/usr/bin/env python3
"""Tests for the review-only CAMeL pattern candidate register."""
import json
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from tools.lexical_data import validate_camel_pattern_candidates  # noqa: E402

REGISTER = ROOT / "tools" / "lexical_data" / "camel_pattern_candidates.json"


class CamelPatternCandidateTests(unittest.TestCase):
    def test_register_is_valid_and_all_candidates_remain_pending(self):
        errors, stats = validate_camel_pattern_candidates.validate(REGISTER)
        self.assertEqual([], errors)
        self.assertEqual(8, stats["candidates"])
        self.assertEqual(8, stats["pending_review"])
        self.assertEqual(0, stats["approved"])
        self.assertFalse(stats["app_data"])

    def test_approval_requires_independent_review_metadata(self):
        data = json.loads(REGISTER.read_text(encoding="utf-8"))
        data["candidates"][0]["status"] = "approved"
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "candidates.json"
            path.write_text(json.dumps(data), encoding="utf-8")
            errors, _ = validate_camel_pattern_candidates.validate(path)
        self.assertTrue(any("requires reviewer" in error for error in errors))
        self.assertTrue(any("requires independent_reference" in error for error in errors))

    def test_rejects_duplicate_pattern_family(self):
        data = json.loads(REGISTER.read_text(encoding="utf-8"))
        data["candidates"].append(data["candidates"][0])
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "candidates.json"
            path.write_text(json.dumps(data), encoding="utf-8")
            errors, _ = validate_camel_pattern_candidates.validate(path)
        self.assertTrue(any("must be non-empty and unique" in error for error in errors))


if __name__ == "__main__":
    unittest.main()
