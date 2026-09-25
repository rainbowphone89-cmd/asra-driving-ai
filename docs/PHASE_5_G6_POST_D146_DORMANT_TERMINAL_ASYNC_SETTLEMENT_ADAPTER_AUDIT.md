# D-147 — Post-D-146 dormant terminal/async settlement adapter audit

Date: 2026-09-25. Mode: GPT-6 Astra / Medium design/evidence AUDIT ONLY.

## Verdict

**B — D-146 has one concrete residual adapter defect: a child can settle synchronously before its enclosing dispatch returns, so a subsequent dispatch throw loses its uncertainty target.** D-146 is not accepted as a complete settlement adapter. Select one narrow SDK-free adapter repair; production placement/integration does not advance.

This is a source-derived counterexample, not a newly executed failing test. All 29 existing focused methods and exact-head CI were read; no source/test change, test/build/CI rerun, SDK/provider/device execution or runtime wiring occurred in D-147.

Starting remote main was directly verified as `7ae86360a3fcc7b2d43703ecbcd8cbf32ce0ba84`. Authoritative implementation remains `dff78b4161da6dc2e12ccdf6a603dfbdbbd32c2a`. D145 base `ec352ea76ab43a4a980f63a09a7244203178f43a` → implementation adds only LegacyTerminalSettlementAdapter.kt and LegacyTerminalSettlementAdapterTest.kt. Implementation → starting main changes only D146 provenance, TEST_STATUS, CURRENT_HANDOFF and Fuel contract. Recursive trees were complete, not truncated. Coordinator source/tests and all existing production/test blobs are unchanged.

## 1. Evidence boundaries and reviewed inputs

Read MASTER v1.5, PHASE PLAN v1.5, current handoff, D146 provenance, D145 terminal-completion audit, D144 coordinator audit, D143 provenance; then exact adapter/coordinator sources and tests, MainActivity, KNApplication, ActiveGuidanceSnapshot, B bridge/gate/readiness, TEST_STATUS, Fuel and DECISIONS. Fresh repository-tree and all 31 Android main / 24 Android test Kotlin scans supplied reachability and annotation counts. Existing implementation CI run/jobs/logs were read.

Source anchors below refer to the unchanged implementation:
- **S**: app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt
- **C**: same directory/AppWideFactoryAdmission.kt
- **T**: app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt

Evidence classes: exact source transitions; existing fake tests and their actual assertions; existing CI execution; inference from a source-permitted schedule. None establishes official SDK exactly-once, terminal delivery, cancellation, physical idle or production readiness. D145 pinned SDK/static findings are historical evidence, not freshly executed SDK evidence.

## 2. Concrete residual defect: dispatch-return obligation disappears

S109–124 sets finalizing, transfers children and then calls external dispatch outside locks. Transfer is atomic and correctly registers children first. But S123 catches dispatch failure by calling only `admission.markUncertain(child)`; its Boolean result is ignored. C159–163 returns false when that exact step was already removed.

An admitted same-root, same-process trace requires no forged token, mutable collection, direct primitive settlement by an untrusted caller or SDK behavior:

1. A valid G4 first factory accepts SUCCESS and returns normally. Its handler completes.
2. finishCallback registers exact G4_BASELINE_ROUTE child and removes the completed call.
3. dispatch(child) synchronously calls this adapter's asyncStep(child, submit = { sink.accept { ERROR_ONLY } }).
4. The nested submit and handler both return normally. Its own barrier is satisfied; finishStep(child, emptyList()) removes the baseline step.
5. Control returns to the still-running outer dispatch, which throws an actual exception.
6. S123 calls markUncertain on the now-absent baseline child: false. Parent is already settled; finalizing is true; no uncertainty becomes sticky.
7. After the enclosing adapter call returns, finishRoot can succeed. beginExclusion/tryReserve can succeed because roots/steps/calls and uncertainEver are empty/false.

