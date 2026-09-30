# D287 — Dormant per-Activity view attachment pending frame / H+L+R+V+G helper extension provenance

Date: 2026-09-30 KST. Model policy: GPT-6.1 Sol / Medium.
Starting main: `b4b9fd3cc2e76a50882785e85a3928bb12f13321`.
Implementation: `425c0dbb18fde4b537d1e4c3731518cc88131ec7`.

## 1. Gate, policy, scope and outcome

**Implementation/tests PASS bounded for dormant helper extension. Production activation NO. Independent audit NOT STARTED.**
Initial remote main exactly matched the required SHA. Independent precondition compare `230e98efeeddbf84afcd254270be9fd47e146223` → starting main: ahead1/behind0, docs4 only (+11/-0 for three prefixes, new D286 audit +153/-0), source/test/config0, unexpected diff NO.

MASTER and PHASE MODEL EXECUTION PLAN both Version 1.6. Ordinary bounded implementation/deterministic tests use GPT-6.1 Sol / Medium. Policy docs and runtime model/config were not altered. Development policy ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE.

Requested ordered reads completed: MASTER → PHASE MODEL PLAN → HANDOFF → D286 → D284 → D285 → D283; targeted MainActivity pending/record/helper/root factory; F/R/V/G/X/H/L source; relevant OriginalRoot/F/R/V/G tests. Older G6 work was not broadly reopened.

Implementation compare starting main → implementation: ahead1/behind0, exactly production1/tests2, no docs/config changes in implementation commit, no [skip ci]. The complete recursive tree confirmed every other blob unchanged; source content readback of all three edited files matched exactly.

| Changed file | Delta |
|---|---|
| MainActivity.kt | +112/-49; only three imports and the pending/helper block |
| DormantViewAttachmentPendingFrameTest.kt (new) | +458/-0;23 source @Test methods |
| OriginalRootLaunchCustodyTest.kt | +61/-56;91 source @Test methods retained |

All nine named closed core sources (F/R/V/G/X/H/L/P/S), existing core tests, KNApplication, Gradle, Manifest and workflows unchanged. MainActivity remainder from CustodyLaunchInputs onward, including root factory, live attach, placeholder, initializeKakaoNavigationSdk, lifecycle and guidance execution, is byte-for-byte unchanged. Existing CustodyAttachmentRecord declaration is byte-for-byte unchanged. No new authority/state core or registry.

## 2. Pending frame shape and canonical begin

Old PendingCustodyAttachment: weak A/O/view + process/H/holder/L/V/p (nine fields), raw weak view mandatory at construction.
New: same canonical fields plus transient exact F/R/r/G/g; nullable weak raw slot initially absent (fourteen meaningful fields). Activity/O remain weak. View is bound weakly exactly once; null means never bound, while a cleared WeakReference remains a consumed bind slot. Private setter and bindOnce prevent same/different replacement through the supported helper. No raw result/error, callback, collection, history, queue or process-result state. Reflection/source verify shape, not GC/leak freedom.

Old begin signature required (raw view, process, generation, holder, L, V). New private signature:
`beginDormantCustodyAttachment(F, R, r, G, g, L, V): Boolean`.
It derives X=F.context, process=X.hostOwner, H=F.generation, holder=X.lineageHolder. No alternative process/H/holder input or reconstruction. A=this and O=activeGuidanceObservation; R exact match plus H effect validate those exact originals. Authentic fixed per-A R/V/G placement remains the trusted future caller premise; this slice creates no product slots or callers.

Before V begin: real onCustodyLane, no existing pending frame, R.matches(r,F,A,O), G.owns(g), canonical holder.matchesCurrent(L), immediate !Thread.holdsLock(O) → canonical process.effectAtDelivery(H,null,null,A,O)==CURRENT. No external seam/O acquisition between that gate and H entry. Each core call returns before the next begins; no intentional production cross-core monitor nesting.

Only Begun(p) publishes the single pending frame and clears the old record. Begin does no raw construction/configuration, parent read, canvas mutation or naviView publication/clear; existing naviView is unchanged. One exact V attempt belongs to that frame; bind does not begin another. G is not released and R is not retired.

## 3. Bind and stages

