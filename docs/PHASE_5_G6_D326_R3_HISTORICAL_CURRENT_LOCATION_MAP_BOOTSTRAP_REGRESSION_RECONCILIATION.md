# D326-R3 — Historical Current Location map bootstrap regression reconciliation

Date: 2026-10-04 (Asia/Seoul)
Repository: rainbowphone89-cmd/asra-driving-ai
Requested profile: GPT-6.1 Sol / High
Scope: SOURCE / HISTORY / EVIDENCE AUDIT ONLY. No implementation, device/helper action, APK build or AWS action.

## 1. Exactly one verdict

**A — USER-VISIBLE BOOTSTRAP REGRESSION CONFIRMED.**

The old user-visible bootstrap path was not preserved during the Group1/canonical-init cutover. Later Group3 work restored map attachment under lifecycle/onResume authority, but did not restore the historical Current Location user-action-to-map connection.

This is a source-confirmed regression / architecture-drift reconciliation, not a new user requirement. The user's reports describe previously implemented behavior. Earlier descriptions of that behavior as merely a future unfinished UX requirement are prospectively corrected by this additive evidence. Historical documents, physical classifications and closed safety audits are not rewritten.

Source proves the reachable old and new paths, not the exact vendor/runtime outcome of any unobserved callback. The user's historical physical experience is retained as a user report; this audit independently verifies source/history, not an old recording. Current device SDK/key/network health remains unmeasured. **Physical Group3 PASS NO; production activation NO.**

## 2. Starting gate, byte custody and history

Starting main: b4261bf5f3092ffb9b676388bad96074dc190727.
Sole parent: 3e0e54b12ba98435be9f0f547e17d3df3755bc3b.
Tree: efac3ed0cee6d99ecd6223f6dca3e0c52050815e.
Message: docs: freeze D326-R2-R2-R2-R2-R1 location map Group2 comprehension prerequisite [skip ci].

Fresh branch read matched. Newest authoritative handoff was read before current MainActivity, then the exact historical commits/source. Full current recursive tree is untruncated; AGENTS.md absent. Prior start-parent compare remains ahead1/behind0/commit1/docs4/+331/-0. This task neither resets the branch nor restarts the previous physical procedure.

All seven requested commits are ancestors of starting main: fresh compare behind0, merge-base exactly each historical SHA. Ahead counts respectively1138/1096/1088/42/35/23/19 in chronological source order below. All18 locally inspected source/test/handoff copies were checked by Git blob SHA against fetched bytes before evidence writing. A transient extra terminal LF from local staging was removed only to restore those exact source bytes; no repository source was edited.

All MainActivity references below use this path:
app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt.

| Ref | Verified message / role | MainActivity blob |
| --- | --- | --- |
| 0d375979bc7055684ace481c3f3a550c603f03a7 | feat: integrate Android Kakao Mobility map foundation | c29f11372070113105efd48c6bf6c650879ccebe |
| 0d93ca75a5418d6aa8204e5d4737711406ce121b | fix: recenter map after current-location refresh | 8959029ccaddcdd3a459a4838bd6d5f5724c3336 |
| 31d3a238d65bc94ff4a7d30c2e8602a98e6bc7de | fix: recenter immediately on current-location action | d8db1983a8b6c01f8118690b642379f9bd360f2b |
| 33feeeee7aa694c626ef581848b2779e98e77f05 | feat: add dormant original-A canonical SDK init admission and process-only completion adapter | db45ddb6e8024138549fa0e628ebd7788a969776 |
| c2b8deedad264b4a2a0f3e67f64a9a28cfe321e8 | exact sole parent of Group1 cutover; old live path still present | db45ddb6e8024138549fa0e628ebd7788a969776 |
| 2bfaf800b8c656cf680ee7eadd7ad59bb5391da9 | feat: atomically cut over original-A Group1 with independent owner teardown | 4f66c05d7af67a0625c298d34b4fc786ab8db82f |
| 8e754762b603856d0de7f8414cb78d0a62777bcb | feat: implement D319-C1 dormant exact-L Group3 attachment and map readiness | 8623e2efaeec0fab1f9cda73fb2de09a541ced57 |
| b2cb1aa002955c2be29a237ce8f4045d3ac57cd6 | feat: atomically wire exact-L Group3 resume attachment with five early loss hooks | 55199ce03e2cf78199c924f6c824aef2468126bc |
| starting main | current source; same blob as D322 | 55199ce03e2cf78199c924f6c824aef2468126bc |

