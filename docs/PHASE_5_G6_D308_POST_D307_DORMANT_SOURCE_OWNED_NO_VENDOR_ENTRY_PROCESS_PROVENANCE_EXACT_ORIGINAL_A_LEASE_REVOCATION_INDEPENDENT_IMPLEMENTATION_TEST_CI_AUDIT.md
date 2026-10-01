# D308 — Independent D307 dormant process provenance / exact original-A lease audit

Date: 2026-10-01 Asia/Seoul. Requested profile: GPT-6.1 Sol / High.
INDEPENDENT IMPLEMENTATION / TEST / EXISTING-CI AUDIT ONLY. Documentation only; repair0; successor not started.

## 1. Verdict and exact bounded domain

**A — PASS bounded. Concrete source/test defect NO. Regression weakening NO. D307 CLOSED bounded after D308. Production activation NO.**

The actual pure owner is coherent, graph-free and exact. MainActivity composes the unchanged D304 scope with one exact owner lease, authenticates original main/no-O custody, revokes before spend/release and preserves successors. This closes the dormant slice under D306's selected trusted private source placement, one stable process owner, exact D296 factory product, original main serialization, short owner clear and exclusive future init routing. It does not close live placement or certify arbitrary helper invocation.

D307 provenance was a claim set, not authority. Full 68-line owner, 97-line MainActivity adapter, actual D296 factory/original predicate/D304 scope/forwarder, all485 focused test lines including all37 bodies, current raw paths and relevant closed cores were independently reviewed. New mapping below was made from actual test source. Existing CI/API/logs/artifact were freshly retrieved, with no rerun. Source semantics, not comments or aggregate CI alone, determine the result.

Controlling order: MASTER v1.6 → PHASE MODEL v1.6 → current authoritative HANDOFF → D307 → D306 → D305 → D304 → D303 → D299 → D298 → D297/D296 → D295 → D281 → D280/D279/D278/D277 → actual source/tests. Relevant frozen placement/loss/lock/terminal sections and latest handoff were reviewed; unrelated historical handoff bodies were not reaudited. Current tree has no AGENTS.md.

## 2. Independently verified ancestry, exact delta and isolation

| Stage | SHA | Sole parent | Tree |
|---|---|---|---|
| D307 start | df60f2254c63dd3b12b4a355a95628a3e784133c | Earlier ancestry outside this gate | 952b0c8cb27073a86aa810e7e8914062afe37f12 |
| D307 implementation | e8ead532819f2ae14d49d190012daaebe1f5c381 | df60f2254c63dd3b12b4a355a95628a3e784133c | 878e3af250ed12512b5570dd25150bf371b30ff2 |
| D307 closeout / D308 start | 13f5926c1b11cba91933a932e9167713794e622e | e8ead532819f2ae14d49d190012daaebe1f5c381 | 318356b71cb922eabbed79cd2982c381e0c5dbe8 |

Remote main matched D308 start before changes. Both compare edges ahead1/behind0/commit1; both sole-parent checks PASS. First edge exactly MainActivity +100/-0, new owner +68/-0, new focused test +485/-0. Second edge exactly D307 provenance +184/-0 and HANDOFF/TEST_STATUS/FUEL_CONTRACT +20/-0 each, docs4 only [skip ci]. Implementation has no skip-ci. Deletion0/unrelated production/test/config/policy/workflow delta0.

Full current main-source inventory: **53 files (50 Kotlin/3 XML)**, all cached bytes freshly Git-blob-hashed against the untruncated current tree before reads/searches. New test blob verified independently. Exact implementation blobs:
- M MainActivity.kt: 4ad861799e73c7ccc0dcc47994a8d4c9a6358f6c.
- N action/LegacySdkNoVendorEntryProvenance.kt: 6fe644dbed94859b586953d4aa3353fead9fbafd.
- T test/action/DormantNoVendorEntryBootstrapProvenanceTest.kt: 980be5a77974db7e3eca57167ed68a4d660d98ad.

M/N are under app/android/app/src/main/kotlin/com/rainbowphone89/asra/; T under app/android/app/src/test/kotlin/com/rainbowphone89/asra/. Line anchors below are actual implementation/current source; M changed import shifts prior anchors by1.

Independently remove M6059–6155 (97 lines), the one import and M6162–6163 (two static-storage lines): **entire prior MainActivity blob restored exactly to 5c3d06a71732d9c94aef6fc1b918e42a51f0836a**. This proves byte preservation for D304/D293/D296 and every existing live lifecycle/init/helper/callback/canvas body, not just selected regions. Complete tree/compare isolation proves KNApplication, X/L/P/S/F/H/R/V/G, all old tests/assertions, Manifest/Gradle/workflow/config/policy unchanged. Regression weakening NO; no test exclusion or warning-policy change.

## 3. Owner, wrapper and source transition findings

N9–68 has imports0 and one private monitor/state pair. State is one sealed Pristine/Leased(exact Lease)/Spent value; no impossible Boolean combination. Lease owns only its exact issuer reference; its constructor is private, internal issue merely constructs, and forged independently constructed tokens still fail current=== checks. No scalar/UUID/durable reconstruction or Android/SDK graph. PRISTINE grant preconstructs lease/Leased before publishing; LEASED/SPENT grant returns null. owns/spend/release require issuer===this, state Leased and current lease===argument. Exact spend publishes Spent; exact release publishes Pristine only from Leased. Core release knows no H/cleanup and is not loss authorization. No reverse SPENT edge/reset/callback/persistence. isSpent/Phase are computed negative diagnostics, with live use0.

Owner monitor contains only local objects/reference equality/state. No callback argument, H/O/L/P/S/R/V/G call, Android/SDK/log/UI/post/wait/yield or outgoing external lock edge. H reads/scope revoke happen outside owner lock. Existing H→short exact O and P/S→holder orders remain. This does not prove arbitrary hostile caller concurrency.

