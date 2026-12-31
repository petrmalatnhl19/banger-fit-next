# F6.34 — bounded picker diagnostics and Android validation

Date: 2026-12-29 (UTC). Isolated synthetic study in PR #5; production HOLD.

## Exact tested head

- Branch: `engineering/07d6-backup-recovery-study`
- Commit: `020c03977eba7b4a56cb689446218c96d70147b9`
- [Host regression run 292](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52545578446): retry PASS; 19 host programs; 88 supplemental Python tests.
- [Foundation run 195](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52610855105), mode `room-integration`: attempt 1 failed, attempt 2 PASS.

## Preserve both attempts

Attempt 1 job 162800409508, artifact 18184065348: build, strict dependency graph, APK/ELF alignment and Android boot passed. XML reported instrumentation aborted because the Android system crashed (expected 76 tests, received 1 completed). Logcat shows memory pressure, low-memory kills including DocumentsUI, and a SIGSEGV in system_server (NetworkWatchlist thread), followed by DeadSystemException. The precise root cause of the system SIGSEGV is not established. This attempt is FAIL, not evidence that the suite passed. No source or gate modifications before the explicit infrastructure-diagnostic rerun.

Attempt 2 job 162806885859 completed SUCCESS on the same head. Artifact 18184291483 was downloaded, and its archive SHA-256 independently matches GitHub's published digest: `7e01a7bcd9366600b768691b83c13ad411faba1cf5348ef76f11b36d713879e7`.

| Evidence | Result |
| --- | --- |
| Connected Android test XML | 76 tests, 0 failures, 0 errors, 0 skipped; 76 testcase elements |
| Test process exit code | 0 |
| BackupPickerCandidateTest | 3/3 |
| Runtime | API 35 x86_64; PAGE_SIZE=16384; linker_compat=false; pm_compat_disabled=true |
| Provider | SQLCipher 4.22.0 community / SQLite 3.55.0 / OpenSSL 3.5.10 |
| Cold copy after force-stop | PASS, workflow log |
| OSV snapshot | 338 packages, no known findings; not a comprehensive native/security audit |

Provider evidence records synthetic test APK SHA-256 `9ce4577fa3610bb5c6925b9eb027e02519715e36ec5f7ce527e2c58462923195` and packaged x86_64 library SHA-256 `b5d24dca5e82f27e8cd03a47c9f5de60d4d0bef5bdd53f4626b3ab17a76a38a1`. APK bytes were not independently downloaded; the report records CI-observed hashes.

## Boundaries and next gate

F6.34 synthetic host and x86_64 Android validation PASS on the exact tested head only. The bounded diagnostics host test ran; Android success does not establish that failure-only diagnostic strings were emitted on successful paths. No current-head physical ARM64 revalidation, independent external freshness anchor, power-loss durability claim, production restore, release signing or merge. Earlier physical/device evidence remains scoped to its exact historical inputs. Complete current public-history review and outstanding redistribution/notice review remain open; no real personal data.

Next: qualify the exact current recovery fixture on ARM64 using the existing build-only and physical-device gates; distinguish build from actual instrumented runtime. Do not retry application assertion failures to obtain a green result. Retain the first failed attempt and investigate repeated emulator-system crashes separately.

This evidence-only record changes no implementation, tests, workflow or release gate.
