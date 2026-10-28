package com.judhur.app

/**
 * Applies Arabic morphological templates to sound triliteral roots.
 *
 * This is a teaching aid, not a lexical dictionary or a complete conjugator.
 * It does not determine whether a generated form is an attested word or what
 * that word means. Weak, hamzated, and doubled roots need dedicated rules.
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

internal enum class RootClass {
    SOUND_TRILITERAL,
    WEAK,
    HAMZATED,
    DOUBLED,
    NOT_TRILITERAL
}

internal object MorphologyEngine {
    val starterPatterns = listOf(
        MorphologyPattern("فَعَلَ", "Basic Form I past pattern (one of several vowel patterns)"),
        MorphologyPattern("فَعِلَ", "Form I past pattern with kasrah on the middle radical"),
        MorphologyPattern("فَاعِل", "Common active-participle pattern"),
        MorphologyPattern("مَفْعُول", "Common passive-participle pattern"),
        MorphologyPattern("فِعْل", "A verbal-noun pattern"),
        MorphologyPattern("فِعَال", "A noun pattern")
    )

    /**
     * Keeps radical identity intact. Unlike search normalization, this does not
     * collapse hamza-bearing letters or alif maqsurah into other letters.
     * Only Arabic root letters are retained, so Latin input cannot be mistaken
     * for a valid Arabic root.
     */
    fun normalizeRootLetters(text: String): String = text
        .filterNot { character ->
            character in '\u0610'..'\u061A' ||
                character in '\u064B'..'\u065F' ||
                character == '\u0670' ||
                character in '\u06D6'..'\u06ED' ||
                character == '\u0640' ||
                character.isWhitespace()
        }
        .filter { character ->
            character in '\u0621'..'\u064A' || character == '\u0671'
        }

    fun classifyRoot(root: String): RootClass {
        val radicals = normalizeRootLetters(root)
        if (radicals.length != 3) return RootClass.NOT_TRILITERAL

        if (radicals.any { it in "ءأإؤئآ" }) return RootClass.HAMZATED
        if (radicals.any { it in "اويىٱ" }) return RootClass.WEAK
        if (radicals[1] == radicals[2]) return RootClass.DOUBLED

        return RootClass.SOUND_TRILITERAL
    }

    fun apply(root: String, pattern: MorphologyPattern): PatternResult? {
        val radicals = normalizeRootLetters(root)
        if (classifyRoot(radicals) != RootClass.SOUND_TRILITERAL) return null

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
