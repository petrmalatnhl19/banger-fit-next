# F6.34 — ARM64 build and standalone observation

2026-12-29. Isolated synthetic study, PR #5. Production HOLD.

## Exact build evidence

- Branch: `engineering/07d6-backup-recovery-study`; build input `d19729a22545667fae36506cc3792e3b99501ed9` (documentation-only successor to the tested F6.34 head 020c03977eba7b4a56cb689446218c96d70147b9).
- [Foundation run 196](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52616172400), job 162818676391, room-arm64-build: SUCCESS. Build, strict graph, packaged provider identity, 16 KiB APK/ELF alignment, APK signature and standalone launcher checks PASS. Emulator and database instrumentation intentionally NOT_RUN.
- ZIP artifact 18185875613: SHA-256 `c0dcbbe9400d3afc5956e218ab40b00066962309149d4b883acb4a3a18a90f8e`; evidence artifact 18185530938: SHA-256 `a104ed9db0795ee4e19b11586f64b4413e8ec49a29079b3a32379a88f619a225`. Both downloaded digests match GitHub's published digests.
- Extracted synthetic test APK: 14,461,714 bytes; SHA-256 `66c4e3dec7336a2483d953853e27dd7187c6bf1969452321ea81f93a8f6c63af`; ZIP integrity pass. Extracted ARM64 SQLCipher native library SHA-256 `dcb788253b659b0be70e97f6d5d6c7d0f211e31eb73b179860d0a5a971335e73` matches provider-apk.json and earlier independently reproduced ARM64 native bytes.
- OSV evidence: 338 packages, no known findings in that snapshot. Not independent security or redistribution clearance.

## User-reported physical phone observation

After delivery of the above verified APK, the user sent a photo/screenshot of the standalone diagnostic display. Observed: BANGER FIT F6.02, Android API 35, process aarch64, OS page size 4096 B, SQLCipher loaded, database tests not yet performed. No image, personal metadata or device identifiers retained in this public repository. No independent installed APK hash or physical device attestation. The screenshot does not distinguish an identical earlier launcher revision; association with run 196 is based on the user's test sequence.

| Check | Disposition |
| --- | --- |
| ARM64 build and package alignment | PASS (run 196) |
| 4 KiB native library load | Observed PASS, manual |
| 16 KiB ARM64 runtime | NOT_RUN; current observed phone is 4 KiB |
| Full ARM64 database instrumentation | NOT_RUN |
| x86_64 16 KiB Android tests | Prior F6.34 run 195: 76/76 PASS |
| Production | HOLD |

Do not alter the owner's phone, enable unsupported boot modes, or reinterpret a 4 KiB observation as a 16 KiB runtime pass. Require a separately measured 16 KiB ARM64 test environment, exact APK provenance and verified current 76-test transcript for that scope. Existing script arm64_preflight.py pins the historical F6.02 APK digest and must not be used to qualify run 196 without a reviewed version-specific update.

Next: keep the physical 16 KiB gate open while checking public reachable-history security on the current refs and continuing only independent study tasks. No production, device data, credentials, implementation, workflow or release-policy changes.

## F6.35 – version-specific preflight and delayed worker regression

Rechecked #196 archive and APK SHA-256 against the values above. One installed package name is shared by the two study builds. Use `python3 room-bridge/arm64_preflight.py --transport ID --build F6.34` from the study directory for #196 only. Omitting the build selects the historical F6.02 digest. Both checks read the digest twice and require 16384-byte pages. Eight synthetic preflight tests passed locally. No device action, physical attestation or instrumentation. The 4096-byte phone observation remains out of scope.

The host generation test now delays a captured worker until after the generation advances and a current write succeeds. The stale mutation must never appear. This is a single-process synthetic check, without storage persistence or Android integration. [Recovery host regression](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/53030379920) passed on c077a413df8be976d545213322bbf56f92320120. All 19 Kotlin host programs passed, including explicit delayed worker rejection, plus 92 Python tests across six suites. Production HOLD.
