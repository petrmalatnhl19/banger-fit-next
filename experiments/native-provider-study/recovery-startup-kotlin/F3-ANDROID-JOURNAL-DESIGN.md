# F3 Android authenticated journal integration boundary

Reuse BFJ1 canonical codec and HMAC domain BANGER-FIT/JOURNAL/V1 followed by NUL. The existing host codec, record validation and authenticator are the reference; do not introduce a second wire format. Payload bounds are 39..420 bytes, tag 32 bytes, envelope 71..452 bytes. Authenticate before decoding. Reject trailing bytes, noncanonical identifiers, invalid transitions and missing or unusable keys.

Android journal authentication uses a dedicated non-exportable HMAC-SHA256 key, distinct from the AES database wrapping key. Creation is explicit only after fresh-state authorization under the shared lock. Missing expected key or journal is HOLD, never automatic recreation. Existing synthetic key fixture is not yet a durable lifecycle coordinator.

Next implementation: stage a reviewed shared codec and its minimal dependencies into disposable Android test sources, then verify canonical byte equivalence and authenticated round trip using the Android Keystore key. Do not copy the host codec into a separately maintained implementation. File persistence and restart evidence follow under the same owner. No independent rollback anchor is established by HMAC.

Run 51299847975 at 5538a5457bd0f11ba35ef1cc3eff8686a8508c9a was in progress when this design was recorded. No new Android PASS claimed. No production wiring.

## Verified Android key evidence

Run 51299847975, job 158471828651, completed SUCCESS at 5538a5457bd0f11ba35ef1cc3eff8686a8508c9a. Actual logs show PAGE_SIZE=16384 and JournalAuthenticationKeyCandidateTest executed successfully (1 named case); the 40-case evidence matrix passed. Dedicated key and authentication primitive verified on x86_64 Android. No durable journal or ARM64 runtime acceptance implied.

## Shared source quality regression

Android run 51303044398, job 158482678523, failed detektFoundation with 17 weighted findings before instrumentation. Refactored RecoveryClassifier, KeyLifecycle, JournalRecord and JournalCodec without weakening quality configuration. Host run 51305091830, job 158489626656, at head 3934ef9c5cba776af649cecde097610053e45274 completed SUCCESS; actual logs confirm all 15 host programs, 8820 classifier combinations plus null and 280 generation combinations plus invalid sequence. Android Detekt and instrumentation remain pending at the refactored head.

## Shared codec Android acceptance

Run 51305322389, job 158490403616, completed SUCCESS at 3e2995e3d2bfbbc7cf76db71ba2acd67cca76d5b. Actual logs show PAGE_SIZE=16384, successful build and JournalAuthenticationKeyCandidateTest (1 case including shared canonical codec round trip, tag equivalence and tamper rejection). The 40-case matrix passed. Detekt gate passed without configuration relaxation. This accepts the bounded shared codec/key prototype only; persistent Android journal, independent anchor and ARM64 runtime remain open.

## Persistent journal prototype acceptance

Host regression 51307853694 passed all 15 programs at ca29044c5230c65b1d9de350d80c949f257441f0. Android run 51403903078 failed Detekt ReturnCount before instrumentation; the adapter was refactored without relaxing quality rules. Run 51405965211, job 158837337044, at b4ceced2af5ef2072c2b3612cf47034a595caaa9 completed SUCCESS. Actual logs show PAGE_SIZE=16384 and JournalPersistentCandidateTest passed within the required 41-case matrix. Coverage includes authorized initial write, reopened instance, transition rejection, concurrent thread rejection, damaged evidence preservation and missing key. This is a synthetic prototype, not production wiring. Instance reopening is not process-death evidence. Independent rollback anchor, interrupted writes, power-loss durability and ARM64 runtime remain open.

## Independent Android process death evidence

Run 51418540513 failed Detekt MagicNumber in debug-relocated sources before instrumentation. Named constants preserved existing values. Run 51420207129, job 158886574687, at e60f94ae88be3a1bce64cf969ef91b31449dfc94 completed SUCCESS. Actual logs show PAGE_SIZE=16384, BUILD SUCCESSFUL, and all five JournalCrossProcessCandidateTest cases passed in the required 42-case matrix. The new case writes authenticated INTENT under the stable OS lock in a non-exported debug peer, observes Binder death, reads the exact record and appends SWITCHED in the surviving process. This demonstrates survival after completed write and actual process death, not interruption during write, power-loss durability, database switch execution or independent rollback resistance. All fixtures remain synthetic. Next: classify orphan staging evidence and test interrupted write boundaries before production integration.

## Orphan staging evidence policy

JournalFileStore now returns Unavailable when a .journal-*.tmp entry exists, denying further writes and preserving both target and staging evidence. Host run 51422934544 exposed an obsolete restart expectation; the test was updated to require HOLD and byte preservation. Run 51423530408, job 158897937671, at ef1855718d80a808d13b33b94e38638a0e4fb9a9 passed all 15 host programs in actual logs. Android process interruption and safe resolution of orphan evidence remain unverified. No automatic orphan deletion or production integration is authorized.

## Interrupted-write Android validation (pending acceptance)

Run 51685870230 failed Detekt MagicNumber before instrumentation; the interrupt command was given a named constant without relaxing rules. Run [51935900146](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/51935900146), job 160575247902, tested 0cab9ab9922a2116529d2a8cb8c20297cc1070a5. Compilation, Detekt, APK/ELF alignment and native provider identity gates passed; runtime log confirmed PAGE_SIZE=16384 with compatibility disabled. The retained XML (artifact 17907578048) records 43 tests, 1 failure, 0 errors and 0 skipped: remoteDeathDuringAuthenticatedWritePreservesEvidence at line 232, the initial append before binding the peer. The fixture omitted explicit initial authorization; the existing guard correctly denied it. No interrupted-write runtime acceptance is claimed. Commit bcf3906a8f3b78e8aec407300036edbcae4a877a corrects only the synthetic test setup (assert absent, reject unauthorized append, explicitly authorize initial append) and strengthens evidence checks by authenticating both original and staged records under the reacquired lock. A new Android run is required. Host run 51935694144 passed all 15 programs at the prior synthetic PR merge revision including 0cab9ab. No production wiring, power-loss durability, or independent rollback resistance is established.
