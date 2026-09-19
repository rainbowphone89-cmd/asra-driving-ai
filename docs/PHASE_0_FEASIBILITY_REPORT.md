# ASRA V1 — Phase 0 Feasibility Report

Date: 2026-09-19
Scope: Architecture & Dual-Platform Feasibility Freeze only
Baseline: main / 4b0dd1955b52c407d8900944bc9271b46e83c231
Status: DESK RESEARCH COMPLETE; CONDITIONAL ARCHITECTURE DECISION; PHASE GATE HOLD

## 1. 결론과 검증 수준

Android/iOS 인앱 내비게이션을 구현할 공식 SDK는 존재한다. ASRA의 세 가지 핵심 경험을 기술적으로 구성할 근거가 있다. 그러나 ASRA 앱의 실제 동작, 계정별 SDK 사용 승인, 상업 약관 적용, 실제 과금, 잠금화면 음성 동작을 검증한 것은 아니다.

선택: Native Android + Native iOS + shared backend/contracts. 선택 이유와 대안은 PHASE_0_ARCHITECTURE_DECISION.md에 기록한다. 이 결정은 구현 시작 승인이나 실기기 PASS가 아니다.

표기:
- DOC: 이번에 직접 열람한 공식 문서에 명시된 사실.
- DESIGN: 해당 사실과 ASRA 요구사항을 근거로 한 설계 판단.
- UNKNOWN: 공개 자료/현재 접근만으로 확정 불가.
- NOT RUN: SDK 설치·컴파일·API 호출·실기기·결제·배포를 실행하지 않음.

6개 공식 문서를 요청 순서대로 전체 읽은 뒤 저장소를 확인했다. Private/main과 기준 커밋이 일치했다. 기존 app/backend/infra/logs/scripts/tests는 .gitkeep만 있는 bootstrap 구조이며 재생성하지 않는다. 조회된 tree에 AGENTS.md는 없다. D:\ASRA는 공식 로컬 경로이지만 이번 환경은 사용자 Windows가 아니므로 존재/HEAD/dirty 여부를 확인하지 못했다. 다른 영구 프로젝트 사본을 만들지 않는다.

## 2. 제품을 혼동하지 않을 것

| 제품 | DOC 확인 범위 | ASRA에서의 판단 |
|---|---|---|
| Kakao Maps Android v2 | 지도·라벨·도형·오버레이; Android 6/API23+, ARMv7/ARM64, OpenGL ES2 요구 [K1] | 지도 표시 가능. TBT 엔진으로 간주 금지 |
| Kakao Maps iOS v2 | iOS13+, CocoaPods/SPM, xcframework 및 asset bundle [K2] | 지도 표시 가능. Maps의 Swift 사용을 Navigation SDK 지원과 혼동 금지 |
| Mobility 길찾기 REST API | 경로·거리·소요시간 데이터 [K3,K4,K5] | 후보 비교 도구. 위치 추적·실시간 음성 내비 완제품이 아님 |
| Mobility 길찾기 SDK (인앱) | Android/iOS, 기능 모듈형과 with UI 제공 [K6] | ASRA Navigation Tool의 후보 공급자 |
| Kakao Developers 카카오내비 앱투앱 | 외부 카카오내비 앱으로 전환 [K6] | V1의 인앱 내비+동시 대화를 대체하지 않음 |

Phase 1 지도는 Mobility 자체 지도 모듈을 우선 검토한다. Maps SDK와 Mobility SDK를 당연히 동시 탑재해야 하는 것은 아니다. 별도 Maps 사용이 필요하면 라이프사이클·인증·중복 위치수집·요금·약관을 따로 검증한다.

## 3. Android / iOS feasibility

