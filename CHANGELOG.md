# CHANGELOG

## Visual Alpha 3.5 — 2026-12-30

One concise localized activity prompt replaces repeated guidance. Activity cards keep the shared artwork, radio selection and an inline detail within the selected card. Added compact light and 200% Czech capture targets and a large-text journal transition regression.

## Visual Alpha 3.4 — 2026-12-30

Moved day choices below panorama, increased glyph height and outlined both cards. Removed zero count on Home.

## Visual Alpha 3.3 — 2026-12-30

Removed the contradictory empty plan card. Added coach-to-week navigation and localized journal ratios.

## Visual Alpha 3.2 — 2026-12-30

Recorded six-screen comparison and acceptance criteria. [Audit](docs/audits/06d/VISUAL_ALPHA_3_2.md)

## Visual Alpha 3.1 — 2026-12-30

Compact appearance controls and a localized switch to hide or restore the coach portrait.

## Visual Alpha 3.0 — 2026-12-30

Activity share bars, category counts and matching history artwork.

## Visual Alpha 2.9 — 2026-12-30

Localized weekdays, adaptive day tiles and read-only activity or rest details.

## Visual Alpha 2.8 — 2026-12-30

Added original AI-generated equipment illustrations to Activities. Labels and radio semantics retained.

## Visual Alpha 2.7 — 2026-12-30

Rounded bottom navigation, consistent selected indicator and speech bubble for Coach. Kept development warnings.

## Visual Alpha 2.6 — 2026-12-30

Added original AI-generated fictional adult coach portrait as a bundled resource. No remote loading or real user data.

## Visual Alpha 2.5 — 2026-12-30

Added stride and lotus vectors with equal-size plum and sage cards.

## Visual Alpha 2.4 — 2026-12-30

Combined Home greeting and title with the sunrise landscape. Moved sun and reflection clear of text.

## Visual Alpha 2.3 — 2026-12-30

Reduced Home spacing and panorama height. Highlighted Coach and added a localized preview question without collecting answers.

## Visual Alpha 2.2 — 2026-12-30

Greeting and clickable day overview share the existing journal state. Large text choice interaction test added.

## Visual Alpha 2.1 — 2026-12-30

My day now pairs movement and rest actions. Preserve panorama proportions and use the brand glyph for Coach.

## Visual Alpha 2.0 — 2026-12-30

My day with an offline vector sunset and theme-aware shading, gradient shortcuts and system sans-serif headings.

## Visual Alpha 1.10 — 2026-12-30

Keep compact spacing but use one row at large font scales when each tab has at least 112 dp.

## Visual Alpha 1.9 — 2026-12-30

Wrap tabs into two rows below 300 dp or above 130% font scale. Omit the decorative header glyph above 130% to preserve text space.

## Visual Alpha 1.8 — 2026-12-30

Removed inactive Coach outline while keeping its accent. Settings now exposes selection and uses a tonal button when active.

## Visual Alpha 1.7 — 2026-12-30

Settings highlights the selected theme across the row and explains system mode. Shortened the Czech journal count label.

## Visual Alpha 1.6 — 2026-12-30

Overview shows the sample count and newest-first ordering. At capacity the add action is hidden until an entry is removed.

## Visual Alpha 1.5 — 2026-12-30

Activity selection expands one compact detail directly below its row and requests visibility. The sample journal remains temporary.

## Visual Alpha 1.4 — 2026-12-29

Visual Alpha 1.4: dedicated Coach status panel, truthful future capability text, browse activities and return Home, Czech screenshot and navigation regression. No actual recommendations or conversation inputs. [Visual Alpha 1.4 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_PREVIEW.md).

## Visual Alpha 1.3 — 2026-12-29

Visual Alpha 1.3: dedicated calendar-themed Plan preview, direct sample journal entry, Czech/English resources and Czech Plan screenshot coverage; no actual plan or data changes. [Visual Alpha 1.3 evidence](docs/audits/06d/VISUAL_ALPHA1_PLAN_PREVIEW.md).

## Visual Alpha 1.2 — 2026-12-29

Visual Alpha 1.2: persistent localized development status in header and compact decorative hero; regression for status on all destinations. [Visual Alpha 1.2 evidence](docs/audits/06d/VISUAL_ALPHA1_HOME_CLARITY.md).

## Visual Alpha 1 — 2026-12-29

UI-only: distinguished Coach tab, minimum navigation height, direct localized Home Coach shortcut and expanded selection regression. No real coaching, data or dependency changes. [Visual Alpha 1 evidence](docs/audits/06d/VISUAL_ALPHA1_COACH_NAVIGATION.md).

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

## 0.0.1-foundation — local candidate, 2026-12-16
- Preserved approved stage 01–05 design and data documents, visual assets and prototype.
- Created 4 candidate Gradle modules and minimal non-personal foundation screen, build variants, static policy tests and manual budget-gated workflow.
- No Android build, remote commit, APK, production release, real data, paid service or change to original app.

## 0.0.1-foundation — remote import and validation, 2026-12-16
- Imported original 61 files in one commit (2f1200c7818e5ce98fc26a9ab396047f83437d63); all 61 remote blob IDs verified against manifest.
- Re-ran local static checks (0 errors) and policy tests (8/8 PASS).
- Verified published Gradle distribution checksum and AGP baseline compatibility; actual build remains blocked by missing local toolchain/network and unverified hosted CI budget.
- Updated status documents only; approved snapshots unchanged. No APK, workflow dispatch, release or paid service activation.

