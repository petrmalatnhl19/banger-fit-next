# Run 20 — strict dependency verification, missing metadata remediation

Run 50486801209, exact 8019897b116ccd3dfdb4068fd2a9b3d74e8c7cc5. Static/toolchain/wrapper/pinned XML gates passed. First strict buildEnvironment failed on five metadata artifacts absent from the original candidate (not an observed checksum mismatch). APK, OSV and UI checks did not run; trace check subsequently failed because the cache report did not exist.

All five exact artifacts were downloaded over HTTPS from Maven Central, POM or module coordinates parsed and compared, SHA-256 independently calculated and matched to official SHA-256 sidecars. See run20-metadata-reviewed.json; no SHA-1 fallback, no trusted-artifact exceptions. Active XML preserves all 762 old rows plus five new exact keys (767 total); new XML SHA-256 f5c46e59dab265e41ac0e290a147ec40ccc802771bf85fe735f3e09fea94f46e. CI pin updated and strict failure report retained on future failures. No changes to app dependencies or budget gating.

Correction to STRICT_ACTIVATION_06C.md: the five affected toolchain versions reported by run 16 had already been remediated in the subsequent Lint-scoped overrides. Run 18 (50482573978) completed all configured checks, and original cache artifact 17307428541 SHA-256 1bc88c3a654b32b02442ae8048437f93ac09d9715f4ad9ecfea72fbd61390aae was verified directly. Its report shows 324 packages scanned, zero known findings, 273/273 actual binary artifacts exactly matched to the historical approved XML. This does not guarantee no vulnerabilities or that a new strict run passes.

Next: fresh budget-gated foundation run on new commit; retain failed reports if any. Do not merge until strict and all remaining gates pass.