M6162–6163 is private companion lazy storage: one construction expression, stable once accessor, no replacement/reset, live getter/use0. It is not in KNApplication/X/L and retains no Activity. First access after unknown raw history would incorrectly start fresh for that history; **live activation requires a fresh process and atomic exclusive migration**, not merely enabling this getter. Source and D307 explicitly retain that limitation.

M6060–6066 wrapper has exactly owner/lease/bundle/scope final fields, one nullable private per-A slot. Issuer alone publishes; spend/release alone clear exact own slot. Process owner→state→lease→owner has no wrapper/A/bundle/O/view/L. Activity wrapper strongly retains bundle/scope; D296 bundle A/O and F/R originals are weak. Missing exact release can leave an opaque lease busy, not an Activity graph through process owner. No whole-heap/GC assertion.

M6072–6088 authenticates genuineLifecycleOriginal, supplied context===bundle.context, slot null, H unreleased ATTACHED_INACTIVE/no completed clear, then grant/scope/wrapper/publication. M1082–1088 authenticates actual lane/no-O, exact once bundle slot, weak A/O, current O and custody.context===bundle.context. Immutable trusted D296 factory fixes F/H/X/R/V/G, so arbitrary reconstructed/foreign tuples cannot acquire original identity. H initial gate denies ACTIVE/clear-completed/INVALIDATED/released; it is **not a history ledger**. Failed earlier clear with no receipt can resemble initial diagnostic, so the post-super adjacent caller placement remains necessary. Duplicate own slot refuses before grant; B busy cannot replace A.

Grant before scope/wrapper allocation leaves fail-closed LEASED if allocation escapes; no reset/auto-release. A created unescaped scope before wrapper allocation failure is not published/returned and cannot supply a live classification path; no recovery claim or allocation-failure test is made. This liveness cost is not SDK readiness.

Matcher M6091–6098 adds exact context, slot===wrapper, wrapper.bundle/owner identity, scope.matches and owner.owns. Retrieval M6101–6111 returns same scope, allows ACTIVE/ATTACHED_INACTIVE, rejects INVALIDATED/released; D304 separately proves each event's H/absence applicability. D304 scope M1047–1053 has one-way local remaining=null revoke, no restore. Classification itself does not spend.

Spend M6117–6133: exact match → immediate no-O → fresh canonical host-only effectAtDelivery CURRENT → exact match again → scope.revoke → slot===wrapper check → own slot=null → exact owner.spend. Permission/key/materialized-prep remain future caller preconditions. No ensure/vendor/external seam occurs in the revoke/clear/spend segment. Successful spend leaves captured scope false/null slot/SPENT/not-owned. Unexpected slot change after revoke returns false preserving successor slot; exact owner refusal after clear never restores scope/slot. Those unsupported-interleaving branches fail closed; tests prove end states/stale denial, not injected execution at every local statement.

Holder source completeFailure yields NONE/null just like fresh holder; owner does not import/read it. P closeNoEntry likewise uses completeFailure. Actual isolated P/S histories and equal holder diagnostics in T410–443 retain independently SPENT. No success/failure/close/pending/uncertain hook can restore owner. Owner is the negative authority; L/H are separate veto/eligibility authorities.

## 4. Mandatory permanent-loss / terminal provenance decision

**Direct F.destroy outside D304 CAN satisfy the release helper after returning. This is acceptable only within the selected trusted private placement; it is not a self-contained lifecycle-terminal receipt. No concrete supported-domain defect is established.**

Actual release M6139–6154 requires exact original wrapper/owner/lease/main/no-O, turn slot null, H INVALIDATED and !released, then exact recheck/revoke/own-clear/exact release. It establishes permanent inability of A's H to activate and exact negative ownership. It does not prove which control flow invalidated H, whether all framework/bridge work has returned, V/R cleanup, SDK health or clean clear.

D306 §9 explicitly says after rightful F/H permanent loss, **“After that synchronous forwarding/terminal work has returned”** a fresh original adapter releases; §10 says F/H fully returns before release and private source composition enforces placement; §14 selects a dormant adapter with live caller0. This is a caller placement precondition, like canonical X selection, post-super issuance and permission/key prechecks; D306 does not require a new terminal token/receipt or a closed F/H API. D307 M6135–6137 explicitly preserves it. This audit does not silently replace it with turn-slot null.

For actual nonnested D304 DESTROY, accepted turn exists before begin; R/F permanent loss precedes V/destroyCleanup; framework and entered own end are protected finally work; own turn clears in the innermost terminal finally. T341–350 rejects release in destroyCleanup, and succeeds only after actual forwarding returns. Ordinary terminal failures may still return an ENTERED_FAILED result with irreversible H loss; release is negative availability, not success receipt. Fatal escape before return must not be treated as normal terminal completion.

For direct F.destroy, H publishes INVALIDATED before its short authenticated clear callback and drops original host/owner weak slots permanently; returned clear failure still prevents activation. Turn may be null throughout. Tests T329–339/T352–359/T368–384 call direct F.destroy to completion, then release. They prove exact negative release after returned permanent core loss; **they do not prove full Android terminal completion**. A future caller doing only F.destroy and then releasing before remaining framework/end work would violate the selected placement. Calling release from the H clear callback would also violate F/H's short local callback/no reentry/no external work contract and the after-return precondition. Such schedules are not authorized by helper privacy or a PASS.

Nested/newer turns: exact own terminal clear cannot erase a successor or restore an old turn. A nested newer event can finish and null the latest slot while an older stale stack is still unwinding. Therefore null does **not** mean no lifecycle stack anywhere. Release must be at the fresh outer control-flow boundary after required original terminal work has returned, never inside external port callbacks or based only on a null snapshot. Dormant source has no such product calls, no callback hook and no route publishing a production bundle/lease. Supported D304 ports are synchronous stack-disciplined; arbitrary async/malicious ports are outside the domain. Future live placement must independently demonstrate that source boundary and retain this limitation.

Decision basis: D306 intentionally assigns this order to private trusted placement and freezes no live wiring in D307. No actual caller violating it exists. Requiring the helper to infer all historical/stack facts would expand the selected contract; using null as universal proof would weaken it. We choose neither. **A bounded** closes the actual dormant capability and leaves live terminal placement unclosed; D307 is not certified as a drop-in arbitrary release API.

