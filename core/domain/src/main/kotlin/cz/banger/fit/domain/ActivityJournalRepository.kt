package cz.banger.fit.domain

import java.time.LocalDate
import java.util.UUID

/**
 * Storage boundary for a future local journal. No implementation is enabled in the foundation.
 * All operations are safe to invoke from a UI coroutine; implementations must move I/O off the UI thread.
 */
interface ActivityJournalRepository {
    /** Insert only: return false on an existing ID without overwriting the original record. */
    suspend fun insert(entry: ActivityJournalEntry): Boolean

    /** Inclusive date interval (empty if reversed), newest date first; ties ordered by canonical UUID. */
    suspend fun listBetween(from: LocalDate, through: LocalDate): List<ActivityJournalEntry>

    /** Return false when the specified record does not exist. */
    suspend fun delete(id: UUID): Boolean
}
