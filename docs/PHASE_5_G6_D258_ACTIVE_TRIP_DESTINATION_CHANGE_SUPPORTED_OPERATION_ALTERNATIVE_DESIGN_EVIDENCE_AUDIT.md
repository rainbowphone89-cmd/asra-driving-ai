# PHASE 5 G6 D258 — Active-trip destination-change supported-operation alternative

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / High. Design/evidence only.

## 1. Authority, scope and decision

Starting remote main independently verified exactly `e3d6c8ce9e6eb7b99d203c9f06c210cf2214baee`. Read MASTER → PHASE → CURRENT_HANDOFF → D257 → D256 in order. D252 operation/admission/FIRST premises were consulted only as needed. D241 was not needed. No post-pin D258, branch or unreachable result was searched/copied/reused. Current tree inventory contains no AGENTS.md. No broad D253–D257 re-audit.

**Single candidate final verdict: E — UNRESOLVED.** The component operations are public, but their composition is not proved to preserve the required active-trip authority and old-work exclusion. This is not final B/SUPPORTED approval.

**Semantic classification: proposed BOUNDED SEMANTIC DELTA (conditional), equivalence not established.** Ending guidance/voice and constructing a fresh view before restarting differs observably from a seamless destination switch. Under the separate semantic-evidence taxonomy, support for the complete safe transition remains D / UNSUPPORTED–UNRESOLVED. Neither the conditional delta nor INIT's bounded readiness authorizes implementation or a product change.

NEW current path BLOCKED YES. INIT D252 READY bounded maintained. Direct implementation blocker YES; smaller prerequisite YES. Exactly one candidate was deeply evaluated: **explicit stop of the existing drive guidance, then fresh KNNaviView initialization with the exact new requested trip/options once a valid stopped/isolated baseline could be established**. The new user-request operation itself would be INIT, not extra INIT seeding for NEW. No guideNewDestinations or direct app G.startWithTrip replacement is proposed.

## 2. Product intent frozen before candidate selection

The driver is already in navigation/guidance context and requests a new destination. ASRA must transition or restart normal Kakao guidance for that exact requested destination, exact request-produced KNTrip and requested priority/avoid.

All ten requirements remain mandatory:
1. Exact newly requested destination; no fabricated/substituted goal.
2. Exact KNTrip produced for that request; no stale/cached trip substitution.
3. Exact requested route options; no mutable UI/current-option fallback.
4. Old launch/trip must not regain guidance authority.
5. No duplicate execution of the same operation.
6. Existing FIRST/history/H/O/pair/V and six-proxy authority remain binding.
7. Consumed C never becomes FREE or reusable.
8. Old-destination reroute is not new-destination guidance.
9. No hidden product/lifecycle behavior change.
10. Only supported public SDK operations; JVM visibility alone is insufficient.

An acceptable SDK operation must satisfy the whole intent, not merely draw a new route or change Java fields. Stop-without-restart, raw setters, private helpers, reflection, UI suppression, extra INIT seeding and direct G.startWithTrip are excluded.

## 3. Evidence provenance and bounded source inventory

Freshly read actual `/workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar`:
- Coordinate: com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02.
- Measured size: **31,732,161 bytes**.
- Independently computed SHA-256: **685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f — MATCH**.
- Extracted classes.jar compared byte-for-byte equal to existing D256 inspection JAR before reusing its complete static index.
- No new download success asserted; D255 acquisition/provenance stands.

Reused exact-byte disassembly for the public navigation/trip/guidance surface and selected candidate internals. Newly inspected KNDriveGuidance verbose metadata in scratch d258-static/drive-v.txt. JVM/Kotlin metadata parsing is static; no SDK class loading or execution. D256 initialization/read-set and D257 writer ingress conclusions are inherited, not re-audited.

Minimal current-main source reads: LegacyGuidanceOwnership.kt issuance/consumption contract; MainActivity construction at2455–2474 and lifecycle forwarding at1555–1616. No unrelated source investigation or edit.

Official documents retrieved 2026-09-29 KST:

| ID | Official URL | Bounded use |
| --- | --- | --- |
| S1 | https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNNaviView.html | INIT, NEW and cancel semantics/signatures |
| S2 | https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNGuidance.html | stop terminates guidance/voice without safe-driving transition |
| S3 | https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNDriveGuidance.html | cancel/reRoute/changeRoute/startWithoutTrip surface |
| S4 | https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNSDK.html | trip construction and single shared guidance |
| S5 | https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNTrip.html | asynchronous route calculation and trip configuration |
| S6 | https://developers.kakaomobility.com/guide/android-ui/driving | route preparation, six delegates, INIT and callback forwarding |
| S7 | https://developers.kakaomobility.com/tutorials/and_01 | ordinary KNNaviView layout creation/initial start only |

