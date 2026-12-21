package cz.banger.fit.data

import android.database.sqlite.SQLiteException
import cz.banger.fit.data.JournalFileStateCandidate.Kind
import java.io.File
import net.zetetic.database.DatabaseErrorHandler
import net.zetetic.database.sqlcipher.SQLiteDatabase

internal class JournalRecoveryRequiredException(cause: Throwable? = null) :
    IllegalStateException("Journal requires recovery; existing artifacts must be preserved", cause)

/**
 * Synthetic candidate; caller holds exclusive ownership. A read-only native check must precede
 * any writable open of an existing database. Ambiguous sidecars require a separate recovery path.
 * This does not replace a non-destructive Room error handler or prove crash consistency.
 */
internal object JournalReadOnlyPreflightCandidate {
    fun verify(file: File, secret: ByteArray) {
        requireCleanFile(file)
        System.loadLibrary("sqlcipher")
        // Propagate the original exception instead of deleting evidence or allowing an open retry.
        val preserve = DatabaseErrorHandler { _, failure -> throw failure }
        try {
            SQLiteDatabase.openDatabase(
                file.absolutePath,
                secret,
                null,
                SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS,
                preserve,
                null,
            ).use { database -> verifyIntegrity(database) }
        } catch (failure: SQLiteException) {
            throw JournalRecoveryRequiredException(failure)
        }
    }

    private fun requireCleanFile(file: File) {
        val path = file.toPath()
        val primary = JournalFileStateCandidate.inspect(path)
        val sidecarPresent = listOf("-wal", "-shm", "-journal").any { suffix ->
            JournalFileStateCandidate.kind(path.resolveSibling(path.fileName.toString() + suffix)) != Kind.ABSENT
        }
        if (primary != DatabaseState.MAIN_PRESENT || sidecarPresent || file.length() == 0L) {
            throw JournalRecoveryRequiredException()
        }
    }

    private fun verifyIntegrity(database: SQLiteDatabase) {
        if (!cipherIntegrityValid(database) || !sqliteIntegrityValid(database) || !schemaReadable(database)) {
            throw JournalRecoveryRequiredException()
        }
    }

    private fun cipherIntegrityValid(database: SQLiteDatabase): Boolean =
        database.query("PRAGMA cipher_integrity_check").use { cursor -> !cursor.moveToFirst() }

    private fun sqliteIntegrityValid(database: SQLiteDatabase): Boolean =
        database.query("PRAGMA integrity_check").use { cursor ->
            cursor.moveToFirst() && cursor.getString(0) == "ok" && !cursor.moveToNext()
        }

    private fun schemaReadable(database: SQLiteDatabase): Boolean =
        database.query("SELECT COUNT(*) FROM activity_journal").use { cursor -> cursor.moveToFirst() }
}
