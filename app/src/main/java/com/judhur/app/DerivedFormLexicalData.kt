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
 * Initial source-backed examples for خرج and كتب, paraphrased from the Cairo
 * Arabic Language Academy's Al-Wasit entries. This is a starter sample, not
 * a claim that every form is equally common or productive.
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
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 1,
        verb = "كَتَبَ",
        gloss = "to write; inscribe; compose",
        usageNote = "The dictionary also records specialized senses, including concluding a marriage contract and decreeing or prescribing something. The intended sense depends on the subject and object.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 2,
        verb = "كَتَّبَ",
        gloss = "to teach someone to write; make someone write",
        usageNote = "The Academy also records a specialized use for arranging troops in units. Do not reduce every Form II occurrence to one causative translation.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 3,
        verb = "كَاتَبَ",
        gloss = "to correspond with someone; exchange letters",
        usageNote = "A separate historical legal sense is a manumission contract between an enslaver and an enslaved person, with emancipation tied to agreed payment.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 4,
        verb = "أَكْتَبَ",
        gloss = "to teach someone writing; find someone literate; dictate a poem",
        usageNote = "These are distinct dictionary senses. The verb is not simply interchangeable with Form II كَتَّبَ.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 5,
        verb = "تَكَتَّبَ",
        gloss = "to gather together; assemble in a group",
        usageNote = "The dictionary gives this for a group, army, or cavalry. This is a lexicalized sense, not a predictable reflexive translation.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 6,
        verb = "تَكَاتَبَ",
        gloss = "to correspond with one another; exchange letters",
        usageNote = "The Academy's example is two friends corresponding. The reciprocal form here expresses mutual correspondence.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 8,
        verb = "اِكْتَتَبَ",
        gloss = "to register or enroll oneself; copy a book; take dictation",
        usageNote = "The dictionary records several distinct uses, including registering one's name, making a personal copy, and dictating or taking dictation.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    ),
    DerivedFormLexicalEntry(
        root = "كتب",
        formNumber = 10,
        verb = "اِسْتَكْتَبَ",
        gloss = "to ask someone to write something; employ or appoint someone as a scribe; dictate to someone",
        usageNote = "The Academy records the verb with a person or a thing as its object; the precise English rendering changes with the construction.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/كتب"
    )
,
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 1,
        verb = "عَلِمَ",
        gloss = "to know; perceive; be certain of something",
        usageNote = "The Academy records knowing a thing, being aware of it, and affirming it as true. The construction and context determine the precise sense.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 2,
        verb = "عَلَّمَ",
        gloss = "to teach someone something; cause someone to learn",
        usageNote = "The dictionary explicitly gives the sense of making someone learn a thing. This is a lexical meaning, not a universal translation for Form II.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 3,
        verb = "عَالَمَ",
        gloss = "to compete or vie with someone in knowledge",
        usageNote = "A specialized sense: the Academy defines it as matching or competing with another person in knowledge.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 4,
        verb = "أَعْلَمَ",
        gloss = "to inform someone; notify them; mark or distinguish something",
        usageNote = "The dictionary records both informing a person of news and placing a distinguishing mark on something.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 5,
        verb = "تَعَلَّمَ",
        gloss = "to learn; master or become proficient in something",
        usageNote = "The Academy defines it with respect to mastering and knowing a subject or matter.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 6,
        verb = "تَعَالَمَ",
        gloss = "to pretend to have knowledge; boast of one's learning",
        usageNote = "The dictionary also records a use meaning to know a thing; the boastful or pretended-knowledge sense is especially useful for showing lexical specificity.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 8,
        verb = "اعْتَلَمَ",
        gloss = "to know or become aware of something; (of lightning) flash on a mountain",
        usageNote = "The Academy records two distinct uses: a person knowing a thing, and lightning flashing on a mountain.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "علم",
        formNumber = 10,
        verb = "اسْتَعْلَمَ",
        gloss = "to inquire about something; seek information from someone",
        usageNote = "The dictionary gives the construction استعلمه الخبرَ: to ask someone for information about the news.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/علم"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 1,
        verb = "نَصَرَ",
        gloss = "to support; help; come to someone's aid",
        usageNote = "The Academy defines it as supporting and helping someone, including helping them against an enemy; it also records the sense of rescuing or delivering someone.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 2,
        verb = "نَصَّرَ",
        gloss = "to make someone Christian",
        usageNote = "A specialized lexical meaning recorded by the Academy. Do not confuse this verb with نَصَرَ, 'to help'; the doubled middle radical changes the lexical item.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 3,
        verb = "نَاصَرَ",
        gloss = "to support one another; assist mutually",
        usageNote = "The Academy's definition describes one of two people supporting the other. The reciprocal sense is specific to this attested verb.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 5,
        verb = "تَنَصَّرَ",
        gloss = "to seek victory; become Christian",
        usageNote = "The Academy records two distinct senses: seeking victory and entering Christianity. Context determines which is intended.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 6,
        verb = "تَنَاصَرَ",
        gloss = "to help one another; support one another",
        usageNote = "The Academy gives the sense of a group helping one another. It also records a figurative use for reports that corroborate one another.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 8,
        verb = "اِنْتَصَرَ",
        gloss = "to prevail over an opponent; defend oneself against an oppressor; take revenge",
        usageNote = "The Academy records becoming strong against an oppressor, prevailing over an opponent, and taking revenge. These are related but distinct contextual senses.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
    ),
    DerivedFormLexicalEntry(
        root = "نصر",
        formNumber = 10,
        verb = "اِسْتَنْصَرَ",
        gloss = "to ask someone for help or support; seek assistance",
        usageNote = "The Academy records asking someone for aid, calling for help, or asking one person to support someone against another.",
        sourceName = "Cairo Arabic Language Academy · Al-Wasit",
        sourceUrl = "https://www.arabicacademy.gov.eg/ar/search_engine/roots/نصر"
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
