# Phase 5 G6 — D-106 post-D-105 next-slice design / evidence audit

Date: 2026-09-22. Guarded remote main: `5171e57cdbefb5a1d2747bd5dec0d58764dede6f`. AUDIT / DOCUMENTATION COMPLETE; no implementation or tests run. Version 0.5.21/code50.

## 1. Verdict and ordered dependency

Select **A: trusted live observer-owner/private-lease integration, with NO planning execution**. The single earliest missing dependency for an active-associated factory experiment is private live authority over the observed session and its permanent invalidation. A valid simulated reader and safely published fake component do not establish that authority.

Singleton active-route admission and event-before-forwarding invalidation are necessary parts of this one integration, not separately selected slices. Fixture suitability and exact call authorization remain independent later pre-call obligations; neither is needed to implement a read-only live lease. No current station or provider acquisition is selected.

Ordered chain: preserved offline ownership → **§9 no-dispatch live lease integration/tests** → reassess approved input/fixture and exact execution scope plus real adapter readiness → separately authorized factory-only characterization → separate own-trip configuration/readback evidence → separately authorized routing/selection evidence → claim-specific current-S/context/physical/production qualification. Only the bold step is the successor. Later steps are conditional, not scheduled execution or approval.

| Candidate | Ordering decision |
|---|---|
| A live observer owner | SELECTED: missing trusted issuer and event retirement source |
| B unique route | Required inside A; singleton needs no prior multi-route selector research |
| C reviewed routeable fixture | Required for the payload actually submitted later; not needed for A |
| D exact call authorization | Required before real execution, after concrete scope/input/adapter can be reviewed; not needed for A |
| E current provider-native S | Required for current-station claims; not for A or suitably scoped synthetic mechanics |
| F smaller prerequisite | No additional earlier code dependency established in this audit; D-105 is preserved |

## 2. Evidence reconciliation and first-call predicates

D-101 established bounded offline Attempt/request/lease ownership and deadline/reentry handling. D-103 added fake run/operation/callback authority. D-104 found the first-use component publication gap. D-105 closes that gap with `withFakePlanner` enclosing lookup/construction/publication/use in the injected owner guard and guarded existing-component lifecycle access. Retirement does not reset component/nonce/exhaustion. Preserve D-105 focused 35 and combined 166 PASS / 0 FAIL. CI [35760126183](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35760126183) was rechecked completed/success at `d772f450fcdb6ff6dae4d45be708203b162632c7`; not rerun.

These are bounded source/test/CI results. D-105 start latches coordinate callers but do not prescribe every JVM schedule; the guarded source invariant supports single publication. No live ownership, real callback thread/alias/configuration behavior or physical factory PASS is inferred. Earlier bounded physical PASS, including D-088 sticky app-local continuity, remains unchanged and is not a durable SDK session identity.

| Before an active-associated real factory invocation | Evidence now / missing requirement |
|---|---|
| Exact private request owner and finite deadline | D-101 offline PASS; future real request needs trusted live lease, clock epoch, explicit finite budget, exact current handle/record, final ownership checks |
| Async operation installed before invocation | D-103 fake PASS; future real adapter must bind exact request/run/operation/side/once-only capability, reconcile callback-before-return/throw |
| Single owner-lifetime component | D-105 PASS bounded; preserve nonce/exhaustion across request retirement |
| Trusted lineage and exact active trip | Missing live seam; matching launch/start trip reference, BOUND/START_BOUND, no pending launch, all generations/epochs |
| Exact unique route | Missing live cardinality/lease; raw list length one, sole non-null route, exact reference in both reads |
| No-waypoint scope | Explicit-empty launch plus continuous binding, readable null-or-empty stops and no contradiction; bind exact states/counts |
| D/O/config/options | Offline adapters exist; live joint binding, start/current equality, full supported projections, typed priority/avoid/useMultiRoute still required |
| Suitable submitted input and claim scope | Not approved; review actual O/D and, only if submitted, S; no synthetic ID inference |
| Exact independent input graph | Future reconstruction/readback/ownership design required; no active object reused |
| Execution permission and environment | Not granted; exact artifact, methods, invocation limits, session conditions and cost scope |
| Submission and completion boundary | Future real adapter, same owner turn and post-queue revalidation; callback thread UNKNOWN |
| No active mutation | Mandatory invariant; callbacks may inspect exact refs, never set active trip/config/vias/guidance |

