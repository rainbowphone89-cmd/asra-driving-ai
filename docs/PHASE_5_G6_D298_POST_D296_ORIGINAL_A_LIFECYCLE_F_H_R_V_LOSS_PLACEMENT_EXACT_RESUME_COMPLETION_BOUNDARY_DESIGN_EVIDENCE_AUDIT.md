# D298 — Original-A lifecycle F/H–R/V loss placement and exact resume completion

Date: 2026-10-01 Asia/Seoul. Requested profile: GPT-6.1 Sol / High.
Task: DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict and bounded conclusion

**B — SMALLER PREREQUISITE REQUIRED. Production activation NO.**

The original-A logical lifecycle contract is frozen below: every start/resume-preparation/pause/stop/destroy invalidates R before its F transition; temporary events retain V/published record/raw and deny navigation through H; destroy invalidates V after permanent F/H invalidation. Exact F resume completion follows all applicable successful external work and bridge completion. F rejects stale/foreign/duplicate completion; sticky failed-clear poison is preserved. G and D290 debt have separate owners.

A complete SDK/map-capable dormant lifecycle mediator is not yet implementation-ready. There is a concrete composition gap, not an established defect in a closed core:
1. MainActivity publishedCustodyAttachmentFresh(M321–334) requires H CURRENT. Resume preparation deliberately makes H inactive. Using this predicate to authorize the map-resume prerequisite would create an activation cycle; using raw naviView bypasses original record/V/L evidence.
2. F exposes prepare/complete/abandon, but no non-consuming current-resume predicate. R1 prepare → super seam → pause → R1 continuation cannot reactivate H, yet a naive effect port could still forward stale SDK active/map resume before the final Stale result. H INACTIVE and unchanged L/V cannot distinguish that interrupted R1 from a legitimate pending resume.
3. SDK late-success catch-up must belong to exact eligible original delivery/postcommit transport, not a consumed resume token. D281 explicitly leaves vendor catch-up and lifecycle-forwarding ownership unresolved. Existing map calls and fake attachment tests do not close that gap.

A port returning success without a source-owned target/freshness/applicability contract is not evidence. Narrowing the implementation to no-SDK happy paths would leave the requested applicable SDK/map rows unresolved. Therefore choose one smaller **physical lifecycle-forwarding custody design** prerequisite, not a full mediator implementation, core repair, historical reaudit or vendor activation. The required fail-closed rules are frozen; the unresolved transport mechanism is identified explicitly.

Closed F/H/R/V/G changes required now: **F NO; H NO; R NO; V NO; G NO.** Existing APIs suffice for the logical-loss and final activation rules. This does not assert that they already provide the missing external forwarding mechanism. No core change is authorized or inferred merely because F lacks a query. A successor must first determine a minimal private suppression/target contract or identify a specific justified API obligation.

## 2. Exact starting gate, authority and source evidence

Verified starting remote main: 7f51c2e1cd4d0b9e9f86a18d6acb14f0ed66cf5a.
Actual starting tree: acbdb91c3e0701fe699c89a3459cc2ab506b9a2e.
Its sole parent: e4d9b945aae7d2bcc4b68c45fc1b3d5fcc986f77.

Fresh parent→start compare: ahead1 / behind0 / commits1; exactly docs4; D297 +256/-0; CURRENT_HANDOFF, TEST_STATUS and FUEL_ARCHITECTURE_CONTRACT each +13/-0. Deletions0; source/test/config/policy/workflow delta0. Start condition PASS.

Controlling read order: MASTER v1.6 → PHASE MODEL v1.6 → latest authoritative HANDOFF → D297 → D296 → D295 → D281 → D280 → D279 → D278 → D277. HANDOFF's current authoritative prefixes control; unrelated historical bodies were not reaudited. D275/D276 did not require reopening: actual X construction and existing X tests supply the narrow canonical-context evidence.

Remote recursive tree is untruncated; AGENTS.md absent. All49 current Kotlin main files and three main XML files were accepted only after Git blob hashing cached bytes against this fresh tree; all68 available inspection files matched, mismatches0. Mandatory older documents and nine targeted test files were fetched at the exact starting SHA. Current MainActivity blob cac5de5b8f50677a743da2a354fabad6345715a0; the D296 focused test blob 40898f5029b5f51e6160e5c978862a16d514e397. Source is authoritative over older shifted line numbers.

Anchors: M = app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt; O = action/ActiveGuidanceSnapshot.kt; F/H/R/V/G/X/L = their named action classes. Tests are under matching src/test/kotlin/com/rainbowphone89/asra/action paths. This is source/test-body evidence only, no newly executed behavior.

## 3. Current live chronology and fresh product inventory

| Current event | Exact source order at starting main |
| --- | --- |
| onCreate M2364–2380 | super2365 → log → location-controller construction → audio manager → setContentView(createDrivingShell())2373 → TTS → permission-dependent raw SDK init or placeholder. Shell creates canvas2464, mounts it2467 and writes first placeholder2468. No bundle construction. |
| onStart M2383–2395 | bridge.begin2384 FOREGROUND_ENTER outside try → direct O2386 → super2387 → sdkInitialized branch SDK foreground2389 → bridge.end2392 in finally → log2394. |
| onResume M2397–2411 | bridge.begin2398 ACTIVITY_RESUME outside try → direct O2400 → super2401 → SDK active2403 if Boolean → raw view/map getter and ignored runCatching resume2404–2405 → bridge.end2409. |
| onPause M2413–2427 | bridge.begin2414 ACTIVITY_PAUSE outside try → direct O2416 → raw view/map pause2417–2418 with ignored runCatching → SDK resign2421 if Boolean → super2423 → bridge.end2425. |
| onStop M2429–2442 | bridge.begin2430 BACKGROUND_ENTER outside try → direct O2432 → location stop2433 → SDK background2435 if Boolean → log2437 → super2438 → bridge.end2440. |
| onDestroy M2444–2458 | bridge.begin2445 ACTIVITY_DESTROY outside try → direct O2447 → speech cancel/destroy/null → TTS stop/audio-focus abandon/shutdown/null → super2455 → bridge.end2457. |
| SDK callback M3275–3292 | runOnUiThread3276; failure UI/raw placeholder; success Boolean=true3289 → O.onSdkReinitialized3290 → raw attach3291. No accepted canonical request/r/L/H delivery predicates. |
| raw attach M3297–3316 | construct/configure → raw assign3302 → remove3303/add3304 → ignored map resume3305 → UI/log; catch invokes raw placeholder. Not D293 publication. |

