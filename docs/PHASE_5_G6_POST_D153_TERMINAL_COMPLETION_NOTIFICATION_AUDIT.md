# D-154 — Post-D153 terminal completion and close-refusal cleanup design/evidence audit

Date: 2026-09-25. **AUDIT / DOCUMENTATION ONLY.**

## 1. Verdict and exact scope

**Verdict A — D153 accepted within a dormant, exact registered root/step, same-adapter, capture-only observer and explicit ordinary cleanup placement contract. No concrete residual adapter defect was established in this contract.** This verdict does not approve production placement or SDK invocation.

Direct remote-main guard matched **4f194ca520369b4491f0dec78e7611a4cefadca6** before any mutation. D153 exact source/test head is **794e7848041bdc99c3c630f6d55df1eea3d080fe**. D152 starting main `bcb157a64b7545f9fa2f6f043b830e22a4c231b9` → D153 implementation changes only LegacyTerminalSettlementAdapter.kt and LegacyTerminalSettlementAdapterTest.kt. AppWideFactoryAdmission, MainActivity, KNApplication, B bridge/gate/readiness and all other source/test blobs are unchanged.

Evidence in this audit is current SOURCE, the 15 existing D153 deterministic fake test bodies and existing exact-head CI metadata/logs, plus bounded D152/D151/D150/D145 design history. This audit did not execute test/build/CI or any SDK/provider. The tests are source-annotation inventory plus aggregate Android unit PASS, **not a testcase-by-testcase CI transcript**.

References at D153 implementation head: `S` = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt; `T` = app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt; `C` = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/AppWideFactoryAdmission.kt; `M` = MainActivity.kt; `O` = ActiveGuidanceSnapshot.kt. Line anchors below are from exact implementation head.

## 2. Root identity, ordering and terminal evidence

| Obligation | Exact source finding | Decision |
|---|---|---|
| Terminal type | S10–14 is immutable `TerminalTail(val root: LegacyRoot, val reason: TerminalReason)`; reasons `ZERO_CHILD_SETTLED`, `CLOSE_REFUSED_AFTER_CLEANUP`. No SDK payload, coordinates, Activity, reservation, readiness, B permit or permission Boolean. | Exact root reference, descriptive reason only; no idle/B authority. |
| Initial binding | S17–31 `watchRoot` checks expected initial stage by RootKind and rejects duplicate root/step identity; IdentityHashMap holds `rootObservers`, `stepRoots` and `notifiedRoots` (S34–37). | `beginLegacyRoot → registerInitialStep → watchRoot(exact pair) → work escape` is mandatory. |
| Exact pair | Source checks stage and map duplication, **not the coordinator's private step.owner relation**. | Trusted caller must pass the returned exact pair. Mispaired input can create a wrong tail; outside accepted placement, not falsely claimed source-enforced. Verify in future integration fake tests. |
| Missing/late watch | Without binding, S46 returns without a tail. If a step mapping existed without observer due unsupported internal mutation, S50 could consume one-shot before observer lookup. | Missing/late registration can permanently lose completion. Within the selected pre-escape contract it cannot happen; omission is a placement violation. |
| Operation readiness | S257–287 first response/reducer/handler and lexical normal return; S292–297 also requires queued enqueue return **and** actual execution, with no broken state. | Callback-before-return, return-before-callback, missing callback/action and callback-then-throw cannot release a tail early. |
| Transfer before lineage | S298–306 calls coordinator transfer, requires non-null success, then `settledLineage`, then external child dispatch. | No tail before coordinator parent settlement. |
| Factory CallRecord removal | C120–123 records normal return; C133–142 marks handler completion and invokes `settleIfComplete`; C208–210 removes only once returned, callback claimed, handler finished, non-uncertain. | By S305 the successful zero-child factory call has been removed. |
| Async WorkStep removal | C87–96 registers allowed children then removes claimed parent in the same coordinator lock. | By S305 the successful zero-child async step has been removed. |
| Child transfer | S45–51 removes parent map, maps every child to the **same reference**, and `children.isNotEmpty() || ...` short-circuits one-shot insertion. Mapping occurs before S306 child dispatch. | Child-producing stages emit **zero** tail; their descendants inherit exact root even on synchronous entry. |
| Graph width | C222–230 allowed child set has at most one stage per parent; S320–330/S397–412 returns at most one. No parallel sibling in the fixed graph. | Final zero-child tail cannot omit another supported same-root sibling. Direct coordinator mutation is outside accepted ownership. |
| One-shot tail | S45–56 removes terminal step map and consumes `notifiedRoots.put(root,true)` before creating/delivering tail. Observer invocation follows lock exit. | At most once per root; late/reentrant responses cannot re-emit. |
| Explicit root finish | S has no `finishRoot` invocation. C176–179 rejects root finish while its steps/calls remain; C185–190 rejects reservation while **any** root/step/call/uncertainty remains. | Successful captured tail permits the trusted owner to *attempt* `finishRoot(exact root)` later; it does not prove global quiescence. |

