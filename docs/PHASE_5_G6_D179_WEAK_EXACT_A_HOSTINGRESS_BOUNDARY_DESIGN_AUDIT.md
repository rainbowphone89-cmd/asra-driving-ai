# D-179 — Weak exact-A HostIngress boundary design / evidence audit

Date: 2026-09-26. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## Verdict and evidence boundary

**Verdict B. Concrete HostIngress prerequisite blocker YES: no usable process-owned SDK-lineage/init-request identity source exists in current product source.** D167's weak endpoint contract is refined below, not reversed. Choose a standalone attachment-scoped internal endpoint strongly owned by original A, with a clearable exact raw capsule. The smaller immediate successor is the dormant SDK-free process-owned lineage/init-request holder specified by D166 and narrowed in §2. HostIngress, proxy and production integration are not implemented or authorized here.

First remote-main gate matched `acfe22b91cb6cb2051f1afabe46f9875af959acc`. Verified ancestry: `a583ca319b9f2cc18ab549258ed534bb026fb1f5 → 75818e6ce54b28da31dd93597bd9a5789aa89dec → acfe22b91cb6cb2051f1afabe46f9875af959acc`. D178 changes exactly four documentation files, no source/test. Required documents and source were retrieved at this immutable head in the requested order. Fresh untruncated tree has no AGENTS.md; inventory covers all 35 main Kotlin files and 28 test-source files (27 Test.kt plus one fixture).

Current-source anchors below use **M** MainActivity.kt; **H** LegacyHostGeneration.kt; **C** LegacyGuidanceOwnership.kt; **E** LegacyGuidanceDelegateEpoch.kt; **F** LegacyGuidanceFirstStartAssociation.kt; **O** ActiveGuidanceSnapshot.kt, in app/android/app/src/main/kotlin/com/rainbowphone89/asra/ (cores under action/). Proposed names below are contracts, not existing APIs. D166/D167/D172/D175–D178 remain historical. D177 entry guard and accepted C/E/H/O/helper behavior are unchanged.

No Kotlin/test modifications, tests/build/CI reruns, SDK/provider/device calls, clean issuer, production FREE, proxy/setter changes, B/readiness/permit, Fuel, AWS/secrets or runtime activation. Official Android Looper documentation was read only to establish a future app-lane predicate; no vendor runtime evidence was added.

## 1. Current source and placement decision

M153 owns O; M157 is a per-Activity sdkInitialized Boolean; M158 is mutable naviView. M206–282 lifecycle methods already call observation discontinuity and SDK/view/audio operations, but do not mediate an endpoint. M1073–1116 initializes SDK, with only sdkInitialized at1074 preventing another request. Success sets the Boolean and invokes O.onSdkReinitialized / attachNavigationViewSafely at1112–1114. KNApplication installs SDK, but owns no lineage/request evidence.

M1122 creates a view;1125 publishes naviView;1126–1127 replaces canvas content;1128 resumes it. Catch and showCanvasPlaceholder can remove canvas children without clearing naviView (1138,1142–1150). Therefore even naviView === exactView is insufficient proof that this is the still-live attachment. M2963–2983 cancellation calls exact captured view.guideCancel through the old bridge and updates flags; it is not SDK drain or root settlement. M2986 onward resetGuidanceState changes app presentation, not endpoint identity.

M3133 captures view before asynchronous factory/route work. M3153 uses scalar O launch generation. M3192 binds pending trip on factory callback; M3201 delivers route completion to runOnUiThread;3202 tests scalar pending launch. M3217 resolves sharedGuidance,3218–3225 rejects null;3227–3232 sets six delegates to this Activity. M3255/3261 are NEW_DESTINATION/INIT. These are locations for future mediation, not current exact H/V/L protection.

