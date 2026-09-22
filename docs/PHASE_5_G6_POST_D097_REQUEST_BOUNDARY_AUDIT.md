# Phase 5 G6 — Post-D-097 request-boundary design / evidence audit

Date: 2026-09-22  
Decision: D-098 — DOCUMENTATION ONLY; implementation and tests NOT RUN  
Reviewed remote main: `6d3a74c20aab257a0a60e4de5825c6454278262f`  
Preserved implementation: `000e96d7d0481a806b56d1b68cc61dd61e0cfebd`, v0.5.21/code50

## 1. Verdict and single earliest blocker

The single earliest blocker is **absence of an observer-bound, privately issued APP_LOCAL request record and permanent per-request invalidation owner**. Individually reconstructible D/O/config and offline admitted S are not a jointly current request. Select next-slice **A: guarded planning-input / request-generation / preflight / invalidation state machine, NO route dispatch** (candidate C in the prerequisite comparison).

Current S required before this slice: **NO**. New provider evidence before this slice: **NO**. Physical evidence before this slice: **NO**. Existing complete synthetic S can exercise this offline boundary; the incomplete archive remains a rejection fixture. No fixture receives currentness or call authorization from this decision.

| Candidate prerequisite | Decision from evidence |
|---|---|
| A — current provider-native S acquisition | Needed for a claim about a current station, not for offline ownership/invalidation tests. Acquisition alone cannot bind current O/D/config or stop stale callbacks. Not earliest. |
| B — explicit complete test-only S planning fixture | D-097 already supplies a complete synthetic admission fixture for offline tests. A route experiment needs separately reviewed fixture content and call permission, but neither is needed to implement the no-dispatch boundary. Not a separate next slice. |
| C — guarded immutable APP_LOCAL request boundary | Selected. Needed regardless of eventual synthetic versus current S. Current observer/adapters do not issue such a request or own its irreversible death. |
| D — smaller prerequisite | Deep freezing, option admission, trusted construction and reference checks are inseparable parts of that boundary, not a reason to repeat D/O/config/S or first collect provider evidence. |

No Android/backend change, test/SDK execution, B/V object creation, provider/route/search call, APK, physical work, AWS/secret access or guidance/Fuel change is authorized or performed by this audit.

## 2. Evidence reconciliation and remaining predicate matrix

| Evidence | Prepared / preserved | Not established |
|---|---|---|
| D-074 | One Fuel-around OilSt(10)/Diesel result: exact sample, one associated entrance, converted target preserves entrance/ID/empty RPFlag | Global identity/entrance coverage; current S; destinationType/indoor not recorded |
| D-077 | That sample's route goal coordinate/ID preserved, 1045 m / 291 s, no guidance start | Complete supported target reconstruction, legal/directional access or current active lineage |
| D-079 | Fixed synthetic O→D and O→S→D, final D/one via preserved; 2088/2847 m, 554/752 s | Current active baseline; shared context; independent B/V ownership under the new contract |
| D-083/D-084/D-088/D-091 | Bounded physical observation, stop rejection, sticky lifecycle loss, complete no-waypoint envelope | Durable SDK identity, atomic snapshot, dispatch authorization |
| D-093 — 16 PASS | Supported D projection → new KNPOI → exact round-trip; null RPFlag refused | Hidden arrival/link equivalence; live request admission |
| D-094 — 15 PASS | Copied primary-route Double O → bounded Int representation, ties-even policy | Heading, direction, carriageway, measurement time/accuracy/freshness |
| D-095 — 26 PASS | Independent supported configuration/nested reconstruction and exact round-trip | Required request options necessarily complete; server-effective defaults/overrides |
| D-097 — 24 PASS | Exact offline scope/identity/entrance/product/target admission; scalar retained result | Authenticated provider facts, current S, unforgeable request capability |
| Observer — 21 PASS | Local continuity/counter behavior in its tested observation scope | A single request lifetime spanning construction/callback/publication |
| Combined 102 PASS / CI 35719850565 SUCCESS | Prior bounded source/test/CI evidence preserved, not rerun here | Integrated B/V safety or new physical PASS |

