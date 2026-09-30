# D290 — Dormant private exact old-custody retirement proof / two-phase result / unresolved-debt barrier provenance

Date: 2026-09-30 KST. Requested development profile GPT-6.1 Sol / Medium.
Starting main: `26721dea996e92ca05bc78c93274149a282cb0df`.

## 1. Result and bounded scope

**IMPLEMENTATION / CI UNIT+COMPILE+BUILD PASS bounded. Independent audit NOT STARTED. Production activation NO. Full physical adapter implementation/design closure NO.** This implements only D289 §10's private proof/result/barrier prerequisite. It does not repair live physical publication, implement a physical adapter, or authorize vendor/device/product activity.

Initial implementation [007a3a7f04a2fea5455c4b1d1744868ea0579709](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/007a3a7f04a2fea5455c4b1d1744868ea0579709); final implementation [31edae97bef2832fe31d8ef116467bcc0ccf1412](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/31edae97bef2832fe31d8ef116467bcc0ccf1412). Both source/test commits intentionally omit [skip ci].

The first exact-head CI compiled but failed 15 existing regressions: 14 OriginalAPort fixtures still used the six-argument Pair constructor; one root test reconstructed retired=false without reconstructing the two new external-completion flags. The correction preserves assertions, supplies the original fixture record, restores those modeled flags, and removes an unnecessary added original-root requirement from publishExact. Publication retains its historical guarded semantics plus the new endpoint provenance. No closed-core semantic change, weakened assertion, test removal, quota-only rerun, or vendor/device run.

## 2. Start gate, policy and reads

Remote main matched the exact required start. Independent `e9adcec2b3abdceeadd43e9f652cfa675c9dbddf` → start compare: ahead1/behind0, docs4 only: D289 +317/-0, CURRENT_HANDOFF/TEST_STATUS/FUEL_CONTRACT +11/-0 each. Unexpected source/test/config/policy delta NO. Recursive tree untruncated; AGENTS.md absent.

MASTER and PHASE MODEL EXECUTION PLAN both Version1.6. Development policy ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE. Ordinary bounded implementation/tests uses Sol/Medium. Policy/migration docs unchanged.

Mandatory order: MASTER → PHASE MODEL → HANDOFF → D289 → D288 → D284 → D250 → D251; then targeted current MainActivity root/record/pending/pair/scope/endpoint/dispose/transfer/accepted body/retire/H debt/port; HI/E/Slots/C/P/FirstStart/V/F/H; targeted current root, HI, E, Slots, SDK SlotPort and D287 tests. OriginalAPortTest was additionally read because the full regression exposed the Pair constructor fixture dependency. No broad historical G6 re-audit.

## 3. Exact source/test delta and preservation

Paths below are relative to app/android/app/src/.

| File | Delta from starting main | Scope |
|---|---:|---|
| main/kotlin/com/rainbowphone89/asra/MainActivity.kt | +402/-37 | Private proof/result/barrier; root retirement separation; Pair construction/publication provenance and exact drop witness; lexical slot facts; H lane/no-O gate |
| test/kotlin/com/rainbowphone89/asra/action/DormantOldCustodyRetirementProofTest.kt | +712/-0 | New focused Robolectric class, 35 actual methods |
| test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt | +3/-0 | Original record argument in ownPair; two state-fixture additions in the pre-marker reconstruction |
| test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOriginalAPortTest.kt | +3/-1 | Construct original fixture record from its fixed early tuple and pass it to Pair |

Cumulative compare ahead2/behind0. Root91 retained; 90 test bodies unchanged, one adds only two fixture-state assignments; all prior assertions preserved. Removing the three fixture additions yields the exact original root test file. All14 OriginalAPort test bodies unchanged; removing the record fixture adaptation yields its exact original file. Focused35 uses an isolated root/transport/typed SDK-property fixture; no production test hooks.

Whole recursive-tree comparison has these four changed blobs only and no removals. Every closed-core source/test, KNApplication, Gradle/Manifest/workflow/config/policy/migration blob is unchanged. D287 begin/bind/freshness/finish/cleanup segment, immutable attachment-record declaration, and live onCreate/lifecycle/attach/placeholder/SDK/guidance section are byte-for-byte unchanged.

## 4. Pair construction and publication provenance