Temporary start/pause/stop has H ATTACHED_INACTIVE, so release refuses without revocation/clear. H.release sets released=true and is rejected, never authorization. Failed permanent clear leaves INVALIDATED/no receipt; negative release can succeed after returned terminal while retaining uncertainty. Release calls no H.release/V/G/SDK cleanup. Pre-spend release revokes old A and returns availability for distinct B lease/scope; stale A cannot own/spend/release successor or clear/revoke B. After spend/destroy owner stays SPENT. Weak A/O disappearance fails closed and does not auto-release.

## 5. All64 independent audit dispositions

| Audit | Independent disposition / actual evidence |
|---|---|
| 1 CHANGE ISOLATION | PASS. Exact3-file +100/+68/+485 deletion0; removing97-block/import/static2 restores entire prior M blob (§2). |
| 2 PURE OWNER DEPENDENCIES | PASS. N imports0; only owner/token/state/Any/enum/Boolean local types; no Android/SDK/core graph. |
| 3 ONE COHERENT STATE | PASS. One sealed State, Pristine/Leased(lease)/Spent; one mutable state field. |
| 4 LEASE GRAPH | PASS. Lease's sole instance field is exact issuer owner. No A/bundle/L/SDK/readiness/ID. |
| 5 GRANT | PASS. N29–37 grant only state===Pristine; lease/Leased constructed before publication; busy/spent null, no replacement. |
| 6 SPEND | PASS. N43–46 calls matches: exact issuer/current Leased/token===; foreign/stale/duplicate false; Spent absorbing. |
| 7 RELEASE | PASS bounded. N48–51 exact current lease returns availability; core has no permanent-loss/cleanup knowledge; adapter owns authorization. |
| 8 SPENT ABSORBING | PASS. No Spent→Pristine path/reset; release matches only Leased; source search has no restoration. |
| 9 PHASE / isSpent | PASS. N54–62 computed diagnostics only; main product read/use0; no readiness authority. |
| 10 MONITOR / LOCK GRAPH | PASS. Every synchronized body is local; belongsTo is === only. No supplied callback/external/nested core edge. |
| 11 PROCESS STATIC STORAGE | PASS conditional. M6163 private companion lazy once; construction1/live getter0; unknown-history first access not proof (§3). |
| 12 WRAPPER SHAPE | PASS. M6060–6065 four final owner/lease/bundle/scope fields only. |
| 13 WRAPPER SLOT | PASS. M6066 one private nullable wrapper slot; publisher M6087 only, clears M6131/M6152 only. |
| 14 ISSUANCE ORIGINAL AUTHENTICATION | PASS in trusted factory domain. M6077 + genuineLifecycleOriginal covers lane/no-O/exact once slot/weak A/O/F-X; reconstructed tuples refuse. |
| 15 ISSUANCE H STATE | PASS conditional. M6080–6082 requires unreleased initial inactive/no clear receipt; active/cleared/destroyed refuse. Post-super adjacency still caller precondition, not H history. |
| 16 ISSUANCE ALLOCATION FAILURE | PASS fail-closed. Grant precedes scope/wrapper allocation; escape leaves busy/no reset. Unescaped local scope never published; allocation liveness untested (§3). |
| 17 SAME-A DUPLICATE | PASS. Own nonnull slot return before H/grant; T8 exact wrapper/lease/scope preserved. |
| 18 B WHILE A LEASED | PASS. Shared owner grant refuses while A Leased; T9 distinct B bundle/H, no transfer/latest-A. |
| 19 MATCH HELPER | PASS. M6096–6098 exact original/context/slot/wrapper bundle/owner/scope/current lease. Immutable D296 factory covers fixed F/X/O associations. |
| 20 SCOPE RETRIEVAL | PASS. M6107–6110 returns stored scope; ACTIVE/inactive allowed, invalidated/released null; event-specific H remains D304's duty. |
| 21 SCOPE REVOCATION | PASS. Existing scope M1047–1053 permanently sets remaining=null; captured reference fails matches; no restore. |
| 22 SPEND PRECONDITIONS | PASS conditional. Exact twice/main/no-O/fresh host-only CURRENT. Caller permission/key/prep not implemented; ensure0. |
| 23 SPEND EXACT ORDER | PASS. M6123–6132 match/no-O/CURRENT/match/revoke/exact slot-check/null/spend; no external seam after revoke. |
| 24 SPEND PARTIAL FAILURE | PASS fail-closed. Unexpected slot change after revoke preserves successor; owner refusal after own clear restores nothing. Source branches, no statement-by-statement stress proof. |
| 25 SPEND SUCCESS | PASS. T19 + source: revoked captured scope/null slot/SPENT/lease not-owned/later grant-release denied. |
| 26 ENSURE ABSENCE | PASS. New adapters contain P.ensure0/vendor0; ends before independent future mediation. |
| 27 HOLDER INDEPENDENCE | PASS. No holder/sdkinitialized inference or owner coupling; states changed only exact lease operations. |
| 28 FRESH NONE VS FAILURE NONE | PASS. Actual L completeFailure NONE/null equals fresh diagnostics; T33 shows PRISTINE vs SPENT independently. |
| 29 CLOSE/SUCCESS/FAILURE/PENDING/UNCERTAIN | PASS. No provenance outcome hooks; actual isolated P/S histories in T34 leave SPENT; source independently supplies failed/closed holder semantics. |
| 30 PRE-SPEND RELEASE HELPER | PASS conditional. M6145–6153 exact match/turn-null/H invalidated !released/recheck/revoke/own-clear/exact release (§4). |
| 31 PERMANENT LOSS PROOF | PASS only selected placement. Direct returned F.destroy passes gates; H proves permanent loss, not lifecycle terminal. After-terminal call is explicit D306 trusted source precondition, product caller0; no supported-domain defect (§4). |
| 32 TURN-SLOT LIMIT | PASS with limit. Normal D304 turn spans cleanup/framework/end and own finally; T25 active-turn refusal. Nested successor can finish/null while old stack unwinds; null is not whole-stack receipt. |
| 33 RELEASE BEFORE LOSS | PASS. Inactive/active/temporary pause-stop fail H invalidated gate before revocation; T23. |
| 34 FAILED PERMANENT CLEAR | PASS negative fact only. Returned failed clear leaves H INVALIDATED permanently; allowed release retains unknown diagnostic, no clean receipt; T26. |
| 35 H RELEASED DIAGNOSTIC | PASS. released=true rejects; H.release is outside selected invalidate-only contract; T27 retains lease/scope. |
| 36 RELEASE ORDER | PASS. M6150–6153 revoke/conditional own-clear/exact release. Later failure restores nothing; H/V/G cleanup0. |
| 37 POST-SPEND DESTROY | PASS. Spend revoked/null/SPENT before destroy; release cannot match, B grant0; T30. |
| 38 A RELEASE → B REISSUE | PASS. Exact pre-spend A permanent loss/returned release makes availability; T28 distinct B lease/scope; no old token restoration. |
| 39 STALE A AFTER B | PASS. Exact owner/current token plus original slot/bundle deny old A; B slot/scope/lease unchanged in T28. |
| 40 ARTIFICIAL SUCCESSOR SLOT SUBSTITUTION | PASS corruption stimulus only. T29 puts B wrapper into A slot; original/bundle match refuses, no successor clear/revoke; not product mutation. |
| 41 LOST WEAK A/O | PASS fail-closed cost. Weak A/O loss denies all helpers; owner remains leased/B denied; no GC auto-release, T31. |
| 42 PROCESS OWNER RETENTION | PASS. Owner→state→lease→owner only; SPENT drops lease; no process registry/wrapper/A/O/L. |
| 43 PER-A RETENTION | PASS bounded retention. Activity wrapper retains bundle/scope; original A/O refs weak in bundle/F/R; exact spend/release clear slot; no whole-heap claim. |
| 44 PERSISTENCE / PROCESS DEATH | PASS. New code no prefs/file/DB/Bundle/Intent/serialization/ID; fresh process naturally new realm, no reset API. |
| 45 STATIC LAZY LIMIT | PASS conditional. Getter use0/raw paths still reachable; enabling owner alone after history unsafe; fresh-realm atomic all-init migration mandatory. |
| 46 CURRENT RAW INIT PATHS | PASS preserved. M2793/M3750/M3786→M3667→raw initializeWithAppKey3686; all previous bytes unchanged; no D307 routing. |
| 47 CURRENT LIVE LIFECYCLE | PASS preserved. Live five lifecycle overrides unchanged; no D307 helpers/D304 forwarder call. |
| 48 STRICT CANVAS RESIDUE | PASS preserved/open. Shell adds TextView; strict count0 absence unchanged; T35 asserts REFUSED/inactive/child retained/unspent. Earliest prerequisite selected (§8). |
| 49 D304 BYTE PRESERVATION | PASS. Whole-M restoration proves existing D304 scope/forwarding/absence/target/L/turn/bridge byte-equivalence. |
| 50 CLOSED CORE PRESERVATION | PASS. Complete tree/compare proves X/L/P/S/F/H/R/V/G byte-equivalence; no history/reset additions. |
| 51 KNAPPLICATION PRESERVATION | PASS. KNApplication exact bytes retained, no provenance field; super/install unchanged. |
| 52 TEST FULL BODY REVIEW | PASS review. Entire T1–485 read, exact37 declarations, all bodies mapped independently in §6; not executed count. |
| 53 OWNER TESTS | PASS coverage bounded. Actual core grant/busy/foreign/spend/release/stale/order/new realm and structural API tests; no mirrored state machine. |
| 54 ADAPTER TESTS | PASS coverage bounded. Actual private adapters/F/H/D304 scope/forwarder exercised; direct core stimuli separated from real Android terminal evidence. |
| 55 HOLDER HISTORY TESTS | PASS bounded. Real isolated holder/P/S used for equal NONE and five histories; no copied reducer; branch assertion limits explicit (§6). |
| 56 TEST DOES NOT MIRROR OWNER | PASS. Tests invoke actual production methods; reflection only private access/corruption stimuli; no test-local provenance algorithm. |
| 57 LOCK TEST LIMIT | PASS limited. Known source/fake/core seams do not hold owner lock; no arbitrary scheduler/hostile reflection/whole-program stress claim. |
| 58 PRODUCT CALLER0 | PASS. Fresh53-file search: owner live getter0; issue/scope/spend/release/bootstrap/P.ensure/vendor product caller0; internal matcher calls excluded (§8). |
| 59 REGRESSION WEAKENING | PASS. Old tests/assertions/config/Gradle/workflow unchanged; no filter/exclusion/policy weakening. |
| 60 EXISTING CI | PASS retrieval only. Fresh existing run36815321103/attempt1/job110219009754/head exact; rerun0. |
| 61 CI STEPS | PASS. Run/job/backend/unit/assemble/upload SUCCESS; backend479/479/0; step and console evidence agree. |
| 62 ANDROID VALIDATION | PASS bounded. Executed compileDebugKotlin/compileDebugUnitTestKotlin/unfiltered testDebugUnitTest/build-success then assembleDebug/build-success. No focused/per-class count claim. |
| 63 ARTIFACT | PASS metadata. ID11140898834/name/size/digest/head/expired=false/expiry match (§9); APK download/execution0. |
| 64 EVIDENCE LIMITS | PASS limits retained. Caller0/raw reachability/residue/unknown lazy history/atomic migration/process-kill/vendor/framework/multi-A/GC/final-liveness limits; activation NO (§10). |

