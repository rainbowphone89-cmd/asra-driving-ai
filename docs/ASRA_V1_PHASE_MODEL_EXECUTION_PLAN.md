# ASRA V1 — PHASE & MODEL EXECUTION PLAN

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

Development model policy remains unchanged: this materially cross-subsystem architecture task requests Astra / Medium; C1 implementation uses GPT-6.1 Sol / Medium. C1-C5 pull forward conversation foundations across Phase3/6; do not renumber phases, reopen completed historical gates, or activate the Phase7 runtime router. No C2-C5 implementation is authorized by the next C1 task.

<!-- Historical baseline and evidence below: preserved; the governing update above takes precedence. -->

Version: 1.6
Platforms: Android + iOS (Android-first implementation sequence)

## MODEL POLICY
Effective for new work after D285 under the user-directed v1.6 decision. Historical model choices and completed/in-flight task provenance remain valid.

| Task class | Model / reasoning | Role |
| --- | --- | --- |
| Kotlin implementation, deterministic tests, debugging, narrow repairs, native bridges, CI/CD, refactoring, repository work and ordinary bounded implementation slices | GPT-6.1 Sol / Medium | Primary implementation |
| Routine design/evidence audits, post-implementation independent audits, bounded cross-file contract review, implementation planning and evidence synthesis without critical architectural dispute | GPT-6.1 Sol / High | Primary ordinary design/audit |
| Multi-subsystem architecture, contradictory contracts, authority/ownership disputes, production activation design, critical safety boundaries, difficult official-document synthesis affecting irreversible architecture, or unresolved critical ambiguity from a Sol audit | GPT-6 Astra / Medium | Materially justified architecture escalation |
| Critical blockers, Phase 7 final router audit, justified atomic production enablement final audit, V1 final audit and release-candidate safety/architecture review | GPT-6 Astra / High | Sparing critical/final audit |
| Unavailable GPT-6.1 Sol, evidence of regression requiring fallback, or an already-started task under the old policy | GPT-6 Sol / prior justified setting | Legacy development fallback / in-flight-task compatibility only |
| Low-risk repetitive/high-volume work, mechanical log triage, bulk formatting and routine classification | GPT-6 Luna / task-appropriate setting | Assistance; never final critical architecture/safety authority |

Principle: **GPT-6.1 Sol handles most design, audit and implementation. GPT-6 Astra adjudicates critical architecture and final gates. GPT-6 Luna assists low-risk repetitive work.**

Astra is not the default for ordinary implementation or independent audits. Escalation must identify the material unresolved architecture/safety question. GPT-6 Sol is not a new-task default unless GPT-6.1 Sol is unavailable or regression evidence requires fallback. GPT-5.6 Luna/Terra/Sol remain legacy migration/fallback evaluation candidates. No historical task is invalidated or silently rewritten.

Development policy and planned runtime policy are distinct. Official evidence, dated prices, Phase 7 promotion/rollback gates and the model-selector-only supersession of the unstarted post-D285 audit are recorded in [GPT-6.1 Sol development and runtime migration plan](ASRA_GPT_6_1_SOL_DEVELOPMENT_AND_RUNTIME_MIGRATION_PLAN.md).

## PHASE 0
Historical Phase 0 model provenance remains valid. Newly authorized ordinary review uses GPT-6.1 Sol High; critical architecture escalates to Astra Medium, with Astra High used sparingly for a justified critical/final audit.
Verify Kakao Maps/Mobility Android+iOS, in-app navigation, SDK UI/custom options, Flutter vs React Native vs Native, bridges, place/address search, routing/rerouting, waypoints, multi-destination ETA, background GPS/audio, commercial terms, pricing/quotas, OpenAI Voice/API, runtime model roles, Windows Android build, Codemagic/TestFlight, privacy/location, variable cost.
Outputs: PHASE_0_FEASIBILITY_REPORT.md, PHASE_0_ARCHITECTURE_DECISION.md.
STOP after Phase 0.

## PHASE 1
GPT-6.1 Sol Medium implementation + GPT-6.1 Sol High ordinary design. Astra only for materially justified blocker/architecture escalation.
Build repository structure, Android+iOS apps, map, permissions, GPS, minimal Voice-First UI, logging, CI.
Android-track gate: physical Android map/current-location PASS.
iOS gate is deferred until the iOS catch-up track. Dual-platform Phase1 closure still requires physical iPhone map/current-location PASS.

## PHASE 2
GPT-6.1 Sol High ordinary design + GPT-6.1 Sol Medium implementation. Astra only for critical architecture escalation.
Place/address → candidate → coordinate → route → render → navigation → rerouting.
Android-track gate: real Android navigation PASS.
iOS Phase2 parity is deferred to the iOS catch-up track; final dual-platform closure requires both.

## PHASE 3
GPT-6.1 Sol High ordinary design + GPT-6.1 Sol Medium implementation. Astra only for critical architecture escalation.
Microphone, speech input, conversational TTS, interruption, barge-in, audio session, latency, navigation-audio priority.

Voice foundation requirements:
- natural conversational Korean voice path rather than legacy robotic phrase stitching for ordinary dialogue;
- driver speech can interrupt noncritical ASRA speech promptly;
- navigation safety audio wins priority;
- interruption/resume state is explicit and testable;
- latency/prosody metrics are recorded for later Phase 8 quality gates.

Android-track gate: voice command works on Android with physical-device evidence, including interruption/barge-in behavior.
iOS audio/session parity is deferred to the iOS catch-up track.

## PHASE 4
GPT-6.1 Sol High ordinary design + GPT-6.1 Sol Medium implementation. Astra only for critical architecture escalation.
Natural language → safe Action Schema. Test standard Korean, slang, profanity, dialect, hesitation, addresses, incomplete place names, contextual phrases.
Never execute free-form model output directly.

