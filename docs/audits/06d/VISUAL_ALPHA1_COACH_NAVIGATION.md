# Visual Alpha 1 — Coach entry and navigation

Date: 2026-12-29. Isolated non-production branch based on PR #4 exact head `41882ed6d29357b12736ded3b69ab22a242eef62`. Existing 06D–06G visual milestones and synthetic journal are reused, not replaced. Full foundation and data gates remain open.

## Scope and acceptance
UI-02 / DESIGN_SYSTEM section 6: keep five equivalent bottom tabs, make Coach visually recognizable even when unselected, use existing theme roles, keep selected semantics truthful and ensure minimum 48 dp height. Add a direct Coach shortcut to Home using the existing shortcut component. Coach continues to be explicitly an unavailable preview, without recommendations, real data or a new coach engine. No new dependency, permissions, storage, workflows, data access, signing or production change.

## Implemented
- On unselected Coach, show a primary-colored outline around the existing glyph pill; on selected Coach use primary/onPrimary. Other selected tabs continue using primaryContainer/onPrimaryContainer. Labels remain selected only when actually active. Navigation remains same order, accessible selectable group, same test tags, equal-width normal layout and scroll fallback. Navigation glyph styling factored into a short presentation-only function.
- A Home shortcut opens the existing Coach panel with localized preview text. Czech and English use resource strings, default Czech. No new action beyond navigation.
- Extend native Home shortcut regression to Coach, verify selected/unselected state for all three shortcut destinations and Home.

## Evidence (local)
- Exact six target source/resource blob SHAs checked against the GitHub connector before editing.
- `python3 tools/quality/check.py`: 0 errors. `python3 -m unittest discover -s tools/quality -v`: 87/87 PASS (existing policy/fixture tests, not Android device tests). Static gate re-run following extraction of the glyph function: 0 errors.
- Matching 50 resource keys across default/Czech/English; all feature resource references resolve. Kotlin changed files under review thresholds and max line length 120. No project dependency graph/manifest change.
- Calculated solid-color contrast for primary/muted labels and selected glyph roles (8/8 pairs pass 4.5:1 text / 3:1 icon targets; range 6.91–11.71). Not a rendered contrast or accessibility audit.
- Native Kotlin compilation, Detekt/Lint, actual Android test, visual evidence, large font/TalkBack, APK size and Kotlin coverage remain pending. Local Android SDK/Gradle unavailable; no APK built/published. No replacement of PR #4 or PR #5.

## Next validation
Run the existing manual Foundation workflow in full `foundation` mode on this exact branch (DEV/QA/unsigned build, strict dependency gates, Lint, Detekt, device test and actual light/dark screenshots). Do not upload or distribute an APK while license/device/release gates remain open. Check Home Coach shortcut, all five bottom labels, outlined/filled Coach state, compact layout and scroll reachability. If full gate fails, review accurate logs before changing code; no gate suppression.

## Hosted result — Run #199, 2026-12-29

[Run 52625897012](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52625897012) completed SUCCESS in full foundation mode on exact source `f2461f92d9742714cc0d32c05d49ad21b5fbb36a`. Required verify steps all passed, including strict DEV/QA/unsigned release build, Lint, Detekt, merged manifest, emulator, normal dependency scan and trace gates. Unselected alternative jobs and failure-report upload were skipped, not counted as PASS. All four artifact archives independently verified by GitHub digest, byte size and ZIP integrity (IDs 18188822678, 18188589756, 18188202758, 18187339663). Native emulator XML: 8/8 tests, zero failures/errors/skips including extended Coach Home shortcut. Preflight 297 versions, normal build union 324 packages, zero known OSV findings; 273/273 cached binary matches. APK bytes (inventory only): DEV 26,698,644; QA 26,698,640; unsigned release 21,004,269. No retained APK. Source baseline: 18 production Kotlin files/1,026 source lines, 3 test files/151 source lines, 0 exact cross-file fragment candidates (not comprehensive duplicate or complexity audit). Nine real 320x640 images inspected: Czech dark Home/Activities and English light Home and dark six destinations. All five compact bottom labels legible; Coach outlined when unselected and filled when active, new shortcut visible. Full technical preview card at bottom of compact Czech/English Home is below first viewport; native scroll-to test passes. Physical, enlarged text, screen reader, full license/notice and release acceptance remain open. Next: persistent concise development status in header and compact hero (see [Visual Alpha 1.2](VISUAL_ALPHA1_HOME_CLARITY.md)).
