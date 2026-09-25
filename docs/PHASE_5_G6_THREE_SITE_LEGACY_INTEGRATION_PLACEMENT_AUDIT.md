# D-152 — Three-site production legacy integration placement/evidence audit

Date: 2026-09-25. **AUDIT / DOCUMENTATION ONLY.**

## 1. Verdict, guard and evidence boundary

**Decision B: production integration is not ready. The earliest independently actionable prerequisite is a narrow SDK-free terminal settlement/root-completion notification and tracked close-refusal cleanup extension.** D143 coordinator and D150/D151 bounded gate proofs remain accepted. This is a newly established placement/API insufficiency, not a reopening of the D149 race.

First direct remote-main read, before any repository mutation, matched exactly **f968a3dd7e617d2a7dd29696efaebf565655a9a8**. D150 source/test head remains **9225d3c02d6a01f0c9f1b2b943f57a1eaa6c7d43**. Required documents/source were fetched in the requested order, followed by fresh inventory and targeted official-reference reads. Current tree is untruncated, with no AGENTS.md. All 31 main and 24 test Kotlin files were inventoried; no other src Java/Kotlin location was found. Main source blobs match D150; implementation→guarded-main comparison contains docs only.

Evidence labels used below:
- **SOURCE**: exact current repository behavior.
- **PROPOSED**: selected future placement/contract, not present integration.
- **OPEN**: required supporting evidence or API not yet available.
- Official references support only the narrow statements in §9; no SDK execution or fresh binary execution/inspection is claimed. D125/D145 pinned static evidence is inherited and explicitly bounded.

Anchors at guarded main:
- **M** = app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt
- **S** = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt
- **C** = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/AppWideFactoryAdmission.kt
- **O** = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt
- **T** = app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt

D152 changes documentation only. No source/test/build/CI execution, MainActivity/KNApplication/B change, runtime integration, readiness/permit, SDK/provider/device/APK, current/synthetic S observation, Fuel/AWS/secrets/quota or version/model/product change.

## 2. Fresh expression and caller inventory

| Expression | Current source | Exact enclosing path |
|---|---|---|
| G4 baseline factory #1 | M725 | runG4KnsdkPoiProbe → accepted around-search target |
| G4 via factory #2 | M761 | first factory success → baseline route success |
| Ordinary factory #3 | M3171 | startGuidanceWithGoalPoi → Thread body |
| Dormant B factory | BOnlyRealFactoryBridge.kt121 | createDormant fixed invoker, separate gate; no product caller |

**Legacy3 + dormant B1 = total4.** No new raw expression is proposed. All three legacy expressions remain visible but must later be lexically inside the owning adapter's submission boundary. Return labels are not expressions. No B expression moves into legacy ownership.

| Callee | Fresh direct calls | Upstream source path |
|---|---|---|
| runG4KnsdkPoiProbe | M356 only | g4PoiProbeButton listener |
| startGuidanceWithGoalPoi | M3108,3123 only | startGuidanceToCandidate; startDeterministicTestGuidance |
| startGuidanceToCandidate | M2747,3079 only | accepted voice confirmation; destination result button |
| startDeterministicTestGuidance | M2959 only | toggleGuidance when guidanceActive=false |
| toggleGuidance | M413 only | guideButton |
| handlePhase4Confirmation | M1516 only | SpeechRecognizer onResults and local confirmation parsing |
| searchDestinationCandidates | M327 only | searchButton → worker M3020 → UI M3029 → renderSearchCandidates |
| interpretPhase4Transcript | M1547 only | voice result without pending candidate → local/model interpretation |
| handlePhase4ActionPreview | M1568,1610,1634,1670 | local/model/fallback result → validated NAVIGATE_TO or scenario routing |

VoiceButton M352 enters microphone/STT handling. NAVIGATE_TO M1743 performs candidate search; scenario routing M1841 reaches restroom or generic place search/ETA and candidate confirmation. Fuel remains blocked, not a hidden factory path. Candidate preview TextViews are not additional navigation listeners. Search button selection M3068–3075 may only store a waypoint and return; final destination selection reaches M3079. Upstream REST/model/ETA workers can request a new root later but must never possess a deferred factory permit. Closed root admission rejects that later request.

