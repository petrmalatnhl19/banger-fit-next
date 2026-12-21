package cz.banger.fit.data

import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityKind
import java.io.File
import java.nio.file.Files
import java.security.KeyStore
import java.time.LocalDate
import java.util.UUID
import javax.crypto.SecretKey
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.SQLiteDatabase
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JournalIntegratedBackendCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun withFixture(block: (File, String, KeyStore) -> Unit) {
        val directory = Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            check(!keys.containsAlias(alias))
            block(directory, alias, keys)
        } finally {
            if (keys.containsAlias(alias)) keys.deleteEntry(alias)
            assertTrue(directory.deleteRecursively())
        }
    }

    private fun backend(directory: File, alias: String) =
        JournalIntegratedBackendCandidate(context, directory, alias)

    @Test
    fun explicitInitializationAndRestartPreserveSyntheticRecord() = withFixture { directory, alias, keys ->
        val original = backend(directory, alias)
        val coordinator = JournalKeyLifecycleCandidate(original)
        assertEquals(KeyActivation.NOT_INITIALIZED, coordinator.activate(false))
        assertFalse(keys.containsAlias(alias))
        assertFalse(File(directory, "journal.db").exists())
        assertEquals(KeyActivation.INITIALIZED, coordinator.activate(true))
        val encoded = File(directory, "journal.envelope").readBytes()
        val day = LocalDate.of(2026, 1, 1)
        val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)
        original.withVerifiedDatabase { database ->
            runBlocking { assertTrue(RoomJournalRepository(database.journalDao()).insert(entry)) }
        }

        val reopened = backend(directory, alias)
        assertEquals(KeyActivation.EXISTING_VERIFIED, JournalKeyLifecycleCandidate(reopened).activate(true))
        reopened.withVerifiedDatabase { database ->
            runBlocking {
                assertEquals(listOf(entry), RoomJournalRepository(database.journalDao()).listBetween(day, day))
            }
        }
        assertArrayEquals(encoded, File(directory, "journal.envelope").readBytes())
        assertTrue(keys.containsAlias(alias))
    }

    @Test
    fun missingSyntheticKeystoreAliasBlocksRecreationAndPreservesFiles() = withFixture { directory, alias, keys ->
        val coordinator = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.INITIALIZED, coordinator.activate(true))
        val names = listOf("journal.db", "journal.envelope", "initialization.marker")
        val before = names.associateWith { File(directory, it).readBytes() }
        keys.deleteEntry(alias)
        val restarted = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.RECOVERY_REQUIRED, restarted.activate(true))
        assertFalse(keys.containsAlias(alias))
        before.forEach { (name, bytes) -> assertArrayEquals(bytes, File(directory, name).readBytes()) }
    }

    @Test
    fun interruptedPendingMarkerBlocksAutomaticRetry() = withFixture { directory, alias, keys ->
        val original = backend(directory, alias)
        original.exclusive { original.persistPending() }
        val restarted = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.RECOVERY_REQUIRED, restarted.activate(true))
        assertFalse(keys.containsAlias(alias))
        assertFalse(File(directory, "journal.envelope").exists())
        assertFalse(File(directory, "journal.db").exists())
        assertArrayEquals(byteArrayOf(1), File(directory, "initialization.marker").readBytes())
    }

    private fun expectRecovery(block: () -> Unit) {
        try {
            block()
            fail("Damaged storage unexpectedly opened")
        } catch (_: JournalRecoveryRequiredException) {
            // Expected: read-only preflight blocked the writable open.
        }
    }

    @Test
    fun damagedHeaderAndPageAreRejectedWithoutChangingEvidence() = withFixture { directory, alias, keys ->
        val coordinator = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.INITIALIZED, coordinator.activate(true))
        val main = File(directory, "journal.db")
        val encoded = main.readBytes()
        assertTrue(encoded.size > 4096)
        for (suffix in listOf("-wal", "-shm", "-journal")) {
            assertFalse(File(directory, "journal.db$suffix").exists())
        }
        val headerDamage = encoded.copyOf().also { it.fill(0, 0, 128) }
        val pageDamage = encoded.copyOf().also {
            val offset = it.size / 2 + 128
            it[offset] = (it[offset].toInt() xor 1).toByte()
        }
        val envelope = File(directory, "journal.envelope")
        val before = envelope.readBytes()
        for (damaged in listOf(headerDamage, pageDamage)) {
            main.writeBytes(damaged)
            val restarted = JournalKeyLifecycleCandidate(backend(directory, alias))
            expectRecovery { restarted.activate(true) }
            assertArrayEquals(damaged, main.readBytes())
            assertArrayEquals(before, envelope.readBytes())
            assertArrayEquals(byteArrayOf(2), File(directory, "initialization.marker").readBytes())
            assertTrue(keys.containsAlias(alias))
        }
    }

    @Test
    fun unexpectedWalIsPreservedBeforeAnyDatabaseOpen() = withFixture { directory, alias, _ ->
        val coordinator = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.INITIALIZED, coordinator.activate(true))
        val main = File(directory, "journal.db")
        val snapshot = main.readBytes()
        val wal = File(directory, "journal.db-wal")
        assertFalse(wal.exists())
        val evidence = byteArrayOf(7, 1, 4)
        wal.writeBytes(evidence)
        expectRecovery { JournalKeyLifecycleCandidate(backend(directory, alias)).activate(true) }
        assertArrayEquals(snapshot, main.readBytes())
        assertArrayEquals(evidence, wal.readBytes())
    }

    @Test
    fun missingAfterSuccessfulPreflightDoesNotRecreate() = withFixture { directory, alias, _ ->
        val original = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.INITIALIZED, original.activate(true))
        val main = File(directory, "journal.db")
        val held = File(directory, "preserved.db")
        val encoded = main.readBytes()
        val envelope = File(directory, "journal.envelope")
        val wrapped = envelope.readBytes()
        val marker = File(directory, "initialization.marker")
        val ready = marker.readBytes()
        var preflightPassed = false
        val probe = JournalIntegratedBackendCandidate(context, directory, alias) {
            preflightPassed = true
            Files.move(main.toPath(), held.toPath())
        }
        expectRecovery { probe.withVerifiedDatabase { it.openHelper.writableDatabase } }
        assertTrue(preflightPassed)
        assertFalse(main.exists())
        assertArrayEquals(encoded, held.readBytes())
        assertArrayEquals(wrapped, envelope.readBytes())
        assertArrayEquals(ready, marker.readBytes())
    }

    @Test
    fun existingVersionZeroIsNeverTreatedAsFreshDatabase() = withFixture { directory, alias, keys ->
        val original = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.INITIALIZED, original.activate(true))
        val main = File(directory, "journal.db")
        val envelope = File(directory, "journal.envelope")
        val secret = JournalEnvelopeStoreCandidate(envelope, alias).load(keys.getKey(alias, null) as SecretKey)
        try {
            SQLiteDatabase.openDatabase(
                main.absolutePath,
                secret,
                null,
                SQLiteDatabase.OPEN_READWRITE,
                null,
                null,
            ).use { it.version = 0 }
        } finally {
            secret.fill(0)
        }
        val damaged = main.readBytes()
        val wrapped = envelope.readBytes()
        expectRecovery { backend(directory, alias).withVerifiedDatabase { it.openHelper.writableDatabase } }
        assertArrayEquals(damaged, main.readBytes())
        assertArrayEquals(wrapped, envelope.readBytes())
        assertArrayEquals(byteArrayOf(2), File(directory, "initialization.marker").readBytes())
    }

    // Deliberately malformed schema in a disposable, encrypted synthetic fixture only.
    private fun corruptSchema(main: File, envelope: File, alias: String, keys: KeyStore) {
        val secret = JournalEnvelopeStoreCandidate(envelope, alias).load(keys.getKey(alias, null) as SecretKey)
        try {
            SQLiteDatabase.openDatabase(
                main.absolutePath,
                secret,
                null,
                SQLiteDatabase.OPEN_READWRITE,
                null,
                null,
            ).use { database ->
                database.execSQL("PRAGMA writable_schema=ON")
                database.execSQL("UPDATE sqlite_master SET sql='CREATE TABLE activity_journal(' " +
                    "WHERE name='activity_journal'")
            }
        } finally {
            secret.fill(0)
        }
    }

    @Test
    fun nativeWritableCorruptionHandlerPreservesMalformedSchema() = withFixture { directory, alias, keys ->
        val original = JournalKeyLifecycleCandidate(backend(directory, alias))
        assertEquals(KeyActivation.INITIALIZED, original.activate(true))
        val main = File(directory, "journal.db")
        val envelope = File(directory, "journal.envelope")
        val wrapped = envelope.readBytes()
        val marker = File(directory, "initialization.marker")
        val ready = marker.readBytes()
        var damaged: ByteArray? = null
        val probe = JournalIntegratedBackendCandidate(context, directory, alias) {
            corruptSchema(main, envelope, alias, keys)
            damaged = main.readBytes()
        }
        try {
            probe.withVerifiedDatabase { it.openHelper.writableDatabase }
            fail("Malformed schema unexpectedly opened")
        } catch (failure: JournalRecoveryRequiredException) {
            // The adapter only attaches a native SQLite failure when its corruption callback ran.
            assertTrue(failure.cause is SQLiteDatabaseCorruptException)
        }
        assertArrayEquals(checkNotNull(damaged), main.readBytes())
        assertArrayEquals(wrapped, envelope.readBytes())
        assertArrayEquals(ready, marker.readBytes())
        assertTrue(keys.containsAlias(alias))
    }

    @Test
    fun ordinarySqlErrorDoesNotTriggerRecoveryOrLoseRecords() = withFixture { directory, alias, keys ->
        val original = backend(directory, alias)
        assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(original).activate(true))
        val day = LocalDate.of(2026, 1, 1)
        val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)
        original.withVerifiedDatabase { database ->
            runBlocking { assertTrue(RoomJournalRepository(database.journalDao()).insert(entry)) }
        }
        val envelope = File(directory, "journal.envelope")
        val wrapped = envelope.readBytes()
        val marker = File(directory, "initialization.marker")
        val ready = marker.readBytes()
        try {
            original.withVerifiedDatabase { database ->
                database.openHelper.writableDatabase.query("SELECT * FROM synthetic_missing_table").use {
                    it.moveToFirst()
                }
            }
            fail("Missing table unexpectedly queried")
        } catch (failure: SQLiteException) {
            assertFalse(failure is SQLiteDatabaseCorruptException)
        }
        val restarted = backend(directory, alias)
        assertEquals(KeyActivation.EXISTING_VERIFIED, JournalKeyLifecycleCandidate(restarted).activate(false))
        restarted.withVerifiedDatabase { database ->
            runBlocking {
                assertEquals(listOf(entry), RoomJournalRepository(database.journalDao()).listBetween(day, day))
            }
        }
        assertArrayEquals(wrapped, envelope.readBytes())
        assertArrayEquals(ready, marker.readBytes())
        assertTrue(keys.containsAlias(alias))
    }
}