The dispatch throw is swallowed. The missing obligation is the **outer dispatch's lexical normal return**, not the nested async submit's return. D145 requires ambiguous child submission to remain uncertain and any risky post-transfer tail to remain represented. The child was registered but did not remain live through that outer seam. Test13 throws before consuming the child and therefore does not exercise this trace.

An equivalent trace can transfer the child onward before dispatch throws: uncertainty cannot be assigned to an obsolete token simply because a descendant still happens to block today. A later descendant completion can expose the lost failure. This does not prove an actual duplicate SDK call or SDK idle breach; it proves the dormant adapter's selected fail-closed app-accounting contract is incomplete.

### Why this is not a D143 coordinator defect

The coordinator faithfully rejects uncertainty for an absent token and faithfully performs a same-lock zero check. Its trusted caller must not retire responsibility before all owned submission tails resolve. D146's dispatch composition fails that obligation. Do not change the coordinator to infer unknown external work or make diagnostic snapshots authoritative.

### finalizing and exception analysis

S110–114 serializes finalization and prevents duplicate transfer. Before finalization, submit/handler/queued-action throws retain the exact parent; their barriers are sound. After finalizing, breakUncertain deliberately does nothing. Under exact closed ownership, there is no legitimate pending original submit/handler/queue exception after all corresponding return/completion facts are true. Transfer uses fixed ordinary enum lists with no user callback. A normal null transfer with an independently removed parent is not reachable under this ownership contract; arbitrary raw primitive mutation is outside it. If a still-live transfer rejects, the explicit broken/markUncertain branch blocks it.

There is **no independently established stranded live-parent defect merely from setting finalizing early**. The concrete admitted exception after finalizing is external child dispatch. Its separate catch is insufficient once child ownership has already been consumed. Broad claims that every post-finalizing exception is harmless are therefore false.

## 3. commit-null / inspect classification: exact contract versus protocol misuse

S170–178 does not obtain an atomic rejection reason. C100–111 rejects for closure, wrong/dead root, wrong/absent/unclaimed/uncertain step or unsupported factory stage. inspect at C199 is a later diagnostic observation.

**Under admitted exact closed ownership with a valid matching root/factory-stage step, no other caller consuming/mutating that token and the adapter as sole claimant, non-close null is eliminated.** claimStep succeeded; the root remains live because the step exists; stage/root match is a precondition; uncertainty cannot appear through another owner. Close is monotonic. A failed commit then implies close and finishStep(empty) is truthful because no invocation occurred. Close after successful commit instead leaves an ENTERING CallRecord; recordInvocationStarted and submit continue with that call blocking reservation. No later inspect branch is used.

Explicit answers:
- A: same-process wrong root is representable by the independently supplied parameters, but is **not valid supported use under the exact root/step contract**. The API does not enforce that precondition before claimStep.
- B: for a valid matching factory-stage pair under exclusive ownership, no other legitimate allowed-state rejection was found.
- C: exact ownership **plus root/stage validity**, not ownership alone, eliminates non-close null.
- D: no concrete commit-null defect is established **inside that admitted valid-input contract**. This does not prove general rejection-path safety.

The defensive protocol-error path does have a source-demonstrable TOCTOU: create two live same-process roots, supply root B with root A's valid factory step; claim succeeds, commit rejects while allowed; close then wins before inspect; finishStep on A's step succeeds instead of marking it uncertain. With no intervening close it becomes uncertain. Test28 rejects foreign-coordinator steps before this branch and does not cover this same-coordinator mismatch. This trace requires violating the exact-pair input contract, unlike the admitted dispatch defect above. Do not hide it or cite test28 as proof against it.

**inspect-state use is conditionally acceptable only as redundant observation in the valid-pair proof; it is not an authoritative classification of arbitrary rejection and is not B/readiness authority.** Any future widening to guaranteed fail-closed handling of malformed root/stage inputs must remove this causal inference or conservatively retain uncertainty. D147 does not silently widen the accepted primitive/input contract or select a second repair task. A permanent conservative block on unclassified null is a possible future policy with a liveness cost, not an implemented correction.

