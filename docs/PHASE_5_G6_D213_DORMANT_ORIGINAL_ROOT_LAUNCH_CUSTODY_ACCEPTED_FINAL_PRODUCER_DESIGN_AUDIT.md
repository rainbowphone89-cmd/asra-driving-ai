# D213 — Dormant original-root launch custody / accepted-final-producer design audit

Date: 2026-09-27 KST. DESIGN / EVIDENCE / DOCUMENTATION ONLY.

## 1. Verdict and bounded scope

**Verdict A. Concrete smaller prerequisite blocker NO. Dormant implementability YES.** Freeze one private original-root custody owner using the actual Pco/S APIs, without changing a closed core or adding a root-live query. The owner creates its root and keeps the S child chain from registration; it never authenticates an arbitrary incoming WorkStep. Original route success is retained separately from S final-stage arrival. This closes D212's two-root substitution and error-child schedules at the trusted adapter boundary.

Input remote main was checked first and matched a678cb99cac46b2798337ec82d3d21c8ccabd396. Read current prefix, [D212 prerequisite audit](PHASE_5_G6_D212_ACCEPTED_PRODUCER_EXACT_PAIR_PUBLICATION_PREREQUISITE_DESIGN_AUDIT.md), requested source, HI compose/publication, and D209 pair/scope clauses only. No whole-history read, implementation, tests/build/CI rerun, SDK/provider/device execution, C.enter, INIT/NEW, C FREE or root settlement.

Source aliases and anchors at input main:
- M: app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt.
- Pco: sibling action/AppWideFactoryAdmission.kt; S: LegacyTerminalSettlementAdapter.kt.
- P/H/V/L/C/HI: LegacyGuidancePreparedEvidence / LegacyHostGeneration / LegacyViewAttachmentIdentity / LegacySdkLineageHolder / LegacyGuidanceOwnership / LegacyGuidanceHostIngress.
- W is raw KNNaviView, trip is raw KNTrip, tau is V.Token. Tau does not contain W and is not a trip.

This freezes a dormant implementation and its trusted placement preconditions. It does not prove real SDK callback request identity, arbitrary malicious in-module/reflection callers, Android threading or actual physical lifecycle mediation. A private constructor/Boolean by itself is not proof; the fixed creation and dispatch sites below provide provenance.

## 2. Selected owner, files and API boundary

Select **private nested non-inner MainActivity.OriginalRootLaunchCustody**, private constructor and fixed original attachment/preparation context. Future source delta is limited to inactive private structural additions in M, with a new dedicated test:
app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt.

No new top-level action-side core is needed. Nested placement allows exact original-A private-field/slot checks and later lexical access to OriginalPair/AcceptedLaunchScope without a public host facade. Existing launch/callback/lifecycle/helper/listener/delegate bodies and D210 port/state remain unchanged.

Permitted supporting private types are records/commands, not additional root owners:
- CustodyAttachmentRecord and pending attachment-capture record (§3).
- CustodyRawCapsule and immutable copied launch-input record.
- FactoryReply, RouteReply and fixed worker/route/final command wrappers.
- An opaque per-stage invocation identity and final-arrival gate.
- OriginalLaunchCustodyDriver: named transport/scheduling seams for deterministic fakes and a later separately reviewed product adapter.

Add nullable private originalRootCustodySlot and attachment-record/capture slots, initially null. No product initializer or old method calls the new owner or driver. No product SDK driver is implemented in the selected slice.

Creation belongs only to the original-A private start-preparation factory: empty exact owner slot, trusted attachment record/current W, copied O inputs and preselected mode. It creates the owner locally, publishes it to the still-empty exact originalRootCustodySlot on the original lane, then admits the root/initial step and prepares it before any command escapes. Admission/registration/preparation failure removes only that exact slot. Private fixture construction may supply isolated Pco/C and fake driver; it is not a production clean-baseline API. The production choice remains dormantProduction C/Pco, which cannot manufacture a FREE C baseline.

