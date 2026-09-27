# D200 — Post-custody weak exact-A HostIngress / six-interface proxy design audit

Date: 2026-09-27 KST. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict, scope and evidence

**Verdict B — concrete smaller prerequisite: exact current-BOUND observation query is missing.** Prepared custody remains CLOSED through D199, L through D192 and V through D195. No P/C/E/F/H/L/V core defect was found. O's existing mutations also need no semantic repair: the missing seam is a read-only composition predicate. Sections 2–11 freeze the downstream endpoint/port/proxy protocol **conditional on §1A's query**; they do not authorize implementing that bundle before the smaller prerequisite. Actual Android/Kakao adapters and product wiring remain absent; fake ports cannot prove them.

The first remote main read matched **3eb10c609e15374245139739ac3e1bb8e77e72b2**. All source anchors in this audit refer to that immutable input. The untruncated tree has no AGENTS.md. Read the current handoff, D199, D196, D179, D167, seven requested cores and M's final-route/setter/callback ranges. Additional focused reads only: O's existing live/location/route/progress/end methods and bridge (to specify balanced scopes and completion checks); M450–498,1249–1257,2888–2893,2986–2992 (multi-getter/UI/focus/reset boundaries); O's private LaunchBinding/current-state/counter-loss fields and available query list (to resolve §1A's concrete continuity-veto question); current test-status and Fuel-contract prefixes for closeout. No broad historical re-audit, test-source audit, SDK document lookup, CI inspection/rerun, tests, build, runtime or provider work.

Notation: P=LegacyGuidancePreparedEvidence; F=LegacyGuidanceFirstStartAssociation; E=LegacyGuidanceDelegateEpoch; C=LegacyGuidanceOwnership; H=LegacyHostGeneration; L=LegacySdkLineageHolder; V=LegacyViewAttachmentIdentity; O=ActiveGuidanceObservationState in ActiveGuidanceSnapshot.kt; M=MainActivity. Cores are under app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/. Proposed types below are **future contracts**, not existing implementations.

Verified source facts decisive for composition:

- P.AssembledEvidence has exactly binding, early, claim, mode, rawCaptureKey. It contains neither FinalCandidate nor raw view/trip/guidance/port. P.consumeCapture is called before the final TRANSFERRED arbitration; even successful consumption can be followed by SealedNeedsCleanup. P.retire after transfer does not retire a downstream endpoint.
- F.associate obtains E.claimFirstStart internally. No endpoint preclaim, second reserve, second seal, marker remint or independent start ledger.
- E.claimDelivery/end/voice plus C.matchesConsumedAttempt already supply the family decisions. C.classifyDelivery alone cannot admit first start and does not veto ended presentation.
- H.bind(true) preserves its claim while O.onGuidanceStarted clears pendingLaunch. Pending-trip checks stop being ongoing callback gates after successful start.
- M3227–3232 writes six Activity delegates; M3291–3456 has 17 overrides. Current started bridge forwards after false association; current location bridge forwards after copy failure and ignores completeLocationCopyEvent's Boolean. Neither is reusable as the new whole orchestration.
- M3413 defaults missing-view voice to true. M3444–3449 unconditionally resets voice state. These remain current source, not repaired by documentation.


## 1A. Concrete composition blocker and minimal frozen prerequisite

D167 §5 requires observation continuity-loss paths to veto the epoch. Existing H identity, E COMMITTED/ACTIVE and C START_OBSERVED cannot detect O losing its binding internally. This is separate from D196's closed preparation-custody issue.

**Source-permitted failing schedule, not executed runtime evidence:**
1. Real F previously succeeds; O is BOUND, E COMMITTED/ACTIVE, C consumed/startObserved, H's exact claim CURRENT, L/V/raw pair current.
2. An admitted route/progress event opens O.beginLiveEvent and calls onRouteEvent/onProgress. O2240–2267 can exhaust a counter, set liveCounterExhausted=true, continuity=LOST, guidanceStartObserved=false and pendingLaunch/boundGuidance=null.
3. These methods return Unit (O1575,1797,1819). A wrapper returning Applied(true) merely because they returned cannot establish binding survival. H/C/E/L/V/pair have not changed.
4. The next view/UI/voice effect passes those other checks but violates D167's O-continuity veto. Actual AssembledEvidence or another H snapshot cannot repair it.

Location completeLocationCopyEvent and F's first association have failure results, but neither supplies an ongoing route/progress/safety/voice predicate. isCurrentPendingLaunch becomes false for a valid started interval. currentInvalidationReason is diagnostic, not exact binding proof; failLiveCounters does not necessarily update it. hasInvalidatedSnapshot is unrelated. O.capture calls readers under O's monitor and must not be repurposed as callback identity proof. No existing current-BOUND-trip predicate appears in the inspected O method inventory.

**Freeze the minimal API now; no further broad design audit is needed:**
`@Synchronized internal fun matchesCurrentBoundLaunch(generation: Long, tripReference: Any): Boolean`

Under O's existing monitor return true iff: !liveCounterExhausted; continuity==BOUND; guidanceStartObserved; pendingLaunch==null; boundGuidance is nonnull; its generation==generation; its tripReference===tripReference.

No function/SDK/getter execution, H/C/E/L/V call, mutation, event-depth/counter change, raw return, token, history or new ledger. Result is a snapshot. Endpoint passes original claim's generation and exact trip **inside H.checkBoundTrip with original H/claim/root/A/O**; a scalar is never host authority. Never invoke Any.equals. Do not require latestLocation/route/planning readiness: legitimate route updates clear those without losing binding. Do not require event depth0: this gate must work inside a balanced live event.

Add only this query to ActiveGuidanceSnapshot.kt and a new focused LegacyGuidanceBoundObservationIdentityTest.kt. No existing mutation/API semantics change. This is a missing read-only composition seam, **not a bug in O's accepted invalidation behavior**, and does not reopen P/L/V.

