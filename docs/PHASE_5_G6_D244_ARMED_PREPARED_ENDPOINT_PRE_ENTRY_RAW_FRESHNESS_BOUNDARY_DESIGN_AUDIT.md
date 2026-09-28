# D244 — Armed/PREPARED endpoint pre-entry raw freshness boundary design audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: design/evidence audit only. Source0, test0, Gradle0, CI0 (no execution or rerun), vendor execution0.

## 1. Decision

**Verdict B for direct HI pre-entry boundary implementation. Direct blocker YES; smaller prerequisite YES.** The current public/internal C query surface cannot authenticate the exact current PREPARED Attempt plus sealed Identity as one read-only operation under C's lock. Select only:

**DORMANT EXACT-PREPARED OWNERSHIP ATTEMPT/IDENTITY MATCH CORE + DETERMINISTIC TESTS ONLY.**

D242 snapshot and D239/D240 onward handoff remain CLOSED bounded. This is a newly identified dependency of the future parked boundary, not a new defect in those accepted slices. R1–R5 remain CLOSED bounded. No HI PRE_ENTRY, proxy recovery, entry or product implementation is authorized by this audit.

Start remote main matched `6d7b0ae987cee6796f84ff0b4999cf826ee02f3f`. Inputs: current handoff, D243 independent audit, D241 raw freshness/proxy cleanup design, D240 onward audit; targeted HI, C, H, O, OriginalAPort, E, SDK SlotPort/Slots.cleanup; all14 HI test bodies. Limited adjacent Binding reservation and C test fixture/turnover/query cases were inspected to resolve exactness and testability. No historical reread, SDK lookup or test run.

Source line references refer to this immutable input: HI=LegacyGuidanceHostIngress.kt, C=LegacyGuidanceOwnership.kt, H=LegacyHostGeneration.kt, O=ActiveGuidanceSnapshot.kt, M=MainActivity.kt, E=LegacyGuidanceDelegateEpoch.kt.

## 2. Current phase gap and C exactness

| Existing HI phase | Source condition | Parked reuse decision |
| --- | --- | --- |
| INSTALL | HI190 rejects installComplete or armed; fresh235–243 requires producerCurrent | NO: already installed/armed and accepted scope closed |
| ARM | HI191 requires installed but rejects armed; producerCurrent required | NO: already armed, no scope; no rearm |
| FIRST | HI192–198 requires installed/armed, Start.IN_PROGRESS and exact consumed C | NO: parked has UNCLAIMED/PREPARED; FIRST belongs after entry |
| DELIVERY / TERMINAL | HI195–198 require their claim and exact consumed C | NO: callback delivery/end phases, not preparation eligibility |

HI163 has no PRE_ENTRY. The surviving endpoint/pair are not the retired accepted producer. M1389–1392 closes scope; onward retirement remains ONWARD_NOT_OWNER.

### Why Diagnostic.PREPARED is insufficient

C232's private prepared(attempt) checks phase PREPARED, current === attempt and attempt.belongsTo(this). C118 seal, C145 enter and C129 cleanupSucceeded use exact token checks under the private lock. C156 matchesConsumedAttempt authenticates only CONSUMED. C226 inspect returns phase and diagnostic flags, **not current Attempt or sealed Identity**.

Binding fixes ownership/attempt/identity/epoch at reservation (FirstStartAssociation.Binding6–19); reservation seals the exact C tuple once. This proves original issuance, not perpetual current ownership. HI cannot call private prepared/same or inspect C.current. Reading Attempt's internal mutable disarmed/sealedIdentity fields outside C's lock is not an owner-verified exact-current API; do not duplicate those internals in HI.

