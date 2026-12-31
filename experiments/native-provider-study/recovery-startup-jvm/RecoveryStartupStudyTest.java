import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

// Host test runner without external dependencies.
final class RecoveryStartupStudyTest {
    private static int passed;

    // Aliases for the compact, exact test fixtures.
    private static RecoveryStartupStudy.Snapshot snapshot(RecoveryStartupStudy.Storage storage,
            RecoveryStartupStudy.Keys keys, RecoveryStartupStudy.Phase journal,
            RecoveryStartupStudy.Phase anchor, RecoveryStartupStudy.Identity identity,
            RecoveryStartupStudy.Policy policy) {
        return new RecoveryStartupStudy.Snapshot(storage, keys, journal, anchor, identity, policy);
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("study assertion failed");
    }

    private static final class MemoryBackend implements RecoveryStartupStudy.Backend {
        RecoveryStartupStudy.Storage storage = RecoveryStartupStudy.Storage.SWITCHED;
        RecoveryStartupStudy.Keys keys = RecoveryStartupStudy.Keys.PAIR_VERIFIED;
        RecoveryStartupStudy.Phase journal = RecoveryStartupStudy.Phase.SWITCHED;
        RecoveryStartupStudy.Phase anchor = RecoveryStartupStudy.Phase.SWITCHED;
        RecoveryStartupStudy.Identity identity = RecoveryStartupStudy.Identity.MATCH;
        boolean importBlocked = false, consentCleared = false, tokensRemoved = false, schedulesDisabled = false;
        boolean knownPolicy = true, dbVerified = true;
        int reads, resets, advances;
        String fault = "";
        Runnable duringObserve = () -> {};

        void stop(String name) {
            if (fault.equals(name)) throw new IllegalStateException("synthetic interruption");
        }

        @Override public RecoveryStartupStudy.Snapshot observe() {
            reads++;
            duringObserve.run();
            return snapshot(storage, keys, journal, anchor, identity, !knownPolicy
                ? RecoveryStartupStudy.Policy.UNKNOWN : blocked() ? RecoveryStartupStudy.Policy.BLOCKED
                : RecoveryStartupStudy.Policy.NOT_BLOCKED);
        }

        @Override public boolean verifyExistingReadOnly() { return dbVerified; }
        @Override public boolean verifyNewReadOnly() { stop("verify"); return dbVerified; }
        boolean blocked() { return importBlocked && consentCleared && tokensRemoved && schedulesDisabled; }

        @Override public void resetRuntimePolicy() {
            resets++;
            importBlocked = true; stop("blocked");
            consentCleared = true; stop("consent");
            tokensRemoved = true; stop("tokens");
            schedulesDisabled = true; stop("schedules");
        }

        @Override public boolean verifyRuntimeBlocked() { return knownPolicy && blocked(); }

        @Override public void advance(RecoveryStartupStudy.Phase expected, RecoveryStartupStudy.Phase next) {
            check(journal == expected && anchor == expected && next.ordinal() == expected.ordinal() + 1);
            stop("before-" + next);
            journal = next;
            stop("split-" + next); // simulate journal write without independent anchor advance
            anchor = next;
            advances++;
            stop("after-" + next);
        }
    }

    private static RecoveryStartupStudy.Coordinator coordinator(MemoryBackend b) {
        return new RecoveryStartupStudy.Coordinator(new RecoveryStartupStudy.Gate(), b);
    }

