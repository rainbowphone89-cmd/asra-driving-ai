# Phase 5 G6 — Post-D-095 qualified-S admission audit (D-096)

Date: 2026-09-22. Reviewed main: `9d0011fba9be9941efcb9ed329e71e6ad7a50f6c` (exact match verified before work). Version 0.5.21/code50; SDK 1.12.8-hotfix02. Design/evidence audit only; no implementation or new runtime/test/physical evidence.

## 1. Verdict and single earliest blocker

**Existing evidence is sufficient for the NEXT offline S-admission adapter/test slice. New provider observation required before that slice: NO.**

**EARLIEST TRUE BLOCKER: no immutable, scope-checked S admission boundary binds the intended provider-native station, its same-observation entrance and fuel-search provenance to an exactly reconstructible copied target.** Passing D/O/config adapters and an old route response cannot supply this boundary. Implement that offline boundary next, with no search, KNTrip or B/V dispatch. Hours, price and global provider-context gates are not co-equal prerequisites to this offline task.

The historical sample is useful as an explicitly incomplete offline fixture. It is NOT already a complete positive S input: destinationType and indoor-extension read state were not recorded for that S. Do not borrow D-091's D fields, constructor defaults or D-093 synthetic test fields to fill them. A faithful historical fixture must reject positive target admission until those required fields are established. Explicit synthetic complete fixtures can test the positive branch now without asserting a new provider fact.

## 2. Evidence reconciliation

| Evidence | Preserved result | Limit for S |
|---|---|---|
| D-074 | Bounded provider-native Fuel entrance PASS: OilSt/Diesel response, exact sample match, one guide named 입구; toKNPOI preserved guide coordinate and poiId | Association within that observed result; not legal ingress, current fuel service or universal identity/entrance coverage |
| D-077 | Bounded entrance goal/route-target preservation PASS; exact coordinate/ID survived creation and route calculation | Not scalar reconstruction of every supported target field; side-of-route flags do not establish legal access |
| D-079 | Bounded synthetic no-guidance O→S→D mechanics PASS, one via preserved and final D retained | Fixed synthetic O, historical station observation, separate experiment; not active-derived B/V ownership, current S or same-context detour |
| D-083/D-084/D-088 | Bounded active observation/post-stop/sticky lifecycle-loss PASS | APP_LOCAL launch/start continuity only; no durable SDK session identity |
| D-091 | Bounded complete supported active observation envelope physical PASS | Concerns active O/D/config and strict no-waypoint basis, not a qualified Fuel S; null stops globally UNKNOWN |
| D-092 | Pre-planning audit and independent-object/request contracts frozen | Design, not implemented planning or qualified S |
| D-093 | Offline supported D reconstruction PASS, 16 focused tests | Reusable reconstruction mechanics; S requires additional identity/entrance/product/scope checks |
| D-094 | Offline copied primary-route O numerical conversion PASS, 15 focused tests | No accuracy, heading, carriageway or freshness qualification |
| D-095 | Offline full supported configuration reconstruction PASS, 26 focused tests; implementation `437c909fc2e15b65475b1ee52fe07ac1c704bc2a` | No server-effective configuration proof or S/request/B/V authority |

D-093..D-095 counts are prior recorded results, not rerun here. All prior bounded PASS, CI and artifact provenance remain preserved. D-074/D-077/D-079 are different acquisitions; identical station values do not make them one response generation.

Sources: [station identity contract D-074/D-077](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md), [D-079 provenance](PHASE_5_G6_ANDROID_V0_5_18_LOCAL_APK_PROVENANCE.md), [test status](ASRA_TEST_STATUS.md), [D-092 audit §§7–10](PHASE_5_G6_POST_D091_SEPARATE_PLANNING_AUDIT.md), [D-093](PHASE_5_G6_D093_SUPPORTED_D_RECONSTRUCTION_PROVENANCE.md), [D-094](PHASE_5_G6_D094_ORIGIN_CONVERSION_PROVENANCE.md), [D-095](PHASE_5_G6_D095_ROUTE_CONFIGURATION_RECONSTRUCTION_PROVENANCE.md).

## 3. Source/model inspection and evidence limits

