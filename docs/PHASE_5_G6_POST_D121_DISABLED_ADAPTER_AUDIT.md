# Phase 5 G6 — D-122 post-D-121 disabled-adapter design/evidence audit

Date: 2026-09-24. Guarded main: b2dd4fc4d5c58ce68a3c2dc669d7362828c3200a. D-121 implementation: 703b26a14fd818099ab612c1fe524d0b67a9abd7.

AUDIT / DOCUMENTATION ONLY. No Android/test modification, test execution, build, SDK call, APK/install, physical work, provider, AWS/secret or quota action.

## 1. Verdict and earliest blocker

**One concrete, bounded D-121 graph-integrity defect exists in the explicitly injected internal graph-stage test path. Select A: isolate the scheduling hook from mutable O/D references.** This is not a product-runtime vulnerability: ordinary create() fixes no-op, there is no product adapter caller, and no main concrete factory port or real factory bridge exists.

The immutable profile and final owner authority checks are sound. The missing property is different: after successful O/D projection checks, an earlier graph-stage callback may still hold the mutable SDK POI and change it before the fake port is entered. The final owner operation checks the immutable profile/parent, not the prepared graph, so it cannot detect this alteration. This is a source-traced counterexample, not a newly run test or an inference from missing combinatorial coverage.

Why this is a repair rather than merely an untrusted-port disclaimer: D-120 permitted a minimal internal scheduling arrangement for event timing, and D-121 uses it before the port boundary as its principal adapter evidence path. The current arrangement additionally exports live mutable graph inputs across validation. A fake port deliberately mutating its input after invocation is outside the preparation guarantee; a preparation hook altering already-validated input before invocation crosses that guarantee. Ordinary no-op correctness is preserved, but does not prove the same graph invariant for the currently admitted hook-enabled adapter path. Do not promote the 14 passing tests to unconditional prepared-graph integrity.

## 2. Exact source counterexample — not executed

Source anchors:
- BOnlyDisabledAdapter.kt:23–40 stores graphStageForTest and supplies it through the explicitly internal withGraphStageForTest factory; ordinary create binds a fixed no-op.
- BOriginConstructorProjection.kt:64–73 passes the newly constructed origin to stage("O_READBACK", candidate), then checks the projection and returns that same mutable candidate.
- SupportedDestinationReconstruction.kt: the D_CONSTRUCTION/D_READBACK stages execute later; D_READBACK exposes the fresh destination before D's projection comparison.
- BOnlyDisabledAdapter.kt:69–99 keeps the checked origin locally, constructs/checks D and vias, runs BEFORE_FINAL_PREFLIGHT, then calls the owner primitive with a closure over the graph.
- ActiveGuidanceSnapshot.kt:924–995 checks exact profile/parent/event/deadline and invokes the closure; it has no prepared-POI parameter or projection comparison.

Deterministic source schedule:
1. Obtain one exact valid authority; keep owner, input and clock unchanged.
2. At O_READBACK, the test hook saves the KNPOI reference without modifying it. O projection passes.
3. At D_READBACK (or BEFORE_FINAL_PREFLIGHT), the same hook changes the saved O.linkFilterType from None to another pinned enum value. D remains correct and its projection passes.
4. Vias is new/empty and csId null. Final owner preflight still accepts the unchanged exact frozen profile.
5. The port receives the modified origin. If it reserves the usual good neutral facts and returns normally, the result is B_DISABLED_ADAPTER_FAKE_COMPLETE_DIAGNOSTIC_ONLY.

D-121's existing mismatch test demonstrates that the typed linkFilter setter is available, but changes the POI before its own comparison. It does not cover the later mutation above. The D analogue saves the destination at D_READBACK, then alters it at VIAS_CREATION/BEFORE_FINAL_PREFLIGHT. No reflection, foreign handle, altered profile, real factory or malicious factory-port mutation is needed. The injection is deliberately test-only; ordinary production create has no such export.

The graph wrapper is not stored in an adapter field. An injected hook closure can nevertheless retain exposed O/D transitively, including after preparation failure. That is external hook behavior, not a new currentGraph cache or a mailbox/result payload. Removing the mutable export addresses this additional lifetime ambiguity without promising GC or preventing a fake port from retaining its own input.