Add structured correction capture for interpretation failures:
original interpretation → user rejection/correction → corrected structured intent/action candidate → accepted/rejected outcome.
Corrections may inform session/user retrieval, but never bypass Action Schema validation.

## PHASE 5
GPT-6.1 Sol High ordinary design + GPT-6.1 Sol Medium implementation. Astra only for critical architecture escalation.
Toilet: location → candidates → driving ETA → fastest → navigate.
Fuel: remaining range → reachable stations → price if available + detour → recommend → navigate.
Android-track gate: real Android scenarios PASS.
iOS scenario parity is deferred to the iOS catch-up track.

## PHASE 6
GPT-6.1 Sol High ordinary design + GPT-6.1 Sol Medium implementation. Astra only for critical architecture escalation.
General AI conversation, current news, market info, web-backed answers, short driving-friendly speech, navigation interruption/resume.

Add conversational adaptation:
- session-level correction memory;
- bounded user-specific preference/correction memory with user controls;
- retrieval of validated prior correction patterns;
- contextual follow-up and clarification;
- natural conversational TTS behavior with barge-in and clean resume/abandon semantics.

Phase 6 does not directly retrain foundation-model weights online.

## PHASE 7
GPT-6.1 Sol High analysis/evaluation design + GPT-6.1 Sol Medium implementation + Astra High one critical/final router audit.
Planned runtime router baseline: **LOCAL/CODE → GPT-6 Luna → GPT-6.1 Sol → GPT-6 Astra**. GPT-6 Sol is a legacy fallback/rollback evaluation candidate; GPT-5.6 candidates retain their historical status. This documentation does not change active runtime code/config or authorize model/provider/navigation calls.

Phase 7 must close the [GPT-6.1 Sol runtime migration gate](ASRA_GPT_6_1_SOL_DEVELOPMENT_AND_RUNTIME_MIGRATION_PLAN.md): fixed representative Korean navigation/action/conversation workloads, candidate/reference comparison, Action Schema/tool safety, clarification, latency p50/p95, token/cache costs, retry/fallback/Astra escalation and documented failure taxonomy. Progress only from documented-only to offline, optional non-action shadow, staged candidate, then production after the gate; establish rollback readiness before production. No material safety regression or validation bypass is acceptable. Data-derived quality/cost/latency thresholds and approved budgets are required; do not invent numerical superiority thresholds. Maintain cost ledger and per interaction/session/driver-day/month costs. Voice/realtime selection remains Phase 3/6.

Build the ASRA Learning/Data Flywheel:
- correction-event schema and provenance;
- de-identification/minimization pipeline;
- user-vs-global learning separation;
- candidate-pattern retrieval store;
- failure taxonomy and evaluation datasets;
- promotion/version/rollback rules;
- poisoning/contradiction/low-confidence guards;
- model/router/tool/prompt performance attribution.

Fine-tuning is optional and must never be the only learning mechanism.

## PHASE 8
GPT-6.1 Sol High analysis + GPT-6.1 Sol Medium fixes. Astra only for critical blocker escalation.
Android-first: complete Android real-driving QA first on Windows → physical Android device, including at least 100 real voice-command scenarios.

QA must include:
- naturalness of conversational voice;
- barge-in and interruption latency;
- navigation-audio priority;
- conversation resume after turn-by-turn interruption;
- user correction/recovery scenarios where the first interpretation is wrong;
- repeated/similar-query checks showing validated correction retrieval improves the next answer without weakening action safety;
- regression checks preventing one correction from incorrectly generalizing.

Then run the iOS catch-up/parity track through GitHub → Codemagic → TestFlight → iPhone, including corresponding iOS real-driving QA before Phase9.

## PHASE 9
Astra Medium/High final audit once, as materially justified + GPT-6.1 Sol Medium fixes.
Freeze scope, crash/recovery, privacy, cost guardrails, telemetry, Android/iOS parity, documentation and HANDOFF.

V1 freeze also audits:
- conversational voice quality gates;
- correction-memory behavior and user controls;
- learning-data retention/deletion/provenance;
- separation of personal memory from de-identified/global learning;
- reproducible evaluation of promoted correction patterns;
- confirmation that learning cannot bypass navigation safety contracts.

Output: ASRA_V1_RELEASE_CANDIDATE_REPORT.md.

## FUTURE CAPABILITY RESEARCH — NOT AN ACTIVE PHASE

[ASRA Drive Awareness / Road Intelligence](ASRA_DRIVE_AWARENESS_ROAD_INTELLIGENCE.md) is a **PLANNED, INACTIVE** capability direction. It does not add or renumber a Phase and does not change the active Phase 5 FUEL sequence.

When future validation is explicitly scheduled, the preferred first research slice is limited to:
1. route-ahead traffic-flow / road-event evidence;
2. VMS evidence;
3. known icing-risk segments.

Before implementation, validate source/API availability, terms, quotas/cost, nationwide coverage, update cadence, coordinates/reference system, road/link identifiers, directionality, route-polyline projection, timestamps/staleness, duplicate/conflicting evidence, source authority, unavailable/offline behavior and user-speech thresholds. A canonical mapping layer based on a suitable national road-link system is a research question, not an approved design.

Kakao remains the navigation foundation. Public-road data, if validated later, is an evidence layer only. No current provider contract, FUEL gate or NEXT EXACT TASK changes because of this planned capability.

## CONTINUITY
Before every session read MASTER → PHASE PLAN → CURRENT HANDOFF, inspect Git state, and continue only the exact next task. Do not re-plan completed phases.
