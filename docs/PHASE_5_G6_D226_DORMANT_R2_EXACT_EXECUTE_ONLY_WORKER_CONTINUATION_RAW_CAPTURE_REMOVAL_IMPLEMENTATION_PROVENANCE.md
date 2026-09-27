# G6 D226 — dormant original-root custody R2 execute-only worker continuation and raw-capture removal provenance

## Result and pins

**R2 repair PASS bounded.** Verified input remote main `39db8883a1d65daf6f667cd7a5a0b958bb27918a`. Final implementation `b60e902db06e52b558fed8af15b4e5e7ad73aefc` changes exactly dormant MainActivity.kt **+47/−23** and dedicated OriginalRootLaunchCustodyTest.kt **+123/−1**. The one deleted test line is the fake's former `run(command,body)`; existing 45 test method bodies remain unchanged. Seven new tests bring the file to 52. No LegacyTerminalSettlementAdapter, Pco/P/H/O/C/L/V, HostIngress/OriginalAPort, KNApplication, Gradle or product body change.

Read scope: current handoff, D225 residual R2, D215 R2, dormant worker/factory/retire, S ordinaryWorkerCore/committedFactory, dedicated fake/fixture and relevant prior worker tests. No SDK/provider/device or product call was introduced.

## Source boundary and continuation chain

D215's old transport signature `startWorker(command,body)` and `CustodyWorkerCommand.run(body)` are gone. The private driver now receives only `startWorker(command)`; command has only zero-argument `run()`, which delegates to its fixed owner `runWorker(this)`. Command fixes exact owner, initial child and root. No transport method accepts an executable worker body. This removes the trusted transport's ability to choose `X.command.run(Y.body)` or an arbitrary body. Hostile reflection against private fields is outside this contract.

The existing S `ordinaryWorker(root, initial, start, factorySubmit, handler, dispatch, cleanup)` API is unchanged. S supplies its exact continuation to the trusted private `start = { body -> submitWorkerFromStart(body) }`. Owner stores that one S body in private `workerContinuation` under owner lock only if live, exact capsule present, binding valid and slot empty. The helper resolves the current cap/driver as invocation locals, checks `fresh(cap)` and exact cap/driver again, then calls driver.startWorker(worker) without a body. Driver sees only the fixed command.

At command.run, owner lock checks !retired, exact worker identity, child===initial, parent===root, binding and non-null bound continuation. It takes and clears `workerContinuation` as one decision; invokes it only after releasing the lock. Duplicate or never-run command has no second factory authority. If retirement wins first, the continuation is nulled under the same owner lock and delayed command is inert. If run wins first but retirement occurs before S factory submission, submission resolves currentCap at that later invocation and fails closed when retired. This is a bounded command and owner decision, not an atomic lease across S/product cores.

S's existing returned/entered gate remains intact: inline command.run before startWorker returns sets entered, then returned enables one committedFactory; delayed run after start return enters the same one-shot path; no run leaves it unentered. A startWorker throw after retaining a command triggers the existing S uncertain path and owner retirement; retained command cannot later revive worker/factory authority. Inline-then-throw retains S's ambiguity behavior; it is source-supported but not separately stimulated by the seven new tests. No root settlement or C FREE is asserted.

## Raw retention and factory submission

The five callbacks supplied by custody to S—start, factorySubmit, factoryHandler, dispatch and onNoInvocationCleanup—capture only the private owner by source. In particular, old `factorySubmit` references to start() locals `cap` and `driver` are replaced by `{ sink -> submitFactoryFromWorker(sink) }`. `submitWorkerFromStart` and `submitFactoryFromWorker` promote raw cap/driver only on their synchronous invocation stacks. The factory method resolves the current cap/driver, creates the same owner/sink/invocation reply, publishes it only if owner remains live with exact cap/driver, binding and empty reply slot, rechecks cap/driver before makeTrip, and retires/denies on known loss. It never adopts a current Activity/foreign tuple or searches another driver. Existing factoryReducer H guards and route/final code remain unchanged.