S is not a factory parameter for B with empty vias. A future B-only authorization must review its actual O/D graph; it need not wait for an unused S fixture. The current full D-101 request includes S and cannot be silently bypassed: any B-only request profile requires a separately reviewed explicit adapter/profile before execution. V must have approved S. This distinction removes irrelevant route/S work from factory-only prerequisites without authorizing a shortcut now.

## 3. Source findings and live authority owner

`ActiveGuidanceObservationState` already serializes mutation with its own `@Synchronized` monitor. It privately retains pending/bound LaunchBinding, exact bound trip, start configuration, explicit launch stops, route binding, latest copied primary-route position, and process/launch/observation/guidance/route/location/progress/lifecycle lineage. It is the appropriate authority root; **MainActivity remains an SDK read/event/forwarding adapter**, not a second request owner.

However `capture` is an observation diagnostic, not a request lease issuer. Its value projection compares goal/stops/config, omits exact trip/route references between read A/B, and `priorCaptureInvalidated` can clear after a newer capture. `PlanningRequestCoordinator` currently accepts a caller-supplied simulated reader and rejects DEFAULT/CURRENT_LIVE; its no-dispatch record also requires synthetic S. Public `BOUND` DTOs, a snapshot status, a public process epoch or `hasInvalidatedSnapshot()` cannot authorize a live request.

Add one internal owner-created live input lease within the observer/action layer, sharing the observer monitor. Owner identity must be private reference identity, not a caller string. Do not expose generic live authority construction through the public injected test seam. Do not recreate the D-105 parent/component on each request. Existing offline request behavior remains intact; the live lease is an earlier input-authority object, not a completed S-admitted planning request.

The scalar record binds: process/launch/bound-guidance/observation/guidance/route/lifecycle generations, progress/location sequences, continuous BOUND and START_BOUND, no pending launch, matching start, explicit-empty launch, launch/current D, exact stop states/counts, source and converted O under D-094, full D-095 configuration/start equality, priority/avoid/useMultiRoute, policy versions and finite monotonic deadline. A-remain is optional diagnostic state/value/provenance only. Exact observer/trip/route references and capability token belong only in a private ephemeral lease; records/diagnostics contain no SDK references.

Observer counters currently increment with `+= 1`. When used as lease authority the new integration must fail closed on exhaustion rather than wrap; this is a guard of the selected integration, not a new separate counter project. Reentrant reads, clock/copy failures and final ownership checks must preserve D-101 semantics. A lease is invalid permanently even if later observations return to equal values.

## 4. Exact live read bracket and unique-route rule

Under that same owner: install exclusive admission attempt → sample clock → read A and deep-copy scalar facts with private exact refs → validate/reconstruct supported D/O/config/options/no-waypoint facts → read B → compare exact lineage, scalar/read states and reference identity against A and private bound provenance → final clock/attempt/event/deadline checks → issue private live input lease. No uncontrolled queue hop or public intermediate authority. Preflight repeats current checks against the retained private record/lease. Any intervening event/reentrant invalidation rejects publication. Local serialization never freezes SDK internals: **atomicity=UNPROVEN**.

Trip requirement: both reads' `guidance.trip === boundGuidance.tripReference` under matching continuous launch/start. Non-null residual trip after stop/interruption is insufficient. Changed reference with equal scalar fields rejects. Launch/start alone gives app-local lineage, not a durable provider session ID.

**Choose raw routesOnGuide size exactly one and that element non-null.** Reject null list, unreadable list, zero, any null entry, or size greater than one (including duplicate references). Do not filter nulls, deduplicate or take first before checking cardinality. Bind the sole exact reference under current trip/route epoch; both reads must agree. Existing lease rejects route replacement, even equal-value replacement. After a route event, only a later explicit admission can bind a fresh unique route; no old lease revival. Preserve latest-primary-origin invalidation/repopulation rules; missing location after a route/progress event blocks admission.

