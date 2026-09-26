# D189 — Post-D188 atomic SDK-lineage current-or-admit holder API audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict, first gate and exact scope

**Verdict A. Concrete residual D188 state/authority/concurrency defect: NO within the accepted D187 contract.** The implemented operation closes D186's ordinary read-null→success-publication→legacy-admit TOCTOU. It preserves legacy invalidating admission, exact completion and absorbing uncertainty. Its disjoint result and new race evidence are sound with the bounded qualifications below. D186's atomic prerequisite is now **implementation + audit closed**; product integration is still absent.

First remote main matched `0ebf4489ea7b6f1e1226f1f757ebb5706b6999eb`. Independent commit and untruncated recursive-tree reads verify direct ancestry:

`cd55baf61e427766d89e4d35cbd34c57d88378ee → b6d89545596d9cdde515deaa6416dfa695049f7a → 0ebf4489ea7b6f1e1226f1f757ebb5706b6999eb`.

Full blob-map comparison, including additions/deletions, confirms:

| Edge | Exact changed blobs |
|---|---|
| D187→D188 implementation | Only LegacySdkLineageHolder.kt and LegacySdkLineageHolderTest.kt |
| Implementation→D188 closeout | Only D188 provenance, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT |

All other blobs are identical across those edges: settlement source/tests, MainActivity/KNApplication, C/E/H/O/F, adapter/coordinator/B, workflow, model and version. No AGENTS.md in current tree.

Mandatory reads followed MASTER→PHASE→HANDOFF→FUEL→D180→D181→D186→D187→D188→holder→holder tests→settlement→relevant settlement tests. Fresh product inventory followed. Historical decisions were not redesigned.

Anchors at exact implementation SHA (identical source at input main): **H** = `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt`; **HT** = matching src/test path; **S/ST** = adjacent LegacySdkInitInvocationSettlement source/test; **M/A** = MainActivity/KNApplication. D189 added0 tests, ran0 tests/builds/CI; all execution evidence is the independently retrieved existing D188 run.

## 2. Preservation and concrete result shape

Removing exactly H29–38 (new result documentation/type) and H63–80 (new method documentation/body) reproduces the complete pre-D188 holder text byte-for-byte. Existing admitInit, completeSuccess, completeFailure, markUncertain, currentLineage, matchesCurrent, inspect, pending, tokens, diagnostics and original four fields are unchanged. H52–61 still checks outstanding then executes **current=null at H55** before issuing a fresh invalidating request. No helper extraction or indirect call changed this behavior.

H33–37 is a sealed class with private base constructor, final plain Current/Admitted alternatives and singleton Blocked. Current has one immutable Lineage reference; Admitted has one immutable InitRequest reference; Blocked has no payload. No result can carry both R and L; no nullable dual payload, scalar generation, UUID/string identity, mutable authority field, callback, function or history. Types are nested, not inner; no implicit enclosing-holder field. The implicit visibility of nested EnsureResult is bounded by the internal containing holder; Current/Admitted constructors are internal. This meets D187's equivalent module-scoped visibility.

Same-module wrapper construction cannot forge holder state. Wrapping a fabricated or foreign L still fails H115–116's issuer/reference/outstanding check. Wrapping a fabricated R still fails H123–124's exact outstanding/PENDING check. Wrapping an already valid token does not create additional authority; the holder's state still decides acceptance. No holder API consumes EnsureResult as permission to publish/adopt/restore a token. Internal token issue helpers already existed; they construct objects but never install them in current/outstanding. No concrete authority path follows from constructor visibility.

CURRENT is a snapshot, not a lease: later legitimate invalidating admission can stale L. Fresh matchesCurrent at use and separately required effect gates remain necessary. ADMITTED means this call created the exact pending request; it is custody, not SDK/host/view/guidance/C FREE/HostIngress permission. BLOCKED has no reason or token and cannot authorize retry; inspect remains diagnostic.

## 3. Executable method and reachable states

H67–79 is one `synchronized(lock)` expression, with no unlock/relock:

1. H68: outstanding != null → Blocked, no writes.
2. H70–71: otherwise capture current in local existing; non-null → Current(existing), no writes.
3. H73–76: otherwise issue one fresh R, store that same reference in outstanding, set phase PENDING, return Admitted(same R).

Executable new body contains **no current=null**, no call to admitInit/currentLineage/inspect, no issuance helper refactor, no fallback. H73 calls only the existing fixed local token constructor. Linearization is the protected outstanding/current observation for Blocked/Current and coherent outstanding/phase publication for Admitted before release.

