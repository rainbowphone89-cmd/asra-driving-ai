# D209 — Dormant original-A port / per-getter and effect checkpoint design audit

Date: 2026-09-27 KST. DESIGN / EVIDENCE / DOCUMENTATION ONLY.

## 1. Verdict and source boundary

**Verdict A; concrete smaller prerequisite blocker NO. Dormant implementability YES, with the limited private structural additions below.** This freezes an implementation design; it does not implement the port, mediate current MainActivity writers, or authorize product calls.

Input remote main was checked first and matched `7c8077053f05f7eaf26e38ab9971501961e30751`. The current handoff selects this exact audit. D208's bounded proxy/SlotPort verdict is preserved. No source, test, Gradle, MainActivity, KNApplication or core change; no test/build/CI rerun, SDK lifecycle/provider/device execution.

Notation: M=app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt; action sources are in the sibling action directory. All M line anchors refer to input main. Read only the current prefix, D208, relevant D200 port/family/voice/retention/composition clauses, HostIngress checkpoint/freshness/orchestration, Proxy, SlotPort and the requested M seams. Additional focused reads: F.freeze and O observation types/onGuidanceStarted to determine actual required copied values; P and factory/terminal accounting APIs to distinguish accepted producer evidence from diagnostic counts. No whole-history review.

Decisive facts:

- M153–185 owns private O, W, guidance/destination flags, TTS/recognizer/focus/utterance state. M131 and M UI declarations are private. A top-level class cannot directly access these Kotlin private members.
- M1120–1151 assigns naviView and removes/adds canvas children; placeholder removal can leave naviView nonnull. Parent membership is independently necessary.
- M3150–3283 uses local launchGeneration, view, trip and final route handler. It does not currently hold the dormant typed key/root/claim/mode, accepted-producer scope or endpoint publication slot.
- M450–655 chains unguarded SDK getters and broad Throwable helpers. Those helpers cannot be reused wholesale.
- M3419–3436 has the voice preemption chain; M2888–2893 clears the currently stored focus reference after an external abandon. M178–185 has no voice revision/ownership identity. Utterance String and elapsed timestamps are not such an identity.
- Existing HostIngress already provides phase-specific checkpoints and orchestration. No OriginalAPort signature/core change is necessary.

## 2. Placement, future files and exact retention

Choose **B: private nested, non-inner `MainActivity.LegacyGuidanceOriginalAPort` implementing `LegacyGuidanceHostIngress.OriginalAPort`**, in M. Constructor fixes an explicit `private val original: MainActivity` and one immutable original-pair descriptor. It never resolves another Activity.

| Option | Decision |
| --- | --- |
| Top-level LegacyGuidanceOriginalAPort.kt | Reject for this slice: cannot access M's private fields; would require broad accessors or a bridge. |
| Private nested implementation with explicit original A | Selected: Kotlin lexical private access, no public/internal host facade, no implicit outer plus duplicate A field. |
| Top-level adapter + private typed bridge | Not selected: adds a second protocol/ownership surface without solving a missing core operation. |

Future implementation scope: M private dormant declarations only and new `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOriginalAPortTest.kt`. The private nested port and its private small state types remain in M; no top-level production adapter file is required. Existing P/C/E/F/H/L/V/O/HostIngress/Proxy/SlotPort source and tests remain unchanged. No new Gradle dependency is anticipated: inherited Robolectric/Mockito suffice.

Permitted structural additions to M are initially null fields for original pair, accepted producer and endpoint publication, plus a private voice revision slot and the private nested implementation/state types. No existing callback, listener, launch path, lifecycle body, initializer, delegate setter or product helper calls them. No adapter is constructed by product code. Thus dormant code can compile/test before product migration; this is an explicitly limited future structural edit, not permission to modify M in D209.

Strong graph while attached: A's endpoint slot→HostIngress→RawCapsule→port→exact A. Port is stored nowhere else durably. Its immutable pair descriptor contains RawCaptureKey/root/claim/mode and **weak** exact W/trip references; no raw strong W/trip/guidance duplicate or closure. O is compared to original.activeGuidanceObservation. There is no port guidance field: HostIngress has already checked exact capsule guidance before calling readStart/forwarding; g is a same-call argument only.

