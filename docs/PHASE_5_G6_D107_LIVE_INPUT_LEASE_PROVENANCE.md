# Phase 5 G6 — D-107 trusted live input lease provenance

Date: 2026-09-22. Guarded starting main: `f9dca24dc81cebdf9e012d5583c1163ad1629450`. Implementation head: `3a4f547ca472e91e5bd8cd582f04ace2ca1041fe`. Version remains 0.5.21/code50.

## Verdict

**SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow artifact-upload FAIL external to code.** D-107 implements only D-106 §9: an observer-owned private live input-authority lease with zero planning execution. The existing `ActiveGuidanceObservationState` monitor remains the sole serialization owner. MainActivity supplies SDK reads and event/forward adapters only; it owns no lease, request generation or planning state.

GitHub Actions [35796814681](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35796814681) ran against the exact implementation head. Model-interpreter contracts, Android unit contracts and debug APK compilation succeeded. The final automatic artifact upload failed because repository artifact storage quota was exhausted; overall workflow conclusion is therefore `failure`. No code/test/build failure occurred, no rerun can establish upload success while quota remains, and no artifact deletion or quota mutation was performed. The CI APK was only a workflow by-product; no local APK, download, install or physical test occurred.

## Live owner, record and private lease

`ActiveGuidanceObservationState` now issues and preflights `LivePlanningInputLease` authority under its existing synchronized owner. The immutable record contains only copied scalars: process/launch/bound-guidance/observation/guidance/route/location/progress/lifecycle lineage; exact stop read states/counts; admitted D and converted O; full configuration, priority, avoidOptions and useMultiRoute; optional non-arithmetic A-remain diagnostics; policy versions; and finite monotonic creation/deadline facts.

Only the private ephemeral lease retains the exact in-process active trip reference, sole route reference, owner token and capability token. No SDK reference/token/identity is emitted in the scalar record or sanitized diagnostic. Detached output always reports `planning_dispatch=false`, `execution_authorized=false`, `SAME_CONTEXT_UNPROVEN`, `atomicity=UNPROVEN` and Fuel OFF.

This is not `PlanningRequestRecord`, `G6_ACTIVE_READY`, planning readiness or execution authority. It has no S. Existing `PlanningRequestCoordinator` DEFAULT/CURRENT_LIVE rejection and D-097 S policy are unchanged. The offline fake coordinator is not connected to the live lease.

## Exact read and admission boundary

Issuance is one same-owner turn: install exclusive attempt → clock A/deadline → copied read A plus private refs → D/O/config/options/no-waypoint validation → copied read B → exact scalar/read-state/reference comparison → clock B/ownership/event/deadline checks → private publication.

- `guidance.trip` must be the exact object bound by the matching app-local launch/start lineage. A non-null residual or equal-value replacement rejects. This is not a durable SDK identity claim.
- Raw `routesOnGuide` must be readable with size exactly one and a non-null sole element. Null, read error, zero, multiple, duplicate and null-containing lists reject. No filtering, deduplication, `first` or index-order authority is used by lease admission.
- Trip and route object references must remain identical across reads A/B and later preflight.
- Launch stops must be explicitly empty; vias and passedVias must each be readable as SDK_NULL or empty. Their exact state and count are recorded, so SDK_NULL↔VALUE(empty) invalidates even though both can independently meet the narrow no-waypoint predicate. SDK_NULL remains globally UNKNOWN and gives no multi-stop authority.
- Current observer-owned primary-route O is mandatory and passes D-094 conversion. Stale/missing/nonfinite O rejects. D uses D-093 reconstruction; configuration uses D-095 reconstruction plus supported priority/avoid validation and exact start/current/options equality.
- A-remain remains optional `SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY / A_UNCOMPARABLE_TO_FRESH_PLANS` metadata and is never arithmetic input.

Local synchronization does not freeze SDK internals: `atomicity=UNPROVEN` remains.

## Event ordering, lifetime and failure

The callback bridge now enters the observer event boundary before location copying, SDK getter/conversion work or ordinary forwarding. Entry permanently retires the current lease and in-flight admission, marks event processing, performs observer update/copy, forwards exactly once, then clears event processing in `finally`. Reentrant issuance/preflight during forwarding rejects. Nested events still invalidate.

This ordering covers location, progress, route check/unchanged/error/change/update/indoor/out-of-route, guidance start/end/cancel and lifecycle start/resume/pause/stop/destroy/reset paths. ANY location and unchanged-value progress/route events remain terminal for an existing lease. Copy/getter failure leaves authority retired while forwarding still runs where possible. Forwarding failure propagates but cannot restore authority, and the event gate closes in `finally`.

Finite monotonic deadline checks reject invalid budget, overflow, epoch discontinuity, rollback, exact deadline and after-deadline preflight. Observer/lease counters used as authority refuse advancement at `Long.MAX_VALUE - 1`, enter permanent counter exhaustion and never wrap/reuse. A new explicit lease supersedes the old one; old handles, failures, events and timeouts cannot target or revive the replacement.

## Verification

Pinned offline Kotlin 2.3.20 / JUnit 4.13.2 / KNSDK 1.12.8-hotfix02 harness:

| Suite | Result |
|---|---:|
| D-107 live input lease | **16 PASS / 0 FAIL** |
| D-105/D-103 fake coordinator | **35 PASS / 0 FAIL** |
| D-101 request boundary | **29 PASS / 0 FAIL** |
| D-093 supported D | **16 PASS / 0 FAIL** |
| D-094 origin conversion | **15 PASS / 0 FAIL** |
| D-095 configuration | **26 PASS / 0 FAIL** |
| D-097 S admission | **24 PASS / 0 FAIL** |
| Historical observer | **21 PASS / 0 FAIL** |
| Combined actual | **182 PASS / 0 FAIL** |

D-107 tests cover positive issuance/preflight; raw route cardinality/null/duplicate cases; exact trip/route replacement; residual trip; D/config/options/origin/stops/read-state failures; optional A-remain; all relevant invalidation families; event-before-forwarding reentry and nesting; copy/getter and forwarding failure; deadline/epoch/rollback; lease/event/observer counter exhaustion; supersession; and sanitized diagnostics.

The network-isolated Gradle attempt stopped during configuration because AGP 9.3.3 was absent locally; it executed no test or APK task. The direct pinned harness then passed, and CI supplied the real Android unit/compile evidence stated above.

Static changed-file inspection found zero new factory/route/provider/search/guidance/waypoint/Fuel dispatches. Existing MainActivity counts for `makeTripWithStart`, `routeWithPriority`, `guideNewDestinations`, search calls and `startGuidance` are identical to the guarded parent; they are preserved Phase2 behavior, not D-107 additions. No `planning_dispatch=true`, live fake-planner start or active KNTrip mutation was added.

## Remaining OPEN

D-107 proves only app-local live input lease mechanics under tested source/simulated observations. It does not prove physical live behavior, SDK atomicity, factory callback timing/thread/object lifetime, approved routeable O/D/S suitability, full live planning request admission, exact real-call authorization, real trip independence, configuration setter/readback, routing, same context, numeric B/V, current S, recommendation or Fuel execution.

The immediate successor is one post-D-107 design/evidence audit to select the earliest pre-factory dependency among an explicit B-only request/input profile, actual input/fixture suitability, exact real-call authorization and real adapter/thread/callback boundary. It must account for the CI artifact-quota caveat without reopening successful Android unit/build evidence.

**G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation OFF. Fuel execution OFF.**
