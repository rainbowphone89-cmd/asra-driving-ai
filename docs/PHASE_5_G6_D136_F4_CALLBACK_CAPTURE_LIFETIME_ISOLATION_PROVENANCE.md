# Phase 5 G6 — D-136 F4 callback capture / lifetime isolation provenance

Date: 2026-09-24. Guarded authoritative remote main `ac1d6002e90ff41df4009644bcfd79ba900fc7d8` before any modification. This is one narrow repair to the dormant real B-only bridge, with offline evidence. Implementation commits: `d48523c9cc4b25d08c8aeea07041e10483d76267` (source plus four focused tests), then `7f9a373f47410488d2e789b605184040cb3e5eba` (two additional replacement/scheduler tests). The final implementation SHA is `7f9a373f47410488d2e789b605184040cb3e5eba`. No runtime activation or call authorization.

## Verdict and exact implementation CI

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.** Exact final implementation-head [run36013378438](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36013378438), job107679518512, checked out `7f9a373f47410488d2e789b605184040cb3e5eba`: model interpreter contracts PASS (479/0), Android `:app:testDebugUnitTest` PASS (BUILD SUCCESSFUL in 1m20s), debug compile/assemble PASS (BUILD SUCCESSFUL in 24s), upload-artifact FAIL (“Artifact storage quota has been hit”), overall workflow **FAILURE**. The later post-failure model build PASS does not alter the workflow conclusion. The earlier `d48523c9` run36013071634 is intermediate evidence only, not final exact-head evidence; no quota remediation or rerun.

The final implementation tree contains 16 `@Test` methods in `BOnlyRealFactoryBridgeTest.kt`, of which **6 are new**; the 319 previously relevant methods are preserved. The complete Android test source has **370** `@Test` methods; excluding `FuelInputEvidenceTest.kt` (9) and `FuelReachabilityTest.kt` (36) gives **325 relevant**. This is a compiled annotation/source inventory combined with the aggregate unit task, not a case-by-case CI transcript. Tests use a fake invoker, owner state and fake timing; no actual KNSDK factory execution.

## Old direct lineage and new callback object

Before repair, the raw completion lambda in `ActiveGuidanceSnapshot.kt` dereferenced `operation.comparator`, `operation.handoff`, and `operation.handle`. A retained closure therefore had a direct path `callback → BRealOperation → profile/parent → LiveLease → tripReference A`, even after the comparator was cleared. This is a source reference graph, not an observed leak or a claim about KNSDK retention time. The old callback never stored candidate B in that graph.

The owner now creates one `BOnlyRealCallbackIngress` from exactly four values: the **same** `BOnlyScheduledCallbackHandoff` and `AtomicReference<Any?>` comparator already owned by the operation, its opaque `BOnlyRealOperationHandle`, and `BOnlyRealTiming`. It passes the bound `callbackIngress::receive` to the invoker. The callback type has no operation, BProfile, LiveLease, parent record, prepared graph, origin/destination/vias, gate, readiness or binding field; the reflected bound callback's application receiver is exactly this ingress. The handle holds only an opaque token, with no operation back-reference. Structural test checks the ingress field set and the shared cell identities against the installed operation.

The callback reads `comparator.get()` into a local, then computes only `errorPresent`, `tripPresent`, `activeTripAlias` by `candidate === capturedA`, and `contextApproved`. Candidate and raw error remain callback-local; neither is stored, queued, converted with getters, `equals`, `hashCode`, identity hash, raw error details or logs. The existing handoff reserves the first four-Boolean fact record, posts only the neutral handle, and marks SCHEDULED or SCHEDULING_FAILED after the post result. It does not acquire the owner monitor or call the owner in callback ingress. The production timing implementation does have indirect owner reachability through Handler closures. **The proven change is removal of the direct callback→operation→retired parent/profile/A path; it is not universal isolation from every path to the owner or a GC guarantee.**

