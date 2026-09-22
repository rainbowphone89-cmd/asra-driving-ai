# Phase 5 G6 — D-101 offline request-ownership hardening provenance

Date: 2026-09-22  
Status: SOURCE / TEST / CI PASS (bounded)  
Implementation head: `62e282238830a547f8b951eac4aeab8be836c977`  
GitHub Actions: [35732700432](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35732700432) — **SUCCESS**  
Version: `0.5.21`, versionCode `50` (unchanged)

## Verdict

D-101 implements only D-100 §8 inside the existing offline, synthetic-test-only, no-dispatch `PlanningRequestBoundary`. It closes the identified app-local ownership/reentrancy counterexamples for the tested synchronous injected seams. It does not add live observer/MainActivity wiring, async route-operation states, an approved routeable fixture, KNTrip construction, provider/route calls or Fuel execution.

The boundary policy is now `D101_REQUEST_BOUNDARY_V2`; the previous D-099 policy token rejects. D-093 D, D-094 O, D-095 configuration and D-097 S adapters/policies remain unchanged. `planning_dispatch=false`, execution authority false, Fuel OFF, `SAME_CONTEXT_UNPROVEN` and `atomicity=UNPROVEN` remain invariant.

## Ownership and reentrancy hardening

- The coordinator allocates a private `Attempt` with an opaque object token and monotonic attempt ordinal before its first clock/reader/validation-test seam. It is separate from request generation, remains private and is absent from records/diagnostics.
- One admission or preflight attempt may run at a time. Reentrant `admit` returns `INPUT_REJECTED / OPERATION_IN_FLIGHT`; reentrant `preflight` returns `PREFLIGHT_REJECTED / OPERATION_IN_FLIGHT`. These paths allocate no request generation and do not alter the outer/current record, lease, state, terminal reason or event generation.
- Explicit `invalidate` remains callable under the reentrant owner monitor. It increments the event generation and permanently terminates an admitted request or an admission in flight. The outer attempt detects loss before any positive publication.
- Admission checks exact attempt/owner/state/event/request ownership after both clock reads, both observer reads and every D/O/config/S validation hook, then once more after publishing its private record/lease and immediately before returning `INPUT_ADMITTED`.
- Preflight captures the exact current record, lease, generation, state and event generation before its first external seam. It rechecks after both clock reads, both observer reads, the record-validation hook, adapter-based record matching and immediately before returning `PREFLIGHT_VALID_DIAGNOSTIC_ONLY`.
- Validation now occurs after frozen read A and before read B. The stable-pair comparison therefore brackets the unchanged adapter work and final read. Any event change or read/reference/value mismatch fails closed.

## Exceptions, generations and exact records

Operational `Exception` from clock, reader or validation-test seams is sanitized to `OPERATION_EXCEPTION`. Fatal VM `Error` is not broadly caught. Failure retires the exact captured lease only when that attempt still owns the matching request; an ownership-lost old attempt cannot clear a replacement. A later completely new admission can receive a greater generation; the failed handle never revives.

Request, attempt and invalidation counters refuse `Long.MAX_VALUE - 1` advancement rather than issue/reuse an exhausted value or saturate indistinguishably. Exhaustion enters permanent `FAILED_COUNTER_EXHAUSTED`, clears lease eligibility and rejects later admission/preflight. A deterministic internal IDLE-only test seed exercises these terminal edges.

Preflight now compares the retained `launchStopsExplicitlyEmpty`, vias read state/count and passedVias read state/count in addition to the narrow no-waypoint predicate. `SDK_NULL ↔ VALUE(empty)` is therefore an exact-record change that invalidates the old request. SDK_NULL is still UNKNOWN globally; no multi-stop meaning was added.

Detached result diagnostics label captured facts separately and always report `currently_owned=false`, trip/route currently-bound false, deadline-currently-valid false and preflight-currently-valid false. Only the coordinator's private handle/lease identity can pass preflight; copied/tampered records and wrong-owner or old-generation handles reject.

## Verification

The local pinned Kotlin/JUnit harness compiled the changed production/test source against the unchanged KNSDK `1.12.8-hotfix02` classes and executed:

| Suite | Result |
|---|---:|
| D-101 expanded request boundary | **29 PASS / 0 FAIL** |
| Preserved D-099 cases inside expanded suite | **19 PASS / 0 FAIL** |
| New D-101 cases | **10 PASS / 0 FAIL** |
| D-093 supported D | **16 PASS / 0 FAIL** |
| D-094 origin conversion | **15 PASS / 0 FAIL** |
| D-095 route configuration | **26 PASS / 0 FAIL** |
| D-097 S admission | **24 PASS / 0 FAIL** |
| ActiveGuidanceSnapshot observer | **21 PASS / 0 FAIL** |
| Combined actual harness total | **131 PASS / 0 FAIL** |

New coverage exercises every admission/preflight clock position, read A/read B, every admission validation stage and preflight record validation; nested admit/preflight; invalidation before a nested call; location/unchanged-route/lifecycle/stop events during admission; clock/reader/validation exceptions; permanent lease retirement and later independent issuance; exact stop-state transitions; copied/stale diagnostics; request/attempt/event exhaustion and generation isolation.

Static forbidden-call scan of the changed boundary source/test returned **0 matches** for `makeTripWithStart`, `routeWithPriority`, `guideNewDestinations`, guidance start/stop, KNSDK search/detail, Opinet/provider calls, waypoint mutation, Fuel activation and `planning_dispatch=true`. MainActivity has no D-101/request-coordinator wiring. No backend source changed.

GitHub Actions run 35732700432 passed model-interpreter contracts, Android unit contracts, automatic debug compilation and artifact upload. Automatic artifact `ASRA-debug-v0.5.21`, ID `10695937662`, 48,569,886 bytes, digest `sha256:a6421df3d0a91c3e0a95d26df1601f2762d6e88233774305e829fc24f1b214fb`, is a workflow by-product only. No local APK, install or physical evidence was produced.

## Remaining boundary

D-101 proves only the tested offline synchronous ownership boundary. Trusted live observer-owner/lease integration, unique active-route authority, fake async operation/callback correlation, reviewed `SDK_REQUEST_MECHANICS_TEST_ONLY` route fixture, independent B/V objects, real SDK factory/route mechanics, current S/provider and physical/context evidence remain OPEN. ANY location update remains permanent invalidation. Fresh B is not active baseline; A-remain is non-arithmetic metadata. G6-ACTIVE OPEN; G6-EXEC OPEN; Fuel waypoint mutation/execution OFF.
