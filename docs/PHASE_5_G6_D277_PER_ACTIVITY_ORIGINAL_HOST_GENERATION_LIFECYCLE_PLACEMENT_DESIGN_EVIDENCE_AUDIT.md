# D277 — Per-Activity original host generation / lifecycle placement design and evidence audit

Date: 2026-09-30 Asia/Seoul. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.
Starting remote main: `dcf40c9683b9be5ba790e40e9794f5cebb203c8d`, independently matched before changes.

## 1. Verdict, authority and scope

**A — DESIGN READY bounded. H lifecycle placement design ready YES; production activation ready NO.** One original Activity/O can use one generation from the canonical context's hostOwner throughout that Activity's lifetime. Existing H is sufficient; no new H core defect or repair is selected.

Fresh compare `9668663d235fe3ee775f8656079b4504c0e3a95c` → starting main: ahead1 / behind0, exactly four D276 docs, source/test/Gradle/Manifest/workflow0. Untruncated current tree has no AGENTS.md. Reads: MASTER → PHASE PLAN → CURRENT_HANDOFF → D276 → D274 → D157 provenance → targeted D159 repair provenance/D160 independent repair audit → context → H → targeted O → M fields/lifecycle, followed by targeted H tests, V identity compatibility and dormant custody parameters. Only O's synchronous retirement helpers were followed further to establish the clear callback contract. No broad historical re-audit, L/V placement design or SDK bytecode work.

Pinned-source shorthand: M = MainActivity.kt; X = action/LegacyGuidanceProcessContext.kt; H = action/LegacyHostGeneration.kt; O = action/ActiveGuidanceSnapshot.kt; HT = corresponding LegacyHostGenerationTest.kt; V = action/LegacyViewAttachmentIdentity.kt. Main paths are app/android/app/src/main/kotlin/com/rainbowphone89/asra/; tests use src/test. Anchors below are at starting main.