## 3. Authority capture, deep immutability and final binding

The first preflight is scalar-selection eligibility only. It requires currentBProfile, exact currentLiveLease, exact retained parent/profile record identities, and handles matching owner/parent/profile tokens. It then checks live input and bRecord(parent.record) equivalence. Equal copies, status strings, foreign/stale handles and detached diagnostics cannot authorize preparation or final invocation.

Deep immutability was checked by reachable declared types, not by the presence of data class:
| Reachable record | Actual content |
|---|---|
| BFactoryMechanicsInput | val-only versions/policies, counts, timing, nested value records |
| PlanningOriginRecord | Double source/error, Int converted coordinates, String policy; all val |
| PlanningDestinationRecord | val projection/status/version |
| ActiveGuidancePoiObservation | val ActiveGuidanceRead<Int/String> plus extension enum |
| ActiveGuidanceRead<T> in this profile | val enum state and nullable immutable Int/String/Boolean values; no list instantiation in profile |
| PlanningConfigurationRecord | val projection, priority String, avoid Int, useMultiRoute Boolean, status/version |
| ActiveGuidanceRouteConfigurationProjection | val wrappers over Strings, Booleans and Ints only |
| PlanningLineageRecord | val String epoch and Long counters |
| PlanningNoWaypointRecord | val strings/enums/booleans/nullable counts, no actual vias list |
| Parent LivePlanningInputRecord | same immutable subrecords plus val scalar active-remaining record |

No mutable var, array, MutableList, SDK object or mutable nested wrapper is reachable through these records under normal Kotlin/Java APIs. Generic ActiveGuidanceRead can hold lists elsewhere in SDK observations; those are not the profile's concrete type graph. Its final data classes are not custom mutable subclasses. copy() produces a different object; reflection/Unsafe is outside this accepted source boundary. bRecord defensively copies nested wrappers. The temporary list used by configuration.complete is computed, not stored.

Therefore there is no scalar/profile same-identity mutation TOCTOU, and no fingerprint/version/hash repair is needed. In the ordinary no-op preparation path, fresh checked O/D correspond to stable profile scalars, and final exact identity/policy checks establish binding. **Across the current custom-hook path, graph-to-profile binding is not guaranteed** for §2's independent mutable graph reason.

Initial preflight does not consume a profile, install a B operation, allocate a durable generation or change created/deadline/budget. It is not literally side-effect-free: transient attempt ownership is installed/cleared, lastLiveClockNanos advances on successful samples, and invalid clock/live input can retire the exact parent. A later graph failure alone leaves the profile unconsumed; external invalidation still takes effect. Cleanup targets captured identities and cannot clear a replacement.

## 4. Recipes, ownership and lifetime

O helper uses the same private D-113 constructor and expected/public projection functions as characterize: B_ORIGIN_DIAGNOSTIC; exact frozen converted Int x/y; null address/poiId/RPFlag constructor input; no setter repair. Comparison covers x/y, null address/poiId/indoor, RPFlag "*", None link filter and Destination type. Exception/mismatch before owner start gives sanitized rejection and zero call.

D helper shares the original supported reconstruction body and projector. It admits the same typed fields, rpFlag handling and null indoor extension, performs only approved linkFilterType/destinationType setters, and checks exact supported projection. The original two-argument reconstructWithProjector signature was restored after the first intermediate compile failure. No private linkId, reflection, arrival/road-link semantics or broader support was introduced. Inherited Throwable handling in D was not newly introduced by D-121.

Each construction allocates new O/D/position; no profile SDK references exist. Each attempt allocates mutableListOf<KNPOI>(), not active/profile/passed vias, emptyList singleton or cached list. csId is explicitly null; this is policy/type preparation, not behavioral neutrality. Configuration, priority, avoid and useMultiRoute remain UNAPPLIED_PROVENANCE_ONLY.

BOnlyPreparedGraph contains only origin, destination, mutable vias and nullable csId, all val references. The referenced SDK objects/list are mutable, not immutable objects. No owner/lease/profile/operation token, active KNTrip/route/provider or authority Boolean is passed to the port.

