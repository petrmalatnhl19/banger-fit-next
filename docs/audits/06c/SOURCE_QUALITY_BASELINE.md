# Foundation source quality baseline — 2026-12-19

Measured immutable input commit: 2f25bc68dbd6a4fd638e8f4ee65e95a71e766247
Full recursive tree returned 119 tracked blobs, not truncated. 46 selected code/config/resource files independently matched Git blob hashes after reconstruction. Source folders contain four modules and six Kotlin files (four production, two test).

| Metric | Actual |
|---|---:|
| Production Kotlin physical lines (includes blank/comment lines) | 103 |
| Test Kotlin physical lines | 29 |
| Largest Kotlin file (BangerTheme.kt) | 43 |
| Cross-file exact six-significant-line candidate windows | 0 |
| Architecture policy errors | 0 |
| Python quality-policy tests | 58/58 (54 existing plus 4 new) |

Run `python tools/quality/source_baseline.py` for JSON inventory. Run `python -m unittest discover -s tools/quality -p 'test_*.py'` to test the inventory and other existing policies. New report is informational; no external dependency, no CI dispatch. It does not measure semantic clones, dead code, coverage, or compiled APK size. Six-line heuristic ignores line-edge whitespace and simple comment/import/package lines; no intra-string whitespace normalization; not a full parser. Exact source was manually reviewed: no obvious unused import/constant in the six Kotlin files, not a compiler-backed proof. Existing hosted run #21 had Lint and Detekt PASS with cyclomatic threshold 10, long method 60, large class 500; no new Android build was performed.

Pending: native formatter (ktlint) execution, instrumented code coverage, compiler-backed unused code/dependency analysis, actual APK size measurement, license notices/shaded content, latest device and stacked review. Raw history scan remains fail-closed after reviewed false positives. Do not equate this local result with new hosted CI or production readiness.
