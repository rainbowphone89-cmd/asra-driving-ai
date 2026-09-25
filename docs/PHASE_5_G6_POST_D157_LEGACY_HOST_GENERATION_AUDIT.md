# D-158 — Post-D157 legacy host-generation / lifecycle guard audit

Date: 2026-09-25. GPT-6 Astra / Medium. **AUDIT / DOCUMENTATION ONLY.**

## 1. Verdict and evidence boundary

**Verdict B — a concrete D157 residual guard defect remains: failed non-permanent lifecycle clearing can be followed by bare reactivation of the same generation.**

The smallest next task is **GPT-6 Sol / Medium — one narrow LegacyHostGeneration failed-inactive-clear reactivation repair only**, with focused deterministic regression evidence. No release API redesign, delegate handling, SDK-lineage implementation, production integration or other fix is bundled into that successor.

Direct remote-main guard matched `889b8612b853e51cff2152ec2c7ec7a90caec335` before any modifications. Source anchors below use that revision. D157 exact implementation/test head is `1c4235a9b54c728615ed4e225172bdf077929214`. Mandatory reads were performed in the requested order, followed by fresh source inventory and existing CI metadata/log inspection. No test/build/CI was run; no source/test, SDK/provider, device, readiness/permit, S, Fuel, AWS/secrets/quota or product/version change was made.

Independent GitHub compare from D156 `68f28dcb238747d296b4c2ce84ae15c2b116f429` to guarded main shows exactly two added Kotlin files and four documentation paths. No existing state-machine source changed. Comparing exact D157 implementation head to guarded main shows only four docs paths.

Abbreviations: **H** = `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyHostGeneration.kt`; **T** = corresponding `src/test/.../LegacyHostGenerationTest.kt`; **O** = `action/ActiveGuidanceSnapshot.kt`; **M** = `MainActivity.kt`; **C** = `action/AppWideFactoryAdmission.kt`; **S** = `action/LegacyTerminalSettlementAdapter.kt`.

Existing aggregate passing tests are preserved evidence; they do not establish correctness of untested failure paths. Static schedules in this audit were traced from source, not executed.

## 2. First-priority counterexample: inactive clear throws, then resume

H119–145 takes the same monitor as mutation, but on the non-permanent path its exception result does not persist a failure condition that activation can inspect.

| Step | Exact source consequence |
|---|---|
| A is active with C1 | H115 permits ACTIVE; H168–170 previously published C1. |
| Call markInactive(A, throwingClear) | H55–56 selects permanent=false. |
| Before owner clear | H127 sets ATTACHED_INACTIVE; H128 retires C1; H129 sets completedClear=null. |
| Original owner remains present | H130 loads it; non-permanent path clears neither weak slot. |
| clear(owner) throws | H137 → H140–141 returns Refused(MUTATION_FAILED). No completed marker is created. |
| Call markActive(A, exactHost) without a successful intervening clear | H108–114 reject only wrong process, release, permanent invalidation, missing/wrong host or missing owner. All those checks pass. |
| Actual result | H115 writes ATTACHED_ACTIVE and returns Applied(Unit). |
| Observable effect | H191–209 with claim=null and exact host/owner returns CURRENT; H159–170 can admit a fresh begin mutation/claim. |
| C1 specifically | It is still retired. With completedClear=null, C1's effect returns CLAIM_RETIRED, not CURRENT. **This defect does not resurrect C1.** |

**Source permits resume: YES. Contract permits bare resume after unknown lifecycle cleanup: NO. Concrete defect: YES.**

D156 §4 permits activation only after the resume discontinuity completes. §5 says invalidation failure disables the host and leaves unproved cleanup uncertain. §10 case25 requires a lifecycle-mutation throw to leave the host disabled without a fabricated receipt. Claim retirement alone is insufficient: the implementation reopens host-level eligibility and new owner-mutation admission even though it has no evidence that the required lifecycle transition completed. No prior safe receipt survives H129, and markActive supplies no deterministic clear or recovery evidence.

