# Phase 5 G6 — D-129 post-D-128 scheduling-arbitration audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.**
Guarded main `f4d146b01f6aee37f89f561964cb833ac646ec48` matched.
Audited implementation `04a6bb882cb9287e3b365532f56c3d3dd8a8629c`.
Source line numbers below refer to that implementation, whose source is unchanged at guarded main.

## 1. Verdict and one successor

**D-127 F1 is source-closed within the admitted source/offline scope; its deterministic test is adequate for that exact counterexample.** No remaining incorrect-positive arbitration race, gate escape or new SDK entry was found. The positive result still requires the exact scheduled-state CAS.

**Earliest remaining blocker: F2, installed-operation terminalization.** A concrete pre-consume readiness-loss schedule leaves INSTALLED/PENDING with A and consumed profile retained; even explicit deadline drain cannot close it. Select exactly one next task: GPT-6 Sol Medium narrow F2 installed-operation terminalization repair (§9). No implementation is performed here.

F3 and F4 remain concrete OPEN findings. This audit also records **F5**, a newly identified D-128 successful-post notification ordering gap in the admitted injected timing realm (§6). It is a bounded liveness issue, not F1 reopening or a demonstrated production Handler failure. It is not a smaller/earlier blocker than F2: F5 is recoverable by a later valid owner drain and an effective deadline turn, whereas F2 ignores even that deadline turn. F5 is not another active successor.

No Kotlin/Java/test changes, tests/build/rerun, APK/device/SDK/provider activity, runtime wiring, readiness/permit issuance, authorization, AWS/secrets/quota or version/product changes. Existing CI was read only. Documentation paths are excluded from the Android workflow trigger.

## 2. Exact atomic state and owner ordering

BOnlyOperationCore.kt has one AtomicReference<State> **per BOnlyScheduledCallbackHandoff**. The older fake mailbox has its own separate cell; there is no independent Boolean granting real completion. States are Empty, Unresolved(facts), Scheduled(facts), SchedulingFailed, Completed and Closed. Facts are a copied immutable four-Boolean value; the exact same stored facts reference is carried from Unresolved to Scheduled.

| Action | Linearization and permitted outcome |
|---|---|
| reserve | CAS Empty→Unresolved(copy); only one first callback wins |
| schedulingSucceeded | CAS exact Unresolved object→Scheduled(same facts); callback calls only after scheduleDrain returned true |
| schedulingFailed | CAS exact Unresolved object→SchedulingFailed; false or caught Exception, fact-free |
| complete | CAS exact Scheduled object→Completed, only if stored facts === owner-local candidate |
| retire | getAndSet(Closed), atomically removing any payload |

Empty never returns after reservation/closure; no reset, reopen or ABA path exists. Duplicates see Unresolved/Scheduled and drop, or terminal state and drop stale. Only RESERVED enters the post branch, so duplicate callbacks cannot schedule again. A first reservation already racing retirement may still schedule its stale opaque handle; this does not reopen the cell or give a duplicate a new attempt.

| State when methods contend | What can win |
|---|---|
| EMPTY | One reserve CAS or retirement; success/failure publication and completion cannot advance it |
| UNRESOLVED | Success CAS, failure CAS or retirement; only one can replace that exact state. complete returns UNRESOLVED |
| SCHEDULED | Exact-facts completion CAS or retirement. schedulingFailed/schedulingSucceeded cannot change it |
| SCHEDULING_FAILED | No completion/reservation/success; retirement may replace it with CLOSED for cleanup |
| COMPLETED | No second completion/reservation/failure; retirement may replace it with CLOSED for cleanup |
| CLOSED | All attempts remain stale/false; repeated retirement stays CLOSED |

The same admitted first callback invokes either success or failure once, not both. Even hypothetical concurrent calls to the neutral methods cannot create both a scheduling-failure winner and a completion winner. COMPLETED→CLOSED is intentional payload-free cleanup, not a second conflicting result.

