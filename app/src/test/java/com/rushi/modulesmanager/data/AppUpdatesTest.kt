package com.rushi.modulesmanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdatesTest {

    @Test
    fun newerPatchMinorAndMajorCount() {
        assertTrue(compareDottedVersions("2.3.2", "2.3.1") > 0)
        assertTrue(compareDottedVersions("2.4", "2.3.9") > 0)
        assertTrue(compareDottedVersions("3.0.0", "2.99.99") > 0)
    }

    @Test
    fun olderAndEqualVersionsDoNot() {
        assertTrue(compareDottedVersions("2.3.0", "2.3.1") < 0)
        assertEquals(0, compareDottedVersions("2.3.1", "2.3.1"))
        assertEquals(0, compareDottedVersions("v2.3.1", "2.3.1"))
        assertEquals(0, compareDottedVersions("2.3.1", "2.3.1.0"))
    }

    @Test
    fun aSuffixCannotMakeABuildLookNewer() {
        assertEquals(0, compareDottedVersions("2.3.1-beta", "2.3.1"))
        assertTrue(compareDottedVersions("2.3.1-beta2", "2.3.1") == 0)
    }
}
