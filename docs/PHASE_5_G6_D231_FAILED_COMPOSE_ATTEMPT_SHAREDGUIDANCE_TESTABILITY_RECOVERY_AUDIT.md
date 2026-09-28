# D231 recovery — pinned sharedGuidance deterministic test control audit

Date: 2026-09-28 UTC. Repository: rainbowphone89-cmd/asra-driving-ai.
Scope: evidence/design/docs only. Production edits0; test edits0; Gradle edits0; local build/test0; CI rerun0; SDK execution0.

## 1. Verdict, authority and evidence qualification

**Verdict A — a concrete existing-stack test-only mechanism is supported by the pinned SDK ABI and Robolectric 4.13 source: an instance-method Shadow of KNBaseSDK.sharedGuidance returning KNDriveGuidance?.** Freeze only that mechanism (§6). No production getter hook or acquisition-port prerequisite is justified. D230's accepted-stack design remains active.

**D231 implementation FAILED / REVERTED. No implementation PASS.** The seven failures cannot certify the attempted composition or its cleanup. Independent defects in the failed integration's exceptional cleanup bookkeeping also exist (§8); fixing getter control alone must not authorize wholesale reuse.

**Evidence gap, not silently satisfied:** the failed run exposes no compiled artifacts. Actual compiled MainActivity/nested accepted-source class bytes were unavailable. Therefore its precise instruction offset and constant-pool method-reference owner were NOT directly disassembled. The singleton-receiver/instance-dispatch conclusion follows from the actual pinned class hierarchy plus the compiled source expression; it is identified as inference in §3, not an observed MainActivity opcode. Likewise the log contains the WrongTypeOfReturnValue class/line but omits its full message/recorded invocation. These required audit subchecks remain OPEN. Verdict A is a bounded static design conclusion, not a claim that every requested evidence item was obtained or that the Shadow was executed. Do not convert missing artifacts into Verdict B.

Exactly one future task is selected in §10, with these evidence limits and cleanup lessons carried forward. No subsequent task started.

## 2. Remote gate, rollback and failed run

Initial remote main matched expected `ba0c4afd43c45ff1d47939470ae4f58968c47f09`.
Authoritative D230: `d204b3f0d47f6f7c9ce6b7d42ce7750533ba78d1`.
GitHub compare D230...input main returned **files=[]**; both have tree `01c25501a8147c8645fa64231ee079c928a54fe0`. Exact entire-tree equality **YES at audit input**. Six intervening commits are history, not source residue. CURRENT_HANDOFF's first authority was D230 with its composition integration task.

Current MainActivity contains none of AcceptedContext, acceptedSource, rawConsumed or composeEndpoint. Current dedicated test contains no MockedStatic/mockStatic setup or D231 additions and has 59 @Test methods. Existing OriginalPair/AcceptedLaunchScope predate D231 and are not residue. Current body remains diagnostic-only. No AGENTS.md appeared in the current recursive tree.

Non-authoritative attempted SHAs:
- `9c9bb103824987abb354b8bbac051d9610431ca7`
- `ae08eff112ed3ff880a8c410d3defee3130bd00c`
- `63112b2ac55f04fa24d2e755011af20e04d7938c`
- `8310dda6918b568bc302809a22db78d83ca155af`
- final failed `7df9c315f222c118eb4b8e7494a7b40462248702`

Rollback `ba0c4afd…` is a fast-forward revert to the exact D230 tree. Failed final delta from D230 was MainActivity +250/-9 and dedicated test +334/-0, with 13 added tests (72 total in that class). It is evidence only.

[Failed run36363474548/job108745126717](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36363474548/job/108745126717):
checkout output is exact `7df9c315f222c118eb4b8e7494a7b40462248702`; model **479/479 PASS**; production Kotlin compile **PASS**; unit-test Kotlin compile **PASS**; Android **896 tests / 7 failed**; workflow FAILURE. Job step metadata explicitly marks debug APK build and upload SKIPPED. Artifacts API returns total_count0. No quota rerun; no new run requested.

After publishing this recovery, entire-tree equality to D230 will be **NO solely because of the four authorized docs**. Source/test/Gradle equality must remain YES. Do not report post-documentation entire-tree equality as YES.

