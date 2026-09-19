# ASRA TEST STATUS

Updated: 2026-09-19
Current Phase: PHASE 0 / GATE HOLD
Scope: documentation-only; no app skeleton or executable test files.

| Check | Result | Evidence / limitation |
|---|---|---|
| Required6 docs read in order | PASS | GitHub main full file retrieval |
| Repository Private / main / bootstrap HEAD | PASS | metadata + commits endpoint, 4b0dd1955b52c407d8900944bc9271b46e83c231 |
| Bootstrap tree inspection | PASS | .gitkeep scaffolding preserved; no AGENTS.md in observed tree |
| Requested Phase0 topics | REVIEWED | Feasibility matrix, costs, risks, source register |
| Three architecture alternatives | REVIEWED | Architecture Decision |
| Safety schema / audio / retry / privacy / telemetry | SELF-REVIEWED | design, not runtime tests |
| Official current Apple JS and Korean law full text | PARTIAL / BLOCKED | fetch limitations documented; not legal approval |
| Independent Astra High audit | SOURCE AUDIT PERFORMED / AUDIT HOLD | PHASE_0_ASTRA_HIGH_AUDIT.md; requested GPT-6 Astra High execution UNVERIFIED; G1 not PASS |
| Kakao account permissions / real API calls | NOT RUN | no app key used |
| SDK download/build/linked binary inspection | NOT RUN | Phase0 code/build prohibition |
| Android physical device / real driving | NOT RUN | device/toolchain unavailable |
| iPhone / Codemagic / TestFlight | NOT RUN | no signed build |
| Actual cost/provider billing reconciliation | NOT RUN | no runtime usage |
| D:\ASRA git status / sync | UNKNOWN | Windows not accessible |
| Phase1 | NOT STARTED | no platform project files |

Historical Phase0 publication verification: only six docs were allowed in the Phase0 commit diff (two new reports and four continuity files).
Verify remote main points to the publication commit and read back each doc byte-for-byte. The publication procedure records the observed SHA in the session result, not as a self-referential hash in this file.

## Self-review findings handled

- Distinguished Maps, routing REST, in-app SDK and app-to-app.
- Did not map REST waypoint limits onto SDK.
- Exposed start-guide/release-version mismatch and iOS Objective-C limitation.
- Treated SDK per-request fee as an unknown meter, not cost per drive.
- Kept OS background/audio support separate from SDK/ASRA parity.
- No promise of free/unlimited use, store approval, offline operation or zero vendor retention.
- No local clean claim and no independent audit claim.

## Audit record — 2026-09-19

| Check | Result | Evidence / limitation |
|---|---|---|
| Required8 main docs / target publication | VERIFIED | Read in order; main 429fb69f737a49812e7c5fddbe0a4a3a2cd81585 |
| Independent official-source re-verification | DOCUMENTED | SDK manifest, platform policy, prices and selected Korean-law article bodies; some Apple pages/Maven metadata inaccessible |
| Adversarial design analysis | DOCUMENTED / HOLD | 24 findings and 14 answers; paper analysis, not runtime tests |
| Price arithmetic | VERIFIED | Text examples recomputed: daily USD0.0344, 30 days USD1.032; not total driver cost |
| Requested audit model / effort | UNVERIFIED | Do not attest GPT-6 Astra High or independent-model PASS |
| Builds/devices/invoice/Phase1 | NOT RUN / NOT STARTED | No implementation or infrastructure changes |
| Audit publication allowed diff | THREE DOCS ONLY | Audit + minimal HANDOFF/TEST_STATUS; preserve both original reports, DECISIONS and COST_LEDGER |
| D:\ASRA status | UNKNOWN | No access; no clean/dirty/sync claim |

Audit publication requires non-force main update, expected diff, original blob preservation and three-file readback. Actual publication SHA is reported after verification.

NEXT EXACT TASK: 이 감사의 F01–F24를 기준으로 Phase0 원본 보고서·ADR 및 관련 결정/비용 문서를 교정하고, 미해소 증거와 gate를 추적하는 문서 교정 작업 하나를 수행한다.
