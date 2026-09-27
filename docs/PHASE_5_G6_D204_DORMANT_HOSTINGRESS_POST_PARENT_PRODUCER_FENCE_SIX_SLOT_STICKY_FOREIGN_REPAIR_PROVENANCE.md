# D204 — Dormant HostIngress post-parent producer fence / six-slot sticky FOREIGN repair provenance

Date: 2026-09-27 KST.

## Scope and repair verdict

**Repair PASS bounded. R1 fixed YES; R2 fixed YES within the SDK-free fake-port contract.** Input remote main was first verified as `571d0d50c264214a3cde9ec79a485860412f6135`. [D203 independent audit](PHASE_5_G6_D203_POST_D202_DORMANT_WEAK_EXACT_A_HOSTINGRESS_SIX_SLOT_CORE_INDEPENDENT_AUDIT.md) R1/R2 and current handoff were the repair contract. D202 provenance, the four allowed source/tests and focused E.recordCleanup/C.disarm/cleanup methods were inspected. No historical plan sweep.

Implementation SHA: `ab9288a80db6e28e6339521757c462af7caf6f20`. Exact compare from the input contains only these four modified files:

- app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceHostIngress.kt
- app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateSlots.kt
- app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceHostIngressTest.kt
- app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateSlotsTest.kt

Fetched final blobs match the four reviewed contents exactly. P/C/E/F/H/L/V/O source/tests, MainActivity/KNApplication, workflow, SDK and product callers were not changed. No new ledger, history, registry, lock or core API.

## R1 — exact post-parent producer fence

In HostIngress.fresh the INSTALL/ARM path now performs:

`basic → producerCurrent → basic → parentMatches → producerCurrent → basic`.

producerCurrent asks the same original-A port for the original raw key/root/claim/trip/mode, catching an Exception as false. The second call occurs **after** the external parent read; trailing basic rechecks exact capsule/detached state, E phase, H claim/root/A/O, L/V, pending exact O, and original local pair before the caller's next operation. A false/throw after parent makes the existing exact composition denial or slot install/arm unwind run. No producer predicate was inserted in FIRST/DELIVERY/TERMINAL; active callbacks remain governed by consumed C and their family gates.

The shared fake port now counts parent and producer checks and injects producer loss specifically at the parent seam. Its positive controls establish a normal publication, six-setter installation and arm while the producer is current.

| Schedule | Deterministic asserted outcome |
| --- | --- |
| R1-A post-publication final parent | After real P transfer and field publication, parent hook retires producer. compose returns SealedNeedsCleanup, not Attached. Captured transient endpoint is permanently detached, exact original slot drops once, no slot setter runs, C unconsumed; changing the fake producer flag back to true does not revive endpoint or allow install. Separate post-parent producer-check throw also denies and exact-drops. |
| R1-B immediately-before-setter parent | After recordSetterAttempt(STATE), before the first setter, parent hook retires producer. Next setter count remains0, failed installer sweeps all6, C unconsumed, endpoint detached. Setting fake producer=true later does not allow retry or revive the original slot. |
| R1-C final arm parent | After all6 arm readbacks, the second parent read at the final armFresh loses producer. E.arm is not reached/succeeds=false; all6 cleanup reads run and own slots are removed, C unconsumed. Restoring fake producer=true cannot rearm the detached endpoint. |

This tests deterministic fake reentry only; no Android parent getter or vendor synchronous entry is claimed.

## R2 — sticky FOREIGN evidence before later null

Slots.observedRead now maps READ_FAILED→E.Cleanup.GETTER_FAILED and FOREIGN→E.Cleanup.FOREIGN_PRESENT. For either outcome it first denies/revokes the exact endpoint, then records that result with existing E.recordCleanup; E's cleanupFailed bit is irreversible. The same read helper is used by initial preflight, immediate pre-setter reads, the per-setter readback, final all-six install reread and arm all-six reread. EXACT_OWN and NULL_SLOT are not marked FOREIGN. The prior transient READ_FAILED path remains covered.