Current reconcileRealOperation, ActiveGuidanceSnapshot.kt:1277–1331:
exact current op and AWAITING_CALLBACK → pre-clock scheduling-failure check → clock/exact ownership/strict inherited deadline → readiness → scheduling-failure check → candidateFacts → final clock/exact ownership/deadline/readiness → shared classifier → handoff.complete(exact facts) → phase.complete → handoff.retire → comparator null.
Only COMPLETED from that final arbitration records the positive owner phase. UNRESOLVED and STALE cannot publish. SCHEDULING_FAILED invokes targeted failRealOperation with fixed CALLBACK_DRAIN_SCHEDULING_FAILED.

The owner monitor serializes observer event/phase transitions. There is no external hook between successful completion CAS and recording phase COMPLETE/closing/nulling. An event during the final clock retires the exact operation and invalidates ownership before publication. An event after a successfully linearized completion may invalidate future usability while the already-observed diagnostic remains historical; that is not stale completion or renewed authority. complete after prior CLOSED is STALE. Once success cleanup closes the handoff, the separate owner COMPLETE phase intentionally remembers the diagnostic, with all execution flags false.

### F1 exact schedule, revisited

1. Callback reserves valid facts and enters unresolved scheduleDrain.
2. Invocation returns normally; owner enters AWAITING_CALLBACK and obtains the neutral facts reference.
3. scheduleDrain returns false; callback CAS Unresolved→SchedulingFailed wins and removes cell payload.
4. Owner resumes after its final valid clock/readiness checks.
5. complete(facts) observes SchedulingFailed, cannot CAS Scheduled→Completed, and owner fails/closes/clears comparator.

**Positive is impossible in this order.** Conversely, a true post followed by Unresolved→Scheduled and a current owner's exact-facts completion CAS still gives B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY. Success publication already won means a later schedulingFailed call returns false. Retirement that won before completion makes a stale local copy unusable.

### Cleanup limits, not F1 reopening

A current, non-inflight AWAITING operation whose handoff is already SCHEDULING_FAILED at entry is converted to typed failure by the next owner reconciliation, even before deadline. Exact-handle checks reject stale operations; active invocation rejects reentrant drains as in-flight and normally reconciles on return. Events may retire instead of returning a scheduling-specific failure, and an earlier invocation/clock/classifier failure may legitimately determine the terminal reason.

Do not read “next owner turn” as an unconditional guarantee for every overlap. A failure can publish after the second failure check but before candidateFacts reads: candidateFacts then returns null and that turn returns PENDING. A subsequent eligible turn observes failure; no positive or resurrection occurs. Similarly, no future owner turn means no guaranteed phase/comparator cleanup, although SCHEDULING_FAILED already contains no facts and permanently prevents success. This is delivery/cleanup liveness, distinct from F1's diagnostic correctness. F2's INSTALLED skip and F3's early timer remain relevant.

## 3. Test truth: all twelve D-128 methods

The fresh exact test source contains twelve @Test methods. The fixture's timing is injected, onMain always true, timeout only records a handle, and ordinary post returns a configured Boolean. These are fake/offline scheduling claims, not Android Handler delivery, actual SDK callback context, GC lifetime or device evidence.

