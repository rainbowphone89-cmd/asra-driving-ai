# PHASE 5 G6 D256 — Pinned KNNaviView NEW static bytecode evidence audit

## 1. Authoritative scope and decision

2026-09-29 KST. Starting remote main was independently checked as `de984a5c586dbe9da926d2ea529a59a979928fc3`. MASTER, PHASE and CURRENT_HANDOFF were read in that order, followed by current-main D255/D254, D253 §11 and necessary custody premises, and D241 pinned provenance/INIT/NEW excerpts. No post-base branch, unreachable or historical D256 result was used. This is the single selected static evidence audit, not implementation or a repeated app-custody audit.

**Verdict B. NEW remains BLOCKED: YES. Direct NEW implementation blocker: YES. Smaller prerequisite: YES. INIT remains D252 READY bounded.**

Fresh evidence closes the public getter/access question and identifies concrete JVM writes and direct deferred loads. It does **not** close durable initialized-tuple stability, SDK writer exclusion, whole-request at-most-once/no-later-read, or a supported terminal receipt. SDK-owned UI/error actions positively write the same W options; this is stronger evidence than merely failing to find an exclusion contract. App-only permanent fencing is insufficient.

Permanent never-retarget-W verdict: **NOT SUPPORTED** as a sufficient contract on the present evidence. This rejects approval of the proposed premise; it does not claim that every possible future SDK-supported exclusion mechanism is impossible.

## 2. Fresh artifact identity and static method

Actual current file: `/workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar`. D255's accessible working copy was revalidated before semantic inspection. Filename/path alone was not identity evidence.

| Item | Fresh measured result | Comparison |
| --- | --- | --- |
| Coordinate | com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02 | Exact pinned coordinate |
| AAR byte count | 31,732,161 | MATCH D255 required count |
| AAR SHA-256 | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f | MATCH required digest |
| KNNaviView.class bytes / SHA-256 | 107,647 / d0bbafd199743ccaa317af6fec80b1653d076ef98a377c7c93fab2b3fc72ce50 | MATCH D241 |
| n2/e.class bytes / SHA-256 | 2,215 / 3fb31f2b5a24327b51ab5416dd419c9ec7e6a89e755da408d9474ae68c44ea2a | MATCH D241 |
| classes.jar | 4,672,451 bytes; 2,341 class entries | Extracted from this AAR only |

D255 acquisition PASS remains valid. No new successful Maven transfer is asserted; D255's prior Proxy CONNECT timeout is not relabelled. Canonical provenance URL remains https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar .

Static ZIP extraction, independent hashing, javap -c/-p/-s/-v, Kotlin metadata decoding and field/accessor/reference inspection were used. All 2,341 classes were covered by the assembled disassembly index, including separately dumping initially omitted entries and comparing coverage against the JAR inventory. Writers were selected by exact field owner/name/descriptor and putfield, then setter callers and invokedynamic bootstrap targets, not only semantic method names. Relevant helper/control-flow bodies were read.

Scratch evidence is under `/workspace/scratch/9c3e580a576b/d256-static/` (classes.jar, view.txt, view-v.txt, n2e.txt, all-* disassembly, index.json, writers.txt). These are reproducible inspection outputs, not repository deliverables. PC numbers below are bytecode offsets within the named method, not source lines. W denotes `com/kakaomobility/knsdk/ui/view/KNNaviView`; abbreviated helper names retain the `com/kakaomobility/knsdk/` package prefix.

No vendor class was loaded, initialized or executed. Running the JDK javap inspection tool is not executing the inspected SDK. No test, compilation, Gradle, build, native, device/emulator or CI operation occurred.

## 3. getGuidance: JVM existence and Kotlin source surface separately

Declaring class: public final KNNaviView. Getter descriptor:
`()Lcom/kakaomobility/knsdk/guidance/knguidance/KNGuidance;`.