| State | Actual new result | Preservation / proof |
|---|---|---|
| S0 NONE/null/null | Admitted(fresh exact R) | H73 local R is both H74 stored and H76 returned; phase PENDING; current already null |
| S1 PENDING/R/null | Blocked | H68 returns before any write; original R still completes exactly |
| S2 UNCERTAIN/R/null | Blocked | Outstanding preserved; no retry/recovery; old pending predicate fails phase |
| S3 NONE/null/L | Current(exact same L) | H70/71 captures stored reference; mutation0; phase remains NONE |

D181's four reachable states remain exhaustive: new operation only adds S0→S1 or read-only selection; every legacy transition is unchanged. Outstanding-first defensively blocks hypothetical current+outstanding without mutation. This source-order proof is not a supported arbitrary-corruption contract and does not justify injecting private corrupt state in tests.

Holder state is still H43–46: one immutable lock and three mutable fields outstanding/requestPhase/current. Result type definitions add no holder ledger. No new lock/AtomicReference gate, registry, collection, queue, history, production singleton or mutable counter.

Under lock the new body only reads/writes local state and constructs fixed final token/result objects. No caller-supplied function, SDK/Android/S/H/C/E/O/F call, IO, logging, wait/post or callback. Allocation is local; no promise of transactional recovery from fatal allocation/runtime failure is added. No reset/restore/rollback/recover/force/cancel/replace/currentRequest/outstandingRequest API. Legacy admit remains a separate invalidating primitive with no current product explicit-reinit authorization.

## 4. Linearization and D186 closure

Let A be ensureLineageOrAdmit; B is the competing exact transition. Both acquire H43, so observations cannot straddle B's publication.

| Schedule | A first | B first | Verdict |
|---|---|---|---|
| Exact success of pending R1 | Blocked; B publishes L1 | B publishes L1/outstanding null; A returns Current(exact L1) | **Admitted impossible**, D186 closed |
| Exact failure of pending R1 | Blocked; B closes to S0 | B closes to S0; A admits fresh R2 | Both legal, no double outstanding |
| Exact uncertainty of pending R1 | Blocked; B retains R1/UNCERTAIN | B retains R1/UNCERTAIN; A blocks | Both Blocked, no R2 |
| Two ordinary decisions in S0 | First Admitted R1; second Blocked | Symmetric | One admission absent real completion between |
| Healthy repeated/concurrent decisions | Same exact L for each before invalidation | Same | Mutation0, no R |
| Legacy admit vs ordinary decision from healthy L | Current L; later legacy clears L/admit R2, snapshot becomes stale | Legacy clears L/admit R2; ordinary sees outstanding→Blocked | Compatible, no lease guarantee |

If a genuine completion intervenes between two fresh decisions, later result follows new state: success→Current; confirmed failure may permit a distinct R; uncertainty→Blocked. The one-admission statement is limited to no intervening completion.

Actual S completion from RETURNED_WAITING follows S59→S95–104→H82–88. S retains its own monitor while entering H; H never enters S. Thus existing settlement→holder lock relationship is unchanged and no reverse edge is introduced. H can expose L before S finishes constructing its event report, which is safe: the holder publication is the process decision, not a requirement that S return first.

Old composite currentLineage null→success publishes L→legacy admit clears L remains allowed by H113/H52. That behavior is intentional compatibility, not a residual D188 defect. Future ordinary mediation must consume the atomic result directly, without read/admit or inspect/admit fallback. Product caller0 means this contract is not yet enforced in the app.

## 5. Eleven new tests, assertions and D187 T1–T32

Fresh pre/post comparison: pre-D188 HT consists of its unchanged lines1–223 plus final class brace; D188 retains that prefix verbatim and appends helper/tests. Original16 bodies, including weak historical simultaneousAdmissionHasOneWinner, are **unchanged**. New HT274–553 contains exactly11 @Test methods; total27.

