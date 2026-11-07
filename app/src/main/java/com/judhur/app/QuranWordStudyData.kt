package com.judhur.app

/**
 * Qur'an word-study entries are generated from reviewed CSV batches.
 *
 * Each imported entry retains its source name and URL. Corpus cross-checks and
 * manually curated lexical notes are identified separately in the study card.
 * Short glosses are app-authored study aids, not a full Qur'an translation.
 * A blank root means no triliteral or quadriliteral root is assigned for that token.
 */
internal data class QuranWordStudyEntry(
    val reference: String,
    val arabic: String,
    val gloss: String,
    val root: String?,
    val grammar: String,
    val sourceName: String? = null,
    val sourceUrl: String? = null
) {
    /** Primary entries are a deliberately small curriculum; new entries default to expanded. */
    val bank: QuranWordStudyBank
        get() = if ((reference.substringBefore(" ·") to root) in PRIMARY_QURAN_WORD_KEYS) {
            QuranWordStudyBank.PRIMARY
        } else {
            QuranWordStudyBank.EXPANDED
        }
    /**
     * Provenance is separated by what was actually checked:
     * the first three surahs use Quranic Arabic Corpus word analysis, while
     * Al-Kawthar and Al-Asr notes are manually curated. English glosses are
     * concise app-authored study aids, not copied translations.
     */
    val sourceNote: String
        get() = if (sourceName != null) {
            val noteType = if (sourceName.contains("Quranic Arabic Corpus")) {
                "Root/grammar cross-check: $sourceName."
            } else {
                "Lexical/grammar note: $sourceName."
            }
            "$noteType Source: $sourceUrl. English gloss: app-authored study aid."
        } else {
            "Source not yet recorded; entry requires review."
        }
}

internal enum class QuranWordStudyBank { PRIMARY, EXPANDED, ALL }

/**
 * Stable selectors for the initial core curriculum. Matching by verse and root
 * avoids classifying every occurrence of a common root as primary.
 * New CSV entries naturally enter the expanded bank unless deliberately promoted.
 */
private val PRIMARY_QURAN_WORD_KEYS = setOf(
    "1:2" to "حمد",
    "1:5" to "عبد",
    "1:5" to "عون",
    "1:6" to "هدي",
    "1:7" to "غضب",
    "1:7" to "ضلل",
    "112:2" to "صمد",
    "113:1" to "عوذ",
    "114:4" to "وسوس",
    "114:4" to "خنس",
    "103:2" to "خسر",
    "103:3" to "وصي",
    "96:1" to "قرأ",
    "96:3" to "كرم",
    "96:4" to "علم",
    "96:5" to "علم",
    "96:6" to "طغو",
    "96:7" to "غني",
    "96:8" to "رجع",
    "96:9" to "نهي",
    "96:10" to "صلي"
)

internal val starterQuranWordStudy = generatedQuranWordStudy

internal fun quranWordStudyEntries(
    selectedReferences: Set<String>,
    bank: QuranWordStudyBank = QuranWordStudyBank.ALL
): List<QuranWordStudyEntry> =
    starterQuranWordStudy.filter { entry ->
        entry.reference in selectedReferences &&
            (bank == QuranWordStudyBank.ALL || entry.bank == bank)
    }

/**
 * Creates recall cards only for selected verses. Each card retains the verse
 * reference in its question so progress keys remain stable and unambiguous.
 */
internal fun buildQuranWordStudyPrompts(
    selectedReferences: Set<String>,
    bank: QuranWordStudyBank = QuranWordStudyBank.ALL
): List<StudyPrompt> =
    quranWordStudyEntries(selectedReferences, bank)
        .flatMap { entry ->
            buildList {
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD MEANING",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.gloss,
                        detail = "Word-by-word study gloss; compare it with the whole verse. ${entry.sourceNote}"
                    )
                )
                if (entry.root != null) {
                    add(
                        StudyPrompt(
                            kind = "QUR'AN WORD ROOT",
                            question = "${entry.reference} · ${entry.arabic}",
                            answer = entry.root,
                            detail = "Curated root assignment. ${entry.sourceNote}"
                        )
                    )
                }
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD GRAMMAR",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.grammar,
                        detail = "Concise morphology/grammar note; not a full i'rab analysis. ${entry.sourceNote}"
                    )
                )
            }
        }


/** Qur'anic word occurrences already reviewed in the curated word-study bank. */
internal fun quranOccurrencesForRoot(root: String): List<QuranWordStudyEntry> =
    starterQuranWordStudy
        .filter { it.root == root }
        .distinctBy { it.reference to it.arabic }
