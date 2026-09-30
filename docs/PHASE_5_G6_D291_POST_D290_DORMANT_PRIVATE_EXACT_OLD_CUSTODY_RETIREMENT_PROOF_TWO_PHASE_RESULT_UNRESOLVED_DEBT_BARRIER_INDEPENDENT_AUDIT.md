# D291 — POST-D290 private exact old-custody retirement independent audit

## 1. Decision and authority

**Verdict A — PASS bounded. Concrete source/test defect NO. D290 private retirement proof / two-phase result / unresolved-debt barrier CLOSED bounded after D291.**
This establishes D289 §10's missing private prerequisite, not physical adapter implementation readiness or production activation. **Physical adapter implementation ready NO; production activation ready NO.**

Repository: rainbowphone89-cmd/asra-driving-ai. Independently verified starting remote main: 750771df9b6ac54a74878bc72ce2647723d16a0b. Audit date: 2026-09-30 UTC. Work type: GPT-6.1 Sol / High routine post-implementation independent audit; no runtime activation assertion.

Fresh reads in mandatory order: ASRA_V1_MASTER_DEVELOPMENT_PLAN.md, ASRA_V1_PHASE_MODEL_EXECUTION_PLAN.md, ASRA_CURRENT_HANDOFF.md. Both policy documents remain v1.6; development ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE. Then full D290 provenance, D289, D288 and narrow D250/D251 evidence; historical closure is preserved rather than broadly re-audited.

Fresh recursive trees were untruncated. Starting commit's actual tree is 63c749a8f617352aa9a36e1cc35bc82803ec1990; its 450 entries exactly match the initial head-addressed tree inventory. Freshly read all49 Kotlin main files; no AGENTS.md found in the repository inventory. Independently read actual changed source/test bodies and relevant inherited bodies. Existing CI logs/steps/artifacts were retrieved, not rerun. No source/test/build/device/vendor execution or successor work in D291.

## 2. Exact commit comparisons

| Compare | Ahead/behind | Independently observed files |
| --- | --- | --- |
| 26721dea996e92ca05bc78c93274149a282cb0df → 007a3a7f04a2fea5455c4b1d1744868ea0579709 | 1/0 | MainActivity +404/-37; new DormantOldCustodyRetirementProofTest +712/-0; OriginalRootLaunchCustodyTest +1/-0 |
| 007a3a7f04a2fea5455c4b1d1744868ea0579709 → 31edae97bef2832fe31d8ef116467bcc0ccf1412 | 1/0 | MainActivity +0/-2; LegacyGuidanceOriginalAPortTest +3/-1; root test +2/-0 |
| 31edae97bef2832fe31d8ef116467bcc0ccf1412 → 750771df9b6ac54a74878bc72ce2647723d16a0b | 1/0 | D290 provenance +205/-0; CURRENT_HANDOFF, TEST_STATUS and current PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT each +12/-0 |
| Base → final implementation | 2/0 | Exactly4 files: MainActivity +402/-37; focused test +712/-0; root test +3/-0; OriginalAPort test +3/-1 |

**Unexpected diff NO.** Base→starting-main recursive blob delta exactly8 expected files, deletion0. Closed cores, other source/tests, KNApplication, Gradle, Manifest, workflow, model policies and migration plan blobs unchanged. D291 closeout is a separate docs4-only additive change.

## 3. Independent CI and correction reconciliation

| Evidence | Initial implementation | Final implementation |
| --- | --- | --- |
| Run / job / attempt | [36684279505](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36684279505) / 109786427509 / 1 | [36684957183](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36684957183) / 109788566427 / 1 |
| Head and checkout | 007a3a7f04a2fea5455c4b1d1744868ea0579709 | 31edae97bef2832fe31d8ef116467bcc0ccf1412 |
| Backend | 479 tests,479 pass,0 fail | 479 tests,479 pass,0 fail |
| Kotlin main/unit compilation | Executed 07:34:03 /07:34:59 UTC | Executed 07:41:19 /07:42:09 UTC |
| Full unfiltered Android unit task | 1118 completed,15 failed; BUILD FAILED 2m11s | :app:testDebugUnitTest SUCCESS; BUILD SUCCESSFUL 2m6s at07:42:32 UTC |
| Assemble | Skipped | assembleDebug SUCCESS; BUILD SUCCESSFUL 27s at07:43:00 UTC |
| Upload/artifacts | Skipped /empty | Failed: Artifact storage quota has been hit /empty |
| Overall workflow/job | FAILURE | FAILURE solely artifact-upload quota; unit/compile/build pass bounded |

