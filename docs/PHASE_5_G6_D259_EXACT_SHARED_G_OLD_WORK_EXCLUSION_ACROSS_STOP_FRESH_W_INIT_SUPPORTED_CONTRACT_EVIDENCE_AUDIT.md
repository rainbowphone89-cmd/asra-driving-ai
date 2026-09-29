# PHASE 5 G6 D259 — Exact shared-G old-work exclusion across stop → fresh-W INIT

## 1. Decision and scope

**Contract verdict C / NOT SUPPORTED. D258 same-G candidate REJECTED for technical approval. NEW remains BLOCKED; INIT remains D252 READY bounded. Direct implementation blocker YES; smaller prerequisite YES.**

Starting remote main: `1e03844a27ffeef9bdeb66df273dbf9f0b56f669`, verified before inspection and documentation. Required MASTER → PHASE → current handoff → D258 reading order was followed. Only relevant D256 request/terminal and D257 retained-dialog/error evidence was reused. No later/branch/unreachable D259 was searched or reused.

The decision concerns the exact public supported contract required to exclude **all pre-stop work from later effects on the same G**. It is not a claim that every stale callback necessarily executes, that no local guard exists, or that an undisclosed vendor contract cannot exist. Examined pinned implementation permits stale authority effects, while the examined public surface/documentation supplies no covering completion boundary. This is stronger than merely failing to find an API name.

D258's individually supported stop, fresh W construction and INIT remain individually supported. Their proposed same-G composition is not approved. Its conditional semantic delta, production C issuance and FIRST/lifecycle limits are not solved here. No fresh-G discovery, alternative implementation, process-restart design or downstream task was started.

## 2. Exact bytes and evidence provenance

| Item | Revalidated evidence |
| --- | --- |
| Coordinate | com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02 |
| Actual artifact | knsdk_ui-1.12.8-hotfix02.aar |
| Local input | /workspace/scratch/9c3e580a576b/knsdk_ui-1.12.8-hotfix02.aar |
| Independently measured length | **31,732,161 bytes** |
| Recalculated SHA-256 | **685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f** |
| Expected SHA-256 | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f |
| Result | **MATCH**, before this task's static inspection |
| Static index validity | AAR classes.jar bytes equal the existing d256-static/classes.jar input |
| Acquisition claim | Existing exact artifact reused; no new successful download claimed |

D255 provenance remains historical provenance; its failed direct download is not relabelled success. No version substitution, APK extraction or runtime experiment. Exact PCs below are offsets within the named method in the hashed artifact, not source line numbers. Abbreviated classes use com.kakaomobility.knsdk; W = KNNaviView and G = concrete KNDriveGuidance.

Official Android sources consulted:
- S1: https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNGuidance.html
- S2: https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNDriveGuidance.html
- S3: https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html

Live documentation corroborates public operation semantics, not immutable pinned implementation. S1 documents stopping guidance/voice without moving to safety guidance; it does not document a transitive callback drain. S2's route cancellation surface is not a promise of all-old-work exclusion. S3 describes SDK release without an exact completion/join receipt for these private continuations. Official searches and scoped public signatures were checked; no stopAndJoin/awaitStopped/drain/epoch-invalidation contract satisfying the required boundary was identified. Internal helpers, mangled accessors and JVM visibility alone are not public supported guarantees.

## 3. Exact stop submission, actor and cleanup

Concrete KNDriveGuidance.stop(): ()V constructs KNDriveGuidance$s(G)@0–5, calls z/r0.a@8 and returns@11. Base KNGuidance.stop is a no-op; concrete identity matters.

z/r0.a uses the guidance dispatcher, constructs a coroutine scope and named operation, launches r0$a@43, discards Job@46, returns@47. r0$a uses withContext@70. The dispatcher factory y/a$a$c creates Executors.newSingleThreadExecutor@0 and converts it to a coroutine dispatcher@9.

Crucially, r0$a$a creates a **per-submission actor** q0@106 and local CompletableDeferred@118; sends s0@158, awaits that Deferred@185, then closes that local channel@202. This is internal completion of that submitted function, not an app-visible receipt or a global all-producers drain. s0 holds a work type, Function0 and Deferred, not a G epoch/trip token. q0 invokes Function0@133 and completes its Deferred@152, with no stale G/trip/generation predicate. The shown body does not turn every exceptional invocation into a successful completion receipt.

