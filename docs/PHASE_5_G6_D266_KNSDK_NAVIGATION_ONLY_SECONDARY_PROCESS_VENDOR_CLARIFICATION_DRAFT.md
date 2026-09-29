# PHASE 5 G6 D266 — KNSDK navigation-only secondary-process vendor clarification draft

**DRAFT ONLY — NOT SENT**

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / Medium.
Starting remote main: `c3de2dd2efaf374e02be289a08175fb9876f5eab` — exact expected SHA matched before repository changes.

## 1. Result and authority

**VENDOR CLARIFICATION REQUIRED.** Draft preparation is complete; it is not a vendor response or SDK support approval.

Inherited [D265](PHASE_5_G6_D265_EXACT_PINNED_KNSDK_UI_NAVIGATION_ONLY_SECONDARY_PROCESS_SUPPORT_CONTRACT_ACQUISITION.md): **D / AUTHORITATIVE CONTRACT UNAVAILABLE**.
[D264](PHASE_5_G6_D264_EXACT_DEDICATED_NAVIGATION_PROCESS_TERMINATION_RECREATE_BOUNDARY_EVIDENCE_AUDIT.md) candidate **STILL UNRESOLVED**.
NEW **BLOCKED**; INIT **D252 READY bounded**.

Read order: MASTER → PHASE → CURRENT_HANDOFF → D265 → relevant D264. D262 persisted-intent constraints inherited; no redesign or extra historical audit. Current pinned tree has no AGENTS.md. No post-pin/branch/unreachable D266 searched, copied or reused. No public acquisition repeated and no SDK bytes inspected.

Exact unresolved vendor premise: whether the pinned SDK supports all navigation work exclusively in one non-default :nav Activity process, with the default controller completely SDK-free, followed by a non-overlapping successor process reusing the same app-private root, including abrupt-death recovery conditions.

Internal provenance only:
- `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`.
- Inherited exact AAR identity: 31,732,161 bytes.
- SHA-256: `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`.
- No new acquisition/hash verification claimed in D266.

D265 found neither a covering support contract nor a main-process-only prohibition. Ordinary restart evidence is insufficient for this exact topology. Concurrent access and sequential replacement remain distinct; simultaneous support is not required by the proposed candidate.

## 2. Draft boundaries

Sections A and B below are alternative complete Korean vendor-facing texts with the same Q1–Q9 semantics. A is the initial support-form draft; B is a more detailed version for a later request for detail. They do not ask about different architectures and should not be submitted together as eighteen questions.

Copy only the chosen draft's subject/body after user review and explicit send authorization. Internal provenance, interpretation matrix and project gate records are not vendor-facing text. No destination address/account/channel has been selected, no external draft created, and no send preparation has occurred beyond this repository document. Any actual contact remains unauthorized.

## A. SHORT SUPPORT-TICKET VERSION

**DRAFT ONLY — NOT SENT**

제목: KNSDK UI 1.12.8-hotfix02의 별도 프로세스 전용 사용 및 순차 재시작 지원 확인

안녕하세요. Android 앱에서 `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`를 사용 중이며, 별도 프로세스 구조를 구현하기 전에 공식 지원 범위를 확인하고자 합니다.

검토 구조는 같은 package/UID의 두 프로세스입니다.
- A(default): SDK-free controller로 요청 metadata와 IPC control만 담당합니다. KNSDK.install/초기화/sharedGuidance/KNNaviView 및 Kakao navigation/map/GPS/guidance/voice 객체를 전혀 사용하지 않습니다.
- B(`:nav`): `android:process=":nav"`인 NavigationActivity가 Activity/window/View를 소유하며, KNSDK 설치·초기화와 모든 내비 기능을 이 프로세스에서만 사용합니다.
- 교체: old B 실제 종료 → controller가 종료 확인 → fresh B 생성 → install/init → 새 navigation session. SDK 소유자는 한 번에 하나이며 old/new B의 SDK 사용은 겹치지 않습니다.
- fresh B는 같은 app-private `$filesDir/knsdk` root를 순차 재사용합니다. A는 SDK 저장 데이터에도 접근하지 않습니다.

아래 9개 항목에 대해 YES / NO / CONDITIONAL로 답변 부탁드립니다.