Initial exact15 failed bodies:14 LegacyGuidanceOriginalAPortTest methods failed with NoSuchElementException at fixture line438 because the reflection helper still sought the old six-argument OriginalPair constructor:
- remainingTypedFamiliesForwardOnlyOriginalReferences FAILED
- staleDropCannotEraseSuccessorEndpoint FAILED
- routeFamiliesUseExactOriginalW FAILED
- wrongPairAndReplacementViewDenyBeforeEffects FAILED
- voiceQueryAndFinishOnlyForwardToOriginalView FAILED
- focusAndRecognizerReplacementNeverClearOrForwardStaleWill FAILED
- voiceWillKeepsOpaqueRevisionAndDoesNotReleaseOnFinish FAILED
- replacingRevisionDuringTtsStopPreventsWillForward FAILED
- productionPortHasNoCheckpointOrPayloadField FAILED
- copiedStartObservationAndLocationHaveOnlyScalarOutput FAILED
- lossDuringExactViewCallStopsNextPresentation FAILED
- locationCopyRejectsLossDuringSdkGetterAndAcceptsCopiedCoordinates FAILED
- exactPublicationProducerAndDetachAreOneWay FAILED
- firstGetterFailureAndFinalTripReplacementNeverForwardStart FAILED
- OriginalRootLaunchCustodyTest.modeledArmedPreMarkerEndpointReplacementVetoesAndSweepsLocally failed with AssertionError at initial line1595: reconstructed retired=false owner still retained retirementExternalAttempted=true from its previous actual ONWARD retirement, so expected reconstructed NO_ENTRY H cleanup did not run.

Corrective commit 31edae97 removed exactly two production lines from publishExact: a current root-slot requirement and extra root pair/binding proof gate. OriginalAPort fixture now constructs the exact nine-field attachment and passes it into the new pair; the one reconstructed root fixture resets retirementExternalAttempted and retirementExternalFinished alongside retired=false. No assertions deleted/relaxed; no test bodies removed.

The 14 reflection failures explain fixture adaptation, not proof that removing a production gate is safe. Independent source comparison and caller authority analysis in §4 separately establish that removal's bounded safety. Final full unit success covers compilation/discovery, but no separate focused invocation, per-class XML, or final exact total-pass count is claimed. Source annotation counts are not individual executed passes. D291 CI rerun/local unit/build/vendor/device counts all0.

## 4. Pair construction and publication authority

Old pair: key, root, claim, mode, weak view, weak trip plus one-shot publicationUsed. New pair: same six constructor values plus immutable exact CustodyAttachmentRecord; retains one private-set weak publishedEndpoint and the existing private-set latch. Actual acceptedFinalBody passes its original immutable attachment, not a current/latest lookup. All pair construction sites/fixtures were reconciled.

markPublished(endpoint) first rejects a used latch, allocates weak reference, then records latch/link in the same field-only publication decision. Guarded publishExact keeps original main lane, exact pair/key, empty endpoint slot, exact active/composing scope, current raw view and alive trip gates; duplicate publication cannot overwrite either endpoint slot or weak provenance.

**Corrective publication-condition removal: SAFE bounded, no authority regression found.** Final publishExact equals historical base publishExact byte-for-byte after normalizing markPublished(endpoint) to markPublished(). The removed root-slot/pair/binding check was newly added extra retirement proof, not historical publication authority. Actual private HostIngress compose still uses exact prepared assembly/reconcile/fresh checks before/after publication, covering C/E/H/L/V, original O/parent, pair and producer. Accepted source retains fixed original root and validates it before compose. No external seam intervenes between publication's field checks and decision. Private pair provenance is construction evidence, not a new general authorization API. CI success alone was not used for this finding.

## 5. Private proof, result and debt shape

Ticket has exactly8 final constructor fields: weak activity, exact record, optional exact root, pair, scope, endpoint, binding, and NO_ENTRY/ONWARD_VIEW kind. Raw A/O/view are weak through the fixed record; existing exact core references are allowed obligation references. No direct raw SDK proxy/guidance/SlotPort, callback, scalar marker reconstruction, durable R/G or latest resolver. Snapshot/ticket is not a lease.

Results exactly6: Captured, DeniedPendingCleanup, RetiredExact, AlreadyDenied, Unresolved, ForeignOrRefused. RetiredExact means only selected bounded postconditions completed; not whole SDK/H/physical cleanliness, C FREE, once/no-reuse enforcement or install permission. AlreadyDenied(GENUINE_EMPTY) means no old obligation; other denial is not continuation permission.

Reasons exactly16: GENUINE_EMPTY, EXISTING_BARRIER, EXISTING_PENDING, WRONG_LANE, LOST_ORIGINAL, RAW_RECORD_MISMATCH, MISSING_OWNER, FOREIGN_SUBSTITUTION, MISSING_ENDPOINT_PROVENANCE, ACTIVE_INSTALLER, HOST_DEBT, ENDPOINT_UNRESOLVED, DROP_UNCONFIRMED, SDK_SLOT_DEBT, LOCAL_CLEANUP, EXACT_VIEW_RETIRED. Some enum names do not need an individually exercised branch to establish the distinct actual outcome predicates; no global clean Boolean is inferred.

One nullable original-A-local barrier holds exact ticket plus reason, drop(NOT_CALLED/EXACT_DROPPED/REFUSED), completionAttempted, boundedCompletionConfirmed and localDenialConfirmed. Collections/registry/history/queue/timer/reset/retry0. One helper-completion latch and existing root-external-attempt latch constrain separate existing owners; neither grants retry authority.

