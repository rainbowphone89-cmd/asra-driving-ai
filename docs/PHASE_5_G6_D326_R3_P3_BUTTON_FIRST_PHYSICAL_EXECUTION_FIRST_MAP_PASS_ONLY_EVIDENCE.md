# D326-R3-P3 — Button-first physical execution: FIRST_MAP_PASS_ONLY

Recorded closeout 2026-10-08 KST. D326-R3-P3-R1 — GPT-6.1 Sol / Medium — DOCS-ONLY CLOSEOUT of the completed single P3 sample.

**D326-R3-P3 = CLOSED FIRST_MAP_PASS_ONLY. PASS_BUTTON_FIRST_BOOTSTRAP = PASS. RETAINED_UI_HEALTH_OBSERVED_POSITIVE = YES. INCONCLUSIVE_RETAINED_CUSTODY = YES. PASS_RETAINED_HEALTH_BOUNDED = NO. FULL_PHYSICAL_PASS = NO. PASS_R3_PHYSICAL_REGRESSION_BOUNDED = NO. Physical product regression PASS = NO. Physical Group3 PASS = NO. Production activation = NO.**

## 1. Authority and evidence boundary

Starting remote main: 5129b1a6589f45009b1c4b03983aa22d76df584a.
Starting tree: 8f1025fceb3b68ac6867c00f31fa94092b16ce6c.
Both matched at the docs-closeout starting gate.

Mandatory master development plan, phase/model plan, current handoff, test status, [P1 APK provenance](PHASE_5_G6_D326_R3_P1_FINAL_MAIN_LOCAL_KEY_ANDROID_APK_PROVENANCE_REFRESH.md), [P2 frozen physical evidence gate](PHASE_5_G6_D326_R3_P2_CURRENT_LOCATION_BUTTON_FIRST_PHYSICAL_REGRESSION_EVIDENCE_GATE_DESIGN.md), and the completed P3 report/actual returned PowerShell output in this same Work session were read. The latest relevant prefixes govern; historical entries remain historical. No implementation audit or unrelated historical review was restarted.

The evidence channels are distinct:
- PC custody evidence: sanitized output of user-executed Windows PowerShell/ADB observers, reviewed in Work.
- Physical UI/action/timing evidence: the user's visual reports during the measured sample, including corrections and completion reports.
- Actual recording: the user confirmed continuous recording and later original-file preservation. RECORDING_REVIEWED_BY_WORK = NO. Work did not independently reconstruct video timestamps, inspect recorded frames, or verify camera movement from video.

User-reported T0/cutoff and location time below are supplied physical/recording-observation evidence, not independently reconstructed Work timestamps. No additional physical command, phone action, video review, or later device state was used to fill a field. C:\ASRA remains the Windows project authority; D:\ASRA is retired/stale.

## 2. Exact P1 artifact and preflight

| Field | P3 evidence |
|---|---|
| Build HEAD, retained from P1 provenance | 07f798395c07b534066c15ed64e11c925779fa50 |
| Canonical APK | C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk |
| APK SHA256 | 7286FD6D821FCCADE36FA35B55F7B705879DFAC4D626AE8D191BDE8CF4453666 |
| APK bytes | 71803142 |
| Package | com.rainbowphone89.asra |
| versionName / versionCode | 0.5.21 / 50 |
| Signer certificate SHA256 | F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239 |
| Same-signer update | SUCCESS; INSTALL_EXIT_CODE=0 |
| Installed APK byte parity | SUCCESS; installed bytes71803142 and SHA256 equal to exact P1 APK |
| SEARCH_PROVIDER_CONFIGURED | YES; exact-APK secret-safe inspection returned CARD0_SEARCH_CONFIG=PASS |
| Fine/precise permission | User confirmed while-using-app permission and precise location ON before the measured force-stop |
| Phone location / Internet | ON / available, by user report |
| CARD0 setup verdict | PASS |

Local signer/package/version verification and the previously installed same-signer application's eligibility were established before update. After the one authorized update, the exact installed base APK was read and its bytes/hash matched P1. Filename/version alone was not used as artifact identity. No uninstall, app-data clear, replacement signer, downgrade, new APK, or CI artifact substitution occurred. Search configuration YES is nonblank compiled configuration only, not a provider credential-validity or entitlement claim; no credential value was disclosed.

## 3. Recording, final cold boundary and new G0