1. non-default `:nav`에서 해당 프로세스의 Application으로 KNSDK.install을 수행하고 SDK를 초기화하는 것이 지원되나요?
2. 같은 `:nav` Activity에서 KNNaviView/map/routing/sharedGuidance/GPS·location callback/guidance callback/voice·sound를 모두 사용할 수 있나요? NavigationActivity 또는 특정 기능이 default process를 요구하면 항목을 알려주세요.
3. A가 완전히 SDK-free인 구성이 지원되나요? KNSDK를 default/main process에 반드시 설치·초기화해야 하는 요구가 있나요?
4. SDK를 사용하는 B에서만, 각 fresh process마다 install을 1회 호출하는 방식이 지원되나요? 공식 호출 횟수 기준(process/package 또는 기타)과 권장 호출 위치를 알려주세요.
5. 위 비중첩 old B 종료 → fresh B install/init이 지원되며, SDK 관점에서 ordinary app process restart와 동일하게 취급되나요? 두 판단이 다르면 구분해 주세요.
6. fresh B가 같은 `$filesDir/knsdk`와 기존 cache/configuration/unfinished trip/preferences/logs/database·files를 재사용하는 것이 지원되나요? root 밖의 SDK preferences 등도 포함해 제한을 알려주세요.
7. graceful release 없이 crash/abrupt termination된 뒤에도 5·6이 지원되나요? 필수 cleanup/KNSDKRelease/lock 해제·만료/대기시간/recovery API가 있다면 정확한 절차와 완료 조건을 알려주세요.
8. 동시 multiprocess SDK 사용 정책과, 여기서 요청하는 비중첩 순차 교체 정책이 다른가요? 두 경우를 각각 지원/미지원/조건부로 구분해 주세요. 동시 사용은 요청 범위가 아닙니다.
9. 위 답변이 정확히 1.12.8-hotfix02에 적용되나요? 이후 버전에서만 가능하다면 항목별 최소 버전과 공식 근거를 알려주세요.

YES=Supported, NO=Not supported, CONDITIONAL=Supported with conditions로 부탁드립니다. 조건이 있으면 required process, initialization order, cleanup/release requirement, storage/root restriction, minimum SDK version을 항목별로 적어주세요. 한 질문 안의 판단이 다르면 분리해 주시고, 확인 불가한 부분은 추정하지 말고 확인 불가로 표시해 주세요.

감사합니다.

## B. TECHNICAL DETAIL VERSION

**DRAFT ONLY — NOT SENT**

제목: KNSDK UI 1.12.8-hotfix02 — navigation-only secondary process와 동일 root 순차 교체 상세 확인

안녕하세요. Android 앱에서 `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`를 사용하는 별도 프로세스 구조를 검토 중입니다. 실제 구현 전에 아래 한 가지 구성의 공식 지원 범위를 확인하고자 합니다.

검토 전제:
- 동일 Android application package/UID입니다.
- Process A는 default application process입니다. SDK-free business/controller로 navigation request metadata와 IPC control만 담당하며 KNSDK.install, SDK 초기화, sharedGuidance, KNNaviView 및 Kakao navigation/map/GPS/guidance/voice 객체를 사용하지 않습니다. SDK 저장 데이터도 접근하지 않습니다.
- Process B는 `android:process=":nav"`로 지정한 NavigationActivity의 process입니다. Activity/window/View는 B가 소유합니다. 해당 process의 Application으로 KNSDK.install을 수행하고, SDK 초기화·sharedGuidance·KNNaviView·map·routing·GPS/location callbacks·guidance callbacks·voice/sound를 모두 B에서만 사용하려 합니다.
- SDK 객체나 View를 다른 process로 전달하거나 다른 process의 View hierarchy에 붙이지 않습니다.
- old B 실제 종료 → A가 종료 확인 → fresh B 생성 → fresh B install/init → 새 navigation session 순서입니다. old/new navigation SDK 소유자는 겹치지 않습니다. 종료 방법 자체에 관한 자문 요청은 아닙니다.
- 설치 root는 `KNSDK.install(application, "$filesDir/knsdk")`이며 fresh B도 같은 app-private root를 사용합니다. 동시 접근이 아닌 sequential replacement입니다.

각 Q1–Q9에 YES / NO / CONDITIONAL로 답변 부탁드립니다.

Q1. Secondary process install/init
non-default B에서 B의 Application을 등록하고 SDK를 초기화하는 것이 1.12.8-hotfix02에서 공식 지원되나요? secondary process라는 이유로 적용되는 초기화 제한이 있으면 알려주세요.

Q2. Navigation UI와 resource 소유
B의 NavigationActivity에서 KNNaviView, map/renderer, routing, sharedGuidance, GPS/location callbacks, guidance callbacks, voice/sound를 모두 소유·사용하는 것이 지원되나요? NavigationActivity 또는 이 중 특정 기능/native resource만 default process가 필요하다면 정확한 대상과 제한을 알려주세요.

Q3. SDK-free default process
A가 KNSDK를 전혀 설치·초기화·사용하지 않는 상태로 위 구성을 운영하는 것이 지원되나요? KNSDK 전체 또는 일부 구성요소를 반드시 default/main process에 먼저 설치·초기화해야 하는 요구가 있는지도 명시해 주세요.

