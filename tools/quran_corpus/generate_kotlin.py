#!/usr/bin/env python3
"""Generate Kotlin from the pinned Tanzil source without editing source text."""
from pathlib import Path
import json
import sys

ROOT = Path(__file__).resolve().parent
APP_FILE = ROOT.parents[1] / "app/src/main/java/com/judhur/app/QuranStudyData.kt"
sys.path.insert(0, str(ROOT))
from validate_corpus import load_rows, split_opening_basmala, validate

def k(value):
    return json.dumps(value, ensure_ascii=False)

def generate():
    validate()
    metadata, rows = load_rows()
    by_surah = {s: [] for s in range(1, 115)}
    for row in rows:
        by_surah[row[0]].append(row)
    out = [
        "package com.judhur.app", "",
        "/**",
        " * Qur'an verse recall corpus generated from Tanzil Uthmani text, Version 1.1.",
        " *",
        " * Copyright (C) 2007-2026 Tanzil Project",
        " * License: Creative Commons Attribution 3.0",
        " *",
        " * Original source records are preserved verbatim in sourceText. The opening",
        " * basmala is exposed separately from numbered ayahs where Tanzil prefixes it.",
        " * See tools/quran_corpus/README.md and the original source notice.",
        " */", "",
        "internal data class QuranVerse(",
        "    val reference: String,",
        "    val arabic: String,",
        "    val sourceText: String = arabic,",
        "    val openingBasmala: String? = null",
        ")", ""
    ]
    for surah in range(1, 115):
        name = metadata[surah - 1]["name"]
        out.append(f"private fun quranSurah{surah:03d}(): List<QuranVerse> = listOf(")
        for _, ayah, source_text in by_surah[surah]:
            reference = f"{surah}:{ayah} · سورة {name}"
            split = split_opening_basmala(source_text) if ayah == 1 and surah not in (1, 9) else None
            if split:
                opening, body = split
                out.append(
                    f"    QuranVerse({k(reference)}, {k(body)}, "
                    f"sourceText = {k(source_text)}, openingBasmala = {k(opening)}),"
                )
            else:
                out.append(f"    QuranVerse({k(reference)}, {k(source_text)}),")
        out.extend([")", ""])
    out.extend([
        "/** Complete offline verse recall bank: 114 surahs, 6,236 ayahs. */",
        "internal val starterQuranVerses: List<QuranVerse> by lazy {",
        "    buildList {"
    ])
    for surah in range(1, 115):
        out.append(f"        addAll(quranSurah{surah:03d}())")
    out.extend(["    }", "}", "",
                "internal val quranSurahVerseCounts: Map<Int, Int> = linkedMapOf("])
    for item in metadata:
        out.append(f"    {item['number']} to {item['verseCount']},")
    out.extend([
        ")", "",
        "/** Keeps the complete corpus grouped in canonical surah order. */",
        "internal fun quranVersesGroupedBySurah(): List<List<QuranVerse>> =",
        '    starterQuranVerses.groupBy { it.reference.substringBefore(":") }.values.toList()',
        "",
        "internal fun buildQuranStudyPrompts(selectedReferences: Set<String>): List<StudyPrompt> {",
        "    val previousVerseByReference = quranVersesGroupedBySurah().flatMap { surah ->",
        "        surah.zipWithNext().map { (previous, current) -> current.reference to previous }",
        "    }.toMap()",
        "",
        "    return starterQuranVerses",
        "        .filter { it.reference in selectedReferences }",
        "        .map { verse ->",
        "            val previousVerse = previousVerseByReference[verse.reference]",
        '            val surahName = verse.reference.substringAfter("·").trim()',
        "            val question = if (previousVerse == null) {",
        '                "Recite the opening ayah of $surahName from memory."',
        "            } else {",
        '                "Continue the recitation after this ayah:\\n\\n${previousVerse.arabic}"',
        "            }",
        "            StudyPrompt(",
        "                kind = \"QUR'AN VERSE\",",
        "                question = question,",
        '                answer = verse.openingBasmala?.let { it + "\\n" + verse.arabic } ?: verse.arabic,',
        "                detail = verse.reference",
        "            )",
        "        }",
        "}", ""
    ])
    APP_FILE.parent.mkdir(parents=True, exist_ok=True)
    APP_FILE.write_text("\n".join(out), encoding="utf-8")
    print(f"Generated {APP_FILE} from {len(rows)} source verses.")

if __name__ == "__main__":
    generate()