A supported isolated-core schedule demonstrates the diagnostic ambiguity:
1. C owns sealed attempt A and its binding/endpoint reference is retained.
2. Exact A is disarmed and its independently completed no-entry cleanup is reported with cleanupSucceeded(A); C becomes FREE.
3. C prepares/seals B, even using a new Identity wrapper with the same marker tuple.
4. inspect again reports PREPARED, current preparationDisarmed=false and clean diagnostics. These now describe B. The retained Binding(A,identityA) is not C's current preparation.

C tests case26 and case34 already express cleanup→fresh preparation with stale tokens inert; they do not execute a future HI checker. Retained stale/inert endpoint references are possible: neither core cleanup nor immutable Binding erases arbitrary external references, and HI dropExact is conditional/best-effort. A properly detached/revoked old endpoint is also rejected by other HI gates. **This schedule is not a claim that every future HI guard passes, that an old live endpoint can legitimately survive all cleanup, or that today's dormant product reaches FREE.** It proves global diagnostics alone cannot authenticate an arbitrary retained binding. D239 does not issue cleanupSucceeded and production C remains UNKNOWN_BASELINE.

Under the supported turnover protocol A.disarmed remains true, so a caller could try to infer ownership from additional internal-state invariants. That is not the chosen contract: it would export/duplicate mutable C matching logic without a single C-owned locked read, and still makes sealed-tuple comparison a HI responsibility. The minimal safe composition point is a read-only owner predicate using C's existing private exactness helpers. No current-attempt resolver, reconstruction, re-seal or probe-by-enter.

## 3. Frozen smaller C prerequisite

Proposed exact shape, to implement in the NEXT slice only:

```kotlin
internal fun matchesPreparedAttempt(
    attempt: Attempt,
    identity: Identity,
): Boolean
```

Use `synchronized(lock)`, the existing private C monitor, not a new lock or the instance monitor. The single locked read must require:
- phase == PREPARED;
- current === attempt and attempt.belongsTo(this), via existing prepared(attempt);
- !attempt.disarmed;
- sealedIdentity nonnull;
- existing matches(attempt, identity) and same(sealedIdentity, identity), mirroring enter's identity eligibility without its transition.

**Identity semantics:** use existing C.same: Mode numeric/enum equality and reference identity for all eight role-specific markers (root, claim, lineage, guidance, trip, host, view, delegateEpoch). Do not require Identity wrapper ===; C's existing API permits a fresh wrapper containing the same exact markers. Equal-looking new markers deliberately compare equal by Marker.equals and must still fail. No equals/hash/string/serialization authority.

No mutation, sealing, disarm, cleanup report, counter/state/cache, new token, reservation, callback, SDK access, enter or vendor call. Boolean is a current C-local observation, not a lease or permission to call vendor. It returns false for UNKNOWN_BASELINE/FREE/CONSUMED, unsealed/disarmed/retired/foreign/wrong-identity attempts. cleanupFailed can only be set for a disarmed preparation through supported C methods; the disarmed guard already denies it. PREPARED host/lineage loss disarms the attempt; consumed historical matchesConsumedAttempt semantics stay unchanged.

Candidate scope: LegacyGuidanceOwnership.kt and LegacyGuidanceOwnershipTest.kt only, followed by ordinary provenance docs. Existing46 C test bodies should be preserved; re-count at implementation input rather than treating a requested number as authority. No HI/O/E/MainActivity integration bundled.

Required deterministic core coverage: exact sealed PREPARED success; unsealed denial; disarmed/host-loss/lineage-loss/failed-cleanup denial; FREE/UNKNOWN/CONSUMED denial; foreign realm and attempt; retired A after fresh B becomes PREPARED while global diagnostics look healthy; each wrong marker dimension and mode; equal-looking marker impostor; distinct Identity wrapper with same exact markers allowed; repeated reads and rejected queries leave diagnostics unchanged and later exact enter still succeeds once. Ordered read/disarm and read/enter schedules must demonstrate read is not reservation. No Android/SDK needed; the existing C fake fixture supplies all objects.

## 4. Future parked HI eligibility contract (design only, blocked on section3)

