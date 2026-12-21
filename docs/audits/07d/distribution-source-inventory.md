# 07D4 — distribution source inventory (2026-12-21)

Status: preliminary source verification only. Distribution gate remains OPEN; native provenance HOLD unchanged. No paid license purchased and no production link or release.

| Component | Exact pinned source | License evidence |
|---|---|---|
| SQLCipher Android 4.22.0 | [LICENSE](https://github.com/sqlcipher/sqlcipher-android/blob/3645fc3dd799365fffa611a16132887f479a0631/LICENSE) | Blob 7167addca133ce72d9cb791929d2e168d9204bc2; BSD-style redistribution conditions and attribution, copyright dated 2008–2023. |
| SQLCipher core | [README.md](https://github.com/sqlcipher/sqlcipher/blob/9c847bda1c2a24f1fdec634399529253163766fc/README.md) | Blob d753effd6df583530902884a311723026a87bc18; Community Edition license section, copyright dated 2025. Standalone LICENSE path did not resolve at this ref. |
| Vendor LibTomCrypt fork | [LICENSE](https://github.com/sqlcipher/libtomcrypt/blob/476a9579ae94f32b9ea9e2747bfb04b302370259/LICENSE) | Blob c4afbc6b5bc12b27358707f95de1407474ec67bd; dual-license declaration including public-domain option. Review embedded third-party code separately. |

Official publisher guidance: https://www.zetetic.net/sqlcipher/license/ — Community Edition attribution and license notices must be accessible to the application user.

## Remaining distribution checks
- Map the exact reviewed AAR and every runtime dependency to its corresponding license and notices, including embedded native components and any pre-existing notices in artifacts. A source-level license is not by itself a complete binary inventory.
- Confirm SQLite and any bundled code provenance; review AndroidX, Kotlin, and the final dependency graph without assuming all transitive components share one license.
- Retain the publisher-supplied original notices in the release build and ensure a user-accessible offline licensing screen or equivalent release materials. Verify packaging and access in final shipping APK; do not rely solely on a source link or this summary.
- Recheck this inventory if the vendor artifact changes to resolve the native security HOLD. Verify final obligations before shipping.

This file is an inventory of source references, not the complete release license package or a legal approval.
