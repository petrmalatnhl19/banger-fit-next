import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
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
    val writer = FutureTask<Unit> {
        check(gate.write(1) { entered.countDown(); check(release.await(3, TimeUnit.SECONDS)) })
    }
    val switcher = FutureTask<Unit> { check(gate.advance(1)) }
    thread(isDaemon=true) { writer.run() }
    try {
        check(entered.await(3, TimeUnit.SECONDS))
        thread(isDaemon=true) { switcher.run() }
    } finally { release.countDown() }
    writer.get(3, TimeUnit.SECONDS)
    switcher.get(3, TimeUnit.SECONDS)
    check(gate.current() == 2L)
    check(!gate.write(1) { error("stale") })
    println("PASS: generation gate assertions")
}
