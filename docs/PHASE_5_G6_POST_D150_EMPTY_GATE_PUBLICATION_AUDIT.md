# D-151 — Post-D150 empty-gate publication repair design/evidence audit

Date: 2026-09-25. AUDIT / DOCUMENTATION ONLY.

## 1. Verdict and scope

**Verdict A — D149's first-delayed-entry race is source-closed within the accepted exact-lineage, same-adapter ownership contract. No new concrete residual adapter defect was established in that contract.**

The next minimum prerequisite is **THREE-SITE PRODUCTION LEGACY INTEGRATION — PLACEMENT / EVIDENCE AUDIT ONLY**, not implementation or runtime activation. This accepts the dormant adapter's bounded source mechanism; it does not approve unwritten production placement, arbitrary caller behavior, SDK terminality or app-wide once enforcement.

Remote main was directly read and matched `6ea952fce19f6812c5e996eb438658b41fb40a96`. Exact D150 implementation/test head is `9225d3c02d6a01f0c9f1b2b943f57a1eaa6c7d43`. Mandatory inputs were fetched in the requested order: MASTER v1.5, PHASE PLAN v1.5, current handoff, D150 provenance, D149 audit, D148 provenance, D145 contract, adapter source/tests, coordinator source/tests, TEST_STATUS and Fuel contract. Historical superseded tasks were not restarted. The complete current recursive tree is not truncated and contains no AGENTS.md.

Additional read-only evidence: commit comparisons, all31 main/all24 test Kotlin source inventory, production B gate/readiness, existing exact-head CI run/job/logs and workflow path filter. No source/test edits, tests/builds/CI reruns, SDK/provider execution, APK/device work, current/synthetic S, production wiring, readiness/permit issuance, AWS/secrets/quota changes or version/model/product changes.

Anchors below refer to the exact implementation/current source:
- **S**: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt`
- **T**: `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt`
- **C**: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/AppWideFactoryAdmission.kt`

## 2. D149 closure: one lock resolves the empty gate

D149's rejected first entry required an observable mapped gate with RETURNED_NORMALLY and no selected entry. D150 removes that state from the observations available to stageEntry.

S29–36 reads the identity map, state and selected entry under dispatchLock. S50–58 now sets RETURNED_NORMALLY, reads gate.entry and removes an empty gate in the same critical section. No external callback occurs between these actions. Consequently stageEntry cannot observe the intermediate returned-empty mapping. Source-level monitor mutual exclusion and publication establish the result; no assumption about fair scheduling or which waiting thread acquires the lock first is needed.

| Ordering | Source outcome | Evidence class |
|---|---|---|
| Stage wins | First valid entry sees DISPATCHING and entry=null, records one closure (S32–34), returns staged non-authority. Normal return snapshots that closure, retains the selected gate, drains once outside locks (S62). | Source; T532 and T628 |
| Return wins with empty gate | S51–56 publishes normal return and removes empty gate before releasing lock. First later entry sees absent mapping, becomes UNGUARDED and reaches the ordinary coordinator claim. | Source; T569 factory and T599 async |
| First entry already waiting for dispatchLock | If it acquires before return's decision it stages; if return acquires first, it observes the removed mapping. Waiting does not snapshot a stale gate because lookup occurs only inside the acquired lock. There is no third returned-empty outcome. | Source proof; no dedicated test forces monitor-blocked entry |
| Gate removal wins, entry after parent fully returns | No mapping, ordinary claim path; pending callback remains a separate ledger obligation. | Source; preserved T480 |
| Selected return, duplicate before drain | Gate remains mapped, state is RETURNED_NORMALLY, so duplicate is REJECTED at S35. Selected closure bypasses public staging and invokes core exactly once. | Source; T628 holds the pre-drain boundary |
| Duplicate after gate cleanup | Coordinator claimStep rejects claimed/removed/uncertain exact step. An old token cannot name a newly created child. | Source; T569 plus C claimStep |
| Close wins before factory commit | Old exact child may be claimed; commit refuses under CLOSING; valid never-submitted factory step finishes empty, zero invocation. | Source; T660 closeFirst |
| Factory commit wins before close | Entered CallRecord remains independently tracked until response/handler/return obligations resolve. | Source; T660 entry-first |

