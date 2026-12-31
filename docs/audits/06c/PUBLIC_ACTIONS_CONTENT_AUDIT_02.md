# Public Actions content audit — checkpoint 02

Date: 2026-12-29. Repository ID 1499563892, visibility public, PR #5 draft/open, branch `engineering/07d6-backup-recovery-study`; pre-documentation head `aee90d3d365751ec2a303a2402f849a2733f7d4d`. Dovetails with [checkpoint 01](PUBLIC_ACTIONS_CONTENT_AUDIT_01.md). Read-only external content review; production HOLD.

## Risk-prioritized historical job log coverage

- Inventory snapshot: 493 workflow run records. Enumerated latest-attempt jobs for all 88 distinct non-success records (83 failures, four cancellations, one skipped); all 88 lists retrieved. All 79 unsuccessful Foundation validation runs exposed exactly one non-skipped job each; all 79 logs read, including six from checkpoint 01. Remaining four failed runs, four cancellations and one skipped run: six non-skipped jobs; five logs read, one unavailable. Two legacy failed workflow records returned no jobs (50905895312, 50905762821); skipped host run 51043751215 now confirmed to expose only a skipped job. No claim that these records had a log to scan.
- Enumerated all attempts for 18 run records with multiple attempts through public GitHub REST jobs endpoint using `filter=all&per_page=100`; total_count matched returned job counts for all 18, no follow-up page required. Twenty non-skipped jobs belonged to earlier attempts; 18 logs read, two unavailable.
- Deduplicated cumulative scope: 84/85 latest non-success jobs + 18/20 earlier-attempt jobs + nine additional checkpoint-01 sample jobs = 111 distinct decoded logs, 10,104,795 UTF-8 bytes. Largest file 358,779 bytes (well below 50 MB bound). Three unavailable/empty logs: host regression job 162572622331 (run 52545095203), and jobs 162574292198 and 162574521238 (run 52545578446, attempts 1 and 2). Not counted as scanned.
- Native verified Gitleaks 8.30.1 as in checkpoint 01; `dir job-logs --config audit-config.toml --gitleaks-ignore-path empty.ignore --ignore-gitleaks-allow --redact=100 --no-banner --no-color --max-archive-depth 2 --max-decode-depth 1 --max-target-megabytes 50 --exit-code 42 --report-format json`. Raw exit 0; report contained zero entries. Zero detected credentials in this bounded log scope. No rule modifications or exceptions.
- Retained archives remain 104/104 integrity-verified and scanned in checkpoint 01, 68 raw hits all independently reviewed Git object identities. This audit is risk-prioritized, not exhaustive: latest successful jobs outside sample remain unscanned, and inaccessible/deleted/expired logs, binary/OCR, encrypted/deep archive content and scanner false negatives remain out of scope. No blanket public exposure clearance or license/physical-device clearance.

## Decision and handoff

The risk-prioritized non-success/earlier-attempt log review is complete for available content in the frozen inventory; the three unavailable logs stay unknown. Keep release and personal-data gates closed. Full successful-log review may continue separately if needed; do not repeat already verified artifacts or logs. Existing isolated native UI shell preview PR is present: inspect its current state before any new visual development, reuse rather than duplicate, synthetic data only. Do not edit main, merge stacked PRs, deploy, collect personal data or distribute a production APK. Physical ARM64 16 KiB runtime and license/notice review still pending. No new Android build or device test performed by this document.

## Reproducible scan inventory (job ID, UTF-8 bytes)

| Job ID | Bytes |
|---:|---:|
| 153751966928 | 67604 |
| 153758594020 | 33352 |
| 153767691764 | 37189 |
| 153774886934 | 55931 |
| 155331966733 | 62064 |
| 155452285295 | 83757 |
| 155485136353 | 67501 |
| 155713398227 | 25497 |
| 155716819122 | 26818 |
| 155719539529 | 14406 |
| 155719571280 | 59947 |
| 155746837207 | 137754 |
| 155751224735 | 142563 |
| 155780503864 | 34447 |
| 155786512444 | 15399 |
| 155787218835 | 15402 |
| 155796139010 | 15993 |
| 155836599234 | 18069 |
| 155837118225 | 24593 |
| 155902815381 | 30825 |
| 155913840532 | 122270 |
| 155930627551 | 60217 |
| 156323095622 | 145978 |
| 156345014066 | 150994 |
| 156356614284 | 122904 |
| 156368623868 | 27345 |
| 156369565292 | 219601 |
| 156374390099 | 55990 |
| 156377000174 | 59859 |
| 156378861670 | 358779 |
| 156380774932 | 245451 |
| 156382573052 | 65390 |
| 156403622614 | 26380 |
| 156404622572 | 71702 |
| 156414524402 | 106582 |
| 156417486239 | 107262 |
| 156421136102 | 154560 |
| 156449641608 | 336229 |
| 156453870471 | 63435 |
| 156456211682 | 25484 |
| 156478663183 | 81651 |
| 156613814846 | 63175 |
| 156632336947 | 63672 |
| 156641031212 | 63127 |
| 156663053181 | 63606 |
| 156687035440 | 67199 |
| 156824877599 | 58835 |
| 156896429349 | 55541 |
| 156901574141 | 59226 |
| 157140455693 | 33923 |
| 157141964515 | 67064 |
| 157146655517 | 65136 |
| 157362879737 | 97408 |
| 157622726207 | 49417 |
| 157904391867 | 136826 |
| 157914968331 | 109698 |
| 158471828651 | 118684 |
| 158482678523 | 89063 |
| 158830014864 | 14403 |
| 158830167947 | 84336 |
| 158880820859 | 87353 |
| 158895904198 | 13547 |
| 159772169495 | 80247 |
| 160575247902 | 140483 |
| 161062294467 | 121505 |
| 161120138472 | 80459 |
| 161157744476 | 14211 |
| 161171951470 | 84462 |
| 161178228753 | 137173 |
| 161190082298 | 80268 |
| 161199695543 | 80237 |
| 161210806357 | 136324 |
| 161222667249 | 136832 |
| 161244688758 | 118668 |
| 161292632040 | 50815 |
| 161294870579 | 110004 |
| 161325929467 | 84882 |
| 161329332047 | 142445 |
| 161339283085 | 121502 |
| 161510133044 | 80389 |
| 161513471138 | 142594 |
| 161519232974 | 142619 |
| 161614401320 | 139704 |
| 161632885374 | 139540 |
| 161639774852 | 143333 |
| 161648126279 | 122832 |
| 161657234592 | 124789 |
| 161686123774 | 84407 |
| 161708822751 | 80433 |
| 161720832648 | 143245 |
| 161729615314 | 143532 |
| 161747201092 | 80313 |
| 161834484641 | 80341 |
| 161854227708 | 143427 |
| 161872613896 | 143466 |
| 161882967130 | 139919 |
| 161913650439 | 14211 |
| 161914011221 | 84796 |
| 161918568343 | 139619 |
| 162335674810 | 89544 |
| 162339052419 | 89205 |
| 162342006440 | 89626 |
| 162476710462 | 144578 |
| 162502458508 | 126049 |
| 162544733453 | 46880 |
| 162547764065 | 86695 |
| 162555704263 | 148398 |
| 162800409508 | 145530 |
| 162826396018 | 16668 |
| 162831462299 | 32567 |
| 162831995150 | 16616 |
