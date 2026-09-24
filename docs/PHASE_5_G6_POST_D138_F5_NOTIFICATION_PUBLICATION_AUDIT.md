# Phase 5 G6 — D-139 post-D-138 F5 notification / publication audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.** Direct remote-main guard matched `fc5b0bc1371dcbbc489827e58b5fbc57949c5a0d` before any modification. No source/test modification, tests/build/rerun, SDK execution, runtime wiring or authorization.

## 1. Verdict and provenance

**B — F5 remains OPEN with one concrete residual defect: a post-publication admitted callback delivery can be spent during the tail of an exact timeout owner turn, after that turn's callback reconciliation, without recording deferred callback work.** Call this finding **F5-R**. The old notification-before-publication counterexample is closed. F1/F2/F3/F4 remain closed only in their established scopes.

The defect is present in the exact D-138 composition. The owner's busy-return/rearm tail already existed; D-138 adds an irreversible delivery claim before calling that owner. Do not claim the whole owner gap was newly introduced by D-138, or that a production Handler failure was observed. This is a concrete admitted injected-scheduler source trace, not an executed new test. The current eight new tests do not cover this interaction.

Choose exactly one successor: **GPT-6 Sol / Medium — narrow F5-R admitted-delivery / busy-owner continuation repair**, defined in §9. Callback/operation mechanics are not yet sufficiently closed to promote the next task to runtime-preparation design.

| Provenance | Exact value |
|---|---|
| D-137 implementation base | `034f8a247d0c0aad76cba9540d45b96afd47e387` |
| D-138 implementation | `9c552ec88e9020b4d404ee2d36ce0f0af5e824d3` |
| Guarded current documentation main | `fc5b0bc1371dcbbc489827e58b5fbc57949c5a0d` |
| Exact implementation CI | run36017907925 / job107695067987 |
| Production diff | BOnlyOperationCore.kt and BOnlyRealFactoryBridge.kt only |
| Test diff | BOnlyRealSchedulingArbitrationTest.kt plus four mechanical timing-signature adaptations |
| Implementation → guarded main | Four docs only; source/test blobs identical |

Read order: MASTER v1.5 → PHASE PLAN v1.5 → CURRENT_HANDOFF → D-138 provenance → current core/bridge/owner/gate/readiness/fake → D-138/D-136/D-134/D-132/D-130 tests → D-137/D-136/D-135/D-134/D-133/D-132/D-130/D-128/D-125/D-117/D-119 evidence → exact implementation CI → MainActivity/KNApplication read-only → TEST_STATUS/FUEL contract/DECISIONS. Fresh tree/diff/source inventory supplements these reads. Source anchors below are at guarded main, identical to implementation source.

## 2. Old F5 and the repaired atomic boundary

Pre-D-138, an already AWAITING_CALLBACK operation could receive a later callback, reserve UNRESOLVED facts, then synchronously drain through injected scheduleDrain before that function returned. Owner complete saw UNRESOLVED, returned pending and spent the sole notification. A subsequent true return published SCHEDULED without requiring another notification. An early timeout could later reconcile, but a first timeout at the strict deadline would fail. This was missed/delayed diagnostic delivery, not wrong-positive authorization.

D-138 uses one AtomicReference in BOnlyScheduledCallbackHandoff (core :53–147). The independent BOnlyFirstResponseMailbox is the preserved fake path, not a second real authority cell.

