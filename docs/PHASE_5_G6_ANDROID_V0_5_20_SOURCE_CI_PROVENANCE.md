# Phase 5 G6 — Android v0.5.20 source and CI provenance

Date: 2026-09-22
Status: SOURCE / CI PASS; LOCAL-KEY BUILD, SIGNATURE PROVENANCE AND PHYSICAL TEST PENDING
Runtime implementation head: `b1294776b113644a8f772939a1c374e89334eb48`
Decision basis: D-085 / D-086
Version: `0.5.20`, versionCode 49

## Implemented boundary

The D-085 read-only observer slice adds:
- app-local launch generations across manifest, asynchronous trip/route completion and SDK start;
- exact in-process trip-reference association without exporting raw object identity;
- stale callback guards for superseded launch attempts;
- sticky continuity loss and bounded reason codes;
- old-observation invalidation with refreshed capture only inside a continuous bound session;
- explicit APP_LOCAL diagnostics for continuity, launch binding and generations.

Ordinary navigation and callback forwarding remain in place. The observer performs no SDK/provider/mutation operation. Fuel waypoint insertion and execution remain OFF.

Nullable vias/passedVias are still UNKNOWN. Heading, measurement time and accuracy remain UNKNOWN. The app-local bracket is not an SDK atomic snapshot. Active remaining-path and same traffic/map/departure context equivalence remain unproven.

## CI evidence

GitHub Actions run [35694558547](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35694558547) completed successfully for implementation head `b1294776b113644a8f772939a1c374e89334eb48`.

| Check | Result |
|---|---|
| Model interpreter contracts | PASS |
| Android unit contracts | PASS |
| Focused observer cases | 16 present and PASS within Android unit step |
| Android debug APK build | PASS |
| Artifact upload | PASS |
| Artifact name | `ASRA-debug-v0.5.20` |
| Artifact ID | `10679623780` |
| Artifact archive SHA-256 | `a53391fd05cf9f899cd15acd43d9a02eb733717f6a0baa2b1f851984b1e5ed6c` |

The CI artifact does not contain the user's local runtime credentials and is not physical-test-ready evidence.

## Required local-key provenance step

Use the authoritative Windows workspace `D:\ASRA` and `scripts/build-android-kakao-debug.ps1`. Before building, verify current GitHub main contains the runtime implementation head above and has no later Android runtime change.

Return:
- `ASRA-kakao-debug-v0.5.20.apk`;
- matching `.idsig`;
- sanitized builder transcript containing source/remote checks, version, build result, APK and idsig size/hash, and apksigner v2/v3/signer result without secret values.

The review must independently verify byte/hash agreement, ZIP CRC, package/versionCode/versionName, compiled D-085 markers and signer lineage. Stop before installation or device testing.

## Deferred physical evidence

After local-key provenance passes, perform only the D-085 §8 stationary background/return scenario. A lost observer session must remain blocked after a new location callback and capture. Ordinary guidance may continue; the observer must not stop, restart or edit it.

This future bounded test cannot close G6-ACTIVE or G6-EXEC and does not authorize planning, provider calls, Fuel waypoint mutation or execution.
