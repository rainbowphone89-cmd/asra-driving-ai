# ASRA V1 — MASTER DEVELOPMENT PLAN

Version: 1.3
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

## PLATFORM
V1 still requires Android + iOS. Implementation sequencing is now **Android-first**: complete and harden the Android V1 track first, then port the proven contracts/behaviors to iOS and close parity before V1 freeze. This changes sequencing, not V1 platform scope.
Phase 0 compared Flutter + native bridge, React Native + native bridge, and native Android/iOS + shared backend/core.

## UX
Full-screen map + minimal ASRA status + essential route info. Voice is primary.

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

## RUNTIME MODELS
LOCAL/CODE: deterministic operations
Luna: simple intent/parameters
Terra: multi-condition place/navigation reasoning
Sol: current information/news/web research/difficult explanations
Astra: complex planning/reasoning only when justified

Verify current API capabilities/pricing before implementation.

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

## SUCCESS QUESTION
> TMAP이 있는데도 사용자가 다시 ASRA를 켜는가?
