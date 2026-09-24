# Phase 5 G6 — D-137 post-D-136 F4 callback capture / lifetime audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.** Direct remote-main guards, before work and after the interrupted read phase, both matched `c06c3f593e4a6c9cf5ad647a5d884e71e2b2e751`. No source/test modification, test execution, build/rerun, SDK invocation, runtime wiring or authorization is performed.

## 1. Verdict and scope

**A — F4 is fully source-closed in its intended bounded direct-capture scope. No concrete new D-136 defect or smaller residual F4 blocker was found.** The raw completion no longer directly retains BRealOperation, its parent/profile or prepared graph. This does not establish universal object isolation, SDK callback release, prompt GC, or an observed pre-repair production leak.

**F5 remains OPEN as a concrete admitted injected-scheduler contract defect; no fixed approved-main Handler counterexample is established.** Select exactly one successor: **GPT-6 Sol / Medium — narrow F5 notification/publication scheduling-contract repair**, enforcing that drain delivery cannot be accepted before successful scheduling publication. Section 9 defines a fail-closed early-delivery boundary; this audit does not implement it.

Reviewed in order: MASTER/PHASE v1.5, CURRENT_HANDOFF, D-136 provenance, current bridge/owner/core/gate/readiness/fake source, D-136/D-134/D-132/D-130/D-128 tests, D-135 audit, D-134/D-132/D-130/D-128/D-125/D-117/D-119 evidence, exact D-136 CI, MainActivity/KNApplication and status/Fuel/decisions. Subsequent targeted reads compare old source and current tree and verify the static inventory.

| Provenance | Exact value |
|---|---|
| Pre-D-136 main | `ac1d6002e90ff41df4009644bcfd79ba900fc7d8` |
| Final D-136 implementation | `7f9a373f47410488d2e789b605184040cb3e5eba` |
| Guarded audit base | `c06c3f593e4a6c9cf5ad647a5d884e71e2b2e751` |
| Non-document changes from pre-D-136 | ActiveGuidanceSnapshot.kt, BOnlyRealFactoryBridge.kt, BOnlyRealFactoryBridgeTest.kt only |
| Exact CI | run36013378438 / job107679518512 |

Source line numbers below refer to the guarded audit base.

## 2. Two callback objects, not one

The old owner callback explicitly read `operation.comparator`, `operation.handoff` and `operation.handle`. Historical source confirms `SDK wrapper → owner completion → BRealOperation → profile/parent → LiveLease.tripReference A`. Clearing comparator left immutable operation-parent/profile edges. This was a known source graph, not proof that the SDK actually retained callbacks for a harmful duration.

Current owner (:1243–1250) constructs `BOnlyRealCallbackIngress(operation.handoff, operation.comparator, operation.handle, timing)` and passes `callbackIngress::receive`. It is constructed after ISSUING and before invocation, so synchronous completion can only see the installed exact operation's cells. The constructor performs fixed field assignments, introduces no external seam, and does not copy A. Fatal allocation/VM failure is outside the established returning/Exception model.

There are two distinct boundaries:

| Object | Direct source requirement | Evidence and limit |
|---|---|---|
| Bound completion passed to BOnlyRealCall | Bound receiver is BOnlyRealCallbackIngress | Existing reflection test finds that receiver, checks four ingress fields and exact shared identities, and rejects direct installed-operation/owner values in reflected callback fields. This is compiled test-realm evidence plus source review. |
| Nested callback passed by production BOnlyRealCall to KNSDK | `{ error, trip -> completion(error, trip) }` needs only completion; error/trip are parameters | Source has no use of graph, owner, bridge, parent/profile, gate, readiness or binding inside this nested body. Graph properties are evaluated as factory arguments outside it. This is source-level capture analysis, not reflection of the SDK-facing compiled callback. |

**Production SDK-facing graph capture: NO in the source dependency set; exact compiled wrapper field inventory UNPROVEN.** The final CI artifact list is empty after upload quota failure, and no matching local class/APK/JAR was available. No build was requested or run to fill that gap. The fake-invoker test must not be described as inspecting the nested KNSDK callback. Nor does source-level absence of a graph free-variable prove anything about KNSDK internally retaining its separate factory arguments. That SDK behavior is outside F4's direct ASRA callback claim.

The structural test checks the exact set of non-static *declared ingress* field names: handoff, comparator, handle, timing. Ingress is a top-level final class with no custom superclass, delegate, extra property or initializer field. Existing aggregate unit PASS includes that check. The test does not assert that the bound callable-reference object has no runtime metadata fields, enumerate every possible parent/profile/graph value recursively, or establish hostile-reflection security. Source provides the complementary dependency boundary.

