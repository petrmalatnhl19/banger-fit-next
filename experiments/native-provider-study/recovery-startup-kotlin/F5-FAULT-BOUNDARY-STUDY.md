# F5 isolated fault-boundary study

## F5.01 — interrupted journal with an existing encrypted Room database

Baseline: F4.05 accepted for synthetic admission at 6c7479c50f2dafbd8dcf5bded5f8a2fa268a5ad2, Android run 52112087550 (45/45, verified XML, x86_64 16 KiB). Independent freshness remains OPEN. Production HOLD.

Commit 6e5a95ff9174c93d0ef99dac2599d544b5b366fd adds remoteInterruptedJournalBlocksExistingDatabaseWrite to the existing multi-process fixture. It initializes a disposable encrypted Room database and commits a synthetic row through the previously reviewed injected-generation test path. A separate disposable Keystore HMAC alias authenticates INTENT. The existing peer process acquires the common lock and is terminated at the staged SWITCHED write before atomic replacement; the parent validates different PID, contention and Binder death via existing helpers. The reopened backend must observe unavailable journal evidence, reject a database write even with an injected claimed COMPLETE anchor, and never reach the afterPreflight callback. Expected evidence preservation: unchanged database main bytes, key envelope, initialization marker, original journal, staged bytes and both test aliases. No attempt to clear temporary evidence or automatically restore data. Only disposable aliases and files are cleaned at test teardown.

The manifest and transcript verifier now require 46 cases including seven cross-process cases (head a817e4d4e6817c595d24056881c9ef1dfe373a13); 10/10 local transcript regression tests passed at that exact head. Android compilation, Detekt and runtime execution were subsequently verified in the evidence below. The study does not demonstrate power-loss durability, actual database generation switch, independent rollback protection, production Room admission, cross-device backup recovery or successful database reopening while evidence is ambiguous. Follow up with actual log and XML validation; keep the same production HOLD.

### F5.01 verified evidence

- Android run [52116464958](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52116464958), job 161151108801, exact head 1235494e19f54071594a85cb8738f28e1cd07ec7: SUCCESS, compilation, Detekt, dependency gate and runtime tests passed.
- Artifact 17978654991 ZIP SHA-256 `c80d3e6c7157b366da5d6f98ce67714994767f51306a5a49e6f97d41338b4aae`; parsed connected-test XML contains 46 unique cases, zero failures/errors/skips, seven cross-process cases, including remoteInterruptedJournalBlocksExistingDatabaseWrite.
- Runtime report: PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true; x86_64 emulator. SQLCipher 4.22.0, SQLite 3.55.0, OpenSSL 3.5.10.
- Accepted for the bounded synthetic F5.01 scenario only. Independent freshness OPEN, actual generation replacement unverified, production HOLD, no power-loss claim.

## F5.02 — caught I/O exception after staging sync

Added `stagedJournalIoFailurePreservesExistingDatabaseAndDeniesWrite` to the transaction-admission fixture (test commits 6a42599c889c24454e60a98f5c507554c19daa0a and a94b3bb659beb100f1408fcedba69769897df722). Seed a disposable encrypted database and authenticated INTENT under the existing owner. Inject an IOException at the existing afterStagingSync checkpoint, assert staging was reached, false return, unchanged authenticated INTENT and unchanged database/envelope/marker/journal bytes. Unlike abrupt process death, caught failure runs the existing staging cleanup; the intact INTENT still prevents admission even with a claimed synthetic COMPLETE anchor. Check no database preflight and both keys retained. No actual storage hardware fault, database swap, automatic retry, production integration or power-loss durability claim.

47 named tests are now required; local ARM64 transcript-verifier regression 10/10 PASS on matrix commit 4272a167ae7dfcfd67d0d7cae6c11c20f2f56f00. Android compilation, Detekt and runtime tests subsequently verified below. Independent freshness OPEN; production HOLD.

### F5.02 verified evidence

- Android run [52118674110](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52118674110), job 161158215000, exact head 674124d17746471b39ea0f65bcc655065b5f6021: SUCCESS; compile, Detekt, dependency gate and runtime tests passed.
- Artifact 17980690778 ZIP SHA-256 `1d7472af664c582b75e5ad5a4bb5dbb38c9e756a25698929109081e65e8bc1eb`; parsed XML contains 47 unique cases, zero failures/errors/skips, including stagedJournalIoFailurePreservesExistingDatabaseAndDeniesWrite.
- PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true, x86_64 emulator. Accepted only for caught synthetic I/O failure; no power-loss or independent freshness claim.

## F5.03 — atomic active-slot pointer switch with two encrypted databases

Synthetic test-only shared owner support (27a99ec993ee55543174968801cc370d580a5f8d) leaves the default per-directory lock unchanged. New fixture `atomicGenerationSwitchRetainsBothEncryptedDatabasesAndHoldsWrites` (9093254d32081a11e2c9a93c892474ea56ed48b3, 7d2632db4d72d534fa5239bbff837109fa30816f) creates two distinct encrypted Room databases, separate Keystore wrapping aliases/envelopes and distinct synthetic committed rows. Both backends use the same stable private owner lock. An actual same-directory pointer file is staged, synced, atomically replaced and parent synced. Before the switch, after pointer replacement but before journal advancement, and after authenticated SWITCHED, both slots must reject writes before database preflight, even with an injected claimed COMPLETE anchor. Both main databases, envelopes and initialization markers must remain byte-identical; both existing rows are subsequently checked using deliberate fixture-only integrity probes, and all three aliases retained. No user-data access is authorized by the probe.

Scope: physical pointer replacement, not renaming or replacing database files, no completed recovery, no policy reset, no independent pointer authentication/freshness, no process termination at this new boundary and no power-loss claim. The pointer is a disposable test-only selection input, never a trust anchor. No automatic rollback or cleanup before disposable fixture teardown.

48 named tests now required; local ARM64 transcript-verifier regression 10/10 PASS on matrix commit 69f18011cde0805cf1d538576e6a67cc0fe7e6bc. Android compilation, Detekt and runtime tests subsequently verified below. Production HOLD.