The [KNGuidance property reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuidance.html) describes routesOnGuide as current routes and notes retained last-route information after interruption. It does not document that property's index zero as primary. In contrast, [GuideStateDelegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_GuideStateDelegate.html) documents primary-then-alternative order for `guidanceDidUpdateRoutes`'s callback list. A future callback selector could retain exact primary ref, trip/launch association, callback generation and route epoch, invalidate on every relevant event, and require later routesOnGuide consistency by reference. Current code stores only a generic event and cannot establish those associations. Singleton is the smaller safe implementation; do not implement the alternative selector next.

## 5. Event entry precedes reads and forwarding

Current bridge calls `forward()` before `onRouteEvent`, `onLocation` and `onProgress`. MainActivity start/end also forward before observer handling. Location scalar copying occurs even before entering the bridge. Lifecycle pause/stop already notify before SDK forwarding; start/resume call `super` first, and destroy has no explicit observer notification. These paths need one event-entry contract before live leases can be trusted.

Within the observer owner: **retire any current lease/in-flight admission first → mark event processing → update observer facts/read copies → preserve ordinary forwarding exactly once → finish event processing**. Invalidation must precede copy/getter or external forwarding seams that can reenter. During event processing, reject reentrant positive admission/preflight, including after start binding becomes valid; do not let forwarding mint replacement authority halfway through the event. Nested events still invalidate. Use finally to close event processing; copy failure leaves authority retired, does not prevent normal forwarding, and cannot invent valid facts. Forward failure must not restore authority. Do not hold the monitor while joining/waiting for another thread.

| Entry family | Required retirement before external seam |
|---|---|
| ANY location | Always, even equal stationary coordinates, before copyLocationObservation |
| Progress | Always, before navigation forwarding |
| Route check begin/unchanged/error | Always, irrespective of values |
| Route change/update/indoor/out-of-route | Always; retain normal forwarding and update route epoch |
| Guidance start | Retire old authority before reads/forwarding; only matching pending trip can bind new lineage |
| Guidance end/app cancel/stop | Retire before navigation/SDK stop or state reset |
| Launch/reset/lifecycle, including destroy | Retire before relevant SDK/UI/super forwarding that can reenter; sticky loss remains |
| D/stops/config/options/trip/ref/clock/read contradiction | Fail captured attempt/current lease; never damage a newer request via stale failure |

The [location delegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_LocationGuideDelegate.html) and [progress delegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_RouteGuideDelegate.html) allow unchanged member-object reuse. Reference/value equality cannot erase an event. SDK generation/callback thread guarantees beyond the inspected evidence stay UNKNOWN.

## 6. Fixture suitability, authorization and first factory scope

A reviewed `SDK_REQUEST_MECHANICS_TEST_ONLY` synthetic fixture may precede current provider-native S for pure mechanics. **D-097 toy fixture is NOT approved.** Review exact version/hash, meaningful KATEC coordinates and supported road-domain placement, complete D-093 projection, supported poiId/null policy and rpFlag combination, linkFilter/destinationType/indoor state, via placement, provenance, rights/terms and cost boundary. Constructor acceptance is not proof that a fabricated ID/rpFlag is suitable for a real factory or routing request. Insufficient evidence blocks that submitted fixture. No review/approval/contact/call occurs here. Current S remains necessary for current-station claims, not synthetic mechanics or live lease integration.

Fixture review need not precede the selected no-dispatch integration. It and the eventual adapter can later be reviewed on their concrete evidence. Technical suitability is distinct from authorization. Later authorization must specify purpose, exact input/fixture version/hash, permitted methods, maximum B factory and V factory invocations separately, whether routeConfig/useMultiRoute setters and routeWithPriority are permitted, deadline/session/artifact/environment, cost boundary, no provider/search, no guidance/waypoint mutation and Fuel OFF. Do not equate app invocation count with unknown SDK-internal network count. No permission is granted in this audit.

**Do not select first real B versus B/V now:** earlier prerequisites are OPEN. Once closed, B-only factory characterization is the smaller candidate for review; it would prove only correlated independent B creation/input shape. Sequential B/V is not automatically authorized. Factory return alias checks belong to that later execution evidence: B !== active; later V !== active and V !== B. Offline/live-simulated tests can prove rejection control flow only.