## 4. Source model and active schedule review

### Ingress, facts and factory barriers

Outcome is neutral app evidence, not raw SDK payload. Submission facts distinguish NOT_STARTED, SUBMITTING, RETURNED_NORMALLY and THREW; response/handler/queue facts coexist monotonically. S74–95 wins accepted under the operation lock before any reducer/getter/app effect; duplicate or broken/finalizing ingress returns false. Factory coordinator claim follows the local win. If it fails, broken plus exact live-parent uncertainty is attempted; an independently removed call requires contract violation. Async claim is already done at entry, so its ingress claim is true without a second coordinator claim.

Reducer throw, MALFORMED_NULL and CONTRADICTORY prevent handler/child effects and retain uncertainty. childStages validates outcome before handler. Handler throw is caught; no handlerReturned fact is manufactured. If concurrent submission failure makes broken true before or after the handler's selected/handlerReturned write, finishIfReady still refuses. An already accepted in-flight handler may continue after concurrent failure; broken is not cancellation of already-running effects, and the uncertain parent remains blocking.

Factory normalReturn records coordinator return first, then local RETURNED_NORMALLY. In the gap, callback can claim/finish its handler but local SUBMITTING still prevents transfer. The later local publication triggers exactly one transfer. Callback-before-return retains the call and stages only neutral Outcome; no child is yet registered/dispatched. This safely strengthens D145's conceptual pre-return child staging because the parent remains live. Callback-then-throw and throw-before-callback retain uncertain call and suppress staged dispatch; late ingress is inert. Normal return without callback leaves the call outstanding indefinitely.

ERROR_ONLY finishes empty only after all return/handler/queue barriers. STALE is allowed only for ordinary factory; G4 STALE and unsupported factory EMPTY become uncertain before effects. SUCCESS maps G4_FIRST_FACTORY→BASELINE_ROUTE, G4_SECOND_FACTORY→FINAL_DIAGNOSTIC, ORDINARY_WORKER→ORDINARY_ROUTE. Current outcomes produce zero or one child, never multiple children. All transfer registration precedes parent release under C's lock.

### Queued handler

S14–35 admits one queue submission during the accepted, unfinished handler. queuedClaimed atomically makes physical runnable delivery one-shot. Actual execution alone cannot settle: queuedReturned and handlerReturned must also be true. Synchronous execution followed by enqueue throw leaves the original token live and uncertain; action throw does likewise. An action that never executes remains outstanding after normal enqueue return. A repeated delivered runnable after settlement cannot rerun the action. There is no callback/queue deadline that fabricates settlement. Before finalizing, every queue obligation must already be resolved, so a legitimate late first queued action cannot coexist with finalizing. Reuse outside the handler contract can throw a check failure; no arbitrary direct internal Operation mutation is admitted.

### Async steps and fixed graph

asyncStep claims before external submission. Callback-before-return keeps the exact step live; callback-then-submit-throw makes it uncertain without child dispatch. Throw-before-callback makes late ingress inert; no callback blocks. Search SUCCESS→first factory; baseline SUCCESS→second factory; ordinary-route SUCCESS or ERROR_ONLY→guidance effect; final diagnostic/guidance SUCCESS→empty. ERROR_ONLY elsewhere, and EMPTY/STALE on supported async stages, finish empty after barriers. Malformed/contradictory and unsupported stage mapping become uncertain. Wrong-stage validation happens at accepted response, not before submit; do not claim a general no-submit guarantee for malformed stage input. Proper entry-stage selection remains an input precondition.

The local async submission barrier covers its submit function; it currently does not cover an outer dispatch wrapping that operation (section2). This is why sound individual barriers do not establish sound composition.

### Ordinary worker and close

