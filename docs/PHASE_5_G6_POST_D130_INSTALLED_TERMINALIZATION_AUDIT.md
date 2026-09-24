# Phase 5 G6 — D-131 post-D-130 installed-operation terminalization audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.**
Guarded main `6fd1b984aa0b987a588b8fc2878d9fddefb25af8` matched.
Audited implementation `3cd324a454e402b7a5b89d1a51150c0d48d260db`; line numbers below refer to this unchanged source at guarded main.

## 1. Verdict

**D-130 closes the original still-owned, post-install readiness/context-refusal counterexample. It does not establish the broader no-orphan invariant across all admitted context seams.** Newly identified **F2-R**, an inherited final-context/ownership validation gap, still lets a stale operation be installed after an owner invalidation in the last pre-install onMain predicate. It returns INSTALLED/PENDING; even a correctly delivered deadline drain rejects ownership before cleanup. No test was executed to produce this finding: §3 is an exact source counterexample.

Concrete defect in current D-130 source: **YES**. Introduced by the D-130 diff: **NO**; the gap predates it. Unqualified F2 source-closed: **NO**, although the original three tested abort schedules are repaired. This is not F1 reopening or a demonstrated production Looper failure.

Select exactly one next task: **GPT-6 Sol Medium narrow preconsume owner-lineage revalidation around context seams (F2-R)** (§9). Its two validation points are the same boundary problem, before installation and before gate consumption. F3/F4/F5 remain OPEN and are not bundled. No source/test change, tests/build/workflow rerun, SDK/device/APK/provider/runtime/authorization or AWS/secrets/quota activity in D-131.

## 2. What D-130 correctly fixes

Old source at :1207–1209 returned realResult directly on readiness/context refusal after operation installation. Phase was INSTALLED, handoff EMPTY, comparator A retained, consumedBProfile/currentBRealOperation occupied, isolated gate ARMED, calls0. Old drain skipped every phase except AWAITING_CALLBACK.

Current source:
- :1183–1187 installs exact operation and conservative profile tombstone and sets realOperationTurn.
- :1198–1207 samples final clock, rechecks ownership and strict clock, then ownership again.
- :1208 evaluates context before readiness. If either refuses, :1209 calls exact failRealOperation with PRE_CONSUME_READINESS_OR_CONTEXT_INVALID before gate.consume at :1212.
- failRealOperation :1370–1380 first checks exact ownership and terminal phase, then sets FAILED, fixed reason, handoff CLOSED and comparator null. This path leaves gate unchanged and never reaches call.invoke.
- A successful timeout seam revoking readiness, a valid final clock seam revoking it, and the final context seam revoking it while returning true all fail as intended. Context false after installation also fails. These are admitted isolated timing/readiness schedules; fixed Android onMain is a predicate on thread identity, not a spontaneous thread change.
- Ordinary owner-event invalidation after installation already retires the old operation. The ownership-false return then reports that captured old INVALIDATED result; it does not call fail against a replacement.
- consumedBProfile remains a deliberate tombstone on the readiness/context failure path. Same profile cannot retry after context restoration. Later exact profile issuance, after the active turn returns, retires old operation and replaces the profile/tombstone. No gate refund/rearm.

Current drain :1262–1280 checks exact handle reference, token and current ownership before mutation; then excludes any active realOperationTurn or ISSUING phase; only then accepts INSTALLED or AWAITING_CALLBACK. terminalizeAbandonedRealOperation :1282–1304 rechecks exact ownership, samples clock, checks ownership again, and fails either strict clock/deadline or the abandoned preconsume turn. It cannot set ISSUING, consume gate or call an invoker.

For an owned abandoned INSTALLED:
- before deadline: terminal fixed preconsume failure even if readiness later recovers; a departed start turn cannot resume;
- now == deadline or later: DEADLINE_OR_CLOCK_INVALID and exact-parent retirement;
- rollback/epoch mismatch/clock exception: existing sanitized terminal cleanup;
- clock reentry retiring/replacing owner: no replacement mutation.
liveClockValid :2037–2040 requires matching epoch, nondecreasing time, and strict now < original deadline. fail then retireExactLiveLease checks parent identity; common retirement closes both real/fake operations and clears current authority. FAILED phase is preserved by invalidate, so the captured return remains typed failure after parent retirement.

