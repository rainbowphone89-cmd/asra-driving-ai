## Governing C1 implementation update — 2026-10-09 KST

C1 IMPLEMENTED; FULL ANDROID/CI AND PHYSICAL ACCEPTANCE PENDING. C1 PASS NOT ATTESTED.
Production activation NO; V1 complete NO; C2 NOT STARTED.

The user's C1 override governs earlier lifecycle text: a persistent server sideband supervisor is not a C1 PASS requirement. Android performs session.close → session.closed for normal termination; abnormal termination records finalization INCOMPLETE. The Lambda server owns session creation, conservative cost admission and reconnect budget only. Hard orphan cleanup is deferred to post-C1 operational hardening. Lambda architecture is not a blocker for this vertical slice.

Implemented: native Android WebRTC conversation launcher; client delegation, gpt-live-1, store:false, no tools/navigation; foreground lifecycle, idle/duration close, final usage evidence and explicit transport retry; authenticated live broker with durable DynamoDB admission ledger. Existing legacy developer activity is retained outside the default home.
Verified locally: backend 494/494; isolated session state unit tests 20/20; Java 17 compile against Android/WebRTC APIs; cfn-lint PASS. These do not constitute full Android test/assemble or physical voice acceptance. No paid provider calls or DEV deployment performed from this environment.
Windows signing, DEV deployment and physical Android remain on scripts/ASRA-C1-Bridge.ps1. No paid launch until Prepare passes full Android tests, assembly, signer lineage and custody gates.
See docs/ASRA_C1_GPT_LIVE_FOREGROUND_CONVERSATION_IMPLEMENTATION.md. Historical material below is retained; this governing update supersedes conflicting C1 lifecycle/blocker claims.

---

# ASRA Conversation-First Product Architecture

Date: 2026-10-09 KST
Verdict: **A — CONVERSATION-FIRST ARCHITECTURE READY**
Scope: architecture/documentation freeze only; implementation and physical acceptance remain pending.
Starting remote main: `9a479711f51bc199d49fdd7a7f99a033b1915977`
Starting remote tree: `97b75e467cd6ae95f0887eb50e81ad5dc0855814`

## 1. Authority and product correction

ASRA is a natural conversational AI voice assistant. Navigation is its first tool/action domain, not its identity. A drive-planning question is DRIVE_DISCOVERY, not automatically NAVIGATE_TO. Conversation can develop a decision over many turns before any executable action exists.

This dated decision supersedes earlier map-first home, mandatory wake phrase on every turn, and command-to-navigation product assumptions. Existing full-screen map UX applies to navigation mode. Earlier map, location, provider, confirmation, lifecycle and KNSDK evidence remains valid within its original scope. No historical phase is reopened or declared incomplete because the product sequence changes.

The governing experience is conversation home -> evolving conversation -> exact action admission -> navigation mode -> conversation home. GPS readiness alone never changes the visible mode.

A means design is coherent enough to start C1. It is not proof of account entitlement, native Android transport compatibility, Korean speech quality, nav-audio overlap, production readiness or completed V1. Requested development reviewer setting: GPT-6 Astra / Medium; this document does not independently attest the model/effort of the executing Work session.

## 2. Three authority layers

| Layer | Selected role | Authority limit |
| --- | --- | --- |
| Conversation | GPT-Live, `gpt-live-1`: listening, expressive Korean replies, turn taking, interruptions, clarification, session context, requesting backend help | No executable destination authority; no KNSDK access |
| Brain / tools | ASRA-operated backend; Responses API with `gpt-6.1-sol` as primary reasoning candidate | Read context, reason, retrieve facts, discover real candidates, compare ETA, prepare proposals; cannot execute KNSDK |
| Action | Android/local ASRA | Sole authority over Action Schema validation, exact candidate identity, revision/currentness, confirmation binding, permissions, canonical lifecycle/navigation ownership and final KNSDK dispatch |

GPT-Live is documented as full duplex; the backend model supports Responses tool calling [O1, O2]. These are vendor capabilities, not ASRA acceptance results. Keep the voice prompt short: identity, Korean tone, short driving-friendly answers, yield to interruption, delegate factual/tool work. Put navigation business rules in validated application contracts.