Read order: handoff, full D230 audit, app Gradle, failed job log, failed test additions, relevant failed integration, current accepted-final source, pinned declaration/binary. D206 §2 was consulted narrowly to locate the previous static binary method/hash. No whole-history reread.

## 3. Actual pinned binary and JVM shape

Pinned dependency in current app/build.gradle.kts:
`com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`.
Existing stack: JUnit4.13.2 / Robolectric4.13 / mockito-core5.12.0. No dependency change.

Reused the previously downloaded [official pinned AAR](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar). Recomputed hashes against D206; independently parsed the embedded classfile constant pool, fields, methods, access flags and Code bytes with a scratch Python parser. Corroborated against the retained earlier disassembly. No SDK class was loaded or invoked.

| Object | SHA256 |
| --- | --- |
| AAR | 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f |
| classes.jar | c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6 |
| KNSDK.class | 5af7d74c92cd437a77f542ca699e22ed86d214ec5d5ecbfd51e2f18cf52bab52 |
| KNBaseSDK.class | 70b7b7bdfb29e270a3f7ba07145eaa79a4779533d77aba5ec408df7b0285483c |

**Exact declaring JVM owner:** `com/kakaomobility/knsdk/KNBaseSDK`.
**Exact method:** `sharedGuidance()Lcom/kakaomobility/knsdk/guidance/knguidance/KNDriveGuidance;`.
Flags **0x0011 = public final**, not ACC_STATIC, not ACC_BRIDGE, not ACC_SYNTHETIC. Nullable return annotation. Return is **KNDriveGuidance**, a KNGuidance subtype, not the base KNGuidance descriptor.

KNSDK is final (0x0011), extends KNBaseSDK, and contains `public static final KNSDK INSTANCE` (field flags0x0019). Its class initializer allocates KNSDK and assigns INSTANCE. Its constructor calls KNBaseSDK.<init>. KNSDK declares **no sharedGuidance method at all**; no sharedGuidance bridge, companion forwarding method or @JvmStatic entry exists in these two classes. Its other short forwarding methods named a do not implement sharedGuidance. The exposed call is singleton/object-style inherited instance access, not a companion/static getter.

Actual KNBaseSDK.sharedGuidance Code:
- offset3 getfield KNBaseSDK.b:KNSDKInitState;
- offset6 getstatic KNSDKInitState.KNSDKInitState_Initialized;
- not initialized → null;
- offset13 getfield KNBaseSDK.l:com/kakaomobility/knsdk/b0/a;
- missing l → null;
- offset22 getfield b0/a.a:KNDriveGuidance;
- when absent, offsets29/33/36/39 allocate KNDriveGuidance using KNSDK.INSTANCE and KNBaseSDK.getAppContext…; offset42 stores it;
- offset46 retrieves the concrete guidance; offset58 areturn.

Thus letting the real getter run is not an acceptable fake: uninitialized state returns null, while altered initialized state may construct real SDK guidance.

**MainActivity call qualification:** failed source M1164 calls KNSDK.sharedGuidance(); current source has the same API expression in its pre-existing SDK probe/product route. Given the pinned singleton field and inherited non-static method, normal Kotlin lowering is getstatic KNSDK.INSTANCE followed by invokevirtual resolving to KNBaseSDK.sharedGuidance with the KNDriveGuidance descriptor. This is a binary-constrained inference. Whether the caller constant pool spells KNSDK or KNBaseSDK as symbolic owner, and the exact emitted instruction sequence/offset, remain unobserved without caller class bytes. Either symbolic owner resolves to the same final declaring method; selecting a Shadow on KNSDK alone is wrong. Do not label this paragraph direct MainActivity disassembly.

No vendor binary/parser is committed. No fresh dependency resolution is claimed; the inspected cached artifact is byte-for-byte the previously pinned AAR, not the failed runner's extracted cache.

## 4. Why static mocking failed, and what the log cannot show

`Mockito.mockStatic(KNSDK::class.java)` controls static invocations on that target, not the inherited instance call on KNSDK.INSTANCE. Changing to mockStatic(KNBaseSDK.class) would still target the wrong invocation kind. Explicit `when<KNGuidance?>` does not change bytecode dispatch or runtime return assignability.

