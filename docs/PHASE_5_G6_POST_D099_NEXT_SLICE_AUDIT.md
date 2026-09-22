# Phase 5 G6 — D-100 post-D-099 next-slice design / evidence audit

Date: 2026-09-22. Reviewed remote main: `be614d37d38321ac6c46983a556aed87d83a2202`, verified before edits. Documentation only; no implementation, tests, SDK execution, provider acquisition, APK or physical experiment.

## 1. Verdict and evidence reconciliation

Select **G: offline request-boundary transactional ownership hardening**, before live wiring, fake async planning expansion or real trip creation. The single earliest blocker is that the current boundary does not revalidate ownership across every reentrant seam through its final admission/preflight publication point. A stable observer bracket alone does not close that gap.

[D-099 provenance](PHASE_5_G6_D099_REQUEST_BOUNDARY_PROVENANCE.md), implementation `73b7bcec24d43ec1b6e7cafb8bfa2c02d7cd3ef3`, remains SOURCE / TEST / CI PASS **bounded to its executed cases**: D-099 19, D-093 16, D-094 15, D-095 26, D-097 24 and observer 21; combined 121 PASS / 0 FAIL; CI [35726662175](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35726662175) SUCCESS. No test was rerun here. D-093/D-094/D-095/D-097 prove their supported offline D/O/config/S mechanics; D-099 adds simulated-owner request issuance, immutable scalar binding, private reference lease, exact options, deadline, explicit invalidation/preflight/no-revival cases and zero dispatch. It does not establish universal reentrancy safety or live authority.

Preserve D-074/D-077/D-079/D-083/D-084/D-088/D-091 bounded physical PASS and earlier source/CI/artifact evidence. D-088 remains sticky app-local continuity loss, never durable SDK session identity. Version stays 0.5.21/code50. G6-ACTIVE/G6-EXEC OPEN; planning_dispatch=false; Fuel mutation/execution OFF.

### Static counterexamples, not newly executed test failures

Source anchors are `PlanningRequestBoundary.kt` methods `admit`, `preflight`, `retireCurrent`, `invalidateLocked` and `matchesRecordAndLease`; tests are `PlanningRequestBoundaryTest.kt`.

1. **Retirement inside preflight clock sampling:** preflight caches record/lease and checks current state, then invokes the injectable clock. Its event bracket starts after the first clock. After the final clock it checks time but never rechecks current lease/state/event sequence. A clock callback can invalidate ROUTE_CHECK and return an otherwise valid time; unchanged reads can still yield PREFLIGHT_VALID_DIAGNOSTIC_ONLY using the retired local lease. This trace applies at either clock seam. No dispatch exists, so this is a future-consumer hazard, not an executed route mutation.
2. **Nested issuance before publication:** from IDLE, outer admit allocates generation 1. A reader reenters admit once; inner generation 2 completes. `retireCurrent` did not advance invalidation while the outer attempt was unpublished. The outer unchanged bracket can then publish generation 1 over generation 2. Synchronized monitors are reentrant; serialization does not prevent this trace.
3. **Uncaught seam failure:** a thrown reader/clock exception during preflight escapes without guaranteed retirement. Restoring the seam can leave the request eligible again. Conversely, an obsolete preflight detecting a nested replacement can blindly invalidate the replacement through `invalidateLocked`. Failure handling must target the captured attempt.

Existing tests exercise reader-triggered invalidation, direct event invalidation, copied records, refs, deadlines and stable pairs; they do not cover these clock/nested-admission/throw paths. Preserve their PASS. Provenance's read-A → validation → read-B wording is broader than implementation order: actual admission reads A and B before adapter validation. This audit supplies the source-order clarification without rewriting historical evidence.

## 2. Remaining predicate matrix and ordered dependencies

| Predicate | Evidence now | Consequence |
|---|---|---|
| Supported copied D/O/config/S | Bounded offline adapter PASS | Reuse unchanged; no live/provider promotion |
| Private request survives all reentrant seams correctly | Counterexamples above; untested | **First dependency: harden existing no-dispatch boundary** |
| Real observer-owner/lease authority | Simulated D-099 reader only | Later internal integration, never caller-asserted authority |
| Unique active route | Current reader uses firstOrNull; no primary-order guarantee found | Later singleton-only admission or documented selector; reject ambiguity |
| Async operation correlation | No D-099 executor/states | Later fake-executor coordinator before any real factory/route call |
| Route-call suitable synthetic S | Existing toy fixture only | Separate fixture review required before execution |
| Current provider-native S | Not acquired | Not needed for offline work or strictly synthetic request mechanics |
| Independent B/V trip/config graphs | Not exercised | Later SDK-bound construction and alias/readback checks |
| Response selection and numerical pair | Not exercised | Later exact unique option match and bounded signed arithmetic |
| Same context / SDK atomicity | UNPROVEN | Block qualification; successful calls cannot close them |

