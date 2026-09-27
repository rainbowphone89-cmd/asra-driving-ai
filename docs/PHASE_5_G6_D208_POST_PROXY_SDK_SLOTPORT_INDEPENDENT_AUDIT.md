# D208 — Post-D207 dormant Kakao proxy / SDK SlotPort independent audit

## 1. Verdict, immutable inputs and scope

**Verdict A; concrete residual implementation blocker NO.** D207 satisfies D206's dormant adapter contract within the source, deterministic offline and real pinned-SDK compile boundaries below. This does not authorize product wiring or real calls.

Remote main was checked before work and matched `8e3dbd4457c7e6935c46020e1e4ed242164fb07d`. D206 design main: `6903804437e60f8e8e2b589e42a2d562dd6b784c`. Audited final implementation: `26e45b959017c53a764f9833fd5a95f609285fb4`.

GitHub comparison independently confirms exactly five effective implementation paths:

- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateProxy.kt`
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceSdkSlotPort.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateProxyTest.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceSdkSlotPortTest.kt`
- `app/android/app/build.gradle.kts`: only two added testImplementation dependencies, Robolectric 4.13 and Mockito 5.12.0.

Production dependency `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02` is unchanged. The final implementation commit relative to initial `c788d2a399bcc1ec85d1c7f94b5f504dfae7ff13` changes only ProxyTest, adding the port spy and explicit reference assertions. Implementation→input main changes only the three authoritative docs and D207 provenance. No core, MainActivity or KNApplication delta.

Read the current handoff prefix, D206, D207, both production adapters, both complete test files, Gradle, WeakIngress and relevant Slots integration. The OriginalAPort interface was inspected only to establish the successor boundary. No historical document sweep. D208 performed no tests/builds/CI reruns, SDK lifecycle/provider/device calls or source edits.

## 2. Proxy: actual interfaces, all 17 methods and custody

Source references below are relative to the action directories above at final implementation. Proxy lines 17–27 implement all six actual vendor interfaces and contain only immutable `ingress: WeakIngress`. Computed binding/proxyKey/detached accessors have no backing fields. Top-level final class, no outer Activity capture, resolver, callback lambda, retarget/rebind API or SlotPort back edge. No strong endpoint, OriginalAPort, O, guidance, view, trip, Context, payload or Checkpoint field.

Proxy→WeakIngress is strong; WeakIngress→HostIngress is WeakReference. Its existing binding/key/detached metadata does not add a raw endpoint edge. Local promotion during synchronous dispatch is allowed. Structural inspection is not a GC experiment or a guarantee that a future OriginalAPort cannot retain a closed checkpoint/raw stamp. Owner-side SlotPort deliberately holds original guidance/proxy for its invocation; caller confinement remains a future owner obligation.

All methods below have the actual SDK declarations, direct same-named WeakIngress calls and original reference arguments:

| Slot | Overrides |
| --- | --- |
| STATE (9) | guidanceGuideStarted; guidanceCheckingRouteChange; guidanceRouteUnchanged; guidanceRouteUnchangedWithError; guidanceOutOfRoute; guidanceRouteChanged; guidanceDidUpdateIndoorRoute; guidanceDidUpdateRoutes; guidanceGuideEnded |
| LOCATION (1) | guidanceDidUpdateLocation |
| ROUTE (1) | guidanceDidUpdateRouteGuide |
| SAFETY (2) | guidanceDidUpdateSafetyGuide; guidanceDidUpdateAroundSafeties |
| VOICE (3) | shouldPlayVoiceGuide; willPlayVoiceGuide; didFinishPlayVoiceGuide |
| CITS (1) | didUpdateCitsGuide |

`guidanceRouteChanged` has six total arguments: guidance, fromRoute, fromLocation, toRoute, toLocation, changeReason. Indoor route, multiRouteInfo, safety guide and safeties retain nullable declarations. Voice newData is `MutableList<ByteArray>`; shouldPlayVoiceGuide returns Boolean. Real production and unit Kotlin compilation against the unchanged pin supports all six interfaces, all 17 signatures and the typed delegate properties. These are not homemade fake interface declarations. D206's pinned binary inventory resolves the abbreviated web reference signature; no new vendor binary execution is claimed.

