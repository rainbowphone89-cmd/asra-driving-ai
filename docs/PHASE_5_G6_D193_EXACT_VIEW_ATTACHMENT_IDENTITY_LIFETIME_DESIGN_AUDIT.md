# D193 — Exact view-attachment identity / lifetime design audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict, input and evidence boundary

**Verdict A. Concrete remaining V-identity design blocker NO within the explicit trusted placement and non-reentrant main-lane mutation contract below.** Select a dormant, pure Kotlin/JVM attachment identity core. This freezes an implementable local contract refining D179; it does not implement V, repair MainActivity, prove physical attachment, or approve product wiring. Current raw-view evidence defect remains in source.

First remote main matched `500d5fac3e1fa807e5a5161c55175dca90e4e255`. Fresh commit-parent reads verify:
`40c1e34a3752fb94862be3270dc61159ce8e695a → ad4c223fa4ffdfa2ca926aad58ad8ee11ec2b627 → 500d5fac3e1fa807e5a5161c55175dca90e4e255`.
D191 closeout and D192 each change exactly four docs. D192's four are its audit, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Recursive input tree is untruncated, has no AGENTS.md, and contains38 main Kotlin/31 test-source files. Mandatory current documents and H/L/C/E/M/A were read in the requested order, followed by source inventory and supporting root retention inspection. Historical sections remain historical; no completed process-init audit is repeated.

Anchors refer to this immutable input: M=MainActivity.kt, A=KNApplication.kt; H=action/LegacyHostGeneration.kt; L=action/LegacySdkLineageHolder.kt; C=action/LegacyGuidanceOwnership.kt; E=action/LegacyGuidanceDelegateEpoch.kt, beneath app/android/app/src/main/kotlin/com/rainbowphone89/asra/. Proposed V APIs below do not yet exist. Android parent/lane semantics below are explicit future-adapter assumptions, not new runtime or official-document verification. No SDK, device, test, build or CI execution.

## 2. Fresh source findings and actual defect

M158 declares mutable nullable KNNaviView. M1122–1124 constructs/configures a local view;1125 assigns naviView before1126 removeAllViews and1127 addView. M1128 wraps map.onResume in runCatching. Catch1132–1138 shows a placeholder. Placeholder1142–1151 constructs TextView, removes canvas children1149 and adds placeholder1150, without clearing naviView. These are the only two canvas removeAllViews sites and the only naviView assignment beyond its declaration.

**Source-permitted defect:** field assignment succeeds → add fails, or later placeholder removes the view → naviView still references a failed/removed object → non-null/equality-only use passes. No device reproduction is claimed. This is an existing integration evidence gap, not a D191 core defect. D193 design addresses future authority; source remains unchanged.

Lifecycle M206/220/236/252/267 uses observation discontinuity and SDK effects; resume227–228 and pause240–241 use the raw field directly. Destroy267–282 clears speech/TTS resources but does not clear naviView. Shell284–291 creates canvasHost and immediately calls placeholder. Init call sites199/1156/1192, init1092, success1112–1114 remain unmediated. A8–16 installs/terminates SDK and has no Holder/V owner.

Other direct reads: recenter1235–1244; readiness1250; preparation gates1746,2219,2505; cancel2963–2983; search2996; guidance capture3133/guard3135; all17 callback forward/query sites3294–3456. No other detach API was found in the main Kotlin inventory. Reset2986–2992 changes presentation only; cancel return does not prove view detach, SDK idle or root settlement.

Route seam: scalar launch3153; factory3171 and bind3192; route3197/main delivery3201/scalar guard3202; sharedGuidance3217; six direct Activity setters3227–3232; NEW3255/INIT3261. No exact H/L/V tuple currently exists there. C.VIEW_ATTACHMENT is only a realm role marker, not an installed-view issuer.

## 3. Selected owner, representation and exact API

Future source file:
`app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyViewAttachmentIdentity.kt`.
Class: **internal class LegacyViewAttachmentIdentity**. Future fake test: matching LegacyViewAttachmentIdentityTest.kt under test/action. Identity names the narrow fact issued; this is not a UI lifetime manager or process registry.

One fixed V core per original Activity A attachment domain, created/owned privately by that A in a later integration. New A gets new V. No companion singleton, cross-A transfer, replaceOwner or global token map. V does not retain or discover A. H remains host/lifecycle authority, L's issuer remains process-lineage authority. One core per A is a trusted placement precondition: a second V for the same live domain could bypass mutual exclusion and is forbidden by future source placement.