No public/internal fromTuple, fromCurrent, fromAccepted(Boolean), adoptRoot, attachPrepared, bindForeignStep, currentActivity resolver or generic accepted-callback API. Neither an existing root nor P nor a WorkStep is accepted from a later caller as authority. Inspection returns raw-free diagnostic state only, never a runnable scope or transferable final permission.

Exactly one owner is created per admitted ordinary root. It never resets/retargets to a successor. While pending, A's exact slot and outstanding owner-authored S/transport continuations may strongly retain the owner. On retirement, raw capsule and exact A slot are cleared; outstanding callbacks may keep only a raw-cleared owner/accounting graph. Independent accounting may retain root/step identities while unresolved; no root settlement or guaranteed callback drain is inferred.

## 3. Exact W / tau attachment provenance

V.Token (V30–44) binds V/H/L, not raw W. V.matchesCurrent(tau,H,L) plus a separately chosen view is insufficient.

Freeze a **private original-A attachment capture record** issued only from the trusted attachment-success path:
1. Before physical attachment, the trusted owner records exact A/O/W/process/H/Holder/L/V and the exact V.beginAttachment attempt. No token/current-view lookup later can replace them.
2. Physical installation is performed by the future attachment adapter, outside this task. It must return normally with that exact W published to original.naviView and parented to original.canvasHost.
3. In the same original-A serialized success stack, validate that exact pending record, H/L and raw W/parent before and after the parent read; call V.commitAttached on its exact attempt. Build CustodyAttachmentRecord from **the captured W and returned tau**, then publish only against that same pending record/current original-A slot. Recheck exact H/L/tau and raw relation before reporting usable attachment custody.
4. Any reentrant loss/failure retires only that exact V attempt/token as applicable; no success record, no successor cleanup. No arbitrary (W, already-created tau) adoption function.
5. Record fields are fixed process/H/Holder/L/V/tau plus weak exact A/O/W references. The Activity slot is compared by record identity. An owner promotes this exact record once into its bounded raw capsule; it never selects a different record on later callbacks.

The next dormant source may include these unused record-capture/finalization helpers and fake parent checks, but no addView/removeAllViews, lifecycle listener wiring or SDK initialization. Fakes execute real V.beginAttachment/commitAttached and the same private record path with a mock successful physical attachment. This is not evidence that the product attach path is already mediated.

Same W with a new tau: old record is no longer the exact installed record and V.matchesCurrent(oldTau,H,L) is false. Same reference W cannot revive it. Weak W is a retention choice, while typed tau is attachment-interval identity; neither substitutes for the other.

## 4. Actual source, chronology and ownership transitions

Current M3165–3199 captures raw W and calls O.beginLaunch directly. M3209–3234 uses Thread/factory and direct pending-trip binding; M3236–3254 routes then checks pending launch/error/empty in final main action. M3256 resolves guidance, M3266–3271 assigns delegates, M3292 chooses mutable INIT/NEW mode. None is replaced here.

Freeze the future dormant chronology:

| Order | Exact operation |
| --- | --- |
| 1 | Original-A private factory promotes its existing trusted attachment record; chooses mode once and copies required O launch inputs outside H/O locks. Construct one owner locally. |
| 2 | That owner calls Pco.beginLegacyRoot(ORDINARY_LAUNCH), registerInitialStep(root,ORDINARY_WORKER), then its own S.watchRoot(root,initialStep,capture-only observer). The S instance is constructed by this owner with the same Pco; no foreign S/Pco pairing. |
| 3 | Verify original attachment/H/L/tau/raw parent/current owner slot. Owner constructs P.EarlyEvidence from its fixed fields and calls P.prepare(C,fixedMode,early). |
| 4 | On Prepared, fix this P and rawCaptureKey; publish the keyed raw capture from the already captured W/tau/A/O/root. No SDK trip yet. No raw map. |
| 5 | H.process.beginLaunch(fixedH,root,A,O) runs deterministic exact O.beginLaunch(copied inputs). Store returned opaque claim once. |
| 6 | P.bindClaim(that claim); retain exact ClaimBinding. Recheck H/root/A/O and owner eligibility. Only then allow worker submission. |
| 7 | S.ordinaryWorker for the owner's exact root/initial step. The factory submitter receives only the owner-created FactoryReply for its elected sink. |
| 8 | First accepted successful factory reducer fixes trip once and exact H.bind -> O.bindPendingTrip uses that same reference. Failure retires guidance custody; no alternate trip/rebind. |
| 9 | S returns the ORDINARY_ROUTE child through the owner's private factory dispatch closure. Store a one-shot route command bound to this owner/transition and pass that exact child to S.asyncStep internally. |
| 10 | First accepted route reducer stores the original route decision once. S governs when the inherited final child is registered and dispatched. |
| 11 | Private route dispatch receives the same-root ORDINARY_GUIDANCE_EFFECT child. A private final command enters S.asyncStep for that exact child; no caller-supplied step/context. |
| 12 | Final scheduling normal-return/arrival gate (§7), S first response and original SUCCESS decision, then exact owner/P/key/claim/H/L/tau/W/trip gates. Only now enter the private accepted-final body once. |
| 13 | The selected dormant implementation records bounded acceptance diagnostics, then exits/retire-cleans without issuing pair/scope, composing or entering. Future integration may insert pair/scope issuance only inside this same body. |

Attachment **existence** necessarily precedes root preparation because early P requires current tau/H/L; the root then retains that already-issued record. “Root/S custody created -> attachment provenance retained” means adoption from the original trusted record, not creation of a raw trip/token after P.prepare.

The raw trip appears only at step 8. P.bindClaim precedes asynchronous escape. Mode is immutable before P.prepare and equal to P.mode; no late safeDrivingAfterCancel lookup selects/remodes a final action.

## 5. Root and S child chain: no generic step authentication

Pco62–74 creates root and initial step; Pco88–97/133–145 creates children under the same lock/root as their parent. S257–276 elects one reducer/handler; S292–306 waits for submission normal return, handler completion and any queued action's execution plus enqueue return. S163–193 controls staged dispatch return. These exact transitions supply provenance.

Owner fields contain only fixed root/initial identity and at most one expected route/final command slot. No root-id map or history. Private closures supplied to S are constructed by this owner; they capture **this owner and SDK-free invocation identities only**, not A/capsule/W/trip/driver/raw response. They cannot receive a context X parameter when executing Y.

Each inherited child is used only at the dispatch site which receives it directly from this owner's S operation. A private command is allocated with owner identity + the exact child + the expected parent transition. It is stored once, compared by reference on execution, and consumed once. The driver receives a named execute-only command; it cannot provide another WorkStep or replace the command's owner/context. Wrong stage, already-issued child slot, foreign command/owner, retired parent or duplicate command denies before submission.

Do not expose dispatch(child) as a generic authenticated API. A stage enum check alone is not provenance. At the first S delivery, the actual private S callback origin is the trusted fact; there is no pretend root-of-step query. Tests can reject swapped opaque commands and verify no bare WorkStep entry API. Arbitrarily invoking/replacing private S dispatch closures through hostile reflection lies outside this trusted placement contract; a claim to authenticate such an invented origin would be false.

S.asyncStep may return null because entry was staged (S422–424); S.ordinaryWorker Boolean and operation handles also do not prove final admission. Never use their return shape to publish scope, retire a legitimate staged winner or discover the “current producer.” Actual submit/response/handler execution uses fixed owner identities.

ordinaryWorker internally claims the initial step and calls committedFactory after its worker-start return gate; do not call S.factory again on the already-claimed worker. Its fixed onNoInvocationCleanup invokes exact local retirement only. It cannot call finishRoot or declare C FREE; any S close-refusal step bookkeeping remains S-owned.

The watchRoot observer is accounting-only. It captures raw-free terminal-tail facts and cannot mint a final scope, clear another launch, call finishRoot, declare C FREE or obtain current Activity. S's existing SDK-free lineage maps are reused as-is; no new raw registry is added.

## 6. Driver/reply seams and one-assignment decisions

