# D234 — Private accepted-guidance acquisition boundary implementation provenance

Date: 2026-09-28 UTC.
Repository: rainbowphone89-cmd/asra-driving-ai.
Verified input main: `e6893247ff0ab79686e57155f86a29a9d55bf39a`.
Implementation: `e242266988ceb3ababf452090e55ebf546329fc3`.
Scope: dormant private boundary and deterministic tests only. Verdict: **PASS bounded**.

## Change and authority

The implementation changes exactly MainActivity.kt (+14/−2) and OriginalRootLaunchCustodyTest.kt (+176/−0), with no Gradle/core/KNApplication/product launch changes. MainActivity declares private non-inner `AcceptedGuidanceAccess` with its sole `read(): KNDriveGuidance?` operation and private stateless `RealAcceptedGuidanceAccess`, whose operation is exactly `KNSDK.sharedGuidance()`. The owner stores a non-null immutable private access reference. Its companion create requires that reference as the eighth, no-default argument and forwards the identical object into construction. Existing validation, root/P/H chronology, worker/route/final and retirement bodies remain unchanged. The five-argument outer product-private factory remains unchanged and always passes the real singleton; its supported caller has no source substitution parameter or alternate factory.

No production owner call to `guidanceAccess.read()` was added: constructor/create/prepare/start/worker/route/final/acceptedFinalBody/retire read0. Existing product SDK calls outside this new dormant path are not migrated. Access does not store a guidance result, count/once flag, root/key/claim, pair/scope, callback, Activity/Context, driver or async state. Exactly-once authority remains future accepted AssemblySource.capture, not this transport. acceptedFinalBody remains diagnostic-count only; pair/scope/claimAssembly/compose/endpoint/install/arm/entry remain unissued. Retire and its known later-integration obligations remain unchanged.

## Executed evidence

The 59 prior `@Test` bodies and normal outer-factory Fixture.create path are preserved. Eleven tests were appended. A fixture-local Java Proxy implements the private access interface; the test helper reflects the exact private owner Companion.create signature, supplies the existing exact attachment record and real C/Pco/H/L/V fixture context, and checks that core validation/preparation succeeds. It never invokes the private constructor directly. A concrete `Mockito.mock(KNDriveGuidance::class.java)` returns by identity on one deliberate fake read; separate fresh fixtures qualify null, exact ordinary throw/cause, and synchronous witness mutation, each with one counted read. Core create, start and retire each leave the fake read count at zero. Reflection verifies outer five-argument and core eight-argument signatures, exact real singleton identity through the normal outer factory, the sole zero-argument concrete-return operation, singleton-only real fields, immutable owner field and absence of guidance-result owner field. The diagnostic final path leaves access unread and pair/producer/endpoint slots empty. These reflected fake reads prove transport behavior only; they are not accepted source or exactly-once product proof. Unit tests never call the real adapter/read or KNSDK install/init/sharedGuidance. No Shadow, Mockito static interception, new dependency, device or provider was added.

Exact-head [run 36378155849 / job 108788121055](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36378155849/job/108788121055), attempt 1, checked out `e242266988ceb3ababf452090e55ebf546329fc3`. Model interpreter **479/479 PASS**. Production and test Kotlin compile, Android full unit task `:app:testDebugUnitTest`, and `:app:assembleDebug` **PASS**. APK upload **FAIL** solely because GitHub artifact storage quota was hit; overall workflow FAILURE. No quota-only rerun. The exact concrete mock, private Proxy and core-create execution gates passed in that full unit task.

## Preserved state and next boundary

R1, R2, R3, R4 and R5 remain **CLOSED bounded**. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0; real driver0; accepted pair/scope issuance0; product compose/endpoint/install/arm/entry0; INIT/NEW0; C FREE/root settlement0. D231 exceptional-cleanup lessons remain for later integration.

**NEXT EXACT TASK: POST-D234 PRIVATE ACCEPTED-GUIDANCE ACQUISITION BOUNDARY INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