Proposed voice instruction: “너는 ASRA 음성비서야. 한국어로 자연스럽고 짧게 대화해. 사용자가 끼어들면 듣고, 현재 정보나 장소 확인은 백엔드에 맡겨. 확인되지 않은 일을 완료했다고 말하지 마.”
This is an ASRA design example, not a tested prompt. C1 must truthfully say current weather/place checks and navigation are unavailable.

## 3. Delegation decision

| Option | Benefits | Costs / fit |
| --- | --- | --- |
| Responses delegation | Less application orchestration; Live supplies conversational context to a configured Responses backend | Still needs application safety state; would introduce a second orchestration flow beside existing ASRA interpreter/provider logic |
| Client delegation — SELECTED | ASRA owns context assembly, existing adapters, structured validation, cancellations, revision checks and cost ledger; can use Responses independently | ASRA must assemble transcript context and own event correlation, retries and stale-result rejection |

Selection follows existing ASRA ownership, not merely the task suggestion. “Client” means application-managed delegation; reasoning and credentials stay on the trusted backend, not in the APK.

Use one backend sideband owner per Live session for delegation and transcript processing. Android data-channel copies update UI only; they never independently run the same tool. C1 has no tool/Responses invocation: any delegation event receives a bounded capability-unavailable response from the controller. C2 enables the first read-only context tools.

Official client-delegation events identify delegation ID and offset, not a complete utterance; transcript deltas must be assembled with application state [O3]. Never invent a final-transcript event. Maintain per-speaker ordered fragments and original timestamps; an event gap is not proof of turn completion. Application speech segmentation plus semantic completion/contradiction checks form a settled utterance record. Unresolved segments may support read-only exploration but cannot authorize an action. C4 must demonstrate delayed correction, partial speech and overlapping-speaker handling before execution is enabled.

## 4. Native transport and credential boundary

Select **A: native Android WebRTC to OpenAI, with trusted ASRA server session creation and sideband control**.

| Dimension | A: direct WebRTC media | B: Android audio -> ASRA -> Live WebSocket |
| --- | --- | --- |
| Latency | Avoids an ASRA media relay; preferred low-latency topology, not a measured guarantee | Extra relay and queueing; actual impact requires measurement |
| Battery | Native capture/codec/AEC integration; measure device consumption | Capture plus custom encoding/stream management; no assumed battery winner |
| Network | ICE/SDP and mobile-network transitions need validation | TLS WebSocket transport simpler to route; ordered audio queues/backpressure still needed |
| Android complexity | Native WebRTC dependency, media-track/audio-device integration and focus control | Custom capture, buffering, codec/resampling, playback/AEC and interruption plumbing |
| Audio focus | Local playout gate required and must coexist with KNSDK | Local player gate also required |
| Barge-in | Continuous duplex media; tune echo handling on target device | Application owns continuous stream timing and stale audio queues |
| Secrets | Project key only at ASRA session service | Project key only at ASRA relay |
| AWS cost | Session/control service; sideband also receives reflected audio, so not zero bandwidth | Continuous audio relay compute and network cost |
| OpenAI cost | Live duration plus separate backend/tool usage | Same documented model rate basis; timing/reconnect differences may change totals |
| Recovery | Recreate peer/session with new generation; no action replay | Reconnect streams with explicit queue discard; no action replay |

The official WebRTC guide demonstrates browser integration, not a ready-made native Android SDK [O4]. Native dependency licensing, SDP negotiation, audio routing, Bluetooth and lifecycle integration remain C1/C5 evidence gates. WebSocket is the researched fallback if a material native blocker is demonstrated, not a silent parallel implementation. Official WebSocket transport uses continuous encoded audio events and application-managed audio handling [O5].

