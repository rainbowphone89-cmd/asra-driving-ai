# D284 — Per-Activity exact view attachment / canonical H+L+presentation / physical installation placement

Date: 2026-09-30 Asia/Seoul. Requested profile GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.
Starting remote main: `95c736ff60cf9ad828a78fbcaac6262ae9be72ed`.

## 1. Verdict, precondition and evidence

**A — DESIGN READY bounded. View placement design ready YES; production activation ready NO.** The existing F/H/L/R/V identity architecture can compose under the exact original-main-lane, all-writer mutation-exclusion and physical-parent proof contract below. Closed cores are not redesigned. MainActivity's existing raw publication defect remains unrepaired. The smallest successor is only the dormant mutation-exclusion primitive and deterministic tests (§12), not live attachment or product activation.

Fresh remote main matched exactly before reads/changes. Independent compare `400370db8880773f988017770b15f7a686f86459` → input: ahead1/behind0, one commit, docs4 only: D283 audit +195; CURRENT_HANDOFF/TEST_STATUS/FUEL_CONTRACT +11 each; deletions0. Source/test/Gradle/Manifest/workflow0; unexpected diff NO. Untruncated tree, no AGENTS.md.

Read in requested order: MASTER → PHASE MODEL PLAN → CURRENT_HANDOFF → D283 → D281 → D193 → D194 → post-D194(D195) → D280 → D277; then current V/F/R/X/L/H/M/A. Targeted D179 retirement, D247/D251 freshness/cleanup were consulted, and current endpoint detach/E/port source was inspected solely to avoid treating an external port call as pure retirement. All48 main Kotlin sources were fetched at input for named-symbol inventory. Historical audits supply bounded evidence, not a new Android/vendor test. Tests/build/CI run or rerun/vendor/device execution0; no CI logs re-fetched.

Anchors at input: M=MainActivity.kt; A=KNApplication.kt; F=action/LegacyActivityHostCustody.kt; R=LegacySdkInitPresentationCustody.kt; V=LegacyViewAttachmentIdentity.kt; X=LegacyGuidanceProcessContext.kt; H=LegacyHostGeneration.kt; L=LegacySdkLineageHolder.kt; HI=LegacyGuidanceHostIngress.kt. Main prefix app/android/app/src/main/kotlin/com/rainbowphone89/asra/. Here r is R.Attempt, p is V.Attempt and t is V.Token; none is process InitRequest. G below is a proposed per-A physical mutation guard, not guidance.

## 2. Current source chronology and actual gap

M208–233 has private pending/record slots and weak A/O/view with typed process/H/holder/L/V identities. M239 and279 are begin/finish helper definitions only; callers0. M235 checks real Looper identity, but no R reference or uiMutation guard exists in M.

Current raw path:
M2458 KNNaviView(this) →2459 dark mode →2461 naviView=view →2462 canvas.removeAllViews →2463 canvas.addView(view) →2464 ignored runCatching(map resume) →2465–2467 ready UI/log.
Catch2468–2474 reports failure and calls placeholder. Placeholder2478 constructs/configures TextView →2485 removeAllViews →2486 add placeholder; it neither clears naviView nor retires V. Only one non-declaration naviView assignment and two relevant canvas removals exist.

**Source-permitted integration defect:** raw field publication succeeds before physical add; remove/add may fail, or a later placeholder may remove the view, yet naviView remains nonnull/equal to the obsolete object. Field equality/non-null is not attachment evidence. No device reproduction claimed. D284 does not repair these statements.

SDK init M2409–2453 still uses sdkInitialized and raw success→O.onSdkReinitialized→attach. Resume1563–1564/pause1576–1577 directly use naviView. A9–11 installs SDK after super; A provides no view authority. Dormant guidance consumers M527–535,563–575,1034–1093,1113–1141 capture the attachment record and recheck V/L/raw/parent and H at specific boundaries; raw product guidance M4471 onward still does not acquire this custody.

## 3. Fixed composition, creation and presentation lifetime — Q1–9,26–27,44–46

