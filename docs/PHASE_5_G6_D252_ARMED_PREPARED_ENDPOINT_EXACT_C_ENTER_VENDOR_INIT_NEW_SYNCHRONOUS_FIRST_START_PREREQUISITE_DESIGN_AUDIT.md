# D252 — Armed/PREPARED endpoint / exact C.enter + vendor INIT/NEW / synchronous FIRST prerequisite design audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: design/evidence audit and documentation only. Source0/test0/Gradle0; test/build executions0; CI reruns0; vendor executions0; production wiring0.

## 1. Decision and evidence boundary

**Verdict B. Direct combined INIT/NEW implementation blocker YES; smaller prerequisite YES.**
- **INIT: READY bounded for a dormant implementation design**, for the exact supported recipe/admission contract below. Not implemented, not product-ready, and not selected for independent implementation.
- **NEW_DESTINATION: BLOCKED.** No supported exact initialized-view guidance ownership or stable view guidance/options custody through the SDK's deferred route continuation has been established.
- Do not drop NEW silently or proceed with the combined implementation. Close the single NEW-specific design/evidence prerequisite in section12 first.

This is not a reopened D250 defect. D242 exact pending snapshot, D245 exact PREPARED matcher, D247/D248 parked freshness and D250/D251 recovery/no-entry custody remain CLOSED bounded. R1–R5 remain CLOSED bounded.

Start remote main independently verified exactly `92ba618bda407a8483dcd73b8bd579d3210c74a6`. Source and documents were read at that pin. Read handoff top, D251 audit, targeted D241 custody/recipe/binary/vendor/chronology/return/throw sections, C/E/full F, HI parked/recovery/started/WeakIngress, relevant M and O source. Additional targeted H.bind and existing test-fixture evidence resolves FIRST/mocking questions. A source inventory across 44 main Kotlin files found no dormant C.enter call; tree has no AGENTS.md. One transient read failure was retried successfully. No full historical-doc reread.

D241's recorded bytecode inspection of knsdk_ui 1.12.8-hotfix02 is **inherited pinned binary evidence**, not a new binary verification or vendor run. Its AAR SHA256 is 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f; KNNaviView.class d0bbafd199743ccaa317af6fec80b1653d076ef98a377c7c93fab2b3fc72ce50; NEW n2/e.class 3fb31f2b5a24327b51ab5416dd419c9ec7e6a89e755da408d9474ae68c44ea2a. Existing evidence already decides the missing custody question, so no AAR download or extra SDK investigation was needed. Proposed contracts below are DESIGN, not executed PASS.

Source abbreviations: M=MainActivity.kt; O=ActiveGuidanceObservationState in action/ActiveGuidanceSnapshot.kt; C/E/F/HI are LegacyGuidanceOwnership/DelegateEpoch/FirstStartAssociation/HostIngress; H=LegacyHostGeneration. Production base: app/android/app/src/main/kotlin/com/rainbowphone89/asra.

## 2. Exact authority and recipe admission

| Component | Sole future source / rule |
| --- | --- |
| Mode | Exact original pair.mode reconciled with evidence.mode, Attempt.mode and sealed Identity.mode. Immutable established relation, checked before dispatch. No safeDrivingAfterCancel/current UI/current route authority. |
| W / trip / G | One same HI private RawCapsule c: c.view/c.trip/c.guidance. Pair weak refs and M.naviView validate identity only. No substitution, general raw getter or second sharedGuidance/AcceptedGuidanceAccess read. |
| Options | D242 O.exactPendingRequestedRouteOptions under exact original H.checkBoundTrip and O pending generation/trip identity. Copy preserves all three fields; metadata alone grants no authority. |
| Priority | Exact canonical-name decode in trusted typed SDK adapter BEFORE enter. No RECOMMEND alias, trim, case folding, ordinal/numeric/default/UI fallback. Unknown String denies vendor0 before enter. |
| Avoid | Exact copied Int, no TEST_AVOID_OPTIONS/current UI lookup at dispatch. Prepare nullable/boxed NEW argument before enter. |
| Configuration argument state | Explicit admissibility test below; neither ignored nor converted to SDK_NULL. |