Adapter fields are owner, injected port and hook. The local executor closure holds this adapter and graph only for the owner call; the owner does not store executor. BOperation stores profile/parent/mailbox/scalar state, no graph. Completion is the mailbox reserve method reference; neutral facts are copied into one atomic lifecycle cell. Result stores only labels and optional opaque operation handle. No currentGraph/lastGraph/pendingGraph/history exists.

Ordinary no-op preparation makes no application mutation after each successful comparison and before port entry. After entry a fake port can retain or mutate O/D/vias and reserve facts anyway. Its neutral success is not a shape attestation, preservation guarantee, usable B or real factory acceptance. The valid test's add/clear proves list mutability, not port preservation. Deliberate port retention is outside adapter-owned retention; neither immediate collection nor immutability is claimed. The additional pre-port hook export in §2 must be repaired.

## 5. Source visibility and full call-site scan

Read all 44 Kotlin/Java/Gradle/XML source/build files and 59 additional Swift, JS, PowerShell, YAML/JSON/plist files in the guarded tree; no read failures. Documentation references are non-executable. No AGENTS.md is present. D-121 delta contains only the four stated source/test files plus its four docs.

| Symbol/category | Exact findings |
|---|---|
| BOnlyDisabledAdapter(...) | Two constructor expressions in its companion: create fixed no-op; withGraphStageForTest forwards test stage |
| BOnlyDisabledAdapter.create callers | 0 main, 0 test |
| withGraphStageForTest callers | One test run helper; 0 product/main call sites |
| BOnlyFakeFactoryPort | One internal fun-interface declaration and type annotations in adapter main; concrete SAM lambdas only BOnlyDisabledAdapterTest.kt |
| constructCheckedForAdapter | One definition and one adapter call; no product entry |
| reconstructForAdapter | One definition and one adapter call; no product entry |
| MainActivity / guidance / service / receiver / worker / ViewModel / backend bridge | 0 runtime adapter reachability |
| New/changed main files real factory symbol / KNTrip / KNError / dispatch=true | 0 |
| Existing Phase2 navigation and owner/mailbox | Unchanged in D-121 |

Private constructor and internal factories give the intended ordinary source boundary. A Kotlin internal class may compile to JVM-public class members; internal companion methods may be mangled/public and synthetic constructor access helpers may exist. No JVM security sandbox, hostile-reflection exclusion or new classfile disassembly is claimed. D-119 observer's ordinary public path remains fixed no-op. The helper stage parameters are internal and the shared D body private; ordinary helper entry has no new public scheduling parameter. This is not a recurrence of ordinary/public D-119 exposure. The found defect is mutable data exported through the deliberate test arrangement.

## 6. Owner operation, callback and diagnostic audit

The prepared executor is passed to @Synchronized startBOnlyFakeOperation. It repeats exact records/handles/current parent/profile checks, refuses consumed profile or another operation, executes final profile/live/clock preflight, installs BOperation and consumedBProfile, samples the final clock, checks ownership/deadline again, then marks invocation consumed and invokes. There is no graph-stage hook, UI/log, post/queue/suspend or extra external seam between the final check and fakePort.invoke. The earlier BEFORE_FINAL_PREFLIGHT stage is outside that final turn. No graph construction is moved after final validation.

ANY event retires parent/profile/operation. Old preparation cannot invoke after parent/profile replacement and adapter cleanup does not touch replacement. Two valid preparations may exist but monitor serialization plus consumedBProfile permits one invocation only. Failure after installation, pending, terminal callback, timeout or a loser never resets consumption for that profile. Before-operation graph failure can be tried again with a wholly new graph if authority remains valid; it is not a second invocation.

The adapter result is not consumed by any execution API. Owner drain requires the exact operation handle object/token, profile and parent handles/retained records and current private operation ownership; handle alone is insufficient. Diagnostic complete/pending/rejected labels do not grant authority.

