# D317 — independent post-D316-C1 Group1 implementation, resource migration, integration, CI and reachability audit

Date: 2026-10-03 (Asia/Seoul). Model/reasoning: GPT-6.1 Sol / High.
Repository: rainbowphone89-cmd/asra-driving-ai. Existing GitHub repository evidence only; no external research.

**Verdict: A — PASS bounded. Concrete production defect NO within the frozen trusted domain; mixed-authority reachable path NO; regression weakening NO; authorized regression expectation migration valid YES. D316-C1 CLOSED bounded after D317. Production activation NO; real-call authorization NO.**

This conclusion was independently derived from fresh exact commit metadata, actual first/final source and test contents, every corrective patch, all 24 new test bodies, every failed workflow/job log, final workflow/job logs, artifact metadata, and fresh final-main reachability. D316-C1 provenance is a historical claim checked against those inputs, not proof by itself.

## 1. Gate, read order and evidence identity

Starting current remote main was freshly verified exactly `89b8c49876e529de8651dfcddac099251343f57d` before changes. D316-C1 starting main is `c2b8deedad264b4a2a0f3e67f64a9a28cfe321e8`. Exact nine-row chain below passed sole-parent, tree and exact-message checks. Whole compare is ahead8/behind0/commits8. Fresh recursive start/first/current trees were untruncated. No applicable AGENTS.md was found in those trees.

Required read order was followed: MASTER, PHASE model execution plan, newest CURRENT_HANDOFF authority, D316-C1 provenance, D316-R1, blocked D316, D315, D314/D313, D312/D311, D310, D309, D307/D304, D303/D299/D298; then actual final MainActivity, complete migrated D311 test file, all new integration bodies. These frozen prerequisites were read as dependencies; closed audits were not restarted. Large handoff historical body was preserved, with current authoritative prefix read. Relevant bounded sections of prerequisite documents were used rather than inventing new lifecycle/vendor evidence.

