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

internal enum class WeakRootType {
    INITIAL,
    HOLLOW,
    DEFECTIVE,
    LAFIF_MAFRUQ,
    LAFIF_MAQRUN,
    POSITION_UNCERTAIN
}

/** A root may have more than one feature, such as both weak and hamzated. */
internal data class RootAnalysis(
    val root: String,
    val isTriliteral: Boolean,
    val hasHamza: Boolean,
    val hasWeakRadical: Boolean,
    val isDoubled: Boolean,
    val primaryClass: RootClass,
    val weakRootType: WeakRootType?
) {
    val features: List<String>
        get() = buildList {
            if (hasHamza) add("Hamzated")
            if (hasWeakRadical) add("Weak radical")
            if (isDoubled) add("Doubled")
            if (isTriliteral && !hasHamza && !hasWeakRadical && !isDoubled) {
                add("No special feature detected")
            }
        }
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

    fun analyzeRoot(root: String): RootAnalysis {
        val radicals = normalizeRootLetters(root)
        val isTriliteral = radicals.length == 3
        if (!isTriliteral) {
            return RootAnalysis(
                root = radicals,
                isTriliteral = false,
                hasHamza = false,
                hasWeakRadical = false,
                isDoubled = false,
                primaryClass = RootClass.NOT_TRILITERAL,
                weakRootType = null
            )
        }

        val hasHamza = radicals.any { it in "ءأإؤئآ" }
        val hasWeakRadical = radicals.any { it in "اويىٱ" }
        val isDoubled = radicals[1] == radicals[2]
        val weakPositions = radicals.indices.filter { radicals[it] in "ويى" }
        val weakRootType = when {
            weakPositions.size == 1 && weakPositions[0] == 0 -> WeakRootType.INITIAL
            weakPositions.size == 1 && weakPositions[0] == 1 -> WeakRootType.HOLLOW
            weakPositions.size == 1 && weakPositions[0] == 2 -> WeakRootType.DEFECTIVE
            weakPositions.size == 2 && weakPositions == listOf(0, 2) -> WeakRootType.LAFIF_MAFRUQ
            weakPositions.size == 2 && weakPositions[1] == weakPositions[0] + 1 -> WeakRootType.LAFIF_MAQRUN
            hasWeakRadical -> WeakRootType.POSITION_UNCERTAIN
            else -> null
        }
        val primaryClass = when {
            hasHamza -> RootClass.HAMZATED
            hasWeakRadical -> RootClass.WEAK
            isDoubled -> RootClass.DOUBLED
            else -> RootClass.SOUND_TRILITERAL
        }

        return RootAnalysis(
            root = radicals,
            isTriliteral = true,
            hasHamza = hasHamza,
            hasWeakRadical = hasWeakRadical,
            isDoubled = isDoubled,
            primaryClass = primaryClass,
            weakRootType = weakRootType
        )
    }

    fun classifyRoot(root: String): RootClass = analyzeRoot(root).primaryClass

    fun apply(root: String, pattern: MorphologyPattern): PatternResult? {
        val analysis = analyzeRoot(root)
        val radicals = analysis.root
        if (analysis.primaryClass != RootClass.SOUND_TRILITERAL) return null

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
