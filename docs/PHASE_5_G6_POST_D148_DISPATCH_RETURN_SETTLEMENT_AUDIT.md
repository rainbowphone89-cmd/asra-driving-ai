# D-149 — Post-D148 dispatch-return settlement design/evidence audit

Date: 2026-09-25. GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## Verdict

**B — one concrete D148 residual adapter defect remains: a first delayed child entry can be dropped between publishing RETURNED_NORMALLY on an empty gate and removing that gate.** This is an admitted same-instance schedule, with correct root/step, no direct coordinator mutation, no duplicate entry and no invalid interpretation of a return value.

**The D147 exact uncertainty-loss counterexample IS source-closed under the explicit same-instance mediation contract.** D149's residual defect is a distinct availability/progress failure: valid first child work is silently rejected and the live child remains unclaimed indefinitely. Reservation stays blocked; this is not a newly demonstrated unsafe reservation or lost uncertainty target.

Select exactly one narrow adapter return/publication repair before any placement audit. No implementation, source/test edit, test/build/CI rerun, SDK/provider/device execution, runtime integration or readiness/permit action occurred in D149.

## 1. Authoritative inputs and changes

First direct remote-main guard matched **e8d2243883d6e262af2e1933a71a74a3e7fbc22f** before any edit. D147 starting docs head: 7df2fdc57b7a80b650aad791ccd0930c2b00e33a. Exact D148 implementation: **373f0f574a715f825cebcde383b49ce16c3c7a1f**. Final D148 docs/current main: **e8d2243883d6e262af2e1933a71a74a3e7fbc22f**.

Mandatory inputs fetched in order: MASTER v1.5, PHASE PLAN v1.5, current handoff; D148 provenance; D147 audit; D146 provenance; D145 terminal/async contract; adapter source/tests; coordinator source/tests; MainActivity; B bridge/gate/readiness; exact CI run/jobs/logs; TEST_STATUS, Fuel contract, DECISIONS. Further fresh scans cover all31 main and all24 test Kotlin files, including KNApplication. Source schedules below are analytical evidence, not newly run tests.

Complete recursive tree comparisons show:
- D147→D148 implementation changes only LegacyTerminalSettlementAdapter.kt and LegacyTerminalSettlementAdapterTest.kt.
- Adapter blob: fa3e13109c3753c358370d828a8d8855d08f7de7 → 46defb4987cdb98728eaf7462879f7515fd5f883.
- Adapter-test blob: e156904b5b163b78942075212c82aeed57a95c6d → 68dcc7b499c5f3254acbe54f5697ebf637dde448.
- Implementation→current main changes four docs only: D148 provenance, CURRENT_HANDOFF, TEST_STATUS, Fuel.
- D143 coordinator source and tests, MainActivity, KNApplication, B surfaces, F1–F5 and other pre-existing code/tests retain exact blobs. Old29 adapter test bodies are an exact prefix of current tests before the added methods; not merely name matches.

Anchors at the implementation/current source:
- **S**: app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt
- **T**: app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt
- **C**: app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/AppWideFactoryAdmission.kt
- **M**: app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt

## 2. Concrete admitted defect: empty returned gate rejects the first entry

S22–28 only stages while state==DISPATCHING and entry==null. Every existing gate in RETURNED_NORMALLY returns REJECTED, regardless of whether any entry was ever staged. S43–46 changes the state and snapshots entry under dispatchLock; gate removal is a separate later critical section at S51.

Exact source-permitted trace:

