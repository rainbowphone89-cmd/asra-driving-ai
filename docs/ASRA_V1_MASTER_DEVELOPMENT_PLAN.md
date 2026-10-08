# ASRA V1 — MASTER DEVELOPMENT PLAN

## Governing update — Conversation-first architecture freeze — 2026-10-09 KST

**A — CONVERSATION-FIRST ARCHITECTURE READY. Design/docs only. C1 NOT STARTED. Production activation NO; V1 complete NO.**

Authoritative design: [ASRA_CONVERSATION_FIRST_PRODUCT_ARCHITECTURE.md](ASRA_CONVERSATION_FIRST_PRODUCT_ARCHITECTURE.md).
Starting remote main `9a479711f51bc199d49fdd7a7f99a033b1915977` / tree `97b75e467cd6ae95f0887eb50e81ad5dc0855814` matched.

This update governs product identity and the next sequence over older statements below. ASRA is an AI voice assistant first; navigation is a tool/action layer. Normal launch target is ASRA_CONVERSATION_HOME with minimal orb, small controls and transient status, permitted context prepared independently of map readiness, and ASRA greeting first. No default map or required voice/current-location button; no mandatory wake phrase for each active conversational turn. Full-screen KNNaviView belongs to ASRA_NAVIGATION_MODE after local action admission; return home after arrival/cancellation and retire execution authority.

Three separate authorities: GPT-Live conversation (`gpt-live-1`); ASRA backend reasoning/tools (Responses `gpt-6.1-sol` candidate); Android Action Layer as sole KNSDK executor. Select application-managed CLIENT DELEGATION and native Android WebRTC media with server-owned session creation/sideband. Project API key stays server-side. This changes no active runtime code/config.

A uniquely bound real provider candidate plus a settled explicit “거기로 안내해봐” can itself confirm navigation; no redundant “안내할까요?” is required. Ambiguity, partial/corrected speech, stale proposal or changed identity/revision require clarification and fresh validation. Never execute model-generated coordinates or free-form output. Preserve existing one-shot, lifecycle, evidence and permission gates. Session-only memory retains constraints/rejections; permanent personal memory and learning writes remain deferred. Kakao turn-by-turn audio outranks ASRA speech, enforced locally.

Phase5/FUEL expansion and automatic continuation of older P5 next-task statements are PAUSED for the conversational core. C1 foreground conversation -> C2 delegated location/weather -> C3 real places/ETA -> C4 safe action bridge -> C5 navigation coexistence. One task at a time. Historical phases/evidence stay valid in their original scope; this does not backfill physical regression or iOS parity. Older map-first/two-layer/mandatory-confirmation-dialog assumptions below are historical where inconsistent; long-term-memory sections remain later scope, not first-slice work.

Lifecycle is bounded, with server-controlled cost admission, foreground ownership, idle close, limited reconnect and stale authority retirement. Full device compatibility, real Korean conversation and nav-audio overlap are NOT yet proven. The linked architecture records prototype limits, real provider/data-flow gates and the distinction between design readiness and implementation PASS.

**Exactly one NEXT EXACT TASK:** ASRA-C1 — GPT-6.1 Sol / Medium — GPT-LIVE FOREGROUND CONVERSATION VERTICAL SLICE / CONVERSATION HOME UI / SERVER-OWNED OPENAI CREDENTIAL / BOUNDED LIVE SESSION / ASRA FIRST GREETING / NATURAL MULTI-TURN KOREAN VOICE / INTERRUPTION / BARGE-IN / SESSION CONTEXT / NO TOOL DELEGATION YET / NO NAVIGATION EXECUTION — IMPLEMENTATION + TEST + LOCAL PHYSICAL VOICE SMOKE.

**NEW Work task/chat REQUIRED. Do not start C1 inside this architecture task.**

The original Version 1.6 baseline remains preserved below. This dated additive product decision takes precedence over its UX/ASRA BRAIN/sequence paragraphs where they conflict; Android+iOS V1 scope and release gates are unchanged.

