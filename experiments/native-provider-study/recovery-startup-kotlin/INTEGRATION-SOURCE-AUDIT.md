# F1 source audit (partial)

Inspected exact source at 1e0d8a9f83c561e48771fd0d9910c3c15aad71b4 on 2026-12-22.

- app/src/main/java/cz/banger/fit/next/MainActivity.kt: PreviewRoot, AppShell, no database construction or injection in this file.
- core/data/src/main/java/cz/banger/fit/data/JournalDatabase.kt: Room v1, synthetic instrumentation only by documented intent.
- Same directory JournalDao.kt and RoomJournalRepository.kt: suspend insert/delete and listBetween; no generation fence at repository boundary.
- tools/sqlcipher-candidate/fixtures/JournalExclusiveLockCandidate.kt: static process ReentrantLock, nonblocking stable file lock, nested acquisition rejected, synchronous callback.
- Same fixture directory JournalIntegratedBackendCandidate.kt: synthetic-only directory and alias restrictions; existing-key preflight, Room handle closes before lock release, secret array cleared in finally. Existing verification uses writableDatabase after read-only preflight, not a fully read-only lifecycle.
- JournalKeyLifecycleCandidate.kt: exact fresh/ready classification, pending before creation, explicit first-initialization permission, otherwise HOLD.

Design constraints: do not nest the non-reentrant ownership protocol. Do not hold a thread-affine ReentrantLock across arbitrary coroutine suspension or expose a DAO/Room handle outside the ownership lifetime. Generation validation and commit must share the same ownership interval. Choose and test a coroutine-compatible adapter before production wiring. No second database owner. Preserve existing-only semantics and synthetic scope.

F1 remains OPEN: complete worker/manifest/build graph and remaining fixture inspection; no exhaustive writer inventory or runtime verification yet. F2 implementation not authorized by this partial audit. No application changes, no release authorization.

## Build and open-path follow-up

Inspected settings.gradle.kts, app/build.gradle.kts, core/data/build.gradle.kts, app/src/main/AndroidManifest.xml and fixture JournalExistingOpenFactoryCandidate.kt and JournalReadOnlyPreflightCandidate.kt at 15a6beb578622df10e51e6dd44eef62ab4be4dba. App has no direct core:data dependency; five Gradle modules included. Main manifest declares only launcher activity, disables allowBackup and cleartext; merged manifest and transitive dependencies not verified. Core:data uses Room and KSP; candidate provider not declared in inspected build file. Existing factory opens READWRITE without CREATE, rejects version mismatch, preserves corruption evidence, has no migrations. Preflight opens READONLY, rejects sidecars and empty files, checks cipher/SQLite integrity and readable schema. Conservative sidecar rejection needs recovery tests; do not silently delete sidecars. F1 source mapping sufficient to design isolated F2 prototype, but exhaustive writer inventory and merged manifest remain open before production integration. No runtime tests in this audit.
