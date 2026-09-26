# D-173 — Observation first-start counter-exhaustion false-success repair provenance

Date: 2026-09-26 KST. GPT-6 Sol / Medium. SOURCE / OFFLINE TEST / CI UNIT+COMPILE bounded.

## Verdict and exact scope

**Repair PASS bounded — D172 false-success defect repaired YES.** A matching first-start association now reports true only if its final O association state survives the final observation invalidation. This is the narrow O Boolean-result repair and five deterministic SDK-free tests; it does not implement the D172 association helper or grant production guidance ingress.

The first remote-main gate matched **4c99f35be71824d9f9dd788621a4e5693dbb5a93**, whose parent is **14a7c854ee97b7562261e75428843325895dc061** and whose four changed paths were D172 documentation only. Mandatory reads occurred at that immutable head in the instructed order. The implementation commit is **b103882f1524b79dd414c2a2ac018a5ac0f83c42** with exact parent 4c99f35be71824d9f9dd788621a4e5693dbb5a93 and tree **d5623b40cafbe1fe16c1bbeaee4d421a8c8364a6**. The commit changes only ActiveGuidanceSnapshot.kt (+4/-1), ActiveGuidanceSnapshotTest.kt (+78), LegacyHostGenerationTest.kt (+78). H source, C/E, MainActivity, KNApplication, B, adapter/coordinator, workflow, plans and version are untouched.

Source notation: O = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt; OT and HT = corresponding ActiveGuidanceSnapshotTest.kt and LegacyHostGenerationTest.kt; H = LegacyHostGeneration.kt. All anchors in this document refer to the implementation head. A fresh untruncated 34-main/27-test-source tree had no AGENTS.md.

## Root cause and minimal repair

O.onGuidanceStarted matching path (O1740–1786) first invalidates live authority, validates the exact pending association, advances guidanceEpoch, sets guidanceStartObserved=true and BOUND/boundGuidance, clears pendingLaunch, opens route binding, then calls invalidate("MATCHING_GUIDANCE_START"). Previously it unconditionally returned true. At observationGeneration=MAX-1, invalidate calls advanceCounter, which invokes failLiveCounters("OBSERVER_COUNTER_EXHAUSTED") and returns null. This clears the successful O state but the old true could make H.bind retain LaunchClaim and could lead a future E/C wrapper to publish false START history.

Only the final return was repaired. It is now:

```kotlin
invalidate("MATCHING_GUIDANCE_START")
return !liveCounterExhausted && continuity == Continuity.BOUND &&
    guidanceStartObserved && boundGuidance != null && pendingLaunch == null
```

The existing @Synchronized O method makes these final-state checks atomic relative to other O methods at return. In the current matching path they hold on an ordinary successful invalidate. If the final invalidate exhausts the observer counter, failLiveCounters clears them and the Boolean is false. All five listed facts are direct final success invariants; routeBindingOpen is set true immediately before invalidate and is only cleared by the same fail-closed path here, so a separate condition is unnecessary. No invalidate return type or other caller semantics, counter increment/overflow rule, failLiveCounters cleanup, counter reset, wraparound, new API or O state-machine split was introduced.

Unchanged branches: retired trip false; pending/trip/goal/vias/option mismatch loses continuity and returns false; guidanceEpoch exhaustion returns false; begin/event counter exhaustion retains its absorbing fail-closed behavior; normal exact matching retains true. This repair cannot turn a false association into true. Existing bridge forwarding behavior is unchanged and is still unsuitable as the future complete first-start protocol.

## Deterministic O and H evidence

The OT fixture creates a fresh pending launch with exact trip and seeds only observationGeneration after pending binding. It does not run an astronomical loop or access SDK. Three new @Test cases perform beginLiveEvent("GUIDANCE_START_ENTRY") and finally endLiveEvent exactly once.