A first entry is not guaranteed to execute if a legitimate close refuses its factory commit, another legitimate claimant already owns the step, or the scheduler never delivers it. Closure means the first valid delivered entry is no longer silently rejected by the empty returned gate itself.

S56's removal does not explicitly compare map value identity, but in the admitted graph the exact child gets one gate before its first exposure. No valid callback can install a replacement for that same token. Thus the mapped object is gate while this decision runs. The finally path S64–65 explicitly checks identity and cannot remove a different descendant gate. Re-dispatching an already-owned token is outside the fixed fresh-child transfer contract, not a demonstrated admitted D150 defect.

## 3. Selected duplicates, throw protection and descendants

### D147 dispatch-throw protection remains intact

Gate insertion (S40) precedes external dispatch (S43). Until lexical dispatch normal return, public same-instance factory/async/worker entry only stages or rejects and does not claim/commit/submit. Adapter retireUnsubmitted refuses a mapped child (S361–363). On dispatch throw, S45 sets THREW and S47 marks the exact still-live child uncertain before finally removes its gate. Staged work is never invoked on this path; the normal-return probe is also not reached.

A first entry racing with the throw either stages before THREW, rejects while mapped THREW, or encounters no gate after removal and fails coordinator claim because the child is already uncertain. None can consume the uncertainty target. Close does not remove old steps and cannot defeat this proof.

Preserved T404 explicitly reaches its intended outer throw after a staged factory and proves child submissions/effects0, steps1, uncertainty1, root/reservation blocked. T434 prevents the would-be C1 SUCCESS → C2 transfer before outer throw. T494 covers immediate throw; T502 covers close while dispatch remains active. These are prevention proofs, not post-hoc recovery of a child already removed.

### Nested descendant gates

After normal return, selected or unguarded C1 may transfer to fresh C2. C.finishStep/finishCallback registers the permitted child before releasing the parent. The adapter installs an identity-distinct C2 gate before its dispatch. S65 checks the original token and gate object; clearing C1 cannot clear C2. The fixed graph has at most one successor per operation and does not recycle WorkStep identity.

T700 exercises returned-empty C1 factory SUCCESS while the outer return probe is held, followed by synchronous C2 async staging and one normal drain. T456 exercises the second factory/final diagnostic chain. For a C2 dispatch throw, the same live-child argument applies recursively. No production payload-lifetime or SDK callback contract follows from these fake chains.

Selected gate removal after core return does not settle an unresolved operation: pending factory callback retains CallRecord; pending async callback retains claimed WorkStep. A dispatch that never returns intentionally retains its child. An undelivered callback/queued action remains outstanding.

## 4. Isolated return probe: accepted observation seam, no production authority

S21 defaults the probe to null. S24–26 rejects installation when admission is the exact dormantProduction singleton; C has a private constructor, one lazy production singleton and fresh isolatedTest instances. Probe installation/read use dispatchLock; invocation is outside it (S59), after the empty/selected decision and before selected drain.

This can observe/control isolated test scheduling only. It neither creates a coordinator token nor grants readiness, B permit, SDK invocation or reservation conversion. There is no product adapter caller. A module caller could deliberately use isolatedTest and capture arbitrary functions; that is not production singleton ownership and is not an authorization mechanism.

The probe can throw or block in an isolated realm. In particular a throwing probe before selected drain is not separately routed into child uncertainty; a selected live child can remain outstanding. That is a limitation of arbitrary test instrumentation, not a new production-path defect: production cannot install the probe and its field has no other setter. The probe must never become a product lifecycle hook or be treated as proof of safe arbitrary post-return work.

