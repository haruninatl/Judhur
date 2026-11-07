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
    val sourceUrl: String? = null,
    val bank: QuranWordStudyBank = QuranWordStudyBank.EXPANDED,
    val tokenOrder: Int = 0
) {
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
                        detail = "Occurrence ${entry.tokenOrder}. Word-by-word study gloss; compare it with the whole verse. ${entry.sourceNote}",
                        rootLetters = entry.root
                    )
                )
                if (entry.root != null) {
                    add(
                        StudyPrompt(
                            kind = "QUR'AN WORD ROOT",
                            question = "${entry.reference} · ${entry.arabic}",
                            answer = entry.root,
                            detail = "Occurrence ${entry.tokenOrder}. Curated root assignment. ${entry.sourceNote}",
                            rootLetters = entry.root
                        )
                    )
                }
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD GRAMMAR",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.grammar,
                        detail = "Occurrence ${entry.tokenOrder}. Concise morphology/grammar note; not a full i'rab analysis. ${entry.sourceNote}",
                        rootLetters = entry.root
                    )
                )
            }
        }

/** Qur'anic word occurrences already reviewed in the curated word-study bank. */
internal fun quranOccurrencesForRoot(root: String): List<QuranWordStudyEntry> =
    starterQuranWordStudy
        .filter { it.root == root }
        .distinctBy { it.reference to it.tokenOrder }
