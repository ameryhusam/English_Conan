package com.example

import com.example.data.lexicon.OfflineLexicon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineLexiconTest {

    @Test
    fun `direct lookup translates basic English word to Arabic`() {
        val entry = OfflineLexicon.lookup("Book")
        assertNotNull(entry)
        assertEquals("كتاب", entry?.arabic)
    }

    @Test
    fun `morphological suffix lookup handles plurals and ing forms`() {
        val plural = OfflineLexicon.lookup("apples")
        assertNotNull(plural)
        assertEquals("تفاحة", plural?.arabic)

        val gerund = OfflineLexicon.lookup("looking")
        assertNotNull(gerund)
        assertEquals("ينظر", gerund?.arabic)
    }

    @Test
    fun `multi-word ML Kit label resolves meaningful noun`() {
        val coffeeCup = OfflineLexicon.lookup("Coffee cup")
        assertNotNull(coffeeCup)
        assertEquals("كوب / فنجان", coffeeCup?.arabic)
    }

    @Test
    fun `translateWordsFromText extracts and translates distinct tokens`() {
        val pairs = OfflineLexicon.translateWordsFromText("Open the blue book!")
        assertTrue(pairs.any { it.first.equals("open", ignoreCase = true) && it.second?.arabic == "يفتح / مفتوح" })
        assertTrue(pairs.any { it.first.equals("book", ignoreCase = true) && it.second?.arabic == "كتاب" })
    }
}
