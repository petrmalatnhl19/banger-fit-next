# TESTING

## Visual Alpha 3.6 — 2026-12-30

Expect 25 instrumented tests and 27 existing captures. New test selects dark/light and toggles portrait at 200% font scale, reaches preview notice. Native execution pending; test does not verify rendered theme colors.

## Visual Alpha 3.5 — 2026-12-30

Local `bash -n tools/quality/capture_preview.sh` and 4/4 mocked capture tests passed. XML checks: all three locales have 78 unique matching keys; retained category artwork mapping and selection/action tags. Added one instrumented regression at 2x font scale, expecting 24 total tests and 27 screenshots. Native build, emulator, APK size and actual visual review pending. Largest edited Kotlin file: ActivitiesPanel.kt (141 lines); no dependencies or data-layer changes.

## Visual Alpha 3.4 — 2026-12-30

3.3 Foundation 230 passed on 1678aa3 (22/22). 3.4 checks visible ordering and empty link on add/remove. Largest changed Kotlin file: FoundationSmokeTest (267 lines). No dependency or storage changes. Emulator verification pending.

## Visual Alpha 3.3 — 2026-12-30

[UI fast 227](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52831647256) passed on 7e48033. Updated screenshot markers for Monday detail and coach prompt in both languages after that run. bash -n passed. Run 228 stopped before capture. Run 229 failed on old mock labels. Aligned mock hierarchy with 3.3 and ran python3 -m unittest -v test_capture_preview locally (4/4 passed). Full emulator check pending.

Python XML and source checks on changes from daa49f5: 79 unique keys per locale, identical key sets, positional share placeholders and home string references verified. Added navigation test and updated ratio assertions. Android build, emulator, device and size pending. Largest edited Kotlin file: FoundationSmokeTest (253 lines). No dependency or storage changes.

## Visual Alpha 3.2 — 2026-12-30

Reused verified 3.1 evidence, run 52825864662, 21/21 tests. No new build. [Audit](docs/audits/06d/VISUAL_ALPHA_3_2.md)

## Visual Alpha 3.1 — 2026-12-30

3.0 passed 20 tests (52822865403). Added portrait visibility and recreation regression.

## Visual Alpha 3.0 — 2026-12-30

2.9 passed 19 tests (52819687836). Added duplicate count and removal test.

## Visual Alpha 2.9 — 2026-12-30

2.8 passed 18 tests (52817475576). New seven-day selection regression pending.

## Visual Alpha 2.8 — 2026-12-30

2.7 passed 18 tests (52810419770). Recheck category selection, detail and sample journal.

## Visual Alpha 2.7 — 2026-12-30

2.6 passed 18 tests (52806631496). Recheck tab selection, settings and enlarged labels.

## Visual Alpha 2.6 — 2026-12-30

2.5 passed 18 tests (52801877746). Recheck Coach navigation and inactive status.

## Visual Alpha 2.5 — 2026-12-30

2.4 passed 18 tests (52767720111). Validate both choices and contrast in 2.5.

## Visual Alpha 2.4 — 2026-12-30

2.3 passed 18 UI tests (52763464322). Verify Home heading and day choices after layout change.

## Visual Alpha 2.3 — 2026-12-30

[2.2 Foundation](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52760337070) passed. Recheck navigation and screenshots for 2.3.

## Visual Alpha 2.2 — 2026-12-30

Expect 18 Android tests. Verify sample count 0 to 1 to 0 and open both choices with double font scale. All three string resource sets have 60 matching keys.

## Visual Alpha 2.1 — 2026-12-30

Four mocked capture tests passed. Expect 16 Android tests and 25 screenshots. Check rest dismissal leaves the journal empty and movement opens Activities.

## Visual Alpha 2.0 — 2026-12-30

Four mocked capture tests passed with My day and Můj den markers. Expect 15 Android tests and 25 captures. Review Czech Home in both themes and enlarged text.

## Visual Alpha 1.10 — 2026-12-30

Four mocked capture tests passed. Expect 15 Android tests and 25 screenshots. Check Home and Overview at 200% portrait and landscape, then Settings in landscape. Verify PNG orientation. Use only a disposable auto-rotating emulator.

