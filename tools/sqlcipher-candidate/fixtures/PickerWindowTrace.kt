package cz.banger.fit.data

// Bounded diagnostics. Never retain nodes, package names, window IDs, URIs or document text.
internal class PickerWindowTrace(private val started: Long) {
    enum class State { MISSING, OTHER, EMPTY, POPULATED }

    private val counts = IntArray(State.entries.size)
    private var last: State? = null
    private var firstReady: Long? = null
    private var changed = 0

    fun sample(state: State, now: Long) {
        counts[state.ordinal]++
        last = state
        if (state == State.POPULATED && firstReady == null) firstReady = now - started
    }

    fun changedAfterIdle() {
        changed++
    }

    fun report(now: Long): String {
        val totals = State.entries.joinToString(" ") { "$it=${counts[it.ordinal]}" }
        return "elapsedMs=${now - started} firstReadyMs=${firstReady ?: "none"} " +
            "last=$last $totals changedAfterIdle=$changed"
    }
}