| Test method | Actual coverage and limit |
|---|---|
| ownerAlreadyHasFactsWhenSchedulingFailureWinsCannotPublish | Callback signals entered only after reserve. Invoke waits for entered then returns. Clock hook is installed inside invoke after preflight clocks; its second sample is the post-candidate final clock. It releases false and waits for callback finished, then requires typed failure, consumed gate, CLOSED/no facts, comparator null and one call. Worker exceptions are propagated to assertion. Adequate exact F1 schedule; no sleeps |
| successfulPostBeforeOwnerReconcileStillProducesDiagnostic | Synchronous successful post and simulated positive; guards against blanket rejection |
| unresolvedPostCannotPublishAndLaterSuccessfulPostCanComplete | Initial owner remains pending while worker post unresolved; after release/worker finish an **explicit manual drain** succeeds. Does not prove queued notification cannot be lost (§6) |
| falseBeforeOwnerReadsFactsFailsWithFixedReason | Synchronous false before invoke returns; fixed failure and terminal storage |
| schedulingExceptionIsSanitizedAndCannotEscapeCallback | Synchronous post Exception; fixed reason and no raw message |
| asynchronousSchedulingExceptionCannotEscapeOrPublish | Start already returned pending; foreign callback throws from post; escaped holder stays null; later explicit drain fails with fixed reason. Does not rely on original invocation try/catch |
| explicitPredDeadlineDrainAndAtDeadlineCloseSchedulingFailure | Manual drain before deadline and exactly at deadline after failure. Failure is observed before clock check; this is not an autonomous timer/exact-deadline scheduling test |
| duplicateAndLateCallbackCannotRescueOrScheduleAgain | Duplicate after scheduling failure and late callback after owner failure; posts stays one, no rescue |
| eventInvalidationWhilePostUnresolvedIsTargeted | Clock reentry invalidates while worker post unresolved; old timeout handle rejects, gate consumed. One generic event, not every lifecycle family; worker Throwable is not captured into a main-thread assertion here |
| replacedParentAndProfileAreUnaffectedByOldFailedCallback | New parent/profile issued while old post unresolved; old false/handle cannot damage it; separate isolated gate stays ARMED then simulated new operation succeeds. Parent+profile replacement together, not every independent replacement variant |
| callbackThenThrowWhileSchedulingUnresolvedNeverCompletes | Invocation throws after worker enters post; owner fails/closes/clears before successful post can publish. Worker Throwable is not captured into a main-thread assertion here; actual wait/release ordering remains present |
| sameAtomicCellMakesFailureOrCompletionTheOnlyWinner | Sequential direct state ordering and absorbing closure; does **not** concurrently race four methods or directly test equal-but-distinct facts identity. The CAS/source proof supplies those bounds |

The two worker-error-reporting limitations narrow those tests; they do not invalidate the independently traced source or the main F1 test, which does capture worker errors. No new test run or count was added by this audit.

D-126 preserved tests still establish bounded matrix/throw/readiness/one-shot behavior; they do not cover installed readiness loss, actual early timer delivery, all callback capture graphs or F5. Existing no-callback deadline tests manually advance clocks/drain. The test named cross-owner graph freshness does not itself assert all cross-owner reference inequalities; D-123 graph evidence remains separately scoped.

## 4. Fresh F2 trace: selected earliest blocker

Source is still ActiveGuidanceSnapshot.kt:1183–1209 and :1260–1267, not an assumption from old prose:

1. Valid isolated owner, exact parent/profile and current test readiness, gate ARMED.
2. start installs currentBRealOperation and consumedBProfile; phase defaults INSTALLED, comparator contains exact parent A.
3. scheduleTimeout successfully records the exact handle. Its admitted test seam calls controller.loseForeground(), clearing attachment **without an observer owner event**.
4. Final clock is valid and ownership unchanged. At :1207 readiness.isCurrent is false.
5. :1209 returns realResult without fail or retire; finally clears only realOperationTurn.
6. Result is B_FACTORY_REAL_PENDING; handoff EMPTY, phase INSTALLED, gate still ARMED, no invocation.
7. A later exact-handle drain, including timeout at/after deadline, passes identity/inflight checks but :1267 returns current result because phase is not AWAITING_CALLBACK. It never samples deadline or fails.
8. Restoring readiness does not unconsume the profile or remove current operation. The exact attempt remains blocked by consumedBProfile/currentBRealOperation. Another profile/parent issuance or authority event can retire it.

This retains current operation, consumed profile, parent/profile and comparator A until unrelated retirement. It does **not** call SDK or produce positive facts, and does not consume/refund the gate. Existing one-shot policy intentionally also retains terminal tombstones; the defect is an abandoned **nonterminal** operation and an ineffective explicit deadline turn, not a right to retry the same profile.

Injected timing.onMain can similarly flip false after installation. Fixed Android thread identity does not spontaneously change without a hop; the readiness-only schedule already proves F2 without inventing that production behavior. Production readiness issuance remains absent, so this is an admitted dormant/test-source defect to close before lifecycle/permit wiring.

## 5. F3 and F4, independently re-evaluated

### F3 — strict deadline and timer delivery

:1189–1192 computes remaining nanos using lastLiveClockNanos and floors to whole milliseconds with minimum1. Final profile preflight after graph preparation already updated lastLiveClockNanos; do not charge all graph-preparation elapsed time again.

