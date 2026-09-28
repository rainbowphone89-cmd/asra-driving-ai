# D235 — Post-D234 private accepted-guidance acquisition boundary independent audit

Date: 2026-09-28 (UTC / Asia-Seoul same date).
Repository: rainbowphone89-cmd/asra-driving-ai.
Verified input main: `49bcbe31beb322a9219e8cacc2cb28533bbb26aa`.
D233 design/input: `e6893247ff0ab79686e57155f86a29a9d55bf39a`.
D234 implementation: `e242266988ceb3ababf452090e55ebf546329fc3`.
This audit: source0, test0, Gradle0, CI rerun0, SDK/device/provider execution0; four documents only [skip ci].

## 1. Verdict and scope

**Verdict A. Concrete residual boundary implementation blocker: NO, bounded.** D234 implements the D233 private production-semantic transport, immutable owner wiring and fixed real outer-factory selection. It is wired but dormant: no owner invocation of access.read exists. The deterministic fake qualifies transport, not accepted-source permission. No pair/scope/claimAssembly/AssemblySource/compose integration is approved as completed by this verdict.

Fresh GitHub reads independently verify:
- D233→D234 implementation compare contains exactly MainActivity.kt **+14/−2** and OriginalRootLaunchCustodyTest.kt **+176/−0**.
- Implementation→closeout contains exactly ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md and D234 provenance, all documentation.
- Gradle, core, KNApplication and product launch/callback code are unchanged.
- Direct old/new file comparison finds the entire block from old test #1 through #59, including intervening helpers, byte-identical in D234. Existing Fixture.create remains the unchanged outer-factory call. Three imports and fixture/reflection support account for non-test additions; eleven new bodies append. Counts: **59 + 11 = 70**.
- The owner's complete behavioral region from currentCap through diagnostic, before the outer factory, is byte-identical. Constructor/core-create changes only add/forward the access argument. The full diff also preserves attachment code preceding that region.
- Current recursive tree has no AGENTS.md. No broader repository instructions or source changes were introduced.

Read current handoff prefix, full D234 provenance and D233 design, both compares, relevant production declarations and full-file usage inventory, the complete test file (all 70 bodies), old source/test comparison and exact D234 CI metadata/log. Historical failure implementations were not restored or rerun.

## 2. Production boundary and actual usage inventory

Line anchors M refer to MainActivity.kt at implementation SHA above.

| Location | Actual source / decision |
| --- | --- |
| M43, M439–441 | Exact import com.kakaomobility.knsdk.guidance.knguidance.KNDriveGuidance; private non-inner interface AcceptedGuidanceAccess with only fun read(): KNDriveGuidance?. Zero parameters, no generic or widened KNGuidance/Any contract. |
| M443–445 | Private non-inner object RealAcceptedGuidanceAccess : AcceptedGuidanceAccess; override fun read(): KNDriveGuidance? = KNSDK.sharedGuidance(). One synchronous expression, no catch/retry/fallback/cache/init. |
| M456 | Exactly one private val guidanceAccess: AcceptedGuidanceAccess on private owner constructor. Required non-null immutable reference; no setter, result field or provider registry. |
| M504–510 | Core create has eight parameters: MainActivity, CustodyAttachmentRecord, LegacyGuidanceOwnership, AppWideFactoryAdmission, OriginalLaunchCustodyDriver, Mode, CustodyLaunchInputs, AcceptedGuidanceAccess. Last argument has no default or optional path. |
| M527 | Exact supplied guidanceAccess is forwarded directly to the constructor; no read or wrapping. |
| M1129–1136 | Existing five-argument private outer factory remains ownership/admission/driver/mode/inputs. Its sole production core-create call directly supplies RealAcceptedGuidanceAccess. No alternate overload or source-selection factory. |

These are the complete new boundary uses: interface, real declaration/body, owner field, core parameter, constructor forwarding and outer fixed supply. **Supported product caller substitutability: NO.** Test reflection is intentionally able to enter private internals; Kotlin privacy is not a security sandbox against arbitrary reflection or future code changes.

