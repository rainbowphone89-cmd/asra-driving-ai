# D299 — Original-A pre-activation SDK/map physical lifecycle forwarding and late-init catch-up

Date: 2026-10-01 Asia/Seoul. Requested profile: GPT-6.1 Sol / High.
Task: DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict and boundary

**D — EVIDENCE INSUFFICIENT. Production activation NO.**

The original-A physical forwarding safety contract is frozen below: an invocation-local negative turn identity suppresses stale next effects; SDK forwarding requires exact canonical L and original event custody; a separate exact retained-map predicate permits only physical resume/pause while H is deliberately inactive. Normal navigation freshness is not weakened. Existing closed APIs can express those safety boundaries through private outer composition.

The remaining blocker is authoritative **late-first-init catch-up cadence for pinned knsdk_ui 1.12.8-hotfix02**. Available official lifecycle descriptions and the actual pinned class bytes establish method purposes and some implementation behavior, but do not establish whether initialization after this same Activity has already resumed requires foreground, active, both in that order, or no replay; nor their required placement relative to installing/resuming KNNaviView. An implementation-ready catch-up sequence cannot be invented from current raw attachment code, an older tutorial, a method name or a happy-path fake. D299 therefore does not select implementation.

D298's logical lifecycle contract remains authoritative and unchanged. Temporary start/resume/pause/stop: R loss before F/H clear, V/t/record/raw retained, H denies use, G action0. Destroy: R loss → permanent F/H invalidation → V owner invalidation outside H→O; physical residue may remain, G action0. Resume: H inactive through required external work; exact completion only after the whole applicable sequence and bridge exit succeed. Lifecycle never resets C/L, releases G, repairs D290 debt, broadly clears D287 frames or authorizes active reinit.

No source, tests, configuration, policies or workflow were changed. No tests/build/CI/vendor/device/provider execution, AWS change or secret read occurred. Static hashing, class-file inspection, source/test-body reads and official documentation retrieval are evidence acquisition, not execution of vendor code.

## 2. Exact starting gate and evidence custody

Repository: rainbowphone89-cmd/asra-driving-ai.
Verified starting remote main: 70248016d4e1d7d2c5fecfaba9bd8e2aa4d46042.
Starting tree: 1641c38367878f10d7f0b8a6dd1d93824fa80d56.
Sole parent: 7f51c2e1cd4d0b9e9f86a18d6acb14f0ed66cf5a.

Fresh parent→start compare: ahead1 / behind0 / commits1; exactly docs4; D298 audit +286/-0, CURRENT_HANDOFF +12/-0, TEST_STATUS +12/-0, FUEL_ARCHITECTURE_CONTRACT +12/-0. Deletions0; all other file classes0. Start gate PASS. The fresh recursive tree contains460 entries, is untruncated, and has no AGENTS.md.

Controlling read order: MASTER v1.6 → PHASE MODEL v1.6 → authoritative current HANDOFF → D298 → D297 → D296 → D295 → D281 → D280 → D279 → D278 → D277, followed by current relevant sources. No broad historical reaudit. Cached inspection bytes were accepted only by Git blob hashing against this starting tree;82 files verified, including all49 main Kotlin and three main XML files. D278 and status documents with different trailing bytes were fetched at the exact starting SHA instead of treating cached endings as authoritative. MainActivity blob: cac5de5b8f50677a743da2a354fabad6345715a0; D296 focused test blob: 40898f5029b5f51e6160e5c978862a16d514e397.

Anchors: M = app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt; O = action/ActiveGuidanceSnapshot.kt; F/H/R/V/G/L/X = LegacyActivityHostCustody / LegacyHostGeneration / LegacySdkInitPresentationCustody / LegacyViewAttachmentIdentity / LegacyViewMutationExclusion / LegacySdkLineageHolder / LegacyGuidanceProcessContext. Current source line numbers below are from these verified bytes.

Relevant test bodies were read only: F first resume, poison, supersession, pause/stop/destroy token revocation; H original A/B separation and sticky failed clear; L exact success, failed init, pending/uncertain; V physical pairing and independent H eligibility. These support existing logical properties, not newly implemented D299 transport or vendor cadence. New execution0.

## 3. Fresh all-main physical inventory

H lifecycle product callers0 at starting main. The current raw lifecycle does not enter dormant F/H; its actual H state is therefore **not established by those calls**, rather than assumed CURRENT or INACTIVE. All calls below are external seams and must be treated as potentially throwing/reentrant; a postcheck cannot cancel a call already entered.

| Current caller | Physical call / target | Current gate | R/V/L/H evidence | Failure handling | Next work |
| --- | --- | --- | --- | --- | --- |
| onStart M2383–2395 | M2389 KNSDK.handleWillEnterForeground; process singleton | sdkInitialized M2388 after O/super | none of R/V/L; no F/H placement | SDK throw propagates; end in finally | bridge end; log |
| onResume M2397–2411 | M2403 KNSDK.handleDidBecomeActive; singleton | sdkInitialized M2402 | none of R/V/L; no F/H placement | SDK throw skips map; end in finally | raw map getter/resume |
| onResume | M2405 raw view.mapComponent.mapView.onResume | Boolean plus nullable naviView M2404 | no published record/t/L check | ignored runCatching result | bridge end |
| onPause M2413–2427 | M2418 raw view.mapComponent.mapView.onPause | nullable naviView M2417; outside Boolean branch | no record/t/L/H check | ignored runCatching result | SDK resign if Boolean |
| onPause | M2421 KNSDK.handleWillResignActive; singleton | sdkInitialized M2420 | no exact L/original event authority | throw may bypass current super; end in finally | super.onPause |
| onStop M2429–2442 | M2435 KNSDK.handleDidEnterBackground; singleton | sdkInitialized M2434 after location stop | no exact L/original event authority | throw may bypass current super; end in finally | log; super.onStop |
| raw attach M3297–3316 | M3305 view.mapComponent.mapView.onResume on newly constructed local view | raw assignment/add, no accepted custody | no D293 record/r/t/L/H delivery proof | ignored runCatching; wider catch raw placeholder | UI/readiness/log |