Select a private named OriginalLaunchCustodyDriver seam, with fixed operations for worker submission, factory submission, route submission with the **already fixed trip**, route/final command dispatch, final arrival scheduling and optional bounded cleanup queueing. Each operation receives an owner-created named command or reply object. Driver has no method returning accepted=true, supplying P/key/root/H/L/V/WorkStep, choosing a current A/view/trip, or running a caller-selected final continuation.

Driver is retained only inside the detachable raw capsule, never an independent permanent owner field. The selected slice supplies fake implementations in tests; no production SDK calls/driver are added. A later real driver must obey the same fixed callback association and lane contract, and is separately audited.

Owner stores no arbitrary user lambda, resolver bundle, AssemblySource or raw SDK callback packet. The lambdas required by the existing S API are fixed owner-authored plumbing, not caller-supplied authority. A scheduling wrapper may temporarily carry the exact S one-shot worker/queue continuation; it cannot swap it for arbitrary work or retain a raw response. Its graph reaches the owner through S, and raw lifetime is bounded by capsule retirement.

### Factory

FactoryReply is bound once to owner + exact elected S response sink/initial operation identity. It exposes only delivery of that request's callback arguments. Call sink.accept first; all raw classification and custody mutation occur inside the elected reducer. Duplicate callback does not execute the reducer, store a trip, fail H or clear the winner.

The reducer distinguishes success (nonnull trip/no error), definite error and malformed/contradictory result conservatively. No-error/null-trip is not SUCCESS. A conflicting error+trip may be classified CONTRADICTORY/uncertain rather than adopted. These conservative invalid cases cannot create a route success.

For a success, reserve a one-assignment trip slot under the local owner lock, retaining that exact reference. Run H.bind outside that lock, with exact original A/O/root/claim and deterministic O.bindPendingTrip(number,sameTrip). Require Applied(true), still same owner/capsule/claim and fresh H relation afterward before returning S.SUCCESS. Failure retires/clears the capture; the assignment-used bit stays one-way and cannot enable replacement after nulling. No current trip lookup or retry.

### Route

RouteReply is bound to the owner-created route operation and the already fixed trip. No external final-success Boolean is accepted. The first elected reducer classifies raw callback arguments, stores a copied enum once and discards the raw error/list/route payload before returning. Only a null error and nonempty route result on an exact current launch yield SUCCESS. Any SDK list predicate is a reentrant external seam, checked before/after; do not read route diagnostics.

Freeze original RouteDecision:
- UNSET before the first accepted route result.
- SUCCESS.
- ERROR for definite error branch.
- EMPTY for no-error null/empty route result.
- STALE for already superseded/retired exact launch.
- INVALID for malformed/contradictory input where applicable.
- UNCERTAIN for unknown submission/reducer failure before a reliable decision.

Once a reliable original decision is stored, later loss is a separate retirement reason; do not rewrite prior SUCCESS to manufacture another result or permission. Map SUCCESS -> S.SUCCESS; ERROR -> S.ERROR_ONLY; EMPTY -> S.EMPTY; STALE -> S.STALE; malformed/contradictory -> corresponding S invalid outcome/uncertainty. Original M rejects any error/empty result; no error-bearing result can become SUCCESS here.

S397–411 may still issue a guidance-effect child for ERROR_ONLY. Its final action handles denial/cleanup only. It cannot change the stored ERROR to SUCCESS merely because its own response was accepted.

## 7. Final scheduling and private acceptance

A final child is root lineage, not final authorization. A main-thread runnable arrival is also not proof its enqueue call returned normally.

Freeze a raw-free final scheduling gate owned by the exact final command:
- fixed owner/invocation/child/sink identities;
- arrived, enqueueReturned, failed, consumed flags, monotonic under local lock;
- no payload/Checkpoint or user function;
- failed/retired dominates; consume at most once only after arrived AND enqueueReturned.

