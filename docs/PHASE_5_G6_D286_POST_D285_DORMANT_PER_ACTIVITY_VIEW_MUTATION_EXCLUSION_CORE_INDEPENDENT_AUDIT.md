# D286 — Post-D285 dormant per-Activity view mutation-exclusion core independent audit

Date: 2026-09-30 KST. Model policy: GPT-6.1 Sol / High, ordinary independent audit under v1.6.
Input remote main: `230e98efeeddbf84afcd254270be9fd47e146223`.

## 1. Verdict and scope

**Verdict A — PASS bounded. Concrete source/test defect NO. D285 G core CLOSED bounded. Production activation ready NO.**
D285 meets D284 §12's local exclusion primitive contract. This closure covers exact local occupancy ownership, busy refusal, stale/foreign cleanup rejection, logical-loss independence, modeled nested writer exclusion and bounded SDK-free shape. It does not close physical installation, actual Android reentry, parent/placeholder behavior, main lane, H/L/R/V product integration, pair publication, consumer migration or production activation.

Independent reads followed the requested order: MASTER, PHASE MODEL PLAN, CURRENT_HANDOFF, migration plan, D285 provenance, D284 frozen contract, targeted D193 mutation rationale; then G/V/R/F/X/L source, all eleven G tests, targeted inherited V/R/F tests, targeted MainActivity and KNApplication. Fresh recursive input tree untruncated; all 49 main Kotlin sources read for caller inventory. Historical full re-audits were not reopened. No source/test repair or implementation was performed.

## 2. Starting gate, three independent compares and policy

Starting remote main matched the exact required input SHA before any mutation.

| Independent compare | Ahead / behind | Actual delta | Boundary |
|---|---|---|---|
| `396d77265fa622b6af4b8f154fb83282c15430e9` → `4457fc370a1ce6d1e537e0f03b353725db72f226` | 1 / 0 | G source new +38/-0; G test new +238/-0 | Existing source/tests, Gradle, Manifest, workflows unchanged |
| `4457fc370a1ce6d1e537e0f03b353725db72f226` → `65d01e895e45682e3769c940668aaaac3fb86440` | 1 / 0 | D285 provenance new +36/-0; CURRENT_HANDOFF, TEST_STATUS, FUEL_CONTRACT +9/-0 each | Exactly docs4 closeout; no implementation evidence added |
| `65d01e895e45682e3769c940668aaaac3fb86440` → `230e98efeeddbf84afcd254270be9fd47e146223` | 1 / 0 | MASTER +20/-11; PHASE MODEL PLAN +28/-18; HANDOFF +9/-0; migration plan new +133/-0 | Exactly docs4 policy migration; D285 source/test unchanged |

**Unexpected diff NO.** MASTER and PHASE MODEL EXECUTION PLAN both explicitly Version 1.6. Default ordinary design/evidence and independent audit is GPT-6.1 Sol / High; implementation is GPT-6.1 Sol / Medium. Astra escalation is reserved for a materially critical dispute; none is needed here. Development v1.6 ACTIVE after D285; runtime GPT-6.1 route DOCUMENTED ONLY / NOT ACTIVE. The policy commit changes this audit's selector only and is not new G implementation/test evidence. MASTER, PHASE MODEL PLAN and migration plan remain untouched.

## 3. Class, fields, Permit and retention

