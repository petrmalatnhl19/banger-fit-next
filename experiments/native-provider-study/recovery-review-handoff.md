# 07D6 — Recovery and independent-review handoff

Date: 2026-12-22. Scope: synthetic database provider study; never real user data. Production HOLD. This document maps previously executed evidence; no new runtime tests were run. It is not independent certification.

## Exact evidence basis

- GitHub Actions run 116 (51008658848), tested head 029c6e9e7d70645074b6f74f533d8e021c7fbe05, job 157479106521.
- Re-downloaded artifact 17527091353 SHA256 a652c2b408ce417758290655061b2bb848abcc53ad78f1454a1eb88f82a0fab9 equals GitHub digest. Connected Android test XML SHA256 f8a05e86ea0eba605a808f7905c872ac539fb9b83772d719c933e5d3339df20c, 38 tests, zero failures/errors/skips. Emulator evidence SHA256 583ee31bd0999be001efa41f813c03e6dc506a8d5cf87e7d74e39fb240f5c42e, actual 16384 page size and disabled compatibility; x86_64.
- Provider-APK evidence SHA256 50a609146194ee9f4d010b76b74463dd5fffa394b1ebe595e38b339aed28e4b8; CI reports packaged SQLCipher SO SHA256 b5d24dca5e82f27e8cd03a47c9f5de60d4d0bef5bdd53f4626b3ab17a76a38a1. APK itself was not uploaded in run 116. Schema 1 JSON SHA256 dec085fde5c933cc8028e2bc6509f164fd750b1e0fb45227c1cf0281dbb01018; does not establish a version upgrade.
- Fixtures below were read at branch head and exact tested commit; their contents matched. The provider stage adds native identity checks in disposable checkout; fixture hashes are pre-staging source pins, not hashes of transformed test sources:
  - tools/sqlcipher-candidate/fixtures/JournalIntegratedBackendCandidateTest.kt: d6768e0da0feb26bc8dd3409ff5ce4f13c95e816
  - JournalCrossProcessCandidateTest.kt: 5a6697025eb7e6973902624b86f458f7867c124b
  - KeyLifecycleCoordinatorCandidateTest.kt: 53c3978e03e28c0ab9daa5f315d3e8716715ad42
  - KeystoreEnvelopeCandidateTest.kt: edff57f68e458e53da579731d86d6d5e1f9c00e1
  - JournalInitializationMarkerCandidateTest.kt: 33ca56df92b63005e72d3ad498e566ecaec381f8
  - EncryptedJournalCandidateTest.kt: 8b735cb74bc54eb55d3c22b92affd261fd590219

## Evidence coverage

| Review area | Actual passed testcase classes in run 116 | Scope and remaining question |
| --- | --- | --- |
| Encrypted persistence and native provider identity | EncryptedJournalCandidateTest (2) | Wrong key must preserve original bytes and correct key reopens record; sample identifier not exposed in inspected DB; HMAC check. Not a comprehensive confidentiality audit. |
| Process death and concurrency | JournalCrossProcessCandidateTest (4); JournalExclusiveLockCandidateTest (3) | Real separate PID terminated at lock, pending marker, wrapped key and ready marker boundaries; guard against competing/nested writers. Does not cover every filesystem/device failure. |
| Envelope and key material | JournalEnvelopeStoreCandidateTest (2); KeystoreEnvelopeCandidateTest (4) | Authenticated envelope/malformed input and wrong/missing alias behavior; atomic write; no automatic key regeneration. Not a backup restore or key rotation design. |
| File state and initialization marker | JournalFileStateCandidateTest (2); JournalInitializationMarkerCandidateTest (2) | Distinguishes absent/orphan/main and unknown states, durable transitions, preserves malformed evidence. |
| Integrated backend failure behavior | JournalIntegratedBackendCandidateTest (9) | Verified creation and restart; missing alias, pending marker, damaged header/page, unexpected WAL, missing file after preflight, version-zero existing DB, malformed schema and ordinary SQL errors. Assertions preserve relevant evidence bytes and avoid silent recreation. |
| Key lifecycle decision/coordination | KeyLifecycleCoordinatorCandidateTest (3); KeyLifecycleDecisionCandidateTest (2) | Explicit initialization, interruption and ready-state existing-only activation. |
| Repository CRUD/transaction behavior | RoomJournalRepositoryTest (5) | Empty state, ordering/deletion, validation, reopen, rollback. No assertion about a future schema migration or restore across device replacement. |

Total 38 distinct executed tests. All seven rows are study evidence only.

## Recovery semantics and acceptance register

**Fail closed is not restore.** Missing Android Keystore alias, tamper or interrupted initialization must not silently recreate database/key. The reviewed implementation preserves evidence and may require recovery. This is a safe failure state, not a guarantee of data recoverability.

