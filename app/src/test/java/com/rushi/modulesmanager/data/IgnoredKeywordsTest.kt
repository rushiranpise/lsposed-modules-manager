package com.rushi.modulesmanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IgnoredKeywordsTest {

    @Test
    fun blankKeywordsAreRejected() {
        assertNull(IgnoredKeywords.clean("   "))
        assertNull(IgnoredKeywords.clean(""))
        assertEquals(
            emptyList<String>() to IgnoredKeywords.AddResult.INVALID,
            IgnoredKeywords.add(emptyList(), "  "),
        )
    }

    @Test
    fun keywordsAreTrimmedAndCollapsed() {
        assertEquals("rng app", IgnoredKeywords.clean("  rng\u00A0\u00A0 app "))
    }

    @Test
    fun overlongKeywordsAreRejected() {
        assertNull(IgnoredKeywords.clean("x".repeat(IgnoredKeywords.MAX_LENGTH + 1)))
        assertEquals(
            emptyList<String>() to IgnoredKeywords.AddResult.INVALID,
            IgnoredKeywords.add(emptyList(), "x".repeat(IgnoredKeywords.MAX_LENGTH + 1)),
        )
    }

    @Test
    fun duplicatesDifferOnlyByCase() {
        val current = listOf("RNG")
        assertEquals(
            current to IgnoredKeywords.AddResult.DUPLICATE,
            IgnoredKeywords.add(current, "rng"),
        )
        assertTrue(IgnoredKeywords.contains(current, "rng"))
        assertFalse(IgnoredKeywords.contains(current, "rng app"))
    }

    @Test
    fun theListStopsAtTheLimit() {
        val full = List(IgnoredKeywords.MAX_KEYWORDS) { "keyword $it" }
        assertEquals(
            full to IgnoredKeywords.AddResult.LIMIT,
            IgnoredKeywords.add(full, "one more"),
        )
        val roomy = full.dropLast(1)
        assertEquals(
            roomy + "one more" to IgnoredKeywords.AddResult.ADDED,
            IgnoredKeywords.add(roomy, "one more"),
        )
    }

    @Test
    fun aKeywordMatchesAnyFieldAcrossItsWords() {
        assertTrue(
            IgnoredKeywords.hides(
                "rng app",
                "RNG Helper",
                "com.example.rng",
                "app for rooted devices",
            ),
        )
        assertTrue(IgnoredKeywords.hides("helper rng", "RNG Helper", null, null))
        assertFalse(IgnoredKeywords.hides("rng app", "RNG Helper", "com.example.rng", "tools"))
    }
}
