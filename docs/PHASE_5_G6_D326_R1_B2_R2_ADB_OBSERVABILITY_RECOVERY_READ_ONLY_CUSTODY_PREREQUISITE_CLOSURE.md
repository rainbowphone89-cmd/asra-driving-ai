# D326-R1-B2-R2 — ADB observability recovery and read-only custody prerequisite closure

Date: 2026-10-04 Asia/Seoul. Requested profile: GPT-6.1 Sol / High.
Repository: rainbowphone89-cmd/asra-driving-ai.
EVIDENCE ONLY. No APK install / ASRA execution / P1/P2/P3/P4.

**Exactly one verdict: A — READ-ONLY ADB CUSTODY PREREQUISITE CLOSED bounded. One intended physical non-emulator device is now in state=device and successful read-only getprop shell evidence was supplied. This closes only the observation prerequisite; physical Group3 PASS remains NO and D326-R2 is NOT STARTED.**

## 1. Exact start and continuation custody

Starting remote main `1bd0a8b635ec394b8ea1aaa46c40ed241d445b2a` matched before R2 work and again after the sanitized confirmation before closeout preparation.
Sole parent `d9636dfefe4d241e509bbad1ea454406c9e27ba6`; tree `67a6d2854a1a7f96774f7ed720c087828f5e1921`.
Starting message: `docs: record D326-R1-B2 official LG driver retrieval blocker [skip ci]`.

Mandatory inputs were read at that exact ref in order: newest CURRENT_HANDOFF → D326-R1-B2 evidence → D326-R1 reconciliation → D326 evidence → D325 provenance → D324 physical plan. Relevant frozen custody, timing, failure and privacy clauses were retained; closed D323/D322 implementation audits were not restarted.

Fresh starting tree is untruncated; AGENTS.md absent. Latest handoff/blob42da9d5ddee9a9b88db6474207e42fd2a6d9dcf2, B2/fdc89f80756bbe05c2ab35ae9dfd9fad72b42a81, R1/d74535bd8d369a5229caab33e35d07652f857034, D326/1af57ba42288bf08a2f07dfc2ddf775f7ade88a8, D325/060db1c03256842d3d0baccf431975cde72014ec and D324/d2b962ef6032a907ff5f03cb5466863fd1b4c2cd identify the continuation inputs.

C:\ASRA remains authoritative; D:\ASRA remains retired. Work has no local Windows Computer Use target. Confirmation was performed by the user in Windows PowerShell using the existing LOCALAPPDATA Android SDK platform-tools adb.exe.

## 2. Historical blocker preserved and narrow prospective supersession

Historical D326: DEVICE_COUNT=0, INCONCLUSIVE_CUSTODY, no install/cold launch or physical test.
Historical D326-R1: DEVICE_COUNT=0 / RESULT=NO_ADB_DEVICE_VISIBLE, no shell/device custody established.
Historical D326-R1-B2: D — OFFICIAL DRIVER INSTALL BLOCKED; exact compatible official installer/driver version/Authenticode identity was not established by Work; no installer execution in the B2 protocol.

These documents and historical bodies are preserved unchanged. R2 does not retroactively attribute installation or official-driver verification to B2. No past count0/failure is replaced or hidden by the current successful observation.

After B2, the user reports Windows-side remediation and reboot outside Work, followed by adb kill-server / start-server / devices. The user supplied exactly one intended physical Android, state=device, not unauthorized/offline/emulator, healthy ADB host daemon. Remediation method, exact package/driver/version/installer source/signature and any authorization events during that outside-Work remediation are NOT ESTABLISHED here.

The current explicit R2 instruction prospectively supersedes only the unresolved ADB observability prerequisite and the old unstarted B2-R1 driver-provenance next selection. It does not close the historical official-driver provenance question, change D325 artifact custody, or reopen source audits.

## 3. One sanitized read-only confirmation

One additional read-only confirmation was needed because the initial recovery facts established devices enumeration but did not explicitly attest successful shell commands.