In S.asyncStep's submit body, the owner asks the named driver to schedule its FinalArrival command. Inline arrival records arrived and returns without calling the final reducer until the schedule call returned normally. If schedule throws after inline arrival, mark failed/retire and rethrow to S; there is no final acceptance. With a later arrival, the gate drains only after normal return and on the agreed original app lane. If the thread that observes both flags is not that lane, deny/retire rather than execute off-lane, block, spin or borrow a previous main-thread check. A future transport must supply compliant delivery; runtime liveness/threading is not proven here.

This is a local adapter return gate, not a new Pco/S authority or an accepted scope carried asynchronously. It parallels S's existing worker/dispatch return discipline and does not modify S. Once the gate admits, it invokes the exact captured S sink with owner-authored reducer/handler. S still elects the first response and owns final-step accounting.

Inside the actual final handler:
1. Distinguish handler-entered from accepted-final. ERROR/EMPTY/STALE/INVALID/UNCERTAIN or retired owner never enters the accepted body.
2. Require stored original RouteDecision.SUCCESS; same owner/root/S chain/final command and one-shot final invocation; exact raw capsule and original-A custody slot.
3. Fixed P/key/EarlyEvidence/ClaimBinding/mode must still be the values issued by this owner; no fromEvidence/fromTuple adoption. P diagnostic phase/count is not authority.
4. Exact H.effectAtDelivery and H.checkBoundTrip -> O.isCurrentPendingLaunch(number,fixedTrip) must pass; exact Holder/L and V/tau must pass.
5. Exact attachment-record identity, fixed raw W === original.naviView and actual parent relation must pass; bracket parent read with local retirement/capsule identity and H/L/V checks. No local lock held across that seam. Reject inherited O monitor before H.
6. Claim the local final-visit identity once and recheck after external seams. Run private acceptedFinalBody() with no foreign context/WorkStep parameter, on this stack only; clear active visit in finally.

This proves eligibility to attempt the later pair/assembly boundary, not that C can seal/enter or that a P diagnostic is a reusable lease. P.claimAssembly/reserve and HI freshness remain mandatory later. No accepted capability or raw tuple is returned to the caller.

The next dormant implementation's acceptedFinalBody has only fixed raw-free diagnostic recording. It must not invoke an injected arbitrary observer/callback or issue OriginalPair/AcceptedLaunchScope. After recording it returns and takes no-entry retirement. Tests inspect the resulting diagnostics; a historical acceptedOnce flag grants no later permission.

For future integration only, this private body is the sole permitted lexical issuer of D209 OriginalPair and AcceptedLaunchScope. Its active/composing flags report that actual invocation. Creation elsewhere, an error child, current callback presence, sdkInitialized/guidanceActive/sharedGuidance, inspect count or a supplied true flag is forbidden.

## 8. Closure of the two D212 schedules

| Schedule | Frozen closure |
| --- | --- |
| Context X supplied while actual S producer Y runs | Y's S closures/commands have no context argument; the final command is privately issued by Y and compares owner/expected-command identity. An X command cannot occupy Y's expected slot. Y's private body only promotes Y's fixed capture/P/key/claim/trip. There is no later bare-step/tuple authentication surface. P/H/L/V/O alone still cannot repair a bypass of this origin rule. |
| ERROR_ONLY route child reaches ORDINARY_GUIDANCE_EFFECT | Same owner retains original ERROR. Final reducer/handler may run for cleanup but step 1/2 denies accepted body, hence no pair/scope eligibility. The final stage never fabricates a new route SUCCESS. |

Whole coherent foreign tuple, same W/new tau, or newer raw trip cannot replace a fixed owner field. A new launch needs a distinct owner, root, preparation/key and independently issued claim; old cleanup cannot retarget it. No new marker minting outside P's existing factory/bind/assembly choreography.

## 9. Local state, lanes and retirement

Select bounded Phase: CREATED, PREPARING, READY, FACTORY_PENDING, ROUTE_PENDING, FINAL_PENDING, FINAL_RUNNING, RETIRED; exact per-stage invocation references and a separate irreversible retired flag. These are owner-local sequencing/denial facts, not Pco state replicas or independent permissions. Original RouteDecision and at-most-once diagnostic facts are preserved after retirement.