Future endpoint placement: require exact bound O before started presentation and every ordinary/voice read/effect, and after beginLiveEvent, deterministic O mutation and external seams. False permanently revokes that endpoint's E and detaches before another effect; no later-true revival or current-trip substitution. No E.Loss addition: revoke suffices, with endpoint-only diagnostic reason OBSERVATION. First-start PENDING→BOUND still uses F, not this query before association. Active end checks bound O before its own terminal mutation, then **does not re-require BOUND after authorized O.onGuidanceEnded**; exact EndClaim/H/L/V/raw fences permit its remaining closure. Pre-start end is still latch-only.

Future focused evidence:
- Q1 UNBOUND/PENDING false; Q2 real successful association true for exact generation/trip; Q3 wrong generation, foreign/equals-looking trip false without invoking equals.
- Q4 ordinary route/progress/location invalidation preserving BOUND remains true; Q5 end/lifecycle/reinit/failed association/new launch rejects old exact pair.
- Q6 exhaustion at live-event/route/progress/observation counters false, including inside a live scope; Q7 repeated reads change no state/event-depth/history/counters.
- Q8 H wrong process/host/O/root/claim cannot exploit a true local query; Q9 controlled route/progress-loss model stops next effect although E/C/H/L/V remain eligible.
- Q10 no raw result/SDK/callback/lock inversion/product caller; use real O, not a Boolean-only mock.
Existing seedLiveCountersForTest may reach near-exhaustion in tests only. Add no production reset/seed API. These are requirements, not results/counts. Include legitimate BOUND after ordinary invalidations and the intentional terminal exception, avoiding an always-false or overrestrictive fix.

**Earliest next implementation is this query and focused tests only.** Preserve the downstream design below; endpoint/proxy/slots remain deferred until prerequisite implementation/evidence closes.

## 2. Fixed object and API boundary

Deferred endpoint implementation boundary (not the selected successor) is new **LegacyGuidanceHostIngress.kt**, **LegacyGuidanceDelegateSlots.kt** and their two matching tests. HostIngress contains its narrow port, private raw capsule, private checkpoint and SDK-free WeakIngress. Slots contains the six-slot orchestration and invocation-local SlotPort contract. Existing files remain unchanged. Actual LegacyGuidanceDelegateProxy is a later thin Android/Kakao adapter, not part of the immediate query implementation or deferred SDK-free endpoint boundary.

| Object | Durable fields / authority |
| --- | --- |
| HostIngress | Exact actual P.AssembledEvidence; one atomic nullable immutable RawCapsule; one fixed WeakIngress. No second start/delivery/end ledger. |
| RawCapsule, private | Original host identity A, exact O, W, trip, guidance and OriginalAPort. Strong only while attached. A may also be captured by that port. No generic Activity facade. |
| WeakIngress | Exact F.Binding; one WeakReference<HostIngress>; permanent atomic detached bit; payload-free ProxyKey; optional fixed diagnostic enums/bits. Never AssembledEvidence, source, raw capsule, port or callback. |
| OriginalAPort | Trusted original-A-only private-state/read/effect adapter. Stored only in RawCapsule. It cannot select another A/O/W/guidance. |
| SlotPort | Invocation-local adapter fixing exact guidance, exact actual proxy and ProxyKey/Binding. No slot operation accepts a replacement proxy. Never stored in WeakIngress or SDK-free evidence. |
| Checkpoint | Private-created, invocation-local, closes permanently in finally. Checks the exact capsule and family claim, carries no raw return value. May capture locals for this synchronous call only. |
| Composition source | Existing P.AssemblySource, invocation-local only; wrapped to retain the exact captured candidate on this stack through P's result. Never attached to endpoint/proxy. |

HostIngress constructor and RawCapsule constructor are private. **No fromEvidence(evidence, arbitraryRawTuple), attachAgain, resolveCurrent, rawContext, Original-returning or block-with-host API.** Same-module trusted composition is the boundary, as in P; this is not a defense against hostile reflection or a malicious port that lies about private fields.

Frozen composition entry, SDK-free types:
`compose(handle: P, claim: P.AssemblyClaim, source: P.AssemblySource, port: OriginalAPort): ComposeResult`.
Results: `Attached(endpoint)`, `Refused`, `FailedPreSeal`, `SealedNeedsCleanup(binding)`; any returned failure data is raw-free. Fatal/RESERVE_UNKNOWN behavior follows P and propagates; it is not normalized into safe cleanup.

Owner-only operations:
`endpoint.weakIngress` returns the fixed raw-free boundary;
`endpoint.detach(reason: DetachReason): DetachReport` denies and clears, returns only bounded state;
`Slots.install(endpoint, slotPort): InstallResult` returns E.InstallReceipt or bounded refusal/failure;
`Slots.cleanup(binding, slotPort): CleanupReport` records exact six-slot outcomes, never C FREE.
SlotPort and endpoint must agree on exact Binding and ProxyKey. These APIs are internal trusted integration APIs, not callable callback payloads or user supplied authority. No public endpoint getter exposes raw guidance for constructing SlotPort: the original composition owner already holds the exact guidance/proxy on its stack.

One A-owned endpoint slot must strongly retain a successful endpoint before SDK slots can refer to its weak proxy. Owner publication/drop is a private, field-only exact compare operation on the same lane, described in §3; no callback or Android setter in that operation. A successor endpoint requires a separate eligible preparation and new objects; the consumed strict envelope permits no successor.

## 3. Actual AssembledEvidence → capsule transfer, no replayable constructor

The composition entry wraps **one actual P.assemble** call; it does not accept an independently supplied AssembledEvidence as creation authority.

