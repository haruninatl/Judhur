package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerbalNounLexiconTest {
    private fun entry(
        id: String,
        root: String,
        lemma: String,
        pattern: String
    ) = VerbalNounLexicalEntry(
        id = id,
        root = root,
        lemma = lemma,
        pattern = pattern,
        meaning = "reviewed test gloss",
        sourceName = "Test lexicon",
        sourceReference = "test://entry/$id"
    )

    @Test
    fun oneRootCanRetainMultipleAttestedVerbalNouns() {
        val lexicon = VerbalNounLexicon(
            listOf(
                entry("kataba-kitabah", "كتب", "كِتَابَة", "فِعَالَة"),
                entry("kataba-katb", "كتب", "كَتْب", "فَعْل")
            )
        )

        val results = lexicon.forRoot("كتب")
        assertEquals(2, results.size)
        assertEquals(listOf("كِتَابَة", "كَتْب"), results.map { it.lemma })
    }

    @Test
    fun rootLookupIgnoresArabicVowelMarks() {
        val lexicon = VerbalNounLexicon(
            listOf(entry("nasr", "نَصَرَ", "نَصْر", "فَعْل"))
        )

        assertEquals(1, lexicon.forRoot("نصر").size)
    }

    @Test
    fun sourceProvenanceIsRequiredForEveryLexicalEntry() {
        try {
            VerbalNounLexicalEntry(
                id = "missing-source",
                root = "كتب",
                lemma = "كِتَابَة",
                pattern = "فِعَالَة",
                meaning = "writing",
                sourceName = "",
                sourceReference = ""
            )
            throw AssertionError("Expected missing provenance to be rejected.")
        } catch (_: IllegalArgumentException) {
            // Expected: lexical claims must have traceable provenance.
        }
    }

    @Test
    fun duplicateEntryIdsAreRejectedButDifferentEntriesForOneRootAreAllowed() {
        val entries = listOf(
            entry("one", "كتب", "كِتَابَة", "فِعَالَة"),
            entry("two", "كتب", "كَتْب", "فَعْل")
        )
        assertEquals(2, VerbalNounLexicon(entries).forRoot("كتب").size)

        try {
            VerbalNounLexicon(entries + entries.first())
            throw AssertionError("Expected duplicate IDs to be rejected.")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }

    @Test
    fun unknownRootsReturnNoInventedVerbalNouns() {
        val lexicon = VerbalNounLexicon()
        assertTrue(lexicon.forRoot("كتب").isEmpty())
    }
}
