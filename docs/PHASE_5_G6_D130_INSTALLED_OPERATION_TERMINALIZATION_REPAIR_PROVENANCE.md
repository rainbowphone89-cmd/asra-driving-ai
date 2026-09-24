# Phase 5 G6 — D-130 installed-operation terminalization repair provenance

Date: 2026-09-24. Remote main SHA guard `2f23d503e2288bb3f451a7d00369062268c7f470` matched before any modification. [D-129 audit](PHASE_5_G6_POST_D128_SCHEDULING_ARBITRATION_AUDIT.md) §4/§9 selected exactly F2. This is the dormant real B-only operation only. Final implementation `3cd324a454e402b7a5b89d1a51150c0d48d260db`.

## Old counterexample and repair

Previously an exact installed operation could schedule timeout, sample a valid final clock, then lose readiness before gate consumption. The start turn returned B_FACTORY_REAL_PENDING with phase INSTALLED, nonterminal handoff, comparator A and occupied consumed profile, while gate stayed ARMED and real-call count remained zero. A delivered timeout/drain skipped INSTALLED even at the strict deadline.

ActiveGuidanceSnapshot.kt now tests exact ownership separately after final clock. If the same operation remains owned and the final context or readiness check refuses progression, failRealOperation sets fixed `PRE_CONSUME_READINESS_OR_CONTEXT_INVALID`, phase FAILED, handoff CLOSED and comparator null before return. Gate is untouched, SDK/fake invoker count zero. The timing context check precedes the readiness check, so an injected context seam that invalidates readiness immediately before consume is observed without consuming the gate. Lost ownership returns the captured old result without failing any new operation. Exceptions use existing sanitized terminal failure and exact ownership guard. consumedBProfile remains the same one-shot tombstone; no retry/refund/reset.

An exact-handle, current, non-inflight INSTALLED drain now samples the inherited strict clock. A delivered drain before deadline fails the abandoned operation with the same fixed reason even if readiness has since recovered; once the start turn has gone it never resumes invoking. At/after deadline it fails with existing `DEADLINE_OR_CLOCK_INVALID` and retires exact parent. Active start/ISSUING drains remain rejected OPERATION_IN_FLIGHT. Foreign/stale handles and superseded operations reject before any mutation. AWAITING_CALLBACK still runs the original D-128 reconciliation/CAS.

| Boundary | Bounded result |
|---|---|
| Post-install readiness invalid in timeout seam | FAILED, fixed reason; handoff CLOSED; comparator null; gate ARMED; calls0 |
| Readiness invalid in final clock or final context seam | Same exact failure, no gate consume/call |
| Injected timing.onMain false after install | Same failure; source-level simulation, not a claim that Android main thread changes spontaneously |
| Old abandoned INSTALLED, explicit predeadline drain | FAILED fixed preconsume reason, no invoke |
| Same at exact deadline or after | FAILED strict deadline reason, no grace or invoke |
| Reentrant start-turn drain | OPERATION_IN_FLIGHT; original turn can advance normally |
| Stale handle/event or parent/profile replacement | Old drain rejects; newer profile and separate gate unaffected |
| Restored readiness on consumed profile | Retry rejected; new legitimate profile can operate independently |

The delivered INSTALLED drain test explicitly reconstructs the historical orphan phase using test reflection after a normal terminal operation. It validates the defensive drain branch and its exact time cases, not that current code still emits an orphan. One timing seam test invalidates readiness immediately before gate consume; it does not prove atomicity against arbitrary cross-thread readiness mutation after the final check.

## Evidence and preserved boundaries

BOnlyInstalledTerminalizationTest adds **seven** focused `@Test` methods: timeout and final-clock readiness loss; last-context-check readiness loss; injected context refusal/retry; three delivered deadline positions using reconstructed orphan; active-turn exclusion; stale handle/event/new profile; final-clock supersession followed by later new profile. Existing D-128 scheduling arbitration, fake D-117 mailbox, D-119 isolation and D-126 real bridge tests remain untouched. The first implementation run 35996130206/job107621372739 had model PASS, Android unit FAIL because a new test tried issuing a fresh profile during an active start owner turn; debug/upload skipped. The test was corrected to issue after that turn returned, and the final implementation includes the last readiness seam. That initial run is not PASS evidence.

Final implementation `3cd324a454e402b7a5b89d1a51150c0d48d260db`, exact-head [run35996470064](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35996470064)/job107622485913: model PASS; Android unit PASS (`BUILD SUCCESSFUL in 56s`); debug compile PASS (`BUILD SUCCESSFUL in 15s`); artifact upload FAIL due storage quota; overall workflow FAILURE. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.** Seven new D-130 focused +296 preserved = **303 relevant/0 FAIL**, compiled `@Test` inventory plus successful aggregate Android unit task, not testcase-by-testcase transcript. First implementation run35996130206 had Android unit FAIL from the premature in-turn profile issuance in a new test; it is not final PASS evidence.

The bridge remains dormant. MainActivity/KNApplication source blobs unchanged; product B-only callers0, production readiness issuers0, permit issuers0, no service/worker/receiver/voice/Fuel entry. One new B-only fixed KNSDK.makeTripWithStart expression plus three historical MainActivity expressions; app-wide once OPEN. Gate production state UNAVAILABLE, shared/no-refund/no-rearm. No actual SDK invocation, APK/device/provider/current or synthetic S, AWS/secrets, runtime entry or authorization.

F3 floored one-shot timer and missing rearm **OPEN**; this repair only handles a delivered drain and makes no autonomous deadline-cleanup claim. F4 callback→operation→parent→A direct retention **OPEN**; comparator clearing does not prove all A references released. F5 injected scheduler notification-before-SCHEDULED **OPEN**; D-128 real handoff CAS unchanged. F1 remains source-closed: positive requires exact SCHEDULED→COMPLETED CAS and false/exception failure cannot publish. Fake mailbox/labels unchanged. Maximum real success is B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY, execution/planning/factory acceptance flags false; SAME_CONTEXT/atomicity UNPROVEN, Fuel OFF, active KNTrip untouched, A-remain non-arithmetic.

VersionName0.5.21/code50; MASTER/PHASE v1.5; G6-ACTIVE=OPEN; G6-EXEC=OPEN; planning_dispatch=false; factory acceptance/SAME_CONTEXT/atomicity UNPROVEN. Current/synthetic S NO. No implementation of F3/F4/F5, legacy exclusion, trusted readiness/permit issuer, or authorization.

## Exactly one NEXT EXACT TASK

**GPT-6 Astra — Medium reasoning — post-D-130 installed-operation terminalization design/evidence audit only. Guard remote main against the final D-130 documentation commit and STOP on mismatch. Re-read MASTER → PHASE PLAN → CURRENT_HANDOFF → this provenance → exact implementation source/seven focused tests, preserved F1/fake tests and exact-head CI → D-129 F2/F3/F4/F5 audit. Independently verify F2 start/INSTALLED drain/ownership/clock/one-shot/gate invariants and deterministic test limits; re-evaluate F3/F4/F5 as OPEN; select exactly one earliest subsequent prerequisite without implementing it. Confirm dormancy, app-wide once not proved, fake/real evidence separation and no authorization. Audit/docs only; no test/build rerun, source changes, SDK/device/provider/APK, runtime/readiness/permit/G4/ordinary/legacy-exclusion wiring, current/synthetic S, route/V/config/guidance/waypoint/Fuel, AWS/secrets/quota or version/product changes. Commit necessary audit/status/handoff docs, verify remote main and STOP.**

Exactly one active successor is defined above; historical successors in prior documents remain historical.
