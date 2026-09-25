# D-167 — Guidance delegate-epoch proxy / callback-ingress ownership contract

Date: 2026-09-26 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## Verdict, scope and evidence

**A — DELEGATE-EPOCH PROXY / CALLBACK-INGRESS OWNERSHIP CONTRACT SUFFICIENTLY DEFINED for a dormant SDK-free implementation slice. Concrete remaining callback-ownership design blocker: NO.** This is conditional app-callback containment in D163's strict one-escape Phase-5 evidence envelope, not production enforcement, exactly-once vendor invocation, SDK drain, safe Android recreation or acceptable final V1 reuse policy.

First remote-main check before any modification matched **e994aafa8ac67f692b2614fb38538f6b5046f194**. Mandatory documents/source were fetched at that immutable head in the prescribed order, with relevant sections read; a fresh complete 33-main-Kotlin inventory confirmed the callback/start/delegate surfaces. No AGENTS.md was present in the untruncated repository tree. No source/test changes, test/build/CI reruns, SDK/provider/device execution, new bytecode execution or external vendor research occurred. D161/D162 pinned SDK findings are inherited evidence, not newly executed verification.

Source shorthand: **M** MainActivity.kt, **O** action/ActiveGuidanceSnapshot.kt, **C** action/LegacyGuidanceOwnership.kt, **H** action/LegacyHostGeneration.kt, under app/android/app/src/main/kotlin/com/rainbowphone89/asra/. Anchors below refer to the checked head. **S** means current source; **I** inherited pinned findings; **D** selected future contract. Future APIs/states described here do not exist yet unless expressly named as existing.

D166 bootstrap, early prepare, late mode comparison, exact seal/ENTER and composite exclusion remain unchanged. Canonical production guidance ownership stays UNKNOWN_BASELINE; no clean issuer is enabled. All start/delegate/callback mediation and clean issuance must be enabled atomically in a later reviewed integration. No broad bootstrap/mode/exclusion re-audit is selected.

## 1. Source findings and boundaries

M3291–3456 has exactly 17 delegate overrides across six interfaces. Started, seven route-state families, ended, location and progress use the observation bridge. Safety, around-safety, all three voice callbacks and CITS bypass it. No callback currently has the proposed epoch/host ingress fence.

O2461–2482 does beginLiveEvent → read SDK observation → onGuidanceStarted → forward regardless of the Boolean → return bound, with finally endLiveEvent. M3296's false check is after forwarding. O1746 invalidates live authority before checking retired trips or pending association. A retired trip returns false after invalidation; mismatch calls loseContinuity, clearing pending/bound guidance, location, route and start-observed state. Counter exhaustion can also refuse. True advances guidanceEpoch, binds the exact pending launch/configuration, sets observation start history, clears pendingLaunch and opens route binding. This is destructive mutation, not a harmless match predicate.

C205–218 requires startObserved before EXACT_CURRENT_INTERVAL. Therefore it cannot admit the first start. C.observe accepts exact consumed attempt/tuple and stores history even after host/lineage loss; it grants no forwarding. Its ended history intentionally does not veto later interval classification. The future epoch must separately control first-start admission and presentation end; neither is a newly found D164 core defect.

M450–498 reads guidance/trip/routes/configuration and nullable/read-error wrappers; a thrown getter may be represented as READ_ERROR rather than propagated. Association's current stop/options rules tolerate some unknown values; an observation Boolean alone is not new physical provenance. Future first-start validation must require the exact trip and readable matching goal, no READ_ERROR in the trip/goal/vias/requested-option inputs used for association, and no contradictory options. SDK_NULL vias may match only the already recorded explicitly-empty manifest rule. Unsupported/default option evidence stays bounded by the existing manifest/configuration contract; no effective-provider-default claim is added. Diagnostic remaining distance/time failure is not itself a different guidance owner.

D161 establishes ordinary strong six-slot fields, simple identity getters and nullable setters, mixed captured-delegate and current-slot delivery, and additional vendor q/view retention. It does not establish atomic six-slot publication, universal callback cancellation or immutable vendor request IDs. D163's proved clean sole-entered interval plus exact guidance/trip/lineage/epoch permits **conditional interval attribution**, including its vendor retry descendants. Matching mutable guidance.trip alone, or an isolated clean-test realm substituted into production, does not.

## 2. Selected proxy and retained identities

Choose **one proxy object implementing all six KNGuidance delegate interfaces**, with the same exact proxy reference in all six slots. Six independent proxy objects add no required authority. One immutable epoch binds the canonical realm, exact Attempt and sealed Identity (root, claim, SDK lineage, guidance, trip, host, view attachment, delegate epoch and mode). Identity never changes, is never reconstructed from a scalar, never reattached to B and never restored on resume/reinit.

The SDK may retain the proxy. It may strongly retain only the SDK-free epoch/markers, canonical ownership reference and constant-size diagnostic state. It holds **one WeakReference to an exact HostIngress endpoint owned by A**, plus a permanent-detach bit; the endpoint itself belongs to the original attachment and cannot retarget. Do not store an Activity-bound function, bridge, observation owner, raw guidance/trip/view or closure strongly in proxy/epoch. Promote the endpoint only on the app delivery lane for the current callback; it resolves original A/owner/view and verifies their exact identities. No currentActivity lookup or B fallback. Raw callback arguments and copied SDK observation are temporary within that delivery; existing D155 root payload ownership remains separate.