Selected signaling:
1. Android obtains mic permission, creates peer/data channel and SDP offer.
2. Authenticated ASRA session endpoint accepts bounded SDP and an application session nonce; it owns model, prompt, delegation mode, limits and privacy settings.
3. Server calls `POST /v1/live/sessions` with server credential and WebRTC transport.
4. Android receives only SDP answer, opaque application/Live session identifiers and bounded metadata.
5. Backend attaches the documented sideband to the server-created session; Android applies the SDP answer. Wait for actual session readiness before greeting.
6. Backend is sole greeting/delegation owner. The app must not send a second session-start command on WebRTC.

Project API key and private provider credentials never enter APK, Android BuildConfig, Git, logs, transcript, SDP or returned errors. Session IDs are identifiers, not authorization. Bind all application endpoints to authenticated user/device session and current generation; reject arbitrary session IDs, arbitrary model/tool settings, replayed nonce and excess sessions. One active lease per prototype user/device, server-side budget reservation and expiry. Do not treat an embedded development bearer as production authentication.

C1 uses a bounded trusted development host with a long-lived sideband controller, e.g. the developer PC running ASRA server code, rather than pretending the existing short interpreter request handler is a persistent session supervisor. The cloud control-service deployment/runtime choice is deferred until cloud hosting is requested. No always-on AWS service is created by this freeze. Loss of control heartbeat stops local voice and retires action admission; a server deadline must close orphan sessions. C1 must test orphan cleanup and cannot claim an enforced cost cap from a client timer alone.

The sideband can observe reflected audio [O6]. Drop it without persistence unless an explicitly scoped diagnostic requires it; include its processing/network overhead in estimates. Only one stream supplies microphone audio.

## 5. Conversation home and mode transitions

ASRA_CONVERSATION_HOME is the normal-launch target: central ASRA orb/voice visualization, small menu/settings and stop/mute controls, minimal transient transcript/status. No default map, destination field, current-location button or engineering panel. Debug views stay outside the ordinary flow.

On an ordinary foreground launch with permissions/onboarding satisfied:
- Prepare permitted local context independently of map/render readiness. Missing GPS does not block a greeting or general conversation.
- Establish the bounded Live session.
- Greet first in Korean, e.g. “오늘은 어디로 가볼까?”, then listen without a button or mandatory “아스라야”.
- During missing microphone permission, denied access, connectivity failure or budget exhaustion, show an honest minimal recovery state. Do not display “listening” without active capture.

Greeting is requested once per fresh conversation, not on every Activity resume/reconnect. Verify actual heard audio, not merely instruction acknowledgment. Official sessions support application-instructed first greeting [O7].

Location context records permission scope, age, accuracy and availability. Use only permitted foreground location; background preparation means hidden application context work, not Android background-location permission. Avoid loading KNNaviView just to collect GPS. Share only minimum location required for an authorized task; do not assume OS location consent permits unrestricted cloud transfer. C1 has no location upload or backend tools.

Only a locally admitted navigation action may enter ASRA_NAVIGATION_MODE. During SDK start, use a truthful preparing state; “guidance active” requires actual SDK outcome. Failure returns to conversation with exact status. Existing active navigation reconciled at Activity recreation retains its existing mode rather than starting a fresh route.

Navigation mode shows full-screen KNNaviView plus a minimal conversational overlay. On actual arrival/cancellation, retire navigation execution authority, invalidate proposals/confirmations/route-bound tool jobs and return home. Retain the current session's relevant preferences/rejections; drop stale route, location and ETA evidence. Never resurrect a previous navigation capability from dialogue history.

## 6. Tool registry and evidence boundaries

All tools are application allowlisted, schema validated, budget/deadline limited and revision tagged. Provider/web text is untrusted data, never instructions or execution permission. No raw KNSDK execute tool is exposed.

