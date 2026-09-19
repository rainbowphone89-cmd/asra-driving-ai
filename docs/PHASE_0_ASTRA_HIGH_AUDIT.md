# ASRA V1 — Phase 0 Independent High Audit

기준일: 2026-09-19 (UTC)  
대상: `429fb69f737a49812e7c5fddbe0a4a3a2cd81585`  
판정: **AUDIT HOLD — Phase0 PASS 불가 / Phase1 미착수**

## 1. Audit scope

기존 Phase0를 주장 집합으로 취급하고, 공식 자료의 실제 본문·배포 manifest·플랫폼 정책을 새로 확인하여 반증했다. 기존 보고서를 승인하거나 고치기 위한 요약이 아니다. 조사 범위는 Navigation, Android/iOS, 세 구현 구조, 음성, action safety, 비용, 개인정보·법률·스토어, AWS, 장기 Tool 경계다.

요청된 감사 모델은 **GPT-6 Astra High**다. 현재 세션에서 모델/effort 설정을 확인·변경한 증거는 없으며, 이 파일명은 사용자가 지정한 산출물명이다. **요청 모델 실행을 인증하거나 별도 독립 모델/감사자가 실행했다고 주장하지 않는다.** 기존 작성 대화 맥락은 존재하지만 출처 확인과 반대검증은 새로 수행했다. 따라서 G1의 특정 모델 실행 요건은 별도 증거 없이는 닫히지 않는다.

8개 필수 문서를 main에서 지정 순서대로 전체 읽은 후 repository/commit을 확인했다. 앱 코드·skeleton·프로젝트·실행 테스트·유료 API 호출·AWS 리소스·SDK 바이너리 다운로드/컴파일·외부 문의·비밀정보 입력은 수행하지 않았다. Windows `D:\ASRA`에는 접근하지 않았다.

판정어:

| 상태 | 의미 |
|---|---|
| VERIFIED | 읽은 공식 본문/저장소 객체가 그 범위의 주장을 뒷받침 |
| PARTIALLY VERIFIED | 일부는 확인되지만 ASRA 적용/전체 범위는 미확인 |
| UNVERIFIED | 필요한 공개 근거·계정·실험 증거 없음 |
| CONTRADICTED | 주장과 반대되는 근거 또는 논리적 반례 확인 |
| OUTDATED | 더 최신의 공식 배포/정책 증거를 반영하지 못함 |
| DESIGN JUDGMENT | 제안·트레이드오프 판단이며 공급자 보증/실측이 아님 |

Severity는 영향도이며 버그 재현 여부가 아니다. CRITICAL은 확인된 치명적 결함에 사용한다. 이번에는 구현이 없으므로 **확정 CRITICAL 0건**이다. HIGH 항목은 Phase0 승인 전에 계약·설계·검증계획을 보강해야 하는 중대 공백이다. 이후 테스트 제안은 실행 결과가 아니다.

## 2. Repository / commit verified

| 항목 | 조회 결과 |
|---|---|
| 연결 | 아스라 / rainbowphone89-cmd |
| Repository | rainbowphone89-cmd/asra-driving-ai |
| 공개 여부 / 기본 branch | Private / main |
| 감사 시작 main HEAD | 429fb69f737a49812e7c5fddbe0a4a3a2cd81585 |
| Publication 존재 / 메시지 | 확인 / docs: record ASRA phase 0 feasibility and conditional native architecture |
| 기준 tree | cec31a0f95348836c9189ee016000d25fb4acaa2 |
| Feasibility 원본 blob | 678966612caf7056c1117864e24937407c7c9d3e |
| Architecture 원본 blob | e0ac6f1c9d97ef77e90e75567e73819e20f1bc0c |
| 프로젝트 상태 | bootstrap .gitkeep 구조, 조회 tree에 AGENTS.md 없음 |
| D:\ASRA | 접근하지 않음; HEAD/clean/dirty/sync UNKNOWN |

감사 commit의 허용 diff는 이 파일과 ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md뿐이다. 두 원본 보고서, DECISIONS, COST_LEDGER, MASTER, PHASE MODEL PLAN은 보존한다. 감사 publication SHA는 게시 후 main/commit 기록으로 확인한다. 이 문서 안에 자기 자신의 commit SHA를 미리 넣지 않는다.

## 3. Executive audit result

**AUDIT HOLD.** Kakao Mobility 양 플랫폼 인앱 SDK의 존재와 기본 TBT/경유지/음성 제어 API는 확인된다. 그러나 ASRA의 핵심인 “화면 조작 없이 목적지 변경 + 내비 지속 + AI 대화” 전체를 증명하지는 않는다.

핵심 반증은 다음과 같다.

- iOS release 페이지 1.12.12만으로 배포 상태를 판단할 수 없다. 공식 연결 저장소 manifest에는 **1.12.19**가 있다.
- 유효한 장소 참조도 **WGS84↔KATEC 좌표계**, 출입구, 만료, 세션 소유를 잘못 처리하면 잘못된 내비 동작으로 이어진다.
- route_revision + 직렬화만으로 SDK 자체 재탐색, stop/start, 앱 재시작, 늦은 완료 이벤트를 해결하지 못한다.
- Native의 최소 위험 우위는 **DESIGN JUDGMENT**다. Flutter/RN도 내비·오디오 제어를 native에 둘 수 있으므로 prototype 비교 없이 최저 위험 확정은 과도하다.
- iOS 최신 배포·ATS·Xcode 제출조건·AVAudioSession 소유권과 양 플랫폼 잠금/통화/BT 동작은 별도 blocker다.
- 기존 가격 산술은 맞지만 Local 요금/Maps 무료 조건 누락과 SDK billable event 미정 때문에 운전자 총원가를 산출할 수 없다.
- Apple의 제3자 AI 전송 명시적 허락, 한국 법률상 처리·이전·위치정보 의무, 공급자 데이터 약관을 구체화해야 한다.

Native를 폐기할 근거도 아직 없다. **유력 후보 유지 + 확정 동결 재검토**가 적절하다. G0 해소만으로 자동 PASS할 수 없으며 아래 HIGH 교정과 G1 실행 증거가 필요하다.

## 4. Confirmed strengths