Owner terminalization still clears this exact shared comparator and retires the same handoff on completion, failure, invalidation, deadline, invocation exception, readiness/context failure and event retirement. A callback already running may have read A into a stack local before retirement; the deterministic latch test pauses after this read, retires the owner, and resumes the callback. Its local A lasts only for that invocation; no drain is scheduled, owner rejects the stale handle, and callback context retains no retired A via operation lineage after return. Late callbacks after retirement see null comparator and CLOSED handoff.

## Focused and preserved behavior

| Evidence | Bounded result |
|---|---|
| Structural capture | Reflects the actual bound callback and ingress fields; no direct operation/parent/profile/graph capture; handoff/comparator/handle are exactly the installed objects. |
| Alias and distinct candidate | Exact A alias fails closed as `ACTIVE_TRIP_ALIAS`; distinct candidate retains the existing diagnostic-only status with no acceptance or execution authority. |
| Replacement A and authority | After a new launch with A2 and a fresh parent/profile, old A1 comparator stays null; old callback given A2 and A1 cannot substitute current A, mutate fresh profile, schedule a fresh drain, or refund the consumed gate. |
| Event and concurrent retirement | Retire-before-callback and retire-while-callback-paused both leave CLOSED handoff, clear comparator and reject the stale old handle. |
| Duplicate and synchronous ingress | First response wins and only one drain is posted. Existing synchronous callback and first-response cases remain under the aggregate unit pass. |
| Scheduler false/exception | Both fail the operation without a positive result or second scheduling; raw exception text is not retained. |
| Callback then invocation throws | Invocation exception terminalizes; late duplicate is stale and does not publish. |
| Foreign context | Existing foreign callback-context test fails closed; `onMain` remains the fourth Boolean fact. |
| F1 | Unchanged `BOnlyScheduledCallbackHandoff`: UNRESOLVED cannot publish; SCHEDULED→COMPLETED CAS remains the sole positive ticket; no F5 reorder. |
| F2 | Owner/lineage validation and D-130/D-132 regression suites unchanged. |
| F3 | Timeout ticket, deferred/rearm/cap, strict deadline, and D-134 suite unchanged; source segment byte-identical. |
| Fake path | `BOnlyFakeOperation.kt` and fake tests unchanged; aggregate Android unit task verifies preserved behavior. |

The F4 direct source-capture mismatch is repaired in the stated scope. F1 and F2 remain closed in established scopes; F3 remains closed under bounded returning/Exception scheduler and owner-turn progress. **F5 remains OPEN:** an injected notification-before-SCHEDULED ordering can miss a positive diagnostic; this repair does not reorder publication. KNSDK callback release timing, prompt GC of old A, and a production memory leak before this change are not established.

## Dormancy, inventory and limits

The final source tree has 251 entries; the 85 source/config and 22 Android test Kotlin files were enumerated, with 29 Android main Kotlin files scanned. Product/runtime B-only bridge callers **0**; production readiness issuers **0**; production permit issuers **0**; MainActivity/KNApplication B-only wiring **0/0**. `makeTripWithStart` expressions: dormant new bridge **1**, historical MainActivity **3**, total **4**. App-wide once remains **OPEN / NOT ENFORCED**. Version remains `versionName=0.5.21`, `versionCode=50`. MASTER and PHASE PLAN remain v1.5; G6-ACTIVE and G6-EXEC are OPEN; planning_dispatch=false, Fuel OFF. No real SDK invocation, device/APK installation, provider work, route/waypoint/Fuel execution, current or synthetic S, AWS or secrets.

Changed source/test files: `ActiveGuidanceSnapshot.kt`, `BOnlyRealFactoryBridge.kt`, `BOnlyRealFactoryBridgeTest.kt`. This documentation closeout adds this provenance and updates CURRENT_HANDOFF, TEST_STATUS and FUEL_DETOUR_CONTRACT only. ASRA_DECISIONS policy does not change; no other planning or ledger artifacts change.

## Exactly one NEXT EXACT TASK

**GPT-6 Astra / Medium — post-D-136 F4 callback-capture/lifetime isolation design/evidence audit only.** Guard remote main against the final documentation commit. Independently determine whether F4 is fully source-closed, whether D-136 introduced any concrete defect, the exact F5 status, and the next smallest prerequisite before any implementation or authorization. No automatic F5 repair or runtime wiring.
