# D196 — Post-prerequisite weak exact-A HostIngress / six-interface proxy design audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict and stop boundary

**Verdict B. Concrete smaller HostIngress prerequisite blocker: YES — preparation-time C marker ↔ typed root/H/L/V evidence custody is missing.** L through D192 and V through D195 remain CLOSED under their accepted dormant contracts. No new C/E/F/H/L/V defect is found. F.Original's Any fields alone do not require a core repair. The missing composition object must be designed before endpoint implementation, not silently hidden in a large endpoint/proxy slice.

This audit stops at that smaller blocker. Sections below distinguish verified current source, minimum prerequisite requirements, and preserved downstream D167/D179 obligations. They do **not** label the full HostIngress/port/proxy implementation contract frozen or authorize its implementation. A complete82-group endpoint test plan is deferred; the narrower custody matrix is supplied in §9. No next task is started.

First gate directly read remote main and matched `ed74bc1fe365267ba258948501ea28d391993327`. Fresh parent reads verify:

`4ffe7be7dd842436324d610f8385857b1a87aa07 → 2f6d458c9fc86ced56b49323213c63bf0fb2122d → ba965281494b47e52df42e9b103cb43268695c29 → e5386259c0a9323aa7de34d50a8a2208b5d8f41c → ed74bc1fe365267ba258948501ea28d391993327`.

Untruncated recursive blob maps show D195 changed exactly its audit, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. Source/tests unchanged. No AGENTS.md. Required documents and source/relevant seams were retrieved in the prescribed sequence; this continues D195 rather than reopening L/V design. Full fresh inventory covers39 main Kotlin files and32 test-source files. No code changes, test/build/CI rerun, SDK/view/device execution or vendor-document revalidation.

Anchors at input main: C=LegacyGuidanceOwnership.kt; E=LegacyGuidanceDelegateEpoch.kt; F=LegacyGuidanceFirstStartAssociation.kt; H=LegacyHostGeneration.kt; L=LegacySdkLineageHolder.kt; V=LegacyViewAttachmentIdentity.kt; O=ActiveGuidanceSnapshot.kt, including its current ActiveGuidanceReadOnlyCallbackBridge equivalent; M=MainActivity.kt; A=KNApplication.kt. Core paths are `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/`; M/A are in the parent package. Tests use matching `src/test` paths.

## 2. Source-derived smallest-primitive check

| Existing candidate | What it actually retains / why it cannot be reused as complete preparation custody |
|---|---|
| C.Marker, Attempt, Identity | Marker stores realm/role, no wrapped object. Attempt fixes mode and root/lineage/host/view markers. Identity adds claim/guidance/trip/delegateEpoch markers. C.matches/seal compare role/realm and exact references, not typed LegacyRoot/H/L/V. |
| C.matchesConsumedAttempt | Exact CONSUMED/current Attempt/sealed marker tuple only. It intentionally remains true after recorded host/lineage loss; no external pairing or currentness proof. C tests43–46 verify that distinction. |
| F.Binding | F6–21 fixes C/Attempt/Identity/E via E.reserveBySealing→C.seal. It first exists at final seal, not at early preparation, and contains no typed H/root/claim/Holder/L/V/token or raw capture pairing. |
| F.Original | F24–36 is invocation-local host/process/generation/claim/root/O plus trip/guidance/view/lineage Any. Its documentation disclaims marker authentication. It is neither preparation custody nor a trusted public assembler. |
| H.LaunchClaim | Exact H/root and owner marker/scalar launch identity; no C markers, Holder/L or V/token/raw pair. H must remain the host/claim authority, not gain an unrelated mapping ledger. |
| L/Support/Settlement | Exact process request/lineage chain only. No root/host/view/C mapping, by design. |
| V.Token | Fixed V/H/L, exact-current checked locally. No C markers, root/claim or raw view. Private raw pairing belongs to future original A, not V. |
| O.LaunchBinding (O556) | Private scalar launch/manifest/trip/start configuration binding; no C/H/L/V preparation tuple. Exposing it would not fill the missing relation. |
| AppWideFactoryAdmission.LegacyRoot | SDK-free root process/epoch/kind identity; no C marker/L/V mapping. Root work bookkeeping is not endpoint assembly proof. |
| Other source | BOnlyPreparedGraph and configuration/projection bindings have separate B/planning roles. No main-source object combines the required C preparation markers with typed L/V/H/root; no product C.prepare/F.Binding.reserve caller exists. |

