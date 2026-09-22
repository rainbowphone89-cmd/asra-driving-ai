# Phase 5 G6 — Post-D-080..D-084 next-slice design/evidence audit

Date: 2026-09-22
Decision: D-085
Reviewed main: `26d6a205812c940d9fe6453cb022ca39a17a03f1` (actual main verified before reading)
Scope: DESIGN / EVIDENCE AUDIT ONLY. No new runtime, build, CI or physical PASS.

## 1. Verdict

**Audit complete. Select A, narrowly scoped to sticky observer continuity and launch-to-start binding before any active-trip planning probe.**

EARLIEST TRUE BLOCKER: **the observer does not enforce a continuously bound launch → observed SDK start → current trip lineage after continuity loss.** This is a concrete prerequisite inside G6-ACTIVE, not a new gate. A new location callback or a second capture can erase evidence of a broken observation lineage without establishing a new one.

This finding is from static control-flow analysis, not a newly executed regression or device failure. D-083 and D-084 remain valid in their tested bounded scopes. Neither tested a lifecycle gap followed by renewed location callbacks.

B (separate planning objects) is technically plausible as a later mechanics diagnostic but is not the immediate slice. C (another preliminary research-only task) is not selected: the local continuity defect and minimum fix can be specified from existing typed code without new SDK semantics. General metadata collection, moving tests, remaining-waypoint qualification and provider acquisition are not bundled into A.

G6-ACTIVE = OPEN. G6-EXEC = OPEN. Fuel waypoint mutation/execution = OFF.

## 2. Evidence reconciliation

| Record | What is established | What is not established |
|---|---|---|
| D-080 | Read-only observation design, conservative invalidation, local vs SDK identity distinction, no null-to-empty inference | No execution snapshot or live baseline equivalence |
| D-081 | Recorded CI success for the v0.5.19 observer; 15 new unit cases, Android 60 PASS and backend 479 PASS historically | Existing lifecycle test checks invalidation, then SDK reset; it does not check recovery by a new location after a gap |
| D-082 | Local v0.5.19/code48 APK provenance, source and signer consistency recorded | Not a new semantics guarantee |
| D-083 | One stationary, ordinary, explicitly no-waypoint active readout: goal equality, route/key/location presence, stable local bracket, zero observer mutations | SDK null-stop meaning, full target fields, durable lineage, heading/time/accuracy, atomicity, provider context |
| D-084 | Same APK rejects after ordinary user stop; trip/goal/route absent although raw/matched observations can remain | Not a lifecycle-gap, stale-start or asynchronous-planning test |
| D-079 (preserved) | Synthetic no-guidance O→S→D target/order mechanics and +759 m / +198 s arithmetic | Not active remaining-route baseline, live detour qualification or execution authority |

The v0.5.19 provenance record remains unchanged. No D-079/D-083/D-084 retest is requested by this audit. Historical PENDING entries in old records are superseded by their later bounded results, not newly failed.

Mandatory documents were read in the requested order before code and official documentation. Source tree inspection found no AGENTS.md.

## 3. Current code evidence

Paths below are under `app/android/app/src/` at the reviewed SHA:

- `main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt`, blob `b14c5aa7f8401db32cd4992d06d058045c27329f`.
- `main/kotlin/com/rainbowphone89/asra/MainActivity.kt`, blob `e34cccf25a5d9070c540beed51ead66be3ab323b`.
- `test/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshotTest.kt`, blob `cc99df8329e8d9be25ebc3754f7331277adfa603`.
- `app/android/app/build.gradle.kts`: version 0.5.19/code48, KNSDK `1.12.8-hotfix02`.

### First dependency: sticky continuity is missing

`onLifecycleDiscontinuity` increments an epoch, clears latestLocation and calls invalidate, but leaves guidanceStartObserved and launchManifest intact. `capture` does not use lastSnapshotInvalidated or a persistent continuity-lost predicate in its acceptance decision. It overwrites the invalidation state with the latest capture result.

Static counterexample using the current typed state API:

1. Record launch manifest; observe start; receive primary-route location; capture.
2. Call onLifecycleDiscontinuity for background and foreground.
3. Receive a new primary-route location.
4. Capture the same matching SDK trip/goal/route.
5. The bracket is stable and every current status branch can pass, producing OBSERVATION_CAPTURED without a new launch/start binding.

This is not a claim that it occurred during D-083. It shows why that status cannot become planning eligibility.

Similarly, trip replacement is compared only with the previous capture token. The first capture of a replacement rejects, but stores the replacement token; a second capture can accept it. A repeated read is not requalification.

