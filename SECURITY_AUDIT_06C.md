# FOUNDATION 06C — security review and remediation (2026-12-18)
Scope: candidate ae87bf798cbbea8c2f6cbb7c317ed960cf7c61e6; evidence from GitHub source and CI #6. Static review is not a comprehensive vulnerability audit.

| Finding | Status |
|---|---|
| Gradle 8.13 official release notes lists 12 published security advisories (1 critical, 11 high) | BLOCKER; upgrade candidate to 8.14.8, retest |
| Build toolchain version integrity | Official Gradle 8.14.8 binary distribution SHA-256 `94da89692fc3ca6d2d0ce6bb48548762ea0f1897ba444286f5c7f3759c7af651`; official wrapper JAR downloaded from upstream tagged source (v8.14.8) independently hashed, matches `ad16bca46cb71bb5887c546860d93992aeee35c1fdaf4a242b0a612375d937e0`. Runtime verification pending CI. |
| Source manifest | No explicit permissions, backup disabled, cleartext disabled, necessary launcher exported only. Merged APK manifest still to verify. No database or health/personal data handling in current code. |
| Direct versions/repositories | Catalog versions pinned; no explicit dynamic version or additional project repositories; transitives and plugin resolution graph not audited. |
| Secret review | Limited signature scan of 61 fetched text files (initial import file inventory plus three text wrapper files); no matching common private key/GitHub/AWS/Google/JWT/quoted secret patterns. Three PNGs, JAR and full Git history excluded. This does not certify absence of secrets. |
| Architecture | Six Kotlin source/test files; largest 43 lines; no application networking/storage logic. Previous policy tests/Lint/Detekt passed. |
| CI permissions | contents:read; pinned checkout/upload actions; manual budget gate; persist-credentials disabled in candidate. Verify upstream advisories and action lifecycle separately. |
| Dependency verification | Wrapper and distribution checksums pinned, but no Gradle dependency verification metadata or complete resolved graph/CVE/license check. Pending. |

Sources (official):
- https://docs.gradle.org/8.13/release-notes.html
- https://docs.gradle.org/8.14.8/release-notes.html
- https://gradle.org/release-checksums/
- https://github.com/gradle/gradle/tree/v8.14.8
- https://developer.android.com/build/releases/agp-8-13-0-release-notes
- https://kotlinlang.org/docs/gradle-configure-project.html
- https://docs.gradle.org/current/userguide/dependency_verification.html

Compatibility: AGP 8.13.2 needs Gradle >=8.13, JDK 17; Kotlin 2.2.21 lists Gradle through 8.14 but officially tested AGP range ends at 8.11.1. Existing AGP/Kotlin pairing passed prior CI but is outside that fully supported AGP range; record as risk, do not claim new runtime support, keep versions unchanged for smallest isolated security update. Run all gates and review upgrade options separately. No production or real data.

Exit gate: fresh CI on updated SHA; inspect resolved runtime/test/build plugin dependencies and known advisories, verify merged manifests, secret scan including history, and remaining TESTING.md gates. No merge or 06D until accepted.
## CI run #7 — 2026-12-18
Verified exact candidate `9471cf25aee62fa99f7171c97db5c3d551b30792`, run [50383825286](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50383825286). Gradle 8.14.8 confirmed in log, 8/8 policy tests, real DEV/QA assembly, Kotlin tests, Lint, Detekt, verified application IDs, and API35 UI smoke test 1/1 completed. All configured checks passed. APK archive artifact 17265846299; UI evidence artifact 17264819113; both expire 2026-12-21. Prior Gradle advisories remediated at tool version level; complete transitive dependency audit not yet executed.

## Resolved-dependency gate (candidate)
The manual workflow now exports exact versions for app DEV/QA/release and instrumented test, module compile/runtime and buildscript classpaths, and selected compiler/Detekt configurations. Queries public Maven coordinates only in batches against https://api.osv.dev/v1/querybatch; incomplete resolution, malformed response, or advisories fail the job. Report retained as an artifact. This is coverage of selected resolved configurations, not a complete license, integrity or Git history audit. OSV database coverage limits remain. Python fixture tests exercise success, findings, incomplete inventory, missing scope and pagination. Actual Gradle resolution and network check pending next CI.