<!-- Historical baseline and evidence below: preserved; the governing update above takes precedence. -->

Version: 1.6
Status: OFFICIAL DEVELOPMENT BASELINE
Local Source of Truth: D:\ASRA
Platforms: Android + iOS
Market: South Korea

## PRODUCT
ASRA is a Voice-First AI Driving Assistant.

> 운전 중에는 화면을 조작하지 않는다. ASRA에게 말한다.

V1 validates:
1. Natural Korean speech → real navigation action
2. Situation/request → ASRA determines destination and executes navigation
3. AI/current-information conversation while navigation continues

## V1 INCLUDED
Android, iOS, GPS, map, place/address search, car routing, turn-by-turn navigation, rerouting, voice input/output, natural-language destination/waypoint/route modification, contextual toilet/fuel/place search, user-provided remaining range, fuel price integration when available, current news/market information, general AI conversation, navigation audio priority, model routing, cost/error/latency telemetry.

## V1 EXCLUDED
Phone, SMS, Melon, YouTube Music, Calendar, OBD, vehicle control, terminated-app custom wake word, advanced CarPlay/Android Auto, deep long-term family memory, reservations, payments, advertising, affiliate monetization, Wadiz/crowdfunding.

## FUTURE PLANNED CAPABILITY — DRIVE AWARENESS / ROAD INTELLIGENCE

Status: **PLANNED / INACTIVE**. This does not add a new active Phase, change the current Phase 5 FUEL sequence, or alter CURRENT_HANDOFF's NEXT EXACT TASK.

Kakao Map / Kakao Navi remain ASRA's map, route and navigation foundation. Future public-road data may be evaluated only as an additional evidence layer over the currently observed active route, not as a replacement navigation engine.

Long-term product direction:
- **COMMAND AI**: the driver explicitly asks ASRA to navigate, search or modify a trip.
- **DRIVE AWARENESS**: during an active trip, ASRA may observe approved route-ahead evidence and decide whether a proactive spoken intervention is relevant.

Future evidence flow:
Kakao route → ASRA active-guidance/route observation → approved public-road evidence → evidence validation → eligibility/relevance → decision → optional voice intervention → only then any separately authorized navigation action.

Candidate research domains include live traffic/road events, VMS, known road-risk segments, roadside/rest facilities, future EV charging under an **ASRA ENERGY** umbrella, supplementary Fuel evidence, and long-term CCTV/vision research. Source availability, rights, coverage, freshness, identifiers, directionality, route projection and real-time semantics are **RESEARCH REQUIRED / VALIDATION REQUIRED** before activation.

Claim classes must remain distinct:
- **KNOWN RISK / REGISTERED FACT**: a segment is registered as a known risk/managed segment.
- **LIVE CONDITION**: a condition is observed now by sufficiently qualified live evidence.
- **PREDICTED RISK**: current evidence supports only a possibility/prediction.

Do not promote one class into another. Observation alone also does not require speech: relevance/eligibility/decision gates must minimize alert fatigue.

Detailed planned research: [ASRA Drive Awareness / Road Intelligence](ASRA_DRIVE_AWARENESS_ROAD_INTELLIGENCE.md).

## PLATFORM
V1 still requires Android + iOS. Implementation sequencing is now **Android-first**: complete and harden the Android V1 track first, then port the proven contracts/behaviors to iOS and close parity before V1 freeze. This changes sequencing, not V1 platform scope.
Phase 0 compared Flutter + native bridge, React Native + native bridge, and native Android/iOS + shared backend/core.

## UX
Full-screen map + minimal ASRA status + essential route info. Voice is primary.

### CONVERSATIONAL VOICE QUALITY — V1 REQUIREMENT
ASRA must sound and behave like a conversational AI, not a rigid legacy navigation TTS.