Commit messages are verified metadata; all behavior conclusions below come from actual source and the parent-to-cutover diff.

## 3. Historical path: precise version differences

Foundation0d375979 M119-153 initializes from onCreate M42, then successful callback writes sdkInitialized=true and calls attachNavigationView. That method constructs KNNaviView, assigns naviView and replaces canvas children. Its Current Location callback M171-225 requests permission/location and writes coordinates/status. It does NOT yet initiate SDK initialization from that button, store lastLocation, recenter or expose the later search/guide controls. Do not project the mature path backward onto this earliest foundation.

By0d93ca75, Current Location M270-289 calls initializeKakaoNavigationSdk if !sdkInitialized, requests location, and the successful init callback M230-231 writes true and calls attachNavigationViewSafely. The actual commit diff adds showLocation recenter plus camera helper (+19/-0); this is code proof beyond its message. Subsequent31d3a238 adds immediate recenter of already known lastLocation in the button path (+5/-0), after the same conditional init call.

At31d3a238:
- M157 binds the visible Current Location button to ensurePermissionAndLocate.
- M270-287: fine permission check; if !sdkInitialized call initializeKakaoNavigationSdk; if initialized and !guidanceActive recenter existing lastLocation; requestCurrentLocation.
- M191-235: native key/fine permission checks, KNSDK.initializeWithAppKey, runOnUiThread actual completion. Success M230 writes sdkInitialized=true, M231 calls attachNavigationViewSafely.
- M237-256: construct/configure KNNaviView, assign naviView, remove/add canvas children, call mapView.onResume, show map-ready / guidance-not-started status, recompute controls.
- M302-312: permission success invokes the same init plus location request.
- M317-337: showLocation writes lastLocation, recomputes controls, displays coordinates/status, then recenters the map if initialized and !guidanceActive.
- M340-352: actual recenter converts WGS84 to KATEC and invokes animateCamera on the existing view.
- M355-359: guide/search enabled only when SDK + view + location + no active guidance; searchInput enabled when !guidanceActive.

Historical path can therefore initiate map initialization and attachment without any Home/return. It was not a strictly synchronous location->map chain: SDK and location callbacks may arrive in either order. The old attach callback did not itself recenter a location that arrived earlier; restoration must handle this ordering rather than copy the old race. Old sdkInitialized guards also did not coalesce multiple pending calls.

Historical onCreate could initialize automatically when fine permission was already granted. Thus source does not prove that a button press was always the only way to show a map. It proves the button was a supported bootstrap/refresh path. Auto SDK initialization is different from automatic location acquisition. Current Location did NOT choose a destination or automatically start route guidance; the old map-ready text explicitly said guidance not started.

## 4. Exact regression boundary

Exact cutover:2bfaf800b8c656cf680ee7eadd7ad59bb5391da9.
Verified sole parent:c2b8deedad264b4a2a0f3e67f64a9a28cfe321e8.
Parent->cutover compare: ahead1/behind0/commit1; MainActivity +203/-161, new AtomicOriginalAGroup1LiveCutoverIntegrationTest +482/-0, DormantNativeGenuineLifecycleEffectAdapterTest +16/-4.

The actual MainActivity diff:
- Removes initializeKakaoNavigationSdk, attachNavigationViewSafely, showCanvasPlaceholder definitions and their old live edges.
- Removes the successful sdkInitialized=true writer, adjacent activeGuidanceObservation.onSdkReinitialized and direct attach callback.
- Removes onCreate's fine-permission automatic raw initialization and placeholder call; shell no longer adds the initialization placeholder.
- Replaces Current Location's if !sdkInitialized raw call with originalAViewOwnerBundleSlot -> initializeDormantOriginalACanonicalSdk(bundle.context,bundle).
- Changes the permission-success path to the same canonical init and location request.
- Introduces genuine canonical lifecycle forwarding and an ACTIVATED-only onResume canonical-init tail, with independent owner resource teardown.