External Android evidence, consulted read-only:
- [Activity lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle): onStart makes the Activity visible; onResume is the resumed interaction interval; pause may return to resume on the same instance. These platform facts support choosing resume eligibility; H eligibility remains an ASRA policy, not Android or SDK readiness.
- [Processes and threads](https://developer.android.com/guide/components/processes-and-threads): system lifecycle callbacks dispatch on the process UI thread. Main-lane integration is required; an H monitor is not an Android lifecycle scheduler. No assumption that vendor callbacks are automatically on that lane is made.

## 2. Current chronology and immutable original pair — questions 1–7

O is constructed once by **M171** as private val activeGuidanceObservation, before onCreate. The bridge is constructed at M172–173 with that exact O. No replacement observation is selected.

| Current event | Exact current source chronology |
| --- | --- |
| onCreate M1523–1540 | super1524 → log1525 → DeviceLocationController with callbacks1526–1530 → AudioManager1531 → setContentView/createDrivingShell1532 → TTS1533 → permission-dependent SDK initialization1535 or placeholder1538 |
| onStart M1542–1554 | bridge begin1543 → direct O FOREGROUND_ENTER1545 → super1546 → conditional SDK foreground1548 → bridge end1551 → log1553 |
| onResume M1556–1570 | bridge begin1557 → direct O ACTIVITY_RESUME1559 → super1560 → conditional SDK active1562 → map resume1564 inside ignored runCatching → bridge end1568 |
| onPause M1572–1586 | bridge begin1573 → direct O ACTIVITY_PAUSE1575 → map pause1577 inside runCatching → conditional SDK resign1579–1580 → super1582 → bridge end1584 |
| onStop M1588–1601 | bridge begin1589 → direct O BACKGROUND_ENTER1591 → location stop1592 → conditional SDK background1594 → log1596 → super1597 → bridge end1599 |
| onDestroy M1603–1618 | bridge begin1604 → direct O ACTIVITY_DESTROY1606 → recognizer cancel/destroy1607–1609 → TTS stop/audio focus/shutdown1610–1613 → super1614 → bridge end1616 |

Current H lifecycle transition calls in this product path: **0**.

Selected future creation point: **immediately after successful super.onCreate(savedInstanceState), at the M1524→1525 boundary**, before logging and every following explicit app setup/callback-registration seam. Acquire X.dormantProduction once, then use only its hostOwner.attach(this, activeGuidanceObservation). Publish one fixed per-Activity custody object containing the exact context and resulting generation before proceeding to DeviceLocationController/TTS/SDK/UI setup. Failure leaves custody absent and admission closed; no fallback generation or alternate process owner.

Host = the exact MainActivity A object. Owner = the already-existing exact O_A at M171. Not canvasHost, W, wrapper Context, copied O or latest Activity. Do not allocate H.ProcessOwner in Activity. X20 already allocates the single production process owner; X18/19 preserve canonical C/Pco and X21 the same L holder.

Activity field initialization could allocate the context without issuing C, but it gives no advantage for H custody and would precede D274's super boundary. **Reject eager context/H field initialization; select post-super creation for both.** A write-once private custody slot is initialized only there and never replaced; no second Activity lifecycle state machine is implied. Any unexpected callback before publication has no custody and refuses guidance admission.

One actual Activity instance ↔ one H generation for its entire lifetime. No reattach on start/resume, SDK reinit or view replacement. Same-process B shares X and X.hostOwner/L holder but has a new O_B and a distinct generation H_B. Saved instance state must not serialize/restore H or a claim. Initial H state is ATTACHED_INACTIVE (H97), through onCreate/onStart and resume preparation. No H launch is eligible before accepted resume completion.

## 3. Exact O clear, bridge and lane contract — questions 10–12, 25–27

H55–59 routes both lifecycle operations through clearLifecycle. H130–134 publishes INACTIVE or INVALIDATED, retires currentClaim and removes the prior receipt **before** resolving/invoking the exact owner. Permanent invalidation also drops the weak host before the callback and the weak owner in finally (H148). H141–142 records a completed clear only after normal callback return. No Boolean diagnostic or ignored error may substitute.

Future clear callback semantics:
1. Capture the original O from this Activity's fixed custody for this synchronous invocation.
2. Inside H's callback, require receivedOwner === original O_A (and never cast/mutate an arbitrary replacement). M's typed O can then call onLifecycleDiscontinuity(the fixed event reason).
3. Identity mismatch **throws/refuses as failed mutation**, never silently returns Unit: normal no-op return would falsely mint completedClear.
4. No SDK, map, UI, bridge forwarding, post, wait, network, external callback or C/L/V mutation under H. No owner-held call into H; caller must not enter while Thread.holdsLock(O_A).
5. Exactly one O lifecycle clear for each corresponding event. Replace the five direct calls, do not add H around a second duplicate.

O1861–1870 is synchronized and consists of live-authority invalidation, bounded counter handling, continuity loss/clearing and local invalidation. O2303–2369 and O548–553 were followed: retirement changes local phases/references and closes atomic mailboxes; BOnlyFakeOperation43 → BOnlyOperationCore39, handoff136 and phase162 do not execute stored callbacks or vendor work. No clock/provider/scheduler is invoked by this clear path. Counter exhaustion O2273–2300 clears pending/bound state and fails closed; a normal early return there does not keep an old launch eligible. This is suitable for H's short deterministic owner-state callback within the existing trusted contract. This does not certify other O methods such as capture(readSdk) for use under H.

Keep each matching **beginExternalEvent → H-mediated clear → ordinary lifecycle work → finally endExternalEvent** interval. Bridge implementation is in O2526–2528, not a separate source file. begin/end enter O's synchronized methods and **return before H is acquired**. beginLiveEvent O1575–1584 invalidates live-lease/event facts but does not perform onLifecycleDiscontinuity or retire H's launch claim; endLiveEvent O1632–1634 only decrements depth. Thus sequential bridge bookkeeping is not an O-monitor→H nested lock acquisition. The full continuity clear remains H→O. There is no SDK/UI seam between bridge entry and the H clear, and all lifecycle/admission/effect placement must be on the same original main lane. A worker cannot treat H CURRENT as permission to bypass the main-lane actual-delivery gate.

Exception boundary: a bridge-entry failure must not skip H ineligibility and leave a previously ACTIVE generation usable. For the exact custody, perform the appropriate H inactive/invalidate transition with a callback that reports the failed owner operation by throwing, rather than claiming a clear receipt or retrying O directly; balance the begun bridge depth in finally. This records uncertainty conservatively. A failure at bridge exit denies resume completion. No new bridge API or synthetic cleanup success is designed.

Main-lane serialization is an explicit future adapter obligation. H's monitor protects H→O decisions only; it does not prove complete Android event order, vendor continuation cancellation, SDK idle or effect delivery. No asynchronous clear or posted activation is allowed.

## 4. Selected event rules and resume completion — questions 8–19

### onStart and onStop

For **both**, use H.markInactive with the exact respective O discontinuity, inside the existing bridge interval, before super/SDK or location work. onStart never activates H. onStop performs another genuine BACKGROUND_ENTER clear even when onPause already cleared: it is a distinct retained O event, not a second ACTIVITY_PAUSE clear. This does not rely solely on a preceding pause.

Repeated H.markInactive intentionally removes the previous receipt, retires any current claim and, after successful clear, publishes a new receipt (H130–142). If this second clear fails, it **does** poison otherwise clean eligibility; that conservative outcome is required, not hidden by the earlier pause success. No direct O call outside H is retained for these events. No separate lifecycle-phase registry is needed.

### onResume — select B, with verified completion

Exact future order:
1. Matching bridge begin.
2. H.markInactive + exact O ACTIVITY_RESUME clear, even on first resume; retain the same H generation. Clear must succeed to continue toward activation.
3. super.onResume.
4. If sdkInitialized, KNSDK.handleDidBecomeActive and the currently applicable map resume operation, **outside H/O monitors**.
5. Matching bridge end in finally.
6. Only on successful completion of the whole applicable sequence, and the exact still-current resume invocation, call X.hostOwner.markActive(H_A, A). No external work follows that call within this activation transaction.

This refines candidate B: H stays inactive throughout super/SDK/map and bridge completion. The current ignored runCatching at M1564 cannot be carried forward as successful resume evidence. A caught map failure, SDK/super throw, explicit refusal if an adapter reports one, or bridge failure skips activation. Normal local completion is not proof of native SDK health; H asserts lifecycle eligibility only. If SDK is not initialized, the existing conditional branch is skipped and H may activate after successful Activity-only resume; separate L/V/SDK gates still deny guidance. Null view in the skipped/nonapplicable map branch is not a fabricated V attachment.

**Resume invocation freshness is necessary:** a main-thread external seam can be reentrant; an older outer resume completion must not activate after a later pause/stop/destroy/start or newer resume. H.markActive alone cannot distinguish an inactive generation paused by that newer event. Use one opaque, nonserializable **pending resume invocation token** in per-Activity custody, not a cached H-ready Boolean. Begin of every custody lifecycle event revokes the preceding token; successful resume preparation returns one exact token. Completion consumes only that same pending token before trying H.markActive; failure/abandonment clears only its own token. Foreign/stale/duplicate completion makes no H/O mutation and never cancels a newer token. No token alone authorizes launch. This is bounded completion identity around existing external seams, not a replacement H phase/claim state machine or an SDK receipt. No async resume worker is introduced.

All refusal reasons fail closed for that invocation. RELEASED means disposed; HOST_STALE_CLEARED means permanently invalidated with completed clear, not reusable; CLEANUP_UNKNOWN retains uncertainty; HOST_UNAVAILABLE/OWNER_UNAVAILABLE deny; WRONG_HOST/WRONG_PROCESS/WRONG_OWNER indicate identity misuse and must not mutate another custody. No replacement generation/ProcessOwner, issuer, raw fallback, retry loop or “ready” UI. Reporting diagnostics happens outside H and cannot authorize launch. Required framework lifecycle work may still execute without guidance eligibility; refusal does not mean permission to skip required super calls.

### onPause

Revoke pending resume completion at event entry; bridge begin → H.markInactive(H_A) { exact O_A ACTIVITY_PAUSE } → map pause → SDK resign → super.onPause → bridge end in finally. H ineligibility and old claim retirement precede the exact O clear and every map/SDK seam. Do not directly clear O afterward.

If clear throws or owner disappears, H remains INACTIVE with claim null; lifecycleClearFailed becomes sticky (H136/145). markActive/eligible/effect reject through H114/156/203. A later successful stop/start/resume clear may truthfully publish its own receipt but does not reset that poison. Repeated OS resume callbacks cannot recover eligibility. No fabricated cleanup, replacement generation or direct-O repair.

### onDestroy and release choice

Revoke pending resume token; bridge begin → H.invalidate(H_A) { exact O_A ACTIVITY_DESTROY } → exit H monitor → ordinary voice/TTS/audio cleanup → super.onDestroy → bridge end in finally. Any eventual V/request cleanup must see H already invalidated and run outside H/O; its exact placement is deferred, not designed here.

Select **A: invalidate only in the lifecycle path; no automatic release**. H.invalidate already removes host and owner weak slots and current claim, while preserving truthful final-clear versus unknown evidence. H.release220–228 erases completedClear and changes diagnostics to RELEASED; unconditional release would obscure the distinction. No per-root cleanup may release this shared per-Activity generation. D274's coarse “invalidates/releases” is narrowed here to permanent invalidate for Activity lifecycle, not both.

OWNER_UNAVAILABLE/MUTATION_FAILED on destroy leaves INVALIDATED, no receipt and no weak host/owner references. Successful final destroy after earlier pause poison may yield HOST_STALE_CLEARED; it does not rehabilitate the old pause or enable the generation. Repeated invalidate does not execute O a second time (H126–127). No retry/reattach/reactivation. Host disposed and exact owner cleanup proved are separate facts. Failure does not permit retaining an active host while voice/framework cleanup continues; required teardown completion must be protected by finally at integration.

## 5. Future lifecycle placement matrix

I = ATTACHED_INACTIVE; A = ATTACHED_ACTIVE; D = INVALIDATED; P = sticky cleanup uncertainty. “Conditional” below means H permits a fresh claim only if later C/L/V/root/product gates also pass; D277 authorizes no actual launch.

| Activity event | H before | Required H operation | Exact O relation | H after | Old claim | Failure consequence | May new launch begin? |
| --- | --- | --- | --- | --- | --- | --- | --- |
| post-onCreate | absent | canonical owner.attach(A,O_A) once | already-created O; no clear | I | none | no custody/no admission | NO |
| first onStart | I | markInactive | FOREGROUND_ENTER under H | I | absent/retired | I+P on clear failure | NO |
| first onResume | I | markInactive then exact successful completeResume→markActive | ACTIVITY_RESUME under H before super/SDK/map | A only after complete sequence | absent/retired | no activation; clear failure P | Conditional |
| onPause | A/I | markInactive | ACTIVITY_PAUSE after ineligibility | I | retired before O | I+P if clear fails | NO |
| pause clear failure | A/I | markInactive already cut authority | callback throws/missing | I+P | retired | CLEANUP_UNKNOWN; no repair | NO |
| resume after clean pause | I | resume clear; same-generation markActive at end | exact O, new resume token | A | never revived | denied if any step fails | Conditional; fresh claim only |
| resume after failed pause | I+P | resume clear may run; markActive refuses | success cannot erase poison | I+P | retired | CLEANUP_UNKNOWN | NO |
| onStop | I normally | markInactive again | BACKGROUND_ENTER is distinct event | I or I+P | retired | second failure poisons | NO |
| onDestroy | A/I/I+P | invalidate only | ACTIVITY_DESTROY after D/claim cut | D | retired | receipt only after completed exact clear | NO |
| destroy clear failure | A/I/I+P | invalidate | no completed receipt | D, refs removed | retired | unknown cleanup; no release masking | NO |
| Activity B creation | A's state independent | same X.hostOwner.attach(B,O_B) once | fresh O_B | H_B=I | A claim stays with H_A | no identity transfer | NO |
| Activity B resume | H_B=I | B's resume sequence and exact completion | only O_B | H_B=A on success | A claim remains stale/foreign | B independently denied on failure | Conditional, never via A claim |

Clean pause→resume uses the same generation, retires old claim, and permits only a fresh one. HT207–220 and435–444 prove the corresponding H mechanics. Failed pause→resume remains blocked (HT393–425,446–482). Destroy after poison remains D (HT484–492). Same-process A/B isolation HT239–246 and callback-after-destroy HT161 onward support separate original custody; no assertion is made that actual Android recreation has been executed.

## 6. Custody relationships and retention — questions 20–24, 28–30

C separation: H alone has no C dependency or transition. UNKNOWN stays UNKNOWN; FREE is not spent/reset by H; PREPARED host loss requires the original request custody's later disarm/cleanup/debt handling; CONSUMED never becomes FREE on pause/destroy/recreate. No H receipt proves SDK terminal, producer settlement, six-slot cleanup or whole C cleanup.

Existing dormant integration is compatible: M211–233 attachment records hold exact process/generation and weak original A/O/W; M239–250 accepts the exact generation; M581–600 carries it through EarlyEvidence and guarded beginLaunch; returned claim remains paired with that original generation. Future caller must supply custody.context.hostOwner and custody.generation from onCreate, not a request-time attach or callback-time current-generation resolver. These APIs do not themselves prove canonical provenance today; trusted future caller wiring must use the fixed references. M1480 helper still has no product caller.

V boundary only: V Attempt/Token store and compare exact H generation by === (V12–18,32–38,66–81,104–107). Future A attachment uses H_A. H ineligibility must deny combined eligibility immediately; V's later reviewed lifecycle placement must retire/invalidate its own eligibility. V identity alone does not observe H state; D277 does not design physical attachment, replacement or its invalidation sequence.

L boundary only: Activity uses the same X that owns L; recreation must not allocate another L holder. No SDK init/reinit placement is designed here. sdkInitialized is not an L token.

Retention: Activity → fixed custody → X and H is safe in this bounded graph. X/H.ProcessOwner has no reverse Activity/generation registry. H holds original host/O weakly (H94–95), plus an opaque owner marker; claims retain H, not a strong host graph. The proposed facade also stores host/O weakly and no mutation lambda; a pending resume token has no raw host/O/SDK graph. Do not keep it in Application/global registry. Destroy invalidation clears H's weak slots; external SDK delegates can still independently retain Activity in today's raw product, so this is **no new process-custody leak**, not a claim that the entire current app is leak-free.

Unwired activation obligations remain startup issuer, product context access, L/V, pre-beginLaunch admission/root custody, six delegates/17-family effects, guarded INIT, raw NEW refusal and FIRST/UI/input migration. They remain under D274 atomic enablement. Nothing here authorizes a partial active build.

## 7. Direct O call classification and fresh product inventory

| Direct O.onLifecycleDiscontinuity call | Selected future classification |
| --- | --- |
| M1545 FOREGROUND_ENTER | H-mediated markInactive clear; remove old direct call |
| M1559 ACTIVITY_RESUME | H-mediated resume-preparation markInactive clear; remove old direct call |
| M1575 ACTIVITY_PAUSE | H-mediated markInactive clear; remove old direct call |
| M1591 BACKGROUND_ENTER | H-mediated markInactive clear, distinct from pause; remove old direct call |
| M1606 ACTIVITY_DESTROY | H-mediated permanent invalidate clear; remove old direct call |

Exactly five direct lifecycle calls. None is kept as a separate direct “safe pre-activation” exception. M2449 onSdkReinitialized is a different method/event and remains for later L integration review, not a sixth lifecycle-discontinuity call.

Fresh inventory fetched all 46 current main Kotlin files with no missing fetch; only bounded named-symbol/call-chain inspection outside the selected source areas. Definitions, tests and dormant helper references are separated from reachable product integration.

| Current surface | Count |
| --- | --- |
| X.dormantProduction product caller | 0 |
| H.ProcessOwner product construction | 0; X20 production lazy + X32 isolated factory are dormant source allocations, not Activity wiring |
| H attach / markActive / markInactive / invalidate product integration | 0 /0 /0 /0 |
| Startup issuer / enterInit product invocation | 0 /0 |
| KNApplication context/H/issuer use | 0 |
| Direct Activity delegate setters | 6, M4563–4568 |
| Legacy raw INIT / NEW | 1 /1, M4597 /4591 |
| Direct startWithTrip / startWithoutTrip | 0 /0 |
| Additional typed INIT expression / six-slot adapter | Existing dormant support only; not extra active raw path |
| begin/finishDormantCustodyAttachment and createDormantOriginalRootCustody | Definitions only, product callers0 |

## 8. Smallest useful dormant implementation contract

Choose a small SDK/Android-free **per-Activity custody facade**, suggested LegacyActivityHostCustody, rather than touching MainActivity now. It is useful because current helpers accept independent process/generation arguments and have no fixed original Activity-lifetime owner, and raw lifecycle has no authenticated clear/completion binding. It must reuse H, not copy H state, claim logic or poison handling.

Frozen boundaries for the one successor:
- Internal final class/private construction; explicit trusted creation from exact ProcessContext + original host/O, one attach on that context.hostOwner. Expose immutable context and generation for later exact custody consumers. MainActivity caller remains0. Tests use isolated context; production factory does not create new H.ProcessOwner/C/Pco/L.
- Retain only those fixed dependencies, weak original host/O and at most one opaque pending resume invocation identity. No phase/ready/admitted mirror, claim/root/request/V/SDK graph, registry, resolver, stored callback or cleanup-success cache.
- Authenticate original host and owner references on each event. No caller-supplied replacement generation/process. Foreign caller refusal leaves the rightful custody untouched and grants no authority to the caller. In product the original owner is exactly O_A; fake owner objects are allowed only for deterministic tests.
- Thin lifecycle methods delegate inactive and permanent clear to existing H, forwarding a **transient** trusted deterministic clear callback only after exact original-owner validation. In product that callback is the typed O.onLifecycleDiscontinuity above; never persist it. Mismatched callback owner must throw, not return Unit.
- Resume preparation revokes old invocation, H-clears ACTIVITY_RESUME and returns a token only after successful preparation. Successful completion checks exact custody/token/original identities, consumes token, then calls H.markActive with no external seam. Abandonment revokes only the matching token. All start/pause/stop/destroy events revoke the current resume token before their H transition. No public bare “activate anyway” path and no release-on-destroy method.
- A transient completion token is the only additional mutable orchestration fact. Example requiring it: resume R1 pauses in an external seam; onPause cuts H; R1 returns normally. Without original invocation invalidation H.markActive could reopen after that pause. H core need not change; the facade denies R1 completion. This is why the facade is more useful than four forwarding getters.
- Contract is serialized original Activity lane. Do not add Android/Looper, scheduler/thread creation or locks spanning framework/SDK callbacks. No inherited O monitor when entering H. The source-level facade cannot authenticate Android's main lane or prove the caller actually completed SDK work: the future adapter must check actual results and place completion as §4 specifies. A token or caller Boolean is not SDK evidence.
- No C/L/V operation, bridge redesign, SDK call, request admission, issuer, delegate/FIRST/INIT/NEW wiring. No existing core semantics changed. Product lifecycle source stays unchanged in that implementation slice.
- A facade factory cannot globally enforce one wrapper per arbitrary host without a registry; exactly-one publication is the future private onCreate slot's obligation. The facade ensures it attaches once per custody instance and has no reattach/replacement API. Tests must not overclaim global uniqueness.

This contract is ready for a bounded dormant implementation. Actual MainActivity lifecycle integration remains separately reviewed/authorized under the full atomic boundary.

## 9. Future deterministic test matrix — not run

| # | Required evidence in the future slice |
| --- | --- |
| 1 | One custody construction retains exactly one H generation across every method; no reattach path |
| 2 | Two original host/O custodies share the same context.hostOwner and have distinct H/O identities |
| 3 | Fresh custody H is INACTIVE; beginLaunch refused |
| 4 | Successful first resume preparation/completion activates only its original H |
| 5 | Successful pause clears exact O once after H inactive/claim retirement |
| 6 | Resume same H; old claim stale; fresh root/claim possible at H level only |
| 7 | Failed pause gives cleanup uncertainty; resume completion refuses |
| 8 | Destroy INVALIDATED; reactivation denied; no release masking |
| 9 | Destroy after pause poison stays INVALIDATED; successful final receipt does not reopen |
| 10 | Foreign host/owner or other custody token cannot activate or mutate A |
| 11 | Facade never constructs ProcessOwner; exact supplied context.hostOwner used |
| 12 | Repeated resume keeps same H, no replacement after refusal |
| 13 | Structural no strong host/O fields, stored lambdas or process registry; deterministic weak-detach checks, no GC timing |
| 14 | Clear receives exact original O; mismatch cannot normal-return a fake receipt |
| 15 | Callback throw including partial mutation remains fail-closed; no direct repair invocation |
| 16 | C UNKNOWN/diagnostics unchanged; no L/V/vendor effect, new SDK dependency or product caller |
| 17 | Start/stop each has one corresponding clear; later success cannot erase prior failure; second clear failure poisons |
| 18 | Simulated super/SDK/map/bridge failure abandons original resume; no activation or SDK execution in tests |
| 19 | R1 preparation → pause/stop/destroy or R2 → late R1 completion denied; stale abandonment does not cancel R2 |
| 20 | Duplicate completion cannot activate twice; completion token retains no host/O graph |
| 21 | Destroy missing/throwing owner leaves D with unknown receipt; duplicate destroy does not clear twice |
| 22 | Inherited O lock/invalid calling context cannot perform H transition; no external work inside deterministic clear |

Use existing HT as inherited regression evidence, not copied state-machine tests. Fake trace may inspect H state before the fake O clear and count exact mutation calls. Actual Android chronology/vendor completion is a future adapter obligation; no fake test is labeled device evidence. No global clean issuer call in tests.

## 10. Preservation, documentation and sole successor

D275 process context CLOSED bounded after D276; D272 issuer CLOSED bounded; D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO. Strict one-escape remains insufficient for final V1.

D277 changes this audit plus newest prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md only. Existing history preserved. Source/test/Gradle/Manifest/workflow changes0. Tests/build/CI run or rerun/vendor/native/provider/device/emulator execution0. Existing test source inspection is not new test execution/PASS. No successor implementation started.

Exactly one NEXT EXACT TASK:

**GPT-6 Sol / Medium — DORMANT PER-ACTIVITY ORIGINAL HOST CUSTODY / CANONICAL PROCESS-CONTEXT H BINDING CORE + DETERMINISTIC TESTS ONLY**

Scope is §8 and deterministic obligations §9 only, one new dormant facade source and focused tests plus minimal provenance docs. No MainActivity/KNApplication/product lifecycle wiring or L/V/full activation bundled. STOP.
