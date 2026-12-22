import java.util.concurrent.CountDownLatch
import kotlin.concurrent.thread
fun main() {
    val gate = GenerationGate(0)
    var writes = 0
    check(gate.write(0) { writes++ })
    check(gate.advance(0))
    check(!gate.write(0) { writes++ })
    check(!gate.advance(0))
    check(gate.write(1) { check(!gate.advance(1)); check(!gate.write(1) { error("nested") }); writes++ })
    check(writes == 2)
    check(!GenerationGate(Long.MAX_VALUE).advance(Long.MAX_VALUE))
    check(runCatching { GenerationGate(-1) }.isFailure)
    val entered = CountDownLatch(1)
    val release = CountDownLatch(1)
    val writer = thread { check(gate.write(1) { entered.countDown(); release.await() }) }
    entered.await()
    val switcher = thread { check(gate.advance(1)) }
    release.countDown()
    writer.join(); switcher.join()
    check(gate.current() == 2L)
    check(!gate.write(1) { error("stale") })
    println("PASS: generation gate assertions")
}