PRE_ENTRY is a useful semantic name, not a frozen public API. Prefer a separate private checker initially to avoid adding a preparation capability to delivery Checkpoint.

| Requirement | Frozen meaning |
| --- | --- |
| Capsule | Capture one private c = capsule.get() once into invocation locals. Require capsule.get() === c and !weakIngress.detached around every external seam and before continuation. Never revive a detached capsule. |
| Original lane / lock | Require original lane. Refuse Thread.holdsLock(c.owner) before any H entry. No C/E/HI private lock held around OriginalAPort, parent, H/O or later SDK operations. C and E inspect/match calls release their own locks before the next core/seam. |
| Published pair | Reuse c.port.matchesLocal(c.host,c.owner,c.view,c.trip,this,evidence.rawCaptureKey) with the already-published exact endpoint. OriginalPair remains mandatory; no null endpoint publication phase. |
| Exact C | New matchesPreparedAttempt(binding.attempt,binding.identity) true. No diagnostic-only substitute. No consumed match, enter or state change. |
| Exact E | Same binding.epoch: installComplete=true, armed=true, revoked=false, cleanupFailed=false, lossMask=0, start=UNCLAIMED, presentation=NOT_STARTED. No epoch mutation or claimFirstStart. |
| H | Exact effectAtDelivery(early.generation, original claim/root/c.host/c.owner) == CURRENT before/after seams. No successor host/claim adoption. |
| H→O | Exact checkBoundTrip with same original H tuple, exact owner identity, and O.isCurrentPendingLaunch(n,c.trip); only Applied(true) admitted. n comes from the original H claim, never a guessed scalar. |
| L/V | early.holder.matchesCurrent(early.lineage) and early.viewIdentity.matchesCurrent(early.viewToken,early.generation,early.lineage), freshly checked. No lifecycle resurrection. |
| Parent | Field/core check → parentMatches(c.view) → field/core recheck, or stronger bounded equivalent. False/throw denies; no durable parent receipt. |
| Scope | acceptedProducerSlot / launchProducerCurrent dependency0. No recreated AcceptedLaunchScope. |
| Raw tuple | c.guidance/view/trip stay the original capsule objects. A.naviView and pair weak values are comparisons only. No sharedGuidance, AcceptedGuidanceAccess.read, current resolver, replacement or retarget. |

M4841–4847 matchesLocal depends on fixed original A/O, fixed exact pair/key, weak original W/trip, current naviView identity and exact endpoint publication. It does **not** depend on accepted scope. M4849–4857 launchProducerCurrent and M4863–4872 publishExact do depend on scope; do not reuse them for parked eligibility. The pair's root/claim/mode are immutable from issuance; reuse the existing evidence/binding, never reconstruct it from public diagnostic values.

E70/73 initializes UNCLAIMED/NOT_STARTED. claimFirstStart196–201 requires consumed C; commitStartHistory218–229 sets ACTIVE only after association/observed start. Thus pre-entry presentation must be **exactly NOT_STARTED**, not merely not ENDED. This is a stricter, source-consistent eligibility predicate.

The existing basic/full pattern is reusable as a pattern, not an unchanged callable phase. Any new checker must ensure its last port/local seam is followed by core/capsule checks: HI's current basic ends with matchesLocal, so blindly copying ordering into a new general raw operation must not let a reentrant seam bypass the post-check. Keep production matchesLocal field-only. Do not introduce unbounded recursive freshness/parent loops.

## 5. D242 metadata inside H→O and lock/reentry limits

Preferred future attachment:
1. Outside inherited O/C/E/HI locks, validate capsule/lane and exact parked basic facts.
2. Call original H.checkBoundTrip. Its deterministic predicate checks exact === c.owner and captures c.owner.exactPendingRequestedRouteOptions(n,c.trip) into an invocation-local variable, returning nonnull status. The snapshot already checks PENDING/exact n/trip under O's monitor; no extra generation resolver is needed.
3. Accept the local copy only with Applied(true). Discard it on refused/false/exception.
4. Re-run exact H effect/pending, C/E/L/V/local/capsule checks after that metadata operation and every later parent/SDK seam before advancing the same invocation.