V1 quality target:
- natural Korean prosody, pacing, pauses and emphasis suitable for ordinary conversation;
- low-latency turn taking;
- immediate barge-in: when the driver starts speaking, noncritical ASRA speech yields promptly;
- navigation safety audio keeps higher priority than general AI conversation;
- after an interruption, ASRA resumes or cleanly abandons the prior conversational turn without losing context;
- short driving-friendly answers by default, with expansion on request;
- no robotic phrase stitching for ordinary dialogue when a conversational voice path is available.

This is a product-quality gate, not a promise that one specific vendor/model will always be used. Phase 3 establishes the audio/interruption foundation; Phase 6 establishes conversational behavior; Phase 8 validates perceived naturalness and real-driving interruption/resume.

## SAFETY PRIORITY
1. safety/urgent navigation
2. turn-by-turn
3. direct user command
4. AI conversation
5. optional proactive information

Never fabricate a destination.

## ASRA BRAIN
Natural Language → Structured Action Schema → Validation/Safety → Tool execution.
Never connect free-form LLM output directly to navigation SDK calls.

ASRA has two cooperating behavior layers:
1. Conversation layer: understand, explain, ask/answer, maintain context, and learn bounded user preferences/corrections.
2. Action layer: convert only validated structured intent into navigation/tool actions.

A conversational correction must never directly rewrite or bypass the Action Schema safety boundary.

## RUNTIME MODELS
**PLANNED V1 text/reasoning runtime baseline — DOCUMENTED ONLY / NOT ACTIVE.** The user-directed v1.6 policy does not change the current ASRA product runtime, model API code/config, availability or activation status.

1. **LOCAL/CODE** — deterministic validation, arithmetic, schemas, safety gates, transformations and state machines.
2. **GPT-6 Luna** (`gpt-6-luna`) — planned low-cost tier for focused intent/parameter extraction, classification and routine conversational routing.
3. **GPT-6.1 Sol** (`gpt-6.1-sol`) — planned primary reasoning candidate for multi-condition place/navigation reasoning, difficult tool selection, current-information/news/web-backed answers and complex explanations, subject to the Phase 7 gate below.
4. **GPT-6 Astra** (`gpt-6-astra`) — escalation for the hardest reasoning/planning/research cases or an explicitly justified policy requirement.

Planned router direction: **LOCAL/CODE → GPT-6 Luna → GPT-6.1 Sol → GPT-6 Astra**.

GPT-6 Sol (`gpt-6-sol`) becomes a **legacy fallback / rollback evaluation candidate**; its historical uses remain valid. GPT-5.6 Luna/Terra/Sol retain their legacy candidate status. Every fallback still requires representative quality, safety, latency, cost and tool/action evidence. No additional runtime tier is introduced.

Voice/realtime model selection remains a separate Phase 3/6 concern; selecting a text/reasoning model does not choose realtime/TTS voice. Reverify API availability, endpoint/tool compatibility, pricing, limits and behavior before production enablement.

## GPT-6.1 SOL RUNTIME MIGRATION GATE
Phase 7 owns migration/evaluation and promotion. Current stage is **Stage 0: DOCUMENTED ONLY**. [Full decision, official evidence and migration contract](ASRA_GPT_6_1_SOL_DEVELOPMENT_AND_RUNTIME_MIGRATION_PLAN.md).

Evaluate a fixed representative ASRA dataset covering Korean navigation, ambiguous/colloquial/slang inputs, place/address reasoning, waypoint/route changes, toilet/fuel and multi-condition scenarios, Action Schema generation, tool selection, web-backed current information, clarification, safety refusal, malformed/incomplete inputs and retry/escalation. Measure action/schema/tool correctness, dangerous wrong-action regressions, destination/parameter accuracy, clarification, latency p50/p95, tokens/cache use, cost per interaction/session/active driver day/month, retry/Astra escalation/fallback rates and error/hallucination taxonomy.

Progression: documented-only → offline evaluation without navigation effects → optional shadow/non-action validation without duplicate real effects → staged primary candidate → production primary only after Phase 7 approval → maintained rollback readiness. Rollback capability must already be proven before production promotion. Compare GPT-6.1 Sol with available GPT-6 Sol and difficult-case Astra references; a reference is not an automatic default.

