// Host-only Java 17 study. No Android, database, file or key APIs.
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

final class RecoveryStartupStudy {
    enum Storage { EMPTY, EXISTING, STAGED, SWITCHED, INVALID }
    enum Keys { ABSENT, EXISTING_VERIFIED, PAIR_VERIFIED, UNKNOWN }
    enum Phase { NONE, INTENT, SWITCHED, DB_VERIFIED, POLICY_RESET, COMPLETE, UNKNOWN }
    enum Identity { MATCH, UNKNOWN, MISMATCH }
    enum Policy { BLOCKED, NOT_BLOCKED, UNKNOWN }
    enum Decision { FRESH_ELIGIBLE, EXISTING_CANDIDATE, REVIEW_REQUIRED, POST_SWITCH_REVIEW, RESTORED_CANDIDATE, HOLD }
    enum Result { FRESH_ELIGIBLE, EXISTING_CANDIDATE, RESTORED_CANDIDATE, REVIEW_REQUIRED, BUSY, HOLD }

    // Every field represents a trusted adapter observation, not a file-supplied assertion.
    record Snapshot(Storage storage, Keys keys, Phase journal, Phase anchor,
                    Identity identity, Policy policy) {}

    static Decision classify(Snapshot s) {
        if (s == null || s.journal() == null || s.anchor() == null || s.policy() == null
                || s.identity() != Identity.MATCH || s.journal() != s.anchor()
                || s.journal() == Phase.UNKNOWN || s.policy() == Policy.UNKNOWN)
            return Decision.HOLD;
        if (s.journal() == Phase.NONE) {
            if (s.storage() == Storage.EMPTY && s.keys() == Keys.ABSENT && s.policy() == Policy.BLOCKED)
                return Decision.FRESH_ELIGIBLE;
            if (s.storage() == Storage.EXISTING && s.keys() == Keys.EXISTING_VERIFIED)
                return Decision.EXISTING_CANDIDATE;
            return Decision.HOLD;
        }
        if (s.keys() != Keys.PAIR_VERIFIED) return Decision.HOLD;
        if (s.journal() == Phase.INTENT && s.storage() == Storage.STAGED && s.policy() == Policy.BLOCKED)
            return Decision.REVIEW_REQUIRED;
        if (s.storage() != Storage.SWITCHED) return Decision.HOLD;
        if (s.journal() == Phase.SWITCHED || s.journal() == Phase.DB_VERIFIED)
            return Decision.POST_SWITCH_REVIEW;
        if (s.policy() != Policy.BLOCKED) return Decision.HOLD;
        if (s.journal() == Phase.POLICY_RESET) return Decision.POST_SWITCH_REVIEW;
        if (s.journal() == Phase.COMPLETE) return Decision.RESTORED_CANDIDATE;
        return Decision.HOLD;
    }

    interface Backend {
        Snapshot observe();
        boolean verifyExistingReadOnly();
        boolean verifyNewReadOnly();
        // Must deny imports, clear restored consent and tokens, cancel/disable schedules.
        // May be partially applied on failure; must converge on repeated invocation.
        void resetRuntimePolicy();
        boolean verifyRuntimeBlocked();
        // Expected-phase compare-and-advance on authenticated journal+anchor under lock.
        // Atomicity is a mocked contract, not implemented durable storage.
        void advance(Phase expected, Phase next);
    }

    static final class Gate {
        private final ReentrantLock lock = new ReentrantLock();

        Result exclusive(Supplier<Result> action) {
            if (lock.isHeldByCurrentThread() || !lock.tryLock()) return Result.BUSY;
            try {
                return action.get();
            } catch (RuntimeException failure) {
                return Result.HOLD; // no raw exceptions or sensitive values
            } finally {
                lock.unlock();
            }
        }
    }

    static final class Coordinator {
        private final Gate gate;
        private final Backend backend;

        Coordinator(Gate gate, Backend backend) {
            this.gate = gate;
            this.backend = backend;
        }

        // Startup never writes, initializes keys, restores, deletes or opens for normal use.
        Result startup() {
            return gate.exclusive(() -> {
                Snapshot s = backend.observe();
                return switch (classify(s)) {
                    case FRESH_ELIGIBLE -> Result.FRESH_ELIGIBLE;
                    case EXISTING_CANDIDATE -> backend.verifyExistingReadOnly()
                            ? Result.EXISTING_CANDIDATE : Result.HOLD;
                    case RESTORED_CANDIDATE -> verifiedRestored() ? Result.RESTORED_CANDIDATE : Result.HOLD;
                    case REVIEW_REQUIRED, POST_SWITCH_REVIEW -> Result.REVIEW_REQUIRED;
                    case HOLD -> Result.HOLD;
                };
            });
        }

        // Explicit authorization permits post-switch verification/reset only; never swap.
        Result reviewPostSwitch(boolean authorized) {
            return gate.exclusive(() -> {
                Snapshot s = backend.observe();
                Decision d = classify(s);
                if (d == Decision.RESTORED_CANDIDATE)
                    return verifiedRestored() ? Result.RESTORED_CANDIDATE : Result.HOLD;
                if (d != Decision.POST_SWITCH_REVIEW)
                    return d == Decision.REVIEW_REQUIRED ? Result.REVIEW_REQUIRED : Result.HOLD;
                if (!authorized) return Result.REVIEW_REQUIRED;
                if (!backend.verifyNewReadOnly()) return Result.HOLD;
                return finishPostSwitch(s.journal());
            });
        }

        private boolean verifiedRestored() {
            return backend.verifyNewReadOnly() && backend.verifyRuntimeBlocked()
                    && classify(backend.observe()) == Decision.RESTORED_CANDIDATE;
        }

        private Result finishPostSwitch(Phase phase) {
            if (phase == Phase.SWITCHED) {
                backend.advance(phase, Phase.DB_VERIFIED);
                phase = Phase.DB_VERIFIED;
            }
            if (!expect(phase)) return Result.HOLD;
            if (phase == Phase.DB_VERIFIED) {
                backend.resetRuntimePolicy();
                if (!backend.verifyRuntimeBlocked()) return Result.HOLD;
                backend.advance(phase, Phase.POLICY_RESET);
                phase = Phase.POLICY_RESET;
            }
            if (phase != Phase.POLICY_RESET || !expect(phase) || !backend.verifyRuntimeBlocked())
                return Result.HOLD;
            backend.advance(phase, Phase.COMPLETE);
            return verifiedRestored() ? Result.RESTORED_CANDIDATE : Result.HOLD;
        }

        private boolean expect(Phase phase) {
            Snapshot s = backend.observe();
            return s != null && s.journal() == phase && classify(s) == Decision.POST_SWITCH_REVIEW;
        }
    }
}