| Action | Exact real handoff transition / result |
|---|---|
| First reserve | EMPTY → UNRESOLVED(copied four-Boolean facts), one CAS |
| Duplicate reserve | UNRESOLVED/SCHEDULED drop duplicate; terminal states drop stale; cannot replace facts |
| Successful schedule result | Exact current UNRESOLVED → SCHEDULED(same facts, deliveryClaimed=false), only after true return |
| False or Exception result | UNRESOLVED → payload-free SCHEDULING_FAILED |
| Early delivery | UNRESOLVED → SCHEDULING_FAILED by CAS, EARLY_FAILED |
| First eligible delivery | SCHEDULED(false) → SCHEDULED(true) by CAS, ADMITTED |
| Duplicate/terminal delivery | SCHEDULED(true), EMPTY, SCHEDULING_FAILED, COMPLETED or CLOSED → STALE |
| Positive completion | Exact facts identity in either SCHEDULED variant → COMPLETED by CAS |
| Retirement | getAndSet(CLOSED), absorbing and payload-free |

deliveryClaimed is inside the same immutable atomic state, not an external authority Boolean. Its false→true transition cannot revert, reset to EMPTY, or reuse an earlier state (no lifecycle ABA). Complete and retirement absorb the claim.

Exact old replay now reserves UNRESOLVED; early admission wins SCHEDULING_FAILED; eligible owner cleanup fails with CALLBACK_DRAIN_SCHEDULING_FAILED; later true calls schedulingSucceeded but cannot match UNRESOLVED. If owner already closed the handoff, that is equally absorbing. False/Exception after early failure cannot reopen it either; Exception text is discarded. The return-to-publication interval is covered because the state remains UNRESOLVED until the actual publication CAS. Post acceptance alone is not authorization.

Normal inverse: reserve → post returns true → publish SCHEDULED(false) → queued deliver claims SCHEDULED(true) → idle eligible owner reconciles → exact completion CAS → phase COMPLETE, handoff CLOSED, comparator null. No manual second notice is needed for that idle-owner inverse. Claiming occurs before owner dispatch, suppressing all subsequent delivery-object dispatches, including concurrent duplicates.

Positive completion intentionally does **not** require deliveryClaimed=true. Start, explicit internal drain and timeout reconciliation can complete a valid SCHEDULED(false) state without being scheduler notifications. Neither start nor timeout calls admitDelivery; merely reconciling UNRESOLVED does not create an early-delivery failure. This distinction preserves synchronous callbacks with queued notices and F1's actual post-outcome requirement.

## 3. F5-R: concrete admitted delivery lost in timeout rearm

Relevant source:
- Bridge :54–64: deliver claims in handoff, then dispatches ADMITTED/EARLY_FAILED to owner.
- Core :96–110: successful claim permanently changes deliveryClaimed to true.
- Owner :1363–1369: exact valid handle is checked, then active realOperationTurn/ISSUING immediately returns OPERATION_IN_FLIGHT; no callback-deferred marker is recorded.
- Owner :1297–1355: finishDeferredRealTimeout reconciles at :1306, then calls external clock at :1312 and scheduler at :1336. It does not reconcile again after either late seam.
- Owner :1343–1350 checks only ownership, post result, timeout-ticket identity and timeoutDeferred. That flag records timer delivery, not rejected callback notification.
- Owner :1288–1294 clears the exact turn in finally and returns current result without another callback reconciliation.

### Concrete schedule — no hung call, lost timer or second/manual callback drain