### F5.03 verified evidence

- Android run [52120516135](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52120516135), job 161164077589, exact head 409985f49897a41cdc49ffb5ce4efae7a23b369c: SUCCESS; compile, Detekt, dependency gate and runtime tests passed.
- Artifact 17981330673 ZIP SHA-256 `b612fc78b1605068833e876db34b75319c1d22810d045dd5df3a08ba3549b8b3`; parsed XML contains 48 unique cases, zero failures/errors/skips, including atomicGenerationSwitchRetainsBothEncryptedDatabasesAndHoldsWrites.
- PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true, x86_64 emulator. Accepted only for isolated two-slot pointer switch with fail-closed admission, not actual process death or production recovery.

## F5.04 — independent process death after active pointer replacement

Shared the atomic pointer helper between the Android test and relocated debug peer (14984240c71d24de5c6e8a35e3fcb6df6d22ec8e). Extracted existing PID/OS lock/Binder-death probe without altering its handshake (13e2f0c9085e084abc64a3353a287943533bdd1b, 20cb29def25f644da69e13b34dd8c402ed8a4581). Added command 4, explicitly deferred until the parent has observed a distinct PID, exclusion and registered Binder death. The peer holds the common owner, authenticates actual INTENT, checks old pointer equality, derives replacement alias from authenticated record, performs staged/synced atomic move and directory force, writes a test-only checkpoint witness, then kills itself before advancing the journal (5b734a2bc189a25e6fcdbab3ed0b1f82fd720760, 3ec66974e5c1a653940ef838d0f29a0bbe061a90).

Test `remoteDeathAfterPointerSwitchPreservesBothSlotsAndIntent` (73dec064, f3eb4ee1980f4d850aeee364f66b0722d1183c8d) requires Binder death, common lock reacquisition, replacement pointer, checkpoint witness, unchanged authenticated INTENT and both encrypted databases/envelopes/markers, no database preflight or admission for either slot even with an injected claimed COMPLETE anchor, and both rows and all keys retained. Checkpoint witness is a test-only marker, not a recovery decision input or independent trust anchor. No automatic replay, rollback, cleanup or production access. This is process termination, not a power-loss test.

49 named Android tests required; 10/10 local transcript regression PASS at 3b7ee21d204c3b3e6fcbe3fa5894f6beb2720454; Python staging syntax and helper-placement checks passed. Android compile, Detekt and runtime pending. Independent freshness OPEN, production HOLD.

### F5.04 first validation and targeted fix

- Run [52122980253](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52122980253), job 161171951470, exact head 364658b1d0d60db1542e38742dc382f0895b03bb: FAILURE in compile/Detekt step. Log reports `CyclomaticComplexMethod` for `JournalLockProbeService.persistBoundary`, measured complexity 10 at threshold 10. Native build, staging and strict dependency gates succeeded; Android runtime was skipped. No F5.04 runtime evidence.
- Fix d7d5a914d2ff5ab37f7d27ccddc1c5ff1ee50a48 separates initialization dispatch from recovery dispatch without weakening lint threshold, changing command numbers, moving execution before the authenticated handshake, or changing recovery semantics. New Android validation required at updated head. Last verified Android baseline remains 48/48 at F5.03.

### F5.04 verified evidence

- Run [52124947246](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52124947246), exact head 3bacf18a435294139cc8862ed588a56cbdbcffeb, attempt 1 job 161178228753: FAILURE. Compile and Detekt passed; Android XML recorded an incomplete run. The test log shows Android lowmemorykiller killed the journal_probe before staging evidence was produced; subsequently system_server crashed with SIGSEGV and instrumentation aborted. No successful test claim for that attempt.
- Same run, attempt 2 job 161184872465: SUCCESS; strict dependency gate, compilation, Detekt and connected Android tests passed without source changes.
- Artifact 17982629728 ZIP SHA-256 `0cb2629b5026bc4a4a012e033b4c7e75d87202c13a68b0e125f29e8ac4cf376a`; parsed connected-test XML contains 49 unique cases, zero failures/errors/skips, including remoteDeathAfterPointerSwitchPreservesBothSlotsAndIntent (9.042 seconds).
- PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true, x86_64 emulator. Bounded scenario accepted; independent freshness OPEN, production HOLD, no power-loss claim.

## F5.05 — peer death after authenticated SWITCHED

The same debug-only command 4 and PID/OS-lock/Binder-death handshake now has an explicit test-only advanceJournal variant (669d58e945f2bcfb351783ff351cb3f8a2ad3a41): atomically replace/sync the pointer, authenticate and persist exact SWITCHED sequence 1, sync a distinct checkpoint witness, then terminate. The original INTENT-only case remains separately required. New case remoteDeathAfterSwitchedJournalPreservesBothSlotsAndBlocksWrites (45eef8cb0a3811978439290f59b88e1c6475ebc2) verifies authenticated phase/sequence, preserved pointer and journal bytes after denied writes, both databases/envelopes/markers and existing rows, retained keys, no preflight even with a claimed COMPLETE anchor. Expected 50 tests; transcript verifier 10/10 local regression PASS at fd5cd838dc0bbc8589cefa846dd7ebfcac3b32f6. Android compilation, Detekt and runtime pending. No permission to advance to COMPLETE, independent freshness OPEN, production HOLD, no power-loss claim.

### F5.05 first validation and targeted fix

- Run [52128663488](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52128663488), job 161190082298, exact head ab99bb3f6f62a8dd24fc5cfad96dc866f8cad82f: FAILURE at compile/Detekt step. Native, staging and strict dependency gates passed. Detekt reported one issue: remoteDeathAfterSwitch cyclomatic complexity 10 at threshold 10. Android runtime skipped.
- Fix eaa874d79d14b09399c046be4cacd113dbf27911 and formatting 982d47f665995bf4299a9f8892d43f25c0ca3a8c: explicit enum-based test expectations replace two branches without altering peer command, assertions, required test count or quality threshold. Android revalidation pending; last successful runtime baseline remains 49/49.