F test fixture independently constructs C markers/Attempt/Binding before constructing host/root/claim and Any view/lineage. Its private `originalCurrent` Boolean models trusted caller evidence. Those tests correctly verify F's bounded association behavior, not marker-to-typed provenance. E tests verify reported slot/claim states, not physical SDK slots or HostIngress custody. Existing test success cannot manufacture the missing mapping.

### Exact substitution schedule

1. Trusted launch conceptually prepares C Attempt P with markers r/h/l/v intended for exact R1/H1/(Holder1,L1)/(V1,T1) and raw view W1. Suppose only P/markers survive async work, with no retained typed pairing.
2. At final route delivery, a naive assembler receives a different internally coherent tuple R2/H2/(Holder2,L2)/(V2,T2)/W2 and its own valid claim/trip. All **local** H2 CURRENT, Holder2.matchesCurrent(L2), V2.matchesCurrent(T2,H2,L2) and raw-pair checks can pass. No change to an already-live domain is needed for this counterexample; two isolated eligible domains suffice.
3. It reuses P's original r/h/l/v marker references and constructs the remaining late markers. C.seal/F.Binding.reserve can succeed: C has no typed references with which to compare tuple2 to preparation tuple1. It must not be changed to accept raw SDK state just to compensate.
4. F.Original constructed for domain2 passes that domain's H/claim/root checks and a dishonest/miscomposed freshness callback; supplied observation may match its trip. The marker interval intended for domain1 has been paired to domain2 without provenance.

Authority consequence: future endpoint could mutate/forward on the wrong original attachment while all individually checked marker/currentness facts are true. This is an unsupported composition permitted by missing custody, **not a claimed current product exploit, executed test, or C/F contract defect**. C production baseline still refuses prepare. Correct private preparation capture must make step2 fail before sealing/endpoint/slot operations.

Same-domain variant: T1 retires and same raw W is reattached as T2 under unchanged H/L. A late assembler that uses current T2 with old v marker loses the prepared interval even though raw equality and fresh V2 checks pass. Mandatory retirement/disarm would independently deny in a fully mediated product, but it does not replace the static marker-to-prepared-token relation. Fresh markers cannot repair either schedule.

Why separate: pairing begins at C.prepare, before final trip/guidance/Binding/endpoint exist; it survives async factory/route and can fail or retire without ever creating an endpoint. It has its own one-shot claim/retirement/ownership transfer obligations and SDK-free fake tests. A final-route endpoint constructor cannot reconstruct forgotten history. A lambda capturing an immutable tuple could retain facts, but is not an existing bounded typed one-shot primitive and does not settle its failure/retention contract. This is the genuinely smaller seam required by the user's B check.

## 3. Minimum prepared-evidence prerequisite, not a completed implementation specification

Working name: **LegacyGuidancePreparedEvidence** (future `action/LegacyGuidancePreparedEvidence.kt`), naming the missing responsibility. Name is provisional until the focused design audit; no file/class/API exists or is added now.

Minimum immutable SDK-free custody must include exact C realm, exact C.Attempt and mode, its original root/host/lineage/view markers, typed LegacyRoot, H.ProcessOwner + H, Holder + exact Lineage, V core + exact V.Token. Exact LaunchClaim and its marker become fixed when that claim is actually available; no latest-claim lookup. Whether claim is captured in the initial object or a one-shot typed next stage depends on the accepted prepare/claim chronology and must be resolved by the smaller audit. Do not guess a new chronology or silently read Attempt private mutable state.