Epoch decision core stores app-owned marker types, not arbitrary Any payloads pretending to be markers. Tokens contain a back-reference only to the SDK-free epoch, not the endpoint. No callback registry, event log, growing queue or per-callback retained SDK graph. One consumed epoch may persist for the process lifetime. Repeated provably no-entry preparations can allocate separate retired proxies; the app retains no growing list, but cannot promise the SDK retains a bounded number of captured proxies. Each retired proxy is inert and has no strong host graph. Vendor q/view capture remains outside this bound.

## 3. States, arm point and exact consumed evidence

Use small orthogonal facts rather than an enormous combined enum:

- Installation: RESERVED → INSTALLING → INSTALLED_DISABLED; uncertain write/cleanup is sticky PARTIAL_UNKNOWN/CLEANUP_UNKNOWN until the specifically permitted readback resolution below, with failed cleanup absorbing.
- Delivery: DISABLED → ARMED_PRE_ENTRY once; effective ingress additionally requires exact consumed ownership. REVOKED is irreversible. There is no rearm.
- First start: UNCLAIMED → IN_PROGRESS(exact token) → COMMITTED or REJECTED permanently. Missing completion remains blocking. Foreign claims cannot complete. Revocation forbids further association/presentation; an exact already-completed true association may still commit history without reopening delivery.
- Presentation: NOT_STARTED → ACTIVE → ENDED; host/view/claim/lineage loss permanently disables delivery for this epoch. ENDED is absorbing and independent of C.guidanceEnded.
- At most one ordinary delivery token and one terminal-ended token; bounded install/write/detach masks. No external effects under the epoch lock.

**Arm before ENTER**, after the six-slot receipt and final freshness check. Arm alone never admits any callback. Effective enabled condition is armed + not revoked + exact consumed attempt/tuple + current original endpoint/claim/view/lineage. Then call C.enter and, on success, the already selected INIT/NEW expression immediately. No epoch mutation, post, mode read, logging or other effect belongs between successful enter and the vendor expression. If enter refuses, no vendor expression; revoke the arm and follow exact pre-entry/duplicate-consumed handling. Do not wait for normal vendor return: synchronous first-start during vendor invocation must work.

There is one **narrow read-only ownership API dependency**: a predicate conceptually named matchesConsumedAttempt(attempt, identity). Under C's existing lock it returns true exactly when phase is CONSUMED, current is that exact realm-bound attempt, and every sealed identity component matches by reference/mode. It does not require START_OBSERVED, set history, check UI eligibility, enter, reset or execute callbacks. Current C lacks this predicate: inspect().phase plus classifyDelivery()==UNKNOWN is insufficient because UNKNOWN also covers a noncurrent token. Do not inspect/write Attempt internals or fabricate NORMAL_RETURN as an identity probe. This fully specified query can be implemented/tested alongside the new dormant epoch core; it is an API extension, not a changed D164 state machine or another design-audit prerequisite.

The ownership query is evaluated outside the epoch lock. The epoch rechecks its own exact identity/arm/revocation and fresh external host/lineage facts when claiming. CONSUMED/current tuple is stable forever in C; invalidation still vetoes effects through the epoch and actual-delivery guards. All product claim/host/view/lineage transitions and SDK/view effects use the main app delivery lane as in D156. The epoch's synchronized methods tolerate concurrent claim attempts, but a returned token is not authority to execute UI on arbitrary threads. Unexpected off-lane proxy callbacks reject immediately (voice false); no hidden raw-payload queue or wait-for-main is selected. Fakes may model concurrency at the decision boundary without claiming Android effects are concurrent.

Arm-before-enter callback: exact-consumed query is false, so no association/effects. Post-enter/pre-expression delivery cannot normally interleave on the selected main lane without an external hook; none is permitted. Even a hypothetical matching event does not gain authority without the sole-interval premise. Old/unmediated producers would invalidate the whole integration, not become safe because phase is consumed.

## 4. First-start claim and observation ordering

1. Raw proxy started enters the expected delivery lane. Verify exact proxy/epoch/attempt/tuple, armed/not-revoked, complete install receipt, exact consumed predicate and original guidance identity before reading SDK state. Promote only A's endpoint and validate H generation, launch claim, V attachment and L lineage.
2. Atomically claim UNCLAIMED → IN_PROGRESS with a new opaque token. A simultaneous/reentrant/duplicate start fails without SDK reads, observation mutation or waiting. No START_OBSERVED is set here. Claim is not an adapter ResponseSink.
3. On exact original owner, open a balanced live-event scope only after guarded eligibility. Read candidate SDK observation **outside epoch/core/host locks**. The open event must span the read so reentrant planning cannot mint authority in the middle. Gate again after all getters: epoch claim still current, H/claim/V/L still current, raw guidance/trip exact and association inputs eligible. A getter/read error in required association inputs permanently rejects this start claim; no forwarding or history.
4. Through H's exact current-claim deterministic mutation boundary, check O.isCurrentPendingLaunch(original claim generation, exact trip), then call O.onGuidanceStarted with the already-copied inputs. H.bind can supply this deterministic Boolean mutation: true preserves the opaque host claim; false/throw retires it. No SDK read/view forwarding inside that host→observation critical section. Do not use bindPendingTrip/failPendingLaunch to probe stale state.
5. False/exception: mark first start REJECTED and presentation disabled permanently; never retry association on a later duplicate. Mutations already made to the exact original observation are retained as failure history/continuity loss, never applied to B or magically rolled back. C remains consumed, no START_OBSERVED, no view/UI started effect, root/effect live/uncertain. This intentionally chooses safety over recovering from an unidentifiable early bad event.
6. True: preserve an exact association-success receipt for this already-owned ingress claim. Only now invoke C.observe(START_OBSERVED) with the same fixed attempt/tuple, outside epoch lock. When it returns true, complete the exact claim as COMMITTED. If H/L/claim is lost after association succeeded, recording start history is still permitted for this exact consumed interval, but ACTIVE/forwarding is refused. No new association may run after loss.
7. Revalidate before view forwarding, then again after the external view call before started UI/flags. Only an eligible COMMITTED active epoch may set guidanceActive=true and perform the accepted-start safeDrivingAfterCancel=false transition. A nested ended/loss revokes further effects. Finish the original live-event scope in finally even on error; balancing bookkeeping on the captured exact owner is permitted after invalidation and is not renewed host authority.