H78–82 invokes mutate179–194 with retireOnReturn=false and retireOnFalse=false under H.monitor. The supplied deterministic O read therefore nests H→O and no port/SDK callback. H's monitor excludes concurrent H changes during the predicate; O supplies its own synchronized moment. Do not acquire H while inheriting O. No extra O→H path.

**Exception qualification:** H.mutate catches Throwable and clears currentClaim even for checkBoundTrip. Ordinary false is nonmutating; a thrown predicate is fail-closed claim retirement, not a universal read-only H theorem. Keep the predicate fixed and tiny (owner comparison + existing O copy + local assignment), not caller-supplied arbitrary code. Never suppress a Refused result because a local copy happened to exist.

H/O locks are released on return. O can change independently afterward; the snapshot grants no combined cross-core lease. H/O verify → separate O snapshot → H/O verify is also possible but adds a separable generation/ownership seam with no benefit over the deterministic predicate. Either design still needs final same-invocation validation. No options cache on HI, no SDK decode under H/O. D241 canonical conversion remains a later, separately reviewed entry step outside locks using the copied metadata.

## 6. Design family comparison

These are alternatives/composition parts, not five authorized implementations.

| Family | Raw export / lifetime | Staleness risk | Scope dependency | C exactness | New authority risk |
| --- | --- | --- | --- | --- | --- |
| 1 Add PRE_ENTRY to Phase/basic/full | Raw stays private if only privately used; existing Checkpoint can carry phase | Boolean/Checkpoint result expires immediately; never cache | Must explicitly exclude producerCurrent | Requires section3; exclude PRE_ENTRY from consumed rule | Adding ordinal phase to shared Checkpoint broadens preparation surface unless tightly restricted |
| 2 Separate private preEntryFresh helper | Private c and Boolean only, consumed immediately by HI | Same-invocation predicate only; not caller receipt | None | Requires section3 | Smallest HI checking shape; no durable capability |
| 3 Lexical pre-entry borrow/context | Private local context acceptable; generic callback receiving G/W/trip can retain them despite same-stack execution | Must bracket every callback/raw seam and close in finally | None | Requires section3 | A trusted callback interface alone cannot enforce no raw retention; reject generic raw borrower/export |
| 4 Endpoint-owned fixed operation boundary | HI retains c; only named trusted effects may borrow fixed args synchronously | Can keep checks adjacent to future steps, but no async/process-wide guarantee | None | Requires section3 | Preferred eventual composition family; do not add vendor/recovery operations in this slice |
| 5 Exact PREPARED C primitive | Only Attempt/Identity markers and Boolean, C-local locked read | Result not a lease; later C check/enter remains required | None | Direct exact current + realm + sealed tuple + undisarmed | No new authority/state; selected smaller NEXT |

| Family | H/O bracketing | Parent bracketing | Options snapshot | Later proxy recovery | Testability |
| --- | --- | --- | --- | --- | --- |
| 1 Phase reuse | Must add PENDING branch and exact H tuple | full can bracket parent | Needs deterministic H predicate extension | Requires explicit raw seam brackets | Existing fake port, but regress all old Checkpoint phases |
| 2 Private helper | Exact H effect/checkBoundTrip before/after seam | Explicit basic→parent→basic pattern | Copy locally under H→O | Private checker before/after each recovery getter and final pass | Existing fake fixture plus minimal field/hooks |
| 3 Lexical context | Fixed context only, no arbitrary code under H | Borrower must not bypass checkpoints | Metadata may leave; raw should not | Context can retain exact cleanup locals before detach | Fake callback can adversarially retain/reenter; trust alone is not enforcement |
| 4 HI-owned fixed operation | HI controls exact chronology, releases locks before port work | HI controls seam brackets | Invocation-local copy | Named trusted adapter with original G, no generic getter | SDK-free HI fake can test chronology; real adapter testability later |
| 5 C prerequisite | No H/O inside C lock | None | None | None | Existing isolated C fixture, no SDK |

