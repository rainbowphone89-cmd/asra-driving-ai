# Phase 5 G6 — D-127 post-D-126 dormant real bridge design/evidence audit

Date: 2026-09-24. **AUDIT / DOCUMENTATION ONLY.**
Guarded remote main: `0ef072ba3c2b7af76d898b1d21a782df045c8010`.
Exact D-126 implementation: `a0f909c00f0f5461a53cd2e319da1f0160018ed5`.
All source line numbers below refer to that implementation; source blobs are unchanged at guarded main.

## 1. Verdict and scope

**Structural dormancy preserved; NOT cleared to advance to authorization prerequisites. Concrete D-126 defects found.**
The earliest selected blocker is **callback drain-scheduling failure versus positive owner completion** (§3, F1). Absorbing mailbox closure alone does not invalidate facts already read into an owner local. The admitted isolated timing/clock/call interfaces permit a concrete interleaving that publishes the real diagnostic after callback-side closure. This is a source counterexample in the simulated realm, not an executed failing test, device observation, production gate escape, or planning authorization.

Select exactly **ONE** next task: GPT-6 Sol Medium, narrow **real callback drain-scheduling failure / completion arbitration repair**, specified in §10. Other findings below remain explicit unresolved review items; they are not additional active tasks and must not disappear from a later audit. Fixing F1 alone does not clear the bridge for real execution.

No source or test modification, test execution, build, workflow dispatch/rerun, APK, SDK invocation, device/provider/AWS/secrets/quota work, readiness/permit wiring or call authorization occurred. Read existing CI only. The Android workflow paths exclude documentation-only commits.

## 2. Independent reachability, construction and gate audit (request §§1–6, 19, 27–38, 46–49)

The recursive guarded tree has 238 entries. Independently read/scanned **87 non-doc, non-test, non-placeholder files**: all Android main Kotlin/resources/manifest/build config, iOS, backend source/scripts/config, shared contracts, infrastructure, root scripts and workflow. Tests were separately reviewed as evidence. No source/config file read failed. Search included every requested bridge/readiness/gate/binding/call symbol, all makeTripWithStart expressions, BOnly references and dynamic discovery patterns; inspected constructors and actual callers, not provenance counts.

| Requested symbol | Main-source occurrences and role |
|---|---|
| BOnlyRealFactoryBridge / createDormant | Definition/private constructor, ordinary factory and isolated factory in BOnlyRealFactoryBridge.kt only; no external main caller |
| isolatedTest | Bridge, binding and gate factories only; no product call |
| startBOnlyRealOperation | Owner definition; sole main caller is bridge.attempt |
| drainBOnlyRealOperation | Owner definition; two fixed opaque-handle Handler closures inside dormant construction |
| BOnlySdkReadiness | Own capability/controller definitions; owner operation/start fields, binding field and bridge attempt parameter |
| BOnlyExperimentGate | Own factories; owner operation/start fields; bridge gate/factories |
| BOnlyExperimentBinding | Own isolated factory; owner operation/start fields; bridge attempt parameter |
| BOnlyRealCall | Interface and bridge field/factories; owner start parameter; one fixed production lambda |
| Product callers / production readiness issuers / production permit issuers | **0 / 0 / 0** |
| MainActivity / KNApplication B-only wiring | **0 / 0** |

No manifest/service/worker/receiver/startup/lifecycle/voice/Fuel automatic bridge entry, reflection invocation, retry, fallback, alternate production B-only receiver or service-locator registration was found.

| Factory expression | Exact location | Gate scope |
|---|---|---|
| New B-only | BOnlyRealFactoryBridge.kt:69 | Fixed production singleton gate, currently unavailable |
| Historical G4 baseline | MainActivity.kt:725 | Outside new gate |
| Historical G4 via continuation | MainActivity.kt:761 | Outside new gate |
| Ordinary navigation | MainActivity.kt:3171, inside Thread | Outside new gate |

Thus **one NEW expression, three existing expressions, four repository main-source expressions**. Return labels are not additional calls. The new call forwards graph.origin, graph.destination, graph.vias, graph.csId and a callback directly to the fixed KNSDK singleton. No options/config application or second call.

