# Phase 5 G6 — D-125 real B-only factory bridge shape / evidence audit

Date: 2026-09-24. Guarded remote main: `fc992c28fb456b39fee4ed48af764c4f857ef43a`.
**DESIGN / EVIDENCE AUDIT COMPLETE — documentation only; implementation, execution and authorization NOT performed.**

## 1. Verdict and one successor

No concrete D-124/D-123 blocker beyond the missing real-bridge integration shape was found. Existing runtime-accessible G4 calls and unbound UI initialization state are explicit future integration constraints, not newly discovered defects in the disabled fake adapter.

Select **A: structurally dormant real B-only factory bridge plus its inseparable experiment-wide once gate**, with offline/fake tests and ZERO runtime entry. Include only the neutral operation extraction and readiness boundary needed by this bridge. Do not implement authorization, experimental host, initialization/lifecycle wiring, G4 control, UI dispatch or a generic SDK service framework in that slice. Implementation can precede real-call authorization precisely because ordinary construction has no permit issuer or runtime caller. A post-implementation **GPT-6 Astra audit is required before any authorization**; that review is a later gate, not a second active task.

Gate-only B would be unbound to the exact final invocation turn; another neutral-only prerequisite C would split the core/real-label/consume invariant without an identified independent blocker. D is premature because no reviewed executable bridge exists. Next A does not establish an executable experimental session: later controlled wiring, G4 exclusion and executable provenance remain prerequisites to authorization.

## 2. Evidence and exact scope

Read MASTER and PHASE PLAN v1.5, CURRENT_HANDOFF, D-124, D-114/D-123, D-121, D-111/D-113/D-093 source and provenance, owner/profile/operation/mailbox, KNApplication/MainActivity, D-092 SDK evidence, Fuel contract, TEST_STATUS and DECISIONS. Fresh current-main scan covered all 25 main Kotlin files: three actual `makeTripWithStart` expressions, all in MainActivity; no product caller of BOnlyDisabledAdapter. Return labels are not extra call sites.

| Guarded source anchor | Observed behavior |
|---|---|
| KNApplication.kt, onCreate | `KNSDK.install(this, "$filesDir/knsdk")`; install is not initialize-success evidence |
| MainActivity.kt, initializeKakaoNavigationSdk, lines 1073–1110 vicinity | Permission/key checks, singleton initializeWithAppKey; completion is transported to UI; error-null sets sdkInitialized=true, calls observation.onSdkReinitialized(), then attachNavigationViewSafely() |
| MainActivity.kt, sdkInitialized | Private Activity Boolean; neither exact B authority nor a process readiness capability |
| MainActivity.kt, onStart/onResume/onPause/onStop/onDestroy | Existing event/lifecycle transport; future readiness must participate in these invalidations |
| MainActivity.kt, runG4KnsdkPoiProbe, lines 657 onward; button at 356 | UI-reachable provider/probe path; factories at 725 and 761, including chained second callback path; not the new bridge |
| MainActivity.kt, ordinary navigation launch, factory at 3171 | Worker Thread factory then ordinary pending-trip/route handling; also outside the proposed bridge |
| MainActivity.kt, readActiveGuidanceObservation | Existing A observation transports exact local guidance.trip reference to owner; its reads are not permission to read candidate B |
| ActiveGuidanceSnapshot.kt, LiveLease/BProfile/BOperation | Owner retains private exact A reference, exact handles/records, lineage/event/deadline and per-profile consumption |
| startBOnlyFakeOperation / reconcile / drain | Installed operation before invoke, last clock seam followed by owns checks, normal-return gate, targeted exception/retirement; must preserve |
| BOnlyFakeOperation.kt | D-117 atomic Empty/Reserved/Closed, first-response CAS and absorbing payload-free closure; ingress does not take owner monitor |
| BOnlyDisabledAdapter.kt | Ordinary no-op/NONE stage binding; String-only stages, checked new O/D, fresh mutable empty vias, null csId; final owner turn |

