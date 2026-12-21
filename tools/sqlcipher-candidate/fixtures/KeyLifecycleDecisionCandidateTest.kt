package cz.banger.fit.data

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pure synthetic state contract, not production filesystem or Keystore code.
 * An eligible decision never authenticates a key, opens a DB or authorizes creation.
 */
class KeyLifecycleDecisionCandidateTest {
    private enum class Database { ABSENT, MAIN_PRESENT, ORPHAN_ARTIFACTS, UNKNOWN }
    private enum class Envelope { ABSENT, AUTHENTICATED, INVALID_OR_PARTIAL, UNKNOWN }
    private enum class Alias { ABSENT, USABLE, UNUSABLE, UNKNOWN }
    private enum class Record { ABSENT, PENDING, READY, UNKNOWN }
    private enum class Decision { ELIGIBLE_FRESH, ATTEMPT_EXISTING_OPEN, HOLD }

    private data class Snapshot(
        val database: Database,
        val envelope: Envelope,
        val alias: Alias,
        val record: Record,
    )

    private fun classify(state: Snapshot): Decision = when (state) {
        Snapshot(Database.ABSENT, Envelope.ABSENT, Alias.ABSENT, Record.ABSENT) ->
            Decision.ELIGIBLE_FRESH
        Snapshot(Database.MAIN_PRESENT, Envelope.AUTHENTICATED, Alias.USABLE, Record.READY) ->
            Decision.ATTEMPT_EXISTING_OPEN
        else -> Decision.HOLD
    }

    @Test
    fun onlyTwoCompleteStatesAreEligibleAcrossAllCombinations() {
        val counts = Decision.entries.associateWith { 0 }.toMutableMap()
        for (database in Database.entries) {
            for (envelope in Envelope.entries) {
                for (alias in Alias.entries) {
                    for (record in Record.entries) {
                        val state = Snapshot(database, envelope, alias, record)
                        val decision = classify(state)
                        counts[decision] = counts.getValue(decision) + 1
                        if (record == Record.PENDING || database == Database.ORPHAN_ARTIFACTS) {
                            assertEquals(Decision.HOLD, decision)
                        }
                    }
                }
            }
        }
        assertEquals(1, counts.getValue(Decision.ELIGIBLE_FRESH))
        assertEquals(1, counts.getValue(Decision.ATTEMPT_EXISTING_OPEN))
        assertEquals(254, counts.getValue(Decision.HOLD))
    }

    @Test
    fun completeStatesDoNotConfuseCreationAndOpen() {
        assertEquals(
            Decision.ELIGIBLE_FRESH,
            classify(Snapshot(Database.ABSENT, Envelope.ABSENT, Alias.ABSENT, Record.ABSENT)),
        )
        assertEquals(
            Decision.ATTEMPT_EXISTING_OPEN,
            classify(Snapshot(Database.MAIN_PRESENT, Envelope.AUTHENTICATED, Alias.USABLE, Record.READY)),
        )
        assertEquals(
            Decision.HOLD,
            classify(Snapshot(Database.ORPHAN_ARTIFACTS, Envelope.AUTHENTICATED, Alias.USABLE, Record.READY)),
        )
    }
}