Five direct O lifecycle sites: M2386 FOREGROUND_ENTER, M2400 ACTIVITY_RESUME, M2416 ACTIVITY_PAUSE, M2432 BACKGROUND_ENTER, M2447 ACTIVITY_DESTROY. Future migration **moves** each into its corresponding F authenticated clear callback; exactly one matching O mutation on an actually executed successful clear, no separate duplicate direct call. Idempotent repeated destroy does not clear twice. O.onSdkReinitialized(M3290/O1873) is a separate SDK-success event, not a sixth lifecycle clear.

Fresh all-main textual/call-site inventory: fixed bundle factory M818 declaration, publication M831 only; product construction/caller0. Placeholder mediator M885 product caller0; D293 installDormantPhysicalView M625 product caller0; native transports product construction0. F lifecycle product callers0. R.invalidateOriginalInterval owner callers0; V.invalidateOwnerInterval owner callers0. Current four SDK lifecycle calls and two lifecycle map operations remain raw. A third raw map resume is attach M3305. No new V producer or lifecycle wiring exists.

sdkInitialized is declared M179, written true M3289; four lifecycle branch reads M2388/2402/2420/2434. Other main reads remain M2614/2835/3251/3332/3336/3340/3400/3406/3427/3923/4396/4682/5173/5312/5966/5970/5975/5980. It remains a raw product guard/cache; none is promoted into L, H or forwarding authority here.

## 4. Fixed owner, lane and lock contract

D296 M806–834 fixes weak original A/O plus X/F/R/V/G in one once-published private bundle. Future insertion remains immediately after successful super.onCreate and before shell/first placeholder. No live insertion now. Lifecycle entry authenticates this Activity's exact published bundle, weak original A/O, actual original main lane, unchanged X/F/generation/R/V/G associations and no inherited exact O monitor. No latest Activity, substitute O, reconstructed bundle or cached CURRENT permit.

D280 governs all six H-transition entry methods: clearForStart/Pause/Stop, prepareResume, completeResume and destroy. Immediately recheck Thread.holdsLock(exact O) and actual lane before each contiguous F/H entry; no external/O-acquisition seam between gate and entry. Rejection means F/H transition0 and direct O fallback0, not a fabricated inactive/cleared receipt. H may truthfully remain in its prior state on an invalid calling context; such an invocation supplies no ASRA eligibility evidence. Required framework forwarding still belongs to the platform wrapper.

F authenticated callback resolves its weak original owner and checks exact identity(F56–60). Normal callback body is only receivedOwner===O_A verification plus typed O_A.onLifecycleDiscontinuity(fixed event). H monitor → short O instance monitor; never inherited O → H. No R/V/G, SDK/map getter, framework/UI/canvas/parent, bridge, log/post/wait/provider work under H/O.

Bridge O1575–1584 increments event depth, invalidates live-event facts and returns; O1632–1634 decrements positive depth. Bridge methods O2526/2528 delegate only to those synchronized local methods. They return before H entry, so sequential bridge→F is not nested O→H. Bridge alone does not clear H claim, R or V and is never H authority.

### Bridge-entry failure clarification

Do not claim bridge.begin grants/transfers any H/R/V/G ownership. A failed begin supplies no activation or clear receipt. Also do not silently leave a previously ACTIVE H usable: D277 §3 explicitly requires conservative original-custody failure loss. With a valid original gate, invalidate R and execute the corresponding F inactive/destroy operation with a short authenticated local callback that reports the entry failure by throwing; O lifecycle mutation0, no no-op clear receipt, no external operation in that callback. Temporary failure poisons H; destroy retains permanent unknown evidence. This is a failure branch of the local mutation contract, not an SDK/bridge call under H or a direct O retry.

A matching end is required for an entry actually begun. Actual native begin increments depth before subsequent local invalidation; throwing after that point still needs balance. A fake port that can fail before entry must truthfully distinguish not-entered from entered-failed; unconditional end of an unrelated outer interval is forbidden. That transport/result detail is included in the smaller prerequisite. Current begin-outside-try does not provide this robust wrapper. No recovery from fatal VM/allocation failure is promised.

## 5. Frozen logical placement and external-order requirements

G action in every row is NONE. R invalidation is outside H/O, after bridge begin and before F/H clear/O mutation. No external framework/SDK/map seam lies between these logical operations. Temporary V disposition is explicitly no V call. Destroy V invalidation follows F.destroy/H loss outside the callback, before cleanup/framework external work; it must still be attempted on a returned F refusal when the original owner gate remains valid.

