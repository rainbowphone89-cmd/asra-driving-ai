# G6 D215 — Dormant original-root launch custody / accepted-final-producer independent audit

## 1. Decision and pinned scope

**Verdict B. Concrete residual implementation blocker YES.** D214 preserves dormancy and several normal-path custody invariants, but does not fully satisfy the D213 contract. R1-R5 below are source-backed defects, not a verdict derived from missing product integration or missing runtime evidence. The schedules are independent source deductions; D215 did not execute them or modify source/tests.

Repository: rainbowphone89-cmd/asra-driving-ai. Requested execution: GPT-6 Astra / Medium.
- D213 design/input: `0caa0223c0dbdc3603fc59ac3ce55955012c0e42`.
- D214 final implementation: `b6701c7dc9d66d0311e49408aebe3c6e48bbfe99`.
- Expected and initially verified remote main/D214 closeout: `86e03ea4e6542683b04b05e986818c964a0ef620`.
- Contract: [D213 design/evidence audit](PHASE_5_G6_D213_DORMANT_ORIGINAL_ROOT_LAUNCH_CUSTODY_ACCEPTED_FINAL_PRODUCER_DESIGN_AUDIT.md).
- Historical implementation/CI claims: [D214 provenance](PHASE_5_G6_D214_DORMANT_ORIGINAL_ROOT_LAUNCH_CUSTODY_ACCEPTED_FINAL_PRODUCER_IMPLEMENTATION_PROVENANCE.md).

Independent GitHub comparison of D213 to the final D214 implementation has exactly two effective files: MainActivity.kt +648/-0 and newly added OriginalRootLaunchCustodyTest.kt +382/-0. Removing only the D214 dormant block and its three imports from the final MainActivity reproduces the complete D213 MainActivity byte-for-byte (180701 characters). Thus existing six setters, 17 callbacks, launch, lifecycle, voice and delegate bodies are unchanged. No closed core changes appear in that delta.

Source notation below: M = app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt; T = app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt, both at the final implementation SHA (also unchanged at audit input main). S = LegacyTerminalSettlementAdapter; P = LegacyGuidancePreparedEvidence; H = LegacyHostGeneration; V = LegacyViewAttachmentIdentity; O = ActiveGuidanceObservationState; Pco = AppWideFactoryAdmission; C = LegacyGuidanceOwnership. Source line references are pinned to that implementation, not a later repair.

## 2. Bounded source conclusions

