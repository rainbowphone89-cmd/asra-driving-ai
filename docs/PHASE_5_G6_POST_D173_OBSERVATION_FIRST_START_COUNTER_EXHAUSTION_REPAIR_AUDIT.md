# D-174 — Post-D173 observation first-start counter-exhaustion repair audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## Verdict and scope

**Verdict A. D172 false-success repaired YES. Concrete residual D173 source defect NO within the accepted first-start association contract. The five final conditions are sufficient YES.** No new minimum prerequisite was found ahead of the dormant association-only helper already designed in D172. This accepts a bounded Boolean repair, not product enforcement or real-call authorization.

First remote main matched `b7e124c997c8febf328e33d55a8c50e39b3d950e`. Independent parent records establish:
`4c99f35be71824d9f9dd788621a4e5693dbb5a93 → b103882f1524b79dd414c2a2ac018a5ac0f83c42 → b7e124c997c8febf328e33d55a8c50e39b3d950e`.
Untruncated recursive trees and commit diffs agree. No AGENTS.md occurs in the tree. Mandatory reads followed the specified order; additional current source/test inventory and existing CI were read only.

Notation at guarded main: O = main action/ActiveGuidanceSnapshot.kt; OT = test action/ActiveGuidanceSnapshotTest.kt; H/HT = corresponding LegacyHostGeneration files; C = LegacyGuidanceOwnership.kt; E = LegacyGuidanceDelegateEpoch.kt; M = MainActivity.kt. Kotlin roots are app/android/app/src/main/kotlin/com/rainbowphone89/asra/ and the equivalent test root. Line anchors refer to this immutable head.

## 1. Exact change and ancestry evidence

Implementation `b103882f1524b79dd414c2a2ac018a5ac0f83c42` changes exactly:

| File | Diff |
|---|---|
| O | +4/-1: two comment lines and final success predicate replace unconditional true |
| OT | +78/-0: one fixture and three boundary tests |
| HT | +78/-0: actual H/O composition fixture and two tests |

H, C, E, MainActivity, KNApplication, adapters, coordinator, B sources, workflows, version and model sources have identical Git blob IDs across the implementation boundary. All implementation Kotlin blobs also match the closeout head. There is no counter-seeding API change or state-machine split.

Closeout b7e124c changes only D173 provenance plus fourteen added prefix lines in each of ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT; no deletions or historical evidence rewrite. This audit leaves D172/D173 and all older evidence untouched.

## 2. D172 failing schedule is closed

Valid exact pending launch/trip; observationGeneration=MAX-2 before begin. O1574–1584 beginLiveEvent advances observation to MAX-1. O1746 entry live-event invalidation and O1772 guidance increment succeed with their independently safe counters. Matching body sets BOUND, start=true, bound record, pending=null. O1782 final invalidate calls O2319 advanceCounter(MAX-1); O2240–2246 calls failLiveCounters without wrap. O2248–2267 clears association/live evidence.

Previously the next statement returned true. Now O1785–1786 reads the final state: exhausted=true, continuity=LOST, start=false, bound=null. Four conjuncts fail; pending=null alone does not imply success. The exact schedule cannot return true. It does not require a concurrent thread, SDK callback, receipt race or actual astronomical process lifetime.

The repair concerns internal invalidation before return. It does not undo D167's accepted history of an association that completed successfully before a later external loss.

## 3. Final success invariant

| Conjunct | Meaning and normal-path proof | Failure protection |
|---|---|---|
| !liveCounterExhausted | No absorbing terminal live-authority latch; normal increments leave it false | Directly blocks any counter-exhausted call, even if some other API later repopulates ordinary fields |
| continuity == BOUND | The matching pending launch reached bound state | failLiveCounters sets LOST |
| guidanceStartObserved | Start evidence survived the call | failLiveCounters clears it |
| boundGuidance != null | Original pending record was copied into a bound record | failLiveCounters clears it |
| pendingLaunch == null | Association consumed the pending slot rather than leaving competing pending state | Normal matching body clears it; this condition alone is not a failure detector |

These jointly specify association success. Some checks overlap on the currently reachable failure path; this is explicit state validation, not a claim that every conjunct is independently indispensable. Each normal matching assignment satisfies the corresponding check; final successful invalidate only advances observation metadata. Thus no new normal-path false negative is introduced.