| Pairing | Mandatory relation and independent fresh evidence |
|---|---|
| Root | marker === originally prepared root marker AND typed root === captured LegacyRoot. No scalar/current-root lookup. Root coordinator obligations remain external. |
| Host | original host marker paired to exact ProcessOwner/H; later effectAtDelivery with original host/O, exact claim/root must be CURRENT. Marker equality never means CURRENT. |
| Claim | late LAUNCH_CLAIM marker fixed to captured H.LaunchClaim for that same H/root; H checks actual currentness; no proxy-supplied replacement. |
| Lineage | original lineage marker paired to exact Holder/L, strongly typed, never only Any; fresh Holder.matchesCurrent(L). |
| View | original view marker paired to exact V owner/Token; fresh V.matchesCurrent(T,H,L). Independently require original-A private pair has same Token/raw and naviView === captured raw. |
| Raw view capture | launch-time raw W and T are captured together from A's trusted private pair. Final raw pair must still match **both**; same raw/new Token refuses. Raw custody stays outside SDK-free evidence. No global Token→View map. |
| Trip/guidance | only late TRIP/GUIDANCE markers paired to exact already launch-bound trip and freshly resolved nonnull guidance. Callback guidance must === stored guidance; first-start observed trip must === stored trip. Never later sharedGuidance/current-trip substitution. |
| Mode | exact early mode retained; late mode must equal it before seal. No re-read after successful C.enter. |
| Delegate epoch | late marker belongs to one exact C Identity; Binding.reserve supplies the unique associated E. No caller-supplied E. |

Minimum owner/lifetime: original launch integration strongly owns the SDK-free handle before final route success; async continuations carry that exact handle, not a process registry/current-preparation lookup. Original A owns any clearable raw launch capture. SDK callbacks must not retain A through a prepared evidence field. A stale handle alone cannot keep raw W/O/A/trip/guidance/port alive; no raw fields, callback/lambda, global map, queue/history in this primitive. H/L/V retain their already-audited bounded SDK-free/weak graphs; do not claim zero transitive retention.

Minimum one-shot semantics: one exact preparation may attempt final assembly at most once; duplicate/stale/retired completion refuses. Select an irreversible admission to assembly **before any reentrant external validation**; owner loss can retire concurrently/reentrantly; checks after each external seam and a final exact claim check must prevent publication. No lock spans H/L/V/C/E calls, private A port or SDK work. Consumed/retired evidence never returns to available. The exact opaque assembly claim, states, result ownership, cancellation/retirement arbitration, and two-stage prepare/seal allocation-failure policy are **not yet frozen** and are the focused successor's work. No new general currentness Boolean suffices.

Final assembly point remains M3201–3226 after exact pending trip/route checks and nonnull guidance3217–3225, before any replacement of setters3227–3232. Future early preparation captures view/T/H/L/root with mode/markers before async factory3171, not just today's M3133 raw view. Missing/mismatching H/claim/root/L/V/raw/trip/guidance/mode/marker or failed reserve means no published endpoint, no proxy install and zero setters. There is no attached-disabled placeholder for a failed assembly.

Binding.reserve→E.reserveBySealing→C.seal is already one-shot for that C Attempt; the new object must **not seal C separately first**, or Binding.reserve will refuse. It also must not call reserve twice. Sealing is not endpoint publication, installation or C.enter. If failure occurs after seal, exact no-entry cleanup still belongs to the preparation owner; never unseal/reset/remint. Pre-E failure has no E receipt to invent. Post-E failure revokes that exact E. Neither failure path automatically calls C.cleanupSucceeded, finishes root or manufactures TerminalTail.

Open design questions to close next are confined to this prerequisite: creation/admission chronology, original-A raw-capture identity without a strong graph in the SDK-free handle, exact claim of assembly and retirement ordering, transfer to sealed evidence/endpoint owner without duplicated authority, and fail-closed behavior across reserve/allocation/publication. They are reasons to select **design/evidence audit**, not to prematurely select implementation.

## 4. F boundary and existing API reconciliation

**F.Original Any typing alone: concrete blocker NO under the trusted internal-construction boundary.** F does not interpret arbitrary view/lineage Any as authenticated authority. Its freeze checks exact raw trip and copied association inputs; H validates exact original owner/claim/root. The future endpoint must build Original invocation-locally from its fixed evidence and attached raw capsule. Only its private invocation-local functions may supply readObservation/readAppFreshness. Proxy/public ingress cannot accept Original, arbitrary Boolean, freshness supplier or observation/effect lambda. Changing F now is unnecessary and forbidden.

Source correction to the illustrative first-start sequence: F.associate at64–66 already rejects inherited O monitor and calls `epoch.claimFirstStart()`. **Endpoint must not preclaim** then invoke F: E would be IN_PROGRESS and F's second claim would refuse. Correct preserved choreography:

lane → proxy/E/consumed prerequisites → one weak promotion → endpoint exact binding/capsule/guidance and inherited-O-monitor refusal before H → fresh H/L/V/raw checks → locally construct Original (no SDK getter) → F.associate → F obtains the sole first-start claim → F opens exact O live event → controlled observation reads/rechecks → copied freeze → fresh checks → deterministic H.bind/O association → E association receipt → C START_OBSERVED → E history commit → finally balance live event.