### F5.05 verified evidence

- Run [52129608055](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52129608055), job 161193091770, exact head 94e8e942146697081b3bff525b5b7524e01e1765: SUCCESS. Strict dependency gate, compilation, Detekt and connected Android runtime passed.
- Artifact 17984671509 ZIP SHA-256 `d0d23c6b980b0dbba5a5e7e0ffb9365cd1542986af6406c2246db2d69ce061cb`; parsed connected-test XML contains 50 unique cases, zero failures/errors/skips, including remoteDeathAfterSwitchedJournalPreservesBothSlotsAndBlocksWrites (15.428 seconds).
- PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true, x86_64 emulator. Bounded scenario accepted; independent freshness OPEN, production HOLD, no power-loss claim.

## F5.06 — two-slot COMPLETE admission control

New test completedTwoSlotRecoveryRequiresAnchorAndAdmitsOnlyReplacement (1b38573285bfb7fbc03000805f6935965107ad00) seeds two actual encrypted Room slots with distinct aliases and rows. Under the shared owner, it persists INTENT, atomically switches the pointer, and advances the authenticated journal through SWITCHED, DB_VERIFIED, POLICY_RESET and COMPLETE as a test-only policy control (no actual policy reset or independent anchor). Both slots deny writes for absent, unavailable, authenticated-only and stale injected anchor observations, and no preflight occurs. With a matching injected observation, old slot and stale generation still deny; only the replacement generation may commit a synthetic row. Original slot bytes, journal, pointer and retained keys are checked, together with the original and new row sets. 51 named tests required; local transcript verifier 10/10 PASS on b1c7ff6341ce582bf4087c01368b6b2c5f769de5. Compile, Detekt and Android execution pending. Production HOLD; independent freshness OPEN; no power-loss claim.

### F5.06 first validation and targeted fix

- Run [52131648249](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52131648249), job 161199695543, exact head b2be44ef502765bf5aa770a0d558975efa37ab48: FAILURE at compile/Detekt step. Native, staging and strict dependency checks passed; Detekt reported unused private member assertUntrustedAnchorDenied. Source inspection confirmed the call retained the former name assertNoAnchorDenied after the helper was renamed. Android runtime skipped.
- Fix 2700fd9e96f0e9acbec82c24ad8050367d3c8963 corrects the call site while retaining all four negative anchor observations and the positive control. Revalidation required; previous successful Android baseline 50/50.

### F5.06 verified evidence

- Run [52132641095](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52132641095), job 161202866219, exact head d7a8ad3f6b17310e1c7ca84859b0125e3a5f39f8: SUCCESS. Strict dependency gate, compilation, Detekt and connected Android runtime passed.
- Artifact 17985053457 ZIP SHA-256 `c621cdbe78b2339aa4595472ed8e17f9f377893d4510ccda898b2b750143e8b4`; parsed connected-test XML contains 51 unique cases, zero failures/errors/skips, including completedTwoSlotRecoveryRequiresAnchorAndAdmitsOnlyReplacement (16.635 seconds).
- PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true, x86_64 emulator. Bounded scenario accepted; independent freshness OPEN, production HOLD, no power-loss claim.

## F5.07 — logical transfer into fresh local encryption

New isolated Android fixture JournalFreshKeyRestoreCandidateTest.logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource (4da162b6cbf14b92ae6772d6d87ad18542de0bcf) reads a synthetic row through the actual Room repository, explicitly initializes a fresh destination with a separate Keystore wrapping alias and randomly generated database secret, transfers the row in memory through a test-only staging control, and reopens both stores. Under the stable common owner it verifies unequal unwrapped database secrets, correct read-only native preflight for each database with its own secret, rejection with the opposite secret and unchanged evidence bytes (database, envelope, marker). Secrets are cleared in finally; aliases remain until synthetic teardown. This is a logical same-device transfer, not a portable backup envelope, independent Keystore/device, actual production restore authorization, or policy reset. No actual user records. Staging and exact 52-test matrix updated (3b8b0e7d7eb6415bc9453569e064049eddd9b7ba); local transcript regression 10/10 PASS and Python syntax verified. Android compile, Detekt and runtime pending. Independent freshness OPEN, production HOLD, no power-loss claim.

### F5.07 first validation — native probe isolation correction

- Run [52135127668](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52135127668), job 161210806357, exact head fc36b7944876a6d88bc7888a7c96ee77923c0f4d: FAILURE. Native build, strict dependency checks, Android compilation, Detekt, APK/ELF alignment and packaged provider identity passed. Actual runtime PAGE_SIZE=16384.
- Artifact 17987256031 ZIP SHA-256 verified `aae8c1f3ca7790b9994234569a81d90df6ed90bff8c8bcf5fa6f73ecdd1456f3`: XML 52 tests, 1 failure, zero errors/skips; sole failure logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource (26.617 seconds). Stack identifies final source Room reopen at line 110, rejected by requireCleanFile at line 44 after the four direct native probes and primary evidence comparison. Thus the original main/envelope/marker bytes matched, but a clean file state was not established. The exact sidecar or file classification was not recorded; do not claim a confirmed specific WAL/SHM culprit or native corruption.
- Correction af8850720be0cc9c967326941e163406b3efa2c9: perform correct/wrong-key native preflights on separate byte-identical disposable copies for each slot under the common owner, check primary bytes before/after, require exact retained slot inventory and unchanged bytes, then reopen both original stores. No production/preflight changes, no deletion of retained sidecars, no relaxed admission checks, no test count change. Probe copy directories are test-only teardown. Android revalidation required; last verified complete matrix 51/51. Independent freshness OPEN, production HOLD, no power-loss claim.

### F5.07 corrected validation — partial new-case PASS, emulator interruption

