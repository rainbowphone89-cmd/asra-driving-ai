# Phase 5 G6 — D-104 post-D-103 next-slice design / evidence audit

Date: 2026-09-22. Guarded remote main: `2dcf1edf8ff46f74d3e6c18c6866350f2a597818`. **AUDIT / DOCUMENTATION COMPLETE; implementation and tests NOT RUN.** Version remains 0.5.21/code50.

## 1. Verdict and evidence reconciliation

Select **F: smaller offline prerequisite — single-owner fake-coordinator construction/publication hardening**. The earliest missing invariant is that one PlanningRequestCoordinator must obtain exactly one OfflineFakePlanningCoordinator under its existing shared owner guard. The present lazy accessor runs before that guard. This is smaller than live observer integration, route-selector work, fixture approval or real SDK execution.

| Evidence | Preserved result | Boundary |
|---|---|---|
| D-101 | SOURCE / TEST / CI PASS bounded; 29 focused, 131 combined | Synchronous Attempt, exact private request/lease, post-seam ownership, targeted failure, stop-state binding and exhaustion; offline simulated reader only |
| D-102 | Design audit §§4–8/10 defined a private fake async component on that same owner | No execution or new PASS; one owner-lifetime component/nonce was required |
| D-103 | Implementation `1c482d47c1d40af07d2b97d369db0ac6cee2129b`; 27 focused + preserved 131 = **158 PASS / 0 FAIL** | Tested private run/operation, sync buffering, iterative drain, duplicate/stale/exception/deadline/invalidation/alias/shape/unique-option mechanics; **FAKE_STATE_MACHINE_ONLY** |
| D-103 CI | [35754776064](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35754776064), completed/success, exact implementation head rechecked | Historical source/test/build evidence; no rerun or new build here |
| Earlier bounded physical/CI/artifact evidence | D-074/D-077/D-079/D-083/D-084/D-088/D-091 and subsequent offline adapters preserved | No reopening or expansion; D-088 is app-local sticky continuity, not durable SDK session identity |

D-103 does not prove real callback timing/threading, trip creation/alias behavior, setters/readback, real response selection, live observer ownership, exact live trip/route lease, approved routeable fixture, current S or physical mechanics. The static counterexample below is outside its executed first-use schedules; it does not retroactively turn the 158 executed tests into failures.

## 2. Single earliest blocker: component identity before operation identity

Source anchors at the reviewed head: `PlanningRequestBoundary.kt`, `fakePlanningCoordinator`, `startOfflineFakePlanning`, `offlineFakePlanningStatus`, `timeoutOfflineFakePlanning`, `seedFakeOperationNonceForTest`, `fakePlanner`, `ownsCurrentPrivateRequestLocked`, `invalidateLocked` and `retireCurrent`; `OfflineFakePlanningCoordinator.kt`, `start`, `currentRun`, `drivingRun`, `nextOperationNonce`.

All four entry wrappers evaluate `fakePlanner()` **outside** `reader.withOwnerGuard`. That accessor performs an unsynchronized nullable read, construction and `.also { fakePlanningCoordinator = it }`. The component methods enter the shared guard only afterward. The field is neither guard-protected at lookup/publication nor backed by an established single-thread confinement contract.

Concrete permitted interleaving, with one already-admitted offline request and two first-use callers:

1. T1 reads null and constructs C1, but pauses before publishing it.
2. T2 also reads null, constructs/publishes C2, enters the shared guard, starts R2 and returns with its B-create callback pending.
3. T1 publishes C1, enters the same guard and starts R1 for the same exact handle/record.
4. C1 and C2 each see their own `currentRun == null` at start; the private request predicate checks handle/record/lease, not which component the parent currently owns. Both can issue a fake B-create, each initially using nonce 1.

The monitor serializes these starts but cannot merge two independent run/nonce/drain owners. Parent retirement/status hooks subsequently address only the stored component. An overwritten component can remain reachable through its callback closure. Shared request preflight still rejects a retired lease; this audit does **not** claim bypass after request invalidation or any real SDK dispatch. The demonstrated missing invariant is duplicate component/run issuance before invalidation, plus split status/retirement bookkeeping.

`callbackMayArriveFromAnotherThreadWithoutHoldingAnAsyncWait` initializes/starts the component first, then delivers a callback from another thread. Existing nested-start and supersession tests also use an established component. None establishes exclusive concurrent **first-use construction/publication**. This is a static counterexample, not a test run, reproduced failure, observed production race or physical failure.

