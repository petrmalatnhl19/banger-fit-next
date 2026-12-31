import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.nio.file.StandardCopyOption
import java.nio.file.LinkOption
import java.nio.file.NoSuchFileException
import java.nio.channels.FileChannel
import java.nio.ByteBuffer
import java.io.IOException

// Caller must hold the existing exclusive recovery lock.
// Directory must be private and trusted. No independent rollback protection.
sealed class JournalRead {
    object Absent : JournalRead()
    object Invalid : JournalRead()
    object Unavailable : JournalRead()
    data class Present(val record: JournalRecord) : JournalRead()
}

class JournalFileStore(
    private val directory: Path,
    private val auth: JournalAuthenticator,
    private val afterStagingSync: () -> Unit = {},
) {
    private companion object {
        const val MAX_ENVELOPE = 452
        const val READ_LIMIT = MAX_ENVELOPE + 1
    }
    private val target = directory.resolve("recovery.journal")

    private fun readBytes(): ByteArray =
        FileChannel.open(target, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS).use { channel ->
            val buffer = ByteBuffer.allocate(READ_LIMIT)
            while (buffer.hasRemaining()) {
                val n = channel.read(buffer)
                if (n < 0) break
                if (n == 0) throw IOException("No read progress")
            }
            buffer.array().copyOf(buffer.position())
        }

    private fun hasStagingEvidence(): Boolean =
        Files.newDirectoryStream(directory, ".journal-*.tmp").use { it.iterator().hasNext() }

    fun read(): JournalRead = try {
        if (hasStagingEvidence()) JournalRead.Unavailable else readTarget()
    } catch (_: IOException) {
        JournalRead.Unavailable
    } catch (_: RuntimeException) {
        JournalRead.Unavailable
    }

    private fun readTarget(): JournalRead = try {
        val bytes = readBytes()
        if (bytes.size > MAX_ENVELOPE) JournalRead.Invalid
        else auth.open(bytes)?.let { JournalRead.Present(it) } ?: JournalRead.Invalid
    } catch (_: NoSuchFileException) {
        if (Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) JournalRead.Absent else JournalRead.Unavailable
    } catch (_: IOException) {
        JournalRead.Unavailable
    } catch (_: RuntimeException) {
        JournalRead.Unavailable
    }

    private fun canAppend(next: JournalRecord): Boolean = when (val state = read()) {
        JournalRead.Absent -> validJournalTransition(null, next)
        is JournalRead.Present -> validJournalTransition(state.record, next)
        else -> false
    }

    private fun writeBytes(temp: Path, bytes: ByteArray) {
        FileChannel.open(temp, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS).use { channel ->
            val buffer = ByteBuffer.wrap(bytes)
            while (buffer.hasRemaining()) {
                if (channel.write(buffer) <= 0) throw IOException("No write progress")
            }
            channel.force(true)
        }
    }

    private fun cleanup(temp: Path?) {
        if (temp != null) {
            try {
                Files.deleteIfExists(temp)
            } catch (_: IOException) {
                // Preserve uncertain evidence for subsequent review.
            } catch (_: SecurityException) {
                // Preserve uncertain evidence for subsequent review.
            }
        }
    }

    // False means uncertain outcome: caller must HOLD and re-observe.
    fun write(next: JournalRecord): Boolean {
        if (!canAppend(next)) return false
        var temp: Path? = null
        return try {
            val bytes = auth.seal(next)
            val staged = Files.createTempFile(directory, ".journal-", ".tmp")
            temp = staged
            writeBytes(staged, bytes)
            // Synthetic study checkpoint: staged bytes are synced, target not yet replaced.
            afterStagingSync()
            Files.move(staged, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            FileChannel.open(directory, StandardOpenOption.READ).use { it.force(true) }
            read() == JournalRead.Present(next)
        } catch (_: IOException) {
            false
        } catch (_: RuntimeException) {
            false
        } finally {
            cleanup(temp)
        }
    }
}