Inventory: **SDK lifecycle4; map lifecycle2; map attachment resume1; map total3**. Init/navigation, sharedGuidance and other SDK calls are not counted as lifecycle forwarding. Destroy M2444–2458 has neither a selected map lifecycle effect nor one of these four SDK effects; no map.onDestroy or SDK termination obligation is invented.

sdkInitialized: declaration/default false M179; sole true write M3289. Lifecycle reads M2388/2402/2420/2434. Other reads M2614/2835/3251/3332/3336/3340/3400/3406/3427/3923/4396/4682/5173/5312/5966/5970/5975/5980. It is a raw cache/guard, not a replacement for L or event custody.

Init M3250–3295: Boolean guard → permissions/key checks → raw status/placeholder → vendor expression M3269 → callback M3275 → runOnUiThread M3276; success Boolean=true3289 → O.onSdkReinitialized3290 → raw attach3291. Raw attach constructs3300, assigns3302, removes3303, adds3304, map resumes3305, then UI. There is no D281 accepted process report/original delivery gate or D293 publication in that current path. Existing raw ordering is evidence of current behavior, not a future authority contract.

Fixed D296 bundle M806–834: weak A/O and once-published exact X/F/R/V/G; factory declaration818, sole slot publication831, product caller0. D296 placeholder declaration885 and D293 physical adapter625 remain product caller0. D287 pending/publication M255–389 establishes private paired producer provenance. Global live writer mediation remains OPEN; the new predicate cannot be declared safe for unmigrated raw writers.

## 4. SDK applicability and original event custody

Each future lifecycle entry authenticates this A's exact published bundle, weak A/O, current M observation identity, fixed X/F/H association, actual main lane and no inherited exact O monitor. Canonical holder is that trusted X.lineageHolder, not a newly created holder or an Application-owned substitute. No external operation or O acquisition occurs between the final lane/no-O gate and any F/H entry.

For a normal lifecycle event, currentLineage() may be read **once at fresh trusted entry/selection**, outside holder locks, and its returned exact L captured locally. Before and after every SDK seam require holder.matchesCurrent(that same L), exact original bundle/A/O/F/H and exact current event turn. A record used later must carry that same L. Do not select another L if the captured one becomes stale. Delivery catch-up instead carries the accepted report's exact L and validates it; it cannot replace it with a latest lookup.

H CURRENT is not a blanket condition for these ordinary physical forwarding calls: D298 has already deliberately cleared H. Positive start/resume forwarding requires clean, non-invalidated original H and a successful appropriate F clear/preparation. Sticky CLEANUP_UNKNOWN, released or invalidated H refuses positive effects. A clean inactive H may report Effect.HOST_STALE_CLEARED after its clear; demanding Effect.INACTIVE would wrongly reject that legitimate interval. Fixed original bindings plus this invocation's F outcome, H diagnostic state and effect classification supply the relevant proof. Neither inspect() nor an effect snapshot alone is an effect permit.

Pause/stop cleanup can forward with exact fresh original turn/L after intentional H loss, including a failed local clear where original identity remains known; it never proves the failed clear clean or activates H. Destroyed/released A cannot forward any of these effects merely because process L is current. Process sharing does not transfer A's event to B. No registry, latest-A resolver, listener fan-out or generic application foreground authority is added. Concurrent independent Activities/multiwindow require separate policy evidence; creation of B alone is not falsely claimed to mutate H_A. In the required recreation case A has lost its original eligibility; A effects0, and B owns independent fresh entry.

Conceptual results remain distinct: GENUINELY_NON_APPLICABLE with evidence; APPLICABLE with exact custody; REFUSED_OR_STALE before entry; ENTERED_FAILED; COMPLETED with successful postcheck; LOST_FRESHNESS_AFTER_RETURN. A Boolean/no-op port cannot make unknown applicability successful. No new public enum API is required: private sealed results/local composition can preserve entry and failure facts.

SDK genuinely nonapplicable means trusted source-owned **no vendor initialization entry in this bootstrap context**, no accepted L, canonical holder NONE/no outstanding request and unchanged entry evidence throughout the sequence. Null L alone is insufficient: completeFailure also returns NONE/null after vendor entry. PENDING/UNCERTAIN is refusal, not nonapplicability. Recovered B or retry with unknown prior physical SDK history cannot reuse the bootstrap proof. Do not add an ever-initialized ledger to L or infer absence from sdkInitialized. This is a bounded future provenance premise, not a claim that current raw onCreate supplies it.

## 5. Exact map target while H inactive

A distinct private invocation-local physical lifecycle target snapshot/predicate is required. **Do not alter publishedCustodyAttachmentFresh(M321–334)**: its H CURRENT requirement remains mandatory for normal attachment/navigation use.

Minimal retained target: weak exact A/O/raw view; exact bundle/F/H; exact published record object; exact V/t; canonical holder/exact record L; captured exact canvas; exact negative turn identity and operation kind. No G permit, pending p, SDK proxy/delegate, root/pair/endpoint, registry, callback or queue is retained. References are local to the synchronous operation; the snapshot is not a lease, does not survive a later event and cannot authorize init/navigation/consumer reads.

