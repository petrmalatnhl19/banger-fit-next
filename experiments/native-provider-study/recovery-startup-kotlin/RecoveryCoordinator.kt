import java.util.concurrent.locks.ReentrantLock

enum class RecoveryResult { FRESH_ELIGIBLE, EXISTING_CANDIDATE, RESTORED_CANDIDATE, REVIEW_REQUIRED, BUSY, HOLD }
interface RecoveryBackend {
    fun observe(): Snapshot?
    // Host study: these observations must be obtained under the same owner.
    // An adapter without independent evidence must not infer it from phase equality.
    fun journalEvidence(): JournalRead = JournalRead.Unavailable
    fun anchorEvidence(): AnchorObservation = AnchorObservation.Unavailable
    fun verifyExistingReadOnly(): Boolean
    fun verifyNewReadOnly(): Boolean
    fun resetRuntimePolicy()
    fun verifyRuntimeBlocked(): Boolean
    fun advance(expected: Phase, next: Phase)
}
class RecoveryGate {
    private val lock = ReentrantLock()
    fun exclusive(action: () -> RecoveryResult): RecoveryResult {
        if (lock.isHeldByCurrentThread || !lock.tryLock()) return RecoveryResult.BUSY
        return try { action() } catch (failure: RuntimeException) { RecoveryResult.HOLD } finally { lock.unlock() }
    }
}
class RecoveryCoordinator(private val gate: RecoveryGate, private val backend: RecoveryBackend) {
    private data class Observation(val snapshot: Snapshot, val record: JournalRecord?)

    private fun observed(): Observation? {
        val snapshot = backend.observe() ?: return null
        val journal = backend.journalEvidence()
        val anchor = backend.anchorEvidence()
        val consistentEvidence = when (compareAnchor(journal, anchor)) {
            AnchorDecision.MATCH -> journal is JournalRead.Present && snapshot.journal == journal.record.phase
            AnchorDecision.NO_TRANSACTION_EVIDENCE -> snapshot.journal == Phase.NONE
            AnchorDecision.HOLD -> false
        }
        return if (consistentEvidence) Observation(snapshot, (journal as? JournalRead.Present)?.record) else null
    }
    fun startup(): RecoveryResult = gate.exclusive {
        val observation = observed()
        when (classify(observation?.snapshot)) {
            Decision.FRESH_ELIGIBLE -> RecoveryResult.FRESH_ELIGIBLE
            Decision.EXISTING_CANDIDATE -> if (backend.verifyExistingReadOnly() && classify(observed()?.snapshot) == Decision.EXISTING_CANDIDATE)
                RecoveryResult.EXISTING_CANDIDATE else RecoveryResult.HOLD
            Decision.RESTORED_CANDIDATE -> restored(requireNotNull(observation?.record).identity)
            Decision.REVIEW_REQUIRED, Decision.POST_SWITCH_REVIEW -> RecoveryResult.REVIEW_REQUIRED
            Decision.HOLD -> RecoveryResult.HOLD
        }
    }
    fun reviewPostSwitch(authorized: Boolean): RecoveryResult = gate.exclusive {
        val observation = observed()
        when (classify(observation?.snapshot)) {
            Decision.RESTORED_CANDIDATE -> restored(requireNotNull(observation?.record).identity)
            Decision.REVIEW_REQUIRED -> RecoveryResult.REVIEW_REQUIRED
            Decision.POST_SWITCH_REVIEW -> if (!authorized) RecoveryResult.REVIEW_REQUIRED
                else if (!backend.verifyNewReadOnly()) RecoveryResult.HOLD
                else finish(requireNotNull(observation?.record))
            else -> RecoveryResult.HOLD
        }
    }
    private fun restored(identity: RecoveryIdentity): RecoveryResult {
        if (!backend.verifyNewReadOnly() || !backend.verifyRuntimeBlocked()) return RecoveryResult.HOLD
        val observation = observed() ?: return RecoveryResult.HOLD
        return if (observation.record?.identity == identity &&
            classify(observation.snapshot) == Decision.RESTORED_CANDIDATE) RecoveryResult.RESTORED_CANDIDATE
        else RecoveryResult.HOLD
    }
    private fun expect(phase: Phase, identity: RecoveryIdentity): Boolean {
        val observation = observed() ?: return false
        val record = observation.record ?: return false
        return record.identity == identity && record.phase == phase &&
            classify(observation.snapshot) == Decision.POST_SWITCH_REVIEW
    }
    private fun finish(initial: JournalRecord): RecoveryResult {
        val identity = initial.identity
        var phase = initial.phase
        if (!expect(phase, identity)) return RecoveryResult.HOLD
        if (phase == Phase.SWITCHED) {
            backend.advance(phase, Phase.DB_VERIFIED)
            phase = Phase.DB_VERIFIED
        }
        if (!expect(phase, identity)) return RecoveryResult.HOLD
        if (phase == Phase.DB_VERIFIED) {
            backend.resetRuntimePolicy()
            if (!backend.verifyRuntimeBlocked() || !expect(phase, identity)) return RecoveryResult.HOLD
            backend.advance(phase, Phase.POLICY_RESET)
            phase = Phase.POLICY_RESET
        }
        if (phase != Phase.POLICY_RESET || !backend.verifyRuntimeBlocked() || !expect(phase, identity)) return RecoveryResult.HOLD
        backend.advance(phase, Phase.COMPLETE)
        return restored(identity)
    }
}
