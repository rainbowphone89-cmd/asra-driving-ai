# D246 — Post-D245 exact-PREPARED ownership Attempt/Identity match core independent audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: independent source/test/inherited-CI audit and documentation only. Source0, test0, Gradle0, test/build execution0, CI rerun0, vendor execution0.

## Decision and immutable inputs

**Verdict A; residual D245 blocker NO bounded.** D245 implements D244's exact minimum SDK-free, read-only, current-PREPARED ownership primitive. D244 section 3's missing C-owned locked predicate is now closed. Re-reading D244 sections 4–8 reveals no new smaller prerequisite for the already-designed parked HI freshness boundary. That future implementation is selected only; it is not started here.

- D244 input: `6e07b51a9d17c6500694b48bbdeb66ab66b21de2`.
- D245 implementation: `eb46482aaec3dc1ecd98f3a5638098719b69502c`.
- D245 closeout / verified starting remote main: `6c4766249618d8282cf8c1acd6aa2cafd1e5e8e4`.
- Inherited exact-head [run 36398661793 / job 108851013076](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36398661793/job/108851013076), attempt 1.

Read order: current handoff; D245 provenance; D244 prerequisite and future-boundary contract; pinned compares; full C source and all 61 test bodies/assertions; pinned baseline C/test and existing CI logs. A machine-only search of all 47 current src/main text files established method inventory; HI/MainActivity were not reread in full. Only HI's phase declaration was additionally inspected.

## Scope and direct preservation

D244→D245 compare contains exactly:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOwnership.kt`: +12/−0.
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOwnershipTest.kt`: +173/−0.

D245 implementation→closeout contains exactly ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md and D245 provenance. MainActivity, HI, E/F/H/O, custody, Gradle and KNApplication unchanged.

Direct function-body extraction/comparison against the pinned old test file: old46, exact-preserved46, modified0, removed0, new15, final61. The old file's pre-closing-brace prefix is also unchanged. Removing only the new comment/method block from current C reproduces the entire pinned old C source byte-for-byte. Thus enter, matchesConsumedAttempt, seal, disarm, cleanupSucceeded, cleanupFailed, observe, loseHost, invalidateLineage and classifyDelivery are preserved directly, not inferred from passing CI.

## API, lock and authority

Exact sole signature:
```kotlin
internal fun matchesPreparedAttempt(
    attempt: Attempt,
    identity: Identity,
): Boolean
```

Its entire Boolean predicate runs in the existing `synchronized(lock)`:
```kotlin
prepared(attempt) &&
    !attempt.disarmed &&
    attempt.sealedIdentity != null &&
    matches(attempt, identity) &&
    same(attempt.sealedIdentity!!, identity)
```

No overload/default/nullable argument/callback; no @Synchronized instance monitor, new lock or Atomic. prepared requires phase PREPARED, current === attempt and attempt.belongsTo(this). No weaker duplicated current check. Host/lineage loss disarms exact PREPARED attempts; supported cleanupFailed requires disarm first, so the same guard denies them.

matches authenticates mode, exact root/lineage/host/view references, and correct realm/role for claim/guidance/trip/delegateEpoch. same compares mode and all eight marker references. Identity wrapper identity is not authority; Marker.equals deliberately permits equal-looking same-role markers, which cannot pass reference matching.

No state writes, mutating calls, new state/cache/counter/history/stamp/token/lease. All phase/current/sealedIdentity/disarmed/cleanupFailed/reuseConsumed/startObserved/hostLost/lineageInvalid/normalReturn/ambiguousThrow fields remain untouched. Source comment explicitly describes a momentary C-local observation and denies lease/reservation/vendor permission. Cases60/61 demonstrate ordered invalidation after a successful read; they do not establish cross-core atomic freshness.

## New test body/assertion audit