Immediately before cutover, parent M3799-3877 has the complete old raw-init/success/attach/placeholder methods; M3879-3904 retains the button route; M3933-3972 retains showLocation and recenter. Parent M3975-3984 has all four currently named control families.

This is where the formerly live button-to-map connection is lost. D313 already existed dormant before cutover; its introduction alone did not remove the old path. D319 later supplies a safe dormant replacement; D322 makes that replacement reachable through a genuine resume only. None restores the button continuation.

## 5. Current source semantics and why coordinates can appear without map

Current M3451-3454 binds Current Location. M4210-4234 checks fine permission, conditionally attempts D313 when bundle exists, requests device location and writes status. M4244-4254 repeats canonical init/location after granted permission. M4268-4303 stores coordinates and recomputes UI, with camera paths still gated by sdkInitialized && !guidanceActive. There is no direct D304/D319/D293 edge from this button flow.

Current DeviceLocationController blobcf399bc28483e951b72f28830a833f19fc882a83 independently uses NETWORK/GPS, recent local cache and a20s location timeout. Its callback calls showLocation. It has no map attachment or vendor navigation operation. Therefore coordinate success does not depend on a created map, and coordinates-without-map follows from the split source paths. This proves the source-level missing connection, not that a particular vendor completion succeeded on the phone.

sdkInitialized still has17 occurrences (false declaration1/read16/true0). M4306-4316 keeps navigationReady=false, so four specified controls stay disabled even with coordinates or a map. M4291 recenter targets an existing naviView only; the two old false guards make that camera action unreachable in this build.

## 6. D313/D319/D322 authority and limits

D313 canonical-init block is byte-identical between implementation33feeeee and current source:9705 UTF-8 bytes, SHA2561e020a0f00a4dd2d19d0dabccb3f78bef5c35c7503f1326b0bc11919a9f50361, from DormantCanonicalSdkInitArguments through the evaluator/entry before D307.

Current M6523-6695:
- Original association and main/no-inherited-observation-lock/fresh host checks; fine permission/non-empty native key.
- Fresh init presentation interval, exact no-vendor provenance spend immediately followed by canonical ensure.
- ensure atomically returns Current, Blocked or exclusive Admitted; PENDING/UNCERTAIN prevent a second request.
- Admission/open/native expression/outcome settlement. Callback object M6552-6558 holds CompletionPort only and reports success/failure to process settlement.
- Inline success is staged until native expression returns; thrown/contradictory uncertainty must not be treated as committed success.
- finally retires the init presentation interval. VENDOR_RETURNED is not SDK-success evidence.
- UI attach0, sdkInitialized true-write0, D293 call0, UI completion notification0. Process lineage may settle after Activity death; this alone gives no presentation permission.

D319 M1359-1512 requires a genuine resume selection and actual D304 returned result. Exact L is selected before D304; null selection cannot be replaced by later initialization. It verifies ACTIVATED/completed SDK/map dispositions, first/retained tuple, fresh host/L, presentation attempt, empty/exact canvas and attachment identity. First attach enters D293 M1422-1423; then validates membership and resumes the new map once before bounded receipt publication. Retained path verifies the map D304 already resumed, adding no second mapResume.

D322 current M3342-3351: select L -> full actual D304 RESUME return -> D319 -> unchanged ACTIVATED-only D313 tail. First cold resume may have null L: D319 refuses, D313 may initialize afterward, no retroactive same-event attach. Later genuine return is conditional opportunity, not deterministic SDK success. Five early-loss hooks remain authoritative.

D293 installDormantPhysicalView M627-806 is a reusable attachment MECHANISM with its own presentation/exclusion/identity/terminal obligations; it is not a UI-ready or lifecycle authority. Native construct expression remains single at M612. **D319 must remain lifecycle-specific.** A Current Location action must not fabricate a selection, GenuineLifecycleResult, genuine turn or call onResume/D304 synthetically.

## 7. Selected smallest safe restoration

Preserve the entire Group1/D304/D313 settlement, D293 physical custody, D319 genuine-resume verifier and D322 genuine event ordering. No whole-cutover revert. No legacy sdkInitialized=true. No copy of raw attachNavigationViewSafely. No automatic SDK-init retry, reflection/reset or fake lifecycle event.

