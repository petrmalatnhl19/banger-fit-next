# OpenSSL 3.5.10 — actual source authentication (2026-12-21)

**PASS for exact source archive provenance.** This does not certify the compiled crypto provider, Android build, current security review, production application or any FIPS validation.

## Evidence

- Official [download page](https://openssl-library.org/source/) lists 3.5.10, released Dec 1, 2026, and the canonical release-signing primary fingerprint. [Release page](https://github.com/openssl/openssl/releases/tag/openssl-3.5.10) identifies the immutable release. The exact upstream archive, detached signature and checksum were successfully retrieved from its release assets via HTTPS. The [official certificate bundle](https://openssl-library.org/source/pubkeys.asc) was retrieved from the authoritative website. Archive size 53,337,293 bytes.
- Official checksum: `809c73022dfbda5dc7c6c6908cb838d59cbbace61c02f4e6b5cbf0b3c456ca03`. Running sha256sum --check on the actual archive returned OK. The checksum also agrees with [JuliaBinaryWrappers source manifest](https://github.com/JuliaBinaryWrappers/OpenSSL_jll.jl) and the [SourceForge mirror metadata](https://sourceforge.net/projects/openssl-project.mirror/files/openssl-3.5.10/openssl-3.5.10.tar.gz/download). Third-party checksums are corroboration only, not the trust anchor.
- Detached signature SHA256: `4e5d2a47208b18db1859b1c612bdb09b57a53c2941b643ace215081a0582798d`. Official certificate bundle SHA256: `56e106cd1c44bdb117aec24795f6dfbecaa9bfa0a2901b85331f0059aad16d53`.
- GnuPG 2.4.7 verified the detached signature of the downloaded archive; GOODSIG and VALIDSIG recorded with signing subkey C46ED3F2CBEFDA1FDAADA44264ED7B1DCCE71CB2, primary B146647E45A7B33947AB226B2A2C87D161692D40, signature timestamp 2026-12-01 14:25:36 UTC. Primary matches the official website trust anchor, not merely a displayed identity. No expired, revoked or invalid signature status was observed. Normal local Web-of-Trust status was undefined; no ownertrust was assigned. Verification relied on the pinned primary fingerprint published on the official website.
- Initial public key import returned non-zero due to unavailable gpg-agent despite importing public keys. Resolved without changing trust policy: dearmor the public bundle into a fresh isolated keyring and use GnuPG with no auto key retrieval. This separate verification returned zero and the same VALIDSIG. The committed guard uses that path and fails on any verification failure.

## Reproducible guard

See verify_openssl_source.py and test_verify_openssl_source.py. No external binaries or archives are committed. The guard checks all three exact digests, independently verifies the signature in a fresh keyring and requires both pinned signer fingerprints. Future builds must obtain these inputs anew and run the guard just before extraction; do not treat cached verification as approval for different bytes. A new source or key revision requires new review, not a bypass of the guard.

Actual local verification: CLI PASS, and 7/7 unit tests (real signature plus modified archive/signature/key cases, missing signature, wrong fingerprints and malformed/failing status). Earlier flag-guard 12/12 is separate. Android run 99 baseline remains unchanged; no experimental Android binary built. No workflow dispatched.

## Remaining

A read-only environment recheck found Java runtime 21, make, Perl, and GnuPG; no javac, SDK manager or clang available on PATH. Native toolchain and no-cost execution resource confirmation remain pending. A current advisory review is needed immediately before any candidate build. The official and alternate provider production HOLD remains in force. No source archive or user data is published.