Every map pre/postcheck requires all of:
1. Actual main lane, no inherited O, exact slot/bundle/A/O/F/X bindings, exact current turn; original H non-invalidated/unreleased and appropriate F event outcome.
2. custodyAttachmentRecord === capturedRecord; record weak A/O/view resolve to these exact originals; record.process === X.hostOwner; record.generation === F.generation; record.holder === X.lineageHolder; record.identity === bundle.identity.
3. record.lineage === capturedL; holder.matchesCurrent(L); record.token === captured t; V.matchesCurrent(t,H,L). Record/raw substitution, stale L or missing t is refusal.
4. naviView === capturedRaw; exact initialized canvasHost === capturedCanvas; pendingCustodyAttachment == null; oldCustodyRetirementBarrier == null. Root/pair/endpoint slots, when present, must agree with this exact record/raw/H/L; ambiguous selected custody refuses, without using those slots as permission.
5. Physically retained child membership: local check → exact raw.parent getter → full local recheck → parent === capturedCanvas. Where child membership/inventory is checked, each childCount/getChildAt is separately bracketed; no cast or latest-child lookup creates a target.

For positive pre-activation map resume, successful prepare and clean inactive H are required. Pause uses the same exact physical target proof after F loss, with cleanup-specific H classification; a failed clear cannot restore navigation eligibility. H CURRENT is deliberately **not** required by this narrow inactive transport; H INVALIDATED is always refusal. No V token issuance, rebind, markActive or field reset occurs.

Genuine absence requires no raw, no record, no V current t, no D287 pending, no D290 barrier and no inconsistent original root/pair/producer/endpoint custody, plus exact captured canvas with **physical absence evidence**. Empty canvas proves absence after bracketed inventory. A known plain non-SDK placeholder may also qualify only through trusted private producer/control-flow provenance and exact child identity/shape, with every child accounted for and no intervening writer; arbitrary child/subclass or a guessed placeholder is unresolved residue. A cached DISPLAYED result or TextView cast alone is insufficient. These are invocation-local physical facts, not a new UI success ledger. Under the private sole-D287 producer bound, an absent paired frame excludes hidden p; if that bound is not established, lack of a V-wide pending query does not justify absence. Current unmigrated writer state supplies no blanket absence proof.

Classification A–K: A exact retained published target is applicable; B proved genuine absence is nonapplicable; C pending, D debt, F raw-only, G record-only, H missing/stale t, I stale L, J substituted canvas and K unauthorized residue all refuse resume activation. E is split: **healthy attachment-only** exact record/t/raw/L with no root/endpoint is a legitimate physical target; **ambiguous attachment-only** refuses. D293 replacement limitations do not prohibit transporting lifecycle to an already authenticated healthy attachment. Lifecycle performs no replacement or endpoint retirement.

Unauthorized residue receives map.pause0. Pending p receives map lifecycle0; its originating writer retains exact cleanup responsibility. Barrier means map forwarding refusal in this selected contract; lifecycle never clears/completes D290 debt. Destroy invalidates V as frozen; raw residue afterward cannot reconstruct a physical target and no extra map effect is selected.

## 6. Negative lifecycle-turn identity and seam discipline

Select one private per-original-A slot holding a fresh opaque object for the current synchronous physical lifecycle turn. It has no SDK/Activity graph, positive eligibility flags, queue, registry or history. At every accepted start/resume/pause/stop/destroy entry replace/revoke the prior identity **before external lifecycle work**. Even a newer event that later refuses its effect must suppress the previous event. Invalid original/lane/O entry authorizes no slot/F mutation and no ASRA physical effect; required framework work remains separate.

Each invocation captures its own object; before/after every external getter/effect test slot === capturedTurn plus original/context checks. A newer turn never restores the old object. Completion/failure cleanup clears the slot only if still exactly its own object; stale R1 must not clear R2, including after R2 completed and cleared its own slot. This identity is only negative suppression; it cannot mint H/L/r/t/g, READY, a launch claim or a baseline.

F.ResumeInvocation is necessary for terminal activation but **insufficient** to suppress intermediate next effects. R is invalidated by lifecycle and no new presentation r is issued there; R cannot substitute for lifecycle-turn identity. Do not add F.peek/consume/check API, a resume flag to H, or a lifecycle lease to R. The outer exact slot plus F's existing exact terminal API suffices.

If SDK active reenters pause/R2, already-entered SDK work may finish; its postcheck is LOST_FRESHNESS and old R1 map getter/resume0. If mapComponent getter reenters, discard its returned component before mapView getter. If mapView getter reenters, discard returned map before effect. If map effect reenters, it may finish but no old completion follows. L change without lifecycle reentry independently refuses the next effect; never recapture latest L.

Map sequence: full check → parent/membership getter if needed → full check → mapComponent getter → full check → mapView getter → full check → exactly one onResume/onPause → full check → next-effect decision. Each SDK call: full check → exactly one call → full check. Null/throw/mismatch is typed refusal/failure; it is not successful absence. No F/H/O/R/V/G/L/settlement lock spans these seams.

A late accepted delivery after a fully completed Activity-only resume may create a **new independent physical delivery turn** in the same private suppression domain, only after fresh H CURRENT/r/L/original gates. It never reuses the completed lifecycle turn or F token. Lifecycle entry revokes it by the same replacement rule. Presentation/install supersession that starts another positive chain must likewise replace it at authenticated entry; mere polling/diagnostics do not issue a turn. No additional H lifecycle transition is attached to this private negative slot.

## 7. Bridge entry, balance and exact completion

Actual bridge begin(O2526→O1575–1584) enters the synchronized O method, increments liveEventProcessingDepth first, clears a location ticket, advances counters and retires local operations/invalidation facts. End(O2528→O1632–1634) decrements positive depth. The inspected transitive retire/invalidate chain uses local fields, phases/mailboxes and atomics; no SDK/UI/user callback/reentrant external seam or ordinary declared throwing transport is present. Counter exhaustion returns after entry and still needs end. Native begin/end are therefore not fictional external reentry sites in current source; future deterministic ports can model boundary interruption.