Test precision:
- New tests hold the completed publication decision before outer dispatchChild finishes. They are stronger than merely entering after the entire parent call returns.
- If an equivalent probe were placed after D148's publication but before its later finally removal, the first-entry assertions would expose D149. No old-code mutation run was performed here.
- The new seam is not inside dispatchLock and cannot force a thread to block inside the old publication/removal interval.
- No dedicated test installs the probe on dormantProduction and asserts rejection. That production restriction is verified directly in source, not claimed as a new runtime test.
- These are isolated fake schedules, not SDK timing evidence.

## 5. Accepted ownership and return contracts

**Same-adapter contract: A, acceptable bounded placement precondition.** One stable adapter per exact root, carried through every callback/child and Activity lifetime transition, remains the simplest future placement candidate. Distinct adapters for disjoint roots may share the process coordinator. A second adapter consuming an active gated lineage or direct coordinator claim/finish/retire on that lineage bypasses the local gate and remains outside the accepted contract. D150 does not enforce arbitrary-caller isolation.

**Staged null/false: A, NON-AUTHORITATIVE.** factory() → null, asyncStep() → null and ordinaryWorker() → false must not trigger fallback SDK calls, retry, cleanup, root/step retirement, failure classification, readiness or permission. Completion must come from owned response/handler/settlement evidence, not an immediate return. Typed disposition is not a prior requirement on present evidence. The current graph does not transfer an ORDINARY_WORKER child; its guarded false behavior is a contract/source statement, not a newly exercised descendant worker test.

Future dispatch closures must safely hand off the exact child to its owning adapter, keep authoritative work in tracked submission/reduction/handler paths, and avoid independently consuming the token. Exact matching root/stage ownership remains necessary for committedFactory's close-refusal classification. D147's malformed wrong-root defensive TOCTOU remains outside that accepted pairing contract; D150 does not claim to repair it.

## 6. Test evidence and preservation

The prior37 test bodies were fetched at D149 main and compared: the old content before its final class brace is an exact prefix of current T. D150 appends five actual @Test methods. D151 executes none.

| New test / line | Actual stimulus and assertions | Limit |
|---|---|---|
| returnedEmptyGatePreservesFirstDelayedFactoryAndRejectsDuplicate /569 | Empty publication held by latches; first factory returns operation, submit/effect1; repeated child submit0; steps/uncertainty0; root finish/reservation succeed. | Duplicate is after first factory settlement; selected pre-drain duplicate has separate test. |
| returnedEmptyGatePreservesFirstDelayedAsyncChild /599 | First factory transfers baseline; publication held; first async submit/reducer/effect1; steps/uncertainty0; root/reservation succeed. | One supported async stage, not all SDK APIs. |
| alreadySelectedReturnedGateStillRejectsAnotherEntry /628 | Inline first entry stages with submit0; held selected return; duplicate rejected before drain; selected submit/effect1 after release; uncertainty0/root/reservation succeed. | Exact stage/selected-return ordering, not a forced monitor-waiter schedule. |
| returnedEmptyGateHandoffAndCloseHaveBothTruthfulOrders /660 | Explicit close-before-entry versus commit-before-close while publication held; first gives calls0/steps0; second retains call1 until response; both finish/reserve truthfully. | Controlled serial linearizations, not exhaustive timing stress. |
| returnedEmptyFirstChildCanDispatchIndependentNestedDescendant /700 | Returned-empty first factory SUCCESS once; C2 dispatch1; nested async submit0 inside dispatch then1 after return; steps/uncertainty0; root/reservation succeed. | SDK-free identity/accounting only. |

Old regression bodies remain unchanged: callback-then-submit-throw, first response/duplicate gates, reducer/handler failures, queue execution-then-enqueue-throw, lost queued action, worker/start return barrier, stale/error cleanup, guidance SUCCESS/throw, close, late duplicates and reservation capability checks. D143 coordinator tests remain27; known weak constant/direct-mark cases retain their historical qualifications and are not inflated into physical evidence.

Fresh annotation inventory: focused42 = old37 + new5; Android454 minus unrelated FuelInputEvidence9 and FuelReachability36 = current relevant409; other relevant367. This is source inventory plus aggregate historical Android unit PASS, not a testcase-by-testcase execution transcript.