These source guarantees depend on the operation having been validly installed and still owned. F2-R violates that premise before installation, so the new drain deliberately cannot repair it by indiscriminately cleaning stale handles.

## 3. F2-R: context callback runs after the last lineage check

### R1 — stale installation after legitimate owner event

Source :1177–1181 evaluates in this order: checked status → checked/profile identity → currentBProfile identity → currentLiveLease identity → consumed profile → readiness → **timing.onMain() last**. No lineage/current-operation/event revalidation follows that last external predicate before :1183–1187 writes owner state.

An admitted isolated schedule, using the same onMainCheck-style seam already present in D-130 tests:
1. Start with valid parent P/profile Q, readiness current, isolated gate ARMED, clock valid, no operation.
2. Bridge initial onMain and owner-entry onMain return true. Owner preflight returns valid Q and clears bProfileAttempt in its finally.
3. In the final pre-install onMain at :1180 (third timing context call on the ordinary bridge attempt path), invoke beginLiveEvent followed by endLiveEvent, then return true. This uses normal owner APIs, not reflection. The synchronized monitor is reentrant on the same thread.
4. Event increments liveEventSequence and retires current P/Q. No real operation yet exists to retire. Test readiness is unaffected by this generic owner event, and was already checked.
5. The condition therefore passes. :1183 constructs an operation from stale local P/Q but captures the **new** event sequence; :1185–1186 install it and set consumedBProfile=Q.
6. scheduleTimeout accepts the old operation's handle. Final clock returns normally.
7. :1199 ownsRealOperation is false because currentLiveLease/currentBProfile no longer match P/Q. It returns realResult without retirement.
8. Newly constructed phase is still INSTALLED, reason null, handoff EMPTY, comparator A retained, gate ARMED, invocations0. finally clears only realOperationTurn.
9. Later exact timeout/manual drain, before/at/after deadline, returns STALE_OPERATION at :1264–1266 **before** terminalizeAbandonedRealOperation. The current orphan remains until separate authority retirement.

This is a no-orphan counterexample, not merely an unknown callback lifetime. It recreates the same persistent nonterminal consequence D-130 sought to eliminate, from a different admitted context timing point. No actual SDK call or positive diagnostic occurs.

Replacement variant: the last pre-install context seam may issue a new valid parent/profile after the event (realOperationTurn is not yet set and bProfileAttempt has returned). The obsolete outer start then writes currentBRealOperation and consumedBProfile using old Q. The new profile/parent themselves are not failed, but their start is blocked by the stale current operation until another retirement. Thus broad replacement isolation cannot be claimed from the tested after-install variants alone.

D-130's diff does not modify :1177–1187. This is **newly found residual inherited behavior**, not a regression introduced by its helper. Fixed production timing.onMain only evaluates Looper identity and does not invoke owner events; there is also no product bridge entry/production permit. This finding applies to the admitted isolated timing abstraction and its claimed owner invariants, not an observed production race or hostile-JVM scenario.

### R2 — same missing post-context ownership check at gate boundary

At :1207 ownership is checked, then :1208 calls timing.onMain. If this predicate performs a generic owner event and returns true, readiness may still be current; :1212 consumes the old gate before :1217 notices lost ownership. Common event retirement has closed the old operation, so no orphan or call results in this variant, but the old isolated experiment budget is consumed unnecessarily.

This ordering also existed before D-130. It does not consume a replacement's distinct gate and does not enable SDK execution. It is included in the same narrow next task because validation after an external context predicate must precede both owner-state installation and gate consumption. Do not try to repair it by refunding the gate or relaxing stale-handle drain checks.