Future graph: B = newly reconstructed O + new D + explicit empty vias + csId null unless separately evidenced. V = separate new O + separate new D + exactly one independent S at index zero + csId null. No shared mutable POI/position/list/config/nested graph between active/B/V. [KNSDK](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) names argument four csId, not config, and documents a nullable error/trip completion. This does not establish callback timing/thread or arbitrary synthetic-ID suitability.

Factory-only success and configuration application should be **separate evidence slices**. [KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) describes setRouteConfig as resetting route information. Do not bundle setters or routeWithPriority automatically into first factory characterization. Later own-trip configuration must independently reconstruct, preflight, set, revalidate and read back full config/useMultiRoute before routing. A factory-only diagnostic can bind requested options without claiming they have been applied. Route selection/metadata need not block an earlier factory-only characterization.

## 7. Deferred real submission, callbacks and interpretation

Future final live preflight → install exact D-103-style operation authority → local factory invocation must occupy one synchronous owner turn. If submission is marshalled to main/another required execution context, final preflight happens **after arrival**. The inspected documents do not establish a factory invocation-thread requirement; do not infer one from guidance delegates. No uncontrolled queue hop after final preflight. Release owner after invocation reconciliation; never wait under it for async completion.

Factory/route callback threading remains UNKNOWN. Future adapter marshals into the owner as needed, then revalidates exact request/run/operation/once-only slot/deadline/live lease before interpreting required SDK fields. Mutable callback-object stability across a queue hop must itself be established or fail closed; copying an SDK reference into a closure is not a snapshot. Preserve provisional synchronous callback buffering, callback-then-throw failure, nonrecursive drain, targeted stale failure/drop and no retries. D-103 opaque fake executor is not a real adapter.

ANY location during preflight/invocation/wait/processing retires the request. A late completion drops; no stationary exception, suppression, repeat-until-pass or partial reuse. A future physical attempt may produce SUCCESS or CONSERVATIVE_INVALIDATION; only success supports bounded factory mechanics. Starvation does not alter prerequisite order or weaken invalidation.

Real route response work is later: [KNRoute](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) exposes nullable priority and Int avoidOptions. Require readable metadata and exactly one matching requested option pair; no first-route fallback. No numeric B/V in the successor. Fresh B != active remaining path A; SDK remainDist/remainTime are optional non-arithmetic diagnostics, never V-A/B-A/percentage operands. Traffic revision, map/engine revision, departure semantics, effective server settings and qualified heading/direction/carriageway/time/accuracy remain missing: SAME_CONTEXT_UNPROVEN, atomicity UNPROVEN.

## 8. Decision table — prerequisites BEFORE the selected integration

NO for the selected work itself means it is to be established inside that work, not waived before later real execution.

| Question | YES/NO | Scope |
|---|---|---|
| Current S required before next slice? | NO | No S claim or submission |
| Trusted live owner integration required before next slice? | NO | It IS the selected slice, not an already-closed prerequisite |
| Unique active-route evidence required before next slice? | NO | Singleton authority and tests are integral acceptance conditions of the slice |
| Routeable synthetic fixture review required before next slice? | NO | Deferred actual submitted-payload obligation |
| Fixture already approved? | NO | D-097 toy remains unapproved |
| Explicit SDK call authorization required before next slice? | NO | No factory/setter/route/provider execution |
| New provider evidence required? | NO | No acquisition |
| Physical evidence required? | NO | Source/CI/live-simulated ownership evidence first; no physical PASS claimed |
| Real SDK execution required next slice? | NO | Read-only existing getter adaptation permitted; no planning/mutating SDK method |

## 9. Exact minimum successor implementation and tests

Implement only the internal observer-owned, no-dispatch **live input lease** and necessary read/event adapter changes. Reuse existing D/O/config validators and D-101 ownership/deadline rules; keep the same observer monitor and private authority. Extend the live read adapter to preserve route read state/cardinality and sole exact reference, not firstOrNull. Wire event-entry invalidation before reads/forwarding and prevent admission during event processing. Retain normal guidance forwarding once and sticky lifecycle loss. MainActivity holds no request state; it may supply read/copy/forward closures only.

