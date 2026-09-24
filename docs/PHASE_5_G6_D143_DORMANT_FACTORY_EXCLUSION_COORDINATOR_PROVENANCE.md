# Phase 5 G6 — D-143 dormant SDK-free legacy factory exclusion/quiescence coordinator provenance

Date: 2026-09-24. Exact implementation/test head: `1a9da3722c6c39f1a382aa09a9cda7f993666b7d` (stage-A base `fdc891210558f80c6c11e9d3cb458822ffe485d7`, initial implementation `6f94dc197c22b60107a00078c1f5a0e91aa9ab2d`, focused route-continuation test correction at final head). Stage A changed only:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/AppWideFactoryAdmission.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AppWideFactoryAdmissionTest.kt`

This is the D-142 §3–9/§11 SDK-free state machine and deterministic offline evidence only. No MainActivity, KNApplication, bridge/gate/readiness, application UI, provider, SDK execution, version or product wiring change. **Current app-wide once remains OPEN / NOT ENFORCED.** No real KNSDK completion or cancellation contract was verified.

## State owner and exact boundary

An ordinary dormant production singleton is available as source but has no product caller. Separate isolated test instances represent distinct process sessions. Every root, step, call, exclusion and reservation token has a private process identity and session epoch; the exact identity-mapped live record is additionally required. The owner stores pure Kotlin identity/state, never Activity, SDK objects, UI callback closures or coordinate data. Its short synchronized transitions never invoke SDK, fake invocation, callback, scheduler, blocking wait or join while locked.

| State | Invariant |
|---|---|
| LEGACY_ALLOWED | one admitted root can register an initial obligation; tracked claimed factory step can commit entry |
| CLOSING | new roots/entry commitments rejected; old exact work may settle/transfer cleanup children |
| QUIESCENT_RESERVED | closed admission, no root/step/call/uncertainty; one exact reservation issued |
| CLOSED_UNAVAILABLE | invalidated/finished reservation; legacy stays closed |

`beginExclusion` is one-shot. The close linearization is the locked LEGACY_ALLOWED→CLOSING transition. Duplicate close never mints an identity. Initial root kinds are G4_CHAIN and ORDINARY_LAUNCH. Finite step stages are G4_AROUND_SEARCH→G4_FIRST_FACTORY→G4_BASELINE_ROUTE→G4_SECOND_FACTORY→G4_FINAL_DIAGNOSTIC and ORDINARY_WORKER→ORDINARY_ROUTE→ORDINARY_GUIDANCE_EFFECT. Initial step registration is one-shot and occurs before fake work submission. Child transfer validates the stage and inserts all child steps under the same lock before retiring the parent. A claimed/queued step is single-use; an unsubmitted step may retire only with explicit proven-not-escaped test evidence. Ambiguous escaped work is marked permanently uncertain.

`commitLegacyEntry` checks live exact root/claimed stage/kind/state and atomically replaces the step with an ENTERING CallRecord. This is the *entry commitment* linearization point. If the CPU is preempted before the lexical future SDK invocation, the record still blocks reservation. Close winning first forbids commit. Existing committed calls may begin after close, but block every reservation until exact settlement; no newly committed entry occurs in the reserved interval. No callable/Boolean permit is returned.

Call phases distinguish ENTERING, IN_FLIGHT, normal invocation return, one-shot terminal callback claim, callback handler/child transfer, and UNCERTAIN. Normal return alone does not settle. A synchronous callback can finish its handler before invocation return; the call remains outstanding. The test realm explicitly claims terminal evidence; **that simulated event is no production KNSDK terminal evidence.** Throw/no callback/contradictory or ambiguous escape marks uncertainty and prevents reservation. No timeout, Activity destruction or launch supersession clears it. `tryReserve` performs exact exclusion validation, zero active root/step/call check, no-ever-uncertain check, and one opaque reservation publication in one lock. A separate diagnostic never authorizes. Reservation invalidation moves to CLOSED_UNAVAILABLE; there is no reopen/reset API. Process replacement creates new identities and no carried B authorization. Host recreation retains the process owner.

This object contains no B arm API, readiness issuer, profile/active-A authority or callable SDK invoker. The reservation proves only the source-level closed/quiescent lineage under fake terminal events. Separate existing B once gate and later trusted readiness/profile/permit remain necessary. Ordinary route/guide effect steps must retire before reservation because they can replace A; a completed reservation still does not certify settled observed A.

## Offline scenario mapping

Exactly 27 new focused `@Test` methods include all 26 D-142 matrix rows and one structural field test:

| D-142 case | D-143 deterministic test |
|---|---|
| 1 | g4FirstEnteredBlocksUntilTerminalReturnAndRootRetirement |
| 2 | pendingSearchAfterCloseCannotEnterFirstFactory |
| 3 | g4LateFirstCallbackAndRouteCannotEnterSecond |
| 4 | precloseSecondCommitBlocksIndependently |
| 5 | queuedOrdinaryWorkerAfterCloseRefusesEntry |
| 6 | supersededOrdinaryLaunchCannotSettleEnteredCall |
| 7 | overlappingG4AndOrdinaryRequireBothRoots |
| 8 | allMultipleG4AndOrdinaryRootsTracked |
| 9 | lastSettlementIsSerializedWithReservation |
| 10 | noNewRootOrEntryAfterClose |
| 11 | finalEntryVersusCloseHasOnlyTwoLinearizations |
| 12 | reservationBeforeAndAfterSettlementIssuesOnce |
| 13 | fakeActivityRecreationRetainsProcessOwner |
| 14 | freshProcessRejectsAllOldTokenClasses |
| 15 | duplicateAndLateCallbacksNeverMintAnotherChild |
| 16 | lostSearchWorkerAndRouteBlockWithoutTimeoutRelease |
| 17 | coordinatorExposesNoBArmFunctionOrCallablePermit |
| 18 | reservationAloneHasNoBReadinessOrInvocationCapability |
| 19 | precloseCommitPreemptedBeforeInvocationBlocks |
| 20 | synchronousCallbackBeforeReturnAndChildTransferBlocks |
| 21 | invocationThrowNoCallbackOrContradictoryCompletionBlocksForever |
| 22 | callbackParentToRouteChildTransferCannotProduceZeroGap |
| 23 | wrongRootStageProcessAndDoubleFinishDoNotMutateOtherWork |
| 24 | ordinaryRouteAndGuidanceEffectRemainOutstanding |
| 25 | failureAfterReservationNeverReopensLegacy |
| 26 | provenNotSubmittedRetiresButAmbiguousEscapeStaysBlocking |
| structural | structuralFieldsAndAuthorityRemainSdkFree |

Fake invocation counts use `AtomicInteger` in test code after successful commitment/start; the coordinator never invokes a factory. The competition test uses a latch and two real threads over 50 rounds. Counts/identities, not UI text, establish its assertions. Source `@Test` inventory: 385 preserved Android annotations +27 new =412 Android annotations; unrelated Fuel45 remain excluded, so relevant367 =340 preserved+27 new. These inventory counts combined with the aggregate Android unit PASS are not a testcase-by-testcase CI transcript.

Static scan of all29 pre-D-143 Android production Kotlin files plus the new coordinator: coordinator product callers0, MainActivity references0, KNApplication references0, BOnlyRealFactoryBridge references0, BOnlyExperimentGate references0. Factory expressions remain MainActivity legacy3, dormant bridge1, total4. The coordinator itself contains zero Android/KNSDK/KNTrip/KNPOI/KNError imports/references. No current three-site source boundary crosses it; app-wide once remains **OPEN / NOT ENFORCED**.

## Exact implementation-head CI

[Run 36034852458](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36034852458), job107752252570, head `1a9da3722c6c39f1a382aa09a9cda7f993666b7d`:

| Stage | Result |
|---|---|
| Model interpreter contracts | 479/0 PASS |
| Android unit `:app:testDebugUnitTest` | PASS |
| Debug APK build `:app:assembleDebug` | PASS |
| Artifact upload | FAIL — GitHub artifact storage quota |
| Overall workflow | FAILURE |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** No quota remediation, new build run or real SDK test is claimed. D-140 original baseline remains run36028482022/job107730950860, implementation `34f3a0855563419915e703c6fdc952f90c86a441`, model479/0, Android unit PASS, debug PASS, artifact quota FAIL, overall FAILURE.

F1–F5 retain established bounded closures. Product/runtime B-only caller0; production readiness issuer0; production B permit issuer0; app-wide once OPEN/NOT ENFORCED; actual SDK quiescence/cancellation UNKNOWN; real SDK characterization NONE; call authorization NO. VersionName0.5.21/versionCode50; MASTER/PHASE v1.5; G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF. Current S/synthetic S/physical SDK evidence are not required for the next audit.

Stage B changes only this provenance plus `ASRA_CURRENT_HANDOFF.md`, `ASRA_TEST_STATUS.md` and `PHASE_5_FUEL_DETOUR_CONTRACT.md`; no source/test changes or CI rerun after this docs-only commit.

### NEXT EXACT TASK

**GPT-6 Astra / Medium — post-D-143 dormant exclusion/quiescence coordinator DESIGN / EVIDENCE AUDIT ONLY.** Independently judge the state model, 26-case evidence, any concrete D-143 defect and the one smallest next prerequisite (potential three-site production integration shape/evidence). Do not integrate runtime sites or authorize real SDK execution in that audit.