## 6. Capture and identity proof

Barrier checked first, even if every visible field/token subsequently disappears. Then actual main lane and no pending frame. Genuine empty requires no record, raw, root, pair, scope, endpoint or V token and canonical current H through original F/A/O; no inherited O at H seam. It does not inspect or certify canvas physical emptiness. Raw-only/token-only unresolved; record-only/different raw/freshness mismatch refused; missing weak raw LOST_ORIGINAL. Existing pending never stolen/aborted.

Published attachment freshness validates exact original main lane, weak A/O/raw, current record/canvas, F→process/H/canonical holder/current L/V/t and no inherited O immediately before H. Capture performs no parent/SDK getter. Root internally verifies original A and immutable attachment identity. Pair verifies record identity, raw view, alive trip, claim H, claim root/pair root and, if root survives, exact root key/claim/mode. Foreign same-raw record/root/canonical holder cannot borrow authority.

Active/composing scope or root finalVisiting refuses ACTIVE_INSTALLER; no lexical installer cleanup authority is stolen. NO_ENTRY requires exact untransferred root and no consumed/reuse winner. ONWARD requires exact pair+weak published endpoint even when root slot is null; absence of root alone is insufficient. Exact binding checks proxy binding, sealed identity and mode, attempt ownership, installed/armed epoch. There is no raw-only endpoint classification or latest endpoint fallback.

## 7. Two-phase denial and selected completion

deny requires absent barrier and exact pre-denial fields, publishes barrier, then selected local denial. NO_ENTRY root-local irreversible denial/snapshot happens under its owner lock; capsule clear and P retirement/C disarm/E revoke happen outside. No endpoint/port/H/widget seam is under the root owner lock. Failed prepared denial retains sticky Unresolved; localDenialConfirmed set only after selected denial succeeds. ONWARD denial calls only E.lose(VIEW); it does not manually set detached CAS, invoke PRE_ENTRY_FAILURE, drain H or sweep six slots.

complete requires same barrier/ticket, confirmed local denial, alive ticket/record weak originals, no unexplained disappearance of captured endpoint, exact pre-fields and no previous completion attempt. It latches attempt before external work. NO_ENTRY invokes exact owner completion and requires retirementUnresolvedReason null: no active installer/sticky cleanup/failed endpoint; external finished; no acquiring/in-flight H; exact stored H clear outcome or closed no-claim proof; required SDK outcomes confirmed; no unresolved compose endpoint/binding; P retired; C PREPARED/disarmed/no reuse/no cleanup failure. P TRANSFERRED or a terminal-but-not-retired P may conservatively veto even apparently absent physical fields. This allowed fail-closed state is not a promise all NO_ENTRY states complete.

SDK required fact is set before the lexical Slots.install call; confirmation only from rightful lexical finally's actual cleanup allClean report. Attempt mask, null getter, unavailable port, explicit H drain or root Unit return cannot synthesize it. No new SlotPort retained, no D250 recovery after denial, and no private recovery generalized. Existing cleanup does own read→re-read→compare-own clear→readback; foreign delegate survives and sticky E/C failure remains. SDK mock CALLS_REAL_METHODS evidence tests typed field behavior without real vendor init.

ONWARD completion calls exact detach(VIEW); requires report.detached=true, actual detached bit, E VIEW loss, selected original-A absence and actual exact drop witness. HostIngress detach true proves CAS/logical denial only; swallowed false/throw drop is not completion. C.disarm false after CONSUMED does not reopen C or imply failure requiring FREE. No NO_ENTRY H drain or six-slot sweep; inert SDK proxies and H claim may remain.

Actual private dropExact records witness only if current barrier ticket pair/endpoint exactly match its own pair and supplied endpoint. Wrong lane/current endpoint gives REFUSED on that exact barrier and preserves successor. Successful exact drop clears exact endpoint, only matching pair/scope and pending voice; gives EXACT_DROPPED. It does not clear record/raw/V/SDK/H/physical fields. Completion independently requires selected root/pair/scope/endpoint absence and witness when endpoint captured. False/throw/missing/already-detached/ambiguous outcomes retain barrier, with no automatic retry. Fatal VM/ThreadDeath retains debt then rethrows.

Field matching accepts old record/raw/token or selected absence, fixed original A/O and no inherited O, exact pending identity, and exact selected pre-slots. Completed state requires the four old custody slots absent. Foreign successor field/token refuses before mutation; conditional owner clears cannot erase a successor. With expectedPending, old raw/record must already be denied and invocation-local pending A/O/V/H/L exact. This is only a bridge: outer caller owns R/G/p validity, fresh H/canvas checks, every external seam and physical sequence. Helper never starts/aborts/installs V or changes raw/record/token.

## 8. Root compatibility, legacy debt and host seam

D287 begin/bind/finish source segment and nine-field CustodyAttachmentRecord are byte-identical to base. Closed R/V/G/F/H/L/C/E/P/Slots/HostIngress/FirstStart cores unchanged. Root split retains historical external order: exact endpoint disposition→existing gate fail→P retirement→C disarm→H debt drain→exact own scope/pair/root clears→capsule clear. Local retirement first irreversibly sets retired and clears retained continuation/factory/reply/route/final command fields, snapshots gate and exact H debt; no external work under owner lock.