For remaining 10.9ms and 0.1ms between sample and timer registration, requested delay10ms can deliver at elapsed10.1ms, still 0.8ms before deadline. AWAITING operation with no callback facts passes the strict clock check, candidateFacts returns null and drain returns PENDING. No reschedule exists in owner or fixed timing. Without another event/callback/manual drain it can remain pending past the deadline. Handler jitter is not asserted; this is a permitted source schedule, not a measured Android timer.

Every later AWAITING reconciliation rechecks the unchanged strict now<deadline predicate. **F3 does not extend authorization**; later deadline drain fails. It is missed autonomous cleanup and resource retention. Ceil conversion would avoid the arithmetic early-fire example under normal timing assumptions; an early-delivery-aware rearm or absolute-deadline abstraction would require explicit delivery/clock assumptions and targeted cancellation, not a permission extension. No such repair is implemented.

F2 and F3 share cleanup consequences but have different causes: phase gating/abort terminalization versus timer rounding/delivery. A broad timeout rewrite is unnecessary to fix F2, and ceil/rearm cannot make current INSTALLED drain reconcile. Do not bundle them for convenience.

### F4 — exact direct capture, conditional lifetime

Callback :1221–1237 references operation.comparator, operation.handoff and operation.handle plus timing. BRealOperation retains parent and profile.parent; LiveLease.tripReference is A. Thus source has callback→operation→parent→A despite comparator.set(null) in explicit COMPLETE/FAIL/retire paths. An owner event closes the handoff and clears current operation but cannot sever immutable parent fields in a callback-retained object.

The fake invoker explicitly stores the callback and demonstrates a possible retained reference. Whether KNSDK or its implementation retains it after completion, and for how long, is UNKNOWN here. No actual production leak duration, GC result or SDK lifetime guarantee is inferred. This is an avoidable direct source reference graph conflicting with the narrow comparator-lifetime intent, not a claim about proven real-world memory growth.

Returned candidate B remains callback-local; no candidate getter/raw error detail or B retention was introduced. A late callback with cleared comparator meets closed/failed handoff and cannot produce a fresh positive.

A future minimal F4 repair could capture handoff + separate comparator AtomicReference + opaque handle + timing in a small callback context instead of full operation/parent/profile. This removes the **direct** operation→parent edge, but fixed timing itself captures owner and existing owner lifetime/history may retain A. Therefore this shape cannot be advertised as universal A garbage collection; its exact target and remaining reference graph need review. F4 is not closed by this audit.

## 6. New D-128 finding F5: successful post can be serviced before success publication

**Concrete source liveness gap in the admitted isolated timing realm; no wrong-positive or SDK-entry counterexample.** The code publishes SCHEDULED only after scheduleDrain returns true; the successful-post branch emits no new owner notification.

Legal injected schedule:
1. Invocation has already returned and operation is AWAITING_CALLBACK with valid owner/readiness/deadline.
2. A foreign simulated callback with injected approved context reserves facts.
3. scheduleDrain enqueues the opaque handle and returns true; callback thread is preempted before :1236 publishes success.
4. The queued owner drain executes and uses current facts, but complete returns UNRESOLVED, so that notification is consumed without completing.
5. Callback resumes and CAS-publishes SCHEDULED. There is no second post or automatic owner reconciliation on publication.
6. If no further predeadline owner turn occurs, the valid candidate never becomes positive. An effective deadline turn fails/closes it; F3 can separately undermine that fallback.

This needs no owner call/wait inside raw ingress, reflection or hostile module access; a scheduler/thread interleaving suffices. D-126 would have completed from reserved facts in the corresponding order; D-128 correctly forbids that until scheduling success but lacks a notification coordination guarantee. Existing unresolved-handoff test supplies a manual drain after success and does not cover notification delivery before success publication.

Scope is important: for the fixed production timing, an approved callback runs on main and the posted drain also runs on main, so it cannot run until that callback turn publishes success and returns. Off-main production callback facts have contextApproved=false. There are also zero product callers and the production gate cannot consume. Thus F5 is **not** a proven defect in current fixed production Handler execution, nor grounds to weaken F1's SCHEDULED requirement. It is an unresolved availability guarantee of the admitted arbitrary timing abstraction.

