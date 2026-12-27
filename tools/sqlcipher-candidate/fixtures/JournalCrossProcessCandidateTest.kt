package cz.banger.fit.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalCrossProcessCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private class PeerConnection : ServiceConnection {
        val connected = LinkedBlockingQueue<IBinder>()
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            connected.add(service)
        }

        override fun onServiceDisconnected(name: ComponentName) = Unit
    }

    private fun assertBlocked(path: File) {
        try {
            JournalExclusiveLockCandidate(path).exclusive { fail("A remote writer already owns this lock") }
            fail("Remote lock was not respected")
        } catch (_: JournalBusyException) {
            // Expected OS-level contention across different processes.
        }
    }

    private fun remotePid(endpoint: Messenger): Int {
        val replies = LinkedBlockingQueue<Int>()
        val handler = Messenger(Handler(Looper.getMainLooper()) { message ->
            replies.add(message.arg1)
            true
        })
        endpoint.send(Message.obtain(null, 1).apply { replyTo = handler })
        return checkNotNull(replies.poll(15, TimeUnit.SECONDS))
    }

    private fun terminatePeerWhileHoldingLock(binder: IBinder, path: File, command: Int = 2) {
        val endpoint = Messenger(binder)
        val pid = remotePid(endpoint)
        assertTrue(pid > 0)
        assertNotEquals(Process.myPid(), pid)
        assertBlocked(path)
        val death = CountDownLatch(1)
        binder.linkToDeath({ death.countDown() }, 0)
        endpoint.send(Message.obtain(null, command))
        assertTrue("Independent process did not terminate", death.await(15, TimeUnit.SECONDS))
    }

    private fun peerIntent(): Intent = Intent().setComponent(
        ComponentName(context.packageName, "cz.banger.fit.data.JournalLockProbeService"),
    )

    private fun bindAndTerminate(intent: Intent, path: File, command: Int = 2) {
        val connection = PeerConnection()
        assertTrue(context.bindService(intent, connection, Context.BIND_AUTO_CREATE))
        try {
            val binder = checkNotNull(connection.connected.poll(15, TimeUnit.SECONDS))
            terminatePeerWhileHoldingLock(binder, path, command)
        } finally {
            // Stop the binding so a replacement service cannot be started for this test.
            context.unbindService(connection)
        }
    }

    @Test
    fun remoteProcessExcludesLocalWriterAndDeathReleasesLock() {
        val path = File.createTempFile("synthetic-peer-", ".lock", context.noBackupFilesDir)
        bindAndTerminate(peerIntent().putExtra("fixture", path.name), path)
        // Binder death is observed before requesting the lock again.
        JournalExclusiveLockCandidate(path).exclusive { assertTrue(path.isFile) }
        assertTrue(path.delete())
    }

    @Test
    fun remoteDeathAfterDurablePendingMarkerBlocksNewKeyAndDatabase() {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val marker = File(directory, "initialization.marker")
        val lock = File(directory, "journal.lock")
        try {
            assertFalse(keys.containsAlias(alias))
            assertFalse(marker.exists())
            bindAndTerminate(peerIntent().putExtra("pendingDirectory", directory.name), lock)
            assertArrayEquals(byteArrayOf(1), marker.readBytes())
            val backend = JournalIntegratedBackendCandidate(context, directory, alias)
            assertEquals(KeyActivation.RECOVERY_REQUIRED, JournalKeyLifecycleCandidate(backend).activate(true))
            assertFalse(keys.containsAlias(alias))
            assertFalse(File(directory, "journal.envelope").exists())
            assertFalse(File(directory, "journal.db").exists())
            assertArrayEquals(byteArrayOf(1), marker.readBytes())
        } finally {
            if (keys.containsAlias(alias)) keys.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    private fun withIntegratedFixture(block: (File, String, KeyStore, JournalIntegratedBackendCandidate) -> Unit) {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            check(!keys.containsAlias(alias))
            block(directory, alias, keys, JournalIntegratedBackendCandidate(context, directory, alias))
        } finally {
            if (keys.containsAlias(alias)) keys.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    private fun boundaryIntent(directory: File, alias: String, boundary: String): Intent =
        peerIntent().putExtra("pendingDirectory", directory.name).putExtra("alias", alias)
            .putExtra("boundary", boundary)

    @Test
    fun remoteDeathAfterWrappingKeyPreservesEnvelopeAndBlocksInitialization() =
        withIntegratedFixture { directory, alias, keys, backend ->
            backend.exclusive { backend.persistPending() }
            val lock = File(directory, "journal.lock")
            bindAndTerminate(boundaryIntent(directory, alias, "envelope"), lock)
            val envelope = File(directory, "journal.envelope")
            val encoded = envelope.readBytes()
            assertTrue(keys.containsAlias(alias))
            val restarted = JournalIntegratedBackendCandidate(context, directory, alias)
            assertEquals(KeyActivation.RECOVERY_REQUIRED, JournalKeyLifecycleCandidate(restarted).activate(true))
            assertEquals(EnvelopeState.AUTHENTICATED, restarted.exclusive { restarted.snapshot().envelope })
            assertArrayEquals(encoded, envelope.readBytes())
            assertArrayEquals(byteArrayOf(1), File(directory, "initialization.marker").readBytes())
            assertFalse(File(directory, "journal.db").exists())
        }

    @Test
    fun remoteDeathAfterReadyMarkerReopensExistingVerifiedDatabase() =
        withIntegratedFixture { directory, alias, keys, backend ->
            backend.exclusive {
                backend.persistPending()
                backend.createAndVerifyWrappedKey()
                backend.initializeAndVerifyDatabase()
            }
            val envelope = File(directory, "journal.envelope")
            val main = File(directory, "journal.db")
            val encoded = envelope.readBytes()
            val databaseBytes = main.readBytes()
            bindAndTerminate(boundaryIntent(directory, alias, "ready"), File(directory, "journal.lock"))
            assertArrayEquals(byteArrayOf(2), File(directory, "initialization.marker").readBytes())
            assertArrayEquals(databaseBytes, main.readBytes())
            val restarted = JournalIntegratedBackendCandidate(context, directory, alias)
            assertEquals(KeyActivation.EXISTING_VERIFIED, JournalKeyLifecycleCandidate(restarted).activate(true))
            assertTrue(keys.containsAlias(alias))
            assertArrayEquals(encoded, envelope.readBytes())
        }
    @Test
    fun remoteDeathPreservesAuthenticatedRecoveryIntent() {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val keys = JournalAuthenticationKeyCandidate(alias, store)
        val lock = File(directory, "journal.lock")
        val owner = JournalExclusiveLockCandidate(lock)
        val journal = JournalPersistentCandidate(directory, owner, keys)
        val identity = RecoveryIdentity(
            "synthetic-peer", KeyBinding(1, "old", KeyPurpose.DATABASE),
            KeyBinding(2, "new", KeyPurpose.DATABASE),
        )
        try {
            owner.exclusive { keys.createFresh() }
            assertEquals(JournalRead.Absent, journal.read())
            bindAndTerminate(boundaryIntent(directory, alias, "recovery-intent"), lock)
            assertEquals(JournalRead.Present(JournalRecord(identity, 0, Phase.INTENT)), journal.read())
            assertTrue(journal.append(JournalRecord(identity, 1, Phase.SWITCHED)))
            assertEquals(JournalRead.Present(JournalRecord(identity, 1, Phase.SWITCHED)), journal.read())
        } finally {
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    @Test
    fun remoteDeathDuringAuthenticatedWritePreservesEvidence() {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val keys = JournalAuthenticationKeyCandidate(alias, store)
        val lock = File(directory, "journal.lock")
        val owner = JournalExclusiveLockCandidate(lock)
        val journal = JournalPersistentCandidate(directory, owner, keys)
        val identity = RecoveryIdentity(
            "synthetic-peer", KeyBinding(1, "old", KeyPurpose.DATABASE),
            KeyBinding(2, "new", KeyPurpose.DATABASE),
        )
        val first = JournalRecord(identity, 0, Phase.INTENT)
        val next = JournalRecord(identity, 1, Phase.SWITCHED)
        val target = File(directory, "recovery.journal")
        try {
            owner.exclusive { keys.createFresh() }
            assertEquals(JournalRead.Absent, journal.read())
            assertFalse(journal.append(first))
            assertTrue(journal.append(first, initialAuthorized = true))
            assertEquals(JournalRead.Present(first), journal.read())
            val original = target.readBytes()
            bindAndTerminate(boundaryIntent(directory, alias, "recovery-interrupted"), lock, 3)
            owner.exclusive { assertArrayEquals(original, target.readBytes()) }
            val staged = checkNotNull(directory.listFiles()).filter {
                it.name.startsWith(".journal-") && it.name.endsWith(".tmp")
            }.single()
            val stagedBytes = staged.readBytes()
            owner.exclusive {
                val authenticator = JournalAuthenticator(checkNotNull(keys.existing()))
                assertEquals(first, authenticator.open(original))
                assertEquals(next, authenticator.open(stagedBytes))
            }
            assertEquals(JournalRead.Unavailable, journal.read())
            assertFalse(journal.append(next))
            assertArrayEquals(original, target.readBytes())
            assertArrayEquals(stagedBytes, staged.readBytes())
        } finally {
            if (store.containsAlias(alias)) store.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    @Test
    fun remoteInterruptedJournalBlocksExistingDatabaseWrite() =
        withIntegratedFixture { directory, alias, store, backend ->
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(backend).activate(true))
            val committed = JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)
            // Seed disposable existing data using the earlier injected-generation test contract.
            assertTrue(JournalTransactionAdmissionCandidate(backend) { 1L }.insert(1, committed))
            val authAlias = "banger-fit-synthetic-journal-auth-${UUID.randomUUID()}"
            val auth = JournalAuthenticationKeyCandidate(authAlias, store)
            val lock = File(directory, "journal.lock")
            val identity = RecoveryIdentity(
                "synthetic-peer", KeyBinding(1, "old", KeyPurpose.DATABASE),
                KeyBinding(2, "new", KeyPurpose.DATABASE),
            )
            try {
                val journal = backend.exclusive {
                    JournalFileStore(directory.toPath(), JournalAuthenticator(auth.createFresh()))
                }
                backend.exclusive { assertTrue(journal.write(JournalRecord(identity, 0, Phase.INTENT))) }
                val evidence = listOf("journal.db", "journal.envelope", "initialization.marker", "recovery.journal")
                    .map { File(directory, it) }.associateWith { it.readBytes() }
                bindAndTerminate(boundaryIntent(directory, authAlias, "recovery-interrupted"), lock, 3)
                val staged = checkNotNull(directory.listFiles()).filter {
                    it.name.startsWith(".journal-") && it.name.endsWith(".tmp")
                }.single()
                val stagedBytes = staged.readBytes()
                var opened = false
                val restarted = JournalIntegratedBackendCandidate(context, directory, alias) { opened = true }
                // Even an injected fresh COMPLETE observation must not override unavailable local evidence.
                val claimed = AnchorObservation.Verified(JournalRecord(identity, 4, Phase.COMPLETE))
                val admission = JournalTransactionAdmissionCandidate(restarted) {
                    resolveVerifiedGeneration(journal.read(), claimed, identity.replacement)
                }
                assertEquals(JournalRead.Unavailable, restarted.exclusive { journal.read() })
                assertFalse(admission.insert(2, JournalRow(UUID.randomUUID().toString(), "OTHER", 20000)))
                assertFalse(opened)
                evidence.forEach { (file, bytes) -> assertArrayEquals(bytes, file.readBytes()) }
                assertArrayEquals(stagedBytes, staged.readBytes())
                assertTrue(store.containsAlias(alias))
                assertTrue(store.containsAlias(authAlias))
            } finally {
                if (store.containsAlias(authAlias)) store.deleteEntry(authAlias)
            }
        }
}