| Candidate | Scope, retention, access and evidence | Decision |
|---|---|---|
| A: MainActivity itself | Private reads easy, but the same object survives view replacement, lineage change and multiple preparations. A weak reference to A cannot identify one immutable attachment; making A permanently detached would prevent any later eligible distinct attachment on that object. | Reject as endpoint. Activity may own endpoints and a narrow private-function port. |
| B: private inner endpoint | One instance can bind an attachment and proxy can hold it weakly. A↔endpoint cycle is not SDK-rooted through that weak edge. However implicit outer A reference cannot be cleared on detach; private access comes with unavoidable outer retention for any surviving endpoint. | Possible GC topology, but inferior timely clearing/test isolation. Not selected. |
| C: standalone internal attachment endpoint | Explicit immutable tuple, detachable raw capsule, A strong owner, proxy weak edge. Typed exact-host port enables private reads/effects without returning raw state. Fake identity and lifetime checks need no Activity instance. | **Selected.** |
| D: H alone or a resolving lambda/service locator | H lacks view/L/guidance/trip/family boundaries. A bound function in proxy violates retention; current-host lookup permits retarget. | Reject. No narrower substitute meets D167. |

H weakly references host/O and remains the sole H/claim-currentness authority. It provides exact process/generation, opaque claim/root checking and deterministic H→O mutation. It neither identifies a view attachment or SDK lineage nor forwards a family, performs UI/audio, or owns the observation read. It is reused, not renamed or duplicated by HostIngress.

## 2. Earliest blocker: production lineage evidence

**Production lineage evidence absent.** C.SDK_LINEAGE is a payload-free realm marker, not authentication of a vendor initialization interval. F.Original.lineage is Any supplied by a trusted caller, not an issuer. M's Boolean and scalar O generation cannot fill that role. No main-source holder records an exact outstanding SDK-init request and its accepted success. D166 §2 already selected a process-owned SDK-free lineage holder separate from individual roots; it remains a placement requirement, not implemented evidence.

Concrete unsafe schedule: A calls initialize while its Boolean is false; another permission/location entry or a new Activity B initiates another request before completion. Current code has no initializing sentinel (M1074,1155). Completions can arrive after host loss or out of order. Each closure can set its own Boolean and attach a view; a route-success assembler inventing a lineage token there cannot distinguish which accepted serialized initialization established the SDK interval. Dropping an old callback cannot undo overlapping vendor side effects. This is a source-permitted schedule, not a claimed observed SDK execution.

Why **B**, rather than include this in HostIngress: an attachment-scoped endpoint first assembles after trip/route success; init admission occurs earlier, across hosts and roots, and must retain exact request identity even when the requesting Activity dies. Minting a local token or comparing guidance/view at assembly cannot retroactively serialize initialization. The process holder is an independently bounded smaller seam with its own request lifetime. Conversely, the missing view-attachment token can be part of endpoint's local future attachment support at the existing view install/removal sites; it does not require a separate process request protocol. Lane and trusted assembly locations are identifiable below.

Minimum prerequisite, refining D166 without production wiring:

- One SDK/Android-free process-realm holder, initially unavailable, with at most one exact outstanding opaque init-request token and one current opaque successful-lineage token. Tokens have private construction and holder identity; no scalar reconstruction, raw SDK/Activity/O/root/view references, payloads, callbacks or registry.
- Exact request admission atomically makes old lineage unavailable and refuses overlapping admission. Return a new request identity only for accepted admission. A later trusted integration must perform this before vendor initialization and invalidate existing C/E/attachments before the external init expression. No holder callback invokes C/E/H or SDK.
- Only exact holder/request completion may publish a fresh lineage once. Foreign, duplicate or stale tokens cannot republish/revive an old lineage or clear a newer request. Exact-success publication is process evidence even if requester A is dead; it never authorizes effects on A or B.
- Separate confirmed finished failure from uncertain completion/throw. Confirmed failure leaves no current lineage; only a definitively completed request can cease blocking another admission. An uncertain outcome leaves lineage unavailable and admission blocked; timeout, Activity loss or a request-cancel label cannot prove completion. Do not add reset/recovery for uncertainty in this slice.
- Read-only exact current-token query; reinit admission invalidates the old token permanently. Snapshot success is not delayed authority. Fresh process instance is not a production reset or C clean issuer. Explicit unavailable/invalidation must never abandon an outstanding uncertain request to allow overlap.
- Constant-size synchronized state only, no user function under lock, no cross-core calls. Holder may be constructed/tested dormant; do not attach it to KNApplication/MainActivity or execute SDK init.
- Deterministic fakes must cover initial unavailable; exact success; wrong holder/request; duplicate completion; overlapping admission refusal; reinit old-token invalidation; confirmed failure; uncertainty blocking; no host dependency; no revived token; constant-size and zero SDK/app effects. These are groups, not an @Test prediction.

