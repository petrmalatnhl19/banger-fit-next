# 07D4 — native provenance and disposition

2026-12-21. Run 79 (commit 3c36def52de390794e5f50d5c0a13aefc6bcef21), job 156464926195: successful evidence collection, not a clean vulnerability verdict.
https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50705807135
Artifact 17397769657, workflow-reported ZIP SHA256 043a0a7b7a97a4ff3f5a6f1e45e521e90bbc0e207f8e349aa94b69906da5e59b, retention 7 days.

## Official archive
Pinned AAR SHA256 a3e7a7b853436fb00114b27e3e61724b1fe8dc67a03cdc24f62047d235839615 matched.
Extracted ELF SHA256:
- arm64-v8a: 1d79ced3c3feeafb7d4b296d8e235fcdc481a1699f100fe297d2108dafdce64c
- armeabi-v7a: 5d62ec033f2c3c9284abaecacb4a008273840e727e7d522749869b4666082994
- x86: e40cbd974ba2ea0e89e23b725cade757a3e51d5ae0d2ca4624d9f5737391846e
- x86_64: 3c9fc231584f0992837602779826a069d55c688f8437d1b3808b38f7eeac2802

All four had .dynsym and no observed .symtab. No targeted ECDSA/DER/RSA symbol matches in these reports; absence of visible symbols in stripped ELF is not proof of dead code removal. No source-to-binary reproducibility established.

## Exact vendor tag gitlinks
- Android v4.22.0: 3645fc3dd799365fffa611a16132887f479a0631
- SQLCipher core: 9c847bda1c2a24f1fdec634399529253163766fc
- SQLCipher LibTomCrypt fork: 476a9579ae94f32b9ea9e2747bfb04b302370259

## Advisory comparison
CVE-2019-17362: upstream fix https://github.com/libtom/libtomcrypt/commit/25c26a3b7a9ad8192ccc923e15cf62bf0108ef94 compared with exact vendor fork src/pk/asn1/der/utf8/der_decode_utf8_string.c blob b2dcf49819eb24f43a0e9e6f5bdc82147bd531e0. The upstream corrective validation is present in vendor source. Source-level fix confirmed; binary correspondence not independently reproduced.

CVE-2026-146431: Debian tracker https://security-tracker.debian.org/tracker/CVE-2026-146431 identifies upstream correction https://github.com/libtom/libtomcrypt/commit/e019291702c064459ee8cbff57fab2098f7f518c in src/pk/ecc/ltc_ecc_mulmod_timing.c. Exact vendor fork file blob ab26ede24b42c8c511a8f8ce89b4b932140694a3 retains the pre-correction digit-count calculation. The identified upstream correction is not present at this source location. This is not a demonstration of exploitable BANGER FIT behavior; database operations reviewed in run 78 do not directly invoke ECDSA signing. No verified alternative mitigation or vendor confirmation yet. Treat applicability as unresolved, not as patched or non-applicable.

Vendor change log identifies fixes for CVE-2018-12437 and CVE-2018-0739 in upstream 1.18.2; individual vendor source and binary confirmation still pending. Native source license file located; distribution notices and compliance pending.

## Decision
HOLD production adoption of this native artifact pending vendor patch or a documented, independently reviewed non-applicability decision with sufficient build/call-path evidence. No paid dependency, no beta library migration, no automatic substitution. Continue offline key lifecycle work in isolation; all runtime passes remain valid for the tested synthetic scope. Re-evaluate the stable supported provider choice after official vendor updates. Do not treat successful run 79 as a security approval.
