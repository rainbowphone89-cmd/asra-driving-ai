# PHASE 5 G6 D261 — SDK session/process boundary feasibility

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / High. Static architecture evidence only.

## 1. Decision and scope

**Boundary verdict B / CONDITIONAL. New-session destination change CONDITIONAL. Semantic delta MAJOR DELTA.**

Single deep candidate: **actual termination of the Android process hosting the old navigation work, followed by ordinary launch in a genuinely fresh process**. Actual death is the boundary; Activity/task recreation, release return, a new PID observation alone, or an app marker is not substituted for it. No termination/relaunch mechanism is selected or designed.

A — old-work exclusion: **SUPPORTED + BOUNDED for work and private memory confined to the actually dead process; CONDITIONAL for complete externally mediated effects/reentry**.
B — new-session reentry: **ordinary fresh-process SDK startup supported bounded; exact destination-change resume CONDITIONAL**. A and B are separate propositions. Neither a complete restart workflow nor all ten acceptance conditions is closed.

NEW current in-process path remains BLOCKED. INIT remains D252 READY bounded. Direct implementation blocker YES; smaller prerequisite YES. D259 same-G and D260 independent fresh-G in-process candidates remain REJECTED; no same-G restart, caller-constructed G or second sharedGuidance call is revived.

Starting remote main verified exactly `fdc87ad7df85da2c05e9262434bced2d24eabae0` before other repository reads/changes. MASTER → PHASE → CURRENT_HANDOFF → D260 → D259 read in order. No post-pin/branch/unreachable D261 searched or reused. No broad W/G writer re-audit. Current tree has no AGENTS.md.

## 2. Evidence, provenance and limits

Exact existing `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02` AAR rehashed in this task before static inspection:
- File: /workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar
- Actual length: **31,732,161 bytes**
- Independently calculated SHA-256: **685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f**
- Expected SHA-256: same exact value; **MATCH**.
- classes.jar byte-equal the existing d256-static/classes.jar; reused static index has 2,341 class entries. No new acquisition claim.
- Only bytes/disassembly text read; no vendor class loaded or invoked. PCs below are bytecode offsets, not runtime traces. Class prefix is com.kakaomobility.knsdk unless otherwise stated.

Current repository evidence at the starting SHA:
- app/android/app/src/main/AndroidManifest.xml, full.
- app/android/app/src/main/kotlin/com/rainbowphone89/asra/KNApplication.kt, full.
- MainActivity.kt only SDK startup, lifecycle/process sections and bounded external/reentry symbol searches.
- location/DeviceLocationController.kt only to resolve the observed external OS location producer.
- D260 §§5–9 and D259 exclusion conclusions inherited; no historical alternatives reopened.

