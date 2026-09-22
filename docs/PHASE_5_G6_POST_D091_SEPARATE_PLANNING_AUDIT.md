# Phase 5 G6 — Post-D-091 separate-planning pre-implementation audit

Date: 2026-09-22. Decision: D-092.
Reviewed main: `960b0d72438a487f5ac2bdfb774437e242af5fbd`, exact match verified before mandatory reads.
Scope: design/evidence/documentation only. No implementation, SDK execution, test run, APK build, physical test or route/search/provider call.

## 1. Verdict and exactly one earliest blocker

**Select a smaller prerequisite: offline supported-D reconstruction and exact round-trip admission, before B/V planning.**

**EARLIEST TRUE BLOCKER: an observation-complete D is not yet a reconstruction-admissible D.** The current observer preserves nullable RPFlag, but the pinned typed KNPOI constructor changes a null RPFlag to `"*"`. There is no ordinary public `setRpFlag(String?)` on the inspected class. Current tests prove copying null into an observation record, not reconstructing it through the SDK constructor. Required typed enum fields can also be SDK_NULL under the observer's generic readable-nullable completeness predicate, although their setters require values. These are concrete admission gaps, not hypothetical same-context objections.

This does NOT mean D-091 actually had null RPFlag: its sanitized output does not report that individual field's read state/value. Its physical PASS remains intact. Nor does it prove every SDK factory cannot represent null; it proves the selected public typed path cannot round-trip that input and no qualified alternative was established. Reject unsupported inputs rather than normalize them or investigate hidden serialization.

The next slice is ONLY a deterministic local D adapter and pinned-constructor tests. Do not bundle O conversion, configuration rebuilding, S acquisition or asynchronous planning into it. Destination/link-filter setters DO exist; their absence is not the blocker. No vendor contact or SDK upgrade is needed for this fail-closed subset.

Future paired fresh-plan mechanics is justified in principle after local preconditions are enforced. Missing shared provider context blocks interpretation/qualification, not every construction/response experiment. It does not waive destination reconstruction. No live planning implementation is authorized as the immediate successor.

G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; active-trip mutation 0; Fuel waypoint mutation/execution OFF.

## 2. Evidence reconciliation

| Record | Preserved evidence | Boundary |
|---|---|---|
| D-074 / D-077 | One provider-native Fuel entrance and route-target preservation sample | Input discipline, not current production S or legal access |
| D-079 | Synthetic no-guidance O→S→D and final-D preservation, paired arithmetic physical PASS bounded | Not an active baseline or active-session probe |
| D-080 / D-081 / D-082 | Read-only design, v0.5.19 source/CI, local artifact evidence | Historical observer foundation |
| D-083 | Stationary active readout physical PASS bounded | Presence/readout, not durable session identity |
| D-084 | Post-stop rejection physical PASS bounded | Residual GPS cannot restore active authority |
| D-085 / D-086 / D-087 | Continuity design, v0.5.20 implementation/CI and local artifact PASS | Local launch/start lineage only |
| D-088 | Sticky LOST after background/return physical PASS bounded | No pre-gap snapshot; old_generation_invalidated=false is not independent continuity authority |
| D-089 | Observation-envelope design and v0.5.21 source/CI PASS | Copying is not constructor round-trip proof |
| D-090 | v0.5.21 local-key artifact PASS | Provenance, not planning execution |
| D-091 | One stationary foreground explicit-no-waypoint observation envelope physical PASS bounded | No planning, no server-effective context, no SDK atomicity |

D-091 observed BOUND/START_BOUND generation 1 APP_LOCAL, matching target, extension SDK_NULL, explicit-empty launch, vias/passedVias SDK_NULL with UNKNOWN counts, no-waypoint basis admitted, readable complete/start-equal config, finite primary O, stable projection/bracket, and 43100 m / 2618 s active remaining diagnostics. Planning false, mutation 0 and Fuel OFF are preserved. Null stops are admitted only with independent explicit-empty launch, continuous matching start and no contradictory/read-error stop observation; globally they remain UNKNOWN. Nothing here extends to multi-stop trips.

No completed bounded PASS is reopened or converted into durable SDK identity. Stable brackets/generations are APP_LOCAL only; `atomicity=UNPROVEN` remains.

## 3. Source and public evidence provenance

Mandatory documents were fetched in the specified order, followed by v0.5.21 observer/navigation and tests, pinned class-file evidence and official routing references. Repository tree contains no AGENTS.md.

