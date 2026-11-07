#!/usr/bin/env python3
"""Validate the generated full Qur'an verse recall bank against the pinned corpus manifest."""
import json
import re
import sys
from pathlib import Path

SOURCE = Path("app/src/main/java/com/judhur/app/QuranStudyData.kt")
METADATA = Path("tools/quran_corpus/surah_metadata.json")
VERSE = re.compile(r'^\s*QuranVerse\("([1-9][0-9]{0,2}):([1-9][0-9]{0,2}) · سورة [^"]+",\s*"')

def main() -> int:
    try:
        source = SOURCE.read_text(encoding="utf-8")
        metadata = json.loads(METADATA.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"FAIL: cannot read generated verse bank or metadata: {exc}")
        return 1

    seen = set()
    by_surah = {}
    errors = []
    for line_number, line in enumerate(source.splitlines(), start=1):
        match = VERSE.match(line)
        if not match:
            continue
        surah, ayah = int(match.group(1)), int(match.group(2))
        reference = (surah, ayah)
        if reference in seen:
            errors.append(f"line {line_number}: duplicate reference {surah}:{ayah}")
        seen.add(reference)
        by_surah.setdefault(surah, []).append(ayah)

    if len(seen) != 6236:
        errors.append(f"expected 6,236 generated verse entries, found {len(seen)}")
    if len(by_surah) != 114:
        errors.append(f"expected 114 surahs, found {len(by_surah)}")

    for item in metadata:
        surah, expected = item["number"], item["verseCount"]
        actual = by_surah.get(surah, [])
        if actual != list(range(1, expected + 1)):
            errors.append(f"surah {surah}: expected ayahs 1..{expected}, found {len(actual)} entries or a sequence gap")

    if errors:
        print("FAIL: generated Qur'an verse-list validation")
        for error in errors:
            print(f" - {error}")
        return 1

    print("PASS: generated Qur'an verse bank contains all 6,236 unique ayahs across 114 complete surahs.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
