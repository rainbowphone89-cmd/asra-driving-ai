# D251 — Post-D250 exact installed-proxy recovery / six-slot cleanup custody independent audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: independent source/test/CI evidence audit and documentation only. Source edits0, test edits0, Gradle edits0, test/build executions0, CI reruns0. No entry implementation or activation.

## 1. Verdict and immutable authority

**Verdict A bounded; residual D250 blocker NO. Exact installed-proxy recovery / six-slot cleanup custody prerequisite CLOSED bounded.** D250 implements D249's parked freshness → unanimous physical recovery → exact no-entry ownership → detach/revoked gate → existing own-only cleanup contract. No smaller prerequisite was identified before the next entry design/evidence audit. This does not authorize entry implementation.

Remote main was independently verified as `e26da6cbf59bd165357c7631c9d359f54dfbb459` before work. Reads were pinned to that immutable closeout, with direct GitHub comparisons against:
- D249 input: `e3c59540b3e9fe51b09043c84a9e509ee0909346`.
- Initial D250 implementation: `238b00a42e9cea361e21667a8ea3cf20b74e0e4f`.
- Final D250 implementation: `047dd74895133824e51893c5169665adddfba612`.
- D250 closeout: `e26da6cbf59bd165357c7631c9d359f54dfbb459`.

Read current handoff top, D250 provenance, D249 contract, targeted D241 remaining entry requirements, pinned source and full HostIngress/SDK SlotPort test files. Retrieved final run/job/log independently. No old whole-history reread or new SDK binary execution. Recursive tree was not truncated and contained no AGENTS.md; inventoried all 44 src/main Kotlin files (no Java) for recovery callers, proxy construction and retained recovery state.

## 2. Exact diff and test preservation

D249 → final implementation has exactly five files:

| File | Added | Deleted |
| --- | ---: | ---: |
| MainActivity.kt | 11 | 0 |
| action/LegacyGuidanceHostIngress.kt | 68 | 0 |
| action/LegacyGuidanceSdkSlotPort.kt | 35 | 0 |
| tests/LegacyGuidanceHostIngressTest.kt | 263 | 0 |
| tests/LegacyGuidanceSdkSlotPortTest.kt | 101 | 0 |

Production paths are under app/android/app/src/main/kotlin/com/rainbowphone89/asra; test paths under corresponding src/test/kotlin/com/rainbowphone89/asra/action. C/E/Proxy/Slots/H/O/F/KNApplication/Gradle were unchanged. MainActivity's only delta is one import and two OriginalAPort delegations; prior custody is untouched.

Initial → final is exactly HostIngressTest +1/-1:
`assertEquals(changed.ordinal + 1, f.recoveryReads)` becomes
`assertEquals(maxOf(2, changed.ordinal + 1), f.recoveryReads)`.
When STATE is foreign, read1 nominates it; LOCATION/read2 discovers mismatch. Production was not relaxed or changed. Initial SHA's failed new assertion is not PASS evidence. Final → closeout contains exactly the D250 provenance plus three authoritative document prefixes.

Direct old/final test-method text comparison establishes:

| Suite | Old | Exact preserved | Modified / removed | New | Final |
| --- | ---: | ---: | --- | ---: | ---: |
| HostIngress | 34 | 34 | 0 / 0 | 17 | 51 |
| SDK SlotPort | 6 | 6 | 0 / 0 | 6 | 12 |
| Proxy | 4 | whole file unchanged | 0 / 0 | 0 | 4 |
| Slots | 19 | whole file unchanged | 0 / 0 | 0 | 19 |

Total **86 source @Test annotations**, including four expression-bodied Slots tests. This is not a separately enumerated successful CI class count.

## 3. Physical recovery and raw custody

HI28–41 adds sealed InstalledDelegateRecoveryRead.Value(value: Any?) versus Failed, plus exactly two named synchronous OriginalAPort methods: readInstalledDelegateForRecovery and makeExactRecoveredCleanupPort. HI remains SDK-free. Physical null is a successful read result but cannot establish recovery; ordinary Exception is Failed. No generic raw guidance getter was introduced.

SDK helper in LegacyGuidanceSdkSlotPort.kt checks real Looper main lane before physical access, requires the supplied original G to be KNGuidance, and reads exactly one typed property per call:

| E.Slot | Actual SDK field |
| --- | --- |
| STATE | guideStateDelegate |
| LOCATION | locationGuideDelegate |
| ROUTE | routeGuideDelegate |
| SAFETY | safetyGuideDelegate |
| VOICE | voiceGuideDelegate |
| CITS | citsGuideDelegate |