| Question | Fresh finding |
| --- | --- |
| JVM flags | 0x0011 ACC_PUBLIC, ACC_FINAL |
| Synthetic / bridge / native | None of these flags present |
| Getter annotations | RuntimeInvisible org.jetbrains.annotations.NotNull; no JvmSynthetic hiding annotation |
| Backing field | W.guidance, descriptor Lcom/kakaomobility/knsdk/guidance/knguidance/KNGuidance;, ACC_PUBLIC |
| Body | pc1 getfield guidance; nonnull returns at10; null branch at11 loads name, pc14 calls Intrinsics.throwUninitializedPropertyAccessException |
| Kotlin Metadata | mv=[1,8,0], k=1; public final lateinit var guidance, nonnullable KNGuidance; public getter and setter |
| External Kotlin | Supported ordinary property expression `w.guidance`, without reflection/private workaround |
| Explicit getter syntax | JVM Java getter is public. Kotlin-declared property metadata is the supported Kotlin surface; this audit does not promise `w.getGuidance()` as a separately declared Kotlin function |
| Initialization guarantee | None from visibility/NotNull. Read before assignment throws lateinit uninitialized exception |

Metadata decoding: class-proto property name index90 is guidance; property flags5894 (0x1706) encode public/final/var/getter/setter/lateinit, getter_flags=6 and setter_flags=6 encode public/final. JVM property signature extension links field90/91, getter92/93 and setter94/95. This is not an internal-name-mangled property. The public setter descriptor `(LKNGuidance;)V` checks its nonnull parameter at5, writes W.guidance at9 and returns12 (descriptor abbreviation here only).

Flag/schema interpretation was checked against official Kotlin1.8.0 metadata.proto and Flags.java:
- https://github.com/JetBrains/kotlin/blob/v1.8.0/core/metadata/src/metadata.proto
- https://github.com/JetBrains/kotlin/blob/v1.8.0/core/metadata/src/org/jetbrains/kotlin/metadata/deserialization/Flags.java

No compile probe was created. Public property access is a static metadata conclusion, not a claim that a runtime getter read supplies writer exclusion.

## 4. Exact NEW deferred read-set

All fields below belong to W and are public JVM fields in this artifact; no volatile/final tuple protection is present. Obfuscated backing names are evidence identifiers, not a proposal to access them from production Kotlin.

| Value | Exact backing field / descriptor | Accessor | Default and deferred behavior |
| --- | --- | --- | --- |
| Guidance | guidance : Lcom/kakaomobility/knsdk/guidance/knguidance/KNGuidance; | getGuidance() | JVM default null; lateinit getter throws when unset. n2/e success reloads W at45 |
| Route priority | k0 : Lcom/kakaomobility/knsdk/KNRoutePriority; | access$getCurRoutePriority$p(W) | Constructor writes KNRoutePriority_Recommand at156. n2/e success reloads at57; accessor getfield1 |
| Avoid options | l0 : I | access$getCurAvoidOptions$p(W) | Constructor writes KNRouteAvoidOption_None.getValue() at167. NEW null input becomes literal0. n2/e success reloads at64; accessor getfield1 |
| Current trip (auxiliary write, not start argument read) | e : Lcom/kakaomobility/knsdk/trip/kntrip/KNTrip; | access$setCurTrip$p(W,Trip) | JVM default null; n2/e writes captured trip at39. startWithTrip uses callback.b, not a read of W.e |

The direct start argument tuple is therefore guidance/priority/avoid reloaded from W plus the captured trip. Each of the three tuple accessors is invoked once on the straight-line success body. W is loaded repeatedly from callback.a; this is not a captured immutable tuple. The error branch does not perform these three direct success loads, but its helper can retain W for later reads/retries/writes. No atomic snapshot or lock surrounds the three loads.

## 5. Complete known in-artifact static writer set

This table is the complete positively identified direct write set for guidance/k0/l0 in the 2,341-class scan, together with the synthetic setter reachability. It is not a whole-process native/reflection closure certificate.