- Run [52138817718](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52138817718), attempt 1 job 161222667249, exact head dd0b85b36ba4a3617b7646a193310e26bd0b7226: FAILURE. Native build, dependency gates, compilation, Detekt, APK/ELF alignment, provider identity passed. Runtime PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- Artifact 17987758386 ZIP SHA-256 verified `83391b030fca1137dc4b0836695009bd815eb3870f42f503b24529c5c16bc80c`: parsed XML explicitly records logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource (15.893 seconds) with no failure/error/skip. This is bounded evidence for the corrected named case only. The suite aborted: XML has 22 entries including failed completedTwoSlotRecoveryRequiresAnchorAndAdmitsOnlyReplacement (status -1), and synthetic testRunFailed (expected 52, received 20; INSTRUMENTATION_ABORTED: System has crashed). Logcat records repeated low-memory kills and system_server SIGSEGV. Job log records disconnected transport and uninstall failure. No assertion defect in the previously passed two-slot case established; no complete 52-case acceptance.
- A single same-job retry was requested successfully, without source changes or reduced acceptance criteria. If repeat infrastructure interruption, review emulator resource pressure before any further dispatch. Last complete accepted matrix remains 51/51; F5 OPEN, independent freshness OPEN, production HOLD.

### F5.07 corrected full Android validation — verified PASS

- Run [52138817718](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52138817718), attempt 2 job 161236523031, exact head dd0b85b36ba4a3617b7646a193310e26bd0b7226: SUCCESS. Native build, strict dependency gates, compilation, Detekt and connected Android runtime passed.
- Artifact 17989293938 ZIP SHA-256 verified `5bbf9e508aadf8f2c69a22997f3b482f79c2149db1b9363df92c905d57d1e113`, XML 52 unique cases, zero failure/error/skip, including logicalRestoreReencryptsRowsUnderFreshKeyAndPreservesSource (19.126 seconds).
- PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true, x86_64 emulator. Same-device synthetic logical transfer accepted; independent freshness OPEN, production HOLD, no power-loss or cross-device claim.

## F5.08A — portable envelope interoperability on Android

Commit 433c847584c7643a0b0e831587b3122cc5d5212c adds an isolated test-only reader for the existing BNGRTEST host study using Android JCA AES-GCM and HKDF-SHA-256 (one output block via HMAC), strict version/suite/length, both bound AADs and the exact two synthetic payload allowlist. Two fixed public fixture vectors were generated with the existing Python writer; the exact embedded bytes decode in both the existing Python and JVM readers (local verification at be366a7fc99b0f375ff2fac8ab6b1c4e9566af94). Android case pythonPortableFixturesAuthenticateOnAndroidAndRejectTampering checks both plaintexts, version/truncation/suffix rejection, authenticated identifier/wrapped DEK/tag tampering and wrong fixture secret. No real recovery secret, actual Room import, Android export, file/SAF I/O or separate device; study format deliberately not production. Key material arrays cleared in the reader where owned; no claim of provider-internal memory zeroization. Staging and ARM64 evidence now require 53 named cases; local transcript regressions 10/10 PASS and Python syntax checked. Actual Android compile, Detekt, runtime pending. Independent freshness OPEN, production HOLD.

### F5.08A first validation — emulator package-service failure

- Run [52145698585](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52145698585), attempt 1 job 161244688758, exact head 8236598ade43f0a6da70a7cbd90779a5f5899702: FAILURE. Native build, strict dependency gates, Android compilation, Detekt, APK/ELF alignment and packaged provider identity passed. Runtime PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- Artifact 17991301216 ZIP SHA-256 verified `5d1fefe9d027062095d17d99f1820314fe903e2c8a643572cf927adfa26aa3bb`: instrumentation XML reports zero tests. Logs show `cmd: Can't find service: package`, AndroidTestRunner failed, and mandatory Room evidence rejected missing test names despite Gradle reporting BUILD SUCCESSFUL. No Android execution of the new portable fixture established, nor proof of a particular underlying crash or memory cause in this attempt (no per-test logcat).
- A single same-job retry was requested successfully without code changes. Workflow source review: the current room-integration launcher checks sys.boot_completed before adb root and the 16 KiB properties after reconnect, but has no post-reconnect package-service readiness gate or recorded guest/host memory snapshot. If the retry repeats infrastructure interruption, prioritize bounded service readiness and resource diagnostics; do not lower test acceptance or substitute a 4 KiB image. Last complete accepted matrix 52/52, production HOLD, independent freshness OPEN.

### F5.08A Android validation on retry

- [Run 147, attempt 2](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52145698585/job/161256208686) passed at 8236598ade43f0a6da70a7cbd90779a5f5899702. The job log confirms compilation, Detekt and connected execution. Artifact 17992847028 matched SHA-256 `463f65da2ad2a20d9a7d8c9cb85dfa01fa8035c5ddc5ca9b3dbe8426941e6d25`. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true on the x86_64 emulator.
- Parsed XML contained 53 unique passing cases, zero failures, errors or skips. pythonPortableFixturesAuthenticateOnAndroidAndRejectTampering passed in 0.039 seconds. This covers the two public Python fixtures and negative controls. Android export, actual Room import and transfer between independent devices remain open. The first attempt's package-service outage remains unexplained.
- Follow-up a82cd21941600967ccbbb8964660577abce8915d checks every connected XML report separately against the complete named matrix and rejects mismatched counts, duplicate or unexpected cases and unsuccessful results. Local replay of the retained XML passed. Seven local regression tests (aaedf10aace3e1fa31851a5bf3a37f04e2b5dae8) passed, including the split-report case. These checks postdate the Android run. No workflow or application code changed. Independent freshness OPEN, production HOLD.

## F5.08B — restoring a synthetic portable row into encrypted Room

At 8650a8114e001a839bfa8144b983698ea9bd0552, portableRowAuthenticatesBeforeCreationAndReopensWithLocalKey uses a single fixed BNGRROW1 record carrying a UUID, OTHER and 2026-01-01. The Python study writer produced the public test vector with a temporary in-memory fixture allowlist containing only that record. Its existing source and the F5.08A JSON allowlist remain unchanged. The Android reader accepts only the exact synthetic row on this path. The damaged tag and wrong recovery secret must fail before any target files or alias exist. A valid input explicitly initializes a disposable target, inserts the decoded entry and checks it after reopening. Independent copies check local database key acceptance and recovery secret rejection while retaining target bytes.