Evidence anchors at audited current main:
- M = [app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt](https://github.com/rainbowphone89-cmd/asra-driving-ai/blob/89b8c49876e529de8651dfcddac099251343f57d/app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt).
- R = [app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/DormantNativeGenuineLifecycleEffectAdapterTest.kt](https://github.com/rainbowphone89-cmd/asra-driving-ai/blob/89b8c49876e529de8651dfcddac099251343f57d/app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/DormantNativeGenuineLifecycleEffectAdapterTest.kt).
- T = [app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt](https://github.com/rainbowphone89-cmd/asra-driving-ai/blob/89b8c49876e529de8651dfcddac099251343f57d/app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt).
- Main first/final blob: `4f66c05d7af67a0625c298d34b4fc786ab8db82f`; starting blob `db45ddb6e8024138549fa0e628ebd7788a969776`.
- Final migrated D311 blob `7ee42b45d0ecdc7563191aa28bbe4a2a463b9070`; starting `4a72c1d3d04a29ec0f55a0d319095f1a774cd7b4`.
- Final new integration blob `a776f8ec6d4e54caea2a02a32260af6da3ae2ec0`; first `edce9bbda7d0715f819ff5d9d052e3f27b0c8b98`.
- All53 final main files (50 Kotlin/3 XML) freshly retrieved and bound to current tree blobs; all starting unrelated blobs retained unchanged. Local cached source bytes also matched the fresh GitHub blob identities.

## 2. Exact commit chain and every diff role

| Row / SHA | Sole parent | Tree | Exact message | Actual diff role |
|---|---|---|---|---|
| 0: `c2b8deedad264b4a2a0f3e67f64a9a28cfe321e8` | `91a369efe71fc402cded5ff14e93a9269dc1e0ac` | `b29a6e9d43a8843f907f6d6a14d6a6ea6209c0eb` | docs: reconcile D316 resource teardown and authorize surgical regression migration [skip ci] | Authoritative D316-R1 reconciliation; docs4 +292/-0; no production/test delta. |
| 1: `2bfaf800b8c656cf680ee7eadd7ad59bb5391da9` | `c2b8deedad264b4a2a0f3e67f64a9a28cfe321e8` | `95ee7b317a6baed4a72c38b39c20095125d0717e` | feat: atomically cut over original-A Group1 with independent owner teardown | Complete atomic Group1 production cutover; Main +203/-161, new integration +482/-0, sole migrated D311 body +16/-4. |
| 2: `65cfe44ed2d5736d3fe5b8686020d056f3ba4e6c` | `2bfaf800b8c656cf680ee7eadd7ad59bb5391da9` | `c7cadf8d6632ed37b7877cb17f43e22acdcf9fd1` | test: isolate Group1 Android setup and pin migrated focus fixture to SDK28 | Correction 1: integration +19/-8; sole migrated D311 method SDK28 annotation +1/-0; production0. |
| 3: `42f493d364d6fecb6c7a6d7cddc763a519146cf3` | `65cfe44ed2d5736d3fe5b8686020d056f3ba4e6c` | `d9907c34391efcdba7c5a6babcaf144e90f650dc` | test: invoke protected Group1 callbacks reflectively and model spent process schedules | Correction 2: integration +19/-10; actual protected callbacks reflectively dispatched; lawful spent-process schedules; production0. |
| 4: `398bc469d27234dedc6a29d5cb01c1b9b785f0c6` | `42f493d364d6fecb6c7a6d7cddc763a519146cf3` | `c9d03c5e6fb793be0497e2c27fbdd3a944513258` | test: preserve real Activity identity while controlling only the Android window mount | Correction 3: integration +18/-14; preserve real Activity identity with external window fixture; production0. |
| 5: `332a0f9b64a463c407256b0f4f76297d2a3c173e` | `398bc469d27234dedc6a29d5cb01c1b9b785f0c6` | `ea40b1e20ccc6f1a2e9059ac44a9f1df8f17bbcf` | test: retain ShadowActivity semantics in the external window fixture | Correction 4: integration +4/-3; ShadowActivity superclass and external signatures; production0. |
| 6: `23d7e9bfdef99c2077cbb4e7faf037ef40d79ce1` | `332a0f9b64a463c407256b0f4f76297d2a3c173e` | `1ccab6245a63338ed180dff36efd2816ec42341d` | test: preserve startup failure and dispatch exact source teardown after partial setup | Correction 5: integration +20/-4; preserve primary startup failure and actual source teardown after partial setup; production0. |
| 7: `dbc3db3267f82b4ce360ddb238784c2df08df54c` | `23d7e9bfdef99c2077cbb4e7faf037ef40d79ce1` | `5f686282633809071c4952f65b480b7c57f5381a` | test: isolate missing AppCompat drawables at the external UI delegate | Correction 6: integration +6/-3; instance-local external AppCompat delegate; production0. |
| 8: `89b8c49876e529de8651dfcddac099251343f57d` | `dbc3db3267f82b4ce360ddb238784c2df08df54c` | `8fc28ae43e8e0bec482cd2b0b6e2d4dafb64d3bd` | docs: close D316-C1 atomic Group1 cutover with verified regression and CI provenance [skip ci] | Prior implementation closeout; docs4 +258/-0 [skip ci]; source/test/config/policy/workflow0. |

Whole D316-C1 compare has exactly7 files: Main +203/-161; old D311 +17/-4; new integration +526/-0; existing handoff/test-status/Fuel docs each +24/-0; new D316-C1 provenance +186/-0. No other file.

First cutover compare has exactly3 files: Main +203/-161; integration +482/-0; old D311 +16/-4. First actual Main bytes equal final Main bytes, so all later production edits are0. First already contains post-super X/bundle/adjacent conditional lease, empty canvas, five canonical D311/D304 routes, three D313 triggers and complete raw init/attach/placeholder/lifecycle/true-write retirement. No intentionally partial production migration or mixed-authority completion patch occurred.

Six corrections compare first→tested head: integration +53/-9 and same migrated D311 method SDK28 annotation +1/-0 only. Closeout tested head→starting current main is docs4 +258/-0 [skip ci], source/test/config/policy/workflow0.

## 3. Production/resource/migration reasoning

M2904–2908 stop helper captures initialized exact controller, stops once and never creates, requests, updates UI or retries. M2911–2943 resource helper captures exact S/T/F and initialized M before any external effect. Eligible attempt order is speech.cancel, speech.destroy, TTS.stop, captured focus abandon, TTS.shutdown. Ordinary failures do not skip independent later attempts. Conditional identity clears preserve successors; later manager/resource targets never change.

First ordinary failure remains exact primary; later distinct objects append in attempt order after existing suppressed history. Self and duplicate object suppression are excluded. VMError/ThreadDeath immediately escape. The aggregation contract is bounded to supported ordinary failures and safely injected fatal tests: suppression-disabled throwables or fatal allocation during aggregation do not create a universal observable suppressed-history promise. Helpers provide attempt/ownership accounting, never physical disposal or OS release receipts.

Only D311 locationStop/destroyCleanup bindings changed. Independent pre/final block comparisons preserve D304 physical/event/latch code, D313/D307 code, D311 framework/bridge/SDK/map/latches and microphone branch. Historical comments saying dormant/no product callers are stale after this authorized cutover; fresh route inventories below govern present reachability. No comment cleanup was performed.

Exactly one existing protected D311 body/name migrated:
`cleanupThrowSurfacesWithoutFabricatingCompletion` →
`cleanupThrowContinuesIndependentTeardownWithoutFabricatingCompletion`.
The explicit D316-R1 reconciliation authorizes prospective replacement of short-circuit expectations with independent teardown. Final body retains exact cancel failure and verifies cancel1/destroy1/TTS stop1/exact old focus abandon1/TTS shutdown1, exact order, no extra interactions, absent-successor fields cleared, suppressed0 for sole failure. Method-local SDK28 is the only later change to that file. Inverting this method/name/annotation replacement restores the entire original D311 file exactly: all other bodies changed0.

Migration classification is valid expectation migration, weakening NO. Continuation, exact target ownership, successor preservation, multiple failures and suppressed ordering add protection; exact failure visibility and unrelated regressions are retained.

## 4. Literal live route authority and release

Post-super M2996→X M2998→bundle M2999→local conditional issue M3002→general setup M3012 has no external call in successful publication/issuance gap. Ordinary publication/issue failure logs fail closed; fatal escapes. No alternative X/bundle/owner or raw-init fallback, retry/reset or holder-NONE authority inference. onCreate vendor/init0 even pre-granted. Shell mounts empty canvas with status sibling, no child or placeholder.

| Actual route | Fixed capture and canonical composition | Tail / refusal boundary |
|---|---|---|
| START M3026 | bundle/wrapper; existing scope helper M3033; D311 port M3035; D304 M3042 | no raw SDK/Boolean/bridge |
| RESUME M3044 | fixed capture; scope M3053; D311 M3055; D304 M3062 | only full normal returned ACTIVATED M3063 schedules fresh D313 M3064 |
| PAUSE M3068 | scope M3075; D311 M3077; D304 M3084 | raw map/resign/bridge0 |
| STOP M3087 | scope M3094; D311 M3096; D304 M3103 | normal return→missing-label complement M3104→log M3105 |
| DESTROY M3108 | bundle/wrapper captured M3109–3110; scope M3115; D311 M3117; D304 M3124 | full normal return→complement M3125→exact captured-wrapper release M3127; no finally release |

Native port construction ordinary failure invokes exclusive pre-D304 framework/resource fallback and returns; fatal propagates. Null-bundle fallback M2955 protects own framework attempt in finally after STOP/DESTROY resources; START/RESUME/PAUSE dispatch framework only. It has no bridge/O/H/SDK/init/map/D307 authority. Resource reporting ordinary failure is diagnostic only; fatal rethrows. An unexpected diagnostic failure cannot bypass fallback finally.

D304 labels are entered before effects; entered means attempted, never successful. After full D304 normal return M2968 checks missing labels only: entered-failed cleanup/stop is not retried; NOT_ACCEPTED with missing resource label gets one resource complement and no second framework. Trusted fixed private port and D304 protected framework/end composition support one framework attempt per route, including refusal. This is not a guarantee that arbitrary Android super/fatal execution physically returns.

ACTIVATED schedules a fresh D313 call, not initialization/readiness authority. D313 independently checks exact original/main/no-O/H CURRENT/fine permission/key/R/provenance/P and consumes exact admission; callbacks are process-only, no Activity O/UI/Boolean/attachment. Coarse diagnostics are not entry/readiness receipts.

Locate M3921–3935 and granted location M3950–3961 independently capture bundle and call D313, then guarded independent location. Grant text is location-oriented; permission is not authority. Microphone code is byte-preserved. Boolean recenter remains false-gated.

M6489 release independently checks exact captured wrapper/original/process owner, no active turn and unreleased H INVALIDATED, rechecks custody before revocation/slot clear/exact owner release. An entered resource failure neither authorizes nor prohibits it. Fatal/nonreturn avoids outer release; no finally release or successor-wrapper target selection. SPENT remains absorbing.

## 5. Fresh final-main reachability and Boolean inventory

| Family | Fresh lexical/product count and actual placement |
|---|---|
| raw initializeKakaoNavigationSdk / attachNavigationViewSafely / showCanvasPlaceholder | definitions0 / callers0; compiled reflection and fresh source agree |
| raw init success UI/error/O notification/Boolean true write | retired path0; unrelated UI callbacks elsewhere are not claimed globally absent |
| canonical SDK initialization | exactly1 expression M6251 in native D313 transport |
| canonical SDK lifecycle | exactly4 M1185–1188 in native D311; raw override SDK calls0 |
| typed map lifecycle | D311 mapping only, selected by D304; raw map effects0 |
| KNNaviView construction | lexical1 M612 in dormant D293; product-live construction0 |
| installDormantPhysicalView | definition1 M627 / product caller0 |
| showDormantOriginalAPlaceholder | definition1 M887 / product caller0 |
| canvas child mutations | lexical sites M614/616 D293, M856/858 D296; live Group1 child mutation0 |
| bundle publication | definition M820 / actual live caller M2999 =1 |
| conditional lease issue | definition M6422 / actual caller M3002 =1 |
| existing scope wrapper helper | definition M2981 / live caller count5, one per lifecycle route |
| closed exact scope helper | definition M6451 / literal caller M2986 =1 (not five independent literal calls) |
| D304 lifecycle forward | definition M1236 / live callers5 |
| D311 native port factory | definition M1175 / live callers5 |
| D313 native entry | definition M6393 / live callers3: RESUME tail, locate, grant |
| D307 direct release | definition M6489 / live caller1 M3127 |
| stable production owner | lazy M6513; issue/scope/native-entry/release use exact owner; reset0 |

| Main line | Kind | Actual consumer / fail-closed effect |
|---|---|---|
| 181 | declaration | false only write; no true writer |
| 3285 | feature read | shared guidance snapshot skipped |
| 3506 | feature read | G4 SDK probe refuses |
| 3926 | feature read | locate recenter disabled; canonical D313 trigger is independently before Boolean |
| 3930 | display read | location status does not claim initialized navigation |
| 3991 | display read | location status truthful |
| 3997 | feature read | location-update recenter disabled |
| 4018 | feature read | navigationReady false |
| 4514 | feature read | phase4 search refuses |
| 4987 | feature read | toilet scenario refuses |
| 5273 | feature read | generic place scenario refuses; legacy candidate clearing remains local |
| 5764 | feature read | destination search refuses |
| 5903 | feature read | guidance start refuses |
| 6832 | feature read | original port navigation button eligibility false |
| 6836 | feature read | original port recenter eligibility false |
| 6841 | feature read | original port guidance eligibility false |
| 6846 | feature read | original port destination eligibility false |

17 occurrences = declaration1 initialized false + feature reads14 + display reads2; total writes1 (false), true writes0. Every remaining consumer was read in context. Group2 SDK guidance/probe/recenter/search/scenarios/navigation/guidance/buttons remain disabled; display branches remain location-oriented. Local UI/voice/location/legacy candidate clearing can still occur, so Group2 is not asserted globally mutation-free. None of these false reads authorizes vendor lifecycle/init, canvas attach/detach, process provenance reset, canonical L/F/H/R/V/G mutation, retry loop or map-readiness claim. Canonical locate/grant triggers are independently Group1, not Boolean authority.

Same-process current-L B can use matching genuine lifecycle without bootstrap/reinit. SPENT/pending/no-L B cannot reconstruct scope or no-entry authority. No raw fallback, owner/provenance reset, hot raw-history conversion, latest-A/recreation recovery, stored lease recovery or forced restart was added. Future device evidence requires a genuinely new process running complete cutover build; D317 executes none.

## 6. All 24 actual integration bodies independently mapped

| # / source line | Actual method | Independently established obligation | Boundary |
|---|---|---|---|
| 1 / T108 | `eachOrdinaryResourceFailureStillAttemptsEveryIndependentStepOnce` | Actual owner helper; inject each of five ordinary seams separately. All five eligible attempts occur once in exact order; same primary, no suppressed entry, owned fields cleared. | Attempt/accounting evidence, not physical disposal. |
| 2 / T116 | `cancelAndDestroyFailuresPreservePrimaryThenContinueTtsAndFocus` | Cancel and destroy throw distinct objects; exact cancel primary and destroy suppressed; TTS/focus still attempted, fields cleared. | External effects mocked. |
| 3 / T123 | `allFiveFailuresKeepExactFirstAndExactSuppressedAttemptOrder` | Five distinct failures; exact F1 primary with [F2,F3,F4,F5] suppressed in attempt order; every eligible operation once. | No generic success receipt. |
| 4 / T130 | `repeatedThrowableIdentityNeverSelfSuppressesOrDuplicatesLaterFailure` | Repeated primary and repeated later object; no self suppression, later object once only, all eligible attempts continue. | Identity, not equals, determines deduplication. |
| 5 / T138 | `existingSuppressedHistoryIsRetainedAheadOfNewDistinctFailures` | Pre-existing suppressed history retained first; repeated existing object not duplicated; new distinct failure appended. | History never replaced. |
| 6 / T146 | `speechSuccessorSurvivesCancelAndDestroyReentryIncludingOrdinaryFailure` | Cancel and destroy reentry each install S2 then ordinary-fail; captured S remains target, S2 field survives, no interactions with S2. | Both resource seams independently exercised. |
| 7 / T157 | `ttsSuccessorSurvivesStopAndShutdownReentryIncludingOrdinaryFailure` | Stop and shutdown reentry install T2 then ordinary-fail; old T shutdown still targeted, successor retained and untouched. | Both TTS seams independently exercised. |
| 8 / T167 | `focusSuccessorSurvivesBeforeClearAndDuringThrowingCapturedAbandon` | Cancel, stop, or captured abandon installs F2; old F abandoned once through captured M, F2 survives and is never abandoned. | Reentry before clear and during throwing abandon covered. |
| 9 / T179 | `captureAllBeforeFirstEffectNeverRetargetsTtsFocusOrManager` | First cancel installs T2/F2/M2; later effects still use captured T/F/M; successor fields preserved and replacements untouched. | Demonstrates capture before first external effect, not later target selection. |
| 10 / T188 | `missingManagerSkipsPhysicalAbandonButClearsExactFocusAfterOtherFailures` | Manager absent; no physical abandon or replacement manager, old focus conditionally cleared, later shutdown follows exact stop primary. | Missing manager is absence, not a release receipt. |
| 11 / T196 | `allAbsentAndNormalResourcesHaveNoNewResourceOrSuccessReceipt` | Absent resources stay absent; normal present resources execute order and return Unit; Boolean false, no owner bundle fabricated. | No object creation or physical success receipt inferred. |
| 12 / T205 | `fatalAtEveryResourceSeamEscapesImmediatelyWithoutLaterAttemptGuarantee` | Safely injected VirtualMachineError and ThreadDeath at each seam escape with exact identity and prefix of attempted effects. | No real VM exhaustion; no later-attempt/fatal transaction guarantee. |
| 13 / T278 | `enteredFailedCleanupIsOneD304EffectAndComplementDoesNotRetry` | Actual D304 + actual native effect port + actual helper, mocked external resources. One entered destroyCleanup label, exact primary/suppressed failures, cleanup once, framework/end once. Release inside cleanup/framework/end refuses; after full return lawful release restores isolated PRISTINE. | Label is attempted, not successful. Isolated owner, not production singleton. |
| 14 / T292 | `missingLabelAfterNotAcceptedRunsOnlyResourceComplementWithoutSecondFramework` | Actual foreign NOT_ACCEPTED D304 returns framework-only trace; missing-label resource complement once, ordinary failures continue, framework remains once, no lease fabricated. | Complements resources, never D304/framework. |
| 15 / T310 | `enteredFailedLocationDoesNotRetryAndCurrentLineageBUsesOnlyMatchingExternalSdkEffect` | Actual isolated scope spends lawfully before model holder success; STOP entered-failed helper is not retried, background once. Fresh B in same X with current L activates via matching fake SDK active and no bootstrap. | Process completion schedule modeled using actual holder/core; no native vendor lifecycle. |
| 16 / T323 | `pendingNoLineageBHasNoBootstrapAndCannotActivateOrEnterVendor` | Owner SPENT before pending schedule; B has no bootstrap/no L, cannot activate or enter vendor; native entry PRECHECK_REFUSED; slot absent and SPENT retained. | Fail-closed same-process liveness limitation retained. |
| 17 / T334 | `foreignBusyLeaseAndMissingCanvasRefuseWithoutReplacementOrFalseAbsence` | A owns busy lease; B issuance/resume refuses without replacement. Missing canvas for A refuses while exact rightful wrapper survives; absence is not fabricated. | Busy refusal and structural eligibility are distinct. |
| 18 / T346 | `fatalD304CleanupHasNoNormalReceiptAndNoOuterComplementOrRelease` | Actual D304 fatal cancel escapes; destroy0, protected framework/end attempted and turn balanced, lease retained. Independent source proves actual override has no normal-return complement/release tail. | Body exercises D304 fatal composition; source, not this body alone, proves live outer-tail absence. |
| 19 / T359 | `shellCreatesEmptyCanvasWithSiblingStatusAndFailClosedNavigationButtons` | Actual shell built on real Robolectric MainActivity; canvas child0 with correct parent, status sibling; four navigation buttons disabled, Boolean false, no bundle fabricated. | Root mount is not canvas child insertion; no native window/device claim. |
| 20 / T372 | `actualStartupAndUnspentGenuineCyclesActivateOnlyHostThenLawfullyReleaseProductionLease` | Real production MainActivity callback bodies and stable lazy owner; PRISTINE precondition for denied/pre-granted cases, actual bundle/wrapper/X, pre-H permission/locate requests, repeated genuine cycles with H CURRENT/no L/no spend/false Boolean/empty canvas. Actual source onDestroy in finally, exact wrapper release, PRISTINE restored after successful case. | Method SDK28/plain Application and instance-local mocked AppCompat delegate only. No MainActivity spy, source callback mock, core mock, singleton reset, or vendor call. See fixture limits below. |
| 21 / T456 | `locateBeforeCurrentUsesCanonicalRefusalAndIndependentLocation` | Actual native D313 entry before H CURRENT refuses; independent location request still occurs once; Boolean false/no L/child0. | Location permission/request is not init/readiness authority. |
| 22 / T469 | `compiledRawFamiliesAbsentAndCanonicalRoutesAreTheOnlyProductEdges` | Actual compiled reflection verifies raw helper absence; source asserts only canonical route families/counts. | Counts are combined with independently read production source, not sole semantic proof. |
| 23 / T490 | `postSuperPublicationIssuanceAdjacencyAndResumeDestroyTailsAreStructurallyExact` | Actual source positions verify super→X→bundle→conditional issue adjacency, RESUME full-return tail, DESTROY captured-wrapper tail and no finally release; exclusive fallback dispatch counted. | Structural ordering evidence; no arbitrary OS/port construction fault injection. |
| 24 / T514 | `grantedPermissionRouteHasNoAuthClaimAndMicrophoneBranchRemainsSeparate` | Actual granted-location block uses truthful text, canonical trigger, independent guarded location; no raw lifecycle/Boolean readiness or canvas effect; mic branch preservation checked. | Microphone byte preservation also independently compared, not inferred from substring checks alone. |

The tests compose actual closed cores and owner helpers; fixture schedules use actual custody/holder/provenance operations, not copies of D304/D307/P/S/H/L/init reducer algorithms. External Android/resource/vendor effects are mocked. Positive native SDK/map effects are compiled or supported only by previously frozen external-effect evidence, not real vendor execution.

Body20 production singleton is read, never reset/reflection-written. PRISTINE is required before each case, successful exact source teardown/release restores PRISTINE. Partial startup uses created-before-create and reflected actual source onDestroy, with primary exception retained and terminal failure suppressed. This makes the earlier setup error visible and lawfully releases when teardown reaches its supported tail.

Important bounded limit: cleanup is one sequential try; an unexpected controller.pause/stop failure can prevent later destroy. That produces explicit test failure and may retain a busy lease; it is not an unconditional all-failure restoration or fatal cleanup proof. PRISTINE precondition then exposes contamination rather than reset-masking it. Passing denied/pre-granted cases verify lawful cleanup without reset; arbitrary failing-run ordering is not guaranteed.

Final UI fixture replaces only instance-local AppCompat delegate to bypass unavailable drawable resources under SDK28/plain Application; actual Activity identity and callbacks/cores remain. Unused custom WindowMount shadow declaration is not installed by final method configuration. Native decor/window integration and device behavior are unproven. Intermediate window callback assertion removal does not remove required shell structure protection: body19 directly checks actual shell canvas parent/sibling/child0, and final startup still asserts child0.

## 7. Existing failed CI, corrections and successful final CI

All seven existing workflow metadata, jobs, artifact collections and complete job logs were freshly retrieved; no workflow was triggered/rerun. Every run has distinct exact head and attempt1. Backend is 479/479/0 throughout. Every failed run skips assemble/upload and has artifact0.

| Existing run / job | Exact head / attempt | Result | Actual log | Failure/evidence discipline |
|---|---|---|---|---|
| [36948506662](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36948506662) / [110655944499](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36948506662/job/110655944499) | `2bfaf800b8c656cf680ee7eadd7ad59bb5391da9` / 1 | FAILURE | Main/test compile PASS; Android 1335 completed / 3 failed. | New startup Resources.NotFoundException T360; migrated D311 NoSuchMethodError T363; unchanged enteredFailurePreservesExactThrowableAndD304OwnsOneEnd UnfinishedVerificationException T230. Mockito cascade is a hypothesis, not a demonstrated root cause. |
| [36949120341](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36949120341) / [110657871233](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36949120341/job/110657871233) | `65cfe44ed2d5736d3fe5b8686020d056f3ba4e6c` / 1 | FAILURE | Main compile PASS; test compile FAIL; unit not reached. | Compiler rejects protected onCreate/onStart/onResume/onPause/onStop/onDestroy accesses (T371, T398, T400, T409, T412–415). |
| [36949468397](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36949468397) / [110658944903](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36949468397/job/110658944903) | `42f493d364d6fecb6c7a6d7cddc763a519146cf3` / 1 | FAILURE | Both compiles PASS; Android 1335 completed / 1 failed. | Startup IllegalStateException at reflective helper T40; original cause not printed. Possible masking remains hypothesis. |
| [36949997615](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36949997615) / [110660601274](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36949997615/job/110660601274) | `398bc469d27234dedc6a29d5cb01c1b9b785f0c6` / 1 | FAILURE | Both compiles PASS; Android 1335 completed / 1 failed. | Startup ClassCastException at buildActivity T377. Non-ShadowActivity custom fixture in corresponding diff is consistent with failure; exact casting classes not printed. |
| [36950452945](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36950452945) / [110662017064](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36950452945/job/110662017064) | `332a0f9b64a463c407256b0f4f76297d2a3c173e` / 1 | FAILURE | Both compiles PASS; Android 1335 completed / 1 failed. | Startup IllegalStateException at finally controller.destroy T429. Possible earlier setup failure masking remains hypothesis. |
| [36950975320](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36950975320) / [110663628591](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36950975320/job/110663628591) | `23d7e9bfdef99c2077cbb4e7faf037ef40d79ce1` / 1 | FAILURE | Both compiles PASS; Android 1335 completed / 1 failed. | Startup Resources.NotFoundException #0x7f080057 T389. Stack AppCompatDrawableManager→DelegateImpl.attachToWindow/onCreate→Component/Fragment→MainActivity.onCreate M2996 super, before publication. |
| [36951410236](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36951410236) / [110664959359](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36951410236/job/110664959359) | `dbc3db3267f82b4ce360ddb238784c2df08df54c` / 1 | SUCCESS | Both compiles PASS; unfiltered Android unit BUILD SUCCESSFUL; assembleDebug BUILD SUCCESSFUL; upload SUCCESS. | Final logs do not report aggregate Android or per-class counts. No --tests filter; no individually reported 24-body execution claim. |

Six correction patches were read independently:
1. SDK28 annotation limited to the migrated old method; new startup external setup isolation initially used Activity spy/direct protected calls, without product changes.
2. Actual source protected callbacks dispatched reflectively; process schedules spend before model success/pending. Removing a pending old-lease-preservation expectation is lawful SPENT modeling; busy/rightful preservation remains separate body17. Authority contract is not removed.
3. Activity spy removed, original Robolectric Activity identity preserved; external window fixture/real controller cycles. Redundant window callback assertion removed; actual shell body19 retains structural obligation.
4. Window fixture extends ShadowActivity with compatible external signatures.
5. Original startup exception retained/printed; exact source onDestroy dispatched after partial setup; terminal failure suppressed onto primary.
6. Final method removes installed window-shadow configuration and sets instance-local external AppCompat delegate. No global config/source/test-mode hook or callback/core mock.

All six are test-only; Main blob never changes. No test skipping, authority-algorithm mirroring, weakened failure visibility, or second old D311 body migration. Final whole unit invocation includes the relevant regressions without filter; there is no separate focused run.

Final run `36951410236`, job `110664959359`, attempt1, head `dbc3db3267f82b4ce360ddb238784c2df08df54c`, SUCCESS:
- Backend 479 tests / 479 pass / 0 fail.
- Main and test Kotlin compile PASS.
- `gradle -p app/android :app:testDebugUnitTest --stacktrace`, no `--tests`, BUILD SUCCESSFUL in 2m40s.
- `:app:assembleDebug`, BUILD SUCCESSFUL in 29s; upload SUCCESS.
- Final logs print no exact Android aggregate or per-class count. No claim of 1335 final passed or 24 individually reported executions. 1335 belongs to failed runs; 24 is source count.

Artifact metadata (retrieval only): name `ASRA-debug-v0.5.21`; ID `11204228314`; size `48,942,401` bytes; digest `sha256:e9a660fc6bb766213a99d59874f7a284d22672127d7df849f2ceadd695c6cbfb`; head `dbc3db3267f82b4ce360ddb238784c2df08df54c`; created `2026-10-02T01:36:14Z`; expires `2026-10-09T01:36:10Z`; actual `expired=false`. Log upload ID/size/digest matches fresh metadata. Download/install/device0.

The later Work UI network error concerns stream presentation; verified remote closeout, exact ancestry/readbacks, final CI head/SUCCESS and artifact exist independently. It does not change repository completion or justify rerunning D316-C1.

## 8. Explicit disposition of every requested audit

| Audit | Requirement | Independent disposition / evidence |
|---|---|---|
| 1 | PRODUCTION FILE ISOLATION | PASS: whole-tree comparison isolates MainActivity as sole production delta; KNApplication, core, Manifest/Gradle/config/policy/workflow unchanged. |
| 2 | FIRST-COMMIT ATOMICITY | PASS: actual first MainActivity blob equals final 4f66c05d7af67a0625c298d34b4fc786ab8db82f. All live Group1 and raw retirements already present in first commit; later production0. |
| 3 | POST-SUPER ORDER | PASS: M2996 super, M2998 X, M2999 publication, M3002 conditional issue, general setup M3012 onward. |
| 4 | PUBLICATION→ISSUANCE GAP | PASS: successful publication→issue contains only local null guard/try/issue; failure Log only after issue throws. No external call/getter in gap. |
| 5 | PUBLICATION FAILURE | PASS: publication ordinary failure logs/fails closed without alternative authority; fatal propagates. No raw init recovery. |
| 6 | LEASE FAILURE | PASS: issue ordinary failure logs and preserves bundle; no retry/reset/NONE inference. Potential LEASED busy state remains fail closed. |
| 7 | EMPTY CANVAS | PASS: actual shell root mounts empty canvas; status/panel sibling, child0. Body19 verifies actual shell, body20 actual startup. |
| 8 | RAW PLACEHOLDER DELETE | PASS: raw showCanvasPlaceholder definition0/caller0 and seven historic live edges0; dormant D296 product caller0. |
| 9 | OWNER LOCATION HELPER | PASS: M2904–2908 captures initialized exact location controller and attempts stop once; no create/request/UI/retry. |
| 10 | RESOURCE CAPTURE | PASS: M2911–2943 captures S/T/F/initialized M before first effect; no target reselection. |
| 11 | ORDINARY FAILURE AGGREGATION | PASS: exact first ordinary primary; later distinct identity suppressed in attempt order; preserve existing history, reject self/duplicates. |
| 12 | SPEECH CONTINUATION | PASS: speech cancel then destroy despite ordinary cancel failure; conditional field clear iff current===captured S. |
| 13 | TTS CONTINUATION | PASS: captured T stop then focus branch then shutdown despite prior ordinary failure; conditional clear preserves T2. |
| 14 | FOCUS OWNERSHIP | PASS: captured F/M only; manager absent physical abandon0; conditional clear preserves F2, successor never abandoned. |
| 15 | ATTEMPT ORDER | PASS: cancel→destroy→TTS stop→focus abandon→TTS shutdown, once per eligible captured resource. Bodies1–10. |
| 16 | FATAL RESOURCE ESCAPE | PASS bounded: VMError/ThreadDeath immediately escape; no later-attempt/fatal transaction promise. Body12. |
| 17 | PHYSICAL CLEANUP CLAIM | PASS bounded: helpers provide attempts/field accounting only; no OS disposal or physical cleanup receipt. |
| 18 | D311 RESOURCE BINDING ONLY | PASS: D311 factory resource bindings delegate to owner helpers; framework/bridge/SDK/typed map/event/latches unchanged. Independent byte block comparison. |
| 19 | D316-R1 TEST MIGRATION EXACTNESS | PASS: exactly one old name/body replaced; same exact cancel failure plus all five once/order/clear/no extra interactions and suppressed0. |
| 20 | MIGRATED TEST SDK28 | PASS: @Config(sdk=[28]) on that migrated method only; later +1 annotation not class/global configuration. |
| 21 | OTHER D311 TESTS | PASS: reversing sole method/name+annotation migration restores entire original D311 file exactly; all other bodies changed0. |
| 22 | MIGRATION VS WEAKENING | PASS: authorized D316-R1 prospective expectation migration; failure visible, formerly skipped independent cleanup now asserted, successor/multi-failure evidence added. Weakening NO. |
| 23 | FRAMEWORK FALLBACK | PASS: M2955–2964 exclusive fallback resources for STOP/DESTROY, protected finally own framework; other routes framework only; no authority/SDK/release. |
| 24 | ORDINARY RESOURCE FAILURE FALLBACK | PASS bounded: M2945 ordinary failure diagnostic only/fatal rethrow; fallback finally still attempts framework. Logging failure cannot skip that finally. |
| 25 | D304 ENTERED-LABEL ACCOUNTING | PASS: M2968–2977 entered labels suppress retries even failed; missing STOP/DESTROY label permits one helper after full normal D304 return. |
| 26 | START LIVE ROUTE | PASS: M3026 START fixed bundle/wrapper/existing-scope/native START port→one D304; null/pre-port fallback exclusive. |
| 27 | RESUME LIVE ROUTE | PASS: M3044 RESUME same pattern→one D304→only full normal ACTIVATED result schedules D313 tail. |
| 28 | RESUME TAIL AUTHORITY | PASS: ACTIVATED schedules only; D313 freshly checks original/main/no-O/H CURRENT/permission/key/R/provenance/P. No passed turn/H snapshot. |
| 29 | PAUSE LIVE ROUTE | PASS: PAUSE native D311/D304 only; raw map pause/resign/bridge0. |
| 30 | STOP LIVE ROUTE | PASS: STOP D304 full return→missing-label resource complement→diagnostic; raw SDK background0 outside D311. |
| 31 | DESTROY CAPTURE | PASS: DESTROY captures exact bundle and wrapper before forwarding; no successor wrapper lookup for release. |
| 32 | DESTROY ORDER | PASS: DESTROY full D304 normal return→resource complement→captured-wrapper D307 release; no finally release/fatal tail. |
| 33 | ENTERED-FAILED DESTROY | PASS: entered-failed destroy label prevents retry; release eligibility independently requires exact permanent loss. Failure is not authority or automatic prohibition. |
| 34 | NOT_ACCEPTED RESOURCE COMPLEMENT | PASS: body14 actual foreign NOT_ACCEPTED has framework-only label; complement resource once, no second framework or lease. |
| 35 | PORT-CONSTRUCTION FAILURE | PASS bounded: ordinary native port construction failure uses exclusive fallback before D304; no D313/release tail. Static route proof; no arbitrary OS construction-failure run. |
| 36 | SCOPE RETRIEVAL | PASS: M2981 wrapper-null→null; exact scope retrieval only; ordinary failure→null/fatal rethrow; no mint/retry/NONE inference. |
| 37 | ONCREATE INIT RETIRED | PASS: onCreate canonical init0/raw init0, including pre-granted startup. D313 tail/locate/grant are later triggers. |
| 38 | LOCATE ROUTE | PASS: M3921 permission→capture bundle→D313 once→independent location request; no result-as-readiness/raw Boolean init guard. |
| 39 | LOCATION PERMISSION ROUTE | PASS: M3950 grant truthful location status→captured D313→independent location; permission not authority; microphone bytes unchanged. |
| 40 | RAW INIT FAMILY ABSENCE | PASS: raw initializeKakaoNavigationSdk definition0/caller0; old raw vendor expression0; canonical native init1 M6251. |
| 41 | RAW SUCCESS ABSENCE | PASS: live raw init callback UI/error/true-write/O.onSdkReinitialized/attach path0. Unrelated runOnUiThread elsewhere is not claimed absent. |
| 42 | RAW ATTACH ABSENCE | PASS: raw attachNavigationViewSafely definition0/caller0; live KNNaviView construction0; lexical constructor1 in dormant D293 M612. |
| 43 | RAW MAP ABSENCE | PASS: old raw map effects0; canonical typed map effects only in D311, D304-selected. Group1 attached map target0. |
| 44 | RAW LIFECYCLE ABSENCE | PASS: old direct lifecycle SDK expressions0; canonical four M1185–1188; overrides have no raw SDK/Boolean/bridge. |
| 45 | SDKINITIALIZED INVENTORY | PASS: all53 final main files freshly read and tree-bound. sdkInitialized17 = false declaration1 + feature14 + display2; true writes0. |
| 46 | GROUP2 FAIL-CLOSED | PASS bounded: every Boolean consumer remains false-gated; search/navigation/guidance/probe/recenter/buttons disabled. Local UI/location/voice/candidate effects may remain; no canonical authority/map readiness. |
| 47 | D293 CALLER0 | PASS: installDormantPhysicalView definition1 M627/product caller0; Group1 attachment0. |
| 48 | D296 CALLER0 | PASS: showDormantOriginalAPlaceholder definition1 M887/product caller0; Group1 placeholder0. |
| 49 | CANVAS MUTATION REACHABILITY | PASS: lexical canvas mutation sites only dormant D293 M614/616 and D296 M856/858; live Group1 canvas child mutations0. |
| 50 | SAME-PROCESS CURRENT-L B | PASS bounded: body15 actual isolated spent owner/current L/new B uses only matching external fake active; no bootstrap/reinit/vendor call. |
| 51 | PENDING/NO-L B | PASS bounded: body16 SPENT/pending/no L B cannot activate/bootstrap/vendor; no fake no-entry proof; liveness remains limited. |
| 52 | COLD-PROCESS BOUNDARY | PASS bounded: no provenance/raw-history/hot conversion/lease recovery/forced restart. Future device evidence requires genuinely new process on complete cutover build; none executed. |
| 53 | NO RUNTIME FALLBACK | PASS: fresh final main inventory has no raw fallback/alternate X/owner/latest-A/recreate/reset recovery. |
| 54 | 24 NEW TEST BODY COUNT | PASS bounded: exactly24 actual source @Test declarations and every body read/mapped below. Source count is not separately reported CI execution count. |
| 55 | BODY 1 | PASS bounded: body1, detailed independent mapping below. |
| 56 | BODY 2 | PASS bounded: body2, detailed independent mapping below. |
| 57 | BODY 3 | PASS bounded: body3, detailed independent mapping below. |
| 58 | BODY 4 | PASS bounded: body4, detailed independent mapping below. |
| 59 | BODY 5 | PASS bounded: body5, detailed independent mapping below. |
| 60 | BODIES 6–8 | PASS bounded: bodies6–8 independently target old speech/TTS/focus and preserve exact successors, detailed mapping below. |
| 61 | BODY 9 | PASS bounded: body9, detailed independent mapping and limits below. |
| 62 | BODY 10 | PASS bounded: body10, detailed independent mapping and limits below. |
| 63 | BODY 11 | PASS bounded: body11, detailed independent mapping and limits below. |
| 64 | BODY 12 | PASS bounded: body12, detailed independent mapping and limits below. |
| 65 | BODY 13 | PASS bounded: body13, detailed independent mapping and limits below. |
| 66 | BODY 14 | PASS bounded: body14, detailed independent mapping and limits below. |
| 67 | BODY 15 | PASS bounded: body15, detailed independent mapping and limits below. |
| 68 | BODY 16 | PASS bounded: body16, detailed independent mapping and limits below. |
| 69 | BODY 17 | PASS bounded: body17, detailed independent mapping and limits below. |
| 70 | BODY 18 | PASS bounded: body18, detailed independent mapping and limits below. |
| 71 | BODY 19 | PASS bounded: body19, detailed independent mapping and limits below. |
| 72 | BODY 20 | PASS bounded: body20, detailed independent mapping and limits below. |
| 73 | APP COMPAT UI DELEGATE CORRECTION | PASS bounded: instance-local external AppCompat delegate preserves real Activity/source callback/core/bundle/owner identity; no global/product hook. Native decor/window/device behavior not covered. |
| 74 | BODY 21 | PASS bounded: body21; structural assertions independently cross-checked against actual source, detailed mapping below. |
| 75 | BODY 22 | PASS bounded: body22; structural assertions independently cross-checked against actual source, detailed mapping below. |
| 76 | BODY 23 | PASS bounded: body23; structural assertions independently cross-checked against actual source, detailed mapping below. |
| 77 | BODY 24 | PASS bounded: body24; structural assertions independently cross-checked against actual source, detailed mapping below. |
| 78 | TEST AUTHORITY MIRRORING | PASS: actual D304, D307/holder/state/custody cores and owner helpers used; external effects mocked. Model process schedules are not duplicated authority algorithms. |
| 79 | PRODUCTION SINGLETON DISCIPLINE | PASS bounded: production singleton read only, PRISTINE preconditions, actual destroy/release, no reset/reflection state write. Partial cleanup failure remains explicit test failure, not universal restoration guarantee. |
| 80 | NO REAL VENDOR EXECUTION | PASS: new/migrated tests real vendor init/lifecycle/KNNaviView/map execution0. Native expressions compile; positive effects mocked/closed evidence bounded. |
| 81 | FAILED CI 1 | PASS bounded: existing failed run 36948506662 / job 110655944499 / head 2bfaf800b8c656cf680ee7eadd7ad59bb5391da9 / attempt1; actual failure recorded in CI table, no rerun/artifact. |
| 82 | CORRECTION 1 | PASS: Correction 1: integration +19/-8; sole migrated D311 method SDK28 annotation +1/-0; production0. Every actual patch independently read; no product edit or unrelated old-test migration. |
| 83 | FAILED CI 2 | PASS bounded: existing failed run 36949120341 / job 110657871233 / head 65cfe44ed2d5736d3fe5b8686020d056f3ba4e6c / attempt1; actual failure recorded in CI table, no rerun/artifact. |
| 84 | CORRECTION 2 | PASS: Correction 2: integration +19/-10; actual protected callbacks reflectively dispatched; lawful spent-process schedules; production0. Every actual patch independently read; no product edit or unrelated old-test migration. |
| 85 | FAILED CI 3 | PASS bounded: existing failed run 36949468397 / job 110658944903 / head 42f493d364d6fecb6c7a6d7cddc763a519146cf3 / attempt1; actual failure recorded in CI table, no rerun/artifact. |
| 86 | CORRECTION 3 | PASS: Correction 3: integration +18/-14; preserve real Activity identity with external window fixture; production0. Every actual patch independently read; no product edit or unrelated old-test migration. |
| 87 | FAILED CI 4 | PASS bounded: existing failed run 36949997615 / job 110660601274 / head 398bc469d27234dedc6a29d5cb01c1b9b785f0c6 / attempt1; actual failure recorded in CI table, no rerun/artifact. |
| 88 | CORRECTION 4 | PASS: Correction 4: integration +4/-3; ShadowActivity superclass and external signatures; production0. Every actual patch independently read; no product edit or unrelated old-test migration. |
| 89 | FAILED CI 5 | PASS bounded: existing failed run 36950452945 / job 110662017064 / head 332a0f9b64a463c407256b0f4f76297d2a3c173e / attempt1; actual failure recorded in CI table, no rerun/artifact. |
| 90 | CORRECTION 5 | PASS: Correction 5: integration +20/-4; preserve primary startup failure and actual source teardown after partial setup; production0. Every actual patch independently read; no product edit or unrelated old-test migration. |
| 91 | FAILED CI 6 | PASS bounded: existing failed run 36950975320 / job 110663628591 / head 23d7e9bfdef99c2077cbb4e7faf037ef40d79ce1 / attempt1; actual failure recorded in CI table, no rerun/artifact. |
| 92 | CORRECTION 6 | PASS: Correction 6: integration +6/-3; instance-local external AppCompat delegate; production0. Every actual patch independently read; no product edit or unrelated old-test migration. |
| 93 | NO PRODUCTION CORRECTION | PASS: first and final MainActivity content/blob exactly equal; all six corrective commits production0. |
| 94 | NO RERUN | PASS: seven distinct workflow IDs/heads, each attempt1; failures preserved, no rerun. |
| 95 | FINAL CI | PASS: run36951410236/job110664959359/head dbc3db3267f82b4ce360ddb238784c2df08df54c/attempt1 SUCCESS freshly retrieved. |
| 96 | BACKEND | PASS: final backend 479 tests / 479 pass / 0 fail; all failed runs also backend479/479/0. |
| 97 | FINAL ANDROID | PASS: actual main/test compile, unfiltered :app:testDebugUnitTest BUILD SUCCESSFUL (2m40s), assembleDebug BUILD SUCCESSFUL (29s), upload SUCCESS. |
| 98 | TEST COUNT DISCIPLINE | PASS discipline: final Android aggregate/per-class count not printed. 1335 refers to failed runs; 24 refers to source declarations only. |
| 99 | FINAL ARTIFACT | PASS metadata: ASRA-debug-v0.5.21 / 11204228314 / 48942401 bytes / exact SHA256, dates, expired=false and head recorded below. No download/install. |
| 100 | NETWORK ERROR IRRELEVANCE | PASS: Work UI stream network error does not overturn freshly verified remote closeout, ancestry, tested SUCCESS head, artifact and readbacks. No CI rerun warranted. |

## 9. Mandatory Q1–Q60

| Q | Question | Answer |
|---|---|---|
| Q1 | Is final remote main exact? | YES — fresh starting remote main exactly 89b8c49876e529de8651dfcddac099251343f57d; D317 publication must subsequently become one docs4 commit with that sole parent. |
| Q2 | Is eight-commit ancestry exact? | YES — nine SHA rows including start, eight single-parent descendants, exact messages/trees/diffs. |
| Q3 | Was complete production cutover in first implementation commit? | PASS: actual first MainActivity blob equals final 4f66c05d7af67a0625c298d34b4fc786ab8db82f. All live Group1 and raw retirements already present in first commit; later production0. |
| Q4 | Did any later commit modify production? | NO — post-first production edits0. |
| Q5 | Is MainActivity the only production file changed? | PASS: whole-tree comparison isolates MainActivity as sole production delta; KNApplication, core, Manifest/Gradle/config/policy/workflow unchanged. |
| Q6 | Was exactly one existing D311 resource body migrated? | YES — exactly one explicitly authorized old D311 resource method. |
| Q7 | Is its SDK28 annotation limited to that body? | PASS: @Config(sdk=[28]) on that migrated method only; later +1 annotation not class/global configuration. |
| Q8 | Are all other D311 bodies unchanged? | YES — all other old D311 bytes match after inverse migration. |
| Q9 | Is migration stronger rather than weaker? | PASS: authorized D316-R1 prospective expectation migration; failure visible, formerly skipped independent cleanup now asserted, successor/multi-failure evidence added. Weakening NO. |
| Q10 | Are successor and multi-failure contracts covered? | PASS bounded: bodies6–8 independently target old speech/TTS/focus and preserve exact successors, detailed mapping below. |
| Q11 | Are S/T/F/M captured before first effect? | PASS: M2911–2943 captures S/T/F/initialized M before first effect; no target reselection. |
| Q12 | Does cancel failure still allow destroy? | PASS: speech cancel then destroy despite ordinary cancel failure; conditional field clear iff current===captured S. |
| Q13 | Does successor speech survive? | PASS: speech cancel then destroy despite ordinary cancel failure; conditional field clear iff current===captured S. |
| Q14 | Does TTS continuation survive prior failure? | PASS: captured T stop then focus branch then shutdown despite prior ordinary failure; conditional clear preserves T2. |
| Q15 | Does successor TTS survive? | PASS: captured T stop then focus branch then shutdown despite prior ordinary failure; conditional clear preserves T2. |
| Q16 | Does focus target only captured request/manager? | PASS: captured F/M only; manager absent physical abandon0; conditional clear preserves F2, successor never abandoned. |
| Q17 | Does successor focus survive? | PASS: captured F/M only; manager absent physical abandon0; conditional clear preserves F2, successor never abandoned. |
| Q18 | Is first failure exact primary? | PASS: exact first ordinary primary; later distinct identity suppressed in attempt order; preserve existing history, reject self/duplicates. |
| Q19 | Are later failures suppressed in order without duplicate identity? | PASS: exact first ordinary primary; later distinct identity suppressed in attempt order; preserve existing history, reject self/duplicates. |
| Q20 | Are fatal escapes immediate? | PASS bounded: VMError/ThreadDeath immediately escape; no later-attempt/fatal transaction promise. Body12. |
| Q21 | Does D304 see one destroyCleanup effect? | PASS bounded: body13, detailed independent mapping and limits below. |
| Q22 | Does entered label prevent retry? | PASS: M2968–2977 entered labels suppress retries even failed; missing STOP/DESTROY label permits one helper after full normal D304 return. |
| Q23 | Does missing label allow exactly one complement? | PASS: body14 actual foreign NOT_ACCEPTED has framework-only label; complement resource once, no second framework or lease. |
| Q24 | Does bundle-null fallback protect framework? | PASS: M2955–2964 exclusive fallback resources for STOP/DESTROY, protected finally own framework; other routes framework only; no authority/SDK/release. |
| Q25 | Is framework called exactly once per supported route? | YES bounded — one own framework attempt per supported fixed-port route, including refusal and exclusive null/pre-port fallback. D304 finally and fallback finally protect that attempt; arbitrary fatal/framework physical return is not guaranteed. |
| Q26 | Is post-super X→bundle→lease adjacency exact? | PASS: M2996 super, M2998 X, M2999 publication, M3002 conditional issue, general setup M3012 onward. |
| Q27 | Is onCreate vendor0? | PASS: onCreate canonical init0/raw init0, including pre-granted startup. D313 tail/locate/grant are later triggers. |
| Q28 | Is shell canvas child0? | PASS: actual shell root mounts empty canvas; status/panel sibling, child0. Body19 verifies actual shell, body20 actual startup. |
| Q29 | Are raw placeholders fully deleted? | PASS: raw showCanvasPlaceholder definition0/caller0 and seven historic live edges0; dormant D296 product caller0. |
| Q30 | Are five lifecycle overrides canonical? | PASS: M3026 START fixed bundle/wrapper/existing-scope/native START port→one D304; null/pre-port fallback exclusive. |
| Q31 | Is RESUME tail only after full returned ACTIVATED? | PASS: M3044 RESUME same pattern→one D304→only full normal ACTIVATED result schedules D313 tail. |
| Q32 | Does D313 independently gate authority? | PASS: ACTIVATED schedules only; D313 freshly checks original/main/no-O/H CURRENT/permission/key/R/provenance/P. No passed turn/H snapshot. |
| Q33 | Is locate migrated? | PASS: M3921 permission→capture bundle→D313 once→independent location request; no result-as-readiness/raw Boolean init guard. |
| Q34 | Is location grant migrated? | PASS: M3950 grant truthful location status→captured D313→independent location; permission not authority; microphone bytes unchanged. |
| Q35 | Is microphone branch preserved? | YES — microphone block independently byte-identical. |
| Q36 | Is raw init helper absent? | PASS: raw initializeKakaoNavigationSdk definition0/caller0; old raw vendor expression0; canonical native init1 M6251. |
| Q37 | Is raw vendor expression absent? | PASS: raw initializeKakaoNavigationSdk definition0/caller0; old raw vendor expression0; canonical native init1 M6251. |
| Q38 | Is sdkInitialized true-write0? | PASS: live raw init callback UI/error/true-write/O.onSdkReinitialized/attach path0. Unrelated runOnUiThread elsewhere is not claimed absent. |
| Q39 | Is raw success O notification absent? | PASS: live raw init callback UI/error/true-write/O.onSdkReinitialized/attach path0. Unrelated runOnUiThread elsewhere is not claimed absent. |
| Q40 | Is raw attach absent? | PASS: raw attachNavigationViewSafely definition0/caller0; live KNNaviView construction0; lexical constructor1 in dormant D293 M612. |
| Q41 | Are raw map effects absent? | PASS: old raw map effects0; canonical typed map effects only in D311, D304-selected. Group1 attached map target0. |
| Q42 | Are raw lifecycle SDK calls absent? | PASS: old direct lifecycle SDK expressions0; canonical four M1185–1188; overrides have no raw SDK/Boolean/bridge. |
| Q43 | Is canonical init expression exactly one? | PASS: raw initializeKakaoNavigationSdk definition0/caller0; old raw vendor expression0; canonical native init1 M6251. |
| Q44 | Are canonical lifecycle expressions exactly four? | PASS: old direct lifecycle SDK expressions0; canonical four M1185–1188; overrides have no raw SDK/Boolean/bridge. |
| Q45 | Is sdkInitialized inventory 17 and false-only? | PASS: all53 final main files freshly read and tree-bound. sdkInitialized17 = false declaration1 + feature14 + display2; true writes0. |
| Q46 | Are Group2 consumers fail closed? | PASS bounded: every Boolean consumer remains false-gated; search/navigation/guidance/probe/recenter/buttons disabled. Local UI/location/voice/candidate effects may remain; no canonical authority/map readiness. |
| Q47 | Is D293 product caller0? | PASS: installDormantPhysicalView definition1 M627/product caller0; Group1 attachment0. |
| Q48 | Is D296 product caller0? | PASS: showDormantOriginalAPlaceholder definition1 M887/product caller0; Group1 placeholder0. |
| Q49 | Is destroy release after full return/complement only? | PASS: DESTROY full D304 normal return→resource complement→captured-wrapper D307 release; no finally release/fatal tail. |
| Q50 | Is post-SPENT reset absent? | YES — no post-SPENT reset. |
| Q51 | Is runtime raw fallback absent? | YES — runtime raw fallback absent. |
| Q52 | Is production provenance reset absent? | YES — production provenance reset absent. |
| Q53 | Is cold-process limit preserved? | PASS bounded: no provenance/raw-history/hot conversion/lease recovery/forced restart. Future device evidence requires genuinely new process on complete cutover build; none executed. |
| Q54 | Do all24 integration test bodies map to actual obligations? | PASS bounded: exactly24 actual source @Test declarations and every body read/mapped below. Source count is not separately reported CI execution count. |
| Q55 | Is production singleton cleanup lawful without reset? | PASS bounded: production singleton read only, PRISTINE preconditions, actual destroy/release, no reset/reflection state write. Partial cleanup failure remains explicit test failure, not universal restoration guarantee. |
| Q56 | Were six failed CI histories preserved accurately? | YES — all six failed runs/jobs, exact heads/attempt1, actual failure classes/locations, artifact0 and six corrective patches are preserved in §7; masking/cascade/root-cause hypotheses remain hypotheses. |
| Q57 | Did test corrections avoid production changes/coverage weakening? | YES — all six corrections are test-only, production0, no skip or authority mocking; authorized process-schedule/UI-fixture changes preserve shell/custody protections, and all unrelated old D311 bytes remain exact. |
| Q58 | Does final unfiltered CI pass? | PASS: actual main/test compile, unfiltered :app:testDebugUnitTest BUILD SUCCESSFUL (2m40s), assembleDebug BUILD SUCCESSFUL (29s), upload SUCCESS. |
| Q59 | Does the UI network error change authoritative completion state? | NO — UI stream error changes no authoritative repository completion state. |
| Q60 | Can D316-C1 be CLOSED bounded after D317? | YES — A / PASS bounded; D316-C1 CLOSED bounded after D317, production activation NO. |

## 10. Verdict limits, preservation and publication contract

Exactly one verdict: **A — PASS bounded**. Concrete production defect NO within the audited frozen domain; mixed-authority reachable path NO; regression weakening NO; D316-R1 migration compliance PASS; first production commit atomic; final reachability Group1-correct; integration evidence bounded; failed histories retained; final CI/artifact valid. **D316-C1 CLOSED bounded after D317.**

This does not establish real device/vendor behavior, physical OS cleanup, universal fatal/framework/logging transaction guarantees, new vendor cadence contract, synthetic replay authorization, hot conversion, production readiness or map attachment. Group1 is product-live ownership/lifecycle/init composition; exact process L may be established while canvas remains empty and Group2 false-gated. H activation/current L/SDK success is not map readiness. D293/D296 remain closed but uncalled. No postcommit presenter exists.

D317 source/test/config/Manifest/Gradle/policy/workflow edits0; new tests/build/CI/rerun/device/vendor/artifact download/AWS/provider/secret/external research/contact0. No login/recipient selection/browser submission/vendor send. D301/D266 and frozen prerequisite documents are not modified.

Preserved project states:
- Development v1.6 ACTIVE
- GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE
- D316-C1 CLOSED bounded after D317; A — PASS bounded
- D316-R1 reconciliation authoritative
- D315 readiness A authoritative
- D313 CLOSED bounded after D314
- historical D311 CLOSED bounded after D312
- D310 atomic boundary authoritative
- D309 Policy A authoritative
- D307 CLOSED bounded after D308
- D304 CLOSED bounded after D305
- D306 A
- D303 A-only
- D302 NO SEND
- D301 DRAFT ONLY / NOT SENT; response table NOT RECEIVED; future interpretation matrix NO ROW SELECTED
- D300 verdict D preserved; authoritative vendor cadence contract unavailable; vendor cadence UNKNOWN
- synthetic replay UNAPPROVED
- D299 safety contract frozen
- D298 logical contract frozen
- D296 CLOSED bounded after D297
- D293 CLOSED bounded after D294
- D290 CLOSED after D291
- D287 CLOSED after D288
- INIT D252 READY bounded
- D267/D269/D270 PASS bounded
- NEW BLOCKED
- D266 separate / DEFERRED BY USER / NOT SENT; no modification/contact/reactivation/merge
- D264 STILL UNRESOLVED
- D265 UNRESOLVED
- Fuel OFF
- planning_dispatch=false
- production C UNKNOWN_BASELINE
- once/no-reuse NOT ENFORCED
- global writer mediation OPEN
- G6-ACTIVE OPEN
- G6-EXEC OPEN
- real-call authorization NO
- production activation NO
- active reinit NOT AUTHORIZED

Publication is restricted to this new audit and additive prefixes after existing H1 of CURRENT_HANDOFF, TEST_STATUS and Fuel evidence contract, preserving every historical byte. Commit message includes [skip ci]; sole parent must be starting current main `89b8c49876e529de8651dfcddac099251343f57d`, base tree `8fc28ae43e8e0bec482cd2b0b6e2d4dafb64d3bd`. Post-push verification must establish final remote main/sole parent/tree/ahead1/behind0/docs4-only/deletion0/nondoc0, exact four readbacks/inverse prefix equality, and unchanged D316-C1 source/tests/provenance, D316-R1/D316/D315/D314/D313/D312/D311 historical docs and D301/D266. Final SHA/tree are reported in the verified publication closeout; this document does not contain its own circular commit identity.

## NEXT EXACT TASK

**D318 — GPT-6.1 Sol / High — POST-GROUP1 EXACT-L GENUINE-RESUME → D293 PHYSICAL ATTACHMENT ELIGIBILITY / POSTCOMMIT MAP PRESENTATION / READINESS AUTHORITY — FINAL GROUP3 DEPENDENCY / PLACEMENT DESIGN AUDIT ONLY**

Status: NOT STARTED. Exactly one successor. No implementation, map activation, vendor research/contact, execution, synthetic catch-up or production activation is authorized by this closeout.

Actual post-Group1 evidence supports this earliest Group3 dependency; no narrower outstanding Group1 prerequisite was found. Design must reconcile exact-L genuine post-init RESUME with existing D293 attachment eligibility, postcommit presentation and readiness authority before any live physical map path. Compare current-A genuine reentry after late init, inline init completion during bootstrap RESUME, surviving return and fresh valid attachment-entry placement outside D304. Audit D293 accepted r/g terminal custody, whether a new map entry or a separately reviewed future genuine-event strategy is needed, fresh record/t/raw/canvas/H/L/negative-event custody, healthy-retained skip and residue/debt refusal. Readiness and Group2 consumers must not infer support from Boolean/current L/D293 ATTACHED alone. Preserve D303 A-only genuine-event restriction and all existing safety/global gates; do not fabricate vendor support.

STOP.
