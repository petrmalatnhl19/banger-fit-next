package cz.banger.fit.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleActivityJournalTest {
    @Test fun startsEmptyAndKeepsNewestFirst() {
        val empty = SampleActivityJournal()
        val journal = empty.add(ActivityKind.WALK).add(ActivityKind.RUN)
        assertTrue(empty.entries.isEmpty())
        assertEquals(listOf(ActivityKind.RUN, ActivityKind.WALK), journal.entries)
    }

    @Test fun removesOnlySelectedRecord() {
        val journal = SampleActivityJournal().add(ActivityKind.WALK).add(ActivityKind.RUN).add(ActivityKind.WALK)
        assertEquals(listOf(ActivityKind.RUN, ActivityKind.WALK), journal.remove(0).entries)
        assertEquals(listOf(ActivityKind.WALK, ActivityKind.WALK), journal.remove(1).entries)
        assertSame(journal, journal.remove(-1))
        assertSame(journal, journal.remove(journal.entries.size))
    }

    @Test fun respectsCapacityWithoutDroppingRecords() {
        var journal = SampleActivityJournal()
        repeat(SampleActivityJournal.MAX_ENTRIES) { journal = journal.add(ActivityKind.OTHER) }
        assertFalse(journal.canAdd)
        assertSame(journal, journal.add(ActivityKind.RUN))
        journal = journal.remove(0)
        assertTrue(journal.canAdd)
        assertEquals(ActivityKind.RUN, journal.add(ActivityKind.RUN).entries.first())
    }

    @Test fun emptyRemovalIsSafe() {
        val journal = SampleActivityJournal()
        assertSame(journal, journal.remove(0))
    }
}
