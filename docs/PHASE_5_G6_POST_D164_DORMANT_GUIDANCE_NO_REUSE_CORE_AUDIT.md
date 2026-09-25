# D-165 — Post-D164 dormant guidance ownership / no-reuse core audit

Date: 2026-09-26 Asia/Seoul. Model assignment: GPT-6 Astra / Medium. **AUDIT / DOCUMENTATION ONLY.**

## 1. Verdict, scope and evidence

**A — D164 DORMANT GUIDANCE OWNERSHIP / NO-REUSE CORE ACCEPTED in bounded SDK-free clean-test/unknown-production trusted-integration scope; no concrete residual core defect.** This acceptance concerns the documented transition protocol, not arbitrary same-module mutation of implementation internals or product use of test factories. Current app guidance no-reuse is **NOT ENFORCED**. Final V1 one-escape policy is **NOT acceptable**.

The first remote-main guard, before any file modification, matched `ec6886ac735aaf568721a70dae31b62bdd47d19d`. Mandatory reading followed MASTER → PHASE → current handoff → D164 provenance → D163 → D162 → D161 → ownership source → ownership tests → host → adapter → coordinator → MainActivity → test status → Fuel contract → decisions. Current sections control; earlier status entries remain historical. D161/D162 SDK evidence is inherited, not newly executed or upgraded into stronger vendor guarantees.

Fresh GitHub compare `47b69ba550c71c294a116997c628d5c13042ff34...dfe03aca536788bbfb5294d0c38c9bdc6161f530` has exactly two added files: production `LegacyGuidanceOwnership.kt` **+254/-0**, tests `LegacyGuidanceOwnershipTest.kt` **+417/-0**. No existing source/test file changed. All source anchors below apply equally at the guarded D164 documentation main. The untruncated tree contains **33 main Kotlin files and 26 test Kotlin files**, all fetched/read for the fresh inventory; no AGENTS.md or additional Android Java source was found.

Source notation: **C** = `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOwnership.kt`; **T** = corresponding `src/test/.../LegacyGuidanceOwnershipTest.kt`; **M** = MainActivity.kt in the main package. Line anchors name the exact audited source. This audit uses **source proof**, **historical CI**, **test stimulus/assertions**, and **integration preconditions** separately. No tests, build, CI, SDK/provider/device or APK execution occurred in D165.

## 2. Baseline, construction and the accepted trust boundary

### Canonical production and isolated test construction

C13 makes direct construction private. C91 chooses FREE only for `cleanTestProcess=true`; C245 constructs the single lazy production instance with false; C248 returns that same instance. UNKNOWN_BASELINE cannot satisfy prepare's FREE guard, cannot own a current PREPARED token, and cannot satisfy cleanup/enter. No transition method promotes UNKNOWN to FREE, PREPARED or CONSUMED. Marker creation does not invent an owner. T39 asserts reference-identical accessor results and prepare refusal; T22 additionally checks diagnostic quiescence BLOCKED.

**The clean factory exists in main source and is technically callable by same-module Kotlin: YES.** C250–252 names it `isolatedCleanTestRealm`, marks it internal, and documents fake-process-only use. It can allocate another FREE model in the same JVM; this is not evidence of another OS process and does not mutate or replace the canonical production realm. Naming/internal visibility is not a compiler-enforced test-source boundary. Fresh callers: **1 static test call expression**, T14 fixture default; **0 product callers**. Production accessor calls: **4 static test expressions**, T212,213,383,384; **0 product callers**. Count expressions, not runtime fixture instantiations.

**Accepted trusted dormant-test seam: YES**, consistent with D163's explicitly isolated fixture contract and `AppWideFactoryAdmission.isolatedTest()` in the existing dormant core. There is no existing production path using a second clean instance as a reset. A future product call to this factory would violate placement and invalidate this acceptance; it is not an authorized bootstrap. Production clean issuance/all-start mediation still needs its own audit. No claim is made that the Kotlin module is protected from its own deliberate API misuse, reflection or rewritten code.

### Internal token state and evidence inputs

