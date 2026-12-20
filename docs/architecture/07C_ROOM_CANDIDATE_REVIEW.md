# 07C — Room candidate security review

2026-12-20; run [52](https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50675846656), commit b583ebf655b5d7602c345855c311172144573c4b.

- Isolated download-only probe succeeded. 75 previously unapproved artifact digests across 45 Maven coordinates were identified. Independently fetched original publisher artifacts from Google Maven or Maven Central (plugin marker official repository fallback available). All 75 SHA-256 digests matched; no unavailable or mismatched files. Renamed Android AAR artifacts were mapped via independently hash-verified Gradle module metadata.
- OSV batch query across 45 new coordinates returned one vulnerability: com.google.guava:guava:33.2.1-jre (GHSA-xxph-c9ww-hj94, medium). Guava is selected by the compiler configuration; it is not shown in the isolated runtime graph. Reject this candidate graph, even though its hashes match. Do not copy its candidate verification metadata into the project.
- Guava 33.7.2-jre is already in approved baseline metadata. An independent OSV query for that exact version returned no advisories at review time. Apply a strict constraint to the isolated compiler configuration and repeat discovery; the same constraint must later be applied to the actual compiler classpath and audited there.
- License review, full integrated resolved graphs, actual plugin/compiler compatibility, and strict Android build remain pending. No new dependency has yet been approved or executed.

Evidence SHA-256 (local independent reviews; source archive retained by GitHub as artifact 17386257165):

```
e40682da36438a134719e5cbe7298959e19ab143a8efcda90871714e598009c7  audit/07c-room-review/run52.zip
845f440629dcad198006346cf79981f63618c87cc3c4d202c40d90ff98bb3cd3  audit/07c-room-review/publisher-review.json
01cdcb91ca020c5a8f49614fc61c4825a48a465e624d7f99fda8b6b8edb4b686  audit/07c-room-review/osv-review.json
```

Advisory: https://github.com/google/guava/security/advisories/GHSA-xxph-c9ww-hj94
