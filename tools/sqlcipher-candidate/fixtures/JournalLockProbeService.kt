package cz.banger.fit.data

import android.app.Application
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import cz.banger.fit.data.peer.JournalActivePointerCandidate
import cz.banger.fit.data.peer.JournalPolicyCandidate
import cz.banger.fit.data.peer.DatabaseState
import cz.banger.fit.data.peer.EnvelopeState
import cz.banger.fit.data.peer.InitializationState
import cz.banger.fit.data.peer.JournalEnvelopeStoreCandidate
import cz.banger.fit.data.peer.JournalFileStateCandidate
import cz.banger.fit.data.peer.JournalInitializationMarkerCandidate
import cz.banger.fit.data.peer.JournalWrappedKeyCandidate
import cz.banger.fit.data.peer.JournalAuthenticationKeyCandidate
import cz.banger.fit.data.peer.recoveryshared.JournalAuthenticator
import cz.banger.fit.data.peer.recoveryshared.JournalFileStore
import cz.banger.fit.data.peer.recoveryshared.JournalRead
import cz.banger.fit.data.peer.recoveryshared.JournalRecord
import cz.banger.fit.data.peer.recoveryshared.KeyBinding
import cz.banger.fit.data.peer.recoveryshared.KeyPurpose
import cz.banger.fit.data.peer.recoveryshared.Phase
import cz.banger.fit.data.peer.recoveryshared.RecoveryIdentity
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.channels.FileLock
import java.security.KeyStore
import javax.crypto.SecretKey

private const val COMMAND_INTERRUPT_WRITE = 3
private const val COMMAND_INTERRUPT_SWITCH = 4
private const val COMMAND_INTERRUPT_COPY = 5

private const val PUBLIC_EXPORT_BYTES = 212

private fun interruptPolicy(alias: String, directory: File, afterReset: Boolean) {
    require(alias.startsWith("banger-fit-synthetic-journal-auth-"))
    val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    val key = checkNotNull(JournalAuthenticationKeyCandidate(alias, keys).existing())
    val journal = JournalFileStore(directory.toPath(), JournalAuthenticator(key))
    val record = (journal.read() as JournalRead.Present).record
    check(record == JournalRecord(record.identity, 2, Phase.DB_VERIFIED))
    check(record.identity.transaction == "synthetic-policy-reset")
    val pointer = File(directory, "active-generation")
    check(pointer.readText(Charsets.US_ASCII) == record.identity.replacement.identity)
    val policy = JournalPolicyCandidate(directory)
    if (afterReset) {
        policy.reset()
        check(policy.read() == "deny,none,none,off")
        Process.killProcess(Process.myPid())
        error("Peer survived completed reset")
    }
    policy.reset {
        Process.killProcess(Process.myPid())
        error("Peer survived policy interruption")
    }
}

private fun interruptCopy(directory: File) {
    val source = File(directory, "source.bngr")
    val partial = File(directory, "received.part")
    require(source.canonicalFile == source && source.isFile && source.length() == PUBLIC_EXPORT_BYTES.toLong())
    check(partial.createNewFile())
    source.inputStream().buffered().use { input ->
        FileOutputStream(partial).use { output ->
            val first = ByteArray(PUBLIC_EXPORT_BYTES / 2)
            java.io.DataInputStream(input).readFully(first)
            output.write(first)
            output.fd.sync()
            Process.killProcess(Process.myPid())
            error("Copy interruption returned")
        }
    }
}

/** Disposable debug-only peer process. Never installed in the shipping application. */
class JournalLockProbeService : Service() {
    private var descriptor: RandomAccessFile? = null
    private var held: FileLock? = null
    private var interruptedWrite: (() -> Unit)? = null
    private var copyDirectory: File? = null
    private var interruptedSwitch: (() -> Unit)? = null

    private val endpoint = Messenger(Handler(Looper.getMainLooper()) { message ->
        check(Application.getProcessName().endsWith(":journal_probe"))
        // Only same-UID callers can bind to this non-exported fixture.
        when (message.what) {
            1 -> message.replyTo.send(Message.obtain(null, 1, Process.myPid(), 0))
            2 -> Process.killProcess(Process.myPid())
            COMMAND_INTERRUPT_WRITE -> checkNotNull(interruptedWrite).invoke()
            COMMAND_INTERRUPT_COPY -> interruptCopy(checkNotNull(copyDirectory))
            COMMAND_INTERRUPT_SWITCH -> checkNotNull(interruptedSwitch).invoke()
            else -> error("Unknown synthetic lock probe command")
        }
        true
    })