Only after HISTORY_COMMITTED may endpoint independently acquire E.claimDelivery, require exact C current interval and fresh attachment facts, forward started to original view, recheck before app flags/UI, and release in finally. History is not presentation authority. Nested end/loss blocks presentation. Do not duplicate association or add an external seam between true H.bind and receipt/history.

Private first-start freshness must compare same attached capsule/Binding, C.matchesConsumedAttempt, E installed/armed/not revoked/no loss/IN_PROGRESS/not ended (F checks its own claim), exact original H/claim/root, Holder/L, V/T/H/L, original private raw pair/raw field and fixed guidance/trip. It must not call claimFirstStart again, use claimDelivery while first start is in progress, or mutate H/O as a probe. Cross-core queries occur in separate completed calls; thread-safe snapshots still rely on the trusted serialized delivery lane.

Observation choreography obligation remains D179's per-getter fence, not current M450–498 wholesale: gate before first SDK read, read exact guidance.trip, recheck and require stored trip; read/copy goal and each accessed POI property, ordered vias and their properties, required route/options projections with a check after every external getter/list traversal seam before another read. Loss aborts the remaining read chain rather than becoming a harmless diagnostic null. Required read error rejects F's first claim. Optional diagnostics cannot authorize association or hide loss. ActiveGuidanceSdkObservation may carry invocation-local exact trip/route references; it is **not universally raw-free**. Do not retain it in endpoint/proxy; F.freeze detaches required app-owned association values. A minimal future reader should omit unused raw route/diagnostic reads where permitted by the existing projection contract. Its concrete port method signatures remain deferred behind §3.

## 5. Preserved endpoint / proxy / port constraints (not implementation-ready)

Future role names reserved for discussion: `LegacyGuidanceHostIngress` standalone internal attachment endpoint and `LegacyGuidanceDelegateProxy` one six-interface thin adapter. No classes/files are selected for immediate implementation. Original A strongly owns endpoint; endpoint has immutable SDK-free sealed evidence and one atomically clearable immutable raw capsule, ATTACHED→DETACHED only.

Fixed evidence ultimately contains F.Binding(C/Attempt/Identity/E), typed ProcessOwner/H/claim/root, Holder/L, V/T and provenance from §3, plus prepared mode. **Raw guidance/trip/view and original A/O/port must not enter fixed SDK-free evidence.** Raw capsule contains exact original-A-bound typed port, O and raw host identity if needed for H/F, W/guidance/trip. Prefer no Android Activity-typed field or redundant direct A field in endpoint. The original host identity can be kept privately in capsule for H/F (still a strong A edge while attached); a narrow port may itself capture A. This placement does not make proxy strong-reach A. Final exact representation/accessors await the custody design, rather than an arbitrary public raw-context getter.

Port responsibilities remain narrow: exact private pair/raw-field check without returning a replacement; guarded copied observation; exact same-call raw-view family effect; bounded first/terminal presentation writes; exact view voice query and guarded voice-local operations. Each port call is an external reentry seam. No currentActivity/current-owner/current-guidance discovery; no general Activity facade; no proxy-visible withCurrentHost/resolve/runIfFresh or raw capsule/Original return. A private checkpoint used within a multi-getter port may be invocation-local and fixed by endpoint, never retained or supplied by proxy; exact type is not frozen here.

**Actual Kakao interfaces in next slice: NO.** The selected next task is SDK-free custody design, not even endpoint implementation. Later SDK-free evidence/endpoint composition can use controlled ports/fakes without M wiring; the actual Kakao proxy is a separate meaningful adapter with17 compile-time signatures. It must eventually be compiled against the pinned SDK, not be claimed covered by fake families. This split protects raw-payload and Android-lane boundaries while allowing real C/E/F/H/L/V fakes; it is not a preference to avoid signature checking forever.

Later actual proxy owns the fixed Android lane check: nonnull `Looper.getMainLooper()` and `Looper.myLooper() === main`, preserving D179's rule (inherited, not newly runtime-verified). No retained arbitrary lane lambda or A-bound checker. SDK-free fakes model the lane explicitly and cannot establish Android enforcement. Actual proxy may import Looper/Kakao and remain unwired when separately authorized; deferral does not imply it must wait until product wiring.

