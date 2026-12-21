# 07D4 — non-destructive journal recovery policy

Status: technical contract only; application integration and acceptance tests pending. Applies to a local synthetic activity journal, without production wiring or real records.

## Principle

A failed database check must never automatically initiate creation, key replacement, deletion, migration or plaintext fallback. Recovery means preserve and diagnose, not promise restoration.

| Observed state | Application-facing state | Allowed next step |
|---|---|---|
| All artifacts absent, confirmed under lock | NOT_INITIALIZED | Explicit initial setup only |
| Verified existing journal or successfully initialized | READY | Read/write through protected adapter |
| Journal lock already held | TEMPORARILY_UNAVAILABLE | User-initiated retry of existing-only verification; bounded and no background retry storm |
| Partial or ambiguous artifacts, missing alias, invalid envelope, corrupted or inappropriate schema, failed authenticated preflight | RECOVERY_REQUIRED | Stop opening for writes; preserve files and keys; explain journal is unavailable; existing-only verification after cause addressed |
| Ordinary SQL operation error without corruption callback | OPERATION_FAILED | Fail action; no new key or database; reopen under lock only when safe |
| Other I/O or platform error of uncertain cause | UNAVAILABLE_UNCLASSIFIED | Fail closed; keep diagnostics coarse; do not claim corruption or absence |

The current candidate deliberately maps read-only preflight SQLite exceptions to a conservative recovery-required exception. This does not distinguish every transient disk error from corruption. The public message must therefore describe inability to verify the journal rather than assert physical corruption. Narrower classification requires evidence of the original failure category; do not introduce a catch-all that retries or permits initialization. Cancellation and fatal process errors must not be swallowed by a general recovery wrapper.

## Retry and recovery boundaries

- Initial creation is a separate explicit action, never invoked from a retry or failed open.
- No automatic destructive repair, no backup restoration in place. If recovery is eventually available, operate on a separately verified copy with explicit approval and an independently audited restore design; preserve the original until the replacement has been validated.
- Outside the journal, unrelated app functions should remain available wherever they do not depend on unavailable data.
- Display stable state identifiers and translated, non-technical messages. No raw exception messages, paths, record contents, key data, or sensitive identifiers in diagnostics.
- Retain the existing lock, marker, envelope and primary/sidecar files unchanged on detected unsafe states. No export of raw secret; user-authorized encrypted portable backup remains a separate future feature.
- No permanent guarantee that lost Keystore keys can be recovered.

## Acceptance criteria

Use synthetic tests: verify fresh/ready/hold states map correctly; contention is temporary and can only verify existing; a native corrupt callback maps to recovery while ordinary SQL errors remain operation failures; unavailable storage retains all artifacts; cancellation propagates; action-level retry cannot enter fresh creation; no confidential details in UI state. Validate user-visible message mapping later with the approved UI phase. Test both supported page-size configurations and final release wiring only after native provenance and license gates are satisfied.

## Evidence already available

Runs 90, 94, 97, 98 and 99 verified read-only rejection, durable boundary/process ownership, non-create writable opens, actual native corruption callback, ordinary SQL error recovery and 16 KiB revalidation (see corresponding audit files). These do not prove arbitrary mid-write/power-loss recovery, actual low-disk conditions or portable restoration.
