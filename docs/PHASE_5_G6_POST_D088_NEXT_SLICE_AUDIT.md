# Phase 5 G6 — Post-D-088 next-slice design / evidence audit

Date: 2026-09-22
Decision: D-089
Reviewed main: `266b3ab8329c383aa9f596ed28919652a5f243bc` (exact match verified before mandatory reads).
Scope: audit/documentation only. No new runtime, CI, APK or physical PASS.

## 1. Verdict and single earliest blocker

**Select A: one read-only, immutable target/configuration/origin observation-envelope hardening slice.**

**EARLIEST TRUE BLOCKER: no lossless, generation-bound active-derived planning-input envelope exists.** Its first concrete failure is incomplete original-D copying: equal coordinates/poiId/normalized rpFlag can conceal a different link filter or discarded null/blank value. This is one input-preservation prerequisite inside G6-ACTIVE, not a new gate and not a list of equally urgent global gates.

D-088 closes the bounded sticky local-continuity prerequisite. Do not repeat it or elevate it to durable SDK session identity. The next boundary is handing copied inputs to a separate planner without silently changing the target or requested configuration. Current code cannot do that yet. Strengthening observation only is smaller than introducing asynchronous route calls while also repairing their inputs.

B is a justified later mechanics step after this envelope is verified; it is not selected now. C is required for qualification but does not block all mechanics research. D (a separate research-only prerequisite) is unnecessary: pinned typed evidence below supports a concrete, bounded observation implementation. Unsupported semantics remain explicit rather than requiring speculative getters or a vendor enquiry.

G6-ACTIVE = OPEN. G6-EXEC = OPEN. Fuel waypoint mutation/execution = OFF.

## 2. D-080..D-088 reconciliation

| Record | Preserved evidence | Limit |
|---|---|---|
| D-080 | Read-only observation design; atomicity and local/SDK distinctions | Not an execution snapshot |
| D-081 | v0.5.19 observer implementation and recorded CI PASS | Historical implementation evidence, not complete envelope |
| D-082 | v0.5.19 local artifact PASS | Provenance only |
| D-083 | Stationary ordinary no-waypoint active readout PASS (bounded) | Four-field goal projection, priority/avoid and presence observations only |
| D-084 | Post-stop rejection PASS (bounded), despite residual raw/matched observations | No location-based resurrection |
| D-085 | Identified sticky continuity/launch association as first prerequisite | Its next-slice selection is now completed by D-086..D-088 |
| D-086 | v0.5.20/code49 implementation and CI PASS; guarded launch callbacks and exact in-process trip association | App-local association, not durable SDK identity |
| D-087 | v0.5.20 local-key build/signature/artifact PASS | Historical physical-PENDING wording superseded by D-088 |
| D-088 | One background/return sample remains LOST / ACTIVITY_PAUSE / no binding / guidance-start false, despite resumed SDK observations | Sticky lifecycle continuity-loss physical PASS only |

D-079 synthetic O→S→D mechanics PASS remains preserved. No completed physical evidence is reopened. D-088's `old_generation_invalidated=false` is not continuity authority: there was no pre-gap diagnostic snapshot. The loss/binding/start indicators establish this bounded result. Stable brackets still leave `atomicity=UNPROVEN`.

## 3. Source and pinned SDK evidence

Mandatory documents were read in order, then current code and official/versioned sources. The complete repository tree contains no AGENTS.md. Relevant source at the reviewed main:

| Path | Blob SHA |
|---|---|
| app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt | 267f89a6c3d1e20bdc014eb181517fde3a652c91 |
| app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt | e1749ffee76243ec1581431e51c7259791ccbb80 |
| app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshotTest.kt | cca88c304ea367ef23f15464ed478b030baf34e9 |
| app/android/app/build.gradle.kts | e3c7a59cdbad15c4ca39914dcd0c2907aa2f27df |