1. Reject off-lane composition, missing original-owner delivery/producer scope and inherited exact O monitor before H queries. Original owner preserves D197 prepare → private keyed launch raw capture → guarded H.beginLaunch → bindClaim chronology. This audit does not change it.
2. Wrapper delegates capture to the trusted source, stores its single exact FinalCandidate locally, and delegates matches without substituting any preparation/claim/key/raw field. The source selects guidance once. Wrapper consume requires candidate reference identity and delegates consumeCapture once, recording true only after that call returns true. Raw-slot removal must compare the original key/slot, not clear a successor.
3. Call handle.assemble(claim, wrapper) once. Only **Transferred(actualEvidence)** plus the same locally captured-and-consumed candidate can proceed. A reused assembly claim receives Refused before capture and has no winner-cleanup right. No handle phase inspection substitutes for this returned result.
4. Reconcile output to that candidate's PreparationView: binding C/Attempt and early fields, claim object/claim marker, mode, key; Identity mode/root/host/lineage/view/claim must be the captured exact markers. Check late marker roles/realm and retain the returned Binding/E, never reserve or seal again. Raw host/O/W/trip/guidance come only from that exact candidate. Guidance/trip marker pairing follows P's same-call mint/validate chain plus this candidate, not a global reverse map.
5. After consume, source.matches may legitimately fail because its capture slot is gone. **Do not call it as the downstream publication predicate.** Use port's separate post-consumption local-pair/producer checks, exact H CURRENT with original A/O/claim/root, Holder.matchesCurrent(L), V.matchesCurrent(T,H,L), H.checkBoundTrip→exact O pending trip, and exact late mode. Verify all before and after any physical parent getter. No reread of sharedGuidance.
6. Allocate the private immutable capsule, endpoint and WeakIngress while still unexposed. E must be fresh uninstalled/unarmed/unrevoked/no losses; C has not entered. Construction/allocation is not installation or authorization. Check freshness again, including exact original producer still in the accepted handler. If a nonfatal failure occurs after transfer, revoke returned E and disarm exact Attempt; clear any allocated capsule and owner slot; return SealedNeedsCleanup. No retry/reuse of the evidence or restoration of consumed capture.
7. Original port `publishExact(endpoint, key): Boolean` is a field-only compare-and-set from that original owner's empty publication slot, allowed only for this still-active composition invocation/key. It checks original private pair and empty slot and assigns only this endpoint. No SDK/parent/getter/dispatch seam. Recheck endpoint/capsule identity and external facts immediately afterward. Failure drops only the exact just-published endpoint, denies and clears it, zero slot writes.
8. Return Attached only after successful publication. Source, candidate, wrapper and construction locals unwind. Installation remains a distinct owner operation. If Attached is discarded, trusted owner must detach it; it must not be recreated from retained evidence.

The port is authenticated by exact original-host/O/W pairing checked against the actual candidate, not merely by `port === port`. Its private constructor belongs to A's launch integration; fakes must implement the same exact comparisons. The live composition key exists only in that owner's accepted no-external-seam field segment; no process key→raw map or retained source. P's raw capture may be removed while the wrapper still retains the candidate locally; that temporary stack retention is intentional and ends on success/failure unwind.

| Failure point | Owner/result |
| --- | --- |
| Refused duplicate executor | No source/capture/install and no cleanup of the winning executor. |
| FailedPreSeal | Original preparation owner retires its exact leftover raw slot/producer and disarms as applicable; no E receipt invented. |
| P SealedNeedsCleanup, including consume true then retirement | Exact returned E is already denied; owner drops local candidate/raw slot and performs exact no-entry accounting. No endpoint. |
| P reserve uncertainty throws without Binding | Retain blocked/unknown accounting, no fabricated E, no FREE or retry. |
| Transfer succeeded then publication/allocation fails | Downstream composition owner now owes returned Binding denial and exact cleanup. P.retire cannot do it. |
| Publish succeeded then loss before return/install | Exact endpoint is detached/dropped; no next external slot effect after detected loss. |
| Install or enter fails | §8/§9 cleanup; consumed status never becomes a no-entry success. |

This closes the downstream replay gap **by constrained construction/call-site ownership**, not by adding a global spent-evidence ledger. A hostile internal caller fabricating an output or a lying port is outside the same accepted boundary as D197/D199.

## 4. Original-A narrow port and per-seam checkpoint

The future SDK-free port accepts opaque Any callback objects only as same-call values; the later Android implementation checks/casts known SDK types after ingress. No collection traversal, toString, error getter or payload projection occurs in the thin proxy. Nullability matches §6. Results are Booleans, bounded enums or invocation-local copied O read values; no replacement raw owner/context is returned.

Frozen non-family methods:

| Signature | Contract |
| --- | --- |
| isOnOriginalLane(): Boolean | Pure fixed-lane check; no post/wait or user callback. Actual proxy independently checks Android Looper first. |
| matchesLocal(expectedHost, expectedO, expectedW, expectedT, endpointOrNull, key): Boolean | Field/reference comparisons only: this A/O, original private W/T pair, naviView===W, publication slot exact endpoint (or empty in composition), keyed original launch relation. No getters into SDK/Android, no H/O calls or checkpoint recursion. |
| launchProducerCurrent(key, root, claim, trip, mode): Boolean | Read-only original accepted producer scope/exact bound-trip slot and preselected mode. Needed at composition/install/arm; not after factory-handler exit for active callbacks. Never inspect-count=current-root inference. |
| parentMatches(expectedW): Boolean | Exactly the physical parent-membership query on original W/canvas; one external read, bracketed by a basic fence. No lookup returning another view. |
| publishExact(endpoint, key): Boolean; dropExact(endpoint): Boolean | Field-only original A slot compare/publish/drop; stale cleanup preserves a successor. No effect lambda or global lookup. |
| readStart(g, checkpoint): ActiveGuidanceSdkObservation? | Only exact g; copied association inputs, exact trip reference invocation-local. Null/read failure rejects F. |
| readLocation(payload, checkpoint): ActiveGuidanceLocationObservation? | Copy exact callback-local input; check before/after each getter/traversal; null/error stops completion/forward. |
| presentStarted(checkpoint); presentRoute(kind, errorOrNull, checkpoint); presentEnded(checkpoint) | Fixed original-A flag/UI chains, guarded at every external operation and subsequent write. No raw M helper wholesale. |
| beforeVoiceWill(checkpoint) | Fixed conservative voice-preemption chain in §7. No playback/utterance authority output. |

