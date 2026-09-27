# G6 D227 — post-D226 R2 execute-only worker continuation and raw-capture removal independent audit

## Verdict and immutable evidence

**Verdict A. Concrete residual R2 implementation blocker NO, within the bounded private dormant contract.** D226 removes both D215 R2-A (transport-selected command/body composition) and R2-B (durable start-local cap/driver capture). R1 remains a concrete OPEN final-eligibility defect. R3/R4/R5 bounded closures are preserved. This is independent source/test/CI inspection and documentation only; no D227 source/test/Gradle change, test execution, CI rerun, R1 repair or product operation.

Expected remote main was checked first and matched `a81bc53bed3b1e3064dee83cb939fd1ba69cbefa`. D225 input: `39db8883a1d65daf6f667cd7a5a0b958bb27918a`. D226 implementation: `b60e902db06e52b558fed8af15b4e5e7ad73aefc`. Its closeout is the checked input main. Independently fetched [implementation compare](https://github.com/rainbowphone89-cmd/asra-driving-ai/compare/39db8883a1d65daf6f667cd7a5a0b958bb27918a...b60e902db06e52b558fed8af15b4e5e7ad73aefc) contains exactly MainActivity.kt **+47/−23** and OriginalRootLaunchCustodyTest.kt **+123/−1**. Closeout compare contains only four documentation files. The sole deleted test line is the fake's `call(arguments[0], "run", arguments[1])`. Comparing the actual D224 final test at `cd8490fed7663c9b9f74ee9a2f5ab2974ef6d73c` confirms all 45 old test bodies remain byte-identical; seven tests are appended, total **52**. Fake support changes are outside those bodies.

Read order was current handoff, D226 provenance, D225 residual R2, D215 R2/R1, focused MainActivity worker/factory/retire source, S ordinaryWorker/core/committedFactory, all 52 test bodies and fake/fixture. The only extra core read was Pco claimStep/commitLegacyEntry to establish single binding across repeated start calls. No whole historical audit reread. Below M means MainActivity.kt, S means LegacyTerminalSettlementAdapter.kt, T means the dedicated test, all at the verified input (same source as implementation).

## Execute-only boundary and exact continuation

| Facet | Independent finding and classification |
| --- | --- |
| Driver | **SOURCE-PROVEN**, T#46 **EXECUTED** structural assertion: M345–351 declares `startWorker(command: CustodyWorkerCommand)`, exactly one parameter. No body/Function transport parameter. |
| Command | **SOURCE-PROVEN**, T#46 **EXECUTED**: M354–359 has only fixed owner, exact initial child, exact root parent, and zero-argument `run() = owner.runWorker(this)`. No run(body), execute(body), execute(command,body) or startWorker(command,body) alternative remains in this boundary. |
| R2-A substitution | **SOURCE-PROVEN closed bounded**: X.command cannot be paired with Y.body through supported transport. The sole body-taking helper is private owner code called by its S start callback, not a transport method. Driver has named reply/route/final operations, none supplying a worker body. This is not hostile-private-reflection resistance. |
| Exact binding | **SOURCE-PROVEN**: M775 passes the exact S-provided body to submitWorkerFromStart. M739–742 binds only when !retired, capsule present, binding present, slot empty, entirely under owner lock. The slot-empty check alone is not a permanent used flag: S465 first claims the immutable initial step, and Pco74–78 refuses an already-claimed/uncertain/removed step. Thus supported repeated start() cannot rebind after the slot is consumed. No helper is exposed to transport. |
| One-shot | **SOURCE-PROVEN**, T#48 **EXECUTED** outcomes: M729–735 checks live owner, worker===command, child===initial, parent===root, binding, then takes/nulls workerContinuation in one locked decision. A null continuation yields null and no invocation, equivalent to the requested explicit non-null guard. Invocation occurs after lock release. No command-local used flag remains. |
| Revocation | **SOURCE-PROVEN**, T#49/#50 **EXECUTED**: M1031–1053 retires, detaches capsule and nulls continuation in the same owner transition. A live owner with a bound continuation has a capsule by binding admission and the sole detach is retirement; the capsule-null early return does not bypass clearing in a reachable supported live state. Existing detached.clear finally remains outside lock. |
| Continuation graph | **SOURCE-PROVEN bounded**: owner may strongly retain the exact S body until one-shot execution or retirement. It is never a transport-selected arbitrary body. Command→owner is permitted; retired owner loses capsule/continuation. S may retain SDK-free gates/identities and owner callbacks. No GC or synthetic-layout theorem follows. |

## Raw references, callbacks and lock boundaries

M738–750 resolves currentCap and its driver only on submitWorkerFromStart's invocation stack after binding. It checks fresh(cap), currentCap()===cap and cap.driver===driver before driver.startWorker(worker). No new raw field is placed on the command or continuation.

M753–766 resolves cap/driver afresh when S actually submits the factory. It creates the fixed owner/sink/invocation reply; publication under owner lock requires !retired, capsule===cap, cap.driver===driver, binding present and factoryReply empty. After publication, currentCap and exact driver are rechecked before makeTrip. Known absence/mismatch retires and returns. FactoryReducer's original exact reply, original capsule/context and inherited-O H guards remain unchanged. This closes R2-B's old start-local raw edge; it does not create an atomic lease across the final check and external driver invocation.

The five durable custody callbacks in M774–785 were inspected individually:

| Callback | Source capture edge | Classification |
| --- | --- | --- |
| start | body parameter → private owner helper; captures owner only | SOURCE-PROVEN |
| factorySubmit | sink parameter → private owner helper; no start-local cap or driver reference | SOURCE-PROVEN |
| factoryHandler | outcome parameter, static enum and owner.retire | SOURCE-PROVEN |
| dispatch | child parameter → owner.onRouteChild | SOURCE-PROVEN |
| onNoInvocationCleanup | owner.retire only | SOURCE-PROVEN |

None directly captures CustodyRawCapsule, driver, A, O, W or trip from start(). The retained graph is command→owner→S continuation→S gate/callbacks→owner, with raw custody confined to the active owner's revocable capsule. During execution the helpers necessarily have invocation-local raw refs. If run takes a body before retirement, retirement cannot erase that stack local; a later factory submission resolves currentCap and denies known retirement. All possible in-flight interleavings are not proved.

**Lock audit SOURCE-PROVEN for the R2 delta:** bind/publication/take/clear critical sections perform owner-local reference/state operations only. cap.driver is a stored field, not an external operation. body.invoke, fresh/parent, S/Pco, driver.startWorker/makeTrip and retire's gate/P/C/H drain operations occur outside owner lock. No new H entry bypasses existing R3 guards. No new Handler.post, runOnUiThread, coroutine, executor, Thread, timer, retry, global worker/continuation registry or current-Activity/tuple resolver exists in the delta. Test delayed command storage is fake transport support, not production async authority.

## Scheduling and seven new tests

EXECUTED below means inherited D226 offline unit execution, independently checked at its exact implementation CI; D227 ran no tests. SOURCE-PROVEN identifies source deductions beyond exact assertions. OPEN EXECUTED EVIDENCE is not by itself a concrete implementation defect.

| Test / facet | Actual assertions and classification |
| --- | --- |
| #46 signature/fields | **EXECUTED** one driver command parameter, command run zero args, no direct Function/cap/A/O/W/trip/driver fields. **SOURCE-PROVEN** complete supported body-substitution API removal and callback capture graph. Reflection checks direct fields only. |
| #47 delayed worker | **EXECUTED** before run: command retained, worker submits1, factory0, reply/route null, accepted0, continuation non-null. After run: factory1, accepted1, final handler1, two child stages, continuation null. **SOURCE-PROVEN** exact S gate/body identity. |
| #48 duplicate worker | **EXECUTED** second run preserves same reply, factorySubmitCount1, workerSubmitCount1, tripAssigned=true. **SOURCE-PROVEN** no second body/authority from take/null; no separate trip-allocation spy. |
| #49 retire before run | **EXECUTED** retirement under original O clears continuation/capsule; retained command later produces factory0, null reply/route/final, accepted0 and retired=true. **SOURCE-PROVEN** revocation also occurs on ordinary retire. |
| #50 retain then start throw | **EXECUTED** fake stores command then throws before run; uncertainty>0, retired, cap/continuation null; delayed retained run makes factory0/reply null/accepted0. No claim for all ambiguous scheduling or Throwable timing. |
| #51 two owners | **EXECUTED** commands distinct; X run yields X factory1 and Y factory0/reply null with Y continuation still present; Y run yields Y factory1, distinct replies, both slots cleared. **SOURCE-PROVEN** X cannot execute Y body or affect Y downstream state. Y route/accepted unchanged and X counter after Y run are not separately asserted: those precise observations remain **OPEN EXECUTED EVIDENCE**. This is not a concurrent Android two-worker test. |
| #52 current driver loss | **EXECUTED** fixture clears cap.driver using reflection after retention; delayed run uses old driver zero times for factory, leaves reply null, retires and clears cap/continuation, accepted0. **SOURCE-PROVEN** helper reads current driver rather than durable old driver. Reflection models loss, not a real product flow or GC. |

Inline success is **EXECUTED** by #1 and source supported: S returned/entered/consumed gate holds commit until start returns, then committedFactory runs once. Delayed success is #47: returned already true, first body sets entered and consumes the same gate. Never-run remains unentered with factory0 at #47's pre-run observation; indefinite waiting/revocation is **SOURCE-PROVEN**, not a liveness guarantee.

Inline command.run followed by startWorker throw is **SOURCE-PROVEN** and **OPEN EXECUTED EVIDENCE**. Inline body sets entered while returned=false, so no factory commit yet; helper catches, retires and rethrows; S catch sets consumed and marks uncertain without setting returned. Factory remains uncommitted for that schedule. The fake's startThrow occurs before run, and its unrelated inlineThenThrow belongs to final enqueue, so no dedicated worker inline-then-throw test exists. This limitation does not establish Verdict B.

S core is byte-unchanged by the two-file compare. S360–387 still commits exact root/step, marks invocation started, submits outside its gates, handles refusal cleanup and submission uncertainty. No root settlement or C FREE claim is introduced.

## Complete 52-body review and prior-test limits

Every old body was read, not inferred from its name. All 45 old bodies are unchanged; their observations are **EXECUTED** inherited unit evidence. Broader source conclusions/omissions are qualified here.

| Test numbers | Observed scope and necessary qualification |
| --- | --- |
| 1–4 | Normal exact chain accepts once and retires with downstream slots null/C PREPARED disarmed; error reaches handler not body; empty/contradictory route denies; elected factory reply cannot be replaced. |
| 5–7 | Inline final enqueue then throw and factory/route ambiguous submissions retire/uncertain; same W with a new token denies old owner. #5 is not worker inline-then-throw. |
| 8–10 | X final command rerun does not accept Y; Y own arrival accepts. This is not a coherent tuple/body swap. Duplicate arrival accepts only once; #9 has no live successor despite its title. Wrong-thread arrival joins within 2 seconds and denies. |
| 11–14 | Staged route/final dispatch throws, worker start throw/contradictory factory, stale/duplicate route and individual prepared/key/claim/binding/early/trip forgeries deny. No whole coherent tuple attack is executed. |
| 15–18 | View/token/lineage/host loss before arrival denies; already-retired old owner cannot clear a real successor/token; classifier throw retires/uncertain; direct forbidden fields and empty downstream slots checked. #15 is not R1's last-parent seam, #18 is not transitive capture/GC proof. |
| 19–22 | Inherited O retirement publishes PENDING_MONITOR debt, fails gate, retires P/disarms C, accepted0; explicit outside drain once; nested O waits for outer exit; actual successor H/O trip/slot/V token survive stale debt and duplicate drain. H-call0 is source guard evidence rather than an invocation spy. |
| 23–26 | No drain leaves pending H/debt; cleared exact weak A/O blocks without replacement; reflected ACQUIRING state waits/offers exact result idempotently and rejects foreign claim; debt direct fields/zero-arg drain checked. #25 models the old acquisition gap with reflection; its historical comment is not current R5 wiring status. |
| 27–30 | Inherited O before begin, factory prebind and final effect denies; guarded factory debt cannot erase actual successor. Observed state is executed; individual uninstrumented H entries are source-proven. |
| 31–34 | First parent throw aborts attempt, second parent throw retires returned token, weak W/O loss aborts exact pending attempt; consumed attempt denied. #34 is precommit freshness denial, not a direct commit-refusal witness. |
| 35–39 | H loss before/during first or second parent, inherited O attachment denial, stale first-parent cleanup preserving new attempt, stale second-parent cleanup preserving token/record. #35's pre-parent branch has no installed getter counter, so variable reads=0 alone is not a getter spy. |
| 40 | Controlled H-monitor/thread schedule observes BLOCKED, exact abort, denial and later retry success. No blocked-monitor/program-counter witness directly proves the exact commit-refusal branch; branch placement is source inference. |
| 41–42 | Failed returned-P adoption retires/disarms the returned handle from a foreign C realm; assertNotSame(p, owner.prepared), not prepared=null or a same-owner natural race. Successful adoption/retirement checks exact handle state but has no cleanup-count spy. |
| 43–45 | Real returned H claims are reflected back into pre-adoption ACQUIRING state. Retired offer publishes debt then outside drain once; stale debt preserves real successor; live adoption then retire produces one debt/drain. #44 has no separate duplicate-drain assertion. Natural return-to-adoption instruction-pointer races are source-proven, not executed here. |
| 46–52 | Detailed new assertions and qualifications above. No test is evidence that R1 was repaired. |

No new concrete R2 defect schedule was found. **OPEN EXECUTED EVIDENCE:** general GC collection, all JVM synthetic closure layouts, hostile reflection, arbitrary scheduler correctness, general Android two-worker runtime, every in-flight retirement interleaving and dedicated inline-worker-then-throw execution. These are not implicitly promoted to PASS.

## Preserved boundaries and remaining concrete R1

D226's production hunks are limited to the private worker driver/command/continuation/start/factory-submit helper and one retire clear. Product launch/callback/lifecycle/voice/delegate bodies, S/Pco/P/H/O/C/L/V cores, HostIngress/OriginalAPort, Gradle and KNApplication are unchanged. MainActivity's private createDormantOriginalRootCustody has no product caller and OriginalLaunchCustodyDriver has no production implementation. Accepted final still increments only a private diagnostic counter. Test fixture reflection is the caller/transport.

**R3 SOURCE-PROVEN preserved:** inherited-original-O H guards and exact drain remain unchanged; new paths retire through that existing drain. **R4 SOURCE-PROVEN preserved:** attachmentFresh/finish exact attempt/token transaction unchanged. **R5 SOURCE-PROVEN preserved:** immediate returned-P adoption/finally cleanup, returned-H offer before retired return, one-lock live/debt transfer, exact debt/drain ordering unchanged. No new H/P acquisition is introduced.

**R1 CONCRETE DEFECT remains OPEN:** M991–1018 canAcceptFinal checks exact P/key/claim/context and H.effect/checkBoundTrip, then calls fresh(cap) last. In M536–548, raw slot/record/A/O/W checks precede w.parent; after parent only L, V and currentCap are checked. At the last parent getter a permitted reentrant seam can clear the exact O pending launch or mark H inactive (or replace already-checked raw slot/W), return the original canvas, and preserve L/V/cap. The final fresh then succeeds and acceptedCount can increment despite lost H/O/raw eligibility. This is source deduction, not D227 execution or a claimed real-device incident. R2 closure does not close R1. No smaller source-backed prerequisite is found.

## Independently rechecked inherited CI

[Run 36357338180 / job 108727573701](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36357338180/job/108727573701), attempt **1**, completed with overall **FAILURE**. Run head and checkout log both identify `b60e902db06e52b558fed8af15b4e5e7ad73aefc`.

- Model interpreter contracts: **479 tests / 479 pass / 0 fail**.
- Android full unit contracts: `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, **BUILD SUCCESSFUL in 1m 42s**.
- Debug build: `:app:assembleDebug`, **BUILD SUCCESSFUL in 23s**.
- Upload debug APK: **FAIL**, exact reason `Artifact storage quota has been hit`.
- Post-job Gradle success is not a substitute for the earlier unit/build results.

These are inherited D226 results, not new D227 execution. No quota rerun occurred. The log establishes full unit task success; it does not enumerate 52 separate per-method result records. Test classification combines the inspected bodies with that exact-head full-suite execution.

## Documentation closeout and exactly one next task

D227 changes only this independent audit and minimal additive authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical content is preserved. Publication uses docs-only `[skip ci]`; documentation SHA and reverified remote main are reported after publication.

Product state unchanged: Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0/real driver0, OriginalPair0, AcceptedLaunchScope0, P.claimAssembly0, HostIngress.compose0, endpoint0, delegate migration0, Slots install/arm0, C.enter0, INIT/NEW0, C FREE/root settlement0. No SDK/provider/device execution or physical product/lifecycle/callback/voice integration is authorized.

**Exactly one NEXT EXACT TASK: DORMANT ORIGINAL-ROOT LAUNCH CUSTODY / R1 FINAL POST-PARENT EXACT FRESHNESS REVALIDATION + DETERMINISTIC TESTS ONLY.** Selected, not started. No R3/R4/R5 redesign or product wiring. **STOP.**
