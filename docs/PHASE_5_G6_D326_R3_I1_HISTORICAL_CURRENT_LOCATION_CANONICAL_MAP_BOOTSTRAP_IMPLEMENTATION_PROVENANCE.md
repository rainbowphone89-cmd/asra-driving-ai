# D326-R3-I1 — Historical Current Location canonical map-bootstrap implementation provenance

## 1. Verdict and exact implementation

**PASS bounded — source + test + normal exact-head CI. Physical Group3 PASS NO; production activation NO.**

- Authoritative starting main: `ee9bbc8ea5b5394bf786024a0ba883ef1a99cbff`; starting tree `de210fdbf1a9d0fc18fe43ad3f2f021778a0b0d0`; sole parent `b4261bf5f3092ffb9b676388bad96074dc190727`.
- ONE implementation commit: `5bdb45555c7683cccde44d73769fed5b9c68683a`; tree `4bafa2f449b7127fff8c6c7c380c0a9065e780c0`; sole parent `ee9bbc8ea5b5394bf786024a0ba883ef1a99cbff`.
- Exact message: `feat: restore canonical current-location map bootstrap`; no `[skip ci]`.
- Immediately before non-force fast-forward publication, main still equalled the required starting SHA. Commit/tree/parent readback matched. Remote tree was independently computed from the authoritative base and the 14 verified changed blobs.
- Interrupted local work recovered YES. The cache had no `.git`, so local branch/HEAD/status were unavailable; preserved source/test changes and compile/test logs were recovered through exact Git blob manifests. No reset, discarded implementation, restarted historical audit or wholesale redesign.
- This closes the implementation of the frozen [D326-R3 reconciliation](PHASE_5_G6_D326_R3_HISTORICAL_CURRENT_LOCATION_MAP_BOOTSTRAP_REGRESSION_RECONCILIATION.md). It does not rerun or relabel historical physical evidence.

## 2. Exact changed files

| Scope | Repository path | Git blob |
|---|---|---|
| production | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` | `268806d30a13fa32fd86600af6fdc6d0740c8ed6` |
| production | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/CurrentLocationMapBootstrap.kt` | `37845a84cc7be3192c1605f9f9b25f743f3190ad` |
| production | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitCompletionNotifications.kt` | `cfba314768c80eb92ea5f5997f8aac9a006393cd` |
| production | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitMediationSupport.kt` | `cf886330861b1bee6ed7667d0cd0d8d38b143938` |
| production | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt` | `44c45ff30b1a2d453700a64e69f38c3009b10b92` |
| production | `app/android/app/src/main/kotlin/com/rainbowphone89/asra/location/DeviceLocationController.kt` | `e73f60fc4cb0db2dc916ba5e93d910e348f33e7f` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt` | `60aeca1f1c8d4d606a7ccfff14b03165c887a5d9` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AtomicOriginalAGroup3LiveCutoverIntegrationTest.kt` | `6b4f3e82cd7184934ed4d0164eba6f110fc957db` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/CurrentLocationMapBootstrapIntegrationTest.kt` | `d6a3fd9159ca12d02f538bea4df2d0e5d2db4497` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/CurrentLocationMapBootstrapTest.kt` | `e572035bd2c81dfd618fae385434beea75b2808e` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkInitCompletionNotificationsTest.kt` | `658daa9e6ad3989e2d85710bb9734ce7732316aa` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkInitMediationSupportTest.kt` | `38e0d23c246ae2de35a62bc3fcd4dfbf147e7d52` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolderTest.kt` | `1d93aaddedc587fdbfc45282c1e69b56c816ff38` |
| test | `app/android/app/src/test/kotlin/com/rainbowphone89/asra/location/DeviceLocationControllerRequestCustodyTest.kt` | `18570f12c94d5003c6796f274dd17f145132360d` |

Production6/test8. No tracked workflow, Gradle, Manifest, SDK version, backend, contracts, physical helper or unrelated production file changed. The existing settlement state-transition source, host/presentation/exclusion authority and shared D293 body remain unchanged. Protected tests retain their failure/exclusion requirements; only the frozen R3 graph/cardinality/selected-consumer expectations and process-only field inventory were superseded.

## 3. Restored reachability and custody

Current Location click -> exact current resumed original action -> permission/prechecks -> atomic process watch -> unchanged sole canonical D313 init evaluator -> committed-outcome main-queue delivery -> new action-authorized presentation attempt -> shared D293 construct/configure/remove/add -> exact membership/presenter/mapResume -> action map receipt. No Home/return is required in this source path. No onResume/onStart direct invocation, synthetic lifecycle turn/result, raw init restoration, sdkInitialized=true or automatic guidance is introduced.

