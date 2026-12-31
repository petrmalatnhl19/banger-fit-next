# ROADMAP — BANGER FIT

## Visual Alpha 3.6 — 2026-12-30

Validate Settings in both themes and enlarged text, then 3.7 visual consistency. Physical device and TalkBack pending.

## Visual Alpha 3.5 — 2026-12-30

Acceptance: all four category choices, exclusive selection and inline detail; ability to reach the last choice and add a sample at 200% text; compact Czech dark/light/double-font captures. After hosted validation and review, proceed to 3.6 Settings. Physical-device and TalkBack review remain pending.

## Visual Alpha 3.4 — 2026-12-30

Verify Home at compact and enlarged text sizes. Next: simplify Activities labels while preserving category art.

## Visual Alpha 3.3 — 2026-12-30

Next: verify 3.3 on compact screens and enlarged text before Home polish.

## Visual Alpha 3.2 — 2026-12-30

Next 3.3 — clarify Plan, Coach and journal share labels before cosmetic updates. [Audit](docs/audits/06d/VISUAL_ALPHA_3_2.md)

## Visual Alpha 3.1 — 2026-12-30

Review Settings in both themes and verify portrait behavior.

## Visual Alpha 3.0 — 2026-12-30

Check duplicate counts, empty state and compact chart before device review.

## Visual Alpha 2.9 — 2026-12-30

Check sample day selection and layout on compact screens.

## Visual Alpha 2.8 — 2026-12-30

Review compact picker and selected category before physical-device testing.

## Visual Alpha 2.7 — 2026-12-30

Review navigation at 320 dp and double font size before device testing.

## Visual Alpha 2.6 — 2026-12-30

Review Coach and Home, including enlarged text and avatar visibility preferences before release.

## Visual Alpha 2.5 — 2026-12-30

Review day choices in both themes and enlarged text before device review.

## Visual Alpha 2.4 — 2026-12-30

Review compact, enlarged and light-mode Home captures before device review.

## Visual Alpha 2.3 — 2026-12-30

Check Plan visibility at 320 × 640, Coach contrast and enlarged text before device review.

## Visual Alpha 2.2 — 2026-12-30

Verify Home summary changes and both choices at 200% before refining the next screen.

## Visual Alpha 2.1 — 2026-12-30

Verify movement navigation, rest dismissal and dashboard layout before revisiting daily summaries.

## Visual Alpha 2.0 — 2026-12-30

Compare My day with the visual concept in both themes. Preserve compact navigation and 200% reachability before adding dashboard actions.

## Visual Alpha 1.10 — 2026-12-30

Review 200% portrait and landscape captures before starting the reference-based dashboard redesign.

## Visual Alpha 1.9 — 2026-12-30

Verify 150% Czech navigation, then check landscape and physical device accessibility.

## Visual Alpha 1.8 — 2026-12-30

Review 150% Czech Home and Settings on the compact emulator before physical device and TalkBack checks.

## Visual Alpha 1.7 — 2026-12-30

Review Settings in both themes and compact Overview before closing the first six-screen visual review.

## Visual Alpha 1.6 — 2026-12-30

Verify both Czech Overview screenshots and entry removal before Settings.

## Visual Alpha 1.5 — 2026-12-30

Verify inline activity selection and Czech walking screenshot before the next UI change.

## Visual Alpha 1.4 — 2026-12-29

Visual Alpha 1.4: minimalist inactive Coach preview and real navigation; Czech screenshot and regression. Actual Coach engine remains in stage 11. Full native verification before next UI slice. [Visual Alpha 1.4 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_PREVIEW.md).

## Visual Alpha 1.3 — 2026-12-29

Visual Alpha 1.3: distinct Plan empty state, sample activity/journal navigation, Czech screenshot and regression. Real planning stays in its approved later phase; full native verification before further UI slices. [Visual Alpha 1.3 evidence](docs/audits/06d/VISUAL_ALPHA1_PLAN_PREVIEW.md).

## Visual Alpha 1.2 — 2026-12-29