Old Pair: key/root/claim/mode/weak view/weak trip plus publicationUsed.
New Pair adds only:
- immutable exact CustodyAttachmentRecord, passed as the root's original private attachment in acceptedFinalBody;
- nullable one-time WeakReference<LegacyGuidanceHostIngress>, private setter.

markPublished(endpoint) allocates the weak link before changing fields and establishes latch+link in the same field-only main-lane decision. Guarded publishExact still requires original lane, current exact pair/key, empty endpoint slot, active/composing exact scope and exact raw/trip facts. Duplicate publication refuses; foreign endpoint cannot overwrite the link. No latest-record reconstruction, strong endpoint cache in Pair, new registry/history, SDK getter or callback.

These links prove construction/publication identity, not endpoint liveness, current H/V, SDK-slot cleanliness, physical membership/removal, or new launch/entry permission. Actual root-null ONWARD transfer is tested through the existing accepted source, not manufactured only from a raw field.

## 5. Private capture, ticket, result and barrier

Three MainActivity-private entry methods: captureDormantOldCustodyRetirement(F,V), denyDormantOldCustodyRetirement(ticket), completeDormantOldCustodyRetirement(ticket,expectedPending). Each name occurs once in production source: definition only; product callers0.

Ticket fields: weak activity, exact record/root/pair/scope/endpoint/binding, selected NO_ENTRY or ONWARD_VIEW kind. Raw A/O/view are retained through existing weak record references; no scalar identity, function/callback, SDK port/proxy/guidance cache, R/r or G/g. It is provenance, never a lease.

Result variants:
| Variant | Meaning |
|---|---|
| Captured | Exact state classified; successor raw work not permitted |
| DeniedPendingCleanup | Local denial confirmed and exact barrier installed; external obligations remain |
| RetiredExact | All selected bounded postconditions confirmed; not whole SDK/H/physical cleanliness |
| AlreadyDenied | GENUINE_EMPTY means no old obligation; other already-denied state is not completion permission |
| Unresolved | Exact unfinished/ambiguous obligation blocks continuation |
| ForeignOrRefused | Wrong lane/identity/substitution refuses, successor mutation0 |

One nullable Activity field oldCustodyRetirementBarrier holds one ticket plus reason, exact drop outcome, local-denial/completion attempt/confirmation facts. No collection, timer, resolver, queue, history or reset API. It is published before any external retirement seam. Legacy NO_ENTRY retire also publishes its bounded obligation before cleanup when the exact visible owner/record is present, preventing lost debt when its root slot disappears.

While barrier exists, new capture returns Unresolved even if fields/token later become null. Completion is once-only after local denial; wrong ticket cannot mutate/clear current barrier. Clearing requires same current barrier and boundedCompletionConfirmed set only after selected postconditions and successor checks. A stale barrier or unconfirmed current barrier cannot clear it. Duplicate Unit retirement is never converted into permission.

## 6. Conservative classification and ownership

Genuine empty checks record/raw/root/pair/scope/endpoint/pending/barrier absence, supplied fixed V.currentToken null, original lane and canonical host eligibility. Token-only/raw-only state is Unresolved. Record-only, different raw, foreign canonical tuple/root/record/pair or weak raw loss refuses without broad clearing. Existing pending is neither stolen nor aborted.

Capture uses published attachment freshness without a parent/SDK getter; current exact record/V/H/L/raw and original weak A/O are checked. Root proves immutable attachment===record internally. Pair must reference that record, exact raw/trip/root/claim/mode; endpoint must be its exact one-time publication. NO_ENTRY additionally authenticates root's exact returned endpoint/binding against its prepared/claim markers. An active lexical final installer refuses. A consumed NO_ENTRY winner refuses before borrowed cleanup. Unproved attachment-only/missing-owner domains remain conservatively unresolved.

Normal ONWARD root-null/producer-null pair+endpoint is not EMPTY. Pair provenance plus immutable sealed binding/proxy-key and installed/armed epoch facts classify the transferred owner. Pair provenance does not itself assert future effect eligibility. Foreign/missing endpoint link refuses without touching the endpoint.

## 7. Local denial and external completion