The real object's source declares no stored instance/raw state. Test #69 observes only non-synthetic direct field INSTANCE. Source plus this bounded reflection inventory support statelessness; they do not establish a transitive heap/GC theorem. Owner durable addition is exactly owner → fixed access reference → stateless real object. No guidance result, callback, Activity/Context, driver, owner, pair/scope, collection/history, mutable provider, once/used/consumed/claimed/grant/token or permission ledger is stored by the access. Existing owner root/claim and lifecycle state is not state of the access boundary.

Full-file source search finds **guidanceAccess.read call sites = 0**. Constructor/create/prepareAndClaim/start/worker/factory/route/final/canAcceptFinal/acceptedFinalBody/retire do not acquire guidance. The operation itself transports one getter invocation whenever called; exactly-once authorization remains a future AssemblySource.capture responsibility.

There are exactly **three** KNSDK.sharedGuidance() expressions in current MainActivity:
1. M444: newly declared real adapter operation, presently uninvoked by owner.
2. M1422: pre-existing runActiveGuidanceSnapshotProbe conditional getter, previously M1410.
3. M4202: pre-existing legacy/raw product navigation getter, previously M4190.

The latter two are byte-preserved old product paths, not invocations of the new accepted access. They do not contradict owner read0 and were not migrated.

## 3. Dormancy, authority and unchanged cleanup

M1078–1082 acceptedFinalBody still only conditionally increments acceptedCount under lock. It issues no pair/scope, P.claimAssembly, guidance read, AssemblySource or compose. D234 delta adds no accepted-body OriginalPair/AcceptedLaunchScope issuance, HostIngress.compose, endpoint publication, installFresh/armFresh, ownership.enter/C.enter or vendor INIT/NEW entry. Existing dormant declarations are not counted as calls.

M1084–1121 retire is unchanged. Its capsule-null early return remains at M1093. This boundary does not solve future transfer-aware retirement. Mandatory future obligations remain OPEN:
- capsule-null early return cannot skip required post-transfer cleanup;
- erasing an endpoint slot is not endpoint disposition; failed/throwing disposal must retain truthful unresolved obligation;
- the exact returned binding obligation cannot be unconditionally forgotten or converted into fresh authority/cleanup success;
- nested finally must close available lexical scope/local state despite disposal failure, preserving obligations and fatal propagation.

R1 post-parent exact freshness, R2 execute-only worker, R3 inherited-O H-entry guards/debt, R4 attachment cleanup and R5 returned P/H adoption are each **CLOSED bounded preserved**. D234 changes none of those behavioral bodies or orderings. Their prior bounded evidence is not upgraded to global atomicity, GC or device proof.

## 4. Fixture and 70-body classification

T anchors refer to OriginalRootLaunchCustodyTest.kt at D234 implementation. All 70 bodies were read. EXECUTED below means inherited D234 full-unit execution, never a new D235 run. SOURCE-PROVEN distinguishes statements supported by source/diff rather than a directly executed assertion. OPEN EXECUTED EVIDENCE marks broader unexercised claims; no CONCRETE DEFECT in this boundary was established.

T25/35 resolve MainActivity$AcceptedGuidanceAccess; T41–64 GuidanceFake is a private non-inner test class instantiated per test. Java Proxy uses that private interface's loader. Only read is a semantic operation; toString/hashCode/equals are Object housekeeping. Fake stores local result/failure/mutation/count, issues no root/key/claim/trip/view/pair/scope/compose/install/entry authority and has no global/static controller. T37–39 deliberately reads the stored fake reflectively. No direct real-object read appears.

T181–192 createWithGuidanceAccess resolves the owner's Companion and exact eight parameter classes with getDeclaredMethod, not parameter-count selection. It supplies the Activity's current exact custodyAttachmentRecord, c/pco/driver.instance/Mode.INIT/inputs and proxy. It does not invoke the owner constructor or fabricate a record. Thus ordinary Activity lane/record/W-parent/L/V checks, root registration, owner publication and prepareAndClaim including H preparation execute. Source establishes their unchanged chronology; the helper's non-null result and later assertions establish successful entry through it. T175–180 normal Fixture.create remains untouched.

The test-local result/mutation references have local graph lifetime; there is no explicit new @After clearing/reset procedure. Do not claim observed GC, teardown collection or transitive leak freedom. No static boundary registry or cross-test controller is present. This is an evidence limitation, not a demonstrated production-boundary blocker.

### Existing #1–59: preserved bounded evidence