Q4. Install 호출 횟수와 위치
SDK를 사용하는 B에서만, 각 fresh B process마다 KNSDK.install을 1회 수행하는 방식이 지원되나요? 공식 횟수 기준이 process lifetime, application package lifetime 또는 다른 범위인지와, 이러한 앱에서 권장하는 Application/Activity 등 호출 위치 및 초기화 선후관계를 알려주세요.

Q5. Sequential process replacement
old B가 완전히 종료되고 그 종료가 확인된 이후에만 fresh B에서 install/init하여 새 session을 시작하는 순차 교체가 지원되나요? SDK 관점에서 ordinary app process restart와 동일하게 취급 가능한지도 별도로 답변 부탁드립니다. 단순 Activity 재생성이 아닌 fresh process입니다.

Q6. Same-root persistent data reuse
위 순서에서 fresh B가 동일 `$filesDir/knsdk`를 다시 사용하는 것이 공식 지원되나요? cache, configuration, unfinished trip, preferences, logs, database/files 등 기존 SDK persistent data의 재사용 가능 범위를 알려주세요. SDK가 해당 root 밖에 보관하는 app-private preferences 등이 있다면 그 데이터의 순차 재사용 제한도 포함해 주세요. 동시 파일 접근 안전성을 요청하는 것은 아닙니다.

Q7. Crash/abrupt termination 후 recovery
old B가 graceful release 없이 crash 또는 abrupt termination된 경우에도 Q5·Q6이 지원되나요? 종료 전 KNSDKRelease 등이 필수인지, 실행할 수 없었던 경우 지원 여부가 달라지는지 알려주세요. 필요한 cleanup, lock 해제·만료, delay 또는 recovery API가 있으면 정확한 공개 절차·순서·완료 확인 조건을 부탁드립니다. 임의 대기시간을 안전 근거로 가정하지 않겠습니다.

Q8. Simultaneous와 sequential 정책 구분
두 process의 동시 KNSDK 사용과, 이 문의의 한 번에 하나인 SDK owner의 순차 교체에 서로 다른 지원 정책이 있나요? 각 경우를 Supported / Not supported / Supported with conditions로 구분해 주세요. 전자는 비교를 위한 정책 확인이며, 실제 검토 대상은 후자뿐입니다.

Q9. Exact-version 적용성
Q1–Q8 답변이 1.12.8-hotfix02에 적용되나요? 이후 SDK에서만 가능한 항목은 최소 지원 버전과 해당 공식 문서 또는 release note를 알려주세요. 버전 적용성을 확인할 수 없는 항목도 명시해 주세요.

답변 형식:
각 항목에 Supported(YES) / Not supported(NO) / Supported with conditions(CONDITIONAL)를 표시하고, 조건이 있으면 required process, initialization order, cleanup/release requirement, storage/root restriction, minimum SDK version을 적어주세요. 질문 안의 하위 판단이 서로 다르면 분리해 주시고, 확인 불가한 항목은 확인 불가로 남겨주세요.

감사합니다.

## 3. Question coverage and semantic equivalence

Nine distinct technical questions, represented in both drafts with the same numbering. All required topics covered YES.

| Q | Shared subject | Exact boundary / non-duplication |
| --- | --- | --- |
| 1 | Secondary install/init | Whether installation/initialization may run in non-default B |
| 2 | KNNaviView/map/routing/sharedGuidance/GPS/guidance/voice | Whether each UI/resource belongs in B; default-process Activity requirement folded here |
| 3 | SDK-free controller | Whether A may omit SDK entirely; explicit default/main-process requirement |
| 4 | Install cardinality | Each fresh B once, official process/package scope and supported call location/order |
| 5 | Sequential replacement | Supported successor process startup after actual old death; relation to ordinary restart |
| 6 | Same-root reuse | Persistent data reopening, including SDK data outside supplied root; no concurrent-safety assumption |
| 7 | Abrupt termination/recovery | Q5/Q6 when graceful release could not occur; required public recovery conditions |
| 8 | Simultaneous-versus-sequential | Separate policy answers; concurrent use is not the requested architecture |
| 9 | Version applicability | Exact pinned version versus later-only support/minimum version |

Q1 is placement, Q3 is absence of SDK in A, and Q4 is invocation scope. Q5 is process/session succession, Q6 is storage succession, and Q7 is the abnormal-termination condition. These distinctions prevent a generic “multiprocess supported” answer from hiding required conditions.

