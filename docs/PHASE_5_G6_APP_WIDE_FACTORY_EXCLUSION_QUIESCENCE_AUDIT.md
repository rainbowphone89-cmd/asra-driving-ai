# Phase 5 G6 — D-142 app-wide legacy factory exclusion and quiescence design/evidence audit

Date: 2026-09-24. **DESIGN / DOCUMENTATION ONLY.** Direct main guard matched `f9307118b85601841df457332b12f10d0845ae98`. No implementation, source/test change, test/build rerun, SDK call, runtime wiring, readiness/permit issuance, APK/device or provider work.

## 1. Verdict and one successor

The exact legacy entry/continuation boundary is now specified for a later implementation. **App-wide once remains OPEN / NOT ENFORCED in current source.** The dormant B-only gate limits only its own seam; it does not control the three MainActivity expressions.

Select one next task: **GPT-6 Sol / Medium — implement a structurally dormant, SDK-free process-scoped factory exclusion/quiescence coordinator with deterministic offline tests and NO production integration or B permit arm.** This is the smallest independently implementable part of the boundary. It must not claim to have guarded MainActivity yet. Later all-site integration and production completion evidence remain prerequisites, followed by trusted readiness, permit/arming, executable provenance and independent audit. No current/synthetic S or physical SDK evidence is next.

F1–F5 keep D-141's established bounded closures. No concrete source defect reopens them. D-140 implementation remains `34f3a0855563419915e703c6fdc952f90c86a441`.

## 2. Read basis and fresh source inventory

Read MASTER v1.5 → PHASE PLAN v1.5 → CURRENT_HANDOFF → D-141 audit → D-140 provenance → current bridge/gate/readiness/owner → full relevant MainActivity factory/caller/continuation/lifecycle context → TEST_STATUS/FUEL/DECISIONS. D-125 §7 supplies the app-wide counted interval, and D-141 preserves the D-138/136/134/132/130 findings. Their already-closed mechanics are not reimplemented or retested.

Fresh guarded tree:257 entries, untruncated, no AGENTS.md. All81 non-test source/config files were scanned, including29 Android main Kotlin files. References below are exact current source line anchors; method names remain primary anchors if lines later move.

| Actual expression | Current anchor | Entry/continuation |
|---|---|---|
| Legacy G4 baseline | MainActivity.kt :725 | runG4KnsdkPoiProbe :657; reqPoiSearchAround :673 completion validates target then enters |
| Legacy G4 via | MainActivity.kt :761 | baseline factory callback :730 → baselineTrip.routeWithPriority :745 → route callback :748 → via factory |
| Legacy ordinary | MainActivity.kt :3171 | startGuidanceWithGoalPoi :3126 → launch :3153 → Thread :3170; starts at :3288 |
| Dormant B-only | BOnlyRealFactoryBridge.kt :121 | createDormant fixed invoker; no product caller |

**Legacy3 + dormant B1 = total4 expressions.** return@makeTripWithStart labels are not expressions. No other expression or caller was found in scanned source/config. Private methods below occur only in MainActivity. B-only caller0; production readiness issuer0; production permit issuer0; MainActivity/KNApplication B-only wiring0/0.

### Complete direct caller list and upstream routes

| Callee | All current direct calls | Reachable source flow |
|---|---|---|
| runG4KnsdkPoiProbe | :356 only | g4PoiProbeButton listener :354–357 |
| startGuidanceWithGoalPoi | :3108, :3123 only | startGuidanceToCandidate; startDeterministicTestGuidance |
| startGuidanceToCandidate | :2747, :3079 only | confirmed voice candidate; destination-search result button |
| startDeterministicTestGuidance | :2959 only | toggleGuidance when !guidanceActive |
| toggleGuidance | :413 only | guideButton listener |
| handlePhase4Confirmation | :1516 only | recognition listener onResults; LocalVoiceConfirmationParser, one matching decision |
| searchDestinationCandidates | :327 only | destination-search button; worker :3020 → UI :3029 → renderSearchCandidates :3048 |
| interpretPhase4Transcript | :1547 only | voice recognition when no pending candidate |