Local Python verification of the embedded vector passed for the correct input and both rejection cases. Seven XML and ten ARM64 transcript checks passed with the 54-case manifest. Android results follow below. This isolated study uses public fixture material and same-device staging. It cannot authorize production imports or demonstrate a cross-device transfer, independent freshness, or crash-safe publication. Production HOLD.

### F5.08B verified Android evidence

- Run 148 on 40de86977d5df09465a74fd31a6e9cc7b0d4b45a stopped at dependency scan URLError (job 161292632040). The retry passed compilation and Detekt, then adb root reported a closed connection (job 161294870579). No connected XML was produced.
- The room-integration launcher now bounds ADB reconnect attempts and checks UID, boot status and the Android package service. Local shell simulations covered healthy, transient, missing service and denied root. [Run 149](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52162879041/job/161299703367) at 4cd18b23a1946c5219a8dfee902e92a0d0ca53e4 passed on the first readiness check. Real transient recovery remains unobserved.
- Compilation and Detekt passed. Artifact 17997512422 matched SHA-256 `6af3afd55cf7ff7bfaf97d9517683d343333aa6661d2db0f05e4bbd96083c156`. XML replay verified all 54 named cases with zero failures, errors or skips. portableRowAuthenticatesBeforeCreationAndReopensWithLocalKey passed in 7.331 seconds on x86_64 with PAGE_SIZE=16384, linker_compat=false and pm_compat_disabled=true. Scope remains a single public synthetic record. Android export and independent device recovery remain open. Production HOLD.

## F5.08C — Android export and independent host decoding