Add a separate private Current Location user-action coordinator and attachment authority on the existing main lane. Reuse D293 only after the new action supplies all its real required gates. Share existing exact record/parent/child-count checks as mechanics; do not reuse D319's lifecycle proof or mint its receipt from a button.

Selected flow:
1. Actual visible button press captures an opaque action generation in the same original Activity/bundle/observation, process context X, host generation H and exact canvas. Weak Activity association; no new process/global readiness Boolean.
2. Fine permission present: subscribe to canonical init outcome and request scoped location. Missing permission: retain a permission-specific pending action; no init/attach until granted and legitimate host activity is restored.
3. Register a weak process-settlement observer atomically with an exact pending-request/current-lineage snapshot BEFORE invoking canonical ensure. Handle an already-current L immediately by queuing, join an exact pending request when init was started by onResume, or use one new D313 admission. This closes completion-before-registration and supports already-in-flight canonical init without a second invocation.
4. Only actual committed canonical SUCCESS with exact current L may queue a presentation continuation. VENDOR_RETURNED, STAGED, failure, uncertain, protocol violation and stale request are not success. Match the registered exact request or captured current L; never resolve an unrelated latest lineage later.
5. Deliver on the Android main queue AFTER the native expression/outcome accounting returns and D313's init-r finally retires. Never inline a map attach from the vendor callback; init-r cannot be reused for UI work.
6. Verify the action still owns its slot and real current original Activity, X/H/L/canvas, resumed foreground eligibility, permission, no inherited O lock, and absence of pending/retirement debt. Obtain a NEW presentation-r; apply action freshness around every external seam; enter D293 once with its existing mutation exclusion.
7. After ATTACHED only, verify exact current record/view/token/L/H, parent==canvas, childCount1 and exact child; acquire independent fresh presentation custody for mapComponent/mapView/mapResume. Resume once under the action's authority; publish an action-provenance map receipt only after successful terminal cleanup/recheck.
8. Join exact action location and healthy map in either order. Camera recenter consumes a fresh action-camera permit tied to current view/token/L/H/location revision/no active-guidance state, rechecking around conversion/component getters/animateCamera. Recompute truthful display and each control policy separately.

No app-owned raw KNSDK lifecycle call is added by the button; D304 owns real lifecycle signaling. H active from a bootstrap and canonical init success are not forged D319 sdk-COMPLETED evidence. Native renderer behavior under the new action is a future physical obligation, not proven by this design. If independently required SDK activation cannot be lawfully satisfied by these gates, I1 must report that concrete dependency; it may not manufacture a RESUME or require Home as the repaired product flow.

This is the smallest source boundary restoring button-first map and current-location recenter with correct custody. The process notification and request-scoped location gaps are real dependencies; merely adding a call to D293 in the existing success callback would bypass them.

## 8. Exact async completion / process notification contract

Proposed narrow process-only bridge: LegacySdkInitCompletionNotifications.kt, with atomic weak observer registration/current-pending snapshot in LegacySdkLineageHolder. Extend mediation facades only to publish outcome notifications AFTER settlement methods return and all their monitors are released. CompletionPort remains process-only; no native key, UI/evaluator/strong Activity/bundle/canvas/view/request-r is captured by the native callback or retained strongly in the process owner.

A process bus may retain only weak observer handles keyed by exact holder/request or current-L snapshot, immutable process settlement data and local registration state. If registration initially finds neither request nor L, it binds ONCE, locally and atomically, to the request admitted by the ensuing canonical ensure; it cannot follow later retries or an unrelated replacement request. Bind this process-only registration during the existing ensure decision, preserving successful spend->ensure adjacency and requiring no host getter/callback under holder locks. The Activity owns its ticket; delivery uses a weak original reference and always queues to main. A process notification is a wake-up, never an attach lease. Clean removal/invalidation of dead subscriptions is required; no polling timer or outstanding strong host graph.

Notify from BOTH actual recordReturned (inline staged success commits here) and CompletionPort success/failure (delayed completion), plus failure/uncertain outcome as revocation. Publish one committed event per exact request; duplicates produce no repeated presentation. A later known protocol contradiction revokes pending/display/action readiness rather than being hidden; this does not invent retroactive rollback of already rendered effects. Preserve the settlement's existing absorbing/uncertain behavior, spend->ensure adjacency and pre-entry close rules.

