# D279 — Post-D278 dormant per-Activity original host custody independent audit

Date: 2026-09-30 Asia/Seoul. GPT-6 Astra / Medium. Audit/docs only.
Starting remote main independently matched twice: `6b25cbb1751cb11b8b5acab93f95f861b11fddc9`.

## 1. Verdict and closure boundary

**C — EVIDENCE INSUFFICIENT. D278 independent closure is NOT established.** The inspected implementation satisfies the fixed-custody, weak-retention, thin-H-delegation and resume-identity behavior under D277's trusted serialized-caller preconditions. The test correction is legitimate. No concrete defect in that supported execution domain was established. However, D277 §9 obligation22 expressly asks for evidence that inherited O-lock/invalid calling context cannot perform an H transition. Neither the new tests nor inherited H tests establish that stronger rejection property; facade and H source do not enforce it. It cannot be counted as covered by reflection, aggregate CI, or a caller promise.

This is a precise evidence/contract mismatch, not a finding that arbitrary malicious callback behavior is supported. D277 §8 makes no inherited O monitor and serialized original Activity lane caller preconditions; §9 item22 asks for a negative behavioral guarantee. D278 documents the former and has no guard/test for the latter. Do not silently weaken the frozen matrix or claim all22 obligations closed. The smallest successor resolves only this conflict and fixes the required evidence boundary before any closure or implementation. No repair is selected or performed here.

In particular, the absence of Android lane checks and arbitrary callback-purity enforcement is not independently classified as a source defect. D279's requested trusted-clear exception is respected. There is no facade-created supported H-monitor→resumeLock path under compliant callbacks.

## 2. Authority, reads and commit comparisons

Mandatory reads completed in order: MASTER → PHASE PLAN → CURRENT_HANDOFF → D278 provenance → D277 → D276 → custody → H → context → C → L → targeted O lifecycle clear → V identity/no-use → all19 custody test bodies → targeted H tests → context identity tests → relevant MainActivity lifecycle/raw guidance → KNApplication. Current untruncated tree has no AGENTS.md. All47 main Kotlin files fetched successfully for bounded symbol/caller inventory; no broad historical or SDK analysis.

Anchors refer to starting main. F = action/LegacyActivityHostCustody.kt; FT = corresponding test; H = LegacyHostGeneration.kt; HT = corresponding test; X = LegacyGuidanceProcessContext.kt; C = LegacyGuidanceOwnership.kt; L = LegacySdkLineageHolder.kt; O = ActiveGuidanceSnapshot.kt; M = MainActivity.kt. Main prefix: app/android/app/src/main/kotlin/com/rainbowphone89/asra/; test prefix substitutes src/test.

| Independently fetched comparison | Result |
| --- | --- |
| `4ad97111c5a4d72779019b932180970de6ada399` → `0450667afcb851b12ed2ab5e6abf3421afe27583` | ahead1/behind0; new F +127, new FT +330, docs4; Gradle/Manifest/workflow0 |
| `0450667afcb851b12ed2ab5e6abf3421afe27583` → `ea391f626de5a33cbb90e13b97643fe4417a1d98` | ahead1/behind0; FT only +2/-1; production source0 |
| `ea391f626de5a33cbb90e13b97643fe4417a1d98` → `6b25cbb1751cb11b8b5acab93f95f861b11fddc9` | ahead1/behind0; docs4 only +10/-0 each |
| Base → final head, separately fetched | ahead3/behind0; F +127, FT +331, status docs +20 each, provenance +38; six paths only |
| Unexpected diff | NO |

Exact six D278 paths:
- app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyActivityHostCustody.kt
- app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyActivityHostCustodyTest.kt
- docs/PHASE_5_G6_D278_DORMANT_PER_ACTIVITY_ORIGINAL_HOST_CUSTODY_CORE_PROVENANCE.md
- docs/ASRA_CURRENT_HANDOFF.md
- docs/ASRA_TEST_STATUS.md
- docs/PHASE_5_FUEL_DETOUR_CONTRACT.md

Existing H/X/C/AppWideFactoryAdmission/L/V/O and their tests, MainActivity and KNApplication are unchanged. Their absence from the complete cumulative diff proves this; no historical implementation is substituted.

## 3. Class, custody and retention — questions 1–10, 29–35

F10–20: internal final-by-default class, private source constructor; trusted companion attachOriginal(context, originalHost, originalOwner) only. It accepts neither configurable ProcessOwner nor prebuilt generation. The exact supplied context is retained as val, with no reconstruction or alternate owner composition. F15 is the sole attach expression: context.hostOwner.attach(originalHost, originalOwner), executed once per successful custody construction. ProcessOwner construction0; later attach0; generation replacement0. All lifecycle methods use this same val.