`onGuidanceStarted()` takes no launch generation or trip association. `recordLaunchManifest` is a mutable single slot before asynchronous makeTrip/route completion. There is no observer generation binding between those completions, the particular trip passed to guidance, and the start callback. A late start or overlapping ordinary launch must not certify whichever manifest happens to occupy that slot.

### Later dependencies, not added to the immediate slice

- POI observations copy integer position, poiId and rpFlag only; blank strings become null. linkFilterType is not captured. D-083 goal equality therefore means equality of this four-field projection, not complete arrival-target equivalence.
- vias/passedVias getter errors and SDK null both become null through runCatching/getOrNull. Their unknown state is safe for readout, but cannot certify remaining stops. passedVias is displayed, not reconciled for occurrence progress.
- guideStateAvailable reports successful getter access, not an interpreted active state.
- routeKeyPresent is only a Boolean. identityHashCode tokens are local change hints, not collision-free SDK identities or revisions.
- primary coordinates are copied internally from the location callback, but the returned diagnostic result carries presence only. There is no immutable planning-input envelope with O/D/options.
- roadContextPresent is assigned from primary != null; it does not prove carriageway, legal approach, heading, or complete road-field qualification.
- progressSequence counts route-guide callbacks; it is not remaining-distance or passed-stop progress.
- priority/avoid are read; full routeConfig/effective options are not.
- Header equality brackets callback counters; monotonic capture begin/end and GPS measurement semantics are not supplied. Do not infer freshness from it.

## 4. Remaining predicate matrix

Verdicts use the requested four categories. A bounded closure applies only to the explicitly named observation, never to the full live gate.

| Predicate | Verdict | Evidence and remaining boundary |
|---|---|---|
| Active guidance authority: observed start plus current trip/route in uninterrupted stationary sample | CLOSED FOR BOUNDED SCOPE | D-083 active readout and D-084 post-stop rejection; arbitrary SDK state interpretation remains unqualified |
| Trip/session lineage | PARTIAL | App epochs/start exist; launch association, sticky continuity and durable SDK identity are not established |
| Original D binding | PARTIAL | Four copied fields match launch in D-083; complete target/link constraints and continuous session binding not proven |
| Remaining waypoint occurrence/order | PARTIAL | Explicit-empty launch is independent evidence for narrow no-stop scope; general remaining sequence is unqualified |
| Passed-via semantics | PARTIAL | Documented passed-stop list surface; null meaning, duplicate occurrence mapping and relationship to vias are unresolved |
| Current route lineage | PARTIAL | Current route/key presence and event counters; replacement can be accepted on later capture; no SDK revision guarantee |
| Route progress | PARTIAL | Callback counting/invalidation available; no qualified remaining-path occurrence/progress record |
| Current primary-route origin | PARTIAL | D-083 callback primary-route position presence; no fully bound immutable origin/metadata envelope |
| Heading/direction | MISSING | No usable semantics retrieved for pinned GPS data; no defaults inferred |
| Measurement time/freshness | MISSING | Measurement clock/age and accepted freshness policy absent; receipt/capture time is not measurement time |
| Accuracy | MISSING | Units, validity and qualification policy absent from inspected GPS reference |
| Lifecycle continuity | PARTIAL | Loss is observed but not latched against later capture; earliest concrete blocker |
| App-local stable bracket | CLOSED FOR BOUNDED SCOPE | D-083/D-084 counter equality only; observed races can be rejected |
| SDK execution-grade atomic snapshot | MISSING | No cross-object transaction/snapshot/serialization guarantee established |
| Same-context baseline equivalence | MISSING | Neither active-remaining-path equivalence nor shared traffic/map/departure authority established |
| Active-derived planning eligibility now | BLOCKED BY ANOTHER GATE | Blocked by launch/session continuity prerequisite within G6-ACTIVE |
| Qualified detour / execution | BLOCKED BY ANOTHER GATE | Requires qualified A/B/V/context and remaining downstream gates; observer readout is not authorization |

## 5. D-084 authority precedence

For any later diagnostic eligible to consume active-trip inputs, all of the following are conjunctive requirements:

1. A currently valid app-local launch/start association with no subsequent stop, reset, unexplained trip replacement or observation gap.
2. Current SDK trip and original-D binding.
3. Current route plus route lineage and a primary-route observation belonging to the same local generation.
4. Required bracket and input-consistency checks.

Failure/UNKNOWN of an earlier authority predicate vetoes later location evidence. rawPresent, matchedPresent, recent callback count, launch manifest alone, UI guidanceActive, retained route objects and matching coordinates can never promote a stopped or continuity-lost trip. A primary-route point itself also cannot repair missing session authority.

