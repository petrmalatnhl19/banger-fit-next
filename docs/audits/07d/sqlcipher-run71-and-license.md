# SQLCipher candidate — run 71 and licensing gate

Date: 2026-12-21. Scope: isolated candidate branch, synthetic data only. No app dependency approved.

## Verified run 71
- Run: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50698298032
- Head: d7bf983335e8c98bb42d0799e7b8ef9996922719. Candidate job succeeded; other modes skipped.
- Four delta reviewer tests passed. Wrapper and approved baseline metadata SHA-256 matched.
- All three cached SQLCipher publisher files (AAR, POM, module) matched the earlier publisher probe.
- Room stayed at 2.8.5; Kotlin stdlib stayed at 2.5.0. SQLite, sqlite-jvm, sqlite-framework, sqlite-framework-android moved from 2.6.2 to 2.7.0 in the isolated graph. Actual Android test classpaths still need resolution.
- Artifact 17395725219 ZIP SHA-256 independently verified: abc904fc91930e57e9e2aafe001fb02668c36b97988ab817e559451a2cfd4d50.
- The eight additions are recorded in run71-unreviewed.tsv; unchanged baseline and download-only graph do not establish runtime compatibility.
- Run 72 (50698650135) is the independent publisher/OSV gate; do not mark as passed until job and report are verified.

## Community edition and distribution
Vendor identifies the exact net.zetetic:sqlcipher-android:4.22.0 Maven coordinate as Community Edition, with AndroidX SQLite 2.7.0. Community terms permit binary distribution subject to preservation of copyright, license conditions and disclaimer; do not imply vendor endorsement. Vendor requires user-accessible attribution. A paid edition is not required for this candidate's basic functionality.

Primary sources reviewed 2026-12-21:
- https://www.zetetic.net/sqlcipher/sqlcipher-for-android-community/
- https://www.zetetic.net/sqlcipher/license/
- https://www.zetetic.net/sqlcipher/license/SQLCIPHER_COMMUNITY_EDITION_LICENSE.txt
- https://github.com/sqlcipher/sqlcipher-android/blob/master/LICENSE (wrapper repository; not a pinned version)
- https://github.com/sqlcipher/sqlcipher/blob/master/CHANGELOG.md (4.22.0 documents SQLite 3.55.0 baseline)

## Release gate (still open)
- Validate exact component inventory of the published AAR, including the crypto provider and its patch level. Vendor general notices list possible integrations; they do not prove all are present. Check runtime SQLite/cipher versions and crypto provider against the published release.
- Retain exact applicable license and notices from upstream, including AndroidX, with a reproducible provenance record. Display them in a user-accessible offline licensing screen before release. Do not copy generic notices for components not included.
- OSV Maven scan does not cover all bundled native C components; separately assess known advisories for actual embedded versions.
- No production APK, real personal data, release approval or paid product purchase. Candidate remains isolated pending checks and synthetic Android tests.