Meaningful fields: exact context1, exact generation1, weak host1, weak O1, local lock1 and pendingResume1. Only pendingResume is mutable orchestration state; there is no H ACTIVE/phase/poison/receipt/claim/root/C/L/V mirror. No collection, registry, current Activity, stored callback or raw SDK/view/trip field. Factory does not ensure globally unique custody per arbitrary host: the future write-once Activity publication must do so.

ResumeInvocation has one strong exact-custody reference only (F22–27); no direct host/O/generation/SDK/root/claim/scalar/timestamp. Stale external token → custody → context/generation remains a real strong graph. Original host/O edges in custody and H are weak; H.ProcessOwner has no reverse registry. This is no new raw host/O/SDK retention in the audited custody graph, not a claim that tokens retain nothing or that all present/future objects reachable through context are empty. Context includes existing C/Pco/H/L owner state. No application-wide leak guarantee is made.

F56–60 resolves ownerRef, requires exact === original, and throws before forwarding when missing/foreign. H catches that as MUTATION_FAILED and cannot issue completedClear from a normal no-op return. Caller clear callback is invocation-local; stored Function/Runnable/Consumer/callback count0. Host is fixed at construction and resolved for completion; nonactivation clear methods accept no substitute host. They can still cut H authority/clear original O when host is unavailable, as H permits.

Facade operations: C prepare/seal/enter/cleanup/issuer = 0/0/0/0/0; Pco operation0; L operation0; V import/field/operation0; H.release0. Only import is java.lang.ref.WeakReference. Android/SDK/Looper/Handler/coroutine dependency0. FT uses isolatedForTest; global production clean issuer invocation0 in FT. Test roots are isolated test setup, not facade Pco operations.

## 4. Lifecycle and resume identity — questions 11–15, 18–28, 36

| Surface | Exact behavior and verdict |
| --- | --- |
| start/pause/stop F63–75 | Shared helper revokes pending under local lock, releases it, then H.markInactive on same generation with authenticated clear. No second authority operation. |
| destroy F123–126 | Revoke pending; H.invalidate on same generation; release invocation/wrapper0. INVALIDATED evidence is not masked by RELEASED. |
| prepare F81–94 | Fresh token → publish pending under local lock → release → H.markInactive/authenticated clear → reacquire → identity mismatch gives Stale; exact Applied gives Prepared; exact Refused clears only its token and returns reason. |
| stale during clear | If another event revokes/replaces pending before the post-clear check, original result is Stale even if H returned Applied. Source-proved branch; no direct during-clear schedule in FT. No resurrection or cancellation of newer token. This does not certify arbitrary concurrent lifecycle ordering. |
| complete F98–113 | Under local lock: own custody and exact pending check → consume → resolve weak host → check weak owner → immediate exact-generation/original-host H.markActive. No caller callback/external seam. H rechecks its own weak references. |
| duplicate complete | FT4: first activates; second Stale. Source returns before markActive on duplicate. |
| foreign token | FT11: B.complete(A) Stale, B.abandon(A) false; B token and A token still independently complete. |
| R1/R2 abandonment | FT15: R1 completion Stale and abandonment false; R2 still activates. |
| lifecycle revocation | Start/pause/stop/destroy all revoke before H transition. FT14 directly covers pause/stop/destroy; start shares exact helper, source supplement. No claim of a direct start-pending test. |
| pause failure | FT7 plus H130–145: INACTIVE, claim retired, no clear receipt; sticky lifecycleClearFailed. Later successful clear may give Prepared but completion refuses CLEANUP_UNKNOWN. No repair/reset/reattach. |
| partial clear then throw | FT8: owner counter changes then MUTATION_FAILED; no completed receipt. Later stop/resume clear cannot erase poison. |
| destroy after poison | FT10 and H112–114: successful final clear yields INVALIDATED and receipt; completion refuses HOST_STALE_CLEARED, not CLEANUP_UNKNOWN in this successful-final-clear case. |
| duplicate destroy | FT9: second successful invalidate returns Applied without another O clear. H126–127: if original permanent receipt absent, duplicate returns CLEANUP_UNKNOWN; it does not rerun clear or invent receipt. |
| invalidated prepare | H.markInactive may return idempotent Applied after successful destroy, so FT9/10 receive Prepared. Token conveys no activation authority; markActive rejects INVALIDATED. Safe within this contract. Missing facade weak refs can instead cause earlier HOST_UNAVAILABLE/OWNER_UNAVAILABLE. |
| weak owner | FT16 deterministically clears facade ownerRef, while fixture/H retain their own references: destroy callback authentication throws, H returns MUTATION_FAILED, callback count0, D/no receipt. This is not a GC test or H-owner-unavailable test. HT separately covers H weak owner missing. |
| weak host | FT17 clears facade hostRef; completion consumes token and returns HOST_UNAVAILABLE before markActive; H stays INACTIVE. |
| A/B isolation | FT2 uses same exact context/ProcessOwner, distinct generations/owners and separately allocated hosts. B resume clears B once; A destroy leaves B ACTIVE and clear count1. No B mutation by A; FT11 separately verifies token isolation. |