Record local entered=true **after native begin returns normally**; its one end remains mandatory in protected finally even if the invocation later becomes stale. Do not set entered solely because the call was attempted. If a future fake adapter permits failure after depth entry it must truthfully report entered-failed from its own known entry point; failure before entry must not end someone else's interval. A generic thrown Unit call alone cannot identify partial entry. No guarantee is made for fatal VM/allocation failure. Preserve D298's conservative failed-entry F/H loss/poison rule when such a representable entered/not-entered failure is used; never fabricate a clear receipt or put bridge work inside H→O.

Bridge depth is shared local nesting, not an exact ticket. Only synchronous stack-disciplined scopes are accepted: nested R2 balances its own begin/end before returning to R1; then stale R1 ends its own outer scope exactly once. R1 must not post/defer its end or overlap an asynchronously outstanding R2 scope. Under this bound R1 end cannot close R2; outside it current bridge APIs are insufficient and that use is refused. No bridge ticket API is required for the selected bound.

Immediately after successful own end and before completeResume: no intervening external work; same exact turn, bundle/A/O/F/H/context and captured L/target or absence proof still fresh; actual main/no-O; all applicable effects and required super succeeded; successful Prepared exact token retained. Then F.completeResume(exact token) consumes/verifies the exact pending token and activates only if H allows it. The outer does not inspect F.pending. If R2 arrived after end, old turn check denies completion, and exact abandon of old token cannot remove R2. No bare markActive or retry is permitted.

## 8. Frozen forwarding sequences and failure continuation

| Event | Physical forwarding after frozen logical placement | Success/failure and reentry |
| --- | --- | --- |
| start | turn/gate → begin → R loss → F.clearForStart/O → required super.onStart → applicable exact-L SDK foreground → end | H stays inactive; no completion. Failed super/positive eligibility denies SDK. Stale after any seam denies remaining SDK work. Own end still required. |
| resume | turn/gate → begin → R loss → F.prepareResume/O → required super.onResume → applicable SDK active → applicable exact map resume → end → final local check → exact completeResume | H inactive throughout external sequence. Only proved nonapplicability may skip. Any applicable failure/refusal/staleness/end failure denies completion; exact abandonment cannot cancel successor. |
| pause | turn/gate → begin → R loss → F.clearForPause/O → applicable exact retained map pause → applicable exact-L SDK resign → protected required super.onPause → end | Map throw/refusal alone does not stop an independently still-fresh SDK resign. Reentry/lost original turn or stale L does stop it. Preserve first failure and later failure facts; no activation. |
| stop | turn/gate → begin → R loss → F.clearForStop/O → location stop → applicable exact-L SDK background → log → protected required super.onStop → end | Location/log are external seams for suppression. Ordinary location failure may still allow independently eligible SDK cleanup; reentry forbids old SDK work. No map effect or H activation added. |
| destroy | turn/gate → begin → R loss → F.destroy/O → V owner invalidation outside callback → existing voice/TTS cleanup → protected required super.onDestroy → end | SDK/map effects0 selected. No raw recovery, G release, debt completion or field broad clear. Original destroy cleanup cannot invalidate a successor bundle/V. |

All required super calls are attempted once even after ASRA refusal/ordinary prior effect failure; super throw is attempted failed work and is not retried. Bridge end is protected by its own finally. Positive resume failure stops the next SDK/map effect; teardown may continue an independently eligible later cleanup effect while the same turn remains fresh. Reentry is stronger than ordinary failure: stale outer invocation performs only its required framework/own bridge finalization and exact non-destructive terminal cleanup.

Map pause success then SDK resign failure: retain successful pause fact and failed resign, preserve state; H remains inactive. Map pause failure then same fresh exact-L SDK resign: attempt resign once, do not erase map failure. If map target/L changes, do not reconstruct it; a new L is not eligible for the old cleanup. Never roll back or retry an already-entered SDK effect.

No-SDK first resume: trusted bootstrap no-entry evidence + physical map absence → successful super/end + exact surviving turn → exact F completion, with L/t issuance0. This is D281/D298's cycle breaker; only afterward may an independent eligible ordinary ensure admit init. Current-L/no-view: SDK active is applicable, map proved absent is genuinely nonapplicable; successful exact sequence may complete. Neither branch counts a dummy port as successful SDK/map work.

## 9. Reentry matrix

R1/R2 here name physical turns, not presentation attempts r. I = clean inactive; A = active; D = permanently invalidated; P = pending F token; x = revoked/stale. R column means presentation interval. Rows assume exact retained map target/current L unless stated. SDK/map entered facts refer to the old invocation and cannot be undone. N = no later old SDK/map effect; framework/own end obligations remain. These are design obligations, not executed tests. Every successor is preserved by exact cleanup; debt columns do not issue a clean receipt.

