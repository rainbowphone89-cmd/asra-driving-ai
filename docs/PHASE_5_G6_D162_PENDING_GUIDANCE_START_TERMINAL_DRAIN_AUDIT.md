# D-162 — Pending guidance-start exact terminal / drain boundary audit

Date: 2026-09-25. Model assignment: GPT-6 Astra / Medium. STATIC EVIDENCE / DOCUMENTATION ONLY.

## Verdict and scope

**B — NO EXACT TERMINAL / DRAIN BOUNDARY ESTABLISHED.** [B/D/E] No reviewed acknowledgment proves that one escaped INIT or NEW_DESTINATION attempt and its descendants can no longer mutate shared guidance, replace a trip, touch its old view, retry, or deliver a stale start event. This is a concrete production-integration blocker, not a new adapter/host-guard defect. No implementation or runtime characterization is authorized.

**The missing fact is an exact attempt-correlated completion/cancellation fence covering the route request, all route deliveries, the guidance actor, main deliveries, and error-dialog descendants, with no further old-attempt submission possible afterward.** [B/E] The public APIs expose neither that fence nor an immutable end-to-end attempt identity. A start observation proves success only if attribution is independently established; it does not prove drain.

Remote main was directly checked before any file modification and equaled `0c56ef8684e315c34be519ed3c6bbeaefffec196`. This SHA is the source baseline, not a claim about the later documentation commit. The mandatory plan/handoff/D161/D160/D155/D156/D154/source read order was followed. Established broad delegate findings were inputs, not reopened audit questions.

Evidence labels throughout:

- **A** — source at the guarded repository SHA.
- **B** — exact pinned artifact/class-file evidence; offsets below are JVM bytecode offsets within the named method, not source lines.
- **C** — official documented contract; current documentation is not proof of a version-specific implementation guarantee.
- **D** — conservative inference or proposed ASRA accounting policy; not deployed enforcement.
- **E** — UNKNOWN / not established.

No tests, build, CI rerun, SDK class loading/invocation, app/provider/device/APK execution, key use, wiring, or source/test modification occurred. `javap` parsed class files; secondary decompiled text was navigation only.

## Artifact and evidence anchors

The retained exact D155/D161 artifact was reused; it was not substituted or redownloaded. Fresh SHA256 and ZIP integrity checks matched:

| Artifact | Bytes | SHA256 | ZIP integrity |
|---|---:|---|---|
| `knsdk_ui:1.12.8-hotfix02` AAR | 31,732,161 | `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f` | PASS |
| Its `classes.jar` | 4,672,451 | `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` | PASS |

[B] Reproducible inspection: `java -m jdk.jdeps/com.sun.tools.javap.Main -classpath classes.jar -p -c -s <class>`; `-v` resolves `KNNaviView` invokedynamic/bootstrap listener targets. Package names below are relative to `com.kakaomobility.knsdk` unless stated otherwise.

| Anchor | Exact inspected code / purpose |
|---|---|
| A1 | `MainActivity.kt`, `startGuidanceWithGoalPoi` and started/error/routes forwarding, approximately 3126 onward: ordinary INIT/NEW_DESTINATION entry and existing app-local observation |
| A2 | `action/ActiveGuidanceSnapshot.kt`, callback bridge near 2431–2504: association is app observation, not a vendor drain receipt |
| A3 | `action/LegacyTerminalSettlementAdapter.kt` and `action/AppWideFactoryAdmission.kt`: live AsyncStep and root settlement/TerminalTail accounting remain available; no active SDK drain primitive |
| B1 | `ui.view.KNNaviView.initWithGuidance`, `guideNewDestinations`; `n2.e` |
| B2 | `trip.kntrip.KNTrip.routeWithPriority`, private request/cache helpers, `KNTrip$c/$d/$e/$f/$g`; `c2.a` response decoder |
| B3 | `l.b`, `l.a`, `l.a$b` (KNLockThreadPool); `z.r0`, `z.r0$a`, `y.a$a`, `y.a$a$c` |
| B4 | `o.b`, `common.network.http.KNAbsRetrofitClient`, `common.network.http.a/$a/$a$a`, `o.a`, `p.a` |
| B5 | `guidance.knguidance.KNDriveGuidance`, `$r`, `$r$a`, `guidance.knguidance.g` and its two main-Runnable helpers |
| B6 | `KNNaviView.a(KNError,KNTrip)` (handleError), bootstrap targets 5–23, helpers `a/b/d` and click targets; `m2.h$a`, `m2.d`, `m2.e` |
| B7 | `KNDriveGuidance$s/$a/$j`, `KNNaviView.guideCancel`/`$g`, `onDetachedFromWindow`, `KNBaseSDK.KNSDKRelease` |

