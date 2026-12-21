# 07D4 — OpenSSL source build feasibility (2026-12-21)

Disposition: **conditional technical feasibility; no build authorization or production approval**. This read-only assessment establishes concrete inputs and blockers. No dependency, application source, workflow or user data changed.

## Candidate and evidence

- Vendor Android source: immutable revision 3645fc3dd799365fffa611a16132887f479a0631, core revision 9c847bda1c2a24f1fdec634399529253163766fc. Official [Android README](https://github.com/sqlcipher/sqlcipher-android/blob/master/README.md) and [core changelog](https://github.com/sqlcipher/sqlcipher/blob/master/CHANGELOG.md) still identify 4.22.0; a newer reviewed patched official binary was not established.
- The [official OpenSSL download page](https://openssl-library.org/source/) identifies 3.5.10 as the latest 3.5 LTS release as of this review, dated Dec 1, 2026; support ends Apr 8, 2030. [Release notes](https://www.openssl-library.org/news/openssl-3.5-notes/index.html) identify it as a security patch release. It is the proposed feasibility-study source, not a shipping pin. The upstream download page links published signature and checksum; direct checksum retrieval was inaccessible to the review tool. No source archive, signature, signing key or exact archive digest has been independently verified. Fail closed until these are verified and the advisory list has been rechecked.
- The [exact tagged Android build notes](https://github.com/openssl/openssl/blob/openssl-3.5.10/NOTES-ANDROID.md) were retrieved, blob 8716de128fb8fc33066baf66bc4b2596c28d4584. Linux, Perl, make, NDK and separate explicit Android targets are documented. 3.5 requires deliberate 16 KiB alignment handling; do not assume the newer branch defaults apply.
- No claim of FIPS validation is made for this prospective custom build.

## Toolchain and ABI compatibility

| Item | Exact observed or documented value | Assessment |
|---|---|---|
| Vendor root Gradle | AGP 9.3.0, KSP 2.3.10, NDK 25.2.9519653 | Preserve vendor toolchain initially; do not transplant app build scripts |
| Vendor module | Java 17, SDK 36, minimum API 23, AndroidX SQLite 2.7.0 | Separate build of AAR; no app version changes |
| App catalog | AGP 9.5.3, Kotlin 2.5.0, Room 2.8.5, KSP 2.3.15 | Compatibility requires integration tests, not merely matching Java package names |
| ABI targets | armeabi-v7a/android-arm, arm64-v8a/android-arm64, x86/android-x86, x86_64/android-x86_64 | One isolated build directory and matching generated headers per target; all four retained |
| Native linking | Vendor uses static C++ STL and static libcrypto alternative; its Android.mk already sets both 16 KiB alignment linker flags | Inspect actual final SO and APK; verify no dynamic dependency on platform libcrypto or unexpected provider files |
| Local execution environment | ANDROID_HOME and ANDROID_NDK_HOME unset; no SDK in checked standard locations; Perl, make, Java and git present, javac/clang commands not found | Full native build not available in checked environment |
| Existing CI | run 99 successful candidate Android build/emulator job | It consumed a prebuilt reviewed AAR, not built from native source; no demonstrated native compilation capacity or remaining included CI quota |

Vendor references: [root build.gradle](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/build.gradle), [module build.gradle](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/build.gradle), [Android.mk](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/jni/sqlcipher/Android.mk), [Application.mk](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/jni/Application.mk). Android guidance: https://developer.android.com/guide/practices/page-sizes .

## Critical flag regression finding

The vendor makefile uses an if/else when SQLCIPHER_CFLAGS is provided: the external flags REPLACE all default defines, rather than appending to them. Parsing the exact vendor default branch extracted 30 defines. A provider-only substitution must retain **29 other defines**, including SQLite's initialization/shutdown hooks, thread safety, codec, defaults and features. Merely specifying SQLITE_HAS_CODEC and SQLCIPHER_CRYPTO_OPENSSL would silently omit the remainder. Preserve release-mode NDEBUG and the existing linker flags separately. Treat any other deliberate flag change as its own, reviewed decision.

Required pre-build check: derive the flag baseline from pinned vendor Android.mk, compare set and values to proposed configuration, permit exactly one provider substitution (LibTomCrypt to OpenSSL), reject duplicate/contradictory defines and missing hooks. Recheck that selected build graph uses the correct static library. Then compare actual runtime compile options and provider identity, schemas, cross-provider reopen, and all prior synthetic tests. The baseline extraction is verified; runtime parity is NOT tested.

## Next bounded experiment and stop conditions

1. Confirm a no-cost execution environment has the required Android SDK/NDK, Java 17 toolchain, build utilities and available storage; if using private GitHub Actions verify current included minutes, storage and spending cap before dispatch. Free tooling is not proof of free execution.
2. Independently validate the signed source release and official SHA256, pin source/toolchain hashes and review advisories. Build in an isolated checkout with no user secrets and no publishing task. Record source and generated headers, linker map, native inventory, all ABI outputs and license evidence. Build a single x86_64 feasibility artifact first to limit resource usage; a pass would not approve shipping.
3. If first artifact succeeds, only then expand to all supported ABIs, reproducibility checks, runtime regression, and independent review as required by [provider decision](../../architecture/07D4_NATIVE_PROVIDER_DECISION.md). Keep candidate and previous audited artifacts distinct.
4. If zero-cost build, integrity verification, reproducibility or maintenance cannot be established, stop. Do not silently assemble a patched or repackaged binary from unknown sources.

**No run was launched:** signed source integrity and free native build resources are not yet established. Existing run 99 evidence remains valid for the previous isolated candidate; native provenance remains HOLD. No test count increase claimed.