Live documents are semantic corroboration, not immutable snapshots of pinned behavior. S7 explicitly includes an older1.9.4 dependency example; S4 also has signatures/examples differing from the pinned class. No such version behavior is imported. Exact descriptors/control flow below come from the hashed1.12.8-hotfix02 bytes. Official search1 and search2 were used; irrelevant/iOS/community results were discarded. No official page supplies the exact old-work exclusion needed here.

## 4. Public-operation family screening

This is discovery/screening, not multiple parallel designs.

| Family / actual surface | What it accepts/does | Screening result |
| --- | --- | --- |
| Current W guideNewDestinations(Trip,Priority?,Int?) | New trip/options; documented safe-driving→guidance | Current blocked path; D256/D257 remain decisive |
| Current W initWithGuidance(G,Trip?,Priority,Int) while G active | Stores new W arguments; active G branches bind existing route/safety display rather than issue new start | Not sufficient alone; no automatic active destination replacement |
| Current G reRoute()/reRouteWithPriority(Priority,Int) | Recalculates existing guidance route; no new trip/destination parameter | C / NOT EQUIVALENT; excluded from deep selection |
| Current G changeRoute() | Selects existing alternative route, not new destination | C / NOT EQUIVALENT |
| KNSDK.makeTripWithStart / KNTrip.routeWithPriority | Creates exact trip / calculates route asynchronously | Supported preparation, not guidance switch by itself |
| KNTrip setRouteConfig/setVias/addVia | Changes constraints/vias, not exact new-trip guidance entry | Not selected; no waypoint mutation or old-trip substitution |
| G.startWithoutTrip / W.guideCancel / G.cancelRoute | Safe-driving mode with no new destination | C alone; cancel→INIT still meets OnSafetyGuide branch and is not a demonstrated restart |
| G.startWithTrip | Direct new-trip entry exists publicly | Explicitly forbidden as app-level alternative; not selected |
| Fresh W alone with same active G | Separate W fields, same active G state | Not sufficient: fresh Java object does not force G.Init |
| Public stop → fresh W INIT | Potential true new-trip start through UI operation, separate W tuple storage | **Only selected deep candidate**, with unresolved transition/isolation premises |

No second public W destination-change operation was identified in the scoped pinned surface. Public G.trip setter or a JVM-public constructor is not accepted as an independent supported new-session/isolated-guidance contract. No invented restart API, custom G construction or second SDK singleton is selected.

## 5. Single candidate public contract

Candidate name: **stopped shared-guidance restart through fresh-W INIT**. Wold and Wnew are distinct physical KNNaviView instances. G is the original authenticated shared drive guidance, not a fresh lookup substituted into an existing capsule.

| Component | Exact declaring method/signature | Visibility/support |
| --- | --- | --- |
| New view | com.kakaomobility.knsdk.ui.view.KNNaviView(Context,AttributeSet,int); public Context convenience constructor | JVM public; Kotlin primary-constructor metadata flags7 encodes public with annotations; default parameters support ordinary construction. S7 shows ordinary layout creation. No concurrent-session isolation promise |
| Prerequisite stop | com.kakaomobility.knsdk.guidance.knguidance.KNGuidance.stop(): Unit; runtime override KNDriveGuidance.stop() | JVM public ()V; override Kotlin function flags22 = public/open/declaration. S2 supports ending running guidance; not a join |
| New user operation | com.kakaomobility.knsdk.ui.view.KNNaviView.initWithGuidance(KNGuidance,KNTrip?,KNRoutePriority,Int): Unit | JVM public final, unmangled, descriptor below; Kotlin default function flags6 public/final, no internal/synthetic restriction. S1/S6 supported normal UI initialization |
| Guidance provider | KNBaseSDK.sharedGuidance(), exposed through KNSDK | Pinned return KNDriveGuidance?, cached manager object. S4 describes a single guidance. Not a per-request allocator |

Exact INIT JVM descriptor:
`(Lcom/kakaomobility/knsdk/guidance/knguidance/KNGuidance;Lcom/kakaomobility/knsdk/trip/kntrip/KNTrip;Lcom/kakaomobility/knsdk/KNRoutePriority;I)V`.