Select **opaque Attempt protocol YES**. Direct mint after arbitrary work lacks a preparation identity against which stale/reentrant completion can be refused. Attempt records a particular install/rebind proposal; it confers no current attachment authority. A Token is issued once only by committing that exact still-pending proposal. Same raw object or same H/L can never recreate an old Token.

Exact bounded representation:
- V fields: one private lock; nullable pending: Attempt; nullable current: Token. Invariant: never both non-null.
- IDLE = both null; PENDING = exact pending only; ATTACHED = exact current only. No separate phase field needed.
- Nested non-inner final Attempt and Token each retain exactly owner V, host H, lineage L as immutable typed references. No raw view, attempt history, scalar, Boolean validity field, callback, error or Activity. Token copies H/L from its successful Attempt; it need not retain the Attempt. The unique commit transition supplies one-to-one attempt provenance.
- Private constructors with narrowly internal fixed issue helpers, following existing token conventions. Helpers construct only; no user code. Normal issuance sites are beginAttachment and commitAttached only. Forging a same-module object cannot pass exact pending/current checks. No public arbitrary pairing constructor, copy/data-class reconstruction or mutable token fields.
- Identity comparison is always ===. No equals/hash/identityHashCode as authority.

Freeze operational API and results (all effectively internal via enclosing class):

| API | Result and exact meaning |
|---|---|
| beginAttachment(host: LegacyHostGeneration, lineage: LegacySdkLineageHolder.Lineage): BeginResult | sealed Begun(val attempt: Attempt) or singleton Blocked |
| matchesPending(attempt: Attempt, host: H, lineage: L): Boolean | exact owner + pending reference + exact stored H/L; local identity only |
| commitAttached(attempt: Attempt): CommitResult | sealed Attached(val token: Token) or singleton Refused |
| abort(attempt: Attempt): AbortResult | enum ABORTED / REFUSED |
| currentToken(): Token? | exact current snapshot; null explicitly means no current token |
| matchesCurrent(token: Token, host: H, lineage: L): Boolean | exact owner + current reference + exact stored H/L; no H/L query |
| retireExact(token: Token): RetireResult | enum RETIRED / REFUSED |
| invalidateOwnerInterval(): InvalidateResult | enum INVALIDATED / ALREADY_EMPTY |

H/L in this table abbreviate the typed classes, not Any or new type aliases. Sealed result bases have private constructors; payload subclasses have trusted internal constructors and immutable payloads, singleton refusals have none. Token/Attempt expose at most fixed internal identity predicates needed by V, not raw H/Holder operational getters. Predicates compare stored references only. No diagnostic API is needed. Nullable currentToken is an unambiguous absence query; mutations use disjoint results. No overload ignoring H/L on matchesCurrent is selected.

**matchesPending is necessary for composition:** after an external constructor/remove/add/parent-read seam, the caller must know that its exact attempt survived before doing the next raw mutation. Checking only H/L can miss a placeholder invalidation with unchanged H/L. It is still a snapshot, not a physical-install lease.

No forceCurrent/restore/revive/reuse/adoptView/setToken, clear-by-scalar, attempt supersession, reset, close-destroy ledger, replacement issuer, function-taking method, listener or automatic retry. Destroy is enforced by H loss, V invalidation and trusted no-new-begin placement; V does not duplicate H's permanent destroyed state.

## 4. State transitions, linearization and limitations

Every API above enters the same private V lock and completes there. Only fixed allocation, reference comparisons and local state reads/writes occur inside. Construct accepted payload/result before publishing the new state; no external operation or partially returned object. Resource/VM failure has no rollback/retry guarantee; ordinary known UI failures use abort.

| Operation / input state | Exact transition |
|---|---|
| begin from IDLE | Allocate fresh Attempt(this,H,L) and Begun; publish pending; current stays null. |
| begin from ATTACHED(T1) | Allocate fresh Attempt/result; atomically clear current T1 and publish pending. T1 is permanently stale before caller can perform any external removal. |
| begin from PENDING(P1) | Blocked, no allocation/publication/retirement; P1 unchanged, regardless of proposed H/L. |
| commit exact P1 | Allocate fresh Token(this,P1.H,P1.L) and Attached; atomically clear pending and publish current Token. |
| commit foreign/stale/duplicate Attempt | Refused, no mutation. Cannot infer success from matching H/L alone. |
| abort exact P1 | Clear pending to IDLE, ABORTED, token0. |
| abort foreign/stale/duplicate | REFUSED, no mutation of newer pending/current. |
| retireExact exact current T1 | Clear current, RETIRED. Never targets pending. |
| retireExact old/foreign/missing T1 | REFUSED, no mutation. In particular it cannot cancel a replacement pending attempt. |
| invalidateOwnerInterval in PENDING or ATTACHED | Clear both fields, INVALIDATED. Previously pending commit must refuse; no current or reusable pending identity remains. |
| invalidateOwnerInterval in IDLE | ALREADY_EMPTY, no mutation. |

