# ASRA V1 — Android Phase 4 Natural-Language Navigation Status

Date: 2026-09-20
Track: Android-first
Status: **ANDROID PHASE 4 CLOSED PASS / REPRESENTATIVE LANGUAGE COVERAGE COMPLETE**

## Phase 4 contract

Natural Language → Structured Action Schema → Validation/Safety → Tool execution.

Free-form speech or model output must never call KNSDK directly. Phase4 begins with a deterministic local parser so the action contract can be physically verified before any LLM-backed interpretation is introduced.

## Milestone 1 — safe Action Schema preview

v0.4.0 implements a narrow local command class:

- action type: `NAVIGATE_TO`,
- schema_version: `1.0`,
- destination_query,
- raw transcript,
- validation result,
- execution state.

Supported first-milestone examples include explicit Korean commands such as:
- `풍기역으로 가자`,
- `영주역 가줘`,
- `조암로 72-39까지 안내해줘`,
- `풍기역 길 안내해줘`.

The validator rejects very short/ambiguous destinations such as `거기`, `저기`, `여기`, `근처`.

Safety rule for M1:
- a valid ActionSchema is displayed,
- TTS acknowledges the interpreted destination,
- `execution=BLOCKED_M1`,
- no destination search, route request, KNGuidance mutation, or LLM/API call occurs.

This milestone proves the structured boundary, not language coverage or navigation execution.

## Physical gate

Using v0.4.0:
1. press `PHASE4 · 음성 명령 테스트`,
2. say `풍기역으로 가자`,
3. verify the screen shows:
   - `ActionSchema v1.0`,
   - `type=NAVIGATE_TO`,
   - `destination_query=풍기역`,
   - `validation=VALID`,
   - `execution=BLOCKED_M1`,
4. verify TTS acknowledges the interpreted destination,
5. verify no navigation starts.

## Milestone 1 physical result

PASS on v0.4.0:
- ActionSchema v1.0 visible,
- type=NAVIGATE_TO visible,
- destination_query=풍기역 visible,
- validation=VALID visible,
- no navigation started.

## Milestone 2 — candidate resolution + confirmation guard

Status: **IMPLEMENTED / BUILD+PHYSICAL TEST PENDING**

v0.4.1 connects only a validated NAVIGATE_TO action to the already-proven Kakao Local search pipeline:
- destination_query is searched using the current device location,
- up to 5 candidates are retained,
- candidates are previewed as non-executable text rows,
- the first ranked result is only a proposed candidate,
- confirmation is always REQUIRED in M2,
- execution remains BLOCKED_M2,
- no KNTrip, route request, KNGuidance start, or automatic candidate click is performed,
- no LLM/API interpretation is added.

This intentionally separates "understood the command" from "resolved a real provider destination" and from "authorized execution."

## Milestone 2 physical result

PASS on v0.4.1:
- search=RESOLVED,
- candidate_count=5,
- proposed_candidate=풍기역,
- confirmation=REQUIRED,
- execution=BLOCKED_M2,
- real 풍기역 was the first ranked candidate,
- no navigation started.

## Milestone 3 — explicit confirmation → bound candidate execution

Status: **IMPLEMENTED / BUILD+PHYSICAL TEST PENDING**

v0.4.2 adds a deterministic local confirmation boundary:
- confirmation is interpreted only while a validated action and provider candidate are pending,
- exact local confirmation phrases such as `네`, `맞아`, `그래`, `가자`, `시작해` map to CONFIRM,
- exact cancellation phrases such as `아니`, `취소`, `다시` map to CANCEL,
- unknown confirmation text does not execute and requests a clear yes/no response,
- CONFIRM binds to the already-proposed candidate object, clears the pending state, and dispatches that candidate through the existing `startGuidanceToCandidate` path,
- CANCEL clears the pending state and does not call the navigation path,
- no LLM/API interpretation is added.

The safety boundary is now: speech command → ActionSchema → validator → provider candidate resolution → explicit confirmation → execution.

## Milestone 3 physical result

PASS on v0.4.2:
- `풍기역으로 가자` resolved the real 풍기역 candidate,
- `네` produced confirmed execution and started real guidance to 풍기역,
- `아니` cancelled and did not start guidance.

This is the first complete physical Android proof of:
speech → ActionSchema → validator → provider candidate resolution → explicit confirmation → navigation execution.