Legacy retire remains Unit, one local denial and at most one exact external attempt; duplicate no-op cannot forge typed permission or erase unfinished debt. It creates barrier only for its exact original NO_ENTRY record/root on actual main lane with no existing barrier, before external completion. ONWARD keeps historical gate/exact root/capsule disposition and skips NO_ENTRY endpoint/H/six-slot ownership. Legacy clears barrier only when exact selected postconditions and captured endpoint witness confirmed; stale/foreign/rootless state cannot create arbitrary debt or clear a later barrier.

H acquiring/attempting/pending/in-flight/unknown/not-cleared/REFUSED_STALE keeps debt. drain uses exact owner stamp/process/H/root/claim/marker and live weak A/O; no fallback. Actual lane guard and immediate !Thread.holdsLock(original O) precede exact H.fail; no O acquisition/external seam between them and no owner monitor spans H. An explicit later outside-O drain can complete only H portion: legacy barrier localDenialConfirmed remains false and selected SDK/endpoint/other obligations cannot be erased by that drain. F23's outside-O typed complete legitimately clears its helper barrier; F30 directly proves the distinct legacy drain-only limit.

## 9. Dormancy and main-file caller inventory

Fresh all49 main Kotlin files: capture/deny/complete retirement methods each appear once as private declarations; D287 begin/bind/finish each declaration only. Product calls0. Dormant production clean-baseline issuer and enterInit have definitions/internal support only, no live product caller. F/X/H/L/P/R/V/G and mediation/settlement surfaces retain their existing dormant/internal core use; no new live wiring. No helper durable direct R/G fields, R-retire or G-release call; no physical constructor/config/remove/add/parent/map/UI/placeholder operation.

Live onCreate through pre-OriginalAPort source segment is byte-identical to base. Current legacy raw attach has one KNNaviView constructor, one raw assignment, one canvas removeAllViews/addView; placeholder one removeAllViews/addView. Existing six live delegate assignments and one legacy initWithGuidance/one guideNewDestinations branch remain unchanged. Separate dormant SDK slot port/init-entry code is not counted as live product authorization. Direct guidance-start mediation added0. KNApplication/Gradle/Manifest/workflow unchanged. Physical adapter not implemented, live SDK/lifecycle/reinit/guidance not modified.

## 10. Actual test obligation mapping and limits

Source counts: focused35, root91, OriginalAPort14, HostIngress61 (includes10 separate InitEntry tests), E36, Slots19, SDK SlotPort12, D287 pending23. Total selected annotations291; not per-class CI execution claims. All35 focused bodies and fixtures, all root91/OriginalAPort14 bodies and narrow inherited retirement/recovery/cleanup bodies were read. Four-column mapping below uses actual assertions, not names alone.

