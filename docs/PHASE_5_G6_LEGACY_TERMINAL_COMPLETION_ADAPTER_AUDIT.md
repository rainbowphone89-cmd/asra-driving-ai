# D-145 — Production legacy terminal-completion / settlement adapter design and evidence audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.** Guarded remote main: `d8f1c1c72779ed99319f21c1b7af12ee20008921` (matched before edits). Source/test implementation remains `1a9da3722c6c39f1a382aa09a9cda7f993666b7d`. No source/test modification, test/build/CI execution, runtime integration, readiness/permit issuance, or SDK/provider execution occurred.

## 1. Decision and bounded meaning

**YES: ASRA can define first-response, app-authoritative settlement without proving SDK terminality.** A reviewed exact one-shot ingress must suppress every other physical callback before payload reads, child registration, factory entry or A-affecting work. Every authoritative continuation must remain represented by its parent or be transferred atomically to a child. Lexical normal return and handler settlement are separate obligations. These are requirements for a future adapter, not current production enforcement.

**A narrow SDK-free terminal/async settlement adapter is required before three-site integration.** `CallRecord` already preserves invocation-return ordering. `WorkStep` does not: finishing a step inside a synchronous callback can remove it before the submission subsequently throws, making `markUncertain(step)` ineffective. Hold the exact step in an adapter-local submission/handler state machine until both obligations resolve. This is a concrete integration hazard, **not a defect in D-143's accepted dormant primitive**, whose caller must supply truthful settlement. No coordinator API/source change is justified.

Select **tracked G4_FINAL_DIAGNOSTIC**, including final route callback and its queued diagnostic handler. This deliberately blocks longer than factory-capability-only tracking. Missing final callbacks or ambiguous submission still block; this stricter policy does not establish SDK idle. Detached diagnostic policy is not selected.

D-142/D-144 references to unknown SDK terminal completion must be read narrowly: SDK terminality remains unknown, but its absence alone need not permanently block a well-formed, one-shot **app-authoritative** response after normal return, handler completion and child accounting. Missing response, ambiguity, malformed response or unaccounted continuation still block. No currently unwired legacy expression gains this settlement contract merely by documentation.

## 2. Evidence classification and source provenance

| Class | Evidence | Scope |
|---|---|---|
| A — CURRENT SOURCE FACT | Current MainActivity, AppWideFactoryAdmission, its tests, ActiveGuidanceSnapshot, Gradle pin | Exact source behavior; not SDK guarantee |
| B — PINNED SDK STATIC/BINARY FACT | Fresh downloaded 1.12.8-hotfix02 AAR, extracted classes.jar, classfile descriptors and bytecode | Particular binary paths; no SDK invocation |
| C — OFFICIAL DOCUMENTED CONTRACT | Current KNSDK, KNTrip and Android Activity references below | What the retrieved reference actually states |
| D — INFERENCE / SELECTED APP CONTRACT | One-shot reduction, transfer-before-release, normal-return barriers, conservative uncertainty | Requires later adapter implementation and evidence |
| E — UNKNOWN / UNSUPPORTED | SDK global idle, always/exactly-once/terminal callbacks, late-callback exclusion, payload lifetime and cancellation guarantee | Not inferred from samples, tests or successful builds |

Read order: MASTER v1.5; PHASE PLAN v1.5; current handoff; D-144 especially successor contract; D-143 provenance; D-142; coordinator source/tests; D-125; referenced D-092/D-114; actual legacy source; current official references; pinned binary recheck; TEST_STATUS; Fuel contract; DECISIONS. No AGENTS.md is present in the repository tree. Non-doc blob hashes at current main match the D-143 implementation tree; no intervening source/test drift. D-144's source inventory remains applicable, with the relevant flow bodies independently inspected here.

Source anchors (all at guarded main):

| Flow | MainActivity anchors | Responsibility |
|---|---|---|
| G4 search | runG4KnsdkPoiProbe:657, reqPoiSearchAround:673, callback:678 | May create first factory |
| G4 baseline | factory:725/callback:730, route:745/callback:748 | May create second factory |
| G4 via | factory:761/callback:766, route:789/callback:792, UI:793 | Final diagnostics; no third factory or guidance mutation in this body |
| Ordinary | startGuidanceWithGoalPoi:3126, Thread:3170, factory:3171/callback:3176 | Worker and pending-launch setup |
| Ordinary failure | UI:3178, failPendingLaunch:3179 | Authority invalidation/cleanup, not merely text |
| Ordinary success | bindPendingTrip:3192, route:3197/callback:3200, UI:3201 | Route and possible A-changing effect |
| Guidance effect | isCurrentPendingLaunch:3202; guideNewDestinations:3255; initWithGuidance:3261 | Execute or reject exact launch; no readiness proof |

