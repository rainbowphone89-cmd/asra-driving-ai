# Phase 5 G6 — KNTrip / SDK payload lifetime static contract audit

Date: 2026-09-25. Decision: D-155. Model: GPT-6 Astra / Medium.
Guarded remote main: `1e1386cb78bee0f4f0e8d51d431d46d80df7470c`, directly matched before work.
Implementation/test head remains `794e7848041bdc99c3c630f6d55df1eea3d080fe`.

## 1. Primary verdict and boundary

**A — KNTRIP PAYLOAD LIFETIME STATIC CONTRACT SUFFICIENT for a bounded same-process root-local retention contract.**

[B+C+D] The pinned factory creates an ordinary JVM KNTrip, its completion wrapper strongly captures it for a later main-queue callback, routing captures the receiver in asynchronous work, and the documented driving sequence reuses the generated trip for routing and subsequent guidance. Together these support retaining the exact successful trip beyond callback extent and factory lexical return, through the documented route/guidance sequence, within the same process and SDK initialization lineage. This is a static contract conclusion, not a runtime PASS.

[D] Select **ASRA main-thread confinement for route/guidance operations**, with an explicit tracked handoff when the final adapter barrier occurs off-main. This is ASRA POLICY, not a documented Kakao requirement. Strong reference publication must be synchronized independently of semantic SDK validity. Only an accepted first success populates a one-assignment root-local slot; no KNTrip clone/reconstruction.

[B+D] Current known input constructors and the pinned search conversion permit an exact, restricted KNPOI copy/reconstruction policy below. No smaller unresolved payload evidence blocker remains for those three existing factory paths. Arbitrary provider POIs, indoor payloads, changed conversion paths and unqualified hidden state are outside that admission. A future implementation still must enforce and verify this policy.

**Exactly one successor: GPT-6 Astra / Medium — LEGACY ROOT HOST-GENERATION / ACTIVITY LIFECYCLE DESIGN / EVIDENCE AUDIT ONLY.**

[A+E] Host recreation safety is NOT PROVEN. D153/D154 dormant settlement acceptance is preserved. Product integration remains 0; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO. No adapter defect repair, wiring or runtime execution is authorized by A.

## 2. Evidence labels, provenance and method

Every conclusion uses these categories:

| Label | Meaning |
|---|---|
| A | Current repository source at guarded main; behavior required/implemented by ASRA, not vendor support |
| B | Exact pinned artifact ABI, fields or static bytecode/control flow |
| C | Current official documentation; rolling pages, not an immutable version archive |
| D | Conservative inference or selected future ASRA placement policy |
| E | UNKNOWN / unproved beyond the stated boundary |

Mandatory reads were completed in the specified order: MASTER, PHASE, CURRENT_HANDOFF, D154, D153, D152, D145, D125, D114/D092 historical evidence, MainActivity, ActiveGuidanceSnapshot, adapter, coordinator, then official SDK material. MASTER/PHASE v1.5 and completed predecessor work are preserved. Repository tree contains no AGENTS.md.

[B] Fresh public download: [knsdk_ui 1.12.8-hotfix02 AAR](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar).

| Artifact | Bytes | SHA-256 | Integrity |
|---|---:|---|---|
| AAR | 31,732,161 | `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f` | Entire ZIP CRC check passed |
| classes.jar | 4,672,451 | `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` | AAR entry CRC32 `74d921c4`; extracted bytes hash matched |

Both match D092/D145. D125's historical truncated AAR and D114's documentary digest discrepancy are not reused as fresh binary evidence. No mismatch occurred.

[B] Static tools: Python zipfile/hashlib, CFR 0.152 for navigation, and OpenJDK 17's `jdk.jdeps/com.sun.tools.javap.Main -p -c` for critical bodies/descriptors. CFR produced malformed reconstructions in some obfuscated methods; bytecode, not those expressions, supports the conclusions. SDK classes were parsed as files, never loaded, initialized, reflected upon or executed. No constructor/getter/unit test, Gradle/build/CI or provider request was run. Decompiled SDK text/binaries remain scratch evidence and are not committed.