## CI run #8 — triage completed
Run #8 on exact prior candidate `8e89197ab124bfef88713396ebb0b55c518bae6b` completed with build/test gates passing but OSV failed on 13 affected versions, all in root buildscript. No matching advisory in the 88 resolved release runtime versions. See [DEPENDENCY_TRIAGE_06C.md](DEPENDENCY_TRIAGE_06C.md) for verified scope, advisory IDs, next steps and containment. No APK security clearance; do not merge. New preflight candidate not yet run.

## Merged APK manifest review — 2026-12-18
Downloaded run #8 DEV/QA archive artifact 17267325209, SHA-256 `dc9e9598a957a4528de5ba78ea3dd77494f8f7c65bcef94f37ca660020f3e125` independently verified. Exact manifest XML decoded from the two actual APK binary manifests using a temporary local decoder (SDK CLI not installed locally). No APK was installed or run. Both match intended package ID, API 28/36, backup and cleartext false, debuggable true. Each requests only its own AndroidX signature permission, declares a non-exported startup provider, launcher exported and ProfileInstaller receiver exported with android.permission.DUMP. DEV only has exported Compose test ComponentActivity with no intent filters; QA does not. The actual smoke test uses createAndroidComposeRule<MainActivity>(); Android documentation says the empty-activity test manifest dependency is unnecessary for this pattern. Removed its DEV dependency and catalog alias in the candidate; the new policy rejects this test activity in all variants. Do not distribute prior APKs because the separate build dependency gate failed. Release manifest has not been built/inspected.
New CI policy builds an unsigned release candidate for verification only, uses the official apkanalyzer to decode exact APK manifests, checks exact package/SDK/flags/permissions/components, retains XML evidence and never uploads release APKs. Local 13 new fixture tests passed; the historical QA APK-derived XML passes and DEV is deliberately rejected by the tightened rule because of the removed test component. Prior explicit backup/cleartext/permission checks passed both. New workflow integration and actual release manifest pending. The allowlist is scoped to the current foundation, not a general Android security certification; intentional feature changes will need review.
Sources: https://developer.android.com/tools/apkanalyzer ; https://developer.android.com/reference/android/Manifest.permission ; https://developer.android.com/develop/ui/compose/testing

## Run #9 and Gradle vendor patch — 2026-12-19
#9 security preflight behaved correctly: static/graph pass, OSV 13 affected buildscript versions fail, no APK or emulator. Exact graph, report checksum and provenance in DEPENDENCY_TRIAGE_06C.md. Vendor 8.14.9 addresses new critical/high advisories listed in December 10 release notes. Patched distribution pinned SHA-256 `a74b0d619ee5e00f660528209c00d653b176ff2bdd98f449573c5817c74cb8ff`; existing JAR independently hashed matches official 8.14.9 checksum `ad16bca46cb71bb5887c546860d93992aeee35c1fdaf4a242b0a612375d937e0`. No new run; no actual remediation of the 13 Maven versions yet. No distribution or merge.

2026-12-19: reachable branch history reviewed using adapted Gitleaks patterns; 25 commits, 175 text blobs, 0 confirmed credential findings after reviewing 144 raw matches. Limitations and evidence in HISTORY_SECURITY_AUDIT_06C.md. Native scanner/full-history gate remains pending under strict acceptance criteria.

Dependency license/provenance review: declared licenses 297/297, publisher main artifact checksum matches 88/88 release-runtime pairs, 81 SHA-256 / 7 SHA-1. Actual variant, metadata and tooling artifacts of CI not verified; Gradle dependency verification and independent trust review remain open. See docs/audits/06c/DEPENDENCY_LICENSE_INTEGRITY_06C.md.
