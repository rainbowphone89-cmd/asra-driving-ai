# D326-R3-P2 — Current Location button-first physical regression evidence gate design

Recorded 2026-10-05 KST. DESIGN / PHYSICAL-EVIDENCE-GATE ONLY.

**VERDICT: A / PLAN READY bounded. Physical product regression PASS remains NO. Physical Group3 PASS NO. Production activation NO. P3 NOT STARTED.**

## 1. Authority, read boundary and starting gate

Starting remote main: 1a8b15bfeb429820aa52c221bef5a7214e00fb6f.
Starting tree: 230dc49bff7827c976f4e5850229d114c3f5ac71.
Fresh main and Git commit/tree matched. Recursive tree untruncated; AGENTS.md absent.

Mandatory master development plan, phase/model plan, newest handoff and test status were read in that order. Then R3 reconciliation, I1 implementation, I1-R2 repair, I1-R3 atomic dispatch repair, independent I2-R1-R2 provenance and P1 APK provenance were read in order. MainActivity was read narrowly for button, permission, map/status, camera, controls and lifecycle behavior. Coordinator/location-controller/Gradle declarations corroborate those specific rules; no implementation audit restarted. Historical D324, C3 cold-boundary, original-process/Activity one-gate design and final D326 physical evidence were read only to preserve custody rules and identify obsolete procedure.

Source identities:
- MainActivity.kt: 2e1b9c9da21590cc5d204d3d675fecd5d5b82c94.
- CurrentLocationMapBootstrap.kt: 37845a84cc7be3192c1605f9f9b25f743f3190ad.
- DeviceLocationController.kt: e73f60fc4cb0db2dc916ba5e93d910e348f33e7f.
- app/build.gradle.kts: 01e5ded3ea205676bb930b909f5843c630969e34.

No new source blocker found within this bounded plan review. Independent repair/audit results remain authoritative. Presence of keys does not prove vendor/network/runtime health.

Local Windows authority is C:\ASRA per newest P1/handoff, superseding the master plan's historical D:\ASRA path for this sample. Do not create or modify a competing Windows project.

## 2. Exact eligible P1 artifact

| Identity | Required value |
|---|---|
| Build source HEAD | 07f798395c07b534066c15ed64e11c925779fa50 |
| Build source tree | b6ee3f9965acde828f71f2728b6fe6f81e758e9d |
| Canonical APK | C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk |
| APK bytes | 71803142 |
| APK SHA256 | 7286FD6D821FCCADE36FA35B55F7B705879DFAC4D626AE8D191BDE8CF4453666 |
| Package | com.rainbowphone89.asra |
| versionName / versionCode | 0.5.21 / 50 |
| Signer certificate SHA256 | F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239 |
| Fresh idsig SHA256 | 1DD68B63FEF56B6EDC2D5C8CE074E02CA241BE586BB4399CF8BD47EA90638147 |
| Companion bytes | 574851 |

[P1 provenance](PHASE_5_G6_D326_R3_P1_FINAL_MAIN_LOCAL_KEY_ANDROID_APK_PROVENANCE_REFRESH.md) is the build/binary/signature evidence authority. These values are read from verified provenance, not newly measured artifacts in P2. The later P1/P2 docs commits are not APK build HEADs. No historical D325 APK or CI artifact substitution. Same version alone cannot establish source identity. P1 v2/v3=true and v4=false remain unchanged; idsig presence is not v4 verification.

## 3. Restored product behavior and explicit supersession

Cold ordinary launch -> initial shell may have NO map -> Current Location EXACTLY ONCE -> canonical init and request-scoped location proceed -> first healthy Kakao navigation map WITHOUT deliberate Home/return -> current device-local location and automatic camera recenter -> independently eligible controls.

MAP-FIRST and LOCATION-FIRST are both valid. They must join within the same original action and sample; no required callback order.

Old D324 no-touch/wait/Home/return first-map procedure is **SUPERSEDED YES for this R3 sample**. Its historical truth and past results remain untouched. Do not seek the first map by Home/return. Do not require a map before the button, or wait for one before pressing it. Initial map absence is acceptable/expected, not failure. If a map happens to be present at cold launch, record it honestly as PREEXISTING_MAP: the button may test refresh/recenter, but this is not evidence of first-map creation from the button and cannot satisfy this primary sub-gate. No relaunch to obtain a preferred initial condition.

