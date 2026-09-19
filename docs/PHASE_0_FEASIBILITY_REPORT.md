# ASRA V1 — Phase 0 Feasibility Report

Date: 2026-09-19  
Revision: audit correction 1  
Status: **PHASE 0 DOCUMENTATION CORRECTED / GATE HOLD**  
Correction baseline: main / d56e2c9e54feb366217d9fff1ad133f9d078bfd2  
Original publication: 429fb69f737a49812e7c5fddbe0a4a3a2cd81585

## 1. 결론과 검증 수준

ASRA의 세 경험은 자연어→실제 내비, 상황→실제 후보 판단→내비, 내비 지속 중 AI/현재정보 대화다. 양 OS 인앱 SDK의 공식 경로는 존재하나 ASRA의 실제 통합·실주행·상업 조건·청구·잠금/통화 동작은 NOT RUN 또는 UNKNOWN이다.

Native Android/iOS + shared backend/contracts는 **PREFERRED CANDIDATE / NOT YET EMPIRICALLY PROVEN LOWEST-RISK**다. Chained voice도 baseline candidate이며 최종 동결이 아니다. [ADR](PHASE_0_ARCHITECTURE_DECISION.md)의 계약과 [F01–F24 교정표](PHASE_0_AUDIT_CORRECTIONS.md)를 함께 따른다.

DOC/VERIFIED는 공식 본문의 한정된 사실, DESIGN은 설계 요구/판단, UNKNOWN은 미확정, NOT RUN은 미실행이다. 문서 검증을 binary/build/device/법률/청구 PASS로 바꾸지 않는다. 감사 원본은 변경하지 않는다.

이번 교정은 main의 필수9개 문서를 지정 순서대로 전체 읽은 뒤 HEAD를 확인했다. Private/main, bootstrap .gitkeep 구조를 유지한다. D:\ASRA는 공식 로컬 root이나 접근하지 않았고 HEAD/clean/dirty/sync UNKNOWN이다. 다른 영구 프로젝트 사본·앱·prototype·AWS 리소스는 만들지 않았다.

## 2. Corrected Kakao service boundaries

| 분류 | 공식 제품 / ASRA 책임 | 포함·제외 판단 |
|---|---|---|
| A. PRIMARY NAVIGATION | **Kakao Mobility 카카오내비 길찾기 SDK — 내장형/in-app**: 앱 내부 map/navigation rendering, 차량 내비, TBT, active session, route guidance, rerouting/off-route, waypoint mutation, voice callbacks, safety mode, location/navigation state | V1 실제 내비 엔진. 역할 지정≠모든 live 동작 보증 |
| B. ROUTE / ETA DATA | Kakao Navi REST / Mobility Routing APIs: 자동차·다중경유·다중목적지, 후보 ETA, route comparison | data layer이며 실제 화면 TBT engine 아님 |
| C. PLACE / ADDRESS / COORDINATE | Kakao Maps REST Local API: 키워드/카테고리 검색, 주소검색, 주소↔좌표, 좌표계 변환 | “서울대병원”, “근처 주유소”, “빨리 갈 화장실”, “주차 가능한 고깃집”의 후보 검색 계층 |
| D. MAPS MOBILE SDK | Kakao Maps Android/iOS 일반 지도 SDK | **기본 필수 dependency에서 제외**. 별도 일반지도 화면의 구체적 필요가 생길 때 추가 검토 |
| E. APP-TO-APP | Kakao Navi Kakao SDK 길 안내/목적지 공유 | 외부 앱 실행. V1 핵심 Navigation Tool 아님 |

