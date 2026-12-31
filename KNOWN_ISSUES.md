# KNOWN_ISSUES

## Visual Alpha 3.5 — 2026-12-30

3.5 is a sample activity picker, not an exercise library or personalized plan. At large font sizes a scroll is expected; verify the selected detail and final action remain reachable. Actual emulator images, physical phone and TalkBack evidence pending.

## Visual Alpha 3.4 — 2026-12-30

Footer is in scrollable content with Scaffold padding. Partial visibility before scrolling is expected. Check compact Home, large text and physical device.

## Visual Alpha 3.3 — 2026-12-30

Verify Czech navigation width, share labels at large font scale and coach navigation in ui-fast.

## Visual Alpha 3.2 — 2026-12-30

Preview hierarchy, ambiguous share bars and incomplete large-text coverage remain open. [Audit](docs/audits/06d/VISUAL_ALPHA_3_2.md)

## Visual Alpha 3.1 — 2026-12-30

Portrait visibility survives activity recreation but is not a permanent profile preference. Physical review pending.

## Visual Alpha 3.0 — 2026-12-30

No persistent records or duration data. Physical review pending.

## Visual Alpha 2.9 — 2026-12-30

Sample week only. Enlarged Plan and physical device review pending.

## Visual Alpha 2.8 — 2026-12-30

Device review and enlarged picker screenshot pending.

## Visual Alpha 2.7 — 2026-12-30

Compact navigation intentionally uses full text labels without icons to preserve content height. Device review pending.

## Visual Alpha 2.6 — 2026-12-30

Physical-device review and optional avatar hiding remain pending.

## Visual Alpha 2.5 — 2026-12-30

Physical-device review pending.

## Visual Alpha 2.4 — 2026-12-30

Home uses a stronger overlay for enlarged text. Physical review pending.

## Visual Alpha 2.3 — 2026-12-30

Physical-device review pending. Foundation retains screenshots and reports only for UI review.

## Visual Alpha 2.2 — 2026-12-30

Home shows the current temporary sample count. Entries have no dates, so this is not a date-filtered activity total. Greeting has no profile data.

## Visual Alpha 2.1 — 2026-12-30

Rest displays a temporary message only. No timer or recovery data. Large type stacks the cards and requires vertical scrolling.

## Visual Alpha 2.0 — 2026-12-30

Home still uses synthetic activities. No personal greeting, recommendations or live integrations. Physical TalkBack remains open.

## Visual Alpha 1.10 — 2026-12-30

Very short windows and physical TalkBack traversal remain unverified. Emulator capture releases rotation lock on exit.

## Visual Alpha 1.9 — 2026-12-30

Two navigation rows consume extra height. Landscape, 200% fonts and TalkBack still need device review.

## Visual Alpha 1.8 — 2026-12-30

Inactive Coach previously looked selected despite correct tab state. Check large font scrolling and TalkBack separately on device.

## Visual Alpha 1.7 — 2026-12-30

Theme selection uses saved UI state only. Fresh launch persistence, large fonts and TalkBack remain open.

## Visual Alpha 1.6 — 2026-12-30

Journal entries remain synthetic and temporary. Full capacity UI and large fonts need separate verification.

## Visual Alpha 1.5 — 2026-12-30

Automatic scrolling requires emulator confirmation. Oversized content may still need manual scrolling at large font scales.

## Visual Alpha 1.4 — 2026-12-29

Run #201 confirmed Plan preview action navigation; Czech detailed notice remains scrollable below first viewport. Coach still inactive by design; native verification of new UI, large font/TalkBack, physical device and licensing gates remain open. [Visual Alpha 1.4 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_PREVIEW.md).

## Visual Alpha 1.3 — 2026-12-29

Run #200 confirmed persistent status and compact Home. Plan remains a technical preview: no actual calendar/scheduling. Candidate native/visual verification, large font/TalkBack, physical and licensing gates remain open. [Visual Alpha 1.3 evidence](docs/audits/06d/VISUAL_ALPHA1_PLAN_PREVIEW.md).

## Visual Alpha 1.2 — 2026-12-29

Run #199 compact Home detailed preview notice was below first viewport but scroll-accessible. New persistent status/compact hero candidate awaits device proof; large font/TalkBack, physical and licensing gates remain open. [Visual Alpha 1.2 evidence](docs/audits/06d/VISUAL_ALPHA1_HOME_CLARITY.md).

## Visual Alpha 1 — 2026-12-29

Visual Alpha 1 candidate: actual Android rendering, compact screen and large font/TalkBack still unverified on this change; no APK distribution pending release/notice/physical-device gates. [Visual Alpha 1 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_NAVIGATION.md).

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