D319 remains the genuine lifecycle authority and Current Location is the exact second first-map authority. Both enter the same safe attach mechanics. D322 keeps entry-lineage selection -> full D304 return -> D319 post-resume -> ACTIVATED-only D313 order and all five early genuine loss positions. Action loss invalidation precedes external lifecycle preparation. An initial null-lineage resume is not replayed after init success.

The process notification registry holds weak observers and opaque exact request/lineage outcomes. Registration plus the already-current/pending snapshot is atomic; an unbound ticket binds once in admission. Settlement/accounting returns before notification delivery outside holder/settlement/admission locks. Inline success is staged until actual normal native return. Main delivery is queued, so the action attachment uses a fresh presentation attempt after canonical init presentation retirement. Duplicate success is deduplicated; known contradictory completion revokes future matches/readiness and blocks another init while retaining historical settlement evidence. Notification/UI failures are not classified as vendor-thrown.

Every action continuation rechecks the original Activity/bundle/context, current host, exact lineage, observation, canvas, fine permission, genuine resumed interval, current action and current attachment/token. Weak Activity capture plus the original generation travels with callbacks. Background/stop/destroy and original replacement invalidate presentation/search/camera/control custody; process settlement alone supplies no UI authority. The permission intent can survive genuine pause only while pending; each request has a disjoint monotonic code above20000, separate from microphone1002, and grant cannot bypass current H/L/foreground checks.

DeviceLocationController now creates an immutable request identity with its own listener, timeout, result and error callbacks. Exact cleanup never removes or completes a successor; cleanup reentry is checked with the latest request identity even when that successor already finished. Existing NETWORK/GPS providers, passive cache selection, coordinate validity, 20s timeout and 2min cache freshness are preserved.

Repeated Current Location presses while canonical init is pending share one SDK request/native invocation; only the newest location generation can present/recenter. A healthy retained map performs refresh/recenter with delta init0/construct0/remove0/add0/mapResume0. Both completion orderings recenter once. Action/lifecycle attach races yield one view; a later genuine return retains D304 mapResume1 with D319 extra attach/resume0. Camera conversion/getter/membership seams use exact current target/action/location custody and idle guidance slots.

Integration fixtures use the actual MainActivity button, coordinator, canonical evaluator/settlement, observer queue, D293/presenter/camera and genuine D304/D319 composition. Native effects/provider/configuration are replaced. The default local BuildConfig has no real key, so fixtures supply immutable fake prepared init arguments to the real evaluator after actual button/watch setup. These are deterministic source/test results, not device/vendor/provider execution evidence.

## 4. Per-control actual gates and Boolean inventory

| Control | Actual eligibility / click custody |
|---|---|
| Search | Current action + current exact physical map/token/H/L + fine permission/resumed host + exact fresh location age0..120000ms + idle guidance + configured REST provider. Worker/result/query/candidate/draft revisions recheck the original at each effect seam. |
| Waypoint | Same current physical/location/idle custody; local draft only. Candidate selection and local draft setters recheck action/draft generation. |
| Route options | Same current physical/location/idle custody; local option edit only with exact draft/action checks around UI setters. |
| Guidance | Always denied in display and click guards; complete launch/root/pair/session/start-cancel authority remains unproved. No auto-start. |

LegacyGuidanceOriginalAPort mirrors these controls separately with checkpoint checks before/after policy getters and UI setters. sdkInitialized inventory is exactly7: false declaration1/read6/true writer0. Only the authorized location/camera/selected-control/search consumers migrated; unrelated probe/voice/Fuel/raw guidance families keep their existing false gates. Map presence or coordinates alone do not grant Group2/guidance authority.

## 5. R3-T01..T22 mapping

All26 integration methods below are in `CurrentLocationMapBootstrapIntegrationTest.kt`. PASS means the final local full suite passed these meaningful assertions; supporting protected tests also passed. It is not a physical claim.