| 요구 항목 | Android | iOS | 판정 / 남은 검증 |
|---|---|---|---|
| 실제 인앱 TBT | KNNaviView, KNGuidance 문서 | 동등한 명칭의 네이티브 view/delegate 문서 | DOC [K6-K10]; 실주행 NOT RUN |
| rerouting | 경로 이탈·경로변경 콜백 | 경로 이탈·경로변경 콜백 | DOC [K9,K10]; GPS 오차/터널/실패 복구 미검증 |
| waypoint | KNTrip addVia/setVias/remove 계열 | addVia:atIndex:, setVias:, removeViaAtIdx: | DOC [K11,K12]; 주행 중 변경 순서/최대 SDK 개수 UNKNOWN |
| multi-destination ETA | 공통 REST 사용 가능 | 공통 REST 사용 가능 | DOC [K5]; 최대30 목적지, 반경 최대10km, duration 초 단위 |
| 장소/주소 검색 | 공통 Local REST | 공통 Local REST | DOC [K13]; 검색 결과 좌표/식별자를 사용, LLM 좌표 생성 금지 |
| background GPS | OS foreground-service/위치 권한 설계 필요 | Core Location background capability/권한 필요 | OS 근거 [P1,P3]; SDK enum 존재만으로 동작 PASS 아님 |
| background audio/mic | location/microphone/mediaPlayback 용도별 FGS·권한 | AVAudioSession·Background Modes·interruption 처리 | DOC 제한 [P1-P4]; 화면잠금·BT·통화 중 ASRA 동작 NOT RUN |
| nav voice behavior | shouldPlayVoiceGuide, willPlayVoiceGuide, didFinishPlayVoiceGuide | 대응 delegate 존재 | DOC [K9,K10]; AI 오디오 선점 지연·echo·복귀 실측 필요 |
| SDK UI | 네이티브 KNNaviView | 네이티브 KNNaviView | DOC [K7,K8,K14,K15] |
| custom UI | 모듈형 SDK, with UI의 음량/주야간/차종 등 설정 | 모듈형 SDK, view/delegate 및 음량/주야간 설정 | DOC [K6,K14,K15]; 모든 UI 제거·브랜딩 제거 권한은 UNKNOWN |
| 최신 SDK 상태 | 열람한 UI release/reference 최상단 1.12.8-hotfix02 (2025-11-18) | 1.12.12 (2025-09-30) | DOC [K16,K17]; 최신 배포 저장소 binary/서명 직접 검증 NOT RUN |

### 요구 버전·배포 근거

Android Navigation with UI 시작 문서는 Kotlin, Java11+, API26/Android8+, Android Studio Ladybug 2024.2.2+를 명시한다. Maven 저장소를 제공하지만 예제 의존성은 1.12.7이다 [K7]. 릴리스 페이지 버전과 다르므로 시작 문서 예제를 최신 핀으로 복사하지 않는다.

iOS Navigation with UI 시작 문서는 Objective-C, iOS15+이며 Swift 지원 예정이라고 명시한다. CocoaPods와 SDK1.6.7+ SPM 경로가 있다 [K8]. Swift 앱에서 Objective-C adapter로 감싸는 것은 설계 후보이지 해당 SDK의 Swift 직접 호환 PASS가 아니다. 공식 샘플·헤더 기반 Objective-C 경계부터 확인한다.

Android 16KB 대응 완료 공지는 존재한다 [K18]. 공지상의 target34를 ASRA의 현재 Play 제출 target으로 복사하지 않는다. ASRA 최종 AAB의 모든 native library와 최신 제출 규칙을 출시 전 확인해야 한다. 문서에 명시된 버전은 '이번에 관측한 문서 버전'이지 artifact registry 전체 최신 보증이 아니다.

### REST 경유지와 SDK 경유지는 별개

일반 자동차 REST는 경유지5개, 다중 경유지 REST는30개, 각각 총거리1500km 미만 제한을 명시한다 [K3,K4]. 이 수치를 SDK의 최대 경유지로 옮겨 적지 않는다. 다중 목적지 ETA는 여러 후보까지의 비용 비교이지 여러 곳을 순서대로 방문하는 최적화가 아니다 [K5].

화장실/주유소 DESIGN: Local 후보 → 도로 ETA → 유효 후보 선택 → 짧은 확인 → 내비 실행. 직선거리와 운전 도달가능성을 혼동하지 않는다. 10km 밖 후보는 다중 목적지 API에 억지로 넣지 말고, 제한된 개수의 일반 경로조회로 비교하거나 조회 한계를 알린다. 주유가격/영업/이용가능 여부가 없으면 모른다고 말한다. 잔여 주행가능거리는 사용자 입력이며 차량센서 사실로 취급하지 않는다.