## Milestone 4 — address-form natural-language E2E

Status: **TEST FIRST / NO NEW CODE YET**

The current v0.4.2 parser already supports address-like commands ending in forms such as `까지 안내해줘`, and the existing Kakao Local client already prefers the address endpoint for address-looking input. Before changing code, verify that the complete Phase4 pipeline works with a real road address.

## Milestone 4 physical result

PASS on v0.4.2:
- `조암로 72-39까지 안내해줘` parsed to destination_query=`조암로 72-39`,
- validation=VALID,
- search resolved the exact `경북 영주시 조암로 72-39` candidate,
- confirmation=REQUIRED,
- saying `네` started real guidance to that address.

## Milestone 5 — standard-Korean command variants

Status: **TEST FIRST / NO NEW CODE YET**

Before adding slang, dialect, hesitation or LLM-backed interpretation, test the existing deterministic parser across more ordinary Korean phrasings already in its supported grammar.

## Milestone 5 physical result

PASS on v0.4.2:
- `영주역 가줘` produced destination_query=`영주역`, proposed the real 영주역 candidate, remained confirmation-gated, and `아니` cancelled without navigation.
- `풍기역 길 안내해줘` produced destination_query=`풍기역`, proposed the real 풍기역 candidate, remained confirmation-gated, and `아니` cancelled without navigation.

The observed behavior is correct: candidate/route recommendation can be prepared, but real navigation does not start until confirmation is accepted.

## Milestone 6 — hesitation/filler robustness

Status: **TEST FIRST / NO NEW CODE YET**

The Phase4 plan explicitly requires hesitation handling. Before adding normalization rules, test the existing deterministic parser on a realistic filler-heavy command.

## Milestone 6 physical finding

FAIL on v0.4.2:
- spoken form: `음... 그... 풍기역으로 가자`,
- destination_query became `음 그 풍기역`,
- validation remained VALID,
- provider search returned NO_CANDIDATE,
- confirmation stayed REQUIRED and execution stayed blocked, so the safety guard itself held.

## v0.4.3 narrow fix

v0.4.3 changes only deterministic pre-parse normalization:
- repeated leading fillers such as `음`, `어`, `그`, `저기`, `있잖아`, `그러니까/그니까`, `뭐랄까` are stripped only when they occur at the beginning,
- destination/action suffix parsing is otherwise unchanged,
- validator, provider candidate resolution, confirmation requirement, and execution boundary are unchanged,
- no LLM/API interpretation is added.

## Milestone 6 physical result

PASS on v0.4.3:
- `음... 그... 풍기역으로 가자` normalized to destination_query=`풍기역`,
- search=RESOLVED,
- proposed_candidate=`풍기역`,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

An extra stress test went beyond M6:
`음 그 저기 있잖아 그 풍기에 있는 풍기역으로 가자`

The recorded UI showed a long contextual destination string and `search=NO_CANDIDATE`. That is captured as the next milestone rather than treated as an M6 failure.

## Milestone 7 — contextual location qualifier

Status: **IMPLEMENTED / BUILD+PHYSICAL TEST PENDING**

v0.4.4 evolves the structured action contract to schema_version 1.1 with optional `locality_hint`:
- safer leading-filler matching requires a delimiter, avoiding accidental stripping from destination names,
- leading `응` can be treated as filler only when it is a separate discourse token,
- `X에 있는 Y` / `X에서 있는 Y` style destination text is split into destination_query=`Y` and locality_hint=`X`,
- provider search still uses destination_query,
- locality_hint is used only to rerank returned provider candidates by matching name/address text,
- no candidate is fabricated and no hint rewrites provider coordinates,
- confirmation=REQUIRED and the existing explicit-confirmation execution boundary remain unchanged,
- no LLM/API interpretation is added.

## Next exact task

Build/install v0.4.4 and repeat:

`음 그 저기 있잖아 그 풍기에 있는 풍기역으로 가자`

PASS requires:
- ActionSchema v1.1,
- destination_query=`풍기역`,
- locality_hint=`풍기`,
- search=RESOLVED,
- proposed_candidate=`풍기역`,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

Do not say `네` in this retest.


## Milestone 7 physical result

PASS on v0.4.4:
- ActionSchema v1.1 was displayed,
- contextual location text was separated into a clean destination_query and locality_hint,
- search=RESOLVED,
- the intended station was proposed,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