D-130's last-context readiness test changes readiness, not owner lineage; the subsequent readiness check catches exactly that case. It cannot prove ownership is still valid after an arbitrary admitted onMain seam. Arbitrary concurrent readiness revocation after the final check remains a separate explicitly unproven atomicity boundary; no production lifecycle issuer is present.

## 4. Exact seven-test claim map

The test timing records timeout and returns true; scheduleDrain simply returns true. No real Handler scheduling, SDK invocation or physical measurement is exercised.

| Method | Actual evidence and limits |
|---|---|
| readinessLossInTimeoutAndAfterFinalClockAreTerminal | Two cases revoke test readiness after installation, through timeout or the final clock hook. Assert fixed FAILED, CLOSED/no payload, null comparator, ARMED and zero fake invocations. Repeated start while readiness remains invalid is not by itself a tombstone-isolation proof |
| readinessInvalidatedInLastContextCheckNeverConsumesGate | onMainCheck is installed during timeout, so it runs at the post-install final context check; revokes readiness and returns true. Subsequent readiness test prevents consumption. Does not perform an owner event or hit R1 |
| contextRefusalAfterInstallAndRestorationCannotRetry | Timeout switches injected main=false. Exact failure and terminal fields; main restored true, same profile rejected with gate still ARMED. Readiness stayed current, providing direct same-profile tombstone coverage |
| deliveredDrainClosesAbandonedInstalledBeforeAtAndAfterDeadline | First triggers real F2 failure. Reflection then changes phase FAILED→INSTALLED and restores comparator A; offsets are deadline−1ns, deadline, deadline+1ns. Proves defensive phase/clock/comparator behavior on this synthetic state, not a newly emitted orphan |
| reentrantStartDrainCannotCloseOrConsumeBeforeOwnerAdvances | Synchronous timeout seam drain returns OPERATION_IN_FLIGHT and gate still ARMED; original start then invokes fake once and returns AWAITING/PENDING. Does not directly exercise ISSUING drain; that guard is source-preserved |
| staleHandleAndEventReplacementCannotTouchNewAuthority | Foreign handle while installed rejects; timeout seam event retires old op; after start returns, new parent/profile/binding/gate succeeds. Old handle rejects before and after new success; old gate remains ARMED. New receiver is not counted by c.calls, and tests do not directly inspect new comparator/handoff after stale drain |
| readinessLossDuringClockWithParentReplacementDoesNotFailFreshProfile | Despite name, body does not call loseForeground. Final clock emits an owner event; **after start returns**, fresh parent/profile and separate gate succeed. Tests a supersession path, not simultaneous readiness revocation or profile issuance inside the start turn |

Reflection detail: the drain test does **not** reset handoff CLOSED back to EMPTY or clear the old failure reason. Therefore it does not independently demonstrate that drain closes a previously open cell or replaces the predeadline reason; phase FAILED and comparator clearing are meaningful checks, while the source's common fail method proves closure. It also retains invalid readiness throughout; the readiness-recovered/valid abandoned case is source reasoning, not direct test evidence. Reflection is a test fixture construction, never an admitted runtime state transition or security claim.

Fresh-profile success in these seven tests follows event retirement, not an isolated plain F2 failure followed immediately by new issuance. Source issueBFactoryMechanicsInput :786–788 excludes active real turns; :831–835 retires the old op and resets consumption only for a newly issued profile. That supports legitimate later issuance without same-profile retry. The first failed run attempted new profile issuance inside the active real turn; the final test moves it after return.

These limits narrow evidence without negating the original F2 repair. None of seven methods exercises R1 or R2. No test is added or rerun in this audit.

## 5. F1, fake path and dormant source inventory

Fresh Git comparison from D-129 main to D-130 implementation changes only ActiveGuidanceSnapshot.kt and adds BOnlyInstalledTerminalizationTest.kt. Source diff is the post-install abort branch, INSTALLED drain dispatch and helper. Shared handoff, BOnlyFakeOperation.kt, fake owner start/drain, D-128 test file, gate, readiness and bridge are unchanged.