The shared executor serializes dispatcher execution; that does not prove transitive completion across suspensions, independently posted Handler/network callbacks or retained UI listeners. No claim that already-enqueued FIFO work arbitrarily reorders is needed: delayed producers can submit new actor operations after the restart.

KNDriveGuidance$s.invoke:
1. Read state@4; already Init comparison@12 branches to return@175.
2. Otherwise setGuideStateWithRemoveSimulGuidance(Init)@20. Its helper writes KNGuidance.u@15; no generation increment.
3. Stop shared GPS updates for G@39.
4. Conditional route logging@55; initGuideWithRouteContainer(G,null,false)@65.
5. G.setTrip(null)@72.
6. Sound stopAllSound@78, with a local Exception catch for that sound block.
7. Optional GPS/simulation cleanup, reset routeRequested@139 and routeLockedWithError@146.
8. Invoke certification None work with callback h@172; Unit@175, return@178.

The null route-container path cancels/clears guidance timers and guidance structures, clears route container/current route/match fields@2188–2204, clears current trip.curRoute@2236 and trip.guidance@2253, clears more timers/flags and stops logging/CITS work. It does not clear Wold.guidance, revoke n2/e or enumerate the retained private W callbacks. Certification callback h checks current G.Init@20 before connection work@40: a real state guard, not an epoch or a joined transitive completion. Its timing is not assumed synchronous or asynchronous.

| Event | Proven meaning | Why it is not full exclusion |
| --- | --- | --- |
| Public stop returned | Submission wrapper returned Unit | Job/Deferred not returned to app |
| Stop function body completed | This invocation's synchronous body returned; local actor may signal internal completion | Separate producers/listeners and follow-up callbacks not joined |
| G state became Init | Early state write inside non-Init stop branch | Precedes GPS, route/trip, sound and remaining cleanup |
| All pre-stop G-affecting work excluded | Required boundary | No supported issuance/observation established |

Thus even internal body completion is not event four. guideState Init is neither a generation change nor an operation invalidation certificate.

## 4. Required old-work families and exact guard limits

| Family | Pinned/inherited effect path | Actual guards and remaining gap |
| --- | --- | --- |
| A — old n2/e | Captures Wold/Told; error invokes W error handling; success reads Wold.G/options then startWithTrip(Told) | No pre-start current-trip/state/epoch comparison; same stored G remains reachable |
| B — old W$g$a | Retained route-option result writes Wold options and invokes W reroute helper | W helper checks concrete guidance type, not old/new trip or generation; stale options can reach current G |
| C — old c/e/g/o listeners | Restore/change Wold options; reroute or via rollback helper depending listener/branch | Branch/type/null guards exist, but no old/new operation rejection; rollback can target shared G's current trip |
| D — old retries | Captured trip route request can allocate a fresh n2/e, or branch uses current G.trip/config and reroute | Error/config/null conditions are not epoch guards; no complete stale-operation exclusion |
| E — old KNTrip work | Request pool/network/coroutine/Retrofit callbacks, cache delivery and Handler post | Local cancellation/retry checks and pool cleanup do not establish stop-linked transitive join |
| F — old guidance actor work | Start/reroute/stop functions and route-result follow-ups submitted through r0 | Some route-result trip guards exist; actor messages have no epoch and submissions do not establish all-producer drain |

**Covered by a supported full no-later-effect boundary: none of A–F. Uncovered as whole families: A–F.** Local guarded subpaths below remain acknowledged; “uncovered” does not mean every individual branch always mutates G.

### A. Old n2/e and old start

n2/e constructor stores Wold@4 and Told@8. Error branch calls W.access$handleError(W,Told,error)@23. Success writes W.curTrip=Told@39, reads W.getGuidance@45, pushes Told@49, reads priority@57 and avoid@64, calls G.startWithTrip@69, then sets view DriveNormal@78. No comparison with current G.trip, G state or generation precedes that call.

Concrete startWithTrip constructs KNDriveGuidance$r(Told,G,Pold,Aold)@15, submits r0@18, returns@21. r.a's equality test@18 returns@466 when captured trip equals current G.trip. **This is a same-trip duplicate shortcut; it does not reject a different stale Told.** With current Tnew differing, the body clears prior route state, assigns G.trip=captured Told@259, sets Told.guidance=G@277, sets OnRouteGuide@286, resets routeRequested@293, then submits routeWithPriority@340 with captured options.

