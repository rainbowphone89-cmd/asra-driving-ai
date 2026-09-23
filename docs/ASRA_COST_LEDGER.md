# ASRA COST LEDGER

## GPT-6 model-policy / pricing delta — 2026-09-23

Documentation-only baseline update; no production OpenAI request, API-key/config change, deployment or billing action was performed.

Current official short-context Standard text prices observed 2026-09-23, USD per 1M tokens:

| model | input | cached input | output |
|---|---:|---:|---:|
| gpt-6-luna | 0.10 | 0.01 | 0.50 |
| gpt-6-sol | 2.00 | 0.20 | 10.00 |
| gpt-6-astra | 10.00 | 1.00 | 50.00 |

Sources: [OpenAI model catalog](https://developers.openai.com/api/docs/models), [model guidance](https://developers.openai.com/api/docs/guides/latest-model), [pricing](https://developers.openai.com/api/docs/pricing), [changelog](https://developers.openai.com/api/docs/changelog).

Current ASRA text/reasoning policy baseline is **LOCAL/CODE → GPT-6 Luna → GPT-6 Sol → GPT-6 Astra**. GPT-5.6 Luna/Terra/Sol remain legacy migration/fallback evaluation candidates only; Phase 7 must benchmark any fallback before activation. There is no default GPT-6 Terra tier in the current official GPT-6 family.

The older GPT-5.6-era observations and arithmetic retained later in this ledger remain historical audit evidence and must not be reused as the current routing-cost baseline without re-pricing. Long-context, cache-write, Fast/Flex/Batch/service-tier, regional-processing, tool and voice charges remain separate dimensions.


## Opinet DEV secret shell cost delta — 2026-09-22

One additional AWS Secrets Manager secret resource was created for `asra/fuel/opinet/dev`. This can incur normal Secrets Manager storage/API charges even while Fuel execution remains disabled.

No Lambda, API Gateway, DynamoDB, NAT, provider request, model request or polling resource was added in this step. No zero-cost claim is made.

## FUEL-G8-A offline implementation delta — 2026-09-21

Offline Node/shared compatibility code, schema and synthetic/source-emulation fixtures only. No provider request, AWS deployment, ledger migration, capability endpoint, flag-service call, secret read, Android backend call or live fuel execution was introduced.

GitHub Actions run `35605214142` executed backend plus Android regression/build CI. CI runner charges, if any, remain separate. Future published Lambda versions/aliases, provider API, durable ledger migration, rollout telemetry, archived golden artifact storage and rollback drills remain UNKNOWN-cost until a reviewed deployment plan exists.

## FUEL-G8 compatibility design delta — 2026-09-21

Documentation/official AWS+HTTP reference review and read-only AWS metadata only. No provider request/account/key/secret value, deployment, new resource or live flag. Existing AWS charges continue; no new live fuel runtime spend introduced.

Rollback/migration cannot reset account quota or erase uncertain attempts. Stable account/window budgets span app/deploy/credential versions; old telemetry readers must not hide new liabilities or unknown costs. Future canary/compatibility-settler/durable-control/log/manifest storage and CI costs require G7-approved meters/budgets; no duplicate upstream shadow calls or unapproved fixed infrastructure. See [G8](PHASE_5_FUEL_DEPLOYMENT_COMPATIBILITY_CONTRACT.md) for versioned cost-consumer and rollback gates. Offline planned tests have no live credential/resource requirement.


## FUEL-G7-A offline implementation delta — 2026-09-21

Offline Node/shared contract code and synthetic tests only. No authenticated provider request, account/key use, AWS resource/deployment, Secrets Manager read, durable DynamoDB ledger, provider cache, Android backend call, recommendation or navigation request was introduced.

GitHub Actions run `35595802898` executed backend plus Android regression/build CI. CI runner charges, if any, remain separate. The offline cost core preserves KNOWN/PARTIAL/UNKNOWN/PENDING components, endpoint quota units, retries/timeouts/cache outcomes and AWS components without treating unknown provider fees as zero.

Future provider tariffs, reset/failure-billing semantics, rights fees, account allocations, AWS rate-card amounts, durable ledger/log/secret/API costs and legal-retention liabilities remain OPEN until live gates are qualified.

## FUEL-G7 cloud/provider design delta — 2026-09-21

[Full cost/meter contract](PHASE_5_FUEL_CLOUD_PROVIDER_CONTRACT.md#11-cost-and-meter-model). Documentation/public official-source research and read-only AWS stack/Lambda verification only. No provider subscription/account/key, secret lookup, authenticated provider call, resource or deployment. Existing AWS costs continue; no new live fuel runtime spend introduced.

Separate discovery/detail/Local/transform/operating/baseline/via meters; each retry, timeout and uncertain dispatch retains its own accounting. Baseline+N via costs repeat by qualified refresh generation. Cache hit saves upstream attempts only. Account entitlement and quota are distinct from per-user/session cost attribution. Unknown tariff/fees/billing outcomes remain null/UNKNOWN or pending; never zero.

Include HTTP requests/egress, Lambda duration/invocations, Secrets storage/API calls, CloudWatch ingestion/storage/query, durable control-ledger transactions/storage and conditional KMS/egress costs. Fixed/time-based costs and variable costs stay separate; Seoul/account rates, taxes/FX and budgets need a versioned approved rate card. No arbitrary cap/reset/retry frequency adopted. Opinet premium and G3/G4 fees remain UNKNOWN; public Kakao tariffs are references, not ASRA entitlements. Location/provider-interest fields are excluded from the cost ledger.


## FUEL-G6-A offline implementation delta — 2026-09-21

Offline Node/shared contract code and synthetic tests only. No live Kakao route request, active-SDK route extraction, waypoint mutation, provider key lookup, AWS resource/deployment, Android route call, persistent route cache, recommendation or navigation request was introduced.

GitHub Actions run `35589672581` executed backend plus Android regression/build CI. CI runner charges, if any, remain separate from provider/runtime use. Future baseline+via fan-out, traffic refresh, route quota, SDK/REST lineage validation, route retention/privacy review and live comparison/display rights remain UNKNOWN-cost OPEN gates.

## FUEL-G6 design delta — 2026-09-21

Public official-document research, GitHub documentation commit and AWS Core read-only stack/Lambda metadata only. No authenticated routing/provider call, subscription, live key access, model call, polling, cache, Android or AWS mutation introduced. Existing AWS charges continue; no new runtime resource cost introduced by this Work.

Future coherent baseline plus candidate-via refresh may multiply route requests and quota use. Provider/SDK entitlement, derived-comparison/display and retention rights, authorized topology/traffic/uncertainty calibration, location-data handling and bounded retries/refresh costs remain OPEN in [FUEL-G6](PHASE_5_FUEL_DETOUR_CONTRACT.md). No polling interval or spend cap is invented. G6-A offline slice requires no live key/resource; any future CI runner cost is separate.


## FUEL-G5-A offline implementation delta — 2026-09-21

Offline Node/shared contract code and synthetic tests only. No authenticated Opinet request, provider key lookup, price polling, AWS resource/deployment, Android provider call, persistent price cache, recommendation or navigation request was introduced.

GitHub Actions run `35587350090` executed backend plus Android regression/build CI. CI runner charges, if any, remain separate from provider/runtime use. Future price-source semantics clarification, authorized wire fixtures, freshness/lag calibration, complete-domain discovery, quota enforcement, storage/log retention and comparison/display rights remain UNKNOWN-cost OPEN gates.

## FUEL-G5 price-contract design delta — 2026-09-21

Official public-document research, GitHub documentation commit and AWS Core read-only metadata verification only. No authenticated Opinet/other provider or model call, key access, subscription, deployment, new resource, Android wiring or polling introduced. Existing AWS charges continue.

Future endpoint semantic clarification, authorized change/unchanged-price/lag evidence collection, rights for derived comparisons, shared quota enforcement, coherent coverage refresh and cache/log retention have unresolved effort/cost. No freshness TTL implies an approved polling budget. Candidate completeness cannot justify unlimited detail calls or bypass G2 quota. G5-A offline test slice needs no live key/resource; any CI runner charges are separate. [FUEL-G5 price qualification contract](PHASE_5_FUEL_PRICE_QUALIFICATION_CONTRACT.md) records the gates.


## FUEL-G4-A offline implementation delta — 2026-09-21

Offline Node/shared contract code and synthetic tests only. No live Opinet/Kakao request, coordinate-transform service, geocoding/routing request, survey/control dataset, provider credentials, AWS resource/deployment, Android provider call or persistent identity cache was introduced.

GitHub Actions run `35583326083` executed backend plus Android regression/build CI. CI runner charges, if any, remain separate. Future official address crosswalk, coordinate transformation/control validation, entrance/topology licensing, route-terminal evidence, monitoring and cache/log costs remain UNKNOWN until live G4 gates are qualified.

## FUEL-G4 identity design delta — 2026-09-21

Public official-document research and GitHub/AWS Core read-only verification; documentation updates only. No new resources, deployment, paid agreement, source application/contact, credentialed provider/model call, key access, surveying or calibration collection. Existing AWS costs continue.

Future official address relations, cross-provider rights, licensed entrance/topology, independent controls/survey, coordinate/geocode/routing requests and change monitoring have unqualified terms/cost. No fee, quota, polling budget or fixed-cost resource approved. G4-A offline tests need no live provider key/resource; CI costs are separate. [FUEL-G4 station identity contract](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md) records the OPEN gates.


## FUEL-G3-A offline implementation delta — 2026-09-21

Offline Node/shared contract code and synthetic tests only. No station-hours/operator account, provider subscription, credentialed request, AWS resource/deployment, new network egress/cache, model call, Android provider call or persistent operational-status polling was introduced.

GitHub Actions run `35577277958` executed backend and Android regression/build CI. CI runner charges, if any, remain separate from provider/runtime usage. Future operator-feed fees, holiday/calendar quotas, refresh/change subscriptions, proxy/log/cache costs and privacy-review costs remain UNKNOWN until a concrete live source is qualified.

## FUEL-G3 operating availability design delta — 2026-09-21

Documentation/public-source review and AWS Core read-only metadata checks only. No new AWS resources, subscriptions, source applications/contact, credentialed API calls, provider keys, model calls or deployments. Existing infrastructure costs continue.

Operator/chain operational feeds, rights, update SLAs and per-station coverage costs are UNKNOWN; no agreement or polling budget approved. KASI special-day catalogue lists free access, but issued traffic/operational terms need verification and calendar data alone does not satisfy G3. [Official catalogue](https://www.data.go.kr/data/15012690/openapi.do).

Future source acquisition, identity maintenance, exception/heartbeat delivery, route uncertainty validation, cache/log processing and provider polling can incur cost. No per-GPS-tick polling or fixed-cost infrastructure authorized. Next offline evaluator/test slice needs no source key or new AWS resource; future CI charges are separate and not asserted zero. [G3 gates](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md).


## FUEL-G2-A offline implementation delta — 2026-09-21

Offline backend/shared contract code and synthetic tests only. No Opinet account/key, credentialed call, subscription, provider quota consumption, AWS resource/deployment, new egress/NAT, model call, Android provider call or persistent provider cache was introduced.

GitHub Actions run `35574456315` executed backend + Android regression/build CI. CI runner cost, if any, remains separate from provider usage and is not treated as zero. Live Opinet cost/quota and server-side budget enforcement remain unactivated OPEN gates.

## FUEL-G2 source-contract design delta — 2026-09-21

No new resources, Opinet applications/subscriptions, credentialed provider calls, model runtime calls, deployments or calibration collection. AWS Core metadata reads only; existing infrastructure costs continue.

Current public Opinet terms: general free 300 calls/day; premium paid 1,500/day with agreement-dependent support. Premium specifically has up to three registered server IPs per key. ASRA entitlement, actual price, quota aggregation/reset/burst/error accounting remain unverified. No fixed egress/NAT decision follows from general service selection. [Official service terms](https://www.opinet.co.kr/user/custapi/custApiInfo.do).

Future budget counts discovery + each detail + retries/uncertain attempts, with separate transformation/Kakao meters. Shared atomic quota enforcement, API/Lambda/secret/log/transfer costs and any premium egress require later cost review. No durable location cache/polling or nationwide fan-out is authorized. Rights for commercial display/cache/join must be verified independently of a free API label.

Selected next offline contract/test slice needs no provider key, network request or AWS resource. CI runner charges, if any, are distinct from provider usage and not asserted zero. Full gates: [Opinet contract](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md).


## FUEL-G1 reachability design delta — 2026-09-21

Documentation/research only. AWS Core performed read-only identity/stack/Lambda metadata checks. No new AWS resources, deployments, model calls, Opinet calls, subscriptions, secret reads or calibration collection. Existing infrastructure costs continue.

Future calibration has UNKNOWN cost and effort: vehicle-specific source access, qualified measurement equipment/test facility or OEM data, consented collection and independent validation may be required. No purchase, enrollment or numerical budget is approved by this design. The next non-executing local evaluator slice needs no new cloud/provider resource. Do not treat synthetic unit tests as paid calibration or real evidence.


## Current FUEL design cost delta — 2026-09-21

Design-only: no new AWS resources, provider subscriptions, live Opinet requests or OpenAI runtime calls. AWS Core performed metadata reads only. Existing infrastructure charges continue; this is not a zero-invoice claim.

Opinet current general service is publicly listed free at 300 calls/day; premium is paid at 1,500 calls/day, with contract-dependent support and registered client IP constraints. ASRA entitlement and negotiated amounts are UNKNOWN; older guide tables differ. Do not assume 1,000 free calls/day or that public free status grants unrestricted commercial/cache rights. [Official service terms](https://www.opinet.co.kr/user/custapi/custApiInfo.do).

Future request accounting: discovery + N station detail requests + opening-source requests + route batches; active-trip comparison adds baseline/via routes. Record each provider/meter/attempt/cache-hit/latency/quota outcome separately. No unbounded fan-out, auto-retry loop or per-GPS-tick discovery. Account-wide quota, refresh policy and price age are independent. Numeric DEV call budget is not yet activated.

No premium/stable-egress/NAT purchase is approved. Future secret/proxy/API/Lambda/log requests may incur cost; provider keys remain server-side and query strings must be redacted. Vehicle/OEM subscription cost remains unknown, not zero. Full constraints: FUEL contract §§3,7,10. Prior cost observations below are historical; CURRENT_HANDOFF owns the only current task.


Updated: 2026-09-20  
Phase: **ANDROID PHASE 4 / MODEL INTERPRETER DEV DEPLOYED**  
Audit correction baseline: d56e2c9e54feb366217d9fff1ad133f9d078bfd2

## 1. Recorded usage

Phase4 DEV에 API Gateway HTTP API, Lambda, Secrets Manager secret 1개와 14일 보관 CloudWatch Logs를 배포했다. NAT Gateway, EC2, RDS는 생성하지 않았다. 실제 모델 smoke 사용량은 Luna 3회(중단된 최초 호출 1회 포함)와 Luna→Terra 1회이며, 검증 표의 최종 3건은 각각 445 / 458 / 935 total tokens다. Luna 최종 2건의 계산상 모델 비용은 약 $0.0001420 / $0.0001456, Terra 승격 건은 Luna+Terra 합계 약 $0.0016018이다. 이는 2026-09-20 공개 Standard text 단가에 따른 세전 추정이며 invoice 확정값이 아니다. AWS 요청·실행·로그·egress 비용은 실제 청구에서 대사한다.

## 2. Kakao 공개 쿼터와 추가요금

2026-09-19 [Kakao Developers quota](https://developers.kakao.com/docs/ko/getting-started/quota), [Mobility price](https://developers.kakaomobility.com/price/) 재검증. 단위는 requests/day와 원/request. 계정 적용·계약·세금은 별도다.

| 제품 | meter/API | 무료 일간량 | 추가요금 공시 |
|---|---|---:|---:|
| Maps mobile SDK | Android/iOS 일반지도 | 300,000 | 0.1원 |
| Maps REST Local | 주소→좌표 | 100,000 | 0.5원 |
| Maps REST Local | 좌표→행정구역 | 100,000 | 0.5원 |
| Maps REST Local | 좌표→주소 | 100,000 | 0.5원 |
| Maps REST Local | 좌표계 변환 | 100,000 | 0.5원 |
| Maps REST Local | 키워드 장소검색 | 100,000 | 2원 |
| Maps REST Local | 카테고리 장소검색 | 100,000 | 2원 |
| Navi Kakao SDK 앱투앱 | 길 안내 | 30,000 | 이 표 근거로 미확정 |
| Navi Kakao SDK 앱투앱 | 목적지 공유 | 30,000 | 이 표 근거로 미확정 |
| Navi REST | 자동차 길찾기 | 10,000 | 8원: 초과 월100만건 이하 |
| Navi REST | 다중 경유지 | 5,000 | 16원: 초과 월50만건 이하 |
| Navi REST | 다중 출발지 | 1,000 | 가격표에 항목 미확인; UNKNOWN |
| Navi REST | 다중 목적지 | 1,000 | 20원: 초과 월30만건 이하 |
| Navi REST | 미래 운행 정보 | 5,000 | 8원: 초과 월100만건 이하 |
| Embedded Navigation SDK | 실시간 길안내 모드 | 100,000 | 1원 |
| Embedded Navigation SDK | 안전운전 모드 | 100,000 | 1원 |
| Embedded Navigation SDK | 위치 조회 모드 | 100,000 | 1원 |

Routing 구간 초과 volume discount는 별도 조건이다. Developers 공통 월300만 및 추가쿼터 제외 규칙과 Mobility 적용 범위를 구별한다. **Maps API 무료량은 개발자 계정의 첫 활성화 앱 조건**을 가진다. ASRA app entitlement는 계정 확인 전 **UNKNOWN**이다.

Maps mobile SDK는 기본 dependency가 아니며 앱투앱도 V1 engine이 아니다. 표에 있다는 이유로 해당 비용을 V1 사용량에 자동 넣지 않는다. Local/route/embedded meter를 각각 계산한다.

**공개 단가≠driver당 원가.** request1건=session/GPS tick/reroute라고 확정 금지. SDK 내부 시작·주기요청·reroute·실패/retry·waypoint·모드 전환·동시모드 과금은 **F16: OPEN — VENDOR EVIDENCE REQUIRED**다. quota exhaustion 중 active navigation 유지 여부와 overage도 vendor 확인 전 UNKNOWN.

## 3. OpenAI 및 개발 인프라 가격 기준

아래는 당일 공식 모델/가격 관측을 유지하고 correction에서 pricing 본문을 다시 대조했다. USD/1M short-context Standard text tokens. Work 구독료와 production API를 혼동하지 않는다.

| 모델 | input | cached input | output |
|---|---:|---:|---:|
| gpt-5.6-luna | .20 | .02 | 1.20 |
| gpt-5.6-terra | 2 | .20 | 12 |
| gpt-5.6-sol | 4 | .40 | 20 |
| gpt-6-astra | 10 | 1 | 50 |

[공식 가격](https://developers.openai.com/api/docs/pricing). long context/cache-write/Fast/service tier를 독립 dimension으로 관리한다. 대상 regional-processing10% 가산, Sol 프로모션 “적어도2026-11-21까지”를 반영한다. 확정 종료일/계정 할인으로 오인하지 않는다.

| 음성/tool | 과금 기준 |
|---|---|
| mini-transcribe | 추정 $.003/min; 실제 token usage 별도 |
| realtime-whisper | $.017/min |
| mini-TTS | text input $.60/1M, audio output $12/1M |
| realtime-2.1 | audio in/cached/out $32/.40/64, text $4/.40/24 per1M |
| realtime-mini | audio $10/.30/20, text $.60/.06/2.40 per1M |
| GPT-Live | $.05/min session, 초단위 + backend/tool 별도 |
| Web Search | $10/1000calls + content tokens |

[Voice/tool pricing](https://developers.openai.com/api/docs/pricing), [TTS](https://developers.openai.com/api/docs/models/gpt-4o-mini-tts). Realtime token을 고정분당 요금으로 환산하지 않는다. 취소가 이미 생성된 비용을 환불한다는 가정 금지.

LOCAL/CODE는 deterministic 경로다. 현재 기본 text/reasoning 정책은 GPT-6 Luna/Sol/Astra이며 GPT-5.6 Luna/Terra/Sol은 legacy migration/fallback 평가 후보다. 모델 역할은 capability의 독점 구분이 아니므로 동일 과제의 성공률·p95·retry/승격·검색 fan-out 포함 원가로 검증한다(F19). 모델 권한·rate limit과 실제 routing 성능은 미측정이다.

Apple membership·Codemagic·AWS는 API variable cost와 별도 비용군으로 유지한다. 기존 관측의 Apple 연$99(지역별 상이), Codemagic M2 $.095/min/M4 $.114/min 및 eligible free500분은 계정 자격·실제 청구 확인 전 예산 확정값이 아니다. [Apple](https://developer.apple.com/programs/enroll/), [Codemagic](https://codemagic.io/pricing/). AWS는 region/request/duration/memory/DB/log/egress/secret별 산정이며 resource 생성 없음.

## 4. Cost-engine contract — invoice reconciliation

모든 필드는 **설계 제안**이다. vendor가 제공하지 않는 request/session/meter/invoice-line ID는 **nullable + missing_reason**으로 기록하고 만들어내지 않는다. 내부 생성 ID를 vendor ID처럼 취급하지 않는다.

| dimension | 필드 / 규칙 |
|---|---|
| 내부 식별 | event_id, attempt_id, logical_request_id, action_id, retry_of, schema_version; ingestion dedup |
| 사용자 집계 | driver_id_pseudonymous, navigation_session_id, platform; 가명 매핑 분리·접근통제 |
| 공급자/계정 | provider, account_id_reference/pseudonymous, org/project_ref, app_id, nonsecret_key_id, wallet_ref, environment, region |
| meter | sku, endpoint, billing_mode, usage_mode, provider_request_id, provider_session_id, provider_meter_id, original_unit, quantity |
| 시간 | event_timestamp_utc, billing_window, billing_timezone, quota_bucket, invoice_period; analytics_day_Asia_Seoul 별도 |
| AI | model_id/snapshot, service_tier, modality, uncached/cached/cache_write_input, output, audio_seconds/tokens, search_calls |
| price | price_version, effective_from/to, currency, FX_rate/source/date, tier, discount/region uplift/promo 적용 근거 |
| 금액 | gross_cost, free_quota_credit, contract_discount, adjustment, tax, payable_cost, reconciled_cost |
| 청구 증거 | invoice_reference, invoice_line_reference 또는 export_batch_ref, source_hash/version, quantity_unit, aggregation_key |
| 대사 품질 | reconciliation_status, allocation_method, unmatched_bucket, delta, delta_reason, evidence_ref, owner, closed_at |
| 성능·결과 | latency_ms, outcome, stream_final_usage_received, usage_completeness; timeout 비용도 잔존 가능 |

[OpenAI Costs API](https://developers.openai.com/api/reference/resources/admin/subresources/organization/subresources/usage/methods/costs)의 project/key/line_item 집계는 ASRA driver/session 귀속을 자동 해결하지 않는다. SDK meter export/API 제공 여부는 UNKNOWN이다. 없으면 vendor aggregate 대사와 driver 배부 추정을 분리한다.

### 산정·대사 절차

1. per-attempt usage를 원단위로 수집한다. duplicate ingestion은 제거하되 실제 retry는 별도 비용이다.
2. 적용 시점/통화의 공개·계약 요율로 gross_cost를 계산한다. reasoning 포함 total output을 다시 더하지 않는다.
3. account/app/mode quota bucket의 free_credit·discount를 적용한다. 각 운전자마다 무료량을 재발급하지 않는다.
4. 정의: payable_cost = gross_cost − free_quota_credit − contract_discount + adjustment + tax. adjustment는 signed 값, 세금/반올림/공급자 적용 순서는 invoice 규칙을 우선하고 근거를 기록한다.
5. vendor window·SKU·계정과 같은 기준으로 집계하여 invoice/export와 맞춘다. provider 단위를 임의변환하지 않는다.
6. 차이를 계량 누락/집계지연/retry/할인/세금/환율/credit 등으로 설명하고 unresolved delta를 남긴다.
7. invoice 총액이 맞아도 session attribution이 추정이면 allocated 상태를 유지한다. 미귀속 금액을 driver에 조용히 균등배부하지 않는다.

reconciliation_status 설계: ESTIMATED, ALLOCATED, PROVIDER_AGGREGATE_MATCHED, INVOICE_RECONCILED, DISPUTED, UNKNOWN. 세션별 정확도는 별도 attribution_quality로 관리한다. 원장에는 source usage·price·adjustment의 감사 흔적을 남기고 확정값을 무기록 덮어쓰지 않는다.

## 5. Driver/session/day/month 및 budget

request→session→driver/day→driver/month 합계를 제공하되 reported basis를 gross/payable-estimate/reconciled/allocated로 표시한다. 자정 넘는 session은 event시각의 analytics day로 나누고 invoice window와 혼동하지 않는다. active driver는 기간 내 유효 운행 session이 있는 distinct pseudonym으로 정의한다.

금액은 USD/KRW로 분리하고 FX/VAT·인프라 fixed 배부를 표시한다. 사용량 미수신은 0원이 아니다. non-content cost/error log에 음성·주소·좌표·원문을 넣지 않는다.

동시 budget은 reservation+settlement, retry reserve·예산 hot-key·backpressure를 고려한다. 비필수 AI 신규호출 제한은 active SDK 내비를 앱이 강제 중단하는 정책과 분리한다. 다만 앱 budget으로 vendor hard quota 차단을 예방했다고 보장할 수 없다. 운행 전 headroom·vendor exhaustion 정책을 G0로 확보해야 한다. 80%경고/100%비필수 제한은 후보이며 실제 금액 미설정이다.

## 6. Retention correction — F18/F21

이전 “usage30일/월13개월”은 확정 정책으로 사용하지 않는다. 원음/정밀궤적 durable OFF를 유지하면서 **non-content 대사 증거는 invoice 확정·분쟁주기·법정 의무를 고려한 별도 보관정책**을 정한다. vendor ID와 pseudonym을 최소화·분리한다. 위치정보 이용/제공사실 확인자료와 billing event는 같은 자료가 아니다. 법률 검토 전 보관일수·면제를 확정하지 않는다.

F18은 **OPEN — BILLING EVIDENCE REQUIRED**다. 필드 보완은 문서 교정 완료지만 실제 sample usage→invoice 대사와 SDK meter 가용성은 미검증이다.

## 7. Historical arithmetic check — NOT a forecast

아래 산술은 2026-09-20 GPT-5.6-era 관측 단가를 사용한 역사적 계산이며, 현재 GPT-6 model-policy 비용 기준으로는 위의 2026-09-23 delta를 사용해야 한다. 감사 흔적 보존을 위해 수치 자체는 유지한다.

1000 uncached input +100 output text:
Luna $.00032, Terra $.0032, Sol $.006, Astra $.015.
하루 Luna20+Terra5+Sol2=$.0344, 같은30일=$1.032.
산술은 검증됐지만 voice/search/map/navigation/AWS/retry/tax/FX 제외다. 운전자 총원가·수익성으로 보고하지 않는다.

## 8. Remaining evidence

G0: event 정의·실제 entitlement·quota exhaustion·export·계약.
C0: invoice/sample meter·차이 해소·세션 attribution quality.
F19 후속성능: 한국어 routing 정확도/latency/총비용 비교(Phase7 gate).
유료 scale 전 billing reconciliation은 필수이며 지금 아무 과금 시험을 실행하지 않았다.

Historical next task (superseded): Kakao G0의 미확인 billable event·좌표 변환·SDK 지원 범위를 공식 문서에서 추가 조사하고 항목별 증거표에 반영한다. 문의는 발송하지 않는다.

## 9. Phase1 milestone 1 usage

No Kakao/OpenAI/AWS production API or paid cloud build was executed. Android GitHub Actions and an unsigned Codemagic workflow were prepared; actual run minutes and charges are not yet observed and are not reported as zero. No SDK billable event was generated by this Work task. KNSDK is not pinned or initialized.

Historical next task (superseded): Sync D:\ASRA with main and run powershell -ExecutionPolicy Bypass -File .\scripts\verify-phase1-foundation.ps1, then return the complete output.