S231–265 requires ORDINARY_WORKER and claims once. Local returned/entered/consumed facts gate committedFactory. Synchronous worker body before start return only records entry. Body then start throw, or start throw before body, marks the retained worker uncertain and later body is inert. Normal start return with body later invokes once; missing body keeps the claimed worker blocking. Repeated body cannot enter twice. consumed is set before committedFactory so reentrance does not retry.

For a valid pair, close between worker return and commit takes truthful no-submit retirement; close after commit retains the call. A failed recordInvocationStarted after a successful commit is not reachable under exclusive ownership; the explicit failure branch attempts uncertainty on that call. There is no external hook between the started marker and lexical submit. retireUnsubmitted accepts only exact unclaimed, nonuncertain registered steps; it cannot settle claimed/submitted work.

### UI/diagnostic/ordinary responsibility

G4 final diagnostic is a tracked async step through callback and optional queued UI action; it creates no third factory or readiness/A child. Ordinary stale/error cleanup is represented by retained factory and optional queue. Source ActiveGuidanceSnapshot.bindPendingTrip/failPendingLaunch invalidates observation authority before stale checks; fake neutral STALE does not prove that production stale handling is pure. Ordinary route ERROR_ONLY still transfers guidance-effect cleanup responsibility before dispatch. Guidance effect throw is sticky under its own operation/queue barrier.

Guidance SUCCESS has a source path to empty transfer after actual handler, queued action and submit return. It does not establish active A/readiness/SDK completion. **Normal successful guidance-effect completion has no dedicated successful focused test**; the SUCCESS-labelled test310 throws from the action, and test284 settles STALE. This is an evidence gap, not a second source defect. No production placement/lifetime conclusion is drawn.

### Other attempted counterexamples

Parent removal before child registration is excluded by the coordinator lock. Foreign process/coordinator tokens are rejected by identity before submission; same-process wrong-root defensive handling has the separate qualification in section3. Directly calling exposed internal Operation methods, mutating its flags, externally settling its exact token or giving executable/mutating enum Lists violates closed ownership. An uncertain parent is never cleared by callback, queue, lifecycle, timeout or reservation. Late duplicate after reservation is rejected by the retained ingress tombstone. SDK physical duplicates may still arrive; no SDK cancellation guarantee follows.

## 5. Actual 29-method test map

These are actual @Test methods, not scenario-label counts. Assertions are summarized faithfully. S/C invariants above supply source proofs beyond sampled schedules. No method was rerun by this audit.