Family forwarding port methods are `forward<Name>(g, remaining arguments, checkpoint): Unit` for all §6 callbacks except voice query, whose port method is `queryVoice(g, voice, newData, checkpoint): Boolean`. Started/ended/view safety etc. are explicit methods, not `forward(kind, arbitraryBlock)`. The route-changed port accepts all five remaining SDK values invocation-locally but preserves current view behavior: its view call uses only g. Port stores no payloads. The checkpoint is created only by endpoint, never passed in by proxy.

**Fence without recursion:** a private basic fence checks open checkpoint + same atomic capsule + same Binding/ProxyKey + lane + family E token/phase + C + H/L/V and §1A's bound-O predicate for started presentation/ordinary/voice; calls matchesLocal (contractually field-only); repeats basic identities/core facts. A full checkpoint performs basic → parentMatches(W) → basic, with exceptions/false aborting. It must not call itself through matchesLocal/parentMatches. Parent read is one external seam; on return recheck before any next read/effect. Constructor/publication checks use the pre-publication version plus producer/pending-trip predicates; active delivery uses the exact published endpoint slot and no pending-launch predicate.

A port multi-step reader/effect calls checkpoint immediately before and after every SDK getter, list iterator/element getter, view/UI setter, TTS/focus/recognizer call, and before subsequent local writes. Failure aborts the remaining chain, never converts a detected loss into optional-null and continues. Port must not catch an abort and continue. Endpoint also checks before/after each whole port call. A final false/exception voice query result returns false. Optional diagnostics may be omitted; if read, they follow the same fence. Raw/exception toString is not a permitted rejected-callback diagnostic.

Checkpoint scope is closed in finally; calls after return return false. No asynchronous use/retention or arbitrary user code under a checkpoint. This is trusted synchronous adapter confinement, not a lease enforced by JVM ownership types. A bad port can violate it; structural review and per-seam fakes are required.

ReadStart may omit unused routes/passed-vias/remain/guideState diagnostic reads and represent them as unavailable; it must preserve F's exact trip, readable complete goal, copied ordered vias (SDK_NULL only compatible with recorded empty manifest), no required read error, route/options projections and existing supported/unsupported configuration semantics. It must not relabel a failed/lost required read as a permissible default. ActiveGuidanceSdkObservation can contain raw trip/route references and is invocation-local, never a durable “raw-free snapshot.” F.freeze remains the association copy/validation owner. Existing M450–498 is not a conforming guarded reader.

## 5. Weak boundary, family admission and lifecycle

WeakIngress exposes the **17 named synchronous methods in §6**, each with an additional first argument `onAppLane: Boolean` and g:Any. This Boolean is a trusted adapter observation, not external/public authorization. WeakIngress never stores a lane lambda; SDK-free tests explicitly model lane truth. Actual proxy always computes nonnull main=Looper.getMainLooper() and Looper.myLooper()===main in the callback and never forwards off-lane. This Android rule is inherited from D179, not newly runtime-verified.

Order per callback: lane → detached bit → exact Binding C consumed and E installation/arm/loss/presentation prerequisites → one weak.get → endpoint exact same Binding/ProxyKey → atomic capsule local → g===stored guidance → inherited exact O monitor refusal **before H** → fresh endpoint H/L/V/local/parent checks → family claim → repeat fresh check → permitted same-call work. No raw getter before these identity/admission gates. Weak promotion is reachability only. No repeated weak lookup, current A lookup, payload queue, post, wait or proxy caller-supplied Original/freshness/effect function.

Prechecks are only an optimization; endpoint repeats them and E owns claim arbitration. Detached/revoked/null endpoint/off-lane/wrong-g are inert (query false). Ordinary nested delivery checks busy through claimDelivery and makes no SDK/payload read. First start calls F without preclaim. End uses its separate EndClaim even during an ordinary or first-start chain. Full attachment validation can perform the narrowly bracketed parent check; no view forwarding or payload observation occurs until the family claim succeeds.

Unexpected raw guidance callbacks before C consumption do not establish a clean baseline. Conservatively latch E revoke, exact C disarm and C cleanupFailed when the exact still-prepared interval is established; no raw/weak promotion is necessary. This records contamination, not FREE. A callback after prior detach/revoke is simply inert. Fake install-time callbacks deliberately injected into a live preparation therefore abort installation rather than authorizing a later enter. All still have zero observation/view/audio effects. A foreign/noncurrent token must never poison another Attempt.

Endpoint lifetime is ATTACHED(capsule) → DETACHED(null), permanently. Compose's unexposed allocation is not a reusable attach state. detach first revokes E / records relevant loss, disarms exact C pre-entry or records its appropriate host/lineage loss, then permanently detaches WeakIngress, swaps capsule to null, drops A's exact slot through the captured port's field-only operation, and drops raw locals. It returns a raw-free DetachReport only. Reentrant/repeated detach never restores capsule or acts on successor A's slot.

Reason mapping: HOST → E.HOST plus C.loseHost; LINEAGE → E.LINEAGE plus C.invalidateLineage; VIEW/CLAIM → corresponding E loss plus C.disarm if pre-entry; EXPLICIT/PRE_ENTRY_FAILURE/OBSERVATION → revoke plus exact pre-entry disarm where applicable. Fresh owner lifecycle/lineage/view/claim authority changes remain separately mediated H/L/V operations on the same lane before external work. Stale endpoint detach may retire only its exact V token if appropriate; it must not broadly invalidate current Holder/V/H or a newer claim. Host/end retention cleanup alone is not a root settlement.

No external slot operations run inside detach. The owner captures its invocation-local SlotPort (exact original guidance/proxy) before detach, then calls Slots.cleanup after denial/clearing. Reentrant install failure may leave an already executing setter writing own proxy after a nested cleanup; therefore installer unwinding must inspect all six again after that setter returns/throws. Inertness comes first; no early cleanup receipt/FREE while any installer or producer remains live.

## 6. Exact six interfaces and 17-family map