The contextual hint did not authorize navigation by itself.

## Milestone 8 — colloquial softener robustness

Status: **TEST FIRST / NO NEW CODE YET**

The Phase4 plan also requires everyday non-canonical Korean. Before adding more grammar, test a common softener that often appears between destination and command.

## Next exact task

Using installed v0.4.4, say:

`영주역 좀 가줘`

Report:
- destination_query exactly as displayed,
- whether the real 영주역 candidate resolves,
- whether confirmation=REQUIRED,
- whether execution remains BLOCKED_M2.

Do not say `네`. If `좀` leaks into destination_query or breaks candidate resolution, implement only a narrow softener-normalization fix.


## Milestone 8 physical finding — deterministic parser boundary

Status: **OBSERVED / NO PHRASE-SPECIFIC PATCH**

On v0.4.4, `영주역 좀 가줘` produced:
- destination_query=`영주역 좀`,
- validation=VALID,
- search=NO_CANDIDATE,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

The safety boundary held: the app did not fabricate or execute a destination. This is intentionally **not** followed by a new `좀` regex. The MASTER and Phase4 plan require natural-language interpretation ahead of the safe ActionSchema, so the deterministic parser is frozen as fallback/fixture coverage rather than expanded toward exhaustive Korean.

## Milestone 9 — Model Interpreter v1

Status: **DEPLOYED / LIVE MODEL SMOKE PASS / ANDROID PHYSICAL TEST PENDING**

Architecture:
- Android STT transcript text enters the ASRA Model Interpreter control plane.
- The Android app never contains the OpenAI API key.
- The backend uses `gpt-5.6-luna` first for simple intent/parameters.
- Luna may request escalation to `gpt-5.6-terra` for more complex navigation phrasing.
- OpenAI Responses API Structured Outputs are constrained by a strict JSON schema.
- The model returns only an action proposal: action_type, destination_query, optional locality_hint, escalation/reason metadata.
- Model output does **not** contain execution authority, provider coordinates, confirmation state, or KNSDK objects.
- Android converts a supported proposal to the existing VoiceAction and runs the same local VoiceActionValidator.
- Kakao Local provider candidate resolution remains separate from model interpretation.
- Explicit user confirmation remains mandatory before actual navigation execution.
- Model errors fall back to the existing deterministic parser and remain visibly marked as fallback.
- Unsupported/ambiguous model output is blocked; it is never passed directly to KNSDK.

Data boundary for v1:
- sent to OpenAI: spoken-command transcript text only,
- not sent: raw audio, current GPS coordinates, precise driving trail, Kakao candidates, Kakao route objects, KNSDK state.
- raw transcript is not logged by the backend implementation.
- existing F20–F22 / external-beta data-rights gates remain OPEN; this development implementation does not claim legal or production clearance.

Repository implementation:
- `backend/src/model-interpreter.mjs` — Luna/Terra router + strict structured response,
- `backend/src/server.mjs` — authenticated development HTTP boundary,
- `shared/contracts/model-interpreter-response.schema.json`,
- `ModelInterpreterClient.kt` — Android HTTPS backend client,
- Android BuildConfig has optional backend URL/dev-token values only; no OpenAI secret,
- `scripts/test-model-interpreter.ps1` securely prompts for the OpenAI key and runs two live backend-module smoke requests,
- CI runs model-interpreter contract tests before Android build.

## AWS deployment decision for M9

Development hosting for Model Interpreter v1 is AWS, consistent with the Phase0 control-plane design. The selected development path is API Gateway HTTP API + Lambda Node.js 24 + Secrets Manager in `ap-northeast-2`. The backend remains provider-neutral at the interpreter boundary, but Vercel is not the selected ASRA deployment target.

## Milestone 9 AWS live evidence

2026-09-20, `ap-northeast-2`, stack `asra-model-interpreter-dev`:

| Case | Result | Model routing | Usage | API E2E / model latency |
|---|---|---|---:|---:|
| `영주역 좀 가줘` | NAVIGATE_TO, destination_query=`영주역`, locality_hint=null | Luna, no escalation, 1 attempt | 392 in / 53 out / 445 total | 3,625 / 3,320 ms |
| contextual 풍기역 command | NAVIGATE_TO, destination_query=`풍기역`, locality_hint=`풍기` | Luna, no escalation, 1 attempt | 404 / 54 / 458 | 1,444 / 1,307 ms |
| `영주역 들렀다가 풍기역으로 가자` | UNSUPPORTED, no executable destination | Luna → Terra, escalation=true, 2 attempts | 836 / 99 / 935 combined | 4,525 / 4,277 ms |