Proxy strong fields: exact SDK-free Binding/E association or minimum C/E/Attempt/Identity, one WeakReference to its single endpoint, one permanent detached bit and optional bounded diagnostics only. Do not strongly retain the prepared/raw capture, endpoint, port, A/O, raw view/guidance/trip, callback payload/closure. One proxy reference for state/location/route/safety/voice/CITS slots. Never rebind.

Every callback: lane first; detached and SDK-free E/C preconditions; weak.get exactly once into local; null inert; exact endpoint/Binding/capsule and callback guidance === stored guidance before any raw getter; then fresh H/L/V/raw/claim and family gate. Off-lane/busy/stale returns immediately, voice false; no post/runOnUiThread/wait/queue or payload retention. Endpoint promotion is reachability, not a lease. Wrong guidance cannot be rescued by sharedGuidance at delivery. First observed trip must === stored launch trip; mutable guidance.trip alone is not provenance.

## 6. Actual E API mapping and all17 current signatures

Existing API sufficiency is preserved for the stated decisions; no missing E method has been demonstrated. Concrete endpoint implementation stays deferred at §3.

| Family / action | Actual APIs and ordering constraint |
|---|---|
| Install | recordSetterAttempt(slot), external setter, recordSetterReturn(slot), external exact readback, recordInstallReadback(slot, EXACT_OWN), finishInstall(), arm(receipt). |
| Effective ingress | C.matchesConsumedAttempt; E internal consumed query plus installed/armed/revocation/loss/start/presentation gates. classifyDelivery UNKNOWN is never identity evidence. |
| First start | F exclusively invokes claimFirstStart/rejectFirstStart/recordAssociationSucceeded/commitStartHistory; no second start ledger. |
| Ordinary / started presentation | claimDelivery, deliveryStillCurrent, releaseDelivery finally; C.classifyDelivery == EXACT_CURRENT_INTERVAL with independently derived fresh facts; H/L/V/raw checks before and after seams. |
| End | claimEnd latches ENDED and cancels ordinary grant; endEffectsStillCurrent exact EndClaim plus fresh external facts; releaseEnd finally. Pre-start end has presentationEffects=false. |
| Voice | voicePermission before claimDelivery; once held, deliveryStillCurrent (voicePermission deliberately denies while busy). Release finally. |
| Loss / cleanup | lose(HOST/VIEW/CLAIM/LINEAGE), revoke; exact C disarm/loss; recordNoEntryDisarm, recordCleanup all6, recordOriginalLaunchCleaned, recordProducersRetired, noEntryCleanupReceipt. Receipt is not automatic C FREE/root settlement. |

Below, `g: KNGuidance` is the first parameter in every row. These are current M signatures, not newly compiled proxy evidence. All return Unit except shouldPlayVoiceGuide(Boolean).