NO_ENTRY phase1 publishes the barrier, sets retired/cuts root continuations/captures gate/debt and nulls capsule under only the root lock; clears captured raw capsule references outside that lock. P retirement, exact C disarm/no-entry confirmation and applicable E revoke occur after that lock. No endpoint detach/port/H/widget call under it. A consumed/disarm loser cannot pass localDenialConfirmed.

ONWARD phase1 publishes VIEW loss in the exact epoch without setting WeakIngress.detached or stealing detach's CAS. Phase2 selects detach(VIEW), never PRE_ENTRY_FAILURE, NO_ENTRY H drain or pre-entry SDK sweep. E VIEW loss blocks active delivery/voice/end gates without mandatory universal revoke; CONSUMED and reuse history remain. C.disarm(false) is not cleanup/free/reset. Actual proxies may remain in SDK fields; they cannot retarget through the old immutable weak ingress.

Root retirement is split into local snapshot and external completion. Legacy retire() remains Unit, same disposition ownership/external order and once/no-retry behavior. Duplicate retired root cannot erase stored debt/barrier. NO_ENTRY external order remains endpoint disposal → gate failure → P retirement → C disarm → exact H/O drain → owned Activity-slot cleanup. ONWARD legacy root still skips NO_ENTRY obligations.

Detach true establishes transition/capsule denial, not whole cleanup; false/throw/missing provenance is conservative Unresolved. The private real port records exact selected drop success/refusal on the same barrier, and the helper independently checks captured Activity slots. A remaining old field or unconfirmed drop blocks completion; any foreign successor is preserved. No broad delayed null, record/raw/V mutation, or physical removal is performed by this helper.

NO_ENTRY validates local root/P/C denial, sticky endpoint cleanup state, exact host outcome, completed installer and source-issued SDK-slot facts. sdkSlotCleanupRequired is set by the rightful installer before calling Slots.install; sdkSlotCleanupConfirmed comes only from that original lexical complete cleanup report. No new SlotPort is stored or reconstructed, and attemptedMask0/null slots alone never prove clean. Missing/unclean knowledge is Unresolved; conservative P/endpoint states may also veto. Foreign delegates remain under unchanged own-only cleanup. Recovery-after-denial calls0; C FREE/whole-clean receipts0.

H debt retains exact owner stamp/process/generation/root/claim/original marker and stored outcome. Pending/acquiring/unknown/not-cleared/refused-stale never satisfies completion. Actual original lane is required and immediate !Thread.holdsLock(exact O) precedes H.fail. No fallback O, owner lock spanning H, or automatic retry. A later explicit exact outside-O drain proves only its host portion; it does not reset the barrier.

The optional expectedPending frame is invocation-local, supplied by a future outer caller after D287 begin/record/raw denial. Helper compares its exact original A/O/V/H/L and preserves it; outer caller still owns all R/G/p freshness. The focused bridge test invokes D287 only from test code. D290 production starts/commits/aborts no V install and changes no D287 declarations.

## 8. Actual focused methods and requested matrix