Official sources inspected on 2026-09-29:
- A1 [Android processes and threads](https://developer.android.com/guide/components/processes-and-threads): default process, component process attributes, process shutdown and IPC.
- A2 [Android Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle): Activity versus process destruction and state restoration.
- A3 [Application reference](https://developer.android.com/reference/android/app/Application): startup and onTerminate limitations.
- A4 [PendingIntent reference](https://developer.android.com/reference/android/app/PendingIntent): system-held token survives creator-process death.
- A5 [Saving UI state](https://developer.android.com/topic/libraries/architecture/saving-states): memory versus saved state versus persistent storage.
- A6 [Process reference](https://developer.android.com/reference/android/os/Process): public process-termination capability, not a relaunch workflow.
- K1 [KNSDK reference](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html): install/initialize, single shared guidance/GPS/connection, persistence notice and release.
- K2 [UI SDK startup guide](https://developers.kakaomobility.com/guide/android-ui/start.html).
- K3 [UI SDK driving guide](https://developers.kakaomobility.com/guide/android-ui/driving): ordinary trip/options/delegate/INIT composition.

Live SDK documentation is not an exact-version snapshot; pinned descriptors control binary facts where signatures differ. Two guessed getting-started URLs failed retrieval; the linked official start.html was then retrieved. No unofficial blog establishes a process guarantee. Merged transitive manifests, dependency binaries and external/native implementations were not acquired or built: those boundaries remain OPEN, not absent.

## 3. Current Android process topology

| Question | Current evidence and bounded result |
| --- | --- |
| Application | .KNApplication; onCreate calls super and KNSDK.install(this, filesDir/knsdk) |
| MainActivity | .MainActivity, exported MAIN/LAUNCHER, portrait; no android:process |
| Application process override | None in app manifest |
| App services/providers/receivers | None declared in this app manifest; therefore no app-declared background/persistent service or component process override |
| SDK AAR manifest | Package com.kakaomobility.knsdk, minSdk26, permissions/features; no application/service/provider/receiver/process declaration |
| Current topology conclusion | App-owned declared components use the default single app process; no dedicated navigation process configured |
| Transitive/runtime topology | No merged manifest/build inspected; dependency services or remote native components not proven absent |
| External services already visible | Manifest queries for speech RecognitionService and TTS_SERVICE; MainActivity initializes speech/TTS/audio infrastructure |
| Storage lifetime | SDK filesDir root survives normal process death; allowBackup=false does not make local files ephemeral |

KNApplication.onTerminate calls KNSDK.handleWillTerminate. A3 says production process termination does not call onTerminate. Therefore this override is neither a reliable last-chance intent save nor a death/join receipt.

MainActivity.onCreate@1522 builds UI/location/TTS and starts SDK initialization when permission exists. Lifecycle@1541–1614 forwards foreground/active/background and map resume/pause; onStop stops app location; onDestroy cancels/destroys speech and stops/shuts down TTS. No KNSDKRelease call was found in this file. Local cleanup is not all SDK-work exclusion.

## 4. Six-family screen — only one deep candidate

| Family | Old-work exclusion strength | Supported reentry evidence | Decision |
| --- | --- | --- | --- |
| Activity recreation only | Insufficient: Application/SDK singleton and retained Handler/network/actor/W/G work can outlive Activity | Ordinary Activity/UI recreation exists, not isolated navigation session | Reject as boundary |
| W detach/recreate | Insufficient: detachment does not drain captured closures, request pool or singleton G | Fresh W creation supported; D259/D260 isolation absent | Reject |
| KNSDKRelease → same-process initialize | Partial cleanup, asynchronous release and retained refs; no covering join/epoch | APIs public; conditional fresh allocation in static path, no safe repeated-session contract established | Reject as proven safe boundary |
| Application/service lifecycle reset | No public same-process Application reset erases VM; stopping a service alone leaves other process work | Application startup belongs to actual process startup; no app service reset architecture exists | Reject nominal reset |
| Actual process death → fresh process launch | Strong for all work confined to dead process; external/storage effects separate | Ordinary SDK startup supported, request-resume/product transition unclosed | **Only deep candidate: CONDITIONAL** |
| Full task/activity relaunch without process death | Insufficient: task stack and process lifetime differ | Ordinary task/UI launch, same SDK may remain | Reject |

Activity destruction ≠ process death; Application callback replay ≠ reset; release return ≠ async join; detach ≠ queue drain; task relaunch ≠ VM restart. These follow Android lifetime distinctions plus inherited concrete D259/D260 retained-work/global-state evidence.

## 5. Pinned SDK lifecycle and same-process release

SDK is a Kotlin singleton with process-local initialization state and shared managers, not an Activity-scoped session factory. Disk and remote resources are not necessarily process-local. initialize is stateful rather than documented as exactly-once-per-process: already Initialized posts completion without a new guidance manager; NotInitialized enters initialization; successful work installs a manager. This does not support arbitrary repeated isolated sessions.

| Resource/operation | Exact bounded evidence |
| --- | --- |
| Initialization manager | KNBaseSDK$c$a.a(error) creates b0.a@543–548 and installs@552; inherited D260 |
| sharedGuidance | Requires Initialized and manager; returns manager.a, lazily allocating SDK-owned KNDriveGuidance for empty cache |
| Release signature | KNBaseSDK.KNSDKRelease(): Unit; no completion callback/returned join or retirement token |
| Connection | release@64 calls KNConnection.dealloc; nulls SDK.m@70 |
| Guidance/sound | drive stop@91; sound-container release@113; drive dealloc@126; caches a/b cleared@132/136; SDK manager l cleared@144 |
| Other managers | SDK k/p/h nulled@148/152/156; map/cache references cleared in following path |
| GPS | LocationManager.removeUpdates@248; location helper cleanup@266/284; GPS-list cleanup coroutines launched@328/362/396/430 and Jobs discarded@331/365/399/433; Timer.cancel/purge@449/455 |
| GPS coroutine detail | g.a/b/c/d and nested helpers submit cleanup of GPS e/g/h/f lists; inner Deferred await/channel close is local to that work, not a caller-visible release join |
| SDK reset state | NotInitialized assigned@696, return@699 |
| Globals/retained refs | Kotlin object/static request pool, dispatcher, main lane and externally retained W/G references are not replaced merely by nulling manager fields |

Narrow connection follow-through: KNConnection.dealloc submits KNConnection$b through z.r.a(Function0); z.r launches a coroutine and discards Job@46. Its eventual c() stop interrupts threads@23/64 and cancels TimerTasks/Timer@87/106/141/160/179. With connection id/delegate present it can itself post a main Handler notification@248. These are genuine partial cleanup operations, not synchronous transitive quiescence.

No direct comprehensive HTTP-request cancellation, all-Handler removal, global coroutine cancel-and-join or retained-W/Gold epoch invalidation is exposed by release. D259 request-pool/cancellation/local result guards remain bounded; they do not cover every delayed producer. The inspected release path has no explicit old-reference generation rejection. Native synchronous destruction/full closure remains UNRESOLVED. Thus release return can precede cleanup and retained callbacks; it cannot certify all-old-work exclusion.

K1 documents release and initialize separately, without an all-work completion or repeat-release/reinitialize isolation guarantee in the inspected material. NotInitialized plus a later successful initialize can yield another Java allocation; this is not the supported replacement-session contract demanded here. Same-process release/reinit is not approved.

## 6. Deep candidate A — actual process death

Boundary premise: the entire actual Android process containing old navigation Java/native work has ceased to exist, and later startup executes in a fresh address space. No grace period/timeout/Activity callback is a substitute; no issuance mechanism is designed.

Android A1/A2 establish process destruction separately from component recreation. Applying that documented boundary to the observed in-process SDK architecture yields these bounded inferences:

| Old work/storage | After actual hosting-process death |
| --- | --- |
| Java heap: Wold, Gold, n2/e, dialogs/listeners, retries, old trip, proxy/FIRST/C | Old object instances cannot execute or be dereferenced by the new VM |
| Threads, Looper/Handler queue | Dead process has no executing thread to dispatch old Runnable objects |
| Coroutine/actor/Deferred and SDK static managers | Process-local continuations, queues and singleton instances do not transfer into fresh process |
| In-process Retrofit/network callbacks/request pool | Captured old callback objects disappear; ordinary later response cannot invoke that dead Java object or automatically attach to a newly allocated callback |
| GPS/sound callback objects | Old local receivers/callback instances disappear; external location/audio service state is a separate question |
| Private in-process native memory/threads | Same process boundary removes private execution and memory; no old pointer identity is usable in the new process |
| Shared memory/kernel/remote resources/files | Not covered by private-memory disappearance; cleanup, persistence and redelivery require their own contracts |

These are architecture inferences, not a claim that Android documents the SDK's n2/e by name. Process death is not rollback: an HTTP request may already have reached a server; audio may already be submitted; storage may already have been written. No universal server cancellation or immediate external sound-silence guarantee follows.

## 7. External producers, persistent state and old-result reentry

A bounded scan of all indexed exact classes.jar method lines covered PendingIntent, AlarmManager, WorkManager, JobScheduler, bind/start/foreground-service, NotificationManager, registerReceiver and unfinished-trip symbols. It is not full transitive/native closure.

| Producer/family | Positive finding or explicit limit |
| --- | --- |
| OS location | Current DeviceLocationController uses LocationManager, last-known GPS/network/passive cache, requestLocationUpdates and local Handler timeout. cleanup removes updates and timeout; OS service itself survives app memory death |
| Speech/TTS/audio | App queries and initializes platform services; local onDestroy cleanup exists but is not guaranteed on process death. Exact remote cancellation/redelivery behavior not proved here |
| SDK OS broadcasts | KNSoundPlayer static initialization registers PHONE_STATE@81. e0.a, n.a and KNMapControlManager.startKpiLogging read/register BATTERY_CHANGED paths. External state can be observed again by newly created code |
| PendingIntent | SDK h.a location-settings result helpers extract ResolvableApiException.getResolution@72 and put token into Google Status@82. This is observed settings-resolution plumbing, not evidence of a navigation relaunch alarm |
| Alarms/work/jobs/notification restart | No direct matching AlarmManager/WorkManager/JobScheduler/NotificationManager/startService/bindService calls in scoped exact classes.jar scan or selected app lifecycle source. Absence across merged dependencies/runtime is **not proved** |
| SDK-owned remote process / external native daemon | No component/process declared by exact AAR; transitive location/map/native and remote implementations **OPEN/UNRESOLVED** |
| Outstanding HTTP / server response | Server work can outlive client. No automatic old in-memory callback migration; persisted/result redelivery or shared backend state is not ruled out transitively |
| Native handles | Old private pointer does not survive; a numeric value or remote identifier may be reused. No supported cross-process native session-generation guarantee established |
| Persistent queues/storage | SDK root is durable and a concrete unfinished-trip load path exists below. No general absence of disk queues claimed |

A4 explicitly makes PendingIntent a surviving system token. A5 distinguishes local persistent values from memory/saved UI state. Accordingly a fresh process is not a clean external-state certificate.

### Concrete pinned unfinished-trip rehydration

KNBaseSDK$c$a$e.invoke creates/sets connection and API manager, then invokes access$loadUnfinishedTrip@95 before its following inner-completion notification@115. The bridge calls KNBaseSDK.b().

b() obtains a path under KNGetRootDir, checks file existence@24, reads bytes@38, and requires nonempty data plus SDK delegate d non-null@58–61 for reconstruction. It decodes using certification-related helper z.g, reads priority@119 and avoid integer@188, creates a **new** KNTrip@192–201 and calls deSerialize@204. If successful, it posts a new main Handler Runnable@233 carrying SDK/trip/priority/options. It then attempts file deletion@238; delete return is discarded. Failures/exception branches are not a certified transactional consume rule.

The Runnable target KNBaseSDK.a(SDK,Trip,Priority,int) dynamically reads current SDK delegate@22 and calls knsdkFoundUnfinishedTrip@34 if non-null. This is **new-process code consuming old persisted data**, not an old Java closure surviving death. It is not an unconditional auto-start: delegate presence, decode and deserialize branches matter, and no start is in this target.

No KNSDKDelegate/unfinished-trip handler or assignment was found in the inspected MainActivity/KNApplication startup sources. Thus this audit does not assert that ASRA currently resumes that saved trip. The positive SDK capability nevertheless prevents equating fresh heap with absence of old-data ingress. K1's handleWillTerminate persistence description and D260 static termination-save path corroborate the seam; production onTerminate is not a reliable way to create the file.

No public authenticated mapping from such restored data to the newly requested destination generation was established. SDK's internal serialization is not authorization to persist raw app KNTrip or reuse old object identity. No private file deletion/reset workaround is proposed.

## 8. Deep candidate B — supported fresh-process startup versus resume

Ordinary launch is supported bounded by K1/K2/K3 and current source, provided normal prerequisites succeed:
1. Android starts fresh Application; KNApplication.onCreate installs SDK with application context and persistent root.
2. MainActivity requests/checks fine-location permission and calls initializeWithAppKey@2408 onward. Source references BuildConfig credentials only; no secret values read. Success completion sets sdkInitialized and attaches the map view; network/permission/configuration failure remains possible.
3. Fresh initialized manager permits normal sharedGuidance acquisition. It is the new process's SDK-owned single G, not a manually constructed second session.
4. attachNavigationViewSafely@2455 onward constructs KNNaviView(this), installs it in canvas and resumes map. Current startup explicitly displays map-ready/navigation-not-started; it does not restore exact destination intent.
5. K3 supports ordinary SDK-created trip, requested options, six delegates and W.initWithGuidance binding. This is lifecycle support, not proof that the current app already performs an authorized resumed operation.

Current foreground/background/map forwarding is present. Location has to be reacquired or validated against allowed freshness; permissions must be checked again, not necessarily reprompted. New callbacks/delegates/proxy/FIRST require new identities and downstream app ownership prerequisites. Current startup has no demonstrated durable request-restore contract.

No fresh-process special release-before-init rule was found in these ordinary startup documents. This does not document product-controlled self-kill/relaunch as a destination-change workflow or secondary-process SDK support. Supported SDK startup is not guaranteed immediate availability, successful route creation, or exact semantic continuation.

## 9. Required persistent intent values — identification only

| Value requirement | Why live-memory retention is insufficient |
| --- | --- |
| Request id/generation and schema/version | Distinguish latest requested intent from stale restored/duplicate requests |
| Destination identity and name | Preserve exact selected target, not only display text |
| Coordinates and coordinate-system meaning | Prevent silent coordinate conversion/target drift |
| Requested route priority | Preserve exact requested enum/value, not a fresh-process default |
| Requested avoid options | Preserve full intended option value/bit set |
| Navigation mode | Avoid drive/simulation or other mode substitution |
| Ordered waypoint set where relevant | Preserve order/identity/coordinates; no mutation authorized |
| Relevant route/vehicle/context values and start policy | Identify request inputs needed for reconstruction; current location versus original start requires explicit meaning |

These are requirements, not a chosen storage format, schema implementation or commit/replay protocol. Durable, complete recording before a controlled boundary and rules for supersession, cancellation, duplicate/recovery and stale SDK data remain to be designed. onTerminate and a Bundle alone do not prove that contract.

**Raw KNTrip, KNGuidance, KNNaviView, callback, C token, H/O/V or proxy object identity is not persisted/reused.** They must be newly created or newly issued within a future authorized lifecycle. Internal SDK deSerialize creating another KNTrip does not preserve the original Java identity.

## 10. Exact-trip and UX semantics

Exact pre-boundary Tnew Java identity cannot cross actual process death. At best a future approved contract can require a newly reconstructed trip from the same exact destination/options/waypoint intent. That explicitly changes the current requirement; it is not silently equivalent and is not approved here.

Traffic/time/current position and service context may change during restart/reconstruction, so route geometry, ETA, route selection and start context may differ despite equal requested input values. Even SDK-restored serialized data is a new object with its own freshness/authority questions.

Semantic class: **MAJOR DELTA**. Expected observable differences include navigation/voice interruption, map/UI reload or blank interval, app relaunch, location/permission checks, route recalculation and UI restoration. Duration/success are unmeasured. This is not a claim that the product delta is acceptable; no product approval was made.

For the unchanged strict exact-Tnew identity requirement, process-boundary preservation is impossible. The new-session candidate is CONDITIONAL on an explicit changed semantic contract and all remaining safety/support prerequisites, not an implementation route for current NEW.

## 11. Termination capability, dedicated process and ownership limits

A6 exposes killProcess as a platform capability subject to process permissions. A1 documents system death and component android:process/IPC capabilities. Neither supplies an automatic user-facing relaunch contract. Task recreation can reuse a process. System death is not a deterministic product transition. Calling Application.onCreate manually is not supported VM reset.

No self-kill/relaunch sequence, service split, manifest setting or dedicated navigation-process architecture was selected or designed. Android supports separate component processes, but the examined Kakao docs do not establish SDK secondary-process/multiprocess initialization and storage/resource coexistence support. Current SDK public model is one shared guidance; do not infer a second isolated session from Android capability.

Old in-memory consumed C and old proxy/FIRST closures die with their process. **Production C remains UNKNOWN_BASELINE in the fresh process policy** until clean issuance is separately proved. Memory disappearance does not grant C FREE, no-reuse enforcement, H/O/V publication or six-proxy ownership.

Old in-process callback cannot directly reach a newly allocated FIRST/proxy. Process identity separates heaps, not persisted request meaning: a new callback reconstructed from an old external event can still be stale. The observed unfinished-trip seam and unresolved external producers require provenance/generation handling before any clean baseline claim. No C/FIRST redesign performed.

## 12. Acceptance matrix and final disposition

| Required condition | Finding |
| --- | --- |
| 1. No old work effect | Closed only for actually dead in-process execution; external/persistent effects CONDITIONAL |
| 2. Exact boundary | Actual hosting-process termination defined; supported product-controlled transition/receipt not selected |
| 3. New supported initialization | Ordinary launch YES bounded by successful prerequisites |
| 4. No old live objects | Required and achievable only by fresh allocation; not serialized raw identity |
| 5. Ordinary new W/G/trip | Public lifecycle exists; exact app resume/authority integration not done |
| 6. External stale reentry absent/rejected | OPEN: positive persistence/OS seams; no complete admission contract |
| 7. Exact intent preserved | Required value set identified; durable protocol not present/proved |
| 8. Semantic delta explicit | MAJOR DELTA; exact old Tnew identity lost |
| 9. Supported transition architecture | OPEN: Android capability and ordinary SDK startup do not prove product restart workflow |
| 10. No private hacks | None used or proposed |

Final **B / CONDITIONAL**, not A. New-session destination change **CONDITIONAL**, not technically approved. Current NEW **BLOCKED**; INIT **D252 READY bounded**. Direct implementation blocker **YES**; smaller prerequisite **YES**.

Earliest remaining work is one bounded transition-and-intent contract decision, before C clean issuance/lifecycle/FIRST implementation. It must fail closed if actual process transition, stale external/persisted ingress exclusion or semantic support cannot be justified. Native/transitive uncertainty is retained as an evidence obligation, not waved through by a design label.

## 13. Preservation and change accounting

D242/D245/D247/D250/D251 and R1–R5 **CLOSED bounded**.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle changes=0. Test/build/compile/CI/vendor/native/device executions=0. Static byte reading and official research only. No process kill, KNSDKRelease invocation, restart/relaunch/service/manifest/persistence/C/INIT/NEW/proxy/FIRST implementation, navigation/provider/Fuel/AWS/secret access or Kakao contact.

Exactly four docs-only changes: this D261 audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing histories retained byte-for-byte with latest prefixes. No AAR/disassembly/helper committed. Commit uses [skip ci]; final commit and remote main SHA reported after verification.

## 14. Exactly one NEXT EXACT TASK

**EXACT PRODUCT-CONTROLLED NAVIGATION PROCESS/SESSION TRANSITION AND PERSISTED DESTINATION-INTENT CONTRACT DESIGN ONLY**

Design only the selected actual-process-boundary transition and durable exact destination/options intent contract, including its supported lifecycle premise, persisted/OS/external stale-ingress admission obligations and explicit reconstructed-trip/MAJOR-DELTA decision. No automatic self-kill/relaunch or secondary-process support assumption; unresolved dependency/native support must remain blocking. Select no implementation until the contract can meet both old-effect exclusion and supported reentry.

This is one prerequisite, not a broad architecture re-audit or permission to implement process management, persistence, C issuance, INIT/NEW, proxy/FIRST or product wiring. No product semantic approval is implied.

Selected, **NOT STARTED**. STOP.