| Future event | Frozen logical and external order |
| --- | --- |
| onStart | valid original gate → begin(FOREGROUND_ENTER) → R.invalidateOriginalInterval → V preserve → F.clearForStart{O FOREGROUND_ENTER} → super.onStart → eligible applicable SDK foreground → matching end → log outside authority transaction. H remains inactive. |
| resume preparation | valid gate → begin(ACTIVITY_RESUME) → R.invalidateOriginalInterval → V preserve → F.prepareResume{O ACTIVITY_RESUME}. Prepared returns exact token only after successful clear. No new presentation r. |
| resume completion sequence | with Prepared token and H inactive: required super.onResume → applicable authenticated SDK active → applicable exact physical map resume → matching bridge.end; only all-success + fresh original calling context + exact F token permits completeResume. No external work inside/after that activation transaction. Unknown applicability is refusal, never silently skipped. |
| onPause | gate → begin(ACTIVITY_PAUSE) → R loss → V preserve → F.clearForPause{O ACTIVITY_PAUSE} → applicable exact physical map pause → applicable authenticated SDK resign → required super.onPause → end. |
| onStop | gate → begin(BACKGROUND_ENTER) → R loss → V preserve → F.clearForStop{O BACKGROUND_ENTER} → location stop → applicable authenticated SDK background → log → required super.onStop → end. A separate genuine clear, not a duplicate pause event. |
| onDestroy | gate → begin(ACTIVITY_DESTROY) → R loss → F.destroy{O ACTIVITY_DESTROY}, internally revoke pending then permanent H loss → V.invalidateOwnerInterval → voice/TTS/audio cleanup → required super.onDestroy → end. No H.release, fields reset, child removal or G release. |

Revocation occurs inside each F entry before its H transition(F63–65/123–125); newer prepare replaces the preceding token(F81–83). There is no public revoke-only API. Therefore do not invent a pre-bridge call to private revokePending: in the valid normal path bridge/R/F are contiguous local steps with no framework/vendor seam, and the bridge failure path must still perform F loss. Event-entry revocation means before ordinary external lifecycle work, not a nonexistent API invocation at the first source statement.

R false means already empty, not refusal or failed cleanup. True/false both deny old r; neither issues a new r or proves process outcome. If an unexpected R operation throws, continue required F/H loss and required platform forwarding, deny resume completion and preserve uncertainty; do not fabricate R success. Existing R has only bounded local reference work; such faults are not a new supported runtime promise.

Temporary V policy derives from actual predicates: V.matchesCurrent checks identity/H-reference/L-reference but does not observe H state. M321–334 separately requires current H, holder L, record/raw/canvas/original identities. H inactivation immediately denies their combined use while retaining exact t/record/raw for a later clean resume. Broad temporary invalidation would leave record/raw with no matching t; current D293 cannot authenticate/rebind that same raw and D296 rejects the resulting ambiguity. It would force a downstream same-raw/attachment-only repair unnecessarily. Retention is not an old launch-claim revival.

Destroy differs: permanent H loss → V.invalidateOwnerInterval removes current t and pending p. INVALIDATED versus ALREADY_EMPTY is truthful local identity disposition only. Activity record/raw/physical child can remain; no lifecycle clean receipt or new view identity is issued.

### Required framework and exception forwarding

ASRA refusal/poison does not authorize skipping a required super call. Future wrapper attempts each required super once: start/resume first in their external sequence; pause/stop/destroy in protected cleanup-finally after earlier cleanup attempts. Earlier bridge/ASRA/location/SDK/map/log/voice failures cannot bypass that attempt. Matching bridge exit is protected by a further finally. Super throw is itself an attempted failed framework effect, never evidence of success and never retried.

Failure collection must preserve first failure plus later failures outside core locks; no secondary exception may turn an unsuccessful resume into success. Resume failure skips later positive SDK/map effects and attempts only outstanding required framework/bridge finalization, then exact token abandonment. Pause/stop/destroy cleanup forwarding requires exact original transport eligibility even after H loss; H ACTIVE is not a blanket teardown precondition. A transport without that eligibility contract remains blocked, not a fabricated cleanup success. Fatal process failure is outside any finally guarantee.

## 6. Exact resume identity, success, poison and reentry

F.prepareResume allocates exact opaque ResumeInvocation, publishes pending under its local lock, calls H.markInactive with authenticated clear, then returns Prepared only if still exact and Applied. Refusal clears that pending; supersession returns Stale. Sticky prior poison can allow a later successful clear/Prepared yet completion must still refuse CLEANUP_UNKNOWN; do not equate Prepared with recoverability.

F.completeResume(F98–113) under resumeLock verifies issuer and pending exact identity, consumes pending, resolves weak original host/O and calls same-context H.markActive with no owner callback/external seam. Foreign/stale/duplicate returns Stale, no H/O mutation. Consumed-token Refused is terminal, not permission to retry. Caller must check actual slot/A/O/lane/no-O before entry; F alone does not enforce Android lane or inherited monitor.

Activated means H ACTIVE only. It does not issue L/t/g/claim, prove SDK/map readiness, clean C, finish endpoint debt, activate guidance or authorize a real call. After clean pause a fresh claim may eventually be admitted; the retired old claim never returns.

Any applicable super/SDK/map/bridge failure or lost original freshness denies completion. Once safe original-lane discipline permits, abandonResume(exact old token); true removes only that token, false preserves a newer/foreign/consumed state. No retry, loop, bare markActive, token reconstruction or replacement F/H. If completion is rejected while O-held/off-lane, do not call F completion anyway; defer only rightful exact abandonment to valid discipline without posting an activation. H diagnostics remain truthful, no fictitious transition.

R1→pause/stop/start/destroy revokes F pending before external work. Late R1 complete is Stale; late abandon false cannot revive/cancel anything. R1→R2 replaces pending; R1 complete/abandon cannot affect R2; only R2's own entire successful sequence can activate. Complete twice: first may activate, second Stale. Complete→abandon false. Abandon→complete Stale. These exact terminal properties are established; prevention of **intervening stale external SDK/map forwarding** is the smaller open prerequisite.

