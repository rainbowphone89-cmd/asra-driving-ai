# ASRA V1 — Phase 0 Architecture Decision

Date: 2026-09-19
ADR: P0-001
Status: SELECTED AT DESIGN LEVEL / CONDITIONAL FREEZE / IMPLEMENTATION NOT AUTHORIZED
Baseline: 4b0dd1955b52c407d8900944bc9271b46e83c231
Evidence and open blockers: [Feasibility report](PHASE_0_FEASIBILITY_REPORT.md)

## 결정

Native Android + Native iOS + shared backend/core contracts를 선택한다.

- Android: Kotlin native application, SDK native View lifecycle.
- iOS: native UIKit application boundary with Objective-C Navigation SDK adapter. 앱 상위 Swift 사용 여부는 adapter compile 증거 후 확정; Swift-only SDK 통합을 보증하지 않는다.
- 공통 core: 서버의 domain policies/model routing/provider adapters + 버전형 Action/Result 계약과 공통 시나리오 자료. 공통 모바일 바이너리/KMP/C++ 엔진은 선택하지 않았다.
- Navigation 공급자: Kakao Mobility in-app SDK. 기본 KNNaviView + 필요한 최소 ASRA status overlay를 첫 통합 후보로 둔다. with UI가 필수 조작을 API로 제공하지 않으면 동일 공급자의 모듈형으로 재검토. 브랜드/안전표시를 숨기기 위해 private view hierarchy를 수정하지 않는다.
- Voice: 단계형 STT → text model router → 검증된 action/result → TTS를 기본으로 한다. Realtime/GPT-Live는 대안 평가 대상이며 V1 필수 서비스로 중복 추가하지 않는다.
- AWS: 별도 ASRA HTTPS/serverless control plane, 원격 AI가 로컬 TBT/audio의 실시간 제어 루프를 소유하지 않는다.

이는 이번 공개 문서 조사에 따른 선택이지 3개 구조를 실제 빌드해 벤치마크한 결과가 아니다. Phase0 문서 산출은 완료하되, 상업/과금 해석 및 독립 감사가 닫힐 때까지 gate는 HOLD다. Phase1은 시작하지 않는다.

## 왜 Native인가

ASRA V1의 화면은 최소화되지만 GPS, native navigation renderer, 안내 상태, 마이크, 앱 background, audio interruptions는 제품 중심이다. Kakao 공식 구현 경계는 Android Kotlin과 iOS Objective-C이며 양쪽 모두 nav voice 시작/종료와 경로 상태 callbacks를 노출한다. 네이티브 선택은 이 필수 OS 작업 위에 또 하나의 UI/runtime bridge를 추가하지 않는다.

