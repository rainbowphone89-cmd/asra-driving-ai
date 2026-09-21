# PHASE 5 FUEL — G3-S Operating Source Feasibility Evidence

> D-041 update: G3-S remains OPEN / qualified source NONE. Positive operating evidence is non-blocking only for the bounded ordinary unknown-operating flow in [G3 §17](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md#17-d-041--bounded-v1-operating-availability-applicability-decision). Historical universal-blocker wording below is superseded for that branch. Source facts and qualification criteria are unchanged.

Date: 2026-09-21 (UTC)
Inspected main: `0cd6ea18ba178217c9df167b496af9887009b528`
Scope: existing **G3-S source feasibility/authority only**.
Verdict: **OPEN — qualified source NONE**.
Public-document research is complete for this work; live gate closure is not complete.

## 1. Decision and limits

No reviewed source establishes the complete chain from an accountable station/service operator to a usable, station-specific schedule **and** current temporary closure/maintenance/reopening/exception evidence. This is a bounded finding about inspected public evidence, not proof that no private or unpublished Korean source exists.

Administrative licensing status, a map listing, facility presence, a recent price and a published regular schedule cannot substitute for actual fuel-service availability. An inaccessible page is UNKNOWN, not proof of absent data. Search snippets are discovery leads only and never operational evidence. No station is declared open or closed by this dossier.

A narrower operator-owned source could eventually qualify for an explicitly enumerated station/product domain; nationwide coverage is not a prerequisite to a scoped source qualification. Missing coverage must stay unknown outside that domain. A brand's logo alone does not establish authority over franchise operations.

G3-S stays an existential blocker to a positive fuel scenario. G3-R/I/C/O/F/A remain separately OPEN; even closing source feasibility later would not verify OPEN_NOW or OPEN_AT_ARRIVAL.

## 2. Method and provenance

Read MASTER → PHASE MODEL PLAN → CURRENT_HANDOFF → LIVE GATE SEQUENCING AUDIT → G1-A dossier → G3 operating contract → G7/G8 contracts at the inspected main. Read repository tree, decision history and CI workflow. No AGENTS.md is present in that tree.

Evidence below comes from publicly accessible official documentation/catalogue pages, reviewed on the date above. “Verified document” means its published content was inspected, not that its API was invoked or its business claims independently audited. Catalogue modification/crawl/retrieval dates are not station observation times. No account/key application, vendor contact, scraping, live data API call, secret access, AWS inspection/mutation, Android change or provider activation occurred.

## 3. Candidate / authority / closure matrix

| Candidate and official reference | Authority and station-level scope | Schedule versus operational state | Access and temporal evidence | G3-S closure potential |
|---|---|---|---|---|
| KNOC Opinet standard station APIs: [detail specification](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1) | KNOC station identity/facility/product-price record; station ID exists | Inspected return-field table contains neither a fuel-service calendar nor temporary closure/reopen events. MAINT_YN describes maintenance **facility existence**, not maintenance downtime. TRADE_DT/TM belong to price records | Documented XML/JSON authenticated API; no operating-state event time, cadence or exception completeness in this specification | **Not sufficient as documented**; detail/price evidence must not be reinterpreted |
| KNOC premium/custom provision: [official API catalogue](https://www.opinet.co.kr/user/custapi/custApiInfo.do) | Catalogue distinguishes general, premium and separately negotiated custom provision; actual custom operating coverage/owner delegation unknown | Listed premium categories concern basic station data, changes and prices; no documented operational feed identified | Custom provision is a documented enquiry path, not proof that the requested dataset exists. ASRA has no operating-source grant or wire evidence | **Unproven**; useful official clarification path only |
| MOIS/local-government petroleum-sales licensing: [API catalogue](https://www.data.go.kr/data/15155253/openapi.do) | National aggregation of local-government permits, including stations and other petroleum sellers; authority is administrative licensing | Permit date/business status/name/address described. Administrative “영업상태” does not certify pumps are serving now; no documented complete downtime/reopen/schedule semantics | REST JSON/XML, application required; API catalogue supplies no qualified station operational observation interval | **Insufficient for positive operating evidence**; possible future administrative cross-check only, after identity/effective-time qualification |
| Same administrative family: [national standard dataset](https://www.data.go.kr/data/15155689/standard.do) | Standardized local-government petroleum-sales records; rows must not be counted as active fuel stations | Licensing population, not a live fuel-service event inventory | CSV; “수시” update label gives no maximum observation/reporting delay or exception completeness | **Insufficient**; file refresh cannot imply operational freshness |
| Korea Expressway Corporation: [station price/company API catalogue](https://www.data.go.kr/data/15076636/openapi.do) | Expressway service-area station/company/product-price scope, not all Korean stations | Catalogue describes location/operator/brand/prices; no complete current closure/reopen or holiday calendar evidenced | Linked XML/JSON API. Catalogue update/realtime wording does not establish pump-status observation semantics, event ordering or bounded exception delay | **Insufficient as documented**; operator relationships may be a future enquiry route, not an approved source |
| SK official [Enclean](https://www.enclean.com/) and its [station-network link](https://www.skenergy.com/business/networkgas) | Official brand/service website; per-franchise operational delegation not established | Public finder link exists; inspected destination redirected to corporate page. Customer-service office hours must not become station hours | No machine operating feed/schema/rights/complete exception stream established by reviewed pages | **UNKNOWN**; public website access is not provider entitlement |
| S-OIL [reviewed finder](https://www.s-oilbonus.com/smap/A-Smap-HB-001) | Page is a gift-certificate sales-location finder | Sales-location listing does not establish fuel-service schedule or live operations | No qualifying operating feed established; do not label this page a complete S-OIL station-hours API | **UNKNOWN**; no conclusion about nonpublic operator systems |
| GS [official service site](https://www.gscenergyplus.com/) (redirect from kixx.co.kr); HD [official card site](https://www.oilbankcard.com/) | Official branded public sites; station/operator delegation not verified | Readable response did not expose usable operating fields | Dynamic/unreadable content in this review; no scraping or undocumented endpoint probing | **UNKNOWN**, access limitation rather than proven absence |
| Direct operator lead: [광신 station page](https://www.kwangsin.com/outpage/business01_02.html) | Search-index lead suggests a directly operated station page; full body could not be retrieved (502) | Indexed schedule/staff-service wording is **not adopted as a verified schedule**; no closure/reopen stream established | Page retrieval failed; publisher ownership scope, effective time, exceptions, access and rights need primary evidence | **Unqualified lead only**; cannot select this as an authoritative feed |
| Kakao [Local REST specification](https://developers.kakao.com/docs/ko/local/dev-guide) | Local POI identity/category/address/coordinate/search results | Documented place result fields do not provide the required operating schedule/live exception evidence | place_url is a link, not a grant to extract map UI/private hours data | **Insufficient under inspected public API contract** |

A government register may eventually provide an authoritative administrative negative fact. It still cannot be converted into a verified temporary operational closure without matching subject, effective-time and service semantics. This work does not qualify even that negative evaluator.

### Public document access limits

- [Korea Expressway data portal](https://data.ex.co.kr/) was readable; its catalogue navigation/detail access failed in this review. The public-data catalogue row above is the evidence actually used.
- [LOCALDATA](https://www.localdata.go.kr/) was not retrievable; the accessible MOIS catalogue is the verified administrative source.
- Old DEF/urea-supply discovery leads [API 15095040](https://www.data.go.kr/data/15095040/openapi.do) and [file 15094782](https://www.data.go.kr/data/15094782/fileData.do) did not provide a usable current official body here. Blog reproductions, old station counts/cadences and claims of discontinuation are not adopted. DEF sales/stock would not by itself prove diesel-pump service.
- No review claims an exhaustive inventory of all private operator systems, complete nationwide station coverage, or provider willingness to contract.

## 4. Rights, entitlement and cost boundary

| Source class | Commercial / display | Cache / derived use | Cross-provider join | Actual ASRA access / cost |
|---|---|---|---|---|
| Opinet standard/premium/custom | Catalogue includes source attribution and prior agreement/permission for commercial/profit use; an operating dataset's license is not established | Operating-data cache/retention/derivation rights UNKNOWN | UNKNOWN; station IDs do not confer join permission | No operating entitlement. General/premium/custom conditions differ; custom operating price is UNKNOWN, not zero |
| MOIS API | Catalogue explicitly labels free and unrestricted permission scope; record this positive public license evidence for that dataset | Broad dataset permission label is present; it does not supply absent operational observations or an SLA | Its label is not a license for the other side of a Kakao/Opinet join; combined-purpose rights review remains OPEN | No application made. Free catalogue price is not zero integration/cloud cost |
| Expressway price/company API | Catalogue explicitly labels free and unrestricted permission scope for this dataset | Same bounded license finding; no rights established for a hypothetical separate operating stream | Other-provider restrictions remain independent | No application. Operating-stage access has review; no custom operating offer or cost established |
| Brand / direct-operator public web | Public visibility does not establish commercial reuse or authority over every franchise | Machine extraction/cache/derived operation claims not granted in reviewed evidence | UNKNOWN | No feed agreement or access grant. All unquoted contract costs UNKNOWN |
| Kakao Local/map-linked data | Existing API documentation does not establish rights to obtain an unlisted operating feed from map UI | Do not inherit map UI/private-data rights from Local API access | Applicable exact product/purpose terms remain G7 review | No new application, credential or API use |

These findings preserve G3-R and G7 rights/legal/cost gates. An explicit public license should not be erased as “unknown”; equally, permissive licensing of the wrong dataset cannot close source adequacy. No legal approval or private entitlement is inferred.

## 5. Exact missing closure evidence

A candidate must supply a reviewable, source-owner-backed dossier containing:

1. **Authority and scope:** legal/publishing owner, accountable station operator or documented delegation, exact covered station incarnation/service/product domains and exclusions. Name similarity or brand membership is insufficient. Stable source IDs must be available for later G3-I/G4 binding.
2. **Actual publishing/access method:** identified API/feed or other permissioned structured publishing method; versioned schema and owner-supplied redacted examples. A public finder, sales brochure, custom-API option or agreement to discuss does not establish the data.
3. **Separate semantics:** regular fuel-service schedule versus staffed assistance, shop/car-wash/repair facility hours; holiday/overnight exceptions; temporary full/partial outage, maintenance, reopening, supersession and unknown state. An express 24-hour claim alone is not exception completeness.
4. **Time provenance:** source observation/report/effective times and timezone/precision, update cadence and bounded reporting delay if offered, expiry/heartbeat/sequence/correction behavior, backfill handling and explicit meaning of no event. Publication/retrieval time cannot substitute for observation time.
5. **Completeness/coverage:** what events operators must report, how missing or disconnected stations are exposed, whether reopen events revoke earlier closures, product-specific scope and material exclusions. Absence of a closure message is not affirmative availability unless justified by a qualified completeness policy.
6. **Rights and feasibility:** official terms or written response identifying available commercial/display/cache/derived/join permissions, attribution/retention restrictions, entitlement procedure, known/unknown quota and costs. Separate G3-R/G7 approval remains required before use.

Owner documentation and redacted examples can establish feasibility without production traffic. Later semantic/freshness/binding qualification and live observations remain separate acceptance evidence. No numeric TTL, lag, safety margin or universal service interval is approved here. Contradictory, undocumented or unbounded critical fields keep the gate OPEN.

## 6. Selection and closure comparison

**Selected qualified source: NONE. Closure verdict: OPEN.**

- Public machine-readable government sources are discoverable, but the inspected data concerns prices/identity or licensing rather than the needed operational truth.
- An actual operator-origin publishing source is the closest authority model **in design**, but no reviewed candidate has supplied the complete provenance/access/exception dossier.
- KNOC's documented custom-provision channel is a bounded next clarification target because it can answer whether such operational data is held/provided. This is a choice of an **enquiry target**, not a selected data provider, promise of availability, entitlement approval or gate closure.
- If its answer is negative or narrower than required, preserve NONE/OPEN. Do not silently replace operational evidence with administrative status, schedule-only inference or geometric/model fallback.

## 7. Prepared evidence request — NOT SENT

Target: the official custom-API enquiry channel listed in the Opinet catalogue. No recipient address is guessed, no message is sent and no account/application is created.

Proposed subject: ASRA — 주유소별 실제 연료 서비스 운영 데이터 제공 여부 확인 (신청 전 기술자료 문의)

Proposed body:

대한민국 주유소별 실제 연료 서비스 스케줄과 현재 임시폐쇄·정비·재개·휴무 예외를 검증할 수 있는 원천자료의 제공 가능 여부를 확인하고자 합니다. 가격·인허가 상태·경정비 시설 보유 여부와는 구분된 운영 데이터가 필요한 상황입니다. 계정이나 인증키 발급 신청은 아닙니다.

해당 데이터를 보유·제공하시는지, 그렇다면 원천 운영자와 수집 권한, station/service/product별 커버리지 및 제외 범위, 공식 필드 정의와 비식별 예시, 정규 스케줄과 임시 예외·재개 이벤트의 구분, 관측/보고/효력 시각과 갱신·누락·정정 처리 기준을 확인할 수 있는 자료를 부탁드립니다. 공개 API가 아닌 별도 제휴 데이터인 경우 접근 절차와 제공 범위를 알려 주십시오.

상업적 서비스 표시, 캐시/보관, 파생 비교 및 다른 지도/경로 provider와의 station identity 연결에 적용되는 이용조건, quota 및 비용 조건도 확인하고 싶습니다. 제공하지 않는 항목은 미제공 또는 확인 불가로 구분해 주시면 됩니다. 실제 키·비밀값이나 고객 위치·경로 데이터는 보내지 말아 주십시오.

A reply must be attributable to the provider and bound to the dataset/version. A sales statement without field semantics does not close G3-S. Agent can handle preparation, approved delivery and evidence analysis; only permission to communicate externally or accept terms is a user decision. No manual copy/paste request is made.

## 8. Preserved state and verification

G1-A remains CLOSED only for the documented physical Kia YP 2.2 diesel display scope. G1-B..G remain OPEN; registry EMPTY and REACHABILITY UNKNOWN/UNVERIFIED. G2–G8 offline engineering and toilet/FUEL-01/FUEL-02 CLOSED PASS are untouched. All live fuel providers/registries remain DISABLED; recommendation/confirmation/navigation remain disabled. No new gate is created.

GitHub CI [35605214142](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35605214142) was rechecked completed/success at `c2cf8f7b5add4353b8cae2c394a5dc7bcd14e969`; comparison to inspected main contains docs only. Existing recorded backend 439 PASS/0 FAIL and Android regression/build evidence are preserved, not rerun. Current workflow excludes docs-only changes; no new CI/device/live PASS is claimed.

This work creates no resource or cost commitment. Existing AWS charges can continue; account-wide cost is not asserted zero. No AWS state was reverified by this source-only research.

## Send approval status

The user initially approved one outbound enquiry, but interrupted before transmission to question whether it is necessary. Transmission is therefore on HOLD.

Official Opinet contact evidence identifies `price@knoc.co.kr` as the data/API enquiry email. The prepared subject/body in §7 is retained as an unsent draft. Prior approval is not current permission to send. Approval does not authorize account/key application, contract acceptance, provider calls or implementation.

Actual transmission has **not occurred**. Status remains **HOLD**; connector availability does not authorize sending. New explicit user approval is required. Under D-041 the enquiry is not a prerequisite to the bounded ordinary flow; it may still help qualify future operating claims. G3-S remains OPEN / qualified source NONE.

## Architecture reassessment — D-041

The [G3 contract §17](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md) records the current bounded applicability decision, primary-source evidence, failure model, independent NOW/ARRIVAL policies, negative/conflict vetoes and disclosure/consent requirements. Public source limitations do not themselves mandate a universal navigation prohibition or prove navigation safe.

No source was qualified. No gate closed: the inventory remains 58 OPEN. Existing code and all live switches remain unchanged. Historical research snippets/inaccessible-source leads in this dossier are not decision evidence for D-041. No new contact, entitlement, API call or cost commitment.

## NEXT EXACT TASK

**GPT-5.6 Sol Medium — 기존 G3/G8 범위에서 순수 offline operating-applicability/disclosure policy core와 §17.7 contract tests만 구현·CI 검증.** 기존 G3 evaluator·Android·model schema 1.3·endpoint·AWS·live registry는 변경하지 않는다. 모든 결과는 execution_authorized=false이며, 실제 recommendation/confirmation/navigation은 DISABLED 유지. 한국석유공사 문의는 HOLD; 새 명시적 승인 없이 발송 금지.

STOP.
