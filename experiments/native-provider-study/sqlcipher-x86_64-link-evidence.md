# SQLCipher Android x86_64 + OpenSSL — native build/link evidence (2026-12-21)

**PASS for isolated native build and static linking.** Not an AAR or APK, not a runtime test, not a production or independent security approval. No paid CI was used. Sources, binaries, maps and logs remain in the local scratch area only.

## Pinned upstream inputs

- Android wrapper commit: 3645fc3dd799365fffa611a16132887f479a0631 at https://github.com/sqlcipher/sqlcipher-android
- SQLCipher core commit: 9c847bda1c2a24f1fdec634399529253163766fc at https://github.com/sqlcipher/sqlcipher
- Both fetched via HTTPS with certificate validation, checked out detached, exact rev-parse matched, git fsck --full --no-dangling succeeded. The Android commit's gitlink for SQLCipher core matches the second commit. The LibTomCrypt gitlink is 476a9579ae94f32b9ea9e2747bfb04b302370259; intentionally not initialized because the alternate provider build does not use it. Initial git transport failed certificate verification; repeated using the environment's configured CA bundle, without disabling TLS verification. This authenticates the pinned content, not an independently verified upstream signed Git commit.
- Prior [OpenSSL archive](x86_64-build-evidence.md) SHA256 cc62463ce04e53c69ea31042a0ae9a610b131105654d821e3d944194d5319860 verified again before copying into dedicated x86_64 vendor build layout. Include tree contains the generated matching OpenSSL headers.
- NDK r25c exact vendor toolchain as documented previously; unsupported, exploratory only.

## Amalgamation and native build actually executed

In pinned SQLCipher core source, follow vendor build-generation procedure: configure --with-tempstore=yes --disable-tcl, then make -j6 sqlite3.c. Generated sqlite3.c SHA256 0f8237c71c862d8d57fbc93cfda5e275d19b5f40730b01290737cd86a133d319 and sqlite3.h SHA256 7112a45d5602ab2c4e2905b4ca64999fbc27a878a86b46d19251d078ad36eee6. Copy these generated files into the vendor JNI source directory. Use pinned flag guard to derive and verify SQLCIPHER_CFLAGS. No tracked vendor/core source modifications (git status showed no tracked changes).

NDK build: APP_ABI=x86_64, APP_PLATFORM=android-23, APP_OPTIM=release, NDK_DEBUG=0, V=1, -j6, vendor Android.mk/Application.mk with explicit output project directory. Preserve APP_LDFLAGS=-Wl,--exclude-libs,ALL; append -Wl,-Map,<local map path> as an explicit diagnostic-only linker option. Required existing max-page-size and common-page-size flags remain in actual linker command. The actual build log confirms all 30 reviewed defines in exact order plus vendor release NDEBUG. Final link command includes the verified libcrypto.a, both 16 KiB flags and --exclude-libs,ALL, and does not mention LibTomCrypt. Zero warning lines observed in this SQLCipher native compilation (prior OpenSSL compile warnings remain open).

## Actual binary and link map evidence

- Built stripped libsqlcipher.so, SHA256 bbc8475eb6dc485e37727adaa85a482047078e0a646ef7927e496dd91208d01b, approximately 7.1 MiB. ELF64 x86-64, SONAME libsqlcipher.so. All three LOAD records aligned 0x4000; file offsets and virtual addresses congruent modulo 0x4000. NEEDED: libdl.so, liblog.so, libc.so, libm.so only. No dynamic platform libcrypto dependency. JNI_OnLoad is present among dynamic exports, as expected for registration-style JNI. This alone does not demonstrate Java ABI compatibility.
- Link map SHA256 4a65c90c078ae34449f818b8f58524564e680e6ca37bd6a00a8b676564be0505. Actual map contains sqlcipher_openssl_setup and sqlcipher_openssl_get_provider_name from sqlite3.o, and 9796 lines mentioning libcrypto.a archive members/sections (not a unique object count). Zero matches for libtomcrypt, static-libtomcrypt, ltc_ecc_mulmod or ecc_sign_hash across map; zero LibTomCrypt mentions in build log. Binary strings include OpenSSL 3.5.10 1 Dec 2026, cipher_provider and openssl. Combined evidence establishes alternate provider in this concrete native artifact and no observed linkage to the identified old LibTomCrypt component; it is not a general vulnerability clearance and not evidence for the existing vendor AAR. Runtime provider query remains unexecuted.
- Actual build log independently parsed for expected flags, final linker inputs and switches; check passed. All public app dependencies and release branches remain unchanged.

## Next gate

Prepare Java/Android SDK and audited integration test path to exercise the exact built binary as an isolated candidate AAR, not ship native binaries or pretend this native .so is an APK. Require actual runtime provider/version, encrypted open/reopen and cross-provider database compatibility on synthetic data, all prior Android tests, 16 KiB runtime, all supported ABIs, reproducibility, supported NDK assessment, exact licenses and independent review. Previous vendor release HOLD and all 07D4 release requirements remain unchanged.