If C.observe unexpectedly returns false after association true, the mutation was authorized by the preexisting exact consumed/ingress/host claim; it was not a foreign callback mutation. This result is unreachable under the unchanged C monotonic-consumed invariant with the fixed tuple, but the caller must fail closed: reject/poison ingress, never forward, preserve root uncertainty and no reuse; do not retry against another token or undo a possibly superseded observation. A fake must exercise this defensive branch. If observation succeeded but the commit callback never returns, leave the first claim blocking; never infer success from timeout.

**Bridge choice: new narrow association-only orchestration helper, existing observation state methods unchanged.** Do not reuse current guidanceStartedEvent wholesale, even with forward={} as the complete protocol: its read and destructive association are contiguous with no post-getter host/epoch recheck seam and its Boolean has no claim identity. The future helper coordinates beginLiveEvent/read/recheck/guarded association/finally-end, returns a claim-bound outcome, and never forwards. Existing O methods are sufficient; no O state-machine/API split is required. Host H.bind is used only for the deterministic copied-data association, not arbitrary callbacks. The helper/wiring is later; the next SDK-free epoch slice models receipts rather than importing O/Android/SDK.

Adapter placement: factory/route work continues existing tracked protocols. The escaped ORDINARY_GUIDANCE_EFFECT remains pending/live/uncertain. First START uses a dedicated epoch one-shot claim, **not an adapter success/error/stale response**. No TerminalTail, finishStep/finishRoot or fabricated completion follows either association outcome or vendor return. START then vendor throw preserves startObserved history plus ambiguous throw; any earlier valid forwarding was conditional at its actual effect boundary, not retroactive drain proof.

## 5. Claim lifetime, ongoing delivery and terminal presentation

O's PENDING→BOUND transition clears pendingLaunch but does not invoke H or retire its exact LaunchClaim. H.bind(true) retains that claim. After accepted start use H.effectAtDelivery with the same nonnull root/claim/original owner plus the epoch's COMMITTED association; **do not keep using isCurrentPendingLaunch for active callbacks**, since it correctly becomes false. No new active claim, scalar reconstruction or claim-null bypass is needed. Lifecycle clear/new launch/reinit/fail retires the original claim; no resume revival. Every future observation continuity-loss path must also veto the epoch; route/location/progress updates alone are not new ownership.

Ongoing gate: exact immutable proxy/epoch/consumed tuple + installed/armed, COMMITTED start + presentation ACTIVE + fresh H/claim/V/L/guidance. C.classifyDelivery must be EXACT_CURRENT_INTERVAL as an additional current-interval check, never sole effect permission. A single bounded delivery token serializes ordinary callback effect chains. Nested/simultaneous ordinary callbacks are rejected without a queue (voice false); repeated sequential route/location/progress events remain legitimate, not deduplicated by payload equality. Release delivery token in finally. Every SDK getter/view/TTS/focus/recognizer call is external; revalidate before the next effect and after a permission-producing call. No waiting or external callback under epoch/C lock.

Ended has a **terminal one-shot claim that closes presentation before effects**. An exact eligible consumed-epoch end sets presentationEnded and revokes all ordinary/start-forwarding tokens immediately, so reentrant route/location/voice cannot resurrect it. For a previously active epoch, the terminal token alone permits exact original O.onGuidanceEnded, C.observe(GUIDANCE_ENDED), separately guarded original-view forwarding and original UI reset once. Its guards ignore the ordinary ACTIVE requirement that it intentionally closed, but still require exact H/claim/V/L and terminal-token identity. Duplicate ended is inert. If loss occurs mid-chain, stop remaining host effects; do not undo ended. An exact end arriving before successful first start may conservatively latch presentation ended and prevent later start, with **no active observation/view/UI reset**; it cannot invent START_OBSERVED. During first association, this terminal latch blocks later forwarding even if exact association history commits.

Keep proxy slots installed but inert after ended; no immediate detach is required for presentation shutdown. Exact-own detachment may occur on host loss/reinit/explicit retirement, without treating it as reuse or drain. After any ended latch, **all 17 families reject for new app presentation**, including started; terminal token permits only its own in-flight closure. C may still diagnose same interval after end; epoch overrides presentation eligibility.

Host loss, view replacement, claim retirement or lineage invalidation permanently disables this epoch before further app effects and cancels current delivery grants. No fallback to B, no rearm and no FREE after ENTER. A callback that merely obtained a snapshot before loss must revalidate at actual effect; main serialization plus rechecks after external seams supplies ordering. No “check on worker, use later on main” permission. Revocation may arrive during an effect already executing; it cannot undo that external call, only prevent subsequent effects. Vendor internal activity is not controlled by these checks.