| Tests / current lines | Actual assertions retained; classification and limit |
| --- | --- |
| #1–18, T203–438 | EXECUTED original worker/route/final success/error/contradiction/duplicate/stale/failure paths, exact tuple rejection, token/lineage/host loss and direct-field/empty-slot checks. Reflection-forged tuples model rejection, not hostile-reflection security. #9 checks late duplicate and null old slot; actual successor preservation is exercised by #16. #18's method/name inventory alone does not prove every possible product caller absent; full source/diff supplies that scope. |
| #19–26, T440–587 | EXECUTED inherited-monitor local retirement/debt, outside drain, nested monitor, successor refusal, absent originals, reflected acquiring state, and direct debt structure. No GC or natural instruction-pointer race proof. |
| #27–30, T589–667 | EXECUTED inherited-O guard denials at creation/factory/final and exact successor host/trip/slot preservation. Bounded source chronology retained. |
| #31–40, T675–861 | EXECUTED first/second parent failure, weak loss, stale consumed attempt, host loss, monitor denial and successor attempt/token preservation. #34 is stale-attempt denial, not a direct commit-refusal witness. #40 observes a blocked H-monitor seam and exact abort/recovery, but has no direct commit-branch witness. Callback assertions in #38–40 are not stronger than their outer witnesses. |
| #41–45, T888–992 | EXECUTED exact prepared retirement and reflected real returned-claim adoption/debt scenarios. #41 uses a foreign C realm and asserts notSame(p, prepared), not prepared=null or a natural same-owner return race. #43–45 model pre-adoption state by reflection. #44 does not independently assert duplicate drain. |
| #46–52, T994–1106 | EXECUTED command signature/direct fields, delay, duplicate, revocation, start-throw, two-owner factory isolation and raw driver loss. No full two-thread scheduler/GC guarantee; no inline-worker-then-start-throw case is newly added. |
| #53–59, T1121–1217 | EXECUTED parent-read counters and outer acceptance/retirement/slot outcomes for final seam mutations. O/H/L/V result assertions inside Mockito answers in #54/#55/#58 may be caught downstream, so exact normal-return mutation success additionally needs source reasoning. Those limitations remain; D234 does not alter them. |

### New #60–70: actual assertion audit

| # / test / line | Classification and bounded finding |
| --- | --- |
| 60 productionFactoryFixesRealAccessWithoutCallingGetter, T1218 | EXECUTED normal outer factory creates owner; stored access === reflected RealAcceptedGuidanceAccess.INSTANCE. SOURCE-PROVEN real adapter body. Real getter execution remains OPEN EXECUTED EVIDENCE and is intentionally not attempted. |
| 61 outerFactoryKeepsExactFiveArgumentsAndHasNoSourceSelectionOverload, T1225 | EXECUTED exactly one same-name declared method and exact five parameter classes. SOURCE-PROVEN no differently named source-selection factory. |
| 62 coreCreateRequiresAccessAndStoresExactPrivateFake, T1235 | EXECUTED exact eight classes, one create method, successful validated owner, same supplied proxy and readCount0. Required/non-null/no-default is SOURCE-PROVEN from Kotlin signature; the reflection assertions do not independently inspect Kotlin nullability/default metadata. |
| 63 exactConcreteGuidanceResultReturnsOnceByDeliberateFakeRead, T1251 | EXECUTED fresh ordinary fixture; helper calls Mockito.mock(KNDriveGuidance::class.java), not a KNGuidance cast. Before read0, after one reflected read exact object identity and count1. Transport only; accepted-source exactly-once remains OPEN EXECUTED EVIDENCE. |
| 64 nullTransportResultReturnsOnce, T1261 | EXECUTED fresh fake, construction0, explicit null return and count1. Real getter not used. |
| 65 ordinaryTransportThrowPropagatesExactCause, T1270 | EXECUTED test-side InvocationTargetException catch; non-null wrapper, exact configured IllegalStateException cause and message, count1. SOURCE-PROVEN real operation has no catch-to-null; its actual throw behavior is not executed. |
| 66 createStartAndRetireDoNotReadBoundary, T1286 | EXECUTED read0 after validated create, default synchronous start and explicit retire. Default start already traverses the diagnostic final chain and retires; the subsequent explicit retire can be the idempotent return. This is not a separate live-owner pre-start-retire branch test. All-path owner read0 is SOURCE-PROVEN by absent call sites. |
| 67 fakeMutationIsSynchronousAndResultIdentitySurvives, T1297 | EXECUTED local witness starts0, mutation increments, outer assertSame result, witness1 and reads1. Critical JUnit assertions are outside fake callback; no S/P catch hides them. |
| 68 accessDeclaresOnlyExactZeroArgumentConcreteRead, T1310 | EXECUTED interface/static JVM placement, non-synthetic operation list [read], parameter0 and exact KNDriveGuidance return. Private/non-null-return annotation distinctions are SOURCE-PROVEN; nullable result is the declared contract. |
| 69 realAccessAndOwnerHaveNoGuidanceResultOrMutableProviderField, T1319 | EXECUTED non-synthetic real direct fields [INSTANCE], owner private/final exact access field, access-typed field count1, KNDriveGuidance field count0, selected setter/helper name absence. SOURCE-PROVEN no broader raw cache/provider/async state. No transitive heap theorem. |
| 70 acceptedFinalRemainsDiagnosticAndNeverReadsFakeAccess, T1334 | EXECUTED real dormant fixture chain accepted1/read0, originalPairSlot/acceptedProducerSlot/endpointPublicationSlot null and post-retire read0. Empty slots alone do not rule out transient issuance; unchanged acceptedFinalBody/source provides that stronger dormancy proof. |