1. Start has returned normally. Exact operation is AWAITING_CALLBACK, no callback yet (handoff EMPTY), gate CONSUMED, original timeout ticket current.
2. At a valid time strictly before the original deadline, an admitted early timeout is delivered. It claims its ticket and sets realOperationTurn to this exact operation.
3. finishDeferredRealTimeout clears timeoutDeferred and invokes reconcileRealOperation. Current clock/readiness pass, but candidateFacts is null; reconciliation returns. The outer timeout owner turn remains active.
4. A valid second clock is sampled. Remaining time is positive; count is below cap; a fresh timeout ticket is installed and the rearm scheduling seam is called.
5. **Inside that admitted rearm seam**, the saved simulated callback is invoked on the approved test context. It reserves facts; scheduleDrain stores the neutral delivery and returns true; receive publishes SCHEDULED(false) and returns.
6. After receive returns, the injected scheduler services that already-queued delivery, still inside the rearm seam. This is **after scheduling publication**, so admitDelivery legitimately produces ADMITTED and sets SCHEDULED(true).
7. deliver(owner) calls exact owner drain. The synchronized monitor is reentrant on this same thread; realOperationTurn is still active, so drain returns OPERATION_IN_FLIGHT. It records no callback continuation.
8. The rearm scheduler returns true without servicing the newly installed timeout ticket. Its identity is unchanged and timeoutDeferred remains false. The outer tail passes all checks, clears its owner turn and returns **PENDING with SCHEDULED(true)**.
9. Re-delivering the same notification returns STALE/null; a duplicate callback cannot reserve/post again. No owner callback continuation exists.
10. Let the accepted future timeout be serviced at the original deadline (ordinary strict policy). Its reconcile checks clock before positive completion, fails DEADLINE_OR_CLOCK_INVALID and closes the exact operation. A valid predeadline callback and predeadline admitted notification never produced the diagnostic.

All injected seams return and all required queued notifications/timers in this trace are actually serviced. Thus this is within the existing bounded returning-scheduler/owner-progress scope; eventual F3 deadline cleanup does not discharge F5 diagnostic delivery. The analogous late clock seam at :1312 can publish/deliver the callback after the initial reconciliation and before rearm, with the same result.

The old D-134 test callbackSuccessBeatsTimeoutAndLateTimerCannotReopen already injects a callback at rearm index1. Its second half then explicitly calls drainBOnlyRealOperation before expiry. It does **not** deliver a BOnlyRealDrainDelivery there (its Timing.scheduleDrain only returns true) and therefore cannot prove this claimed-notice case or automatic completion without that manual drain.

This finding is a missed/delayed positive diagnostic, not a second factory call, wrong-positive result, timeout leak, gate refund, raw capture or permission extension. Fixed production timing enqueues a Handler Runnable, has no explicit inline delivery or nested queue pump in the audited source, and has no product caller. No production Handler/SDK occurrence of this schedule is established.

## 4. Busy owner cases and continuation proof limits

Only start, ordinary callback drain, timeout drain and the ordinary drain's deferred-timeout tail assign realOperationTurn. Exact ownership checks prevent another operation from using the old handoff/handle. Cross-thread callers of synchronized owner entry wait for the monitor; the concrete OPERATION_IN_FLIGHT trace above uses admitted same-thread reentry.

| Active owner case | Exact continuation | Finding |
|---|---|---|
| Original start / call body | Normal return calls phase.returned then reconcileRealOperation (:1251–1253); throw fails exact operation; owner loss means retirement | An admitted notice during invoke can be redundant; no orphan while the bounded call returns/throws |
| ISSUING, early UNRESOLVED notice | Admission records sticky scheduling failure before busy return; normal start reconciliation observes it | Existing new focused test covers this; no promise for forever-hung invoke |
| Ordinary callback reconcile | Reentrant external clock seams occur before candidate read or before final complete; returning outer reconcile sees SCHEDULED/failure or terminalizes | For that reconcile body, no same-thread external seam follows the last candidate/complete decision before turn release |
| Timeout reconcile body | Same reconcile rules as above | Safe while still in that body |
| Timeout **tail after reconcile** | Late sampleLiveClock and scheduleTimeout reentry; no later callback reconcile/deferred callback flag | **F5-R**; eligible notification can be spent |
| Start's deferred-timeout tail (:1254–1255) | Enters the same finishDeferredRealTimeout helper after start's first reconcile | Same F5-R if callback appears at its late seams; do not claim every active-start position is covered by the earlier reconcile |
| Ordinary drain's deferred-timeout tail (:1381–1387) | Re-enters the same helper with a turn | Same F5-R; timerDeferred is serviced, callback notice is not recorded |
| Idle abandoned INSTALLED | D-130 terminalizer; real callback cannot normally exist before invoke | Existing defensive closure preserved, not permission to resume invocation |
| Another/retired lineage | Exact token/handle/owner/event/profile checks precede mutation | Stale rejection, no replacement damage |