**One original A → one fixed V core for its entire attachment domain.** Never allocate V per view/init/resume/route or process-global. B gets its own V and original pairing domain.

Future creation point is the D277 post-super boundary M1524→1525, before logging, callbacks, shell/UI/TTS/init:
1. Acquire canonical X.dormantProduction once.
2. Create/publish exactly one F=attachOriginal(X,A,O_A), retaining its H=F.generation; O_A is existing M171 val.
3. Create/publish exactly one R=bindOriginal(F,A,O_A).
4. Create/publish one private V, then one private G for that A domain.
All slots are write-once and not serialized/restored. V/G construction needs no raw view or current L. Any missing partial assembly denies use; no replacement realm/custody fallback. Post-super H remains inactive: creating V does not permit installation. Initial shell placeholder is a non-authoritative branch (§8).

For every install/rebind, capture only this fixed tuple: A/O_A, F, X===F.context, H===F.generation, process===X.hostOwner, holder===X.lineageHolder, V===A's fixed V, R===A's fixed R, exact r and exact accepted/current L token l. No reconstructed H, new holder or latest-Activity lookup. R factory authenticity remains trusted, not checked by Any typing.

**R role YES:** require R.matches(r,F,A,O_A) before starting V/raw installation and after every constructor/configuration/remove/add/parent/map/UI/port seam before the next effect. R authenticates only the still-current local presentation request; it does not prove H, L, main lane, process outcome, attachment, or once delivery.

**Exact interval end:** an accepted D281 success may carry its SAME r into one synchronous install plus selected map/status/UI delivery sequence. V.begin for this same owned delivery does not invalidate its own r. A distinct attachment request first creates its own fresh r, superseding the earlier request. Lifecycle/owner loss immediately invalidates R; a fresh new presentation similarly supersedes the old interval. On normal completion or failure of the owned delivery, finally calls R.retireExact(r), before releasing G and after all selected effects/cleanup; a stale finally cannot retire a newer r. Do not retire r immediately at V commit if further success presentation remains. No r is retained in the long-lived attachment record or used by later general attachment consumers.

A later independently eligible Current(l) path may begin a new r and install/rebind under all gates. It does NOT replay O.onSdkReinitialized: Current(l) is not a fresh SDK-success event. Winning fresh SDK-success O notification remains D281's separately checked pre-attachment step, not an operation in V or the G primitive. Repeated R.matches is intentional, never a consumption/once receipt. No new delivery API is created.

**Pair choice A:** current private CustodyAttachmentRecord M223–233 already supplies the raw/t superset: weak A/O/view plus exact process/H/holder/l/V/t. Reuse this data shape, no smaller duplicate pair and no long-term r/G permit. Fixed F provenance is enforced by construction from the write-once A tuple and checked against it; no second authority object is needed. Pending operation may temporarily retain r/G and canonical references solely for its checked stack; clear it on all terminal paths.

## 4. Fresh predicates, lane and monitor rules

Installation/rebind predicate, evaluated outside all core locks, comprises:
- actual onCustodyLane(), exact original A/O/F/X/V/R association, same canvas object and current operation frame;
- exact G ownership once acquired; exact r match;
- holder.matchesCurrent(l);
- immediately before each H call, !Thread.holdsLock(exact O_A), then process.effectAtDelivery(H,null,null,A,O_A)==CURRENT with no external/O-acquisition seam;
- for pending stage, V.matchesPending(p,H,l); for committed stage, V.matchesCurrent(t,H,l) and exact published/pending owned raw relationship as applicable.
Use the predicates as a contiguous local check group; no core monitor spans another call or external work. H CURRENT is required, not inspect.state or a cached ACTIVE Boolean. V.begin/commit do not supply it. Holder/R/V/guard calls finish before H acquisition. D280 rejection invokes no H operation and claims no lifecycle completion.

Check on entry and before/after EVERY external seam. Rechecking lane is mandatory across any separate/post entry and retained as part of each same-stack predicate. No asynchronous continuation carries installation permission. All authority-changing app H/R/V/invalidating-L writers obey the same original main-lane protocol. A worker's process success may publish L independently; it cannot directly create/rebind an Activity view or invalidate a healthy L through this adapter. No cross-core atomic lease is claimed.