## 4. 음성·백그라운드 안전 경계

Android DOC: microphone FGS는 RECORD_AUDIO와 while-in-use 제한을 받는다. 백그라운드에서 마음대로 마이크 서비스를 시작할 수 없다 [P1]. API35+ 대상 앱의 audio focus 요청은 top app 또는 FGS 조건을 가진다 [P2].
iOS DOC: 백그라운드 내비 위치·오디오의 OS 메커니즘은 존재한다. 최신 Apple 문서 본문은 이번 조회에서 JS/markdown 파서 제한으로 읽히지 않아, 개념 근거는 Apple archive로 보강했다 [P3,P4]. 최신 iOS 동작 및 store 승인 근거로 archive만 사용하지 않는다. App Review 2.5.4의 정당한 background 용도 조건도 확인 대상이다 [P5].

DESIGN:
- 사용자가 주차 상태에서 활성화한 주행 세션 안에서만 음성 수집. 앱 종료 후 custom wake word는 V1 제외 그대로 유지.
- 중요 음성 우선순위: 안전/긴급 내비 > TBT > 직접 명령 > AI 대화 > 선택적 선제 정보.
- SDK 안내 시작 이벤트에서 AI 재생을 로컬에서 즉시 중단/flush; 서버 응답 대기를 선점 경로에 두지 않음.
- 안내 종료 후 현재 context가 유효할 때만 짧게 재개. 오래된 답변/경로변경 명령은 폐기.
- 마이크가 내비 음성을 사용자 지시로 오인하지 않도록 echo suppression 및 playback-origin gating.
- 네트워크 장애·AI 예산 초과가 현재 내비를 종료하면 안 됨. SDK 자체 오프라인 범위는 UNKNOWN; 완전 오프라인 내비를 약속하지 않음.
- 스피커/유선/Bluetooth HFP·A2DP, 통화/다른 앱 오디오/잠금/화면전환/권한철회/프로세스종료를 양쪽에서 별도 시험.
- OS focus/AVAudioSession만으로 동일 프로세스 내 SDK와 AI의 우선순위가 자동 보장되지 않음. 단일 로컬 audio coordinator가 필요.

## 5. 구조 3개 비교

통합을 실행하지 않은 문서 기반 공학 판단이다. 소요일·성능 수치·PASS를 꾸며내지 않는다.

| 방식 | 실제 필요한 작업 | 통합 난이도 판단 | ASRA 결론 |
|---|---|---|---|
| Flutter + Native Bridge | Dart UI/상태 + Pigeon/channel 계약 + Android/iOS native views + 두 OS 오디오/GPS 구현 | 높음: view lifecycle/합성/스레드/직렬화 경계 추가 | 보류. 공유 UI 장점은 있지만 핵심 내비·음성 native 작업을 제거하지 못함 [F1,F2] |
| React Native + Native Bridge | TS UI/상태 + TurboModule/Codegen + Fabric components + Android/iOS 구현 | 높음: JS/native 상태 일치와 build/codegen 경계 추가 | 보류. ASRA repo에 활용할 RN 기반이 없고 내비 runtime을 JS에 의존시키지 않으려 함 [F3,F4] |
| Native Android/iOS + shared backend/core | Kotlin + iOS UIKit/Objective-C SDK adapter; 공통 서버 규칙·스키마·테스트 계약 | SDK 경계는 상대적으로 단순, 전체 두 앱 유지보수는 여전히 높음 | 선택. 안전·오디오·SDK lifecycle 통제에 적합 [K7-K10] |

공식 Kakao 문서에서 Flutter 경로가 보여도 앱투앱 모듈일 수 있다. 이번 조사에서 공급자가 유지하는 인앱 Flutter/RN bridge를 확인하지 못했다. 존재하지 않는다고 단정하지 않는다. 공유 core는 우선 서버 domain policy + 버전형 계약/공통 테스트 자료를 뜻한다. KMP/C++ 공유 엔진을 추가 선택하지 않는다.

