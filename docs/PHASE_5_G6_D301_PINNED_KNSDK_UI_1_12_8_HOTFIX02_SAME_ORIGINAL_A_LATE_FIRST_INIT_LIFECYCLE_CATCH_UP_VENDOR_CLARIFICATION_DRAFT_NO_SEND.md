# D301 — Pinned KNSDK_UI 1.12.8-hotfix02 same-original-A late-first-init lifecycle catch-up vendor clarification draft

**DRAFT ONLY — NOT SENT. VENDOR CLARIFICATION REQUIRED.**

Date: 2026-10-01 Asia/Seoul. Requested profile: GPT-6.1 Sol / Medium.
Starting remote main: `3cc397da85493be26851ce0ac15b7c50c31df2d2`.
Scope: repository draft text only; no send, implementation, design reconciliation or new acquisition.

## 1. Start gate and inherited authority — internal only

Remote main matched exactly before repository changes. Starting tree: `33d963c12bbc4b67ba0948ebdee1cbe39214cfbc`; recursive tree untruncated, no AGENTS.md. Fresh `9274605a23d43efbbc51726b283f26ef2619c956` → starting main compare: ahead1/behind0/commit1, exactly docs4, D300 evidence +195/-0, CURRENT_HANDOFF/TEST_STATUS/FUEL architecture contract each +14/-0, deletion0, source/test/config/policy/workflow delta0. Start gate PASS.

Read controlling documents in order: MASTER → PHASE MODEL → current HANDOFF → D300 → relevant D299 → relevant D298 → relevant D281 → D255 provenance → D266 separate-topic draft. D265 additional read not needed: D266 and the current user instruction explicitly define the separation. No broad history reopened; no current application code, public search, AAR download/rehash/analysis or vendor account/contact lookup.

Inherited [D300](PHASE_5_G6_D300_PINNED_KNSDK_UI_1_12_8_HOTFIX02_SAME_ORIGINAL_A_LATE_FIRST_INIT_FOREGROUND_ACTIVE_MAP_CATCH_UP_CADENCE_AUTHORITATIVE_EVIDENCE_ACQUISITION.md): **D — AUTHORITATIVE CONTRACT STILL UNAVAILABLE**. Reference-family version is recorded as v1.12.8-hotfix02. Required same-A late-first-init foreground/active call set, order, count, replay/duplicate rule, automatic synchronization and relative view/map ordering remain NOT ESTABLISHED. Implementation-only observations are not contractual conclusions and are not disclosed in either vendor-facing draft.

Internal inherited artifact identity only: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`; AAR31,732,161 bytes; SHA-256 `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`; classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`. These values are inherited from D300/D255; no new hash/acquisition claim.

Precise unresolved target: original Android Activity A completes an Activity-only/no-SDK resume, remains the same resumed instance, then starts its process/session's first SDK initialization and later receives success. Which supported lifecycle catch-up sequence applies, including view/map placement and state changes before callback delivery? Draft completion supplies no answer.

## 2. Draft boundaries — internal only

Sections3 and4 are two language alternatives for **one request**, with the same six-step timeline and eight primary questions covering all nine mandatory semantics. They are not separate requests. Only a user-selected vendor-facing subject/body could be used after a later explicit authorization; this document authorizes none.

Vendor-facing text excludes project/repository names or links, private authority models, internal task IDs, implementation findings, class/hash/decompilation details, credentials and architecture review. It proposes no lifecycle ordering. The already-existing-view case and pause/stop/destroy case are limited variants of the same late-first-init question, not new process/restart/reinit scenarios.

No external destination, recipient, account or channel was selected. No browser/form submission prepared, no text copied to an external form, and no external draft/contact created.

## 3. Korean concise support-ticket version — vendor-facing text

제목: KNSDK UI 1.12.8-hotfix02 — 같은 Activity가 이미 resumed인 상태에서 첫 초기화 완료 후 lifecycle 전달 방식 확인

안녕하세요. Android KNSDK UI의 아래 상황에서 공식적으로 지원되는 lifecycle 호출 방식을 확인하고자 합니다.