Voice entry is voiceButton :352 → ensureMicrophoneAndStartVoiceTest/startVoiceTest (including permission completion) → recognition listener. Interpretation uses local fallback or model worker :1594/UI :1597 → validated handlePhase4ActionPreview :1691 → NAVIGATE_TO resolver :1743, or scenario router :1841 → restroom :2214 / generic place :2498. Their provider/search/ETA workers and UI completions populate pendingVoiceCandidates, which require voice confirmation before :2747. Fuel input/scenario remains blocked and has no direct factory entry. Candidate previews at :2632/:2656/:2798 are TextViews, not extra navigation listeners. The search-result button :3065 either stores a waypoint and returns (:3075), or starts a candidate (:3079); a later final destination carries the optional waypoint through :3108.

Upstream model/search/ETA/UI callbacks do not possess factory authority. After close, even a stale confirmation or candidate button must be refused by the common legacy root admission before launch mutation, and independently at the actual factory entry. The coordinator is not a generic provider scheduler; upstream work that can only request a newly denied root need not hold a legacy call token.

### Lifecycle and multiple requests

sdkInitialized is Activity-local, initially false (:157), set true only in successful initialization UI completion (:1112). It is not an in-flight or quiescence predicate. onStart/onResume/onPause/onStop/onDestroy (:206–282) invalidate observation continuity and call SDK lifecycle methods; none cancels or proves settlement of factory/search/route work or joins ordinary workers. onDestroy destroys speech/TTS only. KNApplication installs SDK and handles termination; it has no admission owner today.

updateInteractionState :1249–1257 keeps guideButton enabled when navigationReady, and searchReady depends on !guidanceActive. Ordinary launch sets guidanceActive=false (:3161), with true set only later (:3234). No pending-factory mutex is present. G4 button has no in-flight single-chain gate. Multiple ordinary workers and G4 chains, including overlap, must be accounted for; UI disabling and launch-generation supersession do not prove one-at-a-time or SDK cancellation.

## 3. Counted interval and state owner

D-125's selected policy is **at most one app makeTripWithStart invocation total during one future authorized B-only interval**, with the intended B attempt as that one invocation. Initial A setup before the interval is outside the count. Zero calls is valid on fail-closed rejection; neither this design nor a reservation promises successful execution.

Choose a narrow process singleton `AppWideFactoryAdmission` (illustrative repository-fit name), with SDK-free exact state/opaque tokens. Application may host its lifetime later; Activity/View/Button must not own, recreate or reset it. A singleton is smaller than a new navigation service or broad Application refactor. It holds identities/enums/records, not Activity, SDK graph/trip/error, coordinates, callback closures or UI references.

Proposed production lifecycle:

| State | Legacy entry | Experiment meaning |
|---|---|---|
| LEGACY_ALLOWED | exact live legacy root/step may commit entry | B production permit still unavailable |
| CLOSING | no new root or new entry commit | earlier entered/entering calls and registered work remain tracked |
| QUIESCENT_RESERVED | no legacy entry | exact opaque quiescence reservation exists, not a call permit |
| CLOSED_UNAVAILABLE | no legacy entry | invalidated/uncertain/finished first-session policy; no reopen API |

A read-only NOT_QUIESCENT/QUIESCENT diagnostic is not authority. Transition CLOSING → QUIESCENT_RESERVED must test all records and install reservation atomically under the same process state owner; do not expose a separately reusable count-zero Boolean. An uncertainty may remain a blocking record in CLOSING or terminally close the experiment; both deny reservation.

For the first characterization interval select **no automatic reopen for the remainder of that process**, including B complete/fail/timeout/invalidation. SDK callback, UI, Activity recreation and a fresh profile cannot reopen. New process starts normal LEGACY_ALLOWED with B unavailable and a new unpredictable process identity; no old reservation/permit is imported or replayed. Dead-process SDK tracking need not be persisted as permission to resume. Other applications or server-side work are not controlled by this process state.

Preparation closes legacy admission first. Quiescence/reservation comes next. Only a separately reviewed readiness/permit mechanism can later begin the authorized interval. Reservation time is an exclusion boundary, not automatically the authorized interval start. Any authorized interval begins with exact permit arm after approved setup, then ends terminally on completion/failure/invalidation; exclusion stays closed afterward.

## 4. Minimal exact record model and API responsibilities

Use identity records, with counters only as derived diagnostics. An unqualified integer cannot represent a G4 route callback's future second-factory capability.

