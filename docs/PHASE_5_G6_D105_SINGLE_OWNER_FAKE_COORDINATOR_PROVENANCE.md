# Phase 5 G6 — D-105 single-owner fake coordinator provenance

Date: 2026-09-22. Guarded starting main: `baacf8e13660ee9c1cbe2fbb35d0d94485bdec8d`. Implementation head: `d772f450fcdb6ff6dae4d45be708203b162632c7`. Version remains 0.5.21/code50.

## Verdict

**SOURCE / TEST / CI PASS (bounded).** D-105 implements only D-104 §9. Every offline fake-planning accessor now performs component lookup, construction, publication and use in one turn of the existing injected reader-owner guard. A `PlanningRequestCoordinator` therefore owns exactly one `OfflineFakePlanningCoordinator` for its lifetime. No second lock, volatile publication, component reset or caller-visible component authority was added.

This closes the D-104 concurrent-first-use counterexample only. It does not authorize or execute a real KNSDK factory/route call, provider call, live observer integration, guidance mutation or Fuel behavior.

## Source change

Changed production source: `PlanningRequestBoundary.kt`.

- `startOfflineFakePlanning`, `offlineFakePlanningStatus`, `timeoutOfflineFakePlanning` and test-only nonce seeding all enter `withFakePlanner`.
- `withFakePlanner` acquires the existing `PlanningBoundaryGuardedReader.withOwnerGuard` before `fakePlannerLocked` reads, constructs or publishes the component, and keeps that guard through the accessor use.
- Existing component methods retain their reentrant use of the same Java monitor. There is no wait/join while that monitor is held.
- Invalidation, retirement, attempt failure and counter failure use `fakePlannerIfCreatedLocked`. They address the one published component while already in the owner turn and do not construct a component merely to deliver a lifecycle notification.
- Request retirement clears a run, not the component. `nextOperationNonce` and exhaustion therefore remain owner-lifetime state across successive admitted requests.
- A scalar internal test probe exposes only construction count and identity-stability truth. It exposes no coordinator reference, token, nonce, lease or authority.

Unchanged: D-101 Attempt/request/lease/deadline protocol; D-103 run/operation/callback state machine; offline-only invocation mode; active KNTrip immutability; diagnostic sanitization and all zero-execution flags.

## Test evidence

`OfflineFakePlanningCoordinatorTest` adds eight deterministic groups, using a start latch and bounded joins rather than sleeps or probabilistic stress:

| Group | Result |
|---|---|
| Concurrent status/status first access | One construction, stable identity, both IDLE |
| Concurrent start/start first access | One run and one initial B-create; loser `RUN_ALREADY_EXISTS` |
| Mixed start/status first access | Serializable IDLE-or-running observation; final running state cannot be overwritten |
| Mixed start/timeout first access | Stale-or-current timeout result only; no competing run/component |
| First use racing invalidation | Parent remains invalidated; no revival or second publication |
| Supersession | Same component identity; old callback drops; replacement can own a new run |
| Nonce across retirement | Sequence is not reset; exhaustion occurs at the owner-lifetime boundary |
| Invalidation/failure/timeout/retirement | Construction count remains one and identity stable throughout |

Existing synchronous callback buffering/nonrecursive drain, reentrant start/admit/invalidate/preflight, duplicate/stale callbacks, all invalidations, deadline/clock failure, nonce exhaustion and other-thread callback tests remain unchanged and passing.

Local offline compilation used Kotlin 2.3.20, the pinned KNSDK class mirror and JUnit 4.13.2. The network-isolated Gradle attempt stopped before configuration because Android Gradle Plugin 9.3.3 was unavailable; it executed no test or APK task. The direct offline harness then produced:

- focused D-105/D-103 coordinator suite: **35 PASS / 0 FAIL**;
- focused plus D-101/D-093/D-094/D-095/D-097/observer regressions: **166 PASS / 0 FAIL**.

## CI provenance

GitHub Actions [Android Foundation run 35760126183](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35760126183), run number 232, attempt 1, exact head `d772f450fcdb6ff6dae4d45be708203b162632c7`: **completed / success**.

Job `build` ID `106855791990` passed model-interpreter contracts, Android unit contracts, debug APK build and artifact upload. Artifact `ASRA-debug-v0.5.21`, ID `10709043703`, size 48,598,160 bytes, digest `sha256:e6ca9b5446f316ef2f1409ec51d0f799331f74f23fa0e9cadbff9fde502c3326`, was an automatic CI by-product. No local APK build, download, install or physical test was performed.

## Boundaries and remaining OPEN

The positive evidence is only one safely published offline fake component plus preserved fake state-machine mechanics. `PAIR_MECHANICS_COMPLETE` remains `FAKE_STATE_MACHINE_ONLY` when reached. It proves no real KNTrip/KNRoute independence, routing result, live active-route authority, fixture routeability, current S, same context, active-baseline equivalence, numeric detour or execution safety.

Trusted live observer-owner/private-lease integration, unique active-route admission, event-before-forwarding invalidation, separately reviewed routeable fixture and exact call authorization, real factory/config/readback/route/callback/alias evidence, current provider-native S and later physical/context/production qualification remain OPEN. Null vias/passedVias remain globally UNKNOWN outside the existing narrow explicit-empty continuous proof. Fresh B is not active remaining route A; A-remain remains non-arithmetic diagnostic metadata.

**SAME_CONTEXT_UNPROVEN. atomicity=UNPROVEN. G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation OFF. Fuel execution OFF.**

Minimum physical test for D-105: none. The next work is one post-D-105 design/evidence audit; it must select one earliest dependency and must not execute SDK/provider/Fuel behavior.