    override fun onBind(intent: Intent): IBinder {
        check(Application.getProcessName().endsWith(":journal_probe"))
        val pendingDirectory = pendingDirectory(intent)
        val path = pendingDirectory?.let { File(it, "journal.lock") } ?: standaloneLock(intent)
        val file = RandomAccessFile(path, "rw")
        try {
            check(descriptor == null)
            held = checkNotNull(file.channel.tryLock())
            descriptor = file
            pendingDirectory?.let { persistBoundary(intent, it) }
        } finally {
            if (descriptor !== file) file.close()
        }
        return endpoint.binder
    }

    private fun persistBoundary(intent: Intent, directory: File) {
        when (val boundary = intent.getStringExtra("boundary") ?: "pending") {
            "backup-copy" -> copyDirectory = directory
            "recovery-intent" -> persistRecoveryIntent(intent, directory)
            "recovery-interrupted" -> {
                interruptedWrite = { persistRecoveryIntent(intent, directory, interrupt = true) }
            }
            "policy-interrupted" -> {
                val afterReset = intent.getBooleanExtra("afterReset", false)
                interruptedSwitch = { interruptPolicy(syntheticAlias(intent), directory, afterReset) }
            }
            "generation-switch-interrupted" -> {
                interruptedSwitch = { interruptGenerationSwitch(intent, directory) }
            }
            else -> persistInitializationBoundary(intent, directory, boundary)
        }
    }

    private fun persistInitializationBoundary(intent: Intent, directory: File, boundary: String) {
        val marker = JournalInitializationMarkerCandidate(File(directory, "initialization.marker"))
        when (boundary) {
            "pending" -> marker.persistPending()
            "envelope" -> {
                check(marker.inspect() == InitializationState.PENDING)
                val alias = syntheticAlias(intent)
                val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                val envelope = JournalEnvelopeStoreCandidate(File(directory, "journal.envelope"), alias)
                JournalWrappedKeyCandidate(alias, envelope, keys).create()
            }
            "ready" -> persistReady(intent, directory, marker)
            else -> error("Unknown synthetic initialization boundary")
        }
    }

    private fun persistRecoveryIntent(intent: Intent, directory: File, interrupt: Boolean = false) {
        val alias = syntheticAlias(intent)
        require(alias.startsWith("banger-fit-synthetic-journal-auth-"))
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val key = checkNotNull(JournalAuthenticationKeyCandidate(alias, keys).existing())
        val journal = JournalFileStore(directory.toPath(), JournalAuthenticator(key)) {
            if (interrupt) {
                Process.killProcess(Process.myPid())
                error("Synthetic process termination returned")
            }
        }
        val identity = RecoveryIdentity(
            "synthetic-peer", KeyBinding(1, "old", KeyPurpose.DATABASE),
            KeyBinding(2, "new", KeyPurpose.DATABASE),
        )
        val first = JournalRecord(identity, 0, Phase.INTENT)
        if (interrupt) {
            check(journal.read() == JournalRead.Present(first))
            check(journal.write(JournalRecord(identity, 1, Phase.SWITCHED)))
        } else {
            check(journal.read() == JournalRead.Absent)
            check(journal.write(first))
        }
    }


    private fun interruptGenerationSwitch(intent: Intent, directory: File) {
        val alias = syntheticAlias(intent)
        require(alias.startsWith("banger-fit-synthetic-journal-auth-"))
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val key = checkNotNull(JournalAuthenticationKeyCandidate(alias, keys).existing())
        val journal = JournalFileStore(directory.toPath(), JournalAuthenticator(key))
        val current = journal.read() as? JournalRead.Present ?: error("Missing authenticated INTENT")
        val record = current.record
        check(record == JournalRecord(record.identity, 0, Phase.INTENT))
        check(record.identity.transaction == "synthetic-slot-switch")
        val pointer = File(directory, "active-generation")
        check(pointer.readText(Charsets.US_ASCII) == record.identity.old.identity)
        // Both variants replace and sync the pointer under the same exclusive owner.
        JournalActivePointerCandidate.replace(pointer, record.identity.replacement.identity)
        val advanceJournal = intent.getBooleanExtra("advanceJournal", false)
        if (advanceJournal) {
            check(journal.write(JournalRecord(record.identity, 1, Phase.SWITCHED)))
        }
        // Witness distinguishes pointer-only from completed authenticated journal write.
        val witness = File(directory, "synthetic-switch-synced")
        check(witness.createNewFile())
        FileOutputStream(witness).use {
            it.write(if (advanceJournal) 2 else 1)
            it.fd.sync()
        }
        Process.killProcess(Process.myPid())
        error("Synthetic process termination returned")
    }

