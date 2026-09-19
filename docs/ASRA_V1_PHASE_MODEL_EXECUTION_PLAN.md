# ASRA V1 — PHASE & MODEL EXECUTION PLAN

Version: 1.2
Platforms: Android + iOS

## MODEL POLICY
GPT-6 Astra Medium: architecture, official-document synthesis, cross-platform design, critical blockers.
GPT-6 Astra High: sparingly for Phase 0 audit, Phase 7 cost/router audit, critical blocker, V1 final audit.
GPT-5.6 Sol Medium: primary implementation, tests, debugging, native bridges, CI/CD, refactoring, repository work.

Principle: Astra designs. Sol implements.

## PHASE 0
Astra Medium → Astra High independent audit once.
Verify Kakao Maps/Mobility Android+iOS, in-app navigation, SDK UI/custom options, Flutter vs React Native vs Native, bridges, place/address search, routing/rerouting, waypoints, multi-destination ETA, background GPS/audio, commercial terms, pricing/quotas, OpenAI Voice/API, runtime model roles, Windows Android build, Codemagic/TestFlight, privacy/location, variable cost.
Outputs: PHASE_0_FEASIBILITY_REPORT.md, PHASE_0_ARCHITECTURE_DECISION.md.
STOP after Phase 0.

## PHASE 1
Sol Medium; Astra only for design blockers.
Build repository structure, Android+iOS apps, map, permissions, GPS, minimal Voice-First UI, logging, CI.
Gate: physical Android + iPhone map/current-location PASS.

## PHASE 2
Astra Medium design + Sol Medium implementation.
Place/address → candidate → coordinate → route → render → navigation → rerouting.
Gate: real navigation Android+iOS PASS.

## PHASE 3
Astra Medium design + Sol Medium implementation.
Microphone, speech input, TTS, interruption, audio session, latency, navigation-audio priority.
Gate: voice command works on both.

## PHASE 4
Astra Medium design + Sol Medium implementation.
Natural language → safe Action Schema. Test standard Korean, slang, profanity, dialect, hesitation, addresses, incomplete place names, contextual phrases.
Never execute free-form model output directly.

## PHASE 5
Astra Medium design + Sol Medium implementation.
Toilet: location → candidates → driving ETA → fastest → navigate.
Fuel: remaining range → reachable stations → price if available + detour → recommend → navigate.
Gate: real Android/iOS scenarios PASS.

## PHASE 6
Astra Medium design + Sol Medium implementation.
General AI conversation, current news, market info, web-backed answers, short driving-friendly speech, navigation interruption/resume.

## PHASE 7
Astra Medium + Astra High audit once + Sol Medium implementation.
LOCAL/Luna/Terra/Sol/Astra router; accuracy/latency/cost fallback; cost ledger; budget guardrails; driver/day/month cost.

## PHASE 8
Astra Medium analysis + Sol Medium fixes.
Android: Windows → physical device.
iOS: GitHub → Codemagic → TestFlight → iPhone.
Run at least 100 real voice-command scenarios.

## PHASE 9
Astra Medium/High audit once + Sol Medium fixes.
Freeze scope, crash/recovery, privacy, cost guardrails, telemetry, Android/iOS parity, documentation and HANDOFF.
Output: ASRA_V1_RELEASE_CANDIDATE_REPORT.md.

## CONTINUITY
Before every session read MASTER → PHASE PLAN → CURRENT HANDOFF, inspect Git state, and continue only the exact next task. Do not re-plan completed phases.