| # / M | Callback and remaining parameters | Partition / preserved effect sequence |
|---|---|---|
|1 /3291|guidanceGuideStarted(g)|First-start F association/history; separate DeliveryClaim for exact view then fresh app flags/UI.|
|2 /3303|guidanceCheckingRouteChange(g)|Ordinary route: exact O ROUTE_CHECK_BEGIN, recheck, view, recheck, status.|
|3 /3311|guidanceRouteUnchanged(g)|Ordinary route ROUTE_CHECK_UNCHANGED, view, status, each fenced.|
|4 /3319|guidanceRouteUnchangedWithError(g, error: KNError)|Ordinary ROUTE_CHECK_ERROR; error getters only after ingress; fenced view/status/log values.|
|5 /3327|guidanceOutOfRoute(g)|Ordinary OUT_OF_ROUTE, view, status.|
|6 /3335|guidanceRouteChanged(g, fromRoute: KNRoute, fromLocation: KNLocation, toRoute: KNRoute, toLocation: KNLocation, changeReason: KNGuideRouteChangeReason)|Ordinary ROUTE_CHANGED; current view forwarding uses guidance only; payload/diagnostics same-call only.|
|7 /3350|guidanceDidUpdateIndoorRoute(g, route: KNRoute?)|Ordinary INDOOR_ROUTE_UPDATED then exact view.|
|8 /3366|guidanceDidUpdateRoutes(g, routes: List<KNRoute>, multiRouteInfo: KNMultiRouteInfo?)|Ordinary ROUTES_UPDATED then exact view.|
|9 /3376|guidanceDidUpdateLocation(g, locationGuide: KNGuide_Location)|Ordinary exact O copy ticket→copy outside locks→fresh complete requiring true→fresh view; balance ticket finally.|
|10 /3385|guidanceDidUpdateRouteGuide(g, routeGuide: KNGuide_Route)|Ordinary O progress→fresh view.|
|11 /3394|guidanceDidUpdateSafetyGuide(g, safetyGuide: KNGuide_Safety?)|Ordinary exact view only after gate.|
|12 /3401|guidanceDidUpdateAroundSafeties(g, safeties: List<KNSafety>?)|Ordinary exact view only after gate.|
|13 /3452|didUpdateCitsGuide(g, citsGuide: KNGuide_Cits)|Ordinary exact view only after gate.|
|14 /3359|guidanceGuideEnded(g)|Terminal EndClaim before O end/C GUIDANCE_ENDED/view/UI; recheck each seam; duplicate inert, no FREE.|
|15 /3408|shouldPlayVoiceGuide(g, voiceGuide: KNGuide_Voice, newData: MutableList<ByteArray>): Boolean|Voice query exact current view; true only after final claim/attachment recheck; all failure defaults false.|
|16 /3415|willPlayVoiceGuide(g, voiceGuide: KNGuide_Voice)|Voice effect DeliveryClaim; guarded app/TTS/focus/recognizer/UI chain then view.|
|17 /3439|didFinishPlayVoiceGuide(g, voiceGuide: KNGuide_Voice)|Voice effect DeliveryClaim; exact view first, recheck and independent local voice revision/ownership before any reset.|

Ordinary families need E COMMITTED/ACTIVE; sequential valid events are allowed, nested delivery is rejected without queue. Route/location/progress observation calls remain deterministic exact-O work; external view/UI/audio is outside all monitors. Old bridge cannot be called wholesale: started forwards even when association false; location forwards despite copy failure/ignored completion Boolean. No pending-launch predicate after accepted start clears O.pendingLaunch. First-start and terminal paths do not use the ordinary gate in a way that prevents legitimate initial/terminal decisions.

Ended closes presentation before external work; active EndClaim can authorize exact original O end/history and separately gated view/reset. End-before-start closes without active effects. End during association prevents later presentation. Do not detach capsule merely at claimEnd before its own permitted closure completes. No end/vendor return/throw creates reuse or root settlement.

Voice obligation: should queries only exact original view under delivery claim and returns answer AND final freshness, never caches true. Will: fresh ingress before navigationVoiceActive mutation; check around TTS.isSpeaking/stop, audio-focus abandon, recognizer cancel, each UI write and final view. Capture exact focus request/local revision; after external abandon do not blindly clear a replacement request as M2888–2893 currently can. Finish: exact view then fresh epoch/attachment AND independently unchanged local voice ownership/revision; without proof, no local flag/button re-enable. No per-utterance ID is inferred from payload equality or E. These D167 obligations are retained; the precise port/reducer method set is not declared implementation-ready while the earlier custody design is open.

## 7. Installation, lifetime, retention and locks retained

Assembly ≠ installation ≠ receipt ≠ arm ≠ C.enter. Create fully validated endpoint/proxy before any slot write. Same proxy, slot order STATE/LOCATION/ROUTE/SAFETY/VOICE/CITS. Preflight all6 null under the clean mediated premise; foreign value refuses overwrite. Record attempted before setter, returned after normal return, exact readback separately. Before finishInstall/arm revalidate all6 current identities and all attachment facts. E's mask receipt is reported evidence, not simultaneous vendor-field transaction. No callbacks during prefixes0..5, installed-unarmed, or armed-before-consumed; voice false and getters/effects0.

Final receipt/freshness and prepared-mode selection precede arm → C.enter exact tuple → immediately preselected INIT/NEW expression. No log/post/lookup/mode read/marker mint/arbitrary allocation seam after successful enter. Entry refusal revokes and follows exact cleanup. Synchronous callback within vendor expression may enter because E is armed and C consumed; never wait for normal return. Return/throw history cannot release consumption. One consumed interval has no successor under current strict envelope.

