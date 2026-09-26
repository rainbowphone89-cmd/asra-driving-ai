# D187 — Atomic SDK-lineage current-or-admit holder API design / evidence audit

## 1. Verdict and evidence boundary

**Verdict A. Concrete remaining atomic-holder design blocker: NO.** One additive operation under the existing holder private lock closes the D186 ordinary-ensure TOCTOU in the selected design. **Implementation/source closure: NOT YET.** The atomic API is absent today; no Kotlin or test was changed or executed in D187. This is not approval of the full mediation support or product wiring.

Input remote main was verified first as `10eada1b445dab1232aa3d949c662e545c7ca372`. Verified direct ancestry:
`5d8411bc6f87670ee4f02a4096158e87e7658680 → ef340ac83be94d49c949f34660614f951713cea2 → 0ad78337b24b8e3527e1104f80d527dc9e024bf6 → 10eada1b445dab1232aa3d949c662e545c7ca372`.
D186 changed exactly its audit and three authoritative documentation prefixes; no source/test blob changed. Recursive tree was untruncated; no AGENTS.md was present.

Read order: MASTER, PHASE MODEL PLAN, CURRENT HANDOFF, FUEL contract, D180 provenance, D181 audit, D182 placement, D183 settlement design, D184 provenance, D185 audit, D186 support design, holder, holder tests, settlement, settlement tests. MainActivity/KNApplication and source inventories were read only for unchanged product state. No broad mediation redesign.

Source anchors below are at the input SHA. H = `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt`; S = adjacent `LegacySdkInitInvocationSettlement.kt`; HT/ST are their matching unit tests. H33–36 owns lock/outstanding/phase/current; H42–51 legacy admission; H54–82 exact success/failure/uncertainty; H85–96 snapshots/matching/diagnostics/pending. S42/68/85 and S95 onward serialize settlement and commit to H.

## 2. D186 counterexample confirmed

Initial H=PENDING R1/current null, S1=RETURNED_WAITING. Ordinary ensure reads currentLineage() null and releases H.lock. A worker commits S1 SUCCESS, publishing L1 and clearing outstanding. The ordinary caller then invokes legacy admitInit(); H42–51 sees no outstanding, clears L1 and admits R2. This is valid behavior of legacy admission but invalid composition for ordinary ensure. Existing green tests do not cover a missing atomic API.

Do not use currentLineage+admit, finite double-check, post-admit check, inspect+admit, polling, synchronized(holder), a support-local lock or R2 rollback. None closes this accepted independently publishing worker schedule. No shared external gate, stronger holder-wide custody assumption or second process ledger is introduced.

## 3. Selected concrete API and result

Select exactly one additive method, nested result within the existing internal holder:

```kotlin
internal fun ensureLineageOrAdmit(): EnsureResult

internal sealed class EnsureResult private constructor() {
    class Current internal constructor(val lineage: Lineage) : EnsureResult()
    class Admitted internal constructor(val request: InitRequest) : EnsureResult()
    object Blocked : EnsureResult()
}
```

This is design syntax only, not an implemented declaration. Conceptual CURRENT/ADMITTED/BLOCKED map to Current/Admitted/Blocked. Final plain subclasses are intentional; no data-class copy/equality or scalar identity is needed. The sealed base's private constructor and nested final alternatives prevent a contradictory result subtype. Each payload is non-null and only one token kind exists in a result.

| Candidate | Evaluation |
|---|---|
| Nested sealed class / interface | Select sealed class above: exhaustively disjoint, exact references, simple type/identity assertions, constant size. Interface is feasible but unnecessary. |
| Enum kind + private-constructor object with nullable L/R | Can validate combinations in factories, but optional fields represent contradictory states internally and require repeated correlation checks. No advantage here. |
| Pair, Boolean + token, nullable dual payloads, scalar generation | Reject: ambiguous/contradictory states or loss of exact token identity. An Either-style generic adds abstraction/dependency without useful additional behavior. |

Existing `LegacyHostGeneration.kt`26–29 already uses a nested sealed Result with concrete alternatives. This selected syntax requires no new library, Kotlin feature tier, build/version change or generated code. D187 does not claim compilation of a future declaration or infer an unstated Kotlin version from Gradle.

Visibility stays module-internal, consistent with the internal holder; no external public API, registry or setter. Variants are nested, not inner: no implicit outer-holder field. Each wrapper retains only its type and exact L or R; Blocked retains no token/reason. Tokens intrinsically retain their issuer H as before. No Activity/SDK/callback/history is added.

**Wrappers are not authority or security capabilities.** Internal constructors can be called by trusted same-module code; fabrication of a wrapper does not insert a token into H or make stale/foreign tokens accepted. Authority remains H's exact identity/state checks. No new claim of same-module unforgeability is made.