| Writer (W unless qualified) | Exact writes / PCs | Trigger and temporal reachability |
| --- | --- | --- |
| Constructor(Context,AttributeSet,int) | k0@156; l0@167 | Synchronous construction before usable W; other constructor overloads delegate |
| setGuidance(G) | guidance@9 | Public callable setter; INIT calls it. A later app/external call can retarget same W |
| initWithGuidance(G,Trip,Priority,int) | setter call@24, e@27, k0@30, l0@33 | Public synchronous invocation; later invocation is a same-W writer |
| guideNewDestinations(Trip,Priority,Integer) | k0@18, l0@38 | Public synchronous pre-submission writes; another NEW may overwrite a pending NEW's later reads |
| access$setCurRoutePriority$p(W,Priority) | k0@2 | Synthetic writer used by W$g$a UI result |
| access$setCurAvoidOptions$p(W,int) | l0@2 | Synthetic writer used by W$g$a UI result |
| c(W,DialogInterface,int) | k0=m0@13; l0=n0@19 | SDK error-dialog action; restores previous options, then via rollback/reroute path |
| e(W,DialogInterface,int) | k0=m0@13; l0=n0@19 | SDK error-dialog action; restores previous options, then via rollback/reroute path |
| g(W,DialogInterface,int) | l0@25 = old l0 OR RoadEvent.value | SDK error-dialog action; also saves prior avoid to n0, then reroutes |
| o(W,DialogInterface,int) | k0=m0@14; l0=n0@20 | SDK error-dialog action; via rollback and dismiss |

W$g.bottomMenuViewAnotherRoute constructs route-option dialog j2/s with a W$g$a closure capturing this W. W$g$a.invoke(Object,Object,Object) saves old avoid@41 and writes current avoid via setter@48, saves old priority@58 and writes current priority via setter@65, then sends analytics and reroutes@80. These are SDK writes, independent of a future adapter's INIT/NEW call admission. The bottom-menu method has an indoor-destination guard, not an exact NEW in-flight exclusion guard.

W's error handler a(KNError,KNTrip), reached by n2/e's error path, creates dialog actions. Bootstrap method-handle targets resolve to the c/e/g/o overloads listed above; those are not confused with same-letter overloads taking KNError/KNTrip. Retained dialog actions can execute later against the same W. No pending-NEW exclusion check surrounds the listed option stores. Different SDK callbacks can therefore mutate options between submission and a deferred tuple read. This is static reachability, not a claim that a particular device run exhibited a race.

Auxiliary W.e writers are INIT@27 and access$setCurTrip$p@2 (called by n2/e success@39). They do not convert the captured trip into a W.e read. Previous-option m0/n0 are inputs to later rollback writes, so tracking only current k0/l0 assignments without their dialog producers would miss the cause.

No additional direct guidance/k0/l0 writes were identified in guideCancel, guidance callback handlers, lifecycle/view handlers, n2/e or KNTrip/helper classes. Their indirect effects are not ignored: guideCancel changes guidance/view state; callback/error/UI paths reach retained handlers, state delegates and shared SDK state. Whole-class reference inspection includes these methods and synthetic helpers. setGuidance is the only explicit guidance putfield method found; that does not make the public field/setter exclusive to this AAR.

A future adapter fence around all known app writers does not fence W$g$a or already-created dialog closures. Keeping an old-W app tombstone across V/endpoint/Activity replacement does not revoke these SDK-held references.

## 6. Native/JNI and other unresolved authority boundaries

The exact AAR contains no .so and no second embedded JAR. The 2,341-class disassembly inventory has no declared native method. The static reference scan did not identify a relevant System.load/loadLibrary, JNI field-ID writer, java.lang.reflect field mutation, Unsafe writer, or concrete handoff of W to a native field-mutating method. These are bounded negative scan findings, not proof that the entire application process lacks native/reflection code.

External Android/framework, Retrofit/OkHttp/coroutines, io.realm and Kakao location-library boundaries are outside these bytes. In particular map/location/database implementations and their runtime contracts cannot be certified by this UI AAR inventory. No concrete JNI writer of W.guidance/k0/l0 was demonstrated; native/external writer closure remains **OPEN/UNRESOLVED**, not “no writers.” No .so reverse engineering, dependency execution or substitute artifact analysis was performed.

W fields are public JVM fields and its setter is public. External callers are an additional authority surface, even though this audit does not redo D253's app inventory. No reflection workaround is proposed. Separate W instances have separate Java fields, but shared G, static request pool, sharedGuidance fallback and SDK global observers/state defeat any inference of independent effect realms from field separation alone.