| Gate | State | Required evidence before relevant release |
| --- | --- | --- |
| Exact corrected x86_64 encrypted Room behavior at 16 KiB | PASS (study) | Run 116; rerun only for material changes. |
| Exact corrected ARM64 Room behavior at 16 KiB | NOT_RUN | Suitable ARM64 target, actual page size, disabled compatibility, known test artifact and same suite. Prior standalone physical 4 KiB diagnostic is not equivalent. |
| No silent recreation after key loss or corruption | PASS (study) | Integrated and lifecycle cases above; independent review still required. |
| Explicit recovery user-facing contract | OPEN | Specify separate unavailable/corrupt, restore-required and fresh states; never offer destructive reset as automatic repair; preserve original evidence until explicit authorized action. |
| Backup export and restore | OPEN | Define a versioned authenticated backup, independently review key recovery design, validate tamper/wrong credential/incomplete backup handling, interrupted restore, and restoration across devices using synthetic records. Do not copy Keystore-bound key as if portable. No recovery feature claimed here. |
| Versioned schema migrations | OPEN | Schema v1 only in captured artifact. Before introducing a subsequent schema, provide non-destructive migration path and test old encrypted fixture -> new schema, failure rollback/no overwrite. No need to manufacture v2 merely for the test. |
| Key rotation and platform lifecycle | OPEN | Decide supported lifecycle and review Android Keystore configuration; test relevant app upgrade/device-replacement/invalidated-key behavior on supported targets. |
| Distribution/independent review | OPEN | See release-gate-audit.md; validate final resolved package inventory and notices, independent review of crypto settings, native supplier/build provenance, key lifecycle, logging and failure handling. |

## Independent review handoff

Review inputs: ci-build-evidence.md, release-gate-audit.md, notice-inventory.json, native-runtime-license-evidence.json, run116-release-candidates.json, source fixtures, exact provider-build script and recorded artifacts. Request explicit findings and pass/block decision for each gate, exact commit and tested artifact digest, and remediation evidence. Do not treat this self-prepared audit as independent review. Do not create paid infrastructure or use personal user data.

Next engineering step: record a portable backup/restore and recovery-state **contract** using synthetic data and explicit non-destructive semantics, then design tests before any production integration. In parallel planning (not parallel agent work), UI/design scaffolding can proceed independently on in-memory mocked state, but no real persistence, user-data migration or release authorization until relevant gates are closed. No more repetitive native builds or CI needed for this handoff. No production changes.

## 07D6 — portable restore sequencing contract — 2026-12-22

Read approved SECURITY.md section 7 (BANGER BACKUP v1), ARCHITECTURE.md section 9 and current repository guards. The approved design already defines independent recovery secret, standard AEAD/HKDF, bounded format, validated encrypted staging, explicit confirmation, verified safety copy before replacement, new local DB key, recoverable journaled swap and reset of runtime consent/import policy. No algorithm or architecture change proposed. Root app manifest currently declares allowBackup=false and explicit backup/data-extraction rule resources; device behavior remains a separate verification gate.

Added pure Python restore_contract_model.py and test_restore_contract_model.py (commits b5fe811a77de0c6f9ec675f5e701cd431c926501 and c56b9a789ee55355d5170b9218ee853238e66264); exact remote contents verified. Model only describes successful validation events and permitted sequencing, not their cryptographic, filesystem, or Android implementation. It distinguishes existing, independently verified empty and unknown destination; unknown enters REVIEW_REQUIRED. Steps: verify input authentication -> validate content -> authorize preparation -> quiesce -> verify safety copy or positively verified empty state -> verify new encrypted staged DB with new local key -> explicit final replacement confirmation -> durable swap intent -> commit swap -> verify open of new DB -> reset runtime policy -> finish. Preparation authorization and final confirmation are a proposed two-stage UX decision, intended to keep preparation reversible. No cleanup or implicit retry is available from either terminal state; any interruption at modeled boundary yields REVIEW_REQUIRED with recorded last phase and swap status. Active old data remains logically preserved; for a fresh destination this means no destructive operation exists. Import remains blocked. An event is an assertion by a future verified adapter, not proof the operation actually happened; the Python flags do not demonstrate physical preservation. Recovery/retry from durable journal must be designed independently, including ambiguous crash windows during actual I/O.

Local unittest 8/8 PASS, including loops over all other event choices at each reachable normal phase for both destination types and interruption at every modeled phase; no Gradle/Android/crypto/backup execution, actual restore or product implementation. This is a reviewable executable contract for synthetic states only. Next candidate task: define crash-safe swap journal protocol and non-destructive recovery proof with synthetic file fixtures, then evaluate the approved envelope implementation independently; no storage or cryptographic code in production before relevant review and tests. No new CI, no production changes; HOLD remains.

