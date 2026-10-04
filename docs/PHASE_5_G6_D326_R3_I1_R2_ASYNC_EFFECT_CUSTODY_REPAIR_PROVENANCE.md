# D326-R3-I1-R2 — Async effect custody repair provenance

**PASS bounded — source, deterministic regressions and normal exact-head CI. Independent re-audit NOT STARTED. Physical product regression PASS remains NO; production activation NO.**

## Exact base, scope and publication

- Starting remote main: `c57238808b61f699046a0c75fa3a8e6e055c450b`, tree `20f04257f079eb01bf5a2b12296ee0e134dd4519`; I1 implementation `5bdb45555c7683cccde44d73769fed5b9c68683a` retained.
- Supplied I2 verdict B / concrete implementation defect / repository mutation0 is the authoritative repair input. Its two exact defect boundaries, newest handoff, I1 provenance and relevant current source/tests were read; no broad source audit or I1 implementation restart.
- ONE repair commit: `25bf482d7901fc619adb312e48971c010cba3235`, tree `63be34fbec5203f9fd23ece82cf18b2271fbdae9`, sole parent starting main. Message: `fix: close current-location async effect custody gaps`; no skip-ci.
- Main still matched immediately before publication. Non-force fast-forward and exact commit/tree/parent readback PASS; compare ahead1/behind0/commit1, only the two files below.
- Repository AGENTS.md absent. Cached Android source/config/test copies were verified against every exact base Git blob before use; no unverified cached source was used.

| Scope | Exact repository path | Repair blob | Diff |
|---|---|---|---|
| Source | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` | `708e862075519e609dd351db1f00ee7a2e2f7873` | +18/-7 |
| Test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/CurrentLocationMapBootstrapIntegrationTest.kt` | `1123aad6432894dcc81d00f98fcb78b56ddb45c6` | +122/-1 |

No additional I1 helper needed modification. D313 canonical vendor init semantics, D319 lifecycle authority, D293 body, D322 onResume order, location provider policy, map attach graph, guidance authority, workflow, Gradle and Manifest are unchanged. This is the requested repair, not an independent audit verdict.

## Defect 1 — error UI setter reentrancy

The Current Location error route now owns its bounded rendering instead of calling unscoped showError. It verifies the captured exact action before statusView.text, checks again before locationView.text and refuses later effects if either setter reenters/supersedes the action. It also checks before interaction updates. Unrelated showError callers retain their existing behavior.

The actual request error closure is exercised with a spied first setter that applies the old status, creates a successor through actual production action preparation and gives that successor its own status/location. Exact permitted effect order is old status1 -> successor status1 -> successor location1; old location setter0. Successor action and UI survive. A still-current error separately writes both text setters exactly once in order.

## Defect 2 — canonical lineage before provider dispatch

CurrentLocationSearch captures val holder and val lineage at request creation, alongside exact generation/search revision/draft/location/query. These are the original opaque process identities; they are not Android/host objects and are not reconstructed from scalar values.

Immediately before transport.search, the worker checks synchronized join.matches(generation), the original's two volatile search/draft identities and synchronized holder.matchesCurrent(originalLineage). The last check includes exact holder ownership/current lineage, no outstanding request and no revocation. No Android/UI/lifecycle getter or mutable action field is dereferenced by this dispatch gate. Refusal exits the worker without a provider call or synthetic empty result delivery. No sleep, queue wait, generic readiness Boolean or call-and-discard was added.

Result delivery independently checks its original holder/lineage/action/location/revision/draft and current controls. A result queued BEFORE the contradiction cancellation still refuses delivery when canonical lineage has already been revoked.

## Deterministic actual-composition regressions

All methods are in CurrentLocationMapBootstrapIntegrationTest.kt. Existing MainActivity button/coordinator/canonical evaluator/settlement/main queue are composed; OS/vendor/provider effects are fixtures. A captured actual Thread Runnable with verified start1 gives a deterministic dispatch boundary; no physical/provider execution is implied.

| Boundary | New test method | Assertion |
|---|---|---|
| R3-T06 | R3T06ErrorFirstSetterReentryCannotWriteOldMessageIntoSuccessor | Exact three-effect order; stale error location0; successor UI retained |
| R3-T06 | R3T06CurrentErrorWritesEachSetterExactlyOnceInOrder | Current error status1/location1, exact order |
| R3-T18/T19 | R3T19RevokedLineageBlocksProviderBeforeQueuedActionCancellation | Actual contradiction; main cancellation not drained; generation/revision/draft still current; provider0 |
| R3-T18 | R3T18CurrentLineageDispatchesExactlyOneProviderCallAndDelivers | Provider1; candidate delivery1 |
| R3-T18 | R3T18StaleGenerationBlocksProviderDispatch | Denied action generation -> provider0 |
| R3-T18 | R3T18StaleSearchRevisionBlocksProviderDispatch | Changed exact search revision -> provider0 |
| R3-T18 | R3T18StaleDraftBlocksProviderDispatch | Changed exact draft identity -> provider0 |
| R3-T19 | R3T19ResultDeliveryRechecksLineageAfterAuthorizedDispatch | Provider1 while authorized; subsequently revoked lineage denies queued result before cancellation |