Additional surface inspection: C58–60 expose `sealedIdentity`, `disarmed`, and `cleanupFailed` as **internal mutable implementation properties**. Therefore the phrase “only the realm can change the token” is an ownership convention, not Kotlin-private enforcement. Direct same-module assignment could rebind a tuple or undo disarm/failed-cleanup facts. No code outside C writes these properties; all actual C writes occur under its lock. Existing adapter Operation/RefusedFactoryCleanup likewise use internal cooperative state. Within the requested trusted transition-API scope this is a **placement/encapsulation misuse risk, not an observed transition defect**. Do not claim language-enforced token immutability against arbitrary module code. Future integration must treat Attempt as opaque, use only realm transitions and never write these internals; any proposed caller doing so requires rejection/review. The private realm phase/consumed/current fields remain private and cannot be reset even by simply editing these token properties.

The cleanup-success token API is accepted as D163's caller-supplied evidence boundary: the caller must first complete separately tracked exact no-entry cleanup. A fabricated success is a contract violation; an extra receipt object would not by itself prove external cleanup. Likewise current-host/current-claim/current-lineage booleans are fresh caller evidence, not facts this SDK-free core can independently discover. Marker minting certifies role/realm identity only, never real trip/guidance provenance. Future real-object-to-marker mapping, clean baseline, no direct state writes and delivery freshness are explicit integration responsibilities.

## 3. Transition and identity proof

| Surface | Source proof / conclusion |
|---|---|
| Markers and exact realm | C27–39 bind private realm plus Role; `belongsTo` compares realm with `===`. ROOT/SDK_LINEAGE/HOST_GENERATION/VIEW_ATTACHMENT validated by prepare; LAUNCH_CLAIM/GUIDANCE/TRIP/DELEGATE_EPOCH by matches. |
| Marker equality | Distinct same-realm/same-role markers may compare equal. C226–242 compare every authority-bearing token/marker reference by `===`/`!==`. No marker-keyed map/set or equals/hash lookup exists. Enum Mode/Role and phase comparisons use ordinary equality appropriately; null/Boolean comparisons do not compare identity markers. “No authoritative ==” means **no value equality for identity authority**, not no == token anywhere in source. Future == or ordinary hash-key marker mapping is prohibited for authority. |
| Prepare | C106–115: FREE plus valid initial markers, then current=the new Attempt and phase=PREPARED under one lock. At most one winner; losing calls mutate nothing. No root/host operation. |
| Mode/initial identities | Attempt mode/root/lineage/host/view are vals. C231–236 require exact initial references and fixed mode; valid later-role markers may be sealed only through this same current preparation. |
| Seal | C118–121: exact current PREPARED, armed, unsealed, complete matching tuple; one Identity whose components are vals. Before seal entry fails. Second seal fails even for equivalent exact components; D163 explicitly permits rejection rather than idempotence. No transition-method rebind. |
| Disarm | C124–126 sets only disarmed=true on the exact current PREPARED token. Does not free, consume or claim cleanup. |
| Successful cleanup | C129–136 requires exact current PREPARED, disarmed, cleanupFailed=false; current=null and phase=FREE together. This is the only runtime assignment of FREE. No SDK drain or root settlement. |
| Missing/failed cleanup | Missing success leaves PREPARED blocking. C139–142 makes reported failure sticky while disarmed; success later refuses, enter refuses, prepare refuses. No recovery method. |
| Entry | C145–153 requires exact current armed PREPARED, sealed tuple, matches plus same. Atomically phase=CONSUMED and reuseConsumed=true; current remains the owner for observation. There is no false assignment to reuseConsumed after initialization and no outgoing CONSUMED phase transition. |
| Duplicate entry | prepared requires PREPARED; the first successful enter removes that condition. Concurrent and later calls fail. The source invokes no external callback under the lock, so has no internal callback reentry seam; a caller retry after return also fails. |
| Observe | C156–173 requires CONSUMED, exact current realm token and exact sealed tuple. Start/return/throw/end set Boolean diagnostics; route only overwrites lastRoute; stop/cancel/release-shaped observations are accepted no-ops. None modifies phase/current/reuseConsumed. |
| Host loss / lineage invalidation | C176–197 exact token: PREPARED disarms without setting global consumed-loss history, allowing cleanup; CONSUMED sets sticky hostLost/lineageInvalid, never frees. A new preparation cannot be touched by an old token. |
| Quiescence | C200–202 gives LOCALLY_ELIGIBLE_ONLY only for FREE with no consumption; otherwise BLOCKED. It is not a B capability, reservation or idle proof. |
| Delivery | C205–218 exact current sealed owner, valid lineage, host, claim, then startObserved. Lineage-before-host-before-claim precedence selects a diagnostic reason only. No forwarding or authority minting occurs. |