Begin does not authenticate actual H currentness or L issuer freshness. A dishonest/misplaced caller can report an installation that never occurred; the core cannot observe Android. Trusted assembler proves the physical and fresh external facts (§5). This is reported-evidence identity, not an unforgeable UI capability.

retireExact is the only token-scoped delayed cleanup route. A stale delayed event must never call unconditional invalidateOwnerInterval on the current owner or mutate the current canvas. That method is reserved for a fresh synchronous, serialized owner-level removal/lifecycle/lineage decision, not a captured old failure. Pending-scoped failure uses abort(exact Attempt). A stale abort/refused commit is not permission to show a placeholder over a newer attachment.

All old identity loss is irreversible: there is no operation accepting an old Token to publish current, and committing an Attempt removes it. Later begin always allocates a distinct Attempt and commit a distinct Token. No history is required to reject old handles; absence of the exact current reference suffices.

## 5. Raw pairing, install proof and mandatory reentrancy discipline

**Pairing truth lives privately in original A's later adapter**, conceptually one immutable slot (exact raw view, exact Token), alongside naviView. Raw view is outside V. Only the reviewed install/rebind path may populate that slot using the just-returned Token and its local view. Clear the slot before replacement/loss. No public arbitrary pair factory, global Token→View map or “find current view” substitution. Endpoint capsule later captures both exact values from this slot.

Private pairing, exact V currentness and current naviView equality are separate requirements. A correct token with substituted raw view refuses, and identical raw references without a current paired token refuse. H/L and launch/E/guidance facts are also independent. SDK objects never cross into V merely as Any.

### 5.1 External mutation exclusion is required even on main

**Select a private A-local main-lane uiMutationInProgress guard**, held from before begin/removal preparation through all raw effects, local cleanup and final publication, released in finally after the outer mutating path has no remaining raw effects. It is a bounded non-reentrancy flag, never attachment authority; false does not authorize a view. It lives only in future product adapter/test fixture, not V, and adds no lock or callback API to V.

Every attach, rebind, replacement, placeholder/catch physical mutation and explicit detach path participates. A nested physical operation sees busy and refuses without constructing/removing/adding/publishing, waiting, posting, queuing or clearing the guard. A nested lifecycle/lineage/owner retirement still immediately invalidates V and clears the private token slot, even while busy; **logical refusal must not wait for physical cleanup**. Such a nested loss performs no competing raw install/removal in this segment. Remaining raw reference can be cleared as a local assignment; physical cleanup is only separately authorized.

Why the flag is not optional: P1 is installing → reentrant owner invalidation clears pending → core is IDLE → nested begin P2 could otherwise succeed → nested add V2 → outer add V1 returns and overwrites canvas. Exact old commit refusal alone prevents T1 publication but cannot undo damage to V2. Rejecting only a second begin while PENDING misses this schedule. The A guard excludes P2 until P1's entire external stack/cleanup has finished. No cancelled-pending tombstone, wait or Android state is added to the pure identity core.

A nested ordinary begin without loss leaves P1 pending and is also Blocked by core. If an unsupported worker races mutations, core still linearizes identity state but does not serialize UI. All product writers must obey the main-lane guard. Missing confinement is a future integration failure, not permission to weaken this contract.

### 5.2 Accepted physical installation sequence

