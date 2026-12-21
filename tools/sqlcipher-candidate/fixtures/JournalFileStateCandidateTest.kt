package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalFileStateCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun withDirectory(block: (File) -> Unit) {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-db-").toFile()
        try {
            block(directory)
        } finally {
            // Only the randomly generated test directory.
            assertTrue(directory.deleteRecursively())
        }
    }

    @Test
    fun absentAndOrphanAndMainArtifactsAreDistinct() = withDirectory { directory ->
        val main = File(directory, "sample.db")
        val wal = File(directory, "sample.db-wal")
        assertEquals(DatabaseState.ABSENT, JournalFileStateCandidate.inspect(main.toPath()))
        wal.writeBytes(byteArrayOf(1))
        assertEquals(DatabaseState.ORPHAN_ARTIFACTS, JournalFileStateCandidate.inspect(main.toPath()))
        main.writeBytes(byteArrayOf(2))
        assertEquals(DatabaseState.MAIN_PRESENT, JournalFileStateCandidate.inspect(main.toPath()))
        assertTrue(main.delete())
        assertEquals(DatabaseState.ORPHAN_ARTIFACTS, JournalFileStateCandidate.inspect(main.toPath()))
    }

    @Test
    fun missingParentOrWrongObjectTypesAreUnknownNotFresh() = withDirectory { directory ->
        val missingParent = File(directory, "missing/sample.db")
        assertEquals(DatabaseState.UNKNOWN, JournalFileStateCandidate.inspect(missingParent.toPath()))
        val main = File(directory, "sample.db")
        assertTrue(main.mkdir())
        assertEquals(DatabaseState.UNKNOWN, JournalFileStateCandidate.inspect(main.toPath()))
        assertTrue(main.delete())
        val sidecar = File(directory, "sample.db-journal")
        assertTrue(sidecar.mkdir())
        assertEquals(DatabaseState.UNKNOWN, JournalFileStateCandidate.inspect(main.toPath()))
    }
}