A holds the exact pair descriptor by identity for comparison, not a map/registry/history. It never stores port/Checkpoint/SDK observation/callback payload. The fixed weak W is promoted once per method invocation; it is never replaced by a later original.naviView lookup. RawCapsule keeps the attached pair alive; weak-null denies. No successor retarget API.

Detach clears capsule before dropExact; that breaks endpoint→port→A even if a proxy retains the detached endpoint weakly or other code retains the endpoint itself. Promoted invocation locals can live until unwind. A closed Checkpoint still contains a raw stamp and an enclosing endpoint: authority=false does NOT mean raw references were erased. Confinement is mandatory, not unconditional leak freedom.

## 3. New private local state and non-checkpoint methods

Freeze a private `OriginalPair` descriptor, made only in the trusted same original-A launch preparation/composition stack: key, root, H claim, preselected Mode, weak W, weak trip. All identity fields immutable. It has one private publication-used bit; false→true only. This is one attachment lifecycle record, not a second C/E claim ledger. A successor requires a fresh descriptor/key and separately authorized preparation; no record is retargeted or reset.

Freeze a private `AcceptedLaunchScope`: exact pair identity and active Boolean, one original accepted final-handler invocation only. Creation belongs inside the genuinely accepted producer branch, after exact H claim/bound-trip association; close in finally before handler exit. It has no arbitrary callback, raw payload or async continuation. A's acceptedProducer field must be the same scope. No admission.inspect count, call-phase guess, SDK getter or new admission authority is used. The dormant tests construct genuine isolated core evidence; future product integration must connect this scope to actual accepted accounting, not merely set active=true from any SDK callback.

Pair lifetime and producer lifetime are separate. The pair remains after accepted handler exit for active callbacks; producer active permanently ends. Removing P's one-time raw capture during consumeCapture must not erase the exact pair descriptor or be mistaken for loss of the producer's active stack. No call back to source.matches after consumption.

| Existing port API | Frozen mapping |
| --- | --- |
| isOnOriginalLane | Capture Looper.getMainLooper(); main!=null && Looper.myLooper()===main. No post/wait. |
| matchesLocal(host,O,W,T,endpointOrNull,key) | Field/reference-only: host===original; O===original.activeGuidanceObservation; original.originalPair===fixedPair; key===fixedPair.key; supplied W/T are fixed weak identities; original.naviView===W; publication slot===endpoint, or empty when endpoint is null. No SDK/UI getter, O/H call or checkpoint recursion. Never depend on guidanceActive/destination/navigationVoiceActive: authorized presentation changes these. |
| launchProducerCurrent(key,root,claim,trip,mode) | Same exact active accepted scope, same pair/key/root/claim/trip and preselected mode. Read-only local references/flags; no replacing producer. Required only INSTALL/ARM as existing core specifies, never added to active FIRST/DELIVERY/TERMINAL. |
| parentMatches(W) | Reject non-fixed W by identity, then one physical read `fixedW.parent === original.canvasHost`. No indexOfChild/second view lookup. HostIngress brackets this seam with basic fences. |
| publishExact(endpoint,key) | On original lane, current fixed pair/key and active composition/producer, slot empty and publication-used=false: field-only set used=true and slot=endpoint. No external call/parent getter. Trusted compose alone calls it after actual P transfer; tuple possession is not transfer authority. |
| dropExact(endpoint) | On original lane, only if original.endpointSlot===endpoint clear it. Clear pair/producer slots only if they still refer to this fixed pair/scope. No parent/core/SDK call. A stale drop cannot erase a successor. publication-used never resets. Return false for mismatch. |

Future trusted composition uses actual P.assemble and same-call candidate as before. A lexical composition-active bit on AcceptedLaunchScope is set immediately around compose and cleared in finally; publish requires it, while install/arm producer checks require the still-active accepted handler. No new public constructor/fromEvidence endpoint path. Fixed W/T already come from the exact prepared pair; guidance is still selected once by the actual assembly source and remains capsule-owned. Port construction never obtains sharedGuidance.