- **Process identity and exclusion epoch:** never caller Booleans; exact private identity in every token.
- **LegacyRoot:** kind G4_CHAIN or ORDINARY_LAUNCH, exact owner identity/epoch and finite stage. Admit G4 before reqPoiSearchAround; admit ordinary before beginLaunch/Thread creation. A root is not permission to invoke later.
- **WorkStep:** exact single-use provider/route/queued-worker/queued-effect continuation belonging to a root. Register before submission; claim once before its body; transfer to child steps atomically before retiring the parent. Refused submission known not to have escaped can retire; ambiguous submission/throw remains uncertain.
- **CallRecord:** separately represents ENTERING/IN_FLIGHT, normal invocation return, terminal callback claim and callback handler completion/child transfer. Neither root retirement nor first-callback receipt alone removes an entered call.
- **QuiescentExperimentReservation:** private exact process/exclusion generation identity; issued once only from closed admission and fully settled tracked work. It proves the defined source boundary, not SDK authorization, readiness or active-A identity.

Minimum conceptual API (names may be adapted; no actual arm API selected here):

| Operation | Contract |
|---|---|
| beginLegacyRoot(kind) | only LEGACY_ALLOWED; creates exact tracked root |
| registerStep(root, stage) / claimStep(step) | exact finite-stage single-use bookkeeping; register before scheduling; stale/duplicate claim fails |
| commitLegacyEntry(root, step, kind) | validates process/root/expected stage/current LEGACY_ALLOWED and creates ENTERING CallRecord in one critical section |
| recordInvocationReturn(call) | exact normal return; never alone signals SDK completion |
| claimTerminalCallback(call) | one-shot exact callback ingress; requires later production terminal-completion evidence, not arbitrary caller assertion |
| finishStep/transferStep and finishCallback(call, children) | exact once settlement; child responsibility registered before parent disappears |
| markUncertain(record) | blocks reservation; no timer-based delete/refund |
| beginExclusion() | permanently closes new admissions/entry commits for this process session; returns exact exclusion identity |
| tryReserve(exclusion) | same-lock check of all obligations + reservation installation, or NOT_QUIESCENT; no wait/spin |
| invalidateReservation(reason) | identity terminalization, leaves legacy closed and old cleanup records intact |
| inspect() | sanitized status/counts only, cannot authorize/reopen |

These are closed adapter entry points, not a product-facing “leave any token” or allowFactory flag. Wrong-process/root/kind/stage, copied or stale tokens and double leave/claim cannot decrement another record or recreate authority. A closed root may accept cleanup/settlement from its old exact step, but never new factory-entry authorization. If an old callback creates a known cleanup child, transfer records it before parent release even while CLOSING. A lost registered step remains blocking; no fabricated completion.

## 5. Actual factory boundary and concurrency linearization

Select **A: a narrow common LegacyFactoryEntryGuard immediately around each of the three existing legacy expressions**, sharing the coordinator. Keep each source expression visible and preserve its arguments/callback behavior when legacy is allowed. A future adapter owns token issuance/settlement; product code cannot obtain a deferred callable permit. A central generic navigation wrapper is a larger refactor and merging B-only callback mechanics is unnecessary.

There must be two checks: early root admission limits new work; the final guard controls actual SDK entry. A queued worker or route callback captures only a root/step identity, never a pre-approved “call later” Boolean.

**Critical distinction:** the final entry linearizes at creation of an ENTERING record immediately before the lexical SDK invocation. Prepare graph/arguments before this point. Between commit and invoke there must be no user hook, queue dispatch, suspend, context sampling or arbitrary callback. Do not return a reusable call permit. A CPU thread can still be preempted between instructions. If close wins before commit, invoke is forbidden. If entry commit wins before close, the record is already ENTERING and blocks quiescence until settled—even if physical SDK invocation occurs after the close request. The guarantee is no post-close *new entry commitment* and no legacy call in the reserved/authorized interval, not the impossible claim that a stop request retroactively cancels a committed call.

This answers the close-to-arm race without holding a coordinator lock across SDK execution:
- Admission validation, ENTERING registration, close, child transfer, settlement and reserve each use the same short lock/serialized state owner.
- Do not hold it across SDK calls, callback bodies, owner monitor, UI work or waiting; no latch/join. A callback may be synchronous or occur on another thread.
- Reentrant synchronous callback cannot establish quiescence before invoke returns normally: invocation-return and callback-handler/child bookkeeping remain outstanding.
- If SDK invocation throws after entry commit, entry/completion is uncertain unless exact adapter evidence proves otherwise; do not “finally decrement” it to zero.
- A delayed final check occurring after close rejects. A pre-close ENTERING record paused indefinitely remains NOT_QUIESCENT. There is no timeout shortcut.
- Last settled record and reservation publication are serialized with the already-closed admission state. No count0 → new entry → reserve window exists.
- Coordinator never calls back into ActiveGuidanceObservationState while holding its lock. Later B-gate integration must specify compatible lock ordering and avoid check-reservation/consume-gate TOCTOU; it is not implemented or finalized here.