D-074's one exact match was among 30 returned items with around_end=false; it is not global uniqueness. D-074, D-077 and D-079 are separate experiments, not a reconstructed shared provider generation. Historical destinationType/indoor stays NOT_RECORDED and rejects as S_TARGET_EXTENSION_UNSUPPORTED. The positive D-097 fixture is synthetic, not a repaired observation.

| Remaining predicate | Status / dependency |
|---|---|
| Guarded joint input, private request issuance, deadline, irreversible invalidation | **Earliest; unimplemented** |
| Current S acquisition | Deferred for current-station scope, not next-slice blocker |
| Explicit synthetic fixture admission | Available offline only; no live dispatch capability |
| Independent B/V graphs and exact callback correlation | Deferred until request boundary exists |
| Async response/shape/option selection and pair mechanics | Deferred; no route call now |
| Active remaining-path equivalence and same provider context | OPEN; interpretation blocker, not offline mechanics blocker |
| SDK atomicity | UNPROVEN, even after serialized app-local checks |
| Production access/rights/privacy/cost/reachability/claim evidence, confirmation/mutation/recovery | OPEN as applicable; no execution authority |

## 3. Current source findings and provenance

Read MASTER → PHASE MODEL PLAN → current handoff; its single task agrees with this audit. Reconciled D-092 §§7–10, D-096 §§8–12, D-097/D-093/D-094/D-095 provenance, D-074/D-077/D-079 evidence, detour/identity/operating/cloud contracts, decisions/status, adapters/tests and observer/navigation source. The following local reads were matched to the exact remote tree's Git blob hashes:

| File under Android package | Blob SHA |
|---|---|
| action/ActiveGuidanceSnapshot.kt | `2d54ea8bb358e51722823dc7aa336cde556a7b22` |
| action/SupportedDestinationReconstruction.kt | `a47f7e26b541f1064fb37107cf5e7674a64eadf0` |
| action/PrimaryRouteOriginConversion.kt | `940a14c0341a7541fd3a9836c69a830880d534ba` |
| action/RouteConfigurationReconstruction.kt | `0c599eaef7b4aa448a53c2322faaa4ccdbe55c6e` |
| action/FuelStationEvidenceAdmission.kt | `c259aa9245b26d76f3188a4e6e4efa7e5aa58695` |
| MainActivity.kt | `9de2be10bf020c3bb58ef4e6f28fedd3c089f0bb` |

All five corresponding test blobs also matched the reviewed tree. No AGENTS.md was present in that tree. Findings are static, not newly executed failures:

- `capture()` can clear `priorCaptureInvalidated`; `hasInvalidatedSnapshot()==false` cannot validate an earlier request. The exact retained header and per-request terminal state must govern.
- Envelope omits some SnapshotResult admission facts (BOUND/START_BOUND/bound generation/no-waypoint basis). Public data classes and caller-supplied status strings are not issuer capabilities.
- Two-read `valueProjection()` compares goal/stops/config, not trip/route reference identity. Compare both references across both reads and with the bound lease, including equal-value replacements.
- Observer methods are individually synchronized; there is no composite request admission→preflight→submission transaction or request owner today.
- D-095 deliberately permits successful config reconstruction with incomplete priority/avoid/useMultiRoute evidence (its request-binding test explicitly covers this). A future joint record must separately require and type-check those options.
- D-093/D-095 return mutable newly constructed SDK objects. Use them temporarily to verify round-trip, then discard them before retaining the scalar request. Never put those result wrappers into the record.
- D-097 public admission/result constructors, copied `List<String>` references and carried version strings are offline data, not sealed authority. `map` separates source lists but does not establish a non-mutable exposed collection. Its test checks source-list mutation independence, not an immutable request capability. The new factory must privately freeze owned copies, validate supported SDK/policy/fixture identity, rerun admission from evidence and never trust a supplied ADMITTED result. Preserve D-097 bounded PASS; do not claim it already tested these consumer obligations.
- Existing fixed probe shares start/final objects and uses `first()` on route results. It must not be reused unchanged. Ordinary-navigation behavior is not altered by this audit.