The G4 chain is search → factory #1 → baseline route → factory #2 → final diagnostic; the ordinary chain is worker/factory → route → guidance effect. Each intermediate SUCCESS creates one child of the same coordinator root; an ordinary route ERROR_ONLY also creates its cleanup effect child. Final diagnostic/effect SUCCESS and other supported zero-child outcomes settle a terminal branch. Every final descendant tail refers to the root originally bound at the initial step; no new root identity is minted.

If an unsupported external participant inserted additional same-root work, `finishRoot` would still reject while obligations remain. The tail is evidence for the adapter-owned fixed lineage, never an authorization to assume process-wide quiescence.

## 3. Observer, retention and lock boundary

`settledLineage` selects and marks the one-shot result under `lineageLock`; S55–59 invokes/catches the observer after releasing that lock. `Operation.finishIfReady` has exited its operation-lock block before S305; `dispatchChild` and the coordinator's transfer return before observer invocation. The cleanup path likewise exits its cleanup lock and `finishStep` lock before delivery. The observer runs synchronously, with none of those internal locks held.

The accepted observer is **capture-only terminal accounting**: capture the immutable tail for a separate root-tail owner, return normally, and do not call `finishRoot`, mutate another root, admit new work, schedule work or invoke an SDK/provider inside the observer. Reentrant old-ingress check in T demonstrates source inertness; it is not permission for arbitrary observer side effects.

Observer throw *before capture* is caught; the parent has already settled and the one-shot is consumed, so there is no retry. The exact coordinator root remains live and blocks reservation, potentially forever. This permanent blocking is the deliberately selected fail-closed behavior, not a liveness defect in the bounded contract. **Counterexample outside the contract:** if an observer calls `finishRoot(root)` inline and *then* throws, the root is already gone; no adapter code can undo that. Therefore the statement “observer failure leaves root blocking” is valid **only under capture-only behavior**. T's failure fake throws before capture/any root mutation; it does not prove safety for a side-effecting observer.

After terminal settlement `stepRoots` removes the parent. `rootObservers` and `notifiedRoots` retain root identity until the per-root adapter itself becomes unreachable. D152 selected one adapter per root with captured root context, not a process global adapter registry; there is no currently reachable product adapter or demonstrated process-lifetime leak. Future host/root owner must release its context after safe finish; uncertain paths may remain deliberately live. This remains lifecycle evidence, not a new active adapter defect.

## 4. Refused factory entry and exact cleanup barriers

Valid path: S348–375 claims a registered step, C100–110 declines `commitLegacyEntry` when exclusion is CLOSING, and no CallRecord or SDK `submit` is created. The exact claimed WorkStep remains in C until `RefusedFactoryCleanup` settles. S335–366 and S441–474 carry the predeclared `onNoInvocationCleanup` through both factory and ordinary worker entry; public null/false cannot classify refusal.

S104–109 calls the cleanup handler, marks `handlerReturned` only on normal return, then checks readiness. S68–88 `CleanupQueue` claims one physical delivery; S119–125 requires handler returned plus, if queue used, **queuedReturned and queuedExecuted**. Only then S126–131 invokes `finishStep(step, emptyList())`, followed by the close-refusal tail. C87–96 removes the step in the coordinator lock before tail selection. No SDK invocation occurs.

| Schedule | Source result |
|---|---|
| Immediate G4 no-op or bounded cleanup | Handler returns; still claimed through cleanup; step removed and exact G4 tail published. |
| Ordinary queue action delayed/missing | Enqueue return alone is insufficient: step remains live, tail0, root finish/reservation blocked. |
| Synchronous action before enqueue return | `queuedExecuted=true`, but `queuedReturned=false` and/or handler not returned, so no early removal. |
| Action executes then enqueue throws | `queuedReturned` stays false, `broken` true, exact step marked uncertain, tail0. |
| Cleanup handler, enqueue or action throws | `broken` and coordinator step uncertainty; no removal/tail. |
| Repeated physical queued delivery | `queuedClaimed` admits action once; no repeated effect/tail. |
| Staged child factory, then exclusion before gate returns | Public call initially null; S154–187 drains the selected continuation after dispatch normal return. S348–375 then claims the exact child, refuses commit, runs its predeclared cleanup, and S126–131 settles it before tail. **Source-closed ordering; no dedicated D153 fake for this combined schedule.** |
| Unexpected `finishStep` null | S127–129 attempts to mark the exact step uncertain; under exclusive valid ownership C87–96 accepts the claimed non-uncertain step. External direct removal/mutation is outside the contract. No success tail is delivered. |