G source: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyViewMutationExclusion.kt`, lines 10–38.
Internal, final by Kotlin default; constructor accepts no authority/raw argument. Exactly two meaningful instance fields: private `monitor: Any` and private nullable `current: Permit?`. No Boolean busy, counter/ID, history/collection, Activity/O/raw/core/result or scheduler state.

Permit is nested non-inner, final by default, private constructor and immutable private issuer only. Its companion factory is stateless. Retention graph: Permit → issuing G; G → local monitor and at most current Permit. While occupied this is a bounded cycle; a stale handle can retain that generic JVM guard/monitor but cannot newly retain Activity/O/view/F/X/H/L/R/V/process-authority graphs through G. No generic “retains nothing” or GC/leak-freedom claim. Internal factory issuance alone cannot forge current occupancy: `current === permit` remains necessary.

| Operation | Independent source and direct test result |
|---|---|
| tryAcquire | Under local monitor: occupied → null with no replacement; empty → fresh Permit(this), current set to the same object, returned |
| Nested acquisition | null; rightful outer still owned; denied branch has no successful-acquire release obligation |
| owns | exact issuer AND exact current reference; repeatable read-only snapshot; no consumption or authority extension |
| releaseExact | exact current issuer/reference clears and true; stale, foreign, duplicate → false/mutation0 |
| Unconditional release/reset/invalidate/force-unlock API | 0 |
| Successor identity | fresh allocation; direct assertNotSame and old owns false |

Short local monitor contention remains possible; “immediate refusal/no wait” means no busy-wait, queue, retry or scheduling protocol and no physical-effect stack held under this monitor.

## 4. Monitor and dependency review

All three synchronized blocks contain local current reads/comparisons, fresh Permit allocation and current assignment only. `belongsTo` and `Permit.issue` are fixed final local helpers over private references, not external/core/user callbacks. Standard inline `synchronized`/`also` lambdas are local syntax, not function-taking execution wrappers or retained caller operations. **Monitor nested-call verdict: PASS bounded; external/core/user nested calls0.**

Operational G dependencies: thread identity/Thread/Looper/coroutine/Mutex/Semaphore/Condition/wait/notify0; execution wrapper or Function/Runnable/Consumer API/stored parameters0; callback/listener/queue/executor/scheduler/retry/post0; H/L/R/V/F/X/process references0; Android/SDK imports/types/calls0. KDoc mentions Activity/authority only as exclusions, not dependencies. G itself has no Android lane enforcement. Lifecycle/lineage/R/V operations cannot auto-release G because there is no source edge; only explicit exact release changes current to null.

## 5. Actual eleven-test evidence and limits

Test path: `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyViewMutationExclusionTest.kt`.
Eleven @Test bodies were read, not twenty independent methods. The T1–T20 rows below index the requested obligation groups against actual bodies and source/inherited evidence; they do not invent twenty executions.

Fixture uses isolated UNKNOWN X, test-local Any host/owner, F.attachOriginal, R.bindOriginal, new V, L via isolated holder admission/completeSuccess and new G. It never uses production global context or clean-baseline issuer, raw vendor objects or Android. Fake L success is process-lineage setup, not actual SDK initialization or product authority.

Reentrant fake add sequence directly asserted: acquire outer G → begin p and R → invalidate V/R in a comment-labeled external-add body → nested tryAcquire null → conditional nested raw count0 → old R stale → old p commit Refused → outer still owned → finally exact release true → later independent distinct acquire/release. This models control flow, not addView, actual canvas state, vendor callback or Android main-lane reentry.

R supersession/V invalidation test asserts R1 stale/R2 current, invalidates V, then G still owned/nested null. There is no intermediate G assertion immediately after R supersession alone; source independence plus inherited R semantics supplement that fact. H test invokes exact-owner F.clearForPause and checks Applied(Unit)/G owned/nested null. Its H starts ATTACHED_INACTIVE and is not activated. Inherited F test `pauseRetiresOldClaimBeforeExactlyOneOwnerClear` and H source separately establish active→inactive semantics; this is not a combined active-loss-with-G or Android lifecycle experiment.

Five seam labels (constructor/config/remove/add/parent) repeat one ordinary throw/catch model. Every iteration directly asserts exact pending abort, exact R retirement, nested null, G owned through cleanup, next modeled raw0, old commit refusal, finally exact release and subsequent owns false. No separate real external paths, per-seam H/L loss injection, fake raw field/record, or cleanup-throws case exists. Source guarantees only explicit exact release changes G. Thus this is primitive unwind evidence, not a completed physical adapter test matrix.

Postcommit test obtains Attached(t), throws fake map/UI failure, retires exact t, checks G owned/nested null, releases in finally. Old/foreign cleanup test refuses P1/foreign handles against current P2 while both rightful guards remain owned. It has no successor fake record; G's complete source/API has no record/raw mutation edge. A/B tests prove independent local slots, not globally enforced one-G-per-original-A placement.

Fake lane has constant false branch, which directly excludes acquire and yields raw0; later normal acquisition works. No acquire instrumentation or Android lane proof. Structural reflection checks final classes, exact private monitor/current and issuer fields/types, private-or-synthetic constructors and three normalized methods; it excludes Java Function/Runnable parameters. Non-inner, immutable issuer, Kotlin Function/Consumer and all raw/core dependencies are supplemented by source. Reflection does not prove GC/leak freedom, every transitive runtime behavior, or future code. Repeated 128 intervals check all prior distinct/stale before each acquisition and final current null; the retained prior list belongs to the test, not G.

| D285 obligation | Direct assertion / test body | Source / inherited supplement | Evidence limitation |
|---|---|---|---|
| T1 Fresh acquire/owns | freshNestedRepeatedOwnsAndExactRelease: first acquired, owns true | G24–25 publishes the same new Permit | Local occupancy only |
| T2 Nested acquire refuses without replacement | freshNestedRepeatedOwnsAndExactRelease: nested null, first still owned | G24 occupied branch mutation0 | No physical Android stack |
| T3 Repeated owns does not consume | freshNestedRepeatedOwnsAndExactRelease: repeated true | G29–30 reads only exact issuer/current | Snapshot, not eligibility |
| T4 Exact release and duplicate refusal | freshNestedRepeatedOwnsAndExactRelease: true, then false | G34–36 only exact current clears | Caller must use finally |
| T5 Fresh successor distinct; prior stale | freshNestedRepeatedOwnsAndExactRelease: assertNotSame; prior owns false | repeatedIntervalsLeaveAllPriorPermitsStale; fresh allocation | No scalar generation or reuse guarantee for raw objects |
| T6 Foreign ownership/release refusal | independentGuardsRejectForeignPermitsAndCleanup: foreign owns/release false, current unchanged | G issuer plus current reference conjunction | Trusted same-module factory is not authority by itself |
| T7 A/B independent | independentGuardsRejectForeignPermitsAndCleanup: simultaneous owners; A release leaves B owned | Each instance has its own monitor/current; no registry | One G per original A remains future trusted placement |
| T8 Logical loss holds G until exact cleanup | reentrantFakeAddCannotInstallNestedViewAfterLogicalLoss; presentationSupersessionAndViewInvalidationDoNotReleaseGuard; hostLossDoesNotReleaseGuard | G has no H/L/R/V references or reverse callbacks | Not every logical-loss kind at every external seam |
| T9 Reentrant fake add blocks nested writer | reentrantFakeAddCannotInstallNestedViewAfterLogicalLoss: V/R invalidated; nested null/raw0; old R stale; old p commit Refused; G owns; finally releases; later distinct acquire | V exact pending commit and R exact interval semantics | Commented control-flow model; no addView/canvas/vendor/lane execution |
| T10 Constructor failure | fakeConstructorConfigRemoveAddParentFailuresHoldThroughCleanup: constructor label; exact p ABORTED, R retired, G owned/nested null, nextRaw0, old commit Refused, finally release | G release is explicit only; V exact abort | Same throw/catch body; no real constructor or separate loss injection |
| T11 Config/remove/add/parent failures | Same loop independently repeats those four labels and assertions | Same G/V/R exact semantics | Labels are not distinct external paths; no raw field/record or cleanup-throws fixture |
| T12 Postcommit failure | postcommitFakeFailureRetiresTokenWhileGuardRemainsOwned: Attached(t), throw, retireExact(t)=RETIRED, G owned/nested null, finally release | V retires exact returned token; no auto G release | No actual map/UI operation or pair publication |
| T13 Late cleanup cannot unlock successor | staleAndForeignCleanupCannotReleaseSuccessor: released P1, current P2; late P1/foreign releases false; P2 still owned | G34–36 rejects non-current reference | No fake successor record; G has no record API/reference |
| T14 Cross-guard cleanup preserves rightful owners | independentGuardsRejectForeignPermitsAndCleanup and staleAndForeignCleanupCannotReleaseSuccessor | Issuer identity plus current identity | No product original-A placement enforcement |
| T15 R supersession does not unlock G | presentationSupersessionAndViewInvalidationDoNotReleaseGuard: R1 stale/R2 current, final G owned/nested null | R source; inherited secondBeginSupersedesFirstAndStaleFailureCannotRetireSuccessor; no G edge | G assertion follows both R supersession and V invalidation, not an intermediate R-only assertion |
| T16 V invalidation does not unlock G | presentationSupersessionAndViewInvalidationDoNotReleaseGuard; reentrantFakeAddCannotInstallNestedViewAfterLogicalLoss | V invalidate/abort/retire source and inherited exactRetireAndRepeatedInvalidationDoNotTouchSuccessor | Logical identity only; escaped external effects cannot be undone |
| T17 H pause/clear independence | hostLossDoesNotReleaseGuard: exact owner callback, Applied(Unit), G owned/nested null | F.clearForPause→H.markInactive; inherited pauseRetiresOldClaimBeforeExactlyOneOwnerClear activates then pauses; G absent | D285 fixture H already ATTACHED_INACTIVE; no combined active→inactive+G test or Android lifecycle proof |
| T18 Fake lane refuses before acquire/raw | fakeLaneRefusesBeforeAcquisitionAndRawEffect: constant false branch excludes acquire, null/raw0; later normal acquire works | G has no lane/thread API | No acquire call counter or Android Looper evidence |
| T19 Bounded structure | onlyMonitorAndCurrentAndIssuerAreRetained: final classes, exact private fields/types, private-or-synthetic constructors, three normalized methods, Java Function/Runnable parameter exclusion | Source non-inner immutable issuer; no Kotlin Function/Consumer/core/raw/stored callback/registry | Reflection not GC/leak/transitive-runtime/future-code proof; Kotlin Function/Consumer excluded by source, not that reflection assertion |
| T20 Repeated intervals | repeatedIntervalsLeaveAllPriorPermitsStale: 128 acquisitions; every prior distinct/stale before each acquisition; current ultimately null | Fresh allocation/exact release source | Bounded regression only; prior list is test-owned, not guard history; no GC claim |

These evidence limits do not expose a G source/test correctness defect: the closed object is an exclusion slot with no physical seam, record or eligibility API. D284's complete physical seam/precondition matrix remains mandatory for future adapter work and is not claimed closed by this primitive suite.

## 6. Existing cores, pair and fresh product inventory

D285 implementation compare changes no existing core or existing test: V/R/F/X/L/H/P/S unchanged. MainActivity changed NO; KNApplication changed NO, G refs0. New G/test introduces no production ViewPair, AttachmentRecord, Token→View registry or raw view field: **pair duplication found NO; production clean issuer use0.** Existing private CustodyAttachmentRecord remains the reusable future long-lived weak A/O/view + exact process/H/holder/L/V/t pair; no long-lived R is added.

Fresh input-head inventory across all 49 main Kotlin files:

| Product caller / entry | Count | Classification |
|---|---:|---|
| G | 0 | Only its definition/self references; MainActivity/KNApplication refs0 |
| V | 0 | MainActivity dormant helper types/operations and evidence type references are not live callers |
| beginDormantCustodyAttachment | 0 | One private definition at M239 |
| finishDormantCustodyAttachment | 0 | One private definition at M279 |
| R | 0 | MainActivity refs0; no live bind/begin |
| F | 0 | Core definitions/internal dormant composition only |
| X | 0 | Dormant production context definition exists; no product caller |
| L | 0 | Dormant holder/helper/type references, no live mediation caller |
| P | 0 | Dormant prepared-evidence helpers only |
| S | 0 | Dormant invocation-settlement helpers only |
| Startup production clean-baseline issuer | 0 | Definitions are not startup calls |
| enterInit | 0 | Core definition only; no product invocation |

| Raw relevant product site | Count / location |
|---|---|
| KNNaviView construction | 1 — M2458 |
| naviView = view publication | 1 — M2461 |
| Navigation canvas remove / add | 2 / 2 — M2462–2463 and placeholder M2485–2486 |
| Direct typed guidance delegates | 6 — M4563–4568 |
| Legacy INIT / NEW | 1 / 1 — initWithGuidance M4597 / guideNewDestinations M4591 |
| Direct guidance startWithTrip / startWithoutTrip | 0 / 0 |

Raw current chronology remains constructor/config → naviView assignment → remove → add → ignored map-resume result/ready UI; catch placeholder can remove/add without clearing the stale field. The defect remains. Whole-source initWithGuidance also has one dormant SDK entry site; it is separate from the single product site. Dormant typed slot-port setters similarly do not increase the six direct product setters.

## 7. Existing exact-head CI — independently retrieved, not rerun

[Android Foundation run 36666343647](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36666343647), attempt1; job `109731719785`.
Run head and logged checkout both exact `4457fc370a1ce6d1e537e0f03b353725db72f226`.

| Existing evidence | Result |
|---|---|
| Backend model-interpreter contracts | SUCCESS; log node --test: 479 pass / 0 fail |
| Full Android unit step | SUCCESS; gradle -p app/android :app:testDebugUnitTest --stacktrace |
| compileDebugKotlin / compileDebugUnitTestKotlin | Executed successfully in unit build; no failure; later assemble source compile UP-TO-DATE |
| testDebugUnitTest | BUILD SUCCESSFUL in 2m 3s |
| assembleDebug | SUCCESS; BUILD SUCCESSFUL in 29s |
| Upload debug APK | FAILURE: Artifact storage quota has been hit |
| Artifact list | Empty |
| Workflow/job overall | FAILURE; upload is the only failed step |

No focused local command, separate --tests CI command or individual eleven-test XML claim. Full-suite CI success supports compilation/execution evidence without claiming individual report inspection. D286 tests/build/CI rerun0; vendor/device execution0; provider/API runtime execution0.

## 8. Exactly one next prerequisite — selected, not started

**GPT-6.1 Sol / Medium — DORMANT PER-ACTIVITY VIEW ATTACHMENT PENDING FRAME / H+L+R+V+G HELPER EXTENSION + DETERMINISTIC TESTS ONLY**

Why earliest: G is now closed, but current begin requires an already-constructed KNNaviView (M239–250), so pending identity cannot precede constructor. Pending frame requires weak view immediately and lacks F/R/G. attachmentFresh requires naviView===new view (M266), so it cannot validate prepublication. finish still calls parent after V commit before pair publication (M300) and lacks R/G/F checkpoints. These fresh source facts match D284 §9's narrow helper-extension prerequisite; a complete physical adapter/live raw replacement would jump ahead.

One bounded scope: extend the existing single dormant pending frame to start before constructor with absent raw view and bind the same local raw weakly once after validation; capture transient exact F/r/G permit and canonical X/H/holder/L/V/p; add stage-specific constructor/prepublication/published freshness and internal parent seam bracketing; preserve contiguous no-external-getter final V commit/private existing-record publication; deterministic isolated fake tests. Product callers remain0; existing CustodyAttachmentRecord shape reused; no duplicate pair, closed core redesign, actual raw install replacement, lifecycle/SDK init/delegate/NEW wiring or activation. Full constructor/config/remove/add/parent/placeholder product adapter matrix remains later. This task is NOT STARTED and no follow-up implementation is authorized by D286.

## 9. Preserved states and documentation closeout

Development model policy v1.6 ACTIVE after D285; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE. D282 CLOSED bounded after D283; D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

Closeout is exactly this new audit plus newest additive prefixes in CURRENT_HANDOFF, TEST_STATUS and FUEL_CONTRACT. Historical text preserved; MASTER/PHASE MODEL PLAN/migration plan and all source/test/config unchanged. Commit uses [skip ci]; publication must be followed by exact docs4 delta, byte-for-byte readback and remote-main verification. No successor started. STOP.