## 4. Exact retained record and trust boundary

One dedicated coordinator owns issuance, current request generation and terminal invalidation. The observer remains the authority for its bounded launch/start lineage, not a planner. The coordinator accepts an internal guarded observer read/check port plus explicit test context; no public `envelope + admitted=true` or imported `FuelStationAdmission` creates a usable lease.

| Retained scalar component | Minimum admission / binding |
|---|---|
| Schema/policy/pin | Explicit supported boundary version, SDK pin, D/O/config/S policy versions and approved fixture definition/version; exact checks, not unchecked labels |
| Local lineage | processEpoch, launchGeneration, boundGuidanceGeneration, guidanceEpoch, observationGeneration, routeEpoch, locationSequence, progressSequence, lifecycleEpoch; all APP_LOCAL |
| No-waypoint basis | BOUND + START_BOUND + observed matching start, no pending launch; launch explicitly empty; both current vias/passedVias readable empty or SDK_NULL with no contradiction |
| D | Exact admitted supported target: Int x/y, nullable ID states, exact VALUE RPFlag, exact typed destination/link-filter tokens, SDK_NULL indoor; matches launch/current |
| O | Source primary-route Double pair, converted Int pair, errors and KATEC_DOUBLE_TO_INT_TIES_EVEN_V1; never device raw GPS or D-079 synthetic O substituted for active O |
| Configuration/options | Full admitted scalar top/nested projection, read states, nullable distinctions, start/current equality; VALUE priority/avoid/useMultiRoute, exact unique pinned priority mapping and supported avoid-bit validation without guessed numeric constants |
| S | Privately frozen full test evidence plus admitted target, namespace/intent/result/guide/product association, scope/source/validity, observation and fixture references, SDK/policy versions; no scope upgrade |
| Request | New coordinator-issued monotonic request generation, process/clock epoch, creation and finite deadline, explicit diagnostic purpose |
| A-remain attachment | Original read states/values/unavailability and capture/header/time provenance only, SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY; not a numeric input to planning/comparison |

The record retains only immutable scalars and deeply owned non-mutable collections; no KNPOI/KNTrip/KNRoute/location/config/provider object, mutable result wrapper, caller-owned list, SDK closure or active reference. A-remain may be unavailable without blocking mechanics; it is never replaced with zero. Actual required input read failures do block. Preserve null/empty distinctions; reject unknown required enums/options, unsupported bits and extensions instead of inventing defaults. Exact supported-bit handling must use pinned typed values and focused tests, not today's arbitrary integer merely because it fits Int.

The separate private ephemeral lease retains exact active trip and route references only for `===` checks against both guarded reads and the observer's bound association. References are never serialized, logged, hashed as authority, used to mutate guidance, or described as durable SDK identities. Clear them on terminal retirement; delayed callbacks must not retain active objects to regain authority. Scalar record lifetime alone never implies current validity.

## 5. Serialization, final preflight and permanent invalidation

Choose a **dedicated small request coordinator with an observer-owned shared serialization boundary**, not additional planner states in the existing snapshot flag. For the no-dispatch implementation, an internal observer seam can run guarded reads and lease checks under the same observer monitor already used by its synchronized mutators. Coordinator transitions use that same guard, with one documented lock order and no second competing lock. Inject reader/clock in tests; do not wire MainActivity or a real SDK reader yet. Arbitrary public snapshots are not accepted as current capabilities. Test handles remain explicitly test-only and cannot be exported into live scope.

Future integration must route all request transitions and relevant observer events through that owner, including existing off-thread launch/trip completions. Preserve navigation/audio delegate forwarding. A UI post alone does not freeze SDK state. Do not defer/drop observer invalidations while a route is in flight. Do not hold the guard over async waiting or block the main thread; guard only synchronous checks/state changes/local submission. Synchronous/reentrant completion must also be safe: mark expected operation before invoking it, and recheck before the next action.

