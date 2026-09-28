# D241 — Armed onward endpoint / exact C.enter + vendor entry / first-start prerequisite design audit

Date: 2026-09-28. Model/reasoning requested: GPT-6 Astra / Medium.
Scope: design/evidence audit and documentation only. Source0, test0, Gradle0, test/build execution0, CI rerun0, vendor execution0.

## 1. Decision

**Verdict B for direct C.enter/vendor-entry implementation. Direct blocker YES; smaller prerequisite YES. This is NOT a D239 defect. D240 Verdict A and R1–R5 CLOSED bounded remain intact.**

The exact armed interval is discoverable, but existing APIs cannot produce a complete authenticated vendor-call recipe after handoff. Original route options still exist inside O's private pending manifest; they are not irretrievably lost. There is no exact-pending options snapshot accessor. HI's private capsule has exact raw A/O/W/trip/guidance/port but no route options; old custody inputs were cleared. Neither a current UI option nor a new guidance lookup may fill this gap.

Pinned binary inspection materially narrows the prerequisite: KNRoutePriority is a final enum with no toString override, and valueOf delegates to Enum.valueOf. **Exact canonical enum names can be reversed on this pin; preserving an additional original typed enum is not inherently required.** Arbitrary existing String values are not automatically canonical. No aliases, default, case folding or toString/valueOf assumption across other versions is allowed.

Select ONE smallest implementable prerequisite: a dormant, read-only, exact-pending requested-options snapshot in the existing SDK-free O core, with deterministic tests. Its semantic contract is frozen in section 12. It does not implement typed SDK conversion, HI pre-entry freshness, proxy recovery, C.enter or vendor entry. These are later review dependencies, not additional NEXT tasks.

Other direct-entry gaps remain: no armed/PREPARED freshness phase after accepted scope closes; no supported later exact proxy/SlotPort recovery boundary; incomplete post-handoff cleanup implementation; NEW's internal deferred route callback uses mutable view-owned state. No direct-entry implementation is authorized by this audit.

## 2. Authority, reads and evidence labels

- Expected/start main, verified: `05ff9816f95183c5e70cd77e33fb3497bbc01d6c`.
- D239 final source/test implementation: `db708bf3ad05de54d30a89b1b537b6777ae6ad46`.
- D240 source/test/CI audit: `05ff9816f95183c5e70cd77e33fb3497bbc01d6c`.
- Read current authoritative prefix, D240 audit, D239 provenance, D238 success/retention sections; targeted MainActivity, HI, C, full FirstStartAssociation, O pending/start/options storage; exact slot/proxy/epoch and H cleanup dependencies; existing typed-view test patterns and Gradle pin. No whole-history reread. No AGENTS.md found in recursive tree.
- SOURCE-PROVEN: current source or pinned classfile structure/control flow. DESIGN: required future behavior, not implemented. OPEN EXECUTED: no new execution in D241.
- Existing D239 CI evidence remains inherited from D240: exact final run36387296412/job108815264480 attempt1, model479/479 and Android unit/Kotlin/debug PASS; artifact quota FAIL and overall workflow FAILURE. D241 neither re-ran nor relabeled it.

Repository source anchors below use MainActivity.kt (M) and the adjacent action package; O is ActiveGuidanceObservationState in ActiveGuidanceSnapshot.kt, HI is LegacyGuidanceHostIngress, C is LegacyGuidanceOwnership, E is LegacyGuidanceDelegateEpoch, F is LegacyGuidanceFirstStartAssociation, H is LegacyHostGeneration.

## 3. Discoverability and private raw custody