EARLY_FAILED owner dispatch is safe because failure has already won in the neutral cell; dispatch can only surface targeted failure/cleanup, not undo that decision. Busy ISSUING has the normal start continuation. An early failure during a late timeout seam also remains sticky and will be observed by an existing later timeout/owner turn; it cannot turn positive. Its delayed cleanup remains within F3. It is not evidence that an **ADMITTED successful** notification always has a timely owner continuation.

DeliveryClaimed is not intrinsically wrong; claiming once without transferring unfinished work to the active owner is the missing invariant. Requiring claimed=true for complete would incorrectly break start/timeout completion and does not fix the gap.

## 5. F1/F2/F3/F4, terminal races and capture

| Contract | Supported retained status |
|---|---|
| F1 | CLOSED in established scheduling-failure/completion arbitration. False/Exception cannot publish; no publish-before-post reorder; exact SCHEDULED→COMPLETED remains sole positive ticket |
| F2 | CLOSED in established owner-lineage / installed-terminalization scope. Owner file and gate/readiness blobs unchanged; final context/lineage checks, targeted retire and abandoned INSTALLED closure preserved |
| F3 | CLOSED under bounded admitted returning/Exception scheduler and owner-turn progress. Fresh timeout ticket/rearm cap/original strict deadline survive F5-R and eventually clean it up; this is not timely diagnostic guarantee |
| F4 | CLOSED in intended bounded direct callback-capture scope. No new direct operation/parent/profile/graph/raw SDK retention |

Ingress still has handoff/comparator/handle/timing. New delivery has exactly handoff/handle; constructor receives the exact installed cells through ingress, handle token is opaque Any, and owner is only a deliver method argument. Production Handler closure and timing do retain/reach owner. Old terminal current tombstones, current guidance and the at-most-eight retiredTripReferences history can still reach A through owner paths; D-137's distinction from detached retired-operation lineage remains. Running callback's capturedA local may last until that callback returns. No universal GC or SDK callback-release claim, and nested SDK-facing compiled field inventory remains UNPROVEN.

Raw candidate/error are reduced locally to Booleans, not stored in delivery or queue; no coordinates/POI/graph/A in that object. Ingress introduces no owner-monitor call or wait itself; injected scheduling can reenter owner as before. No new lock/latch/join or callback retry loop appears. Production Handler and injected timing use the same admission boundary; no product bypass was found.

Retirement closes handoff before old queued delivery; STALE causes no owner dispatch. If retirement overlaps an already-admitted dispatch, owner exact-currentness rejects it. Old handle cannot target fresh parent/profile/gate. Duplicate callback reserve rejects before constructing another delivery. Callback-then-invocation-throw closes provisional facts, clears comparator and never reaches normal-return reconciliation; later queued notice is stale. Terminal state cannot reopen.

A queued notice first processed at/after deadline may legitimately fail strict clock even if facts were earlier. F5-R is stronger: its notice is **processed before** deadline, loses the owner handoff and only then falls back to deadline failure. A predeadline timeout that actually reconciles SCHEDULED can complete without claimed=true; it closes handoff, making later notification stale. These facts do not conflict with F1 or F3.

## 6. Eight-test claim map, existing tests and exact CI

All eight methods are in BOnlyRealSchedulingArbitrationTest.kt. They were inspected, not rerun.