The [official Kotlin index](https://developers.kakaomobility.com/reference/android-ref-kotlin/) displays 1.12.8-hotfix02. Rolling reference pages were read on 2026-09-22; they are not immutable archives.

The exact [knsdk_ui 1.12.8-hotfix02 AAR](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar) was downloaded as a public dependency and inspected statically, without loading/executing SDK classes or building an app:
- bytes: 31,732,161;
- SHA-256: `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`;
- classes.jar SHA-256: `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`.

Class-file method names/descriptors below are from that UI artifact, not assumed from the non-UI distribution. JVM public visibility does not automatically mean supported Kotlin API or documented semantics. Mangled internal accessors and obfuscated members are excluded from the implementation contract. Future compilation must confirm Kotlin accessibility against the unchanged pin.

### Current code gaps

- `copyPoiObservation` copies integer x/y, poiId and rpFlag; `takeIf(isNotBlank)` collapses blank into null. No linkFilterType or destinationType is copied.
- `beginLaunch` copies this projection; `onGuidanceStarted` and `capture` compare only that projection.
- `capture` tests vias against the launch but merely returns passedVias. A nonempty passedVias is not a current no-stop veto.
- `runCatching/getOrNull` merges getter failure with SDK null. These must be separate observations for the next admission contract.
- Configuration binding is `Pair<String?, Int?>` for priority/avoid, not KNRouteConfiguration. Launch passes null configuration to makeTrip; this does not prove effective defaults.
- Primary KATEC doubles exist internally in latestLocation, but the returned snapshot contains presence booleans, not copied O/D/config values. No immutable planning envelope is returned.
- `roadContextPresent = primary != null` does not establish direction/carriageway. progressSequence is callback count, not remaining distance.
- Existing loss/recovery, reference association and generation behavior remains the basis, not a new SDK identity.

### Target surface: copy without weakening D

[KNPOI reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html) documents position, poiId, rpFlag and linkFilterType. The pinned UI class confirms getters for those, plus name/address, destinationType and indoorInfo.

Minimum supported target projection: exact IntPoint x/y, exact nullable poiId and rpFlag (including empty strings), linkFilterType, and the typed destinationType value as an opaque preservation token. Name/address may be copied locally for reconstruction but never establish identity. Capture launch, matching start and current D consistently. Do not invent arrival angle or RPFlag.

The artifact's link-ID accessors are `getLinkId$app_knsdk_publicKnsdk_uiRelease` / corresponding setter. They are mangled internal accessors, not a documented external link-ID contract. Do not call them, reflect into them, or demand an invented public linkId field. Full resolved arrival-link equivalence remains UNKNOWN.

indoorInfo uses an obfuscated type with no qualified contract here. Observe only supported availability/null presence; a non-null or unreadable unsupported target extension blocks future reconstruction admission. Do not discard it or claim deep copying from the KNPOI copy constructor. Scalar equality proves the named projection only, never all hidden arrival constraints.

### Configuration surface: priority + avoid is insufficient

[KNRouteConfiguration reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRouteConfiguration.html) lists vehicle/fuel/usage/Hi-pass/dimensions and nested options. The pinned getters confirm:
- carType, fuel, useHipass, usage;
- carWidth, carHeight, carLength, carWeight (actual getter is getCarWidth, not the table typo carWitdh);
- freightOption, autonomousDrivingOption, **preferredRouteOption** (the last is absent from the inspected public table).

Pinned nested scalar getters:
- freight: avoidUTurn Boolean, avoidLaneCnt Int, avoidWaterProtection Boolean, avoidCityRestriction KNFreightCarType;
- autonomous: useAutonomousDrivingLink Boolean, oddId Int;
- preferred: predefinedOptionType KNPredefinedOptionType, predefinedOptionExtra String.

Capture these supported values/null/read-failure states without sharing SDK objects. Preserve opaque enum/string values without inventing semantics. Also capture KNTrip.useMultiRoute and the current primary route's typed priority and avoidOptions. A fieldwise equality check binds observed values, not server-effective options. In particular, unknown defaults, road-event/traffic behavior or unsupported nested meaning remain UNKNOWN.

A mechanics call with explicit unrelated defaults could test API plumbing, but would not test preservation of this active trip's inputs. That weaker experiment is not the selected B. Known supported inputs must first be copied and bound; unqualified options cannot silently disappear.

### Origin surface: position mechanics is narrower than direction

[KNGuide_Location](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGuide_Location.html) distinguishes primary-route position from raw/matched GPS. [KNLocation](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNLocation.html) describes KATEC position and road/traffic attributes; trafficSpd is segment traffic, not vehicle heading.

Pinned getPos returns **DoublePoint**, despite the rolling table's FloatPoint. Copy those doubles exactly and require finite values. Typed getRoute/getDistFromS/getLinkIdx/getPolyIdx exist, but their presence does not qualify direction or durable progress semantics. Do not reinterpret indices as heading or add them as mandatory production facts from names alone.

A continuously bound primary-route position is sufficient for a later stationary **position-copy** mechanics probe once returned in the envelope. It is not direction/carriageway/heading-qualified O. A later integer planning constructor needs an explicit conversion/precision policy; do not silently use toInt and claim exact origin equality. This read-only slice retains doubles and performs no conversion.

[KNGPSData reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNGPSData.html) still supplies no usable member semantics in the retrieved body. Heading/time/accuracy remain UNKNOWN. Receipt time is not measurement time; stationary protocol is not an inferred speed threshold.

## 4. Strict no-waypoint admission

**Yes:** launch_stops_explicitly_empty=true + continuously bound legitimate launch/matching start + no contradictory stop observation is sufficient as the stop basis for a strictly no-waypoint diagnostic. It does not by itself certify target/config/origin completeness.

Require both readable vias and readable passedVias to be either explicitly empty or SDK-null; preserve SDK-null as UNKNOWN, justified by the independent empty launch, never by null-to-zero inference. Any nonempty list vetoes this bounded scope. A getter error is not a readable null and blocks envelope admission. Any launch/session gap, goal contradiction, stop edit or loss invalidates the envelope.

No multi-stop support, passed-stop subtraction, POI-ID set subtraction, deduplication or global null semantics are added. The current observer's passedVias omission is handled within the envelope admission predicate, not a new reopening of D-088.

## 5. Remaining predicate matrix

| Predicate | State now | Consequence |
|---|---|---|
| Sticky launch/start continuity | Bounded physical PASS | Retain D-088; not durable identity |
| Durable SDK session and complete revision coverage | UNKNOWN / OPEN | No execution-grade authority |
| Explicit-empty launch stop basis | Sufficient conditionally | Null globally UNKNOWN; add passedVias/read-error veto |
| Lossless supported D projection | PARTIAL | First concrete envelope blocker |
| Full resolved arrival-link/entrance equivalence | UNKNOWN / OPEN | Not established by copying |
| Observed route configuration | PARTIAL | priority/avoid only; full scalar copy required |
| Server-effective settings | UNKNOWN where unqualified | No equality by omission/default |
| Primary-route position-copy source | AVAILABLE, bounded readout PASS | Bind exact finite doubles into envelope |
| Direction/carriageway/heading | UNKNOWN | Mechanics only, no production origin claim |
| GPS measurement time/accuracy/freshness | UNKNOWN | Local clocks cannot replace them |
| App generation and stable bracket | AVAILABLE / bounded | Detect observed changes only |
| SDK atomic snapshot | UNPROVEN | D-088 does not change this |
| SDK remaining distance/time read surface | AVAILABLE in docs + pinned descriptors | Diagnostic values only; not newly device-tested |
| Current active remaining-path baseline equivalence | OPEN | A new O→D plan cannot substitute |
| Same traffic/map/engine/departure context | OPEN | Blocks comparison interpretation/qualification |
| Separate-object mechanics implementation | NOT IMPLEMENTED | Follows envelope, not this session |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN | No Fuel execution |

## 6. Active remaining route versus fresh plans

| Record | What it represents | Permitted diagnostic use | Forbidden promotion |
|---|---|---|---|
| A-remain | Current SDK active remaining route/progress observation | Record separately labelled remaining values | Same-context baseline by presence alone |
| B-plan | Fresh, separate O→D recomputation | Construction, preserved input/config and response mechanics | Calling it the current active baseline |
| V-plan | Fresh, separate O→S→D recomputation | Preserved D, next-stop S and response mechanics | Qualified detour or optimal candidate |

[KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) documents remainDist() in meters and remainTime() in seconds; both are Int methods in the pinned UI class. They may be recorded as **SDK-reported active-trip remaining diagnostic values** inside an admitted capture, tagged with source method and local generation. Getter failure/negative or otherwise unqualified output stays unavailable; never substitute zero. No claim of atomic alignment with copied O follows.

[KNRoute](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) documents remainDistFromLocation/remainTimeFromLocation, confirmed as Int methods taking KNLocation. Their exact supplied-location/progress binding needs separate qualification; do not reconstruct a KNLocation from coordinates/guessed indices and call it equivalent. totalDist/totalTime are full-route totals, not current remainder.

For the minimum observation slice, use the two KNTrip methods only; KNRoute alternatives are not additional required implementation. No subtraction from a fresh via plan is allowed. A future B-plan/V-plan arithmetic diagnostic must remain labelled fresh-plan arithmetic and unqualified; it cannot measure additional burden relative to A-remain.

## 7. Exact same-context gaps and effect on mechanics

| Required shared context | Missing evidence |
|---|---|
| Traffic model/data revision | Provider-backed shared revision or equivalence contract covering A-remain and each fresh plan, including traffic refresh |
| Map/routing-engine revision | Qualified meanings/equivalence for map/network/engine across all records |
| Departure epoch | Shared departure instant and time-dependent propagation semantics; app dispatch time is insufficient |
| Effective route options | Complete applied configuration/default/road-event/traffic/alternative semantics and response binding |
| Origin direction/context | Qualified heading/carriageway/road-link application and identical progress-origin basis |

The pinned KNRoute has getNetworkVersion and KNTrip has getTransId. These are useful capability leads, **not** proof that networkVersion covers map plus routing engine, or transId represents a shared traffic snapshot. Do not infer those meanings.

The [automobile](https://developers.kakaomobility.com/guide/navi-api/directions.html) and [multi-waypoint](https://developers.kakaomobility.com/guide/navi-api/waypoints.html) contracts expose route inputs and options; the inspected surfaces do not establish SDK-active-path/shared traffic snapshot equivalence. REST origin-angle semantics cannot be transferred to SDK GPS fields.

**Choose (b): these missing provider guarantees permit carefully bounded mechanics probing after local input preservation, but block interpretation/qualification.** They are not an excuse to lose known target or configuration inputs. Pairing close in time, matching app generations/options, the same SDK build, similar totals, one transaction ID or one networkVersion cannot establish all five contexts. This is an audit inference about evidence sufficiency, not a vendor impossibility claim.

## 8. Ordered dependency chain

1. D-086..D-088 bounded continuity prerequisite — completed and preserved.
2. **Selected A: immutable supported D/config/O envelope plus no-stop admission and invalidation.**
3. Later separate-object stationary no-waypoint mechanics probe, with explicit target reconstruction/coordinate conversion rules and source/artifact checks.
4. Qualified active remaining-path/provider context, origin/time/accuracy and freshness evidence before interpreting a detour.
5. Applicable destination/access/numeric/rights/ranking and other unchanged Fuel evidence.
6. G6-EXEC serialization, recheck, proposal-bound confirmation, mutation preservation and recovery.

Provider research can proceed independently when authorized; this chain orders admissible claims and the single active implementation dependency.

## 9. Exact minimum next implementation/evidence slice

One GPT-5.6 Sol Medium slice, **read-only observation-envelope hardening**. No separate KNTrip construction or route/search calls in that slice.

1. Extend the existing observer value types and ordinary launch/start instrumentation to preserve §3 target values at launch/start/current capture. Do not alter normal navigation targets/options or callback forwarding.
2. Build one device-memory immutable value envelope: process/launch/bound-guidance/observation/route/location/progress/lifecycle generations; exact supported D; explicit-empty launch provenance; separate via/passed read states; finite primary-route O doubles; copied configuration and priority/avoid/useMultiRoute; optional SDK remaining values with availability; local monotonic capture bracket. No retained mutable SDK object in the value envelope. Ephemeral reference checks remain solely within observer association.
3. Represent each relevant read as VALUE / SDK_NULL / READ_ERROR / UNSUPPORTED as applicable. Preserve blank/null and nested-option distinctions. Do not make an SDK null into a qualified default. Separate capture-completeness, local-value-binding and effective-semantics qualification.
4. Require §4 no-stop predicate and continuously bound launch/start/current trip. Require successful supported target/config/origin reads for a complete envelope. Unsupported opaque target state yields PARTIAL/BLOCKED and a bounded reason; never a forced ready result. An opaque copied configuration value may be recorded without qualifying its routing meaning.
5. Compare the full supported target and configuration projections, not just presence or object identity. On changed goal/stop/config/trip association revoke the old envelope; preserve existing sticky loss rules. On route/location/progress updates invalidate the old envelope and permit a new observation only within continuous binding, as D-086 already permits.
6. Capture on the existing main-thread path without suspension; bracket local counters and re-read target/config/stop projections to reject an observed change. Same-object mutation is detectable by values where read. Neither this nor synchronized app state proves SDK atomicity or complete notifications.
7. Keep fields/coordinates/keys/opaque extras only in ephemeral memory; clear on loss/reset. Export only presence, equality/completeness booleans, bounded reasons and local generations, plus the explicitly diagnostic remaining numeric values. No names, exact coordinates, raw identifiers, route payloads, model/backend upload or durable cache.
8. Output OBSERVATION_ONLY, planning_dispatch=false, effective_context=UNKNOWN where applicable, heading/time/accuracy UNKNOWN, atomicity=UNPROVEN, observer_mutation_calls=0, fuel_execution=OFF. Envelope completeness is not G6 readiness or a planning authorization token.
9. Keep KNSDK pinned; compile supported typed reads, no reflection/mangled accessors or inferred fields. Preserve existing regressions and verify the minimum cases below. Necessary version/CI provenance docs may follow in that implementation session, which stops before local-key physical work.

Minimum meaningful future synthetic tests (not run in this audit):

| Case | Required assertion |
|---|---|
| Same x/y/ID/RPFlag but changed link filter or destination type | Projection mismatch; old envelope rejected |
| Null, empty and nonempty poiId/rpFlag; read error | Preserve distinctions, never silent normalization |
| Mutable original position/list/nested config changed after capture | Stored scalar envelope unchanged; recheck rejects changed current projection |
| Explicit-empty launch + readable null lists | Narrow no-stop basis admitted, global null meaning still UNKNOWN |
| Nonempty vias OR passedVias, or getter failure | No-stop envelope rejected; no null-to-empty fallback |
| Config change with unchanged priority/avoid | Old envelope invalid, including each supported nested option/useMultiRoute |
| Missing config/unsupported target extension | PARTIAL/BLOCKED, no default completion or hidden-state omission |
| Fractional finite O; absent/NaN/infinite O | Exact doubles retained; invalid O rejected; no conversion or invented heading |
| Route/progress/location/generation change during capture | Reject old/mixed envelope; no stable bracket promotion |
| Gap/stop/reset/superseded launch, then new location | Existing sticky rejection preserved |
| remainDist/remainTime success, failure or invalid value | Source-labelled independent observations; no zero fill or route delta |
| Observer refuses capture | Navigation callbacks preserved; no SDK mutation/search/route dispatch; sanitized output |

## 10. Minimum later physical evidence

After implementation/CI and separate local-key artifact provenance, one new **stationary read-only envelope** sample:
- start ordinary guidance with explicitly no waypoint through the existing flow;
- remain foreground; after matching start and a primary-route observation, capture once;
- record target-projection equality/completeness, no-stop predicate with null/read states, configuration-copy completeness, finite O-copy availability, remaining-value availability, local bracket/generations, zero mutation/planning and Fuel OFF.

Return PARTIAL/UNKNOWN honestly; do not loop to force PASS. No Home/return or post-stop retest, driving, Fuel probe or route calculation is required. This tests new copied fields, not D-083/D-088 again. A complete result still does not close any global gate.

## 11. Deferred planning boundary, not authorization

If later admitted, the exact minimum remains:
- active KNTrip and its POI/list/config objects never mutated or passed as mutable planner inputs;
- independent B-plan and V-plan KNTrip objects with independently reconstructed POI/config objects;
- original trip strictly no-waypoint under §4;
- one immutable envelope supplies copied O and original D to both; unsupported target reconstruction blocks;
- explicitly bound provider-native S is the sole next waypoint/index zero, D remains final; no synthetic fixed S substituted for a current qualified station;
- one request generation bound to the envelope and exact copied options; recheck before dispatch, callback and publication;
- stop/start/gap/trip/target/stops/route/progress/location/config change, timeout/error/partial response or superseding generation invalidates; never combine old/new responses or auto-retry;
- position conversion and supported target reconstruction must be explicit before live probing;
- diagnostic-only outputs; A-remain separate, B-plan never labelled active baseline, same-context UNPROVEN, zero Fuel recommendation/confirmation/mutation/execution.

No planning implementation or live acquisition follows automatically from this audit.

## 12. Remaining OPEN and audit stop

After A, planning mechanics and physical field-copy evidence may still be pending. Durable SDK lineage, hidden arrival/link constraints, general remaining/passed stops, effective context, origin direction/time/accuracy, SDK atomicity, active-baseline equivalence, same-context/freshness, G6-DEST/CONTEXT/TIME/ACCESS/NUMERIC/RANK/RIGHTS/EXEC and all applicable unchanged G1–G5/G7/G8 obligations remain OPEN.

Audit verification consists of source inspection, official documentation, static pinned-artifact descriptors, and documentation consistency review. No Android/backend runtime edits, APK build, runtime tests, physical test, live route/Opinet call, guidance mutation, AWS/secret action, vendor contact, SDK upgrade or Fuel activation. Public documentation/dependency downloads are not routing-provider API calls. No new CI/physical PASS claimed.

Only necessary audit/decision/status/contract/handoff docs are changed. The sole active successor is in CURRENT_HANDOFF. STOP after this documentation commit.
