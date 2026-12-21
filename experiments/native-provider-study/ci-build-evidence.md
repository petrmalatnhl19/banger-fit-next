# Repeat native build and diagnostic CI preparation — 2026-12-21

**PASS for clean local rebuild and APK packaging. Runtime still pending.**

The new shell scripts build_native_study.sh and android-smoke/build_probe_apk.sh were executed end-to-end from fresh build directories. Exact pinned official inputs were SHA256 checked (using previously verified local archives where present); the source archive, signature and certificate were retrieved anew and verified. Both SQLCipher Git checkouts were freshly fetched and fsck checked. The native verifier passed the flags, linker command, map, 16 KiB ELF and dynamic dependency checks.

- Repeat OpenSSL archive SHA256 25e3ac22ce80ed791ca97d103a36f08df3888c5719d11e7fc5231cc1180ddcea. Original cc62463ce04e53c69ea31042a0ae9a610b131105654d821e3d944194d5319860. All 1021 archive member names matched; 1020 object hashes were identical; sole differing member libcrypto-lib-cversion.o contained different "built on" timestamps at otherwise matching observed compiler/platform/version strings. Upstream util/mkbuildinf.pl documents SOURCE_DATE_EPOCH handling. Recommend pin a reviewed release-source epoch and validate two clean builds as a separate reproducibility gate; do not claim identical whole archives or binaries today.
- Generated sqlite3.c and sqlite3.h SHA256 matched prior evidence exactly. Rebuilt native SO SHA256 ae39bd29c4878dd88500fd1a0b4e2ce447fe28a9890c833b2ea39cad432411b8; link map SHA256 133bb30c922aa6ed6dd7e360dd21c06e3969fdf93c1d17d049e25a1584d821ae. Actual new binary identity deliberately differs from previous study; evaluated its own link evidence rather than reusing prior conclusions blindly.
- Diagnostic APK SHA256 9a266813f521086fb9f2c774ca68847eff659fbb8f026894dd5cc93350bd5b0e, signed with a new throwaway local key, verified v2/v3 and 16 KiB ZIP alignment. Exact rebuilt SO embedded, x86_64 only, no declared permissions, non-production package cz.banger.providerstudy.
- No binaries, test signing key or credentials committed. No real user data.

On this branch only, existing manually dispatched .github/workflows/foundation.yml now adds job openssl_provider_runtime_study selected by existing sqlcipher-16kb mode, exact experiment branch and existing BANGER_CI_APPROVED variable. Default branch and original candidate workflow remain unchanged; other jobs do not match this branch/mode. Hard 25 minute overall timeout, no push/schedule trigger, no artifact upload, source-to-APK build with exact input validation, real API35 16 KiB official image revision 5, bounded boot, explicit compatibility mode disabled, runtime probe and transcript check. YAML parsed locally, scripts checked and remote content read back. Actual CI runner environment and runtime not yet verified.

Before dispatch recheck account's included usage and zero paid Actions budget. Do not change settings or spend paid resources. Runtime result alone does not close release HOLD; further Room integration, all ABI coverage, supported NDK assessment, reproducible builds, license distribution and independent review remain open.

## Run 100 — 2026-12-21, CI packaging PASS; runtime BLOCKED by runner disk

Workflow run 50815658299 / job 156824877599 on commit f070e327723c7807d878f67e50b345b98a2cc6a8. Actual logs verify 18 mocked guards, signed OpenSSL archive, all 30 flags, actual native link and ELF checks, and signed diagnostic APK packaging. The official image revision 5 installed. The emulator process exited before boot: available 5132.80 MB, requires 7372.80 MB to create userdata. No APK installation or actual runtime test took place; this is infrastructure failure, not proof of provider compatibility or incompatibility.

CI hashes observed in logs:
```
2026-12-21T13:55:48.2216316Z d5aae1209e7af6e87791563cf4e39e42bf15e37baa281c3bcf8a016cab55fc33  /home/runner/work/_temp/provider-native/out/libs/x86_64/libsqlcipher.so
2026-12-21T13:55:48.2250995Z f3a06c9925f554e3fea97808baa8cd9edf7c4fb68e9ac1c45b149f2991eb12a5  /home/runner/work/_temp/provider-native/sqlcipher-link.map
2026-12-21T13:56:12.9346769Z 735ca3626f26923c6cbb93fadbe413d23222a13b6844399e1d7b08b728852aa7  /home/runner/work/_temp/provider-apk/provider-study-x86_64.apk
```

Fix commit b2d18d55d041e325e1fc66b7d5edaaac4a85ff8f stages only the verified APK and its digest, verifies the copied bytes, then reclaims only the three named temporary build directories on the isolated runner. After image installation a conservative 9 GiB space check guards emulator startup. Emulator metrics are disabled; failed synthetic instrument transcript is printed if present. Local YAML parse, shell syntax and two synthetic filesystem tests (valid copy and cleanup, invalid digest blocks cleanup) passed. Other workflow jobs are unchanged. Re-dispatch only with existing zero paid budget. Runtime remains pending; production HOLD unchanged.

## Run 101 — 2026-12-21, cleanup PASS; conservative guard BLOCKED runtime

Run 50836308909, job 156896429349, tested commit 85312a4c8f1ce94582e2634e2dc926a0003a2ec5. Native and APK jobs passed again. Verified stage/copy step passed and reclaimed 2.1G native, 639M package and 872M inputs; free disk restored to 14G. After emulator and official image revision 5 were installed, 8.5G remained. The added 9 GiB self-imposed guard stopped before emulator launch. No native runtime test occurred. The runner's actual minimum previously measured was 7372.80 MiB (6 GiB userdata plus 20%); Google emulator source confirms that sizing behavior (https://android.googlesource.com/platform/external/qemu/+/refs/heads/emu-32-release/android-qemu2-glue/main.cpp). Do not shrink userdata below its minimum or disable its own checks. Commit d235a2c91fba4d1896107d3987ab9a8cee1f8361 changes only the diagnostic guard to 8 GiB, still above measured minimum, leaves emulator configuration and runtime security checks unchanged. YAML and all relevant shell syntax checked; 7/8/8.5/9 GiB threshold cases verified locally. New runner capacity and actual boot remain unverified. Production HOLD remains.