H.clearLifecycle(H122–148) publishes inactive/invalidated, retires claim and discards prior completedClear before resolving/mutating O. Non-permanent owner absence/throw sets lifecycleClearFailed permanently. Later successful start/stop/resume clear can record its own success but never clears this flag. H.markActive refuses CLEANUP_UNKNOWN. Permanent destroy clears weak host/owner, never revives or releases. Failed final clear retains CLEANUP_UNKNOWN; successful final destroy after earlier poison can truthfully report HOST_STALE_CLEARED, while remaining permanently invalidated. The latter does not rehabilitate the earlier failure. Repeated destroy does not rerun O.

## 7. First resume, SDK/map transport gap and late catch-up

### Activity-only cycle breaker

No SDK, no L and no KNNaviView: successful prepare → super.onResume → successful bridge end → exact completion can activate H. SDK/map branch is genuinely nonapplicable, not a fake L/t. Then a later independently eligible D281 ordinary ensure may satisfy H CURRENT and admit an SDK request. Current raw onCreate init is not an H activation proof and must eventually be reordered/migrated under its separately reviewed caller. No request wiring now.

### Required smaller physical forwarding contract

| Boundary | Frozen obligation | Current evidence / remaining mechanism |
| --- | --- | --- |
| SDK applicability | Same canonical holder, exact current L, original event/Activity custody at actual seam; no Boolean authority or latest-A background/active call. | Current four calls use only sdkInitialized. D281 leaves forwarding/catch-up order open. |
| SDK initialized/no view | Valid exact SDK transport can supply successful active forwarding without requiring a V attachment. | A missing view is nonapplicable only after a genuine absence/ownership decision, not from failed record lookup. |
| retained published map on resume | Authenticate exact bundle/A/O/F/H reference, holder/L, V/t, record/raw and captured canvas, no pending/debt/foreign substitution; scope specifically physical lifecycle forwarding while H inactive. Recheck around getters and effect. | M321–334 cannot serve this scope because its final H CURRENT prerequisite is deliberately false. A weakened navigation predicate or raw naviView fallback is forbidden. No separate physical predicate exists. |
| map pause | Retained exact physical child may need pause after H loss; forwarding grants no navigation authority. Raw residue/pending/invalid t requires its own exact cleanup target custody. | Current raw pause does not authenticate record/V or original cleanup ownership. Do not issue a new navigation t to justify pause. |
| stale R1 continuation | After reentrant later loss/R2, no next positive SDK/map effect on R1; entered effect may finish, final F completion remains exact. | F has final exact completion but no non-consuming pending-resume check. R is invalidated and must not mint a lifecycle r. H inactive alone cannot distinguish R1. Minimal private suppression mechanism not selected here. |
| transport outcomes | Distinguish applicable success, genuinely nonapplicable, refused, entered-failed and lost freshness. Unknown map applicability blocks completion; map throw never success. | A generic Boolean/no-op port would conceal the gap. Native bridge entry depth must also remain balanced. |
| late success | Exact accepted original SDK result/r delivery + fresh H CURRENT/L, applicable active catch-up, exact attach then independent postcommit map resume boundary; no old resume token. | D293 ends at publication and owns its r/g terminal. It performs no map/UI effect; asynchronous accepted-result delivery is itself downstream under D281. |

This freezes the necessary dependency without claiming a newly designed generic consumer architecture. Whether the minimal mechanism is an invocation-local suppression latch in an original-A wrapper, an exact retained physical target capability, or a justified API obligation is for the single prerequisite. Any latch may only suppress effects, never replace F activation authority or become a phase/ready mirror; it must be cut by every lifecycle loss/new resume, preserve successors and never manufacture a presentation r.

Late SDK success while H CURRENT belongs to its exact accepted original success-delivery owner. That owner must recheck H/lane/no-O/r/current L before effects and after external seams; process settlement remains independent of Activity death. Applicable SDK active catch-up must finish under that owner before dependent map presentation is claimed ready; its exact vendor-required foreground/active cadence is not established by current source and is not invented. D293 attachment publication is separate from map health; postcommit map forwarding must freshly authenticate the published record and complete D293 terminal ownership first. Failure preserves process L and does not automatically remove a healthy attachment or erase debt.

Late init does not reuse the already consumed resume token, fabricate another onResume/ACTIVITY_RESUME clear, or call H.markActive again. H eligibility is already current; only its separate physical readiness/catch-up obligation is pending. Missing/stale original delivery denies Activity effects, never retargets B. No immediate async notifier feature or polling path is promised.

## 8. Pending install, published attachment, G and D290 debt

Pending D293 frame during pause/stop/start/resume: R invalidated, H inactive, V pending p retained until rightful stack cleanup. Its actual pending freshness(M290–303) fails R/H. Already-entered construct/config/remove/add may return; next effect/finish is denied. D293 finally(M791–802) calls exact paired cleanup, retires only its accepted r and releases only acquired g. Lifecycle never picks the current/latest frame or calls abort.

During destroy, V invalidation removes p before writer returns, but Activity pending frame can still exist. Exact cleanup M337–351 sees matchesPending false and therefore does not abort an absent/foreign successor p; finally clears Activity frame only if pendingCustodyAttachment===captured frame, conditionally clears assigned raw only under its own checks, and preserves successors. No physical rollback is asserted. No broad frame/raw null by lifecycle.

Published t/record/raw during temporary loss remain paired. Navigation use fails on H even though V identity remains. After a complete clean resume and fresh L/record/canvas/V checks, that identity can again satisfy attachment eligibility; old guidance launch claim cannot. Map failure can leave the same physical identity but denies resume activation; map health is distinct.