[Mobility SDK 제품](https://developers.kakaomobility.com/product/navisdk.html), [Local](https://developers.kakao.com/docs/ko/local/dev-guide), [Routing](https://developers.kakaomobility.com/guide/navi-api/directions.html), [Maps Android](https://apis.map.kakao.com/android_v2/docs/getting-started/), [Maps iOS](https://apis.map.kakao.com/ios_v2/docs/getting-started/gettingstarted/).

Mobility rendering으로 요구가 충족되면 별도 Maps mobile SDK를 중복 탑재하지 않는다. 추가할 경우 lifecycle·duplicated rendering/location·keys·quota/billing·privacy·branding을 각각 검증한다.

Local 결과만으로 영업/주차 가능/화장실 이용/최저유가를 확정하지 않는다. 해당 속성 근거가 없으면 UNKNOWN이며 사용자에게 짧게 확인한다. 후보→차량 접근점·좌표 검증→운전 ETA→확인→SDK 실행 순서다. 직선거리 최단과 운전시간 최단은 다르다.

## 3. Android / iOS feasibility

| 요구 | Android | iOS | 검증 수준 |
|---|---|---|---|
| 실제 in-app TBT/rendering | KNNaviView/KNGuidance | KNNaviView/KNGuidance | DOC; ASRA device NOT RUN |
| rerouting/off-route/start/stop | 공식 guide·callback | 공식 guide·delegate | DOC; 실패/동시 mutation parity UNKNOWN |
| waypoint add/remove/set | KNTrip | KNTrip | API DOC; live 재정렬/원자성/최대 개수/rollback UNKNOWN |
| route options/state | 차량·우선/회피 옵션 | 차량·우선/회피 옵션 | DOC; ASRA revision은 SDK CAS 아님 |
| multi-destination ETA | 공통 REST | 공통 REST | REST 최대30/반경10km; SDK waypoint 한계와 무관 |
| place/address | Local REST | Local REST | CRS/provenance/TTL/입구 검증 필수 |
| background GPS | OS 권한·FGS lifecycle | Core Location lifecycle | OS 기능≠ASRA background PASS |
| background mic/audio | microphone FGS/focus | AVAudioSession/background modes | lock/BT/call/suspend 미검증 |
| voice suppression | shouldPlayVoiceGuide | shouldPlayVoiceGuide | 문서상 제어 가능; replacement 계약·선점 latency 미확정 |
| UI/custom | with UI 설정·모듈형 | view/delegate·모듈형 | overlay 후보; branding/전체 skin 권리는 G0 OPEN |

근거: [Android driving](https://developers.kakaomobility.com/guide/android-ui/driving.html), [iOS driving](https://developers.kakaomobility.com/guide/ios-ui/driving.html), [Android KNTrip](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html), [iOS KNTrip](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNTrip.html), [multi-destination](https://developers.kakaomobility.com/guide/navi-api/destinations.html).

일반 route REST 경유5와 다중경유 REST30, 총거리1500km 미만 제한은 해당 API에만 적용한다. SDK 최대 경유지 수로 옮기지 않는다. multi-destination ETA는 여러 후보 비교이며 순회 최적화가 아니다. [일반](https://developers.kakaomobility.com/guide/navi-api/directions.html), [다중경유](https://developers.kakaomobility.com/guide/navi-api/waypoints.html).

### SDK distribution register — F03/F04

| 계층 | Android | iOS |
|---|---|---|
| documentation/start example | com.kakaomobility.knsdk:knsdk_ui:1.12.7 | Obj-C 중심, iOS15+, CocoaPods/SPM 경로 |
| release page 관측 | 1.12.8-hotfix02 / 2025-11-18 | 1.12.12 / 2025-09-30 |
| distribution manifest/artifact | actual Maven latest **UNKNOWN** | 공식 KNSDK-UI Package.swift **1.12.19** 재확인 |
| 실제 pinned build | **NONE / NOT RUN** | **NONE / NOT RUN** |
| binary hash/signature/compile | NOT RUN | NOT RUN |

[Android start](https://developers.kakaomobility.com/guide/android-ui/start.html), [Android release](https://developers.kakaomobility.com/guide/android-ui/release.html), [iOS start](https://developers.kakaomobility.com/guide/ios-ui/start.html), [iOS release](https://developers.kakaomobility.com/guide/ios-ui/release.html), [공식 고정 manifest](https://github.com/kakaomob/KNSDK-UI/blob/faee9868f8306f533af12b078907f956e3938851/Package.swift).

manifest의 iOS15/swift-tools5.6, KMLocationSDK1.105.9/KNSDKCore1.0.0은 배포 구조 증거이며 최신 Xcode·Swift 직접 import·양 OS parity 증거가 아니다. default-branch Package.swift도 이번 교정에서 다시 읽었다. Android metadata는 감사 시 접근 실패였고 이번에는 latest 확인으로 바꾸지 않았다. guide/release/distribution 차이의 원인은 vendor 설명 전 UNKNOWN이다.

### Store / Phase1 build gate — F05

2026-09-19 재열람: 일반 모바일 앱의 Google Play 신규/업데이트는 2026-08-31부터 target API36+, Apple App Store Connect 업로드는 2026-04-28부터 Xcode26+/iOS26SDK다. [Google Play](https://support.google.com/googleplay/android-developer/answer/11926878), [Apple](https://developer.apple.com/news/upcoming-requirements/).

minimum runtime OS와 target/build SDK는 다른 값이다. vendor guide의 target34/Xcode13 예제를 제출 기준으로 복사하지 않는다. Play 연장 승인도 가정하지 않는다. Phase1 build gate는 실제 pin/전체 dependency/toolchain/서명/16KB 포함 최종 binary 검증이며 현재 NOT RUN이다. [Android 16KB](https://developer.android.com/guide/practices/page-sizes).

## 4. 좌표·mutation·audio 안전 경계

F01: Local WGS84 결과와 SDK KATEC은 자동 호환되지 않는다. [ADR §3](PHASE_0_ARCHITECTURE_DECISION.md#3-canonical-location-계약--f01)의 coordinate_system/axis_order/unit/precision/source_provider/source_object_id/resolved_at/expires_at 계약을 적용한다. Local transcoord enum과 KATEC의 정확 대응은 **OPEN — VENDOR EVIDENCE REQUIRED**이며 Phase1 전 known-point round-trip gate가 있다. raw 좌표 casting 금지.

F02/F15: [ADR §4](PHASE_0_ARCHITECTURE_DECISION.md#4-structured-action-및-navigation-mutation-state-machine--f02f15)의 session/epoch/revision/mutation/action/idempotency/confirmation/provider-operation/result_state 계약을 따른다. SDK accepted≠applied, app revision≠SDK transaction, 자동 reroute는 app mutex로 정지하지 않는다. stop 후 늦은 start, restart dedup 유실, stale confirmation, UNKNOWN 결과를 정상 처리한다. atomic swap/rollback과 실패 시 무조건 기존 길 유지 보장은 없다.

F09–F14: native 단일 audio coordinator를 유지하되 SDK audio session/focus 변경 방식은 UNKNOWN. delegate forwarding을 보존하고 세대별 audio queue·played offset·cancel·중첩 안내·timeout을 관리한다. 세부 OS·음성 비교는 ADR §5 및 TEST_STATUS에 기록한다.

Android microphone FGS의 while-in-use/시작 제한, foreground/notification 및 audio focus 요건을 고려한다. iOS background capability는 무기한 실행 보장이 아니며 통화·시스템이 ASRA보다 우선할 수 있다. [FGS](https://developer.android.com/develop/background-work/services/fgs/service-types), [audio focus](https://developer.android.com/media/optimize/audio-focus), [Apple background policy](https://developer.apple.com/app-store/review/guidelines/).

음성 수집은 사용자가 주차 중 활성화한 운행 세션·적절한 허락 아래 제한한다. 종료된 앱의 custom wake word는 V1 제외다. 네트워크/AI budget 장애가 앱 정책 때문에 내비를 중단하지 않도록 설계하되 SDK 자체 offline/과금 차단 동작은 별도 확인한다.

## 5. 구조 3개 비교

[ADR §2](PHASE_0_ARCHITECTURE_DECISION.md#2-세-구조의-비교와-선택-gate--f06f07)의 상세 비교가 현재 기준이다.

Native는 필수 SDK/OS 경계에 추가 runtime이 적다는 장점 때문에 선호된다. Flutter/RN도 critical loop를 native에 두는 대안이 가능하고 공통 UI/feature parity·인력비에서 유리할 수 있다. 실제 통합시간·p95·장애 복구·인력 역량을 측정하지 않았으므로 Native 최저 위험 확정은 하지 않는다. 공통 core는 서버 policies와 versioned contracts이며 KMP/C++ 엔진을 새로 선택하지 않았다.

Phase1 전 evidence-based comparison이 필요하다. 문서로 부족한 핵심만 별도 승인된 limited spike 대상으로 계획하며 3개 완전 앱은 만들 필요 없다. 현재 prototype/code는 금지다.

## 6. OpenAI Voice / runtime routing

| tier | model/policy | 역할의 성격 |
|---|---|---|
| LOCAL/CODE | deterministic code | 인증/안전·세션·검증 가능한 짧은 명령; 로컬 LLM 아님 |
| Luna | gpt-5.6-luna | 단순 의도/파라미터 후보 |
| Terra | gpt-5.6-terra | 다중 조건 판단 후보 |
| Sol | gpt-5.6-sol | 현재정보/검색 결합 후보 |
| Astra | gpt-6-astra | 정당화된 비긴급 복잡추론 후보; TBT critical path 제외 |

역할은 MASTER의 정책이며 공급자의 독점 capability 구분이 아니다. Sol만 검색 가능한 것은 아니다. 모델 allowlist/snapshot/price version을 서버 관리하고 한국어 과제의 성공률·useful latency·retry/escalation/tool fan-out 포함 원가로 평가한다. 구조화 출력도 의미적 안전 보장은 아니다. account access/RPM/TPM/차량소음 인식·실측지연은 NOT RUN이다. [모델 목록](https://developers.openai.com/api/docs/models), [가격](https://developers.openai.com/api/docs/pricing).

Chained STT/text/validator/TTS는 **baseline candidate**, Realtime S2S·GPT-Live frontend+reasoning backend·hybrid는 같은 validator/tool 경계에서 비교한다. hybrid는 streaming STT/Realtime conversation + structured backend + local safety 조합이다. remote model이 TBT safety loop를 소유하지 않는다. [Voice agents](https://developers.openai.com/api/docs/guides/voice-agents).

Phase3 전 양 기기 비교 항목은 latency/barge-in/echo/BT mic/noisy cabin/사투리/욕설/불완전문장/nav interruption이다. Phase3에서 구현할 정식 음성 구조를 지금 고정하지 않는다. 이번에는 실제 비교하지 않는다.

## 7. 개발·배포와 iOS 보안

Windows Android 개발, Codemagic macOS/Xcode cloud build→서명→TestFlight→iPhone 경로를 유지한다. ASRA의 JDK/SDK/device, Apple/Codemagic 계정·서명·권한은 미확인이다. [Codemagic native iOS](https://docs.codemagic.io/yaml-quick-start/building-a-native-ios-app/), [TestFlight](https://developer.apple.com/help/app-store-connect/test-a-beta-version/testflight-overview/).

Swift shell + Obj-C adapter가 유력하되 compile 전 VERIFIED로 쓰지 않는다. UIKit native view를 사용해도 shell 전체를 UIKit/Obj-C로 강제하지 않는다. SPM/Pods 중 선택·모듈/브리징·assets·privacy/dependency pin과 최신 Xcode 실제 compile이 필요하다. cloud build는 실기기 debugger 대체가 아니므로 dSYM/symbolication/redacted trace와 필요시 Mac/Xcode 접근 경로를 준비한다.

**Default secure ATS first.** iOS guide의 광범위 HTTP/TLS 예외는 그대로 복사하지 않는다. 최신 SDK에서 실제 필요한 domain/reason/minimum_scope/sdk_version/vendor_confirmation을 기록하고 build에서 검증한다. 상태는 vendor/build OPEN이다. [공식 iOS guide](https://developers.kakaomobility.com/guide/ios-ui/start.html).

## 8. AWS 최소 구조와 개인정보

[ADR §7](PHASE_0_ARCHITECTURE_DECISION.md#7-control--media--device-경계--f23)은 CONTROL(짧은 intent/search/model/validation/cost), MEDIA/REALTIME(채택 시 지속 음성), DEVICE LOCAL(TBT/safety/audio)을 분리한다. API Gateway 종류별 timeout·Lambda concurrency·provider RPM/TPM·Kakao quota·budget hot-key·logs/egress가 risk다. 서버리스만으로 충분하다고 가정하지 않는다.

### DATA FLOW MATRIX — F20–F22

아래는 **설계 허용 후보**이며 전송 실행·법률 적합성·Kakao→OpenAI 허락을 뜻하지 않는다. “조건부” 전송은 G0/법률·목적별 허락을 충족하기 전 활성화하지 않는다. SDK 내부 직접 전송은 별도 vendor 수집 조사 대상이다.

| 데이터/기능 | Device | ASRA backend | Kakao | OpenAI | 처리·보관 경계 |
|---|---|---|---|---|---|
| Local place_id/place_name/category | 후보 표시·참조 | 검색 proxy·후보 registry | Local 요청/응답 | 조건부: 후보 reasoning 최소 항목 | session TTL; reasoning/log/cache별 G0 |
| Local address/coordinates | 검증된 Location/목적지 | 필요한 검색·좌표 검증만 | Local/내비 입력 | 조건부: 주소 해석에 꼭 필요한 최소량; 기본 제외 우선 | 정밀위치·주소 로그 금지 |
| Navi route geometry | SDK rendering | 경로 비교에 필요한 경우만 | Routing/SDK | 기본 미전송; 필요성·권리 별도 검토 | 전체 경로 cache·재사용 허락 미확인 |
| Navi ETA/distance | 후보 비교·음성 | 비교/최신성 검증 | Routing 결과 | 조건부: 후보 ID+필요한 수치 요약 | 출처/조회시각, 만료된 ETA 거절 |
| navigation state/epoch | 실행 권위·안전 | 최소 action/result 요약 | SDK state 및 직접 telemetry는 vendor 확인 | 조건부: 최소 “안내 중” 등 맥락 | provider 객체/전체 state 전송 금지 |
| device current location | GPS/TBT local | 근처검색·ETA에 필요한 시점만 | 검색/경로 및 SDK 자체 위치 전송 | 기본 제외; 기능상 필요한 전송은 별도 동의·검토 | 모든 GPS tick backend 업로드 금지 |
| spoken command 원음 | mic/일시 buffer | chained이면 필요한 relay만; realtime는 직접 media 후보 | 기본 미전송 | 선택된 STT/voice endpoint에 목적별 허락 후 | ASRA durable 원음 OFF; provider retention 별도 |
| spoken command text | local fallback·확인 | intent/validation/action | 필요한 검색 query·주소만 | intent extraction/structured reasoning | 민감 항목 최소화, 로그 redaction |
| current-information 대화 | 짧은 재생 | router/search 검증 | 기본 미전송 | 대화·웹 tool 입력 | 개인 맥락을 search query에 불필요하게 포함 금지 |
| usage/error telemetry | non-content events | cost/error ledger | vendor 자체 meter와 대사 | 공급자 usage·request metadata | pseudonym≠익명; 본문/좌표 비수집 |

목적별 상태: transient inference는 조건부 후보, logging/storage/cache는 별도 보관·권리 검토, embedding/training은 V1 목적에 포함하지 않음, provider abuse monitoring은 공급자 설정/계약에 따라 별도 확인한다. “transient”라는 이름만으로 해외처리·보관이 없어지지 않는다.

Apple의 제3자 AI personal-data 공유 고지·명시적 허락은 OS mic/location 권한과 분리한다. 주차 중 onboarding에서 항목/수신자/목적/거절·철회 영향을 안내하고 App Privacy·permission strings·privacy manifests·SDK signing·실제 전송을 맞춘다. [App Review](https://developer.apple.com/app-store/review/guidelines/), [SDK privacy 요구](https://developer.apple.com/support/third-party-SDK-requirements/).

Kakao 데이터의 제3자 제공·cache 조건과 비밀유지 수탁자 예외를 OpenAI에 자동 적용하지 않는다. [Kakao 운영정책](https://developers.kakao.com/terms/ko/site-policies). OpenAI 학습 미사용≠retention0, store:false≠전체 ZDR. endpoint/국가/재수탁/기간을 별도로 기록한다. [OpenAI data](https://developers.openai.com/api/docs/guides/your-data).

**LEGAL REVIEW REQUIRED:** 감사에서 확보한 [개인정보보호법26조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0026&lsiSeq=283839&urlMode=lsScJoRltInfoR), [28조의8](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=08&joNo=0028&lsiSeq=283839&urlMode=lsScJoRltInfoR), [위치정보법9조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0009&lsiSeq=277359&urlMode=lsScJoRltInfoR), [16조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0016&lsiSeq=277359&urlMode=lsScJoRltInfoR)의 본문 근거를 반영한다. 처리위탁·국외이전·신고/등록 해당성·위치정보 이용/제공사실 기록의 실제 적용은 법률 검토 전 확정하지 않는다. 국외이전의 법적 근거는 별도 동의 하나만 있다고 단정하지 않는다.

비용 event30일/월13개월은 최종 보존정책에서 철회한 미확정 제안이다. non-content 청구 증거는 대사/분쟁 완료 주기와 법적 보존을 반영해 별도 확정한다. 원음·정밀궤적 기본 OFF는 유지하며 법정 확인자료와 구별한다. 삭제는 접근차단/물리삭제/backup·vendor 처리까지 추적하고 DynamoDB TTL을 즉시삭제로 간주하지 않는다.

## 9. 비용·쿼터·상업 조건

공개 quota/price의 단일 상세 표는 [ASRA_COST_LEDGER §2](ASRA_COST_LEDGER.md#2-kakao-공개-쿼터와-추가요금)에 있다. Maps mobile, Local, app-to-app, Navi REST, embedded 세 모드를 모두 구분하여 2026-09-19 공식 quota/price와 대조했다.

**공개 단가≠ASRA driver당 원가.** Embedded “request1건”을 session/GPS tick/reroute와 등치하지 않는다. F16/G0는 OPEN — VENDOR EVIDENCE REQUIRED다. Maps API의 첫 활성화 앱 무료 조건을 기록했으며 ASRA entitlement는 UNKNOWN이다.

상업 AI driving assistant 허용·별도 계약·brand/attribution·overlay/custom UI·native voice suppression/완전 대체는 기술 API와 계약을 분리한다. 세부 미발송 질문은 [Corrections §15](PHASE_0_AUDIT_CORRECTIONS.md#15-kakao-g0-final-question-pack)다.

OpenAI/voice/tool 공시가격·산술·invoice dimensions는 Cost Ledger를 따른다. request/session/driver/day/month 집계는 가능하도록 설계하지만 SDK meter export가 없으면 정확한 운전자별 청구액은 증명할 수 없다. cost_status와 allocated/unknown을 명시한다. 실제 사용·청구대사 NOT RUN이다.

## 10. Blockers와 검증 종료 조건

| Gate | 필요 증거 | 현재/시점 |
|---|---|---|
| G0 | Kakao 지원버전·좌표계·mutation/audio/ATS·상업/AI/브랜딩·meter/entitlement 서면 근거 | OPEN; Phase0 gate 재검토 전 |
| G1 | 요청 감사 모델 실행 근거 및 finding 처리표 검토 | OPEN; 문서 교정만으로 independent-model PASS 아님 |
| C-CRS | 공식 변환 계약 + known-point/실위치·왕복 검증 | OPEN; Phase1 전, 이번 테스트 없음 |
| C-ARCH | Native/Flutter/RN evidence-based 비교, 필요시 승인된 제한 spike | OPEN; Phase1 전 |
| A/I-BUILD | 실제 pins, API36/Xcode26+·16KB·서명·assets·privacy/adapter build | NOT RUN; Phase1 build gate |
| A/I-DEVICE | map/GPS, SDK mutation/restart·renderer·failure parity | NOT RUN; Phase1/2·후속 gate |
| V-COMPARE | chained/Realtime/GPT-Live/hybrid 실제 voice 비교 | NOT RUN; Phase3 진입 전 비교 gate |
| L0 | 개인정보·위치정보·AI 공유·국외이전/위탁 검토 | OPEN; 외부 사용자 데이터 전 |
| C0 | vendor meter→내부 원장→invoice 및 미귀속 차이 설명 | OPEN; 유료 scale 전 |

현재 code/prototype 금지와 선행 증거가 충돌하면 임의 구현하지 않고 HOLD한다. 별도 범위를 승인받기 전 gate를 완료했다고 쓰지 않는다. SDK 지원과 OS 일반 기능의 존재는 실제 ASRA PASS가 아니다.

## 11. 자체 검증 및 변경 이력

F01–F24의 원문 문제, 현재 근거, 수정 위치, 남은 증거는 PHASE_0_AUDIT_CORRECTIONS.md에 한 행씩 기록했다. 문서 교정으로 닫힌 항목과 vendor/build/legal/billing/comparison OPEN을 구분한다. 상세 source는 각 주장 옆 링크와 감사 원본에 남긴다. 동적 자료는 열람일 관측이며 영구 최신 보장이 아니다.

2026-09-19 correction에서 quota/Local enum/start·release·manifest/ATS/toolchain/AWS timeout·OpenAI 가격을 재열람했다. 나머지 당일 감사에서 직접 읽은 source는 감사 근거를 승계한다. 최신 Apple 일부 JS 본문과 Android actual Maven 접근의 미확인을 해소했다고 주장하지 않는다.

이번 변경은 docs7개뿐이고 감사·MASTER·PHASE MODEL PLAN·bootstrap 보존을 게시 후 검증한다. 앱/SDK build·실기기·유료 호출·문의 발송·AWS 생성 없음.

NEXT EXACT TASK: Kakao G0의 미확인 billable event·좌표 변환·SDK 지원 범위를 공식 문서에서 추가 조사하고 항목별 증거표에 반영한다. 문의는 발송하지 않는다.