Generation identity/source supplement is necessary: FT1 covers resume/pause/stop/destroy and final identity, not every method individually. FT12/18 cover start, and source contains no reassignment/reattach.

## 5. Lock contract and the precise missing evidence — questions 16–17, obligation22

Completion holds resumeLock then H's monitor; H.markActive has no owner callback. Every clear releases resumeLock before calling H. H's callback path does exact owner authentication and caller-supplied mutation. After H returns, prepare reacquires resumeLock. Therefore no facade-created supported H→resumeLock nested acquisition exists under the trusted callback contract.

A forbidden callback could call custody while holding H, reversing this order. With another thread holding resumeLock and waiting for H, that can deadlock. This requires violating the explicit no H/custody reentry/no waiting/serialized-lane contract and is NOT automatically a supported-domain defect. FT's reentrant H.inspect diagnostics are test instrumentation only; they do not establish permission for production callback reentry into custody. Callback purity, actual lane and successful super/SDK/map/bridge completion are caller obligations, not runtime-enforced by F.

D277 §3/§8 require synchronous exact O mutation, no SDK/UI/post/wait/external work/H reentry, and no inherited O monitor before entering H. F's KDoc preserves the short synchronous original-owner/no framework-SDK seam; the full D277 restrictions remain binding. F cannot inspect arbitrary lambda purity and does not claim to.

**Missing obligation22:** F and H contain no Thread.holdsLock(originalOwner) check or equivalent admission check. HT's sole Thread.holdsLock assertion checks that an external effect runs outside H's own monitor; it does not test refusal while holding O. FT has no owner-monitor/invalid-lane test. A source-only counterexample to the stronger rejection claim is a caller already synchronized on its exact fake O invoking clearForStart with a normal deterministic clear: F revokes pending, H becomes INACTIVE and calls clear. Neither layer refuses because O was already held. This schedule was reasoned from source, NOT executed.

This counterexample violates the caller precondition. Consequently it does not alone establish an implementation bug in supported use; but it also cannot prove the literal mandatory negative obligation. The audit may not unilaterally reinterpret item22 as fulfilled. Required resolution: determine the intended rejection boundary for inherited O-lock/invalid context, reconcile §8 precondition with §9 test requirement, and specify the minimal exact evidence needed. Until then Verdict A is unavailable; D278 independent closure remains pending. No guard, test, alternate H state machine or product adapter was implemented.

## 6. Nineteen tests mapped to twenty-two obligations — questions 40–41

FT numbering follows source order:
1 oneCustodyRetainsOneGenerationAcrossAllTransitions;
2 twoCustodiesShareOneProcessOwnerButNotGenerationOrOwner;
3 freshGenerationCannotBeginBeforeResume;
4 firstResumeClearsBeforeActivationAndDuplicateCompletionIsStale;
5 pauseRetiresOldClaimBeforeExactlyOneOwnerClear;
6 cleanPauseResumeUsesSameGenerationAndOnlyNewClaimCanBeCurrent;
7 failedPausePoisonsLaterSuccessfulResumeClear;
8 partialClearThenThrowCannotBeRepairedByAnotherClear;
9 destroyInvalidatesWithoutReleaseAndDuplicateDoesNotClearTwice;
10 successfulDestroyAfterPausePoisonRemainsInvalidated;
11 foreignTokenCannotCompleteOrAbandonTheOtherCustody;
12 startAndStopEachClearOnceAndLaterFailurePoisons;
13 abandonSimulatesUnsuccessfulExternalResumeWithoutSdkExecution;
14 pauseStopAndDestroyRevokeOldResumeCompletion;
15 secondResumeMakesFirstStaleAndStaleAbandonCannotCancelSecond;
16 weakOriginalOwnerUnavailableCannotMintClearReceipt;
17 missingWeakHostRefRefusesActivationWithoutMutatingH;
18 cAndLStateRemainUntouchedByHostCustody;
19 surfaceHasWeakOriginalsAndNoDuplicatedAuthorityOrStoredCallback.

