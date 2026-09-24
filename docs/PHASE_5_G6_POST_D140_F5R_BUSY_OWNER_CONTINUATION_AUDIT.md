# Phase 5 G6 — D-141 post-D-140 F5-R busy-owner continuation audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.** Direct main SHA guard matched `e10917f846b0f3d0cdce2224b12b7a2af077dedf` before modification. No source/test change, test/build rerun, SDK execution, runtime wiring or authorization.

## 1. Verdict and exact provenance

**A — F5 fully source-closed under the bounded admitted model.** D-140 closes F5-R; D-138's old notification-before-publication closure remains intact. No concrete D-140 source defect or smaller residual F5 blocker was found. F1/F2/F3/F4 retain their established bounded scopes. The bridge mechanics are sufficiently closed to select the next architecture prerequisite outside this state machine: **app-wide legacy factory exclusion + quiescence DESIGN / EVIDENCE AUDIT ONLY**.

Closure assumes the established exact-owner admitted scheduling model: seams return or throw Exception, accepted notifications/timers are actually serviced with owner progress, and clock/readiness checks still govern completion. It does not promise a positive diagnostic after deadline/readiness loss, forever-hung invocation, lost/never-serviced scheduler work, arbitrary wrong-owner dispatch, fatal VM/Error interruption, SDK callback release, or real Handler/SDK characterization. An early admitted notice does not freeze time or grant an execution permit.

| Provenance | Exact value |
|---|---|
| D-139 baseline | `5d70003edd253729b81123ef5c793a41a9316d23` |
| D-140 intermediate implementation | `8460db83891332062dfeb14d8510d094f1c11804` |
| Corrected final implementation | `34f3a0855563419915e703c6fdc952f90c86a441` |
| Guarded documentation main | `e10917f846b0f3d0cdce2224b12b7a2af077dedf` |
| Final implementation CI | run36028482022 / job107730950860 |

Fresh tree comparison confirms final implementation → guarded main changes only four documentation files; source/tests are identical. D-140 production diff is only ActiveGuidanceSnapshot.kt and BOnlyRealFactoryBridge.kt; test diff is only BOnlyTimeoutDeadlineCleanupTest.kt. The correction commit changes two assertion lines only. Read sequence followed MASTER → PHASE PLAN → CURRENT_HANDOFF → D-140 provenance → exact owner/core/bridge/gate/readiness/fake → five specified regression suites → D-139/D-138/D-137/D-136/D-135/D-134/D-133/D-132/D-130/D-128/D-125/D-117/D-119 evidence → final CI → MainActivity/KNApplication → TEST_STATUS/FUEL/DECISIONS. Line anchors below refer to guarded main.

## 2. Old F5-R and current responsibility transfer

The old trace is confirmed by D-139 and the exact D-140 diff: AWAITING_CALLBACK, no facts at timeout reconciliation, then late clock/rearm seam invokes the saved callback; post returns true, SCHEDULED publishes, delivery claims SCHEDULED(false) → SCHEDULED(true), generic drain returns OPERATION_IN_FLIGHT, no callback work is recorded, and the timeout tail returns PENDING. A later first eligible timer at the strict deadline fails. The intermediate old manual-drain test did not close this gap.

Current bridge :59–65 sends ADMITTED to `drainAdmittedBOnlyRealOperation(handle, handoff)`, EARLY_FAILED to the unchanged generic drain, and STALE nowhere. Owner :1387–1390 checks the actual current slot, exact handle reference/token, exact handoff identity and full `ownsRealOperation` predicate. Only AWAITING_CALLBACK or ISSUING with `realOperationTurn === operation` sets deferred work (:1391–1395). Idle delivery falls through to the ordinary owner reconciliation.

### Complete marker write inventory

| Location in ActiveGuidanceSnapshot.kt | Write | Meaning |
|---|---|---|
| BRealOperation :545 | initialization false | Boolean owner bookkeeping only |
| Exact admitted busy entry :1394 | true | Sole production-source true assignment |
| Final continuation :1368 | false | Consume pending callback work before reconciling |
| Positive completion :1498 | false | Literal completion cleanup |
| failRealOperation :1554 | false | Literal exact failure cleanup |
| BRealOperation.retire :549 | false | Literal cleanup before invalidate/close/comparator clear |