C/P/HI reconcile mode during assembly; pair is immutable. M4852–4858 matchesLocal validates original A/O, exact pair/key, weak W/trip, current naviView and endpoint publication. It does not independently re-read pair.mode on every call; the future typed-plan preparation must explicitly reconcile its selected mode against fixed evidence/Attempt/Identity and the original pair through a named trusted pre-enter check if needed. It must not revive acceptedProducerSlot. This is ordinary entry-wrapper construction work, not a new authority core.

Pinned enum names (D241 KNRoutePriority.class SHA256 13aafb45b0d6cdc38cdf1f24234861fd8ad0b9a1bcfb0fc10bd914a51460c1f0):
KNRoutePriority_Recommand; KNRoutePriority_Time; KNRoutePriority_Distance; KNRoutePriority_HighWay; KNRoutePriority_WideWay; KNRoutePriority_Preferred.
No toString override; exact valueOf/allowlist decoding is reversible on this pin. Complete decode, casts, mode selection, boxing and all potentially throwing argument preparation BEFORE enter. SDK-free tests containing RECOMMEND remain valid metadata tests but are invalid vendor recipes.

### routeConfigurationArgumentState: explicit bounded conclusion

Source O125–130 declares the field with default SDK_NULL. O1686–1693 copies it into the pending manifest; O1748–1757 returns it unchanged. O434 displays it as launch argument evidence. It is **not** a read of KNTrip.routeConfig, proof of actual configured trip state, or a fifth INIT/fourth NEW argument.

Current production request construction M4491–4494 omits the field, selecting SDK_NULL, and M4506–4511 passes literal null as the makeTripWithStart route-configuration argument. M1879 onward separately reads actual trip.routeConfig for later observation. Dormant custody copies supplied options into O (M325–330, M598–600); it does not manufacture missing configuration or validate arbitrary enum states as a recipe.

| State | Dispatch conclusion in this current null-argument slice | Reason |
| --- | --- | --- |
| SDK_NULL | Admissible as original null constructor-argument evidence with exact authentic pending tuple | Matches the actual current request path; no separate config argument on selected entry overloads. Do not require actual trip.routeConfig to be null. |
| VALUE | Deny before enter | Snapshot carries only state, not the configuration payload/application provenance required to extend this recipe. No source-backed VALUE producer for this exact current path was found. |
| READ_ERROR | Deny before enter | Unknown/error evidence is not known-null; cannot fill or discard a missing recipe premise. |
| UNSUPPORTED | Deny before enter | No supported recipe meaning here; do not coerce to SDK_NULL. |

This is a conservative source-bounded admission contract, not a claim that the vendor disallows every non-null configuration. Supporting additional configured-trip producers requires separate evidence; no such product expansion is requested. Merely setting SDK_NULL on arbitrary caller metadata is not authentication. D242 accepting/copying every enum value does not make every value dispatch-admissible. INIT readiness refers to the current authenticated null-argument path and rejects unsupported inputs explicitly.

## 3. Mode-specific vendor premises

Inherited descriptors:
- INIT: KNNaviView.initWithGuidance(KNGuidance, KNTrip, KNRoutePriority, int): void.
- NEW: KNNaviView.guideNewDestinations(KNTrip, KNRoutePriority, java.lang.Integer): void.

INIT fixed expression: exact W.initWithGuidance(exact G, exact trip, fixed typed priority, fixed exact avoid). All raw objects originate from same c. It passes G directly and establishes view arguments inside the selected vendor operation; it does not require prior W.guidance === G as a substitute for G. Pinned implementation has branches that do not issue a new START; normal return is not a start guarantee. These SDK-internal behaviors do not prevent bounded one-expression INIT dispatch.

NEW fixed expression would be exact W.guideNewDestinations(exact trip, fixed typed priority, fixed exact nonnull boxed avoid). It has no G argument. Exact W/trip/mode/options alone cannot establish which guidance will later start.