`ActiveGuidanceSnapshot.bindPendingTrip` and `failPendingLaunch` call `invalidateLiveAuthority()` **before** their stale-generation checks. Even a false return is not proof that those methods were pure no-ops. `isCurrentPendingLaunch` only checks matching pending generation/reference. Existing stale handling must therefore remain inside tracked responsibility until all already-performed invalidation/cleanup has completed; duplicates must be rejected before calling any of these methods.

Factory expressions remain legacy MainActivity **3**, dormant B bridge **1**, total **4**. Coordinator product callers **0**; MainActivity/KNApplication/B bridge/gate references **0/0/0/0**; production readiness/B-permit issuers **0/0**. App-wide once **OPEN / NOT ENFORCED**. No source change in D-145; F1–F5 bounded closures preserved.

## 3. Official evidence and independent pinned recheck

References retrieved 2026-09-24:

- [KNSDK Android Kotlin reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html), makeTripWithStart and reqPoiSearchAround sections.
- [KNTrip Android Kotlin reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html), routeWithPriority section.
- [Android Activity.runOnUiThread](https://developer.android.com/reference/android/app/Activity#runOnUiThread(java.lang.Runnable)).

Targeted official-domain searches for completion/thread/cancellation supplied no additional applicable guarantee. This is a bounded search result, not proof that no unpublished or other-version contract exists. SDK release, map download cancellation, iOS and REST APIs are not a cancellation contract for these Android requests.

| API | Return; callback signature | Explicit async? | Exactly once? | SDK terminal? | Callback thread documented? | Cancellation guarantee? | Late callback excluded? | Usable settlement fact; remaining unknown |
|---|---|---|---|---|---|---|---|---|
| makeTripWithStart | Unit; (KNError?, KNTrip?) -> Unit | Completion supplied; strict asynchronous-only timing not stated | Not found | Not found | Not found | Not found | Not found | Response interface exists; callback arrival/normal return must be tracked separately. Always-callback, lifetime, idle unknown |
| reqPoiSearchAround | Unit?; nullable completion (KNError?, KNPoiSearchAroundResult?) -> Unit | Completion supplied; strict asynchronous-only timing not stated | Not found | Not found | Not found | Not found | Not found | Result/error interface exists; nullable lexical return is not a success/submission receipt. Same unknowns |
| routeWithPriority | Unit; nullable completion (KNError?, MutableList<KNRoute>?) -> Unit | Yes, reference describes asynchronous route delivery; not a proof excluding every synchronous failure path | Not found | Not found | Not found | Not found | Not found | Response interface, not physical terminality or all-path timing guarantee |
| runOnUiThread | Java void; Runnable.run() | Conditional: immediate on UI thread, otherwise queued | No extra exactly-once/liveness guarantee used | Not applicable | UI thread: YES | Not supplied by this method | Not a SDK callback contract | Register before submission; immediate execution must be supported; queued handler execution cannot be inferred from void return |

For all three SDK APIs, callback always occurs, cannot occur after return/error, cannot be synchronous, no late duplicate, callback lifetime, and network/server/billing idle are **UNKNOWN** in the reviewed contract. Adapter correctness cannot depend on any of them.

Pinned dependency: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`, from the repository declared in Android settings. Fresh static artifact URL:

`https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar`

| Fresh artifact | Bytes | SHA-256 |
|---|---:|---|
| Full AAR | 31,732,161 | `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f` |
| CRC-checked classes.jar ZIP entry | 4,672,451 | `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` |

These independently match D-092/D-125, resolving D-114's shortened AAR transcription without assuming artifact drift. Unlike D-125's truncated scratch archive, D-145 downloaded the full AAR and read its ZIP entry. A small classfile parser inspected descriptors, method bytecode and constant-pool references; no SDK classes were loaded or executed, no decompiler completeness claim is made.

Fresh descriptors: KNBaseSDK.makeTripWithStart takes KNPOI, KNPOI, List, String, Function2 and returns JVM void; reqPoiSearchAround takes int, KNCarFuel, **DoublePoint**, MBR, Function2 and returns kotlin.Unit; KNTrip.routeWithPriority takes KNRoutePriority, int, Function2 and returns void. The current web search API signature says **FloatPoint**, demonstrating why reference prose is not a substitute for the pinned ABI. No signature migration is authorized.

The pinned makeTrip body constructs KNBaseSDK$g on its initialized path. That wrapper bytecode invokes Looper.getMainLooper, Handler constructor and Handler.post before its Function2 dispatch; the fallback makeTrip path also contains main-Looper Handler.post. This independently supports D-114's **bounded path** threading observation. It establishes neither a universal threading contract across all three APIs nor exactly-once, always-callback, terminality, cancellation, payload lifetime or SDK idle. Route/search signatures and bodies were inspected, not exhaustively proved through every internal/native/network path. Thus binary establishes global exactly-once/terminal/cancellation/thread guarantees: **NO/NO/NO/NO**; bounded factory main-post path: **YES**. Keep thread-safe synchronous/throw defenses.

## 4. Exact coordinator operation contract

Distinguish ENTRY_COMMITTED (CallRecord exists), LEXICAL_INVOCATION_STARTED, LEXICAL_INVOCATION_RETURNED_NORMALLY, APP_RESPONSE_CLAIMED, APP_HANDLER_SETTLED and APP_AUTHORITATIVE_SETTLED. SDK_TERMINAL_UNKNOWN and SDK_INTERNAL_IDLE_UNKNOWN remain separate. A handler can be physically off the callback stack while its app-owned queued cleanup is still unsettled.

| Operation | Truthful future production precondition |
|---|---|
| commitLegacyEntry | Exact live root and claimed factory stage, admission still open, directly surrounding the actual expression. Refusal means no SDK call |
| recordInvocationStarted | Exact committed CallRecord; immediately before lexical SDK invocation. No queue, user hook, context seam, payload getter or arbitrary code between marker and invocation; prepare arguments beforehand |
| recordInvocationReturn | Only after that lexical invocation returned normally. Never in finally or catch; Unit is not callback/SDK completion |
| claimTerminalCallback | First exact adapter ingress; underlying coordinator claim must succeed before payload access/effects. Name means app response claim here, not SDK terminal claim |
| finishCallback | Accepted well-formed outcome reduced; all app-authoritative handler/cleanup work completed or registered as valid children; no remaining unrepresented effect. Atomic children insertion precedes parent release; return barrier still applies |
| finishStep | Exact claimed step, truthful no-successor or fixed valid child stages, and adapter has resolved all submission-normal-return and handler obligations. Never just because a callback arrived |
| retireUnsubmitted | Exact registered **unclaimed** step, never submitted/escaped, closed owned evidence. A claimed step cannot use this method |
| markUncertain | Exact still-live call/step on ambiguous escape, invocation throw, malformed/contradictory payload, handler throw or accounting failure. Permanent block; later callbacks cannot repair it |
| finishRoot | Exact root's last explicit branch resolved, no child/call/pending authoritative tail remains. Coordinator zero check is necessary; producer's no-future-work proof is also necessary |

If initial-step registration loses to close after root creation, no submission was allowed yet: finishRoot is safe for that uninitialized exact root. If a valid claimed pre-close factory step loses commit to CLOSING, invoke nothing and finishStep(empty), then finishRoot if last. Other unexplained operation rejection is not permission to proceed or retire; preserve/block the lineage and treat it as an adapter protocol failure.

For claimed work where the adapter itself proves a branch never submitted anything and cannot later submit, finishStep(empty) is the available no-successor operation. For any attempted SDK/queue submission that throws, default to uncertainty; no pinned pre-submit exception class was proven. Neither catch nor finally may manufacture non-escape.

## 5. Narrow adapter state machine and concurrency boundary

Use exact per-obligation identity tied to its coordinator instance/root/token. Maintain monotonic facts, not one mutually exclusive phase enum: submission NOT_STARTED/SUBMITTING/RETURNED_NORMALLY/THREW; response UNCLAIMED/CLAIMED; handler PENDING/FINISHED; uncertain sticky; transfer not-yet/committed. CALLBACK_CLAIMED can coexist with SUBMITTING. Local duplicate latch/tombstone persists for the callback lifetime, with no Activity or raw SDK object needed merely to reject a duplicate. Clear payload/continuation ownership after consumption; do not reopen on recreation or timeout.

For asynchronous WorkSteps:

1. Register before escape; claim exact step before its owned submission attempt. Publish SUBMITTING before calling external code. Execute no SDK/queue/user function under either coordinator or adapter state lock.
2. First ingress wins atomically. Reject all later ingress before getters, reducers or app effects. Reduce the accepted response outside locks while retaining the parent step. Getter/reducer failure marks that live parent uncertain.
3. If callback arrives before submission returns, stage only the neutral selected outcome/successor stage. **Do not finishStep or launch its successor yet.** Parent still blocks. The SDK-free core must not retain KNTrip/KNRoute/KNPOI/Activity/readiness/permit values. Production typed payload ownership and any delayed continuation require their later placement/lifetime review; this audit does not authorize raw payload retention or a new B-boundary hop.
4. Normal return sets RETURNED_NORMALLY. First-response handler completion sets HANDLER_FINISHED. Only their conjunction, with no uncertainty, can commit one finishStep with stable owned enum children. Obtain exact children, then submit them outside locks. There is no parent-zero-child interval. Do not call arbitrary code after parent release unless its responsibility is already a registered child.
5. Submission throw before or after callback marks the still-live parent uncertain and suppresses staged child dispatch. A callback cannot race this into finishStep because RETURNED_NORMALLY is absent. Subsequent ingress is inert. Missing response or queued handler remains outstanding indefinitely.
6. Serialize local finalization decisions. Coordinator operations do not call back into this adapter; a short local-to-coordinator bookkeeping critical section may make finalization exactly once, with no inverse coordinator-to-local lock path. External submission/reducer/handler stays outside locks. Tests must cover callback/return races, reentrancy and rejected operations, not merely sequential traces.

Factory adapter: commit → recordInvocationStarted → lexical makeTripWithStart; on normal return recordInvocationReturn; on throw markUncertain(call). First callback claims once. It may finishCallback and register children before return because CallRecord is still live; **hold child dispatch until parent normal return** to keep callback-then-throw from launching staged work. On throw, leave parent uncertain; retire only genuinely unclaimed/unsubmitted children. If a reviewed schedule ever permits already-dispatched children, each remains separately tracked and cannot clear parent uncertainty. Parent normal-return recording must be the final obligation of that submission path; any later risky tail must already belong to a child. FinishRoot only after the adapter has relinquished all such tails.

The same hole exists for the ordinary worker's Thread.start submission. Register ORDINARY_WORKER before starting it. If worker code runs before start returns, stage its entry continuation; no commit/factory invocation until start returned normally. Start throw with possible worker escape makes the live worker uncertain. This is a one-shot submission handoff, not a new generic scheduler. Required eventual handoff/executor ownership is to be tested with deterministic fakes; production placement remains later.

For composite handlers (ordinary factory error cleanup; tracked G4 final diagnostics), retaining the original call/step is sufficient: record a second local submission obligation for the queued UI action before posting it, and require UI submission normal return plus actual handler completion before parent finish. If runOnUiThread runs synchronously and then submission throws, the original token is still live to mark uncertain. This avoids adding a stage to D-143 merely for cleanup. A lost queued action never becomes settled by timeout.

## 6. Payload decisions and actual lineage mapping

### makeTrip first accepted response

| Error | Trip | Selected app classification | Coordinator/children |
|---|---|---|---|
| null | non-null | Valid candidate success; still subject to all getter/handler checks | G4 #1 → BASELINE_ROUTE; G4 #2 → FINAL_DIAGNOSTIC; ordinary successful bind → ORDINARY_ROUTE |
| non-null | null | App failure; no success successor | Finish only after required cleanup; ordinary queued cleanup retained under call |
| null | null | Malformed/unsupported, despite current legacy error UI fallback | markUncertain; no successor; permanent block |
| non-null | non-null | Contradictory/unsupported, despite current source error-first branch | markUncertain; no successor; permanent block |

The nullable signature permits representation of all four combinations but does not document their mutual exclusivity. This is a conservative future adapter policy, not a claim that the SDK emits only two forms. A success payload whose required access throws also becomes uncertain. For route/search, select the corresponding conservative policy: error-only is app failure, error plus usable result is contradictory, null/null is unsupported; a readable non-null empty result is a valid no-successor app outcome. Required result decoding failure is uncertain. No heuristic retry creates another factory.

| Current branch | Exact future tracked responsibility and settlement |
|---|---|
| G4 search accepted usable target | G4_AROUND_SEARCH step waits for submission return and reduction, then finishStep with G4_FIRST_FACTORY before submitting factory #1 |
| G4 search error/valid empty/no acceptable target | Finish search empty only after return/handler barrier; malformed/throw/missing blocks |
| G4 #1 success | finishCallback with G4_BASELINE_ROUTE; dispatch only after factory normal return; getters remain protected until reduction finishes |
| G4 #1 error-only | No factory-capable child. Error text is not authority. Finish after its owned handler obligation; no route |
| Baseline route success with selected usable route | Return/handler barrier, then finishStep with G4_SECOND_FACTORY. Its actual commit is independently guarded; close can refuse #2 |
| Baseline route error-only/valid empty | Return/handler barrier then empty children; text never authorizes progress |
| G4 #2 success | finishCallback with G4_FINAL_DIAGNOSTIC before dispatching final route |
| G4 #2 error-only | No third factory; finish after handler completes and normal return; malformed forms uncertain |
| G4_FINAL_DIAGNOSTIC | Track final route submission/first response and queued diagnostic UI through all normal-return/handler barriers. FinishStep(empty) only afterward; throw/unsupported payload uncertain, missing callback or UI remains pending. No factory/A/readiness child |
| Ordinary factory success; bindPendingTrip false | No route child. Finish callback only after the actual bind/invalidation handler finishes; false is stale app outcome, not SDK cancellation |
| Ordinary factory success; bind true | Transfer ORDINARY_ROUTE before route submission; preserve parent return barrier |
| Ordinary factory error-only | Retain CallRecord callback-handler obligation across runOnUiThread cleanup, including failPendingLaunch. FinishCallback(empty) only after UI normal-return/execution barriers. No extra WorkStep stage required |
| Ordinary route response → UI | Transfer ORDINARY_GUIDANCE_EFFECT before posting the UI handler that may clean up or change A. Route submission must first return normally. Error cleanup also gets this responsibility |
| Ordinary route stale at actual UI check | Current source checks inside queued UI, so conservatively register effect token before posting even if it will turn out stale. On false, execute no mutation; finish that effect with no further child after UI submission barrier. No new child on stale determination. Do not infer staleness earlier from an unsafe cross-thread snapshot |
| Ordinary route error / guidance unavailable | Registered effect covers failPendingLaunch, flags and cleanup, not just status text. Finish only after actual handler completion and all submission barriers |
| Ordinary route success | Registered effect covers guidance acquisition, delegates, flags, guideNewDestinations/initWithGuidance and the handler's remaining success/failure cleanup |

G4 final diagnostics are text/getter work in the inspected source, but **tracked** is the single chosen policy: ambiguity here deliberately blocks reservation even without a future factory. No detached-policy proof is used to release it early.

Guidance-effect success can settle the old pending app mutation attempt when the exact UI handler and its submission return, every authoritative tail finishes and no child remains. It does **not** establish observed active A, continuity, readiness or SDK completion. A caught guidance invocation throw does not itself prove non-escape: selected default is uncertain, even if failure UI runs afterward. Only a separately proven local pre-submit failure can resolve as a no-attempt branch. Later guidance-start/route observer events remain subject to exact A/readiness continuity validation; a quiescence reservation never certifies that those SDK events have stopped. No current integration is approved by this distinction.

## 7. Production outcome matrix

“Eligible” means only this obligation no longer blocks; all other roots/steps/calls, close identity and uncertainty still gate reservation. **SDK-idle claim is NO in every row.**

| # | Schedule/outcome | Allowed coordinator operation | Child transfer | App settle? | Uncertain? | Reservation |
|---:|---|---|---|---|---|---|
| 1 | Normal return before response | recordInvocationReturn; WorkStep keeps local returned flag | None yet | No | No | Blocked |
| 2 | Synchronous response before normal return | Claim; call may finishCallback; step stages result | Registered call children held; step transfer waits | Only after normal return and handler | No | Blocked until conjunction |
| 3 | Callback then invocation throws | markUncertain on retained original token | Suppress staged dispatch; only proven unsubmitted child cleanup | No | Yes | Permanently blocked |
| 4 | Invocation throws before callback | markUncertain; never recordInvocationReturn | None | No | Yes | Permanently blocked |
| 5 | Normal return + valid success | finishCallback/finishStep after handler | Required exact child before parent release | Parent yes; lineage may remain | No | Blocked by child/root |
| 6 | Normal return + error-only response | Finish after tracked cleanup | No success child | Yes after cleanup | No | Eligible after root finish |
| 7 | Normal return + null/null | markUncertain | None | No | Yes | Permanently blocked |
| 8 | Error + trip/result | markUncertain | None | No | Yes | Permanently blocked |
| 9 | Duplicate response while pending | Reject before reducer/getter/effect | None | No additional transition | No new uncertainty | Existing obligations decide |
| 10 | Late duplicate after settlement | Exact closed ingress rejects | None | Remains settled | No reopening | Existing state unchanged |
| 11 | Normal return, callback never arrives | No finish | None | No | Pending; may mark unavailable/uncertain | Blocked indefinitely |
| 12 | Accepted handler/getter throws | markUncertain while parent retained | No unaccounted child | No | Yes | Permanently blocked |
| 13 | Child proven never submitted | retireUnsubmitted if unclaimed; owned claimed no-attempt finishStep(empty) | None | Child yes | No | Eligible after other work/root |
| 14 | Child submission ambiguous | markUncertain(child) | Preserve descendants if already registered | No | Yes | Permanently blocked |
| 15 | Parent success then child route throws | Child registered first, markUncertain(child) | Child persists | Parent may settle, lineage no | Yes | Permanently blocked |
| 16 | Child synchronous response then child submit throws | Child local return barrier retains exact step, markUncertain(child) | Stage only, no grandchild dispatch | No | Yes | Permanently blocked |
| 17 | Stale/superseded response | First claim still required; finish after actual stale handler/invalidation and return barrier | None if bind fails; queued route checker already has effect token | Conditional yes | No if well-formed/no throw | Eligible only after cleanup |
| 18 | Process replacement | New process coordinator/tokens; old identity rejected | No replay | Not an old-process completion claim | No cross-process inference | New process starts independently; B unavailable |
| 19 | Activity destroyed/recreated | No automatic finish; old first response may settle via reviewed stale handling | Exact process lineage persists | Not from lifecycle event | Ambiguity stays blocking | Blocked until real resolution |
| 20 | Deadline/timeout | No synthetic finish; may markUncertain/unavailable | No authority | No | Optional sticky uncertainty | Blocked |
| 21 | Root created, initial registration refused on close | finishRoot only with register-before-submit proof | None | Yes | No | Eligible after other roots |
| 22 | Claimed factory step refused commit by close | No SDK invocation; finishStep(empty) | None | Yes | No | Eligible after root |
| 23 | UI executes synchronously then submission throws | Retained composite call/step or effect → markUncertain | No further unregistered tail | No | Yes | Permanently blocked |
| 24 | UI submission returns, action never executes | Keep handler obligation | Registered effect/parent retained | No | Not automatically | Blocked indefinitely |
| 25 | Guidance invocation normally returns, UI handler completes | finishStep(empty) after submission barrier | None | Old app effect yes | No | Eligibility is not observed-A readiness |
| 26 | Guidance invocation throws, escape not excluded | markUncertain(effect), cleanup still bounded | None | No | Yes | Permanently blocked |
| 27 | Ordinary worker executes before Thread.start return | Hold factory-entry continuation under worker submission barrier | No commit before normal return | No yet | Throw → uncertain | Blocked |

## 8. Root completion, identity and forbidden shortcuts

G4_CHAIN finishes only after its selected terminal branch, all factory CallRecords, route/search steps and tracked final diagnostic resolve. ORDINARY_LAUNCH finishes only after worker/entry, factory, route and all cleanup/guidance effects resolve. Exact zero membership cannot substitute for producer proof that no unregistered continuation can still run. An unfinished/uncertain branch prevents finishRoot; missing callbacks cannot be laundered through lifecycle, staleness or deadlines.

Duplicates must be source-inert even if physically delivered after reservation: no payload getter, observer invalidation, child creation, other-token finish, factory entry, A mutation or reopening. This is why a mere Activity Boolean and post-handler duplicate checks are inadequate. First ingress claims exact immutable lineage; tokens from another root/process are never accepted by structural resemblance. New process does not resume old tokens and does not prove old network/server cancellation.

Forbidden: unconditional finishStep/finishRoot in finally; callback-only root retirement; treating Unit or nullable Unit as request acceptance/completion; treating caught invocation failure as safe unsubmitted; first response as SDK exactly-once; reservation as readiness/B gate arm; treating current legacy error-first null handling as official payload semantics.

## 9. Minimum successor evidence; no implementation in this audit

Select option **A**, the smallest independently testable prerequisite. Implement only a dormant SDK-free adapter core around existing coordinator operations and deterministic fake submissions/handlers. No MainActivity/KNApplication/B bridge/gate/readiness wiring, no SDK types or real SDK calls, no coordinator redesign. Narrow owned outcome enums, exact identities, fixed child stages and terminal cleanup are required; arbitrary caller Boolean evidence is insufficient. Production payload lifetime and placement remain later audits, not work bundled into this slice.

Minimum future tests must actually drive the adapter with fake invocations, not directly assert markUncertain:

1. Both response/return orders, real fake throw before callback, real fake synchronous callback then throw, normal return with no callback, handler/getter throw, all four payload forms.
2. Search/route/UI/worker submission barriers, including callback then submit throw; final tracked diagnostic and ordinary error cleanup composite barriers; no transfer before normal return for steps; exact child registration before dispatch.
3. Close before commit, uninitialized root cleanup, proven no-submit vs ambiguous child submit, close between G4 #1 and #2, root retained through ordinary UI cleanup and stale bind invalidation.
4. Concurrent and reentrant duplicate ingress, late callback after reservation, old root/process identities, Activity replacement simulation, missing queued action and timeout. Assert reducer/effect/factory counters remain zero for rejected ingress; verify actual coordinator counts and reservation result.
5. Replace D-143 case18's false constants with a real isolated coordinator close/drain/reservation sequence plus meaningful structural/capability evidence: adapter constructors and returned types accept/expose no readiness issuer, B gate arm, SDK invoker or conversion from reservation; inspect actual dependencies/API shape. Exercise real fake counters through supported adapter paths after reservation, with no false permission short-circuit. A reservation can invalidate itself but cannot invoke or mint external capabilities. Do not add production B wiring just to test its absence.
6. Replace case21's direct uncertainty-only evidence with fake execution/throw/catch routing and assertions that exact original token remains uncertain and tryReserve fails. Cover callback-child transfer followed by invocation throw; stale/duplicate ingress must not clear uncertainty.

Preserve all 367 relevant tests (D-143 focused27 + prior340); determine new focused/total counts from actual future annotations. Source inventory is not individual test execution evidence. Test execution belongs to that future task, not D-145.

## 10. Status and sole next task

D-143 CI retained at exact implementation head `1a9da3722c6c39f1a382aa09a9cda7f993666b7d`: [run 36034852458](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36034852458), job `107752252570`; model **479/0 PASS**, Android unit **PASS**, debug build **PASS**, artifact upload **FAIL — storage quota**, overall **FAILURE**. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** This is preserved evidence, no D-145 test/build/CI execution or new PASS claim. Relevant367, focused27, prior340 unchanged. D-144's weak-case and bounded-coverage qualifications remain.

MASTER/PHASE v1.5; version0.5.21/code50; COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged. G6-ACTIVE **OPEN**; G6-EXEC **OPEN**; planning_dispatch=false; Fuel **OFF**. App-wide once **OPEN / NOT ENFORCED**. Readiness/B permit issuers0/0, real SDK call authorization **NO**. Current S/synthetic S/physical SDK evidence are **not next**. SDK runtime characterization remains NONE for this task; static artifact inspection is not SDK execution.

### NEXT EXACT TASK

**GPT-6 Sol / Medium — implement the dormant SDK-free terminal/async settlement adapter core with deterministic fake tests, NO MainActivity integration**, following §§4–9. Preserve the accepted coordinator and all existing bounded evidence; no runtime wiring, readiness/permit, provider/device/SDK execution. Stop after that bounded implementation/evidence task; it does not authorize three-site integration.

D-145 changes only this audit and current entries in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Earlier next-task entries are historical. Docs commit/remote verification are reported in the final handoff; this file does not invent its own self-referential commit hash.
