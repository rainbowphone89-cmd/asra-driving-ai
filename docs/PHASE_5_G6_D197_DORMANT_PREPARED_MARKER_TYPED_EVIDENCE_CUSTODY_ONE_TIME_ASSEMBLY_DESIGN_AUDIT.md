# D197 — Dormant prepared marker / typed evidence custody and one-time assembly design audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict, evidence and scope

**Verdict A. Concrete smaller prepared-evidence prerequisite blocker: NO.** Select one dormant Kotlin/JVM core, `LegacyGuidancePreparedEvidence`, with one matching deterministic fake test file. The contract below preserves preparation provenance, binds the later H claim once, arbitrates one assembly executor, and reports exact post-seal cleanup ownership. It needs no changes to C/E/F/H/L/V/O/coordinator. It does not implement or re-design HostIngress, a proxy, production raw capture, Android lane enforcement or clean issuance.

First remote-main gate matched `47211e450ce4ccb33368b304cb77aef44012ee3a`. Direct commit/parent reads establish `ba965281494b47e52df42e9b103cb43268695c29 → e5386259c0a9323aa7de34d50a8a2208b5d8f41c → ed74bc1fe365267ba258948501ea28d391993327 → 47211e450ce4ccb33368b304cb77aef44012ee3a`. D196 changed exactly its audit and the three authoritative prefixes, no source/tests. Fresh recursive tree is untruncated, no AGENTS.md. Mandatory documents/source were retrieved, followed by targeted D166 chronology, D155 payload, D156 host and current adapter/coordinator reads. Fresh inventory: 39 main Kotlin files, 32 test-source files. No test/build/CI rerun or SDK execution.

Source aliases: C=LegacyGuidanceOwnership; E=LegacyGuidanceDelegateEpoch; F=LegacyGuidanceFirstStartAssociation; H=LegacyHostGeneration; Holder/L=LegacySdkLineageHolder/Lineage; V/T=LegacyViewAttachmentIdentity/Token; Pco=AppWideFactoryAdmission; S=LegacyTerminalSettlementAdapter; O=ActiveGuidanceObservationState in ActiveGuidanceSnapshot; M=MainActivity. All source findings refer to input main. Product remains raw/unmediated.

Evidence boundaries: C payload-free markers and consumed identity predicate are unchanged. F.Binding remains accepted; F.Original Any alone is not a defect. H, Holder and V separately decide their currentness. The new core proves custody and local one-shot arbitration, not physical raw pairing or a global atomic snapshot. The trusted original-A capture/source described below is an accepted private placement contract, modeled with fakes in the next slice; it is not an adversarial-module authentication service. No arbitrary public raw tuple constructor is selected.

## 2. Source facts that close the previously open chronology

| Fact | Exact evidence / consequence |
|---|---|
| Prepare precedes launch claim | D166 §3 explicitly selects root admission → initial registration → watchRoot → root/host context → guidance prepare → guarded beginLaunch → factory escape. Table places PREPARED before M3150, beginLaunch at M3153. Do not reverse this to avoid a stage. |
| H claim becomes available later | H.ProcessOwner.beginLaunch invokes deterministic O.beginLaunch and then allocates/stores LaunchClaim. Claim exposes internal immutable hostGeneration/root and scalar launchGeneration. The scalar is used only inside exact H/O checks, never reconstructed as authority. |
| Early marker verification is accessible | C.Attempt.belongsTo(C), mode, internal immutable root/lineage/host/view and Marker.belongsTo(C,role) are accessible in the same module. No C API addition is required. Do not read/write mutable sealedIdentity/disarmed/cleanupFailed outside C. |
| C currentness differs from marker shape | C.prepare owns its exact current Attempt; C.seal validates PREPARED/current/not-disarmed/unsealed. matchesConsumedAttempt is intentionally false before enter and cannot be the preparation check. inspect is diagnostic, not exact current-token proof. |
| Reserve is irreversible | F.Binding.reserve calls E.reserveBySealing, which calls C.seal before allocating E and Binding. No unseal. Allocation can fail after seal; success cannot be presumed atomic with allocation. |
| H/O trip check exists | H.checkBoundTrip validates exact H/claim/root/host/O and runs only deterministic O.isCurrentPendingLaunch(number, exactTrip); no bind/fail probe or SDK getter. False does not mutate O or retire claim; a throwing mutation can retire claim. |
| Root has no current-root query | Pco has no exact read-only root-live/step-belongs-to-root predicate. LegacyRoot itself is SDK-free process/epoch/kind identity. inspect/roots count and finishRoot are not probes. Accepted S-owned current producer provenance supplies the needed root eligibility, as detailed in §7. |
| Current M is different | M3133 captures raw view; M3153 calls O directly; factory3171; bind3192; route3197; final main3201/pending3202; sharedGuidance3217; setters3227–3232; NEW3255/INIT3261. No prepared handle, H claim or L/V pairing exists there today. |

C tests37–46 establish exact marker/consumed checks, not typed pairing. E tests1–2 establish exact one-shot reservation. F's fixture creates marker binding independently of later host/root/raw tuple; its18 tests do not establish custody. H42 tests cover exact claim/root/owner, supersession and weak host lifetime. Existing tests are read evidence only, not tests of this absent core.

