# Phase 5 G6 — D-135 post-D-134 F3 timeout / strict-deadline cleanup audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.** Remote main was directly guarded at `8c87eb8af4de5dd8218860f6c8c1ee257b3ed7f0` before work and will be rechecked before publication. No implementation, test modification/execution, build/rerun, SDK invocation, APK/device work, runtime wiring or authorization is performed.

## 1. Verdict, provenance and scope

**F3 is fully source-closed under the bounded admitted returning/Exception scheduler and owner-turn model. No concrete new D-134 defect or smaller prerequisite was found.** A delivered early timeout no longer silently loses the sole cleanup opportunity: a current pending operation leaves a fresh authoritative timer ticket or fails closed. F1 and F2 remain source-closed within their established scopes. **F4 and F5 remain OPEN.** The sole next prerequisite is a narrow **F4 callback-capture/lifetime isolation repair**, not runtime activation.

Reviewed in order: MASTER v1.5, PHASE PLAN v1.5, CURRENT_HANDOFF; [D-134 provenance](PHASE_5_G6_D134_F3_TIMEOUT_DEADLINE_CLEANUP_REPAIR_PROVENANCE.md); current owner/bridge/core/gate/readiness/fake source; D-134, D-132, D-130 and D-128 focused suites; D-126 bridge evidence; D-133 audit; D-132/D-130/D-128/D-117/D-119 provenance; exact CI; MainActivity/KNApplication; TEST_STATUS/FUEL contract/DECISIONS. D-125 reducer contract and old D-133 source were also checked. Source line numbers below refer to the guarded current tree; implementation files equal final D-134 head.

| Provenance | Exact value |
|---|---|
| Guarded D-133 starting main | `92f1edf8bb001a4a11d54f54bd9b805508e23691` |
| Initial D-134 implementation | `6054395dc929f3c9317d3593b8ea9cff16c9b90a` |
| Corrected final implementation | `109c19b9a1c8ef74a89c50de02120f3ce5330341` |
| D-134 documentation/current audit base | `8c87eb8af4de5dd8218860f6c8c1ee257b3ed7f0` |
| Baseline→implementation diff | ActiveGuidanceSnapshot.kt, BOnlyRealFactoryBridge.kt, new BOnlyTimeoutDeadlineCleanupTest.kt only |
| Implementation→audit-base diff | Four documentation files only; source/test evidence identical |

“Source-closed” does not promise timely delivery after process death, Looper quit, accepted-but-never-serviced timers, runtime disappearance, nonreturning injected work or catastrophic VM failures. Source handles current admitted Exceptions; it does not create an external recovery process. The positive diagnostic remains `B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY`, never planning/execution authority.

## 2. Old F3 and deadline arithmetic

At D-133, initial delay was `(delayNanos / 1_000_000L).coerceAtLeast(1L)`; timeout used ordinary drain. With 10.9ms remaining, 10ms was scheduled. An exact AWAITING_CALLBACK/no-facts operation could receive that one timer before strict expiry, pass clock/readiness checks, find no facts and return PENDING. No rearm or other required notification remained. This was the concrete lost-cleanup counterexample, not permission to complete after expiry.

Current `ceilTimeoutMillis` (owner :1370–1372) uses quotient plus a nonzero-remainder increment. It does not add 999999 to the nanos input. For positive values:
- 10,900,000ns → 11ms;
- 1..999,999ns → 1ms;
- 1,000,000ns → 1ms; exact N milliseconds → Nms;
- Long.MAX_VALUE ns → 9,223,372,036,855ms, within Long.

The parent deadline is a val issued once with checked addition (:673–676, :2093), copied into the profile and checked for exact alignment. Initial remaining duration (:1199) and every rearm (:1335) refer to the same original deadline. Current monotonic time is at least the previously admitted sample and below deadline, so valid remaining duration is positive and bounded by the admitted original budget; no renewal/grace/rewrite/second budget. `liveClockValid` (:2185–2188) checks epoch, last-sample monotonic order and strict less-than deadline.

At deadline−1ns with available rearm budget/accepted scheduling, the operation may remain pending with a new 1ms cleanup opportunity; it is not falsely classified expired. Equality/+1ns fail without rearm. Rollback and epoch mismatch fail. If a callback scheduling failure already exists, that earlier fixed failure reason may win; DEADLINE_OR_CLOCK_INVALID is the no-facts/clock-path result, not a universal reason override.

## 3. Ticket ownership and cleanup invariant

