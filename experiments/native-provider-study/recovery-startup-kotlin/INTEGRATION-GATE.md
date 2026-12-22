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