One private owner lock covers only fields/reference claims/capsule exchange and gate flags. Never hold it across Pco/S/P/H/O/L/V, driver/scheduler, widget/parent, or another owner. H -> deterministic O is the only requested cross-core mutation ordering. No O -> H. Reentrant retire wins the next pre/post gate; already-entered effects are not rolled back.

Creation, raw attachment/Activity slot checks and accepted-final body require real main-Looper identity. Worker/transport plumbing may submit on another thread but cannot turn that into final permission. Raw-response ownership and local trip reservation are serialized by the owner lock; H/O binds run unlocked from the owner with post-checks. Physical view checks occur only on the original lane. Future Android callback marshalling/Activity slot clearing remains subject to separate lane/lifecycle integration; fakes use a controlled lane.

retire is exact-owner and idempotent:
- Under local lock publish retired, fail pending gates, detach capsule and take its exact raw refs as invocation locals; never wait for callbacks.
- Outside lock P.retire then C.disarm(exact attempt), and exact H.fail/O.failPendingLaunch when the claim still belongs to this owner. A stale H refusal is not permission to affect a successor. No cleanupSucceeded/C FREE.
- Clear A.originalRootCustodySlot only if === this owner and on original lane. Off-lane loss immediately denies and clears the owner's capsule; the separately mediated original-lane cleanup may later clear only that same stale slot, never install/adopt a new owner. No checkpoint or active scope is queued.
- Preserve valid shared attachment tau on ordinary guidance failure. Only actual attachment/lifecycle owner may retire exact tau for real interval loss.
- Clear raw W/trip/driver/A/O and copied request references from durable custody; preserve SDK-free root/P/claim/typed provenance and diagnostic reason as needed for outstanding accounting.
- Known external submit/dispatch/reducer/handler throw retires before rethrow to S, because S may catch exceptions internally. Failure wrappers must not rely on an exception escaping S.
- S retirement/accounting completion is not inferred from local cleanup. Unknown submissions and roots stay blocked; no finishRoot call, fake TerminalTail or successful no-entry receipt.

No timeout is introduced. While an otherwise valid factory/route response has not arrived, the owner can remain pending with bounded raw capture until an actual retirement/lifecycle decision. Lack of callback is not completion. After known loss/uncertainty raw custody is cleared even if S retains SDK-free obligations. General fatal-allocation/VM recovery and universal GC freedom are not claimed.

## 10. Failure ownership matrix

A=eligible owner state, cap=raw keyed capture. “No endpoint” is absolute for the selected implementation: it never composes.

| Event | Owner/cap, H/trip, original outcome | Final/pair/scope/endpoint consequence |
| --- | --- | --- |
| Root admitted, prepare refused | Retire owner, clear initial raw refs; root/initial accounting debt preserved; no P/key/claim/trip | no final eligibility; no endpoint |
| P prepared, before H claim fails | Retire P/disarm attempt; clear cap; no claim/trip | no scope; no FREE/root settlement |
| Claim obtained, factory definite error | Exact H fail if current; cap/trip cleared; definite error reason retained | no route success/final scope |
| Factory duplicate response | S refuses reducer; no second assignment, H mutation or cleanup of winner | original chain alone continues |
| Trip bind failure | Preserve assignment-used fact; retire/clear raw trip; exact H-only failure handling | no replacement/rebind or final eligibility |
| Route ERROR_ONLY | Original ERROR retained; deny/retire guidance custody; S may dispatch cleanup final child | that child cannot issue scope |
| Route empty | Original EMPTY; retire cap/claim/trip; S.EMPTY yields no child | no final eligibility |
| Route stale/superseded | Original STALE or separate stale-retire reason after earlier decision; clear only old cap | successor claim/owner/tau untouched |
| Final child duplicate response/command | S response/local command gate rejects; no mutation of accepted winner | no second accepted body |
| S synchronous dispatch then throw | Owner dispatch wrapper retires/rethrows; S keeps exact child uncertain and does not run staged entry | no final acceptance from staged command |
| Queued action | Use S.QueuedAction only for bounded owner-authored cleanup/presentation-independent work; S waits for enqueue return plus action execution before child transfer. No raw callback packet or active scope is captured | queued action alone cannot issue scope; throw retires/uncertain |
| Handler entered but not final-accepted | Retire/clear own cap after denial; retain original route decision | no scope/compose |
| Final action throws | Retire in wrapper/finally; S uncertainty preserved; exact H-only cleanup | no escaped accepted scope/endpoint |
| Final scheduling inline arrival then throw | Final gate fails before sink reduction; raw cap cleared, S marks uncertain | accepted count zero |
| Final action normal return without later entry | End visit then retire P/disarm/H pending launch, clear cap and exact owner slot | accepted diagnostic may remain, but no later install authority; no endpoint |
| Ambiguous submit/start/queue | Retire on observed ambiguity, clear raw custody, leave Pco/S obligations uncertain/blocking | no retry/remint/settlement |
| Response never arrives with no known loss | Remain pending bounded custody until an actual owner/lifecycle cancellation; no fabricated timeout completion | no final eligibility |