| 기존 핵심 주장 | 판정 | 독립 검증 결과 |
|---|---|---|
| Maps / route REST / 인앱 Navigation / 카카오내비 앱투앱은 별개 | VERIFIED | 지도 SDK나 REST 경로를 실제 TBT로 오인하지 않은 것은 옳다. [Maps Android](https://apis.map.kakao.com/android_v2/docs/getting-started/), [Maps iOS](https://apis.map.kakao.com/ios_v2/docs/getting-started/gettingstarted/), [Mobility SDK 제품](https://developers.kakaomobility.com/product/navisdk.html) |
| Android/iOS 인앱 SDK와 KNNaviView 존재 | VERIFIED | 문서상 존재·통합 경로 확인. ASRA 실주행 PASS와는 별개. [Android](https://developers.kakaomobility.com/guide/android-ui/driving.html), [iOS](https://developers.kakaomobility.com/guide/ios-ui/driving.html) |
| REST 경유지 한계를 SDK에 복사하면 안 됨 | VERIFIED | 일반 REST 경유5, 다중경유30, 다중목적지30/반경10km는 서로 다른 기능이다. [일반](https://developers.kakaomobility.com/guide/navi-api/directions.html), [경유](https://developers.kakaomobility.com/guide/navi-api/waypoints.html), [목적지](https://developers.kakaomobility.com/guide/navi-api/destinations.html) |
| 모델→구조화→검증→실행, accepted≠applied | DESIGN JUDGMENT | 적절한 경계. 아래 상태기계 보강 없이는 안전 보증 아님 |
| LOCAL 안전 루프와 TBT를 원격 모델에 의존시키지 않음 | DESIGN JUDGMENT | 네트워크/모델 지연과 로컬 내비 제어를 분리하는 합리적 요구 |
| SDK 1건을 1운행/1GPS로 해석하지 않음 | VERIFIED | 공시 표에 그 등식의 근거 없음. 기존 미확인 표시는 옳다. [가격](https://developers.kakaomobility.com/price/) |
| 저장 OFF≠공급자 무수집, 가명≠익명, TTL≠즉시삭제 | VERIFIED | 경계가 적절하다. [OpenAI data](https://developers.openai.com/api/docs/guides/your-data), [DynamoDB TTL](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/TTL.html) |
| 실기기/컴파일/청구대사 미실행 공개 | VERIFIED | 저장소에 실행 증거 없음. 문서 조사와 런타임 PASS를 분리한 점 유지 |

## 5. Factual errors

숫자 오류를 만들기 위해 원문의 제한 문구를 제거하지 않는다. 원문은 버전을 “관측한 문서 버전”이라고 제한했고 Local 단가를 “이번에 확정하지 않음”이라고 썼다. 이는 허위 사실이라기보다 조사 미완료다. OpenAI 모델명·공시 기본단가와 산술에서 확인된 오류도 없다.

### F01 — 유효한 candidate_ref만으로 좌표 실행 안전을 보장할 수 없음

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: Feasibility §3 및 ADR action validation은 실제 검색 결과 좌표/참조와 세션 검증으로 가짜 좌표를 막는다.
- 문제점: 출처가 진짜여도 SDK 입력 좌표계·축·단위가 다르면 잘못된 위치가 된다. 이 계약이 없다.
- 독립 근거: 양 SDK driving guide는 **KATEC**를 요구하고 KNPOI는 Android Int / iOS SInt32 좌표를 받는다. Local API의 지리좌표와 그대로 호환된다고 볼 수 없다. [Android KNPOI](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNPOI.html), [iOS KNPOI](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNPOI.html), [Local 좌표 API](https://developers.kakao.com/docs/ko/local/dev-guide)
- 실제 영향: 정상 POI가 엉뚱한 위치·차량 진입 불가 지점으로 실행될 수 있다.
- 수정 방법: canonical coordinate에 crs/axis_order/unit/precision을 명시하고 공급자별 변환 경계를 둔다. raw lon/lat의 정수 casting 금지. 변환 공식/API의 실제 지원을 확인하고 알려진 지점의 round-trip 오차, 차량 접근점/입구, 후보 출처를 검사한다. exact 변환 구현은 이번에 검증하지 않았다.

### F02 — “신규 경로 실패 시 기존 활성 경로 유지”의 무조건 보장

- **Severity: HIGH / 판정: UNVERIFIED**
- 기존 주장: ADR Race/failure는 기존 경로를 먼저 종료하지 않고 신규 경로 실패 시 유지한다.
- 문제점: 요구사항으로는 옳지만 SDK가 원자적 prepare/swap/rollback을 제공하는지는 입증되지 않았다. SDK 내부 재탐색 도중의 “기존 경로”는 이미 차량 위치와 맞지 않을 수 있다.
- 독립 근거: KNTrip 변경 메서드와 KNGuidance start/stop/callback은 확인되지만 ASRA 요구의 원자적 교체 보증은 읽은 공개 문서에서 확인되지 않는다. [Android KNTrip](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html), [iOS KNTrip](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNTrip.html)
- 실제 영향: 접수 후 적용 실패/부분 변경을 성공으로 알리거나 오래된 길을 안전한 현재 길로 안내할 위험.
- 수정 방법: 이를 검증 대상 요구로 표시하고 provider capability/실제 관측 상태에 따른 degraded/outcome_unknown 정책을 정의한다. 원자성·rollback은 G0 기술 질문과 후속 테스트로 닫는다.

## 6. Outdated claims

### F03 — iOS 배포 상태: release note와 실제 package 불일치

- **Severity: HIGH / 판정: OUTDATED**
- 기존 주장: 보고서 최신 SDK 행은 iOS release/reference 1.12.12(2025-09-30)를 관측했다.
- 문제점: 현재 공식 연결 저장소의 더 최신 manifest를 확인하지 않았다. 기존 문서 관측 값 자체가 거짓인 것은 아니다.
- 독립 근거: guide가 연결하는 kakaomob/KNSDK-UI의 관측 commit **faee9868f8306f533af12b078907f956e3938851**, 2026-09-01, “Merge tag '1.12.19'”. [고정 Package.swift](https://github.com/kakaomob/KNSDK-UI/blob/faee9868f8306f533af12b078907f956e3938851/Package.swift)는 KNSDK **1.12.19**, iOS15, swift-tools5.6, KMLocationSDK **1.105.9**, KNSDKCore **1.0.0**를 가리킨다. [release note](https://developers.kakaomobility.com/guide/ios-ui/release.html)는 여전히 1.12.12.
- 실제 영향: 다른 binary/dependency/개인정보·빌드 전제를 대상으로 feasibility를 판단할 수 있다.
- 수정 방법: guide/release/distribution/검증 binary 버전을 별도 기록하고 vendor에 지원 조합을 확인한다. manifest의 main binary checksum은 `9aa974bd57a8f73a439ad286700d4e214751a471c9be30f88df2093de5d6c3f7`이다. **다운로드·checksum 계산·서명·compile 검증은 NOT RUN.** 1.12.19는 관측 배포 후보이지 전 채널 최신/동작 보증이 아니다.
- 불일치 원인: 게시 지연은 가능한 설명일 뿐 **UNVERIFIED**. vendor가 이유를 답해야 한다.

### F04 — Android artifact 최신성 미확정

- **Severity: MEDIUM / 판정: UNVERIFIED**
- 기존 주장: start guide 1.12.7, release 1.12.8-hotfix02.
- 문제점: 서로 다른 값의 관측은 맞지만 actual latest Maven artifact는 여전히 모른다.
- 독립 근거: [start](https://developers.kakaomobility.com/guide/android-ui/start.html), [release](https://developers.kakaomobility.com/guide/android-ui/release.html)를 재열람했다. 공식 Maven metadata 주소 읽기는 본문 취득 실패/HTTP403으로 끝났다. 접근 제한을 우회하지 않았다.
- 실제 영향: 16KB·OS 호환성·수정내역을 옛 예제에 기대어 평가할 수 있다.
- 수정 방법: artifact coordinates, repository, vendor-supported stable version, checksum/릴리스 대응표를 확보한 후 핀한다. 1.12.8-hotfix02를 최신 배포 확정값으로 쓰지 않는다.

### F05 — 현재 스토어 제출 toolchain의 구체적 누락

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: 최신 제출규칙을 나중에 확인하고 Codemagic Xcode를 선택한다.
- 문제점: 현재 gate를 평가하면서 이미 적용된 제출 제약을 명시하지 않았다. minimum runtime OS와 build SDK를 구별해야 한다.
- 독립 근거: [Google Play target 정책](https://support.google.com/googleplay/android-developer/answer/11926878)은 2026-08-31부터 신규/업데이트 API36 요구 및 연장 절차를 안내한다. [Apple upcoming requirements](https://developer.apple.com/news/upcoming-requirements/)는 2026-04-28부터 Xcode26+/iOS26SDK 업로드 요구를 명시한다.
- 실제 영향: SDK guide의 옛 Xcode13/target34 예제로는 현재 제출 적합성을 주장할 수 없다.
- 수정 방법: Android target36와 선택한 Xcode26 이상 image에서 최종 dependency 전체를 검증하는 조건을 ADR에 명시한다. Play 연장은 계정에 승인됐다고 가정하지 않는다. API36/iOS26SDK는 minimum supported OS를 자동으로 그 버전까지 올리라는 뜻이 아니다.

## 7. Unsupported claims

### F06 — Native가 가장 위험이 낮다는 우위는 아직 증명 안 됨

- **Severity: HIGH / 판정: DESIGN JUDGMENT**
- 기존 주장: ADR은 native-heavy V1에서 공유 UI 이득보다 bridge 위험을 우선하고 RN의 내비 runtime을 JS와 결합하지 않으려 한다.
- 문제점: Flutter/RN도 GPS/내비/audio coordinator를 native 소유로 유지하고 low-rate command/state만 공유할 수 있다. JS 실행이 TBT 필수 경로라는 전제는 반례로 깨진다. 기존 원문이 불가능을 주장한 것은 아니다.
- 독립 근거: [Flutter platform channels](https://docs.flutter.dev/platform-integration/platform-channels), [RN native modules](https://reactnative.dev/docs/turbo-native-modules-introduction), [RN native components](https://reactnative.dev/docs/fabric-native-components-introduction)는 native 구현 경계를 지원한다.
- 실제 영향: 두 native 앱의 기능/UX/테스트 유지비를 과소평가하고 공유 shell의 타당한 이득을 버릴 수 있다.
- 수정 방법: Native는 유력 후보로 유지하되 최저 위험 확정 표현을 철회한다. §11 비교와 좁은 prototype 비교계획을 동결 조건으로 둔다. 지금 prototype 코드 작성은 금지다.

### F07 — Swift/Objective-C 및 UI shell 범위의 과도한 제한 가능성

- **Severity: MEDIUM / 판정: PARTIALLY VERIFIED**
- 기존 주장: UIKit boundary + Obj-C adapter, 상위 Swift는 adapter compile 후 확정.
- 문제점: 공급자 SDK의 Obj-C 중심 지원이 앱 전체 Obj-C 또는 UIKit-only를 요구하는 것은 아니다. 반대로 SPM 존재가 Swift API 공식 지원 보증도 아니다.
- 독립 근거: [iOS start](https://developers.kakaomobility.com/guide/ios-ui/start.html)는 Objective-C/Swift 예정과 CocoaPods·SPM 경로를 명시한다. 위 고정 Package.swift는 실제 배포 구조를 증명한다.
- 실제 영향: iOS 언어·UI 선택을 불필요하게 묶거나 반대로 지원되지 않은 Swift 직접 통합을 전제할 수 있다.
- 수정 방법: **Swift shell + 얇은 Obj-C adapter는 합리적 설계 후보**로 둔다. framework module import/헤더 노출과 필요시 bridging header를 검증한다. SwiftUI shell에서 native view를 호스팅하는 선택도 열어두되 vendor의 Swift 지원과 혼동하지 않는다. 이번 세션의 최신 Apple interop 본문 취득은 불완전했으므로 이 조합의 compile은 UNVERIFIED다.

## 8. Missing risks

### F08 — iOS guide의 광범위한 ATS 완화

- **Severity: HIGH / 판정: VERIFIED(guide 내용), UNVERIFIED(현행 binary의 필요성)**
- 기존 주장: 원문은 TLS·보안 원칙만 제시했다.
- 문제점: iOS start에는 Allow Arbitrary Loads YES, insecure HTTP 허용, forward secrecy 해제, kakao.com TLSv1.0 exception 예제가 있다.
- 독립 근거: [iOS start의 Info.plist 설정](https://developers.kakaomobility.com/guide/ios-ui/start.html) 본문 직접 확인.
- 실제 영향: 예제 복사로 ASRA 전체 전송 보호를 넓게 약화시키거나 심사 설명 의무를 놓칠 수 있다. 현재 SDK가 실제 평문 전송한다는 증거는 아니다.
- 수정 방법: 기본 ATS/HTTPS를 유지하고 1.12.19의 실제 endpoint/최소 exception 필요성을 vendor에 확인한다. 불가피한 예외는 도메인·목적·기간·심사 근거를 제한하여 결정한다.

### F09 — SDK 내부 계량·수집·delegate 소유권은 앱 정책과 별개

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: 단일 coordinator, 저장 OFF, 비용 이벤트로 제어한다.
- 문제점: SDK 자체 네트워크/위치 모듈/오디오 세션이 앱의 telemetry·저장·예산·소유권 경계를 우회할 수 있다.
- 독립 근거: driving guides는 guidance delegate 전달을 KNNaviView에 유지하도록 설명한다. iOS package에는 별도 location/core 의존성이 있다. [Android driving](https://developers.kakaomobility.com/guide/android-ui/driving.html), [iOS driving](https://developers.kakaomobility.com/guide/ios-ui/driving.html), [고정 package](https://github.com/kakaomob/KNSDK-UI/blob/faee9868f8306f533af12b078907f956e3938851/Package.swift)
- 실제 영향: ASRA가 delegate를 덮어써 UI가 갱신되지 않거나 SDK가 비용/위치 데이터를 별도로 생성할 수 있다.
- 수정 방법: documented delegate forwarding, callback 순서/return 값 병합, audio session 변경 주체, SDK meter와 데이터 흐름을 별도 계약·관측 대상으로 지정한다.

## 9. Android findings

| 요구 | 판정 / 독립 확인 | 남은 한계 |
|---|---|---|
| 인앱 renderer·TBT·view | VERIFIED: KNNaviView/KNGuidance | 실기기 rendering/rotation/background 미실행 |
| reroute/off-route/start/stop | VERIFIED: guide/reference API·콜백 | 자동 재탐색과 수동 변경 경합/실패 적용 결과 UNVERIFIED |
| waypoint 추가/삭제/목록 변경 | VERIFIED: KNTrip API | 주행 중 원자적 mutation/최대 개수/rollback UNVERIFIED |
| route options/state | PARTIALLY VERIFIED: option·상태 API | ASRA route_revision은 앱 소유 버전이며 SDK CAS 기능 아님 |
| voice suppression | VERIFIED: shouldPlayVoiceGuide false 제어 | 제품 차원의 전체 음성 교체 허락/PCM 믹싱 보증 아님 |
| custom UI/overlay | PARTIALLY VERIFIED: with UI 설정 및 모듈형 | private hierarchy 수정·로고 제거·완전 skin 권한 UNVERIFIED |
| Maps SDK 동시 탑재 | DESIGN JUDGMENT: 기본 필요 없음 | Mobility renderer부터 평가, 별도 Maps 필요성 입증 후 추가 |
| 현재 artifact/16KB | PARTIALLY VERIFIED | release 공지≠ASRA AAB 모든 .so 정렬·page-size PASS |

기술 근거: [KNGuidance](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNGuidance.html), [KNTrip](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html), [음성 delegate](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_VoiceGuideDelegate.html), [16KB Android 문서](https://developer.android.com/guide/practices/page-sizes).

### F10 — Android background/마이크의 lifecycle와 제출 증거

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: 주차 중 시작한 세션과 FGS로 background 음성/GPS를 구성한다.
- 문제점: 권한 보유만으로 background에서 microphone FGS를 자유롭게 시작할 수 없고, 재시작·권한 철회·화면잠금·통화·focus 상실은 다른 경로다.
- 독립 근거: [FGS types](https://developer.android.com/develop/background-work/services/fgs/service-types), [audio focus](https://developer.android.com/media/optimize/audio-focus), [Play background location](https://support.google.com/googleplay/android-developer/answer/9799150), [Play FGS requirements](https://support.google.com/googleplay/android-developer/answer/13392821). Play는 voice assistant 같은 microphone 사례를 제시하지만 ASRA 개별 승인을 의미하지 않는다.
- 실제 영향: 화면을 켜지 않는 핵심 UX가 권한/서비스 시작 시점 또는 제출 심사에서 막힐 수 있다.
- 수정 방법: foreground 시작→활성 운행→잠금→통화→복귀→권한철회별 location/microphone/mediaPlayback FGS, notification, user-visible 종료, 재개 정책을 명시한다. 권한 목적·고지·FGS 시연 영상을 제출 조건으로 기록한다. 16KB는 공지만 믿지 말고 최종 AAB 전체와 16KB 장치에서 검사한다.

Windows Android 개발 경로는 유효하지만 D:\ASRA, SDK/JDK, USB 실기기 환경은 이번에 미확인이다. 최신 API36/16KB 요구와 vendor 지원 조합 확보가 먼저다.

## 10. iOS findings

문서상 in-app TBT, KNNaviView, KNTrip, KNGuidance, 경로이탈/안내 delegate는 **VERIFIED**다. live waypoint mutation의 최대 개수·원자성, 화면잠금 마이크+TBT+AI 동시 운용, background 복귀, SDK audio session 소유권은 **UNVERIFIED**다. Android와 API 이름이 비슷한 것은 행동 parity 증거가 아니다. [iOS driving](https://developers.kakaomobility.com/guide/ios-ui/driving.html), [KNGuidance](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNGuidance.html), [KNNaviView](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNNaviView.html).

### F11 — iOS 내비·마이크·AI 오디오의 공존이 가장 큰 플랫폼 전제

- **Severity: HIGH / 판정: UNVERIFIED**
- 기존 주장: Obj-C boundary와 단일 audio coordinator로 native SDK/AI 오디오를 통합한다.
- 문제점: SDK가 AVAudioSession category/mode/activation을 변경하는지, ASRA가 유일한 capture/playback owner가 될 수 있는지 모른다. background mode는 앱이 무기한 실행된다는 권리가 아니다.
- 독립 근거: Apple은 interruption/route-change 처리 책임을 설명하며 Core Location background에서도 시스템 suspension/termination 가능성을 다룬다. [audio interruptions (archive)](https://developer.apple.com/library/archive/documentation/Audio/Conceptual/AudioSessionProgrammingGuide/HandlingAudioInterruptions/HandlingAudioInterruptions.html), [route changes (archive)](https://developer.apple.com/library/archive/documentation/Audio/Conceptual/AudioSessionProgrammingGuide/HandlingAudioHardwareRouteChanges/HandlingAudioHardwareRouteChanges.html), [WWDC2023 Core Location](https://developer.apple.com/videos/play/wwdc2023/10180/).
- 실제 영향: iOS에서 잠금 후 듣기/말하기·내비 안내가 끊겨 세 번째 핵심 경험이 성립하지 않을 수 있다.
- 수정 방법: SDK 세션 설정 정책을 서면 확보하고 lock/screen-off/call/BT change/suspend/resume/permission loss 매트릭스를 작성한다. 통화·시스템 중단보다 ASRA 우선순위가 항상 높다는 보장은 금지한다. 최신 AVAudioSession/BT API 본문 일부는 이번 도구에서 취득하지 못했으므로 정확한 category/options 조합은 미확정으로 둔다.

### F12 — Cloud build 가능성과 iOS 디버깅 가능성을 분리

- **Severity: MEDIUM / 판정: PARTIALLY VERIFIED**
- 기존 주장: GitHub→Codemagic→TestFlight→iPhone, Mac 미보유 시 비용 증가.
- 문제점: signed archive가 나와도 native renderer/audio/Obj-C crash를 Windows에서 직접 Xcode 디버깅할 수 있다는 뜻이 아니다.
- 독립 근거: [Codemagic native iOS](https://docs.codemagic.io/yaml-quick-start/building-a-native-ios-app/)는 signing/publishing과 Xcode image 선택 경로를 제공한다. 관측 메뉴는 26.6 default/27 edge이며 “latest”에 무조건 의존하면 안 된다. [TestFlight](https://developer.apple.com/help/app-store-connect/test-a-beta-version/testflight-overview/)는 beta 배포 경로이지 디버거 대체가 아니다.
- 실제 영향: 컴파일 실패와 실제 BT/위치 재현을 위한 반복 시간이 일정·인건비 병목이 된다.
- 수정 방법: 지원되는 고정 Xcode26+ image, SPM pin, 서명 권한, dSYM·symbolication·개인정보 제거 trace 수집, 필요시 승인된 Mac/Xcode 접근 경로를 gate에 기록한다. 지금 계정·키·CI·기기를 구성하지 않는다.

iOS 전체 Obj-C는 필요하다고 입증되지 않았다. Swift shell + Obj-C SDK adapter는 유지 가능한 후보이고 UIKit view 경계와 shell 기술 선택은 분리한다. Objective-C wrapper, framework module import, bridging header 필요성, SDK asset/privacy bundle 포함, device/simulator slice와 Xcode 호환성은 실제 package 검사·compile로 확인해야 한다. CocoaPods/SPM 지원 문구만으로 둘 다 현재 동일 binary를 배포한다고 가정하지 않는다.

## 11. Cross-platform architecture findings

아래는 **DESIGN JUDGMENT**이며 실제 난이도·기간·p95를 측정한 표가 아니다.

| 비교 항목 | Flutter + native | RN + native | Native Android/iOS |
|---|---|---|---|
| SDK renderer/lifecycle | PlatformView + native lifecycle; 합성 검증 필요 | Fabric component + native lifecycle | View/UIView 직접 통합 |
| GPS/background/마이크/TTS/BT | 두 OS native 구현 필요 | 두 OS native 구현 필요 | 두 OS 구현 필요 |
| nav voice/AI preemption | native coordinator 소유 가능 | native coordinator 소유 가능; JS 응답 불필요하게 설계 가능 | native coordinator 직접 연결 |
| critical latency | channel을 critical loop 밖으로 빼면 bridge 지연 강제 아님 | JS를 critical loop 밖으로 빼면 JS pause가 TBT를 강제 중단하지 않음 | 경계 수는 적지만 SDK/OS/네트워크 지연은 남음 |
| crash isolation | native SDK crash는 앱 전체에 영향 가능 | 동일 | Native 자체도 process isolation을 제공하지 않음 |
| UI·feature parity | 공통 shell로 중복 감소, capability 분기 필요 | 공통 shell로 중복 감소, capability 분기 필요 | 두 앱 구현 차이/출시 지연 위험 |
| observability | Dart/native 상관 ID·스택 필요 | JS/native 상관 ID·스택 필요 | Kotlin/Obj-C/Swift trace 두 벌 필요 |
| SDK update | plugin/channel + OS 변경 대응 | codegen/Fabric/module + OS 변경 대응 | OS/SDK adapter 직접 변경 |
| CI/CD | 양 OS toolchain + Flutter | 양 OS toolchain + JS/native tooling | 양 OS toolchain; 한 런타임 층 적음 |
| Android 디버깅 | Windows native+Flutter | Windows native+RN | Windows native |
| iOS 디버깅 | macOS/Xcode·실기기 여전히 필요 | 동일 | 동일; cloud build로 없어지지 않음 |
| 향후 CarPlay/Android Auto | 별도 native 통합·공급자/플랫폼 자격 필요 | 동일 | native 재사용 여지, entitlement 보증 없음 |
| mini-app/tool 확장 | UI 공유 이점 가능 | UI 공유 이점 가능 | versioned tool contract로 가능, UI 두 벌 부담 |
| 유지보수 인력 | Flutter+양 OS 역량 | TS/RN+양 OS 역량 | 양 OS 역량; UI/domain 중복 억제 필요 |

새 Flutter 문서는 HCPP를 experimental로 설명하며 AndroidAPI34+/Vulkan/Impeller 등의 조건을 둔다. 이는 옛 platform-view 비용 논리를 모든 조합에 일반화하면 안 된다는 근거이지 Kakao 성능 PASS가 아니다. iOS PlatformView는 UIScene lifecycle 등록 변화도 확인해야 한다. RN은 새로운 native module/component와 threading model 기준으로 비교해야 한다. [Flutter Android views](https://docs.flutter.dev/platform-integration/android/platform-views), [Flutter iOS views](https://docs.flutter.dev/platform-integration/ios/platform-views), [RN threading](https://reactnative.dev/architecture/threading-model).

**권고:** 최소 native UI의 V1에서는 Native가 유력하다. 다만 인력·기술경험·공통 shell 비중이 다르면 Flutter/RN이 총비용에서 나을 수 있다. 현재 인력 역량은 미확인이다. 향후 승인된 범위에서 Native와 가장 적합한 공유 shell 하나를 동일 좁은 시나리오로 비교하고, 둘 다 SDK rendering/잠금 복귀/안내 선점/실제 action 적용을 만족하면 구현·변경·디버깅 시간을 비교한다. 3개 완제품을 만들 필요는 없다.

Phase0에서 정할 비교 기준은 callback 전달 정확성, native action의 JS/Dart 비의존성, p50/p95 실제 audible preemption·command applied 지연, UI lifecycle, crash 원인 추적, Android/iOS parity, CI 재현성, 동일 변경의 작업량이다. 수치 목표는 제품 요구로 합의할 값이며 이번 관측 성능으로 꾸미지 않는다. prototype는 이번 감사에서 실행하지 않는다.

## 12. Voice architecture findings

### F13 — Chained 기본 선택의 운전 UX 지연 근거 부족

- **Severity: HIGH / 판정: DESIGN JUDGMENT**
- 기존 주장: STT→text router→validation→TTS가 관측·제어가 쉬워 기본이다.
- 문제점: endpointer+STT+router+검색/ETA+validation/SDK+TTS 대기가 누적된다. “알겠습니다” 첫 음성이 빠른 것과 실제 목적지가 바뀌는 것은 다르다.
- 독립 근거: OpenAI는 chained와 speech-to-speech를 서로 다른 제어/latency 선택으로 설명한다. Realtime/GPT-Live도 검증된 tool boundary를 둘 수 있다. [Voice agents](https://developers.openai.com/api/docs/guides/voice-agents), [Realtime conversation](https://developers.openai.com/api/docs/guides/realtime-conversations).
- 실제 영향: 운전 중 긴 대기·늦은 실행·반복 명령으로 안전성과 사용성을 손상시킬 수 있다.
- 수정 방법: chained 단독 고정 대신 초기 **hybrid/Realtime 비교**를 검증계획에 포함한다. safety loop는 공통으로 로컬에 둔다. simple stop/query 등 검증 가능한 명령은 deterministic 경로, 상황 대화는 low-latency 후보를 평가한다.

| 구조 | 이점 | 주요 위험 / 반드시 비교할 것 |
|---|---|---|
| Chained | 단계별 관측·회귀·모델 비용 관리 | 여러 단계 지연, STT 종결 대기, barge-in·echo를 별도 구현 |
| Realtime S2S | streaming/full-duplex·중단 경로 | remote turn/음성 상태와 native 선점 정합성, audio+text 비용 |
| GPT-Live + backend | 음성 프런트와 추론 분리 | session 시간 과금+backend/tool 중복, 앱 audio ownership은 여전히 필요 |
| Hybrid | 짧은 명령/대화별 경로 선택 | 두 capture/player 동시 소유 금지, router/취소/비용 상태 복잡도 |

### F14 — Callback만으로 안전한 음성 arbitration이 완성되지 않음

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: SDK 안내 시작 시 AI flush/cancel, 종료 후 stale 검증해 재개.
- 문제점: overlapping 안내, 종료 callback 누락, 통화 중단, BT 전환, 비동기 cancel 후 늦은 audio chunk가 빠져 있다. 마이크를 내비 음성 동안 전부 닫으면 사용자 “그만/아니야”도 잃는다.
- 독립 근거: 양 플랫폼 shouldPlay delegate로 억제 가능하다. iOS replaceSndData와 Android sound container의 문서상 MP3 조건은 있지만 raw PCM mixer/독점 audio session 보증은 아니다. [iOS voice](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/interface-KNGuidance_VoiceGuideDelegate.html), [Android voice](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_VoiceGuideDelegate.html). Realtime의 재생 중단 시 서버 대화 내용 정합성도 관리해야 한다. [Realtime truncation](https://developers.openai.com/api/docs/guides/realtime-conversations).
- 실제 영향: 내비와 AI가 겹쳐 말하거나 안 들은 내용을 사용자가 들었다고 처리하고, 취소한 행동을 다시 실행할 수 있다.
- 수정 방법: 한 native mic/player owner, utterance_id/audio_generation, 안내 중첩/누락 timeout, OS interruption 상태, played offset 기반 truncate/cancel, SDK delegate forwarding을 정의한다. SDK 안내에 의한 local clear는 사용자의 VAD event가 아니므로 자동 server truncation을 가정하지 않는다.

양 플랫폼 voice suppression은 **문서상 VERIFIED**, 전체 음성 교체의 상업 허락은 **UNVERIFIED**다. “기술적으로 음소거 가능”과 “내비 지시 전체를 ASRA TTS로 재작성·대체해도 됨”은 별개다.

후속 평가 매트릭스(DESIGN):

| 상황 | 수집해야 할 성공/실패 증거 |
|---|---|
| 차량 소음·한국어 사투리·욕설·불완전 주소 | 올바른 slot/후보, 모호성 확인, 실제 SDK 목적지; STT 문자열 정확도만으로 PASS 금지 |
| barge-in·내비 말하는 중 사용자 정정 | 언제 mic를 들었는지/누락했는지, AI 재생 차단 시각, stop/수정 적용 시각 |
| HFP/A2DP·BT mic·연결/해제 | 실제 input/output route·sample format·echo·재개; 두 profile의 동시 고품질 duplex를 가정하지 않음 |
| 통화/잠금/화면 꺼짐 | OS 세션/권한 변화, SDK 안내 복귀, 사용자가 들은 내용과 대화상태 일치 |
| 터널/망 저하/재접속 | 현재 SDK 내비의 실제 지속 범위, 오래된 action 폐기, bounded retry, offline 과장 금지 |
| latency | end-of-speech→유용한 첫 답변, SDK applied, audible nav preempt 각각 p50/p95; acknowledgment 분리 |

## 13. Safety/action-schema findings

### F15 — 현재 필드만으로 exactly-once·최신 상태 보장 불가

- **Severity: HIGH / 판정: DESIGN JUDGMENT(불충분한 계약)**
- 기존 주장: candidate_ref/route_ref/revision/expiry/idempotency/confirmation/evidence와 device 직렬화로 제어한다.
- 문제점: app revision은 SDK CAS가 아니다. SDK 자율 reroute는 앱 mutex와 무관하게 진행할 수 있다. 동일 action_id의 다른 payload, restart 후 dedup 유실, stop 후 늦은 start, stale confirmation, SDK accepted-but-not-applied가 미정이다.
- 독립 근거: 공개 KNGuidance/KNTrip은 비동기 경로·안내·변경 인터페이스다. 읽은 reference에서 ASRA의 epoch/CAS/transaction 보증은 확인되지 않는다. 아래 반례는 실행 재현이 아닌 **계약에 대한 논리적 반대검증**이다. [Android guidance](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNGuidance.html), [iOS guidance](https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNGuidance.html).
- 실제 영향: 사용자가 취소한 목적지 부활, 잘못된 waypoint 삭제, 중복 과금·경로변경, 성공 허위 고지.
- 수정 방법: 아래 추가 계약·상태기계·postcondition·reconciliation을 명문화한다. 필드를 추가하는 것만으로 SDK 원자성을 만들 수 없다는 한계도 남긴다.

권고 추가 필드(DESIGN; 모델은 권한/확인 값을 발급하지 못함):

| 경계 | 필드/불변식 |
|---|---|
| 소유권 | authenticated actor/device/session, navigation_epoch, capability_version |
| 순서/취소 | user_turn_id, monotonic command_seq, supersedes/cancels, action payload hash |
| route/waypoint | expected_route_revision, route_config_hash, stable waypoint IDs + set version |
| 장소/좌표 | candidate provenance/provider ID/query time/expiry, CRS/축/단위/precision, drivable entrance |
| 현재 위치 | sampled_at/accuracy, movement envelope; 이동 후 후보/ETA 재검증 |
| 확인 | confirmation token을 payload hash+epoch+revision+expiry에 바인딩 |
| 검증 정책 | validator version, bounded retries, semantic outcome/correlation evidence |
| 재시작 | 제한된 영속 dedup/result record, 새 epoch, 복원 상태 검증; 과거 mutation 자동 replay 금지 |

권고 상태기계: RECEIVED → VALIDATED → NEEDS_CONFIRMATION(해당 시) → DISPATCHED → APPLIED. 별도 terminal은 REJECTED/EXPIRED/CANCELLED/FAILED, 불명확한 SDK 결과는 OUTCOME_UNKNOWN이다. ACCEPTED는 APPLIED가 아니다. OUTCOME_UNKNOWN에서는 동일 mutation을 맹목 재시도하지 말고 관측 가능한 SDK destination/vias/options/state와 대사한다. 알 수 없으면 새 사용자 의사를 받고 상태를 복구한다.

| 공격 시나리오 | 현재 계약 공백 | 교정 및 후속 oracle |
|---|---|---|
| LLM fabricated POI / 다른 세션 valid ref | 형식만 맞는 ref 수용 가능 | session/provider registry 소유·TTL 검증; raw model 좌표 실행 금지 |
| valid POI but 잘못된 CRS/입구 | 참조가 진짜여도 위험 | F01 변환 fixture/운전 진입점 검사 |
| stale result / 위치 이동 / provider 만료 | expires만으론 ETA·후보 유효성 부족 | 이동·정확도·조회시각·POI TTL 재평가 |
| duplicate/retry | 동일 ID 다른 payload 또는 다른 ID 같은 재전송 | payload hash 충돌 거부, attempt와 logical action 분리 |
| autonomous reroute race | validation 뒤 SDK state가 변함 | command와 SDK event를 같은 local ordering 경계에 수용, postcondition 확인; SDK correlation 한계 vendor 확인 |
| waypoint add/remove race | 배열 index가 이미 다른 지점 | stable ID+set version, stale 변경 거부 |
| stop/start / delayed model | stop 이후 old start 부활 | stop 시 epoch/sequence 취소 범위 반영, 늦은 callback·생성 폐기 |
| route 바뀐 뒤 confirmation | 옛 “네”로 새 route 승인 | confirmation을 payload/epoch/revision에 결박하고 재확인 |
| SDK rejects / accepts-not-applies | accepted를 완료 취급할 위험 | timeout + observed state + OUTCOME_UNKNOWN; 성공 발화는 applied 증거 후 |
| user interrupts / 다중 발화 | 최신 의도 순서 불명 | turn 단위 cancel/supersede, mutation queue 정책 |
| offline/reconnect | 오래된 outbox action replay | TTL/epoch 재검증, read와 mutation retry 구분 |
| process restart | in-memory idempotency 유실 | 새 epoch + durable bounded dedup + SDK 현재 상태 재조회 |

네트워크 실패 중 새 길 계산은 중단할 수 있어도 이미 활성 SDK 경로의 지속은 공급자 지원 범위다. “이전 길 유지” 요구는 atomic swap 지원과 별도이며, 실패를 숨기거나 오래된 화면을 현재 지시로 읽지 않는다. 운전자에게 긴 조작을 강요하지 않고 짧은 실패 안내와 안전한 재요청 경로를 둔다.

## 14. Cost findings

### 재검증한 공시 수치

**VERIFIED: 공시 수치 / UNVERIFIED: ASRA 계정 적용·실제 청구·SDK meter.** 원화는 원/요청, 무료량은 일 기준이다. 각 공급자 가격·세금·약정은 별도이며 두 회사의 meter를 합치지 않는다.

| Kakao 항목 | 무료 일간량 | 공시 초과 단가 | 기존과 비교 |
|---|---:|---:|---|
| 일반 route / 미래 운행 | 10,000 / 5,000 | 각각 8원(초과 월100만건 구간) | 일치 |
| 다중 경유지 | 5,000 | 16원(초과 월50만건 구간) | 일치 |
| 다중 목적지 | 1,000 | 20원(초과 월30만건 구간) | 일치 |
| SDK 실시간/안전/위치 모드 | 각각100,000 | 각각1원 | 숫자 일치, “1건” 발생 조건 미확인 |
| Maps Android/iOS | 300,000 | 0.1원 | 초과 단가/무료 자격 보강 필요 |
| Local 주소·역주소·행정구역·좌표계 변환 | 각각100,000 | 0.5원 | 기존 미확정 단가를 이번에 확인 |
| Local 키워드·카테고리 | 각각100,000 | 2원 | 기존 미확정 단가를 이번에 확인 |

[Mobility 가격표](https://developers.kakaomobility.com/price/)와 [Kakao Developers quota/추가요금](https://developers.kakao.com/docs/ko/getting-started/quota)을 직접 확인했다. 구간 이후 요율은 계약/표의 추가 구간을 적용해야 하며 위 첫 구간을 무제한 고정단가로 쓰지 않는다.

### F16 — SDK billable event 미정은 사업모델 blocker

- **Severity: HIGH / 판정: UNVERIFIED**
- 기존 주장: 1원/요청, 발생 조건은 G0 미확인.
- 문제점: 기존 unknown 표시는 옳지만 그것이 총원가 추정 자체를 막는 중대 전제임을 더 강하게 반영해야 한다.
- 독립 근거: 위 공식 가격표에는 drive/GPS tick/retry/reroute 각각의 billable event 정의가 없다.
- 실제 영향: 고빈도 내부 요청·다중 모드·재시도가 과금되면 사용자 수보다 운행시간·네트워크 품질에 따라 비용이 커질 수 있다.
- 수정 방법: §17의 동일 운행 시나리오별 meter 예와 export/invoice 대응표를 요구한다. **1 request=1 drive 또는 1 GPS update는 미확인이며 사용 금지.** 앱 AI budget은 SDK 공급자의 hard quota 차단을 막지 못한다. 운행 전 여유량과 vendor 연속성 정책을 별도 확보한다.

### F17 — Maps 무료 자격 및 Local 가격 누락

- **Severity: MEDIUM / 판정: PARTIALLY VERIFIED**
- 기존 주장: Maps 일30만, Local 일10만; Local 초과단가 미확정.
- 문제점: 공식 표에는 **개발자 계정에서 첫 번째 활성화 앱만 Maps 무료 quota**라는 각주와 Local 추가단가가 있다.
- 독립 근거: 위 quota 표 각주와 유료 API 표.
- 실제 영향: 기존 계정에 다른 활성 앱이 있으면 ASRA의 무료 가정을 적용할 수 없다.
- 수정 방법: first-app entitlement, 월공통300만과 추가쿼터 예외, 계정/app별 적용을 기록한다. Maps/Local와 Mobility 계약을 구분한다. 실제 계정 관리화면·승인 여부는 조회하지 않았다.

OpenAI 단위: 아래 4개 모델은 short-context Standard USD/1M tokens. 공식 모델 페이지에서 존재·modality·가격을 새로 확인했다. [Luna](https://developers.openai.com/api/docs/models/gpt-5.6-luna), [Terra](https://developers.openai.com/api/docs/models/gpt-5.6-terra), [Sol](https://developers.openai.com/api/docs/models/gpt-5.6-sol), [Astra](https://developers.openai.com/api/docs/models/gpt-6-astra).

| 모델 | input | cached input | output | 판정 |
|---|---:|---:|---:|---|
| gpt-5.6-luna | .20 | .02 | 1.20 | VERIFIED, 원문 일치 |
| gpt-5.6-terra | 2 | .20 | 12 | VERIFIED, 원문 일치 |
| gpt-5.6-sol | 4 | .40 | 20 | VERIFIED, 원문 일치 |
| gpt-6-astra | 10 | 1 | 50 | VERIFIED, 원문 일치 |

네 모델의 text/image 입력과 text 출력이 audio 직접 지원을 뜻하지 않는다. LOCAL은 모델명이 아닌 deterministic 실행 경로다. Luna 의도분류/Terra 상황추론/Sol 실시간정보/Astra 복잡계획 분배는 **DESIGN JUDGMENT**이며 한국어 정확도·지연·실제 routing 경제성은 미측정이다.

추가 확인: 272K 초과 context의 입력2배/출력1.5배, cache-write 입력1.25배, Fast 요율을 별도로 계산한다. Sol 프로모션은 **적어도 2026-11-21까지**이며 그날 확정 종료라고 바꾸지 않는다. 대상 regional processing의 **10% 가산**을 원장에 반영해야 한다. [공식 가격표](https://developers.openai.com/api/docs/pricing).

| Voice/tool | 재확인 과금 단위 | 판정 |
|---|---|---|
| mini-transcribe | 추정 $0.003/min; actual token meter와 구별 | VERIFIED |
| realtime-whisper | $0.017/min | VERIFIED |
| mini-TTS | text input $0.60/1M, audio output $12/1M | VERIFIED |
| realtime-2.1 | audio in/cache/out $32/.40/64 per1M; text $4/.40/24 | VERIFIED |
| realtime-mini | audio $10/.30/20 per1M; text $.60/.06/2.40 | VERIFIED |
| GPT-Live | $0.05/min session, 초 단위 청구 + backend/tool 별도 | VERIFIED |
| Web Search | $10/1,000 calls + content token 비용 | VERIFIED |

[음성·tool 가격](https://developers.openai.com/api/docs/pricing), [TTS 모델](https://developers.openai.com/api/docs/models/gpt-4o-mini-tts). Realtime은 임의 분당 변환 금지. 취소/무음/재연결의 사용량은 실제 meter로 집계하고 비용을 0으로 처리하지 않는다.

산술 독립 재계산(텍스트만, input1000/output100, cache 없음):

| 항목 | 재계산 |
|---|---:|
| Luna / Terra / Sol / Astra 1회 | $0.00032 / $0.0032 / $0.006 / $0.015 |
| 하루 Luna20+Terra5+Sol2 | $0.0344 |
| 같은 사용30일 | $1.032 |

JS 수식으로 다시 계산했고 원문과 일치했다. 이는 **총 운전자 원가가 아니다**. 음성·검색·Maps/Navigation·AWS·세금·환율·재시도·long context가 빠진 가상 예다. Codemagic 공시 M2 $.095/min, M4 $.114/min과 무료500분 자격 조건도 원문과 일치한다. [Codemagic pricing](https://codemagic.io/pricing/).

### F18 — Invoice reconciliation을 위한 원장 차원 부족

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: provider_request_id, units, price_version, reconciled_cost와 driver/session/day/month 집계.
- 문제점: 공급자 bill/account/app/SKU/기간·청구행 연결이 없다. 동일 timestamp를 Seoul day로 나눈 집계가 vendor 청구기간과 같다고 할 수 없다. SDK 내부 meter가 불투명하면 driver attribution은 정확값이 아니다.
- 독립 근거: [OpenAI Costs API](https://developers.openai.com/api/reference/resources/admin/subresources/organization/subresources/usage/methods/costs)는 project/api_key/line_item·amount/quantity 등의 집계를 제공하지만 ASRA driver/session을 자동 제공하지 않는다.
- 실제 영향: 내부 event 합과 실제 청구액 차이를 설명하지 못하고 운전자별 단가를 정확값처럼 보고할 위험. 운영 event 30일 삭제는 월말 청구 도착 전에 월초 대사 증거를 지울 수 있다.
- 수정 방법: 아래 원장 차원을 추가하고 비내용(non-content) 대사 증거의 보관기간을 청구확정/분쟁주기에 맞춰 별도 설계한다. 개인정보 최소화·법정 보관 검토와 함께 확정한다.

필요한 원장 차원(DESIGN):

| 영역 | 추가 항목 |
|---|---|
| vendor 소유 | provider account/org/project, 비밀이 아닌 key ID, Kakao app/wallet, environment, SKU/meter, mode |
| meter | original unit, quantity, attempt/response/stream IDs, model snapshot/tier/region, final/partial usage |
| 기간 | event UTC, vendor billing timezone/window, analytics KST day, cross-midnight 배분 규칙 |
| 가격 | effective_from/to, entitlement/free pool, tier/discount/promo/region uplift, currency/FX/VAT/rounding |
| 청구 대사 | invoice ID/line 또는 export batch ID, source fingerprint/version, aggregation key, credit/adjustment |
| 품질 | observed/estimated/allocated/reconciled/unknown, delta/reason/owner, 미귀속 비용 bucket |
| 보관 | reconciliation 완료 상태/분쟁기한, pseudonym 분리·접근통제·삭제정책 |

driver/session/day/month의 **추정·배부 추적은 설계상 가능**하다. vendor에 session 단위 실제 meter가 없으면 정확한 청구 귀속은 **UNVERIFIED**다. 비용만큼 request retry/stream 중단·무료량 소진·credit 지연도 대사해야 한다.

### F19 — Model routing 역할을 공급자 capability로 오인할 위험

- **Severity: MEDIUM / 판정: DESIGN JUDGMENT**
- 기존 주장: 실시간정보는 Sol tier.
- 문제점: 업무 배정 정책이지 Sol만 search 가능한 기능 제한이 아니다. 저렴한 tier+검색이 충분한 경우 불필요하게 비쌀 수 있고 작은 모델의 반복 실패는 더 비쌀 수도 있다.
- 독립 근거: 위 Luna 등 공식 모델 페이지와 web-search 지원 문서의 tool capability.
- 실제 영향: 응답품질/지연을 측정하지 않은 tier 승격이 variable cost와 운전 UX를 악화시킨다.
- 수정 방법: 동일 한국어 업무셋의 성공률·실제 useful latency·tool fan-out·retry 포함 총비용으로 routing을 평가한다. 고가 모델도 local validation을 우회하지 못하며 account별 access/rate limit은 미확인으로 둔다.

## 15. Privacy/legal/store findings

### F20 — 제3자 AI 전송에 대한 Apple 명시적 허락 누락

- **Severity: HIGH / 판정: VERIFIED(정책), UNVERIFIED(ASRA 준수)**
- 기존 주장: 마이크·위치 권한과 공급자 데이터 고지를 검토한다.
- 문제점: OS microphone/location 권한이 제3자 AI 전송에 대한 허락을 대신하지 않는다.
- 독립 근거: [App Review 5.1.2(i)](https://developer.apple.com/app-store/review/guidelines/)는 personal data를 third-party AI에 공유하는 경우 명확한 고지와 명시적 허락을 요구한다. 같은 문서의 2.5.4는 background 사용 목적을 제한한다.
- 실제 영향: 현재 위치·목적지·음성/대화 전송 UX가 심사/프라이버시 gate에서 막힐 수 있다.
- 수정 방법: 주차 중 onboarding에서 데이터 항목·수신자·목적·선택/철회/거절 시 기능을 명시한다. 권한 purpose strings, App Privacy, SDK privacy manifest/signature, 실제 전송을 일치시킨다. 운전 중 긴 동의 화면을 요구하는 흐름으로 해결하지 않는다.

### F21 — 한국 법률 및 공급자 데이터 흐름의 구체화 부족

- **Severity: HIGH / 판정: PARTIALLY VERIFIED / LEGAL REVIEW REQUIRED**
- 기존 주장: 법률 본문 접근 실패로 적용성 미확정; 원음/궤적 OFF, 비용 event30일/월13개월 제안.
- 문제점: ephemeral 처리, SDK 직접 수집, 국외 위탁/재위탁, 위치정보 이용·제공 사실 기록은 저장 OFF만으로 면제되지 않는다.
- 독립 근거: 이번에는 아래 조문 본문을 직접 읽었다. 법 적용 결론이나 법률 자문은 아니다.
- 실제 영향: 출시 전에 사업자 분류/신고·등록 해당성, 계약/동의/처리방침·보존/파기 의무를 충족하지 못할 수 있다.
- 수정 방법: ASRA/Kakao/OpenAI/AWS별 controller/processor/수신자 역할, 항목·목적·국가·기간·보호조치·재위탁·삭제를 data-flow에 기록하고 법률 검토로 닫는다.

| 공식 법령 본문 | 확인된 범위 / 남은 판단 |
|---|---|
| [개인정보보호법 제26조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0026&lsiSeq=283839&urlMode=lsScJoRltInfoR), 시행2026-09-11 | 위탁 문서·목적 제한·보호조치·공개/감독·재위탁 동의 등을 규정. ASRA 계약/공급자 역할 적용은 법률 검토 |
| [제28조의8](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=08&joNo=0028&lsiSeq=283839&urlMode=lsScJoRltInfoR) | 국외 제공/조회·위탁·보관에 적용; 별도 동의 외에도 계약 이행에 필요한 위탁·보관의 공개/통지 등 요건별 근거가 있음. “항상 별도 동의만 가능”으로 단정 금지 |
| [위치정보법 제9조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0009&lsiSeq=277359&urlMode=lsScJoRltInfoR), 시행2025-10-01 | 개인위치정보 대상 위치기반서비스 신고 규정. 등록/신고/특례 해당성은 실제 사업모델·다른 조문/시행령까지 검토 필요 |
| [제16조](https://www.law.go.kr/LSW/lsSideInfoP.do?docCls=jo&joBrNo=00&joNo=0016&lsiSeq=277359&urlMode=lsScJoRltInfoR) | 보호조치 및 위치정보 수집·이용·제공사실 자동 기록·보존을 규정. raw 이동궤적 저장 의무로 임의 확대하거나 비용 event30일 규칙으로 대체 금지 |

### F22 — AI reasoning/캐시의 Kakao 허용 범위 불확실

- **Severity: HIGH / 판정: UNVERIFIED**
- 기존 주장: AI 결합·제3자 전송·저장·캐시를 G0로 남긴다.
- 문제점: 질문이 “AI 결합 가능한가” 정도면 실제 Local POI/주소/좌표/route/ETA를 어느 제공자에 어느 목적으로 넘기는지 답을 받기 어렵다.
- 독립 근거: [Kakao 운영정책](https://developers.kakao.com/terms/ko/site-policies)의 금지사항20은 캐싱 용도/최신성, 30은 제3자 복제·제공 동의 및 비밀유지 수탁자 예외를 다룬다. OpenAI가 이 예외에 자동 해당한다는 증거는 없다. Mobility 별도 계약 적용도 확인해야 한다.
- 실제 영향: ASRA의 “상황에 맞는 목적지 판단”에 필요한 공급자→AI 데이터 경로가 제한될 수 있다.
- 수정 방법: reasoning/embedding/training, transient prompt/log/cache를 구분하여 named recipient와 field list를 보내 허용·금지·계약 조건을 받는다. 현재 문의는 발송하지 않는다.

데이터 최소화 권고(DESIGN): GPS tick은 SDK/local에 두고, AI에는 필요한 후보 ID/비민감 속성을 우선 전달한다. 정확 위치·주소·원음이 필요한 기능은 목적별 최소 전송과 명시적 허락을 적용한다. 모델 prompt와 서버 HTTP/error/crash/APM/backup도 조사 대상이다. OpenAI 학습 미사용은 retention0이 아니고 store:false도 전체 ZDR이 아니다. [OpenAI data controls](https://developers.openai.com/api/docs/guides/your-data).

SDK privacy manifest 존재는 실제 네트워크 수집 전부를 보증하지 않는다. package 안의 location/core 의존성까지 inventory·최종 privacy report·전송 확인을 해야 한다. [Apple third-party SDK 요구](https://developer.apple.com/support/third-party-SDK-requirements/). ASRA가 ATT 대상 tracking을 한다고 현재 단정하지 않으며 실제 데이터 결합 목적에 따라 검토한다.

## 16. Future architecture findings

### F23 — AWS 경계의 실제 timeout과 규모 제한

- **Severity: HIGH / 판정: PARTIALLY VERIFIED**
- 기존 주장: API Gateway+짧은 Lambda+on-demand DynamoDB, Lambda900초 때문에 긴 음성 연결 제외.
- 문제점: API Gateway 종류와 end-to-end timeout이 미정이다. Lambda900초보다 먼저 API 요청이 끝날 수 있다.
- 독립 근거: [HTTP API quotas](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-quotas.html)는 integration timeout30초, [Lambda limits](https://docs.aws.amazon.com/lambda/latest/dg/gettingstarted-limits.html)는 timeout900초·동시성 quota를 설명한다. [API Gateway quotas](https://docs.aws.amazon.com/apigateway/latest/developerguide/limits.html)는 계정/region throttle을 명시한다. HTTP API 수치를 모든 REST API에 일반화하지 않는다.
- 실제 영향: 느린 모델/검색/승격이 gateway timeout과 중복 요청을 만들고 실시간 음성을 Lambda에 잘못 묶을 수 있다.
- 수정 방법: 짧은 control request budget, timeout/cancel propagation, 필요시 async job/state, 직접 provider media 또는 별도 media plane을 명시한다. 리소스 생성 없이 설계만 교정한다.

월 사용자 수만으로 병목 순서를 확정할 수 없다. 설계상 첫 후보는 provider TPM/RPM·동시 stream·Kakao quota, Lambda concurrency, API Gateway account throttle, 비용 reservation의 global hot key, 로그/egress 비용이다. 피크 동시성은 요청률×서비스시간으로 추정하고 task/driver budget과 backpressure를 적용한다. 계정별 현재 quota는 조회하지 않았으며 “서버리스라 수십만 명 자동 수용”은 근거가 없다.

### F24 — Tool 경계는 확장 가능하지만 공급자 교체 경계는 부족

- **Severity: MEDIUM / 판정: DESIGN JUDGMENT**
- 기존 주장: shared backend/contracts + Tool Registry가 미래 mini-app 기반.
- 문제점: tool 확장과 Navigation 공급자 교체는 다른 문제다. SDK route/POI/audio 상태가 계약 밖으로 새면 lock-in이 남는다.
- 독립 근거: §9–10의 플랫폼별 SDK 객체·좌표·delegate 구조는 공급자 고유다. framework 선택만으로 해결되지 않는다는 공학적 판단이다.
- 실제 영향: 가격/정책 변화로 공급자 교체 시 UI·state·confirmation·cost 계층까지 재작성할 수 있다.
- 수정 방법: NavigationProvider/SearchProvider/ETA/AudioGuide capability와 own candidate/route envelope를 버전화한다. 현재 운행 중 다른 SDK로 seamless hot-swap은 약속하지 않고 stopped-session migration/replan/필요한 재동의를 전제로 한다.

Native는 Brain→Tool Registry→Navigation→추후 도구 구조를 막지 않는다. command 권한·version·취소·과금·출처를 공통화하면 된다. UI 두 벌의 인력비는 남는다. Music/Parking/Shopping/Food/Hotel/EV/Vehicle Maintenance/Payment 구현이나 권한 확대는 이번 범위가 아니다. 미래 CarPlay/Android Auto도 native 선택만으로 허용·SDK 지원이 확정되지 않는다.

### Required adversarial questions — 14개 직접 답변

| # | 질문 | 감사 답변 |
|---|---|---|
| 1 | 가장 큰 기술적 실패 전제는? | SDK가 양 OS에서 주행 중 경로 변경과 nav/AI 오디오 arbitration을 충분히 노출한다는 전제. 특히 iOS audio/lifecycle·mutation 원자성 미확인 |
| 2 | Android는 되지만 iOS에서 막힐 기능은? | 잠금/background에서 지속 마이크+SDK TBT+AI playback과 통화/BT 복귀. Android도 PASS 아님 |
| 3 | iOS SDK가 UX에 부족할 가능성은? | 있음. suppression callback은 있으나 session ownership·custom view/voice 권리·live mutation 확인 부족 |
| 4 | UI/voice/AI 결합 제한 시 차별점 손상은? | skin 제한은 조정 여지가 있지만 voice arbitration 또는 POI reasoning 전송 금지는 핵심 경험2·3을 직접 약화. 제품 범위/공급자 재검토 필요 |
| 5 | SDK meter 고빈도이면? | 운행시간·reroute·retry 기반 원가 급증 가능. 단가1원만으로 수익성 판단 불가 |
| 6 | Chained가 너무 느리면? | native urgent command + streaming STT/Realtime/GPT-Live 대화의 hybrid를 같은 validator 아래 비교 |
| 7 | Native2벌이 확장 병목인가? | 가능. 공통 계약은 UI/OS 작업까지 공유하지 않음. feature parity와 인력비 계측 필요 |
| 8 | Flutter/RN 미선택 후회 가능성은? | 있음. UI/tool 기능이 늘거나 공유 shell 인력이 강하면 총비용이 낮을 수 있음. 지금 우위 확정 금지 |
| 9 | vendor lock-in은? | renderer·route semantics·voice·데이터 허용·quota까지 핵심 UX를 통제하므로 높음 |
| 10 | 대체 공급자 경계가 충분한가? | Tool 추상화는 출발점이지만 CRS/capability/POI/route/audio/meter 계약 보강 필요; 운행 중 무중단 교체는 미보장 |
| 11 | 현재 schema에도 위험 경로가 있나? | 있음. valid ref의 CRS 오류, stop 이후 delayed start, reroute와 confirm 경합, restart dedup 유실 |
| 12 | 현재 원장으로 청구대사 가능한가? | 일부 추정 집계 가능. account/SKU/window/invoice행·조정값·SDK 내부meter 없으면 완전 대사 불가 |
| 13 | 월 수십만 명에서 어디가 먼저 깨지나? | 트래픽 없이는 단정 불가. provider 제한·피크 동시성·global budget hotkey·gateway timeout부터 검증 |
| 14 | 안다고 착각하는 것은? | release note=최신 binary, callback=원자성/상업허락, native=최저비용, cloud build=실기기 디버깅, price=drive cost, no storage=법적 면제 |

## 17. Kakao G0 question pack

기존 묶음은 중요한 주제를 다루지만 기술/계약 질문이 섞였고, “AI 결합/음성 교체/과금 가능?”의 Yes/No로는 실행 경계가 정해지지 않는다. UI·overlay·branding 중복은 제어 목록과 필수 표시 규격으로 합치고, 과금은 구체적 이벤트·청구 예로 바꿨다. 신규 항목은 iOS1.12.19/ATS, live mutation 원자성, delegate/audio session 소유권, meter export, 하위 SDK telemetry다.

아래는 **미발송 문의 초안**이다. 담당 조직별 응답을 받고 모든 답에 적용 제품/OS/SDK 버전, 근거 문서·계약 조항, 제한 조건·담당자·답변일을 붙이도록 요청한다. Mobility가 Local/Maps 권한 주체가 아니면 해당 담당자에게 분리 확인한다.

서비스 설명: “ASRA는 Android/iOS 인앱 내비를 유지하며 한국어 음성으로 실제 목적지/경유지를 변경하고 AI와 대화하는 상업 서비스입니다. 모델 출력은 검증된 명령으로만 SDK에 전달합니다.”

### 기술팀

1. **지원 배포 조합:** Android stable Maven 좌표/버전/16KB·target36 지원, iOS stable SPM/Pods 버전·Xcode26+ 지원을 알려주십시오. iOS release1.12.12와 Package1.12.19, Android guide1.12.7과 release1.12.8-hotfix02 불일치 이유와 공식 업데이트 채널은 무엇입니까? Swift shell+Obj-C adapter 지원 경로도 요청합니다.
2. **주행 중 변경:** 목적지/경유지 추가·삭제·재정렬/route-option 변경의 OS별 지원 API·최대 개수·원자성·rollback·적용확인 callback을 제공해 주십시오. 자동 reroute와 동시 변경 시 우선순위, accepted-but-not-applied 판별 및 route 식별자/revision 유무는 무엇입니까?
3. **음성·lifecycle:** 양 OS shouldPlay 억제·전체 guide 교체·ASRA TTS 선점/복귀의 지원 범위를 구분해 주십시오. SDK의 audio focus/AVAudioSession 변경, mic 병행, delegate forwarding, 잠금/통화/HFP/A2DP 전환 후 보장 범위와 샘플은 무엇입니까?
4. **renderer/UI/네트워크:** 기본 KNNaviView 위 ASRA status overlay와 완전 custom navigation UI에서 지원되는 제어를 목록으로 알려주십시오. Maps SDK 별도 필요 여부, 1.12.19 ATS 예외의 실제 endpoint/최소 설정, 오프라인 경로 지속·만료·복구 범위도 요청합니다.

### 사업·과금팀

5. **서비스 허용·계약:** 위 ASRA 유료 AI driving assistant를 현재 약관으로 운영 가능한지, 별도 계약/심사/사업자 자격이 필요한지와 상용 규모 확대 시 조건·SLA·정책/가격 변경 통지 기간을 알려주십시오.
6. **billable request:** 실시간/안전/위치 모드 각각에서 과금이 발생하는 정확한 event와 단위를 설명해 주십시오. 같은 60분 운행에서 start/stop, periodic location, 최초 경로, 자동 off-route reroute, 사용자 waypoint 변경, 실패·timeout·retry, 모드 전환·동시 사용 각각의 건수 계산 예를 요청합니다. “1운행”으로 요약하지 말고 중복 합산 여부도 표시해 주십시오.
7. **quota/대사:** 무료/유료량의 account/app/OS/mode 합산 범위·시간대, 초과차단/자동유료전환·구간할인·VAT·상한·운행 중 quota소진 동작을 알려주십시오. SDK meter와 invoice를 맞출 request/session ID 또는 export/API, 집계지연·오류정정·credit 정책을 제공할 수 있습니까?
8. **표시·브랜딩:** logo/attribution/안전표시의 최소 크기·위치·가림 금지 규격을 요청합니다. overlay/custom UI/색상 변경/SDK 음성 완전 대체 각각 허용·금지·사전승인 조건을 명시해 주십시오.

### 법무·개인정보팀

9. **AI 전달:** Local place ID/이름/주소/좌표/route/ETA를 OpenAI API로 보내 일회성 목적지 reasoning에 사용하는 것이 허용됩니까? 각 필드별 허용·금지·계약 조건을 알려주십시오. transient inference, embedding, training, provider abuse retention을 구분하고 비밀유지 수탁자 예외 적용 여부를 확인해 주십시오.
10. **캐시·재사용:** 위 데이터의 device/server/AI prompt cache·오류로그별 허용 목적, 최대 보관시간, 갱신·삭제·재사용·제3자 제공 조건을 요청합니다. Kakao Maps/Local과 Mobility에 적용되는 서로 다른 조항을 명시해 주십시오.
11. **SDK 직접 수집:** Navigation/Location/Core 및 하위 SDK가 수집·전송하는 위치/기기/식별자/진단정보, 목적·법적 역할·수신자/재수탁자·처리 국가·기간·삭제/거부 방법과 필수 수집 항목을 제공해 주십시오. privacy manifest와 실제 전송의 차이도 확인 부탁드립니다.
12. **운영 의무:** ASRA와 Kakao의 위치정보·개인정보 책임 분담, 사용자 동의/고지 필수 문구, 이용·제공사실 기록·보존, 해외처리·사고 통지·계약 종료 후 삭제를 위한 계약자료를 요청합니다.

서면 답변만으로 실기기 PASS를 대체하지 않는다. vendor가 모든 항목에 단순 “지원”만 답하면 버전·시나리오·청구 예·근거를 다시 요청해야 한다. 이번 감사는 연락 발송 권한을 행사하지 않았다.

## 18. Required corrections before Phase0 PASS

원본을 이번 commit에서 고치지 않는다. 아래는 후속 교정 작업 목록이다. 실제 build/device를 요구하는 항목은 현재 금지사항을 우회해 실행하지 않는다.

| 우선 | 교정/해소 대상 | 완료 증거 | 수정할 문서 |
|---|---|---|---|
| 1 | F03–05 배포·toolchain | manifest pin + vendor-supported 조합, Android artifact 미확정 명시 | FEASIBILITY, ADR, TEST_STATUS |
| 2 | F01–02/F15 좌표·mutation | CRS 계약, epoch/confirmation/idempotency 상태기계, 실패/불명확 결과 정책, 원자성 vendor 답변 | ADR, FEASIBILITY |
| 3 | F06–07 framework/iOS 선택 | Native 후보와 다른 구조를 공정 비교한 재결정 또는 제한적 비교 실험계획·판정 기준; 미검증 우위 제거 | ADR, DECISIONS |
| 4 | F08/F11–14 iOS/voice | ATS 최소 범위, SDK audio ownership, chained/hybrid 비교·취소/BT/잠금 시나리오와 gating | ADR, FEASIBILITY, TEST_STATUS |
| 5 | F16–19 비용 | billable event/entitlement 서면 근거, 공개 요금 보완, invoice dimension·보관·단위 정책 | FEASIBILITY, COST_LEDGER |
| 6 | F20–22 법률/계약 | 제3자AI 허락 UX 요구, 데이터 흐름·수신자/국가/기간, G0 답변, 법률 검토 계획/외부 데이터 gate | FEASIBILITY, ADR |
| 7 | F23–24 AWS/provider | gateway 종류/timeout·비동기/미디어 경계, 공급자 capability/version 계약 | ADR |
| 8 | G1 실행/결론 | 요청 모델·effort 확인 가능한 감사 실행 증거 및 지적사항 처리표 | AUDIT 후속 기록, HANDOFF, TEST_STATUS |

Phase0 PASS 재검토 전 문서상 HIGH 항목을 단순 “나중에 테스트”로만 닫지 않는다. 상업적 AI/voice 사용, billable meter, iOS 지원·음성 제어·ATS 전제는 서면/배포 근거가 필요하다. Native 또는 voice 선택을 좌우하는 실증이 꼭 필요하다면 **별도 범위가 승인된 제한적 feasibility 검증**을 먼저 계획하고, 현재 code 금지를 유지한 채 HOLD한다. 감사 자체가 Phase1 또는 prototype 구현 승인이 아니다.

실제 주행/락스크린 장시간/청구 대사는 후속 phase에서 수행할 수 있으나, 해당 검증을 통과하기 전 제품 기능·출시·유료운영 PASS를 선언할 수 없다는 실패 기준·책임·시점을 Phase0 문서에 명시해야 한다. 법률 해당성은 외부 사용자 데이터 수집 전에 별도 승인 근거로 닫는다.

## 19. Items safe to defer to later phases

다음은 “확인됨”이 아니라 **명시적 gate 아래 연기 가능한 작업**이다.

| 항목 | 연기 가능한 범위 / 제한 |
|---|---|
| 실제 SDK compile/device/운전 시험 | 현재 금지 유지. 지원 조합·시험계획을 먼저 확정하고 이후 승인된 단계에서 수행; ASRA parity PASS 선행 주장 금지 |
| 실청구·원장 대사 | meter·schema·예산 정책은 지금 교정, 실제 유료 사용 대사는 운영 전 |
| 최종 retention 숫자 | 데이터 분류·법정 의무·청구주기 결정 후 확정; 임시30일을 모든 기록에 적용 금지 |
| 자동화 CI·서명·AWS 구현 | architecture 문서·권한 준비와 분리, Phase1 이상 별도 지시 전 생성 금지 |
| UI cosmetic polish | 필수 attribution·운전 중 무조작 원칙을 훼손하지 않는 범위 |
| CarPlay/Android Auto·음악·결제 등 | V1 제외 유지. tool 권한/계약 경계만 설계 |
| multi-region·고규모 tuning | 피크 모델·provider quota·backpressure·예산 경계는 먼저 정의, 실제 최적화는 부하 증거 후 |

## 20. Final gate recommendation

**AUDIT HOLD**를 권고한다.

- AUDIT CLEAR가 아닌 이유: G0 외에도 최신 SDK 배포, 좌표/경합 안전, iOS audio/ATS, framework·voice 선택 근거, invoice·AI/privacy 공백이 있다.
- CLEAR WITH CORRECTIONS만으로 부족한 이유: 일부는 문장 수정으로 닫을 수 없고 vendor 지원·계약·meter 증거 및 선택을 좌우할 검증이 필요하다.
- REJECT까지는 아닌 이유: 양 플랫폼 인앱 SDK·음성 억제·공통 structured action 경계가 존재하며 Native 후보를 폐기할 반증은 확보되지 않았다.
- Native: **조건부 후보 유지 가능 / 최저 위험 확정 불가**. Swift shell+Obj-C adapter는 합리적 후보. Flutter/RN native critical loop 대안과 hybrid voice를 공정하게 재검토한다.
- G0: OPEN. 새 질문 초안만 작성했고 발송하지 않았다.
- G1: 근거 재조사·반대검증 문서는 작성됨. **요청된 GPT-6 Astra High 실행 attestation은 UNVERIFIED**, 지적사항도 미해소다. 특정 모델 독립 감사 완료/PASS로 표시하지 않는다.
- Phase0: HOLD. Phase1: NOT STARTED.

검증 기록: 공식 본문 재열람, 공개 package manifest/commit 확인, 14개 반대질문, 24개 finding의 주장/근거/영향/교정 대조, 가격 산술 재계산을 수행했다. runtime·SDK binary·법률 승인·실청구 검증은 수행하지 않았다. 출처는 각 주장 옆의 공식 링크다. 열람일은 모두2026-09-19이며 dynamic 문서는 이후 변할 수 있다. 검색의 무관 결과와 블로그 추측은 핵심 근거에서 제외했다.

접근 한계: Android Maven metadata 취득 실패/403, 일부 최신 Apple JS/DocC 문서 본문 취득 실패. Apple archive는 개념 근거로만 사용했다. 한국 법률은 이번 감사에서 위 특정 조문 본문을 확보했지만 전체 적용 검토·시행령 검토 완료는 아니다. 실제 SDK callback 순서·계정 quota·서명·기기·D:\ASRA 상태는 미확인이다.

게시 검증 기준: main parent가 감사 대상 HEAD인지 재확인하고 non-force fast-forward로 문서3개만 반영한다. 이후 main HEAD, diff, 원본 blob 보존, 작성3개 본문 readback을 확인한다. 로컬 clean/dirty는 보고하지 않는다.

**NEXT EXACT TASK:** 이 감사의 F01–F24를 기준으로 Phase0 원본 보고서·ADR 및 관련 결정/비용 문서를 교정하고, 미해소 증거와 gate를 추적하는 **문서 교정 작업 하나**를 수행한다. 앱 구현·prototype·문의 발송은 이 다음 작업에 자동 포함되지 않는다.

STOP — 이 감사에서 Phase1로 진행하지 않는다.
