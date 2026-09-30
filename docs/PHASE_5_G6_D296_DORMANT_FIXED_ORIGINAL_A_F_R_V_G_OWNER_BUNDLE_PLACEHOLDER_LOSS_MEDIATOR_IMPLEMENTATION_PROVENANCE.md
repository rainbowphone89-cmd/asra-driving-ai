# D296 dormant fixed original-A owner bundle and placeholder-loss mediator — implementation provenance

## Verdict and authority

**IMPLEMENTATION PASS bounded**. GPT-6.1 Sol / Medium. Implements only the D295 A — IMPLEMENTATION READY bounded dormant slice. This is neither live migration nor production activation. Independent implementation/test/CI audit has not started.

Starting main: ec7f765cb10d6a0676014526b6f234f5f29fc21f.
Starting actual tree: 645643c439b0bc60f6ef443c8d6a99a97abfbfe1.
Fresh D294→D295 compare gate: ahead1/behind0/commit1; docs4 only; D295 +250/-0, three prefixes +11/-0 each; source/test/config/policy0.
Mandatory design/handoff/provenance order and current implementation APIs read before changes.
Fresh starting recursive tree456, untruncated, no AGENTS.md; all49 Kotlin main sources fetched and local inspection copies Git-blob-verified.

## Commit, tree and exact scope

| Stage | Commit | Parent | Actual tree |
|---|---|---|---|
| Initial implementation | afe42573326561e1a81b5e8b7e939cbf0fc91d8c | ec7f765cb10d6a0676014526b6f234f5f29fc21f | a3241dfd6db38364349a5acb43e978c4e9c987b2 |
| Missing import correction | 28fe78ec4426e6677cf006992910047fcfb14dd2 | afe42573326561e1a81b5e8b7e939cbf0fc91d8c | e0c37ded0837d006e0f36447fa8e32cbe74c033f |
| Internal invocation accounting/order assertions | 482fff90e2fdab9b4a36848f5ab55daa92489c29 | 28fe78ec4426e6677cf006992910047fcfb14dd2 | af4afd85f1b28237346ac81080152c9ff270615f |
| Literal suffix separator correction; final implementation | 6bf141d487829f7952b813f161e4deabd6a6ccd4 | 482fff90e2fdab9b4a36848f5ab55daa92489c29 | e3a124cb72322e31cd6036f86c147ced7b74c8a4 |

All implementation/test messages omit skip-ci. Correction3 initially generated malformed test expressions through JavaScript replacement-string dollar substitution; correction4 changes only those seven expressions to literal Kotlin substringBefore('$'). No closed API incompatibility or scope expansion was needed.

Start→final implementation: ahead4/behind0, commits4, exactly2 changed blobs, deletions0.
- app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt: +215/-0 (214-line private dormant block plus process-context import).
- app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/DormantOriginalAOwnerBundlePlaceholderMediatorTest.kt: NEW +850/-0; exactly25 source @Test declarations, not a per-class execution count.
Final blobs: MainActivity cac5de5b8f50677a743da2a354fabad6345715a0; focused test 40898f5029b5f51e6160e5c978862a16d514e397.
Fresh final recursive tree untruncated; compared every blob against start: only these two differ; none deleted.
Fresh final all49 main sources read: other48 byte-identical. Removing exactly the added block/import restores MainActivity byte-for-byte to start.
Thus existing D293/D290/D287 helper bodies, closed cores, existing tests, configurations and policies unchanged.
Final source/test readback verified against submitted content. Docs closeout is a separate docs4-only skip-ci commit whose parent is the final implementation; its own SHA is verified in the final report, not self-referenced here.

## Fixed composition and once publication

| Immutable bundle field | Meaning |
|---|---|
| activity | Weak original A only |
| observation | Weak original O only |
| context | Explicit trusted X; canonical future placement or isolated tests |
| custody | One F=LegacyActivityHostCustody for this A/O/X |
| presentation | One R=LegacySdkInitPresentationCustody bound to exact F/A/O |
| identity | One navigation-only V=LegacyViewAttachmentIdentity |
| guard | One G=LegacyViewMutationExclusion for this original canvas writer stack |

Private slot starts null. Factory requires actual lane, originalActivity===this, exact O, no inherited O monitor and slot null; publishes once. Same-A replacement refuses; new A receives distinct F/R/V/G.
No factory R.begin, G.tryAcquire, V.begin/commit, H activation, L issuance, SDK or canvas construction.
No raw/canvas/current-r/current-g/SDK object/transport cache in bundle. Native port is field-free; port supplied invocation-locally.
Future canonical placement after super.onCreate and before shell remains a design obligation, NOT implemented.

