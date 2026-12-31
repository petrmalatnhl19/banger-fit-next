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
    delayedWorkerAfterSwitch()
    println("PASS: generation gate assertions")
}

private fun delayedWorkerAfterSwitch() {
    val gate = GenerationGate(7)
    val captured = CountDownLatch(1)
    val resume = CountDownLatch(1)
    val records = mutableListOf("old")
    val delayed = FutureTask<Boolean> {
        val token = gate.current()
        captured.countDown()
        check(resume.await(5, TimeUnit.SECONDS))
        gate.write(token) { records.add("late") }
    }
    thread(isDaemon = true) { delayed.run() }
    try {
        check(captured.await(5, TimeUnit.SECONDS))
        check(gate.advance(7))
        check(gate.write(8) { records.add("current") })
    } finally {
        resume.countDown()
    }
    check(!delayed.get(5, TimeUnit.SECONDS))
    check(records == listOf("old", "current"))
    println("PASS: delayed worker rejected after generation switch")
}