This is a reachable ordinary API schedule using the intended original host/owner and the explicitly modeled throwing mutation. It is not a wrong-owner attack, race speculation, or a claim that the production observer currently throws on a particular device.

Initial attachment and failed clear both appear as INACTIVE/currentClaim=null/completedClear=null with live weak referents. Requiring a non-null completedClear for every activation would incorrectly reject first activation. A repair needs a distinct retained fact for failed lifecycle cleanup, or an equivalent irreversible failure transition; it cannot infer the difference from the current tuple.

**Existing T254–262 is narrower:** it calls invalidate(permanent=true), then checks INVALIDATED, no receipt, CLEANUP_UNKNOWN and refused bind. It never calls markInactive with a throwing clear, nor markActive afterward. D157's general statement that a throwing lifecycle clear “leaves ineligibility intact” must be read as immediate/permanent-path evidence only; persistent ineligibility of the non-permanent failure path was not established.

## 3. Lifecycle paths, receipts and recovery limits

| Path | Source proof / finding | Classification |
|---|---|---|
| Fresh attach → activate | H94–100 start inactive with null marker. Exact host and available owner permit H115. | Required normal path; preserve in repair. |
| Successful pause → resume | H127–139 retire claim and publish fresh marker only after clear returns. H115 activates; old claim sees different marker at H203–205 and stays HOST_STALE_CLEARED. | Sound normal path; T129–142. |
| Failed pause/stop → resume | The §2 trace reaches ACTIVE with unknown cleanup. | **Selected concrete defect.** |
| Missing owner during markInactive | H127–134 leaves inactive, claim/marker null and OWNER_UNAVAILABLE. H114 later prevents activation while weak referent is absent. No weak-reference retarget API exists. | Source-proof fail-closed path; exact non-permanent variant not tested by T243–251. |
| Repeated markInactive while inactive | No inactive early return. Every call invokes the original owner again and resets/replaces marker on normal completion. | Allowed lifecycle discontinuities; M239 and M255 separately clear on pause and stop. No aesthetic idempotence requirement. |
| Success then later clear failure | H129 removes previous receipt before the attempt; failure leaves none. | Conservative loss of stale evidence, not fabricated success. Reactivation still has the selected defect. |
| Successful destroy | INVALIDATED and currentClaim=null precede clear; host weak slot removed before clear, owner slot in finally. Marker records only completed clear. | Sound absorbing teardown. |
| Destroy clear throws | State stays INVALIDATED, no marker; markActive rejects and effect gives CLEANUP_UNKNOWN. | Sound; T254–262 covers permanent failure only. |
| Repeated destroy | H123–124 returns Applied(Unit) after prior success or CLEANUP_UNKNOWN after prior failure; no clear retry. | Sound idempotent outcome, no fabricated new clear. |
| Release | H213–221 sets released/INVALIDATED and clears both weak slots, claim and receipt; repeat release returns Applied(Unit). Foreign process is rejected first. | Sound whole-generation disposal; **not root-local context release** (§4). |

The private fresh marker is evidence that the trusted deterministic clear returned normally for the generation's original owner. It proves neither arbitrary callback semantics nor SDK cancellation. Claim-bearing effect paths require a non-null marker different from clearAtCreation (H198/H204), which establishes a completed clear after an honestly issued claim. Every successful repeated pause/stop produces a fresh object, so there is no numeric wraparound or marker reuse. A new claim after a clear captures that current marker and cannot treat the old clear as a later one.

A missing weak owner without such evidence yields unavailable/unknown rather than stale completion. A historical successful clear may still support an older retired claim without a live owner; that is deliberately different from fabricating evidence from absence alone. D157 does not expose a reviewed recovery protocol for the failed inactive path. The next repair must preserve that uncertainty and must not let another bare activate call erase it.

## 4. Shared generation release versus one root's context

D156 §4 gives all of A's roots the same host generation. §9 says to clear the **finished root context's slots/references** after safe finishRoot: its reference to the token, attachment access, owner/launch association, trip holders, observer/tail and bounded data. That text does not authorize destruction of the shared generation.