| D277 obligation | Direct new test | Inherited H / full-source supplement | Evidence limit |
| --- | --- | --- | --- |
| 1 fixed generation across methods | FT1,6 | F15 val, only attach; start FT12/18 | FT1 not all methods |
| 2 A/B same owner, distinct H/O | FT2 | H receiver-local state; HT separateAAndBIsolationUnderSameProcess | hosts separately constructed, no direct assertNotSame(host) |
| 3 fresh inactive/launch denied | FT3 | H97, eligible INACTIVE | Fake launch only |
| 4 first resume exact H | FT4,11 | F98–113 exact host/token | No Android completion |
| 5 pause retires before exact clear | FT5 | H130–142 | Fake O counter |
| 6 same H, old claim stale/new current | FT6 | HT successfulPauseResumeRetiresOldClaimButAllowsFreshLaunch | H-only authority |
| 7 failed pause uncertainty | FT7 | HT failedInactiveClearRetiresClaimAndBlocksFreshBegin | No product failure run |
| 8 destroy permanent/no release | FT9 | H112,126–148; F no release | Weak-ref availability affects earlier refusal |
| 9 destroy after poison | FT10 | HT successfulDestroyAfterPoisonRemainsInvalidated | HOST_STALE_CLEARED exact successful-final case |
| 10 foreign identities/tokens | FT11 | F fixed host/O no replaceable input; H exact identity; HT foreignTokenOwnerAndClaimAreRejectedByExactIdentity | Not arbitrary caller authentication |
| 11 canonical supplied owner/no new ProcessOwner | FT1,2,19 | Complete F constructor + X identity tests | Reflection alone not construction proof |
| 12 repeated resume/no replacement | FT1,6,7,15 | Immutable F15; no reattach | FT7 same-property assertion alone weak |
| 13 weak fields/no callback/registry | FT16,17,19 | F/H retention source | Deterministic clear, no GC timing |
| 14 exact O/mismatch no receipt | FT4/5 exact callback, FT16 unavailable | F56–60 explicit foreign branch, H catch | Foreign owner branch not directly injected |
| 15 partial mutation/throw fail closed | FT7,8 | H sticky flag; HT partialOwnerClearThenThrowCannotReopen | No direct-O repair path in F |
| 16 C unchanged/no L/V/vendor/callers | FT18,19 | Full F +47-source inventory | FT18 C/L diagnostics only; rest source |
| 17 distinct start/stop clears/poison | FT12,8 | Shared helper; H145/114 | Source defines event delegation, no actual event reasons in facade |
| 18 external failure abandonment | FT13 | Complete only through live exact token | Generic abandon; not four actual SDK/super/map/bridge failures |
| 19 newer events/R2 defeat R1 | FT14,15 | F53/63/83/86/118/124; start helper | No direct during-clear concurrency test |
| 20 duplicate completion/retention | FT4,19 | F identity guard; token→custody weak original graph | Not a no-retention-at-all proof |
| 21 missing/throwing destroy/no duplicate | FT16,9 | HT weakOriginalOwnerMissingWithoutClearReceiptIsUnavailable, lifecycleClearThrowDisablesHostWithoutForgingReceipt; H126–148 | Failed duplicate refusal source-supported, not new direct test |
| 22 inherited O lock/invalid context rejected | NONE | D277 caller precondition only; F/H no rejection guard; HT tests different monitor property | NOT PROVED; blocks complete22 closure |

FT19 checks final class, existence of a private constructor, filtered instance field type/counts, no Function/Collection/Map/ProcessOwner field, selected outer method names, token's sole custody field and resumeLock existence. It excludes static/synthetic members, does not inspect companion behavior, does not prove all instance vals final, and allows Any-typed fields without proving their referents. It cannot prove no hidden constructor call, arbitrary operational body, transitive registry, or all callback representations from type/name checks. Full127-line F plus H/X source supplies those bounded structural facts. No reflection assertion supplies missing obligation22.

## 7. Existing CI and exact test correction — questions 37–39

Both run metadata, job metadata and decoded logs fetched independently, read only.