Current Location does not automatically start destination route guidance. This sample validates map bootstrap/location/recenter and selected readiness only.

## 4. Future P3 setup preconditions — no execution here

Safely stationary/parked; one known physical Android device; intended-device count1, state=device, non-emulator, expected local device SHA256, current user0. Historical expected device hash: 8f1553cd479fa55c0a8be6b776dee77ea88e70942f558671c7886dda46c21eb6. Reconfirm intended device; do not transplant prior process/Activity hashes.

Before the measured boundary:
1. Recheck canonical APK bytes/hash and signer. Install exactly this APK as a same-signer update, retaining app data; no uninstall, clear-data, replacement keystore, package change or downgrade.
2. Establish installed package/version/signature AND byte identity: resolve the exact package's installed base APK, pull/read only that APK to a private local inspection location, hash it and require equality to the P1 APK. Package/version plus installer success alone is insufficient. A split/multiple/ambiguous path or unreadable installed bytes is BLOCKED_APK_CUSTODY; stop before launch. Retain sanitized identity results only.
3. Determine SEARCH_PROVIDER_CONFIGURED by the secret-safe exact-APK method below. Never infer it from the Native Key.
4. Fine/precise permission and Android location service ready before the final force-stop. Perform any permission setup through system settings before the measured boundary. Network available; record coarse environment availability without claiming vendor health.
5. Continuous recording already running before force-stop. Recorder UI/Quick Settings, permission setup, USB prompts, orientation and other setup complete. No rotation/multi-window/configuration changes in the sample.
6. Work evaluates the preflight before the cold-boundary card. No generic acknowledgement releases subsequent phone actions.

Historical ADB prerequisite closure remains bounded; this plan does not revisit driver research or claim new direct device access. User-side sanitized terminal output and recording are the future evidence channel.

## 5. Secret-safe search configuration method

Runtime source reads BuildConfig.KAKAO_REST_API_KEY.trim().isNotBlank(); Gradle's property declaration alone cannot prove the compiled value.

Future CARD 0 must inspect the exact hash-verified APK's DEX locally, in memory:
- Resolve class descriptor Lcom/rainbowphone89/asra/BuildConfig; and its exact static String field KAKAO_REST_API_KEY.
- Decode that field's static-value string through DEX field/class/encoded-array/string references, not a global string search or a guessed generated file.
- Evaluate the decoded value with the same Kotlin whitespace/trim/nonblank semantics as the source; emit only SEARCH_PROVIDER_CONFIGURED=YES or NO and the artifact hash binding.
- Read all classes*.dex as needed. Missing/duplicate definitions, unsupported representation/initializer, decode ambiguity or unavailable inspection method => SEARCH_PROVIDER_CONFIGURED=UNKNOWN and BLOCKED_SEARCH_CONFIG_PREFLIGHT before the measured launch. Do not substitute a properties presence check, current generated BuildConfig, screenshot, REST request or another APK.
- No decoded key, length/prefix/suffix, DEX string table, BuildConfig dump, credential-bearing subprocess output or temporary decompiled file may be printed, logged, persisted, sent to Work or committed. An inspection tool may be used only if its output remains captured privately in memory and only the Boolean is released.
- Recheck APK hash after inspection; installed APK parity binds this Boolean to the sample.

This is a frozen future read-only algorithm, not an implemented/executed inspector. P2 actual SEARCH_PROVIDER_CONFIGURED=NOT COLLECTED. YES denotes nonblank configuration only, not credential validity, entitlement or successful provider access. No Search click or REST call is needed.

## 6. Cold G0 and bounded identity custody

After setup and recording, Android system Settings -> Apps -> ASRA -> Force stop once; retain recording. No ADB force-stop, synthetic lifecycle, reflection/reset, diagnostic button or provenance reset.

Reuse the established C3 conjunction immediately before measured G0: exact device/user; exact ASRA installed=true/stopped=true BEFORE; strict pidof NONE (exit1 and fully empty stdout/stderr); structurally valid activities dump with current-user ASRA record0/resumed-reference0; stopped=true AFTER; same user/device recheck. All commands read-only. Missing/ambiguous evidence stops, never fabricates NONE. notLaunched is auxiliary, not replacement evidence.