## 6. All37 independently mapped actual test bodies

Fixture T21–124 calls actual private MainActivity factory/adapters/forwarder via reflection and actual owner/F/H/X/R/V/G/L/P/S. MainActivity mock CALLS_REAL_METHODS bypasses constructor/onCreate. Isolated realms only; no production getter/reset. Fake effect port performs actual bridge bookkeeping and canvas child count, models framework/location, and throws for SDK/map effects. No copied provenance machine/holder reducer. Assert helpers compare exact references and genuine production returned states.

Mappings below were derived from T bodies, not D307's table. 37 is exactly source @Test declarations, **not 37 executed tests**. Existing full unfiltered unit evidence is separate.

| # / actual body and lines | Production path | Injected condition | Exact assertions independently checked | Limit |
|---|---|---|---|---|
| T1 freshGrantIsExactAndSecondGrantCannotReplaceLease (126–132) | N grant/owns/inspect | Fresh owner, then grant twice | PRISTINE/not-spent → LEASED; exact owns; second null without replacement | Pure isolated realm; no Android/history proof |
| T2 foreignOwnerLeaseCannotMatchSpendOrRelease (134–140) | N owns/spend/release | Two owners and exact tokens cross-supplied | All cross operations false; each current own token retained | No same-module hostile token factory stress |
| T3 exactSpendIsOnceAndSpentAbsorbsGrantReleaseAndOldTokens (142–148) | N spend/release/grant | Spend once, repeat old operations3 times | SPENT/isSpent; repeat spend-release false/grant null/owns false | Absorbing transition, no process death |
| T4 exactUnspentReleaseAllowsDistinctSuccessorAndOldTokensMutateNothing (150–157) | N exact release/grant | Release old, acquire distinct next, retry old token | PRISTINE then distinct next; stale spend/release false; next spend succeeds | Core release has no H authorization |
| T5 spendAndReleaseSchedulesHaveOnlyOneWinningExactTransition (159–169) | N transitions | Deterministic spend-first vs release-first schedules | First winning exact transition excludes old second; successor retained | Sequential schedules, not simultaneous-thread stress |
| T6 freshIsolatedRealmDoesNotResetAnAlreadySpentOwner (171–176) | N isolated owners | Old spent object plus newly allocated realm | Fresh grants; old remains SPENT/grant null | New object models realm distinction, no real process kill |
| T7 issuancePublishesExactBoundedWrapperAndSameScope (178–185) | M issuer/retrieval | Exact D296 fixture; first issue, repeated scope fetch | Exact slot/owner/bundle/lease; same scope; H inactive/L null/V null | Mock bypasses onCreate/post-super canonical production placement |
| T8 duplicateIssuanceRefusesWithoutReplacingWrapperLeaseOrScope (187–190) | M issuer | Same A issue twice | Second null, old wrapper/lease/scope unchanged | No allocation failure injection |
| T9 bWhileALeasedCannotStealSharedProcessLease (192–196) | M issuer + N grant | A and B share X/owner, distinct bundles/H | B null/no slot; A unchanged | One local provenance realm, not global SDK multi-A policy |
| T10 foreignAndReconstructedBundleRefuseBeforeOwnerOrSlotMutation (198–207) | M issuer/genuine original | Foreign B bundle and exact-field reconstructed bundle | Both null; own slot null/PRISTINE/H unchanged | Trusted once factory is premise; corruption only inputs |
| T11 wrongContextAndSubstitutedObservationRefuseBeforeGrant (209–214) | M issuer | Wrong X, then current O replaced | Refuse/null slot/PRISTINE | Not production canonical X getter test |
| T12 lostWeakActivityOrObservationRefusesIssuanceWithoutGrant (216–222) | M issuer | Deterministic weak A and O reference.clear | Refuse/no slot/no grant | Not GC or weak memory timing |
| T13 inheritedObservationMonitorRefusesIssuanceWithoutGrant (224–228) | M issuer | Invocation while exact O monitor held | Null, no publication/owner change | Actual inherited-lock guard only |
| T14 offMainLaneRefusesIssuanceAndAllExistingWrapperOperations (230–239) | M all four adapters | Worker after valid issue/activation | Issue/retrieve null, spend/release false; original unchanged | Issue worker case also has nonnull slot; source lane short-circuit supplements attribution |
| T15 scopeRetrievalRejectsForeignOwnerBundleWrapperAndRevocation (241–248) | M retrieval/matcher + scope | Foreign owner/bundle, reconstructed wrapper, manual revoke | Foreign fetches null; revoked fetch/spend deny; slot/lease retained | External revoke is test stimulus; no live restoration proof |
| T16 sameScopeSurvivesActualStartResumePauseStopAndLaterResume (250–262) | M D304 forwarder/F/H | Actual START/RESUME/PAUSE/STOP/START/RESUME via fake port | Correct disposition/nonapplicable SDK-map, identical scope/lease, L/V null, bridge depth0 | Framework modeled; vendor/map branches forbidden |
| T17 permissionKeyAndPreparationDelaySimulationDoesNotSpendOrReissueScope (264–272) | M D304 resume/spend | Resume then three denial labels omit spend | Same scope/owner through delay; later spend succeeds | Permission/key/preparation integration not exercised |
| T18 spendRequiresFreshCurrentHAndInactiveRefusalPreservesValidScope (274–280) | M spend/H CURRENT | Initial inactive; activated then pause; reactivate | Inactive/paused spend false without revoke; active spend true | F.activate helper directly completes token; not Android timing |
| T19 exactSpendRevokesCapturedScopeClearsOwnSlotAndNeverRestores (282–288) | M spend/revoke/slot + N | Capture scope then actual spend | Captured matches false/slot null/SPENT/not-owned; future helper/grant/release deny | End states + lexical source order, no injected mid-segment reentry |
| T20 ordinaryContinuationIsOutsideHelperAndRunsOnlyAfterSuccessfulSpend (290–301) | M spend + test outer caller | Fake continuation gated by return value | Inactive0; after activation exactly1 continuation; SPENT/revoked/null/unheld lock | No actual P.ensure/vendor continuation |
| T21 foreignSpendAndReleaseNeverRevokeCurrentScopeOrClearOwnSlot (303–309) | M spend/release matcher | Two independent realms; foreign wrapper/owner/bundle | False operations; both exact wrappers/scopes/current leases preserved | Release foreign rejection before H-loss gate |
| T22 inheritedObservationLockDeniesRetrievalSpendAndReleaseWithoutRevocation (311–319) | M retrieval/spend/release | Exact O-held attempts before/after direct returned destroy | All refuse without revoke; outside lock release succeeds | Direct F loss, no full Android terminal assertion |
| T23 releaseRefusesBeforePermanentLossIncludingPauseAndStop (321–327) | M release + D304 loss | Initial and actual resume/pause/stop | Release false/valid scope-slot-owner preserved | Temporary-loss rows only |
| T24 actualPermanentHostLossThenReleaseRevokesScopeWithoutHReleaseOrWriterCleanup (329–339) | M release + F/H/R/G | Held exact G/r, direct F.destroy returns, then release | H invalidated/unreleased; scope revoked/slot null/PRISTINE; H diag/G/r retained | No D304/framework terminal proof; caller models returned loss; no physical cleanup |
| T25 releaseWaitsForActualD304DestroyTurnToFinish (341–350) | M release + D304 DESTROY | Try release in fake destroyCleanup, then after returned forwarder | During false/turn nonnull/current wrapper; after COMPLETED null turn/release true | Single normal stack; nested/null ambiguity not tested |
| T26 permanentClearFailureCanReleaseNegativeLeaseWithoutClaimingCleanSdkOrHost (352–359) | M release + F/H | Direct F.destroy clear throws; returns Refused | INVALIDATED/no receipt/unreleased; release true, H diagnostic identical/scope false | Not a clean receipt or framework-terminal test |
| T27 releasedHostDiagnosticCannotAuthorizeProvenanceRelease (361–366) | M release + H.release | Returned destroy then explicit core host release | Helper false; exact slot/scope/lease retained | H.release test-only unsupported selected lifecycle path |
| T28 aPreSpendReleaseAllowsBAndStaleAOperationsPreserveEverySuccessorIdentity (368–376) | M A/B release/issue + N | A returned loss/release; B share realm acquires next; old/A-as-B inputs | Distinct token; every stale op false; B same scope/slot/lease; dead A cannot reissue | Direct returned F loss; Android replacement not invoked |
| T29 staleWrapperCannotClearAnArtificiallySubstitutedSuccessorSlotOrRevokeItsScope (378–384) | M matcher/slot protection | Place B successor wrapper in stale A slot by reflection | Old/B-as-A spend-release false; successor slot/scope/lease preserved | Hostile corruption stimulus, no product write support |
| T30 postSpendDestroyReleaseAndNewBAllKeepProcessSpent (386–391) | M spend/release/issue + F | A spend then returned destroy; new B | Release/B grant null or false; SPENT/old scope revoked | No process reset |
| T31 lostWeakOriginalAfterIssuanceFailsClosedWithoutReleasingOrSpendingSuccessor (393–400) | M original/matcher | Clear weak original A/O after issue/activate | All helpers deny; exact slot/current lease/scope remain; B refuses | Intentional busy liveness cost, not GC proof |
| T32 lateIssuanceAfterLifecycleProgressOrPermanentLossIsNotARebootstrapRoute (402–408) | M issuer H gate | Active H, successful start-clear H, permanent-loss H | All issue null/owners PRISTINE | Released issuance/failed prior clear covered source, not this body |
| T33 freshAndPostFailureHolderNoneAreIdenticalButSourceProvenanceIsDifferent (410–418) | L actual failure + N | Fresh and completeFailure holders; independently fresh/spent owners | Equal NONE/null diagnostics; provenance PRISTINE vs SPENT/grant deny | Not automatic coupling; separate source histories |
| T34 closeNoEntrySuccessFailurePendingAndUncertainCannotRestoreSpentOwner (420–443) | M spend + actual P/L/S | Five real core histories after spend | Success Current; pending/uncertain Blocked/UNCERTAIN; all owner SPENT/revoked/null/B-denied | No SDK expression; failure/close final NONE source-supported, not separately asserted |
| T35 strictTextViewResidueStillRefusesNoSdkResumeWithoutSpendingProvenance (445–451) | M D304 strict absence | Add actual TextView child, resume with leased scope | REFUSED/H inactive/childCount1/lease-scope-slot unchanged | Fake framework, no shell execution |
| T36 pureOwnerAndLeaseHaveOnlyGraphFreeCoherentLocalStateAndNoResetOrCallbackApi (453–465) | N actual API/reflection | Inspect owner/token fields/methods; call grant/owns/spend | Fields monitor/state; lease owner-only; reset names absent/params token-only/no direct Android field; returns unheld lock | Structural types/source supplement graph reachability; not arbitrary stress |
| T37 privateAdapterShapeContainsOnlyBoundedCompositionAndHasNoLivePortOrResultCache (467–484) | M adapter/scope storage reflection | Inspect private classes/slot/helpers/lazy delegate | Four final fields/private helper/one slot/static private final delegate; unchanged D304 fields | Getter never invoked; source search separately proves caller0 |

