package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranFatihaVerseStudyTest {
    @Test
    fun alFatihaAddsSevenVerseRecallPromptsInOrder() {
        val selected = (1..7).map { "1:$it · سورة الفاتحة" }.toSet()
        val verses = starterQuranVerses.filter { it.reference in selected }

        assertEquals(7, verses.size)
        assertEquals((1..7).map { "1:$it · سورة الفاتحة" }, verses.map { it.reference })
        assertTrue(verses.all { it.arabic.isNotBlank() })
        assertEquals(7, buildQuranStudyPrompts(selected).size)
    }

    @Test
    fun alFatihaAppearsAsFirstSurahGroup() {
        val firstGroup = quranVersesGroupedBySurah().first()
        assertEquals((1..7).map { "1:$it · سورة الفاتحة" }, firstGroup.map { it.reference })
        assertTrue(firstGroup.all { it.reference.substringBefore(":") == "1" })
    }

    @Test
    fun completeVerseRecallCorpusHasAll114SurahsAnd6236Ayahs() {
        val references = starterQuranVerses.map { it.reference }
        val actualCounts = starterQuranVerses
            .groupBy { it.reference.substringBefore(":").toInt() }
            .mapValues { (_, verses) -> verses.size }

        assertEquals(6236, starterQuranVerses.size)
        assertEquals(114, quranSurahVerseCounts.size)
        assertEquals("Verse references must be unique", references.size, references.toSet().size)
        assertEquals(quranSurahVerseCounts, actualCounts)
        assertTrue(starterQuranVerses.all { it.arabic.isNotBlank() })

        quranSurahVerseCounts.forEach { (surah, count) ->
            val verseNumbers = starterQuranVerses
                .filter { it.reference.substringBefore(":").toInt() == surah }
                .map { it.reference.substringAfter(":").substringBefore(" ").toInt() }
            assertEquals("Missing or duplicated verse in surah $surah", (1..count).toList(), verseNumbers)
        }
    }

    @Test
    fun sourceFirstAyahRecordsPreserveBasmalaSeparatelyWhereRequired() {
        val alBaqarahFirst = starterQuranVerses.first { it.reference.startsWith("2:1 ") }
        val atTawbahFirst = starterQuranVerses.first { it.reference.startsWith("9:1 ") }
        val alFatihaFirst = starterQuranVerses.first { it.reference.startsWith("1:1 ") }

        assertEquals("الٓمٓ", alBaqarahFirst.arabic)
        assertNotNull(alBaqarahFirst.openingBasmala)
        assertTrue(alBaqarahFirst.sourceText.startsWith(alBaqarahFirst.openingBasmala + " "))
        assertNull(atTawbahFirst.openingBasmala)
        assertEquals(alFatihaFirst.arabic, alFatihaFirst.sourceText)
        assertNull(alFatihaFirst.openingBasmala)
    }

    @Test
    fun basmalaIsDisplayedSeparatelyInRecallPromptForSurahFirstAyah() {
        val prompt = buildQuranStudyPrompts(setOf("2:1 · سورة البقرة")).single()
        assertTrue(prompt.answer.startsWith("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ\n"))
        assertTrue(prompt.answer.endsWith("الٓمٓ"))
    }

    @Test
    fun verseRecallUsesPreviousAyahAsCueInsteadOfVerseNumber() {
        val prompt = buildQuranStudyPrompts(setOf("1:2 · سورة الفاتحة")).single()
        assertTrue(prompt.question.contains("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"))
        assertTrue(prompt.question.startsWith("Continue the recitation"))
        assertEquals("1:2 · سورة الفاتحة", prompt.detail)
        assertEquals("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", prompt.answer)
    }

    @Test
    fun firstAyahPromptUsesSurahNameAndPreservesOpeningBasmala() {
        val prompt = buildQuranStudyPrompts(setOf("2:1 · سورة البقرة")).single()
        assertTrue(prompt.question.contains("سورة البقرة"))
        assertTrue(!prompt.question.contains("2:1"))
        assertTrue(prompt.answer.startsWith("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ\n"))
        assertEquals("2:1 · سورة البقرة", prompt.detail)
    }
}