D-084 is specifically BLOCKED_NO_ACTIVE_GUIDANCE. Lifecycle loss should be distinguishable as BLOCKED_CONTINUITY_LOST, not falsely presented as proof that ordinary guidance has stopped.

## 6. Ordered dependency chain

This is the order for qualifying use of active-trip data, not an assertion that every research activity is serial:

1. **Launch/start/current-trip continuity admission and sticky invalidation** — earliest true blocker; selected A.
2. Immutable active-derived O/D/remaining-stop/context observation envelope, complete target copying and validated no-stop restriction (general stop-progress semantics later).
3. Separate-object planning mechanics and asynchronous generation rejection, only after an explicit later go/no-go decision for a stationary diagnostic.
4. Authoritative current remaining-path baseline equivalence, provider traffic/map/model/departure coherence and measurement/freshness qualification. A mechanics diagnostic at step 3 cannot satisfy these by relabelling a newly optimized route.
5. Applicable destination/access/numeric/rights/coverage/ranking evidence and other existing Fuel dependencies.
6. G6-EXEC serialization, recheck, mutation preservation, failure recovery and proposal-bound confirmation.

The provider gaps at step 4 are independent and real. Fixing step 1 does not imply the rest are solved or that a live planning probe is automatically authorized.

## 7. Exact minimum next implementation and evidence

One Sol Medium slice: **read-only observer launch/continuity hardening**. Modify only observer state, its existing ordinary-launch/delegate/lifecycle instrumentation, associated synthetic tests, necessary version/build metadata and handoff. Preserve navigation behavior and callback forwarding. Do not redesign ordinary guidance or automatically stop/restart it.

Minimum behavior:

- Separate pending launch, observed bound session and broken continuity. Use process-local generation counters explicitly labelled APP_LOCAL; never name them SDK session/revision.
- Bind the captured launch manifest to the particular ordinary launch attempt and the trip passed to guidance. At the observed start callback, read/compare the current trip association and copied goal/stops. A callback alone cannot consume an old, failed, superseded or unrelated pending launch.
- Guard observer bookkeeping at asynchronous completion boundaries with the launch generation. Late success/failure must not replace or clear a newer observer manifest. These guards grant no route/execution authority.
- Use explicit in-process reference association or a collision-free app-local registry for this limited matching; equality of identityHashCode integers alone is not proof. These references are ephemeral identity hints only, never mutable planning inputs.
- A pause/background/delegate gap during pending/bound observation, SDK reset, stop or unexplained trip replacement revokes the old binding and clears sensitive observation state. Keep a non-sensitive sticky reason. Initial foreground events before a launch must not prevent a later legitimate new launch.
- Foreground/resume, repeated capture, location/progress/route callbacks and unchanged goal/route keys cannot clear the revoked state. An unsolicited started callback without a new matching pending launch cannot clear it.
- Only a newly observed ordinary launch/start association can establish a new bounded session after loss. Observer never initiates that launch. This conservative rule may refuse a still-running ordinary trip after backgrounding; it must not interrupt that trip.
- Route/location/progress changes still invalidate old capture generations. Distinguish such new observations within a continuously bound session from irreversible loss of the session binding. Do not permanently forbid ordinary refreshed observations just because locationSequence changed.
- Require current trip/goal/route and bounded primary-route observation on capture. Stable bracket is additional evidence, not continuity restoration. Unknown/unreadable SDK state remains explicitly unqualified.
- Expose only bounded reason codes and local generations: e.g. continuity_state, launch_binding, observation_generation, old_generation_invalidated, observer_mutation_calls=0, fuel_execution=OFF, atomicity=UNPROVEN. No raw coordinates, names, keys or provider payloads.
- Keep null stop observations UNKNOWN; keep heading/time/accuracy UNKNOWN. No new GPS getters, inferred enum values, SDK upgrade, route calculation, Fuel search or planning objects in this slice.

Minimum meaningful synthetic cases (new assertions, not a rerun request for prior physical tests):

| Case | Required result |
|---|---|
| Bound session → background/resume → new primary location → capture twice | Both blocked for continuity loss; second capture cannot erase reason |
| Trip replaced → capture twice | Both blocked until new matching launch/start; no acceptance by adopting last token |
| Pending launch A superseded by B; late A success/failure/start | Cannot certify/clear B; ambiguous association fails closed |
| Stop/reset/gap followed by location or unsolicited started callback | No resurrection without matching new pending launch |
| New legitimate ordinary launch/start after loss | New local generation; old observation remains unusable |
| Route/location/progress event within continuous session | Old generation invalid; a new bounded observation allowed only with current required data |
| Observer refusal during otherwise continuing guidance | UI/audio callbacks forwarded; observer initiates no SDK/provider/mutation calls |

