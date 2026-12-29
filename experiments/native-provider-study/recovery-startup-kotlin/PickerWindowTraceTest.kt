package cz.banger.fit.data

import cz.banger.fit.data.PickerWindowTrace.State

fun main() {
    val trace = PickerWindowTrace(100)
    check("firstReadyMs=none" in trace.report(101))
    trace.sample(State.MISSING, 102)
    trace.sample(State.OTHER, 103)
    trace.sample(State.EMPTY, 110)
    trace.sample(State.POPULATED, 140)
    trace.changedAfterIdle()
    trace.sample(State.POPULATED, 180)
    check(trace.report(200) == "elapsedMs=100 firstReadyMs=40 last=POPULATED " +
        "MISSING=1 OTHER=1 EMPTY=1 POPULATED=2 changedAfterIdle=1")
    repeat(10000) { trace.sample(State.OTHER, 201) }
    check(trace.report(202).length < 160)
    println("PASS: bounded picker window diagnostics")
}
