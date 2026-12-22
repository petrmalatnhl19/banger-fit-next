import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private class TransactionFixture : RecoveryTransactionOwner {
    private val lock = ReentrantLock()
    var generation: Long? = 1
    var value = 0
    var transactions = 0
    override fun <T> exclusive(block: () -> T): T = lock.withLock {
        check(lock.holdCount == 1)
        block()
    }
    override fun verifiedGeneration(): Long? {
        check(lock.isHeldByCurrentThread)
        return generation
    }
    override fun transaction(mutation: () -> Unit) {
        check(lock.isHeldByCurrentThread)
        transactions++
        val before = value
        try { mutation() } catch (failure: Throwable) {
            value = before
            throw failure
        }
    }
}
fun main() {
    val fixture = TransactionFixture()
    val adapter = RecoveryTransactionAdmission(fixture)
    check(!adapter.commit(0) { error("stale") })
    check(fixture.transactions == 0)
    check(adapter.commit(1) { fixture.value++ })
    check(fixture.value == 1)
    check(runCatching { adapter.commit(1) { fixture.value++; error("rollback") } }.isFailure)
    check(fixture.value == 1)
    fixture.generation = null
    check(!adapter.commit(1) { error("unknown") })
    check(fixture.transactions == 2)
    fixture.generation = 1
    check(adapter.commit(1) { fixture.value++ })
    check(fixture.value == 2)
    println("PASS: transaction admission and simulated rollback")
}