Prepublication cannot require naviView===newView, because it must remain null until physical proof. Thus two precise stages are needed: pending-before-field checks use exact local view/weak pending view and require no published attachment record; published checks additionally require naviView===localView. Neither treats a raw field as authority. In the constructor stage no view exists yet; the predicate uses only the exact pending frame/p/H/L/r/G.

Parent proof is narrowly `localView.parent === capturedCanvas`, on the confined lane with every app attach/remove writer mediated by G. Read parent outside core locks, then repeat the full pending predicate before publication. It proves only direct canvas membership under that assumption, not window attachment, rendering, SDK readiness, hidden vendor detach or guidance compatibility. If this hierarchy/writer assumption is not true at real integration, refuse issuance; D284 supplies no new vendor/platform guarantee.

## 5. Mutation exclusion and loss while busy — Q10–13,34–35

**Guard required YES.** Private per-A adapter state, outside V. It excludes reentrant physical writers; it is not attachment permission. Every navigation-canvas install/rebind/replacement/placeholder/removal and selected postcommit cleanup participates. Other layout/search-result containers are not mistaken for this canvas.

Acquire before V begin/old-removal preparation. Hold through constructor/configuration, remove/add, parent proof, field/commit/pair publication, chosen postcommit map/UI effects and all same-invocation cleanup; release only in the outer finally after no more raw effects remain. Failed/nested acquisition returns without constructing/removing/adding/publishing, queueing, waiting for the outer stack, posting retry, or releasing another invocation's guard. G is a local occupancy marker/permit, not a monitor held over Android calls.

Logical lifecycle/lineage/owner loss must proceed immediately on its legitimate lane even while G is occupied: establish applicable E/C/H denial, invalidate V pending/current and R, clear attachment record and pending association; clear raw field where specified below. **Do not release/reset G on logical loss.** Its owner still has an escaped external call on the stack. Competing physical cleanup or installation is denied until that owner unwinds; no automatic queued follow-up.

Explicit schedule:
P1 owns G → enters addView → nested valid loss invalidates P1/R/H or L → nested attach P2 sees busy and performs raw0 (even if V is now IDLE) → outer add returns → exact pending/R/H/L checks fail → no next install effect, field publication or commit → exact logical cleanup, optional separately safe physical cleanup → finally release G. P1's raw view may remain physically present but has no authority. No newer valid P2 installation was exposed to outer corruption. Without G, P2 can install while V is IDLE and outer P1 can subsequently overwrite its canvas despite P1 commit refusal: **YES, commit refusal alone is insufficient.**

An entered Android operation is not cancelled by V/R/H/L invalidation. Post-return checks stop subsequent effects/publication only. If exact cleanup cannot safely run, leave the object physically present but unauthorized. This is not a cleanup success receipt.

## 6. Exact first-install ordering — Q17–25

All steps describe the future adapter, not edits in D284.