`bindDormantCustodyAttachmentView(expectedPending, exactLocalView)` requires current exact frame, empty slot and constructor-stage freshness. It binds WeakReference(view) only once. Foreign/stale frame, stale R/G/H/L or repeated/cleared-slot bind refuses. Bind performs no field publication, parent/canvas effect or V commit.

Common constructor-stage pending freshness checks exact frame/weak A/O, current O, expected F identity and stored canonical process/H/holder identities, no record, lane, R/r, G/g, current L, V.matchesPending(p,H,L), then immediate no-O→H CURRENT. It works without a raw view. Prepublication attachmentFresh additionally checks bound weak view===local view and exact initialized canvas. It deliberately does NOT require naviView===view; null or different old non-authoritative field is accepted.

Separate publishedCustodyAttachmentFresh checks exact current record's weak A/O/view, naviView relation, no pending, canvas/lane, supplied original F's canonical process/H/holder, current L and V.matchesCurrent(t,H,L), then no-O→H. It does not require R/G after the outer presentation interval ends. This is a bounded identity/eligibility snapshot, not a physical-parent proof or lifetime lease. Future consumer/physical adapter gates remain open.

## 4. Finish, contiguous publication and exact rollback

Private finish still has product caller0 and assumes future caller already installed the bound local raw view. Order:
1. Lane → capture exact pending/bound view/canvas.
2. Full prepublication freshness.
3. Exactly one external view.parent read; require exact canvas.
4. Repeat full prepublication freshness, including canonical F/R/G/H/L/V and lane/no-O gates.
5. Assign invocation-local assignedView and naviView=exact view.
6. V.commitAttached(exact p).
7. On Attached(t), construct the same field-only CustodyAttachmentRecord, clear pending, publish record contiguously.

There is no Android getter/log/post/yield/caller callback between field assignment, commit and record publication; no postcommit parent getter or postcommit attachmentFresh. Parent getter count is one on successful finish, all precommit. Test getter sees token/record/new field absent and cannot reach a second-read failure/loss callback.

Successful finish leaves exact current V token/field/record, pending null, R still matches and G still owns g. Record remains exactly weak A/O/view + process/H/holder/L/V/token (nine immutable fields): no F/R/r/G/g added, no process result/error/callback. Helper R retirement count0; G release count0. Future outer adapter owns exact r retirement and g release after presentation/effects/cleanup.

Failure uses private exact cleanup invoked from finally. If no token returned, abort p only if exact pending still matches. If a token returned, retireExact(t), never abort p instead. Raw rollback requires current frame===captured frame, naviView===this invocation's assigned view and no record; clear only that field and frame. Parent failure before assignment does not newly publish a raw field and does not clear an unrelated preexisting raw candidate. Delayed old cleanup cannot clear successor pending/record/raw or retire successor p/t. R/G/L/P/S are not mutated by cleanup; exact logical V cleanup grants no physical removal receipt.

VirtualMachineError/ThreadDeath are rethrown per existing precedent; finally remains best-effort logical cleanup, not promised transactional recovery from fatal allocation failure. The returned-token/record-failure branch is tested by calling the real cleanup helper with a modeled exact local token/assignment; no production allocation-failure hook or real record-constructor failure injection is claimed.

## 5. Deterministic tests and root regression

New focused class uses Robolectric + Mockito CALLS_REAL_METHODS MainActivity and mock KNNaviView/FrameLayout, reflection only for private helper/frame access and deterministic canonical substitution checks. Canonical fixture uses isolated UNKNOWN X, F=attachOriginal(X,A,O), actual F prepare/completeResume when CURRENT is required, canonical H/process/holder, isolated fake holder success L, R.bindOriginal(F,A,O)/r, one V and one G/g. No production clean issuer/global context or vendor/device invocation. Mock/isolated L success is not actual SDK initialization or active reinit authorization.

