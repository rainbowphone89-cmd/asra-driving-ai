# D325 — final-main local-key Android APK build and artifact provenance

Date: 2026-10-03 Asia/Seoul. Requested profile: GPT-6.1 Sol / Medium.
Repository: rainbowphone89-cmd/asra-driving-ai. BUILD EVIDENCE ONLY; NO INSTALL / NO DEVICE EXECUTION.

**D325 PASS bounded. Final-main local-key signed APK source custody, package/version, expected signer lineage, byte size/hash, uploaded artifact integrity and post-build clean worktree verified. Physical Group3 behavior NOT TESTED. Production activation NO. D326 NOT STARTED.**

## 1. Workspace correction — prospective and narrow

**C:\ASRA is authoritative. D:\ASRA is retired/stale.** D324's D-workspace subclause is prospectively superseded only for local workspace selection. Historical D324 body and three historical D324 prefixes are preserved byte-for-byte beneath these additive D325 prefixes. D324 cold-process plan, APK custody, signer, P1/P2/P3/P4, C0 and fail-closed rules remain authoritative.

Reconciliation evidence:
- MASTER DEVELOPMENT PLAN v1.6 retains stale `Local Source of Truth: D:\ASRA` / storage wording.
- Later historical CURRENT_HANDOFF records `Official Local Root: C:\ASRA`, and explicitly says: "The official local workspace is C:\ASRA; removable D: is retired from ASRA development."
- Resume section says to inspect C:\ASRA only when a Windows connection exists and not to use D: for ASRA development.
- Actual v0.5.19, v0.5.20 and v0.5.21 local-key build evidence used C:\ASRA.
- The current explicit user correction selects C:\ASRA. It supersedes the stale MASTER/D324 workspace wording for this task; no policy/source file is rewritten.
- User transcripts for D325 show `PS C:\ASRA>` and compiler source paths under C:/ASRA. No D: build, competing project copy or cloud replacement clone was used.

## 2. Exact starting gate and source custody

Starting remote main: `d1563d6bcfd5410b206d1c0c08572875a690d61c`.
Sole parent: `400c4e0e94579b74208cb8b2271795c774f55ce9`.
Tree: `c39745aa64edcd1e4c639cb2b7ad364901f388d5`.
Message: `docs: freeze D324 cold-process Group3 evidence and local-key APK custody plan [skip ci]`.
Fresh remote reads before Stage1, after Stage1 and before docs publication matched the required build source. Parent/tree/message were verified; no expected-head mismatch occurred.

Required order was followed with cached documents reused only after exact Git blob hash comparison to the fresh recursive starting tree: MASTER → PHASE MODEL → newest D324 CURRENT_HANDOFF → D324 → D323 → D322 → D321 → D320 → historical workspace/resume sections → v0.5.19 → v0.5.20 → v0.5.21 provenance → existing builder → app Gradle → Android workflow. No closed task was restarted.

Fresh compare D322 implementation `b2cb1aa002955c2be29a237ce8f4045d3ac57cd6` → build source: ahead3 / behind0; merge-base exactly D322 implementation. All intervening changes are docs. Fresh recursive implementation/current tree comparison independently matched all116 app/android/build-script/workflow blobs. No runtime/test/build inputs were modified by D325.

MainActivity path: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt`.
Git blob: `55199ce03e2cf78199c924f6c824aef2468126bc`.
This is the D322-tested runtime preserved by D323/D324. Source custody does not infer physical SDK behavior from unit/CI PASS.

User Stage1 evidence:
- Root C:\ASRA; origin fetch/push `https://github.com/rainbowphone89-cmd/asra-driving-ai.git`.
- Initial local HEAD `4416cf87f600f16ba9ca2f5d12915985b6ba6f8f`; initial worktree clean.
- Fetch updated origin/main to required d1563d6; `git merge --ff-only origin/main` succeeded from 4416cf8 to d1563d6. The 338-file merge output reflects existing upstream history, not new D325 edits.
- Final pre-build HEAD `d1563d6bcfd5410b206d1c0c08572875a690d61c`, equal remote; final worktree clean.
- Local `git merge-base --is-ancestor b2cb1aa002955c2be29a237ce8f4045d3ac57cd6 HEAD` succeeded; SOURCE CUSTODY PASS marker present.
- No reset --hard, clean -fd, checkout overwrite or automatic stash.

## 3. Secret-safe existing Windows build