| Scenario | Integration method(s) / supporting tests | Verified behavior | Result |
|---|---|---|---|
| R3-T01 | `R3T01ButtonCanonicalCommitQueueAttachesWithoutHome` | Actual button -> canonical committed success -> queued D293 attach/presenter, no Home event. | PASS |
| R3-T02 | `R3T02ActionDoesNotCreateGenuineLifecycleTurnOrEvents` | Action/continuation creates no genuine lifecycle turn/event or D304 result. | PASS |
| R3-T03 | `R3T03InlineSuccessStagesUntilReturnAndInitAttemptRetirement` | Inline success stays staged until native return; attach uses a fresh attempt after init retirement. | PASS |
| R3-T04 | `R3T04ThrowFailureConflictAndReturnedWaitingStayAttachZero`; LegacySdkInitInvocationSettlementTest; LegacySdkInitCompletionNotificationsTest | Throw/failure/contradiction/returned-waiting refuses attachment; uncertain settlement remains blocked. | PASS |
| R3-T05 | `R3T05StaleActivityHostLineageCanvasObservationAndActionHaveNoEffects` | Superseded action/original owner, host, context, lineage, canvas and observation refuse stale effects. | PASS |
| R3-T06 | `R3T06ReentrantExternalSeamsDenyFollowingEffectsAndBalanceTerminals`; `R3T06UiSetterReentryPreservesSuccessorAndSuppressesFollowingEffects` | Every physical/getter/membership seam rechecks custody; UI setter reentry preserves the successor. | PASS |
| R3-T07 | `R3T07DuplicateSuccessCannotConstructAddOrResumeAgain` | Duplicate success retains construct1/add1/mapResume1/exact child1. | PASS |
| R3-T08 | `R3T08RepeatedButtonSharesPendingRequestAndOnlyLatestLocation` | Repeated pending action shares vendor invocation1; only latest location/error can affect UI. | PASS |
| R3-T09 | `R3T09HealthyMapRefreshHasZeroInitConstructRemoveAddResume` | Healthy existing map refresh: delta init0/construct0/remove0/add0/mapResume0; camera1. | PASS |
| R3-T10 | `R3T10BothLocationMapOrdersRecenterExactlyOnce` | Both location-before-map and map-before-location join the exact location and recenter once. | PASS |
| R3-T11 | `R3T11PermissionIntentSurvivesPauseButOldCodeCannotCompleteSuccessor`; `R3T11DeniedSupersededAndHostLostPermissionCannotStartWork`; CurrentLocationMapBootstrapTest | Permission grant after genuine pause/resume; denial, supersession, host loss and original loss stay denied. | PASS |
| R3-T12 | `R3T12BackgroundStopDestroyInvalidatePresentationAndReturnDoesNotRevive` | Pause/stop/destroy prevent old presentation; process settlement may survive without UI authority. | PASS |
| R3-T13 | `R3T13CurrentBeforeSubscribeAndPendingBeforeButtonBothWakeExactlyOnce`; LegacySdkInitCompletionNotificationsTest (concurrent registration/completion) | Already-current and already-pending subscription; atomic registration/completion race loses no wakeup. | PASS |
| R3-T14 | `R3T14ActionLifecycleRaceBothOrdersProducesOneMapAndRetainedResumeOne` | Action/lifecycle attach in both orders yields one map; later genuine retained resume adds mapResume1 only. | PASS |
| R3-T15 | `R3T15InitialNullLineageResumeCannotCatchUpButNewActionCan`; AtomicOriginalAGroup3LiveCutoverIntegrationTest (five loss hooks/exact D322 order) | Initial null-lineage resume cannot catch up; D322 source-order/loss-hook assertions remain exact. | PASS |
| R3-T16 | `R3T16CameraRechecksEveryGetterConversionAndMembershipSeam` | Camera conversion/getters/membership reject stale action/map/lineage/location and guidance occupancy. | PASS |
| R3-T17 | `R3T17ActualControlsDifferentiatePhysicalLocationProviderIdleAndGuideDenial` | Physical map alone is insufficient; fresh location/provider/idle gates differ; guidance always denied. | PASS |
| R3-T18 | `R3T18SearchDraftAndCandidateRejectStaleGenerationAndCannotStartGuidance`; `R3T18ActualWorkerAndQueuedResultRejectSupersededOriginal`; LegacyGuidanceOriginalAPortTest / LegacyGuidanceHostIngressTest (checkpoint stale original exclusion) | Actual async search worker/result, candidate and local waypoint/options draft reject superseded custody. | PASS |
| R3-T19 | `R3T19PostSuccessContradictionRevokesFutureEffectsWithoutSecondVendor` | Post-success contradiction revokes future presentation/readiness without a second native init. | PASS |
| R3-T20 | `R3T20ObserverHasOnlyWeakOriginalAndProcessFreeGenerationAndCancelSuppressesQueue`; `R3T20QueuedUiSetterFailureDeniesActionWithoutBecomingVendorThrow`; LegacySdkInitCompletionNotificationsTest; LegacySdkInitMediationSupportTest (weak field, lock, failure classification) | Weak/cancelled observer and delivery failure never become vendor failure; callbacks run outside locks. | PASS |
| R3-T21 | `R3T21EveryAttachAndPresenterFailureRetiresFreshAttemptAndExclusion`; DormantPhysicalViewInstallAdapterTest; LegacySdkInitPresentationCustodyTest (foreign successor/exact terminal) | Attach/presenter failures retire fresh presentation/exclusion exactly; foreign successor protection retained. | PASS |
| R3-T22 | `R3T22ScopedLocationClosuresCannotWriteSuccessorOrCompleteFromOldError`; DeviceLocationControllerRequestCustodyTest (six actual listener/cache/timeout/reentry tests) | Request-specific actual OS listeners/timeouts/cleanup reject old callbacks, including cleanup reentry. | PASS |

