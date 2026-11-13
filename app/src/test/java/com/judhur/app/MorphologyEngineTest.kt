package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test

class MorphologyEngineTest {

    private fun expectedWordStudyPromptCount(references: Set<String>): Int {
        val entries = starterQuranWordStudy.filter { it.reference in references }
        return entries.size * 2 + entries.count { it.root != null }
    }

    @Test
    fun normalizeArabicRemovesVowelsTatweelAndWhitespace() {
        assertEquals("كاتب", normalizeArabic(" كَاتِـب "))
    }

    @Test
    fun normalizeArabicNormalizesAlifVariantsAndMaqsuraForSearch() {
        assertEquals("ايماني", normalizeArabic("إيمانى"))
        assertEquals("القران", normalizeArabic("ٱلْقُرْآن"))
    }

    @Test
    fun applyReplacesTemplateRadicalsWithRootLetters() {
        val pattern = MorphologyPattern("فَاعِل", "active participle")
        val result = MorphologyEngine.apply("كتب", pattern)

        assertEquals("كَاتِب", result?.form)
        assertEquals("كتب", result?.root)
        assertEquals("فَاعِل", result?.template)
    }

    @Test
    fun applyAcceptsRootWithVowelMarks() {
        val result = MorphologyEngine.apply("كُتُب", MorphologyPattern("فَاعِل", "active participle"))

        assertEquals("كَاتِب", result?.form)
    }

