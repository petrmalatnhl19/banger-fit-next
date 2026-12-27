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
            val dbFile = File(directory, "journal.db")
            val journalFile = File(directory, "recovery.journal")
            val dbBefore = dbFile.readBytes()
            val journalBefore = journalFile.readBytes()
            var anchor: AnchorObservation = AnchorObservation.Unavailable
            // The resolver is invoked under the database's owner; never reacquire that lock here.
            val adapter = JournalTransactionAdmissionCandidate(backend) {
                resolveVerifiedGeneration(store.read(), anchor, record.identity.replacement)
            }
            val row = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            preflights = 0
            listOf(AnchorObservation.Unavailable, AnchorObservation.Absent, AnchorObservation.AuthenticatedOnly(record))
                .forEach {
                    anchor = it
                    assertFalse(adapter.insert(record.identity.replacement.generation, row))
                }
            assertEquals(0, preflights)
            assertArrayEquals(dbBefore, dbFile.readBytes())
            assertArrayEquals(journalBefore, journalFile.readBytes())
            // Positive control only: independently trusted evidence is injected, not implemented.
            anchor = AnchorObservation.Verified(record)
            assertTrue(adapter.insert(record.identity.replacement.generation, row))
            assertEquals(1, preflights)
            assertArrayEquals(journalBefore, journalFile.readBytes())
        } finally {
            listOf(alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            assertTrue(directory.deleteRecursively())
        }
    }
}