## 6. Required 17-family effect and ingress matrix

Effect classes: **A** observation/local ownership or UI mutation; **B** exact-view forwarding; **C** audio/voice permission; **D** diagnostic/log only. UI text is A because a stale callback can overwrite another local state. “Recheck” means after observation and every external seam before the next effect; pure sanitized logs can follow rejection without SDK getters. Unless specified otherwise, stale/foreign/off-lane result is no effects, no observation mutation, no forwarding. All post-ended entries reject. S = special first-start, G = ongoing gate, E = terminal-ended claim. Matrix includes current effects and selected future restrictions; it does not claim current code enforces them.

| Callback (M anchor) | Current effects / bridge | Path; needs prior START? | Observation | View | UI/local state | Audio/TTS | Boolean | Stale/foreign | Recheck | Post-ended | Duplicate policy |
|---|---|---|---|---|---|---|---|---|---|---|---|
| guidanceGuideStarted 3291 | A/B/D; guidanceStartedEvent | S; NO | Read SDK + destructive association | Currently even false; future only commit | Current status; future active/mode only accepted | None direct | Unit | Zero; no association | After read, association, view | Reject | Claim once; in-progress/committed/rejected repeats inert |
| guidanceCheckingRouteChange 3303 | A/B/D; routeEvent | G; YES | onRouteEvent ROUTE_CHECK_BEGIN | Yes | status checking | None direct | Unit | Zero | Observation→view→status | Reject | Sequential events allowed; nested busy reject |
| guidanceRouteUnchanged 3311 | A/B/D; routeEvent | G; YES | ROUTE_CHECK_UNCHANGED | Yes | status existing route | None direct | Unit | Zero | Same | Reject | Same |
| guidanceRouteUnchangedWithError 3319 | A/B/D; routeEvent | G; YES | ROUTE_CHECK_ERROR | Yes | status error.code; log code/msg | View may have vendor effects | Unit | Zero; no error getter before gate | Copy error text guarded; recheck after view | Reject | Same; error is not drain |
| guidanceOutOfRoute 3327 | A/B/D; routeEvent | G; YES | OUT_OF_ROUTE | Yes | status reroute pending | None direct | Unit | Zero | Observation→view→status | Reject | Sequential allowed |
| guidanceRouteChanged 3335 | A/B/D; routeEvent | G; YES | ROUTE_CHANGED | Yes, current code forwards guidance only | status changed; reason log | None direct | Unit | Zero | Same | Reject | Sequential allowed; no payload equality authority |
| guidanceDidUpdateIndoorRoute 3350 | A/B; routeEvent | G; YES | INDOOR_ROUTE_UPDATED | Yes, guidance/route | None direct | None direct | Unit | Zero | Observation→view | Reject | Sequential allowed |
| guidanceGuideEnded 3359 | A/B; guidanceEndedEvent | E; active effects YES; pre-start latch only | End/invalidate exact owner once | Terminal grant only | reset active=false, destination=null, guideButton/status/updateInteractionState | No direct TTS action in callback | Unit | Zero | End mutation→view→reset; terminal grant | Duplicate reject | Terminal claim once |
| guidanceDidUpdateRoutes 3366 | A/B; routeEvent | G; YES | ROUTES_UPDATED | Yes | None direct | None direct | Unit | Zero | Observation→view | Reject | Sequential allowed |
| guidanceDidUpdateLocation 3376 | A/B; locationEvent | G; YES | copy ticket begin/complete/end | Current forwards on copy failure; future only successful copy completion | None direct | None direct | Unit | Zero | Copy→completion→view | Reject | Sequential accepted tickets only |
| guidanceDidUpdateRouteGuide 3385 | A/B; progressEvent | G; YES | onProgress | Yes | None direct | None direct | Unit | Zero | Observation→view | Reject | Sequential allowed |
| guidanceDidUpdateSafetyGuide 3394 | B; direct | G; YES | None | Yes | None direct | View may act | Unit | Zero | Before view | Reject | Sequential allowed |
| guidanceDidUpdateAroundSafeties 3401 | B; direct | G; YES | None | Yes | None direct | View may act | Unit | Zero | Before view | Reject | Sequential allowed |
| shouldPlayVoiceGuide 3408 | B/C; direct, fallback true | G; YES | None | Exact current view only | None direct | Playback permission | Future host answer AND final freshness; otherwise false | FALSE | Before call and before returning true | Reject/false | One call permission, never cached |
| willPlayVoiceGuide 3415 | A/B/C/D; direct | G; YES | None | Last current effect | navigationVoiceActive=true; utterance=null; voiceCancelled=true; voiceButton disabled; voice/status text | isSpeaking, TTS stop, focus abandon, recognizer cancel | Unit | Zero | Before each external seam and following state write | Reject | Serialized; no inferred per-utterance once |
| didFinishPlayVoiceGuide 3439 | A/B/C; direct | G; YES | None | First current effect | Current clears both flags, enables button/status | No direct TTS call; changes voice eligibility | Unit | Zero | After view before any reset; local reducer conditions below | Reject | Unmatched/reordered finish cannot clear newer local state |
| didUpdateCitsGuide 3452 | B; direct | G; YES | None | Yes | None direct | None direct | Unit | Zero | Before view | Reject | Sequential allowed |

