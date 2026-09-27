# G6 D217 — R3 inherited O-monitor exact cleanup / post-monitor drain design and evidence audit

## 1. Decision, recovery and scope

**Verdict B; concrete smaller placement/protocol blocker YES.** Select question **D: an explicit owner-side, outside-O cleanup handoff**. Existing H/O APIs can perform exact cleanup, but current custody has neither a bounded cleanup-debt state nor an explicit caller-owned post-monitor drain entry. No existing guaranteed outer seam was found. No new H/O core primitive is justified.

**The smaller primitive below is implementation-ready YES; complete R3 repair/guaranteed product drain is NOT implemented or proven.** This is a design decision, not a source/test PASS. R1/R2/R4/R5 remain deferred and unfixed.

Repository: rainbowphone89-cmd/asra-driving-ai. Requested audit mode: GPT-6 Astra / Medium. Expected remote main verified before work: `88cb2046248ef3bb1f7bcbddc5ab35ffa76ba09b`.

Recovery record: the preceding **D216 repair attempt was NO-CHANGE SAFE STOP** at the missing synchronous cleanup handoff. Source0, test0, docs0, commit0, CI run0. It did not close any R1-R5 defect. D216 is reserved for that attempt in this history; this new documentation audit is D217. Repository tree inspection found no conflicting D216/D217 document. This audit does not restart the whole D215 repair task.

Read scope: current handoff prefix; [D215 R3 section](PHASE_5_G6_D215_DORMANT_ORIGINAL_ROOT_LAUNCH_CUSTODY_ACCEPTED_FINAL_PRODUCER_INDEPENDENT_AUDIT.md); custody H call sites/retirement; H source; relevant O synchronized launch methods; relevant H/O test bodies. P and C lock bodies were additionally inspected to decide cleanup separation. Historical planning documents were not reread.

Pinned source shorthand at input main (unchanged from D214 implementation `b6701c7dc9d66d0311e49408aebe3c6e48bbfe99`):
- M: app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt.
- H: action/LegacyHostGeneration.kt; O: action/ActiveGuidanceSnapshot.kt.
- P: action/LegacyGuidancePreparedEvidence.kt; C: action/LegacyGuidanceOwnership.kt.
- HT/OT: action/LegacyHostGenerationTest.kt and ActiveGuidanceSnapshotTest.kt under src/test.

## 2. Exact schedule and A-E decision

T1 already owns the **exact original O intrinsic monitor** and enters custody. T2 owns H.monitor in H.mutate/begin and waits to run a synchronized O method. If T1 calls H.effect/bind/check/fail/begin, it waits for H while still owning O: T1 O -> H, T2 H -> O. Owner-local-lock release alone does not break this cycle.

Returning from a nested custody method does not release an outer caller's synchronized(O). A finally block inside that custody method is still inside the caller's monitor. Even moving code outside an inner synchronized(O) is insufficient if the caller inherited another reentrant acquisition. Thread.holdsLock(exactO) tests the executing thread's ownership; it is not a global promise that no other thread currently owns O.

| Option | Source-backed finding |
| --- | --- |
| A Existing guaranteed synchronous outer seam | NO. M's driver/callback/command returns can all return into an O-owning caller. The private create seam has no product caller; no installed outer wrapper owns all such returns. |
| B Debt plus existing necessarily called drain seam | NO as stated. Exact debt is feasible, but neither a debt slot nor a necessarily called outer drain exists. M798's already-retired return cannot drain later. |
| C Tiny H/O post-monitor core primitive | Not selected. H already has exact fail and weak identity validation. O/H cannot execute after release of an arbitrary caller-owned O monitor merely by returning from their own method. Changing core would not supply that missing caller boundary. |
| **D Explicit owner-side cleanup handoff** | **SELECTED.** Add only a private exact retired-owner debt/drain primitive. A cooperating caller invokes its zero-argument drain after it has actually left all original-O monitor acquisitions. The primitive checks that precondition again. |
| E No guaranteed seam | This accurately describes current source; it does not prove safe denial impossible. The minimum prerequisite is D, not an invented scheduler or global unlock hook. |

