# D281 — Canonical process SDK lineage / original-A init and reinit placement audit

Date: 2026-09-30 Asia/Seoul. Requested review profile: GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.
Starting remote main: `d7cc83c4b0b035b5ee5d08cdf00fef5bafa98999`, independently fetched before audit.

## 1. Verdict and scope

**A — DESIGN READY bounded. L first-init/confirmed-failure-retry placement and original-A process-result/delivery separation are ready for the narrow dormant successor in §10. Production activation ready NO. Explicit active reinit authorization NO. Existing Holder/Settlement/Support defect established NO.**

Two distinctions control this verdict:

1. Process settlement itself requires no H ACTIVE or living Activity. The future Android ordinary admission/vendor-entry path **does require fresh original H CURRENT**, preserving D182 §4 and D190 §6. D277 expressly permits Activity-only resume activation when SDK work is not applicable, so first initialization can follow accepted resume completion without a cycle. We do not silently authorize init under ATTACHED_INACTIVE merely because current raw onCreate does it.
2. The unchanged vendor completion closure captures **only CompletionPort** and performs no posting/host notification, preserving D183 §7/D190 §6. Asynchronous process success can therefore become current without immediate UI delivery. A later independently eligible ensure observes it. Immediate asynchronous UI notification/liveness is NOT established or introduced here.

This is an implementation-ready safety placement contract, not a complete user-visible initialization rollout. H lifecycle, V physical placement, lifecycle forwarding and atomic product migration remain downstream gates. The successor implements only local presentation freshness, not the SDK adapter.

## 2. Start gate, reads and source anchors

Fresh compare `62bf0841dadc17f53f73b1007affca0fa6b3fe37` → input main: **ahead1 / behind0**, one commit, exactly docs4:
- ASRA_CURRENT_HANDOFF.md +13/-0
- ASRA_TEST_STATUS.md +13/-0
- PHASE_5_FUEL_DETOUR_CONTRACT.md +13/-0
- D280 reconciliation audit +161/-0

Source/test/Gradle/Manifest/workflow delta0. D280 is already committed; it was not rerun. Recursive tree untruncated; AGENTS.md absent.

Read controlling documents in order: MASTER → PHASE MODEL PLAN → CURRENT_HANDOFF authoritative prefix → D280 → D182 → D183 → D184 → post-D184(D185) → D186 → D187 → D188 → post-D188(D189) → D190 → D191 → post-D191(D192). Historical handoff entries are preserved, not treated as competing active tasks. Then read current X/L/S/P/F/H/V and targeted M/A chronology; consulted D277 and D193/D194 only for H activation and L→V boundaries. All47 main Kotlin files were retrieved successfully for fresh named-symbol/call-site inventory. No broad historical re-audit, SDK binary work, external vendor research or CI retrieval/rerun.

Shorthand at the immutable input:
- X: action/LegacyGuidanceProcessContext.kt
- L: action/LegacySdkLineageHolder.kt (holder; an exact issued token is also called L in conceptual prose)
- S: action/LegacySdkInitInvocationSettlement.kt
- P: action/LegacySdkInitMediationSupport.kt
- F: action/LegacyActivityHostCustody.kt
- H: action/LegacyHostGeneration.kt
- V: action/LegacyViewAttachmentIdentity.kt
- M: MainActivity.kt; A: KNApplication.kt; O: action/ActiveGuidanceSnapshot.kt.
Main prefix: app/android/app/src/main/kotlin/com/rainbowphone89/asra/.

No new vendor/platform guarantee is asserted. Historical official evidence limits remain: callback lane, exactly-once, physical drain, host-loss cancellation and postcallback-throw impossibility are not established.

## 3. Current product chronology and inventory — question36