Future trusted main-lane adapter, outside all core locks:
1. Refuse destroyed/ineligible original A, missing H/current L, wrong lane, or busy. Claim A's mutation guard. Complete local argument preparation as appropriate.
2. Publish applicable old E loss/revocation and retire old endpoint per D179, without an external seam. beginAttachment(exact H,L) must return Begun; it retires old V atomically. Clear old private pair. On Blocked do no raw work.
3. Construct/configure the new view only in a local. This is external and may reenter. After every external seam check exact matchesPending(P,H,L), fresh original H and issuing Holder.matchesCurrent(L), plus local host eligibility; stop on any refusal.
4. Before canvas removal, clear naviView and private pair. Old authority is already gone. Remove old canvas content; recheck P/H/L after normal return before the next effect.
5. Add the exact local view to the exact original canvas. Normal add return alone is not sufficient if a nested loss/removal happened. Verify the same P/H/L and the physical parent evidence described below.
6. Only after add returned and physical presence/freshness succeeded assign naviView = local view. In one main-lane segment with no external call/post/log/yield, recheck local exact pending and completed H/L facts, call commitAttached(P), and publish private pair(view, returned Token). No user-code allocation/constructor is allowed in pair publication. On refusal publish no pair, clear the attempt-owned raw field, and stop.
7. Release guard only after any selected postcommit work/cleanup completes. Later uses independently recheck pair/V/raw/H/L. Any external work after commit, including map resume, can reenter loss; recheck before remaining effects and clear/revoke on loss.

All H/Holder calls complete before entering V; no nested cross-core lock. Final parent getter is an external Android read for this design: recheck pending/H/L after it; the final identity/publication segment contains no external Android operation. The raw evidence assumption is that on the confined main lane, all app attach/remove writers participate, and view.parent === exact canvasHost represents that view's current direct canvas membership. No child-count inference, no claim about window attachment/visibility/rendering or hidden vendor detach. A future adapter must establish this assumption for its concrete hierarchy; otherwise refuse rebind/commit. No Android import is required by the dormant core.

An add operation that reenters loss may finish mutating the canvas after loss. That already executing external call cannot be rolled back by V. Pending recheck prevents publication and the guard prevents a newer app attachment from being damaged. Fail-closed cleanup may remove the known partial view only while the same guard still owns the raw segment and current host/lane allows that cleanup. If cleanup cannot safely run, leave physically present but non-authoritative; never mint a Token to describe uncertainty away.

### 5.3 Success scope and failure

**Select A: successful physical canvas add/presence + field publication; map.onResume is NOT a token prerequisite.** The token means an exact attachment identity, not map health, SDK readiness, started guidance, or rendered pixels. Add succeeds + map resume fails can leave a valid attachment Token if the physical pair, H/L and owner interval remain current and no removal/failure policy retires it. No SDK getter is authorized by this fact alone. Any policy that reacts by showing a placeholder must retire before removal; it cannot retain the token.

Keep install preparation/add/commit failure handling separate from postcommit map/UI/log exceptions. Do not classify a later UI error as an uncommitted attempt and call abort expecting it to remove a committed Token. Postcommit rollback targets retireExact(T) or a fresh owner-level removal decision. Never apply stale catch cleanup to a newer interval.

Before-commit known local failure: abort(exact P) (or whole-interval invalidation that already closed P), clear private pair/attempt-owned raw field, keep old Token stale. Perform placeholder cleanup, if eligible, while the same non-reentrant guard remains held; it invalidates current/pending before any remove and uses no nested acquisition. If loss already invalidated P, abort REFUSED is harmless and no Token is issued. Even a cleanup throw leaves no attachment authority. Release guard only at final unwind; later independent retry obtains a fresh P/T. This is local install failure, not process SDK UNCERTAIN; do not poison L or reopen process initialization.

## 6. Retirement, lifecycle rebind and lineage ordering

**Physical removal:** retire/invalidate V and endpoint/E as applicable, clear private pair and naviView before removeAllViews or equivalent. Placeholder paths obey this even when no V exists. Raw object cleanup and actual canvas success are separate from logical retirement. Failure to remove never restores authority.

**Logical host loss:** on the serialized main-lane authority segment, publish E loss/revoke first, perform exact H markInactive/invalidate (its deterministic O clear only), then invalidateOwnerInterval and clear private pair; complete these before any external SDK/view/audio/super lifecycle seam. Handle refused/failed H clear by retaining denial and still invalidating V. Calls are sequential, not nested; no external callback between them. D179 endpoint/proxy detachment rules remain. If V is pending, clear it immediately; old completion cannot commit even if the same H later becomes active again.

H source matters: markInactive does not allocate a new H, and markActive may reactivate the SAME H object. H references therefore identify the host generation but do not encode every active subinterval. **H1→H2 below denotes eligibility intervals; H1 === H2 may hold.** V retirement plus fresh Attempt/Token supplies the attachment interval distinction without inventing a new H API, reading private completedClear, or requiring a new scalar. Fresh H CURRENT is always checked outside V. Old launch claims/epochs never revive when H becomes active.