Why Verdict B: a proposed debt protocol must not be presented as an already-installed outer return guarantee. Freeze and prove the smaller owner-side primitive before resuming full R3 entry-guard repair. Existing core semantics are sufficient; the missing piece is owner-side custody/placement. Automatic drain on arbitrary monitor exit remains unavailable.

## 3. Immediate denial is independent of H cleanup

On inherited exact O detection, the future R3 guard must not call H even to classify the failure. Use the original fixed weak O binding/current invocation's already-promoted exact O, never a newly-current Activity/O lookup.

Immediate local protocol:
1. Under only owner-local lock, publish irreversible retired/denied, revoke final-visit eligibility, detach capsule, take exact prepared handle/claim/gate as locals, clear pending command/reply authority, and record any known exact claim as cleanup debt. Do not call the gate or a core while holding owner lock.
2. Release owner lock. Fail the detached final gate using its own flags. Owner retirement already prevents acceptance during this short interval.
3. Outside owner lock, P.retire and exact C.disarm may run as specified in §6; clear detached capsule A/O/W/trip/driver/inputs references in a failure-safe tail. No acceptedCount increase or new producer/permission is allowed.
4. If this thread still holds exact O, leave H debt pending and return denial. Do not attempt effectAtDelivery, fail, H.inspect, wait or monitor probing that acquires H.
5. A-slot clearing is a distinct original-lane, exact-slot operation; off-lane denial may leave the stale slot blocking. H debt/drain does not discover/replace/clear a successor Activity slot.

Local denial is not a cleanup receipt. It does not revoke an H claim by itself. Known raw locals may remain until the current stack unwinds; this is not permission for a new durable raw capture. D215 R2's separate retained worker closure defect is still open and this audit does not claim to repair it.

For a begin rejected before any owner/claim exists, refuse construction without H/root permission creation; there is no H debt. If the owner has already been published/prepared, deny that exact owner and clean its exact P/C state, with H debt only for an actually returned claim or explicitly recorded in-flight acquisition.

## 4. Minimum private primitive and raw-free debt

Placement: private non-inner support within M's existing dormant custody block, owned by exactly one OriginalRootLaunchCustody. No public API, global collection, generic dispatcher, arbitrary callback/body parameter or new core API.

Minimum conceptual methods (names may be implemented equivalently):
- owner-local record operation: recordExactHostCleanup(returnedExactClaim). Private to the trusted owner result/retirement path; no externally supplied root/H/O tuple. It accepts only that owner's own fixed H.beginLaunch result, or its previously adopted exact claim.
- local denial/retirement transition: irrevocably detach permission/raw custody and record the adopted claim without H.
- `drainExactHostCleanup(): DrainResult`: **zero arguments**, cleanup only, private fixed owner receiver. Caller cannot supply an O, Activity, H, root, claim, lambda or replacement owner.
- A small SDK-free DrainResult distinguishes PENDING_MONITOR, AWAITING_RESULT, NO_CLAIM, ALREADY_ATTEMPTED, EXACT_PENDING_CLEARED, REFUSED_STALE, BLOCKED_UNAVAILABLE and FAILED_UNKNOWN. It is diagnostic only.

The missing **handoff** is a direct invocation on the already-held exact retired owner after the cooperating caller exits its own outer synchronized(O), including exception paths. The caller must retain that exact owner reference, not retrieve whichever owner is in A.currentSlot later. No generic run-under-monitor lambda wrapper is introduced.

Debt fields, bounded to at most one launch claim for this one-launch owner:
- SDK-free exact owner stamp (fresh identity with no wrapped owner/Activity).
- Fixed H generation and process identity, fixed root, exact returned LaunchClaim.
- Claim-bound original-O identity marker (`claim.ownerIdentity`, H-created marker; not scalar launch number and not raw O).
- Acquisition/cleanup state and one-shot diagnostic outcome.

No debt field contains strong A/O/W/trip/driver/guidance, callback payload, Checkpoint, AssemblySource, arbitrary lambda, history, current resolver or successor owner. H itself already weakly references original A/O (H94-96); the claim's identity marker does not wrap O (H31-43/96).

