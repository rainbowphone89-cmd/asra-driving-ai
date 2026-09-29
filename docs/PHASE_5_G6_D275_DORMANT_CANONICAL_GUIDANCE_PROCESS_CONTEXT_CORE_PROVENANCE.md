# D275 — Dormant canonical guidance process context core provenance

Date: 2026-09-30 Asia/Seoul. GPT-6 Sol / Medium. Starting remote main `b5e56c24263e2da9ef951374b4f4e855fb52aeaf`.
Precondition compare from `0c2eb892ea0301a41b40711db8d7756acd05dc3f`: ahead1/behind0, exactly four docs-only paths, source/test/Gradle/Manifest diff0. D274 §10 is the bounded implementation authority.

## Implementation

One new internal, SDK/Android-free `LegacyGuidanceProcessContext` with private constructor and four immutable owner references only: `ownership: LegacyGuidanceOwnership`, `admission: AppWideFactoryAdmission`, `hostOwner: LegacyHostGeneration.ProcessOwner`, `lineageHolder: LegacySdkLineageHolder`. The private lazy production context uses only existing `LegacyGuidanceOwnership.dormantProduction()` and `AppWideFactoryAdmission.dormantProduction()` for C/Pco, allocating one H owner and one L holder when the context is first resolved. The zero-argument internal `dormantProduction()` accessor returns that same context thereafter.

The one zero-argument internal `isolatedForTest()` factory constructs an independent UNKNOWN C through the existing isolated UNKNOWN fixture's ownership, isolated Pco, and new H/L objects. It exposes neither the fixture's issue method nor any targetable production replacement. Context retrieval has no issuance side effect; the canonical production C remains UNKNOWN_BASELINE. No extra C/Pco production realm is constructed.

The class has no request/root/claim/Attempt/V/Activity/vendor references, mutable state, registry, admission phase, latest/current lookup or operational method. No issuer/prepare/seal/enter/root/H/L/view/factory/delegate/cleanup/vendor operation is forwarded. It is identity composition, not a fifth authority.

Existing C/Pco/H/L core source/test files, KNApplication, MainActivity, INIT/FIRST/NEW, lifecycle, delegates and startup path are unchanged. ProcessContext product callers0; issuer product callers0; enterInit product callers0. Raw direct Activity delegates6, legacy INIT1/NEW1, direct G.startWithTrip/startWithoutTrip0/0. Writer mediation remains OPEN.

## Deterministic test evidence and limits

One new focused `LegacyGuidanceProcessContextTest` groups D275 T1–T16 in seven SDK-free tests. They assert repeated canonical context/C/Pco/H/L identity, UNKNOWN/prepare denial without calling global issuer, fully distinct isolated four-tuples and unchanged production diagnostics, foreign H generation refusal, foreign L request/lineage refusal, foreign C marker and Pco root refusal, private constructor, four fixed reference fields without raw retention, no operational method, and absence of context issuance. Foreign C representative is marker-level because isolated contexts intentionally remain UNKNOWN; no test promotes their C or constructs an Attempt. Product caller0 is verified by pinned source inventory, not a fragile filesystem-dependent runtime test. Test reflection filters static/synthetic compiler fields and methods rather than assuming a raw JVM field count.

Local Android Gradle/toolchain is unavailable in this Work workspace (Java exists; gradle/kotlinc and repository checkout do not). Focused/related/full unit, compile and assemble are **NOT RUN locally**, and no local PASS is claimed. The normal source/test implementation commit must trigger existing CI; report exact run/job/head and unit/compile/assemble separately from artifact upload. No SDK native/vendor/device/emulator execution is performed. The CI closeout, if needed, is a separate docs-only [skip ci] prefix after the implementation commit.

## Preserved state and successor

D272 issuer core CLOSED bounded; D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Strict one-escape remains insufficient for final V1.

Exactly one NEXT EXACT TASK: **GPT-6 Astra / Medium — POST-D275 DORMANT CANONICAL GUIDANCE PROCESS CONTEXT CORE INDEPENDENT AUDIT ONLY**. That audit is not begun. STOP.
