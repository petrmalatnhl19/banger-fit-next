# PROJECT_STATE — 2026-12-18
## Authority
Approved by owner in chat: stages 00 (A–K), 01 PRODUCT_SPEC 1.0 + MVP, 02 Kotlin/Compose/Room modular architecture and spikes, 03 DATA_MODEL/SECURITY 1.0, 04 DESIGN_SYSTEM 1.0, 05 VISUAL_PROTOTYPES 1.0. Stage 06 authorized: new private repository, infrastructure, docs, quality/test environment; no changes to original or paid services. Approved docs are frozen snapshots; candidate technologies remain conditional.

## Current stage: 06C FINAL ACCEPTANCE — HOSTED BUILD AND DEVICE SMOKE VERIFIED; SECURITY REVIEW PENDING
- Private repo verified; 06B original import `2f1200c7818e5ce98fc26a9ab396047f83437d63`, 61/61 previously matched original manifest.
- Run #6 [50380196594](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50380196594), exact previous candidate `ae87bf798cbbea8c2f6cbb7c317ed960cf7c61e6`, passed 8/8 policy unit tests, real DEV/QA assembly, Kotlin tests, Lint, Detekt, verified package IDs and 1/1 API35 instrumented UI smoke test. Earlier run #5 timed out on emulator; explicit AVD home fixed it.
- Security audit found published Gradle 8.13 critical/high advisories. Upgrade candidate to Gradle 8.14.8, official distribution and wrapper SHA-256 pins; no product or other version changes. Run #7 passed on updated exact candidate (details below). See SECURITY_AUDIT_06C.md.
- PR #2 stays draft until fresh CI, dependency/secret and other quality gates and exact physical-device evidence complete. Do not equate older green CI with new candidate validation.
- Owner previously confirmed budget $0 stop and CI approval; included compute $0.55/$12 and $0 overage block rechecked before #7. Manual only. No release, no actual personal data, no changes to original application.

## Next step
Run #14 passed all configured hosted gates with zero known OSV findings. DEV phone smoke confirmed; complete remaining secret history, license/integrity and quality checks. Do not merge/start 06D before acceptance. See TOOLCHAIN_EXPERIMENT_06C.md.

## CI run #7 — 2026-12-18
Verified exact candidate `9471cf25aee62fa99f7171c97db5c3d551b30792`, run [50383825286](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50383825286). Gradle 8.14.8 confirmed in log, 8/8 policy tests, real DEV/QA assembly, Kotlin tests, Lint, Detekt, verified application IDs, and API35 UI smoke test 1/1 completed. All configured checks passed. APK archive artifact 17265846299; UI evidence artifact 17264819113; both expire 2026-12-21. Prior Gradle advisories remediated at tool version level; complete transitive dependency audit not yet executed.

## CI run #8 — 2026-12-18
Exact prior candidate `8e89197ab124bfef88713396ebb0b55c518bae6b` passed build, tests and smoke, failed OSV as designed: 315 resolved versions, 57 configurations, 13 affected versions (all root buildscript), 49 distinct advisories. Verified downloaded audit hash. New preflight candidate disables build cache, records root build dependency tree and blocks APK upload until security and emulator gates pass. See DEPENDENCY_TRIAGE_06C.md. No fixes to affected library versions claimed; new CI pending.

## Merged APK manifest checkpoint
Prior run #8 APK archive independently hash-verified; DEV and QA actual binary manifests decoded and both passed privacy flag/permission checks. DEV had an unnecessary test-only exported activity; removed its dependency and now reject it in every variant (prior QA passes new policy, prior DEV predictably fails). New candidate adds 13 tests and a CI gate for DEV/QA/unsigned release; release remains verification-only, no publication. Actual new workflow and release manifest pending; buildscript dependency remediation still blocks merge. See SECURITY_AUDIT_06C.md.
Local extracted candidate checks: 30/30 policy/unit tests and static architecture 0 errors; workflow YAML and bash syntax checks pass. No fresh Android build or CI dispatch performed.

## Run #9 — 2026-12-19
Exact 336f12d8d031c43853007df5b34b1ab1fb5a6f04 run 50395743264: static/graph PASS; OSV 13 buildscript findings FAIL; later build, manifests/emulator/APK upload intentionally skipped. Verified retained root graph and audit archive. Identified AGP path for 12 affected versions and Kotlin KGP for one. Gradle wrapper/bootstrap distribution moved to official 8.14.9 due to newly verified upstream advisories; wrapper JAR unchanged and hash verified. New candidate runtime pending. Proceed with isolated major-toolchain experiment, do not repeat same old failing dependency scan. See DEPENDENCY_TRIAGE_06C.md.

