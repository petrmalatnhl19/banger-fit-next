package cz.banger.fit.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class KeyLifecycleCoordinatorCandidateTest {
    private enum class Step { PENDING, ENVELOPE, DATABASE, READY, EXISTING }
    private class Interrupted : RuntimeException()

    private class FakeBackend(private val failAfter: Step? = null) : KeyLifecycleBackend {
        var state = KeySnapshot(
            DatabaseState.ABSENT, EnvelopeState.ABSENT, AliasState.ABSENT, InitializationState.ABSENT,
        )
            private set
        val events = mutableListOf<Step>()
        private var locked = false

        override fun <T> exclusive(block: () -> T): T {
            check(!locked)
            locked = true
            return try {
                block()
            } finally {
                locked = false
            }
        }

        override fun snapshot(): KeySnapshot {
            check(locked)
            return state
        }

        private fun record(step: Step) {
            check(locked)
            events.add(step)
            if (step == failAfter) throw Interrupted()
        }

        override fun persistPending() {
            state = state.copy(record = InitializationState.PENDING)
            record(Step.PENDING)
        }

        override fun createAndVerifyWrappedKey() {
            state = state.copy(envelope = EnvelopeState.AUTHENTICATED, alias = AliasState.USABLE)
            record(Step.ENVELOPE)
        }

        override fun initializeAndVerifyDatabase() {
            state = state.copy(database = DatabaseState.MAIN_PRESENT)
            record(Step.DATABASE)
        }

        override fun persistReady() {
            state = state.copy(record = InitializationState.READY)
            record(Step.READY)
        }

        override fun verifyExistingDatabase() = record(Step.EXISTING)
    }

    private fun expectInterrupted(coordinator: JournalKeyLifecycleCandidate) {
        try {
            coordinator.activate(allowFirstInitialization = true)
            fail("Injected interruption not propagated")
        } catch (_: Interrupted) {
            // Expected simulated failure, no cleanup or retry inside the coordinator.
        }
    }

    @Test
    fun interruptedInitializationNeverRegeneratesOrOpensPartialState() {
        for (stage in listOf(Step.PENDING, Step.ENVELOPE, Step.DATABASE)) {
            val backend = FakeBackend(stage)
            expectInterrupted(JournalKeyLifecycleCandidate(backend))
            val snapshot = backend.state
            val events = backend.events.toList()
            val restarted = JournalKeyLifecycleCandidate(backend)
            assertEquals(KeyActivation.RECOVERY_REQUIRED, restarted.activate(true))
            assertEquals(snapshot, backend.state)
            assertEquals(events, backend.events)
        }
    }

    @Test
    fun explicitFirstInitializationThenExistingOpenDoesNotCreateAgain() {
        val backend = FakeBackend()
        val coordinator = JournalKeyLifecycleCandidate(backend)
        assertEquals(KeyActivation.NOT_INITIALIZED, coordinator.activate(false))
        assertTrue(backend.events.isEmpty())
        assertEquals(KeyActivation.INITIALIZED, coordinator.activate(true))
        assertEquals(listOf(Step.PENDING, Step.ENVELOPE, Step.DATABASE, Step.READY), backend.events)
        assertEquals(KeyActivation.EXISTING_VERIFIED, JournalKeyLifecycleCandidate(backend).activate(true))
        assertEquals(Step.EXISTING, backend.events.last())
        assertEquals(1, backend.events.count { it == Step.ENVELOPE })
    }

    @Test
    fun readyMarkerCommittedBeforeInterruptedAcknowledgmentAllowsExistingOnly() {
        val backend = FakeBackend(Step.READY)
        expectInterrupted(JournalKeyLifecycleCandidate(backend))
        assertEquals(InitializationState.READY, backend.state.record)
        assertEquals(KeyActivation.EXISTING_VERIFIED, JournalKeyLifecycleCandidate(backend).activate(false))
        assertEquals(1, backend.events.count { it == Step.ENVELOPE })
        assertFalse(backend.events.drop(4).contains(Step.PENDING))
    }
}
