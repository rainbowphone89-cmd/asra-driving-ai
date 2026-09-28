# D233 — Post-D232 failed guidance control / private acquisition boundary design audit

Date: 2026-09-28 UTC (Asia/Seoul same calendar date).
Repository: rainbowphone89-cmd/asra-driving-ai.
Input main: `a8e7ca001130b296c2979eeddcd14e98f0cab7f0`.
Scope: design/evidence/documentation only. **Source0; test0; Gradle0; CI0; SDK execution0.**

## 1. Decision and authority

**Verdict A. TEST-ONLY GUIDANCE INTERCEPTION EXHAUSTED bounded** for the five reviewed candidates, current pinned SDK and existing dependency stack. No remaining complete, supported candidate is established by the available evidence. This is not a mathematical impossibility claim about all JVM instrumentation or proof that every imaginable Shadow variation must fail. D232's actual qualification failure replaces D231 recovery's unexecuted Shadow viability assumption.

A **private production-semantic accepted-guidance acquisition boundary is justified**, with exact placement/signature/lifetime frozen below. It expresses the single SDK acquisition operation owned by accepted custody; it is not an authority issuer or a public test hook. The private outer factory permanently selects the real implementation. Tests can substitute transport only through the existing private reflection fixture pattern. No smaller concrete source blocker is found for implementing this boundary alone; compilation and deterministic execution remain future evidence.

D230 retains authority over accepted-final pair/scope/assembly/compose chronology. Its former “separate guidance prerequisite NO” and D231 recovery's frozen Shadow/full-retry NEXT are superseded by D232 execution evidence and this smaller prerequisite. Other D230 obligations and D215 R1–R5 CLOSED bounded remain active.

**Exactly one NEXT EXACT TASK: DORMANT PRIVATE ACCEPTED-GUIDANCE ACQUISITION BOUNDARY IMPLEMENTATION + DETERMINISTIC TESTS ONLY.** Full pair/scope/compose retry is not selected. No implementation or subsequent task started.

## 2. Independent safe-state and failed-attempt verification

Remote main matched the expected input before work. GitHub compare `29b8eec8db049f123c96a455d46eb061e8c3ed9e...a8e7ca001130b296c2979eeddcd14e98f0cab7f0` returned **files=[]**. Entire input tree is `b8f6647177430bd706e2fabf7ad81ce90e67dd00`, exactly D231 recovery's tree. Source/test/Gradle equality **YES**. Current MainActivity remains D230 source; the dedicated test contains its 59 original tests with no Shadow registration, controller, static-mocking setup or four D232 qualifications. Recursive tree contains no ShadowAcceptedKNBaseSDK.kt, D232 provenance or AGENTS.md.

D232 qualification SHA: `b4ef9610af99bb05c2c9caac7b3141d9d4a09137`.
Independent compare from D231 recovery confirms exactly:
- OriginalRootLaunchCustodyTest.kt: +40/-0;
- ShadowAcceptedKNBaseSDK.kt: +27/-0.
Production source0; Gradle0. All 59 original bodies remained; four qualifications were added. Stage B was never implemented. D232 Stage A **FAILED / REVERTED**; the attempt is non-authoritative.

[run36365784012/job108751789374](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36365784012/job/108751789374), attempt1: checkout output explicitly names b4ef9610af99bb05c2c9caac7b3141d9d4a09137. Log confirms model479/479 PASS, production Kotlin compile PASS and test Kotlin compile PASS. Android **887 total / 62 failed**. Job metadata confirms debug build and APK upload SKIPPED; this was not an artifact-quota-only failure. No rerun in D233.

Read current handoff, D231 recovery candidate/ABI/cleanup clauses, D230 design, exact D232 diff/test support/log/job metadata, current MainActivity private creation/accepted-final/retirement/pair area, current reflection fixture, current dependency declaration, and P's candidate/AssemblySource signatures. Reused already inspected pinned binary evidence; checked retained KNDriveGuidance disassembly header for its subtype relationship. No whole-history reread or new binary execution.