Comparisons:
- D149 main → current main: only adapter source/test plus four D150 docs changed.
- D150 implementation → current main: only four D150 docs changed.
- Coordinator source/test and all other implementation surfaces therefore retain their prior blobs. Adapter blob `cf442c0342e0bf1e5b282c089181fe74edddfd3e`; coordinator blob `13f8c1175c60f5677be2f961ebf281440ad15b06`.
- F1–F5 remain preserved in their existing bounded scopes; no new wider claim is made.

## 7. Existing CI and production status

Direct existing run metadata confirms [run36106946185](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36106946185) at implementation `9225d3c02d6a01f0c9f1b2b943f57a1eaa6c7d43`, overall failure. Existing job107981531972 steps and logs confirm model479/479 PASS,0 FAIL; Android full unit PASS; debug build PASS; upload FAIL with artifact storage quota message.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No CI rerun or quota remediation. The current Android workflow is path-filtered to app/android, backend, shared/contracts and its own YAML; this docs-only change does not match those paths.

Fresh all-main Kotlin identifier/expression inventory confirms adapter product callers0, MainActivity/KNApplication/B bridge/gate/readiness adapter refs0/0/0/0/0. Gate production singleton remains permanently unavailable; readiness has only isolated TestController. Production readiness/B permit issuers0/0. Factory expressions MainActivity3 + dormant B bridge1 =4. No new expression or authority.

| Required status | Verdict |
|---|---|
| Verdict A/B | **A — bounded source repair accepted** |
| New concrete residual defect | **NO established within accepted contract** |
| D149 race closed | **YES** |
| Stage-wins / return-wins | Preserved / preserved |
| Lock-waiting first entry | Source-closed; not a dedicated forced test |
| Selected duplicate | Rejected; selected drain once |
| D147 throw protection | Preserved exact live uncertainty target |
| Isolated probe | Accepted test-only observation; no production authority |
| Same-adapter ownership | Accepted bounded placement precondition |
| Staged null/false | NON-AUTHORITATIVE; no typed-disposition prerequisite |
| App-wide once | **OPEN / NOT ENFORCED** |
| SDK idle | **NOT PROVEN** |
| Real-call authorization | **NO** |
| G6-ACTIVE / G6-EXEC | **OPEN / OPEN** |

MASTER/PHASE v1.5; versionName0.5.21/versionCode50; planning_dispatch=false; Fuel OFF. Current S, synthetic S and physical SDK evidence are not next.

## 8. Exactly one successor and stop

**NEXT EXACT TASK: GPT-6 Astra / Medium — THREE-SITE PRODUCTION LEGACY INTEGRATION — PLACEMENT / EVIDENCE AUDIT ONLY.**

Why this is the smallest next prerequisite: the admitted empty-gate defect is closed, the throw target remains protected, and no further admitted core counterexample was established. What remains unproved is how actual legacy producers satisfy the already-selected contract.

That single audit must map the two G4 factory sites and ordinary factory site to one exact process coordinator and stable root/adapter ownership; identify registration-before-escape, actual-entry guards, search/route/worker/UI responsibility, duplicate-before-getter/effect placement, and truthful final root completion. Review real payload/closure lifetime, Activity replacement, callback threads, queued cleanup, non-authoritative result use and authoritative tails. Identify any required completion notification or smaller prerequisite from actual placement evidence rather than assuming the dormant API already supplies it. Preserve D145's tracked final diagnostic and ordinary cleanup/guidance responsibilities.

This successor is **design/evidence only**: no adapter/coordinator/test/MainActivity/KNApplication/B implementation, production wiring, test/build/CI rerun, SDK/provider/device, readiness/permit, current/synthetic S, Fuel, AWS/secrets/quota or version/model/product changes. Do not execute this successor in D151.

D151 changes only this audit and the current entries in CURRENT_HANDOFF, TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Earlier entries remain historical. Final commit SHA and direct remote-main verification are reported after commit; no self-referential SHA is fabricated in this document.
