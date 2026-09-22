# Phase 5 G6 — D-099 no-dispatch request-boundary provenance

Date: 2026-09-22  
Implementation head: `73b7bcec24d43ec1b6e7cafb8bfa2c02d7cd3ef3`  
GitHub Actions: [35726662175](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35726662175) — **SUCCESS**  
Version: 0.5.21 / code50 (unchanged)

## Verdict

D-099 is **SOURCE / TEST / CI PASS (bounded)** for the D-098 §10 offline boundary only. One explicit `OFFLINE_SYNTHETIC_TEST` invocation can bind independently re-admitted copied D/O/config/S scalars, a stable simulated two-read observer lineage, exact request options and a caller-supplied monotonic engineering deadline into one coordinator-owned `INPUT_ADMITTED` APP_LOCAL generation. Default/current/live invocation rejects.

This is not `PLANNING_READY`, `G6_ACTIVE_READY`, recommendation or execution readiness. There is no live observer wiring, route/provider interface, KNTrip B/V construction, route call, callback state machine or Fuel activation. `planning_dispatch=false`, execution authority false, Fuel execution OFF, `SAME_CONTEXT_UNPROVEN`, and `atomicity=UNPROVEN` remain invariant.

## Implemented boundary

- `PlanningRequestCoordinator` owns monotonic generation allocation, current state and irreversible terminal invalidation under one injected observer-owner serialization seam.
- Admission performs guarded read A → validation → read B and requires exact scalar/header equality plus `===` observer/trip/single-route reference identity. Missing and unresolved multiple routes reject; there is no first-route fallback.
- The private ephemeral lease alone retains observer/trip/route references and an opaque owner token. The scalar record contains no active or SDK object reference; invalidation/reissue destroys lease eligibility.
- The coordinator invokes the unchanged D-093 destination, D-094 origin, D-095 configuration and D-097 S admission logic itself from defensive copies. Caller-created result wrappers and booleans are not accepted.
- The retained record deep-copies scalar/value projections and flattens S provenance/identity/entrance/product evidence without a mutable collection alias. Temporary reconstructed KNPOI/KNRouteConfiguration objects are discarded before record publication.
- Only continuous `BOUND` / `START_BOUND`, matching bound generation, explicit-empty launch and no contradictory stops admit. SDK_NULL vias/passedVias is tolerated only inside that narrow independent proof and remains globally UNKNOWN.
- Priority must uniquely map to the pinned typed enum. Avoid bits must be a nonnegative subset of the mask derived from all pinned `KNRouteAvoidOption.value` entries. `useMultiRoute` and full D-095 configuration must be readable and stable.
- A-remain preserves original optional read state/value as `SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY` / `A_UNCOMPARABLE_TO_FRESH_PLANS`; it has no arithmetic API and does not block admission when unavailable.
- Preflight only answers `PREFLIGHT_VALID_DIAGNOSTIC_ONLY` or rejects/invalidates. It rechecks ownership, object identity, complete two-read lineage/input equality and `now < deadline`; it has no dispatch hook.

## Permanent invalidation and deadline evidence

All frozen D-098 events are table-tested: lifecycle gap, stop/end, SDK reset/process change, new launch, trip replacement, target/stops/config/options changes, unchanged route check, route change/update/out-of-route, progress, ANY location including identical coordinate, observation-generation change, newer request, S evidence change, clock discontinuity and deadline expiry. Restored original values or a later capture cannot revive an old request. New issuance receives a greater generation and old handles stay unusable.

Budget absence, zero, negative and deadline overflow reject. Just-before deadline preflight passes; exact deadline and after expire with no grace. Backwards monotonic time, clock-epoch change and delayed expiry handling invalidate. No provider TTL or freshness is inferred.

## Verification

Pinned local Kotlin/JUnit harness:

| Suite | Result |
|---|---:|
| D-099 focused coordinator | **19 PASS / 0 FAIL** |
| D-093 supported D | **16 PASS / 0 FAIL** |
| D-094 origin conversion | **15 PASS / 0 FAIL** |
| D-095 route configuration | **26 PASS / 0 FAIL** |
| D-097 S admission | **24 PASS / 0 FAIL** |
| ActiveGuidanceSnapshot observer | **21 PASS / 0 FAIL** |
| Combined | **121 PASS / 0 FAIL** |

Focused coverage includes positive admission/preflight, rejection matrices, SDK_NULL stop bounding, equal-scalar trip/route replacement, deep-copy/tampered-record rejection, every invalidation event, no revival, reissue/stale handle, deadline/clock edges, wrong coordinator, observer interleaving/reentrancy and sanitized diagnostics.

Static scan of the new production/test files found **0 forbidden dispatch-call matches** for KNTrip construction, `makeTripWithStart`, `routeWithPriority`, guidance start/stop/destination mutation and search/detail entry points; `planning_dispatch=true` is absent. MainActivity contains no D-099 reference. CI run 35726662175 passed backend contracts, Android unit contracts, automatic debug compilation and artifact upload; the artifact is a workflow by-product only, not local APK or physical evidence.

## Remaining boundary

G6-ACTIVE **OPEN**. G6-EXEC **OPEN**. Current/provider-native S, trusted live observer/guard integration, approved actual planning fixture, independent B/V graphs, async correlation/response selection, route calls and physical evidence remain unimplemented. Fresh B is not the active baseline. Same traffic/map/departure/options/origin context, durable SDK identity, global null-stop/multi-stop semantics, heading/time/accuracy and SDK atomicity remain OPEN/UNKNOWN. No prior bounded PASS is reopened.