On composition failure before publication the trusted owner clears only its exact leftover pair/scope in its existing cleanup obligation. On success A endpoint slot is the durable owner. Discarding Attached requires detach; no factory retry/automatic FREE.

## 4. Universal checkpoint and abort discipline

Checkpoint exists solely as a parameter/local during one synchronous port invocation. No field, collection, saved lambda, coroutine, Handler/post, thread handoff, future/retry or async callback may retain it. Port does not close or construct it; HostIngress closes in finally.

For each external getter, SDK collection iterator operation, enum/string projection, exact view call, widget setter, TTS/focus/recognizer operation:

1. Require checkpoint.valid().
2. Check local revision/reference predicates **after** valid(), because valid itself performs the external parent read and can reenter.
3. Execute exactly one external operation against an already captured exact object.
4. Require checkpoint.valid(), then repeat local predicates.
5. Only then perform the next operation or local write.

Use a private ordinary Exception abort (no payload/message interpolation) for Unit chains on any lost gate/local ownership. Let HostIngress's existing catch deny/detach and stop subsequent forwarding. Merely returning from beforeVoiceWill on local revision loss is insufficient: the core could see a still-valid family checkpoint and forward will. readStart/readLocation return null on ordinary Exception or lost gate; queryVoice returns false. Never catch an abort as optional-null and continue. No fatal Throwable recovery and no rollback.

Each local state write also checks immediately before it; capture/check/write without another external operation between comparison and write. Captured primitive display values cannot be carried past a reentrant effect and then blindly written; re-read original fields after each fence or validate the corresponding local identity. No lock is held across checkpoint or external effects.

This is app/attachment freshness, not a provider-wide atomic snapshot or proof of arbitrary simultaneous SDK mutations. SAME_CONTEXT/SDK atomicity remain unproven.

## 5. readStart exact getter/copy map

Source M450–589 and F155–189 define the required projection. g must be KNGuidance and originate from this capsule's HostIngress invocation; no shared/current getter. T is the fixed weak trip promoted on this stack. Every listed getter/projection is separately before/after guarded. Stop on loss/ordinary Exception; no partially assembled success.

Frozen order:

1. `g.trip` → local SDK trip; require nonnull and `=== T`.
2. `trip.goal` → require nonnull. Copy POI as below.
3. `trip.vias`. Genuine null produces SDK_NULL (F/O permit it only against recorded empty stops). Otherwise acquire iterator, then each hasNext/next separately fenced; copy each nonnull POI in order into a new app-owned list. No wholesale SDK map/toList. Invalid element/copy failure aborts entire read.
4. `g.routesOnGuide` → local only. If nonnull, iterator/hasNext/first next separately fenced; obtain first route for option projection only. Do not copy/store the raw route list. Genuine null/empty has no primary route and preserves SDK_NULL route option values; an exception is never relabeled null.
5. `trip.routeConfig`. If value, copy config fields in §5A; genuine null remains SDK_NULL configuration.
6. `trip.useMultiRoute` → copied Boolean.
7. If first route exists: `route.priority` then its existing string representation, and `route.avoidOptions` → copied String/Int. Absent route gives SDK_NULL for these two, as current source does. No default requested priority is substituted.
8. Final guarded `g.trip` reread must still be exact T, then final checkpoint and construct the invocation-local observation. This extra exact relation check is not a claim of transactional SDK configuration.

POI copy order for goal and each via: `poi.pos` (nonnull required), captured position `.x`, `.y` (Int); `poi.poiId`; `poi.rpFlag`; `poi.linkFilterType` then its toString; `poi.destinationType` then its toString; `poi.indoorInfo` presence only. Null ID/rpFlag is represented SDK_NULL, not empty text. Nonnull indoor data is VALUE_PRESENT_UNSUPPORTED; because goal/stops require supportedProjectionComplete, return null instead of a successful incomplete association. No raw POI/position/indoor object escapes. Getter throw/loss returns null, including optional-field read failure; genuine nullable absence alone is allowed.