The copied in-memory helper used SHA256.Create()/ComputeHash() rather than the prompt's HashData() for compatibility with existing Windows PowerShell. This was a presentation/helper choice only: no tracked script was added/edited. It captured adb devices output into memory, required exactly one state=device entry, rejected an emulator serial prefix, computed the hash locally and queried only four allowed non-secret getprop properties. Each shell call required exit0 and a nonempty value before the success marker. It used return rather than exit so the PowerShell host remains open. No dumpsys, pidof, app diagnostic or readiness query was used.

Actual user-supplied sanitized output:

```text
DEVICE_COUNT=1
DEVICE_STATE=device
DEVICE_SERIAL_SHA256=8f1553cd479fa55c0a8be6b776dee77ea88e70942f558671c7886dda46c21eb6
MANUFACTURER=LGE
MODEL=LM-G900N
ANDROID_RELEASE=12
ANDROID_SDK=31
READ_ONLY_SHELL=AVAILABLE
RESULT=READ_ONLY_CUSTODY_READY
```

The user attests this is the intended physical phone. Successful passage of the helper's non-emulator prefix/state/count guard supports that attestation; model/SDK properties alone are not treated as universal physical-device proof. This bounded user-side evidence is sufficient for the prerequisite.

Work did not execute these commands on the user's PC or substitute a cloud/emulator result. No independent live PC-control observation is claimed.

## 4. Privacy and device identity

The raw serial was visible in the user's earlier private console, according to the supplied fact. It was not provided in the sanitized confirmation, requested from the user, copied, quoted, stored by Work or published. The helper handled it only transiently inside the user's local command scope to select the device and derive SHA256. Work neither generated nor recovered the raw identifier.

The only persistent device identifier is the supplied SHA256:
`8f1553cd479fa55c0a8be6b776dee77ea88e70942f558671c7886dda46c21eb6`.

No serial/IMEI/Android ID/MAC, account content, location, permission/config dump or notification was collected. Manufacturer/model/Android release/SDK are the sanitized class properties requested in scope. Future device custody must use this hash/sanitized identity and never archive raw adb device output.

## 5. Exact verdict matrix and limits

| Required fact | Evidence / result |
| --- | --- |
| Historical D326 / D326-R1 DEVICE_COUNT | 0 / 0, preserved |
| Current DEVICE_COUNT | 1 |
| Current DEVICE_STATE | device |
| Intended physical non-emulator | YES, user attestation plus successful helper guard |
| Unauthorized / offline result | NO in current supplied result |
| ADB host daemon | Healthy, initial recovery user report |
| Read-only ADB shell | YES; all four getprop calls passed exit0/nonempty guards |
| Manufacturer / model | LGE / LM-G900N |
| Android release / SDK | 12 / 31 |
| Raw serial recorded by Work | NO |
| Serial hash | Supplied local SHA256 only |
| Exact driver package/version/official origin/Authenticode signer | NOT ESTABLISHED |
| New ADB trust approval in R2 instructed protocol | 0; no new approval requested |
| PID / original Activity / cold G0 / permission precondition | NOT MEASURED in R2 |
| APK install / ASRA launch / force-stop / P1–P4 | 0 in R2 protocol |
| Group3 physical PASS | NO |
| Production activation | NO |

**A — READ-ONLY ADB CUSTODY PREREQUISITE CLOSED bounded** meets the conjunction of one intended physical state=device device, non-emulator attestation/guard and available read-only shell. B — CUSTODY STILL INSUFFICIENT is not selected.

This readiness is an observation-time prerequisite, not permanent connection/boot/driver health certification. D326-R2 must recheck custody before its operations. Successful getprop does not establish same-process/same-Activity survival, cold launch, precise permission, SDK L settlement, physical attach, retained map health, internal mapResume count/receipt, C0 physical controls or production readiness. These remain later D324 evidence gates.

Driver provenance remains unresolved; no new official-driver package selection/research/installation/verification was performed. It is no longer the immediate blocker once bounded ADB observability is established. Neither official driver PASS nor a driver defect is inferred.

## 6. Exact D325 APK and preserved future D324 protocol

