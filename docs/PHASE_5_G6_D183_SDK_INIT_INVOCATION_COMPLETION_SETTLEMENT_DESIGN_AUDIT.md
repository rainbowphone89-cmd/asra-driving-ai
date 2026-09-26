# D-183 — SDK init invocation/completion settlement design audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict and exact scope

**Verdict A. Concrete remaining settlement-design blocker NO within the bounded API-result contract below.** D182 §5 can be closed by one per-invocation SDK/Android-free settlement object. Pre-return completions stage; normal return permits a single exact result commit; throw while unsettled commits uncertainty. One private settlement monitor remains held through the existing holder completion call, so no outcome-selection/holder-commit race window is exported.

**D181 Verdict A and the D180 holder remain unchanged.** No rollback, reopening a closed R, replacement holder, published-L destruction or new holder API. Postcommit contradiction is explicitly diagnostic-only (§6), not a claim that arbitrary vendor behavior is safe. This audit closes a dormant design prerequisite, not D182's production activation gates.

First gate directly fetched remote main and matched `0a93da33475b8b8554dd821d68a533da201e85bc`. Fresh commits and untruncated recursive trees verify:

`2edfb2e10464d7c47aff025b0ddd290fd89c985e → 288d0b1e164ef1d9af41aef147db7713ad032c2b → 7fbc8987c83dfacd7cf48d6c35af7cf8765445f9 → 0a93da33475b8b8554dd821d68a533da201e85bc`.

D180 closeout, D181 and D182 each changed exactly their respective audit/provenance plus the three authoritative docs. D182 is documentation-only four files; every other blob is identical to D181. No AGENTS.md in tree. Mandatory reads followed the specified order; later core reads were limited to dependency/lock boundaries and product inventory. D182's owner/lifecycle/attachment placement is inherited, not re-audited.

Anchors: S=app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt; T=matching test file; M=MainActivity.kt; A=KNApplication.kt. S42/54/64/75/87/95 are admission/success/failure/uncertain/current-check/pending predicate. D183 performs no test, build, CI, SDK/provider/device execution or Kotlin/test edit.

## 2. Concrete failure schedules and selected object

| Starting schedule from D182 | Required correction |
|---|---|
| S1: synchronous success publishes L, then initialize throws | Never publish while INVOKING. Stage success, then throw commits UNCERTAIN while R is still pending. |
| S2: synchronous failure closes R1, R2 begins, then original invocation throws | Stage failure and keep R1 pending until actual normal return. Reentrant/competing admission before return refuses. |
| S3: worker completion before caller returns | Same monitor/state rules as synchronous callback; thread safety of holder alone is not sufficient. |
| S4: UI/O/log/error getter throws through SDK callback | Candidate callback contains no such app effect. Core accepts only app-owned SUCCESS/FAILURE; later host delivery is outside this core and invocation catch. |

Select **internal final class LegacySdkInitInvocationSettlement** at:

`app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitInvocationSettlement.kt`

Future tests: `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkInitInvocationSettlementTest.kt`.

LegacySdkInitSettlement is shorter but hides the distinction between invocation outcome and callback result. A generic mediator would imply SDK invocation, host delivery and invalidation ports that this core must not own. The selected class is one exact invocation, with fixed private final holder and InitRequest references supplied at construction. No constructor/factory inside this class admits a new R. No singleton, retarget, mutable holder supplier, second invocation, reset or current-request lookup.

**Custody precondition:** a trusted future mediator admits one R and gives exactly one settlement exclusive completion custody for that invocation. It may not directly complete that R afterward or create another settlement for it. Construction cannot authenticate “still pending” using current APIs and does not pretend to: a foreign/stale/fabricated R may construct an inert candidate recorder but cannot pass holder commit. There is no holder query that atomically reserves settlement ownership, and none is required for this accepted trusted-placement contract. Duplicate construction is misuse; exact holder one-winner protection still prevents two accepted commits, but cannot establish correct vendor-call ordering for a miswired caller. Tests must not misrepresent this precondition as enforced global uniqueness.

