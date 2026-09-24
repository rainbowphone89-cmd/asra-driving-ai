# Phase 5 G6 — D-128 real callback drain-scheduling arbitration repair provenance

Date: 2026-09-24. Starting remote main SHA guard `017ac91bf1cda51a994eac6d1da86e6ec48aae36` matched. [D-127 audit](PHASE_5_G6_POST_D126_DORMANT_REAL_BRIDGE_AUDIT.md) §3 F1 and §10 select only callback scheduling outcome versus owner positive completion. Final implementation SHA `04a6bb882cb9287e3b365532f56c3d3dd8a8629c`; initial source/test commit `dd96f9cce5d408c2396408e9a55f2688f9fe6a2a` and one additional async exception test commit `04a6bb882cb9287e3b365532f56c3d3dd8a8629c`. VersionName 0.5.21, versionCode 50; MASTER/PHASE v1.5 unchanged.

## Scope and result

**D-127 F1 repaired in source and fake/offline evidence only.** BOnlyOperationCore.kt adds a real-only neutral BOnlyScheduledCallbackHandoff atomic lifecycle. ActiveGuidanceSnapshot.kt substitutes that lifecycle for only BRealOperation's previous mailbox, wraps scheduling false/exception into the same terminal outcome, and requires atomic finalization before publishing the existing positive diagnostic. BOnlyRealSchedulingArbitrationTest.kt adds deterministic fake-invoker tests. BOnlyFirstResponseMailbox and BOnlyFakeMailbox remain unchanged, including D-117 absorbing CLOSED and D-119 ordinary hook isolation. No real SDK invocation or product bridge entry was added.

F2 installed readiness/context abort remaining PENDING, F3 early one-shot timeout without reschedule, and F4 callback→operation→parent→A retention remain **OPEN and explicitly deferred**. Comparator field clearing on every explicit terminal path is preserved but does not discharge F4. Fixing F1 is not executable authorization or app-wide once enforcement.

## One atomic decision cell

A fresh per-real-operation AtomicReference holds exactly one of: EMPTY; UNRESOLVED(copied four-Boolean facts); SCHEDULED(same facts); SCHEDULING_FAILED(no payload); COMPLETED(no payload); CLOSED(no payload). No raw KNTrip/KNError, graph, permit, mutable response, owner token or active A is stored there.

| Operation | Exact linearization | Outcome |
|---|---|---|
| First callback | CAS EMPTY→UNRESOLVED(facts copy) | Only first callback reserves; later duplicates or stale arrivals cannot replace it |
| Successful neutral post | CAS UNRESOLVED→SCHEDULED(facts) after scheduleDrain returns true | Owner may now attempt completion |
| Rejected/throwing neutral post | CAS UNRESOLVED→SCHEDULING_FAILED | Payload-free terminal; no retry or callback rescue |
| Positive completion | CAS exact SCHEDULED(facts reference)→COMPLETED after owner currentness, readiness, normal return, strict clocks and neutral classifier | One winning owner result only; stale local facts cannot bypass a terminal outcome |
| Terminal owner retirement/failure | atomic getAndSet(CLOSED) | Absorbing fact-free closure, including event/replacement, timeout, throw and explicit failure |

The owner may read a candidate while UNRESOLVED to conduct existing currentness/clock checks, but its CAS completion returns UNRESOLVED until posting succeeds. If callback failure wins while owner holds a local copy, final CAS observes SCHEDULING_FAILED and the owner fails exactly the retained operation with fixed `CALLBACK_DRAIN_SCHEDULING_FAILED`; it clears the comparator field and closes the handoff. If the scheduled-success CAS wins first, a later failure publication cannot occur from that first callback. Completion CAS, owner fail and retirement are terminal. No separate Boolean check-to-complete window remains. The callback side only reduces raw arguments to immutable facts, attempts the neutral post once and publishes the atomic result; it does not enter the owner monitor, wait or move raw SDK values to the Handler. An exception from timing.scheduleDrain becomes false with no raw exception output.

An explicit owner drain before deadline recognizes SCHEDULING_FAILED before clock reconciliation; timeout at/after the inherited strict deadline also cannot publish. A failed post does not itself acquire the owner lock; already installed timeout, explicit owner drain, or authority event performs targeted cleanup. The gate remains CONSUMED after invocation regardless of failure. Stale handle and exact parent/profile/current-operation checks prevent an old callback/timeout from damaging a replacement.

## Focused offline test evidence

New compiled `@Test` inventory: **12** in BOnlyRealSchedulingArbitrationTest; prior D-126 relevant inventory **284 preserved**, combined **296 relevant**. Actual result follows successful exact-head aggregate Android unit step, not testcase-by-testcase CI transcript. These tests pass fake invokers, sentinel candidates, injected clock and timing only; they do not invoke KNSDK.makeTripWithStart.