## Route request: both attempts use the same asynchronous front end

[B:B2/B3] Public `KNTrip.routeWithPriority(priority,avoid,Function2)` captures the trip, priority, avoid flags, drive data and completion in a Runnable, submits to static pool `L` at offset 77 and returns at 80. The key is `String.valueOf(avoid)` at 53–57, not a unique request identity. No handle is returned. The pool has up to four keyed lanes. Its worker runs a Runnable, waits on a semaphore, removes the work/key and advances. Releasing a key unlocks a lane; it neither cancels the request nor joins callback delivery.

[B:B2] The cache-hit worker finds the priority/avoid cache entry, releases the pool key at 540, then posts a main Handler Runnable at 564. The cache-miss branch creates `KNTrip$c(completion,key)` and calls the internal route overload at 592. That overload may report a no-position error, prepare request JSON/configuration, or first reverse-geocode the origin. `KNTrip$g` retains the request bundle and completion; reverse-geocode error/null name falls back to a current-position label and still submits route work (nonpooled branch through `access$reqRouteWithJsonDic` at 445). Reverse-geocode completion is not a route drain receipt.

[B:B2/B4] Route submission to `api/v8/route-plan` captures trip, completion, priority, avoid, position and link index in `c2.a`. The request helper calls `KNAbsRetrofitClient.a(client)` at 37 and discards the Job-shaped result at 40. The concrete HTTP client creates/starts a lazy coroutine and returns **null** at 114–115. A Retrofit `Call` is stored internally (`client.h`, offset 616 of `a$a$a`); enqueue occurs at 696. The network suspension map is keyed by URL, not an immutable ASRA attempt/transId. No exact Call, cancellation receipt, future, actor sequence number or join is exposed to the `routeWithPriority` caller.

[B:B4] Retrofit callback `o.a` has retry paths. `onFailure` returns without forwarding when `Call.isCanceled`; otherwise it can resubmit while its retry counter is below three, or forward an error. `onResponse` also has resubmission/error handling. Its IOException catch covers the upper callback invocation at 672 and can invoke the upper callback again with C020 at 723 if that invocation throws IOException. This is a structural re-entry possibility at the network callback layer, **not evidence that normal public route callbacks actually duplicate**: the public completion is posted to main, so an app exception there is not caught by this earlier network frame. No global consumed/once guard establishes exact-once cardinality.

[B:B2] `c2.a` sets route-request validity, forwards explicit error, and on successful decoding updates mutable trip transaction/configuration/route state. A null byte/JSON result reaches return 1783 without completion. Valid parsed routes forward at 1505; missing route data produces an error at 1527; non-success server code forwards an error at 1777. Each normal decoder invocation takes mutually exclusive completion branches, but that is not a whole-request exactly-once or eventual-delivery proof. Exceptions have no universal terminal finalizer here.

[B:B2] `KNTrip$c.a` releases the pool key at 20, creates a main Handler, and posts `(completion,error,routes)` at 45; its post result is ignored. The delivery helper invokes completion at 7. There is no consumed flag. Thus **n2.e and r$a run through main delivery**, after network/pool work, not directly on the request worker. Request-pool release may precede main delivery by an unbounded interval.

| Route outcome | Exact consequence | Terminal/drain conclusion |
|---|---|---|
| SUCCESS | Cache or decoder → main completion; n2.e starts another actor/route chain; r$a posts g | NO [B/D] |
| ERROR | Main completion → n2.e handleError or r$a/g generic error delivery; dialogs may submit descendants | NO [B/D] |
| EMPTY/NULL routes, no error | n2.e ignores routes and still calls startWithTrip; inner g exits silently for null/empty routes | No terminal receipt [B/E] |
| Null response/decoded body | c2.a can return without upper completion | Outstanding without evidence [B/D] |
| THROW | Synchronous/worker/decoder/delivery can fail; no global submission rollback/terminal finally | Post-escape uncertainty; no failure settlement [B/D] |
| NO CALLBACK | Missing network/geocode completion, canceled internal call, ignored failed post or silent branch can omit app evidence | Remains outstanding; no invented timeout [B/D/E] |
| DUPLICATE | Local wrappers lack consumed guards; network callback catch can re-enter upper layer; normal whole-route duplication not demonstrated | Whole-route cardinality UNKNOWN, do not assume exactly-once [B/E] |