## 3. Selected file, factory and immutable early evidence

Future source: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidancePreparedEvidence.kt`.

Future test: `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidancePreparedEvidenceTest.kt`.

Select `internal class LegacyGuidancePreparedEvidence private constructor(...)`. Nested types stay in this file. No separate owner-key/registry/helper prerequisite.

| Factory alternative | Decision |
|---|---|
| A: arbitrary caller C.prepare then adopt Attempt/markers | Can be correct in one trusted segment, but exposes a second adoption surface and allows delayed wrapping/duplicate wrappers. Reject as the production API. |
| B: factory owns marker creation and C.prepare | **Selected.** One call creates markers/Attempt/handle without external seams; refused prepare yields no handle/key. It owns only creation choreography, not C lifecycle or root admission. |
| C: existing helper returns both | No current S/F/H helper owns C.prepare plus typed L/V custody. Extending one would broaden an unrelated core. |

Exact future factory signature in logical Kotlin types:

`prepare(ownership: C, mode: C.Mode, early: EarlyEvidence): PrepareResult`

`EarlyEvidence` is an immutable SDK-free value with internal construction and val fields: exact `root: LegacyRoot`, `process: H.ProcessOwner`, `generation: H`, `holder: Holder`, `lineage: Holder.Lineage`, `viewIdentity: V`, `viewToken: V.Token`. It has no host/O/raw view, functions, root context or Pco/S reference. It is a proposed typed tuple until accepted; it does not prove the root was admitted or H active. A successful handle retains this exact object. Scalar launch generation, command payload, initial WorkStep and current-root lookup are unnecessary additional fields.

Before C.prepare the factory checks ordinary root kind, L.belongsTo(holder), T.belongsTo(V), T.matches(H,L), fresh Holder.matchesCurrent(L) and V.matchesCurrent(T,H,L), all outside any new lock. A private trusted caller has already proved original H CURRENT with no claim, physical pair, live registered initial root producer, proposed mode and lane; the factory cannot independently validate H/ProcessOwner without ephemeral original host/O. This precondition is explicit, tested in FakeA placement and rechecked at claim/final use. It is not inferred from a structurally valid tuple.

Then, in the same trusted serialized preparation segment, factory mints exactly ROOT/SDK_LINEAGE/HOST_GENERATION/VIEW_ATTACHMENT markers from C, calls C.prepare once, and verifies the returned Attempt's realm, mode and all four immutable references/roles. On success it allocates one payload-free `RawCaptureKey` and one handle. No caller-supplied marker or Attempt is accepted by this factory; no adopt/fromAttempt/copy/rebind API. Select package-internal pure `matchesAttempt(ownership, attempt, mode, rootMarker, lineageMarker, hostMarker, viewMarker): Boolean` to implement and test these exact checks; it cannot construct/adopt a handle.

Handle immutable fields: ownership, Attempt, prepared mode, four early markers, EarlyEvidence and RawCaptureKey. One nullable, write-once ClaimBinding is added at §5. Immutable marker↔typed relations are therefore fixed by the creation path, not discovered by examining a payload-free marker. `matchesAttempt` checks shape, not typed provenance or C currentness; those cannot be inferred from that predicate.

If C.prepare refuses, result `PrepareResult.Refused`; no RawCaptureKey, AssemblyClaim, handle, beginLaunch or factory escape. If it succeeds, result `PrepareResult.Prepared(handle)`. No external code runs between C.prepare success and handle publication. An allocation failure is not a normal recoverable refusal: stop launch, never continue from bare Attempt. The factory, which has the accepted Attempt local, must best-effort disarm that exact Attempt outside its lock before propagating a post-prepare construction failure; it never reports cleanup completion. Where the handle has already returned, the original preparation owner has the exact Attempt and performs independently required cleanup. A catastrophic failure before a reference can be returned may leave C blocked; no normal OOM recovery, automatic FREE or guaranteed cleanup receipt is claimed. This is also true of pre-existing C/E allocation boundaries.

## 4. Raw capture identity and ownership

Select nested `RawCaptureKey` with private construction and **no fields**, reference identity only. No back-reference to handle, host or raw capture; no equals override, serialization or externally exposed issuance API. An internal companion issuer, if required for Kotlin constructor visibility, is called only by the prepared factory; construction of an impostor never matches the stored key. Issued by the factory only after accepted C.prepare. It is not independently a capability to create a raw snapshot.

Compare alternatives: strong raw fields in handle violate retention; WeakReference<raw> makes provenance depend on collection while still needing private pair checks; a key→view registry creates global lifetime/retarget risk. Select one opaque key plus original-A private one-shot raw capture, using the already accepted H/claim boundary for original A/O authentication. A second owner token adds no needed authority.

Before the factory segment the original-A owner captures exact raw W and T together from its private D193 pair, with H/L current, actual raw field W and applicable parent-membership evidence. Keep W/T in stack locals. Immediately after factory success, in the **same serialized no-external-seam segment**, original A privately installs a launch-local capture of `(key, W, T, exact H/root, original O)` from those locals. Private creation only at this site; no method accepting arbitrary public `(key, view, token)`. Failed raw-slot allocation/publication fails closed and retires the handle; no async escape. If a second launch slot would replace an existing capture, old capture/handle must be retired first through exact original ownership, never overwritten silently.

The raw capture is not a field of the core. Original A/launch integration strongly owns and clears it. Before async escape it binds the exact ClaimBinding produced after guarded beginLaunch. It subsequently refers to the D155 accepted one-assignment root trip slot; the prepared handle never stores that trip. A's typed inner/private final source is created only from this same capture and accepted route completion. No SDK callback/proxy owns the prepared handle or raw capture as a global authority. Async trip/route/final-main continuations carry the exact handle plus the already accepted detachable root context, not a currentPreparation/currentActivity/currentTrip lookup.

Clear exact capture on launch failure/supersession, H/claim loss, V retirement/replacement, lineage loss, raw-pair loss, stale owning completion, Activity destruction or assembly failure. Stale cleanup must compare key/slot identity and must not clear a successor. A losing duplicate of an assembly already in progress must only return Refused; it must not retire/clear the winner's capture. This resolves the instruction's duplicate-terminal requirement as “no new attempt,” not denial-of-service against the elected owner.

Successful assembly consumes/removes the one-shot raw-capture slot at §8. Only the same call stack retains raw locals for the later endpoint capsule. No reusable raw snapshot is returned by the prepared core. D155's separately tracked root trip slot may remain for its existing accounting lifetime; a second strong payload reference is not a second assembly authority.

## 5. Claim binding and exact state/API model

Claim is **not available at C.prepare**. After preparation/raw capture, original owner calls H.beginLaunch with prepared root/H/process and original A/O; copied O inputs only, outside this core. On Applied(claim), call `bindClaim(claim): ClaimBindResult` before any factory/Thread escape. Core checks claim.hostGeneration === early.generation and claim.root === early.root, mints a candidate LAUNCH_CLAIM marker outside the lock, then under its local lock accepts only state PREPARED. It commits `ClaimBinding(claim, marker)` once and enters READY; unused losing marker candidates are payload-free and never bound. ClaimBinding is immutable/private construction, no setter. H.effectAtDelivery(CURRENT) before/after binding remains the trusted owner's responsibility, later independently rechecked by assembly; immutable member checks cannot authenticate currentness or actual begin success by themselves.

`ClaimBindResult.Bound(binding)` / `Refused`. Duplicate same and duplicate different claim both **Refused with no mutation**. A mismatching attempted bind while still PREPARED also returns Refused; trusted owner must retire/fail this launch, no factory escape. No automatic replacement. Claim retirement never reopens READY/PREPARED. No mutable C.Attempt internals are touched.

Selected local enum: **PREPARED, READY, CLAIMED, RUNNING, TERMINAL, TRANSFERRED**. Additional bounded fields: nullable ClaimBinding, nullable exact AssemblyClaim, Boolean retired, and diagnostic terminal outcome NONE / PRE_SEAL / SEALED_CLEANUP / RESERVE_UNKNOWN. No history, retry counter or raw result is stored. Only one private `lock` arbitrates these fields. Select read-only `inspect(): Diagnostic(phase, retired, claimBound, terminalOutcome)`; it exposes no executable authority. An owner retirement before execution uses PRE_SEAL; TRANSFERRED has NONE. During RUNNING retirement sets only retired until the executor classifies its result.

| Operation | Exact transition / result |
|---|---|
| claimAssembly() | READY → CLAIMED(exact new opaque AssemblyClaim), `ClaimResult.Claimed(claim)`; every other state Refused. Allocate token/result before committing state. |
| AssemblyClaim | Private constructor, only independent per-handle SDK-free identity/back-reference; exact stored-token comparison. No raw fields, function, mutable lease or serial reconstruction. |
| assemblyStillCurrent(claim) | Local snapshot: exact token, CLAIMED or RUNNING, !retired. No core/port calls. Not a lease. |
| assemble(claim, source) | Exact CLAIMED → RUNNING under lock before source invocation. The only executor then owns reserve and result handling. Duplicate use of the **same** AssemblyClaim is refused without invoking source. This second admission is necessary; a claim alone does not prevent two callers reusing it. |
| retire() | For PREPARED/READY/CLAIMED: terminalize, retired=true. For RUNNING: retired=true but executor retains cleanup ownership. Returns RETIRED once; repeated/terminal/TRANSFERRED returns ALREADY_TERMINAL. Never waits or invokes external code. |
| Normal failed validation | RUNNING → TERMINAL, no retry even if original facts later look current. |
| Success | RUNNING && exact claim && !retired → TRANSFERRED in one local commit. Return immutable AssembledEvidence. |
| Loss after TRANSFERRED | Core is already terminal for assembly. retire returns ALREADY_TERMINAL; downstream exact assembly/output owner handles loss, fresh checks and cleanup. No core back-reference resets/updates output. |

Retirement triggers are the exact owning launch/lifecycle/view/lineage/claim/failure transitions, not arbitrary stale callers. No large reason enum is necessary. `retire()` performs **no C disarm/E revoke/raw clear**; trusted owner must perform those separate actions before external product effects. During RUNNING only the executor may discharge or hand off the eventual reserve result. A retire caller must not assume it knows whether E exists or mark C cleanup succeeded while a reserve is outstanding.

## 6. Narrow invocation-local assembly source and input boundary

Freeze the following nested **internal** interfaces/types for the dormant implementation. They are trusted adapter seams, not public proxy ingress, generic execution blocks or new durable raw holders. The handle/claims/output never store source or candidate. Fake implementations must use real C/E/F/H/L/V/O and private exact raw slots.

`AssemblySource` has three synchronous methods, all outside the core lock:

- `capture(expected: PreparationView, claim: ClaimBinding, assemblyClaim: AssemblyClaim): FinalCandidate?`
- `matches(candidate: FinalCandidate): Boolean`
- `consumeCapture(candidate: FinalCandidate): Boolean`

`PreparationView` is immutable SDK-free, containing the handle's ownership/Attempt/mode/early markers/EarlyEvidence/key and bound ClaimBinding. It exposes no mutation or raw resolver. It is a view of the same preparation, not a current selector.

`FinalCandidate` is an internal immutable invocation-local record with exactly: `preparation: PreparationView`, `mode: C.Mode`, `originalHost: Any`, `originalOwner: O`, `rawView: Any`, `trip: Any`, `guidance: Any`. ClaimBinding/claim/key are carried in preparation, not duplicated mutable values. Constructor is not public API; only the trusted private original-A AssemblySource or isolated fakes construct it. **Possession/construction is not proof:** core exact matching, H/O/L/V checks and source.matches all remain mandatory. The core cannot use a candidate constructed by a proxy/public caller. Neither core nor output retains it after assemble returns. “SDK-free core” allows these ephemeral Any/O inputs, like F.Original; no raw fields belong to the durable handle/output. PreparationView has internal construction for typed fake counterexamples; the core compares every exact component, not data-class equals or merely the wrapper identity.

capture must originate from original A's private launch slot for expected.key, not a caller's tuple. It first checks the owning handle's assemblyStillCurrent(exact AssemblyClaim), then checks expected root/H/L/V/claim/mode and active exact S producer against the captured context before raw SDK access; refuses inherited O monitor/off-lane before H queries; obtains same launch trip from the one-assignment root slot and verifies H.checkBoundTrip. It reads current mode once for equality and resolves nonnull guidance once for this assembly (sharedGuidance is an external seam), then rechecks local handle/H/L/V/raw/producers before returning candidate. Raw W comes from original capture; T remains prepared T. It must not call guidance.trip to select a trip, re-resolve a different guidance on a later check, or perform setters/endpoint construction. Each internal external getter/parent probe is fenced before/after; a single final Boolean cannot excuse continuing reads after reentrant loss.

matches is a read-only original-source check: exact source's still-live key/raw slot and ClaimBinding; same W/T/private pair/current raw field/required parent evidence; same root trip slot === candidate.trip; same already-selected guidance === candidate.guidance; unchanged late mode; exact accepted producer and owner lane. It never refreshes the candidate to current values, performs H bind/fail or calls a replacement sharedGuidance. If underlying fields changed, false. This Boolean reports one bounded external fact; it cannot override core typed checks or authorize transfer independently.

consumeCapture is a **deterministic, no-external-seam** original-owner operation on the serialized lane: if exact original slot/key/candidate still matches, remove/mark consumed that exact slot once and return true. It does not publish an endpoint, mutate H/C/O, clear a successor, call SDK/view/UI, or return raw payload. A false/throw makes assembly fail; never reinstall the capture to retry. Same stack already holds W/trip/guidance locals. After successful consume, no later matches call may falsely require the removed slot; downstream uses transfer locals and current A private view pair.

The invocation-local source may hold its selected candidate only for the enclosing final-route call so that its caller can use the same raw locals after a Transferred result; it must clear that temporary reference in the enclosing finally. It is not stored in A's durable prepared slot, handle, output or an SDK callback. This is how late guidance/trip markers stay tied to the same selected raw tuple without a persistent marker map.

Why this is not a separate prerequisite: private raw pairing is already the D179/D193 placement precondition. This design concretizes its per-launch opaque key and three invocation-local operations; it creates no reusable raw-capability service. A malicious in-module source can lie, just as an E slot reporter or F freshness callback can. Such a source is outside the accepted trusted integration boundary. Tests must establish each actual private FakeA comparison; replacing matches with `true` is not pairing evidence.

## 7. Exact final validation and root/trip provenance

All final assembly happens inside the exact admitted ORDINARY_GUIDANCE_EFFECT action on the serialized app lane, after a valid route result, before M3227 setters. Obtain AssemblyClaim **before** source capture, guidance resolution, raw/parent reads or any other reentrant final validation. Port construction may capture only known references; it cannot do validation eagerly before the claim.

`assemble` first elects the sole RUNNING executor, builds PreparationView, rechecks the local exact RUNNING/not-retired state, and invokes capture. The source checks that same local claim before any raw access as well; retirement after a snapshot cannot grant a lease. After return, refuse unless assemblyStillCurrent and candidate exactly matches C/Attempt/mode/four markers/EarlyEvidence fields/key/ClaimBinding. An offered coherent tuple2, another same-root claim or reminted equal-looking marker fails here, before Binding.reserve. Do not substitute candidate objects into stored evidence. Required raw host/O/view/trip/guidance are nonnull.

Each validation pass is ordered as follows, with a local still-current test before and after every completed cross-core/source call, and early abort on failure:

1. Reject Thread.holdsLock(candidate.originalOwner) before any H query. Trusted source already enforces lane and its own capture-entry guard.
2. prepared process.effectAtDelivery(prepared H, bound claim, prepared root, candidate host, candidate O) == CURRENT.
3. prepared Holder.matchesCurrent(prepared L).
4. prepared V.matchesCurrent(prepared T, prepared H, prepared L).
5. prepared process.checkBoundTrip(...same exact tuple...) with fixed deterministic lambda `exactOwner === candidate.originalOwner && (exactOwner as O).isCurrentPendingLaunch(number, candidate.trip)` returns Applied(true). No external source code or SDK getter inside H→O.
6. source.matches(candidate) == true. This checks raw pairing, root producer, one-assignment trip and final guidance/mode, not just marker shape.
7. Repeat H CURRENT, Holder current, V current and H.checkBoundTrip after that external source seam. Recheck local claim. No unguarded external step follows before the next local gate.

Early immutable provenance and these fresh checks are both required. H does not validate Pco root liveness. Root eligibility is the **existing accepted producer custody**, not a new query: root admitted and initial step registered/watchRoot before prepare; one same adapter transfers each child; final ORDINARY_GUIDANCE_EFFECT is actually claimed by S.asyncStep and remains registered through queued action/handler completion. `finishRoot(exactRoot)` refuses while that producer is live. Only the original root context can construct source, and source.matches checks its exact root, exact current producer/action and unreleased slot. A captured old source after terminal settlement returns false. No Pco.inspect count, scalar generation, no-op finishRoot, newly claimed unrelated WorkStep or new root substitutes. No new ledger/probe API is necessary under this already accepted S placement precondition. A deliberately mismatched watchRoot registration/direct coordinator bypass remains outside that contract.

Trip has two independent proofs: accepted first factory success stored it in this original root's synchronized one-assignment D155 slot; exact H claim and O.pendingLaunch now match that same reference. O match alone is insufficient. Guidance is the single nonnull object resolved by the winning final source, paired only with its newly minted GUIDANCE marker. This slice cannot prove a vendor callback's immutable request identity; it preserves the exact selected raw reference for the later endpoint contract. Mode must equal prepared mode; later installation must still recheck it before ENTER as D166 requires.

## 8. Reserve, retirement, transfer and cleanup protocol

Only the elected assemble executor performs this sequence; no reserve function/lambda is injectable:

1. Run §7 capture and full validation pass. Failure consumes this preparation, returns `AssemblyResult.FailedPreSeal`; owner clears capture/disarms/cleans exact launch. No E, endpoint or setter is created by this path.
2. Check local exact RUNNING/not-retired. Mint only TRIP, GUIDANCE, DELEGATE_EPOCH markers from stored C. Reuse the single bound LAUNCH_CLAIM marker. Construct C.Identity internally using original four early markers and mode. Verify marker realm/roles and matchesAttempt without reading mutable Attempt internals.
3. **Immediately before reserve**, check exact RUNNING/not-retired again. This gate is a snapshot, not an atomic coupling to C. No source callback between it and lexical F.Binding.reserve. Call reserve exactly once, outside the new lock; never C.seal separately and never accept caller-supplied E.
4. If null, terminalize and return FailedPreSeal (meaning this executor obtained no Binding). No retry. In the selected sole-owner contract null means no new E was created here; it does not erase an illicit earlier seal or prove C FREE. Owner retains exact preparation cleanup responsibility.
5. If Binding returned, executor **immediately owns that exact Binding for cleanup until successful transfer**. Check local gate before another external call. If retired, fail sealed immediately. Otherwise repeat the full §7 validation pass against the same candidate, now with E still uninstalled/unarmed. Loss during this pass fails sealed. This is required, not optional optimization.
6. Allocate immutable AssembledEvidence and its result wrapper while executor still owns cleanup; no publication yet. Call source.consumeCapture(candidate) once. Local currentness checked before and after this call. Failure/throw or retirement means sealed cleanup, no retry. The call consumes only raw capture, never grants endpoint publication.
7. Under private lock compare exact RUNNING AssemblyClaim and !retired; atomically set TRANSFERRED and relinquish executor cleanup responsibility to the output recipient. Return preallocated `AssemblyResult.Transferred(evidence)`. No external code or cross-core call under this commit lock. The successful commit is the provenance-transfer linearization point, not endpoint installation or a durable delivery lease.

`AssemblyResult` exact alternatives: `Refused` (no executor/cleanup ownership acquired), `FailedPreSeal` (executor finished with no returned Binding), `SealedNeedsCleanup(binding)` (exact sealed Binding, already revoked/disarmed below), `Transferred(AssembledEvidence)`. A foreign/reused claim returns Refused without retiring a legitimate RUNNING winner. A valid executor's any ordinary validation failure is terminal, no recovery or retry.

**Sealed failure path:** terminalize local state preserving retired, then outside lock invoke exact binding.epoch.revoke() and ownership.disarm(attempt); return SealedNeedsCleanup(binding) to the original assembly owner. Both are denial operations, not completion receipts. No raw source retained in result. Owner performs exact no-entry cleanup of launch/raw capture/producers and any applicable E evidence before considering C cleanupSucceeded elsewhere. Here no setters have run, but absence must still be correctly reported; never fabricate successful six-slot cleanup. No automatically issued C FREE, root settlement, TerminalTail, B/readiness/permit or Fuel authority.

Exception ownership: ordinary capture/matches/consume failures fail closed; when a Binding is already local, a finally-style path revokes/disarms even if output allocation or subsequent code throws. If an unrecoverable Throwable must propagate, original caller still owns exact preparation cleanup; never fall through to publication. **Reserve allocation caveat:** C may have sealed before E/Binding allocation throws, leaving no returned Binding. Do not call this a safe “pre-seal refusal.” Set diagnostic RESERVE_UNKNOWN, disarm exact Attempt where possible and propagate; no fabricated E, cleanup success or retry. There is no general OOM recovery guarantee. This caveat requires no change to F/E because no E escaped to SDK/caller, no slot or enter occurred, and C remains fail-closed.

| Interleaving | Required result |
|---|---|
| retire before claimAssembly | Refused; capture owner cleanup only. |
| claim before retire, before assemble | assemble Refused/terminal, no source/reserve. |
| retire during capture/validation, observed at fence | No next check/reserve; FailedPreSeal. |
| retire after last pre-reserve snapshot but before/during C.seal | A seal can occur. It cannot be prevented without a forbidden cross-core lock; **no successful transfer**. Executor reports SealedNeedsCleanup if Binding exists, otherwise reserve refusal/unknown qualification. |
| reserve success → retire → transfer commit | Local commit refuses; E revoked, exact C disarmed, SealedNeedsCleanup, zero publication/setters. |
| consume succeeds → retire → commit | Raw slot remains consumed; sealed cleanup, no restoration. |
| transfer commit → retire | Transfer legitimately won. retire ALREADY_TERMINAL; recipient must freshly validate H/L/V/raw/owner before endpoint publication and revoke/clean on loss. Output alone authorizes no effect. |
| duplicate completion or same AssemblyClaim used twice | At most one CLAIMED→RUNNING winner; loser source reads/reserve/cleanup/publication all zero. |

All product retirement sources publish prepared retire/denial **before** externally changing the corresponding attachment or calling SDK/view code on the agreed lane. Concurrent local retire is supported for tests; arbitrary off-lane physical H/L/V/raw mutation without the trusted retirement protocol is not made atomic by snapshots. An external effect already entered cannot be undone. No spinning, waiting for callbacks, queue, retry or timestamp expiration is added.

## 9. Output and downstream ownership boundary

Select private-construction nested `AssembledEvidence` with immutable val fields: exact F.Binding, EarlyEvidence (root/process/H/Holder/L/V/T), ClaimBinding (claim/claim marker), prepared mode and RawCaptureKey. Binding already contains exact C/Attempt/Identity/E. No duplicated raw fields, Activity/O, view/trip/guidance, source, callback, lambda, root context or mutable back-reference to prepared handle. Reference identity of this once-returned output is its transfer provenance; no separate public minting factory.

AssembledEvidence is sufficient for future internal F.Original construction **only together with** the same trusted final-route raw locals and later endpoint capsule/freshness contract. Late GUIDANCE/TRIP markers are tied to that one candidate by the same assembly stack, not by a persistent map or marker payload. Recipient cannot later reconstruct the raw tuple from SDK current state. Do not expose output as a reusable endpoint factory; it is passed once to original owner in the same stack. F itself still acquires first-start claim; no preclaim is added.

After TRANSFERRED, downstream exact assembly owner owns cleanup and physical publication. Before any endpoint publication it rechecks the original current private W/T pair/raw field/parent, H/claim/root-producer/L/V, mode and same raw trip/guidance locals. It may no longer query the consumed capture as a reusable slot. Allocate/create future endpoint/proxy locally and publish once only after those checks; this audit does not design those APIs. If allocation/publication fails or owner loss occurs: no slot setter, no partial published endpoint, revoke exact E/disarm C, drop/clear raw locals and exact owner slot, perform required no-entry cleanup. No assembly retry or output-to-new-A retarget. If a later slice cannot maintain that trusted stack/one-publication discipline, it must repair its own boundary rather than weaken this output's authority limit.

Core retain graph: handle → C/Attempt/markers + EarlyEvidence + ClaimBinding + key + bounded local claim/state. EarlyEvidence → H (existing weak host/O references), Holder/L, V/T, SDK-free LegacyRoot. Claim → H/root and independent owner marker, no raw owner. V may transitively hold one other current/pending interval as already qualified in D195; no raw graph thereby becomes reachable. AssemblyClaim may retain the SDK-free handle. Output → Binding/E/C and the same typed identities/key, no handle mutation. No new strong path to A/O/W/trip/guidance. Temporarily source/candidate on the assembly stack do retain raw objects until the call unwinds; this is not durable handle retention or SDK leak freedom. Constant-size per handle/output, no app-held list/registry/history.

## 10. Lock proof and counterexample closure

One new private lock; only exact reference comparisons, token/result allocation and local transitions under it. C.marker/prepare/seal/disarm, E.reserve/revoke, H, Holder, V, O and all source calls happen outside it. ClaimBinding marker minted outside; local commit only stores it. Existing H→deterministic O predicate edge remains. No O→H; Thread.holdsLock(original O) refuses before H. No new callbacks under C/E/H/L/V locks, no source object stored in them. Source raw-slot synchronization is local and released before cross-core calls; consumeCapture is a local no-external operation. Caller must not enter assemble holding O or another core's private monitor.

D196 tuple1→tuple2: handle stores tuple1 and original markers; source candidate2 fails exact EarlyEvidence/root/H/Holder/L/V/T/key/claim matching before reserve even if tuple2 current. A source supplying tuple1 identities but raw A2/O2 fails H; wrong W/T fails private source comparisons. Deliberately false private reports remain outside contract, explicitly not solved by marker equality.

W1/T1→W1/T2 with unchanged H/L: immutable T1 remains required; candidate T2 rejected, and V.matchesCurrent(T1,H,L) rejects retired interval. Raw equality cannot rescue it. Different W/same T fails original capture/current pair, as does wrong key or wrong A. Old handle after newer launch cannot discover/adopt new claim/root/T/L; retired handle refuses before validation, otherwise H/O/V/raw fences fail terminally. Reentrant loss during any source seam publishes retire and cancels the next action; duplicate route callers cannot both reach source or reserve even if they share an AssemblyClaim.

## 11. Complete future deterministic case groups

These are **69 case groups, not a predicted @Test count**, plus explicit subcases. The next implementation must map each group to actual stimulus/assertions or justified structural inspection. Use real dormant C/E/F/H/L/V/O and Pco/S producer fakes. FakeA must have private raw capture/current pair/trip slot and actual comparisons, not universal-true validators. No Android/Kakao, endpoint/proxy implementation, SDK execution, GC timing or product clean realm.

| Group | Required observable evidence |
|---|---|
| P1 | Exact private preparation segment, C.prepare success, one handle and key, early tuple/markers fixed. |
| P2 | UNKNOWN/occupied C prepare refuses: no handle/key/claim/begin/factory. |
| P3 | matchesAttempt rejects foreign C/Attempt; no adoption API can wrap it. |
| P4 | Wrong/equal-looking ROOT marker rejected by pure shape check; tuple root substitution separately rejected. |
| P5 | Wrong HOST marker/ProcessOwner/H checks; final wrong host denied by H. |
| P6 | Wrong LINEAGE marker/holder/L; no current-L substitution. |
| P7 | Wrong VIEW marker/V/T, foreign V or mismatching H/L. |
| P8 | Mode mismatch at shape/final validation; no reserve. |
| P9 | Exact same accepted tuple passes shape and final identity checks. |
| P10 | Durable fields/claims/output have no raw A/O/view/function graph. |
| P11 | Key privately paired to original W/T only after prepare; exact source passes. |
| P12 | Wrong key/A/source raw owner refuses, no reserve. |
| P13 | Same W/new T refuses. |
| P14 | Different W/same T refuses actual private comparisons. |
| P15 | Cleared capture refuses; old source cannot repopulate. |
| P16 | No global registry/current-A/latest preparation lookup. |
| P17 | prepare precedes real H.beginLaunch; bind exact claim/H/root before escape. |
| P18 | Foreign H claim refused without replacing claim. |
| P19 | Wrong root claim refused. |
| P20 | Second different claim refused. |
| P21 | Duplicate identical claim also Refused, original ClaimBinding unchanged. |
| P22 | Retired claim never rebound; fresh H check rejects even if bind shape once passed. |
| P23 | READY claimAssembly gives one opaque token. |
| P24 | Concurrent claimAssembly: one Claimed, one Refused, fully accounted. |
| P25 | Retirement-before-claim refuses with zero source/reserve. |
| P26 | Claim is not lease: retire after claim prevents execution/commit. |
| P27 | Reentrant retire during pre-seal source check stops remaining checks and reserve. |
| P28 | Actual claim/retire race plus deterministic both-order companions. |
| P29 | Two route completions; exactly one executor. Also race two assemble calls sharing **same** claim: one source/reserve only. |
| P30 | Two independently current domains, tuple1 handle plus tuple2 candidate refuses before reserve. |
| P31 | Same H/L with new V interval rejects old preparation. |
| P32 | New valid L cannot replace prepared L. |
| P33 | New valid H/process cannot replace prepared H/process. |
| P34 | Another live root cannot replace prepared root. |
| P35 | Another current claim cannot replace bound claim. |
| P36 | Final mode differs; no late remode. |
| P37 | Reminted equal-looking early markers never rescue substitution. |
| P38 | Real H CURRENT required; paused/released/wrong host/O/claim denied. |
| P39 | Holder unavailable/new lineage denies. |
| P40 | V retired/foreign/new token denies. |
| P41 | Key/captured W/T/current pair/raw field/parent comparisons independently fail; no blanket true fake. |
| P42 | Exact root trip slot **and** H.checkBoundTrip/O.pending trip required. Wrong slot despite O match rejected. |
| P43 | Guidance selected once, nonnull, stable in candidate/source; no later shared replacement. |
| P44 | Wrong trip/guidance/source mismatch before reserve, counters zero. |
| P45 | Loss injected at each capture/check seam stops subsequent reads/effects; post-source core checks real. |
| P46 | Only claim marker at bind and trip/guidance/epoch at elected assembly; no early remint. |
| P47 | Late marker realm/role checked; source cannot supply E/Identity. |
| P48 | Result Identity reuses original early references/mode exactly. |
| P49 | Real Binding.reserve success once; two executors cannot call it twice. Local control-flow review supplements observable one Binding/E. |
| P50 | C disarmed/sealed externally in negative fixture → reserve null, terminal/no setters/no retry. No false FREE claim. |
| P51 | No separate C.seal in new implementation; structural call inventory. |
| P52 | Output exact Binding and its unique E, uninstalled/unarmed/unconsumed. |
| P53 | Post-seal source recheck injects retire before commit; SealedNeedsCleanup, no transfer/publication. Also consume→retire companion. |
| P54 | Exact Binding returned for cleanup, E revoked/C disarmed; old cleanup cannot affect successor. |
| P55 | No rollback/unseal/remint/retry after either failure shape. |
| P56 | Successful consume and final commit transfer exactly once. |
| P57 | Duplicate same claim/transfer attempt refuses; winner capture not cleared by loser. |
| P58 | Raw capture removed once on success, cleared on failure; successor slot preserved. |
| P59 | Output raw-free, including indirect function/source fields. |
| P60 | Output exact Binding/root/process/H/claim/Holder/L/V/T/mode/key. |
| P61 | Output alone cannot install/arm/enter/forward; fake publication requires new downstream checks. |
| P62 | One arbitration lock; race paths do not wait for external completion under it. |
| P63 | Reenter retire/diagnostics from source checks without deadlock; inspect monitors to establish cross-core calls outside new lock. |
| P64 | Actual reentrant owner loss in capture/matches; concurrent retire around deterministic consume and commit; no next effect. Do not invent an SDK/reentrant effect inside production consume. |
| P65 | Concurrent completion results/counters account every worker, success at most one. |
| P66 | Constant-size, no registry/history/queue/reset. |
| P67 | No Android/Kakao import or durable raw Activity/view/O/trip/guidance field. Ephemeral Candidate/source explicitly excluded from durable state. |
| P68 | Externally retained old handles/claims/output cannot mutate successor; exact key cleanup only. |
| P69 | Latches/barriers; attempted/completed counters; per-worker results; propagated Throwable; timeouts fail; bounded joins; no worker alive; no sleep. |

Additional mandatory brackets within these groups: prepare success followed by modeled ordinary capture-publication failure (no escape); inherited O monitor refusal before H; source throw before/after seal; consumed raw slot followed by failed commit; transfer-wins then downstream loss refuses fake publication; producer settled/wrong S context refuses; no fake current-root Boolean masquerading as ledger query. Allocation-failure policy is source/exception-boundary evidence, not a promise to reliably trigger/recover genuine JVM OOM. Post-reserve loss uses the real reserve and the defined second validation pass, not a fake Binding supplier. A race after the final pre-reserve snapshot may legally seal and must then cleanup; P27 must not incorrectly demand zero seal for every concurrent ordering.

## 12. Current counts, inherited CI and product state

Fresh @Test scan: V28, Support34, Holder27, Settlement27, helper18, O24, H42, C46, E36 (C/E82). Android730, relevant685, unrelated Fuel45 (9+36). D197 tests added0/tests run0/builds0/CI reruns0. New prepared core/test absent; no claim that existing CI compiles this design.

Inherited final V implementation `ba965281494b47e52df42e9b103cb43268695c29`; run36292727528/job108545773416: model479/479 PASS,0 FAIL; Android full unit/debug PASS; artifact upload FAIL storage quota; overall workflow FAILURE. D195 verified that run; D197 does not rerun or claim a fresh log inspection.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Prepared class/product caller0/0; HostIngress/proxy0/0; C/E/F app callers0/0/0. L CLOSED dormant through D192; V CLOSED dormant through D195, product caller0. M/A exact prepared H/L/V tuple0. Raw callbacks17, Activity setters6, INIT1/NEW1/direct SDK starts0; factory expressions3 legacy+1 dormant B=4. Ownership UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN. G6-ACTIVE OPEN, G6-EXEC OPEN, real-call authorization NO. planning_dispatch=false; Fuel OFF; version0.5.21/code50. Current M stale view/raw capture/raw forwarding/voice-null-true/sdkInitialized behaviors are not repaired.

## 13. Documentation closeout and exactly one next task

Change exactly this new audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. D167/D179/D182/D193–D196 and other historical evidence unchanged; MASTER/PHASE PLAN/ASRA_DECISIONS unchanged. This concretizes the existing private assembly requirement, not a new product architecture. Commit [skip ci], verify remote main, exact four-doc scope and content, then STOP.

**NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT PREPARED MARKER / TYPED EVIDENCE CUSTODY AND ONE-TIME ASSEMBLY CORE IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Implement only the selected LegacyGuidancePreparedEvidence source and matching test under this frozen contract, with required provenance/closeout docs for that later task. Preserve C/E/F/H/L/V/O/Pco/S unchanged. No HostIngress/proxy/Kakao interfaces, MainActivity/KNApplication/raw-capture product wiring, clean issuer/FREE/reinit, SDK/provider/device/APK, B/readiness/permit/Fuel/planning/waypoint, AWS/secrets/quota or version/model/product changes. That successor is selected, not started by D197.