| Source at reviewed main | Git blob |
|---|---|
| `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` | `9de2be10bf020c3bb58ef4e6f28fedd3c089f0bb` |
| `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt` | `2d54ea8bb358e51722823dc7aa336cde556a7b22` |
| `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshotTest.kt` | `7a1abab6cea56640ab4761564eedfa4243385bac` |

Historical source/CI: runtime `fdf819626fa9ea044d865b870b5f653030f62adf`, Actions 35701733296 SUCCESS, 21 focused observer tests and 479 backend tests recorded PASS. These were NOT rerun in this audit. D-090/D-091 supersede earlier physical-PENDING wording in provenance history.

Static inspection used the unchanged public [knsdk_ui 1.12.8-hotfix02 AAR](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar): 31,732,161 bytes; SHA-256 `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`; classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`. Hashes rechecked; public method descriptors and constructor bytecode inspected without loading/executing SDK classes. No reflection or internal accessor invocation.

Rolling official references read 2026-09-22 are not immutable version archives. Pinned descriptors take precedence over abbreviated/inconsistent tables; Kotlin compilation remains future evidence, not a claimed result of bytecode inspection.

### Important correction: the fourth makeTrip argument is NOT configuration

The pinned inherited `KNBaseSDK.makeTripWithStart` descriptor is `(KNPOI, KNPOI, List, String, Function2) -> void`. The [official KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) identifies the fourth argument as nullable `csId`, a CS identifier. Current ordinary launch passes null there; it does not pass a route-configuration argument. No route-config argument exists in this inspected signature.

Preserve the literal D-091 marker `launch_route_configuration_argument_state=SDK_NULL` as observed, but its name is semantically misleading. It cannot establish null configuration, effective defaults, or configuration transmission. Earlier D-089/D-091 prose calling this argument config is superseded by this correction. The separately read `trip.routeConfig` and its equality with the start-bound projection remain valid bounded observations. A later configuration slice must correct this diagnostic naming separately; do not alter historical evidence or runtime in this audit.

## 4. Destination D reconstruction contract

Use a NEW typed `KNPOI` from scalar inputs, not `KNPOI(activeGoal)`, live SDK references, JSON/Parcel fabrication or reflection. The pinned public scalar constructor has String name, Int x/y, nullable address/poiId/rpFlag, an indoor argument and typed link filter. Pass null indoor only; never name or instantiate its obfuscated type. Compile the supported ordinary constructor/default path against the pin, set the two public typed properties, then read the projection back before admitting any result.

| Copied field | Supported write/read path | Admission |
|---|---|---|
| Integer KATEC x/y | Scalar constructor, then `pos.x/y` | VALUE required; exact integer equality, no reconversion |
| poiId | Nullable scalar constructor argument, `getPoiId()` | Preserve SDK_NULL, empty and nonempty exactly; no trim/coalesce |
| rpFlag | Nullable scalar constructor argument, `getRpFlag()` | VALUE including empty can be attempted; SDK_NULL must be rejected by this adapter |
| linkFilterType | Constructor typed filter or `setLinkFilterType(KNPOILinkFilterType)` | VALUE, unique exact pinned enum mapping, setter/getter round-trip |
| destinationType | `setDestinationType(KNPOIDestinationType)` / getter | VALUE, unique exact pinned enum mapping, setter/getter round-trip |
| indoor/extension | Null constructor path and `getIndoorInfo()` presence | Only SDK_NULL; present-unsupported, READ_ERROR or unknown rejected |
| name/address | Required non-null diagnostic name; nullable address | Non-authoritative labels, e.g. fixed `D_DIAGNOSTIC` and null address; no search/reverse geocoding or identity assertion |

The [KNPOI reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html) documents the scalar constructor and link filter. Destination-type setter availability here comes from the pinned public typed surface, not a semantic claim inferred from its enum name. Current observer stores enums through `toString()`: map by exact unique `values().singleOrNull { it.toString() == copied }`, with no ordinal, fallback, case-folding or assumed `valueOf` compatibility. Compile/check all actual pinned enum values later.

Static counterexample: in the scalar constructor, bytecode offsets 97–110 test the RPFlag argument for null, substitute constant `"*"` on null, and store it; `getRpFlag()` directly returns that field. poiId is assigned directly at offset 94. No public ordinary string RPFlag setter was listed. Therefore null and `"*"` are not losslessly interchangeable. Empty stays distinct; do not run `setRpFlagType`/`resetRpFlagType`, which change flags. Do not guess flag semantics.

Every attempted reconstruction must be projected back with the same VALUE/SDK_NULL/error states and compared field-by-field against the source. Equality of KNPOI objects alone is insufficient. Any mismatch/error rejects and returns no usable POI. Required enums cannot be accepted merely because SDK_NULL is readable. Keep the original rejected observation unchanged; rejection is not normalization.

This preserves only the supported projection. Mangled internal linkId accessors are excluded, hidden arrival-link equivalence remains UNKNOWN, and unsupported indoor state blocks. No invented arrival angle, entrance link, heading or carriageway. Name/address do not replace arrival-target evidence; if future documented routing semantics require another field, this bounded adapter must refuse that wider claim until it is copied and proven.

## 5. Origin O conversion contract — deferred, fully specified

Source is the admitted primary-route `KNLocation.pos` KATEC Double pair, not raw GPS, cached WGS84, D-079 synthetic O or a later location. The [KNLocation reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNLocation.html) identifies the coordinate system. Public KNSDK conversion surfaces also use integer KATEC inputs. This is representation conversion in the same coordinate domain, not reprojection.

Proposed bounded policy per axis:

1. Require VALUE and finite Double. Require source in the closed Int range [-2147483648, 2147483647] before rounding; reject out-of-range even if rounding would bring it back.
2. Round to nearest integer, ties-to-even (explicit mathematical policy, e.g. `Math.rint`), remaining a Double until range is checked again.
3. Convert the already-integral in-range result to Int; no direct truncating `toInt()` admission or saturation.
4. Convert it back to Double and require absolute difference from the saved source <= 0.5 KATEC coordinate unit per axis. Require reconstructed POI integer coordinates equal the converted pair exactly. Keep source and errors only in ephemeral memory.

For the admitted 32-bit domain, integral results are exactly representable in Double; maximum representational error is 0.5 per axis, Euclidean <= sqrt(0.5) coordinate units. This is a numerical bound, NOT a metre, accuracy, map-match or physical-position guarantee. No physical unit scale or vehicle tolerance is inferred. A value just beyond Int bounds, NaN or infinity fails; +0/-0 both yield integer zero, with original Double retained as provenance. Examples: 10.25→10, 20.75→21, 10.5→10, 11.5→12, -10.5→-10.

This permits only stationary position-copy mechanics. Heading, direction, carriageway, link equality, measurement time and accuracy remain UNKNOWN. App monotonic request time is not SDK measurement/departure time. Frequent position callbacks invalidate even while parked; do not introduce a distance tolerance to defeat invalidation.

## 6. Configuration reconstruction contract — deferred

The [rolling config reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRouteConfiguration.html) is incomplete relative to the pin. Pinned top-level constructor order is `(KNCarType, KNCarFuel, Boolean, KNCarUsage, Int, Int, Int, Int, FreightOption?, AutonomousDrivingOption, PreferredRouteOption?)`. Public getters exist; ordinary per-field setters were not listed. Rebuild using explicit constructor arguments, not undocumented setters or a shallow copy.

| Group | Exact copied constructor inputs | Required handling |
|---|---|---|
| Top level | carType, fuel, useHipass, usage, carWidth, carHeight, carLength, carWeight | All VALUE; exact integers/booleans and unique enum mapping |
| Freight | avoidUTurn, avoidLaneCnt, avoidWaterProtection, avoidCityRestriction | Parent SDK_NULL preserved as null; VALUE requires all child values and a NEW nested object |
| Autonomous | useAutonomousDrivingLink, oddId | Parent VALUE and both children VALUE; constructor null guard exists, so SDK_NULL cannot be repaired with a default |
| Preferred | predefinedOptionType, predefinedOptionExtra | Parent SDK_NULL preserved as null; VALUE needs enum VALUE, nullable extra preserved exactly |
| Trip | useMultiRoute | VALUE, assign only on each NEW trip through public setter |
| Route request | priority and avoidOptions | VALUE, same exact typed priority and integer bitmask on B and V `routeWithPriority` |

Pinned nested descriptors: Freight `(Boolean, Int, Boolean, KNFreightCarType)`; Autonomous `(Boolean, Int)`; Preferred `(KNPredefinedOptionType, String?)`. Constructor null guards explicitly cover top carType/fuel/usage/autonomous and nested freight city restriction/preferred type. A missing parent must have consistent absent child states; unreadable/unsupported or contradictory projections reject. No default substitution for absent required values. A present non-null preferred-extra string including empty is opaque data, not interpreted instructions. Preserve dimensions/weight/sentinel integers without unit reinterpretation. Arbitrary unknown enum tokens fail mapping.

Create config B and config V independently from the same copied projection, including all present nested objects. Set via public `KNTrip.setRouteConfig` on NEW trips only, then re-read supported fields and useMultiRoute before routing and after callback. The factory fourth argument remains csId, not config. Returned route priority/avoid must also match; missing or changed observations invalidate the pair.

This can bind observed configuration values mechanically without asserting they exhaust server-effective settings. Current observer `configuration_complete` allows readable-nullable fields too broadly for required constructor inputs; future planner admission must be stricter. Do not weaken D-091's observation verdict or silently treat completeness as planner readiness. Effective settings/revisions remain UNKNOWN even after exact constructor round-trip.

## 7. S input and independent B/V objects — deferred

S is an input, not a search operation in this work or the immediate D-adapter successor. Require separately qualified provider-native Fuel entrance evidence: provider/SDK provenance, exact matched station identity, entrance guide/target association, exact target projection including null/empty distinctions and supported types, extension state, qualification scope and freshness/validity evidence. Reference D-074/D-077/D-079 discipline; do not substitute a centroid, equate Local IDs globally, fabricate flags or silently reuse the fixed historic sample as today's station. Missing/expired/unbound evidence yields S_INPUT_UNQUALIFIED and zero dispatch. A future historical fixture must be explicitly test-only and independently admitted, never production S.

B is fresh O→D with its own empty mutable stop list. V is fresh O→S→D with its own list containing exactly one newly reconstructed S at index 0; D remains final. Strictly no existing remaining stops. Verify shapes and supported target projections after trip creation and after route completion, not just before submitting. Do not infer occurrence ordering from POI-ID set subtraction.

B and V each own new start/final POIs, coordinate objects, lists, configs/nested options, trips and request bookkeeping. Neither owns or receives active mutable SDK objects. Even B.D and V.D must be distinct instances. Immutable scalar strings/enums may share values; mutable SDK objects/lists may not. Do not use the old shared-object D-079 probe unchanged. If SDK creation aliases B/V or an active object, reject before further processing. Separate-object API use proves only bounded non-mutating mechanics, not undocumented global SDK isolation guarantees.

## 8. Request generation and invalidation — deferred

One immutable APP_LOCAL request record binds process epoch, bound ordinary launch/start generation, exact admitted envelope header, route/progress/location sequences, copied D, original and converted O, full configuration/options, independently qualified S, conversion policy version, request generation and monotonic start/deadline. A-remain is a separate diagnostic payload and never a planning cost operand. Store no active SDK objects in the record; the observer may privately compare live reference identity during admission.

The bare current envelope does not itself carry all SnapshotResult continuity/no-waypoint admission flags. Future code must acquire a guarded admitted record from the observer, not pass any synthetically constructed envelope to a public route function. The global `hasInvalidatedSnapshot()` flag can reset after a newer capture; it cannot validate an old request. Exact retained generation/header checks are required. A stable `valueProjection` currently omits trip/route reference identity from its two-read equality; future guarded preflight must reject reference changes across both reads as well as value/counter changes. These are planning-consumer requirements, not a demand to rerun D-091.

Serialize state transitions with observer events on one explicit owner. No suspension between final admission and local submission. Recheck before B trip creation and B routing, before V creation and V routing, on EVERY trip/route callback, and immediately before publishing. Both use the same immutable copied inputs; no re-capture to refresh only one side. Monotonic deadline is an explicit required finite diagnostic budget selected and tested in the future implementation, never an inferred SDK freshness guarantee; absent budget forbids dispatch.

Invalidate permanently for this request on new launch, stop/end, lifecycle gap, reset/process change, trip replacement, target change, nonempty/unreadable stop contradiction, config/option change, route check/change/update, progress event, ANY location update, envelope generation change, newer planning request, timeout, partial/null/error response, ambiguous result selection, shape/round-trip mismatch or required read failure. Drop late callbacks; do not publish a pair after invalidation, combine old B with new V, resurrect on resumed data, cancel by stopping guidance, or automatically retry. A later manual request must start with a new admitted generation.

Suggested future states: INPUT_ENVELOPE_VALID (local admission only), B_PLAN_SUCCESS or V_PLAN_SUCCESS (one side only), PAIR_MECHANICS_COMPLETE (both valid, same request, final recheck), INVALIDATED_<reason>, INPUT_REJECTED_<reason>. SAME_CONTEXT_UNPROVEN is an independent always-visible qualification field, not a transient state that success clears. No G6_ACTIVE_READY, EXECUTION_READY or RECOMMENDATION_READY.

## 9. A-remain, B-plan, V-plan and same-context boundary

| Quantity | Meaning | Permitted use |
|---|---|---|
| A-remain | `KNTrip.remainDist()` / `remainTime()` from active observation | SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY; independent read availability/values |
| B-plan | Fresh separate O→D | Construction, input preservation, SDK response mechanics; NOT current route, active baseline or authoritative remaining route |
| V-plan | Fresh separate O→S→D | One-stop/final-D preservation and response mechanics only |
| Signed V-B | Arithmetic between qualified numeric outputs of one fresh pair | FRESH_PLAN_PAIR_DIAGNOSTIC_ONLY, SAME_CONTEXT_UNPROVEN |

The [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) documents remaining distance in metres and time in seconds. The [KNRoute reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html) documents full route totalDist/totalTime in metres/seconds; use these for fresh returned routes, not active historical full totals. Remaining-from-location APIs do not prove equivalence with another newly calculated trip. Do not invent departure or traffic revision semantics from method names.

Future output may display A, B and V side by side only in separate explicitly non-comparable groups, with A_UNCOMPARABLE_TO_FRESH_PLANS. A snapshot age/provenance remains visible, not silently refreshed. Signed fresh V-B may be shown only after PAIR_MECHANICS_COMPLETE, with nonnegative available per-route values and widened checked arithmetic; preserve negative deltas, never clamp or rank. If useMultiRoute yields several routes, require a unique result matching requested options or reject ambiguity; never silently take two unrelated first routes. An invalidated/partial pair has no pair delta. No V-A or B-A subtraction, percentage, threshold, recommendation, actual detour or additional-driving-burden claim.

| Same-context requirement | Still missing after copied input equality |
|---|---|
| Traffic | Shared model AND data revision, applicable to A/B/V |
| Map/routing engine | Per-calculation applicable revision and equality; SDK package pin is not server engine/map revision |
| Departure | Explicit shared departure epoch and semantics; adjacent callback/submit times are not departure control |
| Effective options | Applied server defaults/overrides and full effective-option equality, not just readable requested config |
| Origin context | Qualified heading/direction/carriageway/link plus measurement freshness; coordinate equality is insufficient |
| A/B equivalence | Current remaining-path/progress semantics and path equivalence, not merely the same destination |

The official [directions](https://developers.kakaomobility.com/guide/navi-api/directions.html) and [waypoints](https://developers.kakaomobility.com/guide/navi-api/waypoints.html) documentation expose REST origin direction and request options. These are different API surfaces, not proof of SDK heading metadata or synchronized SDK traffic/map/departure context. No REST call was made. KNSDK local map-version information and route keys alone likewise do not qualify a shared provider transaction.

Verdict: missing same-context evidence permits later bounded construction/response mechanics after local reconstruction/admission safeguards; it blocks detour interpretation and qualification. Close-in-time B/V requests are only paired fresh-plan mechanics. Atomicity UNPROVEN and effective_context UNKNOWN remain even if every future test passes.

## 10. Ordered dependencies and remaining predicates

| Order | Dependency | Current status |
|---|---|---|
| Preserved | Local launch/start continuity and supported observation envelope | D-088 / D-091 bounded physical PASS; do not repeat |
| 1 — earliest | D reconstruction admissibility and exact pinned round-trip | NOT IMPLEMENTED/TESTED; concrete null-normalization mismatch |
| 2 | O conversion, independent config reconstruction and strict required-field admission | Contract defined, deferred; config diagnostic naming correction required |
| 3 | Qualified S and guarded immutable request/generation ownership | Input contract defined, no current S admitted by this audit |
| 4 | Non-mutating independent B/V construction, async invalidation and response mechanics | Deferred; no live request authorized now |
| 5 | Artifact and safely stationary physical mechanics evidence | Deferred, cannot substitute for source safeguards |
| 6 | Same-context, active remaining-path equivalence and production qualification | OPEN; neither fresh-pair success nor D reconstruction closes these |
| Later | Execution serialization, recovery and Fuel execution gates | OPEN; no mutation authority |

The order is a dependency chain, not seven equal-priority tasks. Later contracts are constraints for subsequent work, not additional active tasks.

## 11. Exact minimum immediate implementation/evidence slice

**Offline D reconstruction admission only, GPT-5.6 Sol Medium.** Add a small constructor adapter consuming only the copied target projection, plus focused tests against the unchanged pinned SDK. Do not wire it to navigation UI, live observer callbacks, KNTrip creation, routing, S search, O conversion or config reconstruction. No backend change, APK build/version bump, physical test or provider call in this slice.

Required behavior: validate required fields/enum mapping/extension first; reject SDK_NULL RPFlag with an explicit unsupported-reconstruction reason; reconstruct supported values with a new typed KNPOI; restore destination/link-filter types; project back and require exact equality; expose success solely as TARGET_RECONSTRUCTION_MATCHED_DIAGNOSTIC_ONLY and no usable object on rejection. Keep diagnostic labels non-authoritative. Output sanitized states only, no private target coordinates/IDs/flags.

Minimum future tests for this one slice:

- Exact integer x/y and every pinned enum mapping; non-default destination/filter restored; unknown/ambiguous tokens and null required enum values rejected.
- poiId SDK_NULL/empty/nonempty and RPFlag empty/nonempty including `"*"` remain distinct; RPFlag SDK_NULL rejected without normalization. Include a pinned-constructor characterization test showing null argument reads back as `"*"`, clearly separate from adapter admission.
- READ_ERROR/UNSUPPORTED required fields and present/unreadable indoor extension refuse construction/admission; no JSON/Parcel/internal/reflection fallback.
- Fieldwise post-constructor projection mismatch/error rejects; no success based solely on KNPOI.equals or coordinates. Source record unchanged on success/failure.
- Two admitted reconstructions have independent KNPOI and position instances; changing one through supported setters cannot change the other/source projection. No active object is an adapter input.
- Compile constructor/property access against `1.12.8-hotfix02`; execute only local constructor/getter tests in an appropriate Android-compatible unit-test harness. A fake adapter alone cannot establish pinned round-trip behavior. If the harness cannot run these locally without new device/provider authority, report that blocker, not a PASS.
- Static/test dependency checks show zero makeTrip/route/search/guidance calls, no active mutation, no Fuel enablement; existing observer tests remain unchanged unless a directly related fixture requires clarification. Do not broaden the slice to fix config/O/planning.

Completion proves only reconstructible supported-D admission. It is not B/V authorization or physical planning PASS. Update focused provenance/status/handoff and stop; subsequent work must separately admit remaining dependencies.

## 12. Minimum later planning tests and physical boundary — NOT immediate work

If a later work authorizes mechanics implementation, require synthetic coverage of: all D tests above; O finite/range/half-tie/negative/round-trip boundaries; complete nested config/null/default refusal and independent objects; S identity/entrance/freshness refusal; B empty and V exactly-one-stop/final-D shape; same frozen request inputs; stale trip AND route callbacks; new request supersession; every lifecycle/launch/stop/trip/target/stops/config/route/location/progress/envelope invalidation; B success + stale V and V success + stale B; duplicate/out-of-order callbacks; partial/error/null/ambiguous routes; deadline boundary and timeout; mismatch after SDK creation; no aliasing; sanitized numeric labels; no A arithmetic; signed checked V-B; zero active-trip mutation; dispatch possible only after guarded admission. All are future tests, NOT RUN here.

No physical test is needed for the immediate offline D adapter. A later planning implementation requires its own approved source/CI and verified local-key artifact before one safely stationary foreground session: legitimate ordinary no-waypoint guidance, qualified S supplied separately, fresh admitted envelope, one manual pair request, overlapping sanitized output, active guidance untouched and Fuel OFF. Capture success OR conservative invalidation; do not drive, suppress callbacks, retry to force success or reuse D-091's stale envelope. Parked location/progress events may invalidate every attempt; report that evidence, not a successful pair. No new background/stop test to reopen D-084/D-088. Any expanded physical protocol requires separate authorization.

## 13. Open afterward and stop boundary

After this audit and even after the next D-adapter tests pass: O conversion/config reconstruction, S admission, request/callback safety, B/V runtime and physical mechanics remain unimplemented/unqualified. Durable SDK identity, global null-stop semantics, multi-stop occurrence preservation, hidden arrival-link equivalence, heading/time/accuracy, SDK atomicity, shared provider context, current-active-baseline equivalence, ingress/egress/ranking and execution authority remain OPEN/UNKNOWN as applicable.

G6-ACTIVE OPEN. G6-EXEC OPEN. Fuel waypoint mutation OFF. Fuel execution OFF. Current planning_dispatch=false.

Only this audit, its decision/contract/status pointers and CURRENT_HANDOFF are changed. No new runtime/test/physical PASS claimed. Stop after the documentation commit; the handoff contains one active successor only.