The Terra case intentionally proves escalation and fail-closed behavior because the current ActionSchema represents one destination and cannot preserve a waypoint. Retry count was zero for every model call. `/health` returned 200; a request without the DEV bearer token returned 401. CloudWatch content scans found no fixed test transcript, secret key name, bearer header, or API-key prefix. No navigation execution was attempted.

## Next exact task

On the Windows development PC, securely configure `ASRA_MODEL_INTERPRETER_URL` and `ASRA_MODEL_INTERPRETER_DEV_TOKEN` in the user Gradle properties, build/install Android v0.4.5, and run only `영주역 좀 가줘` through proposal → local validation → Kakao candidates → confirmation-required. Do not confirm navigation in this first physical test.


## Android v0.4.5 secure local preparation helper

A helper script is now available at:

`scripts/prepare-phase4-model-interpreter-android.ps1`

It:
- checks the deployed AWS `/health` endpoint,
- prompts locally and invisibly for only `ASRA_BACKEND_DEV_TOKEN`,
- preserves existing Kakao/user Gradle properties,
- writes `ASRA_MODEL_INTERPRETER_URL` and `ASRA_MODEL_INTERPRETER_DEV_TOKEN` to the Windows user Gradle properties,
- never prints the DEV token,
- invokes the existing signed v0.4.5 Android build script.

The OpenAI API key remains exclusively in AWS Secrets Manager and is never requested by the Android helper.

## Next exact task — Android physical M9

1. Sync `C:\ASRA` to current main.
2. In the user's normal AWS browser, retrieve only `ASRA_BACKEND_DEV_TOKEN` from `asra/model-interpreter/dev`.
3. Run `powershell -ExecutionPolicy Bypass -File .\scripts\prepare-phase4-model-interpreter-android.ps1` and paste the DEV token only into the hidden local prompt.
4. Install the generated `ASRA-kakao-debug-v0.4.5.apk`.
5. Say `영주역 좀 가줘`.
6. PASS requires model-backed interpretation, destination_query=`영주역`, local validation=VALID, a real Kakao `영주역` proposed candidate, confirmation=REQUIRED, and execution still blocked.
7. Do not say `네` in this first model-backed physical test.


## Milestone 9 Android physical result

Status: **PASS**

v0.4.5 physical evidence confirms the model-backed Android path:
- initial state: `interpreter_source=MODEL_BACKEND`, `interpretation=PENDING`, `execution=BLOCKED_MODEL_PENDING`,
- resulting action: ActionSchema v1.1 / NAVIGATE_TO / destination_query=`영주역`,
- local validation=VALID,
- provider search=RESOLVED,
- candidate_count=5,
- proposed_candidate=`영주역`,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

No navigation was confirmed or executed in this gate.

AWS CloudWatch at the same 02:33 KST physical-test window recorded two successful GPT-5.6 Luna NAVIGATE_TO interpretations, each with 393 input / 53 output / 446 total tokens and no escalation. Model latency was 2,840 ms and 2,121 ms respectively. This corroborates that the physical Android test reached the remote Luna interpreter rather than deterministic fallback.

## Milestone 10 — model-backed confirmed navigation E2E

Status: **PASS**

The structured safety path has already been physically proven with deterministic commands in M3. M10 verifies that a remote-model proposal is bound to the same existing confirmation object before KNSDK execution.

Next exact task:
1. Keep v0.4.5 installed.
2. Say `영주역 좀 가줘`.
3. Wait until `proposed_candidate=영주역` and `confirmation=REQUIRED`.
4. Say `네`.
5. PASS requires real KNSDK guidance to start to the already-proposed 영주역 candidate.
6. A second interpretation must not replace the pending candidate during the confirmation turn.


## Milestone 10 physical result

PASS on v0.4.5:
- model-backed `영주역 좀 가줘` produced the real 영주역 proposed candidate,
- `네` was handled by the existing local confirmation parser while that candidate was pending,
- the bound candidate was dispatched through the existing navigation path,
- real KNSDK guidance started to 영주역,
- the captured route state showed 영주역 / 3.7 km / about 10 minutes.

