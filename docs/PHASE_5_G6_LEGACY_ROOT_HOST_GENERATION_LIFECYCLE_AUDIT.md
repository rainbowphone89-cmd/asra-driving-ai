# D-156 — Legacy root host-generation / Activity lifecycle design and evidence audit

Date: 2026-09-25. Model requested: GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## 1. Verdict and scope

**Option A: a small SDK-free LegacyHostGeneration/guard core is the next prerequisite.** Existing Android lifecycle checks alone do not serialize callback owner mutation with invalidation, establish exact original ownership, or preserve root-specific launch supersession. No production integration is authorized.

The concrete placement blocker is the missing original-host boundary: a process ledger/root can outlive an Activity, while observation, view and guidance delegate state belong to that Activity. A Boolean precheck cannot close check→destroy→mutation. The proposed boundary closes app-controlled admission/mutation/effect entry only. **Host recreation safety remains NOT PROVEN**, particularly after an SDK guidance call has escaped. Current delegate retention and SDK-owned asynchronous continuation are additional integration obligations; a host primitive cannot cancel them.

Remote main was directly checked before modifications and matched `487f4900ed92b8156dddbedbf38254dcc9348b68`. All source anchors below refer to that revision. The mandatory reading order was followed: MASTER; PHASE; current handoff; D155; D154; D153; D152; adapter; coordinator; MainActivity; ActiveGuidanceSnapshot; KNApplication; BOnlySdkReadiness; test status; Fuel contract. D143/D147/D150/D153 accepted bounded contracts are preserved. D155 exact KNTrip retention remains bounded to one process and one SDK initialization lineage.

No source/tests were modified; no tests/build/CI, SDK/provider, device/APK, readiness/permit, S, Fuel, AWS/secrets/quota or product/version changes were performed. Existing D155 static bytecode output was read; no SDK class was executed.

## 2. Source evidence

Paths M = `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt`; O = same prefix + `action/ActiveGuidanceSnapshot.kt`. Line anchors are audit-revision anchors.

| Source | Finding and consequence |
|---|---|
| M131–185 | Activity owns observation/bridge, sdkInitialized, naviView, location, destination/mode/waypoint/UI state. Replacement Activity creates distinct objects. |
| M187–204 | onCreate initializes controllers/views and may start SDK initialization. Future generation attachment must precede any asynchronous escape requiring host access. |
| M206–280 | start/resume/pause/stop/destroy all bracket observation discontinuity with bridge external events. Pause/stop already destroy pending/bound continuity. Destroy cleans speech/TTS, but does not explicitly detach guidance delegates or dispose/clear naviView. |
| M1073–1127 | sdkInitialized is Activity-local; initialization callback posts UI, marks ready, calls that owner's onSdkReinitialized, then attaches a new KNNaviView(this). No host generation protects the delayed callback. B initialization can change process SDK lineage independently of A's token. |
| M3126–3289 | Ordinary navigation captures naviView before Thread escape; callbacks bind pending trip, route, post UI, assign six shared-guidance delegates to this@MainActivity, then guide. Existing closures retain Activity-related objects. |
| M3153,3170–3197 | beginLaunch precedes Thread/factory; error invokes failPendingLaunch; success invokes bindPendingTrip then route. Future placement must add exact-host serialization before those mutations. |
| M3201–3282 | Queued route effect checks pending launch, assigns delegates, updates waypoint/buttons/destination/guidance flags, reads safeDrivingAfterCancel and calls guideNewDestinations/initWithGuidance. A check before posting cannot protect this block. |
| M3291–3415; O2431–2508 | Callback bridge begins live events and forwards SDK/view callbacks. guidanceStartedEvent forwards even when association returns false. A later false check is not an outer host gate; other delegates also directly access view/UI. |
| O1677–1736 | beginLaunch invalidates authority and supersedes prior pending/bound trip. bindPendingTrip and failPendingLaunch invalidate authority BEFORE their generation checks. Wrong-owner or superseded-owner probing is harmful even on false. isCurrentPendingLaunch is a read-only exact generation + trip identity predicate. |
| O1740–1783 | Guidance start association checks exact trip, manifest/options and pending continuity; it can invalidate/lose continuity before returning false. Host eligibility and launch ownership must precede entry. |
| O1825–1845,2237–2264,2321–2337 | Lifecycle/reinit clear pending/bound/route authority when pending/bound; counter exhaustion also clears those fields through failLiveCounters. loseContinuity does not clear the retired trip list. |
| O556–559,627–630,2335–2337 | State retains raw trip/route Any references and up to eight retired trips. It is not necessarily a scalar-only object graph. |
| AppWideFactoryAdmission.kt | Process-scoped ledger owns exact roots/steps/calls, not Activity identity. Keep it as accounting owner. |
| LegacyTerminalSettlementAdapter.kt | Reducer chooses outcome synchronously; handler may enqueue work, but cannot retroactively change that outcome. Ordinary factory STALE exists; G4 factory STALE does not. Same-adapter lineage, selected child and D153 cleanup barriers remain required. |
| KNApplication.kt | Installs SDK and handles termination; no production host/SDK-lineage registry is provided. onTerminate is not a persistence or process-death protocol. |
| BOnlySdkReadiness.kt | Exact realm/process/attempt/attachment identity is comparison evidence only. Its test/readiness capabilities must not become legacy host tokens. |
| AndroidManifest.xml | No separate Activity process or configChanges ownership protocol establishes migration. Portrait orientation does not prove recreation impossible. |