**H.fail still requires actual original A and O.** Drain promotes only the original owner's already-existing immutable weak activity/attachment-observation references into invocation locals. These weak references are not moved into a raw-bearing debt or replaced with a current-object resolver. It never reads current naviView, parent, trip, SDK, global Activity or a current claim. Missing original weak referents is BLOCKED_UNAVAILABLE, not permission to substitute. Original attachment weak-reference capture is a trusted constructor fact; H independently checks exact host/owner at entry. Host pointer never becomes a debt field or payload.

Debt does not keep the retired owner/Activity alive through a global registry. If no caller retains the owner, eventual cleanup is not guaranteed; no cleanup success may be inferred from collection or lost references. General GC/retention closure remains unproven.

### Bounded state and lifetime

Track claim acquisition separately from cleanup disposition:
- NOT_STARTED / ACQUIRING / CLOSED_NO_CLAIM / EXACT_RESULT. This is one attempt, not a queue or retry.
- Once exact claim cleanup is owed: PENDING -> ATTEMPTING -> terminal recorded outcome. Repeated publication of the **same** claim is idempotent. A different claim for the same slot is a protocol violation; never overwrite the old debt or adopt the newer claim.
- A drain while acquisition is still ACQUIRING reports AWAITING_RESULT; it must not permanently consume an empty slot. The returning H caller retains cleanup ownership until exact adoption or debt publication.
- Inherited O monitor leaves PENDING unchanged with H call0. One-shot is consumed only when an outside-O attempt reserves the exact debt, or terminal missing-original evidence makes the attempt unavailable. No H retry loop.
- Reserve the debt under owner lock, release that lock, then call H at most once. Concurrent/duplicate drains see ATTEMPTING/terminal and are inert.
- Publication/denial must complete before detached raw refs are cleared. No debt captures raw locals; all acquired-result publication is identity/state only.
- Exceptions record FAILED_UNKNOWN; never fabricate a success receipt, schedule retry, reopen the owner or discard an in-flight returned result as if it were cleaned.

## 5. Drain entry, H.fail semantics and successor isolation

Before H entry:
1. Debt is attached to the same irrevocably retired owner stamp; exact H/root/claim/O marker still match the fixed acquisition binding.
2. Promote original weak A/O only. If unavailable, stop with no H call.
3. `Thread.holdsLock(exactO) == false`; otherwise leave pending. This check is immediately before the H call after any local admission steps, with no external callback/widget seam in between.
4. Under owner-local lock reserve this exact debt once; perform no external/core operation there. Recheck the monitor precondition outside the lock if needed.
5. Call existing process.fail(fixed H, exact claim, fixed root, original A, original O) with a fixed, invocation-local deterministic mutation: verify exact callback O and call O.failPendingLaunch(the number supplied by H). No retained callback, raw trip, view or current lookup is needed.

H71-75 delegates to mutate with retireOnReturn=true. H179-195:
- Under H.monitor, eligible verifies process, live host, original owner and host state.
- The claim must match H generation, root and internal original-owner identity; **currentClaim must be that exact object** before mutation.
- H clears currentClaim before invoking the deterministic O cleanup.
- Newer claim -> CLAIM_RETIRED refusal before O callback; different H/root/O -> exact refusal. No successor O mutation occurs.
- Callback false is not an O-clear success. Callback throw yields MUTATION_FAILED with H claim revoked; cleanup remains unknown.
- Inactive/invalid/released/missing-original cases can refuse before mutation. Classify refusal; do not forcibly retry or call O directly around H.

Only Applied(true) records that exact pending O cleanup occurred at this call. Even that result is not a general lifecycle-clear receipt, S completion, C FREE or root-settlement authority. Applied(false), Refused and thrown outcomes must remain distinct.

Drain never requires that A's custody slot still equals the old owner: a newer slot must not turn into a new cleanup target. Exact immutable receiver/debt plus H claim comparison supply isolation. The drain never writes A's slot or V token. If a newer H claim appears before H acquires its monitor, H atomically refuses the old claim. If old cleanup wins first, a later new begin creates its own distinct claim. No independently-current claim is selected.

“Outside O” means the current draining thread does not own the original O monitor. It does not require a racy global test of monitor freedom. Another thread may temporarily own O; avoiding deadlock requires that **all future custody H entry sites** follow the same refusal rule. The primitive alone does not repair the currently unguarded sites or arbitrary external misuse of H.

## 6. P/C separation and lock graph

