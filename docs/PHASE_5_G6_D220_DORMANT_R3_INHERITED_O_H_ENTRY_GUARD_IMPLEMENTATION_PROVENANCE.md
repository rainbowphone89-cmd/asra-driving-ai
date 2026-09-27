# G6 D220 — dormant original-root launch custody R3 inherited-O H-entry guards

## Outcome and fixed scope

**Implementation PASS, bounded. Full dormant custody-side inherited original-O → H guard integration YES for the audited seven direct H entries plus retirement's drain-only H.fail.** This does not close a product monitor-exit handoff or R1/R2/R4/R5.

Input main `eb73f0e1bbcc9e52e69d369747622ecb10f84a77` was checked before changes. Contracts: [D217](PHASE_5_G6_D217_R3_INHERITED_O_MONITOR_EXACT_CLEANUP_POST_MONITOR_DRAIN_DESIGN_AUDIT.md), [D218](PHASE_5_G6_D218_DORMANT_EXACT_RETIRED_OWNER_CLEANUP_DEBT_OUTSIDE_O_DRAIN_IMPLEMENTATION_PROVENANCE.md), [D219](PHASE_5_G6_D219_POST_D218_CLEANUP_DEBT_DRAIN_PRIMITIVE_INDEPENDENT_AUDIT.md). Implementation commit `cc20881fb5ce65cdc332361e89df98ec029226ba`; compare to input main: only `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` +31/−9 inside dormant custody and `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt` +80/−0. The preexisting 26 test bodies are byte-identical; four tests were appended (30 total). Product launch/callback/lifecycle/voice/delegate bodies, Pco/S/P/H/L/V/O/C and Gradle were not changed.

## Exact H-entry inventory and local denial

Each guard uses the already captured exact original O and runs immediately before the H call after the last relevant external seam; no Activity/current-O/current-claim lookup, widget/parent getter, driver, callback, scheduler, or other external effect is between guard and H. On a hit, custody retires immediately and returns denial, so no H permission/current diagnostic is asked under an inherited O monitor. Retirement's owner-local lock detaches authority; gate.fail, P.retire, exact C.disarm and drain remain outside that lock. Direct H.fail was not introduced.

| Custody path | Guard and H consequence under inherited exact O |
| --- | --- |
| prepareAndClaim H.beginLaunch | After the local ACQUIRING mark, `Thread.holdsLock(o)` closes acquisition to CLOSED_NO_CLAIM and retires; H begin, claim issuance and worker submission are absent. Existing P handle retires and C disarms, with no fake debt. |
| prepareAndClaim post-bindClaim H.effectAtDelivery | After `fresh(cap)`, a fresh guard retires before the pre-worker H effect. The already adopted claim becomes exact debt; no worker escape. |
| factoryReducer pre-bind H.effectAtDelivery | Identity checks precede the guard; inherited O retires before H effect, trip reservation/bind and factory SUCCESS. |
| factoryReducer H.bind | The separate guard follows the trip's local reservation, before H.bind and its O.bindPendingTrip callback. On hit, retirement clears the capsule; reservation is not returned as authority. |
| factoryReducer post-bind H.effectAtDelivery | After H.bind and intervening freshness/identity checks, a fresh guard precedes the second H effect. Hit means no factory SUCCESS. |
| canAcceptFinal H.effectAtDelivery | After P inspection and `fresh(cap)`, guard precedes H effect; hit retires and prevents final body/acceptedCount increase. |
| canAcceptFinal H.checkBoundTrip | A distinct guard follows H effect and precedes H check, including its deterministic O predicate; hit retires before accepted final. |
| retire H.fail | Still exclusively through D218 `drainExactHostCleanup()`. It promotes original O, checks `Thread.holdsLock(exactO)` before one-shot reservation, and returns PENDING_MONITOR/H call0 while held. |