After this docs-only publication, entire-tree equality to D231 recovery becomes **NO because of four authorized documents only**; source/test/Gradle must remain equal. Do not conflate that documentation delta with D232 residue.

## 3. Shadow failure classification

The failed class had `@Config(shadows = [ShadowAcceptedKNBaseSDK::class])`, alongside RobolectricTestRunner. Shadow targeted KNBaseSDK with instance sharedGuidance():KNDriveGuidance?, an empty constructor implementation, and callThroughByDefault=false. The existing generic SDK mock helper moved to **attempted-file T71**: `private fun <T> mock(t: Class<T>): T = Mockito.mock(t)`. Current restored-file line71 is different; do not apply failed-build line numbers to current main.

The log's first displayed custody failure, staleFirstParentCleanupPreservesNewPendingAttempt, reports:
MockitoException → IllegalArgumentException → InternalError at T71.
Many subsequent failures report:
NoClassDefFoundError → ClassNotFoundException → NegativeArraySizeException at T71.
That is fixture/SDK-mock creation, before the intended accepted-guidance flow. The broad failure family appeared with class-level KNBaseSDK Shadow registration/instrumentation; it affected many original tests as well as direct qualification.

Direct qualifications:
- shadowMutatesSynchronouslyAndReturnsExactGuidance: MockitoException/IllegalArgumentException/InternalError at T51 (KNDriveGuidance mock creation);
- shadowReturnsExactGuidanceThroughRealApi: NoClassDefFoundError/ClassNotFoundException/NegativeArraySizeException at T29;
- shadowReturnsNullThroughRealApi: NoClassDefFoundError/ClassNotFoundException at T37 (real API expression);
- shadowThrowsControlledOrdinaryExceptionThroughRealApi: AssertionError at T45, where the caught exception was required to be IllegalStateException.

All four fail; **direct Shadow getter control NOT PROVEN**. No non-null/null/throw/count/reentry guarantee was established. 62 custody-test failure entries appear in the job log. This is a common observed class-loading/instrumentation failure family, not 62 independently decoded unique causes. The compact log does not identify the exact malformed method/ASM frame or fully explain InternalError/NegativeArraySizeException; no such root cause is invented here.

This is **test-only qualification/environment interaction failure**, not a newly demonstrated production integration defect: no production integration changed in Stage A. D231's earlier cleanup defects remain separate negative source evidence.

## 4. Complete test-only candidate closure

Stack remains JUnit4.13.2, Robolectric4.13 and Mockito core5.12.0; SDK remains knsdk_ui:1.12.8-hotfix02. D231 pinned bytecode declares:
`com/kakaomobility/knsdk/KNBaseSDK.sharedGuidance()Lcom/kakaomobility/knsdk/guidance/knguidance/KNDriveGuidance;`
public final instance; KNSDK.INSTANCE inherits it. There is no static/companion sharedGuidance forwarding method. KNSDK.class static mocking is not the invocation boundary.

| Candidate | Complete contract after D232? | Evidence and limitation |
| --- | --- | --- |
| Mockito static interception on KNSDK/KNBaseSDK | NO | Inherited instance method; wrong invocation kind. D231 actual static-control attempt failed; typed stubbing cannot change ABI. D231 WrongTypeOfReturnValue did not prove interception. |
| KNBaseSDK Robolectric Shadow | NO qualified mechanism | D231 design was plausible but unexecuted; D232 direct qualification fails and broadly disrupts fixture class loading. Existing design cannot be used as a proven test foundation. |
| Mockito object/instance without rebinding | NO | A separate mock/spy does not replace the KNSDK.INSTANCE receiver read by production. No mutable instance-selection seam is demonstrated. |
| SDK backing-field substitution | NO | b/l/l.a may affect null/value results, but actual getter runs, may allocate real guidance, and field reads supply no controlled ordinary throw, exact getter counter or synchronous callback. Fails the full contract and real-getter avoidance. |
| Construction mocking | NO | Cannot replace/count invocations on an existing singleton getter; any interception of a later allocation does not provide all null/throw/reentry cases without real getter execution. |