| Interruption | Turn | F token | H after newer event | R | V/t | L | SDK entered? | Map entered? | Next effect | Own bridge end | completeResume old? | Successor preserved? | Residual debt |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 R1 before super → pause | R1 x | P x | I | lost | retain | same | no | no | required super only; N | yes if begun | NO | YES | existing unchanged |
| 2 R1 after super → pause | R1 x | P x | I | lost | retain | same | no | no | N | yes | NO | YES | unchanged |
| 3 during SDK active → pause | R1 x | P x | I | lost | retain | same | yes | no | SDK may return; N | yes | NO | YES | entered SDK outcome retained |
| 4 after SDK active before map → pause | R1 x | P x | I | lost | retain | same | yes | no | N | yes | NO | YES | no map repair |
| 5 during mapComponent/mapView getter → pause | R1 x | P x | I | lost | retain | same | yes | getter only | discard result; N | yes | NO | YES | getter failure/unknown retained |
| 6 during map.onResume → pause | R1 x | P x | I | lost | retain | same | yes | yes | map may return; N | yes | NO | YES | physical outcome retained |
| 7 after map before end → pause | R1 x | P x | I | lost | retain | same | yes | yes | own finalization only | yes | NO | YES | unchanged |
| 8 after end → R2 before complete | R1 x / R2 own | P1 x / P2 exact | I or A after R2 | R2 loss | retain | exact recheck | yes | yes | R1 N | already ended; no second | NO | YES | unchanged |
| 9 R2 before SDK | R1 x / R2 own | P1 x / P2 | I or R2 A | lost | retain | exact recheck | no | no | R1 N | yes | NO | YES | unchanged |
| 10 R2 between SDK/map | R1 x / R2 own | P1 x / P2 | I or R2 A | lost | retain | exact recheck | yes | no | R1 N | yes | NO | YES | entered SDK only |
| 11 resume interrupted by stop | R1 x | P x | I | lost | retain | same | seam dependent | seam dependent | N | yes | NO | YES | no broad cleanup |
| 12 resume interrupted by destroy | R1 x | P x | D | lost | invalidated | may stay current | seam dependent | seam dependent | N | yes | NO | YES | raw/child residue allowed |
| 13 pause interrupted by stop | pause x | none | I | lost | retain | same | resign0 after interruption | pause may be entered | no old resign | yes | not applicable | YES | map failure not cured |
| 14 pause interrupted by destroy | pause x | none | D | lost | invalidated | may stay current | resign0 after interruption | pause may be entered | N | yes | not applicable | YES | residue preserved |
| 15 start interrupted by pause | start x | none | I | lost | retain | same | foreground may be entered | no start map | no old SDK | yes | not applicable | YES | no activation |
| 16 late catch-up interrupted by pause | delivery turn x | no F token | I | lost | retain | may stay current | conditional entered | conditional entered | no next catch-up/attach/map | own delivery scope if begun | NO token used | YES | L success not revoked |
| 17 late catch-up interrupted by destroy | delivery turn x | no F token | D | lost | invalidated | may stay current | conditional entered | conditional entered | N | own scope if begun | NO token used | YES | record/raw residue allowed |
| 18 old A late success after B creation in recreation | A ineligible / no new turn | A token x | A D/ineligible; B own H | A lost | A invalidated; B own | process may publish L | A no | A no | A effects0; no B resolver | none unless A owned prior begin | NO | YES | process success independent |

Native bridge begin/end have no source reentry hook; row8 is interruption at the returned boundary or deterministic future port, not a claim of a current callback inside end. If a callback changes L without a newer lifecycle turn, exact-L failure independently produces the same no-next-effect/no-completion result.

## 10. Applicability matrix

For SDK entries YES always includes exact fresh original event custody, not just an L value. Genuine nonapplicable is stated separately per SDK/map. Resume possible means only after all listed checks/success, not an activation authorization now. Cleanup owner never becomes the lifecycle transport merely because a row refuses.

| State | SDK applicable? | Map applicable? | Genuine nonapplicable? | Resume completion possible? | Cleanup owner | Physical effect allowed? | Reason/evidence |
| --- | --- | --- | --- | --- | --- | --- | --- |
| no L / no view, trusted bootstrap | NO | NO | both, only full no-entry/absence proof | YES bounded | no fabricated cleanup | super/end only | §4–5 proof; no pending/residue |
| no L / raw-only | refused | refused | neither from these facts | NO | exact originating writer | SDK/map0 | raw cannot prove L or attachment |
| no L / published record adversarial | refused | refused | NO | NO | rightful record writer | SDK/map0 | record contains L; mismatch is not empty |
| current L / no view, proved absent | YES | NO | map only | YES bounded | existing owners | SDK active; map0 | exact L + physical absence |
| current L / exact published view | YES | YES | neither | YES bounded | exact attachment writer | exact SDK/map | record/t/raw/H/L/canvas/turn |
| current L / pending p | YES if turn fresh | refused | map NO | NO | originating D287/D293 writer | SDK independently; map0 | no published target; do not steal p |
| current L / D290 barrier | YES if fresh | refused | map NO | NO | exact D290 ticket/writer | SDK independently; map0 | debt untouched |
| current L / raw-only | YES if fresh | refused | map NO | NO | originating writer | SDK independently; map0 | no record/t |
| current L / record-only | YES if fresh | refused | map NO | NO | exact record writer | SDK independently; map0 | weak/raw identity missing |
| current L / stale t | YES if fresh | refused | map NO | NO | rightful exact cleanup | SDK independently; map0 | V mismatch, no token reissue |
| current L / stale record L | YES only captured current L | refused | map NO | NO | old attachment writer | no old-L map | never recapture target L |
| current L / canvas mismatch | YES if fresh | refused | map NO | NO | rightful canvas writer | SDK independently; map0 | no latest-canvas substitution |
| L PENDING / UNCERTAIN | refused | refused | NO | NO | process settlement + exact writer | SDK/map0 | absence of current L is unknown outcome |
| old A destroyed / L current | refused | refused | not a successful skip | NO | A exact destroy/writer | A SDK/map0 | L does not revive original H |
| B current / A result after A loss | A refused | A refused | no transfer | A NO | process settlement; B independent | A/B delivery effects0 here | B must independently ensure/deliver |
| unauthorized physical residue only | depends on exact SDK proof | refused | map NO | NO | originating physical writer | residue map0 | absence of fields does not erase child |
| healthy attachment-only, no endpoint | YES if fresh | YES | neither | YES bounded | original attachment owner | exact map allowed | no endpoint is not attachment ambiguity |
| no L after confirmed vendor failure | refused unless independent stronger no-entry proof | absent only if separately proved | SDK not inferred | NO on null/NONE alone | process/outcome owner | no lifecycle shortcut | L has no ever-entered ledger |