Off-lane reads return Failed; factory returns null; no posting/fallback. Factory requires actual LegacyGuidanceDelegateProxy, !detached, candidate.binding === exact binding, candidate.proxyKey === endpoint key and key.binding === binding. It builds the existing SDK SlotPort from supplied original G and the recovered object, with no getter/setter/new proxy.

HI295–325 reuses unchanged D247 facts: same live capsule, !detached, no inherited O monitor, original lane, exact sealed PREPARED C, E installed/armed/not revoked/no cleanup failure/no loss/UNCLAIMED/NOT_STARTED, exact H claim/current host and H→O pending original trip, current L/V, original pair/publication and parent. Complete freshness brackets every getter. Parent/local port seams are followed by repeated core/pending checks; final exact H→O read closes the final local seam. No producer-scope revival or options copy.

All six values must be nonnull and reference-identical. A null, Failed, mismatch or lost freshness stops before the next physical read; zero prefix cleanup and no majority election. Two different physical objects fail even if their markers could match. Six unanimous values then pass factory freshness, returned port.binding/key/key.binding and matchesOriginal(c.guidance), followed by final complete freshness. Trusted real port marker getters are app-owned field-derived operations. These are observations, not an atomic snapshot or freshness lease.

Only invocation locals hold candidate and recovered port. Source delta and field inventories of HI/RawCapsule/WeakIngress/M/OriginalPair/C/E show no added durable recovery proxy/port/G cache; existing private capsule G custody is unchanged. Raw G crosses only named synchronous trusted OriginalAPort operations. No sharedGuidance fallback or reacquisition. Production inventory finds one existing Proxy construction at M1336 and only the private orchestrator definition at HI332 (production callers0). D250 adds zero Proxy constructors.

Full same-ingress p2 limitation is explicit: replacing all six fields with another Proxy from the same WeakIngress passes structural binding/key authentication. Real typed test demonstrates acceptance. Historical p1 cannot be inferred from these reads. Current one-constructor/one-publication app invariant bounds the proof; arbitrary new writers invalidate it.

## 4. Ownership, detach return value and cleanup

HI332–348 is private and dormant. Capsule-null, inherited O monitor, or wrong original lane returns before recovery, C.disarm and detach. Source early order proves no H/slot operation under inherited O in this boundary.

Recovery failure does not prohibit deliberate denial. On correct lane without inherited O, the orchestrator still attempts exact C.disarm. A true result means the exact current PREPARED attempt was undisarmed and this invocation wins no-entry; it detaches and latches C.cleanupFailed because no authenticated port exists. It clears no prefix, fabricates no E outcomes and does not claim reclamation. A false disarm returns immediately with no invocation-owned detach/revoke/publication drop/cleanup/failure latch.

**C.disarm(true), not diagnostic PREPARED or a freshness Boolean, is the ownership point.** Existing C.disarm and C.enter serialize on the same private C lock. Enter first sets CONSUMED, making disarm false; winner remains untouched by this invocation. Disarm first makes later enter false. No new C API. HI339→341 contains no SDK getter, OriginalAPort callback, parent or H/O call before detach(PRE_ENTRY_FAILURE).

### Critical detach=false verdict: safe within the bounded contract

Source: HI339–347; HI388–402 detach; C125–152 disarm/cleanupFailed/enter; existing Slots.cleanup and SDK SlotPort.clearOwn. D249 section5 explicitly allows completed local recovery plus already-owned no-entry denial to survive capsule clearing.

Schedule:
1. Full authenticated local recovery completes.
2. This invocation wins exact C.disarm; future enter on that attempt is denied.
3. Another actor wins the same endpoint's detached CAS before this invocation's detach.
4. This invocation's detach returns false. That Boolean reports transition ownership, not loss of its already-won no-entry decision.
5. If exact E.revoked is true, the authenticated local port remains a valid own-removal capability; unchanged cleanup rereads actual fields. It cannot install, enter, transfer identity or settle C.
6. If the other actor is paused before revoke, E.revoked is false: C.cleanupFailed is latched, null returned, slot cleanup0. If the other actor used HOST/LINEAGE/VIEW/CLAIM detach, those branches set loss and do not themselves revoke E; the same gate conservatively refuses unless E has independently been revoked.

Thus detach=true is not additionally required. E.revoked alone would be insufficient without the prior exact disarm win and authenticated same-invocation port; all three conditions are present here. Even if another detacher has revoked E but has not yet cleared the capsule/publication, detached already denies ingress and C is disarmed; own-only removal creates no entry authority. No claim of guaranteed completion by the competing actor. This precise race is source-reasoned, not a newly executed deterministic test.