- CURRENT contains the exact object stored in current, not a new Lineage, copy, adopted token or scalar reconstruction. It is a snapshot, not a lease; consumers still require fresh holder.matchesCurrent(L) at actual use and all separately required effect gates.
- ADMITTED contains the exact object this call stores in outstanding. It grants process request custody only, not SDK entry, host/view effect, guidance, C FREE or HostIngress permission.
- BLOCKED covers both PENDING and UNCERTAIN, carries no R/L and has no reason. No product requirement justifies making diagnostic phase an authority branch. inspect() remains diagnostic, not inspect-then-act permission.
- Do not add currentRequest(), outstandingRequest() or matchesPending(). Only this call's own admission returns R.

## 4. One actual holder lock and state table

Future method body must acquire the existing H.lock exactly once, for the complete observation/issuance decision. Required order inside that critical section:

1. If outstanding != null, return Blocked, no writes.
2. Otherwise capture current in a local reference; if non-null return Current(exact local L), no writes.
3. Otherwise issue one fresh InitRequest with this H, store that same R in outstanding, set requestPhase=PENDING, return Admitted(same R). current was null and remains null; **the new method must contain no assignment clearing current**.

No call to legacy admitInit(), no nested public-method composition, no user function or external code under the lock. Small wrapper/token allocation is local. No general transactional recovery from fatal allocation/runtime failure is introduced; inherited nonfatal state-machine bounds remain.

| State | Fields at decision | Result | Mutation |
|---|---|---|---|
| S0 fresh / confirmed failure closed | NONE, outstanding null, current null | ADMITTED(fresh exact R) | outstanding=R, phase=PENDING; current unchanged null |
| S1 pending | PENDING, outstanding R, current null | BLOCKED | 0 |
| S2 uncertain | UNCERTAIN, outstanding R, current null | BLOCKED | 0 |
| S3 healthy | NONE, outstanding null, current L | CURRENT(exact same L) | 0 |

H's construction and exact accepted transitions establish these reachable states. Success moves S1→S3, failure S1→S0, uncertainty S1→S2; legacy admission from S0/S3 goes to S1 and from S1/S2 refuses. Foreign/stale/duplicate calls do not add a reachable state.

**Impossible conflicting current+outstanding policy:** outstanding-first is selected, so even that conflict returns BLOCKED without repair mutation or optimistic current return. This is a defensive order, not a new supported arbitrary-corruption model. No additional phase repair/reset or phase-only guard is required by the reachable invariants; phase without its corresponding outstanding token is not claimed recoverable. Do not mutate private fields in tests merely to invent a supported corrupted state.

Linearization points: BLOCKED at observing outstanding; CURRENT at capturing current after observing no outstanding; ADMITTED at completion of coherent outstanding/phase publication before releasing the same monitor. No accepted H writer can interleave these observations/writes. Whole operation is one ordinary process decision.

There is no new lock, field, gate, registry, queue, counter, callback, SDK/Android/Activity/Context/H/C/E/O/F/S/support dependency or function-taking API. Existing settlement→holder lock ordering remains; holder never calls settlement or other external objects. No reverse edge is introduced.

## 5. Complete required ordering proof

A = new ordinary decision; B = named existing holder transition. Assume exact pending R1 for completion races, without an additional intervening state transition.

| Race | A linearizes first | B linearizes first | Consequence |
|---|---|---|---|
| Success(R1) | A sees outstanding→BLOCKED; B then publishes L1 | B publishes L1/outstanding null; A returns CURRENT(exact L1) | ADMITTED impossible at either point; L1 is never cleared by A |
| Failure(R1) | BLOCKED; B closes R1 to S0 | B closes to S0; A admits fresh R2 | Both valid; no double admission |
| Uncertainty(R1) | BLOCKED on pending, then S2 | S2 retains outstanding; BLOCKED | No R2 in either order |
| Two fresh decisions from S0 | First admits R1; second sees outstanding→BLOCKED | Symmetric | Exactly one admission absent a genuine completion between decisions |
| Healthy repeated/concurrent decisions | Every decision before legitimate invalidation sees exact L1 | Same | All CURRENT same L1, mutation0, new R0 |
| Legacy admitInit from healthy L1 | A returns CURRENT L1; B clears L1 and admits R2; fresh matchesCurrent(L1)=false | B clears L1/admit R2; A sees outstanding→BLOCKED | Snapshot staleness is allowed; legacy semantics preserved |

For two fresh decisions, an actual exact completion between them changes the legal later result: success→CURRENT, confirmed failure→a distinct new ADMITTED, uncertainty→BLOCKED. The one-admission claim is not a promise across multiple completed intervals.

The success proof applies directly when B is invoked through unchanged S in RETURNED_WAITING. S holds its own monitor while entering H, but H's actual shared lock still orders B with A. A neither acquires S's monitor nor needs host/main-lane confinement. No external function or test hook is necessary to prove this order.