The field holds no candidate, error, A, graph, parent/profile, handoff copy, handle copy, gate or readiness. Its containing operation retains owner mechanics as before; this Boolean adds no SDK-facing capture. Generic/manual busy drain does not write true. Fresh source scan finds only the delivery's ADMITTED branch calling the new admitted entry.

The provenance's claim that completion/failure/retirement clear the marker is literally correct. The fail helper's early return for already COMPLETE/FAILED encounters states whose winning transition already cleared it; ownership loss routes through retirement, which clears it too. This is stronger than merely leaving a true terminal flag inert. No marker-cleanup documentation correction is required.

## 3. All owner-turn assignments and release paths

There are exactly four non-null assignments to `realOperationTurn`, one declaration initialized null, and four guarded null clears.

| Turn | Assignment | Last relevant external work and callback continuation | Release |
|---|---:|---|---:|
| startBOnlyRealOperation | :1199 | invocation/return reconciliation; optional deferred-timeout helper, then finishDeferredRealCallback :1263 | :1270 |
| direct drainBOnlyRealTimeout | :1291 | finishDeferredRealTimeout; finally callback helper :1295 | :1296 |
| generic drain main turn | :1411 | terminalize/reconcile; finally callback helper :1417 | :1418 |
| generic drain deferred-timeout secondary turn | :1422 | finishDeferredRealTimeout; finally callback helper :1426 | :1427 |

In the timeout helper, the first reconcile is :1310, late clock :1316, and rearm scheduler :1340. Its returning tail's identity/post/reentry checks finish before the caller's callback helper. No external seam occurs after that final helper returns and before that turn clears.

Start's normal path consumes the marker before evaluating realResult, so its returned result includes the continuation. Its earlier returns precede construction/use of this operation's callback or follow exact terminalization/retirement. Invocation Exception terminalizes and clears the marker; the later helper cannot rescue it. The outer Exception branch fails the still-owned operation or observes prior retirement. After :1263 only pure result construction and the guarded clear remain.

The ordinary drain's two turns are separate: the first helper is before the first release; the optional timeout helper has its own final callback helper and release. The interval between first clear and second assignment contains only local checks under the same synchronized monitor, with no injected clock, scheduler, context or callback. Later timeout work therefore cannot escape a final consume point. A first callback inside ordinary reconciliation's clock seam either becomes visible to that reconciliation and completes/fails, or its admitted busy dispatch records work for the finally helper.

### Why the busy different-operation case is unreachable

1. The only non-null `currentBRealOperation` assignment is installation at :1197. Start's initial gate (:1168) and final exact pre-install predicate (:1532–1535) require no current real operation and no active real owner turn. There is no external seam between the final check and installing the current slot/turn.
2. Timeout and generic drain obtain the exact current operation under the synchronized owner monitor and reject/record deferred timeout before any new turn if another turn exists. The generic secondary turn is installed after its own clear with no external seam in between.
3. Retirement at :2291–2292 retires and removes the current slot but deliberately does not clear the active local turn. A replacement parent may be created, but issuing a new B profile rejects an active real turn (:796), and installing a new real operation also rejects it.
4. All turn clears are exact-reference guarded in the owning method. None of the lineage/event paths swaps the current operation to another non-null operation or clears an unrelated active turn.

Thus, while a live exact current operation A exists, a non-null realOperationTurn B cannot differ from A through admitted source paths. The possible retirement interval is current=null with old turn=B; old dispatch is stale and new installation is blocked. Reflection/manual field corruption is not part of the source model. The generic OPERATION_IN_FLIGHT fallback cannot strand an admitted different-operation notice in reachable source.

## 4. Final continuation, reentry and terminal arbitration

`finishDeferredRealCallback` (:1366–1379) first checks and clears the Boolean, then requires exact ownership and AWAITING_CALLBACK, and reconciles once. Clear-before-reconcile consumes the already-transferred work; it is not a positive authorization test.

For that exact handoff the successful first delivery has already irreversibly set deliveryClaimed=true in the same AtomicReference. Reserve admits only EMPTY once; schedulingSucceeded only transforms UNRESOLVED; complete and close are absorbing. There is no reset to unclaimed SCHEDULED or EMPTY. Consequently a second ADMITTED notice cannot set the marker again during the final clock/readiness reconciliation. A duplicate delivery is STALE; a duplicate callback cannot reserve another response or create another delivery. A new operation cannot install during the old turn (§3).

