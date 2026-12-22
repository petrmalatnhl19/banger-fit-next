import java.util.concurrent.locks.ReentrantLock

enum class RecoveryResult { FRESH_ELIGIBLE, EXISTING_CANDIDATE, RESTORED_CANDIDATE, REVIEW_REQUIRED, BUSY, HOLD }
interface RecoveryBackend {
    fun observe(): Snapshot?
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
    fun startup(): RecoveryResult = gate.exclusive {
        when (classify(backend.observe())) {
            Decision.FRESH_ELIGIBLE -> RecoveryResult.FRESH_ELIGIBLE
            Decision.EXISTING_CANDIDATE -> if (backend.verifyExistingReadOnly()) RecoveryResult.EXISTING_CANDIDATE else RecoveryResult.HOLD
            Decision.RESTORED_CANDIDATE -> restored()
            Decision.REVIEW_REQUIRED, Decision.POST_SWITCH_REVIEW -> RecoveryResult.REVIEW_REQUIRED
            Decision.HOLD -> RecoveryResult.HOLD
        }
    }
    fun reviewPostSwitch(authorized: Boolean): RecoveryResult = gate.exclusive {
        val s = backend.observe()
        when (classify(s)) {
            Decision.RESTORED_CANDIDATE -> restored()
            Decision.REVIEW_REQUIRED -> RecoveryResult.REVIEW_REQUIRED
            Decision.POST_SWITCH_REVIEW -> if (!authorized) RecoveryResult.REVIEW_REQUIRED
                else if (!backend.verifyNewReadOnly()) RecoveryResult.HOLD
                else finish(requireNotNull(s).journal)
            else -> RecoveryResult.HOLD
        }
    }
    private fun restored() = if (backend.verifyNewReadOnly() && backend.verifyRuntimeBlocked() &&
        classify(backend.observe()) == Decision.RESTORED_CANDIDATE) RecoveryResult.RESTORED_CANDIDATE else RecoveryResult.HOLD
    private fun expect(phase: Phase): Boolean {
        val s = backend.observe()
        return s?.journal == phase && classify(s) == Decision.POST_SWITCH_REVIEW
    }
    private fun finish(initial: Phase): RecoveryResult {
        var phase = initial
        if (phase == Phase.SWITCHED) {
            backend.advance(phase, Phase.DB_VERIFIED)
            phase = Phase.DB_VERIFIED
        }
        if (!expect(phase)) return RecoveryResult.HOLD
        if (phase == Phase.DB_VERIFIED) {
            backend.resetRuntimePolicy()
            if (!backend.verifyRuntimeBlocked()) return RecoveryResult.HOLD
            backend.advance(phase, Phase.POLICY_RESET)
            phase = Phase.POLICY_RESET
        }
        if (phase != Phase.POLICY_RESET || !expect(phase) || !backend.verifyRuntimeBlocked()) return RecoveryResult.HOLD
        backend.advance(phase, Phase.COMPLETE)
        return restored()
    }
}
