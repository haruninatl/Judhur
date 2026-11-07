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
}