| Candidate | Evidence-driven order |
|---|---|
| Trusted LIVE owner/private lease | Required before active-associated real execution, but would inherit the component gap unless repaired |
| Unique active route | Required predicate inside later live admission; cannot repair duplicate offline component owners |
| Reviewed routeable synthetic fixture | Required before synthetic real calls; irrelevant to opaque fake first-use schedules |
| Current provider-native S | Required for current-station claims, not offline or conditionally approved synthetic mechanics |
| **Smaller component publication prerequisite** | **Selected earliest: existing no-dispatch boundary, no new live/SDK surface** |

## 3. Remaining predicates and first-real-call preconditions

Before the first active-associated real `makeTripWithStart`, all applicable facts below must hold together. They are not equally prioritized next tasks.

| Predicate | Present evidence / missing fact |
|---|---|
| One private component per request owner | **First missing prerequisite**, §2; nonce/exhaustion must survive request replacement without component replacement |
| Exact D-101 handle/retained record/private lease | Offline bounded PASS; no live capability is issued today |
| D-103 installed async run/operation/once-only authority | Fake bounded PASS once component exists; real adapter not implemented |
| Trusted observer lineage | Must derive privately from continuous BOUND/START_BOUND and matching ordinary launch/start, not public DTO flags |
| Exact active trip and unique active route | Must bind exact references under that lineage; residual trip or arbitrary first route is insufficient |
| No-waypoint scope | Explicit-empty launch plus continuous start and no contradictory readable stops; bind exact states/counts; global null stops remain UNKNOWN |
| Admitted D/O/config/options | Existing supported adapters; live capture, full config/start equality, priority/avoid/useMultiRoute and exact supported reconstruction still need joint binding |
| Approved S and scope | Routeable SDK_REQUEST_MECHANICS_TEST_ONLY fixture not approved; current S alternative requires its own evidence |
| Time/current lease | Explicit finite monotonic deadline, same clock epoch, all lineage/input/event checks current; no expiry/grace invention |
| Execution context and adapter | Same-owner final preflight/install/submission, private real callback handling, no uncontrolled queue gap |
| Exact execution authorization | Separate explicit payload/purpose/max-call-count/API-cost scope approval, no guidance mutation, Fuel OFF |

Ordered dependency chain: preserved D-101/D-103 → **§9 single-component publication repair/tests only** → reassess live owner integration (including unique-route admission) and independently reviewed fixture/call prerequisites → separately authorized real factory/config/route adapter and bounded mechanics evidence → claim-specific current-S/provider-context/physical/production qualification → execution gates. No artificial ordering is imposed between independent later fixture and live-authority obligations. Nothing beyond the bold step is assigned or authorized now.

| Required before selected next slice? | Decision |
|---|---|
| Current provider-native S | **NO** |
| Trusted live owner integration | **NO** |
| Unique active-route evidence | **NO** |
| Routeable synthetic fixture approval | **NO** |
| Explicit SDK call authorization | **NO** |
| New provider evidence | **NO** |
| Physical evidence | **NO** |
| Real SDK execution in next slice | **NO** |

These NO decisions apply to the offline repair, not to permission for the first real call.

## 4. Deferred trusted live owner and event ordering

**MainActivity need not become request owner.** It already holds ActiveGuidanceObservationState and supplies SDK reads, lifecycle/delegate events and navigation forwarding. The observer privately owns pending/bound launch manifests, exact trip association, start configuration, route association and synchronized counters. A later minimal internal action-layer seam should share that observer's serialization owner with the hardened request/operation components, without a second competing lock or caller-created authority.

Derive privately: process epoch, launch generation, bound guidance generation, guidance epoch, observation generation, lifecycle/route epochs, progress/location sequences, continuous BOUND/START_BOUND, matching start, no pending launch, explicit-empty launch, exact trip/unique-route refs, D, copied primary-route O, complete configuration, priority/avoid/useMultiRoute and optional separately labelled A-remain. The immutable request contains scalars only; its private ephemeral in-process lease holds exact SDK refs solely for identity comparison. No durable SDK session identity follows.

Current `ActiveGuidanceReadOnlyCallbackBridge` forwards route/location/progress to navigation before updating observation. MainActivity also forwards guidance start/end before observer handling; lifecycle methods generally notify the observer before SDK/UI lifecycle forwarding. The observer test checks forwarding count/zero mutation, not request-safe reentry order. Future live integration must invalidate request authority **at event entry, before SDK-copy/getter seams or forwarding that can reenter**. Then update bounded observation and preserve normal forwarding once. Required-read/copy failure must not leave a request alive. Start/new-launch/stop, lifecycle, route-check (including unchanged/error), route-change/update/out-of-route, progress and every location event participate. No event suppression or new request issuance from forwarding.