F5 is recorded OPEN without an additional active repair. It does not supersede F2: normal later drain can process it and the deadline path works absent F3, while F2 cannot be ended even by a correctly delivered deadline drain. No smaller new positive/retirement arbitration defect was found. A later audit must decide whether to coordinate notification and publication or tighten the admitted timing contract; this audit implements neither.

## 7. Dormancy, regressions and CI truth

Fresh guarded-tree scan: 241 entries; **87 non-doc/non-test/non-placeholder source/config files** read, no failed reads. Includes Android main/resources/manifest/build, iOS, backend/scripts, shared contracts, infrastructure and workflow. All requested bridge/gate/readiness references inspected; no UI/service/worker/receiver/voice/Fuel runtime B-only path.

| Inventory | Result |
|---|---|
| Product/runtime bridge callers | 0 |
| Production readiness issuers / permit issuers | 0 / 0 |
| MainActivity / KNApplication bridge wiring | 0 / 0 |
| New B-only factory expression | 1, BOnlyRealFactoryBridge.kt:69 |
| Historical expressions | 3, MainActivity.kt:725, :761, :3171 |
| Main-source total | 4; app-wide once NOT enforced |

MainActivity's G4 second call remains reachable through an earlier factory/route continuation; ordinary factory remains inside a worker Thread. UI disabling alone would not exclude either. install/initializeWithAppKey and existing lifecycle invalidation do not produce BOnlySdkReadiness. MainActivity and KNApplication blobs remain respectively `61b4d0f515b778db7a8aa57590ea4cda4a22e794` and `38803f606405bf327b795d77c57df872b37310f6`.

Fresh D-126 source comparison confirms BOnlyFirstResponseMailbox body, shared phases/classifier, BOnlyFakeOperation.kt and fake owner start/drain body unchanged. D-117 single-cell CLOSED and D-119 ordinary no-op construction remain; no real scheduling states leak into fake evidence. D-123 graph preparation, stage-only hooks and immutable profile inputs remain unchanged.

Production gate stays process-shared testRealm=false, UNAVAILABLE by default; consume immediately rejects. No arm/reset/refund/import/replacement path. Fixed production receiver/timing cannot be paired with an isolated gate through admitted bridge factories; test readiness cannot bypass production gate. Kotlin visibility is a source/module boundary, not hostile-JVM security.

Real result flags remain false for planningDispatch/executionAuthorized/factoryAcceptanceProven, Fuel OFF, SAME_CONTEXT_UNPROVEN, atomicity UNPROVEN. Maximum positive is B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY. Actual emitted reasons are fixed, exceptions discarded; arbitrary fabricated internal String DTOs are not a sanitizer guarantee. New handoff contains only neutral facts and state, no raw candidate/error/KNTrip getter. Gate semantics are untouched.

Exact-head CI freshly re-read:
`04a6bb882cb9287e3b365532f56c3d3dd8a8629c`, [run35991403177](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35991403177), job107606109879.
Model PASS; Android unit PASS (1m19s); debug compile PASS (23s); artifact upload FAIL — storage quota; workflow overall FAILURE.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**
12 new D-128 +284 preserved = **296 relevant / 0 FAIL**, compiled @Test inventory plus successful aggregate Android unit task, NOT testcase-by-testcase transcript. D-129 adds no execution/PASS count. The earlier11-test run is not evidence for the final added async test. Compilation/offline simulation does not prove real SDK characterization, app-wide once, factory acceptance or authorization.

## 8. Priority and final decision table

| Finding | Wrong positive / unintended SDK call found? | Retention/availability | Why this priority |
|---|---|---|---|
| F2 | NO / NO | Abandoned INSTALLED retains A/profile and blocks exact attempt; even delivered deadline drain fails to clean up | **First:** close every installed abort before lifecycle/permit transport |
| F3 | NO / NO | Early sole timer can miss cleanup; later explicit deadline drain works | Independent timer invariant after owner can terminalize every phase |
| F4 | NO / NO | Additional A reference lasts while callback is retained; actual SDK retention unknown | Direct capture boundary still required, but no demonstrated owner/diagnostic escape |
| F5 | NO / NO | Injected successful drain can arrive too early; later drain works; fixed approved-main path serializes it | Not earlier than F2; carry forward, not an active second task |