A retained command has only owner/initial/root fields and no cap/driver/A/O/W/trip/transport function. The owner has a private S continuation slot until execution/retirement. Retirement sets it null while detaching capsule under owner lock; raw capsule is cleared in the existing finally. A retained command's owner may remain strongly reachable, but its retired owner has no capsule or bound continuation. The S continuation can retain S gate data and SDK-free callbacks; source inspection finds no raw cap/driver capture in custody callbacks. This is bounded source retention analysis, not forced-GC proof or a claim about all JVM synthetic closure layouts.

Owner lock handles only state/reference transfer. It does not execute the continuation or invoke driver/S/Pco/P/H/O/C/L/V, gate, view or parent. There is no new scheduler, queue, Handler, coroutine, thread, timer, retry or global registry. R3 inherited-O guards and drain, R4 attachment code, R5 P/H adoption/debt order are unchanged.

## Deterministic tests and evidence limits

The existing 45 @Test bodies remain in place, with the FakeDriver adapted to command-only transport: it records command, can execute inline, delay, duplicate or retain-then-throw; factorySubmitCount counts actual makeTrip invocations. New tests:

| New test | EXECUTED assertion |
| --- | --- |
| #46 execute-only signature | Private driver startWorker takes exactly command type; command run has zero args; direct command fields contain no Function/raw cap/driver/A/O/W/trip. |
| #47 delayed worker | Before run no reply/route/acceptance; bound continuation present. Later command.run yields one factory submit, normal route/final and acceptance; slot cleared. Existing #1 covers inline full chain. |
| #48 duplicate | Two runs retain original reply, one makeTrip and one worker submission; trip remains assigned. |
| #49 retire-before-run | Retire under exact O clears continuation and capsule. Retained command.run creates no factory/route/final/acceptance. |
| #50 retain-then-throw | Fake retains command and throws; S marks uncertain, owner retires; later run cannot revive raw or factory. |
| #51 two owners | Two delayed commands are distinct; X run affects X factory only while Y remains pending; Y run affects only Y. No body interchange API exists. |
| #52 current driver loss | After command retention, test clears current cap.driver through fixture reflection. Delayed run does not call the old driver; owner retires and clears capsule/continuation. |

#46 field reflection is direct field scope, with callback closure graph established by source. #52 models loss through reflection, not a product flow or malicious-reflection resistance claim. A natural two-worker schedule, general GC collection, all JVM synthetic captures, real Android runtime, inline-after-execute throw and forced in-flight retirement between every check were not established by these new tests. No unsupported broader claim follows. S and Pco are actual cores in the fixture, not canned success results.

## Exact implementation CI and unchanged handoff

[Run 36357338180/job 108727573701](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36357338180/job/108727573701), attempt1, fetched/checked out `b60e902db06e52b558fed8af15b4e5e7ad73aefc`: model **479/479 PASS**; full `:app:testDebugUnitTest` and Kotlin compile **PASS** (1m42s); debug build **PASS** (23s). Artifact upload fails `Artifact storage quota has been hit`; overall workflow FAILURE. Bounded SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS. No quota-only rerun or new device/SDK/provider execution.

R1 last-parent final freshness remains OPEN. R3 bounded guard/debt, R4 attachment and R5 returned-result ownership are preserved; no product caller/driver. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. OriginalPair0, AcceptedLaunchScope0, P.claimAssembly0, HostIngress.compose0, endpoint0, delegate migration0, Slots install/arm0, C.enter0, INIT/NEW0, C FREE/root settlement0.

Only this D226 provenance and minimum prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md complete the docs-only [skip ci] closeout. **Exactly one NEXT EXACT TASK: POST-D226 R2 EXACT EXECUTE-ONLY WORKER CONTINUATION AND RAW-CAPTURE REMOVAL INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
