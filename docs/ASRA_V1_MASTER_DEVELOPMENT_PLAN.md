# ASRA V1 — MASTER DEVELOPMENT PLAN

Version: 1.5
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
Default V1 text/reasoning runtime baseline:

1. **LOCAL/CODE** — deterministic validation, arithmetic, schemas, safety gates, transformations, state machines and other operations that do not require foundation-model judgment.
2. **GPT-6 Luna** (`gpt-6-luna`) — default low-cost/high-volume cloud model for simple intent/parameter extraction, short classification, routine conversational routing and other focused repeatable tasks.
3. **GPT-6 Sol** (`gpt-6-sol`) — primary cloud reasoning model for multi-condition place/navigation reasoning, difficult tool selection, current-information/news/web-backed answers and complex explanations.
4. **GPT-6 Astra** (`gpt-6-astra`) — escalation for the hardest reasoning/planning/research cases when Sol is insufficient or policy explicitly requires Astra.

Default router direction: **LOCAL/CODE → GPT-6 Luna → GPT-6 Sol → GPT-6 Astra**.

GPT-5.6 Luna/Terra/Sol are **legacy migration/fallback evaluation candidates only** after this policy revision; they are not default new-runtime routes. Any fallback or rollback must be justified by representative ASRA evaluation evidence for accuracy, latency, total cost, retry/escalation behavior, tool correctness and safety regressions. Do not invent a GPT-6 Terra tier: the current official GPT-6 family is Astra / Sol / Luna.

Voice/realtime model selection is a separate Phase 3/6 concern. Choosing Luna/Sol/Astra for text/reasoning does not by itself select ASRA's realtime/TTS voice model.

Verify current API availability, pricing, rate limits and model behavior again before production enablement.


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
Track request/session/platform/model/tokens/voice/search/map usage/latency/success/retry/cost.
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
