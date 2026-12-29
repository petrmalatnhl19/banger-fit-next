# F6.21 — Android integration review, 2026-12-29

Static review at 04eff9beb99f573f57b52996108d45559b616971. No new runtime or CI evidence. Production HOLD. Python fixtures and Kotlin journals use different formats. The crosswalk assumes independently verified observations.

| Host evidence | Kotlin outcome and gap |
| --- | --- |
| F6.16–18 destination and export | [Classifier](recovery-startup-kotlin/RecoveryClassifier.kt) distinguishes eligible empty and existing candidates. [Coordinator](recovery-startup-kotlin/RecoveryCoordinator.kt) rechecks existing data after read-only verification. Neither decides portable backup age or historical selection. |
| F6.19–20 exit before intent | Existing storage with verified keys may qualify. STAGED with NONE yields HOLD. Both fixture payloads exist before intent. ORIGINAL_ACTIVE cannot prove absence of unexplained staging. Discard old consent. |
| Incomplete intent | [File store](recovery-startup-kotlin/JournalFileStore.kt) returns Unavailable for its own staging remnants. Inventory pointer remnants separately. |
| Old pointer with intent | STAGED + INTENT with matching independent evidence, verified pair and blocked policy can enter review. No automatic replay. |
| New pointer with INTENT | SWITCHED storage + INTENT yields HOLD. Python reports REVIEW_REQUIRED_NEW_ACTIVE. Preserve the stricter stop. Never infer a new journal phase from the pointer. |
| Verified post-switch | Matching SWITCHED or DB_VERIFIED permits post-switch review. POLICY_RESET also requires blocked policy. The Boolean review argument cannot itself bind consent to the exact attempt. Separate post-switch authorization from original consent. |
| Writes | [Resolver](recovery-startup-kotlin/VerifiedGenerationResolver.kt) requires COMPLETE, matching verified evidence and active replacement binding. [Admission](recovery-startup-kotlin/RecoveryTransactionAdmission.kt) checks generation under its owner. Initial generation authorization remains unspecified. Never fabricate COMPLETE. |

[Settings](../../settings.gradle.kts) includes core:data with [Room](../../core/data/build.gradle.kts). [App](../../app/build.gradle.kts) has no direct core:data dependency. The [bridge](room-bridge/prepare_room_bridge.py) stages the provider through androidTestImplementation in a disposable checkout. These paths do not establish host coordinator execution in the installed app.

1. F6.22: check existing Kotlin coverage for pointer-before-journal, orphan staging and stale reference. Test uncovered cases directly in the coordinator. Require zero mutation, preserved evidence and explicit review guidance. Do not relax HOLD.
2. Define independent continuity evidence and initial-generation access. Bind prepared content, owner and single-use consent to the transaction.
3. Exercise an isolated Android adapter under shared exclusion with real Room transactions, key lifecycle and process restart. Retain physical ARM64 16 KiB, distribution and independent security gates.

## F6.22 — Interrupted coordinator regression, 2026-12-29

[CoordinatorTest.kt](recovery-startup-kotlin/CoordinatorTest.kt) at 58fd4d682b20933df53a37f13bf8fb62956df138 passed in [PR regression 52466661570](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52466661570/job/162308202400). The log confirms five new cases inside the existing coordinator program and all 15 Kotlin programs passing.

Each case recreates the coordinator twice over a synthetic backend. Startup and both review choices retained the snapshot, journal and anchor with zero writes. STAGED with matching INTENT requires review. SWITCHED with INTENT, staging without journal or anchor, a stale phase and a different transaction at the same phase all held. Preserve the evidence and stop background writes. Do not retry the switch or advance the journal from pointer state alone.

No production logic changed. This does not resolve a held state or prove physical storage durability. Next F6.23: specify which independent observations are required to distinguish an initial generation from missing recovery history and where ordinary writes must remain blocked. Release HOLD.

## F6.23 — First use and continuity decision, 2026-12-29

Local absence cannot distinguish first installation from complete loss of local history. FRESH_ELIGIBLE is permission to offer a choice only. It never authorizes ordinary writes or proves that a user has no earlier data.

