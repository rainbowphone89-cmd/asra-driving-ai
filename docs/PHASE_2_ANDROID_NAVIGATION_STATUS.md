# ASRA V1 — Android Phase 2 Navigation Status

Date: 2026-09-20
Track: Android-first
Status: **ANDROID PHASE2 CLOSED PASS**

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
- Previous-route resume after process death is not claimed; clean cold-restart reconciliation and fresh-session recovery are proven. This is deferred as non-blocking for the Android Phase2 exit gate.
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

Physical-device observation confirmed route recalculation and continuation on the new route. Milestone 3 is PASS.


## Milestone 4 — explicit guidance stop / restart

Status: **PHYSICAL PASS**

Correction from physical testing:
- the previously reported successful end was destination-arrival completion,
- pressing ASRA's active `길안내 종료 · 목적지` button on v0.2.6 did not actually cancel guidance,
- therefore the previous Milestone 4 PASS claim is withdrawn.

v0.2.8 changes the explicit stop path:
- active ASRA stop requests call `KNNaviView.guideCancel()` instead of raw `KNGuidance.stop()`,
- successful UI-SDK cancellation immediately clears ASRA's active-guidance state and restores search controls,
- physical v0.2.8 testing confirmed cancellation and search recovery, but the next selected destination did not begin guidance,
- v0.2.9 records that explicit cancellation leaves KNNaviView in safe-driving mode and uses `KNNaviView.guideNewDestinations(...)` for the next route; first-launch guidance still uses `initWithGuidance(...)`,
- physical testing confirmed cancellation, search recovery, different-destination selection, and successful fresh guidance start,
- the existing `guidanceGuideEnded()` callback uses the same reset helper if the provider callback arrives.

Milestone 4 is closed PASS. No voice/LLM behavior was added.

## Next exact task

Using installed v0.2.6, start guidance while stopped, force-stop ASRA from Android Settings, relaunch it, and verify there is no stale active-guidance UI/state and that a new destination search and guidance session can start. Observe first; do not add process-recovery code unless this test exposes a failure.


## Milestone 5 — process/cold-restart reconciliation

Status: **PHYSICAL PASS FOR CLEAN COLD-RESTART STATE**

Purpose:
- verify that an abrupt app process stop does not leave ASRA in a stale or contradictory navigation state after relaunch,
- verify fresh destination search and guidance can start after relaunch,
- avoid implementing persistence/recovery behavior before observing the actual KNSDK/app restart boundary.

Physical test uses the existing v0.2.6 build. Start guidance while stopped, force-stop the app from Android Settings, relaunch, inspect the state, then start a fresh route. If the state is coherent, no hotfix is required. If stale state, crash, or blocked navigation is observed, implement only the smallest reconciliation fix supported by the observed behavior.


## Milestone 6 — waypoint primitive

Status: **PHYSICAL PASS**

v0.2.7 adds a temporary Phase2 waypoint test harness without adding voice/LLM behavior:
- normal destination search remains unchanged when no waypoint is selected,
- the user can arm waypoint selection, search a place/address, and store one candidate as a waypoint,
- the next normal destination selection converts both waypoint and goal from WGS84 to KATEC,
- KNSDK.makeTripWithStart receives the waypoint through its vias list,
- after guidance starts successfully, the temporary waypoint state is cleared.

This validates the navigation provider primitive required later for voice commands such as adding a stopover. It is not the Phase4 natural-language action layer.

## Next exact task

Sync C:\ASRA from main, build/install v0.2.10, change the temporary `경로옵션` selector from 추천 to 시간 우선 or 거리 우선, then search/select a destination and verify the selected option is shown in the route summary and guidance starts normally.


## Arrival completion

Status: **PHYSICAL PASS**

An earlier physical-device test reached the destination and KNSDK ended guidance automatically on arrival. This is distinct from the later explicit-cancel tests and is recorded separately.

## Milestone 7 — route-priority primitive

Status: **PHYSICAL PASS**

v0.2.10 adds a temporary Phase2 route-priority selector without adding voice/LLM behavior:
- options exposed for this test are 추천, 시간 우선, 거리 우선,
- the selected KNRoutePriority is captured when a route request begins,
- the same priority is passed to KNTrip.routeWithPriority(...), KNNaviView.initWithGuidance(...), and post-cancel KNNaviView.guideNewDestinations(...),
- the selected option is shown in the route summary so the physical test can verify which provider option was used.

Kakao Mobility documents KNRoutePriority values for 추천, 시간 우선, 거리 우선, 고속도로 우선, and 큰 길 우선; this milestone validates the provider primitive before Phase4 natural-language route-option commands.

## Next exact task

Physical-device verification completed with 시간 우선: the selected priority was displayed in the route summary and guidance started normally. Milestone 7 is PASS. Android Phase2 exit gate is closed; proceed to Android Phase3 voice/audio foundation.


## Android Phase2 exit

Status: **PASS — ANDROID TRACK**

Physical evidence now covers current location, provider coordinate conversion, place/address search, candidate selection, route rendering, guidance start, off-route rerouting, explicit cancel/restart, clean process restart, waypoint routing, arrival completion, and route-priority selection. The repeated non-guidance manual camera recenter UX and previous-route resume after process death remain deferred/non-blocking. iOS parity remains deferred by D-017 and is not claimed.