| Current seam | Source truth |
| --- | --- |
| Application | A8–11 super.onCreate → KNSDK.install → log; no X/L/P/S access. Install is not accepted SDK initialization or clean C issuance. |
| Activity creation | M1524 super; setup/UI/TTS; permission-dependent initializeKakaoNavigationSdk at1535. No H custody. |
| Other entry sites | Permission/location action2492 and permission result2528. Three calls to the one init helper. |
| Init helper | M2410 Boolean short circuit →2412 fine permission →2418 configured key trim/nonempty →2425–2426 UI/placeholder →2428 external initialize. |
| Fixed argument expressions | appKey, VERSION_NAME, null CsId, KAKAO_USER_KEY, Korean language enum. Only source expressions inspected; no configured secret values fetched. |
| Completion | M2434 vendor closure →2435 runOnUiThread → failure2436–2446 reads error/logs/UI/placeholder; success2448 Boolean=true →2449 O.onSdkReinitialized →2450 attach. |
| Physical attachment | M2458 KNNaviView(this),2461 field publication before2462 remove/2463 add;2464 map resume in ignored runCatching; UI ready2465 onward. Catch2468–2474 separately shows placeholder. |
| Placeholder | M2485 removes children,2486 adds placeholder; retained raw naviView alone cannot prove attachment. |
| Lifecycle | start1547–1548, resume1561–1564, pause1576–1580, stop1593–1594 use Boolean/raw view around SDK effects. Destroy1603–1618 has no process settlement cancellation. |
| Other Boolean consumers | sharedGuidance/readiness/location/search/start and dormant original adapter predicates (e.g.1773,1994,2491–2499,2559–2586,3082,3555,3841,4332,4471,5119–5133). Changing one assignment is not a complete migration. |

Fresh47-file static inventory (sites, not runtime call counts):

| Surface | Product integration count / qualification |
| --- | --- |
| X.dormantProduction | 0; accessor definition only |
| Canonical X.lineageHolder | 0; one lazy dormant production allocation X21, separate isolated-test allocation X33 |
| P support | 0; no product construction/call |
| S settlement | 0; one dormant constructor inside P59 |
| Holder atomic ensure | 0 product; one dormant P18 caller |
| F ActivityHostCustody | 0 product; only its own declaration/assembly |
| V product attachment | 0; existing M239/279 dormant helper definitions contain begin/commit but have no product callers |
| Startup issuer | 0 product; ownership declaration and internal issuer implementation are not startup wiring |
| enterInit | 0 callers; HostIngress371 definition only |
| Raw KNSDK.initializeWithAppKey | 1, M2428 |
| sdkInitialized writes | 2 including declaration initializer M175=false; one post-declaration write M2448=true |
| O.onSdkReinitialized | 1 product call, M2449; O1873 definition excluded |
| KNNaviView construction | 1, M2458 |
| Direct raw Activity delegate setters | 6, M4563–4568 |
| Legacy raw INIT / NEW | 1 /1, M4597 /4591 |
| Direct startWithTrip / startWithoutTrip | 0 /0; no direct startUpdateLocation/startGuidance invocation either |

Dormant MainActivity helpers and core-to-core references are explicitly not product integration. No test definitions are counted as callers. Source remains unchanged, so these counts also apply at this audit's final docs-only head.

## 4. Canonical context, H eligibility and local prechecks — questions1–5

**Q1 YES; Q2 SAME CONTEXT required.** Future A obtains X.dormantProduction once immediately after super.onCreate, per D277. Its fixed F is created from that X; its init support uses exactly **F.context.lineageHolder === that X.lineageHolder**. Its H is F.generation issued by the same X.hostOwner. B obtains the same process X/holder with a distinct F/H/O. No Activity-local new holder, per-init holder, failure/uncertainty replacement, latest-context resolver or test factory in product.

This explicitly supersedes only D182 §3/D190's historical proposed KNApplication-owned new holder field. D275/D277/current X supply the newer canonical identity composition; installing an additional Application holder would split H/L authority. KNSDK.install remains in Application, independent of X acquisition and L success. No X source edit or clean issuer is implied.

**Q3: H ACTIVE is an ASRA product-entry precondition, not a requirement of the pure process reducer nor an established vendor requirement.** D182 §4 specifically delays eligible ensure from onCreate to matching resume activation. D190 §6 inherits fresh host eligibility. F.completeResume/H.effectAtDelivery compose that policy; H.currentness is not inferred from inspect.state alone.