Source-only/coverage limits: no injected allocation failure, exhaustive statement-level partial-failure interleaving, real GC/process kill or real Android super. T17 delay labels merely omit spend; T20 continuation is fake and calls no P.ensure. T25 covers destroyCleanup during a normal active turn, not every framework/end/nested-turn/direct-F intermediate seam. T24/T26 direct-F tests are not Android terminal proofs. T34 asserts Current for success and Blocked/UNCERTAIN for pending/uncertain; failure/close branch final holder NONE is supported by actual P/L source, not separately asserted there. T36 checks shape/local known returns, not whole-program lock stress. T37 reflection alone is not caller0; fresh source inventory supplies that evidence. These are explicit limits, not regressions or claims hidden by CI.

## 7. All Q1–Q50 answers

| Question | Answer / evidence |
|---|---|
| Q1 Is exact implementation delta isolated? | YES: exactly source2/test1 additions, deletion0; docs4 separate; §2. |
| Q2 Is pure owner truly Android/SDK-free? | YES: imports0/pure local state/identity, N9–68. |
| Q3 Is state coherent single PRISTINE/LEASED/SPENT? | YES: one sealed State; no Boolean combinations. |
| Q4 Is Lease graph-free except exact owner? | YES: sole issuer owner field, no graph/ID. |
| Q5 Can LEASED be replaced by grant? | NO: LEASED grant returns null unchanged. |
| Q6 Can foreign lease spend? | NO: exact issuer/current-token check rejects. |
| Q7 Can stale lease release successor? | NO: current lease===old fails after successor grant. |
| Q8 Can SPENT return to PRISTINE? | NO: SPENT absorbing. |
| Q9 Is any reset API present? | NO reset API. |
| Q10 Is persistence present? | NO persistence/storage/serialization. |
| Q11 Does process owner retain Activity/bundle? | NO process-to-Activity/bundle path. |
| Q12 Is production owner stable/private/static? | YES: private static companion lazy once, construction1. |
| Q13 Is production owner currently live-accessed? | NO: live owner getter/use0. |
| Q14 Is wrapper bounded to owner/lease/bundle/scope? | YES: four final bounded fields. |
| Q15 Does issuance authenticate exact original? | YES within trusted exact D296 factory/original main/no-O domain. |
| Q16 Can active/cleared/destroyed A issue anew? | NO for ACTIVE/clear-completed/INVALIDATED; failed clear alone can resemble fresh H, so adjacent creation source is still required. |
| Q17 Can B steal while A leased? | NO: owner busy grant refusal. |
| Q18 Does same scope survive genuine lifecycle before spend? | YES: same stored scope across actual six-event fixture before spend. |
| Q19 Does D304 classification spend provenance? | NO: D304 classification spends0. |
| Q20 Does scope retrieval mint a new scope? | NO: returns stored scope, new expression issuer only. |
| Q21 Does spend require H CURRENT? | YES: fresh host-only canonical CURRENT required. |
| Q22 Is spend exact order revoke→own-clear→spend? | YES: revoke→conditional exact own clear→owner.spend. |
| Q23 Can failed/stale spend restore scope? | NO: stale denies before mutation; partial refusal never restores. |
| Q24 Can stale A spend B's lease? | NO: exact original/wrapper/current lease checks reject. |
| Q25 Can holder NONE derive PRISTINE? | NO: no holder derivation. |
| Q26 Can closeNoEntry restore bootstrap? | NO: SPENT retained even closeNoEntry. |
| Q27 Can confirmed failure restore bootstrap? | NO: failure/NONE does not restore. |
| Q28 Can success restore bootstrap? | NO: success/L does not restore. |
| Q29 Can PENDING/UNCERTAIN restore bootstrap? | NO: pending/uncertain does not restore. |
| Q30 Is release restricted to permanent H loss? | YES as H-loss gate: unreleased INVALIDATED; terminal-return remains caller precondition. |
| Q31 Does release wait for D304 active turn to finish? | YES for a still-current normal D304 turn; not a whole-stack/null receipt (§4). |
| Q32 Can direct F.destroy outside D304 satisfy release gates? | YES: after direct returned F.destroy with turn null/exact tuple. |
| Q33 If yes, is that acceptable under trusted private placement or a defect? | ACCEPTABLE only trusted after-terminal private source placement selected by D306. No live violating caller; not universal helper guarantee (§4). |
| Q34 Can temporary pause/stop release provenance? | NO: temporary H inactive never meets INVALIDATED. |
| Q35 Can H.release authorize provenance release? | NO: released=true veto. |
| Q36 Can failed permanent clear still permit negative release? | YES after returned permanent terminal, with uncertainty retained, no clean receipt. |
| Q37 Does release perform H/V/G/SDK cleanup? | NO: no H.release/V/G/SDK cleanup. |
| Q38 Can post-spend destroy restore pristine? | NO: spent cannot match/release/grant. |
| Q39 Can A exact pre-spend release permit B? | YES: exact pre-spend release permits distinct B token/scope. |
| Q40 Can stale A mutate B afterward? | NO: stale A cannot mutate B slot/scope/current lease. |
| Q41 Can weak A/O loss auto-release? | NO: weak loss denies helpers/leaves busy. |
| Q42 Does owner lock call any external/core operation? | NO: owner lock local operations only. |
| Q43 Is D304 block unchanged? | YES byte-equivalent via whole Main restoration. |
| Q44 Are closed cores unchanged? | YES exact tree/compare bytes. |
| Q45 Is KNApplication unchanged? | YES install/source unchanged. |
| Q46 Are live raw init/lifecycle paths unchanged? | YES entire preexisting Main source restored, raw paths still reachable. |
| Q47 Do all37 test bodies use actual production/core code? | YES actual owner/adapters/cores; fake only external seams/stimuli/continuation. Full37 body mapping §6. |
| Q48 Is regression weakening0? | YES regression weakening0; old tests/config/workflow unchanged. |
| Q49 Does exact existing CI/artifact support D307? | YES exact existing head/run/job/logs/upload/API; metadata-only artifact (§9). |
| Q50 Is D307 safely closable bounded? | YES A bounded, D307 CLOSED bounded after D308 under specified placement; live activation NO. |