The reconciler still requires current ownership, readiness, monotonic/epoch-valid clock strictly before the original deadline, neutral valid facts, and exact SCHEDULED facts-identity → COMPLETED CAS (:1495). It can complete without deliveryClaimed when start/timeout legitimately reconciles first, preserving D-138's synchronous inverse. Marker state is absent from that authorization.

A timeout can reenter clock sampling in the final callback reconcile and record timeoutDeferred. If reconciliation already completed, the helper's AWAITING_CALLBACK guard prevents failure from overriding success. If it still owns a pending operation with deferred timeout, it clears that work/ticket and fails TIMEOUT_REARM_FAILED; no recursive callback/timeout helper calls or unbounded work loop exist. With an actual admitted intact SCHEDULED handoff, ordinary returning reconciliation normally completes, fails or observes retirement, so this is a conservative defensive branch, not a new success entitlement.

| Schedule searched | Outcome |
|---|---|
| Old direct timeout late clock/rearm F5-R | marker consumed before direct timeout turn release |
| Start's deferred timeout late seam | consumed at :1263 before start result |
| Ordinary drain deferred timeout late seam | consumed in secondary-turn finally |
| Callback/delivery within ordinary or timeout reconciliation clock | facts are reconciled or finally consumes the marker |
| Callback/delivery within final callback reconciliation | no second admission for the same handoff |
| Rearm false/Exception after marker set | existing TIMEOUT_REARM_FAILED terminalizes first; no rescue |
| Timer synchronously reenters its own rearm | existing ticket mismatch/timeoutDeferred failure wins |
| Readiness loss | exact failure; no diagnostic authority |
| Original deadline -1 / equality / +1 | valid inverse / deadline failure / deadline failure |
| Callback followed by invocation throw | INVOCATION_EXCEPTION wins; marker cleared |
| Event or exact parent/profile retirement after transfer | retirement clears Boolean/handoff/comparator, removes slots |
| Replacement after old turn | distinct operation starts false; no inherited work/old-handle targeting |
| Cross-thread admitted dispatch while monitor held | waits for bounded owner progress; then exact idle reconcile or terminal/stale rejection; no same-thread busy-loss window |
| Already completed/failed/invalidated before helper | explicit cleanup plus phase/ownership gate prevents reopening |

No reachable valid predeadline admitted exact-owner notification was found that is forgotten after all admitted returning owner work. Expiry or readiness loss during later checks remains an established fail-closed result, not an F5 residual.

## 5. Seven-test claim map and limits

All seven new methods are in BOnlyTimeoutDeadlineCleanupTest.kt; the file contains17 @Test methods. Tests were read, **not rerun**.

| New method | Actual evidence | Limit |
|---|---|---|
| admittedRearmNoticeCompletesWithinTimeoutOwnerTurnWithoutManualDrain | start pending/no facts; timer0 early; rearm index1 invokes callback, publication returns, single queued notice gets busy response; timer0 itself returns diagnostic; later duplicate delivery null/callback no new post, calls1/gate CONSUMED | deterministic fake scheduler; later timer assertion is terminal stability, not rescue |
| admittedLateClockNoticeCompletesAfterTimeoutTail | sample1 is no-facts reconciliation; sample2 is late timeout clock; callback publishes/admitted busy there; same timer returns diagnostic | no real Handler timing |
| admittedNoticeInStartsDeferredTimeoutTailCompletesBeforeStartReturns | initial ticket synchronously deferred during start; rearm index1 later admits callback; start returns diagnostic | one deterministic start tail schedule |
| admittedNoticeInOrdinaryDrainsDeferredTimeoutTailCompletes | initial ordinary drain clock delivers timer, recording timeoutDeferred; rearm index1 admits callback; that outer drain returns diagnostic | ordinary drain starts the scenario; there is no additional drain after busy admission |
| rearmRejectOrExceptionAfterAdmittedNoticeWinsFailClosed | callback admitted first, then scheduler false/Exception; TIMEOUT_REARM_FAILED, closed facts, calls1/no refund | sanitization follows source fixed reason; no provider/SDK exception evidence |
| deferredNoticeRespectsReadinessLossAndTerminalRetirement | readiness loss causes READINESS_INVALID; event after marker set clears old Boolean, old delivery stale, fresh profile later succeeds | fresh replacement starts after old turn; simultaneous live old/new real operations are excluded by §3 proof |
| deferredNoticeKeepsStrictOriginalDeadlineAtMinusOneEqualityAndPlusOne | late clock advances to original -1/= /+1 and admits callback; diagnostic only at -1; captured old operation checked terminal for expiry | clock advances before tail validation; not evidence for every possible clock interleaving |