P.retire (P170-180) takes only P.lock and changes local phase/retired/outcome fields. All P synchronized sections were inspected; external/core calls occur outside P.lock. C.disarm takes only C.lock and checks/sets exact prepared attempt flags. C's locked bodies invoke no supplied callback/H/O/SDK. There is no P.lock -> O/H or C.lock -> O/H reverse path in the inspected cores.

Therefore, for current dormant PREPARED/READY custody, P.retire followed by C.disarm(exact p.attempt) is safe while O is inherited, provided owner lock is released first and P.lock/C.lock are not held together. This is a lock-graph safety conclusion, not a wait-free claim. H cleanup alone needs post-monitor debt. R5-P returned-but-unadopted p remains the local caller's separate cleanup responsibility. No C.cleanupSucceeded or global reset is added.

Required graph:
- O-held refusal -> owner-local fields only; release owner lock.
- O-held cleanup -> P.lock, release; then C.lock, release. Gate flag update is separate from owner lock.
- Outside-O drain -> owner-local one-shot reservation, release -> H.monitor -> deterministic O monitor.
- Never O -> H; never owner-local lock -> P/C/H/O/L/V/S/Pco/driver/scheduler/widget or gate lock; never H callback -> owner cleanup.
- Do not use wait/notify to release a caller-owned O monitor; it changes the caller's critical-section semantics and creates an uncontrolled waiting protocol.

## 7. Complete custody H-entry inventory

All eight current direct H call sites were enumerated, plus the future R5 obligation. “Drain” below is the selected explicit handoff, never a guaranteed current caller.