| Item | Existing evidence / decision |
| --- | --- |
| Candidate discovery | M1490–1517: exact A.originalPairSlot and A.endpointPublicationSlot plus endpoint.weakIngress.binding/proxyKey identify a candidate interval. Pair contains key/root/claim/mode/weak W/weak trip/publicationUsed. No new registry/map/onward token needed. |
| Not authority | Pair/marker identities are not raw authentication, currentness, entry permission or a vendor recipe. Require same endpoint, pair, binding and every exact relation before use; never select a replacement current interval after failure. |
| Raw access | HI66–67 private RawCapsule owns exact host, owner, view, trip, guidance, port. Capsule itself is private AtomicReference. MainActivity has no supported raw getter; reflection in tests confers no product access. |
| Guidance | INIT must borrow existing capsule.guidance. No KNSDK.sharedGuidance, AcceptedGuidanceAccess.read or current guidance reacquisition. One-read contract preserved. No guidance on pair or global provider. |
| View/trip | Vendor args must borrow capsule.view/trip. A.naviView and pair weak refs are identity checks only, never substitute sources. |
| Scope | D239 closes active/composing and removes acceptedProducerSlot. Future entry must not revive or require AcceptedLaunchScope or retired custody. |
| Missing phase | HI163 has INSTALL/ARM/FIRST/DELIVERY/TERMINAL. INSTALL rejects installed/armed; ARM rejects already armed and requires producerCurrent; FIRST requires consumed C and Start.IN_PROGRESS. No existing phase fits installed+armed, UNCLAIMED, PREPARED with closed scope. |
| Preferred boundary | HI should own the entire synchronous raw-dependent attempt, keeping capsule private. A narrowly typed trusted OriginalAPort operation can execute fixed raw args + frozen recipe. This fits existing HI.started custody. No API name or implementation is introduced here. |
| Alternatives rejected | MainActivity exporting raw via endpoint getters, storing guidance on pair, global resolver, or reconstructing original from current UI fields. A new arbitrary raw callback/export would enlarge authority unnecessarily. |
| Port distinction | Existing OriginalAPort matchesLocal/parent/readStart/effects are reusable facts, not an entry operation. Existing checkpoint/viewCall performs fresh gates and pair weak-view lookup; it must NOT simply be reused between enter=true and vendor call. Resolve/cast/validate all args before enter; dispatch afterward only from fixed locals. |

## 4. Exact recipe: preserved data, inaccessible API, reversible type

M324–346 CustodyLaunchInputs owns copied goal/stops/ActiveGuidanceRequestedRouteOptions. M598 passes inputs.options into original O.beginLaunch under exact H begin; M1306 raw consume clears inputs along with other custody references.

O556–561 private LaunchBinding retains generation, manifest, exact trip reference and eventual startConfiguration. O1677–1706 beginLaunch copies requestedRouteOptions into pendingLaunch.manifest. O1710 bindPendingTrip retains that manifest while adding exact trip. O1720 isCurrentPendingLaunch exposes only the predicate (PENDING + generation equality + trip reference identity). There is no pending requested-options read method. Existing envelope/freezeLive options come from boundGuidance after start; they do not supply pre-entry pending options. readStart is a post-callback observation read, not a dispatch recipe.

| Recipe component | Existing exact source | Availability now |
| --- | --- | --- |
| Mode | Exact pair.mode, binding.identity.mode and binding.attempt.mode reconciled with HI evidence | Available identity; do not read mutable safeDrivingAfterCancel |
| INIT guidance | HI private capsule.guidance | Retained internally; not exported |
| Both view/trip | HI private capsule.view/trip | Retained internally; not exported |
| Priority | O pending manifest requestedRouteOptions.routePriority String | Retained but inaccessible through exact-pending API |
| Avoid options | O pending manifest requestedRouteOptions.routeAvoidOptions Int | Structurally preserved, same inaccessible API gap |
| Configuration argument state | O copied routeConfigurationArgumentState enum, default SDK_NULL | Must be copied exactly, not silently discarded or interpreted as actual configured-trip proof |
| Complete callable recipe | Exact mode/raw tuple + validated priority + exact avoid | **NO existing supported route after handoff** |

The pinned used overloads take no additional KNRouteConfiguration parameter. Route configuration may already reside on trip from earlier construction; requested routeConfigurationArgumentState is evidence, not an extra fifth/fourth parameter. This audit does not authorize treating VALUE/READ_ERROR/UNSUPPORTED as SDK_NULL or inventing a missing configuration. The future recipe consumer must preserve and explicitly judge this evidence.

### Pinned SDK/type evidence

