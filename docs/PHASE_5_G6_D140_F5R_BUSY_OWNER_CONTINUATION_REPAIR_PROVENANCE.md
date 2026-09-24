# D-140 — F5-R admitted callback / busy-owner continuation repair provenance

Date: 2026-09-24. Repository: `rainbowphone89-cmd/asra-driving-ai`. Guarded starting main `5d70003edd253729b81123ef5c793a41a9316d23`. Final implementation/test head [`34f3a0855563419915e703c6fdc952f90c86a441`](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/34f3a0855563419915e703c6fdc952f90c86a441); intermediate implementation `8460db83891332062dfeb14d8510d094f1c11804`. This documentation-only closeout does not alter source/tests or rerun CI.

## Scope and exact counterexample

D-139 found that an early timeout can reconcile before callback facts exist, then a late clock or timeout rearm scheduling seam can invoke the saved callback. Once `scheduleDrain` returns true, the queued delivery admits `SCHEDULED(false) → SCHEDULED(true)` while `realOperationTurn` remains active. The old generic owner drain returned `OPERATION_IN_FLIGHT` without preserving the already-claimed notification. The next timer at the strict deadline could fail despite a valid predeadline callback. This is a bounded injected scheduler source trace, not observed production SDK/Handler execution.

D-140 repairs only dormant real B-only owner mechanics. `BOnlyRealDrainDelivery` routes ADMITTED to a separate exact owner entry, passing its existing handoff and handle; EARLY_FAILED still uses the historical generic drain. The owner validates current operation, exact token/handle, exact handoff and lineage before setting `BRealOperation.callbackDrainDeferred` when the same operation owns the active turn. Ordinary/manual busy drain does not set this marker. The marker stores no SDK data and is **not authority**: positive completion remains the existing exact SCHEDULED facts identity → COMPLETED CAS after ownership, readiness and strict clock checks.

Start after its deferred timeout tail, direct timeout drain after its timeout helper, and ordinary drain after each relevant final external seam consume the marker before giving up owner responsibility. The marker is cleared before one bounded callback reconciliation. A timeout reentered during that final reconciliation cannot cause recursive timeout/callback ping-pong; if still pending it fails closed. Completion, failure and retirement clear the marker; replacement cannot inherit it. An admitted notice stays claimed; there is no second post, second callback, manual rescue or deadline extension. A rearm false/Exception still fails `TIMEOUT_REARM_FAILED` before callback continuation can rescue it. A callback followed by invocation throw still fails `INVOCATION_EXCEPTION`.

## Exact source and regression evidence

Implementation changed only:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt`
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/BOnlyRealFactoryBridge.kt`

Test changed only `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/BOnlyTimeoutDeadlineCleanupTest.kt`. Seven actual new `@Test` methods cover direct rearm admitted delivery without manual drain, late clock, start deferred-timeout tail, ordinary drain deferred-timeout tail, rearm rejection/Exception, readiness loss/retirement/replacement, and strict deadline -1/= /+1. Assertions also cover duplicate delivery/callback, no second invocation, consumed gate and original deadline. Existing F1 early/false/Exception, F2 owner-lineage, F3 timeout and F4 narrow capture tests remain in the aggregate suite. Relevant inventory: **333 preserved +7 new =340 relevant/0 FAIL**; Android total385 `@Test` annotations, excluding unrelated Fuel9+36. Aggregate CI task success establishes suite pass, without claiming case-by-case CI transcript.

First intermediate [run36028057713](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36028057713)/job107729522082: model PASS; Android 385 tests, one new deadline test failed because its assertion retrieved an already retired current operation; build/upload skipped; overall FAILURE. Follow-up `34f3a0855563419915e703c6fdc952f90c86a441` changes that test only to retain the old operation for the terminal-state assertion. Final exact-head [run36028482022](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36028482022)/job107730950860:

| Step | Outcome |
|---|---|
| Model interpreter contracts | 479 pass / 0 fail |
| Android unit | PASS; 385 tests completed, 0 failed; BUILD SUCCESSFUL |
| Debug APK build | PASS; BUILD SUCCESSFUL |
| Artifact upload | FAIL — GitHub artifact storage quota |
| Overall workflow | **FAILURE** |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** No quota remediation or docs-only CI rerun. No real SDK, APK/device or provider invocation.

## Preserved gates and remaining decision

F1 stays closed in its established atomic scheduling/completion scope; F2 stays closed in exact-owner and installed-terminalization scope; F3 stays closed in bounded scheduler/owner progress and original strict deadline scope; F4 stays closed in intended direct callback-capture scope. D-140 addresses F5-R in source and deterministic offline tests, subject to independent post-D-140 design/evidence audit for whole-F5 closure and potential residual defects.

Ingress still captures exactly handoff/comparator/handle/timing; delivery exactly handoff/handle. The owner-local Boolean retains no raw candidate/error, KNTrip, KNError, graph, A, parent or profile in the SDK-facing wrapper. It does not grant authority. Product/runtime B-only caller0, production readiness issuer0, production permit issuer0, MainActivity/KNApplication wiring0/0. Factory expressions: new B-only1 + historical MainActivity3 = total4. App-wide once OPEN / NOT ENFORCED. No gate refund, second invocation, runtime wiring, readiness/permit, legacy exclusion or SDK execution. Version0.5.21/code50, G6-ACTIVE OPEN and G6-EXEC OPEN; planning_dispatch=false; Fuel OFF.

### NEXT EXACT TASK

**GPT-6 Astra / Medium — post-D-140 F5-R admitted-delivery / busy-owner continuation design/evidence audit only.** Decide whether F5 is fully closed, whether D-140 has a concrete defect, whether F1/F2/F3/F4 remain preserved, and whether bridge mechanics are closed enough to design app-wide legacy-factory exclusion/quiescence. Do not begin runtime preparation automatically.