Presentation is queued, then rechecks current H/L/action and the original bundle. Process success after Activity loss remains valid process evidence but must have attach0/camera0/controls0 for the stale action. No callback may rebind to a replacement Activity or newest host/action. Background/start/pause/stop/destroy/host/canvas replacement invalidates the action's presentation continuation before existing lifecycle work; it does not undo canonical process settlement.

Permission continuation is distinct from init completion: permission UI may genuinely pause/resume. Retain only the original permission-request identity, and after grant rebind its continuation to the next actually current/resumed interval of the SAME original Activity; deny recreated/superseded/dead owners. Never reuse the pre-dialog presentation-r or an invalidated init ticket. No artificial lifecycle is created, and no stale SDK callback is revived on return.

## 9. Location ordering, repeat presses and idempotency

DeviceLocationController currently registers the SAME listener object and guards only requestActive. A late callback from a stopped request can otherwise be attributed to a later press. I1 must add immutable request-generation/result/error custody and a per-request listener (or equivalent exact origin capture); reading the newest action slot in the old untagged showLocation callback is insufficient. Preserve existing freshness/accuracy/provider semantics and cleanup; do not create a second location service or change OS permissions by helper.

| Case | Frozen action behavior |
| --- | --- |
| Location before SDK/map | Save only exact current request result; attach after legitimate success, then recenter that result once if still eligible |
| Map before location | Publish healthy map only; camera readiness waits; exact location result recenters then recomputes policy |
| Repeat press during pending SDK | Supersede only local location/action generation; join same canonical pending request; SDK invocations1; stale callbacks0; no queued stale map construction |
| Same map already present | Verify exact existing record/membership and refreshed location; camera only, construct/remove/add0 and unnecessary mapResume0 |
| Canonical L current, map absent | Skip vendor init; one freshly gated D293 first attach |
| Lifecycle wins attach race | Button continuation observes exact same valid existing map and uses it; no duplicate construction or canvas replacement |
| Action wins attach race | Later genuine D319 selects retained target; D304 resumes once and D319 verifies; no first-attach repeat |
| Permission denied/error | No attach/readiness; preserve truthful location/permission status; no automatic retry |
| Background/destroy before completion | Revoke local action and presentation receipt; process may settle; callback UI effects0 |
| View/host/lineage/owner changes | Refuse; do not evict a foreign successor or restart canonical init to force success |

Every successful first-map presentation constructs at most1 view and resumes it1 under the responsible path. Duplicate SDK success notifications or rapid press coalescing cannot resume/attach twice. Local camera consumption is per action/location revision; repeated deliberate user refresh may recenter again after its own gates. Failures consume that action, not an automatic repeat-until-pass.

## 10. Historical and future per-control policy

Historical at31d3a238: only destination search and deterministic guidance buttons, both ready=SDK && view && lastLocation && !guidanceActive. Foundation0d375979 lacks those later controls. By the exact cutover parent, all four are present: navigationReady=SDK && view && lastLocation; search/waypoint/routeOption additionally !guidanceActive, guide uses navigationReady (also enabling its cancel role). Current source retains those reads but no true writer, hence disabled.

Map/coordinates prove neither provider permission nor safe launch/root/session/callback authority. Do not enable four buttons by substituting a single map snapshot for sdkInitialized. A snapshot is display evidence; each click/effect/result rechecks its own authority.