READY_FOR_G0 releases exactly one ordinary app-icon launch. Label this new observed generation G0. Acquire earliest safely observed process/unique original MainActivity anchors automatically before any Current Location action. Reuse ASRA-PROC-v1/ASRA-ACT-v1 parsing, labeled LF UTF-8 SHA256 serializations and process-Activity-process bracketing from the [original custody contract](PHASE_5_G6_D326_R2_R2_R1_P1_ORIGINAL_PROCESS_ACTIVITY_ONE_GATE_USER_EXECUTION_CONTRACT_RECONCILIATION.md):
- strict one PID; pidof/stat/pidof/stat; field22 positive start ticks parsed after the final closing parenthesis; no whole-line whitespace split, PID-only fallback or newest-anchor replacement;
- complete Activity structural guard, exact user0/MainActivity, repeated references deduplicated by exact identity; two distinct original records, recreation, finishing/exiting or inconsistent foreground state fail closed;
- earliest-generation/Activity acquisition max2s after first PID observation, no retry of unreadable generation; launch watch max30s/max120 polls/delay<=250ms. This is a launch/identity collection deadline, not the first-result window;
- initial shell observation/identity establishment only, nominal<=5s after anchors; no mandatory five-second map wait. Foreground/resumed, coherent shell, no crash/ANR/dialog are required;
- fresh brackets before button, at first-result cutoff, immediately before Home, and after retained return. Snapshot acquisition max2s; snapshot processing after the cutoff cannot credit later UI success. No second launch or phone interaction for custody.

Read-only running-custody allowlist: selected-device device check, am get-current-user, exact-package dumpsys package, exact-package pidof, dumpsys activity activities, and cat /proc/<strict validated one PID>/stat. APK path/pull/inspection are setup-only and finish before G0. No logcat/UI dump/other /proc scanning/root/run-as or diagnostic app interaction added.

Raw serial/PID/stat/starttime/Activity identity/task IDs/full dumps/hash preimages remain transient on the user's PC. Only device/process/Activity SHA256, counts, booleans, elapsed times and enums may persist. All future snapshots compare NEW G0 originals; historical hashes are never anchors. This is bounded observable custody, not continuous proof of private in-app object identity. Known loss/change/ambiguity cannot be erased by later equal hashes.

## 7. Single button and finite first-result window

After CARD 2's initial-screen/custody HOLD is evaluated, CARD 3 releases Current Location exactly once. Set T0 from the visible recorded tap. No other phone action from that tap until Work evaluates the result.

First-result evidence window ends at T0+30s, maximum, with no extension. Use continuous recording timestamps plus a local monotonic timer; delayed PC submission is acceptable, but success first visible after cutoff is outside this sample. If timing cannot be bounded, INCONCLUSIVE_CUSTODY. CARD 3 must already say NO TOUCH for all30s; CARD 4 confirms/reporting only and cannot start a new timer.

No second Current Location; Home/Back/Recents; Search/Waypoint/Options/Guidance/Voice/Fuel/G6/debug; map pan/zoom/control; notification shade/Quick Settings; rotation. Crash/ANR/broken duplicate presentation stops immediately. Otherwise preserve the entire original30s outcome, even if positive appears earlier. No wait-until-pass.

Existing location timeout is20s; cached local fixes may be valid within the source's120s age policy.30s is a physical evidence window, NOT a product SLA or guaranteed SDK readiness. A valid request-scoped recent device cache result is allowed; do not demand a newly acquired GPS satellite fix or invent location SLA. Old displayed coordinates from a prior action are not current action evidence.

## 8. Full first-map positive sub-gate

PASS_BUTTON_FIRST_BOOTSTRAP requires ALL within the same original window:
1. Exact P1 APK custody and clean G0/original Activity; initially no healthy map; exactly one Current Location tap.
2. No deliberate Home/return or other unauthorized interaction before first result; uninterrupted recording and adequate bounded identity evidence.
3. One visibly healthy Kakao map; no persistent broken/black canvas, visible stacked/duplicate surface, crash/ANR/system app-error dialog.
4. Request-owned valid device-local location appears, with accuracy/status/time if displayed; source excludes previous action's grafted result. Current control policy needs location age0..120000ms; unknown/stale freshness cannot satisfy full readiness.
5. Camera visibly moves/settles around expected actual current area/current-location marker without user map manipulation. A map already centered by coincidence without reliable recenter evidence is INCONCLUSIVE_RECENTER, not invented camera proof.
6. Final map/location status coherent, and controls match section9. Both callback orders accepted.
7. Work judges the combined visual report/recording/custody, not merely a READY status label.

