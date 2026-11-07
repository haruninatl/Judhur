#!/usr/bin/env python3
"""Structural validation for the pinned Tanzil Uthmani 1.1 verse corpus."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parent
SOURCE = ROOT / "tanzil-uthmani-v1.1.txt"
METADATA = ROOT / "surah_metadata.json"
EXPECTED_TOTAL = 6236
BASMALA_MARKER = "سْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ "

def split_opening_basmala(text):
    index = text.find(BASMALA_MARKER)
    if not text.startswith("ب") or index < 1:
        return None
    end = index + len(BASMALA_MARKER) - 1
    return text[:end], text[end + 1:]

def load_rows():
    metadata = json.loads(METADATA.read_text(encoding="utf-8"))
    if len(metadata) != 114:
        raise ValueError(f"Expected 114 surahs in metadata, found {len(metadata)}")
    rows = []
    for line_number, line in enumerate(SOURCE.read_text(encoding="utf-8").splitlines(), 1):
        if not line or line.startswith("#"):
            continue
        parts = line.split("|", 2)
        if len(parts) != 3:
            raise ValueError(f"Malformed source row at line {line_number}")
        try:
            surah, ayah = int(parts[0]), int(parts[1])
        except ValueError as exc:
            raise ValueError(f"Invalid reference at line {line_number}") from exc
        text = parts[2]
        if not (1 <= surah <= 114) or ayah < 1 or not text.strip():
            raise ValueError(f"Invalid or empty verse at line {line_number}")
        rows.append((surah, ayah, text))
    return metadata, rows

def validate():
    raw = SOURCE.read_text(encoding="utf-8")
    required_notice = [
        "Tanzil Quran Text (Uthmani, Version 1.1)",
        "Copyright (C) 2007-2026 Tanzil Project",
        "License: Creative Commons Attribution 3.0",
        "CHANGING IT IS NOT ALLOWED",
        "https://tanzil.net/updates/"
    ]
    for item in required_notice:
        if item not in raw:
            raise ValueError(f"Missing required source notice text: {item}")
    metadata, rows = load_rows()
    if len(rows) != EXPECTED_TOTAL:
        raise ValueError(f"Expected {EXPECTED_TOTAL} verses, found {len(rows)}")
    if len({(s, a) for s, a, _ in rows}) != EXPECTED_TOTAL:
        raise ValueError("Duplicate verse reference found")
    if rows != sorted(rows, key=lambda row: (row[0], row[1])):
        raise ValueError("Verse rows are not in surah/ayah order")
    for item in metadata:
        surah, expected = item["number"], item["verseCount"]
        actual = [(a, text) for s, a, text in rows if s == surah]
        if len(actual) != expected:
            raise ValueError(f"Surah {surah}: expected {expected}, found {len(actual)}")
        if [a for a, _ in actual] != list(range(1, expected + 1)):
            raise ValueError(f"Surah {surah}: missing or non-consecutive ayah numbers")
        if any(not text.strip() for _, text in actual):
            raise ValueError(f"Surah {surah}: blank ayah text")
        first = actual[0][1]
        if surah not in (1, 9) and split_opening_basmala(first) is None:
            raise ValueError(f"Surah {surah}: expected basmala prefix in source ayah 1")
        if surah in (1, 9) and split_opening_basmala(first) is not None:
            raise ValueError(f"Surah {surah}: unexpected basmala prefix")
    print(f"Validated {len(rows)} verses across {len(metadata)} surahs.")

if __name__ == "__main__":
    validate()