H90/H213–221 accept only a generation, not a root/context. They remove the generation's weak references and currentClaim for **every** root. Concrete source schedule:

1. A is active. G4 roots R1 and R2 both hold generation A and use claim-null diagnostics. Alternatively, a finishing G4 R1 shares A with current ordinary C2.
2. R1 finishes and an owner interprets T221/T283 as a per-root cleanup recipe: release(A).
3. R2's next diagnostic and C2's next effect return RELEASED at H196 although the host itself is still present. New begins also reject.
4. There is no recovery/rebinding path. Release did not clear the observation owner and did not finish either coordinator root.

**Can one root's release break another? YES, if that API is called as root completion cleanup. Is release compatible with shared roots as per-root cleanup? NO.**

T216–223 and T281–289 demonstrate global generation disposal on a single fixture. They do not create a real TerminalTail, call finishRoot, implement detachable root-context slots, or keep a second root alive. Their names/provenance must not be used as proof of D156 per-root terminal-release safety.

Audit disposition: retain only the **whole-generation disposal** interpretation of the existing method. Such disposal can intentionally affect all roots during host-level teardown; it need not be forbidden merely because roots exist, but their accounting remains outstanding. **A per-root TerminalTail/finishRoot path must only release its own references and must never call ProcessOwner.release(sharedGeneration).** Terminal observers stay capture-only.

The D157 terminal-release placement explanation was insufficient and is corrected by this audit. The core has no product caller and no root-context implementation, so the source does not establish an actual production R1→R2 teardown call. This is a concrete incompatibility of the proposed per-root interpretation and an unproved context-release requirement, not a second selected mutation-race repair. No rename, new context type or reference-counting architecture is implemented or bundled into the next task. Future placement must provide a two-root context-drop case with R2 remaining eligible. Generation disposal is not proof of root settlement or SDK idle.

## 5. Identity, reference graph and mutation ordering

| Question | Source finding / bounded decision |
|---|---|
| Process identity | H14 stores ProcessOwner; H108/121/148/194/214 compare reference identity before the corresponding operation. attach mints within its owner; inspect is diagnostic and not an authoritative call. No import/serialize/rebind API. |
| Host identity | H94 is WeakReference; active paths compare get() !== originalHost. No string/UUID/number or current-host lookup. |
| Owner identity | H95 is weak; active mutations/effects compare exact original object. H96 is a separate empty marker; claim stores that marker, not owner graph. |
| Claim identity | H177–179 require exact host generation, owner marker, root and currentClaim reference before owner mutation. Claim creation uses an internal companion; it is not a hostile-module security boundary. A fabricated/equal scalar is not a live current claim. |
| Ledger scope | The root is exact identity, but this host core does not verify the coordinator's private membership/process fields. Trusted placement must supply the exact admitted root; no new ledger authority is inferred. |
| Strong graph | Generation strongly retains process, monitor, owner marker, enum state, currentClaim, completedClear marker and Boolean released. The only original host/owner links are weak. ProcessOwner has no registry. Claim→generation is a cycle with weak exits to host/owner, not a strong host path. |
| Root graph | C19–20 LegacyRoot contains process/epoch markers and kind. C49–51/63 mint empty identity objects, not a host or observer. Thus the claim's strong root link does not add a host graph in the accepted construction path. |
| Temporary callbacks | Mutation function and exact owner arguments are used synchronously and not stored. The core does not guarantee callers avoid retaining their own closures. |
| Supersession | H163 retires prior claim before begin mutation, consistent with O1682–1705 superseding observation state. Only positive result publishes H168–170. Intentional fail-closed ordering. |
| Begin throws | H164–165 leaves no current claim; host stays active. Old claims cannot mutate. A fresh deterministic begin can establish a new independent launch if it succeeds; no requirement in D156 freezes the whole host for every begin failure. No new concrete defect established in this narrow begin contract. Unknown prior work is not terminal/cleaned merely because a retry begins. |
| Begin returns <=0 | H167 denies new claim. O1685 counter failure invokes O2237–2264 failLiveCounters, which sets LOST and clears pending/bound/route data. No claim is minted from -1. Later begin admission still requires actual owner result; guard does not independently certify all observer health. |
| Bind false | H183 with retireOnFalse=true retires claim. O1711 invalidates authority before O1713 may reject; stale claims must never be probes. |
| Fail | H180 retires first; false/throw leave it retired. O1729 also invalidates before generation test. |
| Read-only predicate false | retireOnFalse=false leaves current claim; no automatic fail. O1720–1724 are read-only checks. |
| Predicate throws | H185–187 retires claim conservatively; no failed predicate is promoted to current/cleanup evidence. Evidence gap, not a demonstrated unsafe path. |