1. Resolve fixed original tuple and accepted/current l/r on A's actual lane; reject inherited O monitor. Fresh holder/R/H eligibility. Refuse an existing physical guard owner or unexplained pending operation.
2. Acquire G; repeat exact tuple/r/L/no-O→H checks. Capture exact canvas. No argument getter or Android work may occur before its corresponding fresh check.
3. Snapshot exact old record/endpoint/custody cleanup identities locally if needed. Publish applicable old E view loss and revoke, plus exact C denial/no-entry ownership according to existing contracts, before any SDK slot or port seam. No claim that C becomes FREE; CONSUMED never resets.
4. Call V.beginAttachment(H,l), require Begun(p). It retires old t atomically. Publish one pending frame for p. Clear old CustodyAttachmentRecord and naviView before any constructor/removal. On Blocked, raw0; do not restore any logical denial already published.
5. Complete exact old endpoint logical detachment using existing reviewed custody; all calls that reach a port are external checkpoints (§7). No external slot sweep or raw work before V/record/raw denial. If necessary cleanup ownership/evidence cannot be established, stop; no guessed receipt. Recheck p/r/H/L/lane/G after each such seam.
6. Construct KNNaviView(A) in a local ONLY. After return recheck p/r/H/L/lane/G before configuring it. Each vendor-facing property configuration (including useDarkMode) is another separately bracketed seam. Bind the local raw object weakly to the same pending frame only after validation; never allocate a second V attempt after construction.
7. Fresh pending checks; canvas identity exact, old record absent, naviView null. Call capturedCanvas.removeAllViews if replacement/placeholder removal is needed. After normal return, recheck all pending facts; on loss no add.
8. Fresh checks; add the exact local view to the exact canvas with precomputed arguments. After return, recheck all pending facts; normal add return alone is insufficient.
9. Fresh checks → read localView.parent → require exact canvas → fresh p/r/H/L/lane/G checks again. Parent read is external even when it looks trivial.
10. In a single local publication segment, assign naviView=local only now. Recheck exact pending/raw tuple and all non-Android freshness predicates; call V.commitAttached(p). No Android getter, user callback, log, post or yield between final parent/freshness validation, field assignment, commit and pair publication.
11. On Attached(t), build the existing field-only CustodyAttachmentRecord from the captured weak originals/raw and exact H/l/V/t; publish the record and clear only this pending frame. Ordinary pure allocation is allowed, no overridable/user constructor. On refusal publish no record, clear only this invocation-owned field, abort exact p if still pending. If t was returned but pair assembly failed, retireExact(t), not abort.
12. Selected postcommit map/UI/log work runs with G still owned, exact committed t/raw/H/l and r checks before/after each external seam. A map operation's getters are seams too. No later ready text can be emitted after loss. A callback during this phase sees either the exact published pair or denial; t alone is not guidance readiness.
13. Finally close any unfinished exact p or owned failed t, clear only this operation's pending/raw fields where necessary, retireExact(r), then releaseExact(G permit). Successful published attachment record/t survives the ordinary R retirement. No further raw work after release.

This refines reuse of the current finish helper: its extra postcommit parent getter must not remain between commit and pair publication in the selected final local segment. Move physical parent proof to the prepublication checkpoint; any optional postpublication parent verification is a separate bracketed postcommit seam with exact-t cleanup. The existing helper was dormant under external preconditions; this is a narrow future extension, not a reopened V-core defect.

## 7. Retirement and failure custody — Q19–20,28–30,33,39

**Clear naviView and exact private attachment record before physical remove: YES.** V retirement comes first, plus applicable endpoint/E denial. The current assign-before-remove order can leave stale raw readiness after failure; the future order leaves denial before any escaped mutation.

Do not call a broad existing retire helper and assume it is all pure: current OriginalRootLaunchCustody.retire M1401–1471 can perform endpoint/port/cleanup work. HI.detach435–448 sets detached, applies loss/disarm, clears capsule, then invokes c.port.dropExact. HOST/LINEAGE/VIEW branches set E loss but do not themselves revoke E. Therefore applicable E.revoke must be established before any physical slot sweep; treat dropExact/retire as port checkpoints, outside all core locks and only after local V/raw/record denial. Current real dropExact M4893–4899 is field-only apart from lane validation, but the interface remains a checked boundary. D250/D251's no-entry ownership and authenticated own-only six-slot cleanup are preserved; no arbitrary old-proxy clear, no whole-C cleanup receipt, no endpoint redesign.