M2735–2746 currently announces DISPATCHED/starting and speaks before common navigation entry. Future admission refusal must replace that claim with a fixed blocked status and suppress premature “starting” speech until root admission has succeeded. This is admission UI feedback, not a staged adapter-null interpretation. Candidate/preparation code may remain outside the root when it cannot mutate launch authority or escape async work.

Multiple G4 clicks/ordinary launches can overlap. M1249–1257 is not a pending-launch mutex; guidanceActive is false during M3161 setup. No button or Activity Boolean substitutes for coordinator accounting.

## 3. Process owner, root context and allowed API surface

### Exact selected ownership

**Choose the existing action-layer AppWideFactoryAdmission.dormantProduction() singleton as the only future process coordinator.** MainActivity accesses it through one narrow root-context admission helper; KNApplication stays unchanged. A second Application-owned coordinator, new NavigationManager/service, or Activity-created isolatedTest coordinator is unnecessary. Fresh process creates fresh identity; no persistence/replay of roots, exclusions or reservations. A new process does not prove old server/network work canceled.

**Choose callback-captured root contexts (option A), with process ledger retention of opaque root/step/call records, not a global active-root registry.** An Activity field alone is insufficient; it may reference current host binding for new admissions but must not be the lifetime owner of old accounting. Missing callbacks may make a context unreachable, but C still retains its unresolved records and cannot reserve; collecting a closure is not settlement.

Proposed narrow LegacyRootContext:
- immutable exact LegacyRoot, RootKind and one stable LegacyTerminalSettlementAdapter;
- exact process coordinator reference (the shared singleton), never a copied permission Boolean;
- exact host-generation token and, for ordinary launch, exact ActiveGuidanceObservationState owner;
- immutable command values: start/goal/ordered vias, captured priority/avoid settings, destination/waypoint display labels;
- one-assignment launchGeneration after admitted beginLaunch;
- only finite stage-local owned values/slots needed for the current lineage, with explicit synchronized publication and release. Raw SDK retention is restricted by §8–9, not approved merely by being in this object.

Every child/queued action/callback captures this same context. A selected staged continuation must not construct another adapter, even after Activity recreation. Separate roots may own separate adapters sharing C. Production closures/SDK objects never enter C fields. A process-scoped map of SDK graphs or Activities is not selected.

### Allowed coordinator calls outside the adapter

Only the narrow admission/root-tail helper may:
1. obtain dormantProduction;
2. beginLegacyRoot with fixed kind;
3. registerInitialStep with matching G4_AROUND_SEARCH or ORDINARY_WORKER;
4. finishRoot for a proven uninitialized root (initial registration rejected before any effect), or from a future exact terminal-tail signal after all cleanup and ledger settlement.

MainActivity must not directly claimStep, finishStep, commitLegacyEntry, markUncertain or retireUnsubmitted on adapter-owned work. It must not independently call recordInvocationStarted/Return, claimTerminalCallback or finishCallback either. C.inspect is diagnostics only. Existing internal adapter close classification is not permission to introduce product polling.

Normal legacy integration does **not** call beginExclusion, tryReserve, invalidateReservation, arm B or issue readiness. A separately reviewed future experiment preparation owns exclusion/reservation. Normal process begins LEGACY_ALLOWED; accounting integration alone cannot enable B.

### Expected future reachability, not current counts

Select one MainActivity production integration consumer, one SDK-free root-context helper/owner type if needed by the completion extension, and zero KNApplication integration references. Two root creation paths (G4/ordinary) share one process singleton and create one adapter per root. There are **eight** logical adapter entry placements: G4 search, first factory, baseline route, second factory, final diagnostic; ordinary worker/factory, ordinary route, ordinary guidance effect (five G4 + three ordinary). The ordinary worker owns the third factory submission internally; it is not a fourth independent factory wrapper.

Exact future textual identifier counts depend on where that small helper resides and are not invented as implemented evidence. Required semantic counts: process coordinator instances1, root adapters1 per root, MainActivity integration consumer1, KNApplication0, production readiness/B permit0/0, factories3+1. Current integration/product callers remain0.

## 4. Admission, startup and partial failure