Two attempted approaches have actual failure evidence; the other three are inadequate for the complete required operation. No additional complete existing-stack mechanism has source/execution evidence here. Do not add libraries, rewrite final singleton fields through unsafe tricks, retry unqualified Shadows, alter Gradle or invent a new agent/instrumentation scheme. **Remaining selected test-only candidate: NONE. Exhausted YES bounded.**

This conclusion authorizes design of a narrowly fixed transport boundary, not a global provider architecture. It also does not prove that a plain KNDriveGuidance mock under the restored unshadowed fixture will pass: that exact fake qualification is part of the next small task. The observed widespread failure depends on the failed Shadow configuration; it is not evidence that ordinary mocking without that configuration is inherently impossible.

## 5. Actual placement evidence and comparison

Current MainActivity anchors:
- M438–448: private nested OriginalRootLaunchCustody, private constructor, weak original Activity, fixed attachment/ownership/admission/settlement/root/initial/mode and raw capsule;
- M493–529: companion create takes a, record, ownership, admission, driver, mode, inputs; performs existing exact checks/root+initial creation/owner publication/P-H preparation;
- M1067–1070: acceptedFinalBody only increments diagnostic count;
- M1073–1109: existing retirement; raw capsule early-return trap matters only to later transfer integration;
- M1118–1125: private outer createDormantOriginalRootCustody accepts five existing arguments, resolves exact record and calls the core create;
- M1129–1156: pair/scope and slots, currently dormant.

Tests T19–29 reflect private fields/methods/types/constructors. T60–61 already creates a java.lang.reflect.Proxy implementing private MainActivity.OriginalLaunchCustodyDriver. Fixture T113–145 builds real H/L/V/O/C/Pco context, commits exact attachment and calls the outer factory reflectively. The same mechanism can resolve a sibling private interface and the owner companion create; no production access widening is needed.

| Placement | Evaluation |
| --- | --- |
| A: private sibling interface + stateless real implementation adjacent to owner | Smallest shared private type for outer factory, core owner and test reflection. No new production file or inner Activity capture. SELECTED declaration location. |
| B: nested owner port fixed at construction | Fixed owner lifetime is correct. Burying the interface inside owner adds name nesting without an authority benefit; no constructor getter/read is permitted. Use a fixed owner field with A's sibling type. |
| C: private core create argument; outer factory fixes real implementation | Fits the actual two-level factory and existing reflection fixture. SELECTED injection location. Core create is effective-private through its private enclosing owner type. Outer signature stays fixed. |
| D: mutable Activity/owner setter, lambda registry or driver method | Rejected: permits runtime substitution or moves operation into driver/callback custody. No smaller supported design. |

One selected design combines A's declaration placement and C's trusted creation wiring. It is not a menu for future implementation.

## 6. Frozen boundary signature, production wiring and lifetime

Inside MainActivity, adjacent to its existing private custody declarations, declare a **private, non-inner nested interface**:

`AcceptedGuidanceAccess` with exactly `fun read(): KNDriveGuidance?`.

Exact type import:
`com.kakaomobility.knsdk.guidance.knguidance.KNDriveGuidance`.

Declare a **private non-inner stateless object** `RealAcceptedGuidanceAccess : AcceptedGuidanceAccess`. Its only operation is:
`override fun read(): KNDriveGuidance? = KNSDK.sharedGuidance()`.

This object is an immutable implementation identity, not a mutable global registry. No initializer reads the SDK, no guidance/result field, no callback, no Activity/Context/driver/owner capture, no fallback, no catch converting throws to null, no retry, no cache and no second getter. Each invocation synchronously returns the one SDK result or propagates its exception.