Use existing regression/build verification only in the subsequent implementation session. That session prepares a new diagnostic artifact and records source/CI provenance, then stops before credentialed physical evidence. No build or tests were run in this audit.

## 8. Minimum future physical test definition

A single new lifecycle-continuity scenario after implementation, CI, local-key artifact verification; not an instruction to test v0.5.19 again:

1. On a safely stationary device, use the existing ordinary flow to start one no-waypoint destination. Establish the instrumented launch/start association.
2. Background the app once using Home, then return once. Do not stop guidance or edit destination/stops.
3. When a new location callback is observed, invoke the read-only diagnostic once. It must remain BLOCKED_CONTINUITY_LOST (or a more restrictive non-ready state) with old generation invalid and no observer mutation.
4. Return sanitized diagnostic screenshots. Record whether ordinary guidance continues; the observer must not have stopped/restarted/edited it.

No driving, Fuel probe, route comparison, waypoint insertion or D-084 stop/retest is needed. If no new location callback occurs, record evidence incomplete for the specific post-gap callback branch; do not loop to force PASS. Recovery, stale callback and double-capture cases are synthetic in the minimum slice, not extra physical sessions.

## 9. No-waypoint and metadata decisions

**launch_stops_explicitly_empty=true is sufficient as the stop-manifest basis of a future strictly no-waypoint mechanics diagnostic, conditional on continuous launch/session binding and absence of any contradictory stop observation. It is not sufficient to run that diagnostic now.**

No arbitrary vias/passedVias-null trip is eligible. Preserve SDK null/error uncertainty separately; any observed nonempty vias or passedVias in this restricted session rejects it. Never derive zero by subtraction or null coalescing. General multi-stop work needs occurrence-index/order semantics, including repeated identical POIs; set subtraction is forbidden.

| Metadata | Stationary read-only/limited future mechanics diagnostic | Qualified active baseline, including stationary execution; moving production |
|---|---|---|
| Heading/direction | May remain UNKNOWN if diagnostic claims no direction/carriageway preservation and invokes no execution | Must obtain qualified direction constraints/equivalence; stationary does not waive the production predicate |
| Measurement time | Local callback/generation and receipt/capture interval may describe observation only; no freshness claim | Measurement/source clock and justified freshness policy required |
| Accuracy | May remain UNKNOWN for presence/copy mechanics only | Qualified validity/uncertainty evidence required for claimed origin/route scope |

These are claim boundaries, not invented numerical tolerances. REST's optional angle does not prove KNSDK heading semantics. No north=0 fallback, GPS age inferred from callback receipt, traffic speed used as vehicle speed, or invented stationary speed threshold.

## 10. Conditional future planning design — deferred, not the next task

The following fixes the boundary if a later audit admits B. It does not authorize provider calls now or automatically after A.

- Never call routeWithPriority, setters, add/remove vias, start/stop or configuration mutation on the active KNTrip. Use two newly created independent planning trips/routes. No shared mutable KNPOI/config/list object aliases to active guidance.
- O: scalar-copy the finite primary-route position from one admitted observation generation. Preserve full precision and a documented conversion policy if a planning constructor needs integer coordinates. Bind to its process/launch/guidance/route/progress/location/lifecycle generation. No DeviceLocationController fix, original launch origin or synthetic D-079 O substitution. Position-only reconstruction must state direction/road-link preservation UNPROVEN.
- D: copy original launch targeting values and verify against current SDK values. Current four-field projection is insufficient for full link/arrival constraints; preserve supported provider targeting fields/null/blank distinctions or block the relevant claim. Never use destination name as identity.
- Remaining stops: initial diagnostic only admitted explicit-empty launch with continuous binding and no contradiction. For eventual supported stops, preserve the identical remaining occurrences in order, including duplicates, without deduplication.
- Eventual S insertion: next stop/index zero before all original remaining occurrences, original D still final. S uses the independently bound provider-native entrance; no centroid substitution or new station acquisition authorization here.
- Generation: B-plan and V-plan consume one immutable local input envelope and request generation. Both responses must carry that same generation; recheck before dispatch, completion and publication. Any stop/start/gap/trip/goal/stop/route/progress/location/config change, timeout, partial result or newer generation invalidates the pair. No new+old mixing or automatic retries.
- Context: record exact effective priority, avoid, routeConfig, vehicle/fuel/Hi-pass/restrictions, alternatives and supported defaults under the pinned SDK. Unknown effective fields remain UNKNOWN, not equal by omission. Separate configurations must compare equal where supported; equality of inputs does not establish server context.
- Claim: call fresh routes B-plan/V-plan diagnostic recomputations, not qualified B/V evidence. A new O→D plan is not automatically the active remaining route. CURRENT_ROUTE_BASELINE_UNPROVEN and SAME_CONTEXT_UNPROVEN remain blocking. No Fuel recommendation, ranking, confirmation, mutation or execution can consume them.