All state-changing transition methods use the same private lock. Their callees are fixed local/final helpers, marker role/reference checks and fixed constructors. `also`, `let` and synchronized bodies are inline internal control flow, not caller-supplied stored/invoked callbacks. No SDK, root, host, scheduler, wait/join/sleep or external cleanup function executes under this lock.

After old cleanup and new prepare, `seal/enter/disarm/cleanupSucceeded/cleanupFailed(old)` fail `prepared(old)` due to `current !== old`; `observe(old)` fails current/phase; `loseHost/invalidateLineage(old)` fail current. These exact-current checks cover the old cleanup/invalidation paths not explicitly invoked in T34. Foreign attempts also fail realm/current checks; foreign initial markers fail prepare validation. A manually minted Attempt through its internal create helper is not current and gains no authority.

## 4. Delivery semantics and retention limits

**START_OBSERVED → GUIDANCE_ENDED → EXACT_CURRENT_INTERVAL is possible** when the original tuple and external freshness facts remain valid. `guidanceEnded` is absent from classifyDelivery. **Core defect: NO** in this diagnostic scope. D163 §5 says ended may stop current presentation; §8 allows original-owner end/route/location delivery and explicitly separates presentation from no-reuse. It does not require the core to model a UI stopped state or treat end as terminal drain. The classifier answers identity/current-interval conditions, not “navigation is still running” or unconditional UI/audio permission. Future presentation logic must not restart ended presentation from this enum. T10 tests no release, not post-ended classification; this latter conclusion is source-traced only.

Likewise startObserved+ambiguousThrow may still classify EXACT_CURRENT_INTERVAL if other facts remain eligible. D163's POISONED admission row permits independently eligible original-owner callbacks while root uncertainty and reuse denial persist. Route error/lastRoute changes also do not determine active presentation or owner identity. Duplicate exact start observation is idempotent history; it never claims exactly-once vendor start. Late start after sticky host/lineage loss may record history but cannot beat the corresponding loss guard. Current-claim booleans must remain false once the old claim is retired; the core cannot prevent a caller from lying true later.

SDK_RELEASE_RETURN is only a shape observation; actual old-lineage invalidation must be reported separately using invalidateLineage and/or current-lineage=false. Neither signal proves drain. There is no timeout, processDied, root-finish, obligation-transfer or reset operation.

Fresh field/source inspection: C has **zero imports**. Marker stores realm+Role; Attempt stores realm/mode/markers/its fixed state; Identity stores mode+markers; core stores one current Attempt, lock and fixed scalar/enum facts. The reachable cycle back to the realm adds no SDK/Activity/View owner or callback graph. The singleton's standard lazy initializer is not a caller callback or owner capture. No callback registry, list/map, event log, SDK object hidden under Any, ResponseSink, TerminalTail, finishRoot/finishStep/markUncertain or adapter/coordinator dependency exists. Arbitrarily many caller-owned marker allocations do not become a retained registry in the core. T42's reflection check alone would not establish this transitive result; source inspection does.

## 5. Active schedule search (source traces, not newly executed tests)