| Area | Independent conclusion |
| --- | --- |
| Dormancy | SOURCE-PROVEN: private nested non-inner owner, private constructor/construction seam; product caller 0, real product driver 0, endpoint 0, pair/scope 0. Test reflection is fixture access, not product wiring. |
| Root/Pco/S | SOURCE-PROVEN normal lineage: M457 root admission -> M459 exact initial ORDINARY_WORKER -> M461 same-Pco S -> M467 watchRoot -> M546 ordinaryWorker -> S-derived route and guidance-effect children. No fromTuple/fromCurrent/fromAccepted, arbitrary WorkStep authentication API or generic dispatch(foreignStep). R2 qualifies worker-command continuation custody. |
| Two-root tuple substitution | No source-backed path found that adopts coherent X P/key/H/L/V/W/trip into Y's private final context through the supported boundary. Private fixed owner fields/S closures retain Y. The test called foreignFinalCommand does not execute a coherent tuple swap or feed X's command to Y. R2 permits a different worker-body substitution and must not be misreported as a proven X-tuple/Y-final attack. |
| W / V.Token | Trusted record retains weak exact A/O/W plus exact H/Holder/L and the token returned by its own V commit. V.Token does not contain W. Same W/new tau fails old-token freshness. Attachment failure cleanup/post-seam checking is defective (R4); final post-parent checking also fails R1. Physical product attachment mediation remains OPEN ADAPTER. |
| Preparation chronology | Normal path fixes attachment/mode, admits root/initial/S, publishes owner/watch, then P.prepare -> P/key/early capture -> H.beginLaunch -> P.bindClaim -> worker escape. No late mode reselection. P/key/claim are not assembled from independently-current launches. A returned P/claim can lose cleanup ownership under retirement races (R5). |
| Trip | First S-elected successful factory reducer reserves trip once under owner lock (M592-595) and binds that same trip through H to O (M598-599). Duplicate response cannot run reducer twice; replacement/contradictory result cannot rebind. No owner-local lock spans H/O. Foreign payload vendor provenance is outside the trusted transport contract. |
| Route outcome | Once-selected SUCCESS/ERROR/EMPTY/STALE/INVALID/UNCERTAIN derives from actual route response. Error plus nonnull routes is INVALID; error plus null routes is ERROR; null/empty success payload is EMPTY; stale pending context is STALE; classification throw is UNCERTAIN. Subsequent retirement is a separate fact. Final stage cannot rewrite stored ERROR to SUCCESS. |
| Final arrival | SOURCE-PROVEN and bounded EXECUTED: arrived AND enqueueReturned AND !failed AND !consumed; exact gate/command identity. Inline arrival followed by enqueue throw cannot reduce sink. Duplicate arrival is consumed once; wrong lane retires without wait/spin/block/post authority recovery. |
| Accepted final | Sole body effect is raw-free acceptedCount increment; gate, original SUCCESS, P/key/evidence/mode/claim, root and H/O/trip are checked on ordinary path. R1 defeats complete freshness after the last external parent seam; no downstream authority is currently issued. |
| Retirement | Normal path publishes retired, fails gate, detaches capsule/captures exact refs under owner lock; outside it retires P, disarms exact C attempt, fails exact current H/O claim, conditionally clears original A slot, clears raw refs. Idempotent old cleanup cannot deliberately select successor; valid shared tau is preserved. R2/R3/R5 qualify complete retirement correctness. |
| No downstream authority | SOURCE-PROVEN zero production OriginalPair/AcceptedLaunchScope issuance, P.claimAssembly, HostIngress.compose, endpoint publication, delegate install, arm, C.enter, INIT, NEW_DESTINATION, cleanupSucceeded/C FREE, finishRoot/root settlement. Isolated fixture setup is not production authority. |

## 3. R1 — final parent seam can invalidate already-checked H/O and raw context

**CONCRETE DEFECT; final eligibility blocker.** M758-784 checks P/key/early/claim/mode and fresh(cap), then H.effectAtDelivery and H.checkBoundTrip (M776-781), then calls fresh(cap) again (M782). Inside fresh (M483-496), original A slot/attachment/O/W checks precede the external w.parent read at M491. Only Holder/L, V/tau and currentCap are checked after that read. H/O and the raw slot/W relationships are not rechecked after this final external seam.

Exact source-derived schedule:
1. Valid real Pco/S chain has original SUCCESS and an exact H/O pending trip; final enqueue has returned and its arrival is held.
2. Deliver arrival. The first fresh and H/O checks in canAcceptFinal pass.
3. During the second fresh's w.parent getter, the controlled parent seam calls real O.failPendingLaunch for this exact launch, then returns the original canvas. Alternatively it marks H inactive; no owner-private tuple is overwritten.
4. Holder/L, V/tau, currentCap and retired remain unchanged, so fresh and canAcceptFinal return true. M737-743 enters the body; M786-789 increments acceptedCount even though the pending-trip or host-current condition has been lost.

A reentrant A slot/current W change at that last parent seam is likewise not postchecked. This is a permitted seam-loss scenario, not a claim about malicious reflection resistance or an observed real Android callback. D213 requires pre/post bracketing around parent/widget access. Existing tests change H/L/V/W before final arrival, not during the final parent read.

Consequence: false accepted-final diagnostic at the proposed future issuer boundary. There is still no pair/scope/endpoint/vendor action today.