**Resume/rebind same raw view allowed conditionally for attachment identity only:** after fresh eligible H activation and fresh current L, with A's mutation guard held, capture exact naviView and exact canvas; start a NEW Attempt. Prove naviView === captured view and view.parent === that canvas on main, recheck pending/H/L after the getter, then commit and publish a NEW private pair with no external seam. No new KNNaviView construction or remove/add is required if this physical evidence is trustworthy. Missing/mismatching parent, null raw field, changed H/L, pending refusal, failed read or destroyed host means no token; later eligible physical attach is separate. This does not approve SDK-level reuse of an old guidance-bound view, C reuse, a new endpoint after CONSUMED, or a new start. D163/D167/D179 restrictions continue to veto those independently.

Same raw object physically detached and readded: retire before detach, clear pair/raw field, new begin/add/publication/commit, distinct Token. A raw reference retained elsewhere cannot revive T1. A subsequent L2 also cannot relabel a V created under L1 as vendor-compatible merely because its parent matches; V only records a caller-proven eligible attachment. Cross-lineage raw-object reuse needs separate vendor/product evidence and is not approved here.

**Lineage ordering:** D191 ordinary ensure preserves healthy L and supports first-init/confirmed-failure retry, not active reinit. For a separately authorized future invalidating path only: exact Holder admission makes L1 unavailable → local C lineage loss/disarm and E loss/revoke → endpoint and V current/pending invalidation/private pair clear → required reviewed cleanup/entry conditions → external vendor init. All authority transitions occur on main with no external seam before denial is established; E refusal precedes external delegate/view operations. No Holder→V callback, V→Holder query, automatic reinit or live init permission. Holder completion may publish L2 off-main as accepted process evidence, but attachment issuance still needs a new main-lane proof/Attempt/Token. V loss never gates/discards process settlement.

**Destroy:** exact H permanent loss/release per its established contract, E/endpoint refusal and V invalidate current/pending before external destruction effects. Clear private pair and naviView to release A-owned raw attachment references; no physical detach success/SDK drain is inferred. If an outer install is reentrantly invalidated, its later commit refuses and the guard permits no replacement until it unwinds. No new begin on destroyed A; new A has a different core and rejects old tokens. A delayed stale cleanup uses exact handles and cannot unconditionally invalidate new A or a newer interval.

## 7. Concurrency proof, lock graph and retention

| Adversarial order | Accepted identity outcomes |
|---|---|
| Two begins, initially idle and no intervening completion | One Begun, one Blocked; same for concurrent replacements from one ATTACHED state. |
| commit / abort same P | First lock winner succeeds; other REFUSED. Exactly one accepted path. |
| invalidate / commit P | Invalidate first: commit Refused. Commit first: Token may be returned, then invalidation clears it; returned snapshot is stale. It is WRONG to demand only one successful API result in this sequentially valid order. Final state after both is IDLE absent a separate later begin. |
| retireExact old T / replacement P | If replacement already began, old retire REFUSED and P survives. Owner-level loss must instead invalidateOwnerInterval. |
| abort old P1 / new P2 or T2 | Old abort REFUSED, no mutation. Old commit likewise refused. |
| snapshot / retirement | Snapshot may be null or old T; after retirement matchesCurrent(T,H,L) false. No lease. |
| duplicate retirement | First exact retirement succeeds, later refuses; repeated owner invalidation ALREADY_EMPTY until a separate new begin/commit. |
| pending invalidated during raw external call | Immediate no current/pending; outer commit refuses. A guard, not this state machine, blocks nested raw mutation until outer unwind. |

One private V lock, no outgoing nested H/Holder/C/E/O/F/endpoint edge. No Activity, SDK, Android, logging, IO, callback, lambda, wait or post under lock. Internal token predicates are fixed local reference reads, not overridable/external methods. Future adapter completes calls individually and must not enter V while holding another core monitor. Core methods are thread-safe; actual UI/attachment/retirement/issuance product actions are main-only. Off-main core tests do not authorize off-main app effects.