**Return-type decision: keep KNDriveGuidance?, not KNGuidance?.**
Pinned return type is the exact concrete subtype. Current MainActivity uses KNGuidance for general observation/callbacks, but P.FinalCandidate.guidance is Any (P89–97), so passing the concrete returned object later needs neither a core signature change nor a downcast. An implicit upcast at a downstream consumer preserves reference identity. Broadening the transport contract would admit values that the actual pinned SDK cannot return and provides no product benefit. Fake fixtures must supply a precreated KNDriveGuidance mock, never cast a base KNGuidance fake.

Add a fixed **private val guidanceAccess: AcceptedGuidanceAccess** to OriginalRootLaunchCustody construction, separate from raw capsule/driver/inputs/pair/scope. Append a required, no-default `guidanceAccess: AcceptedGuidanceAccess` argument to the existing companion create and pass it straight to the private constructor.

The complete core create signature becomes, conceptually:
`create(a: MainActivity, record: CustodyAttachmentRecord, ownership: LegacyGuidanceOwnership, admission: AppWideFactoryAdmission, driver: OriginalLaunchCustodyDriver, mode: LegacyGuidanceOwnership.Mode, inputs: CustodyLaunchInputs, guidanceAccess: AcceptedGuidanceAccess): OriginalRootLaunchCustody?`.

No change to the meaning/order of existing creation checks, root creation, publication, prepareAndClaim or failure adoption/cleanup. No getter during create. The outer five-argument **createDormantOriginalRootCustody** keeps its existing signature and appends **RealAcceptedGuidanceAccess** internally when invoking core create. It never takes an access/provider/function parameter from its caller. **Product caller substitutability: NO through the supported product factory.**

Kotlin lexical privacy is not a security sandbox against reflection or future malicious source edits. Tests intentionally use reflection; a future maintainer could edit MainActivity. The enforceable source contract is one production core-create call site supplied with the fixed real object, no setter/alternative factory, and no product-accessible source-selection parameter. Generated synthetic JVM accessors are not new supported product APIs.

Lifetime:
- real object: process/classloader lifetime, stateless, no raw SDK state retained;
- owner field: fixed from successful construction through owner reachability/retirement; retains only the stateless operation object in production, not a guidance value;
- read result: future accepted capture local → candidate → existing one-way HI transfer, never stored by access;
- tests: proxy/handler/controller confined to one fixture/test, cleared on teardown; no static fixture references or asynchronous action. Test-only controlled callbacks may temporarily capture fixture witnesses to model reentry, and must be released by the test.

No boundary-specific ledger, consumed flag, count or cleanup callback in production. A retained stateless implementation after retirement conveys no permission to call it. Do not modify retirement merely to null an immutable transport reference; raw transfer/retirement repairs belong to later integration.

## 7. Private fake construction and the staged implementation limit

Future test support may add a **test-only** helper createWithGuidanceAccess(fake), while preserving all existing 59 bodies and their original outer-factory create path.

Use the SDK-free private type name `MainActivity$AcceptedGuidanceAccess`; build a Java Proxy with that interface's classloader, as the current driver fixture already does. Its only boundary operation is read(), returning the precreated exact KNDriveGuidance/null, incrementing a test-local count, throwing the configured ordinary exception, or synchronously recording/mutating fixture state. Object identity methods are transport housekeeping only. No create/claim/pair/scope/trip/view/compose/install/entry operation may be introduced on this interface.

Retrieve the private owner class's Companion field with accessibility enabled; select its create method by exact parameter types including the new access type, not a loose ambiguous overload. Invoke it with the existing fixture's original a/record/c/pco/driver/mode/inputs plus fake. Resolve record from the existing committed private custodyAttachmentRecord. **Do not bypass its current validation, root registration, owner-slot publication or P/H preparation by directly invoking the owner constructor.** Each scenario uses an independent clean fixture.

