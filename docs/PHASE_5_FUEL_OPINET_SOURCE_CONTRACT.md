# PHASE 5 — FUEL-G2 Opinet Source & Evidence Contract v1

## D-052 — authenticated nearby discovery wire captured; bounded G2 source path ready for G4

User-run sanitized live discovery probe completed using the issued general/free Opinet key and empirically qualified request parameter `code`.

Observed `aroundAll.do` results at the official documentation example KATEC point:

### B027
- HTTP 200
- station count: 54
- rows with `UNI_ID`: 54
- first-row fields: `DISTANCE,GIS_X_COOR,GIS_Y_COOR,OS_NM,POLL_DIV_CD,PRICE,UNI_ID`
- `DISTANCE` present
- `PRICE` present

### D047
- HTTP 200
- station count: 54
- rows with `UNI_ID`: 54
- first-row fields: `DISTANCE,GIS_X_COOR,GIS_Y_COOR,OS_NM,POLL_DIV_CD,PRICE,UNI_ID`
- `DISTANCE` present
- `PRICE` present

No secret, raw payload, station names, coordinates or prices from the live response were retained in Git/docs.

### Bounded status

For the first DEV Fuel evidence path, the tested general-key source now has real positive wire evidence for:
- authenticated nationwide-average access,
- authenticated station detail,
- authenticated nearby discovery,
- D047 requested-product discovery,
- D047 detail product row,
- exact observed success fields,
- ambiguous-empty negative behavior.

This **closes the bounded G2 live source/wire readiness needed to start G4 identity qualification**. It does not close:
- G2-R production/commercial/cross-provider rights,
- global quota reset/burst/accounting semantics,
- G5 price freshness/basis,
- G3 operating status,
- G4 cross-provider identity/entrance,
- any Android/provider runtime activation.

`DISTANCE` from Opinet remains provider search distance, not road distance or detour.

The serial blocker now moves to G4: prove how an Opinet station subject `(UNI_ID, address, KATEC point)` maps to a unique Kakao place and then to a qualified vehicle entrance/route target.

## D-051 — negative Opinet wire fixtures captured; empty JSON is auth/data ambiguous

User-run sanitized negative probes completed with no secret exposure.

Observed with **valid issued key + deliberately nonexistent station ID** on `detailById.do`:
- HTTP 200
- top-level key: `RESULT`
- RESULT key: `OIL`
- OIL count: 0

Observed with **dummy invalid key** on `avgAllPrice.do`:
- HTTP 200
- top-level key: `RESULT`
- RESULT key: `OIL`
- OIL count: 0

The wire shape is therefore identical for at least these two semantically different conditions. The provider does not expose a distinguishable auth/error code in this observed JSON path.

### Frozen runtime rule

For the qualified JSON adapter:
- **Positive structural witness** is required for SUCCESS: expected endpoint payload plus expected station/product rows under the tested live `code` credential parameter.
- `HTTP 200 + RESULT.OIL=[]` is **AMBIGUOUS_EMPTY**, not authenticated EMPTY, not "station does not exist", not "product absent", and not "auth success".
- `AMBIGUOUS_EMPTY` must fail closed as UNKNOWN/UNAVAILABLE for evidence purposes and cannot satisfy REAL_PLACE, FEATURE_MATCH, PRICE, OPEN or REACHABILITY.
- No retry/key guessing, alias fallback or negative business inference is allowed from this shape.
- A positive detail response with `PRODCD=D047` may satisfy only the provider-listed diesel FEATURE_MATCH predicate once its station identity is independently qualified by G4.

### G2-W status

The **avg/detail JSON success + negative/ambiguous-empty wire behavior is CLOSED PASS for bounded DEV decoder semantics**:
- live success fixture observed,
- live valid-key nonexistent-subject fixture observed,
- live invalid-key fixture observed,
- actual OIL_PRICE multiplicity and field names observed,
- D047 observed in authenticated success.

The selected first Fuel path still requires one authenticated `aroundAll.do` discovery success with `code` before the live source discovery portion is considered ready for G4 candidate qualification. Public docs specify nearby response fields, but the earlier `certkey` probe yielded only an empty array and does not qualify the current live discovery path.

G2-E remains globally OPEN beyond the bounded DEV entitlement slice because quota reset/burst/account/error semantics are not fully qualified. G2-R remains OPEN for production/commercial/cross-provider rights.

## D-050 — authenticated Opinet live success wire captured; docs/service credential-name divergence recorded, 2026-09-22

User-run sanitized probes produced the first real authenticated Opinet evidence for ASRA's issued general/free key.

### Live evidence obtained

Using `avgAllPrice.do?out=json&code=<issued-key>`:
- HTTP 200
- RESULT.OIL count = 5
- product codes = `B027,B034,C004,D047,K015`
- `D047` present

Using `detailById.do?out=json&id=A0010207&code=<issued-key>`:
- HTTP 200
- one station record
- three `OIL_PRICE` rows
- product codes = `B027,B034,D047`
- `D047` present
- observed price-row fields exactly: `PRICE,PRODCD,TRADE_DT,TRADE_TM`

No key value, raw station payload, price amount, address or coordinate was retained in Git/docs.

### Credential parameter divergence

Current public Opinet documentation still names the credential request parameter `certkey` for the same endpoints. However, live ASRA probes with the issued key showed:
- `certkey=<issued-key>` produced HTTP 200 JSON with `RESULT.OIL=[]`;
- `code=<issued-key>` produced the expected authenticated product data.

Therefore the production adapter must treat **`code` as the empirically qualified live credential parameter for this issued general API service**, while recording the public-document `certkey` mismatch as a provider-contract divergence. Do not silently switch between aliases.

This divergence also proves a critical failure rule: **HTTP 200 + valid JSON + empty OIL is not authentication success.** A future adapter must require endpoint-specific positive structural evidence for an authenticated-success classification and must not translate empty OIL into "no stations/products exist" when credential validity is unproven.

### Gate status after D-050

- **G2-E bounded DEV entitlement evidence: CLOSED PASS for the issued key + tested general endpoints only.** The issued key successfully accessed authenticated general API data. This does not establish production/commercial rights, reset/burst/error accounting, premium access or every endpoint.
- **G2-R: OPEN.** External beta/commercial/cross-provider rights remain unresolved.
- **G2-W: PARTIAL / still OPEN globally.** Authenticated success JSON and exact D047 product-row shape are now real evidence. Still missing: one valid-credential empty/missing-subject fixture and a deliberately invalid/revoked-auth or documented provider-error fixture under a safe test procedure, plus final pinned decoder/error semantics.
- For the D-045 first DEV Fuel path, D047 presence in an authenticated current detail response can satisfy only **OPINET_LISTED_DIESEL_PRODUCT** / FEATURE_MATCH for that Opinet station. It does not prove stock, opening, successful refuelling or reachability.