Bridge :61–64 routes callback posts to `drainBOnlyRealOperation` and timeout posts to `drainBOnlyRealTimeout`. BRealOperation :528–551 holds immutable timing, current ticket, scheduling/deferred flags and count. All timeout-state writes occur in private helpers entered under the same owner monitor. The raw callback only uses the atomic handoff/comparator and timing seam; it does not mutate timeout fields.

The initial timeout ticket is the operation handle itself. This creates no admitted ambiguity: the two entry points have different contracts, and the fixed bridge invokes the matching method. A rearm ticket is a fresh handle around a fresh Any; it is not accepted as the ordinary operation handle. Shared Kotlin type alone is not a counterexample.

Timer entry (:1286–1307) requires current ticket **reference identity** and full exact operation ownership before changes. Terminal COMPLETE/FAILED/INVALIDATED returns the captured existing result; retired owner slots reject stale. Nonterminal delivery sets ticket=null **before** clock/scheduler work. A duplicate now fails identity, including one reentering the current generation. Old/replaced generations cannot act on the replacement.

### Exhaustive return classes after ticket claim

| Return class | Why cleanup is not lost |
|---|---|
| Active scheduling/start/owner turn or ISSUING | Set timeoutDeferred=true; return OPERATION_IN_FLIGHT. Existing owner turn owns continuation |
| Idle INSTALLED | D-130 defensive terminalizer ends exact abandoned start; no invocation resumes |
| AWAITING reconciliation succeeds/fails | Existing F1 complete or exact failure closes handoff/comparator |
| Ownership lost during clock/scheduler | Existing event/parent retirement closes old handoff/comparator; replacement is untouched |
| Still-current pending, positive remaining, count below cap | Install one fresh ticket and attempt its schedule |
| Accepted asynchronous rearm with ticket still exact | One authoritative future ticket remains |
| Rearm false/Exception, synchronous consumption or exhausted cap | Exact FAILED/TIMEOUT_REARM_FAILED, CLOSED, comparator null; no retry/refund |
| Clock Exception/invalidity | Exact sanitized terminal failure, with exact-parent retirement where applicable |

No supported path was found that returns a still-current nonterminal operation with ticket=null, no deferred work and no live owner continuation. Temporary ticket=null/deferred=false **inside** a running helper is not an orphan: reconciliation/rearm or an exact terminal/retired exit follows before that helper returns.

Terminal objects can retain a ticket and sometimes a true deferred flag. These are inert operation-local data: both timer entry and helper phase gates prohibit reopening. Ticket handles hold only opaque tokens, not a back-reference to the operation. Retaining such a terminal ticket is not authority extension. Fixed queued lambdas retain owner+handle, not raw candidate/error; at most initial post plus eight rearms are requested, not an exponential chain. This is not a guarantee about arbitrary behavior inside a malicious custom scheduler.

## 4. Reentry, scheduler seams, callback races and bounded progress

### Initial synchronous timer and start abort

Initial schedule is inside realOperationTurn with timeoutScheduling=true (:1197–1209). A synchronous delivery claims initial ticket, sets deferred and returns OPERATION_IN_FLIGHT. If scheduling returns true and exact clock/context/readiness admission succeeds, the one call proceeds. On normal return, phase becomes AWAITING, ordinary reconciliation runs, then deferred cleanup is processed (:1264–1268). It either completes, terminates or posts a fresh timer.

If start aborts after synchronous delivery, false schedule/clock/context/readiness refusal or Exception terminalizes; owner event retires. A leftover deferred flag on this terminal/retired object cannot mutate anything. Gate remains ARMED if not consumed; after consume there is no refund. This combined abort schedule is source reasoning plus D-130/D-132 regression evidence, not a separately executed D-134 focused case.

ISSUING delivery follows the same deferred route. It cannot consume again, invoke again, move phase or directly fail the executing call. The call must return/throw or an event must retire it for subsequent cleanup; no progress claim is made for a hung invocation.

### Ordinary owner drain and synchronous rearm

An ordinary callback drain holds realOperationTurn. A reentrant timeout records deferred cleanup instead of stealing the turn. Its finally clears only the same turn; :1393–1400 processes deferred work if ownership remains. Exceptions inside reconciliation are sanitized and terminalized. This branch is directly source-reviewed; the 10 D-134 tests do not independently execute every callback-drain clock reentry.