| # / T line / method | Actual stimulus and asserted evidence | Source invariant supported; limitation |
|---|---|---|
| 1 / 36 factoryNormalReturnDoesNotSettleWithoutCallback | Submit returns with no response; call1 and three failed reserve attempts | accepted gate; finite checks, not callback liveness |
| 2 / 44 factorySynchronousCallbackTransfersOnlyAfterNormalReturn | SUCCESS inside submit; call1/step0/dispatch0 inside, call0/step1/dispatch1 afterward | factory local return barrier; no close in midpoint |
| 3 / 58 callbackThenFactoryThrowKeepsOriginalCallUncertainAndChildUndispatched | Actual callback then thrown exception; uncertain1/call1/dispatch0, late reducer0, reserve fails | exact factory retention and sticky failure; fake invocation |
| 4 / 74 factoryThrowsBeforeCallbackAndLateCallbackIsInert | Capture sink then throw; late accept false/reducer0, uncertain1/reserve fails | broken before late ingress; no SDK claim |
| 5 / 86 factoryHandlerThrowDoesNotTransferAndDuplicateIsInert | Handler throws; no dispatch, duplicate reducer inert, uncertain1 | handler-return barrier; no successful handler-tail coverage |
| 6 / 98 acceptedReducerThrowIsUncertainBeforeAnyHandlerOrChild | Factory and search reducers actually throw; factory handler/child0, duplicate inert, uncertainty | pre-effect reducer protection; no raw SDK getter tested |
| 7 / 113 malformedAndContradictoryFactoryResponsesReallyBlock | Both neutral invalid outcomes driven; effects0/uncertain1/reserve fails | validation before handler; neutral enum not SDK decoding |
| 8 / 123 factoryErrorOnlyAndDelayedCleanupSettleAfterRealQueuedAction | Store cleanup action, close; call1 until action, then call0/effect1/root finish/reserve; duplicate action remains1 | queue completion+return and one-shot; fake UI |
| 9 / 139 queuedHandlerNeverExecutesAndCannotBeTimedOutOfTheLedger | Stored action not executed; call1 and repeated reserve failure | missing-action gate; no timeout engine exercised |
| 10 / 149 nestedSynchronousActionThenEnqueueThrowMakesFactoryUncertain | Enqueue runs action (count1) then actually throws; uncertain1 | queuedReturned barrier; not outer child dispatch |
| 11 / 159 asyncSearchCallbackBeforeReturnKeepsExactStepAndChildWaits | SUCCESS in submit; step1/dispatch0 inside, step1/dispatch1 after | async return gate; counts alone do not assert object identity |
| 12 / 171 asyncSearchCallbackThenThrowKeepsParentUncertain | Search callback then actual submit throw; child0/uncertain1 | retained WorkStep; one search stage |
| 13 / 181 childDispatchFailureIsAttributedToAlreadyRegisteredChild | Dispatch sees step1 then immediately throws; step1/uncertain1 | registration before dispatch and live-child failure; **does not settle/transfer child before throw** |
| 14 / 189 asyncBaselineRouteCannotDispatchSecondFactoryAfterSubmitThrow | Manually prepared baseline; callback then throw; second0/uncertain1 | baseline return barrier; not full production G4 chain |
| 15 / 206 asyncThrowBeforeCallbackAndNoCallbackRemainBlocking | Actual throw with retained sink and rejected late reducer; separate no-callback case step1/reserve fails | broken/pending gates; finite waiting checks |
| 16 / 219 asyncHandlerThrowAndMalformedResponsesBlock | SUCCESS handler throw plus malformed and contradictory cases; uncertainty each | async failure routing; no per-branch handler counter |
| 17 / 229 trackedFinalDiagnosticWaitsForCallbackAndUiAction | Prepared chain; second factory→final, delay callback and UI; reserve fails before, root finish/reserve after | final diagnostic composition; intermediate root itself also blocks, no direct step-count/root-finish-negative assertion |
| 18 / 251 ordinaryWorkerCannotEnterFactoryBeforeStartReturns | Body runs inside start; factory0/step1 inside, factory1/call0 and root finish after error result | returned+entered gate; fake thread start |
| 19 / 261 ordinaryWorkerBodyThenStartThrowIsUncertainAndNeverEntersFactory | Sync body then start throw, repeated late body; factory0/uncertain1 | worker consumed barrier; no real Thread |
| 20 / 272 ordinaryStaleBindDoesNotDropHandlerAuthorityPrematurely | STALE factory queues cleanup; call1 before, cleanup1/call0/root finish after | composite cleanup gate; no real bindPendingTrip execution |
| 21 / 284 ordinaryRouteFailureTransfersCleanupEffectBeforeDispatch | Worker success→route error→guidance effect; dispatch sees step1/exact stage, effect STALE handler1 and root finish | cleanup child registration; not normal guidance SUCCESS |
| 22 / 299 ordinaryErrorOnlyFactoryCleanupIsNotTextOnly | Error-only factory queues fake invalidation; call1/effect0 before, effect1/root finish after | actual fake cleanup required; not production observer invalidation |
| 23 / 310 guidanceEffectAmbiguousThrowIsSticky | Route success creates effect; effect SUCCESS queues synchronous action which throws; uncertain1/reserve fails | effect action-throw routing; **no normal guidance-success completion** |
| 24 / 321 concurrentFirstIngressHasExactlyOneReducerAndChild | Two threads/latches; winners/reducers/effects/children each1, step1 | local winner lock; scheduler-selected winner, not exhaustive interleaving |
| 25 / 340 returnResponseRaceFinalizesOnlyOnce | Submit/release and response threads; completion waits; child1/step1 | sampled return-response concurrency; not both forced midpoint orders or factory coordinator/local gap |
| 26 / 356 lateDuplicateAfterReservationCannotCreateAuthorityOrEffects | Search error, root finish, actual close/reserve, late accept false/counter unchanged/reserved | retained tombstone; no physical SDK delivery |
| 27 / 367 reservationHasNoAdapterConversionOrInvokeCapability | Actual fake lifecycle/reservation, counters unchanged; outer-class reflection excludes reservation/BOnly/KNSDK/readiness types; invalidation | materially improves weak case18; reflection does not cover all nested bodies/transitive runtime code |
| 28 / 385 exactTokenIsolationAndProvenUnsubmittedStep | Foreign coordinator step rejected with invocation0, original step retained; unclaimed retirement succeeds, claimed fails | identity and retire guard; no same-coordinator wrong-root or all worker/call variants |
| 29 / 397 closeRefusesFactoryBeforeInvocationAndClaimedStepHasNoSuccessor | Close first with valid pair; factory null/invocation0/root finish/reserve | truthful closed no-submit branch; no failed-commit→inspect interleaving |