Destroy leaves record/raw/physical child as possible historical/residual objects after V token removal. Their cleanup belongs to exact attachment/writer or selected D290 root/pair/endpoint ownership, not to broad lifecycle assignment/removal. A cleared V is not a confirmed six-slot detach, SDK terminal, physical remove or successful old-retirement receipt.

G is immediate physical-writer exclusion, not a lifecycle lock. Every lifecycle event acquires0/waits0/releases0/resets0. If D293/D296 holds g, publish logical loss synchronously without G. The entered effect may finish; fresh writer checks deny the next; nested writer remains busy; exact original stack releases g in finally. No lifecycle cross-owner release or process-global G replacement.

D290 oldCustodyRetirementBarrier survives every lifecycle event, including destroy and successful H clear. H/SDK/endpoint cleanup debt remain separate. Only selected exact ticket, denied-state witness, actual field/slot checks and completeDormantOldCustodyRetirement can prove that selected barrier cleared. Lifecycle does not call complete, erase the barrier, restore old raw, issue fake clean success or authorize a blocked placeholder.

## 9. Mandatory event-order matrix

Legend: I=inactive, A=active, D=invalidated, P=sticky non-permanent cleanup uncertainty. R−=invalidate original interval, never begin. Vkeep=retain p/t/record/raw, no V call. V−=fresh owner invalidation after F destroy, fields retained. S=required super; E=matching bridge end. SDK*/MAP*=only exact applicable forwarding, smaller prerequisite OPEN; unresolved branch means refuse activation, never no-op success. C?=future conditional ordinary request admission after fresh H CURRENT plus all D281 gates, not real-call authorization. N?=fresh combined attachment use only, not guidance start. G0=all lifecycle G actions0. Debt retained in every row.

| Event | H before | R action | V action | F operation | Exact O event | Framework/SDK/map | Resume token action | H after | G | Request admission? | Navigation use? | Residual blocker |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| post-onCreate | none | none | empty | attachOriginal in future bundle | none | successful super then shell | none | I | G0 | NO | NO | construction live0; bootstrap only |
| first onStart | I | R− | Vkeep | clearForStart | FOREGROUND_ENTER | S → SDK* foreground → E | revoke old | I | G0 | NO | NO | forwarding contract |
| first resume no SDK | I | R− | Vkeep/empty | prepare→complete | ACTIVITY_RESUME | S → E; SDK/map genuinely absent | issue→consume exact | A if all success | G0 | C? | NO | L/V absent; no fake readiness |
| first resume SDK/no view | I | R− | Vkeep/empty | prepare→conditional complete | ACTIVITY_RESUME | S → SDK* active → E | issue; consume only proved sequence | A only proven; else I | G0 | C? only A | NO | SDK applicability/catch-up gate |
| resume SDK+view | I or A | R− | Vkeep | prepare→conditional complete | ACTIVITY_RESUME | S → SDK* active → MAP* resume → E | issue; abandon on unproved/failure | A only full success; else I | G0 | C? only A | N? only A+fresh record/L/V | inactive-H physical targeting OPEN |
| onPause | A/I | R− | Vkeep | clearForPause | ACTIVITY_PAUSE | MAP* pause → SDK* resign → protected S → E | revoke | I; P on clear failure | G0 | NO | NO | exact physical teardown forwarding |
| onStop | A/I | R− | Vkeep | clearForStop | BACKGROUND_ENTER | location → SDK* background → log → protected S → E | revoke | I; retain P | G0 | NO | NO | not pause-clear duplicate |
| onDestroy | A/I | R− | V− after F | destroy | ACTIVITY_DESTROY once | voice/audio cleanup → protected S → E | revoke | D | G0 | NO | NO | record/raw/endpoint/debt may remain |
| pause-clear failure | A | R− | Vkeep | clearForPause Refused | attempted ACTIVITY_PAUSE, maybe partial | exact cleanup if owned; protected S/E | revoke | I+P | G0 | NO | NO | CLEANUP_UNKNOWN sticky |
| resume after clean pause | I | R− | Vkeep | prepare→conditional complete | ACTIVITY_RESUME | S → SDK*/MAP* → E | fresh exact token | A only full success | G0 | C? | N? fresh attachment; old claim NO | physical contract if applicable |
| resume after poisoned pause | I+P | R− | Vkeep | prepare may succeed; complete refuses | ACTIVITY_RESUME | protected S/E; no readiness claim | consume/refuse or abandon | I+P | G0 | NO | NO | no successful-clear cure |
| destroy after poison | I+P | R− | V− | destroy | ACTIVITY_DESTROY | cleanup → protected S/E | revoke | D; final receipt or unknown | G0 | NO | NO | earlier poison not rehabilitated |
| R1 interrupted by pause | I prepared | R− from pause | Vkeep | pause; R1 complete Stale | ACTIVITY_PAUSE | pause forwarding; old next positive effect blocked | R1 revoked; abandon false | I/P | G0 | NO | NO | R1 intermediate suppression OPEN |
| R1 interrupted by stop | I prepared | R− from stop | Vkeep | stop; R1 complete Stale | BACKGROUND_ENTER | stop forwarding; old next positive effect blocked | R1 revoked | I/P | G0 | NO | NO | same suppression boundary |
| R1 interrupted by destroy | I prepared | R− from destroy | V− | destroy; R1 complete Stale | ACTIVITY_DESTROY | cleanup; R1 cannot target B | R1 revoked | D | G0 | NO | NO | residual old physical/debt |
| R1 superseded by R2 | I | R− by R2 | Vkeep | R2 prepare; R1 Stale | ACTIVITY_RESUME for R2 | only R2 own successful sequence | replace; old abandon false | R2 outcome retained | G0 | C? only R2 A | N? only fresh R2 A | stale external suppression |
| duplicate completion | A after first | none additional | Vkeep | second complete Stale | none | none | already consumed; abandon false | unchanged A | G0 | C? fresh gates only | N? fresh gates only | no duplicate activation receipt |
| Activity B creation/resume | A custody D; B absent | B's distinct R− | B's distinct Vkeep | B attach/prepare/complete | only O_B event | B own S/SDK*/MAP*/E | distinct F_B token | B A only own success | G0 | B C? | B N? | shared process not authority transfer |
| late SDK success H CURRENT | A | exact accepted r check; no lifecycle begin | attach owns new p/t, not lifecycle | no F activation | SDK_REINITIALIZED separately | exact delivery → applicable SDK catch-up → attach publication/terminal → postcommit MAP* | old token never reused | A unless later loss | lifecycle G0; writer owns g | C? separate | N? plus fresh physical gate | accepted delivery/catch-up OPEN |