Remaining active-state eligibility after a failed begin is different from the selected lifecycle defect: D156 specifically requires failed begin to leave no usable claim, while lifecycle clear is the prerequisite for host reactivation. A new successful begin is new owner evidence. A bare markActive after failed lifecycle clear supplies no equivalent evidence.

## 6. G4 null-claim stale result, monitor and effect boundaries

### Null-claim stale semantics

YES: a same-process caller possessing generation A can pass null or foreign host/owner after a successful invalidation and receive HOST_STALE_CLEARED. H194 checks process and any provided claim tuple; H197–201 answer the inactive/invalidated branch **before** weak host/owner checks H207–208. T94 explicitly passes four null arguments after capturing A. For active claim-null access, H207–208 still require live exact host/owner before CURRENT.

This asymmetry is acceptable **only for a delivered G4 diagnostic no-op about the exact captured generation**. Destroy intentionally removed weak slots; requiring owner revival for a no-op would be wrong. The stale enum grants no owner mutation, no UI access, no route/guidance execution, no root identity validation or accounting completion. The adapter's exact root/step and callback-captured root context still establish which delivered diagnostic is being settled. Passing a different generation to misattribute a root is outside that placement contract; the guard does not prevent it.

Claim-bearing effect checks validate claim/generation/owner-marker/root before stale classification. In contrast, mutate first returns a host-level refusal from eligible; after destroy that refusal may be HOST_STALE_CLEARED even with foreign host/owner/claim arguments, because no mutation is entered. Do not treat every Refused(HOST_STALE_CLEARED) from bind/fail as a root-specific terminal receipt. Ordinary classification must use the known exact claim/context, validated ingress and remaining cleanup obligations. T5/T8 show no wrong-owner mutation, not identity validation of every refused stale tuple.

Decision: generation-level null-claim stale diagnostic is sufficient in the narrow G4 no-op scope; it is insufficient as a general cleanup/settlement capability. This is not a new permission surface.

### Monitor and trusted callback contract

H106,120,160,175,192,213 synchronize on the same H93 monitor. eligible and currentClaim tests remain under the caller's monitor until its deterministic mutation returns/throws. clearLifecycle changes state and clears currentClaim before clear(owner) under that same monitor. Thus the source excludes cross-thread check→invalidation→old mutation interleaving while the accepted synchronous owner mutation is running.

T62–80 serialize the **whole calls** with CountDownLatch before the other call begins. They establish callback-first and destroy-first outcomes, not lock contention or a thread already waiting for the held guard. The mutual-exclusion conclusion comes from the source monitor boundary; no adversarial concurrent schedule was run by D158. Tests contain no waits inside the guard mutation.

Short trusted mutation lambdas are acceptable for this dormant internal boundary. The Kotlin function type cannot enforce “no external effect”; source placement must ensure exact methods only. A new typed owner adapter is not shown to be an earlier necessary prerequisite. O1677/1710/1720/1728/1825/1837 enter synchronized observation methods; their state helpers and B retirement helpers do not invoke the new guard, SDK/UI or arbitrary callback. No inverse observation→host lock exists in current source. A caller must not wrap bridge methods that forward external events inside the host monitor.