| Method | What it proves | What it does not prove |
|---|---|---|
| earlyDeliveryBeforeScheduleReturnTrueFailsWithoutReopening | Awaiting owner; early deliver fails fixed reason; late true cannot rescue; no second post; closed cells/no refund | No post-publication busy-owner/rearm case; later explicit drain is a failure assertion |
| earlyDeliveryFollowedByFalseOrExceptionCannotRescue | Early failure followed by false or Exception stays failed; sanitized result, no re-delivery/post rescue | Does not test admitted success while owner busy |
| acceptedPostBeforePublicationStillCountsAsEarlyDelivery | Direct shared-cell ordering models accepted queue before publication; early failure blocks subsequent success | Uses direct admitDelivery after list insertion, not a scheduled thread pause or end-to-end Handler delivery |
| queuedPostPublicationDeliveryCompletesWithoutSecondDrain | Idle awaiting owner, actual queued delivery completes; repeat null; cells cleared | No active owner turn or timeout tail |
| synchronousCallbackWithQueuedDeliveryUsesStartReconcile | Callback during invoke publishes, normal start reconcile completes before queued notice; late notice stale | Notice is not admitted during active start; no late deferred-timeout tail |
| earlyNoticeWhileIssuingRecordsFailureBeforeBusyOwnerDrain | UNRESOLVED early failure is sticky across busy ISSUING; start returns fixed failure | EARLY_FAILED only, not SCHEDULED(false)→ADMITTED while busy |
| queuedOldDeliveryAfterEventAndProfileReplacementIsStale | Old handoff closed; old notice leaves fresh profile unchanged; fresh isolated operation succeeds | Not overlap after admission claim, actual SDK scheduling or all lifecycle races |
| deliveryObjectCapturesOnlyExactNeutralCellAndHandle | Reflection checks exact two non-static declared fields and same installed handoff/handle | Not nested SDK wrapper capture, recursive owner reachability, GC or dispatch liveness |

The prior 12 arbitration test bodies/assertions are unchanged in the exact D-138 diff. Their timing helper gains a queued delivery argument; the earlier manual-drain success cases remain manual. Four other test files change only scheduleDrain signature and, for BOnlyRealFactoryBridgeTest, retain delivery.handle in the existing handle list. No old assertion is removed or weakened by those adaptations; they are not new coverage of busy admitted delivery.

Fresh current compiled-source inventory: **378 Android @Test annotations**, minus unrelated FuelInputEvidenceTest9 + FuelReachabilityTest36 = **333 relevant**, composed of **325 preserved + 8 new**. Focused arbitration suite =12+8=20. These are annotation/source inventory plus the successful aggregate Android unit task, **NOT testcase-by-testcase CI transcript**. This audit adds zero tests and zero new PASS results. Existing PASS does not prove F5-R closed; no current test executes that schedule without manual rescue.

Exact [run36017907925](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36017907925), job107695067987, freshly read at implementation `9c552ec88e9020b4d404ee2d36ce0f0af5e824d3`:

| Stage | Recorded outcome |
|---|---|
| Model contracts | 479 / 0 PASS |
| Android unit | PASS; :app:testDebugUnitTest, BUILD SUCCESSFUL in 1m29s |
| Debug build | PASS; :app:assembleDebug, BUILD SUCCESSFUL in 26s |
| Artifact upload | FAIL — storage quota |
| Overall workflow | FAILURE |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**

The later six-second Gradle post-action is cleanup, not a different model result or workflow success. No rerun, quota remediation, device or SDK execution.

## 7. Fresh dormancy and remaining runtime prerequisites

Guarded current tree: **254 entries, untruncated**, no AGENTS.md. Fresh scan read **81 source/config files** excluding docs, test/tests directories, README.md, .gitignore and .gitkeep, plus **22 Android test Kotlin files**, all successfully. This includes all29 Android main Kotlin files. D-138 implementation tree was253; the added provenance document explains the current increment.

| Inventory | Result |
|---|---|
| Product/runtime B-only bridge caller | 0 |
| Production readiness / permit issuer | 0 / 0 |
| MainActivity / KNApplication B-only wiring | 0 / 0 |
| Bridge / historical / total makeTripWithStart expressions | 1 / 3 / 4 |
| Exact locations | Bridge :120; MainActivity :725, :761, :3171 |
| App-wide factory once | OPEN / NOT ENFORCED |
| MASTER / PHASE PLAN | v1.5 / v1.5 |
| App version | 0.5.21 / code50 |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch / Fuel | false / OFF |

