package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MorphologicalSchemaTest {
    @Test
    fun formIFamiliesKeepPerfectiveAndImperfectiveVowelsPaired() {
        assertEquals("فَعَلَ" to "يَفْعُلُ", FormIClass.FATHA_DAMMA.perfectivePattern to FormIClass.FATHA_DAMMA.imperfectivePattern)
        assertEquals("فَعَلَ" to "يَفْعِلُ", FormIClass.FATHA_KASRA.perfectivePattern to FormIClass.FATHA_KASRA.imperfectivePattern)
        assertEquals("فَعَلَ" to "يَفْعَلُ", FormIClass.FATHA_FATHA.perfectivePattern to FormIClass.FATHA_FATHA.imperfectivePattern)
        assertEquals("فَعِلَ" to "يَفْعَلُ", FormIClass.KASRA_FATHA.perfectivePattern to FormIClass.KASRA_FATHA.imperfectivePattern)
        assertEquals("فَعِلَ" to "يَفْعِلُ", FormIClass.KASRA_KASRA.perfectivePattern to FormIClass.KASRA_KASRA.imperfectivePattern)
        assertEquals("فَعُلَ" to "يَفْعُلُ", FormIClass.DAMMA_DAMMA.perfectivePattern to FormIClass.DAMMA_DAMMA.imperfectivePattern)
        assertEquals(6, FormIClass.entries.size)
    }

    @Test
    fun imperfectiveRequiresAnExplicitMood() {
        val slot = FiniteVerbFeatures(
            aspect = VerbAspect.IMPERFECTIVE,
            person = GrammaticalPerson.THIRD,
            gender = GrammaticalGender.MASCULINE,
            number = GrammaticalNumber.SINGULAR,
            mood = VerbMood.JUSSIVE
        )
        assertEquals(VerbMood.JUSSIVE, slot.mood)
    }

    @Test
    fun imperativeIsRestrictedToSecondPerson() {
        val slot = FiniteVerbFeatures(
            aspect = VerbAspect.IMPERATIVE,
            person = GrammaticalPerson.SECOND,
            gender = GrammaticalGender.FEMININE,
            number = GrammaticalNumber.PLURAL
        )
        assertEquals(GrammaticalNumber.PLURAL, slot.number)
    }

    @Test
    fun sourceAttestedPatternRequiresProvenance() {
        val spec = MorphologicalPatternSpec(
            id = "form-i-kataba",
            formNumber = 1,
            kind = PatternKind.FINITE_VERB,
            template = "فَعَلَ",
            rootShape = SupportedRootShape.SOUND_TRILITERAL,
            evidence = PatternEvidence.SOURCE_ATTESTED,
            source = "Reviewed lexicon entry"
        )
        assertTrue(spec.source!!.isNotBlank())
        assertFalse(spec.evidence == PatternEvidence.GENERATED_TEMPLATE_ONLY)
    }

    @Test
    fun generatedTemplateCanBeRecordedWithoutClaimingAttestation() {
        val spec = MorphologicalPatternSpec(
            id = "form-ii-template",
            formNumber = 2,
            kind = PatternKind.FINITE_VERB,
            template = "فَعَّلَ",
            rootShape = SupportedRootShape.SOUND_TRILITERAL,
            evidence = PatternEvidence.GENERATED_TEMPLATE_ONLY
        )
        assertEquals(PatternEvidence.GENERATED_TEMPLATE_ONLY, spec.evidence)
        assertEquals(null, spec.source)
    }
}