    @Test
    fun classifyRootRecognizesSoundAndIrregularClasses() {
        assertEquals(RootClass.SOUND_TRILITERAL, MorphologyEngine.classifyRoot("كتب"))
        assertEquals(RootClass.WEAK, MorphologyEngine.classifyRoot("قول"))
        assertEquals(RootClass.HAMZATED, MorphologyEngine.classifyRoot("أكل"))
        assertEquals(RootClass.DOUBLED, MorphologyEngine.classifyRoot("مدد"))
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("كت"))
    }

    @Test
    fun rootNormalizationRemovesArabicDiacriticsButPreservesRadicalIdentity() {
        assertEquals("كتب", MorphologyEngine.normalizeRootLetters("كْتُبٌ"))
        assertEquals("أكل", MorphologyEngine.normalizeRootLetters("أَكَلَ"))
        assertEquals("ى", MorphologyEngine.normalizeRootLetters("ى"))
    }

    @Test
    fun rootClassificationRejectsLatinAndMixedScriptInput() {
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("abc"))
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("كtب"))
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("abcكتب"))
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("كتب!"))
        assertEquals(RootClass.NOT_TRILITERAL, MorphologyEngine.classifyRoot("كتة"))
        assertEquals(RootClass.SOUND_TRILITERAL, MorphologyEngine.classifyRoot(" كَتـب "))
    }

    @Test
    fun curatedExamplesRejectInvalidCharactersInsteadOfSilentlyCleaningInput() {
        assertTrue(MorphologyEngine.curatedWeakExamples("abcوعد").isEmpty())
        assertTrue(MorphologyEngine.hollowExamples("قول!").isEmpty())
    }

    @Test
    fun analysisReportsOverlappingFeaturesInsteadOfOnlyOneClass() {
        val weakHamzated = MorphologyEngine.analyzeRoot("أوى")
        assertTrue(weakHamzated.isTriliteral)
        assertTrue(weakHamzated.hasHamza)
        assertTrue(weakHamzated.hasWeakRadical)
        assertEquals(RootClass.HAMZATED, weakHamzated.primaryClass)

        val doubled = MorphologyEngine.analyzeRoot("مدد")
        assertTrue(doubled.isDoubled)
        assertFalse(doubled.hasWeakRadical)
        assertEquals(RootClass.DOUBLED, doubled.primaryClass)
    }

    @Test
    fun weakRootsAreGroupedByWeakRadicalPosition() {
        assertEquals(WeakRootType.INITIAL, MorphologyEngine.analyzeRoot("وعد").weakRootType)
        assertEquals(WeakRootType.HOLLOW, MorphologyEngine.analyzeRoot("قول").weakRootType)
        assertEquals(WeakRootType.DEFECTIVE, MorphologyEngine.analyzeRoot("رمي").weakRootType)
        assertEquals(WeakRootType.LAFIF_MAFRUQ, MorphologyEngine.analyzeRoot("وقي").weakRootType)
        assertEquals(WeakRootType.LAFIF_MAQRUN, MorphologyEngine.analyzeRoot("طوي").weakRootType)
        val surfaceVerb = MorphologyEngine.analyzeRoot("قال")
        assertEquals(RootClass.UNRESOLVED_ROOT, surfaceVerb.primaryClass)
        assertTrue(surfaceVerb.requiresRootRecovery)
        assertNull(surfaceVerb.weakRootType)
    }

    @Test
    fun applyPreservesHamzaAndRejectsRootsNeedingSpecialRules() {
        val pattern = MorphologyPattern("فَاعِل", "active participle")

        assertNull(MorphologyEngine.apply("قول", pattern))
        assertNull(MorphologyEngine.apply("أكل", pattern))
        assertNull(MorphologyEngine.apply("مدد", pattern))
        assertNull(MorphologyEngine.apply("abc", pattern))
    }

    @Test
    fun applyRejectsMalformedTemplatesWithoutAllThreeRadicalSlotsExactlyOnce() {
        val root = "كتب"

        assertNull(MorphologyEngine.apply(root, MorphologyPattern("مَفْعَ", "missing ل slot")))
        assertNull(MorphologyEngine.apply(root, MorphologyPattern("فَعْعَل", "repeated ع slot")))
        assertNull(MorphologyEngine.apply(root, MorphologyPattern("فَعْلَلَ", "quadriliteral template")))
    }

    @Test
    fun applyAcceptsValidTemplatesWithEachRadicalSlotOnce() {
        val root = "كتب"

        assertEquals("كَاتِب", MorphologyEngine.apply(root, MorphologyPattern("فَاعِل", "active participle"))?.form)
        assertEquals("مَكْتُوب", MorphologyEngine.apply(root, MorphologyPattern("مَفْعُول", "passive participle"))?.form)
    }

    @Test
    fun applyRejectsRootsThatAreNotTriliteral() {
        assertNull(MorphologyEngine.apply("كتبب", MorphologyPattern("فَعَلَ", "test")))
        assertNull(MorphologyEngine.apply("كت", MorphologyPattern("فَعَلَ", "test")))
    }

    @Test
    fun starterFormsContainsOneResultPerStarterPatternForSoundRoot() {
        assertEquals(
            MorphologyEngine.starterPatterns.size,
            MorphologyEngine.generateStarterForms("درس").size
        )
    }

    @Test
    fun starterFormsDoesNotGenerateGenericFormsForIrregularRoot() {
        assertEquals(emptyList<PatternResult>(), MorphologyEngine.generateStarterForms("قول"))
    }

    @Test
    fun hollowExamplesReturnCuratedFormsForReviewedRootsOnly() {
        val qawl = MorphologyEngine.hollowExamples("قَوْل")
        assertEquals(listOf("قَالَ", "يَقُولُ", "قُلْ", "قَوْلٌ"), qawl.map { it.form })

        val sale = MorphologyEngine.hollowExamples("بيع")
        assertEquals(listOf("بَاعَ", "يَبِيعُ", "بِعْ", "بَيْعٌ"), sale.map { it.form })

        assertTrue(MorphologyEngine.hollowExamples("كتب").isEmpty())
        assertTrue(MorphologyEngine.hollowExamples("نور").isEmpty())
    }

    @Test
    fun quranStudyPromptsUseVerifiedVerseReferencesAndText() {
        val prompts = buildQuranStudyPrompts(setOf("112:3 · سورة الإخلاص"))

        assertEquals(1, prompts.size)
        assertEquals("QUR'AN VERSE", prompts.single().kind)
        assertTrue(prompts.single().question.startsWith("Continue the recitation"))
        assertEquals("112:3 · سورة الإخلاص", prompts.single().detail)
        assertEquals("لَمْ يَلِدْ وَلَمْ يُولَدْ", prompts.single().answer)
    }

    @Test
    fun quranStudyPromptsRespectSelectedVerseBank() {
        assertEquals(starterQuranVerses.size, buildQuranStudyPrompts(starterQuranVerses.map { it.reference }.toSet()).size)
        assertTrue(buildQuranStudyPrompts(emptySet()).isEmpty())
    }

    @Test
    fun quranVerseBankGroupsAllReviewedVersesBySurahWithoutLoss() {
        val groups = quranVersesGroupedBySurah()

        val flattened = groups.flatten()
        val expectedReferences = starterQuranVerses.map { it.reference }

        assertEquals(expectedReferences, flattened.map { it.reference })
        assertEquals(
            expectedReferences.map { it.substringBefore(":") }.distinct(),
            groups.map { it.first().reference.substringBefore(":") }
        )
        assertTrue(groups.all { group ->
            group.isNotEmpty() &&
                group.map { it.reference.substringBefore(":") }.distinct().size == 1
        })
    }

    @Test
    fun quranWordStudyCreatesMeaningGrammarAndAvailableRootCards() {
        val prompts = buildQuranWordStudyPrompts(setOf("112:1 · سورة الإخلاص"))

        val references = setOf("112:1 · سورة الإخلاص")
        val entries = starterQuranWordStudy.filter { it.reference in references }
        assertEquals(expectedWordStudyPromptCount(references), prompts.size)
        assertEquals(entries.size, prompts.count { it.kind == "QUR'AN WORD MEANING" })
        assertEquals(entries.size, prompts.count { it.kind == "QUR'AN WORD GRAMMAR" })
        assertEquals(entries.count { it.root != null }, prompts.count { it.kind == "QUR'AN WORD ROOT" })
        assertTrue(prompts.any { it.question.endsWith("قُلْ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "قول" })
        assertTrue(prompts.any { it.question.endsWith("هُوَ") && it.kind == "QUR'AN WORD MEANING" && it.answer == "He" })
        assertFalse(prompts.any { it.question.endsWith("هُوَ") && it.kind == "QUR'AN WORD ROOT" })
        assertFalse(prompts.any { it.question.endsWith("ٱللَّهُ") && it.kind == "QUR'AN WORD ROOT" })
    }

    @Test
    fun quranWordStudyDoesNotCreateCardsForUnreviewedVerses() {
        assertTrue(buildQuranWordStudyPrompts(setOf("115:1 · سورة الفيل")).isEmpty())
        assertTrue(buildQuranWordStudyPrompts(emptySet()).isEmpty())
    }
    @Test
    fun quranWordStudyCoversReviewedWordsInAllFourIkhlasVerses() {
        listOf(2, 3, 4).forEach { verse ->
            val reference = setOf("112:$verse · سورة الإخلاص")
            assertEquals(expectedWordStudyPromptCount(reference), buildQuranWordStudyPrompts(reference).size)
        }
        val allReferences = starterQuranVerses.map { it.reference }.toSet()
        val allPrompts = buildQuranWordStudyPrompts(allReferences)
        val expectedPromptCount = starterQuranWordStudy.sumOf { entry ->
            2 + if (entry.root != null) 1 else 0
        }
        assertEquals(expectedPromptCount, allPrompts.size)
        assertTrue(allPrompts.all { it.question.isNotBlank() && it.answer.isNotBlank() })
    }

    @Test
    fun quranWordStudyCoversAllFiveAlFalaqVerses() {
        val references = (1..5).map { "113:$it · سورة الفلق" }
        val prompts = buildQuranWordStudyPrompts(references.toSet())

        assertTrue(prompts.isNotEmpty())
        assertTrue(prompts.any { it.question.endsWith("أَعُوذُ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "عوذ" })
        assertTrue(prompts.any { it.question.endsWith("ٱلنَّفَّاثَاتِ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "نفث" })
        assertTrue(prompts.any { it.question.endsWith("حَاسِدٍ") && it.kind == "QUR'AN WORD MEANING" && it.answer == "An envier" })
        assertEquals(5, buildQuranStudyPrompts(references.toSet()).size)
    }

    @Test
    fun quranStudyPromptsCoverAllSixAnNasVerses() {
        val references = (1..6).map { "114:$it · سورة الناس" }
        val prompts = buildQuranStudyPrompts(references.toSet())

        assertEquals(6, prompts.size)
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ\nقُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", prompts.first().answer)
        assertEquals("مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", prompts.last().answer)
    }

    @Test
    fun quranWordStudyCoversAnNasMeaningsRootsAndGrammar() {
        val references = (1..6).map { "114:$it · سورة الناس" }
        val prompts = buildQuranWordStudyPrompts(references.toSet())

        assertEquals(expectedWordStudyPromptCount(references.toSet()), prompts.size)
        assertTrue(prompts.any { it.question.endsWith("يُوَسْوِسُ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "وسوس" })
        assertTrue(prompts.any { it.question.endsWith("ٱلْخَنَّاسِ") && it.kind == "QUR'AN WORD MEANING" && it.answer == "The one who withdraws" })
        assertTrue(prompts.any { it.question.endsWith("صُدُورِ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "صدر" })
        assertEquals(6, buildQuranStudyPrompts(references.toSet()).size)
    }


    @Test
    fun hollowExamplesIncludeReviewedSleepAndFearRoots() {
        val sleep = MorphologyEngine.hollowExamples("نوم")
        assertEquals(listOf("نَامَ", "يَنَامُ", "نَمْ", "نَوْمٌ"), sleep.map { it.form })

        val fear = MorphologyEngine.hollowExamples("خوف")
        assertEquals(listOf("خَافَ", "يَخَافُ", "خَفْ", "خَوْفٌ"), fear.map { it.form })

        assertTrue(MorphologyEngine.hollowExamples("نوم").all { it.note.isNotBlank() })
        assertTrue(MorphologyEngine.hollowExamples("خوف").all { it.note.isNotBlank() })
    }

    @Test
    fun curatedWeakExamplesIncludeInitialWeakRoots() {
        val promise = MorphologyEngine.curatedWeakExamples("وعد")
        assertEquals(listOf("وَعَدَ", "يَعِدُ", "عِدْ", "وَعْدٌ"), promise.map { it.form })

        val connection = MorphologyEngine.curatedWeakExamples("وصل")
        assertEquals(listOf("وَصَلَ", "يَصِلُ", "صِلْ", "وَصْلٌ"), connection.map { it.form })

        assertTrue(MorphologyEngine.curatedWeakExamples("كتب").isEmpty())
        assertTrue(MorphologyEngine.curatedWeakExamples("وعد").all { it.note.isNotBlank() })
    }
    @Test
    fun curatedWeakExamplesIncludeDefectiveWeakRoots() {
        val throwing = MorphologyEngine.curatedWeakExamples("رمي")
        assertEquals(listOf("رَمَى", "يَرْمِي", "اِرْمِ", "رَمْيٌ"), throwing.map { it.form })

        val supplication = MorphologyEngine.curatedWeakExamples("دعو")
        assertEquals(listOf("دَعَا", "يَدْعُو", "اُدْعُ", "دُعَاءٌ"), supplication.map { it.form })

        assertTrue(MorphologyEngine.curatedWeakExamples("رمي").all { it.note.isNotBlank() })
        assertTrue(MorphologyEngine.curatedWeakExamples("دعو").all { it.note.isNotBlank() })
        assertTrue(MorphologyEngine.hollowExamples("رمي").isEmpty())
    }

    @Test
    fun curatedWeakExamplesIncludeBothLafifFamilies() {
        val separated = MorphologyEngine.curatedWeakExamples("وقي")
        assertEquals(listOf("وَقَى", "يَقِي", "قِ", "وِقَايَةٌ"), separated.map { it.form })
        assertTrue(separated.all { it.note.isNotBlank() })

        val joined = MorphologyEngine.curatedWeakExamples("طوي")
        assertEquals(listOf("طَوَى", "يَطْوِي", "اِطْوِ", "طَيٌّ"), joined.map { it.form })
        assertTrue(joined.all { it.note.isNotBlank() })

        assertTrue(MorphologyEngine.hollowExamples("وقي").isEmpty())
        assertEquals("وقي", MorphologyEngine.curatedWeakRootForSearch("قِ"))
        assertEquals("طوي", MorphologyEngine.curatedWeakRootForSearch("اِطْوِ"))
    }

    @Test
    fun studyPromptKeysSeparateCardsWithDifferentContext() {
        val first = StudyPrompt("QURAN WORD MEANING", "ٱلنَّاسِ", "Mankind", "114:1 · سورة الناس")
        val sameCard = first.copy()
        val otherVerse = first.copy(detail = "114:2 · سورة الناس")
        val otherAnswer = first.copy(answer = "People")

        assertEquals(studyPromptKey(first), studyPromptKey(sameCard))
        assertTrue(studyPromptKey(first) != studyPromptKey(otherVerse))
        assertTrue(studyPromptKey(first) != studyPromptKey(otherAnswer))
    }

    @Test
    fun rootExplorerSearchValidationRejectsContaminatedInputBeforeNormalization() {
        assertTrue(isValidArabicSearchInput("كَاتِب"))
        assertTrue(isValidArabicSearchInput(" كَاتِـب "))
        assertTrue(isValidArabicSearchInput("ٱلْقُرْآن"))
        assertFalse(isValidArabicSearchInput("abcكتب"))
        assertFalse(isValidArabicSearchInput("كtب"))
        assertFalse(isValidArabicSearchInput("كتب!"))
        assertFalse(isValidArabicSearchInput("كتب123"))
    }

    @Test
    fun starterRootBankHasUniqueRootsAndWellFormedWordEntries() {
        assertTrue(roots.isNotEmpty())
        assertEquals(roots.size, roots.map { it.letters }.distinct().size)
        assertTrue(roots.all { root -> root.letters.length == 3 && root.words.isNotEmpty() })
        assertTrue(roots.all { root -> root.words.all { word ->
            word.arabic.isNotBlank() && word.pattern.isNotBlank() && word.meaning.isNotBlank()
        } })
        assertTrue(roots.any { it.letters == "فتح" && it.words.any { word -> word.arabic == "مَفْتُوح" } })
        assertTrue(roots.any { it.letters == "نصر" && it.words.any { word -> word.arabic == "مَنْصُور" } })
        assertTrue(roots.any { it.letters == "دخل" && it.words.any { word -> word.arabic == "دُخُول" } })
        assertTrue(roots.any { it.letters == "خرج" && it.words.any { word -> word.arabic == "مَخْرَج" } })
    }

    @Test
    fun rootExplorerConnectsReviewedRootsToQuranWordStudyOccurrences() {
        val creation = quranOccurrencesForRoot("خلق")
        assertTrue(creation.any {
            it.arabic == "خَلَقَ" && it.reference == "113:2 · سورة الفلق"
        })

        val envy = quranOccurrencesForRoot("حسد")
        assertTrue(envy.any { it.arabic == "حَاسِدٍ" && it.reference == "113:5 · سورة الفلق" })
        assertTrue(envy.any { it.arabic == "حَسَدَ" && it.reference == "113:5 · سورة الفلق" })

        val writings = quranOccurrencesForRoot("كتب")
        assertTrue(writings.any {
            it.arabic == "كُتُبٌۭ" && it.reference == "98:3 · سورة البينة"
        })
    }

    @Test
    fun rootExplorerSearchFindsQuranWordsByTheirReviewedRoot() {
        assertEquals("خلق", findRootForSearch("خَلَقَ")?.letters)
        assertEquals("حسد", findRootForSearch("حَاسِدٍ")?.letters)
        assertEquals("حسد", findRootForSearch("حَسَدَ")?.letters)
        assertEquals("قول", findRootForSearch("قُلْ")?.letters)
        assertEquals("قول", findRootForSearch("يَقُولُ")?.letters)
        assertEquals("قول", findRootForSearch("قَالَ")?.letters)
        assertEquals("وعد", findRootForSearch("يَعِدُ")?.letters)
        assertEquals("رمي", findRootForSearch("اِرْمِ")?.letters)
        assertEquals("عطي", findRootForSearch("أَعْطَيْنَـٰكَ")?.letters)
        assertEquals("شنأ", findRootForSearch("شَانِئَكَ")?.letters)
        assertEquals("وعد", findRootForSearch("وعد")?.letters)
        assertEquals("رمي", findRootForSearch("رمي")?.letters)
        assertNull(findRootForSearch("abcخَلَقَ"))
        assertNull(findRootForSearch("كلمةغيرموجودة"))
    }

    @Test
    fun starterRootBankIncludesRootsLinkedToQuranStudyWords() {
        assertTrue(roots.any { it.letters == "خلق" })
        assertTrue(roots.any { it.letters == "حسد" })
        assertTrue(roots.filter { it.letters == "خلق" || it.letters == "حسد" }
            .all { it.words.size == 4 && it.words.all { word -> word.pattern.isNotBlank() } })
    }


    @Test
    fun quranStudyPromptsIncludeAlKawtharVerseRecall() {
        val references = (1..3).map { "108:$it · سورة الكوثر" }
        val prompts = buildQuranStudyPrompts(references.toSet())
        assertEquals(3, prompts.size)
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ\nإِنَّآ أَعْطَيْنَٰكَ ٱلْكَوْثَرَ", prompts.first().answer)
        assertEquals("إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ", prompts.last().answer)
    }

    @Test
    fun quranWordStudyIncludesAlKawtharMeaningsRootsAndGrammar() {
        val references = (1..3).map { "108:$it · سورة الكوثر" }
        val prompts = buildQuranWordStudyPrompts(references.toSet())
        assertEquals(expectedWordStudyPromptCount(references.toSet()), prompts.size)
        assertTrue(prompts.any { it.question.endsWith("أَعْطَيْنَـٰكَ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "عطي" })
        assertTrue(prompts.any { it.question.endsWith("فَصَلِّ") && it.kind == "QUR'AN WORD GRAMMAR" })
        assertTrue(prompts.any { it.question.endsWith("شَانِئَكَ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "شنأ" })
        assertTrue(prompts.any { it.question.endsWith("ٱلْأَبْتَرُ") && it.kind == "QUR'AN WORD MEANING" && it.answer == "The one cut off" })
    }

    @Test
    fun alMasadVerseRecallContainsAllFiveReviewedVerses() {
        val references = (1..5).map { "111:$it · سورة المسد" }.toSet()
        val prompts = buildQuranStudyPrompts(references)

        assertEquals(5, prompts.size)
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ\nتَبَّتْ يَدَآ أَبِى لَهَبٍ وَتَبَّ", prompts[0].answer)
        assertEquals("مَآ أَغْنَىٰ عَنْهُ مَالُهُۥ وَمَا كَسَبَ", prompts[1].answer)
        assertEquals("سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", prompts[2].answer)
        assertEquals("وَٱمْرَأَتُهُۥ حَمَّالَةَ ٱلْحَطَبِ", prompts[3].answer)
        assertEquals("فِى جِيدِهَا حَبْلٌ مِّن مَّسَدٍۭ", prompts[4].answer)
        assertTrue(buildQuranStudyPrompts(setOf("111:6 · سورة المسد")).isEmpty())
    }

    @Test
    fun alAsrVerseRecallContainsAllThreeReviewedVerses() {
        val references = (1..3).map { "103:$it · سورة العصر" }.toSet()
        val prompts = buildQuranStudyPrompts(references)

        assertEquals(3, prompts.size)
        assertEquals("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ\nوَٱلْعَصْرِ", prompts[0].answer)
        assertEquals("إِنَّ ٱلْإِنسَٰنَ لَفِى خُسْرٍ", prompts[1].answer)
        assertEquals("إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّٰلِحَٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ", prompts[2].answer)
    }

    @Test
    fun alAsrWordStudyBuildsMeaningRootAndGrammarCards() {
        val references = (1..3).map { "103:$it · سورة العصر" }.toSet()
        val prompts = buildQuranWordStudyPrompts(references)

        val entries = starterQuranWordStudy.filter { it.reference in references.toSet() }
        assertEquals(expectedWordStudyPromptCount(references.toSet()), prompts.size)
        assertEquals(entries.size, prompts.count { it.kind == "QUR'AN WORD MEANING" })
        assertEquals(entries.size, prompts.count { it.kind == "QUR'AN WORD GRAMMAR" })
        assertEquals(entries.count { it.root != null }, prompts.count { it.kind == "QUR'AN WORD ROOT" })
        assertTrue(prompts.any { it.question.endsWith("ءَامَنُوا۟") && it.kind == "QUR'AN WORD ROOT" && it.answer == "أمن" })
        assertTrue(prompts.any { it.question.endsWith("وَتَوَاصَوْا۟") && it.kind == "QUR'AN WORD ROOT" && it.answer == "وصي" })
        assertTrue(prompts.any { it.question.endsWith("بِٱلصَّبْرِ") && it.kind == "QUR'AN WORD MEANING" && it.answer == "To patience" })
    }

    @Test
    fun alAsrStudyDoesNotCreateCardsForUnreviewedVerses() {
        assertTrue(buildQuranStudyPrompts(setOf("103:4 · سورة العصر")).isEmpty())
        assertTrue(buildQuranWordStudyPrompts(setOf("103:4 · سورة العصر")).isEmpty())
    }

    @Test
    fun quranWordStudyDoesNotGenerateUnreviewedAlKawtharCards() {
        assertTrue(buildQuranWordStudyPrompts(setOf("108:4 · سورة الكوثر")).isEmpty())
    }

    @Test
    fun derivedFormsApplyTemplatesToSoundTriliteralRoots() {
        val expectedPast = listOf(
            "كَتَّبَ", "كَاتَبَ", "أَكْتَبَ", "تَكَتَّبَ",
            "تَكَاتَبَ", "اِنْكَتَبَ", "اِكْتَتَبَ", "اِكْتَبَّ", "اِسْتَكْتَبَ"
        )
        val generatedPast = (2..10).map { number ->
            val study = formStudyByNumber(number)!!
            applyDerivedFormPattern("كتب", study.past).single()
        }
        assertEquals(expectedPast, generatedPast)
    }

    @Test
    fun derivedFormPatternsGenerateSoundRootParticiplesAndVerbalNouns() {
        (2..10).forEach { number ->
            val study = formStudyByNumber(number)!!
            assertTrue("Form $number past", applyDerivedFormPattern("كتب", study.past).isNotEmpty())
            assertTrue("Form $number present", applyDerivedFormPattern("كتب", study.present).isNotEmpty())
            assertTrue("Form $number verbal noun", applyDerivedFormPattern("كتب", study.verbalNoun).isNotEmpty())
            assertTrue("Form $number active participle", applyDerivedFormPattern("كتب", study.activeParticiple).isNotEmpty())
            if (study.passiveParticiple != "—") {
                assertTrue("Form $number passive participle", applyDerivedFormPattern("كتب", study.passiveParticiple).isNotEmpty())
            } else {
                assertTrue(applyDerivedFormPattern("كتب", study.passiveParticiple).isEmpty())
            }
        }
    }

    @Test
    fun derivedFormApplicationDoesNotGuessForWeakOrHamzatedRoots() {
        assertTrue(applyDerivedFormPattern("قول", formStudyByNumber(10)!!.past).isEmpty())
        assertTrue(applyDerivedFormPattern("أكل", formStudyByNumber(10)!!.past).isEmpty())
        assertTrue(applyDerivedFormPattern("مدد", formStudyByNumber(10)!!.past).isEmpty())
    }


    @Test
    fun alFatihaWordStudyCoversAllSevenVersesWithReviewedWordCards() {
        val references = (1..7).map { "1:$it · سورة الفاتحة" }.toSet()
        val entries = starterQuranWordStudy.filter { it.reference in references }
        val prompts = buildQuranWordStudyPrompts(references)
        assertTrue(entries.isNotEmpty())
        assertEquals(entries.size, entries.map { it.reference to it.arabic }.distinct().size)
        assertTrue(prompts.any { it.question.endsWith("نَسْتَعِينُ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "عون" })
        assertTrue(prompts.any { it.question.endsWith("اهْدِنَا") && it.kind == "QUR'AN WORD GRAMMAR" })
        assertTrue(prompts.any { it.question.endsWith("الْمَغْضُوبِ") && it.kind == "QUR'AN WORD ROOT" && it.answer == "غضب" })
        assertEquals(entries.size * 2 + entries.count { it.root != null }, prompts.size)
        assertTrue(buildQuranWordStudyPrompts(setOf("1:8 · سورة الفاتحة")).isEmpty())
    }

}
