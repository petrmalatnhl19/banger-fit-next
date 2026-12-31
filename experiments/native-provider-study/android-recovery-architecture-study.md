# 07D9 — Android recovery architecture and host startup gate

2026-12-22. Base dc17dff10379022e6b791be759e249507dd90a3c. Draft PR #5.
Proposed adapter contract, synthetic JVM study only. Production HOLD.

## Existing contracts and placement

Read SECURITY.md §7, docs/architecture/07D4_LOCAL_STORAGE_SECURITY.md,
JournalExclusiveLockCandidate.kt, JournalKeyLifecycleCandidate.kt,
JournalIntegratedBackendCandidate.kt, and encrypted-staging-study.md.
The existing candidate has a process-local gate plus stable file lock,
existing-only factory and pending/ready key lifecycle. Reuse these reviewed
concepts, do not introduce a competing database owner or quietly change
the established initialization logic. The recovery gate belongs above
persistence/data in the app composition root; it must short-circuit all
ordinary repository access until verified under the same ownership.
The study does not modify Kotlin, Android, Gradle, native dependencies,
production wiring, manifests or workflows.

## Key custody and persistence proposal (review required)

| Artifact | Proposed custody / constraint |
| --- | --- |
| Portable recovery secret and per-export DEK | SECURITY §7 independent portable envelope, no local DB key; explicit user-selected input, no automatic cloud or logs. |
| Old DB generation | Retain existing DB and matching authenticated wrapped random key until verified recovery and separate authorized retirement. |
| New DB generation | Fresh random DB key, separate generation-bound authenticated envelope using a reviewed Keystore wrapping purpose; not the source-device DB key. |
| Staging key | Separate temporary encryption purpose; never plaintext files. Retain recovery evidence when ambiguous; cleanup requires reviewed rules. |
| Journal authentication | Separate Keystore-protected authentication purpose or wrapped metadata key; bind transaction, exact old/new generation and key identities, schema, phase, intent and context. |
| Expected journal progress | Independent trust anchor required to claim rollback detection. No persistent or hardware monotonic anchor chosen here; if missing, mismatched or untrusted, block. |

Do not imply all Android devices offer hardware-backed keys or that Android
Keystore solves journal rollback. Keystore key material is designed to be
non-exportable; hardware support/authentication and invalidation behavior are
device-specific and require verification. Use app-private backup-excluded
storage, separate explicit cloud/device-transfer exclusions and real OEM tests.
An allowBackup flag alone does not establish device-to-device exclusion.
Never create new key material to open a missing/corrupt existing generation.
Keystore aliases, envelope identifiers, and generation paths must be
validated under exclusive ownership; no user-controlled path. No recovery
secret or raw DB key exported, no secret/record/path in diagnostics.
Do not place real secrets in this host study.

Official references checked:
- https://developer.android.com/privacy-and-security/keystore
- https://developer.android.com/identity/data/autobackup

## Startup and quiescence contract

Enter runtime deny-by-default before any ordinary DB/Health/notification
worker access, independent of restored preference values. Acquire the
same stable lock identity for recovery, startup checks, key operations,
normal DB use and commits by background jobs. Process-local coordination
alone is insufficient; reuse reviewed file-lock candidate with explicit
cross-process and device tests. Treat busy as a safe retry state,
not permission to instantiate a second repository. Close and quiesce all
DB handles and background activity before switch; cancellation requests
alone are not proof that in-flight commits ended. Use generation/revision
tokens checked under the common gate at each future worker commit and reject
stale tokens; this worker adapter is not implemented here.

The host Snapshot combines storage classification, key observation,
authenticated journal phase, independently observed expected phase,
identity match and runtime policy observation. All are trusted adapter
assertions, not raw filesystem/user values. Any unknown, mismatch,
untrusted anchor or invalid pairing holds. Fresh is eligible only when
all absence is verified and runtime policy is blocked, never automatic
initialization. Existing data requires existing-only read-only preflight.
Pre-switch INTENT only offers review, never automatic replay. SWITCHED,
DB_VERIFIED and POLICY_RESET require explicit post-switch review before
advancing. After COMPLETE, re-verify the new DB and blocked policy.
Return CANDIDATE only; no ordinary database handle, input permission,
import enablement, cleanup or real activation is produced by this study.

Post-switch review sequence, under one shared gate:
1. Revalidate exact generation/key identity and read-only new DB.
2. Advance SWITCHED -> DB_VERIFIED via expected-phase operation.
3. Deny imports, clear runtime consent and sync tokens, disable schedules,
   verify runtime policy independently; retry converges if interrupted
   during partial reset. Actual OS permissions/notifications/zone/activity
   state require separate review and explicit opt-in; no automated start.
4. Advance DB_VERIFIED -> POLICY_RESET only after verification, then verify
   again before POLICY_RESET -> COMPLETE.
5. On restart after COMPLETE, recheck database and policy. Drift blocks
   instead of silently rewriting history. Retain both generations and keys.
   No auto cleanup, rollback, restore or authorization of app/worker access.

Atomic authenticated compare-and-advance of journal+anchor is a *mock
contract*, not an implemented persistence method. If only one is updated,
startup refuses to infer/repair the other. Any real solution must specify
recoverable write ordering, how it observes an independent anchor after
reboot and how it treats simultaneous rollback of all state. No claim
of persistent rollback protection, no automatic READY state.

## Test evidence

No Kotlin compiler or cached Kotlin compiler was found in the accessible
toolchains; the executable fallback is deliberately Java 17 instead of
untested Kotlin. Reused the retained JDK 17.0.21.1; no new dependencies
or downloads. Compile both study sources to a disposable directory:

    javac --release 17 -d "$TEMP_CLASSES" recovery-startup-jvm/*.java
    java -cp "$TEMP_CLASSES" RecoveryStartupStudyTest

12/12 JVM runner cases passed. The exhaustive matrix evaluated 8,820
combinations: 1 fresh eligible, 2 existing candidates, 1 pre-switch review,
5 post-switch review, 1 restored candidate and 8,810 HOLD. This is the
finite synthetic enum space, not product state-space coverage.
Additional cases: read-only startup; explicit authorization; invalid key,
identity, database; partial policy-reset retries (4); before/after phase
update interruption (6); split journal/anchor update (3); completed state
policy drift; idempotent completed review; nested and truly competing JVM
thread rejected by the same in-process gate. No real files, Android
Keystore, Room, WorkManager, process lock, durable journal, power loss or
real data. No Kotlin compilation. No independent audit.

Regression separately executed with preinstalled Python/cryptography and
Java 21 source mode:

    python -m unittest -q test_encrypted_stage_study test_backup_jvm_study test_backup_manifest_study test_recovery_journal_study test_backup_envelope_study test_recovery_decision_study test_restore_swap_study test_restore_contract_model

61/61 PASS (7.153 s). Combined 73 checks (12 JVM runner, 61 Python unittest);
no failures/skips. Matrix and fault cases are subcases, not counted as
additional standalone tests. No hosted CI or production changes.

## Next gate

Port the reviewed contract into isolated Kotlin with real compiler evidence
once available; evaluate generation-tagged commit gate and Android
Keystore lifecycle/alias identity, then design authenticated durable
journal+anchor recovery protocol. Do not select or claim a persistent
anti-rollback mechanism without review. Actual Room/Android integration
and cross-device backup/export remain open, plus ARM64 16 KiB runtime,
independent security review, notice/SBOM, migration/lifecycle and OEM
backup gates. No merge or release authorization.
