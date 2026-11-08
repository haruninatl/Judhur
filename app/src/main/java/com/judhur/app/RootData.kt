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
    )),
    Root("سمع", "hearing and listening", listOf(
        Word("سَمِعَ", "فَعِلَ", "he heard; he listened")
    )),
    Root("نظر", "looking, observing, and considering", listOf(
        Word("نَظَرَ", "فَعَلَ", "he looked; he considered")
    )),
    Root("شرب", "drinking", listOf(
        Word("شَرِبَ", "فَعِلَ", "he drank")
    )),
    Root("قرأ", "reading and reciting", listOf(
        Word("قَرَأَ", "فَعَلَ", "he read; he recited")
    )),
    Root("فتح", "opening and making accessible", listOf(
        Word("فَتَحَ", "فَعَلَ", "he opened"),
        Word("فَتْح", "فَعْل", "opening; victory"),
        Word("فَاتِح", "فَاعِل", "one who opens; conqueror"),
        Word("مَفْتُوح", "مَفْعُول", "open")
    )),
    Root("نصر", "helping and giving victory", listOf(
        Word("نَصَرَ", "فَعَلَ", "he helped; he gave victory"),
        Word("نَصْر", "فَعْل", "help; victory"),
        Word("نَاصِر", "فَاعِل", "helper; supporter"),
        Word("مَنْصُور", "مَفْعُول", "helped; granted victory")
    )),
    Root("دخل", "entering and going in", listOf(
        Word("دَخَلَ", "فَعَلَ", "he entered"),
        Word("دُخُول", "فُعُول", "entering"),
        Word("دَاخِل", "فَاعِل", "one who enters; inside"),
        Word("مَدْخَل", "مَفْعَل", "entrance; entry point")
    )),
    Root("خرج", "going out and emerging", listOf(
        Word("خَرَجَ", "فَعَلَ", "he went out"),
        Word("خُرُوج", "فُعُول", "going out; emergence"),
        Word("خَارِج", "فَاعِل", "one who goes out; outside"),
        Word("مَخْرَج", "مَفْعَل", "exit; way out")
    )),
    Root("قول", "saying and speaking", listOf(
        Word("قَالَ", "فَعَلَ", "he said"),
        Word("قَوْل", "فَعْل", "speech; saying"),
        Word("قَائِل", "فَاعِل", "speaker; one who says"),
        Word("مَقُول", "مَفْعُول", "said; uttered")
    )),
    Root("خلق", "creating and bringing into existence", listOf(
        Word("خَلَقَ", "فَعَلَ", "he created"),
        Word("خَلْق", "فَعْل", "creation"),
        Word("خَالِق", "فَاعِل", "creator"),
        Word("مَخْلُوق", "مَفْعُول", "created being")
    )),
    Root("حسد", "envy and begrudging another's favor", listOf(
        Word("حَسَدَ", "فَعَلَ", "he envied"),
        Word("حَسَد", "فَعَل", "envy"),
        Word("حَاسِد", "فَاعِل", "one who envies"),
        Word("مَحْسُود", "مَفْعُول", "one who is envied")
    )),
    Root("مدد", "extending, lengthening, and supplying", listOf(
        Word("مَدَّ", "فَعَلَ", "he extended"),
        Word("يَمُدُّ", "يَفُعُّ", "he extends"),
        Word("مُدَّ", "فُعَّ", "extend!"),
        Word("مَدّ", "فَعّ", "extension; prolongation")
    )),
    Root("شدد", "strengthening, tightening, and intensifying", listOf(
        Word("شَدَّ", "فَعَلَ", "he tightened / strengthened"),
        Word("يَشُدُّ", "يَفُعُّ", "he tightens / strengthens"),
        Word("شُدَّ", "فُعَّ", "tighten / strengthen!"),
        Word("شَدّ", "فَعّ", "tightening; strength")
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
