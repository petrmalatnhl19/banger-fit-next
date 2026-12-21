package cz.banger.fit.data

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import java.io.File
import net.zetetic.database.DatabaseErrorHandler
import net.zetetic.database.sqlcipher.SQLiteDatabase

/**
 * Disposable experiment for an already-initialized database only.
 * Deliberately does not use a create-capable native open or implement migrations.
 * Caller owns the lock and the lifetime of the secret.
 */
internal class JournalExistingOpenFactoryCandidate(
    private val file: File,
    private val secret: ByteArray,
) : SupportSQLiteOpenHelper.Factory {
    @Volatile
    var corruptionObserved = false
        private set

    override fun create(configuration: SupportSQLiteOpenHelper.Configuration): SupportSQLiteOpenHelper {
        check(configuration.name == file.absolutePath)
        return ExistingHelper(configuration.callback)
    }

    private inner class ExistingHelper(
        private val callback: SupportSQLiteOpenHelper.Callback,
    ) : SupportSQLiteOpenHelper {
        private var connection: SQLiteDatabase? = null
        private var walRequested = false
        private var closed = false

        override val databaseName: String = file.absolutePath
        override val readableDatabase: SupportSQLiteDatabase
            get() = writableDatabase
        override val writableDatabase: SupportSQLiteDatabase
            get() = synchronized(this) {
                check(!closed && !corruptionObserved)
                connection ?: openExisting().also { connection = it }
            }

        private fun openExisting(): SQLiteDatabase {
            if (JournalFileStateCandidate.inspect(file.toPath()) != DatabaseState.MAIN_PRESENT) {
                throw JournalRecoveryRequiredException()
            }
            // Throw the original SQLite exception so the vendor's cleanup still runs.
            val handler = DatabaseErrorHandler { _, failure ->
                corruptionObserved = true
                throw failure
            }
            val opened = SQLiteDatabase.openDatabase(
                file.absolutePath,
                secret,
                null,
                SQLiteDatabase.OPEN_READWRITE or SQLiteDatabase.NO_LOCALIZED_COLLATORS,
                handler,
                null,
            )
            var accepted = false
            try {
                if (opened.version != callback.version || opened.isReadOnly) {
                    throw JournalRecoveryRequiredException()
                }
                if (walRequested) check(opened.enableWriteAheadLogging())
                callback.onConfigure(opened)
                callback.onOpen(opened)
                accepted = true
                return opened
            } finally {
                if (!accepted) opened.close()
            }
        }

        override fun setWriteAheadLoggingEnabled(enabled: Boolean) = synchronized(this) {
            check(!closed)
            walRequested = enabled
            connection?.let {
                if (enabled) {
                    check(it.enableWriteAheadLogging())
                } else {
                    it.disableWriteAheadLogging()
                }
            }
            Unit
        }

        override fun close() = synchronized(this) {
            closed = true
            val opened = connection
            connection = null
            opened?.close()
            Unit
        }
    }
}
