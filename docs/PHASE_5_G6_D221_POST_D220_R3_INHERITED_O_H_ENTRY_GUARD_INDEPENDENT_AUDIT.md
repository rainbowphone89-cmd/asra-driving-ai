# G6 D221 — post-D220 R3 inherited-O H-entry guard independent audit

## Decision and provenance

**Verdict A. Concrete residual R3 implementation blocker NO.** D220 provides bounded source closure of the inherited exact original-O → H reverse lock edge at the audited dormant custody H entries. This is an independent source/test-body/existing-CI audit, not new execution. Real product outside-O handoff, actual callback lane, general two-worker runtime and external H misuse remain OPEN, as do R1/R2/R4/R5.

Remote main checked first: expected and observed `1524aae7f36689401061f0864cfca84074eb3b75`. D219 input `eb73f0e1bbcc9e52e69d369747622ecb10f84a77`; D220 implementation `cc20881fb5ce65cdc332361e89df98ec029226ba`; D220 closeout `1524aae7f36689401061f0864cfca84074eb3b75`. Contracts: D219 debt/drain audit, D220 provenance and D217 H-entry inventory. D215 R1/R2/R4/R5 sections were read only to verify residual separation and choose one next prerequisite.

Independent compare is exactly two files: MainActivity.kt **+31/−9**, OriginalRootLaunchCustodyTest.kt **+80/−0**. M prefix before dormant custody and suffix from dormant original-A ingress are identical to D219, preserving existing product launch/callback/lifecycle/voice/delegate bodies. T at D218 final `6bf7739b305c1e6f326afec1d2f9b4c48d1dca5c`, excluding only its closing class brace, is an exact prefix of current T; all 26 existing bodies and fixture are unchanged, four appended bodies make 30. No product caller or driver was installed.

Source shorthand: M = app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt; T = app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt; H/O/P/C = LegacyHostGeneration/ActiveGuidanceSnapshot/LegacyGuidancePreparedEvidence/LegacyGuidanceOwnership source files in action.

## Independent complete H-entry inventory

Search of the actual owner/support block finds the seven direct custody H calls below and one debt.process.fail inside the existing drain. No additional custody H.inspect/lifecycle/release call is present. Original O is captured from the exact original capsule or original immutable attachment weak reference, not selected from a newly-current Activity/O. On each hit, retirement denies locally before H; adopted claim debt may remain.

| Entry | Exact guard / call at D220 M lines | Verdict |
| --- | --- | --- |
| prepareAndClaim beginLaunch | 539–543 / 544 | SOURCE-PROVEN. Guard follows local ACQUIRING mark. Hit first closes acquisition to CLOSED_NO_CLAIM, then retires; H begin/claim issuance0, no fake debt. P is already adopted and retires; exact C attempt disarms. |
| prepareAndClaim post-bindClaim effect | 561 / 562 | SOURCE-PROVEN. Final fresh(cap) precedes guard. Hit retires adopted claim to debt before effect or worker escape. |
| factory pre-bind effect | 726–728 / 729 | SOURCE-PROVEN. Identity checks precede guard; hit returns STALE before reservation, bind/O.bindPendingTrip or route SUCCESS. |
| factory bind | 738–740 / 742 | SOURCE-PROVEN. A separate guard follows local trip reservation; hit retires/clears capsule and returns STALE rather than publishing trip authority. |
| factory post-bind effect | 754–756 / 757 | SOURCE-PROVEN. H.bind success and intervening freshness/identity checks are followed by a new guard; hit prevents SUCCESS. |
| final effect | 925 / 926 | SOURCE-PROVEN. P/key/evidence and first fresh(cap) checks precede guard; hit retires, so neither final H check nor accepted body executes. |
| final checkBoundTrip | 928 / 929 | SOURCE-PROVEN. Separate guard exists after H.effect result; the result is not reused as monitor permission. |
| retirement exact fail | drain 626–627; reserve 636–640; fail 645 | SOURCE-PROVEN. Retire 975 invokes drain only. Promoted original O is checked before reservation; inherited monitor returns PENDING_MONITOR/H.fail0. No direct H.fail was reintroduced into retire. |

No parent/widget getter, Activity/current-O lookup, driver, scheduler, callback or arbitrary external effect lies between each guard and its H call. Begin's successful guard path proceeds directly to H. Bind's intervening try boundary adds no call. Drain's intervening work promotes original weak A, validates exact original identity, and reserves local attempt state; it does not run external callbacks or switch O.

## Denial, lock graph and primitive preservation