BOnlyExperimentGate has a private constructor and private companion production instance created with false. State starts UNAVAILABLE. consume immediately returns false for !testRealm. Private armIsolated requires testRealm and UNAVAILABLE CAS; isolated factories allocate separate true-realm objects. No setter/reset/import/replay/swap path can arm or replace the production instance. close can make unavailable CLOSED; it cannot restore budget. CONSUMED is already irreversible, so close leaving it CONSUMED is correct. CAS compares the exact Armed snapshot and exact binding reference; no callbacks, clock, I/O, hooks or reentry. Every post-consume failure/event/throw/timeout leaves the gate consumed. Production bridge instances all obtain the same instance. Activity recreation cannot replenish it; process restart creates UNAVAILABLE, **not durable recollection of an earlier consumption**.

createDormant fixes receiver + gate + main Handler/Looper timing. Its private constructor has no public alternate receiver-preserving timing/gate overload. isolatedTest accepts arbitrary simulated call/timing but cannot extract the private real receiver; bridge.attempt rejects a realm mismatch. A caller-created isolated binding/readiness can technically reach ordinary bridge validation, but production consume(false) prevents invocation. Binding identity is not authorization. owner/profile/readiness are exact checked references; process/policy are opaque isolated tokens, not validated source/build/SDK provenance. Their incompleteness is acceptable only for this dormant slice. No trusted producer exists.

Kotlin internal is not a hostile-module/JVM/reflection security boundary. An arbitrary same-module programmer can write a new SDK call; that is not a current admitted bridge factory/path. TestController living in main source is the accepted test-realm boundary, not proof that it is production-ready. Its matching completion/owner/process/generation/attachment controls reject ordinary stale readiness. beginInitialization closes at Long.MAX_VALUE. Repeated successful completed calls are not single-consumption guarded and can eventually overflow generation without another begin; this test-controller limitation has no production issuance or gate-bypass path and is not the selected repair. Do not promote it to a trusted lifecycle implementation unchanged.

## 3. F1 — drain-post rejection does not arbitrate positive completion (request §§7–8, 20–21, 58)

Exact source:
- ActiveGuidanceSnapshot.kt:1229–1232 reserves facts, calls scheduleDrain, and on false only retires the mailbox.
- :1285 loads reserved facts into a local.
- :1286–1294 calls the external clock, checks owner/deadline/readiness, then :1296–1301 classifies that already-loaded local and completes.
- No scheduling-success acknowledgement, sticky failure check, or completion/closure arbitration exists.

**Concrete admitted isolated schedule, without SDK execution:**

1. Start with exact owner/profile/readiness/binding, an isolated armed gate, successful timeout scheduling and clocks strictly before deadline.
2. Simulated invoker starts a foreign callback. Injected timing.onMain returns true (test policy predicate, not an assertion about Android Looper). Callback reserves non-error, present, non-alias, approved-context facts and enters scheduleDrain, paused before its eventual false return.
3. Invoker returns normally. Owner changes ISSUING to AWAITING_CALLBACK and reconcile reads the reserved facts at :1285.
4. During the injected final clock seam, allow callback scheduleDrain to return false and callback to execute mailbox.retire. Callback completes independently of the owner monitor. Clock returns valid; no owner event or readiness change occurs.
5. ownsRealOperation and readiness remain true. Owner uses its local facts and sets COMPLETE, returning B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY **after CLOSED**.

A bounded latch can deterministically establish this order in a future fake-only test; none was executed here. A pause describes an interleaving, not a proposed wait in production ingress. This does not claim the fixed main Handler actually follows that schedule or that current dormant production can call SDK. It disproves the unqualified D-126 completion guarantee over its admitted injected realm.

The mailbox itself is correct: single AtomicReference Empty→Reserved→Closed or Empty→Closed, never reset. reserve's repeated gets may return a stale/drop disposition around a concurrent close but cannot CAS from CLOSED to RESERVED, change the first payload or reopen storage. A reserved() read linearized before close may return immutable facts whose local reference survives close. This is **not payload resurrection in the mailbox**. The new callback-side close lacks the owner invalidation which historically made already-read fake facts harmless. D-117 tests do not prove this new integration race safe.

Serial rejection before owner reads facts leaves CLOSED and no positive, but remains PENDING before deadline because no failure fact is surfaced. At/after deadline an AWAITING_CALLBACK drain fails; lifecycle event retires it. A successful preinstalled timeout is not proof of eventual delivery under Looper shutdown. An explicit owner turn before deadline should observe terminal scheduling failure, not depend on a later timer. An injected scheduleDrain exception on a foreign callback is also not caught by the owner's already-returned invocation try/catch; the repair must define a neutral failure outcome for it. No retry or gate refund is allowed.

