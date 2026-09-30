# ASRA V1 — PHASE & MODEL EXECUTION PLAN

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