The holder will still require separately reviewed future init-site mediation before it supplies production evidence. Implementing it alone must not be reported as product lineage enforcement or permission to construct a live endpoint today.

## 3. Immutable attachment and trusted pairing

One endpoint binds precisely:

| Component | Fixed evidence / pairing |
|---|---|
| Helper.Binding | Exact C, Attempt, sealed Identity and E from Binding.reserve; never a caller-substituted epoch |
| H ownership | Exact ProcessOwner, LegacyHostGeneration, opaque LaunchClaim and LegacyRoot |
| Host graph | Original Activity A, exact O, and a typed port belonging only to A |
| Vendor objects | Exact original trip, resolved guidance and KNNaviView, all by === |
| View attachment | Opaque app-owned attachment token for that exact A/H/view/L install; active-token identity, not merely naviView |
| SDK lineage | Exact accepted process-holder lineage token plus its issuing holder; never Boolean or C marker alone |
| C identity | Mode and role markers for root, claim, lineage, guidance, trip, host generation, view attachment, delegate epoch, paired exactly once to the above |

The endpoint does not authenticate an arbitrary public tuple supplied by a proxy. Future trusted assembler is private/internal to original launch integration and receives the already-captured root/claim/prepare identities. Validate exact H CURRENT, bound exact trip and current L/V; compare late mode to prepared mode; resolve guidance; mint only the remaining role markers; seal via Binding.reserve exactly once. Preserve earlier root/host/view/lineage markers paired when prepared: do not remint them at route return to hide changed identity.

**Construction point:** on the serialized final route-success delivery in M3201–3226, after current trip/route checks and nonnull guidance resolution at3217–3225, before the first controlled delegate installation replacing M3227. This is the earliest final assembly point with all raw objects and sealed Binding jointly available in the selected future integration. Current M does not yet have root/claim/L/V evidence there; those are prerequisites/accepted later wiring, not inferred from scalar launchGeneration.

A private one-time assembly capsule records the mapping; no global marker→object map, no public constructor accepting arbitrary raw tuple. Production pairing truth derives from the guarded creation sites and exact capture chain, not an equals check or the mere existence of a marker. Fake wrong pairing must refuse at assembly; raw substitutions at delivery refuse by ===. Missing H/root/claim/view/L, trip/guidance mismatch, wrong role/mode or failed reserve/seal means **no endpoint and no proxy installation**, not an apparently attached inert placeholder. If a partial preparation already exists, its authorized owner performs exact no-entry cleanup; endpoint does not reset C.

Create the endpoint/proxy before controlled six-slot install; E install/arm and exact consumed rules still reject synchronous pre-entry callbacks. Endpoint ATTACHED means raw attachment is held, not that C ENTER or presentation is authorized.

## 4. View, guidance and trip identity

Future A holds one app-owned current view-attachment token paired at actual successful installation with exact view, host generation and established lineage. Before assigning/replacing naviView, removing canvas content (including placeholder/catch paths), explicit detach or lifecycle/lineage invalidation, retire the old token and endpoint. Do not issue an active token for a failed partial installation. At callback delivery require both current token === stored token and current naviView === stored view, plus original A/H/L facts. This prevents a removed-but-still-referenced view from passing.

A view replacement or even detach/re-attach of the same view object requires a new attachment token and, only if independently eligible, a new endpoint. The old object cannot revive on resume. Token state is local attachment fact, not a competing H lifecycle ledger.

Before any callback SDK getter/app effect require callbackGuidance === stored exact guidance. Do not call sharedGuidance at delivery to substitute the current singleton; mutable guidance.trip alone is not callback identity. Observation trip must separately be === stored exact trip. F.Original receives precisely that trip; no equals(), scalar recovery or replacement. Callback payloads remain invocation-local and confer no identity by themselves.

## 5. Retention and lifetime