Expected source status after full join: KAKAO 지도 준비됨 · DEVICE-LOCAL LOCATION 준비됨. Location-only may show DEVICE-LOCAL LOCATION 준비됨. Neither text proves rendered pixels or internal receipt/call counts. Hidden canonical lineage, exact view count/receipt/mapResume/provider counts remain source/test evidence; screen observation cannot certify them.

## 9. Per-control expectations — first result versus retained return

| Visible control | Full first result, same fresh idle action | After authorized retained Home/return, no new button |
|---|---|---|
| 회귀 테스트 길안내 · 강남역 | DISABLED always | DISABLED |
| 경유지 설정 테스트 | ENABLED; local idle draft authority only | DISABLED; prior action invalidated |
| 경로옵션 · 추천 | ENABLED; local priority draft authority only | DISABLED; prior action invalidated |
| 목적지 검색 | ENABLED iff SEARCH_PROVIDER_CONFIGURED=YES; DISABLED if NO | DISABLED; prior action invalidated |
| Voice / Fuel / G6 / search input | Outside regression verdict; gross corruption only | Same bounded exclusion |

Never press these controls in this sample. First-result all-four-gray is **not** the restored successful expectation; old D321/D324 C0 remains historical only. Guidance enablement or Search enablement with known NO is FAIL_CONTROL_AUTHORITY_ESCAPE. A required local control remaining disabled after otherwise proven fresh map/location/idle is FAIL_CONTROL_READINESS_INCOMPLETE, not full PASS. Unjudgable enabled/disabled state is INCONCLUSIVE_CONTROL_STATE.

Important narrow source finding: MainActivity.loseCurrentLocationAction clears receipt/search revision, invalidates the completed action and sets all four controls false; it runs before onPause/onResume. onResume does not revive a completed action. Therefore retained map health does NOT preserve the first action's button authority. Post-return disabled controls are coherent and expected; do not demand a second Current Location tap, silently reopen implementation, or misclassify this deliberate stale-authority denial. A retained historical location/status label is not a new grant.

## 10. Non-overlapping outcome classification and precedence

Immediate gross runtime/presentation failures take precedence. Known custody contamination makes product attribution inconclusive; separately retain any observed crash/canvas symptom without claiming source cause. At30s, apply first applicable class below; record secondary facts separately.

| Class | Exact condition and disposition |
|---|---|
| FAIL_CRASH_ANR | Crash/ANR/fatal system app error observed; stop immediately |
| FAIL_DUPLICATE_OR_CANVAS | Visible duplicate/stacked map or persistent broken/black attempted presentation, rather than acceptable initial empty shell; stop immediately |
| INCONCLUSIVE_CUSTODY | Identity/timing/recording lost, recreation or unauthorized action; stop, no product PASS/FAIL inference |
| INCONCLUSIVE_PREEXISTING_MAP | Healthy map present before the button; retain refresh observations only, primary first-map gate not proved; stop, no retry |
| PARTIAL_MAP_NO_LOCATION | Healthy map present but valid current-action location absent at cutoff, including a location error; stop |
| BLOCKED_LOCATION | No healthy map AND no valid location with explicit timeout/location error or equivalent bounded evidence; stop; no map-source defect inference |
| BLOCKED_FIRST_RESULT_UNRESOLVED | Neither map nor valid location, and no adequate location-error evidence; stop; do not manufacture a timeout |
| BLOCKED_MAP_INIT_OR_ENVIRONMENT | Valid current location but no healthy map at cutoff; stop; SDK/key/network/vendor/environment possible, source regression not established; no Home retry |
| INCONCLUSIVE_LOCATION_FRESHNESS | Map/location present but source age/validity/current-action freshness cannot be qualified; stop |
| INCONCLUSIVE_RECENTER | Map/location qualified but camera movement/settling cannot be judged reliably; stop |
| FAIL_RECENTER_OBSERVED | Map/location qualified but reliable evidence shows camera remains in wrong area or does not recenter; stop; root cause unassigned |
| FAIL_CONTROL_AUTHORITY_ESCAPE | After otherwise full ready result, enabled control contradicts frozen authority, especially Guidance; stop |
| FAIL_CONTROL_READINESS_INCOMPLETE | Otherwise full ready result, required Waypoint/Options/Search(YES) remains disabled; stop |
| INCONCLUSIVE_CONTROL_STATE | Otherwise full result but one required control state cannot be determined; stop |
| INCONCLUSIVE_STATUS | Visible status contradicts otherwise positive map/location or cannot be assessed; stop, no label-only PASS |
| PASS_BUTTON_FIRST_BOOTSTRAP | All section8 criteria and expected controls qualified by cutoff; positive first sub-gate only; HOLD before Home |