### Main lane, opacity and exceptions

Proxy lines 29–32 capture main = Looper.getMainLooper(), then require main != null and Looper.myLooper() === main. Each of all 17 callback bodies checks this before its WeakIngress call. Ordinary Exception around gate/dispatch returns Unit or false. No production catch(Throwable), fatal recovery or rollback claim.

Off-lane has no WeakIngress dispatch, payload getter, list/byte traversal or app effect by source inspection. Every argument passes directly in the same stack; no error inspection, toString, size, copy, payload identity derivation or durable storage. No Handler, post, runOnUiThread, queue, wait or blocking construct. Kotlin generated non-null ABI checks are not app authority or payload reads. Conforming nullable payloads remain opaque.

## 3. SlotPort and unchanged core integration

SlotPort lines 7–20 fix one original KNGuidance and exact proxy, derive binding/key, and admit matchesOriginal only on main with identity `===`. No unrelated tuple injection, current/sharedGuidance lookup, equals-based match or retarget API. Construction performs no SDK operation.

| Core order | Actual getter/setter property |
| --- | --- |
| STATE | guideStateDelegate |
| LOCATION | locationGuideDelegate |
| ROUTE | routeGuideDelegate |
| SAFETY | safetyGuideDelegate |
| VOICE | voiceGuideDelegate |
| CITS | citsGuideDelegate |

The exhaustive actual/read/setOwn/clearOwn branches (lines 22–67) map these identically. read gates before actual getter: null→NULL_SLOT, exact proxy→EXACT_OWN, other→FOREIGN; off-lane/ordinary getter Exception→READ_FAILED. setOwn requires main and non-detached proxy and writes the same exact proxy to the selected typed property. A setter throw propagates; no assumption that it wrote nothing.

clearOwn requires main but permits detached cleanup; its immediate selected actual getter must be `=== proxy` before a null setter. Foreign/null mismatch throws without clearing. Getter/setter failures propagate. Separate core readback remains. D206's twelve field-only accessor bytecodes support this immediate comparison/write under serialized main-lane writer discipline. This is not atomicity against arbitrary unmediated writers; current legacy product writers have not been migrated.

Slots still owns all-null preflight, setter attempt before call, normal return recording, exact readback, final all-six reread, separate arm reread, and all-six cleanup. Every install/arm observedRead failure maps READ_FAILED→GETTER_FAILED or FOREIGN→FOREIGN_PRESENT, detaches, then records sticky E cleanup evidence. Cleanup continues through all six, clears only exact own, rereads after normal clear, and includes E.cleanupFailed in allClean. Failure disarms/records C cleanup failure; later null cannot erase it. Expected own is not foreign; null is not automatically foreign.

R1 freshness remains delegated to existing installFresh/armFresh with the D204 post-parent producer fence; the new port cannot bypass those calls. R2 classifications pass unchanged into observedRead. No new lock, core API or ledger. Neither adapter/Slots initiates C.enter, cleanupSucceeded, C FREE, vendor INIT/NEW or root settlement. The callback test's isolated fake C entry is not vendor entry or a production SlotPort operation.

## 4. Actual test bodies: 4 Proxy + 6 SlotPort @Test

Counts were independently checked, but do not substitute for assertions. The following is inherited D207 offline evidence, not a D208 execution.