```mermaid
flowchart TD
  SDK["SDK"] --> Proxy["One six-interface proxy"]
  Proxy -. "one WeakReference" .-> Endpoint["Exact attachment endpoint"]
  A["Original A"] --> Endpoint
  Endpoint --> Capsule["Clearable exact raw capsule"]
  Capsule --> A
  Capsule --> Raw["Exact O / view / guidance / trip / port"]
  Proxy --> Core["SDK-free C / E / markers"]
```

Selected raw-reference policy: endpoint holds one immutable strong raw capsule while attached, plus SDK-free fixed evidence. A strongly owns its exact endpoint. The capsule may hold A/O/view/guidance/trip and a typed A-bound port; this graph is never in proxy, C or E. H keeps its existing weak host/O references. No reason to add independent weak references to every raw component: A's live attachment should own them consistently. Clearing one capsule releases all raw fields owned by endpoint.

An A↔endpoint cycle alone is collectible when no strong external root reaches it. SDK→proxy→weak endpoint provides no strong path to A. Other vendor view/q captures remain outside this guarantee, as D167 states; this is not global SDK leak freedom. A promoted endpoint or capsule on the callback stack can temporarily retain A until that call unwinds, but does not retain permission after detach.

Minimal irreversible state: ATTACHED(capsule) → DETACHED(null), e.g. one atomic nullable capsule with a one-way getAndSet(null); no setter restoring it. Proxy has its own permanent detached bit and may clear the same weak reference. A drops its endpoint slot only if it is that exact endpoint. Strong capsule reference cleared on detach, no raw tombstone diagnostic, no retained Original/outcome payload/observation/closure. New eligible attachment requires a new endpoint; an old proxy never learns it.

## 6. Detach order and lock graph

All authority-changing product H/C/E/V/L transitions and endpoint delivery run on the main app lane. A narrow atomic state supports safe publication/inspection; it is not permission for an off-lane lifecycle writer. No queue/wait/post policy is introduced for callback ingress.

At host loss, view replacement, claim retirement, reinit admission, pre-entry cleanup or explicit retirement:

1. Publish exact E loss where applicable and **E.revoke before any external slot getter/setter**. Record C host/lineage disarm or loss and exact H lifecycle/claim action as appropriate, in separate completed calls; no core monitor spans another external operation.
2. Set proxy permanent detached flag (and optionally clear its weak reference).
3. Atomically remove endpoint raw capsule; clear A's exact endpoint slot / invalidate exact view attachment. Any earlier promoted local must see logical refusal at the next boundary.
4. Perform all six exact-own compare/detach/readback operations using only cleanup-local exact guidance/proxy references, outside monitors. Foreign slots are not cleared. Record E cleanup results, including the throwing-setter slot, with existing sticky-failure behavior. Captured callbacks during cleanup see revoked E first.
5. Drop cleanup locals. No revival even if clearing slots fails or vendor still holds proxy.

The trusted retirement owner can capture cleanup-local references before raw clear without calling SDK; endpoint itself does not own C cleanupSucceeded/FREE. On lineage invalidation, holder unavailability and E/C loss are published in the same no-external-seam lane segment before vendor init. On lifecycle loss, E refusal precedes SDK/view/audio calls in M lifecycle regions; H supplies exact original-owner clearing. On claim supersession, retire old epoch before a new launch can externally act. No arbitrary off-lane mutation can be relabeled safe by an atomic bit.

No endpoint monitor is held for H/O mutation, SDK getter, view/UI/TTS/audio, a port call or other external code. Atomic capsule reads/swaps finish first; C/E queries finish before H; H→O deterministic association remains the only selected nested host/observation edge. Refuse inherited exact O monitor at endpoint entry before querying H, and preserve F64's D177 guard; caller also must hold no private C/E/H monitor. H is authoritative for H/claim truth; endpoint stores only exact raw identity and its own irreversible attachment lifetime.

A detach during an external effect cannot undo that already executed call. It cancels the next effect even if a strong endpoint/capsule remains on stack. A queued loss on the same lane executes at the next turn; synchronous reentrant loss can occur at external seams, which is why every subsequent effect rechecks. Never insert a user callback into F's deterministic H.bind(true)→receipt→C history sequence.

## 7. Promotion, lane and API

