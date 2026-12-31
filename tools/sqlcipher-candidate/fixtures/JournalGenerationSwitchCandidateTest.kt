package cz.banger.fit.data

import android.content.Context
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
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Disposable two-slot fixture. Pointer is not independently authenticated or a production format. */
@RunWith(AndroidJUnit4::class)
class JournalGenerationSwitchCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private class Slot(context: Context, val directory: File, owner: File, generation: Long) {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val binding = KeyBinding(generation, alias, KeyPurpose.DATABASE)
        val row = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
        var preflights = 0
        val backend = JournalIntegratedBackendCandidate(context, directory, alias, owner) { preflights++ }

        fun seed() {
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(backend).activate(true))
            assertTrue(JournalTransactionAdmissionCandidate(backend) { binding.generation }
                .insert(binding.generation, row))
            verifyRow()
            preflights = 0
        }

        // Deliberate fixture-only integrity probe, not user admission or permission to write.
        fun verifyRow() = verifyRows(setOf(row.id))

        fun verifyRows(expected: Set<String>) = backend.withVerifiedDatabase { database ->
            database.openHelper.writableDatabase.query("SELECT entry_id FROM activity_journal").use { cursor ->
                val ids = mutableListOf<String>()
                while (cursor.moveToNext()) { ids.add(cursor.getString(0)) }
                assertEquals(expected.size, ids.size)
                assertEquals(expected, ids.toSet())
            }
        }

        fun evidence(): Map<File, ByteArray> =
            listOf("journal.db", "journal.envelope", "initialization.marker")
                .map { File(directory, it) }.associateWith { it.readBytes() }
    }

    private fun directory(): File =
        Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile

    private fun admission(slot: Slot, pointer: File, journal: JournalFileStore, anchor: AnchorObservation) =
        JournalTransactionAdmissionCandidate(slot.backend) {
            val active = slot.binding.takeIf { pointer.readText(Charsets.US_ASCII) == slot.alias }
            resolveVerifiedGeneration(journal.read(), anchor, active)?.takeIf {
                JournalPolicyCandidate(checkNotNull(pointer.parentFile)).isBlocked()
            }
        }

    private fun assertDenied(
        slot: Slot,
        pointer: File,
        journal: JournalFileStore,
        claimed: JournalRecord,
        anchor: AnchorObservation = AnchorObservation.Verified(claimed),
    ) {
        val adapter = admission(slot, pointer, journal, anchor)
        val attempted = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
        assertFalse(adapter.insert(slot.binding.generation, attempted))
        assertFalse(adapter.insert(claimed.identity.replacement.generation, attempted))
        assertEquals(0, slot.preflights)
    }

    private fun assertPreserved(evidence: Map<File, ByteArray>) {
        evidence.forEach { (file, bytes) -> assertArrayEquals(file.name, bytes, file.readBytes()) }
    }

    @Test
    fun atomicGenerationSwitchRetainsBothEncryptedDatabasesAndHoldsWrites() {
        val owner = directory()
        val old = Slot(context, directory(), owner, 1)
        val replacement = Slot(context, directory(), owner, 2)
        val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            old.seed()
            replacement.seed()
            val identity = RecoveryIdentity("synthetic-slot-switch", old.binding, replacement.binding)
            val pointer = File(owner, "active-generation")
            val journal = old.backend.exclusive {
                JournalActivePointerCandidate.replace(pointer, old.alias)
                JournalFileStore(owner.toPath(), JournalAuthenticator(
                    JournalAuthenticationKeyCandidate(authAlias, keys).createFresh(),
                )).also { assertTrue(it.write(JournalRecord(identity, 0, Phase.INTENT))) }
            }
            val evidence = old.backend.exclusive { old.evidence() + replacement.evidence() }
            val claimed = JournalRecord(identity, 4, Phase.COMPLETE)
            assertDenied(old, pointer, journal, claimed)
            assertDenied(replacement, pointer, journal, claimed)
            old.backend.exclusive {
                assertEquals(old.alias, pointer.readText(Charsets.US_ASCII))
                JournalActivePointerCandidate.replace(pointer, replacement.alias)
                // Physical active-pointer switch occurred, authenticated INTENT is not yet advanced.
                assertEquals(JournalRead.Present(JournalRecord(identity, 0, Phase.INTENT)), journal.read())
            }
            assertDenied(old, pointer, journal, claimed)
            assertDenied(replacement, pointer, journal, claimed)
            replacement.backend.exclusive {
                assertEquals(replacement.alias, pointer.readText(Charsets.US_ASCII))
                assertTrue(journal.write(JournalRecord(identity, 1, Phase.SWITCHED)))
            }
            assertDenied(old, pointer, journal, claimed)
            assertDenied(replacement, pointer, journal, claimed)
            replacement.backend.exclusive {
                assertPreserved(evidence)
                assertEquals(JournalRead.Present(JournalRecord(identity, 1, Phase.SWITCHED)), journal.read())
            }
            old.verifyRow()
            replacement.verifyRow()
            listOf(old.alias, replacement.alias, authAlias).forEach { assertTrue(keys.containsAlias(it)) }
        } finally {
            listOf(old.alias, replacement.alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(old.directory, replacement.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    // Synthetic policy and anchor only. No OS settings or independent freshness provider.
    private fun completeForControl(
        journal: JournalFileStore,
        identity: RecoveryIdentity,
        pointer: File,
    ): JournalRecord {
        assertTrue(journal.write(JournalRecord(identity, 0, Phase.INTENT)))
        JournalActivePointerCandidate.replace(pointer, identity.replacement.identity)
        val records = listOf(Phase.SWITCHED, Phase.DB_VERIFIED, Phase.POLICY_RESET, Phase.COMPLETE)
            .mapIndexed { index, phase -> JournalRecord(identity, index.toLong() + 1, phase) }
        val policy = JournalPolicyCandidate(checkNotNull(pointer.parentFile))
        policy.seed()
        records.take(2).forEach { assertTrue(journal.write(it)) }
        policy.reset()
        assertTrue(policy.isBlocked())
        assertTrue(journal.write(records[2]))
        assertTrue(policy.completeIfBlocked { journal.write(records.last()) })
        assertEquals(JournalRead.Present(records.last()), journal.read())
        return records.last()
    }

    private fun assertUntrustedAnchorDenied(
        old: Slot,
        replacement: Slot,
        pointer: File,
        journal: JournalFileStore,
        record: JournalRecord,
    ) {
        listOf(
            AnchorObservation.Absent,
            AnchorObservation.Unavailable,
            AnchorObservation.AuthenticatedOnly(record),
            AnchorObservation.Verified(record.copy(sequence = 3, phase = Phase.POLICY_RESET)),
        ).forEach { anchor ->
            assertDenied(old, pointer, journal, record, anchor)
            assertDenied(replacement, pointer, journal, record, anchor)
        }
    }

    @Test
    fun completedTwoSlotRecoveryRequiresAnchorAndAdmitsOnlyReplacement() = completedRecovery(false)

    @Test
    fun reopenedCompletedRecoveryRejectsPolicyDrift() = completedRecovery(true)

    private fun completedRecovery(checkDrift: Boolean) {
        val owner = directory()
        val old = Slot(context, directory(), owner, 1)
        val replacement = Slot(context, directory(), owner, 2)
        val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            old.seed()
            replacement.seed()
            val identity = RecoveryIdentity("synthetic-slot-switch", old.binding, replacement.binding)
            val pointer = File(owner, "active-generation")
            val journal = old.backend.exclusive {
                JournalActivePointerCandidate.replace(pointer, old.alias)
                JournalFileStore(owner.toPath(), JournalAuthenticator(
                    JournalAuthenticationKeyCandidate(authAlias, keys).createFresh(),
                ))
            }
            val record = old.backend.exclusive { completeForControl(journal, identity, pointer) }
            val journalFile = File(owner, "recovery.journal")
            val stable = old.backend.exclusive { old.evidence() + (journalFile to journalFile.readBytes()) }
            val replacementBefore = replacement.backend.exclusive { replacement.evidence() }
            assertUntrustedAnchorDenied(old, replacement, pointer, journal, record)
            // Even the injected matching anchor must not admit writes through the old slot.
            assertDenied(old, pointer, journal, record)
            val attempted = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            val adapter = admission(replacement, pointer, journal, AnchorObservation.Verified(record))
            assertFalse(adapter.insert(old.binding.generation, attempted))
            assertEquals(0, replacement.preflights)
            replacement.backend.exclusive { assertPreserved(stable + replacementBefore) }
            assertTrue(adapter.insert(replacement.binding.generation, attempted))
            assertEquals(1, replacement.preflights)
            old.backend.exclusive {
                assertPreserved(stable)
                assertEquals(JournalRead.Present(record), journal.read())
                assertEquals(replacement.alias, pointer.readText(Charsets.US_ASCII))
            }
            // Keep integrity opens outside the byte comparison window for both encrypted slots.
            if (checkDrift) {
                val reopened = old.backend.exclusive {
                    JournalPolicyCandidate(owner).seed()
                    val key = checkNotNull(JournalAuthenticationKeyCandidate(authAlias, keys).existing())
                    JournalFileStore(owner.toPath(), JournalAuthenticator(key))
                }
                val before = replacement.backend.exclusive { replacement.evidence() }
                replacement.preflights = 0
                val denied = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
                assertFalse(adapter.insert(replacement.binding.generation, denied))
                assertDriftDenied(replacement, pointer, reopened, record, stable + before)
            }
            old.verifyRow()
            replacement.verifyRows(setOf(replacement.row.id, attempted.id))
            listOf(old.alias, replacement.alias, authAlias).forEach { assertTrue(keys.containsAlias(it)) }
        } finally {
            listOf(old.alias, replacement.alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(old.directory, replacement.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    private fun assertDriftDenied(
        replacement: Slot,
        pointer: File,
        reopened: JournalFileStore,
        record: JournalRecord,
        stable: Map<File, ByteArray>,
    ) {
        val owner = checkNotNull(pointer.parentFile)
        assertDenied(replacement, pointer, reopened, record)
        replacement.backend.exclusive {
            assertEquals(JournalRead.Present(record), reopened.read())
            assertEquals(replacement.alias, pointer.readText(Charsets.US_ASCII))
            assertEquals("allow,consent,synthetic-token,scheduled", JournalPolicyCandidate(owner).read())
            assertPreserved(stable)
        }
    }

    @Test
    fun remoteDeathDuringPolicyResetBlocksWritesUntilReview() = policyInterruption(afterReset = false)

    @Test
    fun remoteDeathAfterResetAndPolicyDriftPreventCompletion() = policyInterruption(afterReset = true)

    private fun policyInterruption(afterReset: Boolean) {
        val owner = directory()
        val old = Slot(context, directory(), owner, 1)
        val replacement = Slot(context, directory(), owner, 2)
        val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            old.seed()
            replacement.seed()
            val identity = RecoveryIdentity("synthetic-policy-reset", old.binding, replacement.binding)
            val pointer = File(owner, "active-generation")
            val verified = JournalRecord(identity, 2, Phase.DB_VERIFIED)
            val journal = old.backend.exclusive {
                JournalPolicyCandidate(owner).seed()
                JournalActivePointerCandidate.replace(pointer, old.alias)
                JournalFileStore(owner.toPath(), JournalAuthenticator(
                    JournalAuthenticationKeyCandidate(authAlias, keys).createFresh(),
                )).also {
                    assertTrue(it.write(JournalRecord(identity, 0, Phase.INTENT)))
                    JournalActivePointerCandidate.replace(pointer, replacement.alias)
                    assertTrue(it.write(JournalRecord(identity, 1, Phase.SWITCHED)))
                }
            }
            replacement.verifyRow()
            replacement.preflights = 0
            val evidence = replacement.backend.exclusive {
                assertTrue(journal.write(verified))
                old.evidence() + replacement.evidence()
            }
            val peer = JournalPeerProbeCandidate(context)
            val intent = peer.peerIntent().putExtra("pendingDirectory", owner.name)
                .putExtra("alias", authAlias).putExtra("boundary", "policy-interrupted")
                .putExtra("afterReset", afterReset)
            peer.bindAndTerminate(intent, File(owner, "journal.lock"), 4)
            val claimed = JournalRecord(identity, 4, Phase.COMPLETE)
            assertDenied(old, pointer, journal, claimed)
            assertDenied(replacement, pointer, journal, claimed)
            replacement.backend.exclusive {
                assertPreserved(evidence)
                assertEquals(replacement.alias, pointer.readText(Charsets.US_ASCII))
                resumePolicy(owner, journal, verified, afterReset)
                assertPreserved(evidence)
            }
            assertDenied(old, pointer, journal, claimed)
            assertDenied(replacement, pointer, journal, claimed)
            old.verifyRow()
            replacement.verifyRow()
        } finally {
            listOf(old.alias, replacement.alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(old.directory, replacement.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    private fun resumePolicy(owner: File, journal: JournalFileStore, verified: JournalRecord, afterReset: Boolean) {
        assertEquals(JournalRead.Present(verified), journal.read())
        val expected = if (afterReset) "deny,none,none,off" else "deny,consent,synthetic-token,scheduled"
        assertEquals(expected, JournalPolicyCandidate(owner).read())
        JournalPolicyCandidate(owner).reset()
        assertEquals("deny,none,none,off", JournalPolicyCandidate(owner).read())
        JournalPolicyCandidate(owner).reset { error("Repeated reset was not idempotent") }
        assertEquals("deny,none,none,off", JournalPolicyCandidate(owner).read())
        val reset = JournalRecord(verified.identity, 3, Phase.POLICY_RESET)
        assertTrue(journal.write(reset))
        assertEquals(JournalRead.Present(reset), journal.read())
        if (afterReset) {
            val policy = JournalPolicyCandidate(owner)
            assertTrue(policy.completeIfBlocked { journal.read() == JournalRead.Present(reset) })
            val file = File(owner, "recovery.journal")
            val before = file.readBytes()
            policy.seed()
            val complete = JournalRecord(verified.identity, 4, Phase.COMPLETE)
            var attempted = false
            assertFalse(policy.completeIfBlocked {
                attempted = true
                journal.write(complete)
            })
            assertFalse(attempted)
            assertEquals("allow,consent,synthetic-token,scheduled", policy.read())
            assertArrayEquals(before, file.readBytes())
            assertEquals(JournalRead.Present(reset), journal.read())
        }
    }

    private enum class SwitchBoundary(
        val advanceJournal: Boolean,
        val sequence: Long,
        val phase: Phase,
        val witness: Byte,
    ) {
        POINTER_ONLY(false, 0, Phase.INTENT, 1),
        JOURNAL_SWITCHED(true, 1, Phase.SWITCHED, 2),
    }

    @Test
    fun remoteDeathAfterPointerSwitchPreservesBothSlotsAndIntent() =
        remoteDeathAfterSwitch(SwitchBoundary.POINTER_ONLY)

    @Test
    fun remoteDeathAfterSwitchedJournalPreservesBothSlotsAndBlocksWrites() =
        remoteDeathAfterSwitch(SwitchBoundary.JOURNAL_SWITCHED)

    private fun remoteDeathAfterSwitch(boundary: SwitchBoundary) {
        val owner = directory()
        val old = Slot(context, directory(), owner, 1)
        val replacement = Slot(context, directory(), owner, 2)
        val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            old.seed()
            replacement.seed()
            val identity = RecoveryIdentity("synthetic-slot-switch", old.binding, replacement.binding)
            val first = JournalRecord(identity, 0, Phase.INTENT)
            val pointer = File(owner, "active-generation")
            val journal = old.backend.exclusive {
                JournalActivePointerCandidate.replace(pointer, old.alias)
                JournalFileStore(owner.toPath(), JournalAuthenticator(
                    JournalAuthenticationKeyCandidate(authAlias, keys).createFresh(),
                )).also { assertTrue(it.write(first)) }
            }
            val evidence = old.backend.exclusive { old.evidence() + replacement.evidence() }
            val journalFile = File(owner, "recovery.journal")
            val original = old.backend.exclusive { journalFile.readBytes() }
            val expected = JournalRecord(identity, boundary.sequence, boundary.phase)
            val peer = JournalPeerProbeCandidate(context)
            val intent = peer.peerIntent().putExtra("pendingDirectory", owner.name)
                .putExtra("alias", authAlias).putExtra("boundary", "generation-switch-interrupted")
                .putExtra("advanceJournal", boundary.advanceJournal)
            val witness = File(owner, "synthetic-switch-synced")
            assertFalse(witness.exists())
            peer.bindAndTerminate(intent, File(owner, "journal.lock"), 4)
            val persisted = replacement.backend.exclusive {
                assertEquals(replacement.alias, pointer.readText(Charsets.US_ASCII))
                assertEquals(JournalRead.Present(expected), journal.read())
                assertArrayEquals(byteArrayOf(boundary.witness), witness.readBytes())
                assertPreserved(evidence)
                journalFile.readBytes().also { assertEquals(!boundary.advanceJournal, original.contentEquals(it)) }
            }
            val claimed = JournalRecord(identity, 4, Phase.COMPLETE)
            assertDenied(old, pointer, journal, claimed)
            assertDenied(replacement, pointer, journal, claimed)
            old.backend.exclusive {
                assertPreserved(evidence)
                assertArrayEquals(persisted, journalFile.readBytes())
                assertEquals(JournalRead.Present(expected), journal.read())
                assertEquals(replacement.alias, pointer.readText(Charsets.US_ASCII))
            }
            old.verifyRow()
            replacement.verifyRow()
            listOf(old.alias, replacement.alias, authAlias).forEach { assertTrue(keys.containsAlias(it)) }
        } finally {
            listOf(old.alias, replacement.alias, authAlias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(old.directory, replacement.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }
}
