# Phase 5 G6 — D-114 post-D-113 B-only adapter/context/lifetime audit

Date: 2026-09-23. Guarded main: `971de1cc9df4da8a0f7dea773891d11b6457af1c`. Version 0.5.21/code50 unchanged.

**AUDIT / DOCUMENTATION COMPLETE. No implementation, test execution, SDK construction/call, build, install or physical experiment in this work.**

## 1. Verdict and single earliest dependency

Select **B: separate private B-only operation primitive implementation with fake-only tests**. Not A (whole disabled adapter), C (another callback-only audit), D (call authorization), E (executable remediation), or F (real call).

The concrete missing primitive is an observer-owned, exact-profile-bound, once-only B/TRIP_CREATE operation and its submission/return/callback reconciliation. D-111 currently ends at a synchronized diagnostic preflight return; it installs no pending operation and grants no call permission. Calling a factory later from that returned Boolean/status would reopen a preflight-to-call gap. D-103 cannot supply this primitive unchanged: its owner port requires D-101 PlanningRequestHandle/PlanningRequestRecord, including station S; its drive loop automatically advances B create → B route → V create → V route. Even B's expectedShape builds a station projection. Its retained fake trip/shape model is not a safe real-KNTrip callback lifetime contract.

This missing single-operation authority can be implemented and deterministically tested without an adapter, KNPOI/KNTrip construction or a real SDK dependency in the new primitive. It is smaller than A and must come first. Reuse D-103/D-105 principles, not their automatic flow or public/request types. No broad generic coordinator refactor.

No smaller input/schema/constructor blocker was found: D-111 already supplies exact O/D/policies/lineage/deadline; the existing observer monitor can support an internal combined turn; MainActivity need not become owner; graph construction can precede final preflight. Callback UNKNOWN does not prevent a neutral fake one-operation state machine. The primitive's source/test result will not itself qualify a real adapter.

## 2. Evidence reviewed and preserved

Reviewed MASTER and PHASE MODEL PLAN v1.4; current handoff; D-113 source/tests/provenance and exact-head CI steps; D-112 audit; D-111 source and 12 added profile test groups plus provenance; D-110 profile contract; D-109/D-107 provenance and owner/event retirement paths; D-093/D-094 provenance; D-103/D-105 provenance and current fake coordinator; PlanningRequestBoundary; ActiveGuidanceSnapshot; relevant MainActivity launch/lifecycle transport; current detour contract, DECISIONS and TEST_STATUS. No AGENTS.md exists in the guarded tree.

Key source anchors at guarded main:

| Source | Evidence |
|---|---|
| ActiveGuidanceSnapshot.kt: BFactoryMechanicsInput / BProfile / LiveLease | Scalar record vs private exact token/record/reference authority; profile has all construction inputs and inherited deadline |
| issueBFactoryMechanicsInput / preflightBFactoryMechanicsInput | Same monitor, exclusive attempt, checks after seams; diagnostic return only, no submit operation |
| beginLiveEvent / invalidateLiveAuthority / retireCurrentLiveLease / failLiveCounters | Existing permanent parent/profile retirement points for future operation hooks |
| LivePlanningInputLeaseTest.kt: bProfile* | Identity, events, reentry, supersession, targeted stale cleanup, policy tampering and clock regressions |
| OfflineFakePlanningCoordinator.kt: Run / issue / deliver / drive / expectedShape | Installed private operation; provisional callback and targeted throw; incompatible four-step S-bearing flow |
| PlanningRequestBoundary.kt: withFakePlanner / fakePlannerLocked | Lookup, publication and use under one owner; full request station remains required; DEFAULT/CURRENT_LIVE reject |
| MainActivity.kt: ordinary launch Thread and lifecycle bridge | Existing Phase2 factory runs in a worker Thread; lifecycle is transported through observer. Neither is new B authority or a general SDK thread contract |
| BOriginConstructorProjection.kt / tests | Exact offline recipe, no retained result object or dispatch permission |