### Concrete NEW blocker and retarget schedule

D241 bytecode establishes NEW stores priority/avoid on W, calls trip.routeWithPriority, and its later internal callback n2/e reads W.getGuidance and then-current W priority/avoid before startWithTrip. Thus a readable guidance getter exists in the pinned classfile. A pre-enter W.guidance === c.guidance comparison is only a momentary observation. Public app-language access details need not be assumed to decide insufficiency: even granting that observation, the delayed race remains.

Current app source has no initialized-view receipt tied to exact G and no deferred-use owner for W's internal guidance/options. OriginalPair holds key/root/claim/mode/weak W/trip; V authenticates attachment, not initialization or stored guidance. C serializes its exact attempt, not legacy view mutations. H/O pending/BOUND state controls app observations, not SDK continuation execution. Six delegates authenticate installed proxy on G, not W's internal G.

Supported app-write counterexample:
1. Grant a favorable initial observation W.guidance === G1; NEW attempt1 enters C and returns while route1 is pending.
2. Another existing launch path reaches M4596 initWithGuidance on the same W with its own arguments, or M4590 guideNewDestinations writes different priority/avoid. Those legacy calls do not consult C or a NEW view-state owner.
3. SDK route1 continuation later reads changed W guidance and/or options and can start using G2 or option2 instead of the fixed attempt1 tuple.
4. A changed H/O claim, detached proxy or lost attachment may deny app callback effects, but does not prevent that SDK vendor start. Refusing FIRST after the fact is not exact vendor dispatch proof.

Even without a guidance change, a second NEW can replace options; even with a C once latch, a legacy writer bypasses it. SDK-owned callbacks/state writers must also be accounted for. The race is a source/recorded-bytecode counterexample, not an executed device trace.

No extra INIT to seed W, no substitution with G.startWithTrip, no current-view guidance resolver, no hidden NEW disable. A stored marker alone cannot prevent this race unless every relevant write is fenced and its validity covers the deferred use. INITIALIZATION identity and DEFERRED lifetime are both missing. NEW stays BLOCKED.

## 4. Placement decision and exact post-enter gap

| Family | Assessment |
| --- | --- |
| A HI imports SDK and dispatches directly | Could make typed call adjacent to enter but unnecessarily breaks SDK-free HI; reject. |
| B M owns entire entry | Would require unsupported raw export/reconstruction or move custody to mutable Activity paths; reject. |
| C Post-enter OriginalAPort operation casts/decodes/resolves | Reject: failures and external checks in the forbidden gap. Existing gate/viewCall performs cp checks and weak-view lookup and cannot serve as entry dispatch. |
| D Named immutable invocation-local typed plan | Preferred with fixed mode-specific implementation, private construction and no generic closure. All typing/options/casts/boxing before enter. |
| D refinement: exact enter and expression in same fixed variant | Preferred strongest chronology: trusted prebuilt Init/conditional future New variant receives the exact binding as a local argument, performs C.enter then directly the typed vendor expression in its body. No virtual/user seam between successful enter and vendor. |

HI orchestrates raw borrowing, recipe capture, plan construction, recovery and final checks while remaining SDK-free. A narrowly named OriginalAPort preparation operation delegates to a typed adapter. Plan stores only fixed W/G-for-INIT/trip/typed priority/prepared avoid and fixed operation; no durable endpoint/M/global cache, no lazy resolver, no user callback, no mutable UI read. No general () -> Unit. Its type is internal with fixed named, closed implementations; trusted production creation is the boundary, not arbitrary same-module code security.

Prefer each fixed variant's own enter-and-invoke body so mode selection is complete before enter. Exact binding is supplied from HI's same local evidence; plan is neither a reusable permission token nor caller-selectable authority. No entered=true flag. Duplicate/reentrant invocation must compete through C.enter and can call vendor at most once. No SDK lane getter inside the successful gap; real lane was checked before entry on the same non-posted stack.