## 6. OpenAI Voice / runtime routing

DOC: 요청한 네 개 model ID의 공식 페이지를 확인했다. 네 모델은 text/image 중심이며 audio 직접 지원과 동일하지 않다 [O1-O4]. ASRA routing 역할은 프로젝트 정책이지 OpenAI가 보증한 업무정확도가 아니다.

| ASRA tier | model/provider | DESIGN routing |
|---|---|---|
| LOCAL/CODE | 로컬 deterministic code | 세션 상태·안전검사·수치·이미 검증된 짧은 명령. 로컬 LLM을 뜻하지 않음 |
| Luna | gpt-5.6-luna | 단순 한국어 의도·파라미터 구조화 |
| Terra | gpt-5.6-terra | 복수 조건의 후보 비교/상황 추론 |
| Sol | gpt-5.6-sol | 요청된 뉴스·현재정보를 실제 검색/출처/시각과 결합 |
| Astra | gpt-6-astra | 예산 허용 시 비긴급 복잡 계획; 기본 호출·TBT critical path 금지 |

설정 가능한 model allowlist와 price version을 서버 관리. 계정별 모델 접근·rate limit·한국어 성능·latency는 NOT RUN. low-confidence 자체 점수만 믿지 않고 필수 slot, 후보 근거, schema 유효성으로 판정한다. 재시도/승격 횟수를 제한하고, 모호한 목적지는 고가 모델 반복보다 확인 질문을 우선한다.

Voice 대안 DOC [O5-O9]:
- Chained STT → text router → TTS: 단계별 제어·검증·비용관측이 명확. V1 기본 설계로 선택.
- Realtime speech-to-speech: WebRTC/mobile ephemeral credential 또는 서버 WebSocket. 낮은 지연/중단 지원을 제공하지만 OS 내비 선점은 앱 책임.
- GPT-Live: 음성 프런트와 별도 reasoning backend 연결 구조도 공식 문서에 존재. V1 필수 의존성으로 추가하지 않음.
- STT 후보 gpt-4o-mini-transcribe, TTS 후보 gpt-4o-mini-tts. 한국어 지원 문서가 있어도 차량소음·영주/부산 사투리·주소 인식 성능은 시험 전 UNKNOWN.
- TTS의 AI 음성 고지 필요 [O9]. custom voice/인물 복제는 범위 밖.
- API 장기 키는 서버 보관. strict structured output도 의미적 정확성·주행 안전을 보장하지 않으므로 별도 validator 필수 [O10].

## 7. 개발·배포 환경

Windows Android: Android Studio의 Windows 배포는 DOC [B1]. 사용자 PC의 JDK/SDK/메모리/Android 단말 연결 상태는 NOT RUN. Android 실기기 확보 여부는 현재 증거가 없다. 이후 공식 root D:\ASRA 아래에서만 프로젝트·로그·테스트를 유지한다.

iOS: Windows는 iOS native compile 환경이 아니다. GitHub → Codemagic macOS/Xcode → signed archive → App Store Connect → TestFlight → iPhone 경로는 DOC [B2,B3]. Apple Developer membership, bundle identifier, certificate/private key, provisioning profile, App Store Connect 권한·API key, Codemagic GitHub 연결 및 선택한 Xcode image가 필요하다. 결제/등록/CI 구성/빌드/초대는 이번에 실행하지 않았다. Cloud build는 실기기 오디오/GPS 디버깅을 대신하지 않는다.

TestFlight 빌드 사용기간90일, 내부100/외부10000명, 외부 첫 빌드 심사 가능성이 문서화되어 있다 [B3]. Mac 미보유가 이론상 cloud build를 막지는 않지만 native iOS 문제 분석의 반복 비용을 증가시킨다는 판단이다.

## 8. AWS 최소 구조와 개인정보