| Failure/loss | Frozen consequence |
| --- | --- |
| Prechecks/busy before begin | No new V attempt or raw mutation. A separately accepted newer presentation may already have superseded r; never borrow the old interval. |
| Known precommit constructor/config/remove/add/parent error | abort(exact p), clear only owned pending/unpublished field; old t never restored, new t0. |
| Logical loss already invalidated p | abort refusal is harmless. No whole-owner invalidation from stale catch. |
| Commit refused after field assignment | With original G ownership and exact operation identity, clear naviView only if still this operation's published local reference; record0. Same raw identity alone is not enough after a later operation could reuse it. |
| t returned, pair not published | retireExact(t), clear only owned raw/pending frame, no live record. |
| Later map/UI/log error after published t | It is postcommit failure, never abort-as-token-removal. Retain t only if attachment remains current and policy keeps it; chosen removal retires exact t/record/raw before physical cleanup. |
| Lost r with otherwise current installed t | Stop old presentation effects and retire only old r. R supersession alone is not universal V invalidation; a later fresh attachment/removal owner retires V. Old catch cannot placeholder over newer presentation. |
| H/L/owner loss | Combined use denies immediately; fresh owner invalidates V and R and clears current record before external work. Old callbacks use exact p/t only. |
| Physical cleanup throws/refuses | Authority stays retired, no restored field/pair/token or fictitious removal receipt. |

For ordinary known failure with no intervening loss, same-stack cleanup may use its still-owned G/frame/r and fresh lane/H/l plus proof no successor took ownership; after abort, cleanup does not demand matchesPending(p) that it just deliberately cleared. These are exact cleanup facts, not permission for a delayed callback. If original freshness is lost, default is logical denial only; an independently fresh owner teardown may later remove under G with exact canvas/raw provenance. Teardown does not pretend H is CURRENT after pause/destroy and never grants new install authority. No queued retry/cleanup is added.

View creation/add/parent/commit/map failure never invokes P/S completeFailure/markUncertain, holder admission/replacement or SDK retry. Accepted process l survives. There is no V→L callback or cross-core lock.

## 8. Map, placeholder, lifecycle and consumers — Q31–32,36–44

**Map resume is NOT a V-token prerequisite.** Physical installation/pair may remain valid after map-resume error if H/l/V/raw are still current and policy keeps the view. Do not announce map health/readiness on that basis. If policy chooses placeholder, retire first. D277 separately requires truthful completion of applicable resume operations before H activation; this section does not weaken that rule or approve ignored runCatching as successful lifecycle evidence.

Placeholder call-site classification:
- Initial shell M1627, creation/permission/key messages M1538/2414/2421: only genuine no-attachment setup may use lane+G exact-canvas rules without active H/l/r. It issues no V token/readiness. Logical frame/guard and canvas identity are rechecked after TextView construction/configuration/remove/add. These operations belong inside the same adapter even before H becomes ACTIVE.
- Init-progress M2426 must not destroy a healthy view merely to discover Current(l). D281 admission classification and a fresh owner presentation decision precede any destructive placeholder.
- Current/pending attachment: fresh owner decision invalidates/retire exact V, clears record and naviView before remove. Lifecycle/lineage loss also cuts R immediately. Same owned failure-presentation can retain its current r through its own bracketed placeholder sequence and retire it on exit; a distinct owner message starts its own fresh interval.
- Delayed SDK failure M2446 or old attach catch M2474 must prove its exact current r and operation/attachment ownership before any UI/placeholder. Stale failure does no raw mutation, no unconditional V.invalidate, no successor raw clear. If busy because a different outer stack owns G, logical denial may occur but placeholder raw0.

Fresh owner logical loss on the legitimate lane is independent of G. Before external lifecycle work: cut old presentation r; publish applicable E/C refusal; perform D277/D280 exact H transition with no inherited O monitor; invalidate V and clear attachment record/pending. H refusal must still leave R/V denied, not fabricate activation/cleanup. These calls are sequential; V/R never run under H/O. Current H lifecycle integration remains unimplemented.

**Pause/resume:** pause/start/resume-preparation/stop ineligibility ends the old V interval even when the same H later reactivates. A clean pause may leave an already-installed raw view physically present and naviView as a non-authoritative candidate; pair is cleared and old t permanently stale. Do not retain a partly constructed/pending view as a rebind candidate. Physical removal, destroy and lineage loss clear naviView. A later successfully completed H resume plus fresh Current(l), new r and G can rebind the same raw object with fresh p/t, no mandatory remove/readd, only if exact parent and unchanged-lineage eligibility/provenance are established. During rebind capture the candidate locally, clear its field/pair before external parent proof, then use the same delayed-publication/commit rules; do not reconstruct an old t.

