package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranFatihaVerseStudyTest {
    @Test
    fun alFatihaAddsSevenVerseRecallPromptsInOrder() {
        val references = (1..7).map { "$it:1 · سورة الفاتحة" }.toSet()
        val selected = (1..7).map { "1:$it · سورة الفاتحة" }.toSet()
        val verses = starterQuranVerses.filter { it.reference in selected }

        assertEquals(7, verses.size)
        assertEquals((1..7).map { "1:$it · سورة الفاتحة" }, verses.map { it.reference })
        assertTrue(verses.all { it.arabic.isNotBlank() })
        assertEquals(7, buildQuranStudyPrompts(selected).size)
    }

    @Test
    fun alFatihaAppearsAsFirstSurahGroupWithoutChangingExistingGroups() {
        val firstGroup = quranVersesGroupedBySurah().first()

        assertEquals(
            (1..7).map { "1:$it · سورة الفاتحة" },
            firstGroup.map { it.reference }
        )
        assertTrue(firstGroup.all { it.reference.substringBefore(":") == "1" })
    }
    @Test
    fun verseRecallBankHasCompleteUniqueVerseSequencesForEveryIncludedSurah() {
        val expectedVerseCounts = linkedMapOf(
            "1" to 7,
            "112" to 4,
            "113" to 5,
            "114" to 6,
            "108" to 3,
            "111" to 5,
            "103" to 3,
            "99" to 8,
            "100" to 11,
            "101" to 11,
            "102" to 8,
            "105" to 5,
            "106" to 4,
            "107" to 7,
            "97" to 5,
            "98" to 8,
            "96" to 19
        )
        val references = starterQuranVerses.map { it.reference }
        val actualVerseCounts = starterQuranVerses
            .groupBy { it.reference.substringBefore(":") }
            .mapValues { (_, verses) -> verses.size }

        assertEquals(expectedVerseCounts, actualVerseCounts)
        assertEquals("Verse references must be unique", references.size, references.toSet().size)
        assertTrue(starterQuranVerses.all { it.arabic.isNotBlank() })

        expectedVerseCounts.forEach { (surah, count) ->
            val verseNumbers = starterQuranVerses
                .filter { it.reference.substringBefore(":") == surah }
                .map { it.reference.substringAfter(":").substringBefore(" ").toInt() }
                .sorted()

            assertEquals("Missing or duplicated verse in surah $surah", (1..count).toList(), verseNumbers)
        }
    }
}
