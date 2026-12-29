package cz.banger.fit.domain

import java.time.LocalDate
import java.util.UUID

/** A minimal date-only record. No location, health metrics, or free-text profile data. */
data class ActivityJournalEntry(
    val id: UUID,
    val kind: ActivityKind,
    val day: LocalDate,
)