## 3. Exact ingress reference graph and lifetime

| Field | Actual contents | Operation back-reference |
|---|---|---|
| handoff | Same BOnlyScheduledCallbackHandoff; one atomic state with four Boolean facts or payload-free terminal states | None |
| comparator | Same AtomicReference initially holding exact parent.tripReference | No operation/parent wrapper; clearable A only |
| handle | BOnlyRealOperationHandle with one private opaque token; token is fresh Any at operation installation | None |
| timing | Existing context/post abstraction; production object uses Handler and owner | Indirect owner reachability, explicitly allowed |

No ingress field contains BRealOperation, BProfile, LiveLease, LivePlanningInputRecord, BFactoryMechanicsInput, BOnlyPreparedGraph, origin/destination/vias, gate, readiness or binding. Owner and ingress share comparator/handoff by identity; neither cell is cloned. Handle token does not link back to the object that also stores it.

`receive` reads comparator into local capturedA, computes the four facts, reserves first response, posts the exact opaque handle and resolves scheduling. Candidate B is never assigned to a field/AtomicReference/DTO/result/queue; raw error survives only as error!=null. There is no candidate getter, equals/hashCode/identityHashCode, raw error detail, raw-object log or raw argument captured by a Handler runnable. capturedA is not stored beyond this invocation. The alias predicate remains top-level reference identity, and callback never queries owner for a replacement A.

### Terminalization is not the same as authority retirement

- COMPLETE (:1454–1458) closes handoff and clears comparator.
- FAILED (:1505–1515) does the same; selected failures also retire the exact parent.
- Authority retirement (:2231–2253) retires the operation, nulls currentBRealOperation, and clears currentLiveLease/currentBProfile/consumedBProfile/bProfileAttempt. Profile replacement calls retireBOperation before installing a fresh profile.
- realOperationTurn can temporarily retain the old operation while a reentrant owner frame unwinds; matching finally blocks clear it. This is bounded by admitted returning owner turns, not immediate clearing of active stack frames.
- A COMPLETE or FAILED operation can remain in current owner slots as the consumed-profile tombstone until later authority retirement. Through permitted timing→owner, that terminal-but-still-current operation/parent may therefore remain reachable. The comparator clear never promised to erase this owner state.

After exact authority retirement and completion of outstanding owner frames, current operation/profile/parent slots no longer restore the removed old-operation edge. **However, old A may independently remain reachable.** The owner retains current guidance A via boundGuidance while that guidance remains current. On replacement launch, beginLaunch (:1639–1641) records old trip references in `retiredTripReferences`; `retireTripReference` (:2292–2294) retains at most eight references to reject reused old guidance. Thus a concrete permitted graph can be `callback → ingress → timing → owner → retiredTripReferences → A1` after moving to A2. This history is unchanged from pre-D-136 and contains A references, not BRealOperation/parent/profile objects.

Consequently the answer to “does indirect timing recreate the exact detached retired-operation lineage after full authority retirement/unwind?” is **NO**. The answer to “can callback indirectly reach old A by another owner path?” is **YES**. These statements are compatible with bounded F4 closure. No current-field/history lifetime redesign is selected by this audit, and no universal GC claim is made.

## 4. Actual focused evidence and limits

Six added methods plus 319 preserved relevant methods give 325 relevant/0 FAIL by existing compiled inventory and aggregate execution; this audit adds zero tests and zero new PASS count.

| D-136 method | What its source actually checks | Limit |
|---|---|---|
| sdkCallbackRetainsOnlyNarrowIngressAndSharesRetireCells | Actual bound completion at fake BOnlyRealCall, one ingress receiver, four declared fields, exact handoff/comparator/handle/timing identities; event clears owner slot/comparator; late callback CLOSED and stale drain | Not nested SDK wrapper reflection or GC; direct callback checks explicitly reject operation/owner, while source establishes absent other lineage fields |
| callbackAlreadyReadingAWhenOwnerRetiresCannotPublishOrRetarget | After start returns pending, worker enters timing.onMain latch; owner event retires and comparator null is asserted; release/join, no worker error/drain, stale handle, consumed gate | Seam is inside onMain, after comparator read and alias Boolean argument evaluation; it does not pause immediately between those expressions. It does not create fresh authority. Fake onMain returns true even on the worker. |
| isolatedIngressPreservesAliasDistinctAndDuplicateOutcome | Alias-first fails; distinct-first diagnostic succeeds; duplicate cannot schedule a second drain; executionAuthorized remains false | This method asserts failure status, while older aliasErrorAndUnexpectedCallbackContext supplies exact ACTIVE_TRIP_ALIAS reason |
| failedSchedulingAndThrownInvocationCloseRetainedCallback | Synchronous schedule false and callback-then-invocation-throw both fail; retained late callback cannot rescue result | Does not itself reflect all terminal cells; source and D-128 tests cover clearing |
| oldCallbackCannotSubstituteReplacementAOrDisturbFreshProfile | Exact A1 comparator initially; new launch A2 and fresh parent/profile; comparator null; old callback supplied A2 then A1 leaves current profile identity unchanged, zero posts and stale old handle | No new real operation/gate is installed in this method; broader handle/gate isolation follows source and D-128/D-130/D-132 tests |
| drainSchedulerExceptionClosesFactsWithoutRetry | Scheduler exception becomes fixed CALLBACK_DRAIN_SCHEDULING_FAILED; retained duplicate posts no second time; failure remains | Simulated scheduler, not Handler or actual SDK behavior |

