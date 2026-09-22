# Phase 5 G6 — Android v0.5.21 source and CI provenance

Date: 2026-09-22
Status: SOURCE / CI / LOCAL-KEY ARTIFACT PROVENANCE PASS; PHYSICAL EVIDENCE PENDING
Runtime implementation head: `fdf819626fa9ea044d865b870b5f653030f62adf`
Decision basis: D-089 §9
Version: `0.5.21`, versionCode 50

## Implemented boundary

The D-089 observation-only slice adds one immutable, device-memory envelope:
- explicit `VALUE / SDK_NULL / READ_ERROR / UNSUPPORTED` scalar read states;
- exact integer target x/y, nullable/blank-preserving poiId and rpFlag, linkFilterType and destinationType;
- explicit indoor extension state, with present unsupported data blocking completeness;
- explicit-empty launch provenance plus separate vias/passedVias read states and the bounded strict no-waypoint predicate;
- the complete pinned typed route-configuration projection, useMultiRoute, route priority/avoid, and the launch-time null configuration-argument state;
- exact finite primary-route Double coordinates without conversion or heading inference;
- independently labelled KNTrip remainDist/remainTime diagnostics with error/negative values unavailable;
- app-local generation header and monotonic bracket with a second value-projection read;
- value-based destination/stop/config invalidation and existing sticky continuity loss.

The returned envelope holds copied values only. Mutable KNSDK references remain ephemeral association checks inside the observer. Loss, stop, reset/reinitialization, superseding launch, contradiction, route/location or progress change clears the observer's retained current envelope.

Diagnostic output is sanitized and declares `OBSERVATION_ONLY`, `planning_dispatch=false`, `effective_context=UNKNOWN`, heading/time/accuracy UNKNOWN, `atomicity=UNPROVEN`, zero observer mutation calls and Fuel execution OFF.

This implementation creates no planning KNTrip, performs no route/search/provider call, mutates no guidance object and does not enable Fuel.

## Verification

Local bounded verification:

| Check | Result |
|---|---|
| Focused observer suite compiled with Kotlin 2.3.20 | 21 PASS |
| Pinned KNSDK typed getter probe against 1.12.8-hotfix02 UI AAR | COMPILE PASS |
| Backend contracts | 479 PASS / 0 FAIL |
| Local full Gradle run | unavailable because the workspace Gradle proxy could not reach Google Maven; GitHub Actions below is authoritative |

GitHub Actions run [35701733296](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35701733296) completed successfully for runtime head `fdf819626fa9ea044d865b870b5f653030f62adf`.

| Check | Result |
|---|---|
| Model interpreter contracts | PASS |
| Android unit contracts | PASS |
| Focused D-089 observer cases | 21 present and PASS within Android unit step |
| Android debug APK build | PASS |
| Artifact upload | PASS |
| Artifact name | `ASRA-debug-v0.5.21` |
| Artifact ID | `10682233146` |
| Artifact bytes | `48,480,626` |
| Artifact archive SHA-256 | `905b40a7b5a93d09b72fe5f63dc7225e03b57ab59ba56a1050f9f729cba9e386` |

The CI artifact lacks the user's local runtime credentials and is not physical-test-ready evidence.

## Preserved limits

D-079/D-083/D-084/D-088 bounded physical PASS, D-086 CI PASS and D-087 artifact PASS remain preserved. D-088 is still app-local bounded continuity evidence, not durable SDK session identity.

SDK-null stop lists remain UNKNOWN globally even where the explicit-empty launch supports the narrow no-waypoint diagnostic. Full hidden arrival/link equivalence, effective defaults, heading/carriageway/time/accuracy, SDK atomicity, active remaining-path baseline equivalence and same traffic/map/engine/departure context remain OPEN.

G6-ACTIVE and G6-EXEC remain OPEN. Fuel waypoint mutation and execution remain OFF.

## Required successor

Build the exact final main with the established Windows local-key workflow and verify source/version, signature, APK/idsig hashes, manifest and compiled D-089 markers. Stop before installation, physical testing or any planning/provider action.

Only after local-key provenance passes may the separate D-089 §10 stationary read-only envelope sample be authorized.


## Local-key artifact provenance — PASS, 2026-09-22