The resulting guidance.g route-result actor checks current G.trip against its captured trip@21 and returns on mismatch. That protects some obsolete route results. It cannot undo the old start's earlier G.trip/state replacement; if old start has installed Told, its Told result can pass. It is not a no-reuse epoch guard or an all-families receipt.

Required ordering, evaluated without a device trace:
old NEW submitted → stop → G.Init → fresh W INIT submitted → old n2/e delivered → old same-G start(Told).
No examined exact guard forbids it. Even granting the stronger favorable ordering that fresh INIT's start body already installed Tnew before the old result arrives, old start sees a different trip and proceeds. Authority replacement happens before its eventual route result. No queue reordering assumption is necessary.

### B/C. Old reroute and rollback

W.b reads stored guidance@1/11, checks KNDriveGuidance, reads W.k0/l0@26/30 and calls reRouteWithPriority@35. No expected-trip predicate. W$g$a writes options@41/48/58/65 and calls access$reRouteWithRouteOption@80.

reRouteWithPriority captures G/options in $q, submits r0 and returns. $q requires a current route; internal reroute also checks routeRequested/current route/match. These can make a call a no-op immediately in Init. Once fresh guidance has a route/match, they do not reject an old closure. The request uses **current G.trip**@204/209 with stale supplied options, and its $p result callback captures that current trip.

The result actor guidance.f writes routeRequested=false@6 **before** its current-trip equality guard@29. It then rejects a mismatching trip or processes the matching result. If an old closure requested a route on Tnew, its captured trip is Tnew and this guard can pass. The guard is valuable but does not classify the producer as pre-stop work.

Inherited D257 mappings are preserved: c/e restore options and choose W.d for active via rollback or W.b otherwise; g changes avoid/RoadEvent and reroutes; o restores and invokes W.d, then dismisses. W.d's active-via branch looks up KNSDK.sharedGuidance@13 and current trip@22; with trip/vias present it can remove/add a via@163/191/220 before resetting local rollback fields. No Told/Tnew comparison. This is static inspection only; no waypoint operation was executed. Not every listener is described as unconditionally rerouting.

Stop's examined cleanup does not dismiss the relevant W dialogs, clear their retained listener references or install stale-generation rejection in their bodies. D257's existing retention evidence is reused, not re-audited. Detach/Activity destruction is not promoted to a KNSDK callback join.

### D/E. Retry, request and Handler stages

W retry overloads a/b/c(W,error,trip,dialog,int) check ordinary arguments/config/error code. Their captured-trip branches set route config, allocate n2/e and call routeWithPriority (a@62/79/85; b/c@58/75/81). Other branches access current G.trip/config and call W.b. None supplies a cross-stop epoch check.

Relevant D256 §§10–11 evidence remains bounded:
- request-pool key is String.valueOf(avoid), not a unique guidance-operation epoch;
- cache path releases pool entry@540 before mainHandler.post@564;
- KNTrip$c releases@20 before post@45;
- request coroutine launch discards Job;
- Retrofit failure handling checks isCanceled and retry count; no link from this stop to cancellation/join of the exact original W continuation is established;
- callback multiplicity/external/native completion remains unresolved where previously unresolved.

Network callback completion, pool release, Handler post success, Handler callback execution, actor submission, actor execution and follow-up submission are different events. Pool removal occurs before delivery. A posted callback can still create n2/e effects/actor work. No stop-linked remove-all-callbacks/drain of these exact producers is demonstrated. This does not assert that network cancellation APIs are universally absent.

### F. Actor order and operation identity

Old start/reroute/stop operations can be submitted by still-live old producers; queued/suspended/follow-up work has no cross-session epoch token in the examined r0/s0/q0 path. Shared-executor ordering is not a public all-old-work completion receipt. An old stop body that later executes while G is active checks only whether G is Init and can clear current guidance; its identity is not tied to Told. This is conditional reachability, not an assertion that every pre-enqueued stop overtakes fresh INIT.