Production receive contains no latch/join/wait and directly acquires no owner monitor. The test-only timing seam waits intentionally. An injected scheduler can itself synchronously call owner methods; the ingress's owner independence is its own source boundary, not a promise that arbitrary injected code cannot block.

Late-after-retirement: null comparator cannot recover old A identity; CLOSED rejects reserve, so no post or mutation. If retirement wins *after* reservation but before posting, an old neutral handle may still be queued; exact handle/token/current-operation/lineage checks at owner :1363–1369 reject it against a replacement. “No late valid drain” must not be misreported as “no physical enqueue can ever overlap retirement.”

First reservation is exclusive. Alias/error/context first responses cannot be rescued by later good responses. Distinct candidate only permits B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY after normal invocation return, accepted scheduling CAS, current exact ownership/readiness and strict clocks. Callback-then-throw closes provisional facts and comparator without gate refund. Scheduling false/Exception cannot publish positive; asynchronous failure relies on an owner turn or D-134 timeout to terminalize owner state.

## 5. Preserved F1/F2/F3 and concrete defect search

The guarded pre-D-136 and current non-document tree comparison changes exactly the two production files and one focused test file listed in §1. Core handoff, gate, readiness, fake source and D-128/D-130/D-132/D-134 suites have identical blobs. Owner prefix before operation.phase.issuing is identical; the entire owner suffix from the timeout-ticket comment through end of file is byte-identical. This includes timeout fields' use, ceil/deferred/rearm/cap, owner drain/reconciliation, ownership helpers and retirement. BRealOperation fields and MAX_REAL_TIMEOUT_REARMS=8 are unchanged.

F1: same UNRESOLVED→SCHEDULED/SCHEDULING_FAILED and exact SCHEDULED(facts identity)→COMPLETED CAS; no new bypass. F2: captured event/profile/parent revalidation and installed terminalization remain intact. F3: immutable original deadline, ceil arithmetic, one-use ticket claim before external seams, returning deferred owner progress, maximum eight rearms, targeted failure and stale-ticket exclusion remain intact. Fake mailbox and ordinary no-op test-hook isolation are unchanged.

Actively traced wrong-cell construction, allocation/creation timing, copied A, hidden handle links, nested wrapper graph use, owner current/history paths, local A escape, replacement substitution, stale handle scheduling, mismatched handoff, callback-then-throw, scheduling false/Exception, timeout races, terminal reopening and result flags. No concrete D-136 source defect was found in the stated scope. Initial onMain exceptions, fatal VM exits, arbitrary nonreturning injection and lost runtime/Looper progress are not upgraded into newly proven guarantees. Maximum result remains diagnostic only; factory acceptance/planning/execution false, Fuel OFF, SAME_CONTEXT/atomicity UNPROVEN.

## 6. F5 exact schedule and production distinction

Concrete admitted counterexample, with start already normally returned and operation AWAITING_CALLBACK:

1. Later simulated callback with approved context reserves UNRESOLVED(facts).
2. Injected scheduleDrain(oldHandle) immediately services owner drain before returning.
3. Owner is current and before deadline; it reads facts, but complete returns UNRESOLVED. Notification returns without positive publication.
4. Scheduler returns true. Ingress publishes SCHEDULED.
5. No post-publication notification is required by the current interface. A valid diagnostic can be missed or delayed.

This is not the synchronous callback-during-invoke case: normal-return reconciliation can rescue that case. It is not a wrong positive, second factory call, gate refund or permission extension; F1 remains closed. D-128's unresolvedPostCannotPublishAndLaterSuccessfulPostCanComplete explicitly invokes another drain, so its PASS does not discharge automatic notification liveness.