## Acceptance, bootstrap and runtime

Entry authenticates exact slot/weak A/O/current O/F-X/R binding and actual lane, with no inherited O monitor. NOT_ACCEPTED transfers no R ownership and performs no G acquire/release or physical work.
Accepted invocation owns exact caller r terminal responsibility. It tries only fixed G once; busy refuses, retires accepted r and never releases occupied foreign g.
Captured canvas is never retargeted. Full freshness repeats exact binding/core identities/R/G/canvas and applicable H/L plus local empty/retirement state.
Immediately before canonical H.effectAtDelivery: Thread.holdsLock(O)==false; no O acquisition or external seam intervenes. O monitor spans no H or physical effect.
PRE_RESUME_EMPTY requires strict fresh INACTIVE and actual logical emptiness independently authenticated by the original binding. No fake H activation/L issuance/D290 empty result.
Lifecycle progression/clear completion/unknown clear cannot revive bootstrap. Runtime requires canonical CURRENT; genuine empty uses actual D290 AlreadyDenied(GENUINE_EMPTY), allowing no L only when no selected-old attachment.
Selected-old branch captures exact L locally; requires current L throughout retirement and remaining physical work.

## D290 retirement and refusal boundary

Actual runtime chronology for supported exact NO_ENTRY/ONWARD:
capture → deny → same barrier/local-denial proof → exact old t retire(RETIRED) → conditional own record/raw clears → complete(ticket,null) once → same RetiredExact plus actual absence → placeholder.
Successful exact token denial through own record/raw clears contains no external seam. Old fields/token are never restored.
ONWARD uses existing exact VIEW retirement/pair/endpoint evidence; does not borrow NO_ENTRY host sweep. D290 completion must actually resolve the selected obligation; no history-clean receipt fabricated.
Attachment-only MISSING_ENDPOINT_PROVENANCE, raw-only/record-only/mismatch/foreign provenance refuse physical0 and preserve ambiguous state.
Existing pending/barrier/debt refuse without steal, broad abort or debt erase.
Hidden direct V pending producers are outside the private sole-D287 paired-frame placement bound. No generic V pending inspection/reset API or parallel navigation algorithm added.
Foreign successor root/pair/scope/endpoint/token/raw/record remains protected by exact conditional checks; never resolve a latest-A/latest endpoint.

## Physical sequence and loss matrix

Invocation-local native preparation preserves existing placeholder message intent: RGB(130,145,156), 18sp, centered TextView.
Full freshness → prepare → full freshness → FrameLayout.LayoutParams(-1,-1) → full freshness → remove → full freshness → add → full freshness → exactly one local parent getter → full freshness → DISPLAYED.

| Failure/loss point | Allowed entered effect/residue | Next action and disposition |
|---|---|---|
| Before prepare | None | physical0; refuse |
| Prepare/params or pre-remove loss | Prepared local object only | remove0/add0; refuse |
| Remove throw/post-remove loss | Canvas may be empty/partial | add0; refuse |
| Pre-add loss | Empty canvas may remain | add0; refuse |
| Add throw/post-add loss | Local TextView/residue may remain | No extra remove; no DISPLAYED |
| Parent mismatch/throw/final loss | Added residue may remain | Refuse; no extra effect |
| Busy G | Existing writer unchanged | Retire accepted R only |
| Terminal failure | No normal success receipt | Propagate; later finally still attempted |
| Fatal VM/ThreadDeath | Entered effects may persist | Rethrow after best-effort finally |

No queue/retry/timer/restore/compensating add/extra remove/fallback loop. DISPLAYED proves only bounded exact local physical parent placement, not SDK/history cleanup or navigation authority.
No status/location/UI/log/map/SDK/lifecycle settlement added. No placeholder token, V.begin/commit, pending frame production or navigation record publication.

## Terminal order and evidence

Nested finally: selected exact obligation bookkeeping → accepted exact R.retireExact(r) → own G.releaseExact(g), if acquired.
Guard remains held through physical seams and selected bookkeeping; logical loss never auto-releases G.
Pure selected-denial cleanup only touches exact own token/record/raw under selected barrier proof; does not perform external completion.
Bookkeeping throw still attempts R/G; R throw still attempts own G; cleanup failures cannot be swallowed into DISPLAYED.
Stale exact identities cannot alter successors. Fatal behavior is best-effort finally, not transactional recovery.

## Focused source test mapping

