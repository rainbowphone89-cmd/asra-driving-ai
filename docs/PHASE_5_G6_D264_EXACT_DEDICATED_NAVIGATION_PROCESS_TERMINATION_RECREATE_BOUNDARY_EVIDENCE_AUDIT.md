# PHASE 5 G6 D264 — Dedicated navigation-process termination/recreate boundary evidence

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / High. Official/static evidence only.

## 1. Decision and limits

**Overall D / UNRESOLVED. No dedicated-process implementation or product transition is approved.**

Android exposes useful primitives for a separate Activity process, remote-host death notification and later component startup. That is positive evidence beyond D263's time-based mechanism. However, it does not close the exact composition requested here: controller survives, receives old-process death evidence, then exclusively causes fresh SDK startup and visible navigation UI. Automatic recreation, controller visibility and SDK secondary-process support remain material gaps. Therefore neither A nor B with a claim that the entire Android sequence is already closed is justified. No explicit blanket SDK prohibition was found, so C is not asserted either.

| Separate result | Verdict and exact bound |
| --- | --- |
| Android dedicated-process boundary | CONDITIONAL as a composition; component process separation itself SUPPORTED |
| Actual death observation | SUPPORTED bounded for an exact, retained, remote Binder endpoint hosted in the identified old nav process |
| Fresh nav-process recreation | SUPPORTED bounded as component-start capability when that process is absent; exclusive controller ordering CONDITIONAL |
| Foreground navigation UI reentry | CONDITIONAL; automatic controller visibility after foreground nav death UNRESOLVED |
| P6 → death evidence → controller start → P7 | CONDITIONAL for controller-issued start; all-entry-point/automatic-start composition UNRESOLVED |
| KNSDK secondary-process initialization | UNRESOLVED |
| KNSDK same-root multiprocess safety | UNRESOLVED overall; concurrent ordinary SharedPreferences use has a concrete unsupported premise |
| Old-work process isolation | SUPPORTED bounded for execution/private memory confined to actually dead :nav; external/shared effects CONDITIONAL |
| Dedicated-process overall | **D / UNRESOLVED**, not APPROVABLE |
| NEW / INIT | BLOCKED / D252 READY bounded |
| Direct implementation blocker / smaller prerequisite | YES / YES |

D263 AlarmManager/PendingIntent candidate remains REJECTED. No delay-based restart is revived. D262 persisted-intent contract stays DESIGNABLE without redesign; full SDK/external ingress closure stays BLOCKED. PRODUCT SEMANTIC APPROVAL REQUIRED YES.

## 2. Authority, provenance and scope

Remote main checked first and matched **f05976a13855f8184df5677a0333f43575533285**. Read order: MASTER → PHASE → CURRENT_HANDOFF → relevant D263 → relevant D262 → relevant D261 → app Manifest → KNApplication → MainActivity startup/SDK attach/lifecycle/UI ownership only. No post-pin/branch/unreachable D264 searched, copied or reused. Current tree contains no AGENTS.md.

Current source:
- app/android/app/src/main/AndroidManifest.xml: .KNApplication, exported MAIN/LAUNCHER .MainActivity, no app Service/provider/receiver or android:process. App permissions only INTERNET, coarse/fine location and RECORD_AUDIO.
- KNApplication.kt: onCreate calls super then unconditionally KNSDK.install(this, "$filesDir/knsdk"); no role gate. onTerminate forwards handleWillTerminate.
- MainActivity.kt: class/delegate and ownership declarations 141–200; startup/lifecycle 1522–1617; SDK initialize/attachment 2408–2475.
- min26 / target36 / compile36 inherited from D263's exact current Gradle inspection; no build or configuration change. App topology is not a merged/transitive manifest closure.

