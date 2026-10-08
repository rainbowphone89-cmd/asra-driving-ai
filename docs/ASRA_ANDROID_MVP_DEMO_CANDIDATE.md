# ASRA Android MVP Demo Candidate

Date: 2026-10-08 KST. Bounded MVP smoke closed after the user map confirmation at 21:22 KST.

**`ANDROID_MVP_DEMO_CANDIDATE_READY=YES` — READY.** The user confirmed the actual Kakao map around the current position before the voice destination request, then real candidate → explicit 네 → 영주역 guidance without crash or hanging. The supplied bounded MVP READY rule is satisfied.

## Implementation

- Original MVP: `04fe080d1468ecb617f60bf287a283abe11ba084`, tree `ab402180fe5eb7afc27daff8f0feb31f4da52281`.
- Microphone repair: `649b306f1a7fb7d0d0730739989ae30d5ba96b1e`, tree `a63a9cfd0482c47b231ede3de477db743d2e8d0f`.
- Request missing microphone permission within the existing Current Location permission-pending action before map/location readiness. Completed-action lifecycle invalidation remains unchanged; `SDK_INITIALIZED_TRUE_WRITERS=0`.
- Modified production file: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt`.
- Modified tests: `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/CurrentLocationMapBootstrapIntegrationTest.kt` and `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt`.
- The Group1 change explicitly supplies the microphone permission in a mock fixture; canonical refusal assertions remain intact.

## Validation and CI

- Windows focused: 89 tests, 0 failures/errors/skips; 20 MVP tests.
- Windows full unit: 1,461 tests, 0 failures/errors/skips; 20 MVP tests.
- Windows `assembleDebug`: PASS. Validated source hashes matched before and after; root tracked source unchanged.
- Exact repair CI: [run 37772244087](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37772244087), job `113294394472`.
- CI model contracts: 479 PASS; Android unit contracts PASS; debug APK build PASS.
- Artifact upload: `BLOCKED_GITHUB_STORAGE_QUOTA`. The run is overall failure because upload failed; it is not an all-green CI run. The authorized local signed APK path was used; no quota retry or workflow change.

## Local signed artifact and installation

- Existing local builder: `scripts/build-android-kakao-debug.ps1`; existing signing identity retained.
- Path: `C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk`.
- Bytes: `71803142`.
- SHA256: `FD5A5ECBF25B5110C1FB8D172208D761626CF796352C0FEBBB7253FB913F6762`.
- Package: `com.rainbowphone89.asra`; version `0.5.21`, code `50`.
- Certificate SHA256: `F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239`.
- Signature verification and signer lineage match PASS. Uploaded APK bytes/hash independently match the build output. Model interpreter configured in the signed build.
- Existing previous APK preserved by the helper. Same-device/user-0 update using `adb install -r`: `Success`, `INSTALL_RESULT=PASS`; no uninstall or data clear.
- Before normal launch, force-stop and `pm revoke --user 0 ... RECORD_AUDIO` returned success: `MIC_PERMISSION_FIRST_USE_RESET=PASS`.

## Bounded physical MVP smoke

| Field | Result | Evidence |
| --- | --- | --- |
| CURRENT_LOCATION_MAP | PASS | User separately answered YES: actual Kakao map visible before 영주역 가줘. |
| CURRENT_LOCATION_RECENTER | PASS | User confirms that map was around the current position; bounded visual smoke, without coordinate telemetry. |
| VOICE_DESTINATION_INTERPRETATION | PASS | User confirms 영주역 voice request through candidate to guidance. |
| INTERPRETER_SOURCE | UNKNOWN | Destination interpretation source was not visible in the final screenshot. |
| REAL_CANDIDATE | PASS | User confirms the real candidate step. |
| PROPOSED_CANDIDATE | 영주역 | User confirmation and final route destination. |
| CONFIRMATION_REQUIRED | PASS | User confirms candidate then explicit 네. |
| CONFIRMATION_ACCEPTED | PASS | Screenshot: 목적지 영주역, 확인 네, confirmation=ACCEPTED. |
| GUIDANCE_STARTED | PASS | Actual guidance UI, 출발 0m; 영주역 3.8 km / 약 11분; 길안내 종료 control. User confirms flow completed. |
| GUIDANCE_DESTINATION | 영주역 | Screenshot. |
| CRASH_ANR | NO | User reports uninterrupted completion without hanging. |

Evidence: install/reset transcript and `image(20261008-115653).png` in the Work conversation; user voice/guidance clarification at 2026-10-08 21:00 KST and explicit current-map clarification at 21:22 KST. The permission window shown at Current Location was described by the user as a location-permission window with an allow-while-using choice. No microphone dialog appeared at the voice button. Its exact permission-group UI label is not independently established. Do not claim an observed microphone-labeled dialog or assume the previous microphone grant survived the successful revoke. This UI-label uncertainty is distinct from the successful functional voice/guidance flow.

## Scope and closeout

Historical P3/P4/P5 records remain preserved. Retained-custody qualification is deferred. This bounded MVP smoke does not classify the deferred full physical regression gate. `PRODUCTION_ACTIVATION=NO`; `V1_COMPLETE=NO`.

This record and additive current prefixes in `ASRA_CURRENT_HANDOFF.md` and `ASRA_TEST_STATUS.md` close the bounded MVP task. STOP. No Fuel/toilet/iOS/general-AI/P5/Phase8 expansion is included. No further build or smoke is needed for this documentation closeout.
