package com.judhur.app

/**
 * A lexical, source-backed Form I verbal-noun (مَصْدَر) entry.
 *
 * Form I verbal nouns are often سماعيّ: a root may have more than one
 * attested verbal noun. This model deliberately provides no template generator.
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
 * Immutable lookup over reviewed lexical entries. Multiple source-backed
 * verbal nouns for one root are preserved in the order supplied.
 */
internal class VerbalNounLexicon(
    entries: List<VerbalNounLexicalEntry> = emptyList()
) {
    private val reviewedEntries = entries.toList()

    init {
        require(reviewedEntries.map { it.id }.distinct().size == reviewedEntries.size) {
            "Verbal-noun entry IDs must be unique."
        }
    }

    fun forRoot(root: String): List<VerbalNounLexicalEntry> {
        val normalized = normalizeArabic(root)
        if (normalized.isBlank()) return emptyList()
        return reviewedEntries.filter { normalizeArabic(it.root) == normalized }
    }

    fun all(): List<VerbalNounLexicalEntry> = reviewedEntries.toList()
}
