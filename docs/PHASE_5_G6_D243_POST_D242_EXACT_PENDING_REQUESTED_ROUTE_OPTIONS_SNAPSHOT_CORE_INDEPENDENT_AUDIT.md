# D243 — Post-D242 exact-pending requested route options snapshot core independent audit

Date: 2026-09-28. Model/reasoning requested: GPT-6 Astra / Medium.
Scope: independent source/test/inherited-CI audit and documentation only. Source0, test0, Gradle0, test/build execution0, CI rerun0, SDK/vendor execution0.

## 1. Verdict

**Verdict A. Concrete residual D242 blocker NO, bounded.** D242 implements D241 section12's SDK-free, read-only, authority-free exact-pending metadata primitive. It does not close direct C.enter/vendor-entry prerequisites. D239/D240 closure and R1–R5 CLOSED bounded remain preserved.

Start remote main exactly matched `3c435158a4814177c08b7fecbddbe02cade0c7e3`. Pins:
- D241 design/input: `758ad04a0fd4846dd9477d5db388c0e583538245`.
- D242 implementation: `d4f4cc079167b6e7e2c83e98493168a4e2f9456a`.
- D242 closeout/current audit input: `3c435158a4814177c08b7fecbddbe02cade0c7e3`.
- Inherited CI: run36393601976 / job108834722735 / attempt1.

Read authoritative handoff prefix, D242 provenance, D241 selected contract and remaining-dependency sections, exact compares, targeted O source and the full34-test file. The recursive input tree has no AGENTS.md. Production44 Kotlin/Java files were searched for the new identifier; only the definition exists. For NEXT selection, only targeted HI phase/capsule/detach, SDK SlotPort identity, Slots.cleanup and MainActivity install/handoff excerpts were inspected; no whole downstream implementation rereview or design execution.

## 2. Exact scope and preservation