F1 remains source-closed: reserve copies four Boolean facts; success publication follows actual true schedule result; failure from unresolved removes payload; only exact SCHEDULED(facts identity)→COMPLETED CAS can publish. CLOSED cannot reopen; duplicate cannot schedule again; event/throw/timeout failure uses closure. Positive remains B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY with all planning/execution/factory-acceptance flags false. D-117 atomic CLOSED and D-119 ordinary hook isolation remain distinct fake evidence. No new raw candidate B, KNError, getter or message/toString retention.

Fresh guarded-tree scan: **244 entries, 87 non-doc/non-test/non-placeholder source/config files**, no failed reads. Includes Android/iOS/backend/shared/infra/scripts/workflow. Bridge/gate/readiness names only definitions and internal bridge/owner calls; no runtime UI/service/worker/receiver/voice/Fuel entry.

| Inventory | Result |
|---|---|
| Product/runtime B-only bridge callers | 0 |
| Production readiness issuers / permit issuers | 0 / 0 |
| MainActivity / KNApplication bridge wiring | 0 / 0 |
| New B-only makeTripWithStart expression | 1, BOnlyRealFactoryBridge.kt:69 |
| Historical expressions | 3, MainActivity.kt:725, :761, :3171 |
| Total / app-wide once enforced | 4 / NO |

Production gate remains shared, unavailable and unable to consume; no arm/refund/rearm. The legacy G4 continuation and ordinary worker call remain outside this gate. MainActivity/KNApplication blobs remain `61b4d0f515b778db7a8aa57590ea4cda4a22e794` / `38803f606405bf327b795d77c57df872b37310f6`. No real call authorization follows from tests or dormant compilation.

## 6. F3 / F4 / F5 re-evaluated independently

### F3: OPEN, autonomous cleanup gap, no authority extension

:1189–1192 still floors remaining nanos to milliseconds with minimum1. With remaining10.9ms and registration after0.1ms, delay10ms can deliver after10.1ms while0.8ms remains. If the call returned AWAITING_CALLBACK and no facts exist, :1306 onward reconciles valid clock/readiness, finds candidateFacts null and returns PENDING. No rearm exists. Without another callback/event/drain this can remain pending indefinitely.

D-130's INSTALLED branch removes neither this AWAITING path nor the timer arithmetic. Every later positive reconciliation still checks original strict deadline and exact ownership, so no late-positive permission or deadline extension is created. A completed positive before deadline remains historical even after time passes.

Future repair options, not selected here:
- Ceil conversion removes intentional fractional-delay truncation under compatible clock/delivery assumptions; it alone does not establish eventual dispatch, nor a proof of matching nanosecond deadlines to millisecond queue precision.
- Deadline-aware timeout rearm can preserve an outstanding exact-target cleanup turn when delivered early; must handle rejection/Exception, stale operation, duplicate timers and active-turn reentry without recursion/spin or permission extension.
- Absolute scheduling can help only with an explicit time-base mapping; a raw System.nanoTime deadline must not be passed to an uptimeMillis API.
- Equivalent mechanisms must maintain the original deadline and define conditional delivery/progress assumptions; process death or a quit Looper cannot be solved by arithmetic.

