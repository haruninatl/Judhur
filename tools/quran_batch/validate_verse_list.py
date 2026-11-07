#!/usr/bin/env python3
"""Catch malformed entries in Judhur's hand-maintained Qur'an verse recall list."""
import re
import sys
from pathlib import Path

SOURCE = Path("app/src/main/java/com/judhur/app/QuranStudyData.kt")
START = "internal val starterQuranVerses = listOf("
VERSE = re.compile(r'^\s*QuranVerse\("([1-9][0-9]{0,2}):([1-9][0-9]{0,2}) · سورة [^"]+",\s*"')

def main() -> int:
    try:
        source = SOURCE.read_text(encoding="utf-8")
    except OSError as exc:
        print(f"FAIL: cannot read {SOURCE}: {exc}")
        return 1

    if START not in source:
        print(f"FAIL: could not find verse list declaration in {SOURCE}")
        return 1

    block = source.split(START, 1)[1].split("\n)", 1)[0]
    errors = []
    seen = set()
    count = 0

    for line_number, line in enumerate(block.splitlines(), start=1):
        stripped = line.strip()
        if not stripped:
            continue
        count += 1
        match = VERSE.match(line)
        if not match:
            errors.append(f"verse-list line {line_number}: malformed QuranVerse entry.")
            continue
        reference = f"{match.group(1)}:{match.group(2)}"
        if reference in seen:
            errors.append(f"verse-list line {line_number}: duplicate reference {reference}.")
        seen.add(reference)
        if not stripped.endswith(","):
            errors.append(f"verse-list line {line_number} ({reference}): missing trailing comma.")

    if count == 0:
        errors.append("verse list is empty or could not be read.")

    if errors:
        print("FAIL: Qur'an verse-list validation")
        for error in errors:
            print(f" - {error}")
        return 1

    print(f"PASS: {len(seen)} Qur'an verse entries; syntax separators and references are valid.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