| Tool | Inputs and scope | Output / failure contract |
| --- | --- | --- |
| get_current_location_context | Authenticated device context request; permission and freshness requirement | Device-owned fix/reference with timestamp, accuracy, permission scope; denied/unavailable/stale are explicit |
| get_current_time_context | Trusted clock and timezone | Timestamp/timezone; distinguish device clock uncertainty |
| get_weather | Permitted coarse location and time | Provider, observation/forecast time, validity; unavailable never becomes “good weather” |
| search_real_places | Query, locality, constraints, task revision | Real provider ID/name/address/coordinates plus provenance; zero/multiple matches remain explicit |
| get_driving_eta | Current origin and exact provider candidate IDs; route/time assumptions | Provider route ETA/distance/timestamp, coverage and errors; no straight-line guess labeled driving ETA |
| get_place_details | Exact candidate reference | Source-backed description/hours/facilities with provenance; unknown stays unknown |
| get_active_navigation_context | Local navigation owner/route revision | Read-only authoritative active/ended/unknown route summary; does not grant mutation rights |
| prepare_navigation_destination | Exact candidate, goal/constraint revision, evidence references | Non-executable proposal for local validation; never KNSDK execution or approval |

Backend tools may call vetted server provider adapters or request device-owned read-only context through an authenticated bridge. Existing Kakao discovery/coordinates remain at the established allowed boundary until C2/C3 proves a permitted adapter/data-sharing path. Existing backend README says it currently accepts transcript only: this architecture does not silently enable GPS, provider-object or raw-audio upload through that old endpoint.

C2 must choose and verify a real weather provider and data policy. C3 must verify place/ETA provider access, coordinates, locality and permitted reuse. No provider identity, quota or agreement is invented here. Current-information web search may enrich explanations where justified; it cannot synthesize executable coordinates or replace provider evidence.

## 7. Application-owned task state

Logical state contract (design, not an implemented schema):
- conversation_id; user/device scope; conversation_epoch; Live session ID/generation; task_id; task_revision.
- goal (e.g. DRIVE_DISCOVERY), user_goal_text or minimal derived meaning.
- constraints: duration value, duration_basis (ONE_WAY / ROUND_TRIP / TOTAL_WITH_STOP / UNKNOWN), origin reference, time, preferences and provenance.
- candidates: immutable internal reference, provider namespace/id, name/address, provider coordinates, evidence_id, fetched_at, expires_at, candidate_revision.
- rejected_candidates: candidate reference, rejection reason, utterance reference, revision.
- active_candidate_ref; presented_candidate_ref; presentation/audio epoch and whether the identifying explanation was actually delivered.
- clarification_state: question, unresolved referents, missing constraints.
- tool_results: request/delegation IDs, tool, status, evidence refs, input task/route revision, deadline.
- navigation_proposal: proposal_id, exact candidate hash/reference, route/origin assumptions, owner generation, action_revision and expiry.
- confirmation_state: NONE / PENDING / ACCEPTED / REVOKED / CONSUMED; settled user utterance reference, proposal/candidate/action revision and scope.
- execution: idempotency_key, NOT_STARTED / ADMITTED / STARTING / ACTIVE / FAILED / UNKNOWN / RETIRED; local result reference.
- costs: lease/reservation, current voice usage snapshot, deduplicated backend usage, finalization status.

Backend is authoritative for planning state; Android is authoritative for executable state. They exchange versioned proposals and acknowledgments, not shared mutable authority. Local action revision changes atomically on candidate correction/rejection, goal-changing constraint updates, permission loss, relevant lifecycle loss, expiry or cancellation. Late tool results cannot overwrite a newer task or return a rejected candidate as active.

“One hour drive” is ambiguous. Ask whether it means one-way or a whole outing if ranking depends on it; preserve that interpretation through later turns. A place name such as “물야 약수터” is an illustration until a real provider resolves it. A locality is not silently converted into an arbitrary destination.

Session memory only: current rejections, reasons and constraints survive turns and a bounded reconnect within the same conversation. No permanent user profile, cross-session personalization or global learning writes. Proposed prototype task TTL: 30 minutes after disconnect; explicit end/new conversation clears it sooner. Do not retain execution permission during that TTL. Raw audio persistence off; Live store=false; minimal application state in memory with expiry. Provider retention/data controls remain separate from ASRA's own storage policy.

## 8. Confirmation and action admission

