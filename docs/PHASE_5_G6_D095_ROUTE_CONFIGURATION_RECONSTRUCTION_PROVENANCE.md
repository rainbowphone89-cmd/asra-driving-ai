# Phase 5 G6 — D-095 route-configuration reconstruction provenance

Date: 2026-09-22  
Status: OFFLINE SOURCE / TEST / CI PASS (bounded)  
Implementation head: `437c909fc2e15b65475b1ee52fe07ac1c704bc2a`  
Decision basis: D-092 §6  
Version: `0.5.21`, versionCode `50` (unchanged)

## Implemented boundary

Added `RouteConfigurationReconstructor`, an offline adapter whose only input is
the copied scalar/read-state `ActiveGuidanceConfigurationObservation`. It
accepts no active KNRouteConfiguration, KNTrip, KNRoute, guidance object,
callback object or other mutable SDK input reference.

The route-configuration wrapper and all required top-level constructor fields
must be VALUE. Car type, fuel and usage tokens map only through a unique exact
`toString()` match over the pinned enum values. Boolean and Int values are
preserved without defaulting, clamping or interpreting vehicle units/sentinels.

Nullable nested admission is fail-closed:

- Freight SDK_NULL is accepted only with every freight child SDK_NULL. A true
  VALUE parent requires all four VALUE children and an exact unique freight
  enum token. False, mixed, unreadable and unsupported states reject.
- Autonomous is required by the pinned top-level constructor. Its parent must
  be VALUE(true), and both use-link and oddId children must be VALUE. No default
  object is fabricated.
- Preferred SDK_NULL is accepted only with both children SDK_NULL. A true VALUE
  parent requires an exact unique type token; extra preserves SDK_NULL,
  VALUE("") and nonempty VALUE distinctly. False or inconsistent states reject.

Success constructs a NEW top-level configuration and NEW present nested
objects, projects them through the supported getters, and admits only exact
fieldwise equality as
`ROUTE_CONFIGURATION_RECONSTRUCTION_MATCHED_DIAGNOSTIC_ONLY`. Constructor and
getter/projector exceptions become sanitized rejection; KNRouteConfiguration
equality is not used.

`useMultiRoute`, route priority and avoid options remain copied immutable
request-binding evidence only. Their read states and scalar values are not
attached to a trip or route request, and their completeness is not promoted to
server-effective configuration or planning authority.

## Pinned constructor and enum evidence

The focused harness executed the unchanged real
`knsdk_ui:1.12.8-hotfix02` classes:

- KNRouteConfiguration `(KNCarType, KNCarFuel, Boolean, KNCarUsage, Int, Int,
  Int, Int, FreightOption?, AutonomousDrivingOption, PreferredRouteOption?)`;
- FreightOption `(Boolean, Int, Boolean, KNFreightCarType)`;
- AutonomousDrivingOption `(Boolean, Int)`;
- PreferredRouteOption `(KNPredefinedOptionType, String?)`.

The pinned `classes.jar` SHA-256 is
`c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`;
the Android stub SHA-256 is
`84072541cbb711eff89f7277100ff854929a446dba7ceb1b195c340e0b4fd3cb`.

Tests enumerated every pinned value and confirmed unique exact tokens and real
constructor/getter round-trip for 7 KNCarType, 8 KNCarFuel, 3 KNCarUsage,
5 KNFreightCarType and 5 KNPredefinedOptionType values. Unknown tokens reject;
there is no ordinal, case-folding, fallback or guessed-default mapping.

## Verification

Focused real-SDK route-configuration suite: **26 PASS / 0 FAIL**. Coverage
includes fully populated reconstruction; every pinned enum; every top-level
non-VALUE state; full Int boundaries; nullable parent/child consistency;
freight/autonomous/preferred refusal matrices; null/empty/nonempty preferred
extra; exact oddId preservation; independent config and nested identities;
source immutability; injected constructor/getter/mismatch failures; copied
request-binding evidence; and sanitized non-authoritative output.

Preserved suites were also rerun:

- D-093 supported-D reconstruction: **16 PASS / 0 FAIL**;
- D-094 primary-route O conversion: **15 PASS / 0 FAIL**;
- active guidance observer regressions: **21 PASS / 0 FAIL**.

Static forbidden-call search over the new production/test files returned
**0 matches** for KNTrip, makeTripWithStart, routeWithPriority, guidance
mutation, search/provider/Opinet access, waypoint/via mutation,
`planning_dispatch=true` or Fuel execution enablement.

The initial implementation commit
`ff7e4dc9f6dcaa6a96fae1f27bbc8e0b7cbc293f` triggered GitHub Actions run
[35712076661](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35712076661),
which **FAILED** at `compileDebugKotlin`: the repository compiler rejected early
returns inside three expression-body admission functions. This was a compiler
compatibility defect, not a test-policy or SDK-round-trip failure.

Compatibility fix `437c909fc2e15b65475b1ee52fe07ac1c704bc2a`
changed only those functions to block bodies. The focused real-SDK suite was
rerun at **26 PASS / 0 FAIL**. GitHub Actions run
[35712609309](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35712609309)
then completed **SUCCESS**: model interpreter contracts, Android unit contracts,
automatic debug compilation and artifact upload all passed.

The automatic artifact is `ASRA-debug-v0.5.21`, ID `10688100336`,
48,500,790 bytes, archive digest
`sha256:c7227521c3cf4741e275fefdd440d23ebf6325d053bdb9630b0b5da16bcdde86`.
It is a CI by-product only, not local-key, installation, physical-test or
provenance-renewal evidence. No APK was built locally or installed.

## Authority boundary and remaining dependency

This proves only copied supported configuration projection → independent real
pinned object graph → exact supported getter round-trip, or conservative
rejection. It does not prove applied server defaults/overrides, effective
provider context, same traffic/map/engine/departure context, SDK atomicity,
planning readiness or execution safety. The makeTripWithStart fourth nullable
String remains `csId`, not a configuration argument.

D-093 D reconstruction, D-094 O representation and D-095 configuration
reconstruction are bounded offline PASS. The next earliest dependency is a
qualified provider-native Fuel entrance S. Its supported scalar projection,
identity/entrance association, freshness and validity admission must be fixed
before request-generation or B/V mechanics work.

G6-ACTIVE OPEN. G6-EXEC OPEN. effective_context=UNKNOWN.
planning_dispatch=false. Fuel waypoint mutation/execution OFF.
