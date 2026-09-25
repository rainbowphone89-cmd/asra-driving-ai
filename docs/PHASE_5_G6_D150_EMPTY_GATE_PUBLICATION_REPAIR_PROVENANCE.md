# D-150 — Empty-gate normal-return first-entry preservation repair provenance

Date: 2026-09-25. Narrow dormant SDK-free adapter repair. Starting remote main `4cf265ceb444579891c89f97e0a3d705c83e14c8` matched by direct read before modification.

## Verdict and implementation

D149 identified a progress defect: external dispatch returned normally with no staged entry; the gate transitioned to RETURNED_NORMALLY but remained mapped until a later finally block. The first delayed same-adapter child entry during that gap saw RETURNED_NORMALLY+entry=null as REJECTED. No continuation was executed/staged, leaving the coordinator child unclaimed indefinitely.

**D150 repairs this source schedule under the inherited same-adapter, exact-lineage ownership contract.** At exact implementation SHA `9225d3c02d6a01f0c9f1b2b943f57a1eaa6c7d43`, `dispatchChild` publishes RETURNED_NORMALLY and, when entry is null, removes that exact empty gate **inside the same dispatchLock critical section**. There is no returned-empty mapped state visible to `stageEntry`. A first entry racing before this decision stages once; after this decision it sees no gate and runs through the ordinary claim path. An already-selected returned gate remains mapped through selected continuation drain and rejects duplicates. Finally removes the gate only if the mapping still holds that exact object. No child coordinator token is retired by gate removal.

| Ordering / linearization | Exact outcome |
|---|---|
| Entry wins DISPATCHING gate lock | First closure captured, returns non-authoritative staged null/false; outer normal return keeps selected gate and drains once outside lock |
| Return wins with empty gate | Normal-return state and empty-gate removal occur in one lock; first later entry sees no gate and may claim live child normally |
| Returned selected gate | Remains mapped; other same-child entries reject until selected continuation has claimed/run; one execution |
| Removal wins before delayed entry | Entry sees UNGUARDED and coordinator claim arbitrates against duplicates |
| External dispatch throws before normal return | THREW path retains live exact child and marks uncertainty; staged closure never runs; no return probe called |
| Return wins and close follows | Old registered child may proceed with truthful close semantics: factory commit refuses before invocation and retires no-submit step, or pre-close commitment remains tracked |
| C1 success creates C2 | C2 gets independent gate; source identity and one-shot arbitration preserved |

The isolated test observation seam `installIsolatedReturnProbeForTest` accepts a fake callback only when the coordinator is **not** `dormantProduction()`. Default is null; production cannot install the probe on its process singleton. It observes the already-completed return decision outside `dispatchLock`, before any selected work drains. It does not grant production authority, submit work, modify a coordinator token, or schedule product callbacks. Tests use latches inside the isolated probe to hold the exact publication boundary. An empty gate is already released when that probe runs, which is the atomic ownership handoff being tested.

No new scheduler, generic queue, coordinator state/API, root-global poison, typed STARTED/STAGED/REJECTED disposition, cross-adapter redesign, waits/spins/joins in production path or lock across submit/dispatch/handler. A staged factory/async null or worker false remains non-authoritative. Same-adapter requirement remains the accepted bounded placement precondition. Direct coordinator consumption and a second adapter bypass remain outside that closed ownership contract.

## Stage A changed files and deterministic evidence