The table does not reorder the frozen sequence. For example an independently applicable SDK effect may already have completed before subsequent map classification refuses; there is no rollback or claim that this partial resume succeeded.

## 11. Late initialization: known dependencies and unresolved cadence

Evidence hierarchy used: exact repository pin/artifact bytes and provenance → authoritative ASRA placement → current source → official vendor references for semantics. Current call sites and tests are not elevated into vendor requirements.

| Evidence | Verified fact | Limit for catch-up |
| --- | --- | --- |
| build.gradle.kts | com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02 | dependency declaration does not specify replay |
| D255 exact AAR | size31,732,161; SHA256 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f; rehashed actual existing AAR in D299 | immutable artifact evidence; no vendor execution |
| classes.jar from that AAR | SHA256 c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6 | class parsing is static inspection |
| KNBaseSDK.class | SHA256 70b7b7bdfb29e270a3f7ba07145eaa79a4779533d77aba5ec408df7b0285483c | deobfuscated names/contracts not inferred |
| pinned direct method bodies | resign code7bytes invokes logging; active13bytes invokes KNSoundPlayer resumeWithoutPauseChecking; background149/foreground120bytes access shared w flag and managers | observable instructions do not certify late-init replay/idempotency/thread/application arbitration |
| pinned initialize body |758bytes; registers/unregisters ActivityLifecycleCallbacks and invokes init/callback machinery; no direct call to the four selected lifecycle methods in this body | not a transitive proof of no automatic catch-up; async/native/internal paths remain outside this bounded inspection |
| pinned x1/a lifecycle callback class | SHA256 6b2dd451042534dd76aef6bc53f3c2b69563b3a8f171e3e1745dba1ead9c8237; paused/resumed methods track local state/listeners; started body7bytes | callback registration does not replay prior Android events by evidence supplied here |
| pinned map getter bodies | KNNaviView.class SHA256 d0bbafd199743ccaa317af6fec80b1653d076ef98a377c7c93fab2b3fc72ce50: getMapComponent is a5byte direct field return; KNComponentMapView.class SHA256 a453abc11e57db578173fa236264e1fe7dde0daea982156a6c8633db77f28f73: getMapView is a19byte field return with null/failure branch | selected raw/component getter provenance is concrete; calls remain separately bracketed seams and getter failure is not map absence |
| official current reference/index S1–S2 | index labels v1.12.8-hotfix02; four methods describe pause/background/foreground/resume; active description includes resuming paused voice | published page is mutable; init signature/example differ from pinned JVM signature; not an immutable full exact-artifact recipe |
| official start guide S3 | initialization setup/example | inspected section provides no late-first-init replay order |
| official tutorial S4 | normal init success then start a separate NaviActivity; older1.9.4 example | not same resumed original A and not the exact pin |

Static parser read method Code attributes/constant-pool references from verified bytes; it did not load/invoke vendor classes. javap was unavailable; the failed utility lookup/output was not used as evidence. Older retained disassembly was only a comparison aid; pinned conclusions above came from fresh class-byte parsing. No assertion of complete vendor call-graph analysis.

Official sources retrieved 2026-10-01 Asia/Seoul:
- S1: https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html — lifecycle methods and initialize section.
- S2: https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/ — displayed version.
- S3: https://developers.kakaomobility.com/guide/android-ui/start.html — initialization section.
- S4: https://developers.kakaomobility.com/tutorials/and_01 — initialization then separate navigation Activity.

Searches were corroborative only; unrelated/non-primary search results were not used. The negative finding is bounded to the inspected sources, not a claim that no vendor contract exists anywhere.

**Late foreground required? UNESTABLISHED. Late active required? UNESTABLISHED. Exact order/count relative to D293/map? UNESTABLISHED.** Active's pinned sound-resume call shows it is not an innocuous universal no-op; replay cannot be assumed safe or necessary. SDK initialized after resume is not permission to reuse start/resume effects indiscriminately. No candidate cadence is selected or authorized. The safety dependencies below remain binding whichever vendor cadence later proves correct.

Accepted process report must be a winning exact committed success L from D281 mediation/settlement, after invocation returned, outside vendor-expression catch/core locks. A dies before settlement: process success may still publish L, Activity effects0. A completion/UI error must never be rewritten as recordThrown/completeFailure/uncertain. Delivery requires independent actual main/no-O, weak exact original bundle/F/H, H CURRENT, exact current presentation r, exact L and fresh private delivery turn. Lifecycle loss or supersession makes the next positive SDK/attach/map effect0.

No late delivery uses a F ResumeInvocation or calls markActive/completeResume again. H is already active from its completed Activity-only resume. Vendor catch-up, if required by future evidence, belongs to this eligible original delivery boundary. It neither changes process settlement nor acts for B.

D293 remains unchanged. Its authenticated acceptance transfers terminal responsibility for the supplied delivery r; its nested finally M791–802 retires that exact r and releases only its own acquired G. Publication is not a map resume; it has no postcommit SDK/map/UI effect. Do not keep delivery r alive artificially or move map work into D293.

On a healthy already attached exact view: D293 replacement is skipped; independently required catch-up/map work uses fresh original eligibility without replacing it or retiring healthy t. On genuine absence: any future evidence-approved SDK catch-up/installation ordering must bracket each seam; only eligible D293 attachment can publish exact record/t. Its ATTACHED return and all finally work must finish before postcommit continuation.