Weak case18 is materially improved by real reservation lifecycle plus capability/counter checks, but its reflection scope remains bounded. Weak case21 is materially improved by tests3/4/6/10/12/14/19/23 actually executing exceptions, rather than merely invoking markUncertain. Assertions made inside adapter-caught callbacks can themselves be caught as Throwable; successful outside-state/counter assertions matter. Do not treat a catch-converted assertion as independent proof of its intended exception source.

**29 tests adequately support their bounded positive claims: YES. Sufficient for full adapter acceptance: NO.** Missing dispatch-consumed-child exception coverage is material. Other gaps: normal guidance success, forced factory coordinator-return/local-return gap, deterministic both-order return races, same-root mismatch error classification, stronger intermediate final-diagnostic counts, full nested/transitive capability inspection and production placement/lifetime. They are neither invented passing tests nor authorization for production wiring.

## 6. Counts, reachability, preservation and CI

Focused29 + preserved relevant367 = **396**. All Android @Test annotations441 minus unrelated FuelInputEvidence9 and FuelReachability36 =396. FuelStationEvidenceAdmission24 stays included. Test fixture has zero annotations.

| Test file | @Test count | Relevant scope |
|---|---:|---|
| ActiveGuidanceSnapshotTest.kt | 21 | included |
| AppWideFactoryAdmissionTest.kt | 27 | included |
| BOnlyDisabledAdapterTest.kt | 17 | included |
| BOnlyExperimentGateTest.kt | 3 | included |
| BOnlyFakeOperationTest.kt | 31 | included |
| BOnlyInstalledTerminalizationTest.kt | 7 | included |
| BOnlyOperationCoreTest.kt | 4 | included |
| BOnlyOwnerLineageRevalidationTest.kt | 6 | included |
| BOnlyRealBridgeFixture.kt | 0 | included |
| BOnlyRealFactoryBridgeTest.kt | 16 | included |
| BOnlyRealSchedulingArbitrationTest.kt | 20 | included |
| BOnlySdkReadinessTest.kt | 1 | included |
| BOnlyTimeoutDeadlineCleanupTest.kt | 17 | included |
| BOriginConstructorProjectionTest.kt | 13 | included |
| FuelInputEvidenceTest.kt | 9 | excluded |
| FuelReachabilityTest.kt | 36 | excluded |
| FuelStationEvidenceAdmissionTest.kt | 24 | included |
| LegacyTerminalSettlementAdapterTest.kt | 29 | included |
| LivePlanningInputLeaseTest.kt | 39 | included |
| OfflineFakePlanningCoordinatorTest.kt | 35 | included |
| PlanningRequestBoundaryTest.kt | 29 | included |
| PrimaryRouteOriginConversionTest.kt | 15 | included |
| RouteConfigurationReconstructionTest.kt | 26 | included |
| SupportedDestinationReconstructionTest.kt | 16 | included |