The guard checks the **current thread's ownership** of exact O; it does not prevent another thread from holding O while this thread enters H. H → deterministic O remains allowed. No owner-lock path was added that calls Pco/S/P/C/H/O/L/V/driver/scheduler/gate or view/widget. The D218 debt fields, HostAcquisition/HostDrainResult, exact offer, zero-argument drain, owner-local one-shot reservation, successor isolation, PENDING_MONITOR/BLOCKED_UNAVAILABLE/AWAITING_RESULT and fatal-exception diagnostic behavior were left intact. No Handler.post, runOnUiThread, coroutine, executor, new thread, queue, timer or polling was added.

## Deterministic test body evidence and limits

Four appended real owner/H/O tests:

1. **Begin under O:** synchronized(exact O) wraps real create/prepare. Creation returns null, original slot clears, H has no claim, no factory reply/worker stage appears, and C remains PREPARED/disarmed. Retired owner diagnostic and H invocation count are not directly exposed after null create; call0 follows guard source and no claim.
2. **Factory pre-bind under O:** a real claim exists; paused factory reply arrives under exact O. Owner retires with debt/PENDING_MONITOR, H retains old claim, O has no bound trip, no route command/accepted final appears. Outside-O explicit drain clears that exact claim once. Call0 at pre-bind H effect and H.bind follows source guard plus state; there is no direct H invocation spy.
3. **Final effect under O:** valid worker/route/final reaches a paused arrival; delivery under exact O retires with pending debt, accepted0 and live old H claim. Outside-O drain clears once. Source guard prevents both final H entries on this path.
4. **Successor after factory guard debt:** new exact H claim and actually bound O pending trip replace old; old drain returns REFUSED_STALE/CLAIM_RETIRED, leaves new H claim, O pending trip, successor slot/V token intact, and duplicate old drain inert.

The earlier 26 tests remain, including actual retire-under-O, nested original O (inner exit still PENDING_MONITOR), explicit outside-O one-shot drain, missing weak originals, no-drain fail-closed state and successor pending-trip isolation. These are offline Robolectric unit cases, not runtime two-worker/deadlock or GC proof.

Separate deterministic injected inherited-O cases at post-begin pre-worker effect, H.bind, post-bind effect, and final checkBoundTrip were not fabricated. A single-thread outer `synchronized(O)` encompassing normal prepare would already hit the begin guard; after normal begin and before pre-worker effect only local adoption/P.bindClaim/freshness occur, with no callback that can transfer a held Java monitor to the continuing call. In factory reducer, pre-bind H effect → local reservation → H.bind and H.bind → local freshness/identity → post-bind H effect provide no callback that can make the continuing thread newly inherit O without an injected test-only production hook. In canAcceptFinal, H effect → separate guard → H.checkBoundTrip likewise has no external seam that acquires and retains O on that same thread. Guards remain at every entry for exact source coverage; no artificial production hook was added. This is **source-proven guard placement**, with **OPEN EXECUTED EVIDENCE** for those individually unreachable schedules. An earlier H effect is not treated as permission for the next H entry.

## Exact-head CI and bounded state

[Run 36334402124, job 108662368474, attempt 1](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36334402124/job/108662368474) checked out exact implementation `cc20881fb5ce65cdc332361e89df98ec029226ba`. Model interpreter 479/479 PASS; Android full `:app:testDebugUnitTest` and Kotlin compile PASS; `:app:assembleDebug` PASS. `actions/upload-artifact@v4` failed because artifact storage quota was hit; overall workflow FAILURE. No quota-only rerun. Source/offline test/unit compile result is bounded PASS; APK distribution and device/runtime evidence are not inferred.

R1 last-parent freshness, R2 worker raw retention, R4 attachment attempt/token failure cleanup and R5 prepare/begin returned-result adoption race remain OPEN. Specifically, H.beginLaunch return can still lose owner adoption before D218's offer call; this task did not wire R5. The actual outside-O product caller handoff, real callback lane, general two-worker runtime, external H misuse and product activation remain OPEN. No real driver/product caller, OriginalPair, AcceptedLaunchScope, P.claimAssembly, HostIngress.compose, endpoint, delegate migration, slot install/arm, C.enter, INIT/NEW or C FREE/root settlement was added. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED.

**Exactly one NEXT EXACT TASK: POST-D220 R3 INHERITED-O H-ENTRY GUARD INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
