# D-161 — Legacy guidance delegate / escaped SDK continuation ownership audit

Date: 2026-09-25. Requested execution: GPT-6 Astra / Medium. STATIC CONTRACT / DESIGN EVIDENCE AUDIT ONLY.

## Verdict and scope

**Verdict B — one exact unsupported fact blocks production placement: an app-observable, exact-attempt terminal/drain boundary for a pending guidance start that permits safe reuse of the shared guidance owner.** Concrete integration blocker: **YES**. This is not a newly found defect in the accepted D159 SDK-free host guard or D150 adapter repair.

Delegate setters, weak hosts, callback rejection, method return, stop submission, and SDK release return do not establish that boundary. In particular, an escaped old `guideNewDestinations` continuation can start the old trip on shared guidance after a newer owner attaches. Rejecting its eventual callback cannot undo that mutation. The minimum supported decision now is to withhold placement, retain unresolved ownership, and block a replacement legacy guidance attempt as well as experimental B admission. This is a proposed ASRA fail-closed policy, not current product enforcement or vendor cancellation semantics.

Evidence labels used throughout: **A** current repository source; **B** exact pinned classfile evidence; **C** official documentation; **D** conservative inference / proposed ASRA policy; **E** UNKNOWN / not established. B/D are not promoted into C. A positive static path is not a runtime reproduction or an exhaustive vendor liveness guarantee.

Initial remote-main guard matched `e048e737107bbd268bec87622512bac4fdbe71e7`. Repository source references below are anchored to that commit. Mandatory reading order was followed from MASTER and PHASE plans through D160, D159, host lifecycle, D155, D154, host/adapter/coordinator, MainActivity, observation, KNApplication, pinned SDK, then current official documentation. Previous completed implementation work was not repeated. Only this audit and authoritative prefixes in handoff/test-status/Fuel-contract are changed.

## Evidence provenance

Pinned artifact: `knsdk_ui:1.12.8-hotfix02`, no substituted version. Existing scratch copies were freshly hashed and ZIP integrity checked, including embedded classes.jar equality:

| Object | Bytes | SHA256 |
|---|---:|---|
| AAR | 31,732,161 | `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f` |
| classes.jar | 4,672,451 | `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` |

Primary inspection used OpenJDK17 classfile disassembly: `java -m jdk.jdeps/com.sun.tools.javap.Main -classpath classes.jar -p -c -s CLASS`, plus `-v` for annotations. This runs the JDK parser, not SDK classes. Existing decompiled output was navigation only. No SDK loading/invocation, app keys, device, tests, build, or CI execution occurred. Scratch disassemblies are reproducible from these hashes; no proprietary binaries or decompiled source are committed.

Source shorthand: **M** MainActivity.kt; **O** action/ActiveGuidanceSnapshot.kt; **H** action/LegacyHostGeneration.kt; **T** action/LegacyTerminalSettlementAdapter.kt; **P** action/AppWideFactoryAdmission.kt, all under `app/android/app/src/main/kotlin/com/rainbowphone89/asra/`. Method names and bytecode offsets below disambiguate obfuscated SDK classes.

Current official documents inspected on audit date (unversioned web pages are not substituted for pinned bytecode):

