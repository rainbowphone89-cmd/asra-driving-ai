# Phase 5 G6 — D-097 offline immutable S-evidence admission provenance

Date: 2026-09-22  
Status: OFFLINE SOURCE / TEST / CI PASS (bounded)  
Implementation head: `000e96d7d0481a806b56d1b68cc61dd61e0cfebd`  
Decision basis: D-096 §11  
Version: `0.5.21`, versionCode `50` (unchanged)

## Implemented boundary

Added `FuelStationEvidenceAdmission`, a deterministic Android action-layer adapter whose input is copied scalar/read-state/provenance evidence only. It has no MainActivity, observer, search, provider, backend, trip, route, guidance, waypoint or execution wiring.

The immutable input model binds:

- historical/synthetic/current-mechanics evidence scope, source kind, SDK/policy version, copied evidence references and validity state;
- intended provider namespace/ID, exact intended KNSDK ID, returned KNSDK ID, identity state/candidate count and an optional exact external binding;
- facility membership/coordinate, selected entrance guide count/ordinal/label/coordinate/RPFlag and target projection;
- component observation keys;
- Fuel-around operation, OilSt category 10, requested `FuelProduct.DIESEL`, Diesel query fuel, success and result membership;
- target Int x/y, exact nonempty poiId, RPFlag null/empty/value state, link-filter/destination tokens and explicit target-extension provenance.

No input boolean can confer trust. Explicit caller `TRUSTED` or `ALREADY_ADMITTED` claims reject. Only exact `HISTORICAL_TEST_FIXTURE_ONLY` + historical offline context/source or `SYNTHETIC_TEST_ONLY` + synthetic offline context/source is accepted for evaluation. Default, cross-fixture, current and production contexts reject; there is no scope-upgrade helper or current acquisition path.

Checks execute in the frozen fail-closed precedence:

1. `S_SCOPE_NOT_ALLOWED`
2. `S_PROVIDER_GENERATION_MISMATCH`
3. `S_IDENTITY_UNQUALIFIED`
4. `S_ENTRANCE_UNQUALIFIED`
5. `S_FUEL_TYPE_UNQUALIFIED`
6. `S_STALE_OR_UNVERIFIED`
7. `S_TARGET_EXTENSION_UNSUPPORTED`
8. `S_RPFLAG_NOT_ROUNDTRIPPABLE`
9. `S_TARGET_NOT_RECONSTRUCTIBLE`

Earlier rejection returns before target construction. Exact ID comparisons do not trim, parse, fold case, remove leading zeros or fall back to name/coordinate. External Opinet/Local intent requires an explicit exact copied binding; no global provider-ID equivalence exists.

Entrance admission requires one associated local ordinal-0 guide named exactly `입구`, membership in the selected result, exact guide/target coordinate and RPFlag equality and no facility-centroid substitution. This is target association only: legal ingress/egress, carriageway and unrestricted access remain UNKNOWN.

Fuel admission is limited to a successful KNSDK Fuel-around OilSt(10)/Diesel response and selected-result membership. It does not prove stock, pump service, operating hours, vehicle compatibility, price, ranking or production FEATURE_MATCH.

After S-specific checks, the adapter reuses the unchanged D-093 `SupportedDestinationReconstructor`. It requires VALUE Int x/y, VALUE(nonempty) poiId, exact VALUE RPFlag, exact supported link/destination tokens and observed SDK_NULL indoor state. SDK_NULL RPFlag retains `RPFLAG_NULL_NOT_ROUNDTRIPPABLE`; VALUE("") and VALUE("*") remain distinct. D-093 safe subreasons are retained. The temporary KNPOI is discarded; the successful retained record contains scalar values only.

Success is exactly `S_ADMITTED_DIAGNOSTIC_ONLY`, preserves test scope/source/observation/evidence/identity/entrance/fuel/reconstruction/validity, and always reports `planning_dispatch=false`, `execution_authorized=false`, `fuel_execution=OFF`. Sanitized output excludes IDs, coordinates, acquisition keys, names, addresses, raw RPFlag/provider payload and exception text. Hours/access remain UNKNOWN; price is NOT_APPLICABLE_TO_ADMISSION.