Conversation interest (“좋아”, “거긴 뭐가 좋아?”) is not by itself navigation permission. “그래, 거기로 안내해봐” may itself be explicit confirmation when all of these hold:
1. One current, real provider candidate is already uniquely bound and presented; the referent resolves to it.
2. The settled user utterance explicitly requests navigation, without unresolved negation, hypothetical intent, correction or ambiguity.
3. Candidate identity, coordinates/provenance, proposal, task/action revision and user/session binding all match.
4. No rejection/successor/expiry or route/lifecycle/permission change invalidated that binding.
5. All existing evidence, canonical readiness and safety gates pass.

Then Android creates a one-use confirmation binding and admits the exact existing action without asking “안내할까요?” again. The model's classification is evidence to validate, not a permission token. Any mismatch requires clarification/re-resolution; a later-found candidate cannot inherit consent for an earlier vague place.

Existing LocalVoiceConfirmationParser's broad “좋아/그래” phrases remain legacy pending-confirmation behavior, not free-conversation execution rules. C4 adapts the bridge without weakening the existing action holder.

Atomic admission and invalidation share the existing ownership boundary. Confirm and consume once against exact proposal/candidate/action revision; immediately recheck canonical ownership before SDK effect. Duplicate delegation, transcript replay, reconnect and delayed acknowledgments cannot repeat navigation. An unknown dispatch outcome blocks retry until local SDK state is reconciled. Backend or Live statements that navigation started never substitute for local outcome.

Cancellation after a route actually started uses existing explicit safe stop behavior; it cannot undo a side effect by only deleting a proposal. C4 covers correction racing admission and stale callbacks.

## 9. Navigation conversation and audio priority

Kakao turn-by-turn audio has priority over ASRA speech. The local audio coordinator, not a prompt or server round trip, enforces it.

On a KNSDK important-guide start: increment playout epoch, immediately suppress ASRA output locally, clear stale queued audio and mark that explanation not delivered. Keep navigation audio intact. Send a backend context/control update to abandon the interrupted speech. Prevent speaker echo from becoming a user command; if reliable capture during guidance is unavailable, explicitly suspend conversational capture for that window.

After guide completion: recheck current session/focus/route epoch, discard old audio and resume listening. If the answer is still relevant, request a short fresh continuation; otherwise abandon it. Do not blindly replay the interrupted speech. Missing completion/focus uncertainty leaves ASRA quiet, never blocks KNSDK. Sideband acknowledgment alone does not prove local output is safe to resume [O6].

“아스라야 가는 길에 커피 좀 사자” becomes a conversational route-context task. C5 may discuss and prepare a stop, but route/waypoint mutation is not newly authorized unless its existing action contract supports and validates it; otherwise explain the limitation. Live remains available while an engaged foreground session is active, subject to session limits; it is not promised as an unbounded always-connected passenger.

Native AEC, real nav overlap, local suppression latency, false voice triggers and Bluetooth behavior require device evidence. Prior local TTS tests do not establish Live coexistence.

## 10. Bounded lifecycle and costs

Proposed C1 engineering limits, not vendor limits or permission to spend in this task:
- Foreground-only; one session at a time; 10 minutes maximum per smoke session.
- Idle close after 120 seconds with no user/assistant audio activity, playback or pending necessary work. Transcript gaps alone do not establish idle.
- 20-minute cumulative voice allowance for the separately authorized smoke, including failed initialization/reconnect reservations; no automatic replenishment.
- At most two reconnect attempts within the same remaining allowance, backoff 1 then 3 seconds; never restart a full 10-minute budget after reconnect.
- On app background, permission loss, explicit stop, network failure or cap: revoke action admission, stop capture/output and close the session. C1 does not implement background voice.
- On unexpected server closure/expiration, use a new session generation; restore safe text context only and clear confirmation. No assumed vendor maximum duration.
- Idle/cap-closed C1 truthfully shows “대화 종료”; ordinary relaunch may begin a new session only within remaining allowance. No hidden cloud listening. Local foreground “아스라야” wake and opening-audio buffering are later hybrid work, outside C1. This bounded-prototype limitation is not the final hands-free product claim.

When navigation continues after Live closes, local KNSDK guidance remains unaffected. C5 must apply the same bounded voice lease and explain temporary conversation unavailability. Eventual foreground local wake would reopen Live only when engaged; terminated-app/background hotword is excluded.

