# PROJECT_STATE — 2026-12-18

## Visual Alpha 3.6 — 2026-12-30

Settings candidate groups appearance and portrait controls in one card, preserving selection semantics and 48 dp touch targets. Added double-font regression. Foundation #234 retry passed on `9e628a7a94ebfd113d5c65a41e8402fbe36939b8` (run 52848274671). Initial emulator preparation failed; retry passed without code changes. UI evidence artifact 18281932080 retained. Prior visual review reported 25 tests and 27 captures; physical device and TalkBack remain pending. Next: 3.7 visual consistency.

## Visual Alpha 3.5 — 2026-12-30

3.4 verified: Foundation #231 succeeded on `616c71b12ad37251551b2c31eba38930de41834e`; 23/23 instrumented tests and 25 captures were recorded in PR #6. 3.5 UI-only candidate: compact localized prompt, shared category artwork and attached selected detail. No storage, dependency, production or real health-data changes. Foundation #233 passed on `048a6a57301f1a69f92f5ac867cbc49fe4ee6b9f` ([run](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52844557218)). Prior attempt failed resolving Kotlin plugin; retry passed without source or dependency changes. Prior artifact review reported 24/24 tests and 27 captures. Selected detail screenshot, physical device and TalkBack review remain pending. Next: 3.6 Settings.

## Visual Alpha 3.4 — 2026-12-30

Home puts movement and rest first. Empty journal uses a link and populated journal shows a count. Development branch only.

## Visual Alpha 3.3 — 2026-12-30

Sample week first, coach shortcut to Plan, explicit category shares. Preview only.

## Visual Alpha 3.2 — 2026-12-30

Six-screen review of 3.1 complete. Documentation only. [Audit](docs/audits/06d/VISUAL_ALPHA_3_2.md)

## Visual Alpha 3.1 — 2026-12-30

Shared portrait visibility for Home and Coach. Preview state only.

## Visual Alpha 3.0 — 2026-12-30

Journal distribution is derived solely from temporary sample records.

## Visual Alpha 2.9 — 2026-12-30

Interactive sample week in Plan. No personal schedule or journal writes.

## Visual Alpha 2.8 — 2026-12-30

Activities picker with four local decorative images. Synthetic records only.

## Visual Alpha 2.7 — 2026-12-30

Updated navigation, selected state and preview footer. Preview only.

## Visual Alpha 2.6 — 2026-12-30

Static fictional coach portrait on Home and Coach. Preview only.

## Visual Alpha 2.5 — 2026-12-30

Movement and Rest use distinct decorative artwork and opaque panels.

## Visual Alpha 2.4 — 2026-12-30

Home heading and greeting integrated with landscape. Preview only.

## Visual Alpha 2.3 — 2026-12-30

Compact Home and preview-only Coach. Hosted validation pending.

## Visual Alpha 2.2 — 2026-12-30

Visual Alpha 2.1 passed [Foundation](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52755343078) with 16 Android tests and 25 captures. Home summary validation pending.

## Visual Alpha 2.1 — 2026-12-30

Visual Alpha 2.0 passed [Foundation](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52742754622) with 15 Android tests and 25 captures. Day choices pending verification.

## Visual Alpha 2.0 — 2026-12-30

Visual Alpha 1.10 passed [Foundation](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52740621423) with 15 Android tests and 25 captures. First My day visual pass pending emulator verification.

## Visual Alpha 1.10 — 2026-12-30

Visual Alpha 1.9 passed [Foundation verification](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52724386374) with 15 Android tests. Landscape and 200% emulator evidence pending.

## Visual Alpha 1.9 — 2026-12-30

Visual Alpha 1.8 passed [Foundation verification](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52713939090) with 15 Android tests. Compact navigation changes pending emulator validation in PR #6.

## Visual Alpha 1.8 — 2026-12-30

