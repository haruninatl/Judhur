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

    @Test
    fun soundRootPrototypeUsesTheExplicitlySelectedFormIClass() {
        val kataba = SoundRootFormIPrototype.generate("كتب", FormIClass.FATHA_DAMMA)!!
        assertEquals("كَتَبَ", kataba.perfectiveThirdMasculineSingular)
        assertEquals("يَكْتُبُ", kataba.imperfectiveIndicativeThirdMasculineSingular)
        assertEquals(PatternEvidence.GENERATED_TEMPLATE_ONLY, kataba.evidence)

        val fataha = SoundRootFormIPrototype.generate("فتح", FormIClass.FATHA_FATHA)!!
        assertEquals("فَتَحَ", fataha.perfectiveThirdMasculineSingular)
        assertEquals("يَفْتَحُ", fataha.imperfectiveIndicativeThirdMasculineSingular)

        val alima = SoundRootFormIPrototype.generate("علم", FormIClass.KASRA_FATHA)!!
        assertEquals("عَلِمَ", alima.perfectiveThirdMasculineSingular)
        assertEquals("يَعْلَمُ", alima.imperfectiveIndicativeThirdMasculineSingular)
    }

    @Test
    fun soundRootPrototypeRefusesRootsOutsideItsSupportedScope() {
        assertEquals(null, SoundRootFormIPrototype.generate("قول", FormIClass.FATHA_DAMMA))
        assertEquals(null, SoundRootFormIPrototype.generate("أكل", FormIClass.FATHA_DAMMA))
        assertEquals(null, SoundRootFormIPrototype.generate("مدد", FormIClass.FATHA_DAMMA))
    }

    @Test
    fun soundRootFormIImperativeGeneratesFiveSecondPersonForms() {
        val forms = SoundRootFormIImperativeConjugator.generate(
            "كتب", FormIClass.FATHA_DAMMA
        )
        assertEquals(5, forms.size)
        assertEquals(
            listOf("اُكْتُبْ", "اُكْتُبَا", "اُكْتُبُوا", "اُكْتُبِي", "اُكْتُبْنَ"),
            forms.map { it.surface }
        )
        assertEquals(
            listOf(
                GrammaticalNumber.SINGULAR,
                GrammaticalNumber.DUAL,
                GrammaticalNumber.PLURAL,
                GrammaticalNumber.SINGULAR,
                GrammaticalNumber.PLURAL
            ),
            forms.map { it.features.number }
        )
        assertTrue(forms.all { it.features.aspect == VerbAspect.IMPERATIVE })
        assertTrue(forms.all { it.features.person == GrammaticalPerson.SECOND })
    }

    @Test
    fun imperativeHamzatAlWaslVowelFollowsFormIImperfectiveClass() {
        val damma = SoundRootFormIImperativeConjugator.generate(
            "نصر", FormIClass.FATHA_DAMMA
        )
        val kasra = SoundRootFormIImperativeConjugator.generate(
            "ضرب", FormIClass.FATHA_KASRA
        )
        val fatha = SoundRootFormIImperativeConjugator.generate(
            "فتح", FormIClass.FATHA_FATHA
        )
        assertEquals("اُنْصُرْ", damma.first().surface)
        assertEquals("اِضْرِبْ", kasra.first().surface)
        assertEquals("اِفْتَحْ", fatha.first().surface)
    }

    @Test
    fun imperativeConjugatorRejectsUnsupportedRootShapes() {
        assertTrue(
            SoundRootFormIImperativeConjugator.generate(
                "قول", FormIClass.FATHA_DAMMA
            ).isEmpty()
        )
    }


    @Test
    fun soundRootFormIParticiplesGenerateActiveAndPassivePatterns() {
        val kataba = SoundRootFormIParticipleGenerator.generate("كتب")
        assertEquals(2, kataba.size)
        assertEquals(PatternKind.ACTIVE_PARTICIPLE, kataba[0].kind)
        assertEquals("كَاتِب", kataba[0].surface)
        assertEquals(PatternKind.PASSIVE_PARTICIPLE, kataba[1].kind)
        assertEquals("مَكْتُوب", kataba[1].surface)
        assertTrue(kataba.all { it.evidence == PatternEvidence.GENERATED_TEMPLATE_ONLY })

        val fataha = SoundRootFormIParticipleGenerator.generate("فتح")
        assertEquals("فَاتِح", fataha[0].surface)
        assertEquals("مَفْتُوح", fataha[1].surface)
    }

    @Test
    fun participlePatternsDoNotAddSyntacticCaseEndings() {
        val forms = SoundRootFormIParticipleGenerator.generate("درس")
        assertEquals("دَارِس", forms[0].surface)
        assertEquals("مَدْرُوس", forms[1].surface)
        assertFalse(forms.any { it.surface.endsWith("ٌ") || it.surface.endsWith("ٍ") || it.surface.endsWith("ً") })
    }

    @Test
    fun participleGeneratorRejectsUnsupportedRootShapes() {
        assertTrue(SoundRootFormIParticipleGenerator.generate("قول").isEmpty())
        assertTrue(SoundRootFormIParticipleGenerator.generate("أكل").isEmpty())
        assertTrue(SoundRootFormIParticipleGenerator.generate("مدد").isEmpty())
    }

}