## 10. Mandatory exception/failure matrix

Every row preserves D290 barrier, foreign successors, process C/L and any independently owned g. Retry is NO throughout. Required next external means a protected attempt, not a success guarantee. On invalid caller, do not mutate F/H/R/V merely to make the table appear cleared.

| Failure/result | H | R | V | Resume token | G | Required next external | Launch/request eligibility | Retry | Preserved debt |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| bridge.begin throws, valid owner | failure F loss → I+P or D/unknown; no activation | R− failure-loss branch | keep temporary; destroy V− | F revokes/preparation unusable | untouched | protected S; balance exact entered bridge; no positive resume SDK/map | NO; no clear receipt | NO | all |
| F clear Refused | inactive/poison/invalidated as actual reason; identity misuse may be unchanged | prior R− | keep or destroy V− if owner gate valid | no usable prepare token | untouched | required S/E; separately owned cleanup only | NO from this event | NO | all |
| O clear throws | I+P; destroy D unknown | already R− | temporary keep / destroy V− | revoked or prepare refused | untouched | required S/E; no resume positive effects | NO | NO | all; no completed clear |
| R invalidation false | F still proceeds normally | empty | selected event policy | normal F semantics | untouched | normal protected sequence | conditional only after valid completion | NO | all; false is not cleanup failure |
| V INVALIDATED / ALREADY_EMPTY | D from preceding F.destroy | R− | p/t absent in both outcomes; fields not receipt | revoked | untouched | destroy cleanup/S/E | NO | NO | all |
| super throws | after prepare I; other loss I/D; invalid gate unchanged | R− if accepted | selected event policy | exact abandon if prepared | untouched | outstanding matching E; teardown finalizers still attempted | NO resume activation | NO | all |
| SDK lifecycle throws | I on resume; loss I/D otherwise | R− | retained / destroy policy | exact abandon | untouched | skip next positive map resume; protected S if not yet attempted, E | NO resume activation | NO | all; L not rolled back |
| map resume throws | I | R− | retained token/record/raw | exact abandon | untouched | matching E | NO; ignored runCatching forbidden | NO | all; map health separate |
| map pause throws | I/P | R− | retained identity/physical residue | already revoked | untouched | exact SDK cleanup if independently applicable; protected S/E | NO while inactive | NO | all; no pause success receipt |
| bridge.end throws | I on prepared resume, loss state otherwise | R− | selected policy | exact abandon; no complete | untouched | super already attempted or protected by wrapper | NO resume activation | NO | all |
| completeResume Stale | later event/R2's actual H retained | no new invalidation | no new V action | no consumption of newer token | untouched | none positive from old invocation | old invocation NO | NO | all successors |
| completeResume Refused | actual I+P/D/unavailable; never bare activate | unchanged after R− | retained/event policy | exact token consumed | untouched | none in activation transaction | NO | NO | all |
| abandonResume false | actual later H retained | unchanged | unchanged | newer/consumed/foreign unchanged | untouched | no activation from failure | old invocation NO | NO | all successors |
| destroy clear fails/missing owner | D, weak H slots cleared, CLEANUP_UNKNOWN, release false | R− | V− outside callback | revoked | untouched | voice cleanup, protected S/E | NO permanently | NO | all; owner absence not proof |
| original lane/O-lock/slot refusal | no F/H transition; truthful prior state | no owner invalidation | no owner invalidation | no completion; exact abandon only under valid discipline | untouched | platform forwarding responsibility remains, no ASRA effect fallback | refused invocation grants nothing | NO | all |

Successful clear is not equivalent to H CURRENT. A later R2 Activated may leave H A while old R1 returns Stale; do not wrongly force H inactive or erase R2 in that exception path.

## 11. Existing test-body mapping and limits