| Control | Historical guard at cutover parent | I1 migration recommendation / limit |
| --- | --- | --- |
| 목적지 검색 | navigationReady && !guidanceActive | Conditional restoration only with current X/H/L/exact physical record/membership, fresh location, no pending/active guidance, valid REST configuration and explicit provider-action eligibility. Click captures search generation/query/location/view; worker submission and result delivery check exact original custody. No eligibility -> disabled, no provider call. Destination candidate click must separately pass guidance-start authority; otherwise it cannot start a route |
| 경유지 설정 테스트 | same searchReady | Restore only idle local waypoint-draft editing under current physical/location/draft custody and safe search-result selection. Pending/active guidance denies editing. This button stores a draft; it does not authorize an active route mutation. Every candidate selection validates original search/draft generations |
| 경로옵션 · 추천 | same searchReady | Restore only idle local route-priority draft cycling under exact current draft/physical/location custody; click has its own guard. Native reroute and active-trip changes remain separately gated; do not promote a local priority change into SDK action permission |
| 회귀 테스트 길안내 · 강남역 | navigationReady, including cancel role | Keep disabled unless start OR cancel has the full corresponding canonical launch/root/pair/producer/checkpoint/session/route/confirmation/real-call authority. Physical receipt cannot supply those obligations. I1 must audit actual start/trip/route/delegate/init/new-destination/cancel seams; if proof is incomplete retain denial and report it explicitly, never restore raw Boolean/route path |

Search enablement is not complete until raw async delivery and generated candidate listeners are gated; they currently do not carry the new original-action custody. Guidance start M6183-6350 still has raw trip/route/delegate/view effects behind the false Boolean; no permission to expose them merely for historical parity. Local options/waypoints M5967-6012 currently check guidanceActive only, so new click/draft guards must cover pending launch and background/view loss as well.

M7120-7137 LegacyGuidanceOriginalAPort.interactions can overwrite all four controls from the same scalar. I1 must replace applicable display mirrors with the same per-control policy under the existing checkpoint/exact pair, preserving gate(cp) before/after setters. Do not migrate voice, Fuel, G4 probes or unrelated scenario entry points. For unproved guide/root/session paths, false denial remains deliberate and visible.

Selected immediate restoration scope is button bootstrap + recenter + truthful map/location display and proven per-control migration. Full historical search/guidance usability is not claimed when its independent prerequisites remain unmet. I1 reports restored / retained-denial per control; no blanket success label. No automatic guidance starts on Current Location, historically or prospectively.

## 11. Exact prospective implementation files and protected tests

Existing production paths under app/android/app/src/main/kotlin/com/rainbowphone89/asra/:
- MainActivity.kt: button/permission/SDK-notification integration, private action attach/presenter/receipt, action-camera path, scoped showLocation/errors, selected control/click/async and checkpoint mirrors; loss invalidation placed before external lifecycle preparation without changing D322's selection->D304->D319->D313 order.
- action/LegacySdkInitMediationSupport.kt: post-settlement process-only notification hooks in Invocation/CompletionPort; no change to canonical init admission or vendor catch classification.
- action/LegacySdkLineageHolder.kt: atomic exact-request/current-L observer registration with local-only lock work.
- NEW action/LegacySdkInitCompletionNotifications.kt: weak process notification registry and immutable outcomes; no Android/vendor/key/UI authority.
- NEW action/CurrentLocationMapBootstrap.kt: pure bounded action generation/permission/init/location/presentation join coordinator; no vendor operations or scalar permanent readiness.
- location/DeviceLocationController.kt: exact request-scoped listener/result/error generation and stale cleanup safety; same existing provider/timeout/cache rules.

LegacySdkInitInvocationSettlement.kt state transitions, LegacyActivityHostCustody.kt, LegacySdkInitPresentationCustody.kt, D293 body and host/exclusion/attachment identity remain unchanged unless I1 proves a concrete necessary narrow dependency; no unbounded refactor. MainActivity private shared record/membership helpers may be reused without weakening D319 authority. Any proposed additional production path must be justified before scope expansion, not silently added.

Existing tests under app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/:
- AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt: narrowly supersede only exclusive reachability/source-call counts and obsolete no-map expectation for the now authorized Current Location route. Preserve owner teardown, bootstrap, genuine lifecycle, canonical admission and raw-family removal assertions.
- AtomicOriginalAGroup3LiveCutoverIntegrationTest.kt: preserve exact onResume order/five genuine loss hooks/retained mapResume1 and no fake event; update one-installer-call/one-global-entry/C0 exact17/read counts only where the new action and selected consumers require. Replace with a closed TWO-authority graph (D319 genuine + Current Location action -> same D293), not unrestricted reachability.
- DormantCanonicalSdkInitAdapterTest.kt, LegacySdkInitMediationSupportTest.kt, LegacySdkLineageHolderTest.kt: preserve all admission/settlement/process-only tests; add notification scheduling/races/weak ownership. No deletion of failure assertions to make tests pass.
- NEW CurrentLocationMapBootstrapTest.kt and CurrentLocationMapBootstrapIntegrationTest.kt: meaningful state/custody/effect tests below.
- NEW LegacySdkInitCompletionNotificationsTest.kt: inline/delayed/duplicate/uncertain and subscribe-completion races; no callbacks under locks/strong host retention.
- NEW location/DeviceLocationControllerRequestCustodyTest.kt: actual per-request listener stale-result/error/timeout cancellation behavior.