| Actual test method | Executed stimulus/assertions and limit |
| --- | --- |
| Proxy: exactRealInterfacesAndOnlyWeakIngressDurableField | Six real interface assignability checks; one nonstatic/nonsynthetic field of WeakIngress type; target is WeakReference and points to endpoint. Compile corroborates the interface checks. Source top-level/no-closure structure closes the synthetic-field caveat; no forced GC or full heap proof. |
| Proxy: mainAdmissionForwardsSeventeenTypedCallsWithOpaqueCollections | Invokes all 17 actual methods after fake arm/entry; start COMMITTED, effects increase, voice true, end ENDED. Passes null indoor route/multiRouteInfo/safety, opaque throwing route/safety lists. Spy checks argument identity for error, all six route-change arguments, routes, location, around-safeties, CITS and voice/newData. Payload mocks have no interactions. Not an exact call-count/identity assertion for every one of 17. Null safeties and all alternate nonnull nullable variants are not separately executed. Source proves the remaining direct mappings. |
| Proxy: workerDeniesBeforeWeakPromotionWithoutPostingAndVoiceDefaultsFalse | Worker invokes start, checkingRouteChange, willVoice, shouldVoice; bounded join, no failure, start reads/effects zero, voice false; main start subsequently reads once. All-17 off-lane denial and no-post follow source; no dynamic all-17 worker matrix or queue-drain assertion. |
| Proxy: wrongGuidanceDetachAndDeterministicWeakNullDeny | CheckingRouteChange/queryVoice deny for wrong guidance, detached endpoint and explicitly cleared weak target, with unchanged effects and false. Selected families, not every family × every denial state. |
| SlotPort: actualSixTypedPropertiesUseOneProxyAndExactOwnCleanupAfterDetach | All six NULL→set→EXACT_OWN, six assertSame(proxy), exact original mismatch, binding/key identity, detached exact-own clear→NULL, C unconsumed. |
| SlotPort: foreignIsNeverClearedAndNullIsNotAnOwnClear | STATE foreign remains same identity after rejected clear; null clear also rejects. Exhaustive source branches extend mapping to six slots. |
| SlotPort: workerRejectsEveryPhysicalOperationBeforeSdkAccess | Worker STATE read/match/set/clear yield READ_FAILED/false/fail/fail; verifyNoInteractions(g). Shared gate source covers other slots. |
| SlotPort: readFailureAndTransientForeignStayStickyThroughAllSixCleanup | Standalone getter exception yields READ_FAILED, then mock reset. Separate transient preflight foreign→null install refuses/detaches; E/C cleanupFailed true; cleanup outcomes=6/allClean=false; no receipt, C PREPARED/unconsumed. Getter-failure sticky recording is source/inherited-core proof, not demonstrated by the reset portion. |
| SlotPort: installedRealPropertiesArmAndSweepWithoutVendorEntryOrFree | Actual core install/arm, C PREPARED/unconsumed, detach/all-six cleanup, allClean=true, all slots null, no no-entry receipt, no C FREE. |
| SlotPort: setterWriteThenThrowIsRereadAndExactlyCleaned | Mock setter calls real field write then throws; install refuses, endpoint detached, STATE null after cleanup, six outcomes and C unconsumed. No separate setter-count assertion; body/source establish the attempted-write schedule. |

Final test-only commit really adds `call.arguments[index] === value` checks, including the full route-change tuple and original MutableList. Byte content deep immutability is not independently asserted; production proxy has no byte/list operations. Throwing lists plus observed forwarding and source opacity support nontraversal; merely swallowing a list Exception would not alone prove it.

No-main/Looper-throw dynamic cases, all17 off-lane/denial matrices, immediate foreign-change hooks, explicit clear-setter/readback failure hooks and all four adapter-specific foreign→null phases are not newly executed here. Adapter R1 parent-loss dynamics likewise are not newly added. Unchanged core regressions plus inspected integration provide bounded preservation; these missing adapter harness permutations are OPEN EXECUTED EVIDENCE, not fabricated PASS or a concrete defect. D206's planned test matrix must not be reported as fully executed.

### Harness qualification

Robolectric supplies an emulated Android Looper, not a device. Mockito KNGuidance CALLS_REAL_METHODS is created without useConstructor; the harness bypasses instance constructor/lifecycle initialization and uses delegate field accessors. D206 static accessor evidence supports their simple semantics. These are actual intercepted SDK methods, so “no SDK code whatsoever ran” would be inaccurate. Tests do not invoke INIT/NEW/navigation/provider/device or real SDK callback delivery; they do not prove native runtime or class-loading behavior generally.

Other SDK payloads are mocks. Test-only reflection installs guidance before fake composition and the spy before attachment; neither creates a supported production retarget API. The spy intentionally records test invocation references and cannot certify real OriginalAPort checkpoint/payload nonretention. Test worker Throwable recording/runCatching does not change the production Exception policy.

## 5. Inherited exact-head CI independently checked

[Run 36313813921 / job 108604624495](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36313813921/job/108604624495), attempt 1, completed / failure. Run head and checkout fetch/log both identify `26e45b959017c53a764f9833fd5a95f609285fb4`.