Promotion requires **NO MATERIAL SAFETY REGRESSION**, no validation bypass, acceptable exact tool/action behavior and documented quality/cost/latency tradeoffs. Establish numeric acceptance thresholds from baseline data; none is invented here. Reject/roll back unsafe action/tool/schema regressions, materially worse malformed calls, unstable retries, unacceptable driving latency, unjustified budget overrun, significant telemetry regressions or unstable required availability/limits. Rollback always preserves Action Schema validation.

Evaluate/use Responses API for future GPT-6.1 Sol tool calling; compatibility and rollout must be explicitly approved within Phase 7. This does not silently switch any existing production API. Evaluate prompt caching for stable system/contracts without promising a hit rate or saving. Dated official facts and activation-time reverification are in the linked plan.


## LEARNING & DATA FLYWHEEL — PRODUCT ASSET

ASRA should improve from real user corrections without performing uncontrolled live model-weight training.

Example:
- User: "가는 길에 싼 주유소 찾아줘."
- ASRA misinterprets or chooses the wrong intent/result.
- User: "아니, 그거 말고 지금 경로에서 거의 안 돌아가는 데."
- ASRA corrects the interpretation.
- The correction event becomes structured learning evidence.

### ADAPTATION LEVELS

1. SESSION CORRECTION
- Apply the correction immediately inside the current conversation/session.
- Prefer the corrected interpretation for later similar turns in the same session when context supports it.

2. USER-SPECIFIC MEMORY
- With user control/consent, retain bounded preferences and stable correction patterns for that user.
- Examples: preferred answer style, preferred interpretation of recurring phrases, route/search preferences.
- Do not turn one correction into an irreversible rule; allow overwrite, contradiction and deletion.

3. RETRIEVAL-BASED PRODUCT LEARNING
- Store validated/de-identified correction patterns in a retrieval/evaluation knowledge layer.
- For later similar inputs, retrieve prior accepted correction patterns as evidence for intent interpretation, ranking or response generation.
- This does not require fine-tuning and can improve behavior immediately after safe validation/deployment.

4. OFFLINE GLOBAL IMPROVEMENT
- Aggregate correction events into evaluation sets, failure taxonomies, prompt/schema/tool rules, router policies and product logic.
- Fine-tuning or model training is optional later, not required for the flywheel.
- No single user's correction may automatically become a global rule.

### CORRECTION EVENT — MINIMUM LOGICAL RECORD

A correction-learning record should be able to represent:
- original user utterance or privacy-preserving derived representation;
- relevant bounded driving/conversation context;
- original ASRA interpretation/answer/action proposal;
- model/router/tool/schema versions;
- user rejection/correction signal;
- corrected user intent or accepted interpretation;
- final accepted answer/action outcome when known;
- confidence and ambiguity;
- safety relevance;
- consent/retention/provenance metadata.

Raw audio, exact location traces and unnecessary personal content should not be retained merely because they are available.

### PROMOTION RULE

A correction may move from raw event → candidate pattern → validated pattern → production retrieval/rule only after evidence checks appropriate to its risk.

Navigation/action corrections require stricter validation than harmless conversational style corrections.

Global learning must be:
- reversible;
- versioned;
- testable against held-out regressions;
- attributable to data/provenance;
- protected against one-user poisoning, sarcasm, abuse, accidental corrections and contradictory feedback.

### DATA MOAT

The valuable asset is not simply "a lot of raw logs." The durable ASRA asset is a high-quality proprietary corpus of:
- real driving-language utterances;
- correction pairs;
- accepted intent/action labels;
- failure cases and recovery sequences;
- route/place/fuel/toilet conversational patterns;
- Korean slang/dialect/hesitation mappings;
- barge-in/interruption/recovery traces;
- evaluation sets and failure taxonomy;
- user-preference patterns where lawfully retained;
- model/tool/router performance outcomes.