Future read bracket under that same owner: read A and freeze scalar facts plus private exact refs → validate/reconstruct supported scalars → read B → compare all lineage, refs, exact stop states/counts, D/O/config/options and current owner/deadline → publish private record/lease only while still owned. Compare both trip/route refs with the bound lease, not only each other. Equal-value object replacement rejects. Current `capture().valueProjection()` omits refs and `hasInvalidatedSnapshot()` can reset after a new capture, so neither substitutes for this consumer boundary. Local locks/brackets cannot freeze SDK internals: **atomicity=UNPROVEN**.

## 5. Deferred unique-route and exact-trip authority

MainActivity's current reader uses `guidance.routesOnGuide?.firstOrNull()` and discards multiplicity. The [KNGuidance reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuidance.html) documents current routes and retention after interrupted guidance; it does not, on that property, establish index zero as current-primary authority. `guidance.trip` must equal the exact trip bound at the matching start under uninterrupted app-local lineage; non-null residual data cannot satisfy admission.

**Smallest later live rule: singleton only.** Read and bind the list cardinality and its sole non-null exact route under both reads and continuous trip/start lineage; reject zero, null, unreadable or multiple unresolved routes. This proves only a bounded unique current-route reference, not generalized primary-selection or path-equivalence semantics. Route replacement/event retires the old request; any later explicit request needs new admission. Do not bless current firstOrNull or silently truncate a multi-route list.

Important positive evidence: the official [GuideStateDelegate reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_GuideStateDelegate.html) explicitly describes `guidanceDidUpdateRoutes` callback-list ordering as primary then alternative. Thus “no documented ordering anywhere” would be false. A future callback-lineage selector is a possible alternative, but current observer only records a generic route event and does not retain that callback's exact primary reference/epoch. Transfer from that callback list to a later routesOnGuide read still requires exact generation/reference association and invalidation coverage. The pinned route-changed delegate also has explicit from/to references, unlike the simplified rolling example; their names alone do not prove a complete persistent selector. No such selector is selected or implemented now.

Unique-route evidence is an admission sub-predicate of later trusted live integration, not an earlier independent task than §9. Singleton restriction needs no undocumented multi-route selector; unresolved multi-route requests fail closed.

## 6. Deferred fixture suitability versus call authorization

An explicitly reviewed **SDK_REQUEST_MECHANICS_TEST_ONLY** synthetic fixture can conditionally precede current S for pure factory/route mechanics. D-097's toy coordinates/ID are **NOT approved**. This audit approves no fixture and sends none.

A future review must bind exact fixture/version/scope and establish: KATEC domain/range and justified road-domain placement; complete supported target reconstruction; exact poiId/null policy and proof the intended path accepts a synthetic/non-provider ID (or separately designed supported coordinate-only policy); exact rpFlag/linkFilter/destinationType and indoor-state support; technical payload suitability; applicable rights/terms/API/cost boundary for submitting that exact fixture. Do not invent a provider ID or convert toy association booleans into provider facts. Unknown suitability blocks submission. No station existence/currentness, legal entrance, product/stock/opening, recommendation or execution claim follows from synthetic routability.

Fixture suitability is **not call authorization**. A later authorization must specify exact fixture, purpose, active-association scope, finite deadline, permitted factory/setter/route stages and maximum invocation counts, artifact/environment and cost boundary, Fuel OFF and no active-guidance mutation. An approval limited to one factory cannot silently expand into two factories and two routes. Uncertain SDK-internal effects cannot be described as exact network-call counts from app invocation counts. No provider/vendor contact or acceptance of terms is authorized here.

Current provider-native S is unnecessary before pure approved synthetic mechanics, but required before claims about a current station (and does not alone qualify recommendation). It remains a later scoped acquisition, not a selected successor. Existing default/live admission must not be widened merely by relabelling an offline fixture.

## 7. Deferred real factory, configuration and callback boundary

