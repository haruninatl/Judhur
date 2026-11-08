package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewedVerbalNounDataTest {
    @Test
    fun kitabRootRetainsAllThreeDictionaryListedVerbalNouns() {
        val entries = reviewedVerbalNounLexicon.forRoot("كتب")

        assertEquals(listOf("كَتْب", "كِتَاب", "كِتَابَة"), entries.map { it.lemma })
        assertTrue(entries.all { it.sourceName.contains("Cairo Arabic Language Academy") })
        assertTrue(entries.all { it.sourceReference.endsWith("/كتب") })
    }

    @Test
    fun ilmRootIncludesOnlyTheAttestedMasdarForTheKnowingSense() {
        val entries = reviewedVerbalNounLexicon.forRoot("علم")

        assertEquals(listOf("عِلْم"), entries.map { it.lemma })
        assertEquals("فِعْل", entries.single().pattern)
    }

    @Test
    fun nasrRootPreservesBothAttestedMasdars() {
        val entries = reviewedVerbalNounLexicon.forRoot("نصر")

        assertEquals(listOf("نَصْر", "نُصْرَة"), entries.map { it.lemma })
        assertEquals(listOf("فَعْل", "فُعْلَة"), entries.map { it.pattern })
    }

    @Test
    fun newlyReviewedRootsRetainAcademyVerbalNouns() {
        assertEquals(listOf("فَتْح"), reviewedVerbalNounLexicon.forRoot("فتح").map { it.lemma })
        assertEquals(listOf("دُخُول"), reviewedVerbalNounLexicon.forRoot("دخل").map { it.lemma })
        assertEquals(listOf("حُرُوج"), reviewedVerbalNounLexicon.forRoot("خرج").map { it.lemma })
        assertEquals(listOf("حَسَد", "حُسُود"), reviewedVerbalNounLexicon.forRoot("حسد").map { it.lemma })
    }

    @Test
    fun everyBundledVerbalNounHasSourceProvenance() {
        assertTrue(reviewedVerbalNounLexicon.all().isNotEmpty())
        assertTrue(reviewedVerbalNounLexicon.all().all {
            it.sourceName.isNotBlank() && it.sourceReference.startsWith("https://")
        })
    }
}