## 3. Minimal state, inputs and reports

### Stored state

| Field | Selected meaning |
|---|---|
| holder, request | Fixed exact S/R, never replaced or reconstructed |
| monitor | One private Any monitor; never exposed or supplied by caller |
| Phase | INVOKING, RETURNED_WAITING, COMMITTED_SUCCESS, COMMITTED_FAILURE, COMMITTED_UNCERTAIN, HOLDER_REFUSED |
| Candidate | NONE, SUCCESS, FAILURE, CONFLICT |

Only the first two phases are nonterminal. Candidate is cleared to NONE on terminal settlement; committed kind is encoded by phase. No stored Lineage is necessary. No invocation lambda, callbacks, Activity, Context, O/H/C/E/F, KNError, Throwable, error code/message, SDK graph, list/map/queue/history, counts or event registry.

Conceptual future API (declarations only, not implementation):

- constructor(holder: LegacySdkLineageHolder, request: LegacySdkLineageHolder.InitRequest)
- recordCompletion(kind: CompletionKind): EventResult, where CompletionKind is SUCCESS or FAILURE
- recordReturned(): EventResult
- recordThrown(): EventResult
- inspect(): Diagnostic

All methods serialize on the private monitor. There is no separate markInvocationEntered: construction starts INVOKING immediately before the external expression after preparations (§7). No lane predicate: process settlement is thread-safe and Android-free.

Diagnostic contains only Phase and Candidate. EventResult contains Phase after this event, an event disposition, a protocolViolation Boolean, and optional exact Lineage **only for the event whose success commit actually returned that token**. Dispositions: STAGED, WAITING, COMMITTED, HOLDER_REFUSED, DUPLICATE, CONTRADICTION, IGNORED. Returned reports are immutable app-owned values; no supplied report is accepted as input. Copying/forging a diagnostic grants no authority. COMMITTED+COMMITTED_SUCCESS is the unique event that may return L; any later event returns null lineage. Callers can separately query holder.currentLineage for a fresh snapshot.

Lineage from a report is still a snapshot, not a lease. Only the issuer's fresh matchesCurrent(L), plus independent host/attachment gates, supports later use. Another legitimately admitted request can invalidate L even before the report is consumed. No report/status authorizes host effects.

### Nonterminal transitions

| Phase / input | Transition under monitor | Holder operation | Report |
|---|---|---|---|
| INVOKING / completion k, candidate NONE | candidate=k; remain INVOKING | None | STAGED, violation=false |
| INVOKING / same k already staged | unchanged; idempotent duplicate | None | DUPLICATE, violation=false |
| INVOKING / opposite k | candidate=CONFLICT, absorbing until terminal | None | CONTRADICTION, violation=true |
| INVOKING / completion with CONFLICT already set | stay CONFLICT | None | CONTRADICTION, violation=true |
| INVOKING / returned, NONE | RETURNED_WAITING | None | WAITING, violation=false |
| INVOKING / returned, SUCCESS | commit success | completeSuccess(exact R) | COMMITTED or HOLDER_REFUSED |
| INVOKING / returned, FAILURE | commit failure | completeFailure(exact R) | COMMITTED or HOLDER_REFUSED |
| INVOKING / returned, CONFLICT | commit uncertainty | markUncertain(exact R) | COMMITTED or HOLDER_REFUSED; violation=true |
| INVOKING / thrown, any candidate | discard candidate; commit uncertainty | markUncertain(exact R) | COMMITTED or HOLDER_REFUSED; preexisting CONFLICT preserves violation=true |
| RETURNED_WAITING / first completion k | commit corresponding result | success or failure on exact R | COMMITTED or HOLDER_REFUSED |
| RETURNED_WAITING / returned again | unchanged | None | DUPLICATE, violation=false |
| RETURNED_WAITING / thrown | invalid invocation-outcome sequence, conservatively commit uncertainty while unsettled | markUncertain(exact R) | COMMITTED or HOLDER_REFUSED, violation=true |

