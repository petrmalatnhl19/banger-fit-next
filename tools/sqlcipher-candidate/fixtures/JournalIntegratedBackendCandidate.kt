package cz.banger.fit.data

import android.content.Context
import android.database.sqlite.SQLiteException
import androidx.room.Room
import java.io.File
import java.security.KeyStore
import javax.crypto.SecretKey
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Synthetic, disposable Android fixture: exercises actual adapters as one transaction coordinator.
 * Never use for production or real records. Room corruption handling and process-death behavior
 * remain separate acceptance gates. All database handles close before releasing the journal lock.
 */
internal class JournalIntegratedBackendCandidate(
    private val context: Context,
    directory: File,
    private val alias: String,
    ownerDirectory: File = directory,
    private val afterPreflight: () -> Unit = {},
) : KeyLifecycleBackend {
    private val databaseFile = File(directory, "journal.db")
    private val marker = JournalInitializationMarkerCandidate(File(directory, "initialization.marker"))
    private val envelope = JournalEnvelopeStoreCandidate(File(directory, "journal.envelope"), alias)
    private val lock = JournalExclusiveLockCandidate(File(ownerDirectory, "journal.lock"))
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    init {
        require(alias.startsWith("banger-fit-synthetic-"))
        require(directory.parentFile?.canonicalFile == context.noBackupFilesDir.canonicalFile)
        require(directory.name.startsWith("synthetic-integrated-"))
        require(directory.canonicalFile == directory.absoluteFile && directory.isDirectory)
        require(ownerDirectory.parentFile?.canonicalFile == context.noBackupFilesDir.canonicalFile)
        require(ownerDirectory.name.startsWith("synthetic-integrated-"))
        require(ownerDirectory.canonicalFile == ownerDirectory.absoluteFile && ownerDirectory.isDirectory)
    }

    override fun <T> exclusive(block: () -> T): T = lock.exclusive(block)

    private fun existingKey(): SecretKey? = keyStore.getKey(alias, null) as? SecretKey

    override fun snapshot(): KeySnapshot {
        val present = keyStore.containsAlias(alias)
        val key = if (present) existingKey() else null
        val aliasState = when {
            !present -> AliasState.ABSENT
            key != null && key.encoded == null -> AliasState.USABLE
            else -> AliasState.UNUSABLE
        }
        return KeySnapshot(
            JournalFileStateCandidate.inspect(databaseFile.toPath()),
            envelope.inspect(key),
            aliasState,
            marker.inspect(),
        )
    }

    override fun persistPending() = marker.persistPending()

    override fun createAndVerifyWrappedKey() {
        check(marker.inspect() == InitializationState.PENDING)
        JournalWrappedKeyCandidate(alias, envelope, keyStore).create()
    }

    override fun initializeAndVerifyDatabase() {
        check(marker.inspect() == InitializationState.PENDING)
        check(JournalFileStateCandidate.inspect(databaseFile.toPath()) == DatabaseState.ABSENT)
        withDatabase(verifyExisting = false) { verifySchema(it) }
        check(JournalFileStateCandidate.inspect(databaseFile.toPath()) == DatabaseState.MAIN_PRESENT)
    }

    override fun persistReady() = marker.persistReady()

    override fun verifyExistingDatabase() {
        check(classifyKeySnapshot(snapshot()) == KeyDecision.ATTEMPT_EXISTING_OPEN)
        withDatabase(verifyExisting = true) { verifySchema(it) }
    }

    private fun verifySchema(database: JournalDatabase) {
        database.openHelper.writableDatabase.query("SELECT COUNT(*) FROM activity_journal").use { cursor ->
            check(cursor.moveToFirst())
            check(cursor.getLong(0) >= 0)
        }
    }

    // Only the synthetic tests use this access method, under the same exclusive lock.
    fun <T> withVerifiedDatabase(block: (JournalDatabase) -> T): T = exclusive {
        check(classifyKeySnapshot(snapshot()) == KeyDecision.ATTEMPT_EXISTING_OPEN)
        withDatabase(verifyExisting = true, block = block)
    }

    // Reject stale or unknown generations before constructing a lazy Room instance.
    fun withAdmittedDatabase(admit: () -> Boolean, block: (JournalDatabase) -> Unit): Boolean = exclusive {
        if (!admit()) {
            false
        } else {
            check(classifyKeySnapshot(snapshot()) == KeyDecision.ATTEMPT_EXISTING_OPEN)
            withDatabase(verifyExisting = true, block = block)
            true
        }
    }

    private fun <T> withDatabase(verifyExisting: Boolean, block: (JournalDatabase) -> T): T {
        val secret = envelope.load(checkNotNull(existingKey()))
        try {
            if (verifyExisting) {
                val probeSecret = secret.copyOf()
                try {
                    JournalReadOnlyPreflightCandidate.verify(databaseFile, probeSecret)
                } finally {
                    probeSecret.fill(0)
                }
            }
            val existingFactory = if (verifyExisting) {
                afterPreflight()
                JournalExistingOpenFactoryCandidate(databaseFile, secret)
            } else {
                null
            }
            System.loadLibrary("sqlcipher")
            val database = Room.databaseBuilder(context, JournalDatabase::class.java, databaseFile.absolutePath)
                .openHelperFactory(existingFactory ?: SupportOpenHelperFactory(secret))
                .build()
            return try {
                block(database)
            } catch (failure: SQLiteException) {
                if (existingFactory?.corruptionObserved == true) {
                    throw JournalRecoveryRequiredException(failure)
                }
                throw failure
            } finally {
                database.close()
            }
        } finally {
            secret.fill(0)
        }
    }
}
