package cz.banger.fit.data

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pure synthetic state contract, not production filesystem or Keystore code.
 * An eligible decision never authenticates a key, opens a DB or authorizes creation.
 */
class KeyLifecycleDecisionCandidateTest {
    private fun snapshots(): List<KeySnapshot> = DatabaseState.entries.flatMap { database ->
        EnvelopeState.entries.flatMap { envelope -> aliasRecordStates(database, envelope) }
    }

    private fun aliasRecordStates(database: DatabaseState, envelope: EnvelopeState): List<KeySnapshot> =
        AliasState.entries.flatMap { alias ->
            InitializationState.entries.map { record -> KeySnapshot(database, envelope, alias, record) }
        }

    @Test
    fun onlyTwoCompleteStatesAreEligibleAcrossAllCombinations() {
        val counts = KeyDecision.entries.associateWith { 0 }.toMutableMap()
        for (state in snapshots()) {
            val decision = classifyKeySnapshot(state)
            counts[decision] = counts.getValue(decision) + 1
            if (state.record == InitializationState.PENDING || state.database == DatabaseState.ORPHAN_ARTIFACTS) {
                assertEquals(KeyDecision.HOLD, decision)
            }
        }
        assertEquals(1, counts.getValue(KeyDecision.ELIGIBLE_FRESH))
        assertEquals(1, counts.getValue(KeyDecision.ATTEMPT_EXISTING_OPEN))
        assertEquals(254, counts.getValue(KeyDecision.HOLD))
    }

    @Test
    fun completeStatesDoNotConfuseCreationAndOpen() {
        assertEquals(
            KeyDecision.ELIGIBLE_FRESH,
            classifyKeySnapshot(
                KeySnapshot(
                    DatabaseState.ABSENT,
                    EnvelopeState.ABSENT,
                    AliasState.ABSENT,
                    InitializationState.ABSENT,
                ),
            ),
        )
        assertEquals(
            KeyDecision.ATTEMPT_EXISTING_OPEN,
            classifyKeySnapshot(
                KeySnapshot(
                    DatabaseState.MAIN_PRESENT,
                    EnvelopeState.AUTHENTICATED,
                    AliasState.USABLE,
                    InitializationState.READY,
                ),
            ),
        )
        assertEquals(
            KeyDecision.HOLD,
            classifyKeySnapshot(
                KeySnapshot(
                    DatabaseState.ORPHAN_ARTIFACTS,
                    EnvelopeState.AUTHENTICATED,
                    AliasState.USABLE,
                    InitializationState.READY,
                ),
            ),
        )
    }
}