Data value depends on lawful rights, user controls, provenance, label quality, de-identification, deletion capability, security and reproducibility. Poorly governed raw location/voice data can be a liability rather than an asset.

### SAFETY BOUNDARY

Learning may change what ASRA proposes or how it interprets language, but it may not silently weaken:
- destination validation;
- active-navigation ownership/invalidation contracts;
- route safety gates;
- provider evidence requirements;
- execution confirmation rules.

Learned behavior still passes the same structured validation/safety/tool-execution boundary.

## COST TELEMETRY
Track request/session/platform/model/tokens/voice/search/map usage/latency/success/retry/cost, including uncached input, cached input, output, cache hit ratio, reasoning effort, fallback and Astra escalation; account for applicable cache-write/tool charges separately.
Calculate cost per navigation session and active driver/day/month.

## DEVELOPMENT ENVIRONMENT
Windows PC + Android physical device + iPhone physical device.
GitHub = remote source of truth.
Android builds on Windows.
iOS uses Codemagic/cloud macOS + TestFlight.

## LOCAL STORAGE — CRITICAL
Official local workspace: D:\ASRA

Permanent ASRA source code, docs, scripts, logs, tests and project artifacts MUST remain under D:\ASRA.
Do not create competing ASRA project copies under C:\Users, Desktop, Downloads or Documents unless explicitly approved.
System/tool caches are exempt where required.

## SOURCES OF TRUTH
1. D:\ASRA
2. ASRA GitHub repository
AWS is runtime infrastructure, not source-code authority.

## SESSION START — MANDATORY
Every Work/Chat/new/resumed session reads in order:
1. docs/ASRA_V1_MASTER_DEVELOPMENT_PLAN.md
2. docs/ASRA_V1_PHASE_MODEL_EXECUTION_PLAN.md
3. docs/ASRA_CURRENT_HANDOFF.md
Then inspect Git status/latest commit.
Do not restart planning or repeat completed work.

## SESSION END — MANDATORY
Test where possible, commit verified code, update HANDOFF/DECISIONS/TEST_STATUS/COST_LEDGER as relevant, and record exactly one next task.

## PHASES
0 Architecture & Dual-Platform Feasibility Freeze
1 Cross-Platform Foundation + Map + GPS
2 Dual-Platform Real Navigation
3 Dual-Platform Voice
4 ASRA Natural-Language Navigation Brain
5 Situation Engine
6 Driving AI Conversation + Current Information
7 Model Router + Cost Engine + Telemetry
8 Android/iOS Real Driving QA
9 V1 Freeze & Beta Readiness

## PHASE RULE
Android-first sequencing:
1. For the Android track: Inspect → verify → implement the current Android phase → physical Android evidence → blockers → commit → HANDOFF → STOP.
2. An Android phase gate may advance the **Android track** to the next phase even while iOS for that phase remains deferred.
3. After Android V1 functionality and Android driving QA are complete, run the iOS catch-up track from Phase1 through parity using the already-proven contracts/behaviors.
4. **V1 final freeze/release still requires both Android + iOS gates to pass.**
Do not silently treat an Android-only PASS as a dual-platform PASS.

## CONTINUITY
If Work usage is exhausted, continue in normal Chat from MASTER + PHASE PLAN + CURRENT HANDOFF + latest Git commit. When Work returns, resume from the same state.

## SECURITY
Never store API keys/secrets/tokens in Git/docs. Do not commit secret .env files. Minimize exact location/driving-data storage.

For learning/telemetry data:
- collect the minimum needed for the stated product purpose;
- separate product analytics from correction-learning datasets;
- prefer derived/de-identified features when exact raw content is unnecessary;
- support retention limits, deletion and provenance tracking;
- never treat silent collection as permission for unrestricted model training or resale.

## SUCCESS QUESTION
> TMAP이 있는데도 사용자가 다시 ASRA를 켜는가?