Semantic chronology, not implemented pseudocode: if exact C.enter is false, return ENTER_REFUSED; otherwise immediately try the exact typed vendor expression; on normal completion record NORMAL_RETURN; on ordinary failure record AMBIGUOUS_THROW. Argument evaluation after enter consists only of already-fixed typed field/local loads. NEW boxing must actually be completed before enter; future implementation review/tests must verify no generated unbox/rebox/conversion or failing cast reappears in the gap. Fatal process errors are not recoverable navigation success; no rollback or retry is ever permitted even then.

The alternate HI-enter then fixed plan.invoke is structurally possible if invoke has no meaningful operation before the vendor expression, but the selected refinement removes debate about an intervening dynamic command call: the selected typed variant itself holds the adjacent enter/expression. This is an architectural boundary for raw typing, not a vendor abstraction added merely for mocking.

## 5. Frozen future pre-entry chronology

1. Reject missing endpoint/capsule, off original lane or inherited exact O monitor. Capture one same c and immutable exact b; no replacement search.
2. Reconcile exact pair/publication/key/root/claim/mode/Attempt/Identity/evidence and D247 parked core/H→O/L/V/parent facts.
3. Capture exact D242 options under H→O. Validate state and canonical priority. Typed adapter validates/casts only same c.W/G/trip, selects mode and builds fixed typed local arguments/plan. NEW additionally requires the unresolved premise of section3; until closed it is denied before enter.
4. Complete all additional raw/plan construction seams. Perform D250's read-only recovery at this late point: freshness → one physical getter → freshness for all six, unanimous same live proxy, exact binding/key/G, trusted factory authentication and final freshness. No disarm/detach/cleanup on success.
5. Return only to the same synchronous HI operation, verify same c/exact b and complete final D247 parked facts: E installed+armed/UNCLAIMED/NOT_STARTED/not revoked/no failure/no loss; H current, O exact pending trip, L/V current, pair/publication and parent current. Physical evidence must be the just-completed six-slot proof, not cached arm-time receipt. Any subsequent external operation capable of changing physical fields invalidates the proof and requires a fresh final sweep; no plan construction afterward.
6. Invoke the fixed typed variant on the same stack. Its first authority operation is exact C.enter and its next meaningful operation on true is the vendor expression, outside all C/E/H/O monitors. No SDK getter/setter, parent/local/H/O/L/V query, current resolver, mode/options lookup, enum decode, failing cast, logging/UI, callback or posting in that gap.

Reuse/factor the existing private recoverExactInstalledCleanupPort(c) as a private read-only same-capsule proof acquisition helper; it already performs no mutation. Rename/generalize privately only in a later authorized implementation if needed. It remains invocation-local; no durable port or raw export. Existing D250 denial helper stays a separate path. Do not call denyPreEntryAndCleanupRecoveredSlots on the success path.

This is a bounded serialized-source proof, not an atomic six-field snapshot or reservation over H/O/L/V. Trusted final parent/local checks must remain observational and not secretly write delegates. Arbitrary concurrent writers remain outside D247/D250 proof; product all-writer mediation remains OPEN. C.enter atomically selects the exact C winner only. NEW has a further unresolved deferred lifetime even after this immediate-call boundary.

Pre-enter failure: vendor0. Where exact attempt remains ownable, D250 may independently recover and win C.disarm, detach/revoke, perform authenticated own-only cleanup, or leave debt if recovery fails. Do not use a prefix port or an earlier no-longer-valid observation. No H/O/root/FREE completion is added. Enter=false also means vendor0; it might be a legitimate CONSUMED winner, so never unconditionally detach/revoke/sweep. A cleanup attempt needs its own successful exact disarm; consumed state makes it fail.

Enter=true irreversibly sets C CONSUMED/reuseConsumed. No PREPARED restoration, C.cleanupSucceeded, remint, retry or second attempt on that interval. A retained local port conveys no no-entry cleanup right afterward. No D250 denial/cleanup on return/throw/FIRST failure.

## 6. Synchronous FIRST proof and limits

