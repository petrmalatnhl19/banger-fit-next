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
