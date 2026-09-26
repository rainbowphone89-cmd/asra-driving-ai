# D191 — Dormant process SDK init mediation support provenance

Date: 2026-09-27 KST. GPT-6 Sol / Medium. One dormant source/test implementation slice.

## 1. Result and exact source scope

**Implementation PASS bounded by source, deterministic fake tests and exact-head CI unit+compile evidence.** Input remote main matched `7e0aef08600b4f57461d1c4f0e2438ce6fae8e28`; parents verified:
`b6d89545596d9cdde515deaa6416dfa695049f7a → 0ebf4489ea7b6f1e1226f1f757ebb5706b6999eb → 20e730ff250318f48a137195585a505d53ffd5a2 → 7e0aef08600b4f57461d1c4f0e2438ce6fae8e28`.
D190 changed exactly its audit and three authoritative handoff/status/Fuel prefixes. Mandatory documents and Holder/Settlement source/test, M/A seams read in specified order. No AGENTS.md in input tree.

Implementation commit `40c1e34a3752fb94862be3270dc61159ce8e695a` has exactly two added files:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitMediationSupport.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkInitMediationSupportTest.kt`

Untruncated tree comparison confirms every preexisting blob, especially Holder/Settlement source/tests, MainActivity, KNApplication, C/E/H/O/F, adapter/B/workflow/model/version, byte-identical. No production holder/support instance or SDK call. Exact implementation commit triggers Android Foundation by source path.

## 2. D190 API and source proof

| Surface | Concrete implementation and boundary |
|---|---|
| Support | One private fixed `LegacySdkLineageHolder` field only. No monitor, mutable state, registry/history/queue, callbacks, SDK/Android/host references. |
| `ensure()` | One `holder.ensureLineageOrAdmit()` call and exhaustive direct mapping. Current carries exact L; Admitted constructs one Admission with private exact R; Blocked object payload0. No read/admit fallback, inspect, loop or retry. |
| Atomic-to-Admission gap | Holder has released its lock, but R has not escaped; other ensures block on pending. A fatal allocation failure can strand pending R and fails closed. No rollback/reset. |
| Multiple supports | Same Holder serializes fresh admissions; exactly one Admitted and others Blocked absent intervening completion. No support singleton needed. |
| Admission | Non-inner nested class, exactly Holder, private R, monitor, phase. Initial PRE_ENTRY. inspect returns phase only. |
| `closeNoEntry()` | Only PRE_ENTRY. Under monitor, sets HOLDER_REFUSED fallback before exact `holder.completeFailure(R)`; accepted→CLOSED_NO_ENTRY/CLOSED, refused→HOLDER_REFUSED. All later calls REFUSED and Holder call0. No other mutation/fallback. Caller must prove vendor0 and no escaped completion. |
| `openInvocation()` | Same monitor, PRE_ENTRY only. Constructs S→CompletionPort→Invocation→Opened, then publishes INVOCATION_OPENED, returning result after lock release. Refused path constructs nothing; no Holder call. Two opens one winner, close/open one winner. Fatal allocation has no transactional recovery. |
| Invocation | Exactly private S and immutable port. Returned/thrown/inspect delegate directly to S, returning existing EventResult/Diagnostic. No Admission/Holder/lineage cache or new reducer. |
| CompletionPort | One private S only; success/failure directly call S.recordCompletion(SUCCESS/FAILURE), returning original EventResult. No Invocation back-reference. |
| Operational exposure | No raw R/S getter/result, SDK call, function-taking invocation API, host delivery, error payload, active reinit, retirement callback, timer, timeout or retry. Internal assembly constructors remain a trusted same-module seam, not cryptographic isolation. |
| Lock graph | ensure Holder.lock alone; Admission.inspect/open Admission.monitor; close Admission.monitor→Holder.lock; port/invocation S.monitor→Holder.lock for exact commits. No inverse edge/cycle and no external expression inside support. |
| Retention graph | Support→Holder; Admission→Holder/R/monitor/phase; Invocation→S/Port; Port→S; S→Holder/R/monitor/state. No reverse registry or Activity/Context/SDK/O/H/C/E/F graph. Constant-sized per handle, not a bound on vendor-retained closures. |

Private custody remains an explicit placement premise: no legitimate supported actor can stale R before open except Admission.closeNoEntry, which shares the open monitor. Thus matchesPending prerequisite NO; a standalone read would race the call. Deliberate same-module bypass can stale R: close reports HOLDER_REFUSED or stale-open's later S commit reports HOLDER_REFUSED, preserving newer R. This does **not** prove a vendor call safe under bypass. Future structural scan must restrict production atomic caller to support, Holder direct completion to support/S and no unrelated S/handle construction. The production support source introduces the only dormant atomic API/Settlement constructor caller; actual M/A product callers remain0.

External expression/catch is test-only composition, not a production adapter: prepare fallible work before open; read already-created port and trivially capture it; enter vendor outside core locks; narrow catch covers external expression and synchronous minimal port calls; after normal return `recordReturned()` outside catch. Entered throw reports `recordThrown()`, never no-entry failure. Test-only injected report exception is not reclassified as vendor throw. No ordinary recoverable operation is required post-open/pre-vendor; fatal VM/resource failures have no rollback guarantee.

Synchronous success/failure stage pending until normal return; completion followed by throw commits uncertainty; return without callback waits pending; worker completion after return commits process result without host dependency. Host death/stale host cannot gate process settlement and only later separately eligible delivery may be rejected. Callback fixture captures port alone. No automatic host delivery or A→B notification is promised. Existing S terminal/late-event diagnostics are returned unchanged.

## 3. D190 T1–T52 evidence map

New source contains **34 @Test methods**, grouped by assertions below. The listed `@Test` bodies and source proof together cover every case group; a row does not claim one test per T number. Deliberate bypass tests use isolated Holder raw R and trusted internal assembly, never an operational getter. Exact constructor counts/zero Holder calls are supported by source branch proof plus result/state assertions, not production instrumentation.

| D190 groups | Test method(s) or source proof |
|---|---|
|T1–T2|freshAndPendingEnsureMapAtomicDecisionWithoutFallback|
|T3|healthyCurrentIsExactSnapshotAndNeverAdmits|
|T4–T5|uncertainBlocksAndConfirmedFailureAllowsIndependentFreshEnsure|
|T6|successEnsureBothOrdersAndActualRaceNeverAdmit|
|T7|twoSupportsShareOneHolderWithoutSupportGate|
|T8|heldCurrentSnapshotRequiresRecheckAfterExplicitLegacyInvalidation|
|T9–T11, T20|closeIsExactOnceTerminalAndLaterEnsureIsIndependent|
|T12|deliberateStaleCloseBecomesTerminalHolderRefusedWithoutDamagingNewRequest|
|T13–T15, T19|oneOpenTransfersCustodyAndRefusesAllOtherDecisions|
|T16–T17|closeFirstAndOpenFirstAreDeterministicallyExclusive; actualCloseOpenRaceChoosesOnePathAndNoDoubleCustody|
|T18|actualTwoOpenRacePublishesOneFacadeOnly|
|T21–T22, T24|successStagesThenReturnCommitsExactLineageAndSharedPort|
|T23, T25|failureStagesAndReturnCommitsOnlyAfterVendorReturns|
|T26, T50|stagedEitherCandidateThenThrowRemainsAbsorbingUncertainty; uncertaintyEnsureBothOrdersStayBlocked|
|T27–T28|returnWithoutCallbackWaitsAndLaterWorkerCommitsIndependently|
|T29|fakeSynchronousSuccessStagesInsideExternalCallAndCommitsAfterReturn|
|T30|fakeSynchronousFailureCannotAdmitUntilNormalReturn|
|T31, T37–T38|fakeCompletionThenVendorThrowRecordsUncertainty; hostDeathDoesNotAffectProcessAndRejectedHostDeliveryCannotGateIt|
|T32|externalFakeReentersSupportWhileNoAdmissionOrHolderLockIsHeld + source call graph|
|T33|fakeThrowOnlyAndLaterCompletionCannotPublish|
|T34|returnedReportFailureInTestOnlyDriverIsOutsideExternalCatch|
|T35|preparationFailureClosesBeforeOpenWithVendorCountZero|
|T36|postOpenPreVendorCannotUseNoEntryClose|
|T39|portOnlyCallbackFixtureRetainsPortWithoutHostOrInvocation|
|T40–T45|reflectionConstrainsFieldsAndNoRawOperationalGetters + source fields/methods|
|T46–T47|currentAndBlockedBranchesNeverEnterFakeVendor|
|T48|deliberateStaleOpenLaterRefusesExactCommitAndPreservesNewerRequest|
|T49|failureStagesAndReturnCommitsOnlyAfterVendorReturns; failureEnsureBothOrdersAndActualRaceHaveOneNewAdmissionAtMost|
|T51|lateEventsRemainSettlementDiagnosticsOnly|
|T52|race helper + twoSupports/closeOpen/twoOpen/closeEnsure/successEnsure/failureEnsure/reentrant tests|

Additional structural evidence: support classes have only the fields enumerated in §2; no Android/Kakao/host import, no function-typed production API, no raw R/S operational getter and no collection/counter. Reflection checks instance field types and method signatures but is not treated as a complete transitive-graph proof. T39 inspects a test closure capture; it is not production GC proof.

Concurrency helper uses two ready workers, go latch, attempted/completed counters, per-worker non-null result slots, propagated Throwable, failing timeouts, bounded join and no live worker/no sleeps. Two-support, close/open, two-open, close/ensure, success/ensure, failure/ensure and reentrant port fake use this helper. Deterministic both orders supplement actual races; one uncontrolled race is never credited as observing both orders. Worker after-return test has bounded join and non-null result.

## 4. Static counts and product state after implementation

Holder27, Settlement27, helper18, O24, H42, C46, E36, C/E82 unchanged. Support **34**. Android **702** (668+34), relevant **657** (623+34), unrelated Fuel **45**. These are static `@Test` annotations, independent of CI execution.

| Structural/product surface | After D191 implementation |
|---|---|
| Holder/atomic | exists; `ensureLineageOrAdmit` has exactly one dormant support-source caller, actual M/A product callers0, production Holder instance0 |
| S | exists; constructor has exactly one dormant support-source caller, actual M/A product callers0 |
| Support | class exists, actual app product caller0; M/A support/Holder/S refs0 |
| C/E/F product callers, HostIngress/proxy | 0/0/0, 0/0 |
| raw callbacks/setters, INIT/NEW, direct starts | 17/6, 1/1, 0/0 |
| factories | M3 + dormant B1 =4 |
| ownership/no-reuse | UNKNOWN_BASELINE / NOT ENFORCED |
| app-wide once / SDK idle | OPEN / NOT ENFORCED; NOT PROVEN |
| real-call authorization | NO |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch, Fuel, version | false, OFF, 0.5.21/code50 |

M SDK init remains the original sdkInitialized guard and raw callback/UI/attachment path; A only installs SDK/termination. D182 §8 lifecycle/view/start/delegate/C/E/endpoint/V retirement remains binding for product enablement. No active reinit or host authority follows from this dormant support.

## 5. Verification and closeout

Local focused, relevant, full Android unit and debug build: **NOT RUN**; workspace has Java but no Gradle installation/Android SDK and no local repository build environment. Source-shape/manual proof is not reported as a local test PASS.

Exact-head [run 36260563898](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36260563898), job 108455429752, checkout `40c1e34a3752fb94862be3270dc61159ce8e695a`, verified in decoded job log: model contracts479/479 PASS,0 FAIL; Android full `:app:testDebugUnitTest` PASS; `:app:assembleDebug` PASS; Upload debug APK FAIL — `Failed to CreateArtifact: Artifact storage quota has been hit`. Overall workflow FAILURE. No quota rerun.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** CI proves the exact implementation head's unit+compile, not actual SDK invocation or product placement.

Closeout changes exactly this new provenance and authoritative prefixes in `docs/ASRA_CURRENT_HANDOFF.md`, `docs/ASRA_TEST_STATUS.md`, `docs/PHASE_5_FUEL_DETOUR_CONTRACT.md`. D179–D190 historical docs, MASTER, PHASE PLAN and DECISIONS unchanged. Closeout commit uses `[skip ci]`; no CI rerun for artifact quota.

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D191 DORMANT PROCESS SDK INIT MEDIATION SUPPORT DESIGN / EVIDENCE AUDIT ONLY.** Independently audit this implementation/evidence. Do not start it or production wiring now. STOP.