**Why a flag alone is insufficient:** checking an independent flag and then publishing can leave another check-to-publication race; owner must not finalize success while scheduling outcome is unresolved, and failure/retirement versus final completion needs a documented linearization. Preserve owner-independent ingress and neutral-only payloads.

## 4. Other concrete lifetime findings and timeout limits (request §§12–14, 22–26, 45, 51–52)

These findings remain OPEN, with **no second active successor**.

**F2 — installed abort can remain PENDING even after timeout.** start installs operation/profile consumption at :1183–1187. A successful injected scheduleTimeout can call TestController.loseForeground without an owner event. The last clock stays valid; :1207–1209 returns realResult without fail/retire when readiness or context is false. Phase remains INSTALLED, mailbox EMPTY, comparator A, gate ARMED, calls zero. drain at :1261 returns immediately for any state other than AWAITING_CALLBACK, even when the clock is past deadline. Thus scheduled timeout/explicit drain cannot terminate this operation; only another owner authority event clears it. Existing tests lose readiness before start or after invocation and miss this installed gap. A context flip during onTimeout produces the analogous path. This is a cleanup/liveness defect, not gate consumption or SDK entry.

**F3 — one-shot timeout can fire early and never be rescheduled.** delay uses integer floor nanos/1,000,000, minimum one millisecond. For a remaining 10.9 ms budget and less than 0.9 ms intervening elapsed time, a timer delivered after 10 ms can drain before the strict deadline. With no facts, reconcile returns pending; there is no reschedule. No later callback/event/drain means indefinite pending. Real timer precision is not asserted; the source accepts this schedule and injectable timing can model it. Conversely delayed delivery cannot authorize late positive because each reconciliation checks the original strict deadline.

Graph preparation does **not** simply add its whole duration to the scheduled timeout: final owner preflight after graph preparation samples clockB and updates lastLiveClockNanos at :908. Remaining elapsed time after that sample, scheduling delay and queue latency can make cleanup later than the deadline. That lateness alone is delayed cleanup, not permission extension. Logical deadline stays inherited and strict. Distinguish this from F3's missing future cleanup and F2's drain skipping deadline entirely.

Timeout scheduling false/exception fails before gate consume and call. Tokens are exact handle identity plus opaque token/current operation; stale timeout cannot affect replacement. No callback/no-response ordinary AWAITING path fails on a drain at/after deadline; no retry. This is a conditional drain guarantee, not autonomous timer delivery proof.

**F4 — comparator field clearing is narrower than callback-held A lifetime.** comparator captures exact parent.tripReference at construction, never candidate B, never replacement A. Explicit COMPLETE, failRealOperation, retire/invalidate and authority-event retirement all set comparator null. However the callback captures full operation; BRealOperation retains immutable parent and profile.parent, both reaching LiveLease.tripReference. A retained callback can therefore retain old A through callback→operation→parent even after comparator null and current owner retirement. This does not expose A in a DTO or retain returned B. It prevents claiming that comparator clearing releases all callback-held active-A references; preexisting observer history/owner lifetime are separate from this additional direct operation capture. No compiled-capture or GC experiment was run.

**Last seams / context.** Final owner preflight includes readSdk and clocks; then timeout scheduling, final sample, readiness.isCurrent and timing.onMain precede gate CAS. The source comment saying scheduling/clock are the last external seams is incomplete: injected timing is later. Exact ownership/readiness are rechecked after CAS. isCurrent delegates to a final synchronized test controller; it may contend for its monitor but has no arbitrary callback. No concrete reentrant post-CAS production stale-call seam or thread-hop/context-change path was found. Fixed Looper identity does not change on the same thread. Arbitrary mutable test predicates do not establish an Android context violation. Atomic production lifecycle/readiness coordination is unimplemented and must be reviewed before wiring; no universal race-free trusted transport claim follows.

## 5. Owner authority, kinds, raw reduction and graph (request §§9–20, 35–45, 50–54)