The old read→publish→legacy-admit schedule remains unsafe by design, so future ordinary support must use the new decision directly, with **no fallback** to that old composite. This design closes D186 without weakening independently publishing workers.

## 6. Compatibility and smallest future implementation

Keep all existing methods, token classes, pending(), diagnostics and fields unchanged: admitInit, completeSuccess, completeFailure, markUncertain, currentLineage, matchesCurrent, inspect. Exact owner/reference/PENDING checks remain. Failure cannot close uncertainty; success cannot revive an uncertain/foreign/stale/duplicate request. New result does not bypass these checks.

Legacy admitInit intentionally invalidates healthy L when outstanding is absent. Preserve this behavior; it remains the primitive for a future separately authorized explicit reinit path. **There is no current product reinit authorization.** Ordinary API serves first init / confirmed-failure retry / healthy snapshot selection only. No deprecation, forceReinit, restore, rollbackAdmission, cancelAdmission, forceClear, reset or recover API.

| Future source strategy | Decision |
|---|---|
| Duplicate minimal issuance lines only in new method | **Selected.** Small bounded duplication preserves every existing method byte-for-byte and avoids regression surface. Add result/method/documentation only. |
| Extract issuePendingRequest helper and refactor admitInit + new method | Not selected. Saves few lines but changes accepted source and introduces an implicit lock-held helper contract unnecessarily. |

No call to admitInit from the new method; its healthy invalidation is exactly what ordinary selection must avoid. No new lock or dependency and no external action under lock.

Future mediation compatibility is limited to a direct mapping: CURRENT(L)→ALREADY_CURRENT snapshot; ADMITTED(R)→privately encapsulated exact Admission; BLOCKED→vendor0. Admission itself is not SDK permission. Full support custody/open/close/external seam remains deferred; D187 does not implement or freeze that larger API.

## 7. Future deterministic fake evidence — 32 case groups, not @Test prediction

All rows are future obligations; added tests0/executed tests0 in D187.

| Group | Required assertion |
|---|---|
| T1 | Fresh S0 yields ADMITTED exact R; diagnostic PENDING/current null. |
| T2 | Second ordinary decision while R pending yields BLOCKED without mutation. |
| T3 | Exact success then repeated decisions yield CURRENT exact same L. |
| T4 | Healthy decision mutation0: same L/matchesCurrent true/NONE; no admission. |
| T5 | UNCERTAIN decision BLOCKED mutation0; no later success/failure revival. |
| T6 | Confirmed failure permits next fresh R, distinct from closed R. |
| T7 | Worker success publication before decision yields CURRENT exact L, never ADMITTED. |
| T8 | Decision before worker success yields BLOCKED; later exact L remains current. |
| T9 | Actual two-thread success race result is BLOCKED or CURRENT; never ADMITTED; after joins final exact L current. |
| T10 | Failure before decision permits ADMITTED fresh R2. |
| T11 | Decision before failure yields BLOCKED; final S0. |
| T12 | Actual failure race yields BLOCKED with final S0 or ADMITTED exact fresh R2 with final PENDING; no double R/invalid lineage. |
| T13 | Uncertainty before decision yields BLOCKED. |
| T14 | Decision before uncertainty yields BLOCKED. |
| T15 | Actual uncertainty race yields BLOCKED and final UNCERTAIN exact original interval. |
| T16 | Two fresh decisions, no completion between, yield exactly one ADMITTED and one BLOCKED. |
| T17 | Healthy repeated/concurrent decisions all return same exact L and mutate0. |
| T18 | CURRENT snapshot then legacy admit makes matchesCurrent(snapshot) false. |
| T19 | Legacy admit first then atomic decision yields BLOCKED. |
| T20 | Existing legacy admit still clears healthy L and admits new R exactly as before. |
| T21 | Existing completeSuccess exact acceptance/publication and refusal unchanged. |
| T22 | Existing completeFailure exact close/retry/refusal unchanged. |
| T23 | Existing markUncertain retains blocking outstanding and is absorbing. |
| T24 | Foreign/stale/duplicate request refusal unchanged; newer current/request preserved. |
| T25 | Result shape disjoint, no instance can carry both L and R. |
| T26 | CURRENT carries exact reference, not reconstructed identity. |
| T27 | ADMITTED carries exact stored R, verified by accepted exact completion on isolated holders; no outstanding getter. |
| T28 | BLOCKED exposes no token or reason/authority. |
| T29 | No SDK/Android/host/function/new-lock/history fields or dependencies; bounded wrapper retention. |
| T30 | No reset/restore/force/rollback surface added. |
| T31 | Concurrent harness accounts every worker attempt/completion/result/failure and termination. |
| T32 | Original read null→publish L→legacy admit clears L remains reproducible for old composite; matched new API orders preserve L. |