Order: (1) selected transactional closure; (2) reassess then build offline fake-operation correlation on the hardened owner; (3) trusted live guard/lease integration and explicit route-fixture review before live mechanics; (4) separately authorized sequential SDK factory/config/route experiment; (5) claim-specific context/current-S/physical qualification. Steps after (1) are dependency analysis, not additional assigned tasks. Real object construction cannot bypass (1)–(3).

Live integration alone would carry the same owner bug forward. Fake callbacks expand reentrant paths before the foundational invariant is closed. Current S acquisition and fixture approval cannot repair ownership. Independent KNTrip construction adds an SDK boundary too early. Ambiguous active selection blocks that live case, but does not block or outrank this smaller offline repair.

## 3. Future trusted live owner and active route

`ActiveGuidanceObservationState` already serializes launch/binding, route/location/progress/lifecycle changes and capture with its own synchronized monitor. It privately owns pending/bound manifests/configuration and trip/route references. Use a minimal internal action-layer seam on **that same owner**, not a second unrelated lock or a public DTO whose BOUND fields are trusted. MainActivity supplies SDK getter/event adapters; it need not own request authority.

Under the owner, derive read A/read B, process/launch/bound/header lineage, continuous explicit-empty no-waypoint proof, exact trip and singleton route identity, complete D/config/options, copied primary-route O and separately labelled A-remain. Require current trip to equal the bound trip, exact references across reads, and agreement with private launch/config provenance. Guarded getters must run in the chosen navigation/main-thread serialization context; callback queues reenter the owner and revalidate after any queue hop. No queue hop is allowed between final live preflight and local submission. Hold no lock across an asynchronous wait. Local locking cannot freeze SDK internals: atomicity=UNPROVEN.

Create, validate and destroy a private ephemeral lease inside this owner/coordinator boundary. It holds observer owner token, exact active trip/selected route references and request relation only. No mutable SDK reference enters the immutable record, serialization or logs; no durable SDK ID is inferred. Invalidation/new issuance permanently destroys authority even if references or scalar values later return. Historical returned records remain observations, not capabilities. Do not reuse the observer's resettable prior-capture flag.

Current MainActivity reads `guidance.routesOnGuide?.firstOrNull()`. Official [KNGuidance reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuidance.html) documents current routes and retained values after guidance interruption, but does not establish list order as primary-route authority. It documents main-thread guidance delegates; this does not establish planning-completion thread semantics. Future live admission must reject zero/multiple routes and accept only an exactly bound singleton under continuous start evidence, unless a separately evidenced selector exists. This establishes a bounded unique-reference observation, not general primary-route semantics. Do not reinterpret firstOrNull as authority or alter ordinary navigation in this audit.

Bridge events currently forward to naviView before observation updates. A future request-invalidation pre-hook must retire authority under the owner before forwarding can reenter request publication; preserve existing UI forwarding. Route checks including unchanged values, lifecycle/start/stop/goal/config/progress/owner changes, **every location callback**, required-read errors, deadline and S/policy revisions invalidate. No stationary exception. SDK_NULL vias/passedVias remain globally UNKNOWN; narrow explicit-empty continuous binding with no contradictory stop observation only supports the no-waypoint scope.

## 4. Synthetic S and current S decision

**YES, a reviewed synthetic route fixture can precede current S, solely as SDK_REQUEST_MECHANICS_TEST_ONLY.** This is a scope decision, not approval of an existing fixture or authorization to call now. D-097's synthetic facility (KATEC 100,200), entrance/target (110,210), `SYNTHETIC-00123` and synthetic response-membership facts are toy values. Admission proves schema/reconstruction, not road-domain suitability; that fixture is **not approved for route calls as-is**. Do not claim its routability or manufacture a real provider ID.

A future fixture review must record explicit synthetic namespace/ID policy, coordinate system and range, independently supported target reconstruction including arrival/link constraints, justified test-road placement, and any applicable SDK rights/cost constraints. Review that a synthetic ID is supported for the chosen request; absent evidence, do not send it. No current/provider truth, station existence, valid entrance access, price/hours/fuel truth, recommendation or execution follows from route success. A supported coordinate-only synthetic target would require an explicit future mechanics-specific policy; do not silently pass it through the current provider-shaped adapter or relabel it CURRENT_MECHANICS_ONLY.

Current provider-native S before the first **pure synthetic** mechanics call: NO. Current S before this selected offline slice: NO. New provider evidence, physical evidence, and route/provider SDK execution for this slice: NO. Offline regression reconstruction uses the same pinned local classes as prior adapters; it does not authorize factory, routing, search or provider execution. For a later current-station claim, the scoped alternative remains one KNSDK Fuel-around OilSt(10)/Diesel response → exact selected station → one associated entrance guide → complete target projection under one acquisition key/current scalar record. No Opinet or Kakao REST addition is justified here.

