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
}
