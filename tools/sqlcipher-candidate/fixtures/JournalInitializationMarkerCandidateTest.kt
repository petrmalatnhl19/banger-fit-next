package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalInitializationMarkerCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun withMarker(block: (File) -> Unit) {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-marker-").toFile()
        try {
            block(File(directory, "initialization.marker"))
        } finally {
            assertTrue(directory.deleteRecursively())
        }
    }

    private fun expectBlocked(block: () -> Unit) {
        try {
            block()
            fail("Invalid marker transition succeeded")
        } catch (_: IllegalStateException) {
            // Expected fail-closed rejection.
        }
    }

    @Test
    fun markerTransitionsAreDurableAcrossNewInstancesAndCannotRegress() = withMarker { path ->
        val marker = JournalInitializationMarkerCandidate(path)
        assertEquals(InitializationState.ABSENT, marker.inspect())
        expectBlocked { marker.persistReady() }
        assertFalse(path.exists())
        marker.persistPending()
        val restarted = JournalInitializationMarkerCandidate(path)
        assertEquals(InitializationState.PENDING, restarted.inspect())
        expectBlocked { restarted.persistPending() }
        restarted.persistReady()
        assertEquals(InitializationState.READY, JournalInitializationMarkerCandidate(path).inspect())
        expectBlocked { restarted.persistPending() }
        assertArrayEquals(byteArrayOf(2), path.readBytes())
    }

    @Test
    fun malformedAndRecoveryArtifactsArePreservedWithoutAutomaticRepair() = withMarker { path ->
        val marker = JournalInitializationMarkerCandidate(path)
        val damaged = byteArrayOf(1, 2)
        path.writeBytes(damaged)
        assertEquals(InitializationState.UNKNOWN, marker.inspect())
        expectBlocked { marker.persistPending() }
        assertArrayEquals(damaged, path.readBytes())
        assertTrue(path.delete())

        val partial = File(path.parentFile, path.name + ".new")
        partial.writeBytes(byteArrayOf(1))
        assertEquals(InitializationState.UNKNOWN, marker.inspect())
        expectBlocked { marker.persistPending() }
        assertFalse(path.exists())
        assertArrayEquals(byteArrayOf(1), partial.readBytes())
    }
}
