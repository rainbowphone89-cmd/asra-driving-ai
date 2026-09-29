# D282 — Dormant original-A SDK-init presentation interval custody core provenance

## Scope and precondition

- Starting remote `main`: `a5d65b97b196c66a806acc10555f7e7463732e84`. Comparison from D280 `d7cc83c4b0b035b5ee5d08cdf00fef5bafa98999`: ahead 1, behind 0, exactly four documentation files, no source/test/Gradle/Manifest/workflow change.
- Implementation commit: `d6964ea8dbce06bbae331ffd33cd0b144d0982f8`, parent is the starting main. It adds exactly `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitPresentationCustody.kt` and `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkInitPresentationCustodyTest.kt`. Existing core files, MainActivity and KNApplication were unchanged.
- This is a dormant, JVM-only local freshness core for the fixed original A association. No product caller, SDK call, Android lifecycle hookup, vendor/device execution or production activation was added.

## Exact ownership and behavior

`internal class LegacySdkInitPresentationCustody` is final with a private constructor and trusted factory `bindOriginal(custody: LegacyActivityHostCustody, originalHost: Any, originalOwner: Any): LegacySdkInitPresentationCustody`. The trusted original-A caller must establish the supplied association; this class does not authenticate the factory arguments against the custody's weak slots. Its five instance fields are exactly the fixed custody, weak original host, weak original owner, one monitor and nullable current Attempt. The opaque final `Attempt` contains only its issuing presentation custody reference and has a private constructor; no scalar counter can wrap or be reused. No strong host/O field, request/result/token/error lineage, collection, registry, callback, notifier, queue or scheduler is retained.

`begin()` issues a fresh identity and replaces its predecessor only when both weak originals remain available; if either is gone it clears the current interval and returns null. `matches(attempt, expectedCustody, originalHost, originalOwner)` is a pure, repeatable, synchronized reference-identity snapshot requiring the exact issuing custody, current attempt, fixed F, host and O. It does not consume delivery. `retireExact(attempt)` clears only the current exact identity; a delayed old failure cannot retire the successor. `invalidateOriginalInterval()` clears only the current local interval; a later fresh begin is allowed, with no permanent destroyed-state mirror. No H operation, L operation, P/S operation, O mutation or V operation occurs inside this new core. SDK and Android dependencies: zero. Process authority stays with unchanged process custody, mediation and settlement. Real Activity freshness, main lane, lifecycle permission, process L/H currentness and once-delivery remain separate external gates.

## Deterministic evidence

Nine `@Test` methods cover all 17 obligations:

| Matrix | Test evidence |
| --- | --- |
| T1, T2, T16 | `fixedOriginalCustodyAndRepeatedFreshnessDoNotTouchHostOrLineage`: fixed F/X/H relation, fresh exact match twice, unchanged H/L inspection. |
| T3, T8, T15 | `secondBeginSupersedesFirstAndStaleFailureCannotRetireSuccessor`: second begin stales first; old retire false; new remains true, exact retire true, second retire false. Delayed R1 is modeled as stale local presentation only, without invented vendor outcome. |
| T4, T5, T6 | `wrongCustodyHostAndOwnerRefuseWithoutChangingRightfulInterval`: foreign F, host and O each fail; rightful identity remains valid. |
| T7, T13 | `twoActivitiesShareProcessButNeverRetargetOriginalPresentation`: A/B share X/L/ProcessOwner while F generations and local attempts differ; cross-match/cross-retire fail. |
| T9, T10 | `lifecycleInvalidationCannotReviveOldIntervalEvenWithSameHostGeneration`: invalidation true then false; original stays stale; fresh begin succeeds on the same H. This simulates local invalidation, not Android lifecycle execution. |
| T11 | `clearedWeakHostRefMakesOldTokenStaleAndNewBeginUnavailable`: test reflection clears weak host deterministically, with no GC wait or production hook. |
| T12 | `clearedWeakOwnerRefMakesOldTokenStaleAndNewBeginUnavailable`: corresponding weak O loss. |
| T14 | `processSuccessSurvivesLocalPresentationInvalidation`: unchanged `LegacySdkInitMediationSupport` and `LegacySdkInitInvocationSettlement` stage success through CompletionPort then recordReturned, publishing current L after local presentation invalidation; old local match remains false. No vendor call. |
| T17 | `exactAttemptAndCustodyHaveOnlyBoundedWeakLocalState`: reflection verifies final/private shape and five bounded fields plus issuer-only Attempt; 50 begin/retire cycles leave no local interval or process lineage. |

## CI and limits

Android Foundation push run [36614424085](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36614424085), job `109563681581`, attempt 1, checkout/head `d6964ea8dbce06bbae331ffd33cd0b144d0982f8`: model interpreter 479/479 PASS; unfiltered `:app:testDebugUnitTest` PASS including this nine-test class and related existing core tests; `:app:compileDebugKotlin` and `:app:compileDebugUnitTestKotlin` executed successfully; `:app:assembleDebug` PASS. Focused local Gradle/test run was unavailable because this workspace has no Kotlin/Gradle toolchain; no separately filtered CI test command was run. Artifact upload FAILED with `Failed to CreateArtifact: Artifact storage quota has been hit. Unable to upload any new artifacts. Usage is recalculated every 6-12 hours.` Workflow overall FAILURE solely at the upload step. No quota rerun. Vendor/device execution: zero.

## Product inventory and preserved decisions

New product caller count is zero for presentation custody, F/X/H, L holder, P/S, V, startup issuer and enterInit. Existing raw `KNSDK.initialize` count 1, direct delegate assignments 6, INIT 1, NEW 1, direct `startWithTrip`/`startWithoutTrip` 0/0 remain unchanged. No real-call authorization or active reinitialization.

D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded; INIT D252 READY bounded plus D267/D269 and D270 PASS bounded; NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; `planning_dispatch=false`; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE and G6-EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

## Next exact task

**GPT-6 Astra / Medium — POST-D282 DORMANT ORIGINAL-A SDK-INIT PRESENTATION INTERVAL CUSTODY CORE INDEPENDENT AUDIT ONLY.** Status: NOT STARTED. No additional successor task is authorized by this closeout.