| Boundary | Selected future sequence | Refusal/failure behavior |
|---|---|---|
| G4 before M673 | Existing SDK-ready check; pure argument preparation; begin G4 root; register search; context; adapter.asyncStep → lexical reqPoiSearchAround | If root refused, provider0 and factories0; main-thread fixed G6 BLOCKED_LEGACY_ADMISSION / execution=OFF status. Do not replace normal mode with a new toggle. |
| Root admitted, registration loses to close | No provider/thread/launch or asynchronous UI has escaped | Exact uninitialized finishRoot; then fixed refusal status. No step cleanup needed because none exists. |
| Ordinary before M3150–3161 | Pure readiness/argument/observation-value preparation; root admission; register ORDINARY_WORKER; then beginLaunch and launch-state/UI mutation; then Thread construction/start | If root refused or registration refused, beginLaunch0, worker0, factory0; preserve existing active/pending navigation authority. Show launch blocked, do not call failPendingLaunch for a nonexistent new launch. |
| Ordinary preparation after registration | Put potentially throwing beginLaunch/start setup inside the future owned startup boundary, before actual Thread(body).start | Any ambiguous mutation/start failure leaves exact worker uncertain; cleanup cannot convert uncertainty into success. |
| beginLaunch returns invalid generation | O1685 can return -1 on counter exhaustion | No factory/Thread; explicit failed-start accounting required under live worker, no invented usable generation. |
| SDK/queue/Thread throw after possible escape | Owned record retained | Sticky uncertainty; no finally retirement or success notification. |
| Host stale before admission | Exact host binding fails | No root/launch/provider/worker. |
| Host loss after root admitted | §7 | Lifecycle invalidation never finishes SDK records. |

Argument getters/conversion should be prepared before commitment, and where possible before root creation. Remaining startup/slot initialization failure must stay represented by the registered initial step. The proposed use of ordinaryWorker.start may encompass owned beginLaunch/setup followed by Thread start, so synchronous failure is caught with the worker still live; fake coverage is required before placing it. No direct markUncertain escape hatch in MainActivity is selected.

Root admission before beginLaunch is reaffirmed. If close arrives after root/step registration, old admitted work remains tracked; eventual actual-entry commit still refuses. That can leave a real pending launch requiring cleanup even though no factory callback will ever arrive. §6 is therefore a necessary API prerequisite, not optional UI polish.

No queue/hook/logging/payload getter may sit between recordInvocationStarted and actual factory invocation. Prepare KNPOI arguments and continuation closures before adapter entry; submit performs only the lexical SDK expression and ingress binding. CPU preemption after commitment is covered by the existing CallRecord, not by cancellation.


## 5. Complete branch placement

These are future placements, not implemented wiring. Callback ingress first claims the exact callback token, then evaluates SDK getters/reducers; rejected duplicates evaluate neither payload nor effects. Application-error classification must not hide contradictory SDK error+result pairs. At every callback, error-only → ERROR_ONLY; neither error nor required result → MALFORMED_NULL; both error and result → CONTRADICTORY. A present empty search/route collection is distinct from a null result. Rows retaining the current source's combined error/null label do not approve that old conflation. For ordinary route only, a well-formed empty array is reduced to a copied application no-route error for the supported effect-child transition.

| G4 branch/current lines | Future owner and terminal responsibility |
|---|---|
| Search M673; error/null M679–692 | G4_AROUND_SEARCH asyncStep. Accepted error reduction copies diagnostic values; handler submits tracked diagnostic UI. No child; root completion waits for call return, handler and queue return/execution. |
| Search result M695–709 | Reduce exact search result inside accepted ingress. Genuine absent/ambiguous target is EMPTY with tracked UI and no child. Getter/schema failure is not benign EMPTY: preserve uncertainty. |
| Valid unique target M712–725 | Copy necessary POI/diagnostic data; transfer exact G4_FIRST_FACTORY child before dispatch. Same adapter factory owns expression #1. |
| First factory error/null M731–737 | ERROR_ONLY; tracked UI, no child. Contradictory pair/getter/handler throw uncertain. |
| First factory success M740–748 | Accepted trip and goal comparison belong to first call; SUCCESS transfers G4_BASELINE_ROUTE. Captured trip retention is OPEN (§8). |
| Baseline route error/null/empty M749–755 | ERROR_ONLY or legitimate EMPTY; tracked UI, no child. No via factory. |
| Baseline route success M758–766 | Reduce first-route distance/time into immutable metrics; prepare via arguments; transfer G4_SECOND_FACTORY before expression #2 dispatch. |
| Via factory error/null M767–773 | ERROR_ONLY with tracked UI; no child. |
| Via factory success M776–792 | Copy goal/via comparison evidence and transfer G4_FINAL_DIAGNOSTIC for via routing. |
| Final route error/null/empty M793–809 | Final asyncStep owns diagnostic queue including enqueue return and actual UI execution. No further factory. |
| Final route success M812–845 | Copy via metrics, compute delta from copied baseline metrics, format immutable diagnostic. Tracked UI, no child. No guidance operation. |
| Any missing callback, throw after possible escape, dropped UI queue | Exact live/uncertain record remains; lifecycle does not manufacture terminal evidence. |