Principal success assertions occur before any duplicate delivery, duplicate callback or later timer check. No second notification or post-admission manual drain rescues them. The ordinary-drain test's one outer drain is the owner turn being tested. Callback-then-throw, early-notice false/Exception, abandoned INSTALLED, lineage and capture regressions are preserved prior tests/source proof, not additional D-140 tests. No dedicated new test claims universal concurrency, final-helper timeout defensive branch, production SDK wrapper field inventory or GC.

Fresh annotation inventory: **385 total − FuelInputEvidenceTest9 − FuelReachabilityTest36 =340 relevant**, comprising333 preserved +7 new. D-140 changes neither the old assertions nor any other test file; only its timing helper additionally records neutral delivery objects. This audit adds zero tests and zero new executed PASS results.

## 6. CI truth and correction history

Final [run36028482022](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36028482022), job107730950860, freshly read at exact implementation `34f3a0855563419915e703c6fdc952f90c86a441`:

| Step | Verified outcome |
|---|---|
| Model contracts | 479 pass / 0 fail |
| Android unit | PASS; :app:testDebugUnitTest; BUILD SUCCESSFUL in1m29s |
| Debug build | PASS; BUILD SUCCESSFUL in26s |
| Artifact upload | FAIL — artifact storage quota |
| Overall workflow | **FAILURE** |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

“385/0 Android” and “340/0 relevant” mean compiled source annotation inventory plus successful aggregate unit task. The fetched successful log does not enumerate every testcase or independently print a385-case transcript. The six-second Gradle post-action is cleanup, not another test result.

Intermediate run36028057713 at8460db8 had385 tests/one failed new assertion from rereading a retired current slot. The final correction captures oldOperation before retirement and asserts on it. This is correction history only, not final PASS evidence. No tests/build/workflow rerun, artifact/quota action or device execution occurred in this audit.

## 7. F1–F4 and structural dormancy

| Finding | Preserved bounded closure |
|---|---|
| F1 | Core unchanged. UNRESOLVED early notice → SCHEDULING_FAILED; post false/Exception sticky; positive exact SCHEDULED → COMPLETED CAS. Boolean is not authority |
| F2 | Exact captured lineage, final pre-install/post-context ownership checks and INSTALLED terminalization remain; all D-140 new mutation is exact-operation targeted |
| F3 | Original immutable deadline, ceil delay, one-use tickets, early rearm, stale rejection, MAX_REAL_TIMEOUT_REARMS=8, false/Exception failure retained. Callback helper never resets cap/extends deadline or creates another timer; its only ticket clearing while pending also terminalizes |
| F4 | Ingress four fields handoff/comparator/handle/timing; delivery two fields handoff/handle unchanged. Deferred work is owner-local Boolean |

F4 remains direct-capture closure only. Production timing/Handler closures still reach owner indirectly; owner's current guidance/tombstone and bounded retired reference history can reach A. This is distinct from an SDK callback directly holding the old retired operation's parent/profile. Nested production SDK wrapper compiled-field inventory and SDK callback release remain unproven, not reclassified by D-140.

Fresh guarded tree256 entries, untruncated, no AGENTS.md;81 non-test source/config files and22 Android test Kotlin files scanned, including29 main Kotlin files.

| Inventory | Result |
|---|---|
| Product/runtime B-only bridge caller | 0 |
| Production readiness / permit issuer | 0 / 0 |
| MainActivity / KNApplication B-only wiring | 0 / 0 |
| New bridge / historical MainActivity / total factory expressions | 1 / 3 / 4 |
| Exact factory locations | BOnlyRealFactoryBridge :121; MainActivity :725, :761, :3171 |
| App-wide once | OPEN / NOT ENFORCED |
| Version | 0.5.21 / code50 |
| MASTER / PHASE PLAN | v1.5 / v1.5 |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch / Fuel | false / OFF |
| Real SDK characterization / call authorization | NONE / NO |

Definitions and internal bridge-to-owner mechanics are not product callers. Production gate remains unavailable; readiness/binding producers are isolated test realm. MainActivity sdkInitialized and KNApplication.install do not issue B-only readiness/permit.