| Observation under exclusive ownership | Decision |
| --- | --- |
| Any unreadable inventory, pending staging, inconsistent pointer or known prior lineage with missing evidence | HOLD. Preserve files and keys, offer review. Never initialize over the evidence. |
| Verified absence of database, sidecars, staged files, pointer, keys and transaction evidence with runtime writes blocked | Offer restore or explicit creation in a new isolated lineage. If prior history is unknown, explain that the new profile cannot recover earlier data. Recheck before creation. |
| Readable existing generation but no transaction history | Read-only candidate. Require independent initial-generation evidence before ordinary writes. Missing evidence alone cannot enroll an existing database. |
| Completed restore | Existing resolver requires a matching independently verified record and active replacement binding. Keep this path separate. |

Proposed initial-generation evidence: a reference outside the rollback domain must bind the lineage, initial generation, database identity and key binding to the same completed creation attempt. It must distinguish an active initial generation from one superseded by recovery. A local marker, generation number, clock or user confirmation alone cannot provide this. Reopen and verify the database under the same owner, recheck reference and absence of pending recovery, then admit only the bound generation. Interrupted creation requires review. Never synthesize a COMPLETE recovery record. No provider selected or first-write implementation enabled.

[Transaction owner tests](recovery-startup-kotlin/VerifiedRecoveryTransactionOwnerTest.kt) at 1fc7e2567eb94a3d450a3080ef59abb9b2ef2617 passed [CI](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52467198288/job/162309968790). Six incomplete evidence pairs × three active bindings × three requested generations yielded 54 denials without mutation. One verified completed restore admitted a control write. All 15 host programs passed. No device execution. Release HOLD.

F6.24: evaluate which continuity guarantees are feasible within the offline, no-account design. Separate detection of interrupted local updates from full-state rollback and record any product tradeoff before wiring the initial write path.

## F6.24 — Offline continuity feasibility, 2026-12-29

Decision proposed for review against [SECURITY.md](../../SECURITY.md) TH-02, TH-03, TH-04 and TH-10. Preserve offline operation, no account, no new service cost and all existing release gates. No permission change.

| Problem | Offline evidence and action | Limit |
| --- | --- | --- |
| Interrupted creation or swap | Inventory main and sidecar files, staging, intent, active selection and key bindings under one owner. Reopen read-only, retain both versions on mismatch and block writes. | Process-exit coverage does not prove durability on Android. |
| Missing key or partial restore | Treat unreadable evidence as unknown. Keep original files. Offer separate validation of a portable encrypted export. | No automatic key replacement or reset. |
| Valid old export on a replacement phone | Show “Aktuálnost zálohy nelze ověřit.” Require explicit choice on a verified-empty destination. Keep replacement of an existing profile blocked when age is unknown. | A valid export and its own timestamp do not prove it is newest. |
| All local observations restored together | Retain the F6.13 host suite replay counterexample in [resolver tests](recovery-startup-kotlin/VerifiedGenerationResolverTest.kt). | Identical observations cannot distinguish old from current state. No general offline freshness guarantee demonstrated. |

### Platform evidence