| Area | Source finding |
|---|---|
| Fake evidence | FakeMailbox maps neutral facts/dispositions back to BOnlyFakeFacts; FAKE_STATE_MACHINE_ONLY and B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY remain distinct. No real label leak |
| Kind exclusion | currentBOperation and currentBRealOperation checked by both starts; distinct exact handle types/instances; real drain cannot finish fake and vice versa |
| Event families | location, route, progress, guidance start/end, launch, trip bind/fail, lifecycle and SDK reinit call invalidateLiveAuthority; external event begins retireCurrentLiveLease |
| Parent/profile | new parent and profile replacement call common retirement; retireExactLiveLease checks captured identity |
| Failures | clock/continuity loss retire exact parent; counter exhaustion calls retireBOperation even after clearing currentLiveLease |
| Common retirement | :2053–2062 invalidates/closes fake and invokes real.retire then clears both current fields; no fake-only leftover helper found |
| Retained completed op | one current terminal real op can enforce one-shot; replacement/event clears it; no new unbounded operation history |
| Raw candidate/error | Only callback-local null/presence and reference identity; no candidate field, AtomicReference, queued closure, DTO/result/mailbox/log or getter |
| Raw types | New bridge/core use Any? callback seam; KNTrip/KNError wording is not a typed retained payload. Fixed SDK callback immediately forwards parameters |
| Callback context | timing.onMain observed while raw callback is in extent; false facts fail; no raw post-to-main |
| Ingress | No owner synchronized call, wait/join/latch in ordinary callback; atomic mailbox plus fixed Handler posting of opaque handle. Injected timing can run arbitrary test code, so this is not a guarantee about arbitrary implementations or lock-free Android Handler internals |
| Result/handle | Opaque handle alone cannot invoke or mint facts; exact current owner checks required. Early empty drain cannot create success. Real success is diagnostic only, all execution/factory/planning flags false |
| Sanitization | Actual emitted status/reasons are fixed; exceptions discarded; no coordinates/POI IDs/raw objects/identity/thread/permit/readiness/key output. Internal String DTO constructor/copy is not an arbitrary-string sanitizer; fabricated DTO is not authority |

Fresh O and its position use the D-113 constructor; D/position use D-093 supported reconstruction, with D-123 String-only stages and copied-projection fixed faults. BOnlyPreparedGraphFactory allocates new mutable empty vias, null csId, no active input graph reuse. Real attempt calls prepare with fixed default no-op/NONE. Initial preflight selects exact scalars and is nonauthorizing; final owner preflight after construction is authoritative. No prepared mutable object is exposed through a post-validation scheduling seam before invocation. The injected call can access/mutate its input after seam entry; neither SDK acceptance nor universal graph immutability follows.

Callback classifier is shared: error+trip ERROR_WITH_TRIP; error-only FACTORY_ERROR; neither MALFORMED_NULL_RESPONSE; present/no-error then alias ACTIVE_TRIP_ALIAS or bad context CONTEXT_NOT_APPROVED; otherwise diagnostic candidate. Normal return moves ISSUING→AWAITING_CALLBACK before any successful reconciliation. Callback-then-throw fails/closes/clears comparator; throw-then-late-callback hits absorbing CLOSED; gate remains consumed. F1 is a distinct scheduling-outcome defect, not a change to that matrix.

## 6. Existing product paths and future exclusion (request §§33–34, 59–64)

Blob comparison against D-125 `5d46b3434a188ac87f5e6a17bc36f2b30da00b53`:
MainActivity `61b4d0f515b778db7a8aa57590ea4cda4a22e794` and KNApplication `38803f606405bf327b795d77c57df872b37310f6` are exactly unchanged.

KNApplication install does not issue readiness. MainActivity sdkInitialized Boolean, initializeWithAppKey completion and existing lifecycle event transport are not connected to BOnlySdkReadiness. Existing read-only owner invalidation is distinct from trusted readiness issuance.

G4 begins provider search; first factory completion issues route calculation; its later route callback can issue second factory. Disabling the initial UI button at experiment arm cannot cancel already-started/queued provider, factory or route continuations. Ordinary navigation factory runs inside a Thread after UI preparation; guarding launch alone does not guard factory entry.

App-wide once remains OPEN. Later exclusion design must enumerate/guard all actual entries and establish no legacy factory in flight, no continuation capable of later entry and no pending ordinary factory job, then atomically close legacy admission before arm. Trusted readiness lifecycle transport and exact permit/source/build/SDK provenance remain absent. Exclusion/quiescence design can define a fail-closed readiness precondition/interface first; current source does not prove B/C must be combined into one large wiring task. Neither is chosen now because F1 already blocks promotion. No APK/provenance/device/real SDK test or S is the next prerequisite.