| Obligation | Actual test(s) | Direct evidence |
|---|---|---|
|T1|beginBeforeRawCapturesCanonicalTupleAndOnePendingAttempt|Without raw begin; canonical fields exact; weak slot null; second begin refusal; naviView unchanged; R/G retained|
|T2|foreignCustodyBeginRefusesWithoutChangingRightfulState|foreign F refuses; later rightful begin succeeds|
|T3|stalePresentationBeginRefusesBeforeViewAttempt|r1 superseded; begin false; r2 still matches and succeeds|
|T4|foreignAndReleasedGuardPermitsRefuseBegin|wrong G, wrong g and released g separately refuse|
|T5|staleLineageBeginRefusesBeforeViewAttempt|isolated holder invalidates old L; old refuses, new fake L succeeds|
|T6|inactiveHostRefusesUntilExactResumeCompletion|inactive H refuses; real F prepare/completeResume activates|
|T7|inheritedOwnerMonitorRefusesBeginWithoutHostMutation|same-thread synchronized(O) refuses; H diagnostic unchanged; source no-O→H gate|
|T8|rawBindsWeaklyOnceWithoutSecondAttemptOrPublication|one weak bind; same/different/cleared-slot second binds refuse; same p/frame; field/token unchanged|
|T9|bindRejectsEachStalePresentationGuardHostAndLineage|R/G/H/L separately lost before bind; no bound raw or V mutation|
|T10|prepublicationIgnoresRawFieldButRejectsWrongViewAndCanvas|null/different naviView allowed with exact pending raw|
|T11|prepublicationIgnoresRawFieldButRejectsWrongViewAndCanvas|wrong raw/canvas false; rightful p/frame remain|
|T12|prepublicationRejectsRGLossAndForeignCustodyWithoutMutation; substitutedCanonicalProcessGenerationAndHolderAreRejected|stale R/G/foreign F and reflected canonical substitutions refuse|
|T13|parentMismatchAbortsOnlyPendingAndKeepsOuterRG|false, p aborted, token/record/new field absent, R/G retained|
|T14|parentReentrantPresentationLossStopsBeforeFieldAndCommit|mock getter invalidates R then returns canvas; after-check refuses before publish/commit|
|T15|releasedPermitRefusesBeforeParentAndCannotBeReleasedByLogicalReentry|explicit outer release before finish; reads0, field/token0; no invented auto-release|
|T16|finishSuccessPublishesExactUnchangedRecordWithOnePrecommitParentRead|field/view/token exact; pending null; unchanged record tuple; R/G retained|
|T17|finishSuccessPublishesExactUnchangedRecordWithOnePrecommitParentRead; root removedSecondParent cases|exactly one getter; inside getter token/record/field absent; second getter never reached|
|T18|pendingAndRecordHaveOnlyReviewedFieldsAndWeakRawSlot|pending exact14 fields; weak raw; record exact9 immutable fields, weak3, no R/G|
|T19|parentMismatchAbortsOnlyPendingAndKeepsOuterRG; ordinaryParentThrowCleansPendingWithoutRetiringPresentationOrGuard|ordinary refusal/throw keeps exact G; fixture outer finally releases|
|T20|same ordinary-failure tests|R still matches unless externally invalidated; helper retireR0|
|T21|delayedPendingCleanupCannotClearSuccessorFrameRawOrToken; returnedTokenCleanupRetiresExactTokenInsteadOfAbortingAndPreservesSuccessor|exact old p/t cleanup cannot damage successor pending/raw/token/record; root tests also use later R/G interval|
|T22|OriginalRootLaunchCustodyTest|91 methods preserved;82 bodies identical; signature/seam-dependent9 adapted|

Additional focused evidence includes foreign/stale frame bind, inherited-O finish refusal, ordinary parent throw, canonical process/H/holder substitution, returned-token cleanup and published-stage validity after outer R/G retirement. Twenty-two requested obligations are grouped across23 actual methods; no prediction of one method per obligation.

Commit-refusal regression uses bounded inherited H-monitor coordination: after the pre-parent snapshot, the mocked parent getter starts a worker holding the test-only H monitor; after main blocks at its subsequent H read, worker aborts exact p. Production then reaches commit refusal after assignment and rolls back the exact field/frame. Worker result/error/join are checked; no sleeps/GC timing or production instrumentation. This adversarial reflected test schedule is not permission for nested production core locks or a cross-core atomic lease.

G-loss parent reentry is not manufactured by unconditional unlock. T15 explicitly releases the outer exact permit before finish and proves refusal before parent/publication. Logical R/H/L/V loss itself has no G-release edge.

