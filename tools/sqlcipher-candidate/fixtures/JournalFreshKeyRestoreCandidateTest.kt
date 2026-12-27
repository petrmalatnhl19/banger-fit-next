package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityKind
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import java.time.LocalDate
import java.util.UUID
import javax.crypto.SecretKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic logical transfer only, not a portable backup reader or independent device. */
@RunWith(AndroidJUnit4::class)
class JournalFreshKeyRestoreCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val day = LocalDate.of(2026, 1, 1)

    private fun directory(): File =
        Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile

    private class Target(val directory: File) {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val main = File(directory, "journal.db")
        val envelope = File(directory, "journal.envelope")
        fun evidence(): Map<File, ByteArray> =
            listOf(main, envelope, File(directory, "initialization.marker")).associateWith { it.readBytes() }
    }

    private fun backend(target: Target, owner: File) =
        JournalIntegratedBackendCandidate(context, target.directory, target.alias, owner)

    private fun rows(backend: JournalIntegratedBackendCandidate): List<ActivityJournalEntry> =
        backend.withVerifiedDatabase { database ->
            runBlocking { RoomJournalRepository(database.journalDao()).listBetween(day, day) }
        }

    private fun insert(backend: JournalIntegratedBackendCandidate, entry: ActivityJournalEntry) =
        backend.withVerifiedDatabase { database ->
            runBlocking { assertTrue(RoomJournalRepository(database.journalDao()).insert(entry)) }
        }

    private fun withSecret(target: Target, keys: KeyStore, block: (ByteArray) -> Unit) {
        val key = keys.getKey(target.alias, null) as SecretKey
        val secret = JournalEnvelopeStoreCandidate(target.envelope, target.alias).load(key)
        try {
            block(secret)
        } finally {
            secret.fill(0)
        }
    }

    private fun expectWrongKey(file: File, secret: ByteArray) {
        try {
            JournalReadOnlyPreflightCandidate.verify(file, secret)
            fail("Other generation key unexpectedly authenticated database")
        } catch (_: JournalRecoveryRequiredException) {
            // Expected: read-only native preflight refuses the wrong key without repair.
        }
    }

    private fun verifyKeySeparation(source: Target, destination: Target, keys: KeyStore) {
        withSecret(source, keys) { original ->
            withSecret(destination, keys) { fresh ->
                assertFalse(original.contentEquals(fresh))
                JournalReadOnlyPreflightCandidate.verify(source.main, original)
                JournalReadOnlyPreflightCandidate.verify(destination.main, fresh)
                expectWrongKey(source.main, fresh)
                expectWrongKey(destination.main, original)
            }
        }
    }

    @Test
    fun logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource() {
        val owner = directory()
        val source = Target(directory())
        val destination = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val original = backend(source, owner)
            val restored = backend(destination, owner)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(original).activate(true))
            val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)
            insert(original, entry)
            val snapshot = rows(original)
            assertEquals(listOf(entry), snapshot)
            val before = original.exclusive { source.evidence() }
            assertFalse(keys.containsAlias(destination.alias))
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(restored).activate(true))
            assertTrue(rows(restored).isEmpty())
            // Explicit test-only staging control: no user admission or serialized backup.
            insert(restored, snapshot.single())
            assertEquals(snapshot, rows(backend(destination, owner)))
            restored.exclusive {
                val targetBefore = destination.evidence()
                verifyKeySeparation(source, destination, keys)
                (before + targetBefore).forEach { (file, bytes) -> assertArrayEquals(bytes, file.readBytes()) }
            }
            assertEquals(snapshot, rows(backend(source, owner)))
            assertTrue(keys.containsAlias(source.alias))
            assertTrue(keys.containsAlias(destination.alias))
        } finally {
            listOf(source.alias, destination.alias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(source.directory, destination.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }
}