M859–913 reflective extraction currently converts reflection failures to null. It cannot be reused unchanged as a truthful strict reducer: distinguish permitted absent/no-match data from getter/schema/invocation failure. Do not claim this audit has fixed it.

| Ordinary branch/current lines | Future owner and terminal responsibility |
|---|---|
| SDK/view not ready M3135–3140 | Before admission/launch mutation: fixed refusal, no worker/factory. |
| Admitted setup M3150–3168 | Exact context captures command and observation owner; beginLaunch only after root and initial step registration; start failure remains owned (§4). |
| Thread M3170–3288 | ordinaryWorker owns ORDINARY_WORKER. Its normal-start-return plus entered-body barrier transfers exact ordinary factory work. Expression #3 is only its supplied committedFactory submission. |
| Factory error/null M3177–3190 | Accepted reduction copies error code/message. Tracked queue performs exact pending-generation cleanup and UI; no child. Queue lifetime participates in completion. |
| Factory success M3192–3194 | Before bindPendingTrip, verify same live host and exact observation owner/generation under selected host guard. Valid binding → SUCCESS to ORDINARY_ROUTE. Truthfully stale accepted callback → STALE no child; no replacement-host mutation. |
| Route M3197–3204 | ORDINARY_ROUTE asyncStep. Accepted ingress handles payload before queued UI. A stale generation is STALE only after required exact cleanup/accounting, never merely because Activity disappeared. |
| Route error/null/empty M3206–3214 | Error and valid no-route application outcome must reach ORDINARY_GUIDANCE_EFFECT child for pending-launch cleanup. Use supported ERROR_ONLY route transition for copied no-route diagnostic; do not use EMPTY that bypasses that child. Contradictory SDK pair stays uncertain. |
| Guidance unavailable M3217–3224 | Effect asyncStep's tracked UI clears exact pending launch and flags; no readiness issued. |
| Guidance available M3227–3271 | Effect step owns entire queued body: host check, delegate attachment, flags, waypoint changes, metrics/UI, initWithGuidance/guideNewDestinations. Copy route metrics before queue; KNTrip retention still requires evidence. |
| Guidance/init throws M3272–3283 | Distinguish known local pre-invocation failure from an SDK call that may have escaped. Existing runCatching cleanup does not prove SDK rollback; ambiguous escaped operation remains uncertain even if UI cleanup succeeds. |
| Close refuses actual factory after beginLaunch | No SDK callback will arrive. Current API cannot track needed cleanup and final notification (§6); integration blocked. |
| Host detaches while queue waits | Actual delivered action rechecks original host token and performs permitted no-op/owned cleanup; missing delivery is not complete (§7). |

Every exit above either precedes admission, settles via the adapter, or leaves an explicit live/uncertain owner. No root finish from callback handler, Thread finally, onDestroy, adapter immediate null/false, or inspect-size polling.

## 6. Concrete smallest blocker: terminal notification and refused-entry cleanup

**Current terminal zero-child completion signal: NO. Current close-refused factory completion signal: NO. Current adapter-only common production root finish protocol: NO. Coordinator change required: NO.**

S145 invokes user handler before setting handlerReturned and finishIfReady. A handler's finishRoot is therefore too early. With synchronous callback-before-return, S158–161 later supplies the missing return barrier. With delayed queued work, S84–90 can supply the last execution or enqueue-return barrier. S166–180 transfers/removes the record only once all barriers hold, then dispatches children; zero children exposes no event. An external method-return wrapper also misses a continuation initially STAGED and later drained by dispatchChild. Tests can manually call finishRoot using their known scheduler; production has no equivalent exact signal.