| Actual fake schedule | Expected and asserted source result |
|---|---|
| OT control, seed MAX-3 | begin raises counter to MAX-2; final invalidation to MAX-1; onGuidanceStarted true; capture BOUND, startObserved true, bound generation equals original, pending null; event balanced |
| OT defect, seed MAX-2 | begin to MAX-1; matching body reaches final invalidate; failLiveCounters clears association; onGuidanceStarted false; capture LOST, reason OBSERVER_COUNTER_EXHAUSTED, startObserved false, bound/pending null, no launch binding/envelope, BLOCKED_NO_ACTIVE_GUIDANCE; after finally, live lease admission says COUNTER_EXHAUSTED |
| OT already terminal, seed MAX-1 | begin itself fails closed; later started false; LOST and same reason; scope still balanced; subsequent live lease denied COUNTER_EXHAUSTED |

The two HT cases compose **real existing H.ProcessOwner/LaunchClaim/LegacyRoot and actual O**. H.beginLaunch calls the exact original O.beginLaunch; after original trip binding, the deterministic H.bind mutation checks O.isCurrentPendingLaunch and calls O.onGuidanceStarted. At MAX-2, H returns Applied(false) and effectAtDelivery on that same opaque claim reports CLAIM_RETIRED. At MAX-3, H returns Applied(true) and effectAtDelivery with the identical process/generation/root/host/owner/claim reports CURRENT. The test captures O BOUND/LOST accordingly and balances the live-event scope in finally. This exercises H's actual retireOnFalse behavior; it does not wire E receipt or C.observe. H current is only a host-claim fact, not future SDK/presentation permission.

All five new tests passed as part of exact-head CI full Android unit, not via a separate focused Gradle invocation. This fake evidence does not prove a real Kakao callback, actual Activity lifecycle, SDK idle, vendor drain, future helper invocation or product presentation. The false O association result means a future helper must refuse E.recordAssociationSucceeded, C.observe(START_OBSERVED), E.commitStartHistory and presentation; that future wrapper remains unimplemented.

## CI and coverage qualification

Exact implementation [run 36212873831](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36212873831), job **108322918597**. Run metadata head and decoded job checkout fetch/printed SHA both match **b103882f1524b79dd414c2a2ac018a5ac0f83c42**. Job log records model interpreter **479/479 PASS, 0 FAIL**, Android `:app:testDebugUnitTest` **PASS / BUILD SUCCESSFUL**, debug `:app:assembleDebug` **PASS / BUILD SUCCESSFUL**, artifact upload **FAIL** with `Failed to CreateArtifact: Artifact storage quota has been hit`; overall workflow **FAILURE**. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** The later post-job Gradle cache/noop success is not a new unit/build result. No quota remediation, retry run or separate focused/relevant-only PASS.

OT 21→24, HT 40→42; new five. Ownership46 and delegate epoch36 remain unchanged, combined C/E focused82. Android @Test591→596, unrelated Fuel45, relevant546→551. FuelStationEvidenceAdmission stays relevant. No deleted tests.

## Fresh structural status and authority limit

Fresh full34-main source scan at exact implementation SHA: C references only C plus dormant E; E references only E. C product callers0, E product callers0, first-start helper class/callers0. MainActivity/KNApplication/H/O/adapter/coordinator/B epoch wiring0. M3227–3232 retains six direct Activity delegate setters, M3261 INIT1, M3255 NEW_DESTINATION1, direct startWithTrip0/startWithoutTrip0. Factory expressions M725/761/3171 legacy3 plus dormant BOnlyRealFactoryBridge121 B1 = total4. Version0.5.21/code50 unchanged.

Canonical production C UNKNOWN_BASELINE; product no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO. G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF. No clean production issuer, readiness or B permit issuer is added. MASTER/PHASE v1.5 and D167–D172 historical evidence untouched.

## Exactly one successor

**NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D-173 OBSERVATION FIRST-START COUNTER-EXHAUSTION FALSE-SUCCESS REPAIR DESIGN / EVIDENCE AUDIT ONLY.** Independently verify the MAX-3/MAX-2/terminal result semantics, final-state invariant, H claim retention/retirement, test/CI limits and preserved O/ownership/epoch/product contracts. If no residual concrete source blocker remains, decide whether the D172 dormant association-only helper implementation with deterministic fake tests is the next minimum prerequisite. No automatic helper, proxy, HostIngress or production wiring.

Documentation-only closeout updates this provenance and three minimal authoritative prefixes. ASRA_DECISIONS unchanged; no new durable architectural decision. Commit SHA and verified remote main are reported at closeout. STOP.
