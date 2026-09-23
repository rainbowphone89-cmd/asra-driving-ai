# Phase 5 G6 — D-117 B-only fake mailbox permanent closure repair provenance

Date: 2026-09-23. Guarded starting main: `b8393d5461d5e2f60a6b92ab00614b79569182d3`. Implementation: `6451c6d7d3d951c7c8173e5ae0d48523557502cb`. Version 0.5.21/code50; MASTER/PHASE v1.5 unchanged.

## Scope and exact defect

This is exactly the D-116 §9 fake-only mailbox closure repair. The previous independent retired Boolean and first nullable-facts cell allowed a callback to see open, pause before CAS, then store facts after retirement had already cleared the mailbox. D-116 [audit](PHASE_5_G6_POST_D115_B_ONLY_OPERATION_PRIMITIVE_AUDIT.md) establishes this concrete counterexample. No stale owner publication, replacement mutation, second invocation or unbounded owner-held history was inferred from it.

Only BOnlyFakeOperation.kt, ActiveGuidanceSnapshot.kt (an internal no-op-by-default test scheduling seam passed to that mailbox), and BOnlyFakeOperationTest.kt change. No adapter, real factory executor, SDK graph, MainActivity connection or profile/schema/policy alteration.

## One atomic lifecycle and linearization

The BOnlyFakeMailbox owns a single AtomicReference<Lifecycle>: singleton EMPTY, RESERVED(copied immutable four-Boolean BOnlyFakeFacts), or singleton fact-free CLOSED. reserve succeeds only if compareAndSet(EMPTY, RESERVED(copy)) succeeds; this CAS is the first-response linearization point. If it sees RESERVED it drops a duplicate; if CLOSED it drops stale. On a failed CAS it observes current state and drops; a concurrent close may make a formerly successful reservation return stale. That return classification is allowed for overlapping operations and never grants owner authority.

retire uses getAndSet(CLOSED); this exchange is the retirement linearization point. CLOSED carries no facts and has no path back to EMPTY or RESERVED. An old callback paused after its EMPTY read cannot CAS to RESERVED after retire has exchanged to CLOSED. A reservation that wins before retire is erased by that same exchange. Repeated retire remains CLOSED. reserved() sees facts only for current RESERVED state while the observer owner turn checks authority; it sees null after CLOSED. No split Boolean/null reset remains.

A state-only internal test probe exposes a lifecycle label and payload-presence Boolean, never raw facts or tokens. The no-op-by-default beforeReservationCasForTest callback is used only to force an open-read/pre-CAS schedule in deterministic fake tests. It cannot change the owner/profile/record/operation identities and is not a production entry point. Ordinary ingress uses only atomic reads/CAS and neutral fact copy; it does not acquire the owner monitor or wait for a drain.

## Focused deterministic evidence

BOnlyFakeOperationTest adds **eight** focused tests (existing 22 preserved in the same file). The tests assert both CLOSED and payloadRetained=false; reserved()==null alone would not detect the original bug.

| New test | Bounded evidence |
|---|---|
| pausedOpenReservationCannotRepopulateClosedMailbox | Latch freezes callback after EMPTY read; retirement completes before CAS; stale/drop, CLOSED fact-free, repeated retire and late callback |
| firstReservationThenRetireIsAbsorbingAndDuplicatesNeverReplaceIt | Inverse first-CAS-win schedule; duplicate cannot replace first; retire clears; repeated retire and post-close drop |
| secondCallbackAfterRetireCannotWinWhileFirstIsPaused | Second callback enters after close before paused first resumes; neither stores |
| eachFirstFailureKindIsTerminalFactFreeAndGoodDuplicateCannotRescue | Error, malformed, alias and context first-result precedence; good duplicate cannot rescue, terminal closure, once-only and sanitized output |
| ownerRetirementPathsWinAgainstPausedCallbackCas | Exact owner pending operation with paused foreign callback; event, profile supersession, parent supersession and deadline timeout each retire, old callback/drain cannot publish, one invocation |
| invocationThrowRetiresBeforePausedCallbackCanStoreFacts | Foreign callback pauses before CAS during invoke, invoke throws, close wins, old callback drops and no retry |
| callbackThenThrowAndThrowBeforeCallbackClearTerminalStorage | Earlier provisional reservation plus throw clears payload; throw-first late callback drops |
| foreignCallbackReturnsWhileObserverOwnerStillInsideInvoke | Fake invoke holds owner, worker callback returns before invoke frame releases monitor; sync reconciliation after normal return, nested start denied |