Visual Alpha 1.7 passed [Foundation #205](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52710549291) with 14 Android tests. Navigation changes pending emulator validation in PR #6.

## Visual Alpha 1.7 — 2026-12-30

Overview passed [run #204](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52702754735) on 92b3bdb with 13/13 Android tests. Settings theme selection and compact Czech count are ready for validation.

## Visual Alpha 1.6 — 2026-12-30

Activities passed [run #203](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52701095574) on eb0f37b with 12/12 native tests. Overview now distinguishes empty, populated and full sample journals.

## Visual Alpha 1.5 — 2026-12-30

Coach preview passed [run #202](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52699213275) on f1bc39b with 11/11 native tests. Inline Activities detail awaits Android validation.

## Visual Alpha 1.4 — 2026-12-29

Run #201 verified exact Visual Alpha 1.3 source: 10/10 UI tests, all four evidence archives, both Plan dark locales reviewed. New Coach preview uses a distinct minimalist inactive card and real navigation; native validation pending. [Visual Alpha 1.4 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_PREVIEW.md).

## Visual Alpha 1.3 — 2026-12-29

Run #200 verified exact Visual Alpha 1.2 source: 9/9 native tests, four artifact archives and nine images. Next isolated candidate implements distinct Plan empty state and two navigation actions, with no actual planner. Hosted validation pending. [Visual Alpha 1.3 evidence](docs/audits/06d/VISUAL_ALPHA1_PLAN_PREVIEW.md).

## Visual Alpha 1.2 — 2026-12-29

Run #199 verified prior exact Visual Alpha 1 candidate: 8/8 native tests, all required full Foundation steps, four artifact archives and nine emulator images inspected. New candidate keeps a visible preview header and compact Home hero; native validation pending. [Visual Alpha 1.2 evidence](docs/audits/06d/VISUAL_ALPHA1_HOME_CLARITY.md).

## Visual Alpha 1 — 2026-12-29

Isolated UI candidate builds on PR #4: Coach navigation and Home shortcut implemented; 87/87 local policy tests and static checks pass. Native build, emulator and screenshot verification pending. Production/release gates unchanged. [Visual Alpha 1 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_NAVIGATION.md).

## Security and policy coverage checkpoint — 2026-12-19

[Run 26](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50497755070) passed native history review on exact input f729e4d: 51 commits / 298 blobs / ten exact independently reviewed false positives in both raw scans, zero unreviewed detections. Raw exit codes 42 retained; downstream verdict distinguishes reviewed findings from clean scan. Other jobs skipped. Local Python policy line-event baseline 563/773 (72.83%), 69/69 tests. This is not Kotlin coverage. See [RUN26_HANDOFF](docs/audits/06c/RUN26_HANDOFF.md). Next: Kotlin coverage, formatter, compiler-backed unused analysis, final license notice/shaded review, phone/stacked review. No new Android build or merge.

## Latest hosted checkpoint — run #24 (2026-12-19)

[Run 50490298081](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50490298081) PASS on exact build input `7ee74e7`. 61/61 Python tests, 0 architecture errors, 273/273 exact binary checksum matches, 324 Maven versions / 0 known findings; DEV/QA/unsigned release build, Lint, Detekt, domain and emulator UI 1/1 PASS. APK sizes: DEV 26,502,784 B, QA 26,502,780 B, release unsigned 20,858,453 B. 57 runtime archives reviewed by collector, 47 notice paths (one unique digest); APKs retain five matching paths each. 31 absent direct binaries classified as named variant candidates or POMs. Evidence is not full license clearance. Remaining code coverage, ktlint, compiler-backed unused analysis, final notice/shaded review, native history recurring false positives (raw gate fails), latest phone/stacked review. No APK published or merge. See [RUN24_HANDOFF](docs/audits/06c/RUN24_HANDOFF.md).

## Native history scan — reviewed checkpoint, run #23 (2026-12-19)

[Run 50488975406](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50488975406): raw scanner FAIL (exit 42 in both modes), sanitized artifact independently SHA-256 verified. 45 commits, 265 unique reachable blobs, 5,757,753 bytes across the checked refs. All five distinct candidates (ten detections across the two modes) independently verified as existing Git commit IDs in an audit document. Manual disposition: no confirmed credential in the scanned scope. Automated gate remains fail-closed; no ignore rules, scanner changes or exception applied. New findings require review. See [RUN23_REVIEW](docs/audits/06c/RUN23_REVIEW.md). Remaining: quality baselines, license notices/shaded content, latest device evidence, stacked PR review, and explicit resolution of recurring automated false positives before treating the gate as green.

## Latest verified checkpoint — 2026-12-19, run #21
Exact build input commit: `486513e1e80bfcf49f1f803cabc31d9a2632b17d`. [Hosted run 50487213311](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50487213311) passed every required foundation job step. 54/54 Python policy tests, zero architecture errors, 42 resolution scopes, 297 preflight Maven versions / 0 unresolved / 0 findings; complete fresh-cache OSV union 324 versions / 0 known findings; 273/273 actual binary artifacts match active strict XML (767 checksums), no unknown or mismatched binary. DEV/QA/unsigned release build, labels/IDs and privacy manifest gates, Lint, Detekt, domain tests, API35 emulator test 1/1 passed. All four artifact archives independently SHA-256 verified. Publisher-only job and failure-report upload correctly skipped, not counted as passed. No APK uploaded or production release.

Current remaining 06C acceptance gates: native reachable-history credential scan (manual disposition complete in run #23; automated gate still blocked), ktlint/coverage/duplication/unused-code and build-size baseline per TESTING.md, complete license notice/shaded-content review, latest physical DEV/QA evidence or explicit documented acceptance of remaining limitations, stacked PR review. Run #16 findings superseded by Lint-scope remediation verified in runs #18 and #21. Strict checksum activation verified, not a proof of signature verification or absence of unknown vulnerabilities. No merge or 06D yet. See [RUN21_HANDOFF](docs/audits/06c/RUN21_HANDOFF.md).

## Historical record (superseded where noted)
## Authority
Approved by owner in chat: stages 00 (A–K), 01 PRODUCT_SPEC 1.0 + MVP, 02 Kotlin/Compose/Room modular architecture and spikes, 03 DATA_MODEL/SECURITY 1.0, 04 DESIGN_SYSTEM 1.0, 05 VISUAL_PROTOTYPES 1.0. Stage 06 authorized: new private repository, infrastructure, docs, quality/test environment; no changes to original or paid services. Approved docs are frozen snapshots; candidate technologies remain conditional.

## Earlier 06C status (historical)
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

## 06C verification metadata capture candidate — 2026-12-19
Temporary draft-branch-only change to existing manually dispatched budget-gated Foundation validation workflow. First assert no gradle/verification-metadata.xml exists; refuse regeneration of approved metadata. Preserve inventory and fail-closed OSV before build, SDK/wrapper validation, DEV/QA/unsigned release build, tests, Lint, Detekt, merged manifest/labels and API35 UI smoke. Gradle checksum bootstrap mode `--write-verification-metadata sha256` on actual build/check and instrumented test invocations collects/extends metadata, then move result under build/reports/verification-candidate/verification-metadata.candidate.xml (not active, not committed). Comparison script checks structure (metadata verification enabled, no nonempty trust exemptions, one SHA-256 per artifact, no alternate hashes), compares exact component/version/filename against 379 independently computed reference hashes from three audit TSVs, writes matches, mismatches, candidate-only/unreviewed entries and reference-only entries. Block on mismatch, invalid XML or no overlapping references. Matching 379 possible references does not prove complete coverage, and a successful comparison is explicitly **candidate_only_review_required**. Artifact name foundation-verification-candidate-unreviewed; no APK upload in this temporary capture run. If build/test fails, no final candidate is promoted. No check suppression, no committed generated metadata, no new automatic triggers, no paid dispatch. Docs-only prior successful head remains historical; candidate Gradle run NOT RUN. Local extracted source: architecture 0 errors, 40/40 static policy/unit tests (8 new), 379 reference keys loaded, YAML/bash syntax and gate order PASS. After hosted capture, independently validate remaining actual artifact variants, toolchain and metadata; then commit reviewed metadata, restore normal workflow, enforce strict verification and re-run exact full validation. Do not equate generation with verification. Source: https://docs.gradle.org/current/userguide/securing_dependencies.html ; https://developer.android.com/build/dependency-verification .

Run #15 passed configured gates and captured 762 candidate checksums; 665 independently matched (97 pending, registry access blocked), 51 extra captured binary coordinates include 5 OSV-affected versions; normal fresh-cache diagnostic candidate prepared, local 43/43 tests PASS, hosted not run. See docs/audits/06c/RUN15_HANDOFF.md. No active verification metadata, APK upload or merge.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.

## Run #17 and Android Lint remediation — 2026-12-19
Run 50477220885 on e0af3667d135784290ee21004386746a68c7f942: final cache audit FAIL; trace coverage PASS. Normal-cache archive SHA-256 independently matched GitHub digest. All 42 trace rows identify androidLintTool in app, core/designsystem and feature/home, through lint-gradle 32.5.3. Candidate 387ce08ddd20c1c0dad81c20c4dca09ca01f1ec0 pins Guava, Commons Lang3, HttpClient and aligned BC trio only in these three tool configurations. Readback blob 3001147bf32156d19771099500ac09665dca71ed verified; no runtime configuration changes intended. Existing cache and trace gates unchanged; new binary coordinates must be independently reviewed, not automatically trusted. Full local suite and Gradle build NOT RUN in current environment; no Gradle executable or complete checkout available. Run #18 pending budget recheck and candidate validation. No merge, no strict metadata activation, no APK publication, no 06D. Historical 665/762 checksum review remains incomplete and is not clearance of the new candidate.

## Visual Alpha 3.7 — 2026-12-30

Visual Alpha 3.7 shape-token migration implemented in nine components through `8a4e164e269c4c99c3450e6bac1ce054ed191aee`. Foundation and screenshot comparison pending.

### 2026-12-31 — 3.7

Foundation #236 rejected the home → designsystem dependency. Keep all eight shape definitions internal to feature/home, the sole consumer. Restored the approved design document and module dependencies to 3.6. Full Foundation and visual review pending.

## Visual Alpha 3.7 validation — 2026-12-31

Foundation #237 passed on ea94fbc130fc3b8fcffb3b42cdd5a717272b7ab7. Android build and 25/25 emulator tests passed. UI evidence 18286252109. Wide layout differences remain for 3.8.

## Visual Alpha 3.8 — 2026-12-31

Compact header for enlarged text. Foundation and capture review pending. Wide captures use marker-driven ADB swipes, so scroll offsets may vary.

## Visual Alpha 3.8 validation — 2026-12-31

Foundation #238 attempt 2 passed at d2265a4cd646f5249a7f85cc88bc711ba5703d4a. 28/28, 27 captures. On 320×640 at 200% the first activity moved from y=326 to 251. Three complete choices, fourth reachable by scrolling. Emulator only.

## Visual Alpha 3.9 — 2026-12-31

Emulator review complete for the available captures. No APK delivered or phone verification. Next 4.0 development package preparation. [Review](docs/audits/06d/VISUAL_ALPHA_3_9.md)

## Visual Alpha 4.0 — 2026-12-31

Development APK prepared from 8d1cdc6182fce41eaf6bafb9c6f98a647b6d875e. Temporary encrypted handoff removed. Phone install and usability pending. No production release.

## Visual Alpha 4.0 — device follow-up

Owner reports the preview running on a physical phone after an installation conflict. Basic launch accepted by report only. Exact installed build, resolution method, upgrade path and individual flows unverified.

## Visual Alpha 4.0 — physical screen review

Five owner-supplied Czech dark portrait views reviewed. Home and Overview agree on one sample entry. Plan, Coach and Activities show consistent current navigation. Settings, rotation, offline restart, font enlargement and light appearance are unverified on this device. No private captures published.

## Visual Alpha 4.1

System bars now follow resolved app appearance. Emulator and device confirmation pending.

Foundation #240 passed on 8ca9b82. Device feedback still refers to 4.0. No new APK distributed.

## Visual Alpha 4.2

Home landscape, choice cards and portrait updated. Emulator review pending.

## Visual Alpha 4.2 review

Home implementation 1e326c00 validated in Foundation #241. No new APK distributed.

## Visual Alpha 4.3

Coach preview uses the existing portrait with responsive framing. Validation pending.

## Visual Alpha 4.3 review

Coach 2b642f49 validated by Foundation #245 on emulator. No phone APK distributed.

## Visual Alpha 4.4

Plan reuses activity artwork and the rest glyph. Enlarged text gets the full card width. Emulator validation pending.

## Visual Alpha 4.4 review

Plan ecf06f31 passed Foundation #246. Emulator only. No APK distributed.

## Visual Alpha 4.5

Use compass for Other in the chart. Emphasize selection and make room for large labels in Activities and Overview. Validation pending.

## Visual Alpha 4.5 review

4d806ef0 passed Foundation #247. Emulator only, no APK distributed.

## Visual Alpha 4.6

Wide Home pairs the day banner with choices at standard scale. Validate Foundation and inspect landscape capture. Seal only a verified test package, using QA if DEV identity preflight fails. Device test pending.

## Visual Alpha 4.6 review

QA APK prepared from 5e907b768dd80f346a9fe4508fc130a31b09cc60 (#249). Temporary handoff removed in 702fc30f. Device verification pending.

## Visual Alpha 4.6 follow-up

Added a manual QA update identity check. No app or APK changes. QA 4.6 phone verification remains pending.

## Visual Alpha 4.6 device report — 2026-12-31

Owner confirmed installation and launch of BANGER FIT QA 4.6 (#249) on a physical Android phone. Device smoke check only.

## Visual Alpha 4.7 — usability review

QA 4.6 installation and launch confirmed by owner. Evidence review complete for #249 and #250. Physical interaction and offline checks pending.

## Visual Alpha 4.8

Six-screen review complete. Physical interaction checks pending. No persistence enabled. [Review and checklist](docs/audits/06d/VISUAL_ALPHA_4_8.md)
