# Public reachable-history gate — run 198

2026-12-29. Recovery study PR #5; production HOLD.

- [Native scan run 198](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52620056355), job 162831995150, exact input abe9430; conclusion SUCCESS. Seven strict disposition tests PASS.
- Downloaded sanitized evidence artifact 18186967134. SHA-256 verified against GitHub: `bbfadec8db24099ca75b8f92f4af1f8057b4b1cf81ae72cb3d3bf16f26e0f56f`.
- Actual report scope: 862 reachable commits, 1,326 unique blobs, 15,860,266 bytes, 12 recorded refs. Both native scans retained raw exit code 42 and 11 detections each: ten prior object false positives plus one independently reviewed public OpenSSL checksum. Exactly the same set of eleven reviewed keys in both reports; no unreviewed locations. Final disposition pass_reviewed_false_positives. No scanner rule suppression or raw finding removal. The earlier failed run 197 remains documented.
- Acceptance applies to the scanned refs and exact input at that run. It is not a guarantee of absence of credentials and does not cover logs/artifacts, deleted/unreachable history, secret storage, encrypted archives or image OCR. This evidence-only documentation is subsequent to the scanned head.

## External Actions surface — metadata inventory, read-only

Public GitHub REST listings were paginated and deduplicated by ID on 2026-12-29: 493 workflow run records (196 Foundation validation, 295 Recovery host regression, 2 legacy workflow-name records), 405 successful, 83 failed, 4 cancelled, 1 skipped. Counts describe runs, not attempts or log availability. Artifact listing returned 104 unique records, 0 marked expired at inspection; availability/retention can change. No full content scan of these external records is inferred.

Next: classify and inspect retained logs/artifacts in bounded batches, with no raw credential output and distinct treatment for inaccessible or expired evidence. Keep independent license/notice obligations, physical ARM64 16 KiB runtime and production readiness gates open. No source, secret, CI, settings, merge or production changes.
