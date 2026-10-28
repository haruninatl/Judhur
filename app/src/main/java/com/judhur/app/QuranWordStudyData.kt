package com.judhur.app

/**
 * Manually curated starter word-study set for Qur'an 112:1–4.
 *
 * Word-level grammar and root assignments checked against the Quranic Arabic
 * Corpus (https://corpus.quran.com/wordbyword.jsp?chapter=112&verse=1) and its
 * word-by-word analyses for verses 2–4. No root is assigned to pronouns,
 * particles, or the divine proper name in this study set.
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
        root = null,
        grammar = "اسم الجلالة؛ اسم علم مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:1 · سورة الإخلاص",
        arabic = "أَحَدٌ",
        gloss = "The One",
        root = "أحد",
        grammar = "اسم نكرة مذكر مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:2 · سورة الإخلاص",
        arabic = "ٱللَّهُ",
        gloss = "Allah",
        root = "أله",
        grammar = "اسم الجلالة؛ اسم علم مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:2 · سورة الإخلاص",
        arabic = "ٱلصَّمَدُ",
        gloss = "The Eternal Refuge",
        root = "صمد",
        grammar = "اسم معرف؛ مرفوع"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "لَمْ",
        gloss = "Not",
        root = null,
        grammar = "حرف نفي وجزم"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "يَلِدْ",
        gloss = "He begets",
        root = "ولد",
        grammar = "فعل مضارع مجزوم؛ معلوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "وَلَمْ",
        gloss = "And not",
        root = null,
        grammar = "واو عطف + حرف نفي وجزم"
    ),
    QuranWordStudyEntry(
        reference = "112:3 · سورة الإخلاص",
        arabic = "يُولَدْ",
        gloss = "He is born",
        root = "ولد",
        grammar = "فعل مضارع مبني للمجهول مجزوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "وَلَمْ",
        gloss = "And not",
        root = null,
        grammar = "واو عطف + حرف نفي"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "يَكُنْ",
        gloss = "He be",
        root = "كون",
        grammar = "فعل مضارع مجزوم؛ للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "لَهُۥ",
        gloss = "For Him",
        root = null,
        grammar = "لام جر + ضمير متصل للغائب المفرد المذكر"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "كُفُوًا",
        gloss = "An equal",
        root = "كفأ",
        grammar = "اسم نكرة مذكر منصوب"
    ),
    QuranWordStudyEntry(
        reference = "112:4 · سورة الإخلاص",
        arabic = "أَحَدٌۢ",
        gloss = "Anyone",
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