## 8. Exactly one next prerequisite and minimum evidence

Select **app-wide legacy factory exclusion + quiescence DESIGN / EVIDENCE AUDIT ONLY — GPT-6 Astra / Medium**.

D-125 §7 requires one total factory invocation across the future authorized interval, after initial A setup. Current bridge-only gate cannot enforce that interval. Fresh MainActivity source shows G4 provider admission :673 → first factory :725 → baseline route :745 → route callback → second factory :761. Ordinary navigation schedules Thread :3170 and enters factory :3171; rejecting a later trip completion does not undo an already-entered call. Disabling a UI button is insufficient.

| Candidate | Ordering |
|---|---|
| Legacy exclusion + quiescence design | **Earliest selected**: define the app-wide counted boundary and close/arm race around all actual entries/continuations |
| Trusted production readiness/lifecycle transport design | Still required; independently designable later, does not exclude legacy entries |
| Production permit/arming design | Cannot make meaningful authorization before all-entry exclusion/quiescence is specified |
| Combined design | Not proven inseparable; do not expand into all three |
| Smaller bridge repair | None justified by this source audit |

Minimum next-audit evidence, with no implementation:
1. Re-enumerate all actual factory expressions and ingress/worker/provider/factory/route continuations that can reach them, including already admitted work.
2. Specify a common admission-close and quiescence-to-arm ordering: legacy admission closed; no factory in flight; no queued/chained continuation capable of later entry; no ordinary pending worker at the arm boundary. Account for uncertain callbacks, timeout and cancellation that do not prove SDK completion.
3. State how the boundary is synchronized across threads and Activity/lifecycle changes; how late legacy attempts fail closed; how initial A setup is outside the counted interval; and how no refund/rearm/replay remains enforced.
4. Produce a deterministic evidence/test matrix for races between admission, pending worker, first callback/route continuation, close, quiescence and future arm; specify later implementation/CI prerequisites without running them now.
5. Keep readiness transport and permit issuer absent; define interfaces/dependencies only. No current/synthetic S, device evidence or SDK execution is the next prerequisite.

## 9. Decision table

| Question | Answer |
|---|---|
| Concrete D-140 defect found | NO |
| F5-R closed / whole F5 source-closed | YES / YES, bounded admitted model |
| F1 / F2 / F3 / F4 closed | YES / YES / YES / YES, established scopes |
| callbackDrainDeferred authority / raw SDK payload | NO / NO |
| Marker true only exact admitted busy source path | YES |
| Completion/failure/retirement literally clear marker | YES |
| Direct timeout tail / late clock / rearm covered | YES / YES / YES |
| Start / ordinary-drain deferred-timeout tails covered | YES / YES |
| Any owner-turn release strands marker | NO |
| External seam after final consume returns before its turn release | NO |
| Busy different-operation residual possible | NO under source invariants |
| Manual second drain / second notification needed | NO / NO |
| Duplicate delivery / duplicate callback safe | YES / YES |
| Terminal-before-continuation / event/replacement safe | YES / YES |
| Readiness loss / rearm false or Exception safe | YES / YES |
| Strict deadline / callback-then-throw preserved | YES / YES |
| F1 positive CAS unchanged | YES |
| F3 incorrectly changed / F4 capture regression | NO / NO |
| Product/runtime caller / production readiness issuer / permit issuer | NO / NO / NO |
| New / historical / total factory expressions | 1 / 3 / 4 |
| App-wide once enforced | NO |
| Bridge mechanics closed enough for next runtime-preparation design prerequisite | YES |
| Real call authorization justified | NO |
| Current S / synthetic S / physical evidence / real SDK execution next | NO / NO / NO / NO |
| New smaller blocker | NO |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |

Changed files for this audit: this document, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md only. ASRA_DECISIONS, MASTER/PHASE v1.5, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE are unchanged. The document commit and final remote-main identity are reported at closeout; no self-referential SHA is fabricated in the commit body.

### NEXT EXACT TASK

**GPT-6 Astra / Medium — app-wide legacy factory exclusion + quiescence design/evidence audit only**, bounded by §8. Do not implement it in D-141. No source/tests, readiness wiring, permit issuance, MainActivity/KNApplication/G4/ordinary modification, SDK/provider/APK/device work, or authorization. Commit this audit's documentation, verify remote main, and STOP.