- [Android Keystore](https://developer.android.com/privacy-and-security/keystore) protects non-exportable key material. A successful key operation does not certify the latest database generation.
- [KeyMint rollback resistance](https://source.android.com/docs/security/features/keystore/implementer-ref#rollback-resistance) concerns reuse of deleted keys. It supplies no general application database version counter. Do not delete the previous recovery key to simulate one.
- [Auto Backup](https://developer.android.com/identity/data/autobackup) includes database locations by default and excludes getNoBackupFilesDir. Exclusions reduce unintended restoration, but provide no independent continuity evidence. Verify cloud and device-transfer exclusions on the actual package.

### Recommendation and boundary

Keep the existing independent-reference gate. Explore an explicitly selected new profile only in an isolated test namespace, with a unique identity and no overwrite. Label local consistency separately from independent freshness. Do not map local observations to AnchorObservation.Verified. A separately kept receipt can establish a known historical checkpoint only, unless its own currency and trust are established. A remote authority adds availability and operational dependencies and is outside this proposal.

No first-write path is approved here. If no independent evidence is available, a local-only first-write policy would change the F6.23 assurance requirement and needs an explicit product decision before enablement. Keep ordinary writes blocked under the existing resolver.

F6.25: inspect existing Android test fixtures for a read-only inventory of database, sidecars, recovery evidence and keys. Identify any operation that creates missing state during inspection. Prioritize a non-mutating check before first-write experiments. Static assessment only. Release HOLD.

## F6.25 — Android inventory side effects, 2026-12-29

Static review at 9ba2e46f351a1fdb79f7530cfcd54af3c23f242b of the [disposable Android fixtures](../../tools/sqlcipher-candidate/fixtures) staged by [prepare_test.py](../../tools/sqlcipher-candidate/prepare_test.py). No installed app or device state inspected.

| Path | Observed behavior | Inventory decision |
| --- | --- | --- |
| JournalFileStateCandidate.inspect | Reads attributes without following final links. Counts -wal, -shm and -journal. An existing main file can mask regular sidecars in MAIN_PRESENT. | Record each sidecar separately. Reject unknown types and errors. |
| JournalIntegratedBackendCandidate.snapshot | Looks up the specified alias, inspects envelope, database and initialization marker. Envelope and marker check .new and .bak without AtomicFile recovery. | No explicit key generation here. One alias and four fields cannot establish complete absence. Include the authentication alias, journal, pointer, staging and other generations separately. |
| JournalPersistentCandidate.read and lifecycle activation | Both enter ownership. JournalExclusiveLockCandidate opens journal.lock with [RandomAccessFile rw](https://developer.android.com/reference/java/io/RandomAccessFile). A missing file may be created. Missing journal directory or key yields Unavailable. | A read call can create lock metadata. Never equate Unavailable with Absent. |
| JournalReadOnlyPreflightCandidate.verify | Rejects missing or empty main and ambiguous sidecars before OPEN_READONLY. | Separate integrity check. No byte-preservation claim without device evidence. |
| JournalKeyLifecycleCandidate.activate(false) | Prevents fresh initialization only. Existing verification continues through JournalExistingOpenFactoryCandidate OPEN_READWRITE, optional WAL and writableDatabase schema query. | Exclude from inspection. A SELECT does not guarantee a read-only open. |
| Explicit initialization | Pending marker, wrapped key creation, create-capable database open and ready marker are separate transitions. | Keep these outside inventory. No evidence that inspection alone generated a key or main database. |

F6.26: implement an isolated fixture inventory over supplied, already resolved private paths under existing ownership. Do not remove locking. If ownership cannot be obtained without creation, report unavailable. Distinguish an advisory empty listing from permission to initialize. Exercise missing lock, orphan sidecars, marker/envelope remnants, .active-*.tmp, .journal-*.tmp, inaccessible paths and missing aliases. Compare file names, bytes and alias sets before and after without collecting real data. No production changes. Release HOLD.

## F6.26 — Existing-only inventory, 2026-12-29

[Inventory](../../tools/sqlcipher-candidate/fixtures/JournalInventoryCandidate.kt) uses the same process gate as [normal ownership](../../tools/sqlcipher-candidate/fixtures/JournalExclusiveLockCandidate.kt). The exclusive lock requires a writable descriptor, opened without CREATE or TRUNCATE and without following the final link. No write operation is issued. Missing, busy or unsuitable locks return UNAVAILABLE. Use only already-resolved stable private fixture directories and a loaded test keystore. No Room, database verification or key creation path is invoked.

Any regular artifact other than the owner lock or any visible synthetic alias reports EVIDENCE. Unexpected entry types and read failures yield UNAVAILABLE. EMPTY_OBSERVED applies only to the supplied directories and visible synthetic alias namespace. It cannot certify first use, prove completeness, or admit a write. Keep file names internal. No production wiring.

[CI 52470062879](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52470062879/job/162319293191) at 7d9c7b010a17ebe63cbec7ad928cfb13d14bf621 passed all 16 Kotlin host programs. [Inventory test](recovery-startup-kotlin/JournalInventoryTest.kt) repeatedly compares file names, bytes and JCEKS alias sets, covering 13 artifacts, missing paths, unsupported links, uninitialized keystore and nested contention. This does not establish AndroidKeyStore behavior, physical durability or Android compilation. Release HOLD.

F6.27: exercise the same fixture in disposable Android instrumentation with AndroidKeyStore, scoped synthetic aliases and existing-lock contention. Verify test discovery and keep historical F6.02 evidence pinned to its original suite.

## F6.27 — Android inventory evidence pending, 2026-12-29

[Source](../../tools/sqlcipher-candidate/fixtures/JournalInventoryCandidateTest.kt) staged for disposable x86_64 builds only. The two cases check missing and busy locks, scoped alias creation and cleanup, and unchanged file bytes and alias sets during inventory. The alias is synthetic and unique to the test. No production changes.

[Host regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52470508898) passed on 2ca7619069cfb793cd659f67c6b3d583b30b73f8. Seven local synthetic report checks passed, including incomplete and duplicate case rejection. These establish validator behavior only. The ARM64 baseline retains 69 identities.

[Foundation run 186](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52470727578) requested on the same commit with room-integration. Queued at handoff. Inspect this run before retrying. Require the exact 71 identities per x86_64 device, zero skips or failures, and explicit JournalInventoryCandidateTest count 2 in the evidence log. Verify the 16 KiB runtime and compatibility flags separately. No Android pass claimed. Release HOLD.

### F6.27 — Android inventory verified, 2026-12-29

Supersedes the pending result above. [Foundation 189](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52477886099/job/162344995912) passed at fd3645dba4577e7e52249c11d5a96d5b93767338. Runs 186 and 187 exposed swallowed exception handling. Run 188 exposed excess method complexity. The fixture now reports a sanitized category and delegates classification to a separate function. Detekt passed without relaxing the limit.

- x86_64 emulator, PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- 71/71 across 19 classes under the exact identity and zero failure/error/skip checks. Includes both JournalInventoryCandidateTest cases for missing/busy lock and AndroidKeyStore alias plus recovery artifacts. The separate cold copy recovery after force-stop also passed.
- [Evidence artifact](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52477886099/artifacts/18127825058) listed by GitHub. Results verified from job logs and validator source. Archive not independently replayed.
- [Host 275](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52477831529) passed 16 Kotlin programs and 88 Python checks.

This closes the disposable emulator inventory test only. Physical ARM64 16 KiB remains open with the historical F6.02 matrix unchanged. Release HOLD. Next: verify inventory under contention from the existing separate Android process fixture, including preservation after release. Same-thread rejection does not establish cross-process exclusion.

### F6.28 — Cross-process inventory, 2026-12-29

[Foundation 190, attempt 2](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52517025036/job/162485838970) passed at 2faa5d8a28ffaf00443bb921efdc74261bceffd9 on API 35 x86_64, 16384-byte pages, linker compatibility off and package compatibility disabled. Replayed the XML from artifact 18144398956 against the exact per-device validator. 72/72 in 19 classes, no failures, errors or skips. All three inventory cases ran. Separate cold copy recovery passed. Host regression 277 passed 16 programs and 88 checks.

The new remoteLockBlocksInventoryUntilPeerDeath case ran once. A distinct PID held the owner lock. Two reads returned unavailable/busy with no file listings. After Binder death, inventory twice reported evidence. Lock bytes, pending marker and alias names remained unchanged. This tests synthetic files and alias names, not a live user database or key material.

[Attempt 1](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52517025036/job/162476710462) artifact 18144186864 reported instrumentation aborted after 31 tests. Logcat recorded system_server SIGSEGV during the pointer-switch scenario before the new case. Root cause unresolved. Same-source rerun passed. Preserve this failure for comparison if it recurs.

Release HOLD. Physical ARM64 16 KiB remains open. Next review the remaining integration gates and prioritize initial-generation continuity before production writes.

### F6.29 — Integration readiness, 2026-12-29

Reviewed fe00c4f15e4e9cb8e7ec73ea0b921df0ac6b99c7. Isolated core:data work can proceed. Production wiring and release remain on HOLD.

- MainActivity starts PreviewRoot. The five Gradle module declarations contain no dependency path from app to core:data. Local replay of [check_graph](../../tools/quality/check.py) with [policy.json](../../tools/quality/policy.json) accepted the current graph and rejected each proposed direct edge from app or feature:home to core:data. No graph changes. This was a targeted check, not a full build.
- Room schema v1 and [RoomJournalRepository](../../core/data/src/main/java/cz/banger/fit/data/RoomJournalRepository.kt) exist. Its suspend DAO calls insert, listBetween and delete directly. [Synthetic admission](../../tools/sqlcipher-candidate/fixtures/JournalTransactionAdmissionCandidate.kt) covers an injected generation and raw SQL insert only. It does not guard those repository calls. The DAO ignores duplicate IDs while the fixture uses plain INSERT. Preserve repository semantics.
- [Staging](../../tools/sqlcipher-candidate/prepare_test.py) places the candidate provider and selected shared code in Android tests. F6.28 demonstrated inventory contention on an emulator. It did not establish production authorization or encrypted storage for the UI.

| Priority | Work and exit evidence |
| --- | --- |
| P0 first use | Separate explicit new-profile creation from recovery. Define how trusted initial state survives restart and becomes superseded. No invented COMPLETE record, automatic reset or ordinary writes on unknown history. Any weaker local-only guarantee requires an explicit product decision. |
| P0 repository | F6.30 first step: trace actual DAO operations under one owner in isolated tests. Reject stale insert and delete without mutation. Distinguish denial from duplicate insert and missing row. Reject stale reads without presenting an empty journal. Verify cancellation and generation change before commit. Do not hold a thread-bound lock across coroutine suspension. |
| P1 application | After both P0 gates, review a narrowly scoped app composition dependency and corresponding policy regression tests together. Keep feature:home dependent on the domain interface. Verify a synthetic record after restart and recovery without exposing database handles. |
| Parallel release gates | Qualify physical ARM64 16 KiB against an identified build. Retain the 69-case F6.02 baseline separately from the 72-case emulator result. Reconcile shipped components, SBOM and notices, independent security and distribution reviews, migration and recovery acceptance before release. |

No new emulator run required for this graph review. Run 190 attempt 1 remains an unresolved emulator crash. No changes to app, CI policy, secrets or production.

### F6.30 — Repository access tests staged, Android pending

Code 16a4cdb5c01559c237ed17a0f0ddc547a88361f7. [Host 280](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52523460497) passed 16 Kotlin programs and 88 Python checks. The disposable process gate now uses a shared atomic claim with release in finally. The existing OS file lock remains. A second thread was refused and inspection succeeded after an injected exception. Three local synthetic report tests passed including rejection of the old 72-case x86_64 matrix.

[JournalRepositoryAccessTest](../../tools/sqlcipher-candidate/fixtures/JournalRepositoryAccessTest.kt) uses the real suspend repository inside a Room transaction on a disposable fixture. The three cases distinguish stale admission from empty history, duplicate insertion and missing deletion, check rollback after injected generation changes, and cancel a delete before commit. The injected counter is not independent continuity evidence. The blocking test harness must not be used on the UI thread.

Pending: run Foundation validation on engineering/07d6-backup-recovery-study with mode room-integration. Require 75 exact x86_64 cases including three repository and three inventory cases, with zero skipped, failed or errored. Recheck cross-process behavior and force-stop recovery after the gate change. Historical F6.02 remains 69. No Android execution claimed. Production HOLD.

### F6.30 — Android repository verification, 2026-12-29

[Foundation 191 attempt 2](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52524629960/job/162507795283) passed on 29d8af3e251f5419789570d3a963836128701a50. Replayed artifact 18147063917 XML against the pinned per-device validator. Exact 75/75, zero failures, errors or skips. x86_64, 16384-byte pages, linker compatibility false and package compatibility disabled. Separate cold copy recovery after force-stop passed.

All three JournalRepositoryAccessTest cases passed using the real repository on synthetic data. Stale admission was distinguishable from empty history, duplicate insert and missing deletion. An injected generation change rolled back insert and delete. Cancelling a delete preserved the committed row. The three inventory cases including remote lock contention passed again.

[Attempt 1](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52524629960/job/162502458508) artifact 18146054186 recorded a system crash with zero instrumentation results. The same-source rerun completed despite a separate SIGSEGV in com.google.android.gms.persistent in logcat. No causal link established. Track emulator reliability independently.

Only the isolated repository exercise is complete. Production HOLD. Next review the initial-generation trust decision before connecting the app. No durable reference, physical ARM64 16 KiB qualification or production integration is established by this run.

### F6.31 — Initial profile decision boundary, 2026-12-29

[Host 283](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52530932045/job/162523928477) passed at 3650fce58dca778ad5e2f734b87ecebb5b44dbc7 with 17 Kotlin programs and 88 Python checks. [InitialProfile.kt](recovery-startup-kotlin/InitialProfile.kt) is a host contract. [Tests](recovery-startup-kotlin/InitialProfileTest.kt) cover 12 history/choice combinations, ten changed observations, conflicting prior evidence, one-use requests, interrupted staging and continuity checks.

Only a complete clean inventory with blocked writes permits a choice. Unknown history requires separate acknowledgement for an isolated new profile. Unavailable history, prior evidence, changed target or pending work prevents staging. Reopen checks require a verified existing key and independent identity before and after read-only verification under exclusive ownership. A positive candidate does not grant writes. No change to the ordinary admission path.

The fixture supplies synthetic evidence and simulates pending state. There is no physical database creation, persistent reference or new Android result here. F6.32: exercise exclusive new-only directory reservation and interruption before key creation in a disposable fixture. Preserve prior directories, refuse name collisions and require explicit review of incomplete state. Keep Android production writes on HOLD.

## F6.32 — New-only reservation before key creation

[Host regression 285](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52534582976) passed at a1627e41982ada00ba1b6fdb2a8ffe07b66e11d6 with 18 Kotlin programs and 88 Python tests.

InitialDirectoryTest uses a disposable private directory and pre-existing journal lock. Unknown history requires explicit acknowledgement. A stale request preserves a prior directory, file, dangling link or unrelated entry. Two concurrent requests yield one reservation. A child JVM halts immediately after directory creation. Two subsequent inspections reacquire the lock and keep the empty directory on HOLD for review. No automatic retry or cleanup by the backend.

This covers process death on the host filesystem only. Power loss, Android storage, key creation and database initialization remain unverified by this test. Production writes remain on HOLD.

F6.33: exercise this boundary in the isolated Android fixture with synthetic data, including restart and preservation checks. Keep physical ARM64 16 KiB validation separate.

### F6.33 — Android reservation staged, runtime pending

[Host 287](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52536742270) passed 18 Kotlin programs and 88 Python checks at 71c51b7e055a57cb1acecccf854a3d2ea41adb75. The x86_64 bridge stages the shared DirectoryFixture and InitialProfile contract. The XML gate requires 76 cases including InitialReservationTest. A separate cold run must show the reserved directory survives force-stop and two inspections return HOLD after restart. Force-stop follows successful staging, so the Android case does not simulate death while holding the lock. No key or database is created by the reservation test.

Pending Foundation room-integration on this branch. Check XML, 16 KiB runtime flags and both cold results. Physical ARM64 and production admission remain open.

### F6.33 — Android reservation verified, 2026-12-29

[Foundation 194 attempt 2](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52540190939/job/162564799308) at 48f92fbaee190e027ce8c00394b0238f791527c6 passed. Rechecked artifact 18155330432 with the pinned per-device XML validator. All 76 cases passed, no skips or errors. Android 15 x86_64 emulator, 16384-byte pages, linker compatibility false, package compatibility disabled. Both cold checks passed, including HOLD on the unfinished reservation after force-stop. No physical ARM64, power-loss or Android mid-lock death claim. Production writes remain on HOLD.

[Attempt 1](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52540190939/job/162555704263) had 75/76 in artifact 18152772813. The cancellation test could not confirm a stable populated DocumentsUI window within its deadline. The reservation test passed but the separate cold checks did not run. The same revision passed on retry. Cause unresolved. F6.34 should capture active window and timing evidence for picker failures without collecting file names or weakening cancellation assertions.
