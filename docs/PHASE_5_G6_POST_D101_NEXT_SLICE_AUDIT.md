# Phase 5 G6 — D-102 post-D-101 next-slice design / evidence audit

Date: 2026-09-22. Remote main verified before edits: `572bf866ba7116cfb2475c251e485e9ae0591412`. **AUDIT / DOCUMENTATION COMPLETE; implementation and tests NOT RUN.** Version remains 0.5.21/code50.

## 1. Verdict and evidence reconciliation

Select exactly **A: offline fake-executor async planning-operation / callback coordinator only**. The single earliest remaining blocker is **absence of private operation ownership and once-only completion reconciliation spanning issuance through delayed callback acceptance**. D-101's synchronous Attempt is released in `finally`; it cannot authorize a later completion. Close this protocol offline before the first real SDK factory call. Trusted live integration, routeable fixture review and current S do not repair or need to precede this protocol.

| Evidence | Preserved bounded result | Limit |
|---|---|---|
| D-099 | Private scalar request, simulated guarded owner/lease, deadline, admission/preflight and irreversible event invalidation; 19 focused / 121 combined PASS | No async operation owner; D-100 found reentrant seam gaps outside executed cases |
| D-100 | Design audit identified stale final positive publication, nested replacement and untargeted exception hazards; §8 selected smaller synchronous repair | No implementation or new PASS |
| D-101 | Exclusive attempt before injected seams; exact post-seam/final ownership checks; nested rejection; effective explicit invalidation; targeted exceptions; exact stop states/counts; isolation/exhaustion and detached diagnostics | OFFLINE_SYNTHETIC_TEST and tested synchronous/injected-seam scope only |
| D-101 verification | Implementation `62e282238830a547f8b951eac4aeab8be836c977`; 29 focused = preserved 19 + new 10; D-093 16, D-094 15, D-095 26, D-097 24, observer 21; combined **131 PASS / 0 FAIL** | Historical executed evidence, not tests rerun by D-102 |
| CI 35732700432 | Remote run rechecked: completed/success at exact D-101 implementation head | Source/test/build evidence only, no real planning or physical PASS |
| D-074/D-077/D-079/D-083/D-084/D-088/D-091 and earlier CI/artifacts | All bounded PASS preserved | No reopening or expansion; D-088 is sticky app-local continuity, not durable SDK session identity |

Source review confirms `inFlightAttempt` ends at admission/preflight return, no executor/callback states exist, and live/default admission still rejects. `PlanningRequestHandle` plus exact retained-record identity and private lease, not a caller generation, govern preflight. D-101 source compares stop states/counts exactly; its added stop test exercises null-to-empty changes in each stop field, not an exhaustive bidirectional matrix. Existing tests are bounded examples, not a proof of all schedules, async ordering or SDK threads. No further concrete prerequisite ahead of fake operation ownership was established by this audit.

D-101 does **not** prove real observer ownership, real active trip/route lease, asynchronous ownership, once-only SDK delivery, callback timing/queue, KNTrip construction, returned-trip configuration, routing, response correlation, routeable fixture, current S or physical mechanics. Positive boundary results remain INPUT_ADMITTED / PREFLIGHT_VALID_DIAGNOSTIC_ONLY. The next slice adds only fake protocol evidence.

## 2. Remaining predicate matrix and dependency order

| Predicate / candidate | Current status | Priority consequence |
|---|---|---|
| Supported D/O/config/S and synchronous request owner | Bounded offline PASS | Reuse; do not expand scope |
| A: async operation identity, completion consumption and issuance reconciliation | Absent | **Single earliest blocker; implement offline next** |
| B: trusted live observer/lease and unique active route | Absent; current reader uses firstOrNull | Blocks later active-associated real execution, not fake protocol |
| C: reviewed SDK_REQUEST_MECHANICS_TEST_ONLY routeable fixture | Not approved | Blocks later synthetic real calls, not opaque fake results |
| D: CURRENT provider-native S | Not acquired | Needed for current-station claims, not fake or separately approved synthetic mechanics |
| E: smaller prerequisite | No independent blocker found before A | Same-owner handoff/invalidation hooks are minimum parts of A, not a separate live slice |
| Independent real B/V, config effects, route response and physical mechanics | Unproven | Later separately authorized SDK work |
| Same context / atomicity / active-baseline equivalence | UNPROVEN | Blocks qualification and A arithmetic, not fake control-flow tests |

