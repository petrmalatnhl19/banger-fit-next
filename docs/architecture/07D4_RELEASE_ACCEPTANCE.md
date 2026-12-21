# 07D4 — release acceptance (2026-12-21)

Scope: isolated synthetic journal only. No production integration while a gate remains open. Do not start a parallel UI phase or add paid services. CI remains budget gated.

## Sequential gates
| Gate | Evidence / condition | Status |
|---|---|---|
| Baseline and dependency integrity | Run 86: 90 static tests, strict preflight for 18 configurations, 23 Android tests | PASS for tested commit |
| Integrated journal | Run 87: compilation and all 28 Android tests successful; envelope, initialization, reopen, missing alias and pending marker | PASS for tested commit |
| Preservation on corruption | Run 90: read-only preflight rejected synthetic header and page corruption and unexpected WAL while retaining evidence. Run 97: non-creating native writable adapter passed missing-after-preflight and version-zero rejection, 36 Android tests. Run 98: native corruption callback observed after successful preflight, damaged primary and metadata preserved byte-for-byte; 37 Android tests. Remaining: ordinary error path, other storage failures, 16 KiB revalidation and recovery policy | PARTIAL PASS |
| Crash and concurrency | Run 91: independent process lock exclusion and actual abrupt process termination released OS lock. Run 92 additionally verified actual peer death after a durable pending marker and rejection of automatic initialization. Run 94 additionally verified abrupt remote death after wrapped key creation and READY marker persistence. Tested durable boundary behavior passed; arbitrary mid-write/power loss not certified | PASS for tested boundaries |
| Android 16 KiB | Run 95: actual candidate APK ZIP and arm64/x86_64 ELF alignment; API 35 x86_64 runtime with PAGE_SIZE=16384 and compatibility disabled; all 34 Android tests passed. See [audit](../audits/07d/run95-16kb-runtime.md). New adapter revalidation pending; shipping APK and arm64 runtime remain unverified | PASS for isolated candidate |
| Native provenance | Run 79: CVE-2026-146431 source patch not present at identified vendor location; require patched reviewed artifact or independently reviewed non-applicability evidence | HOLD |
| Distribution | [Preliminary pinned source inventory](../audits/07d/distribution-source-inventory.md) complete; exact binary/runtime notices and final packaging pending | Open |
| Shipping wiring | Only after all above: audited production integration, migration/recovery and end-to-end regression | Not started |

## Android 16 KiB evidence
Official Android guide: https://developer.android.com/guide/practices/page-sizes . Use real APKs from isolated candidate checkout. Validate all 64-bit ELF LOAD alignment (at least 0x4000, aligned virtual/file offsets) and APK ZIP alignment via SDK zipalign -c -P 16 -v 4. Require the candidate native library to be present in the inspected APK(s), not a vacuous pass on an APK without native libraries. For runtime, use an official compatible 16 KiB system image, verify `adb shell getconf PAGE_SIZE` returns 16384, then execute the same positive instrumented test evidence, with no fallback to a 4 KiB image or compatibility mode declared as 16 KiB support. Retain image identity, page size, alignment reports, APK hashes, and test XML. A successful synthetic test APK is not a production APK packaging approval.

## Vendor recheck
Official source README still identifies 4.22.0 (https://github.com/sqlcipher/sqlcipher-android/blob/master/README.md); current core changelog lists 4.22.0 (https://github.com/sqlcipher/sqlcipher/blob/master/CHANGELOG.md). Debian confirms the ECDSA timing vulnerability (https://security-tracker.debian.org/tracker/CVE-2026-146431). No verified newer patched official artifact established in this recheck. This is not a claim that the vulnerability is exploitable through the app; the HOLD disposition from run 79 remains unchanged. Recheck official vendor releases and exact provider revision before approving any replacement.