## NEW_DESTINATION: outer request, old view, inner start

[B:B1] `guideNewDestinations` stores options on the view, constructs `n2.e(view,trip)` at 45–53, invokes `trip.routeWithPriority` at 60 and returns at 63. The exact asynchronous escape is the public route pool submission at B2 offset 77, reached through that call. The callback strongly retains old view and old trip.

[B:B1] `n2.e.a(error,routes)` has two paths. Error calls old `view.handleError(error,trip)` at 23. No-error writes old view trip at 39, gets its guidance at 45, reads **current mutable view options** at 57/64, calls `startWithTrip(oldTrip,...)` at 69 and calls `setViewState(DriveNormal)` at 78, before return 84. Offset 78 is the last direct mutation call in that normal success invocation; it is not the last descendant mutation. The inner r/r$a/g/main chain remains. Error return leaves dialog/listener descendants. There is no dead-Activity, attempt-generation or consumed check in n2.e.

[D] Outer route completion could only close a separately owned front half after its callback body, all duplicate/queued delivery possibilities and every error/retry descendant were independently closed, with inner start explicitly transferred to an owner. None of these completion receipts is exposed by this view API. Merely receiving routes, or returning from n2.e, cannot close the whole NEW_DESTINATION attempt.

## handleError retry tree and listener lifetime

[B:B6] The following exhausts the handleError listener bootstrap groups 5–23. All dialogs are made noncancelable by handleError. `view.a()` selects safety behavior by queuing cancelRoute and mutating signs/view state. `view.b()` submits `reRouteWithPriority` from mutable view options. `view.d()` rolls back via edits using the **current shared guidance trip** and changes view bookkeeping. These helpers have no original-attempt or host-liveness guard.

| Error group / bootstrap ids | Captures | Later action |
|---|---|---|
| 20017/20018/20019; 5,6 | Safety: view. Other: view,error,trip | Safety helper; water-protection option changes. For 20018, captured trip config + new n2.e + routeWithPriority; otherwise current guidance trip config + view reroute |
| 20014/20015/20016; 7,8 | View; view,error,trip | Safety helper; truck configuration changes. For 20015, captured trip config + new n2.e + routeWithPriority; otherwise current trip config + view reroute |
| 20011/20012/20013; 9,10 | View | Safety helper; saves/changes avoid flags including RoadEvent, then view reroute |
| 20010; 11 | No view/trip captured by this listener | Dialog dismiss only; local branch has no explicit retry |
| 20020/20021/20022; 12,13 | View; view,error,trip | Safety helper; freight configuration changes. For 20021, captured trip config + new n2.e + routeWithPriority; otherwise current trip config + view reroute |
| 20414/20415; 14,15 | View | Safety helper; restore priority/avoid and via rollback or reroute |
| 20413; 16,17 | View | Safety helper; restore priority/avoid and via rollback or reroute |
| 20410/20411/20412; 18 | View | Safety helper |
| 50001/20417/20418; 19,20 | View | Guide-ended UI path or guidance.reRoute |
| Default; 21 | View | Restore options, via rollback, dismiss |
| C020/20416; 22,23 | View | Safety helper or guidance.reRoute |

[B] Direct retries for 20018/20015/20021 do not need to call `guideNewDestinations` by name: they reconstruct its old-trip `routeWithPriority → n2.e → startWithTrip` path. Other reroutes/via rollbacks can operate on the shared current trip, including a newer trip if reuse were allowed. INIT generic error delivery can also reach this tree through current MainActivity forwarding and `KNNaviView.guidanceRouteUnchangedWithError` → handleError at 26 [A/B].

[B:B6] Builder `m2.h$a` creates `m2.d(Activity)` and stores button listeners in `m2.e` strong fields. The dialog button helper calls **Dialog.dismiss at 14, then listener.onClick at 55**. Dismiss is therefore explicitly before possible retry. There is no consumed latch or listener-null operation in that helper; the dialog factory uses a null OnCancelListener and exposes no ASRA completion receipt. handleError discards its returned dialog after configuration.

[B/E] Each button-handler invocation calls its selected listener at most once locally. The wrapper does not prove one invocation over the attempt lifetime. Static retention proves an old view/trip can remain reachable while a dialog/listener is retained; **indefinite retention, actual post-destruction delivery and GC timing are UNKNOWN**, not asserted. `onDetachedFromWindow` removes component delegates/listeners and clears several fields, but does not cancel n2.e, dispose these retry listeners, or publish an attempt drain fence. Detached/destroyed view methods are not thereby made inert.

