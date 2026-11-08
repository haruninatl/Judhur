package com.judhur.app

/**
 * A lexically attested verb belonging to a particular root and derived form.
 * This is deliberately separate from pattern generation: a template alone
 * cannot establish that a verb exists or determine its dictionary meaning.
 */
internal data class DerivedFormLexicalEntry(
    val root: String,
    val formNumber: Int,
    val verb: String,
    val gloss: String,
    val usageNote: String,
    val sourceName: String,
    val sourceUrl: String
)

/**
 * Initial source-backed examples for خرج, transcribed from the Cairo Arabic
 * Language Academy's Al-Wasit entries. This is a starter sample, not a claim
 * that every form is equally common or productive.
 */
internal val derivedFormLexicalEntries = listOf(
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 1,
        verb = "خَرَجَ",
        gloss = "to go out; emerge; depart",
        usageNote = "The basic intransitive sense: to appear from or leave a place or state.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 2,
        verb = "خَرَّجَ",
        gloss = "to train or educate someone; to trace a hadith to its sources",
        usageNote = "The dictionary gives distinct senses according to the object; the form does not have one universal English equivalent.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 3,
        verb = "خَارَجَ",
        gloss = "to make an agreed payment arrangement with a servant",
        usageNote = "A historical, context-specific usage recorded by the dictionary; included to show that attested meanings may be specialized.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 4,
        verb = "أَخْرَجَ",
        gloss = "to bring out; bring forth; produce",
        usageNote = "A transitive causative sense: to cause something to come out or appear. The dictionary also records specialized senses.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 5,
        verb = "تَخَرَّجَ",
        gloss = "to excel in a field; graduate from a university",
        usageNote = "The dictionary records both excellence in a discipline and receiving a university degree.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 6,
        verb = "تَخَارَجَ",
        gloss = "to contribute expenses by agreed shares; mutually relinquish property",
        usageNote = "A specialized reciprocal usage recorded for groups or business partners.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 8,
        verb = "اِخْتَرَجَ",
        gloss = "to extract; bring out; derive",
        usageNote = "The dictionary records both taking something out and deriving or inferring it.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 9,
        verb = "اِخْرَجَّ",
        gloss = "to have a mixed black-and-white coloration (said of an ostrich)",
        usageNote = "A rare, specialized Form IX lexical use recorded by the dictionary; this is not a general everyday verb.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/خرج"
    ),
    DerivedFormLexicalEntry(
        root = "خرج",
        formNumber = 10,
        verb = "اِسْتَخْرَجَ",
        gloss = "to elicit or deduce; extract something from its source",
        usageNote = "Examples include deriving a conclusion and extracting something from ore. Compare the dictionary's wording rather than assuming every Form X means 'to seek'.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/محرك-البحث/معجم/dic-19/استخرج"
    )
)

internal fun lexicalEntriesForDerivedForm(root: String, formNumber: Int): List<DerivedFormLexicalEntry> {
    val analysis = MorphologyEngine.analyzeRoot(root)
    if (!analysis.isTriliteral) return emptyList()
    val normalizedRoot = analysis.root
    return derivedFormLexicalEntries.filter {
        it.root == normalizedRoot && it.formNumber == formNumber
    }
}