**After D293 accepted return, a new independently eligible presentation r is required: YES.** Outer original-A delivery/postcommit owner first revalidates same delivery turn, exact published record/t/raw/canvas, H CURRENT and exact L, then begins new r; rechecks it before/after every map getter/effect and retires it exactly in its own finally. It cannot revive the consumed delivery r, automatically repair failed display, loop/retry, or accept a refused/stale D293 result. New r is local presentation freshness, not a new process request or initialization.

Map failure after healthy publication preserves V/t/record/raw and valid L; records only that this forwarding/readiness step failed. No placeholder fallback, broad cleanup, SDK failure settlement or healthy attachment retirement is authorized. If H/turn/r/L is lost between publication and map, no next map effect; truthful healthy record may remain but normal H navigation freshness denies its use. D290/pending debt is left to its rightful owner. Whether future vendor evidence places catch-up before or after attachment remains the sole unresolved cadence dependency, not an implementation instruction.

## 12. Late-init matrix

C = cadence UNESTABLISHED, so no catch-up implementation/production call is selected now. Conditional permissions below describe eligibility after evidence closure; they are not execution authorization. Delivery0 can coexist with successful process L. All rows: F resume token used NO; markActive called NO.

| Original state | Accepted A delivery? | Exact r? | Exact L? | SDK catch-up | D293 attach | Postcommit map | New r? | F token used? | markActive? | Result/debt |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| H inactive | NO | old r cannot authorize | process may settle L |0 |0 |0 | NO | NO | NO | no active repair |
| H CURRENT, no view/proved absent | conditional exact delivery | YES | YES | C; only eligible after closure | conditional genuine absence | only exact ATTACHED + fresh checks | YES after D293 | NO | NO | no fake map absence |
| H CURRENT, exact healthy view present | conditional exact delivery | YES | YES same record L | C | skip replacement | only fresh same target | not solely for D293; own valid r suffices | NO | NO | preserve healthy attachment |
| H CURRENT, pending install | no attachment/map continuation | does not cure pending | YES | C; refuse conflicting positive chain |0 |0 | NO | NO | NO | writer owns p/G |
| H CURRENT, D290 barrier | no attachment/map continuation | does not cure debt | YES | C; refuse conflicting positive chain |0 |0 | NO | NO | NO | D290 debt untouched |
| H CURRENT after Activity-only resume | conditional new independent delivery | YES, not old lifecycle r | exact newly accepted L | C is blocker | conditional later eligible D293 | fresh postcommit only | YES if D293 consumed delivery r | NO | NO | completed resume not replayed |
| H lost during SDK catch-up | NO next effect | invalidated/stale | may remain current | entered call may finish; next0 |0 |0 | NO | NO | NO | process success preserved |
| H lost during D293 attach | NO next effect | D293 exact terminal retirement | may remain current | no subsequent SDK | no next attach seam |0 | NO | NO | NO | D293 exact rollback/debt rules |
| H lost after publication before map | NO continuation | delivery retired; new r refused/stale | may remain current | no next catch-up | publication stays truthful |0 | no new eligible r | NO | NO | healthy V preserved unless destroy |
| A destroyed before accepted result delivery | NO | A r lost | settlement may publish L |0 |0 |0 | NO | NO | NO | A residue allowed |
| B created before A result after A loss | A NO; no B fan-out | A stale; B independent | shared process L possible | A0 | A0 | A0 | no A r; B owns later begin | NO | NO | no latest-A discovery |

## 13. Mandatory Q1–Q50 answers

