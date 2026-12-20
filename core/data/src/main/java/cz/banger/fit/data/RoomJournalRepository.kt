package cz.banger.fit.data

import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityJournalRepository
import cz.banger.fit.domain.ActivityKind
import java.time.LocalDate
import java.util.UUID

/** Room suspend DAO methods perform database I/O away from the calling UI coroutine. */
class RoomJournalRepository(private val dao: JournalDao) : ActivityJournalRepository {
    override suspend fun insert(entry: ActivityJournalEntry): Boolean =
        dao.insert(JournalRow(entry.id.toString(), entry.kind.name, entry.day.toEpochDay())) != -1L

    override suspend fun listBetween(from: LocalDate, through: LocalDate): List<ActivityJournalEntry> =
        if (from.isAfter(through)) {
            emptyList()
        } else {
            dao.listBetween(from.toEpochDay(), through.toEpochDay()).map { it.toDomain() }
        }

    override suspend fun delete(id: UUID): Boolean = dao.delete(id.toString()) > 0

    private fun JournalRow.toDomain(): ActivityJournalEntry {
        val uuid = UUID.fromString(id)
        require(uuid.toString() == id) { "Invalid canonical journal ID" }
        return ActivityJournalEntry(uuid, ActivityKind.valueOf(kind), LocalDate.ofEpochDay(dayEpoch))
    }
}