Static SDK evidence inherited from D155: pinned AAR SHA256 `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`; classes.jar SHA256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`. KNGuidance delegate setters store ordinary strong interface fields. The guideNewDestinations continuation (`com.kakaomobility.knsdk.n2.e`) captures KNNaviView and KNTrip; later success sets current trip, calls guidance.startWithTrip and changes view state. No ASRA host token is consulted. This is static evidence of an unguarded SDK-owned continuation, not evidence that a particular device race occurred.

## 3. Official platform contract and limits

Reviewed official sources:

- [Android processes and threads](https://developer.android.com/guide/components/processes-and-threads): component/lifecycle callbacks ordinarily run on the process main/UI thread; the UI toolkit is not thread-safe. The document notes exceptional configurations where UI/main differ. This application selects checked main-looper execution for lifecycle and effects.
- [Activity reference](https://developer.android.com/reference/android/app/Activity): runOnUiThread executes immediately on the UI thread, otherwise posts; isDestroyed describes the final onDestroy state of that instance. Neither API supplies an exact root ownership capability.
- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle): destruction can follow finishing or configuration change and recreation creates a new instance. No blanket cancellation of queued callbacks follows from that description.
- [Handler](https://developer.android.com/reference/android/os/Handler): execution uses its associated looper thread; successful posting is not a delivery guarantee, including looper exit before dispatch.
- [JLS 17, synchronization](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html): monitor unlock happens-before a subsequent lock on the same monitor. Use that specified relation for guard publication; do not invent a Handler-wide memory or cancellation guarantee.

Design inference: main-confined lifecycle transitions cannot interleave as separate queued turns inside one uninterrupted main effect segment. This requires no suspension, nested event pumping or external hook between the final eligibility check and SDK entry. SDK calls can be reentrant; after each external call, recheck before subsequent app effects. Main confinement does not cancel SDK work already submitted.

Route/guidance main confinement remains **ASRA POLICY**, not a documented Kakao thread requirement.

## 4. Smallest ownership model

Select one Activity-owned, root-captured shared generation boundary. No process-global Activity list, service locator, companion currentActivity, migration or generic lifecycle manager is needed. A small process owner identity rejects foreign/restarted-process tokens; it need not retain any host.

Create one opaque generation for A, with private reference identity and immutable original-host/observation association. A's roots capture this same generation. B receives a different generation; no API rebinds A to B. Long/Int/Boolean/UUID values are diagnostics only. No Bundle, SavedInstanceState, disk or reconstructed identity can restore authority.

Generation states:

| Current | Event | Next |
|---|---|---|
| newly attached | base shell ready | ATTACHED_INACTIVE |
| ATTACHED_INACTIVE | successful onResume transition for same instance | ATTACHED_ACTIVE |
| ATTACHED_ACTIVE | pause/stop or foreground transition in progress | ATTACHED_INACTIVE |
| ACTIVE or INACTIVE | destroy / permanent detach | INVALIDATED |
| INVALIDATED | any activate/attach/destroy request | INVALIDATED; no revival/rebind |

Identity survives pause/resume. Foreground eligibility is reversible; permanent invalidation is absorbing. Observation continuity is a separate state and is never restored merely by activation.

Future onCreate placement: after super/base owner and necessary host shell initialization, before SDK initialization callback escape or root admission. Initial token is inactive. Only after resume's observation discontinuity completes may it become active. SDK readiness is a separate condition. Admission requires active token; destroy invalidates at the beginning of host teardown, before external cleanup.

### Root context and retention

Root context owns exact root, stable per-root adapter, generation/owner identity, root-specific launch association, synchronized root-local trip slots, immutable supported command/options and bounded diagnostics. It never asks for currentActivity.

| Reference while root pending | Selected retention |
|---|---|
| Root context, ledger identity, stable adapter | Strong; accounting may remain live when callback is missing. |
| Host generation and opaque owner identity | Strong, but contain no strong Activity/view access path. |
| MainActivity / naviView / widgets | Weak/detachable access only. Promote A briefly at actual main effect; fetch A's current view there. Never store admission-time view or an Activity-bound getter lambda. |
| Original observation A | Exact weak reference plus opaque association; promote only for guarded deterministic mutation. No B fallback. A itself owns it while alive. |
| KNTrip slots | Strong only while required by D155 exact-root work in unchanged SDK lineage; clear once app no longer needs payload, and at terminal release. |
| Command/diagnostic data | Immutable scalar/app-owned copies; no SDK result graphs. |
| Callback/queued closures | Capture detachable context, not this@MainActivity, view or a strong observation closure. |

**Unconditional strong observation retention is rejected.** Its raw trip/route/retired references can transitively reach SDK guidance/delegates; calling it pure app scalar state would not establish a leak bound. The guard's exact reference need not be strong. If the original weak owner disappears without a recorded completed cleanup, classify unavailable/uncertain, not lifecycle-cleared and never substitute B.

Destroy drops attachment access, records only sanitized completion evidence, and disables future promotion. Clearing root references cannot prove that the SDK released its own captured view/trip. Root-local KNTrip may also transitively retain SDK objects; this proposal minimizes app-added retention and does not claim global leak freedom.

Multiple G4/ordinary roots share A's generation; one invalidation affects all without enumeration. Ordinary roots additionally have distinct launch associations; host identity alone does not distinguish overlapping launches.

## 5. Atomic owner mutation and launch supersession

One host monitor serializes token/owner/launch eligibility and deterministic owner mutation with lifecycle invalidation. Lock order is **host guard → observation monitor**, never inverse. Existing observation synchronized methods do not call a host guard; future integration must preserve that property.

Allowed under guard: exact identity checks, tiny state/claim transitions, beginLaunch, bindPendingTrip, failPendingLaunch, isCurrentPendingLaunch and lifecycle/reinit observation mutation. Forbidden: SDK/provider/factory/route/guidance, external callbacks, UI effects, posting/dispatching, TerminalTail observers or long work. Bridge methods that forward externally cannot be called wholesale while holding the guard.

A callback that wins enters original A's deterministic mutation while A is eligible, then releases the guard; invalidation subsequently clears A. If invalidation wins, it marks inactive/invalid first, runs exact A's discontinuity and records completed clearing before releasing. The callback then cannot enter A or B. Invalidation failure still disables the host, but does not manufacture clearing evidence. Completed counter-exhaustion path clears pending/bound state in current source; an exception or unproved cleanup remains uncertain.

Host validity alone is insufficient for pre-trip same-host supersession: O has no read-only generation-only pending predicate. Calling bind/fail to discover stale generation already invalidates live authority. Select a narrow root-specific launch claim in the host boundary:

- On successful guarded beginLaunch, associate a fresh opaque claim with that root and returned owner generation. Retire the prior claim atomically.
- Every future beginLaunch, lifecycle loss, reinit and pending-launch cleanup participates in this boundary. A claim is only a disqualifier/ownership association; it never substitutes for observation's actual bind/manifest/trip checks.
- Before bind/fail, require the exact current claim and exact original owner. After trip binding also use isCurrentPendingLaunch on that owner before cleanup/effect.
- Cleared or superseded claims cannot mutate newer authority. Resume never restores a retired claim.
- If future placement cannot route all such mutations through this boundary, that placement fails review; add a narrowly justified observer predicate later rather than silently allowing speculative bind/fail.

This is one host/launch boundary, not a second navigation authority. A lifecycle clearing receipt is internal evidence tied to that generation/claim and completed owner mutation. It grants no SDK/readiness permission.

Required admission order remains:
root admission → initial step registration → watchRoot → root/host context → guarded valid-host beginLaunch → Thread/start escape.
If the guard fails after registration, settle through the registered local accounting path; do not start SDK work, invent a terminal tail, or call finishRoot directly.

## 6. Main effect boundary and queues

Registered WorkStep/QueuedAction → submit to process-owned main executor → actual closure → revalidate exact generation/owner/claim/SDK lineage → effect or reviewed stale no-op → action return → adapter accounting. Enqueue acceptance alone is not completion.

Use a process-owned main executor so dead Activity is not needed to deliver a stale diagnostic. Immediate runOnUiThread and queued execution must both respect D145/D150/D153 return/entry barriers. Recheck inside the actual closure even if admission/enqueue checked earlier. Rejected or ambiguously throwing submission follows uncertainty handling; accepted-but-dropped work remains live. No timeout fiction.

For ordinary guidance, all lifecycle state transitions and SDK effect entry are main confined. Under guard perform deterministic eligibility/owner checks, release, then execute the SDK boundary contiguously on main without suspension or external hooks. Never carry a Boolean grant to another thread/turn. View acquisition is from short-lived exact A attachment only; check again after any intervening external call. Delegate assignment is part of the authoritative block, not preparatory harmless work.

Capture immutable destination/options at admission. Read and fix safeDrivingAfterCancel mode at the valid same-A effect boundary immediately before selected use; never reread B or blindly reuse an admission-time mode that may have changed. Waypoint/buttons/destination/guidanceActive and text updates are all guarded A-local effects.

SDK throw or reentrant invalidation after an effect escaped is not rollback. Stop further app effects, retain required accounting uncertainty, and do not claim the SDK was stopped. This boundary protects future app entry only.

## 7. Root outcome and lifecycle matrix

The table describes future placement policy, not behavior already implemented. “Cleared” means completed exact-owner discontinuity/claim retirement, not just a Boolean flag or weak-reference loss. Escaped SDK operations retain callback/return obligations.

| Lifecycle | G4 | Ordinary pre-trip | Ordinary trip bound | Route pending | Guidance effect pending |
|---|---|---|---|---|---|
| onPause | Same token inactive; SDK lineage work may continue; delivered diagnostic may no-op. | Retire launch; after callback, supported STALE only with cleared evidence. | Clear observation; never resume same launch. | Wait for escaped route callback; no guidance; exact cleanup/no-op. | Delivered action rechecks and does not start guidance; escaped effect remains separately unresolved. |
| onStop | Remains inactive; same rules. | No new bind; cleared stale accounting. | No route/guidance reattachment. | Callback can settle registered chain, not revive launch. | No new guidance; no “wait until resume” revival. |
| onDestroy | Permanently invalid; final delivered diagnostic HOST_STALE. | No bind; ordinary STALE if no remaining authoritative cleanup. | Release unnecessary app payload; no host effects. | Preserve outstanding SDK obligation; no B owner/view. | Guarded no-op/cleanup if not escaped; escaped SDK not canceled by token. |
| onStart | Same surviving token still inactive during transition; no migration. | Discontinuity retires any prior launch. | No restored binding. | Same stale rule. | Same stale rule. |
| onResume | Complete discontinuity then active; valid G4 diagnostic may use same A. | Only newly admitted launch may start. | Old binding remains lost. | Queued old callback stays stale even if host active. | Old queued effect cannot start; claim/observation check rejects. |

G4 factory success after detach remains SUCCESS and legally transfers the selected route child. G4 factory STALE is unsupported; never fabricate failure to avoid accounting. Route may continue using retained exact trip under unchanged process/SDK lineage and selected main policy. Final diagnostic is optional product text but a tracked accounting action: actual delivered guard execution can explicitly record HOST_STALE/no-op and return normally. Merely noticing destroy elsewhere cannot settle an undelivered action.

Ordinary factory callback first applies existing callback validity/duplicate/contradiction rules. A well-formed success after exact lifecycle clearing may reduce to ORDINARY_WORKER STALE without storing/binding the trip, when no authoritative cleanup remains. Host loss cannot erase error+trip/null-null contradictions, dispatch-throw uncertainty or a missing callback. A real error remains an error path with exact-owner cleanup or evidenced already-cleared no-op; no wrong-owner fail call.

Reducer outcome is selected synchronously. If callback wins and selects SUCCESS, subsequent host loss does not rewrite it; retain the legal child and let that child perform its supported stale/no-submit path. Do not enqueue a reducer decision and pretend its later result changed the factory outcome.

Route/effect cleanup targets exact A only. If lifecycle already cleared pending state, the tracked cleanup action may deliberately no-op instead of failPendingLaunch, which would unnecessarily invalidate newer authority. If cleanup cannot be proved complete, keep uncertainty. No root may move route/guidance to B.

## 8. SDK lineage, delegate and escaped-work residuals

Host generation is not SDK initialization identity. Future roots must also retain an exact process SDK-lineage identity, invalidated before reinitialization starts. M's Activity-local success-time onSdkReinitialized alone cannot notify old A roots. B's fresh sdkInitialized=false illustrates why active A identity cannot authorize an old KNTrip after process SDK replacement.

Before SDK escape, invalid lineage prohibits retained-trip reuse; use only supported local stale accounting/cleanup where proved. After escape, wait for real obligations or remain uncertain/blocking. G4 success still needs its legal child; that child cannot submit an old-lineage trip merely because A is active. No old token or KNTrip survives process death; fresh process means fresh coordinator/host/SDK identity.

Two concrete residual integration gaps remain:

1. MainActivity installs itself into shared guidance delegate fields with no explicit matching destroy cleanup. Blindly clearing global delegates later is also unsafe if B has taken ownership. Future placement needs exact ownership-aware delegate detach/forwarding evidence; SDK lifecycle calls do not currently prove it. Outer host checks must precede bridge.beginLiveEvent and forwarding, not just inspect a false association afterward.
2. An already escaped guideNewDestinations internal continuation can retain A's view and operate on SDK guidance later. Replacing delegates with B while A's SDK continuation remains outstanding could expose B to an old operation. A host guard around the original app call cannot prevent this. Cancellation/serialization/ownership evidence for that SDK-owned interval remains a production integration blocker.

These are not newly claimed adapter/coordinator defects, nor a reason to execute the SDK now. They do not prevent an isolated dormant SDK-free guard implementation. They prohibit treating successful fake guard tests as full recreation or real-call authorization. No separate SDK-lineage implementation, delegate fix or production wiring is included in the next core task.

## 9. Terminal completion and release

Preserve capture-only TerminalTail observer: store the exact tail, do not perform host cleanup, UI, SDK calls or finishRoot inside notification. Outside notification, trusted root owner finishes only after exact accounting and required root-specific cleanup permit finishRoot(exactRoot). Host invalidation alone never finishes a root.

After successful finishRoot, clear detachable context slots: token/attachment access, owner/launch association, trip holders, observer/tail, commands and diagnostics where no longer needed. Callbacks retained externally may still retain a lightweight inert context; its slots must not retain payload/host graphs. Stale duplicate callbacks must not repopulate cleared slots. Before terminal, clear host/UI references immediately on invalidation and release trip payload when no future app operation requires it, without pretending ledger completion.

D153 close-refusal cleanup remains tracked; an already-cleared no-op still must satisfy the cleanup/action/enqueue-return barriers. Staged factory()/asyncStep() null and ordinaryWorker() false remain NON-AUTHORITATIVE returns. One stable adapter mediates each active gated lineage.

## 10. Narrow future SDK-free API and evidence gate

Conceptual shape only; no implementation in D156:

- Process owner creates generation once from weak/detachable host and exact original weak owner association; token constructor private, foreign tokens rejected.
- markInactive/markActive/invalidate accept exact token; lifecycle mutation and clearing receipt publication are serialized. INVALIDATED absorbs all activation attempts.
- A narrowly trusted deterministic-owner operation runs check plus owner mutation under guard; opaque root launch claims distinguish overlapping launches. No retained arbitrary effect callback is stored in the guard.
- Main effect inspection provides no durable lease: actual host promotion and all external work remain main-confined outside the monitor. SDK-free core models eligibility only.
- Missing referent, wrong token/process/owner, retired claim and incomplete cleanup have distinct fail-closed results; none becomes B/readiness authority.

Expected future files only:
`app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyHostGeneration.kt`
and
`app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyHostGenerationTest.kt`,
plus necessary provenance/status documentation. Naming can follow repository conventions. No MainActivity/KNApplication/adapter/coordinator/observation/B wiring.

Minimum deterministic fake matrix (future evidence; **not executed by D156**):

| # | Case | Required result |
|---|---|---|
| 1 | Active A ordinary callback | Mutates exact A owner once. |
| 2 | Invalidate A before callback | No bind/fail/owner mutation. |
| 3 | Callback wins lock | Mutation completes before invalidation; no split check/mutate. |
| 4 | Invalidation wins / callback waiting | Callback rejected; completed clearing visible. |
| 5 | Create B after A invalid | Old A cannot acquire B owner/view or activate A. |
| 6 | G4 queued diagnostic then destroy | Actual delivered action records HOST_STALE/no-op before settlement. |
| 7 | Ordinary success after completed clear | STALE, zero bind; malformed input remains contradiction. |
| 8 | Ordinary error after destroy | Exact cleared cleanup no-op; no B fail call. |
| 9 | Route callback queued before destroy | Delivered callback does not start guidance. |
| 10 | Guidance effect queued before destroy | No delegate/view/SDK effect. |
| 11 | Pause/resume same generation | INACTIVE→ACTIVE allowed, identity unchanged. |
| 12 | Resume after lost observation | Old launch claim stays retired; no guidance. |
| 13 | Repeated destroy/activate | Idempotent INVALIDATED; no revival. |
| 14 | Multiple roots on A | All reject after shared invalidation without root enumeration. |
| 15 | A/B independent generations | Invalidating A does not mutate B. |
| 16 | Missing callback / cleared weak attachment | Ledger remains live; no strong Activity/view fields or captured host closure. Use deterministic reference clearing/structural inspection, not flaky forced-GC timing. |
| 17 | Accepted but dropped action | Remains blocking; no timeout terminal. |
| 18 | Submit throws/rejects | Appropriate uncertainty; no successful delivery claim. |
| 19 | Fresh process owner | Old token rejected; no serialization replay. |
| 20 | Fake SDK lineage changes | Old lineage cannot be treated as host permission; core tests use opaque fake evidence only. |
| 21 | TerminalTail notification | Capture only; release/finish outside callback. |
| 22 | Same-host newer launch | Old pre-trip bind/fail rejected before owner authority invalidation. |
| 23 | Bound-trip mismatch | Read-only predicate rejects; no harmful fail probing. |
| 24 | Weak owner missing without clear receipt | Unavailable/uncertain, never fabricated stale cleanup. |
| 25 | Lifecycle mutation throws | Host disabled; cleanup not falsely recorded complete. |
| 26 | Immediate vs queued main action | Both recheck at execution; enqueue return is not action completion. |
| 27 | Reentrant fake external effect | No SDK/external effect under guard; subsequent effect stops on invalidation. |
| 28 | Terminal context release / late duplicate | Slots cleared, no repopulation or new owner access. |
| 29 | Foreign token/owner/claim | Exact-reference mismatch rejects even equal diagnostic IDs. |
| 30 | SDK-owned continuation after app return | Fake demonstrates guard has no cancellation power; no full recreation claim. |

Core tests can model fake accounting/executor boundaries. They must not modify adapter tests or imply real Android/SDK evidence. Required evidence is deterministic ordering, exact ownership, irreversible invalidation, retired-launch behavior, bounded app references and no external operation under monitor. Existing adapter evidence is retained, not recreated by an implementation-mirroring mock.

## 11. Decision record and preserved status

| Question | Decision |
|---|---|
| Concrete host-generation blocker? | YES: absent atomic original-host boundary. |
| Activity-local root storage sufficient? | NO. |
| Process coordinator remains accounting owner? | YES. |
| One generation per Activity / exact identity? | YES / YES. |
| Boolean validity sufficient? | NO. |
| One-way invalidation / destroy invalidates? | YES / YES. |
| Pause / stop permanently invalidate identity? | NO / NO; inactive and launch continuity lost. |
| Resume can reactivate same generation? | YES only if not destroyed; cannot revive INVALIDATED. |
| Resume restores observation continuity? | NO. |
| Host state separate from continuity? | YES. |
| Old callback uses B Activity / observation? | NO / NO. |
| Validation serialized with invalidation? | YES. |
| Simple precheck sufficient? | NO. |
| Host→observation lock order? | YES. |
| SDK/provider under host lock? | NO. |
| Main confinement useful / lifecycle and guidance entry serialized? | YES / YES within stated uninterrupted-main boundary, not escaped SDK lifetime. |
| G4 stale UI settlement? | YES after actual guarded delivery. |
| Ordinary factory STALE after invalidation? | YES only with exact clearing and no remaining cleanup; contradictions preserved. |
| Ordinary route/guidance attaches B? | NO. |
| Strong destroyed Activity retention required? | NO. |
| Weak/detachable preferred? | YES. |
| Original observation retained root-locally? | YES exact association/weak reference; NO unconditional strong graph retention. |
| D155 KNTrip contract preserved? | YES within unchanged process/SDK lineage. |
| SDK reinit survival proven? | NO. |
| Host recreation currently proven? | NO. |
| App-wide once enforced? | NO — OPEN / NOT ENFORCED. |
| SDK idle proven / real authorization? | NO / NO. |
| SDK-free host guard next? | YES, option A. |
| New smaller prerequisite displacing core? | NO. Delegate/SDK-owned continuation gaps remain later integration blockers. |
| Why smallest? | One dormant exact-host boundary tests app-controlled races without production or SDK effects. |
| Minimum evidence / expected files | Section 10; two SDK-free core/test files plus provenance only. |
| Changed docs | This audit, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. |
| Commit SHA | The containing docs commit; exact SHA and remote recheck reported in completion message (no self-referential commit field). |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN. |

D153 implementation/test head remains `794e7848041bdc99c3c630f6d55df1eea3d080fe`.
Existing CI run **36114333892**, job **108004750574**: Model **479/479 PASS, 0 FAIL**; Android full unit **PASS**; debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

D156 executed no tests/build/CI. Counts remain new15 / focused57 / relevant424 / Android @Test469 / unrelated Fuel45. Adapter product caller0; MainActivity/KNApplication/B integration0; production readiness/B permit issuer0/0. Factory expressions legacy3 + dormant B1 = total4. Version0.5.21/code50 unchanged. planning_dispatch=false; Fuel OFF. MASTER/PHASE unchanged.

## NEXT EXACT TASK

**GPT-6 Sol / Medium — Implement the SDK-free LegacyHostGeneration/guard core with deterministic fake lifecycle tests; NO MainActivity wiring.**

Scope is section 10 only. This is a future task, not executed here. No production integration, SDK/provider execution or readiness/permit authorization follows from this audit. Commit documentation, verify remote main, STOP.