| Frozen obligation | Actual focused test method | What the body directly proves | Limit / supplementary evidence |
| --- | --- | --- | --- |
| Empty is no obligation (F01) | genuineEmptyIsNoObligationAndNeverAnArbitraryRetiredReceipt | After explicit old V retirement and null raw/record, GENUINE_EMPTY; no barrier/getter. | Does not establish physical canvas cleanliness. |
| Token-only cannot mean empty (F02) | tokenWithoutVisibleSlotsCannotBecomeEmpty | Null visible raw/record with surviving token returns Unresolved. | Canonical H empty predicate is also source evidence. |
| Raw-only refusal (F03) | rawOnlyIsUnresolvedWithoutExternalCleanup | Unresolved; raw preserved; getter0. | No inferred raw-only retirement authority. |
| Record/raw mismatch (F04) | recordOnlyAndDifferentRawAreRefusedWithoutClearingAnything | Missing/different current raw refuses; old record/raw unchanged; barrier0. | Identity refusal; no physical cleanup. |
| Lost weak raw (F05) | lostWeakRawIsUnresolvedWithoutGuessing | Explicit weak raw clearing gives LOST_ORIGINAL; raw field preserved. | Explicit clearing, not nondeterministic GC. |
| Existing pending (F06) | existingPendingIsNeitherStolenNorAborted | D287 pending, V pending and held R/G preserved; no abort. | No competing physical install. |
| Separate NO_ENTRY phases (F07) | exactRootRecordCaptureDenialAndNoEntryCompletionAreSeparate | Capture does not retire; denial clears capsule and retires P/disarms C while H pending; completion clears exact H/root/barrier and returns RetiredExact. | C remains PREPARED; record/raw/V token remain. No whole-view retirement. |
| Same-raw foreign record (F08) | foreignRecordForSameRawCannotAuthenticateRoot | Reconstructed same-raw record cannot authenticate original root; no retire. | Reflection creates adversarial test state, not production proof. |
| Foreign root/canonical holder (F09) | foreignRootAndCanonicalHolderSubstitutionCannotRetire | Foreign root then canonical holder substitution refuses; original owner unretired. | Not a direct negative test of every canonical field. |
| Actual transfer provenance (F10) | actualPairCarriesOriginalRecordAndOneWeakPublishedEndpoint | Real root transfer produces pair with original attachment, weak exact endpoint and used latch; duplicate mark false; capture works. | Pair is construction proof, not lifetime authority. |
| Duplicate publication (F11) | guardedPublicationCannotReplaceEndpointOrItsWeakLink | Real guarded publication rejects occupied endpoint; old endpoint and weak link retained. | Other publication gates supplemented by source and existing OriginalAPort bodies. |
| Root-null ONWARD (F12) | onwardRootNullViewRetirementKeepsSdkSlotsAndHostClaim | Real root/producer-null onward; denial sets VIEW loss without detach/revoke; completion detaches; six slots and H claim remain, C PREPARED. | Pre-entry claimDelivery null alone is not causal active-delivery proof; E case16 supplies that. |
| Consumed ONWARD history (F13) | consumedOnwardHistorySurvivesDisarmFalseAndViewLoss | Local C.enter wins; VIEW retirement preserves CONSUMED/reuse true, revoke false and six slots. | No vendor invocation or active started endpoint. |
| Missing endpoint link (F14) | missingPairEndpointProvenanceNeverUsesLatestSlot | Explicit weak published-link loss refuses; latest slot not adopted; old endpoint undetached. | Not a GC experiment. |
| Foreign ONWARD endpoint (F15) | foreignOnwardEndpointIsPreservedBeforeAnyDenial | Foreign slot refuses before denial; verifyNoInteractions(foreign), old endpoint preserved. | No external successor mutation. |
| Active lexical installer (F16) | activeLexicalInstallerCannotBeBorrowed | Capture during guidance getter yields ACTIVE_INSTALLER, barrier0; lexical installation later installs six slots. | Does not inject capture at every physical setter. |
| Detach true / failed drop (F17) | detachTrueWithDropFalseOrThrowKeepsBarrierAndExactSlots | False/throw fake drop: logical detach true, exact slot/barrier persist; one call, duplicate completion adds none; six slots remain. | Fake port does not issue REFUSED witness; real private drop source supplies witness semantics. |
| Already detached ambiguity (F18) | alreadyDetachedIsAmbiguousAndNotRetiredExact | Prior detach with failed fake drop; later completion remains unresolved. | Detached bit alone cannot prove completion. |
| Detach throw (F19) | detachThrowRetainsDebtWithoutRetry | Test spy throws; weak publication link adjusted; one attempt and sticky barrier. | Modeled endpoint failure, not vendor fault. |
| Visible slots disappear (F20) | barrierCannotBecomeEmptyWhenVisibleFieldsDisappear | After failed completion, explicitly clear visible old fields/token; capture still sees same debt barrier. | Central invisible-debt closure; no retry. |
| Exact barrier clear (F21) | staleOrUnfinishedBarrierCannotBeClearedByIdentityGuess | Stale confirmed barrier and current unconfirmed barrier cannot be cleared. | Artificial identity cases, not a legitimate replacement protocol. |
| Denial before endpoint seam (F22) | localDenialAndBarrierPrecedeEndpointSeamWithoutRootLock | Modeled NO_ENTRY endpoint observes root retired, barrier present, P retired and no root lock; denial calls no detach, completion calls once; duplicate retire adds none. | No direct successful NO_ENTRY endpoint cleanup case; conservative source checks remain decisive. |
| Inherited O refusal (F23) | inheritedMonitorRefusesBeforeHostAndExplicitDrainCannotEraseBarrier | Inside O: ForeignOrRefused, H diagnostic unchanged, barrier retained. Outside O: typed complete returns RetiredExact and clears barrier; later drain ALREADY_ATTEMPTED. | Name overstates drain-only barrier limit; this body does not prove it. F30 supplies that separate limit. |
| Host acquiring/stale debt (F24) | pendingOrRefusedStaleHostDebtNeverBecomesRetiredExact | Modeled ACQUIRING or previous REFUSED_STALE H failure leaves HOST_DEBT/barrier. | Modeled states supplement historical actual H cases. |
| Missing lexical SDK outcomes (F25) | noEntryMissingLexicalSlotOutcomesPreservesForeignDelegate | Required=true/unconfirmed prevents RetiredExact; unrelated mock guidance foreign delegate unchanged with no interactions. | Does not directly prove old held-port foreign-slot cleanup; root/HI/Slots/SDK tests supply it. |
| Late successor field preservation (F26) | lateCompletionPreservesEveryForeignSuccessorFieldAndToken | Late foreign root/pair/endpoint/record/pending/raw each causes refusal while exact new field and existing token/barrier survive. | Loop retains old token, not a newly installed successor token; source token guard and inherited root tests supply successor-token evidence. |
| Legacy Unit is no permission (F27) | legacyUnitAndDuplicateRetireDoNotForgeTypedPermission | SDK-required legacy retirement leaves debt; duplicate Unit call does not clear it; capture Unresolved, C PREPARED. | No typed permission from Unit. |
| Missing endpoint is no receipt (F28) | missingEndpointAfterDenialIsNotAnIndependentDropReceipt | Captured endpoint disappears before complete: DROP_UNCONFIRMED, undetached endpoint and barrier. | Null slot alone not drop witness. |
| Lost originals after capture (F29) | lostWeakOriginalAfterCaptureLeavesStickyExactDebt | Explicit record weak A/O/raw loss each leaves LOST_ORIGINAL and barrier. | Separate ticket weak-A loss branch is source evidence. |
| Drain does not erase legacy debt (F30) | legacyPendingMonitorDebtSurvivesExplicitOutsideDrain | Legacy retire under O leaves no H outcome and barrier; exact outside-O drain clears H only; capture/duplicate retirement preserve barrier. | Direct drain-only limit absent from F23. |
| Wrong real lane (F31) | offLaneCaptureRefusesWithoutHostOrOwnerMutation | Bounded worker/join and error accounting: WRONG_LANE; no H diagnostic/owner/barrier mutation. | No unbounded worker or sleep/GC timing. |
| Foreign producer scope (F32) | foreignProducerScopeIsPreservedOnLateCompletion | Late foreign scope causes refusal and remains untouched with barrier. | Identity-local preservation. |
| Invocation-local pending bridge (F33) | futureOuterPendingCanSeparateDenialFromExternalCompletionWithoutHelperInstalling | After denial, actual D287 begin plus modeled raw denial; completion preserves new exact pending V and held R/G, old raw/record null. | R/G acquired after denial in body; does not prove full future physical interval. Helper contains no R-retire/G-release calls. |
| Consumed NO_ENTRY winner (F34) | consumedWinnerInNoEntryRootCannotBorrowExternalCleanup | Local C.enter winner makes capture Unresolved; no owner retirement/barrier/H mutation. | No vendor entry. |
| Private structural shape (F35) | ticketResultAndSingleBarrierHaveOnlyReviewedPrivateShape | Exactly six result classes, eight final ticket fields including weak A, one barrier field, forbidden direct types absent. | Not whole-heap reachability, GC/retention, every durable type or future-proof guarantee; source inspection supplements. |