S237–245 is independently concrete: committedFactory returns null after exclusion closes; non-LEGACY_ALLOWED removes the claimed step with finishStep(empty), then returns null without constructing an Operation, running cleanup, or notifying a tail owner. Ordinary beginLaunch may already exist. Immediate null cannot distinguish this from staging/rejection, and pending cleanup cannot be authorized by that null. Scheduling cleanup after step removal also loses the accounting boundary protecting cleanup.

An elaborate wrapper around every sink, queue and method exit might reconstruct a second completion ledger, but that is not the existing adapter contract and is not selected. Inspection polling/retry is explicitly rejected.

### One narrow SDK-free prerequisite

Add an exact, one-shot **terminal-tail completion notification plus tracked no-invocation cleanup contract** to the adapter, with fake tests only:

1. Publish terminal notification only after successful zero-child transfer/removal and all relevant return/callback/handler/queued-return/queued-executed barriers. Child-producing settlements publish no root-tail completion.
2. Carry exact root/lineage identity in an immutable SDK-free terminal result. It is not readiness, a B permit, SDK-idle evidence or authoritative immediate return.
3. For close-refused actual entry, retain the exact claimed step while a predeclared no-invocation cleanup hook completes, including queued cleanup return and execution if used. Only then remove the step and notify. Null/false remain non-authoritative.
4. Hook/queue failure or missing delivery retains live/uncertain work; no successful signal. Startup failure cleanup may run only while its uncertain worker remains accounted and cannot clear uncertainty.
5. The root-tail owner may then call finishRoot for that exact root. A notification observer must introduce no SDK/async work after accounting removal. Notification delivery failure must leave the root blocking, not retrospectively resurrect a removed step or release an unrelated root.
6. Preserve D147 throw targeting, D150 atomic empty-gate publication/removal, selected duplicate rejection, nested gates, stable same-adapter mediation and coordinator close monotonicity.

This is a placement/API gap, not a claim that accepted dormant adapter tests fail. No typed immediate-disposition redesign, coordinator rewrite, payload project or lifecycle framework is bundled.

## 7. Host generation and lifecycle contract

A captured old Activity is not a current host. Select a narrow host-generation token with one-way invalidation; every root captures that exact token and original observation owner. Activity recreation creates a new token for new admissions only. **Old callbacks never attach to the replacement Activity.**

Lifecycle M206/220/236/252/267 already reports observation discontinuity. O1825 and O2321–2333 invalidate/clear pending and bound observation state; they do not cancel workers/SDK/queues. Future host policy must explicitly mirror relevant discontinuities, destruction and replacement, while allowing only new roots to use a renewed host. Activity-only root storage is insufficient; callback-captured contexts plus process ledger are selected.

Checks occur inside actual UI execution, not just before posting. Background bind/cleanup must serialize host-validity checks with invalidation through a narrow host guard; deterministic observation operations may occur under it. Select host→observation lock order, never inverse; invoke no provider/external callback under adapter/coordinator locks. Guard implementation and fake race evidence remain a prerequisite, not a proven current feature.

O1711 bindPendingTrip and O1729 failPendingLaunch invalidate live authority before their generation checks. A stale call is therefore not entirely side-effect-free. Check ownership before invoking them; never target a replacement observation owner. Same-owner generation invalidation semantics remain an explicit existing boundary, not an assertion that every stale call has zero effect.

| Detachment time | Required behavior |
|---|---|
| Before new root | Refuse with no new launch/provider/thread. |
| Owned work has not escaped | Settle only a supported local terminal path through its owner. No direct retireUnsubmitted bypass of an active gate. |
| G4 factory callback succeeds after detach | G4 factory STALE is unsupported. Preserve legal success transfer; its route child can take a supported local stale/no-submit path after actual child entry. Do not invent a factory disposition. |
| Ordinary factory returns after detach | Claim/reduce callback once; truthfully STALE only when original host/pending observation has been invalidated and no pending cleanup remains. No bind on new host. |
| UI action queued | Delivery must occur and recheck old token; legal no-op completes only when action and enqueue have actually returned. Dropped action stays live. |
| SDK already escaped or callback absent | Keep live/uncertain until real accepted evidence; onDestroy is not a callback. |
| Guidance call is already executing | Host loss does not prove rollback/idle; ambiguous effects retain uncertainty. |