No reflection/internal hook is required to call the individual operations. That does not certify the composed transition with pending private work. The constructor/INIT metadata was parsed from pinned view-v; stop from new drive-v. No compile probe or runtime experiment was used.

### Active-trip legality and necessary transition

Public stop is intended to end running guidance, including voice, without entering safe-driving mode. Public INIT supports ordinary initialization with trip/options. However S1/S2/S6 do not document an atomic old-session stop-and-drain→new-session restart while prior private W work remains.

Inherited D256 INIT state dispatch is decisive: G.Init calls internal start; G.OnRouteGuide or G.OnSafetyGuide only configures view/state/current-route display. Therefore:
- direct INIT against active G cannot honestly guarantee switching to new trip;
- fresh W does not change this G-state branch;
- guideCancel produces safe-driving, not the required G.Init baseline;
- observing Init after stop is at most a state observation, not old-work exclusion.

A valid stopped baseline plus no stale interference would be required before the candidate's INIT. No exact supported issuance point for that combined prerequisite is established. Stop-return, an ended callback, a timeout or detach cannot stand in for it. The candidate is not an executable recipe.

### Identity and options

| Value | Required identity/source | Established limit |
| --- | --- | --- |
| Destination | Exact newly requested goal carried by Tnew | No change to user intent or old-goal reroute |
| Tnew | Exact request-produced, authenticated KNTrip | A Java reference is not deep immutability or route readiness; no trip/config mutation approved |
| Wnew | Fresh physical KNNaviView, distinct from Wold | Wold handlers cannot directly write Wnew instance fields merely through captured Wold; no global isolation follows |
| Gnew | Same authenticated shared KNDriveGuidance in this candidate | New W does not produce new G. A fresh sharedGuidance call normally returns cached same G; no isolated-G factory contract established |
| Priority/avoid | Immutable exact D242 H→O requested tuple, canonical priority decode before entry | No currentRoutePriority, Wold fields, UI defaults or second resolver fallback |
| Mode/authority | Genuine new INIT operation with original mode reconciled throughout new admissible evidence | Existing NEW attempt cannot simply be relabelled INIT; no remint authorized |

The D252 SDK_NULL recipe boundary remains; nothing here expands configured-trip admission. INIT receiving Tnew is the destination-change operation itself; no later NEW and no preparatory extra INIT.

## 6. Selected candidate static sequencing and asynchrony

PCs are offsets inside named methods. Package prefix for abbreviated helpers is com.kakaomobility.knsdk.

1. KNDriveGuidance.stop(): allocates KNDriveGuidance$s(G)@0..5; calls z/r0.a(Function0)@8; returns@11. Base KNGuidance.stop is a no-op, so the concrete drive-guidance identity matters.
2. z/r0.a creates a coroutine scope on the guidance dispatcher, launches r0$a@43 and discards the Job@46. r0$a uses withContext@70 before inner execution. Public stop does not return an await/join handle. Dispatch may be immediate or deferred depending on runtime context; no unconditional completion-on-return claim.
3. KNDriveGuidance$s.invoke checks G.guideState against Init@4..12. If non-Init, it requests Init through setGuideStateWithRemoveSimulGuidance@20, stops GPS updates@39, clears route container@65 and G.trip@72, stops sound@78, resets route flags and invokes certification work@172. Already-Init path skips that body. This is not an enumerated Wold-callback sweep. State changes occur before all subsequent stop work finishes.
4. Inherited Wnew.INIT writes G/Tnew/Pnew/Anew, then reads G state. Only Init branch calls internal G.startWithTrip(Tnew,Pnew,Anew)@250. Other branches do not guarantee new START. INIT return remains historical assignment/branch-return only.
5. For this concrete G, internal KNDriveGuidance.startWithTrip checks priority, constructs KNDriveGuidance$r(Tnew,G,Pnew,Anew)@15 and submits via r0@18. This is inspection of INIT's internal behavior, **not a proposed direct app call**.
6. r constructor captures trip@5, G@9, priority@13, avoid@18. Unlike n2/e, that queued lambda does not capture W or reload W priority/avoid for its route request. It later assigns G.trip@259, binds trip guidance@277, transitions OnRouteGuide@286, then requests G.trip.routeWithPriority using captured priority/avoid@310/314/340.
7. r checks existing G.trip equality at its entry and can return@466 if already equal. It also reads mutable G.trip in its body. Captured arguments remove the specific deferred-W-options seam, not every shared-G concurrency or stale-result issue.
8. Route callback r$a captures G/Tnew and submits another guidance operation g via r0@30. D256's KNTrip request-pool/Handler/external producer limitations remain; no route multiplicity/drain proof is added.