Tests call actual private factory/mediator and existing D290/D287/root algorithms by reflection; do not duplicate a placeholder algorithm.
Controlled effect Proxy gives deterministic histories and loss seams. Factory cores are wrapped with test-only spies for terminal/fault injection and substituted in the same test bundle by reflection; no product setters exist.
Native test uses actual Robolectric MainActivity without onCreate and actual FrameLayout/TextView.
Kotlin internal JVM suffix is normalized only for invocation-name counts; typed Mockito verifies actual methods. InOrder assertions verify R before G, and selected bookkeeping before R/G on throwing path.

| Source test | Actual assertion scope |
|---|---|
| factoryPublishesOnceWithoutIntervalsOrActivationAndNewAHasDistinctCores | Actual factory publishes once without opening R/G/V intervals or activating H/L; new A has distinct cores with shared isolated X. |
| factoryRejectsForeignOriginalOwnerAndInheritedMonitorBeforePublication | Foreign A/O and inherited O monitor refuse before publication. |
| foreignBundleAndReconstructedCoreCombinationsNeverTransferR | Foreign slot/bundle and reconstructed core combinations do not transfer R responsibility. |
| staleRWrongOAndLostWeakOriginalRejectWithoutCleanup | Stale R, substituted O and cleared weak original references reject without cleanup. |
| actualOffLaneAndInheritedOMonitorRejectFactoryAndMediator | Actual worker lane and inherited O monitor reject; no G acquire or caller-R retirement. |
| bootstrapFreshInactiveNoLineageDisplaysWithoutNavigationToken | Fresh inactive bootstrap displays with empty navigation state, no lineage, no token and unchanged H. |
| bootstrapCannotReviveAfterAnyLifecycleProgressionOrUnknownClear | Start/pause/stop/resume/destroy/unknown clear/active transitions cannot revive bootstrap. |
| runtimeRequiresCurrentButAllowsEmptyWithoutLineage | Runtime inactive refusal and actual D290 GENUINE_EMPTY display with no L; residue may be removed. |
| nativePortPreservesMessageAppearanceAndRealFrameParentWithNoLiveOnCreate | Actual native TextView/FrameLayout message, color, text size, gravity, -1/-1 params and parent; no onCreate. |
| busySharedGuardConsumesOnlyAcceptedRAndDoesNotReleaseOccupiedPermit | Busy G consumes accepted R but never releases occupied permit. |
| nestedPlaceholderBusyAndCompetingWriterCannotAcquireHeldG | Nested placeholder and competing writer cannot acquire held G; outer loss suppresses remaining effects. |
| attachmentOnlyAndAmbiguousRawRecordRefuseAndPreserveAllOriginals | Attachment-only and ambiguous raw/record cases preserve state with physical0. |
| pendingAndExistingBarrierRefuseWithoutStealOrDebtErase | Pending frame and existing selected debt barrier preserved, no steal or broad cleanup. |
| noEntryRetiresExactTokenBeforeOwnFieldsAndBeforePlaceholderEffects | Actual NO_ENTRY D290 exact token retirement observed before raw/record clears and physical work. |
| onwardViewCompletionPreservesSdkDelegatesAndDoesNotBorrowHostSweep | Actual ONWARD pair/endpoint VIEW retirement; no host sweep and SDK delegate values preserved. |
| unresolvedOnwardDropKeepsDebtAndNeverPreparesPlaceholder | Unresolved onward drop preserves barrier/debt and suppresses all placeholder preparation. |
| completionLossOrForeignSuccessorStopsPhysicalWithoutErasingSuccessor | Actual endpoint completion seam substitutes R/H/L/canvas/token/raw/record/root/pair/endpoint; preserves successors. |
| physicalLossAtEachSeamStopsNextEffectAndDoesNotAutoReleaseGuard | R/H/V/canvas/logical loss at prepare/remove/add/parent seams suppresses next effect while G stays held. |
| selectedOldLineageLossAtEachPhysicalSeamNeverReissuesNavigationOrRetries | Selected-old L loss at every physical seam suppresses remaining effects; no lineage reissue or retry. |
| ordinaryPhysicalThrowsAndParentMismatchLeaveOnlyEnteredEffects | Ordinary prepare/remove/add/parent throws and parent mismatch retain only entered effects/residue. |
| terminalRThrowStillAttemptsGReleaseAndCannotReturnDisplayed | R terminal throw propagates after G-release attempt; cannot report DISPLAYED. |
| bookkeepingThrowStillAttemptsExactRThenGAndLeavesSelectedDebt | Selected bookkeeping throw still attempts exact R then G, preserves unresolved selected debt. |
| staleExactTerminalIdentitiesCannotAlterSuccessors | Stale exact R/G cleanup cannot alter later identities. |
| fatalPhysicalFailurePropagatesAfterBestEffortTerminal | ThreadDeath/VirtualMachineError propagate after best-effort nested finally; no fatal transaction guarantee. |
| shapeIsPrivateImmutableAndPortHasExactlyThreeEffects | Bundle/port/result private, immutable seven-field shape and three effects only. |

