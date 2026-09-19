# ASRA DECISIONS

## D-001 — 2026-09-19
ASRA V1 targets Android + iOS from the beginning.

## D-002 — 2026-09-19
Official local ASRA workspace is D:\ASRA. Permanent project artifacts must not be maintained under C:.

## D-003 — 2026-09-19
GitHub + D:\ASRA are permanent Sources of Truth.

## D-004 — 2026-09-19
Wadiz/crowdfunding is excluded from V1.

## D-005 — 2026-09-19
V1 focuses on Navigation + AI Driving Conversation. Phone/SMS/music/commerce/mini-app/payment are future scope.

## D-006
Date: 2026-09-19

Decision:
Official ASRA GitHub repository is rainbowphone89-cmd/asra-driving-ai.
Repository visibility: Private.
Default branch: main.

## D-007 — 2026-09-19 — Phase0 conditional native decision

Select native Android/iOS + shared backend/contracts on official SDK/OS integration evidence. Android Kotlin and iOS Objective-C SDK boundary. Flutter/RN remain technically possible but add bridge/view/runtime boundaries to native-heavy V1.
Evidence and rejected alternatives: PHASE_0_ARCHITECTURE_DECISION.md.
No app code or Phase1 authorization.

## D-008 — 2026-09-19 — Navigation and voice safety

Use Kakao Mobility in-app SDK; Maps/REST/app-to-app alone do not satisfy in-app TBT.
Schema → validation → device tool execution, versioned route state, idempotent actions.
Native audio coordinator; navigation precedes AI speech. Chained STT/router/TTS baseline.

## D-009 — 2026-09-19 — Gate and uncertainty

Phase0 reports complete; gate HOLD for ASRA commercial/branding/billing-meter confirmation (G0) and independent Astra High audit (G1).
SDK binaries, actual API access, signed builds and physical-device parity NOT RUN.
Do not treat unknown costs as zero or call document verification device PASS.

## D-010 — 2026-09-19 — Data/cost boundary

ASRA durable raw audio/precise driving trail storage default OFF.
Pseudonymous event-based driver/session/day/month cost ledger; separate gross estimate, free-quota allocation and invoice-reconciled cost.
Retention periods in report are proposals pending legal review.
D:\ASRA local state/synchronization not observed; GitHub is the only project source changed this session.