Selected Android production lane predicate: obtain nonnull main = Looper.getMainLooper(), then require Looper.myLooper() === main. Android defines main looper as the application's main-thread looper, myLooper as current-thread looper (null without one). This is implementable without vendor callback-thread assumptions. Current M uses runOnUiThread in init and route delivery, but current raw delegate overrides do not establish this gate. Source: [Android Looper API](https://developer.android.com/reference/android/os/Looper), checked 2026-09-26. Predicate is future design; no Android/runtime test was executed.

Future callback order:

1. Check lane first. Off-lane → immediate no-effect refusal; voice false. No payload storage, posting, blocking or delayed permission.
2. Check proxy permanent detached flag and SDK-free exact Binding/E/install/arm/revocation/consumed prerequisites; ordinary family also needs COMMITTED/ACTIVE. No SDK getters.
3. Promote exactly its one weak endpoint once to a stack-local. Null → inert refusal, voice false; no resurrection/currentActivity lookup.
4. Endpoint verifies it belongs to that fixed Binding/proxy epoch, still ATTACHED, callback guidance === exact guidance, no inherited O monitor, exact H/claim/root/A/O, current V token/view and current L token. Recheck proxy/E after promotion. weak.get is reachability, never authority.
5. Acquire family-specific E gate/claim (first-start claim is acquired by F, not twice); validate current attachment again before reads/effects.
6. Execute only the synchronous exact-original chain. Recheck E token, endpoint and H/V/L/guidance after each external seam before the next effect; release delivery/end token and local references in finally. No context escapes to another turn.

| API candidate | Decision |
|---|---|
| Return raw Resolved(A/O/view/...) | Reject: easy storage and delayed reuse; object would look like durable authority |
| Synchronous block/lease exposing raw context | Better lifetime syntax but arbitrary block can capture raw graph or inject authority; not the product interface |
| Family-specific synchronous ingress methods | **Selected:** endpoint owns first-start/ordinary/end/voice orchestration; arguments are callback-local raw payloads and exact immutable core association, results bounded status/Boolean only |
| General lookup/service locator | Reject: enables retarget and authority injection |

Family-specific operations can share private guarded helpers, but expose no raw context getter, arbitrary Original, arbitrary freshness callback, user effect lambda or stored resolved lease to proxy. A private typed host port bridges MainActivity's private read/UI functions; it is held only inside clearable capsule. It never discovers another Activity or returns current replacement objects as authority. Dormant fakes can model this port; trusted future Android implementation stays bound to original A.

## 8. First-start and later families

Endpoint constructs F.Original invocation-locally from its fixed capsule and exact Binding. Proxy cannot supply an arbitrary Original or readAppFreshness truth. Endpoint's private freshness predicate checks ATTACHED capsule identity, exact original host/O/claim/root, H.effectAtDelivery CURRENT, exact active V token and naviView reference, exact issuing holder/current L, and callback/stored guidance identity. It is read-only; it selects no replacement and mutates no O/H/C/E.

readObservation belongs to original A's trusted narrow port, using private M450–498 observation logic on exact callback guidance. Only after endpoint/epoch/lane/guidance gates and F's own claim/freshness checks. It runs outside C/E/H/O and endpoint monitors; no enclosing O.capture. The present M450–498 routine performs several getters without endpoint checkpoints, so it cannot be adopted wholesale as a guarded product port: future port must recheck exact attachment/E/H/V/L/guidance between external getters and stop the remaining reads after loss, while preserving its copied projections. F's post-read check is an additional association fence, not permission to keep reading after a detected detach. Raw getter results/SDK graphs are temporary; F's freeze validates original trip and detaches required goal/vias/configuration into app-owned values before deterministic H→O association. A future port must preserve this copied-data boundary, not cache the observation or inject SDK access into H.bind.

**HISTORY_COMMITTED is history only.** After F returns, first-start presentation must acquire/recheck eligible E delivery, exact consumed tuple/C current-interval classification and endpoint/H/claim/V/L/guidance before original view.guidanceGuideStarted; recheck after that external call before guidanceActive, safeDrivingAfterCancel or each UI effect. No history result overrides a nested end/loss. Endpoint does not duplicate E's start, presentation, install, delivery or terminal states.