| Alias | Actual method |
|---|---|
| F01 | `genuineEmptyIsNoObligationAndNeverAnArbitraryRetiredReceipt` |
| F02 | `tokenWithoutVisibleSlotsCannotBecomeEmpty` |
| F03 | `rawOnlyIsUnresolvedWithoutExternalCleanup` |
| F04 | `recordOnlyAndDifferentRawAreRefusedWithoutClearingAnything` |
| F05 | `lostWeakRawIsUnresolvedWithoutGuessing` |
| F06 | `existingPendingIsNeitherStolenNorAborted` |
| F07 | `exactRootRecordCaptureDenialAndNoEntryCompletionAreSeparate` |
| F08 | `foreignRecordForSameRawCannotAuthenticateRoot` |
| F09 | `foreignRootAndCanonicalHolderSubstitutionCannotRetire` |
| F10 | `actualPairCarriesOriginalRecordAndOneWeakPublishedEndpoint` |
| F11 | `guardedPublicationCannotReplaceEndpointOrItsWeakLink` |
| F12 | `onwardRootNullViewRetirementKeepsSdkSlotsAndHostClaim` |
| F13 | `consumedOnwardHistorySurvivesDisarmFalseAndViewLoss` |
| F14 | `missingPairEndpointProvenanceNeverUsesLatestSlot` |
| F15 | `foreignOnwardEndpointIsPreservedBeforeAnyDenial` |
| F16 | `activeLexicalInstallerCannotBeBorrowed` |
| F17 | `detachTrueWithDropFalseOrThrowKeepsBarrierAndExactSlots` |
| F18 | `alreadyDetachedIsAmbiguousAndNotRetiredExact` |
| F19 | `detachThrowRetainsDebtWithoutRetry` |
| F20 | `barrierCannotBecomeEmptyWhenVisibleFieldsDisappear` |
| F21 | `staleOrUnfinishedBarrierCannotBeClearedByIdentityGuess` |
| F22 | `localDenialAndBarrierPrecedeEndpointSeamWithoutRootLock` |
| F23 | `inheritedMonitorRefusesBeforeHostAndExplicitDrainCannotEraseBarrier` |
| F24 | `pendingOrRefusedStaleHostDebtNeverBecomesRetiredExact` |
| F25 | `noEntryMissingLexicalSlotOutcomesPreservesForeignDelegate` |
| F26 | `lateCompletionPreservesEveryForeignSuccessorFieldAndToken` |
| F27 | `legacyUnitAndDuplicateRetireDoNotForgeTypedPermission` |
| F28 | `missingEndpointAfterDenialIsNotAnIndependentDropReceipt` |
| F29 | `lostWeakOriginalAfterCaptureLeavesStickyExactDebt` |
| F30 | `legacyPendingMonitorDebtSurvivesExplicitOutsideDrain` |
| F31 | `offLaneCaptureRefusesWithoutHostOrOwnerMutation` |
| F32 | `foreignProducerScopeIsPreservedOnLateCompletion` |
| F33 | `futureOuterPendingCanSeparateDenialFromExternalCompletionWithoutHelperInstalling` |
| F34 | `consumedWinnerInNoEntryRootCannotBorrowExternalCleanup` |
| F35 | `ticketResultAndSingleBarrierHaveOnlyReviewedPrivateShape` |

| Obligation | Evidence | Limits |
|---|---|---|
| T1–T4 empty/raw/record/pending | F01–F06 | Token-only also refuses; mocks, not device canvas |
| T5–T6 sticky/exact barrier | F20–F21,F27,F30 | Replacement while unresolved is forbidden; stale identity clear tested instead |
| T7–T8 exact root/canonical | F07–F09,F34 | Reflection substitutions are adversarial fixture access only |
| T9–T10 Pair/publication | F10–F11 | Actual root source plus duplicate guarded publication |
| T11–T14 ONWARD/VIEW/no borrowed cleanup | F12–F16,F13 | Actual transfer/SDK properties; F13 consumes C locally, not vendor entry |
| T15–T17 detach/drop ambiguity | F17–F19,F28–F29 | F17 models hidden drop false/throw; F19 spies exact endpoint; no device race claim |
| T18–T21 denial/legacy/failed endpoint | F22,F27,F30; existing root91 | Modeled exact NO_ENTRY endpoint false/throw; lock/P/barrier assertions before seam |
| T22 host debt/lane | F23–F24,F30–F31 | Inherited-O refusal before H; explicit drain remains only host evidence |
| T23 successor preservation | F26,F32,F33 | Root/pair/scope/endpoint/record/pending/raw/token exact refusal; bridge frame preserved |
| T24 six-slot ownership | F25 plus unchanged HI/Slots/SDK tests | F25 models missing issued capability and foreign delegate; actual own-only core regressions unchanged |
| T25 consumed history | F13,F34 plus unchanged E/Slots cases | No C FREE/reuse reset/borrowed NO_ENTRY receipt |
| T26–T28 result/barrier/ticket shape | F35 | Private structure/weak originals/no forbidden direct fields; no heap/GC proof |
| T29 R/G helper calls | Production source inventory; F33 retained outer interval | Store/call counts0, not physical adapter finally implementation |

Unchanged Epoch case16ExactOrdinaryDeliveryIsSerialAndRevalidatesAfterLoss explicitly starts active delivery, applies VIEW loss and refuses held/next delivery. This supplements the focused ONWARD/PREPARED denial test; a pre-entry claimDelivery(null) alone is not represented as proof of a prior active delivery.

