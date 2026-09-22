# Phase 5 G6 — Android v0.5.19 local APK provenance

Date: 2026-09-22
Status: LOCAL BUILD / UPLOADED-ARTIFACT CONSISTENCY PASS; PHYSICAL READ-ONLY ACTIVE SNAPSHOT PASS (BOUNDED)
Build source: `d436bd64c9aa208185ca71789a11b957b0d25feb`
Runtime implementation CI head: `a451d7bf043d8c98db35b7879f6f6118f31cb453`
Decision basis: D-080 / D-081. No Fuel execution or waypoint mutation enabled.

## Source and build provenance

The user's Windows build transcript records:
- repository root `C:\ASRA`;
- remote/expected/source HEAD `d436bd64c9aa208185ca71789a11b957b0d25feb`;
- versionCode 48;
- versionName `0.5.19`;
- builder output `ASRA-kakao-debug-v0.5.19.apk`;
- BUILD SUCCESSFUL / BUILD PASS / SIGNATURE PASS;
- APK Signature Scheme v2=true and v3=true, one signer;
- model interpreter configured, with key values not printed.

Git comparison from the successful implementation CI head `a451d7bf...` to build source `d436bd64...` shows no Android runtime source changes after the CI-tested implementation. The later changes are documentation plus local-builder artifact naming hygiene.

## Uploaded artifacts inspected without executing them

| Check | Result |
|---|---|
| APK bytes | 71,278,854 |
| APK SHA-256 | `7EDC3721C212E07A38AE158ED09DE2DFE7F7A5142DE4E58C25A9EEE3C8514493` |
| idsig bytes | 570,755 |
| idsig SHA-256 | `88AF3F852B8405D6F1F023A61EBEF730D53F2FAF666885A47AA4C71590C03721` |
| Transcript APK hash/size | exact match |
| Transcript idsig hash/size | exact match |
| ZIP CRC | PASS; no failing entry |
| Manifest package | `com.rainbowphone89.asra` |
| Manifest versionName | `0.5.19` |
| Manifest versionCode | `48` |
| Compiled marker | `G6_ACTIVE_SNAPSHOT_PROBE` present |
| Compiled marker | `BLOCKED_NO_ACTIVE_GUIDANCE` present |
| Compiled marker | `fuel_execution=OFF` present |
| Compiled marker | `atomicity=UNPROVEN` present |

The APK v2 signing block certificate SHA-256 is:
`F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239`.

That certificate fingerprint is identical to the previously verified local-key v0.5.18 APK in the current evidence set. This binds the new APK to the same local debug signer lineage. The user's local apksigner output supplies the independent v2/v3 signature-validation result.

This review is not a reproducible-build proof or malware/security audit and does not validate private credential entitlement. No credential values are recorded.

## Physical test contract

The next test is the D-080 stationary read-only diagnostic only.

1. Copy the verified `ASRA-kakao-debug-v0.5.19.apk` to the phone Download folder and install/update by tapping it. No USB/ADB installation is required. Do not uninstall first as a troubleshooting shortcut.
2. Keep the vehicle safely stationary. Open ASRA and allow SDK/location initialization.
3. Start ordinary navigation using the existing destination-search flow to one destination with **no intermediate waypoint**. Do not use the Fuel probe and do not tap the waypoint-setting control.
4. Wait for the existing KNSDK guidance-started state to appear.
5. Tap **G6 · ACTIVE SNAPSHOT 읽기 진단** exactly once.
6. Return overlapping screenshots of the full diagnostic text.

Relevant expected/read-only fields include:
`G6_ACTIVE_SNAPSHOT_PROBE`, `mode=READ_ONLY`, `status=...`, `guidance_start_observed`, trip/goal/via/passed-via observations, route/location presence, capture bracket, invalidation status, `atomicity=UNPROVEN`, `observer_mutation_calls=0`, and `fuel_execution=OFF`.

`OBSERVATION_CAPTURED` is useful bounded evidence, but missing/UNKNOWN/PARTIAL/INVALIDATED outcomes are legitimate observations and must be returned as seen. Do not repeat indefinitely to manufacture a favorable result. The physical test cannot close G6-ACTIVE or G6-EXEC by itself.

No Fuel waypoint insertion, active-trip mutation, AWS change, provider call, secret read or driving is authorized by this evidence record.


## Physical read-only active snapshot result — PASS (bounded)

Stationary physical Android screenshots from the verified v0.5.19 local-key APK show one ordinary guidance session to a user-selected destination with no intermediate waypoint and the following diagnostic result:

- `G6_ACTIVE_SNAPSHOT_PROBE`
- `mode=READ_ONLY`
- `status=OBSERVATION_CAPTURED`
- `sdk_version=1.12.8-hotfix02`
- `guidance_start_observed=true`
- `process_epoch_present=true (APP_LOCAL)`
- `guidance_epoch=1 (APP_LOCAL)`
- `guidance_state_available=true`
- `trip_present=true`
- `goal_present=true`
- `goal_matches_launch=true`
- `launch_stops_explicitly_empty=true`
- `sdk_vias_is_null=true`
- `sdk_vias_count=UNKNOWN`
- `passed_vias_is_null=true`
- `passed_vias_count=UNKNOWN`
- `route_present=true`
- `route_key_present=true`
- `route_priority_available=true`
- `route_avoid_options_available=true`
- `route_epoch=1 (APP_LOCAL)`
- `location_observed=true`
- `raw_location_present=true`
- `matched_location_present=true`
- `primary_route_location_present=true`
- `road_context_present=true`
- `location_sequence=34 (APP_LOCAL)`
- `progress_sequence=1 (APP_LOCAL)`
- `lifecycle_epoch=3 (APP_LOCAL)`
- `heading_semantics=UNKNOWN`
- `measurement_time_semantics=UNKNOWN`
- `accuracy_semantics=UNKNOWN`
- `capture_bracket_stable=true`
- `snapshot_invalidated=false`
- `invalidation_reason=NONE`
- `atomicity=UNPROVEN`
- `observer_mutation_calls=0`
- `fuel_execution=OFF`

Verdict: the D-080/D-081 diagnostic physically demonstrates a bounded, stationary, process-local read-only observation of an already-running ordinary guidance session without observer mutation. It also demonstrates goal-to-launch equality and provider route/location presence for this no-intermediate-stop sample.

This result does **not** establish an execution-grade active snapshot, durable SDK session/revision identity, nullable-via empty semantics, passed-stop occurrence semantics, qualified heading/time/accuracy, cross-object atomicity, complete revision coverage, same-context active baseline equivalence, or safe waypoint mutation. Therefore G6-ACTIVE and G6-EXEC remain OPEN.

The next physical evidence step is a single post-stop fail-closed check using the same verified APK: the user ends guidance through the existing ordinary control, then invokes the read-only snapshot diagnostic once. The observer itself must not stop guidance.


## Post-stop physical fail-closed result — PASS (bounded)

Using the same installed verified APK, the user ended ordinary guidance through the existing control and invoked the read-only diagnostic once.

Observed:
- `status=BLOCKED_NO_ACTIVE_GUIDANCE`;
- `guidance_start_observed=false`;
- current trip/goal/route absent;
- route key/context absent;
- capture bracket stable;
- raw/matched location observation can remain present, but primary-route location and road-context evidence are absent;
- atomicity remains UNPROVEN;
- observer mutation calls 0;
- Fuel execution OFF.

This is bounded negative evidence that residual location observation does not resurrect active guidance. No new APK, route request, Fuel mutation or provider action was used.