Current ended reset M2986–2992 sets guidanceActive=false, destination=null, guideButton/status text and calls updateInteractionState. None of the 17 directly starts TTS; willPlay stops ASRA TTS and abandons focus. No callback directly writes locationView in the shown block; indirect exact-view behavior remains external. Route/error log SDK reads must not be smuggled ahead of the gate as “diagnostics.”

The indirect UI inventory is also ownership-sensitive: updateInteractionState M1249–1257 changes enabled state for guide/search/waypoint/route-option/voice buttons and searchInput. abandonAsraTtsAudioFocus M2888–2893 calls audioManager.abandonAudioFocusRequest and then clears asraTtsFocusRequest. A future guarded chain must not call that helper wholesale and assume the final clear is safe: after the external focus call, revalidate epoch/host and the exact captured focus request/local revision before clearing, so a reentrant replacement request is not erased. Apply the same rule inside composite UI/audio helpers wherever another external call can precede a later write.

Location selected rule: after gate, beginLocationCopyEvent under exact owner boundary; copy outside locks; recheck; complete exact ticket and require true; recheck before forward; finally balance endLocationCopyEvent. Throw, READ_ERROR affecting required origin, invalid/stale ticket or completion false means **no forward**. The unchanged bridge swallows copy exceptions and ignores the completion Boolean, so cannot be used wholesale for this rule. Future narrow helper exposes the result. Existing O methods suffice; no rewrite of O state semantics is needed.

Route/progress/end orchestration likewise separates deterministic observation mutation from external forwarding and rechecks between them. A new guarded orchestration layer may call existing O methods; do not hold H monitor while running old bridge forward lambdas. Existing bridge functions remain current raw-app behavior until a later authorized integration.

## 7. Voice containment and ordering limit

| Epoch/delivery state | shouldPlayVoiceGuide | willPlayVoiceGuide | didFinishPlayVoiceGuide |
|---|---|---|---|
| EXACT_ACTIVE, same original current endpoint | Call exact view outside locks; return its answer only if still eligible, otherwise false | Guard entire chain; after every TTS/focus/recognizer seam stop if invalid | Guard before view and again afterwards; conditional local reducer only |
| NO_START | false | No effects | No effects |
| HOST_LOST / view unavailable | false | No effects | No effects |
| CLAIM_RETIRED | false | No effects | No effects |
| LINEAGE_INVALID | false | No effects | No effects |
| ENDED | false | No effects | No effects |
| FOREIGN_EPOCH / busy / off-lane / revoked | false | No effects | No effects |

The returned Boolean authorizes only that callback's view answer; it is not persistent playback or future will/finish permission. Every will/finish validates independently. Reentrant invalidation during shouldPlay overrides a previously true host result with false. If the view throws, return false and stop that effect chain; do not let a diagnostic path trigger audio.

No immutable vendor voice-invocation ID is established here. **Epoch containment is not an utterance completion correlation proof.** In particular, do not copy M3444–3449's unconditional local reset into the new path: a finish cannot release a newer ASRA voice/UI transition merely because the epoch matches. The endpoint must capture its local voice/UI revision before the external view call and refuse post-call writes if that revision changed. Finish-before-will and overlapping/reordered starts do not grant local reset. Where exact current local voice ownership is not independently provable, select **no local flag/button re-enable from that finish**, rather than inventing identity from a mutable voice payload; diagnostic/eligible view forwarding may still occur. A future independently owned host action may reset its own state. This bounded conservative policy can reduce liveness and does not prove per-utterance audio UX. It is not another blocker to the selected SDK-free epoch-containment core, which neither manages TTS nor certifies voice completion.

## 8. Six-slot installation and cleanup receipts

Slot order is the current source order: **1 state, 2 location, 3 route, 4 safety, 5 voice, 6 CITS** (M3227–3232). All six use the one exact proxy and guidance identity. Installer/detacher runs on the same serialized app lane; all app writers must participate. No arbitrary SDK call, queue or user callback between a slot's compare and set. Pinned simple getters/setters supply the inherited local field evidence; this is not a vendor-wide transactional guarantee.

Before first write, check all six slots are null under the clean mediated premise. A foreign nonnull slot is a baseline invariant violation: do not overwrite it, do not arm, and withhold FREE pending fail-closed accounting. Record a six-bit **attempted mask before each setter**, plus returned/verified-own mask and detached-confirmed mask. A completed-write mask alone is insufficient: a throwing setter might have written. Masks are fixed-size metadata; reads/writes happen outside epoch lock and exact receipt publication inside it.

After six successful writes, all six getters must be === the exact proxy, with unchanged epoch/host/claim/V/L and ingress disabled. Only then publish the one install-complete receipt. Setter return alone is insufficient. q/judgeOverSpeedAlert does not invalidate this narrowly named six-slot receipt; it prevents calling it complete SDK attachment/detach proof.

On any pre-entry failure: revoke ingress/arm and all producer tokens first; disarm the exact PREPARED ownership attempt (if ENTER already won, no no-entry cleanup/FREE); then inspect **all six slots**, including a throwing setter's slot. For each exact-own slot, compare → set null → read back null. Null is already detached. An untouched null slot is never-installed evidence. Any foreign Activity/proxy/B value is not cleared; mark invariant violation/cleanup failure and withhold FREE even if our old proxy is no longer there. Getter failure, null-clear setter failure or unverifiable readback is cleanup unknown/failed; no success retry that erases recorded failure. If an installation setter threw but no cleanup operation failed, readback can resolve its write ambiguity by exact-own detach or verified null; this does not convert the setter throw into SDK drain evidence.