Minimum repair: complete an exact, no-further-widget-read post-seam validation of original A/O/W/slot/record, fixed P/key/claim/mode and current H/O/trip/L/V before body admission; known loss must deny. Preserve unlocked external calls and one-visit gating. Add deterministic last-parent-seam O/H/raw loss tests. Do not solve by adopting newly-current values.

## 4. R2 — retained worker body captures raw custody; worker command accepts interchangeable body

**CONCRETE DEFECT; retention and execute-only command contract.** M541-565 captures cap (M542) and driver (M543) in factorySubmit (M549-555). S ordinaryWorkerCore (S456-491) passes a start body whose attempt closure retains factorySubmit (S470-481). A legitimate delayed worker scheduler may retain that body after start returns.

Strong path: scheduler -> S worker body -> attempt -> factorySubmit -> driver, and factorySubmit -> cap. Calling retire clears the owner's capsule fields but does not remove the separately captured driver reference. That driver can itself retain raw A/O/W/trip. This is a source-level surviving strong edge, not a forced-GC or actual leaked-device-object assertion. D213 §§5/6/11 require durable S closures to retain owner and SDK-free identities/continuation only; promote raw references only on the executing stack. The fake starts workers inline, so its field-name test misses this path.

Additionally M309 accepts command plus body separately, and CustodyWorkerCommand.run(body) (M324-327) validates/consumes its own command then invokes the caller-supplied function. With two staged owners, a driver can invoke X.command.run(Y.body), consuming X's command while entering Y's worker continuation, or supply an arbitrary lambda. Y's S body remains bound to Y; this does not establish coherent X context accepted under Y. It does violate the required exact command-to-continuation execute-only boundary.

Minimum repair: bind the one exact S worker continuation into a private one-shot wrapper; transport receives an execute-only command and cannot choose the body. Remove raw cap/driver captures from durable S closures, resolving them only from the owner inside execution. Add deferred-worker retirement/retention structural evidence and swapped-body/command refusal tests. Do not add a raw registry, public tuple API, arbitrary callback API or GC claim.

## 5. R3 — inherited O monitor can form O -> H reverse edge

**CONCRETE DEFECT; lock contract.** D214 contains no inherited O-monitor refusal. M517, M588/598, M776/778 and M817 can enter H from a calling thread already synchronized on original O. H.begin/mutate/effect synchronize H's monitor; mutation paths then invoke deterministic synchronized O methods (O beginLaunch/bindPendingTrip/isCurrentPendingLaunch/failPendingLaunch at O1676/1710/1720/1744).

Exact source-derived schedule: T1 owns original O monitor and invokes a supported custody callback/final arrival; T2 owns H monitor in a legitimate H -> O mutation and waits for O; T1 calls H and waits for H. The resulting O -> H / H -> O cycle violates D213 even though owner-local lock was released. A single-thread invocation under inherited O monitor is already outside the required lock entry contract.

Minimum repair: reject inherited original-O monitor before entering H, including retirement cleanup. Local fail/retire publication and raw detachment must not immediately reenter H under O. If later exact cleanup is required, use a separately controlled weak/exact cleanup continuation after O is released, without scope/entry/root-settlement authority. Add deterministic refusal/ordering assertions without waiting for a real deadlock.

Bounded positive result: owner-local critical sections contain field/identity/state changes; they do not wrap Pco/S/P/H/O/L/V, driver/scheduler or parent calls. Owner -> gate.fail is not presently a gate -> owner lock cycle because drain releases its gate lock before calling owner. This positive finding does not eliminate the inherited monitor defect.

## 6. R4 — attachment failure can abandon exact pending attempt or committed token

**CONCRETE DEFECT; bounded attachment transaction.** finishDormantCustodyAttachment (M248-278) reads weak W/O with early returns (M251-252), calls external parent at M254/M268 without guaranteed cleanup, and returns on commit refusal at M263 without clearing the pending owner record.