| Order | Dispatch thread D | Child worker thread W | Coordinator / gate |
|---|---|---|---|
| 1 | Parent transfers exact C1, installs gate, calls dispatch(C1) | — | C1 live/unclaimed; DISPATCHING, entry=null |
| 2 | dispatch safely publishes C1 to its one child worker and returns normally without inline adapter entry | Worker scheduled but not yet entered | No user protocol violation |
| 3 | S43–46 publishes RETURNED_NORMALLY and reads entry=null; releases dispatchLock | — | C1 live; returned empty gate still mapped |
| 4 | Paused before S51 removal | First call to the SAME adapter.factory(root,C1,...) or asyncStep(C1,...) | S28 returns REJECTED; no core call, no claim, no staging |
| 5 | — | Receives null, does not infer cleanup/failure authority, returns normally | Intended submit/reducer/effect count0 |
| 6 | S49 has no staged work; S51 removes gate | No retry is scheduled | C1 remains live/unclaimed, uncertainty0 |
| 7 | Root finish attempted after the work path has returned | — | finishRoot false; close/tryReserve null indefinitely without additional intervention |

Publication can be through an ordinary safe queue/worker; there is no need for reflection or a racy variable. Preemption at a lock-release boundary suffices. The worker is not a duplicate. Same-instance ownership, minimal dispatch, valid stage and ignored nullable return all hold. Close is not necessary to cause the defect; close only exposes the remaining uncompleted obligation.

This is not the intended missing-callback behavior: the first valid child submission was never allowed to occur despite successful dispatch and actual worker delivery. It is not a gate-map memory leak: finally removes the gate, but removes no coordinator WorkStep and preserves no continuation to run later. Retrying all null returns is not an accepted repair; null also denotes already-staged work and would obscure the one-shot contract.

The existing delayed test T480 enters adapter.factory only after the parent adapter call has fully returned, so S51 already ran. It does not exercise the publication/removal interval. CI PASS therefore does not refute the schedule.

**Smallest correction target:** atomically resolve an empty gate with normal-return publication, or make the first post-return entry eligible while preserving exactly one claimant. In particular, distinguish an empty returned gate from a returned gate with an already-selected continuation. Keep the latter's duplicate rejection. No new coordinator state, global poison or typed API redesign is required by this defect. This audit provides an invariant and evidence requirement, not an implementation.

## 3. D147 closure and DispatchGate source proof

Pre-D148, parent transfer registered C1 and removed its completed parent; external dispatch could synchronously run adapter work that removed C1, then throw. The old catch called markUncertain on an absent token, returned false and left no uncertainty. A later finishRoot/reservation could succeed. That was admitted under D146's then-current composition and required no dishonest coordinator call.

D148 adds IdentityHashMap<WorkStep,DispatchGate> (S16–20) using exact reference identity, matching token identity membership. Gate creation precedes external dispatch (S31–36). Transfer returns fresh child objects; between C's same-lock child registration and S33 gate insertion there is only deterministic adapter/list code, no user callback exposing C1. Fixed current child lists contain zero or one element.

S22–29 stores one closure without calling coordinator, submit, reducer or handler. factory/async wrappers return null (S199–200/S275–276); ordinaryWorker would return false (S302–305). A second attempt while DISPATCHING cannot replace the first closure. The fixed graph has no transferred ORDINARY_WORKER child; its guarded wrapper is future-proofing, not a currently exercised staged worker path.

On external dispatch throw, S38 sets THREW; S40 marks the exact still-live child uncertain; S51 removes the gate. While the gate is DISPATCHING/THREW, same-instance public entry cannot claim/commit/submit, and adapter.retireUnsubmitted returns false (S346–348). Under exclusive mediation no other path has removed or already marked that token. Thus check(markUncertain(child)) is true by construction in this admitted scope. The staged closure is never drained on this path. D149 found no admitted residual dispatch-throw schedule that loses its exact uncertainty target.

On normal return, S43–46 snapshots the one staged closure. S49 directly invokes factoryCore/asyncStepCore/ordinaryWorkerCore outside the lock; it must bypass stageEntry for this selected entry. Gate remains RETURNED_NORMALLY during the drain. Other public same-child calls are correctly rejected when a continuation actually exists. Nested C2 gets a distinct gate; identities cannot collide. When the selected core returns with callback pending, its CallRecord or claimed WorkStep remains in C; outer gate removal is not settlement.