| Schedule | Result / classification |
|---|---|
| A/P/S: UNKNOWN accessor; another fake clean allocation | UNKNOWN singleton unchanged; separate fake realm is possible. Test-only simulation, forbidden product substitution. No existing product path. |
| B: two prepare calls | Lock winner sees FREE; loser sees PREPARED. Exactly one lease. |
| C: retired token after new preparation | current reference differs; all old mutation/cleanup/entry methods refuse. |
| D: disarm versus enter | Disarm first: enter false, exact successful cleanup may FREE. Enter first: CONSUMED; disarm/cleanup false. |
| E: successful cleanup versus late entry | Success requires prior disarm. Late enter before cleanup sees disarmed; after cleanup sees no current; after next prepare sees another token. No entry. |
| F: failed cleanup versus later success | Failure first sticks and refuses success. Success first retires token; later failure cannot poison a new owner. Supplying success while cleanup is actually still incomplete is outside the truthful evidence contract. |
| G: duplicate entry | One winner, all others see non-PREPARED. No external callback can nest within enter. |
| H/I: wrong tuple then correct; equals impostor | Wrong seal/entry changes nothing. Valid exact tuple remains usable once; value equality never rescues the impostor. |
| J: start before normal return | Start fact then normalReturn both persist; no release. Source proof; combined sequence not directly tested by T35. |
| K: start then ambiguous throw | Both facts coexist; consumed/root uncertainty not cleared; T35 models observations, not a real throwing SDK call. |
| L/M: host/lineage loss then late start | History can become true, loss guard remains sticky; no new admission or forwarding eligibility to a lost owner. |
| N: ended then late route/location classification | Exact interval classification may remain; presentation is independently gated. No ownership reuse or new active owner. |
| O: foreign realm | Identity/token fails realm/current validation; no effect on legitimate owner. |
| Q: FREE snapshot used as B permit | Invalid integration; diagnostic cannot perform coordinator exclusion/reservation. Future composite ordering required. |
| R: root-finish-shaped event | No core entry point or callback into root APIs. Root completion cannot clear this ownership state. |
| T: concurrent observe / loseHost / invalidateLineage | Same lock serializes writes; Boolean start/loss/uncertainty facts only rise, route is diagnostic last-writer. Subsequent classification sees recorded losses. A classification already returned before loss is only a snapshot, never durable effect permission. |

No transition-API schedule in this search grants two entries, returns consumed to FREE, retargets the sealed owner or releases root/B authority. Test gaps and prohibited caller behavior below are not relabeled as current product safety.

## 6. Independent 42-case evidence map

All 42 methods remain present. Historical Android full-unit CI passed; D165 reruns none. Each row below describes **what the existing test actually does**, rather than upgrading its name into extra evidence. Global limitation for every row: fake markers/realm and source transitions only; no actual OS lifecycle, SDK drain, real callback provenance, UI delivery, coordinator settlement or B integration is exercised.

