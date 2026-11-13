package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Boundary tests for roots that carry overlapping morphological features.
 * The analyzer reports spelling-based study hints, not a complete lexical diagnosis.
 */
class MorphologyEdgeCasesTest {

    @Test
    fun doubledWeakRootRetainsBothFeatures() {
        val analysis = MorphologyEngine.analyzeRoot("حيي")

        assertTrue(analysis.isTriliteral)
        assertTrue(analysis.hasWeakRadical)
        assertTrue(analysis.isDoubled)
        assertEquals(WeakRootType.LAFIF_MAQRUN, analysis.weakRootType)
        assertEquals(RootClass.WEAK, analysis.primaryClass)
        assertTrue(analysis.features.contains("Weak radical"))
        assertTrue(analysis.features.contains("Doubled"))
        assertNull(MorphologyEngine.apply("حيي", MorphologyEngine.starterPatterns.first()))
    }

    @Test
    fun hamzatedDefectiveRootRetainsBothFeatures() {
        val analysis = MorphologyEngine.analyzeRoot("رءي")

        assertTrue(analysis.isTriliteral)
        assertTrue(analysis.hasHamza)
        assertTrue(analysis.hasWeakRadical)
        assertFalse(analysis.isDoubled)
        assertEquals(WeakRootType.DEFECTIVE, analysis.weakRootType)
        assertEquals(RootClass.HAMZATED, analysis.primaryClass)
        assertTrue(analysis.features.contains("Hamzated"))
        assertTrue(analysis.features.contains("Weak radical"))
        assertNull(MorphologyEngine.apply("رءي", MorphologyEngine.starterPatterns.first()))
    }

    @Test
    fun surfaceAlifIsNotMisclassifiedAsAnUnderlyingWeakRadical() {
        val analysis = MorphologyEngine.analyzeRoot("قال")

        assertTrue(analysis.isTriliteral)
        assertFalse(analysis.hasWeakRadical)
        assertTrue(analysis.hasNonCanonicalWeakSpelling)
        assertTrue(analysis.requiresRootRecovery)
        assertNull(analysis.weakRootType)
        assertEquals(RootClass.UNRESOLVED_ROOT, analysis.primaryClass)
        assertNull(MorphologyEngine.apply("قال", MorphologyEngine.starterPatterns.first()))
    }

    @Test
    fun canonicalRootLettersClassifyWeakPositionWithoutSurfaceAlifGuessing() {
        assertEquals(WeakRootType.HOLLOW, MorphologyEngine.analyzeRoot("قول").weakRootType)
        assertEquals(WeakRootType.DEFECTIVE, MorphologyEngine.analyzeRoot("رمي").weakRootType)
        assertTrue(MorphologyEngine.analyzeRoot("رمي").hasWeakRadical)
    }

    @Test
    fun unsupportedCharactersCannotBecomeRadicals() {
        assertEquals("كتب", MorphologyEngine.normalizeRootLetters(" كَتـبٌ! "))
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("ك🙂ب"))
    }
}