The synchronization is by bounded latches and joins in tests; no sleep/stress-only inference. Reflection is confined to tests to read the exact private current mailbox for state-only assertions; production grants no mailbox API or diagnostic authority. Tests do not transport SDK objects.

## Preserved operation and execution boundary

The exact observer → live lease/retained record → B profile/retained record → opaque BOperation relation, one consumed profile/one invocation, same-owner final preflight/install/invoke, normal return before reconciliation, immutable first-response rule, nullable/error/alias/context precedence, inherited strict deadline, ANY-event invalidation, targeted cleanup and sanitized zero-authority diagnostics remain. D-103/D-105 fake S-bearing B→route→V component remains separate. Full PlanningRequestRecord.station required, DEFAULT/CURRENT_LIVE rejected. B-only has no S or V and cannot create Fuel recommendation/execution.

Static changed-production scan finds zero new makeTripWithStart, real KNSDK executor, KNTrip/KNPOI graph construction, routeWithPriority, routeConfig/useMultiRoute setter, provider/search, Opinet/Kakao REST, guidance/waypoint mutation, Fuel activation or planning_dispatch=true. Existing Phase2 code is outside this changed-file assertion.

## Tests, CI and remaining gates

D-117 exact implementation [run 35889448077](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35889448077), job 107277902499 at `6451c6d7d3d951c7c8173e5ae0d48523557502cb`: model interpreter contracts **PASS**; Android `:app:testDebugUnitTest` **PASS** (`BUILD SUCCESSFUL in 1m 19s`); debug APK compile **PASS** (`BUILD SUCCESSFUL in 24s`); artifact upload **FAIL** (`Artifact storage quota has been hit`); overall workflow **FAILURE**. No quota remediation, local APK/install or physical test.

The focused BOnlyFakeOperationTest inventory is **30 PASS / 0 FAIL** (22 preserved D-115 + **8 new**). Other preserved relevant inventories are **218 PASS / 0 FAIL**: D-113 13, D-111/D-109/D-107 39, D-105/D-103 35, D-101 29, D-093 16, D-094 15, D-095 26, D-097 24 and observer 21. Combined **248 relevant / 0 FAIL** derives from exact compiled `@Test` inventory plus successful Android unit execution; the CI log does not print a testcase-by-testcase transcript. This D-117 exact-head unit/compile evidence covers the new schedule; D-115 historical unit evidence does not.

D-115 historical `35881465689` remains **SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota** at `4a9f56067491aba90005c1dc1f98b8f2d8e7288c`: model/unit/debug compile PASS, upload FAIL, overall FAILURE. Its 22+218=240 prior relevant tests did not cover the repaired schedule. D-117 adds its own test evidence, never retroactively treats the old run as race PASS.

G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel waypoint mutation/execution OFF. Active KNTrip untouched; fresh B != active A; A-remain non-arithmetic; SAME_CONTEXT_UNPROVEN; atomicity UNPROVEN. B_FACTORY_INPUT_OBJECT_GRAPH_OFFLINE_ELIGIBLE remains bounded offline; factory acceptance UNPROVEN. Current/synthetic S unnecessary. No real call, executable/physical experiment or artifact quota remediation in D-117.

Exactly one successor is a post-D-117 mailbox repair design/evidence audit using GPT-6 Astra Medium; it determines whether the disabled adapter may proceed. That future audit is not performed in this work.