JVM monitor reentrancy is not a defense against a bad callback that recursively calls the guard and changes lifecycle mid-mutation. Such callbacks are excluded by the deterministic-owner contract; the read owner methods do not perform them. Future changes to those methods need review.

The core executes no external effect. CURRENT is an enum snapshot, not a minted lease; storing it cannot preserve permission. Every actual effect turn must recheck. Guard unlock followed by an external SDK call is not atomic with arbitrary lifecycle threads; D156's later uninterrupted main-thread placement is still required and unimplemented. T272–278 checks lock release and later rejection, not a real SDK/lifecycle atomic section.

## 7. Independent map of all 30 existing tests

The table describes actual bodies, not a claim that every intended scenario is fully tested. Existing suite aggregate PASS is preserved; D158 did not execute these tests.

| # / T lines | Actual stimulus | Actual assertion | Source invariant and practical limit |
|---|---|---|---|
| 1 / 49–53 | Activate, begin fake counter launch, call bind. | Applied(true), owner binds=1; helper checks same owner and launch number. | Current tuple admits mutation. No actual observation state. |
| 2 / 55–60 | Permanent successful clear before bind. | Clear Applied; bind HOST_STALE_CLEARED; binds=0. | H150 rejects invalidated host. No pause-failure case. |
| 3 / 62–71 | Callback completes, signals latch, destroy then calls clear. | binds=1, clears=1, old effect stale. | Tests full-call ordering; destroy never waits on an already-held host monitor. |
| 4 / 73–81 | Destroy completes, signals latch, callback then binds. | binds=0, clears=1. | Opposite full-call order; no contention evidence. |
| 5 / 83–90 | Clear A, attach/activate B, bind A claim using B objects. | A host-level stale refusal, B.binds=0. | Prevents mutation; refusal happens before validating B identities. |
| 6 / 92–97 | Save closure, clear A, manually invoke closure with null claim/root/host/owner. | Status list empty before delivery, then one stale result. | Actual fake delivery no-op; no real G4 root, executor or adapter settlement. |
| 7 / 99–104 | Claim then clear; effect check and bind. | Stale result/refusal; binds=0. | No callback payload is supplied: well-formed/malformed ordinary classification is not tested here. |
| 8 / 106–113 | Clear, check old effect, call fail with different owner. | Stale refusal; B.fails=0. | No error payload, actual cleanup queue or exact claim validation at early refusal. |
| 9 / 115–120 | Queue lambda that increments guidance counter only on CURRENT; clear then invoke. | guidance=0. | Delivery-time check blocks counter; no route callback/SDK actually used. |
| 10 / 122–127 | Queue lambda that increments delegates/sdk counters only on CURRENT; clear then invoke. | Both counters=0. | No actual delegate or view interaction. |
| 11 / 129–135 | Active C1 → successful pause → activate. | INACTIVE then ACTIVE; C1 stale. | Normal clear/resume only. |
| 12 / 137–142 | Pause/resume, create new root and claim. | Claims differ; old stale, new CURRENT. | Fresh launch works after successful clear, not after unknown cleanup. |
| 13 / 144–151 | Successful destroy → activate → pause → activate. | Activation refused twice; INVALIDATED; clear count=1. | Idempotent permanent teardown. Repeated pause on a live inactive host is not tested. |
| 14 / 153–159 | Begin C1 then C2 on A, clear A. | Both effects stale; binds=0. | C1 was already superseded. No root finishes while another remains active. |
| 15 / 161–168 | Same process, two host/owner pairs; clear A. | A invalid, B active and B claim-null CURRENT. | Independent generation disposal; not same-host context release. |
| 16 / 170–182 | Reflect declared fields, clear host WeakReference deterministically. | Two weak fields; no fields typed FakeOwner/FakeHost; effect UNAVAILABLE. | Type-only reflection does not inspect Any-valued graphs. Full source graph audit supports the narrower no-strong-host conclusion; no GC/missing callback/ledger test. |
| 17 / 184–190 | Store one closure and never invoke it. | Queue size1, delivered=0, host still active. | No false delivery in fake. Does not assert adapter live/blocking state. |
| 18 / 192–198 | Fake submission throws without invoking action. | Exception caught; delivered=0. | Only throw-before-delivery; no separate Boolean rejection or ambiguous after-delivery throw test. |
| 19 / 200–206 | Fresh ProcessOwner calls markActive/effect on old generation. | WRONG_PROCESS / WRONG_IDENTITY. | Realm rejection for those entries; other entry guards established from source. No actual process restart. |
| 20 / 208–214 | Create two unequal Any markers; perform successful pause/resume. | Markers not same; old claim stale. | Markers never enter the guard; proves no SDK-lineage enforcement or reinit survival. |
| 21 / 216–223 | Append arbitrary Any to list; inspect current; call release(generation). | One captured value, CURRENT before release, RELEASED after. | No actual TerminalTail/finishRoot. Generation disposal is not per-root context detachment; §4. |
| 22 / 225–233 | Begin C1 then C2; try old bind/fail then bind C2. | Old calls CLAIM_RETIRED, owner counters unchanged; new bind succeeds. | Supersession success path. Does not cover begin throw or <=0 result. |
| 23 / 235–241 | Current claim's read-only predicate returns false. | Applied(false), fails=0, effect still CURRENT. | Correct non-retiring read-only mismatch. Predicate throw untested. |
| 24 / 243–252 | Clear owner WeakReference, check effect/bind, then permanent invalidate. | UNAVAILABLE/OWNER_UNAVAILABLE, no receipt, binds=0. | No markInactive→markActive test; source establishes missing-owner refusal. |
| 25 / 254–262 | Permanent invalidate's clear throws. | MUTATION_FAILED, INVALIDATED, no receipt, CLEANUP_UNKNOWN, refused bind. | **Does not cover non-permanent clear throw or later activation.** |
| 26 / 264–270 | Invoke action immediately; save same action; clear; invoke saved action. | CURRENT then HOST_STALE_CLEARED. | Plain synchronous function/list simulation; no Android main queue or return/entry barrier. |
| 27 / 272–279 | Check effect; inspect monitor via reflection; call clear; check effect again. | CURRENT, holdsLock=false, then stale. | Confirms monitor not held after inspection. Does not execute arbitrary callback under lock or test nested-loop SDK reentrancy. |
| 28 / 281–290 | Release active generation, then old effect/bind/new begin. | Released diagnostic, RELEASED results, binds=0. | Whole-generation inertness only; no second root or root-local slot graph. |
| 29 / 292–303 | Use A claim on B generation; wrong owner; different root; recheck correct tuple. | WRONG_IDENTITY / WRONG_OWNER / WRONG_ROOT; original still CURRENT. | Reference mismatch paths; not hostile internal factory/reflection or equal-data collision coverage. |
| 30 / 305–313 | Store fake SDK continuation after CURRENT; clear; invoke continuation. | sdkInternal=1, appReentry=0. | **Limit evidence:** independent escaped work survives. No vendor SDK or cancellation proof. |