Recreation is safe **conditionally under this proposed ownership/guard contract**, not proven by current wiring. Lifecycle host prerequisite YES; a broad new service is not necessary.


## 8. Payload ownership and return-barrier matrix

Categories: A = consumed during accepted ingress; B = copied to application-owned values before callback returns; C = retained across adapter normal-return barrier; D = retained for later SDK operation by existing usage. C/D are not automatically safe.

| Payload | Current use | Selected future policy / evidence |
|---|---|---|
| Search aroundResult | Reflection/extraction M695,859–913 | A→B. Reduce accepted result once into immutable target/match evidence; no whole result/list retained. Strict extraction failures uncertain. |
| Search entrance KNPOI and original/synthetic POIs | Used by both factories and via comparison | B where faithfully representable: preserve coordinates, name/address, poiId, rpFlag, linkFilterType, destinationType, indoor state and required evidence. Reconstruct only with verified constructor/setter semantics; four-field POI copy is insufficient. Existing SupportedDestinationReconstructor's diagnostic restrictions/name and null-rpFlag behavior are not general-purpose permission to reuse it. |
| Factory #1 KNTrip | baselineTrip.goal and routeWithPriority | A for value projection, C/D for real trip needed by route. Cross-return validity/thread/host lifetime OPEN. Scalar projection cannot call routeWithPriority. |
| Baseline route array/first route | Later distance/time deltas in via callback/UI | A→B distance/time and required diagnostics; never retain whole baseline SDK array/route solely for metrics. |
| Factory #2 KNTrip, goal/viaList | via route and final diagnostic | A→B comparisons/POI metadata; C/D real trip for route still OPEN. No viaList in queued UI. |
| Final/via route result | M812–845 diagnostics | A→B metrics and formatted/structured immutable diagnostic before queue. SDK array/route does not cross queue. |
| Ordinary trip | observation binding → route → queued init/guide | C/D already present in source, but existing usage is not proof of proposed broader delay/thread/recreation contract. Cannot replace with projection while preserving SDK method use. |
| Ordinary route result | first-route metrics M3244–49 | A→B metrics; queued guidance still requires actual trip independently. |
| error code/message | All callback error UIs | A→B before post; getter exception uncertain. No raw error object in UI closure. |
| Activity/observation/view | callback and UI closures | Root captures exact old host token/owner; main-thread delivered action checks token. No handoff to new Activity; release finite slots after settled work where possible. |
| Queued action/arguments/settings | UI and later submission | Immutable root-local values and one-shot tracked closure; priority/avoid choices captured at admission, not reread after user changes. |

**Search/route/error copying is required. Trip retention remains an independent evidence prerequisite.** A root context may retain only explicitly justified data, not arbitrary raw SDK graphs until finishRoot. This audit does not assert that references becoming unreachable cancels pending work.

## 9. SDK callback ordering and lifetime evidence

Inherited pinned D125/D145 evidence concerns KNSDK 1.12.8-hotfix02: AAR SHA256 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f, classes.jar SHA256 c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6. No new binary inspection/execution occurred in this audit. Pinned factory main-post evidence is not a general return-before-callback proof.

Ordinary calls the factory on a background Thread. That thread can post to main and be preempted before returning while main runs the callback. A main-thread post therefore does not exclude callback-before-caller-return. G4 callback-thread ordering is not universally established. Even proving one main-only factory path would not establish trip validity across all later route/guidance/lifecycle delays, nor justify removing synchronous callback defenses.