SDK 의존성: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`

상황은 다음과 같습니다.

- Android Activity A가 생성되며, KNSDK는 아직 초기화되지 않았습니다.
- SDK 초기화 전에 A의 `onStart()` → `onResume()`이 이미 완료됩니다.
- A는 같은 Activity 인스턴스로 계속 foreground/resumed 상태를 유지합니다.
- 그 후 같은 A에서 해당 프로세스/세션의 첫 `KNSDK.initializeWithAppKey(...)`를 시작합니다.
- 초기화가 비동기로 성공하며, 기본 상황에서는 성공 callback이 전달될 때도 같은 A가 resumed 상태입니다.
- 성공 후 아직 없는 `KNNaviView`를 생성·추가/attach하고 map을 resume하려는 상황입니다. SDK 초기화 후 새로 발생한 resume 이벤트가 아니며, Activity 재생성·다른 Activity·앱 재시작·SDK 재초기화/release·background에서 foreground로 복귀하는 경우도 아닙니다.

아래 항목별로 **REQUIRED / NOT REQUIRED / AUTOMATICALLY HANDLED BY SDK / CONDITIONAL**을 구분해 답변 부탁드립니다. 조건부라면 정확한 조건·호출 순서·버전 범위를, 확인할 수 없다면 확인 불가임을 알려주세요.

1. 위 첫 초기화 성공 직후 `KNSDK.handleWillEnterForeground()`를 앱에서 수동 호출해야 하나요?
2. 같은 시점에 `KNSDK.handleDidBecomeActive()`를 앱에서 수동 호출해야 하나요?
3. 두 호출 모두 필요하다면 정확한 선후 순서와 각 호출의 필수 횟수는 무엇인가요? 한 호출만 필요한 경우에도 횟수와 적용 기준을 알려주세요.
4. 첫 초기화 성공 자체가 이미 resumed인 Activity/애플리케이션 상태를 SDK에 자동 동기화하나요? 자동 처리된다면 앱의 수동 lifecycle replay는 불필요한 것인지, 호출하면 안 되는 것인지 구분해 주세요.
5. 수동 catch-up이 필요한 경우 foreground/active 호출의 반복·중복이 공식 지원되나요? 각각 멱등인지, 추가 효과나 안전하지 않은 결과가 가능한지, 준수해야 할 중복 제한을 알려주세요.
6. 늦은 첫 초기화 성공 시 `KNNaviView`가 아직 없다면, 필요한 SDK lifecycle catch-up 호출, `KNNaviView` 생성, view 추가/attach, `view.mapComponent.mapView.onResume()` 사이의 필수 순서는 무엇인가요? view가 이미 존재하는 경우 순서가 달라지는지도 구분해 주세요.
7. 초기화 요청 당시 resumed였던 같은 A가 성공 callback 전달 전에 pause/stop/destroy되면 catch-up을 생략해야 하나요? 요청 시점과 callback 전달 시점 중 어떤 상태를 기준으로 판단하며, SDK에 다음으로 전달해야 할 lifecycle 상태/호출은 무엇인가요? pause·stop·destroy를 각각 구분해 주세요.
8. 위 답변이 정확히 `knsdk_ui:1.12.8-hotfix02`에 적용되나요? 이후 버전에서만 지원되거나 동작이 변경됐다면 항목별 최초 지원/변경 버전, migration note와 공식 reference/release note를 알려주세요.

감사합니다.

## 4. English technical support version — vendor-facing text

Subject: KNSDK UI 1.12.8-hotfix02 — lifecycle forwarding after first initialization completes in the same already-resumed Activity

Hello. We would like to confirm the officially supported Android KNSDK UI lifecycle sequence for the following situation.

Exact dependency: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`

The timeline is:

- Android Activity A is created while KNSDK has not yet been initialized.
- A has already completed `onStart()` → `onResume()` before SDK initialization begins.
- The same Activity instance A remains foreground/resumed.
- Later, from that same A, we start the first `KNSDK.initializeWithAppKey(...)` in this process/session.
- Initialization succeeds asynchronously; in the base case, the same A is still resumed when the success callback is delivered.
- After success, we intend to create and add/attach a not-yet-existing `KNNaviView` and resume its map. This is not a new resume event after SDK initialization, Activity recreation, another Activity, an app restart, SDK reinitialization/release, or a background-to-foreground transition.

Please distinguish **Required / Not required / Automatically handled by SDK / Conditional** for each item. If conditional, please specify the exact conditions, sequence and version scope. Please identify anything that cannot be confirmed.