This preserves D193's conditional same-raw allowance, not an SDK reuse guarantee. All canonical invalidating-L writers must clear retained raw candidates before external work; cross-lineage reuse is not authorized. If provenance cannot establish that the old raw belongs to the still-current lineage, if raw/parent is missing, or if vendor/guidance/C restrictions prohibit reuse, refuse rebind and leave a later separately eligible fresh construction path. Do not invent an extra long-lived Token→View map or duplicate rebind record to rescue uncertainty.

**Destroy/B:** A's F.destroy permanently invalidates H (no automatic release), V/R lose current/pending, record/naviView clear before any physical cleanup. Busy outer call can finish physically but cannot publish authority. B shares canonical X/holder, gets new F/H/O/R/V/G and pairing domain. No A raw/token retarget.

**Lineage loss:** old-l use fails immediately through holder.matchesCurrent; serialized owner invalidation cuts current/pending V/R/record/raw. A new l requires fresh p/t and separately eligible view. Explicit active reinit stays NOT AUTHORIZED; this is a dependency rule, not reinit cleanup implementation.

**Consumers:** install/readiness/effect admission eventually needs exact published record/view/t, fixed original F/X/H, current l, and fresh parent/lane/H gates appropriate to that operation. Raw nonnull/equality alone is never sufficient. R is additionally checked only while its presentation sequence is being delivered; a successful attachment remains usable through its H/l/V contract after r retires. No automatic new guidance endpoint or C reuse follows rebind.

M's lifecycle map calls after H inactivation are teardown/resume-completion work, not ordinary current-attachment admission. They require a separately reviewed captured exact cleanup/resume context and G discipline; a blanket H CURRENT requirement there would contradict D277. Full lifecycle forwarding/catch-up and all raw consumer migration are downstream and not bundled here. If a busy/rejected map branch was applicable, it cannot be relabeled completed to activate H.

## 9. Existing helper reuse verdicts — Q14–16,26,41–43

| Current surface | Selected verdict | Exact change boundary for later implementation |
| --- | --- | --- |
| beginDormantCustodyAttachment M239–253 | Requires narrow extension (B), not wholesale replacement | Current signature requires an already-constructed view, so outer preconditions alone cannot satisfy p-before-constructor. Begin from fixed F/l/r/G first; pending frame may initially have no weak view. Populate that same frame with exact local view once after constructor/freshness checks, no second begin. Add canonical provenance/H/r/G gates. |
| attachmentFresh M259–276 | Requires narrow extension; existing checks retained | Current pending/raw/canvas/L/V/no-O→H snapshot is useful but requires already-published naviView and lacks R/G/explicit lane/F. Add constructor/prepublication stage and committed stage; bracket every external seam. No lease. |
| finishDormantCustodyAttachment M279–324 | Requires narrow extension | Retain exact parent/pending checks and p-versus-t cleanup distinction. Move field publication after parent proof, add r/G/F checks inside its own seam boundaries, make commit→record contiguous, exact raw rollback on refusal. Outer checks alone cannot protect its internal parent reads. |
| CustodyAttachmentRecord M223–233 | Reusable unchanged data shape under reviewed population preconditions (A) | Existing private weak raw/t superset is sufficient. No long-lived presentation Attempt (Q27: NO), no redundant smaller pair. |

PendingCustodyAttachment is the single pending operation frame, not a new registry: exact F/r/G references can be transiently added for checkpoints, view can be absent during construction and assigned weakly once afterward, all fields/frame retired at terminal return. It is not a process-result store, destroyed ledger or second V state machine. These extensions are future adapter work; they are NOT the immediate successor implementation (§12).