Inherited source/body supplements: root staleOldCleanupPreservesForeignPairScopeAndEndpoint, oldDebtRefusesAfterNewClaimAndPreservesSuccessorSlotAndToken, failedEndpointDetachKeepsExactUnresolvedIdentityWithoutRetry, throwingEndpointDetachStillClosesLocalLexicalState, unattemptedEndpointDisposesBeforeHostDebtDrain, returnedExactBindingAfterInstallRefusalPersistsAsDeniedObligation and historical H debt bodies; HI recoveryCoreLossAfterGetterStopsNextGetterAndPreservesPrefix, recoveryCannotReopenAlreadyLostCapsule, recoveryConsumedWinnerDuringGetterIsNeverDetachedByBoundary and recoveryPreservesForeignReplacementDuringCleanupAndLatchesDebt; E case16 active held/new delivery denial on VIEW loss, case27 full no-entry obligations, case29 post-enter refusal; Slots postEntryCleanupNeverMakesFreeOrNoEntryReceipt; SDK foreignIsNeverClearedAndNullIsNotAnOwnClear and recoveryRealPortCannotReinstallAfterDetachButCanClearOwn. Existing consumedCapsuleNull root test models capsule transfer, not C.enter winner.

Root assertion weakening NO: all91 retained,90 bodies byte-identical, one body receives only2 fixture-state resets; entire file equals base after removing exactly3 fixture additions including original attachment constructor argument. OriginalAPort assertion weakening NO: all14 bodies unchanged; entire file equals base after exact constructor fixture adaptation. No production test hooks, reflection-as-production authentication, sleeps/GC timing, unbounded workers, real SDK/device test or new closed-core API.

## 11. All66 requested audit questions

PASS bounded in this table means the narrow obligation has source/test evidence with the stated limits; it does not label an initially failed workflow successful.

