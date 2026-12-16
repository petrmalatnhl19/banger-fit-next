# AGENTS — BANGER DEVELOPMENT STANDARD 1.0

## Scope and authority
Work only in `petrmalatnhl19/banger-fit-next` after verifying owner, repository ID, privacy and branch. Never change `banger-fit-vera` or any other BANGER repo. Never upload real personal data, health data, credentials, signing keys or private backups. Approved requirements and architecture are PRODUCT_SPEC, ARCHITECTURE, DATA_MODEL, SECURITY, DESIGN_SYSTEM and VISUAL_PROTOTYPES 1.0; approval log in PROJECT_STATE. In conflicts stop for a decision, not ad hoc reinterpretation.

## Work protocol
1. Read PROJECT_STATE, ROADMAP, applicable ADR and spec; verify remote main, branches and open PRs; detect overlapping work. Select exactly one next task, define acceptance and scope before editing.
2. Use a short-lived branch and PR; never overwrite other work. Keep changes small, reproducible and reversible. Reuse shared components, rules and repositories. Do not duplicate data ownership.
3. Run real checks; record commit, commands, results, errors and runtime limitations. A skipped job is not PASS. A build is not installation; installation is not production verification. Update docs and known issues. Do not merge until required checks truly pass and no active blocker; initial bootstrap is a separately reviewed operation.
4. No paid services, secret changes, broad data access, major architecture change, release signing or destructive operation without explicit approval. CI is budget gated. No production deployment until owner approval and device/security evidence.

## Architecture
Kotlin/Compose, local-first, Room planned; simple modular monolith. Presentation uses domain contracts; domain has no Android/UI/storage dependencies; concrete data/platform adapters remain separate; app is composition root. Never create empty modules for hypothetical needs. Cross-feature interaction through shared contracts. No cyclic dependencies. Verify resolved graph, not just file naming.

## Code quality
Review thresholds: HTML 300 lines, CSS 400, JS/TS 400, Kotlin/Dart 500, UI component 250, function 60, Kotlin file 40,000 chars, cyclomatic complexity 10. Review exceptions with owner/ADR, narrow scope, reason and expiry; do not mechanically split code. Prefer KISS, DRY, SRP, YAGNI. No patch stacks or unnecessary !important. Keep UI texts in resources, design tokens centralized, log only safe diagnostics. No hardcoded secrets or personal profile.

At each milestone record largest files, complexity, duplicate/dead code, dependencies, security, binary size and test coverage; unimplemented metrics must be marked pending. Static check.py is conservative and not a full language parser. Detekt/Lint/formatting and dependency audit must be validated before merge. No bypassing checks; explicit scope change updates policy and tests together.

## Safety
Foundation accepts synthetic data only. No individualized health advice, diagnosis, body comparisons, calorie/weight targets, pressure or rewards for excessive activity. Rest is a valid choice. Health imports only after consent/security gates; no external AI by default; no AI access to database. Exercise instruction assets require qualified review before use; visuals are not instructional evidence. Public version initially adult-only, separate compliance review.

## Evidence and handover
Maintain PROJECT_STATE, ROADMAP, CHANGELOG, TESTING, SECURITY, KNOWN_ISSUES, TECHNICAL_DEBT, INTEGRATIONS and ADRs with the change. State planned, implemented, tested, merged, deployed and device-verified separately. Record next step and actual blocker. Czech user communication, no fabricated evidence.
