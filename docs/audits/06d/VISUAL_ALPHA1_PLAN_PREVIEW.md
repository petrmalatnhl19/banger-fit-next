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


## Hosted result — run #201
[Foundation run #201](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52630765768) completed successfully on exact source `94ebb43e03f292aa760d5c830907d8a06ca4752a`. Required verify steps passed; separate mode jobs skipped, not passed. Independently downloaded all four archives, checked SHA-256, byte length and ZIP CRC. JUnit 10/10 passed, zero failures/errors/skips, including separation of sample journal and planning. Ten 320×640 PNGs present. Reviewed both Czech and English dark Plan: correct inactive status, both action labels visible, selected Plan tab and persistent header. Czech detailed notice extends below first viewport; existing scroll regression passed. Coach dark image shows original minimal inactive card. Dependencies: 297 preflight, 324 total versions with no known OSV findings; 273/273 actual binary matches. No physical or release clearance.