Exact source-derived schedules:
- After begin has installed exact pending V attempt and A pending record, the first parent getter throws at M254. No catch/finally aborts that attempt or clears the pending slot; later begin remains refused.
- First parent/commit succeeds, returning tau, then the second parent getter throws at M268. Live committed tau and stale A pending record remain, without a published usable attachment record. Repeating finish can receive commit refusal and again leave the pending slot.
- Weak W/O loss before finish takes the early return without exact attempt cleanup.

D213 §2 requires exact attempt/token failure cleanup. Token/H typed identity comparison alone is also not a current-H check: finish does not test H active/current state around the external parent seam.

Consequence: stuck/abandoned attachment custody and incomplete known-loss cleanup; no false C FREE or product attach success is inferred.

Minimum repair: acquire explicit local cleanup ownership for the attempt and any returned token, bracket external parent checks with exact raw/H/L/V validation, and use failure-safe conditional slot clearing/abort or retireExact. Never retire a successor token. Add deterministic throw-before-commit and throw-after-commit cases, weak-loss/refusal cases as appropriate. Physical attach integration remains deferred.

## 7. R5 — retirement can win before returned P or H claim is adopted

**CONCRETE DEFECT; result cleanup race.** Core calls correctly occur outside the owner lock, but failed adoption drops cleanup ownership:
- P.prepare returns p at M504-506. Off-lane known-loss retire wins before M507 and captures prepared=null. M508 returns false without retiring/disarming the returned p.
- H.beginLaunch returns a new exact claim at M517-520. Retirement wins before M521 and captures claim=null; M522 returns false without failing the newly returned exact H/O launch.

The owner was already published at M465, so an independently delivered retirement can race construction. In the H case it may win while beginLaunch is in flight, before claim adoption; the core operation can still complete. The later create-side retire call is idempotent and returns at M798, so it cannot recover the omitted result. These are specific call-return/adoption interleavings under D213's allowed off-lane retirement, not a general assertion that missing two-worker execution is itself a defect.

Consequence: P/C attempt or H/O pending launch can remain after known owner retirement. Blocking state is preserved rather than falsely freed, but exact cleanup is incomplete. No closed-core defect or successor takeover is established.

Minimum repair: every newly acquired local result owns its exact cleanup until successful adoption under owner lock. Failed P adoption retires/disarms only that p/attempt; failed claim adoption fails only that returned current claim, respecting R3. Add controlled scheduling tests at those return/adoption boundaries. No successor resolution, root settlement or production core changes.

## 8. Complete 18-test body audit

All 18 bodies were read. EXECUTED below means inherited final exact-head CI execution of those actual assertions, never new D215 execution. Line ranges identify the body and adjacent annotation. Group letters refer to D213 §12. Names are abbreviated; assertions, not names, determine coverage.

