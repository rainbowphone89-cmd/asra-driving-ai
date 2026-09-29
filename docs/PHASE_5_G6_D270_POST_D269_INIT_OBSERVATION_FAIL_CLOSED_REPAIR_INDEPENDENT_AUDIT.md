# D270 — Post-D269 INIT observation fail-closed repair independent audit

Date: 2026-09-29. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: D269 source/test/CI evidence audit only. No implementation repair and no new test/build/CI/vendor execution.

## 1. Verdict and authority

**Verdict A — PASS bounded. D268-F1 CLOSED bounded.** D269 implements D252 §7's distinct fail-closed invariant diagnostic for rejected post-vendor return/throw observations. No new concrete defect was found in this repair. This closes the dormant wrapper's defensive contract only; production activation is not authorized.

Starting GitHub remote main matched `3f9bfad4e0bf9757a951c76f61feecee36fab6fc`. Mandatory reads were completed in order: MASTER, PHASE, current handoff, D269, D268, D267, D252. All source/test reads and the reference inventory are pinned to this head. No historical custody or SDK bytecode audit was repeated.

Exact base `a3216e7dfed2dc5538f456aaa7341b5899e0276a` → head `3f9bfad4e0bf9757a951c76f61feecee36fab6fc`: **ahead_by=1, behind_by=0**, one D269 commit. Unexpected diff **NO**. Gradle/Manifest/workflow/backend/contracts changes0.

S = app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/; T = app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/.

| Exact D269 changed path | Addition/deletion |
| --- | --- |
| S/LegacyGuidanceHostIngress.kt (HI) | +1/-1 |
| S/LegacyGuidanceSdkInitEntry.kt (I) | +6/-4 |
| T/LegacyGuidanceSdkInitEntryTest.kt (IT) | +60/-0 |
| docs/ASRA_CURRENT_HANDOFF.md | +10/-0 |
| docs/ASRA_TEST_STATUS.md | +10/-0 |
| docs/PHASE_5_FUEL_DETOUR_CONTRACT.md | +10/-0 |
| docs/PHASE_5_G6_D269_INIT_POST_VENDOR_OBSERVATION_FAIL_CLOSED_REPAIR_PROVENANCE.md | +34/-0 |

## 2. Scope, control flow and diagnostic meaning

Direct full-file base/head comparison confirms HI differs only by the enum member `INVARIANT_OBSERVATION_REJECTED` (HI35). I's successful enter/vendor prefix and complete prepare companion suffix are identical. The only I changes consume the two observe Booleans and select the new result on false (I31–39).

| Vendor outcome | Exact observation | Result if true | Result if false |
| --- | --- | --- | --- |
| Normal return | same binding.attempt / binding.identity, NORMAL_RETURN | RETURNED; normalReturn=true | INVARIANT_OBSERVATION_REJECTED |
| Ordinary Exception | same binding.attempt / binding.identity, AMBIGUOUS_THROW | THREW_AMBIGUOUS; ambiguousThrow=true | INVARIANT_OBSERVATION_REJECTED |

C.observe (Ownership174–190) rejects before any history write if the consumed tuple check fails. In the isolated false tests the corresponding history starts false and stays false. In general rejection does not erase any earlier history: no reset or rollback is implied by this result. Non-Exception fatal errors retain the original propagation behavior, with C already consumed.

HI395 returns the plan result directly; no mapping, cleanup, UI action or fallback follows it. The enum's existing documentation explicitly labels it diagnostic only. It creates no new C phase/state and carries no raw object or permission. Retry, cleanup, rollback, active-navigation proof, vendor cancellation, C FREE and quiescence authority are all **NO**.

C.enter (Ownership145–152) sets CONSUMED/reuseConsumed before vendor. I26–29 remains exact enter, false→ENTER_REFUSED, then immediately the fixed expression `view.initWithGuidance(guidance, trip, priority, avoid)`. Meaningful external seams in the successful gap **0**, changed **NO**. No post-enter mode/priority/config conversion, getter or arbitrary callback was inserted.

Both false branches only return the diagnostic. PREPARED restoration, cleanupSucceeded, disarm, remint, new attempt, vendor retry, detach, revoke, H.fail, O failure settlement and D250 no-entry cleanup are each **0** on these wrapper paths. A repeat invoke fails C.enter; vendor max1 per consumed attempt/realm, total1 in each synthetic schedule.

Pre-entry chronology, typed priority/config admission, recovery, C transitions, FIRST, NEW, product callers, legacy route and lifecycle changes are each **0**. FIRST source chain Proxy→WeakIngress→HI.started→F→E→H/O→C history retains D268's bounded conclusion; it was not redesigned.

## 3. Defensive tests and preservation

Full base/head comparison proves the entire original three-test prefix is byte-for-byte unchanged. Original tests at IT16–81 retain RETURNED+normalReturn+vendor1+repeat refusal; THREW_AMBIGUOUS+ambiguousThrow+vendor1+repeat refusal; and invalid type/name/config preparation denial. Assertions removed or weakened **NO**. Test count3→5.

| New test | Mechanism and directly asserted result |
| --- | --- |
| rejectedNormalReturnObservationReportsInvariantWithoutRetryOrCleanup (IT82–110) | Mocked INIT asserts C CONSUMED, sets f.prepared.attempt.sealedIdentity=null, returns null; result invariant, normalReturn=false, phase CONSUMED, reuseConsumed=true, preparationDisarmed=false, slot clears0, epoch not revoked, second invoke ENTER_REFUSED, mocked INIT total1 |
| rejectedThrowObservationReportsSameInvariantWithoutRetryOrCleanup (IT112–140) | Same post-enter mutation, then ordinary IllegalStateException; result invariant, ambiguousThrow=false, same consumed/no-disarm/no-clear/no-revoke/repeat-refusal/vendor1 assertions |