The existing path is valid conditionally inside a future vendor expression:
- Proxy checks original main lane, calls WeakIngress.entry. Exact consumed tuple bypasses the PREPARED poison branch.
- WeakIngress checks exact binding/proxyKey/endpoint and capsule G, then HI.started.
- HI.started requires same G, no inherited O monitor and C.matchesConsumedAttempt; captures the existing c into F.Original. It never invokes the parked PREPARED checker.
- F.associate first rejects inherited O; E.claimFirstStart requires exact consumed C and active installed/armed/loss-free/unrevoked E with UNCLAIMED/not ENDED; it claims IN_PROGRESS.
- F checks consumed/core/H/app freshness, opens O live event, reads original SDK observation outside locks, freezes required trip/goal/vias/options observations, then rechecks freshness.
- Only now H.bind runs deterministic H→O exact owner/pending-trip and O.onGuidanceStarted. No H/O bind before callback or inside C.enter.
- On successful bind, E.recordAssociationSucceeded makes ASSOCIATED; C.observe(START_OBSERVED); E.commitStartHistory makes COMMITTED, activating presentation only if not ended/revoked/lost.
- HISTORY_COMMITTED allows HI to attempt forwarding/presentation under fresh delivery gates. O.endLiveEvent runs in finally. A loss after association can preserve committed history while withholding ACTIVE/delivery.

Current HI.started calls original forwarding/presentStarted only after history commit. Existing original-A presentation may touch UI. D252 adds no entry-core UI and does not claim that an entire nested callback stack is UI-free. That existing callback behavior is distinct from forbidden statusView/guideButton/guidanceActive/safeDrivingAfterCancel operations in the new entry wrapper.

Duplicate/reentrant START is refused by E claim while IN_PROGRESS/ASSOCIATED/COMMITTED; no second H.bind or history. F read/freshness/H/association failures reject the claimed start when applicable; F rejection does **not** universally revoke E or detach HI. HI simply returns unless HISTORY_COMMITTED. C stays CONSUMED and delivery requires COMMITTED/ACTIVE, so no automatic re-entry or no-entry cleanup.

H.bind Applied(false) retires the exact H claim (H189); a mutation throw retires it as unknown. O.onGuidanceStarted contradiction loses continuity; a counter failure may clear association before false returns. Do not report every failed-FIRST row as still PENDING or every post-bind row as clean. E history failure handling is precise: observe=false causes commit rejection; an unexpected commit failure after observed=true calls E.revoke. No source-backed ordinary exact consumed tuple schedule was found that makes observe false.

## 7. Return, throw, later callbacks and result

C.observe requires only exact consumed realm/current attempt/sealed identity. After exact enter no supported C method clears/replaces current or leaves CONSUMED; prepare/cleanupSucceeded/disarm cannot do so. Host/lineage loss records loss flags, not a new current attempt. NORMAL_RETURN/AMBIGUOUS_THROW therefore legitimately succeed for the same b even after synchronous callback, detach or lifecycle loss. A false return would be an invariant violation/wrong tuple, not permission for retry, rollback or invented state. Record/report the invariant failure fail-closed, never advertise active/settled; do not fall back to another tuple.

| Event ordering | Frozen future handling |
| --- | --- |
| INIT return, no START | NORMAL_RETURN only; C consumed, E may remain UNCLAIMED/NOT_STARTED; not active proof. |
| NEW return, deferred START | Same history rule if NEW later becomes admissible; return cannot finish deferred custody. |
| START then return | START_OBSERVED and NORMAL_RETURN coexist; committed start not repeated. |
| Throw before START | AMBIGUOUS_THROW only; C consumed, no retry or synthetic terminal result. A later exact callback can still pass existing FIRST gates if interval remains valid. |
| START then throw | Preserve START_OBSERVED/COMMITTED and possible ACTIVE if still valid; also record AMBIGUOUS_THROW. Do not undo H/O bind or committed history. |
| Return/throw then later callback | Normal consumed FIRST checks decide admission; history flag alone neither accepts nor rejects callback. |
| Lifecycle loss after entry | Existing exact loss/detach semantics deny relevant effects; C remains consumed and history survives. No PREPARED cleanup. |