No tests are implemented or run in R3. Old D322 graph cardinalities encode the earlier scope and must be prospectively reconciled explicitly in I1; invariant preservation does not mean pretending their exact source strings need no change.

## 12. Exact future acceptance tests

Use deterministic actual Android/Robolectric source integration and fake/spy native transports, without real vendor/provider calls. Effect counts and stale owner assertions must exercise real production composition, not only a coordinator model or source-text matching.

| ID | Required scenario and assertion |
| --- | --- |
| R3-T01 | Cold genuine resumed host, Current Location press, actual committed init success -> first map construct/add/resume1 without any Home/return or synthetic event |
| R3-T02 | Button and async continuations never invoke onResume/onStart/forwardDormantOriginalAGenuineLifecycle or mint genuine turn/result; real lifecycle counters unchanged |
| R3-T03 | Inline success before native return is STAGED/attach0; normal return commits and queued delivery after init-r retirement attaches1 |
| R3-T04 | Inline success then throw, failure, uncertain, contradictory protocol or merely VENDOR_RETURNED -> attach0; retained denial, no retry storm |
| R3-T05 | Delayed success after action supersession, A recreation, H/X/L/canvas/observation change -> stale effects0, successor untouched |
| R3-T06 | Reentrant changes at transport factory/construct/configure/remove/add, component/map getter, membership/camera/UI setter -> fresh checks deny and exact terminals preserve successor |
| R3-T07 | First presentation exactly once: single constructor/add/mapResume and exact child1; duplicate notifications cannot publish/attach twice |
| R3-T08 | Repeated presses pending init join same exact request/vendor invocation1; latest location action only; old success/result/error cannot write UI |
| R3-T09 | Already-current SDK + existing healthy map -> init0/construct0/remove0/add0/mapResume0; location refresh and legal camera1 |
| R3-T10 | Location-before-map and map-before-location -> exact result displayed and eligible recenter1 for each ordering; no stale cached result graft |
| R3-T11 | Permission request/denial/grant with genuine pause/resume: same original pending permission intent only, new active interval; recreation/supersession rejects; grant alone cannot bypass H/L |
| R3-T12 | Background/stop/destroy before completion invalidates presentation/camera/control action; canonical process may settle, UI effects0; returning cannot revive old SDK ticket |
| R3-T13 | Atomic watch registration race: completion before/at/after registration or init from onResume never loses wakeup, joins exact request and invokes SDK at most1 |
| R3-T14 | Button/lifecycle first-attach race both orders -> one view; action-presented map later genuine Home/return D304 mapResume1/D319 extra0 |
| R3-T15 | Preserve D322 original loss positions, entry L selection/full-return order and no catch-up within the INITIAL resume. New queued user action is independently authorized, not that event replay |
| R3-T16 | Camera demands exact current map/token/H/L/location generation and no active/pending guidance; stale target/view conversion result cannot animate |
| R3-T17 | Per-control display and click guards differ correctly; physical only/empty location/missing REST/provider/launch/session proof never blindly enable all4 |
| R3-T18 | Search worker result, candidate selection, waypoint draft, route-priority edit and LegacyGuidanceOriginalAPort checkpoint mirrors reject stale originals/superseded actions; missing start/cancel proof keeps guide disabled |
| R3-T19 | Known post-success protocol contradiction revokes future action/display readiness; no second vendor call or forged lineage, no retroactive success-overclaim |
| R3-T20 | Weak observer GC/cancel plus worker/main delivery failures -> no retained Activity/view/key, no external callback under process locks, no notification exception classified as vendor-thrown |
| R3-T21 | Init presentation attempt retirement/exclusion release on every accepted/refused/throw path; new attach-r never equals old init-r; foreign successor fields untouched |
| R3-T22 | Actual request-specific location listener late callback/old timeout cannot finish or mutate a newer request; provider/cache rules unchanged |