Coverage-gap classification:

- markInactive clear throws → markActive: **concrete selected source defect**, no existing test.
- One root calls release(shared generation) while another needs host: **source-proven destructive scope; root-context evidence/placement mismatch**. Not accepted as per-root cleanup; §4.
- Repeated successful markInactive: **source proof supports truthful fresh clear markers; test gap**, no identified concrete defect.
- New begin partially mutates then throws: **source proof retires prior claim and publishes none; test gap**, no established additional host-disable requirement for begin.
- Null/foreign identities with claim-null stale call: **explicit source behavior and T6 null case; bounded generation-level G4 no-op interpretation sufficient**. Foreign-value variant not directly tested, and result cannot authorize root completion.

## 8. Preserved SDK/product limits and fresh evidence

Fresh scan read all **32 main Kotlin files**. LegacyHostGeneration appears only in its definition file; LegacyTerminalSettlementAdapter likewise only in its definition. MainActivity/KNApplication/adapter/coordinator/B host-guard refs are **0**; product host-guard and adapter callers are **0**. Forbidden Android/SDK/B references in the new production guard are **0**. BOnlySdkReadiness still has only a test controller/issuer; B gate production remains dormant. Production readiness/B permit issuers stay **0/0**.

Factories remain M725, M761, M3171 and BOnlyRealFactoryBridge121: **legacy3 + dormant B1 = total4**. Read build configuration preserves versionName **0.5.21** / versionCode **50**; MASTER/PHASE **v1.5** unchanged; planning_dispatch=false; Fuel OFF.

