# D-148 — Dormant child dispatch-return settlement repair provenance

Date: 2026-09-25. Implemented narrow SDK-free adapter source/tests only. Starting main `7df2fdc57b7a80b650aad791ccd0930c2b00e33a` directly matched before writes.

## Verdict and exact implementation

D147 counterexample: after transfer registered child C1 and removed its parent, dispatch(C1) could synchronously settle/remove C1 and then throw. The old catch marked uncertainty on an absent token (false), so root finish/reservation could succeed. The D148 source repair at implementation SHA `373f0f574a715f825cebcde383b49ce16c3c7a1f` retains **the exact still-live child WorkStep as dispatch's lexical-return obligation** until external dispatch returns normally or throws.

The adapter has a local identity-keyed DispatchGate per transferred WorkStep, with monotonic DISPATCHING → RETURNED_NORMALLY/THREW. The gate is registered before external dispatch; no coordinator/adapter lock is held across dispatch. Under the same exact adapter instance/lineage, reentrant factory, async-step and ordinary-worker entry on C1 is staged once while DISPATCHING. Duplicate entry is inert. The staged entry has not claimed, committed or submitted the child; direct adapter retireUnsubmitted on a gated child is denied. On dispatch throw the exact child is still live and markUncertain(child) succeeds before the gate is cleared. The staged closure is discarded. On normal return it executes exactly once outside locks, then the gate clears; a child without synchronous entry remains independently live for later work.

For C1 SUCCESS → C2 followed by outer dispatch throw, this design **prevents C1 submission and transfer before the enclosing dispatch returns**. Thus the attempted C2 cannot exist when the outer dispatch throws and C1 remains an exact uncertainty target. It is not a test of a pre-existing C2 that becomes uncertain after C1 removal; the sequence is made unreachable by construction. For normal synchronous dispatch, C1 can then settle/transfer C2, nested dispatch receives the same barrier, and all ordinary child/final-diagnostic work can finish normally.

The nullable factory/async method result for a staged call is null until the deferred entry executes. A caller cannot use that immediate result as evidence of close/refusal or completion. There is no production caller; the successor audit must review this API contract before placement. This implementation's closed ownership assumes the same adapter instance mediates the exact child. A different adapter instance or direct coordinator mutation of a guarded child bypasses this adapter-local gate and is outside the proved contract.

No coordinator source/API change, no root-global poison, descendant search, inspect-count authority, wait/spin/join, always-uncertain successful dispatch, broad finalizing rewrite or commit-null classification repair. Existing coordinator acceptance is unchanged.

## Stage A source/test delta

Only these implementation files changed:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt`

Eight actual new focused @Test methods:
1. synchronousSettledChildThenOuterDispatchThrowKeepsExactChildUncertain: staged factory entry, outer throw, exact step uncertain, no invocation/reducer replay/root finish/reservation.
2. synchronousChildTransferOnwardThenOuterThrowCannotConsumeUncertaintyTarget: would-be SUCCESS/C2 is held until return; throw leaves C1 uncertain and no descendant dispatch.
3. normalSynchronousFactoryChildDispatchDrainsOnceAndFinalDiagnosticSettles: first factory, baseline, second factory and final diagnostic complete once, root closes/reserves.
4. normalDispatchReturnLeavesDelayedChildCallbackIndependentlyOutstanding: deferred response keeps CallRecord blocking across close, later ERROR_ONLY finishes once.
5. throwBeforeChildEntryMarksAlreadyRegisteredExactStepUncertain: exact child uncertain and root/reservation blocked.
6. closeWhileDispatchingPreservesBothReturnAndThrowObligations: synchronized interleavings with a second thread closing; normal factory close-refusal retires only never-submitted child, throw makes the still-live child uncertain, zero factory invocations.
7. reentrantDuplicateChildEntryStagesOnlyOneContinuation: three same-child attempts, exactly one submit/effect, normal reservation.
8. ordinaryGuidanceEffectSuccessWithQueuedActionCompletesNormally: successful exact guidance-effect response and synchronous queued action/normal returns; zero remaining steps/uncertainty, root finish and reservation. App settlement only, no observed active A/readiness.

All old 29 focused tests remain, so focused total **37**. Preserved other relevant baseline **367**; preserved relevant total before D148 **396**; combined current relevant **404** (37+367). Fresh all-main/all-test Kotlin annotation inventory: Android @Test **449**, excluded unrelated FuelInputEvidence9 + FuelReachability36 =45; relevant 449−45=**404**. The annotation inventory is a source count, not a fabricated Gradle test transcript.

## Exact implementation-head CI

[Run 36102510314](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36102510314), [job 107967850448](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36102510314/job/107967850448) on **`373f0f574a715f825cebcde383b49ce16c3c7a1f`**:
- Model contracts: **479 tests /479 pass /0 fail**.
- Android `:app:testDebugUnitTest` entire suite: **PASS**, BUILD SUCCESSFUL.
- Debug APK assemble: **PASS**, BUILD SUCCESSFUL.
- Artifact upload: **FAIL — storage quota** ("Artifact storage quota has been hit").
- Overall workflow: **FAILURE**.
- **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No rerun after docs. Artifact quota unchanged. Tests execute isolated fake callbacks, no real SDK/provider/device. The next design/evidence audit must independently assess source closure, staged nullable return meaning, reentrant/close races and test coverage. CI success on unit/build alone is not SDK terminality.

## Structural preservation and status

All 31 Android production Kotlin files scanned: adapter identifier occurs only at its declaration; adapter product callers **0**, MainActivity/KNApplication/B bridge/gate/readiness adapter references **0/0/0/0/0**. No production readiness or B permit issuer (**0/0**); gate production singleton remains unavailable and readiness issuer is test-only. Factory makeTripWithStart legacy MainActivity **3** + dormant B bridge **1** = **4**; D148 adds zero. Non-adapter source files, including D143 coordinator, MainActivity, KNApplication and B surfaces, retain exact starting tree blobs. F1–F5 bounded scopes unchanged.

**App-wide once OPEN / NOT ENFORCED**; SDK idle **NOT PROVEN**; real-call authorization **NO**. VersionName `0.5.21`, versionCode `50`; MASTER and PHASE PLAN v1.5; G6-ACTIVE **OPEN**, G6-EXEC **OPEN**, planning_dispatch=false; Fuel **OFF**. Current S, synthetic S and physical SDK evidence are not next.

## Stage B and stop

Stage B changes only this provenance, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. No source/test edits after implementation SHA and no CI rerun for docs. Historical D147 audit remains intact; D148 supplies the selected repair and bounded new evidence.

### NEXT EXACT TASK

**GPT-6 Astra / Medium — post-D-148 dispatch-return settlement repair DESIGN / EVIDENCE AUDIT ONLY.** Determine whether D147 counterexample is source-closed, staged C1/C2 throw and normal/delayed dispatch are safe, guidance SUCCESS evidence suffices, and any further admitted adapter defect remains. If clean, decide whether three-site integration **PLACEMENT / EVIDENCE AUDIT ONLY** is the next prerequisite. No integration, SDK execution or readiness/permit in this successor audit.