Final preflight checks the whole record against fresh guarded reads: BOUND/START_BOUND/matching start, same process/launch/bound guidance/header, exact same active trip and route references across both reads and lease, exact D/launch target, strict no-stop predicate, same route epoch/progress/ANY-location/lifecycle/observation sequence, same primary O, full config/options matching start and record, same S evidence/scope/fixture policy, current coordinator request generation, no terminal state and `now < deadline` in the same clock epoch. Required getter failures, missing route or ambiguous active-route selection reject. Recheck before each future trip creation, each config/option application and route submission, every completion and publication. No suspension/queue hop between final preflight and its local submission. Never recapture just one side to refresh a pair.

| Event | Request consequence |
|---|---|
| Lifecycle gap, stop/end, reset/process change, new launch, trip replacement | Permanent INVALIDATED with reason; resumed observations cannot restore it |
| Target change, nonempty/unreadable stops, config/options mismatch | Permanent INVALIDATED; no target normalization or silent rebind |
| Route check (even unchanged), change/update/out-of-route, progress update | Permanent INVALIDATED, regardless of equal values/key |
| ANY location event, including identical parked coordinate; observation-generation change | Permanent INVALIDATED; no movement threshold or stationary exemption |
| New request, changed S acquisition/fixture/scope/policy, clock discontinuity, timeout | Retire old request permanently; new issuance cannot inherit old side results |
| Request/constructor error, partial/null/empty route, ambiguous response, shape/round-trip mismatch | Terminal FAILED (equally non-recoverable for that request), discard pair eligibility |

After failure/invalidation, callbacks are dropped and no pair is published. No automatic retry, grace period, generation reuse, stop-guidance cancellation or restored eligibility from a new capture. A later explicit request starts from entirely new admission. If completed diagnostic data remains in memory, label it historical/unusable immediately upon a later invalidation and remove any current-pair eligibility.

## 6. Synthetic versus current S and future call boundary

| Use | Synthetic usable? | Exact meaning |
|---|---|---|
| Offline scalar admission / object construction / no-dispatch state tests | **YES now** | Complete explicit synthetic fixture, test-source only, no real provider/entrance/currentness assertion |
| Actual later KNSDK route mechanics request | **YES conditionally, not authorized now** | A separately authorized debug/test experiment with explicitly reviewed complete fixture, guarded request and independent objects; measures only submission/response/reconstruction mechanics for supplied values |
| Current/live station mechanics or production Fuel | **NO** | Synthetic cannot satisfy CURRENT_MECHANICS_ONLY or authenticate station/entrance/product facts |

The existing `SYNTHETIC-00123`/toy-coordinate fixture is not claimed routeable or an approved network payload. No synthetic provider ID/guide booleans may be reported as real. A later route work must explicitly approve exact fixture content and its SDK-input use, data/rights/cost scope and separate call authorization; unsupported payload or SDK error fails closed. Filling archive omissions creates a new synthetic fixture, never completes historical measurement. Do not change D-097's current/production rejection to dispatch synthetic input through that path.

Current S is not required before the chosen next slice. If a later experiment instead requires current-station scope, one future separately authorized acquisition is sufficient as the minimum definition: one bounded KNSDK Fuel-around OilSt(10)/Diesel response, one exact intended namespaced station and its single associated guide, facility/guide/converted-target/query copied together including destinationType and indoor state, complete target round-trip and local process/acquisition/receipt/request binding. Copy provider revision/as-of only if actually supplied; otherwise UNKNOWN. Reject missing/mixed/ambiguous facts. This is not a next task or a call performed here; do not add detail/search/Opinet fallbacks. Current-provider trust requires its own trusted capture adapter, not relabelled test facts.

Hours/price/access UNKNOWN neither block offline mechanics nor become positive claims. D-041/D-045 claim-dependent operating applicability and qualified-negative/conflict holds remain. Synthetic success is not legal/privacy/commercial clearance, stock/open/FEATURE_MATCH evidence, ranking or navigation authority.

## 7. Deferred B/V protocol, ordering and ownership