## Isolated modernization experiment
Candidate Gradle 9.9.4 + AGP 9.6.0 + Kotlin 2.5.0 with stable Detekt CLI. No CI or security clearance yet. See TOOLCHAIN_EXPERIMENT_06C.md. Remain 06C; no merge.

## Run #10 checkpoint
Run 50465139962 on exact 07a46b9 failed during dependency graph configuration because AGP 9.6.0 plugin marker could not be resolved. Static tests, toolchain checks and wrapper verification passed; OSV/build/emulator not executed. Corrected isolated experiment to indexed stable AGP 9.5.3 and Build Tools 36.0.0, retain Gradle 9.9.4/Kotlin 2.5.0. New CI pending; no merge.

## Run #11 checkpoint
AGP9.5.3 resolved; failure moved to app configuration for disabled generated resValues. Replaced static launcher labels with normal main/debug/qa Android resources, added label tests and actual APK badging check. Static 30/30 on #11; post-change local verification and hosted CI status tracked separately. OSV still not run on the modernized graph, no APK produced. Hold draft.
Post-change extracted source: 32/32 tests and static architecture 0 errors; workflow syntax and gate ordering PASS. Actual Gradle configuration/build pending.

## Run #13 checkpoint
Exact 0f20ff0, run 50467093524, static/wrapper/inventory PASS; OSV FAIL (6 affected versions / 7 advisories solely root buildscript; previously 13 affected). All subsequent checks skipped. Verified retained audit. Root-script-only remediation candidate, seven pins including aligned BC utility; no app dependency changes. See TOOLCHAIN_EXPERIMENT_06C.md. Recheck exact selected versions, runtime graph, OSV and full build/emulator. No merge or 06D; manual budget gate remains.

## Run #14 checkpoint — 2026-12-19
Exact 4534e69c3c3e9a722cac6ba48306ef2d4923d3ff: all hosted steps PASS; inventory 297 versions, 42 scopes, 0 unresolved, 0 known OSV findings. Actual release runtime graph unchanged (88 pairs) versus #13. All 7 temporary scoped pins verified. Three variants built and manifest/label gates PASS, Lint/domain/Detekt PASS, API35 UI 1/1 PASS. Four downloaded artifacts independently verified. APK DEV/QA available [here](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50467705432/artifacts/17301374648) until 2026-12-22. Physical-device validation and remaining security/quality checks pending; PR #2/#3 remain drafts. No release. Detailed evidence: TOOLCHAIN_EXPERIMENT_06C.md.

## Physical device checkpoint — 2026-12-19
Owner manually downloaded #14 APK archive and attempted DEV/QA install. Both initially failed; after restart DEV installer reported package conflict. Installed-apps screenshot showed both old BANGER FIT – VĚRA and preexisting BANGER FIT DEV. Owner removed only old DEV, installed new DEV successfully, and sent screenshot showing Czech foundation screen ("Technický základ – zatím není určen k používání."). Owner then confirmed successful reopened screen after closing app and enabling airplane mode. DEV install, launch, Czech screen and offline reopen: user-reported PASS (launch screenshot observed). Exact on-device installed APK hash/signing certificate, device logs and force-stop/process state not independently measured; QA physical install not reattempted; no claims of full functional or performance test. Previous BANGER FIT – VĚRA not targeted for removal. Package conflict consistent with a different debug signing key, not proven by certificate comparison. Track stable non-production signing for future upgrades; no private key committed or secret configuration changed. Remaining: full history secret scanning, dependency integrity/license review and remaining foundation metrics, combined PR review. No new hosted CI or production release.

## Reachable-history credential review — 2026-12-19
Five branch histories, 25 commits, 181 unique blobs; 175 text blobs scanned using 222 adapted Gitleaks patterns; 144 raw matches manually classified, 0 confirmed credentials, 0 sensitive filenames. 3 JAR archives structurally checked, 3 PNGs path-only; native scanner not available and inaccessible/deleted refs, logs/artifacts excluded. Not a complete native Gitleaks result. See HISTORY_SECURITY_AUDIT_06C.md. Native dedicated scanner and remaining dependency integrity/license/quality checks still pending; no merge.

## License and published artifact checkpoint — 2026-12-19
297/297 declared licenses obtained from Google Maven or Maven Central, 88/88 release-runtime pairs declared Apache 2.0. All 88 public main artifacts match publisher sidecars (81 SHA-256, 7 SHA-1 fallback). Not exact CI artifact verification or complete legal/packaged license clearance. Evidence in docs/audits/06c/DEPENDENCY_LICENSE_INTEGRITY_06C.md and TSVs. Next: exact Gradle verification metadata capture/review/enforcement, native secret scanner and remaining quality gates. No CI or merge.
