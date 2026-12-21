# 07D4 — native crypto provider decision (2026-12-21)

Status: proposed contingency and explicit production HOLD. This document does not approve any new dependency, private fork, expenditure, production merge, or relaxed security requirement.

## Verified additional evidence

The exact Android release source revision is [3645fc3dd799365fffa611a16132887f479a0631](https://github.com/sqlcipher/sqlcipher-android/tree/3645fc3dd799365fffa611a16132887f479a0631). Its [LibTomCrypt Android.mk](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/jni/libtomcrypt/Android.mk#L360-L380) explicitly includes ecc_sign_hash.c, ltc_ecc_mulmod.c and ltc_ecc_mulmod_timing.c in the static library source list. Its [SQLCipher Android.mk](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/sqlcipher/src/main/jni/sqlcipher/Android.mk#L60-L80) selects the LibTomCrypt static archive by default, with a separate OpenSSL libcrypto setting. The candidate runtime reported LibTomCrypt. This establishes build-source inclusion, not that these functions remain linked or reachable in the stripped shipping library. Absence of exported symbols is not proof of absence. The source concern recorded in [run 79](../audits/07d/run79-native-provenance-disposition.md) is not resolved and is not an assertion of app exploitability.

The [pinned vendor README](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/README.md) documents a source-build alternative using OpenSSL and Android ABI-specific static libraries. OpenSSL's [official roadmap](https://www.openssl-library.org/roadmap/) identifies the 3.5 LTS series as supported until April 2030. That series is a potential research candidate only; neither an exact patched release nor Android compatibility nor a replacement binary has been approved.

## Decision and escalation order

1. **Prefer an official stable vendor artifact.** Recheck official releases and source revision for the relevant security fix, pin exact artifact digest and verify provenance. Alternatively require independently reviewed evidence that the identified defect cannot affect the exact binary (including static linking/reachability, not just public symbols). Vendor confirmation can inform review; it is not sufficient by itself. Retain the current branch and evidence.
2. **If the official route is unavailable, evaluate an isolated OpenSSL source-build feasibility study.** Use only verified upstream stable source and a supported, patched OpenSSL release selected at study time; pin all revisions, toolchain, ABI configuration, licenses and hashes. Do not fetch untrusted prebuilt cryptographic archives. Use a separate candidate branch and synthetic data; no production dependency changes, no paid jobs/services, no disabled checks. Stop if a maintained, reproducible, auditable supply chain or zero-cost build is not feasible. Do not commit generated native binaries directly as a shortcut.
3. **If neither path passes**, keep release blocked and request a separate architecture decision on alternative, maintained encryption solutions. Do not fall back to unencrypted storage, self-designed cryptography, destructive migration or security exceptions.

## Evidence required before changing the HOLD

- Exact source and full transitive native dependency inventory (SBOM), current advisory review, source integrity, artifact digest and auditable build provenance. For the OpenSSL route: verify compile/link configuration, map and binary evidence that the selected crypto provider really is OpenSSL and that the concerning LibTomCrypt code is excluded from distribution. Independently review that evidence.
- Reproducible, pinned CI build with tracked toolchain and source digests; compare independent build security-relevant outputs and explain any nondeterministic metadata. No secret material in logs or artifacts.
- Validate installed native contents, runtime provider identity and architecture coverage for the supported ABIs, plus real 16 KiB tests and both ELF/ZIP alignment gates described in [release acceptance](07D4_RELEASE_ACCEPTANCE.md). Distinguish runtime tested ABIs from packaging-only evidence.
- Re-run the existing 128-test baseline (90 static, 38 Android in run 99), and add provider replacement compatibility and non-destructive reopen/upgrade checks using synthetic databases. Verify key wrapping, integrity failure handling, crash recovery and no silent recreation. No real user database.
- Exact distribution licenses, third-party notices and maintenance plan: responsibility for tracking upstream fixes, refresh procedure, rollback without data loss and documented update acceptance. No claim of independent review until it has actually happened.
- All existing release gates must still pass; this decision does not bypass recovery integration or production APK checks.

## Vendor questions (draft only; not sent)

For the exact Community Android 4.22.0 AAR: Which immutable LibTomCrypt revision and build configuration produced the distributed binary? Is the upstream change associated with CVE-2026-146431 present, or is the affected path excluded? Is there an official stable replacement or published build attestation that can establish this? What is the intended maintenance path for the default crypto provider? No project/customer data needs to be disclosed.

## Immediate next work

Verify availability of an official reviewed replacement. If unavailable, perform a bounded read-only feasibility check of the supported-source route and its toolchain/maintenance requirements before approving any experimental build. No new CI run is warranted merely for this documentation change.

## Feasibility review result

The [bounded source feasibility assessment](../audits/07d/openssl-source-feasibility.md) identifies OpenSSL 3.5.10 as a potential study source, a critical provider flag parity requirement, vendor toolchain and missing execution/source-verification prerequisites. No build was authorized or launched. The next step is integrity verification of the signed source and confirmation of a no-cost native build environment before isolated x86_64 feasibility. The release HOLD is unchanged.
