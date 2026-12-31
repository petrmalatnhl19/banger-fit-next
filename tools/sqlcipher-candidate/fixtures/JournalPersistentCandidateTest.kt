package cz.banger.fit.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.data.recoveryshared.AnchorObservation
import cz.banger.fit.data.recoveryshared.BoundEvidence
import cz.banger.fit.data.recoveryshared.EvidencePurpose
import cz.banger.fit.data.recoveryshared.Identity
import cz.banger.fit.data.recoveryshared.JournalAuthenticator
import cz.banger.fit.data.recoveryshared.JournalFileStore
import cz.banger.fit.data.recoveryshared.JournalRead
import cz.banger.fit.data.recoveryshared.JournalRecord
import cz.banger.fit.data.recoveryshared.KeyBinding
import cz.banger.fit.data.recoveryshared.KeyDecision
import cz.banger.fit.data.recoveryshared.KeyObservation
import cz.banger.fit.data.recoveryshared.KeyPurpose
import cz.banger.fit.data.recoveryshared.KeyRecoveryEvidence
import cz.banger.fit.data.recoveryshared.Keys
import cz.banger.fit.data.recoveryshared.Phase
import cz.banger.fit.data.recoveryshared.Policy
import cz.banger.fit.data.recoveryshared.RecoveryIdentity
import cz.banger.fit.data.recoveryshared.Snapshot
import cz.banger.fit.data.recoveryshared.Storage
import cz.banger.fit.data.recoveryshared.boundKeyDecision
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
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalPersistentCandidateTest {
    private fun assertBusy(owner: JournalExclusiveLockCandidate, journal: JournalPersistentCandidate) {
        val executor = Executors.newSingleThreadExecutor()
        try {
            owner.exclusive {
                val result = executor.submit<Boolean> {
                    try {
                        journal.read()
                        false
                    } catch (_: JournalBusyException) {
                        true
                    }
                }
                assertTrue(result.get(5, TimeUnit.SECONDS))
            }
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun persistentJournalRejectsUnauthorizedAndDamagedState() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-persistent-").toFile()
        val alias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val keys = JournalAuthenticationKeyCandidate(alias, store)
        val lock = File(directory, "stable.lock")
        val owner = JournalExclusiveLockCandidate(lock)
        val journal = JournalPersistentCandidate(directory, owner, keys)
        val identity = RecoveryIdentity(
            "synthetic", KeyBinding(1, "old", KeyPurpose.DATABASE),
            KeyBinding(2, "new", KeyPurpose.DATABASE),
        )
        val intent = JournalRecord(identity, 0, Phase.INTENT)
        val switched = JournalRecord(identity, 1, Phase.SWITCHED)
        try {
            assertEquals(JournalRead.Unavailable, journal.read())
            assertFalse(journal.append(intent, initialAuthorized = true))
            owner.exclusive { keys.createFresh() }
            assertEquals(JournalRead.Absent, journal.read())
            assertFalse(journal.append(intent))
            assertTrue(journal.append(intent, initialAuthorized = true))
            val reopened = JournalPersistentCandidate(directory, JournalExclusiveLockCandidate(lock), keys)
            assertEquals(JournalRead.Present(intent), reopened.read())
            assertFalse(reopened.append(intent))
            assertTrue(reopened.append(switched))
            assertBusy(owner, reopened)
            assertEquals(JournalRead.Present(switched), journal.read())
            val target = File(directory, "recovery.journal")
            val damaged = target.readBytes().apply { this[0] = (this[0].toInt() xor 1).toByte() }
            owner.exclusive { target.writeBytes(damaged) }
            assertEquals(JournalRead.Invalid, journal.read())
            assertFalse(journal.append(intent, initialAuthorized = true))
            assertArrayEquals(damaged, target.readBytes())
            owner.exclusive { store.deleteEntry(alias) }
            assertEquals(JournalRead.Unavailable, journal.read())
            assertFalse(journal.append(intent, initialAuthorized = true))
            assertArrayEquals(damaged, target.readBytes())
        } finally {
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            directory.deleteRecursively()
        }
    }

    private fun assertRetirementHeld(record: JournalRecord, observed: JournalRead) {
        val identity = record.identity
        val snapshot = Snapshot(Storage.SWITCHED, Keys.PAIR_VERIFIED, Phase.COMPLETE,
            Phase.COMPLETE, Identity.MATCH, Policy.BLOCKED)
        // The database bindings and approval flags are synthetic model inputs, not real DB keys.
        val input = KeyRecoveryEvidence(identity.old, identity.replacement, KeyObservation.VERIFIED,
            KeyObservation.VERIFIED, snapshot, true, true, true)
        val approvals = EvidencePurpose.values().map { BoundEvidence(identity, it, true) }
        val anchors = listOf(AnchorObservation.Absent, AnchorObservation.Unavailable,
            AnchorObservation.AuthenticatedOnly(record))
        for (anchor in anchors) {
            assertEquals(KeyDecision.HOLD, boundKeyDecision(identity, input, approvals, observed, anchor))
        }
        // Positive control only: injected host trust assumption, NOT an independent Android anchor.
        assertEquals(KeyDecision.RETIREMENT_REVIEW,
            boundKeyDecision(identity, input, approvals, observed, AnchorObservation.Verified(record)))
    }

    @Test
    fun authenticatedCompleteJournalWithoutIndependentAnchorHoldsRetirement() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-freshness-").toFile()
        val alias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val keys = JournalAuthenticationKeyCandidate(alias, store)
        val lock = File(directory, "stable.lock")
        val owner = JournalExclusiveLockCandidate(lock)
        val journal = JournalPersistentCandidate(directory, owner, keys)
        val identity = RecoveryIdentity("synthetic-retirement", KeyBinding(1, "old", KeyPurpose.DATABASE),
            KeyBinding(2, "new", KeyPurpose.DATABASE))
        val records = listOf(Phase.INTENT, Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
            .mapIndexed { index, phase -> JournalRecord(identity, index.toLong(), phase) }
        try {
            owner.exclusive { keys.createFresh() }
            records.forEachIndexed { index, record ->
                assertTrue(journal.append(record, initialAuthorized = index == 0))
            }
            val reopened = JournalPersistentCandidate(directory, JournalExclusiveLockCandidate(lock), keys)
            val observed = reopened.read()
            assertEquals(JournalRead.Present(records.last()), observed)
            owner.exclusive {
                val shared = JournalFileStore(directory.toPath(), JournalAuthenticator(checkNotNull(keys.existing())))
                val target = File(directory, "recovery.journal")
                val original = target.readBytes()
                assertEquals(observed, shared.read())
                assertRetirementHeld(records.last(), shared.read())
                assertArrayEquals(original, target.readBytes())
                assertTrue(store.containsAlias(alias))
                assertEquals(observed, shared.read())
            }
        } finally {
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }
}
