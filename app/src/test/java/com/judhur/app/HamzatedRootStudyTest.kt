package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HamzatedRootStudyTest {

    @Test
    fun curatedHamzatedExamplesShowImperativeHamzaOmissionForReviewedRoots() {
        val akhadha = MorphologyEngine.curatedHamzatedExamples("أخذ")
        val akala = MorphologyEngine.curatedHamzatedExamples("أكل")

        assertEquals(listOf("أَخَذَ", "يَأْخُذُ", "خُذْ", "أَخْذٌ"), akhadha.map { it.form })
        assertEquals(listOf("أَكَلَ", "يَأْكُلُ", "كُلْ", "أَكْلٌ"), akala.map { it.form })
        assertTrue((akhadha + akala).all { it.label.isNotBlank() && it.note.isNotBlank() })
    }

    @Test
    fun hamzatedExamplesAreNotGeneralizedToUnsupportedRoots() {
        assertTrue(MorphologyEngine.curatedHamzatedExamples("سأل").isEmpty())
        assertTrue(MorphologyEngine.curatedHamzatedExamples("كتب").isEmpty())
        assertTrue(MorphologyEngine.curatedHamzatedExamples("abcأكل").isEmpty())
        assertEquals(null, MorphologyEngine.hamzatedImperativeExplanation("سأل"))
    }

    @Test
    fun hamzatedRootSearchFindsRootsAndCuratedWords() {
        assertEquals("أخذ", findRootForSearch("أخذ")?.letters)
        assertEquals("أخذ", findRootForSearch("خُذْ")?.letters)
        assertEquals("أكل", findRootForSearch("أكل")?.letters)
        assertEquals("أكل", findRootForSearch("كُلْ")?.letters)
    }

    @Test
    fun hamzatedRootsRemainClassifiedAsHamzated() {
        assertEquals(RootClass.HAMZATED, MorphologyEngine.classifyRoot("أخذ"))
        assertEquals(RootClass.HAMZATED, MorphologyEngine.classifyRoot("أكل"))
    }
}
