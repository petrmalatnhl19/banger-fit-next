# F5.15 manual transfer probe

Build 7806309958f7c2e9769ee9d0b59ffb9b02098501, Actions 52361618848, artifact 18076644360 passed compilation, Detekt and native alignment checks. Extracted APK SHA-256 98114f1d4f1458ab7bdec97d420f4053ddfc654b6f7bcab88eb5ce01e4e84c9d. The manifest declares API 28+, Banger F5.15, a launcher and disabled backup. ARM64 only. Physical synthetic transfer verified on 2026-12-28.

The API 35 phone obscured the export status behind the title bar. Rotation reset the display. As an explicit substitute for the unavailable source screenshot, the uploaded 212-byte export was independently authenticated and decrypted with the public fixture secret. The single expected synthetic row matched. SHA-256 was 48e04167253c0b26caba0431e3bf275c96ad4734232b45135808c6af2c4cf4ec.

The separate API 31 tablet photograph shows OBNOVA OK, F5.15, ARM64 and 48e04167253c0b26caba0431. This matches the first 24 hex digits of the source digest. The probe checks fresh local key creation and database reopen before reporting success. Device evidence is manual. Fix result visibility and rotation handling before reusing the probe.

Use two distinct devices. On the source create Banger-F515.bin in local Downloads. Record EXPORT OK and the displayed digest prefix. Transfer only this public synthetic fixture to the destination and select it for verification. Require OBNOVA OK with the identical prefix. Record both API levels and any failure. Collect no personal data. Never use a real backup. The public fixture secret offers no confidentiality.

Only the disposable ARM64 job stages the manual variant. It reuses the source round trip and destination fresh-key verification with isolated temporary directories and aliases. The database is reopened within the operation and discarded. A restart, power loss, independent freshness and physical 16 KiB runtime are outside this result. Production HOLD.

## F6.02 ARM64 preflight

On the recovery branch use room-arm64-transfer only to reproduce the F5.15 manual variant. Use room-arm64-build for F6.02. Discard run 52375913297 because its package ID overlaps F5.15.

Run 52377167963 at a7eaf9eadb5cc3d7e4950bb8abbbc0ce924d50ca passed Detekt, compilation, 16 KiB alignment, signature and launcher checks. APK artifact 18083972672 matches evidence 18085830313. APK SHA-256 4a3d2d6b87c55b04664bd1d61b5a41d93b5efce4eaf059b2f222db61f33d7736. Package and instrumentation target are cz.banger.fit.data.f602. Local DEX inspection matched all 69 JUnit test names. Four deprecated window inset accessors remain in the diagnostic UI.

Launching Banger F6.02 measures OS page size and attempts to load SQLCipher without executing tests. Record API, process architecture, page bytes and load status. Only 16384 bytes qualifies for the 16 KiB follow-up. Device provenance and a separately verified full instrumentation run are still required. Production HOLD.

### Physical phone observation, 2026-12-28

The user-provided F6.02 display reports Android API 35, aarch64, 4096-byte OS pages and successful SQLCipher loading. Database tests were not run. This confirms a 4 KiB load on this phone in its current configuration. The screenshot does not attest the installed APK digest.

ARM64 16 KiB qualification remains OPEN. Foundation uses the x86_64 16 KiB system image for emulator tests and builds ARM64 separately. Do not combine these results. Require a measured 16384-byte ARM64 environment, matching APK provenance and a verified 69-test transcript. Identify virtual and physical evidence separately. See [Android test environments](https://developer.android.com/guide/practices/page-sizes).

### F6.13 — Read-only installed APK preflight

On an authorized test host, select the transport_id shown by `adb devices -l`. From the repository root run `python3 experiments/native-provider-study/room-bridge/arm64_preflight.py --transport N` replacing N with that positive ID. Do not publish the ADB device listing.

This checks the single installed base APK against the F6.02 digest from run 52377167963, primary ABI, page size, API, emulator indicators and package path stability. Missing ADB tools or unreadable APKs leave the check incomplete. Do not elevate privileges. A transport ID selects a connection, not a persistent identity. A successful report cannot establish physical provenance, attest the device or bind a separately captured transcript to this session.

[Host regression 52463346093](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52463346093) at `d9231fc48afd75aa4dc45bbbbeda369c6382a7c7` passed 15 host programs, 4 synthetic preflight tests, 17 transcript tests and the remaining 67 checks. No live ADB probe or device instrumentation was performed. Physical ARM64 16 KiB qualification remains open.