DESIGN (리소스 생성 없음):
- 별도 ASRA 환경: HTTPS API Gateway + 짧은 Lambda handlers + DynamoDB(on-demand) usage/session metadata + Secrets Manager + 제한된 CloudWatch logs.
- 서버: 인증/짧은 세션 token, Local/ETA proxy, action validation, model router, budget reservation, cost reconciliation.
- 폰: SDK 지도/GPS/TBT/audio coordinator. GPS 모든 tick을 AWS/LLM에 업로드하지 않음.
- Chained 요청은 짧은 발화 단위로 제한. Lambda 장시간 단일 음성 연결 설계 금지(최대900초) [A1]. Realtime 채택 시 mobile-provider media 경로와 서버 검증 경로를 분리하거나 별도 지속 연결 서비스의 비용/보안을 다시 설계.
- 기존 AWS/수다매니아 리소스 변경 금지. AWS는 runtime이지 source of truth가 아님.
- 원음·전체 대화·정밀 이동궤적은 ASRA 영구 저장 기본 OFF. 목적지/현재 위치는 필요한 도구 요청에만 전달.
- 세션 위치/발화는 처리 후 폐기; cost/error log에 좌표/주소/본문을 넣지 않음. Crash/HTTP/APM 로그도 redaction.
- 비용 집계는 pseudonymous driver_id 및 session_id로 가능. 가명 ID는 익명 데이터라고 주장하지 않음.
- 제안 보관기간: 운영 비용 event 30일, 월 집계 13개월; 출시 전 목적·동의·법정 예외 검토 후 확정. 삭제 요청과 session 만료를 즉시 접근차단하고 물리삭제를 별도 확인. DynamoDB TTL은 즉시삭제 보장이 아님 [A2].
- 계정 삭제/키 회전/least privilege/TLS/암호화/접근 기록/침해대응/공급자 데이터처리 고지 필요.
- OpenAI API 학습 미사용과 데이터 미보관은 다른 개념. endpoint별 abuse retention 및 Responses store 설정 확인, 필요 시 store:false; ZDR 승인을 자동 가정하지 않음 [O11].
- Kakao SDK가 직접 전송하는 위치/식별자 및 제3자 SDK 수집도 고지·심사 대상에 포함해야 함.
- 국내 위치정보사업/위치기반서비스 신고·등록 해당성, 위치정보 동의/이용약관, 개인정보 처리·국외 이전/위탁 요건은 법률 검토 미완료. 국가법령정보센터 링크는 열렸지만 본문을 추출하지 못해 특정 조항 적용을 확정하지 않는다 [L1,L2]. '서버에 안 저장하므로 법 적용 없음' 금지.

## 9. 비용·쿼터·상업 조건

확인일 기준 공시이며 계정별 적용 승인·세금·환율·할인·초과 허용 여부는 별도다.

### Kakao

| 항목 | 공시 무료 일간량 | 무료 초과 공시 단가 |
|---|---:|---:|
| 일반 자동차 경로 | 10000 | 8원/요청 (초과 월100만건 구간) |
| 다중 경유지 | 5000 | 16원/요청 (초과 월50만건 구간) |
| 다중 목적지 | 1000 | 20원/요청 (초과 월30만건 구간) |
| 미래 운행 | 5000 | 8원/요청 (초과 월100만건 구간) |
| 인앱 SDK 실시간/안전/위치 모드 | 각100000 | 각1원/요청 |

근거 [C1]. 이 '건'을 driver/session/navigation start/GPS tick으로 임의 치환 금지. SDK 내부 호출, 재탐색, 실패/재시도, 모드별 중복, 월공통 quota 적용, quota 초과 시 차단/유료전환 조건을 공급자에게 확인해야 한다.

Maps Android/iOS SDK 일300000; Local 주소변환·키워드·카테고리 각일100000, 공통 월300만 및 일부 추가쿼터 예외가 문서화되어 있다 [C2]. 지도 무료 문구를 전체 내비+검색 무제한 무료로 해석하지 않는다. Local 초과단가와 ASRA 계정 실제 entitlement는 이번에 확정하지 않음.

