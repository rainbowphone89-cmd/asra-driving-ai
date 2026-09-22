# Phase 5 G6 — D-094 primary-route O conversion source/test provenance

Date: 2026-09-22  
Status: OFFLINE SOURCE / TEST / CI PASS (bounded)  
Implementation head: `056d8ab58c11ffaa5583c06e0e66e683c56ba9e4`  
Decision basis: D-092 §5  
Version: `0.5.21`, versionCode `50` (unchanged)

## Implemented boundary

Added a scalar-only `PrimaryRouteOriginConverter`. Its only inputs are copied
`ActiveGuidanceRead<Double>` primary-route KATEC X/Y values. It accepts no raw
GPS, WGS84/device-location output, live KNLocation, route/trip/guidance object,
callback object, provider result, or D-079 synthetic origin.

Both axes must be VALUE. SDK_NULL, READ_ERROR and UNSUPPORTED reject as
`ORIGIN_X_NOT_VALUE` or `ORIGIN_Y_NOT_VALUE`. NaN and either infinity reject;
there is no coercion, default or zero substitution.

The frozen APP_LOCAL policy is
`KATEC_DOUBLE_TO_INT_TIES_EVEN_V1`:

1. require a finite source inside the closed Int domain before rounding;
2. apply `Math.rint`, explicitly nearest integer with ties-to-even;
3. keep the rounded value as Double and require finite, integral and closed-Int
   range again;
4. convert to Int only after those checks, convert back to Double and require an
   exact selected-integer round-trip;
5. require `abs(source - converted.toDouble()) <= 0.5` independently per axis.

No clamp, saturation, direct source truncation or overflow behavior is used.
The 0.5 bound is only numeric KATEC-coordinate-domain error. It is not metres,
GPS accuracy, map-match tolerance, route tolerance or physical-position proof.

Success copies immutable source, converted and error values into an offline
admission and reports only
`ORIGIN_REPRESENTATION_CONVERSION_MATCHED_DIAGNOSTIC_ONLY`. Exact coordinates
remain out of sanitized output. Position accuracy, heading, direction,
carriageway and measurement freshness remain UNKNOWN; success is not planning
authorization.

## Verification

The focused JVM/Kotlin suite completed **15 PASS / 0 FAIL**. It covers the
frozen positive and negative examples, all requested half ties, representative
positive/negative non-halves, the per-axis read-state matrix, every non-finite
value on each axis, exact and immediately adjacent Int bounds, +0.0/-0.0,
the per-axis error bound, fail-closed post-round guards, immutable copied
results and coordinate-free diagnostics.

Although no shared production behavior was changed, the preserved suites were
also rerun:

- D-093 supported-D reconstruction: **16 PASS / 0 FAIL**;
- active guidance observer regressions: **21 PASS / 0 FAIL**.

Static forbidden-call search over the new production and test files returned
**0 matches** for KNPOI/KNTrip construction, trip/routing, guidance mutation,
search/provider/Opinet access, via/waypoint mutation or Fuel execution.
`planning_dispatch=false` and `fuel_execution=OFF` remain explicit.

GitHub Actions run
[35709188294](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35709188294)
for the implementation head completed **SUCCESS**: model interpreter contracts,
Android unit contracts, automatic debug compilation and artifact upload all
passed. The automatic artifact is `ASRA-debug-v0.5.21`, ID `10685379108`,
48,488,744 bytes, archive digest
`sha256:a78ce8d3583e6f24a4f59d8b484473673f216915485146422a3d4364b049910e`.
It is only a CI by-product, not a local-key, installation, physical-test or
provenance-renewal artifact. No APK was built locally or installed.

## Accepted and rejected boundary

Admission requires both copied scalar reads to be VALUE, finite and inside the
closed Int range before rounding, then finite/integral/in-range after the
ties-to-even selection, exact Int back-conversion and no more than 0.5 numeric
error per axis. Any failed predicate rejects the whole two-axis result with no
admission.

This proves only deterministic bounded Double-to-Int representation mechanics
for copied primary-route O. It does not prove freshness, physical accuracy,
heading/direction/carriageway/link identity, active-route equivalence, SDK
atomicity, effective route context or planning/execution safety.

## Remaining dependency

Supported D reconstruction and O representation conversion are now bounded
offline PASS. The next smallest dependency is the separately frozen offline
full route-configuration reconstruction/admission contract from D-092 §6,
including strict required-field state checks, independent nested objects and
exact projection round-trip. S qualification, request generation, B/V
planning, callbacks, pair arithmetic, active-remain interpretation, artifact /
physical planning evidence and execution remain deferred.

G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint
mutation/execution OFF.