Test reflection can inspect owner.guidanceAccess and invoke its sole read method to qualify transport. Unwrap InvocationTargetException in the test when checking the exact cause; do not add production exception unwrapping or a read-for-test forwarding method. Verify fake identity stored unchanged and readCount0 during construction/start/retirement, then the chosen reflected read gives one operation. Those direct reflective calls deliberately exercise transport only; they are not admitted capture authority and must never be reported as compose or exactly-once accepted-source evidence.

**The next small implementation is declarations + fixed creation wiring + deterministic boundary tests only.** It must leave acceptedFinalBody diagnostic-only and add no production invocation of access.read outside the real implementation declaration. No accepted source, pair/scope issuance, claimAssembly/compose integration, transfer state, disposal repair or old product getter migration yet. A boundary can be implemented and qualified before it has an authorized producer. This prevents constructing a test-only production read entry point to force premature use.

For the later, separately authorized integration, the only production caller of owner.guidanceAccess.read is its private accepted AssemblySource.capture after claimAssembly and fresh exact checks. Pair/scope/access constructors, matches, consumeCapture, retire and later callbacks each have read0. Existing older product SDK getter sites remain outside this new dormant path and are not migrated here.

## 8. Authority and preservation matrix

| Concern | Owner after this design |
| --- | --- |
| One synchronous SDK operation | AcceptedGuidanceAccess transports the result; real adapter always calls KNSDK.sharedGuidance once per invocation. |
| Exactly-once permission | Future admitted AssemblySource.capture chronology and one-candidate state, after P claim. Not an access flag/count/registry. Repeated direct transport calls are not authorized production behavior. |
| When/which accepted attempt | Actual acceptedFinalBody + exact owner/P/key/claim/binding/early/A/O/W/trip/root/mode/L/V/H checks. No read arguments select these. |
| Pair/scope issuance | Actual admitted body only; acceptedCount remains diagnostic. Access cannot mint or select either. |
| Raw ownership | Owner capsule → local candidate → irrevocable consume → HI; access caches nothing and is not another raw owner. |
| Async/storage | No queue/thread/Handler/coroutine/future, callback field, history, map, registry, key lookup or retained guidance. One immutable stateless implementation reference on owner only. |
| Root/claim/C authority | None on access; no markers, grants, keys, claims, root settlement, P/H/O/C references or core methods. |
| Driver | OriginalLaunchCustodyDriver remains transport with its existing methods; no guidance method/field added. |
| Product activation | No caller wiring, install/arm/entry, INIT/NEW, C FREE/root settlement, Fuel/planning activation. |

D230 chronology remains: genuine accepted visit → fixed originals → exact pair and lexical scope → P.claimAssembly → source capture precheck → access.read (one real SDK getter) → postcheck → same candidate → consume once → compose result adoption → exact synchronous no-entry Attached disposal → lexical closure → transfer-aware original-owner retirement. A transport return is never proof of freshness, guidance exclusivity, authority or successful cleanup.

R1 post-parent exact freshness **CLOSED bounded preserved**.
R2 execute-only worker **CLOSED bounded preserved**.
R3 inherited-O-before-H checks/debt **CLOSED bounded preserved**.
R4 exact attachment cleanup **CLOSED bounded preserved**.
R5 returned P/H adoption **CLOSED bounded preserved**.
None requires a source change for this boundary. The core create parameter forwarding must not alter their existing bodies/ordering.

The three D231 recovery §8 cleanup lessons remain separate mandatory later-integration requirements:
1. endpoint-slot disappearance is not disposition; false/throw must retain truthful unresolved endpoint obligation;
2. exact returned binding obligation cannot be unconditionally forgotten; denied raw-free debt is not future authority or full six-slot cleanup;
3. nested finally must close available lexical scope/local state despite disposal failure while preserving obligations and propagating fatal errors.
This access boundary does not repair any of them. No E.noEntryCleanupReceipt, C.cleanupSucceeded/FREE or fabricated cleanup receipt is introduced.