SDK SlotPort.clearOwn checks main lane and actual(slot) === fixed proxy and permits detached proxy identity. setOwn checks !detached and refuses reinstall. D250 recovery/cleanup calls setOwn0, Slots.install0, Slots.arm0.

Existing Slots.cleanup is unchanged: exact binding/key.binding and revoked E gate; first read, reread for EXACT_OWN, clearOwn's physical identity check, post-clear read; per-slot failures do not stop the six-slot sweep. Foreign observed at these checks is preserved. This is check-then-clear under pinned field-only/main-lane assumptions, not CAS against arbitrary concurrent or reentrant writers.

allClean means six-slot physical sweep evidence only, with existing sticky E failure also vetoing success. C remains PREPARED/disarmed. D250 calls no C.cleanupSucceeded, noEntryCleanupReceipt, recordOriginalLaunchCleaned, recordProducersRetired, H.fail, O fail or root settlement. Unclean latches C.cleanupFailed; later null cannot reset debt or forge a receipt. FREE0.

## 5. Actual new-test assertions and their limits

All 17 HostIngress tests were read, including fixtures and assertions:

| Test suffix (recovery…) | Evidence |
| --- | --- |
| UnanimousSixAndOwnedCleanupKeepCPrepared | reads6/port1, six null outcomes, detached/revoked, C PREPARED/disarmed, reuse false, no receipt, later enter false |
| NullAtEachPositionNeverUsesPrefixForCleanup | all6 positions; reads ordinal+1; port0/clear0, other fields retained, owned denial/debt |
| ForeignAtEachPositionNeverElectsMajority | all6 positions; reads maxOf(2,ordinal+1); port0/clear0; foreign retained; debt |
| TwoSameDomainPhysicalIdentitiesStillFails | different Any in CITS; six reads, port0/clear0/debt; fake identity test, not two actual typed proxies |
| GetterFailureAtEachPositionStopsWithoutPrefixCleanup | all6 positions return Failed; no next read, port0/clear0; actual SDK throw separately tested |
| CoreLossAfterGetterStopsNextGetterAndPreservesPrefix | first getter induces C/O/H/L/V/local/parent losses; read1, port0/clear0, no consumed state |
| CallbackOwnedDetachStopsWithoutReacquisition | PREPARED callback detaches during first getter; read1, port0/clear0, publication null |
| ConsumedWinnerDuringGetterIsNeverDetachedByBoundary | test-only enter in first getter; CONSUMED, no detach/revoke/clear, publication retained |
| EnterWinsAtFactoryBeforeDisarmKeepsWinner | six reads then enter in factory hook; CONSUMED winner preserved; not an injected seam after final freshness |
| DenialWinsBeforeLaterEnter | clean sweep then later enter false; disarmed, not consumed |
| RejectsOffLaneWithoutOwnerMutationOrPhysicalRead | fake lane false; read0/port0/clear0, no disarm/detach |
| RejectsInheritedObserverMonitorBeforeHOrSlots | synchronized O; H diagnostic unchanged, read0/no disarm/detach; source proves early H avoidance |
| CannotReopenAlreadyLostCapsule | detach first; reads0/port0/clear0, installed fields remain |
| PreservesForeignReplacementDuringCleanupAndLatchesDebt | first ROUTE cleanup-read hook (counter incremented before hook) replaces field; foreign survives, ROUTE clears0, others null, six outcomes/debt |
| CleanupGetterThrowSweepsOtherSlotsAndKeepsDebt | first LOCATION cleanup read throws; LOCATION own remains, STATE/CITS null, six outcomes/debt |
| CleanupClearThrowSweepsOtherSlotsAndKeepsDebt | SAFETY clear hook throws before write; SAFETY remains, CITS clears, six outcomes/C PREPARED/debt |
| OwnsNoDurableProxyOrGuidanceCache | selected HI field type names and WeakIngress proxy field scan; does not alone exclude Any caches or all M/C/E fields |

All six SDK additions were read:
- recoveryReadsSixRealTypedFieldsAndBuildsExactPort: actual six typed accessors via Mockito CALLS_REAL_METHODS; recovered exact markers/G and EXACT_OWN reads.
- recoveryDistinguishesPhysicalNullFromGetterFailure: Value(null) distinct from Failed on actual STATE getter throw.
- recoveryOffLaneReadsZeroSdkAndCannotCreatePort: real worker thread, Failed/null and Mockito.verifyNoInteractions(G).
- recoveryFactoryRejectsWrongTypesBindingKeyAndDetachedProxy: G/candidate type, binding/key, detached rejection and positive exact case.
- recoveryCannotHistoricallySeparateSixSameIngressReplacementProxy: actual p1 then p2 in all six fields; p2 accepted, documenting the limitation.
- recoveryRealPortCannotReinstallAfterDetachButCanClearOwn: recovered port before detach, setOwn throws after detach, exact STATE clear succeeds.

