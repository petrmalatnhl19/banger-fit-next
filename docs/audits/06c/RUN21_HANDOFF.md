# Run #21 — first full foundation validation under strict dependency verification

## Latest verified checkpoint — 2026-12-19, run #21
Exact build input commit: `486513e1e80bfcf49f1f803cabc31d9a2632b17d`. [Hosted run 50487213311](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50487213311) passed every required foundation job step. 54/54 Python policy tests, zero architecture errors, 42 resolution scopes, 297 preflight Maven versions / 0 unresolved / 0 findings; complete fresh-cache OSV union 324 versions / 0 known findings; 273/273 actual binary artifacts match active strict XML (767 checksums), no unknown or mismatched binary. DEV/QA/unsigned release build, labels/IDs and privacy manifest gates, Lint, Detekt, domain tests, API35 emulator test 1/1 passed. All four artifact archives independently SHA-256 verified. Publisher-only job and failure-report upload correctly skipped, not counted as passed. No APK uploaded or production release.

Current remaining 06C acceptance gates: dedicated native reachable-history credential scan (adapted-rule review already done), ktlint/coverage/duplication/unused-code and build-size baseline per TESTING.md, complete license notice/shaded-content review, latest physical DEV/QA evidence or explicit documented acceptance of remaining limitations, stacked PR review. Run #16 findings superseded by Lint-scope remediation verified in runs #18 and #21. Strict checksum activation verified, not a proof of signature verification or absence of unknown vulnerabilities. No merge or 06D yet. See [RUN21_HANDOFF](RUN21_HANDOFF.md).


## Artifact evidence
- foundation-ui-test-evidence: artifact 17310370353; sha256:c5afe9a32db5f21acf26269acf0dbdbee2118dcacb57348a31773590cf0a9f9a; downloaded and locally verified.
- foundation-normal-cache-audit: artifact 17310205827; sha256:4dccb4e1764ab9e8f73e7d79cce4f86b58ec2968cd10326a81b7520a2830f282; downloaded and locally verified.
- foundation-apk-manifests: artifact 17310015704; sha256:28c32ae42e9854f6941d8026a7d7efcf18328d050da0a8b9f5e67a867e69cf80; downloaded and locally verified.
- foundation-dependency-audit: artifact 17309521412; sha256:02ac5e6147a6e29aea48c3264be2d8338eef3ad0be2c304383a3e8f3a7b430d0; downloaded and locally verified.
- DEV: cz.banger.fit.next.dev / BANGER FIT DEV; QA: cz.banger.fit.next.qa / BANGER FIT QA; release: cz.banger.fit.next / BANGER FIT. All allowBackup=false and usesCleartextTraffic=false.
- XML emulator result tests=1 failures=0 errors=0 skipped=0. No on-device evidence for exact run #21 and no APK was uploaded.
- Local comparison parsed active Gradle XML and checked each of 273 cache rows by full group/module/version/artifact/SHA-256; 273 exact matches. All 767 approved metadata entries preserved, including five additions from run 20.
- Release branch remains draft; docs-only checkpoint, no new CI requested. Budget settings unchanged.