Raw statements that must eventually be confined to the reviewed original-A adapter: KNNaviView construction/configuration for this canvas; naviView publication/clear; both navigation canvas removeAllViews/addView sites; relevant placeholder construction/replacement; selected map post-install calls and exact cleanup. M's unrelated searchResults/layout additions are not navigation attachment mutations. attachNavigationViewSafely and attachment-mutating showCanvasPlaceholder branches must be replaced/mediated together; guard adoption on only the happy path is insufficient. No partial live rollout is authorized.

## 10. Fresh source inventory — Q47

All48 current main Kotlin blobs read. Same source blobs remain at the final docs-only head.

| Surface | Current count / qualification |
| --- | --- |
| V product caller | 0; no main-source V constructor call, dormant helper operations only |
| beginDormantCustodyAttachment | definition1 / caller0 |
| finishDormantCustodyAttachment | definition1 / caller0 |
| uiMutationInProgress or equivalent view mutation guard | 0 in current navigation adapter; G is proposed only |
| PresentationCustody MainActivity references / product callers | 0 / 0 |
| ActivityHostCustody / ProcessContext product callers | 0 / 0 |
| L/P/S product integration | 0 / 0 / 0; dormant core dependencies are not product calls |
| Startup issuer / enterInit product callers | 0 / 0 |
| Raw KNNaviView construction | 1, M2458 |
| naviView=view | 1, M2461; nullable declaration M176 excluded |
| canvasHost.removeAllViews / addView | 2 / 2, M2462–2463 and2485–2486 |
| Direct Activity delegates | 6, M4563–4568 |
| Legacy product INIT / NEW | 1 / 1, M4597 /4591 |
| Direct startWithTrip / startWithoutTrip | 0 / 0 |

Whole-source INIT expression count is2 if the existing dormant LegacyGuidanceSdkInitEntry29 is included; only M4597 is the legacy product site. Current dormant record/H/L/V references are not mislabeled absent. KNApplication view authority0. Source/test changes0, no raw ordering repair, guard implementation, consumer migration or product caller added.

## 11. Question disposition index

| Questions | Frozen answer |
| --- | --- |
|1–3|One V per A; post-super X→F/H→R→V→G; exact canonical tuple (§3)|
|4–5|r required across seams; kept through owned postcommit delivery then exact-retired, not long-lived (§3)|
|6–9|Actual lane; immediate no-O before H; H CURRENT and exact current l outside V locks (§4)|
|10–13|Guard mandatory/private per A, whole raw stack/finally, logical loss never waits or resets G (§5)|
|14–16|Begin/fresh/finish need narrow extensions; snapshots not physical leases (§9)|
|17–18|Exact staged recipe; p before local constructor/config; checks after each (§6)|
|19–20|Applicable E/C/endpoint denial, old V retirement, pair/raw clear before physical remove (§§6–7)|
|21–23|Remove→check; add→check; exact parent read→check (§6)|
|24–25|Field after add+parent proof, then contiguous commit/pair; exact refusal rollback (§§6–7)|
|26–27|Existing record sufficient; r retained long-term NO (§§3/9)|
|28–30|Before commit abort p; refused commit clears owned field; returned/published t uses retireExact (§7)|
|31–33|Map health separate; fresh owner placeholder vs stale catch; old cleanup cannot touch successor (§§7–8)|
|34–35|Busy excludes P2 during invalidated outer add; escaped effect not cancelled (§5)|
|36–38|Fresh p/t for conditional same-raw resume; A/B isolation; L loss cuts old V, reinit unauthorized (§8)|
|39–40|View failures do not poison process L; raw field not authority (§§7–8)|
|41–43|Reuse plus narrow extension, whole canvas-writer mediation and downstream consumer gates (§9)|
|44–46|Current(l) may start new r/rebind without O reinit; no once-from-r or process registry (§3)|
|47|Independent current-source inventory (§10)|
|48|Only dormant exclusion primitive/tests; no pair duplication or MainActivity wiring (§12)|

## 12. Exactly one smallest implementation contract — not started

Select **candidate A narrowed to mutation exclusion only**. The existing record already supplies exact pair shape, so a second pair-custody core is unnecessary. B/C full helper/physical adapter work depends on exclusion across external stacks; implementing that primitive first is smaller, testable and keeps product caller0.

