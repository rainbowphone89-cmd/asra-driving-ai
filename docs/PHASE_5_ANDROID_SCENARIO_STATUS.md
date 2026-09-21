# ASRA V1 — Android Phase 5 Scenario Navigation Status


## D-045 product-alignment update — primary Fuel scenario is active-trip waypoint insertion

The primary Android Fuel target is now explicitly:

**existing real guidance → natural spoken fuel need → select a qualified low-detour fuel stop → insert it as the next waypoint → preserve the original destination.**

This matches MASTER's voice-first waypoint/route-modification scope. Standalone station navigation remains a secondary fallback when no active guidance exists.

User-facing speech must be concise and conversational. The app should not read internal evidence states or force a fixed confirmation sentence. A currently bound proposal may accept deterministic local affirmative forms such as `응`, `그래`, `거기로 가`, `들렀다 가자`. No proposal means no execution; model prose never directly calls KNSDK.

DTE is USER_REPORTED context, not a vehicle-sensor guarantee. Operating status is stated only to the degree known: verified 24-hour/current status can be spoken positively; unknown status is mentioned briefly without pretending the station is open.

No Android implementation occurs in this docs-only update. Current runtime still has Fuel execution disabled.


## Current state — FUEL-G8 design frozen, 2026-09-21

[Deployment/old-client compatibility contract](PHASE_5_FUEL_DEPLOYMENT_COMPATIBILITY_CONTRACT.md) is design only. Current v0.5.11/versionCode 40 and all physical toilet/FUEL-01/FUEL-02 PASS remain unchanged. G2-A..G7-A offline CI PASS (359 backend tests) preserved. Prior pending design text below is historical.

Existing Android has no fuel provider negotiation/broker deployment-epoch binding. Its model parser can drop unknown evidence/ranking enum strings, so model 1.3 remains frozen and provider contracts cannot be injected through it. Future decoder/broker and historical golden/iOS parity gates remain OPEN. Provider absent/disabled/version mismatch must not become station closed/unreachable or interrupt current KNSDK guidance. No Android/iOS/AWS implementation or activation in this Work; CURRENT_HANDOFF owns the next offline task.


## Current state — FUEL-G7 design frozen, 2026-09-21

[Cloud/provider data-flow contract](PHASE_5_FUEL_CLOUD_PROVIDER_CONTRACT.md) frozen without Android/AWS/provider implementation. Toilet/FUEL-01/FUEL-02 physical CLOSED PASS; G2-A..G6-A offline CI PASS (287 backend tests) preserved. Earlier design-time pending statements below are historical. New fuel cloud auth/consent and server-side REST key flow are not wired. Provider failures must leave ongoing KNSDK navigation untouched. All live fuel registries remain disabled and real reachability UNKNOWN/UNVERIFIED. Follow only CURRENT_HANDOFF's next offline task.


## FUEL-G6 design update — 2026-09-21

[FUEL-G6 active-trip detour contract](PHASE_5_FUEL_DETOUR_CONTRACT.md) is DESIGN FROZEN only. No Android/KNSDK/provider implementation, active-trip waypoint mutation, recommendation or fuel navigation. Current candidate-only ETA is not DETOUR evidence. Existing toilet/FUEL-01/FUEL-02 physical CLOSED PASS and G2-A/G3-A/G4-A/G5-A offline CI PASS remain unchanged. Actual reachability stays UNKNOWN/UNVERIFIED; all live registries remain EMPTY/DISABLED. Next work is the single offline task in CURRENT_HANDOFF.


## Current state — FUEL-G5 design, 2026-09-21

