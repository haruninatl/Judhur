package com.judhur.app

import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWordStudyProvenanceTest {
    @Test
    fun provenanceDistinguishesCorpusCheckedAndManuallyCuratedEntries() {
        val corpusEntry = starterQuranWordStudy.first { it.reference.startsWith("112:") }
        val curatedEntry = starterQuranWordStudy.first { it.reference.startsWith("108:") }

        assertTrue(corpusEntry.sourceNote.contains("Quranic Arabic Corpus"))
        assertTrue(corpusEntry.sourceNote.contains("app-authored study aid"))
        assertTrue(curatedEntry.sourceNote.contains("manually curated"))
        assertTrue(curatedEntry.sourceNote.contains("Quran.com"))
    }

    @Test
    fun generatedWordStudyPromptsCarryTheirEntryProvenance() {
        val selected = setOf("108:1 · سورة الكوثر", "112:1 · سورة الإخلاص")
        val prompts = buildQuranWordStudyPrompts(selected)

        assertTrue(prompts.any { it.detail.contains("Quranic Arabic Corpus") })
        assertTrue(prompts.any { it.detail.contains("manually curated") })
    }
}