Use actual H and actual S moved to RETURNED_WAITING for T7/T8/T9 where feasible. For success-first, a worker waits on a latch, records exact success and captures L; only after confirmed worker publication does the decision run. For decision-first, the worker waits until the decision has returned BLOCKED, then records success. All synchronization is around callable methods; do not expose or reflectively acquire H.lock. Supplement these deterministic orders with an actual racing pair and the allowed-outcome/final-state assertions. One uncontrolled race does not prove both lock orders.

Failure/uncertainty use the same ordered/racing pattern. For T27, separately use the returned R with success/failure/uncertainty to observe exact acceptance; each holder is isolated, no query or production hook. Structural reflection may inspect shape, not manufacture private state or replace synchronization.

Harness must use CountDownLatch/barriers, no sleep; explicitly count each attempted call and each completed call, capture each result, propagate Throwable to the test thread, fail every timeout, use bounded joins and assert no live worker. Cleanup must release blocked workers on failures. Do not repeat D181 HT T16's stimulus-accounting gap (timed await can skip admission without propagating worker failure). ST34–69 is the stronger local precedent: accounted attempts/completions/results/failures and bounded termination. No existing test is edited in this audit; future additive holder tests should adopt that quality, leaving settlement source/tests unchanged.

## 8. Fresh structural evidence and inherited CI

Fresh inventory: 37 main Kotlin files, 30 test-source files (29 Test.kt plus fixture). Holder references are confined to H/S; S has no product caller. New method and support remain absent.

| Surface | Current evidence |
|---|---|
| Holder type / product caller / production instance | exists / 0 / 0 |
| Settlement type / product caller | exists / 0 |
| Atomic current-or-admit API | 0 today |
| Mediation support class / caller | 0 / 0 |
| MainActivity and KNApplication H/S/atomic/support references | 0 |
| C/E/F product callers | 0 / 0 / 0 |
| HostIngress / proxy | 0 / 0 |
| Raw callbacks / direct delegate setters | 17 / 6 |
| INIT / NEW_DESTINATION / direct startWithTrip/startWithoutTrip | 1 / 1 / 0 / 0 |
| Factory expressions | MainActivity 3 + dormant B bridge 1 = 4 |
| Ownership / no-reuse | UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once | OPEN / NOT ENFORCED |
| SDK idle | NOT PROVEN |
| Real-call authorization | NO |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch / Fuel / version | false / OFF / 0.5.21 code50 |

MainActivity anchors: Boolean guard1074, SDK init1092, completion1098/UI1099 and Boolean/O/attach1112–1114; factories725/761/3171; six setters3227–3232; NEW_DESTINATION3255/INIT3261; callbacks3291–3456. BOnlyRealFactoryBridge121 is the fourth factory. KNApplication installs/logs without H/S/support. No changed production authority is inferred from pure fake design. D182 live-wiring restrictions remain.

Fresh static @Test counts: settlement27 / holder16 / helper18 / O24 / H42 / C46 / E36; C/E82; Android657 / relevant612 / unrelated Fuel45. FuelInputEvidence9 + FuelReachability36 form unrelated45; FuelStationEvidenceAdmission24 remains relevant.

Inherited D184 implementation: `5d8411bc6f87670ee4f02a4096158e87e7658680`; [run36243745939](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36243745939), job108408962933, independently verified by D185. Model479/479 PASS0FAIL; full Android unit PASS; debug PASS; artifact storage quota FAIL; overall workflow FAILURE. No local focused result and no D187 test/build/CI rerun. Static test counts are not fresh execution results.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

This inherited statement applies to existing implementation, not to the absent atomic API. No SDK exactly-once, physical idle/drain, lifecycle safety, product lineage enforcement or real-call permission is established.

## 9. Documentation scope, one successor and STOP

D187 changes exactly this new audit and minimum prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. All prior content/history, including D179–D186, stays unchanged. MASTER/PHASE PLAN/ASRA_DECISIONS stay unchanged: this is a narrow additive API refinement, not a new durable product architecture. Commit uses [skip ci]; closeout verifies exact four-file tree/content and remote main.

**Exactly one NEXT EXACT TASK: GPT-6 Sol / Medium — ATOMIC SDK-LINEAGE CURRENT-OR-ADMIT HOLDER API IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Future scope: additive result/method in H and additive deterministic tests in HT under this contract; preserve existing methods and S/ST. No mediation-support implementation, live wiring or product enablement. This successor is selected, not started.

D187 performed no Kotlin/test/holder/settlement/support implementation, MainActivity/KNApplication change, production holder creation, KNSDK/HostIngress/proxy/V wiring, C/E/H/O/F/clean issuer/FREE/ordinary/end/voice/adapter/coordinator/B change, Fuel/waypoint/planning activation, SDK/provider/device/APK execution, AWS/secret work or CI rerun. STOP.