Choose **sequential async B then V, with serialized app-local transitions and a preflight at each boundary** as the initial conservative protocol. B creation → verify/apply own config/options → B route completion accepted → V creation → verify/apply own config/options → V route completion accepted → final recheck. Do not wait synchronously under the guard. This uses the existing bounded sequential precedent without asserting provider concurrency or shared transaction semantics. Back-to-back concurrent requests are not selected; no paired snapshot API was established in the inspected public surfaces. Short synchronous checks reduce only local race exposure, not the route completion window or provider-context gap.

ANY location/progress updates can invalidate B before V even while parked, potentially preventing every pair from completing. Accept that conservative outcome. Do not suppress location callbacks, stop guidance, increase tolerances, recapture only V or repeat until PASS. Usability remains unproven; if evidence later shows starvation, a separately documented provider paired surface or a new design audit is needed, not a hidden weakening of this contract.

B owns new O/start POI+position, new D+position, own explicit empty stop list, own full config and present nested objects, own KNTrip and callback bookkeeping. V independently owns new O/start, new D (B.D !== V.D), one new S+position at via index 0, own one-item list, own config/nested objects, own KNTrip/bookkeeping. B has no S object. Immutable scalar values may be shared; mutable instances cannot. Neither side receives active objects. Check no cross-side/active aliasing and exact supported O/D/S/config/options and B-empty/V-single-stop/final-D shape after creation, before routing and after completion. SDK aliasing or substitution rejects. This establishes bounded supported-field preservation, not undocumented internal isolation/hidden arrival equivalence.

Do not use makeTripWithStart's fourth nullable String as config: it is csId. Future own-trip configuration application must use the pinned documented API and read back exact projection before routing; it must never target active trip or shared SDK configuration. No configuration setter or trip is exercised in the next no-dispatch slice.

## 8. Response selection, state vocabulary and callbacks

Immediate no-dispatch implementation needs only **IDLE, INPUT_ADMITTED, INPUT_REJECTED_<reason>, INVALIDATED_<reason>**. INPUT_ADMITTED is offline diagnostic admission, not an execution/dispatch token. Model async observer/new-request/timeout events with fake readers and clocks; do not implement route adapters just to populate route states.

Deferred real mechanics needs B_CREATING → B_DISPATCHED → B_SUCCESS → V_CREATING → V_DISPATCHED → V_SUCCESS → PAIR_MECHANICS_COMPLETE, plus terminal FAILED_<reason>/INVALIDATED_<reason>. Creation states distinguish asynchronous makeTrip completions from route completions. No G6_ACTIVE_READY, RECOMMENDATION_READY or EXECUTION_READY vocabulary.

Every future callback must match the private current request generation, process/lease, expected side and operation nonce, expected transition and exact owned planning-trip reference, with unchanged observer lineage/input/S, deadline and nonterminal state. At creation completion there is not yet an expected trip: match the issuance nonce/side/state, reject null/error/active-or-other-side alias, verify shape, then bind the returned trip exactly once; route completion is accepted only for that bound trip/closure. Copy allowed response scalars under guarded acceptance; do not retain mutable callback lists as final results. Revalidate immediately before publication.

Duplicate callbacks are **first accepted completion wins, subsequent duplicates dropped without replacing any state/value**. Wrong-side/wrong-operation/out-of-order callbacks cannot advance state. Stale-generation callbacks are dropped without damaging the newer request. A correctly correlated expected callback with invalid response fails that request permanently. A callback cannot resurrect a terminal request even if its values happen to match.

Multi-route policy: preserve copied useMultiRoute, do not silently turn it off. Validate the entire response list for required readable/non-null shape, then require **exactly one** route matching the exact requested typed priority and avoid options. Zero matches, multiple matches, unreadable priority/options or otherwise unresolved correspondence → AMBIGUOUS_ROUTE_RESPONSE (or precise missing/mismatch rejection), no arbitrary first/shortest/fastest fallback. Even a singleton must match. Distinct nonmatching alternatives may be ignored only after unambiguous matching and required response validity; partial/malformed responses reject. Selection demonstrates local requested-option correspondence only, not full server-effective settings or context. Existing probe `first()` is not this contract.

