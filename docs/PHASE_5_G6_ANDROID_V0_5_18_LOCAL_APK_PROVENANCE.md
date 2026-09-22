# Phase 5 G6 — Android v0.5.18 local APK provenance

Date: 2026-09-22
Status: LOCAL BUILD / UPLOADED-ARTIFACT CONSISTENCY PASS; PHYSICAL O→S→D PROBE PASS (BOUNDED)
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

## Physical result received — PASS (bounded)

Physical Android screenshots from the verified v0.5.18 local-key APK show:

- `G6_FUEL_VIA_ROUTE_PROBE`
- `mode=BASELINE_VS_VIA`
- `status=SUCCESS`
- `around_status=EXACT_MATCH`
- `match_count=1`
- around POI ID `16471499`
- facility KATEC `314873,544012`
- provider guide `입구`
- guide/goal KATEC `314863,544022`
- goal POI ID `16471499`
- synthetic start KATEC `315509,543629`
- original final KATEC `314217,544415`
- `baseline_goal_preserved=true`
- `via_count=1`
- via[0] KATEC `314863,544022`
- via[0] POI ID `16471499`
- `via_entrance_preserved=true`
- via goal KATEC `314217,544415`
- `final_destination_preserved=true`
- baseline = 2088 m / 554 s
- via = 2847 m / 752 s
- signed delta = +759 m / +198 s
- `via_destination_on_left=true`
- `via_has_other_side_route=false`
- `guidance_started=false`
- `execution=OFF`

Verdict: the bounded synthetic no-guidance O→S→D mechanics PASS. The exact provider-native station entrance survives waypoint insertion and the original final destination remains preserved while both paired routes calculate successfully.

This is not a live active-guidance snapshot, current-route-lineage proof, legal ingress/egress proof, complete candidate-ranking proof or waypoint-mutation execution proof. No G6 live gate in the detour contract is closed by this bounded device result. In particular G6-ACTIVE and G6-EXEC remain OPEN.

The destination-side indicators are recorded as provider outputs only. They do not establish lawful or unrestricted station access.

## NEXT EXACT TASK — G6-ACTIVE read-only semantics audit in Work

Use **GPT-6 Astra, Medium reasoning**.

Perform a read-only G6-ACTIVE feasibility/evidence audit before any active-guidance mutation implementation. Read MASTER → PHASE MODEL PLAN → CURRENT_HANDOFF → PHASE_5_FUEL_DETOUR_CONTRACT → current Android KNSDK integration and relevant official/versioned KNSDK documentation.

Determine the smallest supported way to capture, on a safely stationary Android device with guidance already active:
- authoritative current trip/session identity;
- original final destination D and remaining stops/order;
- current-route/progress lineage;
- an atomic/current origin + heading/map-match snapshot suitable for a baseline;
- the exact SDK semantics needed to prove that a later O→S→D comparison belongs to the same active trip;
- failure/reroute/revision conditions that invalidate the snapshot.

Prefer a **read-only diagnostic first**. Do not mutate guidance, insert a waypoint, enable Fuel execution, deploy AWS, change provider rights, read secret values, call unrelated live APIs, or claim G6-ACTIVE/G6-EXEC closed. If public SDK documentation is insufficient, identify the exact missing provider statement/API evidence rather than guessing.

Finish by committing any audit/documentation only and record exactly one next task.
