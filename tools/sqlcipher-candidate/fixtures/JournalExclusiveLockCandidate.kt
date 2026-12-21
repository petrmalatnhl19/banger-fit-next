package cz.banger.fit.data

import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.OverlappingFileLockException

internal class JournalBusyException(cause: Throwable? = null) : IllegalStateException("Journal is busy", cause)

/**
 * Candidate: all participants must use the same stable app-private lock file.
 * Never remove that file during normal lifecycle. Lock contention does not permit fallback.
 * Filesystem identity, process-death behavior and production wiring are separate acceptance gates.
 */
internal class JournalExclusiveLockCandidate(private val lockFile: File) {
    fun <T> exclusive(block: () -> T): T = RandomAccessFile(lockFile, "rw").use { file ->
        val lock = try {
            file.channel.tryLock()
        } catch (busy: OverlappingFileLockException) {
            throw JournalBusyException(busy)
        } ?: throw JournalBusyException()
        lock.use { block() }
    }
}