Visual Alpha 1.2: preserve Coach route, make preview status visible before scroll, then full native verification and visual review. [Visual Alpha 1.2 evidence](docs/audits/06d/VISUAL_ALPHA1_HOME_CLARITY.md).

## Visual Alpha 1 — 2026-12-29

Visual Alpha 1: prioritize existing UI shell and explicit Coach entry, then full native Foundation validation and visual review before further UI slices. Keep isolated from recovery and release. [Visual Alpha 1 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_NAVIGATION.md).

## Final normal build — 2026-12-19

[Run #32](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50527420094) PASS on 8201144: 76/76 Python tests, 0 architecture errors, 273/273 actual binary matches, 324 versions / 0 known findings, DEV/QA/unsigned release build, Lint/Detekt/domain/emulator 1/1. All four artifact ZIPs independently verified. Exact shaded Emoji2 inventory obtained (49 relocated classes, no recognized nested notices; upstream version and attribution unresolved). Stacked PRs clean mergeable but still draft. Latest physical test, current-head history review and release attribution remain open. No distribution or merge. See [RUN32_HANDOFF](docs/audits/06c/RUN32_HANDOFF.md).

## R8 and final foundation candidate — 2026-12-19

Run #31: R8 minification PASS, overall workflow FAIL at report parsing. Original artifact verified and reprocessed offline with corrected duplicate-header handling: 10,928 unique class headers, 1,431 repeated observations, 13 project-namespace classes; no safe source deletion established. 76/76 local policy tests, static architecture PASS. See [R8 evidence](docs/audits/06c/UNUSED_CODE_BASELINE.md). Next: normal full build on updated branch, exact shaded inventory, remaining physical and stacked review. No APK distribution or merge. Earlier evidence applies to its exact recorded input only.

## Remaining 06C review — 2026-12-19

Run #30 ktlint PASS, 12 files, zero violations. R8 run #31 dispatched on 88ed66f. Exact #24 runtime license reconciliation 88/88 matched; 57 binary archives, 19 lack outer notice paths; targeted Emoji2 nested JAR collector prepared for next full build. See [NOTICE_AND_DECLARATION_REVIEW](docs/audits/06c/NOTICE_AND_DECLARATION_REVIEW.md). No source dependency deletions, merge or APK distribution. Remaining: review R8, final normal build, notices and physical evidence/stacked review.

## Domain coverage checkpoint — 2026-12-19

[Run #27](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50504378717) PASS on cd545ad, two JVM tests, 3/3 executable domain lines, 32/32 instructions, no executable branches. This does not measure Android UI. Source-style baseline prepared, native ktlint execution pending. Remaining: lint/unused-code scope, final notice/shaded review, latest phone and stacked review. No new APK or merge. See [domain coverage](docs/audits/06c/DOMAIN_COVERAGE_BASELINE.md).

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

Stage 00–05: owner approved (see PROJECT_STATE). Stage 06: private remote and exact foundation import verified (61/61); prior real build and emulator tests passed; Gradle security update validated in run #7; dependency audit completed; run #14 on isolated modernization passed all hosted gates and reported zero known OSV findings; DEV device smoke user-confirmed; remaining security/quality gates pending. Stage 06 exit: verified private remote, reviewed bootstrap commit, budget-safe CI, reproducible Android build, tests/logs, separation of IDs, no secrets. No release.

| Stage | Deliverable | Gate |
|---|---|---|
| 06A | Private repository and local package import — PASS | verified owner, privacy, no original changes |
| 06B | Exact remote import — PASS | 61/61 manifest blob IDs match |
| 06C | Gradle wrapper, CI, real build and SPIKE-01 — STRICT HOSTED PASS; FINAL ACCEPTANCE GATES PENDING | trusted toolchain, verified budget, build/tests, install DEV and smoke UI test |
| 06D | Technical spikes 02–07 in isolated branches | motion assets, session restore, encrypted storage/backup, Health Connect, notification/update, performance/accessibility evidence |
| 07 | App shell, navigation, shared UI | design tokens, offline and theme tests |
| 08 | Profile and personalization | synthetic test fixtures, approved privacy gate |
| 09 | Exercise catalog | verified content, stable IDs, media metadata |
| 10 | Planner and session engine | deterministic state, interruption/restore |
| 11 | Offline Coach | safe rule-based proposals, explanations and alternatives |
| 12 | History/insights | canonical queries, no duplicate metrics |
| 13 | Read-only Health Connect | source/consent/deletion/deduplication tests |
| 14 | Reminders, backup and recovery | optional/quiet, encrypted portable backup |
| 15 | Comprehensive QA | no critical issue, real device validation |
| 16 | Private stable release | owner approval, signing and rollback plan |
| 17 | Future expansions | independent cost/privacy/architecture review |

Milestones: pre-alpha → 0.1 FOUNDATION (MVP 12–16 reviewed exercises and animated guide, no external AI) → 0.2 MOTION expansion (40–60 target) → 0.3 CONNECTED WELLNESS → 0.4 PERSONAL EXPERIENCE → 1.0 private stable → later AI, extra characters, iOS/public subject to review. Stage and release numbers are different. Technical spikes do not authorize deployment or real data collection. Exact scope in PRODUCT_SPEC.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.

## Visual Alpha 3.7 validation — 2026-12-31

Next: 3.8 responsiveness. Check scroll reachability of all activity options at 200% font, header height and wide capture stability for Overview and Settings before final review.

## Visual Alpha 3.8 validation — 2026-12-31

Next 3.9: final visual review, including scrolled content and large text. Monitor intermittent emulator capture failure. Keep APK handoff for 4.0.

## Visual Alpha 3.9 — 2026-12-31

Proceed to 4.0 dev APK provenance and isolation checks, then device review of scrolling, themes and large fonts. No release approval. [Review](docs/audits/06d/VISUAL_ALPHA_3_9.md)

## Visual Alpha 4.0 — 2026-12-31

Next: verify BANGER FIT DEV installation on Android, navigation, large text, light/dark themes, rotation, sample journal and offline restart. Debug signing may differ from earlier dev builds.

## Visual Alpha 4.0 — device follow-up

Next device check: use sample data offline, open Activities, add Walk, verify Overview, rotate, switch themes, inspect large text and restart. Journal is temporary. Before the next handoff decide on persistent DEV signing with owner approval for key custody.

## Visual Alpha 4.0 — physical screen review

Prioritize status and navigation bar contrast across app/system theme combinations, including changing appearance without restart. Check gesture and button navigation. Then unify Other activity icon, remove redundant Coach home action, and review portrait prominence and repeated preview copy while retaining clear development disclosure.

## Visual Alpha 4.1

Validate system bar appearance before further visual work.

Next 4.2 Home refinement. Recheck system bars in the next physical build.

## Visual Alpha 4.2 review

Next: refine Coach portrait and actions. Address short landscape Home space before next APK.

## Visual Alpha 4.3 review

Next 4.4: refine sample Plan and add light and enlarged Plan captures.

## Visual Alpha 4.4 review

Next 4.5: align Activities and Overview artwork, including Other. Recheck short landscape Home before the next APK.

## Visual Alpha 4.5 review

Next 4.6: review short landscape Home and prepare physical DEV build after validation.

## Visual Alpha 4.6 review

Next: verify QA installation alongside DEV, system bar contrast, both day choices in landscape and sample journal on phone.

## Visual Alpha 4.6 follow-up

Check QA candidates against #249 before offering an update. Next: device installation alongside DEV, bars, landscape choices and journal.

## Visual Alpha 4.6 device report — 2026-12-31

Installation and launch confirmed. Next: check system bar contrast in both themes, Movement and Rest in landscape, and sample add/remove on the physical phone.

## Visual Alpha 4.7 — usability review

Next: phone check on existing QA 4.6. Verify system bars in dark and light, both landscape actions, sample entry add/remove and cold launch offline.

## Visual Alpha 4.8

Next proposed step: isolated recovery write tests in the existing study. Keep the visual branch separate. Phone checklist remains open. [Review and checklist](docs/audits/06d/VISUAL_ALPHA_4_8.md)
