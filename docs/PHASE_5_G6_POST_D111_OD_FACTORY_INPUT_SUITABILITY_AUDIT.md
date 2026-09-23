# Phase 5 G6 — D-112 post-D-111 profile-bound O/D factory-input suitability audit

Date: 2026-09-23. Guarded remote main: `c345dbb75f218da431787a4a60ac0a83fa365f1e`. Version 0.5.21/code50. **AUDIT / DOCUMENTATION COMPLETE; implementation, tests, SDK object construction, planning calls, builds and physical execution NOT RUN.**

## 1. Verdict and earliest blocker

Select **A: offline pinned-SDK O-constructor projection characterization implementation + focused tests, with zero factory call**.

The frozen D-111 `B_FACTORY_MECHANICS_INPUT_V1` profile is representable and requires no policy repair, current S or synthetic S before suitability work. Its exact `B_ORIGIN_CONSTRUCTOR_RECIPE_V1` is descriptor-eligible, but not yet runtime-readback eligible: no focused test has executed that exact O recipe and frozen `indoorInfo`, `linkFilterType` and `destinationType` together with x/y, address, poiId and RPFlag.

No smaller contradiction was found. The public constructor accepts Int x/y; D-094 supplies bounded Int coordinates; the nullable/default inputs are representable; D-093 already closes supported D construction/readback for the pre-factory layer; a fresh empty mutable list is ordinary runtime construction; and nullable `csId` is type-supported. Hidden link/heading/carriageway/arrival semantics limit later claims but do not block bounded offline readback or a later separately authorized factory-mechanics characterization.

Order: **O projection characterization** → real disabled B adapter/context/lifetime review → exact source/executable/environment-bound call authorization → bounded `makeTripWithStart` characterization. No call is authorized here.

## 2. Preserved evidence

D-111 remains **SOURCE / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota**. Exact implementation `f4fc1ff31c1f393c3de4e67d8a5f6f3d29f8664b`; run [35865362861](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35865362861): model PASS, Android unit PASS, debug compile PASS, artifact upload FAIL due quota, overall FAILURE. Focused 39 and related 205 PASS / 0 FAIL are compiled `@Test` inventory plus the successful unit step, not per-testcase CI transcript.

Reviewed MASTER/PHASE v1.4, handoff, D-110 §§4–7/9, D-111 source/tests/provenance, D-109/D-107, D-093/D-094/D-095, current observer/request boundary, detour contract, decisions and test status. Product plans, Learning/Data Flywheel and Drive Awareness remain unchanged.