### 5A. Exact route configuration projections

Read and retain option objects only locally: `config.freightOption`, `config.autonomousDrivingOption`, `config.preferredRouteOption`. Then guarded scalar getter/projection order:

- carType→toString, fuel→toString, useHipass, usage→toString;
- carWidth, carHeight, carLength, carWeight;
- freight presence; if present: avoidUTurn, avoidLaneCnt, avoidWaterProtection, avoidCityRestriction→toString;
- autonomous presence; if present: useAutonomousDrivingLink, oddId;
- preferred presence; if present: predefinedOptionType→toString, predefinedOptionExtra.

Each arrow is a separate guarded operation. Absent nested options produce SDK_NULL presence and SDK_NULL associated reads, following M548–576, never fabricated defaults. Existing typed scalar projections/configuration completeness and F/O supported/unsupported semantics remain unchanged. Any getter exception/loss aborts rather than succeeding with READ_ERROR fields; this is the frozen fail-closed reader policy. Actual enum representations follow current source; do not use enum ordinal or name as a substitute.

The result is ActiveGuidanceSdkObservation with copied goal/vias/configuration and **only the exact tripLocalReference retained invocation-locally for F identity**. F.freeze immediately validates/copies and never durably stores this SDK read object. A literally raw-free result is impossible with the existing exact-trip contract; this explicit exception is retained, not hidden.

Unused diagnostics are omitted per D200 §4: no guideState, passedVias(), remainDist(), remainTime(), route.drkey getters. Set guidanceStateAvailable=false, routePresent=false, routeLocalReference=null, rawRouteReferences=UNSUPPORTED, routeKeyPresent=false, passedVias=UNSUPPORTED and remaining diagnostics UNSUPPORTED with fixed reason OMITTED_FIRST_ASSOCIATION. No raw route object/list in the result. These unavailable diagnostics are not used by F.freeze; they must not be presented as an ordinary full live/planning snapshot. Required goal/vias/options are never omitted to manufacture a match.

## 6. readLocation exact map and O ownership

Source M522–537. Type-check same-call payload as KNGuide_Location after gate. Frozen sequence: locationForPrimaryRoute → its pos if present → gpsOrigin presence → gpsMatched presence → captured pos.x → captured pos.y (Double). Each getter before/after guarded; no raw location/position/GPS object stored or returned.

Construct ActiveGuidanceLocationObservation(rawPresent, matchedPresent, primaryRoutePresent, primaryKatecX, primaryKatecY, roadContextPresent). roadContextPresent follows primary presence as existing source does; it is not new road metadata. Genuine missing primary/pos yields SDK_NULL coordinate reads and false relevant presence flags as appropriate; exception/loss returns null. There is no SDK collection traversal here.

HostIngress alone owns beginLocationCopyEvent → reader → freshness → completeLocationCopyEvent requiring true → freshness → forward → finally endLocationCopyEvent, including null-ticket balance. Port never completes/ends a ticket or invents forwarding permission.

## 7. Exact original W method map

Promote fixedPair.W once locally; checkpoint and original.naviView identity must remain exact. Never forward through a newly looked-up naviView or M's callback overrides. Known type casts preserve original references; List/MutableList casts do not iterate. One guarded exact W call per method:

| Port method | Actual W call (g first) |
| --- | --- |
| forwardGuidanceGuideStarted | W.guidanceGuideStarted(g) |
| forwardGuidanceCheckingRouteChange | W.guidanceCheckingRouteChange(g) |
| forwardGuidanceRouteUnchanged | W.guidanceRouteUnchanged(g) |
| forwardGuidanceRouteUnchangedWithError | W.guidanceRouteUnchangedWithError(g,error) |
| forwardGuidanceOutOfRoute | W.guidanceOutOfRoute(g) |
| forwardGuidanceRouteChanged | W.guidanceRouteChanged(g); the other five SDK arguments remain opaque/unused, matching M3344 |
| forwardGuidanceDidUpdateIndoorRoute | W.guidanceDidUpdateIndoorRoute(g,route?) |
| forwardGuidanceDidUpdateRoutes | W.guidanceDidUpdateRoutes(g,routes,multiRouteInfo?) |
| forwardGuidanceDidUpdateLocation | W.guidanceDidUpdateLocation(g,locationGuide) |
| forwardGuidanceDidUpdateRouteGuide | W.guidanceDidUpdateRouteGuide(g,routeGuide) |
| forwardGuidanceDidUpdateSafetyGuide | W.guidanceDidUpdateSafetyGuide(g,safetyGuide?) |
| forwardGuidanceDidUpdateAroundSafeties | W.guidanceDidUpdateAroundSafeties(g,safeties?) |
| forwardDidUpdateCitsGuide | W.didUpdateCitsGuide(g,citsGuide) |
| forwardGuidanceGuideEnded | W.guidanceGuideEnded(g) |
| queryVoice | W.shouldPlayVoiceGuide(g,voiceGuide,newData) |
| forwardWillPlayVoiceGuide | W.willPlayVoiceGuide(g,voiceGuide) |
| forwardDidFinishPlayVoiceGuide | W.didFinishPlayVoiceGuide(g,voiceGuide) |

queryVoice checks before and after, returns true only when view true AND final freshness. View throw/cast failure/loss/missing exact W=false. No newData/List/ByteArray copy, iteration, cache or stored payload. E voice permission/DeliveryClaim remain entirely HostIngress-owned.

## 8. Presentation microsteps

No wholesale readActiveGuidanceObservation/copyLocationObservation/updateInteractionState/resetGuidanceState/audio helper call. Their current internals have unguarded seams.

**presentStarted:** after F HISTORY_COMMITTED and eligible forwardStarted only. Fresh local write guidanceActive=true; safeDrivingAfterCancel=false (accepted start replaces current vendor-return-time reset); guarded guideButton.text="길안내 종료 · "+(activeDestinationName ?: "목적지"); guarded statusView.text="PHASE2 · 실제 길안내 시작됨 · "+same fresh destination field; then guarded interaction writes below. Source is M3234–3242,3270–3272,3300. Waypoint acceptance/pendingWaypoint/selectingWaypoint/waypoint label and route-summary distance/time are launch-owner responsibilities, not newly added callback payload effects. Do not clear them or read route diagnostics in this port.

**presentRoute**, only core kinds with present=true:

| Kind | Exact selected presentation |
| --- | --- |
| CHECKING | statusView.text="PHASE2 · 경로 재탐색 확인 중" |
| UNCHANGED | statusView.text="PHASE2 · 기존 경로 유지" |
| ERROR | Guard KNError.code read, guard its string projection, then guarded statusView.text="PHASE2 · 경로 재탐색 실패 · "+copiedCode |
| OUT_OF_ROUTE | statusView.text="PHASE2 · 경로 이탈 감지 · 재탐색 대기" |
| CHANGED | statusView.text="PHASE2 · 경로 재탐색 적용됨" |
| INDOOR / ROUTES | No presentRoute effect; defensive no-op if called |

Optional legacy logs are omitted. No error.msg, error.toString or changeReason diagnostic read is needed. ERROR getter throw/loss aborts the status write. Never inspect error before ingress.

**presentEnded:** under the existing terminal checkpoint, guidanceActive=false → guarded guideButton.text="회귀 테스트 길안내 · 강남역" → guarded local activeDestinationName=null → guarded statusView.text="PHASE2 · 길안내 종료" → guarded interaction writes. This matches M2986–2991/3363. It does not reset safeDrivingAfterCancel, waypoint state, navigationVoiceActive, voiceCancelledForNavigation, focus or utterance. Terminal authorization intentionally survives its own O.onGuidanceEnded; port must not add a BOUND test.