Official public docs continue to document D047 as diesel and `OIL_PRICE.PRODCD/PRICE/TRADE_DT/TRADE_TM`; live wire evidence now confirms those fields in JSON for the tested issued key.

No runtime adapter, backend endpoint, Android wiring or Fuel execution was enabled.

## D-049 — Opinet credential READY; authenticated wire probe pending one local AWS-origin call

The user completed secure key entry. The dedicated secret `asra/fuel/opinet/dev` was checked and contained a non-empty key. Its metadata state was normalized in-place to `credential_state=READY` without returning or logging the key.

No key value appears in Git/docs/chat output.

An attempt to perform the authenticated Opinet HTTP probe from the connected AWS Core sandbox was blocked because that sandbox permits AWS API calls through `call_boto3` but not arbitrary outbound HTTP. A proposed ephemeral-Lambda probe was also blocked by the tool safety layer. Do not bypass these controls by extracting the key.

Therefore:
- **credential storage readiness = PASS** for the bounded secret-onboarding step;
- **G2-E remains OPEN** until one authenticated Opinet request succeeds with the issued key;
- **G2-W remains OPEN** until sanitized real wire evidence is captured;
- **G2-R remains OPEN** for production/commercial/cross-provider rights.

The next unavoidable step is one AWS CloudShell command that reads the secret internally, calls the official Opinet detail endpoint for the documented sample station ID, discards raw payload after local parsing, and prints only sanitized structure/product-code evidence. The command must never echo the key.

## D-048 — dedicated Opinet DEV secret shell created, credential value pending user entry

User confirmed the Opinet general/free API Key has been issued.

A dedicated AWS Secrets Manager secret shell was created in `ap-northeast-2` under the non-model namespace:

`asra/fuel/opinet/dev`

Initial stored structure is intentionally nonfunctional:

```json
{
  "OPINET_API_KEY": "",
  "credential_state": "PENDING_USER_ENTRY"
}
```

The secret is not referenced by the model-interpreter Lambda, not exposed to Android, and not connected to any Fuel endpoint/provider client. No Opinet call can originate from this change.

Security decision:
- keep Opinet credential separate from `asra/model-interpreter/dev`;
- never put the key in Git/docs/chat/logs;
- future provider runtime gets only this provider secret, while the model runtime must not read it;
- secret readiness requires the user to replace the placeholder securely in AWS Secrets Manager with the issued key and `credential_state=READY`.

G2-E remains OPEN until the actual secret is present and a separately authorized authenticated provider probe proves issued entitlement works. G2-W remains OPEN until sanitized wire fixtures are captured. G2-R remains OPEN for production/commercial/cross-provider rights.

AWS mutation in this step: one Secrets Manager secret resource created. No Lambda/env/IAM/API Gateway/DynamoDB/provider activation change.

## D-047 — G2-E/R/W bounded source evidence review, 2026-09-22

Reviewed authoritative project baseline: `2399bd37da3b62bf935d2cb28368912faec8faaa`.

### Verdict

- **G2-E entitlement: OPEN.** Opinet's current public service page states that general API use requires a KNOC-issued Key; the general path is free, auto-approved with immediate key issuance, and documented at 300 calls/day. No ASRA-issued Opinet key, entitlement record, account-specific terms, quota/reset/burst/error evidence or Opinet configuration is present in the current repository/AWS metadata.
- **G2-R rights: OPEN.** Public Opinet copyright/member terms do not establish production/commercial/cross-provider rights for ASRA. They require prior consent/arrangement for commercial use or monetized benefit and prohibit unauthorized copying/distribution/commercial use. A future private DEV probe must remain noncommercial, nonredistributed and narrowly transient; that is not external-beta/production legal clearance.
- **G2-W wire/product: OPEN, with public semantics materially narrowed.** Official nearby search requires `prodcd` and documents `D047=경유`. Official station detail returns repeated `OIL_PRICE` records with `PRODCD`, `PRICE`, `TRADE_DT`, and `TRADE_TM`. This supports a bounded future fact: **"the authenticated current Opinet response listed D047 for this station"**. It does not prove current stock, pump operation, successful purchase, or OPEN_NOW/OPEN_AT_ARRIVAL.
- Full G2-W still requires an **authorized sanitized real success/empty/error wire fixture** from the actually issued key, because public documentation advertises XML/JSON but does not prove the chosen authenticated wire envelope, multiplicity/error semantics or all actual spellings. The public XML example itself uses `POLL_DIV_CO` while the field table names `POLL_DIV_CD`, so live decoder qualification cannot be inferred from documentation alone.

### Official source semantics relevant to FEATURE_MATCH

Selected first-test product is DIESEL / `D047`.

1. `aroundAll.do` requires a product code and can discover stations under `prodcd=D047`; its distance is provider geometric/search distance, not driving detour.
2. `detailById.do` binds the observation to provider station `UNI_ID` and may return an `OIL_PRICE` row whose `PRODCD=D047`.
3. Opinet explains that station product selling-price data is collected from card-terminal product unit prices or direct seller reporting and published into the Opinet database.
4. Published update timing says card-terminal price data is reflected at 01:00, 02:00, 09:00, 12:00, 16:00 and 19:00; direct website/ARS reports are reflected immediately after input/modification.
5. Therefore D047 presence in an authenticated current detail response can later support **provider-listed diesel product compatibility**. `TRADE_DT/TM` remains the provider's reported price reference and must not be converted into a stock/opening guarantee. No arbitrary product TTL is approved here.

A missing D047 row remains UNKNOWN for the selected station, not proof that diesel is permanently unavailable. A recent D047 row is stronger product-listing evidence but is not a fuel-stock sensor.

### Current ASRA entitlement/configuration inspection

Read-only AWS inspection in `ap-northeast-2` found:
- one Lambda: `asra-model-interpreter-dev`, Active / update Successful;
- environment **names only**: `ASRA_LUNA_MODEL`, `ASRA_SECRET_ARN`, `ASRA_TERRA_MODEL`;
- one Secrets Manager metadata entry: `asra/model-interpreter/dev`;
- no SSM parameters;
- one stack: `asra-model-interpreter-dev`.

No secret value was read. No Opinet-named resource/configuration was found in that scoped runtime inspection. Repository source also contains only the disabled offline Opinet contract core and no live HTTP client/key resolver/route.

