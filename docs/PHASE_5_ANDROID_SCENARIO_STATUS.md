# ASRA V1 — Android Phase 5 Scenario Navigation Status

Date: 2026-09-21
Track: Android-first
Status: **MILESTONE 1 TOILET SCENARIO IMPLEMENTED / CI PASS / AWS INTERPRETER UPDATED / PHYSICAL TEST PENDING**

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