No lock spans external dispatch, staged invocation, submit, reducer, handler, queue action or wait. No source wait/join/spin was introduced. All exiting dispatchChild paths remove the exact map entry in finally, including an unexpected staged exception. A dispatch that never returns intentionally keeps its gate/child outstanding. The new defect is only the first-entry rejection when there was no selected closure; it does not undermine these throw-path and already-staged proofs.

## 4. Same-instance contract — decision A

**Same-adapter-instance requirement is A: acceptable bounded placement precondition.** It is not automatically enforced by construction, and D148 is not safe for arbitrary adapter mixing.

The class/constructor at S6 allows internal module code to create multiple adapters against the same coordinator. Exact bypass:
1. Adapter A creates the gate for a valid G4_BASELINE_ROUTE C1.
2. Inside A.dispatch, Adapter B on the same AppWideFactoryAdmission calls asyncStep(C1), submits a synchronous ERROR_ONLY response, and returns normally.
3. B has no gate, claims and removes C1.
4. A.dispatch throws. A.markUncertain(C1) returns false; its check throws. A's original Operation has already finalized, so its enclosing catch cannot resurrect the original parent.
5. Root completion/reservation can become possible.

This is source-reachable without reflection or direct coordinator mutation, but it explicitly violates D148 provenance's same-instance mediation condition. The constructor is not a security boundary. D143/D144 also accept trusted exact ownership rather than arbitrary caller-proof primitives. The bypass must remain prominently documented, not counted as a passing isolation guarantee.

Direct coordinator claim/finish/retire on a gated token can also bypass A. That is outside the inherited exclusive adapter ownership contract. Creation/initial root registration and truthful root lifecycle remain coordinator responsibilities; placement code must not independently consume an adapter-owned step/call.

**Smallest future ownership candidate: one stable adapter per exact LegacyRoot, shared by every callback and child for that root, using the same process coordinator.** It need not be a process-wide adapter singleton. Distinct adapters for disjoint roots are safe: gates use disjoint step identities, and C serializes app-wide admission/reservation. Capture an immutable root/adapter context through G4 and ordinary continuations; Activity replacement cannot construct a replacement adapter for an in-flight gated lineage. This is a placement candidate, not implemented wiring or a new current task.

The mathematical same-instance requirement is narrower in time: while an enclosing gate can still own C1 or a staged continuation, no other adapter can consume C1. After normal return, completed gate removal and no selected continuation, an exact still-live/unclaimed child can be handed to another adapter safely because the outer return obligation is resolved. A per-root stable adapter is the simpler future structural rule and avoids timing-dependent ownership migration. D149's empty-gate race occurs even when that stronger rule is followed.

## 5. Staged result contract — decision A

**Immediate null/false for staged entry is A: safe non-authoritative return under the future placement contract.** A typed STARTED/STAGED/REJECTED disposition is **not required before placement** on the evidence reviewed. This does not excuse the dropped-first-entry defect; changing the result type alone would not execute the dropped continuation.

MainActivity currently uses neither FactoryCall nor AsyncStep result objects nor ordinaryWorker Boolean. The three legacy makeTripWithStart sites are standalone callback-based expressions (M725,761,3171). Future SDK submissions, accepted reducers and handlers can all be supplied through adapter arguments, and minimal dispatch closures can invoke the owning adapter then return normally without branching on its immediate nullable/Boolean result.

Required interpretation: factory null, async null and worker false during guarded entry must never mean close refusal, terminal failure, safe root cleanup, no future invocation, readiness or permission. Do not run a fallback SDK call, finish root/step, invalidate authority, or retry merely because of that return. The API does not expose a completion receipt. A caller that truly needs to distinguish outcomes before proceeding would need further design; no such dependency exists in present production code.