The source guarantees child creation/dispatch after its prerequisite S facts under the trusted sole-owner API protocol. A direct external mutation of Pco/S private bookkeeping is not repaired by this owner. Source/adapter failure branches must preserve blocking uncertainty rather than report successful cleanup merely because no child was observed.

## 11. Retention graph and prohibited escape

Pending graph:
A exact custody slot -> owner -> nullable CustodyRawCapsule -> exact A/O/W/driver and, only after accepted factory, exact trip.
Owner also holds SDK-free Pco/S/root/P/key/H claim/Holder/L/V/tau, bounded command identities and copied enum/state. H already weakly references A/O. Attachment record uses weak A/O/W.

Strong W/trip in the pending raw capsule are deliberate: an outstanding ordinary launch must retain its original objects, not resolve replacements. They are bounded to one owner and cleared on retire or future exact capture transfer. This differs from D210 OriginalPair's weak W/trip and HI's later strong attached capsule; no extra strong duplicate survives the transfer boundary.

The future consume path must remove launch raw ownership while same-stack locals feed HI. P/key/typed identities may remain; OriginalPair and accepted scope are separate. D213 does not implement consume/compose or return a reusable raw snapshot.

S callbacks, reply objects and scheduler commands may outlive the Activity but must capture owner only (plus exact SDK-free S continuation/identity). They must not close over promoted capsule/driver/A/O/W/trip/raw error/routes. Promotion locals are permitted until current stack unwind. The driver itself is detachable with capsule. Test-driver fixture roots are not a production GC proof.

Forbidden durable owner/support fields: raw guidance, KNError/route-list/voice callback payload, Checkpoint, AssemblySource, AssembledEvidence-to-raw resolver, arbitrary user lambda, global key/root->raw registry, history list or successor Activity. The accepted one-assignment trip is the explicitly permitted launch-custody exception, not permission to cache other callback payloads.

## 12. Dormant implementation and deterministic evidence

**Implementation-ready YES** under the above private trusted placement contract. Future scope:
- M imports, private records/slots/nested owner, named driver/replies/commands and bounded helper methods only; no existing product body/initializer changed.
- New OriginalRootLaunchCustodyTest.kt.
- Pco/S/P/H/L/V/O/C/HI, OriginalAPort, proxy and SlotPort unchanged.
- No real driver/vendor call, pair/scope issuance, P.claimAssembly/HI.compose integration, delegate install/arm, C.enter, INIT/NEW, lifecycle/voice mediation or root settlement in this implementation.
- The positive fake path ends with accepted-final diagnostic then normal no-entry retirement, not a dormant endpoint left for future asynchronous installation.

Fixture: Robolectric main Looper and mocked exact A/W/parent; actual Pco.isolatedTest, S constructed from that same Pco, real H/L/V/P/O and C.isolatedCleanTestRealm. Use private reflection to construct/access the fixed dormant boundary; no public production test factory. Produce W/tau through the defined attachment capture and real V commit, not universal-true token checks. Fake named driver controls callbacks/normal return/throws/queues, never KNSDK constructors/entry or network/device behavior.