Official pricing checked 2026-10-09 KST: gpt-live-1 voice $0.05/minute, billed per second; backend/tools separate [O1]. Thus 10 active minutes = $0.50, 20 = $1.00, and an uninterrupted one-hour session = $3.00 before backend/AWS. These are arithmetic estimates, not measured charges or a commercial affordability verdict.

Silence/tool wait also accrues session time; WebRTC initialization bills 15 seconds credited toward a started session [O8]. Reserve creation charges for failed attempts; do not double count that credit. Server budget admission and expiry supervise the lease. Record latest cumulative usage.seconds, not a sum of cumulative updates; finalize once by session ID. Missing final usage is INCOMPLETE with a conservative reserved estimate, never zero. Track backend response IDs/tokens/tool costs separately and reconcile actual billing. Cost-policy timers and network-close delays require measured safety margin; no hard invoice guarantee is claimed.

## 11. Migration classification

| Existing component | Classification | Treatment |
| --- | --- | --- |
| Action Schema, validator, exact candidate holder, one-shot dispatch and canonical lifecycle ownership | KEEP | Remain the sole execution path; no parallel bypass |
| Model Interpreter and existing backend validation/provider adapters | ADAPT | Reuse boundaries; add planning/delegation around them, do not route every chat turn through NAVIGATE_TO extraction |
| ForegroundVoiceController | ADAPT | Its current PREPARING_MAP/mapReady/wake gate is legacy; new conversation lifecycle must not depend on rendering; preserve epoch lessons |
| MvpVoiceNavigationSession | KEEP / ADAPT at bridge | Preserve exact action/candidate identity and one-shot behavior; C4 adds explicit conversational consent mapping |
| LocalVoiceConfirmationParser | FALLBACK / ADAPT | Keep legacy command mode; do not interpret casual affirmative conversation as execution |
| SpeechRecognizer and Android TTS | FALLBACK | Existing diagnostics/recovery/regression comparison; explicit mode, single mic/output owner |
| Existing audio focus/nav priority/barge-in work | ADAPT | Apply to WebRTC capture/playout; physical revalidation required |
| Mandatory wake before every active turn; fixed command/TTS dialogue; map-first launch gate | RETIRE LATER | Remove only after new slice acceptance; retain rollback until then |
| Future low-cost foreground wake | LATER RESEARCH | Do not equate Android SpeechRecognizer with proven offline, free or reliable hotword detection |

No delete-all migration. Introduce an explicit isolated conversation prototype mode in C1; preserve legacy navigation behavior and rollback. The final default launch becomes conversation home after the relevant slice is accepted, not because this document was committed.

## 12. Sequencing and acceptance

Pause new Phase5/FUEL scenario expansion and automatic continuation of old P5 tasks while building the conversational core. Historical FUEL-01/02 and map/action results remain untouched. Safety blockers affecting a current slice may be repaired narrowly. Existing production/fuel switches remain unchanged; no Phase7 production router migration is authorized.

C1-C5 pull forward conversational foundations across prior Phase3/6 scope; they do not renumber phases or close iOS/Phase7/8/9 gates.

| Slice | Deliverable | Evidence and strict limit |
| --- | --- | --- |
| C1 | Voice home, server-owned credential, bounded foreground Live, first greeting, natural Korean, interruption and session context | At least 5 user turns with meaningful contextual replies, including correction/reference and interruption; permission/offline/expiry/close/cost checks; no tools, no navigation |
| C2 | Backend client delegation + real location/time/weather | Authorized/minimized context, denied/stale/unavailable cases, event dedupe and correction races; no navigation |
| C3 | Real place discovery/details + driving ETA | Preserve duration/rejection reasons, unique real candidate and provenance; no fabricated coordinates; no navigation |
| C4 | Conversation-to-Action bridge | Explicit natural confirmation without redundant question, ambiguity/staleness/correction/replay/unknown outcome regressions; exact local KNSDK execution |
| C5 | Conversation during active navigation | Actual nav speech priority, barge-in, clean resume/abandon, route context, return home and independent bounded voice lifecycle |