## 7. INIT control flow and truthful postcondition

Exact method: initWithGuidance(KNGuidance,KNTrip,KNRoutePriority,int).

1. Nonnull G and priority checks occur at15 and21, before the first write. Trip is allowed null.
2. pc24 calls setGuidance(G), whose store is pc9. Then W.e=trip@27, W.k0=priority@30, W.l0=avoid@33. No callback call is interleaved between the last three putfields.
3. G type/simulation setup follows (getter@40; optional simulation delegate@71), then other W state, map/traffic work and getGuidance/getGuideState@108/111.
4. State dispatch: Init ->241, OnRouteGuide ->184, OnSafetyGuide ->141; default ->272.
5. Init branch gets G@243 and calls startWithTrip(trip,priority,avoid)@250, then chooses DriveNormal for nonnull trip or SafetyNormal for null and sets view state@269.
6. OnRouteGuide sets DriveNormal@189; reads current routes, optionally forwards guidanceDidUpdateRoutes@227, then marks update@235.
7. OnSafetyGuide sets SafetyNormal@146; optionally forwards around-safety state@170, then marks update@178.
8. All branches join272. Common tail configures guidance image type@299, parking receiver@309, observer@319, optional simulation speed@347, and judge-over-speed callback@362. Sole return is365.

No exception handler/rollback exists in this method. Parameter-check throws precede assignments. Setter validation also precedes its store. After all stores, simulation/map/guidance/UI/delegate operations and startWithTrip can throw. The sequential writes are not an atomic transaction: do not infer rollback on any exceptional exit or a concurrency-proof complete tuple merely from partial progress. The bytecode has no ordinary invoked operation between e/k0/l0 stores; it would be misleading to invent an ordinary application exception seam there, while VM/concurrent observation is still not atomicity.

**All normal returns prove a historical fact:** this invocation crossed setter(G), e=trip, k0=priority and l0=avoid in that order and its remaining branch/tail returned. The body has no later direct overwrite of that tuple. However subsequent calls can reenter app delegates or SDK work; normal return alone does not prove even an unchanged current tuple in the presence of intervening writers, much less stability through a later NEW callback.

The earliest instruction boundary after which all four assignments have completed is after33. An app adapter cannot observe that private PC. At its normal-return boundary it may honestly record only the bounded historical assignment fact; a supported getter can separately observe current G identity, but cannot attest to an atomic options tuple or durable custody. No receipt/core is implemented or approved. This does not change D252's bounded INIT design readiness or authorize implementation. Extra INIT seeding and consumed-C reuse remain forbidden.

## 8. NEW control flow

Exact method: guideNewDestinations(KNTrip,KNRoutePriority,Integer).

| Order | Fresh instructions / meaning |
| --- | --- |
| Check | trip nonnull check@5 |
| Priority normalize/write | null -> KNRoutePriority_Recommand@11; W.k0 write@18 |
| Avoid normalize/write | nonnull Integer.intValue@25, null -> literal0@32; W.l0 write@38 |
| Submission arguments | reload W.k0@41 into local3; avoid remains normalized local2, not a second W.l0 load |
| Callback | new n2/e@45; constructor@53 receives W and original trip only |
| Submit / return | original trip.routeWithPriority(priority local3,avoid local2,callback)@60; return63 |

There is no guidance putfield/setGuidance call and no current-trip write in NEW itself. Trip provenance remains the checked argument and callback capture. A null-trip throw precedes all stores. Allocation/linkage/submission failures after stores do not roll them back. routeWithPriority may perform effects/enqueue and then throw; NEW has no cancellation or join in an exceptional path. There is no later call after submission in this body, just return, and no exception table. Normal return records synchronous submission return only, not asynchronous completion.

## 9. n2/e control flow, reads and last-read limits

Exact class: com/kakaomobility/knsdk/n2/e, Lambda implementing Function2. Constructor captures final fields a:W@4 and b:KNTrip@8; no G, priority, avoid, request identity or once flag is captured.