## 6. Local validation and failure/repair history

Managed JDK17.0.20.1+1 / Gradle9.5.0 / Android SDK36. Normal repository tasks, no init-script/task/workflow bypass or tracked Gradle changes. The local Mockito runtime used a JVM Byte Buddy agent for managed-environment attach. Focused filters were used for iteration; the final full task had no filter, ignore or disabled test.

| Gate | Exact task / evidence log | Result |
|---|---|---|
| Focused new | `:app:testDebugUnitTest` — CurrentLocationMapBootstrap*, LegacySdkInitCompletionNotificationsTest, DeviceLocationControllerRequestCustodyTest; focused-new-13.log |46 tests, failure0/error0/skip0;4 classes;24s PASS |
| Affected existing | `:app:testDebugUnitTest` — AtomicOriginalAGroup*, DormantCanonicalSdkInitAdapterTest, LegacySdkInit*, LegacySdkLineageHolderTest, DormantOriginalAGroup3*, DormantPhysicalViewInstallAdapterTest, DormantNativeGenuineLifecycleEffectAdapterTest; affected-regression-02.log |266 tests, failure0/error0/skip0;23s PASS |
| Test compile | `:app:compileDebugUnitTestKotlin :app:compileDebugUnitTestJavaWithJavac`; android-test-compile-final.log; final added tests also compiled in focused-new-13.log |PASS; Java NO-SOURCE |
| Main compile | `:app:compileDebugKotlin :app:compileDebugJavaWithJavac`; android-main-compile-final.log |PASS;8s |
| Full Android unit | Unfiltered `:app:testDebugUnitTest`; android-full-unit-final.log + XML |1425 tests/60 classes; failure0/error0/skip0;30s PASS |
| Debug APK | Normal `:app:assembleDebug`; android-assemble-03.log |PASS;41s |

Earlier completed tests/source were retained and rerun only for regression/new cases. Initial12 focused completion/action tests passed. Failed logs were preserved and diagnosed, not hidden:

| Local execution | Failure / concrete correction |
|---|---|
| focused-new-02 | Integration fixture called nonexistent pause method; use actual clearForPause contract. |
| focused-new-03:39/24 fail | Kotlin Mockito callback any matcher supplied null; non-null matcher fallback corrected. |
| focused-new-04:39/14 fail | Renderer mock return mismatch and obsolete assertion counting legitimate latest-action effects; interface-compatible effects and exact original/successor accounting corrected. |
| focused-new-05:39/22 fail | Mocking renderer required unavailable EGL10 hierarchy; use the existing Any effect interface with mocked component/map identities. No physical renderer claim. |
| focused-new-06:39/13 fail | Initial explicit return edit hit lifecycle getter instead of Group3 getter; lifecycle edit reverted, Group3 effect interface return applied. |
| focused-new-07 |39 PASS. |
| focused-new-08:42/1 fail | Stale-search fixture compared before legitimate newest action queue drained; capture baseline after that queue. |
| focused-new-09/-10/-11 |Focused PASS;46 final includes two additional boundary tests. No passed test was discarded. |
| affected-regression-01:266/50 fail |49 were missing Robolectric SDK21 runtime dependency / repo1.maven.org DNS failure; authentic Maven artifact downloaded with SHA512 verification into normal cache. One exact holder field inventory updated for the four new bounded process-only notification fields; purity/forbidden-field assertions retained. |
| focused-new-12:46/1 fail | Supersession fixture issued a second Android permission prompt while the first was outstanding; Android synchronously denied that new prompt. Use production action preparation to isolate supersession and assert old-code effect0 without a second OS prompt. No assertion removed. |
| focused-new-13 |46 PASS including permission denial/old response/H/original loss and UI-setter reentry. |
| android-full-unit-01 |1423 PASS before the two added cases; final full1425 PASS. |
| android-assemble-final |Offline dependency cache lacked guava31.1-android. |
| android-assemble-02 |Runtime proxy port had expired between commands; connection refused. Bind the current dependency proxy and invoke normal Gradle in the same process. |
| android-assemble-03 |Normal dependency resolution and build PASS; no repository build configuration change. |