## 5. SDK execution boundary and independent objects

Official [KNSDK factory reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) defines `makeTripWithStart(start, goal, vias, csId, completion(error, trip))`. The fourth nullable String is **csId**, not route configuration. This callback-bearing factory is the first chosen real planning boundary, before routeWithPriority. Treat completion as potentially asynchronous or synchronous/reentrant; the signature does not guarantee timing, thread, network absence or purity.

The [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) and pinned descriptors expose both a no-argument constructor and `(start, goal, vias, csId, transId)`. Thus claiming that only a factory exists would be false. Their presence does not prove an independently initialized, call-free planning trip with valid transaction semantics; do not invent transId or use constructors to bypass execution gates. Supported POI/config reconstruction is already boundedly tested; complete B/V trip construction is not selected as offline work. The reference exposes routeConfig/useMultiRoute and asynchronous routeWithPriority; setRouteConfig is documented as resetting the route, so it is not treated as a pure local setter.

Before any factory invocation require hardened private request/preflight, trusted live owner if claiming active-trip association, reviewed mechanics fixture/scope, finite deadline, callback correlation and approved execution context. Future independent B owns new O, new D, empty stops and new configuration/nested objects. V owns separate new O/S/D, a new one-item S list and independent configuration/nested objects. No mutable object is shared B↔V or with active guidance. Never mutate active KNTrip, start/stop guidance, insert a waypoint or reuse its configuration reference.

After each successful own-trip factory callback: validate correlation and non-aliasing → apply the independently reconstructed routeConfig → set exact useMultiRoute → read back complete config/options and start/goal/stops → final live preflight → routeWithPriority with bound priority/avoid. Readback error/mismatch rejects. Treat setters as SDK execution and possible reentrancy; revalidate between such seams. No config application before the returned trip is correlated and proven separate. Actual effects/round-trip behavior remain future evidence.

## 6. Deferred callback coordinator and sequential protocol

A fake-executor state machine is required **before** real calls, but after the smaller selected repair. Minimum states: IDLE, INPUT_ADMITTED, B_TRIP_CREATING, B_ROUTE_DISPATCHED, B_ROUTE_SUCCESS, V_TRIP_CREATING, V_ROUTE_DISPATCHED, PAIR_MECHANICS_COMPLETE and terminal INVALIDATED/FAILED with typed reasons. Trip-created/configuring can be a guarded transient transition; no public readiness state is needed.

Use a private request generation/owner, side B or V, operation nonce, expected state and once-only callback token. Install expected operation before invoking SDK. Capture the exact accepted returned trip reference privately; verify it differs from active trip and, for V, from B. On each callback under the owner recheck nonce/state, current generation/lease, deadline, live preflight and prior consumption before reading/advancing results. Null/error/alias/read failure becomes terminal; wrong/stale/duplicate callback is dropped without damaging a newer request. Invocation exceptions and a throw after a reentrant callback cannot advance twice or resurrect authority. No lock spans callback wait; any marshalling hop requires revalidation.

Retain sequential **B creation → B config/readback → B route/completion → V creation → V config/readback → V route/completion → final preflight**. Before starting each next operation, verify B still belongs to the same valid request. Reentrant callbacks must not cause accidental recursive dispatch before current invocation completion has been reconciled; a guarded pending-transition drain can defer the next operation, with another preflight at submission. Do not select concurrent B/V without evidence.

ANY location event may invalidate before B completes, even while physically stationary. Accept starvation/conservative failure. Drop later callbacks, do not start V, discard partial B and never auto-retry. A new user-authorized request must start with fresh admission; never refresh half a pair. Future fake tests must cover sync-before-return, duplicate/stale/wrong-side callbacks, new generation, exceptions, active/B/V aliasing, timeout and location invalidation at every stage. These are deferred tests, not part of the immediate slice.

## 7. Route response and numerical claim limits

Pinned route getters and the [KNRoute reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) expose priority, avoidOptions, totalDist as Int metres and totalTime as Int seconds. Future mechanics selection requires exactly one route whose typed priority and avoidOptions equal the requested values. Inspect the entire response; null/unknown/unreadable required fields, zero matches or multiple matches fail closed. No first/shortest/fastest fallback, even when useMultiRoute=false. Field correspondence proves requested-option matching only, not effective server defaults or current active-route identity.

After both unique selected results and final preflight succeed under one request, nonnegative valid totals may be widened to Long **before** checked signed subtraction: V.totalDist − B.totalDist and V.totalTime − B.totalTime. Preserve a negative result. Output only FRESH_PLAN_PAIR_DIAGNOSTIC_ONLY / SAME_CONTEXT_UNPROVEN with units and generation; no actual detour, additional driving burden, ranking, threshold or recommendation claim.