**Default no-op cleanup exists** on `factory` and `ordinaryWorker` (S341/S448). It is truthful for a G4 branch with no pending launch requiring cleanup. For ordinary future integration, M3150–3168 begins/mutates pending launch before the Thread/body M3170–3288; a later close refusal must explicitly pass a cleanup hook to clear the *same* pending launch before a tail. O1727–1735 `failPendingLaunch` invalidates live authority before checking generation, so a future host guard and exact observation owner check still matter. **Omitting ordinary cleanup would produce a false finished tail for application state; this is a prohibited future placement, not a current adapter defect under the trusted mandatory explicit-hook contract.** Later integration must demonstrate the hook by fake tests. The API does not enforce this at compile time; this limitation is recorded, not hidden.

Worker start/body-then-start throw still marks its exact step uncertain (S476–490); successful no-invocation cleanup is not invoked to erase that uncertainty. The fixed normal/cleanup graphs cannot produce a later callback that safely settles an uncertain child: coordinator `claimStep`/`finishStep` rejects uncertain, and an already claimed rejected ingress does not create a tail.

## 5. D147/D150 and uncertainty race check

The D153 diff adds root lineage and cleanup while preserving S154–192's dispatch gate algorithm. If the child enters first, its entry stages once; if normal return wins, it atomically removes the empty gate so later first entry is unguarded. Selected duplicate remains rejected. External dispatch throw marks the exact already-created child uncertain (S167–173); parent had nonempty children so its notification marker was not consumed. The child's root mapping remains for blocked bookkeeping, not for a later successful tail.

S241–250 prevents a pre-finalization submission/handler/action/queue failure from satisfying readiness; S292–306 transfers only after all normal-return and completion barriers. A terminal zero-child observer may run only after finalization has established all these facts. Rejected late duplicate ingress is inert. No concrete schedule within the accepted exclusive root/step/observer contract permits uncertainty to be recorded for the same operation after a successful tail; ambiguous already-escaped SDK effects remain outside the fake's proof. D147 and D150 bounded protections are **preserved**.

No current test directly exercises *staged close refusal* as one combined schedule, or an intentionally mispaired `watchRoot`, or a malicious observer calling `finishRoot`. The former is source-proven by composing covered gate and cleanup order; the latter two violate the selected placement preconditions. These are explicit evidence limits, not invented passing test cases.


## 6. All 15 D153 fake tests, independently read

Every row identifies actual fake stimulus and meaningful assertions. CI reports the Android unit step as a whole; it does not separately transcribe these methods.

