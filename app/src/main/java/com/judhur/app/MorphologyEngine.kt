package com.judhur.app

/**
 * Applies Arabic morphological templates to sound triliteral roots.
 *
 * This is a teaching aid, not a lexical dictionary or a complete conjugator.
 * It does not determine whether a generated form is an attested word or what
 * that word means. Weak roots and other irregular classes need dedicated rules.
 */
internal data class MorphologyPattern(
    val template: String,
    val description: String
)

internal data class PatternResult(
    val root: String,
    val template: String,
    val form: String,
    val description: String
)

internal object MorphologyEngine {
    val starterPatterns = listOf(
        MorphologyPattern("فَعَلَ", "Basic Form I past pattern (one of several vowel patterns)"),
        MorphologyPattern("فَعِلَ", "Form I past pattern with kasrah on the middle radical"),
        MorphologyPattern("فَاعِل", "Common active-participle pattern"),
        MorphologyPattern("مَفْعُول", "Common passive-participle pattern"),
        MorphologyPattern("فِعْل", "A verbal-noun pattern"),
        MorphologyPattern("فِعَال", "A noun pattern")
    )

    fun apply(root: String, pattern: MorphologyPattern): PatternResult? {
        val radicals = normalizeArabic(root).filter { it.isLetter() }
        if (radicals.length != 3) return null

        val radicalMap = mapOf(
            'ف' to radicals[0],
            'ع' to radicals[1],
            'ل' to radicals[2]
        )
        val form = pattern.template.map { character ->
            radicalMap[character] ?: character
        }.joinToString("")

        return PatternResult(
            root = radicals,
            template = pattern.template,
            form = form,
            description = pattern.description
        )
    }

    fun generateStarterForms(root: String): List<PatternResult> =
        starterPatterns.mapNotNull { pattern -> apply(root, pattern) }
}