Only eligible future APK: C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.5.21.apk, 71770374 bytes, package com.rainbowphone89.asra/version0.5.21/code50.
APK SHA256: `10F7B6068AAF65AAD392144B769513EF93DDE31129DA23B5C2A456643412A27A`.
Expected signer SHA256: `F2423BBA6F524D9365A515747E1B0339D85FA91A01A908E8A9D55350466E1239`.
D325 build source remains d1563d6bcfd5410b206d1c0c08572875a690d61c; no replacement/CI/historical/rebuilt/resigned APK. R2 does not rerun build/artifact inspection or install it.

D324 future rules remain intact: signed update only; precise/fine permission prepared before final system force-stop; normal icon cold launch; same-process/original Activity custody; uninterrupted P1 foreground5s; P2 Home→background2s→normal icon return→observe5s; at most one extra attach-seeking pair only after clean no-map first return; maximum2 attach-seeking returns; only after positive presentation one P3 retained Home/background2s/return5s pair; total maximum3 pairs. P4 observes all four C0-disabled controls without pressing them. No waiting-to-pass, cadence invention or synthetic event.

Keep D324 privacy, source-versus-visible-inference limits, failure precedence, permission/process/Activity contamination classes and terminal force-stop/no-use rules unchanged for the later launched sample. No such sample or final force-stop begins in R2 reconciliation.

## 7. Action inventory and preserved states

R2 instructed protocol: one sanitized adb devices/getprop confirmation; APK install0 / transfer0 / ASRA launch0 / force-stop0 / P1/P2/P3/P4 0 / Home-return0 / map bootstrap0 / destination-search/route/guidance/Fuel/model0 / app diagnostic/readiness query0 / real vendor call0 / vendor contact0 / new ADB authorization0.

User-side Windows remediation/reboot and earlier ADB server restart are explicitly outside Work/B2 execution, not hidden R2 installation actions. No claim is made about unreported separate user activity.

Tracked source0 / test0 / script0 / config0 / workflow0 / Gradle0 / Manifest0; build0 / unit tests0 / CI trigger/rerun0 / APK or secret Git0. No implementation repair was necessary or authorized.

Preserve D326 physical PASS NO; D325 APK PASS; D324 physical plan authoritative; D322 CLOSED after D323; D321 C0 authoritative; sdkInitialized17/true0; query product0; Group2 fail-closed; D296 caller0; production activation NO; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; vendor cadence UNKNOWN; synthetic replay UNAPPROVED; active reinit NOT AUTHORIZED; Fuel OFF; planning_dispatch=false.

## 8. Additive documentation closeout

Authorized closeout: this new document plus additive prefixes only in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md. Exactly docs4, one [skip ci] commit, sole parent1bd0a8b635ec394b8ea1aaa46c40ed241d445b2a, force=false. Historical evidence and suffixes are unchanged. Verify final remote/parent/tree, docs-only compare, complete four-file readback and whole-tree preservation outside these paths; report resulting SHA externally rather than inventing a self-reference.

## 9. Exactly one NEXT EXACT TASK — NOT STARTED

D326-R2 — GPT-6.1 Sol / High — RESUME LIVE GROUP3 COLD-PROCESS PHYSICAL ANDROID EXECUTION — VERIFIED D325 APK / ESTABLISHED READ-ONLY ADB CUSTODY / SIGNED UPDATE / PERMISSION PRECONDITION / FINAL FORCE-STOP / P1 SAME-RESUME EXCLUSION / P2 FUTURE-GENUINE-RESUME FIRST ATTACH / P3 RETAINED MAP HEALTH / C0 FAIL-CLOSED — PHYSICAL EVIDENCE EXECUTION ONLY

Use exactly the D325 APK hash and expected signer above. Preserve all D324 timing, finite retry budget, same-process/same-Activity custody, privacy and fail-closed rules. Current closure authorizes no APK/app/physical execution inside this reconciliation. D326-R2 is NOT STARTED. D327 is NOT SELECTED because physical Group3 PASS remains NO. STOP after documentation closeout.
