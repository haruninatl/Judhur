package com.judhur.app

/**
 * Small, reviewed Qur'an passage starter set.
 * Arabic text for Surah Al-Ikhlas (112:1-4) checked against Quran.com:
 * https://quran.com/al-ikhlas
 *
 * This screen is for verse recall only; no translation or lexical analysis is
 * inferred here. Add further passages only after checking the text and references.
 */
internal data class QuranVerse(
    val reference: String,
    val arabic: String
)

internal val starterQuranVerses = listOf(
    QuranVerse("112:1 · سورة الإخلاص", "قُلْ هُوَ ٱللَّهُ أَحَدٌ"),
    QuranVerse("112:2 · سورة الإخلاص", "ٱللَّهُ ٱلصَّمَدُ"),
    QuranVerse("112:3 · سورة الإخلاص", "لَمْ يَلِدْ وَلَمْ يُولَدْ"),
    QuranVerse("112:4 · سورة الإخلاص", "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ")
)

internal fun buildQuranStudyPrompts(selectedReferences: Set<String>): List<StudyPrompt> =
    starterQuranVerses
        .filter { it.reference in selectedReferences }
        .map { verse ->
            StudyPrompt(
                kind = "QUR'AN VERSE",
                question = verse.reference,
                answer = verse.arabic,
                detail = "Recite this verse from memory, then compare the Arabic text."
            )
        }
