package com.judhur.app

/**
 * Meanings are curated separately from generated spellings.
 * Each line states whether its explanation is dictionary-backed or a
 * grammatical interpretation of an attested verb sense.
 */
internal data class FormMeaning(
    val meaning: String,
    val basis: String
)

internal data class DerivedFormInflectionMeanings(
    val root: String,
    val formNumber: Int,
    val past: FormMeaning,
    val present: FormMeaning,
    val verbalNoun: FormMeaning,
    val activeParticiple: FormMeaning,
    val passiveParticiple: FormMeaning,
    val note: String
)

/**
 * First reviewed example: Form II of خرج.
 *
 * The dictionary explicitly defines خَرَّجَ. The remaining inflection
 * explanations are marked as grammatical interpretations unless independently
 * established as lexical entries; a generated pattern is not proof of usage.
 */
private val derivedFormInflectionMeanings = listOf(
    DerivedFormInflectionMeanings(
        root = "خرج",
        formNumber = 2,
        past = FormMeaning(
            meaning = "He trained or taught someone; he traced a hadith to its sources.",
            basis = "Dictionary meaning of the verb"
        ),
        present = FormMeaning(
            meaning = "He trains or teaches someone; he traces a hadith to its sources.",
            basis = "Present-tense reading of the attested verb"
        ),
        verbalNoun = FormMeaning(
            meaning = "Training or teaching; tracing a hadith to its sources.",
            basis = "Grammatical meaning of the verbal noun pattern"
        ),
        activeParticiple = FormMeaning(
            meaning = "One who trains or teaches. In hadith studies: one who traces a report to its sources.",
            basis = "Grammatical agent meaning; specialist sense is context-dependent"
        ),
        passiveParticiple = FormMeaning(
            meaning = "Someone or something that has been trained or taught.",
            basis = "Literal passive interpretation; not verified here as a separate dictionary entry"
        ),
        note = "The dictionary also records other uses of خَرَّجَ, including indicating where a text occurs in different sources and assigning a person to different disciplines or crafts. The English meaning must be read in context."
    )
)

internal fun inflectionMeaningsForDerivedForm(
    root: String,
    formNumber: Int
): DerivedFormInflectionMeanings? {
    val analysis = MorphologyEngine.analyzeRoot(root)
    if (!analysis.isTriliteral) return null
    return derivedFormInflectionMeanings.firstOrNull {
        it.root == analysis.root && it.formNumber == formNumber
    }
}