| Question | Answer |
| --- | --- |
| Q1 exact SDK authority | Canonical holder/exact current L + exact original bundle/A/O/F/H/event turn + main/no-O; §4. |
| Q2 exact L every SDK effect | YES, same captured L pre/post; no substitution. |
| Q3 owner of four SDK lifecycle effects | Exact original A's authenticated event wrapper; process singleton is target, not owner. |
| Q4 old A effects after B | No effects for B; destroyed/ineligible A effects0 even when L current; B independent. Mere B creation is not falsely treated as H_A invalidation. |
| Q5 SDK genuinely nonapplicable | Trusted no-vendor-entry bootstrap provenance + canonical null/NONE/no outstanding, unchanged; null/NONE alone insufficient. |
| Q6 map genuine absence | No raw/record/t/p/debt/inconsistent slots + bracketed physical absence or exact trusted non-SDK placeholder proof. |
| Q7 retained inactive target | Captured exact published record/A/O/F/H/V/t/holder/L/raw/canvas + turn; §5. |
| Q8 reuse publishedCustodyAttachmentFresh | NO for inactive forwarding; unchanged strict helper remains for normal H CURRENT use. |
| Q9 separate predicate/capability | YES, private invocation-local effect-specific snapshot + repeated predicate. |
| Q10 requires H CURRENT | NO for ordinary pre-activation resume/pause; late delivery requires CURRENT independently. |
| Q11 navigation authority | NO. No guidance/init/UI consumer permission. |
| Q12 stale R1 detection | Exact negative slot identity pre/post every seam. |
| Q13 F token alone sufficient | NO; protects final activation, not intervening effects. |
| Q14 R suppression identity | NO; lifecycle invalidates R and issues no replacement r. |
| Q15 outer lifecycle identity | YES; private opaque negative identity, no closed-core change. |
| Q16 revoking events | start/resume/pause/stop/destroy entry; independently authenticated superseding delivery/positive chain. |
| Q17 stale cleanup erases successor | NO; only exact own slot/token/r cleanup. |
| Q18 SDK reenters pause | Entered SDK may finish; postcheck stale, old map/activation0. |
| Q19 getter reenters pause | Discard getter result; next getter/map effect0. |
| Q20 R2 between SDK/map | Old map0; R1 own end; R2 ownership preserved. |
| Q21 bridge entered when | Native begin returned; post-entry fake must truthfully report entry, not infer from throw. |
| Q22 stale R1 end | YES exactly once for its own entered scope. |
| Q23 R1 end closes R2 | NO under synchronous stack discipline; asynchronous overlap refused. |
| Q24 check before complete | Own end success + entire applicable sequence success + exact surviving turn/original/lane/no-O/evidence, then exact F terminal API. |
| Q25 map throws then activate | NO. |
| Q26 SDK active throws then activate | NO. |
| Q27 no-SDK first resume | Genuine no-entry and map absence → super/end/exact completion; init can independently follow. |
| Q28 current-L/no-view resume | Applicable exact SDK active + genuinely absent map + all remaining success → exact completion. |
| Q29 map pause after H loss | Exact retained physical predicate/turn/L/t, cleanup-specific H classification; no navigation permission. |
| Q30 unauthorized residue pause | NO; unresolved residue, not successful absence. |
| Q31 pending p lifecycle effect | NO; originating writer retains cleanup. |
| Q32 lifecycle alters D290 debt | NO. |
| Q33 required late SDK calls | UNESTABLISHED; no cadence selected. |
| Q34 foreground catch-up required | UNESTABLISHED. |
| Q35 active catch-up required | UNESTABLISHED. |
| Q36 supporting cadence evidence | Pin/artifact/official sources establish methods, not exact late-first-init recipe; §11. |
| Q37 reuse F resume token | NO. |
| Q38 late markActive again | NO. |
| Q39 D293 consumes delivery r | YES on authenticated acceptance; exact retirement in terminal finally. |
| Q40 post-D293 map owner | Fresh exact original-A outer postcommit delivery scope after D293 finally. |
| Q41 new post-D293 r | YES, independently eligible; never resurrect consumed r. |
| Q42 map failure retires healthy attachment | NO; preserve V/t/record/raw/L, failed forwarding/readiness only. |
| Q43 H lost after attach before map | Next map0; preserve truthful state/debt; destroy separately invalidates V. |
| Q44 latest A/L resolver | NO; currentLineage once at fresh ordinary entry allowed, never after staleness. |
| Q45 getters separate seams | YES mapComponent, mapView and parent/inventory where used. |
| Q46 SDK separate seam/postcheck | YES every exact call. |
| Q47 teardown continuation | Still-fresh independent applicable cleanup continues after ordinary failure; stale turn stops physical work; super/own end remain required. |
| Q48 closed core changes | NO for frozen bounded safety composition; no implementation-ready cadence claim. |
| Q49 D293 modification | NO; compose after its unchanged terminal contract. |
| Q50 implementation-ready prerequisite | NO; verdict D, authoritative cadence acquisition required. |

## 14. API decisions, implementation gate and preserved state

| Surface | Change required? | Reason |
| --- | --- | --- |
| F | NO | Existing prepare/complete/abandon/destroy; outer turn provides non-consuming negative check. |
| H | NO | Existing inactive/destroy/poison semantics retained; no positive flags or navigation weakening. |
| R | NO | Lifecycle invalidation and exact/new independently eligible postcommit interval already express ownership. |
| V | NO | Existing exact matches/retire/invalidate; private paired producer bound authenticates pending absence. No hidden producer support invented. |
| G | NO | Lifecycle action0; D293/D296 release only their own permits; no permit in target. |
| L | NO | Exact current matching + settlement unchanged; no history ledger or latest substitution. |
| Bridge | NO | Existing native synchronous depth sufficient under stack discipline; truthful private fake entry facts, no asynchronous scopes. |
| D293 | NO | Existing exact r/G terminal behavior is composed outside return, not extended. |
| D296 | NO | Fixed bundle/placeholder behavior unchanged; future private outer suppression/target functions are separate. |

A later private dormant transport could use immutable local target/result objects and ports to model seams; those do not require changing closed APIs. This is feasibility of the safety contract only. D299 selects no implementation, no full D298 lifecycle mediator, no SDK callback/onCreate migration and no atomic live routing. D298 full mediator remains BLOCKED pending prerequisite evidence closure and any subsequently selected bounded implementation/audit. Existing product caller0 remains0.

Preserved: Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE; D296 CLOSED bounded after D297; D293 CLOSED after D294; D290 CLOSED after D291; D287 CLOSED after D288; D298 logical frozen contract and prior closures preserved. INIT D252 READY bounded; D267/D269/D270 PASS bounded. NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

Evidence limits: no dynamic effect/reentry validation, no device lifecycle trace, no SDK readiness claim, no complete vendor/native call graph, no global application foreground/multiwindow policy, no current raw-writer applicability certification. Refusal preserves uncertainty instead of issuing a clean result. The official exact late-first-init cadence gap is explicit and controls verdict D.

## 15. Exactly one NEXT EXACT TASK

**D300 — PINNED KNSDK_UI 1.12.8-HOTFIX02 SAME-ORIGINAL-A LATE-FIRST-INIT FOREGROUND/ACTIVE AND MAP CATCH-UP CADENCE — AUTHORITATIVE EVIDENCE ACQUISITION ONLY.**

Acquire one authoritative exact-version vendor lifecycle contract or exact-version official sample/source that explicitly covers first initialization completing after the same original Activity's successful no-SDK resume: required foreground/active call set/order/count, automatic internal forwarding/replay and duplicate-call safety, and ordering relative to KNNaviView installation/map resume. Record provenance and distinguish normative requirement from artifact inference. Confirm the single-original-A application-state bound; do not infer shared-L Activity authority.

No implementation, tests/build/vendor/device execution, active reinit, live migration, production activation or actual vendor message sending. D266 remains deferred/not sent; acquiring published evidence or preparing an exact clarification question does not authorize contacting anyone. Successor NOT STARTED. Audit docs4 only [skip ci]. STOP.