Detach triggers: host/lifecycle loss, view removal/replacement/V retirement, claim retirement/supersession, lineage invalidation/admission, exact pre-entry cleanup, explicit retirement. Publish E lose/revoke and appropriate C/H/L/V denial in completed serialized calls before external work; proxy permanent detached; atomically clear whole endpoint capsule and A's exact endpoint slot; cleanup-local exact guidance/proxy then compare-clear-readback all6 outside monitors; record outcomes and drop locals. Clear only own slot, preserve foreign values. Getter/setter/readback failure remains sticky. No later null erases failed cleanup. No-entry C cleanup requires all established receipts/producers/original launch facts; none is inferred from detachment alone. Pre-E assembly failure cannot fabricate an E cleanup receipt.

Direct graph: A→endpoint→atomic nullable raw capsule→original port/host/O/view/guidance/trip; endpoint→SDK-free sealed typed evidence; SDK→proxy→C/E/marker binding and **weak endpoint only**. Typed evidence transitively retains H weak wrappers/bounded claim/root and L/V owners, as D193–D195 qualify. Prepared evidence cannot point strongly to raw launch capture/endpoint. No global registry, raw tombstones or retained callback lists/location/routes/voice bytes/safeties/CITS. A↔endpoint local cycle can collect once external strong roots disappear; detach clears promptly. Vendor q/view retention remains outside this proof, so no global leak freedom.

A previously promoted endpoint/capsule may survive on stack after detach but must fail before its next effect. Logical loss cannot undo an already entered view/SDK call. No raw payload is queued to main or stored for later. Endpoint/proxy atomic reads/swaps finish before C/E/H/L/V/port/O work. No endpoint monitor across external calls, no new cross-core nesting. Existing H→deterministic O mutation remains; never O→H. Refuse inherited exact O monitor before endpoint H query and preserve F64 guard. Do not call through O.capture, whose read callback holds O. New prepared-evidence arbitration must also release its local lock before cross-core/port work; detailed linearization is part of the smaller design.

## 8. What is and is not ready

| Question | Decision |
|---|---|
| Reopen L/V? | NO. Their accepted bounded identity/settlement contracts remain closed. |
| Narrow F.Original first? | NO concrete need. Correct private endpoint construction can safely supply existing F; arbitrary external Original is forbidden. |
| Missing typed preparation custody? | YES; no reusable current object. Earliest distinct prerequisite. |
| Product raw pair/guard must be wired first? | NO. D193's private A pairing/guard contract stays fixed; isolated modeled raw capture can support custody design/fakes. Missing product wiring is not itself a reason to modify M. |
| Full endpoint/proxy implementation ready? | NO. B stop; constructor/port signatures and transfer protocol are not frozen. |
| Dormant feasibility | YES in principle after custody contract: real C/E/F/H/L/V, SDK-free raw/port/lane fakes, deterministic weak clear. This is not authorization to implement now. |
| Actual six Kakao interfaces next? | NO. They belong to a later explicitly reviewed thin adapter; compile signature evidence remains necessary then. |
| Next implementation boundary now selected? | NONE. Next task is the smaller design/evidence audit only. No bundled endpoint/proxy implementation successor. |

## 9. Focused prerequisite evidence requirements and deferred endpoint cases

No tests added/run or predicted @Test count. The smaller design must produce exact APIs/transitions and fake requirements covering:

| Group | Minimum observable future evidence |
|---|---|
| P1 | Preparation captures exact marker↔typed root/H/Holder-L/V-T relation in same trusted no-external-seam segment as accepted C.prepare; no handle for refused prepare. |
| P2 | Individually substitute root, ProcessOwner/H, Holder/L, V owner/Token with otherwise-current objects; assembly refused before seal/endpoint/setter. |
| P3 | Same raw/new Token and same H/L/new interval refuse old preparation; old marker remint cannot rescue it. |
| P4 | Exact claim timing/link to H/root frozen; retired/foreign/current-claim substitution refuses. |
| P5 | Mode change or early marker change refuses; only authorized late markers introduced. |
| P6 | Launch raw capture and final original-A private pair both exact; wrong A/O/raw/pair refuses without global/current lookup. |
| P7 | Exact one-shot assembly success; duplicate/stale route return refuses; both contenders accounted. |
| P8 | Retirement before claim, during external validation, before seal and before publication; no revived or second success. |
| P9 | C.reserve/seal refuses or already sealed; no endpoint/install; no repeated seal or rollback. |
| P10 | Success-after-seal but local publication failure is fail-closed with exact cleanup ownership and no reusable evidence. |
| P11 | No raw graph/function/global registry in SDK-free handle; clearable raw capture released on all terminal/loss paths without SDK proxy strong reachability. |
| P12 | No external/cross-core call under new arbitration lock; inherited O guard; actual reentry and accounted concurrency, failures/timeouts/joins/no sleep. |