Partial map/no-location takes priority over BLOCKED_LOCATION when a healthy map is present. None of the blocked/inconclusive classes is an automatic implementation defect. After any terminal class, preserve the first outcome; no later success upgrades it. STOP means no further test actions. Work may issue a separate narrowly bounded cleanup card: system force-stop ASRA and end recording, preserving app data. Cleanup is not a retry or new cold sample.

## 11. No retry and retained-health check

Inside this sample: second button0, Home-first-map retry0, force-stop/relaunch retry0, extended wait0. A new sample requires separate explicit authorization after review; no favorable measurement backfills a contaminated/failed sample.

Only after Work has evaluated PASS_BUTTON_FIRST_BOOTSTRAP and a fresh original-anchor pre-Home bracket may CARD 5 release exactly:
Home once -> background approximately2s -> ordinary ASRA icon once -> observe up to10s -> HOLD.
No new Current Location, Search, guidance or map manipulation.

Require same original process/Activity, one healthy retained map, no visible duplicate/permanent black canvas/crash/ANR, coherent status and section9 post-return authority. Read-only bracket and recording corroborate custody; no new anchors. No internal retained mapResume count claimed from screen.

| Retained result | Meaning |
|---|---|
| PASS_RETAINED_HEALTH_BOUNDED | Same originals established; retained map healthy; expected denied controls; one pair only |
| INCONCLUSIVE_RETAINED_CUSTODY | Process/Activity recreated, unavailable or ambiguous; first-map positive remains separate, full regression PASS NO |
| BLOCKED_RETAINED_MAP | No healthy retained map within10s without a specific crash/corrupted presentation; retain first result, full PASS NO |
| FAIL_RETAINED_CANVAS_OR_CRASH | Reliable duplicate/broken canvas/crash/ANR; full PASS NO; preserve first-map positive separately |
| FAIL_RETAINED_CONTROL_AUTHORITY_ESCAPE | A completed old action appears to regain an unauthorized enabled control; full PASS NO |
| INCONCLUSIVE_RETAINED_UI | Required retained state cannot be judged; full PASS NO |

Final PASS_R3_PHYSICAL_REGRESSION_BOUNDED requires exact APK, clean G0, one button, PASS_BUTTON_FIRST_BOOTSTRAP, expected first controls, no crash/duplicate and exactly one PASS_RETAINED_HEALTH_BOUNDED with adequate custody. First-map PASS with inconclusive/blocked/failed retained check is FIRST_MAP_PASS_ONLY / FULL_PHYSICAL_PASS_NO. No retroactive erasure of qualified first-map evidence merely because the later lifecycle check is inconclusive. No Phase advancement/production activation follows automatically.

## 12. Plain-Korean staged execution cards and HOLD points

These are future templates, not live phone instructions. Work releases each separately, naming its action and prerequisites. Generic 진행하세요/네 cannot authorize a later card.

| Card | Future user-facing instruction | Evidence/HOLD |
|---|---|---|
| CARD 0 | PC에서 새 APK·설치본·서명·검색 설정을 확인합니다. 설치와 권한 설정은 이 단계에서만 안내합니다. 아직 앱을 실행하지 마세요. | Hash/signature/config Boolean/installed parity/device/user/permission; Work evaluates before CARD1 |
| CARD 1 | 녹화를 먼저 시작한 뒤 시스템 설정에서 ASRA를 강제 종료하세요. 앱은 아직 실행하지 마세요. | Recording/cold PRE-G0 conjunction; HOLD. No launch until CARD2 release |
| CARD 2 | READY_FOR_G0 뒤 ASRA 아이콘을 한 번 누르세요. 초기 화면만 보고 손대지 마세요. 지도가 없어도 정상입니다. | New original anchors, coherent foreground screen; HOLD before button. No Home |
| CARD 3 | 현재 위치 확인을 딱 한 번 누르세요. 누른 순간부터30초 동안 다른 곳을 누르지 마세요. | Tap timestamp/count1; irrevocable original30s timer; immediate no-touch HOLD |
| CARD 4 | 30초가 끝날 때까지 그대로 두세요. 이후 PC에서 지도·위치·화면 이동·버튼 상태만 알려주세요. 휴대폰은 계속 손대지 마세요. | Cutoff visuals/ordering/recenter/controls/original custody; Work classifies; HOLD before any Home |
| CARD 5 | 첫 지도 성공을 확인했습니다. 홈 한 번, 약2초 뒤 ASRA 아이콘 한 번,10초 이내 관찰 후 멈추세요. 현재 위치는 다시 누르지 마세요. | Only after positive first sub-gate; one retained pair; final original bracket and HOLD |