Inspected current `MainActivity.extractG4AroundTarget`: it matches the fixed sample using name compatibility plus exact lot/road address, selects a single match from up to 50 items, reads the first guide and calls the matched result's toKNPOI. It returns a mutable `goalPoi` and a text summary. It does not return an immutable S record, current admission scope, response-generation binding or the full S destination/indoor projection. Its existing historical probe is not the future admission adapter and must not be reused as authority unchanged. D-074 reports 30 returned items and around_end=false: match_count=1 is sample matching within the inspected result, not complete discovery or global uniqueness.

`ActiveGuidancePoiObservation` supplies the supported seven-field target projection. `SupportedDestinationReconstructor` validates it, constructs a new KNPOI and exact-round-trips it. `FuelProduct.DIESEL` represents requested fuel; a `FuelInputSnapshot` timestamp describes user range reporting, not station freshness. No range expiry rule can be borrowed for S.

The backend `station-identity-contract.mjs`, its 54-case test matrix and `fuel-station-identity-evidence.v1` schema distinguish MATCHED/UNMATCHED/AMBIGUOUS/CONFLICT, provider namespaces, synthetic authority, entrance and legal approach, revision/deadline checks and authorization=false. Their live registry is disabled. They are a broader production identity contract, not an SDK S scalar adapter. Do not mark their composite VERIFIED merely because the new mechanics-only boundary accepts an input. Preserve their stricter production checks and existing tests.

The official [KNPOI reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html), read 2026-09-22, documents the Int-coordinate scalar constructor, nullable poiId/rpFlag and linkFilterType. Exact destinationType/indoor/constructor behavior comes from the unchanged pinned surface and executed D-093 evidence, not assumptions about rolling documentation. The inspected [KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) and preserved provider evidence establish no applicable S freshness duration here. Provider TTL, source-data age and server revision remain UNKNOWN; no claim that every private provider contract was examined. Only public documentation was retrieved; no provider/search/route API was called.

## 4. Minimum immutable S scalar projection

Proposed `SScalarEvidence` is one APP_LOCAL value record. Names below are design names, not existing SDK fields. No mutable SDK object, raw response, route geometry, secrets or free-form upstream errors belong in it.

| Group | Required copied values / read states | Why needed |
|---|---|---|
| Provenance | schema/admission-policy version, pinned SDK version, source kind, evidence reference, source observation key | Distinguish trusted capture from historical fixture and synthetic test; never infer authority from a caller-supplied string |
| Observation ownership | APP_LOCAL process/clock-session and acquisition generation for current observations; same observation key on facility, guide, converted target and fuel query | Detect mixed response/session records; APP_LOCAL key is not a provider revision |
| Station | intended namespaced subject, returned provider-native poiId, exact identity-basis/state; cross-provider association reference only if an external subject is intended | Bind S to the requested subject without global Local-ID equality |
| Facility/guide relation | facility KATEC Int pair, selected guide ordinal within the observation, guide count/selection basis, exact guide name and x/y/RPFlag reads, converted-target association basis | Prove this entrance belongs to this result and was selected explicitly; no centroid replacement or arbitrary first-guide default |
| Target | Int x/y, poiId read state/value, rpFlag read state/value, exact linkFilterType token, exact destinationType token, indoorInfoState | Exact supported reconstruction and no null/empty/default loss |
| Fuel | requested FuelProduct, provider operation/category code and fuel enum, originating query observation key, result membership | Bind Diesel to the Fuel-specific search; distinguish query relevance from stock/service |
| Scope/validity | HISTORICAL_TEST_FIXTURE_ONLY / SYNTHETIC_TEST_ONLY / CURRENT_MECHANICS_ONLY; validity basis/state; app receipt monotonic time+clock session for current data; provider as-of/revision explicitly UNKNOWN when absent | Prevent archived/test evidence from becoming current/live evidence |
| Derived admission | typed identity/entrance/product/reconstruction outcomes, bounded reason codes, diagnostic-only status | Preserve failure distinctions; evaluator derives these, never accepts a claimed ADMITTED flag |

Unknown archive fields need an explicit NOT_RECORDED provenance state; when adapting to existing target reads use UNSUPPORTED with NOT_RECORDED reason, never SDK_NULL. READ_ERROR means an attempted read failed; do not invent such an attempt for an archive omission. VALUE("") differs from SDK_NULL and VALUE("*").