Builder: `scripts/build-android-kakao-debug.ps1`; unchanged Git blob `ccb7c92ba99c7117dac0093ee117bcbd1693665c`.
App Gradle blob `01e5ded3ea205676bb930b909f5843c630969e34`.
Workflow blob `7c1c2119a36034089c3c94023ebac548c34f6e5a`.

The actual user Windows run used `& .\scripts\build-android-kakao-debug.ps1` from C:\ASRA. Work did not simulate that run or build in a cloud clone. The unchanged builder reads user `.gradle\gradle.properties`, rejects missing/empty ASRA_KAKAO_NATIVE_APP_KEY, passes project properties via environment, uses isolated KakaoGradleCache, requires fresh unsigned output, aligns, signs with the existing user debug keystore and verifies before BUILD PASS.

**NATIVE_KEY_PRESENT_NONEMPTY** is established by successful existing script guard only. No key value, gradle.properties content, keystore/private-key bytes or token was requested, printed, copied to cloud secrets or committed. This is not an independent compiled-key value inspection and does not prove key validity, registration, entitlement or successful vendor initialization.

User-key existing/default is allowed. REST/model/Fuel credentials are not required for this task. The builder reported `MODEL_INTERPRETER_CONFIGURED=True`; that is configuration presence only, not a model/provider request or permission to exercise any feature. Unrelated provider actions remain forbidden.

Actual run: `BUILD SUCCESSFUL in 3m 28s`; 39 actionable tasks, 6 executed / 33 up-to-date; configuration cache stored; BUILD PASS and SIGNATURE PASS. There were 83 Kotlin warning lines (parameter names, constant conditions, unchecked casts); retained as evidence, not hidden or repaired. No failed run or rerun occurred in the supplied D325 evidence. Android unit suite was not rerun by D325; D322/D323 test/CI custody remains the existing authority.

## 4. Signed APK custody and uploaded-file identity

| Property | Verified value |
| --- | --- |
| Windows path | C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk |
| Canonical filename | ASRA-kakao-debug-v0.5.21.apk |
| Byte size | 71,770,374 |
| SHA-256 | `10F7B6068AAF65AAD392144B769513EF93DDE31129DA23B5C2A456643412A27A` |
| Windows LastWriteTime | 2026-10-03 21:22:44, as displayed by user Windows transcript |
| Uploaded filename | ASRA-kakao-debug-v0.5.21(1).apk |
| Uploaded size/hash | Exact match to Stage2 Windows transcript |
| ZIP integrity | PASS; 4,631 entries, CRC failure none |

Upload `(1)` suffix is transfer naming, not a source/version identifier. No old/CI APK was substituted. The uploaded signed binary is bound to clean C:\ASRA HEAD d1563d6 via complete Stage1 → unchanged builder Stage2 → matching bytes/hash → local artifact inspection → post-build HEAD/clean evidence. No APK, idsig or secret is committed to Git.

The later PowerShell mixed output formatting displayed file rows but omitted Get-FileHash rows. It is not treated as a second printed-hash proof. APK hash is established by the explicit Stage2 SHA256 row and independent uploaded-file hash; idsig hash is independently measured from the uploaded file with matching local size and adjacent build timestamp.

## 5. Signature, expected certificate and package/version

Windows apksigner verify --verbose --print-certs: Verifies, one signer; v2=true / v3=true; v1/v3.1/v3.2/v4/SourceStamp=false. The uploaded APK was separately verified without executing it using retained Android build-tools 36.0.0 apksigner: exit0, v2/v3=true, one signer, same certificate. No new tool installation/download/build/install was needed for this inspection.

Signer certificate SHA-256:
`F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239`.
Case-insensitive exact match to the required certificate and historical v0.5.19→v0.5.20→v0.5.21 lineage. Certificate DN C=US, O=Android, CN=Android Debug; RSA2048. No replacement keystore, rotation, re-signing workaround or uninstall. Certificate continuity supports the established Android signing lineage; it does not independently prove vendor console registration/rights.

Windows installed build-tools dump badging and independent uploaded APK aapt2 dump badging both verified:
- package `com.rainbowphone89.asra`;
- versionName `0.5.21`;
- versionCode `50`;
- compile/platformBuild SDK36 / platformBuild version16.

Artifact parsing did not run the APK, inspect secret BuildConfig values, contact a vendor/provider, launch ASRA or touch a device.

## 6. idsig