O1739–1787 is synchronized. After the deterministic matching assignments, final invalidate and this predicate contain no external callback, getter, wait or supplied code. Facts are stable until this return under the same O monitor. This is a return-time association fact, not a future lease, presentation token, or immunity from later loss.

### Missing invariants

**Five conditions sufficient: YES.** routeBindingOpen is set true at O1780. The only following operation capable of clearing it is the terminal invalidation, which also trips four tested conjuncts. Adding it would be redundant on this control flow. continuityReason is set null; exhaustion sets a reason and is already detected. guidanceEpoch must have successfully advanced at O1772 or the method returns false immediately. observationGeneration must advance at final invalidate or set the exhausted latch; MAX-1 itself remains the last valid value, not automatic failure. Neither counter needs a second comparison in the return.

latestLocation, boundRouteReference and lastEnvelope are explicitly cleared for a fresh association. Their absence is expected, not evidence against first-start success. The Boolean does not certify a route/location envelope or live planning input. There is no concrete schedule with the five conditions true and a missing necessary first-start invariant under this deterministic, detached-input contract.

## 4. Every counter path and H consequence

| Path | Return and O state | Exact eligible H.bind consequence |
|---|---|---|
| A: entry invalidateLiveAuthority exhausts liveEventSequence | failLiveCounters clears pending/bound, sets LOST/start=false/exhausted. Retired-trip branch returns false; otherwise matching fails and loseContinuity preserves cleared authority and exhaustion reason | Applied(false), exact claim retired |
| B: guidanceEpoch advance exhausts | O1772 returns false immediately after failLiveCounters; LOST/start=false/pending=null/bound=null | Applied(false), exact claim retired |
| C: final observationGeneration advance exhausts | New predicate false after clearing; LOST/start=false/pending=null/bound=null | Applied(false), exact claim retired |
| D: already exhausted on entry, with normal post-failure state | No pending binding, so false; LOST/start=false/pending=null/bound=null remain. Further counter attempts may fail again without wrap | Applied(false), exact claim retired; pending guard may short-circuit O call |

A contradiction path can additionally exhaust liveEventSequence or observationGeneration inside loseContinuity; it already returns false unconditionally. No other association counter increment is hidden in the matching body.

Important limit for D: invalidateLiveAuthority does not itself early-return merely because the exhausted flag is set. beginLiveEvent does. The latch has only initialization=false and failLiveCounters=true assignments; it is never reset by the seed seam. Even if another preexisting O API later repopulates pending/ordinary fields after a different counter exhausted, the new !liveCounterExhausted conjunct still prevents true. This audit does not claim all O diagnostic fields are immutable forever under arbitrary later API calls. The table's cleared-state entries describe the actual exhaustion path and terminal-control stimulus.

H retirement is conditional on entering an eligible exact H mutation. Direct O calls do not manipulate H. An identity/lifecycle Refused result follows its existing H cause, not a fabricated universal retirement rule.

## 5. Five new tests: actual stimulus and assertions

All five invoke actual source logic; no mocked association Boolean replaces O.

| Test / anchor | Executed fake stimulus | Assertions and qualification |
|---|---|---|
| OT1, firstStartAssociationSurvivesLastAvailableObservationIncrement, OT480–499 | Actual beginLaunch/bindPendingTrip; seed only observation MAX-3; actual beginLiveEvent then matching onGuidanceStarted | true; counter MAX-1 after MAX-3→MAX-2→MAX-1; BOUND/start=true; original bound generation; pending absent; START_BOUND. Successful predicate also source-proves exhausted=false; the test does not directly read that private flag |
| OT2, firstStartFinalObservationExhaustionCannotReportSuccess, OT501–525 | Same real O fixture at MAX-2; begin reaches MAX-1; actual matching body reaches failing final invalidate | false; counter remains MAX-1; LOST/OBSERVER_COUNTER_EXHAUSTED; start=false; bound/pending absent; NONE; BLOCKED_NO_ACTIVE_GUIDANCE; envelope null; future live lease COUNTER_EXHAUSTED. Strong clearing evidence, not merely a false assertion |
| OT3, firstStartAlreadyTerminalObserverCounterRejectsAndBalancesEvent, OT527–546 | MAX-1 before begin, so begin itself fail-closes; subsequent onGuidanceStarted | false; LOST/exhaustion reason/start=false/bound absent; future lease denied. Pending-null and exact counter are not separately asserted in this test; source and OT2 supply those related facts |
| HT1, firstStartCounterExhaustionFalseBindRetiresExactLaunchClaim, HT119–121 | Shared actual ProcessOwner, attached active H generation, original O, isolated real LegacyRoot, opaque beginLaunch Claim; bindPendingTrip; observation MAX-2; begin; actual H.bind invokes pending predicate && actual O association | Applied(false); same exact tuple/claim effectAtDelivery=CLAIM_RETIRED; O LOST/start=false; balanced event |
| HT2, firstStartCounterControlTrueBindKeepsExactLaunchClaim, HT123–125 | Identical real composition with MAX-3 | Applied(true); same tuple/claim CURRENT; O BOUND/start=true; balanced event |