Screen recording was running before the final system Settings force-stop. The user confirmed force-stop completed, Internet available and ASRA not launched. The final CARD1_CRLF_R1 observer qualified the C3 conjunction: expected one physical device/user0, installed=true and stopped=true before, strict pidof NONE, valid Activity structural guard with ASRA records0/resumed references0, installed=true/stopped=true after, same user/device. CARD1_COLD_BOUNDARY = PASS.

An earlier read-only cold observer stopped at ACTIVITY_HEADER_UNRESOLVED; the external observer's Windows newline normalization was corrected before G0. The corrected same-boundary check passed without another app launch or measured sample. Earlier inspection/observer diagnostic stops did not authorize phone retries or an ASRA source repair.

After READY_FOR_G0, the user performed one ordinary ASRA-icon cold launch. G0_ORIGINAL_CUSTODY_V1 returned:

| Sanitized G0 field | Value |
|---|---|
| DEVICE_SERIAL_SHA256 | 8f1553cd479fa55c0a8be6b776dee77ea88e70942f558671c7886dda46c21eb6 |
| DEVICE_COUNT / CURRENT_USER | 1 / 0 |
| G0_PROCESS_COUNT | 1 |
| G0_PROCESS_GENERATION_SHA256 | e1f92659acb4f6d4c984ffd1cb087f9a09241a071d57b41f656ec70ca6fa9b6b |
| G0_ORIGINAL_ACTIVITY_UNIQUE_COUNT | 1 |
| G0_ORIGINAL_ACTIVITY_SHA256 | 36fb50cf9dce9670505d31e5bffa788dd2c3db79770b86cc71b93ae36d2ff745 |
| G0_INITIAL_ACQUISITION_MS | 980 |
| G0_PROCESS_SAME / G0_ACTIVITY_SAME | YES / YES |
| G0_FOREGROUND_RESUMED / G0_ANCHORS_LOCKED | YES / YES |
| G0 result | G0_ORIGINAL_CUSTODY_READY |

These are this sample's new original anchors, not historical anchors or replacements. Acquisition approximately980ms was inside the frozen earliest-acquisition max2s bound. The user reported initial healthy map ABSENT and no crash/ANR/popup. Initial map absence was expected/allowed by P2, not a failure. No preexisting-map retry was performed.

## 4. One Current Location action and finite first-result window

Work evaluated CARD2 before releasing the button. CARD3_ORIGINAL_WINDOW_V1 verified PRE_BUTTON_PROCESS_SAME=YES, PRE_BUTTON_ACTIVITY_SAME=YES and PRE_BUTTON_FOREGROUND_RESUMED=YES against the G0 originals before its READY_FOR_CURRENT_LOCATION cue.

| Action/timing field | Supplied evidence |
|---|---|
| Current Location tap count | 1 |
| Relation to preparation cue | User reported one tap immediately after READY_FOR_CURRENT_LOCATION |
| User-reported visible T0 | 08:37:58 |
| Original T0+30s cutoff | 08:38:28, from supplied timing report |
| Continuous recording / no other first-window phone action | YES, user confirmed |
| Second Current Location / Home before first result | 0 / 0 |
| Back / Recents / map manipulation / Search / Waypoint / Route Option / Guidance action | No reported actions; no control pressed |
| Window extension / additional sample | 0 / 0 |

The physical T0 is the supplied visible tap, not the PC cue. The PC observer explicitly emitted PC_CUE_IS_NOT_PHYSICAL_T0=YES and T0_SOURCE=RECORDING_VISIBLE_TAP. Its cue-based monotonic boundary evidence was CUT_CUSTODY_BEGIN_FROM_PC_CUE_MS=30012 and CUT_CUSTODY_END_FROM_PC_CUE_MS=31636, with CUT_PROCESS_SAME=YES, CUT_ACTIVITY_SAME=YES, CUT_FOREGROUND_RESUMED=YES, DEVICE_UNCHANGED=YES and CURRENT_USER=0. RESULT=FIRST_WINDOW_CUSTODY_COLLECTED is custody evidence, not an automatic product verdict. Physical timing and UI qualification were evaluated separately from the user's supplied original-window reports. Later PC reporting did not extend the window or credit later success.

## 5. First-result UI, location, recenter and controls