Do not silently enable `PlanningBoundaryInvocationMode.CURRENT_LIVE`, accept synthetic S as current, or manufacture a full `PlanningRequestRecord` without its required S. Keep that full offline coordinator's existing rejection rules. The new owner-created input lease is a prerequisite consumable only by a future separately scoped request-admission adapter; it conveys no SDK call or Fuel permission. Tests use private simulated SDK observations, not approved route fixtures. No new UI/button, automatic admission/retry loop, fake-executor attachment to real guidance, real executor, factory/setter/route/provider call or numeric output. Any extraction of shared validation must preserve all existing tests and policy outcomes.

Minimum source scope: `ActiveGuidanceSnapshot.kt` / a small internal action-layer lease companion, necessary shared boundary validation only, `MainActivity.kt` read/event adapters, focused observer/lease/boundary tests and provenance/status/handoff docs. No backend, SDK upgrade, version bump, local APK, physical, AWS, secrets, fixture approval, guidance mutation or Fuel changes. Existing detached diagnostics remain non-authoritative and sanitized.

| Future test group | Required assertion |
|---|---|
| Positive live-simulated lineage | Owner's actual launch→trip-bind→matching-start→location path, raw singleton, supported D/O/config/options and deadline issue only private live input lease |
| Route/trip negatives | Null/unreadable/zero/multiple/null-element/duplicate-element lists reject; residual trip and wrong bound start trip reject; no first/filter fallback |
| Exact references | Equal scalars/new trip or route refs reject in either A/B and later preflight; wrong owner/stale/copied handle cannot authorize |
| Joint inputs | A/B lineage/scalar/read-state mismatch, D/O/config/options/start mismatch, stop null↔empty transition, nonempty/unreadable stops, pending launch, missing origin reject |
| Event coverage | ANY identical-location, progress, unchanged/error route-check, route change/update/out-of-route, stop/end/cancel, lifecycle/destroy, reset/new launch invalidate permanently |
| Entry/reentry/exception | Old preflight fails from copy/getter/forward seams; new admission rejected until event finishes; nested event still invalidates; copy/forward exceptions never revive; forwarding once; no join under owner |
| Lifetime | Supersession, fresh capture after invalidation, stale timeout, exact deadline, backwards/changed epoch, exhausted counters fail closed; no component/nonce reset |
| No scope promotion | Offline DEFAULT/CURRENT_LIVE still reject full planning requests; synthetic S never becomes current; live lease never dispatches or advertises current authority in detached text |
| Regression | Preserve all 166 historical tests, expand owner/bridge integration coverage, report actual counts and CI; static no new factory/setter/route/provider calls, no active mutation |

Tests are NOT RUN in this audit. Minimum future physical test for this implementation slice: none. Subsequent separately scoped device observation may verify real event/lease wiring; it must not be conflated with factory mechanics or silently assigned now.

## 10. Provenance, preserved plans and remaining OPEN

Mandatory plans/handoff and specified evidence/source/test sequence reviewed. Fifteen relevant local source/test/audit/status/contract blobs matched the guarded remote tree; MASTER/PHASE v1.4 and DECISIONS read directly at that SHA because their local mirrors can be stale. No AGENTS.md in the remote tree. No tests, SDK class execution, build, physical experiment or provider request ran.

Pinned KNSDK 1.12.8-hotfix02 classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` verified. Static class-file descriptors corroborate KNBaseSDK factory `(KNPOI, KNPOI, List, String, Function2) -> void`, KNGuidance trip/List getters, KNTrip routeConfig/useMultiRoute getters/setters and typed priority/Int/Function2 route method, and KNRoute option getters. Public references linked above were accessed 2026-09-22 and are rolling, not asserted version archives. Signatures do not prove runtime behavior. No undocumented internal accessor is selected.

MASTER/PHASE v1.4 and ASRA_LEARNING_DATA_FLYWHEEL.md remain unchanged; conversational voice, barge-in/resume and learning requirements remain preserved future product work. No DECISIONS change is necessary: this audit narrows an existing prerequisite and records it here and in current pointers.

After future §9 PASS, live physical behavior, full approved real request admission, fixture/input suitability, exact call scope, real adapter/thread/object-lifetime/alias/config/route behavior, current-S/provider and interpretation/production gates remain OPEN. G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation/execution OFF. Null stops globally UNKNOWN; no multi-stop authority, durable session identity, same-context or SDK atomicity promotion. Stop after this documentation commit and remote-main verification.