D-113 remains **SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota**. Implementation `5e6ef42efc3def8584a651cb6e9ffd0715a91f5c`. Re-read [run 35873838009 job steps](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35873838009/job/107224517896): model PASS, Android unit PASS, debug compile PASS, artifact upload FAIL, overall FAILURE. Quota cause is preserved from D-113 recorded evidence/task; the job-step API independently confirms outcomes, not the quota message. No rerun.

Focused 13 / relevant 218 PASS / 0 FAIL remain compiled `@Test` inventories plus successful Android unit execution, **not a per-case transcript**. This audit adds no PASS count.

D-113 O + D-093 D + D-111 zero-vias/fresh-list + null-csId closes **B_FACTORY_INPUT_OBJECT_GRAPH_OFFLINE_ELIGIBLE**, bounded offline composition only. No O recipe repair, new D test, list-only prerequisite or S is needed. Factory acceptance, trip validity, routing, independence below top-level identity and same context are not closed.

## 3. Pinned binary versus rolling official contract

Static-only pinned evidence: public `knsdk_ui:1.12.8-hotfix02` AAR SHA-256 `685b39530506e18a26679dc0263ea3b31682179906ea457f`; classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`. Hashes were rechecked. KNSDK, KNBaseSDK, KNBaseSDK$g and KNTrip were inspected statically with CFR; SDK classes were not loaded/executed. Decompiled obfuscated bodies are supporting evidence, not source-level guarantees.

Rolling official references accessed 2026-09-23:

- [KNSDK factory reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html): start/goal KNPOI; vias MutableList<KNPOI>?; csId String? default null; completion (KNError?, KNTrip?) → Unit.
- [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html): start, goal and nullable vias properties.
- [Android basic navigation tutorial](https://developers.kakaomobility.com/tutorials/and_01): example invocation from Thread, not a normative required invocation context.
- [Android UI release notes](https://developers.kakaomobility.com/guide/android-ui/release.html): factory-related errors and other lifecycle fixes, not an applicable factory callback/getter lifetime guarantee.

The pinned KNSDK inherits KNBaseSDK. The factory JVM surface is (KNPOI, KNPOI, List, String, Function2) → void; nullable list/string and callback argument nullability agree with the official API. KNTrip exposes public start/goal getters and nullable List vias. No applicable MainThread/WorkerThread/AnyThread or thread-safe/lifetime contract was established on these inspected surfaces.

**New bounded static evidence:** KNBaseSDK.makeTripWithStart passes its initialized path through KNBaseSDK$g; that wrapper posts the supplied completion with Handler(Looper.getMainLooper()). Its uninitialized error path also posts to main. This supports main-looper delivery on the inspected pinned paths. It is stronger than merely finding unrelated guidance documentation, but is not an official factory-specific guarantee, proof every invocation completes, a tested callback timing result, or a guarantee about subsequent getters/lifetime. Keep synchronous-callback defenses regardless; do not remove them based on this implementation detail.

| Question | Evidence conclusion |
|---|---|
| Required invocation thread | Not documented in checked factory contract; UNKNOWN. Tutorial and existing app worker calls do not establish universal safety |
| Completion delivery | Inspected pinned wrapper posts to main; official universal callback-thread contract NOT FOUND; runtime untested |
| KNTrip getter affinity / concurrent safety | UNKNOWN; getter availability and simple-looking decompilation are not a safety contract |
| Post-callback SDK semantic lifetime | UNKNOWN; Java reachability is not SDK validity |
| App raw KNTrip queue hop / storage | NOT APPROVED; SDK's own internal post is not permission for an additional app hop |
| Error/trip null combinations | Type permits independent nullable arguments; matrix below is conservative app policy, not observed frequency |

Do not import guidance-delegate thread statements, reverseGeocodeWithPos.inUiThread, iOS guarantees or another release's behavior into this factory. No strong factory-specific contract was found in the checked official references/search; this is a bounded negative finding, not proof that no unpublished guarantee exists.

## 4. Future adapter ownership and graph timing — design, not selected implementation

Minimum chain: existing observer owner → exact private live lease + retained record → exact private B profile + retained record → private one-operation capability → separately authorized once-only invocation. MainActivity may supply SDK holder/read/event transport only. No public SDK wrapper, detached scalar Boolean, caller generation, copied DTO or matching policy text can grant authority.

For the later adapter, enter the approved submission context before final preflight. Prospective app policy: main-thread-only B submission, checked explicitly, with no automatic posting after validation. This is a new conservative app policy to align the submission turn with Android lifecycle/UI transport and the pinned callback observation, **not a Kakao mandate or proof of main-thread SDK safety**. The current ordinary Phase2 worker path is unchanged. All authority still belongs to the observer monitor, not the thread or Activity. Real invocation context requires post-implementation review/authorization.

One exact attempt constructs an entirely fresh private graph from immutable exact-profile scalars:

1. New O and position using D-113 recipe; compare its full frozen public projection, with no O setter.
2. New D and position using D-093 supported reconstruction/readback. Its approved typed POI reconstruction setters are not authorization for KNTrip config mutation.
3. New private explicitly empty mutable vias list; never null, shared empty singleton, active vias or B/V sharing. csId remains null.
4. Complete all constructors, typed mappings, allocations and input readback **before** the final owner preflight. Prepare operation/callback resources before that last validation; installation may follow it without any external seam.

Then, in one observer-owner turn: final exact parent/profile/event/clock preflight → install captured B/TRIP_CREATE operation → final exact ownership check → synchronous invocation of the one allowed factory seam. No suspend, queue/post, user/UI/log callback, constructor/readback or caller-supplied seam between final preflight and invocation. Returning a positive D-111 result and invoking after releasing the owner is forbidden. The combined private entry holds the same outer monitor across the existing reentrant preflight method and invocation; no second authority lock.

An event, supersession, clock failure or preflight failure discards the whole graph/attempt. Never refresh only O, patch a profile, extend its deadline or reuse a graph on retry. Graph belongs only to one submission attempt, may remain privately associated while pending, is never reread/mutated by the app after submission and is cleared on terminal retirement; SDK retention cannot be controlled or interpreted as app authority.

Release the monitor when invocation returns or throws and synchronous reconciliation finishes. Never wait/join/await a callback or another thread while holding it. The approved foreign-thread ingress below must not need this monitor to return, so even an SDK invoking completion on another thread before returning cannot deadlock against app callback handling.

## 5. Private single-operation state and callback protocol

Prefer fresh opaque object identity, **no new numeric generation/nonce**. Existing parent counters retain their nonwrapping rules. The private operation binds owner identity, exact parent lease/record and profile token/record, fixed side B, fixed operation TRIP_CREATE, one-shot invocation consumption, inherited clock epoch/deadline and full lineage. Closure captures the exact object; caller-supplied side/generation is not authority.

Install before invocation. Mark invocation consumed before entering the seam. A terminal success/failure/drop never permits a second invocation for the same profile, including after polling or duplicate callbacks. An explicit new profile/attempt cannot reuse an old call authorization. Track consumed-profile identity within the owner while that profile is current; retirement is permanent.

Owner state progression is limited to installed/issuing → returned-awaiting-callback or provisional-response → terminal diagnostic/failure/invalidated. No route or V successor exists.

Callback ingress may arrive synchronously, later or from another thread. It must be nonblocking with respect to the observer owner: one private atomic reservation/mailbox captures **only immutable neutral facts** and signals an owner drain. This mailbox is transport/duplicate reservation, not a second state/authority owner. No SDK object is queued. A same-turn synchronous completion reserves facts but cannot publish or recursively drain while invocation is active. A foreign-thread completion must return without waiting for the owner or any scheduling acknowledgement. Owner reconciliation alone checks current ownership/deadline and commits a result. Production scheduling is a later adapter responsibility; fake tests control delivery/drain explicitly.

The later real bridge may compute only error/trip presence and JVM reference identity locally while callback arguments are in scope, plus a bounded observed context category. No error.code/msg/toString, KNTrip/POI getter, hash/identity logging, raw thread ID, or raw object escapes. Reference identity against the operation's captured exact active-trip reference uses no SDK method and adds no semantic-lifetime assumption. The raw candidate is discarded when the callback returns; only scalar evidence is buffered. Late scalar envelopes are harmless until owner validation, not authority.

Normal invocation return is a prerequisite for positive publication, never sufficient alone. Check same exact operation/profile/parent and inherited clock again before reconciliation/publication, after every external clock/read/test seam. Off-context ingress does not call active SDK getters to preflight; any later required parent read runs only on its approved owner context.

| Case | Required disposition |
|---|---|
| Callback during invocation, then normal return | Reserve once; provisional neutral facts only; validate and publish after normal return |
| Callback then invocation throws | Discard provisional facts; typed INVOCATION_EXCEPTION for exact still-current operation only; no success/retry |
| Invocation throws before callback | Retire exact operation; later callback drops |
| Duplicate, including after malformed/error first response | First reservation wins; subsequent callback DROP, no revival |
| Old callback/timeout/catch/finally after new profile/lease | DROP / targeted cleanup only; never fail, clear or publish into replacement |
| Current alias / malformed / error / context refusal | Terminal typed failure; no getter repair, fallback or second call |
| Event/clock expiry during invocation or response validation | No positive result; authority remains retired even if SDK completion reports success |

Catch operational Exception with fixed reasons only; do not swallow fatal VM Error. A no-callback invocation remains pending only until its inherited deadline; timeout retires without retry. No evidence of SDK cancellation is claimed.

## 6. Nullable response matrix and first permissible claim

Apply current-operation/normal-return/deadline gates before treating any callback as positive. Stale work never reaches positive getters.

| error | trip | Policy |
|---|---|---|
| null | non-null | Candidate for bounded presence diagnostic only; reject active-trip alias; all owner/context gates still required |
| non-null | null | FACTORY_ERROR, terminal |
| non-null | non-null | ERROR_WITH_TRIP, fail closed; never use trip |
| null | null | MALFORMED_NULL_RESPONSE, terminal |

These are defensive policies, not claims that all cases occur.

Selected conservative real-adapter strategy for later review: **identity/null/error facts only, no KNTrip getters and no retained B object**. Main-context evidence can be recorded as an observation, not an SDK lifetime contract. An unexpected context must not trigger getters or a raw-object hop; fail the configured expected-context predicate while preserving only neutral diagnostic facts.

Maximum eventual first-call label, after all later gates: **B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY**. Requires error absent, trip present, normal invocation return, exact operation still current/unexpired and captured `B !== exact activeTrip`. Alias check is top-level JVM nonidentity only: it does not prove independent nested POIs/positions/lists/routes, correct O/D/vias, SDK resource independence, accepted routeable inputs or a usable private B.

Full positive factory shape characterization would additionally require evidence-approved in-callback getter context, exact start projection matching the constructed O expectation, exact supported goal projection matching D, and **readable non-null vias with size zero**. Null is not empty; getter exception/unreadable/mismatch rejects. No such full readback is approved here, even if the callback happens on main. A later separately reviewed guarantee/characterization must establish safe access; moving the object to main is not a fix.

Do **not** retain the returned KNTrip beyond callback return, including privately for later routing, in diagnostics, DTOs, coroutine closures, persistent state or UI jobs. Private retained-B acceptance is deferred until SDK semantic lifetime/use evidence and a separate scope authorize it. Java reference survival proves neither. No real KNTrip is needed by the selected fake primitive.

Thus callback/lifetime uncertainty blocks a first **full positive factory/readback/usable-B** characterization, but does not block fake implementation or an eventually authorized, explicitly narrower presence/identity experiment. This qualification controls the YES/NO table below.

## 7. Invalidation, deadline and non-executable boundary

ANY location, including identical coordinates; route/check-unchanged/progress; guidance end/cancel; lifecycle discontinuity; stop/reset/new launch; parent/profile supersession; exact input/reference mismatch; counter exhaustion; and clock failure permanently retire operation usability through the existing owner paths. Invalidate before copy/getter/forwarding. No detached completed diagnostic is current authority after retirement.

Inherit the exact original deadline and clock epoch: require monotonic nonrollback time and **now < deadline** before submission and before completion publication. Exact deadline rejects. No callback grace, rebase, extension or replacement-target timeout. If an external clock seam reenters, recheck captured owner/profile/operation after it.

Safest structural boundary: a neutral internal fake executor interface with concrete implementations **only in test source**, no real KNSDK implementation, production factory binding, default SDK lambda, runtime enable flag, MainActivity entry or automatic start. An interface is not authorization. Scalar/fake-token tests need no new real SDK types. A later concrete adapter must itself be implemented disabled, then audited; do not approve a future nonexistent implementation.

## 8. Exactly one next slice — B, fake-only operation primitive

Minimum future source scope:

- ActiveGuidanceSnapshot.kt: internal observer-owned exact-profile operation entry/retirement integration and same-monitor owner port/combined turn; preserve D-111 record/recipe/issue/preflight policy. Source integration is needed, **not a profile schema/policy modification**.
- One small internal B-only operation primitive file, with neutral fake invocation/response vocabulary and no KNSDK/KNPOI/KNTrip construction or factory references.
- One focused fake-only test file plus only necessary existing owner regression tests. Keep D-103/D-105 and full PlanningRequestBoundary behavior unchanged.
- Necessary provenance/status/contract/handoff docs after implementation.

No SDK graph builder or real adapter is part of this slice. A fake prepared-attempt token can test ordering, discard and once-only behavior; it must never claim actual O/D/list construction evidence. Context and mailbox delivery are fake-injected test mechanics, not a general production dispatch hook.

Minimum tests/evidence:

1. Exact owner → lease/retained record → profile/retained record → operation relation; foreign/copied/tampered/stale inputs reject; no Boolean/status/generation substitute.
2. One operation/one invocation per profile; concurrent first use and reentrant start/preflight cannot duplicate publication; component lookup/use remains same-owner.
3. Final preflight and invocation in the same owner turn; event at preparation or any preflight/clock seam causes zero invocation; no post-preflight external seam.
4. Synchronous callback is provisional/nonrecursive; normal return permits exactly one terminal fake diagnostic, with no route/V follow-up.
5. Delayed and deterministic other-thread callback; ingress returns without owner lock/wait, even when fake invocation waits for that callback to return; joins/latches used without making callback acquire the owner.
6. Callback-then-throw and throw-before-callback, including late completion; targeted current failure and zero retry.
7. Full nullable matrix, active top-level alias, configured context mismatch and sanitized error handling; first malformed response cannot be rescued by duplicate success.
8. Simultaneous duplicates and return/throw/drain races; immutable neutral mailbox only, no raw SDK object or fake response mutation leaking into accepted state.
9. ANY-event invalidation families, identical location/unchanged-route; parent/profile supersession; stale callback/timeout/catch/finally cannot erase newer state.
10. Invalidation during callback validation/clock seam, completion followed by invalidation, exact deadline/after-deadline, rollback, epoch change, clock Exception and existing counter exhaustion.
11. Missing callback timeout; no grace/deadline refresh, automatic reissue or hidden second invocation.
12. Sanitized scalar diagnostics retain no active reference/capability/coordinates/raw exception; result evidence is FAKE_STATE_MACHINE_ONLY, planning_dispatch=false and execution_authorized=false.
13. Source/compiled-boundary check: no concrete SDK executor, real factory path, graph construction, MainActivity wiring, configuration/routing/provider/guidance/waypoint/Fuel dispatch or numeric B/V claims.
14. Preserve all 218 relevant prior cases and full station-required DEFAULT/CURRENT_LIVE rejection. Report actual focused inventory/execution and CI unit/compile/upload/overall outcomes separately; do not invent per-case transcript counts.

No current S, synthetic S, exact call authorization, APK/executable provenance, artifact quota work, physical evidence or real SDK factory execution is prerequisite to B. The old D-097 toy fixture remains unapproved; it has no role here.

## 9. Later authorization and executable gates — not next tasks

Dependency order: this audit → selected fake B primitive → its review → disabled concrete B adapter/control-flow implementation with fake seam → **post-implementation adapter audit** → exact one-call authorization contract plus executable/environment evidence → separately authorized one-call characterization. Callback getter/lifetime evidence is additionally required before expanding the narrower claim. These are deferred gates, not a combined successor assignment.

Authorization must bind the reviewed source commit/diff, pinned SDK/hash, adapter/profile/recipe/operation/callback policies, expected context, zero-vias/null-csId, unchanged deadline/lineage, exact initialized SDK/app/environment and allowed diagnostic claim. Budget **one application makeTripWithStart invocation** total, zero automatic retry, no V, routeConfig/useMultiRoute setter, routeWithPriority, provider/search, guidance/waypoint mutation or Fuel activation. Existing ordinary guidance used as observation context is not permission for extra experimental calls. No current location/route evidence sent to a model.

Before the call, record reproducible build source, tool/build identity, application/version/signing identity, APK SHA-256, installed version and installed-package hash where feasible, with explicit limitations when unavailable; bind device/OS/SDK initialization/environment. A passing compile or downloadable artifact alone is not installed-executable provenance. The artifact-upload quota issue has alternate approved local/build distribution paths and is not a prerequisite to the fake slice; no quota remediation now.

SDK internal HTTP count, billing, networking, side effects and callback timing are UNKNOWN unless separately evidenced. One app API invocation does not imply one HTTP request, free/offline/zero cost or absence of internal retries. Exact authorization must acknowledge these unknowns and applicable entitlement/cost restrictions, not manufacture certainty.

Config, priority, avoid and useMultiRoute remain **UNAPPLIED_PROVENANCE_ONLY** throughout factory-only mechanics. No distance/time, B-A, V-B, detour, ranking or recommendation. Fresh B is not active A; A-remain remains independent non-arithmetic diagnostics.

## 10. Decision table

NO for a safety question means not established/not approved, not proof of impossibility.

| Question | YES/NO |
|---|---|
| Current S required before next slice? | NO |
| Synthetic S required before next slice? | NO |
| D-111 profile modification required? | NO — schema/policy unchanged; private owner integration only |
| D-113 O recipe modification required? | NO |
| Offline object graph eligibility closed? | YES — bounded offline composition only |
| Real adapter required before first factory call? | YES |
| Is adapter design/disabled implementation earliest dependency? | NO — smaller private B-only operation primitive first |
| Existing D-103 coordinator reusable unchanged? | NO |
| Separate B-only operation primitive required? | YES |
| makeTripWithStart invocation thread requirement documented? | NO |
| Callback thread documented? | NO — pinned main-post static evidence exists, not an official universal guarantee |
| KNTrip thread affinity documented? | NO |
| KNTrip post-callback lifetime documented? | NO |
| Raw KNTrip cross-thread queue hop safe? | NO — not established or approved |
| Can first positive factory claim include start/goal/vias readback already? | NO |
| Callback uncertainty blocks disabled adapter implementation? | NO — neutral/no-getter fail-closed structure possible |
| Callback uncertainty blocks first real positive characterization? | YES for full readback/usable-B; NO for separately authorized narrower presence/identity diagnostic |
| Call authorization required before next slice? | NO |
| Executable provenance required before next slice? | NO |
| Artifact quota remediation required before next slice? | NO |
| Physical evidence required next slice? | NO |
| Real SDK execution required next slice? | NO — new primitive is fake-only; preserved regression evidence is separate |

## 11. Preserved stop boundary

G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation/execution OFF. Active KNTrip untouched. SAME_CONTEXT_UNPROVEN. atomicity=UNPROVEN. Full Fuel S requirement and DEFAULT/CURRENT_LIVE rejection unchanged.

MASTER v1.4, PHASE PLAN v1.4, ASRA_LEARNING_DATA_FLYWHEEL.md and ASRA_DRIVE_AWARENESS_ROAD_INTELLIGENCE.md unchanged; Drive Awareness PLANNED / INACTIVE. DECISIONS unchanged: these are narrowly scoped implementations of existing owner/fail-closed principles, not a new general product policy. CURRENT_HANDOFF contains the sole active successor. STOP after docs commit and remote-main verification.
