# G6 D228 — dormant original-root custody R1 final post-parent exact freshness repair provenance

## Result and pins

**R1 repair PASS bounded.** Verified remote input main `40e1184512cc0828d4f8fb6aa2c65a26afd2ade9`. Final implementation `ec649b4e774307e97c7d6a593f78ebde34815e2b` changes exactly the private dormant final freshness part of MainActivity.kt **+56/−10** and OriginalRootLaunchCustodyTest.kt **+111/−0**. All existing **52 @Test bodies** remain unmodified; seven tests are appended, total **59**. No Pco/S/P/H/O/C/L/V core, attachment transaction, worker path, P/H adoption/debt, HostIngress/OriginalAPort, KNApplication, Gradle or product body changed.

This closes D215's source-backed R1 schedule: a valid final H/O check followed by a last `w.parent` getter that changes already-checked O/H/A/W/slot state and returns the original canvas. D227 independently left R1 as the sole concrete source defect in this series. No new issuer, ticket, pair, scope or product call is present.

## Fixed original tuple and final seam

M's `canAcceptFinal(cap)` captures the exact existing `p` prepared, `k` rawCaptureKey, `c` H LaunchClaim, `b` binding, `e` early evidence, `a` original MainActivity, `o` original observation, `w` original KNNaviView, `trip` in the exact cap and `canvas` from that original A's canvasHost. Owner's `attachment`, `root` and `mode` are fixed fields. There is no resolver for a new current A/O/W/trip/claim/cap.

`finalExactNoWidget` checks owner `!retired`, SUCCESS decision, exact capsule and all five exact owner P/key/claim/binding/evidence slots plus tripAssigned under owner lock. Outside it, the helper verifies exact cap A/O/W/trip, A owner slot/attachment/current O/current W/canvas field, attachment weak A/O/W, P key/evidence/mode/live state, binding/claim/root/generation, early root/token, exact Holder lineage and V token, and currentCap===cap. The helper reads **no parent/widget getter**; its canvasHost and naviView checks are original Activity fields. No P/H/O/L/V operation is run under the owner lock.

The first existing `fresh(cap)` is a preliminary check and has a parent read. After the first H CURRENT and H/O pending-trip check, the exact widget-free helper runs immediately before **one explicit last `w.parent`**. Its result must be the captured exact canvas. After that getter, the same helper reruns without any widget getter, then exact H.effectAtDelivery must be CURRENT and H.checkBoundTrip must return Applied(true) from the exact O.isCurrentPendingLaunch(generation, trip) predicate. There is a `Thread.holdsLock(o)` refusal immediately before **each** new H entry, preserving the R3 O→H boundary. Finally the widget-free helper runs once more before returning true. There is no fresh(cap) after the last seam, no validation retry loop, and no new async authority.

When a check fails, `canAcceptFinal` returns false; the unchanged final handler performs its finally-retire. No acceptedFinalBody effect is observed on those cases, so acceptedCount stays zero. Retire's existing exact gate/P/C/H debt and conditional original A slot cleanup remain intact. The helper and post-H final check do not claim to be a global atomic lease between final validation and the private diagnostic body.

## Seven appended deterministic tests

The real fixture uses original Pco/S/P/H/L/V/O/C and its existing FakeDriver with `finalAuto=false`; no production test hook, canned H CURRENT response or SDK/device call was added. Each test resets the fixture W mock **after** staging final arrival, arms a Mockito parent answer, counts delivery-stage reads only, returns the original canvas and throws on a third delivery-stage parent read. The counter also asserts exactly two reads after arrival. The first is preliminary fresh; the second is the last explicit seam.

| Test | Last seam stimulus and executed observation |
| --- | --- |
| Baseline | No mutation: exactly two reads, accepted1/handler1; repeated arrival leaves both read count and acceptance unchanged. |
| Exact O loss | At second getter real O.failPendingLaunch(exact claim number) succeeds; exactly two reads, accepted0, handler1, retired, pair/scope/endpoint slots null. Pre-parent check cannot authorize after the seam. |
| Exact H loss | At second getter real H process.markInactive returns Applied(Unit); exactly two reads, accepted0, retired. |
| Current W loss | At second getter A.naviView becomes a different W; the replacement remains current, but exact old W is denied, accepted0/retired. |
| A slot/record loss | Two subcases null originalRootCustodySlot or custodyAttachmentRecord at the second getter; accepted0/retired, pair slot null, no third read. This test does not construct a live successor object; conditional stale-owner cleanup is inherited from old tests. |
| L/V loss | Two subcases at second getter: Holder admits a new init request or V begins a replacement attachment attempt; accepted0/retired. Earlier fresh already checked L/V after parent, so this is post-seam matrix evidence rather than a new distinct R1 defect. |
| Fixed P key loss | At second getter reflection replaces owner key with a foreign fixture's exact key; accepted0/retired, no adoption of it. This fixture stimulus is not a new R5 repair. |

The real O/H result and acceptedCount are observed, while the exact H-call count has no invocation spy. The source ordering shows post-parent H effect and bound-trip checks for a surviving raw context; O loss makes the second bound-trip predicate false, H loss makes effect non-CURRENT. Raw/slot/P-key failures return before those H entries. The tests prove the two-read boundary and denial outcomes, not a literal private acceptedFinalBody invocation counter. Existing 52 bodies remain an exact prefix and their assertions retain their earlier scope.

## Preserved boundaries and limits

R2's `startWorker(command)`, zero-arg `CustodyWorkerCommand.run()`, workerContinuation take/null, submitWorkerFromStart and submitFactoryFromWorker are byte-unchanged. R3's prior H entry guards and exact debt drain are unchanged; two new post-parent H calls each have exact O inherited-monitor checks. R4 attachmentFresh/finishDormantCustodyAttachment are unchanged. R5 adoptReturnedPrepared, offerReturnedHostClaim and retirement debt/drain ordering are unchanged.

There is no new final approval token, root, claim, pair/scope, generation, retry, Handler, coroutine, executor, Thread, timer or registry. The result supports bounded, fixed-exact post-widget validation. It does not prove a global linearizable lease, all mutations after final validation, Android callback scheduler atomicity, general two-worker execution, malicious reflection resistance, GC or physical product wiring. Parent getter throws and R4 attachment throw semantics were not redesigned.

## Exact implementation CI

[Run 36359562793 / job 108733896391](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36359562793/job/108733896391), attempt1, run head and checkout exact `ec649b4e774307e97c7d6a593f78ebde34815e2b`:

- Model interpreter: **479/479 pass, 0 fail**.
- Full Android `:app:testDebugUnitTest`, including `:app:compileDebugKotlin`: **BUILD SUCCESSFUL in 1m 19s**.
- Debug `:app:assembleDebug`: **BUILD SUCCESSFUL in 18s**.
- Artifact upload: **FAIL**, `Artifact storage quota has been hit`; overall workflow **FAILURE**. No quota-only rerun.

Thus SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded. The CI log reports aggregate Gradle unit success, not a separate per-method transcript for all 59 tests.

## Closeout and handoff

D228 closeout changes only this provenance and minimal additive authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, docs-only `[skip ci]`. Final docs SHA and remote main are reported after publication.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0, real driver0, OriginalPair0, AcceptedLaunchScope0, P.claimAssembly0, HostIngress.compose0, endpoint0, delegate migration0, Slots install/arm0, C.enter0, INIT/NEW0, C FREE/root settlement0.

**Exactly one NEXT EXACT TASK: POST-D228 R1 FINAL POST-PARENT EXACT FRESHNESS REVALIDATION INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