| # / T lines | D213 groups | Actual EXECUTED evidence and limit |
| --- | --- | --- |
| 1 / 146-164 actualWorkerRouteFinal | A,C,D,E,G,J | Real owner/S worker-route-final sequence; exact trip; SUCCESS, accepted1/handler1; retired capsule/slot null; no pair/scope/endpoint; C remains PREPARED/disarmed. Not every downstream zero counter. |
| 2 / 166-174 errorChild | D,E | ERROR_ONLY creates final child/handler1 but accepted0; ERROR preserved. |
| 3 / 176-187 emptyAndContradictory | D | EMPTY and INVALID cases deny accepted final and do not create a final child. |
| 4 / 189-197 firstFactory | C | Different replacement-trip duplicate callback returns false; first trip retained/bound, assigned once, eventual accepted1. Same-object duplicate and foreign reply are not separately stimulated. |
| 5 / 199-206 enqueueThrow | F,I | Inline arrival then enqueue throw: accepted0, retired/capsule null, uncertainty positive. |
| 6 / 208-219 factoryAndRouteAmbiguous | F | Factory/route inline callback followed by submit throw: retired, cleared capsule, accepted0, uncertainty. |
| 7 / 221-228 newTokenSameView | B,H | Real new V token on same W while factory pending; old owner's delivered factory cannot accept final. |
| 8 / 230-241 foreignFinalCommand | A,E | Two independent owners; re-executes X final command already consumed by fake dispatch, checks Y remains0, then Y arrival yields1; distinct roots/initials. No command is supplied to Y, no coherent tuple swap. |
| 9 / 243-253 lateArrival | E,I | Arrival after normal return accepts once; duplicate stays1; redundant retirement leaves slot null. Despite test naming, no successor is constructed. |
| 10 / 255-263 wrongLane | I | Separate-thread arrival with bounded join: accepted0 and retired. Not general two-worker/retention proof. |
| 11 / 266-277 stageDispatchThenThrow | F | Route/final command stages before dispatch throws; accepted0, retired, uncertain. Does not deliver later route response/final arrival. |
| 12 / 279-290 workerStartThrowAndContradictoryFactory | C,F | Worker start throw leaves uncertainty/no factory reply; error+trip gives no route, accepted0, cleared capsule. |
| 13 / 293-302 staleRouteAndDuplicate | D,E | O pending failure before callback yields STALE; duplicate callback refused, accepted0. Does not mutate O during final parent check. |
| 14 / 304-316 forgedPreparedKeyAndTrip | B,C | Individually substitutes key/prepared/claim/binding/early/trip from foreign fixture; each denies. Does not coherently replace whole X context into Y. |
| 15 / 318-332 attachmentAndLineageLoss | B,E | W/token/L/H loss before final arrival denies. No reentrant last-parent-seam loss schedule. |
| 16 / 334-350 oldRetirementAndOldToken | H | Old owner already normally retired; real new tau rejects old-token retirement; successor in isolated realm keeps slot after redundant old retire. Not first retirement racing newer H claim. |
| 17 / 352-364 callbackClassificationThrow | D,F,G | Route-list size getter throws; UNCERTAIN, accepted0/capsule null, uncertain Pco debt. |
| 18 / 366-381 forbiddenDurable | G,J | Owner-field exact forbidden names/four types absent; outer M lacks fromTuple/adoptRoot; pre-start pair/scope/endpoint null. Does not inspect synthetic S capture graph/driver or all prohibited calls. |

### D213 A-J classification

Each row separates evidence facets instead of declaring an entire group passed from a test count.

| Group | EXECUTED | SOURCE-PROVEN | OPEN EXECUTED EVIDENCE | CONCRETE DEFECT |
| --- | --- | --- | --- | --- |
| A Same-root | #1, narrow #8 | Actual private root/Pco/S child derivation; no bare tuple/step adoption | True swapped-owner/command and wrong-stage matrix | R2 interchangeable worker body |
| B Preparation | #7,#14,#15 | Fixed original P/key/early/mode/claim; same-W/new-token denial | Whole coherent tuple stimulus; production unknown-C refusal in this suite | R1 freshness, R4 attachment, R5 acquisition cleanup |
| C Trip | #1,#4,#12 | S election and one reservation; same exact H/O trip | Separate identical-trip duplicate and foreign reply/command schedules | R5 claim cleanup; R2 command provenance qualification |
| D Outcome | #1-3,#13,#17 | Immutable original decision; final cannot promote ERROR | Further callback combinations beyond body assertions | No separate outcome-enum defect found |
| E Final | #1,#2,#8,#9,#13-15 | Private own final chain, one gate/visit, body only count | Actual coherent tuple/foreign invocation tests | R1 post-parent acceptance |
| F Failures | #5,#6,#11,#12,#17 | Wrapper retirement on observed submit/dispatch/reducer throws | Remaining queued-action/failure combinations | R4 attachment throw; R5 lost returned result |
| G Retention | Capsule-clearing assertions and #18 narrow structure | Prohibited direct fields absent; pending strong W/trip explicit | Deferred-worker retained graph; no GC proof | R2 raw driver/cap capture |
| H Successor | #7 and narrow #16 | Exact claim/tau/slot comparisons; no successor lookup | First stale retirement against live newer claim/owner | R5 omitted own cleanup, not demonstrated successor erasure |
| I Lane/return | #5,#9,#10 | Two-fact gate, no authority-restoring wait/post | General two-worker/runtime lane behavior | R3 inherited monitor entry |
| J Denial boundary | #1/#18 pair/scope/endpoint checks | No compose/install/arm/entry/vendor/FREE/root-settlement production path | Per-path full zero-counter assertions | No downstream-authority emission found |

