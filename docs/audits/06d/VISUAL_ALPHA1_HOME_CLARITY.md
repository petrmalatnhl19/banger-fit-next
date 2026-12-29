# Visual Alpha 1.2 — home clarity and visible preview status

Date: 2026-12-29. Follow-up inside the isolated Visual Alpha 1 PR #6, exact prior source `f2461f92d9742714cc0d32c05d49ad21b5fbb36a`, [run #199 evidence](VISUAL_ALPHA1_COACH_NAVIGATION.md#hosted-result--run-199-2026-12-29). No production or database changes.

## Rationale and acceptance
All nine 320×640 emulator images from #199 were reviewed. On compact Home, expanded navigation shortcuts pushed the detailed technical-preview notice below the first viewport even though it remained scrollable. Keep the approved Purple Luxury light/dark palette and all actions. The concise truthful development indicator must be visible without content scroll on every destination, including both themes. Full detailed notice remains reachable. Decorative hero ribbon should be shorter without reducing touch targets or text sizes. No real data, exercise advice, coach engine, permissions, dependencies, storage, workflows or release changes.

## Implementation
- Shared header: existing localized preview_status resource (Czech “Vývojová verze”, English “Development version”) below the brand. Bounded text column supports wrapping and uses existing onSurfaceVariant/caption roles; stable test tag preview_header_status. Header stays outside the scrolling content.
- Compact existing decorative Home hero ribbon from 60dp to 48dp; change inter-element gap from 6dp to 4dp (approved 4dp grid). Keep primary action at minimum 48dp, all shortcuts/text and detailed notice intact; no extra layout or art dependency.
- New instrumented regression checks persistent visible status on Home before/after scrolling and every destination. Existing tests remain intact.
- Local source and document input blobs checked against remote SHA. Static architecture 0 errors; 87 existing Python policy tests, resource-key parity and line-length checks verified before commit. No Kotlin compiler/SDK available locally. Native build, Lint/Detekt, test and screenshot checks pending. Prior #199 PASS applies to prior exact source only.

## Next
Full foundation mode for this exact candidate. Inspect valid new Home Czech dark and English light screenshots: visible status, all bottom labels, no obscured text/action, and compact hero. Confirm nine native regression tests including persistent status; do not treat skipped paths as passes. Large font/TalkBack, physical device proof, licensing and release gates still open. No retained/production APK. Stay isolated from recovery PR #5 and main.


## Hosted result — run #200
[Foundation run #200](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/52628287712) completed successfully on exact source `540f1453e490fbbe86a1e99b72a1fb89079392ea`. All required verify steps passed; separate mode jobs skipped, not passed. Independently downloaded and checked all four ZIPs against published byte lengths, SHA-256 and CRC. JUnit: 9/9 passed, no failures, errors or skips, including persistent status. Nine 320×640 PNGs present; visual review of Czech dark and English light Home shows status visible, all five labels readable, primary action unobscured. Detailed notice starts near the fold and remains scrollable. Plan dark image shows the original minimal empty-state card. Dependencies: 297 preflight, 324 total versions scanned, no known OSV findings; 273/273 actual binary matches. No new physical or release clearance.