HT49–117 retains the exact process/generation/root/host/owner/claim and asserts owner/scalar identity inside the mutation. Its pending guard does not bypass the defect stimulus: preparation succeeds and MAX-2 begin has not exhausted; the actual matching call therefore executes. HT's copied capture supplies routePresent=false and inspects association state, not physical SDK state. Assertions thrown inside mutation become MUTATION_FAILED in H and would fail the expected Applied result rather than masking failure.

### Event balance

OT1/2/3 each call begin once, enter try, and call end once in finally, then assert liveEventProcessingForTest=false. The two HT invocations use the same one-begin/one-finally-end pattern. O1631–1634 end only reduces positive depth. Begin/end source is unchanged. Counter exhaustion returns from begin after opening the depth; finally still balances it. No production event semantics were added by these test calls.

### Evidence limits

The tests prove deterministic fake O transitions and actual H/O composition. They do not execute real Kakao callbacks/getters, actual Activity lifecycle, the D172 helper, E association receipt, C START history, presentation forwarding, SDK drain/idle or production lane serialization. No direct private routeBindingOpen assertion exists; its clearing and success invariant are source proof. Test count is not proof of unexecuted integration.

## 6. H claim semantics preserved

H178–195 mutate checks original process/host/owner, claim generation identity/root and exact currentClaim under its existing monitor. bind passes retireOnReturn=false and retireOnFalse=true. A completed false retires exactly that current claim and returns Applied(false). A completed true preserves it. A throwing mutation retires and returns Refused(MUTATION_FAILED). Earlier identity or lifecycle refusals retain their distinct existing meanings and do not authorize retirement of a different valid claim.

H197–216 effectAtDelivery reports CLAIM_RETIRED for the same active tuple after false, and CURRENT after true. CURRENT is a host/claim fact only. Neither H test obtains SDK, UI/audio, B or presentation permission. H source is byte-for-byte unchanged.

## 7. Failure clearing and ordinary association regression

failLiveCounters is byte-for-byte preserved: exhausted latch true; location copy ticket/live lease null; local B operation retirement; current/consumed B profiles and profile attempt cleared; live attempt/last clock cleared; LOST with reason; start=false; pending/bound/location/route/envelope null; routeBindingOpen=false. Its transitive local retirement is not a provider invocation or readiness/permit issue. No reset, counter wrap, replacement realm or reuse surface was introduced.

Only the matching path's final return changed. O1747 retired-trip false; O1751–1769 pending/trip/goal/vias/options checks and destructive contradiction; O1772 guidance-exhaustion false; and explicit-empty SDK_NULL-vias handling are unchanged. Ordinary matching reaches all five true predicates. Superseded retired trip rejection still precedes destructive mismatch and preserves the new pending launch as before.

Existing OT normal setup and explicit-empty stops tests, supersededCallbacksAndNewLegitimateLaunchPreserveGenerationBinding, lifecycle/contradiction coverage, and full Android unit success support regression acceptance. Not every listed wrong-trip/goal/vias/options or guidance-counter branch is newly isolated by a D173 test; unchanged source guards are the direct proof for those branches. No new dedicated focused run is inferred from full-unit success.

## 8. Locks, receipt and history authority

D173 adds no monitor, lock edge, O→H path, external callback, SDK getter, post or wait. Existing H→O deterministic nesting is unchanged; the predicate is read within the existing O synchronized method. HT begin/end/capture calls do not change the production monitor graph. Existing capture APIs are not being certified as outside-lock SDK reads.

Repaired O path calls C.observe=0, E.recordAssociationSucceeded=0 and E.commitStartHistory=0. Helper class/callers=0; new presentation authorization=0. False now supplies the correct prerequisite for a future helper to withhold receipt/history; D173 itself does not enforce that product protocol.

