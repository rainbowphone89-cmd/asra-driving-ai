# D207 — Dormant Kakao six-interface proxy / SDK six-slot adapter implementation provenance

## Immutable input, implementation scope and verdict

Input remote main: `6903804437e60f8e8e2b589e42a2d562dd6b784c`, checked before changes. D206 design/evidence audit is the frozen contract. Implementation final SHA: `26e45b959017c53a764f9833fd5a95f609285fb4`. Initial implementation `c788d2a399bcc1ec85d1c7f94b5f504dfae7ff13` compiled and passed unit/debug; one later test-only commit `26e45b959017c53a764f9833fd5a95f609285fb4` added direct reference-identity assertions. Final exact-head CI below is authoritative.

**Implementation PASS bounded.** Effective input→final implementation change is exactly:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateProxy.kt` (new);
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceSdkSlotPort.kt` (new);
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateProxyTest.kt` (new);
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceSdkSlotPortTest.kt` (new);
- `app/android/app/build.gradle.kts`: **test-only dependencies** `org.robolectric:robolectric:4.13`, `org.mockito:mockito-core:5.12.0`. No production behavior/dependency version changed.

No HostIngress/Slots/P/C/E/F/H/L/V/O source/test, MainActivity, KNApplication, product caller or provider change. No actual vendor INIT/NEW, navigation/device/provider call or real SDK callback execution.

## Production boundary

Proxy is an internal final Kotlin class implementing the pinned SDK's six real interfaces `KNGuidance_GuideStateDelegate`, `KNGuidance_LocationGuideDelegate`, `KNGuidance_RouteGuideDelegate`, `KNGuidance_SafetyGuideDelegate`, `KNGuidance_VoiceGuideDelegate`, `KNGuidance_CitsGuideDelegate` under `com.kakaomobility.knsdk.guidance.knguidance`. Android Kotlin compile against `knsdk_ui:1.12.8-hotfix02` proves all17 exact overrides, nullability, `MutableList<ByteArray>`, Boolean return, same proxy assignability to each of six typed properties.

Its sole instance field is immutable WeakIngress. Binding/proxyKey/detached are computed accessors; no endpoint/guidance/payload/Activity/port/context/checkpoint/lambda or retarget field. Strong SDK slot→proxy→WeakIngress→raw-free Binding/ProxyKey/E/C graph; WeakIngress→HostIngress via WeakReference. Actual raw capsule remains endpoint-side. The proxy accepts no current host/guidance resolver.

Each override checks main = Looper.getMainLooper(), then main != null && Looper.myLooper() === main inside an ordinary-Exception boundary before WeakIngress dispatch. Off-lane Unit effect0; Boolean false. Exactly same method name, raw guidance and opaque original payload references are passed synchronously; no payload getter, toString, copy, list/byte traversal, logging, queue/post or delayed work. It does not duplicate WeakIngress currentness or implement orchestration. Ordinary Exception fails closed, Throwable fatal recovery/rollback is not claimed.

SlotPort fixes one original KNGuidance and one proxy. It derives binding/proxyKey from proxy, holds no unrelated injected tuple and has no retarget API. It is constructed/used by trusted owner invocation only; proxy/core/epoch never retain it. Exact six property mapping:

| Core slot | SDK property |
| --- | --- |
| STATE | guideStateDelegate |
| LOCATION | locationGuideDelegate |
| ROUTE | routeGuideDelegate |
| SAFETY | safetyGuideDelegate |
| VOICE | voiceGuideDelegate |
| CITS | citsGuideDelegate |

matchesOriginal requires main lane and `guidanceIdentity === original guidance`, no equals/current lookup. read uses one actual typed getter after main gate; null→NULL_SLOT, exact proxy `===`→EXACT_OWN, other→FOREIGN, ordinary getter Exception/off-lane→READ_FAILED. setOwn requires main and attached proxy, writes same one proxy via typed setter; throwing setter remains potentially written for Slots' all6 cleanup. clearOwn requires main, directly rereads actual selected getter and only if `=== own proxy` writes null; detached proxy is allowed in cleanup. Null/foreign mismatch or ordinary getter/setter throw propagates to Slots cleanup and cannot silently clear foreign. Slots owns post-clear readback, sticky E/C failure and all6 sweep. No C.enter, C FREE, vendor expression or root settlement here.