Future I1 validation includes relevant unit/integration suites, Android compile/build and CI according to repository requirements; record exact checks/head/results. No physical action or APK installation before implementation, independent audit and CI PASS. No actual CI or build is initiated in R3.

## 13. Future physical acceptance and optional auto-bootstrap

After implementation / independent audit / CI PASS and separately authorized exact-source APK provenance:
Cold ordinary app launch -> Current Location exactly once -> legitimate permission completion if required -> location obtained -> first healthy map WITHOUT deliberate Home/return -> recenter to that location -> each control matches its documented valid authority -> no duplicate/crash/ANR.

Capture exact current process/Activity/source/artifact custody and callback/map/location ordering; no unknown initialization cadence is converted into a fixed success promise. Define a finite evidence window and failure classifications before that future sample; do not reuse old5s/no-touch/Home seeking criteria as the restored product target. Separately test one genuine Home/return for retained lifecycle health only after button-first success. No repeat-until-pass.

No destination or guidance is automatically started by Current Location. Search/guidance provider actions require their own explicit scope and proven controls; a map-only physical sample does not grant it. Auto-bootstrap at app launch is a secondary optional future UX comparison; **selected NO**. Primary restoration remains historical button behavior.

## 14. Historical physical evidence and task ledger preserved

Latest completed physical sample remains INCONCLUSIVE_CUSTODY / UNAUTHORIZED_INTERSTAGE_ACTION, with qualified historical P1 through helper completion only; P2/P2R1/P3 zero. No new hash/observation backfills those samples. Historical cleanup and APK provenance remain as previously reported; no installed-byte/signer/driver re-verification.

In this conversation a five-fact acknowledgement was pasted, then accompanied by a contradictory button-behavior assertion; PC-only clarification followed. No recording preparation/helper/PRE-G0/G0/phone instruction was issued. This audit neither invents comprehension PASS nor calls that unstarted sample a physical failure. The newly supplied R3 task replaces proceeding with the old R2 physical plan.

Preserve current source state until future authorized implementation: sdkInitialized17/true0/query product0; C0 four-disabled; D322 CLOSED after D323; D313/304/293 safety closures; D325 APK PASS; C3/ADB bounded closures; C:\ASRA authoritative, D:\ASRA retired; Fuel OFF; planning_dispatch=false; cadence UNKNOWN; synthetic replay UNAPPROVED; active reinit NOT AUTHORIZED; G6-ACTIVE/G6-EXEC OPEN; real-call authorization NO; production activation NO.

R3 ledger: device0/helper0/ASRA launch0/recording action0/Home-return0/force-stop0/APK build-download-install0/AWS reads-writes0/vendor-provider-call0. Source/test/script/config/workflow/Gradle/Manifest edits0; unit/compile/build/CI trigger0. Repository/source/history reads and docs only. No raw serial/PID/Activity token/coordinates/key/notification/recording content is published.

## 15. Documentation and exactly one NEXT task

Authorized change set is exactly this new evidence and additive prefixes after the existing titles of ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md. Old suffixes remain byte-identical. One [skip ci] commit with starting main as sole parent, matching pre-push remote main, non-force fast-forward, full four-file readback and complete tree preservation outside those4 required. Final main/tree/compare are reported after verification rather than embedded self-referentially here.

**Exactly one NEXT EXACT TASK — NOT STARTED:**

D326-R3-I1 — GPT-6.1 Sol / Medium — RESTORE HISTORICAL CURRENT-LOCATION USER MAP BOOTSTRAP ON TOP OF CURRENT CANONICAL CUSTODY / CANONICAL INIT COMPLETION TO SAFE MAP ATTACH / NO HOME-RETURN REQUIRED / CURRENT LOCATION RECENTER / IDEMPOTENT REPEAT ACTION / PER-CONTROL SAFE READINESS MIGRATION — SOURCE + TEST IMPLEMENTATION.

No physical execution until implementation, independent audit and CI PASS. No I1 implementation starts inside R3. Physical Group3 PASS remains NO. Production activation NO. STOP.