Exactly one NEXT EXACT TASK:

**GPT-6 Sol / Medium — DORMANT PER-ACTIVITY VIEW MUTATION-EXCLUSION CORE + DETERMINISTIC TESTS ONLY**

Suggested files: action/LegacyViewMutationExclusion.kt and matching test. Frozen minimum:
1. Internal final SDK/Android-free class. One instance per original-A adapter domain is future trusted placement, not globally enforced by a registry.
2. Exactly one private local monitor and nullable current opaque Permit. Non-inner final Permit, private constructor, immutable issuing guard only; no Activity/O/raw/core/result payload, scalar ID, history or queue.
3. `tryAcquire(): Permit?`: under local lock return null if occupied; otherwise allocate fresh exact permit and publish/return it. Never replace an occupied permit.
4. `owns(permit): Boolean`: exact issuer/current reference only, repeatable snapshot. It proves occupancy ownership, NOT main lane, H/L/R/V eligibility or physical attachment.
5. `releaseExact(permit): Boolean`: only exact current clears/true; foreign/stale/duplicate false/mutation0. No unconditional release/reset/invalidate/force-unlock. A new acquisition after release gets a fresh identity.
6. No function-taking execution wrapper and no stored callback/weak callback. Lock contains only local allocation/reference work and is released before caller external effects. There is no UI wait/queue/retry/post/thread scheduler; a short state monitor is not held over the physical stack.
7. Lifecycle/lineage/R/V invalidation never releases G. Only the outer acquired invocation releases in finally after all effects and cleanup. Nested denied acquisition does not enter that release branch. Main-lane enforcement stays in caller; tests must not label thread safety as Android evidence.
8. New source/test only, plus minimal provenance docs. MainActivity/KNApplication/F/H/L/R/V/P/S/record/current tests unchanged. No actual guard wiring, raw-view ordering fix, pair duplication, active reinit, delegates/INIT/NEW or product activation.

Deterministic test obligations for that successor (grouping permitted, no predicted @Test count):
- Fresh acquire/owns; nested acquire null without mutation; repeated owns; exact release then duplicate refusal; fresh permit distinct and old stale.
- Foreign guard/permit cannot release another owner; A/B guards independent, no process singleton.
- Real unchanged isolated F/H/L/R/V fixture: acquire G, begin p, fake add invokes logical invalidation, nested acquire refused/raw0, outer p cannot commit, G remains owned until outer finally; later independent acquisition works.
- Inject loss/failure at fake constructor/config/remove/add/parent and postcommit seam; assert next install/presentation effects stop, no stale field/pair authority, exact p/t cleanup choice, guard held through cleanup and released even on ordinary failure. These are test-only modeled physical calls, not an Android adapter implementation.
- Logical loss does not clear G; old/foreign cleanup cannot release successor G or mutate successor fake record; R supersession and V invalidation never grant a new physical writer while occupied.
- Fake-lane refusal occurs before acquire/raw work; real lane remains unproved. No sleeps/GC timing/production test hooks.
- Structure source/reflection verifies monitor+current, issuer-only Permit, no raw graph/function/collection/registry/core dependencies. Do not claim GC/leak freedom. Optional concurrency only with bounded coordination and complete result/error/join accounting; not required to establish main-lane reentry behavior.

This primitive realizes D193's busy rule without changing V or duplicating attachment authority. Its successful implementation will still not make real view placement or consumer migration active. Later adapter tests must demonstrate every real seam/precondition above; historical D194/D195 fakes do not already supply that evidence.

## 13. Preserved states and docs closeout

D282 CLOSED bounded after D283; D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded. INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

Only this new audit plus newest prefixes in CURRENT_HANDOFF, TEST_STATUS and FUEL_CONTRACT. Historical D193–D283 and all source/test blobs preserved. Source/test/Gradle/Manifest/workflow changes0; test/build/CI/vendor/device execution0. Documentation commit [skip ci], then exact delta/content/main verification. Successor NOT STARTED. STOP.