| New test | Bounded schedule/assertion |
|---|---|
| ownerAlreadyHasFactsWhenSchedulingFailureWinsCannotPublish | Worker reserves then blocks in post; owner reads candidate; final-clock hook releases false, waits for worker without holding callback's owner lock; typed failure, no positive, comparator clear, payload-free closure and no refund |
| successfulPostBeforeOwnerReconcileStillProducesDiagnostic | Normal simulated scheduling success before owner reconciliation |
| unresolvedPostCannotPublishAndLaterSuccessfulPostCanComplete | Initial owner result pending while post is unresolved; after successful post, explicit drain can produce diagnostic |
| falseBeforeOwnerReadsFactsFailsWithFixedReason | Synchronous false and no owner positive |
| schedulingExceptionIsSanitizedAndCannotEscapeCallback | Synchronous scheduling throw becomes fixed failure |
| asynchronousSchedulingExceptionCannotEscapeOrPublish | Post-invocation foreign callback scheduling throw returns independently; owner explicit drain gives fixed failure |
| explicitPredDeadlineDrainAndAtDeadlineCloseSchedulingFailure | Failed post followed by owner drain before deadline and exactly at deadline; both fail without refund |
| duplicateAndLateCallbackCannotRescueOrScheduleAgain | First false wins; duplicates/late callbacks cannot schedule or recover |
| eventInvalidationWhilePostUnresolvedIsTargeted | Owner event retires exact old op while worker is blocked in neutral post |
| replacedParentAndProfileAreUnaffectedByOldFailedCallback | New exact parent/profile and new isolated gate stay usable while old post resolves false; old handle rejects |
| callbackThenThrowWhileSchedulingUnresolvedNeverCompletes | Invocation throw invalidates provisional callback/slot before post succeeds; no positive/refund |
| sameAtomicCellMakesFailureOrCompletionTheOnlyWinner | Direct cell ordering: unresolved can't complete, failure absorbs, inverse scheduled CAS can complete, terminal closure fact-free |

The exact F1 old race would have used the owner-local reserved facts after callback-side close. The new test freezes the owner in the *second* post-invocation clock sample after candidate read, waits for callback failure to linearize, then resumes owner and requires failure. This is deterministic latch ordering, not sleep/stress inference. The inverse success test guards against a repair that rejects every callback. Exception testing includes the asynchronous case beyond the original invocation try/catch.

The original fake mailbox/core suites and all inherited relevant tests are preserved and included in the aggregate Android unit execution. Core/fake evidence labels remain FAKE_STATE_MACHINE_ONLY and B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY. Real positive remains B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY with planning_dispatch=false, execution_authorized=false, factory_acceptance_proven=false, Fuel OFF, SAME_CONTEXT_UNPROVEN and atomicity UNPROVEN. No positive is established from real SDK behavior, only offline simulation.

## Source reachability and CI boundary

Static comparison to guarded main changes only BOnlyOperationCore.kt, ActiveGuidanceSnapshot.kt and the new test file for implementation. MainActivity.kt blob `61b4d0f515b778db7a8aa57590ea4cda4a22e794` and KNApplication.kt blob `38803f606405bf327b795d77c57df872b37310f6` are unchanged. The previously complete 87 non-doc/non-test source/config inventory is unchanged outside those two implementation files. Changed-source scan adds zero product bridge callers, readiness/permit issuers, alternative real receiver, makeTripWithStart expressions or runtime entry. Current totals remain: **product/runtime B-only bridge callers 0; production readiness issuers 0; production permit issuers 0; MainActivity/KNApplication bridge wiring 0; new B-only real factory expression 1, historical MainActivity factory expressions 3**. The production singleton gate remains unavailable and cannot arm; app-wide once still OPEN.

Exact final implementation-head [run 35991403177](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35991403177), job107606109879: model contracts PASS; Android unit PASS (`:app:testDebugUnitTest`, BUILD SUCCESSFUL in 1m19s); debug compile PASS (BUILD SUCCESSFUL in 23s); artifact upload FAIL — storage quota; workflow overall FAILURE. Historical first implementation-head run35991085475/job107605056969 at `dd96f9c…` had model/unit/compile PASS, upload quota FAIL, overall FAILURE, with 11 new tests; it is *not* evidence for the later added asynchronous test. No quota remediation, local APK install, physical test, provider/S or actual SDK invocation.

## Remaining gates and single successor

**Exactly one NEXT EXACT TASK: GPT-6 Astra Medium post-D-128 scheduling-arbitration design/evidence audit.** First guard remote main against final D-128 documentation commit. Independently inspect the exact F1 atomic transitions and deterministic test claims, re-evaluate F2/F3/F4 as still OPEN and choose one smallest next prerequisite. Do not automatically wire legacy-call exclusion, readiness, permit or SDK invocation. No current/synthetic S or physical evidence is required for that audit.

G6-ACTIVE=OPEN; G6-EXEC=OPEN; planning_dispatch=false; Fuel mutation/execution OFF. Factory acceptance/SAME_CONTEXT/atomicity UNPROVEN. Active KNTrip untouched; fresh B != active A remains only top-level callback diagnostic, A-remain non-arithmetic. Full station-required/DEFAULT/CURRENT_LIVE refusal unchanged. Maximum future real claim remains diagnostic only; no call authorization.