There is a second independent test-design error: `mock(KNGuidance::class.java)` is not a KNDriveGuidance. Even with the correct boundary intercepted, it cannot be returned through the actual concrete descriptor. Use a mock of **KNDriveGuidance**, which remains a KNGuidance when handed to P.

Mockito5.12.0 [MockedStaticImpl.when](https://github.com/mockito/mockito/blob/v5.12.0/src/main/java/org/mockito/internal/MockedStaticImpl.java) executes its lambda, then pulls the thread's ongoing stubbing. It does not prove that the lambda recorded the intended static getter. [MockHandlerImpl](https://github.com/mockito/mockito/blob/v5.12.0/src/main/java/org/mockito/internal/handler/MockHandlerImpl.java) reports ongoing stubbing for ordinary mock interactions too. When the lambda makes no mocked invocation, it can pick up an earlier recorded invocation; without one it throws MissingMethodInvocationException. [Returns.validateFor](https://github.com/mockito/mockito/blob/v5.12.0/src/main/java/org/mockito/internal/stubbing/answers/Returns.java) rejects a nonassignable value as WrongTypeOfReturnValue.

Therefore the control test's WrongTypeOfReturnValue at T1486 proves that its thenReturn was rejected; it does not prove successful static interception. The absent instance interception and invalid concrete return type are established independently by bytecode. **The precise unrelated invocation consumed at T1486 is NOT recoverable from this log**; naming getParent, toString, or a synthetic method there as observed fact would be speculation. No evidence demonstrates a Robolectric classloader defect, Mockito instrumentation bug, or companion bypass. Do not retry type parameters blindly.

The six integration tests all install Answers through this invalid static setup. Several leave earlier fixture/mock calls as ongoing stubbing. Their Answers can affect a prior mock rather than the getter. Three reset/restub W.parent after installing the bogus getter Answer; three do not. That difference provides a concrete source explanation for accepted1 versus accepted0 failure positions (§5), but the log lacks the invocation trace to certify the exact contaminated method in every case.

## 5. Seven failures: exact assertions and independent causal limits

T lines refer to failed OriginalRootLaunchCustodyTest at 7df9c315…; M to failed MainActivity. Existing 59 test bodies were preserved; passing them under a global invalid static setup is not a valid positive composition proof.

| Failed test | Actual failed line | Executed/source interpretation |
| --- | --- | --- |
| testSideStaticGetterIsInterceptedWithoutRealSdk | T1486 thenReturn(exact), WrongTypeOfReturnValue | Control establishment fails before assertSame or verify. Wrong invocation kind and KNDriveGuidance return contract are confirmed. Recorded wrong method itself unavailable. |
| missingOrThrowingGuidanceClosesExactNoEntryScope | T1296 accepted()==1 | T1292 reads0 and T1293 P READY precede delivery; failure is admission/body count, not the later getter count. No W reset after invalid stubbing. A null Answer accidentally applied to a parent getter would deny fresh/canAcceptFinal before M1229; the throw variant is not proven reached because the loop can fail on its first iteration. Neither null nor throw closure is executed evidence. |
| guidanceGetterReentryCannotReplaceFixedView | T1322 accepted()==1 | W still original at T1320. Answer expects P RUNNING and mutates W, but no valid getter interception exists. If triggered by pre-admission mock interaction its RUNNING assertion can throw and be absorbed by settlement, leaving accepted0. The actual intended getter reentry is not proven. Mock creation inside the Answer is unnecessary and must be moved outside on retry. |
| oldAcceptedCleanupNeverClearsForeignSuccessorSlots | T1444 accepted()==1 | Pair null at T1442; no W reset. Wrongly attached Answer can replace slots or return an incompatible value during admission; no admitted getter/successor scenario is established. Does not show the source's identity-conditional cleanup deleted a successor. |
| acceptedBodyPublishesOnceThenDisposesBeforeScopeClose | T1223 P TRANSFERRED | T1221 accepted1 and T1222 assemblyAttempted=true pass. W reset/restub at T1211 removes earlier W stubbing. M1164 still calls real uninitialized getter; null leads P.capture to pre-seal failure. No successful guidance, consume, publication or Attached disposal was demonstrated. Earlier checks inside the intended Answer are not witnesses. |
| consumedRawNeverReturnsToOwnerOnPrepublicationLoss | T1387 reads==1 | accepted1 passed. W reset/restub T1375. A nonexistent SDK Answer leaves no getter counter and real null denies capture. The subsequent lost/TRANSFERRED/raw-release assertions were not reached; this does not test transfer rollback. |
| postpublicationLossDropsEndpointWithoutResettingPairLatch | T1418 lost==true | accepted1 passed; W reset/restub T1407. No publication observed. With capture denied, the parent hook conditioned on a published endpoint cannot fire. Publication latch behavior is not established by this failure. |

**Classification:** the six tests are unusable as integration verdicts because they depend on a provably invalid getter control. Their observed positions are consistent with downstream control/stubbing contamination, and three do reach the body/assembly boundary. However **“A: all six exclusively caused by getter control” is NOT proven** by the short logs, and **“B: a named one of these seven failed because of a specific production defect” is also NOT proven**. Independent production integration defects are present by source review (§8); do not infer source correctness from the control defect. This is an explicitly bounded classification, not an invented binary certainty. A corrected-control run in the authorized future task is needed to resolve residual failure causality.

The added fixedAcceptedSourceFreshnessCanBeProbedBeforeFinalArrival was not among failures. It manually installs scope/pair and calls private freshness helpers before delivery; it does not execute the admitted composition path and cannot fill this gap.

## 6. Candidate matrix and exactly one frozen mechanism

Y/N describe complete exact-path capability under the pin, not new executed tests. Y* means only a restricted value substitution is possible. An exact fake KNGuidance must be a KNDriveGuidance mock to satisfy the actual descriptor.

| Candidate | Actual path | Exact fake | Null | Ordinary throw | Exact count | Reentry inside getter | Isolate/restore | Prod change | Gradle change |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Static mock KNSDK or actual declaring KNBaseSDK | N | N | N | N | N | N | Y (close handle only) | N | N |
| Mockito mock/spy object instance, without replacing INSTANCE | N | N | N | N | N | N | Y (unused mock) | N | N |
| **Robolectric instance Shadow of KNBaseSDK** | **Y** | **Y** | **Y** | **Y** | **Y** | **Y** | **Y** | **N** | **N** |
| Reflective reversible b/l/l.a backing-state substitution | Y* | Y* | Y* | N | N | N | Y* | N | N |
| Mockito construction mocking of future SDK objects | N for existing singleton/getter boundary | N as complete control | N | N | N | N | Y (close handle) | N | N |

Object mocking alone makes a different object; production still reads final static KNSDK.INSTANCE. Mockito.spy does not rebind that field or instrument the existing object as that spy. Rewriting a static final singleton via unsafe facilities is neither an ordinary reversible field seam nor the selected mechanism. There is no companion owner to target.

Backing fields are public in this obfuscated artifact: KNBaseSDK.b is initialization state, l is b0/a, and b0/a.a is KNDriveGuidance. Snapshot/restoration could substitute a value or set b/l to make null, but real getter code would still execute; null l.a in initialized state allocates real guidance. No callback/read counter/controlled throw seam exists at those field reads. It fails the required complete control contract, so do not initialize the SDK or mutate its internals in the retry.

Construction mocking cannot count/intercept sharedGuidance invocations on an already existing singleton; returning null by initializing state is still the real getter. No additional supported complete mechanism is established.

### Frozen Shadow design (design only, not implemented)

Use a public no-argument test-only class, e.g. ShadowAcceptedKNBaseSDK, with:

- `@Implements(value = KNBaseSDK::class, isInAndroidSdk = false, callThroughByDefault = false)`.
- **Instance** `@Implementation protected fun sharedGuidance(): KNDriveGuidance?`. No @JvmStatic on this method, no companion-only implementation, no KNGuidance return descriptor.
- Instance `@Implementation protected fun __constructor__()` with empty body, preventing KNBaseSDK constructor work. KNSDK's trivial singleton allocation can remain; base class has no <clinit> in the inspected artifact. No initialized SDK or real KNDriveGuidance constructor is needed.
- A separate test-only sandbox-local controller with count and nullable synchronous action `() -> KNDriveGuidance?`. Getter increments count before invoking the action once; default returns null. A configured action may return the exact precreated KNDriveGuidance mock, null, throw IllegalStateException, or perform synchronous fixture mutation then return/throw. Never call the real getter, Shadow.directlyOn, or a real guidance constructor.
- On OriginalRootLaunchCustodyTest, class-level `@Config(shadows = [ShadowAcceptedKNBaseSDK::class])` alongside existing RobolectricTestRunner. This applies safe null control to old tests as well as new accepted-body tests. No package-global robolectric.properties, custom runner, annotation processor, Gradle change, or production test hook.
- Explicit controller reset in **both JUnit @Before and @After**: count0, action cleared/default-null, all captured fixture/guidance references released. Also reset between loop scenarios. A static @Resetter can be declared (Kotlin companion @JvmStatic), but do not rely on automatic invocation for a hand-written shadow with no generated ShadowProvider. Explicit lifecycle reset is authoritative.
- Keep controller, shadow, SDK classes and mocks in the test sandbox's classloader; no parent-loader singleton/controller, cross-test static fixture cache, parallel tests mutating one controller, or asynchronous action. The inherited final method is instrumented on KNBaseSDK and dispatches for KNSDK.INSTANCE; no INSTANCE mutation required.

Robolectric **4.13** primary source was inspected directly:
[Implements](https://github.com/robolectric/robolectric/blob/robolectric-4.13/annotations/src/main/java/org/robolectric/annotation/Implements.java) exposes the options above.
[AndroidConfigurer.withConfig](https://github.com/robolectric/robolectric/blob/robolectric-4.13/sandbox/src/main/java/org/robolectric/config/AndroidConfigurer.java) adds each shadow's target to instrumented classes.
[InstrumentationConfiguration](https://github.com/robolectric/robolectric/blob/robolectric-4.13/sandbox/src/main/java/org/robolectric/internal/bytecode/InstrumentationConfiguration.java) accepts explicitly instrumented classes; no relevant Kakao exclusion was found.
[ShadowWrangler](https://github.com/robolectric/robolectric/blob/robolectric-4.13/sandbox/src/main/java/org/robolectric/internal/bytecode/ShadowWrangler.java) picks methods using the defining class, resolves shadow instances up the real superclass chain, accepts public/protected methods and has explicit constructor handling.
The [official shadow guide](https://robolectric.org/extending/) also explains final-method support, declaring-class matching and @Config registration. Versioned source governs this design.

Existing 59 bodies remain unchanged; default-null intended behavior keeps their bounded admission tests distinct from positive composition. **Their behavior under the new Shadow is not yet executed**. Future tests must first verify direct real API dispatch to the Shadow with exact concrete mock/null/throw/count/reset, then exercise actual accepted-body capture, with outer counters/assertions. No production path may be replaced by a parallel fake source.

## 7. Preserved D230 contract and R1–R5

D230 remains design authority with one ABI clarification: its generic “guidance” test value must have the pinned concrete KNDriveGuidance runtime type. This does not add a product boundary.

Preserve actual acceptedFinalBody sole issuance; exact original pair; lexical active/composing scope; one claimAssembly before external guidance; exactly one getter in capture; same candidate consume once; irrevocable raw transfer; synchronous Attached detach before closing scope; retirement independent of capsule-null; no install/arm; no C.enter; no C FREE or root settlement. Count is diagnostic, never permission.

Current source is exactly D230. In failed source the diff leaves R1 finalExactNoWidget/canAcceptFinal, R2 worker command/continuation path, R4 attachment transaction and R5 returned P/H adoption bodies unchanged. R3 inherited-O checks and guarded exact debt drain are retained; new acceptedSourceFresh adds separate inherited-O checks before both H calls. Retirement integration adds obligations whose failures are discussed below; this does not reopen the already reverted R1–R5 cores. **R1–R5 CLOSED bounded preserved.**

## 8. Independent review of failed source, not a PASS

Production/test compilation PASS only establishes compilation. Positive composition evidence failed.

Structurally plausible parts: local fixed AcceptedContext; body-created pair/scope; claim before capture; one written getter site; exact candidate; consumed flag and capsule severance; capsule-null no longer prevents H debt/producers cleanup; exact slot comparisons; endpoint disposal intended before H cleanup; no install/arm/entry. These are useful source observations only.

**Independent source defects / retry requirements YES:**

1. **Disposition is conflated with slot erasure.** M1207–1224 sets cleanupUnresolved on false/throw but always directly clears the exact A endpoint slot in finally. HI.detach (HI260–273) marks its detached latch before revocation/disarm/capsule clearing; an exception before capsule.set(null) can leave raw retained while subsequent detach returns false. Direct slot clear is not detach completion. D230 §8 explicitly forbids substituting direct A-slot erasure for disposal. Preserve a truthful exact outstanding obligation; do not treat publication disappearance as successful disposal.

2. **Returned binding obligation is forgotten.** M1262–1267 adopts composeBinding, but retirement M1346 unconditionally nulls it, even when cleanupUnresolved=true. SealedNeedsCleanup is not cleanup success, and a boolean cannot identify the exact returned binding/epoch obligation. The attempted source has no explicit resolution transition for that obligation. Retry must distinguish confirmed bounded denial/raw release from unresolved typed cleanup debt; never fabricate a cleanup receipt or C FREE.

3. **Fatal disposal can skip local finalization.** Outer accepted finally calls disposeOwnEndpoint at M1276 before setting scope.active=false and clearing exact fields. dispose rethrows VM error/ThreadDeath. retire similarly sets retired=true before disposal at M1324; a fatal there skips scope/H/P/custody-slot work, while its finally clears issuedPair/issuedScope references and binding. A subsequent retire immediately returns. This is a concrete exception-ordering hole independent of getter stubbing. Use nested finally for available lexical cleanup and preserve unresolved obligations while propagating fatal failure. This is bounded cleanup ordering, not a promise to recover from VM failure.

These source defects are not demonstrated causes of the seven logged assertions; the intended transfer/disposal branches were not proved reached. Do not mislabel their inspection as executed failure reproduction. Duplicate detach(false) may mean already detached rather than new failure; track what is actually known instead of inventing a success/failure receipt from that boolean alone.

Additional evidence cautions: assertions in getter/parent Answers can be swallowed by P/S Throwable paths; record and assert witnesses after return. Precreate KNDriveGuidance mocks outside actions. The modeled reserve-unknown test manually sets phase/outcome and does not execute allocation failure. None of those tests can certify real SDK cleanup, general GC, device lifecycle or product activation.

## 9. Documentation scope and product state

Only this new audit and minimal additive prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md are authorized writes. Historical text is retained. Publish docs-only [skip ci], verify the resulting diff and remote main. No source/test/Gradle/workflow modification; no CI run or quota retry.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0; real driver0; actual accepted pair/scope issuance0; product compose/endpoint/install/arm/entry0; INIT/NEW0; C FREE/root settlement0. Physical attachment/lifecycle and voice/UI migration remain activation gates.

## 10. Exactly one NEXT EXACT TASK

**DORMANT ACCEPTED-FINAL EXACT PAIR / LEXICAL SCOPE / ASSEMBLY-COMPOSE INTEGRATION RETRY + DETERMINISTIC TESTS ONLY.**

Restart from authoritative D230 source/test tree as preserved by ba0c4afd… plus this documentation. **Never wholesale cherry-pick any failed D231 commit.** Re-derive the smallest private integration from D230 and this recovery audit, correcting §8. Use only the frozen KNBaseSDK instance Shadow with KNDriveGuidance return; no production test hook/Gradle change.

Within that future task, establish exact real API→Shadow control and outer witnesses before claiming integration evidence; capture/disassemble the actual compiled accepted-source call when a build artifact is available and resolve the §1 caller-bytecode gap. This is a required evidence check inside the single selected retry, not authorization for an audit-time build or extra independent task. Preserve 59 existing tests and R1–R5; close newly exercised failures individually. No install/arm, real driver/product wiring, provider/device call, C.enter, INIT/NEW, C FREE/root settlement or activation.

Selected, NOT STARTED. **STOP.**
