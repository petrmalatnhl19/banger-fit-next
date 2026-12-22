import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private class TestWriteOwner : RecoveryWriteOwner {
    private val lock = ReentrantLock()
    private var generation: Long? = 0
    override fun <T> exclusive(block: () -> T): T = lock.withLock {
        check(lock.holdCount == 1)
        block()
    }
    override fun verifiedGeneration(): Long? {
        check(lock.isHeldByCurrentThread)
        return generation
    }
    fun switchTo(value: Long?) = exclusive { generation = value }
    fun queued(worker: Thread): Boolean = lock.hasQueuedThread(worker)
}
fun main() {
    val owner = TestWriteOwner()
    val adapter = RecoveryWriteAdmission(owner)
    var writes = 0
    check(adapter.commit(0) { writes++ })
    owner.switchTo(1)
    check(!adapter.commit(0) { error("stale") })
    check(adapter.commit(1) { writes++ })
    owner.switchTo(null)
    check(!adapter.commit(1) { error("unknown") })
    owner.switchTo(1)
    check(runCatching { adapter.commit(-1) { error("invalid") } }.isFailure)
    check(runCatching { adapter.commit(1) { error("failure") } }.isFailure)
    check(adapter.commit(1) { writes++ })
    check(writes == 3)
    verifyConcurrentSwitch()
    println("PASS: shared owner write admission and concurrent switch")
}

private fun verifyConcurrentSwitch() {
    val owner = TestWriteOwner()
    val adapter = RecoveryWriteAdmission(owner)
    val entered = CountDownLatch(1)
    val release = CountDownLatch(1)
    val attempting = CountDownLatch(1)
    val writer = FutureTask {
        adapter.commit(0) {
            entered.countDown()
            check(release.await(3, TimeUnit.SECONDS))
        }
    }
    val switcher = FutureTask {
        attempting.countDown()
        owner.switchTo(1)
    }
    thread(isDaemon = true) { writer.run() }
    try {
        check(entered.await(3, TimeUnit.SECONDS))
        val switchingThread = thread(isDaemon = true) { switcher.run() }
        check(attempting.await(3, TimeUnit.SECONDS))
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2)
        while (!owner.queued(switchingThread) && System.nanoTime() < deadline) Thread.yield()
        check(owner.queued(switchingThread)) { "switcher did not queue behind writer" }
        check(!switcher.isDone)
    } finally {
        release.countDown()
    }
    check(writer.get(3, TimeUnit.SECONDS))
    switcher.get(3, TimeUnit.SECONDS)
    check(!adapter.commit(0) { error("stale after switch") })
    check(adapter.commit(1) {})
}