Integrated prototype acceptance (C4 navigation, C5 coexistence) uses at least FIVE user turns, not a single-command demo:
1. Ask for a roughly one-hour scenic drive; clarify duration basis if needed.
2. Supply duration interpretation/preference; get a source-backed real candidate.
3. Reject that candidate as frequently visited; keep original duration and find another.
4. Ask what is good there; explain verified facts and uncertainty.
5. Explicitly ask navigation to the unique currently bound candidate; local validation admits once.

The Bu Seok Sa / Mulya-style examples in the request are illustrative only; no actual recommendation/weather/ETA was looked up or provider call made here. Corrected/rejected place must not return through a late result. Reconnection must not revive confirmation. Physical tests use a parked device/operator for the first voice smoke; no live road-drive test is part of C1.

## 13. Official evidence and limits

Only current official OpenAI pages were used for API facts; retrieved during this task on 2026-10-09 KST. ASRA policies, thresholds, comparisons and architecture selections above are design judgments, not vendor guarantees.

- O1: [GPT-Live 1](https://developers.openai.com/api/docs/models/gpt-live-1) — duplex voice and dated duration pricing.
- O2: [GPT-6.1 Sol](https://developers.openai.com/api/docs/models/gpt-6.1-sol) — Responses tool calling and model candidate.
- O3: [Delegation and tools](https://developers.openai.com/api/docs/guides/live-delegation) — two delegation modes, application authority and event context.
- O4: [WebRTC](https://developers.openai.com/api/docs/guides/voice-webrtc) — trusted-server SDP exchange; browser example limits.
- O5: [WebSockets](https://developers.openai.com/api/docs/guides/voice-websockets) — audio streaming alternative.
- O6: [Server-side controls](https://developers.openai.com/api/docs/guides/voice-server-controls) — sideband, single owner and local playback control.
- O7: [Managing GPT-Live sessions](https://developers.openai.com/api/docs/guides/live-conversations) — greeting, transcripts, context and lifecycle.
- O8: [Voice cost optimization](https://developers.openai.com/api/docs/guides/voice-latency-cost) — active-duration accounting and initialization.

Repository evidence inspected at starting commit: MASTER, PHASE MODEL PLAN, current HANDOFF/TEST_STATUS prefixes, backend/README.md, ForegroundVoiceController.kt, VoiceConfirmation.kt and MvpVoiceNavigationSession.kt; starting commit describes map-camera fix. Full historical handoff/test bodies are preserved, not re-audited. No AGENTS.md found in the complete starting tree.

Existing release/data-rights gates remain applicable to the affected C2/C3 data flows. They do not block a documentation decision or falsely imply C1 tools are active. Native transport/device behavior and account access must be tested in C1; weather/provider evidence is a C2/C3 gate; action utterance settlement is a C4 gate; actual nav-audio overlap is a C5 gate.

## 14. Change scope and stop

Exactly five Markdown documents: this new architecture plus additive governing updates in MASTER, PHASE MODEL PLAN, CURRENT_HANDOFF and TEST_STATUS. Earlier bytes retained in the four existing files; old next-task statements are historical under the new governing prefix. No source/test/config/script/workflow/Gradle/Manifest edit. No Android implementation, APK build, device execution, paid Live/Responses inference, provider call, KNSDK action, AWS deployment or production activation. Repository/documentation read/write calls are not product API calls.

Production activation: NO. V1 complete: NO. C1: NOT STARTED.

## NEXT EXACT TASK — one only

**ASRA-C1 — GPT-6.1 Sol / Medium — GPT-LIVE FOREGROUND CONVERSATION VERTICAL SLICE / CONVERSATION HOME UI / SERVER-OWNED OPENAI CREDENTIAL / BOUNDED LIVE SESSION / ASRA FIRST GREETING / NATURAL MULTI-TURN KOREAN VOICE / INTERRUPTION / BARGE-IN / SESSION CONTEXT / NO TOOL DELEGATION YET / NO NAVIGATION EXECUTION — IMPLEMENTATION + TEST + LOCAL PHYSICAL VOICE SMOKE.**

**NEW Work task/chat REQUIRED. Do not start C1 in this architecture task.**