Later actual `LegacyGuidanceDelegateProxy` implements exactly:
KNGuidance_GuideStateDelegate, KNGuidance_LocationGuideDelegate, KNGuidance_RouteGuideDelegate, KNGuidance_SafetyGuideDelegate, KNGuidance_VoiceGuideDelegate, KNGuidance_CitsGuideDelegate.
It contains only fixed WeakIngress (transitively raw-free/weak as above), no endpoint/port/Activity-bound function. Same object occupies all six slots. No actual SDK interface is implemented in the immediate prerequisite or deferred SDK-free endpoint slice; this table is current M source signature evidence, not a new compilation result.

All methods have g:KNGuidance first. SDK-free boundary/port use Any for each nonnullable SDK object, Any? for nullable SDK objects and **opaque Any for collection payloads**, preserving the original reference without traversing/copying before admission. Android adapter maps exact typed values directly; no generic payload bag stored in endpoint. All return Unit except row15 Boolean.

| # / M | Callback; remaining actual parameters | Endpoint-owned sequence |
| --- | --- | --- |
| 1 /3291 | guidanceGuideStarted | F association; on HISTORY_COMMITTED only, separate ordinary delivery claim → forwardStarted → presentStarted, fenced. |
| 2 /3303 | guidanceCheckingRouteChange | live scope; O.onRouteEvent(ROUTE_CHECK_BEGIN) → forwardChecking → presentRoute. |
| 3 /3311 | guidanceRouteUnchanged | live scope; O.onRouteEvent(ROUTE_CHECK_UNCHANGED) → forwardUnchanged → presentRoute. |
| 4 /3319 | guidanceRouteUnchangedWithError; error:KNError | live scope; O ROUTE_CHECK_ERROR → forwardWithError → presentRoute; error getters only guarded. |
| 5 /3327 | guidanceOutOfRoute | live scope; O OUT_OF_ROUTE → forwardOutOfRoute → presentRoute. |
| 6 /3335 | guidanceRouteChanged; fromRoute:KNRoute, fromLocation:KNLocation, toRoute:KNRoute, toLocation:KNLocation, changeReason:KNGuideRouteChangeReason | live scope; O ROUTE_CHANGED → forwardChanged(g only at view) → presentRoute. Payload/log reads guarded. |
| 7 /3350 | guidanceDidUpdateIndoorRoute; route:KNRoute? | live scope; O INDOOR_ROUTE_UPDATED → forwardIndoor. |
| 8 /3366 | guidanceDidUpdateRoutes; routes:List<KNRoute>, multiRouteInfo:KNMultiRouteInfo? | live scope; O ROUTES_UPDATED → forwardRoutes. |
| 9 /3376 | guidanceDidUpdateLocation; locationGuide:KNGuide_Location | exact O beginLocationCopyEvent → readLocation → fresh complete requiring true → fresh forwardLocation → endLocationCopyEvent finally. |
| 10 /3385 | guidanceDidUpdateRouteGuide; routeGuide:KNGuide_Route | live scope; O.onProgress → fresh forwardRouteGuide. |
| 11 /3394 | guidanceDidUpdateSafetyGuide; safetyGuide:KNGuide_Safety? | fresh forwardSafety only. |
| 12 /3401 | guidanceDidUpdateAroundSafeties; safeties:List<KNSafety>? | fresh forwardAroundSafeties only. |
| 13 /3452 | didUpdateCitsGuide; citsGuide:KNGuide_Cits | fresh forwardCits only. |
| 14 /3359 | guidanceGuideEnded | EndClaim first; active terminal closure O end → C ended history → forwardEnded → presentEnded, each fenced. Pre-start latch has no closure effects. |
| 15 /3408 | shouldPlayVoiceGuide; voiceGuide:KNGuide_Voice, newData:MutableList<ByteArray> | voicePermission → DeliveryClaim → exact view query → final full freshness; otherwise false. |
| 16 /3415 | willPlayVoiceGuide; voiceGuide:KNGuide_Voice | DeliveryClaim → beforeVoiceWill guarded chain → fresh forwardWill. |
| 17 /3439 | didFinishPlayVoiceGuide; voiceGuide:KNGuide_Voice | DeliveryClaim → forwardFinish → fresh check; no local voice release in this slice (§7). |

Method names in the SDK-free WeakIngress and endpoint are exactly the callback names above; port forwarding names use `forward` plus that full callback name (e.g. forwardGuidanceGuideStarted). Short forwarding labels in the sequence column are descriptions only. Route kind is a closed enum for the seven listed route-event reasons, never an arbitrary code block/reason supplied by the proxy. presentRoute is only needed for rows2–6; rows7–8 have no new status effect.

First: endpoint constructs invocation-local F.Original from its fixed actual evidence and capsule; readStart and private freshness closures exist only during F.associate. Freshness checks same capsule, consumed C, E IN_PROGRESS/installed/armed/not revoked/no loss/not ended, H/L/V/pair/parent/guidance. It must not use ordinary classifyDelivery as first permission or call E.claimFirstStart again. F balances its own live event and performs true H.bind → E receipt → C START_OBSERVED → history commit without an injected external seam. Post-history presentation obtains its own DeliveryClaim and C EXACT_CURRENT_INTERVAL; a nested end/loss wins against any later view/UI write.

Ordinary: one E.claimDelivery, release in finally. Check deliveryStillCurrent, exact consumed C and C.classifyDelivery(EXACT_CURRENT_INTERVAL) with independently checked H/claim/L, plus V/pair/parent/guidance at every seam. No pending-launch test after start. Sequential repeats accepted; busy/nested rejected, no queue. Deterministic O mutations execute in completed H.checkBoundTrip operations containing only exact-O deterministic work, never port/SDK/E/C calls under H. This uses H's existing read-only/non-retiring wrapper as a guard; no destructive bind/fail probe. For active route/progress work its callback must query §1A's exact bound predicate after the O mutation and return that Boolean; Unit return is not survival proof. Guard beginLiveEvent similarly. Terminal's intentional end mutation uses the exception below. Mutation completion is not SDK success. O getters/mutations do not supply late current-host replacements.

