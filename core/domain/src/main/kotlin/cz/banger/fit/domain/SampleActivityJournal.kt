package cz.banger.fit.domain

enum class ActivityKind { WALK, RUN, EXERCISE, OTHER }

/** Temporary, synthetic records only. No identifiers, dates, metrics or persistence. */
class SampleActivityJournal private constructor(val entries: List<ActivityKind>) {
    constructor() : this(emptyList())

    val canAdd: Boolean get() = entries.size < MAX_ENTRIES

    fun add(kind: ActivityKind): SampleActivityJournal =
        if (canAdd) SampleActivityJournal(listOf(kind) + entries) else this

    fun remove(index: Int): SampleActivityJournal =
        if (index in entries.indices) {
            SampleActivityJournal(entries.filterIndexed { position, _ -> position != index })
        } else {
            this
        }

    companion object {
        const val MAX_ENTRIES = 12
    }
}