## 8. Fresh product inventory and dependency successor decision

Fresh53-file inventory:
- New owner one source construction expression at M6163; production getter/use0. N constructors in tests are isolated.
- issue/scope/spend/release each definition1, other main-source caller0. Match definition1 +5 internal helper calls only.
- New NoVendorEntryBootstrap expression1 at M6085 inside dormant issuer, live construction0. Wrapper publication1 and exact-clear2; no callback repopulation.
- D304 forwarder definition1, main-source caller0; D296 factory definition1, product caller0. D293/D296 live use0.
- D307 P.ensure/vendor expression0; no lineage/readiness diagnostic live use.
- Actual raw init onCreate M2793, locate M3750 (button route in createDrivingShell), permission callback M3786 → helper M3667 → sole initializeWithAppKey M3686.
- Live onStart2800/onResume2814/onPause2830/onStop2846/onDestroy2861 remain raw, Boolean-controlled SDK/map paths. Raw success M3706–3708 Boolean/O/raw attach preserved.
- createDrivingShell M2878–2885 mounts canvas then calls showCanvasPlaceholder. M3736–3745 removes children/adds a TextView. D304 map absence requires bracketed physical childCount0 plus all logical/pending/debt/root/pair/producer/endpoint slots absent. T445–450 confirms TextView child retained/H inactive/REFUSED/lease unspent.
- KNApplication super→KNSDK.install remains byte-equivalent; install is separate from init admission domain.