| New test / lines | Actual stimulus and assertions | D187 groups |
|---|---|---|
| atomicFreshPendingAndHealthyPreserveExactTokens,274–288 | New admission gives PENDING/false; second decision Blocked; returned R accepted by exact success; eight Current calls assertSame L/current, matches true and NONE/true; duplicate success refuses | T1–T4,T26,T27; part T21/T24 |
| atomicUncertaintyBlocksAndConfirmedFailureAdmitsOnlyFreshRequest,290–309 | Returned R accepted by markUncertain; repeated Blocked/UNCERTAIN then success/failure refuse. Separate H accepts failure of returned R, admits distinct R2, rejects stale R1 and accepts R2 | T5,T6,T22,T23,T27; stale part T24 |
| successPublishedBeforeAtomicDecisionReturnsExactCurrent,311–330 | S in RETURNED_WAITING; published latch decremented only after recordCompletion returns; decision awaits successful latch then calls atomic API; committed exact L equals Current payload and holder current/matches | T7,T26 |
| atomicDecisionBeforeWorkerSuccessBlocksAndPreservesPublication,332–348 | decided latch decremented only after atomic method returns; S success waits for that signal; result must Blocked and committed exact L becomes holder current/matches | T8 |
| actualSuccessRaceNeverAdmitsAndLeavesExactPublishedLineage,350–364 | One worker calls atomic decision; other real S success. COMMITTED L required; decision only Blocked or Current, latter assertSame L; final current exact L and matches true for both outcomes | T9 |
| failureBothOrdersAndActualRaceHaveOnlyLegalStates,366–415 | Latches impose failure-first and decision-first; first admits distinct accepted R2/PENDING, second blocks then NONE/false. Actual race checks failure true and coherent result/final state; stale R1 refuses before returned R2 success | T10–T12 |
| uncertaintyBothOrdersAndActualRaceAlwaysBlock,417–456 | Two imposed orders and one actual markUncertain race; each accepted transition and Blocked result checked, all final UNCERTAIN/false and remain Blocked | T13–T15 |
| twoFreshDecisionsHaveOneAdmissionAndTwoHealthyDecisionsShareLineage,458–478 | Two ordinary calls finish before any completion: exactly one Admitted/one Blocked. Winner R then completes once; next two decisions both Current exact L, NONE/true and matches true | T16,T17,T26,T27 |
| legacyAdmissionStillInvalidatesSnapshotAndAtomicDecisionThenBlocks,480–493 | New Current snapshot exact L; legacy admits distinct R2, old snapshot fails matches/current null; later atomic Blocked/PENDING; R2 success accepted | T18,T19; T20 regression |
| originalSeparateCallCompositeRemainsUnsafeOnlyForLegacyAdmission,495–510 | Old pending null read, exact success, legacy admit produces distinct R2/current null/old stale. Separate H success then new atomic Current preserves L | T32; T7/T8 complete both new orders |
| atomicResultShapeAndHolderStateRemainBoundedAndPure,512–553 | Reflection checks three types; exact one L/R field and no Blocked data; exact four holder fields; named dependencies/function/collection/Throwable and recovery names absent | T25,T28–T30 with source supplement |

Preserved evidence: HT18–27 exact success;38–55 foreign requests both directions;57–80 duplicate/definitive failure/retry;82–94 absorbing uncertainty;96–108 legacy reinit;110–135 stale request/no revival;137–155 snapshot and foreign lineage. These supply T20–T24 regression coverage without unnecessary duplicate methods. Existing token/holder structural tests HT165–198 supplement T25/T29.

Source supplements are explicit: zero writes follows H branches, not only finite repetitions; exact original R retention after uncertainty follows unchanged H103–109/pending, since no outstanding getter is added; T25 immutable/disjoint shape, absent scalars and effective visibility follow complete declarations; T29/T30 full dependency/recovery absence follows complete H scan beyond reflection's finite forbidden lists. T32's old publication is sequential simulation of a worker interleaving, not a separate threaded old-composite experiment. T7/T8/T9 do use real S workers. No single uncontrolled race is claimed to have sampled both lock orders.

## 6. Harness and result/final-state pairing

New HT225–261 uses ready CountDownLatch(2), go(1), two result references and atomic attempted/completed counters. Both workers count ready; go timeout throws, rather than silently skipping the call. Each fixed action is invoked once after attempted increment; completed increments only after return/result capture. Parent releases go in finally and joins each worker for at most5000ms, asserts none alive, propagates captured Throwable, requires attempted=completed=2, and requires both non-null result slots.

For gated order tests, attempted counts entry into the action, whose first step may itself await a latch. Completed2, explicit failed-await assertions and reading each action establish the intended target methods did execute before a green result. A gate timeout cannot masquerade as Blocked because it records a failure and prevents completion/result accounting. Only the first Throwable is retained; any such failure prevents success. No sleep, private lock access or production hook.

Failure-path gate waits are bounded and fail; go is always released. The helper does not promise forced cancellation of an arbitrarily deadlocked JVM thread: a worker still alive makes the test fail. This does not allow a false-green result or establish a holder defect; all production critical sections here are fixed local operations. Historical HT200–223 still lacks these counters/exception propagation and is not claimed repaired or used as proof for new races.

Pairing is strong:
- Success HT357–363 requires actual COMMITTED/non-null L, permits no Admitted, checks Current payload identity where present, and checks final exact L even when decision was Blocked.
- Failure HT403–413 requires accepted failure; Blocked pairs with NONE/false. Admitted pairs with distinct R2/PENDING/false, old R1 cannot succeed, exact returned R2 does succeed. The intentional final completion is after checking the post-race PENDING state.
- Uncertainty HT428–455 requires accepted uncertainty, Blocked in all orders, final UNCERTAIN/false; source ensures the original outstanding reference is retained.
- Fresh race HT460–469 contains no completion between decisions, then accepted winner proves custody; healthy race HT470–477 checks both exact L and final healthy state.

