# Phase 5 G6 — D-120 post-D-119 test-hook isolation design/evidence audit

Date: 2026-09-23. Guarded main: `9d535851ac86fe59591b102b156152025a9e4b91`. D-119 implementation: `f94b1bd1afc91aa74d3c933b044f96a4900685da`.

**AUDIT / DOCUMENTATION COMPLETE. No concrete D-119 defect found in the ordinary ASRA construction/call-path boundary. Select B: exactly one disabled B-only adapter/orchestrator with an injected fake factory port and zero compiled real factory path, GPT-6 Sol Medium.** No source/test modification, test/build execution, SDK/provider call or physical work in this audit.

## 1. Evidence, scope and qualification

Read MASTER/PHASE v1.5 → CURRENT_HANDOFF → D-119 provenance and exact implementation source/tests → unchanged BOnlyFakeOperation → run 35893131008 and job 107290276481/log → D-118 audit → D-117 provenance and exact source/tests → D-116 audit/D-115 provenance → D-114 adapter/context/lifetime audit → D-111 profile source/provenance → D-109/D-107 retirement → D-103/D-105 isolation evidence → Fuel contract/TEST_STATUS/DECISIONS. Also inspected current O and D reconstruction source and Gradle metadata.

The guarded recursive tree is complete; no AGENTS.md or Java source is present. All 24 Android main Kotlin files and 12 test Kotlin files were read/searched for observer construction, factories, hook forwarding, mailbox creation and equivalent references. D-119 changes only constructor/companion declarations and the test fixture plus one new test. Text before the observer declaration and its body from Continuity onward are exactly equal to D-117. BOnlyFakeOperation.kt is exactly equal to D-117. No audit test/build or new PASS count is claimed.

Important scope: ordinary/public **Kotlin/Java source construction** and the actual ASRA production call graph are the boundary. Arbitrary JVM bytecode, reflection, or deliberate use of the explicitly internal test factory is not a security threat model this repair promises to exclude. A JVM-public synthetic helper can exist without being an ordinary source constructor. The internal factory's mangled member can be called deliberately from Java; it is not JVM-private and need not require reflection. These facts are disclosed below, not treated as proof of a deployed injection path.

## 2. Actual Kotlin construction and defaults

ActiveGuidanceSnapshot.kt:471–494:

- Private primary constructor: String processEpoch, Function0<Long> monotonicNanos, nullable Function0<PlanningBoundaryClockSample> liveClock, Function0<Unit> beforeBOnlyReservationCasForTest. It has **no default arguments**.
- Public secondary constructor: processEpoch defaults to UUID.randomUUID().toString(); monotonicNanos defaults to System::nanoTime; liveClock defaults to null. It delegates with those same three values and literal `{}` for the fourth.
- Internal companion factory: withPreReservationCasHookForTest(processEpoch, liveClock, beforeReservationCas) calls the private primary with System::nanoTime and the per-instance supplied scheduling hook. It is neither inline nor @PublishedApi/@JvmStatic/@JvmOverloads/@JvmName.
- Observer class is final by Kotlin default, with no all-open plugin/configuration. The hook property is private val; no setter, delegate, service lookup, thread-local, mutable companion field or overridable provider participates.

An ordinary Kotlin call cannot select the private four-argument constructor. Supplied clock functions continue to be clocks; none is forwarded as the timing hook. Clock fallback remains liveClock?.invoke() ?: PlanningBoundaryClockSample(processEpoch, monotonicNanos()) at 1561–1562. Defaults are evaluated once for construction and delegated unchanged. No extra epoch or extra clock sampling is introduced. All existing 0/1/named-argument ordinary Kotlin users compile in D-119 CI. No Java source user or published precompiled-library compatibility requirement exists; this is not a promise of binary compatibility with the intentionally removed four-argument API.

## 3. JVM constructor and companion audit

Evidence method: source-to-JVM mapping using actual declarations, successful D-119 reflection/signature test, configured AGP dependency metadata and Kotlin/OpenJDK compiler sources. D-119 run artifacts endpoint returns **0 artifacts**. No exact classfile was downloaded/disassembled and no replacement compilation was performed. The generated descriptors below are **compiler/source-derived**, not claimed to be a javap transcript.