## 7. Exact test evidence and limitations (request §§55–57)

Existing evidence only: **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**
Exact head `a0f909c00f0f5461a53cd2e319da1f0160018ed5`, [run 35986491197](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35986491197), job107590273924: model PASS, Android unit PASS (1m1s), debug compile PASS (20s), artifact upload FAIL — storage quota, overall FAILURE. Fresh run/job/log reads agree.
Initial run35985847674/job107588195131 has Android unit compile FAILURE; debug/upload skipped. It is correction history only, never PASS evidence.

18 new focused +266 preserved = **284 relevant / 0 FAIL**, by compiled @Test inventory and successful aggregate Android unit task, **not testcase-by-testcase CI transcript**. This audit adds zero tests/PASS counts. Newly found uncovered schedules do not retroactively change the historical run result or justify calling the implementation fully correct.

| New suite/test | Bounded claim / limitation |
|---|---|
| Core: firstResponseAndAbsorbingClosure | First facts and close storage |
| Core: closureWinsPausedCas | Deterministic close-before-reservation |
| Core: exactlyOneConcurrentReservation | Concurrent first CAS |
| Core: phasesAndPresenceMatrixAreSharedButLabelsStayTyped | Mechanical phases/matrix/typed labels, not full owner integration |
| Readiness: exactCompletionAttemptAndForegroundOnly | Exact/stale/failure/reinit/foreground/owner/restart simulation; not trusted production transport or overflow |
| Gate: concurrentExactConsumersAndNoRefund | Concurrent exact gate CAS and terminality |
| Gate: bindingIdentityAndActivityStyleRecreation | Reference identity and shared variable; not an actual Activity recreation |
| Gate: productionUnavailableAndNoOrdinaryArmMethod | Production denial and selected method-name inspection; source audit supplies full factory analysis |
| Real: simulatedSuccessAndDistinctTypedEvidence | Fake success, fixed flags, one-shot, forged handle rejection |
| Real: provisionalCallbackThenThrowCannotPublish | Provisional facts discarded by invocation exception |
| Real: noCallbackDeadlineAndNoRefund | Manual clock plus explicit deadline drain; no actual timer delivery |
| Real: aliasErrorAndUnexpectedCallbackContext | Four presence/alias/context refusal branches in loop |
| Real: wrongSubmissionContextStaleReadinessAndUnavailableGate | Pre-start refusal; unavailable isolated gate, not real SDK path |
| Real: delayedDuplicateAndEventInvalidateOnlyOriginal | Sequential delayed callbacks and generic event; no foreign-thread real callback experiment |
| Real: capturedAAndPreparedGraphAreFreshAcrossSeparateOwners | O/D not same as A and zero vias; does not assert cross-owner O/D/position/list reference inequality |
| Real: lastClockReentryAndRollbackRejectBeforeConsume | Owner-event clock reentry and rollback; not readiness-only installed abort |
| Real: readinessLossBeforeNeutralDrainFailsClosedWithoutRefund | Post-invocation readiness loss |
| Real: twoBridgeInstancesShareTheOneGate | Same gate/profile repeated attempt; per-profile rejection alone can explain second denial; gate CAS tests/source supplement |

BOnlyDisabledAdapterTest's preserved 17 tests provide stronger separate graph reference/stage checks; BOnlyFakeOperationTest's preserved31 include D-117/D-119 deterministic ingress/closure tests. LivePlanningInputLeaseTest39 covers inherited profile/lease mechanics. These are not a substitute for missing real-owner F1/F2/F3/F4 coverage. In particular real Timing.scheduleDrain always returns true, and scheduled timeout handles are recorded rather than executed. No tests demonstrate real SDK callback thread/lifetime, full app interval once, factory acceptance, SAME_CONTEXT or atomicity.

## 8. Decision table (request §65)

YES/NO is scoped to current admitted source; qualifiers are part of each answer.

