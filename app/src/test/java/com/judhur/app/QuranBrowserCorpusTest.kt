package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranBrowserCorpusTest {
    @Test
    fun browserGroupsAll114SurahsInCanonicalOrder() {
        val groups = quranVersesGroupedBySurah()
        assertEquals(114, groups.size)
        assertEquals("1", groups.first().first().reference.substringBefore(":"))
        assertEquals("114", groups.last().first().reference.substringBefore(":"))
        assertEquals(6236, groups.sumOf { it.size })
    }

    @Test
    fun surahGroupsExposeArabicNamesAndVerseReferencesForSearch() {
        val groups = quranVersesGroupedBySurah()
        assertTrue(groups.any { it.first().reference.contains("سورة البقرة") })
        assertTrue(groups.flatten().any { it.reference.startsWith("2:255 ") })
    }
}