| Existing body evidence | Actual assertion/operation read | What it does not establish |
| --- | --- | --- |
| LegacyActivityHostCustodyTest89–101 firstResumeClearsBeforeActivationAndDuplicateCompletionIsStale | prepare verifies inactive, clear count1, exact completion Activated, duplicate Stale/count unchanged | actual super/SDK/map/bridge sequence |
| FT103–172 pauseRetiresOldClaim / cleanPauseResume / failedPausePoisons / partialClearThenThrow | claim retired before callback; fresh claim after clean resume; later successful clear cannot repair failed pause | physical map pause/resume forwarding |
| FT174–202 destroyInvalidatesWithoutRelease / successfulDestroyAfterPausePoison | invalidated, final receipt truth, release false, repeated clear count unchanged; later completion refused | field/child/SDK debt cleanup |
| FT204–266 foreignToken / startAndStopEachClear / abandonSimulates / pauseStopAndDestroyRevoke / secondResumeMakesFirstStale | foreign no-op; distinct clears; exact abandon; looped pause/stop/destroy old completion Stale; R1 abandon preserves R2 | next SDK/map-effect suppression between seams |
| FT268–304 weak owner/host and cAndLStateRemainUntouched | deterministic weak-slot loss no forged receipt; activation refused; C/L unchanged and C UNKNOWN_BASELINE | GC timing, vendor settlement or live integration |
| LegacyHostGenerationTest393–529 failedInactiveClear, laterSuccessfulPause, repeatedActivation, successfulDestroy, missingOwner | sticky poison, claim retirement, truthful final invalidate and owner absence | full wrapper exception forwarding; fake calls may invoke core directly |
| LegacySdkInitPresentationCustodyTest86–143 lifecycleInvalidation / processSuccessSurvives | old r never revives on same H; actual unchanged process settlement still publishes L after local loss | Android delivery permission or cancellation |
| LegacyViewMutationExclusionTest57–116 reentrantFakeAdd, presentation/View loss, hostLoss | held exact g remains occupied through logical loss, nested acquire refuses, owner finally releases | native G/map lifecycle semantics |
| LegacyViewAttachmentIdentityTest513–570 pauseResumeRebind / destroy / mapResumeFailure | fake owner explicitly invalidates V and implements fake rebind; synthetic map throw leaves attachment identity unchanged | requirement that actual pause invalidate V, actual same-raw rebind implementation, native map health |
| DormantPhysicalViewInstallAdapterTest410–466 success/busy/pending/debt;537–585 denial/hidden pending | actual private helper publication; G busy; exact pending/barrier refusal; hidden token loss preserves selected fields/debt | lifecycle forwarding transport or full vendor behavior |
| DormantViewAttachmentPendingFrameTest408–460 exact cleanup/successor frame | actual cleanup preserves foreign successor record/raw/token/frame and reviewed weak field graph | broad lifecycle cleanup or child removal |
| DormantOriginalAOwnerBundlePlaceholderMediatorTest536–615 and724–758 | actual busy/pending/barrier and per-seam H/R/V/slot/canvas loss checks; held g survives hook, no next effect, own terminal release | lifecycle adapter; H loss hook uses isolated fake clear, not Android onPause |
| LegacyGuidanceProcessContextTest actual bodies | canonical X references stable; isolated realms distinct; foreign H/L refused; production C unknown | executing a product SDK request; no tests rerun |

Tests' fake pause invalidation/rebind policy is a fixture choice, not an authoritative mandate for current M integration. D298 selects retention using actual current M predicates and absence of a real rebind path. No existing test/assertion is weakened or changed. Counts/names are source evidence, not new execution results. Existing D296/D297 CI closure is inherited unchanged; no CI fetch/rerun is needed for a docs-only placement task.

## 12. Activity recreation, canonical C/L and global state

A destroy → B create gives distinct O/F/H/R/V/G. Same process X/hostOwner/holder does not transfer Activity authority. A's old F token cannot activate H_B, invalidate R_B/V_B, acquire/release G_B or mutate B canvas. Capture only original weak references and exact once-published bundle; no latest-A resolver. Physical SDK forwarding also must not let destroyed A issue a process-global background call on behalf of resumed B; that original-event ownership belongs to the smaller transport prerequisite, not a new Activity registry here.

Lifecycle does not reset C, turn CONSUMED into FREE, create another process owner/holder, clear/replace/reissue L, cancel accepted process settlement or authorize active reinit. PREPARED root disarm/cleanup remains exact request/debt ownership; H/V loss is not C cleanup. Current production C UNKNOWN_BASELINE and absorbing SDK uncertainty are preserved.

Preserved: Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE; D296 CLOSED bounded after D297; D293 CLOSED bounded after D294; D290 CLOSED after D291; D287 CLOSED after D288; prior bounded closures; INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

## 13. Q1–Q40 exact dispositions