| Question | Answer |
|---|---|
| Concrete D-126 defect found? | YES, F1 selected; F2/F3/F4 also recorded |
| Product/runtime bridge reachable? | NO |
| Production readiness issuer? | NO |
| Production permit issuer? | NO |
| Production gate arm/reset path? | NO |
| Test gate reaches fixed production receiver? | NO |
| Test readiness bypasses production gate? | NO |
| Exactly one NEW B-only expression? | YES; three historical expressions separately |
| Fake/real kinds isolated? | YES |
| Every existing owner authority event retires real op? | YES; readiness-only controller change is not an owner event, F2 |
| Captured A exact and private? | YES |
| Comparator cleared on explicit terminal paths? | YES; F2 is nonterminal; total callback-held A release NO, F4 |
| Raw candidate B retained? | NO |
| New candidate KNTrip getter used? | NO |
| New raw KNError details used? | NO |
| Callback ingress owner-independent/nonblocking? | YES for ordinary implementation, not arbitrary injected timing |
| Drain scheduling failure fail-closed? | NO, F1 |
| Timeout targeting sound? | YES; termination/liveness has F2/F3 gaps |
| Timeout delay extends authority? | NO |
| Gate CAS local/nonreentrant? | YES |
| Concrete post-consume stale external seam? | NO found in fixed current path; trusted production readiness absent |
| Gate refund/rearm? | NO |
| Multiple production bridge instances share gate? | YES |
| Activity recreation replenishes budget? | NO |
| Process restart auto-arms? | NO |
| App-wide once enforced? | NO |
| Existing legacy paths outside gate? | YES |
| Real diagnostic nonauthority? | YES; F1 makes positive diagnostic unreliable but cannot grant execution |
| Sanitization sound? | YES for owner/bridge emitted results, not arbitrary fabricated String DTO |
| D-126 284 bounded evidence preserved? | YES |
| Current S needed next? | NO |
| Synthetic S needed next? | NO |
| Physical evidence needed next? | NO |
| Real SDK execution needed next? | NO |
| Call authorization justified now? | NO |

## 9. Preserved global state

Version0.5.21/code50; MASTER/PHASE v1.5; G6-ACTIVE=OPEN; G6-EXEC=OPEN; planning_dispatch=false; Fuel mutation/execution OFF. Current S=NO, synthetic S=NO. Factory acceptance UNPROVEN, SAME_CONTEXT_UNPROVEN, atomicity UNPROVEN. Active KNTrip untouched; A-remain non-arithmetic. Maximum future real claim remains B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY, never usable planning/factory acceptance. Full station-required/DEFAULT/CURRENT_LIVE refusal remains. MASTER, PHASE, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged.

## 10. Exactly one selected next task

**A — GPT-6 Sol Medium: narrow D-126 real callback drain-scheduling failure / completion arbitration repair (F1 only).**

First guard main against the commit containing this audit; STOP on mismatch. Read this audit/D-125/D-126 and preserve F2/F3/F4 as outstanding, without bundling their independent repairs. Limit source changes to the real callback handoff/owner completion and the smallest inseparable neutral helper if needed, plus focused fake/offline tests and necessary provenance. Do not alter production readiness/gate issuance, fixed receiver, MainActivity/KNApplication/G4, legacy exclusion, graph/policy, source visibility or product behavior.

Required invariant: positive reconciliation requires a resolved successful neutral scheduling handoff; scheduling rejection/exception/closure observed before completion wins permanently. Completion versus retirement needs an explicit linearization, not merely a separately checked flag. The next owner turn or available timeout must perform targeted failure cleanup for the rejected scheduling outcome; no owner-monitor acquisition/wait in raw ingress, no raw object transport, no retry/refund, no effect on replacement.

Minimum evidence: deterministic fake-only F1 interleaving and inverse order; scheduling false before facts are read; rejection while owner holds already-read facts; unresolved handoff cannot publish; asynchronous scheduling exception; explicit predeadline owner drain and at-deadline timeout; duplicate/late callback, event/replacement isolation, provisional callback-then-throw, comparator closure and gate no-refund. Preserve D-117/D-119 fake closure/ingress, kind isolation and all284 relevant historical tests. Source scan must retain product callers/production issuers zero and the fixed one-new/three-existing factory inventory. Report new inventory and exact-head offline/unit/compile evidence honestly, including upload/overall status; no SDK/device invocation.

A later review must reassess this repair and all recorded open findings before selecting further prerequisites. This audit performs no implementation and no successor work. Commit only this focused audit and necessary CURRENT_HANDOFF / TEST_STATUS / FUEL_DETOUR_CONTRACT updates, verify remote main, then STOP.
