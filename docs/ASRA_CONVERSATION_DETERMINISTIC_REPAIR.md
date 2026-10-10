# Deterministic real-provider recommendation repair — 2026-10-10 KST

Same Work chat · GPT-6.1 Sol · Reasoning Medium. Narrow MVP repair only; no architecture redesign or C1 reopening. Production activation NO; V1 complete NO; physical MVP READY NO.

## Evidence correction

Parent authoritative source db5ebea9afd47e794035d3dfdb605e04cd3125e4 / tree a0890504ce6f9cd941c126e1e0adfdc0896f1315 was verified once. DEV WEATHER_OPTIONAL_SOURCE remains that source until a later authorized exact-source update/readback.

Weather-optional physical FAIL: CONFIRMED explicit_close / 100 seconds / reconnect 0; bundle-information admission 0, bundle-final admission 3. bundledSelection validates common context, provider candidates/ETA and any optional token BEFORE reserving bundle-final. Those three admitted requests therefore passed the common context gate. The whole failure is not diagnosed as Android serialization/common CONTEXT rejection. Optional weather's pre-admission CONTEXT failure is separate. Exact later final failures were not classified by that historical marker; do not guess GPS failure or absence of delegation.

Observed first turn: CONTEXT_READY, PLACE_COUNT=13, ETA_READY approximately 0.58 seconds, no CANDIDATE_BOUND or NAV_HANDOFF. Original 219-second FAIL, latency-repair 33-second FAIL and this 100-second FAIL remain immutable. All C1/original MVP/latency/weather identities, ledger records, custody and start.used markers are consumed and preserved. None is reset, reused or reconnected.

## Current implementation

Recommendation authority is Android's existing read-only Kakao location/place/batched ETA path. ConversationRecommendation validates actual provider/ETA/freshness, excludes rejected IDs, computes supported numeric/Korean time and distance limits (including explicit round trip), and chooses the shortest eligible ETA with stable provider order for ties. No model coordinates or invented place identities. A usable bundle is reused for 60 seconds with a current location no older than 90 seconds; candidate age remains at most 120 seconds. No eligible real evidence means truthful unavailability, never an invented candidate.

First drive recommendation and cached rejection do not call final Sol. They bind the exact eligible provider candidate and immediately submit truthful name/one-way ETA commentary. Weather is sampled only if already complete; a valid completed source result may accompany the recommendation. Otherwise the spoken prefix is “현재 날씨는 지금 확인하지 못했지만”. Weather failure cannot erase valid place/ETA evidence.

“거긴 많이 가봤어. 다른 데.” rejects the first candidate and selects the next eligible cached real candidate, with the original hard constraint retained; no repeated full read or final Sol call while evidence is fresh.

“거긴 뭐가 좋아?” retains the exact candidate. One optional Sol enrichment has a 1.2-second client budget, bounded executor and server timeout; no retry. The server accepts only wording assembled from supplied category/address/ETA/distance fields for this path. Provider, incomplete, malformed/schema, null/changed candidate, explanation validation and timeout outcomes use the same candidate's verified-field fallback. None can remove candidate authority or delay first/rejection recommendations.

New speech invalidates the old turn's binding, commentary and navigation. Safe read-only evidence may still enter the same active session's cache. Local exact approval still makes zero Brain calls; commentary playout and Live audio closure precede the existing Action Layer handoff. Android Action Layer remains the sole KNSDK executor. Existing duplicate-execution and actual guidance-start screen guards are unchanged.

Safe markers separate WEATHER_FAIL=CONTEXT/REQUEST, FINAL_FAIL=PROVIDER/INCOMPLETE/SCHEMA/VALIDATION, FINAL_ENRICHMENT=PASS/FALLBACK and FINAL_RESULT=CANDIDATE/NONE. Existing CANDIDATE_BOUND, COMMENTARY_SENT, NAV_HANDOFF and read-ready markers remain. No transcript, coordinates, provider IDs, payloads or credentials are added to logs.

## Deterministic verification and next gate

Backend 567/567 PASS locally with mocked provider boundaries. Actual Java core compilation/execution PASS for provider/ETA constraints, deterministic order, rejection, freshness, weather independence and one-shot approval. Android Activity regressions cover fresh first turn without weather/Sol, weather context pre-admission refusal, cached rejection, explanation success/failure/null/schema/incomplete/validation/timeout, stale completion and the existing one-shot navigation handoff. Focused suite: 13 Activity + 9 selection + 6 batch cases. Automatic exact-commit CI must verify those 28 cases, full units and assembleDebug; Windows signer/install remains a separate gate. No artifact-quota rerun.

Windows next action only: scripts/ASRA-Conversation-MVP-Deterministic-Prepare.ps1 -Mode Prepare -ExpectedSha <exact repair commit>. Version 0.6.4-conversation-mvp-deterministic / code 55, separate APK filename and custody. Full unit suite and all repair reports, signed APK/signer, adb install -r, installed APK hash readback and force-stop. No uninstall, data clearing, app launch or paid session. No new identity is created or activated by this repair/Prepare.

After Windows output PASS: exact DEV code-only source update/readback. Only after all gates pass may one NEW separate one-shot physical identity be created/activated. Start/Collect are not released here; old smoke bridges and consumed identities must not be reused. Physical speech latency and real Kakao guidance remain unproven for this repair.