M3227–3232 still assigns six shared guidance delegates to this@MainActivity; M267–280 has no explicit guidance delegate detach. D155/D156 pinned static evidence of strong delegate fields and guideNewDestinations continuation capturing view/trip is preserved, not re-executed. A new guard cannot stop that already escaped SDK code. Safe product placement cannot simply assume the delegate/escaped-operation ownership interval is contained. Those remain later static contract/placement prerequisites, but the concrete guard defect is earlier and is the sole selected next task.

D157 has no SDK-lineage token. T20 does not change D155's same-process/same-SDK-initialization-lineage retained-trip precondition. Real reinit/recreation, delegate release and cancellation remain NOT PROVEN. Main-thread route/guidance remains future **ASRA policy**, not a newly asserted vendor requirement.

Fresh annotation scan over **25 test Kotlin files** gives **499 @Test**. D157 has **30**, preserved relevant **424**, current relevant **454**. Unrelated Fuel is specifically FuelInputEvidenceTest9 + FuelReachabilityTest36 = **45**; FuelStationEvidenceAdmissionTest24 remains part of the relevant contract inventory. Thus 499−45=454. Counts are source annotation inventory plus aggregate Android PASS, not per-case CI transcripts.

Existing exact D157 run **36136417338**, job **108075468011**, head **1c4235a9b54c728615ed4e225172bdf077929214** was read without rerun. Log reports Model **479 tests / 479 pass / 0 fail**; unit and debug Gradle steps succeeded; upload error states artifact storage quota reached. Workflow conclusion is **failure**.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

This retained CI fact does not upgrade D158's design verdict B. D143 process coordinator, D147 dispatch-throw targeting, D150 empty-gate publication, D153 capture-only tail/close-refusal cleanup and D155 bounded KNTrip lifetime are unchanged. Same-adapter lineage, exact registered root/step, staged null/false NON-AUTHORITATIVE returns and capture-only TerminalTail remain required.

## 9. Decision table