## 9. Independent inventory and CI

Fresh immutable-head scan: all34 main Kotlin files and27 test-source Kotlin files (26 Test.kt plus fixture).

| Count | Before → current |
|---|---|
| ActiveGuidanceSnapshotTest |21→24 |
| LegacyHostGenerationTest |40→42 |
| New tests |5 |
| Ownership / delegate epoch |46 /36, unchanged |
| C/E focused combined |82, unchanged |
| Android @Test |591→596 |
| Unrelated Fuel |45 = FuelInputEvidence9 + FuelReachability36 |
| Relevant |546→551 |

Old O/H files were independently fetched to count21/40; other test blobs are unchanged. FuelStationEvidenceAdmission24 remains in relevant. Counts are source inventory, not separate execution totals.

Existing [run36212873831](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36212873831), [job108322918597](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36212873831/job/108322918597) independently read in this audit. Run head_sha and checkout fetch/printed HEAD both equal implementation b103882f1524b79dd414c2a2ac018a5ac0f83c42. Logs record # tests479, # pass479, # fail0. testDebugUnitTest BUILD SUCCESSFUL; assembleDebug BUILD SUCCESSFUL. Job step conclusions agree. Upload debug APK fails with “Failed to CreateArtifact: Artifact storage quota has been hit”; run and job conclusion failure. The later post-job Gradle success is not substituted for either test/build step.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No standalone focused/relevant-only run is present in this evidence; the five tests belong to the full Android unit run. D174 reran no tests, build or CI and performed no quota action.

## 10. Fresh product structural state

| Surface | State |
|---|---|
| C / E product callers |0 /0; C references confined to C and dormant E, E references to E |
| LegacyGuidanceFirstStartAssociation class / caller |0 /0 |
| MainActivity / KNApplication epoch/helper wiring |0 /0 |
| H/O/adapter/coordinator/B epoch/helper wiring |0 |
| Direct Activity delegate setters |6, M3227–3232 |
| INIT / NEW_DESTINATION |1 /1, M3261 /3255 |
| Direct startWithTrip / startWithoutTrip |0 /0 |
| Legacy / dormant B factory expressions |3 /1; M725/761/3171, BOnlyRealFactoryBridge121; total4 |
| Canonical production ownership |UNKNOWN_BASELINE |
| Product no-reuse |NOT ENFORCED |
| App-wide once |OPEN / NOT ENFORCED |
| SDK idle / real-call authorization |NOT PROVEN / NO |
| G6-ACTIVE / G6-EXEC |OPEN / OPEN |
| planning_dispatch / Fuel execution |false / OFF |
| versionName / versionCode |0.5.21 /50 |

A source scan cannot establish physical SDK idle. Historical MASTER/PHASE plans and their version are unchanged.

## 11. Successor decision and STOP

D173 closes D172's concrete blocking result defect. D172's selected internal stateless action/LegacyGuidanceFirstStartAssociation object can now be implemented as dormant code with deterministic fakes; no additional concrete prerequisite was found.

Reuse the D172 design, not a replanning: exact privately held E StartClaim → captured O begin → copied SDK read outside E/C/H/O locks → required-read and original identity/freshness rechecks → exact H.bind/O association → immediate E association-success receipt → fixed C.observe(START_OBSERVED) → E history commit → claim-bound outcome → finally original O end. Forwarding always0. No stored host/view/O/SDK graph or closures, caller-supplied resume claim, general mutation hook, or enclosing O.capture monitor.

D167 lane precondition remains essential: app H/O/E loss/end/revoke and V/L transitions use the same delivery lane. The deterministic H.bind-true→receipt segment contains no external seam. Current E205–209 still refuses artificial off-lane loss before receipt; no concurrent completed-history guarantee is invented. Once ASSOCIATED, E218–230 may commit history after loss/end/revoke without activating presentation. C's exact consumed query and fixed observe are bounded history operations. The future implementation must test these distinctions and preserve D170's cleanup latch. Existing raw product does not enforce this lane.

**Exactly one NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT GUIDANCE FIRST-START ASSOCIATION-ONLY ORCHESTRATION HELPER IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

This audit does not start it. Documentation changes are this audit and new authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. No new durable architectural decision is made; ASRA_DECISIONS, MASTER, PHASE and historical evidence stay unchanged. Documentation commit and verified remote main are reported at closeout. STOP.