Thus even a favorable INIT branch is asynchronous downstream. There is no guarantee that stop's public return, INIT return, first route callback or FIRST means all old work is gone. Synchronous/reentrant FIRST must still be tolerated under D252; this inspection does not certify a particular FIRST latency or prove synchronous FIRST occurs on every pinned runtime path. No queued-once assumption substitutes for callback identity.

## 7. D257 writers, old work and fresh-W limits

| Work/writer | W-field effect | Remaining effect on candidate |
| --- | --- | --- |
| Old n2/e | Writes/reads Wold, captured old trip | Can call Wold.guidance (same G).startWithTrip(Told,old/current options) after candidate stop or restart |
| Old W$g$a option result | Writes Wold options, not Wnew options | Wold reroute helper can issue reRouteWithPriority on same G, potentially affecting current Tnew with stale options |
| Old c/e/g/o listeners | Restore/change Wold options | Retained rollback/reroute/error paths survive W identity separation; no supported revoke/drain established |
| Old retry closure | Captures Wold/error/Told | May create later n2/e and route work; clearing current app delegates cannot revoke it |
| Old Handler/route delivery | Own retained closure | Can arrive after stop/replace; pool release is not join |
| New W's later UI/error writers | Wnew has ordinary SDK menu/error behavior | Same internal writer surface exists on Wnew. However selected INIT's captured internal start arguments do not use NEW's n2/e deferred W options; no claim of permanent Wnew immutability |
| SDK global effects | Sound/GPS/actor/request pool/certification | Separate W Java fields do not isolate these resources |

Concrete permitted/missing-proof ordering: old private NEW route result remains pending → public stop submitted/completes its own body → Wnew initializes on favorable Init state → old n2/e later calls start on same G using Told. Rejecting old app FIRST/history cannot undo that vendor effect. Alternatively a retained Wold route-option result reroutes current shared G with old options. These are static non-exclusion counterexamples, not observed device traces.

A same-W D257 deferred tuple problem is **avoided narrowly for the chosen new INIT argument capture**, but the overall old-work authority problem **persists at shared G**. D257 writer exclusion C/NOT SUPPORTED remains. No app-only tombstone, view identity, new proxy or endpoint grants control over private SDK calls.

### Fresh view, canvas, lifecycle and delegates

Ordinary fresh W construction is supported; active replacement with old work isolated is not thereby proved. MainActivity2455–2463 currently constructs W, sets dark mode, assigns naviView, removeAllViews/addView and resumes the map. This establishes current presentation wiring only, not a navigation-session replacement protocol.

D257 attach installs component delegates and detach clears current delegates; old closures retain W. New attach can install new internal listeners. W initialization registers observers and guidance-related callbacks; shared G's six delegate slots are shared physical slots, not per-W multiplexers.

Current lifecycle forwards map onResume/onPause to current naviView and global SDK foreground/background methods; onDestroy does not certify private callback drain. Replacing the canvas alone would redirect future current-view lifecycle forwarding while retained old work can still exist. Exact old/new map pause/resume, attachment V, listener ownership and safe old cleanup need an approved lifecycle contract; this audit neither implements it nor infers it from removeAllViews. No raw View hack is selected.

Six new proxies would require authenticated ownership of the actual G slots, late unanimous-six proof, and exact old-own cleanup that cannot clear new slots. Delayed old events may reach whatever delegates G holds then; new proxy identity by itself does not prove that a vendor event originated from the new request. H/O/trip/FIRST freshness remains mandatory.

## 8. Actual C issuance and FIRST integration constraints

Current LegacyGuidanceOwnership source:
- private constructor; dormantProduction singleton created with cleanTestProcess=false → UNKNOWN_BASELINE.
- prepare accepts only phase FREE with valid realm markers.
- enter irreversibly changes PREPARED→CONSUMED and sets reuseConsumed.
- cleanupSucceeded returns to FREE only for disarmed PREPARED/no-entry cleanup, never CONSUMED.
- STOP_RETURN/CANCEL_RETURN/GUIDE_CANCEL_RETURN/SDK_RELEASE_RETURN are observations without phase reset.
- host/lineage loss after entry only changes eligibility.
- isolatedCleanTestRealm creates FREE for fake tests only; it is expressly not production reset/issuance.

