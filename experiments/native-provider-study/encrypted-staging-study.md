# 07D8 — encrypted staging and interrupted switch study

2026-12-22. Base 0832c184fa3b89e2097ee2cac2636768696a201e.
Draft PR #5. Host-only synthetic fixture. RELEASE HOLD.

## Scope and design

The fixture creates exactly two known synthetic byte strings, sealed with
separate random AES-256-GCM keys and 12-byte nonces. Associated data binds
the study domain, transaction ID and generation name. A distinct random
metadata key authenticates a fixed-domain pointer and intent with HMAC-SHA-256,
binding the transaction and both exact ciphertext digests. The caller retains
keys and expected ciphertext in memory. This is a toy authenticated identity
binding, not a production journal format, key envelope or 07D7 integration.
The initializer validates the fixture and creates only an absent directory.
No real backup, SQLite, Room, Android Keystore or user data.

Sequence under exclusive Linux fixture ownership:
1. Create old encrypted generation and authenticated pointer.
2. Stage new ciphertext to a new temporary file, fsync, rename, fsync directory.
3. Re-read and authenticate both generations; require explicit confirmation
   and external BEFORE_SWITCH anchor; re-fsync staged file and directory.
4. Write authenticated intent through new temp, file fsync, rename and directory fsync.
5. Switch only active pointer using the same operation sequence. Retain both
   generations and intent. Inspect without mutation; no app activation,
   destructive cleanup, automatic rollback/resume or reset of runtime policy.

Observed states: ORIGINAL, STAGED, REVIEW_OLD, REVIEW_NEW and BLOCKED. Any
unexpected temporary file, missing mandatory file, mismatched marker, ciphertext,
pointer or intent, unknown anchor or invalid path blocks classification. A
STAGED result means valid bytes were observed and is not proof of durable
storage; before a newly confirmed switch the adapter re-fsyncs the stage.
An AFTER_SWITCH anchor rejects earlier observed states and refuses writes.
This is explicitly an external **in-memory test input**, not a persistent,
independent, hardware-backed monotonic anchor. Rolling back it as well as
the fixture makes a replay indistinguishable from the original state; the
test documents this limitation. A production threat model must resolve it
or explicitly constrain it. Do not equate REVIEW_NEW with restore success.

## Fault matrix and results

Three operations (new ciphertext, intent, active pointer), each with five
checkpoints: before creation, after physically writing a partial prefix,
after file fsync, after rename, after directory fsync (15 points total).
At each point a separate Linux fork child actually exits via os._exit(73),
and its parent observes files without writing. At every boundary also
inject ENOSPC and EIO exceptions (30 cases). Four supplementary simulated
syscall failures via mocking fsync/replace for staging and switching. These
are fault injection, not genuine exhausted storage or device power failure.

Expected read-only observations before any later anchor:
| Operation | before | partial | file synced | renamed | dir synced |
| --- | --- | --- | --- | --- | --- |
| New generation | ORIGINAL | BLOCKED | BLOCKED | STAGED | STAGED |
| Intent | STAGED | BLOCKED | BLOCKED | REVIEW_OLD | REVIEW_OLD |
| Pointer | REVIEW_OLD | BLOCKED | BLOCKED | REVIEW_NEW | REVIEW_NEW |

All cases preserve exact old ciphertext bytes. When a complete candidate
exists, its bytes also match. Read-only inspection leaves directory contents
unchanged. Known fixture plaintexts and raw keys not found in inspected file
bytes. Normal switch retains old/new ciphertext and authenticated intent;
repeat switch or retry with incomplete temporary file is blocked. Tests
also reject tampered data, altered metadata, missing intent, wrong fixture,
unknown anchor, symlink, unconfirmed switch, existing directory and writes
with a later anchor. Byte scans do not establish comprehensive confidentiality.

## Host verification

After execution environment restart restored the prior commit's study sources
from GitHub, reconstructed 07D8 source and reran consolidated tests. Host
Python 3.12; preinstalled cryptography 50.0.0; OpenJDK 21.0.13.1. Command:

    python -m unittest -q test_encrypted_stage_study test_backup_jvm_study test_backup_manifest_study test_recovery_journal_study test_backup_envelope_study test_recovery_decision_study test_restore_swap_study test_restore_contract_model

61/61 PASS (12 new, 49 prior regression), 8.176s; no skips or failures.
15 real subprocess exits + 30 injected boundary errors + 4 simulated syscall
failures are subcases within the 12 new tests, not extra unit-test counts.
No dependency install, cloud CI or Gradle required.

## Limits and next step

No device power loss, actual storage exhaustion, Android filesystem,
cross-process concurrent writer, real DB/WAL, key generation persistence,
key recovery, actual safety-copy restore, portable restore, no persistent
anchor or runtime reset. Exclusive fixture control is assumed; path
checks are not secure against concurrent path replacement. Memory cleanup,
filesystem behavior, app-private access and Android lifecycle remain open.
The prior ARM64 16 KiB runtime, independent review, final notice/SBOM,
migration/lifecycle and OEM backup gates remain open.

Next: define a restart-safe state and key custody design for Android and test
a narrow Kotlin/JVM recovery state adapter, including idempotent runtime
policy reset, startup gating, and locking. Review anchor rollback assumptions
before representing any state as ready. No production integration or merge.