Request-custody cleanup reentry and ordinary Current Location UI-failure handling were strengthened within authorized production scope during iteration. Permission request serial starts at20000 to avoid microphone1002 collision. Assertions were not weakened; no ignore/disable/filter concealed a final failure. All local logs and result summaries remain in the recovered work cache; exact final log digests:

| Log | SHA256 |
|---|---|
| `focused-new-13.log` | `3057105790e5119bed7c83995ecb34069b2980320238661056e04df4c591d776` |
| `affected-regression-02.log` | `046ab4d47372e406414bb1eee4558aebda2ab48d00709a76f51d2671cc46f011` |
| `android-test-compile-final.log` | `a51ff9fdb02c3695c9ecc2fe4a5474e57fcec7358a44e813c177b49bfcd2349e` |
| `android-main-compile-final.log` | `dfd9f9f8e2cbda5994c80957637d4aa2f8aac38bc063c969bb5f60ca5b1264aa` |
| `android-full-unit-final.log` | `c12009eab93bcf0cad47a9ac47215bbe6ee607ea5c6d0be60f1b4d73d1f3e309` |
| `android-assemble-03.log` | `2a8e8762fd50e95bf47534021cc2d1efe6ed464162df102be2e3d3efa118c284` |

## 7. Normal exact-head CI

- [Android Foundation run37205140735](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37205140735), push event, attempt1, exact head `5bdb45555c7683cccde44d73769fed5b9c68683a`.
- [build job111444660059](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37205140735/job/111444660059): completed/success. Run completed/success, created2026-10-04T13:18:16Z, updated2026-10-04T13:21:16Z.
- Model interpreter contracts479/pass479/fail0; normal Android unit contracts PASS (Gradle1m39s); debug APK PASS (17s); required upload and post steps PASS.
- Artifact11303814009, ASRA-debug-v0.5.21,48969609 bytes, archive digest `sha256:fc3609dcfa0545407874094a240cfa67f63d30fa52a6edb05635639148625258`; exact workflow_run.head_sha matched. This is an archive digest, not an asserted APK digest.
- CI failed runs0; repair commits0; reruns0. No blind rerun or workflow/Gradle/assertion bypass. CI logs/readbacks preserved separately from this source commit.

## 8. Closeout boundary and exactly one next task

After exact-head CI PASS, this provenance document and additive prefixes in CURRENT_HANDOFF / TEST_STATUS / FUEL contract are the only docs closeout changes. Existing historical suffixes are preserved byte-for-byte. Closeout is docs-only [skip ci] with the implementation as sole parent; final remote main readback is reported in the session final and can be checked as the closeout commit containing this document. This document does not claim its own yet-to-be-issued SHA.

Device execution0; physical/helper/ADB/phone/Home/return execution0; AWS action0; real vendor/provider calls0. Physical Group3 PASS remains NO. Production activation NO. Fuel OFF, planning_dispatch=false, cadence UNKNOWN, synthetic UNAPPROVED, active reinit NOT AUTHORIZED, G6-ACTIVE/G6-EXEC OPEN and real-call NO retained. Prior historical physical qualification and terminal INCONCLUSIVE_CUSTODY / UNAUTHORIZED_INTERSTAGE_ACTION are not upgraded.

**NEXT EXACT TASK: D326-R3-I2 — GPT-6.1 Sol / High — POST-D326-R3-I1 HISTORICAL CURRENT-LOCATION MAP BOOTSTRAP RESTORATION / INDEPENDENT SOURCE / TEST / CI AUDIT ONLY / TWO-AUTHORITY ATTACH GRAPH / CANONICAL INIT COMPLETION CUSTODY / LOCATION REQUEST CUSTODY / ASYNC STALE-OWNER EXCLUSION / IDEMPOTENCY / PER-CONTROL READINESS / NO PHYSICAL EXECUTION.**

I2 NOT STARTED in I1. STOP.
