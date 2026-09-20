# ASRA V1 — Android Phase 2 Navigation Status

Date: 2026-09-20
Track: Android-first
Status: **MILESTONE 2 PHYSICAL PASS / MILESTONE 3 REROUTE VALIDATION IN PROGRESS**

## Milestone 1 — deterministic real navigation

Verified on a physical Android device with KNSDK UI 1.12.8-hotfix02:

- Device-local current location acquired.
- ASRA WGS84 start converted with KNSDK WGS84ToKATEC.
- Deterministic destination: Gangnam Station test POI.
- KNTrip created and route requested.
- Route rendered on the embedded Kakao navigation map.
- Destination marker rendered.
- KNGuidance/KNNaviView guidance UI started.
- Physical screenshots show 191.1 km and approximately 130 minutes.
- Immediate maneuver banner and road guidance UI are visible.

## What this proves

Android can execute the core deterministic chain:

current location → provider coordinate conversion → trip → route → render → guidance start.

This is stronger than Phase1 map-only evidence.

## What is not yet proven

- User-entered place/address search and candidate selection.
- General destination coordinates from Kakao Local.
- Waypoints.
- Route-option changes.
- Moving-vehicle reroute and recovery.
- Off-route behavior.
- Guidance stop/restart and process-death reconciliation.
- Arrival completion.
- Voice/AI command execution.
- iOS parity.

## Next exact task

Implement Android Phase2 milestone 2:
place/address search → candidate selection → selected destination → route → guidance.

Keep the fixed Gangnam route as a deterministic regression test. Do not add voice or LLM behavior in this milestone.


## Milestone 2 — user-selected destination

Build status: **PASS**

Implemented:
- Kakao Local keyword place search.
- Address-search fallback.
- Current-location distance sort for keyword results.
- Up to 5 candidate buttons with name/address/distance.
- Candidate WGS84 coordinates converted with KNSDK WGS84ToKATEC.
- Selected candidate feeds the existing KNTrip → route → KNGuidance path.
- Fixed Gangnam route preserved as a deterministic regression test.
- Kakao REST API key injected only from local user Gradle properties for debug builds; key values are not printed by the build helper.

Evidence:
- GitHub Actions run 35455081196: PASS.
- User-provided Windows build: PASS.
- v0.2.1 APK produced successfully.

Physical-device verification still pending.

## Next exact task

Install v0.2.1 on the physical Android device, acquire current location, search "영주역", select the intended result, and verify:
1. correct candidate list,
2. route rendering to the selected result,
3. KNNaviView guidance start.

Do not add voice/LLM yet.


## Milestone 2 physical evidence

Status: **PASS**

Observed on the physical Android device:
- 영주역 search returns the real 영주역 KTX station as candidate #1 after relevance-first ranking.
- Candidate selection starts real KNSDK guidance; observed route about 3.8 km / 9 min.
- Exact address 조암로 72-39 returns the exact address and starts guidance; observed route about 4.8 km / 10 min.
- Therefore place/address search → candidate selection → WGS84 destination → KATEC conversion → route → guidance start is physically verified.

Residual UI regression:
- The KNSDK current-location marker is correctly positioned.
- After pressing 현재 위치 확인, map camera can remain at a previous Seoul view instead of recentering on the marker.
- This is a camera-state issue, not a location-coordinate failure.
- v0.2.3 explicitly animates the map camera to the refreshed current-location KATEC coordinate only when guidance is not active.

Build-repair and physical evidence:
- The first v0.2.3 user Windows build failed at MainActivity.kt because WGS84ToKATEC returned DoublePoint while KNMapCameraUpdate.targetTo expected FloatPoint.
- Commit ac8b2a8912e22c58e4013e9f1c3508cdd61aafeb changes only the camera target conversion to katec.toFloatPoint().
- GitHub Actions run 35457776324: PASS, including debug APK build and artifact upload.
- The interrupted Windows packageDebug run still produced a structurally valid but unsigned APK; the user recovered it with zipalign + the existing Android debug keystore. Signature verification passed with APK Signature Scheme v2/v3 and the installed package reported versionName 0.2.3 / versionCode 10.
- Physical v0.2.3 evidence: pressing 현재 위치 확인 from the initial non-guidance map view recenters to the correct current-location marker.
- Additional physical finding: after manually panning the non-guidance map away, pressing 현재 위치 확인 again did not immediately recenter while stationary. Root cause is ASRA only recenters inside the next location callback; a stationary device may not deliver a fresh callback immediately.
- Guidance behavior is separate and healthy: after route guidance starts, the map centers on the current position; if the user pans/zooms away during guidance, KNNaviView returns to current-position tracking after a short idle period.
- v0.2.4 commit 31d3a238d65bc94ff4a7d30c2e8602a98e6bc7de adds immediate recenter from the already-known lastLocation before requesting a fresh fix, only when guidance is not active.
- v0.2.4 versionCode 11 / versionName 0.2.4; GitHub Actions run 35459525105: PASS.
- Repeated non-guidance manual-pan recenter verification is DEFERRED / NON-BLOCKING. It is not a core Phase2 gate for the voice-first V1 and can be revisited during later UI/Phase8 driving QA.

## Next exact task

Sync C:\ASRA from main, build/install v0.2.5, start real guidance, safely deviate from the planned route, and verify the KNSDK lifecycle reaches off-route detection and then route-change application. Preserve existing search/guidance behavior. Do not add voice/LLM yet. Use a passenger or interact only while stopped.


## Milestone 3 — reroute / off-route recovery

Status: **IMPLEMENTED FOR OBSERVABILITY / PHYSICAL TEST PENDING**

v0.2.5 adds user-visible/log observability for the existing KNSDK reroute lifecycle callbacks without altering route calculation logic:
- route-change check started,
- existing route retained,
- route-change error,
- off-route detected,
- new route applied.

The physical gate is to observe a real off-route event and subsequent route-change application during guidance. This is a core Phase2 navigation requirement from the master execution plan, unlike the deferred non-guidance manual camera-recenter UX.
