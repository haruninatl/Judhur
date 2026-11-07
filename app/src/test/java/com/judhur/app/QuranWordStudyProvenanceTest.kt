package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranWordStudyProvenanceTest {
    @Test
    fun provenanceDistinguishesCorpusCheckedAndManuallyCuratedEntries() {
        val corpusEntry = starterQuranWordStudy.first { it.reference.startsWith("112:") }
        val curatedEntry = starterQuranWordStudy.first { it.reference.startsWith("108:") }

        assertTrue(corpusEntry.sourceNote.contains("Quranic Arabic Corpus"))
        assertTrue(corpusEntry.sourceNote.contains("app-authored study aid"))
        assertTrue(curatedEntry.sourceNote.contains("manually curated"))
        assertTrue(curatedEntry.sourceNote.contains("Quran.com"))
    }

    @Test
    fun generatedWordStudyPromptsCarryTheirEntryProvenance() {
        val selected = setOf("108:1 · سورة الكوثر", "112:1 · سورة الإخلاص")
        val prompts = buildQuranWordStudyPrompts(selected)

        assertTrue(prompts.any { it.detail.contains("Quranic Arabic Corpus") })
        assertTrue(prompts.any { it.detail.contains("manually curated") })
    }

    @Test
    fun everyWordStudyCardCarriesItsExactCuratedRootWithoutTokenLookup() {
        val reference = "111:3 · سورة المسد"
        val entries = starterQuranWordStudy.filter { it.reference == reference }
        val prompts = buildQuranWordStudyPrompts(setOf(reference))

        entries.forEach { entry ->
            val cards = prompts.filter { it.question == "${entry.reference} · ${entry.arabic}" }
            assertTrue(cards.isNotEmpty())
            assertTrue(cards.all { it.rootLetters == entry.root })
            assertTrue(cards.all { it.detail.contains("Occurrence ${entry.tokenOrder}") })
        }
        assertTrue(prompts.any { it.kind == "QUR'AN WORD MEANING" && it.rootLetters == "نور" })
        assertTrue(prompts.any { it.kind == "QUR'AN WORD GRAMMAR" && it.rootLetters == "نور" })
    }

    @Test
    fun everyCuratedEntryProducesCardsWithItsExactRootAssignment() {
        val prompts = buildQuranWordStudyPrompts(starterQuranWordStudy.map { it.reference }.toSet())

        starterQuranWordStudy.forEach { entry ->
            val question = "${entry.reference} · ${entry.arabic}"
            val cards = prompts.filter { it.question == question }
            val expectedKinds = if (entry.root == null) {
                setOf("QUR'AN WORD MEANING", "QUR'AN WORD GRAMMAR")
            } else {
                setOf("QUR'AN WORD MEANING", "QUR'AN WORD ROOT", "QUR'AN WORD GRAMMAR")
            }

            assertEquals(expectedKinds, cards.map { it.kind }.toSet())
            assertTrue(cards.all { it.rootLetters == entry.root })
        }
    }


    @Test
    fun practiceKeysSeparateSameTokenWhenCuratedRootAssignmentsDiffer() {
        val question = "999:1 · كَتَبَ"
        val first = StudyPrompt(
            kind = "QUR'AN WORD ROOT",
            question = question,
            answer = "كتب",
            detail = "First curated occurrence.",
            rootLetters = "كتب"
        )
        val second = StudyPrompt(
            kind = "QUR'AN WORD ROOT",
            question = question,
            answer = "كتي",
            detail = "Second curated occurrence.",
            rootLetters = "كتي"
        )

        assertTrue(first.question == second.question)
        assertTrue(studyPromptKey(first) != studyPromptKey(second))
    }


    @Test
    fun unassignedWordStudyTokenDoesNotReceiveAnInferredRoot() {
        val entry = starterQuranWordStudy.first { it.root == null }
        val prompts = buildQuranWordStudyPrompts(setOf(entry.reference))
            .filter { it.question == "${entry.reference} · ${entry.arabic}" }

        assertTrue(prompts.isNotEmpty())
        assertTrue(prompts.all { it.rootLetters == null })
    }

    @Test
    fun alMasadThirdVerseWordStudyHasReviewedTokensRootsAndProvenance() {
        val reference = "111:3 · سورة المسد"
        val entries = starterQuranWordStudy.filter { it.reference == reference }

        assertEquals(
            setOf("سَيَصْلَىٰ", "نَارًا", "ذَاتَ", "لَهَبٍ"),
            entries.map { it.arabic }.toSet()
        )
        assertEquals("صلي", entries.first { it.arabic == "سَيَصْلَىٰ" }.root)
        assertEquals("نور", entries.first { it.arabic == "نَارًا" }.root)
        assertEquals("لهب", entries.first { it.arabic == "لَهَبٍ" }.root)
        assertTrue(entries.all { it.sourceNote.contains("Quranic Arabic Corpus") })
        assertTrue(entries.all { it.sourceNote.contains("app-authored study aid") })

        val prompts = buildQuranWordStudyPrompts(setOf(reference))
        assertTrue(prompts.any { it.kind == "QUR'AN WORD ROOT" && it.answer == "صلي" })
        assertTrue(prompts.any { it.kind == "QUR'AN WORD ROOT" && it.answer == "نور" })
        assertTrue(prompts.all { it.detail.contains("Quranic Arabic Corpus") })
    }

    @Test
    fun alMasadSecondVerseWordStudyHasReviewedTokensRootsAndProvenance() {
        val reference = "111:2 · سورة المسد"
        val entries = starterQuranWordStudy.filter { it.reference == reference }

        assertEquals(
            setOf("مَآ", "أَغْنَىٰ", "عَنْهُ", "مَالُهُۥ", "وَمَا", "كَسَبَ"),
            entries.map { it.arabic }.toSet()
        )
        assertEquals("غني", entries.first { it.arabic == "أَغْنَىٰ" }.root)
        assertEquals("مول", entries.first { it.arabic == "مَالُهُۥ" }.root)
        assertEquals("كسب", entries.first { it.arabic == "كَسَبَ" }.root)
        assertTrue(entries.all { it.sourceNote.contains("Quranic Arabic Corpus") })
        assertTrue(entries.all { it.sourceNote.contains("app-authored study aid") })

        val prompts = buildQuranWordStudyPrompts(setOf(reference))
        assertTrue(prompts.any { it.kind == "QUR'AN WORD ROOT" && it.answer == "غني" })
        assertTrue(prompts.any { it.kind == "QUR'AN WORD ROOT" && it.answer == "كسب" })
        assertTrue(prompts.all { it.detail.contains("Quranic Arabic Corpus") })
    }

    @Test
    fun alMasadFirstVerseWordStudyHasReviewedTokensRootsAndProvenance() {
        val reference = "111:1 · سورة المسد"
        val entries = starterQuranWordStudy.filter { it.reference == reference }

        assertEquals(
            setOf("تَبَّتْ", "يَدَآ", "أَبِى", "لَهَبٍۢ", "وَتَبَّ"),
            entries.map { it.arabic }.toSet()
        )
        assertEquals("تبب", entries.first { it.arabic == "تَبَّتْ" }.root)
        assertEquals("تبب", entries.first { it.arabic == "وَتَبَّ" }.root)
        assertTrue(entries.all { it.sourceNote.contains("Quranic Arabic Corpus") })
        assertTrue(entries.all { it.sourceNote.contains("app-authored study aid") })

        val prompts = buildQuranWordStudyPrompts(setOf(reference))
        assertTrue(prompts.any { it.kind == "QUR'AN WORD ROOT" && it.answer == "تبب" })
        assertTrue(prompts.all { it.detail.contains("Quranic Arabic Corpus") })
    }

    @Test
    fun migratedBatchEntriesRetainProvenanceAndQuadriliteralRoots() {
        assertTrue(starterQuranWordStudy.isNotEmpty())
        assertTrue(starterQuranWordStudy.all {
            it.sourceName != null && it.sourceUrl?.startsWith("https://") == true
        })
        assertTrue(starterQuranWordStudy.any { it.root == "وسوس" })
        assertTrue(starterQuranWordStudy.first { it.reference.startsWith("114:") }
            .sourceNote.contains("Quranic Arabic Corpus"))
    }

    @Test
    fun wordStudyBanksSeparatePrimaryFromExpandedAndAllContainsBoth() {
        val selected = setOf("1:2 · سورة الفاتحة", "111:3 · سورة المسد")
        val primary = quranWordStudyEntries(selected, QuranWordStudyBank.PRIMARY)
        val expanded = quranWordStudyEntries(selected, QuranWordStudyBank.EXPANDED)
        val all = quranWordStudyEntries(selected, QuranWordStudyBank.ALL)

        assertTrue(primary.isNotEmpty())
        assertTrue(expanded.isNotEmpty())
        assertTrue(primary.all { it.bank == QuranWordStudyBank.PRIMARY })
        assertTrue(expanded.all { it.bank == QuranWordStudyBank.EXPANDED })
        assertEquals(all.toSet(), (primary + expanded).toSet())
        assertTrue(expanded.any { it.reference.startsWith("111:3") })
        assertTrue(primary.any { it.reference.startsWith("1:2") && it.root == "حمد" })
    }

    @Test
    fun wordStudyPromptBuilderHonorsSelectedBank() {
        val selected = setOf("1:2 · سورة الفاتحة", "111:3 · سورة المسد")
        val primary = buildQuranWordStudyPrompts(selected, QuranWordStudyBank.PRIMARY)
        val expanded = buildQuranWordStudyPrompts(selected, QuranWordStudyBank.EXPANDED)
        val all = buildQuranWordStudyPrompts(selected)

        assertTrue(primary.isNotEmpty())
        assertTrue(expanded.isNotEmpty())
        assertEquals(all.toSet(), (primary + expanded).toSet())
        assertTrue(primary.all { it.question.startsWith("1:2") })
        assertTrue(expanded.any { it.question.startsWith("111:3") })
    }

    @Test
    fun newEntriesDefaultToExpandedAndPrimaryIsStoredOnGeneratedEntries() {
        val newEntry = QuranWordStudyEntry(
            reference = "999:1 · Test",
            arabic = "كِتَابٌ",
            gloss = "A book",
            root = "كتب",
            grammar = "اسم"
        )

        assertEquals(QuranWordStudyBank.EXPANDED, newEntry.bank)
        assertTrue(starterQuranWordStudy.any { it.bank == QuranWordStudyBank.PRIMARY })
        assertTrue(starterQuranWordStudy.any { it.bank == QuranWordStudyBank.EXPANDED })
    }
    @Test
    fun generatedWordStudyBankMatchesTheProtectedPrimaryAndExpandedCounts() {
        val primary = starterQuranWordStudy.count { it.bank == QuranWordStudyBank.PRIMARY }
        val expanded = starterQuranWordStudy.count { it.bank == QuranWordStudyBank.EXPANDED }

        assertEquals(23, primary)
        assertEquals(412, expanded)
        assertEquals(435, starterQuranWordStudy.size)
    }

    @Test
    fun generatedTokenPositionsAreUniqueAndConsecutiveWithinEachVerse() {
        starterQuranWordStudy.groupBy { it.reference }.forEach { (reference, entries) ->
            val positions = entries.map { it.tokenOrder }
            assertEquals("Duplicate token positions in $reference", positions.size, positions.toSet().size)
            assertEquals(
                "Token positions must be consecutive in $reference",
                (1..positions.size).toList(),
                positions.sorted()
            )
        }
    }

}