invoke descriptor: `(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;`. It casts error at1 and returned routes to List at7 (the list is then discarded). Nonnull error selects error path; null error selects success.

| Path | Instructions |
| --- | --- |
| Error | access$handleError(W,capturedTrip,error)@23; goto81; Unit return84 |
| Success write | access$setCurTrip$p(W,capturedTrip)@39 |
| Success tuple | getGuidance@45 -> captured trip b@49 -> access$getCurRoutePriority$p@57 -> access$getCurAvoidOptions$p@64 |
| Success effect | G.startWithTrip(capturedTrip,reloadedPriority,reloadedAvoid)@69 |
| Success tail | access$setViewState(W,DriveNormal)@78 -> Unit return84 |

No own catch, rollback, once latch or loop is present. Casts, uninitialized getter, startWithTrip and helpers can throw; earlier W.e write survives unless another writer changes it. The routes returned by route calculation are not the trip source for startWithTrip.

**Last direct relevant tuple read of one normal success body is the avoid getter at64 (its getfield at1).** This statement is deliberately narrower than “last transitive W read”: startWithTrip@69 and setViewState@78 follow it. setViewState can call state delegate@57, guide-state observer through setGuideState@66, status-bar delegate@127, UI traversal@137, and register n2/g layout callback@288. It has an unchanged-state early return. These boundaries may reenter caller code and create later work; no all-transitive-last-read offset is certified. n2/g itself updates accessibility ordering, not the tuple. Existing view-orientation handling setPortrait reads guidance@442 and through getGuidance@449; do not infer every such view read occurs before64. No unconditional call from the straight-line n2/e body to setPortrait is asserted.

The error body's last direct tuple read is **none**; its helper may schedule a dialog whose retry overload a/b/c(W,KNError,KNTrip,DialogInterface,int) later reads k0/l0 and constructs another n2/e for routeWithPriority. W.access$goToNewGoal likewise reads current options and constructs n2/e. Thus an error return is not the end of all related continuation work.

Three claims remain distinct:
- one invocation's direct argument loads finish at64 on the success path;
- this same Function2 object will never be invoked again: **UNPROVEN**;
- this NEW/error workflow cannot create another callback/continuation: **not established; retained error/retry handlers positively provide additional work**.

## 10. Producer chain, multiplicity, retries and cancellation

Fresh chain traced from KNTrip.routeWithPriority through these in-artifact classes:

| Stage | Evidence and limit |
| --- | --- |
| Public KNTrip.routeWithPriority | Reads trip drive-data or KNSDK.sharedGuidance fallback. Request key is String.valueOf(avoid)@54, not unique W/NEW invocation identity. Enqueues captured Runnable to static KNTrip.L (l/b)@77; returns80 |
| l/b and l/a request pool | Keyed worker/queue structure, Runnable and semaphore. Key completion locates worker and releases semaphore/clears current key. It does not join the main-thread Function2 |
| KNTrip.a(Trip,Priority,int,String,driveData,Function2) | Cache populated branch releases pool key@540 then Handler(main).post@564. Otherwise constructs KNTrip$c and calls routeWithPriority$...@592 |
| Cached delivery | Posted wrapper invokes original Function2; no per-original once latch. Cached and uncached branch are mutually exclusive within one execution of this Runnable |
| KNTrip$c | Captures original Function2 and pool key. Completion releases pool@20, then posts delivery on main Handler@45. Delivery invokes original Function2. Wrapper can be entered again; no once latch |
| Internal routeWithPriority$... | Missing GPS error can deliver before returning; non-wait path submits route through KNTrip$f. Missing origin uses reverse-geocoder KNTrip$g, then g$b non-wait wrapper; nullable reverse-geocoder can leave no completion. Wait-path wrappers e/g$a are distinct branches, not claimed selected by ordinary public non-wait call |
| Route request | KNTrip.a(JSONObject,Priority,int,IntPoint,int,Function3) creates c2/a, builds api/v8/route-plan request via o/b.a, starts KNAbsRetrofitClient request and discards returned Job@40 |
| Network runtime | common/network/http/a launches coroutine a$a/a$a$a, creates Retrofit Call, enqueues o/a callback@696 in inner coroutine. Retrofit/OkHttp and coroutine implementations are external boundaries |
| Response parsing | c2/a routes error@68, successful list@1505 or parse/error alternatives@1527/@1777 to Function3; KNTrip$f and c wrappers forward. No original-Function2 once guard here |
| Retry | o/a.onFailure tests Call.isCanceled@67, retries while request count<3 through KNAbsRetrofitClient.a@111, otherwise invokes completion@274. onResponse has retry call@519 and completion@672. Retry branches skip ordinary delivery in that method invocation |
| Exception wrapper | onResponse catches IOException covering completion invocation range668..677 and can invoke an error completion@723. This is not a universal once guard. No actual duplicate device delivery is claimed |
| Cancellation / removal | Call cancellation check, coroutine state and pool key release do not expose exact NEW Function2 cancel-and-join. Job is not returned by W.NEW (void). A posted Handler delivery is beyond pool release |