Official [Handler reference](https://developer.android.com/reference/android/os/Handler), inspected 2026-09-24, uses uptimeMillis for delayed posts and distinguishes queue acceptance from eventual delivery. [AOSP Handler source](https://android.googlesource.com/platform/frameworks/base/+/HEAD/core/java/android/os/Handler.java) computes relative enqueue time from uptimeMillis plus delay. These are reference semantics, not device characterization. The inference above about ceil's limited guarantee follows from those semantics and the repository's independent nanosecond clock. No new timeout implementation is approved in this audit.

### F4: OPEN, callback-held A lifetime, not candidate B

Callback :1223–1240 references operation.comparator, operation.handoff and operation.handle, plus timing. BRealOperation has parent and profile.parent; LiveLease holds tripReference A. Clearing comparator does not sever callback→operation→parent→A. Fake invokers may store the closure; KNSDK retention duration is UNKNOWN. This is an avoidable direct source reference graph inconsistent with the intended narrow comparator lifetime in D-125, not an observed production leak. Candidate B stays callback-local and no KNTrip getter is introduced.

A future local callback context containing only handoff, separate comparator AtomicReference, opaque handle and timing could remove the direct full-operation edge. It would not prove universal A collection: fixed timing itself reaches owner, and observer history can retain A. This boundary still requires review before runtime wiring, but cannot explain/repair R1's invalid installation.

### F5: OPEN in injected realm, not proven in fixed Handler

After normal invocation has returned AWAITING_CALLBACK, an injected callback with context approved can reserve facts, call scheduleDrain which synchronously services the owner drain, and only after that returns true publish SCHEDULED. Owner complete sees UNRESOLVED and returns pending. Publication emits no second notification. Without another eligible turn the valid callback diagnostic is missed; a later valid drain can complete, deadline drain fails. This is not wrong-positive or a new SDK call.

D-128 test's later manual drain masks this notification-order condition. The production main Handler queues an approved-main callback's drain until that callback stack returns, after success publication; production off-main context is rejected. No concrete fixed-production F5 counterexample is established.

BOnlyRealTiming declares no explicit no-synchronous-service contract. D-125 requires ordinary neutral queued, owner-independent ingress, so a reentrant injected scheduler does not model that ordinary implementation; nevertheless the admitted test abstraction permits it. Future options are an explicit enforced scheduler contract or coordinated publication/notification. Publishing SCHEDULED before post returns is not a safe trivial fix: a reentrant owner could complete before the post later returns false/throws, reopening F1. Keep F5 separate from F2-R and F3.

### Priority

| Finding | Wrong positive / unintended call proven | Consequence and evidence | Priority |
|---|---|---|---|
| F2-R | NO / NO | Admitted context seam installs stale authority after retirement; exact deadline drain cannot clean it. Related final-context seam can burn old gate without a call. Source schedule; no execution | **Selected:** restore exact-owner boundary before adding timer/capture machinery |
| F3 | NO / NO | Plausible timer schedule leaves AWAITING pending indefinitely; later deadline drain works | Remains next-class candidate, not selected while invalid installation persists |
| F4 | NO / NO | Direct A graph conditional on callback retention, actual lifetime unknown | Smaller textual edit is not an earlier ownership prerequisite |
| F5 | NO / NO | Lost diagnostic notification in injected timing; fixed approved-main path serializes it | More coupling to F1 and weaker fixed-production relevance; deferred |

All are blockers before trusted readiness/permit/runtime promotion. R1 is inherited and injected-realm bounded, but unlike F5 it produces an operation a correct delivered cleanup turn cannot end, and may occupy owner state after a newer profile is issued. That is why this audit selects the residual owner boundary rather than silently crediting universal F2 closure.

## 7. CI and evidence truth

Freshly read run35996470064, job107622485913 and logs; head `3cd324a454e402b7a5b89d1a51150c0d48d260db`:
model PASS; Android unit PASS (56s); debug compile PASS (15s); artifact upload FAIL — storage quota; overall workflow FAILURE.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**
7 new +296 preserved = **303 relevant / 0 FAIL**, compiled @Test inventory plus successful aggregate Android unit task, NOT testcase-by-testcase transcript. No new D-131 execution/PASS count. Initial run35996130206/job107621372739 is Android unit FAIL correction history (new test issuing profile in active turn), not final PASS evidence. No quota remediation or workflow rerun.

Source counterexamples and evidence corrections in this audit are not failed runtime tests. Existing CI PASS does not test R1/R2 and does not disprove them. Documentation paths do not trigger the Android workflow.

## 8. Required decisions

| Question | Answer / scope |
|---|---|
| Concrete current D-130 defect found? | YES, F2-R; newly discovered inherited gap |
| Defect introduced by D-130? | NO identified |
| F2 source-closed without qualification? | NO; original still-owned post-install counterexample YES repaired |
| Post-install readiness loss / context refusal terminal? | YES / YES for exact still-owned refusals |
| F2 refusal handoff CLOSED / comparator null? | YES / YES; R1 stale installation is a separate residual nonterminal case |
| Gate consumed / invocation count on those refusals? | NO / 0 |
| Same consumed profile retry / fresh later profile possible? | NO / YES under legitimate later issuance |
| Delivered owned INSTALLED drain before / at / after deadline terminal? | YES / YES / YES; R1 fails ownership admission before this branch |
| Active-start / ISSUING drain isolated? | YES / YES |
| Stale handle isolated? | YES, no stale cleanup of replacement |
| Replacement isolated universally? | NO, R1 can install stale owner state after replacement; tested after-install retirement paths are isolated |
| F1 remains closed / fake semantics changed? | YES / NO |
| Product caller / production readiness issuer / permit issuer? | NO / NO / NO |
| New / historical factory expressions; app-wide once? | 1 / 3; NO |
| F3 concrete / extends authority? | YES / NO; missed autonomous cleanup |
| F4 concrete / candidate B retained? | YES / NO; conditional callback-held A graph |
| F5 concrete injected / proven fixed production? | YES / NO; notification can be consumed before publication |
| New smaller blocker found? | YES, F2-R source residual |
| Call authorization justified? | NO |
| Current S / synthetic S / physical / real SDK needed next? | NO / NO / NO / NO |

## 9. Exactly one NEXT EXACT TASK

**GPT-6 Sol Medium — narrow F2-R preconsume owner-lineage revalidation across context seams.** Guard remote main against the commit containing this D-131 audit; STOP on mismatch.

Minimum future invariant: after every admitted external context predicate, validate the captured current parent/profile/event/one-shot/active-turn state before writing an operation or consuming its gate. Never install from stale locals or overwrite a replacement/its consumption state. If lineage changed before install, reject with zero operation installation, gate consume and invocation. If an already-installed operation is invalidated during the final context seam, common exact retirement remains authoritative and the old gate stays unconsumed. Do not refund/rearm, weaken handle/ownership checks, or use a stale drain to clear newer state. Preserve D-130's fixed owned-abort failure and conservative tombstones.

Minimum deterministic offline evidence for that single future repair:
1. Last pre-install context seam emits balanced owner event, returns true, readiness remains current. Require no INSTALLED/PENDING orphan, no stale current operation/comparator, gate unchanged, calls0. No reflection-generated orphan for this counterexample.
2. Same seam issues a legitimate replacement parent/profile after event. Old attempt cannot occupy/overwrite its operation/consumption state; replacement later starts independently with exact new binding/gate. Old/foreign handles cannot affect it.
3. Final post-install context seam emits owner event and returns true. Old gate must remain ARMED, calls0; handoff/comparator retired exactly, replacement untouched.
4. Context false, readiness loss in timeout/final clock/final context, context exception and normal true inverse; same consumed profile still cannot retry.
5. Preserve delivered owned INSTALLED before/at/after deadline cleanup, active start/ISSUING exclusion, stale/parent/event targeting, original F1 arbitration and unchanged fake semantics. Preserve all303 relevant baseline cases and obtain exact implementation-head offline/unit/compile evidence with truthful upload/overall status.

Do not add scheduling rearm/ceil/absolute time (F3), callback capture restructuring (F4), notification publication coordination (F5), runtime callers/issuers, legacy exclusion or real authorization. Review after this narrow implementation must again reassess all open findings before choosing another task.

VersionName0.5.21/code50, MASTER/PHASE v1.5; G6-ACTIVE=OPEN; G6-EXEC=OPEN; planning_dispatch=false; Fuel mutation/execution OFF; factory acceptance/SAME_CONTEXT/atomicity UNPROVEN; active KNTrip untouched, A-remain non-arithmetic. Only this audit plus handoff/test-status/Fuel documentation are changed. Preserve MASTER/PHASE/COST_LEDGER/LEARNING_DATA_FLYWHEEL/DRIVE_AWARENESS_ROAD_INTELLIGENCE and decisions. Verify remote main and STOP.