Retention:
- A → V and its private raw pair (future placement).
- V → at most one pending Attempt OR current Token, plus lock.
- Attempt/Token → exact owner V + typed H + typed L; no link to each other or raw view.
- H → ProcessOwner (no registry), weak host and weak O, bounded claim/clear/identity/state. H can temporarily retain its current LaunchClaim→LegacyRoot; inspected root retains independent process/epoch markers and kind, not coordinator or raw payload. H's mutation functions are call parameters and are not stored.
- L → issuing Holder → bounded current Lineage/outstanding Request/lock/phase; no host/SDK graph.
Thus typed references retain SDK-free identity state and weak-reference wrappers, **not strong A/O/View/guidance/trip/Context/endpoint/proxy/callback graphs** under the inspected definitions and trusted marker construction. H is not literally an empty marker; retaining it can retain its current SDK-free claim. Do not claim zero transitive retention.
- Caller-retained stale Token can retain owner V and its one newer identity through the owner back-reference. V itself keeps no stale list/history. Per-core state is constant-size; arbitrary external retention of many stale handles is not bounded by this design.

No registry, map/list/history, raw capsule duplication or global authority. Private pairing is a source-placement trust boundary, not cryptographic protection from same-module misuse. Unconditional owner invalidation from a delayed stale event, unmediated canvas writers, or caller commit without physical proof are outside the accepted protocol and must be rejected in later placement review.

## 8. Future consumers and precise migration seams

Final route-success assembler at M3201–3226 must use captured exact V + paired raw view, original H/root/claim and L/issuer, preserving the earlier preparation tuple. Before endpoint/proxy construction: exact private pair still same; matchesCurrent(V,H,L); naviView === captured view; fresh H/root/claim and Holder.matchesCurrent(L); independent trip/guidance/C/E/mode guards. Missing or mismatched evidence means no endpoint/proxy, never an arbitrary replacement/current-view fallback. Recheck after external sharedGuidance/read seams. No endpoint is implemented here.

Callback delivery adds V exact-current and private raw pair equality to D179's original A/H/L/guidance/E fences before SDK getter/effect and after each external seam. Token alone never authorizes reads, UI, voice, forwarding, C FREE, root settlement, B permit/readiness or SDK drain. Proxy/endpoint retention/family implementation remains deferred, unchanged.

| Current M site | Required later placement, not edits now |
|---|---|
|158,284–291|One private A-owned V and pair; guard all canvas mutations from initial shell placeholder onward. Initial placeholder requires no H/L/token issuance.|
|199,1073–1117,1156,1192|Preserve separate process-init mediation; fresh host/L delivery before attachment; no Boolean-to-token mint. Any authorized invalidation retires V before external init.|
|1120–1131|Guard, old E/endpoint loss, begin replacement, local construction, retire-before-remove, add/presence, delayed raw publication, exact commit/pair.|
|1132–1138|Exact attempt failure cleanup; no stale catch clearing newer pair; postcommit failures target exact Token, not abort(P).|
|1142–1151 and callers202/291/1078/1085/1090/1110/1138|Fresh owner-level placeholder invalidation before remove, raw/pair clear; nested physical change blocked. No active V for placeholder.|
|206–282|Main-lane H/V/E loss before external lifecycle effects, fresh activation/rebind only after eligibility; pause240 and resume227 cannot use raw field as authority. Cleanup after H loss uses separately authorized exact cleanup, not a false CURRENT claim.|
|267–282|Destroy invalidates pending/current and clears pair/raw reference; old completion/endpoint remains inert.|
|1235–1250;1746/2219/2505/2996|Recenter/getter and readiness/use gates need meaningful V/H/L where they imply actual navigation eligibility; Boolean/non-null is diagnostic only.|
|2963–2992|Cancel must capture/check exact current pair and separate guidance guards; reset/cancel return is not V revival or physical detach proof.|
|3133–3135|Capture exact V alongside raw view before asynchronous factory/route; subsequent boundaries reject if either changed.|
|3201–3232;3255/3261|Final assembler checks captured V/raw/H/L before endpoint/controlled delegates and independently guarded start. No retokenization to rescue a stale launch.|
|3291–3456|All17 families require D179 exact ingress including V; voice missing/stale cannot use current true fallback.|
|Any future explicit detach/replacement|Must join same guard and retire current/pending before raw mutation; no bypass based on same object identity.|

This table identifies consumption/placement only, not HostIngress redesign, actual six delegates, F Original, E claims or a broad production migration plan. Existing D182 §8 atomic enablement restrictions remain.

## 9. Required schedules

**Partial replacement failure:** T1 current → guard acquired → begin P2 atomically retires T1 → local V2 constructed → old canvas removal → add V2 throws → exact abort P2/clear pair/raw → eligible placeholder invalidates before removal under same guard → unwind. Final T1 stale, no T2, no pending reusable Attempt, no authority. If lifecycle loss already invalidated P2, abort Refused is inert; no reissue. Placeholder failure does not change this identity result.