### Exact missing evidence

**G2-E:** actual issued general API entitlement/key plus the issued/account terms applicable to nearby+detail; bounded quota/account semantics sufficient for the first DEV flow.

**G2-R:** rights disposition for the actual intended scope. Private internal DEV evidence acquisition can be kept noncommercial/transient, but external beta/commercial use, redistribution/display and cross-provider derived use must not be claimed permitted without applicable approval/terms evidence.

**G2-W:** credential-safe authenticated fixtures for the pinned output format: one success with a D047 row, one empty/missing-product case, and one provider error/auth failure; record exact envelope/field spellings and sanitize key/location/raw private values from Git.

### Smallest next action — exactly one

**Obtain one Opinet general/free API key through the official free API application flow.** This is now the first unavoidable user-authenticated action because the official page requires login/membership and ASRA has no existing entitlement. General API application is publicly described as auto-approved with immediate key issuance.

Do **not** paste the issued key into chat or commit it. Key acquisition alone does not close G2-R production/commercial rights and does not authorize live Fuel activation. After issuance, the next task will be secure secret onboarding plus a separately authorized minimal sanitized wire probe; no such probe is performed here.

No Android/backend implementation, provider call, account application, key issuance, terms acceptance, AWS mutation, secret-value read or live activation occurred in D-047. Existing G2-A offline PASS and all recorded CI/physical evidence are unchanged.

## FUEL-G7 cloud-boundary refinement — 2026-09-21

[FUEL-G7 cloud/provider contract](PHASE_5_FUEL_CLOUD_PROVIDER_CONTRACT.md) now freezes operation-level minimization, model/provider separation, secret/auth/rights/quota/retention/cost boundaries. Live acceptance remains OPEN; existing G1–G6 semantics and offline PASS are preserved. No implementation or provider activation here.

Opinet nearby requires only the justified search point/scope/product; ID detail needs no current location. G7 does not license durable cache/cross-provider join or infer account reset/burst/free commercial rights. Timeout/uncertain attempts consume reserved account budget; no process-local quota. The wider future Routing data flow is separate from the original Opinet-only proxy scope.


## Continuity — FUEL-G5 design, 2026-09-21

[FUEL-G5 price qualification contract](PHASE_5_FUEL_PRICE_QUALIFICATION_CONTRACT.md) specializes §§6–8 and price update/coverage rules. Official reference-time labels/cadence still do not certify source event, timezone, unchanged-price behavior or freshness. Normal-price publication context does not automatically qualify every endpoint/product payment/service basis.

G5 separates per-candidate ceiling truth from request-level completeness, retains G2's conservative complete-coverage gate for initial price-constrained recommendation, and freezes full basis/revision/time checks. G2-A's existing simple helpers/tests remain preserved offline scaffolding; they are not live G5 certificates. No transport, numeric policy or runtime wiring change. Follow CURRENT_HANDOFF only.


## Continuity — FUEL-G4 design, 2026-09-21

[FUEL-G4 station identity contract](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md) now specializes cross-provider identity, address equivalence, qualified CRS/control points, vehicle entrance/directed approach and revision binding. Existing offline core and CI PASS remain unchanged. G4 design does not qualify a real station association: all live sources remain DISABLED, numerical spatial/time policies unapproved and G1 registry EMPTY. Apply G4's dependency contract before any future live price/operating/route association. Prior implementation descriptions below retain their historical scope; CURRENT_HANDOFF owns the only active next task.


## Continuity — FUEL-G3 design, 2026-09-21

Section 14's FUEL-G2-A offline implementation/42-case CI PASS is preserved. [G3 availability contract](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md) now specializes opening/arrival evidence and their separate source gates. Selected Opinet APIs were rechecked: no documented operating-hours/current-open field qualifies G3. Premium/custom offerings are not proof of such entitlement.

No source transport, Opinet settings, price semantics or G2 executable code changes. Runtime provider stays DISABLED and all existing live gates remain OPEN. Prior next-slice descriptions are historical; follow only CURRENT_HANDOFF.


Date: 2026-09-21
Inspected main: ae6e814d1cf627a9fa80b13454adfdcaaa76b476
Status: **DESIGN FROZEN / FUEL-G2-A OFFLINE CORE CI PASS / LIVE ENTITLEMENT AND EVIDENCE GATES OPEN**
Design role: Astra Medium per phase execution plan; this document is not model-execution attestation.

## 1. Scope and preserved boundary

This specializes the provider/identity/price parts of [FUEL architecture](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md). Preserve generic RESOLVE_SCENARIO, Evidence Broker, toilet/FUEL-01/FUEL-02 CLOSED PASS and [G1 policy](PHASE_5_FUEL_REACHABILITY_POLICY.md). FUEL-02 runtime registry remains EMPTY; actual REACHABILITY stays UNKNOWN/UNVERIFIED.

This Work changes documentation only. No Android code, proxy, infrastructure, account/key application, paid subscription, provider request with credentials, recommendation, confirmation or KNSDK fuel navigation. Public documentation availability is not authenticated API success or ASRA entitlement.

Conventions: **DOCUMENTED** = official public source; **DESIGN** = ASRA requirement; **OPEN** = evidence not established. Frozen interfaces do not silently close OPEN gates.

## 2. Official source inventory and entitlement

### Public findings

