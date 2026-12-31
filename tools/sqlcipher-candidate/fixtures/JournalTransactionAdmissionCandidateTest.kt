package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.data.recoveryshared.AnchorObservation
import cz.banger.fit.data.recoveryshared.JournalAuthenticator
import cz.banger.fit.data.recoveryshared.JournalFileStore
import cz.banger.fit.data.recoveryshared.JournalRead
import cz.banger.fit.data.recoveryshared.JournalRecord
import cz.banger.fit.data.recoveryshared.KeyBinding
import cz.banger.fit.data.recoveryshared.KeyPurpose
import cz.banger.fit.data.recoveryshared.Phase
import cz.banger.fit.data.recoveryshared.RecoveryIdentity
import cz.banger.fit.data.recoveryshared.resolveVerifiedGeneration
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.KeyStore
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalTransactionAdmissionCandidateTest {
    @Test
    fun staleUnknownAndDuplicateWritesPreserveCommittedRow() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val backend = JournalIntegratedBackendCandidate(context, directory, alias)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(backend).activate(true))
            var generation: Long? = 1
            val adapter = JournalTransactionAdmissionCandidate(backend) { generation }
            val row = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            val executor = Executors.newSingleThreadExecutor()
            try {
                backend.exclusive {
                    val rejected = executor.submit<Boolean> {
                        try {
                            adapter.insert(1, row)
                            false
                        } catch (_: JournalBusyException) {
                            true
                        }
                    }
                    assertTrue(rejected.get(5, TimeUnit.SECONDS))
                }
            } finally {
                executor.shutdownNow()
                assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS))
            }
            assertFalse(adapter.insert(0, row))
            generation = null
            assertFalse(adapter.insert(1, row))
            generation = 1
            assertTrue(adapter.insert(1, row))
            try {
                adapter.insert(1, row)
                fail("Duplicate insert unexpectedly succeeded")
            } catch (_: android.database.sqlite.SQLiteConstraintException) {
                // Expected constraint failure, not a successful commit.
            }
            backend.withVerifiedDatabase { database ->
                database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM activity_journal").use {
                    assertTrue(it.moveToFirst())
                    assertEquals(1L, it.getLong(0))
                }
            }
        } finally {
            if (keys.containsAlias(alias)) keys.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    private fun completeJournal(store: JournalFileStore): JournalRecord {
        val identity = RecoveryIdentity(
            "synthetic-admission", KeyBinding(1, "old", KeyPurpose.DATABASE),
            KeyBinding(2, "new", KeyPurpose.DATABASE),
        )
        val records = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
            .mapIndexed { index, phase -> JournalRecord(identity, index.toLong(), phase) }
        records.forEach { assertTrue(store.write(it)) }
        assertEquals(JournalRead.Present(records.last()), store.read())
        return records.last()
    }

    private fun captureEvidence(directory: File): Map<File, ByteArray> =
        listOf("journal.db", "journal.envelope", "initialization.marker", "recovery.journal")
            .map { File(directory, it) }.associateWith { it.readBytes() }

    private fun assertEvidenceUnchanged(original: Map<File, ByteArray>) {
        original.forEach { (file, bytes) -> assertArrayEquals(bytes, file.readBytes()) }
    }

    private fun assertCommittedIds(backend: JournalIntegratedBackendCandidate, expected: Set<String>) {
        backend.withVerifiedDatabase { database ->
            database.openHelper.writableDatabase.query("SELECT entry_id FROM activity_journal").use { cursor ->
                val ids = mutableSetOf<String>()
                while (cursor.moveToNext()) { ids.add(cursor.getString(0)) }
                assertEquals(expected, ids)
            }
        }
    }

    @Test
    fun authenticatedCompleteJournalWithoutIndependentAnchorDeniesDatabaseWrite() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            var preflights = 0
            val backend = JournalIntegratedBackendCandidate(context, directory, alias) { preflights++ }
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(backend).activate(true))
            val auth = JournalAuthenticationKeyCandidate(authAlias, keys)
            val store = backend.exclusive {
                JournalFileStore(directory.toPath(), JournalAuthenticator(auth.createFresh()))
            }
            val record = backend.exclusive { completeJournal(store) }
            // Verified is injected solely as a synthetic positive control.
            var anchor: AnchorObservation = AnchorObservation.Verified(record)
            val generation = record.identity.replacement.generation
            // The resolver is invoked under the database's owner; never reacquire that lock here.
            val adapter = JournalTransactionAdmissionCandidate(backend) {
                resolveVerifiedGeneration(store.read(), anchor, record.identity.replacement)
            }
            val committed = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            val attempted = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            assertTrue(adapter.insert(generation, committed))
            val original = backend.exclusive { captureEvidence(directory) }
            preflights = 0
            listOf(AnchorObservation.Unavailable, AnchorObservation.Absent, AnchorObservation.AuthenticatedOnly(record))
                .forEach {
                    anchor = it
                    assertFalse(adapter.insert(generation, attempted))
                }
            anchor = AnchorObservation.Verified(record)
            assertFalse(adapter.insert(record.identity.old.generation, attempted))
            assertEquals(0, preflights)
            backend.exclusive { assertEvidenceUnchanged(original) }
            // Only a matching injected observation permits the positive control.
            assertTrue(adapter.insert(generation, attempted))
            assertEquals(1, preflights)
            assertCommittedIds(backend, setOf(committed.id, attempted.id))
            assertArrayEquals(original.getValue(File(directory, "recovery.journal")),
                File(directory, "recovery.journal").readBytes())
        } finally {
            listOf(alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            assertTrue(directory.deleteRecursively())
        }
    }

    @Test
    fun stagedJournalIoFailurePreservesExistingDatabaseAndDeniesWrite() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val backend = JournalIntegratedBackendCandidate(context, directory, alias)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(backend).activate(true))
            assertTrue(JournalTransactionAdmissionCandidate(backend) { 1L }
                .insert(1, JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)))
            val authenticator = backend.exclusive {
                JournalAuthenticator(JournalAuthenticationKeyCandidate(authAlias, keys).createFresh())
            }
            val journal = JournalFileStore(directory.toPath(), authenticator)
            val identity = RecoveryIdentity(
                "synthetic-io", KeyBinding(1, "old", KeyPurpose.DATABASE),
                KeyBinding(2, "new", KeyPurpose.DATABASE),
            )
            val intent = JournalRecord(identity, 0, Phase.INTENT)
            backend.exclusive { assertTrue(journal.write(intent)) }
            val original = backend.exclusive { captureEvidence(directory) }
            var reached = false
            val failing = JournalFileStore(directory.toPath(), authenticator) {
                reached = true
                assertTrue(checkNotNull(directory.listFiles()).any {
                    it.name.startsWith(".journal-") && it.name.endsWith(".tmp")
                })
                throw IOException("Synthetic staged write failure")
            }
            backend.exclusive {
                assertFalse(failing.write(JournalRecord(identity, 1, Phase.SWITCHED)))
                assertTrue(reached)
                assertEquals(JournalRead.Present(intent), journal.read())
                assertEvidenceUnchanged(original)
            }
            var opened = false
            val restarted = JournalIntegratedBackendCandidate(context, directory, alias) { opened = true }
            val claimed = AnchorObservation.Verified(JournalRecord(identity, 4, Phase.COMPLETE))
            val admission = JournalTransactionAdmissionCandidate(restarted) {
                resolveVerifiedGeneration(journal.read(), claimed, identity.replacement)
            }
            assertFalse(admission.insert(2, JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)))
            assertFalse(opened)
            restarted.exclusive { assertEvidenceUnchanged(original) }
            assertTrue(keys.containsAlias(alias))
            assertTrue(keys.containsAlias(authAlias))
        } finally {
            listOf(alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            assertTrue(directory.deleteRecursively())
        }
    }
}