Ordered chain: preserved D-101 → **fake async coordinator** → reassess trusted live owner/unique-route integration and independently reviewed fixture (both needed before the active-associated synthetic experiment; no invented order between these two later obligations) → authorized sequential real factory/config/route mechanics → applicable physical/current-S/provider-context/production qualification → execution gates. Only the bold step is the successor. This is not authorization for the rest.

| Required before selected next slice? | Decision |
|---|---|
| Current S | **NO** |
| Trusted live integration | **NO** |
| Routeable synthetic fixture approval | **NO** |
| New provider evidence | **NO** |
| Physical evidence | **NO** |
| Real SDK execution in selected slice | **NO** |

The existing D-097 KATEC 100/200-style toy fixture remains offline admission data, **NOT route-approved**. Fake callbacks test identities and transitions regardless of geographic routability. Later synthetic SDK mechanics needs its own reviewed scope/payload and call authorization, but not current-station truth. Current S is required later for current-station claims; no provider acquisition is selected here.

## 3. Pinned/public SDK execution boundary

Static inspection of KNSDK **1.12.8-hotfix02** classes.jar, SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`, confirms the factory descriptor on KNBaseSDK: `(KNPOI, KNPOI, List<KNPOI>, String, Function2<KNError, KNTrip, Unit>) -> void`. The public [KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) names the fourth nullable String **csId**, not route configuration. For the chosen future protocol, **makeTripWithStart is the first real planning execution boundary**, preceding routeWithPriority.

Treat the callback-bearing factory as asynchronous-capable SDK execution requiring installed correlation before invocation. Neither descriptor nor inspected documentation establishes no network/effects, deferred-only completion, once-only delivery or callback thread. Therefore synchronous/reentrant completion is an adversarial assumption the application must handle, not an observed SDK guarantee. Direct KNTrip constructors exist but do not establish a safe call-free replacement; no invented transId or constructor bypass.

Pinned KNTrip exposes routeConfig getter/setter, useMultiRoute getter/setter and `routeWithPriority(KNRoutePriority, Int, Function2<KNError, List<KNRoute>, Unit>)`. The [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) describes routing as asynchronous and setRouteConfig as resetting a route. Treat configuration application as SDK execution with possible effects; not a pure assignment assumption. Timing/thread guarantees remain unestablished.

Pinned KNRoute exposes nullable typed priority, Int avoidOptions and Int totalDist/totalTime getters; the [KNRoute reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) documents route option metadata and distance/time units. These signatures support future validation, not active-path equivalence. Public pages accessed 2026-09-22 are rolling references, not asserted version archives. Static bytes supply the pin; no SDK class/method was executed in this audit.

## 4. Minimum owner and handoff — design, not implementation

Choose an **internal private operation component owned by the existing PlanningRequestCoordinator**, using its same injected reader-owner guard. Avoid a second lock, caller-created async authority or a new live owner. Keep the synchronous D-101 Attempt separate and intact. A small internal fake-only start entry accepts only the current exact handle/record produced by that coordinator; numeric generation alone is insufficient. Default/current/live continue to reject. Fake executor implementation/fixtures live in tests; no real executor, SDK adapter, MainActivity or observer wiring.

The owner privately retains one run identity bound to exact request record, handle/lease and generation. It owns at most one expected operation at a time:

- private owner/run identity + requestGeneration;
- monotonically allocated operationNonce (never reused in that owner lifetime);
- expectedSide B/V, expectedOperation TRIP_CREATE/ROUTE and expected state;
- opaque callback capability/operation object, with an atomic-under-guard consumed flag;
- route-stage exact owned FakeTripToken; pending outcome and issuing-frame identity.

The operation object itself can serve as onceOnlyCallbackToken; no extra numeric counter is necessary. Callback closures capture it privately. Callback generation/side fields supplied by a fake result cannot create authority. Delayed callbacks retain no active-trip reference; compare a candidate opaque token to the active reference through a private same-owner identity predicate. Retire all expected/pending authority on request invalidation, failure or supersession. Clear owned fake side data; historical sanitized output is never a lease.

Minimal changes to the existing owner are inseparable from this slice: attach operation retirement to existing `invalidateLocked`, `retireCurrent` and counter-failure paths; add exact-handle targeted operation failure and internal alias-check access without exposing the lease. Do not invoke untrusted listeners from invalidation. The request state can remain INPUT_ADMITTED while the private operation state progresses; operation failure must retire that exact request lease too. Blind public `invalidate()` from a stale async catch is forbidden because it could hit a newer request.

D-101 preflight must actually run before each operation, after external validation seams and before publication. A past VALID result is not reusable permission. Execute check/install/local fake invocation in the same guarded turn with no suspension or queue hop. D-101's Attempt finishes before invoking the fake executor; the new operation object then survives independently. Every seam return checks exact run/request/operation/state/event ownership before writing. Serialization alone is insufficient because the monitor is reentrant.

No guard spans an asynchronous wait; no joining/waiting for a callback inside invocation. Fake executor invocation must return. Other-thread completions enter the same guard; deterministic tests can schedule such interleavings without assuming an SDK thread. A later real adapter must separately establish execution/marshalling context and revalidate after queue hops.

## 5. Minimum states and sequential protocol

| Operation state | Allowed meaning / successor |
|---|---|
| IDLE | No run; current request admission is owned separately by D-101 |
| B_TRIP_CREATING | B creation authority installed; valid reconciled completion permits guarded B preparation |
| B_ROUTE_DISPATCHED | B route authority installed after fake preparation/readback/preflight |
| V_TRIP_CREATING | B selected fake result retained under same request; V creation authority installed |
| V_ROUTE_DISPATCHED | V route authority installed after fake preparation/readback/preflight |
| PAIR_MECHANICS_COMPLETE | Both fake results accepted and final D-101 preflight valid; **FAKE_STATE_MACHINE_ONLY** |
| INVALIDATED / FAILED + typed reason | Terminal for that run; no pending work, callback authority or retry |

INPUT_ADMITTED remains the underlying request state, not a duplicate operation state. TRIP_CREATED/configuring and B_ROUTE_SUCCESS/V_ROUTE_SUCCESS are guarded transient steps, not durable public states. Store pending transitions when issuance has not returned; never advance recursively from a callback. No G6_ACTIVE_READY, RECOMMENDATION_READY or EXECUTION_READY.

Sequence remains B create → B fake preparation/config readback → B route → accept B response → V create → V fake preparation/config readback → V route → accept V response → final preflight → fake pair complete. No concurrent B/V. The fake preparation hook models a fallible/reentrant seam only; it proves no real setter behavior. Failure on B prevents V, and neither side may be refreshed independently.

## 6. Issuance, synchronous completion and drain rule

1. Under the shared owner, require exact current run/handle/record and valid D-101 preflight. Refuse nested start/drain; explicit invalidation remains immediate.
2. Allocate a nonwrapping nonce; install expected side/operation/state, private callback capability and unconsumed slot **before** invoking the fake executor. Record an issuing frame bound to that exact operation.
3. Invoke once. An immediate callback can reserve its completion slot, but cannot launch another operation. Capture only its neutral result envelope for later guarded reading/validation; no arbitrary result getter runs before identity/slot checks.
4. On normal return, reconcile only that issuing frame. A single guarded iterative drain processes its pending completion and, after validation/rechecks, issues at most the next sequential stage. No recursive V launch and no second outer advancement.
5. On invocation exception, apply §8. In `finally`, clear only the matching issuing frame; an old frame cannot clear a replacement's state. Every drain iteration rechecks the exact run and request; invalidation/supersession discards old pending work.

The owner has one drain/issuance gate across reentrant calls. Reentrant `start` cannot bypass it. A new explicit admission while an async operation is waiting is allowed and permanently retires the old run. If a fake executor reenters admission before returning (outside D-101 Attempt), it may admit a replacement, but no replacement executor launches recursively: return or defer its explicit start until the old issuing frame unwinds. Admission attempted inside D-101 admission/preflight retains its existing OPERATION_IN_FLIGHT rejection. No automatic request or retry is manufactured by the drain.

## 7. Callback acceptance and fake result model

| Callback condition | Exact consequence |
|---|---|
| Wrong owner/run/generation/capability/nonce, wrong side/operation/state, future/out-of-order token | DROP_STALE_OR_UNEXPECTED before reading result; no consumption of the correct slot, no current-request failure |
| Duplicate already-reserved/consumed completion | DROP_DUPLICATE; no replacement or extra advancement |
| Terminal, superseded, expired or invalidated request | DROP; no lease creation or recovery |
| Exact current expected callback | Reserve slot once before any external read; preflight and read/validate under owner, recheck after every seam |
| Correct-current null/error/malformed/alias/mismatch/unreadable result | Terminal FAILED for that run/request only; discard pair eligibility; later valid duplicate cannot repair it |
| Correct-current valid result and normal issuance reconciliation | First accepted valid completion wins; store detached allowed fake values and advance once via drain |

Reservation is earlier than acceptance: a synchronous callback buffered before the executor returns is **provisional**, not published success. This makes first accepted completion wins compatible with fail-closed invocation reconciliation. Two callbacks during issuance cannot compete to replace the reserved first response. A malformed first correlated response fails rather than permitting a later good response to rescue it. All preflight/read exceptions are handled against captured exact ownership; no stale catch may fail another generation.

Minimum model: opaque identity-only FakeTripToken, immutable FakeRouteResult with explicit readable priority/avoid metadata, and a typed error/null/list envelope. No KNTrip/KNRoute inheritance or mocks asserting SDK semantics; no numeric route totals needed. Route operation is bound to the exact accepted fake trip token. Fake preparation compares copied O/D/config/useMultiRoute binding and B-empty/V-single-S shape through neutral values; mismatch/read exception fails. B and V use independently issued fake tokens; a token equal by reference to the simulated active trip or opposite-side token rejects. This proves alias-detection control flow only; real KNSDK alias behavior/graph independence remains deferred.

Require readable well-formed metadata for the entire fake route list, then **exactly one** match to bound priority + avoidOptions. Zero matches fails; multiple matches yields AMBIGUOUS_ROUTE_RESPONSE; unknown/unreadable metadata fails. Distinct well-formed nonmatching alternatives may be ignored. No first/shortest/fastest fallback, even with useMultiRoute=false. Copy accepted metadata, never retain caller-mutable response lists. Fake positive output is only FAKE_STATE_MACHINE_ONLY, not real route PASS or FRESH_PLAN_PAIR_DIAGNOSTIC_ONLY numerical evidence.

## 8. Exceptions, deadlines, invalidation and supersession

| Event | Required behavior |
|---|---|
| Executor throws before callback | FAILED_INVOCATION_EXCEPTION if exact issuing run/request still owned; retire its lease/slot |
| Synchronous callback then executor throws | Buffered callback has not been accepted; discard it and fail exact current issuing run. No next operation has started. Does not overwrite accepted results of any newer run |
| Normal return, later callback read/validation seam throws | FAILED_CALLBACK_EXCEPTION only if captured run remains current; sanitized reason, no revival |
| Old invocation/validation throws after replacement exists | DROP_STALE_FAILURE; leave replacement request, slot and output untouched |
| Exception after reentrant invalidation | Preserve existing invalidation; do not change it to success or overwrite its reason |
| Operation nonce exhaustion | Owner permanently refuses further operations without wrap/reuse; retire current fake run/request. Existing request/attempt/event exhaustion rules still apply |

Catch operational Exception at the seam boundary; do not swallow fatal VM Error to claim recovery. A thrown executor is never retried automatically. No exception text, SDK/provider object dump or coordinates/IDs enter diagnostics.

Use **the same finite D-101 request deadline**, same clock epoch and monotonic checks; no separate operation timeout, invented SDK TTL or default duration. Recheck `now < deadline` at each submission, completion validation, drain transition and final publication. A fake clock/explicit timeout tick can retire an idle in-flight operation at the deadline; late tick delivery cannot extend eligibility because callback/preflight checks time independently. An old timeout is correlated to its captured request and cannot invalidate a newer one. Exact deadline expires, backward time/epoch discontinuity invalidates, late callbacks DROP permanently.

**ANY location event**, including identical stationary coordinates, and unchanged route-check events invalidate during every pending/processing stage. Existing lifecycle/stop/reset/launch/trip/D/stops/config/options/progress/S/observation events remain immediate. Example: B_TRIP_CREATING → location event → INVALIDATED → late B callback DROP; B partial unusable, V never starts. No stationary exception, suppressed events, recapture, grace, automatic retry or half-pair reuse. Completion followed by an invalidation becomes historical/unusable; detached diagnostics never advertise current eligibility.

Request A pending → explicit new admission B → A callbacks/errors/timeouts DROP; they cannot read results as authority, advance B, fail B or restore A. Greater generation alone is not enough: exact private handle/record/run/operation identity is required. Fully new explicit request may run after ordinary failure; exhausted owner cannot recover through counter reset.

## 9. Deferred real constraints — not part of next implementation

Trusted live integration must eventually replace the simulated reader with an internal **ActiveGuidanceObservationState same-owner guarded seam**. MainActivity remains an SDK getter/event adapter, not request authority. Derive exact bound trip and exactly one route reference, continuous launch/start, narrow explicit-empty no-waypoint facts, full supported D/O/config/options and separate A-remain from private observer provenance. A public DTO/BOUND flag is not enough.

Current `readActiveGuidanceObservation` chooses `routesOnGuide?.firstOrNull()`. The [KNGuidance reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuidance.html) does not establish index zero as authoritative primary route and describes retained route values after interruptions. Future live admission rejects zero or multiple unresolved routes until a separately evidenced selector exists. This blocks live integration, not fake singleton fixtures. Main-thread guidance delegates do not imply factory/route completion threading.

Current callback bridge forwards before observer invalidation. Future live request events must retire authority before forwarding or publication can reenter; retain ordinary forwarding behavior. No such wiring changes now. Local generations/stable brackets/locks do not create an SDK atomic snapshot: atomicity=UNPROVEN.

For separately approved real execution: copied O and D create independent supported objects on each side; B has empty vias, V has one independently reconstructed S at index 0 with D final. Active KNTrip is never mutated. Returned own trip correlated → reject alias with active/opposite-side trip → preflight → apply independently reconstructed routeConfig → revalidate → set exact useMultiRoute → revalidate → exact config/input/shape readback → preflight → install route callback authority → routeWithPriority(bound priority, avoid). Revalidate after every SDK seam; do not share mutable config/POI/list/trip graphs. Factory is already an execution gate; setters are not a bypass. Real alias, setter effects and readback remain untested.

Later route callbacks use exact unique option selection under the same private operation protocol. Only a complete valid same-request real pair with unique routes, supported nonnegative totals and final preflight could permit widened checked signed V-B diagnostic arithmetic. Fresh B != current active remaining baseline. A-remain remains SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY, never an operand/fallback. Numeric pair work is excluded from the fake slice.

SAME_CONTEXT_UNPROVEN remains: shared traffic model/data revision, map/routing-engine revision, departure epoch, effective server options and qualified origin direction/context are missing. Heading/time/accuracy stay UNKNOWN. Successful fake or real mechanics cannot qualify detour, recommendation or Fuel execution.

## 10. Exact minimum successor implementation and test matrix — NOT RUN

Implement only the private fake-operation component/internal handoff hooks in the action layer, test-only fake executor/clock/opaque fixtures, and necessary provenance/status/handoff docs. Reuse D-101 admission/preflight/adapters; no widening of scope, no live seam, SDK factory/route adapter, KNTrip construction, fixture review/approval, provider/S acquisition, backend/version/APK/physical/AWS/secrets/guidance/Fuel work. Existing offline D/S POI and configuration reconstruction during D-101 checks stays permitted; the fake executor itself calls no KNSDK.

| Minimum future test group | Required assertions |
|---|---|
| Sequential positive | B-create/preparation/route then V-create/preparation/route, final preflight; exact single progression; fake-only output |
| Installed authority / sync timing | Callback before return at all four invocations finds installed nonce; no recursive dispatch; pending drain only after reconciliation; delayed and deterministically interleaved other-thread delivery |
| Once-only / incorrect order | Duplicate before/after return and after completion; wrong owner/generation/nonce/side/operation, future/out-of-order; all DROP without consuming correct slot or touching newer request |
| Exceptions | Before callback; callback-then-throw at each invocation; later read/preparation/validation throw; invalidation-then-throw; old throw after replacement; no advancement, targeted failure, no leaked text |
| Reentrant owner | Nested start/drain rejected/deferred by defined gate; D-101 nested admission/preflight rules preserved; invalidation immediate at every injected seam; new admission from executor cannot trigger recursive replacement dispatch |
| Deadline | Same request deadline before/equal/after, callback with delayed timeout tick, stale timeout vs new request, backwards clock/epoch change; late DROP/no grace |
| Events at every stage | ANY identical-location and unchanged-route-check during all four waits, preparation/readback, completion validation, drain and final preflight; no partial output/V after invalid B; representative remaining events plus all existing event regressions |
| Supersession | New request at each wait and reentrant executor seam; old callback/failure/finally cannot mutate, clear or fail new run; no generation mixing |
| Fake identity/input/config | Active/B/V alias matrix, wrong bound trip token, mismatched O/D/S shape/config/useMultiRoute and getter errors reject; simulated identities prove no real independence |
| Fake route selection | Empty/null/error/malformed, zero/one/multiple exact matches, unreadable options, well-formed nonmatches, list mutation after acceptance; no first fallback |
| Terminal / exhaustion | No automatic retry; restored values never revive; stale/copied handles reject; operation nonce exhaustion without reuse; request/attempt/event exhaustion preserved; invalidation after fake completion removes eligibility |
| Diagnostics / boundary | No raw locations/IDs/nonce/lease/exception details or current-authority flags; no numeric pair/A arithmetic; planning_dispatch=false, execution_authorized=false, Fuel OFF, same-context/atomicity unchanged; static zero real SDK/provider dispatch and no MainActivity wiring |
| Regression | Run expanded request boundary preserving D-101 29 (including D-099 19), D-093 16, D-094 15, D-095 26, D-097 24, observer 21 plus new coordinator cases; report actual counts and CI provenance, never predict new PASS |

No tests/builds were run by this audit. Minimum physical test for this slice: **none**. Real physical mechanics requires separately scoped future integration/fixture/artifact/call work; no physical successor is assigned here.

## 11. Audit provenance and remaining OPEN

Mandatory plans → handoff → D-101 provenance/source/tests → D-100 → D-099 → D-098 → D-092 → detour → decisions/status → observer/tests/navigation → pinned/public API evidence were reviewed in order. Local mandatory source/test/audit/status/handoff/contract blobs matched the reviewed remote tree. ASRA_DECISIONS was fetched directly at the guarded SHA after detecting a stale local mirror; it is not edited. An unrelated stale v0.5.21 provenance mirror is excluded. No AGENTS.md exists in the remote tree.

References: [D-101 provenance](PHASE_5_G6_D101_REQUEST_OWNERSHIP_HARDENING_PROVENANCE.md), [D-100 §§1–8](PHASE_5_G6_POST_D099_NEXT_SLICE_AUDIT.md), [D-099 provenance](PHASE_5_G6_D099_REQUEST_BOUNDARY_PROVENANCE.md), [D-098 §§4–11](PHASE_5_G6_POST_D097_REQUEST_BOUNDARY_AUDIT.md), [D-092 §§7–10](PHASE_5_G6_POST_D091_SEPARATE_PLANNING_AUDIT.md), [preserved CI](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35732700432). D-102 is a design decision, not a new runtime/test/CI/physical PASS. The docs-only path does not match the Android Foundation build trigger.

After future fake PASS, trusted live ownership/unique-route authority, reviewed actual route fixture, real factory/config/route/alias/response behavior, real callback threading, current S/provider evidence, physical mechanics and all interpretation/execution qualifications remain OPEN. Null stops remain globally UNKNOWN outside the narrow bound no-waypoint proof. Durable SDK identity, same context and atomicity are not established.

**G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation OFF. Fuel execution OFF.** CURRENT_HANDOFF owns exactly one active successor: §10 only. Stop after documentation commit and remote-main verification.