For route/progress/end keep beginLiveEvent through the whole synchronous chain, endLiveEvent finally on the captured exact O even after loss. Begin is guarded and returns before any port call. Location begin returns a ticket that may be null yet still opens a live scope; **balance endLocationCopyEvent even for null**. Copy returns null/throws, complete false, or any loss → zero forward. Counter exhaustion/completion failure never becomes forwarding success; §1A detects route/progress/live-event exhaustion as well as the existing location Boolean. No O.capture wrapper or old bridge forwarding lambda.

Terminal: claimEnd latches ENDED and cancels ordinary token before external closure. For presentationEffects=false, release and return without O/C-ended/view/reset. Active closure first requires §1A's exact bound query before its deliberate O end; thereafter it uses endEffectsStillCurrent plus exact attachment guards, not ordinary ACTIVE or BOUND. After O.onGuidanceEnded, H's claim still supplies identity; do not require O.pending or BOUND for subsequent terminal effects. Deterministic closure is exact original O; C GUIDANCE_ENDED records history only. Loss after O mutation prevents next view/UI; no rollback. releaseEnd finally; do not detach merely at claimEnd. All newly arriving 17 families are inert after ENDED.

## 7. Voice and composite UI details

Query obtains voicePermission before claimDelivery; while holding claim it uses deliveryStillCurrent, since voicePermission intentionally reports DENIED when busy. Return true only if exact view returned true AND the same checkpoint/family/attachment is fresh afterward. View throw, null endpoint, stale, wrong guidance, no start, ended, off-lane, busy or changed parent returns false. No cached answer.

beforeVoiceWill is fixed original-A logic:
1. Fresh gate; set navigationVoiceActive=true, with local voice revision advanced.
2. Capture current exact TTS and local revision; guarded isSpeaking; recheck before stop on that same TTS.
3. If stopping, guard stop and recheck; capture exact focus request; guard abandon; after return clear only if the stored request and local revision remain exact. Never call M2888–2893 wholesale and erase a replacement.
4. Clear original ASRA utterance only under unchanged local revision/ownership, then guarded voice text. Freshly set voiceCancelledForNavigation, cancel exact captured recognizer with before/after checks; individually gate voice-button and status writes; then endpoint separately forwards will to exact W.
Any changed local revision/ownership aborts remaining local writes, even if endpoint/E are still current. Each independently initiated host voice/focus action changes that revision; epoch equality does not substitute for it. Revision is original-A state, not a proxy-held utterance identity.

**Selected conservative finish policy: no local flag, focus, utterance, button or status release from didFinish in this slice.** It may forward to the eligible exact view. No vendor immutable utterance ID is established; same-payload equality or a revision captured only at finish cannot distinguish an old finish from a newer will. D167 explicitly permits no local release when ownership is unproven. This avoids adding an unresolved voice-correlation prerequisite. Future independently owned A actions can reset their own state; no inferred completion is introduced now. Fake tests must show finish-before-will, overlap/reorder and local revision changes cause zero local release. This is conservative and can reduce voice liveness; it is not final V1 audio UX acceptance.

presentStarted sets the accepted-start flags only after successful first association and eligible view forwarding; never before C.enter or merely on vendor return. presentEnded performs guidance flags/destination and per-widget resets only under its terminal checkpoint. presentRoute status/error reads are per-seam gated. updateInteractionState/resetGuidanceState cannot be called wholesale: every widget setter is external and each following write needs another checkpoint. Do not add a new unguarded composite helper.

## 8. Six-slot installation and arm

Frozen SlotPort methods: immutable `binding: F.Binding`, `proxyKey: ProxyKey`; `matchesOriginal(guidanceIdentity): Boolean` is field-only exact comparison (guidance input stays within trusted owner/endpoint install helper); `read(slot:E.Slot): E.Readback`; `setOwn(slot): Unit`; `clearOwn(slot): Unit`. Port privately captures the exact original guidance and actual proxy; read returns EXACT_OWN only for === that proxy, NULL_SLOT/FOREIGN/READ_FAILED otherwise. clearOwn performs the immediate identity comparison and clears only own; a mismatch/throw is reported as failure, not silent successful clear. No externally supplied object is written. SDK-free fakes model actual slot identities, not just preprogrammed success Booleans.

Install checks binding/key correspondence and original guidance through endpoint's private capsule, original producer still live, preselected mode, pending-trip/H/L/V/pair/parent/lane and non-detached E. It accepts no existing receipt as proof that physical slots remain own. Same lane and fully mediated writers are mandatory; no lock turns six vendor fields into an atomic transaction.

1. Preflight all six null with fresh checks around each read. Foreign/failed read → no overwrite, revoke/disarm, sticky failure accounting.
2. STATE → LOCATION → ROUTE → SAFETY → VOICE → CITS. Immediately before each setter check still null (preflight is not a future lease); recordSetterAttempt before external setOwn, then recordSetterReturn only on normal return, then separate read and recordInstallReadback.
3. Every port read/write is bracketed by fresh exact attachment/producer checks. Stop next install effect on false/throw/loss. A throwing setter is potentially written, even if returned-mask bit is absent.
4. Re-read all six === own after the last verified setter, rechecking freshness each time. Only then finishInstall. This receipt certifies reported six-slot readbacks, not q/view detach, global SDK attachment or future ownership.
5. Before arm, trusted owner repeats all six identity reads and full attachment/producer/mode check; preselect INIT/NEW and arguments. arm(receipt) → C.enter(exact Attempt,Identity) → the **immediately preselected** vendor expression, outside locks, with no intervening log/post/mode read/lookup/allocation/user hook. If enter refuses, deny/cleanup, no expression. No helper in this dormant slice invokes the vendor expression.
6. Synchronous callback inside the eventual vendor expression can work (armed+consumed), regardless of later normal return/throw. Return/throw/end cannot free consumption or settle root.

