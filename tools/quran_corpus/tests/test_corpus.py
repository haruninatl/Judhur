import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
from validate_corpus import load_rows, split_opening_basmala, validate

class QuranCorpusTests(unittest.TestCase):
    def test_complete_corpus_has_114_surahs_and_6236_verses(self):
        metadata, rows = load_rows()
        self.assertEqual(114, len(metadata))
        self.assertEqual(6236, len(rows))
        validate()

    def test_verse_references_are_unique_and_consecutive(self):
        metadata, rows = load_rows()
        references = [(s, a) for s, a, _ in rows]
        self.assertEqual(len(references), len(set(references)))
        for item in metadata:
            actual = [a for s, a, _ in rows if s == item["number"]]
            self.assertEqual(list(range(1, item["verseCount"] + 1)), actual)

    def test_basmala_prefix_is_preserved_even_when_orthography_varies(self):
        _, rows = load_rows()
        first = {s: text for s, a, text in rows if a == 1}
        self.assertEqual("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", first[1])
        self.assertIsNone(split_opening_basmala(first[9]))
        for surah in range(2, 115):
            if surah != 9:
                split = split_opening_basmala(first[surah])
                self.assertIsNotNone(split)
                self.assertEqual(first[surah], split[0] + " " + split[1])
        self.assertTrue(split_opening_basmala(first[95])[0].startswith("بِّ"))
        self.assertTrue(split_opening_basmala(first[97])[0].startswith("بِّ"))

if __name__ == "__main__":
    unittest.main()
