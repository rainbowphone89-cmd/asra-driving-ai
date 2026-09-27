# D201 — Dormant exact current-BOUND observation query provenance

Date: 2026-09-27 KST.

## 1. Scope and immutable source

Input remote main matched `ffceb9cabb20ed32aad73990097ac4ac9a5b98bf` before scoped reads and again before writing.
[D200](PHASE_5_G6_D200_POST_CUSTODY_WEAK_EXACT_A_HOSTINGRESS_SIX_INTERFACE_PROXY_DESIGN_AUDIT.md) §1A is the implementation contract.
Implementation commit: `fc35ba9cb23c2cc69e909019b49fe76c1c518fe9`.
Its exact two-file diff adds 16 lines to ActiveGuidanceSnapshot.kt and the new 14-test LegacyGuidanceBoundObservationIdentityTest.kt. No existing line is deleted.
The untruncated input tree has no AGENTS.md.

Initial reads: current handoff prefix, D200, O's LaunchBinding/state/query/mutation/counter-loss sections and existing O tests.
Additional focused reads: F's existing fake test fixture; H checkBoundTrip implementation and identity tests; V's existing fixture; E delivery/end methods; workflow and current authoritative closeout prefixes.
Historical handoff bodies were retained as opaque content for prefix insertion, not re-audited. No historical-plan sweep.

## 2. Production proof

`@Synchronized internal fun matchesCurrentBoundLaunch(generation: Long, tripReference: Any): Boolean`
reads only O's own fields under its existing monitor. Nonnull boundGuidance is captured once; the return conjunction is !liveCounterExhausted, continuity==BOUND, guidanceStartObserved, pendingLaunch==null, exact generation and tripReference===supplied reference.

There is no assignment to owner state, called helper, function-valued field invocation, SDK getter/callback, H/C/E/L/V access, raw result, new field/token/ledger/history or O-to-H lock edge. Reference comparison cannot dispatch Any.equals/hashCode/toString. All existing O mutation/query/counter/lifecycle semantics are byte-identical. A source comparison removing only the new method/comment reproduces the input source exactly.

The Boolean is a current local snapshot, not host authority or a future effect permit. The future consumer must use original H/checkBoundTrip/claim/root/A/O and exact trip. H -> O remains the permitted nesting; future ingress must reject inherited exact O monitor before acquiring H. No location/route/planning readiness or depth-zero requirement is added. Actual product consumers remain absent.

## 3. D200 Q1–Q10 evidence map

The following are 14 deterministic @Test methods with multiple independently asserted cases, not 14 claims of physical SDK coverage.

| Requirement | Focused executed-test mapping and source limits |
| --- | --- |
| Q1 | unboundManifestAndTripBoundPendingAreFalse: UNBOUND, manifest-only PENDING and trip-bound PENDING all false; existing pending query remains true in the last case. |
| Q2 | successfulRealFirstAssociationMatchesWithoutPlanningReadiness: real F/C/E/H/O association yields HISTORY_COMMITTED; exact local and H-composed query true, pending query false, start reader called once. No route/location/planning lease or complete route configuration is supplied. |
| Q3 | exactReferenceOnlyAndWrongGenerationNeverInvokeEquals: same raw reference true; foreign reference, equals-looking reference, next/negative generation false; equals counters zero, hash/render trap methods never invoked. |
| Q4 | routeProgressAndLocationInvalidationsPreserveBoundInsideLiveScopes: live entry, route update, progress, location and failed-location-copy invalidation preserve BOUND; nested scopes balance. A true bound query does not override completeLocationCopyEvent(false) or authorize forwarding. |
| Q5 | endLifecycleReinitAndContradictoryStartRejectOldPair; failedPendingAssociationAndFailedLaunchNeverBecomeBound; newLaunchRejectsOldPairAndOnlyNewExactPairCanMatch: end/pause/reinit/contradiction/failed pending/new launch false; new valid exact pair true while old generation/trip and mixed pairs remain false. Original H composition still false after O-only replacement. |
| Q6 | everyRequiredCounterExhaustionRejectsInsideBalancedLiveScope: event, route, progress and observation counters independently reach terminal loss through unchanged real mutations. Query is true before loss and false inside/after the balanced scope; a later launch cannot overcome sticky exhaustion. Existing test seed is used only before scope entry. |
| Q7 | repeatedTrueAndFalseReadsLeaveEveryOwnerFieldAndHistoryUnchanged: 100 rounds of true and false reads both outside/inside live scope; reflection compares all instance fields (primitive values/reference identity), retired-list item identity/size, C/E diagnostics, depth and reader/clock counts. Source proves no nested mutation; this is not a concurrent stress test. |
| Q8 | wrongProcessHostOwnerRootOrClaimCannotExploitTrueLocalQuery: two actually BOUND O instances share the scalar launch number; wrong process, raw host, O, root, claim and H fail before predicate count increments. H-only claim supersession rejects the old claim even while its local O query stays true. Correct composition is a positive control. |
| Q9 | controlledRouteAndProgressLossStopsNextEffectWithOtherCoresEligible: two deterministic sequential models use real O/F/C/E/H/L/V. Healthy delivery first increments fake effect to1. Separate route/progress exhaustion then returns Unit while H/L/V and C start history / E delivery claim still admit; exact O query denies, model revokes E and detaches, effect remains1 and mutation returns2. Repeated delivery adds neither mutation nor effect. This is a test-local gate, not implemented HostIngress, physical slots or Android effects; C marker/raw pairing remains trusted fixture input, not P custody proof. |
| Q10 | queryHasBooleanSynchronizedSignatureAndNoCallbackParameter verifies primitive Boolean, JVM synchronized and exactly Long/Any parameters. Production diff proves no external calls, raw return, O->H edge, added storage or product caller. Every behavioral test uses real O. Real SDK/proxy/Android integration is unimplemented and untested. |