| Question | Frozen disposition |
| --- | --- |
| Q1 five direct O calls | M2386/2400/2416/2432/2447, five reasons §3; later move into exact corresponding F callback, no duplicate. |
| Q2 onStart loss order | gate→bridge.begin→R−→V preserve→F.clearForStart/H inactive/O FOREGROUND_ENTER→super→applicable SDK foreground→end→log. |
| Q3 onPause loss order | gate→begin→R−→V preserve→F.clearForPause/H inactive/O ACTIVITY_PAUSE→applicable map pause/SDK resign→protected super→end. |
| Q4 onStop loss order | gate→begin→R−→V preserve→F.clearForStop/H inactive/O BACKGROUND_ENTER→location/SDK/log→protected super→end. |
| Q5 onDestroy loss order | gate→begin→R−→F.destroy(revoke/permanent H/O ACTIVITY_DESTROY)→V−→cleanup→protected super→end. |
| Q6 every event invalidates R? | YES: start, resume preparation, pause, stop, destroy accepted owner events. Post-create/completion/late delivery do not blindly invalidate. No new r. |
| Q7 events invalidate/retire V? | Destroy owner-invalidate only in this lifecycle policy; none of four temporary events retires/invalidates V. Separate attachment/lineage owners unchanged. |
| Q8 pause preserves published t? | YES; paired record/raw retained, combined H use denied. |
| Q9 stop preserves published t? | YES, same rule; still performs distinct H/O clear. |
| Q10 start preserves V? | YES; H remains inactive, no bootstrap revival. |
| Q11 resume preparation alters V? | NO; no begin/retire/invalidate/rebind. |
| Q12 destroy invalidates V? | YES after permanent F/H loss, outside callback, before ordinary cleanup. |
| Q13 who clears record/raw after V loss? | Rightful exact attachment/writer or D290 selected cleanup owner; lifecycle no broad reset/physical removal. Residue may remain. |
| Q14 lifecycle clears pending frame? | NO. Exact original writer terminal only; destroy V− may remove core p before frame unwinds. |
| Q15 lifecycle erases D290 barrier? | NO, no lifecycle receipt substitutes for selected exact completion. |
| Q16 lifecycle acquires G? | NO; no wait/reset either. |
| Q17 lifecycle releases G? | NO; own physical-writer finally alone. |
| Q18 exact inactive calls? | F.clearForStart/Pause/Stop and F.prepareResume delegate H.markInactive; destroy is permanent F.destroy→H.invalidate. |
| Q19 exact active call? | F.completeResume(exact token)→same-context H.markActive, no bare caller activation. |
| Q20 when token created? | prepareResume allocates/publishes before H clear; usable returned token only after Applied and exact pending match. |
| Q21 what revokes token? | F start/pause/stop/destroy, newer prepare, exact abandon or complete; foreign/stale abandon does not revoke newer. |
| Q22 complete conditions? | Same original slot/A/O/F, actual lane/no inherited O, exact pending token, entire applicable super/SDK/map/bridge success, no freshness loss, H not invalid/poisoned. |
| Q23 map resume failure may activate? | NO; retained V identity is not map success. |
| Q24 SDK throw may activate? | NO; no L rollback merely for physical lifecycle failure. |
| Q25 bridge.end failure may activate? | NO; exact abandon. |
| Q26 super failure may activate? | NO; attempt is not success. |
| Q27 prepare refuses? | No usable token/completion; required super and matching bridge handling remain; no retry/fallback. |
| Q28 super after ASRA refusal? | YES protected exactly-once attempt; refuse eligibility separately from platform forwarding. |
| Q29 no-SDK Activity-only resume activates? | YES after successful prepare/super/end/exact completion; no fake L/V. |
| Q30 raw onCreate init activates H? | NO; raw current behavior is not future authority. |
| Q31 late-init owner? | Exact accepted original SDK delivery with fresh r/H/L/lane, then separate postcommit physical transport; precise catch-up applicability/cadence is the smaller prerequisite. |
| Q32 late init reuses resume token? | NO, consumed token remains stale. |
| Q33 late init markActive again? | NO; no fabricated resume event. |
| Q34 R relative to F? | After bridge begin, before F/H/O clear, outside callback; failure-loss branch still denies R. |
| Q35 V relative to F? | Temporary no V operation; destroy V− after F permanent invalidation/refusal outcome and outside callback. |
| Q36 R/V in H→O callback? | NO; G/framework/SDK/map/UI/log/post/wait also NO. |
| Q37 old A affects B? | NO; exact distinct owner domains, no retarget; vendor global lifecycle transport still needs original-event contract. |
| Q38 lifecycle resets C/L? | NO; preserve C settlement and canonical holder, no active reinit. |
| Q39 closed core changes required? | F/H/R/V/G NO for established logical contract. No incompatible-core defect found. Full physical-forwarding sufficiency is not claimed; design prerequisite first. |
| Q40 dormant full mediator ready? | NO — Verdict B. Logical part is ready, applicable SDK/map transport/freshness is not yet frozen into a safe implementation surface. |

## 14. Exactly one NEXT EXACT TASK — NOT STARTED

**D299 — GPT-6.1 Sol / High — ORIGINAL-A PRE-ACTIVATION SDK/MAP PHYSICAL LIFECYCLE-FORWARDING CUSTODY AND LATE-INIT CATCH-UP BOUNDARY DESIGN / EVIDENCE AUDIT ONLY.**

One smaller prerequisite: close the effect-target/applicability/reentry boundary identified in §7 before a full dormant lifecycle mediator. Preserve D298 logical R/F/V placement. Determine how an exact prepared resume can suppress its next SDK/map effect after pause/stop/destroy/start/R2 without consuming F completion, minting r, relaxing navigation CURRENT, adding a ready mirror or replacing closed cores. Define retained published physical map resume/pause target evidence while H inactive; distinguish genuine absent from unauthorized residue/pending/debt; define exact original L-bound SDK lifecycle forwarding and accepted late-success catch-up→attachment terminal→postcommit map dependency, including actual bridge-entry balancing outcomes.

Acceptance is a minimal explicit transport/negative-suppression contract with source-derived pre/post checks and failure/reentry schedules, exact API-change decisions, and one bounded next implementation only if justified. If it establishes a core obligation, design/justify it rather than silently changing F. No entire consumer architecture, process notifier, latest-A registry, SDK request/delivery implementation, same-raw rebind, core/source/test change, live wiring, test/build/CI/vendor/device/provider execution or production activation. This successor is NOT STARTED.

Remaining live gates stay OPEN: SDK accepted request/r/L delivery, physical catch-up/postcommit map/UI, atomic attach+all-placeholder routing, same-raw/attachment-only handling where separately needed, actual device evidence and product activation review. B is not a reopening of D296/D293/D290/D287 or final V1 approval.

## 15. Documentation-only closeout

Exactly this new audit plus additive newest prefixes in docs/ASRA_CURRENT_HANDOFF.md, docs/ASRA_TEST_STATUS.md and docs/PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md. Historical bodies byte-preserved. Source/test/config/policy/workflow changes0; new unit-test/build/CI run or rerun0; vendor/device/provider/AWS/secret operations0. No implementation or successor started.

Commit uses [skip ci]. Final remote main, sole parent, actual tree, parent→final docs4 compare/stats and all four exact UTF-8 readbacks are verified after publication and reported externally; no circular self-commit SHA is embedded here. STOP.