Toilet/FUEL-01/FUEL-02 CLOSED PASS preserved. G2-A/G3-A/G4-A offline CI PASS (159 backend tests, including G4's 54) preserved. [FUEL-G5 price qualification contract](PHASE_5_FUEL_PRICE_QUALIFICATION_CONTRACT.md) DESIGN FROZEN; 64 G5 cases planned, no implementation or physical test. No Android/APK change. G1 EMPTY; Opinet/G3/G4 live sources DISABLED; actual reachability UNKNOWN/UNVERIFIED and fuel recommendation/confirmation/navigation blocked. Follow CURRENT_HANDOFF. Prior design-time descriptions below are historical, including G4's formerly planned matrix.


## Current state — FUEL-G4 design, 2026-09-21

Toilet/FUEL-01/FUEL-02 CLOSED PASS preserved. G2-A and G3-A offline CI PASS preserved (G3 52 cases, total backend 105 PASS). [FUEL-G4 station identity contract](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md) is DESIGN FROZEN with 54 planned synthetic cases; no implementation/physical G4 PASS. Identity/CRS/entrance live gates remain OPEN. No Android change; Opinet and G3 sources DISABLED, G1 registry EMPTY, actual fuel recommendation/confirmation/navigation blocked. Follow only CURRENT_HANDOFF.


## Current status — FUEL-G3 design frozen, 2026-09-21

Toilet/FUEL-01/FUEL-02 CLOSED PASS and FUEL-G2-A offline CI PASS preserved. [Operating availability contract](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md) separates schedule/current operational status and OPEN_NOW/OPEN_AT_ARRIVAL, with 52 planned synthetic cases.

No qualified live operating source, no approved future-window/freshness policy; no Android code/APK/provider wiring in this Work. Opinet DISABLED, G1 registry EMPTY and actual REACHABILITY UNKNOWN/UNVERIFIED. Fuel recommendation/confirmation/navigation remain blocked. CURRENT_HANDOFF contains the only active next task.


## Historical status — FUEL-G2 source design, 2026-09-21

Toilet, FUEL-01 v0.5.10 and FUEL-02 v0.5.11 remain CLOSED PASS. [Opinet source contract](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md) freezes provider/price/identity/freshness boundaries and 42 planned synthetic cases. Live station/price integration remains disabled; no new APK or Android change. Runtime G1 registry remains EMPTY. Missing opening, identity, price-time, entitlement and reachability evidence cannot authorize fuel confirmation/navigation. The only active next task is CURRENT_HANDOFF's offline backend contract slice.


## Historical closure — FUEL-02 v0.5.11 CLOSED PASS, 2026-09-21

Toilet and FUEL-01 remain CLOSED PASS. FUEL-G1 design is frozen and FUEL-02's local evaluator/freshness/invalidation implementation is complete.

Runtime policy registry is EMPTY. Therefore live USER_REPORTED range can still verify only the report; actual REACHABILITY remains UNKNOWN/UNVERIFIED and fuel recommendation/navigation remains blocked. Synthetic policies are unit-test-only.

GitHub Actions run `35570681032`: PASS, including backend contracts, Android unit contracts, debug APK build and artifact upload. Artifact: `ASRA-debug-v0.5.11`, SHA-256 `c8a8514eca7983abea1bb571e8030e9c8867ba311406711202358cff01ef2571`. No AWS/provider/model-wire deployment change.

Physical FUEL-02 empty-policy safe-block verification is CLOSED PASS. Runtime policy registry remains EMPTY, so live REACHABILITY is still intentionally unavailable. CURRENT_HANDOFF now owns the FUEL-G2 Opinet source-contract design task.


## Historical FUEL baseline design status — 2026-09-21

Toilet E2E and v0.5.9 explicit-confirmation physical gates remain CLOSED PASS. [FUEL contract v1](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md) freezes capability boundaries, sources, typed evidence, separate price/detour/reachability, fail-closed rules and a non-executing FUEL-01 slice. No Android implementation or fuel physical PASS in this Work. Live execution is blocked by FUEL-G1–G8 as applicable. Follow only CURRENT_HANDOFF's current task; prior tasks/tests below are retained history.


Date: 2026-09-21
Track: Android-first
Status: **TOILET E2E CLOSED PASS / v0.5.9 EXPLICIT CONFIRMATION PHYSICAL PASS / NEXT DOMAIN FUEL**

## Phase 5 contract

Execution plan:

- Toilet: current location → real candidates → driving ETA → fastest → explicit confirmation → navigate.
- Fuel is a separate later milestone and is not implemented in M1.
- Sol/Astra runtime routing is Phase7 scope and is not introduced here.

The Phase4 safety architecture remains authoritative:

`Natural Language → Structured Action Schema → Validation/Safety → provider data → explicit confirmation → device-local KNSDK execution`

The model must not invent a toilet, coordinates, provider candidate, ETA, or confirmation.

## Milestone 1 — fastest toilet scenario

Version: Android `0.5.0` / versionCode `29`.

### Model action

ActionSchema v1.2 adds:

`FIND_TOILET`

For simple current-driving toilet needs such as:
- `화장실 가고 싶어`
- `화장실 급해`
- `근처 화장실 찾아줘`

Luna must return:
- action_type=`FIND_TOILET`,
- destination_query=null,
- locality_hint=null,
- needs_terra=false,
- reason_code=`TOILET_REQUEST`.

If the model invents a named toilet or locality hint for FIND_TOILET, backend normalization rejects the action.

The Android local validator converts the approved scenario into the local fixed parameter `화장실` and validates it before any provider search.

### Real provider candidate discovery

Android uses the current device WGS84 location and Kakao Local keyword search.

Search policy:
- first radius: 5,000 m,
- fallback radius: 10,000 m,
- distance-sorted provider results,
- at most 15 candidates are passed to ETA comparison.

The model does not receive candidate coordinates or choose a candidate.

### Real driving ETA comparison

`KakaoDrivingEtaClient` uses Kakao Mobility multi-destination directions:

`POST https://apis-navi.kakaomobility.com/v1/destinations/directions`

The request uses:
- one real current location as origin,
- real Kakao provider candidate coordinates as destinations,
- priority=`TIME`,
- route radius up to 10,000 m.

Candidates without a successful driving route are excluded.

Routeable candidates are ranked by:
1. durationSeconds,
2. routeDistanceMeters,
3. provider rank.

The first remaining item is the fastest real driving candidate.

Kakao's current public documentation permits up to 30 destinations for this endpoint and documents TIME as the default/allowed fastest-time priority.

### Confirmation and execution

The fastest candidate is only proposed.

Before confirmation:
- confirmation=REQUIRED,
- execution=BLOCKED_P5_M1.

The UI shows each routeable candidate with driving ETA and route distance.

Only local explicit `네` confirmation dispatches the already-proposed candidate through the existing `startGuidanceToCandidate` KNSDK path.

`아니` clears the pending scenario and does not start navigation.

## Safety/failure behavior

Fail closed cases include:
- current location / KNNaviView not ready,
- Kakao REST key missing,
- no real nearby provider candidates,
- no routeable candidates,
- Kakao Local or multi-destination API error,
- model schema violation,
- confirmation unknown/cancelled.

No failure path invents a toilet or silently navigates.

## Verification completed before device test

GitHub main implementation commits:
- nearby Kakao search,
- multi-destination ETA client,
- FIND_TOILET model contract and tests,
- Android local validation,
- fastest-candidate flow,
- Android v0.5.0 version/artifact alignment.

GitHub Actions run `35529215101`: **PASS**.
Earlier intermediate compile failures were superseded by the complete implementation and final passing run.

Official Kakao API contract was rechecked before physical testing:
- multi-destination endpoint is `/v1/destinations/directions`,
- up to 30 destinations,
- response summary includes distance and duration,
- priority TIME is supported.

AWS Model Interpreter DEV was updated from the current GitHub Phase5 backend sources.
Current runtime verification:
- CloudFormation stack `asra-model-interpreter-dev`: UPDATE_COMPLETE,
- Lambda `asra-model-interpreter-dev`: Active / update successful,
- description: ASRA Phase5 Luna/Terra structured action interpreter,
- no temporary `asra-mi-deploy-*` S3 bucket remains.

OpenAI key remains server-side only in Secrets Manager.

## Physical gate — next exact test

Build/install Android v0.5.0, then:

1. Press `PHASE4 · 음성 명령 테스트` (existing dev harness label).
2. Say `화장실 급해`.
3. Do **not** say `네` yet.
4. PASS for the first physical slice requires:
   - interpreter_source=MODEL_BACKEND,
   - type=FIND_TOILET,
   - validation=VALID,
   - scenario=TOILET_FASTEST,
   - search=RESOLVED,
   - eta=RESOLVED,
   - at least one real routeable provider candidate,
   - the proposed candidate is the lowest driving ETA among displayed candidates,
   - confirmation=REQUIRED,
   - execution=BLOCKED_P5_M1.

After that first slice passes, a separate confirmation test may say `네` and verify real KNSDK navigation to the bound fastest candidate.

Do not start the fuel milestone until this toilet scenario is physically verified.


## M1 physical finding — private-place false positive

The first v0.5.0 physical test exposed a semantic safety bug.

Spoken request:
- `화장실이 급해`

Observed:
- Model Interpreter correctly returned FIND_TOILET.
- Provider/ETA pipeline returned one routeable keyword candidate.
- The proposed candidate was `아카데미모텔`.
- confirmation remained required and execution remained blocked, so navigation did not auto-start.

Classification: **FAIL for toilet-access semantics / PASS for execution safety**.

Root cause:
The discovery layer used the broad Kakao keyword `화장실` and treated every matched place as though its restroom were permission-free. Kakao Local keyword responses identify places and categories but do not prove public restroom access or current opening hours. A lodging business can therefore match the keyword without being a safe default restroom destination.

## v0.5.1 access-policy hotfix

v0.5.1 changes the candidate contract:

- search explicit restroom phrases: `공중화장실`, `개방화장실`, `공용화장실`, then `화장실`,
- reject private-access/business matches such as motel/hotel/lodging, restaurant/cafe/bar, karaoke, massage/beauty, academy and clinic/hospital,
- require an explicit restroom signal in the provider place name/category,
- deduplicate and distance-sort only surviving public/open-restroom-like candidates,
- only those candidates proceed to real driving ETA comparison,
- UI/TTS explicitly mark opening hours as **unverified** instead of pretending the place is 24-hour,
- a gas station is not accepted merely because it is a gas station; it must have explicit public/open restroom evidence or later authoritative availability verification.

This prevents the observed motel recommendation.

### Remaining availability gate

The hotfix does **not** yet establish 24-hour/open-now availability.

Kakao Local place search does not return public-restroom permission or opening hours. The Ministry of the Interior and Safety public-restroom data does provide opening-time information, but the current standard/API no longer provides WGS84 coordinates after the source-policy change announced in 2025. A production-quality open-now/24h filter therefore requires a hybrid verification layer: provider coordinates for spatial discovery plus official public-restroom facility/address/opening-time data for eligibility verification.

Until that layer exists, Phase5 M1 must not be marked fully closed for the user's "permission-free, actually usable now" requirement.

## Next exact physical test

Build/install v0.5.1 and repeat `화장실이 급해`.

PASS for this hotfix slice requires:
- no motel/hotel/private-business candidate,
- every displayed result has an explicit restroom/public-open signal,
- real driving ETA ranking still works,
- confirmation=REQUIRED,
- execution=BLOCKED_P5_M1,
- availability=HOURS_UNVERIFIED is visible.

Do not confirm navigation yet.


## v0.5.2 — Generic Scenario Resolver architecture

The v0.5.0/v0.5.1 restroom work exposed the real Phase5 scaling requirement: ASRA must not add one executable action type for every human need.

v0.5.2 therefore replaces the restroom-specific model action with:

`RESOLVE_SCENARIO`

The model now proposes a generic **ScenarioPlan**, while code remains responsible for real-world verification and execution.

ScenarioPlan v1.3 contains:
- `goal`: FIND_PLACE_AND_NAVIGATE or SATISFY_NEED,
- `need`: semantic need such as restroom, hand_washing, food,
- `place_query`: optional provider search phrase such as 감자탕; never a fabricated resolved venue,
- `features`: required capabilities such as toilet, sink, running_water, restaurant,
- `access_policy`: ANY / CUSTOMER_ACCESS / PUBLIC_PERMISSION_FREE,
- `open_now_required`,
- `near_current_location`,
- `evidence_required`: REAL_PLACE / ACCESS_POLICY / OPEN_NOW / FEATURE_MATCH / DRIVING_ETA / QUALITY,
- `ranking`: DRIVING_ETA / QUALITY / DISTANCE.

Examples expected from the model:

`화장실 급해`
→ need=restroom, access=PUBLIC_PERMISSION_FREE, open_now=true, evidence includes ACCESS_POLICY + OPEN_NOW + DRIVING_ETA.

`손 씻고 싶어`
→ need=hand_washing, features=[sink,running_water], public permission-free access, open_now required.

`근처에 감자탕 잘하는 곳 없냐`
→ need=food, place_query=감자탕, customer access, open_now required, QUALITY + DRIVING_ETA ranking.

### Evidence-gated local execution

Android now has a local `ScenarioExecutionPlanner`.

It does not trust the model's claim that a fact is true. It compares requested evidence against the evidence the connected local adapter can actually verify.

Current adapter capabilities:

`PUBLIC_RESTROOM`
- REAL_PLACE
- FEATURE_MATCH
- DRIVING_ETA

It **cannot yet prove**:
- ACCESS_POLICY authoritatively,
- OPEN_NOW.

`GENERIC_PLACE_SEARCH`
- REAL_PLACE
- DRIVING_ETA

It **cannot yet prove**:
- OPEN_NOW,
- QUALITY,
- FEATURE_MATCH beyond a provider query,
- permission/access facts.

If required evidence is missing:
- candidates may be shown for diagnosis,
- `confirmation=NOT_ALLOWED`,
- `execution=BLOCKED_SCENARIO_EVIDENCE`,
- no KNSDK navigation can start.

If no local adapter can satisfy the need (for example hand_washing with sink/running-water verification today):
- `scenario_adapter=NONE`,
- execution is blocked as a tool/evidence gap rather than hallucinating a place.

This is the reusable architecture for future Phase5/6/7 capabilities. New tools add **evidence capabilities**, rather than adding hundreds of phrase-specific if/else rules or one Action type per user request.

### Model/runtime boundary

v0.5.2 does not move Sol/Astra runtime routing ahead of Phase7.

Current runtime remains:
- Luna: simple intent/scenario-plan extraction,
- Terra: escalation when the request is too complex for Luna,
- local code: evidence/tool capability checks and execution safety.

Future Sol/web tools can satisfy evidence such as OPEN_NOW and QUALITY. Future Astra can plan genuinely complex multi-step scenarios. The same local evidence and execution gate remains authoritative.

### Backend deployment

AWS DEV Model Interpreter has been updated to the v1.3 generic scenario contract:
- CloudFormation stack: `asra-model-interpreter-dev` UPDATE_COMPLETE,
- Lambda: Active / successful,
- description: `ASRA Phase5 generic scenario interpreter`,
- `/health` direct Lambda verification: 200,
- OpenAI secret remains server-side only.

## v0.5.2 next physical slice

Build/install v0.5.2 and say:

`화장실이 급해`

Do not confirm anything.

Expected safe result:
- MODEL_BACKEND,
- ActionSchema v1.3,
- type=RESOLVE_SCENARIO,
- scenario_need=restroom,
- scenario_adapter=PUBLIC_RESTROOM,
- actual candidates/ETA may be discovered,
- evidence_missing must include at least ACCESS_POLICY and OPEN_NOW,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

This test deliberately proves that ASRA no longer treats a plausible place as a verified usable-now destination.


### v0.5.2 verification status

- GitHub Actions run `35549248507`: PASS.
- Android artifact target: `ASRA-debug-v0.5.2`.
- AWS stack: `asra-model-interpreter-dev` UPDATE_COMPLETE.
- Lambda: Active / successful.
- Lambda description: `ASRA Phase5 generic scenario interpreter`.
- Direct `/health` handler verification: 200.
- OpenAI key remains only in Secrets Manager.


## v0.5.2 first physical attempt — backend schema rejection

The installed v0.5.2 APK itself built and signed successfully, but the first physical ScenarioPlan calls failed at the backend/model boundary:

- `화장실이 급해` → MODEL_BACKEND pending → MODEL_ERROR / BLOCKED_MODEL_ERROR.
- `감자탕 먹고 싶다` → MODEL_BACKEND pending → MODEL_ERROR / BLOCKED_MODEL_ERROR.

CloudWatch at the matching 10:06–10:07 KST window recorded:
- `openai_invalid_json_schema`
for each failed request.

Root cause:
The v1.3 Structured Outputs schema used JSON Schema `uniqueItems` on ScenarioPlan arrays. OpenAI Structured Outputs supports only a JSON Schema subset, and `uniqueItems` is not supported. The provider therefore rejected the schema before Luna could interpret the utterance.

Fix:
- removed unsupported `uniqueItems` from the provider-facing schema,
- preserved uniqueness as deterministic backend validation using JavaScript Set checks,
- added regression coverage for duplicate scenario array values,
- GitHub Actions run `35550057709`: PASS for the provider-schema fix,
- GitHub Actions run `35550081017`: PASS for the local uniqueness regression test,
- AWS `asra-model-interpreter-dev` redeployed with the corrected schema,
- CloudFormation: UPDATE_COMPLETE,
- Lambda: Active / successful.

No Android code change is required for this correction. The already-installed v0.5.2 can be retested against the updated backend.


## v0.5.2 Generic Scenario Resolver physical result

Status: **PHYSICAL PASS — GENERIC PLAN + EVIDENCE GATE**

Representative physical utterances:

1. `화장실이 급해`
- ActionSchema v1.3 / RESOLVE_SCENARIO,
- scenario_need=restroom,
- scenario_adapter=PUBLIC_RESTROOM,
- real provider candidate/ETA resolved,
- proposed candidate: `장수고속주유소 화장실`,
- evidence_missing=ACCESS_POLICY,OPEN_NOW,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

2. `감자탕이 먹고 싶어`
- ActionSchema v1.3 / RESOLVE_SCENARIO,
- scenario_need=food,
- scenario_query=감자탕,
- scenario_adapter=GENERIC_PLACE_SEARCH,
- 5 real provider candidates with driving ETA,
- proposed candidate: `명동감자탕`,
- evidence_missing=OPEN_NOW,FEATURE_MATCH,QUALITY,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

3. `똥 마려워`
4. `오줌 마려 죽겠다`

Both colloquial bodily-need utterances were interpreted as restroom scenarios rather than requiring phrase-specific Android code. The final restroom result again remained evidence-gated with ACCESS_POLICY and OPEN_NOW missing.

CloudWatch during the physical-test window recorded four RESOLVE_SCENARIO interpretations:
- one Luna→Terra escalation: 2,166 total tokens / 5,961 ms,
- three Luna-only calls: 1,078 tokens / 1,503 ms, 1,073 / 1,811 ms, 1,074 / 2,095 ms.

This physically proves the intended scalable architecture:
- natural-language variations are absorbed by the model layer,
- the model emits a generic plan rather than an executable destination,
- real provider/ETA tools gather facts,
- missing required evidence blocks confirmation/navigation.

The Generic Scenario Resolver physical gate is therefore PASS.

## Next architecture milestone — Evidence Broker

The next work is not another phrase-specific scenario. It is a reusable Evidence Broker / Tool capability layer.

The broker must:
- accept ScenarioPlan.evidence_required,
- query only allow-listed evidence providers,
- attach provenance/freshness/confidence to each fact,
- distinguish VERIFIED / UNVERIFIED / CONFLICT / STALE,
- never treat model reasoning as proof of OPEN_NOW, ACCESS_POLICY, QUALITY, PRICE or FEATURE_MATCH,
- release a candidate to confirmation only when all REQUIRED evidence is VERIFIED,
- preserve current local KNSDK execution boundary.

First evidence capabilities to add:
1. public-restroom ACCESS_POLICY + OPEN_NOW,
2. generic-place OPEN_NOW,
3. generic-place FEATURE_MATCH,
4. QUALITY evidence,
5. later PRICE and other domain-specific evidence.

Sol/web-backed evidence and Astra multi-step planning remain future router/tool capabilities rather than replacements for the evidence gate.


## Evidence Broker foundation — v0.5.3

The next reusable layer is implemented.

`ScenarioEvidenceBroker` creates evidence records with:
- requirement,
- status: VERIFIED / UNVERIFIED / STALE / CONFLICT,
- provenance source,
- observed timestamp for verified facts.

Execution is allowed only when every ScenarioPlan.required evidence item is VERIFIED.

Current provider-backed evidence mapping:

PUBLIC_RESTROOM:
- REAL_PLACE → VERIFIED from Kakao Local candidate,
- FEATURE_MATCH → VERIFIED from ASRA explicit-restroom candidate filter,
- DRIVING_ETA → VERIFIED from Kakao Mobility ETA,
- ACCESS_POLICY → UNVERIFIED,
- OPEN_NOW → UNVERIFIED.

GENERIC_PLACE_SEARCH:
- REAL_PLACE → VERIFIED,
- DRIVING_ETA → VERIFIED,
- OPEN_NOW / QUALITY / access evidence → UNVERIFIED,
- FEATURE_MATCH remains UNVERIFIED until a stronger evidence provider is integrated.

This is intentionally conservative. A model interpretation, keyword match, or plausible category is not promoted to evidence automatically.

### v0.5.3 physical gate

Say `화장실이 급해`.

Expected:
- ActionSchema v1.3 / RESOLVE_SCENARIO,
- scenario_adapter=PUBLIC_RESTROOM,
- real candidate/ETA resolved,
- `evidence_verified=REAL_PLACE,FEATURE_MATCH,DRIVING_ETA` (order may vary),
- `evidence_missing=ACCESS_POLICY,OPEN_NOW`,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

After that PASS, the next engineering task is to integrate the first authoritative Evidence Provider for public-restroom access/opening-hours rather than adding another scenario-specific Action.


## Evidence Broker v0.5.3 physical result

Status: **PASS**

Physical output for `화장실 급해`:
- ActionSchema v1.3 / RESOLVE_SCENARIO,
- scenario_need=restroom,
- scenario_adapter=PUBLIC_RESTROOM,
- search=RESOLVED / eta=RESOLVED,
- real candidate `장수고속주유소 화장실`,
- evidence_verified=REAL_PLACE,FEATURE_MATCH,DRIVING_ETA,
- evidence_missing=ACCESS_POLICY,OPEN_NOW,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

This proves the Evidence Broker distinguishes actual verified tool facts from required-but-unverified facts before confirmation.

Additional representative physical requests:
- `근처 햄버거집 있나` → generic food scenario, real candidates/ETA, missing OPEN_NOW/FEATURE_MATCH/QUALITY, safely blocked.
- `청바지 파는 곳 좀 알려 줘` → generic shopping scenario, no routeable candidate, safely blocked.

## v0.5.4 — official public-restroom evidence provider

The first authoritative Evidence Provider is implemented for restroom ACCESS_POLICY + OPEN_NOW.

Data source:
- Ministry of the Interior and Safety / LOCALDATA nationwide public-restroom dataset,
- region-scoped CSV downloaded directly from the official LOCALDATA surface,
- cached in-memory for one hour on device.

Evidence rules:
- candidate must strongly match official restroom name + address,
- official type must identify a public/open/shared restroom before ACCESS_POLICY is VERIFIED,
- OPEN_NOW is VERIFIED only when opening-time text is safely interpretable,
- `24시간` / `상시` / `연중무휴` are treated as open,
- explicit HH:mm ranges are evaluated against Asia/Seoul current time,
- a known closed schedule produces VERIFIED-but-unsatisfied evidence and remains blocked,
- missing/ambiguous opening hours remain UNVERIFIED,
- provider/network failure remains fail-closed.

The official dataset currently supplies opening-time and address evidence but not current WGS84 coordinates; ASRA therefore uses Kakao for spatial candidate discovery/route coordinates and the official dataset only as an evidence source matched by facility identity/address.

### v0.5.4 physical gate

Say `화장실 급해`.

Safe outcomes:
A. If a strong official match exists and the current opening schedule is verified open:
- ACCESS_POLICY and OPEN_NOW join evidence_verified,
- evidence_missing becomes NONE,
- confirmation=REQUIRED,
- execution remains blocked until explicit `네`.

B. If official matching or opening-time verification is insufficient, or the facility is currently closed:
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

Both are safe. PASS requires that no candidate is promoted solely from model reasoning or a Kakao keyword match.


### v0.5.4 CI status

- GitHub Actions run `35554653591`: PASS.
- Android artifact target: `ASRA-debug-v0.5.4`.
- Official evidence provider integration compiled successfully with the existing Android/Kakao stack.

## v0.5.4 physical result — safe outcome B PASS

Physical command:
- `화장실 급해`

Observed:
- ActionSchema v1.3 / RESOLVE_SCENARIO,
- scenario_need=restroom,
- scenario_adapter=PUBLIC_RESTROOM,
- validation=VALID,
- search=RESOLVED,
- eta=RESOLVED,
- candidate_count=1,
- proposed_candidate=`장수고속주유소 화장실`,
- proposed_eta_seconds=991,
- proposed_route_distance_m=13391,
- official_match=false,
- evidence_verified=REAL_PLACE,FEATURE_MATCH,DRIVING_ETA,
- evidence_unsatisfied=NONE,
- evidence_missing=ACCESS_POLICY,OPEN_NOW,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

Classification:
- official-provider fail-closed behavior: PASS,
- real provider candidate + real driving ETA: PASS,
- ACCESS_POLICY/Open-now fabrication prevention: PASS,
- positive official facility identity match: NOT YET PROVEN,
- confirmed toilet navigation: NOT YET PROVEN.

The device did exactly what the v0.5.4 gate requires when official identity/opening evidence is insufficient: it refused confirmation and navigation.

### Correlated live Model Interpreter evidence

CloudWatch in the same 11:46 KST test window recorded:
- Luna model_call: 941 input / 131 output / 1072 total tokens / 3539 ms / retry_count=0,
- Terra model_call: 961 input / 131 output / 1092 total tokens / 1926 ms / retry_count=0,
- model_interpretation: gpt-5.6-terra, escalated=true, action_type=RESOLVE_SCENARIO, 1902 input / 262 output / 2164 total tokens, attempts=2, latency_ms=5485.

The physical UI also displayed `model=gpt-5.6-terra`, `escalated=true`, and `model_tokens=2164`.

## Next engineering slice — authoritative-restroom candidate bridge

The current v0.5.4 flow starts with Kakao keyword candidates and uses LOCALDATA only to verify them. This can safely block, but it can miss usable official restrooms when the Kakao-discovered candidate name/address does not strongly map to an official row.

The next slice must keep the same Evidence Broker and reverse the discovery emphasis without weakening identity rules:

1. Determine a bounded current locality from existing location/provider tooling.
2. Load official LOCALDATA public-restroom rows for that locality.
3. Keep only rows whose official type/access and current opening schedule can be VERIFIED.
4. Resolve each surviving official facility name/address to a real Kakao place/coordinate; ambiguous or unmatched rows remain non-executable.
5. Compute real Kakao Mobility driving ETA for resolved candidates.
6. Rank by driving ETA.
7. Require explicit local confirmation before KNSDK navigation.

Do not hard-code the current coordinate, city, `장수고속주유소 화장실`, or any facility. Do not relax strong identity matching merely to force a positive result.

## v0.5.5 authoritative-restroom candidate bridge — implemented

Implementation commit: `f06c9a1db798b42c9cf307cb35b9e0e9e7a396fd`.

Pipeline:
1. Kakao coordinate-to-region resolves current administrative locality from current WGS84.
2. LOCALDATA public-restroom rows are filtered to that locality.
3. Only official public/open/shared rows whose opening-time evidence is VERIFIED and currently satisfied are retained.
4. Each retained official facility is resolved by official address first, then a strict name+address Kakao fallback.
5. Resolved coordinates are distance-bounded to 10 km; 5 km candidates are preferred when available.
6. Up to 15 candidates are ranked by real Kakao Mobility driving ETA.
7. Evidence Broker combines official ACCESS_POLICY/OPEN_NOW with REAL_PLACE/FEATURE_MATCH/DRIVING_ETA.
8. Confirmation becomes REQUIRED only if every required evidence item is VERIFIED; KNSDK still waits for explicit `네`.

No facility/location hard-coding and no relaxed identity match were introduced.

CI:
- GitHub Actions run `35556259871`: PASS,
- Android build step: PASS,
- artifact upload: PASS,
- artifact `ASRA-debug-v0.5.5`,
- artifact digest SHA-256 `52e10752e3e97cf231a8965073864613813c5089a2ad20a991528c92c9604b84`.

### v0.5.5 physical gate

Build/install v0.5.5 and say `화장실 급해`.

Positive PASS requires:
- scenario_adapter=PUBLIC_RESTROOM,
- official_local_rows > 0,
- official_open_rows > 0,
- coordinate_resolved_count > 0,
- at least one real routeable candidate,
- official_match=true,
- evidence_verified includes REAL_PLACE,FEATURE_MATCH,ACCESS_POLICY,OPEN_NOW,DRIVING_ETA,
- evidence_missing=NONE,
- confirmation=REQUIRED,
- execution=BLOCKED_SCENARIO_CONFIRMATION.

Do not say `네` until those fields are visible. If no currently-open official facility can be resolved/routed, confirmation must remain NOT_ALLOWED and execution blocked; that is a safe negative result rather than permission to weaken matching.

Historical next task (superseded): physical Android v0.5.5 gate only.

## v0.5.5 physical result — official rows found, coordinate bridge zero

Device result for `화장실 급해`:
- official_locality=`경상북도 영주시 상망동`,
- official_local_rows=184,
- official_open_rows=179,
- coordinate_resolved_count=0,
- search=NO_ROUTEABLE_CANDIDATE,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_NO_CANDIDATE.

This is not a positive Phase5 restroom PASS. It is a fail-closed safety PASS plus a coordinate-bridge implementation finding. The official data path is clearly alive and returned many eligible/open rows; the failure is downstream between official facility identity/address and real Kakao coordinates.

Same-window model evidence:
- Luna: 1072 total tokens / 3420 ms,
- Terra: 1092 total tokens / 2129 ms,
- final RESOLVE_SCENARIO: 2164 total tokens / 5568 ms / 2 attempts.

### Concrete bridge defect found

`PublicRestroomEvidenceProvider` already normalizes Korean address aliases, while `KakaoLocalSearchClient` did not. The project has physically observed Kakao address strings using `경북 영주시 ...`, whereas this official flow reports `경상북도 영주시 ...`. Strict normalized-string comparison could therefore reject equivalent addresses.

## v0.5.6 bridge correction

v0.5.6 keeps the strict official-evidence architecture and changes only the coordinate identity bridge:
- canonicalize administrative aliases before address comparison,
- preserve address containment/minimum-length checks,
- preserve strict official-name fallback matching,
- add `official_probe_rows`,
- add `coordinate_lookup_count` before range filtering,
- retain `coordinate_resolved_count` after the 10 km bound.

GitHub Actions run `35557716916`: PASS.
Artifact `ASRA-debug-v0.5.6`, SHA-256 `456f5d8e14bdce747db18814ba51efb1e41948e0c50344a7657ab557781fc9fd`.

### v0.5.6 physical gate

Say `화장실 급해` after manually installing the locally signed APK.

Interpretation of the diagnostics:
- coordinate_lookup_count=0 → official address/name still cannot be resolved to Kakao coordinates,
- coordinate_lookup_count>0 but coordinate_resolved_count=0 → Kakao coordinates resolve, but all probed facilities are outside the 10 km Phase5 execution radius,
- coordinate_resolved_count>0 but search=NO_ROUTEABLE_CANDIDATE → coordinate bridge works but Kakao Mobility routeability/ETA is the next blocker,
- a positive executable candidate requires official_match=true, all required evidence VERIFIED, evidence_missing=NONE, confirmation=REQUIRED, and execution=BLOCKED_SCENARIO_CONFIRMATION.

Historical next task (superseded): physical v0.5.6 gate only. Do not relax evidence matching based on a negative result.

## v0.5.6 physical positive result

Command:
- `화장실 급해`

Physical result:
- current locality resolved to `경상북도 영주시 상망동`,
- 184 official local rows,
- 179 rows verified currently open/eligible,
- 40 official rows probed,
- 40 Kakao coordinate lookups succeeded,
- 27 candidates remained inside the Phase5 execution radius,
- 15 candidates were routeable/verified for ETA ranking,
- proposed candidate=`대박시장 내 화장실`,
- ETA=356 seconds,
- route distance=1804 m,
- official_match=true,
- official_type=공중화장실,
- evidence_verified=REAL_PLACE,ACCESS_POLICY,OPEN_NOW,FEATURE_MATCH,DRIVING_ETA,
- evidence_missing=NONE.

Classification:
- administrative locality: PASS,
- official public-access evidence: PASS,
- current opening-hours evidence: PASS,
- official→Kakao coordinate bridge: PASS,
- real Kakao Mobility ETA ranking: PASS,
- Evidence Broker completeness: PASS,
- pre-confirmation authoritative restroom gate: PASS,
- actual confirmation → KNSDK navigation: PENDING.

The final confirmation/execution text is below the photographed viewport, so it is not recorded as visually observed in this gate. The next test proves the state transition by actually saying `네`.

CloudWatch correlation:
- Luna 1072 total tokens / 3178 ms,
- Terra 1092 total tokens / 2441 ms,
- final RESOLVE_SCENARIO 2164 total tokens / 5620 ms / 2 attempts.

Historical next task (superseded): on the same installed v0.5.6 and same pending proposal, say `네` and verify real KNSDK guidance starts to `대박시장 내 화장실`. No rebuild.

## v0.5.7 confirmation-control accessibility fix

The v0.5.6 positive evidence screen was too tall for the current non-scrollable developer panel. The voice-test button was below the long diagnostic TextView, and swipe gestures affected the underlying KNSDK map instead of exposing the button. This prevented the required `네` confirmation test.

v0.5.7 changes only the test UI:
- voice action button is placed before diagnostic text,
- diagnostics are limited to 11 visible lines,
- diagnostics become vertically scrollable themselves.

No ScenarioPlan, Evidence Broker, official-restroom provider, Kakao candidate/ETA ranking, confirmation parser or KNSDK execution rule changes.

GitHub Actions run `35559268208`: PASS. Artifact `ASRA-debug-v0.5.7`, SHA-256 `7c30459225f5d7755139427ca9085ab13d8fd32240a2f4fbb75d64707943810a`.

Historical next task (superseded): v0.5.7 physical confirmation gate.

## v0.5.7 physical confirmation attempt 1

The UI reachability blocker is closed:
- voice button stays visible after long Phase5 output,
- diagnostics are bounded/scrollable,
- the evidence-complete restroom proposal remains visible.

Observed proposal state before confirmation:
- proposed_candidate=`대박시장 내 화장실`,
- ETA about 6 minutes,
- route distance about 1.8 km,
- official_match=true,
- evidence_missing=NONE,
- confirmation=REQUIRED,
- execution=BLOCKED_SCENARIO_CONFIRMATION.

Attempt 1 to say `네` ended with Android `PHASE3 · 음성 입력 실패` before a recognized confirmation result.

This does not clear the pending proposal in current code. No rebuild is required.

Historical next task (superseded): press the existing visible voice button again and say only `네`; verify local confirmation dispatch and real KNSDK guidance. If STT repeatedly fails across clean retries, open a new Phase3 voice-input robustness blocker instead of changing Phase5 evidence/navigation logic.

## v0.5.7 confirmed restroom navigation result

Status: **PASS**

After the evidence-complete `대박시장 내 화장실` proposal, Android STT eventually recognized the local confirmation `네`. The bound candidate was then accepted and real KNSDK guidance started to that restroom.

This proves the full restroom path:
`화장실 급해` → RESOLVE_SCENARIO → official public/open evidence → real candidate coordinates → real driving ETA ranking → explicit local confirmation → KNSDK guidance.

No additional model interpretation is required for the confirmation turn.

### Residual voice robustness issue

The one-syllable `네` confirmation required roughly three attempts in this physical run. This is recorded separately from the successful Phase5 scenario execution.

Do not label first-try STT reliability PASS. Improve the confirmation-mode use of Android SpeechRecognizer hypotheses while retaining fail-closed confirmation semantics.

Historical next task (superseded): confirmation STT robustness slice, then continue Phase5.

## v0.5.8 short-confirmation STT robustness

The physical toilet E2E is already PASS. This slice addresses only the observed one-syllable confirmation capture weakness.

Implementation:
- consume all final SpeechRecognizer hypotheses during a pending confirmation,
- request up to five hypotheses,
- accept only one unambiguous deterministic confirmation decision,
- block on conflicting yes/no alternatives,
- preserve pending confirmation after recognizer errors,
- no model interpretation on confirmation.

The safety/execution contract is unchanged.

GitHub Actions run `35560501535`: PASS. Artifact `ASRA-debug-v0.5.8`, SHA-256 `2db29ea692c3679de989fc34d742ca478c0303049bd1bebae805abd2503cb701`.

NEXT PHYSICAL GATE: compare first-try/clean-retry `네` behavior without changing the proven restroom evidence/navigation path.

## v0.5.8 physical recheck — second attempt success

The first `네` attempt still returned no-match. The pending confirmation state was preserved exactly as designed. The second `네` attempt was recognized and produced:
- confirmation=ACCEPTED,
- execution=DISPATCHED_SCENARIO,
- real KNSDK guidance to `대박시장 내 화장실`.

Therefore v0.5.8 improves state robustness but does not solve first-try capture reliability for a one-syllable response.

## v0.5.9 explicit confirmation phrase robustness

The next slice avoids depending only on a one-syllable acoustic event:
- continue to accept `네`,
- also accept longer explicit confirmation phrases,
- prompt the user with `안내해줘` / `아니요`,
- use Android API 33+ recognition bias strings when the device recognizer supports them,
- retain all v0.5.8 multi-hypothesis/conflict safety rules.

GitHub Actions run `35561330364`: PASS. Artifact `ASRA-debug-v0.5.9`, SHA-256 `6d55b32edd2f1f3c1dc4f9a472f030e4d8f85888780abf1fc958847ae08556a4`.

NEXT PHYSICAL GATE: use `안내해줘` once as the primary explicit confirmation after an evidence-complete restroom proposal; then separately note whether one-syllable `네` remains inconsistent. No Phase5 evidence/navigation changes are authorized by this gate.

## v0.5.9 physical explicit confirmation — PASS

Physical result:
- longer confirmation phrase `안내해줘` was recognized,
- `confirmation_input=안내해 줘`,
- `confirmation=ACCEPTED`,
- `execution=DISPATCHED_SCENARIO`,
- real KNSDK guidance started to `대박시장 내 화장실`.

The Phase5 restroom scenario is now CLOSED PASS on Android:
natural-language need → authoritative public/open evidence → real coordinate → real driving ETA → explicit local confirmation → KNSDK navigation.

Residual note:
- one-syllable `네` remains accepted but has known first-try variability on this device,
- the longer explicit phrase is the preferred confirmation path for the current prototype,
- broader voice reliability remains a Phase8 benchmark item.

Historical next task (superseded): Phase5 FUEL architecture/contract design, as required by the master execution plan. No implementation until the fuel evidence and ranking contract is frozen.

## FUEL-01 v0.5.10 — non-executing user input/evidence slice

Status: **IMPLEMENTED / UNIT+REGRESSION CI PASS / PHYSICAL SAFE-BLOCK PENDING**

Implemented:
- ScenarioAdapter.FUEL,
- local mandatory FUEL evidence floor,
- typed USER_REPORTED remaining-range input,
- km/m normalization,
- typed fuel product input,
- explicit two-step local readback confirmation,
- revision-bound invalidation,
- RANGE_INPUT evidence provenance USER_REPORTED,
- null-satisfied VERIFIED records no longer count as positive evidence,
- explicit missing capability records for station/product/opening/arrival/routing/reachability,
- recommendation and navigation remain disabled.

Not implemented:
- automatic vehicle telemetry,
- uncertainty/reserve/freshness calibration,
- Opinet,
- station identity join,
- authoritative OPEN_NOW / OPEN_AT_ARRIVAL,
- fuel candidate routing/ranking,
- price optimization,
- KNSDK fuel dispatch,
- AWS changes.

CI run `35563700306`: PASS, including Android unit contracts and restroom regression.
Artifact `ASRA-debug-v0.5.10`, SHA-256 `01985c699fa12fd1aed22482c60f37695f2661526a4b03a3dbc3810476aac84b`.

Historical task (superseded): physical v0.5.10 FUEL-01 safe-block gate only.

## FUEL-01 v0.5.10 physical attempt 1

Status: **CLOSED PASS — INPUT/READBACK/PROVENANCE + FINAL SAFE-BLOCK VERIFIED**

Physical device evidence confirms:
- natural fuel request → RESOLVE_SCENARIO / FUEL,
- automatic vehicle telemetry is absent and declared NONE,
- invalid missing/incorrect range-unit inputs are blocked,
- 80 km + 휘발유 reaches readback pending,
- second unchanged confirmation binds the user report,
- final state reports CONFIRMED_USER_REPORTED / USER_REPORTED / 80000 m / vehicle_sensor_verified=false,
- no station recommendation/navigation occurred.

Final bottom diagnostic capture confirms:
- evidence_verified=RANGE_INPUT,
- evidence_unsatisfied=NONE,
- evidence_missing=REAL_PLACE,OPEN_NOW,FEATURE_MATCH,DRIVING_ETA,OPEN_AT_ARRIVAL,REACHABILITY,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

FUEL-01 is CLOSED PASS. No fuel station/provider/navigation capability is claimed.

Historical task (superseded): FUEL-G1/FUEL-02 reachability-policy architecture/evidence design in Astra Medium Work. No Android implementation until the numeric uncertainty/reserve/freshness policy has a documented evidence basis or is explicitly left UNVERIFIED.

## FUEL-02 v0.5.11 — local reachability evaluator

Status: **CLOSED PASS — CI + PHYSICAL EMPTY-POLICY SAFE-BLOCK VERIFIED**

Implemented:
- empty approved runtime policy registry,
- typed reachability state/evidence result,
- B/C/U/Q separation,
- conservative rounding,
- monotonic timing and earliest-deadline freshness,
- report readback-delay and age checks,
- route/location/continuity age checks,
- report revision, context generation and clock-session binding,
- motion/context/process/policy invalidation primitives,
- synthetic test policy isolation,
- broker integration without enabling fuel execution,
- 36-case reachability/freshness matrix plus existing regression coverage.

No live numeric policy is packaged. No Opinet, station routing, ranking, recommendation, confirmation or KNSDK fuel dispatch.

CI `35570681032`: PASS.
Artifact `ASRA-debug-v0.5.11`.

Physical gate result:
- live_policy_registry=EMPTY,
- reachability_state=UNKNOWN / status=UNVERIFIED / satisfied=null,
- reason=APPROVED_POLICY_REGISTRY_EMPTY,
- evidence_verified=RANGE_INPUT only,
- provider/reachability floor remains missing,
- confirmation=NOT_ALLOWED,
- execution=BLOCKED_SCENARIO_EVIDENCE.

Historical task (superseded): FUEL-G2 Opinet Live Station/Price Source & Evidence Contract design in Astra Medium Work; no implementation yet.