[D/E] Error receipt, error-handler return, dismiss, safety selection and a single listener return each fail as global drain evidence. The dismiss-only 20010 branch has no retry in that listener, but the app has neither an exact branch-completion receipt nor proof that all other route deliveries/work are absent. A later click must remain an old-attempt descendant for ownership accounting until an explicit independent admission/transfer and old-listener inertness are proven. Calling it a new user attempt does not remove its old capabilities. No such policy or implementation is introduced here.

## INIT: exact r/r$a/g and main delivery

[B:B1/B5] Audit is the INIT **start** branch, not restore/safety display branches. `initWithGuidance` stores guidance/trip/options and calls `startWithTrip` at 250, then continues synchronous view setup until return 365. `KNDriveGuidance.startWithTrip` creates r and submits via `z.r0.a` at 18, returning at 21. This submission is the exact INIT asynchronous escape.

[B:B3] `z.r0.a` launches on the dispatcher obtained through `y.a$a`; `y.a$a$c` constructs a single-thread executor dispatcher. The launch Job is popped at 46. This serializes the submitted non-suspending guidance task bodies; it does **not** serialize the entire route/network/main operation into one joined unit. Stop, cancel and dealloc submit their own tasks to the same mechanism. Caller receives no sequence/fence/Job.

[B:B5] r captures trip,guidance,priority,avoid. Its initial nonnull current/captured trip equality uses `Intrinsics.areEqual`; equal trip exits at 466 without a new started notification. The ordinary new-trip path resets guidance state/settings, clears previous route/trip (setTrip(null) at 196), then sets new trip at 259, links guidance at 277, sets OnRouteGuide at 286, clears route-request state at 293 and calls routeWithPriority at 340 with r$a. After submission it still performs GPS/logging setup through 444 before return466. The limited stopAllSound catch is not an operation-wide finally or rollback. Null-trip safety/certification work is a different branch, not evidence of nonnull attempt completion.

[B] Route completion does not resume a suspended r: r already submitted it and may be completing its own tail. r$a captures guidance/trip, receives error/routes and constructs g; it submits g at 30 and returns33. It has no consumed flag or immutable operation id. Repeated callback invocation would enqueue repeated g instances; ordinary exact-once callback delivery is not proved.

[B] g captures guidance,trip,error,routes. At offsets4–24 it tests current trip nonnull and `Intrinsics.areEqual(current,captured)`. This is Kotlin equality, not a request-generation/nonce check. Mismatch silently returns413; it is not an app-observable stale/drained acknowledgment. Error captures the current state delegate and posts main error Runnable at76, then returns without undoing r's trip/state mutation. Null/empty routes silently return413. No terminal failure notification is synthesized for these silent cases.

[B] Success installs route container177, timers186/192, logs, requests GPS258, captures state delegate265, routes280 and multiRouteInfo288, and posts main Runnable317. **After this post**, g may prepare/enqueue start voice work at321–410 before returning413. Its posted success helper invokes `guidanceGuideStarted(guidance)` at21, then `guidanceDidUpdateRoutes(guidance,capturedRoutes,multi)` at29, returning34. Thus g return leaves main work; started delivery/return leaves the routes callback in that same Runnable. Main delivery may also occur before the actor finishes its post-notification tail.

[A/B/D] Correctly attributed START_OBSERVED can prove “this attempt started”: **YES, conditionally**. The raw callback is not exact attribution. It cannot prove “no more pending-start/view mutation”: **NO**. Even excluding all ordinary ongoing GPS/timer/voice callbacks from pending accounting, the same startup Runnable's routes tail remains and the actor has no exposed completion fence. Full Runnable return is not an app-provided receipt and would still not close request cardinality/retry/actor descendants. No new success-to-drain equivalence is established.

[B/D] Counterexample: A's g passes trip check → captures A delegate and posts → B changes shared trip → A's Runnable delivers started with the same mutable guidance object. This exact g path uses a **captured delegate**, not delivery-time lookup. Its Runnable signature contains delegate,guidance,routes,multi; **no captured trip or immutable attempt id** is passed to started. A callback receiver reading guidance.trip at delivery can observe B. D161's mixed-dispatch result for other callbacks remains an input, not needed to invent current-slot behavior for this Runnable.

## Queue and ownership-edge table

All “no” handle/join entries refer to an exact public caller-owned receipt for the whole attempt, not the absence of every internal object. [B/D]