**Interaction expansion, exact M1249–1257 order:** guideButton.isEnabled=navigationReady; searchButton.isEnabled=searchReady; waypointButton.isEnabled=searchReady; routeOptionButton.isEnabled=searchReady; voiceButton.isEnabled=!navigationVoiceActive; searchInput.isEnabled=!guidanceActive. Each initialized-field check is local; each setter is a separate seam. Recompute navigationReady=(sdkInitialized && original.naviView===fixedW && lastLocation!=null) and searchReady=(navigationReady && !guidanceActive) from current fields after that setter's pre-gate. No widget getter for readiness. A previous setter cannot authorize the next after reentry.

## 9. Voice local ownership and exact beforeVoiceWill chain

Freeze private opaque `VoiceRevision` instances (plain class, no data-class equality, no numeric counter). A has nullable currentVoiceRevision. The port additionally has a nullable raw-free pendingWillRevision used only to bridge the existing beforeVoiceWill→forwardWill calls within one E delivery; it contains no A/payload/checkpoint and is not a second delivery token. A fresh revision is allocated for each independently initiated host voice/focus/recognizer ownership action; equality is reference identity. No increment overflow, wrap, ID reuse or history collection. Null means no established owner. All revisions are A-local and contain no raw SDK payload/Checkpoint. E identity and voice payload equality are never substitutes.

An independently initiated action replaces the slot before any external effect. Continuations must keep its expected identity and condition writes on it; stale callbacks cannot first mint a revision to steal ownership. The port's own synchronous microsteps stay in the same revision and conditionally update only resources it captured. Allocation failure does not produce an alternate permission.

**Future wiring obligation, not done by dormant implementation:** mediate every original-A writer that can supersede voice/resource ownership, including initializeTextToSpeech and progress callbacks (M1260–1312), user barge-in/startVoiceTest and recognizer callbacks (M1322–1468), model response UI/voice continuation (e.g. M1598), speakVoiceTestAcknowledgement/request/abandon focus and focus listener (M2823–2893), lifecycle destroy (M267–278), and retired legacy will/finish handlers. Resource replacement and clear both replace/invalidate expected ownership when independently initiated. Async callbacks may carry a raw-free revision/resource association under their own later design, never this Checkpoint; lane admission and stale completion must be checked before writes. Existing unmediated listeners are NOT made safe by adding a revision field. Product activation remains blocked until their inventory/coverage and real lane behavior are separately audited.

beforeVoiceWill uses the following fixed order and private abort on any mismatch. Every guard includes checkpoint then exact local revision/resource predicates, in that order:

1. Fresh gate; require no leftover pendingWillRevision, install fresh revision r in A and pendingWillRevision=r in this fixed port, and set navigationVoiceActive=true in a field-only segment.
2. Capture exact current TTS t, current focus request f, current utterance reference u and recognizer q before the first external audio seam. Capturing these early prevents a reentrant replacement from being adopted as old work's target.
3. If t exists, guarded t.isSpeaking. After return require r still current and textToSpeech===t; also reject a changed focus/utterance/recognizer association before continuing.
4. If speaking, guarded stop on **t**, not a relookup. Check r and captured resources after return.
5. Still in the speaking branch: if captured f exists, guarded original.audioManager.abandonAudioFocusRequest(f). After return require r unchanged and stored request===f, then clear exactly that stored request. If replacement occurred, abort without clearing it. No call to abandonAsraTtsAudioFocus; no requestAudioFocus/acquisition in this port.
6. Guard and clear currentVoiceUtteranceId only if the captured u and r still own it; no inference from a voice payload/utterance String equality. Guard voiceView.text="ASRA TTS: 내비 안내 우선으로 중단됨". No timing/log effect.
7. Guard local voiceCancelledForNavigation=true **before** cancel, matching M3429 and allowing the legitimate cancellation path to observe it.
8. If captured q exists, require speechRecognizer===q and r still current, then guarded q.cancel(). After return recheck r and q. A synchronous independent recognizer callback changing revision stops the remaining button/status chain. Never recapture/cancel a replacement recognizer.
9. Guard initialized voiceButton.isEnabled=false.
10. Guard statusView.text="PHASE3 · 내비 음성 우선".
11. Return only while fresh and the same local revision remains current. Keep only raw-free r in pendingWillRevision across this return. HostIngress performs another checkpoint (including the parent seam) before calling forwardWill. forwardWill must capture that pending r, require nonnull and original.currentVoiceRevision===r AFTER its own checkpoint, then guard the exact W.willPlayVoiceGuide call and its post-check with the same r. Clear pendingWillRevision in forwardWill finally only if it is still r. On any beforeVoiceWill failure, clear the same pending r and let private abort escape. A local replacement in the core's between-port-call parent check must therefore stop forwarding too; ordinary attachment freshness alone is insufficient. No later callback may borrow a stale pending r.