    private static void testClassifierMatrix() {
        int eligible = 0, existing = 0, pre = 0, post = 0, restored = 0, hold = 0;
        for (var storage : RecoveryStartupStudy.Storage.values())
            for (var keys : RecoveryStartupStudy.Keys.values())
                for (var journal : RecoveryStartupStudy.Phase.values())
                    for (var anchor : RecoveryStartupStudy.Phase.values())
                        for (var id : RecoveryStartupStudy.Identity.values())
                            for (var policy : RecoveryStartupStudy.Policy.values()) {
                                var s = snapshot(storage, keys, journal, anchor, id, policy);
                                var d = RecoveryStartupStudy.classify(s);
                                if (journal != anchor || id != RecoveryStartupStudy.Identity.MATCH)
                                    check(d == RecoveryStartupStudy.Decision.HOLD);
                                switch (d) {
                                    case FRESH_ELIGIBLE -> { eligible++; check(storage == RecoveryStartupStudy.Storage.EMPTY && keys == RecoveryStartupStudy.Keys.ABSENT); }
                                    case EXISTING_CANDIDATE -> { existing++; check(journal == RecoveryStartupStudy.Phase.NONE && keys == RecoveryStartupStudy.Keys.EXISTING_VERIFIED); }
                                    case REVIEW_REQUIRED -> { pre++; check(journal == RecoveryStartupStudy.Phase.INTENT); }
                                    case POST_SWITCH_REVIEW -> { post++; check(storage == RecoveryStartupStudy.Storage.SWITCHED); }
                                    case RESTORED_CANDIDATE -> { restored++; check(journal == RecoveryStartupStudy.Phase.COMPLETE && policy == RecoveryStartupStudy.Policy.BLOCKED); }
                                    case HOLD -> hold++;
                                }
                            }
        check(eligible == 1 && existing == 2 && pre == 1 && post == 5 && restored == 1 && hold == 8810);
    }