Receipt does not itself own arm/enter; Slots never calls C.enter or SDK INIT/NEW. Deferred endpoint tests simulate entry using real C only in an isolated fake realm; production baseline remains UNKNOWN_BASELINE. Tests must observe no callback effects during every prefix0..6, installed-unarmed and armed-before-consumed. An unexpected producer at those points also poisons eligibility as §5 requires.

## 9. Exact cleanup and no-entry evidence

Owner first endpoint.detach, publishing E/C denial and clearing weak/raw/A-slot state, before SlotPort.read/clear. Slots.cleanup checks exact binding/key pairing and processes **all six**, including untouched and throwing-setter slots:
- NULL_SLOT → CONFIRMED_NULL.
- EXACT_OWN → immediate compare-clear → independent readback null → EXACT_OWN_DETACHED (requires attempted bit).
- FOREIGN → preserve foreign slot, FOREIGN_PRESENT.
- Getter/clear/readback failure → corresponding E sticky failure; continue best effort on remaining slots without erasing the failure.
A later null can remove a reference but never erase sticky failure. Returning from clear does not suffice. The inherited pinned plain-field slot behavior supports compare/set with no intervening app external seam; hostile concurrent/unmediated writers are outside the envelope. Fakes must preserve foreign values in both initial read and compare-clear recheck.

A setter reentering detach can write after nested cleanup. Outer installer must always reach final cleanup on its failure unwind, with captured original SlotPort; no root/producer retirement receipt before it unwinds. No raw slot port is retained in E/WeakIngress for later retry. Drop all cleanup locals; captured SDK proxy remains detached even if nulling fails.

No-entry evidence is independent: establish C permanently disarmed for this exact PREPARED Attempt (a false disarm alone is ambiguous); verify not consumed; E.recordNoEntryDisarm only after proof; exact original launch cleanup via existing owner/H contract; all producers including installer retired; six clean outcomes; then E.noEntryCleanupReceipt. A future authorized owner may report C.cleanupSucceeded only with all required evidence, never Slots or endpoint automatically. Foreign/pre-entry-producer/failed cleanup records C.cleanupFailed as applicable and withholds FREE. Post-enter cleanup never yields no-entry receipt, FREE, SDK idle, root completion or a successor.

For prefixes0..6 the attempted/returned/verified masks distinguish ambiguous next setter. No prefix is skipped during cleanup. Pre-E failures cannot fabricate E receipts; post-transfer failures keep the exact returned Binding as cleanup owner. Strict consumed no-reuse remains unchanged.

## 10. Retention and lock graph

Durable edges: A → endpoint → nullable capsule → original A/O/W/trip/guidance/port; endpoint → actual SDK-free assembled evidence; endpoint → WeakIngress; SDK → actual proxy → WeakIngress → Binding/C/E/markers and **weak endpoint**. ProxyKey has no payload/back-reference. P/output never acquire a raw-capsule/endpoint edge. H's host/O wrappers remain weak; typed L/V/root/claim transitive bounds remain those accepted by D199. No endpoint registry, raw tombstone, history, event queue, payload/closure list or SDK observation field.

After capsule swap, endpoint/weak boundary retained by some other stack contains no durable raw graph. A previously promoted capsule/read result may remain on stack until unwind but loses permission at next checkpoint. A↔endpoint cycles alone are collectible; vendor q/view/other producers remain outside this proof. No general SDK leak freedom, drain or Android recreation guarantee.

Atomic capsule read/swap and detached-bit operations complete before external work. P local arbitration is unchanged. E never calls C under its own lock (consumed query precedes E locking). Endpoint adds no monitor held over C/E/H/L/V/O/port calls. H → deterministic O is the sole allowed relevant nested cross-core edge; never O → H. H operations contain no checkpoint/port/SDK/C/E/user effect. Refuse inherited exact O monitor before endpoint H access and preserve F's guard. Do not use O.capture, which calls readers under O monitor. Slot operations are outside every monitor.

Private Checkpoint closes in finally, E delivery/end claims release in finally, exact O scopes balance in finally even after loss. App authority changes and Android effects use the serialized main lane. Atomic/lock correctness does not authorize concurrent Android effects or off-lane lifecycle writers. Tests may race only local admission/retirement decisions and must not claim that proves arbitrary concurrent effect safety.

## 11. Future evidence matrix — requirements, not executed tests

The following82 cases make D196's deferred groups concrete. They are required stimuli/assertions and are **not82 @Test predictions or existing coverage**. Use real P/C/E/F/H/L/V/O, one accepted owner/producer fixture, exact fake raw objects, fake slots and per-operation counters. Distinguish source proof from executed hooks in implementation closeout.