| Case / T lines | Actual stimulus | Actual assertions | Invariant and limitation |
|---|---|---|---|
| 01 / 64–69 | Construct Fixture | FREE, consumed=false, locally eligible | Simulated clean baseline only; no SDK idle/permit assertion. |
| 02 / 71–76 | prepare; disarm; cleanup success; old enter | transitions true, FREE, old enter false | Unsealed retirement; no actual guard or cleanup implementation. |
| 03 / 78–83 | seal; disarm; cleanup success; prepare again | no consumption; new prepare nonnull | Local-failure-shaped evidence; **does not throw an exception**. |
| 04 / 85–90 | enter; observe ambiguous throw | accepted, ambiguity=true, CONSUMED | Models throw fact; no real throw/catch. |
| 05 / 92–95 | enter | consumed=true | Entry fact only; no vendor submission. |
| 06 / 97–102 | enter; normal-return observation | accepted, normalReturn=true, CONSUMED | Return has no release meaning. |
| 07 / 104–109 | enter; route SUCCESS | accepted, lastRoute SUCCESS, consumed | Does not invoke or directly assert root settlement. |
| 08 / 111–116 | enter; route ERROR; prepare | accepted, lastRoute ERROR, prepare null | No new admission; root-terminal absence is source proof. |
| 09 / 118–123 | enter; START_OBSERVED | accepted, start=true, CONSUMED | Fake exact start does not free. |
| 10 / 125–130 | enter; GUIDANCE_ENDED | accepted, ended=true, consumed | No start first; no post-ended classifier assertion. |
| 11 / 132–138 | three stop/cancel/guideCancel observations | accepted each, consumed each | Shape-only Unit events, no cancellation behavior. |
| 12 / 140–145 | start fact; loseHost | both accepted, HOST_LOST, consumed | Models host loss; no Activity destruction. |
| 13 / 147–152 | start fact; invalidateLineage | accepted, LINEAGE_INVALID, quiescence BLOCKED | No SDK reinitialization performed. |
| 14 / 154–158 | SDK_RELEASE_RETURN observation | accepted, consumed | No release or old-lineage invalidation call. |
| 15 / 160–164 | inspect twice after enter | diagnostic equality | **No timeout event or elapsed wait**; absence of a timeout API is source evidence. |
| 16 / 166–169 | second INIT prepare | null | Denial after first INIT. |
| 17 / 171–174 | NEW_DESTINATION prepare after first INIT | null | Shared-slot denial, same host; first NEW_DESTINATION success is not tested. |
| 18 / 176–181 | sealed preparation then enter | BLOCKED in PREPARED and CONSUMED | Diagnostic only; no reservation attempted. |
| 19 / 183–189 | classify before/after start observation | UNKNOWN then EXACT_CURRENT_INTERVAL, consumed | Supplied freshness=true; no callback forwarding. |
| 20 / 191–197 | different view marker; classify; prepare | FOREIGN; prepare null | Foreign attachment model; not actual Activity B. |
| 21 / 199–204 | second realm; first realm token/root marker | second FREE, foreign enter false, mixed prepare null | Foreign-realm isolation **YES**; actual process death/uniqueness **NO**. |
| 22 / 206–214 | reflection over outer class method names; production inspect | forbidden names absent; UNKNOWN/BLOCKED | Name blacklist only, not semantic proof; does not exclude same-module test factory or internal token setters. Manual source review supplies the bounded API analysis. |
| 23 / 216–221 | foreign entered attempt observed against owner; then own observation | foreign false, owner diagnostic unchanged, own true | Foreign observation cannot mutate current record. |
| 24 / 223–230 | repeat enter; twice observe start | entry false, observations true, same diagnostic after second | Idempotent history, not exactly-once SDK behavior. |
| 25 / 232–237 | inspect twice after enter | equal snapshot; consumed | **No event or TerminalTail/coordinator call occurs.** Bounded inert fake; dependency absence is separate source proof. |
| 26 / 239–245 | retire sealed token; seal new one; enter old/new | old false, new true | Clean first-entry retry; no real cleanup executed. |
| 27 / 247–253 | loseHost before entry; enter; cleanup; prepare | PREPARED, entry false, cleanup true, FREE, new token | Global consumed=false is implied/source-backed, not directly asserted here. |
| 28 / 255–259 | enter; loseHost; cleanup | host loss true, cleanup false, hostLost/consumed true | No post-entry release. |
| 29 / 261–266 | start fact after entry | accepted, BLOCKED, CONSUMED | No actual root SUCCESS sink exercised. |
| 30 / 268–273 | consumed realm then another realm; replay token | old CONSUMED, new FREE, foreign enter false | Same-JVM simulation only; no OS death. |
| 31 / 275–283 | two executor tasks call prepare after common gate | one nonnull, PREPARED | Real concurrent contenders; winning thread intentionally unspecified; no timing sleep. |
| 32 / 285–311 | two latch-ordered disarm/enter schedules | disarm-first: true/false then FREE; enter-first: false/true then cleanup false/consumed | Deterministically orders completed transitions; cleanup runs after both tasks, not as a third concurrent task. |
| 33 / 313–318 | race two enter calls, then call enter again | exactly one true; later false | **Concurrent duplicate + later sequential duplicate only. No recursive/reentrant call is executed.** |
| 34 / 320–330 | retire old; seal new; old seal/enter/observe/loseHost | all old calls false, diagnostic unchanged, new enter true | Does not invoke old invalidateLineage/disarm/cleanup calls; exact-current source guards close those paths. |
| 35 / 332–339 | enter; start fact; ambiguous-throw fact | accepted, both facts true, BLOCKED | No NORMAL_RETURN call, actual synchronous callback or real exception; source separately proves start-before-normal-return. |
| 36 / 341–348 | disarm; inspect; failed cleanup; success; prepare | PREPARED/BLOCKED, failure true, success false, consumed=false, prepare null | No cleanup body throws; failure is reported evidence. |
| 37 / 350–367 | nine mismatches; enter correct; observe mismatches | all wrong entries/observations false; before correct consumed=false; correct enter true | Root, claim, lineage, guidance, trip, host, view, epoch, mode all covered. Wrong seal variants are not all tested here. |
| 38 / 369–380 | unsealed enter; wrong-role seal; correct seal twice; equal-looking trip | early entry/seal false, first seal true/second false; equals true/notSame; impostor entry false; exact true | Proves overridden equality does not authorize entry. Does not test arbitrary external writes to internal token state. |
| 39 / 382–391 | repeated production accessor; role-valid prepare | same reference, prepare null, UNKNOWN | Does not prove product code cannot call clean factory. |
| 40 / 393–400 | start; classify with each current flag false | CLAIM_RETIRED/HOST_LOST/LINEAGE_INVALID, consumed | No actual D156 pause/claim retirement; future caller must supply fresh truthful facts. |
| 41 / 402–408 | loseHost then late start | both accepted, start=true, HOST_LOST, BLOCKED | History cannot override permanent recorded host loss. |
| 42 / 410–417 | reflect direct core field type names; enter | no android./kakaomobility direct types; CONSUMED | **Does not traverse object graphs, inspect imports/callers, callbacks or hidden reset semantics.** Fresh source/reachability review supplies those proofs. |