Name/address are not planning constructor authority. Retain sample names/addresses only in test-source provenance needed to explain the historical match; a production record can refer to an independently qualified immutable identity assessment instead of duplicating raw strings. Phone, price, opening schedules, brand artwork, raw JSON and internal link IDs are unnecessary to this mechanics record. The D-093 diagnostic placeholder name is not station-name evidence.

## 5. Intended-station identity

For the smallest provider-native mechanics scope, intended subject is explicitly `KNSDK_POI:<exact nonempty id>` selected from the bound Fuel-around response. Require exact equality of intended ID, result ID and target poiId, the same source observation and an unambiguous selected result. No number parsing, trimming, case folding, leading-zero loss or fuzzy name-only acceptance. This establishes association to that provider record, not global real-world identity or station incarnation.

If the intended station originates in Opinet or Kakao Local, require a separately evidenced exact cross-binding for that subject and scope. Without it reject; do not relabel the intent as KNSDK-only to bypass the join. D-055 records the bounded historical `OPINET:A0010207 ↔ KAKAO_LOCAL:16471499` facility mapping using address/coordinate evidence. D-074 supplies the bounded sample's KNSDK result/entrance association. Preserve those as separately dated evidence references, not a general rule `Local ID == KNSDK poiId` or a new current join. Name/brand/address similarity or coordinate agreement alone cannot prove production identity, resolve duplicate branches or establish a vehicle entrance.

Identity states reuse MATCHED / UNMATCHED / AMBIGUOUS / CONFLICT, qualified by scope. Missing/null/empty target ID is UNMATCHED; multiple plausible selected-subject matches AMBIGUOUS; differing IDs or contradictory association CONFLICT. Only scope-specific MATCHED advances. No production G4 VERIFIED result is issued.

## 6. Facility → entrance → target association

Require facility/result, selected entrance guide and toKNPOI projection from one acquisition/observation key, with provider-native ID equality, exact target x/y equal to the selected guide x/y and exact RPFlag read equality. The bounded accepted guide label is exactly 입구; other labels/selection semantics are unsupported in this minimum slice. For the current evidence domain require a single explicitly associated guide; ambiguous/multiple guides reject until a separate selection policy exists. Guide ordinal is local, not a stable provider entrance ID.

Coordinates in the same provider KATEC representation need no invented cross-CRS tolerance. Facility and entrance may differ, as in D-074; do not replace the entrance with the facility coordinate. Equal coordinates alone would not prove association either. A record spliced from two matching-looking responses rejects. No raw result is retained after copying. Future trusted capture must establish the relationships; a caller writing same-generation=true cannot authenticate them.

The word 입구 and a successful route prove neither ingress/egress legality, temporary restriction status, unrestricted vehicle use nor correct carriageway approach. Those remain UNKNOWN and independently required for applicable production recommendation/execution. They do not block an isolated non-mutating mechanics test that makes none of those claims; known contradictions must remain visible and cannot be erased to admit production use.

## 7. Reconstruction and fuel binding

Reuse the unchanged D-093 reconstruction adapter after the stricter S checks. Require VALUE Int x/y; S poiId must be VALUE(nonempty exact provider ID), although D's general adapter permits null/empty. Require VALUE rpFlag, exact unique pinned link-filter and destination-type mappings, and an actually observed indoorInfoState=SDK_NULL. Present indoor extension, unobserved state or failed read rejects; no extension stripping.

RPFlag SDK_NULL rejects with underlying `RPFLAG_NULL_NOT_ROUNDTRIPPABLE`: the pinned constructor maps it to "*". Historical VALUE("") is reconstructible **as that field**, as D-093 proved. It does not make the incomplete historical S fully reconstructible. Preserve empty, "*" and other values exactly with no synthetic route/access bits. Require exact full supported getter round-trip, including independently allocated position; constructor/getter failure or mismatch rejects. This proves supported scalar equivalence only; hidden arrival/link equivalence stays UNKNOWN. The temporary new KNPOI used for offline validation is not retained in the immutable record or passed to planning.