**D252 supersedes D241 section8's unconditional throw→revoke/detach proposal for this future wrapper.** The current request explicitly requires later callbacks and callback-then-throw history to remain possible, and current C.observe(AMBIGUOUS_THROW) does not mutate E. Throw alone cannot prove vendor cancellation, no work, native quiescence or a terminal lifecycle event. Do not add unconditional detach or H.fail/O.failPendingLaunch because an exception occurred. Independently observed host/lineage/view/currentness loss still applies existing denial; consumed native/lifecycle cleanup remains separately OPEN. Likewise D241's broad pre-enter H/O/root cleanup aspiration is not completion supplied by D250.

A small SDK-free diagnostic result is useful: PRE_ENTRY_DENIED, ENTER_REFUSED, RETURNED, THREW_AMBIGUOUS. FIRST history remains in C/E/O, not duplicated in result. RETURNED is method completion, not guidance-active or settlement. No raw objects, plan or port escape via result; no result can authorize another vendor call. Unexpected observe failure must not be hidden by labeling normal operation fully verified; it is an invariant diagnostic, not a new recovery state.

## 8. Failure / authority matrix

Design matrix, not executed tests. Codes:
P=exact PREPARED; X=CONSUMED. U/N=UNCLAIMED/NOT_STARTED; K/A=COMMITTED/ACTIVE only while allowed; R/N=REJECTED/not activated.
D=optional D250 denial only if this invocation independently wins exact disarm; authenticated sweep conditional, otherwise debt; H/O not settled by D.
W=preserve winning/foreign interval, no cleanup ownership.
Post=consumed lifecycle obligations only; no D250/no-entry cleanup.
Every row has product activation **NO**. Retry means automatic vendor retry on the same attempt: **NO in every row**. A wholly refused pre-enter call with no disarm/enter may be separately revalidated later; no cached receipt or automatic loop. Vendor counts are this invocation unless “total” is stated.

