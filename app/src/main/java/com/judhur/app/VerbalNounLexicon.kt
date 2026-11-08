package com.judhur.app

/**
 * A lexical, source-backed Form I verbal-noun (مَصْدَر) entry.
 *
 * Unlike participle templates, Form I verbal nouns are سماعيّ in many cases:
 * the lexicon may contain more than one source-attested verbal noun for a root.
 * This model deliberately has no template-based generator.
 */
internal data class VerbalNounLexicalEntry(
    val id: String,
    val root: String,
    val lemma: String,
    val pattern: String,
    val meaning: String,
    val sourceName: String,
    val sourceReference: String,
    val usageNote: String? = null
) {
    init {
        require(id.isNotBlank()) { "Verbal-noun entry id must not be blank." }
        require(root.isNotBlank()) { "Verbal-noun root must not be blank." }
        require(lemma.isNotBlank()) { "Verbal-noun lemma must not be blank." }
        require(pattern.isNotBlank()) { "Verbal-noun pattern must not be blank." }
        require(meaning.isNotBlank()) { "Verbal-noun meaning must not be blank." }
        require(sourceName.isNotBlank()) { "A lexical verbal noun must identify its source." }
        require(sourceReference.isNotBlank()) { "A lexical verbal noun must include a source reference." }
    }
}

/**
 * A root can legitimately have multiple verbal nouns. Preserve every
 * source-backed entry rather than collapsing them into one generated answer.
 */
internal object VerbalNounLexicon {
    private val entries = mutableListOf<VerbalNounLexicalEntry>()

    fun forRoot(root: String): List<VerbalNounLexicalEntry> {
        val normalized = normalizeArabic(root)
        if (normalized.isBlank()) return emptyList()
        return entries.filter { normalizeArabic(it.root) == normalized }.toList()
    }

    fun all(): List<VerbalNounLexicalEntry> = entries.toList()

    /**
     * Adds a reviewed lexical record. Duplicate IDs are rejected; distinct
     * entries for the same root are intentionally permitted.
     */
    fun addReviewed(entry: VerbalNounLexicalEntry) {
        require(entries.none { it.id == entry.id }) {
            "A verbal-noun entry with this id already exists."
        }
        entries.add(entry)
    }

    /** Test/support hook for deterministic repository setup. */
    fun clearForTests() {
        entries.clear()
    }
}