No deadlock/cycle in the selected ordering: D277 §4 explicitly allows H activation after successful Activity-only resume when no initialized SDK branch is applicable. Then, outside that completed resume activation transaction, reevaluate ordinary init. L/V are still absent and guidance remains denied. A later independent permission/resume/user request can do the same fresh evaluation. Do not carry an onCreate permit, enqueue authoritative work, fabricate a resume success or invoke vendor before activation. Required SDK lifecycle catch-up after late init remains part of later lifecycle integration; no undocumented vendor call order is invented here.

Before the ordinary atomic decision:
1. Resolve only A's write-once F/X/O and verify same-context relationship; reject missing/foreign custody. Enforce actual original main lane.
2. Before any H read/transition, reject Thread.holdsLock(exact O_A). Fresh host-only X.hostOwner.effectAtDelivery(F.generation,null,null,A,O_A) must be CURRENT. No inherited owner monitor or worker admission.
3. Check current fine-location permission and nonempty configured app key; materialize all SDK argument values, ordinary fallible local preparation and intended presentation work **before admission** where practical. Do not read secret values for audits.
4. Any external getter/UI/placeholder seam requires fresh lane/original-custody/no-O/H checks afterward. Before actual ensure, create the local presentation identity (§10) in a contiguous local segment, then invoke P.ensure once. No UI/log/post between this final eligibility check and ensure.
5. Admitted alone is not vendor permission: repeat final entry checks after any PRE_ENTRY work, before open (§5). If those checks deny, close only with the proven no-entry conditions below.

Denied prechecks: holder admission0, healthy-L invalidation0, vendor0. Diagnostic UI may run only under its own original-A freshness/physical mutation rules; no placeholder should destroy a healthy view merely to discover Current(L). Logical permission loss can independently deny use without erasing historical L.

## 5. Atomic decision and external invocation placement — questions6–14,32–33

P18 directly maps one L.ensureLineageOrAdmit decision under L's existing lock. **Q5 YES: ordinary adapter uses P.ensure, not currentLineage→admitInit, inspect→admit, double-check, fallback or local initializing Boolean.** D186 race closure from D187–D189 is retained.

| Decision | Frozen behavior |
| --- | --- |
| Current(exact L) | Vendor0; no Admission/S, no invalidation, no new SDK attempt. Fresh matchesCurrent(L) at actual subsequent use; separate original H/presentation and later V/physical gates. |
| Admitted(Admission) | One private R in PRE_ENTRY; finish bounded local preparation, final original entry checks, then one openInvocation. No unrelated holder read/admit/second support or S in between. |
| Blocked | Vendor0; no automatic retry/poll/loop. Pending and UNCERTAIN are not distinguished as permission. Diagnostic inspect does not authorize action. |

Activity B with its fresh false Boolean **must not initialize again** if same-holder ensure returns Current. If A remains pending, B is Blocked; if A later succeeds, B's own later eligible ensure can use Current. No A callback retarget or automatic B attachment.

**closeNoEntry**: only Admission PRE_ENTRY, exact private custody, proof that external expression was never entered and completion never escaped. Final argument/precheck/local preparation failure can qualify. Close's accepted CLOSED permits a later independently eligible ensure, never recursive retry or restoration of old L. HOLDER_REFUSED grants no inferred process state. Once open succeeds this support permanently refuses no-entry close, even if vendor has not yet been entered. A closure preparation failure cannot be called closeNoEntry if that closure was allocated after open.

**open placement**: after all ordinary checks/getters/argument work and before the external expression. Refused means vendor0. Opened returns one preconstructed Invocation/CompletionPort sharing one S; open's monitor has returned. Only immutable reference extraction and trivial port-only closure allocation remain, followed immediately by vendor entry. No external callback/UI/log/post/yield/getter/recheck or second admission in that gap. Fatal allocation/unexpected gap escape has no invented entered outcome or reset/retry; D190's bounded fatal-failure limit is preserved.

Vendor completion closure captures a **local CompletionPort only**, not Invocation via an outer expression, A, weak-A delivery, O/H/V/C/root/latest request/holder resolver. It classifies reference nullness to success/failure, calls the port, returns Unit; no error getters/logging/posting. A separate future delivery handle is outside that closure. No ordinary asynchronous notification is smuggled in.