Key pinned inspection anchors (method bytecode offsets, not source line numbers):

- KNBaseSDK.makeTripWithStart: initialization/manager check 23–36; completion wrapper 39–49; certification and b2.a closure 70–108; uninitialized main post 114–135; return136.
- KNBaseSDK$g: final completion field; callback Runnable captures error/trip at17 and posts22; callback helper invokes completion7–14 and returns15.
- b2.a.invoke: error branch14–26; new KNTrip30, constructor67, success callback75; no post-callback invalidation.
- KNTrip constructor: stores start/goal, creates new via list with original element references, stores transId189; not a deep POI clone.
- KNTrip.routeWithPriority: reads own/shared guidance8–50, Runnable captures exact receiver70, submits to static KNLockThreadPool77.
- KNTrip public-route worker: cache branch main-post; miss invokes internal route; KNTrip$c posts public completion to main. c2.a has final KNTrip field stored6 and mutates that receiver's transId165/routes186 before returning route results.
- KNNaviView.initWithGuidance: stores trip in view field27. guideNewDestinations: n2.e captures view/trip53 and invokes same trip.routeWithPriority60. n2.e retains trip and, on success, sets view trip39 then calls guidance.startWithTrip69.
- KNPOI scalar constructor: poiId94; null RPFlag becomes "*"97–110; indoor115, Destination119, linkId=-1 at125, link filter130.
- KNPoiAroundData.toKNPOI: first guide if list non-null0–23; guide coordinates/rpFlag or fallback; constructor130 uses mask192 for null indoor/default filter.

## 3. Official contracts and their limits

[C] Reviewed official references on 2026-09-25:

- [Android UI KNSDK](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html) and [Android KNSDK](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html).
- [Android UI KNTrip](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html) and [Android KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html).
- [Driving guide](https://developers.kakaomobility.com/guide/android-ui/driving.html).
- [KNNaviView](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNNaviView.html).
- [Android UI KNPOI](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNPOI.html) and [KNPOI](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html).
- [KNRoute](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNRoute.html).
- [Android UI KNError](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNError.html) and [KNError](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNError.html).
- [Android UI release notes](https://developers.kakaomobility.com/guide/android-ui/release.html).

[C] KNSDK describes factory result delivery and one shared guidance instance. The factory fourth argument is csId, not route configuration. KNTrip documents start/goal/vias/config, mutable route setup and asynchronous route results. The driving guide uses the generated trip for routing and then the same trip in initWithGuidance after route success. KNNaviView separately documents guideNewDestinations for beginning new guidance from safety mode.

[C+E] No explicit callback-scope-only restriction, trip close/dispose rule, arbitrary-delay guarantee or route invocation thread guarantee was found in the inspected references. KNError reference pages expose no useful ownership contract. These are search results/absences, not universal assurances.

[C] Release history includes v1.5.6 guidance trip nulling on arrival, transId connection changes, route continuation and a multithread crash fix; v1.6.10 includes a network-thread lifecycle crash fix. Clearing guidance.trip is not evidence that every external trip reference is invalidated. Recovery features do not authorize ASRA to serialize/replay an old root. v1.12.8 mentions link-filter request information; hotfix02 is dated 2025-11-18. No release entry found establishes general thread safety or SDK-reinit survival.

[B+C] Required factory/route/guidance APIs exist in the exact pin. Some current reference tables are incomplete or differ from the pin (e.g. POI constructor arguments, search coordinate type); the pin controls ABI, and docs support intended use only. No latest-only ABI is assumed.

## 4. KNTrip object and active counterexample search

[B] KNTrip extends java.lang.Object and implements two interfaces: KNTrip_GuidanceExtension and KNSerializable. GuidanceExtension is an interface, not an ownership-bearing superclass; it declares remaining/elapsed metrics and passedVias. KNSerializable declares custom serialize/deSerialize methods. Neither means thread-safe, process-persistent or indefinitely valid.

[B] Instance fields include start/goal POIs, via/passed lists, csId, routeConfig, useMultiRoute, transId, a concurrent route map, current route/location, string pool, guidance reference, clocks, counters and flags. Long fields include link identities/time bookkeeping; no field was identified as an owned native trip handle. No WeakReference owner, Activity pointer, Closeable/AutoCloseable implementation, finalize/dispose/close method, callback-extent validity flag or native method is present in this class/interface chain. The guidance reference is an ordinary JVM reference, not evidence of an Activity lifetime guarantee.

**[D] A strong JVM reference proves reachability, not semantic validity of SDK/native state.** Acceptance instead combines the constructor/wrapper/request/view retention paths with the documented reuse sequence, and excludes SDK release/reinitialization and host replacement.

| Counterexample sought | Inspected evidence/result | Bound |
|---|---|---|
| Trip invalidated immediately after factory callback | [B] wrapper invokes completion then returns; b2.a success constructs a new trip and passes it; no clearing/invalidation there | [E] Not proof about every SDK subsystem |
| Callback-only lease or owner pointer | [B+C] None in inspected fields/wrapper/docs | [D] No callback lease needed for selected sequence |
| New factory replaces one global current trip | [B] Each b2.a success constructs its own object; factory manager has no current-trip replacement in inspected path | [E] Global provider isolation not proven |
| route invalidates its receiver | [B] Async work captures receiver; response updates that same receiver's routes/transId/flags | [D] Preserve exact identity; do not reconstruct trip |
| transId stable/unique forever | [B] Certification result enters constructor; route JSON uses it; response c2.a updates it | [E] Uniqueness/stability across roots is not proven or used |
| Guidance consumes/destroys caller reference | [B] init stores trip; new-destination callback holds and installs trip | [E] Does not grant subsequent arbitrary mutation of guided trip |
| Caller main-thread assertion | [B] No such assertion in inspected public route/factory entry bodies; public route schedules worker | [E] No universal thread-safety claim |
| Host/lifecycle validity checks protecting ASRA root | [A+B] No ASRA host-generation capability supplied by SDK object | [E] Separate next audit |
| Native handle release/finalizer | [B] No direct native KNTrip ownership boundary in inspected creation/route-wrapper methods; route-plan submission uses JSON/Retrofit and JVM callback | [E] Transitive map/GPS/native/Realm subsystem lifetimes not exhaustively proved |
| SDK release/reinit | [B] KNBaseSDK.KNSDKRelease deallocates connection, stops guidance and clears SDK resources | [D] Old root cannot assume survival; uncertain/blocking, no reuse |
| Route cache clearing | [B] Via/config mutation methods clear route map; response updates map | [D] No concurrent app mutation; sequential selected flow only |

[B] routeWithPriority obtains drive data from its own guidance or shared guidance, then enters a static keyed worker pool. Thus distinct trips are real separate objects, but SDK global state still participates. KNLockThreadPool is synchronized and queues operations; its presence is not an app-wide once mechanism. [D+E] Two root-local holders are structurally possible; arbitrary concurrent guidance or server-context independence is not established. Only one shared guidance destination can be active. Future host/launch arbitration must reject stale guidance effects; do not invent a global trip slot or authorize overlapping mutations. No concrete cross-root trip invalidation was found in the inspected factory/route paths.

[B] Route submission reads config and target state; its response changes routes, transId and route-valid/config/via flags. The public route entry does not simply replace config; setRouteConfig is a separate mutator. Deserialization also changes state. These facts strengthen exact-instance retention, not cloning, and forbid using transId as a durable root identity.

## 5. Factory timing and method-thread policy

[B] Initialized factory flow passes a KNBaseSDK$g wrapper into certification's b2.a callback. Error goes through the wrapper with null trip; success constructs KNTrip then uses the wrapper. Wrapper posts a Runnable with strong error/trip references to main. The uninitialized branch separately posts an error callback. The initialized-but-missing-certification branch can return without delivering a callback; exceptions and rejected/lost posts likewise are not proven to complete. No universal exactly-once/delivery claim follows.

[D] Even when completion is posted to main, background factory invocation can still be on its stack when main runs the callback. Therefore **callback always after lexical return: NO**. D148/D150 normal-return and accepted-ingress barriers remain mandatory; a successful callback followed by a factory throw cannot authorize child work.

[B] Public route cache and network wrapper paths post app completion to main, while internal error paths may invoke their internal wrapper directly. These are bounded implementation facts, not a universal vendor callback-thread guarantee. [D] Do no SDK method work on an arbitrary adapter settlement thread.

[A+D] Feasible tracked main handoff:

1. Bind the exact coordinator root/initial-step pair with watchRoot before any escape; use the same adapter for the complete lineage.
2. Accepted callback classifies, copies scalars and publishes exact trip to its one-shot root slot under synchronization. Return from ingress; wait for factory normal-return too.
3. Transfer the route child in coordinator, then dispatch its entry onto main. Dispatch returns normally after accepted enqueue. The child stays live until the queued entry actually runs and settles.
4. If entry reaches the dispatch lock first, D150 stages it once. If empty-gate removal wins, delayed entry is UNGUARDED and claims normally. Selected duplicates remain rejected. Dispatch throw preserves exact child/live uncertainty under D147.
5. Queued main closure carries exact root/child identifiers and a root-context handle, not an independent raw-trip payload. On main it verifies the original host/initialization lineage, obtains the exact trip, and invokes route once.
6. Dropped delivery remains live/blocking. Queue rejection/throw is uncertainty, not successful root settlement. D153 TerminalTail is capture-only and contains no SDK graph.

[D] Use a synchronized root holder (or rigorously equivalent AtomicReference publication) for a single assignment and all reads/clears. The chosen concrete policy is synchronized publication; immutable scalars/IDs cross queues. Queue ordering alone must not be assumed to publish an unrelated unsynchronized slot. The off-main last barrier may schedule work, but must not read trip getters or route/guidance state. SDK internal workers are outside ASRA confinement; no claim that the object as a whole is thread-safe.

## 6. Exact source payload inventory

[A] MainActivity lines refer to guarded source. No placement described below is wired today.

| Payload / current anchor | Current lifetime needed | Future policy [D] |
|---|---|---|
| G4 aroundResult, 678–695 / extractor859–913 | Callback extraction; currently includes reflective reads | Accept ingress first; copy identity/entrance/diagnostic values; no whole result graph crossing callback |
| stationEntrance from toKNPOI, 695–697 / 896–898 | Captured through baseline route to factory2 via759 | Copy supported exact POI projection in ingress; reconstruct fresh root-local input from known conversion provenance |
| syntheticStart / originalFinal, 712/718 | Inputs to both G4 factories and comparisons | ASRA-owned scalar constructor provenance; freeze source scalars, build independent POIs/lists for each call |
| factory1 baselineTrip, 730–745 | Goal comparison and later route receiver | Copy goal comparison now; exact root-local trip until route settles |
| baselineRoutes/first KNRoute, 748–758,813–814 | Currently kept through second route for comparison | Copy totalDist/totalTime in accepted first-route callback; never retain raw list/route for later arithmetic |
| factory2 viaTrip/goal/vias, 766–789 | Goal/via validation and later route receiver | Copy goal/via projection/count/order during accepted callback; keep only exact trip needed by route |
| viaRoutes/first KNRoute, 792–845 | Currently read inside queued UI closure | Copy required metrics and diagnostics during accepted callback; queue immutable scalar result |
| ordinary trip, 3176–3265 | bindPendingTrip3192, route3197, then queued guidance3255/3261 | Same exact trip through accepted route and validated original-host guidance handoff |
| ordinary route list/first route, 3200–3249 | Current UI closure reads first route totals | Copy totals/required status within accepted route callback; subsequent SDK APIs take trip, not KNRoute |
| ordinary KNError, 3177–3184 / route3206 | Current UI closure reads error fields | Copy sanitized code/message within accepted ingress; no extra/tag/raw error graph |
| sharedGuidance / naviView, 3217–3265 | Original Activity's guidance effect | Acquire/validate original host on main; no replacement Activity attachment; host proof remains open |

[A] The current reflective helper converts getter exceptions into null. Future strict ingress cannot inherit that behavior: getter/reflection/type/publication failure is uncertainty; neither false success nor ordinary absence. No helper modification is made here.

[A] ActiveGuidanceObservationState.bindPendingTrip is synchronized, stores the exact Any reference in pendingLaunch and compares with === in isCurrentPendingLaunch/onGuidanceStarted. Matching start moves the binding to boundGuidance. failPendingLaunch clears pending; lifecycle continuity loss clears pending/bound; beginLaunch retires old pending/bound references. A bounded retired-reference list keeps up to eight identities to reject late associations. Thus existing source really retains trip across asynchronous route/guidance and sometimes longer for identity rejection. This is source behavior, not vendor support or SDK cancellation. Its invalidateLiveAuthority call precedes stale-generation rejection; future host cleanup must not indiscriminately invoke it on a replacement owner.

## 7. Required API evidence table

| Type/API | Pinned ABI/static fact [B] | Official contract [C] | Current ASRA use [A] | Required retention [D] | Thread requirement | Lifetime guarantee found? | Bounded policy [D] | Remaining UNKNOWN [E] |
|---|---|---|---|---|---|---|---|---|
| KNSDK.makeTripWithStart | (KNPOI,KNPOI,List,String,Function2)→void; new trip via b2.a; g main post | Creates trip; fourth arg csId | G4×2, ordinary×1 | Inputs immutable/root-owned through async factory; success trip beyond callback | [B] bounded main completion; [E] no universal API thread guarantee | [B+C] reuse sequence supported, no absolute delivery guarantee | First accepted success only; retain exact object, wait lexical barrier | Every callback delivered/after-return not proven |
| KNTrip | Object + two interfaces; ordinary fields/config/routes/transId/guidance | Route-management state/start/goal/vias/config | G4 diagnostics/routing, ordinary routing/guidance | Strong exact root slot, same initialization lineage | [D] main SDK access, synchronized slot | Bounded A; no unlimited guarantee | No clone, serialization or global current-trip slot | Reinit/process/recreated-host survival |
| routeWithPriority | (priority,int,Function2)→void; captures receiver; response mutates receiver | Async route results | All three trips | Through route barriers; ordinary further through guidance | [E] requirement undocumented; [D] main invocation | [B] own asynchronous self-retention; [C] intended reuse | Track main child; no concurrent app mutation | SDK-wide thread safety/global isolation |
| initWithGuidance | (guidance,trip,priority,int)→void; view stores trip | Begins normal guidance with supplied trip | Ordinary normal branch3261 | Exact trip through call and ownership transfer | [D] main/current original view | [B+C] same-trip guidance use | Observation owner plus validated view own retained reference | Host lifecycle and start success not proved by return |
| guideNewDestinations | (trip,priority,Integer)→void; n2.e holds trip; routes again before start | Leaves safety mode for new guidance | Ordinary safe-mode branch3255 | SDK callback may outlive method return | [D] main/current original view | [B+C] reuse supported | Preserve exact trip; method return is submission, not SDK idle | Internal future callbacks/host cancellation |
| KNPOI | Parcelable/KNSerializable; fields beyond four; nullable rpFlag normalized | Constructor and routing flag/filter meanings | Owned inputs and search toKNPOI | Copied scalars plus reconstructed private inputs | [D] copy in accepted ingress, reconstruct/use in controlled context | [B] constructor provenance supports restricted copy | §8 exact projection/default provenance and rejection | Arbitrary indoor/hidden/non-default provider state |
| route result / KNRoute | JVM fields/getters; totalDist/totalTime ints; trip owns route map | Full-route metres/seconds | Metrics/diagnostics only outside SDK trip | No raw ASRA queue retention needed | [D] copy accepted callback | No broad raw-array lifetime guarantee needed | Validate first route, copy required scalars, discard list | Fresh-route equivalence/SDK idle not established |
| KNError | code/msg/tagMsg strings, extra Object; getters | Reference incomplete for lifetime | Error display/branch | No raw queue retention needed | [D] accepted callback copy | No broad raw-error contract needed | Sanitize code/msg; getter failure uncertain | Extra object's lifetime deliberately unused |

## 8. KNPOI fidelity — sufficiently specified restricted contract

[B+C] Four-field copying is insufficient for arbitrary POIs. Public route-affecting projection includes integer KATEC x/y, name/address (preserve current display semantics), nullable poiId, RPFlag, link filter and destination type, plus indoor/extension state. Pinned KNPOI also has internal linkId; route JSON emits a waypoint's linkId and linkFilterInfo.minorLinkProperty. Destination construction in the inspected route body supplies linkId=-1 separately. Internal accessors are not selected production APIs.

[A+B+D] Separate exact supported provenances:

1. **ASRA-owned current constructors:** G4 start/final and ordinary start/goal/vias are freshly built from name/x/y/address; the ordinary private entry has only candidate and deterministic callers at this source. Freeze those original scalar inputs before SDK escape. Pinned defaults are poiId=null, RPFlag="*", Destination, filter=None, indoor=null, linkId=-1. A later reconstruction must reproduce that known profile with fresh mutable POIs/positions/lists. Do not infer the profile for arbitrary KNPOI parameters. Current factories may alias original start/goal/element objects; future independent inputs remove that app aliasing.
2. **G4 provider/search conversion:** current extractor invokes the matched KNPoiAroundData.toKNPOI. Fresh pinned bytecode constructs a new KNPOI using first guide coordinates/RPFlag, name, road-address-or-lot fallback and poiId, with default indoor/filter; constructor sets Destination and linkId=-1. Non-null empty guide list throws in this converter; missing guide uses centroid fallback. Neither failure nor fallback qualifies an entrance. Require exact matched identity plus explicit selected entrance/guide and association under existing G4 evidence discipline.
3. During accepted ingress, capture all supported fields from the converted POI and copy the original guide evidence separately. Check the expected Destination/None/null-indoor profile and known unmutated conversion provenance; unknown/different source path rejects. Do not retain raw result/guide/POI across callback. Reconstruct with copied name/x/y/address/poiId/RPFlag and typed defaults, then compare the supported projection field by field before factory use. No search, re-geocode or invented flags.
4. Preserve VALUE/SDK_NULL/empty distinctions. Converted RPFlag may be "*" because the pinned converter's constructor already normalized a null guide flag; record guide-null and converted-"*" separately. Do not claim they are identical evidence. A raw POI projection with SDK_NULL RPFlag cannot be faithfully rebuilt by the selected scalar constructor and must reject, consistent with D092. No reflection write, JSON/Parcel manufacture or internal linkId accessor is authorized.
5. Non-default enums require a separately admitted supported mapping/round-trip; present indoor state or unknown linkId provenance is rejected here. The known constructor/converter paths establish -1 without reading a hidden field in production. A changed path that could mutate linkId breaks admission. No universal station reconstruction guarantee is asserted.

[D] This answers the current placement question without reopening D092 or borrowing B-origin's narrower constructor evidence. A separate general-POI audit is not the smallest next task: all actual three-site inputs have the known constructor/converter provenance above, and other inputs are excluded. Future implementation must prove extraction errors, null/empty distinctions, exact round-trip, default provenance and independent objects with appropriate offline evidence; no such test was run in D155.

## 9. Flow table and clearing points

| Flow | Creation context [A] | Known callback context [B] | Lexical-return relation | How long retained [D] | Next SDK method | Invocation policy [D] | Later guidance | Safe clear point [D] | Status |
|---|---|---|---|---|---|---|---|---|---|
| G4 factory #1 /725 | Within around callback | Factory g posts main | No cross-thread after-return proof; wait both barriers | Callback acceptance through route completion/normal-return and scalar capture | baselineTrip.routeWithPriority745 | Tracked main child; exact receiver | None | After route's app barriers and no selected continuation needs receiver; baseline metrics already copied | [B+C+D] bounded supported |
| G4 factory #2 /761 | Within baseline route callback | Factory g posts main | Same barrier requirement | Accepted viaTrip through via-route completion/normal-return and scalar capture | viaTrip.routeWithPriority789 | Tracked main child | None | After route barriers; queued diagnostics contain scalars only | [B+C+D] bounded supported |
| Ordinary factory /3171 | Explicit background Thread3170 | Factory g posts main | Callback may precede background return | Exact root/launch trip across accepted bind, factory return, route, queued main effect, guidance ownership transfer | route3197, then init3261 or new-destinations3255 | Tracked main route and original-host guidance | Same object | Clear root slot after validated guidance submission returns and original observation/view/SDK continuation owns exact reference; failure only after tracked cleanup settles | [B+C+D] payload supported; host proof OPEN |

[D] G4 may transfer JVM reachability to SDK's request closure at submission, but this audit selects the later route-barrier point so app diagnostics/settlement cannot lose their receiver. For errors/throws/missing callback, dropping a reference is never evidence of SDK completion. Uncertain lineage remains blocked; do not force finishRoot to clear memory.

[A+B+D] Ordinary periods: A accepted callback publishes; B original observation owner binds exact trip; C factory normal-return gate permits child; D route uses same receiver; E accepted route copies scalars; F queued main effect reacquires root context and validates original host; G init/new-destination submission returns. Object retention through A–G is supported. Binding/clearing authority of the host is the next audit. If the guidance callback has already moved pending to bound, that original bound owner must be recognized; do not reject solely because pending became empty.

[B] guideNewDestinations launches another asynchronous route internally. Its normal return is not guidance-start completion, physical SDK idle or cancellation. The SDK closure retains the trip, but can also retain the old view. Future host audit must address that callback surface; clearing ASRA's slot does not suppress it. This is a concrete known host obligation, not a new KNTrip lifetime failure.

## 10. Admission, observer and lifecycle boundaries

[D] Only accepted first `error == null && trip != null` may populate the root slot. Error+trip is CONTRADICTORY/uncertain and must not be retained/used. Null/null is MALFORMED_NULL with no trip retention. Reject duplicate ingress before getters, storage or replacement. Getter or publication failure records uncertainty. Slot cannot be replaced by another root, Activity or duplicate callback.

[A+D] Coordinator and TerminalTail contain ownership metadata, never SDK objects. TerminalTail observer captures and returns; it may not finish a root inline then throw. watchRoot exact-pair registration precedes escape; one adapter owns active gated lineage; ordinary close-refusal supplies explicit pending-launch cleanup. Staged factory()/asyncStep() null and ordinaryWorker() false are NON-AUTHORITATIVE, never permission, terminal failure or cleanup signals. D147 and D150 remain accepted without source change.

[C+D+E] Normal lifecycle forwarding (pause/resume/background/foreground) differs from SDK release/reinitialize/install and process death. Lifecycle support in the SDK does not prove that ASRA's old callback can act on a recreated host. Retaining a root object while its host is unavailable creates no UI/guidance authority. SDK reinit/release while a root is live invalidates this contract and must remain uncertain/blocking; no preservation is proved. Process restart uses fresh state; no serialized/replayed KNTrip/root selected.

[A+D] B-only candidate policy is separate: it intentionally does not retain callback candidate KNTrip. Nothing here changes B bridge, readiness, permit or discard behavior.

## 11. Decision table

YES below is always within the bounded contract; a negative search result is not universal proof.

| Question | Decision / evidence |
|---|---|
| Pinned AAR / classes.jar hash verified | YES / YES [B] |
| Ordinary JVM strong-reference retention structurally possible | YES [B] |
| Official callback-scope-only restriction found | NO in inspected references [C+E] |
| KNTrip dispose/release contract found | NO; SDK-wide KNSDKRelease exists and is excluded [B+C] |
| Native handle lifetime dependency found | No direct KNTrip handle/lease found; transitive native lifetime UNKNOWN [B+E] |
| route receiver intended for post-creation reuse | YES [B+C] |
| Official async route flow reuses generated trip | YES [C] |
| Official guidance flow reuses same trip | YES [C], pinned stores/captures it [B] |
| Factory callback always after lexical return proven | NO [B+D] |
| Callback synchrony defense still required | YES [A+D] |
| Factory main-post bounded evidence verified | YES [B] |
| Universal callback-thread guarantee | NO [E] |
| routeWithPriority thread requirement documented | NO in inspected references [C+E] |
| ASRA main-thread confinement needed by selected policy | YES [D], not vendor requirement |
| G4 #1 / #2 cross-return retention supported | YES / YES [B+C+D] |
| Ordinary through route / guidance supported | YES / YES [B+C+D], original-host condition |
| Activity recreation safety proven | NO [E] |
| SDK reinit survival proven | NO [E] |
| Raw KNRoute / KNError / search-result retention needed | NO / NO / NO [A+D] |
| KNPOI reconstruction sufficiently specified | YES for exact current constructor/converter provenance only [A+B+D] |
| Root-local KNTrip holder acceptable | YES [D], exact identity/synchronized/one assignment |
| Coordinator / TerminalTail stores raw KNTrip | NO / NO [A+D] |
| B callback policy changed | NO [A] |
| App-wide once enforced / SDK idle proven / real-call authorization | NO / NO / NO |
| Concrete payload evidence blocker remains | NO within admitted scope; arbitrary-POI/host/reinit guarantees excluded |
| Primary verdict | A |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |

## 12. Preserved evidence and exactly one next task

D153 implementation/test head `794e7848041bdc99c3c630f6d55df1eea3d080fe`; existing CI run **36114333892**, job **108004750574**: Model contracts **479/479 PASS, 0 FAIL**; Android full unit **PASS**; debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

D155 ran no tests/build/CI. Preserved counts: new focused15, focused57, relevant424, Android @Test469, unrelated Fuel45. Adapter product caller0; MainActivity/KNApplication/B integration0; production readiness/B permit issuer0/0; factories legacy3 + dormant B1 =4. Version0.5.21/code50; MASTER/PHASE v1.5; planning_dispatch=false; Fuel OFF. Current/synthetic S and physical SDK evidence are not next.

### NEXT EXACT TASK

**GPT-6 Astra / Medium — LEGACY ROOT HOST-GENERATION / ACTIVITY LIFECYCLE DESIGN / EVIDENCE AUDIT ONLY.**

Why smallest: payload reuse now has a sufficiently specified static contract; the remaining three-site placement question is which original host/launch may receive callbacks, cleanup and guidance effects after pause/destroy/recreation. A trip's reachability cannot answer that.

Minimum evidence for that single audit: map original Activity/observation owner/root/launch generation and SDK initialization lineage; trace queued callback/UI/main-route entry and both guidance APIs, including guideNewDestinations' internal async view capture; establish stale-host rejection and exact-owner cleanup without invalidating a newer launch; account for lost queues and live blocking ownership across lifecycle; decide whether a minimal host contract closes source-wise or identify one concrete residual prerequisite. Preserve D153 watchRoot/capture-only tail/ordinary cleanup and D155 payload/thread rules. No implementation, wiring, test/build/CI rerun, SDK/provider/device execution or readiness/permit.

Changed docs only: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. No source/test/version/workflow changes. Commit message carries [skip ci]. Verify remote main and STOP.