Implementation changed **only**:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt`

**Five** new actual focused @Test methods:
1. `returnedEmptyGatePreservesFirstDelayedFactoryAndRejectsDuplicate`: external dispatch returns with no staged work; isolated publication probe holds before outer call completion. First same-instance factory entry submits and handles ERROR_ONLY exactly once; second is inert; uncertainty0, root finish/reservation succeeds.
2. `returnedEmptyGatePreservesFirstDelayedAsyncChild`: same return-wins handoff for supported G4_BASELINE_ROUTE; actual submit/reducer/handler counters each1; no stranded step and reservation succeeds.
3. `alreadySelectedReturnedGateStillRejectsAnotherEntry`: entry wins before return and stages; selected return probe holds before drain, duplicate factory attempt rejects; original staged submission/effect execute exactly once after release.
4. `returnedEmptyGateHandoffAndCloseHaveBothTruthfulOrders`: two controlled close orders at returned-empty handoff; close-first yields zero factory invocation and truthful no-submit cleanup, entry-first yields one tracked call and valid later callback; both can finish/reserve only after obligations resolve.
5. `returnedEmptyFirstChildCanDispatchIndependentNestedDescendant`: returned-empty first factory SUCCESS runs once, transfers baseline route C2; C2 synchronous nested entry stages under its own gate and runs once after normal C2 dispatch return; no cross-gate corruption; root/reserve succeeds.

Old **37** focused methods remain unchanged, including D147 throw cases, stage wins, immediate dispatch throw, delayed work after full removal, queued/worker/return races and ordinary guidance SUCCESS. Previous relevant baseline **404** = focused37+other367. Current focused **42** = old37+new5; current combined relevant **409**. Fresh Android source annotation inventory **454** `@Test`, excluding unrelated FuelInputEvidence9+FuelReachability36=45 yields **409**. Annotation inventory plus aggregate unit PASS is not a testcase-by-testcase CI transcript.

Regression boundaries:
- Factory callback then submit throw, async callback then submit throw, queued action execute then enqueue throw and worker body then start throw still remain sticky uncertain.
- External dispatch throw before normal return still marks live child uncertain and suppresses staged continuation; normal selected-return duplicate still rejects.
- Late response duplicate ingress remains inert; direct adapter.retireUnsubmitted while any gate owns child remains false.
- Same-instance mediates each active gated child; no SDK terminality, network/server idle, production placement or app-wide once enforcement follows from offline tests.
- The isolated probe may run test code only in a test coordinator. It is not a production control or new readiness/permit.

## Exact implementation-head CI

[Run 36106946185](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36106946185), [job 107981531972](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36106946185/job/107981531972) ran on implementation `9225d3c02d6a01f0c9f1b2b943f57a1eaa6c7d43`:
- Model contracts: **479 tests /479 pass /0 fail**.
- Full Android `:app:testDebugUnitTest`: **PASS**, BUILD SUCCESSFUL.
- Debug build `:app:assembleDebug`: **PASS**, BUILD SUCCESSFUL.
- APK artifact upload: **FAIL — storage quota**.
- Overall workflow: **FAILURE**.
- **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No quota remediation. Stage B docs-only commit does not rerun CI.

## Structural reachability and authorization

Fresh 31-main/24-test Kotlin scan: adapter identifier only its own declaration; product caller **0**. MainActivity/KNApplication/B bridge/gate/readiness adapter refs **0/0/0/0/0**. Production readiness issuer **0**, production B permit issuer **0**. KNSDK makeTripWithStart expressions legacy MainActivity **3** + dormant B bridge **1** = **4**; D150 adds zero. The only source/test delta from D149 main is the two adapter files; D143 coordinator source/API/tests, MainActivity, KNApplication, B surfaces and all prior F1–F5 blobs unchanged. Gate still lacks product wiring, SDK calls or any permit path.

**App-wide once OPEN / NOT ENFORCED.** SDK idle **NOT PROVEN**. Real SDK call authorization **NO**. VersionName `0.5.21`, versionCode `50`; MASTER/PHASE PLAN v1.5; planning_dispatch=false; Fuel OFF; G6-ACTIVE/G6-EXEC **OPEN**. Current S, synthetic S and physical SDK evidence are not next.

## Stage B / next audit

Stage B adds this provenance and updates CURRENT_HANDOFF, TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT only. No source/test edits after implementation head and no CI rerun. Exact final docs/main SHA is reported in final closeout. D149 audit remains historical evidence for the defect.

### NEXT EXACT TASK

**GPT-6 Astra / Medium — post-D-150 empty-gate publication repair DESIGN / EVIDENCE AUDIT ONLY.** Independently decide whether the D149 race is source-closed in both stage-wins and return-wins schedules, duplicate and D147 throw protections remain sound, the same-instance/staged non-authority contract remains acceptable, and any residual adapter defect exists. Only if clean, decide whether three-site production legacy integration PLACEMENT / EVIDENCE AUDIT ONLY is next. No integration/SDK execution/readiness/permit in that audit.