A genuine invocation reports **exactly one** outcome: returned or thrown. A duplicate returned is harmless; returned→thrown is caller misuse, not a vendor schedule from one expression. The conservative waiting-state rule above avoids treating that misuse as success. Terminal conflicting caller outcome is diagnostic only; no outcome method reopens a terminal object.

## 4. Holder commit strategy and lock proof

| Strategy | Assessment |
|---|---|
| A. Settlement monitor → existing holder monitor, commit before releasing settlement monitor | **SELECTED.** Small local state only; no reverse call path. Competing settlement events cannot change selection during commit. |
| B. Select COMMITTING, unlock, call holder, relock/finalize | Reject as unnecessary here. Requires additional state, event treatment during commit, result publication and exception accounting; offers no external-call benefit because holder has no external work. |

Internal commit is a fixed private operation, never a supplied lambda. While holding settlement monitor: choose target once; set a terminal fallback HOLDER_REFUSED and clear candidate; call exactly one of S54/S64/S75 with the fixed R; on accepted return replace fallback with the matching COMMITTED phase and return the exact success L if any; on null/false retain HOLDER_REFUSED. The fallback is not an exported COMMITTING window: every settlement accessor uses the same monitor. Marking terminal before the holder call also prevents any later attempt if unexpected execution failure escapes; it is not proof of the holder's actual state in that exceptional case.

**Normal-execution atomicity:** other settlement events see either precommit state or final terminal state, never a selected-but-uncommitted nonterminal state. The actual process publication linearizes inside S's own monitor. Settlement readers cannot observe its corresponding phase until that publication has completed and the outer monitor releases. An independent holder reader can see publication before the outer monitor releases, which is valid: invocation outcome and candidate selection are already fixed, and no settlement competitor can win. There is no multi-object snapshot promise.

Source proof:
- S33–36 owns one private monitor/state. S54–81 performs only exact predicate checks, fixed field writes and local Lineage allocation.
- S95 checks same holder, exact outstanding R and PENDING; false returns occur before writes.
- Holder never references settlement, invokes callbacks, calls SDK/app code, acquires H/C/E/O/F or takes an externally supplied monitor.
- Tokens/classes are final; no overridable user hook, custom equality or virtual injected holder operation runs here.
- No holder→settlement reverse path exists. Clients cannot legitimately hold S's private monitor; reflection-based access is outside contract.
- Different settlement objects waiting on the same holder do not form a cycle: holder exits without calling either settlement. Exclusive custody still matters for meaning, as §2 states.
- No SDK, Android, UI, log, IO, post, explicit wait/sleep, user callback or error getter runs under either monitor. Monitor contention is allowed; this is not a lock-free guarantee.
- H→O and E/C arrangements elsewhere remain untouched. This selected edge is only settlement→S; it does not establish a general cross-core nesting policy.

At most one holder **attempt** per settlement in normal operation; at most one accepted result per exact R globally through S's existing predicate. Late events do not even call holder again. Selecting uncertainty is not enough: report COMMITTED_UNCERTAIN only if markUncertain returned true.

**Defensive refusal:** null success or false failure/uncertain ends as HOLDER_REFUSED. No L is returned, no retry/fallback to another completion method, no lookup of current R, no new admit/reset. Actual holder state stays whatever it already was: it may contain a foreign holder's pending request, a newer R, absorbing uncertainty, a prior L, or no request after another legitimate completion. HOLDER_REFUSED must not be relabeled pending/uncertain/success without evidence. Snapshot inspection remains diagnostic, never a way to adopt that other result.

