package com.judhur.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubledRootStudyTest {

    @Test
    fun starterDictionaryIncludesReviewedDoubledRoots() {
        val madd = roots.firstOrNull { it.letters == "مدد" }
        val shadd = roots.firstOrNull { it.letters == "شدد" }

        assertNotNull(madd)
        assertNotNull(shadd)
        assertEquals(listOf("مَدَّ", "يَمُدُّ", "مُدَّ", "مَدّ"), madd!!.words.map { it.arabic })
        assertEquals(listOf("شَدَّ", "يَشُدُّ", "شُدَّ", "شَدّ"), shadd!!.words.map { it.arabic })
    }

    @Test
    fun doubledRootsAndTheirConjugatedWordsAreSearchable() {
        assertEquals("مدد", findRootForSearch("مدد")?.letters)
        assertEquals("مدد", findRootForSearch("مَدَّ")?.letters)
        assertEquals("مدد", findRootForSearch("يَمُدُّ")?.letters)
        assertEquals("شدد", findRootForSearch("شُدَّ")?.letters)
    }

    @Test
    fun doubledRootEntriesAreClassifiedAsDoubled() {
        assertEquals(RootClass.DOUBLED, MorphologyEngine.classifyRoot("مدد"))
        assertEquals(RootClass.DOUBLED, MorphologyEngine.classifyRoot("شدد"))
        assertTrue(roots.filter { it.letters == "مدد" || it.letters == "شدد" }.all { it.words.size == 4 })
    }

    @Test
    fun doubledRootStudyReturnsOnlyReviewedConjugationExamples() {
        val madd = MorphologyEngine.curatedDoubledExamples("مدد")
        val shadd = MorphologyEngine.curatedDoubledExamples("شدد")

        assertEquals(listOf("مَدَّ", "يَمُدُّ", "مُدَّ", "مَدٌّ"), madd.map { it.form })
        assertEquals(listOf("شَدَّ", "يَشُدُّ", "شُدَّ", "شَدٌّ"), shadd.map { it.form })
        assertTrue(madd.all { it.note.isNotBlank() && it.label.isNotBlank() })
        assertTrue(shadd.all { it.note.isNotBlank() && it.label.isNotBlank() })
        assertTrue(MorphologyEngine.curatedDoubledExamples("كتب").isEmpty())
        assertTrue(MorphologyEngine.curatedDoubledExamples("abcمدد").isEmpty())
    }

    @Test
    fun doubledInflectionExamplesDistinguishObligatoryAndOptionalSeparation() {
        val examples = MorphologyEngine.doubledInflectionExamples("مدد")

        assertEquals(5, examples.size)
        assertEquals("مَدَدْتُ", examples[0].uncontracted)
        assertEquals("يَمْدُدْنَ", examples[1].uncontracted)
        assertEquals("اُمْدُدْنَ", examples[2].uncontracted)
        assertEquals("مُدَّ", examples[3].contracted)
        assertEquals("اُمْدُدْ", examples[3].uncontracted)
        assertEquals("لَمْ يَمُدَّ", examples[4].contracted)
        assertEquals("لَمْ يَمْدُدْ", examples[4].uncontracted)
        assertTrue(examples.take(3).all { it.contracted == null })
        assertTrue(examples.all { it.rule.isNotBlank() })
        assertTrue(MorphologyEngine.doubledInflectionExamples("شدد").isEmpty())
        assertTrue(MorphologyEngine.doubledInflectionExamples("كتب").isEmpty())
    }

    @Test
    fun doubledRootExplanationTeachesAssimilationWithoutChangingRootIdentity() {
        val explanation = MorphologyEngine.doubledRootExplanation("مَدَد")

        assertTrue(explanation!!.contains("الإِدْغَام"))
        assertTrue(explanation.contains("shadda"))
        assertTrue(explanation.contains("two matching radicals"))
        assertEquals(null, MorphologyEngine.doubledRootExplanation("كتب"))
        assertEquals(null, MorphologyEngine.doubledRootExplanation("abcمدد"))
    }
}
