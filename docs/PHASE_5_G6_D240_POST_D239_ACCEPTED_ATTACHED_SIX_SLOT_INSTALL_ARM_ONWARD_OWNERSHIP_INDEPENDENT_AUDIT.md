# D240 — Post-D239 accepted Attached install/arm onward ownership independent audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: independent source/test/existing-CI audit and documentation only.

## Verdict

**Verdict A — concrete residual D239 source blocker NO, bounded by D238.**
The exact accepted captured guidance is reused for one proxy and one invocation-local actual SDK SlotPort; install and arm are separate single call sites; immediate epoch/C diagnostics and exact fields gate the one-way cleanup ownership transfer. Success closes lexical producers and retires old custody locally. Before the marker, denial and bounded synchronous six-slot cleanup remain the accepted owner's duty.

This is not entry or product authorization. Unexpected pre-entry callback after handoff can detach/poison the endpoint while leaving six inert proxy references physically installed. D238 explicitly permits this denied-but-unreclaimed state. Physical/lifecycle cleanup responsibility remains OPEN; no indefinite parked-interval safety, automatic recovery, clean receipt or FREE is certified.

Two execution-evidence corrections are material: the setter callback fixture writes **before** the callback, and the post-arm veto test reconstructs private pre-marker state with reflection. Neither is evidence of a naturally executed post-detach late write or arm-return/marker race.

## Authority and scope

- Start and pre-publication expected main: `b567d3a5fe6f2a71e88d6487b5ecbe5f51f9aa51`.
- D238 design: `280f5961ea0f1fc585d6ab5e6814400126c7097f`.
- Final D239 implementation: `db708bf3ad05de54d30a89b1b537b6777ae6ad46`.
- D239 closeout: `b567d3a5fe6f2a71e88d6487b5ecbe5f51f9aa51`.
- The prior stale D211 expected-SHA request stopped without changes. D210/D211 work was not resumed.
- Read current handoff, D239 provenance, D238 design, D237 audit, both compares, targeted MainActivity, Slots, SDK SlotPort, Proxy, HostIngress, Epoch, Ownership and all 91 owner test bodies. Existing reviewed material at the same immutable pins was reused. Only immediate FirstStartAssociation/PreparedEvidence and existing vendor-call dependencies were additionally inspected to select the next audit.
- Recursive tree inspection found no AGENTS.md.