| First-result field | Evidence / authority |
|---|---|
| INITIAL_HEALTHY_MAP | ABSENT, user visual report before button |
| FIRST_RESULT_HEALTHY_MAP | PRESENT, user visual report within the original window |
| DEVICE_LOCAL_LOCATION / LOCATION_PRESENT | PRESENT / YES, user report |
| ACCURACY_PRESENT | YES; displayed approximately plus/minus100m, user report |
| Displayed location time | 08:37:58, user report |
| LOCATION_FRESH | YES bounded by supplied report: approximately30s at 08:38:28, within P2's frozen 0..120s source policy |
| ASYNC_COMPLETION_ORDER | UNKNOWN; neither MAP_FIRST nor LOCATION_FIRST was established |
| RECENTER_OBSERVED | YES, user observed automatic map movement during the measured sample without manual map movement |
| Crash / ANR / system-error dialog | None reported |
| First-result ready state | Coherent, user-reported wording below |

User-observed/reported wording: **KAKAO 지도 준비됨 · DEVICE-LOCATION 준비됨**.
Source-expected literal recorded by P2: **KAKAO 지도 준비됨 · DEVICE-LOCAL LOCATION 준비됨**.
These wordings are retained separately; the physical report is not silently converted into an exact source-text observation. WGS84 coordinates were reported as displayed but their values are not published.

| Control | P2 expectation with SEARCH_PROVIDER_CONFIGURED=YES | Corrected first-result user observation |
|---|---|---|
| 회귀 테스트 길안내 · 강남역 / Guidance | DISABLED | DISABLED |
| 목적지 검색 / Search | ENABLED | ENABLED |
| 경유지 설정 테스트 / Waypoint | ENABLED | ENABLED |
| 경로옵션 · 추천 / Route Option | ENABLED | ENABLED |

The initial bulk response included Guidance in an all-enabled description; the user explicitly corrected it to Guidance DISABLED before the first-sub-gate verdict. This was a correction of the same observation, not a new action/sample. The corrected observation is authoritative. No FAIL_CONTROL_AUTHORITY_ESCAPE or FAIL_CONTROL_READINESS_INCOMPLETE was observed in this sub-gate. No readiness control was pressed to test or clarify its state.

**PASS_BUTTON_FIRST_BOOTSTRAP = PASS.** This is bounded physical evidence for cold ordinary launch -> initially no healthy map -> Current Location exactly1 -> first healthy map without deliberate Home/return -> qualified device-local location -> user-observed automatic recenter -> expected per-control readiness. The combined visual/function report and PC custody support the verdict, not ready text alone. Video review was not performed. This does not prove private object identity, hidden canonical receipt/view/provider/mapResume counts, a new satellite fix, full route guidance, broader source implementation PASS, or production readiness.

## 6. Authorized retained pair: positive UI, incomplete custody

Only after Work explicitly judged first-map PASS and a fresh pre-Home bracket succeeded was the single retained pair released. CARD5_RETAINED_ORIGINAL_V1 returned PRE_HOME_PROCESS_SAME=YES, PRE_HOME_ACTIVITY_SAME=YES and PRE_HOME_FOREGROUND_RESUMED=YES against the same G0 hashes before READY_FOR_HOME_RETURN.

User-reported authorized action: Home exactly1 -> background approximately2s -> ASRA icon return exactly1 -> observation within10s. No second Current Location or other readiness-control tap.

| Retained UI observation | User report |
|---|---|
| Healthy retained map | PRESENT / normal within10s |
| Duplicate/stacked map | NO |
| Black/broken canvas | NO |
| Crash / ANR / system-error dialog | NO / NO / NO |
| Guidance / Search / Waypoint / Route Option | DISABLED / DISABLED / DISABLED / DISABLED |
| UI fact classification | RETAINED_UI_HEALTH_OBSERVED_POSITIVE = YES |

All four gray/disabled controls match P2's expected completed-action invalidation at genuine pause/resume; retained map display does not revive the old action's authority.

The actual PC observer terminated with:
- RESULT=INCONCLUSIVE_RETAINED_CUSTODY
- CHECK_STAGE=ONE_HOME_RETURN_WATCH
- REASON=COMMAND_TIMEOUT
- HOME_RETURN_RELEASED=True
- FIRST_MAP_POSITIVE_PRESERVED=YES
- HOLD_NO_PHONE_ACTION=YES
- NO_SECOND_HOME_RETURN_LOCATION_OR_RELAUNCH=YES

No completed post-return original process/Activity bracket was returned. Exact retained continuity therefore was not qualified within the bounded collection window. The supplied output does not identify the exact timed-out subcommand or its latency. It does not prove a process change, Activity recreation, app failure or map failure. No source repair or timeout-root-cause conclusion is authorized by this closeout.

