# ASRA V1 — Phase 0 Audit Corrections

Date: 2026-09-19  
Status: **PHASE 0 — EXITED FOR IMPLEMENTATION / WITH OPEN NON-BLOCKING GATES**
Current gate authority: §19; §1–17 preserve the correction history and prior gate timing.  
Phase1: **NOT STARTED**

## 1. Correction scope

F01–F24를 기존 Feasibility/ADR/Decisions/Cost Ledger/Handoff/Test Status에 반영하고 이 추적표를 추가했다. 코드·prototype·Android/iOS 프로젝트·AWS 리소스·Kakao 문의 발송은 범위 밖이며 수행하지 않았다. 감사 원본·MASTER·PHASE MODEL PLAN·bootstrap은 보존한다.

“RESOLVED BY DOCUMENT CORRECTION”은 **finding의 문서상 누락/오류만 해소**했다는 의미다. 컴파일·기기·법률·청구·공급자 허락 PASS가 아니다. 남는 관련 gate는 Evidence Needed와 §16에서 따로 추적한다. 앱이 없으므로 테스트 증거를 만들었다고 하지 않는다.

## 2. Audit commit

- Repository: rainbowphone89-cmd/asra-driving-ai, connection 아스라 / rainbowphone89-cmd, main.
- 9개 필수 main 문서를 순서대로 전체 읽은 뒤 실제 HEAD **d56e2c9e54feb366217d9fff1ad133f9d078bfd2** 확인.
- 원본 감사: [PHASE_0_ASTRA_HIGH_AUDIT.md](PHASE_0_ASTRA_HIGH_AUDIT.md), blob **ad8630c3b78d28d4ed9422e0641a6d1e96b7a045**.
- 감사 대상 원래 publication: 429fb69f737a49812e7c5fddbe0a4a3a2cd81585. 기존 문서 내용은 Git history에도 보존된다.
- D:\ASRA 접근 없음: local HEAD/clean/dirty/sync UNKNOWN.
- 특정 GPT-6 Astra High 모델/effort 실행 증거를 새로 확보하지 않았으며 G1 PASS가 아니다.

## 3. Findings F01–F24 tracking table

약칭: Feas=PHASE_0_FEASIBILITY_REPORT.md, ADR=PHASE_0_ARCHITECTURE_DECISION.md, Cost=ASRA_COST_LEDGER.md. S 번호는 아래 공식 근거다. Current Status는 각 finding 전체의 현재 주 상태이며 보조 조건을 Evidence Needed에 남긴다.