No Checkpoint parameter/field/closure. OriginalAPort per-getter/TTS/audio focus/recognizer/local revision/UI remains OPEN ADAPTER. The D203/D205 closed-checkpoint raw-stamp retention qualification remains intact.

## Deterministic fake evidence and limits

Two actual production adapter tests run under Robolectric controlled Looper with Mockito `CALLS_REAL_METHODS` for KNGuidance's pinned field-only delegate accessors; Mockito bypasses the SDK constructor. Other SDK payloads are test mocks. No actual SDK init/navigation/native callback. Test-only reflection substitutes the fake fixture's same-call guidance before P assembly; production P/HostIngress code is unchanged. No forced GC or queue.

Proxy tests (4 @Test): compile-time actual six interface assignment; sole field and WeakReference structural inspection; main-lane first start plus 17 typed callback calls, nullable payloads, throwing-on-traversal route/safety lists, voice Boolean; Mockito spy invocation assertions on exact error, six route-change references, route list, location, safety list, CITS and voice bytes; zero payload-mock interactions. Worker off-lane sends named callbacks, asserts zero read/effect and false; main afterwards succeeds. Wrong guidance, detached endpoint and deterministic cleared weak target deny. These tests prove selected payload identity assertions; they do not claim full real OriginalAPort microstep behavior.

SlotPort tests (6 @Test): all six actual typed getters/setters and same proxy identity, exact original mismatch, null/own/foreign mapping, exact-own cleanup after detach, foreign/null no-clear, worker zero SDK access, getter Exception→READ_FAILED, transient preflight FOREIGN→later null sticky E/C failure with all6 cleanup, successful S.install/arm/all6 cleanup without C entry/FREE, setter real write→throw ambiguity and cleanup. Existing HostIngress/Slots R1/R2 deterministic regressions also remain in the full Android unit suite. Tests are offline mocked semantics, not physical SDK runtime proof.

Separate local focused invocation NOT RUN: local workspace has no Gradle/Android SDK/kotlinc. CI full Android unit executes the adapter tests. Model and debug compile evidence is the exact final implementation run; no D207 docs execution evidence.

## CI and product limits

Final implementation CI: [run36313813921 / job108604624495](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36313813921/job/108604624495), exact head `26e45b959017c53a764f9833fd5a95f609285fb4`, attempt1. Model479/479 PASS (fail0); Android `:app:compileDebugKotlin`, `:app:compileDebugUnitTestKotlin`, `:app:testDebugUnitTest` PASS (BUILD SUCCESSFUL in 1m12s); debug `:app:assembleDebug` PASS (BUILD SUCCESSFUL in 18s). Artifact upload FAIL solely `Failed to CreateArtifact: Artifact storage quota has been hit`; overall workflow FAILURE. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** No quota-driven rerun. Initial implementation run36313555241/job108603913872 (head `c788d2a399bcc1ec85d1c7f94b5f504dfae7ff13`) had model479/479 PASS, Android unit/compile PASS, debug PASS, upload artifact quota FAIL/overall FAILURE; not final exact-head evidence.

No actual product wiring: MainActivity continues to implement six interfaces and assign itself; KNApplication unchanged. No actual OriginalAPort. Production C UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN/NOT ENFORCED; SDK idle NOT PROVEN. G6-ACTIVE OPEN, G6-EXEC OPEN, real-call authorization NO, Fuel OFF, planning_dispatch=false, version0.5.21/code50. SDK synchronous callback within vendor INIT/NEW and bounded two-worker core schedules remain OPEN EXECUTED EVIDENCE. Main-lane worker rejection is not a substitute for core concurrency execution.

**Exactly one NEXT EXACT TASK: POST-D207 DORMANT KAKAO SIX-INTERFACE PROXY / SIX-SLOT SDK ADAPTER INDEPENDENT AUDIT ONLY.** Independently inspect source/test and final compile evidence; classify concrete defect vs future OriginalAPort/runtime prerequisites. Audit/documentation only, selected but not started. STOP.