## 11. Official documentation and same-context finding

Public pages inspected 2026-09-22. The [Kotlin reference index](https://developers.kakaomobility.com/reference/android-ref-kotlin/) displays 1.12.8-hotfix02, matching the repository pin. URLs are rolling, not immutable archives. Availability in documentation is not a new compiled or device result.

| Source | Narrow finding |
|---|---|
| [KNGuidance](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuidance.html) | State/trip and main-thread callbacks; routes can retain prior information after interruption |
| [GuideStateDelegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_GuideStateDelegate.html) | Start/end and route updates; unchanged geometry does not exclude data updates |
| [KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) | Goal, nullable vias/passed list, configuration, asynchronous planning and remaining totals; no inspected null/occurrence or atomic context contract |
| [KNGuide_Location](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuide_Location.html) | Primary-route location distinct from raw/matched GPS; matched GPS can equal raw when no route exists |
| [LocationGuideDelegate](https://developers.kakaomobility.com/reference/android-ref-kotlin/interface-KNGuidance_LocationGuideDelegate.html) | Unchanged subobjects can be reused; copy observations, not assumptions from object reuse |
| [KNLocation](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNLocation.html) | KATEC route position and road context; traffic speed is segment average, not vehicle heading/speed authority |
| [KNRoute](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) | Route ID/options/totals and remaining-from-location surfaces; no established shared traffic epoch or cross-object revision |
| [KNPOI](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html) | Target fields and link filter exist; current observer copies only a subset |
| [KNRouteConfiguration](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRouteConfiguration.html) | More context than priority/avoid; public spelling inconsistencies require pinned typed verification |
| [KNGPSData](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGPSData.html), [KNGuideState](https://developers.kakaomobility.com/reference/android-ref-kotlin/enumerate-KNGuideState.html) | Retrieved page bodies provide no usable member/enum semantics; this is an evidence gap, not proof no capability exists |
| [Automobile directions](https://developers.kakaomobility.com/guide/navi-api/directions.html), [multi-waypoint directions](https://developers.kakaomobility.com/guide/navi-api/waypoints.html) | Inputs/options and route summaries documented; no inspected SDK-active-path/shared-snapshot equivalence contract |

**Same-context answer: NOT ESTABLISHED.** This is the audit's inference from the inspected contracts, not a vendor statement that equivalence is impossible.

Exact missing provider evidence:

1. Binding a current SDK primary route and progress to an authoritative remaining path under the same observation.
2. Shared or demonstrably equivalent traffic dataset/model revision for active remainder and each newly calculated plan, including how route-data refresh is identified.
3. Compatible routing-engine/map/network revision; constructor names or drkey do not certify these.
4. Common departure epoch and time-dependent segment propagation semantics across routes.
5. Computation/source timestamps, clocks/precision and a justified freshness/equivalence policy.
6. Effective option/vehicle/origin-direction application and response targeting consistency.

Concurrent calls, one app generation, same destination/options, similar totals and close response times cannot fill those gaps. SDK remainDist/remainTime availability is useful but does not make subtraction from a fresh via route valid. Full KNRoute totals are not current remaining totals. REST transaction IDs are not traffic snapshots. No new baseline definition, claim relaxation or silent active reroute is adopted.

## 12. Open state and stop boundary

After A, the following still remain OPEN/unqualified: durable SDK lineage and complete revision notification; general remaining/passed-stop semantics; complete target/route/config binding; heading/time/accuracy; SDK atomic snapshot; current remaining-path/provider-context equivalence; production freshness; G6-DEST/CONTEXT/TIME/ACCESS/NUMERIC/RANK/RIGHTS; G6-EXEC and all unchanged applicable G1–G5/G7/G8 obligations.

No Android/backend change, APK build, live route/provider call, AWS action, secret read, vendor contact, account/key action, KNSDK upgrade, waypoint mutation or Fuel activation occurred in this audit. No runtime/CI/physical test result is newly claimed.

The sole active successor is in [CURRENT_HANDOFF](ASRA_CURRENT_HANDOFF.md). This session stops after the documentation commit.
