package com.judhur.app

internal data class DerivedFormStudy(
    val number: Int, val name: String, val past: String, val present: String,
    val verbalNoun: String, val activeParticiple: String, val passiveParticiple: String, val note: String
)

internal val derivedFormStudies = listOf(
    DerivedFormStudy(1, "Form I · مُجَرَّد", "فَعَلَ / فَعِلَ / فَعُلَ", "يَفْعَلُ / يَفْعِلُ / يَفْعُلُ", "Multiple سماعي patterns", "فَاعِل", "مَفْعُول", "The basic form. Past and present vowel patterns, and the verbal noun, must be learned from lexical usage; they cannot be predicted from the root alone."),
    DerivedFormStudy(2, "Form II · تَفْعِيل", "فَعَّلَ", "يُفَعِّلُ", "تَفْعِيل", "مُفَعِّل", "مُفَعَّل", "Often conveys causing, intensification, or repeated action. Actual meaning depends on the verb."),
    DerivedFormStudy(3, "Form III · مُفَاعَلَة", "فَاعَلَ", "يُفَاعِلُ", "مُفَاعَلَة / فِعَال", "مُفَاعِل", "مُفَاعَل", "Often indicates interaction or participation, but does not always mean two parties are involved."),
    DerivedFormStudy(4, "Form IV · إِفْعَال", "أَفْعَلَ", "يُفْعِلُ", "إِفْعَال", "مُفْعِل", "مُفْعَل", "Often causative or transitive. The initial hamzah is part of the form."),
    DerivedFormStudy(5, "Form V · تَفَعُّل", "تَفَعَّلَ", "يَتَفَعَّلُ", "تَفَعُّل", "مُتَفَعِّل", "مُتَفَعَّل", "Often reflexive or resultative in relation to Form II, though lexical meanings vary."),
    DerivedFormStudy(6, "Form VI · تَفَاعُل", "تَفَاعَلَ", "يَتَفَاعَلُ", "تَفَاعُل", "مُتَفَاعِل", "مُتَفَاعَل", "Often reciprocal or mutual in relation to Form III; this is a tendency, not a translation rule."),
    DerivedFormStudy(7, "Form VII · اِنْفِعَال", "اِنْفَعَلَ", "يَنْفَعِلُ", "اِنْفِعَال", "مُنْفَعِل", "مُنْفَعَل", "Often passive-like or resultative. Its use is restricted with some roots."),
    DerivedFormStudy(8, "Form VIII · اِفْتِعَال", "اِفْتَعَلَ", "يَفْتَعِلُ", "اِفْتِعَال", "مُفْتَعِل", "مُفْتَعَل", "The ت infix can assimilate or change with certain radicals; this is the underlying teaching pattern."),
    DerivedFormStudy(9, "Form IX · اِفْعِلَال", "اِفْعَلَّ", "يَفْعَلُّ", "اِفْعِلَال", "مُفْعَلّ", "—", "Commonly associated with colours and physical qualities. It is limited in use; no regular passive participle is supplied here."),
    DerivedFormStudy(10, "Form X · اِسْتِفْعَال", "اِسْتَفْعَلَ", "يَسْتَفْعِلُ", "اِسْتِفْعَال", "مُسْتَفْعِل", "مُسْتَفْعَل", "Often seeking, requesting, or considering something to have a quality; lexical meaning must still be checked.")
)

internal fun formStudyByNumber(number: Int): DerivedFormStudy? =
    derivedFormStudies.firstOrNull { it.number == number }


/**
 * Applies slash-separated وزن templates to sound triliteral roots.
 * The final radical may repeat in the Form IX verbal-noun pattern.
 * Other malformed or unsupported templates are omitted rather than guessed.
 */
internal fun applyDerivedFormPattern(root: String, patternText: String): List<String> {
    val analysis = MorphologyEngine.analyzeRoot(root)
    if (!analysis.isTriliteral || analysis.primaryClass != RootClass.SOUND_TRILITERAL) {
        return emptyList()
    }
    return patternText.split("/")
        .map { it.trim() }
        .filter { it.isNotBlank() && it != "—" }
        .mapNotNull { template ->
            val counts = listOf('ف', 'ع', 'ل').associateWith { slot ->
                template.count { it == slot }
            }
            when {
                counts['ف'] == 1 && counts['ع'] == 1 && counts['ل'] == 1 ->
                    MorphologyEngine.apply(analysis.root, MorphologyPattern(template, "Derived-form study pattern"))?.form
                counts['ف'] == 1 && counts['ع'] == 1 && counts['ل'] == 2 ->
                    template.map { character ->
                        when (character) {
                            'ف' -> analysis.root[0]
                            'ع' -> analysis.root[1]
                            'ل' -> analysis.root[2]
                            else -> character
                        }
                    }.joinToString("")
                else -> null
            }
        }
}
