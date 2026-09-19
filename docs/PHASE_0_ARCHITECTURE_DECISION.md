# ASRA V1 — Phase 0 Architecture Decision

Date: 2026-09-19  
ADR: P0-001 revision 2 — audit correction  
Status: **PHASE 0 DOCUMENTATION CORRECTED / GATE HOLD**  
Architecture: **PREFERRED CANDIDATE / NOT YET EMPIRICALLY PROVEN LOWEST-RISK**  
Correction baseline: d56e2c9e54feb366217d9fff1ad133f9d078bfd2

[원본 감사](PHASE_0_ASTRA_HIGH_AUDIT.md)는 보존한다. [교정 추적표](PHASE_0_AUDIT_CORRECTIONS.md)의 F01–F24가 변경 이유·남은 증거를 관리한다. 코드·prototype·프로젝트·CI·AWS 생성이나 Phase1 시작을 승인하는 문서가 아니다.

## 1. 현재 후보와 제품 경계

Native Android + Native iOS + shared backend/contracts를 **유력 후보로 유지**한다. Android Kotlin, iOS **Swift app shell + thin Objective-C Kakao Navigation adapter**가 후보다. iOS SDK native view 경계와 shell UI 기술은 분리한다. UIKit-only/Objective-C-only를 요구하지 않으며 SwiftUI shell도 열어둔다. framework module import, header/bridging header, asset/privacy bundle, device slice와 실제 compile은 NOT RUN이다.

| 계층 | V1 공급자/책임 | 경계 |
|---|---|---|
| Primary Navigation | **Kakao Mobility 카카오내비 길찾기 SDK(내장형)**: 앱 내부 지도/navigation renderer, vehicle navigation, TBT, active session, route guidance, rerouting/off-route, waypoint mutation, voice callbacks, safety mode, location/navigation state | 역할 지정이며 모든 live mutation·동작 parity 검증 완료 아님 |
| Route/ETA data | Kakao Navi REST / Mobility Routing APIs: 자동차·다중경유·다중목적지, 후보 ETA·경로 비교 | 실제 TBT runtime 아님 |
| Place/address/coordinate | Kakao Maps REST Local API: 키워드/카테고리/주소·주소↔좌표·좌표계 변환 | 실제 검색 결과도 SDK 입력으로 직접 통과 금지 |
| 일반 지도 SDK | Kakao Maps Android/iOS mobile SDK | **기본 필수 dependency 아님**. Mobility rendering으로 충족하면 중복 탑재하지 않음 |
| 앱투앱 | Kakao Navi Kakao SDK | 외부 앱 실행이며 V1 핵심 Navigation Tool 아님 |

