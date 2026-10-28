package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MorphologyEngineTest {

    @Test
    fun normalizeArabicRemovesVowelsTatweelAndWhitespace() {
        assertEquals("كاتب", normalizeArabic(" كَاتِـب "))
    }

    @Test
    fun normalizeArabicNormalizesAlifVariantsAndMaqsura() {
        assertEquals("ايماني", normalizeArabic("إيمانى"))
        assertEquals("القران", normalizeArabic("ٱلْقُرْآن"))
    }

    @Test
    fun applyReplacesTemplateRadicalsWithRootLetters() {
        val pattern = MorphologyPattern("فَاعِل", "active participle")
        val result = MorphologyEngine.apply("كتب", pattern)

        assertEquals("كَاتِب", result?.form)
        assertEquals("كتب", result?.root)
        assertEquals("فَاعِل", result?.template)
    }

    @Test
    fun applyAcceptsRootWithVowelMarks() {
        val result = MorphologyEngine.apply("كُتُب", MorphologyPattern("فَاعِل", "active participle"))

        assertEquals("كَاتِب", result?.form)
    }

    @Test
    fun applyRejectsRootsThatAreNotTriliteral() {
        assertNull(MorphologyEngine.apply("كتبب", MorphologyPattern("فَعَلَ", "test")))
        assertNull(MorphologyEngine.apply("كت", MorphologyPattern("فَعَلَ", "test")))
    }

    @Test
    fun starterFormsContainsOneResultPerStarterPatternForTriliteralRoot() {
        assertEquals(
            MorphologyEngine.starterPatterns.size,
            MorphologyEngine.generateStarterForms("درس").size
        )
    }
}