Source suite counts: focused35/root91/OriginalAPort14/HI61/E36/Slots19/SDK12/D28723 =291 annotations in those files. Counts are source inventory, not separately fetched per-class XML pass counts. Full unfiltered CI covers the unit source set; no separate focused invocation or individual XML retrieval.

## 9. Exact-head CI and execution boundary

Final [Android Foundation run36684957183 / job109788566427 / attempt1](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36684957183/job/109788566427). Run head and checkout both `31edae97bef2832fe31d8ef116467bcc0ccf1412`.

| Gate | Result |
|---|---|
| Backend model interpreter | SUCCESS; tests479/pass479/fail0 |
| compileDebugKotlin | Executed, SUCCESS at07:41:19 UTC |
| compileDebugUnitTestKotlin | Executed, SUCCESS at07:42:09 UTC |
| Full :app:testDebugUnitTest | SUCCESS; BUILD SUCCESSFUL in2m6s |
| Existing selected regressions | Covered by successful unfiltered full unit; no individually retrieved XML |
| :app:assembleDebug | SUCCESS; BUILD SUCCESSFUL in27s |
| APK artifact upload | FAILURE: Artifact storage quota has been hit |
| Artifacts | Empty; no downloadable uploaded APK |
| Workflow/job overall | FAILURE solely at upload |

Initial run36684279505/job109786427509 at007a3a7f compiled and executed1118 tests with15 failures. It is not PASS evidence. The corrected final run is separate, not a rerun; no quota-only rerun.

Local Java17 exists but Gradle/Android SDK does not: local test/build PASS claimed0. CI executes backend/full Android unit/compile/build. Vendor/device executions0. Mockito/Robolectric does not prove vendor lifecycle, real parent/canvas semantics, all-writer mediation, physical adapter or activation.

## 10. Fresh product inventory and unchanged physical gap

All49 main Kotlin files were fetched at start, the edited MainActivity was inventoried, and final recursive remote tree confirms every other main source unchanged. Reachable product classification:

| Surface | Count |
|---|---:|
| New capture/deny/complete retirement helper product callers | 0 |
| G/V/R/F/X/L/P/S product callers | 0 each |
| begin/bind/finish product callers | 0 each |
| Production startup issuer / enterInit | 0/0 |
| Live KNNaviView construction / live field publication | 1/1 |
| Navigation canvas remove/add | 2/2 |
| Direct product delegate setters | 6 |
| Legacy INIT / NEW | 1/1 |
| Direct startWithTrip / startWithoutTrip | 0/0 |
| New helper physical view operations / parent reads | 0/0 |
| Recovery-after-denial | 0 |
| Durable R/r/G/g storage in ticket/barrier | 0 |
| Helper presentation.retireExact / guard.releaseExact | 0/0 |
| New V installation operations | 0 |

Existing private root/pair/port plumbing is dormant; it is not a live caller. Original live ctor/config→field→remove→add→ignored map resume→ready UI chronology remains unchanged. Known stale physical publication/writer mediation OPEN; physical adapter NOT IMPLEMENTED. Placeholder/lifecycle/SDK/guidance wiring deferred. No closed-core API, model runtime, clean production issuer, active reinit or consumer activation.

## 11. Preserved states, docs closeout and exactly one next task

Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE. D287 CLOSED bounded after D288; D285 CLOSED bounded after D286; D282 CLOSED bounded after D283; D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. INIT D252 READY bounded +D267/D269 +D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation/G6-ACTIVE/G6-EXEC OPEN; real-call authorization/production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

This provenance plus newest minimal additive prefixes in CURRENT_HANDOFF/TEST_STATUS/FUEL_CONTRACT is a docs4-only [skip ci] closeout. Historical text preserved. Actual docs SHA/remote main reported after exact tree/parent/readback verification; no invented self-reference.

Exactly one NEXT EXACT TASK, NOT STARTED:

**GPT-6.1 Sol / High — POST-D290 DORMANT PRIVATE EXACT OLD-CUSTODY RETIREMENT PROOF / TWO-PHASE RESULT AND UNRESOLVED-DEBT BARRIER HELPER INDEPENDENT AUDIT ONLY**

Do not start that audit, a physical adapter, lifecycle/placeholder migration or live wiring in this Work. STOP.
