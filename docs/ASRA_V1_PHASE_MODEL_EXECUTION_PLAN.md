# ASRA V1 — PHASE & MODEL EXECUTION PLAN

Version: 1.5
Platforms: Android + iOS (Android-first implementation sequence)

## MODEL POLICY
GPT-6 Astra Medium: architecture, official-document synthesis, cross-platform design, critical blockers and next-slice audits.
GPT-6 Astra High: sparingly for Phase 0 audit, Phase 7 cost/router audit, critical blocker and V1 final audit.
GPT-6 Sol Medium: primary implementation, tests, debugging, native bridges, CI/CD, refactoring and repository work.
GPT-6 Luna: low-risk, focused, repeatable/high-volume assistance such as mechanical log triage, bulk formatting or routine classification; do not use it as the unreviewed authority for safety-critical architecture or execution policy.

Principle: **Astra designs. Sol implements. Luna assists low-risk repetitive work.**

Phase shorthand below means GPT-6 Astra / GPT-6 Sol / GPT-6 Luna unless an older model is explicitly named. GPT-5.6 Luna/Terra/Sol are legacy migration/fallback evaluation candidates only, not the default implementation or runtime baseline.

## PHASE 0
Astra Medium → Astra High independent audit once.
Verify Kakao Maps/Mobility Android+iOS, in-app navigation, SDK UI/custom options, Flutter vs React Native vs Native, bridges, place/address search, routing/rerouting, waypoints, multi-destination ETA, background GPS/audio, commercial terms, pricing/quotas, OpenAI Voice/API, runtime model roles, Windows Android build, Codemagic/TestFlight, privacy/location, variable cost.
Outputs: PHASE_0_FEASIBILITY_REPORT.md, PHASE_0_ARCHITECTURE_DECISION.md.
STOP after Phase 0.

## PHASE 1
Sol Medium; Astra only for design blockers.
Build repository structure, Android+iOS apps, map, permissions, GPS, minimal Voice-First UI, logging, CI.
Android-track gate: physical Android map/current-location PASS.
iOS gate is deferred until the iOS catch-up track. Dual-platform Phase1 closure still requires physical iPhone map/current-location PASS.

## PHASE 2
Astra Medium design + Sol Medium implementation.
Place/address → candidate → coordinate → route → render → navigation → rerouting.
Android-track gate: real Android navigation PASS.
iOS Phase2 parity is deferred to the iOS catch-up track; final dual-platform closure requires both.

## PHASE 3
Astra Medium design + Sol Medium implementation.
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
Astra Medium design + Sol Medium implementation.
Natural language → safe Action Schema. Test standard Korean, slang, profanity, dialect, hesitation, addresses, incomplete place names, contextual phrases.
Never execute free-form model output directly.

Add structured correction capture for interpretation failures:
original interpretation → user rejection/correction → corrected structured intent/action candidate → accepted/rejected outcome.
Corrections may inform session/user retrieval, but never bypass Action Schema validation.

## PHASE 5
Astra Medium design + Sol Medium implementation.
Toilet: location → candidates → driving ETA → fastest → navigate.
Fuel: remaining range → reachable stations → price if available + detour → recommend → navigate.
Android-track gate: real Android scenarios PASS.
iOS scenario parity is deferred to the iOS catch-up track.

## PHASE 6
Astra Medium design + Sol Medium implementation.
General AI conversation, current news, market info, web-backed answers, short driving-friendly speech, navigation interruption/resume.

Add conversational adaptation:
- session-level correction memory;
- bounded user-specific preference/correction memory with user controls;
- retrieval of validated prior correction patterns;
- contextual follow-up and clarification;
- natural conversational TTS behavior with barge-in and clean resume/abandon semantics.

Phase 6 does not directly retrain foundation-model weights online.

## PHASE 7
Astra Medium + Astra High audit once + Sol Medium implementation.
Default runtime router baseline: **LOCAL/CODE → GPT-6 Luna → GPT-6 Sol → GPT-6 Astra**. GPT-5.6 Luna/Terra/Sol may remain only as explicitly evaluated migration/fallback candidates; there is no default GPT-6 Terra tier. Validate accuracy, Action Schema/tool correctness, latency, total cost, retry/escalation behavior and safety regressions on representative ASRA workloads before production routing/fallback activation. Maintain cost ledger, budget guardrails and driver/day/month cost.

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
Astra Medium analysis + Sol Medium fixes.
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
Astra Medium/High audit once + Sol Medium fixes.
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