Callbacks remain four Boolean BOnlyFakeFacts. Sync reserve is provisional until normal port return. Callback-then-throw fails INVOCATION_EXCEPTION and closes; throw-before-callback likewise closes without retry. Late/duplicate first-response semantics use the same atomic EMPTY/RESERVED/CLOSED cell; no second adapter state machine. Error-with-trip, error-only, missing-trip, alias and context precedence remain owner policy. Delayed/foreign reserve needs no owner monitor or graph; explicit owner drain handles publication/timeout. The owner-held foreign-ingress inherited test remains unchanged.

Clock uses inherited epoch and monotonic nonrollback samples with now < deadline. No grace, TTL, rebase or renewal. Event/clock failures stay identity-targeted. Missing callback remains pending until drain/timeout; adapter does not retain a waiting graph.

Emitted result status/reason strings come only from closed adapter/owner branches; no caller-supplied exception message flows into them. Result rendering omits operationHandle, graph rendering is a fixed REDACTED string, operation handle rendering is redacted. Arbitrary direct construction of a diagnostic string object inside the module is not a claim of an escaping sanitizer for hostile text. No coordinates, destination IDs, object/list identity/hash, raw exception/thread/port identity are emitted by this path.

## 7. Fourteen test groups and their actual reach

All are historical final D-121 execution evidence; no test was executed in D-122.
| Test method | Bounded evidence / limit |
|---|---|
| validGraphIsExactFreshAndOneShotFakeOnly | O public projection, D x/y, stage order, list mutability/null csId, normal sync completion, flags, equal profile and second-call refusal; not arbitrary hook mutation immunity |
| equalScalarsAcrossDistinctAuthoritiesNeverShareGraphObjects | O/D/positions/vias reference inequality for two fresh authorities; test port intentionally retains graphs |
| copiedForeignAndTamperedAuthorityCannotBuildOrInvoke | Equal-copy parent/profile and foreign handles/tampered scope reject |
| eventAtEveryGraphStageDiscardsWholeAttempt | Six stage progress-event schedules yield zero port invocation; not GC evidence |
| parentAndProfileSupersessionDuringGraphPreparationDoNotConsumeReplacement | D-readback replacement rejects old and permits new authority |
| mutationOrReadbackExceptionFailsWithoutConsumingProfile | Exception thrown by stage at six boundaries; subsequent fresh preparation succeeds; not direct forced failure of every SDK constructor/getter |
| originAndDestinationProjectionMismatchRejectBeforePort | Link-filter mutation before each respective comparison rejects; does not test post-check mutation §2 |
| expiredRollbackEpochAndClockExceptionAtFinalPreflightNeverInvoke | Four final-entry clock cases reject |
| readSdkChangeAtFinalPreflightCannotInvoke | Second read changes retained raw route singleton; final owner rejects |
| delayedForeignThreadAndDuplicateFirstFailureUseOwnerMailbox | Foreign delayed first error, duplicate good drop, drain failure, stale completion |
| callbackThenThrowAndThrowBeforeCallbackFailClosed | Both throw orders report INVOCATION_EXCEPTION |
| nullableAliasAndContextMatrixStaysRejected | Five rejection fact combinations; normal success appears in valid path |
| noCallbackTimeoutPermanentlyClosesAndForbidsRetry | Exact deadline, closed ingress and no second invocation |
| concurrentPreparationsConsumeAtMostOneProfile | Two preparations released at final-entry barrier, one invokes; source serialization generalizes one-shot, not exhaustive scheduler testing |

The adapter run helper always uses the internal test factory, including its no-op default; ordinary create() itself has no focused invocation test. Fixed-no-op source inspection is adequate for that narrow claim, not a reason alone to manufacture a blocker. D projection's other fields are checked by shared source and inherited D-093 tests. Profile equal-copy assertion is shallow as a test, but the independently inspected transitive scalar types support immutability. No callback-lifetime SDK guarantee follows from fake tests. §2 is a concrete source schedule beyond these tests, not a retroactive test failure.

## 8. CI and bounded evidence preserved

Freshly read run 35897728395, exact head 703b26a14fd818099ab612c1fe524d0b67a9abd7, job 107305736011 and logs:
- Model interpreter contracts PASS.
- Android unit PASS, BUILD SUCCESSFUL in 1m 27s.
- Debug compile PASS, BUILD SUCCESSFUL in 26s.
- Artifact upload FAIL: Artifact storage quota has been hit.
- Overall workflow FAILURE.

**SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**

Compiled source inventory: adapter14 + inherited249 = 263 relevant / 0 FAIL. Inherited249 = operation31 + O13 + live/profile39 + coordinator35 + request29 + D16 + conversion15 + config26 + station24 + observer21. Full Android inventory308 also includes 45 Fuel input/reachability cases. Counts are compiled @Test inventory plus successful unit step, not testcase-by-testcase transcript or proof §2 is tested.

Intermediate 35897033507 failed test compilation (trailing-lambda signature displacement); 35897379027 executed 308 tests with one incorrect new test stimulus failing. Neither is final PASS evidence. No CI rerun/build/test/quota action occurred in this audit.

## 9. Exactly one next slice — A, internal graph-stage mutable-reference isolation

**GPT-6 Sol / Medium: one bounded fake-only D-121 repair.** Keep ordinary graph construction/recipe, exact owner authority and existing mailbox unchanged. Remove raw mutable O/D/position/list/graph exposure from scheduling hooks. Prefer stage-name-only internal callbacks for event timing, with ordinary construction fixed no-op. Preserve deterministic mismatch evidence using a narrowly scoped immutable projection fault arrangement or fixed test fault modes that cannot export or retain the live KNPOI. Do not merely add one last projection check while an earlier hook can retain a reference and mutate after that check.

Minimum future source scope: BOnlyDisabledAdapter.kt, the two existing O/D adapter helper seams, BOnlyDisabledAdapterTest.kt and only necessary compatibility adaptations/docs. No broad owner/coordinator rewrite. Preserve old public D-113 characterize and D-093 reconstruct semantics and inherited test signatures.

Minimum future evidence:
1. Close §2's O and D escape channels by source/type inspection; deterministic evidence must show hook-visible inputs contain no live mutable POI/position/list/graph.
2. Keep exact normal graph checks, all six event stages, parent/profile supersession, before-operation exception/no-consumption and mismatch fail-closed tests using immutable/fixed fault evidence.
3. Preserve one exact profile/one invocation, same-owner final turn, all callback/throw/deadline cases, D-119 ordinary construction and D-117 CLOSED.
4. Run the actual focused and inherited suites in that implementation slice; report actual counts and model/unit/compile/upload/overall separately. No new executed count is claimed now.
5. Main custom scheduling callers and concrete port implementations remain zero, ordinary create fixed no-op, no real factory/KNTrip callback/MainActivity/runtime switch/route/V/config/provider/Fuel work.
6. Update provenance/status/handoff/contract, commit and verify remote main. Leave one post-repair design/evidence audit and STOP.

No current S, synthetic S, physical evidence, executable provenance or real SDK call is required for this repair. Callback/getter/lifetime uncertainty does not block it.

## 10. Why authorization and real execution remain deferred

Do not select an authorization/provenance contract or real-bridge design as a coequal next task while §2 remains. D-114's non-existent-implementation rule is preserved: D-121's only port implementations are tests; no exact real bridge is reviewed or authorized. After the selected repair and its audit, reassess whether exact bridge shape/disabled implementation review is a smaller prerequisite than an authorization/provenance contract. This audit does not preapprove imaginary bridge code.

Any later authorization must bind the exact reviewed real bridge source/diff plus profile/operation/O/D/list/null-csId and neutral callback policy; approved invocation/context/owner-drain design; one app-level invocation total across any new profiles, zero retry; pinned SDK version/hash; app source/build/tool/signing/version, APK SHA-256 and installed package/version/hash where feasible; device/OS, initialized SDK, environment and cost/network unknown disposition. The current primitive enforces per-profile once-only, not an experiment-wide budget over arbitrarily new profiles; that later contract/control remains to be reviewed. Artifact upload is not the only provenance path. No quota remediation is selected.