The candidate would require a **separately justified valid INIT attempt/C realm** and exact Wnew/G/Tnew/options publication. Such production issuance is not available in the inspected current core. New W/V/Activity, a marker, or repeated dormantProduction() does not create it. Reusing consumed C, calling the test factory, converting a NEW attempt's mode, or treating stop as cleanup are forbidden. Stop is itself an external navigation effect requiring separately sound authority/order; D252's one-expression enter→INIT contract does not automatically authorize a composite stop+INIT transaction.

FIRST contract can be retained conceptually: exact claim/fresh read/freeze → H.bind/O association → START_OBSERVED → history, with six proxies/HI installed and validated before INIT can emit anything. No synchronous callback may arrive before its authority preparation. D252 return/throw ambiguity/no rollback remains.

But compatibility is **conditional, not CLOSED**: fresh publication, old-event rejection on shared G, separately valid C issuance and old cleanup ownership must be proved. INIT with G active may emit no new start; START cannot be fabricated from normal return. An old shared-G event cannot be attributed to Tnew solely because the new proxy is installed.

## 9. Terminal and semantic decision

The candidate requires either supported exclusion of all old effects on G across the restart boundary or genuinely independent effect identity. This candidate uses same G; W separation does not meet the latter. Exact old-work quiescence must cover more than private n2/e: retained dialog/retry/Handler/guidance-actor work can also affect G.

No supported exact terminal receipt is established. Stop-return and guideState.Init are newly inspected state/submission facts, not no-later-effect receipts. Inherited D256 cancel/release/ended/detach/timeout limitations remain. No marker, FIRST result, Activity destruction or reset is promoted to terminal. Process death is not an in-process restart recipe.

Observable conditional delta: old guidance and voice end; there may be a gap without safety guidance; view/map presentation is recreated; callbacks/history include end/start boundaries and failure may leave guidance stopped. Duration, route outcome and exact popup sequencing are not guaranteed. Product approval would be required even if technical exclusion were supplied; this audit does not silently approve the delta.

| Decision axis | Result |
| --- | --- |
| Individual operation support | YES: public stop / ordinary fresh W / INIT |
| Exact new trip/options expression | Possible in favorable Init branch; not unconditional active-trip replacement |
| Semantic class | Conditional BOUNDED SEMANTIC DELTA, not established equivalent |
| Full active transition contract | UNRESOLVED |
| Old W direct field separation | YES bounded by distinct instance/captured target |
| Shared-G/no-stale-effect isolation | NOT PROVEN |
| Current valid new C issuance | Not available in current production core |
| FIRST/proxy reuse | Design-compatible only after unresolved identity/issuance premises |
| Final candidate verdict | **E / UNRESOLVED**, not A or B approval |
| NEW current path / INIT | BLOCKED / D252 READY bounded unchanged |
| Direct implementation blocker / smaller prerequisite | YES / YES |

## 10. Preservation and change accounting

D242/D245/D247/D250/D251 CLOSED bounded. R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Version0.5.21/code50 unchanged.

Source/test/Gradle changes=0. Test/build/compile/CI/vendor/native/device executions=0. Static inspection and official-document research only. No production wiring, alternate operation, C issuance, FIRST/proxy/core changes, navigation/provider/Fuel call, AWS/secret access, waypoint mutation or Kakao contact.

Exactly four docs-only paths: this new D258 file, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing histories remain byte-for-byte as suffixes after inserted latest prefixes. No AAR/disassembly/source artifact is committed. Commit uses [skip ci]; final SHA/main verification is reported separately.

## 11. Exactly one NEXT EXACT TASK

**EXACT SHARED-G OLD-WORK EXCLUSION ACROSS STOP → FRESH-W INIT / SUPPORTED CONTRACT EVIDENCE ONLY**

Smallest technical prerequisite for this one candidate: determine whether a supported pinned contract can establish an exact boundary after which pre-stop Wold/route/dialog/retry/Handler/guidance-actor work cannot start, reroute or otherwise replace guidance authority on the same G used by Wnew. Require exact scope, issuance, lifetime and no-later-effect semantics. Merely observing Init, returning from stop, draining one queue, changing delegates or discarding W does not qualify.

This is a narrow same-G effect-isolation question, not another W writer/read-set audit, broad alternative discovery, implementation or permission to contact Kakao. If no supported contract exists, record that and reject approval of this candidate. C issuance, lifecycle/FIRST integration and product delta are recorded downstream limitations, not additional NEXT tasks; closing this evidence prerequisite alone would still not authorize implementation.

Selected, NOT STARTED. STOP.