Source integration later must prove all3 legacy call expressions cross this boundary and every path registers/transfers records before async submission. Simply implementing this class while leaving raw MainActivity entries untouched proves only a dormant primitive, not app-wide exclusion.

## 6. Pending work and quiescence classification

For this first experiment use conservative tracking. Quiescence means: admission already closed; no committed entering/in-flight call; no unresolved terminal-completion uncertainty; no admitted root or unretired factory-capable step/worker; no executable token authorizing a later call; no known queued legacy effect capable of replacing the experiment's active A. Multiple roots are assessed together.

| Current pending state | Factory capability / quiescence treatment |
|---|---|
| G4 around-search pending | registered chain step can reach #1; NOT_QUIESCENT until callback acknowledges closed admission and retires, or proven never-submitted cancellation |
| G4 target accepted / first entry pending | root/step retained; final guard blocks after close; retirement required |
| G4 #1 entering/in-flight / callback pending | entered call record blocks; no cancellation inferred |
| #1 callback handling | still tracked until handler completes or atomically hands off baseline route step; callback receipt is not chain completion |
| Baseline route callback pending | future #2 capability; NOT_QUIESCENT even when #1 is settled |
| #2 pending | independent final guard rejects after close; step retires without SDK entry |
| #2 entering/in-flight / callback pending | blocks until exact settlement; no third factory, but entered call still matters |
| Final G4 via-route/UI diagnostic after #2 settles | no future factory or active-A mutation in current source; may be detached as nonauthoritative diagnostics after capability retirement; may be suppressed for stale Activity. Does not certify zero SDK internal route/network work |
| Ordinary root/launch created, Thread queued | tracked worker step; close revokes entry eligibility, but worker must acknowledge refusal/retire (or provable unsubmitted cancellation); lost worker remains blocking |
| Ordinary factory entering/in-flight/callback pending | blocks; launch supersession is not SDK settlement |
| Ordinary trip bound / route callback pending | no additional factory, but later guidance start can replace A; retain an effect continuation through route callback and queued UI handling |
| Ordinary route UI queued | can call guideNewDestinations/initWithGuidance :3255/:3261; blocks preparation until settled or verifiably rendered inert before those effects |
| Error/status-only UI task | may remain if no factory/admission/A-changing capability; never mints/reopens tokens |
| Upstream search/model candidate UI | can offer a new root request, which closed admission rejects; cannot bypass root/actual-entry guards |

For a pre-close G4 #1 that later completes, future integration should suppress creating new baseline route work once closing is observed, retiring the chain after call settlement. If route work was already submitted (or callback raced ahead), its tracked continuation still must acknowledge refusal of #2 at the actual guard. Both schedules are safe; do not rely only on the earlier suppression check.

Ordinary continuation classification adds no global “freeze active guidance” service. It identifies outstanding *legacy launch effects*. Future integration must either wait for that setup to become settled observed A, or conclusively suppress its pending launch effects and invalidate/reacquire A through the existing owner contract. A route/UI callback returning after requesting asynchronous guidance start is not automatically proof that active A is established. Expected launch acknowledgement remains an explicit unresolved setup dependency before real permit arm. Normal ongoing navigation observations still invalidate exact B lineage as already designed; they do not reopen legacy admission. Reservation alone never certifies A/readiness, and their eventual pre-arm revalidation is separate.

## 7. SDK completion uncertainty and late callbacks

Current source provides callback functions, not a reviewed cancellation or “no more SDK work/callbacks” contract. **Already-entered call cancellation: UNKNOWN / not established.** SDK call return, first callback receipt, Activity destruction, generation supersession, ASRA timeout or clearing a local counter does not prove SDK settlement.

The future adapter may retire an entered CallRecord only when its pinned completion contract supports terminal completion, the invocation-return condition is satisfied, callback handler responsibility is settled/transferred, and no remaining app-authoritative continuation can use it. The primitive can be tested using explicit simulated terminal events; those are not production issuers. No real completion adapter or reservation issuer is authorized by the next primitive slice.

