#!/usr/bin/env python3
"""Validate the official Quranic Arabic Corpus v0.4 morphology source."""
from collections import Counter, defaultdict
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parent
SOURCE = ROOT / "quranic-corpus-morphology-0.4.txt"
EXPECTED_RECORDS = 128219
EXPECTED_WORDS = 77429
EXPECTED_VERSES = 6236
LOCATION_RE = re.compile(r"^\((\d+):(\d+):(\d+):(\d+)\)$")

REQUIRED_NOTICE = (
    "# PLEASE DO NOT REMOVE OR CHANGE THIS COPYRIGHT BLOCK",
    "Quranic Arabic Corpus (morphology, version 0.4)",
    "Copyright (C) 2011 Kais Dukes",
    "License: GNU General Public License",
    "Tanzil Quran Text (Uthmani, version 1.0.2)",
    "Copyright (C) 2008-2009 Tanzil.info",
    "License: Creative Commons BY-ND 3.0 Unported",
)

def read_source(path=SOURCE):
    raw = Path(path).read_text(encoding="utf-8")
    for notice in REQUIRED_NOTICE:
        if notice not in raw:
            raise ValueError(f"Required original notice is missing: {notice}")
    rows = []
    header_seen = False
    for line_number, line in enumerate(raw.splitlines(), 1):
        if not line or line.startswith("#"):
            continue
        if not header_seen:
            if line != "LOCATION\tFORM\tTAG\tFEATURES":
                raise ValueError(f"Unexpected data header on line {line_number}: {line}")
            header_seen = True
            continue
        fields = line.split("\t")
        if len(fields) != 4:
            raise ValueError(f"Line {line_number}: expected exactly four tab-separated fields")
        location, form, tag, features = fields
        match = LOCATION_RE.fullmatch(location)
        if not match:
            raise ValueError(f"Line {line_number}: invalid location {location!r}")
        chapter, verse, word, segment = map(int, match.groups())
        if not (1 <= chapter <= 114 and verse >= 1 and word >= 1 and segment >= 1):
            raise ValueError(f"Line {line_number}: out-of-range location {location!r}")
        # An empty FORM is valid for certain silent pronominal suffixes in QAC.
        # TAG and FEATURES, however, must always be present.
        if not tag or not features:
            raise ValueError(f"Line {line_number}: empty TAG or FEATURES field")
        rows.append((chapter, verse, word, segment, form, tag, features))
    if not header_seen:
        raise ValueError("The data header was not found")
    return raw, rows

def validate(path=SOURCE):
    raw, rows = read_source(path)
    locations = [(r[0], r[1], r[2], r[3]) for r in rows]
    if len(locations) != len(set(locations)):
        raise ValueError("Duplicate segment locations found")
    if locations != sorted(locations):
        raise ValueError("Segment locations are not in canonical order")

    segments_by_word = defaultdict(list)
    words_by_verse = defaultdict(set)
    verses = set()
    roots, lemmas = [], []
    for chapter, verse, word, segment, form, tag, features in rows:
        key = (chapter, verse, word)
        segments_by_word[key].append(segment)
        words_by_verse[(chapter, verse)].add(word)
        verses.add((chapter, verse))
        for feature in features.split("|"):
            if feature.startswith("ROOT:"):
                roots.append(feature[5:])
            elif feature.startswith("LEM:"):
                lemmas.append(feature[4:])

    for key, segments in segments_by_word.items():
        if segments != list(range(1, len(segments) + 1)):
            raise ValueError(f"Non-consecutive segments for word {key}: {segments}")
    for key, word_numbers in words_by_verse.items():
        ordered = sorted(word_numbers)
        if ordered != list(range(1, len(ordered) + 1)):
            raise ValueError(f"Non-consecutive word positions in verse {key}")

    stats = {
        "records": len(rows),
        "words": len(segments_by_word),
        "verses": len(verses),
        "chapters": len({chapter for chapter, _ in verses}),
        "root_annotations": len(roots),
        "unique_roots": len(set(roots)),
        "lemma_annotations": len(lemmas),
        "unique_lemmas": len(set(lemmas)),
    }
    expected = {
        "records": EXPECTED_RECORDS,
        "words": EXPECTED_WORDS,
        "verses": EXPECTED_VERSES,
        "chapters": 114,
    }
    for key, value in expected.items():
        if stats[key] != value:
            raise ValueError(f"{key}: expected {value}, found {stats[key]}")
    return stats

if __name__ == "__main__":
    source = Path(sys.argv[1]) if len(sys.argv) > 1 else SOURCE
    result = validate(source)
    for key, value in result.items():
        print(f"{key}: {value}")
    print("PASS: official morphology source structure and integrity checks")