**Earliest remaining prerequisite: pre-first-resume navigation canvas/status ownership design.** Merely publishing D296 bundle and D307 lease would still fail unchanged D304 no-SDK resume on today's TextView child. H cannot complete CURRENT, so ordinary init-spend/ensure cannot become eligible. Fixing that with a guessed TextView exception, broad raw removal or direct H activation would violate strict absence and all-writer ownership.

D306 §7 leaves either genuinely empty navigation canvas with separately owned non-canvas status, or independently reviewed exact placeholder-absence transport as future alternatives. D295/D296 freeze first-writer custody/placeholder mediator but do not freeze the future empty-canvas UX/transition contract. Hence no bounded implementation is fully frozen here. The successor must compare and freeze that smallest design before live bundle/lease/lifecycle/atomic init trigger integration. sdkInitialized retirement, accepted r/L delivery, D293 postcommit presentation, all-writer migration and device/live validation follow their dependencies; none is selected or executed now.

## 9. Existing CI and artifact independently retrieved

Run **36815321103**, attempt **1**, job **110219009754** (build), exact head **e8ead532819f2ae14d49d190012daaebe1f5c381**. Fresh run API completed/success; job API completed/success; backend/model, Android unit, assemble and upload steps all success. Checkout log prints exact head.

Backend npm test: **479 tests,479 pass,0 fail**. Existing unchanged workflow executes **gradle -p app/android :app:testDebugUnitTest --stacktrace**, without --tests/filter. Logs show compileDebugKotlin04:30:38Z, compileDebugUnitTestKotlin04:31:17Z, testDebugUnitTest04:31:41Z, BUILD SUCCESSFUL in1m52s. assembleDebug04:32:06Z and BUILD SUCCESSFUL in23s; its Kotlin main task was up-to-date after unit compilation. Supports full unfiltered unit/main+test compilation/debug build PASS bounded, including existing regressions in that suite. No per-class execution counts or separate focused run inferred. No test XML uploaded by existing workflow.