| Topic | Verified public statement and limit |
|---|---|
| Delivery / plans | Opinet publishes general and premium API families. General is free, 300 calls/day; premium paid, 1,500/day, with possible agreement-based support. General website application is described as auto-approved with immediate key issuance; premium needs agreement/key issuance and up to three registered client-server IPs. No ASRA entitlement demonstrated. [Service page](https://www.opinet.co.kr/user/custapi/custApiInfo.do) |
| Application access | Apply → issued key → API use. The key-issuance link currently leads to general-user login. No application submitted or key page read after login. [Procedure](https://www.opinet.co.kr/user/custapi/openApiIntro.do), [application entry](https://www.opinet.co.kr/user/custapi/openApiNew.do) |
| Wider data offering | Premium covers bulk station basics, recent changes and regional bulk prices. It is not selected for the first slice. [Service page](https://www.opinet.co.kr/user/custapi/custApiInfo.do) |
| Rights | Published copyright notice requires prior arrangement/permission for monetized use and attribution; blanket caching/redistribution/join permission is not established. [Published policy](https://www.opinet.co.kr/user/custapi/custApiGruide.do) |
| Public-data catalogue | The nationwide-average dataset is a LINK API with its own free/unrestricted-use catalogue label. That dataset is not a station-specific price or a universal license for all Opinet services. [Catalogue](https://www.data.go.kr/data/15150932/openapi.do) |

Earlier docs combined plan/IP facts too broadly: the current service page explicitly attaches IP checking to **premium**. Do not assume a general key requires fixed egress, or assume it never does under issued conditions. Likewise, older 1,000/day references are not adopted. This is a documentation precedence correction, not an account-specific approval.

### Entitlement contract (DESIGN)

A future server configuration must identify provider, environment, entitlement/terms version, permitted endpoints/products/purpose, permitted end-user display, attribution, cache/retention, cross-provider use, quota scope/reset/timezone, burst/concurrency limits and any IP restriction. Secret references are separate from these nonsecret terms.

The selected acquisition path is a general Opinet key for nearby+detail, subject to its issued terms. Login, identity information, acceptance and secret entry remain human-only when an application task is later authorized. Automated approval on the public page does not certify ASRA commercial rights. No outreach or agreement acceptance is authorized by this design.

Public pages reviewed do not establish per-second rate limits, concurrency, daily reset zone, whether endpoints/environments aggregate against a key/account, failed-call charging, or exact provider error-code behavior. These remain OPEN. Do not interpret 300/day as 300 per user or derive a burst rate. Until entitlement/reset/accounting is configured, live access remains disabled.

Future accounting must atomically reserve a shared provider budget across all instances/callers, count every attempted provider call including retries conservatively, and preserve exhaustion across process/cold starts. Timeout/uncertain completion does not refund quota without evidence. A process-local Lambda counter cannot enforce a shared daily cap. The durable enforcement mechanism and its cost are a later deployment gate, not a resource to create now.

## 3. Endpoint selection (documented, not live-tested)

Base origin: https://www.opinet.co.kr. Allow-list exact HTTPS host/path; no arbitrary endpoint from model/device/provider text.

| Purpose | Endpoint and parameters | Contract use |
|---|---|---|
| Nearby discovery | GET /api/aroundAll.do; certkey, out, x, y, radius, prodcd, sort. KATEC x/y; radius at most 5000 m; sort 1 price or 2 distance. XML/JSON advertised. | Discovery only; returns IDs/names/coordinates/price/distance but no per-product source time. DISTANCE is not driving distance or detour. [Nearby specification](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=3) |
| Station detail | GET /api/detailById.do; certkey, out, id | Selected station/product evidence source. [Detail specification](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1) |
| Regional Top20 | GET /api/lowTop10.do; product, optional area/count, authentication/format | NOT selected. Truncated geographic list cannot prove reachable cheapest. Documentation uses K105 for LPG, inconsistent with selected APIs' K015; no guessed alias. [Top20 specification](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=2) |
| National averages | GET /api/avgAllPrice.do | NOT a missing station-price fallback. [Average specification](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=4) |

Future request flow: bounded discovery → deduplicate provider IDs → budgeted details → local subject/identity/freshness checks. Do not enumerate nationwide data via radius tiling or unlimited fan-out to avoid premium terms. A radius below the documented maximum is a search scope, not a reachability assertion. No city/station/current coordinate defaults.

Transport format must be pinned and verified before live activation. Official examples show XML RESULT/OIL with repeated OIL_PRICE; JSON is advertised but its exact multiplicity/error envelope is not proven by an authenticated fixture here. Select a format only after a bounded credential-safe contract probe in a separately authorized live task. The first offline slice accepts a typed decoded DTO and cannot claim a raw wire decoder is validated.

## 4. Station and product fields

The selected detail specification documents the following mapping (no claim of forever-stable IDs):

| Provider field | ASRA meaning |
|---|---|
| UNI_ID | Opaque station identifier, namespaced OPINET; preserve string/leading characters |
| OS_NM | Station name |
| VAN_ADR / NEW_ADR | Lot / road address; preserve separately |
| GIS_X_COOR / GIS_Y_COOR | KATEC coordinates, not longitude/latitude |
| TEL / SIGUNCD | Optional phone / regional corroboration; not a join alone |
| LPG_YN | Station type N gasoline station, Y automotive LPG station, C combined; not product inventory |
| OIL_PRICE.PRODCD / PRICE | Product-specific provider amount |
| OIL_PRICE.TRADE_DT / TRADE_TM | Provider reference date/time; example form yyyyMMdd / HHmmss, no offset |
| POLL_DIV_CD / GPOLL_DIV_CD | Brand metadata; examples spell some fields differently, requiring wire-fixture validation |

[Official field definitions](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1).

| ASRA FuelProduct | Selected detail/nearby code |
|---|---|
| REGULAR_GASOLINE | B027 |
| PREMIUM_GASOLINE | B034 |
| DIESEL | D047 |
| AUTOMOTIVE_LPG | K015 |

C004 kerosene is excluded. Unknown codes are unsupported, not mapped by similarity. Top20 K105 must not be corrected into K015 automatically. LPG live support remains disabled until endpoint-specific wire/product/unit evidence resolves its applicability; static mapping tests are allowed. [Nearby product definition](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=3).

DESIGN: store provider subject as (provider, UNI_ID), price subject as (provider, UNI_ID, product, price_basis). Bind snapshots to adapter/terms/version and retrieval provenance. UNI_ID establishes provider identity, not a permanent legal identity or Kakao ID. Missing/changed/duplicate inconsistent IDs, relocation, closure or provider corrections invalidate mappings. Missing product row means UNKNOWN availability, not “does not sell” or zero price. A price record supports a listed product only within an approved listing-freshness scope; never current stock or pump availability.

## 4A. Proposed typed source envelope (DESIGN)

This is a non-model semantic contract, not an implemented wire schema. Unknown facts are explicit null plus reason, not absent defaults.

| Record | Required semantic fields |
|---|---|
| SourceRequestContext | contract_version, request_id, context_generation, requested_product, intent (ORDINARY / CHEAPEST / PRICE_CEILING), declared_search_scope; any price ceiling has explicit currency/unit |
| ProviderObservation | provider=OPINET, adapter_version, endpoint_alias, source_kind (AUTHENTICATED_PROVIDER / SYNTHETIC_TEST), station_id, station_snapshot, product_rows, fetched_at, entitlement_version |
| StationSnapshot | raw name/lot/road address, raw x/y with crs=OPINET_KATEC_UNQUALIFIED until qualified, optional brand/type/corroboration; missing required join fields explicitly flagged |
| ProductPriceObservation | provider_product_code, mapped_product or null, amount_decimal or null, currency/unit/basis and their evidence, raw date/time, source_time interval/semantics/zone or null, provenance and quality reasons |
| IdentityAssessment | both provider IDs, state, address/coordinate/branch/access dependency references, policy/version, evaluated time, validity deadline |
| PriceAssessment | status VERIFIED/UNVERIFIED/STALE/CONFLICT, satisfied true/null for usable-price evidence, source/identity/freshness dependency references and reasons; price-ceiling comparison is a separate predicate |
| Coverage | declared scope, discovery completeness KNOWN/UNKNOWN, received/evaluated/failed/excluded counts, truncation flag, missing-price count, omitted-scope reasons |
| SourceResult | contract_version, echoed request/context/product, outcome, observations/assessments, coverage, sanitized reason codes, attribution and validity metadata |

Source fields such as source_kind are assigned by the trusted adapter, never accepted as proof from a device/model. Authenticated TLS delivery establishes transport provenance, not truth/freshness/identity by itself. Android must revalidate bound subject/version/context and freshness; a server-provided VERIFIED label is not execution authority.

A usable price above a verified ceiling yields a separate VERIFIED/satisfied=false ceiling predicate; it is not “price missing.” Unknown price cannot prove either side of a ceiling. Real-place and product evidence remain separately scoped; no monolithic station_verified boolean or opaque confidence score.

Unknown enum/version/required field is a contract failure. Recognized optional field absence does not turn into a positive fact. Lists and decimal/timestamp strings need explicit bounds in the future executable schema; those resource limits are engineering safeguards, not provider quota guarantees. The offline slice must choose and test bounded parser sizes without altering any OPEN semantic policy.

## 5. Identity join to Kakao (DESIGN, G4 still OPEN)

Kakao Local exposes its own ID, name, lot/road addresses, phone and x/y; OL7 groups fuel/charging places. Kakao coordinate conversion lists KTM and other systems, but does not name KATEC as an accepted enum. These facts do not prove a correct Opinet KATEC→Kakao transform. [Kakao Local](https://developers.kakao.com/docs/ko/local/dev-guide).

A join result has state MATCHED / UNMATCHED / AMBIGUOUS / CONFLICT, both provider IDs, source snapshots, normalized address components, original/converted coordinates and CRS, conversion version/control-point evidence, spatial uncertainty policy, branch/access evidence, evaluated time and dependency generation.

MATCHED requires all of:

1. Fresh valid Opinet detail with returned ID equal to requested ID; distinct real Kakao fuel candidate with its own ID.
2. Exact canonical address identity: same road/building and administrative components, or lot/road equivalence established by an authoritative address resolver. Preserve building suffix, lot subnumber, mountain marker, direction and branch distinctions. Whitespace/punctuation normalization is not permission to erase them.
3. Compatible name/branch/brand evidence; similarity only helps discovery. A conflicting name/branch cannot be overridden by a short distance. An official documented rename/crosswalk can resolve a conflict with provenance.
4. Qualified coordinate conversion and agreement within an evidence-backed uncertainty policy for the same premises. An arbitrary distance threshold is not approved. Matching an address alone cannot rescue missing/invalid/conflicting coordinates in this first contract.
5. Unique cross-provider match; co-located stations, split gasoline/LPG businesses, opposite motorway carriageways and multiple Kakao candidates remain ambiguous unless independently resolved.
6. The selected route entrance/direction belongs to that matched station. POI centroid identity and drivable access are different facts. Missing entrance evidence blocks route authorization even if identity matches.

Telephone/brand/category/nearest point/user choice/model assertion alone never closes identity. A reviewed provider/operator crosswalk still needs current relocation/access checks. No station-specific hardcoding. General address-normalization helpers may be reused after regression checks; the restroom join must not automatically be considered a qualified fuel join.

CRS gate closure requires documented datum/projection/axis/units mapping, independent control points across representative areas, forward/inverse tests, quantified residual limits and reviewer/version. Round-trip consistency alone can validate the same wrong transform twice. No inferred EPSG/KTM alias is approved here.

If join fails, a standalone Opinet record may retain its provider provenance for diagnostics, but its price must not attach to a Kakao routing candidate or satisfy that candidate's broker facts. Changes to ID/address/coordinates/entrance/product invalidate dependent price association, route/ranking and consent. Motion invalidates route/search context; a provider price need not be deleted, but cannot carry old authorization forward.

## 6. Price amount and basis (DESIGN plus source limits)

Opinet's public petroleum price display uses won/liter and labels average retail prices VAT-inclusive; its disclosure explanation describes normal station selling prices excluding special conditional discounts/surcharges. These are contextual official sources, not proof of every selected API product field's tax/payment treatment. [Retail display](https://www.opinet.co.kr/user/dopospdrg/dopOsPdrgSelect.do), [disclosure basis](https://www.opinet.co.kr/user/dopds/dopDs_2.do).

Target canonical price: exact decimal amount, currency KRW, denominator LITER, product code, basis OPINET_REPORTED_NORMAL_RETAIL, source time, timestamp semantics/precision/timezone, retrieval time, identity binding and quality state. Do not coerce a bare PRICE into a verified amount with guessed metadata. Endpoint/product unit/basis confirmation, including automotive LPG versus other LPG measures, remains a live activation gate. No kg↔liter density conversion.

Use decimal-safe comparison; no binary floating-point equality, integer truncation or rounding that reverses order. Strictly reject negative/zero/nonfinite/ambiguous numeric values for usable retail price. Empty/null/missing/zero becomes unavailable, never free fuel. Decimal strings may be accepted only by a strict documented parser. Numeric limits/precision belong to a pinned provider schema; overflow or unsupported precision fails closed.

Keep payment/member/coupon/self-service/tax treatment explicit. Unknown incomparable bases cannot enter a cheapest comparison. Never add VAT again or promise card/member discounts from a normal price field. Provider amount is a reported observation, not a pump-price or inventory guarantee. No fill cost or net savings without quantity, detour consumption and toll evidence.

## 7. Timestamp, cadence and freshness

Official collection uses card-terminal/VAN data or direct reporting. Published station-price reflection slots are 01:00, 02:00, 09:00, 12:00, 16:00 and 19:00; direct web/ARS edits are described as immediate. That is publication cadence, not proof each station changed or was checked in each slot. [Collection method](https://www.opinet.co.kr/user/dopds/dopDs_3.do), [publication schedule](https://www.opinet.co.kr/user/dopds/dopDs_4.do).

The selected API labels reference date/time but does not, in the inspected specification, define its timezone, whether it means sale/report/effective/publication time, unchanged-price refresh behavior, or maximum reporting latency. Asia/Seoul (UTC+09:00) is the proposed domestic interpretation, **not a verified API guarantee**. Preserve raw fields; live parsing into a fresh instant is gated on authoritative clarification/versioned evidence. Server/device timezone defaults must never decide it.

### Freshness contract (DESIGN)

Every normalized observation separates:
- source_as_of interval and its semantic kind/timezone evidence;
- proxy fetched_at and device received monotonic time;
- freshness_policy_id, max_source_age, maximum retrieval age, clock/transport uncertainty and evaluated time;
- expiry, status and bounded missing/stale/conflict reason.

PRICE may be VERIFIED/satisfied=true for a bound candidate only when exact subject/product, positive amount/unit/basis, identity join, authenticated provider provenance, authoritative source-time interpretation, an approved freshness policy and all relevant versions are valid together. Verification concerns the time-qualified reported price, not future price certainty.

Use oldest plausible source time for conservative age, not fetched_at. Date-only timestamps have an interval; this first live contract rejects them for fresh ranking until their semantics/precision are explicitly supported. Missing/malformed/future/unqualified time yields UNVERIFIED (CONFLICT for a proven time contradiction); expired qualified data yields STALE. No timezone or age policy means UNKNOWN, never infinite validity.

Deadline is the minimum of source-age, retrieval-age, terms/cache validity and identity-dependency deadlines, mapped with bounded clock uncertainty. At now >= deadline it is stale. Track elapsed age monotonically after receipt; reboot/clock mapping loss requires revalidation. Refetching unchanged source time, cache hits and HTTP success cannot reset source age. A provider outage cannot extend deadlines.

No numeric PRICE TTL is approved. Six reflection slots do not justify a blanket four-hour/today-only TTL. To close FUEL-G5, establish timestamp/timezone/unchanged-price behavior, endpoint publication lag and outage handling, then document acceptable age and comparison-time skew by product/use case with evidence and approval. Source cadence may bound refresh scheduling after confirmation; it does not guarantee unchanged pump prices.

Stale/unknown prices stay out of ranking. Future informational display, if rights permit, must show unavailable or explicitly historical with source time; never visually present old values as current. The first offline slice has no display.

## 8. Opening evidence and request intent

No opening-hours, live-open, holiday/temporary closure or arrival-service-window field is documented in the selected nearby/detail/Top20 responses inspected here. This is scoped absence in these API contracts, not proof KNOC has no such data anywhere. Future premium/custom availability would need its own documented contract.

Therefore Opinet price existence, a recent reference time, LPG_YN, convenience-store flags, a successful HTTP request or a route cannot establish OPEN_NOW or OPEN_AT_ARRIVAL. These remain UNVERIFIED. **FUEL-G3 stays OPEN**, requiring an authoritative station-specific operating schedule/status, timezone, exceptions/closure overrides, validity and arrival-window reasoning. Do not scrape web pages or guess 24-hour operation to close it.

| Intent | Price requirement | Result when price is stale/unknown/incomparable |
|---|---|---|
| Ordinary “주유소 찾아줘” | Optional unless user adds a price condition | May later use non-price ranking only if every mandatory non-price gate passes; no savings/cheapest claim |
| “가장 싼 주유소” / price ceiling | Required for the relevant comparison/constraint | Block requested recommendation; explain price cannot be verified. A nearest alternative requires explicit new intent, not a silent fallback |
| Lowest observed price among a disclosed evaluated set | All prices in that explicitly bounded eligible set must qualify | Partial/unpriced coverage cannot be promoted to complete cheapest evidence |

Keep price, driving ETA/distance, detour and conditional reachability separate. Search radius/result caps/filtered candidates/detail failures must be disclosed in coverage metadata. Neither provider sort=price nor Top20 proves global cheapest. If any potentially eligible candidate in the comparison domain has unknown price or unresolved eligibility, completeness is unknown; do not quietly drop it and claim optimality. Equal prices may use documented non-price tie-breaks only after all relevant evidence gates pass. Changing product/objective/context invalidates the comparison.

This Work enables none of these recommendations. Existing mandatory fuel floor and explicit final local confirmation remain unchanged; report readback is not navigation consent.

## 9. Future device ↔ proxy ↔ provider boundary (design only)

Proposed separate deterministic API namespace: /v1/fuel-source, version fuel-source-v1. This is not registered, deployed or added to the model action schema. Keep the transcript-only Model Interpreter isolated; no GPS/range/Kakao objects/station prices/routes sent to OpenAI.

| Hop | Minimum proposed fields / controls |
|---|---|
| Device → authenticated AWS source proxy | Explicit source-operation request, random request/context revision, selected product, bounded radius and purpose-specific current WGS84 origin with accuracy/age for nearby search; detail accepts bounded provider IDs bound to the request. HTTPS POST body; no location in URL |
| Proxy internal | Validate schema/auth/budget/entitlement, approved coordinate transform, endpoint/product allow-list, byte/result/deadline bounds. No user-supplied URL or certkey. No model calls |
| Proxy → Opinet | Only required KATEC search point/radius/product/sort, or station ID, plus server-resolved certkey and out. TLS validation; no cross-origin redirects, no plaintext downgrade |
| Proxy → device | Minimal typed station/product/time observations, attribution, coverage, source/adapter/policy versions, nonsecret errors. No raw response, URL, credential, report range or upstream headers |
| Device local | Validate response/version/context, join real Kakao candidate, assess freshness and mandatory evidence; keep execution authority local |

Opinet necessarily sees the search point and proxy network address for nearby queries. AWS sees the submitted location. WGS84→KATEC conversion is not anonymization. Detail IDs can reveal destination interest and deserve minimization even without coordinates. Kakao candidate objects and routes remain device-local for this proxy design; range/fuel quantity/precise trail/raw audio/transcript are not needed by Opinet and are excluded.

Location-use notice/consent, purpose, third-party/processor roles, retention and applicable rights must be reviewed for this new flow (FUEL-G7). Existing model permission does not authorize it. No conclusion about legal exemption or statutory retention is made here. A user denying this flow gets a bounded unavailable state; no silent upload or fallback.

Default new flow: transient request processing, no durable location/response cache and no background polling. Any shared station cache needs approved provider rights, time-aware invalidation, size/retention and no user-location key storage; even allowed cache residence cannot extend source freshness. Cancellation drops device relevance and pending authorization.

### Credentials, auth and logs

Planned separate secret name: asra/opinet/dev (NOT created). Keep provider credential exclusively in AWS Secrets Manager; runtime resolves its reference in process with a role restricted to that secret. Do not reuse/expose the OpenAI secret or bake provider key into Android, GitHub, source, deployment parameters, plaintext environment values or outputs. Agent/manual verification uses metadata only; secret input must go directly to the secret manager at the later authorized step. Rotation/revocation invalidates cached credentials; no credentials in fixtures.

Use the AWS Secrets Manager skill's runtime-resolution principle; no agent GetSecretValue/BatchGetSecretValue call. Runtime retrieval authorization is not permission to return the value to Work. Future resolver/IAM/deployment is outside this task.

App authentication is distinct from Opinet certkey. Existing internal DEV token may remain a scoped temporary mechanism only under a later reviewed implementation; authenticated source calls require per-client and shared budget enforcement. Production/external beta user/app authentication gate remains OPEN.

Provider GET embeds certkey in a query, so redact the entire outbound query/URL before all logs/traces/errors. Allow-list logs only: operation alias, random correlation ID, status class/reason enum, attempt/count/cache outcome/latency/bytes/quota accounting. No inbound body, exact origin/address/station-interest trail, authorization header, secret, raw provider response/error text or stack object containing request config. Trace/APM/access-log policies and exception serializers need canary tests. Return only bounded sanitized reasons to Android.

### Cost and infrastructure

Future costs: API requests, Lambda runtime, Secrets Manager, logs, external transfer, shared quota enforcement and optional provider plan. Account-scoped vendor request estimate = discovery attempts + detail attempts + retries; transformation/Kakao calls are separate meters. No per-GPS-tick refresh, unbounded N detail calls or retry loops.

Existing AWS Core inspection: account 068542298465, ap-northeast-2; asra-model-interpreter-dev UPDATE_COMPLETE; Lambda Active/Successful, no VPC attached. This is not a fixed-egress capability proof. Premium IP restrictions would require an explicit egress/cost decision; no NAT/EC2/fixed-cost resource is approved. General entitlement must be checked before assuming any egress requirement. No new resource created or existing project modified.

## 10. Fail-closed outcomes and error contract

Provider status and evidence status are separate. Use typed outcomes SUCCESS / EMPTY / PARTIAL / UNAVAILABLE / INVALID / CONFLICT with bounded reasons; these are proposed source-envelope values, not new model enums.

| Condition | Required outcome |
|---|---|
| Missing entitlement/key config, authentication denied | UNAVAILABLE/AUTH_OR_ENTITLEMENT; stop retries; no prompt fallback facts |
| Shared budget exhausted, provider quota denial or 429 | UNAVAILABLE/QUOTA; stop fan-out; respect documented reset/Retry-After within policy, never invent it |
| Timeout/DNS/TLS/5xx | UNAVAILABLE/NETWORK_OR_PROVIDER; finite deadline; no recommendation from expired cache |
| HTTP 200 with error payload/HTML/unknown envelope | INVALID/PROVIDER_SCHEMA; HTTP success is not data success |
| Redirect / wrong origin / oversized payload / invalid encoding | Reject; never forward certkey or raw content |
| Empty documented result | EMPTY for this query only; not “no stations exist” or closed business |
| Missing detail after discovery / capped results | PARTIAL with coverage unknown; no cheapest proof |
| Requested/returned ID mismatch or duplicate conflicting subject | CONFLICT; discard candidate association |
| Address/coordinate/branch/entrance conflict | CONFLICT or AMBIGUOUS join; no name-only rescue |
| Missing product, unsupported enum, invalid amount/unit/basis | Price UNVERIFIED/null; no zero/average substitution |
| Unknown timestamp/zone/policy | Price UNVERIFIED/null; retrieval time cannot rescue it |
| Expired qualified price | STALE/null; excluded from comparison |
| Conflicting same subject/product/time prices | CONFLICT/null, not min(price) |
| Out-of-order older response | Cannot overwrite newer qualified evidence; preserve conflict where versions cannot be ordered |
| New request/product/context/policy/identity revision | Discard late result and invalidate comparison/consent |
| Valid price but missing opening/reachability | Only price predicate may qualify; fuel confirmation/navigation still blocked |

First live transport should use zero automatic retries by default until provider error/reset semantics and an explicit budget/deadline policy are approved. Later bounded retries may cover transient failures only; no key rotation/IP hopping/scraping to bypass limits. No fallback to another model or national average. Partial failures must retain their scope, not contaminate unrelated valid station observations or hide missing comparison coverage.

## 11. Synthetic contract matrix — planned, not executed

Fixtures are invented and clearly labeled SYNTHETIC_TEST, with no live IDs/locations/keys. All positive policy/identity/time fixtures are test-only; runtime approval registries remain disabled/empty.

| ID | Case | Expected result |
|---|---|---|
| G2-T01 | Each of four selected product mappings | Exact mapping, no cross-product substitution |
| G2-T02 | C004 / unknown / Top20 K105 | Unsupported; no LPG alias |
| G2-T03 | Opaque ID with leading characters/zeros | String preserved and namespaced |
| G2-T04 | Missing ID or request/detail mismatch | Invalid or conflict; no bound candidate |
| G2-T05 | Duplicate same subject with incompatible detail | Conflict, not arbitrary winner |
| G2-T06 | Same name, different road/lot | No join |
| G2-T07 | Same address, conflicting coordinates/branch | No join |
| G2-T08 | Lot-road authoritative equivalence + qualified unique geometry/name | MATCHED in synthetic join policy only |
| G2-T09 | Multiple co-located or opposite-carriageway matches | AMBIGUOUS; no cheapest/nearest shortcut |
| G2-T10 | Swapped axes/unknown CRS/guessed KTM alias | No qualified join |
| G2-T11 | Matching POI but entrance unresolved | No route authorization |
| G2-T12 | Valid positive decimal and equivalent formatting | Exact comparison; no precision loss |
| G2-T13 | Missing/null/zero/negative/NaN/overflow amount | Unavailable/invalid, never free fuel |
| G2-T14 | Currency/unit/payment/tax basis missing or unequal | Incomparable; no ranking |
| G2-T15 | Missing product row with LPG_YN/OL7 present | UNKNOWN product, not inventory verified |
| G2-T16 | Nearby price without source time | Discovery only; PRICE not fresh |
| G2-T17 | Missing/malformed date/time or unknown timezone | UNVERIFIED |
| G2-T18 | Synthetic approved Asia/Seoul mapping across UTC date boundary | Correct instant and age |
| G2-T19 | Future time outside qualified uncertainty | Conflict; no age clamp |
| G2-T20 | At / just before source/retrieval/identity deadline | At deadline stale; before still requires all gates |
| G2-T21 | Same old price re-fetched/cache hit | Source age unchanged |
| G2-T22 | No approved TTL/clock mapping; wallclock rollback/restart | UNKNOWN; no indefinite freshness |
| G2-T23 | Fresh price with no operating-hours record | OPEN_NOW and OPEN_AT_ARRIVAL UNVERIFIED |
| G2-T24 | Ordinary request, absent optional price | No price claims; mandatory fuel floor still blocks |
| G2-T25 | Cheapest/ceiling request, any relevant unknown price | Requested recommendation blocked; no nearest downgrade |
| G2-T26 | Top20/truncation/detail failures/unknown search coverage | No global or complete-domain cheapest claim |
| G2-T27 | Same price tie / unequal basis / new fuel selection | Deterministic ties only when qualified; other cases invalidated |
| G2-T28 | Auth missing/denied and HTTP-200 provider error | Typed unavailable/invalid, no raw error or retry |
| G2-T29 | Quota / burst denial / unknown reset | Stop fan-out, no guessed reset or evasion |
| G2-T30 | Concurrent mocked reservations / timeout after send | Shared budget cannot overspend; uncertain attempt counted |
| G2-T31 | Network/TLS/5xx/oversize/redirect | Bounded failure, no stale positive fallback |
| G2-T32 | Empty vs partial results | Distinct coverage, no nonexistence claim |
| G2-T33 | Old response after cancellation/context/product edit | Discard; cannot restore consent |
| G2-T34 | Secret/coordinate/address/error-text canaries in mocked failures | No canary in logs/public error/telemetry |
| G2-T35 | Device-supplied URL/certkey/extra telemetry | Rejected by proposed request schema |
| G2-T36 | Proxy observation with model-origin evidence flag | Not authoritative; no broker promotion |
| G2-T37 | Synthetic live flag / test policy packaged | Runtime remains disabled; no network route registration |
| G2-T38 | PRICE positive while G1 registry EMPTY | REACHABILITY UNKNOWN/UNVERIFIED; execution blocked |
| G2-T39 | Existing toilet/FUEL-01/FUEL-02 regression | CLOSED PASS contracts unchanged |
| G2-T40 | Known valid price with stale/conflicting association | Cannot attach to route candidate |
| G2-T41 | Equal source time with differing amount; older async overwrite | Conflict or reject obsolete update, never pick cheaper |
| G2-T42 | No live transport / no environment secrets in test process | Entire offline suite completes without AWS/provider access |

## 12. OPEN gates and selected minimum Sol slice

| Gate | Required closure evidence |
|---|---|
| G2-E entitlement | ASRA-issued endpoint/product entitlement; actual terms, quota scope/reset/burst/error semantics and IP conditions |
| G2-R rights | Display/attribution/cache/redistribution/commercial and cross-provider permissions applicable to selected station APIs, not average-dataset inference |
| G2-W wire | Authorized sanitized success/empty/error fixtures for pinned format, field spellings/multiplicity/IDs/products |
| G2-P price basis | Endpoint/product unit/currency/tax/payment basis including LPG; no implicit unit injection |
| G4 identity | Verified CRS mapping, uncertainty thresholds, canonical address/unique branch and entrance evidence |
| G5 time/freshness | Source reference semantics/timezone/unchanged-price cadence, approved age/skew/clock policy |
| G3 operating availability | Separate authoritative station opening and arrival-window evidence; not provided by selected price APIs |
| G7 privacy/security/cost | New location flow consent/roles/retention, app auth, redaction, shared budget design and any required egress cost |
| G1 numeric reachability | All existing calibration gates remain OPEN; runtime registry EMPTY |

These block the corresponding live facts/flow, not offline engineering. No provider contact, payment, credential acquisition or deployment performed.

Select exactly one minimum slice: **FUEL-G2-A offline source-contract core in the existing Node backend plus shared non-model contract fixtures**. Implement typed decoded observation normalization, product/amount/time validation, conservative freshness evaluation, identity-evidence checks, coverage/intent handling, sanitized error mapping and a transport/budget interface exercised only with fakes. Suggested files: backend/src/providers/opinet-contract.mjs, backend/test/opinet-contract.test.mjs, shared/contracts/fuel-station-price-evidence.schema.json. Reuse existing node --test; no new framework.

The decoder boundary must label fixtures synthetic and never claim authenticated wire validation. Runtime provider enabled=false; no HTTP route, real fetch client, scheduled job, key resolver, Android wiring or AWS template change. Approved live identity/freshness/entitlement settings remain unset; synthetic approvals stay under tests. No model schema changes. Backend CI and existing Android regressions can validate this slice without any real credentials or location. Only CURRENT_HANDOFF owns the next task.

## 13. Verification record

Ordered requested documents read at supplied main. Repository tree and relevant FuelReachability/EvidenceBroker/backend/workflow inspected; no AGENTS.md found. Existing CI 35570681032 is SUCCESS at f8fc2d8495d7c18a562be7d516ad8256dd8968c8; comparison to inspected main is docs-only. This design's tests are planned, not run. Docs-only changes do not trigger the current path-filtered workflow.

Official public sources above were reviewed on 2026-09-21; selected credentialed endpoints were not invoked. No rights/legal clearance, actual key entitlement, live freshness or station join is claimed. AWS Core made successful read-only identity/stack/function metadata calls only; no secret-value/log retrieval, invocation or mutation. All executable blobs and physical evidence are preserved.

## 14. FUEL-G2-A implementation verification

The authorized offline slice is implemented without live provider access.

Executable artifacts:
- `backend/src/providers/opinet-contract.mjs`,
- `backend/test/opinet-contract.test.mjs`,
- `shared/contracts/fuel-station-price-evidence.schema.json`.

The core contains no Opinet URL/fetch client and runtime provider enablement is hard-disabled. Synthetic positive identity/time/freshness fixtures require explicit test-only approval and cannot promote runtime authority.

G2-T01..G2-T42 are executable. Final CI run `35574456315` passed:
- 53 backend tests / 53 pass / 0 fail,
- all existing Android unit regressions,
- Android debug build/upload.

One earlier run, `35574387796`, exposed only a G2-T20 fixture construction error: a shorter retrieval deadline preempted the intended source-age boundary. The test was corrected to make source-age the actual earliest deadline. Contract behavior remained conservative and unchanged.

This closes **FUEL-G2-A offline engineering only**. It does not close any live gate in §12. No authenticated wire format, entitlement, price timezone/basis/freshness, station join, opening evidence or provider rights are claimed.
