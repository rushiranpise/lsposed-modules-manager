package com.rushi.modulesmanager.data

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AtomicWriteTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun replacesExistingContentInPlace() {
        val file = folder.newFile("cache.json")
        file.writeText("""{"old":true}""")

        writeCacheAtomically(file, """{"new":true}""")

        assertEquals("""{"new":true}""", file.readText())
        assertTrue(stagedFiles().isEmpty())
    }

    @Test
    fun keepsThePreviousFileWhenTheReplacementFails() {
        val file = folder.newFile("cache.json")
        file.writeText("""{"old":true}""")

        runCatching {
            writeCacheAtomically(file, """{"new":true}""") { _, _ ->
                throw IOException("no space left on device")
            }
        }

        assertEquals("""{"old":true}""", file.readText())
        assertTrue(stagedFiles().isEmpty())
    }

    private fun stagedFiles(): List<File> =
        folder.root.listFiles().orEmpty().filter { it.name.endsWith(".tmp") }
}