The fixed holder methods have no ordinary externally thrown callback path. Fatal VM/resource failures are not a recoverable transaction contract; do not add a Throwable field, rollback or catch-and-retry machinery. If an unexpected exception escapes after the fallback is set, no subsequent settlement event retries; process state is not invented from that exception. Failure to allocate a report after a successful commit likewise does not undo it.

## 5. Race proof and linearization table

A callback is “precommit” when its state event linearizes under the monitor before the committing event, not merely when a vendor thread starts calling a method. Threads waiting for the monitor have not yet recorded their candidate. No bounded object can know about future or unscheduled callbacks. This distinction is necessary for the postcommit policy in §6.

**Callback versus return:** callback-first stages, then return commits; return-first records RETURNED_WAITING, then callback commits. A callback immediately after physical SDK return but before recordReturned still stages; recordReturned consumes it. No table entry removes a waiting object/gate, so no returned-empty publication/removal gap exists.

**Callback versus throw while INVOKING:** callback-first only stages and throw commits uncertainty; throw-first commits uncertainty and callback is inert. Success/failure never wins merely by acquiring the monitor before throw.

**Two different candidates:** if both linearize before outcome report, CONFLICT is unavoidable in either order; return or throw then commits uncertainty. If return+first candidate already commits before the second candidate acquires the monitor, the second is postcommit contradiction. These are different serialized histories, not a claim that all simultaneous multi-event schedules have identical results.

Notation: I=INVOKING; W=RETURNED_WAITING; S/F/U=corresponding COMMITTED terminal; X=HOLDER_REFUSED. P=holder exact R PENDING; N=no outstanding/no current L; U(R)=absorbing uncertainty with R retained. Rows assume exact sole custody and no subsequent admission unless stated. “Retry” means holder permits a new admission, not authorization for an ordinary product reinit. All rows grant **zero external/host effect permission**.

| # | Events / linearization | Settlement | Holder | Current L | Retry | Event accepted / disposition | Protocol violation | Effects |
|---|---|---|---|---|---|---|---|---|
|1|SUCCESS → returned|I/SUCCESS then S|P then accepted success|Only after return commit|Yes at holder level; ordinary healthy-L setup must fast-path|STAGED then COMMITTED|No|0|
|2|FAILURE → returned|I/FAILURE then F|P then N|None|Only after return commit|STAGED then COMMITTED|No|0|
|3|Either candidate → thrown|I/candidate then U|P then U(R)|None|No|STAGED then COMMITTED uncertainty|No unless candidate conflict|0|
|4|returned → SUCCESS|W then S|P then success|At completion commit|Holder yes; product reinit restricted|WAITING then COMMITTED|No|0|
|5|returned → FAILURE|W then F|P then N|None|After completion commit|WAITING then COMMITTED|No|0|
|6|thrown → callback|U throughout late event|U(R)|None|No|Throw commits; late callback IGNORED|No claim that callback proves violation|0|
|7|SUCCESS and FAILURE concurrent, both before return report|I/CONFLICT then U on return|P then U(R)|None|No|First STAGED, opposite CONTRADICTION, return commits|Yes|0|
|8|One callback races returned|Callback-first I/k→S/F; return-first W→S/F|P then one accepted result|Exactly one L for success only|After result; healthy-L restriction remains|One staging/waiting event, one COMMITTED|No|0|
|9|One callback races thrown while I|U regardless of order|U(R)|None|No|Candidate stages or is ignored; throw commits|No unless conflict already recorded|0|
|10|Same candidate twice before return|I/k unchanged by repeat; S/F on return|P until return|None before return|No before return|STAGED, DUPLICATE, COMMITTED|No|0|
|11|Opposite candidate before return|I/CONFLICT; U on return|P then U(R)|None|No|CONTRADICTION then uncertainty commit|Yes|0|
|12|S then SUCCESS again|S unchanged|Original result unchanged|Same L if still current|No new permission; same holder state|DUPLICATE; no holder call|No|0|
|13|S then FAILURE|S unchanged|Original result unchanged|Same L may remain current|No new permission; same holder state|CONTRADICTION; no holder call|Yes, diagnostic only|0|
|14|U then any callback|U unchanged|U(R)|None|No|IGNORED; no holder call|Not inferred from unknown outcome|0|
|15|Old settlement receives event after newer R2|Old terminal remains; or nonterminal old object reaches X if custody was bypassed|R2 unchanged|Whatever actual R2 state permits|Determined only by actual holder state|Terminal late rule or one HOLDER_REFUSED|Custody bypass is misuse; late duplicate itself need not be|0|
|16|Return with no callback, indefinitely|W|P|None|No|WAITING; no automatic transition|No|0|
|17|F then FAILURE / SUCCESS|F unchanged|N or newer state unchanged|No new L from old object|Actual holder controls, no rollback|DUPLICATE / CONTRADICTION|No / Yes|0|
|18|W then invalid thrown report|U, or X if holder refuses|U(R) if accepted|None if accepted|No if accepted|One uncertainty commit or refusal|Yes|0|
|19|Returned commits first candidate while opposite callback waits on monitor|S/F; waiting callback is terminal contradiction|Accepted first result unchanged|Success L only|Actual holder controls|COMMITTED then CONTRADICTION|Yes, postcommit bound|0|