## 9. Independent inherited CI verification

D215 fetched run metadata, job steps and job log; no CI rerun or local Gradle/device execution.

Final implementation [run36328629545/job108646146918](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36328629545/job/108646146918), attempt1:
- head_sha and checkout fetch/printed commit are exactly `b6701c7dc9d66d0311e49408aebe3c6e48bbfe99`.
- Model log: tests479 / pass479.
- Full `gradle -p app/android :app:testDebugUnitTest --stacktrace`, no test filter: Kotlin compilation and Android unit task succeeded; BUILD SUCCESSFUL in 1m53s. The final suite includes the 18 audited methods.
- Debug build: BUILD SUCCESSFUL in 28s.
- Artifact upload: Failed to CreateArtifact, artifact storage quota hit.
- Overall workflow and job: FAILURE. Passing compile/unit/build steps are bounded inherited evidence; the workflow is not green.
- The successful log does not print a final total Android test count; D215 does not infer that count from earlier failing runs.

Intermediate qualification: run36327632604 is Kotlin import failure; run36327824180 covers an earlier narrower implementation only; run36328161563 and run36328405698 fail an overbroad retention assertion (routeStep text was mistaken for prohibited routes). None is final implementation PASS evidence. The final assertion correction explains CI green test/build steps but does not prove absence of R2's closure capture.

## 10. Open boundaries and unchanged state

OPEN ADAPTER: physical product attachment and removal/lifecycle mediation; real product callback-lane mediation; voice/UI writer revision/lane mediation; custody product driver/use; OriginalPair/AcceptedLaunchScope issuance; claimAssembly/HostIngress compose/publication; delegate/six-slot install/arm; C.enter/INIT/NEW; clean baseline/C FREE/app-wide once. Off-lane retirement clears local custody, while exact original-lane A-slot cleanup still requires its separately mediated adapter.

OPEN EXECUTED EVIDENCE: real SDK request/callback identity and synchronous timing; actual product callback lane; malicious reflection resistance (not a private trusted-boundary guarantee); bounded two-worker execution; general GC behavior; device/audio/runtime. These open items independently do not imply Verdict B.

Product unchanged: Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; app-wide once/no-reuse NOT ENFORCED; SDK idle and SAME_CONTEXT/atomicity UNPROVEN. No SDK/provider/device call, product wiring or runtime permission is authorized by this audit.

## 11. Documentation closeout and one next task

Only this new D215 audit and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md change. All historical text remains. This decision supersedes D214's bounded contract-satisfaction claims where R1-R5 contradict them; its actual passing test/compile/build observations remain valid. Documentation commit uses [skip ci]. Final documentation SHA and verified remote main are reported after publication; no recursive self-SHA is embedded.

**Exactly one NEXT EXACT TASK: DORMANT ORIGINAL-ROOT LAUNCH CUSTODY / ACCEPTED-FINAL-PRODUCER R1-R5 REPAIR + DETERMINISTIC TESTS ONLY.**

Repair only the existing private dormant MainActivity custody/support block and dedicated OriginalRootLaunchCustodyTest.kt for R1-R5, with deterministic tests of the concrete schedules above. Preserve existing product bodies and Pco/S/P/H/L/V/O/C cores. No new dependency/public tuple API, real driver, pair/scope, claimAssembly/compose integration, lifecycle/voice/product wiring, delegate install/arm, entry/INIT/NEW, C FREE/root settlement, clean baseline, Fuel/B/readiness changes or SDK/provider/device execution.

The D212-deferred pair/scope/claimAssembly/compose-publication prerequisite is not the immediate next task while these residual custody defects remain. Exactly one bounded repair task is selected, not started. STOP.