Completion receipt requires revoked epoch, entry permanently impossible/no ENTER, every one of six slots verified null after exact-own cleanup or verified never-installed, no foreign overwrite, exact original launch cleanup completed through H claim/lifecycle receipt, and all app preparation producers retired. Then, and only then, caller may report C.cleanupSucceeded. This receipt does not settle other root obligations. Missing/failed evidence keeps FREE withheld; a later getter appearing null does not erase sticky cleanup failure. Post-entry detach only removes app slot references and never permits FREE.

| Successful setter prefix | Verified prefix mask (slot1 is low bit) | Potential additional attempted slot | Ingress/callback behavior | Compare-detach | Required evidence / FREE | Foreign replacement |
|---|---|---|---|---|---|---|
| 0 | 000000 | 1 if it threw | DISABLED, then REVOKED; zero effects | All6 read; clear exact own including ambiguous1 | All6 null + no-entry/host cleanup; conditional | Never clear; fail/withhold |
| 1 | 000001 | 2 if it threw | Same | Prefix1 + ambiguous2; verify all6 | Same | Same |
| 2 | 000011 | 3 if it threw | Same | Prefix1–2 + ambiguous3; verify all6 | Same | Same |
| 3 | 000111 | 4 if it threw | Same | Prefix1–3 + ambiguous4; verify all6 | Same | Same |
| 4 | 001111 | 5 if it threw | Same | Prefix1–4 + ambiguous5; verify all6 | Same | Same |
| 5 | 011111 | 6 if it threw | Same | Prefix1–5 + ambiguous6; verify all6 | Same | Same |
| 6 | 111111 | None, or final validation failed | INSTALLED_DISABLED until armed; revoke for cleanup | All6 exact-own compare-clear | Same; ENTER success changes answer to NO FREE | Same |

Callbacks during detach see revoked before any slot operation and do nothing. Captured proxy callbacks after completed pre-entry cleanup remain inert. A callback doing current-slot lookup after cleanup sees null; if a later clean no-entry successor installed a new proxy, **the slot lookup itself is not origin proof**. Under the supported clean premise the old preparation never entered and emitted no guidance work; there is no old guidance producer to miscredit. If an unexpected pre-entry started/ongoing event reveals such a producer, reject it and mark baseline/cleanup uncertain rather than restoring FREE. After the first ENTER no successor epoch is allowed, so captured and current-slot delivery can only reach the same sole interval or revoked/null slots. This narrows D161's cross-owner problem without proving reusable V1 handover.

## 9. Required state matrix

“Accepted” means effect-admitted, not that a raw function was called. Pre-entry rejected callback alone is not a cleanup receipt. F = FREE after complete proved no-entry retirement only. No row grants B readiness/permit; B reservation always needs D166's independent composite gate.

| State | Callback accepted? | First association? | Ongoing? | View/UI/audio? | Voice permission | Detach? | F possible? | Consumed? | B/new owner? |
|---|---|---|---|---|---|---|---|---|---|
| PREPARED before install | No | No | No | No | false | No slots yet | Conditional cleanup | No | Not while P |
| INSTALLING | No | No | No | No | false | Revoke first | Conditional, uncertainty blocks | No | No |
| INSTALLED_DISABLED | No | No | No | No | false | Revoke first | Conditional | No | No |
| ARMED_PRE_ENTRY | No unless exact consumed later becomes true | No before ENTER | No | No | false | Revoke/disarm first | Only if ENTER never won | No | No |
| ENTERING/CONSUMED before START | Special first only; exact end can latch shutdown | Once | No | No until commit | false | Revoke exact-own | NO | Yes | NO |
| FIRST_START_IN_PROGRESS | No duplicate; terminal loss/end may veto | Existing exact claim only | No | No | false | Revoke; no reset | NO | Yes | NO |
| START_OBSERVED_ACTIVE | Exact gated families | No repeats | Yes | Fresh exact owner only | Current host answer + final check | Revoke first | NO | Yes | NO |
| ENDED_PRESENTATION | Terminal claimant's remaining closure only | No | No | Terminal view/reset once if fresh | false | Optional exact-own | NO | Yes | NO |
| HOST_LOST / view lost / claim retired | No | No new; in-flight true receipt may record history | No | No | false | Exact-own only | Only if pre-entry with complete cleanup | Depends on ENTER | No handover after entry |
| LINEAGE_INVALID | No | Same history limit | No | No | false | No blind new-lineage cleanup | Pre-entry only if proved | Depends | No after entry |
| REVOKED_PRE_ENTRY | No | No | No | No | false | Yes exact-own | Conditional | No | Only after exact cleanup and new admission |
| CLEANUP_UNKNOWN | No | No | No | No | false | Best-effort exact-own does not erase failure | NO | May be no entry | NO |

## 10. Started and reentrancy schedule matrices