## 9. Official/pinned evidence and numerical non-claims

Public rolling references rechecked 2026-09-22 (not immutable version archives): [KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html), [KNRoute](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html), [KNSDK](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html), [KNGuidance](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuidance.html). The pinned classes.jar SHA-256 was independently rechecked as `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`; static class descriptors corroborate public routeWithPriority Function2/list completion, routeConfig and useMultiRoute access, route priority/avoid/totals and typed avoid options. No SDK execution or upgrade. Local javap was unavailable; no claim of new constructor execution or full bytecode behavioral proof.

KNTrip documents asynchronous routing with an error and route-list completion, mutable routeConfig/useMultiRoute, and remainDist/remainTime in metres/seconds. KNSDK documents async trip creation with csId. KNRoute exposes priority/avoid and full-route distance/time. These surfaces support a future separate-object mechanics protocol, not a shared B/V traffic transaction. KNGuidance documents relevant guide delegates on the main thread and warns routesOnGuide can retain last information after interruption. Its list alone does not establish a unique active primary route: future guarded integration must prove its route selection or reject ambiguity, not inherit `firstOrNull()` as new authority. Existing physical observation PASS is not reopened.

| Quantity / missing context | Permitted interpretation |
|---|---|
| A-remain | SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY, separate group and original provenance; A_UNCOMPARABLE_TO_FRESH_PLANS |
| Fresh B O→D | New plan, never current active remaining path/baseline |
| Fresh V O→S→D | New plan with one test stop, not a qualified detour |
| Signed V-B | Only after valid same-request pair/final recheck: FRESH_PLAN_PAIR_DIAGNOSTIC_ONLY + SAME_CONTEXT_UNPROVEN; checked widened arithmetic from available nonnegative totals; preserve negative delta, no clamp/absolute value/rank/recommendation |
| Traffic model/data revision | Applicable common revision not established |
| Map/routing engine revision | Per-calculation equality missing; package pin/local map version is insufficient |
| Departure epoch/semantics | Shared departure control not established; adjacent calls are insufficient |
| Effective server settings | Full applied defaults/overrides unknown despite copied request equality |
| Origin direction/context | Qualified heading/carriageway/link/time/accuracy absent; coordinate-copy success is insufficient |
| Active-path equivalence | No proof A remaining path equals fresh B; no V-A, B-A, percentage-vs-A or actual-detour claim |

These gaps permit conditional mechanics development but block interpretation/qualification. APP_LOCAL serialization, stable two-read brackets and generation binding leave **atomicity=UNPROVEN**. Never claim all SDK/internal updates were observed atomically.

Require caller/test-supplied positive finite monotonic engineering budget, explicit units/clock epoch, overflow-safe deadline and `now >= deadline` expiry at every check. Reject absent/invalid budget, backwards clock or epoch discontinuity. A scheduled timeout may release resources, but delayed timeout delivery cannot extend eligibility. No default duration or provider TTL is invented; extending the budget does not suppress event invalidation or prove source freshness.

## 10. Exact minimum successor and tests — NOT RUN

**GPT-5.6 Sol / Medium: implement only the no-dispatch guarded APP_LOCAL input/request coordinator and focused offline tests.** New action-layer scalar record/private factory/coordinator, minimal internal read-only observer guard seam if necessary, test-only reader/clock/fixture helpers and necessary provenance/status/handoff. Preserve existing capture semantics, D/O/config/S adapters and delegate forwarding. No MainActivity/UI wiring, real provider acquisition/SDK observation, KNTrip/B/V construction, route/config application, backend change, version bump, local APK or physical test. Temporary D/S KNPOI and config construction solely through existing offline reconstruction adapters is permitted for admission checks; discard them, no retained SDK objects. Fixtures remain test-source only, default/current/live entry rejects.

Minimum tests for that one slice:

