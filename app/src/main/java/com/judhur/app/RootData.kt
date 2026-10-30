package com.judhur.app

/**
 * Starter examples for the Judhur interface.
 *
 * These entries are a small demonstration dataset, not an exhaustive lexicon.
 * Verify lexical meanings and morphological labels against trusted references
 * before expanding or presenting the dataset as authoritative.
 */
internal data class Word(
    val arabic: String,
    val pattern: String,
    val meaning: String
)

internal data class Root(
    val letters: String,
    val gloss: String,
    val words: List<Word>
)

internal val roots = listOf(
    Root("كتب", "writing and recording", listOf(
        Word("كَتَبَ", "فَعَلَ", "he wrote"),
        Word("كِتَاب", "فِعَال", "book"),
        Word("كَاتِب", "فَاعِل", "writer"),
        Word("مَكْتُوب", "مَفْعُول", "written")
    )),
    Root("علم", "knowledge and knowing", listOf(
        Word("عَلِمَ", "فَعِلَ", "he knew"),
        Word("عِلْم", "فِعْل", "knowledge"),
        Word("عَالِم", "فَاعِل", "scholar / one who knows"),
        Word("مَعْلُوم", "مَفْعُول", "known")
    )),
    Root("درس", "studying and learning", listOf(
        Word("دَرَسَ", "فَعَلَ", "he studied"),
        Word("دَرْس", "فَعْل", "lesson"),
        Word("دَارِس", "فَاعِل", "one who studies"),
        Word("مَدْرُوس", "مَفْعُول", "studied")
    ))
)

/**
 * Normalize Arabic search text so vowel marks and tatweel do not block matches.
 * Common hamza-on-alif forms are normalized for easier typing.
 */
internal fun normalizeArabic(text: String): String = text
    .filterNot { character ->
        character in '\u064B'..'\u065F' ||
            character == '\u0670' ||
            character == '\u0640' ||
            character.isWhitespace()
    }
    .map { character ->
        when (character) {
            'أ', 'إ', 'آ', 'ٱ' -> 'ا'
            'ى' -> 'ي'
            else -> character
        }
    }
    .joinToString("")


/**
 * Search accepts Arabic words with optional vowel/Qur'anic marks, tatweel,
 * and whitespace. Reject other characters before normalization so mixed
 * scripts or punctuation cannot silently become a different search term.
 */
internal fun isValidArabicSearchInput(text: String): Boolean = text.all { character ->
    character in '\u0621'..'\u064A' ||
        character == '\u0671' ||
        character in '\u0610'..'\u061A' ||
        character in '\u064B'..'\u065F' ||
        character == '\u0670' ||
        character in '\u06D6'..'\u06ED' ||
        character == '\u0640' ||
        character.isWhitespace()
}