Artifact API and successful-upload log agree: **ASRA-debug-v0.5.21**, ID **11140898834**, size **48,933,980 bytes**, digest **sha256:23ba01c70c125ecbb85e320493b1ff8ff8f38061798fbae0f7d98f4868c01b7f**, exact implementation head. expired=false at audit; created2026-10-01T04:32:09Z, expires2026-10-08T04:32:06Z. Metadata retrieval only; APK download/execution0. No quota failure/rerun.
[Existing CI](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36815321103) · [Artifact metadata link](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36815321103/artifacts/11140898834).

CI supports tested source behavior/compilation; it does not prove caller terminal placement, physical vendor support or current live safety. D308 runs no new unit/build/CI.

## 10. Evidence limits, global state and docs closeout

Current raw init/lifecycle remain reachable; TextView residue remains. Stable owner first access after unknown history is unsafe; atomic migration not done. Live issuance/retrieval/spend/release/lifecycle bootstrap/init mediation caller0. Real process kill, real SDK/vendor behavior, Android framework timing, arbitrary async/worker/malicious ports, global multi-Activity arbitration, whole-heap/GC, physical cleanup, complete all-writer mediation and final V1 liveness not proven. Caller-supplied canonical source, creation boundary and terminal-return placement remain obligations, not receipts inferred from H/slot diagnostics. Production activation NO.

Preserved: Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE; **D307 CLOSED bounded after D308**; D304 CLOSED bounded after D305; D306 A design authoritative; D303 A-only authoritative; D302 NO SEND authoritative; D301 DRAFT ONLY / NOT SENT (response NOT RECEIVED; matrix NO ROW SELECTED); D300 verdict D/cadence UNKNOWN; synthetic late-first-init replay UNAPPROVED; D299 safety frozen; D298 logical frozen; D296 CLOSED after D297; D293 CLOSED after D294; D290 CLOSED after D291; D287 CLOSED after D288; INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED; D266 separately DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED.

D308 source/test/core/Manifest/Gradle/workflow/config/policy changes0; new unit0/build0/CI rerun0/APK download0/device0/vendor SDK0/AWS/provider/secret0/vendor contact0. No email/DevTalk/ticket/form/issue/chat/phone/login/recipient/browser/send; no research/vendor docs/AAR. D301/D266/D304/D307 immutable content preserved. Audit plus additive newest prefixes in HANDOFF/TEST_STATUS/FUEL_CONTRACT only; historical bodies preserved; docs4 [skip ci]. Final remote/sole parent/start→final ahead1/behind0/tree/stats/deletion0/whole-tree and exact source/test/docs readbacks checked after push; final SHA is reported externally to avoid circular self-hash.

## 11. Exactly one NEXT EXACT TASK

**D309 — GPT-6.1 Sol / High — PRE-FIRST-RESUME NAVIGATION CANVAS / BOOTSTRAP STATUS OWNERSHIP — STRICT EMPTY-CANVAS COMPATIBILITY WITH D304 — DESIGN / EVIDENCE AUDIT ONLY.**

Determine smallest safe initial canvas/status architecture: compare genuinely empty navigation canvas plus independently owned non-canvas status with exact reviewed placeholder-absence transport; inventory first writer/status updates and loss ownership; freeze bundle/G/D304 absence boundaries and future ordering without placeholder exception, broad cleanup, H activation shortcut or closed-core edit. No live bundle/lease/lifecycle/init migration, source/test implementation, SDK/vendor/device execution or activation. D309 NOT STARTED. STOP.
