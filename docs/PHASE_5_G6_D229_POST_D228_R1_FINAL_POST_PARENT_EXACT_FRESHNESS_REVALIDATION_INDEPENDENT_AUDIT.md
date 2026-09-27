# G6 D229 — post-D228 R1 final post-parent exact freshness revalidation independent audit

## 1. Verdict, pins and scope

**Verdict A. Concrete residual R1 implementation blocker NO in the bounded dormant contract. D215 R1–R5 concrete defect series CLOSED bounded.** The identified last-parent reentrant O/H/raw-loss schedule is denied before final body admission. This does not close G6-ACTIVE, G6-EXEC, product integration, real-call authorization or SDK/device evidence.

First remote-main check matched the requested `6eb9ae51f1969799bbeb3dc45060f7ae4369d6dc`. D227 input: `40e1184512cc0828d4f8fb6aa2c65a26afd2ade9`. D228 implementation: `ec649b4e774307e97c7d6a593f78ebde34815e2b`; D228 closeout is the checked main. Both uploaded D229 instructions were byte-identical.

Independent [D227→D228 compare](https://github.com/rainbowphone89-cmd/asra-driving-ai/compare/40e1184512cc0828d4f8fb6aa2c65a26afd2ade9...ec649b4e774307e97c7d6a593f78ebde34815e2b) contains exactly MainActivity.kt **+56/−10** and OriginalRootLaunchCustodyTest.kt **+111/−0**. The production patch is solely finalExactNoWidget/canAcceptFinal. D228 implementation→closeout contains only four docs. The complete D226 final test file at `b60e902db06e52b558fed8af15b4e5e7ad73aefc`, excluding its closing class brace, is an exact prefix of the current file: existing **52 bodies and fake/fixture preserved**, seven appended, **59 total**.

Read current handoff/D228 provenance, D227 remaining R1, D215 R1, the requested M/H/O/L/V source and every test body. P.inspect and S's handler catch were checked to trace helper calls and test assertion limits. D212/D213 downstream clauses, current pair/port/P.claimAssembly/HI.compose and prior R3/R4/R5 verdict paragraphs were read only for series closure and next-task selection. No whole historical-document reread. No D229 source/test/Gradle change, test/build execution, CI rerun or downstream implementation.

M line references below are at the checked current main: MainActivity.kt. T is OriginalRootLaunchCustodyTest.kt. H/O/L/V/P/S/HI are the named action sources.

## 2. Fixed original context and helper coverage

M1026–1037 fixes p, k, c, b, e, a, o, w, trip and canvas from the supplied exact cap and this owner. Attachment, root and mode are immutable owner fields. These locals survive the last widget seam; no newly-current A/O/W/trip/claim/cap is selected to make the operation pass.

| Required relation | Exact source coverage in finalExactNoWidget | Classification |
| --- | --- | --- |
| Owner | M1005–1009: lane; !retired; decision SUCCESS; capsule===cap; prepared===p, key===k, claim===c, binding===b, early===e; tripAssigned | SOURCE-PROVEN |
| Raw capsule | M1010–1011: cap.activity===a, observation===o, view===w, trip===trip | SOURCE-PROVEN |
| A slot/record | M1011–1012: originalRootCustodySlot===this; custodyAttachmentRecord===attachment | SOURCE-PROVEN |
| A current fields | M1014–1015: activeGuidanceObservation===o; naviView===w; canvas initialized and canvasHost===captured canvas | SOURCE-PROVEN |
| Attachment weak originals | M1013–1014: record's weak A/O/W resolve to the fixed originals | SOURCE-PROVEN |
| Prepared state | M1016–1017: p.rawCaptureKey===k, p.early===e, p.mode==mode, !p.inspect().retired | SOURCE-PROVEN |
| Binding/claim/evidence | M1017–1019: b.claim===c, c.root===root, c.hostGeneration===attachment.generation, e.root===root, e.viewToken===attachment.token | SOURCE-PROVEN |
| L/V | M1020–1022: exact Holder lineage and exact V token with original generation/lineage remain current | SOURCE-PROVEN |
| Cap tail | M1023: currentCap()===cap, which also refuses retired owner | SOURCE-PROVEN |

**No-widget helper PASS, SOURCE-PROVEN.** No fresh(cap), parent access or other widget getter exists in the helper. A.naviView and A.canvasHost are stored Activity fields (M168/M141), not calls on W/canvas. onOriginalLane→onCustodyLane reads only the original weak A and Looper identities (M227–228). P.inspect returns local diagnostic state under P lock. Holder.matchesCurrent checks exact token/current/outstanding state; V.matchesCurrent checks token owner/current/H/L identities. WeakReference.get and currentCap do not access widgets. No hidden parent read is reached by these calls.

The owner lock surrounds only owner field/reference/state comparisons. P.inspect, L/V checks, parent, H/O, gate/driver/S calls are outside it. Short-circuit denial is intended; every successful helper return has passed all listed relations.

## 3. Final control flow, H/O and last-parent closure

Actual M1039–1064 order:

1. Preliminary fresh(cap), including its existing parent read; then a widget-free exact helper check.
2. Guard exact O monitor → initial H.effectAtDelivery CURRENT.
3. Separate guard exact O monitor → initial H.checkBoundTrip Applied(true).
4. M1051 widget-free exact precheck.
5. M1053 **one explicit last w.parent**, which must equal the captured exact canvas.
6. M1054 widget-free exact postcheck.
7. M1056 exact O monitor guard → M1057 post-parent H.effectAtDelivery CURRENT.
8. M1059 separate exact O monitor guard → M1060 post-parent H.checkBoundTrip Applied(true).
9. M1064 final widget-free exact recheck.

No extra external widget/driver/callback seam exists between the exact precheck and M1053. Every path after M1053 to return is widget-free; no fresh(cap) is called again. There is no retry, polling, spin, wait, scheduler, timer, thread or global freshness registry in the delta.

H.effect checks process/claim/root/owner identities, active/current host state and exact weak host/owner (H197–217); no widget is read. H.checkBoundTrip invokes mutate with retireOnReturn=false/retireOnFalse=false (H78–82). It validates exact claim/root/current claim and original host/owner, then supplies **that claim.launchGeneration** to the predicate (H179–194). M1061–1062 requires exact===fixed o and o.isCurrentPendingLaunch(number, fixed trip). O1720–1725 checks PENDING continuity, exact generation and trip reference under O synchronization. Thus a successful exact O.failPendingLaunch at the last parent seam clears pending state and forces the second bound-trip check false. A real H inactive/stale transition forces the second H effect non-CURRENT. Neither earlier success is reused as permission.

The four H entries each have their own exact O inherited-monitor guard (M1041,1044,1056,1059). True means retire/deny before that H call; existing retirement uses the guarded exact drain, not a new direct H.fail. The added post-parent entries preserve R3's ordering. Their individual H-call0 counts are source proof, not instrumented invocation measurements.

Any failed postcheck returns false. The unchanged handler M968–979 admits the body only after canAcceptFinal; finally always retires. acceptedFinalBody M1067–1070 increments only the private diagnostic under its existing visit guard. The caller performs no widget operation between successful validation and that body. No downstream authority is issued.

## 4. New tests #53–59: observed results and qualifications

**EXECUTED** means inherited D228 exact-implementation unit evidence, not execution by D229. **SOURCE-PROVEN** means inspected control-flow/identity reasoning. **OPEN EXECUTED EVIDENCE** means a facet lacks a direct execution witness; it is not automatically a defect. No concrete residual R1 defect schedule was found.

All seven use finalAuto=false and stage arrival before arming finalParentSeam. The helper resets W's mock, installs an answer with a counter, invokes the mutation on read2, returns original canvas, and throws AssertionError on read3+. Every test asserts reads==2 outside the callback. Even if S catches a third-read Throwable, reads==3 would fail the outer assertion. Thus the no-third-parent observation is a meaningful executed check. Absence of other widget getters is additionally source-proven, not measured by that parent counter.

| Test | EXECUTED outer observations | Source/limit classification |
| --- | --- | --- |
| #53 baseline | reads2; accepted1; handler1; duplicate arrival keeps reads2 and accepted1 | SOURCE-PROVEN maps read1 to preliminary fresh and read2 to explicit final seam. Successful acceptance excludes a swallowed seam failure on this baseline. |
| #54 O loss | reads2; accepted0; handler1; retired; pair/acceptedProducer/endpoint slots null | Calls real O.failPendingLaunch on exact claim number inside read2. SOURCE-PROVEN post-parent pending-trip denial on normal return. No H-call or direct body spy. |
| #55 H loss | reads2; accepted0; retired | Calls real process.markInactive on original H inside read2. SOURCE-PROVEN post-parent non-CURRENT branch. No direct H invocation count. |
| #56 W replacement | reads2; replacement still in A.naviView; accepted0; retired | SOURCE-PROVEN fixed old W comparison, no adoption/resolver. Replacement retention is asserted outside the seam. |
| #57 slot/record loss | two subcases; reads2; accepted0; retired; originalPairSlot null | Nulls owner slot or attachment record in read2. No real successor is constructed here: successor preservation in this exact seam remains OPEN EXECUTED EVIDENCE; inherited old tests and unchanged conditional cleanup cover other successor schedules. |
| #58 L/V loss | two subcases; reads2; accepted0; retired | Holder.admitInit or V.beginAttachment in read2. SOURCE-PROVEN current-token/lineage denial. This extends the matrix; old fresh already postchecked L/V, so it is not a newly discovered R1 facet. |
| #59 P-key loss | reads2; accepted0; retired | Swaps owner key to a foreign fixture key during read2. SOURCE-PROVEN original owner key identity denial. Does not test all P/claim fields at this seam or establish generic malicious-reflection resistance/R5 behavior. |

**Additional assertion qualification:** #54/#55/#58 place assertions on mutation results *inside* the Mockito parent answer. S ingress catches Throwable from the handler (S259–275) and marks uncertainty. If such an inner assertion threw, denial/retirement could still satisfy these tests' outer assertions. They do not independently record “inner assertion returned normally” or an uncertainty==0 witness. Therefore D228's wording that every expected O/H result is directly asserted as a propagating test failure is too strong. Outer read counts/acceptance/retirement are EXECUTED; successful real mutation and the corresponding normal-return denial branch rely additionally on actual core source and valid fixture construction. The inspected source does implement the intended bounded repair; this test-evidence qualification is not a concrete R1 implementation blocker. No test was changed to strengthen it in this audit-only task.

acceptedCount0 plus source handler ordering establishes non-admission for a normally-returning failed validation. There is no direct acceptedFinalBody invocation counter. Current-O/canvas/cap-member/all P-field mutations at the last seam and individual new inherited-O guard counts remain SOURCE-PROVEN with OPEN EXECUTED EVIDENCE for separate stimuli.

## 5. All 59 bodies read; inherited coverage remains bounded

Old 52 bodies, fake and fixture were compared byte-for-byte with D226 final and read in full. Their executed results retain these limits:

| Tests | Actual scope and qualification |
| --- | --- |
| 1–7 | Normal exact worker/route/final chain, error-only handler, empty/contradictory route, first factory reply, final enqueue inline-then-throw, ambiguous factory/route submission and same-W/new-token denial. #5 is a final enqueue test, not worker inline-then-throw. |
| 8–14 | X final command rerun/Y own arrival; duplicate final; wrong lane; staged dispatch throws; worker start throw/contradictory factory; stale/duplicate route; individual P/key/claim/binding/early/trip forgeries. #8 is not a full tuple swap; #9 has no live successor. |
| 15–18 | Identity losses before arrival, stale already-retired owner vs a real successor, classifier throw, direct forbidden fields/downstream slots. Pre-arrival loss differs from new last-parent tests. Direct-field reflection does not prove closure/GC behavior. |
| 19–26 | Inherited-O retirement/debt, outside drain once, nested O, actual successor preservation, no-drain blocking, weak A/O loss, reflected ACQUIRING late-result offer and structural debt assertions. H-call0 uses guard source. Historical #25 comment about deferred R5 wiring is stale; actual current wiring is preserved. |
| 27–30 | Inherited-O before begin/factory/final and exact guarded debt vs successor. Observed state plus source entry guards; no per-call H spy. |
| 31–39 | Attachment first/second parent throw, weak W/O loss, stale attempt, host loss around parent, inherited O, newer pending/token/record preservation. #34 is precommit denial; #35's before-parent reads variable is not an installed getter spy. |
| 40 | Controlled H-monitor BLOCKED/abort/denial/retry-success schedule. No exact blocked-monitor/program-counter witness of commit refusal; branch placement is source inference. |
| 41–45 | Returned P cleanup (foreign C realm and notSame, not prepared=null), live P retirement, reflected pre-adoption real H results, debt/drain and actual successor protection. #44 has no duplicate-drain assertion. Natural call-return races are source-proven. |
| 46–52 | Execute-only signature/direct fields; delayed and duplicate worker; retire before run; retain then start throw; two-owner factory isolation; reflected driver loss. #51 does not assert all Y downstream counters; #52 is a modeled state loss. Worker inline-run-then-throw remains SOURCE-PROVEN/OPEN EXECUTED EVIDENCE. |
| 53–59 | Detailed above: baseline, O/H/W/slot/record/L/V/P-key last-parent schedules and exactly two reads. No universal concurrency or device proof. |

## 6. R1–R5 closure, preservation and dormancy

| D215 defect | Repair / independent audit basis | Current result |
| --- | --- | --- |
| R1 last-parent freshness | D228 implementation/provenance + this D229 source/test/CI audit | Concrete residual blocker NO, CLOSED bounded |
| R2 transport body substitution/raw capture | D226 repair + D227 independent audit | CLOSED bounded; worker signature/command/continuation/helpers/retire clear unchanged by D228 |
| R3 inherited O→H entries | D220 repair + D221 independent audit, exact debt/drain inherited | CLOSED bounded; old guards retained, both new H entries separately guarded |
| R4 attachment failure ownership | D222 repair + D223 independent audit | CLOSED bounded; attachmentFresh/finish transaction unchanged |
| R5 returned P/H adoption | D224 repair + D225 independent audit | CLOSED bounded; adoptReturnedPrepared/offerReturnedHostClaim/debt/drain unchanged |

The two-file delta confirms no product launch/callback/lifecycle/voice/delegate change, no R2/R4/R5 change, no core Pco/S/P/H/O/C/L/V change, no HostIngress/OriginalAPort, Gradle or KNApplication change. Private createDormantOriginalRootCustody still has no product caller or real driver. acceptedFinalBody remains a counter. OriginalPair/AcceptedLaunchScope constructors exist but no issuer call installs them in the custody path. The closure above is only the five named defects with their inherited evidence limits; it is not universal fulfillment of every future D213 runtime test matrix.

No global linearizable lease, all mutations after final helper/H/O checks, arbitrary concurrent-thread correctness, Android callback scheduler atomicity, GC, hostile reflection resistance or device execution is claimed. Final parent-throw behavior was not repaired/reclassified here.

## 7. Inherited exact implementation CI, independently fetched

[Run 36359562793 / job 108733896391](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36359562793/job/108733896391), attempt1. Run head, fetch ref and checkout log all pin `ec649b4e774307e97c7d6a593f78ebde34815e2b`.

- Model contracts: **479 tests / 479 pass / 0 fail**.
- Android full unit task `:app:testDebugUnitTest` and Kotlin compile: **PASS**, BUILD SUCCESSFUL in **1m 19s**.
- Debug `:app:assembleDebug`: **PASS**, BUILD SUCCESSFUL in **18s**.
- Artifact upload: **FAIL**, exact reason `Artifact storage quota has been hit`.
- Overall workflow: completed **FAILURE**.

These are inherited D228 results. D229 does not execute/rerun CI. The log establishes aggregate full unit success, not a separate transcript for 59 individual methods.

## 8. Exactly one next prerequisite, selected from current source

Revisited D212 §§4–6/9 and D213 §§7/11/12 against current source. D212's preceding missing root/producer-custody boundary now exists with R1–R5 bounded closure. The next absent connection is immediately downstream of M1067 acceptedFinalBody: it only increments, and the handler's unconditional finally retires P/cap/claim. A later observer of acceptedCount cannot issue pair/scope or resurrect that context.

Current M1129–1157 defines OriginalPair and AcceptedLaunchScope and null slots, but no accepted-body issuance populates them. OriginalAPort M4480–4518 requires exact pair/key/root/claim/trip/mode, the current active scope, composing for publication, and exact empty endpoint ownership. P.claimAssembly (P154–163) already requires READY, elects once and enters CLAIMED; it must precede source/widget/guidance reentry. HI.compose (HI77–125) already consumes the invocation's raw candidate, transfers prepared evidence, checks freshness, publishes exact endpoint, checks again and returns Attached or a cleanup result.

Therefore the smallest downstream design question is the **same accepted action's exact pair/scope/assembly/publication ownership**, including how raw capture consumption and returned-endpoint cleanup interact with the current unconditional no-entry retirement. This is not an established defect in the closed cores and no direct implementation is authorized by this audit.

Physical attachment/lifecycle, voice/UI writer mediation, production clean baseline/C FREE and SDK execution remain required product gates. They are not proved unnecessary; current dormant private fixtures and READY preparation provide an existing basis for auditing this downstream boundary without product activation. No smaller source-backed prerequisite that prevents that design/evidence audit was found. Detailed implementability, no-entry endpoint disposal and a failure-ownership matrix must be decided by that next audit, not silently assumed here.

**Exactly one NEXT EXACT TASK: POST-R1-R5 DORMANT ACCEPTED-FINAL PRODUCER / EXACT-PAIR-SCOPE-COMPOSE DOWNSTREAM PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY.** Selected, not started. No pair/scope/claimAssembly/compose implementation, physical attachment, lifecycle/writer migration, delegate install, C.enter, INIT/NEW or C FREE/root settlement is started.

## 9. Documentation closeout and product gates

D229 changes only this independent audit and minimal additive prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical text is preserved; this audit's precise evidence qualifications supersede broader D228 phrasing. Commit is docs-only `[skip ci]`; final docs SHA and reverified remote main are reported after publication.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0/real driver0, OriginalPair0, AcceptedLaunchScope0, P.claimAssembly0, HostIngress.compose0, endpoint0, delegate migration0, Slots install/arm0, C.enter0, INIT/NEW0, C FREE/root settlement0. **STOP.**