Exact lexical outcome rule (design pseudocode, not source edit):
- try contains only the external initializeWithAppKey expression with precomputed arguments and the minimal completion it may synchronously invoke.
- catch for an escaped external expression records invocation.recordThrown once and exits the invocation path; never closeNoEntry, completeFailure, retry, or fall through to recordReturned.
- only after normal exit from that try/catch call invocation.recordReturned.
- interpret its returned report and any A effects **after** that call and outside the external catch.
- A/report/log/view error is not a second SDK outcome. No catch surrounding return-report/delivery may call recordThrown. Fatal VM recovery is not promised.

No external SDK expression under P/Admission/S/L/H/O/V/C/E locks. Support does not expose invoke(lambda) or an invalidation callback. Future source inventory must preserve exclusive private R custody: P is the ordinary atomic caller, P/S own exact completion, P.open alone constructs S for its R. Same-module custody bypass is not vendor-safe just because S later refuses a stale R.

Permission restoration uses this same ordinary path: after fresh eligibility, Current→vendor0, Admitted→one request, Blocked→vendor0. Before H ACTIVE it defers with admission0. Two eligible ensures are ordered by holder atomic state; pending gives no second vendor call, success races yield Blocked or Current, confirmed failure may allow a distinct new request, uncertainty never allows one.

## 6. Process settlement and original-A delivery — questions11–25,28,34–35

| Schedule / result | Process truth | A effect rule |
| --- | --- | --- |
| Completion before invocation return | SUCCESS/FAILURE stages only; holder remains pending | No success/failure UI/O/view from candidate |
| Candidate + normal return | recordReturned may commit exact success L or confirmed failure | Interpret only winning accepted report outside catch; fresh original delivery required |
| Candidate + thrown expression | recordThrown makes exact request UNCERTAIN if accepted | No candidate-success delivery or failure retry |
| Return first | RETURNED_WAITING/pending | No readiness; no timeout-based retry |
| Callback after return | Port commits directly on whichever thread delivers it | Process commit does not wait for runOnUiThread; selected callback does not post UI |
| Confirmed success | Only actual accepted completeSuccess returns newly issued exact L | Fresh holder.matchesCurrent(L) at use; no Boolean authority |
| Confirmed failure | Exact request closes, no current L for that interval | Later independent ensure may retry; stale failure UI denied; no physical drain/idle claim |
| UNCERTAIN | Absorbing holder blocker, no current L/retry | No holder replacement, recreation escape, false-Boolean workaround or reset |
| Duplicate/late contradiction | Existing S diagnostic-only policy unchanged | No new success L, no rollback/reinitialization/fabricated uncertainty |
| A destroyed before callback | Exact process event still settles, success can publish L | A UI/O/view0; A death is not uncertainty/cancellation |
| A destroyed, B exists | Same process publication | B not discovered or notified by A closure; B owns later ensure/attachment |
| View construction/installation fails after success | L remains valid unless independently invalidated | Separate attachment failure, no SDK completeFailure/uncertainty |

Process methods are thread-safe local reduction. Product admission and A delivery stay confined to the original main lane. No assertion about vendor callback lane. Main-lane confinement does not replace holder atomicity against worker publication.

A-local success/failure presentation needs a fresh exact local interval even when H reference is unchanged: R1 fails → its UI delivery is delayed → same A initiates new ensure or setup → old R1 error must not overwrite it. The token in §10 is local freshness only; it is not raw process R, process result authentication or a retry permit. Every accepted new original-A ensure/presentation request supersedes the prior token; lifecycle start/resume preparation/pause/stop/destroy and actual attachment/presentation supersession invalidate it before external work. Resuming the same H cannot revive it. Delayed cleanup must retire only its exact token.

At actual delivery: resolve weak original A/O, verify fixed F/X/H association and actual original main lane, reject inherited exact O monitor, match exact local interval, require fresh host-only H CURRENT, and on success require exact holder.matchesCurrent(L). Recheck after each external seam. No current/latest Activity fallback. Trusted report provenance is from the fixed invocation path, not a caller-created EventResult data object. Local token alone certifies none of H/L/lane/report truth.