Checks against captured f/u are adjusted only by the port's own successful conditional clears (expected value becomes null); external replacement still aborts. Null t/no speaking skips stop/focus/utterance/voice-text branch exactly as current M, but proceeds to recognizer cancellation under the same revision. No already-performed stop/cancel/widget effect is rolled back.

**Exact rejected schedule:** old will captures f0/r0; abandon(f0) reenters and independently installs f1/r1; old return sees r1 or f1 mismatch, aborts and never nulls f1/clears its utterance/writes its later UI. Same t0→t1, q0→q1 and revision-only replacement schedules must fail closed. ABA same resource reference is caught by fresh revision identity, assuming all relevant writers are mediated. Without that coverage this remains an OPEN ADAPTER prerequisite to product wiring, not proven runtime safety.

**Finish policy frozen:** forwardDidFinishPlayVoiceGuide only performs eligible exact W forwarding. No flag/focus/utterance/button/status release. Finish-before-will, overlapping/reordered finish and newer local revisions are never interpreted as ownership proof. Conservative voice liveness limitation remains; do not invent utterance correlation.

## 10. Publication, removal and lifecycle design

Future private fields belong adjacent to M153–185, never global/companion/static. Publication is exactly §3. Original pair and endpoint slot are independent of mutable display/destination flags. A stale drop cannot affect a successor; no retained source/candidate/port needed.

Future wiring must capture old exact endpoint and detach before replacing naviView (M1125), before canvasHost.removeAllViews in both attach and placeholder (M1126/1149), before lifecycle/SDK-lineage loss and onDestroy resource cleanup (M206–280/1113). Physical reattach of the same view does not revive an old descriptor/endpoint; it requires new eligible V/preparation if ever authorized. Detach first, then conditional exact owner-slot cleanup; do not discover a successor during cleanup. No automatic C FREE, new root, reinit or no-entry receipt.

These locations are design anchors only. D209 and the selected dormant implementation do not alter these bodies or route delegate assignment. Future product integration must settle all-writer/lane/clean-baseline requirements before connecting any caller.

## 11. Deterministic future evidence groups (requirements, not test counts)

Use actual nested production port, actual HostIngress/P/F/E/O and isolated H/L/V/C evidence. Create exact A/W/trip before preparing identity-bearing evidence; do not swap raw identities after sealing. Test-only reflection can access private nested constructor/fields; no public production test factory or generic facade. Mockito A/SDK/widget/resource mocks avoid Activity.onCreate, SDK constructors/init/native work; Robolectric supplies controlled main Looper. No existing fixture/source changes are needed: a dedicated test fixture can build the real custody sequence.