| Submitting object → executor/edge | Captures | Caller handle? | Exact cancel+ack? | Join/drain observable? | Next mutation/work |
|---|---|---|---|---|---|
| Caller main → initWithGuidance/startWithTrip → guidance dispatcher | r: guidance,trip,options | No; Unit | No | No | r replaces shared trip/state |
| Caller main → guideNewDestinations → KNLockThreadPool | trip,options,driveData,n2.e(view,trip) | No; Unit | No | No | Cache/request processing |
| r on guidance dispatcher → KNLockThreadPool | trip,options,r$a(guidance,trip) | No | No | No | Inner route request |
| Pool worker → optional reverse geocoder → HTTP coroutine/Retrofit | Request JSON/location refs,trip,completion | No | No | No | Build/decode route, mutate trip |
| HTTP client → Retrofit callback executor | client, internal Call, upper decoder | Internal Call only | No app receipt; canceled failure may be silent | No | Retry or c2.a completion |
| Cache worker / KNTrip$c → main Handler | completion,error,routes | No; post result discarded | No | No | n2.e or r$a |
| Main n2.e → guidance dispatcher | old trip/view-derived guidance/options in new r | No | No | No | New start chain; old view DriveNormal |
| Main r$a → guidance dispatcher | g(guidance,trip,error,routes) | No; Job discarded | No | No | Trip comparison, route state, next posts |
| g → main Handler | Captured delegate,guidance,error OR routes/multi | No | No | No | Error or started then routes callbacks |
| g post tail → voice work | guidance, start voice payload | No whole-attempt handle | No | No | Startup voice preparation/dispatch |
| Main error handling → dialog/UI event loop | Activity/view; sometimes error/trip | Not exposed to ASRA by API | No inertness receipt | No | Retry, reroute, safety or via rollback |
| Dialog click → dismiss → old listener | Captured view/trip and dialog | No attempt handle | No | No | Can submit route/n2.e AFTER dismiss |
| Caller → stop/cancel/dealloc → guidance dispatcher | shared guidance | No; Unit | No | No | Cleanup task, independent external work survives |

## Required INIT state table

“Possible” means a reachable or unexcluded descendant can mutate, not that every branch will. “Unknown” means no exact proof; “local only” is not SDK drain. Terminal-success column asks whether pending accounting can close, not merely whether success has been observed. [D]

| Point | Shared guidance mutable afterward? | Old view mutable afterward? | Additional queue/task remains? | Terminal success? | Terminal failure? | Drain? | Evidence |
|---|---|---|---|---|---|---|---|
| 1 Before startWithTrip entry | Not from this unsubmitted start | Synchronous INIT setup possible | None from this start yet | No | Only proven pre-escape rejection | Local no-submission only | A/B/D |
| 2 startWithTrip normal return | Possible, r | Possible, callbacks | r | No | No | No | B |
| 3 r actor begins | Yes, trip/state setters ahead | Possible | Route/main descendants ahead | No | No | No | B |
| 4 routeWithPriority submitted | Possible | Possible | Pool/network/main; r tail | No | No | No | B |
| 5 Route success callback | Possible, g | Possible | r$a submits g | No | No | No | B |
| 6 Route error callback | Mutated trip/state remain; retry possible | Possible | g/error main/dialog | No | No | No | A/B |
| 7 g actor begins | Possible on matching trip | Possible | Main delivery ahead | No | No | No | B |
| 8 Current-trip mismatch | This g does no more; others unknown | Other deliveries unknown | No receipt proving all absent | No | No | No established fence | B/E |
| 9 g posts started | Actor tail possible | Yes via delivery/routes | Main Runnable + possible voice tail | No | No | No | B |
| 10 Started delivered | Actor tail/active ownership possible | Routes callback still ahead | Same Runnable tail | No; success observation conditional | No | No | A/B/D |
| 11 Exact ASRA attempt accepts callback | Pending descendants not proved gone | Routes/other descendants possible | No complete closure proof | No; exact start success only | No | No | D/E |
| 12 Missing/empty route | Prior state remains; future work unknown | Unknown | May be missing receipt or silent g exit | No | No | No | B/E |
| 13 Stop/cancel interleaving | Earlier/later submissions possible | Queued callbacks possible | Actor + independent route/main | No | No | No | B/D |

## Required NEW_DESTINATION state table