The exact local checks are: same-trip duplicate shortcut in start; current-trip equality in route-result g/f; state check in stop/certification h; route/match/routeRequested checks in reroute. No supported G generation/sequence/cancellation token spanning A–F was identified in the relevant pinned path. No internal name or local Deferred is relabelled as such a token.

## 5. Supported completion surface and release limit

The scoped public surface of W, KNGuidance, KNDriveGuidance, KNBaseSDK/KNSDK and KNTrip, together with S1–S3, does not expose the required transitive old-work completion receipt. stop, cancelRoute and release are real operations; their existence does not supply identity/scope/issuance/lifetime/no-later-effect guarantees.

Narrow KNSDKRelease inspection: calls shared G.stop@91, releases sound@113, submits G.dealloc@126, clears cached guidance references@132/136 and manager@144, discards several cleanup coroutine Jobs, cancels/purges GPS timers and sets SDK NotInitialized@696 before returning@699. Drive dealloc itself submits $j through r0; base cleanup clears delegates, route/guidance fields and timers. No exact private W callback/request/Handler transitive join is established.

Clearing the manager's cached G reference does not prove destruction of externally retained W/G references. Release does not recreate a G in this body. Officially supported same-G in-process release/re-init reuse with this exclusion guarantee was not established. Release is therefore not a compatible automatic receipt for the D258 same-G candidate. No release/re-init alternative was designed or investigated beyond this narrow question.

Neither guidance ended, FIRST/history, H/O, proxy/delegate replacement, Wnew creation, view detach, Activity destruction, fixed delay/timeout nor a C marker supplies the missing contract. No app marker or sleep is proposed.

## 6. Acceptance-rule disposition

| Required condition | Disposition |
| --- | --- |
| 1. Public supported exclusion contract | Not present in examined surface/docs |
| 2. Exact same G identity | Candidate uses same G, but no covering exclusion identity |
| 3. All pre-stop families | A–F not covered as complete families |
| 4. Already queued/posted/created work | No global invalidation/join established |
| 5. No later start/reroute/trip/state effect | Positive stale-start and stale-reroute paths remain |
| 6. Supported app observation | No qualifying completion event/token |
| 7. Exact issuance | None established |
| 8. Boundary before fresh INIT | No supported safe restart point |
| 9. No timeout/state/marker substitution | Enforced; none accepted |
| 10. No single-queue overclaim | Enforced; per-operation actor completion distinguished |

**C / NOT SUPPORTED** is the overall contract result. Local implementation guards do not make this a CONDITIONAL supported issuance boundary: they have no app-observable cross-stop issuance and do not cover the required effect interval. D258 candidate is **REJECTED for technical approval**, rather than retained as an approvable conditional recipe. A later genuinely new supported contract could change the evidence, but no such contract is invented here.

## 8. Preserved state and change accounting

NEW BLOCKED; INIT D252 READY bounded. Direct implementation blocker YES; smaller prerequisite YES. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle changes=0. Test/build/compile/CI/vendor/native/device executions=0. Static inspection and official-document research only. No production wiring, C/FIRST/proxy/core changes, runtime navigation, provider/Fuel/AWS/secret access, waypoint mutation or Kakao contact. No fresh-G exploration was performed.

Exactly four docs-only changes: this new D259 audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing document histories are preserved byte-for-byte with latest prefixes inserted after their titles. No AAR/disassembly is committed. Commit uses [skip ci]; commit SHA and verified remote main are reported separately.

## 9. Exactly one NEXT EXACT TASK

**EXACT INDEPENDENT GUIDANCE IDENTITY / SUPPORTED FRESH-G AND OLD-WORK EFFECT ISOLATION CONTRACT EVIDENCE ONLY**

Determine only whether the exact supported SDK can provide an independently identified guidance instance whose navigation authority effects are isolated from retained work targeting the old G, sufficient to preserve the exact new destination/trip/options intent. Require public support and exact identity/effect-isolation evidence, including shared/native-resource limits; constructor visibility or a fresh sharedGuidance lookup alone is not proof.

This is the smallest next architecture evidence prerequisite after rejection of same-G reuse. It does not presume fresh-G support, select a release/process-restart recipe, authorize implementation, or reopen the broad alternative search. C issuance, lifecycle/FIRST and semantic approval are not parallel NEXT tasks.

Selected, **NOT STARTED**. STOP.