**Current bug regression:** naviView=V before add or retained after placeholder → non-null raw check passes today. In future, pending has no Token and placeholder retires/clears V before removal. Even a deliberately retained stale raw reference in a fake cannot pass private pair + matchesCurrent. Clearing naviView is additional cleanup, not the sole proof.

**Lifecycle same raw:** T1 under H eligibility interval1/L1 → pause publishes H loss and V invalidation → same view may remain canvas child → resume establishes eligible interval2 (possibly same H object) → new P2 + exact raw field/parent/H/L proof → new T2. T1 forever false. No revival of old E/claim or post-CONSUMED reuse permission. If proof unavailable, no T2.

**Lineage:** T1/L1 → separately authorized invalidating admission makes L1 unavailable → E/C/endpoint/V loss before vendor init → retained raw view has no authority → process success may later publish L2 → only separately eligible physical attachment and new P/T can represent L2. Parent/raw equality cannot migrate T1 or prove cross-lineage SDK-view reuse.

**Reentrant invalidation:** outer P1 → external add enters → owner loss invalidates P1 → nested physical install refused by A guard → external add returns → matchesPending false → no field/token publication, guarded cleanup or leave physically present but unauthorized → guard released at unwind. No new P2 competes with still-executing raw P1. This is why the main lane alone and exact commit refusal alone are insufficient.

## 10. Future deterministic fake matrix

These are **47 case groups, not a predicted @Test count or executed evidence**. Tests exercise real dormant V/H/L tokens plus an isolated test-only raw object/canvas/lane fixture; no Android/SDK imports in core or device claim. Positive H/L checks use real accepted cores where practical; raw install/lane facts remain deliberate fakes.

| # | Required stimulus and assertion |
|---|---|
|1|Fresh V currentToken null; no current authority.|
|2|Fresh begin returns exact Begun/P, matchesPending true, current null.|
|3|Second begin pending Blocked without changing P, including different H/L.|
|4|Exact commit publishes fresh T and clears pending.|
|5|matchesCurrent exact T/H/L true and currentToken === T.|
|6|Foreign core Token false/retire refused.|
|7|Foreign/stale Attempt commit refused; preserve newer pending/current.|
|8|Duplicate commit refused; no second Token.|
|9|Exact abort ABORTED; no pending/token; later begin fresh.|
|10|Duplicate/stale abort REFUSED; newer state unchanged.|
|11|Begin replacement makes old T false before fake external work.|
|12|Abort/failure after replacement never restores T1.|
|13|Replacement commit gives T2 !== T1.|
|14|T1 remains false after T2 publication.|
|15|Conceptual same raw object rebind has distinct P/T.|
|16|Fake remove observes prior Token already stale.|
|17|Placeholder leaves no Token even when fixture deliberately retains stale raw reference.|
|18|Constructor/config/remove/add/precommit-read failure closes exact P, no T; cleanup failure cannot restore.|
|19|Commit/abort both deterministic orders and actual race: one accepted, matched final state.|
|20|Commit/invalidate both orders and actual race: invalidate-first refuses; commit-first returned T is stale after both; no final current.|
|21|Invalidate pending then old commit refused, also after later new P.|
|22|Lifecycle loss stales T immediately.|
|23|Resume same raw/new eligible interval gives fresh T; test BOTH same H reactivated and distinct H.|
|24|Lineage loss invalidates current and pending; no old commit.|
|25|New L may bind only fresh P/T; old T stays stale.|
|26|Wrong expected H fails both matching predicates.|
|27|Wrong expected L fails both matching predicates.|
|28|Equal raw object without current paired T fails fake use.|
|29|Current T but substituted raw view/pair fails fake gate.|
|30|Snapshot→retirement→fresh check false; no carried lease.|
|31|Pair fixture belongs privately to original fake A; no global registry/arbitrary pair assembly.|
|32|New A/V rejects old owner Token and Attempt.|
|33|Source/structural proof: no raw View/Android/SDK/Activity fields, including typed-reference graph qualification.|
|34|Exactly bounded state; no collection/history/static registry; no stale retention by V.|
|35|No function-taking method/external effect under lock; source proof plus reentrant external fixture.|
|36|One private V lock, no nested core calls or exposed lock/hook; source graph proof.|
|37|Actual two-begin race one Begun/one Blocked, no intervening completion.|
|38|Repeated exact retire refused; repeated owner invalidation ALREADY_EMPTY.|
|39|Destroy fixture clears current/pending/pair, forbids new owner use; foreign new-A isolation.|
|40|Fake endpoint assembly missing/stale V constructs nothing.|
|41|Positive fake assembly only when separate exact raw/H/L/root/claim prerequisites hold; V alone insufficient.|
|42|Partial install + retained naviView cannot pass gate or stale commit.|
|43|Replacement fake remove sees T1 stale; nested begin while P pending refuses.|
|44|Same object remove/readd old T false and new T distinct.|
|45|Add/presence success + map-resume failure may retain attachment T; no map/SDK-ready implication. Placeholder response must retire.|
|46|Main-lane/non-reentrant fixture: off-lane no raw effect; invalidated P while busy blocks nested raw install; postcommit external loss stops remaining effects. No Looper in V.|
|47|Strong harness below, all attempted actions/results/failures accounted; no sleep.|

