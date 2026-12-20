package cz.banger.fit.data

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cz.banger.fit.domain.ActivityJournalEntry
import cz.banger.fit.domain.ActivityKind
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Assert.fail
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomJournalRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val day = LocalDate.of(2026, 1, 1)

    private suspend fun JournalDatabase.useDatabase(block: suspend (JournalDatabase) -> Unit) {
        try {
            block(this)
        } finally {
            close()
        }
    }

    @Test
    fun survivesCloseAndReopen() = runBlocking<Unit> {
        val name = "synthetic-journal-${UUID.randomUUID()}"
        val entry = ActivityJournalEntry(UUID.randomUUID(), ActivityKind.WALK, day)
        try {
            Room.databaseBuilder(context, JournalDatabase::class.java, name).build().useDatabase { db ->
                assertTrue(RoomJournalRepository(db.journalDao()).insert(entry))
            }
            Room.databaseBuilder(context, JournalDatabase::class.java, name).build().useDatabase { db ->
                assertEquals(listOf(entry), RoomJournalRepository(db.journalDao()).listBetween(day, day))
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun duplicateOrderingAndDelete() = runBlocking<Unit> {
        Room.inMemoryDatabaseBuilder(context, JournalDatabase::class.java).build().useDatabase { db ->
            val repo = RoomJournalRepository(db.journalDao())
            val first = ActivityJournalEntry(UUID(0L, 1L), ActivityKind.WALK, day)
            val second = ActivityJournalEntry(UUID(0L, 2L), ActivityKind.OTHER, day)
            val newest = ActivityJournalEntry(UUID(0L, 3L), ActivityKind.EXERCISE, day.plusDays(1))
            assertTrue(repo.insert(second))
            assertTrue(repo.insert(first))
            assertTrue(repo.insert(newest))
            assertFalse(repo.insert(first.copy(kind = ActivityKind.RUN)))
            assertEquals(listOf(newest, first, second), repo.listBetween(day, day.plusDays(1)))
            assertEquals(emptyList<ActivityJournalEntry>(), repo.listBetween(day.plusDays(1), day))
            assertTrue(repo.delete(first.id))
            assertFalse(repo.delete(first.id))
            assertEquals(listOf(second), repo.listBetween(day, day))
        }
    }
    @Test
    fun emptyDatabase() = runBlocking<Unit> {
        Room.inMemoryDatabaseBuilder(context, JournalDatabase::class.java).build().useDatabase { db ->
            val repo = RoomJournalRepository(db.journalDao())
            assertEquals(emptyList<ActivityJournalEntry>(), repo.listBetween(day, day))
            assertFalse(repo.delete(UUID(0L, 1L)))
        }
    }

    @Test
    fun invalidRowsRejectedByRepository() = runBlocking<Unit> {
        Room.inMemoryDatabaseBuilder(context, JournalDatabase::class.java).build().useDatabase { db ->
            val dao = db.journalDao()
            val repo = RoomJournalRepository(dao)
            val id = UUID(0L, 1L)
            val invalidRows = listOf(
                JournalRow("short", "WALK", day.toEpochDay()),
                JournalRow(id.toString(), "UNKNOWN", day.toEpochDay()),
                JournalRow(id.toString(), "WALK", Long.MAX_VALUE),
            )
            for (row in invalidRows) {
                assertTrue(dao.insert(row) != -1L)
                try {
                    repo.listBetween(LocalDate.MIN, LocalDate.MAX)
                    if (row.dayEpoch != Long.MAX_VALUE) fail("Invalid row decoded")
                    // Out-of-domain dates must not appear in any valid date range.
                    assertEquals(emptyList<ActivityJournalEntry>(), repo.listBetween(LocalDate.MIN, LocalDate.MAX))
                } catch (expected: IllegalArgumentException) {
                    assertTrue(row.dayEpoch != Long.MAX_VALUE)
                } finally {
                    assertEquals(1, dao.delete(row.id))
                }
            }
        }
    }

    @Test
    fun failedTransactionRollsBack() = runBlocking<Unit> {
        Room.inMemoryDatabaseBuilder(context, JournalDatabase::class.java).build().useDatabase { db ->
            val repo = RoomJournalRepository(db.journalDao())
            val first = ActivityJournalEntry(UUID(0L, 1L), ActivityKind.WALK, day)
            val second = ActivityJournalEntry(UUID(0L, 2L), ActivityKind.OTHER, day)
            assertTrue(repo.insert(first))
            try {
                db.withTransaction {
                    assertTrue(repo.insert(second))
                    error("Synthetic rollback")
                }
                fail("Transaction should fail")
            } catch (expected: IllegalStateException) {
                assertEquals("Synthetic rollback", expected.message)
            }
            assertEquals(listOf(first), repo.listBetween(day, day))
        }
    }
}