Build metadata pins AGP 9.3.3, Java 17 source/target, no separate Kotlin plugin or override. Its public POM declares kotlin-gradle-plugin 2.2.10. Inspected the v2.2.10 JVM accessor generator and method flag/default-stub generation. This identifies the configured compiler lineage, not an independently recovered resolved compiler binary hash.

Use F0=erased kotlin.jvm.functions.Function0 and M=kotlin.jvm.internal.DefaultConstructorMarker.

| Constructor/member | Derived visibility/shape | Ordinary source exposure |
|---|---|---|
| Primary (String,F0,F0,F0) | private, non-synthetic; no default mask | Hook parameter inaccessible through ordinary constructor calls; existing compiled test checks private |
| Secondary (String,F0,F0) | public, non-synthetic | The two F0 parameters are clocks, not pre-CAS hook; fixed no-op delegation |
| Secondary default helper (String,F0,F0,int,M) | public synthetic default stub | Mask controls only epoch/two clock defaults; cannot select a scheduling hook even if invoked through nonordinary machinery |
| Private-constructor access helper (String,F0,F0,F0,M) | public synthetic accessor for companion access | Carries the hook but is a compiler helper excluded from ordinary Java constructor resolution and absent as a public Kotlin declaration |
| Companion.withPreReservationCasHookForTest plus module suffix | JVM-public mangled internal member returning observer | Explicit internal test entry; deliberately callable by Java using the mangled name, not a JVM security barrier |
| Companion static forwarding aliases | No @JvmStatic/public alias in source | No ordinary enclosing-class factory alias is introduced |

Kotlin's JvmSyntheticAccessorGenerator.makeConstructorAccessor creates a public forwarding constructor, copies original parameters and appends a nullable marker. FunctionCodegen marks synthetic-origin and default-stub methods ACC_SYNTHETIC. OpenJDK 17 Resolve.LookupFilter excludes synthetic candidates during ordinary method/constructor lookup. Thus a public synthetic access constructor with hook exists in the derived surface, but passing null as a marker does not make it an ordinary Java source API. The marker itself is not a secret or permission token. Reflection or directly authored bytecode can reach JVM-public helpers; that is outside the accepted product guarantee.

No extra no-argument Java overload is needed to establish the result: MainActivity's Kotlin no-arg source call is lowered through defaults. The audit does not infer all Java overloads from that Kotlin call. Any generated zero-argument convenience cannot accept an injected hook. There is no @JvmOverloads annotation that exports additional hook-bearing overloads.

The companion method is a different case from synthetic constructors: internal name mangling does not make its public JVM method uncallable from Java. A deliberately written Java call to the mangled Companion test factory can supply timing code without reflection. This is the explicitly accepted internal/module test arrangement, not a normal public constructor/alias or an actual ASRA production caller. No general claim that *all public JVM members are hook-free* is made. Under the task's ordinary ASRA production API/call-path definition, no new concrete blocker follows solely from that known internal boundary.

