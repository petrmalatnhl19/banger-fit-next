# 06D isolated UI shell preview — 2026-12-19

Owner approved an isolated interactive UI preview while 06C distribution gates remain open. Starts from verified foundation commit 183256a (normal build #32 on identical application source, history #33 PASS with reviewed false positives). No changes to main, previous app, dependency versions, permissions, signing or production. This is a technical experiment before stage 07, not completion of 06D.

## Candidate implementation
- Native Compose shell with Home, Plan, Coach, Activities, Overview navigation and Settings entry. The four unfinished sections contain explicit placeholders only; no exercise prescriptions, personal metrics, advice, accounts, device integration or data collection.
- Existing approved purple light/dark palette; system/light/dark choice; saveable UI-only state on activity recreation (not enduring preferences after a fresh start). Back returns to Home. Scrollable content and navigation, system safe drawing insets, minimum navigation width and visible selected treatment; localization uses 25 matching Czech/English resource keys.
- Components by responsibility: application entry/state, destinations, scaffold, navigation, panels. No new modules/dependencies or large monolithic file. Existing FoundationScreen remains on this isolated branch as reference; no merge.
- Existing smoke test expanded to three device UI tests: title and home; navigation and home shortcut; theme choice and recreation. Local architecture gates PASS, 76 existing Python policy tests PASS, resource parity and reference checks PASS. Kotlin compilation and native UI execution not yet run locally, and need hosted strict CI. Real design, font scale, TalkBack and physical device checks still pending.

## Acceptance
Run existing foundation pipeline without gate changes. Do not retain or distribute APKs until license provenance/attribution, security and device artifact policy are settled. The prior 06C acceptance remains explicitly open; no automatic promotion. No exercise or health logic included in this preview.

## First hosted build #34
[Run #34](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50529897897) on b106b1d: Kotlin compilation and DEV/QA/unsigned release assembly completed; 76 policy tests and preflight OSV 297/0 passed. Detekt failed on one MagicNumber finding in navigation glyph inset; following manifest, emulator and final cache steps skipped. Targeted trace check also failed after incomplete execution. Replaced the literal division by an exactly equivalent named 0.25f inset fraction. No gate suppression, dependency changes or UI behavior change. Local architecture and 76 Python tests pass after correction; fresh hosted execution required.