## 0.0.1-foundation — 06C security update candidate, 2026-12-18
- Prior CI run #6 passed all configured build/quality checks and API35 UI smoke test on ae87bf7.
- Found published critical/high Gradle 8.13 advisories. Pin 8.14.8 distribution, official wrapper JAR and launch scripts; verify SHA-256; disable persisted checkout credentials. No feature or architecture change.
- Prior green run is historical, not acceptance of new candidate. Rebuild and full dependency audit pending; no merge or release.

## CI run #7 — 2026-12-18
Verified exact candidate `9471cf25aee62fa99f7171c97db5c3d551b30792`, run [50383825286](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50383825286). Gradle 8.14.8 confirmed in log, 8/8 policy tests, real DEV/QA assembly, Kotlin tests, Lint, Detekt, verified application IDs, and API35 UI smoke test 1/1 completed. All configured checks passed. APK archive artifact 17265846299; UI evidence artifact 17264819113; both expire 2026-12-21. Prior Gradle advisories remediated at tool version level; complete transitive dependency audit not yet executed.

- Added resolved dependency inventory and fail-closed OSV scan with synthetic unit tests, manual CI only. No product code changes. Candidate pending CI.

## 06C modernization candidate — 2026-12-19
- Run #13 completed dependency inventory, OSV reported 6 affected root classpath versions (prior 13).
- Add temporary root buildscript-only version pins for six flagged packages and Bouncy Castle utility alignment. No product dependency or workflow changes, no release. Hosted validation pending.

## 06C hosted validation checkpoint — 2026-12-19
- Run #14 passed all configured checks and OSV returned 0 known findings; exact candidate APKs DEV/QA uploaded. Runtime graph unchanged versus #13. Physical device and other review gates outstanding; no merge or release.

## DEV physical smoke — 2026-12-19
- Owner removed conflicting old DEV, installed new run #14 DEV, launched Czech foundation screen and confirmed offline reopen. Stable test signing tracked, final security/quality gates remain; no release.

## 06C dependency-verification capture candidate
- Temporary draft workflow captures SHA-256 candidate through existing Android validation with OSV gate retained; no APK upload during capture. Review candidate against exact prior 379 reference hashes and classify remaining items. No strict metadata activated yet.

Run #15 passed configured gates and captured 762 candidate checksums; 665 independently matched (97 pending, registry access blocked), 51 extra captured binary coordinates include 5 OSV-affected versions; normal fresh-cache diagnostic candidate prepared, local 43/43 tests PASS, hosted not run. See docs/audits/06c/RUN15_HANDOFF.md. No active verification metadata, APK upload or merge.

Run #16 (2026-12-19; exact 30de6eb4ebb47a0e5f0d302610d4b074535cdc9c) failed at final normal-cache security gate: 283 matching downloaded binaries, 37 extra versions beyond preflight, 334 union scanned, 5 affected versions / 6 advisory IDs confirmed present in normal validation (not proven executed or release-runtime dependencies). Preflight/real Android builds, manifest, Lint, domain/Detekt and 1/1 emulator PASS. Exact scoped graph unchanged; no APK upload. Trace-only next candidate retains gates and records actual scope/direct parent/chain for the five old versions. Extracted static 0 errors and 48/48 policy/unit tests (5 new), YAML/bash/gate ordering PASS; hosted trace NOT RUN. 665/762 independent checksum matches unchanged; 97 pending; no strict verification metadata, merge or 06D. See docs/audits/06c/RUN16_HANDOFF.md.

## Visual Alpha 3.7 — 2026-12-30

Centralized existing rounded shapes in BangerShapes; migrated nine components without intended geometry changes. Validation pending.

### 2026-12-31 — 3.7

Moved BangerShapes into feature/home to resolve the architecture violation in #236 without changing the policy.

## Visual Alpha 3.8 — 2026-12-31

Above 1.3× font scale keep the preview label and Settings visible, with the brand in accessibility semantics. No font scaling override.

## Visual Alpha 3.9 — 2026-12-31

Reviewed six screens and recorded remaining device checks. Documentation only. [Review](docs/audits/06d/VISUAL_ALPHA_3_9.md)

## Visual Alpha 4.0 — 2026-12-31

Prepared Visual Alpha 4.0 development package from unchanged 3.9 app code. Android versionName remains 0.0.1-foundation.

## Visual Alpha 4.0 — device follow-up

Recorded owner-reported physical launch and added optional DEV 4.0 update preflight. No app, workflow or signing key changes.

## Visual Alpha 4.1

Synchronize edge-to-edge icon styles with the active app theme.

## Visual Alpha 4.2

New local vector sunset and gradient day choices. Existing navigation, labels and data flow retained.

## Visual Alpha 4.3

Updated coach card, shortened localized copy and removed redundant inline Home action. No personalized advice.

## Visual Alpha 4.4

Plan reuses activity artwork and the rest glyph. Enlarged text gets the full card width. Emulator validation pending.

## Visual Alpha 4.5

Use compass for Other in the chart. Emphasize selection and make room for large labels in Activities and Overview. Validation pending.

## Visual Alpha 4.6

Wide Home pairs the day banner with choices at standard scale. Validate Foundation and inspect landscape capture. Seal only a verified test package, using QA if DEV identity preflight fails. Device test pending.

## Visual Alpha 4.6 review

Separate QA preview prepared. Added standard landscape capture alongside 200% and removed temporary workflow steps.

## Visual Alpha 4.6 follow-up

Added explicit QA 4.6 package, version and signer preflight with v2 verification. DEV remains the default.

## Visual Alpha 4.7 — usability review

Added optional offline review of exported QA permissions and emulator test evidence. App unchanged.

## Visual Alpha 4.8

Recorded visual acceptance boundaries and the proposed transition to synthetic integration tests. No runtime changes. [Review and checklist](docs/audits/06d/VISUAL_ALPHA_4_8.md)