| Point | Shared guidance mutable afterward? | Old view mutable afterward? | Additional queue/task remains? | Terminal success? | Terminal failure? | Drain? | Evidence |
|---|---|---|---|---|---|---|---|
| 1 Before routeWithPriority entry | Not yet from this request | Options already stored | None from request yet | No | Only proven pre-escape rejection | Local no-submission only | B/D |
| 2 Route submission return | Later n2.e/start possible | Yes | Pool/network/main | No | No | No | B |
| 3 Success callback begins n2.e | Start ahead | Yes | Inner start ahead | No | No | No | B |
| 4 n2.e writes old view trip | Start ahead | DriveNormal ahead | Inner start ahead | No | No | No | B |
| 5 n2.e invokes startWithTrip | r pending/running | DriveNormal ahead | Inner r/route/g | No | No | No | B |
| 6 n2.e returns | Inner descendants possible | Success callbacks or error listeners possible | Inner chain or dialog | No | No | No | B |
| 7 Inner r actor | Trip/state mutation | Later callbacks | Inner route/main | No | No | No | B |
| 8 Inner route callback | g ahead | Later callbacks | g/main | No | No | No | B |
| 9 Inner g actor | Route setup/tail | Main callbacks | Main post/tail | No | No | No | B |
| 10 Started posted | Actor tail possible | Main delivery ahead | Runnable/tail | No | No | No | B |
| 11 Started delivered | Pending closure unproved | Routes tail ahead | Same Runnable/other descendants | No; exact success conditional | No | No | B/D |
| 12 Outer route error | Retry may start/reroute | handleError/listeners | Dialog/UI work | No | No | No | B |
| 13 handleError dialog/listener | Retry possible | Listener mutations possible | Retained click path | No | No | No | B |
| 14 Retry clicked | Route/start/reroute possible | Yes | New descendants | No | No | No | B |
| 15 Dismissed/no retry if locally known | Whole-attempt absence unknown | Dismiss precedes chosen listener | Retry can follow dismiss; pure-dismiss branch lacks global receipt | No | No | No | B/E |
| 16 Stop/cancel interleaving | Late n2.e can enqueue r | Late n2.e can mutate | Independent route/main after cleanup | No | No | No | B/D |

## Candidate acknowledgment counterexamples

“NO” means cannot prove the requested global property, not a claim that every execution always has more work. [D]

| Candidate acknowledgment | Proves no more old pending-start mutation? | Why / valid remaining schedule |
|---|---|---|
| guideNewDestinations normal return | NO | Pool/network → main n2.e → start remains [B] |
| initWithGuidance normal return | NO | Submitted r → route → g → main remains [B] |
| Route completion | NO | Callback body/inner start or error dialog remains; delivery cardinality not established [B/E] |
| n2.e return | NO | Success already submitted r; error installed retry listeners [B] |
| startWithTrip return | NO | r submitted, not joined [B] |
| r completion | NO | Route callback/main r$a can later submit g [B] |
| g completion | NO | Captured main Runnable can still run [B] |
| Started post | NO | Delivery and g tail still pending [B] |
| guidanceGuideStarted delivery | NO | Same Runnable invokes routes afterward; g tail can overlap [B] |
| Route error delivery | NO | Handler/UI forwarding can retain retry; trip/state not reverted by g [A/B] |
| guidance.stop return | NO | Stop task not joined; independent old n2.e can enqueue a later start [B/D] |
| cancelRoute return | NO | Cancel task does not fence later outer route completion [B/D] |
| guideCancel return | NO | Queues cancelRoute and local view work; old n2.e survives [B/D] |
| KNSDKRelease return | NO | Asynchronous stop/dealloc and discarded cleanup Jobs; no all-queue fence [B] |
| guidanceGuideEnded | NO | Generic active-guidance event, no exact pending-request identity or closure of independent route/dialog work [B/C/D] |

[B/D] Central cancellation schedule: outer NEW_DESTINATION route pending → stop/cancel API returns → even its actor task can finish → public route wrapper later posts/delivers old n2.e on main → n2.e enqueues new r on the same guidance dispatcher → r can replace shared trip again. Serial actor ordering cannot fence an external producer that submits afterward. No actor fence is available to the app. For INIT, a g already past its trip check can leave a main event even if stop later clears the trip; a silent mismatch of a different g supplies no terminal receipt.

[B:B7] stop submits `$s` at8/returns11; cancelRoute submits `$a` at8/returns11; dealloc submits `$j` at8/returns11. `KNBaseSDK.KNSDKRelease` calls stop91 and dealloc126, clears SDK resource references, and launches GPS cleanup Jobs at328/362/396/430 with results discarded. It does not synchronously join the route pool, network callback executor, guidance dispatcher, main queue and dialog event tree. Global resource clearing can make later work fail; it does not establish that work is inert or drained. No SDK reinit survival is inferred.