**Retained verdict = INCONCLUSIVE_RETAINED_CUSTODY. PASS_RETAINED_HEALTH_BOUNDED = NO.** Positive retained UI observation is preserved as a separate fact; it cannot replace missing identity evidence or upgrade the retained sub-gate. No later equal hashes, new process, cleanup state, retry or new sample were used to backfill continuity.

## 7. Final verdict, cleanup and sample closure

P2 required both PASS_BUTTON_FIRST_BOOTSTRAP and PASS_RETAINED_HEALTH_BOUNDED for PASS_R3_PHYSICAL_REGRESSION_BOUNDED. The first exists; the second does not.

| Final gate | Recorded status |
|---|---|
| D326-R3-P3 | CLOSED FIRST_MAP_PASS_ONLY |
| PASS_BUTTON_FIRST_BOOTSTRAP | PASS |
| RETAINED_UI_HEALTH_OBSERVED_POSITIVE | YES |
| INCONCLUSIVE_RETAINED_CUSTODY | YES |
| PASS_RETAINED_HEALTH_BOUNDED | NO |
| FULL_PHYSICAL_PASS / PASS_R3_PHYSICAL_REGRESSION_BOUNDED | NO / NO |
| Physical product regression PASS / Physical Group3 PASS | NO / NO |
| Production activation | NO |

The qualified first-map PASS is not downgraded because the later retained proof is inconclusive. Full physical PASS is not granted from UI alone.

After terminal classification, Work released a separate cleanup-only action. User reported ASRA system force-stop COMPLETED, screen recording STOPPED, original recording RETAINED / PRESERVED. RECORDING_REVIEWED_BY_WORK=NO. Cleanup is not another sample or retained-continuity evidence. No retry/new sample occurred. The P3 sample is CLOSED.

## 8. Closeout scope and unchanged gates

P3 physical history included the authorized same-signer install1, measured cold icon launch1, Current Location1 and post-success retained Home1/icon return1; those facts are not erased by the zero-action scope of this later closeout. P3 source/test/config/workflow/Gradle/Manifest changes0; build0; CI trigger/rerun0 requested; AWS0. Provider/vendor invocation counts were not measured and are not invented as zero.

Actual P3-R1 docs-closeout: ADB0; phone/device actions0; install0; app launch0; force-stop0; Current Location0; Home/Back/Recents0; new recording/video review0; new sample/retry0; source/test/config/workflow/Gradle/Manifest changes0; tests0; build0; CI trigger/rerun0 requested; AWS0. No observer/source repair or fresh runtime evidence collection. Exactly docs4 are authorized for publication.

Fuel OFF; planning_dispatch=false; cadence UNKNOWN; synthetic UNAPPROVED; active reinit NOT AUTHORIZED; G6-ACTIVE/G6-EXEC OPEN. Runtime model migration remains DOCUMENTED ONLY / NOT ACTIVE. Physical product regression PASS NO; Physical Group3 PASS NO; production activation NO.

## 9. Publication custody

This new evidence document and additive current prefixes only in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md are the complete docs4 change set. Existing titles, P2 PLAN READY checkpoint and all historical suffix content are preserved without deletion/rewrite. No APK, observer script, recording, secret, raw serial/PID/stat/Activity token/task ID/hash preimage or exact coordinates are committed.

Exactly one docs-only commit message: docs: record D326-R3 first-map physical pass evidence [skip ci].
Sole parent must equal starting main 5129b1a6589f45009b1c4b03983aa22d76df584a. Recheck remote main before publication; STOP if changed. Non-force fast-forward only. After publication verify parent/tree, exact docs4, deletion0, full content readback and historical preservation. CI is neither expected nor required; no CI is requested. Final commit/tree and remote identities are reported externally after publication, not invented inside this self-referential document.

## 10. Exactly one NEXT EXACT TASK — NOT STARTED

**D326-R3-P4 — GPT-6.1 Sol / High — POST-P3 FIRST_MAP_PASS_ONLY / RETAINED-CUSTODY COMMAND_TIMEOUT RECONCILIATION / FRESH REPLACEMENT SAMPLE EVIDENCE DESIGN ONLY.**

Preserve the qualified button-first physical PASS; analyze the ONE_HOME_RETURN_WATCH timeout boundary; determine safe custody collection for a new sample; reuse the exact installed P1 APK only if byte/signer custody still matches. NO REBUILD UNLESS PROVEN NECESSARY. NO SOURCE REPAIR WITHOUT EVIDENCE. NO DEVICE EXECUTION.

This MUST be a NEW Work task. It is not started inside this docs closeout. No replacement sample, observer repair, source repair, rebuild or device action is released here. STOP.