M943–978 retire irreversibly marks retired, detaches final gate/raw capsule, captures P/claim, publishes exact debt and clears command/reply authority under owner-local lock. Gate.fail, P.retire, exact C.disarm and drain execute after that lock is released; capsule.clear is in finally. Gate.fail is local gate state only. P.retire and C.disarm are local core-state operations and do not enter H/O; no cleanupSucceeded, C FREE or root settlement is issued. Owner-lock bodies contain local fields/references, not Pco/S/P/C/H/O/L/V/driver/scheduler/parent/widget or gate calls. A capsule-null early return is unchanged; source initializes capsule before publication and only first retirement nulls it under the same lock, so no newly reachable cleanup-loss branch was identified.

Within the audited custody call edges, inherited original O → H is absent. H → deterministic O remains allowed: H validates original identities and currentClaim under its monitor before the supplied O operation. O begin/bind/current-pending/fail methods synchronize on exact O and operate on exact pending generation/trip. This verdict does not constrain arbitrary external code called from a parent getter, external misuse of H, or another thread holding O.

Byte comparison shows D218 acquisition helpers/offer/drain and retirement bodies unchanged by D220; debt/enums/fields are also unchanged. The only new acquisition action is the pre-begin guard's close-without-result then retire. AWAITING_RESULT remains nonterminal, PENDING_MONITOR keeps debt unreserved, missing original weak A/O yields BLOCKED_UNAVAILABLE without substitution, and outside-O drain uses the same retired receiver/fixed claim with one-shot reservation. Duplicate attempts remain inert. H refusal before the O callback preserves a successor claim; the test verifies an actually bound successor pending trip, not just a stale refusal. No automatic outside-O scheduling or product handoff was added.

## All 30 test bodies: evidence classification

Every body and the fixture were read. In the table, EXECUTED means inherited D220 full unit CI; D221 ran no test. It reports the actual bounded stimulus/assertions, not universal call-count or threading proof.

| # | Case / actual assertion boundary | Classification |
| --- | --- | --- |
| 1 | Normal worker/route/final chain, accepted once, retired and no entry | EXECUTED |
| 2 | ERROR_ONLY reaches handler but accepted0 | EXECUTED |
| 3 | Empty/contradictory route denies final producer | EXECUTED |
| 4 | First factory reply and no replacement rebind | EXECUTED |
| 5 | Inline arrival then enqueue throw denies acceptance | EXECUTED |
| 6 | Factory/route ambiguous submission retires with uncertain accounting | EXECUTED |
| 7 | Same view with newer attachment token cannot revive old owner | EXECUTED |
| 8 | Re-running X final command leaves Y unchanged; not a coherent X tuple/Y substitution test | EXECUTED, narrow |
| 9 | Duplicate/late arrival and redundant retire; no live successor stimulus | EXECUTED, narrow |
| 10 | One wrong-lane arrival thread denies; not general two-worker proof | EXECUTED |
| 11 | Staged route/final dispatch then throw blocks child submission | EXECUTED |
| 12 | Worker-start throw/contradictory factory no route | EXECUTED |
| 13 | Stale/duplicate route response cannot rewrite outcome | EXECUTED |
| 14 | Individual P/key/claim/binding/early/trip forgeries deny final | EXECUTED |
| 15 | W/token/L/H loss before arrival; not last-parent-seam loss | EXECUTED |
| 16 | Old already-retired owner/token does not clear newer attachment/owner | EXECUTED, narrow |
| 17 | Route classification throws, capsule cleared, uncertain count | EXECUTED |
| 18 | Prohibited direct fields/product slots absent; not closure graph/GC proof | EXECUTED, narrow |
| 19 | Retire under original O detaches cap/fails gate, P retired/C disarmed, H claim and bound O trip remain | EXECUTED |
| 20 | Explicit outside-O drain returns exact pending cleared then duplicate inert; unbound trip predicate alone was not proof of clearing | EXECUTED |
| 21 | Nested O: inner exit still pending, outer exit permits exact drain | EXECUTED |
| 22 | New H claim, actual new O pending trip, successor slot/token survive old stale drain | EXECUTED |
| 23 | No drain remains retired/accepted0/debt pending/H claim present/C PREPARED-disarmed | EXECUTED |
| 24 | Explicit weak A/O clearing gives BLOCKED_UNAVAILABLE and inert duplicate; not GC proof | EXECUTED |
| 25 | Reflection/manual exact offer models ACQUIRING→AWAITING_RESULT→debt; not actual R5 return/adoption race | EXECUTED primitive; OPEN EXECUTED EVIDENCE for R5 |
| 26 | Direct debt field structure and zero-arg drain; transitive graph needs source proof | EXECUTED, narrow |
| 27 A | Actual create under O returns null; slot null, no H claim, no factory reply/stages, C PREPARED-disarmed | EXECUTED observable state; SOURCE-PROVEN H.begin0/retirement |
| 28 B | Actual factory reply under O retires with pending debt/accepted0, no bound trip/route, exact drain once outside | EXECUTED observable state; SOURCE-PROVEN pre-effect/bind0 |
| 29 C | Valid bound trip/final arrival under O retires with pending debt/accepted0 and live H claim, then drains | EXECUTED observable state; SOURCE-PROVEN final effect/check0 |
| 30 D | Actual factory-guard debt followed by successor H claim/bound O trip; stale old drain preserves slot/token/new pending and duplicate inert | EXECUTED |