Ordinary callback boundary is sufficient for later route/location/progress/safety/around-safety/CITS and audio effect chains: fixed consumed tuple, E installed/armed/COMMITTED/ACTIVE, fresh original attachment/H/V/L/guidance, C exact-current interval, then one E DeliveryClaim. Nested ordinary callbacks refuse without queue. releaseDelivery belongs in finally. Pending-launch predicate is not an ongoing gate after O becomes BOUND.

Ended uses E.claimEnd to latch ENDED before effects. Remaining terminal effects require that exact EndClaim and E.endEffectsStillCurrent plus fresh original endpoint/H/V/L/guidance, not ordinary ACTIVE. An end before start may latch closed but grants no active view/UI reset. Duplicate ended cannot create a new endpoint; releaseEnd in finally. Do not detach raw capsule merely because claimEnd ended presentation before its authorized terminal chain finishes.

Voice true requires E.voicePermission == MAY_QUERY_CURRENT_HOST, exact endpoint/current view and permitted delivery claim, current checks before query and final E/attachment/H/V/L/guidance check after view returns true. Once holding a DeliveryClaim, use deliveryStillCurrent for that claim (voicePermission itself denies while a claim is held); release in finally. No cached positive answer. Stale, missing, detached, wrong-guidance, off-lane or reentrant busy → false. This defines boundary sufficiency, not the full 17-family implementation.

## 9. Refusal schedules and forbidden authority

| Schedule | Required result |
|---|---|
| A stale/destroyed → B current | Old endpoint rejects/null. No B host/O/view/claim lookup or replacement Original |
| Same A, new view or placeholder removal | Old V token retired and endpoint permanently detached, even if old naviView reference remains |
| Same A/view, new SDK initialization | Old L unavailable before external init; old endpoint never adopts new L/guidance |
| Original claim retired/superseded | H refuses original claim; E CLAIM loss and old endpoint retirement, no currentClaim substitution |
| weak.get null / GC | Zero SDK reads/effects; voice false; no recreation |
| Promote → external read/view call → detach/loss → next effect | Stop next effect; local strong reachability is not permission |
| H CURRENT snapshot → external seam → H loss | Fresh second-effect check refuses; snapshot never carried across turn |
| Pre-entry cleanup | Revoke/detach old endpoint/proxy; only independently proved no-entry disarm + six-slot cleanup + producer/root cleanup can permit successor, which gets entirely new E/proxy/endpoint |
| C ENTER/CONSUMED → loss/end | No successor handover under current strict one-escape envelope; no reuse/reset/FREE |
| Assembly failure | No endpoint/proxy install; authorized preparation owner handles exact cleanup, never fabricate lineage |

Endpoint has no root settlement, TerminalTail, C FREE/reset, B reservation, readiness/permit, Fuel dispatch, waypoint mutation, factory completion, SDK release/drain/idle proof or app-wide once authority. It is only callback-delivery containment. One endpoint has constant-size identity and state; no registry, event log, payload list, callback closure list or raw observation history. Repeated no-entry preparations may leave inert proxies retained by vendor; app holds no growing list and does not claim vendor retention is bounded.

## 10. Future deterministic fake evidence

These 27 groups are deferred boundary evidence, not tests added/run or a predicted @Test count. Use real accepted H/O/C/E/F where applicable and controlled lane/host/lineage/view fakes; no runtime GC timing dependency (weak-reference cleared case is deterministic, actual collection only supplemental).

| # | Required case group |
|---|---|
|1|Exact attached endpoint promotion and eligible family success|
|2|Weak endpoint null: SDK reads/effects0|
|3|Detached endpoint: reads/effects0|
|4|Duplicate detach inert and raw capsule stays null|
|5|Old A endpoint cannot target B/O-B|
|6|Same A/new V token or removed old view rejects|
|7|Same A/new lineage rejects permanently|
|8|Retired exact H claim rejects; no scalar substitution|
|9|Wrong raw guidance refuses before any SDK getter|
|10|Wrong view reference refuses even with matching host|
|11|Wrong marker/raw assembly pairing refuses; no arbitrary public tuple|
|12|Off-lane rejects without post/wait/queue|
|13|Voice stale/off-lane/null false; no cached positive|
|14|First start constructs exact F.Original internally|
|15|Successful history still requires independent presentation checks|
|16|Loss during read stops association/effects and balances event|
|17|Loss after history before view stops view/UI|
|18|Local promoted strong reference does not defeat detach|
|19|Proxy structural field graph has no strong endpoint/A/O/view/closure edge|
|20|No endpoint resurrection/currentActivity lookup|
|21|Pre-entry exact cleanup leaves captured old proxy inert|
|22|Post-entry successor/retarget denied|
|23|Constant-size/no registry/observation or payload retention|
|24|No external read/effect or H/O operation under endpoint lock|
|25|Exact weak-clear/GC-null semantics; no GC timing assertion required|
|26|Reentrant callback/detach during external seams, no duplicate association|
|27|H CURRENT then loss denies second effect|