The tests use ordinary final-method Mockito mocks. No real INIT body/native navigation runs. Fixture preparation/binding refers to the same Attempt; null sealedIdentity therefore deterministically makes the subsequent real C.observe reject (Ownership175–177). C.enter success is asserted inside each mocked body before corruption, not assumed from a result label. The mutation is test-source-only; production corruption hook/API/reflection workaround additions **0**. No ordinary supported production corruption schedule is claimed or required for this defensive contract.

Evidence precision: neither new test explicitly asserts cleanupFailed=false. It is **source-derived**, not a direct test assertion: Attempt.cleanupFailed initializes false, the successful fixture path does not call cleanupFailed, and the post-enter adapter/observe path has no cleanup writer. The tests separately assert physical clears0 and no disarm/revoke. No second source defect or fabricated assertion is inferred from this narrow coverage distinction. They also isolate the typed adapter from HI's full capsule/Proxy/FIRST composition, retaining D268's end-to-end evidence limits.

Test result: both defensive cases pass source-contract review and are included in the successful existing unfiltered Android unit task. The fetched console log does not enumerate individual class/case XML results; no separate focused execution or individual XML report is claimed.

## 4. Repository reference and exhaustiveness inventory

The untruncated head tree has418 entries and no AGENTS.md. Literal reference scan covered155 non-doc source/test/config/readme text files, including all45 Android main Kotlin files and no main Java files. A failed oversized read batch was replaced with bounded batches; final scan failures0.

`InitEntryResult` references occur in only two production files (HI and I) and two test files (HostIngressTest, SdkInitEntryTest). HI declares the enum/interface, returns PRE_ENTRY_DENIED and propagates the plan result. I constructs the results. Tests compare results and the existing fake plan emits diagnostic values. There is no result exhaustive-when, ordinal/serialization mapping, product UI mapping or other production consumer requiring a new branch. Existing CI separately verifies main and test compilation.

`enterInit` production references: its sole declaration, callers **0**. `enterAndInvoke` is invoked from dormant HI395. Legacy MainActivity is absent from D269 diff; legacy route unchanged, Fuel/planning activation **NO**. Production sealedIdentity assignment remains C.seal only; the two new null assignments are in IT only.

D269 NEW C.enter0/vendor0; added guideNewDestinations0; added direct G.startWithTrip0; NEW→INIT fallback0. Existing legacy NEW outside the dormant boundary is not erased or relabeled. NEW remains BLOCKED.

## 5. Independently verified existing CI

[Run36575125448 / job109428655146](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36575125448/job/109428655146). Run head and checkout both `3f9bfad4e0bf9757a951c76f61feecee36fab6fc`, attempt1. Fetched run, jobs, workflow/config and decoded job logs; no rerun.

| Evidence | Actual result |
| --- | --- |
| Test model interpreter contracts | SUCCESS |
| Test Android unit contracts | SUCCESS; :app:testDebugUnitTest |
| compileDebugKotlin | executed 13:28:16 UTC; successful unit build |
| compileDebugUnitTestKotlin | executed 13:29:05 UTC; successful unit build |
| testDebugUnitTest | executed 13:29:25; BUILD SUCCESSFUL in2m1s |
| Build debug APK / assembleDebug | SUCCESS; assembleDebug 13:29:55; BUILD SUCCESSFUL in29s |
| Upload debug APK | FAILURE: Artifact storage quota has been hit |
| Job / overall workflow | FAILURE due upload quota |

Canonical conclusion: **ANDROID UNIT / COMPILE / BUILD PASS bounded; artifact upload FAILURE due quota; overall workflow FAILURE**. No successful artifact publication or real navigation test is claimed. D270 new tests/builds/CI runs/reruns and real vendor/native/device/emulator executions **0**.

## 6. Closure and earliest remaining prerequisite

D252 §7 defensive observation rejection contract **CLOSED bounded**, D268-F1 **CLOSED bounded**. INIT = D252 READY bounded + D267 dormant implementation + D269 repair + D270 independent audit PASS bounded. This is not production activation.

The earliest selected prerequisite is **production clean C baseline / issuance**. Current C initializes production as UNKNOWN_BASELINE (Ownership91,263–266); prepare requires FREE (108), and the only clean constructor route is explicitly the isolated test realm (268–270). No supported production clean issuance is established by the dormant repair. This blocks honest preparation before any product caller can use the reviewed INIT path. All-writer mediation and caller/activation work remain OPEN, but are not bundled into the selected next task or claimed solved.

D266 vendor clarification DEFERRED BY USER / NOT SENT; D264 candidate STILL UNRESOLVED; D265 vendor premise UNRESOLVED. NEW BLOCKED. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

## 7. Publication and exactly one NEXT EXACT TASK

D270 changes only this audit plus authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical text retained. Source/test/Gradle/Manifest/workflow/backend/contracts implementation changes0. Documentation commit uses [skip ci].

**PRODUCTION CLEAN C BASELINE / ISSUANCE PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY**

Select the smallest evidence/design prerequisite for honest production C issuance before dormant INIT integration. No implementation, all-writer rollout, product handoff or activation is started here. Follow-up NOT STARTED. STOP.
