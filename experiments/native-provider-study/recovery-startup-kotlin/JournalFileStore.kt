import java.nio.file.*
import java.nio.channels.FileChannel
import java.nio.ByteBuffer
import java.io.IOException

// Host-only adapter. Caller must hold the existing exclusive recovery lock.
// Directory must be private and trusted. No independent rollback protection.
sealed class JournalRead {
    object Absent : JournalRead()
    object Invalid : JournalRead()
    object Unavailable : JournalRead()
    data class Present(val record: JournalRecord) : JournalRead()
}
class JournalFileStore(private val directory: Path, private val auth: JournalAuthenticator) {
    private val target = directory.resolve("recovery.journal")
    fun read(): JournalRead = try {
        FileChannel.open(target, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS).use { channel ->
            val buffer = ByteBuffer.allocate(453)
            while (buffer.hasRemaining()) {
                val n = channel.read(buffer)
                if (n < 0) break
                if (n == 0) throw IOException("No read progress")
            }
            if (buffer.position() > 452) JournalRead.Invalid
            else auth.open(buffer.array().copyOf(buffer.position()))?.let { JournalRead.Present(it) } ?: JournalRead.Invalid
        }
    } catch (_: NoSuchFileException) {
        if (Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) JournalRead.Absent else JournalRead.Unavailable
    } catch (_: IOException) { JournalRead.Unavailable } catch (_: RuntimeException) { JournalRead.Unavailable }

    // False means uncertain outcome: caller must HOLD and re-observe.
    fun write(next: JournalRecord): Boolean {
        var temp: Path? = null
        return try {
            val previous = when (val state = read()) {
                JournalRead.Absent -> null
                is JournalRead.Present -> state.record
                else -> return false
            }
            if (!validJournalTransition(previous, next)) return false
            val bytes = auth.seal(next)
            temp = Files.createTempFile(directory, ".journal-", ".tmp")
            FileChannel.open(temp, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS).use { channel ->
                val buffer = ByteBuffer.wrap(bytes)
                while (buffer.hasRemaining()) if (channel.write(buffer) <= 0) throw IOException("No write progress")
                channel.force(true)
            }
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            FileChannel.open(directory, StandardOpenOption.READ).use { it.force(true) }
            read() == JournalRead.Present(next)
        } catch (_: IOException) { false } catch (_: RuntimeException) { false }
        finally { temp?.let { try { Files.deleteIfExists(it) } catch (_: IOException) {} catch (_: SecurityException) {} } }
    }
}