**Harness/result-pair verdict: sufficient bounded evidence; no false-positive schedule identified that passes these checks without the required new-method attempts.**

## 7. Counts and independently retrieved CI

Fresh inventory retrieved at input main:37 main Kotlin files;30 test-source files (29 Test.kt and fixture). Static @Test counts:

| Scope | Count |
|---|---|
| Holder / settlement / helper |27 /27 /18|
| O / H / C / E |24 /42 /46 /36|
| C+E |82|
| Android total |668|
| Unrelated Fuel |45 = FuelInputEvidence9 + FuelReachability36|
| Current relevant |623 =668−45; FuelStationEvidenceAdmission24 stays relevant|
| D189 additions/executions |0 /0|

Existing D188 [run36257096548](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36257096548), job108445830491, attempt1 independently retrieved with full decoded log:

| Evidence | Result |
|---|---|
| Run head and checkout log |Exact `b6d89545596d9cdde515deaa6416dfa695049f7a`; checkout prints SHA at16:54:02 UTC |
| Model contracts |479 tests /479 pass /0 fail |
| Android full unit |`:app:testDebugUnitTest` executed; BUILD SUCCESSFUL at16:56:15 UTC; step success |
| Debug build |`:app:assembleDebug` executed; BUILD SUCCESSFUL at16:56:42 UTC; step success |
| Artifact upload |FAIL at16:56:42 UTC, “Artifact storage quota has been hit” |
| Overall run/job |completed, FAILURE |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No local focused run exists. Job log proves full unit task success, not a separately enumerated27-holder-test report; 27/668 are source inventory. D189 performed no test/build/CI rerun, quota change, SDK/provider/device/APK execution or secret/AWS work.

## 8. Fresh product scan and physical bounds

The fresh37-file main scan finds atomic method name only at its H declaration, H type only in H/S, S type only at its own declaration, and no mediation support/HostIngress/proxy. Core-to-core C/E/F references are dormant, not product callers.

| Surface | Fresh state |
|---|---|
| Holder type / atomic method |exists /exists |
| Holder atomic product caller / production holder instance |0 /0 |
| Settlement type / product caller |exists /0 |
| Mediation support class / caller |0 /0 |
| MainActivity H/atomic/S/support refs |0 |
| KNApplication H/atomic/S/support refs |0 |
| C/E/F product callers / HostIngress / proxy |0/0/0 /0 /0 |
| Raw callbacks / Activity setters |17 /6 |
| INIT / NEW_DESTINATION / direct starts |1 /1 /0/0 |
| Factory expressions |MainActivity3 + dormant B1 =4 |
| Ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once / SDK idle |OPEN / NOT ENFORCED; NOT PROVEN |
| Real-call authorization |NO |
| G6-ACTIVE / G6-EXEC |OPEN /OPEN |
| planning_dispatch / Fuel / version |false /OFF /0.5.21 code50 |

M anchors: factories725/761/3171, setters3227–3232, NEW_DESTINATION3255/INIT3261, callbacks3291–3456. BOnlyRealFactoryBridge121 is the fourth factory. M still uses sdkInitialized and KNSDK.initializeWithAppKey1092; A still installs/logs and contains no holder construction. Build file still code50/version0.5.21.

D188 proves only ordinary current-or-admit holder selection. It does not prove KNSDK exactly-once, SDK callback thread, physical SDK idle/drain, production process-holder ownership, MainActivity mediation, HostIngress, view attachment authority, production C FREE, app-wide once enforcement or real-call permission. Holder success is process evidence independent of host survival, not permission for a stale Activity effect.

## 9. One successor, documentation scope and STOP

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — DORMANT PROCESS SDK INIT MEDIATION SUPPORT DESIGN / EVIDENCE AUDIT ONLY.**

Resume D186 §5 onward using the now-audited atomic operation and fixed supplied holder. The deferred audit must settle private Admission custody, PRE_ENTRY/open/no-entry close, exactly one S, external SDK seam outside all locks, narrow completion port, catch scope, recordReturned outside catch, process results independent of host, no active-reinit support and the fake matrix. This selection does not approve the deferred full support API/implementation or production wiring; that audit is not started in D189.

D189 changes exactly this new audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. Prior content and D179–D188 historical files remain unchanged. MASTER/PHASE/DECISIONS unchanged: no new durable architecture decision. Documentation commit uses [skip ci]; exact four-document delta and remote main are verified at closeout.

No Kotlin/test/holder repair, settlement/support implementation, MainActivity/KNApplication/production holder/SDK wiring, HostIngress/proxy/V, C/E/H/O/F/clean issuer/FREE, adapter/coordinator/B, Fuel/planning activation, SDK/provider/device/APK, AWS/secrets or CI rerun. STOP.
