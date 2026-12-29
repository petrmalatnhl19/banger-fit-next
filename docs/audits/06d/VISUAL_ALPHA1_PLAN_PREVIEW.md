# Visual Alpha 1.3 — Plan preview

Date: 2026-12-29. Isolated draft PR #6; previous exact source `540f1453e490fbbe86a1e99b72a1fb89079392ea` verified by [run #200](VISUAL_ALPHA1_HOME_CLARITY.md#hosted-result--run-200).

## Scope and acceptance
Plan dark screenshot in #200 showed a generic empty-state card. Give it a distinct calendar-themed empty state and clearly separate the two available sample navigation actions from unavailable planning. Reuse existing calendar glyph, theme roles, responsive single column and 48dp minimum targets. No real calendar, plan generation, scheduling, recommendations, new health data, storage, dependency or release changes. Keep approved future planner scope deferred.

## Candidate
- Dedicated PlanPanel with outlined empty state and localized explicit text; content wraps, no fixed text heights. Existing browse-activities route retained; second action opens the existing in-memory sample journal (Overview). Both are real navigation, neither creates a plan.
- The development notice remains reachable. New regression checks the empty state, journal navigation and that adding a synthetic activity does not create a plan.
- Three resource sets contain 52 matching keys; no hardcoded UI strings. Extended existing capture script and mock verification to require a tenth image, actual Czech dark Plan. No workflow permission or dependency change.
- Local static check and 87 Python policy tests; exact edited base blobs verified. Native compile/Lint/Detekt, 10 instrumented tests and visual inspection pending hosted run. No local Android SDK.

## Next
Run full Foundation mode, verify exact source, all ten native tests and ten screenshots (including Czech Plan). Check compact display, both actions, selected Plan tab and visible status; any skipped checks remain unverified. Larger-font/TalkBack, physical device, independent license review and production gates remain open. No distribution or merge.
