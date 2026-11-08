#!/usr/bin/env python3
"""Tests for deterministic CAMeL source download metadata helpers."""
import hashlib
import unittest

from tools.lexical_data import download_camel_verbs


class CamelDownloadMetadataTests(unittest.TestCase):
    def test_source_is_pinned_to_a_commit(self):
        self.assertRegex(download_camel_verbs.UPSTREAM_COMMIT, r"^[0-9a-f]{40}$")

    def test_sha256_matches_standard_digest(self):
        payload = b"Judhur CAMeL source checksum test"
        self.assertEqual(hashlib.sha256(payload).hexdigest(),
                         download_camel_verbs.sha256_bytes(payload))

    def test_csv_header_accepts_utf8_bom(self):
        header = b"\\xef\\xbb\\xbfLINE,ROOT,LEMMA,BW,GLOSS\\n"
        self.assertTrue(download_camel_verbs.has_expected_csv_header(header))

    def test_csv_header_rejects_unexpected_response(self):
        self.assertFalse(download_camel_verbs.has_expected_csv_header(b"Not Found"))
        self.assertFalse(download_camel_verbs.has_expected_csv_header(b""))

    def test_only_expected_verb_layers_are_downloaded(self):
        self.assertEqual(
            {"MSA-Verb-LEX-PV.csv", "MSA-Verb-LEX-IV.csv", "MSA-Verb-LEX-CV.csv"},
            set(download_camel_verbs.FILES),
        )


if __name__ == "__main__":
    unittest.main()