    private fun persistReady(intent: Intent, directory: File, marker: JournalInitializationMarkerCandidate) {
        // The instrumented caller has already created and verified the database under the same lock.
        val alias = syntheticAlias(intent)
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val key = keys.getKey(alias, null) as? SecretKey
        val envelope = JournalEnvelopeStoreCandidate(File(directory, "journal.envelope"), alias)
        check(envelope.inspect(key) == EnvelopeState.AUTHENTICATED)
        check(JournalFileStateCandidate.inspect(File(directory, "journal.db").toPath()) == DatabaseState.MAIN_PRESENT)
        marker.persistReady()
    }

    private fun syntheticAlias(intent: Intent): String =
        checkNotNull(intent.getStringExtra("alias")).also { require(it.startsWith("banger-fit-synthetic-")) }

    private fun standaloneLock(intent: Intent): File {
        val name = checkNotNull(intent.getStringExtra("fixture"))
        require(name.startsWith("synthetic-peer-") && name.endsWith(".lock") && File(name).name == name)
        return File(noBackupFilesDir, name)
    }

    private fun pendingDirectory(intent: Intent): File? {
        val name = intent.getStringExtra("pendingDirectory") ?: return null
        require(name.startsWith("synthetic-integrated-") && File(name).name == name)
        val root = noBackupFilesDir.canonicalFile
        val directory = File(root, name)
        require(directory.canonicalFile == directory && directory.isDirectory)
        return directory
    }

    override fun onDestroy() {
        try {
            held?.release()
        } finally {
            descriptor?.close()
            super.onDestroy()
        }
    }
}

/** A separate disposable writer. The test owns the only readable endpoint. */
class SyntheticTransferProvider : android.content.ContentProvider() {
    private var writer: android.os.ParcelFileDescriptor.AutoCloseOutputStream? = null

    override fun onCreate(): Boolean = Application.getProcessName().endsWith(":transfer_probe")

    override fun openFile(uri: android.net.Uri, mode: String): android.os.ParcelFileDescriptor {
        require(mode == "r" && uri.path == "/fixture")
        check(writer == null)
        val (read, write) = android.os.ParcelFileDescriptor.createReliablePipe()
        writer = android.os.ParcelFileDescriptor.AutoCloseOutputStream(write)
        return read
    }

    override fun call(method: String, arg: String?, extras: android.os.Bundle?): android.os.Bundle {
        check(Application.getProcessName().endsWith(":transfer_probe"))
        check(android.os.Binder.getCallingUid() == Process.myUid())
        when (method) {
            "prefix" -> {
                val bytes = checkNotNull(extras?.getByteArray("bytes"))
                require(bytes.size == PUBLIC_EXPORT_BYTES / 2)
                checkNotNull(writer).write(bytes)
            }
            "interrupt" -> {
                check(writer != null)
                Process.killProcess(Process.myPid())
                error("Unexpected return after process termination")
            }
            else -> error("Unexpected transfer command")
        }
        return android.os.Bundle().apply { putInt("pid", Process.myPid()) }
    }

    override fun getType(uri: android.net.Uri) = "application/octet-stream"
    override fun query(
        uri: android.net.Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?,
    ): android.database.Cursor? = null

    override fun insert(uri: android.net.Uri, values: android.content.ContentValues?): android.net.Uri? = null
    override fun delete(uri: android.net.Uri, selection: String?, selectionArgs: Array<out String>?) = 0
    override fun update(
        uri: android.net.Uri, values: android.content.ContentValues?,
        selection: String?, selectionArgs: Array<out String>?,
    ) = 0
}