| Case | Verified assertions and qualification |
| --- | --- |
| case47ExactSealedPreparedReadIsRepeatableAndNonmutating | Sealed exact PREPARED; two true reads; complete inspect equality. |
| case48PreparedMatchAcceptsDistinctWrapperWithExactMarkers | Different Identity wrapper asserted with assertNotSame; identical marker tuple returns true. |
| case49UnsealedReadDoesNotPreventLaterSeal | Unsealed PREPARED false; legitimate seal true; subsequent read true. |
| case50DisarmHostLossAndLineageLossDenyPreparedMatch | Fresh fixture for disarm, loseHost, invalidateLineage; initial true, transition true, read false, enter false. |
| case51FailedCleanupDeniesPreparedMatch | Exact disarm then cleanupFailed true; query false, phase PREPARED, reuseConsumed false. Supported cleanupFailed requires disarmed; that guard is the primary denial. |
| case52FreeRetiredAttemptIsDenied | Exact disarm and successful cleanup; FREE and retired old query false. |
| case53OldAttemptCannotMatchNewPreparedOwner | A sealed→disarm→cleanupSucceeded; B sealed with same fixture markers. Global PREPARED/undisarmed describes B; A false and B true. Core ownership distinction, not an executed HI retained-endpoint scenario. |
| case54PreparedAndConsumedQueriesAreDistinct | Before entry prepared true/consumed false; entry true; afterward prepared false/consumed true, reuseConsumed true. |
| case55ForeignRealmAttemptAndIdentityAreDenied | Foreign Attempt/Identity and same Attempt with foreign tuple denied; both realms' complete diagnostics unchanged. |
| case56UnknownProductionBaselineDeniesForeignTestAttempt | dormantProduction remains UNKNOWN_BASELINE; foreign clean-test attempt false; production diagnostics unchanged. Foreignness and unknown baseline coexist; not isolated proof of only one guard. |
| case57EveryWrongTupleDimensionIsDeniedWithoutMutation | Nine wrong inputs: mode, root, claim, lineage, guidance, trip, host, view, epoch. Each false; diagnostics unchanged; exact tuple remains true. |
| case58EqualLookingMarkerCannotImpersonateExactTuple | Same-realm/same-role distinct TRIP marker asserted equal but not same; impostor false, exact tuple true. |
| case59RepeatedReadDoesNotReserveOrConsumeEntry | Five true reads preserve diagnostics; exact entry succeeds once, second entry false. |
| case60ReadThenDisarmMakesEarlierTrueStale | Read true→disarm true→read false; Boolean did not prevent revocation. |
| case61ReadThenEnterDoesNotReserveAnotherState | Read true→enter true→prepared false→consumed true; no extra reservation state. |

All fifteen bodies were read. Cases47/55/56/57/59 compare complete Diagnostic values; source additionally proves absence of hidden writes. Case49's successful later seal and case59's one-shot entry support no interference. Case50's three subcases use fresh fixtures. No new sleep or timing race.

61 is the source @Test count. The inherited log does not separately enumerate a 61-test class total; do not relabel 61 as a separately logged class execution count.

## Production inventory and no integration

Pinned current src/main scan (47 text files, zero fetch failures) finds matchesPreparedAttempt exactly once: its C definition. Production callers outside definition0; tests are its callers. No Android/Kakao imports or types added to C.

HI phase remains INSTALL, ARM, FIRST, DELIVERY, TERMINAL; no parked PRE_ENTRY phase or freshness wiring. Existing DetachReason.PRE_ENTRY_FAILURE and unrelated LegacySdkInitMediationSupport.AdmissionPhase.PRE_ENTRY occurrences predate D245 and are not HI parked freshness integration. RawCapsule export added0. Exact source delta adds no ownership.enter/initWithGuidance/guideNewDestinations/claimFirstStart call site, vendor operation or FIRST integration.

## Independently checked inherited CI

Run/job API reports exact head `eb46482aaec3dc1ecd98f3a5638098719b69502c`, attempt1, completed/failure. Log confirms exact SHA fetch and checkout:
- Model: tests479, pass479, fail0.
- compileDebugKotlin, compileDebugUnitTestKotlin, testDebugUnitTest: successful unit build.
- assembleDebug: BUILD SUCCESSFUL.
- Upload debug APK: Failed to CreateArtifact; artifact storage quota hit.
- Required test/build steps succeed; overall workflow FAILURE from upload quota.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.** Evidence inherited and independently read; no CI rerun or new test/build execution.

## Limits, preserved closures and future scope

This closes only D244's exact-PREPARED C prerequisite. It does not prove HI parked raw freshness, combined H/O freshness, D242 snapshot integration into H's predicate, raw guidance/view/trip borrowing, proxy recovery, six-slot physical cleanup, C.enter integration, vendor INIT/NEW, FIRST, physical lifecycle cleanup, clean production baseline or any process-wide freshness lease.

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. Their custody/MainActivity files are unchanged. D239/D240/D242/D243 remain CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged; G6-ACTIVE OPEN / G6-EXEC OPEN; real-call authorization NO.

Return to D244's already-designed HI boundary only: same-invocation freshness, original private capsule/pair, exact C/E/H→O/L/V and parent bracketing, no raw export and no producer-scope dependency. D242 metadata copy belongs inside the fixed deterministic H→O predicate with Applied(true) qualification and later rechecks. A thrown H predicate can retire the claim. No FreshToken/PreEntryLease/process-wide reservation. Installed-proxy recovery, six-slot physical cleanup, C.enter, vendor INIT/NEW and FIRST must not be bundled.

Exactly one NEXT EXACT TASK: **DORMANT ARMED/PREPARED ENDPOINT PRE-ENTRY RAW FRESHNESS BOUNDARY IMPLEMENTATION + DETERMINISTIC TESTS ONLY**.

D246 changes only this audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, docs-only [skip ci]. Publication is guarded by expected main and followed by remote-main verification. Selected next task is not executed. STOP.
