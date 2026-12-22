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
    println("PASS: shared owner write admission")
}
