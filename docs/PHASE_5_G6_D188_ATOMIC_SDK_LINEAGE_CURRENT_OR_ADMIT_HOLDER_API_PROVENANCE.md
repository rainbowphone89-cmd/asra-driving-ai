# D188 — Atomic SDK-lineage current-or-admit holder API provenance

Date: 2026-09-27 KST. GPT-6 Sol / Medium. One bounded implementation slice.

## Result and exact source scope

**Implementation PASS bounded.** Input remote main `cd55baf61e427766d89e4d35cbd34c57d88378ee` was verified first. Ancestry: `5d8411bc6f87670ee4f02a4096158e87e7658680 → ef340ac83be94d49c949f34660614f951713cea2 → 0ad78337b24b8e3527e1104f80d527dc9e024bf6 → 10eada1b445dab1232aa3d949c662e545c7ca372 → cd55baf61e427766d89e4d35cbd34c57d88378ee`. D187 changed exactly four docs. Mandatory documents and H/HT/S/ST were read in order.

Implementation commit `b6d89545596d9cdde515deaa6416dfa695049f7a` has an untruncated exact two-file diff from input:

- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolderTest.kt`

Both exact-ref remote contents match prepared content. Existing holder source and 16 existing test bodies remain byte-identical after removing additions. Settlement source/tests and every other blob are unchanged.

## Atomic decision and compatibility

New nested `sealed class EnsureResult private constructor()` has final `Current(val lineage: Lineage)`, `Admitted(val request: InitRequest)` and singleton `Blocked`; variant constructors are internal. Disjoint non-null payloads preserve exact token references. The wrapper itself grants no authority: Current is a snapshot requiring fresh holder.matchesCurrent(L) at actual use, and Admitted is process request custody, not SDK, host, view, guidance, C FREE or HostIngress permission. Blocked contains no token or phase reason; inspect remains diagnostic.

`internal fun ensureLineageOrAdmit(): EnsureResult = synchronized(lock) { … }` acquires the existing holder private lock once. Source order: outstanding non-null→Blocked; else exact current non-null→Current(same L); else issue R, write outstanding=R and phase=PENDING, return Admitted(same R). The new method has no `current = null`, legacy admitInit call, external/user function, callback, new field/lock, SDK/Android/host/S dependency, reset, restore, force, rollback or outstanding getter. An impossible current+outstanding conflict takes the outstanding-first Blocked branch with zero mutation; no unsupported corruption state is manufactured by tests.

| Reachable state | Atomic result | Mutation |
|---|---|---|
| S0 NONE/null/null | Admitted(fresh exact R) | outstanding R and phase PENDING; current already null |
| S1 PENDING/R/null | Blocked | 0 |
| S2 UNCERTAIN/R/null | Blocked | 0 |
| S3 NONE/null/L | Current(exact L) | 0 |

Legacy admitInit retains its intentional healthy-L invalidation and explicit reinit primitive semantics. Existing completeSuccess, completeFailure, markUncertain, currentLineage, matchesCurrent, inspect, tokens, diagnostics and pending checks remain unchanged. No product explicit reinit authority is created.

All H transitions share the same lock. Success race from pending R1: atomic decision first→Blocked then L1 publishes; success first→Current(L1), never Admitted. Failure: decision first→Blocked then S0; failure first→Admitted(fresh R2). Uncertainty: both orders Blocked. Two fresh decisions without intervening completion yield one Admitted and one Blocked; repeated healthy decisions return same L, mutation0. Legacy admit after Current may stale its snapshot (fresh matchesCurrent false); legacy first leaves R2 pending so atomic decision blocks. The old separate-call currentLineage null→success L1→legacy admitInit invalidates L1 remains deliberately reproducible; the new atomic operation closes the D186 race without altering legacy behavior.

## D187 T1–T32 evidence matrix

Eleven additive @Test methods, **holder27** total (previous16). Categories are not predicted test-method counts.

| Groups | Evidence |
|---|---|
| T1–T4, T26–T27 | `atomicFreshPendingAndHealthyPreserveExactTokens`: returned R accepted by exact success; pending blocked; repeated Current same exact L, unchanged diagnostic/matchesCurrent. |
| T5–T6 | `atomicUncertaintyBlocksAndConfirmedFailureAdmitsOnlyFreshRequest`: uncertainty absorbing; confirmed failure yields distinct accepted fresh R. |
| T7 | `successPublishedBeforeAtomicDecisionReturnsExactCurrent`: actual S RETURNED_WAITING worker success publication before decision→Current exact L. |
| T8 | `atomicDecisionBeforeWorkerSuccessBlocksAndPreservesPublication`: decision Blocked, then actual S success publishes retained L. |
| T9 | `actualSuccessRaceNeverAdmitsAndLeavesExactPublishedLineage`: concurrent callable methods, only Blocked/Current, final exact L. |
| T10–T12 | `failureBothOrdersAndActualRaceHaveOnlyLegalStates`: both imposed orders plus actual H failure race; exact result/final-state pair. |
| T13–T15 | `uncertaintyBothOrdersAndActualRaceAlwaysBlock`: both imposed orders plus actual H uncertainty race; all Blocked, final UNCERTAIN. |
| T16–T17 | `twoFreshDecisionsHaveOneAdmissionAndTwoHealthyDecisionsShareLineage`: one admission/one block and two exact same-L healthy decisions. |
| T18–T20 | `legacyAdmissionStillInvalidatesSnapshotAndAtomicDecisionThenBlocks`; existing reinit and held-snapshot tests retained. |
| T21–T24 | Existing exact completion, foreign/stale/duplicate/uncertainty tests retained; new tests drive returned R through success/failure/uncertain and refuse stale R after retry. |
| T25, T28–T30 | `atomicResultShapeAndHolderStateRemainBoundedAndPure`: three disjoint types, one exact payload per variant, Blocked no payload, four holder state fields, no external/function/history/recovery API; source confirms no new lock. |
| T31 | New generic race helper: both ready, explicit go, attempted2/completed2, both non-null results, worker Throwable propagated, timeout fails, bounded joins/no alive workers, no sleep or production lock hook. |
| T32 | `originalSeparateCallCompositeRemainsUnsafeOnlyForLegacyAdmission` reproduces old composite; T7/T8 show both new ordered outcomes. |

Deterministic CountDownLatch ordering is around callable methods. Success order/race cases use actual H and S in RETURNED_WAITING. The uncontrolled race asserts its allowed set and is not used to claim both orders occurred. The historical D181 T16 fixture remains unmodified; the new race helper corrects its stimulus-accounting limitation for these new tests.

## Exact-head execution evidence

Local holder focused, holder+settlement focused, full Android unit and debug: **NOT RUN locally** (no local Gradle/Android SDK project execution environment). No local PASS claimed.

Exact implementation [CI run 36257096548](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36257096548), job `108445830491`, head/checkout `b6d89545596d9cdde515deaa6416dfa695049f7a`, attempt1: model contracts **479/479 PASS, 0 FAIL**; Android full unit **PASS**; debug build **PASS**. Artifact upload **FAIL**: `Failed to CreateArtifact: Artifact storage quota has been hit. Unable to upload any new artifacts.` Overall workflow **FAILURE**. No quota rerun.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Static counts: settlement27/helper18/O24/H42/C46/E36, C/E82; Android @Test **668**, relevant **623**, unrelated Fuel **45**. The CI unit success is not physical SDK evidence.

## Product state and stop

Only H/HT changed, so the unchanged D187 structural scan applies. Holder type and atomic API exist; holder product caller0/production instance0; settlement type exists/product caller0; mediation support class/caller0/0; MainActivity and KNApplication H/atomic/S/support refs0; C/E/F callers0/0/0; HostIngress/proxy0/0; callbacks17/setters6, INIT1/NEW_DESTINATION1, direct starts0/0, factories3+1=4. Ownership UNKNOWN_BASELINE, no-reuse NOT ENFORCED, app-wide once OPEN / NOT ENFORCED, SDK idle NOT PROVEN, real-call authorization NO. G6-ACTIVE OPEN, G6-EXEC OPEN, planning_dispatch=false, Fuel OFF, version0.5.21/code50.

Closeout changes this provenance and only the ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT prefixes. D179–D187 history, MASTER, PHASE, DECISIONS unchanged. No SDK/provider/device/APK execution, AWS/secrets, product wiring, support implementation, C/E/H/O/F/B/coordinator change or CI rerun.

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D188 ATOMIC SDK-LINEAGE CURRENT-OR-ADMIT HOLDER API DESIGN / EVIDENCE AUDIT ONLY.** Independent audit selected, not started. STOP.