Minimum supported fuel scope is `FuelProduct.DIESEL` bound to the historical `reqPoiSearchAround` OilSt category 10 and KNCarFuel_Diesel query and membership in its successful response. A generic name-search POI cannot substitute. Other fuel/category paths reject as unsupported in this slice; no silent generalization to gasoline/LPG. Search filter relevance is not independently verified stock, pump service, production FEATURE_MATCH or the vehicle's actual fuel suitability. Future active mechanics request must bind the same requested product and reject contradictory known fuel/config context; D-095 configuration fuel alone cannot prove what S sells.

## 8. Freshness and fixture decision

| Use | Admission and validity | What freshness blocks |
|---|---|---|
| A: TEST-ONLY OFFLINE FIXTURE | YES. Freeze evidence references and exact observed values; historical receipt/provider age may be UNKNOWN. Tests can assert correct rejection and separately use explicit synthetic complete inputs | No currentness needed to test deterministic logic. Missing required target data blocks a positive reconstruction outcome, not writing/running an offline negative test |
| B: TEST-ONLY future bounded planning fixture | Historical fixture is NOT admitted as-is. A separately approved fixture scope would need complete reconstructible target/association, explicit test-only provenance and its own request safeguards. Completing omissions synthetically creates a SYNTHETIC fixture, not measured historical S | Age alone need not block a clearly synthetic/frozen-coordinate response-mechanics experiment. It forbids claims about today's station. This audit supplies neither a complete historical target nor permission to dispatch it |
| Current mechanics S | Future trusted current-session acquisition, scalar copy from one query response, process/clock-session, local receipt time and acquisition generation; exact identity/entrance/product revalidation; a finite request budget and invalidation under D-092 §8 | Missing/mixed/obsolete acquisition, session/clock loss, changed station/guide/product, timeout or cancellation rejects current use. This is local validity, not provider-data freshness proof |
| C: CURRENT production/live S | NO historical promotion. Applicable G4/source/rights/currentness/access and claim-dependent evidence must be independently qualified | Receipt time or re-fetch alone cannot establish source age/TTL/incarnation validity. Unknown provider freshness policy remains an applicable production blocker |

For future current mechanics, consume only the acquisition bound to the same explicit diagnostic request batch. Do not cache/reuse it across requests or lifecycle gaps. Any newer acquisition, identity/entrance/product revision or request invalidation permanently retires that record for the request. Receipt monotonic time and app generation prove local ordering only. Actual provider generation/as-of is copied only if supported and supplied; otherwise UNKNOWN. Missing finite diagnostic timeout prevents dispatch; its future engineering value is not a provider TTL and is not invented here.

Historical freeze may retain: KNSDK poiId `16471499`, facility KATEC `(314873,544012)`, one guide ordinal 0 named 입구 at `(314863,544022)`, guide/target empty RPFlag, target ID/coordinate equality, observed None link-filter token, OilSt(10)/Diesel request provenance and per-experiment D-074/D-077/D-079 references. Preserve missing destinationType/indoor states and currentness as UNKNOWN/NOT_RECORDED. Do not fabricate one shared acquisition ID across all three experiments. A historical observation label names documentary provenance, not a recovered SDK generation.

Fixture factory/data lives in test sources only. No production registry entry, release resource, clock-refresh helper or fixture-to-current conversion is allowed. Production/current admission rejects historical and synthetic scopes before target construction; merely setting a scope string must not bypass trusted construction. Positive complete synthetic cases must have distinct fixture IDs and explicit per-field synthetic provenance; they cannot overwrite the faithful archive fixture. Admission status must retain test scope and always have planning/execution authority false.

## 9. Hours, price and access applicability

Unknown hours do not block S mechanics admission: it asserts no OPEN_NOW/OPEN_AT_ARRIVAL. Preserve D-041's ordinary non-urgent standalone optional/unknown policy and the **D-045 amendment at the top of the operating contract**, which also applies that claim-dependent policy to ordinary active-trip fuel stops. Do not resurrect older universal-hours text. Explicit open/24-hour/arrival requirements remain mandatory for their claims; qualified closure, unresolved negative history or conflict excludes/holds the candidate in the applicable recommendation policy. No runtime policy is changed here.

