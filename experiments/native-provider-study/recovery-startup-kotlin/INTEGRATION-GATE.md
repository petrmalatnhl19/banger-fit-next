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

## Current gate status — 2026-12-28

- F1 OPEN for production: partial source mapping (see INTEGRATION-SOURCE-AUDIT.md).
- F2 bounded synthetic prototype accepted; production gate OPEN (see F2-CLOSURE-CRITERIA.md).
- F3 bounded synthetic Android prototype accepted: run 51937308136, job 160579704070, tested e1141c38c0d88ed4ebe31d53877dbef66867c10f; 43/43 including six cross-process cases on x86_64 16 KiB, verified XML and logs. No production key lifecycle or orphan resolution acceptance (see F3-ANDROID-JOURNAL-DESIGN.md).
- F4 bounded fail-closed synthetic policy accepted at 6c7479c50f2dafbd8dcf5bded5f8a2fa268a5ad2: host run 52111904676 (15/15 programs on the source fix), Android run 52112087550 (45/45, verified XML, x86_64 16 KiB). Independent persistent freshness source remains OPEN: no suitable portable offline provider established, coordinated rollback still indistinguishable. Missing/ambiguous evidence remains HOLD; no real key retirement, no production generation wiring or rollback-resistance claim. See ANCHOR-LIMITATIONS.md.
- F5 synthetic scenario review completed in F5.16. See [F5 fault study](F5-FAULT-BOUNDARY-STUDY.md). F5.01–06 cover process interruption, reopening encrypted Room slots and retaining the old generation under synthetic controls. F5.07–09K cover fresh local keys, transfer between emulator runs, interrupted streams and provider death.
- F5.10 verified interrupted synthetic policy reset at import denial, 67/67 on Android run 52328189614 (d84e240). See F5-FAULT-BOUNDARY-STUDY.md. 
- F5.11 verified peer death after reset persistence and drift before COMPLETE, 68/68 on run 52332301257 attempt 2 (070054e). First-attempt ART crash remains unresolved. 
- F5.12 same-process policy drift after COMPLETE verified on 40d92cd, run 52340689248 attempt 2 (69/69). 
- F5.13 picker synchronization verified on e07cc4b, Android 52351064310 attempt 2 (69/69), host 52350870213 (15/15). Attempt 1 system_server crash remains open.
- F5.14 staging coverage reviewed. Missing and truncated candidate cases passed locally in the 13-test host model suite. See F5-FAULT-BOUNDARY-STUDY.md.
- F5.15 PASS for the synthetic physical transfer from API 35 to API 31. The tablet displayed OBNOVA OK and the prefix of the independently verified phone file digest. See [manual evidence](../../../tools/sqlcipher-candidate/manual/README.md) for the source display limitation.
- F5.16 closes the bounded synthetic scenarios only. The results above span multiple commits. Carry forward emulator crashes, the manual probe display defect, and physical runtime qualification. Keep F4 HOLD for ambiguous freshness. Process termination provides no power-loss evidence. No production recovery approval.
- F6 OPEN: independent security review and actual current ARM64 16 KiB runtime, licenses and release criteria.

Production HOLD; no merge or real data authorized. The prior baseline paragraph remains historical.

## F6.01 Evidence review (2026-12-28)

Run 52361618848 artifact 18078307669 (ZIP SHA-256 ad068a0f1cb212bca968cc582d8f91dcd1e1c1bfb77cc5a5c0284632841d7518) binds the ARM64 native member to the F5.15 probe APK. The build record explicitly says RUNTIME=NOT_RUN and DATABASE_TESTS=NOT_RUN. The physical transfer adds no measured page size. Require separate device provenance, measured 16384-byte pages and a complete standard instrumentation run. The manual variant is unsuitable for the 69-case run.

The actual inventory SHA-256 7d9407df2741827083eb79b58d0d7ac769a5d16cd01ceff86b1f4bdd6cd9d9a8 matches the run 116 baseline in release-gate-audit.md. It contains 338 distinct name/version pairs across scopes, 34 entries on the data Android test runtime classpath and zero unresolved dependencies. This does not establish final shipped contents or complete license notices.

Six synthetic contradictory runner messages were accepted before 594af11. The updated transcript checker rejects those cases and accepts the normal stream summary (13/13 local tests). A transcript alone cannot prove device or APK identity. Independent review, F4 freshness and release clearance remain open.