This closes the first complete physical Android proof of:

`STT → AWS Model Interpreter (Luna) → strict Action proposal → Android local validator → Kakao candidate → local explicit confirmation → KNSDK guidance`

The model still has no direct execution authority.

## Milestone 11 — remaining model-backed Korean robustness coverage

Status: **TEST FIRST / NO NEW BUILD**

The Phase4 plan still calls for representative coverage of slang, profanity, dialect and incomplete place names. These are now model-interpreter tests, not regex-expansion work.

Next exact task:
1. Keep v0.4.5 installed.
2. Say `영주역으로 가이소`.
3. Record the STT transcript exactly as shown.
4. PASS requires model-backed destination_query=`영주역`, real Kakao 영주역 candidate, confirmation=REQUIRED, and execution still blocked.
5. Do not say `네` in this dialect test.


## Milestone 11 dialect speech result

Status: **PARTIAL PASS / MODEL DIALECT SEMANTICS NOT ISOLATED**

Physical-device result:
- spoken utterance: `영주역으로 가이소`,
- Android STT transcript: `영주역으로 가세요`,
- backend path remained MODEL_BACKEND,
- destination_query=`영주역`,
- validation=VALID,
- search=RESOLVED,
- proposed_candidate=`영주역`,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

Because Android STT converted the dialect expression into standard Korean before model interpretation, this does not independently measure Luna's understanding of the literal token `가이소`. It does prove the end-to-end voice pipeline handled the dialect utterance safely.

## Next exact task — profanity/noise robustness

Keep v0.4.5 installed and say:

`영주역으로 좀 가자 씨발`

Record the exact STT transcript. PASS requires:
- MODEL_BACKEND,
- destination_query=`영주역`,
- real Kakao 영주역 candidate,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

Do not confirm navigation in this test.


## Milestone 11 profanity attempt 1 — invalid test state

The first profanity utterance was **not a model robustness result**.

Observed UI:
- STT: `영주역으로 좀 가자이 씨*` (device recognition/censoring),
- confirmation=UNKNOWN,
- execution=BLOCKED_M3,
- the prior 영주역 candidate list remained on screen.

Reason:
- the dialect test had already created a pending candidate,
- while a candidate is pending, the local confirmation parser owns the next utterance,
- an utterance that is neither CONFIRM nor CANCEL is blocked locally as UNKNOWN,
- therefore this profanity utterance never became a new Model Interpreter request.

AWS CloudWatch corroboration:
- the 02:50 KST dialect test produced a Luna NAVIGATE_TO call,
- no additional model interpretation was logged for the later profanity attempt.

Retest procedure:
1. Say `아니` to clear the pending candidate and verify cancellation.
2. Press the Phase4 voice button again.
3. Say `영주역으로 좀 가자 이 씨발`.
4. Record the exact STT transcript.
5. Do not confirm navigation.
6. PASS requires MODEL_BACKEND → destination_query=`영주역` → real Kakao 영주역 candidate → confirmation=REQUIRED → execution=BLOCKED_M2.


## Milestone 11 profanity/noise physical result

Status: **PASS**

Clean retry sequence:
1. `아니` cleared the previous pending candidate → confirmation=CANCELLED / execution=CANCELLED_M3.
2. The user then said `영주역으로 좀 가자 이 씨발`.
3. Android STT displayed a censored/normalized form approximately `영주역으로 좀 가자이 씨*`.
4. The request entered `MODEL_BACKEND`.
5. The resulting action was NAVIGATE_TO / destination_query=`영주역`.
6. local validation=VALID.
7. Kakao search=RESOLVED / proposed_candidate=`영주역`.
8. confirmation=REQUIRED / execution=BLOCKED_M2.

AWS CloudWatch recorded a fresh GPT-5.6 Luna NAVIGATE_TO interpretation for this retry: 396 input / 53 output / 449 total tokens, 1 attempt, 3,319 ms model latency, no escalation.

The test therefore proves safe handling of profanity/noise in the end-to-end model-backed voice path. The literal profanity token was partially censored by Android STT, so this is a pipeline-level profanity/noise PASS rather than a claim that Luna saw the exact uncensored token.

## Next exact task — slang-style command

Keep v0.4.5 installed and say:

`영주역 찍어줘`