Fresh main Kotlin scan: adapter product callers **0** (identifier appears only at its declaration). MainActivity/KNApplication/B bridge/B gate/B readiness adapter references **0/0/0/0/0**. Adapter has no SDK, Android, UI, Activity, Handler, readiness, permit or reservation dependency. Raw substring "Handler" in factoryHandler is a local parameter name, not an Android Handler reference. Reflection test27 and source scanning are separate evidence.

Production readiness issuers **0**; production B permit issuers **0**. Production gate remains unavailable; readiness test controller is not an issuer. makeTripWithStart expressions: MainActivity legacy **3** (lines725,761,3171), dormant B bridge **1** (line121), total **4**. D146 adds **0**, D147 adds **0**. Existing three legacy expressions are still unguarded. App-wide once **OPEN / NOT ENFORCED**.

F1/F2/F3/F4/F5 retain their previously accepted bounded source/offline scopes: their source and tests are unchanged; this is not a new runtime closure or post-D146 adapter acceptance. D143 coordinator source/API/tests unchanged and its D144 trusted primitive acceptance preserved. SDK idle **NOT PROVEN**; real-call authorization **NO**.

Exact implementation-head CI:
- SHA `dff78b4161da6dc2e12ccdf6a603dfbdbbd32c2a`.
- [Run36091852259](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36091852259), [job107935755273](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36091852259/job/107935755273).
- Model contracts: 479 tests,479 pass,0 fail.
- Android unit PASS; debug build PASS.
- Artifact upload FAIL — storage quota; overall workflow **FAILURE**.
- Existing logs: model totals03:48:43, unit BUILD SUCCESSFUL03:50:32, debug BUILD SUCCESSFUL03:50:52, quota failure03:50:53.
- **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**
- No audit rerun; no inference that existing passing CI covers the counterexample.

## 7. Decision table

YES rows refer only to the exact closed, dormant, SDK-free scope described above.

| Question | Decision / boundary |
|---|---|
| Concrete D146 defect found? | YES — dispatch can lose its child uncertainty target after synchronous child settlement |
| Adapter source model sound as a whole? | NO |
| First-response one-shot / rejected reducer-effect inert? | YES / YES |
| Factory normal-return / async WorkStep return barriers? | YES / YES for their own submission functions |
| Callback-before-return / callback-then-throw / throw-before-callback? | YES / YES / YES within those functions |
| No callback blocks? | YES |
| Reducer throw / handler throw / malformed-contradictory safe? | YES / YES / YES |
| Queued one-shot / sync execution then enqueue throw / never-exec blocks? | YES / YES / YES |
| finishIfReady exactly-once? | YES — one transfer attempt |
| finalizing creates stranded state? | NO independent live-parent counterexample under closed ownership; post-transfer dispatch uncertainty is the concrete defect |
| Child transfer before dispatch? | YES |
| Dispatch failure reliably targets child uncertainty? | NO — only while exact child remains live |
| Commit-null classification race defect? | NO within admitted exact valid-pair contract; YES representable defensive TOCTOU for wrong-pair input outside that contract |
| inspect-state TOCTOU acceptable under admitted contract? | YES conditionally as redundant monotonic-state observation; NO as generic rejection-cause authority |
| Worker return barrier / body then start throw safe? | YES / YES |
| G4 final diagnostic tracked? | YES in source/fakes; intermediate test assertion limitation noted |
| Ordinary stale/error cleanup / route→guidance effect tracked? | YES / YES, subject to outer-dispatch defect |
| Guidance effect successful-completion evidence adequate? | NO dedicated successful normal completion test; source path exists |
| Weak case18 / weak case21 materially improved? | YES / YES, bounded |
| Coordinator unchanged / still accepted? | YES / YES |
| Adapter SDK-free / product caller count? | YES / 0 |
| MainActivity / KNApplication / B bridge-gate-readiness refs? | 0 / 0 / 0-0-0 |
| Production readiness / B permit issuers? | 0 / 0 |
| Factory legacy / bridge / total? | 3 / 1 / 4 |
| App-wide once enforced / SDK idle proven / real call authorization? | NO / NO / NO |
| Current S / synthetic S / physical SDK next? | NO / NO / NO |
| 29 methods support bounded claims / full acceptance? | YES / NO |
| New smaller blocker? | YES — retain dispatch-return responsibility and exact uncertainty target |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |

## 8. Exactly one successor

**NEXT EXACT TASK: GPT-6 Sol / Medium — narrow dormant SDK-free terminal/async adapter dispatch-return settlement and uncertainty-target repair.**

Smallest scope: LegacyTerminalSettlementAdapter and focused offline tests, plus necessary provenance/status documentation. Preserve D143 coordinator source/API and F1–F5. Do not wire production, edit MainActivity/KNApplication/B bridge/gate/readiness, issue readiness/permit, run real SDK/provider/device work, or advance S/Fuel. The future repair must preserve an exact live responsibility until the outer dispatch returns normally, including synchronous nested child consumption/transfer. A catch that only checks a false markUncertain result after all tokens are gone is insufficient. Do not invent global authority from inspect, a Boolean, or a synthetic reservation.

A viable adapter-local direction is to defer that child's submission/settlement handoff until its dispatch-return obligation is resolved, or otherwise retain its exact live step through nested completion. The implementation must prove the chosen protocol against reentrant callbacks and both factory/async children; this audit does not prescribe an unreviewed patch or require a generic scheduler. If an adapter-only correction cannot meet the invariant, stop with the precise contract obstacle rather than silently modifying the accepted coordinator.

Minimum evidence for that one repair:
1. Deterministic fake dispatch invokes a child synchronously, completes it ERROR_ONLY, then throws: exact obligation uncertain, no successful root finish/reservation, duplicate ingress inert.
2. Child transfers onward synchronously and dispatch then throws: neither eventual descendant completion nor obsolete-token failure clears/loses the dispatch uncertainty.
3. Normal dispatch return with synchronous and delayed child work still completes exactly once; missing dispatch return/child callback/action stays blocking.
4. Dispatch throw before child entry and concurrent close/return schedules retain exact ownership; no duplicate factory/effect.
5. Preserve all existing return/queue/worker and counter assertions; add actual normal guidance-effect SUCCESS completion evidence when touching that composition. Tests must drive real fake throws and inspect exact coordinator counts/reservation, not only call markUncertain.
6. Report actual new/total annotation counts and exact implementation-head CI with artifact failure separately; no production/SDK evidence substitution.

The next task is the narrow repair above only. Three-site placement audit remains deferred; it is not a second selected next task.

## 9. Documentation and stop boundary

D147 changes only this audit, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Historical D146 provenance remains unchanged; its blanket dispatch-uncertainty wording is superseded by this audit. Its ambiguous "no callback or queued action remains outstanding" must be read as corrected here: **missing callback or queued action remains outstanding indefinitely**.

MASTER/PHASE PLAN v1.5, versionName0.5.21/versionCode50, COST_LEDGER, LEARNING_DATA_FLYWHEEL, DRIVE_AWARENESS_ROAD_INTELLIGENCE and ASRA_DECISIONS unchanged. planning_dispatch=false; Fuel OFF; G6-ACTIVE/G6-EXEC OPEN. No source/test/runtime/SDK/readiness/permit/legacy integration change. Commit identity and post-publication remote-main verification are reported by the final response; a document cannot embed its own future commit hash.
