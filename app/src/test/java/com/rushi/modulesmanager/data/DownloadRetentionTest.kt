package com.rushi.modulesmanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadRetentionTest {

    private val now = 1_000_000_000_000L
    private val week = 7L * 24 * 60 * 60 * 1_000

    @Test
    fun keepingForeverNeverExpires() {
        assertFalse(DownloadRetention.isExpired(1L, DownloadRetention.FOREVER, now))
    }

    @Test
    fun aWeekOldCopyExpiresOnlyOnceTheSpanPassed() {
        assertTrue(DownloadRetention.isExpired(now - 2 * week, 1, now))
        assertTrue(DownloadRetention.isExpired(now - week, 1, now))
        assertFalse(DownloadRetention.isExpired(now - week + 1, 1, now))
    }

    @Test
    fun eachOfferedSpanIsHonoured() {
        val threeWeeksAgo = now - 3 * week
        assertTrue(DownloadRetention.isExpired(threeWeeksAgo, 1, now))
        assertTrue(DownloadRetention.isExpired(threeWeeksAgo, 2, now))
        assertFalse(DownloadRetention.isExpired(threeWeeksAgo, 4, now))
    }

    @Test
    fun aCopyWithNoTimestampIsKept() {
        assertFalse(DownloadRetention.isExpired(0L, 1, now))
    }

    @Test
    fun unknownValuesFallBackToKeepingEverything() {
        assertEquals(DownloadRetention.FOREVER, DownloadRetention.normalize(0))
        assertEquals(DownloadRetention.FOREVER, DownloadRetention.normalize(7))
        assertEquals(2, DownloadRetention.normalize(2))
        assertEquals("Keep forever", DownloadRetention.label(DownloadRetention.FOREVER))
        assertEquals("1 week", DownloadRetention.label(1))
        assertEquals("4 weeks", DownloadRetention.label(4))
    }
}