1. Immediately after that successful first initialization, must the application manually call `KNSDK.handleWillEnterForeground()`?
2. At the same point, must the application manually call `KNSDK.handleDidBecomeActive()`?
3. If both calls are required, what is their exact order and required count for each? If only one is required, please also specify its count and the rule determining when it applies.
4. Does successful first initialization itself automatically synchronize the SDK with the already-resumed Activity/application state? If so, please distinguish whether manual lifecycle replay is merely unnecessary or must not be performed.
5. If manual catch-up is required, are repeated/duplicate foreground and active calls officially supported? For each call, please clarify whether it is idempotent, whether additional effects or unsafe outcomes are possible, and any required duplicate-call restrictions.
6. If `KNNaviView` does not yet exist at late first-init success, what ordering is required among any necessary SDK lifecycle catch-up calls, `KNNaviView` construction, adding/attaching the view, and `view.mapComponent.mapView.onResume()`? Please distinguish whether the order differs when the view already exists.
7. If the same A was resumed when initialization was requested but becomes paused/stopped/destroyed before the success callback is delivered, should catch-up be skipped? Should request-time or callback-delivery-time state govern the decision, and which lifecycle state/calls should the SDK receive next? Please distinguish pause, stop and destroy.
8. Do these answers apply specifically to `knsdk_ui:1.12.8-hotfix02`? If support or behavior differs in later versions, please provide each item's earliest supported/changed version, migration note, and relevant official reference/release note.

Thank you.

## 5. Mandatory question-equivalence mapping — internal only

Eight primary questions in each language; same numbering and semantics. Adjacent automatic-catch-up/manual-replay questions are combined into question4; no required meaning is dropped.

| Required coverage | Korean / English question | Shared meaning |
|---|---|---|
| Q1 foreground | 1 / 1 | Manual foreground obligation immediately after target first-init success |
| Q2 active | 2 / 2 | Manual active obligation at that same point |
| Q3 order/count | 3 / 3 | Exact order and count if both; count/applicability if one |
| Q4 automatic synchronization | 4 / 4 | Initialization itself catches up already-resumed Activity/application state? |
| Q5 replay if automatic | 4 / 4 | Distinguish unnecessary replay from forbidden replay |
| Q6 duplicates if manual | 5 / 5 | Supported repeats, idempotence, effects/unsafe outcomes and restrictions per call |
| Q7 view/map relation | 6 / 6 | Required SDK call(s), construction, attach and exact map resume; existing-view difference |
| Q8 state before completion | 7 / 7 | Pause/stop/destroy separately; skip, governing state and next SDK state/calls |
| Q9 exact version | 8 / 8 | Pinned applicability; earliest support/change version and migration/official evidence |

Question1/2 concern required calls, question3 their sequence/cardinality, question4 automatic handling and its consequence, and question5 supported repetition if manual handling is required. Question6 concerns view/map placement; question7 concerns changed Activity state before delivery. This keeps the request neutral and avoids duplicate questions.

## 6. Expected vendor response record — internal only, unfilled

No answer has been supplied/received. **Every entry is NOT RECEIVED.** DRAFT COMPLETE is not RESPONSE RECEIVED. Conditions/version/reference/status remain unfilled rather than inferred from code or generic documents.

| Topic | Vendor answer | Conditions | Version | Official reference | Interpretation status |
|---|---|---|---|---|---|
| Foreground call after late init | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| Active call after late init | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| Order/count | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| Automatic catch-up | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| Duplicate/manual replay policy | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| KNNaviView ordering | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| mapView.onResume ordering | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| Pause/stop/destroy before completion | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |
| Exact-version applicability | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED | NOT RECEIVED |

## 7. Future interpretation matrix — internal only, no row selected

Classification for a future actual answer only. These are conditional branches, not vendor conclusions, an implementation proposal or current cadence selection.