New tests execute no KNSDK.sharedGuidance/install/init, real adapter read, device/network/provider call. Concrete Mockito mocking qualifies the controlled result type, not native SDK correctness. Current test file and delta contain no ShadowAcceptedKNBaseSDK, @Config(shadows), KNSDK/KNBaseSDK mockStatic, or new dependency/plugin. No critical new assertion is buried in the fake mutation closure.

## 5. Inherited exact-head CI

Independently fetched [run36378155849/job108788121055](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36378155849/job/108788121055), attempt1, metadata and job log.
- Checkout git log -1 output at 04:32:38Z equals **e242266988ceb3ababf452090e55ebf546329fc3**.
- Model log reports tests479/pass479/fail0.
- :app:compileDebugKotlin and :app:compileDebugUnitTestKotlin execute; :app:testDebugUnitTest ends BUILD SUCCESSFUL at 04:35:10Z (28 actionable tasks executed).
- :app:assembleDebug ends BUILD SUCCESSFUL at 04:35:39Z.
- Upload fails with Artifact storage quota has been hit. Metadata confirms only upload failure, overall workflow/job FAILURE.
- No rerun. This is inherited D234 execution evidence, not D235 test execution. The compact successful Gradle log does not enumerate individual Android test results or an Android total; 70 is the audited source test count, and PASS is inherited full-task evidence. No unobserved XML total is fabricated.

## 6. Evidence limits and exactly one next task

This verdict proves bounded private transport shape, production fixed wiring, deterministic fake behavior and owner read0 dormancy. It does not prove real KNSDK getter/native correctness, accepted-source exactly-once acquisition, pair/scope/compose/raw-transfer/endpoint-disposal correctness, global GC/leak freedom, device behavior or activation.

**NEXT EXACT TASK: DORMANT ACCEPTED-FINAL EXACT PAIR / LEXICAL SCOPE / ASSEMBLY-COMPOSE INTEGRATION RETRY + DETERMINISTIC TESTS ONLY.**

The separately authorized retry must re-derive from current preserved source using all three authoritative inputs:
1. D230 accepted-final chronology and exact pair/lexical scope/claimAssembly/capture/consume/compose obligations.
2. D234 AcceptedGuidanceAccess; future read occurs only in admitted AssemblySource.capture with exact pre/post freshness and one-candidate authority.
3. D231 recovery's three cleanup lessons: truthful endpoint disposition, retained exact binding obligation, and exception/fatal-safe lexical cleanup, including repairing capsule-null retirement behavior where transfer requires it.

Never cherry-pick the failed D231 implementation. This audit selects the retry but starts no implementation.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0; real driver0; accepted pair/scope issuance0; product compose/endpoint/install/arm/entry0; INIT/NEW0; C FREE/root settlement0. Physical attachment/lifecycle and voice/UI migration remain activation gates. **STOP.**