| Question | Disposition | Independent evidence / qualification |
| --- | --- | --- |
| 1. Final delta | PASS bounded | §2 exact net4; no unexpected files. |
| 2. Initial CI failure | PASS bounded | §3: 1118 completed /15 failed; compilation executed; backend479/0. |
| 3. Corrective exactness | PASS bounded | §3: source -2, OriginalAPort +3/-1 fixture, root +2 fixture; no assertion weakening. |
| 4. Publication removal | PASS bounded | §4 safe bounded restoration; exact historical gate equality after markPublished argument normalization. |
| 5. Pair shape | PASS bounded | §4 six constructor fields become seven; adds exact attachment and one weak endpoint field; existing one-shot latch. |
| 6. Attachment provenance | PASS bounded | §4 acceptedFinalBody uses original immutable root attachment. |
| 7. Weak endpoint provenance | PASS bounded | §4 guarded field-only publication fixes same endpoint once. |
| 8. Pair provenance limit | PASS bounded | §4 no V/H liveness, C-free, SDK receipt or authority upgrade. |
| 9. Ticket shape | PASS bounded | §5 eight final references/kind; weak raw through fixed record; no direct SDK port/R/G/callback cache. |
| 10. Result variants | PASS bounded | §5 six distinct private variants. |
| 11. Result semantics | PASS bounded | §5 only selected confirmed completion produces RetiredExact; all other outcomes refuse continuation except genuine no-obligation distinction. |
| 12. Reason enum | PASS bounded | §5 exact16 reasons, no whole-clean Boolean. |
| 13. Barrier shape | PASS bounded | §5 one nullable A-local debt with fixed ticket and five state facts; collection0. |
| 14. Barrier first | PASS bounded | §6 deny publishes barrier before endpoint/H/SDK seams; legacy path before its external completion. |
| 15. Barrier reentry | PASS bounded | §6 barrier checked before empty/pending/lane capture; visible disappearance cannot hide it. |
| 16. Barrier clear | PASS bounded | §6 current identity plus bounded confirmed selected postconditions; no reset/retry. |
| 17. Genuine empty | PASS bounded | §6 no record/raw/root/pair/scope/endpoint/token plus canonical current H and no barrier/pending. |
| 18. Raw/record mismatch | PASS bounded | §6 raw-only/token-only unresolved; record weak loss unresolved; differing raw/freshness refused. |
| 19. Existing pending | PASS bounded | §6 capture refuses; pending not stolen or aborted. |
| 20. Attachment freshness | PASS bounded | §6 original main lane, exact weak A/O/raw, F-process-H-holder-L-V/t, no inherited O before H; no parent getter. |
| 21. Root-record proof | PASS bounded | §6 private owner A and immutable attachment identity. |
| 22. Pair/root proof | PASS bounded | §6 exact attachment/raw/trip/H/root and surviving root key/claim/mode relation. |
| 23. Active installer | PASS bounded | §6 active/composing scope and finalVisiting refuse; no lexical authority theft. |
| 24. Classification | PASS bounded | §6 untransferred exact root NO_ENTRY; otherwise require exact pair/endpoint transferred proof; root absence alone insufficient. |
| 25. NO_ENTRY winner | PASS bounded | §6 consumed/reuse winner refuses before cleanup. |
| 26. ONWARD binding | PASS bounded | §6 exact proxy binding, sealed identity/mode, attempt ownership, installed/armed E. |
| 27. Deny order | PASS bounded | §7 no barrier plus exact pre-fields, publish debt, selected local denial. |
| 28. NO_ENTRY local denial | PASS bounded | §7 local owner snapshot/denial under root lock; capsule clear and P/C/E denial outside root lock; no endpoint/H/widget under lock. |
| 29. ONWARD local denial | PASS bounded | §7 E.lose(VIEW) only; no detached CAS, PRE_ENTRY_FAILURE, H drain or six-slot sweep. |
| 30. Local confirmation | PASS bounded | §7 set only after selected denial; failed prepared denial stays sticky. |
| 31. Complete prechecks | PASS bounded | §7 same ticket/barrier, local confirmation, alive weak originals, no unexplained endpoint disappearance, exact fields, unattempted. |
| 32. Completion once | PASS bounded | §7 latch before first external completion; duplicate refuse; no loop. |
| 33. NO_ENTRY completion | PASS bounded | §7 exact owner completes; unresolved reason must be null across endpoint/sticky cleanup/H/SDK/external/P/C facts. |
| 34. SDK slot facts | PASS bounded | §7 required before lexical install; confirmed only lexical own cleanup allClean; no retained new port/recovery. |
| 35. Foreign delegate | PASS bounded | §7 existing D250/D251 compare-own cleanup preserved; foreign sticky; capability absence not clean. |
| 36. ONWARD completion | PASS bounded | §7 exact detach VIEW + true report + detached bit + VIEW loss + A-local drop/post-fields; skips H/SDK cleanup. |
| 37. Consumed history | PASS bounded | §7 disarm false allowed after enter; CONSUMED/reuse history preserved; never C FREE. |
| 38. Detach true limit | PASS bounded | §7 logical CAS only; not independent drop/H/SDK/physical receipt. |
| 39. Drop witness | PASS bounded | §7 actual private drop writes EXACT_DROPPED or REFUSED only exact current barrier pair/endpoint. |
| 40. Drop postcondition | PASS bounded | §7 exact endpoint/pair/scope absence plus actual witness; false/throw/missing/already-detached retain debt. |
| 41. Drop successor | PASS bounded | §7 different endpoint/pair untouched; no broad raw/record/V clearing. |
| 42. Field matcher | PASS bounded | §7 same original or selected absence; completed four old custody slots absent; successor/pending/token foreign refuses. |
| 43. Pending bridge | PASS bounded | §7 expectedPending invocation-local fixed A/O/V/H/L; requires raw/record denied; outer owns R/G/p freshness and physical sequence. |
| 44. D287 unchanged | PASS bounded | §8 byte-exact helper segment and nine-field record; no changes to core R/V/G. |
| 45. Root split | PASS bounded | §8 local deny/snapshot then historical endpoint→gate→P→C→H→own fields→capsule external order. |
| 46. Legacy compatibility | PASS bounded | §8 Unit, local denial, one external attempt, sticky exceptions/debt, no typed physical permission. |
| 47. Legacy barrier creation | PASS bounded | §8 exact original NO_ENTRY main-lane root/record only; barrier before external; no foreign/rootless debt fabrication. |
| 48. Legacy barrier clear | PASS bounded | §8 only exact confirmed selected postconditions; inherited-O debt cannot clear via later drain alone. |
| 49. Host debt | PASS bounded | §8 acquiring/in-flight/unknown/not-cleared/stale refuse; exact stored H outcome or closed no-claim proof required. |
| 50. No-O/main lane | PASS bounded | §8 actual lane guard, immediate !holdsLock(O) before H.fail, no O/owner lock spans H. |
| 51. Weak loss | PASS bounded | §6/§7 lost weak A/O/raw refuses; no latest fallback. |
| 52. Stale successor | PASS bounded | §7 exact pre/post guards and conditional own clears preserve fields, tokens and H stale winner. |
| 53. Invisible debt | PASS bounded | §6 barrier-first remains unresolved after visible fields/token vanish. |
| 54. No retry/reset | PASS bounded | §5/§8 registry/queue/history/timer/retry/reset0; two independent once latches are refusal, not retry authority. |
| 55. No R/G | PASS bounded | §5/§9 direct durable ticket/barrier R/G0; helper R-retire/G-release calls0. |
| 56. No physical work | PASS bounded | §9 helper constructor/config/remove/add/parent/map/UI/placeholder operations0. |
| 57. Product caller0 | PASS bounded | §9 fresh49 main files; helper and D287 begin/bind/finish definitions only; no live calls to dormant issuer/enterInit/mediation. |
| 58. Live path unchanged | PASS bounded | §9 byte-exact onCreate through pre-OriginalAPort live segment; old raw attach/placeholder/delegates/INIT/NEW untouched. |
| 59. Actual35 mapping | PASS bounded | §10 all35 bodies mapped in four columns; no method-name-only proof. |
| 60. Structural limits | PASS bounded | §10 F35 exact direct field/class checks only, supplemented by source; no heap/GC/vendor proof. |
| 61. Root preservation | PASS bounded | §10 current91; whole file equals base after removing exactly3 fixture additions; assertions unchanged. |
| 62. OriginalAPort preservation | PASS bounded | §10 current14; exact fixture-only adaptation restores base file; assertions unchanged. |
| 63. Initial failure roots | PASS bounded | §3 14 obsolete six-arg constructor reflection failures + one root fixture external-attempt state mismatch; production extra gate also corrected. |
| 64. Final CI | PASS bounded | §3 exact run/job/head; backend/unit/compile/assemble pass; quota upload/overall fail; no separate focused run or XML. |
| 65. Docs closeout | PASS bounded | §12 audit +3 minimum prefixes; historical text/policy/migration/source/tests unchanged; skip-ci. |
| 66. Evidence boundary | PASS bounded | §11 bounded private correctness; SDK/H/physical/C-free/product activation not established. |