| Finding | Severity | 기존 문제 위치 | 공식 근거 | Correction / 현재 수정 위치 | Current Status | Evidence Needed / 남은 범위 |
|---|---|---|---|---|---|---|
| F01 | HIGH | Feas §3/ADR validation: valid ref만으로 좌표 의미 불충분 | S1/S2: WGS84·KATEC 및 Local enum | ADR §3 canonical Location·변환 미확정·known-point gate | OPEN — VENDOR EVIDENCE REQUIRED | 공식 KATEC 대응/utility 계약 + Phase1 전 기준점/왕복·실위치 테스트 |
| F02 | HIGH | ADR Race/failure: 기존 경로 유지 무조건 표현 | S2: 비동기 SDK; atomic swap 근거 없음 | ADR §4 prepare/swap 요구와 실제 보장 분리, UNKNOWN/degraded 처리 | OPEN — VENDOR EVIDENCE REQUIRED | 양 OS live 변경/rollback·잔여상태 확인 API와 실패 시나리오 |
| F03 | HIGH | Feas §3: release1.12.12만 관측 | S3: 공식 Package1.12.19 재확인 | Feas §3 docs/distribution/pinned build 분리 | RESOLVED BY DOCUMENT CORRECTION | 버전 관측 누락만 해소; supported binary·pin·build는 B-DIST OPEN |
| F04 | MEDIUM | Feas §3: Android start/release/actual 미분리 | S4: start1.12.7/release1.12.8-hotfix02 | Feas §3 actual Maven latest UNKNOWN, pin NONE | OPEN — VENDOR EVIDENCE REQUIRED | 공식 stable artifact/metadata/지원 조합; 실제 해시/build |
| F05 | HIGH | Feas §3/§7: 현재 제출 toolchain 구체값 없음 | S5: Play/Apple 최신 제출 요구 | Feas §3 target와 minimum OS 구분, Phase1 build gate | RESOLVED BY DOCUMENT CORRECTION | 정책 문서 누락만 해소; 해당 toolchain 실제 compile B-BUILD OPEN |
| F06 | HIGH | ADR 선택/비교: Native 위험 우위 과도 | S6: shared shell+native loop 가능 | ADR §2 preferred candidate와 공정 비교 gate | OPEN — ARCHITECTURE COMPARISON REQUIRED | 인력/공유 UI·실제 lifecycle/지연/작업량 비교; 필요한 제한 spike는 별도 승인 |
| F07 | MEDIUM | ADR iOS 결정: UIKit/Obj-C 경계가 shell 제한 가능 | S3: Obj-C guide/SPM, Swift compile 미증명 | ADR §1/§6 Swift shell+thin adapter 후보, SwiftUI 열어둠 | OPEN — BUILD/DEVICE TEST REQUIRED | module/header/asset/privacy/dependency를 선택한 Xcode에서 compile |
| F08 | HIGH | Feas §8 TLS 일반 원칙만; ATS guide 위험 빠짐 | S3: Arbitrary Loads/HTTP/TLS 예외 | ADR §6 secure ATS 우선·도메인별 exception record | OPEN — VENDOR EVIDENCE REQUIRED | 현행 SDK 최소 ATS 요구 서면 및 실제 build/network 검증 |
| F09 | HIGH | ADR audio/Feas data: SDK 내부 소유·수집 미확정 | S2/S3: delegate 전달/별도 SDK dependency | ADR §5 forwarding·소유권, Feas §8 직접 telemetry 분리 | OPEN — VENDOR EVIDENCE REQUIRED | focus/session 변경 주체, callback 순서, SDK meter/전송 inventory |
| F10 | HIGH | Feas §4: FGS 개념만 있고 lifecycle 증거 없음 | S7: Android FGS/focus/Play | ADR §5·TEST_STATUS OS 시나리오/권한·notification | OPEN — BUILD/DEVICE TEST REQUIRED | 화면off/백그라운드/통화/BT/권한철회 양상과 제출 증거 |
| F11 | HIGH | ADR audio: iOS 동시 mic/TBT/AI 전제 | S3/S8: Playback 예제는 duplex 증거 아님 | ADR §5/§6 session 소유 미확정, OS 중단 우선 | OPEN — BUILD/DEVICE TEST REQUIRED | vendor session 정책 + iPhone lock/suspend/통화/BT trace |
| F12 | MEDIUM | Feas §7: cloud build와 현장 디버깅 차이 | S9: cloud signing/TestFlight 배포 | Feas §7·ADR §6 dSYM/symbolication/trace/Mac 경로 | OPEN — BUILD/DEVICE TEST REQUIRED | 서명 build/iPhone·symbolication 및 debugger 접근 검증 |
| F13 | HIGH | Feas §6/ADR voice: chained 기본 확정 | S10: voice architecture 대안 | ADR §5 baseline candidate+네 후보/Phase3 전 실측 gate | OPEN — ARCHITECTURE COMPARISON REQUIRED | 동일 validator 아래 실제 Korean/차량 latency·barge-in·비용 비교 |
| F14 | HIGH | ADR audio: flush/종료복귀만 기술 | S2/S10: guide callbacks/Realtime truncate | ADR §5 audio generation·overlap/timeout/played offset | OPEN — BUILD/DEVICE TEST REQUIRED | late chunk·안내중 stop/echo·BT/call 시나리오의 실제 audible 결과 |
| F15 | HIGH | ADR schema/retry: revision/idempotency만 | S2 + 감사 논리 반례; runtime 아님 | ADR §4 명시 상태기계·epoch·confirmation·UNKNOWN·restart | OPEN — BUILD/DEVICE TEST REQUIRED | 자동 reroute/stop-start/중복/만료/restart/accepted-not-applied trace |
| F16 | HIGH | Feas §9: SDK단가 있어도 event 미정 | S11: 공시 숫자에 event 정의 없음 | Cost §2/§5 금지 등식·quota소진·총원가 불명 | OPEN — VENDOR EVIDENCE REQUIRED | 60분 event별 청구 예·모드 중복/retry/reroute·quota 동작 |
| F17 | MEDIUM | Feas §9: Local요금/Maps무료 자격 누락 | S11: quota각주/추가단가 | Cost §2 전체제품 표·first-app 조건·ASRA UNKNOWN | RESOLVED BY DOCUMENT CORRECTION | 공시 누락은 해소; ASRA entitlement는 B-ENT OPEN |
| F18 | HIGH | Cost contract: invoice 차원/30일 보존 부족 | S12: 공급자 costs 집계≠driver 귀속 | Cost §4–6 nullable IDs·invoice/window/credit/delta·보관 재검토 | OPEN — BILLING EVIDENCE REQUIRED | meter/export/invoice sample·미귀속/배부 설명·보관 정책 |
| F19 | MEDIUM | Feas routing: 역할을 독점 capability로 읽을 여지 | S10/S12: 공식 모델·가격/tool 지원 | Feas §6/Cost §3 역할=정책 명시, 품질·비용 평가규칙 | RESOLVED BY DOCUMENT CORRECTION | 개념 혼동 해소; 실제 routing 성공률/원가는 Phase7 B-ROUTER OPEN |
| F20 | HIGH | Feas privacy: third-party AI 명시허락 빠짐 | S8: Apple5.1.2(i)/2.5.4 | Feas §8 data matrix·OS권한과 AI허락 분리 | OPEN — LEGAL REVIEW REQUIRED | 고지/허락/철회·privacy manifest와 실제 데이터 일치; review 결과 |
| F21 | HIGH | Feas §8/Cost retention: 법본문/처리 역할 부족 | S13: 개인정보26/28-8·위치정보9/16 | Feas §8 법률근거·역할/이전·기록·보존 검토 | OPEN — LEGAL REVIEW REQUIRED | 사업자 분류·신고/등록·위탁/국외이전·법정보존 적용 판단 |
| F22 | HIGH | Feas G0: AI결합/캐시 질문 포괄적 | S14: 제공/cache 제한·수탁 예외 자동 적용 금지 | Feas §8 field/destination/purpose, Corrections §15 세부질문 | OPEN — VENDOR EVIDENCE REQUIRED | Local/route/ETA→OpenAI transient/log/cache/embedding/training/abuse/storage별 허락 |
| F23 | HIGH | Feas §8: Lambda900초만 있고 Gateway경계 없음 | S15: HTTP30초/REST29초와 증설 조건 | ADR §7 control/media/device 분리·timeout/async/규모 위험 | RESOLVED BY DOCUMENT CORRECTION | 설계 누락 해소; 실제 quota/부하/취소·media 선택 B-SCALE OPEN |
| F24 | MEDIUM | ADR Tool Registry: provider종속 경계 부족 | S2 + 설계 판단 | ADR §8 여섯 capability와 versioned ASRA envelopes | RESOLVED BY DOCUMENT CORRECTION | 설계 경계 해소; 실제 adapter 계약 테스트 후속, 다른 provider 구현 없음 |

