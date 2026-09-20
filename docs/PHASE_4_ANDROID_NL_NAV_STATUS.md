# ASRA V1 — Android Phase 4 Natural-Language Navigation Status

Date: 2026-09-20
Track: Android-first
Status: **MILESTONE 1–7 PHYSICAL PASS / MILESTONE 8 COLLOQUIAL SOFTENER ROBUSTNESS IN PROGRESS**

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