## Visual Alpha 1.9 — 2026-12-30

Four mocked capture tests passed. Expect 15 Android tests and 20 screenshots. At font scale 1.5 navigate Home to Overview to Settings using visible controls.

## Visual Alpha 1.8 — 2026-12-30

Four mocked capture tests passed. Expect 15 Android tests and 19 screenshots. Verify Settings selection, scroll to the notice, then return Home. Capture Czech Home and Settings at font scale 1.5 and restore the emulator setting.

## Visual Alpha 1.7 — 2026-12-30

87 local policy tests and architecture checks passed. Expect 14 Android tests and 17 screenshots including Czech light and dark Settings.

## Visual Alpha 1.6 — 2026-12-30

87 local policy tests and architecture checks passed. Expect 13 Android tests and 14 screenshots. New test removes two sample entries and verifies return to empty state.

## Visual Alpha 1.5 — 2026-12-30

87 local policy tests and architecture checks passed. Expect 12 Android tests and 12 captures including walk-cs-dark. Check switching from first to last without scrolling to the action manually.

## Visual Alpha 1.4 — 2026-12-29

Run #201 passed 10/10 native UI tests, four artifact archives verified. New Coach navigation regression and eleventh screenshot pending hosted validation. [Visual Alpha 1.4 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_PREVIEW.md).

## Visual Alpha 1.3 — 2026-12-29

Run #200 passed 9/9 UI tests; all four evidence archives verified. New Plan regression and tenth Czech screenshot now required in next Foundation run; pending native execution. [Visual Alpha 1.3 evidence](docs/audits/06d/VISUAL_ALPHA1_PLAN_PREVIEW.md).

## Visual Alpha 1.2 — 2026-12-29

Run #199 passed 8/8 native UI tests, all four archive hashes/CRC, nine 320×640 images. Candidate adds one native test; execution pending. [Visual Alpha 1.2 evidence](docs/audits/06d/VISUAL_ALPHA1_HOME_CLARITY.md).

## Visual Alpha 1 — 2026-12-29

Local static 0 errors, 87 policy tests pass, three locale sets match, and eight solid-palette contrast pairs calculated. Extended Android shortcut regression requires hosted native execution. [Visual Alpha 1 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_NAVIGATION.md).

## Final normal build — 2026-12-19