| Run/job/head | Observed result |
| --- | --- |
| [36601177411 / 109518657694](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36601177411/job/109518657694), `0450667afcb851b12ed2ab5e6abf3421afe27583`, attempt1 | Model contracts SUCCESS. compileDebugKotlin executed16:56:36Z, compileDebugUnitTestKotlin16:57:15Z. Android unit FAILED: 1040 tests completed,1 failed; FT.twoCustodiesShareOneProcessOwnerButNotGenerationOrOwner line76. BUILD FAILED1m49s. Build/upload skipped; overall FAILURE. |
| [36601638425 / 109520225776](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36601638425/job/109520225776), `ea391f626de5a33cbb90e13b97643fe4417a1d98`, attempt1 | Model contracts SUCCESS; compileDebugKotlin17:00:12Z and compileDebugUnitTestKotlin17:01:07Z executed. Unfiltered :app:testDebugUnitTest SUCCESS, BUILD SUCCESSFUL2m7s. assembleDebug SUCCESS29s. Upload FAILURE: Artifact storage quota has been hit. Overall FAILURE due upload only. |

Exact correction:
```diff
-        assertEquals(0, b.owner.clears)
+        // B's own resume clear occurred once; destroying A never adds a B clear.
+        assertEquals(1, b.owner.clears)
```

FT2 first resumes A and B, then destroys A. B's own preparation calls its clear once. Correct final count is1; isolation forbids an ADDITIONAL B clear. Correction does not weaken that invariant. Production source change0; source chronology supports test-expectation error as the initial failure cause. The red run is retained, not relabeled success.

Canonical CI statement: **ANDROID UNIT / COMPILE / BUILD PASS bounded; artifact upload FAILURE due quota.** All19 source tests are within the unfiltered task; no individual19-test XML result or separate focused/H/context run is claimed. Aggregate pass cannot establish untested obligation22. No rerun, new test/build, or vendor/device execution in D279.

## 8. Product inventory and preserved boundary — questions 42–44

| Reachable product surface at pinned head | Count |
| --- | --- |
| X.dormantProduction | 0 |
| F.attachOriginal / H lifecycle through new custody | 0 /0 |
| Startup clean issuer / enterInit | 0 /0 |
| Direct Activity delegate setters | 6, M4563–4568 |
| Raw legacy INIT / NEW | 1 /1, M4597 /4591 |
| Direct startWithTrip / startWithoutTrip | 0 /0 |
| Existing cores / MainActivity / KNApplication changed in D278 | NO /NO /NO |

Definitions, FT setup and dormant support are excluded from product counts. There is an additional typed INIT expression in LegacyGuidanceSdkInitEntry29, already dormant and unreachable from product entry; it is not an extra active raw INIT. X is referenced in main only by X/F; F only by its own implementation. Issuer and enterInit matches in main are declarations. Product context acquisition/H lifecycle remain absent.

M1524 super.onCreate still proceeds directly to setup; five lifecycle discontinuities still call O directly (1545/1559/1575/1591/1606). Resume map runCatching remains ignored. KNApplication still super→KNSDK.install. M2448 sdkInitialized/onSdkReinitialized2449/attachment2450 is still raw; no L/V identity inference is made. Guidance chronology remains owner mutation4486/beginLaunch4489→worker/factory4506/4507→trip bind4528/route4533→UI4537/G4553→six raw delegates→premature active/input mutations→raw NEW/INIT.

D278 does not establish Android lifecycle/main-lane/bridge or super/SDK/map integration, production context acquisition, L/V, C admission, proxy/delegate migration, INIT activation, NEW support or final V1 viability. Product writer mediation remains OPEN; raw paths remain as observed.

Preserved: D275/D272/D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO. Strict one-escape insufficient for final V1. D278 independent closure pending only the precise issue identified here, not a reopening of those closed cores.

## 9. Documentation and sole successor

D279 changes only this new audit and newest prefixes in docs/ASRA_CURRENT_HANDOFF.md, docs/ASRA_TEST_STATUS.md and docs/PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing history preserved; D277/D278 documents untouched. Source/test/Gradle/Manifest/workflow changes0. Test/build/CI/rerun/vendor/native/device/emulator executions0. Docs-only [skip ci] commit; non-force main publication after parent and allowed-path checks.

Exactly one NEXT EXACT TASK:

**GPT-6 Astra / Medium — D277 OBLIGATION 22 / INHERITED ORIGINAL-OWNER LOCK AND INVALID CALLING-CONTEXT REJECTION CONTRACT RECONCILIATION DESIGN / EVIDENCE AUDIT ONLY**

Resolve only whether D277 §9 item22 requires enforceable pre-H rejection of an inherited exact O monitor/invalid context, or is a trusted adapter precondition under §8, and specify the narrow evidence needed to close that obligation. Do not silently re-label the present source as rejecting such calls. No source/test repair, product adapter/lifecycle wiring, L/V work, or broad audit in that task. It is not started here. STOP.
