# D242 — Dormant exact-pending requested route options snapshot core implementation provenance

Date: 2026-09-28. Model/reasoning requested: GPT-6 Sol / Medium.

## Result and exact scope

**Implementation PASS, bounded SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS.** Start remote main `758ad04a0fd4846dd9477d5db388c0e583538245` matched the instruction. Implementation commit [d4f4cc079167b6e7e2c83e98493168a4e2f9456a](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/d4f4cc079167b6e7e2c83e98493168a4e2f9456a) changes exactly two files: `ActiveGuidanceSnapshot.kt` +17/−0 and `ActiveGuidanceSnapshotTest.kt` +125/−0. No MainActivity, HI, Proxy, Slots, C/E/F, Gradle, KNApplication, SDK decode, vendor invocation or product wiring changed.

The instruction described 17 preexisting @Test bodies, while the exact input file contains **24**. All 24 are byte-preserved; ten tests were appended, final source @Test count **34**. No existing observation semantics were rewritten.

## Primitive

```kotlin
@Synchronized
internal fun exactPendingRequestedRouteOptions(
    generation: Long,
    tripReference: Any,
): ActiveGuidanceRequestedRouteOptions?
```

The method reads the existing O monitor and private pending manifest only. It requires continuity PENDING, a present pending binding, exact numeric generation equality, and bound trip `===` the nonnull argument. Success returns `pending.manifest.requestedRouteOptions.copy()` on each call. It is a detached SDK-free metadata value, never an authority capability. It preserves routePriority String verbatim (including noncanonical `NOT_A_CANONICAL_KN_PRIORITY`), routeAvoidOptions Int, and routeConfigurationArgumentState (including UNSUPPORTED). No normalization, default, parser, SDK enum or raw reference enters the result.

Absent/unbound, wrong generation, equal-looking foreign trip, superseded, failed, lifecycle-discontinuous, SDK-reinitialized and BOUND states deny with null. Repeated exact reads are permitted and return value-equal, identity-distinct copies. Reads do not consume, invalidate, advance counters, mutate leases or dispatch. A saved copy survives later supersession as a value; subsequent old-tuple reads deny. No new state, cache, token, lease or history was introduced. The O-local synchronized moment does not authenticate H, pair, endpoint, guidance, view, lineage, attachment, parent, C.enter or vendor permission.

## Deterministic tests and CI

Ten appended tests cover exact three-field preservation; fresh-copy identity; wrong generation/nonmutation; value-equal foreign trip; no bound trip with later successful binding; supersession; failed/lifecycle/SDK-reset denial; BOUND denial; repeated-read diagnostics and later exact transition; and detached saved value after supersession. The existing 24 tests remain unchanged. Source test count is 34, not an assertion of CI XML enumeration.

[Run 36393601976 / job 108834722735](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36393601976/job/108834722735), attempt1, checked out exact implementation SHA. Model interpreter **479/479 PASS**; Android full unit/Kotlin compile **PASS** (`BUILD SUCCESSFUL in 2m 4s`); debug build **PASS** (`BUILD SUCCESSFUL in 27s`). Artifact upload failed only with `Failed to CreateArtifact: Artifact storage quota has been hit`; overall workflow **FAILURE**. No quota-only rerun. This is bounded source/offline test/CI unit+compile+build PASS, not an overall green workflow or device/vendor execution.

## Preserved gates and next task

D239/D240/D241 and R1, R2, R3, R4, R5 remain CLOSED bounded. Fuel OFF, planning_dispatch=false, G6-ACTIVE/G6-EXEC OPEN, real-call authorization NO, production C UNKNOWN_BASELINE, product once/no-reuse NOT ENFORCED. C.enter0, INIT/NEW0, FIRST activation0, C FREE/root settlement0. This slice does not settle the D241 direct-entry blockers or authorize activation.

**Exactly one NEXT EXACT TASK: POST-D242 DORMANT EXACT-PENDING REQUESTED ROUTE OPTIONS SNAPSHOT CORE INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