Windows canonical companion path: `C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk.idsig`.
Present, 574,851 bytes; user displayed LastWriteTime 2026-10-03 21:22:45 (one second after APK).
Uploaded filename: `ASRA-kakao-debug-v0.5.21.apk(1).idsig`.
Independently measured uploaded SHA-256:
`9C1BA2E6FE9F6B4BF8C9956323EAA6382EB56149AF934FD474AB75D9C73BDAEC`.
Uploaded/local sizes match. No idsig was manufactured. This records companion custody; it does not promote idsig presence into v4 verification (apksigner reported v4=false). No claim that a printed local idsig hash or independent v4 association verification exists.

## 7. Post-build source and bounded verdict

After all Windows artifact inspection, user output:
`POST_BUILD_HEAD=d1563d6bcfd5410b206d1c0c08572875a690d61c`.
`git status --short` empty; porcelain clean gate completed; INSPECTION COMPLETE - DO NOT INSTALL marker present. No source modifications between supplied custody/build/inspection stages are evidenced. Dirty-state/source mismatch blocker NO.

All24 D325 PASS requirements are satisfied within the supplied user-execution evidence and independently inspected upload. No listed BLOCKED_LOCAL_HEAD / DIRTY_WORKTREE / NATIVE_KEY / BUILD / SIGNATURE / SIGNER_LINEAGE / PACKAGE_VERSION / ARTIFACT_CUSTODY / LOCAL_TOOLING condition remains. D325 PASS is an artifact/build verdict only, not installation success, map attachment, lifecycle readiness, receipt authority, guidance/route health or ongoing vendor availability.

Install/update0, ADB install0, phone copy0 within instructed D325 actions, force-stop0, app launch0, physical device test0, vendor physical execution0, unrelated provider execution0, real-call authorization NO, secret disclosure0. No AWS operation, CI rerun or source/test/script/config/workflow/Manifest/Gradle/policy mutation. Work only read approved repository metadata, read supplied user evidence and inspected the uploaded artifact without execution.

CI artifact11268682314 remains CI/source custody only and ineligible for positive physical evidence. Historical local-key v0.5.21 remains ineligible despite matching version. The newly verified artifact hash/certificate above is the only artifact eligible for the separately authorized next physical task.

Evidence identifiers: Stage1 uploaded transcript SHA-256 `9B6D409C28504ECF02B4FAA452B115051257454427FD056DB6FAC9DE2A442A12`; Stage2 uploaded transcript SHA-256 `DCFAE47354466D2ED3DDADD045988DE32F6E730A2A87A0CDB1B9CE1F3C6640F0`. Final Windows inspection output was supplied directly in this conversation. Only sanitized observations/hashes are transcribed here; secret values and raw APK data are excluded.

## 8. Documentation closeout and preserved states

Authorized publication is exactly this new provenance plus additive prefixes to ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT: docs4 only, single `[skip ci]` commit, sole parent d1563d6, force=false. Full final remote/readback/compare verification is reported at closeout. The docs closeout head will differ from the APK build head; APK source custody remains d1563d6, with exact Android inputs preserved at final docs main. No APK/secret is committed.

Development v1.6 ACTIVE; runtime-model migration DOCUMENTED ONLY / NOT ACTIVE. D324 A remains authoritative except workspace subclause; C:\ASRA authoritative. D322 CLOSED after D323; D321 C0 authoritative; sdkInitialized17/true0; query product0; Group2 fail-closed; D296 caller0. Cadence UNKNOWN; synthetic replay UNAPPROVED; active reinit NOT AUTHORIZED; real-call authorization NO; production activation NO; Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN / G6-EXEC OPEN. Historical D324/D323/D322 and all closed helpers remain unchanged.

## 9. Exactly one NEXT EXACT TASK — not started

D326 — GPT-6.1 Sol / High — POST-D325 LIVE GROUP3 COLD-PROCESS PHYSICAL ANDROID EXECUTION — VERIFIED LOCAL-KEY APK / P1 SAME-RESUME EXCLUSION / P2 FUTURE-GENUINE-RESUME FIRST ATTACH / P3 RETAINED MAP HEALTH / C0 FAIL-CLOSED OBSERVATION — PHYSICAL EVIDENCE EXECUTION ONLY

D326 must use exactly APK SHA-256 `10F7B6068AAF65AAD392144B769513EF93DDE31129DA23B5C2A456643412A27A` and signer `F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239`, preserve D324 P1/P2/P3/P4/C0/fail-closed boundaries and current C:\ASRA workspace correction. Separate physical execution authorization is required; D326 is NOT STARTED inside D325. STOP after D325 docs closeout.