Rearm (:1344–1363) increments count, installs fresh ticket, sets scheduling=true and calls the seam. Synchronous delivery consumes that ticket and marks deferred, then returns OPERATION_IN_FLIGHT. After schedule returns, the outer helper observes changed ticket/deferred and fails exactly once with TIMEOUT_REARM_FAILED. It **does not call itself recursively**. No recursive rearm, stack spin or second SDK call is introduced.

`MAX_REAL_TIMEOUT_REARMS=8` (:486): one initial post, up to eight rearm attempts. If all eight accepted timers are delivered early, service of the eighth rearm (ninth total service) sees count8 and fails without a tenth post. The test freezes an otherwise valid clock to demonstrate the bound. Conservative failure before expiry is allowed by the existing fail-closed diagnostic contract; it does not extend permission. Supporting unlimited early delivery is not required.

### Exact ownership after external seams

After every clock sample relevant here, exact currentness precedes clock/authority mutation. After rearm scheduling, :1356 rechecks exact owner before clearing a ticket/deferred flag or failing. The scheduling finally only clears the captured old object's scheduling marker; it does not touch a global slot or replacement. Event retirement closes old state at :2244–2266. Issuing a new parent during the seam retires old operation; old return cannot consume the new gate, restore an old timer, overwrite a new lease or clear a new turn.

The dedicated in-seam test issues the **parent inside** rearm, then issues and uses its profile **after** the old turn returns. Normal profile issuance blocks while realOperationTurn is active. Do not claim simultaneous in-seam full-profile operation execution.

### Callback arbitration

Reconciliation is the only positive route and still requires exact SCHEDULED(facts identity)→COMPLETED CAS (core :101–106), original clocks, current ownership/readiness and normal invocation return. Timeout bookkeeping itself cannot publish positive evidence. An early timer may invoke this same reconciliation and complete an already eligible callback. A callback arriving inside the rearm seam only reserves/publishes atomic facts; the active owner turn prevents an ordinary drain from stealing it, and the accepted future timer remains available. The focused race test then explicitly drains before expiry.

A legitimate COMPLETE cannot be changed by a late timer; FAILED/retired/INVALIDATED similarly cannot reopen. With no callback, a delivered early timer either keeps a future cleanup opportunity or fails conservatively; an exact delivered deadline timer fails and closes handoff/comparator, preserving consumed gate and one call. The claim is future cleanup under admitted returning calls and service, not execution at an exact wall-clock instant.

