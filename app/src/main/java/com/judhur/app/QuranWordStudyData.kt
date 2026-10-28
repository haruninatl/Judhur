package com.judhur.app

/**
 * Small, manually curated word-study set for Qur'an 112:1.
 *
 * Word-level grammar and root assignments checked against the Quranic Arabic
 * Corpus (https://corpus.quran.com/wordbyword.jsp?chapter=112&verse=1).
 * This app's short glosses are study aids, not a full Qur'an translation.
 * A null root means no triliteral root is assigned for this token in this set.
 */
internal data class QuranWordStudyEntry(
    val reference: String,
    val arabic: String,
    val gloss: String,
    val root: String?,
    val grammar: String
)

internal val starterQuranWordStudy = listOf(
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "قُلْ",
        gloss = "Say",
        root = "قول",
        grammar = "فعل أمر؛ للمخاطب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "هُوَ",
        gloss = "He",
        root = null,
        grammar = "ضمير منفصل؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "ٱللَّهُ",
        gloss = "Allah",
        root = "أله",
        grammar = "اسم الجلالة؛ اسم علم مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "أَحَدٌ",
        gloss = "The One",
        root = "أحد",
        grammar = "اسم نكرة مذكر مرفوع"
    )
)

/**
 * Creates recall cards only for selected verses. Each card retains the verse
 * reference in its question so progress keys remain stable and unambiguous.
 */
internal fun buildQuranWordStudyPrompts(selectedReferences: Set<String>): List<StudyPrompt> =
    starterQuranWordStudy
        .filter { it.reference in selectedReferences }
        .flatMap { entry ->
            buildList {
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD MEANING",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.gloss,
                        detail = "Word-by-word study gloss; compare it with the whole verse."
                    )
                )
                if (entry.root != null) {
                    add(
                        StudyPrompt(
                            kind = "QUR'AN WORD ROOT",
                            question = "${entry.reference} · ${entry.arabic}",
                            answer = entry.root,
                            detail = "Root assignment checked against the Quranic Arabic Corpus."
                        )
                    )
                }
                add(
                    StudyPrompt(
                        kind = "QUR'AN WORD GRAMMAR",
                        question = "${entry.reference} · ${entry.arabic}",
                        answer = entry.grammar,
                        detail = "Concise morphology/grammar note; not a full i'rab analysis."
                    )
                )
            }
        }