## Actual execution and CI chronology

| Head | Run / job (attempt1) | Actual result |
|---|---|---|
| afe42573326561e1a81b5e8b7e939cbf0fc91d8c | 36731768400 / 109942968552 | Backend479/0 PASS; source compile FAIL (missing process-context import); Android tests/assemble/upload not completed |
| 28fe78ec4426e6677cf006992910047fcfb14dd2 | 36732236721 / 109944635366 | Backend479/0 PASS; source/test compile PASS; Android 1,173 tests completed,17 failed (new test invocation-name counters); assemble/upload skipped |
| 482fff90e2fdab9b4a36848f5ab55daa92489c29 | 36734070897 / 109951019920 | Source compile PASS; test compile FAIL (malformed literal suffix expressions); tests/assemble/upload skipped |
| 6bf141d487829f7952b813f161e4deabd6a6ccd4 | 36734206877 / 109951490844 | Backend479 passed/0 failed; unfiltered Android unit PASS; source/test Kotlin compile PASS; debug assemble PASS; upload quota FAIL; overall FAILURE |

Final exact existing workflow commands: gradle -p app/android :app:testDebugUnitTest --stacktrace and gradle -p app/android :app:assembleDebug --stacktrace.
Final logs show compileDebugKotlin, compileDebugUnitTestKotlin and testDebugUnitTest executed, then BUILD SUCCESSFUL in 2m21s; assembleDebug executed, BUILD SUCCESSFUL in29s.
The successful final log does not expose a total/per-class executed count; none inferred from the earlier failed run or source declarations.
Final job unit step success, build step success, upload step failure; all other completed required steps success. Overall run/job FAILURE is not relabeled green.
Exact upload error: Artifact storage quota has been hit. Artifacts API total_count0, artifacts[]; uploaded artifact0. No quota-only rerun or workflow modification.
Decoded logs for all four heads, final run/job metadata and empty artifacts response were read. APK assemble PASS is not a claim that a downloadable APK exists.
[Final CI run](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36734206877).

No local Gradle/kotlinc execution; no filtered invocation; no test XML readback. Per-class executed counts are not claimed. Source count25 is structural only. Full unfiltered CI includes new focused tests and unchanged D290/D293/F/R/V/G regressions.
JVM/Robolectric/mock evidence does not prove real-device timing, arbitrary future unmediated writers, callback/lifecycle integration, Kakao vendor behavior, live atomic migration or final G6 activation.
Physical phone0; provider0; AWS changes0; secret reads0; real Kakao constructor execution0. No production activation.

## Fresh product inventory

Fresh all49 main-source inventory at final implementation:
- Factory declaration only: product caller0.
- Bundle has one construction expression inside dormant uncalled factory: live product construction0.
- Placeholder mediator declaration only: product caller0.
- Native placeholder port declaration only, no main-source instantiation: live construction0.
- D293 install adapter declaration only: product caller0.
- D290 retirement and D287 attachment helpers now composed only by dormant helpers, not reachable live product callers: live product caller0.
- Existing attachNavigationViewSafely/showCanvasPlaceholder remain reachable and byte-identical; this change does not mediate them.
- No added V producer or changed D293 caller count. Global all-writer mediation remains OPEN until separately authorized atomic migration.

## Preserved global states and stop boundary

Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE.
D293 CLOSED bounded after D294; D290 CLOSED after D291; D287 CLOSED after D288; prior bounded closures preserved.
INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED.
D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED.
Global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN.
Real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED.
Strict one-escape is insufficient for final V1.

Exactly one NEXT EXACT TASK: **D297 — GPT-6.1 Sol / High — POST-D296 DORMANT FIXED ORIGINAL-A F/R/V/G OWNER BUNDLE + PLACEHOLDER-LOSS MEDIATOR INDEPENDENT IMPLEMENTATION / TEST / CI AUDIT ONLY — NOT STARTED**.
D296 stops here. No D297 audit, SDK/lifecycle/live placement/migration or activation started.