근거: [Android 시작](https://developers.kakaomobility.com/guide/android-ui/start.html), [iOS 시작](https://developers.kakaomobility.com/guide/ios-ui/start.html), [Android 주행](https://developers.kakaomobility.com/guide/android-ui/driving.html), [iOS 주행](https://developers.kakaomobility.com/guide/ios-ui/driving.html).

| 대안 | 장점 | 이번에 선택하지 않은 이유 |
|---|---|---|
| Flutter + Native Bridge | 공통 Dart UI와 typed channel 계약 | native view·OS 오디오·background 제어는 여전히2벌. view 합성/상태/스레드 경계가 추가됨. native-heavy V1에서 공유 UI 효용보다 통합 위험을 우선 |
| React Native + Native Bridge | 공통 TS UI, TurboModule/Fabric 확장 | Codegen·native component·JS/native lifecycle 유지가 추가됨. 기존 RN 자산이 없고 내비/오디오를 JS 실행 상태와 결합하지 않으려 함 |
| Native + backend/contracts | 공급자 SDK/OS 경계 직접 통제 | 선택. 단, UI2벌·상태 구현2벌·iOS cloud 디버깅 비용을 감수해야 함 |

근거: [Flutter channels](https://docs.flutter.dev/platform-integration/platform-channels), [Flutter platform views](https://docs.flutter.dev/platform-integration/android/platform-views), [RN modules](https://reactnative.dev/docs/turbo-native-modules-introduction), [RN components](https://reactnative.dev/docs/fabric-native-components-introduction). 'Flutter/RN 불가능'이라는 판단이 아니다. 두 native 구현을 줄일 검증된 공급자 bridge가 생기거나 비내비 UI 비중이 커지면 새 ADR로 재평가한다.

## V1 세 경험을 충족하는 경계

| 사용자 경험 | 책임 흐름 | 성공 기준 (후속 단계 시험) |
|---|---|---|
| 한국어 → 실제 내비 | STT → intent/slots → resolved candidate → validation → device NavigationTool | 목적지/경유지 변경이 SDK event로 확인되고 완료 사실만 음성으로 알림 |
| 상황 → 목적지 판단 | 조건 파악 → 실제 장소검색 → ETA/도달가능성 → 선택/확인 → NavigationTool | 존재하는 후보를 근거로 선택; 불충분하면 질문; 가짜 좌표·유가 금지 |
| 내비 유지 + AI/현재정보 | 로컬 TBT 독립 운행; 서버 대화/검색; 로컬 audio arbitration | AI 실패·지연·중단 중에도 현재 내비 유지; TBT가 AI 음성을 선점 |

Navigation은 등록된 Tool 중 첫 번째다. 추후 mini-app/tool 확장을 위해 typed tool registry 경계만 둔다. Phone/SMS/음악/결제/예약/CarPlay/Android Auto 등을 지금 추가하지 않는다.

## Structured Action 계약 (문서 설계; 코드 아님)

Natural Language → Structured Action Schema → Validation / Safety → Tool Execution.

Action 필드:

| 필드 | 목적 |
|---|---|
| schema_version | 클라이언트/서버 호환성 |
| action_id, request_id, session_id | 추적과 idempotency |
| kind | search_place, compare_eta, start_navigation, add_waypoint, remove_waypoint, change_route_options, stop_navigation, query_navigation_state, answer_information |
| candidate_ref / route_ref | 공급자가 반환한 검증된 객체 참조. LLM이 만든 좌표는 실행 입력 아님 |
| parameters | 종류별 허용 필드·단위·enum; 알 수 없는 필드 거부 |
| expected_route_revision | 재탐색·다른 명령 후 오래된 결과 차단 |
| issued_at / expires_at | 늦게 도착한 결과 폐기 |
| confirmation_state | 사용자 발화/확인에 연결된 승인; 모델이 스스로 승인할 수 없음 |
| evidence_refs | 장소/ETA/현재정보의 출처·조회시각 |

Validation:
1. JSON shape/types/enums/필수 slots 검증. 거절/불완전 응답도 정상 처리.
2. 서버 인증·세션 소유·tool allowlist·비용 budget 검증.
3. 목적지 후보가 이번 session에서 받은 실제 응답인지 확인.
4. 위치 정확도/시각·후보 만료·route_revision·waypoint capability 검사.
5. 모호한 동명 장소, 추론한 목적지, 기존 경로의 중요한 변경은 짧은 음성 확인. 운전 중 긴 선택 UI 금지.
6. device가 실행 직전에 재검증하고 navigation mutation을 직렬화.
7. SDK 결과 event로 applied/failed/rejected/needs_confirmation/expired를 반환. 접수(accepted)를 성공(applied)이라고 발화하지 않음.

strict schema는 문법 경계일 뿐 안전·장소 사실성을 대체하지 않는다. 최신정보/웹/장소 설명은 비신뢰 데이터로 취급하며 그 안의 지시문이 tool 권한을 바꾸지 못한다. 앱 밖 임의 URL·코드·shell을 실행하는 tool은 V1에 없다.

### Race / retry / failure

- 장치별 route_revision을 native NavigationTool이 소유. 네트워크가 다시 연결돼도 만료된 route action을 자동 재실행하지 않음.
- 중복 action_id는 이전 결과 반환. API read retry와 route-changing action retry를 분리.
- 신규 경로 계산 실패 시 기존 활성 경로 유지. 기존 경로를 먼저 종료하지 않음.
- 비용 reservation과 provider actual usage를 분리해 중단/timeout/retry 비용도 기록.
- 서버/AI 장애 시 현재 내비는 SDK 능력 범위에서 계속 동작, 추가 상황검색은 실패를 명확히 안내.
- SDK도 동작 불가하면 안전한 상태를 알리고 마지막 화면을 최신 경로처럼 속이지 않음.

## Audio coordinator

Native 계층에 단일 coordinator를 두고 SDK 안내 callbacks·OS focus/session·AI player/mic을 통합한다.

정책: safety/urgent navigation > TBT > direct user command > AI conversation > optional proactive.

내비 음성 시작 → 로컬 AI playback queue 중단/flush → 진행 중 생성은 취소 요청 → 실제 들은 구간까지 대화상태 정합성 유지 → 내비 음성 종료 → stale 검증 후 짧은 답변 재개. cancel이 이미 발생한 API 요금을 취소한다고 가정하지 않는다.

Chained에서도 barge-in/VAD·echo 차단은 구현해야 한다. 음성 수집은 사전 동의된 활성 주행 세션 안에서 수행하며 OS 종료 후 상시 깨우기는 구현하지 않는다. 목표 반응시간은 후속 실기기 기준을 정하고 실측할 때 확정; 이번에 지연 숫자를 성능 사실로 보고하지 않는다.

## 비용·보안·데이터 경계

사용량 원장과 모델 ID/price version, driver/session/day/month 집계 규약은 feasibility report 9절을 따른다. 가격 미확인 공급자 비용은 unknown으로 남긴다. 로컬 deterministic 안전 검증을 API 성공/예산에 의존시키지 않는다.

원음/정밀 이동경로의 ASRA 영구 보관 기본 OFF. native app key는 패키지/서명/번들 제한으로 보호하고, REST/OpenAI/서명 private key는 앱·GitHub 문서에 넣지 않는다. Kakao SDK의 직접 수집은 ASRA 자체 저장정책과 별도로 확인한다.

## 승인 / 보류 / 재검토 기준

| 항목 | 결정 |
|---|---|
| native 방식 및 안전 경계 | 설계 선택 |
| ASRA-specific 상업조건/브랜딩/과금단위 | G0 OPEN; 서면 확인 필요 |
| 독립 Astra High 감사 | G1 NOT RUN; 자기검토로 대체 완료 표시 금지 |
| Windows/Android, Apple/Codemagic 계정 | 접근·환경 확인 필요 |
| 실제 SDK binaries/build/GPS/audio parity | NOT RUN; 후속 단계 검증 조건 |
| Phase1 | NOT STARTED / NO-GO until Phase0 gate review and user instruction |

MASTER/PHASE PLAN의 확정 scope와 bootstrap 파일은 변경하지 않는다. GitHub 문서가 갱신되어도 D:\ASRA가 자동 pull되었다고 간주하지 않는다. 이 commit을 포함하는 로컬 clean 상태를 후속 read-only 점검으로 확인해야 한다.

NEXT EXACT TASK: 카카오모빌리티의 ASRA 상업 조건·브랜딩/음성/UI 제어 범위·SDK 과금 정의를 서면 확인하고 G0 증거를 기록한다. 이번에는 연락을 발송하지 않았다.