Windows build source:
- authoritative workspace used: `C:\ASRA`;
- remote/source main: `4416cf87f600f16ba9ca2f5d12915985b6ba6f8f`;
- runtime implementation ancestor: `fdf819626fa9ea044d865b870b5f653030f62adf`;
- post-runtime changes verified docs-only;
- versionName `0.5.21`, versionCode 50;
- builder output `ASRA-kakao-debug-v0.5.21.apk`;
- BUILD SUCCESSFUL / BUILD PASS / SIGNATURE PASS;
- APK Signature Scheme v2=true, v3=true, one signer;
- model interpreter configured and key values not printed.

Uploaded artifacts independently inspected:

| Check | Result |
|---|---|
| APK bytes | 71,311,622 |
| APK SHA-256 | `FEBE2E96B6B9F7E4D138CB615D38BE7FA46E13DF492E6B75F849A9E08D979071` |
| idsig bytes | 574,851 |
| idsig SHA-256 | `CC9BCCAADC6EF0C5100080006A7D62650D37ED65136DB15D72287FFA8640D0A6` |
| transcript byte/hash agreement | exact |
| ZIP CRC | PASS |
| manifest package | `com.rainbowphone89.asra` |
| manifest versionName | `0.5.21` |
| manifest versionCode | `50` |
| signer certificate SHA-256 | `F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239` |
| signer lineage | matches previously verified local signer |

Compiled D-089 markers present in the APK:
- `G6_ACTIVE_OBSERVATION_ENVELOPE`;
- `target_projection_complete`;
- `configuration_complete`;
- `no_waypoint_basis_admitted`;
- `origin_finite`;
- `planning_dispatch=false`;
- `effective_context=UNKNOWN`;
- `atomicity=UNPROVEN`;
- `observer_mutation_calls`;
- `fuel_execution=OFF`.

This is artifact provenance only. It is not a reproducible-build proof, provider-rights audit, effective-context qualification or physical envelope PASS.

## Authorized next physical evidence

Use only the verified v0.5.21 local-key APK.

Safely stationary, foreground only:
1. install/update through the phone Download folder; no USB/ADB and no uninstall-first shortcut;
2. start one ordinary destination guidance with explicitly no waypoint;
3. keep ASRA foregrounded; do not Home/background;
4. after matching guidance start and a primary-route observation, invoke the read-only G6 observation-envelope diagnostic exactly once;
5. return overlapping screenshots covering the complete sanitized envelope output.

Record as observed:
- envelope presence/completeness;
- target projection completeness/equality;
- target extension state;
- no-waypoint admission plus vias/passed read states;
- configuration completeness/equality;
- origin presence/finite status;
- remainDist/remainTime diagnostic availability;
- app-local generations/bracket;
- `planning_dispatch=false`;
- `effective_context=UNKNOWN`;
- heading/time/accuracy UNKNOWN;
- `atomicity=UNPROVEN`;
- `observer_mutation_calls=0`;
- `fuel_execution=OFF`.

PARTIAL/UNKNOWN/BLOCKED is valid evidence. Do not repeat to force COMPLETE/PASS. No Home/return, post-stop retest, driving, Fuel probe, planning route calculation, provider call, guidance mutation or Fuel activation is authorized.


## Physical foreground observation-envelope result — PASS (bounded), 2026-09-22

Using the verified local-key v0.5.21 APK, one stationary foreground ordinary no-waypoint guidance session produced:

- `G6_ACTIVE_OBSERVATION_ENVELOPE`;
- `mode=OBSERVATION_ONLY`;
- `status=OBSERVATION_CAPTURED`;
- continuity BOUND / START_BOUND launch binding;
- current trip and goal VALUE with goal matching launch;
- complete supported target projection;
- target extension SDK_NULL;
- explicit-empty launch plus SDK_NULL vias/passedVias admitted the narrow no-waypoint basis while their global semantics remain UNKNOWN;
- current route configuration VALUE and complete, matching the start-bound copied projection;
- launch configuration argument state SDK_NULL;
- route priority, avoid options and useMultiRoute VALUE;
- finite primary-route origin VALUE;
- SDK-reported active remaining distance 43100 m and remaining time 2618 s as diagnostic-only values;
- stable projection and local capture brackets;
- complete envelope;
- effective context UNKNOWN;
- heading/time/accuracy UNKNOWN;
- atomicity UNPROVEN;
- planning dispatch false;
- observer mutation calls 0;
- Fuel execution OFF.

The output remained sanitized; no exact target/origin coordinates, destination identifiers or route key values were exposed.

This closes only the bounded physical field-copy/envelope sample defined by D-089 §10. It does not establish current-route/fresh-plan equivalence, provider-effective defaults, same traffic/map/engine/departure context, hidden arrival-link equivalence, planning qualification or execution authority.
