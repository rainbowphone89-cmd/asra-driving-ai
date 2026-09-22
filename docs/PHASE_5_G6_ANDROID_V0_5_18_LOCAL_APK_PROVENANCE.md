# Phase 5 G6 — Android v0.5.18 local APK provenance

Date: 2026-09-22
Status: LOCAL BUILD / UPLOADED-ARTIFACT CONSISTENCY PASS; PHYSICAL PROBE PENDING
Build source: `fed3efb9207d3591801283411874079f4f17cf38`
Decision: D-078. No architecture or runtime-policy change.

## Evidence received

- User build transcript: `붙여넣은 텍스트 (1)(20260922-035939).txt`.
- `ASRA-kakao-debug-v0.5.18.apk`.
- `ASRA-kakao-debug-v0.5.18.apk.idsig`.
- The transcript records a fast-forward to the exact build source and `SOURCE_HEAD=fed3efb9207d3591801283411874079f4f17cf38`.
- Windows build workspace in this evidence: `C:\ASRA`. This observation does not amend the MASTER's workspace policy or authorize another project copy.

## Uploaded APK inspected without executing it

| Check | Result |
|---|---|
| APK bytes | 71,246,086 |
| SHA-256 computed from uploaded bytes | `F032D2F1834FD6C47F9A492F1C56988125D4DD7348B99FCEB767DF87526B9FA8` |
| Transcript SHA-256 / byte length | Exact match |
| ZIP CRC check | PASS; no failing entry |
| Binary manifest package | `com.rainbowphone89.asra` |
| Binary manifest versionName | `0.5.18` |
| Binary manifest versionCode | `47` |
| Binary manifest minSdk / targetSdk | 26 / 36 |
| Diagnostic marker in compiled DEX | `G6_FUEL_VIA_ROUTE_PROBE` |
| Diagnostic button label in compiled DEX | `G6 · 주유소 경유 경로 진단` |
| Uploaded idsig bytes | 570,755; presence recorded only |

The local build transcript reports `BUILD SUCCESSFUL`, `BUILD PASS`, `SIGNATURE PASS`, one signer, and successful APK Signature Scheme v2/v3 verification. `MODEL_INTERPRETER_CONFIGURED=True` is also reported by the local builder; it is not a live endpoint or credential-entitlement test.

Signature verification evidence is the user's local apksigner output bound to the uploaded APK by the matching full-file SHA-256. No independent apksigner execution or v4/idsig verification was performed in this review. The review is not a reproducible-build proof or a malware/security audit. No credential values are recorded here.

## Source-reviewed physical test contract

Reviewed `MainActivity.kt` at the build source, including the UI binding and `runG4KnsdkPoiProbe`.

- The current button label is **G6 · 주유소 경유 경로 진단**.
- Baseline: fixed synthetic O -> deterministic original final D.
- Via: the same O -> provider-native station entrance S -> the same D.
- D is the regression destination `강남역 2호선 입구`.
- Both calculations use Recommand and TEST_AVOID_OPTIONS.
- This diagnostic does not start guidance. It is not a snapshot/mutation of existing active guidance.
- Displayed `status=SUCCESS` alone is insufficient: all preservation fields must be checked individually.

Expected bounded-success evidence:

```text
G6_FUEL_VIA_ROUTE_PROBE
mode=BASELINE_VS_VIA
status=SUCCESS
around_status=EXACT_MATCH
match_count=1
baseline_goal_preserved=true
via_count=1
via_entrance_preserved=true
final_destination_preserved=true
guidance_started=false
execution=OFF
```

Capture the associated guide/goal/via/original-final coordinates and IDs, both distance/duration pairs, signed delta_distance_m/delta_duration_s, and destination-side indicators. Do not fabricate expected route totals, clamp a negative delta, or infer entrance access from destination-side indicators.

## NEXT EXACT TASK — one stationary physical diagnostic

The D-078 local-build submission prerequisite has now been reviewed. Proceed only to the existing bounded physical probe:

1. User copies the verified APK to the phone's Download folder and taps it to install/update. Do not require USB/ADB installation. Do not uninstall the existing app as a troubleshooting shortcut.
2. Open ASRA with no active guidance; allow SDK initialization. Use current-location permission control if needed. The diagnostic route origin remains synthetic, not the displayed GPS location.
3. Tap **G6 · 주유소 경유 경로 진단** once. Do not press **회귀 테스트 길안내 · 강남역**, set another destination, or start a driving test.
4. Return overlapping screenshots of the full scrollable diagnostic text, including all preservation booleans and distance/time/delta fields. An error or false preservation field must be returned as observed; do not mark physical PASS or repeat calls indefinitely.

No new build, Work implementation task, AWS deployment, model call, provider activation, or subsequent active-guidance test is authorized by this evidence record. G6-ACTIVE/G6-EXEC remain OPEN; global G4 and other outstanding live gates are unchanged. Fuel execution remains OFF. Physical result is PENDING until the actual screenshots are reviewed.