상업 서비스 자동 허용이라고 결론내리지 않는다. 서비스약관/운영정책과 별도 Mobility 적용 조건을 함께 확인한다. 소유권 고지 삭제·로고 변형·무단 재판매·일부 캐시 행위에 제한이 있다 [C3,C4]. ASRA overlay가 로고·출처·안전표시를 가리면 안 된다. 정확한 배치 규격, UI/voice 대체 범위, SDK/map 데이터와 AI 결합·제3자 전송·저장·재사용 허용 여부는 서면 확인 필요.

### OpenAI / 개발 인프라

USD per 1M short-context Standard text tokens [O1-O4]:

| 모델 | input | cached input | output |
|---|---:|---:|---:|
| Luna | 0.20 | 0.02 | 1.20 |
| Terra | 2.00 | 0.20 | 12.00 |
| Sol | 4.00 | 0.40 | 20.00 |
| Astra | 10.00 | 1.00 | 50.00 |

272K 초과 context, cache writes, Fast 등은 다른 요율. Sol 프로모션 종료 후 가격 변화 위험을 기록한다. Work 구독을 ASRA production API 요금으로 대체하지 않는다.

공시 예시 [C5]: realtime-2.1 audio input/output $32/$64 per1M; mini $10/$20. Web search $10/1000 calls + 해당 content tokens. mini-transcribe 추정 $0.003/min, realtime-whisper $0.017/min. GPT-Live $0.05/min + backend/tool 별도. TTS는 text input $0.60/1M, audio output $12/1M [O8]. Realtime audio token을 고정 분당 요금으로 바꾸지 않는다.

Apple 연$99(지역별 현지통화 상이) [B4]. Codemagic M2 $0.095/min, M4 $0.114/min; 무료500분은 해당 플랜 자격 확인 후만 반영 [B5]. AWS 요청/실행시간·메모리·DB·logs·egress·secret 등 별도 [A3]. 계정/region/traffic 증거 없이 월 고정 총비용을 단정하지 않는다.

### 비용 측정 가능성 (DESIGN)

각 공급자 호출 event:
event_id, request_id, provider_request_id, driver_id_pseudonymous, navigation_session_id, platform, timestamp_utc, billing_day_Asia_Seoul, model_id/snapshot, tier, service_tier, modality, uncached/cached/cache_write input tokens, output tokens, audio seconds/tokens, search_calls, API endpoint, SDK mode, units, retry_of, latency_ms, status, price_version, currency, estimated_cost, reconciled_cost, cost_status.

- unique provider_request_id/attempt로 재전송 중복 집계 방지. 진짜 retry는 별도 비용.
- reasoning은 공급자 total output에 포함 여부를 따라 계산, 별도 중복합산 금지.
- request 합 → session 합 → driver/day 합 → driver/month 합; 자정 넘는 session은 event 시각으로 day 배분.
- active-driver denominator는 해당 기간 내 유효 운전 세션이 있는 distinct ID로 정의.
- 원화/USD 원장 분리; 환율·기준일·VAT 별도. 운영 API variable cost와 CI/구독/fixed infra 배부를 구분.
- 무료 quota는 driver마다 새로 부여하지 않고 app/account 전체에서 산정. gross list-price, 무료 배분, payable estimate, invoice reconciled를 분리.
- 지도 SDK 내부 계량은 SDK callback만으로 청구와 같다고 증명되지 않음. 공급자 dashboard/invoice와 대사 전 estimated/unknown으로 표시.
- 사용량 누락을 0원으로 기록 금지. 중단된 stream도 확인 가능한 사용량을 기록.
- 요청 전 session/driver/day/month 예산을 atomic reservation하고 종료 후 정산. 80% 경고,100% 신규 비필수 AI 제한은 제안 정책이며 금액은 미설정. 운행 중 안전 내비를 예산으로 갑자기 끊지 않음.
- 운영 전 반드시 금액 상한을 사용자 승인받음; 이번에 유료 호출/계정설정 안 함.

산식: C = Σ(측정 unit × 해당 effective price) + tool fees. token은 1M으로 나눔. 구간형/무료 quota/계약형 SDK는 공급자 meter에 맞춘 별도 계산기 필요.

