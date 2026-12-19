# Native history review — run 23

- Hosted run: https://github.com/petrmalatnhl19/banger-fit-next/actions/runs/50488975406
- Exact scanned input: 06a4cd6c84c3ab99162789d90bdf203a1a7ce949
- Artifact ID: 17310625314
- Verified archive SHA-256: 10d9a219236bf869a487db17d71474492502cdf73f65759fb44247276addfa1c
- Scope: 45 reachable commits, 265 unique blobs, 5,757,753 bytes; five origin branches plus checked-out branch. See artifact summary.json for refs.
- Both native scans exited 42; each reported five identical locations. No other rule findings. Raw workflow conclusion FAILURE, not PASS.

## Independent manual disposition

Historical file: HISTORY_SECURITY_AUDIT_06C.md
Historical introducing commit: e1c90ad773d5cd59a200cd4dcbf9d539e560a751
Exact file blob: 62161bb202bb868e9f43c47f18bfd9aa752fd74b

| Line | Field | Evidence | Disposition |
|---|---|---|---|
| 5 | engineering/foundation-06b | GitHub commit object returned with exact matching ID | false positive |
| 6 | engineering/foundation-06c-quality | GitHub commit object returned with exact matching ID | false positive |
| 7 | engineering/foundation-06c-toolchain-modernization | GitHub commit object returned with exact matching ID | false positive |
| 8 | engineering/06-foundation-import | GitHub commit object returned with exact matching ID | false positive |
| 9 | main | GitHub commit object returned with exact matching ID | false positive |

Each source line is a branch name followed by a single bare 40-hex commit identifier. Native diagnostics agreed in both scans; independent direct GitHub commit lookup succeeded for all five IDs, and the historical source blob matches exactly. No raw scanner matches exposed. The Sourcegraph rule is overbroad for this specific document. These are five distinct false positives, not ten separate potential credentials.

## Gate and limitations

Manual review complete for the exact run scope: zero confirmed credentials. Automated job remains failed; no allowlist, rule suppression, history rewrite, change to production or merge. This is not a guarantee of absence of secrets. Unreachable objects, external logs/artifacts, secret storage, encrypted archives and image OCR are outside coverage. Future scans must review new findings; any proposed narrow disposition mechanism must preserve raw findings and fail closed for unmatched locations. This documentation commit itself is subsequent to the scanned input and is not included in run 23.