Within groups18/20/21/43/46 also require: invalidation inside fake constructor/remove/add/parent read; check matchesPending before every next mutation; nested placeholder/loss clears authority without competing physical mutation; stale catch cannot clear T2; exact old retirement cannot abort replacement P2; guard stays held through abort/cleanup and after commit until remaining raw work ends. Include logical loss while fake external effect already executing, showing no claim to undo that effect. Add success cannot silently skip post-seam checks.

Harness: deterministic sequential/bounded-latch before/after orders plus actual races, start/ready coordination, per-worker attempted/completed accounting, non-null result slots, captured/propagated Throwable, timeouts that fail, finally-release and bounded joins, assert no worker remains alive. Every attempted call has a result or propagated failure; zero attempts is never a pass. No sleep, scheduler-order assumptions, runtime GC dependence, production test hook or exposed private lock. Structural/reflection checks supplement full source/retention proof, not substitute for it.

## 11. Counts, inherited CI and unchanged product state

Fresh static annotation inventory over31 test-source files: Support34, Holder27, Settlement27, helper18, O24, H42, C46, E36, C/E82; Android702, relevant657, unrelated Fuel45 (9+36). D193 added0 tests, ran0 tests/builds/CI. No predicted V @Test count.

Inherited exact implementation `40c1e34a3752fb94862be3270dc61159ce8e695a`; run36260563898/job108455429752, independently checked by D192: model479/479 PASS0FAIL; full Android unit PASS; debug PASS; artifact storage quota FAIL; workflow FAILURE. D193 reads that provenance and does not claim fresh log execution/verification or a focused result for absent V.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Fresh inventory: V identity class0/product caller0; HostIngress/proxy0/0; M/A H/C/E/F/V/helper refs0; C/E/F product callers0/0/0. Holder atomic and Settlement constructor each have one dormant support caller, actual product callers0. Production Holder/support instance0, support app caller0. Process-init dormant chain remains closed by D192; not re-audited or wired.

Raw callbacks17; Activity setters6; INIT1/NEW1; direct startWithTrip/startWithoutTrip0/0 and startUpdateLocation/startGuidance0/0. Factories M725/761/3171 + BOnlyRealFactoryBridge121 =3+1=4. Version freshly read0.5.21/code50. Ownership UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; planning_dispatch=false; Fuel OFF.

## 12. Exactly one successor, documentation scope and STOP

**Exactly one NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT EXACT VIEW-ATTACHMENT IDENTITY / LIFETIME CORE IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Implement only §3–4's dormant V core, document its trusted placement/physical-proof boundary, and supply §10 deterministic fake evidence, including the isolated test-only non-reentrant adapter fixture. No real Activity guard, raw pairing slot, canvas migration, endpoint or proxy is implemented in that successor. Existing H/L/C/E/O/F/Holder/Support/Settlement remain unchanged. No smaller unresolved core primitive is required; main-lane confinement, physical proof and product-wide mediation remain explicit later integration obligations.

D193 changes exactly this new audit and minimum current prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. All existing text/D179–D192 historical files unchanged. MASTER/PHASE PLAN/DECISIONS unchanged: this is D179's local identity requirement made concrete, not a new product architecture.

No Kotlin/test/source edits, tests/build/CI rerun, MainActivity/KNApplication/SDK init wiring, View/canvas execution, HostIngress/proxy/delegates, clean issuer/FREE/active reinit, adapter/coordinator/B/readiness/permit, Fuel/planning/waypoint/current or synthetic S, SDK/provider/device/APK, AWS/secrets/quota or model/version/product changes. Commit documentation [skip ci], verify remote main and exact four-document delta/content, then STOP. Successor selected only, not started.