If an authoritative late terminal callback remains possible from an alleged “settled” entered call, the quiescence certificate was invalid. A wrapper's one-shot stale-callback rejection prevents a late duplicate from reentering factory, but does not prove the SDK cannot physically invoke the closure again or is idle on a server. Without adequate terminal-completion evidence, that call remains uncertain and production reservation/arm is blocked. A physically delivered already-classified duplicate may only be ignored; it cannot create new source authority. Do not equate duplicate suppression with cancellation or proof of no late callbacks.

An accepted-but-never-completed provider/route/factory step is NOT_QUIESCENT indefinitely or closes the attempted experiment. ASRA may abandon its UI wait, but cannot certify that SDK stopped. No sleep duration, local deadline or “callbacks normally happen once” assumption produces quiescence. This uncertainty does not block building/testing an SDK-free dormant coordinator, but blocks claiming real app-wide enforcement/authorization from it.

Exclusion counts app factory invocations and known callback/continuation state; it proves no zero-network, no internal retry, no billing, no server-side processing or universal SDK idle property.

## 8. Reservation, lifecycle and B-only composition

The opaque reservation binds the exact process instance, closed admission generation and one reservation identity. It contains no candidate, SDK data or arbitrary allow Boolean. No automatic replay, second reservation, reopen or reset button is selected for this first process session.

Any violation/new legacy work after reserve, unexpected authority mutation, process replacement, or later relevant host/lifecycle invalidation terminalizes reservation and keeps admission closed. Ordinary Activity recreation must not lose old in-flight/chain records; a future host attachment generation can invalidate B eligibility/reservation without reopening. Cleanup callbacks retain only the old exact record identity and can settle that record, not mutate a fresh authority. Destruction cannot discard an unresolved SDK record.

**Two independent responsibilities remain:**
- App-wide coordinator: no competing legacy factory path in the reserved interval, and exact exclusion lineage.
- BOnlyExperimentGate: one exact eligible B invocation, no refund or second consume.

The B-only bridge remains separate from the legacy guard. A future reviewed consume path must validate the exact still-current reservation together with trusted readiness, owner/profile and the existing once gate, with an atomic ordering that prevents reservation invalidation being missed before commitment. Reservation alone must fail to arm/invoke. The reservation must not be a new product Boolean that bypasses F1–F5. No production readiness transport, permit shape/issuer or actual arm API is finalized here.

Failure of B after consume never automatically opens legacy admissions. Restoring normal operation within that process is outside the first characterization policy; restart begins unarmed with new identities and cannot reuse old B authorization. Permanent no-reopen within a session is the smallest safe policy for this design, not a general navigation product policy.

## 9. Deterministic future evidence matrix (NOT executed)

Use a fake invoker, controlled callback/worker queues and exact event ordering. Assert actual invocation counts and identity state, not just UI status or counters. No real SDK call is needed.

| Case | Required assertion |
|---|---|
| 1. G4 #1 enters before close | call record blocks reserve until supported terminal settlement |
| 2. G4 admitted/search pending, close before #1 commit | #1 SDK count0; exact step/root retires on refusal |
| 3. #1 callback/route after close attempts #2 | #2 SDK count0; chain transfer has no untracked zero gap |
| 4. #2 committed before close | blocks reserve independently of #1/root completion |
| 5. Ordinary Thread queued then close then entry | SDK count0; worker acknowledges refusal and retires |
| 6. Ordinary entered before close | superseded launch alone cannot settle call |
| 7. G4 and ordinary overlap | one completed root cannot reserve while other remains |
| 8. Multiple ordinary workers / multiple G4 roots | exact set tracked; all required settlements before reserve |
| 9. Last outstanding record settles | only already-closed state can atomically reserve |
| 10. New root/legacy entry after close | rejection; no SDK call/token |
| 11. Simultaneous final enter vs close/reserve | one linearization; committed entrant blocks reserve, otherwise entry denied |
| 12. Reserve while pending / after complete settlement | rejects / exact single reservation |
| 13. Activity recreation | same process coordinator/records stay closed; eligibility invalidates, no reopen |
| 14. Process replacement | old root/call/step/reservation tokens reject; B unavailable |
| 15. Late duplicate/stale callback | no second leave, no child mint, no reopen/invoke |
| 16. Lost chain/worker/route continuation | remains NOT_QUIESCENT; timeout cannot release |
| 17. B-side simulated eligibility without exact reservation | rejected; no production gate arm API introduced |
| 18. Reservation alone with unavailable B gate/readiness | cannot invoke; SDK count0 |
| 19. Entry commit pre-close, preempt before invocation | ENTERING blocks reserve throughout; not misclassified queued/revoked |
| 20. Callback synchronous before invoke returns | no premature settlement/reservation; nested G4 transfer tracked |
| 21. Invocation throws/no callback/contradictory completion | uncertainty prevents reserve; no refund/count deletion |
| 22. Parent callback → route child transfer race with close | no temporary zero; new factory commit denied |
| 23. Wrong token/process/stage and duplicate completion | exact rejection, other root unchanged, no underflow |
| 24. Ordinary route/UI pending changes A | effect remains blocking or verified inert; reservation does not imply ready active A |
| 25. B failure after later simulated consume | no automatic legacy reopen |
| 26. Post/reschedule failure before vs after escaped submission | only proven not-submitted work retires; ambiguous work blocks |