## Historical and synthetic fixture results

The faithful archive fixture retains the documented D-074 values:

- KNSDK poiId `16471499`;
- facility KATEC `314873,544012`;
- guide ordinal 0 / label `입구` / entrance KATEC `314863,544022`;
- guide and target RPFlag VALUE("");
- observed `KNPOILinkFilterType_None`;
- successful OilSt(10)/Diesel membership.

D-074 supplies the component observation key because that one observation contained facility, guide, converted target and query. D-077 and D-079 remain distinct supporting evidence references; they are not fabricated into a shared provider generation. Destination type and target-extension state remain explicitly NOT_RECORDED. Result: deterministic `REJECTED / S_TARGET_EXTENSION_UNSUPPORTED`; no fixture completion or current/production promotion.

The separate complete `SYNTHETIC_TEST_ONLY` fixture has an explicit synthetic acquisition, exact identity/result/target ID, one matching entrance guide, Diesel/OilSt binding, supplied supported destination/link tokens and SDK_NULL extension. Result: `S_ADMITTED_DIAGNOSTIC_ONLY`; D-093 exact round-trip matched; no KNPOI retained.

## Verification

The focused real pinned-SDK harness compiled the production adapter/tests with Kotlin 2.3.20 and executed the unchanged KNSDK 1.12.8-hotfix02 classes.

| Suite | Result |
|---|---|
| D-097 S admission | **24 PASS / 0 FAIL** |
| D-093 supported D | **16 PASS / 0 FAIL** |
| D-094 origin conversion | **15 PASS / 0 FAIL** |
| D-095 configuration reconstruction | **26 PASS / 0 FAIL** |
| Active observer | **21 PASS / 0 FAIL** |
| Combined local harness | **102 PASS / 0 FAIL** |

Coverage includes faithful archive refusal, complete synthetic success, scope/source anti-promotion, caller authority claims, empty/missing/different/leading-zero IDs, namespace/external-binding rules, ambiguous/conflicting identity, every component-generation mismatch, missing/ambiguous/wrong/detached guides, centroid/coordinate/RPFlag mismatches, generic/wrong-category/product/query/membership failures, validity states, every unsupported extension state, RPFlag null/empty/star, missing/unknown target fields, injected reconstruction mismatch, copied-result independence, no SDK reference retention, sanitization and deterministic precedence.

Static forbidden-call search over the two new files returned **0 matches** for KNTrip, trip/routing, guidance start/stop/destination mutation, KNSDK search/detail, Kakao REST, Opinet/provider/AWS access, waypoint/via mutation, `planning_dispatch=true` or Fuel activation. The only KNPOI construction is indirectly through the existing D-093 offline adapter.

GitHub Actions run [35719850565](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35719850565) completed **SUCCESS** at the implementation head:

- model interpreter contracts: PASS;
- Android unit contracts: PASS;
- automatic debug compilation: PASS;
- automatic artifact upload: PASS.

The CI by-product is `ASRA-debug-v0.5.21`, artifact ID `10691335206`, 48,525,927 bytes, digest `sha256:f42c314ac1a53d7d49256d8a0e664006dd286e40cc40a8f13169861e8dad6bed`. It is not a local-key build, installation, physical evidence or provenance renewal. No version bump, local APK, provider call, backend change or physical test occurred.

## Authority boundary and remaining dependency

D-097 closes only offline copied S-evidence admission mechanics. It does not implement or authorize current/live S capture, guarded active request generation, B/V/KNTrip planning, same traffic/map/engine/departure/effective-option/directional context, active baseline equivalence, SDK atomicity, recommendation or execution.

All completed D-074/D-077/D-079/D-083/D-084/D-088/D-091 and D-093/D-094/D-095 bounded evidence remains preserved. G6-ACTIVE OPEN; G6-EXEC OPEN; planning dispatch false; Fuel waypoint mutation/execution OFF.