기본 view 후보는 embedded SDK의 KNNaviView + 최소 ASRA status overlay다. 부족한 제어는 동일 공급자 모듈형의 공식 API로 재검토한다. private view hierarchy 변경·branding 은폐는 하지 않는다. 별도 일반 지도 요구가 생길 때만 Maps mobile SDK의 lifecycle/중복 rendering·location/key/quota/billing/privacy/branding을 따로 검증한다. [Mobility SDK](https://developers.kakaomobility.com/product/navisdk.html), [Android driving](https://developers.kakaomobility.com/guide/android-ui/driving.html), [iOS driving](https://developers.kakaomobility.com/guide/ios-ui/driving.html).

## 2. 세 구조의 비교와 선택 gate — F06/F07

V1의 navigation/audio/location/lifecycle가 native 중심이고 화면은 최소라는 점 때문에 Native가 선호된다. 그러나 다음 반례를 인정한다: Flutter/RN에서도 **SDK·GPS·audio coordinator·critical navigation loop를 모두 native에 두고 shared shell만 공유**할 수 있다. 따라서 JS/Dart 지연을 TBT 필수 지연으로 가정해 배제하지 않는다.

| 항목 | Flutter + native bridge | React Native + native bridge | Native 두 앱 |
|---|---|---|---|
| SDK view/lifecycle | PlatformView 합성·lifecycle 추가 | Fabric component·Codegen 추가 | native view 직접 통합 |
| background/GPS/mic/BT/focus | 양 OS native 구현 | 양 OS native 구현 | 양 OS 구현 |
| audio 선점/critical loop | native에 유지 가능 | native에 유지 가능 | native 직접 소유 |
| 상태/관측 | Dart↔native command/result 상관관계 | JS↔native command/result 상관관계 | 양 OS 계약·관측 동일화 |
| crash isolation | native SDK crash 격리 보장 없음 | 동일 | Native 자체도 process 격리 아님 |
| CI/디버깅 | 양 OS toolchain + Flutter | 양 OS toolchain + RN | 양 OS toolchain; 층은 적지만 두 앱 |
| feature parity/인력 | shell/UI 공유 이득, native 역량 필요 | shell/UI 공유 이득, native 역량 필요 | UI·상태·회귀2벌 및 iOS cloud 반복비 |
| 미래 tool/차량 플랫폼 | tool 확장 가능, 차량 플랫폼 별도 native·승인 | 동일 | tool 확장 가능, 승인 자동 보장 아님 |

근거: [Flutter channels](https://docs.flutter.dev/platform-integration/platform-channels), [Flutter views](https://docs.flutter.dev/platform-integration/android/platform-views), [RN modules](https://reactnative.dev/docs/turbo-native-modules-introduction), [RN components](https://reactnative.dev/docs/fabric-native-components-introduction). 모든 난이도 평가는 DESIGN이다.

**Phase1 시작 전 architecture comparison gate:** 인력/공유 UI 비중, SDK view lifecycle, callback ordering, native 선점, p50/p95 useful response·applied·audio preemption, crash 추적, CI 재현, 같은 변경의 두 OS 작업량을 비교한다. 문서 근거로 선택 가능한 부분과 실증이 필요한 부분을 구분하여 재결정한다. 부족하면 별도 승인된 limited architecture spike를 계획하되 이번에는 만들지 않는다. 3개 완전 앱 비교는 필요하지 않다. F06은 OPEN — ARCHITECTURE COMPARISON REQUIRED다.

## 3. Canonical Location 계약 — F01

Local 결과를 KNPOI에 바로 넣지 않는다. ASRA-owned Location은 다음 필드를 가진다는 **설계 계약**이다.

| 필드 | 규칙 |
|---|---|
| schema_version, location_id | 버전/ASRA 참조; 공급자 객체와 분리 |
| x, y, coordinate_system | 원래 좌표계와 유한값을 유지; CRS 미상은 실행 거부 |
| axis_order, unit, precision | 축 순서·degree/검증된 투영 단위·원본 정밀도; 소수점 자릿수와 GPS accuracy 구분 |
| source_provider, source_object_id | 실제 응답 provenance; 공급자 ID 없으면 null+이유, ID를 모델이 만들지 않음 |
| resolved_at, expires_at | 조회시각·유효기간 정책 |
| accuracy, sampled_at | device 위치의 불확실성·측정시각 |
| access_point_kind, evidence_refs | 입구/차량 접근점과 근거; 건물중심=차량 진입점이라고 가정 금지 |
| transform_contract_version | 원본/목표 CRS, 축/단위, 검증된 변환방법·오차 기록; 미검증이면 unset |

[Local transcoord](https://developers.kakao.com/docs/ko/local/dev-guide)는 WGS84/WCONGNAMUL/CONGNAMUL/WTM/TM/KTM/UTM/BESSEL/WKTM/WUTM을 열거한다. **KATEC이라는 enum은 열거하지 않는다.** SDK guide의 KATEC을 KTM/WTM 등과 같다고 임의 매핑하지 않는다. Local WGS84 x=longitude/y=latitude를 SDK integer로 casting하는 것은 금지한다.

상태: **OPEN — VENDOR EVIDENCE REQUIRED**. 세부 blocker: **OPEN — COORDINATE CONVERSION CONTRACT VERIFICATION REQUIRED**. 정확 대응·SDK 변환 utility/공식 경로를 확인한 후, **Phase1 전에 known-point round-trip 검증**을 통과해야 한다. 여러 지역·축 반전·음수/경계·정밀도·입구 fixture에서 양방향 오차 기준을 정의하고 독립 기준점과 대조한다. 왕복만 일치해도 같은 잘못된 변환 두 개일 수 있으므로 실제 지도 위치도 확인한다. 테스트 코드/인증 호출은 이번에 실행하지 않는다.

## 4. Structured Action 및 Navigation Mutation State Machine — F02/F15

Natural Language → Structured Action Schema → Validation/Safety → Tool Execution을 유지한다. remote model은 action을 제안하며 권한·확인·최신 상태를 발급하지 못한다.

| 필드 | 설계 의미 |
|---|---|
| schema_version, validator_version | 계약/정책 호환성 |
| actor_ref, device_ref, navigation_session_id | 인증·소유 범위 |
| navigation_epoch, expected_epoch | start/stop/restart/process-death의 세대 경계; 영속 또는 충돌 불가 세대 식별 |
| route_revision, expected_route_revision | 앱이 관측한 경로/경유지/설정 버전; SDK CAS가 아님 |
| mutation_id, action_id, idempotency_key | logical 변경/제안/재전송 식별; payload hash 바인딩 |
| command_seq, user_turn_id, supersedes | 사용자 최신 의도 순서와 취소 범위 |
| issued_at, expires_at | 늦은 응답·재접속 만료 검사; local timeout은 monotonic 시간 기준 |
| confirmation_revision, confirmation_token | 확인 대상 epoch/revision/payload hash/expiry와 바인딩; 모델 자체 승인 금지 |
| candidate_ref, route_ref, waypoint_ids/set_version | 실제 세션 후보·stable waypoint ID; stale index 변경 금지 |
| route_config_hash, capability_version | 차량/회피 옵션과 공급자 지원 범위 |
| provider_operation_id | 공급자가 제공하는 경우만 사용; 없으면 null+correlation limitation |
| result_state, observed_state_ref | 접수와 실제 적용·실패·불명확을 구별 |

허용 kind는 장소검색/ETA비교/내비 시작·정지/목적지 변경/경유지 추가·삭제·재정렬/route-option 변경/상태조회/정보응답으로 제한한다. unsupported capability는 거절한다. 공급자 API가 문서에 있더라도 주행 중 사용의 원자성·최대 개수·순서는 별도 검증한다.

### 상태 정의와 전이

| 상태 | 의미 / 허용 다음 동작 |
|---|---|
| PENDING | 검증·확인·dispatch 대기. 권한/CRS/후보 TTL/위치/epoch/revision/budget 검증 후만 dispatch |
| ACCEPTED | SDK 접수 증거만 있음. APPLIED/FAILED/OUTCOME_UNKNOWN으로 판정; 성공 발화 금지 |
| APPLIED | 목표 destination/vias/options 또는 stopped-state가 현재 SDK 관측과 일치함. 단순 callback 도착만으로 판단 금지 |
| REJECTED | validation/capability/확인 실패 또는 명확한 SDK 거절 |
| FAILED | 명확한 실패 + 실제 잔여 상태 관측. 상태 불명은 FAILED로 숨기지 않음 |
| EXPIRED | dispatch 전 만료. dispatch 후 timeout은 OUTCOME_UNKNOWN |
| SUPERSEDED | 최신 사용자 의도로 논리 취소/대체. 이미 실행된 SDK side-effect 제거 보증 아님 |
| OUTCOME_UNKNOWN | 적용 여부 불명확. read/reconciliation만 수행하고 mutation 자동 재시도 금지 |

일반 전이: PENDING→ACCEPTED→APPLIED. 공급자 결과가 접수 단계를 생략하면 검증된 적용 증거로 PENDING→APPLIED 가능. PENDING→REJECTED/EXPIRED/SUPERSEDED, ACCEPTED→FAILED/OUTCOME_UNKNOWN/SUPERSEDED도 가능하다. 동일 key+동일 hash는 기존 결과/진행상태를 반환하고, 같은 key+다른 hash는 REJECTED다. unresolved 작업의 dedup 레코드는 만료시간이 지났다는 이유만으로 삭제하지 않는다.

### 경합·실패 규칙

| 상황 | 반드시 적용할 동작 |
|---|---|
| SDK automatic reroute | SDK event와 app command를 같은 native ordering 경계에 기록, route_revision/미확정 확인 무효화. mutex로 SDK 내부 작업까지 멈춘다고 가정 금지 |
| 목적지/경유지/option 변경 | dispatch 직전 epoch/revision/차량설정/위치 재검증; stable IDs 사용. UI index로 삭제 금지 |
| stop→start | stop 의도 수락 시 세대를 전진시켜 pending 계산/AI 결과를 무효화. stop의 SDK 적용은 별도 확인. 새 start는 새 epoch와 명시적 사용자 의도 필요 |
| late callback/delayed AI | 이전 세대 결과로 현재 완료 발화·mutation 금지. 공급자 식별 없는 callback은 추측 연결하지 않고 상태 대사 |
| 확인 후 route 변경 | confirmation_revision/hash 불일치이면 재확인 또는 거절; 이전 “네” 재사용 금지 |
| retry/duplicate | read retry와 mutation 분리. ACCEPTED/UNKNOWN mutation 맹목 재전송 금지 |
| offline/reconnect | TTL·세대·현재 위치 재검증, 오래된 outbox 자동 replay 금지 |
| app restart/process death | 새 epoch, bounded durable dedup와 SDK 관측 상태 복원. pending command 자동 재실행 금지 |
| SDK accepted but not applied | postcondition timeout이면 OUTCOME_UNKNOWN. 실제 state로 해결 전 성공 발화 금지 |
| superseded 작업의 늦은 실제 적용 | 무시만 하지 말고 SDK 상태 재조정 필요. 이후 명령도 재검증; 실제 stop/start 실패를 감추지 않음 |

**atomic swap/rollback은 미확인**이다. 신규 계산 실패 시 기존 경로를 보존하려는 요구는 유지하되 무조건 보장하지 않는다. 기존 내비를 불필요하게 먼저 종료하지 않고, 공급자 prepare/commit 능력을 검증한다. 재탐색/부분 변경 뒤 현재 경로를 확인할 수 없으면 degraded 상태를 짧게 알리고 마지막 화면을 유효 안내처럼 표시하지 않는다. F02는 vendor 증거, F15는 device 경합/restart 테스트가 OPEN이다.

## 5. Native Audio Coordinator와 voice 후보 — F09–F14

한 native coordinator가 SDK delegate fan-out, OS focus/session, mic, AI player의 정책을 소유한다. **SDK가 자체적으로 audio session/focus를 변경하는 정확한 방식은 미확인**이다. KNNaviView에 필요한 callback forwarding을 유지하며 delegate 교체로 UI 갱신을 끊지 않는다.

정책: safety/urgent nav > TBT > direct command > AI conversation > optional proactive. 이는 ASRA 내부 우선순위이며 전화/OS interruption을 이길 보증이 아니다.

내비 안내 시작 시 audio_generation/utterance_id를 올리고 AI queue를 즉시 local flush, 생성 cancel 요청, 실제 재생 offset까지 대화상태를 조정한다. 오래된 chunk는 재생하지 않는다. 중첩 안내·종료 callback 누락·timeout·OS interruption을 분리하고, 최신 session/epoch/답변인 경우만 복귀한다. 서버 VAD가 local nav 선점을 자동 인지한다고 가정하지 않는다. mic 전체 mute가 사용자 stop/정정을 잃는지 echo 정책과 함께 검증한다.

| 후보 | 현재 판단 |
|---|---|
| Chained STT/text/validator/TTS | **BASELINE CANDIDATE**, 최종 고정 아님; 관측 쉬움/단계 지연 누적 |
| Realtime S2S | 동일 validator/tool 경계 아래 latency/barge-in 비교 |
| GPT-Live frontend + reasoning backend | session 비용·상태 동기화까지 비교 |
| Hybrid | streaming STT 또는 Realtime conversation + structured reasoning/action backend + local deterministic navigation safety |

모든 후보에서 remote AI는 실시간 TBT safety loop를 소유하지 않는다. 내비 음성 선점은 device native 계층이며 두 mic/player owner를 동시에 만들지 않는다. [Voice agents](https://developers.openai.com/api/docs/guides/voice-agents), [Realtime](https://developers.openai.com/api/docs/guides/realtime-conversations).

**Phase3 진입 전 실제 비교 gate:** useful response/applied/audible preempt p50/p95, barge-in, echo, BT microphone, HFP/A2DP, noisy cabin, 한국어 사투리·욕설·불완전 문장, navigation interruption을 양 기기에서 비교한다. 인정 기준·fixture를 먼저 기록하고 acknowledgment 속도를 행동완료로 치환하지 않는다. 현재 모두 NOT RUN이며 준비 작업 수행에는 별도 승인된 범위가 필요하다.

Android: Audio Focus, microphone FGS, notification, foreground/background 전환, screen-off, BT/route change, 통화, 권한철회.
iOS: AVAudioSession, routeChange/interruption, HFP/A2DP/통화, lock/screen-off/background, activation/deactivation/suspension/resume.
vendor suppression callback 존재는 실제 선점 latency·음성 완전대체 계약·심사 통과를 보증하지 않는다.

## 6. iOS ATS 및 build gate — F03–F05/F07/F08/F12

**Default secure ATS first.** [iOS guide](https://developers.kakaomobility.com/guide/ios-ui/start.html)의 Allow Arbitrary Loads/HTTP/TLS 예외를 앱 전체에 복사하지 않는다. exception record는 domain/reason/minimum_scope/sdk_version/vendor_confirmation/evidence/owner/review_date를 갖는다. 현재 필요한 exception은 **OPEN — VENDOR EVIDENCE REQUIRED**, build 확인도 OPEN이다.

guide의 playback+mixing 예제는 ASRA duplex mic 설정의 증거가 아니다. Swift shell/Obj-C adapter, UIKit view embedding/SwiftUI lifecycle, privacy bundle·native dependencies를 선택한 Xcode image에서 검증한다. Windows Android와 GitHub→Codemagic macOS→signed archive→TestFlight→iPhone 경로는 유지한다. Cloud build는 native 실기기 debugging을 대신하지 않으며 dSYM/symbolication/redacted traces와 필요시 Mac/Xcode 접근 계획이 필요하다.

배포·toolchain 표는 [Feasibility §3](PHASE_0_FEASIBILITY_REPORT.md#3-android--ios-feasibility)를 따른다. guide/release/distribution/pinned-build를 분리하고 실제 pinned build는 NONE / NOT RUN이다.

## 7. Control / Media / Device 경계 — F23

| plane | 책임 |
|---|---|
| CONTROL | 짧은 authenticated 요청, intent/model invocation, search/ETA, validation, budget reservation, cost ledger |
| MEDIA / REALTIME | 채택 시 long-lived voice 연결. provider 직접 media 또는 별도 지속 연결 서비스; 최종 방식 미선택 |
| DEVICE LOCAL | 실제 SDK navigation session, GPS/TBT, mutation validation/execution, audio preemption |

HTTP API를 최소 control-plane 후보로 두되 gateway 종류·timeout을 명시한다. HTTP API integration30초와 REST API 기본29초(Regional/private 증설 조건·throttle tradeoff 존재)는 다르며 edge-optimized 제한을 동일시하지 않는다. Lambda900초는 gateway 응답시간 허용량이 아니다. [HTTP quotas](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-quotas.html), [REST quotas](https://docs.aws.amazon.com/apigateway/latest/developerguide/api-gateway-execution-service-limits-table.html).

동기 요청은 gateway 한도 안에서 cancel/timeout 전파하도록 제한하고 긴 추론은 async job/status로 전환하는 설계다. 최종 timeout budget·media transport는 후속 비교 대상으로 둔다. API Gateway/Lambda concurrency, provider RPM/TPM, Kakao quota, budget global hot-key, logs/egress가 확장 위험이다. 월 사용자 수만으로 수용량을 단정하지 않는다. AWS 생성·타 프로젝트 변경 없음.

## 8. Tool Registry와 Provider abstraction — F24

Tool Registry는 허용 동작/권한/schema/version을 관리하고, provider adapter는 실제 API·SDK를 실행한다. 두 경계는 별개다.

| capability | ASRA-owned envelope / 책임 |
|---|---|
| NavigationProvider | NavigationState, active session, start/stop/mutation capability |
| PlaceSearchProvider | Candidate, provenance/expiry |
| RouteProvider | Route, options/vehicle constraints |
| ETAProvider | ETA observation/time/freshness |
| CoordinateTransformProvider | Location + transform contract/오차; 미검증 변환 거절 |
| AudioGuideProvider | guide event/utterance/지원 가능한 suppression·arbitration |

Candidate/Location/Route/NavigationState/ProviderCapability/BillingMetadata에 schema_version을 둔다. Kakao KNPOI/KNTrip/delegate 객체는 adapter 안에만 두고 Brain 계약에 누출하지 않는다. provider ID는 opaque provenance로 보관할 수 있지만 Brain이 SDK 형식을 해석하지 않는다. 실제 provider_operation_id/meter_id가 없으면 존재하는 것처럼 채우지 않는다.

V1 primary provider는 Kakao이며 다른 navigation provider를 구현하지 않는다. 공급자 교체는 stopped-session migration/replan/필요한 재동의를 전제로 하며 운행 중 seamless hot swap을 약속하지 않는다. 미래 mini-app은 계약 확장 여지만 남기고 V1 범위를 늘리지 않는다.

## 9. 개인정보·비용·승인 경계

[Feasibility DATA FLOW MATRIX](PHASE_0_FEASIBILITY_REPORT.md#8-aws-최소-구조와-개인정보)와 [Cost Ledger](ASRA_COST_LEDGER.md)를 따른다. raw 음성/정밀궤적 영구저장은 기본 OFF, API 장기키·서명키는 서버/비밀관리 경계이며 Git에 저장하지 않는다. location/mic OS 권한과 제3자 AI 전송 허락은 별도다.

문서 교정은 SDK meter, 상업 허락, 법률 적용, 요청 모델 실행, 실제 compile/device, invoice 증거를 대체하지 않는다. G0/G1는 OPEN, Phase0 GATE HOLD, Phase1 NOT STARTED다. MASTER/PHASE PLAN/감사 원본과 bootstrap을 보존한다. D:\ASRA는 접근하지 않아 clean/dirty/sync UNKNOWN이다.

NEXT EXACT TASK: Kakao G0의 미확인 billable event·좌표 변환·SDK 지원 범위를 공식 문서에서 추가 조사하고 항목별 증거표에 반영한다. 문의는 발송하지 않는다.
