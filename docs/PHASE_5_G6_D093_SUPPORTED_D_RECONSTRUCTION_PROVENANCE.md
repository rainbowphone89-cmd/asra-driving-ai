# Phase 5 G6 — D-093 supported-D reconstruction source/test provenance

Date: 2026-09-22  
Status: OFFLINE SOURCE / TEST / CI PASS (bounded)  
Implementation head: `b5e87a2eb7f55eaf62508caa33ace63dcbff2a8f`  
Decision basis: D-092 §11  
Version: `0.5.21`, versionCode `50` (unchanged)

## Implemented boundary

Added a scalar-only `SupportedDestinationReconstructor`. Its only input is
`ActiveGuidancePoiObservation`; it accepts no active KNPOI, KNTrip, route,
location O, configuration, Fuel station S, guidance object, or provider client.
There is no MainActivity/observer callback/planner wiring.

The adapter:

- requires VALUE Int KATEC x/y and performs no coordinate conversion;
- preserves poiId SDK_NULL/empty/value exactly;
- rejects rpFlag SDK_NULL as `RPFLAG_NULL_NOT_ROUNDTRIPPABLE`;
- attempts rpFlag empty/nonempty values only with exact getter equality;
- maps link-filter and destination-type tokens by unique exact `toString()`
  equality over the pinned typed enum values, without ordinal/fallback/case
  normalization;
- admits only indoor/extension SDK_NULL;
- creates a NEW KNPOI with fixed non-authoritative name `D_DIAGNOSTIC` and
  null address, restores typed link/destination fields through public setters,
  then projects all supported fields back;
- returns the KNPOI only for exact fieldwise equality, labelled
  `TARGET_RECONSTRUCTION_MATCHED_DIAGNOSTIC_ONLY`;
- returns no object on rejection, construction error, projection read error,
  or round-trip mismatch;
- emits only sanitized status/reason plus hidden-arrival UNKNOWN,
  `planning_dispatch=false`, and `fuel_execution=OFF`.

No KNPOI equality shortcut, active-object copy constructor, Parcel/JSON,
reflection, mangled linkId, RPFlag mutation helper, search, reverse geocoding,
planning, route, guidance mutation, provider, Opinet, waypoint mutation, or
Fuel execution path was added.

## Pinned real-KNPOI verification

The focused local harness compiled production adapter/tests with Kotlin 2.3.20
and executed the real classes from the unchanged public
`knsdk_ui:1.12.8-hotfix02` classes.jar. Android API linkage was supplied by a
local Android stub jar; no SDK class was replaced or faked.

| Input / tool | Evidence |
|---|---|
| knsdk_ui AAR SHA-256 | `685b39530506e18a26679dc0263ea3b31682179906ea3b31682179906ea457f` |
| classes.jar SHA-256 | `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` |
| Android stub jar SHA-256 | `84072541cbb711eff89f7277100ff854929a446dba7ceb1b195c340e0b4fd3cb` |
| Runtime | OpenJDK 17.0.20 |
| Focused supported-D tests | **16 PASS / 0 FAIL** |
| Existing observer regressions | **21 PASS / 0 FAIL** |

The focused suite directly instantiates the pinned KNPOI and exercises public
constructors/getters/setters. It enumerates all two pinned link-filter values
and all three destination-type values, confirms unique tokens and exact
round-trip, and rejects unknown or non-VALUE required enum input.

The separate constructor-characterization test physically executes:

`KNPOI(..., rpFlag = null).rpFlag == "*"`

Result: **PASS**. This is the reason the adapter rejects source rpFlag SDK_NULL;
it is not a normalization rule and does not claim that `"*"` equals null.

Other focused cases cover exact Int bounds, poiId null/empty/value, rpFlag
empty/`"*"`/opaque value, indoor refusals, unreadable coordinates and
identifiers, injected post-construction projection mismatch, unchanged source
on success/failure, independent KNPOI/position instances, supported-setter
mutation isolation, and sanitized non-authoritative output.

## Zero-planning check and CI

Static forbidden-call search over the new production and test files returned
**0 matches** for trip creation/routing, guidance start/stop/destination
mutation, KNSDK search/detail APIs, Opinet/provider access, via mutation,
`planning_dispatch=true`, or Fuel enablement.

GitHub Actions run
[35706612243](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35706612243)
for the implementation head completed **SUCCESS**:

- model interpreter contract step: PASS;
- Android unit contract step, including the real pinned KNPOI tests: PASS;
- automatic debug compilation: PASS;
- automatic artifact upload: PASS.

The automatic artifact is `ASRA-debug-v0.5.21`, ID `10684144172`,
48,482,540 bytes, archive digest
`sha256:f5b49dc51a64fdfc737c8c69fd5b7049cd1213a1fb769aeefb4246cfd14109eb`.
It is a CI by-product only, not a local-key, installation, provenance renewal,
or physical-test artifact. No APK was built locally or installed.

## Accepted and rejected boundary

Accepted only when x/y are VALUE Int; poiId is SDK_NULL or exact VALUE;
rpFlag is exact VALUE; both typed enum tokens are exact unique VALUE; indoor is
SDK_NULL; construction and every supported getter round-trip match.

Rejected conservatively for null/error/unsupported rpFlag, non-VALUE or
unmapped/ambiguous required enums, unreadable coordinates/poiId, any non-null
or unreadable target extension, construction/read failure, or any field
mismatch. Hidden arrival/link equivalence remains UNKNOWN.

This proves only offline supported-D reconstruction mechanics. It does not
authorize KNTrip creation or planning and does not close G6-ACTIVE/G6-EXEC.
D-079/D-083/D-084/D-088/D-091 bounded physical evidence remains preserved.

## Remaining dependency

The next smallest dependency is the separately frozen offline O-coordinate
conversion policy from D-092 §5. Route configuration, S qualification, B/V
planning, request generation/invalidation, pair arithmetic, active-remain
comparison, artifact/physical planning evidence, and execution remain deferred.

G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint
mutation/execution OFF.
