# D326-R3-P1 - Final-main local-key Android APK provenance refresh

Recorded 2026-10-05 KST. GPT-6.1 Sol / Medium.

**Build/artifact provenance PASS bounded. Physical product regression PASS remains NO. Publication custody is verified separately after the docs-only commit.**

## Evidence authority and Windows source custody

The user executed the staged PowerShell commands on Windows and returned their terminal output. Work inspected those outputs and the uploaded artifacts; Work did not simulate a Windows build.

- Authoritative local root: C:\ASRA. D:\ASRA is retired/stale and was not touched.
- Origin: https://github.com/rainbowphone89-cmd/asra-driving-ai.git
- Initial local HEAD: d1563d6bcfd5410b206d1c0c08572875a690d61c; clean worktree.
- Remote starting main/build HEAD: 07f798395c07b534066c15ed64e11c925779fa50
- Remote/build tree: b6ee3f9965acde828f71f2728b6fe6f81e758e9d
- Separate git merge --ff-only --no-edit completed on main. No reset, rebase, automatic stash, force checkout or unknown-work deletion.
- Repair 0ed860735ab332235dd120ff9017b5c5422538a1 is an ancestor of build HEAD. Every changed path in the intervening commit history is under docs/.
- MainActivity.kt HEAD and normalized worktree blob: 2e1b9c9da21590cc5d204d3d675fecd5d5b82c94
- LegacySdkLineageHolder.kt HEAD and normalized worktree blob: 15d5cacb5c754dec574c30fddfcff14df7c4c1e2
- Existing builder HEAD/worktree blob: ccb7c92ba99c7117dac0093ee117bcbd1693665c
- App Gradle HEAD/worktree blob: 01e5ded3ea205676bb930b909f5843c630969e34
- Independent audit D326-R3-I2-R1-R2 A / PASS bounded remains authoritative; no implementation/audit/test/CI rerun occurred in P1.

## Existing secret-safe Windows build

Command from C:\ASRA: & .\scripts\build-android-kakao-debug.ps1

The existing builder was unchanged. Its missing/empty Native App Key guards were inspected; the user's presence-only check returned True, and the guarded build completed. No credential values, user Gradle properties content, keystore bytes/passwords or secret-bearing BuildConfig were requested or published.

Native-key presence does not prove key validity, vendor registration/entitlement, network health or SDK initialization. MODEL_INTERPRETER_CONFIGURED=True establishes configuration presence only.

- Build start UTC: 2026-10-04T17:20:26.1568722Z
- Build end UTC: 2026-10-04T17:22:25.5551951Z
- BUILD SUCCESSFUL in 1m 48s; 39 actionable tasks: 4 executed, 35 up-to-date; configuration cache reused.
- BUILD PASS and SIGNATURE PASS observed. Kotlin warnings retained; no builder/source repair or rebuild.
- Package com.rainbowphone89.asra; versionName 0.5.21; versionCode 50; compileSdk/targetSdk 36; KNSDK UI 1.12.8-hotfix02.

## Fresh APK custody and binary inspection

- Canonical path: C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk
- Bytes: 71803142
- SHA256: 7286FD6D821FCCADE36FA35B55F7B705879DFAC4D626AE8D191BDE8CF4453666
- Creation UTC: 2026-10-04T17:22:20.4564790Z
- Last-write UTC: 2026-10-04T17:22:23.0149368Z
- Uploaded ASRA-kakao-debug-v0.5.21(2).apk independently matches Windows size/hash. ZIP integrity PASS: 4631 entries, CRC failure none.
- Installed Windows Android build-tools 37.0.0 apksigner verify --verbose --print-certs: exit0, one signer.
- Signer certificate SHA256: F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239
- Exact case-insensitive expected historical signer match YES; established v0.5.19 -> v0.5.20 -> v0.5.21 certificate continuity preserved. No replacement keystore or signing workaround.
- Observed schemes: v2=true, v3=true; v1/v3.1/v3.2/v4/SourceStamp=false.
- Installed aapt dump badging confirms package/version exactly; minSdk26, targetSdk36, compileSdk36, platformBuildVersionCode36/name16.
- Stage 4 initially stopped because Work's inspection regex expected the older Signer #1 label. The actual tool already returned exit0 and the correct V3.0 Signer certificate. Stage 4R corrected only the inspection-command parser and completed the remaining checks; builder and APK were unchanged.

Historical D325 APK SHA256 10F7B6068AAF65AAD392144B769513EF93DDE31129DA23B5C2A456643412A27A was recorded before replacement and is not this artifact. No old or CI APK substitution. VersionName alone was not used as source identity.

## idsig custody

- Canonical path: C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk.idsig
- Classification: FRESH; bytes574851.
- Last-write UTC: 2026-10-04T17:22:23.2008948Z, within this build and after the APK.
- SHA256: 1DD68B63FEF56B6EDC2D5C8CE074E02CA241BE586BB4399CF8BD47EA90638147
- Uploaded ASRA-kakao-debug-v0.5.21.apk(2).idsig independently matches Windows size/hash.
- Historical companion SHA256 9C1BA2E6FE9F6B4BF8C9956323EAA6382EB56149AF934FD474AB75D9C73BDAEC differs; no companion was manufactured.
- FRESH is build-process/time/hash companion custody, not independent cryptographic v4 association proof. apksigner reported v4=false.

## Post-build custody and scope

After artifact inspection, local HEAD remained 07f798395c07b534066c15ed64e11c925779fa50, tree b6ee3f9965acde828f71f2728b6fe6f81e758e9d; complete porcelain status was clean. Build/inspection tracked repository mutation0.

ADB0, install0, device/phone actions0, app launch0, force-stop0, Current Location press0, Home/Back/Recents0, AWS0, real provider/vendor execution0. No new tests or CI were executed. Physical product regression PASS NO; Physical Group3 PASS NO; production activation NO. Fuel OFF; planning_dispatch=false; cadence UNKNOWN; synthetic UNAPPROVED; active reinit NOT AUTHORIZED; G6-ACTIVE/G6-EXEC OPEN.

Publication scope: this new provenance plus additive prefixes to ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md, exactly docs4. One non-force fast-forward commit with [skip ci], sole parent equal to build HEAD; recheck remote main before push and STOP if moved. Final commit/tree/readback are reported after publication. APK/idsig/secrets are excluded. The APK stays bound to the pre-docs build HEAD, not the later docs commit.

## Exactly one NEXT EXACT TASK - NOT STARTED

D326-R3-P2 - GPT-6.1 Sol / High - POST-R3 FINAL-MAIN PHYSICAL ANDROID CURRENT-LOCATION MAP BOOTSTRAP REGRESSION EVIDENCE PLAN ONLY.

Design / physical-evidence-gate only. NO INSTALL / NO DEVICE EXECUTION. Refreeze the button-first procedure using this verified APK: cold-process custody; Current Location exactly once; first healthy map without deliberate Home/return; current-location recenter; per-control readiness; finite observation window; fail-closed stop classes; retained Home/return health check only after first success. Do not reuse the old no-touch/Home-return first-map procedure. No P2 or physical execution starts within P1.