No source/test/build/device/provider/AWS/secrets/quota work was performed. Static download and class-file parsing loaded no SDK classes. No new test PASS is claimed.

### Pinned and official SDK evidence

Fresh download command reported 31,732,161 bytes and SHA-256
`685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`
for `knsdk_ui:1.12.8-hotfix02` from the public Kakao repository. The subsequent scratch copy was truncated and could not be opened as a complete ZIP; it is not retained as a validated complete AAR. The intact local classes.jar entry was separately decompressed, length/CRC checked and parsed: 4,672,451 bytes, SHA-256
`c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`.
This separates download-command evidence from independently inspected class bytes. D-114's shorter printed AAR hash is a documentary transcription discrepancy; it is not evidence of SDK drift.

Fresh class-file inspection establishes KNSDK extends KNBaseSDK and exposes static final INSTANCE; inherited final makeTripWithStart has JVM descriptor (KNPOI, KNPOI, List, String, Function2) -> void. KNTrip has getStart/getGoal/getVias. JVM public constructors do not establish a separately initialized supported application instance: choose the application's existing **KNSDK singleton access**, not injected/new KNBaseSDK or new KNSDK. Getter existence does not establish safe getter context or lifetime.

Official pages checked 2026-09-24:
- [KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html): initialized use and nullable completion signature; start/goal, nullable mutable vias and nullable csId.
- [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html): properties exist; no applicable safe cross-thread/post-callback lifetime contract established.
- [Android tutorial](https://developers.kakaomobility.com/tutorials/and_01): Thread example is not a normative invocation-thread mandate.

D-114's pinned wrapper/main-looper posting observation remains historical static body evidence, not freshly re-decompiled here. Universal invocation-thread requirement, universal callback-thread guarantee, callback completion, candidate getter affinity and post-callback semantic lifetime remain UNKNOWN. Do not import guidance/iOS/other-release rules. Callback synchrony and throw defenses remain required.

## 3. Concrete future files and boundaries

All source names below are **proposed, not present/implemented by D-125**. Base directory: app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/.

| File/type | Narrow responsibility and methods |
|---|---|
| ActiveGuidanceSnapshot.kt, existing observation owner | Private shared start/reconcile/retire core; typed `startBOnlyRealOperation(exactProfileHandle, exactProfileRecord, exactParentHandle, exactParentRecord, readSdk, preparedGraph, readiness, bridge)` and typed real drain. No public active-reference getter. Fake entry remains compatibility wrapper |
| BOnlyOperationCore.kt (new) | Immutable BOnlyCallbackFacts(errorPresent, tripPresent, activeTripAlias, contextApproved), neutral first-response mailbox/disposition and private operation phase mechanics. No SDK reference |
| BOnlyFakeOperation.kt (existing) | Preserve fake public/internal API and FAKE_STATE_MACHINE_ONLY evidence by conversion/wrapping; no fake success label for real result |
| BOnlyDisabledAdapter.kt (existing) | Keep ordinary String-only/no-op/NONE construction; share only private/package-internal checked graph construction as needed, never export graph via test stage |
| BOnlyRealFactoryBridge.kt (new) | Private constructor; ordinary `createDormant(owner)`; typed `attempt(exactProfileHandle, exactProfileRecord, exactParentHandle, exactParentRecord, readSdk, readiness)`; checked graph then owner entry. Production terminal method invokes exactly `KNSDK.makeTripWithStart(graph.origin, graph.destination, graph.vias, graph.csId, reducer)`. Sanitized BOnlyRealOperationResult; no candidate getter/result |
| BOnlyExperimentGate.kt (new) | One process-shared production instance, exact experiment binding, fixed atomic consume/revoke; no ordinary arm/reset/import API |
| BOnlySdkReadiness.kt (new) | Private-constructor capability and controller protocol bound to process/init attempt/lifecycle attachment. Ordinary registry remains unavailable with NO installed lifecycle/init producer |
| Existing O/D helper files | Reuse exact D-113 O and D-093 D mechanics; change only if needed to share checked construction, no recipe change |
| KNApplication.kt / MainActivity.kt | **No changes in next A.** Later separately reviewed transport/control wiring only; never B authority owner |

Do not add a generic service locator, mode switch, SDK-instance abstraction, routing coordinator or DI container. Production singleton receiver is fixed; a test fake invoker belongs to an isolated test construction path with no route into the real receiver or production gate. Tests cannot mint a capability accepted by ordinary real construction.

Compare operation alternatives: (1) reinterpret existing fake operation with a mode Boolean — rejected for fake/real evidence confusion; (2) copy a second FSM — rejected for divergence in D-117/normal-return/retirement; (3) extract the narrow neutral core and preserve distinct typed fake/real entry/results — **selected**. Handle/record matching and real/fake operation-kind binding remain private owner checks. Sharing a mailbox does not let fake facts finish a real operation. Do not merely rename evidence to claim SDK coverage.

## 4. SDK readiness authority

Separate three facts: installation; successful exact initialization attempt; currently valid lifecycle attachment. Existing sdkInitialized is insufficient for any of the latter binding decisions.

Compare owner-issued readiness versus process controller: the observation owner has exact A/profile authority but does not own SDK initialization. Select **process-owned SDK initialization evidence plus an exact owner/lifecycle-bound readiness capability checked inside owner turn**. MainActivity transports actual initialization/lifecycle events only.

Proposed capability privately binds process epoch, exact initialization attempt token, successful initialization generation, exact foreground attachment token and exact observation-owner identity. No lazy initialization in the bridge and no initializeWithAppKey between final validation and factory entry. No public constructors, `sdkReady=true`, caller generation, copied DTO or mutable Boolean. Bridge possession is not authority.

For later wiring (not next A): a trusted narrow transport wraps the application's existing initializeWithAppKey completion, captures its attempt token before invocation, and privately reduces only actual error-null completion to an init-success event. No callable `markReady(Boolean)` or caller-reported success path. Begin-init revokes old evidence before the SDK attempt; a delayed old completion cannot revive it. Main transport processes the exact completion, existing owner SDK-reinit invalidation, and matching lifecycle state before capability issuance. Install alone and view attachment alone never issue readiness. This does not require a second SDK instance or an extra initialization call.

| Event | Required readiness/gate behavior |
|---|---|
| New initialization attempt, reinitialization, failure or ambiguous completion | Revoke old capability immediately; invalidate init evidence as appropriate; retire operation; gate terminally close/no refund |
| Pause/stop/destroy or attachment replacement; lifecycle discontinuity | Revoke foreground capability, retire operation and close experiment; old cap never returns |
| Start/resume | Does not revive old cap or gate. Matching retained successful init evidence may support a NEW trusted attachment cap after lifecycle transport; never infer it from sdkInitialized |
| SDK reinitialized | New init epoch required; owner lease/profile invalidation precedes any fresh bound cap |
| Process restart | Registry unavailable, no remembered approval/replay/auto-arm; new process is not a new chance |
| Unknown provenance or missing producer | Reject before gate consumption/call |

Retaining init-success evidence across foreground changes is distinct from retaining the invalidated foreground capability. An old experiment remains closed even if ordinary SDK operation later resumes. All production issuance/invalidation executes on main before the final turn; off-main init completion may queue only reduced initialization facts and its private attempt token, followed by main-side stale checks. Kotlin internal visibility is an admitted-module design boundary, not hostile reflection/process security.

Next A implements the unavailable production boundary and isolated state-machine tests. It installs **no initialization-success issuer** in the app; production readiness cannot become available. Later wiring must prove this exact protocol before authorization.

## 5. Graph, context, exact owner and final seam

Select **Android main-thread invocation as ASRA policy**, not a Kakao documented requirement and not proof of SDK safety. Future diagnostic host must already be on main BEFORE calling attempt. Wrong context rejects with zero calls; bridge never auto-posts a final-validated call. Main Looper is one predicate, never authority. Existing ordinary worker invocation is unchanged.

Construct one private attempt graph from exact immutable profile scalars: new checked O/position using D-113; new checked D using D-093; new empty MutableList; null csId. Reject unsupported DEFAULT/CURRENT_LIVE/station-required profiles. No S. No result/diagnostic/stage callback exposes O/D/position/list/graph. Preserve all six stage orderings and fixed ordinary no-op/NONE seams. Do not rebuild/clone after final owner validation.

Exact execution order:

1. Already-main contextual admission; initial profile policy/lineage checks and complete checked graph preparation.
2. Enter existing owner monitor. Match owner, private live lease, exact retained parent/profile handles AND record instances, event/generation, exclusive current operation, unconsumed profile, readiness binding and experiment identity. Scalars alone are insufficient.
3. Install exact real operation, mailbox and captured-A reducer before any possible SDK entry. Preallocate callback/terminal gate state; bind deadline and private op token. Arrange the timeout on a fixed scheduler before the final clock/checks; scheduling rejection aborts before consumption. Any scheduling seam is followed by final owner revalidation. Capture A from the matched LiveLease.tripReference, never a newer callback-time observation.
4. Perform existing final external clock sample and its rollback/deadline rules, then repeat exact ownership/readiness/context checks after all admitted reentrant seams. Strict deadline: now must be before deadline; equality rejects.
5. Consume shared exact experiment gate by a concrete non-overridable atomic CAS. No listener, hook, disk/network access, clock read, user callback, suspend or queue in consume. Failed CAS retires only this operation with zero SDK calls.
6. Fixed local exact-operation/readiness checks if needed, mark ISSUING/invocationConsumed, and immediately enter fixed KNSDK factory on the SAME graph. No logging, allocation hook, user-controlled executor, graph mutation/reconstruction or post between final checks and real call. If an unexpected local failure occurs after CAS, budget stays consumed even if SDK entry was not reached.
7. On normal return only, mark AWAITING_CALLBACK and reconcile provisional facts; on exception terminally retire/drop provisional facts, zero retry. No owner latch/join/await.

The clock seam stays before consumption; reentrant lifecycle events there must fail final checks. Owner lock serializes observer authority; main confines production readiness transitions. Neither these choices nor CAS prove SDK atomicity. Fatal/uncertain exit also cannot refund or reopen the process gate.

## 6. Active A identity and real callback

The call-attempt reducer privately captures the exact owner-held A reference, not the B profile/graph/result. Candidate comparison is top-level `candidate != null && candidate === capturedA`. No getter, equals/hashCode, identity logging or nested SDK read. An event replacing A retires the operation; callback cannot switch comparison to the replacement or publish positive evidence.

**No callback candidate KNTrip or KNError retention is required or allowed.** The preexisting active-A reference is a narrowly bounded private comparator input, not a newly retained candidate. Clear the comparator binding on retirement; an already-running callback may have read the old binding locally, but CLOSED and owner checks still prevent publication. Clearing/removing that input never substitutes a newer A. A callback lacking a valid comparator is stale, not a non-alias success.

Within raw callback extent, do only: error!=null; trip!=null; reference identity against exact captured A; observed main-context predicate; construct immutable four-Boolean BOnlyCallbackFacts; reserve in the neutral mailbox; schedule neutral drain. Do not read error code/message/toString or any candidate start/goal/vias/config/remain/route property. No raw object in field, AtomicReference, DTO, Handler/coroutine/UI closure, log or queue. An AtomicReference used to clear the PRIVATE PREEXISTING A comparator binding must never store callback candidate B.

Callback ingress never acquires the owner monitor and never waits. First CAS wins; duplicate/late facts drop; retirement atomically replaces any payload with absorbing CLOSED. No reopen when a callback loses the race. Unknown callback context is reduced in place to contextApproved=false and fails closed; never move raw trip to main. Synchronous callback may reserve only provisional facts; callback-then-throw cannot produce success.

| Callback presence | Outcome before alias/context qualification |
|---|---|
| error absent, trip present | Candidate only |
| error present, trip absent | FACTORY_ERROR |
| error present, trip present | ERROR_WITH_TRIP, fail closed |
| both absent | MALFORMED_NULL_RESPONSE |
| Candidate aliases captured A | Reject, no positive evidence |
| Candidate context unapproved | Reject, no positive evidence |

A separate fixed main Handler scheduler queues ONLY an opaque op token (or immutable facts plus token), never raw SDK arguments/reducer input. Use a neutral helper outside the raw-argument closure so compiler/lambda capture cannot accidentally retain trip/error. Ingress returns independently. On main, drain takes owner monitor and repeats exact operation/profile/parent/event/readiness, normal-return, monotonic-clock and strict deadline checks. It publishes only sanitized real diagnostic status. A preinstalled timeout uses the same op token and closes at deadline; scheduling failure retires/marks uncertainty with no retry, no positive fallback. On callback-side drain-post rejection, ingress closes the mailbox and sets only a neutral sticky scheduling-failure flag without acquiring owner; the already-arranged timeout or next owner turn performs targeted terminal cleanup. No positive result can escape a CLOSED mailbox. Timer/drain handlers cannot advance B route, V or guidance. Stale token cleanup must not retire a newer operation.

Maximum later diagnostic claim: **B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY**, only after normal return, non-error trip presence, non-alias to exact captured A, approved observed context and current owner/deadline reconciliation. It does not prove usable B, semantic/nested independence, factory acceptance for planning, SAME_CONTEXT, getter lifetime, routeability, atomicity or Fuel readiness.

## 7. One total gate and existing callers

**Selected scope B: one makeTripWithStart invocation across the entire authorized app experiment interval, INCLUDING historical/ordinary factory paths.** The interval begins only after initial A setup is complete and all existing factory/provider continuations are quiescent, immediately before explicit authorized arm; it ends terminally on completion/failure/invalidation. Initial A creation BEFORE that interval is explicitly outside the counted experiment. This is not a claim of one call across the process's entire setup history. No second invocation in the interval is allowed through any seam.

Gate state is process-global, never Activity/bridge/profile-local:
- UNAVAILABLE on startup, no ordinary production arming entry.
- ARMED for one private exact experiment permit, binding process, bridge policy/version, reviewed source commit, APK/build identity, SDK version/hash, app version/code, environment, owner/init/lifecycle/profile context. Exact profile is selected at arm; changed profile cannot inherit it.
- CONSUMED or terminal CLOSED(reason, including uncertain/revoked); both irreversible for that authorization.

One CAS ARMED(exact permit) -> CONSUMED is the consumption point. Every bridge instance uses the SAME production gate. Concurrent competing profiles cannot obtain a second allowance; mismatched exact binding rejects, one eligible attempt may consume. Activity recreation revokes readiness/experiment but does not recreate the gate/budget. No refund for return, error, no callback, throw, timeout, post-CAS local failure, supersession, lifecycle change or uncertain entry.

Compare restart mechanisms: per-instance flag is insufficient; durable consumed storage adds crash/I/O complexity and is not needed while restart is always unavailable and there is no permit replay/import; a build-bound permit alone can be replayed unless issuer is controlled. Select **process-wide unavailable-by-default gate + private exact single-session permit with NO app rearm/replay path**. Restart destroys current session and denies all attempts; a future separately reviewed new authorization is required, never a reset button or fresh-process auto-arm. If later permit persistence/import is introduced, durable anti-replay/crash ordering becomes a separate prerequisite; this design does not claim to solve that unimplemented feature. Next A supplies NO production permit issuer. Test gates/permits live in a distinct fixture realm and cannot reach production SDK invocation.

### Mandatory later exclusion before any real interval

Current MainActivity DOES NOT enforce scope B; dormant A implementation alone must not claim it does. Minimum later control is one experimental-session exclusion guard shared with the gate:
- Reject G4 probe at its entry before provider work.
- Guard BOTH actual G4 factory expressions, including delayed second-stage callbacks; button disabling alone is insufficient.
- Guard ordinary navigation's factory expression on its worker at actual call time, not only its UI launch.
- Require no legacy factory already in flight and no queued continuation capable of slipping through at arm. A common admission/arm protocol must close this race; merely checking a Boolean at each call is insufficient.
- During active interval, only the exact new bridge's consumed permit may enter factory. Any unexpected existing-path attempt closes the session without invoking.

Those source controls and quiescence evidence belong to a later reviewed experimental wiring slice, **not D-125 or next dormant A**, and are mandatory before executable authorization. Existing G4 source is neither deleted nor modified now; its earlier evidence is not attributed to the bridge. A future source inventory must re-enumerate ALL factory entries at the authorized exact commit. Without these controls, report only a bridge-seam cap, never the selected app-interval total claim.

## 8. Structural dormancy and future evidence

Dormant means source-level absence of a product call path, not just planning_dispatch=false: no MainActivity/Application/ViewModel/service/startup/listener/provider wiring; no init/lifecycle capability producer; no production arm/reset/permit loader; ordinary create binds production unavailable gate and fixed real receiver; no boolean/product feature flag/test helper that can enable it. New real symbol can compile but cannot be reached by ordinary runtime. No product-supplied fake invoker; no voice/action route, worker/receiver entry, automatic adapter wiring or reflection discovery/registration. No Activity owns B authority. Existing G4 remains a separate historical route, not proof that this bridge is live.

Next A exact future tests under app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/:
- BOnlyOperationCoreTest.kt: mechanical fake regression preservation, kind/handle isolation, first CAS/close race, sync callback, callback then throw, no callback, timeout/deadline equality/rollback, stale drain and targeted retirement.
- BOnlySdkReadinessTest.kt: install-only/caller Boolean cannot issue; old completion, failure/reinit, lifecycle/recreation/restart, wrong owner and test/production realm rejection.
- BOnlyExperimentGateTest.kt: default unavailable, exact binding, concurrent candidates, multiple bridge facades same gate, post-CAS failure/no refund, recreation/restart/replay refusal.
- BOnlyRealFactoryBridgeTest.kt: fake invoker only, exact graph reference forwarding/fresh allocation/zero vias/null csId, no post-final-check seam, last-clock reentry, candidate A identity captured before replacement, four presence combinations, wrong context, neutral-only queue, synchronous/throw cases and sanitized real labels.
- Preserve existing adapter 17 + inherited 249 relevant tests, D-117/D-119/D-123 guarantees; any test count increase must be based on actual inventory/execution, not this plan.

Use deterministic fake callbacks/clock/context/scheduler/gate fixtures; fake candidate sentinels may test identity without creating/retaining real KNTrip. Tests that exercise production wiring must prove it remains unavailable without entering SDK. Inspect compiled callback captures for raw candidate/error retention and source reachability for production/test separation; verify actual fixed singleton call signature by compilation, not network invocation. Run offline/unit and compile gates only in the separately authorized implementation slice, report exact-head CI truth including any artifact upload failure. No APK install/physical evidence/real SDK execution in that slice. No S/provider/route/V/config/guidance/waypoint/Fuel.

For later executable authorization, require reviewed exact bridge/core/gate/readiness source commit, post-implementation Astra audit, separately reviewed transport and all-call-site exclusion/quiescence implementation, exact CI and APK hash/build provenance, pinned SDK identity, exact experiment permit/process/session policy, validated initialization/lifecycle binding, active-A lease/profile provenance, main invocation and neutral callback telemetry, timeout/no-refund/abort behavior, and explicitly bounded first claim. An APK with unknown provenance or a bridge absent from the reviewed source cannot be authorized. Physical execution is not a prerequisite to writing the dormant implementation; it would be a separately authorized evidence event.

Diagnostics allow only fixed status/reason/evidence enums and fixed safety flags: no coordinates, POI IDs, raw KNTrip/KNError, thread ID, identity/hash, permit/token, SDK key or raw exception text. An opaque internal op handle may support drain but is never rendered or treated as caller-minted authority.

One app API invocation does NOT prove one HTTP request, zero internal retries, offline operation, zero cost or zero side effects. Those remain UNKNOWN for later authorization; no budget/network assertion is inferred from the gate.

## 9. Decision table

| Question | Decision |
|---|---|
| Concrete D-124 blocker beyond missing bridge shape? | NO; integration controls above remain unimplemented prerequisites |
| Exact SDK readiness source identified? | YES: actual matching initializeWithAppKey successful completion; install/Boolean insufficient |
| Stronger than caller Boolean; stale invalidation resolved? | YES, proposed private exact capability/controller protocol; not implemented |
| MainActivity B authority owner? | NO |
| Selected invocation context / Kakao mandate? | Main, ASRA policy / NO |
| Final validation-to-call without post/suspend? | YES by fixed owner/CAS/direct-call ordering |
| Exact active reference source / no-getter alias? | YES, private matched LiveLease at attempt / YES |
| Raw candidate KNTrip retention or getters required? | NO / NO |
| Neutral callback and unexpected context resolved? | YES four immutable facts, in-place reduction + fail closed |
| Neutral-only owner drain? | YES, opaque op token/facts with full rechecks |
| Current per-profile once sufficient? | NO |
| Experiment-wide shared gate required? | YES / YES across instances |
| Activity recreation resets budget? | NO |
| Process restart auto-rearms? | NO |
| Gate refund after possible invocation? | NO; even after consume-before-call local failure |
| G4 conflicts with selected scope? | YES, later source exclusion/admission/quiescence required |
| Exact one-call scope? | B, entire authorized app experiment interval; A setup explicitly precedes interval |
| Product entry remains dormant? | YES |
| Real bridge can be implemented next without call authorization? | YES, unavailable capabilities/gate, no runtime wiring |
| One-call authorization justified before bridge implementation? | NO |
| Current S / synthetic S required? | NO / NO |
| Physical evidence / real SDK execution required next? | NO / NO |
| Exactly one next slice? | A, dormant bridge + inseparable gate, bounded neutral/readiness support |

## 10. Preserved status

D-123 implementation `6f6f19aa36ec1a52315ad67c83ba080cb35af298`; exact-head run35944412934/job107459077321:
**SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**
Model, Android unit and debug compile PASS; artifact storage quota FAIL; overall FAILURE. 3 new + 14 preserved adapter + 249 inherited = 266 relevant / 0 FAIL from compiled @Test inventory plus successful aggregate unit task, NOT testcase-by-testcase transcript. D-125 adds no test count and reruns nothing.

Version 0.5.21/code50; MASTER/PHASE v1.5 unchanged. G6-ACTIVE=OPEN; G6-EXEC=OPEN; planning_dispatch=false; Fuel waypoint mutation/execution OFF. Factory acceptance/SAME_CONTEXT/atomicity UNPROVEN. Active KNTrip untouched; fresh B != active A is a required top-level diagnostic check, not established real evidence. A-remain non-arithmetic. No current or synthetic S. No changes to cost ledger, flywheel, road intelligence, AWS/secrets, quota, version/model/product or implementation.
