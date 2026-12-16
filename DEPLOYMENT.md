# DEPLOYMENT

No current deployment. DEV candidate `cz.banger.fit.next.dev`, QA `cz.banger.fit.next.qa`, release `cz.banger.fit.next`; check existing old package identity on device before any install. Distinct storage and labels; adaptive icons and visibly distinct variant art pending. DEV/QA debug signing only; release unsigned and blocked. Do not enable release signing until owner approves secure key management and backup. No automatic APK publication or cloud services.

## Remote setup
Create only private `petrmalatnhl19/banger-fit-next` (initial README for main branch); verify visibility and access via connector, inspect open PRs and existing contents. Import via branch/PR after confirming no conflicting work. Protect main against unreviewed changes and require real checks if available without paid plan. If unavailable, record manual equivalent and never claim protection active.

## Cost and CI
No hosted runner starts on push/PR initially. Manual workflow `foundation.yml` has job guard `BANGER_CI_APPROVED`. Check actual account quota, billing and spend stop; do not run if spending cannot be guaranteed within approval. Set variable only after budget check. Before automatic trigger enablement verify actual budget, action SHA, Android SDK image and build; require check on PR. No schedule. Pin actions and verify provenance. No paid tools. Source: https://docs.github.com/en/actions/concepts/billing-and-usage and https://docs.github.com/en/billing/how-tos/set-up-budgets.

## Rollback
Before each release preserve prior signed artifact/checksum and test restoration compatibility. Avoid downgrade data loss; migrations forward, backup/restore verified before update. For Git changes revert via reviewed PR, not destructive history rewrite. Current package not installable until build/validation.