Source null comments describe staging, but ordinaryWorker's Boolean documentation is less explicit, and source comments alone do not enforce callers. A future placement audit must encode the non-authority contract and inspect every result use. This is a precise review obligation, not grounds by itself for typed-disposition implementation now. The D149 first-entry schedule obeys the return contract and still fails, so nullable ambiguity is not its cause.

Minimal future dispatch closure contract:
- Hand child control to the exact owning adapter or safely deliver it to a continuation bound to that owner.
- Do not directly call SDK, independently settle coordinator step/call, or perform untracked authoritative mutations.
- Ignore staged null/false as authority; return normally after the handoff unless there is real dispatch ambiguity.
- Keep mutation/cleanup/getter work inside the appropriate tracked reducer, handler or queued action.

If arbitrary effects occur directly inside dispatch, the live child can still block ambiguity, but the adapter does not prove what those effects did or undo them. That is an explicit placement boundary. Current code has zero product callers.

## 6. MainActivity feasibility and deferred placement

Read-only source supports a stable root context and callback-driven handling; it does not already implement either rule above.

| Existing flow | Source anchors | Ownership/return implication for later placement |
|---|---|---|
| G4 root/search | M657–709, reqPoiSearchAround673 | Register root/search before escape; accepted response and error/empty UI must remain owned |
| First factory → baseline | M725–758; routeWithPriority745 | Exact actual-entry guard, one response reduction, same adapter carried to baseline |
| Second factory → final diagnostic | M761–809 and following diagnostic UI | Same root/adapter, second exact entry, final route and queued diagnostics tracked |
| Ordinary root/worker/factory | M3153–3189; Thread3170/start3288; factory3171 | Stable launch context; worker/start and factory return obligations |
| Ordinary stale/error branch | M3178–3194 | failPendingLaunch/bindPendingTrip are authoritative cleanup, not pure stale checks |
| Ordinary route/UI/guidance effect | M3197–3284 | Capture same owner through queued UI; late stale test and guidance attempt/cleanup stay tracked |

Existing callbacks operate on trip/route results and side-effect handlers, not returned adapter Operation identities. Both G4 and ordinary chains can structurally capture a single root adapter. Process/lifecycle owner placement, exact completion notification/root finish and authoritative tail coverage still require a dedicated future audit; none is solved by the current dormant repair.

## 7. Return, close, staged exceptions and other attempted counterexamples

### Staged core exception inventory

S49 is not caught by the external-dispatch catch. Under valid stage/root and exclusive ownership:
- factoryCore first claims once. committedFactory either commits or handles exact close refusal; no external hook separates started marker from submit. Submit and normal-return processing are inside its catch.
- asyncStepCore constructs a fresh operation, begins once and catches submit/normal-return processing. Reducer/handler/queue exceptions are already routed by the operation.
- ordinaryWorkerCore validates/claims once, gates body on start normal return and catches start/attempt exceptions. Its committedFactory has the same valid-pair proof.
- check(beginSubmission) uses a fresh operation. The close-refusal finishStep check has the exact claimed, unmodified live step. Duplicate gate installation requires exposing/re-dispatching an already-owned token, outside the fixed fresh-child graph.
- check(markUncertain(child)) on a nested throw has its own fresh, unconsumed gated child. No external callback executes inside coordinator bookkeeping; only stable enum child lists are used.
- childStages rejects unsupported/malformed outcome through existing catches; invalid input and arbitrary direct internal Operation manipulation are not valid closed ownership.

**No ordinary valid-contract staged-core exception escaping without representation was established.** Resource exhaustion/VM failure is not covered by this bounded source proof. The different-instance bypass can make the check throw, but has already been classified outside the selected contract. Broad finalizing logic remains unchanged. D149's residual is a no-exception dropped entry.

### Close and callback schedules