| T test | Actual stimulus and asserted evidence | Practical limit |
|---|---|---|
| 43 `terminalFactoryWaitsForLexicalReturnAndCarriesExactRoot` | First-factory ERROR_ONLY callback inside submit: tail0, live CallRecord1; after normal submit tail1 exact root/reason, call0/root1; duplicate and late ingress false; owner finishRoot succeeds. | Isolated fake, not SDK callback contract. |
| 44 `terminalFactoryReturnBeforeCallbackAndMissingCallbackBlock` | Submit returns without response: tail0/finishRoot false; later ERROR_ONLY produces one exact tail and root finish. | Does not time out a permanently missing response. |
| 45 `terminalAsyncSynchronousAndDelayedQueueRequireAllBarriers` | Both synchronous and held queue action: tail0 before enqueue/handler return or while held; after all barriers effect1/tail1/exact root; duplicate delivery effect1. | Fake queue scheduling, not Android host execution. |
| 46 `terminalQueueActionThenEnqueueThrowAndMissingActionStayBlocking` | Action then enqueue throw → uncertain1/tail0; no action delivery → live step1/tail0; reservation rejected. | Deliberate fake throw/drop. |
| 47 `terminalMalformedReducerHandlerAndSubmitThrowNeverNotify` | MALFORMED_NULL, CONTRADICTORY, reducer throw, handler throw, callback-then-submit-throw and submit-before-callback throw: tail0/uncertain1/reservation blocked. | Classification supplied by fake reducer; no SDK payload parser evidence. |
| 48 `childProducingChainNotifiesOnlyOriginalRootAtFinalDescendant` | Search, first factory, baseline and second factory SUCCESS each tail0; final diagnostic SUCCESS tail1 exact original root/reason; finishRoot succeeds. | One current fixed G4 chain, no future fan-out. |
| 49 `stagedDescendantNullReturnStillLeadsToOneExactTerminalSignal` | Factory called inside parent dispatch returns null/stages without invocation; after return actual call1 and tail1 exact root. | Does not combine staging and CLOSING in this method. |
| 50 `dispatchThrowLeavesExactChildUncertainWithoutTerminalSignal` | Search SUCCESS child dispatch throws: uncertain1/tail0/reservation blocked. | Exact child only; no SDK dispatch. |
| 51 `closeRefusedG4FactoriesHaveNoInvocationAndTrackBothTails` | For first/second factory close: submission0, explicit cleanup1, tail1 exact G4 root/close reason, finishRoot/reservation succeeds; ignores public null. | No pending ordinary state. |
| 52 `closeRefusedOrdinaryDelayedCleanupHoldsStepUntilActionAndQueueReturn` | Ordinary worker closed before commit; factory0; pending cleanup0/step1/tail0/finishRoot false until held action delivered, then cleanup1/step0/tail1/finishRoot and reservation succeed. | Counter models pending state; no Activity/observation integration. |
| 53 `closeRefusedMissingCleanupDeliveryNeverSettles` | Ordinary cleanup queue never invokes action: step1/tail0/finishRoot false/reservation blocked. | No timeout or delivery guarantee. |
| 54 `closeRefusedCleanupHandlerQueueOrActionThrowMarksExactStepUncertain` | Handler/enqueue/action/action-then-enqueue throws: each exact step1/uncertain1/tail0/finishRoot false/reservation blocked. | Fake throws; not a rollback claim. |
| 55 `observerThrowRetainsRootAfterSettledParentWithoutRetry` | Observer attempts1 then throws **before capture**; steps0/roots1/tail list empty/reservation blocked; duplicate ingress cannot redeliver; uncertainty0. | Does not admit observer side effects then throw. |
| 56 `observerReentryAndCrossRootRemainIndependent` | Observer reenters old ingress (false); R1 tail only, R2 finish false; after R1 finish reservation blocked by R2; R2 own tail/finish permits reservation. | Only correct registered pairs and capture-only observer behavior. |
| 57 `ordinaryWorkerStartThrowCannotIssueTerminalTail` | Start throw before/after body entry: tail0/uncertain1/reservation blocked; fake factory and cleanup must not run. | Does not prove real Thread or SDK rollback. |

Count: old focused42 + new15 = focused57. Fresh 24-file Kotlin source annotation scan: Android `@Test` **469**. Existing unrelated Fuel45 (FuelInputEvidenceTest9 + FuelReachabilityTest36), leaving **424 relevant**; D153 preserved prior relevant409 and added15. FuelStationEvidenceAdmissionTest's24 methods remain in the existing relevant inventory. No tests were rerun in D154.

## 7. CI truth and fresh product reachability

Exact D153 implementation-head run **36114333892**, job **108004750574**, head **794e7848041bdc99c3c630f6d55df1eea3d080fe**: model interpreter **479/479 PASS, 0 FAIL**; Android full unit **PASS**; debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**. Checked existing step metadata and logs; no new run.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Fresh scan of all31 Android main Kotlin files finds LegacyTerminalSettlementAdapter declared only in its own dormant source, with **product caller0**, MainActivity integration0, KNApplication integration0. B bridge/gate/readiness retain no MainActivity/KNApplication product refs or production readiness/permit issuer: issuer0/0. Factory invocations remain M725, M761, M3171 and dormant B bridge121 = **legacy3 + B1 = total4**. Other `makeTripWithStart` tokens in M error return labels are not invocations. App-wide once **OPEN / NOT ENFORCED**; KNTrip lifetime **NOT PROVEN**; host recreation safety **NOT PROVEN**; SDK idle **NOT PROVEN**; real-call authorization **NO**. VersionName0.5.21/code50; MASTER/PHASE v1.5; G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF. Current/synthetic S and physical SDK are not next.

## 8. Decision table and next prerequisite