No spontaneous timer, cancellation, Activity loss or normal-return-only event produces failure. If no callback ever arrives after normal return, W/P persists and blocks admission. No liveness promise or timeout-selected retry.

## 6. Postcommit policy, authority and retention

**Select option A: immutable accepted API result; late contradiction is diagnostic only. Select retention option1: no settlement link required alongside L.**

Terminal event rules:
- COMMITTED_SUCCESS + SUCCESS or COMMITTED_FAILURE + FAILURE → DUPLICATE, no violation, no state change/holder call/L return.
- COMMITTED_SUCCESS + FAILURE or COMMITTED_FAILURE + SUCCESS → CONTRADICTION, protocolViolation=true for this returned event only. No state change/holder call/retry/reset.
- COMMITTED_UNCERTAIN or HOLDER_REFUSED + any completion → IGNORED. These phases do not assert an accepted success/failure against which to classify a completion contradiction.
- returned after S/F is DUPLICATE; thrown after S/F is CONTRADICTION (caller outcome misuse), no mutation.
- Any outcome report after U or X is IGNORED. U may have arisen from throw or from conflict+return; no extra invocation-history field is retained to classify these late outcome reports. Do not falsely diagnose a duplicate return after conflict+return as proof of caller misuse. No stored exception or attempt to infer which external holder event won.

This is an explicit **ASRA bounded reduction rule**, not a vendor exactly-once assertion. An accepted result means: the trusted adapter reported normal invocation return, a completion candidate was selected with no contradictory candidate already linearized, and S accepted that exact request's one-shot outcome. It does **not** mean no later vendor anomaly exists, no SDK work remains, guidance is clean, or real calls are authorized. D182's inherited documentation of an initialization result supports this API-level interpretation; no additional vendor fact is needed to implement the reduction. We do not claim the SDK promises “first callback wins.”

Why no anomaly authority latch: a latch retained only by an old settlement cannot protect B's holder-only fast path or prevent retry already enabled by accepted failure; checking it would also create a new mutable authorization boundary and timing race at every consumer. A persistent use-suppression feature would require a different process revocation/attachment contract, not silently reuse closed R. It is unnecessary for **the selected logical API-result contract**, and not selected here. L denotes the accepted serialized result, not proof of physical correctness under arbitrary later contradictory vendor behavior.