D-134 supplies cleanup. An early timeout after SCHEDULED may complete the diagnostic; first timer service at deadline instead fails because the strict clock precedes candidate completion. Thus F5 no longer necessarily means indefinite PENDING, but timeout cleanup does not restore timely diagnostic delivery or close F5.

Production uses a Handler attached to main. Android's [Handler.post contract](https://developer.android.com/reference/android/os/Handler#post(java.lang.Runnable)) enqueues work for the Handler's thread; true means queue admission. **Inference from that contract and current source:** on the approved-main callback stack, queued owner work runs after the stack returns, hence after schedulingSucceeded. Current fixed source has no inline dispatch or nested queue-pump path. Off-main callback produces contextApproved=false and cannot establish a positive diagnostic. No fixed-production F5 defect is proven; this is source/queue analysis, not device characterization or guaranteed queue service.

## 7. Exact CI and static inventory

Fresh read of [run36013378438](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36013378438), job107679518512, verifies checkout `7f9a373f47410488d2e789b605184040cb3e5eba` and completed overall failure.

| Stage | Existing recorded result |
|---|---|
| Model contracts | PASS — 479 tests / 479 pass / 0 fail |
| Android unit | PASS — :app:testDebugUnitTest; BUILD SUCCESSFUL in 1m20s |
| Debug build/compile | PASS — BUILD SUCCESSFUL in 24s |
| Artifact upload | FAIL — Artifact storage quota has been hit |
| Overall workflow | FAILURE |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**

370 Android @Test annotations minus unrelated FuelInputEvidence9/FuelReachability36 = 325 relevant. D-136 added six to preserved319; tests compiled/executed in the aggregate unit task, not a per-case transcript. No test/build rerun here. D-136 provenance's later six-second “model build” wording is imprecise: that log belongs to Gradle post-action cleanup; model contracts passed earlier. It changes neither stage evidence nor overall FAILURE.

Fresh untruncated guarded tree:252 entries, no AGENTS.md. This audit explicitly scans **81 source/config files** after excluding docs, test/tests directories, README.md, .gitignore and .gitkeep, plus all22 Android test Kotlin files; all reads succeeded. This filter's count should not be conflated with older85-file scan descriptions. It includes all29 main Kotlin files, manifest, build/workflow and other source/config.

| Inventory | Result |
|---|---|
| Product/runtime B-only bridge callers | 0 |
| Production readiness / permit issuers | 0 / 0 |
| MainActivity / KNApplication B-only wiring | 0 / 0 |
| B-only / historical / total makeTripWithStart expressions | 1 / 3 / 4 |
| Factory locations | BOnlyRealFactoryBridge.kt; MainActivity.kt:725,761,3171 |
| App-wide once | OPEN / NOT ENFORCED |
| Version | 0.5.21 / code50 |
| MASTER / PHASE | v1.5 / v1.5 |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |

Bridge references exist only in its definition/construction methods; readiness/binding references are internal definitions/owner mechanics. Production singleton remains UNAVAILABLE and consume rejects its realm. No service/worker/receiver/voice/Fuel product entry was found. MainActivity sdkInitialized and KNApplication install are not trusted capability issuance.

## 8. Decision table

| Question | Decision |
|---|---|
| Concrete D-136 defect / new smaller blocker | NO / NO |
| F4 fully source-closed in intended bounded scope | YES |
| Old direct callback→operation lineage removed | YES |
| Direct BRealOperation / parent-profile / prepared graph capture | NO / NO / NO at source |
| Production SDK-facing wrapper graph capture | NO in source; exact compiled field inventory UNPROVEN |
| Ingress exact field set / additional non-static declared field | YES / NO |
| Comparator exact shared cell / handoff exact shared cell | YES / YES |
| Handle back-reference to operation | NO |
| Candidate B retained / raw error retained or details read | NO / NO |
| KNTrip getter / equals / hash used | NO |
| Running callback local A may survive until return / violates F4 | YES / NO |
| Late retired callback can publish | NO |
| Old callback can substitute A2 / mutate replacement authority | NO / NO |
| Timing indirectly reaches owner | YES |
| Recreates detached old-operation lineage after authority retirement and returning-frame unwind | NO; terminal current tombstones and independent bounded A history are qualified in §3 |
| Independent timing→owner→retiredTripReferences→old A path | YES; existing bounded history, not removed by F4 |
| Universal KNSDK release / prompt GC / observed old production leak proven | NO / NO / NO |
| F1 / F2 / F3 remain closed | YES / YES / YES in established scopes |
| Fake semantics changed | NO |
| F5 concrete injected / fixed-production defect proven | YES / NO |
| F5 consequence | Missed/delayed positive diagnostic; possible later deadline failure, no wrong-positive authority |
| Product runtime caller / readiness issuer / permit issuer | NO / NO / NO |
| New/historical/total factory expressions | 1 / 3 / 4 |
| App-wide once enforced / call authorization justified | NO / NO |
| Current S / synthetic S / physical evidence / SDK execution next | NO / NO / NO / NO |
| Chosen successor | B: narrow F5 scheduling-contract repair, §9 |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |

## 9. Exactly one NEXT EXACT TASK

**GPT-6 Sol / Medium — narrow F5 drain-notification/publication contract repair only, dormant real B-only path.** Guard against this final D-137 documentation commit and stop on mismatch.

Select **enforced non-early drain delivery**, aligned with fixed approved-main Handler behavior. This intentionally makes synchronous/pre-publication service a scheduler-contract failure, not a successful supported notification. No promise to produce positive diagnostics with arbitrary synchronous schedulers is added. The current interface admits that schedule, so a documentation-only assertion is insufficient; executable neutral enforcement is the selected repair.

Minimum implementation contract:
1. A scheduler-delivered drain must cross a neutral admission boundary tied to the exact handoff/opaque operation handle before any owner dispatch. A delivered notification that races while scheduling is still UNRESOLVED must atomically select payload-free scheduling failure; it must not silently consume the only wakeup and later become SCHEDULED. Publication and early-delivery failure must arbitrate in the same handoff lifecycle, not a racy independent flag.
2. Successful post outcome still precedes SCHEDULED publication. Delivery only becomes eligible after that publication. “Not before scheduleDrain returns” alone is insufficient: include the interval between its return and publication.
3. Ordinary start reconciliation and timeout reconciliation are not scheduler-delivered callback notifications and must not spuriously count as early delivery. Synchronous callback during invocation with queued drain remains valid after normal return.
4. Early-delivery failure must be observable to targeted owner cleanup (existing owner turn/timeout), preserve comparator clearing/no refund, and never reopen by late true, false, Exception or duplicate delivery. No spin, wait, owner call from raw ingress, unconditional second post or retry loop.
5. SCHEDULED(facts identity)→COMPLETED remains the sole positive CAS. Do not mark SCHEDULED before post outcome and later attempt to revoke an already published positive. Preserve F1's scheduling false/Exception arbitration.
6. Keep F2 exact lineage/current handle checks, F3 timeout/deferred/rearm/deadline semantics, and F4 four-field narrow capture/no raw SDK retention. Neutral delivery state must not capture operation/parent/profile/graph. Prefer no changes to F3 owner timeout code.
7. Fixed production Handler and deterministic queued fake timing must share this enforcement boundary. Test-only early delivery must enter the same neutral gate, not bypass it by directly calling owner. A proper queued accepted delivery before deadline must still produce the diagnostic; reject-all is not a repair.

Minimum evidence in that separately authorized implementation slice: delayed callback after start + synchronous delivery reproducing old F5; early true/false/Exception branches with fail-closed final outcome and no rescue; delivery after method return but before publication; inverse queued post-publication success without manual extra drain; provisional synchronous callback + normal return and callback-then-throw; duplicate/retirement/replacement exact-target cases; no raw ingress owner monitor/wait or raw captures; original F1 failure-vs-completion races and all325 relevant regressions; unchanged F2/F3/F4 source behavior; exact implementation-head model/unit/debug/upload/overall CI and fresh dormancy/factory inventory. Derive new counts only from actual inventory/execution.

This is earliest because it closes the remaining admitted bridge notification contract before introducing trusted runtime transport. Legacy all-factory exclusion/quiescence, trusted readiness transport, production permit issuance/arming and executable provenance remain necessary later, but cannot repair notification ordering. No residual F4 defect precedes it. A separate F5 design-only successor is unnecessary because the enforceable contract and bounded failure policy are selected here. Runtime promotion is premature even though the fixed Handler counterexample is unproven.

Real call authorization remains NO. No S, SDK/device/provider/APK installation, G4/ordinary changes, legacy exclusion implementation, runtime/readiness/permit wiring, route/V/config/guidance/waypoint/Fuel/AWS/secrets/quota/version/model/product changes are part of this audit or successor mechanics slice.

## 10. Documentation boundary

This audit adds this report and updates CURRENT_HANDOFF, TEST_STATUS and FUEL_DETOUR_CONTRACT only. ASRA_DECISIONS requires no change to established fail-closed/neutral-callback/exact-owner policy. MASTER, PHASE PLAN, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE are preserved. All earlier successor statements are historical; §9 is the only active successor. Final documentation commit SHA is reported after publication without a self-referential hash.
