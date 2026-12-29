# Native security and Python policy coverage checkpoint — 2026-12-19

Run 26: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50497755070 ; exact input f729e4d. History job SUCCESS; unrelated build/publisher jobs skipped. Verified archive artifact 17313019440 with SHA-256 a746d78735f6f74494fdbe881f551b4ebd037a70680481b93ddd4d305a81d274. Checked 51 reachable commits, 298 unique blobs, 5,961,549 bytes. Both native reports still exit 42 and retain ten detections apiece, all ten exact reviewed locations matched the independent reviewed manifest in both reports. Downstream result pass_reviewed_false_positives; no unreviewed finding, no raw rule suppression. Scope-limited acceptance only; future changed findings still block. No claim about unreachable objects or external logs/artifacts.

## Local policy test line-event baseline

23 existing Python/JSON blobs in tools/quality independently matched the exact repository tree. Added two tests and a dependency-free CPython trace utility. Ran 69 tests successfully. 563/773 observed bytecode source lines (72.83%) across ten technical policy modules, excluding tests and the tracing tool.
| Module | Observed | Bytecode lines |
|---|---:|---:|
| apk_manifest_check.py | 64 | 86 |
| archive_evidence.py | 73 | 91 |
| cache_binary_audit.py | 62 | 106 |
| check.py | 68 | 81 |
| dependency_audit.py | 58 | 83 |
| history_disposition.py | 59 | 65 |
| publisher_integrity_check.py | 40 | 58 |
| resolution_trace_check.py | 33 | 47 |
| source_baseline.py | 41 | 47 |
| verification_candidate.py | 65 | 109 |

Command: `python tools/quality/policy_line_coverage.py`. Metric includes module/class declarations and CLI paths; single-process line events, not branch coverage or standard coverage.py statement metrics. It is not Kotlin/Android coverage. No new external dependency or Android build. Missing-line data is reported for improvement; no percentage enforcement introduced before measuring a stable baseline. Kotlin instrumentation needs a separately reviewed/pinned dependency set (no JaCoCo/ktlint binaries in run 24 cache evidence). Remaining: Kotlin coverage, ktlint, compiler-backed unused analysis, final notice/shaded review, latest physical device and stacked review. No main merge or release.