Official references read 2026-09-25:
- [KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html): trip factory callback shape and SDK entry points; no reviewed blanket lifetime guarantee.
- [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html): routeWithPriority operates on KNTrip and provides asynchronous result; a scalar cannot substitute for that receiver.
- [Android UI driving guide](https://developers.kakaomobility.com/guide/android-ui/driving.html): ordinary create-trip/route/guidance usage supports intended trip use in that documented flow, not every adapter barrier, arbitrary cross-thread retention or recreated-host handoff.
- [KNPOI reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html): richer POI identity/properties require faithful projection/copy evidence.
- [Android Handler](https://developer.android.com/reference/android/os/Handler) and [Activity.runOnUiThread](https://developer.android.com/reference/android/app/Activity#runOnUiThread(java.lang.Runnable)): queued work runs on its handler thread; runOnUiThread may run immediately on UI. They do not order a background caller's method return before main's work.

**Inference:** pinned post evidence insufficient; KNTrip cross-return lifetime NOT PROVEN; ordinary trip lifetime not yet acceptable as a proven integration precondition. This is absence of sufficient evidence, not proof the SDK invalidates the object at callback return. A future payload/lifetime audit may close it using exact pinned contract/static ownership evidence without SDK execution. It is not selected as the next task because the SDK-independent completion gap already blocks even terminal error/no-payload paths.

## 10. Future minimum evidence and file scope

Nothing in this section was run or implemented.

### Selected narrow prerequisite tests

SDK-free adapter fakes must establish:
- zero-child completion exactly once for callback-before-return, return-before-callback, synchronous/delayed queue execution and enqueue-return order; missing callback/action never completes;
- staged entry's eventual terminal signal independent of its original null/false return; stage-wins/return-wins/lock-waiter and selected duplicate proofs preserved;
- child-producing transitions have no root-tail signal; nested descendant final tail has exact root identity;
- close before G4 first/second or ordinary commitment invokes factory zero times; tracked no-invocation cleanup is complete before notification; ordinary pending cleanup delayed/missing/throw cases;
- malformed/contradictory pairs, reducer/handler/queue/start/dispatch throw, callback-then-throw and start-body-then-throw cannot signal safe settlement; D147 exact uncertain child retained;
- duplicate/cross-root callbacks and notification reentry cannot finish foreign roots; notification failure leaves root blocking; no readiness/permit side effect;
- finishRoot succeeds only after the final owned action/cleanup and cannot reserve while any other root/call/step/uncertainty remains.

Expected implementation files for that future task: LegacyTerminalSettlementAdapter.kt and LegacyTerminalSettlementAdapterTest.kt; at most a small SDK-free terminal result/owner helper if justified (prefer same adapter file). Necessary provenance/status docs may record evidence. **No coordinator, MainActivity, KNApplication, B, SDK dependency or production wiring change is expected.** Existing relevant409/Android454 are inherited baselines, not a newly promised result. Any future test execution belongs to that separately authorized task.

### Later integration evidence, after prerequisites

Use fake provider/scheduler/host/observation/guidance facades; counters must observe actual submitted expression, getter, queue, cleanup and root tail, not merely return values.

G4 matrix: closed root→search0; accepted search→factory1 exactly1; error/no-target→tracked terminal UI/no factory; first factory success/error/malformed/duplicate; close before either factory→respective count0 and tracked tail; baseline success→second factory; via success→final route; final UI return/execution→root tail; host loss at search, first factory, baseline route, second factory, final route/UI; duplicate blocked before getter; missing callback/action remains blocking.

Ordinary matrix: admission refusal→beginLaunch0; accepted→beginLaunch1; startup/Thread throw and body-before-start-return; close-before-commit→factory0 plus exact pending cleanup; factory error; bind true→route, false/stale no foreign bind; route error/empty cleanup and stale UI; route success→effect; guidance unavailable; both guideNewDestinations and initWithGuidance success/failure; recreation at each boundary; missing work blocks; malformed pairs uncertain; root finishes once only after complete effect. Ambiguous SDK effect failure never becomes proof of idle.

Later production placement would necessarily change MainActivity and possibly a small root-context/host helper plus fake integration tests. It is expressly not the selected next task. KNApplication and B stay unchanged. Normal LEGACY_ALLOWED behavior must retain all three entry paths, captured route options, diagnostics and cleanup; exclusion refusal gains honest blocked status rather than premature DISPATCHED speech. No new product mode, hidden raw fallback, automatic exclusion or S/Fuel path is introduced.

## 11. Required decision table

| Question | Verdict |
|---|---|
| All3 legacy expressions mapped? | YES, §2/5. |
| All upstream/downstream async responsibilities mapped? | YES, source paths and owned branch matrix; implementation absent. |
| One process coordinator sufficient? | YES, existing singleton. |
| Stable adapter per root sufficient? | YES for gate mediation; not by itself for completion/lifetime/host safety. |
| Activity-only root storage sufficient? | NO. |
| Process/root context required? | YES: process ledger + captured root context; no global SDK registry. |
| Host generation required? | YES. |
| G4 root before search escape? | YES, proposed. |
| Ordinary root before beginLaunch? | YES, proposed. |
| All actual entries can be wrapped? | YES structurally, prerequisites still block wiring. |
| Raw bypass after future selected integration possible? | NO in inventoried paths if all placements hold; current raw paths remain unwired. Future source inventory must enforce it. |
| Duplicate blocked before getters/effects? | YES in selected adapter ingress placement; current MainActivity is not integrated. |
| Search payload policy? | Accepted strict reduction → faithful immutable projection; no result/list retention. |
| KNTrip cross-return lifetime proven? | NO. |
| Pinned factory post evidence sufficient? | NO. |
| Baseline route policy? | Copy distance/time and necessary evidence before callback return. |
| Via/final route policy? | Copy comparisons/metrics/diagnostic before queued UI; actual trip lifetime OPEN. |
| Ordinary trip lifetime acceptable? | NO as proven future-placement evidence; documented normal use is narrower. |
| Recreation safe with proposed ownership? | YES conditionally with exact host guard and fake evidence; not current runtime proof. |
| Old callback may attach to new Activity? | NO. |
| Terminal zero-child exact signal today? | NO. |
| Close-refused factory exact signal today? | NO. |
| Truthful common root finish with current adapter only? | NO; external shadow ledger not selected. |
| Need adapter completion notification? | YES, with tracked refused-entry cleanup. |
| Need coordinator change? | NO established need. |
| Need payload/lifetime prerequisite? | YES, still OPEN; not bundled next. |
| Need lifecycle host prerequisite? | YES, narrow guard contract/evidence still required. |
| App-wide once currently enforced? | NO — OPEN / NOT ENFORCED. |
| SDK idle proven? | NO — NOT PROVEN. |
| Production readiness/B permit issuers? | 0 / 0. |
| Real-call authorization? | NO. |
| Current/synthetic S next? | NO. |
| Physical SDK next? | NO. |
| Smallest blocker found? | YES: completion + no-invocation cleanup API gap. |
| Chosen option | B, narrow SDK-free prerequisite. |
| Why smallest? | Blocks error-only/no-payload and close-refused paths independently; existing C is sufficient; no production/lifetime project needed to repair this boundary. |
| Minimum evidence / future files | §10, adapter + its fake tests only as needed. |

## 12. Preserved status and exact next task

D150 existing run36106946185/job107981531972: Model contracts479/479 PASS,0 FAIL; Android full unit PASS; Debug build PASS; Artifact upload FAIL — storage quota; overall workflow FAILURE.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No rerun. D150 new focused5; focused42; relevant409; Android @Test454; unrelated Fuel45. D149 race remains CLOSED within accepted same-adapter/exact-lineage scope. D147 protection, isolated-test-only probe boundary and staged null/false NON-AUTHORITATIVE contract remain intact; no typed disposition prerequisite.

Current adapter product caller0; MainActivity/KNApplication/B integration refs0; readiness/B permit0/0; factories3+1=4. App-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO. G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF; version0.5.21/code50. MASTER and PHASE v1.5, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged.

Changed docs: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. ASRA_DECISIONS unchanged: selected placement remains blocked/proposed, not newly implemented reusable production policy. Commit identity is the containing Git commit; final remote ref is verified after the docs-only commit.

### NEXT EXACT TASK — one only

**GPT-6 Sol / Medium — SDK-FREE LEGACY TERMINAL SETTLEMENT COMPLETION NOTIFICATION / TRACKED CLOSE-REFUSAL CLEANUP — NARROW ADAPTER IMPLEMENTATION + FAKE TESTS ONLY.**

Do not combine production three-site wiring, payload/lifetime work, host implementation, coordinator redesign, B/readiness/permit, current/synthetic S, physical SDK, Fuel or quota work. This D152 audit stops after documentation commit and remote-main verification.