The pre-existing direct CurrentLocationSearch fixture was updated only to supply the two newly required original authority tokens. No assertion was removed, weakened, ignored or disabled.

## Reproduction and local validation

New eight tests first passed. To prove sensitivity, ONLY the two custody fixes were temporarily inverted, retaining the immutable snapshot/constructor shape for fixture compatibility. The two reproduction tests then failed for the exact defects: error order gained an extra location:OLD REQUEST ERROR; revoked-lineage provider expected0/actual1. Log and XML preserved. The repaired source was restored before all subsequent validation and publication; no vulnerable source was committed.

JDK17.0.20.1+1 / Gradle9.5.0 / Android SDK36. Normal repository tasks with --offline against verified existing dependency cache; local Mockito uses the existing Byte Buddy JVM agent. No tracked runtime/build configuration change, init-script bypass or full-suite filter.

| Gate | Evidence | Result |
|---|---|---|
| New regression filters | focused-repair-01.log/XML | 8 PASS; failure0/error0/skip0 |
| Vulnerable-flow reproduction, two inverse edits | defect-reproduction-baseline.log/XML | Expected2 failures: exact old write/provider escape |
| Focused I1 | CurrentLocationMapBootstrap*, LegacySdkInitCompletionNotificationsTest, DeviceLocationControllerRequestCustodyTest; focused-i1-regression.log/XML | 54 PASS; failure0/error0/skip0 |
| Affected I1 | AtomicOriginalAGroup*, DormantCanonicalSdkInitAdapterTest, LegacySdkInit*, LegacySdkLineageHolderTest, DormantOriginalAGroup3*, DormantPhysicalViewInstallAdapterTest, DormantNativeGenuineLifecycleEffectAdapterTest; affected-i1-regression.log/XML | 266 PASS; failure0/error0/skip0 |
| Full unit | Unfiltered :app:testDebugUnitTest; android-full-unit.log/XML | 1433 tests/60 classes PASS; failure0/error0/skip0 |
| Debug assemble | :app:assembleDebug; android-assemble.log | PASS |

All local logs and XML, including the intentionally failed vulnerable-flow run, are retained in this task's work cache. Log SHA256:

| Log | SHA256 |
|---|---|
| focused-repair-01.log | ee7ad1b1f2c16073483c612f5f64e58dd93a0d3581f81de1e5975a24f9cd78f6 |
| defect-reproduction-baseline.log | c11e99454d564aec45c141bbe4e609317d396ee23280862cebcff4bd4994f7d2 |
| focused-i1-regression.log | 2b3dac587fe84914ab46196e844a53b4f86cce0186c65217bd9bb6e775119973 |
| affected-i1-regression.log | b4f8440d97dac0333b5914d74fbb8b16b65476e24f7be04baa9023e84abb6d37 |
| android-full-unit.log | e916de6869d6403535f2b14f065ff7f5433a9b2d93f2b93173dcc3ff7df0265d |
| android-assemble.log | 95470bc5bfd5f54b12260268173a8f2b84fdd33c712d20dbbd647f5c06030638 |

## Normal exact-head CI and closeout

[Android Foundation run37209318499](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37209318499), [build job111457069722](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37209318499/job/111457069722), push event, attempt1, exact head `25bf482d7901fc619adb312e48971c010cba3235`: run/job completed-success. Normal Android unit contracts PASS; Build debug APK PASS; required Upload debug APK PASS. Artifact 11306081131, ASRA-debug-v0.5.21, exact workflow head matched. CI reruns0; workflow/Gradle/assertion bypass0. No APK download/provenance/install or physical execution.

After CI PASS, exactly this new provenance and additive prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md form ONE docs4 [skip ci] closeout, with repair head as sole parent. Existing suffixes are byte-identical. Final closeout SHA/main is reported externally in the final task report; this document does not claim its own future SHA.

Device/physical/helper/ADB/phone/Home/return execution0; AWS0; real vendor/provider0; Physical product regression PASS remains NO; Physical Group3 PASS NO; production activation NO. Fuel OFF/planning_dispatch=false/cadence UNKNOWN/synthetic UNAPPROVED/active reinit NOT AUTHORIZED/G6-ACTIVE-G6-EXEC OPEN/real-call NO and historical physical qualifications remain unchanged. The supplied I2 defect verdict remains historical; independent post-repair closure is not claimed here.

**Exactly one NEXT EXACT TASK: D326-R3-I2-R1 — GPT-6.1 Sol / High — POST-I1-R2 INDEPENDENT RE-AUDIT OF PREVIOUS I2 DEFECTS ONLY / ERROR-UI REENTRANCY / PRE-PROVIDER LINEAGE CUSTODY / R3-T06/T18/T19 CLOSURE / READ-ONLY SOURCE / TEST / CI AUDIT / NO PHYSICAL EXECUTION.**

Next NOT STARTED. Do not restart broad I2 unless a new material defect is found. STOP.