**O.onSdkReinitialized placement:** only after accepted process success and eligible original-A delivery. Repeat no-O monitor rejection before host-only H.effectAtDelivery; on the confined main lane, after CURRENT and L/local checks, invoke only exact O_A.onSdkReinitialized contiguously with no external seam. H check returns before O synchronization; this is D182's sequential H-gate→O mutation, **not a nonexistent H mutation API or an H lock spanning SDK/UI work**. Every H transition still follows D280 caller gates/H→O lock order. If off-lane H writers exist, this check→mutation composition is not approved. O method1873–1882 is bounded local authority/continuity invalidation; no process L publication inside it. Mutation failure denies remaining effects, never retracts L.

A Current(L) ensure is not a fresh SDK success event: do not replay onSdkReinitialized on every Current call or clear a healthy ongoing O interval merely because a Boolean was false. B's fresh O and its own downstream attachment path are separate. Real explicit reinit, if ever approved, must retire old authority before invocation; a later O notification cannot replace that retirement.

**runOnUiThread split:** remove its role as process-settlement container in future wiring. A synchronous winning return report can lead to separate original-main delivery; any optional marshaling is outside the vendor expression/catch and core locks, carries only weak exact original custody and local identity, and is untrusted until checked at execution. An already-current A may proceed on its actual main lane after equivalent checks. No queue is process authority.

For asynchronous completion, current accepted P contract deliberately discards the port report in the minimal vendor closure. Later eligible ensure sees Current after success; confirmed failure can be retried without promising immediate failure text. We do not use inspect polling, retained raw errors, a process callback queue or a new notifier. Therefore immediate asynchronous success/failure UI is **not** a delivered feature of this design. A separately reviewed notification path would be needed before promising that behavior; it is not bundled into the one successor.

sdkInitialized may survive only as derived display/cache diagnostic. It must cease being the process-init guard, SDK lifecycle authority or readiness permission. Eventual migration must cover all listed reads and use the appropriate exact L plus original lifecycle/attachment evidence; deleting it now is out of scope. A local mirror is never a replacement for fresh predicates.

No new process request/Activity/lineage registry, scalar request ID, latest Activity, reset or process authoritative callback queue required.

## 7. Explicit reinit and downstream boundaries — questions26–31

**Current explicit reinit: BLOCKED / NOT AUTHORIZED.** Ordinary ensure supports first init, confirmed-failure retry, and healthy-L reuse only. L.admitInit remains unchanged as a distinct invalidating primitive for a separately reviewed future action; P exposes no reinit route.

Minimum eventual order, conditional rather than activation approval:
1. Complete all local prechecks/arguments and establish explicit reviewed reinit authority, original lane/custody/H and no inherited O monitor.
2. Exact invalidating admitInit atomically makes old L unusable. Refusal means vendor0.
3. Establish all required local denial/retirement before external work: C PREPARED disarm and exact no-entry cleanup obligations; C CONSUMED never FREE; E loss/revoke; endpoint/raw-capsule retirement; V current/pending retirement and original pair loss. UNKNOWN_BASELINE remains unknown.
4. No external seam may expose partially retired authority. Any required external cleanup needs its own proven exact contract, after logical denial and outside locks.
5. Only after required retirement/cleanup and reviewed invocation custody can vendor reinit occur. If cleanup proof is absent, vendor reinit0; do not build it through a no-op callback or falsely restore old L.
6. Completion still publishes process L independently of A; original-A delivery cannot retarget B or undo L on A death.

This freezes minimum ordering, not a complete C/E/V cleanup implementation or an active-reinit adapter. Existing P is not repurposed to admit explicit invalidation.

**V dependency:** no V commit until exact current L exists and matchesCurrent, exact original H/currentness and A attachment interval hold, physical KNNaviView installation is proved, and final freshness succeeds. D193/D194 govern non-reentrant physical mutation, pending-attempt checks after external seams and final private raw/token pairing. Existing dormant M begin/finish helpers are not proof that raw attach2456 obeys that contract. D281 does not close V placement or implement V. Current success→attach is not authoritative future order.

A physical attachment failure never calls SDK completeFailure/markUncertain. V is a physical interval claim, not map health or guidance readiness; ignored map-resume errors cannot be upgraded to resume success. L remains historical process success independent of failed view creation.