    private static void testStartupNoMutation() {
        var b = new MemoryBackend();
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.REVIEW_REQUIRED);
        check(b.resets == 0 && b.advances == 0);
    }

    private static void testFreshAndExisting() {
        var b = new MemoryBackend();
        b.storage = RecoveryStartupStudy.Storage.EMPTY; b.keys = RecoveryStartupStudy.Keys.ABSENT;
        b.journal = b.anchor = RecoveryStartupStudy.Phase.NONE;
        b.resetRuntimePolicy();
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.FRESH_ELIGIBLE);
        b.storage = RecoveryStartupStudy.Storage.EXISTING; b.keys = RecoveryStartupStudy.Keys.EXISTING_VERIFIED;
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.EXISTING_CANDIDATE);
        b.dbVerified = false;
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.HOLD);
        b.keys = RecoveryStartupStudy.Keys.ABSENT;
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.HOLD);
        check(b.advances == 0 && b.resets == 1);
    }

    private static void testExplicitAuthorization() {
        var b = new MemoryBackend();
        check(coordinator(b).reviewPostSwitch(false) == RecoveryStartupStudy.Result.REVIEW_REQUIRED);
        check(b.resets == 0 && b.advances == 0);
        b.journal = b.anchor = RecoveryStartupStudy.Phase.INTENT;
        b.storage = RecoveryStartupStudy.Storage.STAGED;
        b.resetRuntimePolicy();
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.REVIEW_REQUIRED);
        check(b.advances == 0);
    }

    private static void testCompleteAndRepeat() {
        var b = new MemoryBackend();
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
        check(b.blocked() && b.advances == 3 && b.resets == 1);
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
        check(b.advances == 3 && b.resets == 1);
    }

    private static void testPartialResetRetry() {
        for (String fault : new String[]{"blocked", "consent", "tokens", "schedules"}) {
            var b = new MemoryBackend(); b.fault = fault;
            check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
            check(b.journal == RecoveryStartupStudy.Phase.DB_VERIFIED);
            check(coordinator(b).startup() == RecoveryStartupStudy.Result.REVIEW_REQUIRED);
            b.fault = "";
            check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
            check(b.blocked() && b.resets == 2 && b.advances == 3);
        }
    }

    private static void testBeforeAfterCommitRetry() {
        for (var phase : new RecoveryStartupStudy.Phase[]{RecoveryStartupStudy.Phase.DB_VERIFIED,
                RecoveryStartupStudy.Phase.POLICY_RESET, RecoveryStartupStudy.Phase.COMPLETE})
            for (String boundary : new String[]{"before-", "after-"}) {
                var b = new MemoryBackend(); b.fault = boundary + phase;
                check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
                b.fault = "";
                check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
                check(b.blocked() && b.advances == 3);
            }
    }

    private static void testSplitCommitBlocks() {
        for (var phase : new RecoveryStartupStudy.Phase[]{RecoveryStartupStudy.Phase.DB_VERIFIED,
                RecoveryStartupStudy.Phase.POLICY_RESET, RecoveryStartupStudy.Phase.COMPLETE}) {
            var b = new MemoryBackend(); b.fault = "split-" + phase;
            check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
            b.fault = "";
            int writes = b.advances + b.resets;
            check(coordinator(b).startup() == RecoveryStartupStudy.Result.HOLD);
            check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
            check(b.advances + b.resets == writes);
        }
    }

    private static void testInvalidKeyIdentityAndDb() {
        var b = new MemoryBackend();
        b.identity = RecoveryStartupStudy.Identity.MISMATCH;
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
        b.identity = RecoveryStartupStudy.Identity.MATCH; b.keys = RecoveryStartupStudy.Keys.UNKNOWN;
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
        b.keys = RecoveryStartupStudy.Keys.PAIR_VERIFIED; b.dbVerified = false;
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
        check(b.advances == 0 && b.resets == 0);
    }

    private static void testCompletePolicyDrift() {
        var b = new MemoryBackend();
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
        b.tokensRemoved = false;
        check(coordinator(b).startup() == RecoveryStartupStudy.Result.HOLD);
        check(coordinator(b).reviewPostSwitch(true) == RecoveryStartupStudy.Result.HOLD);
        check(b.advances == 3 && b.resets == 1);
    }

    private static void testNestedBusy() {
        var b = new MemoryBackend();
        var gate = new RecoveryStartupStudy.Gate();
        var a = new RecoveryStartupStudy.Coordinator(gate, b);
        b.duringObserve = () -> check(a.startup() == RecoveryStartupStudy.Result.BUSY);
        check(a.startup() == RecoveryStartupStudy.Result.REVIEW_REQUIRED);
        check(b.reads == 1 && b.resets == 0);
    }

    private static void testCompetingThread() {
        var b = new MemoryBackend(); var gate = new RecoveryStartupStudy.Gate();
        var a = new RecoveryStartupStudy.Coordinator(gate, b);
        var rival = new RecoveryStartupStudy.Coordinator(gate, b);
        var entered = new CountDownLatch(1); var release = new CountDownLatch(1);
        var outcome = new AtomicReference<RecoveryStartupStudy.Result>();
        b.duringObserve = () -> {
            entered.countDown();
            try { check(release.await(5, TimeUnit.SECONDS)); }
            catch (InterruptedException err) { Thread.currentThread().interrupt(); throw new IllegalStateException(); }
        };
        var worker = new Thread(() -> outcome.set(a.startup()));
        worker.start();
        try {
            check(entered.await(5, TimeUnit.SECONDS));
            check(rival.reviewPostSwitch(true) == RecoveryStartupStudy.Result.BUSY);
            check(b.advances == 0 && b.resets == 0);
        } catch (InterruptedException err) {
            Thread.currentThread().interrupt();
            throw new AssertionError();
        } finally { release.countDown(); }
        try { worker.join(5000); } catch (InterruptedException err) { throw new AssertionError(); }
        check(!worker.isAlive() && outcome.get() == RecoveryStartupStudy.Result.REVIEW_REQUIRED);
        b.duringObserve = () -> {};
        check(rival.reviewPostSwitch(true) == RecoveryStartupStudy.Result.RESTORED_CANDIDATE);
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS " + name);
    }

    public static void main(String[] args) {
        run("classifier matrix", RecoveryStartupStudyTest::testClassifierMatrix);
        run("read-only startup", RecoveryStartupStudyTest::testStartupNoMutation);
        run("fresh/existing verification", RecoveryStartupStudyTest::testFreshAndExisting);
        run("explicit authorization", RecoveryStartupStudyTest::testExplicitAuthorization);
        run("complete and repeat", RecoveryStartupStudyTest::testCompleteAndRepeat);
        run("partial reset retry", RecoveryStartupStudyTest::testPartialResetRetry);
        run("before/after commit retry", RecoveryStartupStudyTest::testBeforeAfterCommitRetry);
        run("split commit blocks", RecoveryStartupStudyTest::testSplitCommitBlocks);
        run("invalid key identity DB", RecoveryStartupStudyTest::testInvalidKeyIdentityAndDb);
        run("complete policy drift", RecoveryStartupStudyTest::testCompletePolicyDrift);
        run("nested busy", RecoveryStartupStudyTest::testNestedBusy);
        run("competing thread", RecoveryStartupStudyTest::testCompetingThread);
        System.out.println("PASS " + passed + "/12 JVM study tests");
    }
}