The larger supplied82 groups remain deferred acceptance obligations, not executed or fully implementation-mapped here: preparation1–14 depends on P1–P12; endpoint15–25, weak proxy26–33, install34–43, first44–52, ordinary53–60, ended61–66, voice67–74 and structural75–82 remain D167/D179 constraints with the API reconciliation above. They must be concretized after the earlier primitive, not counted as82 tests. Signature inventory is all17, not fake compile coverage. D195 fake limitations (missing per-seam hooks, cleanup effect counter, test-only guard and Boolean endpoint) remain in force.

## 10. Counts, inherited CI and current product

Fresh annotation scan: V28, Support34, Holder27, Settlement27, helper18, O24, H42, C46, E36, C/E82; Android730/relevant685/unrelated Fuel45 (9+36). D196 tests added0/tests run0/builds0/CI reruns0.

Inherited final V implementation `ba965281494b47e52df42e9b103cb43268695c29`, [run36292727528](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36292727528), job108545773416, independently checked in D195: model479/479 PASS0FAIL, full Android unit/debug PASS, artifact storage quota FAIL, overall FAILURE. D196 does not claim a new CI inspection/run or any evidence for absent prepared-evidence/HostIngress/proxy. Initial D194 test-fixture failure remains historical and is not promoted to PASS.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

| Product surface | Current status |
|---|---|
| Dormant L / V prerequisites | CLOSED through D192 / D195 under bounded contracts |
| V class / product caller | exists /0 |
| Prepared custody / HostIngress / six-interface proxy |0 /0 /0 |
| M/A H/L/V/C/E/F integration |0; no production exact tuple |
| C/E/F product callers |0/0/0 |
| Production Holder / Support; Support product caller |0/0;0 |
| Raw callbacks / Activity delegate setters |17 /6 |
| INIT / NEW / direct SDK starts |1 /1 /0 |
| Factory expressions |3 legacy +1 dormant B =4 |
| Ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once / SDK idle |OPEN / NOT ENFORCED; NOT PROVEN |
| G6-ACTIVE / G6-EXEC / real-call authorization |OPEN / OPEN / NO |
| planning_dispatch / Fuel / version |false / OFF /0.5.21 code50 |

Current M124–130 still implements the six interfaces; setters3227–3232 target Activity. M3133 captures raw view only; sdkInitialized Boolean157/1074 remains. M1125 publishes naviView before add1127; placeholder1149 removes without clearing it. Voice3413 still defaults true when view missing. Callbacks/raw observation/forwarding, lifecycle206–282 and cancel/reset2963–2992 remain unmediated. This audit repairs none of those product behaviors. No source/test/C/E/F/H/L/V/M/A/B/readiness/permit, SDK/provider/device/APK/current or synthetic S, Fuel/planning/waypoint, AWS/secrets/quota/model/version changes.

## 11. Exactly one successor and documentation closeout

**NEXT EXACT TASK: GPT-6 Astra / Medium — DORMANT PREPARED MARKER / TYPED EVIDENCE CUSTODY AND ONE-TIME ASSEMBLY DESIGN / EVIDENCE AUDIT ONLY.**

Freeze §3's smallest independent capsule/staged-custody API, creation chronology, exact identity checks, raw-capture trust boundary, one-shot assembly/retirement and failure/retention/lock rules using unchanged C/E/F/H/L/V. Decide the bounded implementation slice only after those details close. No HostIngress/proxy implementation, actual Kakao interfaces, M/A raw pair/guard, clean issuer/FREE/reinit or product wiring in that successor. This task is selected, not started.

D196 changes exactly this new audit plus minimum authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. D167/D179/D182/D193–D195 and all historical evidence, MASTER, PHASE PLAN and ASRA_DECISIONS remain unchanged. This refines the previously required private assembly boundary; it selects no different durable product architecture. Documentation commit uses [skip ci]; verify remote main, exact four-file blob delta and content, then STOP. Commit SHA and verified main are reported at closeout.