| Compare | Verified exact files |
| --- | --- |
| D238 → final D239 | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` +133/-24; `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt` +260/-10 |
| Implementation → closeout | ASRA_CURRENT_HANDOFF +9/0; ASRA_TEST_STATUS +7/0; PHASE_5_FUEL_DETOUR_CONTRACT +7/0; D239 provenance +35/0 |
| Exclusions | Core, Gradle, KNApplication and existing product launch/callback code unchanged. MainActivity changes are the dormant private integration. |

Source anchors below refer to final implementation/current closeout, whose source trees are equal. M means MainActivity; other filenames are in the adjacent `action` package. SOURCE-PROVEN means source chronology/control flow, not an independently observed device behavior. EXECUTED means inherited exact-head unit evidence, not a D240 rerun.

## Source decision and ownership audit

| Boundary | Independent result |
| --- | --- |
| Disposition shape | M471/515: private enum has only NO_ENTRY and ONWARD_ARMED_TRANSFERRED; default NO_ENTRY. All production occurrences searched. One forward assignment at M1211; no reset/revert/reuse or caller-supplied disposition. No new Activity-global armed flag. |
| Permission separation | Occurrences control cleanup eligibility, marker admission, failure bookkeeping and retirement only. No callback, first-start, C.enter or vendor permission derives from the marker. |
| Attached adoption | M1311–1324 closes composing in a field-only finally, then adopts exact endpoint and weakIngress.binding before the next external seam. Immediate D236 disposal is replaced by the install/arm continuation. |
| Capture reuse | M1276 is the sole accepted guidanceAccess.read. M1325 reuses captured.guidance as exact KNDriveGuidance. No added sharedGuidance call or second capture read. Positive fixture asserts read1. |
| Proxy/port | M1335–1340 creates one Proxy(endpoint.weakIngress), one actual SDK SlotPort(exact guidance, proxy), verifies binding/proxyKey/original identity. All six typed slots use that proxy. No slot-specific proxies. |
| Lifetime | slotPort/slotEndpoint are M1247–1248 invocation locals; installed/receipt are local. No owner/Activity/endpoint durable SlotPort or new proxy/receipt field. Epoch's existing internal receipt is permitted. |
| Install | M1342 single call; only Installed(receipt) continues. Refused never retries or publishes marker. |
| Arm | M1344 single call with same endpoint/port/exact receipt. False never retries/publishes. True immediately invokes the fence; arm alone is insufficient. |
| No new raw seam | M1344–1346 → M1188–1214 introduces no SDK/slot/parent/guidance read, H/O/L/V call, callback or device operation. Exact epoch/C inspect calls are diagnostic vetoes outside owner lock. No repeated armFresh: it rejects an already-armed epoch. |
| Epoch veto | installComplete, armed, !revoked, !cleanupFailed, lossMask==0, start UNCLAIMED, presentation NOT_STARTED are all required. |
| C veto | PREPARED, !reuseConsumed, !preparationDisarmed, !cleanupFailed, !hostLost, !lineageInvalid are all required. |
| Locked local fence | !retired; finalVisiting; NO_ENTRY; rawConsumed; capsule null; exact composeEndpoint/binding; no disposal attempt/confirmation; no cleanupUnresolved; no H debt/attempt/result; exact A custody/pair/scope/endpoint; scope active/noncomposing and exact pair; exact pair key/root/claim/mode/weak W/trip; publicationUsed; exact endpoint binding; detached false. All are present. |
| Lock classification | Field-backed immutable references, weak-reference reads and detached AtomicBoolean.get are local identity/flag reads, not SDK/raw seams. No Slots, endpoint.detach, guidance/parent getter, H/O/L/V or P/C external operation inside this marker lock. Other new install/arm/cleanup operations occur outside owner lock. |
| Linearization/alias release | Same locked success decision sets ONWARD_ARMED_TRANSFERRED and composeEndpoint=null. The null releases old-owner strong alias, not endpoint disposal; endpointDispositionConfirmed remains false. A endpoint publication owns the live endpoint. |
| Scope | Compose alone sets composing=true. SDK slot access occurs active=true/composing=false. M1389–1395 always closes composing/active and clears exact producer slot. Success preserves pair and endpoint. |
| Pair need | OriginalAPort's matchesLocal/checkpoint gates require the exact pair and weak W/trip. Pair preservation is functional future discoverability, not permission or an active lease. |
| Endpoint/retention | A.endpointPublicationSlot → HI → RawCapsule. Guidance six fields → same Proxy → WeakIngress → weak target. Proxy does not add a direct strong HI/raw Activity field. No general leak-freedom claim. |
| Armed != entered | C remains sealed PREPARED/unconsumed. Epoch.claimFirstStart checks matchesConsumedAttempt before mutating Start; it returns null in the positive test. Delivery also requires consumed identity. START/FIRST authority is absent. |
| Local retirement | M1399–1441 captures onward once under lock; closes retired/gate/capsule/worker/factory/route/final references and exact custody slot, clears any detached local raw and compose alias. Gate.fail is a local flag operation. P is already TRANSFERRED. |
| Onward forbidden effects | No disposeOwnEndpoint, P.retire, C.disarm, host debt creation/drain, H.fail, O.failPendingLaunch, pair/endpoint clear, Slots.cleanup or epoch.revoke in onward branch. |
| Guards | M1146 and M1157 block old endpoint rediscovery/disposal once onward. M688 returns ONWARD_NOT_OWNER before H/O work. This is a not-owner result, never cleanup success. |
| H/O and debt | Marker rejects any prior H cleanup debt/attempt/result; onward retire creates none. H claim retention is asserted. O pending-trip retention is SOURCE-PROVEN from no O mutation; positive test does not separately assert isCurrentPendingLaunch. |
| Duplicate/successor | Positive repeated retire/dispose/drain preserves pair/endpoint/six proxy fields/H/C. Later replacement pair + mock endpoint survive. Successor evidence is field modeling using a new pair identity with the same original tuple, not a live successor launch or successor proxy installation. |
| NO_ENTRY fallback | Before marker, disposition remains NO_ENTRY; old endpoint/C/P/H/O denial and exact local cleanup duties remain. False/throw detach retains exact denied endpoint/binding obligation and unresolved state. |
| Outer sweep | M1365–1387 uses exact local endpoint/port: dispose endpoint, finally disarm exact attempt, then Slots.cleanup(binding,port). No direct six-property clears in M. Endpoint/C denial precedes normal sweep. |
| Cleanup limits | Slots may already detach/sweep internally. Outer sweep can repeat reads/own-clear attempts; this is not install/arm retry and has no loop/background retry. Foreign identities remain untouched. allClean=false marks unresolved; true issues no cleanupSucceeded, noEntryCleanupReceipt, FREE or settlement. |
| Fatal qualification | Nested finally closes scope and attempts cleanup after fatal detach, but does not promise VM recovery; a fatal error during disarm can prevent later sweep. No broader fatal guarantee is inferred. |
| Async limits | No new Handler/thread/executor/coroutine/timer/queue/post in accepted install/arm delta. Same synchronous stack. Independent async loss is not globally serialized by the marker; D238 explicitly accepted immediate evidence reuse, not a global lease. Future entry must revalidate. |

## Tests: exact migration and execution qualifications

Direct body comparison: **85 → 91 = 83 exact preserved + 2 contract/name replacements + 6 net-new bodies**. Common-name bodies:83, all83 byte-for-byte equal; same-name modifications:0. All91 final bodies were reviewed, including retained R1–R5/no-entry coverage. This is a source @Test count, not an invented Android XML suite total.

| Removed old contract | Replacement |
| --- | --- |
| acceptedSourceClaimsBeforeOneReadTransfersAndDisposesAttached | acceptedSourceClaimsBeforeOneReadInstallsArmsAndTransfersAttached |
| returnedExactBindingObligationPersistsThroughRetirement | returnedExactBindingAfterInstallRefusalPersistsAsDeniedObligation |

| Final body / fixture | Executed assertions and limits |
| --- | --- |
| acceptedSourceClaimsBeforeOneReadInstallsArmsAndTransfersAttached | accepted1/read1; original pair tuple; capture RUNNING; P TRANSFERRED; raw consumed/null and old raw fields cleared; endpoint capsule live; no disposal; onward marker/alias released/no debt; access windows active/noncomposing; six nonnull identical proxy values; exact binding/proxyKey; installed+armed, !revoked/!cleanupFailed, UNCLAIMED/null claimFirstStart; scope closed; pair/endpoint survive; custody clear; C PREPARED/undisarmed/unconsumed/clean; H present; duplicate and modeled successor preservation; owner durable field count0. |
| Positive qualifications | Six equality assertions use fixture backing values(), not six fresh SDK getters after handler. Real SDK SlotPort did operate those typed accessor stubs. ownWrites counts nonnull STATE writes only, not six setters or arm invocations. Exactly-once combines source single-call/no-loop with state/mask contracts and assertions, not dedicated install/arm counters. Sealing, O pending, full producer-reference clearing and nonmutating first-start denial have additional SOURCE-PROVEN support. |
| installPreflightForeignPreservesItAndUsesNoEntryRetirement | Foreign STATE preserved; ownWrites0; NO_ENTRY; pair/endpoint absent; C disarmed; H absent; read1. Actual port preflight refusal; no foreign clear. |
| actualSetterWritesThenThrowsAndOuterSweepClearsOwnSixSlots | STATE setter assigns backing proxy before onStateWrite throws. ownWrites1, six backing values null, NO_ENTRY, endpoint absent, C disarmed/H absent/read1. Actual adapter post-write throw evidence, distinct from a fake pre-write throw. Internal versus outer sweep is not isolated by counters, so final cleanup cannot be attributed exclusively to outer sweep. |
| armRereadForeignDeniesMarkerAndPreservesForeignSlot | stateRead injects foreign when installComplete becomes true, during arm reread. ownWrites1; foreign retained; NO_ENTRY; epoch revoked; endpoint absent/C disarmed/H absent. Source has no second arm. |
| exactPreEntryCallbackDuringSetterPoisonsAndSweepsLateWrite | Typed STATE setter synchronously invokes proxy.guidanceGuideStarted(exact guidance), but assignment occurs BEFORE onStateWrite callback. Executed: ownWrites1, all values null, NO_ENTRY, C cleanupFailed/unconsumed, endpoint/H absent. SOURCE-PROVEN: PREPARED ingress denies effects, detaches/disarms/poisons, bounded outer sweep exists. **A write AFTER detach is not executed here despite the name.** Such late-write schedule remains OPEN EXECUTED EVIDENCE. |
| armedPreEntryCallbackAfterHandoffDeniesEffectsWithoutOldOwnerCleanup | Actual proxy callback after successful handoff: detached true, Start UNCLAIMED, C cleanupFailed/unconsumed, old drain ONWARD_NOT_OWNER, pair absent, all six old proxy values remain, H claim present. Endpoint's dropExact removes publication; O pending preservation is source-backed. Old owner is not reactivated. |
| modeledArmedPreMarkerEndpointReplacementVetoesAndSweepsLocally | Starts with actual success/armed epoch; reflection resets retired=false/finalVisiting=true/disposition=NO_ENTRY and reconstructs scope/custody/compose alias. Replaces A endpoint; private marker returns false and preserves successor. Restores original endpoint, manually detaches/disarms, constructs a local SDK port and runs cleanup, then retires. Marker veto and local cleanup EXECUTED modeled. No legal production reset exists. Natural post-arm race and acceptedFinalBody's outer finally for this reconstructed veto are NOT directly executed. |
| returnedExactBindingAfterInstallRefusalPersistsAsDeniedObligation | Plain nonstateful guidance mock fails actual slot readback; Slots detaches first. Later owner detach false is not a receipt: attempted=true, confirmed=false, unresolved=true, exact composeBinding retained; C PREPARED/disarmed; endpoint absent. This is denied-binding evidence; positive exact binding/proxy/epoch evidence independently remains in the success replacement. |
| TypedGuidance | Six instance-local typed backing fields: guideStateDelegate/locationGuideDelegate/routeGuideDelegate/safetyGuideDelegate/voiceGuideDelegate/citsGuideDelegate. Getters read backing; setters update including null. STATE additionally has access/read/write hooks and count. No global/shared backing state. GuidanceFake provides capture. No direct RealAcceptedGuidanceAccess/sharedGuidance unit invocation or Shadow/static mock introduced. |

### Detached proxy debt decision

D238 explicitly states that post-handoff HI.detach does not sweep SDK slots and that old local SlotPort is gone. WeakIngress detached flag rejects subsequent ingress; C disarm/cleanupFailed denies entry; epoch revocation and matchesConsumedAttempt rules deny effects. Therefore the observed stale six properties are **inert denied physical cleanup debt / later lifecycle gate**, not a new D239 correctness blocker. This does not decide a future reclamation owner or certify product use. Any later entry design must handle loss without reviving old custody ownership, reminting authority or treating pending H as successful cleanup.

## R1–R5 and forbidden-delta checks

| Requirement | Result |
| --- | --- |
| R1 | CLOSED bounded preserved: canAcceptFinal and finalExactNoWidget bodies exactly equal to D238 input. |
| R2 | CLOSED bounded preserved: runWorker, submitWorkerFromStart and submitFactoryFromWorker exactly equal; execute-only worker semantics unchanged. runFinal body also exactly equal. |
| R3 | CLOSED bounded preserved: drain body equals old body after inserting only the leading ONWARD_NOT_OWNER guard; inherited-O exact debt semantics preserved. NO_ENTRY retire retains old denial/drain order. |
| R4 | CLOSED bounded preserved: beginDormantCustodyAttachment, attachmentFresh, finishDormantCustodyAttachment exactly equal. |
| R5 | CLOSED bounded preserved: adoptReturnedPrepared and offerReturnedHostClaim exactly equal. |
| New forbidden effects | C.enter0, START_OBSERVED observation0, vendor INIT/NEW0, cleanupSucceeded0, no-entry clean receipt issuance0, FREE/root settlement0 in D239 delta. Existing product call sites were not edited or activated. |

## Independent existing CI verification

[Run36387296412 / job108815264480](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36387296412/job/108815264480), attempt1, workflow Android Foundation, push final implementation. Run/job metadata and decoded job log independently fetched; no rerun.

| Evidence | Verified |
| --- | --- |
| Exact checkout | fetch and checkout log SHA db708bf3ad05de54d30a89b1b537b6777ae6ad46 |
| Model | # tests479, # pass479, # fail0 |
| Android | :app:compileDebugKotlin, :app:compileDebugUnitTestKotlin, :app:testDebugUnitTest; BUILD SUCCESSFUL in 1m59s; unit job step success |
| Debug | :app:assembleDebug; BUILD SUCCESSFUL in31s; build step success |
| Upload | Failed to CreateArtifact: Artifact storage quota has been hit; upload step failure |
| Overall | completed / failure; do not label workflow green |
| Count limit | 91 is audited source count. No fabricated per-class XML count or final total Android-suite count. |
| Excluded | 348962d5f114441c822907289a2482238c887664 and 3671fd78ca07d7e6e8afee22317685b7685685a0 are intermediate non-PASS evidence. |

## Immediate source dependencies and one next task

Inspected actual dependencies before selection:

- A retains private exact pair/endpoint, but lexical producer scope closes. Existing installFresh/armFresh require producer scope, and armFresh rejects an already-armed epoch. They cannot simply be called as a future entry freshness API.
- Binding already carries exact C ownership/Attempt/Identity/Epoch. AssembledEvidence also carries original early/claim/mode/rawCaptureKey; HI owns its private raw capsule. Marker identities alone do not authenticate current raw A/O/W/trip/guidance.
- C.enter is a locked one-shot PREPARED→CONSUMED decision checking exact sealed attempt/identity and disarm state. It performs no raw H/O/L/V/parent freshness or vendor operation; caller must establish that independently. Return/throw observations require consumed exact identity.
- Existing product MainActivity chooses guideNewDestinations versus initWithGuidance using safeDrivingAfterCancel and handles return/throw in an older launch path. That unchanged product path is not a dormant onward entry owner or authorization.
- FirstStartAssociation.associate claims first start only after consumed C, checks current exact context, freezes observation, binds H/O, records association, observes START_OBSERVED then commits epoch start history. Callback reentry during a vendor expression must respect this chronology.
- Production C is UNKNOWN_BASELINE; isolated clean test realms do not solve startup clean proof, all-writer mediation, physical lifecycle cleanup or voice/UI migration. Those remain prerequisites to activation. No concrete smaller prerequisite prevents a **design/evidence audit of the pre-entry boundary**; this finding does not authorize implementing that boundary.

**Exactly one NEXT EXACT TASK: ARMED ONWARD ENDPOINT / EXACT C.ENTER + VENDOR ENTRY / FIRST-START PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY.**

The next audit must determine exact endpoint/pair discovery; current A/O/W/trip/H/L/V evidence and last raw seam; exact C Attempt/Identity and once/no-reuse linearization; INIT/NEW expression ownership; normal-return/ambiguous-throw observations; cleanup owner before/after entry; callback reentry and first-start ordering; clean-baseline, physical/lifecycle and all-writer prerequisites. It must select a smaller prerequisite if required. No implementation is bundled. Selected, not started.

## Product state and documentation closeout

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. D239 dormant path product invocation/install/arm/entry0. Existing legacy product navigation source is unchanged, not claimed absent.

No real Kakao native slot persistence, real-device callback order, physical reclamation, global six-slot atomicity, arm→marker global lease, C.enter, INIT/NEW, FIRST success, active delivery, FREE/root settlement or general GC/leak freedom is established.

D240 changes only this audit plus minimal authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Source0/test0/Gradle0/test-run0/build-run0/CI-rerun0. Documentation commit uses [skip ci]; remote main is checked before publication and after update. The final response supplies the resulting commit SHA (not embedded self-referentially in this commit). STOP.

## Complete final owner-test inventory

All bodies read. P = exact preserved; R = replacement contract; N = net-new body.

| # | Test | Class |
| --- | --- | --- |
| 1 | actualWorkerRouteFinalChainAcceptsOnceAndRetiresWithoutEntry | P |
| 2 | errorChildCanReachHandlerButNotAcceptedBody | P |
| 3 | emptyAndContradictoryRoutesNeverReachFinalProducer | P |
| 4 | firstFactoryReplyWinsAndReplacementCannotRebind | P |
| 5 | enqueueThrowAfterInlineArrivalHasNoAcceptance | P |
| 6 | factoryAndRouteAmbiguousSubmissionRetireBoundedRawCustody | P |
| 7 | newTokenForSameViewCannotReviveOldOwner | P |
| 8 | foreignFinalCommandCannotPublishForAnotherOwner | P |
| 9 | lateArrivalCannotReuseAcceptedFinalAndStaleRetireCannotClearSuccessor | P |
| 10 | wrongLaneArrivalDeniesWithoutWaiting | P |
| 11 | stageDispatchThenThrowLeavesNoChildSubmissionOrFalseSettlement | P |
| 12 | workerStartThrowAndContradictoryFactoryCannotProduceRoute | P |
| 13 | staleRouteAndDuplicateRouteResponseCannotRewriteOutcome | P |
| 14 | forgedPreparedKeyAndTripAreDeniedAtFinalVisit | P |
| 15 | attachmentAndLineageLossBeforeFinalCannotBeReconstructed | P |
| 16 | oldRetirementAndOldTokenCannotClearNewOwnerOrAttachment | P |
| 17 | callbackClassificationThrowRetiresAndKeepsUncertainAccounting | P |
| 18 | forbiddenDurableRawFieldsAndProductCallerRemainAbsent | P |
| 19 | inheritedOriginalMonitorPublishesLocalDenialAndLeavesExactDebtPending | P |
| 20 | explicitOutsideMonitorDrainCleansExactClaimOnce | P |
| 21 | nestedOriginalMonitorCannotDrainUntilOuterExit | P |
| 22 | oldDebtRefusesAfterNewClaimAndPreservesSuccessorSlotAndToken | P |
| 23 | noDrainCannotTurnPendingDebtIntoCleanupOrFree | P |
| 24 | missingFixedWeakOriginalsNeverSelectReplacement | P |
| 25 | acquiringDebtWaitsForExactReturnedResultAndRejectsForeignOverwrite | P |
| 26 | debtStructureHasOnlyExactSdkFreeIdentityAndZeroArgumentDrain | P |
| 27 | inheritedOriginalMonitorBeforeBeginDeniesWithoutClaimOrWorkerEscape | P |
| 28 | inheritedOriginalMonitorAtFactoryPreBindDeniesWithoutBindOrFactorySuccess | P |
| 29 | inheritedOriginalMonitorAtFinalEffectDeniesWithoutAcceptedBody | P |
| 30 | factoryGuardDebtRefusesAfterSuccessorClaimAndPendingTrip | P |
| 31 | firstParentThrowAbortsExactAttemptAndAllowsNextAttachment | P |
| 32 | secondParentThrowRetiresReturnedExactToken | P |
| 33 | weakViewAndObservationLossAbortOnlyTheirPendingAttempt | P |
| 34 | consumedAttemptRefusalClearsOnlyStalePendingRecord | P |
| 35 | hostLossBeforeAndDuringFirstParentDeniesAttachment | P |
| 36 | hostLossAtSecondParentRetiresReturnedToken | P |
| 37 | inheritedOriginalMonitorDeniesAttachmentAndAbortsAttempt | P |
| 38 | staleFirstParentCleanupPreservesNewPendingAttempt | P |
| 39 | staleSecondParentCleanupPreservesNewTokenAndRecord | P |
| 40 | exactAttemptConsumedDuringHostSnapshotReachesCommitRefusal | P |
| 41 | returnedPreparedRejectedByRetiredOwnerRetiresOnlyItsExactAttempt | P |
| 42 | successfulPreparedAdoptionTransfersCleanupToOwnerRetirement | P |
| 43 | returnedClaimAfterRetirementPublishesExactDebtAndDrainsOutsideOwnerMonitor | P |
| 44 | returnedClaimDebtCannotEraseActualSuccessorHostAndPendingTrip | P |
| 45 | liveReturnedClaimAdoptionThenRetirementKeepsOneExactDebt | P |
| 46 | workerTransportHasOnlyExactExecuteOnlyCommand | P |
| 47 | delayedExecuteOnlyWorkerRunsExactFactoryChainAfterStartReturns | P |
| 48 | duplicateExecuteOnlyWorkerCannotSubmitFactoryTwice | P |
| 49 | retirementRevokesRetainedWorkerCommandAndRawCapsule | P |
| 50 | retainedCommandAfterStartThrowCannotResurrectWorkerOrRawState | P |
| 51 | twoRetainedWorkerCommandsExecuteOnlyTheirOwnSContinuations | P |
| 52 | delayedWorkerUsesCurrentOwnerDriverAndRejectsLostRawDriver | P |
| 53 | finalBaselineReadsParentOnlyTwiceAndAcceptsOnce | P |
| 54 | pendingTripLossInsideLastParentDeniesFinalWithoutThirdRead | P |
| 55 | hostLossInsideLastParentDeniesFinalWithoutThirdRead | P |
| 56 | currentViewReplacementInsideLastParentCannotAdoptNewView | P |
| 57 | originalSlotOrRecordLossInsideLastParentDeniesFinal | P |
| 58 | lineageOrViewTokenLossInsideLastParentDeniesFinal | P |
| 59 | fixedPreparationKeyLossInsideLastParentDeniesFinal | P |
| 60 | productionFactoryFixesRealAccessWithoutCallingGetter | P |
| 61 | outerFactoryKeepsExactFiveArgumentsAndHasNoSourceSelectionOverload | P |
| 62 | coreCreateRequiresAccessAndStoresExactPrivateFake | P |
| 63 | exactConcreteGuidanceResultReturnsOnceByDeliberateFakeRead | P |
| 64 | nullTransportResultReturnsOnce | P |
| 65 | ordinaryTransportThrowPropagatesExactCause | P |
| 66 | createReadZeroAcceptedCaptureOnceAndRetireNoAdditionalRead | P |
| 67 | fakeMutationIsSynchronousAndResultIdentitySurvives | P |
| 68 | accessDeclaresOnlyExactZeroArgumentConcreteRead | P |
| 69 | realAccessAndOwnerHaveNoGuidanceResultOrMutableProviderField | P |
| 70 | acceptedFinalIsDiagnosticAndNullCaptureClosesLexicalAttempt | P |
| 71 | acceptedSourceClaimsBeforeOneReadInstallsArmsAndTransfersAttached | R |
| 72 | armedPreEntryCallbackAfterHandoffDeniesEffectsWithoutOldOwnerCleanup | N |
| 73 | modeledArmedPreMarkerEndpointReplacementVetoesAndSweepsLocally | N |
| 74 | installPreflightForeignPreservesItAndUsesNoEntryRetirement | N |
| 75 | actualSetterWritesThenThrowsAndOuterSweepClearsOwnSixSlots | N |
| 76 | armRereadForeignDeniesMarkerAndPreservesForeignSlot | N |
| 77 | exactPreEntryCallbackDuringSetterPoisonsAndSweepsLateWrite | N |
| 78 | occupiedPairScopeOrEndpointDeniesOwnIssueWithoutClearingForeign | P |
| 79 | preclaimedPreparedRefusesWithoutGetterOrSecondElection | P |
| 80 | guidanceThrowClosesPairAndScopeWithNoRawTransfer | P |
| 81 | synchronousGuidanceMutationIsRejectedAfterExactlyOneRead | P |
| 82 | consumedRawNeverRestoresAfterPrePublicationHostLoss | P |
| 83 | postPublicationHostLossRetainsOneWayPairLatchAndDisposesEndpoint | P |
| 84 | failedEndpointDetachKeepsExactUnresolvedIdentityWithoutRetry | P |
| 85 | throwingEndpointDetachStillClosesLocalLexicalState | P |
| 86 | unattemptedEndpointDisposesBeforeHostDebtDrain | P |
| 87 | consumedCapsuleNullRetirementStillClosesHostAndOwnSlot | P |
| 88 | returnedExactBindingAfterInstallRefusalPersistsAsDeniedObligation | R |
| 89 | staleOldCleanupPreservesForeignPairScopeAndEndpoint | P |
| 90 | laterDiagnosticVisitCannotReissuePairOrReadGuidance | P |
| 91 | modeledReserveUnknownNeverFabricatesBindingOrFreesRealm | P |
