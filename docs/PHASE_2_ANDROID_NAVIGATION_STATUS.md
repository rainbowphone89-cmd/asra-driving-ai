# ASRA V1 — Android Phase 2 Navigation Status

Date: 2026-09-20
Track: Android-first
Status: **MILESTONE 1 PHYSICAL GUIDANCE PASS / PHASE 2 IN PROGRESS**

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
