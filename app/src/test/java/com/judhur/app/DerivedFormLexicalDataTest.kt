package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DerivedFormLexicalDataTest {
    @Test
    fun خرجEntriesAreLinkedToTheirSpecificDerivedForms() {
        val expected = mapOf(
            1 to "خَرَجَ",
            2 to "خَرَّجَ",
            3 to "خَارَجَ",
            4 to "أَخْرَجَ",
            5 to "تَخَرَّجَ",
            6 to "تَخَارَجَ",
            8 to "اِخْتَرَجَ",
            9 to "اِخْرَجَّ",
            10 to "اِسْتَخْرَجَ"
        )
        expected.forEach { (form, verb) ->
            val entries = lexicalEntriesForDerivedForm("خَرَجَ", form)
            assertEquals(verb, entries.single().verb)
            assertTrue(entries.single().gloss.isNotBlank())
            assertTrue(entries.single().sourceName.isNotBlank())
            assertTrue(entries.single().sourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun علمEntriesAreLinkedToTheirSpecificDerivedForms() {
        val expected = mapOf(
            1 to "عَلِمَ",
            2 to "عَلَّمَ",
            3 to "عَالَمَ",
            4 to "أَعْلَمَ",
            5 to "تَعَلَّمَ",
            6 to "تَعَالَمَ",
            8 to "اعْتَلَمَ",
            10 to "اسْتَعْلَمَ"
        )
        expected.forEach { (form, verb) ->
            val entries = lexicalEntriesForDerivedForm("عَلِمَ", form)
            assertEquals(verb, entries.single().verb)
            assertTrue(entries.single().gloss.isNotBlank())
            assertTrue(entries.single().sourceName.isNotBlank())
            assertTrue(entries.single().sourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun نصرEntriesAreLinkedToTheirSpecificDerivedForms() {
        val expected = mapOf(
            1 to "نَصَرَ",
            2 to "نَصَّرَ",
            3 to "نَاصَرَ",
            5 to "تَنَصَّرَ",
            6 to "تَنَاصَرَ",
            8 to "اِنْتَصَرَ",
            10 to "اِسْتَنْصَرَ"
        )
        expected.forEach { (form, verb) ->
            val entries = lexicalEntriesForDerivedForm("نَصَرَ", form)
            assertEquals(verb, entries.single().verb)
            assertTrue(entries.single().gloss.isNotBlank())
            assertTrue(entries.single().sourceName.isNotBlank())
            assertTrue(entries.single().sourceUrl.startsWith("https://"))
        }
    }

    @Test
    fun unknownRootOrUnverifiedFormReturnsNoLexicalGuess() {
        assertTrue(lexicalEntriesForDerivedForm("علم", 7).isEmpty())
        assertTrue(lexicalEntriesForDerivedForm("نصر", 4).isEmpty())
        assertTrue(lexicalEntriesForDerivedForm("خرج", 7).isEmpty())
        assertTrue(lexicalEntriesForDerivedForm("abcخرج", 10).isEmpty())
    }

    @Test
    fun datasetDoesNotDuplicateRootAndFormPairs() {
        val keys = derivedFormLexicalEntries.map { it.root to it.formNumber }
        assertEquals(keys.size, keys.distinct().size)
    }
}
