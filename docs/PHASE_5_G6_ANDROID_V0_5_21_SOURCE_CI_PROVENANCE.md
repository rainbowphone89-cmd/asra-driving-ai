# Phase 5 G6 — Android v0.5.21 source and CI provenance

Date: 2026-09-22
Status: SOURCE / CI PASS; LOCAL-KEY ARTIFACT AND PHYSICAL EVIDENCE PENDING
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
