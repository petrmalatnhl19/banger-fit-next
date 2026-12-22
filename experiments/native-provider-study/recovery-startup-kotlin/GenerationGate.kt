import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

// Host-only prototype. Not a durable or cross-process fence.
class GenerationGate(initial: Long) {
    private val lock = ReentrantLock()
    private var generation = initial
    init { require(initial >= 0) }
    fun current(): Long = lock.withLock { generation }
    fun write(expected: Long, mutation: () -> Unit): Boolean = lock.withLock {
        if (lock.holdCount != 1 || expected != generation) return false
        mutation()
        true
    }
    fun advance(expected: Long): Boolean = lock.withLock {
        if (lock.holdCount != 1 || expected != generation || generation == Long.MAX_VALUE) return false
        generation++
        true
    }
}
