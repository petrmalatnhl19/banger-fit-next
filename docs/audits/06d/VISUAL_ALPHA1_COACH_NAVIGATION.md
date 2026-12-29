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