Decision: implement only family5 next. For the eventual HI slice, prefer family2 inside family4's future fixed synchronous orchestration, with a private lexical context only where needed. Do not expose preEntryFresh() as a reusable success receipt or put PRE_ENTRY on callback-facing Checkpoint merely for convenience. No public raw getter/tuple, durable FreshToken/PreEntryLease/ArmedToken. D244 freezes semantics and lifetime, not an executable entry API.

A successful boundary may make copied options, reconciled immutable mode and exact binding markers available only to its next same-stack internal step. G/W/trip remain in HI or an already-trusted named synchronous adapter call. Kotlin internal/crossinline does not itself prevent a receiver retaining passed raw objects, so generic raw callback/borrow is not selected.

## 7. Denial, downstream recovery and cleanup ownership

Eligibility failure means vendor0 and enter0 for that attempt. HI.detach260–273 atomically marks WeakIngress detached, revokes/loses E, invokes C's exact-attempt disarm/loss method, clears capsule and conditionally drops the exact A publication/pair. It needs no installed proxy reference. C's exact mutators cannot disarm a successor from an old binding. A duplicate that discovers an already-consumed live winner must refuse without claiming ownership of its cleanup; PRE_ENTRY refusal alone is not authorization to detach that winner.

Denial is not six-slot reclamation. HI does not own the installed proxy, and detach does not sweep slots. SDK SlotPort8–9 requires exact original guidance plus exact installed proxy; read31–40 distinguishes physical === proxy and clearOwn56–65 rechecks identity. New Proxy(same WeakIngress/key) is a different object and makes old physical slots FOREIGN.

Future recovery attaches **inside** the endpoint-owned same-invocation operation after original raw eligibility and before capsule can be deliberately dropped:
- borrow c.guidance internally;
- bracket each of six physical property reads with same-capsule/exact parked freshness;
- authenticate an already-existing proxy against the exact binding/key and relevant physical identities;
- retain only invocation-local original G/proxy/SlotPort for subsequent own-only cleanup;
- after the final recovery read, perform complete exact raw/core checks again before continuation.

No reinstallation/rearm, no reconstruction from a new proxy, and no implementation here. Partial/foreign/throwing reads deny eligibility; conditional own-only cleanup can preserve foreign slots and leave explicit unresolved debt. Recovery authentication and all-writer/physical race handling remain a separate later design.

If an unexpected pre-entry callback already detached, cleared the capsule and dropped publication/pair, a newly arriving attempt cannot recover original G from the endpoint. A preexisting local reference may assist its already-owned cleanup but cannot restore eligibility. Otherwise deny with unresolved physical debt; no current-guidance fallback, invented clean receipt or FREE.

Old custody stays retired/ONWARD_NOT_OWNER. A future HI/new exact attempt owns its available endpoint denial, exact PREPARED C denial, conditional exact H/O pending cleanup and physical own-slot cleanup if authentic locals exist; unavailable/failed cleanup stays unresolved. H.fail must never select a successor. H.fail retires a matched claim even if its predicate returns false, so prior exact pending proof and reviewed same-stack cleanup chronology are required; after possible FIRST/BOUND this is not a rollback. Inherited O monitor means refusal/deferred or unresolved exact debt, not reverse-locking. Complete cleanup implementation and settlement are not frozen here.

No START claim or epoch/C mutation occurs on successful freshness checking. This leaves future C.enter→vendor→synchronous FIRST chronology structurally possible, while entry/vendor/FIRST design and execution remain outside D244.

