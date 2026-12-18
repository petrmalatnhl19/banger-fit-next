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