Existing exact artifact independently rehashed before this task's bounded static inspection:
- Coordinate: com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02.
- File: /workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar.
- Byte count: **31,732,161**.
- SHA-256: **685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f**, matches expected.
- classes.jar is byte-equal to the existing d256-static/classes.jar backing the 2,341-class static index.
- Reused index only for install/process/storage/native-boundary questions. Read exact class constant-pool strings and AAR manifest as bytes. No vendor class loaded/executed; no new acquisition claim.
- A fresh javap invocation was unavailable (executable not found); no successful disassembler execution is claimed. Existing verified-byte static index and direct constant parsing supplied the scoped facts.
- D261 process isolation and unfinished-trip findings are explicitly inherited. D256–D260 W/G writer audit was not repeated.

## 3. Official evidence register

Public pages inspected on 2026-09-29. URLs establish the scoped contracts below, not a tested cross-device SDK certification.

| ID | Official source / scope |
| --- | --- |
| A1 | [Processes and threads](https://developer.android.com/guide/components/processes-and-threads): process assignment, existing-process reuse, UI thread, IPC |
| A2 | [Activity manifest](https://developer.android.com/guide/topics/manifest/activity-element) and [Service manifest](https://developer.android.com/guide/topics/manifest/service-element): android:process |
| A3 | [Application](https://developer.android.com/reference/android/app/Application): startup, getProcessName, onTerminate |
| A4 | [IBinder](https://developer.android.com/reference/android/os/IBinder): linkToDeath, already-dead registration, proxy lifetime |
| A5 | [IBinder.DeathRecipient](https://developer.android.com/reference/android/os/IBinder.DeathRecipient): host death notification and concurrent callback delivery |
| A6 | [ServiceConnection](https://developer.android.com/reference/android/content/ServiceConnection): disconnect, binding death, reconnection |
| A7 | [Bound services](https://developer.android.com/develop/background-work/services/bound-services) and [Service](https://developer.android.com/reference/android/app/Service): component lifetime, sticky restart |
| A8 | [Process](https://developer.android.com/reference/android/os/Process): own-process termination capability |
| A9 | [Tasks/back stack](https://developer.android.com/guide/components/activities/tasks-and-back-stack), [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle), [Activity](https://developer.android.com/reference/android/app/Activity): finish versus death, restoration |
| A10 | [Processes/app lifecycle](https://developer.android.com/guide/components/activities/process-lifecycle): controller killability and cached execution |
| A11 | [BAL](https://developer.android.com/guide/components/activities/secure-bal): actual visible-window eligibility |
| A12 | [AIDL](https://developer.android.com/develop/background-work/services/aidl), [Bundle](https://developer.android.com/reference/android/os/Bundle): marshalled values/IPC |
| A13 | [RemoteViews](https://developer.android.com/reference/android/widget/RemoteViews), [SurfaceControlViewHost](https://developer.android.com/reference/android/view/SurfaceControlViewHost): specialized remote UI, not raw View transfer |
| A14 | [Context](https://developer.android.com/reference/android/content/Context): filesDir and BIND_AUTO_CREATE |
| A15 | [SharedPreferences](https://developer.android.com/reference/android/content/SharedPreferences): multiprocess limitation |
| A16 | [ActivityManager](https://developer.android.com/reference/android/app/ActivityManager): process-list limits |
| A17 | [Application sandbox](https://source.android.com/docs/security/app-sandbox), [permissions](https://developer.android.com/guide/topics/permissions/overview): app UID/permission scope |
| K1 | [KNSDK UI reference](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html): install/root, initialization, shared managers, lifecycle |
| K2 | [UI SDK start](https://developers.kakaomobility.com/guide/android-ui/start.html): normal setup and Activity UI |
| K3 | [KNNaviView](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNNaviView.html): guidance/UI forwarding |
| K4 | [Driving setup](https://developers.kakaomobility.com/guide/android-ui/driving): ordinary trip/guidance startup |

Kakao-domain searches for KNSDK secondary/multi-process and Korean process wording did not establish explicit support or prohibition in the inspected official material. Unrelated search hits were discarded. Absence of a search hit is not proof that no vendor contract exists. Live Kakao signatures are not an exact-version snapshot; pinned bytes control exact binary findings. Direct Android View reference retrieval failed; A1/A12/A13 plus exact KNNaviView superclass supply the narrower ownership conclusion. Android17/future behavior is excluded.

## 4. Shape screen and the one candidate

| Shape | Screen | Disposition |
| --- | --- | --- |
| A: main UI controller + :nav Service hosting KNSDK | Separate worker process supported, but a remote live KNNaviView cannot be directly attached to main UI; a second main-process SDK would defeat confinement | Reject for current KNNaviView UI requirement |
| B: default-process controller Activity + dedicated :nav NavigationActivity owning W/SDK | View and SDK can remain co-located; controller is outside the terminated realm; remote liveness endpoint can be hosted in the nav realm | **Only deep candidate**, unresolved |
| C: move all current MainActivity to :nav + new default controller | Conceptually close to B, but manifest-only move leaves unconditional dual install and needs a new SDK-free controller anyway | Not independently deep-audited |
| D: other process shapes | No exact evidence requires another candidate | Not pursued |

Candidate B roles are architectural requirements, not component code:
- Default process: an SDK-free controller Activity, request/transition authority and SDK-free summaries; it must remain alive.
- :nav: dedicated NavigationActivity, its window/View tree, KNSDK install/initialization, W/G/trip/delegates/native local work and navigation audio/location lifecycle.
- Exact remote Binder liveness endpoint: owned/retained in that same :nav process; a nav-side bound control Service is a possible public component host for this evidence shape. Its mere existence does not make it a safe restart controller.
- No immortal/default-process service is assumed. No component or IPC schema created.

This candidate is absent from current source. Current MainActivity combines UI, search, speech/TTS, location, SDK/G/W, guidance delegates and dormant G6 authority. A real separation would need SDK-free controller responsibilities and local nav ownership/forwarding. Size of that refactor is not itself infeasibility, but changing one manifest attribute is insufficient.

## 5. Android process and View ownership

A1/A2 support an Activity and Service in a private colon-named app process, created when needed. A task is a logical Activity stack, not an address-space boundary. A2/A9 allow an Activity from another process to participate in navigation/task flows; a controller can be beneath it without sharing its heap.

Application instance and static/global state belong to each runtime process. Combined with A3 startup semantics, adding a second process with the same application class runs that process's KNApplication startup too. Therefore current code would invoke install in both controller and :nav, each with the same app filesDir root. A single Application class declaration is not one shared Application object across processes.

A1 requires UI work on the owning UI thread. Exact KNNaviView is a final subclass of androidx.constraintlayout.widget.ConstraintLayout. Current MainActivity constructs it with this Activity and attaches to that Activity's canvas. **A remote live KNNaviView is not a transferable local View child.** Binder transports values/proxies, not another VM's object address (A12). Even a serialized copy would not transfer its live window/renderer/context.

A13 RemoteViews supports a restricted set of layouts/widgets and excludes their arbitrary descendants; it is not this custom KNNaviView. SurfaceControlViewHost provides a SurfacePackage mechanism, not raw View transfer; no KNSDK-supported embedding contract was found. No surface embedding/hack design is pursued. **Main Activity + directly remote KNNaviView is rejected.** Dedicated NavigationActivity keeps the entire View/window realm together.

## 6. Initiation versus death evidence

A8 provides process kill capability subject to permissions, including own process/app-owned processes. A nav-side request to terminate its own process is technically within that capability. The request/IPC acknowledgement is not completion evidence. D264 selects no kill code, PID targeting recipe or System.exit workflow.

Activity.finish removes/finishes an Activity; Service.stopSelf/stopService ends service work according to its lifetime. Neither proves VM death while another component/thread remains. Application.onTerminate is not called on production process death (A3). Activity result, onDestroy, onStop, bind return and cleanup completion are not P6 receipts.

| Signal | Exact public distinction | D264 use |
| --- | --- | --- |
| Remote IBinder.linkToDeath / DeathRecipient | A4/A5 associate notification with the hosting remote process going away; local binders cannot supply independent death notification | Bounded actual-host-death evidence when endpoint/process identity and retained proxy are established |
| linkToDeath registration failure | A4 documents RemoteException when target process already died | Relevant only to the exact verified endpoint; arbitrary IPC exception is not interchangeable |
| onServiceDisconnected | A6 says connection lost, typically crash/kill; binding remains active and can reconnect | Not an exclusive process-death/retirement receipt |
| onBindingDied | A6 means binding cannot reconnect, e.g. package update | Not exact nav-process death |
| onNullBinding / unbind / service stop | Binding/service state | No process-death conclusion |
| Activity lifecycle/result | Component/UI state | No process-death conclusion |

The endpoint must be a genuine remote object hosted in the identified old :nav realm, not a controller-local Binder or proxy to a different service. Retaining the proxy matters; dropping all references unlinks the recipient. A4's method wording includes Binder disappearance “typically” on host death; this audit does not upgrade arbitrary endpoint loss, manually signalled callbacks or custom/native endpoint invalidation into proof that all components died. A5's host-process contract supports the standard, correctly associated remote-host case.

A5 permits death callbacks on Binder threads while other controller work runs. Receipt is not a controller queue drain: earlier IPC results already copied into controller memory can still execute. Source identity, nav epoch and existing D262 admission obligations remain necessary. No new synchronization implementation is designed.

## 7. Recreate ordering and races

The supported primitive composition is bounded: after evidence that the identified old host is gone, a live controller can issue an eligible explicit component start. If the target process is absent, Android creates it (A1/A2). New objects belong to a fresh realm. This is **not** a public promise that no other Android entry point can start the process first.

| Race/failure | Required distinction or remaining limit |
| --- | --- |
| Nav Activity finishes, nav control Service remains | Process still alive; no P6 |
| Nav Activity destroyed for configuration | Same process may remain; no fresh realm |
| Service disconnect without established host death | Must not treat generic disconnect as receipt |
| Binder endpoint disappears with other components alive | No unconditional inference from arbitrary endpoint loss; exact standard host-death premise required |
| Death callback precedes controller IPC cleanup | Concurrent/queued old summaries remain possible; death does not drain controller |
| Active auto-create binding | A14 can create service while binding exists; A6 permits reconnection. Can race controller processing of old death |
| Started sticky/redelivery service | A7 permits system recreation; no controller-exclusive restart receipt |
| Activity/task restoration or another Intent | May start/reuse a new nav process independently; raw SDK startup is not automatically held behind controller receipt |
| Multiple controller requests/old death notice | Endpoint/attempt/epoch association and single authority needed; PID/name alone insufficient |
| Controller killed/frozen/cached | Notification/action progress not guaranteed; no unexpected-controller-death recovery designed |

Candidate needs one controlled nav process role, SDK-local ownership, exact remote endpoint association and control of all app/OS recreation ingress before any SDK effect. These are unmet topology/admission obligations, not an approved flags/service recipe.

Desired full order is old nav alive → termination requested → actual old death → controller receipt → eligible explicit start → new :nav creation → ordinary SDK startup. **Controller-issued start can be ordered after receipt; exclusion of independent early recreation is not closed.** Physical old death before any new realm and controller observation before every new startup are different assertions. A process automatically recreated after death but before callback handling might satisfy the first and violate the requested second. Do not silently weaken acceptance to “admission after receipt” while Application.install has already run.

Hence strict P6-to-P7 composition remains UNRESOLVED, although the public death observation and component creation primitives are supported. No clock-based fence, process-list polling or artificial terminal marker substitutes for the missing contract.

## 8. Controller survival and visible UI reentry

Separate :nav termination does not itself terminate the default process's memory. But Android may independently kill the controller, and an obscured stopped controller may be cached; A10 gives no immortality guarantee. The bounded premise is a controller actually alive and able to process notifications. Binding importance is not permanent survival.

A9 documents previous-Activity resume after normal back-stack pop/finish. It does **not** establish the unconditional sequence “top Activity process dies → dead Activity immediately removed → underlying controller resumed before any nav recreation.” Process loss and task-record removal differ; saved Activity state may be restored. No guaranteed timing or foreground-return callback ordering was found for this crash/kill composition.

If the controller is actually visible/resumed in an eligible state, A11 supports ordinary Activity launch on that basis, without relying on D263's arbitrary delayed background alarm. Merely being beneath nav in the stack or having been visible earlier is insufficient. If the user switches apps, locks the device, or controller stays obscured, D264 promises no automatic foreground return. No overlay, surface, notification or user-mediated substitute is designed.

**Foreground UI reentry CONDITIONAL; automatic return premise UNRESOLVED.** Death callback is not visibility proof. Neither launch success nor UI resume alone certifies exact old-host death.

## 9. KNSDK official support and install-per-process

K1–K4 document ordinary Application/root registration, SDK initialization before use, the shared guidance model, Activity UI and lifecycle/delegate forwarding. They do not explicitly support or forbid full secondary-process install/initialize/sharedGuidance/KNNaviView/map/routing/voice/GPS use in the inspected material.

K1's “one Application class” and “one guidance” statements do not define a multiprocess contract. One class declaration is not one instance across VMs; process-local singleton allocation is not vendor authorization to run simultaneous sessions.

| Question | Finding |
| --- | --- |
| Install once per process supported by vendor? | UNRESOLVED; bytes permit assignment in each separate runtime, which is not support |
| Install exactly once per app package required? | No explicit cardinality contract established |
| State shared across processes? | Java singleton/fields process-local; external/native/storage scope not thereby local |
| Only :nav installs, controller never touches SDK | Logically feasible Android responsibility split; KNSDK secondary-process premise still UNRESOLVED |
| Map/renderer/GPS/voice in secondary Activity | No explicit covering vendor support in scoped docs/static evidence |
| Same-root simultaneous installs | Not approved; positive shared-storage access and unsupported shared-preference concurrency premise |
| Sequential fresh :nav reuse of root | Avoids overlapping nav heap writers only if transition truly excludes them; persistent-state/crash recovery remains separate |

Android role detection: A3's Application.getProcessName is public from API28. It must not be treated as available on min26. A16 labels getRunningAppProcesses for diagnostics/process UI; it is not adopted as a control-flow/death-proof fallback. API26–27 supportable role identification remains an explicit gap in a future architecture. No reflection/private workaround or API-level scope reduction is proposed.

An SDK-free controller is possible in principle, but current MainActivity is not one. Role gating must also account for startup before Application.onCreate, including content-provider/dependency initialization; the exact AAR declares no such component, while merged/transitive coverage is unproved. No gate is implemented. Restricting SDK install to :nav is a candidate premise, not a conclusion that vendor multiprocess concerns are solved.

## 10. Pinned install/storage evidence

Class prefix below is com.kakaomobility.knsdk. PCs are static bytecode offsets, not runtime observations.

| Exact bytes | Bounded implication |
| --- | --- |
| KNSDK static initializer creates INSTANCE@0–7 | Java singleton is in its runtime's heap, not shared across processes |
| KNBaseSDK constructor sets NotInitialized field b@15–18 | Initialization state observed is an instance field; no cross-process initialization-state file established |
| KNBaseSDK.install(Application,String) stores Application a@10 and root r@58 | No process-role/cardinality check in this method |
| install invokes l0.a.b(path)@77, l0.a.a()@80 | Install has storage/cache side effects; not merely a harmless context assignment |
| root/concat constants | Provided root is normalized; BitmapAtlas subdirectory used; default-root branch refers to external-files KNSDK directory |
| l0.a.b(String) stores static j@7 | Process-local dump directory |
| l0.a.a() walks path@44, reads serialized cache@124/139/174, deletes files@98/404/412, monitor@296 | Concrete cache reads/deletes; Java monitor is not a cross-process file lock |
| KNSDKDefKt.KNGetRootDir gets singleton root@3 and makes directory@7 | Same path resolves to same storage, independent of separate heaps |
| KNGetUUID gets com.kakaomobility.knsdk.prefs mode0@8–11; writes kn_uuid via apply@52 | SharedPreferences seam outside any assumption of a unique per-process root |
| getFontScaleFactor gets com.kakaomobility.knsdk.map.prefs mode0@6–9 | Map settings use application preferences |
| KNBaseSDK.a(KNTrip) / b() | Writes unfinished.trip with FileOutputStream.write@137; b reads@38, reconstructs/posts and attempts deletion as inherited D261 |
| e.d.b()/p() and exact concat strings | configuration.dat and encryption_configuration.dat; reads and Writer.write@94/223; certification-dependent processing observed |
| KNSDKDefKt directory helpers | NetworkLink, Zip, Config, Map, Geocode, Safety, Resource paths present |
| KNLogWriter | Root-derived Log paths, application.log and other log strings; process-local synchronized writer methods |
| Scoped database symbol inventory | SQLite helpers/transactions present; transaction APIs do not certify all SDK files/cache/preferences across processes |

No separate certification-secret file layout or complete native route/cache file inventory was proved. Certification-dependent encrypted configuration is not equivalent to proving all credential persistence. No secrets or live SDK files were read.

A bounded symbol scan of the 2,341-class method index found no direct FileLock/FileChannel.lock/tryLock or getProcessName/currentProcessName/getRunningAppProcesses/myPid references. This is **not proof of no locks or process checks** in obfuscated helpers, dependencies or native code. Native file locking, renderer/global resources, OS and remote services remain OPEN/UNRESOLVED. No broad writer re-audit performed.

A14 filesDir is app storage, not automatically a separate directory for :nav. Under this same app/user/storage context both processes receive the same app-private root. More significantly, A15 explicitly does not support SharedPreferences across multiple processes. Therefore simultaneous controller/nav SDK use cannot be justified by ordinary preferences or Java synchronization. This is a concrete support limit, not a claim that every execution necessarily corrupts data.

Only-nav installation would remove controller SDK writers if completely enforced. It would not prove secondary-process map/native support, eliminate persisted stale data, or certify crash consistency after abrupt termination. No alternate root, private file deletion, database reset or storage workaround is proposed.

## 11. Ordinary fresh startup and old/external effects

Under all unresolved support/ordering premises, normal lifecycle can compose: fresh process Application startup → local install → NavigationActivity creation/permission handling → asynchronous SDK initialization → local W construction/attach → authenticated D262 intent adoption before navigation execution. Activity exists before initialization completes; do not assert initialize completes before its onCreate. Default-deny admission must precede possible init-time restored ingress, as D262 already requires.

D261's concrete init path may load unfinished.trip before completion and post newly reconstructed data to a current delegate. D262 rejection of unauthenticated restored-trip authority remains mandatory. Whether all internal/native effects before the app callback are covered remains unproved. SDK file reuse cannot silently nominate the destination or issue fresh C.

After actual old :nav death, old W/G/n2/e, Handler/coroutine work, dialogs, local callbacks and private native execution cannot run in that dead address space. This is the inherited D261 bounded process-isolation inference. The controller must not independently host those SDK objects/work; otherwise killing :nav does not cover them.

| Resource | Remaining implication |
| --- | --- |
| Location/GPS | Permissions belong to app/UID, not a newly independent grant per normal app process; process-local registration/callbacks and lifecycle still required. Foreground/while-in-use eligibility and freshness are not guaranteed by UID equality |
| Sound/voice/TTS | Local old work disappears; previously submitted external audio and OS service state are not synchronously canceled by Binder death. Current MainActivity voice ownership must be separated |
| Map/KNNaviView/native renderer | New local View/renderer required; secondary-process/native resource support UNRESOLVED |
| HTTP/server, remote services | Work already accepted outside :nav can persist; death is not rollback |
| Files/preferences/cache/unfinished trip | Shared/persistent input survives and can be consumed by fresh code |
| PendingIntent/system events | External triggers can outlive old process; no complete stale-ingress closure claimed |
| Controller queued IPC | Copied old summaries survive in controller and need current association checks |

D262 admission remains necessary and unchanged. Complete external/native stale-effect exclusion remains BLOCKED.

## 12. IPC/epoch boundary and UX

Freeze only the boundary prohibition: IPC may carry SDK-free destination intent, requestId/generation, options, mode, ordered waypoints and state/result summaries. **No raw KNTrip, KNGuidance, KNNaviView, KNRoute, SDK callback or C/H/O/V/proxy object crosses or becomes controller authority.** A liveness Binder is a control-plane endpoint; it is not permission to remotely expose SDK objects. No Binder/AIDL schema designed.

Controller epoch and nav-process epoch must be distinct process-instance identities. Nav recreation requires a new nav epoch; Activity recreation in a surviving nav process does not. Old endpoint, old nav epoch and transition attempt must be associated so a delayed death notice cannot retire the successor. Epochs supplement supported death evidence; they never manufacture it. D262 ledger meaning/latest-wins/CAS rules remain intact.

UX delta remains **MAJOR for acceptance**, with possible reduction in interruption unmeasured: controller could survive, but navigation screen closes/reopens, map reloads, voice gaps and route/location/ETA recalculation remain possible. Same exact pre-death KNTrip identity remains impossible. No measured latency or seamlessness claim. PRODUCT SEMANTIC APPROVAL REQUIRED YES; origin policy UNAPPROVED/BLOCKING.

## 13. Closure and change accounting

Overall **D / UNRESOLVED**. Positive Android primitives do not establish this complete app/vendor contract. No approved implementation follows. The absence of a secondary-process vendor premise is independently blocking; Android automatic-start/foreground/role-gating conditions remain recorded constraints, not silently closed by the next task selection.

NEW BLOCKED; INIT D252 READY bounded; D262 persisted intent DESIGNABLE.
Reconstructed trip TECHNICALLY VALID WITH MAJOR DELTA under an explicitly changed contract; PRODUCT SEMANTIC APPROVAL REQUIRED YES.
Direct implementation blocker YES; smaller prerequisite YES.
D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle/Manifest changes=0. Test/build/compile/CI/vendor/native/device/emulator executions=0. Static byte/index inspection YES. Actual alarm/kill/relaunch/IPC experiments=0. No provider/Fuel/AWS/secret operation or Kakao contact. No service/Activity/Manifest/process gate/persistence/C/FIRST/proxy/INIT/NEW implementation.

Exactly four docs-only changes: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Histories preserved with latest authoritative prefixes. Commit [skip ci]; final commit and remote main reported after verification.

## 14. Exactly one NEXT EXACT TASK

**EXACT PINNED KNSDK_UI 1.12.8-hotfix02 / NAVIGATION-ONLY SECONDARY-PROCESS SUPPORT CONTRACT ACQUISITION ONLY**

Obtain one authoritative, version-applicable contract establishing or denying this exact premise: only the :nav Activity process installs/initializes and owns KNSDK/KNNaviView/map/routing/GPS/voice; SDK-free controller never installs/uses it; terminated old nav is replaced sequentially and the same app-private SDK storage is reused. Cover that premise's resource/storage/crash-reentry restrictions without assuming concurrent SDK installations.

Use exact public vendor evidence or a vendor statement actually supplied by the user. Do not relabel ordinary setup docs/static process-local fields as multiprocess approval. If authoritative evidence is unavailable, record unavailable/BLOCKED; do not repeat broad audits or invent another process workaround. No Kakao inquiry/message is authorized or sent. This is evidence acquisition, not product approval or implementation.

Selected, **NOT STARTED**. STOP.
