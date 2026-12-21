package cz.banger.fit.data

import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.OverlappingFileLockException
import java.util.concurrent.locks.ReentrantLock

internal class JournalBusyException(cause: Throwable? = null) : IllegalStateException("Journal is busy", cause)

/**
 * Candidate: all participants must use the same stable app-private lock file.
 * Never remove that file during normal lifecycle. Lock contention does not permit fallback.
 * Filesystem identity, process-death behavior and production wiring are separate acceptance gates.
 */
internal class JournalExclusiveLockCandidate(private val lockFile: File) {
    // One journal per app; serialize all initialization attempts in this process.
    // Avoid even opening a competing descriptor while a file lock is held.
    private companion object {
        val processGate = ReentrantLock()
    }

    fun <T> exclusive(block: () -> T): T {
        if (processGate.isHeldByCurrentThread || !processGate.tryLock()) throw JournalBusyException()
        return try {
            withFileLock(block)
        } finally {
            processGate.unlock()
        }
    }

    private fun <T> withFileLock(block: () -> T): T = RandomAccessFile(lockFile, "rw").use { file ->
        val lock = try {
            file.channel.tryLock()
        } catch (busy: OverlappingFileLockException) {
            throw JournalBusyException(busy)
        } ?: throw JournalBusyException()
        lock.use { block() }
    }
}