| Path / pinned M line | Detection point before H | Immediate refusal | Debt / safe drain |
| --- | --- | --- | --- |
| prepareAndClaim beginLaunch / 517 | Exact original O obtained, before begin; earliest constructor refusal may avoid creating owner entirely | Refuse begin; deny already-created owner; H begin0 | No claim -> none; concurrent in-flight result uses §8 |
| prepareAndClaim final effect / 531-533 | After fresh(parent) returns, before effect | Deny, no worker escape | Already returned exact claim -> pending; outside-O drain |
| factoryReducer pre-bind effect / 588 | Exact cap O fixed, before effect | STALE/denied, no trip bind | Existing exact claim -> debt |
| factoryReducer bind / 598 | Immediately before H.bind, outside owner lock | Deny; do not bind reserved trip | Existing exact claim -> debt; local trip ref clears with capsule |
| factoryReducer post-bind effect / 608 | Before post-effect (normal H.bind's O method has returned; inherited outer O still must be checked) | Deny, no SUCCESS authority | Same exact claim, no replacement |
| canAcceptFinal effect / 776 | After parent freshness seam, before effect | Accepted0, revoke visit/retire | Same exact claim -> debt |
| canAcceptFinal checkBoundTrip / 778 | Before check, no O-held entry | Accepted0, no O predicate through H | Same exact claim -> debt |
| retire fail / 817 | After local detach; before any H operation; already-retired calls must not bypass a separate pending drain | H.fail0 while inherited; do not recurse into old retire cleanup | Record once; explicit outside-O drain |
| Future R5-H adoption failure | Returned local claim remains cleanup-owned until published; inspect exact O before any fail | Deny, owner claim remains unadopted | Publish that returned claim into same bounded debt; drain only outside O |

Ingress-level guard placement at create/start/replies/route/final/retire must deny before any new producer/accepted permission can escape; per-H checks remain the final enforcement. A guard must not use H to discover whether O is inherited. RouteReducer has direct O pending checks (M666), not a hidden H call, but its failure/throw tails can reach retire. S wrapper returns and final-handler finally cannot be assumed to have escaped an outer synchronized(O). Future R4 attachment H freshness would need the same guard, but it is not currently an H call and is not implemented here.

The missing primitive must be proven first. This inventory freezes subsequent full-R3 placement requirements; it does not authorize R1/R2/R4/R5 repair in the next primitive task.

## 8. R5 interaction, without implementation

A future H.beginLaunch return owns a real claim even if retirement won before M523 adoption. The returning invocation must:
- adopt into owner only if the original owner is still live/exact; otherwise record the returned exact claim for cleanup;
- transfer cleanup responsibility only after the bounded owner debt accepted that same claim, with ACQUIRING distinguishing not-yet-returned from no-claim;
- if safe outside O, request direct drain on the same receiver; if O is inherited, return pending handoff to the cooperating caller, never H.fail inline;
- never copy a newer currentClaim or fail an existing successor instead.

If retirement/drain runs before the H call returns, it cannot consume the future claim's obligation. If successor begin wins before old result cleanup, H's identity gate refuses the old claim. This is a future R5 protocol constraint; no adoption-race source/test is changed by D217 or implicitly included in the selected smaller primitive implementation.

R1 still needs its no-new-parent-read final validation. R2 still needs exact execute-only worker continuation/retention repair. R4 still needs attempt/token failure cleanup. This design introduces no widget reads, raw closure, V mutation or mode/root reminting that would obstruct those repairs.

## 9. Is drain required for safety or for progress?

**Automatic eventual drain is not required for bounded fail-closed denial, but is required before claiming that exact H/O cleanup completed.** Permanent blocking is an allowed conservative fallback for this dormant prerequisite; it is not a successful repair of every liveness/retention obligation or a usable product lifecycle policy.

If no drain ever occurs:
- Retired owner cannot accept, reissue a producer or use a cleared capsule, assuming its deny guards are correctly installed. P is retired and the exact C attempt disarmed.
- H can still report CURRENT for the undrained exact claim, and O may still hold its pending launch/trip. Local denial does not revoke these core facts. This is retained cleanup debt/potential retention, not proof of global raw-object release.
- C.disarm deliberately leaves C in PREPARED, so another preparation in that realm remains blocked without separately authorized cleanupSucceeded (forbidden here). Unknown baseline stays unknown.
- H.begin itself can supersede an old claim (H168-175); it is false to claim that the old claim blocks every future H launch. Old debt must remain unable to fail that successor.
- Pco/S completion is not inferred; no finishRoot/FREE. A stale off-lane Activity slot may add liveness blocking.
- In the trusted dormant boundary there is no new pair/scope/entry/vendor authority from pending debt. This is not a guarantee against an arbitrary external caller already holding H/claim/raw references, nor a fix for D215's other defects.

Thus this is a concrete cleanup ownership/placement blocker, not evidence that safe local denial requires asynchronous execution. A future product integration must provide a real outside-O caller handoff or explicitly retain blocking; that integration remains OPEN.

## 10. Evidence and deterministic future plan

No test was added, run or claimed newly executed. Current relevant body evidence:
- HT303-310: newerLaunchRetiresOldBeforeOldBindOrFail uses real H; old bind/fail refuse, fail callback count0, new bind works.
- HT313-318: false checkBoundTrip predicate does not fail the current claim.
- HT248-259/321-329: fixed weak host/owner unavailable paths are tested by explicit weak clear, without GC timing.
- HT350-356: an H effect call has released H.monitor before a later external mutation. It does not prove an inherited O monitor was released.
- HT332-339/393-412: lifecycle mutation failure remains blocked, without a successful clear receipt.
- OT412-432: real O rejects superseded trip/start and accepts the later exact launch; OT368-409 covers lifecycle invalidation.
- Existing H two-thread latch tests (HT140-158) order core operations; they are not proof of a custody post-O drain and need not be rerun for this audit.
- D214 custody wrong-lane and successor tests do not establish inherited-O refusal or an outside-monitor handoff.

Future primitive tests use existing real H/O/P/C and existing Mockito/reflection facilities, no core API/test hook or dependency. Invocation-recording spies must delegate to real H methods; do not replace CURRENT/Applied with canned success. Observe H method calls separately from O mutation counts, since effectAtDelivery is read-only.

| Case | Deterministic stimulus | Required observation / phase |
| --- | --- | --- |
| A Begin under O | Calling thread enters synchronized(exactO), then guarded begin path | H.begin0; owner denied or early creation refused; full-R3 integration test after primitive |
| B Final under O | Valid pending owner/final arrival delivered under exact O | H.effect/check0, accepted0; full-R3 integration test after primitive |
| C Retirement under O | Retire exact owner while holding O; inspect after local transition without asking H for permission inside guard | Immediate H.fail0, retired/gate denied/capsule detached, exact pending debt |
| D Explicit outside drain | Caller actually exits outer synchronized(O), then directly drains same retired owner | Exactly one real H.fail; O exact pending cleared; no new permission |
| E Successor isolation | After old debt recorded, create newer H claim, then drain old | Old H refuses before O mutation; newer pending/claim and successor slot/tau unchanged |
| F Duplicate/concurrent drain | Invoke again after first reservation/outcome; controlled barriers only if needed | No second H call or O cleanup |
| G No drain | Do not invoke handoff | Denied remains denied; pending debt not success/FREE; no timer/retry |
| H Nested inherited monitor | Exit inner synchronized(O), invoke drain while outer O still held, then invoke after outer exit | First H call0 and debt pending; later exact one-shot attempt |
| I Missing originals/refusal/throw | Clear fixed weak ref or use real H stale/inactive/refusal/throwing deterministic owner case | No substitution; diagnostic unavailable/stale/unknown, never cleanup success |
| J Structure/P-C | Inspect debt fields and retained closures; perform P/C denial under O | No strong raw/deferred lambda/global queue; no H/O callbacks from P/C locks |
| K Returned result not yet adopted | Controlled ACQUIRING/debt offer transition; drain before result, then publish exact result | First AWAITING_RESULT, later exact one-shot; actual H-return/adoption schedule deferred to R5 |

No sleep, polling, timeout-based deadlock lottery or pair of deliberately deadlocked threads. Bounded test-harness joins for ordinary controlled execution are not production cleanup mechanisms; prefer same-thread lexical synchronized blocks for C-H. Primitive-only tests cannot be reported as closure of all eight R3 sites or all R1-R5 schedules.

## 11. Inherited CI and unchanged product

Inherited **D214 only** at `b6701c7dc9d66d0311e49408aebe3c6e48bbfe99`: [run36328629545/job108646146918](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36328629545/job/108646146918), model479/479 PASS, full Android unit/Kotlin compile PASS, debug build PASS; artifact storage quota FAIL; overall workflow FAILURE. These supplied/pinned historical results are not execution evidence for this design or its future primitive. No D216/D217 test/build/CI execution or rerun.

OPEN ADAPTER: physical attachment, lifecycle/view removal, callback-lane and voice/UI mediation; actual product custody driver and outside-O handoff; OriginalPair/AcceptedLaunchScope/claimAssembly/HostIngress compose; delegate/six-slot install/arm; C.enter/INIT/NEW; clean baseline/C FREE/app-wide once.
OPEN EXECUTED EVIDENCE: new cleanup primitive/full R3/R1-R5 schedules; real SDK request/callback identity, callback lanes, hostile reflection resistance, bounded two-worker execution, device/audio/runtime and general GC claims.

Product unchanged: Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; SDK idle and SAME_CONTEXT/atomicity UNPROVEN. No provider/SDK/device execution.

## 12. Closeout and exactly one next task

D217 changes only this audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. No source/test/Gradle/core/product change. Historical D215/D214 content remains intact. Docs-only [skip ci]; documentation SHA and verified remote main are reported after publication.

**Exactly one NEXT EXACT TASK: DORMANT EXACT RETIRED-OWNER CLEANUP DEBT / OUTSIDE-O SYNCHRONOUS DRAIN PRIMITIVE IMPLEMENTATION + DETERMINISTIC TESTS ONLY.**

Implement only the private owner-scoped bounded debt, irreversible local-denial split and zero-argument outside-O one-shot drain contract above, with deterministic primitive tests, within the existing dormant MainActivity block and dedicated OriginalRootLaunchCustodyTest.kt. No new product caller, guaranteed-unlock claim, arbitrary callback API or core change. Preserve existing 18 test bodies/coverage, adjusting fixture access only if necessary; distinguish primitive proof from complete R3 entry-guard integration. Full R1-R5 repair remains paused; R1/R2/R4/R5 and broader R3 integration are not automatically authorized by this smaller task.

No Handler.post/runOnUiThread/coroutine/executor/new thread/global queue/timer/polling or delayed callback may carry cleanup authority. No pair/scope/compose/install/entry/INIT/NEW, root settlement/C FREE or product activation. Selected, not started. STOP.