산술 예시(실측 아님): input1000/output100, cache 없는 text 1회는 Luna $0.00032, Terra $0.0032, Sol $0.006, Astra $0.015. 1일 Luna20+Terra5+Sol2+Astra0이면 text $0.0344, 30일 $1.032. 음성·검색·지도·세금·AWS 미포함이므로 운전자 총원가가 아니다.

## 10. Blockers와 검증 종료 조건

| ID | blocker / unknown | 해소 증거 | 담당/시점 |
|---|---|---|---|
| G0 | ASRA 상업 사용, branding/AI 결합·SDK 과금단위 | 공급자 적용 약관/서면 답변, 계정 quota/meter 정의 | 사업자+Kakao; Phase0 gate 재검토 |
| G1 | 독립 Astra High 감사 미실행 | 별도 감사 결과와 지적사항 해소 기록 | Phase0 승인 전 |
| A0 | Windows/Android 실기기 환경 미확인 | D:\ASRA status 및 JDK/SDK/device read-only 증거 | Phase1 승인 전 |
| A1 | Android native libs/FGS/audio focus | pinned artifact + target/16KB 검증; 실기기 trace | Phase1-3 해당 gate |
| I0 | Apple/Codemagic/signing 접근 미확인 | 계정 권한·서명·Xcode image 확인 | Phase1 승인 전 |
| I1 | iOS SDK Objective-C 경계·SPM artifact 호환 | signed cloud build + iPhone 지도/내비 증거 | Phase1-2 gate |
| P0 | 두 OS 잠금화면·마이크·nav preemption parity | 동일 시나리오 실기기 결과 | Phase3/8 gate |
| L0 | 위치/개인정보/국외이전 법적 의무 미확정 | 적용 법률·신고/동의/처리방침 검토 | 외부 사용자 데이터 수집 전 |
| C0 | 실제 provider cost 측정 미실행 | sample usage→원장→invoice 대사 | 유료 운영 전 |

G0/G1가 닫히기 전 Phase0 전체 PASS나 Phase1 시작을 선언하지 않는다. 하위 단계 실기기 시험은 지금 금지된 앱 구현을 우회하여 실행하지 않는다.

NEXT EXACT TASK: 카카오모빌리티에 ASRA 적용 상업 조건·브랜딩/음성/UI 제어 범위·SDK 요청 과금 정의를 서면으로 확인하고 G0 증거를 기록한다. 연락 발송은 이번 작업에 포함하지 않았고, 사용자의 별도 발송 승인 없이 외부에 연락하지 않는다.

확인 질문 묶음: 개인/사업자 유료 AI 운전 서비스 허용과 필요 승인; Android/iOS 현재 지원 artifact/OS; SDK 요청 발생 시점·빈도·retry/reroute/모드별 계량; 무료 quota와 초과차단/유료정산; mandatory attribution/overlay 규정; 내비 음성 선점 및 교체·custom UI 제한; SDK 수집 데이터·국외이전·보관; Local/경로 데이터의 AI 문맥 전달·캐시 허용.

## 11. 자체 검증 및 한계

문서 기준 3개 핵심 경험, 양 플랫폼, schema→validation→execution, 비용/개인정보, 대안 비교, 모든 요청 체크항목을 대조했다. 코드/프로젝트/CI/클라우드 리소스 생성, SDK/API 인증 시험, 운전 시험 없음. 독립 모델 감사와 자기검토는 동일하지 않다. PHASE_0_ARCHITECTURE_DECISION.md와 continuity 문서도 동일 HOLD 상태를 유지한다.

## Sources

모두 2026-09-19 열람. URL 본문을 확인한 공식 자료이며 [L1,L2]와 최신 Apple JS 페이지의 본문 접근 한계는 별도 표시했다. 검색의 무관 결과/제3자 추측은 근거로 쓰지 않았다.