Evidence precision: HI fake off-lane is supplemented by SDK worker evidence; fake two-identity test plus explicit source !== and SDK same-ingress p2 test support the bounded identity conclusion. Reflection is supplemented by source field/delta inventory. Factory-hook enter occurs before post-factory freshness, not exactly in the last-check/disarm gap; C lock semantics establish that gap's winner rule. No exact detach=false race test, full real-device lifecycle test, exhaustive all-position real getter exception/reentry matrix, or all cleanup replacement timing combination is claimed. The requested deterministic slice and source proof support Verdict A; wider D249 illustrative test suggestions are not relabeled as executed coverage.

## 6. Final exact-head CI evidence

[Run36433923385 / job108966832359 / attempt1](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36433923385/job/108966832359), fetched independently, head and checkout both `047dd74895133824e51893c5169665adddfba612`.

| Gate | Result / log evidence (UTC) |
| --- | --- |
| Checkout | exact SHA printed 14:10:12 |
| Model interpreter | tests479/pass479/fail0 at 14:10:15 |
| compileDebugKotlin | executed at 14:11:44; unit step successful |
| compileDebugUnitTestKotlin | executed at 14:12:39; unit step successful |
| testDebugUnitTest | executed at 14:13:00; BUILD SUCCESSFUL in 2m11s |
| assembleDebug | executed at 14:13:33; BUILD SUCCESSFUL in 32s |
| Upload debug APK | FAILED at 14:13:34: Failed to CreateArtifact: Artifact storage quota has been hit |
| Job/workflow | FAILURE |

Canonical: **SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.** No rerun. No initial failed-run PASS mixing. No claim of a downloadable uploaded APK or newly executed tests in D251.

## 7. Remaining entry chain and product gates

D241's missing parked observation, exact options and proxy cleanup prerequisites have since been bounded by D242/D247/D248/D249/D250/D251. They do not compose themselves into an entry wrapper. Reassessed D241's remaining integration contract and selected one combined DESIGN / EVIDENCE AUDIT ONLY task below; implementation remains unauthorized.

That next audit must cover:
- final same-stack D247 revalidation, exact D242 pending route options and canonical KNRoutePriority conversion on the pinned SDK (no alias/default/case folding);
- exact original mode INIT versus NEW and original view/trip/G use, with no raw resolver or substitution;
- exact C.enter linearization after all seams, then zero app-owned external seam before the selected vendor expression using fixed locals;
- callback before vendor return, exact FIRST association and retained consumed history;
- NORMAL_RETURN versus AMBIGUOUS_THROW, including callback-then-throw; no rollback after enter;
- D250 no-entry denial/cleanup before enter; post-entry errors must not reuse that PREPARED cleanup authority;
- NEW's SDK-internal deferred route callback reads mutable view guidance/options: prove exact initialized view and state lifetime or keep NEW denied. INIT is not a guarantee that START occurs. D241 binary observations are inherited evidence, not newly executed vendor behavior;
- all-writer mediation and product activation as separate open gates.

No production C.enter call exists in inventoried src/main. D250 adds INIT/NEW calls0, FIRST integration0, C FREE0. Existing legacy vendor calls are not claimed absent. M4562–4567 still directly assigns all six delegates to MainActivity; writer mediation OPEN.

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. No custody changes outside the two M delegations/import.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Verdict A does not prove production caller integration, C.enter integration, vendor INIT/NEW, FIRST integration, entry-path typed priority conversion, all-writer mediation, arbitrary concurrent writer safety, full H/O/root cleanup, C FREE, real device/vendor lifecycle, clean production baseline or real-call authorization.

## 8. Documentation and one next task

Only this audit and minimum top prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md change. Historical document contents are preserved. Documentation commit uses [skip ci]. Concrete documentation SHA and remote-main verification are reported after publication, avoiding self-embedding.

Exactly one NEXT EXACT TASK:

**ARMED/PREPARED ENDPOINT / EXACT C.ENTER + VENDOR INIT/NEW ENTRY / SYNCHRONOUS FIRST-START INTEGRATION PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY**

Selected, not started. STOP.