| Cases | Required independent stimuli / outcomes |
| --- | --- |
| 1–7 Preparation/transfer | 1 actual transferred output plus exact candidate succeeds once; 2 coherent tuple2 refused; 3 each early marker/typed/key/claim mismatch; 4 wrong A/O/W/trip/guidance port pairing; 5 same W/new T and same H/L/new W; 6 mode/producer loss; 7 source consume false/throw produces no endpoint. |
| 8–14 Transfer failure | 8 consume true then P retirement; 9 transfer then downstream H/L/V/claim loss; 10 source slot removed, downstream succeeds via separate predicate; 11 duplicate executor does not clean winner; 12 replay retained evidence has no constructor path; 13 allocation/publish/post-publish failure denies exact Binding and clears slot; 14 reserve unknown propagates without fabricated cleanup/endpoint. |
| 15–20 Endpoint | 15 exact original published slot; 16 wrong port/private field/pair/parent independently refuse; 17 old A cannot target B; 18 stale claim cannot use current/null claim; 19 foreign holder/process/root; 20 remove/reattach same W never revives old endpoint. |
| 21–25 Lifetime | 21 detach clears entire raw graph; 22 repeated detach inert; 23 stale drop preserves successor slot; 24 promote then detach stops next effect; 25 checkpoint after return refuses and no raw result escapes. |
| 26–33 Weak boundary | 26 one promotion for valid delivery; 27 deterministic weak.clear gives reads/effects0; 28 permanent detached bit; 29 off-lane zero promotion/read/effect and voice false; 30 wrong guidance no payload getters; 31 Binding/ProxyKey mismatch refused; 32 no resolver/rebind or retained payload; 33 parent/local checks are bracketed and do not recurse. |
| 34–38 Install | 34 all six actual fake identities same proxy; 35 every prefix0..6 disabled; 36 setter throw before/after write recorded attempted; 37 missing/wrong/failing readback never receipt; 38 final reread detects changed earlier slot and no arm. |
| 39–43 Cleanup/arm | 39 null/own/foreign per slot including untouched slot; 40 getter/clear/readback failure sticky despite later null; 41 callbacks during install poison pre-entry and during detach inert; 42 nested detach then setter writes requires outer all-six cleanup; 43 receipt/arm once, armed-before-enter false, consumed cleanup cannot free. |
| 44–48 First | 44 real F obtains one claim; 45 synchronous first before vendor return; 46 duplicate/reentrant first during read no second read/mutation; 47 exact trip/goal/vias/options failure rejects permanently; 48 false H/O association no START history/forward. |
| 49–52 First loss/history | 49 loss at every readStart seam stops next read and balances O; 50 true history then loss/end no presentation; 51 no double claim and first gate not C ordinary classifier; 52 start then throw retains history/uncertainty, no root settlement. |
| 53–56 Ordinary | 53 each seven route families maps correct O reason/effects; 54 each remaining nonvoice family accepts sequential valid delivery; 55 nested ordinary/throw releases claim and balanced scopes; 56 pendingLaunch absent after start does not reject valid active callback. |
| 57–60 Location/fences | 57 null ticket balanced without forwarding; 58 copy null/throw/invalid origin and complete false no forwarding; 59 exact ticket complete true then loss no view; 60 H/L/V/claim/pair/parent loss independently injected after every observation/port/getter/view seam stops next effect. |
| 61–66 End | 61 terminal latch precedes O/view/reset; 62 duplicate end no effects; 63 pre-start end no O/history/reset; 64 end during first read blocks association/presentation; 65 end during ordinary cancels its remaining effects; 66 active end loss mid-chain stops next effect, release finally, all17 new entries inert, no FREE. |
| 67–70 Voice query/will | 67 true view plus final fresh true; 68 every denied state/throw/after-query loss false; 69 voicePermission before claim and deliveryStillCurrent while busy; 70 per TTS/isSpeaking/stop/focus/recognizer/UI seam invalidation stops subsequent action. |
| 71–74 Voice local | 71 reentrant replacement focus not cleared; 72 changed local voice revision aborts writes; 73 finish-before-will/overlap/reordered finish no local release; 74 exact finish forwarding does not enable button/reset flags, proxy retains no byte arrays/voice object. |
| 75–78 Structure/locks | 75 transitive durable field review, not reflection alone; 76 no SDK/Android in selected core, no raw proxy/epoch path; 77 inherited exact O monitor refuses before H, no O.capture; 78 external ports/slots can reenter denial without core lock deadlock, no checkpoint under H/O. |
| 79–82 Harness/authority | 79 accounted two-worker claim/retire schedules, captured errors, bounded joins/no sleep; 80 exact successor isolation and no unbounded registry; 81 no product callers/clean issuer/SDK entry/B/TerminalTail/FREE introduced; 82 separate simulated lane/slots/port evidence from actual17-interface compile and Android physical proof. |

Every injected operation needs before/after counters to show **no next effect**, not just a final false return. Cleanup operations have separate counters and are not mistaken for forbidden presentation. Count attempted/completed workers; propagate failures; assertions swallowed by outer adapters must not yield green. Weak-null is deterministic, no dependency on GC timing. Fault simulations for allocation/reserve uncertainty must be labeled simulations/source proof; do not assert ordinary reliable recovery from actual VM failure.

## 12. Current status and one successor

D200 adds/runs tests0, builds0, CI reruns0, source/test changes0. Existing source counts and CI are inherited from D199, **not freshly rescanned or rerun**: Prepared23/V28/Support34/Holder27/InitSettlement27/F18/O24/H42/C46/E36 (C/E82); Android753/relevant708/unrelated Fuel45. Final implementation07f1cff25ea5709c93eadd0386f627b6ac883199; existing run36297840386/job108559885219: model479/479 PASS0FAIL, Android unit and debug build PASS, artifact quota FAIL, overall workflow FAILURE. No endpoint/proxy test or compile evidence exists yet.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded for inherited implemented cores; overall workflow FAILURE due artifact storage quota.** This design has source/contract evidence only.

Direct M seam reads confirm raw callbacks17, Activity setters6, INIT/NEW1/1. Other whole-project product inventories are inherited unchanged from D199: Prepared/C/E/F/V product callers0; production Holder/Support0/0; HostIngress/proxy0/0. Ownership UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; planning_dispatch=false; Fuel OFF; version0.5.21/code50. D200 creates no runtime authority.

**Exactly one NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT EXACT CURRENT-BOUND OBSERVATION QUERY IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Implement only §1A's read-only query in existing ActiveGuidanceSnapshot.kt and new LegacyGuidanceBoundObservationIdentityTest.kt, plus required documentation closeout. Existing O mutation/association/counter/lifecycle semantics and P/C/E/F/H/L/V remain unchanged. No HostIngress/WeakIngress/slots/proxy implementation, actual Kakao/Android adapter, M/KNApplication/raw pair/UI/audio product port, clean issuer, C FREE integration, SDK/provider/device/APK, B/readiness/permit/Fuel/planning/waypoint, AWS/secrets/quota/version changes. Downstream endpoint design is conditionally frozen, not an additional NEXT task. Selected, not started.

D200 changes exactly this audit plus new authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical audits, MASTER/PHASE PLAN/DECISIONS and source/tests unchanged. Commit with [skip ci], reverify remote main and four-doc content/scope, then STOP. Commit SHA reported after creation, not self-embedded.