**Lifecycle forwarding:** eventually the four SDK lifecycle calls need fresh exact process L and correct original H/lifecycle placement, not sdkInitialized alone. Pause/stop cleanup is not gated by a blanket ACTIVE requirement after H was intentionally inactivated. Old A must not background a newer B by latest-host lookup. Exact late-initialization catch-up/vendor ordering is not designed here and remains a downstream product gate. D277's Activity-only activation is used solely to avoid an invented init/H cycle, not as SDK readiness.

## 8. Question disposition index

| Questions | Frozen answer / section |
| --- | --- |
|1–2|YES canonical X.lineageHolder; same X for H and L; §4|
|3|Pure process core/settlement no H prerequisite; selected Android entry requires ACTIVE/CURRENT; no inactive admission; §4|
|4–5|Local checks before admission; final rechecks; exactly one atomic ensure; §§4–5|
|6–8|Current vendor0; recreated B same holder; one Admitted private custody; §5|
|9–10|close only PRE_ENTRY/proven no escape; open immediately before trivial capture/vendor; §5|
|11–15|Port-only capture, staging, returned outside catch, thrown uncertainty, later callback settlement; §§5–6|
|16–18|Winning exact L only, confirmed failure may later retry, absorbing uncertainty; §6|
|19–24|Original local identity plus H/L/lane; no O from reducer; no runOnUiThread dependence; A death/retarget/stale failure rules; §6|
|25|Boolean only derived diagnostic after complete consumer migration; §6|
|26–28|Explicit reinit unauthorized; minimum retirement order; separate process/A completion; §7|
|29–31|L before physical V, view failure does not poison L, lifecycle forwarding remains separate; §7|
|32–35|Canonical permission retry, atomic overlap control, process threads vs A lane, no new process registry; §§5–6|
|36|Fresh47-source inventory; §3|
|37|No concrete existing L/S/P defect found in supported contract; no reopening/repair; §9|
|38|Exactly one dormant original-A presentation freshness implementation; §10|

## 9. Existing core status and evidence limits

Current L67–79 is outstanding-first atomic selection with no healthy-lineage clearing. L82–109 exact success/failure/uncertainty and123–124 pending identity are unchanged semantics. S40–120 stages and serializes through actual holder commit, keeps returned/throw classification and diagnostic-only late contradictions. P18–23 maps directly; P48–66 arbitrates close/open; P74–91 directly delegates the same S. No new concrete supported-domain defect is established by this placement review. D184/D188/D191 bounded independent closures remain; do not reopen them to add host callbacks, a pending getter or a second state machine.

Source control flow is evidence, not new execution. Existing historical CI reports are inherited only; no fresh focused test, build, CI log retrieval or run is claimed. No vendor callback timing, exactly-once, device behavior, physical drain or actual Android lane is proved. Custody uniqueness and lane/lock/physical placement require future real caller evidence. Existing product behavior remains raw and unmediated.

## 10. Exactly one smallest implementation contract

Select candidate A, narrowed to **dormant original-A SDK-init presentation interval custody + deterministic tests only**. This supplies D182 §7's missing same-A supersession fact without designing a second process adapter or a notifier. Suggested new source/test names:
- action/LegacySdkInitPresentationCustody.kt
- matching src/test/.../action/LegacySdkInitPresentationCustodyTest.kt

Frozen minimal contract for that later implementation:

1. Internal final class with private constructor and trusted static/nested factory `bindOriginal(custody: LegacyActivityHostCustody, originalHost: Any, originalOwner: Any)`. Store fixed custody (hence same X/H), weak original host/O, one private monitor and at most one nullable current Attempt. No new H attachment or process owner/holder construction. Factory association is a trusted exact-original placement premise, not authenticated solely by Any arguments.
2. Nested non-inner final opaque Attempt with private constructor and narrowly internal issuance helper; it retains only its issuing presentation custody. Exact reference identity, no scalar, serialization, raw R/S/Invocation/L/result or error. Token's transitive host/O retention remains weak through custody/F/H. No process registry.
3. `begin(): Attempt?`: under the local monitor, if either weak original is absent, retire current and return null; otherwise allocate fresh token, replace current and return it. This supersedes any previous presentation only; holder/H/O effects0. No promise that begin authenticates real main lane, H ACTIVE, permission or process admission.
4. `matches(attempt, expectedCustody, originalHost, originalOwner): Boolean`: under local monitor require issuer===this, current===attempt, expectedCustody===fixed custody, and both weak originals nonnull and === supplied originals. No external method/equality callback, H/L query or other lock. Pure snapshot, never delivery or process authority.
5. `retireExact(attempt): Boolean`: clear only exact current/issuer; stale/foreign/duplicate false with mutation0. Delayed failure/cleanup cannot retire a successor.
6. `invalidateOriginalInterval(): Boolean`: trusted fresh original-lane owner event only; clear current, report whether one existed. Not for delayed callbacks. No destroyed/active/result/success ledger. Destroy permanently prevents new product begin through F/H and trusted lifecycle placement, not a duplicate destroyed state in this core.
7. No stored function/WeakReference-to-callback, scheduler/queue, raw Activity/Context/vendor/error, admission/settlement method, automatic result delivery, O mutation or H transition. Method references are not stored. Monitor contains local weak/reference work only, with no nested F/H/L/O lock. Constant size; fatal allocation no transactional recovery.
8. Future integration creates one such object for A's fixed F. After fresh local/H entry checks and before each chosen ensure/presentation request, begin a fresh local interval. Same-A newer requests invalidate older reports even if the process request is still pending. Blocked new request must not borrow the older token. R custody remains wholly in P.
9. Lifecycle entry invalidates local presentation before its external work; superseding attachment/presentation does likewise. Own accepted success can carry its exact interval through one synchronous checked delivery sequence; eventual attachment supersession ends it. After each external step recheck local token/H/L. An old interval never becomes valid again after invalidate/begin.
10. This core provides **freshness only**, not at-most-once delivery or an accepted-result receipt. Same valid token may match repeatedly. Actual winning report is consumed by its one trusted delivery path; no new delivery entry API or duplicate O notification is granted by matching. D190's port-only callback is unchanged.

Future deterministic obligations, grouped (not predicted @Test count):
- One fixed F/X/H relation; no reattach/new L; isolated realm only.
- Fresh begin/match, exact non-scalar identity; second begin stales first.
- Wrong custody/host/O/issuer and foreign token refuse without mutating rightful state.
- retireExact old after newer begin cannot clear newer; exact retire once; duplicate inert.
- invalidate clears, repeated empty false; later fresh begin creates new identity, old never revives.
- Simulated lifecycle pause/resume with the same H cannot revive old presentation; destroy integration predicate refuses new product use.
- Deterministic weak-slot clearing (test-only reflection of weak references if necessary, no GC timing) denies match/begin; no new test hooks.
- A/B share process X/L but tokens and weak original references remain separate; no retarget.
- Real unchanged P/S process completion after local invalidation still publishes L; rejected presentation leaves L current. Local core never receives Invocation/CompletionPort.
- Model old failure R1 report delayed, newer A presentation begun: old match false and stale retire leaves successor intact.
- Source/reflection verifies exact bounded graph, no stored lambda/strong host/raw SDK/process mutation/registry. No caller callback runs under local monitor.
- Tests must explicitly qualify fake lane/H/presentation behavior; no Android/SDK/device evidence. If races are added, account every attempt/result/failure and termination with bounded joins, no sleeps.

Do not implement a process adapter, notifier or full MainActivity wiring in this successor. Existing F/H/L/S/P/V sources/tests remain unchanged. This new local token is a prerequisite, not production activation permission.

## 11. Preservation, documentation and STOP

Preserved: D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; strict one-escape insufficient for final V1.

D281 changes only this new audit and newest prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical content including D182–D280 remains preserved. Source/test/Gradle/Manifest/workflow changes0. Test/build/CI run or rerun/vendor/native/provider/device execution0. Commit uses [skip ci]; exact four-file scope and final remote main verified at closeout.

Exactly one NEXT EXACT TASK:

**GPT-6 Sol / Medium — DORMANT ORIGINAL-A SDK-INIT PRESENTATION INTERVAL CUSTODY CORE + DETERMINISTIC TESTS ONLY**

Scope is §10 only. No live SDK initialization, H lifecycle wiring, V physical placement, sdkInitialized migration, startup issuer, C.prepare, delegates, enterInit, NEW or activation. Successor NOT STARTED. STOP.