| ID | Severity | State / resolution |
|---|---|---|
| FND-01 | resolved | RESOLVED: private repository and admin/push access verified; 61/61 files imported and checked. |
| FND-02 | blocker | Local Android SDK/Gradle unavailable; previous hosted build and wrapper passed, updated Gradle 8.14.8 validated in run #7. |
| FND-03 | blocker | Owner previously verified budget $0 stop and enabled CI variable; remaining included quota unknown. Manual gated only. |
| FND-04 | high | Previous Detekt/Lint passed; Gradle 8.14.8 upgrade passed CI #7; resolved inventory/OSV gate executed (#8): 13 affected root buildscript versions block merge. |
| FND-05 | high | Real movement assets and qualified review not available. |
| FND-06 | high | Encrypted Room candidate SQLCipher and portable backup not verified; no real data. |
| FND-07 | medium | Garmin actual data and ETA unverified. |
| FND-08 | medium | Android icon variants, full tokens/typography/navigation and UI accessibility pending. |
| FND-09 | medium | No automatic PR gating yet; resolved graph exported; buildscript dependency provenance, full duplicate/secret scanning pending. Limited signature scan completed (see SECURITY_AUDIT_06C.md). |

| FND-10 | high | Actual DEV/QA privacy flags checked from #8 archive; unnecessary DEV test-only activity removed at source, strict gate rejects old DEV; new unsigned release manifest and integrated CI gate not yet tested. |

| FND-11 | high | Gradle 8.14.8 vendor advisory identified; 8.14.9 distribution pin updated, fresh runtime pending. |

| FND-12 | blocker | Modernization run #13 (Gradle 9.9.4/AGP 9.5.3/Kotlin 2.5.0) resolves graph; six root buildscript findings remain; scoped pins candidate pending resolved graph, OSV, complete build and emulator. |

Run #14 supersedes FND-04, FND-10 and FND-12 for the isolated modernization candidate: complete configured validation PASS, no known OSV findings; actual manifests and all labels passed. FND-11 is historical for older quality branch; do not merge that branch independently. FND-02 local toolchain still unavailable, hosted validation works. FND-03 budget recheck required before new compute. Remaining physical-device and full history/security/quality gates open.

| FND-13 | medium | DEV physical installation initially failed due to package conflict; owner removed previous DEV, new install and offline reopen confirmed. Future stable non-production signing/upgrade verification pending, no keys committed. QA phone install not revalidated. |

FND-09 update: initial reachable-history credential-pattern review completed with zero confirmed findings; native dedicated scanner and dependency integrity/license review still pending. See HISTORY_SECURITY_AUDIT_06C.md.

FND-09 update: all inventoried POM licenses reviewed; release-runtime public main-artifact checksums match. Actual CI selected file integrity, native scanner and final license notices/shaded content review remain open.

FND-09: exact Gradle verification metadata capture prepared, 40/40 local tests. Hosted candidate collection, independent review and strict verification still pending. No APK upload during capture.

Run #15 passed configured gates and captured 762 candidate checksums; 665 independently matched (97 pending, registry access blocked), 51 extra captured binary coordinates include 5 OSV-affected versions; normal fresh-cache diagnostic candidate prepared, local 43/43 tests PASS, hosted not run. See docs/audits/06c/RUN15_HANDOFF.md. No active verification metadata, APK upload or merge.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.

## Visual Alpha 3.9 — 2026-12-31

Missing light and enlarged Plan/Coach captures. Confirm gestures and TalkBack on device. First capture intermittently missed My day in #238. Retry passed without proving a fix. [Review](docs/audits/06d/VISUAL_ALPHA_3_9.md)

## Visual Alpha 4.0 — device follow-up

Android reported a package conflict before the successful launch report. Earlier signer unknown. A different debug key is plausible. #239 key continuity is not established. Preflight is manual and specific to #239.

## Visual Alpha 4.0 — physical screen review

Low contrast system status icons in all five dark phone captures. MainActivity calls enableEdgeToEdge before PreviewRoot resolves its own theme. System/app theme mismatch is plausible, not confirmed. Other activity uses compass in picker but a lotus-like symbol in Overview.

## Visual Alpha 4.1

4.1 addresses low-contrast system icons. Phone verification remains open for gestures and three buttons.

## Visual Alpha 4.2 review

On 640×320 with enlarged text the Home panorama leaves day choices below the fold. Review compact landscape header. At 200% portrait the journal link requires scrolling.

## Visual Alpha 4.3 review

Coach light and double captures now available. At 320×640 and 200% font, actions require scrolling. Verify touch access on device. Coach still uses the shared headshot and provides no personal recommendations.

## Visual Alpha 4.4 review

At 200% the seven days fit, with Sunday on its own row. Scroll for full details and actions. Device verification remains pending.

## Visual Alpha 4.5 review

At 200% the last category needs scrolling to fully clear navigation. All four categories passed add and remove tests. Physical check pending.

## Visual Alpha 4.6 review

DEV signing certificate differs from #239. QA is a separate package, not an update. QA runtime on device unverified. At 640x320 scroll for journal and at 200% also for day choices.

## Visual Alpha 4.6 follow-up

The QA preflight detects incompatible signatures. It cannot provide stable signing keys or establish phone installation. No keys stored.

## Visual Alpha 4.6 device report — 2026-12-31

Initial QA 4.6 install and launch confirmed by owner. In-place updates and signing continuity remain unverified.

## Visual Alpha 4.7 — usability review

At 200% in short landscape, scroll beyond the banner for both choices. Phone validation remains open. Lack of INTERNET permission does not establish offline usability.