Bridge/gate/readiness references remain definitions and internal mechanics; no UI/service/worker/receiver/voice/Fuel product path. Production gate is permanently unavailable in this build; readiness controller/binding arm paths are isolated test realm. MainActivity sdkInitialized and KNApplication.install are not production readiness/permit issuers.

D-125 §7 still requires one makeTripWithStart invocation across the future authorized app experiment interval after initial A setup. G4 first factory is followed by baseline route callback then second factory; already-started provider/factory/route callbacks can therefore enter after a UI button is disabled. Ordinary navigation launches a worker whose actual factory entry is separate from UI admission. Future exclusion must close legacy admission and establish no in-flight factory, no callback/route continuation capable of later entry, and no pending ordinary factory job before B permit arm, with an atomic admission/quiescence-to-arm protocol.

| Candidate prerequisite | Dependency decision in this audit |
|---|---|
| Narrow F5-R repair | **Selected now**; concrete bridge notification gap remains |
| App-wide legacy exclusion + quiescence design audit | Independently designable before production readiness; natural runtime-preparation candidate after bridge closure, but not an active successor here |
| Trusted readiness/lifecycle transport design | Still required; cannot repair already-admitted callback handoff loss |
| Production permit/arming design | Depends on reviewed all-entry exclusion/quiescence and trusted provenance/readiness; cannot precede them as implementation |
| Combined runtime-boundary design | Source does not show B/C/D inseparable; no combined expansion justified |

No current S, synthetic S, physical evidence or real SDK execution is the next prerequisite. Real call authorization remains NO.

## 8. Decision table

| Question | Decision |
|---|---|
| Concrete D-138 defect found | YES — residual F5-R in current composition; underlying owner tail predates D-138 |
| F5 fully source-closed | NO |
| Old early-notification counterexample closed | YES |
| Single atomic real handoff cell / independent authority Boolean | YES / NO |
| UNRESOLVED early delivery becomes scheduling failure | YES |
| Late schedulingSucceeded can reopen | NO |
| Return-to-publication window closed | YES |
| Queued post-publication success works | YES for eligible idle owner; busy-tail exception is F5-R |
| Manual second drain required | NO for the tested idle inverse; YES, F5-R needs an extra predeadline owner turn to rescue the diagnostic when its next timer is at deadline; such a turn is not guaranteed |
| Duplicate delivery / duplicate callback suppressed | YES / YES |
| Early delivery during ISSUING safe | YES under bounded return/throw and start reconciliation |
| Admitted delivery while busy can strand diagnostic | YES until later owner turn/deadline failure; not indefinite owner cleanup loss |
| Normal start / timeout reconciliation preserved | YES / YES; earlier reconciliation cannot cover a later seam |
| Positive still only SCHEDULED→COMPLETED | YES, either deliveryClaimed value |
| F1 / F2 / F3 / F4 closed in established scopes | YES / YES / YES / YES |
| Raw capture regression / new deadlock-wait primitive | NO / NO |
| Product/runtime caller / production readiness / permit issuer | NO / NO / NO |
| New bridge / historical / total factory expressions | 1 / 3 / 4; D-138 added no factory expression relative to D-137 |
| App-wide once enforced | NO |
| F1–F5 closed enough for runtime-preparation promotion | NO |
| Call authorization justified | NO |
| Current S / synthetic S / physical / real SDK execution next | NO / NO / NO / NO |
| New smaller blocker before runtime prerequisites | YES — F5-R |
| Chosen task / earliest reason | Narrow F5-R repair; required post-publication notice can still be consumed without callback continuation |
| Minimum evidence | §9; deterministic rearm/late-clock busy notification with no manual rescue, preserved F1–F4 and exact-head CI |
| Changed files | This audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md |
| Commit SHA | Final documentation SHA reported after publication and direct remote verification; no self-referential hash |
| D-138 CI wording preserved | YES; stage PASS with overall FAILURE due upload quota |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |

## 9. Exactly one NEXT EXACT TASK

**GPT-6 Sol / Medium — narrow F5-R admitted callback-delivery / busy-owner continuation repair only, dormant real B-only path.** Guard against the final D-139 documentation main and STOP on mismatch. Do not implement runtime preparation in this successor.

Required invariant: once the shared handoff has admitted a post-publication notice for the exact current operation, an active owner turn must either reconcile that callback work before relinquishing its responsibility, explicitly transfer it to a guaranteed exact continuation, or terminalize under a reviewed fail-closed contract. It must not silently return OPERATION_IN_FLIGHT and treat a future deadline timer as successful diagnostic delivery. Preserve the valid-before-deadline positive inverse.

Prefer a narrow exact-owner deferred-callback handoff consumed at safe owner-turn completion, including **after the last rearm/clock external seam**, rather than altering scheduling publication. Any owner-side pending-work bookkeeping is not authority: only the existing exact SCHEDULED(facts)→COMPLETED CAS plus owner/readiness/clock checks can publish. Record/consume it under owner serialization, bound work, retire it with the exact operation and never transfer it to a replacement. Do not reset deliveryClaimed, permit duplicate notification dispatch, add an unconditional second post, spin/wait, recursively schedule, or capture owner/operation/raw objects in ingress/delivery. Early UNRESOLVED still fails in the same atomic handoff; ordinary start/timeout reconciliation still bypasses notification admission.

Minimum separately authorized implementation evidence:
1. Deterministic saved callback plus proper queued scheduleDrain: early timeout has already reconciled no facts; inside rearm seam invoke callback to normal return/SCHEDULED, then deliver queued notification while owner busy. Require correct bounded final handling **without manual second drain/repeated notification**. Also cover the late rearm-clock seam.
2. Same helper reached through direct timeout, original start's deferred-timeout tail and ordinary callback drain's deferred-timeout tail. Bound any pending-work continuation; avoid recursive timeout rearm and preserve max8/original deadline.
3. Normal queued idle delivery and synchronous callback/start reconciliation still produce the diagnostic; early true/false/Exception and return-to-publication schedules remain fixed failure, no reopening.
4. Duplicate callback/notice, event/parent/profile replacement while work is deferred, exact handle/handoff mismatch, callback-then-throw, deadline−1/equality/+1, readiness loss and rearm false/Exception: targeted closure, comparator cleared, no raw error, no fresh-owner mutation, no gate refund/second call.
5. Preserve F1 failure-vs-completion CAS and all333 prior relevant cases; test count derived from actual methods. Fresh source/structural capture and dormancy scan. Exact implementation-head model/unit/debug/upload/overall CI reported truthfully.
6. Leave a post-implementation Astra Medium audit as the later review gate, not a second active task in D-139.

This audit implements none of that successor. No source/tests, MainActivity/KNApplication, G4/ordinary, legacy exclusion, readiness/permit/runtime, SDK/device/APK/provider/S/route/V/config/guidance/waypoint/Fuel/AWS/secrets/quota/version/model/product changes.

## 10. Documentation boundary

The new audit and the three current status/handoff/Fuel headers supersede the D-138 broad closure claim with F5-R OPEN while preserving historical test/CI facts. D-138 provenance remains historical implementation evidence, not independently established full closure. ASRA_DECISIONS needs no change to existing fail-closed/exact-owner policy. MASTER, PHASE PLAN, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE remain unchanged. Earlier successor statements below new authoritative headers are historical. Commit four docs, directly verify remote main and STOP.