| Requested decision | Verdict / bounded evidence |
|---|---|
| Concrete D153 residual adapter defect? | **NO** within exact-pair/same-adapter/capture-only/explicit-ordinary-cleanup contract. |
| Tail only after coordinator parent removal? | YES, S298–305/C87–96/C133–142/C208–210. |
| Exact root reference? | YES, S11–14/S35–51. No copied ID. |
| Child-producing path tail? | **NO**, short-circuit S50; children mapped before dispatch. |
| Final descendant exact root tail? | YES, fixed graph/source and T48. |
| Tail one-shot? | YES, marker before observer and first-ingress/queue claims; T43/45/55/56. |
| Observer outside locks? | YES for adapter/lineage/dispatch/coordinator locks. |
| Observer throw retries? | NO. |
| Observer throw leaves root blocking? | YES **under capture-only observer**; inline finishRoot-then-throw is excluded. |
| Capture-only observer acceptable? | YES as mandatory trusted placement contract; no new work/root mutation inside observer. |
| watchRoot exact pair enforced by source? | NO, only stage and duplicate identity enforced. |
| watchRoot exact-pair precondition acceptable? | YES, D152's helper owns both returned exact tokens; future integration must test. |
| watchRoot must precede escape? | YES; late/missing can lose tail permanently: YES. Within admitted contract? NO. |
| Close-refused step live through cleanup? | YES, C step remains claimed until S126. |
| Cleanup waits queue return and execution? | YES, S119–125. |
| Missing cleanup delivery blocks? | YES; live step/root. |
| Cleanup throw uncertainty? | YES, exact step; no tail. |
| Action-then-enqueue-throw fail closed? | YES. |
| Close-refused SDK invocation count? | 0 (S368–383, T51/52). |
| Default no-op cleanup exists? | YES (S341/S448). |
| Explicit ordinary cleanup required later? | YES, mandatory after beginLaunch; omission would be wrong placement. |
| Default no-op itself current concrete defect? | NO in accepted bounded API; G4 no-op can be truthful and product ordinary caller0. |
| Staged close-refusal terminal sound? | YES by source composition; **combined fake not present**. |
| D147 throw protection preserved? | YES, child uncertain, parent tail0. |
| D150 empty-gate protection preserved? | YES, dispatch gate logic unchanged; old tests aggregate PASS. |
| Coordinator / MainActivity changed? | NO / NO. |
| Adapter SDK-free? | YES, no android.*, kakaomobility.* or SDK object in changed adapter. |
| Product caller / MainActivity integration / KNApplication refs? | 0 / 0 / 0. |
| B bridge/gate/readiness product refs? | 0. |
| Readiness issuer / B permit issuer? | 0 / 0. |
| Factory legacy / B / total? | 3 / 1 / 4. |
| App-wide once enforced? | NO. |
| KNTrip lifetime / host recreation / SDK idle proven? | NO / NO / NO. |
| Real-call authorization? | NO. |
| New smaller D153 blocker? | NO. D152's unresolved prerequisites remain. |

**Choose one next task: GPT-6 Astra / Medium — KNTRIP / SDK PAYLOAD LIFETIME STATIC CONTRACT / EVIDENCE AUDIT ONLY.** It is earlier than host-generation implementation because successful first factory must pass its real KNTrip into `routeWithPriority` after the adapter's lexical return barrier; scalar copying cannot replace the SDK receiver. A static audit can determine exact pinned callback/return ordering and permitted object ownership independently of Activity recreation. Host generation/lifecycle remains a separate later prerequisite for queued UI and original observation owner; renewed three-site placement is premature until evidence closes its earliest payload question. No SDK/provider execution or implementation is authorized by this selection.

Minimum next evidence: pinned SDK artifact/version/hash and bytecode/callback scheduling limits already recorded in D125/D145; official KNSDK/KNTrip/KNPOI documented receiver and callback semantics; exact G4 first/via and ordinary trip retention across return, subsequent route, queued UI/guidance and duplicate/throw boundaries; narrow distinguishable SDK lifetime guarantees versus assumptions. If official/static evidence remains insufficient, report the gap and smallest next action without inventing a real SDK call authorization.

D154 changed docs: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. ASRA_DECISIONS unchanged: the accepted status is bounded to this dormant adapter and does not establish a new product policy. MASTER/PHASE, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged.

### NEXT EXACT TASK — one only

**GPT-6 Astra / Medium — KNTRIP / SDK PAYLOAD LIFETIME STATIC CONTRACT / EVIDENCE AUDIT ONLY.**

D154 stops after documentation commit and remote-main verification. No source/test edits, rerun, product wiring, SDK/provider/device, readiness/permit, current/synthetic S, Fuel, quota or version/model/product changes.
