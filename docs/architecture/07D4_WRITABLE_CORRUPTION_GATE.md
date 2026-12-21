# 07D4 — writable Room corruption gate

Status: design review, implementation and runtime evidence pending. Synthetic candidate only. Native provenance HOLD is independent and remains in force.

## Exact source review
SQLCipher Android 4.22.0, revision 3645fc3dd799365fffa611a16132887f479a0631:
- [SupportHelper.java](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/java/net/zetetic/database/sqlcipher/SupportHelper.java): the current factory's internal helper supplies no explicit corruption handler.
- [SQLiteOpenHelper.java](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/java/net/zetetic/database/sqlcipher/SQLiteOpenHelper.java): byte-array constructor accepts a handler; opening writable uses a create-capable flag; readable open may fall back to read-only; obsolete-version deletion is reachable if minimum supported version is positive.
- [SQLiteDatabase.java](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/java/net/zetetic/database/sqlcipher/SQLiteDatabase.java): native corruption path invokes the configured handler before an open retry. The handler must terminate the failing operation, not return normally.

## Candidate implementation contract
1. Retain the current exclusive lock, state classification and read-only preflight. Existing-database access must also require existing file identity and never silently use the initialization route.
2. Evaluate an original, narrow SupportSQLiteOpenHelper adapter around the pinned native helper. Supply a non-destructive handler that raises a dedicated recovery-required exception; use zero minimum supported version; prevent destructive fallback/migration and version-zero creation for existing READY state. Do not silently downgrade an existing writable request to readable mode. Review exact AndroidX interface version before coding.
3. Keep key bytes scoped to the adapter lifetime, close every handle before releasing lock, and zero copies after use. Preserve existing sidecars and envelope; no deletion, re-key, replacement or automatic repair. Do not log secrets or raw record data.
4. Account for create-capable native helper flags: recheck the expected file before opening, and establish separate proof that a missing existing file cannot be implicitly recreated. Cooperative lock is not a defense against arbitrary external file replacement; document residual TOCTOU and evaluate direct non-create native open if necessary.

## Positive runtime acceptance (disposable synthetic data)
- Existing healthy database: create via authorized initial path, insert, close, reopen via new adapter, read and update; confirm exact schema and preserved envelope/marker.
- Force corruption after initial preflight in a controlled test seam, before writable open. Assert dedicated handler invocation (not just preflight rejection), recovery result, no Room create callback, no automatic retry/recreation, and exact before/after hashes of damaged primary and existing envelope/marker. Keep a test-only hook for observation, never for production.
- Test explicit missing-existing-file case after preflight; reject without recreating the database. Verify state and bytes of remaining evidence.
- Test version mismatch/user_version zero route without destructive migration or schema recreation. Treat unproven behavior as an open gate.
- Test non-corruption errors separately (e.g. unavailable storage) without labeling every failure corruption. Verify all handles and locks are released and all prior synthetic tests still pass.
- Run isolated candidate tests on 4 KiB and 16 KiB environments after changes. Verify strict graph, static checks and positive test XML. Production dependency graph unchanged; no real records.

No release acceptance by design alone. If the vendor interface cannot provide the required fail-closed path, retain HOLD and evaluate a non-creating native adapter instead of weakening guarantees.
