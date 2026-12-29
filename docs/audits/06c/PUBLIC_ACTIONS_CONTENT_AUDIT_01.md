# Public Actions content audit — checkpoint 01

Date: 2026-12-29. Public repository, recovery study PR #5. Read-only content review; production HOLD.

Scope follows [run 198 and metadata inventory](RUN198_PUBLIC_HISTORY_PASS.md). Native Gitleaks version 8.30.1 Linux x64 release archive downloaded from the official [release page](https://github.com/gitleaks/gitleaks/releases/tag/v8.30.1); SHA-256 matched the published GitHub asset digest before execution. Default rule configuration, no repository/inline ignore exemptions, max archive depth 2, max decode depth 1, 50 MB target bound; redacted reports retained only during local review. No executable files from project artifacts run.

## Artifact snapshot: completed retained inventory

- All 104 non-expired artifact records from the prior paginated inventory were independently downloaded through the GitHub connector, and every archive's SHA-256 and exact compressed byte size matched the GitHub metadata. ZIP integrity and bounded expansion checks passed: 72,959,174 compressed bytes, 4,990 first-level non-directory archive members, 387,877,644 first-level uncompressed bytes.
- Native scan of the entire verified archive directory completed with raw exit code 42, 68 sourcegraph-access-token detections in two sanitized history reports only (34 each, artifact IDs 18186127319 and 18186967134). Exactly identical finding locations/rules to the initial 22-archive pilot. No other rule or archive produced a detection.
- Compared reported lines to the original sanitized report JSON. All matched 40-hex identifiers in commit, blob or recorded ref metadata. Deduplicated to 19 Git identities (16 commits, 3 blobs); independently queried GitHub's Git object endpoints and exact returned identity matched 19/19. All 68 locations classified as false positives. Confirmed credential findings in scanned artifact content: zero. No ignore rule or scanner configuration changed; raw result preserved locally.
- Scope is the specific 104 retained records listed at the inventory time, not future, deleted, expired or inaccessible records; scanner boundaries and binary, image/OCR and encrypted archive limitations apply. Not an APK security certification, license clearance or personal-data review.

## Logs: initial risk-spaced sample, not all runs

Selected 16 run records across Foundation successes, failures and host regression history, spaced across the available ordered inventory. One job-list retrieval unavailable; 15 non-skipped latest-attempt job logs retrieved and scanned (1,042,375 UTF-8 bytes). Native exit code 0, zero detections, no unavailable content among the 15 attempted logs. Selected job IDs:

- Foundation: 162826396018, 161329332047, 157362879737, 156414524402, 155837118225, 153751966928, 162831995150, 161657234592, 158471828651, 156478663183, 156345014066, 153758594020.
- Host regression: 162831462299, 161913650439, 161157744476.
- Run 51043751215 job list unavailable; not counted as inspected.

The 493 workflow run records in the original inventory are not equivalent to 493 individual log files; repeat attempts, multiple jobs, inaccessible and expired logs require separate accounting. Do not extrapolate the sample to all historical logs.

Next: target failed Foundation runs and prior attempts in bounded batches; retain sanitized counts and coverage. Complete external-log review, license/notice review and ARM64 16 KiB physical gate remain open. No repository access settings, product code, secrets or production changes.