| Schedule | Mutation / forwarding / history result |
|---|---|
| A callback before proxy install | No valid epoch/installation gate; no association, history or effects |
| B during partial install | Disabled; zero effects; unexpected real guidance producer invalidates clean premise |
| C installed-disabled before ENTER | No admission; arm alone also fails exact-consumed predicate |
| D synchronous started inside vendor call | Arm already exists; consumed exact; first claim/read/association/commit may succeed before return |
| E started before normal return | Same; normal-return diagnostic later adds no authority |
| F started then vendor throw | Start history and ambiguous throw coexist; no root settlement, no FREE, no reuse |
| G duplicate while association in progress | Reject before SDK reads/O mutation; no wait/second claim |
| H association false or required read error | Permanent first-start REJECTED, no C START history, no view/started UI; consumed/live uncertainty |
| I association true then host loss before forward | Exact history may commit; no view/UI/audio; loss remains absorbing |
| J late started after host loss | No new read/association/history; already successful in-flight receipt is separate |
| K late started after lineage invalid | Same, no new-lineage retarget |
| L started after ended latch | Reject before association/forward; no presentation resurrection |
| M captured proxy after pre-entry cleanup | Revoked epoch; zero effects, no START history |
| N current-slot lookup after pre-entry cleanup | Null: no proxy. Successor proxy cannot infer provenance from lookup; no-old-producer premise required, otherwise block |
| O association true then observe refuses | Fail closed, retain exact authorized observation mutation, no forwarding/retry; core invariant failure diagnosis |

| Duplicate/reentrant schedule | Discipline |
|---|---|
| Two simultaneous started | Epoch lock gives one IN_PROGRESS token; loser inert; product host effects still main-only |
| Getter/association reenters started | Claim already IN_PROGRESS, so no second SDK read or destructive association |
| Duplicate started after committed/rejected | Never rerun association; diagnostic only |
| Ended twice | First terminal token closes presentation; second performs no reset |
| Route callback during ended processing | Terminal latch already set; no observation/view/UI |
| Ended during first/ordinary external effect | Latch cancels remaining ordinary effects; true prior association may retain history; terminal effects require fresh original host |
| Reentrant ordinary callback while ordinary token busy | Drop/no-op (voice false), no queue/wait or new effect token |
| Voice finish before will / overlapping will / reordered finish | No manufactured local completion; no unmatched/newer-local-state reset; epoch gate is not utterance provenance |
| Callback during detach | Revoked first; zero effects regardless of which slots still contain proxy |
| Getter/view reenters host loss or reinit | Recheck after seam; stop next effect; never revive claim or move to B |

## 11. Implementation boundary and future fake evidence

SDK-free decision core **feasible YES**. Proposed later file: LegacyGuidanceDelegateEpoch.kt, with private exact tokens, bounded masks, arm/revoke, first-start and terminal claims, delivery cancellation and receipts. It does not implement Kakao interfaces, read slots/SDK data, execute observation/UI/audio closures, hold an endpoint graph, invoke adapter/coordinator or automatically call cleanupSucceeded. The actual six-interface proxy, weak host endpoint, association/location orchestration helpers and MainActivity wiring remain later.

The next bounded implementation also needs only the fully specified read-only exact-consumed predicate on C; no change to prepare/seal/enter/observe/cleanup transitions, clean-production construction, classifyDelivery semantics or no-reuse policy. Tests must prove the new predicate cannot mistake a foreign/noncurrent/unsealed/PREPARED/retired token or equal-looking marker for exact consumed. Query success is a stable identity/phase fact, not current-host permission. No new ownership phase or second entry ledger.

The epoch core can accept exact outcome/receipt inputs from a trusted future wrapper. These are testable app protocol facts, not self-authenticating proof that SDK slots were read, a host was alive or observation associated. Implement opaque own claims/receipt linkage and terminal state checks; document which external evidence the wrapper must furnish. The dormant production realm still denies entry. No product test-clean factory or direct Attempt-state write is permitted.

Required future deterministic fake coverage (case groups, **not a predicted @Test count**):

| Group | Minimum cases / adversarial evidence |
|---|---|
| Identity/state | Fresh reserved; foreign process/epoch/attempt/tuple; equals-looking markers; cannot retarget to B; exact-consumed predicate before/after entry, after losses, after retired token |
| Installation | Start disabled; each successful prefix0..6; attempted-but-throwing slot; incomplete/foreign receipt; all6 identity verification; arm once/duplicate arm; callbacks while disabled/armed before consumed reject |
| Cleanup | Revoke first; exact-own compare-clear metadata; already-null; foreign slot never overwritten and F withheld; getter failure, clear-setter failure, failed readback, missing receipt; no-entry success vs absorbing cleanup failure; post-entry receipt never frees |
| First start | Claim before history; concurrent one winner; actual reentrant attempt while IN_PROGRESS; required-read error; association false permanently closes retry; association true then C observe success; observe failure defensive branch; missing commit stays blocked |
| Loss during association | Host loss, view replacement, lineage invalidation, claim retirement before mutation vs after association true; history allowed only for completed true receipt; no forwarding permission after loss |
| Return/throw | Synchronous fake started before submit return; commit then ambiguous throw; normal return without callback; neither frees nor settles root |
| Ongoing/end | Pre-start rejection; exact active accepted; per-effect token duplicate/busy; host/claim/L loss; ended once, duplicate ended inert, terminal latch before external effect; end-before-start and end-during-first; route/START/location after end rejected |
| Voice | Exact view answer with final recheck; stale/no-start/lost/ended/foreign/busy/off-lane false; will/finish rejected effect count0; reentrant invalidation stops later actions; finish cannot reset changed local revision; no per-utterance provenance claim |
| Residual delivery | Callback during detach; captured retired proxy; current-slot lookup sole-interval case vs violated clean premise; no successor after consumed |
| Structural | Constant-size fields/no retained registry; transitive absence of raw host/view/SDK/observation/closures (reflection alone insufficient); no external code under epoch lock; no root/TerminalTail/readiness/B calls; q/view capture explicitly excluded |

