# D-177 — Dormant first-start helper inherited-O-monitor entry rejection repair provenance

Date: 2026-09-26 KST. GPT-6 Sol / Medium. Repair slice limited to helper source and deterministic fake tests.

## Gate and exact scope

Initial remote main `f8a1a29456dc2f24483a03c1498d6859a1475ad9` matched the requested gate. Independently verified parent chain: `18ce9c1d7febb1bc462e260cbf5a33071352aecd → 83ca9503ce6b35fc5845b313b81a98d249a33715 → aec8940dd4016cb304622021f63997c329cb7df0 → d9f2115d042ab7ea678632c9c625e0bbaba5a2cf → f8a1a29456dc2f24483a03c1498d6859a1475ad9`. D176 changed four documentation files only.

The implementation commit `a583ca319b9f2cc18ab549258ed534bb026fb1f5` changes exactly two paths: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceFirstStartAssociation.kt` and corresponding `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceFirstStartAssociationTest.kt`. No C/E/H/O, MainActivity, KNApplication, adapter/coordinator/B, workflow, model, version or product wiring edits.

## Narrow repair

`associate()` now calls `Thread.holdsLock(original.owner)` at its first statement, before reading binding.epoch, E.claimFirstStart, any C/E/H/O monitor acquisition or supplied callback. If the invoking thread already owns the exact original O monitor, it returns the new bounded `ENTRY_MONITOR_REFUSED` Outcome immediately. That outcome contains no raw owner or claim. This check acquires no monitor and does not allocate, consume or reject an E StartClaim.

Successful monitor-free entry retains the D175 sequence: E claim → pre-begin C/E/H/app freshness → O event begin → copied read/freeze → post-read freshness → fixed H→O bind → immediate E association receipt → exact C START → E history commit → finally O event end. No generic lock framework, production reflection or private C/E/H inspection was added. Same-lane and absence of inherited private C/E/H monitors remain integration premises.

For the refused entry, source control flow establishes zero helper callbacks, O begin/end, H bind, O association, C START, E rejection and presentation/history mutation. The O pending launch and H LaunchClaim are unchanged. This refusal is context-only, distinct from a consumed-claim failure, and allows a later correct entry using the same fixed Binding/Original.

## Deterministic fake regression

Three new @Test methods use the existing real C/E/H/O fixture, no SDK/provider/device or multithreaded deadlock experiment:

| Method | Stimulus and asserted evidence |
|---|---|
| `inheritedExactOMonitorRefusesBeforeClaimWithoutChangingOriginalState` | Inside `synchronized(f.owner)`, holdsLock true; ENTRY_MONITOR_REFUSED; helper read/freshness0, E UNCLAIMED, C START false, H exact effect CURRENT, O exact pending launch true, event depth inactive. Rechecks E/H/O after outer lock release. |
| `actualCaptureDoubleCallbackRefusesBothInheritedMonitorEntries` | Calls actual synchronized O.capture with a fake read callback. It runs twice while holding O. Both nested helper entries refuse; helper read/freshness0, E UNCLAIMED, C false, H CURRENT, O pending intact and helper event depth inactive. O.capture's own result/status is not association authority. |
| `inheritedMonitorRefusalAllowsSameExactFixtureOutsideMonitor` | Refuses while O is held, then uses the same exact fixture with holdsLock false. E is still UNCLAIMED; normal helper yields HISTORY_COMMITTED, exactly one helper read/two freshness callbacks, C history true/E COMMITTED and balanced event. |

There is no direct O.begin/end invocation counter in the fixture; early return before those calls plus inactive event and intact pending launch are the evidence. No extra O instrumentation was added. The prior 15 helper tests are preserved; helper total18, Android @Test614, relevant569, unrelated Fuel45. O24/H42/C46/E36 and C/E82 are unchanged. The actual execution status is recorded below.

## CI and evidence limit

CI exact subject: `a583ca319b9f2cc18ab549258ed534bb026fb1f5`; [run 36234899913](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36234899913), job `108384778570`.

Exact run head, checkout fetch and printed HEAD match `a583ca319b9f2cc18ab549258ed534bb026fb1f5`. Model contracts 479/479 PASS, 0 FAIL. Android full unit `testDebugUnitTest` PASS (`BUILD SUCCESSFUL in 1m 35s`); all 18 helper tests were included in the full unit step, though the job log does not enumerate individual JUnit methods. Debug `assembleDebug` PASS (`BUILD SUCCESSFUL in 27s`). Upload debug APK FAIL: `Failed to CreateArtifact: Artifact storage quota has been hit`. Run/job overall FAILURE. No quota rerun.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No local Gradle/Android SDK checkout exists in this Work workspace; no local focused/relevant/full unit/debug execution is claimed. The exact-head CI, rather than the prior D175 run, is the source of execution evidence. A passing unit/build step does not turn an artifact-quota failure into overall workflow success.

## Dormant product state and successor

Only helper and its test changed, so prior fresh D176 product scan remains structurally applicable: C/E/helper product callers0/0/0, MainActivity/KNApplication helper/epoch refs0, actual six-interface proxy0, HostIngress0; Activity direct delegate setters6; INIT1/NEW_DESTINATION1; direct starts0/0; factory expressions legacy3+dormant B1=4. Canonical production ownership UNKNOWN_BASELINE; product no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO; G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF; versionName0.5.21/code50.

D175 provenance and D176 audit are preserved as historical evidence. MASTER/PHASE and ASRA_DECISIONS are unchanged.

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D177 FIRST-START HELPER INHERITED-O-MONITOR REJECTION DESIGN / EVIDENCE AUDIT ONLY.** Selected, not started. No product activation or real SDK call is authorized. STOP.