Consequences are explicit and symmetric:
- Success then late failure may leave original L current; matchesCurrent(L) can still return true. Future HostIngress is **not required to retain/query this settlement** for authority under this bound. All independent H/V/C/E/D182 activation gates remain mandatory.
- Failure then late success does not reopen old request or undo a newer R; a permitted retry may already have occurred. This does not prove vendor work was physically drained.
- Old R cannot truthfully mark the holder uncertain after closure. Never log a successful uncertainty transition when the holder was not called or refused.
- A caller may observe the event's bounded violation report outside core locks; core itself neither logs nor stores it. No cumulative counter, history, “healthy forever” flag or growing diagnostics.
- A requirement to revoke lineage on every arbitrary future contradictory callback would be a stronger future product contract, not something this design secretly satisfies. No such production guarantee is made or enabled by D183.

Vendor-retained completion may keep settlement alive. Its graph is constant-size: settlement→fixed holder/R→holder's current bounded state. It has no path back from L/holder to settlement and no Activity/raw SDK graph. Holder may later reference one newer R/L; that does not give old settlement authority over it. Arbitrarily many vendor-retained old closures could retain many constant-size objects: no claim of vendor leak freedom or globally bounded vendor retention. ASRA adds no registry/history to retain them itself.

No L field is required in settlement: winning EventResult carries the exact object from S54; holder already retains current L. Losing/late calls expose no cached success token. Host delivery is a separate future weak/local handle and must never make process acceptance dependent on A survival.

## 7. External boundary and process-only adapter contract

D182 still owns admission, main-lane authority retirement and local prechecks. Selected construction order for future code:

precompute arguments / complete deterministic invalidation for admitted R → construct one settlement → construct the trivial noncapturing-of-A completion adapter → immediately enter external SDK expression outside all core monitors.

Construction is the minimal INVOKING marker, not proof the SDK executed. No markInvocationEntered method needed because before invocation no callback or return/throw event is legitimately reportable. Settlement must not be published to unrelated producers.

Definitive local failure before the external expression belongs to the **future mediator**, not this core. Prefer handling it before construction with exact S.completeFailure(R). If construction/closure preparation succeeds but a provably local pre-entry failure aborts, abandon the unpublished settlement and complete exact R from that still-local mediator; no settlement events may subsequently be used and no callback could have escaped. This is the sole pre-entry custody-abandonment exception, not a way to recover an entered invocation. Missing proof of no external escape requires conservative recordThrown after the boundary, never completeFailure.

Completion adapter performs only reference-null classification (`error === null` conceptually) → SUCCESS/FAILURE → recordCompletion. No raw KNError/Throwable/code/msg/toString enters core; no overloaded equality/error getter is needed. No UI/O/logging or user delivery callback runs inside this SDK completion closure, even after recordCompletion returns. If it commits after return on a worker, process L still publishes without immediate host delivery. A future independently scheduled eligible ensure may query current L; a notification mechanism is not part of this core or required for its correctness.

The actual external call is outside settlement and holder locks. Its try/catch encloses only that external expression and the minimal candidate callback it can invoke. On actual throw, caller reports recordThrown. On actual normal return, caller reports recordReturned outside that catch. Do not catch a later report/UI/log exception and falsely call recordThrown for a normally returned SDK expression. No external invocation lambda or commit/success/failure lambda is accepted by settlement itself.

A synchronous callback executes the short candidate method and returns to vendor without host effects. A worker callback can enter at any time. Other threads serialize on the monitor; no busy wait, sleep, executor, post, queue or thread-affinity assumption. The core calls no user function capable of synchronous reentry while its monitor is held; sequential recursive vendor callbacks simply make successive method calls. A standard JVM monitor is reentrant, but reentrancy is not used to smuggle external work under the lock.

Publication ends this core's responsibility. It never calls H, O.onSdkReinitialized, sdkInitialized assignment, runOnUiThread, view attachment, C/E/F, HostIngress/V or any SDK method. Reports supply no host permission. Main-lane delivery, exact original host/local interval/current-L checks and atomic product enablement stay under D182.