| Required question | Answer |
|---|---|
| Concrete new D-128 defect found? | YES, F5 limited to admitted injected-timing liveness |
| F1 source-closed? | YES |
| F1 deterministic test adequate? | YES for its exact schedule |
| Positive requires SCHEDULED→COMPLETED CAS? | YES |
| Scheduling failure can still permit positive? | NO when failure won; cannot replace scheduled/completed state later |
| Retirement can still permit positive? | NO if retirement won before completion; valid earlier completion may remain historical |
| Duplicate callback can reschedule? | NO |
| Fake path changed semantically? | NO |
| Product/runtime bridge caller? | NO |
| Production readiness issuer? | NO |
| Production permit issuer? | NO |
| New / historical factory expressions? | 1 / 3 |
| App-wide once enforced? | NO |
| F2 still concrete? | YES, INSTALLED/PENDING survives even exact deadline drain |
| F3 still concrete / extends authority? | YES / NO; missed autonomous cleanup |
| F4 still concrete / retains candidate B? | YES / NO; direct callback-held A lifetime conditional on callback retention |
| New smaller/earlier blocker found? | NO; F5 does not outrank F2 |
| Call authorization justified now? | NO |
| Current S / synthetic S needed next? | NO / NO |
| Physical evidence / real SDK execution needed next? | NO / NO |

## 9. Exactly one NEXT EXACT TASK: narrow F2 terminalization repair

**GPT-6 Sol Medium — F2 installed-operation terminalization only.** Guard remote main against the commit containing this audit; STOP on mismatch.

Minimum future implementation invariant: an exact installed operation abandoned before gate consumption cannot escape start as orphaned PENDING. After post-install readiness/context refusal, terminally fail/close the captured still-current operation and clear comparator; preserve gate state and zero invocation. If ownership was already lost, target no replacement. Preserve active owner-turn/ISSUING reentry exclusion. A timeout/explicit drain with no active start turn must be able to terminalize an abandoned INSTALLED operation instead of skipping all checks; never promote it to ISSUING or invoke as a recovery action.

Retain existing one-shot/no-retry semantics. Terminal profile tombstones may remain intentionally; do not unconsume profile, refund/rearm gate or recreate readiness as a convenience. Subsequent valid parent/profile issuance must remain isolated and work under its own exact binding. Define a fixed sanitized abort reason. No new runtime issuer/caller, graph policy, factory expression, timer rounding/rearm change or capture restructuring.

Minimum evidence in that future implementation:
- Readiness-only loss in successful timeout scheduling with valid final clock; result terminal, no calls/consume, handoff CLOSED and comparator null.
- Injected context refusal after installation, and readiness loss in final clock seam; distinguish fixed main semantics.
- Exact timeout/manual drain before/at/after deadline; no INSTALLED orphan beyond an owner turn, no deadline grace.
- Reentrant active-start/invoking drain still cannot interfere; wrong/stale handle cannot touch replacement.
- Parent/profile/event supersession during abort cleanup preserves replacement and gate state; restoration cannot retry consumed profile.
- Preserve F1 false/exception/old-local-facts arbitration, no-refund, normal success, fake D-117/D-119 semantics and all296 relevant baseline cases; exact implementation-head offline/unit/compile evidence with honest overall CI status.

F3, F4 and F5 remain OPEN and explicitly outside that one repair. A post-implementation review must reassess them before choosing another prerequisite. Do not proceed to legacy exclusion, readiness/permit wiring, executable provenance or SDK authorization.

Version0.5.21/code50; MASTER/PHASE v1.5; G6-ACTIVE=OPEN; G6-EXEC=OPEN; planning_dispatch=false; Fuel mutation/execution OFF. Factory acceptance/SAME_CONTEXT/atomicity UNPROVEN, active KNTrip untouched, A-remain non-arithmetic. Current/synthetic S NO. MASTER, PHASE, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged. Commit only this audit and necessary handoff/status/Fuel documentation, verify main and STOP.