Pinned public `knsdk_ui:1.12.8-hotfix02` was rechecked statically: AAR SHA-256 `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`; classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`. Rolling official [KNPOI](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html), [KNSDK](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) and [KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) references were kept separate from pinned hotfix evidence.

## 3. Pinned constructor/default-bridge projection

Pinned metadata/JVM descriptors expose:

`(String, Int, Int, String?, String?, String?, IndoorInfo?, KNPOILinkFilterType) -> KNPOI`.

For the exact six-source-argument form, the Kotlin default bridge supplies `indoorInfo=null` and `KNPOILinkFilterType_None`. Static constructor bytecode creates a new `IntPoint(x,y)`, preserves address/poiId, converts null RPFlag input to `"*"`, stores indoor as supplied, initializes `KNPOIDestinationType_Destination`, internal linkId `-1`, and the supplied/default link filter.

Expected static public projection:

| Field | Expected value |
|---|---|
| pos.x / pos.y | exact D-094 converted Int x/y, new position |
| address | null |
| poiId | null |
| RPFlag | `"*"` |
| indoorInfo | null |
| linkFilterType | `KNPOILinkFilterType_None` |
| destinationType | `KNPOIDestinationType_Destination` |

Enum names are exact pinned typed tokens only; no semantic meaning is inferred. D-093 executed the null-RPFlag normalization generally, but not the exact D-111 O projection. Private/mangled linkId is not approved evidence.

Descriptors/bytecode prove representability and the expected path, not the exact runtime readback result. The next slice must execute only the pinned constructor in the offline harness and compare public getters. Exception, mismatch, alias or source mutation rejects fail-closed; no setter may repair it. A contradiction requires recipe version/repair and old-profile invalidation, not silent acceptance.

## 4. D, hidden semantics, vias and csId

D-093 already proves a fresh goal with exact supported x/y, poiId state/value, VALUE RPFlag, typed linkFilter/destinationType, indoor SDK_NULL, independent object/position and immutable source. No new D characterization is required next. It remains supported reconstruction, not factory acceptance or hidden arrival/link equivalence.

Reflection, private linkId, Parcel/JSON and copy constructors remain forbidden. Missing heading, GPS accuracy, timestamp, lane, carriageway and road-link equivalence do not block public-field offline projection or a later claim-limited mechanics call; they block stronger directionality, route quality, same-context and active-baseline claims.

Later invocation uses one fresh private empty MutableList-compatible list, never null/shared/active vias. It needs no separate prerequisite test. `csId=null` is type-supported only; behavioral neutrality is not claimed.

## 5. Offline eligibility and remaining gates

A later full private object graph must use new O/position, new D/position and a new empty list, with no active object reuse or B/V sharing.

Minimum `B_FACTORY_INPUT_OBJECT_GRAPH_OFFLINE_ELIGIBLE` requires exact O projection/readback and independence/immutability/fail-closed behavior; preserved D-093 projection; explicit zero/fresh-list policy; and null-csId type policy. It authorizes no factory call and proves no returned trip, routeability, origin link, arrival behavior, config application, route quality, detour or same context.

Callback thread/timing, KNTrip affinity and post-callback/queue-hop lifetime remain UNKNOWN. They do not block offline O or preserved D readback, but block an unreviewed real-adapter positive claim. Exact call authorization follows O evidence and actual adapter/policy review. Artifact quota remediation is unnecessary next; later executable provenance may use another approved path.

## 6. Decision table

| Question | Answer |
|---|---|
| Current S needed before next slice? | NO |
| Synthetic S needed before next slice? | NO |
| D-111 profile requires modification first? | NO |
| O characterization required before first factory call? | YES |
| O characterization earliest dependency? | YES |
| D needs new characterization beyond D-093? | NO |
| Zero-vias list needs separate prerequisite? | NO |
| csId null type-supported? | YES |
| Hidden O link/heading/carriageway unknowns block offline mechanics? | NO |
| Hidden O semantics block first factory mechanics call? | NO; only stronger claims |
| O/D factory acceptance proven? | NO |
| Real adapter required before next slice? | NO |
| Callback thread/lifetime resolved? | NO |
| Callback uncertainty blocks next slice? | NO |
| Call authorization required before next slice? | NO |
| Artifact quota remediation required? | NO |
| Physical evidence required? | NO |
| Real SDK planning execution required next slice? | NO |

## 7. Exactly one selected next slice

Implement only an offline pinned-SDK O-constructor projection adapter/characterization for `B_ORIGIN_CONSTRUCTOR_RECIPE_V1`, plus focused tests. Minimum tests: exact supported projection; independent O/position; source immutability; representative/Int-boundary coordinates; constructor/getter exception and unexpected-projection rejection; no setters/copy/Parcel/JSON/reflection/private linkId; zero factory/KNTrip/route/provider/guidance/waypoint/Fuel calls; all D-111 regressions.

Maximum positive label: `B_ORIGIN_CONSTRUCTOR_PROJECTION_MATCHED_DIAGNOSTIC_ONLY`, feeding offline object-graph eligibility. It is not dispatch permission or factory acceptance.

G6-ACTIVE OPEN. G6-EXEC OPEN. `planning_dispatch=false`. Fuel waypoint mutation/execution OFF. SAME_CONTEXT_UNPROVEN. atomicity=UNPROVEN.
