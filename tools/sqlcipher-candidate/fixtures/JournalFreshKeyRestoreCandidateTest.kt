package cz.banger.fit.data

import android.content.ContentValues
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityKind
import java.io.File
import java.io.FileNotFoundException
import java.nio.file.Files
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.MessageDigest
import java.time.LocalDate
import java.util.UUID
import javax.crypto.SecretKey
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Disposable recovery tests using exclusively synthetic input. */
@RunWith(AndroidJUnit4::class)
class JournalFreshKeyRestoreCandidateTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val day = LocalDate.of(2026, 1, 1)

    private fun directory(): File =
        Files.createTempDirectory(context.noBackupFilesDir.toPath(), "synthetic-integrated-")
            .toFile().canonicalFile

    private class Target(val directory: File) {
        val alias = "banger-fit-synthetic-${UUID.randomUUID()}"
        val main = File(directory, "journal.db")
        val envelope = File(directory, "journal.envelope")
        fun evidence(): Map<File, ByteArray> {
            val files = listOf(main, envelope, File(directory, "initialization.marker"))
            assertEquals(files.toSet(), checkNotNull(directory.listFiles()).toSet())
            return files.associateWith { it.readBytes() }
        }
    }

    private fun backend(target: Target, owner: File) =
        JournalIntegratedBackendCandidate(context, target.directory, target.alias, owner)

    private fun rows(backend: JournalIntegratedBackendCandidate): List<ActivityJournalEntry> =
        backend.withVerifiedDatabase { database ->
            runBlocking { RoomJournalRepository(database.journalDao()).listBetween(day, day) }
        }

    private fun insert(backend: JournalIntegratedBackendCandidate, entry: ActivityJournalEntry) =
        backend.withVerifiedDatabase { database ->
            runBlocking { assertTrue(RoomJournalRepository(database.journalDao()).insert(entry)) }
        }

    private fun withSecret(target: Target, keys: KeyStore, block: (ByteArray) -> Unit) {
        val key = keys.getKey(target.alias, null) as SecretKey
        val secret = JournalEnvelopeStoreCandidate(target.envelope, target.alias).load(key)
        try {
            block(secret)
        } finally {
            secret.fill(0)
        }
    }

    private fun expectWrongKey(file: File, secret: ByteArray) {
        try {
            JournalReadOnlyPreflightCandidate.verify(file, secret)
            fail("Other generation key unexpectedly authenticated database")
        } catch (_: JournalRecoveryRequiredException) {
            // Expected: read-only native preflight refuses the wrong key without repair.
        }
    }

    // Native opens may leave sidecars even with read-only flags. Probe independent byte copies,
    // never the retained databases. Each probe starts with only an identical primary file.
    private fun verifyKeyPair(target: Target, correct: ByteArray, wrong: ByteArray) {
        val probes = directory()
        try {
            val positive = File(probes, "correct.db")
            val negative = File(probes, "wrong.db")
            Files.copy(target.main.toPath(), positive.toPath())
            Files.copy(target.main.toPath(), negative.toPath())
            val before = target.main.readBytes()
            assertArrayEquals(before, positive.readBytes())
            assertArrayEquals(before, negative.readBytes())
            JournalReadOnlyPreflightCandidate.verify(positive, correct)
            expectWrongKey(negative, wrong)
            assertArrayEquals(before, positive.readBytes())
            assertArrayEquals(before, negative.readBytes())
        } finally {
            assertTrue(probes.deleteRecursively())
        }
    }

    private fun verifyKeySeparation(source: Target, destination: Target, keys: KeyStore) {
        withSecret(source, keys) { original ->
            withSecret(destination, keys) { fresh ->
                assertFalse(original.contentEquals(fresh))
                verifyKeyPair(source, original, fresh)
                verifyKeyPair(destination, fresh, original)
            }
        }
    }

    private fun portableRow(): ByteArray {
        val encoded =
            "424e475254455354010160ea746686e1860787b205c3a76ea7e0f7d49e4f4163d7a133c9eb96c2" +
            "b3c224cf02911c57138276208e06419e96a1b20fc6da50426a397b3b38e37b3306968e8bff03c8" +
            "e75494490000003ed1469ffd2a5af3227249f44c025d7e861bd32a9aca48dd04db5c5327d32887" +
            "6389cc933ebd73579d56e61e80bf071a0236d479d43862071d73d5d9ebeba8df67322cd51c09ff" +
            "bddacbb63d7807be98bbdfcc7af6670f08f198b497484dd0cef9a6857d3e51e59371409aab89e2" +
            "73a52f6fec10b5b09df5b180acd1c6c116"
        return encoded.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }

    private fun restoreRow(blob: ByteArray, secret: ByteArray, destination: Target, owner: File) {
        val fields = PortableBackupEnvelopeCandidate.syntheticRow(blob, secret)
        val entry = ActivityJournalEntry(
            UUID.fromString(fields[1]),
            ActivityKind.valueOf(fields[2]),
            LocalDate.parse(fields[3]),
        )
        val target = backend(destination, owner)
        assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(target).activate(true))
        assertTrue(rows(target).isEmpty())
        insert(target, entry)
    }

    private fun assertRejectedBeforeCreation(action: () -> Unit, target: Target, keys: KeyStore) {
        try {
            action()
            fail("Invalid backup reached database creation")
        } catch (_: GeneralSecurityException) {
            assertFalse(keys.containsAlias(target.alias))
            assertTrue(checkNotNull(target.directory.listFiles()).isEmpty())
        }
    }

    @Test
    fun revokedGrantDuringSegmentedImportPreservesExistingDatabase() {
        val owner = directory()
        val source = Target(directory())
        val destination = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        try {
            val original = backend(source, owner)
            val row = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(original).activate(true))
            insert(original, row)
            assertEquals(listOf(row), rows(original))
            val before = original.exclusive { source.evidence() }
            val picker = BackupPickerCandidateTest()
            picker.withSelectedBackup { selected, bytes ->
                val prefix = picker.readPrefixAndRelease(selected, bytes)
                val reopened = try {
                    checkNotNull(context.contentResolver.openInputStream(selected))
                } catch (_: SecurityException) {
                    null
                }
                if (reopened != null) {
                    val suffix = reopened.use {
                        val input = java.io.DataInputStream(it)
                        assertEquals(prefix.size, input.skipBytes(prefix.size))
                        input.readBytes()
                    }
                    restoreRow(prefix + suffix, secret, destination, owner)
                    fail("Revoked document reached restore")
                }
                assertFalse(keys.containsAlias(destination.alias))
                assertTrue(checkNotNull(destination.directory.listFiles()).isEmpty())
                assertArrayEquals(bytes.copyOf(prefix.size), prefix)
            }
            original.exclusive {
                val after = source.evidence()
                before.forEach { (file, bytes) -> assertArrayEquals(bytes, checkNotNull(after[file])) }
            }
            assertTrue(keys.containsAlias(source.alias))
            assertEquals(listOf(row), rows(backend(source, owner)))
        } finally {
            secret.fill(0)
            listOf(source.alias, destination.alias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(source.directory, destination.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    @Test
    fun reselectedBackupRestoresFreshlyAfterReadGrantLoss() {
        val picker = BackupPickerCandidateTest()
        picker.withReselectableBackup { selected, bytes, reselect ->
            val prefix = picker.readPrefixAndRelease(selected, bytes)
            try {
                context.contentResolver.openInputStream(selected)?.close()
                fail("Released read grant unexpectedly survived")
            } catch (_: SecurityException) {
                // A fresh user selection must precede retry.
            }
            val retry = reselect()
            assertEquals(selected, retry)
            assertTrue(context.contentResolver.persistedUriPermissions.any { it.uri == retry && it.isReadPermission })
            // Start over at byte zero, rather than trusting an earlier incomplete buffer.
            val complete = checkNotNull(context.contentResolver.openInputStream(retry)).use { it.readBytes() }
            assertArrayEquals(bytes, complete)
            assertArrayEquals(bytes.copyOf(prefix.size), prefix)
            verifyPortableRestore(complete)
        }
    }

    @Test
    fun portableRowAuthenticatesBeforeCreationAndReopensWithLocalKey() {
        verifyPortableRestore(portableRow())
    }

    @Test
    fun priorAndroidRunExportRestoresWithoutSourceKeystore() {
        verifyPortableRestore(priorExport())
    }

    @Test
    fun fileTransferRejectsIncompleteCopiesBeforeFreshRestore() {
        val transfer = directory()
        val owner = directory()
        val target = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        val source = File(transfer, "source.bngr")
        val partial = File(transfer, "incomplete.bngr")
        val complete = File(transfer, "received.bngr")
        val original = priorExport()
        try {
            source.writeBytes(original)
            assertFalse(keys.containsAlias(target.alias))
            for (length in original.indices) {
                val prefix = original.copyOf(length)
                partial.writeBytes(prefix)
                val input = partial.readBytes()
                assertArrayEquals(prefix, input)
                try {
                    restoreRow(input, secret, target, owner)
                    fail("Accepted incomplete file at length $length")
                } catch (_: IllegalArgumentException) {
                    assertFalse(keys.containsAlias(target.alias))
                    assertTrue(checkNotNull(target.directory.listFiles()).isEmpty())
                }
                assertArrayEquals(prefix, partial.readBytes())
            }
            source.copyTo(complete)
            restoreRow(complete.readBytes(), secret, target, owner)
            val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
            assertEquals(listOf(ActivityJournalEntry(id, ActivityKind.OTHER, day)), rows(backend(target, owner)))
            assertTrue(keys.containsAlias(target.alias))
            assertArrayEquals(original, source.readBytes())
            assertArrayEquals(original, complete.readBytes())
            assertArrayEquals(original.copyOf(original.lastIndex), partial.readBytes())
        } finally {
            secret.fill(0)
            if (keys.containsAlias(target.alias)) keys.deleteEntry(target.alias)
            listOf(transfer, target.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    @Test
    fun remoteCopyDeathPreservesPartialAndAllowsFreshRetry() {
        val args = InstrumentationRegistry.getArguments()
        val phase = args.getString("copyPhase")
        val transfer = if (phase == null) {
            directory()
        } else {
            val nonce = UUID.fromString(checkNotNull(args.getString("copyNonce")))
            File(context.noBackupFilesDir.canonicalFile, "synthetic-integrated-$nonce")
        }
        val pid = android.os.Process.myPid()
        val marker = File(transfer, "writer.pid")
        when (phase) {
            null -> interruptTransfer(transfer)
            "stage" -> {
                check(transfer.mkdir())
                interruptTransfer(transfer)
                marker.writeText(pid.toString())
                return
            }
            "resume" -> {
                check(transfer.canonicalFile == transfer && transfer.isDirectory)
                val previous = marker.readText().toInt()
                assertTrue(previous > 0 && previous != pid)
                assertTrue(marker.delete())
            }
            else -> error("Unknown copy phase")
        }
        verifyInterruptedTransfer(transfer)
    }

    private fun interruptTransfer(transfer: File) {
        File(transfer, "source.bngr").writeBytes(priorExport())
        val peer = JournalPeerProbeCandidate(context)
        val intent = peer.peerIntent().putExtra("pendingDirectory", transfer.name)
            .putExtra("boundary", "backup-copy")
        peer.bindAndTerminate(intent, File(transfer, "journal.lock"), command = 5)
    }

    private fun verifyInterruptedTransfer(transfer: File) {
        val owner = directory()
        val target = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        val source = File(transfer, "source.bngr")
        val partial = File(transfer, "received.part")
        val complete = File(transfer, "retry.bngr")
        val original = priorExport()
        val lock = File(transfer, "journal.lock")
        try {
            JournalExclusiveLockCandidate(lock).exclusive {
                assertArrayEquals(original, source.readBytes())
                assertArrayEquals(original.copyOf(original.size / 2), partial.readBytes())
                assertFalse(complete.exists())
                try {
                    restoreRow(partial.readBytes(), secret, target, owner)
                    fail("Interrupted copy was accepted")
                } catch (_: IllegalArgumentException) {
                    assertFalse(keys.containsAlias(target.alias))
                    assertTrue(checkNotNull(target.directory.listFiles()).isEmpty())
                }
                source.copyTo(complete)
            }
            // Database activation takes its own exclusive lock after the transfer ends.
            restoreRow(complete.readBytes(), secret, target, owner)
            val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
            val expected = ActivityJournalEntry(id, ActivityKind.OTHER, day)
            assertEquals(listOf(expected), rows(backend(target, owner)))
            assertTrue(keys.containsAlias(target.alias))
            assertArrayEquals(original, source.readBytes())
            assertArrayEquals(original, complete.readBytes())
            assertArrayEquals(original.copyOf(original.size / 2), partial.readBytes())
        } finally {
            secret.fill(0)
            if (keys.containsAlias(target.alias)) keys.deleteEntry(target.alias)
            listOf(transfer, target.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    // Android 10+ system Downloads provider. Only private pending fixture rows are touched.
    @Test
    fun reliablePipeFailureBlocksRestoreUntilFreshRead() = verifyTransferRetry { bytes ->
        for (length in listOf(bytes.size / 2, bytes.size)) {
            try {
                failedPipe(bytes, length)
                fail("Failed transfer returned data")
            } catch (failure: java.io.IOException) {
                assertTrue(failure.message.orEmpty().contains("synthetic transfer failure"))
            }
        }
    }

    @Test
    fun providerDeathDuringReadPreservesDatabaseAndAllowsRetry() = verifyTransferRetry(::interruptProvider)

    private fun verifyTransferRetry(verifyFailure: (ByteArray) -> Unit) {
        val owner = directory()
        val source = Target(directory())
        val destination = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        val bytes = priorExport()
        try {
            val original = backend(source, owner)
            val row = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(original).activate(true))
            insert(original, row)
            assertEquals(listOf(row), rows(original))
            val before = original.exclusive { source.evidence() }
            verifyFailure(bytes)
            assertFalse(keys.containsAlias(destination.alias))
            assertTrue(checkNotNull(destination.directory.listFiles()).isEmpty())
            withPendingExport(bytes) { uri ->
                val retry = readExport(uri)
                assertArrayEquals(bytes, retry)
                restoreRow(retry, secret, destination, owner)
            }
            val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
            assertEquals(listOf(ActivityJournalEntry(id, ActivityKind.OTHER, day)), rows(backend(destination, owner)))
            original.exclusive {
                val after = source.evidence()
                before.forEach { (file, saved) -> assertArrayEquals(saved, checkNotNull(after[file])) }
            }
            assertEquals(listOf(row), rows(backend(source, owner)))
        } finally {
            secret.fill(0)
            listOf(source.alias, destination.alias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(source.directory, destination.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    @Test
    fun downloadsProviderRejectsPartialAndDeletedThenRestoresComplete() {
        val owner = directory()
        val target = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        val original = priorExport()
        try {
            val partial = original.copyOf(original.lastIndex)
            val removed = withPendingExport(partial) { uri ->
                val input = readExport(uri)
                assertArrayEquals(partial, input)
                try {
                    restoreRow(input, secret, target, owner)
                    fail("Partial provider export was accepted")
                } catch (_: IllegalArgumentException) {
                    assertFalse(keys.containsAlias(target.alias))
                    assertTrue(checkNotNull(target.directory.listFiles()).isEmpty())
                }
                assertArrayEquals(partial, readExport(uri))
            }
            try {
                restoreRow(readExport(removed), secret, target, owner)
                fail("Deleted provider export was accessible")
            } catch (_: FileNotFoundException) {
                assertFalse(keys.containsAlias(target.alias))
                assertTrue(checkNotNull(target.directory.listFiles()).isEmpty())
            }
            withPendingExport(original) { uri ->
                restoreRow(readExport(uri), secret, target, owner)
                val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
                val expected = ActivityJournalEntry(id, ActivityKind.OTHER, day)
                assertEquals(listOf(expected), rows(backend(target, owner)))
                assertTrue(keys.containsAlias(target.alias))
                assertArrayEquals(original, readExport(uri))
            }
        } finally {
            secret.fill(0)
            if (keys.containsAlias(target.alias)) keys.deleteEntry(target.alias)
            listOf(target.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    private fun verifyPortableRestore(blob: ByteArray) {
        val owner = directory()
        val target = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        val beforeImport = blob.copyOf()
        val damaged = blob.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        val wrong = secret.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        try {
            assertFalse(keys.containsAlias(target.alias))
            assertRejectedBeforeCreation({ restoreRow(damaged, secret, target, owner) }, target, keys)
            assertRejectedBeforeCreation({ restoreRow(blob, wrong, target, owner) }, target, keys)
            restoreRow(blob, secret, target, owner)
            val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
            val expected = ActivityJournalEntry(id, ActivityKind.OTHER, day)
            assertEquals(listOf(expected), rows(backend(target, owner)))
            backend(target, owner).exclusive {
                val before = target.evidence()
                withSecret(target, keys) { local ->
                    assertFalse(local.contentEquals(secret))
                    verifyKeyPair(target, local, secret)
                }
                val after = target.evidence()
                before.forEach { (file, bytes) -> assertArrayEquals(bytes, checkNotNull(after[file])) }
            }
            assertArrayEquals(beforeImport, blob)
        } finally {
            secret.fill(0)
            wrong.fill(0)
            if (keys.containsAlias(target.alias)) keys.deleteEntry(target.alias)
            listOf(target.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    @Test
    fun androidPortableExportRestoresRoomRowAndPreservesSource() {
        val owner = directory()
        val source = Target(directory())
        val destination = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val secret = MessageDigest.getInstance("SHA-256")
            .digest("PUBLIC 07D7 INTEROP FIXTURE".toByteArray(Charsets.US_ASCII))
        try {
            val original = backend(source, owner)
            val id = UUID.fromString("00000000-0000-4000-8000-000000000001")
            val expected = ActivityJournalEntry(id, ActivityKind.OTHER, day)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(original).activate(true))
            insert(original, expected)
            val row = rows(original).single()
            assertEquals(expected, row)
            val before = original.exclusive { source.evidence() }
            val first = PortableBackupEnvelopeCandidate.exportSyntheticRow(row, secret)
            val second = PortableBackupEnvelopeCandidate.exportSyntheticRow(row, secret)
            assertFalse(first.contentEquals(second))
            assertEquals(
                PortableBackupEnvelopeCandidate.syntheticRow(first, secret),
                PortableBackupEnvelopeCandidate.syntheticRow(second, secret),
            )
            assertFalse(keys.containsAlias(destination.alias))
            restoreRow(first, secret, destination, owner)
            assertEquals(listOf(expected), rows(backend(destination, owner)))
            original.exclusive {
                val after = source.evidence()
                before.forEach { (file, bytes) -> assertArrayEquals(bytes, checkNotNull(after[file])) }
                verifyKeySeparation(source, destination, keys)
            }
            assertEquals(listOf(expected), rows(backend(source, owner)))
            // Public interoperability vectors only. The encoder rejects every other record.
            Log.i("BangerPublicVector", Base64.encodeToString(first, Base64.NO_WRAP))
            Log.i("BangerPublicVector", Base64.encodeToString(second, Base64.NO_WRAP))
        } finally {
            secret.fill(0)
            listOf(source.alias, destination.alias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(source.directory, destination.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }

    @Test
    fun logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource() {
        val owner = directory()
        val source = Target(directory())
        val destination = Target(directory())
        val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        try {
            val original = backend(source, owner)
            val restored = backend(destination, owner)
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(original).activate(true))
            val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.OTHER, day)
            insert(original, entry)
            val snapshot = rows(original)
            assertEquals(listOf(entry), snapshot)
            val before = original.exclusive { source.evidence() }
            assertFalse(keys.containsAlias(destination.alias))
            assertEquals(KeyActivation.INITIALIZED, JournalKeyLifecycleCandidate(restored).activate(true))
            assertTrue(rows(restored).isEmpty())
            // Explicit test-only staging control: no user admission or serialized backup.
            insert(restored, snapshot.single())
            assertEquals(snapshot, rows(backend(destination, owner)))
            restored.exclusive {
                val targetBefore = destination.evidence()
                verifyKeySeparation(source, destination, keys)
                val after = source.evidence() + destination.evidence()
                (before + targetBefore).forEach { (file, bytes) ->
                    assertArrayEquals(bytes, checkNotNull(after[file]))
                }
            }
            assertEquals(snapshot, rows(backend(source, owner)))
            assertEquals(snapshot, rows(backend(destination, owner)))
            assertTrue(keys.containsAlias(source.alias))
            assertTrue(keys.containsAlias(destination.alias))
        } finally {
            listOf(source.alias, destination.alias).forEach { if (keys.containsAlias(it)) keys.deleteEntry(it) }
            listOf(source.directory, destination.directory, owner).forEach { assertTrue(it.deleteRecursively()) }
        }
    }
}


internal fun priorExport(): ByteArray {
    // First public synthetic export from run 52164829468, artifact 17997758641.
    val encoded =
        "Qk5HUlRFU1QBAf4132BEjGBUhaiTUQunf822dsM2wXBp0W6jbmZe+39mR+/yoCQ6/KqdPU3yk/Aq" +
        "1yYMWbZ29+2h/wy5BgtFe2kFauz95Lm89wAAAD46azh1S1MyECSGU9WBmKT9LSbrdzY3TLGk82gQ" +
        "RPURtmIdINQkGBcb7USXB7ootfcHmdYbt0nU8yvl10okprQB/i+XHYSm4Vk28mvIPJTeCHLEe/Id" +
        "ZoIGjBVExsIU4qkxcrZooyaMMcTvnJJdJNqCgb8U39McYSW28LYrUXs="
    return Base64.decode(encoded, Base64.NO_WRAP)
}

private fun withPendingExport(bytes: ByteArray, block: (Uri) -> Unit): Uri {
    val resolver = InstrumentationRegistry.getInstrumentation().targetContext.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "synthetic-${UUID.randomUUID()}.bngr")
        put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
        put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val uri = checkNotNull(resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values))
    try {
        checkNotNull(resolver.openOutputStream(uri, "w")).use { it.write(bytes) }
        block(uri)
    } finally {
        assertEquals(1, resolver.delete(uri, null, null))
    }
    return uri
}

private fun readExport(uri: Uri): ByteArray =
    checkNotNull(InstrumentationRegistry.getInstrumentation().targetContext.contentResolver.openInputStream(uri))
        .use(::readBoundedExport)

private fun readBoundedExport(input: java.io.InputStream): ByteArray {
    // The public fixture has one fixed size. Read at most one extra byte.
    val buffer = ByteArray(priorExport().size + 1)
    var count = 0
    while (count < buffer.size) {
        val n = input.read(buffer, count, buffer.size - count)
        if (n < 0) break
        check(n > 0)
        count += n
    }
    return buffer.copyOf(count)
}

private fun failedPipe(bytes: ByteArray, length: Int): ByteArray {
    val (reader, writer) = ParcelFileDescriptor.createReliablePipe()
    return ParcelFileDescriptor.AutoCloseInputStream(reader).use { input ->
        ParcelFileDescriptor.AutoCloseOutputStream(writer).use { output ->
            output.write(bytes, 0, length)
            writer.closeWithError("synthetic transfer failure")
        }
        readBoundedExport(input)
    }
}

private fun interruptProvider(bytes: ByteArray) {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    val uri = Uri.parse("content://${context.packageName}.synthetic.transfer/fixture")
    val prefix = bytes.copyOf(bytes.size / 2)
    val payload = android.os.Bundle().apply { putByteArray("bytes", prefix) }
    checkNotNull(context.contentResolver.acquireUnstableContentProviderClient(uri)).use { client ->
        val descriptor = checkNotNull(client.openFile(uri, "r"))
        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { input ->
            val pid = checkNotNull(client.call("prefix", null, payload)).getInt("pid")
            assertTrue(pid > 0 && pid != android.os.Process.myPid())
            val received = ByteArray(prefix.size)
            java.io.DataInputStream(input).readFully(received)
            assertArrayEquals(prefix, received)
            requireProviderDeath(client)
            try {
                readBoundedExport(input)
                fail("Dead provider returned a clean end of stream")
            } catch (_: java.io.IOException) {
                assertArrayEquals(prefix, received)
            }
        }
    }
}

private fun requireProviderDeath(client: android.content.ContentProviderClient) {
    try {
        client.call("interrupt", null, null)
        fail("Provider survived interruption")
    } catch (_: android.os.DeadObjectException) {
        // The remote Binder died while the read descriptor was open.
    }
}
