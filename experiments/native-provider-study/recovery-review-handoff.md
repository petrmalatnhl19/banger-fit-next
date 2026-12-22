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