| # / case | C | E start/presentation | H/O | Vendor | Cleanup authority |
| --- | --- | --- | --- | ---: | --- |
| 1 No endpoint | unchanged/unknown | not inferred | unchanged | 0 | none/W |
| 2 Capsule lost | prior P-disarmed or X | prior loss/history retained | actual prior state | 0 | no raw recovery; debt/W |
| 3 Wrong pair/publication | P if exact old b ownable, otherwise winner | prior; D may revoke old E | no successor mutation | 0 | D conditional; foreign publication preserved |
| 4 C not exact PREPARED | actual X/other preserved | winner retained | winner retained | 0 | W; no phase assumption |
| 5 E not parked | actual P/X | preserve prior start/loss; D only if P | actual state | 0 | D conditional or W |
| 6 H stale | P or earlier loss | U/N or existing loss | stale/lifecycle state | 0 | D conditional; no H successor cleanup |
| 7 O not exact pending | P or winner | prior | superseded/BOUND/UNBOUND preserved | 0 | D conditional; no O fallback |
| 8 L stale | P or invalidated | U/N/loss | actual state | 0 | D if owned; debt |
| 9 V stale | P or denied | U/N/loss | actual state | 0 | D if owned; no replacement W |
| 10 Parent stale | P | U/N then D if won | pending or actual loss | 0 | D; conditional sweep |
| 11 Slots not unanimous | P | U/N; D revoked/debt if won | unchanged by D | 0 | no prefix sweep; D unresolved |
| 12 Options snapshot missing | P or competing state | prior | no exact pending recipe | 0 | D only if ownable |
| 13 Noncanonical priority | P | U/N; D if won | pending retained by D | 0 | D conditional, no default |
| 14 Inadmissible config state | P | U/N; D if won | pending metadata unchanged | 0 | D conditional, no coercion |
| 15 Typed plan construction fails | P or seam-induced winner/loss | actual state | actual state | 0 | D independently gated |
| 16 Final freshness lost | P or competing X | actual state | actual state | 0 | D only on disarm win; preserve X |
| 17 C.enter false | actual winner/phase | winner unchanged | winner unchanged | 0 | W, or separately won exact D |
| 18 INIT return, no START | X + NORMAL_RETURN | U/N absent independent events | exact pending | 1 | Post; no cleanup on return |
| 19 INIT sync START + return | X + START_OBSERVED + NORMAL_RETURN | K/A if surviving | exact H retained / O BOUND | 1 | Post |
| 20 INIT throws before START | X + AMBIGUOUS_THROW | U/N absent other events | pending | 1 | Post; later FIRST possible |
| 21 INIT START then throws | X + START_OBSERVED + AMBIGUOUS_THROW | K/A if surviving | BOUND/history retained | 1 | Post; no rollback |
| 22 NEW returns before delayed START | currently blocked before enter; conditional future X + NORMAL_RETURN | conditional U/N | conditional pending | 0 now; 1 if future admitted | Post then; deferred custody remains |
| 23 NEW synchronous START + return | currently blocked; conditional future X + histories | conditional K/A | conditional BOUND | 0 now; 1 future | Post then |
| 24 NEW throw | currently blocked; future X + AMBIGUOUS_THROW, START optional | conditional U/N or K/A | pending or BOUND | 0 now; 1 future | Post then; no retry |
| 25 NEW view G mismatch pre-enter | P denied | U/N; D if won | pending unchanged by D | 0 | D; no extra INIT |
| 26 NEW W retarget after return | counterexample if wrongly admitted: X | G1 E may remain U/N or independently lose freshness | pending/superseded/other; not proof of native denial | first call1; successor writer may add another operation | No C rollback can repair SDK premise; BLOCKER |
| 27 FIRST required read failure | X | claimed IN_PROGRESS→R/N | generally pending unless other loss | entry total1 | Post; no retry |
| 28 FIRST freshness failure | X | R/N or existing loss/ended state | actual pending/lost state | entry total1 | Post |
| 29 H.bind refusal | X | R/N if claim current | H refused; O unchanged by refused bind or unknown mutation | entry total1 | Post |
| 30 O association false | X | R/N | exact H claim retired; O contradiction/counter-loss state | entry total1 | Post; no fictitious BOUND |
| 31 History commit failure | X, START flag depends on observe | observe=false→R; unexpected observed=true failure→E revoked | association may already be BOUND; no undo | entry total1 | Post/invariant diagnostic |
| 32 Duplicate START | X | K or in-progress state unchanged by refused duplicate | no second H.bind | +0 vendor, total1 | Post; original history retained |
| 33 Lifecycle loss after enter | X, host/lineage flags as applicable | loss/revoke/detach denies; committed history preserved | lifecycle-cleared/bound/actual | +0, total1 | existing consumed lifecycle only |
| 34 Second/delayed entry trigger | X if already entered; other state checked anew | winning E retained | winner retained | +0, attempt total≤1 | W; no remint |

Rows22–24 do not authorize NEW and are conditional test obligations only. Row31 is defensive; ordinary exact C.observe failure has no supported current transition. All rows preserve no FREE/root settlement and no product authorization. A normal return need not be followed by any callback at all.

## 9. Deterministic testability

Inherited D241 binary evidence: KNNaviView and both used methods are final, have Code attributes and are non-native. Existing Mockito5.12/Robolectric4.13 and OriginalAPortTest mock KNNaviView final methods. No new production vendor facade is required solely for tests. Use ordinary Mockito mocks, not CALLS_REAL_METHODS vendor entry.

Future INIT tests are feasible against the actual fixed typed expression:
- exact canonical recipe, original W/G/trip identity and exact avoid; reject all invalid names/config states before enter;
- wrong raw identity/type, stale pair/H/O/L/V/parent, partial slots, plan-construction/final-seam loss → vendor0;
- C.enter false/duplicate/reentrant trigger → vendor0 for loser, winner untouched;
- return without callback; synchronous exact Proxy.guidanceGuideStarted callback then return;
- throw before callback; callback-then-throw; later exact callback after return and after throw;
- duplicate START, FIRST read/freshness/H-bind/association failures, post-entry loss; no rollback/remint/no-entry cleanup;
- assert C already CONSUMED inside the mocked vendor body, no gap getter/conversion/UI/logging, count0-or1 and no early H/O bind.