| Question | Decision |
|---|---|
| Concrete D157 defect? | **YES — failed inactive clear can reactivate. Verdict B.** |
| Process / host / owner exact? | **YES / YES / YES** for admitted mutation/current effect; host-level stale refusals have the limits in §6. |
| Strong Activity/view retention by guard graph? | **NO** in accepted construction. |
| State transitions sound in all required failure cases? | **NO**; §2. |
| INVALIDATED absorbing? | **YES**. |
| Normal pause clear receipt sound? | **YES**. |
| Pause clear throw then resume allowed by source? | **YES**. |
| Should bare resume be allowed by contract? | **NO**. |
| Therefore defect? | **YES**. |
| Repeated successful pause/stop clear sound? | **YES** as separate truthful owner discontinuities. |
| Resume restores old claim? | **NO**, including the defective resume path. |
| Destroy clear throw fail-closed? | **YES**. |
| Launch supersession sound? | **YES** in trusted begin contract. |
| Begin mutation throw safe? | **YES** for no usable claim; not proof that unknown work settled. |
| Bind/fail stale prevented before mutation? | **YES / YES**. |
| Read-only mismatch harmless? | **YES**, no automatic fail or claim retirement on false. |
| Callback/invalidation atomic? | **YES** for guarded deterministic mutation, by same-monitor source proof. |
| Trusted callback boundary acceptable? | **YES**, narrowly; not arbitrary external/reentrant code. |
| External effect under guard / durable Boolean authority? | **NO / NO** in core; snapshot/Applied values cannot replace future fresh checks. |
| G4 claim-null stale identity sufficient? | **YES** for exact-generation delivered no-op, **NO** as general root/owner cleanup authority. |
| Missing owner fabricates stale? | **NO** without earlier applicable completed clear. |
| Clearing receipt exact? | **YES** as completed trusted original-owner clear, not SDK/root authority. |
| Shared generation supports multiple roots? | **YES**; one ordinary current claim, any number of G4 references. |
| release compatible with shared roots? | **NO** as per-root cleanup; **YES** as explicit whole-generation teardown. |
| Can one root release break another? | **YES** if wired that way. |
| Existing release placement explanation sufficient? | **NO**; §4 rejects per-root generation release and requires root-local detachment evidence. |
| SDK continuation canceled / delegates released by guard? | **NO / NO**. |
| Real recreation / SDK reinit survival proven? | **NO / NO**. |
| Adapter/coordinator / MainActivity modified? | **NO / NO**. |
| Product host caller / adapter caller | **0 / 0**. |
| MainActivity / KNApplication / adapter / coordinator / B refs | **0 / 0 / 0 / 0 / 0**. |
| Factory legacy / B / total | **3 / 1 / 4**. |
| App-wide once enforced? | **NO — OPEN / NOT ENFORCED**. |
| SDK idle proven / real-call authorization? | **NO / NO**. |
| New smaller blocker? | **YES — failed inactive-clear reactivation precedes placement/SDK ownership work.** |
| Changed docs | This new audit plus ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. |
| Commit SHA | Containing documentation commit; exact SHA and verified remote main are reported at completion. |
| D157 CI wording preserved? | **YES**; §8. |
| G6-ACTIVE / G6-EXEC | **OPEN / OPEN**. |

## 10. One next task and minimum evidence

**NEXT EXACT TASK: GPT-6 Sol / Medium — one narrow LegacyHostGeneration failed-inactive-clear reactivation repair only.**

Why smallest: one missing failure-history distinction lets the same generation reopen after unknown lifecycle cleanup. The repair stays within the dormant host boundary and its focused tests. It does not require modifying the observation, adapter, coordinator, MainActivity, KNApplication or B sources.

Required outcome: distinguish first inactive attachment from failed lifecycle clearing. After a non-permanent clear throws, the same generation must stay disabled for activation/current effects/new begin admission; no marker may be manufactured by markActive. A monotonic failure fact or equivalent failure transition is sufficient. Do not introduce an unreviewed recovery/reset/rebinding path; repeated activation or another lifecycle call must not silently erase the failure history. A later normally completed clear can only provide truthful cleanup evidence according to the selected narrow repair; it must not implicitly authorize resurrection of a poisoned generation.

Minimum evidence for that later task:

- Fresh inactive generation still activates normally with exact host and available owner.
- Successful pause/stop clear and normal resume preserve current behavior, with old claims retired and fresh launch possible.
- Active C1 → markInactive throwing clear → markActive returns refusal; claim-null effect is not CURRENT, C1 cannot mutate, and new begin callback is not invoked.
- Failure occurs before and after partial fake owner mutation; no false completed-clear evidence in either case.
- Failure after an earlier successful clear cannot reuse that earlier marker as completion of the failed attempt.
- Repeated activation/inactive/destroy/release sequences cannot restore the failed generation; any later successful clear must not silently reset the failure.
- Permanent destroy failure, unavailable weak owner, exact-process isolation and existing tests remain bounded.
- Prove source/test change scope and exact implementation-head regression/CI evidence in the later implementation task; D158 itself runs none.

Shared-generation release semantics stay governed by §4 and are not bundled into this repair. Delegate/escaped-SDK ownership remains an unproved later prerequisite. No product wiring or SDK/provider execution is authorized. Commit these docs, verify remote main, STOP.