## 07D6 — synthetic generation-pointer interruption study — 2026-12-22

Added restore_swap_study.py and test_restore_swap_study.py (commits 94daa489f8ee9aa4c70148c87933e15b1b500f1a and a19f5052556dd2ff94eef61192514ac11ffab417); exact remote contents verified. Proposed single-pointer switch between two immutable generations, not multiple DB-file rename: fresh marked synthetic fixture only, exact known synthetic bytes, canonical pointer binds generation and SHA256, verified swap intent, exclusive temp file creation, fsync on written files, same-directory replace and directory fsync. Both generations and intent intentionally retained after switch. Read-only inspection classifies old/new active or uncertain state; no automatic replay, rollback, cleanup, key creation or deletion. This SHA256 pointer is only a fixture integrity check, not an authenticated storage protocol. Study assumes exclusive control and Linux local filesystem; no actual SQLite/Room, WAL, encrypted DB, Android Keystore or Android filesystem used. A qualified review must establish the actual locking, durable write, manifest authentication, journaling and recovery behavior on target systems; protocol not selected for production yet.

8/8 host unit tests PASS, plus earlier restore-contract regression 8/8 PASS. One test launches seven separate child processes that execute actual file operations then exit immediately with os._exit(73) at selected checkpoints: before intent, after intent-temp fsync, after intent rename (before directory fsync), after intent-dir fsync, after pointer-temp fsync, after pointer rename (before directory fsync), and after pointer-dir fsync. Observed states respectively ORIGINAL_ACTIVE, BLOCKED_INCOMPLETE_INTENT, REVIEW_REQUIRED_OLD_ACTIVE (three checkpoints), REVIEW_REQUIRED_NEW_ACTIVE (two checkpoints). Verified actual old/new payload byte preservation and read-only classifier for every case; normal completion also preserves both generations and intent and blocks rerun. Additional tests reject corrupt original, invalid/missing intent, invalid pointer, initialization into existing directory and unmarked fixtures. Process exit is not device power loss, nor proof of recovery success; no automatic resume or cleanup implemented. Existing database preservation under real device power loss, concurrency, disk-full/I/O failures, reboot and encrypted staging remain OPEN. Next: specify reviewed recovery decision rules for actual durable states and approved backup envelope; independent review and real-device validation still required. No paid resources or extra CI; no production changes; HOLD remains.

## 07D6 — backup envelope and recovery decision study — 2026-12-22

See [backup-recovery-study.md](backup-recovery-study.md) for the read-only post-interruption decision policy, SECURITY.md §7 mapping, candidate study-only wire encoding and verified test evidence. Added two isolated Python study modules and their tests. Host 31/31 PASS (15 new, 16 regression); no new CI, installation, Android restore or production implementation. Independent review, Android interoperability and authenticated durable recovery journal remain open. Production HOLD. Next: independent synthetic vector/JVM interoperability and manifest/journal review.

## 07D7 — backup interoperability and authenticated journal study — 2026-12-22

See [backup-interoperability-study.md](backup-interoperability-study.md). On host OpenJDK 21 source mode and Python cryptography, both synthetic payloads round-trip in both directions, Java checks the first 32 bytes of RFC 5869 A.1 output, and negative tests reject wrong key and damaged envelopes. Added bounded synthetic manifest validator and in-memory HMAC-authenticated journal observation model, with exact transaction/phase expectations and known old/new generation digests. 49/49 local tests PASS (18 new, 31 regression), no new CI or Android runtime evidence. Journal does not establish durable operation or prevent rollback of the trusted anchor itself. No production schema, DB or restore changes. Continue in draft PR #5, production HOLD. Next: isolated staging and durable recovery adapter design/fault tests; no actual Room integration or release before remaining gates.

## 07D8 — encrypted staging and interrupted switch study — 2026-12-22

See [encrypted-staging-study.md](encrypted-staging-study.md). New host-only fixture encrypts exact synthetic old/new generations with separate random keys; authenticated pointer and intent bind transaction and ciphertext digests. Requires a valid stage, explicit confirmation and external test anchor before switch, retains both encrypted generations, blocks invalid/partial state. 61/61 host tests PASS (12 new, 49 regression); 15 actual child-process exits, 30 injected ENOSPC/EIO boundary cases and 4 mocked syscall failures. Exact old bytes retained across all cases, complete candidate retained when present. No genuine device power loss/disk exhaustion or persistent trusted anchor; rolling back both disk and anchor remains undetectable. No Android integration, actual restore or CI. Production HOLD. Next: Android restart/key-custody contract, narrow Kotlin/JVM adapter and idempotent policy-reset/startup gate tests.
