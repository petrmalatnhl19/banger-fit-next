# 07D10F integration gate

Baseline: 941e389380fc59505ff54e31a607e86b1c4d1a40. Verified CI evidence: run 51044491687, 11 host programs PASS. Production HOLD.

## Ordered gates

1. F1: inspect actual composition root, Room owner, stable file lock, worker write paths and key lifecycle source. Record exact paths and ownership. No second database owner.
2. F2: isolated adapter prototype requiring common lock ownership and generation-bound write admission; verify stale writers and quiescence. No production wiring.
3. F3: Android Keystore purpose-separated key lifecycle and authenticated journal adapter, synthetic instrumented tests only. No automatic key creation on missing expected state.
4. F4: assess independent persistent anchor feasibility under offline threat model. Keystore HMAC alone does not detect simultaneous rollback. If no suitable anchor exists, retain HOLD for ambiguous recovery; do not claim rollback protection.
5. F5: actual process termination and injected I/O failures; distinguish from power-loss evidence. Verify Room reopen, policy reset, retained old generation and cross-device backup.
6. F6: independent review and release gate reconciliation, including ARM64 16 KiB runtime, notice/SBOM, migration and OEM backup exclusions. Explicit approval required before production wiring or release.

Only host regression baseline is PASS. F1 source inspection and all later gates remain OPEN. Existing architecture documents reviewed; no Android implementation changes. No additional CI requested by this documentation change.

## Current gate status — 2026-12-27

- F1 OPEN for production: partial source mapping (see INTEGRATION-SOURCE-AUDIT.md).
- F2 bounded synthetic prototype accepted; production gate OPEN (see F2-CLOSURE-CRITERIA.md).
- F3 bounded synthetic Android prototype accepted: run 51937308136, job 160579704070, tested e1141c38c0d88ed4ebe31d53877dbef66867c10f; 43/43 including six cross-process cases on x86_64 16 KiB, verified XML and logs. No production key lifecycle or orphan resolution acceptance (see F3-ANDROID-JOURNAL-DESIGN.md).
- F4 bounded fail-closed synthetic policy accepted at 6c7479c50f2dafbd8dcf5bded5f8a2fa268a5ad2: host run 52111904676 (15/15 programs on the source fix), Android run 52112087550 (45/45, verified XML, x86_64 16 KiB). Independent persistent freshness source remains OPEN: no suitable portable offline provider established, coordinated rollback still indistinguishable. Missing/ambiguous evidence remains HOLD; no real key retirement, no production generation wiring or rollback-resistance claim. See ANCHOR-LIMITATIONS.md.
- F5 OPEN: actual database recovery, broader fault boundaries and cross-device scenarios. Isolated synthetic fault-boundary study may proceed under the same HOLD policy; this does not discharge F4 or authorize production recovery.
- F6 OPEN: independent security review and actual current ARM64 16 KiB runtime, licenses and release criteria.

Production HOLD; no merge or real data authorized. The prior baseline paragraph remains historical.