## 8. Future deterministic fake evidence

Thirty case groups, **not predicted @Test count; no tests added or executed in D183**. Use the real unchanged holder, not a mock holder that calls arbitrary functions under the settlement monitor. A harness can model vendor sequencing outside core; the production class must have no function-taking API.

| Group | Required stimulus / assertion |
|---|---|
|T1|Fresh exact admitted R; I/NONE; holder P/current null; no settlement admission.|
|T2|Synchronous SUCCESS: I/SUCCESS, holder P, current null, overlapping admit refused.|
|T3|Synchronous FAILURE: I/FAILURE, holder P, no early retry.|
|T4|Staged SUCCESS+returned: phase S, exact returned L === holder.currentLineage; old/no other token accepted.|
|T5|Staged FAILURE+returned: phase F, holder N, new R now admissible.|
|T6|SUCCESS+thrown: U(R), no L and every retry/completion refused.|
|T7|FAILURE+thrown: same U(R); staged failure never released R.|
|T8|Thrown with no callback: U; later completions do not alter holder.|
|T9|Returned with no callback: W/P; repeated inspection/return not success or failure.|
|T10|Returned then SUCCESS: exactly one winning report carries L.|
|T11|Returned then FAILURE: exact confirmed failure only.|
|T12|Actual two-thread callback/return race; both executions accounted for; exactly one COMMITTED result, one valid L or exact failure. Also deterministic callback-first/return-first and physical-return/report gap schedules.|
|T13|Actual two-thread callback/throw race from I; both accounted for; U always, L never. Test both candidate kinds.|
|T14|Both pre-return opposite orders and concurrent completions joined before return: CONFLICT then U; never first/last-wins before commit.|
|T15|Same pre-return candidate repeated: idempotent, no violation/no early holder commit; normal return commits once.|
|T16|Late same callback: DUPLICATE, no L returned, original L identity/state unchanged. Static terminal-path inspection establishes no second holder call; outcome equality alone cannot prove call count.|
|T17|Late opposite after S and after F: returned violation only, terminal/holder/newer R unchanged; no persistent latch or rollback.|
|T18|Any callback after U: IGNORED, U absorbing; no false success/failure attribution.|
|T19|Old terminal callbacks while newer R pending; and bypassed-custody nonterminal old R: new state untouched, old commit refused.|
|T20|Foreign holder/R pair and same-module fabricated R: constructor grants no authority; each final target reaches X, both real holders unchanged.|
|T21|Defensive refusal for success/failure/uncertain targets using already-settled or uncertain real R; X absorbing, no fallback attempt.|
|T22|Structural fields/imports/signatures: no Android/Kakao/raw error/Throwable/H/O/C/E/F references, no collections or scalar identity substitute.|
|T23|No function-taking constructor/method/commit hook and no external invocation API.|
|T24|Source call-graph review proves lock contents limited to local/S; fake external call occurs only outside core and can synchronously notify without deadlock. Dynamic outcome alone is not a proof of no locks; no production test hook added.|
|T25|Worker-only completion publication valid; no lane dependency/host effects required.|
|T26|Only success-committing EventResult carries exact S-issued L; snapshots/copies do not mint authority; fresh matchesCurrent rejects after new admission.|
|T27|Confirmed failure opens holder retry only after normal-return report; normal return alone stays blocking.|
|T28|Inside fake synchronous failure callback, actual attempted second admit returns null; after fake invocation returns and recordReturned, next admit succeeds. Count both attempts.|
|T29|Future completion-fixture capture contains settlement only, no A/O/view/UI closure; core field graph independently SDK/Activity-free. This is fixture/structure evidence, not production closure or GC proof.|
|T30|Many duplicate/late events leave fixed state/field graph; no event history/counter/registry growth. Include repeated return and invalid returned→thrown classification.|