KNAbsRetrofitClient.i() reads a global atomic state and request state; it is not a compare-and-set once latch tied to n2/e. Coroutine resume states and a retry counter likewise do not prove original Function2 exactly once. A single wrapper body having one forward call is insufficient when producer multiplicity is unresolved.

Results:
- at-most-once original Function2 for one public call: **UNRESOLVED** across full producer/external/retry chain;
- success/error mutually exclusive in one normal n2/e invocation: YES; globally exactly once: **UNRESOLVED**, and zero-delivery paths exist;
- cached+async branch both selected in one Runnable execution: NO; global no-duplicate delivery follows only with additional execution/producer assumptions, not established here;
- retry can resubmit the same request/callback lineage: YES; whether every legal runtime schedule precludes repeated original delivery is **UNRESOLVED**;
- no-later-invoke guarantee / supported original callback cancellation-and-join: **not proven**.

No network request was executed during this inspection. Native request completion is not silently substituted for the observed network/Handler chain.

## 11. Terminal candidate matrix

Columns: ID = exact private NEW request identity; after = proved after **all** relevant reads; drain = no queued/repeated invocation; observe = supported app observation. U means unproven. Every listed candidate fails a supported release receipt. Internal identity/reference availability alone is not a public contract.

| Candidate | ID | after / drain | observe | Release receipt judgment |
| --- | --- | --- | --- | --- |
| guideNewDestinations normal return | Invocation known, private callback not exposed | NO / NO | YES | Submission only |
| Thrown exception | Invocation known | U / U | YES | May follow writes/enqueue; no rollback/join |
| n2/e success return | Internal closure reference | Current direct invocation only / U | NO public completion | No whole-request terminal |
| n2/e error return | Internal closure reference | NO / NO guarantee | NO public completion | Dialog/retry work may remain |
| routeWithPriority callback completion | Original Function2 internal to W.NEW | Current invocation only / U | Not exposed by W.NEW | No no-later-call contract |
| Handler post | Internal Runnable | NO / NO | NO exact app receipt | Queues reads rather than finishes them |
| Request-pool key removal | Avoid-string key, not unique NEW | NO / NO | Internal | Happens before Handler delivery |
| Request-pool completion | Worker/key, not exact NEW | NO / U | Internal | Semaphore release is not callback join |
| guidanceGuideStarted | G event, not private request | U / U | Delegate event | No callback identity/drain contract |
| FIRST/history | App authority/effect history | U / U | App history | Not SDK terminal, consumed C stays consumed |
| Route event | G/trip/route event, not exact private request | U / U | Delegate event | Does not drain old posted callbacks |
| guidanceGuideEnded | G event | U / U | Delegate event | Updates view state/dialogs, no request join |
| guideCancel return | No NEW token | U / U | YES | Calls bottomMenuViewCancelRoute: optional KNDriveGuidance.cancelRoute, UI/state cleanup, no n2/e join |
| SDK KNSDKRelease return | Global SDK cleanup, no NEW token | U / U | YES | Stops/deallocates shared guidance, clears managers, launches some cleanup coroutines; no exact Handler/request drain receipt |
| onDetachedFromWindow | W identity only | U / U | Lifecycle hook | Clears delegates/observers/UI lists; no private NEW cancellation-and-join |
| Activity destruction | Host identity | U / U | Lifecycle event | No demonstrated private callback drain; retained W can outlive host callback |
| Timeout | Clock/application marker | NO / NO | YES | Cannot prove producer/queue termination |
| Actual process death | Process, not reusable exact NEW token | Ends that process's execution / no in-process future invocation | No surviving owner receipt | Not an in-process release/reuse protocol; does not certify new-process/shared baseline |