Price and price freshness are later ranking/recommendation evidence, unnecessary for identifying/reconstructing this provider-native S. No cheapest, savings, price ceiling or stock claim follows from admission. Applicable price constraints still require G5 evidence before a recommendation.

Legal/directional access remains UNKNOWN for this sample. It is not required to test copied-target construction/response mechanics in isolation; it remains a production route/access qualification obligation. No route success, rpFlag, destination-side signal or guide label can discharge it. S admission is neither recommendation nor execution authority.

## 10. Exact fail-closed outcomes

Proposed S-specific reason classes preserve native subreasons; no one-boolean failure model. Deterministic primary precedence is the table order; retain independently evaluated bounded reasons without constructing a target after an earlier precondition fails.

| Reason | Trigger |
|---|---|
| S_SCOPE_NOT_ALLOWED | Historical/synthetic submitted as current/production; unsupported policy/source; caller-asserted trust/admission |
| S_PROVIDER_GENERATION_MISMATCH | Facility, guide, converted target or fuel query observation keys differ; current process/session mismatch |
| S_IDENTITY_UNQUALIFIED | Missing/null/empty ID, UNMATCHED/AMBIGUOUS/CONFLICT, differing intended/result/target IDs, required external binding absent |
| S_ENTRANCE_UNQUALIFIED | No exact same-result guide relation, unsupported/ambiguous guide selection, coordinate/RPFlag association mismatch, centroid substitution |
| S_FUEL_TYPE_UNQUALIFIED | Missing/wrong product, category, operation or response membership; generic-search substitution; contradictory supported scope |
| S_STALE_OR_UNVERIFIED | Required current acquisition/clock/validity missing, obsolete, invalidated or timed out; cannot promote archive age to current |
| S_TARGET_EXTENSION_UNSUPPORTED | Indoor state present, unknown/unrecorded, unreadable or unsupported |
| S_RPFLAG_NOT_ROUNDTRIPPABLE | SDK_NULL RPFlag; preserve D-093 RPFLAG_NULL_NOT_ROUNDTRIPPABLE |
| S_TARGET_NOT_RECONSTRUCTIBLE | Other missing/invalid target read, unknown enum, constructor/getter failure or exact round-trip mismatch; retain safe D-093 subreason |

Only all applicable checks passing yields `S_ADMITTED_DIAGNOSTIC_ONLY`, with immutable qualification scope and `planning_dispatch=false`, `execution_authorized=false`, `fuel_execution=OFF`. A historical incomplete fixture may have both destination and extension failures; earliest failure follows the above precedence. No coordinates, IDs, addresses, RPFlag values or raw exception text in sanitized diagnostics. Internal records/tests may hold the minimum approved fixture scalars; diagnostics expose only bounded status/reason/scope/read-state information. No payload logging or provider→model path is added.

## 11. Selected next slice and minimum tests

**One next slice: offline immutable S-evidence admission adapter and focused tests, GPT-5.6 Sol / Medium.** Android action-layer value model + deterministic admission wrapper using existing D-093 target reconstruction; corresponding test-source fixtures and tests; necessary provenance/status/handoff updates only. No change to existing probe, observer, D/O/config behavior, backend identity policy, live registries, UI or version.

The adapter accepts copied evidence and an explicit offline test context, verifies §§4–10, returns an immutable diagnostic decision and retained scalar projection on success, and discards any temporary reconstructed KNPOI. No public network/current admission capability is implemented in this slice. Default/non-test invocation rejects. Trusted live capture and integration remain future work; offline equality checks cannot authenticate a provider.

Minimum future test groups (NOT RUN in this audit):