| Group | Required cases |
| --- | --- |
| A checkpoint | Every getter/effect before/after; loss inside parent check before local compare; closed retained test checkpoint valid=false; production field/closure scan proves no retained checkpoint/async path. Do not claim the test-held closed stamp is raw-free. |
| B first read | Complete goal/vias/config; each named getter and iterator/toString seam loss/throw; exact trip mismatch/final reread mismatch; null vs read-error distinction; required partial copy yields no F success; optional diagnostics omitted, no raw route returned. |
| C location | Every getter success/loss/throw, genuine absent primary/pos, copied scalars/no raw output; actual O ticket complete true required and finally balance; no forwarding on reader null. |
| D view | All 17 exact W mappings and same payload references; routeChanged view g-only; replacement W, same-W reattach, detach/weak-null; loss during forward stops later presentation. |
| E presentation | Started only post-F/history/eligible forward; each individual widget loss prevents next write; route ERROR getters fenced; terminal succeeds after authorized O end without BOUND, stops on real attachment loss; composite helpers not called. |
| F query | View true+fresh=true; true then loss=false; throw=false; no list/byte traversal/copy/cache. |
| G will | TTS/isSpeaking/stop, focus abandon, utterance clear, recognizer cancel, button/status each with before/after loss; replace t/f/q, revision-only and ABA schedules, including loss in the parent check BETWEEN beforeVoiceWill and forwardWill; no stale clear/adoption; Unit abort and pending r guard prevent subsequent forwardWill. |
| H finish | Before-will/overlap/reorder/newer-revision: eligible view only; local state entirely unchanged. |
| I retention | Port only capsule-owned; A fixed; weak W/T descriptor; no payload/observation/Checkpoint fields or proxy back edge; detach breaks endpoint raw graph; no forced-GC proof. |
| J publication | Empty/key/producer exact success; wrong key/pair/replay denial; post-consume validity; post-parent producer loss preserved; exact drop, stale drop preserves successor; handler exit denies INSTALL/ARM but not valid active callbacks. |

Future full Android unit/debug compile and exact implementation-head CI are required for the dormant port, without vendor lifecycle execution. Actual Android callback threading, TTS/focus/recognizer interaction, SDK synchronous INIT/NEW callback and device behavior remain OPEN EXECUTED EVIDENCE. No predicted @Test count.

## 12. Evidence classification, inherited CI and product state

SOURCE-CLOSED DESIGN: placement/private access, exact method/getter/effect maps, checkpoint/abort discipline, weak pair custody, local revision transitions, and bounded dormant implementation separation. These are frozen design decisions, not new production/source PASS.

OPEN ADAPTER: actual nested implementation/tests; future accepted-producer/raw-pair publication integration; all original voice/UI writer revision/lane coverage; lifecycle/view removal mediation; product delegate migration and clean-baseline/app-wide once enforcement.

OPEN EXECUTED EVIDENCE: new adapter test/compile run not yet performed; real SDK INIT/NEW and synchronous callback timing; physical Android/audio/recognizer/device/provider behavior; bounded two-worker core harness and clean/idle proof. No concrete missing core API defect identified. Existing legacy unsafe helper schedules motivate this design but are not claimed repaired.

Inherited D207 only: implementation `26e45b959017c53a764f9833fd5a95f609285fb4`; [run36313813921/job108604624495](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36313813921/job/108604624495), attempt1. Run head rechecked; existing inspected checkout/job log: model479/479 PASS, Android compile/unit PASS, debug PASS; artifact upload storage quota FAIL; overall workflow FAILURE. No D209 execution or rerun. SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded applies to inherited D207 adapters, not the unimplemented OriginalAPort.

Actual OriginalAPort absent; M migration/delegate wiring absent; no actual SDK lifecycle/provider/device entry authorized. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; Fuel OFF; planning_dispatch=false. No C FREE, active reinit, Fuel/B/readiness change. Production C UNKNOWN_BASELINE, app-wide once/no-reuse NOT ENFORCED, SDK idle NOT PROVEN.

D209 changes only this audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Documentation SHA/final remote verification are supplied in the completion report; no self-referential commit hash is embedded.

**Exactly one NEXT EXACT TASK: DORMANT MAINACTIVITY-PRIVATE ORIGINAL-A PORT IMPLEMENTATION + PER-GETTER / EFFECT CHECKPOINT DETERMINISTIC TESTS ONLY.**

Implement the private nested port and inactive private state plus dedicated fake tests frozen here. Allow only the described M structural additions; do not modify existing product bodies/callers, delegate wiring, lifecycle integration, core APIs or KNApplication. Writer mediation is a later activation prerequisite. Selected, not started. STOP.
