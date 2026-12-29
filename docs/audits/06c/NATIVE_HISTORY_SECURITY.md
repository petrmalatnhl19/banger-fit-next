# Native history security candidate — 2026-12-19

Run #21 already passed strict Android gates. Add separate manual, budget-gated history-security mode, no new automatic trigger, no Android dependency changes. Official Gitleaks v8.30.1 image pinned to immutable OCI digest c00b6bd0aeb3071cbcb79009cb16a60dd9e0a7c60e2be9ab65d25e6bc8abbb7f (https://github.com/gitleaks/gitleaks/pkgs/container/gitleaks/versions). Full-depth checkout, no persisted credentials; offline read-only scanner container with capability reduction. Git patch scan plus all unique reachable blob contents (including archive-depth 2 and decode-depth 1), default rules with repository ignore/inline exceptions excluded. No raw scanner logs/reports uploaded, only scoped counts and rule identifiers. If scan fails or returns findings, job blocks. Deleted/unreachable history, external logs/artifacts, secret storage, encrypted archives and image OCR are outside coverage. Native execution not yet run. No merge or release.

Local verification: YAML, shell, embedded Python syntax PASS; mocked container orchestration fixture cases PASS (clean / findings blocked / scanner failure blocked). These are not a native Gitleaks result.

## Executed review

Run #23 completed with five distinct false positives independently confirmed as Git commit IDs. Raw job remains failed; no scanner exemptions. See [RUN23_REVIEW](RUN23_REVIEW.md).