Additional defensive evidence: eachDefensiveFieldGuardRejectsSyntheticInconsistentState independently injects exhausted=true, start=false, nonnull pending, null bound and UNBOUND continuity into an otherwise valid fixture. Each denies; restoration recovers the control. These are explicitly synthetic inconsistent states, not claimed reachable schedules.

Terminal exception: authorizedTerminalClosureUsesEndClaimAfterItsOwnObservationEnd validates BOUND before real E end claim; O.onGuidanceEnded makes the query false, while exact H/L/V and E.endEffectsStillCurrent still permit one fake closure. Ordinary delivery is denied. Future terminal closure must not incorrectly re-require BOUND after its own authorized end.

## 4. Exact-head execution evidence

**Implementation PASS bounded; D200 Q1–Q10 CLOSED within the test/source envelope above.**
Exact-head [CI run36306013363](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36306013363), job108582714934, checked out `fc35ba9cb23c2cc69e909019b49fe76c1c518fe9` (verified checkout log and run.head_sha).
- Model contracts:479 tests,479 PASS,0 FAIL.
- Android full unit contracts, including the new focused test file: PASS (`:app:compileDebugUnitTestKotlin`, `:app:testDebugUnitTest`; BUILD SUCCESSFUL).
- Debug build: PASS (BUILD SUCCESSFUL).
- Upload debug APK: FAIL. Exact error: `Failed to CreateArtifact: Artifact storage quota has been hit. Unable to upload any new artifacts.`
- Overall completed workflow: **FAILURE**, not PASS. All other executed steps succeeded; post-node cleanup was skipped. Only the existing artifact quota blocked workflow success.
One implementation commit / one CI run; no corrective commit or rerun needed. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Local focused/full unit/build NOT RUN: no local kotlinc/Gradle/Android build environment was available. GitHub's existing workflow supplies the actual Kotlin compilation/full unit execution; no workflow/quota configuration or artifact deletion was performed. No separate device test, provider call, SDK activation or installed APK evidence is claimed.

Focused file:14 @Test. Existing O file:24 unchanged. Inventory arithmetic from D200's inherited 753 Android /708 relevant /45 unrelated Fuel plus14 yields767/722/45; this is inherited-base arithmetic, not a new whole-repository test-source census. Other inherited core counts remain unchanged. The Q matrix is not an @Test count.

## 5. Closeout, authority and single successor

Closeout changes exactly this provenance plus new prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical text, D200 audit, MASTER/PHASE PLAN/DECISIONS remain unchanged. Documentation-only closeout uses [skip ci]; implementation/test blobs stay exactly those validated at the implementation SHA above.

The only new production member is dormant. MainActivity/KNApplication, existing O mutations, P/C/E/F/H/L/V, HostIngress/WeakIngress/slots/proxy, product wiring and workflow are unchanged.
New query product callers0. Other inventories are inherited from D200, not freshly rescanned: raw callbacks17/setters6/INIT1/NEW1; Prepared/C/E/F/V callers0, Holder/Support0/0, HostIngress/proxy0/0.
Ownership UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; planning_dispatch=false; Fuel OFF; version0.5.21/code50.
No AWS/secrets/provider/quota/version changes.

**Exactly one NEXT EXACT TASK: DORMANT WEAK EXACT-A HOSTINGRESS / SIX-SLOT CORE IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**
Use D200 §§2–11's already frozen downstream contract and this query. Limit production additions to LegacyGuidanceHostIngress.kt and LegacyGuidanceDelegateSlots.kt plus their two deterministic fake test files and required closeout docs. Preserve actual P.AssembledEvidence/same-call candidate custody, exact original-A port, weak boundary, first-start/ordinary/end/voice distinctions, six-slot identity cleanup and the Q9 continuity veto. D200's82 downstream cases remain requirements, not executed evidence. No actual Kakao six-interface proxy/Android adapter, MainActivity/KNApplication/product wiring, SDK entry, clean issuer/FREE integration, Fuel/B/planning/provider or existing-core mutation changes. Selected only; not started. STOP.