Build dependency: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`.
Retrieved the exact AAR from the configured public Maven repository and read classfile metadata/bytecode without executing vendor code or tests:

`https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar`

| Artifact | SHA-256 |
| --- | --- |
| AAR, 31,732,161 bytes | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f |
| KNRoutePriority.class | 13aafb45b0d6cdc38cdf1f24234861fd8ad0b9a1bcfb0fc10bd914a51460c1f0 |
| ui/view/KNNaviView.class | d0bbafd199743ccaa317af6fec80b1653d076ef98a377c7c93fab2b3fc72ce50 |
| n2/e.class (NEW route callback) | 3fb31f2b5a24327b51ab5416dd419c9ec7e6a89e755da408d9474ae68c44ea2a |

KNRoutePriority flags0x4011, superclass java/lang/Enum, six exact enum constants:
KNRoutePriority_Recommand, KNRoutePriority_Time, KNRoutePriority_Distance, KNRoutePriority_HighWay, KNRoutePriority_WideWay, KNRoutePriority_Preferred.
Declared methods are constructor, values, valueOf, class initializer and getValue; **no toString override**, final class/no constant subclass. Class initializer uses these exact names. valueOf(String) invokes java/lang/Enum.valueOf. Thus canonical names map deterministically to their exact pinned constants. Product M4491 uses selectedRoutePriority.toString; that producer yields these names on this pin. Some existing SDK-free tests use illustrative `RECOMMEND`; such strings must NOT silently map to Recommand.

Choose an exact-name allowlist/lookup with explicit failure in a later typed adapter, before C.enter. Preserve the String verbatim in the SDK-free snapshot; do not add Kakao types to O. Invalid/noncanonical inputs deny future dispatch. No UI fallback, trim, case normalization, numeric ordinal, default recommendation or cross-version promise. Typed preservation is an optional alternative, not a proven necessary new durable field.

Supporting primary references (binary above is authoritative for this pin):
- [Kakao Android UI reference index, version1.12.8-hotfix02](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/)
- [KNNaviView method reference](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNNaviView)
- [Android Enum contract](https://developer.android.com/reference/java/lang/Enum): inherited toString is the enum name; valueOf requires exact name.

## 5. Exact vendor operation and SDK-internal limits

Pinned classfile descriptors:

- INIT: `initWithGuidance(KNGuidance, KNTrip, KNRoutePriority, int): void`.
- NEW: `guideNewDestinations(KNTrip, KNRoutePriority, java.lang.Integer): void`.

The documented INIT trip may be null for safe-driving mode; this exact accepted-trip slice has a nonnull original trip. NEW's priority/avoid are nullable in the SDK API; our future exact recipe supplies explicit nonnull original values, never SDK defaults.

Freeze future expressions semantically:
- exact W.initWithGuidance(exact capsule G, exact capsule trip, fixed typed original priority, fixed original avoid);
- exact W.guideNewDestinations(exact capsule trip, fixed typed original priority, fixed original avoid).
Mode comes from reconciled original pair/Attempt/Identity/evidence, never current safeDrivingAfterCancel. All casts, enum decode, boxing/allocation, mode selection and argument preparation finish BEFORE enter. No lookup of TEST_AVOID_OPTIONS/currentRoutePriority/UI state at dispatch.

**Additional source-backed SDK limits:** INIT stores the supplied guidance/trip/options on the view, branches on current guidance state and only one branch calls G.startWithTrip. It is not an unconditional guarantee of a new START event. NEW stores priority/avoid then calls trip.routeWithPriority with an SDK callback (n2/e). That callback on success fetches W.getGuidance and W's then-current priority/avoid, then calls startWithTrip; its error branch handles the route error. Therefore NEW does not take G as an argument and is not equivalent to INIT timing or raw-guidance binding. Its normal return can precede the later route result.

A future NEW design must prove the view was initialized with the exact capsule G and that SDK-internal view guidance/option state is not retargeted until its internal continuation consumes it; or keep NEW denied until an adequate prerequisite is closed. Do not add a guidance getter as a replacement source, invoke an extra INIT to repair state, or substitute direct G.startWithTrip without a separately reviewed semantic change. Exact mode alone is insufficient proof of NEW's initialized-view premise.

KNDriveGuidance.startWithTrip itself constructs an operation and calls z/r0.a; that helper launches a coroutine named reqOperationWithGuidanceActor. These bytes show internal dispatch, not a documented timing guarantee. No promise that callbacks are synchronous, occur exactly once, always occur for both modes, or refer to exact G in all legacy view states. If exact G's STATE delegate receives guidanceGuideStarted, the installed proxy uses the same HI.started path independent of mode. A synchronous callback remains a necessary adversarial wrapper test, even though actual scheduling may defer it.

Existing legacy product M4460–4620 re-fetches sharedGuidance, assigns six delegates to MainActivity, sets UI/guidanceActive before vendor call, branches on safeDrivingAfterCancel, and calls failPendingLaunch on failure. It is signature/behavior evidence only, not a reusable trusted entry owner. No UI flag is dormant authority.

## 6. Future pre-entry boundary requirements (not implemented)

The original lane must locate a single exact candidate and borrow the same HI private capsule into invocation locals. Resolve complete recipe and exact installed proxy/slot evidence before any irreversible step. Reject an inherited O monitor and keep all SDK/parent/port effects outside owner/C/E/H/O locks. H→O may contain only deterministic exact observation operations.

Freshness must bracket every raw seam and finish with exact-original checks after the last SDK/parent/recipe/proxy read:
- exact endpoint and pair publication; pair key/root/claim/mode/weak W/trip/publicationUsed; reconciled binding/Attempt/Identity/proxyKey/evidence;
- original A/O/W/trip and captured G identity; no current replacement; endpoint capsule remains same and undetached;
- E installed+armed, !revoked, !cleanupFailed, lossMask0, Start.UNCLAIMED, Presentation.NOT_STARTED;
- exact C PREPARED/sealed/undisarmed/clean/unconsumed with no loss diagnostics; C.enter is the final exact sealed-tuple check;
- H CURRENT with exact claim/root/A/O; exact O pending generation/trip; L current, V current; exact parent;
- six delegate ownership evidence re-established for the deliberate later attempt, with no assumption that arm-time reads are a durable lease.

No accepted scope exists. New phase must use ongoing exact A/pair/endpoint facts, not producerCurrent. No H.bind before entry: bind belongs to F after start observation. H/L/V/parent can change while parked; arm-time evidence cannot authorize a later vendor call.

After all raw seams end: invoke exact C.enter. false => vendor0. true => immediate selected vendor expression outside C/owner locks using fixed local references only. No SDK getter/setter, parent, H/L/V, current resolver, route-option lookup, mode/UI read or raw-state logging in the app-owned gap. Identity-only local bookkeeping is permissible, but avoid new callbacks/allocations in this gap. Internal vendor work is not the app gap and carries its own documented limitations above.

C.enter is the irreversible once/no-reuse linearization: exact PREPARED attempt, undisarmed, sealed matching Identity → CONSUMED, reuseConsumed=true. It checks no A/O/W/trip/H/L/V/parent or recipe. No enteredPending state, no rollback to PREPARED, no reminting after success. A second/delayed/reentrant trigger gets enter=false or an earlier phase rejection; no Activity armed/entered boolean is needed. A duplicate that finds an already-consumed interval must not detach the legitimate running attempt.

## 7. Installed proxy identity and later cleanup gap

SOURCE-PROVEN: D239's actual Proxy is only local to the install stack plus six SDK delegate fields. HI/WeakIngress holds binding, proxyKey, detached flag and weak endpoint, not a backreference to installed Proxy. E receipt has no proxy identity. LegacyGuidanceSdkSlotPort stores G + proxy privately; read compares physical value===proxy, and clearOwn checks again before writing null.

| Recovery option | Audit decision |
| --- | --- |
| New Proxy(same WeakIngress) | **Rejected.** Different identity; old physical proxy reads FOREIGN. Same binding/key does not make a newly allocated proxy the installed object. |
| Existing supported endpoint/port API | **NO** raw-guidance/proxy recovery API today. Port.read returns an enum, not the actual object. Exact later SlotPort reconstruction is not possible through current supported interfaces. |
| Read physical properties inside a future trusted adapter | Feasible bounded design candidate: borrow exact capsule G internally, read all six, recover an already-existing Proxy, verify exact binding/proxyKey and same object across required slots, then create invocation-local SlotPort(G,recoveredProxy). No reinstall/rearm. Reads are external seams needing final freshness. This is conditional physical recoverability, not an implemented API. |
| Partial/foreign/failed slots | Do not infer identity from one arbitrary slot or overwrite foreign. Any existing authenticated candidate can at most support own-only cleanup; multiple candidate identities/failed reads mean unresolved. No guaranteed recovery after all refs disappear or HI capsule is lost. |
| Durable typed/weak proxy custody | Possible later alternative, but changes D239 retention contract and needs dedicated review. Not selected/implemented here. No durable SlotPort. |
| Detach ordering | Capture needed exact raw/cleanup locals BEFORE detach, because detach clears HI capsule and A publication. After an unexpected callback already dropped them, reconstructing everything may be impossible. Preserve denied debt instead of inventing cleanup success. |

Detachment/revocation itself does NOT require a recovered proxy: future entry can always deny an available exact endpoint. Thus absence of proxy custody does not inherently allow effects. It blocks a guarantee of complete physical reclamation for the later attempt. D240's inert-but-unreclaimed classification remains valid for D239, while deliberate entry cleanup still needs a separately reviewed owner/boundary.

## 8. Ownership after handoff; return/throw obligations

Required responsibility is **HI's future exact synchronous entry-attempt boundary**, using the trusted OriginalAPort and invocation-local raw/recipe/cleanup evidence. Old custody stays retired/ONWARD_NOT_OWNER permanently. A private lexical context is useful to retain the exact capsule/args/proxy while nested callbacks can clear publication; it is not a new global authority or durable entry token.

Before enter, exact owned failure must revoke/detach and disarm C. The new attempt owns conditional own pair drop, exact pending H/O cleanup through H.fail, and own-only slot sweep if it has authenticated proxy/G. Unknown/failed physical cleanup remains denied and unresolved (PREPARED cleanupFailed when reportable); never FREE/noEntry receipt by inference. If H is stale or O monitor inherited, no foreign/current fallback or unsafe reverse locking. Preserve unresolved debt; do not revive old owner's drain.

After enter, C remains CONSUMED/reuseConsumed regardless of return, throw, callback rejection or lifecycle loss. C.disarm/cleanupFailed are PREPARED-only and cannot be used as consumed rollback. Denial after entry uses E revoke/HI detach/currentness loss. Root settlement, native stop/cancel/release and physical lifecycle reclamation require separate proof.

- Normal return: record exact C.observe(NORMAL_RETURN). Preserve eligible endpoint/pair/slots and H/O state; do not run no-entry cleanup. Return is shape evidence, not started/active/settled.
- Throw from the vendor expression: record exact C.observe(AMBIGUOUS_THROW), even if a synchronous START already committed. Revoke/detach exact endpoint to deny further app effects; preserve consumed state and committed history. Do not infer vendor did nothing.
- Pending versus bound O matters: H.fail(...O.failPendingLaunch) is a no-entry/pending cleanup mechanism, not a rollback of BOUND guidance. H.fail retires its claim even if the O callback returns false. **Never blindly call it after a callback may have bound O.** Later design must distinguish states under exact H/O ownership and preserve successor claims.
- Slot sweep after consumed throw can at most remove exact delegates and suppress app effects; it is not SDK cancellation or clean baseline. Complete consumed native/lifecycle cleanup is still OPEN. The future entry wrapper must keep explicit unresolved ownership rather than report success.
- F rejection does not automatically detach HI: started simply returns unless HISTORY_COMMITTED. E rejection/consumed C already denies delivery. A later callback may reject after the entry stack ends, so a purely lexical entry context cannot own every eventual lifecycle/error event; HI/lifecycle must own that later denial/debt. This is a remaining integration contract, not work started now.

## 9. First-start chronology and reentry

Current source supports this conditional schedule once a future correctly fenced enter succeeds:
1. C is CONSUMED before vendor expression starts.
2. Exact proxy callback on original lane passes WeakIngress consumed/binding/proxyKey/exact-G checks; pre-entry poisoning branch is not taken.
3. HI.started borrows original private capsule and builds F.Original from exact process/generation/claim/root/A/O/trip/G/W/lineage.
4. F refuses inherited O monitor, then E.claimFirstStart checks exact consumed C, installed/armed/clean/loss-free/not-ended and UNCLAIMED; transitions to IN_PROGRESS.
5. Fresh checks → O.beginLiveEvent → copied readStart observation → freeze required facts → fresh again.
6. H.bind with exact O pending trip + O.onGuidanceStarted. O compares original manifest/options against observed values when readable; it transitions PENDING→BOUND only on matching start.
7. E.recordAssociationSucceeded → C.observe(START_OBSERVED) → E.commitStartHistory. Only HISTORY_COMMITTED allows HI to attempt start forwarding/presentation under fresh delivery gates.
8. O event finally balances. Vendor may then return or throw.

Do not duplicate H.bind, START_OBSERVED or first-start claiming in the future entry wrapper. readStart happens after the callback; it cannot be called early to obtain dispatch options.

NORMAL_RETURN and START_OBSERVED have no relative order restriction in C.observe beyond exact consumed identity. Callback-before-return and return-before-callback are both compatible. AMBIGUOUS_THROW can coexist with START_OBSERVED; neither erases the other. Start can remain UNCLAIMED, transiently IN_PROGRESS/ASSOCIATED, become COMMITTED or REJECTED; vendor return alone says nothing about it. Active delivery requires committed start plus ongoing currentness, not merely C.enter or return.

Conditional app-side reentry is source-proven; full future wrapper reentry execution is OPEN. Pinned SDK does not guarantee exact callback timing or success for both modes. NEW's deferred use of W-owned guidance/options is an additional integration gate.

## 10. Entry failure/transition matrix

This is a DESIGN obligation matrix, not existing D241 execution or implementation. P=PREPARED; X=CONSUMED; U=UNCLAIMED; K=COMMITTED; R=REJECTED; D=detached/revoked denial. Physical sweep means only existing exact-proxy own-clear when safely recoverable; foreign/unknown remains debt. No row grants FREE/root settlement. Retry column concerns the same interval/vendor entry, not later separately authorized inspection.

| # / case | C | E/start | Endpoint / pair | Six slots | H/O | Cleanup owner / retry |
| --- | --- | --- | --- | --- | --- | --- |
| 1 Armed endpoint missing | Unchanged/unknown | No inferred epoch | No discovery replacement; preserve unrelated pair | Unresolved; no blind access | Untouched absent exact facts | Future endpoint/lifecycle debt; trigger vendor0; no retry loop |
| 2 Pair absent/mismatched | Exact old P may be disarmed only with authenticated ownership | Exact old D; foreign untouched | Drop only demonstrably own publication; never substitute successor | Own sweep conditional | Exact old pending only; successor preserved | New boundary if old tuple authenticated, otherwise unresolved; vendor0 |
| 3 Endpoint already detached | P disarmed or X remains X | Already denied; history retained | Usually publication dropped | May retain inert proxy; raw recovery may be gone | Pending/bound/lost as actually observed | Endpoint/lifecycle debt; no enter/reinstall |
| 4 E revoked/cleanupFailed | If P, deny/disarm; if X, no rollback | D, start history retained | Exact detach/drop | Conditional sweep/debt | Conditional exact pending cleanup only | New boundary; no retry |
| 5 C no longer PREPARED | X stays X; unknown/free grants none | Preserve valid existing consumed owner | Duplicate must not detach a legitimate entered interval | Preserve legitimate slots | Preserve legitimate H/O | Refusing caller owns no new cleanup; vendor0 |
| 6 H not current/pending | P disarm if exact owned | D/U | Exact detach/drop | Conditional own sweep | Refusal/stale/pending result explicit; no current fallback | New boundary + existing H lifecycle; no retry |
| 7 L lost | P disarm (or X lineage-invalid after entry) | Loss/D | Exact detach/drop | Conditional sweep/debt | Exact original pending cleanup only if still valid | New boundary/lifecycle; no remint |
| 8 V/W/parent lost | P disarm | Loss/D/U | Drop exact only; preserve replacement | Conditional sweep/debt | Conditional original pending cleanup | New boundary/lifecycle; no retry |
| 9 Recipe absent/invalid | P denied/disarmed for an owned attempted interval | D/U | Exact detach/drop, no enter | Conditional sweep/debt | Conditional exact pending cleanup | New boundary, not old custody; no default recipe |
| 10 enter=false | Preserve actual winner/phase | No false authorization | If already X, preserve winner; otherwise exact owned denial | Preserve winner or conditional own cleanup | Never disturb winner/successor | Refusing invocation; vendor0, no retry |
| 11 enter=true + synchronous START commits + normal return | X, reuse=true, startObserved + normalReturn | K/ACTIVE only while fresh | Retain if eligible | Retain exact proxy | H current/O BOUND | HI onward/lifecycle; no second vendor call |
| 12 enter=true + normal return before START | X, normalReturn=true | U until callback | Retain eligible endpoint/pair | Retain exact proxy | Exact pending | HI onward/lifecycle; callback may later commit/reject; no retry |
| 13 enter=true + throw before START | X, ambiguousThrow=true | Revoke; U or actual concurrent state | Exact D/drop | Conditional own suppression, unresolved native debt | Exact pending failure only if still pending; no assumed cancellation | Entry boundary then lifecycle debt; never retry |
| 14 START commits then vendor throws | X, startObserved + ambiguousThrow | Preserve K history, revoke effects | Exact D/drop | Conditional own suppression | O BOUND not rolled back by failPending; H/native cleanup unresolved | Entry boundary + consumed lifecycle owner; no retry |
| 15 Callback association rejects | X; normalReturn/throw independent | R or other failure history; delivery denied | HI may remain published until explicit denial policy | Proxy may remain inert | Could remain pending, lose continuity or retire H depending failure | HI callback/lifecycle must own later disposition; no new first claim/vendor retry |
| 16 Duplicate entry | Original X stays X (or failed P stays disarmed) | Preserve winner or denial | Preserve actual active owner | Preserve winner slots | Preserve winner H/O | Duplicate owns no cleanup rights; vendor0 |
| 17 Lifecycle loss while parked | P disarmed when exact loss delivered | D/loss/U | Exact drop where possible | Potential inert residual debt | H/O lifecycle clear may already own cleanup | Lifecycle + exact endpoint; old custody never resurrected; no retry |

These rows freeze authority and required responsibility, not a complete implemented recovery algorithm. Missing authentic raw/proxy context, inherited monitors, failure after raw capsule drop and SDK's deferred NEW continuation are explicit unresolved cases. Therefore direct integration is not ready.

## 11. Deterministic expression testability and product gates

Pinned KNNaviView is final; both used methods are public final (0x0011), have Java bytecode Code attributes and are **not native**. Current Gradle uses Mockito5.12.0/Robolectric4.13; existing OriginalAPort tests mock KNNaviView and exercise final typed methods with doAnswer/doThrow. No MockMaker override appears in the tree. [Mockito5.12 documentation](https://javadoc.io/static/org.mockito/mockito-core/5.12.0/org/mockito/Mockito.html) supports final-method interception by default; native-method exclusion does not apply to these two entry methods.

**Testability YES, source/binary-backed; new VendorEntryAccess boundary required NO on current evidence.** Future tests can use a normal mock (not CALLS_REAL_METHODS) and doAnswer for normal return, throw, synchronous exact proxy callback and callback-then-throw, with exact args/count assertions outside the callback. This calls the future production dispatch expression against a mocked receiver without native execution. It does NOT execute SDK internals or prove NEW's deferred continuation/device timing. No such new test was run in D241.

Product gates remain separate from isolated dormant structure:
- C.dormantProduction is UNKNOWN_BASELINE; isolated clean realm permits structural proofs, not production FREE.
- D222 physical attachment/lifecycle validity and complete native cleanup remain OPEN.
- Existing MainActivity and other product writers can overwrite delegates/view state; all writers must be mediated or proven mutually exclusive before activation. NEW additionally retains SDK-owned deferred state; mock structural tests cannot waive that requirement.
- guidanceActive/guideButton/activeDestinationName/statusView/safeDrivingAfterCancel do not authorize dormant entry.
- R1 final admission, R2 execute-only worker, R3 inherited-O exact no-entry debt, R4 attachment transaction, R5 returned P/H adoption: all CLOSED bounded preserved; D241 source unchanged.

## 12. Exactly one smallest next slice — frozen semantic contract

**NEXT EXACT TASK: DORMANT EXACT-PENDING REQUESTED ROUTE OPTIONS SNAPSHOT CORE + DETERMINISTIC TESTS ONLY.**

Select implementation of this small SDK-free prerequisite, not another broad entry implementation. Existing private pending manifest is already the original custody; expose only a detached immutable copy of its requested options under an exact pending check.

Required scope/contract:
1. Add one internal read-only query to ActiveGuidanceObservationState (ActiveGuidanceSnapshot.kt). Inputs are expected launch generation and exact nonnull trip reference; do not accept arbitrary owner functions, SDK getters or resolvers.
2. Under O's existing monitor, require PENDING, pending LaunchBinding present, exact generation equality and trip identity (===), using the same semantics as isCurrentPendingLaunch. Absent/unbound/bound/retired/superseded/lost state returns no snapshot. No guessed current generation or value-equal trip substitute.
3. Success returns a fresh requestedRouteOptions.copy(): original priority String, avoid Int and routeConfigurationArgumentState unchanged. It contains no A/O/W/trip/G reference, pending manifest, SDK type, mutable collection or callback. It is metadata, not an authority token or lease.
4. No mutation: no invalidateLiveAuthority, event/counter advancement, begin/bind/fail, C/E operation, lifecycle effect, dispatch, SDK call or future reservation. Repeated exact reads may return equal independent copies; no consume-on-read because the copied metadata itself is not permission.
5. Future use must be within a separately designed exact H→O original pending check, with snapshot captured only into invocation locals; enum conversion outside H/O before final freshness/enter. The query by itself authenticates O-local generation/trip, not H, pair, endpoint or raw guidance.
6. Focused deterministic tests in the existing SDK-free observation test surface: exact pending success and fresh-copy identity; all three fields preserved; wrong generation; different reference with equal-looking trip; no trip yet; superseded launch; failed/lost/BOUND state; repeated reads do not alter diagnostics/counters/live authority; snapshot remains a value after later state change and does not authorize old launch. Include noncanonical priority and non-default configuration-state values copied verbatim, to avoid sneaking a SDK parser/default into the core.
7. Keep existing observation and R1–R5 behavior. Candidate minimal files: ActiveGuidanceSnapshot.kt and ActiveGuidanceSnapshotTest.kt plus normal provenance/authoritative docs when separately executed. No MainActivity/HI/Proxy/Slots/C/E/F or Gradle changes for this slice.
8. Exclude canonical SDK decode, new durable recipe/typed enum, raw export, proxy recovery, entry phase, cleanup wrapper, C.enter, INIT/NEW, callback wiring or activation. Those require later design/audit after this prerequisite is reviewed. Do not start them automatically.

Why this first: recipe cannot be completed through current APIs, so enter must be denied even in a clean isolated test. The exact canonical type mapping is recoverable, making a new typed durable transfer unnecessary as the first move. A read-only copy from already-owned pending data is smaller than changing HI's capsule/capture/port retention. Proxy custody and fresh-entry/cleanup remain real downstream blockers, but neither is needed to implement or test this pure snapshot primitive. No ongoing product activation work is implied.

## 13. Closeout and limits

D241 changes only this audit and minimal authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. No source/test/Gradle/CI changes or SDK execution. AAR/classfile inspection is read-only evidence work; no native entry, emulator, test or build was run.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. No vendor return, START, ACTIVE, native cleanup, GC/leak freedom, FREE or root settlement is newly proven.

Documentation commit uses [skip ci]. Remote main must still equal expected before publication and is checked again after update; resulting documentation SHA is reported in final response. Selected next slice is NOT STARTED. STOP.