OriginalRootLaunchCustodyTest retains91 methods.82 method bodies are byte-for-byte unchanged. Five direct begin invocations use the new canonical fixture sequence; one stale-pending test and three former second-parent tests are adapted to the removed seam/exact delayed cleanup contract. Fixture now derives process/H/holder from isolated F/X, begins before weak bind, and releases R/G as test-owned outer delivery work. Removed postcommit second-parent cases now prove one precommit read and exact successor protection; they do not claim the deleted external seam remains. Unrelated root/delegate/admission assertions are preserved. Source counts: focused23 + root91 + V28 + R9 + G11 + F19 =181 across the requested suites.

## 6. Exact-head CI and execution limits

[Android Foundation run36673471381](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36673471381), job109753288709, attempt1.
Run head and checkout log both exact `425c0dbb18fde4b537d1e4c3731518cc88131ec7`.

| Evidence | Result |
|---|---|
| Backend model-interpreter contracts | SUCCESS;479 pass /0 fail |
| Full Android unit | SUCCESS; gradle -p app/android :app:testDebugUnitTest --stacktrace |
| compileDebugKotlin | Executed successfully during unit command |
| compileDebugUnitTestKotlin | Executed successfully during unit command |
| testDebugUnitTest | BUILD SUCCESSFUL in2m7s |
| assembleDebug | SUCCESS; BUILD SUCCESSFUL in30s; source compile then UP-TO-DATE |
| Upload debug APK | FAILURE: Artifact storage quota has been hit |
| Artifact listing | Empty; no downloadable APK claimed |
| Workflow/job overall | FAILURE; upload is the only failed step |

Local Gradle unavailable: no local focused/full/compile/assemble PASS claimed. New focused/root/related suites are in the normal unit source set covered by the successful unfiltered CI, not separately filtered invocations or individually retrieved XML. Aggregate CI does not supply per-method report inspection. No CI rerun for quota; vendor/device execution0, provider/runtime calls0.

Robolectric/mock parent/reentry/monitor evidence is deterministic JVM integration only. It does not prove real Kakao constructor/parent behavior, device main-thread reentrancy, actual canvas installation, real placeholder handling or all-writer physical mediation.

## 7. Product and raw inventories

| Product callers | Count |
|---|---:|
| G / V / R / F / X | 0 /0 /0 /0 /0 |
| L / P / S | 0 /0 /0 |
| begin / bind-view / finish helpers | 0 /0 /0 |
| Startup clean issuer / enterInit | 0 /0 |

Dormant helper operations/type references and test reflection invocations are not product callers. Source tree still has49 main Kotlin files. All other blobs unchanged; mechanical inventory and exact unchanged remainder preserve the following relevant live sites:

| Raw live product site | Count |
|---|---:|
| KNNaviView construction | 1 |
| naviView=view | 1 product site; separately one new dormant finish assignment |
| Navigation canvas remove/add | 2 /2 |
| Direct typed guidance delegate setters | 6 |
| Legacy INIT/NEW | 1 /1 |
| Direct startWithTrip/startWithoutTrip | 0 /0 |

Live attachNavigationViewSafely raw constructor→field→remove/add chronology and showCanvasPlaceholder remain unchanged; known defect deliberately OPEN. initializeKakaoNavigationSdk, lifecycle handlers and guidance execution remain behaviorally/source unchanged. No SDK init mediation, reinit, raw physical adapter/placeholder migration or product activation.

## 8. Preserved states and one successor

Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE. D285 CLOSED bounded after D286; D282 CLOSED bounded after D283; D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

Exactly one NEXT EXACT TASK:
**GPT-6.1 Sol / High — POST-D287 DORMANT PER-ACTIVITY VIEW ATTACHMENT PENDING FRAME / H+L+R+V+G HELPER EXTENSION INDEPENDENT AUDIT ONLY**

Status NOT STARTED. D287 does not perform that independent audit or select/start live physical adapter work.

Documentation closeout is only this new provenance plus newest additive prefixes in CURRENT_HANDOFF, TEST_STATUS and FUEL_CONTRACT, [skip ci], preserving historical text. MASTER/PHASE MODEL PLAN/migration plan unchanged. Exact docs4 delta/content/main verification follows publication; final closeout SHA is reported externally rather than invented self-reference. STOP.