1. Faithful D-074 archive fixture retains observed empty RPFlag/coordinates/ID/filter; missing destination/indoor stays NOT_RECORDED and rejects positive admission. D-077/D-079 remain separate references; no fabricated common generation.
2. Explicit complete SYNTHETIC_TEST_ONLY Diesel/OilSt single-guide fixture passes to S_ADMITTED_DIAGNOSTIC_ONLY with no dispatch authority. Scope cannot be converted to current/production; default context rejects test facts and caller-asserted trust.
3. ID null/empty/difference, namespace differences, leading zeros, ambiguous match and absent required Opinet/Local cross-binding reject; a fuzzy name/coordinate coincidence is insufficient.
4. Different facility/guide/target/query generation, absent guide, multi-guide ambiguity, centroid target, coordinate or RPFlag mismatch reject independently with exact reasons.
5. Generic POI path, wrong category/fuel/product and missing response membership reject; request relevance never becomes stock/open/FEATURE_MATCH authority.
6. D-093 real pinned round-trip integration: empty RPFlag accepted in a complete synthetic target, SDK_NULL rejected, "*" stays distinct; required destination/filter reads and enums exact; indoor/nonrecorded/error refused; constructor/getter mismatch preserves reason.
7. Current-use validity rejection: archive/synthetic promotion, missing clock/acquisition, stale generation and invalidated record cannot be rescued by a new receipt timestamp. No live provider profile enabled or guessed TTL.
8. Immutable copy/source independence; input alteration cannot alter admitted evidence; no KNPOI/position reference leaks in result; sanitized output excludes coordinate/ID/address/flag/exception canaries.
9. Hours/price/access UNKNOWN leave mechanics-only test outcome unchanged and claims UNKNOWN; they never produce recommendation/execution authority or remove an explicit production requirement.
10. Static zero KNTrip/search/route/guidance/Opinet/network/waypoint dispatch in new files; existing D-093/D-094/D-095/observer regressions preserved. Focused real pinned constructor tests are sufficient; no new APK/physical/provider task is part of this successor.

These are future tests, not new PASS counts. Minimum future physical test for this selected slice: **none**. A later current-S capture would need a separately authorized bounded observation and complete target copy; it is not required before these offline tests and is not the next task now.

## 12. Ordered dependencies and remaining predicates

| Order | Dependency / status | Boundary |
|---|---|---|
| Preserved | D/O/full config reconstruction; bounded no-waypoint continuity/envelope PASS | Exact supported mechanics only |
| 1 — NEXT | Offline S admission record/wrapper/tests, NOT IMPLEMENTED | Single earliest dependency selected here |
| 2 — deferred | Qualified current S capture or separately admitted complete planning fixture; guarded request/ownership/invalidation integration | No old fixture/current promotion; no mixed O/D/config/S generations |
| 3 — deferred | Independently owned B and V planning mechanics under D-092 §§7–8 | Active KNTrip never mutated; new O/D/S POIs, positions, lists, configs/nested objects and trips; V has S at index 0 and preserves final D |
| 4 — interpretation OPEN | Traffic/data revision, map/routing-engine revision, departure epoch, server-effective options, directional origin context | Missing evidence blocks active-detour/paired-context qualification, not all future admitted mechanics |
| 5 — production/execution OPEN | Applicable identity/access/source/rights/privacy/cost/reachability/claim evidence and local generation-bound confirmation/mutation proof | No G6 closure or Fuel activation |

All guards from D-092 remain: process/launch/start/envelope/route/progress/location/request generations; O conversion policy, D, full config/options and S scope bound together; serialize admission and every callback; permanent invalidation on lifecycle/stop/new launch, target/stops/options/route/progress/ANY location change, generation change, timeout/error/partial response or shape mismatch. S admission alone does not implement these safeguards or allow B dispatch without S-qualified pair inputs.

A is current SDK active remaining route; B is fresh O→D and must never be called active baseline. A-remain is independent diagnostic data and cannot be subtracted from V. Later fresh V-B arithmetic remains FRESH_PLAN_PAIR_DIAGNOSTIC_ONLY / SAME_CONTEXT_UNPROVEN under D-092; no active-detour, savings or recommendation interpretation. Null vias/passedVias remain globally UNKNOWN; only the preserved explicit-empty continuous no-waypoint predicate admits that bounded scope. APP_LOCAL generations/stable brackets are not SDK atomicity.

After the next offline slice: G6-ACTIVE OPEN; G6-EXEC OPEN; atomicity UNPROVEN; heading/time/accuracy/effective provider context UNKNOWN; global G4 access and applicable production gates OPEN. Planning dispatch false, Fuel waypoint mutation OFF, Fuel execution OFF. No code, SDK test execution, CI/APK build, physical test, provider/search/route call, Opinet/Kakao REST, AWS/secret action or vendor contact occurred in this audit. Stop after documentation commit.