문서로 닫힌 항목 **6개: F03, F05, F17, F19, F23, F24**. OPEN **18개**, 그중 HIGH **15개**다. F03/F05가 닫혀도 실제 배포지원·build gate는 여전히 OPEN이라는 점을 특히 구별한다.

### Official evidence index

모두 당일 감사의 공식 본문 근거 또는 이번 교정에서의 재열람이다. 이번에 재확인한 것은 quota/price, Local enum, SDK start/release/package, ATS, toolchain, AWS timeout, OpenAI pricing이다. 그 외는 원본 감사의 당일 열람 근거를 승계하며 신규 실측으로 표시하지 않는다.

- S1: [Local API/좌표변환](https://developers.kakao.com/docs/ko/local/dev-guide).
- S2: [Android driving](https://developers.kakaomobility.com/guide/android-ui/driving.html), [iOS driving](https://developers.kakaomobility.com/guide/ios-ui/driving.html), [Android KNTrip](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html), [iOS KNTrip](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNTrip.html).
- S3: [iOS start/ATS](https://developers.kakaomobility.com/guide/ios-ui/start.html), [release](https://developers.kakaomobility.com/guide/ios-ui/release.html), [고정 Package.swift](https://github.com/kakaomob/KNSDK-UI/blob/faee9868f8306f533af12b078907f956e3938851/Package.swift).
- S4: [Android start](https://developers.kakaomobility.com/guide/android-ui/start.html), [release](https://developers.kakaomobility.com/guide/android-ui/release.html).
- S5: [Play target](https://support.google.com/googleplay/android-developer/answer/11926878), [Apple upload requirements](https://developer.apple.com/news/upcoming-requirements/).
- S6: [Flutter channels](https://docs.flutter.dev/platform-integration/platform-channels), [RN native modules](https://reactnative.dev/docs/turbo-native-modules-introduction).
- S7: [Android FGS](https://developer.android.com/develop/background-work/services/fgs/service-types), [audio focus](https://developer.android.com/media/optimize/audio-focus), [Play FGS](https://support.google.com/googleplay/android-developer/answer/13392821).
- S8: [App Review](https://developer.apple.com/app-store/review/guidelines/), [SDK privacy](https://developer.apple.com/support/third-party-SDK-requirements/), [audio interruption archive](https://developer.apple.com/library/archive/documentation/Audio/Conceptual/AudioSessionProgrammingGuide/HandlingAudioInterruptions/HandlingAudioInterruptions.html).
- S9: [Codemagic native iOS](https://docs.codemagic.io/yaml-quick-start/building-a-native-ios-app/), [TestFlight](https://developer.apple.com/help/app-store-connect/test-a-beta-version/testflight-overview/).
- S10: [Voice agents](https://developers.openai.com/api/docs/guides/voice-agents), [Realtime](https://developers.openai.com/api/docs/guides/realtime-conversations), [Luna model](https://developers.openai.com/api/docs/models/gpt-5.6-luna).
- S11: [Kakao quota](https://developers.kakao.com/docs/ko/getting-started/quota), [Mobility price](https://developers.kakaomobility.com/price/).
- S12: [OpenAI pricing](https://developers.openai.com/api/docs/pricing), [Costs API](https://developers.openai.com/api/reference/resources/admin/subresources/organization/subresources/usage/methods/costs), [data controls](https://developers.openai.com/api/docs/guides/your-data).
- S13: [개인정보26조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0026&lsiSeq=283839&urlMode=lsScJoRltInfoR), [28조의8](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=08&joNo=0028&lsiSeq=283839&urlMode=lsScJoRltInfoR), [위치정보9조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0009&lsiSeq=277359&urlMode=lsScJoRltInfoR), [16조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0016&lsiSeq=277359&urlMode=lsScJoRltInfoR).
- S14: [Kakao 운영정책](https://developers.kakao.com/terms/ko/site-policies).
- S15: [HTTP API quotas](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-quotas.html), [REST API quotas](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-execution-service-limits-table.html), [Lambda limits](https://docs.aws.amazon.com/lambda/latest/dg/gettingstarted-limits.html).

## 4. Corrected Kakao service boundaries

Feas §2/ADR §1/Cost §2/Decisions D-011을 일치시켰다. primary는 **Kakao Mobility 카카오내비 길찾기 SDK 내장형**이다. route/ETA는 Navi REST, place/address/coordinate는 Maps REST Local이다. Maps Android/iOS mobile SDK는 기본 dependency가 아니며 추가 필요 시 중복 renderer/location/lifecycle/keys/quota/billing/privacy/branding을 별도 검증한다. 앱투앱은 핵심 Navigation Tool에서 제외한다.

기능 책임을 지정하는 것과 waypoint live mutation 원자성·음성대체 허락을 증명하는 것은 다르다. 이 교정은 SDK의 미확인 기능을 VERIFIED로 올리지 않는다.

## 5. Coordinate contract correction

ADR §3에 canonical Location의 필수 provenance/CRS/축/단위/정밀도/조회·만료와 transform version을 정의했다. Local transcoord 지원 목록에 KATEC이라는 이름이 없다는 관측만 기록하며 KTM/WTM과의 대응을 추측하지 않는다.

상세 blocker: OPEN — COORDINATE CONVERSION CONTRACT VERIFICATION REQUIRED. 주 상태는 vendor evidence OPEN, known-point round-trip·독립 기준점·실제 위치 검증은 **Phase1 전 gate**다. 이번에는 변환 코드/API 호출/테스트를 만들지 않았다.

## 6. Navigation mutation/state-machine correction

ADR §4가 단일 상세 계약이다. navigation_session_id/epoch/revision/mutation_id/action_id/expected_epoch/expected_route_revision/issued_at/expires_at/confirmation_revision/provider_operation_id(if available)/idempotency_key/result_state를 명시했다.

PENDING/ACCEPTED/APPLIED/REJECTED/FAILED/EXPIRED/SUPERSEDED/OUTCOME_UNKNOWN의 의미와 전이를 구분했다. callback이 늦게 왔다고 무조건 성공/무시하지 않고 현재 SDK의 실제 side effect를 대사한다. stop/start·재시작·reroute·waypoint·사용자 중단·retry를 명시하며 atomic swap/rollback은 미보장으로 남겼다. 문서상 상태기계는 작성됐지만 F02/F15는 실제 vendor/device 증거 없으므로 닫지 않았다.

## 7. SDK/version/toolchain correction

Feas §3은 documentation/start, release, distribution, actually pinned build를 따로 관리한다. 실제 ASRA build pin은 NONE다. iOS manifest를 다시 읽어 감사의 후보를 확인했고 Android actual Maven latest는 UNKNOWN으로 보존했다.

현재 store policy는 재확인해 build gate에 반영했다. 최신 toolchain에서 compile했다는 뜻이 아니다. guide/release 간 불일치 원인도 vendor 확인 전 추정하지 않는다. F03/F05의 문서 누락만 닫고 B-DIST/B-BUILD를 유지한다.

## 8. Cross-platform decision correction

Native는 유지하되 PREFERRED CANDIDATE로 고쳤다. Flutter/RN의 native critical loop+shared shell 가능성을 인정하고 인력/feature parity/작업량/SDK lifecycle/observability 비교를 포함했다. Phase1 전 evidence-based comparison으로 판단하며 필요한 경우에만 별도 승인된 limited spike를 계획한다. 현재 prototype 없음.

## 9. iOS correction

Swift shell + thin Obj-C adapter가 후보이고 UIKit-only/Obj-C-only를 제거했다. SwiftUI shell도 배제하지 않는다. 실제 import/header/assets/signing/cloud compile/physical debugging은 NOT RUN이다.

ATS는 secure default이며 exception을 domain/reason/minimum_scope/sdk_version/vendor_confirmation 단위로 관리한다. guide의 playback 설정이 duplex mic를 입증하지 않음을 추가했다. 실제 SDK requirements는 vendor/build OPEN이다.

## 10. Voice architecture correction

Chained는 baseline candidate로 수정했다. Realtime/GPT-Live/hybrid를 같은 validator와 local navigation safety 아래 비교한다. audio ownership·delegate forwarding·queue generation·played offset·cancel·중첩 안내·종료누락을 보완했다.

Android focus/microphone FGS/BT/HFP/A2DP/call/screen-off/background/route change, iOS AVAudioSession/routeChange/interruption/BT/call/lock/screen-off/background/activation을 TEST_STATUS에 넣었다. 차량음성 비교는 **Phase3 진입 전** gate이며 runtime PASS가 아니다.

## 11. Cost ledger correction

Cost §2에 요청된 전체 공개 quota와 확인된 추가 단가를 통합했다. app-to-app과 multi-origin의 미확정 단가는 UNKNOWN으로 두고 무료=무조건허용/단가=driver원가라는 추론을 금지한다.

Cost §4–6은 nullable vendor IDs, account/app/SKU/mode/window/quota/invoice/credit/discount/adjustment/tax/payable/reconciled/status를 추가했다. export가 없으면 aggregate match와 session 배부 추정을 분리하고 미귀속 금액을 남긴다. 30일 일괄삭제 제안을 확정 정책에서 제거했다. F18은 실제 청구 증거 전 OPEN이다.

## 12. Privacy/data-flow correction

Feas §8의 DATA FLOW MATRIX가 place/주소/좌표/route/ETA/distance/navigation state/current location/음성·텍스트/현재정보/usage를 device/backend/Kakao/OpenAI로 나눈다. 조건부 흐름은 권리·법률·허락을 충족하기 전 활성화하지 않는다.

transient inference/logging/cache/embedding/training/abuse monitoring/storage를 구분하고 Kakao→OpenAI 전달 허락을 확정하지 않는다. Apple AI 공유 허락은 OS 권한과 분리한다. 국내법 적용·신고/등록·위탁/국외처리·위치정보 사실기록·보존은 LEGAL REVIEW REQUIRED다.

## 13. AWS correction

ADR §7이 CONTROL/MEDIA/DEVICE를 분리했다. gateway 종류별 timeout과 async job/status·cancel, Lambda concurrency/provider RPM/TPM/Kakao quota/budget hot-key/logs/egress를 기록했다. 서버리스 자동확장만으로 충분하다고 하지 않는다. 설계 공백 F23은 닫았지만 실제 quota·부하·비용 검증 B-SCALE은 미실행이다.

## 14. Provider abstraction correction

ADR §8에서 Tool Registry와 Navigation/PlaceSearch/Route/ETA/CoordinateTransform/AudioGuide Provider를 구별했다. Candidate/Location/Route/NavigationState/ProviderCapability/BillingMetadata는 ASRA 소유 versioned envelope다. Kakao 객체는 adapter 안에 제한한다.

Kakao primary는 유지하고 다른 provider 구현·V1 기능 확대는 없다. 교체는 중지된 session 재계획 경계이며 주행 중 seamless swap을 약속하지 않는다.

## 15. Kakao G0 final question pack

**FINAL DRAFT / NOT SENT.** 원본 감사의12개 묶음을 아래와 같이 구체화했다. 기술 상세는 T1–T12로, 사업·법무 항목은 별도 담당으로 분리하여 모호한 Yes/No 답변을 피한다. 답변마다 product/OS/SDK version, 근거 URL·계약 조항, 제약/예외, 담당자·답변일을 요청한다. 공개문서가 충분한 항목은 문서 근거로 채우고, 실제 미확인 적용 범위만 서면으로 확인한다.

서비스: “ASRA는 Android/iOS 앱 안의 Kakao embedded navigation을 유지하며 한국어로 목적지/경유지를 바꾸고 AI 대화를 하는 상업 driving assistant입니다. 모델 제안은 validator를 거쳐 실행합니다.”

### 기술팀

| ID | 요청할 정확한 확인 |
|---|---|
| T1 | 현재 지원 Android stable Maven coordinates/version/repository 및 guide/release 차이의 공식 기준 |
| T2 | iOS supported SPM/Pods version, release/package 차이, Swift shell+Obj-C adapter의 지원 경로 |
| T3 | 해당 Android artifact의 현재 target API/16KB·전체 native dependency 지원 조합 |
| T4 | 해당 iOS distribution의 Xcode26+/iOS SDK·device/simulator·privacy bundle 호환 조합 |
| T5 | live destination/waypoint 추가·삭제·재정렬/option 변경 API, 최대 개수·원자성·rollback; KATEC↔Local CRS 공식 변환 경로·기준점 |
| T6 | automatic reroute와 app mutation 동시 발생 시 순서/중단/복구 정책 |
| T7 | accepted와 applied를 구별하는 callback/operation ID·state 조회, timeout 후 결과 확인 방법 |
| T8 | Android focus/iOS AVAudioSession category/mode/active 변경 주체, ASRA mic/player 병행·delegate forwarding 요구 |
| T9 | voice guide suppression의 OS별 공식 범위, 안내 누락/중첩/종료 callback 보장 |
| T10 | ASRA TTS 선점·복귀/가이드 완전대체, HFP/A2DP/통화/잠금/background 지원·제한 |
| T11 | with-UI overlay/custom UI 제어 목록, 필수표시 영역, 별도 Maps SDK 필요 여부 |
| T12 | 현재 binary의 최소 ATS exception domain/reason/scope와 HTTPS-only 가능 여부 |

### 사업·과금팀

| ID | 요청할 정확한 확인 |
|---|---|
| B1 | ASRA 상업 AI driving assistant 허용·별도계약/심사·사업자 조건, 상용 규모/SLA·가격/정책 변경 통지 |
| B2 | embedded real-time/safety/location 각각 billable event 정의와 중복합산·retry/실패 과금 규칙 |
| B3 | 아래60분 운행 fixture의 event별 meter건수·무료차감·유료량·단가 계산 예 |
| B4 | account/app/OS/mode quota bucket·billing timezone, Maps first-app entitlement 판정 방법, 월공통·추가쿼터 관계 |
| B5 | 운행 도중 quota exhaustion, hard block/overage/자동유료전환·상한·volume discount/VAT 정책 |
| B6 | invoice/meter export/API·request/session/meter ID 가용성, 집계지연·credit/이의제기 자료와 보관기간 |
| B7 | attribution/logo 크기·위치·가림 규칙, overlay/full custom UI/음성 교체의 계약 허용범위 |

60분 **가상 fixture(청구 예상값 아님)**: start1/stop1, 최초 route1, 자동 reroute2, waypoint 추가1·삭제1, 통신 timeout1과 retry1, safety/location 모드 전환 각각1, SDK 내부 주기 location 요청 존재 여부·개수. vendor가 OS별 실제 가능한 fixture로 수정한 뒤 이벤트/모드별 중복 여부와 총 billable건수를 제시하도록 요청한다. 어떤 event도 지금 “1회=1request”로 계산하지 않는다.

### 법무·데이터팀

| ID | 요청할 정확한 확인 |
|---|---|
| L1 | Local place_id/name/category/address/coordinates 및 Navi route/ETA/distance/state 중 OpenAI 일회성 reasoning 전달 허용 필드·조건 |
| L2 | transient inference, logging, cache, embedding, training, abuse monitoring, storage 각각 허용·금지·기간; 수탁자 예외 적용·별도 계약 |
| L3 | ASRA backend/OpenAI·재수탁자의 처리국가/data residency/국외처리, 수신자 역할·동의/고지 필수사항 |
| L4 | Navigation/Location/Core 하위 SDK 직접 수집 항목·목적·수신자·국가·보관·선택해제 및 manifest 대응 |
| L5 | cache 갱신·보존·삭제, 이용/제공사실 기록 책임, 사고 통지, 계약종료/삭제증거·재사용 제한 |

법무 항목은 Mobility가 Local/Maps 권한 주체인지 먼저 구별하여 적절한 담당에게 확인한다. 이번 작업에서는 아무 문의도 발송하지 않았다.

## 16. Remaining OPEN blockers — historical timing, superseded by §19

| ID | 현재 상태 | evidence / 책임·시점 |
|---|---|---|
| G0 | OPEN — VENDOR EVIDENCE REQUIRED | 상업/AI/branding·SDK지원/CRS/mutation/audio/ATS/meter; vendor+사업자; Phase0 재검토 전 |
| G1 | OPEN; audit execution/closure evidence missing | 요청 모델 실행 및6개 문서상 closure와18개 OPEN 검토; Phase0 승인 전 |
| B-CRS | vendor + build/device OPEN | 정확 변환 계약·known-point round-trip; Phase1 전 |
| B-ARCH | OPEN — ARCHITECTURE COMPARISON REQUIRED | 세 구조 비교/필요한 limited spike 범위; Phase1 전 |
| B-DIST/B-BUILD | vendor + build/device OPEN | 최신 지원 artifact/pin·toolchain/16KB/서명; Phase1 build gate |
| B-AUDIO | vendor + build/device OPEN | audio ownership·OS lifecycle·BT·applied/restart; Phase2/3 해당 gate |
| B-VOICE | OPEN — ARCHITECTURE COMPARISON REQUIRED | 네 voice 구조 실제 비교; Phase3 진입 전 |
| B-ENT | OPEN — BILLING EVIDENCE REQUIRED | ASRA app의 실제 free/paid entitlement; 원가·유료사용 확정 전 |
| B-LEGAL | OPEN — LEGAL REVIEW REQUIRED | 국내법·AI 공유·위탁/국외처리·보관; 외부 사용자 데이터 전 |
| B-INVOICE | OPEN — BILLING EVIDENCE REQUIRED | meter→usage→invoice·미귀속 delta; 유료 scale 전 |
| B-ROUTER/B-SCALE | build/device·billing evidence OPEN | 실제 성능·quota·부하/비용; Phase7/운영 전 |

finding 주 상태와 하위 gate는 다른 단위다. closure 숫자에 build/legal/device PASS를 섞지 않는다. 문서만으로 열 수 없는 gate 때문에 현재 GATE HOLD를 유지한다.

## 17. Phase0 gate status — historical, superseded by §19

**PHASE 0 DOCUMENTATION CORRECTED / GATE HOLD.** 24개 전부 문서에 반영했고6개 문서상 finding을 닫았다.18개는 요구 증거에 따라 OPEN이다. G0/G1 미해소이며 Phase1 NOT STARTED다.

자체검토: embedded primary, Maps mobile optional, Local와 Routing 분리, CRS 추측 없음, Native 최저위험 미확정, chained 최종선택 아님, request=session/tick/reroute 등식 금지, G0 미해소, 코드/prototype/Phase1 없음을 대조했다. 게시 전 허용7개 docs diff를 확인하고 non-force main 반영 후 본문/감사 blob 보존을 확인한다.

## 18. Next exact task

Sync D:\ASRA with main, then begin Phase1 — Cross-Platform Foundation + Map + GPS.

Do not start Phase1 automatically in this task.

## 19. Exit gate normalization — 2026-09-19 (CURRENT AUTHORITY)

**PHASE 0 — EXITED FOR IMPLEMENTATION**  
**WITH OPEN NON-BLOCKING GATES**  
Phase1: **NOT STARTED**.

Baseline main: f82dd3f2713830a4540318ee512234f77d4d852c. This is a user-directed change to gate timing and development policy, not new vendor evidence or runtime verification. Public Kakao official documentation is sufficient to begin implementing documented functions without first sending a Kakao inquiry. A written Kakao response is not a Phase1 start prerequisite.

This section and DECISIONS D-015 supersede the prior blanket HOLD, pre-Phase1 CRS/comparison requirements, pre-Phase3 voice comparison timing and obsolete next-task instructions in this document, Feasibility §4–6/10–11, ADR §2–3/5/9, Cost Ledger status/next task and earlier decisions. Their technical contracts, uncertainty, source evidence and historical audit conclusions remain intact. The original audit is unchanged.

### Phase1 start assessment

| Required start condition | Assessment / existing evidence |
|---|---|
| Implementable architecture candidate | SATISFIED FOR START: ADR §1–2 Native Android/iOS + shared backend/contracts, with native safety/execution boundaries; preferred, not empirically lowest-risk proven |
| Android/iOS basic structure decided | SATISFIED FOR START: existing app/ contains separate native Android and iOS projects in the next task; Android Kotlin shell/native view host; iOS Swift shell/native view host with thin Obj-C adapter. Platform SDK adapters stay local; shared versioned contracts/tests are repository-owned, backend remains separate. No project created now; detailed build/UI wiring belongs to Phase1 |
| Current toolchain requirements recorded | SATISFIED FOR START: Feasibility §3 records target36+, Xcode26+/iOS26SDK, runtime minimum distinct, final binary16KB and actual pins NOT RUN. Phase1 rechecks effective requirements at build time |
| SDK/provider roles separated | SATISFIED FOR START: embedded Mobility engine/renderer; Navi REST route/ETA; Local REST place/address/coordinate; Maps mobile only if separate need is evidenced |
| Coordinate design exists | SATISFIED FOR START: ADR §3 canonical Location + explicit transform boundary. Actual known-point proof is Phase1/2 integration work, not skeleton prerequisite |
| No evidenced fatal issue prohibiting foundation/map/GPS creation | No such blocker identified in current docs/audit/corrections. Unverified mutation/voice/rights remain bounded by feature/release gates; unsupported conversion or data flow is not enabled |

**Identified Phase1 START blockers: 0.** This is permission readiness for foundation work, not a guarantee that integration will succeed. If Phase1 finds an actual unsupported artifact/API or unsafe behavior, stop the affected integration, record evidence and re-evaluate; do not fake parity or weaken safety.

### OPEN findings mapped to execution gates

| Finding (all remain OPEN) | Topic | Verification phase / deadline | Required evidence / boundary |
|---|---|---|---|
| F01 | Coordinate contract / conversion | Phase1 integration; Phase2 before place→navigation execution | Canonical design exists. Verify supported transform, independent known-points, axes/units/precision and round-trip before using converted coordinates. Unknown transforms remain disabled. |
| F02 | Atomic route change / rollback | Phase2 navigation gate; Phase4 voice mutation regression | Observe applied/failed/UNKNOWN and residual SDK state; no atomicity promise without evidence. |
| F04 | Android artifact pin | Phase1 dependency resolution/build gate | Resolve official artifact, pin supported tested version and hash/dependencies; latest remains UNKNOWN until observed. |
| F06 | Native comparative risk | Phase1 integration re-evaluation checkpoint, before foundation gate | Native preferred candidate is sufficient to start. Reconsider Flutter/RN shared shell if compile/lifecycle/parity/effort evidence contradicts the choice; no mandatory pre-start spike. |
| F07 | Swift / Obj-C adapter | Phase1 iOS compile and map/GPS gate | Compile module/header/asset/privacy boundaries on selected toolchain. |
| F08 | ATS | Phase1 SDK network/build gate; before external beta | Start with secure defaults. Verify actual endpoint needs; investigate bounded exceptions only if required. Unknown exception need does not prohibit skeleton. |
| F09 | SDK ownership / collection / meter | Phase1 delegate/location inventory; Phase2 navigation; Phase3 audio; external beta privacy and paid billing gates | Preserve SDK forwarding; inspect actual collection. Split audio ownership and meter evidence into their feature/release gates. |
| F10 | Android lifecycle | Phase1 map/GPS/permissions; Phase2 background navigation; Phase3 audio; Phase8 driving QA | Physical device evidence for each enabled feature; no background voice PASS now. |
| F11 | iOS audio coexistence | Phase3 voice gate; Phase6 conversation and Phase8 driving regression | Verify mic/TBT/AI ownership, lock/call/BT/suspend behavior. |
| F12 | Cloud build / device debugging | Phase1 signing/Codemagic/TestFlight/iPhone gate | Pin build image, verify signed delivery, dSYM/symbolication and debugging access. |
| F13 | Voice architecture comparison | During Phase3 before voice architecture freeze / voice gate; Phase6 follow-up | Compare chained/Realtime/GPT-Live/hybrid with same validator and measured useful/applied/preempt latency and cost. Not required before starting Phase3. |
| F14 | Audio arbitration | Phase3 voice gate; Phase6/8 regression | Test late chunks, overlap/missing callbacks, interruption, played offset and audible preemption. |
| F15 | Mutation races / restart | Phase2 navigation gate; Phase4 natural-language mutation gate; Phase8 regression | Verify epochs, confirmations, dedup, accepted≠applied, reroute, stop/start, restart and reconciliation. |
| F16 | Embedded billable event | Phase7 reliable cost model; before paid production / paid scale | Exact request definition, mode/retry/reroute accounting and quota continuity remain unknown; no request=session/GPS equivalence. |
| F18 | Invoice reconciliation | Phase7 cost-engine gate; before paid production / paid scale | Sample usage→meter→invoice, entitlement, attribution quality and retention evidence required. |
| F20 | AI sharing permission | Before actual personal-data AI sharing; Phase3/4/5/6 as applicable; external beta gate | Implement and verify appropriate disclosure/permission before enabling affected data flow; map/GPS foundation can proceed without that flow. |
| F21 | Privacy / location legal applicability | Before external-user data collection / EXTERNAL BETA; before paid production and material scale changes | Review classification, contracts, transfer, records, retention and SDK direct collection; no legal approval claimed. |
| F22 | Kakao-derived AI data / cache rights | Phase4/5/6 affected behavior gate; before actual production transfer/cache/reuse and EXTERNAL BETA using that behavior | Keep unapproved Kakao-derived external-AI/cache/reuse flows disabled. Use synthetic fixtures or clearly permitted data paths for development; do not infer permission. |

All 18 findings remain OPEN, including 15 HIGH and 3 MEDIUM. Severity is unchanged and is not a start-dependency label. The 6 documentary closures (F03/F05/F17/F19/F23/F24) remain documentary only. Their residual distribution/build/entitlement/router/scale/provider-contract tests remain scheduled in TEST_STATUS.

### G0 release gates (all OPEN; none blocks Phase1 coding)

| Gate | Required no later than | Boundary while OPEN |
|---|---|---|
| G0-commercial | EXTERNAL BETA for applicable distribution terms; PAID PRODUCTION for commercial use / separate contract | No commercial approval or paid-launch readiness claim |
| G0-branding | EXTERNAL BETA and before production overlay/custom UI/voice replacement relying on uncertain rights | Preserve official SDK attribution and documented UI boundaries; no hiding branding or assuming unrestricted overlay rights |
| G0-data-rights | Before affected Kakao-derived production AI transfer/cache/reuse; EXTERNAL BETA if enabled; Phase4/5/6 feature gate | Affected flows stay disabled pending evidence; development can use synthetic/permitted paths |
| G0-billing (F16/F18, B-ENT/B-INVOICE) | Phase7 reliable cost-model gate and before PAID PRODUCTION / paid scale | Track estimates as estimates; account entitlement/meter/export remain unknown; no exact driver-cost or billing approval |
| G0-quota-scale | Before quota increase / COMMERCIAL SCALE; check account access/headroom before SDK use | No assumption of increased quota, automatic overage or uninterrupted navigation after quota exhaustion |

Public technical docs plus actual supported build/device evidence can resolve technical questions; an unsolicited vendor letter is not universally required. Where public evidence cannot establish commercial/data/billing rights or definitions, retain OPEN until adequate official/contract/account evidence exists. This task sends no inquiry and grants no account, spending or release approval.

G1 requested-model/effort attestation remains OPEN / UNVERIFIED. It is an audit provenance follow-up, **not a Phase1 coding blocker** under this normalization. Carry it to the Phase9 pre-external-beta readiness review; obtain verifiable evidence or record an explicit governance disposition then. Never retroactively certify the original audit's model execution.

### Validation and next step

Read all current Phase0 reports, original audit, corrections and six baseline/continuity documents. Verified starting main. Checked six start conditions, all 18 OPEN findings, six residual documentary closures and G0/G1 timing. No new external factual claims, vendor replies, SDK builds, device tests, legal/billing approvals or model attestations were obtained.

Only HANDOFF, TEST_STATUS, DECISIONS and AUDIT_CORRECTIONS are changed. Original audit and every other blob are preserved. Publication verification: inspect four-file diff and parent, non-force update main, then compare all four bodies and preserved tree blobs.

**NEXT EXACT TASK:** Sync D:\ASRA with main, then begin Phase1 — Cross-Platform Foundation + Map + GPS.

STOP. No app code, project/skeleton, Phase1 execution or inquiry in this normalization.