1. Positive complete synthetic S + guarded simulated continuous explicit-empty observer + exact D/O/config/options → INPUT_ADMITTED with all bound fields, no SDK references and all dispatch/execution flags false. Historical omitted fields still reject; default/current/production scope and manufactured ADMITTED objects cannot bypass the factory.
2. Required read-state matrix, D mismatch/null-RPFlag/extension, O finite/range/policy, config nested/round-trip, incomplete/unknown priority/unsupported avoid bits/useMultiRoute and unsupported SDK/policy/fixture versions reject. Invoke existing D/O/config/S adapters rather than trusting their public result constructors.
3. Deep ownership: mutate original and returned collection views/casts where possible, nested evidence and external DTO copies; admitted internal values cannot change. No mutable SDK object leaks. No scope/version change through data-class copy can obtain a new valid lease.
4. Both-read trip/route reference changes with identical scalars, header change between reads, missing/multiple unresolved active routes, nonempty/error stops, absent continuity/START_BOUND/pending launch and mixed envelope/result headers reject. SDK_NULL stops admitted only with independent explicit-empty continuous launch proof.
5. Table-driven every §5 invalidation event, including identical-coordinate location, unchanged route check, repeated capture clearing global invalidation, resumed observations and restored original values: old request never becomes valid. New request supersedes old permanently; changing one component never refreshes one side.
6. Fake clock: absent/zero/negative/overflow budget, just-before/exact/after deadline, backwards time/clock epoch, delayed timeout delivery. No grace or provider-TTL assertion.
7. Shared-owner interleaving/reentrancy tests at admission/preflight: observer changes cannot slip between accepted reads and local check completion. Private lease identity and same-request check reject wrong-owner/stale handles. No network wait or real dispatch hook exists.
8. Sanitized diagnostics exclude coordinates/IDs/flags/raw exceptions; retain test scope, SAME_CONTEXT_UNPROVEN, atomicity UNPROVEN and zero planning/Fuel authority. A-remain can be unavailable and is never an arithmetic operand; no pair totals or recommendation are produced.
9. Focused coordinator tests plus unchanged D-093/D-094/D-095/D-097/observer regressions; static zero KNTrip/makeTrip/route/search/provider/guidance/waypoint dispatch in new boundary files and no MainActivity wiring. No new PASS count is predicted here.

Deferred callback/route tests (not part of immediate implementation): every §8 acceptance/duplicate/order/terminal rule, B-success then invalid V, cross-generation results, complete independent SDK graphs, shape checks after both async stages, ambiguous routes and signed checked V-B. These require separately authorized planning work; offline next-slice PASS must not be reported as their completion.

Minimum physical test for the selected slice: **none**. Later, only after separately approved integration/artifact/call scope, one safely stationary foreground legitimate no-waypoint session and one manual diagnostic attempt may record success OR conservative invalidation with active guidance untouched. No repeat-to-force-PASS, suppressed updates or D-088 reopening. This later protocol is not the active next task.

## 11. Ordered dependency chain and open state afterward

1. Preserved bounded observation plus D/O/config/S offline mechanics.
2. **Next only:** no-dispatch guarded record, owner, preflight and irreversible invalidation tests under §10.
3. Deferred trusted live observer integration and explicitly authorized complete synthetic fixture OR current-S acquisition for its own claim scope; independent B/V construction/config attachment and callback/response mechanics.
4. Deferred authorized route calls and bounded safely stationary artifact/physical evidence; success not guaranteed under ANY-location invalidation.
5. Separate provider-context/active-path/access/production evidence before interpretation; confirmation/mutation/recovery qualifications before execution.

The chain is not permission to perform steps 3–5. After step 2, real callback integration/dispatch, current S, B/V mechanics/physical evidence, same-context, durable SDK identity, hidden arrival equivalence, global null-stop and multi-stop semantics, heading/time/accuracy, atomicity and applicable production/execution obligations remain OPEN/UNKNOWN.

G6-ACTIVE **OPEN**. G6-EXEC **OPEN**. planning_dispatch=false. Fuel waypoint mutation **OFF**. Fuel execution **OFF**. All prior bounded PASS unchanged. Only this audit and necessary detour/decision/status/handoff pointers change; stop after documentation commit.