T48–61 uses two executor threads, ready(2), go(1), bounded awaits/get and finally shutdownNow. Five-second deadlines are failure bounds, not sleeps or evidence of SDK timeout. In T32 disarmFirst=true makes enter wait until disarm returned and counted down firstDone; false reverses those dependencies. It forces both lock-linearized orders independently of scheduling luck. T31/T33 allow either winner but assert a unique successful result.

**42-case provenance wording fully supported: NO.** D164's “recursive retry” is an overstatement of T33; this audit supersedes that wording with “concurrent and subsequent sequential duplicate.” Tests 03/04/15/25/35/36/42 also have the explicit stimulus/structural limits above. ROUTE_EMPTY, first-successful NEW_DESTINATION, pre-entry lineage invalidation, several retired-token methods and simultaneous observation/loss permutations lack dedicated direct test assertions; their present behavior is source-traced. These are evidence/coverage limits, not a newly observed core transition failure. All 42 existing historical test passes remain preserved; no new pass is claimed.

## 7. Fresh inventory, historical CI and current status

All 59 Kotlin files were scanned. Actual `@Test` count: **551** across 26 test files; ownership **42**; unrelated FuelInputEvidence **9** + FuelReachability **36** = **45**. Thus current relevant **551 − 45 = 506**, preserved pre-D164 relevant **506 − 42 = 464**, previous Android **551 − 42 = 509**. FuelStationEvidenceAdmission's 24 tests are relevant and must not be removed merely because its filename contains Fuel.

| Fresh source inventory | Result |
|---|---|
| Ownership product callers / clean factory product callers / production accessor product callers | 0 / 0 / 0 |
| MainActivity / KNApplication / host / adapter / coordinator / B refs to ownership core | 0 / 0 / 0 / 0 / 0 / 0 |
| INIT / NEW_DESTINATION | 1 at M3261 / 1 at M3255 |
| Direct startWithTrip / startWithoutTrip product calls | 0 / 0 |
| Legacy factory expressions | 3 at M725,761,3171 |
| Dormant B factory expression / total | 1 at BOnlyRealFactoryBridge121 / 4 |
| Raw owner installation | Six MainActivity delegate assignments M3227–3232 remain raw |

Historical CI was freshly **read**, not rerun: run `36156053531`, job `108140749531`, exact head `dfe03aca536788bbfb5294d0c38c9bdc6161f530`; run completed with FAILURE. Existing logs show Model **479/479 PASS, 0 FAIL**, executed `:app:testDebugUnitTest` **PASS**, Debug build **PASS**, and upload error **Artifact storage quota has been hit**. The new 42 tests belong to that successful full-unit source inventory; logs do not print each case result individually.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Current app no-reuse **NOT ENFORCED**; app-wide once **OPEN / NOT ENFORCED**; SDK idle **NOT PROVEN**; real-call authorization **NO**. G6-ACTIVE **OPEN**, G6-EXEC **OPEN**; planning_dispatch=false; Fuel OFF; MASTER/PHASE v1.5; versionName **0.5.21**, versionCode **50**. No new runtime authority. Exact SDK drain, safe reuse, guidance proxy, actual callback attribution and Activity reattachment remain unproved/unimplemented. Strict policy still forbids second destination/NEW_DESTINATION after escape, post-ended restart and Activity B reattachment; it does not satisfy final V1.