Fixtures already provide isolated C, exact H/O, installed armed proxy, real typed slot fields and existing F/HI hooks. Canonical priority must replace illustrative RECOMMEND in dispatch fixtures. Use exact observed configuration/goal/trip so FIRST success is genuine; no pre-bound O shortcut. Test C observation after lifecycle loss and history preservation independently of presentation.

NEW expression argument/count and synchronous/delayed callback order can also be mocked, but those stubs do **not** execute n2/e or prove W's internal initialized state/deferred ownership. Deferred retarget denial, exact G/options retention and completion/abandonment behavior need the selected prerequisite's source/evidence contract. A fake that snapshots G/options at entry would hide the very mutable-view race; do not certify NEW from it. No vendor calls or new tests were run in D252.

## 10. Product and inherited evidence

Current legacy M4552 sharedGuidance read, M4562–4567 direct six delegates, M4569 onward UI, M4588 safeDrivingAfterCancel mode, M4590/4596 vendor calls and M4608 failPendingLaunch on throw are not trusted dormant authority. Do not wire the new boundary into that route callback yet.

Production dormant C.enter calls0; dormant INIT/NEW entry0; new FIRST integration0; C FREE/root settlement0. Legacy product vendor path exists separately. Entry wrapper itself adds no UI or raw logging. Product all-writer mediation OPEN; clean-process baseline gate OPEN, C UNKNOWN_BASELINE. Correct isolated INIT structure does not certify product once/no-reuse.

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged.
G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

CI is inherited from D251: final D250 implementation 047dd74895133824e51893c5169665adddfba612, run36433923385/job108966832359 attempt1, model479/479/fail0; unit/Kotlin/build PASS bounded, artifact quota FAIL, overall FAILURE. Not rerun/relabelled as D252 execution. No real device/native lifecycle, arbitrary writer atomicity, quiescence or future integration PASS is claimed.

## 11. Minimal docs publication

Only this audit plus minimum authoritative prefixes in:
- docs/ASRA_CURRENT_HANDOFF.md
- docs/ASRA_TEST_STATUS.md
- docs/PHASE_5_FUEL_DETOUR_CONTRACT.md

Historical contents remain intact. Documentation commit [skip ci]; concrete SHA and remote-main verification reported after publication, not self-embedded.

## 12. Exactly one smallest prerequisite

**DORMANT EXACT NEW-DESTINATION / INITIALIZED-VIEW GUIDANCE AND DEFERRED OPTIONS CUSTODY / PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY**

This selects a narrow design/evidence audit, not a broad product rewrite or an unproven marker-core implementation. Scope is one exact W/G/NEW interval:
1. Identify the authentic source of initialized W→G evidence and invalidation. Safe-driving UI and mere V attachment are not evidence.
2. Inventory only writers/readers of the view guidance/priority/avoid relevant to NEW, including SDK continuation. Specify how an attempted retarget is prevented before it reaches the vendor, not merely detected after START.
3. Determine the lifetime of exclusive exact deferred-state custody. Normal return, throw, a START flag, timeout, or app detach is not by itself a native continuation-drained receipt.
4. Establish a supported completion/abandonment fence, or explicitly a conservative non-reuse lifetime if source semantics support it. Never invent cancellation or claim an arbitrary marker ensures stability.
5. Decide the smallest implementable app-owned state/adapter contract and required writer preconditions, with deterministic retarget schedules and explicit SDK evidence limits. If no supported proof exists, keep NEW blocked and report the exact unresolved requirement.
6. No entry/core implementation, new INIT seeding, direct G.startWithTrip substitution, all-writer rollout, source/test/Gradle edits, CI run or product activation in that selected design-only task.

INIT-only implementation is not automatically selected because current requested scope includes both modes. Combined implementation remains blocked until NEW's premise is reviewed and closed. Selected, not started. STOP.