| Attempted schedule | Source conclusion |
|---|---|
| Close while active dispatch later throws | Exact child stays live, becomes uncertain; close cannot remove it |
| Close after dispatch lexical return but before staged factory core | claimStep allowed for old child; commit refuses under CLOSING; exact never-submitted step finishes empty; zero factory invocation |
| Close before staged async old-work continuation | Async continuation of registered old work remains allowed/tracked; close blocks new factory commitment, not truthful cleanup of admitted work |
| Staged factory returns, callback pending, gate removed | CallRecord still live; no lost return obligation |
| Staged async returns, response pending, gate removed | Claimed WorkStep still live |
| Hypothetical staged worker with body pending | Worker step retained; current graph never transfers ORDINARY_WORKER |
| Staged C1 creates C2, C2 dispatch throws | C2's distinct gate retains exact uncertainty target recursively |
| Concurrent duplicate while selected C1 drain runs | RETURNED_NORMALLY gate correctly rejects; coordinator claim also prevents repeated later consumption |
| Callback while outer C1 gate clears | Operation ingress and its parent token remain authoritative; gate removal does not clear accepted/broken/finalizing |
| Late duplicate after settlement/reservation | Existing ingress tombstone rejects before reducer/effect; no new gate is minted |
| No-staged normal dispatch, entry after gate removal | Safe and covered sequentially by T480 |
| No-staged normal dispatch, first entry before gate removal but after state publication | **Concrete D149 defect in §2** |
| retireUnsubmitted while gate active | Same-instance adapter denies; direct coordinator call is outside ownership |
| Return/stage race: worker wins while DISPATCHING | One closure staged and drained normally |
| Return/stage race: return wins and there is already a selected closure | Duplicate rejection correct |
| Return/stage race: return wins with no selected closure | First valid entry misclassified; uncertainty0, outstanding step |
| Wrong root / inspect follow-up classification | D147 boundary unchanged: valid exact pair has no admitted non-close failure; malformed same-process pair still has defensive TOCTOU outside contract |

The first-entry race does not require widening the ownership contract, a callback failure or a close event. Atomic empty-gate release is therefore a smaller prerequisite than production placement, global ownership enforcement or typed return redesign.

## 8. New eight tests and the preserved regression scope

| Actual @Test / T anchor | What is driven and asserted | Scope/limitation |
|---|---|---|
| synchronousSettledChildThenOuterDispatchThrowKeepsExactChildUncertain /404 | Search produces first-factory child, same-adapter factory stages; child submit/effect0, steps1, retire denied, real outer throw; uncertain1, root false/reserve null, parent duplicate inert | Makes the old consumed-child state unreachable; not post-hoc recovery after actual child settlement |
| synchronousChildTransferOnwardThenOuterThrowCannotConsumeUncertaintyTarget /434 | Would-be first factory SUCCESS would create baseline; submission0/descendant0 before actual throw and afterward; uncertain1/root blocked | Prevention, not descendant discovery/poisoning; no C2 exists to complete later |
| normalSynchronousFactoryChildDispatchDrainsOnceAndFinalDiagnosticSettles /456 | First factory produces baseline stored outside dispatch; baseline then stages second factory, which stages final async; second/final count0 inside own enclosing dispatch, all three final counts1, zero steps/calls/uncertainty, root/reserve succeed | Covers nested second-factory/final gate composition; baseline itself is entered later, not synchronously staged in first dispatch |
| normalDispatchReturnLeavesDelayedChildCallbackIndependentlyOutstanding /480 | Search stores child, parent call returns, later factory captures response; close sees call1, ERROR_ONLY settles, duplicate false, root/reserve succeed | Delays response after entry; **does not force first entry between S46 and S51** |
| throwBeforeChildEntryMarksAlreadyRegisteredExactStepUncertain /494 | Actual immediate dispatch throw; steps1/uncertain1/root false/reserve null | Live unconsumed target |
| closeWhileDispatchingPreservesBothReturnAndThrowObligations /502 | Thread/latches stage factory then block dispatch; other thread closes; normal return refuses factory and cleans step, throw leaves uncertain child; invocation0 in both | Close occurs before lexical dispatch return, not a forced post-return/pre-drain seam |
| reentrantDuplicateChildEntryStagesOnlyOneContinuation /532 | Three same-child factory attempts before dispatch return; submit0 then exactly one submit/effect, no uncertainty, root/reserve succeed | Duplicates during DISPATCHING; not first late entry at an empty returned gate |
| ordinaryGuidanceEffectSuccessWithQueuedActionCompletesNormally /549 | Ordinary factory→route→effect; effect SUCCESS, synchronous queued action and submission complete; counts1, steps0/uncertainty0, root/reserve succeed | Closes D147's missing normal-success example in SDK-free app scope, no active-A/readiness evidence or dedicated duplicate guidance-success assertion |