- [Run #150](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52164829468/job/161305953991) tested `4ff8d30f007399c5979a17668ada77c6c00818a1`. Compilation and Detekt passed. Artifact 17997758641 matched `sha256:5f9a06512a7d98670056c22d953841debe8ffb2b0269c760dcd8d84e4be0277a`. XML replay verified 55/55 required cases with zero failures, errors or skips on x86_64 with PAGE_SIZE=16384, linker_compat=false and pm_compat_disabled=true.
- androidPortableExportRestoresRoomRowAndPreservesSource passed in 6.235 seconds. Export the single public synthetic Room row twice, authenticate both envelopes, restore the first into a separate database with fresh local keys, reopen it and check the original database bytes.
- Outside CI, save this case's logcat as public-test.log and run `python experiments/native-provider-study/verify_android_export.py public-test.log`. Both distinct Android exports authenticated and matched the exact synthetic row. Only encrypted public fixture vectors are emitted under BangerPublicVector in the test. The public recovery input is for testing only. Never log production backups.
- No file picker or storage transfer, second Android device, power-loss durability or independent rollback protection demonstrated. Production HOLD.

## F5.09A — Android restore across emulator runs

- Pinned the first 212-byte public synthetic export from run #150, artifact 17997758641, SHA-256 `7d14a131f8ccaeda0dc5d1deb668dcd334892e79baf8365dfc09ae3f4e49dbae`. Compared decoded fixture bytes directly with the original test log. Only the envelope and public recovery input are needed on the new emulator.
- [Run #151](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52167042127/job/161313127868) tested `48ee515e2dad2ccdf9a030a75ce270c1982e9caa`. Compilation and Detekt passed. Artifact 17999775386 verified against `sha256:9771ac94896633d5245c3e91ad00314385562d789ad11163fb5c7a89be9dbb90`. XML replay confirmed 56/56 required tests with zero failures, errors or skips. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- priorAndroidRunExportRestoresWithoutSourceKeystore passed in 4.235 seconds. Damaged input and incorrect recovery material left no target files or alias. Valid input restored the expected Room row and reopened under a fresh local key. Local verifier regressions passed (7 XML, 10 ARM64 transcript). ARM64 runtime evidence remains separate.
- Transfer used a pinned fixture in the test APK. File-based transfer, physical device recovery and explicit recovery review remain open. No independent freshness or power-loss claim. Production HOLD.

## F5.09B — Incomplete local backup files

- [Run #152](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52169072786/job/161319637661) tested `cf08c21d769df7e555d4ad6a72fe860f069921d8`. Compilation and Detekt passed. Artifact 17999674918 verified against `sha256:6d554dc8c444990ee84f97b34fd55150ff9242d8d02a8e6efa11e0612c176e0b`. XML replay confirmed 57/57 required cases with zero failures, errors or skips. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- fileTransferRejectsIncompleteCopiesBeforeFreshRestore passed in 7.811 seconds. Each prefix of the 212-byte public run #150 fixture (0 through 211 bytes) was written to a private Android file, read back and rejected without creating a target file or Keystore alias. A separate complete copy restored the expected Room row on the same target. Source, complete copy and final truncated copy remained byte-identical to their respective inputs.
- Local verifier regressions passed (7 XML, 10 ARM64 transcript). The old 56-case report was rejected. No new ARM64 runtime evidence.
- This models incomplete files after transfer. Actual interruption during copying, Android document-provider transfer and physical device recovery remain open. No independent freshness or power-loss claim. Production HOLD.

## F5.09C — Peer death during local file copy

- [Run #155](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52173522160/job/161333953366) tested `30289ccb3e946984362ee19ed4533d86451f7fb6`. Compilation and Detekt passed. Artifact 18001977869 verified against `sha256:48ae9d785cc88c8c8fb1b3211d01886c391fb84c4bc143af34f0263af4a231e7`. XML replay confirmed 58/58 required tests with zero failures, errors or skips. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- remoteCopyDeathPreservesPartialAndAllowsFreshRetry passed in 2.681 seconds. After confirming a separate PID and lock contention and registering Binder death notification, command 5 kills the debug peer after syncing 106 of 212 public fixture bytes. The surviving process observed death, reacquired the lock and rejected the partial copy without target files or alias. A separate retry restored the exact Room row with a new alias and preserved both source and partial bytes.
- Run #153 stopped at Detekt. Extracted the copy helper and named the fixture size. Run #154 exposed nested locking during retry. The test now releases the transfer lock before database activation. Lock enforcement remains unchanged. Local verifier regressions passed (7 XML, 10 ARM64 transcript).
- Scope is a private local file and surviving test process. Cold application restart, document-provider transfer, physical device recovery, independent freshness and power-loss durability are unproven. Production HOLD.

## F5.09D — Cold restart of the test application

- [Run #157](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52176569874/job/161343905133) tested `b6abf7b82173883223e4584825fdef9a93dac110`. Compilation and Detekt passed. Artifact 18003416346 verified against `sha256:b34717eabd9e6896aec6647342c72e3575183e24e064f97f2baa1f9019d6b84d`. XML replay confirmed 58/58 named cases with zero failures, errors or skips. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- Two additional isolated invocations of remoteCopyDeathPreservesPartialAndAllowsFreshRetry passed (one case per invocation, no change to suite count). See cold-copy-stage.txt, cold-copy-resume.txt and cold-copy-result.txt. After the peer died mid-copy, stage persisted its own PID (8480) and returned. The emulator harness force-stopped the package, checked process absence and read the PID marker before restarting instrumentation with the same random directory identifier.
- Resume required a different PID. It verified the 212-byte source and 106-byte partial file, rejected the partial without creating target files or a key alias and recovered the exact synthetic Room row via a separate retry. Both original files remained unchanged.
- Run #156 closed the emulator before the new check. The study branch now invokes cold_copy.sh inside the emulator lifetime. This is a clean instrumentation exit followed by force-stop and a cold process start, not a simultaneous crash of both processes. No device reboot, document-provider transfer, physical device recovery, independent freshness or power-loss claim. Production HOLD.

## F5.09E — Android MediaStore Downloads transfer

- [Run #158](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52181890574/job/161361088259) tested `bfb94adf5993866cc8c77a51b9949e8d7f0fbbf6`. Compilation and Detekt passed. Artifact 18005267325 verified against `sha256:7ee071307be16e8d6ec71ab21b334c6d5151642b8e7a8af84e18ee69cf28c25a`. XML replay confirmed 59/59 required cases with zero failures, errors or skips. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true. The separate cold-copy force-stop regression passed.
- downloadsProviderRejectsPartialAndDeletedThenRestoresComplete passed in 3.496 seconds. The test uses ContentResolver streams and uniquely named pending Downloads rows owned by the test app. It rejected a 211-byte prefix and observed FileNotFoundException for its deleted URI. Neither attempt created target files or a key alias. A separate complete 212-byte synthetic export restored the expected Room row under a new alias. Inputs were checked for byte preservation before cleanup. Each provider deletion had to remove exactly one row.
- Local verifier regressions passed (7 XML, 10 ARM64 transcript). This does not cover the interactive Storage Access Framework picker, persisted URI grants, third-party providers, physical device transfer or ARM64 runtime. Independent freshness and power-loss durability remain open. Production HOLD.

## F5.09F — System document picker and read grants

- Added a non-exported disposable test activity for ACTION_OPEN_DOCUMENT. The cancellation test waits for DocumentsUI, sends Back and checks the result and persisted URI set. A separate synthetic document reference must be rejected even when its Intent advertises read access without an actual grant. No personal files are selected. Successful selection, grant revocation and physical-device transfer remain open.
- The required matrix now contains 61 cases. Local XML checks passed 7/7 and transcript checks passed 11/11. Fixed an invalid sha259 call and output field introduced during previous test-count edits. A new CLI regression writes JSON and verifies transcript_sha256 against the exact synthetic input. Earlier parser-only results do not prove successful CLI evidence generation. No new ARM64 runtime evidence.
- Run #159 stopped at Detekt. Run #160 exposed premature Back dispatch before DocumentsUI was ready. The test now waits for an active, idle picker window.
- [Run #161](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52231204028) at 4c55f42bf1fc50c71e2fa663a8a4abf5b66c3e0a passed compilation, Detekt and both picker cases on 16 KiB. Artifact 18024717621 matched SHA-256 4a2426b538c109830fa4b4d24c1f240dd8cf9666f73021ec89906b620bd6a592. Overall 60/61. Logcat recorded lowmemorykiller killing journal_probe PID 7142 before remoteDeathDuringAuthenticatedWritePreservesEvidence found its expected staging file.
- af9fe4f0ad0c8a64dc92d3a8ff9deab66accf9b7 requests 4096 MiB guest RAM for this study only and logs MemTotal. [Host regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52232882085) passed all 15 programs at that commit. No test relaxed.
- Run #162 attempt 1 aborted after 22 results. Logcat recorded SIGSEGV in system_server (PID 567). Root cause unresolved. Monitor for recurrence.
- [Run #162 attempt 2](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52260957252/job/161621004839) on unchanged commit efb4ddc073486151b03d038e11cf4fa995e2af3a passed compilation, Detekt and cold-copy recovery after force-stop. MemTotal 4014392 kB, PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true. Verified artifact 18036763517 against sha256:eebec709ddf0bb48ca1a5fb1a34b76cfaeb6931f60b9ad8e17bc9fbdbeddc4dc. XML replay confirmed 61/61 named tests with zero failures, errors or skips. [Host regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52233226817) passed all 15 programs on the same commit.

## F5.09G — Select synthetic document and release read permission

- [Run #164 attempt 2](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52271117808/job/161657234592) tested 974857d1946e822fe3e42f6a4d3fb164be332c31. Compilation, Detekt, CI exact XML matrix (62 cases including three picker cases), 16 KiB runtime and both cold-copy phases passed. Artifact 18041767756 metadata matched the upload log digest sha256:5c9857ef2dcdd00594160cab2f9c2ab29fddd42b24c7b1820b40c84c432b8ad8. No independent local archive replay for this attempt. Local verifier checks passed 7 XML and 11 transcript tests.
- DocumentsUI selected the unique public synthetic Downloads file. The test read matching bytes with a persisted read grant, released it after task removal, required SecurityException on reopening the document URI and verified unchanged source bytes via the owner URI before cleanup. External revocation, provider failure during import and physical device transfer remain separate.
- Run #163 reported a system crash, then a cancellation timeout on retry. Back navigation is now bounded and restricted to the active picker. Run #164 attempt 1 passed the matrix but hit DeadObjectException starting subsequent instrumentation. Emulator instability remains under investigation. Production HOLD.

## F5.09H — Read grant loss during segmented import

- Added `revokedGrantDuringSegmentedImportPreservesExistingDatabase` to the required Android matrix (63 identities). It uses the actual system picker and an app-owned public synthetic Downloads export, reads and closes the first half, releases the persisted grant, waits for temporary access to disappear and requires SecurityException when reopening the document URI. This deliberately does not assume revocation invalidates an already-open descriptor.
- A separate encrypted Room database is initialized with a synthetic row before the import. The test requires the fresh restore target to remain empty without a Keystore alias, retained original database/envelope/marker bytes to be identical, original key alias and row to remain readable, and the original export to remain unchanged.
- [Run #165](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52279860289/job/161677206968) tested `2552275a9e3ef5b10b3b523200507196bded78b7`. Compilation, Detekt, verified x86_64 16 KiB runtime (PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true), exact CI XML matrix and cold-copy force-stop recovery passed. Downloaded artifact 18042914185 independently matched SHA-256 `9e4188fd1b4741394ea0f0a56f41f728f7f5cf68891ed64982e2909146ac27c9`. Local XML replay confirmed 63/63 named tests with 0 failures, errors or skips; the new case took 9.437 s. Local verifier regressions: 7/7 XML, 11/11 ARM64 transcript. No new ARM64 runtime evidence. This proves neither externally triggered revocation nor behavior of an already-open file descriptor, nor physical device or power-loss durability. Production HOLD.

## F5.09I — Explicit retry after read grant loss

- Added `reselectedBackupRestoresFreshlyAfterReadGrantLoss` as Android case 64. After reading a prefix and releasing the persisted grant, the old URI must refuse reopening. The actual picker is reopened for the same uniquely named synthetic document and a new read grant is required. Retry reads all bytes from byte zero, verifies the original public export and invokes the fresh-key restore checks (damaged input and wrong secret rejected, expected row present, local key distinct, wrong-key preflight denied). The prior partial buffer is never used for restoration. The owner URI is checked unchanged and all acquired persisted grants are released during cleanup.
- Local verifier tests passed 7/7 XML and 11/11 ARM64 transcript. Detekt stopped [run #166](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52282543016) on `ed9dcdc34b737c6c175377a96b963f3ec9cf203e`. NestedBlockDepth flagged withReselectableBackup before instrumentation. Extracted grant cleanup without suppressing the rule.
- [Run #167](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52286924416/job/161700615629) passed compilation, Detekt, the exact 64-case matrix and cold-copy recovery after force-stop on `da57ce10e7863836d3fe343b67e6fc0b2b7f6056`. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true. Downloaded artifact 18047267563 matched SHA-256 `42c22186834cfe68c1bb360df7eef95e09ac564ccfbb40d31d44eef6b85b2c6b`. XML confirmed 64 tests with zero failures, errors or skips. The reselected backup case passed in 14.401 s. This is a controlled test-only retry, not an implemented production import UI, external provider revocation or physical transfer. Production HOLD.

## F5.09J — Android reliable pipe transfer errors

- Run #168 stopped at Detekt LargeClass. Extracted stream and Downloads helpers without changing the rule. [Run #169](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52290716721/job/161713335900) passed compilation, Detekt and cold-copy recovery after force-stop at `d55ccc7a0101a9e9064b6a437b83e6e57070b710`. PAGE_SIZE=16384, linker_compat=false, pm_compat_disabled=true.
- Downloaded artifact 18047318771 matched SHA-256 `9646715ca1f14fab089d664fb95807be4b34953c260e6f96a3f35d40bc7c4648`. Local XML replay confirmed 65/65 named cases with zero failures, errors or skips. Local verifier suites passed 7 XML and 11 transcript tests.
- reliablePipeFailureBlocksRestoreUntilFreshRead passed in 2.294 s. Android closeWithError after half and all synthetic bytes caused the bounded reader to reject each transfer. The destination remained empty without an alias. A fresh MediaStore read restored the expected row. Original database, envelope and marker bytes matched and the original row reopened. The fault was injected on an in-process reliable pipe. External provider crashes and physical ARM64 transfer remain unverified here. Production HOLD.

## F5.09K — Provider process death during an open transfer

- [Run #170 attempt 3](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52292984852/job/161736909570) at `1d087ebb3f13a2da0ed141b4e112d0ea4582e988` passed compilation, Detekt, 16 KiB emulator tests and cold-copy recovery after force-stop. Artifact 18051177912 matched SHA-256 `0ca67e6a8723ca01b5afaef6f418420bc07ce343f638418d901d45d0c97caf8d`. Isolated XML replay confirmed 66/66 required identities with zero failures, errors or skips. Local verifier suites passed 7 XML and 11 transcript tests.
- The non-exported debug provider ran in a distinct PID. After reading 106 synthetic bytes the client observed Binder death and a stream IOException. The fresh target remained empty without a key alias. A separate MediaStore read restored the expected row while the original encrypted files and row remained intact. The new case passed in all three attempts. Third-party providers, physical ARM64 transfer and power loss remain outside this evidence.
- Attempt 1 passed 62/66 with four picker failures, memory pressure and a search process crash. Causality remains unresolved. Attempt 2 passed 65/66 with SIGSEGV in com.google.android.documentsui PID 2671 during selection. All attempts used unchanged code. Picker stability remains open. Production HOLD.

## F5.09L — DocumentsUI selection stability

- The picker fixture waits for one second of UI inactivity within the existing 15-second selection budget, then checks the active package and reacquires the unique synthetic filename before clicking. Focus diagnostics are included. No test retry was added.
- Run #171 stopped at Detekt ReturnCount. Combined the missing-node and package guards without relaxing the rule.
- [Run #172](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52302264750/job/161751812513) passed on the first attempt at `1e0adb3247fbdc5250075713a9361035a5b8df73`, including detektFoundation, Android compilation, 16384-byte emulator pages and the cold-copy check after force-stop. The connected XML reports 66 tests, zero failures, errors or skips. Artifact 18054366180 matched uploaded SHA-256 `26618d0fbd9909fbc27fb5ef388c47d91bf5997bf935583e727e9cac0dc58ca7`.
- One passing run cannot establish that the earlier native DocumentsUI crash is resolved. Physical cross-device transfer and interruption around the actual policy reset remain open. Production remains on HOLD.

## F5.10 — Interrupted synthetic policy reset

- Host [regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52307980796) passed 15/15 programs on e50d250. Android #173 stopped before instrumentation at Detekt TooManyFunctions. Extracted the policy interruption helper without changing thresholds.
- [Android #174](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52328189614/job/161840113627) on d84e2406161c8e37d8fa20a3e4fac110d62206ad passed Detekt, compilation and the 16384-byte emulator suite. Downloaded XML confirmed 67 tests with zero failures, errors or skips including remoteDeathDuringPolicyResetBlocksWritesUntilReview. Artifact 18062889941 matched upload SHA-256 4954c82fc857787a22b3b1e0d7dc1713e9c16c05319f945f170aa50bd6e0b73b.
- After import denial the peer dies with synthetic consent, token and schedule still pending. Under the reacquired lock the caller verifies DB_VERIFIED, retries the reset, checks idempotence and records POLICY_RESET. Both slots remain intact and writes stay blocked. This exercises a disposable policy file only. OS permissions, actual scheduling, power loss and independent freshness remain outside this evidence.

## F5.11 — Peer death after policy persistence and drift before completion

- Tested 070054e43ee8e847d60eff5caaf85b1969a90011. [Host](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52332195065) passed all 15 programs. Local ARM64 transcript verifier tests passed 11/11.
- [First attempt](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52332301257/job/161854227708) crashed before the new case. Artifact 18067495006 records SIGSEGV in libart.so Class::IsInSamePackage during encryptedRoundTripAndWrongKeyPreserveRecords. Root cause unresolved.
- [Same-SHA retry](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52332301257/job/161861795236) passed Detekt, compilation, 16384-byte emulator tests and cold copy after force-stop. Artifact 18067167949 matched SHA-256 ce268dc6f8178b6bf63d08ac58252a7e4d6fc41a08a686832672d4d29be67527. XML matched all 68 required identities without errors, skips or failures.
- The peer dies after reading back the blocked synthetic policy while the journal still says DB_VERIFIED. After retry and POLICY_RESET, re-enabling synthetic settings prevents the completion callback from running. Journal bytes and both slots remain unchanged and writes are denied. No power-loss, OS permission, physical ARM64 or independent freshness claim.

## F5.12 — Policy drift after COMPLETE

- The synthetic two-slot admission callback now reads policy under the owner lock on each eligible write. With an injected matching anchor the replacement accepts a control row. After drift both the existing adapter and one using a reopened authenticated journal reject writes before database preflight. Both slots and journal bytes are preserved and the final row sets are checked. This is a same-process reopen, not production wiring or independent freshness.
- #176 failed byte comparison across intervening integrity opens. Moved those opens after the comparison and retained the row and byte checks. On 40d92cdf986f4c9001f50b25313017c80c929186 [host regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52340554873) passed 15/15. Local transcript verifier passed 11/11.
- [#177 attempt 1](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52340689248/job/161882967130) passed the new test but selectedBackupLosesAccessAfterReadGrantRelease timed out with picker focused=false. Picker instability remains open.
- [Same-SHA retry](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52340689248/job/161891068447) passed Detekt, compilation, 16384-byte emulator tests and cold copy after force-stop. XML matched all 69 required tests, zero failures, errors or skips. Artifact 18069884080 matched SHA-256 9beb803f38b4ae026527514c22e0afeb78854d8a346fe5fa8755d4ffae2abdb0.

## F5.13 System picker

The fixture waits for a populated DocumentsUI window with the same ID across an idle interval and reacquires the unique synthetic entry before selection. Run 52349728955 stopped at Detekt. Extracting the window predicate preserved the limits.

At e07cc4b, host run 52350870213 passed 15/15 programs. Android run 52351064310 attempt 1 passed all three picker tests before system_server (HeapTaskDaemon) crashed with SIGSEGV. Attempt 2 passed Detekt, compilation, 69 distinct XML cases with zero failures, errors or skips on the 16 KiB emulator, and cold copy recovery after force-stop. Artifact 18074744088 matched SHA-256 17042a31a8357108f75f220a4e55a87c48094c5f2dfd431bd0e610127670ed1e. The system crash remains unexplained. A passing retry cannot establish long-term picker stability.

## F5.14 Staging and write failures

Android coverage includes journal I/O failure after staging sync, remote interruption while holding the lock, preservation of malformed recovery artifacts and failed provider reads. The Linux encrypted staging model separately exercises injected I/O errors and process exits at 15 checkpoints, including failures around sync and replacement.

Commit 3ea10b9 adds missing and truncated new.bin after intent:dir_synced and before the pointer switch. Both anchor inputs must yield BLOCKED, preserve surviving files and prevent restaging or switching. Local synthetic run of python -m unittest test_encrypted_stage_study passed 13/13. This covers the host model only. Physical storage faults and power loss remain unverified.

## Later F5 boundaries

- Isolated database switch/reopen with old and replacement generations retained, explicit authenticated evidence and injected trust only for test controls.
- Controlled failed writes, malformed or missing staging and interrupted policy reset; verify no evidence deletion, no silent initialization and no stale writes.
- Cross-device backup recovery using synthetic data, with fresh device key lifecycle and explicit recovery review. Do not equate any synthetic test with an independently trusted freshness provider.

F6 and production release remain separate gates.