Primary source references (read-only):
- [Kotlin Java interop visibility/static methods](https://kotlinlang.org/docs/java-to-kotlin-interop.html#visibility).
- [Kotlin ACC_SYNTHETIC/source visibility documentation](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-jvm-synthetic/).
- [AGP 9.3.3 POM](https://dl.google.com/dl/android/maven2/com/android/tools/build/gradle/9.3.3/gradle-9.3.3.pom).
- [Kotlin v2.2.10 JVM accessor generator](https://raw.githubusercontent.com/JetBrains/kotlin/v2.2.10/compiler/ir/backend.jvm/src/org/jetbrains/kotlin/backend/jvm/JvmSyntheticAccessorGenerator.kt).
- [Kotlin v2.2.10 FunctionCodegen](https://raw.githubusercontent.com/JetBrains/kotlin/v2.2.10/compiler/ir/backend.jvm/codegen/src/org/jetbrains/kotlin/backend/jvm/codegen/FunctionCodegen.kt).
- [Kotlin v2.2.10 default argument lowering](https://raw.githubusercontent.com/JetBrains/kotlin/v2.2.10/compiler/ir/backend.jvm/lower/src/org/jetbrains/kotlin/backend/jvm/lower/JvmDefaultArgumentStubGenerator.kt).
- [OpenJDK 17 Resolve](https://raw.githubusercontent.com/openjdk/jdk17u/master/src/jdk.compiler/share/classes/com/sun/tools/javac/comp/Resolve.java), LookupFilter.

## 4. Signature-test quality and complete call sites

ordinaryPublicConstructionCannotAcceptPreCasSchedulingCode checks non-synthetic public constructors have at most three arguments, finds the non-synthetic four-argument constructor and asserts private, and constructs through Kotlin's ordinary no-argument route. Its successful D-119 compiled suite supports those assertions. It does not enumerate synthetic helpers, inspect companion visibility, or prove every hypothetical future three-argument API harmless. Those are source/compiler audit responsibilities. Ignoring synthetic constructors is appropriate to the ordinary source-call claim here, not proof they do not exist or are uninvocable by reflection. No observed hidden ordinary callable constructor defeats the test.

| Occurrence group at guarded main | Classification |
|---|---|
| MainActivity.kt:153 ActiveGuidanceObservationState() | One production consumer, ordinary path |
| Observer 471–492 | Private primary/public secondary/factory definition and private delegation; factory body is not a production activation caller |
| Observer 518 BOperation default mailbox; 958 explicit mailbox with instance hook | Internal allocation/forwarding; ordinary observer has fixed no-op |
| BOnlyFakeOperation.kt:28–29,47 | Internal mailbox declaration/private hook slot/pre-CAS invocation |
| ActiveGuidanceSnapshotTest.kt:104,413,454,465 | Four ordinary test construction sites |
| LivePlanningInputLeaseTest.kt:137,706 | Two ordinary test construction sites |
| BOnlyFakeOperationTest.kt:56,142 | Ordinary fixture construction and ordinary API-test construction |
| BOnlyFakeOperationTest.kt:58–59 | One internal factory call in explicitly non-null-hook fixture branch |
| BOnlyFakeOperationTest.kt:646,700 | Two hook-enabled observer fixture expressions; first covers EVENT/PROFILE/PARENT/TIMEOUT |
| BOnlyFakeOperationTest.kt:541,588 | Two direct mailbox timing-hook tests |
| BOnlyFakeOperationTest.kt:572 | Default mailbox inverse-order test |

Production nondefault observer hook calls = **0**; internal test factory callers in main = **0**. No main factory wrapper, subclass, renamed hook, DI/global assignment or reflected construction path found. A compiler-shared stateless no-op lambda is not mutable scheduling state; each test observer retains its own immutable hook reference.

MainActivity trace: ordinary constructor → private primary with fixed no-op → per-operation fresh BOnlyFakeMailbox with that instance function → reserve reads lifecycle → fixed no-op → immutable copy/CAS. MainActivity does not currently invoke the B-only operation at all; this traces the normal observer's possible fake primitive ingress, not a live factory binding.

## 5. Timing tests and authority

The owner-held test uses Fixture() with default null hook, hence ordinary construction. startBOnlyFakeOperation is @Synchronized. Its synchronous fake executor frame still holds that monitor when it starts the worker. Worker calls mailbox reserve, records outcome/error and signals done in finally. Owner requires done.await to succeed, joins/asserts worker finished, asserts no worker error and RESERVED, and only then returns from the executor. Therefore worker ingress completes before owner release. A timeout triggers JUnit AssertionError; owner catches Exception, not Error, so timeout cannot become success. Worker Throwable capture is separately checked. Latches/joins are test-only.

Hook-enabled fixture calls the same private initialization and same mailbox class as ordinary construction, not a replacement implementation. The hook takes no arguments and returns Unit; it receives no facts, mutable lifecycle, owner/lease/profile/operation token, result publisher or privilege. A closure may deliberately capture test-local references and block or trigger normal events, but cannot bypass subsequent exact owner/state/CAS checks. No global shared scheduler, alternate lifecycle or authority constructor parameter was added.

In reserve, hook runs immediately after observing Empty and before CAS, unchanged from D-117. The raw mailbox tests and owner retirement/throw tests latch at precisely this point, retire and assert CLOSED/payloadRetained=false before release, then assert stale/drop and final closure. Finally blocks unblock workers even on failure; failures are not swallowed. Inverse reservation-first, repeated retire and duplicate around close remain unchanged. The replacement-under-paused-CAS tests issue replacement authority but do not themselves run it to completion; older D-115 replacement-operation tests plus unchanged identity logic supply that separate evidence.

## 6. Preserved lifecycle, defaults and zero dispatch

D-117 mailbox text is unchanged. One AtomicReference contains Empty, Reserved(copied immutable Booleans), or fact-free Closed. Successful compareAndSet(Empty,Reserved(copy)) linearizes reservation; getAndSet(Closed) linearizes retirement. There is no Closed-to-open transition, separate retired flag or nullable reset. Reservation-before-retirement is cleared; pre-CAS retirement makes the later CAS fail. Duplicate callbacks cannot replace the first failure or refill Closed. Transient stack/allocation references are not mailbox-owned retained payload.

The observer body after construction is also unchanged: one new private owner token per instance, exact retained parent/profile records and opaque operation, one consumed profile/one invocation, same-owner final preflight/install/invoke, normal-return gating, inherited clock/deadline, first-response and nullable/error/alias/context precedence, event/supersession/counter/clock retirement and targeted stale cleanup. The constructor move has no alternate authority initialization branch. Sanitized diagnostics and state-only probe are unchanged. Test reflection reads private operation/mailbox fields and the new test inspects modifiers; it neither writes lifecycle nor changes constructor accessibility.

Changed-production-source review finds zero new factory/route/provider/config/guidance/waypoint/Fuel path, real executor or SDK graph construction, and no diagnostic hook identity/lambda string/thread/reflection member/raw exception. Existing Phase 2 factory calls remain historical and untouched; zero real path here means the audited D-119 change and the future new adapter, not erasing unrelated existing navigation.

## 7. D-119 test and CI evidence preserved

Run 35893131008, exact implementation f94b1bd1afc91aa74d3c933b044f96a4900685da, job 107290276481: model contracts PASS; Android unit PASS (BUILD SUCCESSFUL in 55s); debug compile PASS (BUILD SUCCESSFUL in 18s); artifact upload FAIL (Artifact storage quota has been hit); overall FAILURE. Read fresh run/jobs/logs, no rerun.

**SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**

1 new + 30 preserved focused = 31; other relevant 218 = O13 + live/profile39 + coordinator35 + request29 + D16 + conversion15 + config26 + station24 + observer21. Combined **249 relevant / 0 FAIL**, compiled @Test inventory plus successful Android unit step, not per-case CI transcript. The complete current Android test inventory is 294; 45 Fuel input/reachability tests are outside the inherited 249 relevant subset, not new D-119 cases. D-120 adds no executed tests. D-117's historical 248 stays attributed to its own run; D-115 did not cover D-116's race.

## 8. Exactly one next slice — B, disabled B-only adapter

No narrower concrete constructor/mailbox/authority defect was found. Select GPT-6 Sol Medium implementation of one small internal disabled B-only adapter/orchestrator, **not a real factory bridge**. This composes the already bounded D-111 scalar profile, D-113 O recipe, D-093 D recipe, zero-vias/null-csId and D-115/D-117/D-119 operation boundary.

Minimum future source scope:
- New BOnlyDisabledAdapter.kt (repository-equivalent name allowed), containing internal attempt/graph type and fake factory port. Graph fields are restricted to fresh O/D/position objects, fresh empty mutable vias and null csId; no active KNTrip or raw callback trip.
- Existing ActiveGuidanceSnapshot.kt only if a narrow owner-bound entry is needed; reuse current profile preflight and start/drain primitive, do not add a second owner or rewrite lifecycle.
- Existing O/D reconstruction files only if a small internal helper extraction is necessary to reuse exact recipes/readback. Do not turn ForTest methods into normal production dependencies, change frozen recipes, or expose a new public scheduling/SDK factory API.
- One focused BOnlyDisabledAdapterTest.kt plus strictly necessary regression adaptations and provenance/status/contract/handoff docs. No MainActivity wiring.

The fake factory port is an interface requiring explicit injection, with concrete **factory-port** implementations only in test source. Its input is the private/internal per-attempt constructed graph. Its callback transports existing immutable BOnlyFakeFacts (or mechanically converts a neutral fake result to them); no KNTrip/KNError callback type, SDK getter, raw-object queue/lifetime or context guarantee. A narrow adapter closure may connect this port to BOnlyFakeExecutor; it is not a concrete real factory implementation. No default production implementation, disabled SDK lambda, runtime enable flag or service lookup.

Required exact order:
1. Validate exact current owner/parent/profile handles and retained record relationship enough to select frozen scalars; diagnostic status alone is never authority.
2. Construct NEW O and position from frozen converted Int scalars with D-113 recipe.
3. Read/check full D-113 projection.
4. Construct NEW D and position from supported frozen D projection using D-093 rules.
5. Read/check exact D projection.
6. Allocate NEW private mutable empty vias; enforce zero-vias and csId=null policy.
7. Finish mappings/readback and prepare graph/port closure resources before final owner preflight.
8. Enter current observer owner turn; exact parent/profile/event/clock/deadline final preflight.
9. Install/consume current B/TRIP_CREATE operation through existing primitive; final no-seam ownership/clock check.
10. Invoke injected fake factory port exactly once under that same turn. No real factory.

Do not invoke after a detached positive preflight return. No constructor/readback/log/UI/suspend/post/test scheduler between the primitive's final check and port invocation. Production callback reserve remains owner-independent; do not install pre-CAS hooks through the normal route.

Every graph is one attempt only: no active O/D or vias reuse, no global cache, no B/V sharing, no reuse after rejection/throw/timeout. Event, parent/profile supersession or failed final preflight discards the entire graph with zero invocation; never refresh only O or extend deadline. Local references/resources must not survive as renewed authority or appear in diagnostics. Completion retains neutral facts only; no graph/SDK object is added to mailbox payload. One exact profile invokes at most once even under concurrent preparation.

Constructors/public POI projection are the already-approved bounded offline reconstruction work; the new adapter must be structurally incapable of real KNSDK factory execution. New/changed adapter production source contains ZERO makeTripWithStart reference or method path, including unreachable/false-flag code, and no MainActivity binding. Existing ordinary navigation source is untouched. No route/V/config setter/provider/guidance/waypoint/Fuel dispatch or planning_dispatch=true.

## 9. Minimum future tests/evidence — not executed now

- Exact valid profile → fresh graph → final owner preflight → one fake invocation; copied/foreign/tampered/stale authority rejects, one-profile/one-invoke under reentry/concurrency.
- Exact O projection and supported D projection, independent new POIs/positions, new mutable empty list, null csId, profile/source immutability and graph independence between attempts.
- Deterministic event during O construction/readback, D construction/readback, vias creation and final preflight; parent/profile supersession, timeout/clock rollback/epoch/throw: entire graph discarded, zero invocation and no reuse/O-only refresh.
- Construction/projection mismatch or operational exception fails closed without a factory call; sanitize reason, clear references and preserve existing authority cleanup.
- Synchronous provisional callback, delayed/foreign callback and owner-held foreign ingress, duplicates/first-failure, callback-then-throw, throw-before-callback, no callback and timeout; nullable matrix/alias/context/deadline semantics reuse current primitive.
- Preserve D-119 ordinary constructor isolation and all eight D-117 deterministic closure schedules; no new public test scheduling seam/global state.
- Static source/callsite boundary: no concrete factory-port implementation outside tests, no compiled real factory reference in adapter, no MainActivity entry, route/V/config/provider/Fuel work or diagnostic raw object/identity.
- All 249 inherited relevant regressions; actual new counts after execution only. Exact implementation CI model/unit/debug compile/upload/overall reported separately; no artifact quota remediation.
- Necessary docs commit and remote verification, then exactly one **post-adapter design/evidence audit** successor and STOP.

## 10. Deferred real evidence

Universal callback-thread contract NOT ESTABLISHED, KNTrip getter affinity UNKNOWN, post-callback semantic lifetime UNKNOWN. D-114's pinned main-post observation is static-only. These do not block the fake disabled adapter and do not authorize SDK callbacks/getters/raw-object retention.

Later order: this audit → disabled adapter implementation → post-adapter audit → exact one-call authorization plus executable/environment provenance → separately authorized factory characterization. Do not combine those gates. Maximum first eventual real claim remains B_FACTORY_CALLBACK_TRIP_PRESENT_DIAGNOSTIC_ONLY unless later evidence authorizes more; no start/goal/vias readback or usable/private retained B yet. Current/synthetic S, provider acquisition, physical evidence, executable provenance, real call authorization and artifact quota repair are not next-slice prerequisites.

## 11. Decision table

YES for JVM construction closure means the ordinary source-call boundary in §3; it does not deny public synthetic helpers or deliberate mangled internal access.

| Question | YES/NO |
|---|---|
| Concrete D-119 defect found? | NO |
| Public Kotlin constructor hook exposure closed? | YES |
| Public JVM constructor hook exposure closed? | YES — ordinary source API; helper qualification §3 |
| Synthetic/default constructor bypass exists? | NO — ordinary source; reflective/bytecode helper invocation not excluded |
| Internal test factory used by production main source? | NO |
| Internal test factory ordinary-public risk? | NO within the accepted internal/source boundary; Java mangled callability explicitly retained |
| Global/mutable hook exists? | NO |
| MainActivity ordinary path fixed no-op? | YES |
| Owner-held foreign callback ordinary construction? | YES |
| Owner-held callback ordering proven? | YES — bounded test ordering, not SDK guarantee |
| Adapted pre-CAS tests still pause before CAS? | YES |
| Hook-enabled tests use production mailbox? | YES |
| D-117 atomic lifecycle preserved? | YES |
| D-116 race remains closed? | YES — bounded |
| Constructor/default clock semantics preserved? | YES |
| Owner/profile/operation authority unchanged? | YES |
| One profile/one invocation preserved? | YES |
| Sanitization preserved? | YES |
| Zero real dispatch preserved? | YES |
| D-119 249 relevant bounded PASS preserved? | YES |
| Current S required before next slice? | NO |
| Synthetic S required before next slice? | NO |
| Callback/lifetime uncertainty blocks disabled adapter? | NO |
| Call authorization required before next slice? | NO |
| Executable provenance required before next slice? | NO |
| Physical evidence required next slice? | NO |
| Real SDK execution required next slice? | NO |

## 12. Preserved stop boundary

Version 0.5.21/code50; MASTER/PHASE v1.5; Astra designs/Sol implements/Luna assists; runtime LOCAL/CODE → GPT-6 Luna → GPT-6 Sol → GPT-6 Astra unchanged. G6-ACTIVE OPEN, G6-EXEC OPEN, planning_dispatch=false, Fuel waypoint mutation/execution OFF. B_FACTORY_INPUT_OBJECT_GRAPH_OFFLINE_ELIGIBLE bounded closed; actual factory acceptance UNPROVEN. Active KNTrip untouched, fresh B != active A, A-remain non-arithmetic, SAME_CONTEXT_UNPROVEN, atomicity UNPROVEN. Full Fuel station-required boundary and DEFAULT/CURRENT_LIVE refusal preserved.

Only this audit, CURRENT_HANDOFF, TEST_STATUS and Fuel contract change. No new general policy, so DECISIONS unchanged. MASTER, PHASE PLAN, COST_LEDGER, LEARNING_DATA_FLYWHEEL and DRIVE_AWARENESS_ROAD_INTELLIGENCE unchanged. Exactly one active NEXT EXACT TASK: §8 disabled B-only adapter implementation, with §9 evidence and post-adapter audit successor. STOP after docs commit and remote-main verification.
