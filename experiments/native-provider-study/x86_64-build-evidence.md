# OpenSSL 3.5.10 — isolated Android x86_64 build evidence (2026-12-21)

**PASS for native static library compilation and link smoke check only.** No Android app, SQLCipher AAR, emulator runtime or production release was built or tested. No paid CI was dispatched. All source archives, toolchain and generated binaries are confined to local scratch, not committed to GitHub.

## Toolchain

- Downloaded official Google [repository metadata](https://dl.google.com/android/repository/repository2-1.xml) and official archive https://dl.google.com/android/repository/android-ndk-r25c-linux.zip . Metadata and [Android NDK archive listing](https://github.com/android/ndk/wiki/Unsupported-Downloads) agree on 531118193 bytes and SHA1 53af80a1cce9144025b81c78c8cd556bff42bd0e. Actual downloaded size and published SHA1 matched. Locally computed SHA256 769ee342ea75f80619d985c2da990c48b3d8eaf45f48783a2d48870d04b46108, for exact repeat identification; this is not an independent official SHA256 or signature. Archive extracted into a local dedicated directory. Pkg.Revision=25.2.9519653. Actual NDK Clang 14.0.7 target x86_64-linux-android23. LLVM ar/readelf were available.
- NDK r25c is listed as unsupported; it is the pinned vendor SQLCipher toolchain, retained solely for matching the exploratory build. A supported toolchain must be separately reviewed and tested before production consideration.
- Official [OpenSSL release notes](https://www.openssl-library.org/news/openssl-3.5-notes/index.html), [advisory timeline](https://www.openssl-library.org/news/timeline/index.html) and [3.5 vulnerabilities](https://www.openssl-library.org/news/vulnerabilities-3.5/) rechecked; latest listed release/advisory was Dec 1, 2026. No claim of absence of unknown vulnerabilities. Source guard was run again immediately before extraction and passed exact hash and detached signature.
- Local no-Gradle C compiler smoke test created x86_64 ELF64 shared library and showed all LOAD alignment 0x4000.

## Executed commands

After source guard PASS, extract the reviewed source archive in dedicated workspace; set ANDROID_NDK_ROOT to the exact verified NDK and add its Linux LLVM bin directory to PATH.

```sh
./Configure android-x86_64 -D__ANDROID_API__=23 no-shared \
  -Wl,-z,max-page-size=16384 -Wl,-z,common-page-size=16384
make -j6 build_generated
make -j6 libcrypto.a
```

The initial direct make libcrypto.a attempt failed because generated headers were missing. Inspection of the generated Makefile showed build_libs depends on build_generated. Executing build_generated first resolved the error without changing the source or disabling checks. The retry succeeded. Actual compile commands used x86_64-linux-android23-clang and -fPIC. About 980 warning lines identified __ANDROID_API__ macro redefinition (compiler's Android API builtin versus same-value explicit define); retained and disclose for review rather than suppress. Target and explicit value were API 23. The exact build still needs warning assessment and supported-toolchain revalidation.

## Actual outputs

- libcrypto.a, SHA256 cc62463ce04e53c69ea31042a0ae9a610b131105654d821e3d944194d5319860, 1021 archive members, all 1021 ELF headers identified x86-64 by NDK llvm-readelf. No second reproducibility build yet.
- Linked a small synthetic shared library using OpenSSL_version and EVP_Digest(EVP_sha256), using Android23 Clang, static archive, -fPIC, --no-undefined, --exclude-libs,ALL, both 16 KiB linker flags, -ldl and -llog. Successful linker proof, not a run of crypto functions.
- Probe SHA256 ed365bcdca1d69d6ca2ffa54766720187e5d9218736e7304d5e4e335f18130b6. ELF64 x86-64; all 4 LOAD alignments 0x4000; dynamic NEEDED: libdl.so, liblog.so, libc.so only. No dynamic libcrypto dependency in this probe. This is not SQLCipher or a shipping APK alignment result.
- No Java compiler or SDK manager was available; SDK/Gradle/emulator integration is not yet demonstrated.

## Next gate

Prepare isolated SQLCipher core/source JNI link against this verified archive using the existing provider flag guard; obtain exact upstream submodules and verify their identity, then inspect resulting library, link map, dependencies and runtime provider. Do not copy native binaries into production or relax other gates. A reproducibility build, supported toolchain, all supported ABIs, real Android 16 KiB runtime tests and independent review remain open; production HOLD unchanged.