Fresh SDK-release body inspection includes KNBaseSDK.KNSDKRelease: stop shared drive guidance@91, dealloc@126, resource manager cleanup, several launch$default calls and final return699. No exact NEW request handle is accepted or returned. It is not enough to rename this cleanup “join.” onDetachedFromWindow removes component delegates and simulation/observer attachments without revoking n2/e.a. guideCancel's wrapper returns7 after bottom-menu cancellation returns. None supplies issuance + exact identity + no-later-read contract.

**Supported exact terminal receipt: NONE established by pinned evidence.** No app marker is invented.

## 12. Permanent never-retarget-W decision

| Required premise | Judgment |
| --- | --- |
| Truthful initialized W->G fact | Public getter and historical INIT assignments established; durable exact tuple not established |
| Fence every relevant app writer | Still leaves SDK route-option and error-dialog writers |
| SDK callback/UI/lifecycle/helper writes later? | UI/helper options writers positively identified. No extra direct lifecycle tuple writer found; transitive/runtime closure not certified |
| Can these run before deferred NEW reads? | Retained option/error callbacks have no NEW exclusion test; an ordering before Handler delivery is not excluded |
| Old W permanently app-tombstoned after replacement | Does not revoke existing SDK captures or prevent their options mutation; does not stop late start on shared G |
| Different W with same G/global state | Not proven independent; separate fields do not isolate G effects, pool or globals |

**NOT SUPPORTED** for approval on current evidence. A name such as permanent-owner, tombstone or immutable endpoint does not freeze SDK fields. Even if an eventual option-writer exclusion contract were supplied, callback/terminal/native limits would still need to be respected; this document does not turn that single future prerequisite into automatic NEW readiness.

## 13. Preserved gates and change accounting

D242/D245/D247/D250/D251 CLOSED bounded; R1–R5 CLOSED bounded. INIT READY bounded remains design status only. NEW BLOCKED. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Version0.5.21/code50 unchanged.

Source/test/Gradle changes=0. Test/build/compile/CI/vendor/native/device executions=0. Static bytecode inspection=YES. No C.enter/INIT/NEW/FIRST/receipt/core/writer mediation/permanent-owner implementation or MainActivity/SDK wiring. No AWS/secrets/provider call/Fuel/waypoint/planning change, Kakao contact or product redesign.

Exactly four documentation paths: this new D256 file and prefix additions to ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Prior historical text is preserved without rewriting. AAR/extracted binaries/disassembly are excluded from GitHub. Commit uses [skip ci]; publication SHA and verified main are reported separately after verification.

## 14. Exactly one NEXT EXACT TASK

**EXACT-W SDK ROUTE-OPTION AND ERROR-DIALOG WRITER EXCLUSION CONTRACT EVIDENCE ONLY**

Smallest next prerequisite: obtain evidence of a **supported** pinned-SDK contract excluding the positively identified W$g$a option result and c/e/g/o error-dialog writers, including already-retained closures and error-retry continuations, for the same W across NEW submission and every possible deferred option read. Acceptance requires exact scope/issuance and lifetime guarantees; app admission fences, detach, delegate clearing, request-pool removal or timeout alone do not satisfy it. If no such supported evidence exists, record that absence and retain NEW BLOCKED.

This selects the concrete SDK-owned option-writer gap before any implementation design. Do not repeat the whole getter/INIT/read-set audit, roll out writer mediation, suppress product UI, invent terminal markers, contact Kakao, execute SDK, or implement anything. Other unresolved facts above are limitations, not separately queued NEXT tasks.

Selected, NOT STARTED. STOP.