The [Android Handler reference](https://developer.android.com/reference/android/os/Handler) says enqueue success does not ensure eventual processing if the Looper exits. [AOSP Handler source](https://android.googlesource.com/platform/frameworks/base/+/HEAD/core/java/android/os/Handler.java) routes post/postDelayed into queue scheduling using uptimeMillis. These establish scheduling limits; no device timing or equivalence of clock epochs is inferred. Relative duration and subsequent original-clock checks remain the policy boundary.

## 5. Exact ten-test claim map

These methods were read, not rerun in D-135. All belong to BOnlyTimeoutDeadlineCleanupTest.kt.

| Exact method | Actual bounded evidence | Limitation |
|---|---|---|
| fractional109msAndNoCallbackRetainFutureThenCloseAtOriginalDeadline | Initial11ms; forced early delivery at deadline−800000ns; new1ms ticket; old duplicate stale; equality FAILED/CLOSED/no payload/null comparator; gate CONSUMED/calls1 | Fake timer is manually delivered early; no Handler timing measurement |
| subMillisecondExactMillisecondAndOverflowSafeCeiling | 999999ns→1ms, −1ns rearm1ms, exact1ms, Long.MAX_VALUE→9223372036855ms | Checks specific arithmetic boundaries, not every Long or actual very-long scheduling |
| strictDeadlineMinusOneEqualityAndPlusOne | −1 pending/new ticket; equality/+1 fail with no rearm and closed exact captured op | Successful scheduler only; no callback race in this method |
| initialRejectAndRearmRejectOrThrowCloseWithoutRefund | Initial false→failure/ARMED/calls0; rearm false/Exception→fixed failure/CLOSED/null/CONSUMED/calls1/retry rejected, no raw secret | Does not itself test initial schedule Exception or every event-plus-throw combination |
| synchronousInitialTimerDefersUntilAfterStartAndIssuingNeverReinvokes | Initial synchronous and invoker ISSUING timer deliveries return OPERATION_IN_FLIGHT; future ticket; deadline failure; calls1 | Returning synchronous seams; does not model a permanently blocked call; ISSUING half does not inspect all private terminal fields |
| synchronousRearmFailsClosedWithoutRecursiveSchedulingAndEarlySeriesIsBounded | New ticket consumed synchronously→fixed rearm failure with two posts; frozen-clock series fails after nine total posts, CLOSED/null | Not unbounded delivery stress/production queue characterization; cap behavior is conservative |
| supersessionDuringRearmCannotTouchFreshOwnerAndOldGenerationIsStale | Balanced event during rearm; old/new-old tickets reject; later fresh profile succeeds; old gate remains CONSUMED; duplicate generation cannot rearm | Fresh profile is issued after old turn, not inside seam; scheduler returns true in event branch |
| newParentIssuedInsideRearmSeamRemainsAvailableAfterOldTurn | New parent issued inside rearm; both old tickets reject; fresh profile issued afterward and its gate completes; old calls1 | Proves parent survival, not full-profile issuance inside active turn or arbitrary multithreading |
| rollbackAndEpochMismatchFailWithoutRearm | Clock9 versus prior10, or changed epoch, produce DEADLINE_OR_CLOCK_INVALID/no rearm/CLOSED/null | One representative rollback/epoch change each; not global clock-service guarantees |
| callbackSuccessBeatsTimeoutAndLateTimerCannotReopen | Immediate success remains positive after deadline timer; callback inside rearm then explicit predeadline drain succeeds; later timer retains completion | Second half needs explicit owner drain; does not close F5 or prove automatic callback notification in every scheduler |

Coverage is 10 focused +309 preserved relevant =319. Android source has364 annotations; FuelInputEvidence9 and FuelReachability36 are outside this historical relevant subtotal. D-132 six and D-130 seven keep their actual source claim limits (including D-130's reflection-seeded defensive INSTALLED branch); D-128 twelve retain callback failure/publication races; D-117/D-119 retain fake mailbox/hook isolation. No extra tests are invented from scenarios within a method.

## 6. Exact CI truth and corrections

Freshly read final [run36005863178](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36005863178), job107653722920, which checked out `109c19b9a1c8ef74a89c50de02120f3ce5330341`.

| Stage | Recorded result |
|---|---|
| Model interpreter contracts | PASS; backend log479 tests/479 pass/0 fail |
| Android unit contracts | PASS; :app:testDebugUnitTest, BUILD SUCCESSFUL in1m23s |
| Debug build/compile | PASS; BUILD SUCCESSFUL in26s |
| Artifact upload | FAIL — storage quota |
| Overall workflow | FAILURE |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**

319 relevant/0 FAIL is compiled source inventory plus successful aggregate Android unit task, not testcase-by-testcase transcript. D-135 runs no test/build and adds no new PASS count. Historical CI debug APK compilation is not this audit doing APK/device work.

Initial [run36005348324](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36005348324)/job107651967706 at6054395d had363 tests/3failed, all NPE in new focused assertions after legitimate deadline retirement cleared currentBRealOperation. Correction109c19b9 changes **only the new test file**: retain the exact operation before retirement for inspection, remove redundant setup, add the in-seam parent case. The initial failing run is correction history only, never final PASS evidence.

Documentation clarification: D-134 provenance calls the later six-second post-failure Gradle success a “model build.” Exact step/log placement shows it belongs to Gradle post-action cleanup; model contracts passed earlier. That wording is not used as evidence here and does not change source, final stage results or overall FAILURE. No quota remediation.

## 7. Regressions and structural dormancy

F1 remains closed: core handoff and final completion CAS unchanged; no timeout-field-based positive bypass. F2 remains closed within established admitted seams: final pure captured lineage validation before installation, final post-context ownership before gate, owned installed refusal/Exception terminalization, inactive INSTALLED defensive drain and event-targeted retirement remain intact. No cross-thread production readiness atomicity or initial-context universal exception promise is added. Fake BOnlyFakeOperation/core mailbox semantics, ordinary no-op hook and FAKE_STATE_MACHINE_ONLY labeling are untouched.

Fresh scan of the guarded250-entry untruncated tree read85 source/config files (excluding docs, tests, placeholders, README and .gitignore), plus all22 Android test Kotlin files. No failed reads, no AGENTS.md. Bridge/gate/readiness matches occur only in definitions/internal owner mechanics; static caller inventory is bounded by this source tree, not hostile reflection.

| Inventory | Exact result |
|---|---|
| Product/runtime B-only bridge callers | 0 |
| Production readiness issuers / permit issuers | 0 / 0 |
| MainActivity / KNApplication B-only wiring | 0 / 0 |
| B-only makeTripWithStart expressions | 1 — BOnlyRealFactoryBridge.kt:69 |
| Historical expressions | 3 — MainActivity.kt:725, :761, :3171 |
| Total / app-wide once enforced | 4 / NO; OPEN |
| Version | versionName0.5.21 / versionCode50 |

No UI/service/worker/receiver/voice/Fuel entry exists. MainActivity's sdkInitialized and KNApplication.install are not capability or permit issuance. Gate production singleton remains UNAVAILABLE; consume rejects production realm. No new refund/reset path. Three historical expressions are outside the new gate, so app-wide exclusion/quiescence remains future work. No current/synthetic S, executable authorization provenance or physical real SDK evidence is supplied.

## 8. F4 and F5 independently re-evaluated

### F4 — next: unnecessary callback retention of exact retired lineage

The raw completion lambda at owner :1245–1262 still references operation.comparator, operation.handoff and operation.handle. BRealOperation holds parent and profile; BProfile.parent and LiveLease.tripReference (:502–506, :528–540, :568–574) reach captured active A. Thus SDK completion wrapper→ASRA lambda→BRealOperation→parent/profile→LiveLease→A is a **known source reference graph**. Comparator.clear cannot sever those immutable parent/profile edges, including after owner slots retire.

Candidate B and raw error remain callback-local and are reduced to Booleans; no candidate B retained. Actual SDK callback retention duration is **UNKNOWN**; observed production leak is **NOT ESTABLISHED**. D-134 stores timing in the operation for rearm, but callback already captured timing; that is not evidence of a new lifetime regression or a new earlier prerequisite.

D-125 intended a narrow captured-A reducer. Remove direct full operation/parent/profile capture from the raw callback using a narrow context of handoff, clearable captured-A comparator, neutral drain handle and timing. This is a concrete bounded next implementation shape, not proof of universal A collection: timing's fixed scheduler reaches owner, and owner intentionally retains current guidance state. Tests should identify the removed **retired lineage edge**, not assert impossible global unreachability through every owner/service path or nondeterministic GC.

### F5 — still open in admitted injected timing

After normal return, an injected asynchronous callback can reserve UNRESOLVED and call scheduleDrain. If that injected scheduler synchronously services owner drain before returning true, the owner sees candidate facts but completion returns UNRESOLVED. Callback then publishes SCHEDULED and does not notify again. The immediate positive diagnostic can be missed. D-134 does not change that publication ordering.

D-134 now supplies bounded timeout cleanup: a later early timer might reconcile valid scheduled facts; a timer first serviced at expiry fails, even if callback facts arrived earlier. Therefore F5 is still a concrete notification/availability issue; it must not be described as necessarily leaving the operation indefinitely pending after D-134. No wrong-positive result is demonstrated.

Fixed production approved-main callback uses Handler.post on the same main queue. Under the normal queued Handler model, the owner drain runs after callback returns and after schedulingSucceeded. An off-main callback has contextApproved=false, preventing positive completion. No fixed-production F5 counterexample is established; this is source/queue reasoning, not a universal statement about all Android dispatch tricks or SDK callbacks. Simply publishing SCHEDULED before post returns would reopen F1 and is not an approved fix.

### Priority decision

| Criterion | F4 | F5 |
|---|---|---|
| Fixed bridge source relevance | Direct full-operation capture is present regardless of scheduler timing | Counterexample requires admitted injected notification ordering; fixed approved-main counterexample absent |
| Certainty | Exact graph known, SDK retention duration unknown | Injected ordering concrete, production defect unproven |
| Impact after F3 | Extra retired A/lineage retention while callback is retained | Lost/delayed positive diagnostic; timeout now bounds cleanup |
| Repair dependency / F1 risk | Local capture reduction can preserve all existing handoff/timeout contracts | Publication/notification repair must coordinate with F1 |
| Selection | **ONE next prerequisite** | OPEN, deferred |

F4 is the smallest known remaining bridge prerequisite before real characterization. It is selected for exact source-lifetime mismatch and local independent repairability, not because a production memory leak has been observed. No new smaller blocker was found. Legacy-factory exclusion cannot be promoted while these bridge prerequisites and issuance/authorization evidence remain open.

## 9. Decision table

| Question | Answer |
|---|---|
| Concrete D-134 defect found / new smaller blocker | NO / NO |
| F3 fully source-closed under bounded admitted progress | YES |
| Old floor counterexample closed /10.9ms→11ms correct /ceil overflow safe | YES / YES / YES |
| Original deadline immutable | YES |
| Early timeout retains future cleanup or terminalizes | YES |
| Lost-only-timer source path found | NO |
| Initial synchronous timeout safe /ISSUING timeout safe | YES / YES, returning owner-turn scope |
| Synchronous rearm recursion or spin introduced | NO |
| Rearm cap safe fail-closed | YES; initial + up to8 rearms |
| Duplicate current ticket /old generation isolated | YES / YES |
| Scheduler event/replacement isolated /in-seam parent preserved | YES / YES |
| Rollback/epoch fail closed | YES |
| Callback-before-deadline success preserved | YES, valid scheduled facts and existing owner checks |
| Late timer can reopen COMPLETE | NO |
| No-callback deadline cleanup bounded | YES, or earlier conservative terminalization |
| Gate refund /second invocation introduced | NO / NO |
| F1 remains closed /F2 remains closed | YES / YES, established scopes |
| Fake semantics changed | NO |
| Product/runtime caller /production readiness issuer /permit issuer | NO / NO / NO |
| New/historical/total factory expressions | 1 /3 /4 |
| App-wide once enforced | NO; OPEN |
| F4 concrete source graph /candidate B retained | YES / NO |
| F4 actual SDK retention known /observed production leak established | NO / NO |
| F5 concrete injected ordering /fixed-production defect proven | YES / NO |
| Call authorization justified | NO |
| Current S next /synthetic S next /physical evidence next /real SDK execution next | NO / NO / NO / NO |
| Chosen next task /earliest reason | F4 capture isolation; remaining fixed-source lifetime mismatch, locally repairable without F1 redesign |
| G6-ACTIVE /G6-EXEC | OPEN / OPEN |

MASTER/PHASE v1.5, version0.5.21/code50, planning_dispatch=false, Fuel OFF, factory acceptance/SAME_CONTEXT/atomicity UNPROVEN, active KNTrip untouched and A-remain non-arithmetic remain unchanged.

## 10. Exactly one NEXT EXACT TASK

**GPT-6 Sol / Medium — narrow F4 callback-capture/lifetime isolation implementation only.** Guard remote main against the final D-135 documentation commit; STOP on mismatch. Remove full BRealOperation/parent/profile capture from the raw SDK callback while preserving the captured-A top-level identity check, clearable private comparator, four neutral facts, exact first-response handoff, owner-independent ingress, fixed neutral drain scheduling and all F1/F2/F3 timeout/lineage semantics.

Minimum evidence:
1. Source/structural capture evidence that the completion lambda/context does not directly retain full operation, parent, profile or request graph, and does not queue candidate/error/A. Explicitly separate permitted timing→owner reachability from the removed retired-lineage edge. Do not rely on GC timing alone.
2. Captured-A alias rejection and distinct-candidate presence diagnostic; no getters/equals/hashCode/raw SDK diagnostics; no replacement-A substitution.
3. Completion, failure, timeout, event/parent/profile replacement and late/duplicate callback cases clear the comparator/close handoff and cannot mutate fresh authority. Include callback already holding old comparator locally when retirement wins.
4. Preserve normal/synchronous/foreign callback ingress, callback-then-throw, scheduling false/Exception, F1 SCHEDULED→COMPLETED CAS and unresolved-post refusal. No new owner-monitor acquisition/wait in raw ingress.
5. Preserve D-134's early/deferred/rearm/cap/deadline/replacement behavior and D-130/D-132 owner closure; keep all319 relevant regressions.
6. Obtain truthful exact implementation-head model/unit/debug/upload/overall CI; derive any new focused counts from actual source inventory plus aggregate unit task.
7. Recheck dormant product callers0/readiness issuers0/permit issuers0, factory expressions1+3=4 and unchanged version. Document bounded capture lifetime, not universal SDK release/GC.

No F5 implementation or publication-before-post shortcut. No runtime/readiness/permit/G4/ordinary/legacy-exclusion wiring, SDK invocation, APK/device/provider/current-or-synthetic-S/route/V/config/guidance/waypoint/Fuel/AWS/secrets/quota/version/model/product changes. Commit the narrow implementation/tests/evidence/status/handoff, verify main and STOP; leave one Astra Medium post-implementation audit.

This D-135 audit changes only this report, CURRENT_HANDOFF, TEST_STATUS and FUEL contract. ASRA_DECISIONS needs no change: existing fail-closed/exact-owner/neutral-callback policy is applied. COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE are preserved. This final documentation commit's SHA is reported after creation; no self-referential hash is embedded.