Additional brackets within these groups cover failed partial view install/placeholder with retained naviView, wrong process/holder, install-time callbacks before consumed, end-before-start, claim release on throw and final voice freshness.

## 11. Fresh structural inventory and evidence limits

All 17 current M delegate families still handle raw callbacks directly on Activity: guidanceGuideStarted; guidanceCheckingRouteChange; guidanceRouteUnchanged; guidanceRouteUnchangedWithError; guidanceOutOfRoute; guidanceRouteChanged; guidanceDidUpdateIndoorRoute; guidanceGuideEnded; guidanceDidUpdateRoutes; guidanceDidUpdateLocation; guidanceDidUpdateRouteGuide; guidanceDidUpdateSafetyGuide; guidanceDidUpdateAroundSafeties; shouldPlayVoiceGuide; willPlayVoiceGuide; didFinishPlayVoiceGuide; didUpdateCitsGuide (M3291–3456). Started/seven route families/ended/location/progress use old bridge; safety/around-safety/voice3/CITS are direct. Voice query currently defaults true if view absent. This inventory does not implement or re-audit D167's whole family matrix.

| Surface | Fresh current source state |
|---|---|
| C / E / F product callers |0 /0 /0; core-to-core references are not product wiring|
| HostIngress / six-interface proxy |0 /0|
| MainActivity / KNApplication helper or epoch refs |0 /0|
| Direct Activity delegate setters |6 (M3227–3232)|
| INIT / NEW_DESTINATION |1 /1|
| Direct startWithTrip / startWithoutTrip |0 /0|
| Legacy / dormant B / total factory expressions |3 /1 /4 (M725,761,3171; BOnlyRealFactoryBridge121)|
| Production ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED|
| App-wide once / SDK idle |OPEN, NOT ENFORCED / NOT PROVEN|
| Real-call authorization |NO|
| G6-ACTIVE / G6-EXEC |OPEN / OPEN|
| planning_dispatch / Fuel |false / OFF|
| versionName / versionCode |0.5.21 /50|

Fresh textual @Test inventory: F18; O24; H42; C46; E36; C/E82; Android614; relevant569; unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36). FuelStationEvidenceAdmission24 remains relevant. D179 adds0 tests and executes0 tests/builds/CI.

Inherited D177 exact implementation `a583ca319b9f2cc18ab549258ed534bb026fb1f5`, run36234899913/job108384778570: model479/479 PASS,0 FAIL; Android full unit PASS; debug build PASS; artifact upload FAIL storage quota; overall FAILURE. D178 verified that evidence; D179 does not rerun or claim a new focused/CI result. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

## 12. Exactly one successor and STOP

**NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT PROCESS-OWNED SDK-LINEAGE IDENTITY / INIT-REQUEST HOLDER IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Scope is §2's smaller SDK/Android-free holder and its deterministic tests. No HostIngress/proxy implementation, MainActivity/KNApplication wiring, init execution, clean issuer, production FREE, changes to C/E/H/O/F or adapter/coordinator/B, readiness/permit, Fuel, SDK/provider/device, AWS/secrets or runtime activation. D166's existing lineage choice is refined, not a new independent architecture or G6 replanning. This successor is selected, not started.

Changes are this audit plus minimal authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. ASRA_DECISIONS, MASTER, PHASE PLAN and all historical audit files remain unchanged. Documentation commit SHA and reverified remote main are reported at closeout. STOP.
