# 07D4 — run 78 and native provider review

Date: 2026-12-21. Tested commit d45486fba3e7d265a0f89302b24937633c42d647.
Workflow https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50704338359
Job 156460299886 completed successfully. 90 static tests, strict preflight 18 configurations, Android module build and API 35 emulator succeeded. Positive execution evidence: Room persistence 5, encrypted Room 2, Android Keystore 2. Both synthetic Keystore tests verify AES-GCM wrap/unwrap and rejection of changed ciphertext, mismatched authenticated context and wrong/missing alias without regeneration. Non-exportability was tested, hardware backing was not. No actual user records.

Artifact 17398265901; workflow-reported ZIP SHA256 a4cff9b32f32d7d0ec5bf76cfeabe412435ca0cb9ff8be73c89f1f6550263088. Seven-day retention.

## Native provider review — OPEN, no production approval

Runtime: SQLCipher 4.22.0 community, SQLite 3.55.0, libtomcrypt 1.18.2. The Maven coordinate audit does not establish whether embedded C code is patched.

- Zetetic 4.22.0 release (2026-12-15) documents SQLite 3.55.0 and recommends the stable release. SQLCipher 5 is still a release candidate with incompatible defaults. https://www.zetetic.net/blog/2026/12/15/sqlcipher-4.22.0-and-5.0.0-rc.1-release/
- Zetetic states that Android Community uses an updated LibTomCrypt 1.18.2 starting with 4.14.0. https://www.zetetic.net/blog/2026/03/17/sqlcipher-4.14.0-release/
- Source review of upstream SQLCipher v4.22.0 src/crypto_libtomcrypt.c (blob cec1906cd5d4c433cde1448036cacd84c82d662c): provider registers Fortuna, AES and SHA-1/256/512; invokes HMAC, PBKDF2 and CBC APIs. No direct ECDSA-sign or ASN.1 DER parser calls were observed in the reviewed provider.
- Android tag .gitmodules points to sqlcipher/libtomcrypt and sqlcipher/sqlcipher; native build script lists ECDSA and DER source files along with other primitives, so absence of direct calls is not sufficient to conclude absence from the distributed ELF.
- Android build sources: https://github.com/sqlcipher/sqlcipher-android/blob/v4.22.0/.gitmodules ; https://github.com/sqlcipher/sqlcipher-android/blob/v4.22.0/sqlcipher/src/main/jni/libtomcrypt/Android.mk ; https://github.com/sqlcipher/sqlcipher-android/blob/v4.22.0/sqlcipher/src/main/jni/sqlcipher/Android.mk
- Debian tracks CVE-2026-146431 (ECDSA timing leakage) and CVE-2019-17362 (DER UTF-8 parser) in versions of LibTomCrypt based on 1.18.2. Both are not directly evidenced as reachable by the reviewed database-provider operations. Applicability to the actual Android distribution remains unconfirmed. Debian's patched version numbers are not Android vendor patch evidence. https://security-tracker.debian.org/tracker/source-package/libtomcrypt ; https://security-tracker.debian.org/tracker/CVE-2026-146431 ; https://security-tracker.debian.org/tracker/CVE-2019-17362

## Required next evidence
1. Exact Android tag gitlinks for SQLCipher core and the vendor LibTomCrypt fork; compare exact fork commit to fixes and vendor notices. Verify runtime binary identity against the already approved AAR checksum; a source listing alone is not a binary attestation.
2. Inspect all ABI ELF dynamic symbols and available symbol tables for affected APIs; distinguish not exported, not observed and proven absent. Evaluate actual application call paths before disposition; do not treat lack of symbol evidence as proof of absence.
3. Review remaining native advisories, licenses and distribution requirements. No untrusted database imports, arbitrary SQL or network content parsing in this candidate.
4. Verify 16 KiB runtime/page size and APK packaging separately. Production key lifecycle, failure preservation, backup policy and migration gates remain open.

Disposition: isolated synthetic encryption and Keystore PASS; native security review incomplete. Do not merge this candidate to production on the basis of the above test counts.