There is no direct H invocation spy in the four new tests. Claim absence/presence, pending-trip state and denial are observed; H call0 is established by source guard ordering, not counted by those assertions. In #27 create never starts a worker itself even on success; absent driver activity alone is therefore not a standalone worker-submission counter. Null create plus the source guard/retire path establishes denial. #28 checks no bound trip and no route command; #29 starts with an actually bound trip and checks accepted0. No concrete R3 defect was found in these cases.

The individually unexecuted schedules remain **SOURCE-PROVEN guard placement + OPEN EXECUTED EVIDENCE**: post-begin/pre-worker effect, bind entry, post-bind effect and final checkBoundTrip. A surrounding synchronized(O) on normal create hits the earlier begin guard. Between successive calls on the continuing frame, local P/adoption/identity operations or an O synchronized method returning do not transfer retained monitor ownership to that frame. A parent getter can reenter another frame under O, but releasing its synchronized block before returning does not leave that monitor inherited by the original continuation; each reentered custody path has its own guard. Final effect→check has no intervening external seam. Missing artificial production test hooks is not a concrete defect. This does not establish arbitrary callback/runtime schedules.

## Remaining defects and the one next prerequisite

R3's guards do not repair the following source schedules:

- **R1 OPEN:** M929–933 checks H/O then calls final fresh(cap). Its M512 parent getter can invalidate the old O pending launch/H or raw slot/W relationship and still return the original canvas; only L/V/currentCap are checked afterward. Final acceptance can still pass this last-parent loss. D220 adds guards before H calls, not the missing post-parent validation.
- **R2 OPEN:** unchanged worker start captures cap/driver in durable factorySubmit, and CustodyWorkerCommand.run still accepts a separately supplied body. Raw retained closure and interchangeable command/body issues remain.
- **R4 OPEN:** unchanged M248–278 attachment finish returns on missing weak W/O or commit refusal without full exact cleanup; first parent throw can abandon pending attempt, second parent throw can abandon committed token and pending record. There is no failure-safe cleanup ownership around those seams.
- **R5 OPEN:** returned P can lose adoption before M529; returned H claim can lose adoption at M550 before M553 offer. A later idempotent retire does not adopt/clean that returned result. The primitive's ability to accept a returned claim is not wiring for this race.

**Choose R4 only as the next concrete source prerequisite.** The attachment attempt/commit produces the record required by create (M467–476 and M992–993); its transaction is earlier than owner P/H acquisition (R5), worker continuation custody (R2), and final eligibility (R1). A stale pending record can prevent the next attachment begin altogether. This is a source dependency/order decision, not a claim that all other repairs technically require R4 to be edited first. The smallest selected repair is the existing dormant attachment transaction: exact pending-attempt/returned-token cleanup on weak-loss/refusal/throw, conditional original slot cleanup and post-seam exact validation, preserving successor tokens and inherited-O H-entry rules. No owner R1/R2/R5 repair or physical product adapter is included.

## Inherited CI, documentation and state

Independent run metadata, job steps and decoded logs for [run 36334402124/job 108662368474](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36334402124/job/108662368474), attempt1, confirm checkout of `cc20881fb5ce65cdc332361e89df98ec029226ba`, model tests479/pass479/fail0, full Android unit/Kotlin compile PASS, debug build PASS. Artifact upload failed with storage quota; overall workflow FAILURE. These are D220 execution results, not D221 executions. CI was not rerun.

D221 changes only this audit and minimum prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, with [skip ci]. Source/test/Gradle and product remain untouched. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. No pair/scope, claimAssembly/compose, delegate install, C.enter, INIT/NEW, C FREE/root settlement or SDK/provider/device action.

**Exactly one NEXT EXACT TASK: DORMANT CUSTODY ATTACHMENT / R4 EXACT ATTEMPT-TOKEN FAILURE CLEANUP + DETERMINISTIC TESTS ONLY.** Selected, not started. STOP.