- [K1] https://apis.map.kakao.com/android_v2/docs/getting-started/
- [K2] https://apis.map.kakao.com/ios_v2/docs/getting-started/gettingstarted/
- [K3] https://developers.kakaomobility.com/guide/navi-api/directions.html
- [K4] https://developers.kakaomobility.com/guide/navi-api/waypoints.html
- [K5] https://developers.kakaomobility.com/guide/navi-api/destinations.html
- [K6] https://developers.kakaomobility.com/product/navisdk.html
- [K7] https://developers.kakaomobility.com/guide/android-ui/start.html
- [K8] https://developers.kakaomobility.com/guide/ios-ui/start.html
- [K9] https://developers.kakaomobility.com/guide/android-ui/driving.html
- [K10] https://developers.kakaomobility.com/guide/ios-ui/driving.html
- [K11] https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html
- [K12] https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNTrip.html
- [K13] https://developers.kakao.com/docs/ko/local/dev-guide
- [K14] https://developers.kakaomobility.com/guide/android-ui/custom.html
- [K15] https://developers.kakaomobility.com/reference/ios-ui-ref-objectivec/class-KNNaviView.html
- [K16] https://developers.kakaomobility.com/guide/android-ui/release.html
- [K17] https://developers.kakaomobility.com/guide/ios-ui/release.html
- [K18] https://developers.kakaomobility.com/notices/14.html
- [P1] https://developer.android.com/develop/background-work/services/fgs/service-types
- [P2] https://developer.android.com/media/optimize/audio-focus
- [P3] https://developer.apple.com/library/archive/documentation/UserExperience/Conceptual/LocationAwarenessPG/CoreLocation/CoreLocation.html (archive; latest endpoint body unavailable: https://developer.apple.com/documentation/corelocation/handling-location-updates-in-the-background)
- [P4] https://developer.apple.com/library/archive/documentation/Audio/Conceptual/AudioSessionProgrammingGuide/ConfiguringanAudioSession/ConfiguringanAudioSession.html (archive; latest endpoint body unavailable: https://developer.apple.com/documentation/avfaudio/avaudiosession)
- [P5] https://developer.apple.com/app-store/review/guidelines/
- [F1] https://docs.flutter.dev/platform-integration/platform-channels
- [F2] https://docs.flutter.dev/platform-integration/android/platform-views
- [F3] https://reactnative.dev/docs/turbo-native-modules-introduction
- [F4] https://reactnative.dev/docs/fabric-native-components-introduction
- [O1] https://developers.openai.com/api/docs/models/gpt-5.6-luna
- [O2] https://developers.openai.com/api/docs/models/gpt-5.6-terra
- [O3] https://developers.openai.com/api/docs/models/gpt-5.6-sol
- [O4] https://developers.openai.com/api/docs/models/gpt-6-astra
- [O5] https://developers.openai.com/api/docs/guides/voice-agents
- [O6] https://developers.openai.com/api/docs/guides/realtime
- [O7] https://developers.openai.com/api/docs/guides/realtime-conversations
- [O8] https://developers.openai.com/api/docs/models/gpt-4o-mini-tts
- [O9] https://developers.openai.com/api/docs/guides/text-to-speech
- [O10] https://developers.openai.com/api/docs/guides/structured-outputs
- [O11] https://developers.openai.com/api/docs/guides/your-data
- [B1] https://developer.android.com/studio
- [B2] https://docs.codemagic.io/yaml-quick-start/building-a-native-ios-app/
- [B3] https://developer.apple.com/help/app-store-connect/test-a-beta-version/testflight-overview/
- [B4] https://developer.apple.com/programs/enroll/
- [B5] https://codemagic.io/pricing/
- [A1] https://docs.aws.amazon.com/lambda/latest/dg/configuration-timeout.html
- [A2] https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/TTL.html
- [A3] https://aws.amazon.com/lambda/pricing/
- [C1] https://developers.kakaomobility.com/price/
- [C2] https://developers.kakao.com/docs/ko/getting-started/quota
- [C3] https://developers.kakao.com/terms/ko/site-policies
- [C4] https://developers.kakao.com/terms/ko/site-terms
- [C5] https://developers.openai.com/api/docs/pricing
- [L1] https://www.law.go.kr/법령/위치정보의보호및이용등에관한법률 (본문 추출 실패; 법률판정 근거로 사용하지 않음)
- [L2] https://www.law.go.kr/법령/개인정보보호법 (본문 추출 실패; 법률판정 근거로 사용하지 않음)