## 8. Decision table

| Question | Decision |
|---|---|
| Concrete D164 residual core defect? | NO in the stated trusted transition scope |
| Production canonical exact singleton / UNKNOWN baseline? | YES / YES |
| Production UNKNOWN can become FREE through a transition? | NO |
| Clean test factory exists / same-module callable / accepted test seam? | YES / YES / YES, explicit product-placement prohibition |
| Product clean-factory callers / existing product reset caller? | 0 / NO |
| Marker reference authority / impostor equals possible / identity-authoritative value-equality use? | YES / YES / NO (enum equality is intentional) |
| Exactly one PREPARED / seal bind-once / partial tuple enter? | YES / YES / NO via transition API |
| Disarm alone frees / cleanup success required / failed cleanup recoverable? | NO / YES / NO via transition API |
| Entry one-shot / disarm-entry race linearized / CONSUMED can become FREE? | YES / YES / NO |
| Start / ended / post-entry host loss / lineage reinit frees? | NO / NO / NO / NO |
| Root finish/TerminalTail authority / B permit/readiness authority? | NO / NO |
| After ended EXACT_CURRENT_INTERVAL possible / core defect? | YES / NO; classification is not presentation permission |
| Raw SDK/Activity graph / external callback under lock / growing registry? | NO / NO / NO |
| All 42 tests present / all provenance wording supported / relevant506 verified? | YES / NO, bounded corrections in §6 / YES |
| No-reset is a hostile-module security guarantee? | NO; internal implementation mutation and test-factory abuse are outside accepted placement |
| Current app no-reuse / app-wide once enforced / SDK idle proved / real-call authorized / final V1 policy acceptable? | NO / NO / NO / NO / NO |
| New smaller core repair blocker? | NO. Existing clean-baseline/all-entry mediation is the next prerequisite |

## 9. Exactly one successor and stop boundary

Select **Option A**. **NEXT EXACT TASK: GPT-6 Astra / Medium — PRODUCTION GUIDANCE OWNERSHIP CLEAN-BASELINE / ALL START-ENTRY MEDIATION PLACEMENT / EVIDENCE AUDIT ONLY.**

Why smallest: D164 closes the local denial model while the canonical product realm must still refuse everything. D163 specifies the necessary ordering conceptually but does not prove an actual production bootstrap, clean issuer or complete mediation path. M3150/3153 mutate destination/observation before M3227–3232 delegate installation and M3255/3261 raw entry. These dependencies must be resolved before renewed three-site factory/legacy integration can be placed truthfully. This focused audit has Phase-5 exclusion/evidence value without accepting one-start-per-process as V1 UX; a broad reusable-product strategy is not required to validate that prerequisite. Options B/C are not selected or additional queued tasks.

Minimum evidence for that later audit: exact process-bootstrap-to-canonical-clean-issuance ordering before any raw start/delegate ownership; exhaustive current/future entry inventory including implicit start paths; no product test-factory use or direct token-state writes; early PREPARED placement before launch/owner mutation; exact prepare/seal/one-shot-enter mapping for both branches; delegate installation within the selected ownership epoch; truthful local cleanup and fresh delivery facts; eventual composite coordinator+guidance quiescence exclusion without treating a FREE snapshot as B permission. Unknown/contaminated startup must stay closed. D165 selects these questions and does not solve/implement that placement now.

Changed docs only: this audit plus current prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. ASRA_DECISIONS is unchanged because D163's reusable policy is unchanged. D164 provenance stays historical; its overbroad test wording is explicitly corrected here and in current prefixes. Commit docs, verify remote main and stop. No source/test edits, CI rerun, product wiring, SDK/provider/device/APK execution, readiness/permit, S/Fuel/AWS/secrets/quota or version/model/product change is included.