## 9. Frozen future deterministic boundary verification

No tests are written/run by D233. Limit future edits to MainActivity private declarations/minimal owner-create forwarding and OriginalRootLaunchCustodyTest. No new production top-level file, Shadow file, Gradle/plugin, KNApplication, core or product launch-body edit is needed.

| # | Future evidence | Bounded expected result |
| --- | --- | --- |
| 1 | Create through unchanged production-private outer factory; inspect stored access identity | Exactly RealAcceptedGuidanceAccess; never invoke its real read in local unit tests. Source proves real adapter body is the pinned expression. |
| 2 | Reflect outer/core signatures and audit actual call sites | Outer stays five existing args, no access/function parameter or overload; core accepts required fixed access; sole production call passes real object. |
| 3 | Private core-create fake fixture, precreated KNDriveGuidance | Stored access is same fake; reflected read returns the same guidance reference. No base-type fake/downcast. |
| 4 | Fresh null fake | read returns null; one test-local invocation count. |
| 5 | Fresh ordinary-throw fake | Exact configured IllegalStateException/cause propagated by read; one count; no conversion to null. |
| 6 | Count and construction behavior | create/start/retire do not acquire guidance; each deliberate test read increments once. This is transport counting, not accepted-source one-shot qualification. |
| 7 | Synchronous mutation fake | Record a boolean/counter or bounded fixture mutation before return; assert witness outside action after reflected call. No critical assertions inside action. |
| 8 | Boundary authority inventory | Only read declared; real implementation has no authority/raw fields (compiler INSTANCE identity excluded); owner adds only fixed access reference. |
| 9 | Async/retention audit plus fixture teardown | No production callback/async/result field. Test-local action/result/witness references cleared; no cross-test controller or GC claim. |
| 10 | Forbidden methods/signatures | No root/key/claim/pair/scope/trip/view arguments or methods, compose/install/arm/entry, resolver/setter or mutable registry. |
| 11 | Existing 59 bodies retained, normal fixture still uses outer factory | Baseline unchanged; whole-suite future CI required by implementation closeout. Never restore failed Shadow setup. |
| 12 | Fake fixture avoids real SDK getter | Stored proxy identity, controlled read and zero real-adapter invocation by source path; no SDK install/init/network/device required. A returned fake proves transport replacement, not product execution. |

Use existing Mockito for the exact guidance mock without the failed class-level Shadow. If concrete mock creation fails under this restored setting, record that actual smaller failure at implementation time; do not loosen the return type, invoke native SDK or silently broaden dependencies. This is an execution gate, not a source-demonstrated blocker already present. No false unit proof of the real SDK method body: identity/signature/source inspection fixes the real implementation; fake tests verify the substitute transport.

## 10. Documentation closeout and exactly one next task

Create this D233 audit and prepend minimum authoritative text to:
ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md.
Retain historical D231 text as history with the new prefix superseding its Shadow choice/full-retry NEXT. Docs-only [skip ci]. Reverify remote main and exactly four docs changed; source/test/Gradle remain at safe rollback state. No D232 implementation provenance is created.

**NEXT EXACT TASK: DORMANT PRIVATE ACCEPTED-GUIDANCE ACQUISITION BOUNDARY IMPLEMENTATION + DETERMINISTIC TESTS ONLY.**

Implement/qualify this smaller boundary first. Do not select or start full pair/scope/compose retry; it requires subsequent review of this foundation and the retained D230/D231 cleanup contracts.

Fuel OFF; planning_dispatch=false; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED.
G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.
Product caller0; real driver0; accepted pair/scope issuance0; product compose/endpoint/install/arm/entry0; INIT/NEW0; C FREE/root settlement0. Physical attachment/lifecycle and voice/UI migration remain activation gates.

Selected, not started. **STOP.**