Counter markers following inner assertions in the first two tests distinguish reaching the intended explicit throw from an earlier caught assertion. Other success-state assertions outside caught callbacks constrain their results. No newly executed testcase transcript is claimed.

All old29 bodies are byte-for-byte preserved. Changed wrappers still delegate to the same core when unguarded or selected for drain. First-response latch, rejected reducer/effect inertness, lexical return barriers, queued one-shot/execute-then-throw/missing-action behavior, ordinary start/body barrier, uncertainty routing, final diagnostic and stale/error cleanup are not bypassed. Existing callback/return-race and late-duplicate tests remain in the aggregate PASS. Their original bounded limitations from D147 remain. They do not cover the new empty-gate interval.

New8 + old29 = focused37; other relevant367; prior relevant396; current relevant404. Fresh annotation inventory449 minus unrelated FuelInputEvidence9 and FuelReachability36 (45) =404. FuelStationEvidenceAdmission24 remains relevant. This is **source annotation inventory + aggregate Android unit PASS**, not per-test CI transcript.

## 9. CI and structural preservation

Exact implementation **373f0f574a715f825cebcde383b49ce16c3c7a1f**:
- [Run36102510314](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36102510314), [job107967850448](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36102510314/job/107967850448).
- Model contracts **479/479 PASS,0 FAIL**.
- Android unit **PASS**; debug build **PASS**.
- Artifact upload **FAIL — storage quota**; overall workflow **FAILURE**.
- **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**
- Existing logs confirm totals and successful unit/debug tasks; upload reports storage quota. No test/build/CI rerun in D149.

Fresh all31 main Kotlin scan: adapter identifier only its declaration, product callers0. MainActivity/KNApplication/B bridge/gate/readiness refs0/0/0/0/0. Production readiness/B permit issuers0/0: gate production singleton permanently unavailable; readiness has only isolated TestController. SDK-free adapter source depends on identity map/coordinator/functions, not Android/SDK/B/readiness types. Future supplied closures may capture product objects; no transitive runtime lifetime safety is claimed for unwritten placement.

makeTripWithStart expression inventory: legacy MainActivity3 (725,761,3171) + dormant bridge1 (121) =4; D148 new0 and D149 new0. D143 coordinator source/API/tests unchanged and still ACCEPTED in bounded dormant scope. F1–F5 remain preserved in established bounded scopes. **App-wide once OPEN / NOT ENFORCED.** SDK idle NOT PROVEN; real-call authorization NO.

## 10. Decision table

YES answers are limited to valid, exclusively mediated same-lineage operations unless stated otherwise.