A fake read reports an actual foreign identity and, only on the later revoked cleanup read, simulates separately mediated removal to null. For each of the four requested stages, the test asserts: observed foreign object was present until that removal; Slots.clearOwn never targets its slot; the failed install/arm sweeps all6; values become null, but E.cleanupFailed and C.cleanupFailed stay true; a later all-null cleanup still reports allClean=false, no E no-entry receipt, C remains PREPARED/unconsumed, E unarmed. Initial preflight and the other three stages are independent fixtures. Existing persistent-FOREIGN tests still preserve foreign identity; an added NULL_SLOT-in-expected-own test shows null is not mislabeled foreign and clean all-null cleanup remains possible while no receipt is automatically forged.

Neither Slots nor HostIngress calls C.enter, vendor INIT/NEW, C.cleanupSucceeded/FREE, producer/root settlement or SDK code. Sticky failure withholds later evidence but performs no automatic no-entry completion. The real SlotPort must still supply exact identity getters and compare-clear on one mediated lane.

## Preserved behavior and limitations

Actual P.assemble custody, F's sole first claimant, history versus presentation separation, ordinary current-BOUND fences, route/progress post-mutation query, balanced location ticket/complete(true), authorized terminal post-O-end exception, pre-start latch-only end, false-on-failed voice query, finish without unproved release, irreversible capsule clearing and weak ingress remain untouched. Slot order STATE→LOCATION→ROUTE→SAFETY→VOICE→CITS, one exact proxy identity, all-six final and arm rereads, throwing-setter cleanup, exact-own-only clear and foreign preservation remain unchanged apart from the new sticky denial.

The new tests are2 in HostIngressTest and7 in DelegateSlotsTest: 9 new @Test, total14+19=33 across the two files. D200's82 cases remain requirements, not 82 executed tests. No separate local focused/relevant Gradle run was possible: the execution workspace has neither the full repository/Gradle nor kotlinc/Android SDK. The existing full Android unit workflow compiled and executed both focused classes along with relevant and unrelated tests; no standalone focused result or fresh whole-suite test-source census is claimed. Inherited-base arithmetic Android791/relevant746/unrelated Fuel45 plus9 yields800/755/45, not a census.

Later actual original-A port getter/UI/audio microsteps, bounded concurrent harness, checkpoint nonretention and Android/Kakao six-interface compilation remain outside this repair and are not closed by CI. The D203 independent audit's bounded source conclusions remain historical and are superseded only for R1/R2. Product authorization does not follow from this SDK-free repair.

## Exact-head CI and status

[Run36311610844](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36311610844), job108598509256, checked out exact implementation `ab9288a80db6e28e6339521757c462af7caf6f20`. One implementation commit and its automatic workflow; no quota rerun.

- Model contracts:479/479 PASS,0 FAIL.
- Android `:app:compileDebugUnitTestKotlin` and `:app:testDebugUnitTest`: PASS; full unit BUILD SUCCESSFUL. This includes the two focused files, but not a separately run focused command.
- Debug APK build: PASS, BUILD SUCCESSFUL.
- Upload debug APK: FAIL only with `Failed to CreateArtifact: Artifact storage quota has been hit. Unable to upload any new artifacts.`
- Overall workflow: completed **FAILURE**. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No actual Kakao proxy, Android adapter, MainActivity/KNApplication edit, SDK/provider/device call, product caller, clean issuer/FREE, active reinit, Fuel/B/readiness/version change. Production C remains UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN/NOT ENFORCED; SDK idle NOT PROVEN. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; planning_dispatch=false; Fuel OFF; version0.5.21/code50.

Closeout consists only of this provenance and new authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md; implementation blobs remain the exact CI SHA. Documentation-only commit uses [skip ci]. No historical text was rewritten.

**Exactly one NEXT EXACT TASK: POST-D204 DORMANT HOSTINGRESS PRODUCER FENCE / SIX-SLOT FOREIGN EVIDENCE INDEPENDENT AUDIT ONLY.** Independently audit this exact four-file repair, including negative controls, sticky E/C evidence, producer loss at each parent boundary, legacy family preservation and OPEN port/physical qualifications. Audit/docs only; no proxy/product code, SDK/provider/device work, C FREE, Fuel/B/readiness. Selected, not started. STOP.