| Future explicit vendor answer | Future evidence/reconciliation consequence | Current selection |
|---|---|---|
| Automatic catch-up; no manual lifecycle calls | D299 reconciliation must not inject manual replay; retain exact stated view/map and state-change conditions | NOT SELECTED |
| Active only required | Reconcile only the exact active effect with the stated count/view/map conditions | NOT SELECTED |
| Foreground then active required | Preserve the expressly stated order and count in later D299 reconciliation | NOT SELECTED |
| Active then foreground required | Preserve that exact stated order even if unexpected; do not normalize to a preferred order | NOT SELECTED |
| Manual replay unsupported/unsafe | No manual replay under that applicable contract | NOT SELECTED |
| Exact version cannot be confirmed | Pinned lifecycle blocker remains | NOT SELECTED |
| Answer covers only a newer version | Pinned1.12.8-hotfix02 remains blocked; SDK upgrade is a separate product decision | NOT SELECTED |
| Ambiguous/partial or conditional with missing conditions | No optimistic implementation; unresolved required call/count/map/state/version rows remain blocked | NOT SELECTED |

Any future interpretation requires preserved provenance/date, exact scenario/version scope, explicit conditions and sufficient answers to all relevant response rows. A positive answer does not itself authorize implementation, SDK upgrade, contact, production activation or changes to D299/D298. No row selected now; no vendor reply invented.

## 8. Draft quality gate — internal only

| Check | Result |
|---|---|
| Same original instance already resumed before first init begins/completes; base case still resumed at delivery | PASS — both six-step timelines |
| First initialization in process/session; not a post-init resume event | PASS — explicit in both drafts |
| Exact dependency/version | PASS — both introductions and question8 |
| Narrow scope; no multiprocess/secondary-process question | PASS |
| No internal project/authority/task terminology, reverse-engineering disclosure or repository link in vendor-facing text | PASS |
| No keys, credentials or other secrets | PASS |
| No proposed implementation or leading call order | PASS — order is requested neutrally |
| No duplicate primary questions | PASS — eight primary questions, Q4/Q5 coverage combined |
| Korean/English meaning equivalent | PASS — nine-row mapping above |
| Supported answer categories and exact conditional scope requested | PASS |
| Missing-view/existing-view ordering and async state variants precise | PASS |
| Answer can address the exact D300/D299 evidence gap | PASS — all nine mandatory semantics covered; closure still depends on actual adequate vendor evidence |

## 9. No-send status and D266 separation — internal only

**DRAFT ONLY — NOT SENT. Vendor contact NO. Send authorization NO.**

No email, DevTalk post, support form/ticket, chat, phone, GitHub issue, login, recipient selection, browser submission preparation, external text entry or send. No new research loop, artifact download/rehash/reverse engineering, blogs/forums, application code changes or runtime work. Tests/build/CI/SDK/vendor runtime/emulator/device/AWS/provider/secret reads0; source/test/config/policy/workflow changes0.

Existing `docs/PHASE_5_G6_D266_KNSDK_NAVIGATION_ONLY_SECONDARY_PROCESS_VENDOR_CLARIFICATION_DRAFT.md` is a different navigation-only-secondary-process/SDK-free-default-process/sequential-replacement/same-root topic. It is not edited, replaced, merged, sent or reactivated by D301. Its status remains **DEFERRED BY USER / NOT SENT**. Starting blob `7546e75844167a9a10b9ad79ef2bd04cc400173f`; exact full-content read at starting SHA retained for independent byte-equivalent verification at final SHA.

## 10. Preserved project gates — internal only

- Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE.
- D300 verdict D preserved; D299 safety contract frozen; D298 logical contract frozen.
- D296 CLOSED bounded after D297; D293 CLOSED after D294; D290 CLOSED after D291; D287 CLOSED after D288.
- INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED.
- D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED.
- Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE.
- once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN.
- real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

D299/D298 safety and closed-core boundaries are unchanged; no new call cadence/helper/r-flow/mediator/live wiring selected. D301 changes draft readiness only, not vendor support or evidence-gap status.

## 11. Documentation closeout and exactly one successor

Exactly this D301 document plus additive prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md. Historical bodies preserved; docs4-only `[skip ci]` commit. Final remote main, sole parent, actual tree, compare/doc-only statistics, all four full UTF-8 readbacks and D266 unchanged full-content/blob identity are checked after push; actual verified SHA is reported externally without a circular self-commit value here.

**NEXT EXACT TASK: D302 — USER REVIEW / EXPLICIT AUTHORIZATION FOR D301 KAKAO MOBILITY LATE-FIRST-INIT LIFECYCLE CLARIFICATION SEND ONLY.**

D302 NOT STARTED. This is a user-authorization gate, not send permission. Without explicit user send authorization: NO SEND. D266 remains separately deferred. STOP after D301 commit/push/readback.