| Required decision | Result |
|---|---|
| Concrete D148 defect found? | **YES — first delayed entry can be dropped at returned empty gate** |
| D147 exact counterexample source-closed? | YES within stated same-instance scope |
| Gate installed before external dispatch? | YES |
| Same-instance reentrant child can consume before return? | NO |
| Child remains exact uncertainty target on dispatch throw? | YES |
| Descendant can exist before that outer return through staged C1? | NO |
| Normal return drains an already-staged entry once? | YES |
| Delayed child remains tracked? | YES as a ledger obligation; **first delayed execution is not always preserved** |
| Duplicate staged entry inert? | YES |
| Nested descendant dispatch protected recursively? | YES under same mediation |
| Gate cleanup complete? | YES on exiting paths; does not repair dropped entry |
| Different adapter during active gate can bypass? / within contract? | YES / NO |
| Same-instance contract acceptable placement precondition? | **YES — decision A** |
| Direct coordinator bypass possible? / outside trusted ownership? | YES / YES |
| Staged factory null / async null / worker false authoritative? | NO / NO / NO |
| Staged return contract decision | **A — non-authoritative return acceptable** |
| Typed disposition required before placement? | NO concrete requirement; not the selected repair |
| Valid-contract staged closure can ordinarily throw outward unaccounted? | NO such admitted path found; resource/VM faults not proven |
| Close between return and staged execution safe? | YES if an entry was selected; independent empty-gate race still exists |
| Normal guidance SUCCESS evidence adequate for D147 gap? | YES, bounded app settlement |
| Previous29 regression scope preserved? | YES |
| Coordinator changed? / accepted? | NO / YES |
| Adapter SDK-free? / product callers | YES /0 |
| MainActivity / KNApplication refs | 0 /0 |
| B bridge / gate / readiness refs | 0 /0 /0 |
| Production readiness / B permit issuer | 0 /0 |
| Factory legacy / bridge / total | 3 /1 /4 |
| App-wide once enforced / SDK idle proven / real-call authorization | NO /NO /NO |
| Current S / synthetic S / physical SDK next | NO /NO /NO |
| New smaller blocker? | YES — normal-return empty-gate first-entry preservation |
| G6-ACTIVE / G6-EXEC | OPEN /OPEN |

## 11. Exactly one next prerequisite

**NEXT EXACT TASK: GPT-6 Sol / Medium — narrow dormant adapter empty-gate normal-return publication / first delayed child entry preservation repair.**

Why smallest: change the adapter-local decision that mistakes an unselected first entry for a duplicate. D147 throw safety and staged one-shot behavior can remain intact. No coordinator redesign, ownership singleton implementation, typed-result overhaul, MainActivity/B wiring or production placement work is necessary to address this schedule.

Minimum evidence for that one repair:
1. A controlled deterministic schedule at the empty-gate normal-return publication/removal boundary: first same-instance factory-capable child entry must run once, not disappear. The test must expose the old behavior, not merely stress probabilistic timing.
2. Corresponding supported async-child entry, with normal response/handler completion and root/reservation success after real obligations finish.
3. Already-selected returned gate still rejects duplicate child entry; dispatch throw before normal return retains exact live uncertainty and suppresses staged work.
4. Exercise stage-wins and return-wins orderings, delayed entry after full gate removal, concurrent close, and nested descendant dispatch. Assert actual submit/effect counts and coordinator state, not only local disposition.
5. Preserve all37 focused methods and current relevant404 baseline; compute actual new counts after implementation. A minimal deterministic gate seam may be considered if needed, without a new scheduler or arbitrary external work under locks.
6. Exact implementation-head full Android unit/compile CI and separate artifact/overall status, then docs-only provenance/handoff. No production integration, SDK/provider/device, readiness/permit, quota or version changes.

Three-site production legacy integration PLACEMENT / EVIDENCE AUDIT ONLY remains deferred. It is not selected as a second next task. Future placement still must enforce the ownership/return/effect contracts above once the smaller defect is repaired and independently audited.

## 12. Documentation boundary

D149 changes only this audit, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Historical D148 provenance remains unchanged; its general delayed-path claim is qualified by §2/§8 here. No ASRA_DECISIONS change: this is an implementation defect and clarification of already-selected bounded contracts, not a reusable product-policy change.

MASTER/PHASE PLAN v1.5, COST_LEDGER, LEARNING_DATA_FLYWHEEL, DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged. VersionName0.5.21/versionCode50; planning_dispatch=false; Fuel OFF; G6-ACTIVE/G6-EXEC OPEN. No source/test changes or executions. Commit and verified final remote-main SHA are reported in the closeout response.