## 8. Future deterministic testability matrix (not executed)

Current LegacyGuidanceHostIngressTest has14 bodies, all read as inherited support only: compose/one publication, consume/publish refusal, post-publication loss, parent/producer loss and throw, pre-entry callback denial, FIRST/all named callback families, off-lane/wrong-G/cleared weak target, O counter loss, reentrant detach, reentrant end, inherited-O refusal, voice post-query freshness, terminal counter loss. None executes a parked PRE_ENTRY boundary.

Fake fixture supports install then arm without calling armAndEnter, producer=false, local/published identities, parent/onParent, H/O/L/V objects, E/C diagnostics and no real SDK. FakePort lacks a separate OriginalPair identity field: future wrong-pair tests need a fixture-only exact-pair/local-match fact or hook; publication replacement alone must not be called pair coverage. No new production injection seam is justified now.

| Future case | Deterministic arrangement / required result |
| --- | --- |
| Healthy parked | compose/install/arm, producer=false, no enter; same-stack eligibility and exact metadata, unchanged C/E/O, no producer checks |
| Wrong pair/publication | Fixture-only local pair mismatch and separate foreign published endpoint; deny, preserve successor publication |
| Parent loss | parent=false; deny before continuation |
| H loss | markInactive/invalidate or replace claim; exact H denied, no successor cleanup |
| O pending-trip loss | fail/supersede or exact different trip; null/false, no retarget |
| Lineage loss | retire/reinitialize original holder lineage; deny |
| View-token loss | detach/replace original token; deny even if raw view matches |
| Detached endpoint | detach first; no capsule revival or raw fallback |
| E revoked | epoch.revoke; deny |
| E cleanupFailed | Revoke plus failed cleanup outcome; deny; multiple failed guards, not isolated cleanupFailed proof |
| START not UNCLAIMED | Legal enter/claimFirstStart or later start path; deny pre-entry. Also fails PREPARED; do not invent an impossible legal PREPARED/IN_PROGRESS schedule |
| C disarmed | Exact C.disarm while E remains parked; deny without consumption |
| C foreign/current replacement | C core sequence A cleanup→B PREPARED; old query false, B query true. HI retained-stale endpoint should deny; do not pretend detached old E isolates the C guard |
| Snapshot missing | Mutate exact O through a deterministic seam before copy; copy null and continuation0. Stable exact pending cannot naturally return null independently of O predicate |
| Reentrant parent loss | onParent detaches, changes H/O/L/V/publication or disarms C while returning an otherwise true parent value; post-seam checks deny |
| Inherited O / parent throw | synchronized(original O) refuses before H/parent; parent exception denies with no consume |
| Copy survives later loss | saved data may persist, next check fails; never treat metadata as authorization |

No tests written, no executions claimed. The C prerequisite test plan is section3 and is the only implementation NEXT.

## 9. Product state, limits and closeout

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. D242/D243 and D239/D240 remain intact. All source/test/Gradle files unchanged.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. New C.enter/INIT/NEW/FIRST/FREE/root settlement0.

Inherited D242 CI remains exactly `d4f4cc079167b6e7e2c83e98493168a4e2f9456a`, run36393601976/job108834722735 attempt1 as D243 independently verified: model479/479 and Android unit/Kotlin/debug PASS; artifact quota FAIL, overall FAILURE. D244 does not rerun or newly relabel that evidence.

This design provides only same-invocation bracketed checks, never a process-wide lease or atomic H/O/L/V/C/E/physical transaction. Independent loss after a check still needs revalidation in a separately reviewed entry boundary; C's later one-shot entry is not implemented here. Canonical SDK conversion, proxy recovery, physical lifecycle cleanup, clean production baseline, actual vendor behavior and product activation remain open.

D244 creates this audit and minimally prefixes only ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, docs-only [skip ci]. Remote main is checked before publication and reverified afterward. Exactly one NEXT selected, not started. STOP.