[D] Process death ends that process's in-memory work, but is not a same-process app-observable terminal acknowledgment. No restart workaround is selected.

## Callback cardinality and request identity

| Callback source | Classification | Bound actually supported |
|---|---|---|
| Public routeWithPriority, INIT inner | UNKNOWN whole-request cardinality | Cache normal pass posts once; one normal decoder branch forwards at most once; no eventual/exact-once guard across request/retry/delivery [B/E] |
| Public routeWithPriority, NEW outer and inner | UNKNOWN whole-request cardinality | Same implementation; two separately submitted stages, plus possible dialog requests [B/E] |
| n2.e | At-most-one path per invocation; attempt cardinality UNKNOWN | No consumed state; another invocation repeats old-view/start or error effects [B] |
| r$a | One g submission per normal invocation; attempt cardinality UNKNOWN | No once guard [B] |
| g | At most one error OR success main post per invocation; attempt cardinality UNKNOWN | Silent exits possible; another g is not rejected by a request nonce [B] |
| Started delegate | At most one call per normally delivered g success Runnable; overall UNKNOWN | No attempt id; routes follows; post/delivery/receiver throw can omit later work [B/E] |
| Route error delegate | At most one call per normally delivered g error Runnable; overall UNKNOWN | Generic event; may enter retry UI [A/B/C] |
| Dialog listener | At most once per selected button-handler invocation; lifetime cardinality UNKNOWN | No consumed latch, no exact inertness receipt; indefinite retention not proved [B/E] |

[B/E] Immutable vendor request identity available end-to-end: **NO**. r, r$a and g hold trip/guidance references; n2.e holds view/trip. Trip identity can anchor local bookkeeping, but the same trip can be reused and mutated. `transId` lives on the mutable trip, is used in request JSON and updated from the response (`c2.a` offset165); it is absent from the started callback. The pool key is avoid-options text and network suspension key is URL. None labels the vendor started callback with the exact start invocation.

[D/E] Exclusive unresolved ASRA attempt alone sufficient for attribution: **NO**. It narrows ambiguity only with the additional proof of a clean interval: no older pending/active producer, retry, queued event, or unmediated caller can contribute a matching event. ASRA tokens can name captured app objects but cannot add missing provenance to an SDK event. Since prior drain is unproved, exclusivity after reuse cannot establish that clean interval. Even granted exact attribution, exclusivity sufficient for drain: **NO**. An unresolved/failed interval may remain poisoned process-wide under the proposed fail-closed design; this is not currently enforced.

## Official contract check

Public Kakao references were checked on 2026-09-25 for this narrow question; domain-restricted searches did not produce an additional cancellation/cardinality guarantee. Only official references are relied on:

| Official reference | Documented meaning [C] | Missing guarantee [E] |
|---|---|---|
| [KNTrip](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html), routeWithPriority | Asynchronous route delivery; Unit return with completion parameter | No exactly-once/eventual callback, caller request cancel handle, or completion-of-all-descendants contract |
| [KNGuidance](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNGuidance.html), startWithTrip/stop | Start guidance; stop guidance/voice, without switching to safety mode | No joined start/stop drain or pending route cancellation acknowledgment |
| [KNDriveGuidance](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNDriveGuidance.html), cancelRoute/reRoute | Cancel route/safety-mode behavior and rerouting APIs | No old-request or main/dialog drain guarantee |
| [KNNaviView](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNNaviView.html), guideNewDestinations/guideCancel | Destination change and guidance cancellation UI APIs | No exact retry-listener lifetime, terminal receipt or drain callback |
| [GuideStateDelegate](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_GuideStateDelegate.html) | Started/ended lifecycle notifications; route error describes continued guidance and manual reroute semantics | No per-start identity, exactly-once or release-fence meaning |
| [KNSDK](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html), KNSDKRelease | SDK release API | No synchronous join of all pending start producers/deliveries |

[C/E] These checked pages are silent on the precise all-descendant drain contract required here. Their ordinary start/end/cancel descriptions must not be promoted to that stronger contract. B/D findings are not C guarantees; absence from these pages is not a claim that no private vendor specification could exist.

## App accounting: preserve uncertainty and separate active ownership

[A/D] `ORDINARY_GUIDANCE_EFFECT` AsyncStep can remain live. Immediate local failure is supportable only with proof that this obligation never escaped: guard rejection before SDK entry; required object missing before invocation; exception proven before any SDK submission; or rejected app-main submission before execution with no SDK work already started. If an earlier outer request escaped, those facts about a later inner call do not drain that outer request. Ambiguous throw after possible partial submission remains uncertainty/no response.