| Evidence | Result |
| --- | --- |
| Model summary | tests 479, pass 479, fail 0 |
| :app:compileDebugKotlin | PASS |
| :app:compileDebugUnitTestKotlin | PASS |
| :app:testDebugUnitTest | PASS; BUILD SUCCESSFUL in 1m12s |
| :app:assembleDebug | PASS; BUILD SUCCESSFUL in 18s |
| Upload artifact | FAIL: Failed to CreateArtifact: Artifact storage quota has been hit |
| Overall workflow | FAILURE |

Job steps/log establish upload as the failed step; no unit/compile/debug failure. Android task success supports the discovered test suite; no separate per-test XML result total is invented from console output. This is actual pinned-interface/property compile evidence, not SDK runtime behavior. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** D208 ran no new tests/builds or CI; no quota rerun.

## 6. Remaining boundary classification and successor rationale

| Boundary | Classification / consequence |
| --- | --- |
| Six actual interfaces/17 signatures; fixed six properties; Looper-first source; weak proxy field graph; exact own-only clear | SOURCE-CLOSED within D206, supported by inherited real compile and selected offline tests |
| Actual original-A adapter, each getter checkpoint, publication/drop/local authority mapping | OPEN ADAPTER |
| TTS/audio focus/recognizer/local revision/UI microsteps; real adapter checkpoint nonretention | OPEN ADAPTER |
| MainActivity physical migration, all-writer mediation and owner SlotPort invocation lifetime | OPEN ADAPTER; dormant additions do not migrate existing callers |
| Actual INIT/NEW, synchronous vendor callback inside it, device/provider behavior | OPEN EXECUTED EVIDENCE; separate authorization required |
| Bounded two-worker core schedules | OPEN EXECUTED EVIDENCE; off-lane rejection is not core concurrency proof |
| Additional adapter harness permutations listed in §4 | OPEN EXECUTED EVIDENCE; source bounds stated, no concrete failure inferred |
| Clean baseline / C FREE / app-wide once enforcement | OPEN ADAPTER for production admission/wiring, OPEN EXECUTED EVIDENCE for baseline/idle proof; no FREE authority created |
| Concrete residual D207 defect | None established; no source-backed failing schedule requiring repair |

Earliest next boundary is **OriginalAPort design/evidence audit before implementation**. D200's orchestration contract is embodied in the unchanged OriginalAPort interface, but signatures such as readStart, readLocation, queryVoice, beforeVoiceWill and presentEnded do not choose concrete original-A field access, each audio/UI microstep or local revision proof. D206 §6 expressly leaves these OPEN ADAPTER and requires each checkpoint to remain synchronous and bracket each getter/effect. Its §7 implementation scope excludes OriginalAPort. Consequently D200/D206 alone do not establish a concrete, frozen mapping of the private-state seams needed to safely jump to implementation.

The selected audit should inspect only relevant original-A callback/getter/audio/UI/publication/lifecycle seams and existing checkpoint contract, map each external seam and reentry/loss check, fix raw/checkpoint lifetime and revision evidence, and decide whether an isolated dormant adapter can be implemented without physical migration. It should identify any narrower prerequisite with source evidence. No OriginalAPort implementation, MainActivity modification, wiring or SDK execution is selected here.

## 7. Product state and documentation closeout

Actual proxy and SDK SlotPort source now exist but remain DORMANT. Actual OriginalAPort/product caller/wiring absent. MainActivity/KNApplication unchanged; no SDK lifecycle/provider/device entry authorized. Production C UNKNOWN_BASELINE; no-reuse/app-wide once NOT ENFORCED; SDK idle NOT PROVEN. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; Fuel OFF; planning_dispatch=false; version 0.5.21/code50. No C FREE, active reinit or Fuel/B/readiness change.

D208 changes only this audit and the minimal leading authoritative sections of ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md; prior history remains intact. The docs-only [skip ci] commit is a child of the verified input main. Its immutable SHA and final remote verification are recorded in the completion report (no self-referential SHA inserted into this document).

**Exactly one NEXT EXACT TASK: DORMANT ORIGINAL-A PORT / PER-GETTER AND EFFECT CHECKPOINT DESIGN / EVIDENCE AUDIT ONLY.**

Selected only; not started. STOP.