[Implementation compare](https://github.com/rainbowphone89-cmd/asra-driving-ai/compare/758ad04a0fd4846dd9477d5db388c0e583538245...d4f4cc079167b6e7e2c83e98493168a4e2f9456a) contains exactly:
- app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt: +17/−0.
- app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshotTest.kt: +125/−0.

[Closeout compare](https://github.com/rainbowphone89-cmd/asra-driving-ai/compare/d4f4cc079167b6e7e2c83e98493168a4e2f9456a...3c435158a4814177c08b7fecbddbe02cade0c7e3) contains exactly ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md (+8/−0 each) and D242 provenance (+35/−0). MainActivity, HI, custody, C/E/F, Proxy, Slots, Gradle and KNApplication unchanged.

Direct old/new body comparison: **existing24 exact preserved; modified0; removed0; new10; final34**. Also, after removing only the new assertNotSame import, the entire old file prefix through the last old test is exactly preserved; appended helpers/tests precede only the original class-closing brace. The old17 statement in the D242 instruction was an input-count error, not the authoritative baseline.

All old bodies reviewed, in original order:
1. linkFilterAndDestinationTypeArePartOfTargetIdentity
2. nullableBlankAndNonBlankIdentifiersRemainDistinct
3. unsupportedPresentTargetExtensionBlocksCompleteEnvelope
4. envelopeCopiesMutableListsAndScalarValues
5. explicitEmptyLaunchAcceptsOnlyReadableEmptyOrSdkNullStops
6. nonemptyOrUnreadableStopObservationBlocksEnvelope
7. everySupportedConfigurationFieldAndUseMultiRouteInvalidatesOnChange
8. configurationReadStatesArePreservedAndMissingConfigurationBlocks
9. fractionalFiniteOriginIsCopiedExactlyWithoutConversion
10. absentNanAndInfiniteOriginsAreRejected
11. valueProjectionChangeInsideStableCounterBracketIsRejected
12. counterChangeInsideCaptureRejectsStableBracket
13. routeLocationAndProgressInvalidateThenPermitFreshEnvelope
14. remainingDiagnosticsPreserveSuccessFailureAndNegativeUnavailability
15. lifecycleStopResetSupersedingLaunchAndContradictionStayFailClosed
16. d088BackgroundReturnWithReadableSdkDataDoesNotRestoreAuthority
17. supersededCallbacksAndNewLegitimateLaunchPreserveGenerationBinding
18. outputIsSanitizedAndMakesEveryNonClaimExplicit
19. appFlagOrReadableSdkStateCannotReplaceMatchingLaunchAndStart
20. newProcessHasNewEpochAndNoInheritedBinding
21. firstStartAssociationSurvivesLastAvailableObservationIncrement
22. firstStartFinalObservationExhaustionCannotReportSuccess
23. firstStartAlreadyTerminalObserverCounterRejectsAndBalancesEvent
24. delegateForwardingAndZeroMutationArePreserved

Existing observation behavior and test assertions were not weakened by this delta.

## 3. Source contract

Line references below use the current audit input. O = ActiveGuidanceObservationState in ActiveGuidanceSnapshot.kt.

```kotlin
@Synchronized
internal fun exactPendingRequestedRouteOptions(
    generation: Long,
    tripReference: Any,
): ActiveGuidanceRequestedRouteOptions?
```

| Check | Source-backed finding |
| --- | --- |
| Exact shape | O1747–1758: one internal synchronous method, no overload, optional/default/nullable input or current-generation fallback. |
| Present pending | O1752 early null when pendingLaunch absent. |
| PENDING only | O1753 denies every other continuity state. UNBOUND/BOUND/LOST cannot succeed. |
| Generation | O1754 denies numeric inequality. |
| Trip | O1755 denies reference inequality `!==`, exactly requiring `===` on success. No trip equals/hash/string comparison or resolver. Nonnull signature also denies the stored null before bind. |
| Return | O1757 is exactly `pending.manifest.requestedRouteOptions.copy()`. No stored object or manifest export; no cache. |
| Three immutable fields | O125–130 has only val routePriority:String, val routeAvoidOptions:Int, val routeConfigurationArgumentState:ActiveGuidanceReadState. Data-class copy defaults to all original field values, including noncanonical String and nondefault enum state. |
| Original source | O1686–1696 beginLaunch copies the supplied options into private LaunchBinding.manifest; bindPendingTrip O1709–1716 copies that binding with exact trip. Query reads that current private manifest. |
| Source read-only | Body contains only field reads, comparisons, early returns and data-class copy. No state assignment, invalidateLiveAuthority, advanceCounter, lease/profile mutation, callback, dispatch, SDK access or other observation transition. |
| State loss | failPendingLaunch clears pending and sets UNBOUND (O1761–1769); matching start sets BOUND and clears pending (O1805–1810); lifecycle/SDK reset call loseContinuity; loseContinuity clears pending (O2357–2368). Counter exhaustion also clears pending. Superseding beginLaunch replaces the binding. |
| No new state | Source delta is only comment/annotation/method. Added cache/token/lease/authority handle/counter/history0. |
| Dormant | Exact-name scan of all44 current src/main Kotlin/Java files: one definition, production call sites0. No MainActivity/HI/C.enter caller. |

The short source comment states exact O-local PENDING generation/trip metadata, no mutation, and no H/entry authority. Inputs/result introduce no H/LegacyHostGeneration/LaunchClaim/root/host/owner token. The result holds no trip/O/A/view/guidance/endpoint/pair reference, callback or collection.

Existing O monitor via @Synchronized is the entire atomicity boundary. This proves the tuple at one O-local read moment only. It does not prove H and O jointly current, grant a later freshness lease, or authenticate A, pair, endpoint, raw guidance/view, lineage, attachment, parent, C.enter or vendor permission. Future exact H→O bracketing/freshness requires separate review.

SDK type/import/decode/valueOf/AAR lookup additions0. ownership.enter/initWithGuidance/guideNewDestinations additions0. No consume-on-read; copied metadata is not a capability.

## 4. New10 test-body audit

| # / test | Actual assertion and bounded meaning |
| --- | --- |
| 25 exactPendingSnapshotPreservesAllOriginalFieldsVerbatim | Full options equality, exact NOT_A_CANONICAL_KN_PRIORITY, avoid37, UNSUPPORTED and assertNotSame(original,snapshot). The priority is preserved as data; it is not validated for vendor dispatch. |
| 26 exactPendingReadsReturnDistinctEqualCopiesWithoutConsuming | Two reads are equal and assertNotSame, then exact pending remains true. Combined equality/distinctness also excludes both being null. Tests fresh copy each read; internal object nonexposure additionally follows from source copy. |
| 27 wrongGenerationIsDeniedWithoutInvalidatingExactPendingState | generation+1 returns null, exact pending remains true, later exact read yields avoid37. |
| 28 valueEqualForeignTripIdentityIsDenied | EqualLookingTrip(7) instances compare equal but assertNotSame; foreign query null, exact original query succeeds. Directly discriminates equals from identity. |
| 29 unboundTripSnapshotDenialDoesNotAlterLaterBinding | Before bind null; bind still succeeds; later exact priority succeeds. |
| 30 supersededLaunchCannotReviveOldPendingOptions | A succeeds, begin B replaces it, old A tuple null, unbound B query null. |
| 31 failedAndLifecycleLostPendingLaunchesDenyOldSnapshot | Three fresh-state subcases: successful failPendingLaunch, lifecycle discontinuity, SDK reinitialization. Each succeeds before loss and denies old query afterward. |
| 32 boundGuidanceDoesNotExposePendingOptions | Matching RECOMMEND/0 configuration, exact trip/goal/empty vias yields successful onGuidanceStarted, then old pending query null. PENDING-only behavior is preserved. |
| 33 repeatedReadsDoNotMutatePendingOrObserverDiagnostics | Pending true before, three successful reads, pending true after, mutation diagnostic unchanged, exact failPendingLaunch still succeeds. observerMutationCalls itself is a constant-zero getter (O653–654); this assertion is not a complete state-equivalence theorem. No counter/live-authority mutation follows from the body audit, not from this getter alone. |
| 34 detachedSnapshotSurvivesSupersessionWithoutOldAuthority | Saved nonnull copy survives supersession with all three old fields intact; a new old-tuple query is null. Saved metadata persists; old-launch authority does not. |

Fresh pristine UNBOUND is denied by source, without a dedicated new pristine-UNBOUND test. Failed launch covers null/UNBOUND; lifecycle/reset cover LOST; test32 covers BOUND. This does not create a residual contract blocker. These are deterministic source/test assertions plus inherited whole-unit CI evidence, not newly executed D243 tests or concurrency/cross-core/device proofs.

## 5. Inherited exact-head CI independently verified

[Run36393601976/job108834722735](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36393601976/job/108834722735), attempt1:
- Run and job metadata pin head `d4f4cc079167b6e7e2c83e98493168a4e2f9456a`; job belongs to that run.
- Checkout log `git log -1 --format=%H` outputs the exact implementation SHA.
- Model log: tests479, pass479, fail0.
- `gradle -p app/android :app:testDebugUnitTest --stacktrace`: compileDebugKotlin, compileDebugUnitTestKotlin, testDebugUnitTest; BUILD SUCCESSFUL in2m4s.
- `gradle -p app/android :app:assembleDebug --stacktrace`: BUILD SUCCESSFUL in27s.
- Upload debug APK only: Failed to CreateArtifact — artifact storage quota hit.
- Job/workflow final conclusion FAILURE. Post setup-node cleanup is skipped; required model/unit/compile/build steps passed. No rerun.

Canonical result: **SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.** The log does not enumerate ActiveGuidanceSnapshotTest, so34 remains a source @Test count, not separately verified per-class XML count.

## 6. Remaining dependency order and exactly one NEXT

**NEXT EXACT TASK: ARMED/PREPARED ENDPOINT PRE-ENTRY RAW FRESHNESS BOUNDARY DESIGN / EVIDENCE AUDIT ONLY.**

Select the HI-owned exact raw-capsule freshness boundary first. This is selection and prerequisite ordering, not execution of that next design, a frozen new API, or permission to implement entry.

Actual source supporting this order:
- HI12 and66–67 retain private AtomicReference RawCapsule(A/O/W/trip/G/OriginalAPort). Current capsule has no proxy field.
- HI163,190–198: INSTALL rejects installed/armed; ARM rejects already armed; FIRST requires IN_PROGRESS and all non-INSTALL/ARM phases require consumed C. No supported phase represents parked installed+armed, UNCLAIMED, PREPARED.
- HI235–257 require producerCurrent for INSTALL/ARM. MainActivity1389–1392 closes scope/removes accepted producer;1431–1440 leaves old custody retired after onward transfer. Reusing ARM or resurrecting old scope cannot authorize the later attempt.
- HI260–272 detach permanently denies and clears capsule. This denial does not require a recovered physical proxy, but later physical cleanup needs authentic raw locals before loss.
- MainActivity1335–1346 makes the actual proxy/SlotPort on the install stack. WeakIngress421–425 retains binding/key/weak endpoint, not installed proxy. SDK SlotPort8–9 needs exact G+proxy, read31–40 returns an enum based on physical identity, clearOwn56–65 checks exact proxy again. A new proxy with the same ingress is foreign to installed fields.
- Slots.cleanup117–157 requires revoked exact binding/port and sweeps own slots. A future physical recovery from delegate properties therefore first needs trusted access to original capsule G and a reviewed lifetime/freshness boundary.

The next design should determine how a future exact attempt can authenticate/borrow the armed endpoint's original raw tuple internally, bracket raw seams and H→O checks after accepted scope closure, and retain enough invocation-local context for fail-closed denial without exporting raw objects or reviving old custody. It must explicitly record where later installed-proxy recovery/cleanup can attach and what remains unresolved when a callback already dropped the capsule. This does not require completing the proxy recovery primitive first to deny effects; it does require preserving physical cleanup debt honestly.

Exact installed-proxy recovery/custody remains a downstream open dependency, not a second selected NEXT. Canonical decode, entry expressions and cleanup integration are also not started. No C.enter implementation is authorized.

## 7. Preserved product state and evidence limits

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. Exact two-file delta leaves MainActivity/custody and other core files unchanged; no broad downstream re-certification is claimed.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C production UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. D243 C.enter/INIT/NEW/FIRST activation/FREE/root settlement0.

Verdict A does not prove canonical KNRoutePriority decode, H/O combined freshness, armed endpoint freshness, raw tuple access, installed-proxy recovery, slot cleanup ownership, C.enter, vendor INIT/NEW, FIRST integration/association, product activation, physical lifecycle cleanup or a clean production baseline. D241's direct-entry blockers remain separate from the accepted D242 primitive.

D243 changes only this audit and minimal prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, docs-only [skip ci]. Remote main is checked before publication and reverified after it. Exactly one NEXT selected, not started. STOP.