| Proposed reducer outcome | Required evidence | D162 availability |
|---|---|---|
| SUCCESS | Exact attempt safely transfers pending-start ownership to active ownership, with no unowned pending descendant | NOT established; exact start observation alone insufficient [D/E] |
| ERROR_ONLY | Exact failure with no escaped work, or separately proved terminal failure/drain | Pre-escape local cases only; no post-escape generic-error rule [D/E] |
| STALE | Host gone AND old attempt independently drained | Host loss alone insufficient; post-escape drain unproved [D/E] |
| No response / uncertainty | Missing, ambiguous, silent, stale-unattributed or partially submitted result | Required pending behavior [A/D] |

[D/E] Exact pending→active ownership transition: **NOT established**. Active guidance's continuing GPS/route/safety/voice callbacks are a separate obligation; their existence alone is not the reason for rejecting pending drain. The missing startup closure proof remains even after separating those callbacks. A later design must keep ownership of any overlapping startup descendants; it cannot simply rename them active and declare the pending token closed.

[A/D] TerminalTail may fire only after the owned ORDINARY_GUIDANCE_EFFECT truly settles. In a future supported successful transfer, the root could finish setup accounting while an active owner continues to block incompatible reuse/B quiescence. Root finish is never SDK idle. `AppWideFactoryAdmission` tracks factory roots, so a separate later active/unresolved guidance ownership barrier is still required; none is implemented by this audit.

## Preserved inputs, status and one successor

[A/D/E] D161 inputs remain: direct MainActivity delegate NO; proxy eventually needed YES; mutable process proxy alone NO; per-generation proxy alone NO; exact attempt token required YES; active ownership outlives root YES; safe active A→B reattach NOT PROVEN; cancellation NOT PROVEN; SDK reinit survival NOT PROVEN. D159 host-guard repair remains accepted. D162 identifies no required host/adapter/coordinator edit.

Historical implementation/test head: `2c2ee41c870723722971eacec22f2ad8600969fe`; CI run `36140188953`, job `108087831645`. Model contracts 479/479 PASS, 0 FAIL; Android full unit PASS; debug build PASS; artifact upload FAIL — storage quota; overall workflow FAILURE. Relevant tests464; Android @Test509; unrelated Fuel45; host40 (30+10). No D162 rerun.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Product host caller0; product adapter caller0; MainActivity integration0; KNApplication refs0; production readiness issuer0; production B permit issuer0. Factories legacy3 + dormant B1 = total4. App-wide once **OPEN / NOT ENFORCED**. SDK idle **NOT PROVEN**. Real-call authorization **NO**. G6-ACTIVE **OPEN**; G6-EXEC **OPEN**. `planning_dispatch=false`; Fuel OFF; version0.5.21/code50. These inherited status facts are unchanged by four documentation files, not new runtime measurements.

**Exactly one NEXT EXACT TASK: D-163 — GPT-6 Astra / Medium — FAIL-CLOSED NO-REUSE GUIDANCE OWNERSHIP DESIGN / EVIDENCE AUDIT ONLY.**

[D] This is the smallest defensible successor because the inspected queue chain already supplies counterexamples to available acknowledgments; no specific uninspected fence is identified that merits repeating broad SDK/delegate exploration. Production placement/core/proxy implementation cannot precede a truthful ownership policy. D163 must determine the minimum process-scoped unresolved/poisoned ownership interval, how exact success observations coexist with unclosed startup/active obligations, and which admissions must remain blocked after host loss/error/missing callback. It must not claim currently unenforced no-reuse policy is production behavior.

[D] Minimum evidence for that next audit: D162's concrete queue/retry/callback counterexamples; a transition/ownership table for pre-escape failure, escaped unresolved, observed-start-with-unclosed-descendants, active ownership, host loss and ambiguous throw; proof that no root finish/host clear/timeout/error/dismiss/stop grants reuse; exact boundary of root versus process ownership and B blocking; explicit liveness/product limitations of permanent unresolved ownership. Any future relaxation would require an independently supported exact no-more-old-work fence plus callback provenance/cardinality, not a successful device sample. D163 remains design/evidence/documentation only. No implementation, runtime probing or product policy rollout is authorized now.

Changed documentation is limited to this audit and the necessary current prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. ASRA_DECISIONS is unchanged because no reusable terminal/drain policy was established. Commit documentation, verify remote main, then STOP.