Future evidence groups, not predicted @Test counts:

| Group | Mandatory observations |
| --- | --- |
| A Same-root | Complete actual Pco/S worker->route->final chain; exact root/child inheritance. Swapped owner-issued commands rejected. No bare WorkStep authentication API. Wrong-stage/duplicate dispatch fails without clearing winner. |
| B Preparation | Wrong P/key/H/L/V/W and coherent foreign tuple cannot be adopted; same W/new tau fails; prepare before claim and claim bind before escape; production unknown C refuses without fake clean reset. |
| C Trip | First same-owner accepted factory trip binds once to H/O; identical duplicate and replacement callback do not rebind; foreign reply/command cannot inject another owner's context. Preserve vendor-request-identity limitation: a dishonest transport fabricating payload provenance is outside contract. |
| D Outcome | SUCCESS reaches final once; ERROR_ONLY creates cleanup child but no final acceptance; EMPTY/STALE/invalid deny. Later flags/final stage cannot rewrite original decision. |
| E Final | Handler-entered versus accepted body; exact fixed tuple/current gates; duplicate response/arrival/foreign invocation denied; accepted diagnostic cannot authorize a later call. |
| F Failures | Real S staged dispatch then throw; factory/route submit-after-inline-callback throw; final inline arrival then enqueue throw; queued action and callback throw; uncertain obligations remain blocking; no finishRoot/FREE. |
| G Retention | No forbidden fields or raw closures; retire clears own capsule and exact A slot; pending strong W/trip explicit; captured raw locals only until unwind; no forced-GC claim. |
| H Successor | Old root/claim/record cannot authenticate new launch; stale exact cleanup preserves new owner, H claim and attachment tau. |
| I Lane/return gate | Final arrival before/after normal return; both facts required; wrong lane denies; no waiting or async AcceptedLaunchScope. |
| J Denial boundary | Final normal return retires without endpoint; zero pair/scope/compose/install/entry/vendor calls on every path; actual core source unchanged. |

Source inspection of privately generated closures supplements fakes: tests must not claim that arbitrary hostile reflection can be authenticated by a private callback origin. All groups are future evidence, not D213 executions. Bounded two-worker core/runtime evidence remains open.

## 13. Inherited CI, product state and closeout

Inherited D210 only: b006252f15ce18853fce65090ec53e06985191f6; [run36319008376/job108619087993](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36319008376/job/108619087993), attempt1. Model479/479 PASS; Android unit/Kotlin compile PASS; debug build PASS; artifact upload quota FAIL; overall workflow FAILURE. D211 independently inspected that head/log; D213 does not rerun or claim these results compile the new, still-unimplemented custody design.

OPEN ADAPTER: actual attachment/lifecycle/view-removal mediation; voice/UI writer revision/lane mediation; custody product use; pair/scope issuance; HI compose product integration; delegate migration/six-slot install; C.enter/INIT/NEW; clean baseline/C FREE/app-wide once.
OPEN EXECUTED EVIDENCE: actual SDK synchronous callback/request association, Android/audio/device runtime, bounded two-worker evidence and new custody test groups.
Product unchanged: Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; app-wide once/no-reuse NOT ENFORCED; SDK idle and SAME_CONTEXT/atomicity UNPROVEN.

D213 changes only this audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Docs-only [skip ci]; final documentation SHA and verified remote main are reported after publication.

**Exactly one NEXT EXACT TASK: DORMANT ORIGINAL-ROOT LAUNCH CUSTODY / ACCEPTED-FINAL-PRODUCER IMPLEMENTATION + DETERMINISTIC TESTS ONLY.**

Implement only the dormant owner/structural support and new test under §§2–12. Do not issue OriginalPair/AcceptedLaunchScope, integrate compose or modify any existing product/closed-core bodies; no product SDK driver, install/arm, C.enter/INIT/NEW, lifecycle/voice wiring, clean baseline, C FREE/root settlement, Fuel/B/readiness changes or SDK/provider/device execution. Selected, not started. STOP.
