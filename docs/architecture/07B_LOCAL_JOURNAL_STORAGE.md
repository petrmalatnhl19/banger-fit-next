# 07B — Local activity journal storage contract

Status: reference SQL tested; Android persistence not connected. Foundation still disallows personal data.

## Data minimization

A journal record consists of a UUID, neutral activity kind, and user-selected calendar date represented by
LocalDate. The SQL reference stores the date as epoch day (integer) and UUID as canonical lowercase text.
No duration targets, scores, weight, energy expenditure, location, identifiers of people, or free text.
No automatic collection. Explicit add and delete only. No account or network. The technical preview remains
sample-only until local data and distribution gates are reviewed.

## Boundaries

The pure Kotlin ActivityJournalRepository has no Android or Room dependency. Its implementation will
live in a separate core:data module, with dependencies on core:domain only plus reviewed storage libraries.
The app composition root will supply the implementation after privacy acceptance. The feature layer must
not open databases directly. All I/O runs off the UI thread. The UI will surface storage errors and will
not report an entry saved before the insert succeeds.

Insert is non-destructive on a duplicate UUID. Date ranges are inclusive, and empty when reversed.
Sort by day descending, canonical UUID text ascending for deterministic same-day ordering.
Delete by UUID, with a false result for a missing ID. The reference schema uses a composite index and
only three columns. Domain types and repository boundary perform canonical UUID decoding and kind validation.
The SQL fixture is not the Room schema export and does not claim complete UUID syntax validation.

## Room qualification (next implementation stage)

Candidates from official documentation: Room 2.8.5 and KSP 2.3.15 (Kotlin documentation example uses
Kotlin 2.5.0, matching the current catalog). Compatibility with the exact AGP/Gradle configuration has
not yet been verified. Neither Room nor KSP occurs in the current approved verification metadata.
Do not enable their resolution in the existing protected foundation workflow until the candidate
dependency graph, checksums/provenance, licenses and OSV results are independently reviewed. Never turn
strict dependency verification off on the existing branch or automatically approve generated checksums.
Extend architecture and static analysis coverage only when the new module exists.

Required Android tests: real Room schema export, insert/read after close and reopen, duplicate protection,
date ordering, deletion, transaction failure, migration with retained records, empty/corrupt state handling,
and backup/extraction policy. Avoid destructive migration fallback. Use app-private storage, no permissions,
no export/backup/telemetry of personal records; review encryption and key lifecycle against the approved
Data & Security specification before enabling real data. The test-only sample journal must not silently
migrate into real history.

Official sources:
- https://developer.android.com/jetpack/androidx/releases/room
- https://kotlinlang.org/docs/ksp-quickstart.html