Fresh B is newly computed O→D, never the current SDK active remaining path A. A-remain stays SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY metadata; it is not an operand, denominator or fallback. Neither sequential timing nor matching options proves same traffic data revision, map/routing engine revision, departure epoch, server-effective defaults or directional origin context. Heading/time/accuracy remain UNKNOWN; copied position is not heading/carriageway qualification. These gaps permit strictly bounded mechanics probing after its prerequisites, but block comparative interpretation. App-local generations/locks/stable brackets never establish SDK atomicity.

## 8. Exact minimum selected implementation and tests

Next slice is confined to `PlanningRequestBoundary.kt`, its focused tests and necessary provenance/status/handoff documentation. No MainActivity/observer wiring, new executor, callback state machine, synthetic route-fixture policy, KNTrip construction or route/provider call.

1. Establish an exclusive in-flight operation/attempt token **before the first external clock/reader seam**. Reject nested admit/preflight without mutating the outer/current request. Explicit invalidation must remain possible while an operation is in flight. Clear the operation guard in finally; ordinary later issuance still retires the old lease. Generation and invalidation exhaustion must fail closed, never wrap or become an undetectable saturated event.
2. Capture request/lease/state/event ownership before seams; after every external seam and immediately before publishing admission or VALID, require the same live attempt and nonterminal request. Clock checks must not hide invalidation before the event bracket. Failures retire only their own attempt and cannot destroy a newer request. Catch expected reader/clock failures and return typed terminal/rejection output; restored values cannot revive the retired handle. Do not catch fatal VM failures merely to claim recovery.
3. Keep existing deep scalar/reference, D/O/config/S admission and strict options. Put reconstruction/validation inside the two-read issuance bracket, then compare frozen A/B and final ownership. Bind preflight to retained no-waypoint read states/counts as well as its predicate (SDK_NULL↔VALUE-empty changes must not silently retain exact-record authority). S remains the frozen test fixture; no new live S reader or currentness claim. Explicit S revision invalidates.
4. Diagnostic eligibility must require current private ownership/state, not merely a retained non-null record. Distinguish historical captured facts from currently bound/valid flags; stale result copies never authorize anything. All output retains planning_dispatch=false and Fuel OFF.

Minimum future tests (not run in D-100):

| Case group | Required assertion |
|---|---|
| Clock reentrancy | Invalidate at both admission and both preflight clock seams; never publish stale ADMITTED/VALID; no restoration revival |
| Reader/nested operation | Reenter admit/preflight at each read and clock; nested rejection has no outer mutation or generation regression; explicit invalidation still terminates |
| Exception handling | Throw at each clock/read seam; typed fail-closed result, private lease retired, no later revival; subsequent independent request can work |
| Ownership targeting | Old handle/copied record/replacement generation cannot pass or invalidate a newer accepted request; exhaustion is terminal |
| Exact bracket/record | Change refs/lineage/D/O/config/options during validation/read B; reject. SDK_NULL↔empty stop-read transition cannot retain old exact binding; S revision invalidates |
| Diagnostics and no authority | Invalidated/failed status does not report current binding/deadline eligibility; returned records stay scalar and historical |
| Boundary preservation | Every location (including identical stationary), route/progress/lifecycle event remains terminal; zero dispatch/provider hooks, no MainActivity wiring, no active mutation |
| Regression | Run focused new cases plus prior D-099 19, D-093 16, D-094 15, D-095 26, D-097 24 and observer 21; report actual counts, not assumed 121 |

No physical test is needed for this slice. Later real SDK mechanics would need a separately authorized bounded live experiment, including invalidation before callback and proof that partial B never launches V; successful completion is not promised under location callbacks. This audit schedules no physical task.

## 9. Evidence provenance and open outcome

Read plans/handoff, D-099 source/tests/provenance, D-098, D-092 §§7–10, D-096 §§8–12, D-097/D-093/D-094/D-095, detour/identity/operating/cloud contracts, decisions/status and current observer/navigation in the prescribed order. Inspected the pinned 1.12.8-hotfix02 classes.jar statically (SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`); constructor, trip config/options/route and guidance/route getter descriptors agree with the relevant public surfaces above. Public reference pages were accessed 2026-09-22 and are rolling pages, not asserted to be archived 1.12.8 documentation. No classes were loaded or methods executed for this audit. Reviewed source/test and edited-document mirror hashes match remote blobs; an unrelated stale local v0.5.21 provenance mirror is excluded from the commit.

After the selected future repair, live owner/lease/route selection, fake async protocol, route-fixture approval, actual B/V mechanics, provider/current-station and physical/context qualification remain OPEN. Same-context and atomicity remain UNPROVEN; durable SDK session identity is not established. G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel waypoint mutation/execution OFF. CURRENT_HANDOFF owns exactly one active successor.