No missing frozen D289 §10 prerequisite found. Conservative unresolved paths, artificial fixture substitutions, structural checks, mock ports and selected source supplements are disclosed rather than treated as physical/vendor evidence. No whole-SDK/H clean, C FREE, actual once/no-reuse enforcement, runtime migration, real-call authorization or production activation claim.

## 12. Closeout, preserved states and exactly one successor

D291 writes only this audit plus minimum authoritative additive prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and the repository's current PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md. Historical documents/text preserved; MASTER/PHASE v1.6 and runtime migration unchanged; source/test changes0; commit message includes [skip ci]. Exact remote main/parent/tree/docs4 content and all-other-blob preservation are verified after publication; resulting commit is reported in the final response, not self-referenced inside its own immutable blob.

Preserved: development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE. D287 CLOSED bounded after D288; D285 after D286; D282 after D283; D278 after D280. D275/D272/D268-F1, D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. INIT D252 READY bounded +D267/D269 +D270 PASS bounded. NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. Fuel OFF; planning_dispatch false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation/G6-ACTIVE/G6-EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

**NEXT EXACT TASK — GPT-6.1 Sol / High — POST-D290 / D289 DORMANT PHYSICAL VIEW-INSTALL ADAPTER EXACT RETIREMENT + EXTERNAL-SEAM IMPLEMENTATION-READINESS RECONCILIATION DESIGN / EVIDENCE AUDIT ONLY. NOT STARTED.**

Earliest remaining prerequisite: freeze actual D290 capture→deny→outer D287 begin/raw denial→complete(expectedPending) against D289's invocation-local R/G/p, current H/canvas and pre/post external-seam checks, selected postcondition/terminal refusal matrix and available SDK lexical owner. Helper closure does not by itself establish this complete outer physical sequence or all NO_ENTRY completion branches. Therefore direct physical adapter implementation ready NO. No alternate successor selected; no implementation/live wiring started.

**STOP.**