Future fake harness must model external callbacks outside core locks and demonstrate reentrant claims without deadlock, rather than naming a sequential duplicate test “reentrant.” Slot fakes may track identity/read/clear effects in the harness; real slot access is outside the SDK-free core. No test from this matrix has been added or run by D167. Historical test counts remain unchanged.

## 12. Decision table

| Required decision | Result |
|---|---|
| Concrete callback design blocker remains? | NO; A bounded contract defined |
| 17 families confirmed? | YES |
| Current started forwards without successful acceptance? | YES, O2479 even when bound=false |
| Special first-start / existing classifier alone? | Required YES / sufficient NO |
| Clean one-ever conditional attribution? | YES to sole interval, not physical invocation/drain |
| Immutable epoch / one proxy for six? | YES / YES |
| Strong Activity/view retention / B retarget? | NO / NO |
| Install ingress disabled / partial callback accepted? | YES / NO |
| Six-slot receipt / exact-own compare-detach? | Defined YES / required YES |
| Partial cleanup failure allows FREE? | NO |
| False association START history? | NO; no retry |
| True association START history? | YES after exact C.observe succeeds; loss can block presentation independently |
| Destructive duplicate association? | NO |
| Started before vendor return supported? | YES |
| Started then throw frees reuse? | NO |
| Ongoing requires START? | YES; terminal pre-start latch is rejection policy, not ongoing acceptance |
| Ended frees reuse / blocks later presentation? | NO / YES |
| Host/lineage/claim loss blocks effects? | YES / YES / YES |
| Stale should=false; will/finish effects0? | YES / YES |
| Observation/view/UI/audio before ingress allowed? | NO |
| Recheck after observation / view external seam? | YES / YES before next host effect or positive permission |
| Current bridge reusable unchanged as complete protocol? | NO |
| Observation helper / O state-machine split? | Narrow orchestration helpers YES / state-machine split NO |
| Ownership API addition? | Read-only exact consumed-attempt/tuple query only; existing transitions unchanged |
| SDK-free epoch core / later actual SDK proxy? | Feasible YES / required YES |
| judgeOverSpeedAlert solved / Android recreation proven? | NO / NO |
| Root settlement / TerminalTail / B permit/readiness authority? | NO / NO / NO |
| Current product proxy/ownership enforcement? | NO |
| Strict policy acceptable final V1? | NO |

## 13. Exactly one successor and preserved status

**NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT SDK-FREE GUIDANCE DELEGATE-EPOCH / CALLBACK-INGRESS CORE IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Smallest scope: implement the specified epoch/token/mask/receipt decisions and the narrow read-only exact-consumed query in existing ownership core, with deterministic fake coverage above. No actual Kakao proxy, host endpoint, observation helper/wiring, clean issuer, SDK imports, MainActivity/KNApplication/host/adapter/coordinator/observation/B changes, readiness/permit or runtime execution. This is the one implementation prerequisite selected; it does not start automatically in D167. No smaller unresolved design fact prevents it. Production integration still needs later reviewed wiring and structural proof of every start/setter/callback path.

Minimum enablement gates remain zero raw app start bypass, zero direct Activity delegate assignments, zero product isolatedCleanTestRealm calls, zero external Attempt writes, canonical realm/host/lineage/root provenance, and no epoch retarget/strong host capture. D166's composite exclusion remains conditional on producer retirement and canonical guidance FREE. Epoch receipt grants no B authority. Escaped ORDINARY_GUIDANCE_EFFECT remains live/uncertain even after START_OBSERVED/end; proxy never manufactures SUCCESS or TerminalTail.

The proxy contains **app delegate effects only**. D161's judgeOverSpeedAlert q retains old view; vendor start/retry/dialog descendants can still act on captured SDK/view objects. Six-slot nulling does not prove their inertness, full detach, drain, leak freedom or crash-free recreation. Strict policy prevents a second independently admitted escape and is useful as a Phase-5 evidence envelope; repeated destination/recreation requirements in MASTER still preclude final V1 acceptance.

Historical implementation/test head **dfe03aca536788bbfb5294d0c38c9bdc6161f530**; run **36156053531**, job **108140749531**. Model **479/479 PASS, 0 FAIL**; Android full unit **PASS**; Debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** D167 reruns nothing. D164 focused42; relevant506; Android @Test551; unrelated Fuel45. D165 evidence qualifications preserved; no new executed coverage or predicted test count.

Fresh main-source inventory: product guidance ownership/host/adapter/coordinator callers0, product delegate-epoch proxy0; MainActivity/KNApplication integration refs0; readiness issuer0; B permit issuer0. Six direct Activity delegate setters, no other/null setter; guidance INIT1/NEW1/direct startWithTrip0/startWithoutTrip0; factory legacy3+dormant B1=4. App-wide once **OPEN / NOT ENFORCED**; SDK idle **NOT PROVEN**; real-call authorization **NO**; G6-ACTIVE **OPEN**; G6-EXEC **OPEN**. planning_dispatch=false; Fuel OFF; version0.5.21/code50; MASTER/PHASE v1.5 unchanged.

Documentation only: this new audit plus current prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. ASRA_DECISIONS unchanged: D163's accepted no-reuse policy is refined, not replaced by a new product policy. Commit SHA and fresh remote-main verification are reported in closeout, avoiding a self-referential commit hash. STOP after documentation commit and verification.