Vendor-facing texts contain no ASRA internal authority terminology, private implementation findings, keys, credentials, repository URL or unrelated product questions. No process-kill method or Binder design is requested. Placeholders such as application and $filesDir are API/path notation, not secret values.

## 4. Expected vendor answer record — unfilled

No response exists for this task. Every row below is **NOT RECEIVED**, with no inferred YES/NO.

| Question | Vendor answer | Conditions / required process / order / cleanup / root / minimum version | Provenance |
| --- | --- | --- | --- |
| Q1 | NOT RECEIVED | — | — |
| Q2 | NOT RECEIVED | — | — |
| Q3 | NOT RECEIVED | — | — |
| Q4 | NOT RECEIVED | — | — |
| Q5 | NOT RECEIVED | — | — |
| Q6 | NOT RECEIVED | — | — |
| Q7 | NOT RECEIVED | — | — |
| Q8 | NOT RECEIVED | — | — |
| Q9 | NOT RECEIVED | — | — |

## 5. Downstream interpretation matrix — no row selected

This is a future classification rule, not a current vendor verdict.

| Vendor answer | Architectural meaning |
| --- | --- |
| Secondary process YES + sequential same-root YES | Vendor blocker potentially closed only when required UI/resources, SDK-free A, cardinality, abrupt-recovery and pinned-version conditions are explicit and met; D264 Android constraints remain |
| Secondary YES + root UNRESOLVED/NO | Exact D264 candidate remains blocked; no silent alternate-root workaround |
| Secondary NO | D264 candidate rejected under that applicable vendor contract |
| Main/default process required | D264 navigation-only secondary-process candidate rejected |
| Only a newer SDK supports it | Pinned1.12.8-hotfix02 candidate remains blocked; upgrade is a separate decision |
| Ambiguous/noncommittal or version not established | Vendor blocker remains unresolved; no optimistic interpretation |
| Graceful-only support; abrupt-death case unavailable/forbidden | Required abrupt-recovery premise remains blocked; do not generalize ordinary restart approval |
| Concurrent use forbidden, sequential replacement explicitly supported | Concurrent ban alone does not reject this non-overlapping candidate; inspect all remaining exact conditions |
| Generic “multiprocess unsupported” without clarifying this SDK-free-controller/non-overlap case | Seek bounded clarification; do not silently treat an ambiguous concurrency answer as an exact secondary-process ban |

Future evidence must retain vendor provenance/date, exact SDK applicability, answered scope and conditions. A response to A or B maps to the same matrix. No row is selected before an actual answer is supplied/received.

A vendor-positive result would not itself close exclusive death→recreate ordering, controller survival/foreground return, role gating, external/stale ingress or product semantics. Do not infer production authorization, NEW READY or implementation permission. A required delay from a future response must be understood in its stated SDK recovery scope; it does not replace D264 actual-death evidence.

## 6. No-send status and preserved gates

**DRAFT ONLY — NOT SENT. Vendor contact/send=0.**
No email, ticket, inquiry form, issue, chat, phone request or vendor API call. No contact channel lookup, login or recipient selection. No secrets read or included. No reverse-engineering details included in either vendor draft. The drafting task is complete; user review/send authorization is not presumed.

D265 vendor-contract result unchanged: D / AUTHORITATIVE CONTRACT UNAVAILABLE.
Overall: VENDOR CLARIFICATION REQUIRED.
D264 candidate STILL UNRESOLVED; D263 alarm candidate REJECTED.
NEW BLOCKED; INIT D252 READY bounded.
D262 persisted intent DESIGNABLE; reconstructed trip TECHNICALLY VALID WITH MAJOR DELTA; origin UNAPPROVED/BLOCKING; PRODUCT SEMANTIC APPROVAL REQUIRED YES.
Direct implementation blocker YES; smaller prerequisite YES.
D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle/Manifest changes=0. Test/build/compile/CI/vendor/native/device/emulator executions=0. Bytecode/public-search re-audit=0. Process kill, IPC, SDK runtime, persistence/C/FIRST/proxy/INIT/NEW implementation=0. AWS/Fuel/provider/secret operations=0.

Exactly four docs-only changes: this D266 document, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing history preserved through new authoritative prefixes. [skip ci] commit; final commit/remote main reported after verification.

## 7. Exactly one NEXT EXACT TASK

**EXACT USER REVIEW / EXPLICIT AUTHORIZATION FOR KAKAO MOBILITY VENDOR CLARIFICATION SEND ONLY**

User review of the concrete A/B drafts and explicit authorization for any later vendor contact are the next prerequisite. This selection authorizes no send and begins no follow-up task. The current user request explicitly forbids sending. No vendor contract or product decision can be assumed from drafting completion.

Selected, NOT STARTED. STOP.