Additional brackets: commit while another completion waits for settlement monitor; foreign/newer-holder refusal under contention; no simultaneous holder/settlement snapshot guarantee; no Lineage caching on late reports. Do not add a commit lambda merely to force a race. Private-monitor coordination in test fixtures, if used, must not become production API or evidence of supported reflective callers.

Concurrency harness must use CountDownLatch/barrier and bounded joins, no sleeps; each worker unconditionally records attempted entry and completion, timeout fails the test, worker exceptions propagate, and all workers are joined/confirmed finished. A null result is not proof the worker executed. D181 T16's stimulus-accounting limitation is retained. Uncontrolled simultaneous scheduling alone does not establish both lock orders; add deterministic order cases and use source proof for the no-gap invariant.

## 9. Inherited evidence and fresh product scan

D182 §9's vendor evidence boundary is inherited: API completion result/null-vs-nonnull examples, but UNKNOWN exactly-once/thread/synchronous timing/postcallback throw impossibility/throw zero-side-effect/physical drain. No broad vendor research or new vendor fact is required; this design explicitly accepts all precommit timings. D183 does not claim fresh official SDK verification, physical execution or general safety under postcommit contract anomalies.

Fresh full Kotlin inventory:36 main-source files;29 test-source files. Holder type exists, settlement class absent. Holder16/helper18/O24/H42/C46/E36 tests; C/E82; Android @Test630, relevant585, unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36). No change in counts. FuelStationEvidenceAdmission24 remains relevant.

| Structural surface | Fresh result |
|---|---|
| Holder product caller / production instance |0 /0; type references only within holder main source |
| Settlement class / product caller |0 /0 |
| MainActivity holder/settlement refs |0 /0 |
| KNApplication holder/settlement refs |0 /0 |
| C/E/F product callers |0/0/0; dormant core cross-references are not product wiring |
| HostIngress / proxy |0 /0 |
| Raw callbacks / six delegate setters |17 /6 |
| INIT / NEW_DESTINATION / direct SDK starts |1 /1 /0+0 |
| Factories |M725/761/3171 three + BOnlyRealFactoryBridge121 one =4 |
| Current raw init |M1074 Boolean guard;1092 external call;1098 callback;1099 UI;1112–1114 Boolean/O/view; no settlement |
| Application |A9 super→A10 SDK install; no holder/settlement |
| Production ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once / SDK idle |OPEN / NOT ENFORCED; NOT PROVEN |
| Real-call authorization |NO |
| G6-ACTIVE / G6-EXEC |OPEN / OPEN |
| planning_dispatch / Fuel / version |false / OFF /0.5.21 code50 |

Inherited D180 implementation `2edfb2e10464d7c47aff025b0ddd290fd89c985e`, [run36239031049](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36239031049), job108395976438: model479/479 PASS,0FAIL; Android full unit PASS; debug PASS; artifact quota FAIL; overall workflow FAILURE. D181 verified that evidence; D183 neither reruns nor claims new log/test verification.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

## 10. Exactly one next task and STOP

**NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT SDK INIT INVOCATION/COMPLETION SETTLEMENT CORE IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Implement only the selected new class/test at §2 paths, using unchanged D180 holder and §§3–8 contract. No production instance/caller, MainActivity/KNApplication changes, actual SDK invocation, H/C/E/O/F changes, HostIngress/proxy/V, clean issuer/FREE, adapter/coordinator/B/readiness/permit, Fuel/planning activation, provider/device/APK/AWS/secrets or model/version change. Selected, not started; future implementation validation follows its separately authorized scope.

D183 changes only this audit and minimal authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. D179–D182 and older evidence, MASTER, PHASE PLAN, ASRA_DECISIONS and all source/tests remain unchanged. No new process authority/latch/architecture beyond D182's selected settlement boundary; DECISIONS update unnecessary. Documentation commit uses [skip ci]; commit SHA, exact four-file scope/content and remote main are verified at closeout. STOP.