Universal callback-thread contract NOT ESTABLISHED; KNTrip getter affinity and post-callback lifetime UNKNOWN. No raw KNTrip queue hop or getters are authorized. An eventual separately authorized first result can be at most B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY: error/trip presence, safe top-level active-trip nonalias fact and approved context fact, normal return/current owner/deadline. No shape readback, usable B, route, context/atomicity or Fuel readiness follows.

## 11. Decision table

YES/NO answers are scoped to ordinary source/API behavior unless the row explicitly covers the admitted test path. The concrete defect and graph binding rows include that path.

| Question | YES/NO |
|---|---|
| Concrete D-121 defect found? | YES — §2 pre-port mutable POI escape through internal test hook |
| Initial preflight is nonauthorizing? | YES |
| Profile/nested data sufficiently immutable? | YES |
| Graph bound to final exact profile across all admitted adapter paths? | NO — ordinary no-op YES; custom-hook counterexample |
| O reconstruction exact? | YES at its comparison |
| D reconstruction exact? | YES at its comparison |
| Fresh O/position independence? | YES |
| Fresh D/position independence? | YES |
| Fresh vias independence? | YES |
| csId null preserved? | YES |
| Graph retained in adapter graph storage after attempt? | NO — injected hook/port may externally retain POIs/input, §2/§4 |
| Mailbox/result retains graph? | NO |
| Production graph-stage hook injection exists? | NO |
| Main concrete fake factory implementation exists? | NO |
| Product/runtime adapter caller exists? | NO |
| MainActivity wiring exists? | NO |
| Initial preflight consumes profile? | NO |
| Graph-preparation failure leaves profile unconsumed? | YES, barring separate owner invalidation; clock baseline may update |
| Event during graph build prevents invocation? | YES |
| Parent supersession isolation sound? | YES |
| Profile supersession isolation sound? | YES |
| Final owner authority preflight sound? | YES; not a prepared-graph recheck |
| No seam between final check and fake invoke? | YES |
| Concurrent attempts max one invoke? | YES |
| Adapter result can grant authority? | NO |
| Operation handle alone grants authority? | NO |
| Callback facts remain neutral-only? | YES |
| Sync callback semantics preserved? | YES |
| Delayed/foreign semantics preserved? | YES |
| Callback-then-throw preserved? | YES |
| Throw-before-callback preserved? | YES |
| Deadline/clock semantics preserved? | YES |
| D-119 ordinary construction isolation preserved? | YES |
| D-117 CLOSED preserved? | YES |
| D-115 operation semantics preserved? | YES |
| Emitted sanitization preserved? | YES |
| Intrinsic unbounded graph cache/retention defect found? | NO; external hook retention is qualified above |
| Zero real factory path preserved? | YES within D-121 scope |
| Zero route/V/config/provider/Fuel preserved? | YES |
| Full Fuel S boundary preserved? | YES |
| 263 relevant bounded PASS preserved? | YES; does not cover §2 |
| Current S required next? | NO |
| Synthetic S required next? | NO |
| Callback/lifetime uncertainty blocks selected repair? | NO |
| Physical evidence required next? | NO |
| Real SDK execution required next? | NO |

## 12. Preserved state and stop

Version 0.5.21/code50; MASTER/PHASE v1.5 and runtime/model policy unchanged. G6-ACTIVE OPEN, G6-EXEC OPEN, planning_dispatch=false, Fuel waypoint mutation/execution OFF. B_FACTORY_INPUT_OBJECT_GRAPH_OFFLINE_ELIGIBLE remains bounded closed for the recipes; this does not close §2's hook-enabled orchestration gap. Factory acceptance UNPROVEN. PlanningRequestRecord.station remains required; DEFAULT/CURRENT_LIVE reject; no adapter result can supply station evidence. Current/synthetic S NO. Active KNTrip untouched, fresh B != active A, A-remain non-arithmetic, SAME_CONTEXT_UNPROVEN, atomicity UNPROVEN.

Only this audit, CURRENT_HANDOFF, TEST_STATUS and Fuel contract change. No new general policy: DECISIONS and cost/learning/road-intelligence/planning docs unchanged. Exactly one active NEXT EXACT TASK is §9; later gates in §10 are not authorized successors. STOP after docs commit and remote-main verification.