- [KNGuidance](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNGuidance.html): nullable slots listed for state/location/route/safety/voice; those callback families documented on main. Current page lacks an equivalent cits slot row. Start and stop return Unit; stop ends guidance/voice without entering safety mode. Last routes may support screen restoration, but no complete A-to-B ownership protocol is specified. **C**
- [KNNaviView](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNNaviView.html): init/new-destination start interfaces and guideCancel-to-safety semantics; no per-attempt cancellation/completion handle on the two start signatures. **C**
- [KNSDK](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html): one shared guidance object; release API exists. No old-continuation drain acknowledgment is specified. **C/E**
- [Driving guide](https://developers.kakaomobility.com/guide/android-ui/driving.html) and [initialization guide](https://developers.kakaomobility.com/guide/android-ui/start.html): sample Activity delegate registration and forwarding are usage examples, not recreation or callback-correlation guarantees. **C/D**
- Delegate interfaces: [state](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_GuideStateDelegate.html), [location](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_LocationGuideDelegate.html), [route](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_RouteGuideDelegate.html), [safety](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_SafetyGuideDelegate.html), [voice](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_VoiceGuideDelegate.html), [C-ITS](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/interface-KNGuidance_CitsGuideDelegate.html). Started/ended carry guidance, not an immutable app attempt ID. Route error is not documented as an exact pending-start drain signal. Voice false suppresses playback. **C**
- [Release notes](https://developers.kakaomobility.com/guide/android-ui/release.html): pinned hotfix listed for 2025-11-18. Older entries describe background guidance and new-destination/cancel APIs; they do not establish the required pending-start cancellation acknowledgment. **C/E**
- Android [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle) and [Handler](https://developer.android.com/reference/android/os/Handler): recreation creates another Activity; posted work executes from its queue. Neither mechanism cancels opaque SDK work merely because an Activity is destroyed. **C/D**

## Current source inventory and lifecycle

Fresh scan of all repository Kotlin/Java/Kotlin-build source files found exactly six delegate assignments, M3227–3232, each `this@MainActivity`, in ordinary navigation immediately before guidance start. There are no other source assignments or null resets to these six slots, including tests. **A**

M236–282 pause/stop/destroy invalidate read-only observation continuity, pause the map, notify SDK lifecycle, stop location and destroy recognizer/TTS. They do not explicitly clear guidance delegates, clear view guidance/trip, stop shared guidance, or revoke escaped start work. M2986 resetGuidanceState changes UI/local booleans only. M2973–2979 calls guideCancel, then assumes safety mode on normal return. M3359–3363 forwards ended and resets local state. These are not terminal/drain proofs. **A/D**

M1092–1115 initializes SDK asynchronously; success marks initialized, calls observation.onSdkReinitialized, and creates/attaches `KNNaviView(this)` at M1122–1127. Observation reset is not SDK lineage cancellation. KNApplication installs the singleton using Application/files path and calls handleWillTerminate from onTerminate; it provides no Activity-owner transfer. **A**

M3126–3289 captures the view before background factory/route work. A read-only pending-launch check occurs on queued UI entry. `guidanceActive=true` is set before either SDK start call; `safeDrivingAfterCancel` selects NEW_DESTINATION versus INIT. beginLaunch replaces observation association, not a process-wide start lock. These booleans and pending checks do not guarantee one outstanding escaped SDK start across Activity replacement, cancel/restart, or all entry sites. **A/D**

### All implemented callbacks (17), and side effects before any future ownership fence

None is protected by a production host/attempt/delegate-epoch ingress guard. “Bridge” below means observation handling, not ownership protection. **A**

| Family / callback | M line | Current behavior |
|---|---:|---|
| State: guidanceGuideStarted | 3291 | Bridge reads observation, attempts binding, forwards even if false; outer false check is too late. Status UI on true. |
| State: guidanceCheckingRouteChange | 3303 | Bridge route event, view forward, status UI. |
| State: guidanceRouteUnchanged | 3311 | Bridge route event, view forward, status UI. |
| State: guidanceRouteUnchangedWithError | 3319 | Bridge route event, view forward, status/error UI. |
| State: guidanceOutOfRoute | 3327 | Bridge route event, view forward, status UI. |
| State: guidanceRouteChanged | 3335 | Bridge route event, view forward, status UI. |
| State: guidanceDidUpdateIndoorRoute | 3350 | Bridge route event and view forward. |
| State: guidanceGuideEnded | 3359 | Bridge end/invalidation, view forward, reset UI/local guidance state. |
| State: guidanceDidUpdateRoutes | 3366 | Bridge route event and view forward. |
| Location: guidanceDidUpdateLocation | 3376 | Bridge copies location observation and forwards; observation failure is not an ownership veto. |
| Route: guidanceDidUpdateRouteGuide | 3385 | Bridge progress mutation and view forward. |
| Safety: guidanceDidUpdateSafetyGuide | 3394 | Direct view forward. |
| Safety: guidanceDidUpdateAroundSafeties | 3401 | Direct view forward. |
| Voice: shouldPlayVoiceGuide | 3408 | Direct view decision; absent view defaults true. |
| Voice: willPlayVoiceGuide | 3415 | Flags, TTS stop/audio-focus release, recognizer cancel, buttons/status, view forward. |
| Voice: didFinishPlayVoiceGuide | 3439 | View forward, flags, button/status mutation. |
| C-ITS: didUpdateCitsGuide | 3452 | Direct view forward. |

O.onGuidanceStarted invalidates existing live authority before association checks; exact trip/manifest checks are useful but occur inside observation processing. O.ActiveGuidanceReadOnlyCallbackBridge (around 2431–2502) unconditionally forwards the started event even on false, and other event families also forward. Future placement therefore requires a guard before **both observation mutation and forwarding**, not merely moving the existing outer `if`. Stale callbacks must not invalidate B observation, manipulate B audio, or use a newly bound host. **A/D**

## Six-slot storage, detach and dispatch

| Slot | Pinned field/type (`KNGuidance_` prefix) | Storage / getter / setter |
|---|---|---|
| guideStateDelegate | g / GuideStateDelegate | Strong ordinary field, getter returns field, setter writes argument |
| locationGuideDelegate | h / LocationGuideDelegate | Same |
| routeGuideDelegate | i / RouteGuideDelegate | Same |
| safetyGuideDelegate | j / SafetyGuideDelegate | Same |
| citsGuideDelegate | k / CitsGuideDelegate | Same |
| voiceGuideDelegate | l / VoiceGuideDelegate | Same |

All six getters are `getfield @1; areturn @4`; all setters `putfield @2; return @5`, no wrapper, WeakReference, null check, callback, or synchronization. All getter return annotations and setter parameter annotations are `org.jetbrains.annotations.Nullable` in the exact classfile. JVM descriptors alone do not encode nullability. Kotlin Metadata is present but its serialized type table was not independently decoded; nullable annotation evidence is explicitly separate from decoded Kotlin metadata. Official nullable rows cover five slots; cits setter null acceptance is pinned B evidence, not an invented C row. **B/C/E**

Thus null is accepted by all six setter bodies, and identity getters support compare-before-detach. This proves slot detachment capability, not safe cancellation or collection of every former owner. Base `KNGuidance.dealloc` clears all six at offsets32–52; real `KNDriveGuidance.dealloc` queues a lambda that calls base cleanup. No automatic Activity-destroy clearing appears in these paths. `KNNaviView.onDetachedFromWindow` cleans UI/component delegates and stops simulation conditionally; that is not clearing the six shared-guidance slots, view guidance/trip, or all queued callbacks. **B/D**

| Family | Pinned dispatch evidence | Consequence |
|---|---|---|
| State/start/error | `knguidance.g.a()` reads state delegate @38 or265, captures it with guidance into main Handler Runnable @71/312, posts @76/317 | Old delegate can run after overwrite/null. Later route result may instead capture newly installed B. |
| Location | KNGuidance.n posts guidance+location @756/761; static delivery helper reads field h @15 | Old event can reach current B slot. |
| Route | KNGuidance.b(boolean) posts guidance+route @6315/6320; delivery helper reads i @15 | Same delivery-time slot hazard. |
| Safety | KNGuidance.a(boolean,Function1) posts around/safety @1716/1721 and4285/4290; helpers read j | Same; clearing suppresses future lookup, not already captured work elsewhere. |
| C-ITS | KNGuidance.a(boolean) posts @945/950; helper reads k @15 | Main Handler established by pinned B even though current property docs omit cits row. |
| Voice | KNGuidance.a(voice,boolean) posts @22/27; helper reads l @15, calls shouldPlay; KNGuidance$b/$c capture guidance+voice+delegate for will/finish | Mixed delivery-time lookup and retained delegate callbacks. |

**Old callback after overwrite: YES (B).** There is no universal “always read current delegate” or “always snapshot delegate” model. All payload families lack an immutable app root/host/attempt token. Current guidance.trip is mutable; route/location/voice payloads do not make it an immutable event-origin token. Same-guidance identity and host epoch are necessary rejection checks, not sufficient provenance. **B/D**

Six setters cannot be treated as an atomic SDK transaction. Main-confined app installation/detachment is the proposed ASRA policy; ordinary sequential setters do not invoke callbacks and a queued main callback does not interleave within that main turn absent nested dispatch. However the SDK actor may read individual fields while they are being changed; main confinement alone does not make its cross-thread snapshot atomic. One immutable owner epoch must gate all six, with callback acceptance disabled during any transition; incomplete install/throw is uncertain. Identity compare-before-clear plus serialized owner validation is mandatory; late A cleanup must never null B, stop B guidance, or clear B attachment. **B/C/D**

## Shared object, view and escaped continuations

`KNSDK.INSTANCE` owns KNBaseSDK state; sharedGuidance lazily supplies manager `b0.a.a`, a `KNDriveGuidance` created using the Application. It is not an Activity-scoped object. Its current trip and six slots live on that shared object. **B/C**

### INIT

KNNaviView.initWithGuidance sets guidance @24, stores trip @27 and options @30/33. The idle/start branch invokes guidance.startWithTrip @250. The already-route-guiding branch restores route display without that start invocation; safety branch restores safety display. These branches establish some static reattachment behavior, not a complete safe recreation contract. Normal return is not START_OBSERVED. **B/D**

Real KNDriveGuidance.startWithTrip constructs `KNDriveGuidance$r(trip,guidance,priority,avoid)` and submits via `z.r0.a` @18. The base KNGuidance implementation is a no-op; auditing only the base would incorrectly classify INIT. `z.r0.a` launches a coroutine and discards its Job; `y.a$a$c` constructs a single-thread executor dispatcher. The actor is separate from main. The r body may clear old trip, sets the new trip @259, links trip to guidance @277, sets route-guiding state @286, and submits routeWithPriority @340 with `r$a(guidance,trip)`. Therefore INIT also escapes; a normal return only says the app-facing submission returned. **B**

The nested route completion builds `knguidance.g(guidance,trip,error,routes)` and queues it on the actor. It checks current trip non-null/equal to captured trip @4–24; mismatch silently returns. Success requires nonempty routes, updates shared route state and GPS, then captures state delegate and posts main started+routes. Error posts routeUnchangedWithError through the captured delegate. Empty/null routes may return without a terminal event. The trip comparison occurs before posting, not when started is delivered. Pinned code uses Kotlin `areEqual`, which must not be silently relabeled ASRA `===` identity evidence. **B**

### NEW_DESTINATION

KNNaviView.guideNewDestinations stores priority/avoid in mutable view fields; constructs `n2.e(view,trip)` @45–53; submits trip.routeWithPriority @60; returns @63. That submission is the visible escape boundary; record ENTERING before invocation, because exceptions after partial submission cannot prove no escape. **B/D**

`n2.e` has final strong fields a=view and b=trip. Error calls view.handleError @23. Success writes the captured old view's trip @39, reads that view's current guidance @45 and mutable priority/avoid @57/64, invokes startWithTrip @69, sets old view DriveNormal @78. No Activity generation, cancellation flag, app attempt, or new-owner comparison occurs in this closure. It can enqueue the old trip start after B has started on the same guidance. The later g trip check can discard B's result after A has reset the current trip; it does not guard n2.e's earlier replacement. **B/D**

handleError is not an app completion sink: its pinned body selects dialogs using the old view's AppCompatActivity context, with listeners capturing view and sometimes error/trip; some branches provide retry/safety choices. It does not establish that an error is a terminal, no-more-effects acknowledgment to ASRA. No precise start failure callback handle is returned by guideNewDestinations. **B/E**

### Retention beyond the six slots

INIT also installs `KNNaviView$q(this)` into shared guidance.judgeOverSpeedAlert @350–362. q retains the exact view and reads its settings. This is an additional SDK-to-view-to-Activity retention path. Its setter is non-null and performs a null check; clearing it cannot be assumed equivalent to nulling the six delegates. Base dealloc does not reset that function field V. A future detach audit must compare ownership of this attachment too and cannot declare collection after six null writes. **B/D**

The retained objects are: six delegates; view's guidance/trip; n2.e's exact old view/trip (and consequently Activity context); r's trip/guidance/options; r$a's guidance/trip; g's guidance/trip/error/routes; main Runnable's selected delegate/guidance/routes/error as applicable; voice lambdas' delegate/guidance/voice; q's old view; error-dialog listeners' captures. Weakening the app host reference does not weaken these vendor captures. **B/D**

## Terminal signals, cancellation, recreation and reinit

Candidate start success is **app observed the exact attempt start**, not SDK idle. To accept started, future policy needs an immutable attempt association, exact SDK lineage/guidance/trip/attachment, exclusive pending start, and no prior unresolved start that can emit the callback. A callback carrying only shared guidance plus a fresh read of guidance.trip cannot itself establish its origin. Example: old start posts callback, actor replaces current trip, main callback then reads the replacement trip. A mutable process proxy can credit B with A's callback. A per-generation proxy rejects captured old A callbacks but cannot identify an old event that looks up the new B slot. **B/D**

Under a future proved exclusive-attempt contract, accepted started may complete the start obligation after adapter claim/reducer/handler/queue settlement; ongoing guidance remains separately owned. That complete production contract is **not yet established** here. A fresh source observation association alone is insufficient. **D/E**

Known local failure before SDK entry can be terminal for the local attempt, after owned cleanup. Any synchronous throw at/after possible escape stays uncertain; runCatching is not rollback. INIT's route error is observable on some paths, but also used for ordinary rerouting and lacks exact immutable attempt ID/drain semantics. NEW_DESTINATION's internal route error can enter UI/dialog handling without an ASRA terminal response. Missing started, dropped main post, mismatch, or empty routes cannot be turned into success/failure by timeout, lifecycle, polling, or manual step retirement. **A/B/D/E**

| API/action | Available semantics and limitation |
|---|---|
| Six setter nulls | B accepts null; detach references only, not queued callbacks or internal route/start work. |
| guidance.stop | C ends guidance/voice, not safety. B queues `KNDriveGuidance$s`, resets state/trip/GPS/flags and requests certification change. No returned cancel/drain handle; no proof that n2.e cannot later restart. |
| view.guideCancel / guidance.cancelRoute | C switches guidance to safety. B view$g calls cancelRoute; guidance$a runs on actor, switches state, clears trip/route flags and starts certification work. Not cancellation of pending NEW_DESTINATION. |
| View onDetachedFromWindow | B component cleanup; simulation-only stop branch. No full shared-guidance detach/route-cancel acknowledgment. |
| Per-start cancel / route-request drain | E: no public handle established on the inspected start APIs. Do not infer absence of every internal cancellation facility from this bounded inspection. |
| SDK KNSDKRelease | B invokes guidance.stop then dealloc, clears manager guidance and manager fields and global resources; async cleanup remains. C release exists. Process-global/destructive; not ordinary Activity cleanup or synchronous quiescence evidence. |
| handleWillTerminate | B performs termination bookkeeping/persistence paths; not an exact pending-start terminal sink. Application hook is not Activity handover. |

After A destroy, future app ingress may reject A view/UI/audio forwarding and do only exact-A accounting if independently authoritative evidence exists. This does not prevent n2.e from touching its captured view or shared guidance. A replacement B cannot merely overwrite delegates and begin navigation. Active START_OBSERVED differs from pending ESCAPED, but both need ownership continuity evidence before handover. Existing route-display branches and documented last-route restoration are positive evidence; complete safe A-to-B reattachment is **NOT PROVEN**. Global stop-before-reattach is also **NOT PROVEN** because stop submission is not a drain barrier. **B/C/D/E**

SDK release can remove the manager's object while old closures retain it. Repeated initialization behavior and all old callback/continuation survival paths are not fully established as a migration contract. D155's lineage boundary still applies: old trip/guidance/attempt authority must not survive reinit by assumption. A new SDK initialization success alone does not authorize clearing prior uncertainty. Process death ends this in-memory scope, but is not a callback/settlement success nor a durable once guarantee. No forced reset/process restart strategy is selected. **A/B/D/E**

## Required evidence matrix

| Object/API | Current ASRA source use (A) | Pinned static fact (B) | Official contract (C) | Object retained | Escape? | Terminal signal? | Cancel/detach? | A-to-B hazard | Bounded future policy (D) | UNKNOWN (E) |
|---|---|---|---|---|---|---|---|---|---|---|
| shared KNGuidance | Ordinary shared lookup | Lazy KNDriveGuidance in SDK manager | One shared guidance | Trip, slots, state, q | Actor/GPS/route work | No global idle acknowledgment | stop/release exist | Old trip overwrites B | Exclusive SDK/guidance epoch | Safe reuse/drain |
| Six slots | M3227–3232 = Activity | Strong g–l; nullable annotated getters/setters | Five nullable rows; delegate interfaces | Activity/proxy; captured delegates | Queued callbacks | None | Null/overwrite, identity getters | Captured A or new B receives old event | Main serialized compare-detach and guarded epoch | Universal flush not established |
| KNNaviView | Created with Activity; captured ordinary view | Strong guidance/trip; q and n2.e | UI forwarding/init APIs | Activity context | Yes | None for detach | Window/component cleanup | Old view retained/mutated | Exact attachment ownership | Complete view release/reattach |
| initWithGuidance | INIT branch M3261 | Stores state; real actor start+route | Start UI guidance | View/trip/guidance/options | Yes on start branch | started candidate; route error conditional | No attempt handle | Old queued start/callback | Record before entry, await exact evidence | Exact terminal/drain boundary |
| guideNewDestinations | M3255 safety-after-cancel | n2.e routes, later starts/updates old view | New guidance from safety | View/trip; later actor captures | Yes | No direct public completion | No exact cancel established | A continuation replaces B | No reuse while unresolved | Exact terminal/drain boundary |
| guidanceGuideStarted | Bridge forwards before false check | g posts captured delegate+mutable guidance | Guidance started event | Delegate/guidance/routes | Main queued | App start observation only if attributable | Slot clear does not remove post | Old callback credited to B | Claim once before reducer/forward | Immutable per-attempt provenance |
| guidanceGuideEnded | Bridge forwards/reset | Callback signature has guidance only | Guidance end event | Guidance/delegate | Callback queued paths | Active lifecycle; not universal start drain | Not a cancellation receipt | A end resets B | Exact active-owner guard | Pending-start drain meaning |
| SDK reinit/release | Observation reset; Application install | Release queues cleanup, drops manager | Init/release APIs | Old closures may retain old objects | Yes | No exposed full drain here | Global release | Cross-lineage stale work | Invalidate authority, retain uncertainty | Survival/migration/drain |

## Required schedules

“Unsafe” denotes a concrete permitted static interleaving or insufficient proposed strategy, not a runtime-reproduced failure. No schedule was executed. **A/B/D**

| Schedule | Verdict | Why / required response |
|---|---|---|
| A INIT then destroy before started | Unsafe with current forwarding | Actor and queued started outlive host; suppress app effects, keep unresolved attempt. |
| A NEW_DESTINATION then destroy before route completion | Unsafe | n2.e strongly retains and mutates old view/context; may start shared guidance. |
| A NEW_DESTINATION then B installs slots | Unsafe | n2.e can start A trip; subsequent actor reads B slot. |
| A active, A destroy, B create | UNKNOWN safe handover | Active-display branch exists, but detach/late-event ownership and old attachment closure are unproved. |
| B starts, then old A continuation completes | Unsafe | n2.e enqueues A start after B; current trip replaced, B route callback may be discarded. |
| SDK reinit during A ownership | UNKNOWN survival; unauthorized | Old lineage invalid; no terminal acknowledgment implied. |
| A callback after B attachment | Unsafe with overwrite alone | Captured A still invoked; delivery-time lookup may instead invoke B with old payload. |
| Started missing forever | Must remain blocked | No timeout/fabricated success; both new legacy starts and B experiment admission blocked under proposed policy. |
| Synchronous throw proved before escape | Safe local failure only | Exact owned cleanup may settle; proof must exclude vendor submission. Ambiguous throw is uncertain. |
| Callback after host invalidation | Unsafe current path; future stale no-op | Guard before observation/view/audio; exact accounting only if separately proved. SDK effects remain independent. |
| A destroy clear runs after B install | Unsafe unconditional clear | Compare exact slot and owner epoch; never clear/stop B. |
| Stop returns, then pending n2.e succeeds | Unsafe as cancellation strategy | stop has no fence in n2.e; later start is possible. |
| A started Runnable queued; shared trip becomes B before delivery | Unsafe mutable-trip attribution | Current trip is not callback-origin identity; do not settle B from this event. |
| Six slots cleared, old q retained | Insufficient release | Shared over-speed function still retains old view. |

## Smallest conceptual ownership contract, not implementation

Direct MainActivity delegate acceptable for the required recreation contract: **NO**. Non-Activity proxy/bridge required: **YES**, but not sufficient alone. Mutable process proxy safe: **NO** without exact immutable attempt/event correlation. Per-host-generation proxy sufficient: **NO** because SDK can route old work through current slots and mutate shared guidance before delivery. A proxy must never strongly capture Activity/view/observation closures; weak/detachable host resolution must be guarded afresh on every callback. Voice stale handling must not default to permission to mutate/play; false is the conservative proposed response, separate from adapter staged false. **A/B/D**

Exact conceptual attempt token required: **YES**. Bind SDK initialization lineage, exact shared guidance, exact KNTrip under D155, exact root, launch claim, host generation, view attachment and INIT/NEW_DESTINATION mode. No SDK object copying/retargeting across lineages. PREPARED → ENTERING → ESCAPED is a useful local evidence distinction; START_OBSERVED requires valid attribution, FAILED_LOCAL requires proved pre-escape failure, and uncertainty is sticky. Host abandonment never cancels SDK work. ENDED belongs to the ongoing guidance owner, not a replacement for missing start evidence. These are proposed identity/evidence requirements, not a complete new core design. **D**

One serialized guidance-owner epoch must control installation, detach and any future transition. Per-attempt accounting and active-guidance ownership have different lifetimes. After exact accepted start, active ownership must outlive root completion for location/route/safety/voice/end handling. Do not retain a completed root forever solely as a delegate owner, nor release the host generation just because one root finishes. Safe B reattachment would require same guidance/trip/SDK lineage, no unresolved old start, validated B host, controlled slots/attachment including q, supported restore behavior, and stale-event rejection. Those conditions are not all proved. **D/E**

Fail-closed interim boundary: once an escaped or active ownership interval loses its host attachment without a proved transfer/drain, keep ownership unresolved and forbid new guidance-owner acquisition in that process. This affects ordinary legacy starts too; only blocking experimental B leaves the concrete A-overwrites-B defect. It does not instruct stopping navigation during ordinary pause/recreation, promise UI liveness, or authorize production changes. Generic reinit does not automatically release this block. **D**

## Root accounting and TerminalTail

Existing T.AsyncStep/ResponseSink can represent delayed evidence: normal submission return does not finish the step. It needs accepted ingress, handler return, normal submission return, and queue return/execution; throw preserves uncertainty. P.ORDINARY_GUIDANCE_EFFECT permits no child steps. Therefore **root accounting can represent an outstanding escaped start: YES**, without changing adapter mechanics. It cannot manufacture an exact vendor terminal event or represent the entire ongoing guidance lifetime as a completed root. **A/D**

Future ORDINARY_GUIDANCE_EFFECT must not respond successfully merely after INIT/NEW_DESTINATION returns. It remains outstanding through escape until a supported exact start observation or exact local/failure terminal path is accepted; absent or ambiguous evidence stays live/uncertain. ResponseSink must not be fed a fabricated synchronous OK. Root finish and TerminalTail are forbidden while that obligation remains. This preserves D145/D152 placement constraints and D153 notification semantics. **A/D**

Required future ordering: raw callback → nonmutating exact owner/attempt/lineage checks → adapter ingress claim → accepted reducer association/observation → separately validated current-host forwarding/UI/audio → tracked handler/queue completion. Duplicate claim fails before any reducer effect. Host-invalid exact evidence may only settle exact old accounting where its meaning is independently supported; it cannot touch B. Current observation bridge requires placement/ordering change before wiring, but none is made here. **D**

Capture-only TerminalTail remains compatible: it reports exact root completion after coordinator settlement, cannot settle the missing effect, release process active-guidance ownership, issue readiness/permit, or establish SDK idle. If start accounting eventually settles while guidance stays active, another explicit ownership/quiescence barrier is required before B reservation; the current coordinator does not gain such a barrier from a completed root. No second coordinator or SDK-free core is selected before terminal semantics are settled. Same-adapter exact lineage and staged null/false NON-AUTHORITATIVE contracts remain unchanged. **A/D**

## Decision and exactly one successor

Concrete blocker remains **YES**. Cancellation proven **NO**. SDK reinit survival established **NO**. Safe active A-to-B reattach proven **NO**. Active ownership outlives root **YES**. These conclusions concern evidence, not an assertion that every SDK restoration path is intrinsically impossible.

**NEXT EXACT TASK: D-162 — PENDING GUIDANCE-START EXACT TERMINAL / DRAIN BOUNDARY — STATIC EVIDENCE AUDIT ONLY (GPT-6 Astra / Medium).**

One question only: can an app-visible event or supported cancellation acknowledgment prove that one pending INIT/NEW_DESTINATION attempt can no longer mutate shared guidance or its old attachment, permitting ownership reuse? Trace the exact pinned KNTrip.routeWithPriority completion/cancellation chain into n2.e, KNDriveGuidance$r/$r$a/g, main delivery and error-dialog retry continuations. D161 established the front-end escape and counterexamples; do not repeat delegate/source/host-guard implementation audits. The missing fact is the release boundary, not whether slots are nullable.

Minimum evidence: pinned method/offset chain covering success, error, empty/missing callback, retry and stop/cancel interleavings; callback cardinality and provenance; whether a supposed acknowledgment precedes or follows all possible old start/view mutations; immutable operation identity or a proved exclusive-attempt boundary. If none exists, explicitly record that result and keep the no-reuse boundary. Do not invent timeout, force release, new SDK version, behavioral characterization, or production authority. This is smaller than implementing an ownership core with an undefined terminal reducer or repeating the three-site placement audit. No implementation, tests/build/CI, wiring, SDK/provider/device execution, B/readiness/permit, S/Fuel/AWS/secrets/quota/version changes.

## Preserved evidence and product status

D159 exact implementation/test head `2c2ee41c870723722971eacec22f2ad8600969fe`; historical run `36140188953`, job `108087831645`: Model 479/479 PASS, 0 FAIL; Android full unit PASS; Debug build PASS; artifact upload FAIL — storage quota; overall workflow FAILURE.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

D161 adds/runs no tests. Relevant 464; Android @Test 509; unrelated Fuel 45; host focused 40 (30 prior +10 D159). These are preserved D159 evidence, not D161 execution results.

Product host caller 0; product adapter caller 0; MainActivity integration refs 0; KNApplication host/adapter refs 0; production readiness issuer 0; production B permit issuer 0. Factory expressions legacy MainActivity 3 + dormant B bridge 1 =4. App-wide once OPEN / NOT ENFORCED. SDK idle NOT PROVEN. Real-call authorization NO. G6-ACTIVE OPEN; G6-EXEC OPEN. planning_dispatch=false; Fuel OFF. Version 0.5.21/code50. Current/synthetic S and physical SDK evidence are not next.

Documentation only; after committing the four docs and revalidating remote main, STOP.