Mandatory holds: after APK/install/setup preflight; after recording/cold preflight; after cold launch before button; immediately after the one press through result evaluation; before any Home; after retained return. PC reporting does not authorize phone interaction. The button card already includes the entire no-touch window, so a delayed CARD4 message never extends timing.

If recording/controls cannot be reviewed without scrolling, panning, touching overlays or leaving the app during the measured window, mark that evidence UNKNOWN; no extra phone action is implied. Screenshots may be extracted from the existing continuous recording afterward, not by opening phone UI mid-sample.

No multi-action card dump to the user. Preparation/install/permission details are split as needed within CARD0; each new phone action is named before execution. On terminal result Work classifies first, then issues cleanup only; no further test stage.

## 13. Minimal report and privacy

Persist exact source/APK identity and sanitized preflight; NEW G0 process/Activity hash pair and comparison outcomes; recording/tap/cutoff/Home/return relative times; tap1/pair1 or0; map initial/result/retained states; LOCATION_PRESENT, accuracy/status/freshness qualification; MAP_FIRST/LOCATION_FIRST/UNKNOWN; RECENTER_OBSERVED/UNKNOWN/NO; four control states and configuration Boolean; any unauthorized action/dialog/recreation; distinct first-map/retained/final verdicts and cleanup user report.

Exact WGS84 coordinates need not be transcribed into GitHub. Keep location/notifications private; summarize expected current area without publishing address/trace. Derived stills/video review should minimize/redact private content while preserving map/recenter/control evidence. Raw screen recording stays private unless separately shared. Do not commit APK/idsig/keystore/secrets/whole device dumps/secret-bearing binary extracts.

User reports, reviewed recordings and platform hash custody are labeled separately. Unreceived video is not reviewed evidence. UI cannot certify internal receipt counts, exact object identity, canonical lock ordering, provider invocation count or full guidance authority.

## 14. P2 execution counts, publication and unchanged gates

Actual P2 APK install0; ADB0; device query0; phone action0; app launch0; force-stop0; Current Location0; Home/Back/Recents0; recording0; AWS0; real provider0; real vendor0; build0; tests0; CI trigger/rerun0 requested; source/test/config/workflow/Gradle/Manifest changes0. Reading repository metadata/source is not runtime execution.

Publish exactly this new document plus additive prefixes only to ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md: docs4, one [skip ci] non-force fast-forward commit, sole parent starting main. Recheck main immediately before publication and STOP if changed; remote parent/tree/docs4/full-content readback after publication. Historical title/suffix bytes preserved. Final commit/tree belong in the external completion report, not an invented self-referential SHA here. CI trigger0 expected, no build/test/CI needed.

Fuel OFF; planning_dispatch=false; cadence UNKNOWN; synthetic UNAPPROVED; active reinit NOT AUTHORIZED; G6-ACTIVE/G6-EXEC OPEN. Runtime model migration remains DOCUMENTED ONLY/NOT ACTIVE. Physical product regression PASS NO; Physical Group3 PASS NO; production activation NO. P2 authorizes none of the future device steps.

## 15. Exactly one NEXT EXACT TASK — NOT STARTED

**D326-R3-P3 — GPT-6.1 Sol / High — LIVE PHYSICAL ANDROID CURRENT-LOCATION BUTTON-FIRST REGRESSION EXECUTION ONLY.**

NEW Work task, not continuation into execution from P2. Exact P1 APK SHA256 7286FD6D821FCCADE36FA35B55F7B705879DFAC4D626AE8D191BDE8CF4453666; same-signer update; clean cold G0/original custody; Current Location exactly once; no Home/return before first-map outcome; original30s finite window; map+location+recenter; first-result per-control readiness; one post-success Home/return retained-health check with expected stale-action denial; fail-closed single-sample evidence.

PHYSICAL EXECUTION ONLY. NO SOURCE / NO TEST / NO BUILD / NO AWS. No P3 execution starts here. STOP.
