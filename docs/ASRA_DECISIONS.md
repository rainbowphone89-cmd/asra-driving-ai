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

## D-007 — 2026-09-19 — Phase0 conditional native decision (historical; revised by D-011)

Select native Android/iOS + shared backend/contracts on official SDK/OS integration evidence. Android Kotlin and iOS Objective-C SDK boundary. Flutter/RN remain technically possible but add bridge/view/runtime boundaries to native-heavy V1.
Evidence and rejected alternatives: PHASE_0_ARCHITECTURE_DECISION.md.
No app code or Phase1 authorization.

## D-008 — 2026-09-19 — Navigation and voice safety (historical; refined by D-012)

Use Kakao Mobility in-app SDK; Maps/REST/app-to-app alone do not satisfy in-app TBT.
Schema → validation → device tool execution, versioned route state, idempotent actions.
Native audio coordinator; navigation precedes AI speech. Chained STT/router/TTS baseline.

## D-009 — 2026-09-19 — Gate and uncertainty (historical; current status D-014)

Phase0 reports complete; gate HOLD for ASRA commercial/branding/billing-meter confirmation (G0) and independent Astra High audit (G1).
SDK binaries, actual API access, signed builds and physical-device parity NOT RUN.
Do not treat unknown costs as zero or call document verification device PASS.

## D-010 — 2026-09-19 — Data/cost boundary (historical; refined by D-013)

ASRA durable raw audio/precise driving trail storage default OFF.
Pseudonymous event-based driver/session/day/month cost ledger; separate gross estimate, free-quota allocation and invoice-reconciled cost.
Retention periods in report are proposals pending legal review.
D:\ASRA local state/synchronization not observed; GitHub is the only project source changed this session.

## D-011 — 2026-09-19 — Audit-corrected framework and Kakao boundaries

Supersedes D-007's selection strength; retains Native as **PREFERRED CANDIDATE / NOT YET EMPIRICALLY PROVEN LOWEST-RISK**.
Flutter/RN may keep SDK/GPS/audio/critical navigation native and share only the shell.
Evidence-based comparison is required before Phase1; a limited spike only if necessary and separately authorized. No prototype now.

Primary Navigation: Kakao Mobility 카카오내비 길찾기 SDK(내장형), including its navigation renderer.
Route/ETA: Navi REST/Mobility Routing APIs.
Place/address/coordinate: Kakao Maps REST Local.
Maps Android/iOS mobile SDK is not a default required dependency. Add only for demonstrated separate-map need and inspect lifecycle/render/location/keys/quota/billing/privacy/branding.
Kakao Navi app-to-app is not the V1 Navigation Tool.

iOS preferred candidate: Swift shell + thin Objective-C Navigation adapter. UIKit view boundary does not require UIKit-only or Objective-C-only application. SwiftUI shell remains possible; compile NOT RUN.

## D-012 — 2026-09-19 — Coordinate, mutation and voice contracts

Refines D-008; detailed contracts in PHASE_0_ARCHITECTURE_DECISION.md sections3–6.
Local coordinate output does not directly enter the SDK. Canonical Location includes CRS/axes/units/precision/provenance/timestamps; KATEC↔REST enum equivalence is unverified. Known-point round-trip/independent location evidence is a pre-Phase1 gate.

Mutation state includes navigation_session_id/epoch/revision, mutation/action/idempotency IDs, expiry, bound confirmation and optional provider operation ID. ACCEPTED is not APPLIED. Automatic reroute, stop/start, late callbacks, reconnect and process death require reconciliation. No unconditional atomic swap/rollback or old-route preservation promise.

Native audio coordinator remains; SDK focus/session ownership is unverified. Chained STT/text/validator/TTS is **BASELINE CANDIDATE**, compared with Realtime, GPT-Live and hybrid under the same validator/local safety boundary. Device audio preemption remains local. Real comparison is required before Phase3; no code here.
Secure ATS by default; minimum domain-scoped exceptions require vendor/build evidence.

## D-013 — 2026-09-19 — Data, billing and provider boundaries

Refines D-010. Feasibility DATA FLOW MATRIX separates Local/route/device fields and device/backend/Kakao/OpenAI destinations. Kakao→OpenAI permission remains OPEN; inference/log/cache/embedding/training/abuse/storage are distinct. OS permission does not replace explicit third-party AI sharing permission. Legal applicability remains LEGAL REVIEW REQUIRED.

Cost Ledger adds provider account/app/SKU/mode/window/quota/invoice/adjustment dimensions with nullable unavailable vendor IDs. Aggregate invoice match does not prove driver attribution. Public unit price is not driver cost; request=session/GPS tick/reroute is forbidden without meter evidence. ASRA Maps free entitlement UNKNOWN.

The prior30-day/13-month figures are not adopted retention requirements; non-content reconciliation evidence needs a purpose/legal/invoice-dispute retention decision. Raw audio/precise trail durable storage remains OFF by default.

Control plane, realtime media plane and local navigation safety are separate. Tool Registry and six provider capabilities are separate; versioned ASRA-owned envelopes contain vendor objects within adapters. No alternate navigation provider implementation or V1 scope expansion.

## D-014 — 2026-09-19 — Correction gate

Status: **PHASE 0 DOCUMENTATION CORRECTED / GATE HOLD**.
F01–F24 incorporated;6 findings RESOLVED BY DOCUMENT CORRECTION,18 OPEN. Closure is documentary only; related build/legal/billing gates remain.
G0 written evidence remains OPEN. G1 requested-model execution and closure evidence remains OPEN; do not claim GPT-6 Astra High attestation.
Audit original preserved. Phase1 NOT STARTED; no code/prototype/AWS/vendor inquiry.
Current detailed status: PHASE_0_AUDIT_CORRECTIONS.md.