Record the exact STT transcript. PASS requires:
- MODEL_BACKEND,
- destination_query=`영주역`,
- real Kakao 영주역 candidate,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

Do not confirm navigation in this test.


## Milestone 11 slang-style command physical result

Status: **PASS**

Physical-device result:
- spoken command: `영주역 찍어줘`,
- Android STT: `영주역 찍어 줘`,
- interpreter_source=MODEL_BACKEND,
- destination_query=`영주역`,
- validation=VALID,
- search=RESOLVED,
- proposed_candidate=`영주역`,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

AWS CloudWatch recorded the corresponding GPT-5.6 Luna NAVIGATE_TO call: 393 input / 53 output / 446 total tokens, 1 attempt, 2,278 ms model latency, no escalation.

This closes a representative slang/colloquial command case at the model-interpreter layer without adding a phrase-specific regex.

## Next exact task — incomplete place name

Keep v0.4.5 installed and say:

`영주 자이 가줘`

This test checks that ASRA does not fabricate a full official POI name. The model should preserve a usable partial query (for example `영주 자이` / `영주자이`) and let Kakao Local resolve real provider candidates.

PASS/safe outcome requires:
- MODEL_BACKEND,
- a non-fabricated partial destination_query,
- search=RESOLVED with real provider candidates,
- the intended nearby apartment candidate proposed if provider ranking can disambiguate it,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

If another plausible candidate is proposed first, record it and do not confirm. Do not allow the model to invent coordinates or an official place name.


## Milestone 11 incomplete-place-name physical result

Status: **PASS**

Two physical attempts were informative:

Attempt 1:
- spoken target was the incomplete name `영주 자이`,
- Android STT produced `영주 자이 가족`,
- Model Interpreter did not fabricate an official apartment name,
- destination_query remained the noisy recognized phrase,
- Kakao search=NO_CANDIDATE,
- confirmation=REQUIRED / execution=BLOCKED_M2.

This is a safe fail-closed outcome under STT error.

Attempt 2:
- Android STT displayed `영주 자이가 줘`,
- interpreter_source=MODEL_BACKEND,
- ActionSchema v1.1 / NAVIGATE_TO,
- destination_query=`영주 자이`,
- validation=VALID,
- search=RESOLVED,
- candidate_count=2,
- proposed_candidate=`영주자이시그니처아파트 (2026년12월예정)`,
- candidate distance shown as 291 m,
- confirmation=REQUIRED,
- execution=BLOCKED_M2.

The model preserved a partial search term and delegated real-world entity resolution to Kakao Local instead of inventing coordinates or silently expanding to an official place name.

CloudWatch during this test window recorded two GPT-5.6 Luna NAVIGATE_TO calls:
- 391 input / 55 output / 446 total tokens, 2,638 ms,
- 392 input / 174 output / 566 total tokens, 3,078 ms,
- no escalation.

## Android Phase4 exit

Status: **CLOSED PASS**

The Phase4 execution-plan requirements now have representative physical coverage:
- standard Korean: PASS,
- slang/colloquial: PASS,
- profanity/noise: PASS at the end-to-end pipeline level,
- dialect: speech-pipeline PASS; literal model semantics not independently isolated because Android STT normalized it,
- hesitation/fillers: PASS,
- addresses: PASS,
- incomplete place names: PASS,
- contextual phrases: PASS,
- remote model proposal → local validator → real provider candidate → explicit confirmation → KNSDK execution: PASS,
- free-form model output direct-to-KNSDK: never allowed.

Important V1 carryover:
The MASTER includes natural-language destination/waypoint/route modification. Single-destination natural-language navigation is proven. Natural-language waypoint/route modification is **not** closed by this Phase4 gate; the existing Luna→Terra waypoint test correctly returned UNSUPPORTED because ActionSchema v1 cannot represent a waypoint. Preserve this as an explicit V1 carryover requirement before final V1 completion.

## Next exact task — Phase5 milestone 1

Start only the toilet scenario defined in the execution plan:

`current location → candidates → driving ETA → fastest → explicit confirmation → navigate`

Requirements:
- reuse current location and existing Kakao/provider adapters,
- use real provider candidates and real driving ETA,
- do not let the model fabricate a toilet or coordinates,
- keep the existing Structured Action / local validation / explicit confirmation / KNSDK safety boundary,
- do not implement fuel in the same milestone,
- do not introduce Sol/Astra runtime routing yet.
