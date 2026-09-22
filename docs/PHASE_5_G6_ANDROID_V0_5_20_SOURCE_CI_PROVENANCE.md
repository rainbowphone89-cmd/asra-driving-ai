# Phase 5 G6 — Android v0.5.20 source and CI provenance

Date: 2026-09-22
Status: SOURCE / CI / LOCAL-KEY ARTIFACT PROVENANCE PASS; PHYSICAL TEST PENDING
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


## Local-key artifact provenance — PASS, 2026-09-22

The user's existing Windows workspace was `C:\ASRA` for this build evidence; no new repository copy was created. The transcript verified current main `15bdf971c59d8bfdf58eb10be75694b56938d4c4` and runtime implementation ancestor `b1294776b113644a8f772939a1c374e89334eb48` before building.

Local builder evidence:
- versionName `0.5.20`, versionCode 49;
- output `ASRA-kakao-debug-v0.5.20.apk`;
- BUILD SUCCESSFUL / BUILD PASS / SIGNATURE PASS;
- APK Signature Scheme v2=true, v3=true, one signer;
- model interpreter configured; key values were not printed.

Uploaded artifacts were independently inspected without executing them:

| Check | Result |
|---|---|
| APK bytes | 71,278,854 |
| APK SHA-256 | `804034D588E238C81B6C08328711E8069EAEE3A30873B0CC136EAD15A931ACAC` |
| idsig bytes | 570,755 |
| idsig SHA-256 | `D6440D3CA77A496680427CB8B88D9206CE684746BF82AA5B4008830234F61E45` |
| transcript byte/hash agreement | exact |
| ZIP CRC | PASS |
| package | `com.rainbowphone89.asra` |
| manifest versionName | `0.5.20` |
| manifest versionCode | `49` |
| signer certificate SHA-256 | `F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239` |
| signer lineage | matches previously verified local v0.5.19 signer |

Compiled D-085 markers found in the APK include:
- `G6_ACTIVE_SNAPSHOT_PROBE`;
- `BLOCKED_CONTINUITY_LOST`;
- `continuity_state`;
- `launch_binding`;
- `pending_launch_generation`;
- `bound_guidance_generation`;
- `observation_generation`;
- `old_generation_invalidated`;
- `observer_mutation_calls`;
- `fuel_execution=OFF`;
- `atomicity=UNPROVEN`.

This verifies build/artifact provenance only. It is not a reproducible-build proof, credential-entitlement audit or physical continuity PASS.

## Authorized next physical evidence

Use only the verified v0.5.20 local-key APK. Safely stationary:
1. install/update through the phone Download folder; no USB/ADB installation;
2. start one ordinary destination guidance with no waypoint;
3. background the app once using Home, then return once without stopping/editing guidance;
4. after a new guidance location observation is available, invoke **G6 · ACTIVE SNAPSHOT 읽기 진단** once;
5. return overlapping screenshots of the complete diagnostic output.

The expected class is fail-closed after continuity loss, preferably `BLOCKED_CONTINUITY_LOST` or a stricter non-ready result, with sticky continuity reason, old generation invalid, `observer_mutation_calls=0` and `fuel_execution=OFF`. Ordinary navigation may continue. Do not repeat to force a favorable result.

No driving, Fuel probe, waypoint insertion, route comparison/provider call, AWS change or Fuel activation is authorized.


## Physical lifecycle continuity result — PASS (bounded), 2026-09-22

The verified local-key v0.5.20 APK was exercised once in the D-085 stationary lifecycle scenario.

Observed diagnostic:
- `status=BLOCKED_NO_ACTIVE_GUIDANCE`;
- `continuity_state=LOST (APP_LOCAL)`;
- `continuity_reason=ACTIVITY_PAUSE`;
- `launch_binding=NONE (APP_LOCAL)`;
- pending/bound launch generation NONE;
- guidance-start observation false;
- current SDK trip/goal, route and primary-route location observations were still present after return;
- capture bracket stable;
- atomicity UNPROVEN;
- observer mutation calls 0;
- Fuel execution OFF.

This physically demonstrates the intended sticky-loss property for one background/return sample: renewed SDK trip/route/location visibility does not resurrect the old observer session.

`old_generation_invalidated=false` is recorded as observed. The test did not take a diagnostic snapshot before the lifecycle gap, so no prior snapshot generation existed for that flag to represent. It is not used to override LOST continuity.

No driving, provider call, route comparison, Fuel mutation or execution occurred. G6-ACTIVE and G6-EXEC remain OPEN.