Static evidence: unchanged KNSDK **1.12.8-hotfix02** classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`; class constant-pool names/descriptors inspected without loading SDK classes. Factory on KNBaseSDK takes KNPOI, KNPOI, List, String, Function2 and returns void. KNTrip exposes routeConfig/useMultiRoute getter/setter and routeWithPriority with typed priority, Int avoid and error/list completion. Guidance/delegate descriptors corroborate trip/routes and lifecycle/location/progress surfaces. These are signatures, not behavioral proof. Public pages accessed 2026-09-22 are rolling references, not asserted version archives.

The [KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) names factory argument four **csId**, not configuration. Future B uses independently reconstructed O + independent D + explicit empty vias + csId null unless evidenced otherwise. Future V uses separate O + separate D + exactly one independent S at index 0 + csId null. No mutable POI/position/list/config/nested object is shared B↔V or with active guidance. Constructors are not a bypass for factory/execution gates; no invented transaction ID.

Final live preflight → install private D-103-style exact run/operation authority → local factory invocation must occupy **one synchronous owner turn**, with no suspension or uncontrolled queue hop. Release the guard after invocation reconciliation; never hold it while waiting for an asynchronous callback or join a callback thread. An SDK/main-thread submission requirement must be established in the future adapter; if reaching that owner requires a queue hop, perform final preflight only after arrival, not before posting.

For each future factory response, inside private correlated processing:

1. Verify exact current request/run/side/operation/nonce/once-only slot and deadline; reject error/null.
2. Require returned B !== active; V !== active and V !== B. Check supported input/shape and privately bind the returned own trip.
3. Reconstruct an independent complete supported routeConfig; preflight, apply it only to the own trip, then revalidate ownership/invalidation.
4. Preflight as needed, set exact useMultiRoute, then revalidate. Read back exact full config/useMultiRoute and O/D/via shape; fail on unknown/error/mismatch, with post-seam checks.
5. Final live preflight → install route-operation authority → routeWithPriority(bound typed priority, bound avoid).

The [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) describes setRouteConfig as resetting a route and routing as asynchronous. Setters are SDK execution with possible effects, not presumed pure assignments. Their effects/readback are a later execution boundary after factory creation, not an earlier prerequisite than the offline publication repair. They must be covered by future call scope. No setter ran here.

Minimum later callback adapter: capture exact callback return privately → enter/marshal to the chosen owner → recheck operation authority and live preflight **on arrival** → read/validate supported SDK fields → copy allowed detached scalars → discard transient mutable response lists. Retain owned planning trips only privately while needed for sequencing/alias checks; never export SDK objects in records/diagnostics. D-103 currently accepts opaque fake tokens and is not already a real KNTrip adapter; reusing its protocol requires separate implementation and tests. Preserve provisional synchronous completion, callback-then-throw reconciliation and nonrecursive drain.

Guidance delegates are documented main-thread, but no inspected factory/route completion guarantee establishes their thread or timing. Treat those as UNKNOWN; do not infer them from guidance documentation. Real B/V/active alias and graph-independence evidence belongs to the later authorized factory experiment, not the selected offline successor.

## 8. Invalidation, real route response and non-claims

ANY location event, including identical stationary coordinates, permanently invalidates during B factory/config/route/callback and every V stage. Unchanged route-check and progress events do likewise; lifecycle/stop/new launch/trip/route/D/stops/config/options/S changes, errors and deadline remain terminal. Late callbacks drop; partial B cannot launch V after retirement. No stationary exemption, suppressed callback, half-pair refresh, automatic retry or repeat-until-PASS.

The [location delegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_LocationGuideDelegate.html) and [route-guide delegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_RouteGuideDelegate.html) may reuse unchanged member objects. Identity/equal coordinates therefore do not cancel an event. A live pair may starve. A future separately authorized physical attempt may validly measure **SUCCESS OR CONSERVATIVE_INVALIDATION**; the latter is not successful real pair mechanics and does not justify weakening safety.

For later real route response selection, pinned/public [KNRoute](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) exposes nullable priority and Int avoidOptions, enough typed surface to attempt exact option matching. Require readable/well-formed required metadata across the response and exactly one requested priority+avoid match. Reject zero/ambiguous/unreadable matches; no first/shortest/fastest fallback, even with useMultiRoute=false. Real read behavior remains untested. This check occurs before route-result acceptance, later than first factory submission.

No numerical pair work is selected. Fresh B O→D is **not** current active remaining path A. A-remain stays `SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY`, preserving availability/provenance and never used in V-A/B-A/percentages or as fallback. Even a future valid numerical B/V pair could mean only FRESH_PLAN_PAIR_DIAGNOSTIC_ONLY / SAME_CONTEXT_UNPROVEN, not actual detour/ranking/recommendation.

Common traffic model/data revision, applicable map/engine revision, shared departure semantics, effective server settings and origin heading/direction/carriageway/time/accuracy remain missing. Package pin, request-option equality, close submission times and copied O do not establish them. These gaps permit separately bounded mechanics after its prerequisites but block qualification/interpretation. **SAME_CONTEXT_UNPROVEN; atomicity=UNPROVEN; heading/time/accuracy UNKNOWN.**

## 9. Exact minimum selected implementation and tests — future only

Implement only exclusive construction/publication/access of the existing private fake component under the **same injected reader-owner guard**, plus focused offline tests and necessary provenance/status/handoff docs. Prefer a guarded accessor used by all four wrappers; an eager, privately constructed safely published single component is acceptable if it cannot escape construction and preserves the same owner lifetime. No additional lock, public component handle, caller-provided authority, component reset on request retirement or volatile-only check-then-create fix. A synchronized lazy with a different lock is not the selected design.

The component must exist before an entry uses it and never be replaced for that parent lifetime. All lookup/publication and existing retirement/failure access must follow that single ownership discipline. Existing component methods may retain reentrant same-owner guards; no async wait under the guard. Preserve D-101 Attempt, D-103 protocol and offline-only rejection boundaries unchanged. Request supersession may retire a run but must not reset operation nonce/exhaustion by allocating another component.

Allowed future source scope: `PlanningRequestBoundary.kt` and focused request/fake-coordinator tests; a minimal internal test-only observation seam only if necessary to prove construction ownership. No live observer/MainActivity integration, new executor/SDK adapter, S/fixture policy, numerical outputs, backend/version/APK/physical/provider/guidance/Fuel changes.

| Minimum future test/evidence group | Exact assertion |
|---|---|
| First-use publication | Deterministically coordinate two initial callers; demonstrate exactly one component construction/publication and no lookup/allocation outside the owner guard. Do not rely only on probabilistic stress or sleeps. A test-only construction/count/guard assertion may expose no production authority. |
| Concurrent start/start | Same exact admitted handle/record, delayed fake executor: only one run and one initial B-create invocation; loser rejects without consuming/resetting nonce or changing current state. |
| Mixed first access | Start/status, start/timeout and status/status schedules use the same component. Status cannot overwrite a running component with IDLE; stale timeout cannot create a competing owner. Test-only nonce seeding uses the same discipline. |
| Retirement and supersession | First-use/entry racing explicit invalidation/new admission remains serializable; old callbacks cannot advance or fail the replacement; all parent retirement/failure hooks address the unique component. |
| Lifetime and exhaustion | Across successive explicit requests, one component and monotonic nonreused operation nonces; exhaustion remains terminal and cannot be bypassed through any accessor or new request. |
| Reentry and other thread | Preserve immediate callback buffering/nonrecursive drain and existing other-thread completion; no new lock-order cycle or waiting for another thread under the owner. Coordinate barriers outside held monitor regions. |
| Regression and boundary | Preserve D-103 27, D-101 29, D-093 16, D-094 15, D-095 26, D-097 24, observer 21 (158 historical cases); run focused additions and report actual totals/CI, not a predicted PASS. Static zero real factory/route/provider calls, no live wiring, unchanged diagnostic-only flags. |

No tests, reproducer, SDK classes or builds were executed in D-104. Minimum physical test for this selected slice: **none**. Live-owner test matrix (singleton/zero/multiple routes, exact trip/ref replacement and two-read changes, exact stops, every invalidation, forwarding reentry and queue-arrival preflight) remains required later, not co-selected now.

## 10. Provenance, product preservation and remaining OPEN

Reviewed mandatory plans/handoff, D-103 implementation/tests/provenance, D-102, D-101, D-100, D-098, D-092 §§7–10, detour/decisions/status, current observer/tests/navigation and public/pinned SDK evidence. Current source/test/audit/handoff/status/contract mirror blobs matched the guarded remote tree. MASTER/PHASE v1.4 and DECISIONS were read at the guarded remote SHA where local mirrors were stale; those mirrors are not committed. No AGENTS.md in the remote tree. Pinned binary inspection was read-only; no upgrade, SDK call or provider traffic. CI was read, not rerun.

MASTER/PHASE v1.4 and ASRA_LEARNING_DATA_FLYWHEEL.md remain unchanged. Natural conversational voice/TTS, barge-in/interruption-resume, general AI conversation, correction learning and Data Flywheel remain official future requirements, not work in this G6 audit. No contradiction requiring edits to those plans or ASRA_DECISIONS was found; the new audit and current pointers suffice.

After future §9 PASS, trusted live ownership/unique-route lease, event-before-forwarding integration, reviewed fixture and exact call authorization, real factory/config/route/callback/alias behavior, current-S/provider and physical/context/production qualification remain OPEN. Bounded physical and offline PASS are preserved, not promoted. Null-stop semantics globally UNKNOWN; no multi-stop authority; no SDK atomicity or durable session identity.

**G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation OFF. Fuel execution OFF.** CURRENT_HANDOFF assigns exactly one successor, §9 only. Stop after documentation commit and remote-main verification.
