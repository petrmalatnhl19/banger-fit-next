package cz.banger.fit.data

import android.database.sqlite.SQLiteException
import android.util.Log
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityKind
import java.io.File
import java.security.SecureRandom
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Staged test-only fixture; moved to androidTest only after dependency review.
 * Random synthetic keys and records, never actual app data.
 */
@RunWith(AndroidJUnit4::class)
class EncryptedJournalCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val day = LocalDate.of(2026, 1, 1)

    private suspend fun withEncryptedDatabase(
        name: String,
        secret: ByteArray,
        block: suspend (JournalDatabase) -> Unit,
    ) {
        System.loadLibrary("sqlcipher")
        val keyCopy = secret.copyOf()
        try {
            val database = Room.databaseBuilder(context, JournalDatabase::class.java, name)
                .openHelperFactory(SupportOpenHelperFactory(keyCopy))
                .build()
            try {
                block(database)
            } finally {
                database.close()
            }
        } finally {
            // The factory retains the array; do not zero it before closing Room.
            keyCopy.fill(0)
        }
    }

    private fun randomSecret() = ByteArray(32).also { SecureRandom().nextBytes(it) }

    private fun ByteArray.containsBytes(pattern: ByteArray): Boolean {
        if (pattern.size > size) return false
        return (0..size - pattern.size).any { offset ->
            pattern.indices.all { this[offset + it] == pattern[it] }
        }
    }

    private fun assertNoSamplePlaintext(database: File, id: UUID) {
        assertTrue(database.isFile && database.length() > 0)
        val header = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
        val marker = id.toString().toByteArray(Charsets.UTF_8)
        val files = listOf(database, File(database.path + "-wal"), File(database.path + "-journal"),
            File(database.path + "-shm"))
        for (file in files.filter { it.isFile }) {
            val bytes = file.readBytes()
            assertFalse(
                "Unexpected clear SQLite header",
                file == database && bytes.take(header.size) == header.toList(),
            )
            assertFalse("Synthetic identifier exposed in database storage", bytes.containsBytes(marker))
        }
    }

    @Test
    fun encryptedRoundTripAndWrongKeyPreserveRecords() = runBlocking<Unit> {
        val name = "synthetic-encrypted-${UUID.randomUUID()}.db"
        val file = context.getDatabasePath(name)
        val key = randomSecret()
        val wrongKey = key.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.WALK, day)
        try {
            withEncryptedDatabase(name, key) { database ->
                assertTrue(RoomJournalRepository(database.journalDao()).insert(entry))
                assertNoSamplePlaintext(file, entry.id)
            }
            assertNoSamplePlaintext(file, entry.id)
            val snapshot = file.readBytes()

            try {
                withEncryptedDatabase(name, wrongKey) { database ->
                    RoomJournalRepository(database.journalDao()).listBetween(day, day)
                    fail("Wrong key unexpectedly opened the database")
                }
            } catch (_: SQLiteException) {
                // A database error is the expected rejection, not a generic failure.
            }

            assertTrue("Wrong key must not remove the file", file.isFile)
            assertArrayEquals("Wrong key modified the database", snapshot, file.readBytes())

            withEncryptedDatabase(name, key) { database ->
                assertEquals(listOf(entry), RoomJournalRepository(database.journalDao()).listBetween(day, day))
            }
        } finally {
            key.fill(0)
            wrongKey.fill(0)
            context.deleteDatabase(name)
        }
    }

    @Test
    fun nativeIdentityAndPageIntegrity() = runBlocking<Unit> {
        val name = "synthetic-native-${UUID.randomUUID()}.db"
        val key = randomSecret()
        try {
            withEncryptedDatabase(name, key) { database ->
                assertTrue(RoomJournalRepository(database.journalDao()).insert(
                    ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day),
                ))
                val connection = database.openHelper.writableDatabase
                fun scalar(sql: String): String = connection.query(sql).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    cursor.getString(0).orEmpty().also { assertTrue(it.isNotBlank()) }
                }
                val cipher = scalar("PRAGMA cipher_version")
                val sqlite = scalar("SELECT sqlite_version()")
                val provider = scalar("PRAGMA cipher_provider")
                val providerVersion = scalar("PRAGMA cipher_provider_version")
                assertTrue(cipher.startsWith("4.22.0"))
                assertEquals("3.55.0", sqlite)
                assertEquals("1", scalar("PRAGMA cipher_use_hmac"))
                connection.query("PRAGMA cipher_integrity_check").use { cursor ->
                    assertFalse("Encrypted page HMAC check returned errors", cursor.moveToFirst())
                }
                // Report public component identifiers only, never key or record values.
                Log.i(
                    "BangerCipherCandidate",
                    "cipher=$cipher sqlite=$sqlite provider=$provider version=$providerVersion",
                )
            }
        } finally {
            key.fill(0)
            context.deleteDatabase(name)
        }
    }
}
