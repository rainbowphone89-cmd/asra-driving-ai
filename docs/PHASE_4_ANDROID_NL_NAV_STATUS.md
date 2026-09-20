# ASRA V1 — Android Phase 4 Natural-Language Navigation Status

Date: 2026-09-20
Track: Android-first
Status: **MILESTONE 1 IMPLEMENTED / BUILD+PHYSICAL TEST PENDING**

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

## Next exact task

Build/install v0.4.0 and physically verify the safe ActionSchema preview for `풍기역으로 가자`. If PASS, the next milestone will connect only validated NAVIGATE_TO actions to the already-proven candidate/search pipeline with an ambiguity/confirmation guard.