[Run #32](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50527420094) PASS on 8201144: 76/76 Python tests, 0 architecture errors, 273/273 actual binary matches, 324 versions / 0 known findings, DEV/QA/unsigned release build, Lint/Detekt/domain/emulator 1/1. All four artifact ZIPs independently verified. Exact shaded Emoji2 inventory obtained (49 relocated classes, no recognized nested notices; upstream version and attribution unresolved). Stacked PRs clean mergeable but still draft. Latest physical test, current-head history review and release attribution remain open. No distribution or merge. See [RUN32_HANDOFF](docs/audits/06c/RUN32_HANDOFF.md).

## R8 and final foundation candidate — 2026-12-19

Run #31: R8 minification PASS, overall workflow FAIL at report parsing. Original artifact verified and reprocessed offline with corrected duplicate-header handling: 10,928 unique class headers, 1,431 repeated observations, 13 project-namespace classes; no safe source deletion established. 76/76 local policy tests, static architecture PASS. See [R8 evidence](docs/audits/06c/UNUSED_CODE_BASELINE.md). Next: normal full build on updated branch, exact shaded inventory, remaining physical and stacked review. No APK distribution or merge. Earlier evidence applies to its exact recorded input only.

## Latest style checkpoint — run #30

Ktlint PASS on 8a5c89b, 12 files, zero violations; 72 local policy tests passed on formatted candidate. Domain coverage run #27: 3/3 lines, 32/32 instructions, 2/2 tests, no executable branches; not Android UI. R8 reachability candidate prepared; full rebuild and remaining 06C gates pending. [Run 30](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50516954991).

## Security and policy coverage checkpoint — 2026-12-19

[Run 26](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50497755070) passed native history review on exact input f729e4d: 51 commits / 298 blobs / ten exact independently reviewed false positives in both raw scans, zero unreviewed detections. Raw exit codes 42 retained; downstream verdict distinguishes reviewed findings from clean scan. Other jobs skipped. Local Python policy line-event baseline 563/773 (72.83%), 69/69 tests. This is not Kotlin coverage. See [RUN26_HANDOFF](docs/audits/06c/RUN26_HANDOFF.md). Next: Kotlin coverage, formatter, compiler-backed unused analysis, final license notice/shaded review, phone/stacked review. No new Android build or merge.

## Latest hosted checkpoint — run #24 (2026-12-19)

[Run 50490298081](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50490298081) PASS on exact build input `7ee74e7`. 61/61 Python tests, 0 architecture errors, 273/273 exact binary checksum matches, 324 Maven versions / 0 known findings; DEV/QA/unsigned release build, Lint, Detekt, domain and emulator UI 1/1 PASS. APK sizes: DEV 26,502,784 B, QA 26,502,780 B, release unsigned 20,858,453 B. 57 runtime archives reviewed by collector, 47 notice paths (one unique digest); APKs retain five matching paths each. 31 absent direct binaries classified as named variant candidates or POMs. Evidence is not full license clearance. Remaining code coverage, ktlint, compiler-backed unused analysis, final notice/shaded review, native history recurring false positives (raw gate fails), latest phone/stacked review. No APK published or merge. See [RUN24_HANDOFF](docs/audits/06c/RUN24_HANDOFF.md).

## Source quality measurement — 2026-12-19

Local exact-source architecture check PASS; 58/58 Python tests (four new). 103 production Kotlin lines across four files, 29 test lines, largest Kotlin file 43 lines; zero cross-file exact six-significant-line candidate windows. Run `python tools/quality/source_baseline.py` for JSON. This heuristic does not establish semantic duplication, full coverage, compiler-backed unused code or actual APK size. See [SOURCE_QUALITY_BASELINE](docs/audits/06c/SOURCE_QUALITY_BASELINE.md). No new Android build.

## Native history scan — reviewed checkpoint, run #23 (2026-12-19)

[Run 50488975406](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50488975406): raw scanner FAIL (exit 42 in both modes), sanitized artifact independently SHA-256 verified. 45 commits, 265 unique reachable blobs, 5,757,753 bytes across the checked refs. All five distinct candidates (ten detections across the two modes) independently verified as existing Git commit IDs in an audit document. Manual disposition: no confirmed credential in the scanned scope. Automated gate remains fail-closed; no ignore rules, scanner changes or exception applied. New findings require review. See [RUN23_REVIEW](docs/audits/06c/RUN23_REVIEW.md). Remaining: quality baselines, license notices/shaded content, latest device evidence, stacked PR review, and explicit resolution of recurring automated false positives before treating the gate as green.

## Latest verified checkpoint — 2026-12-19, run #21
Exact build input commit: `486513e1e80bfcf49f1f803cabc31d9a2632b17d`. [Hosted run 50487213311](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50487213311) passed every required foundation job step. 54/54 Python policy tests, zero architecture errors, 42 resolution scopes, 297 preflight Maven versions / 0 unresolved / 0 findings; complete fresh-cache OSV union 324 versions / 0 known findings; 273/273 actual binary artifacts match active strict XML (767 checksums), no unknown or mismatched binary. DEV/QA/unsigned release build, labels/IDs and privacy manifest gates, Lint, Detekt, domain tests, API35 emulator test 1/1 passed. All four artifact archives independently SHA-256 verified. Publisher-only job and failure-report upload correctly skipped, not counted as passed. No APK uploaded or production release.

Current remaining 06C acceptance gates: native reachable-history credential scan (manual disposition complete in run #23; automated gate still blocked), ktlint/coverage/duplication/unused-code and build-size baseline per TESTING.md, complete license notice/shaded-content review, latest physical DEV/QA evidence or explicit documented acceptance of remaining limitations, stacked PR review. Run #16 findings superseded by Lint-scope remediation verified in runs #18 and #21. Strict checksum activation verified, not a proof of signature verification or absence of unknown vulnerabilities. No merge or 06D yet. See [RUN21_HANDOFF](docs/audits/06c/RUN21_HANDOFF.md).

## Historical record (superseded where noted)

Historical static results: FOUNDATION_VALIDATION.json. Latest green run #6 on ae87bf7: see PROJECT_STATE.md. Static checks use Python stdlib: module set, explicit project dependency edges and cycles, file/character limits, exact duplicate Kotlin source, domain Android import, foundation manifest and forbidden file types. Unit tests cover success/failure/boundaries. Not a complete AST scan, secret scanner, dependency audit or resolved Gradle graph. Detekt candidate configuration for function/class/complexity; Android Lint, JUnit, Detekt and 1/1 instrumented Compose smoke test passed on ae87bf7; also passed on updated Gradle 8.14.8 candidate 9471cf2 (run #7). Validate ktlint, dependency/secret scanning, unused code, duplicate fragments, test coverage and build size before first merge/feature work; no claim of enforcement until tested.

Test commands in README. Record SHA, tool versions, logs, status (PASS/FAIL/SKIPPED/NOT RUN), evidence. For each stage test both expected and failure paths. Do not treat skipped CI as pass. Never use real user data for tests.

SPIKE-01 build & install; 02 3–5 reviewed motion assets, performance/size; 03 session state/restore, sync; 04 encrypted DB/backup/restore/migration; 05 Health Connect consent, origin and dedup/delete; 06 notifications/update signatures; 07 performance/accessibility. See ARCHITECTURE and SECURITY for acceptance. Test offline, restart, activity interruption, revoked permissions, conflicts, migration and damaged backups. Before private release require all critical cases, accessibility and real-phone evidence; before public release independent content/security/compliance review. Regression test changes and record failures.

Resolved inventory/OSV gate executed in #8; findings block acceptance; Python fixture tests run in standard tools/quality discovery. Any advisory or incomplete scan blocks acceptance. Full Git history secret scanning and dependency integrity/license review still pending.

Merged manifest policy: fixture tests passed; prior exact #8 QA APK-derived XML passes and old DEV intentionally fails for test-only activity now removed at source. Prior DEV privacy flags passed. CI must decode each newly assembled DEV/QA/unsigned release using apkanalyzer, retain XML and pass strict manifest gate before APK artifact upload. No release artifact distribution. New CI not yet run.

Run #13: static 32/32, toolchain/wrapper and inventory PASS, OSV FAIL, remaining steps SKIPPED. Next exact candidate must resolve all seven root script pins, preserve release graph and pass OSV before full build, manifest/label, Detekt, Lint, domain and emulator steps. See TOOLCHAIN_EXPERIMENT_06C.md.

Run #14: all hosted validation steps PASS for 4534e69c3c3e9a722cac6ba48306ef2d4923d3ff; 32/32 static policy tests, actual 297-version graph, OSV 0 findings, build, domain tests, Lint, Detekt, merged manifest and launcher labels, API35 UI test XML 1/1. Artifact hashes checked. Physical device test still NOT RUN. See TOOLCHAIN_EXPERIMENT_06C.md.

## Physical device checkpoint — 2026-12-19
Owner manually downloaded #14 APK archive and attempted DEV/QA install. Both initially failed; after restart DEV installer reported package conflict. Installed-apps screenshot showed both old BANGER FIT – VĚRA and preexisting BANGER FIT DEV. Owner removed only old DEV, installed new DEV successfully, and sent screenshot showing Czech foundation screen ("Technický základ – zatím není určen k používání."). Owner then confirmed successful reopened screen after closing app and enabling airplane mode. DEV install, launch, Czech screen and offline reopen: user-reported PASS (launch screenshot observed). Exact on-device installed APK hash/signing certificate, device logs and force-stop/process state not independently measured; QA physical install not reattempted; no claims of full functional or performance test. Previous BANGER FIT – VĚRA not targeted for removal. Package conflict consistent with a different debug signing key, not proven by certificate comparison. Track stable non-production signing for future upgrades; no private key committed or secret configuration changed. Remaining: full history secret scanning, dependency integrity/license review and remaining foundation metrics, combined PR review. No new hosted CI or production release.

Reachable-history credential review: 222 adapted rules compiled, 3/3 synthetic pattern fixtures PASS; 175 unique verified historical text blobs, 0 confirmed credentials. Not a native Gitleaks scan. See HISTORY_SECURITY_AUDIT_06C.md.

License/provenance audit (run #14 inventory): 297/297 declared POM licenses, 88/88 publisher main-artifact checksums match, AAR/JAR ZIP integrity PASS. Not a new Android build or exact CI artifact verification. Evidence under docs/audits/06c/.

Verification capture candidate: 40/40 local policy/unit tests (8 new), architecture 0 errors, 379 prior exact-reference keys loaded, YAML/bash and gate order verified. No hosted execution yet. Candidate comparison PASS is not security approval, only evidence capture. See docs/audits/06c/VERIFICATION_CAPTURE_06C.md.

Run #15 passed configured gates and captured 762 candidate checksums; 665 independently matched (97 pending, registry access blocked), 51 extra captured binary coordinates include 5 OSV-affected versions; normal fresh-cache diagnostic candidate prepared, local 43/43 tests PASS, hosted not run. See docs/audits/06c/RUN15_HANDOFF.md. No active verification metadata, APK upload or merge.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.

## Visual Alpha 3.7 — 2026-12-30

3.7 acceptance: full Foundation, expected 25 instrumented tests and 27 captures; compare against 3.6 artifact 18281932080 for unchanged geometry. Counts and visual equivalence must be verified, not assumed.

### 2026-12-31 — 3.7

Local graph and size checks passed with the repository policy. Reintroducing the forbidden edge in memory reproduced #236. Expanding shape references in all nine components matched 9e628a7a exactly after removing the obsolete import. This checks source equivalence only.

## Visual Alpha 3.7 validation — 2026-12-31

Run 52860042361 vs 3.6 artifact 18281932080: 27 matching PNG names and sizes. System UI differs. At 640×320, settings content shifted by 1 px and overview by approximately 2 px with residual differences (rows 96–246). No assertion of pixel identity. At 200% font, Activities initially shows only part of the third choice.

## Visual Alpha 3.8 — 2026-12-31

Expect 28 instrumented tests including four independent 200% font activity selection and sample journal flows. Compare 27 captures with #237, accounting for system bars and swipe positions.

## Visual Alpha 3.8 validation — 2026-12-31

Run 52862218893, artifact 18287599542. Attempt 1 passed 28 tests but missed My day during capture and lacked trace evidence. Same commit passed on retry. Compared all 27 names and dimensions to #237. Standard portrait changes confined to system bar. Reviewed wide and enlarged layouts. TalkBack not manually tested.

## Visual Alpha 3.9 — 2026-12-31

Reused #238 attempt 2. XML 28/28, 27 distinct verified PNGs. No runtime changes or repeated CI. [Review](docs/audits/06d/VISUAL_ALPHA_3_9.md)

## Visual Alpha 4.0 — 2026-12-31

Foundation #239 (52923747408) passed. 28/28 emulator tests, 27 PNGs. apksigner verify v2 passed. Debug package cz.banger.fit.next.dev, min SDK 28, target 36, internal receiver permission only. 26898358 bytes. Local sha256sum -c and unzip -tq passed. SHA-256 e37f2077b70c699f06ada421bfa1c6f2fe56e70b727ae4c00b78060906f48cd3.

## Visual Alpha 4.0 — device follow-up

Before describing a candidate as an update to #239, run `python3 tools/quality/dev_update_check.py candidate.apk` with Android Build Tools on PATH. Require exit 0 plus the existing manifest and integrity checks and a real update test. Never uninstall automatically. Local `python3 -m unittest discover -s tools/quality -p test_dev_update_check.py` 3/3 passed. Parser also accepted #239 debug-badging.txt and signer log. CLI with SDK tools not run locally.

## Visual Alpha 4.1

Expect 29 UI tests. Check LIGHT → DARK → recreation → LIGHT → SYSTEM for both icon flags. Verify actual contrast with opposing system/app themes on device.

Run 52936310547, artifact 18316739959. XML 29/29 passed including systemBarsFollowAppAppearance. 27 captures. Checked home-cs-dark/light icons visually on gesture emulator. Three-button hardware pending.

## Visual Alpha 4.2

Review Home in both themes, large font, 200% and landscape. Check journal access and both choice actions.

## Visual Alpha 4.2 review

Run 52938298590, artifact 18319346810. 29/29 tests, 27 PNGs. Reviewed Czech Home dark, light, enlarged, double and wide. Both day choices visible at 200% portrait.

## Visual Alpha 4.3

Expect 29 UI tests and 29 PNGs. Additional Coach light and 200% captures. Test plan access with portrait disabled and return via bottom Home.

## Visual Alpha 4.3 review

#242 stale capture counts fixed (4 local tests passed), #243 width scope fixed, #244 Detekt constants fixed. #245 run 52941926922 artifact 18321385375: 29/29 Android tests including portrait preference and plan access, 29 captures. Reviewed Coach dark, light and 200% against #241 dark.

## Visual Alpha 4.4

Exercise all seven Plan selections and journal navigation at double font scale. Capture Plan in dark, light and double font modes.

## Visual Alpha 4.4 review

Foundation #246 (52949663327), ecf06f31: 30/30 UI tests passed, 31 PNG captures. Compared Plan dark with #245, inspected light and 200% views. Seven selections and journal navigation passed at 200%.

## Visual Alpha 4.5

At 200% exercise add, share visibility, removal and return to empty journal for each category.

## Visual Alpha 4.5 review

Foundation #247 (52951790706), 30/30 UI tests passed, 31 PNGs. Reviewed Activities dark/light/200%, selected Walk and populated dark Overview. Enlarged removal verified by tests only.

## Visual Alpha 4.6

Wide Home pairs the day banner with choices at standard scale. Validate Foundation and inspect landscape capture. Seal only a verified test package, using QA if DEV identity preflight fails. Device test pending.

## Visual Alpha 4.6 review

#248 failed line length, corrected in #249. Foundation #249 (52964526938) passed, 30/30 debug UI tests. QA manifest and v2 signature passed. QA size 26914298 bytes, SHA-256 864d36769b2ddf87ec58c19b245c86ff26e6c40ec256ef22f9acd2e859e6048b verified locally with archive integrity. Foundation #250 (52966321652) passed 30/30, 32 screenshots. Standard landscape shows both choices. Capture tests 4/4 locally.

## Visual Alpha 4.6 follow-up

With Android Build Tools on PATH run `python3 tools/quality/dev_update_check.py --baseline qa candidate.apk` for a proposed update to QA 4.6. Default remains DEV 4.0. Require exit 0, separate manifest and integrity checks and actual device verification. On failure do not offer as an update or uninstall automatically. Seven local unit tests passed. Replayed #249 aapt and signer evidence: QA matched, DEV differed from #239, wrong signer and release package rejected. No new APK tested.

## Visual Alpha 4.6 device report — 2026-12-31

Owner-reported physical QA 4.6 install and launch passed. Coexistence with DEV, offline restart, landscape interaction, system bars and journal behavior unconfirmed. Foundation #251 (52972448843) ui-fast passed on 1265fdec, 94 tools tests including seven update checks. No new emulator run.

## Visual Alpha 4.7 — usability review

Run python3 tools/quality/preview_evidence.py qa.xml results.xml with exported QA manifest and debug JUnit XML from the same Foundation run. #249 passed with 30 cases, including all 10 required interactions. Seven checker tests passed locally. #250 screenshots show legible Home system bars in both themes and both choices at 640x320 standard scale. These are debug captures. No QA offline runtime conclusion.

## Visual Alpha 4.8

Foundation #252 ui-fast passed 101 tool tests, including seven evidence checks. See the four pending physical checks below. [Review and checklist](docs/audits/06d/VISUAL_ALPHA_4_8.md)