A future integrated wrapper evidence phase must also enumerate all3 legacy source sites and verify no direct bypass. The primitive tests must label fake evidence and avoid claiming the current Android app is protected.

## 10. Baseline evidence retained

D-140 exact implementation `34f3a0855563419915e703c6fdc952f90c86a441`, run36028482022/job107730950860: model479/0 PASS; Android unit PASS; debug build PASS; artifact upload FAIL—storage quota; overall FAILURE. Relevant340 =333 preserved+7 new; full source inventory385 minus unrelated Fuel45. These are annotation inventory plus successful aggregate unit task, not testcase-by-testcase transcript. D-140's intermediate failed assertion run remains correction history only.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

D-142 adds zero source/tests and zero newly executed PASS results. F1–F5 remain closed only in established scopes. App-wide once OPEN/NOT ENFORCED; product/runtime B-only caller0; production readiness/permit issuer0/0; real SDK characterization NONE; real call authorization NO. Version0.5.21/code50; MASTER/PHASE v1.5; G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF.

## 11. Decision table and implementation boundary

| Question | Decision |
|---|---|
| All legacy expressions found / count | YES / 3 |
| G4 future-factory continuation mapped | YES |
| Ordinary pending-entry race mapped | YES |
| UI-only exclusion / Activity Boolean sufficient | NO / NO |
| Actual entry guard / shared process owner required | YES / YES |
| Close-before-quiesce / quiescence-before-arm | YES / YES |
| Atomic reservation boundary required | YES |
| Already-entered SDK call cancellable | UNKNOWN; no current evidence |
| Unknown in-flight allows arm | NO |
| G4 #1 in-flight / pending #2 blocks quiescence | YES / YES |
| Ordinary queued worker | entry denied after close; tracked until acknowledged/proven unsubmitted; lost remains blocking |
| Late old callback may reenter after close under design | NO new entry commit; prior committed ENTERING remains blocking (§5) |
| Multiple chains accounted for | YES |
| Restart reuses reservation | NO |
| Recreation loses exclusion under design | NO |
| Reservation authorizes B by itself | NO |
| B gate / readiness separately required | YES / YES |
| Current app-wide once enforced | NO |
| Real authorization justified | NO |
| Current S / synthetic S / physical evidence / SDK execution next | NO / NO / NO / NO |

**Selected next scope:** dormant SDK-free coordinator/state machine and isolated offline tests only. No MainActivity/KNApplication edits, production SDK wrapper, bridge/gate/readiness wiring, real close button or production reservation/permit issuer. An ordinary process singleton may exist as unreachable structure with safe unavailable experiment defaults; isolated test factory/realm simulates close/reserve/settle without reaching production KNSDK. Keep no product caller. Preserve existing340 relevant regressions and derive additional test counts from actual inventory. Later source integration at all three sites is required before app-wide enforcement can close.

Why smallest: root/step/call/close/reservation mechanics can be implemented and tested independently of SDK, Activity and trusted readiness. Inserting real wrappers now would require a separate production settlement adapter and lifecycle integration proof; combining them with readiness/permit is unnecessary. The unknown SDK terminal behavior is a later integration/authorization prerequisite, not a reason to invent cancellation or skip this deterministic core.

Changed documents: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. No ASRA_DECISIONS update is needed: D-125's app-wide policy is retained and this audit records the proposed exact design. MASTER/PHASE, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE are unchanged. Final documentation commit/main is reported after verification.

### NEXT EXACT TASK

**GPT-6 Sol / Medium — implement the structurally dormant SDK-free app-wide legacy factory exclusion/quiescence coordinator and deterministic offline tests, with no production integration or B permit arm.** Apply §§3–9 and §11. Do not implement this successor in D-142. Commit this audit's documentation, verify remote main, STOP.
