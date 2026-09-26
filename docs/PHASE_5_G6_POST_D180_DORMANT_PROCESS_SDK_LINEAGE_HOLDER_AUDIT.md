# D-181 — Post-D180 dormant process SDK-lineage holder audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## Verdict and verified scope

**Verdict A. Concrete residual D180 holder defect NO within the accepted D179 §2 contract.** The dormant holder correctly implements exact process-realm request/lineage state. Same-module token construction cannot manufacture authority. UNCERTAIN is absorbing; stale/foreign/duplicate completion is inert. There is an admission-test harness qualification (§5), not a holder-state failure. No holder repair is selected.

First remote main matched `288d0b1e164ef1d9af41aef147db7713ad032c2b`. Independently fetched commits and untruncated trees prove:

`96b12000f4c16fa0c3aed13ab97b2a1797eefbb5 → 2edfb2e10464d7c47aff025b0ddd290fd89c985e → 288d0b1e164ef1d9af41aef147db7713ad032c2b`.

Implementation adds exactly LegacySdkLineageHolder.kt and LegacySdkLineageHolderTest.kt. Closeout changes exactly D180 provenance, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Blob comparisons show no other additions/deletions/changes: MainActivity/KNApplication, C/E/H/O/F, adapter/coordinator/B, all prior tests, workflows/model/version remain byte-identical. No AGENTS.md in the tree. Mandatory reads followed the requested order; fresh inventory covers 36 main Kotlin files and 29 test-source files (28 Test.kt plus one fixture).

Anchors: **S** = LegacySdkLineageHolder.kt; **T** = LegacySdkLineageHolderTest.kt at exact implementation SHA; **M** = MainActivity.kt at audited main. Action source paths are under app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/; tests under corresponding src/test/. No tests/build/CI reruns, Kotlin/test modifications, wiring, SDK/provider/device execution or new physical evidence occurred.

**Dormant holder core exists; production lineage mediation remains unwired.** D179's missing-core prerequisite is closed. Actual production lineage evidence is still not supplied. Exactly one successor is selected in §8.

## 1. State shape and complete reachable-state proof

S33–36 contains one private immutable lock and only three mutable fields: outstanding InitRequest?, requestPhase, current Lineage?. Initial values are null/NONE/null. Tokens are final nested classes with one private holder owner reference; diagnostic contains enum + Boolean. No scalar generation, request/lineage history, registry or tombstone.

| State | requestPhase | outstanding | current |
|---|---|---|---|
| S0 | NONE | null | null |
| S1 | PENDING | exact request R | null |
| S2 | UNCERTAIN | same exact R | null |
| S3 | NONE | null | exact lineage L |

These are all reachable observable states under the supported API. Initial state S0. The transition table exhausts every state-mutating holder method; reads/inspect and token companion construction cannot change holder fields.

| Operation | Allowed origin and exact condition | Result | All other calls |
|---|---|---|---|
| admitInit, S42–51 | S0 or S3, outstanding null | S1 with a fresh R; current null in same critical section | S1/S2: null, zero field writes |
| completeSuccess, S54–61 | S1 and S95–96 exact pending predicate | S3, fresh L, outstanding null, phase NONE | null, zero field writes |
| completeFailure, S64–72 | S1 and same exact predicate | S0, current/outstanding null, phase NONE | false, zero field writes |
| markUncertain, S75–82 | S1 and same exact predicate | S2, current null, phase UNCERTAIN, R preserved | false, zero field writes |

Thus NONE+outstanding, PENDING/UNCERTAIN+null outstanding, and PENDING/UNCERTAIN+nonnull current cannot be observed through supported calls. Intermediate assignments inside a critical section are not separately visible through synchronized reads. All holder state reads and transitions acquire the same private lock; pending is private and called only from those completion critical sections. Token issue/belongsTo methods inspect or create immutable token data only.

This proof also makes a separate phase==NONE check redundant in matchesCurrent: current === supplied nonnull lineage and outstanding null implies S3, whose phase is NONE. No public API can produce a conflicting state. The proof does not depend on inspect callers or reflection tests.

## 2. Admission, completion and adversarial schedules

**Admission and reinit:** S43 rejects any outstanding request before allocation/writes. S45 clears old current, S46 creates a new R, S47–48 publish outstanding and PENDING within that same lock. At return from a successful S3→S1 admission, currentLineage is null and matchesCurrent(old L) is false; invalidation is not postponed until later success. S2 blocks because outstanding is deliberately preserved, not because a retry caller must inspect a diagnostic.

**Exact success:** S95–96 requires request.belongsTo(this) AND outstanding === request AND phase PENDING. S57–59 clear outstanding, set NONE and allocate a fresh Lineage whose exact returned reference is also stored as current by also. S12/21 token classes have no reuse pool, setters or equality override. Subsequent completed intervals allocate distinct lineage objects. Initial/duplicate/foreign/stale/unaccepted tokens cannot pass.

**Confirmed failure:** S67–70 clears current and outstanding, sets NONE and returns true, issuing no lineage. A later admit may then succeed. This API trusts the future caller to report a definitively finished failure; it does not inspect SDK outcomes. A local timeout/host-loss/cancel request is not sufficient evidence to call this API.

**UNCERTAIN:** S78–80 changes current/phase only and retains outstanding R. All subsequent completion predicates fail on phase; admit fails on outstanding. The API has no reset, recovery, clear/force, timeout, releaseUnknown, assumeFailed, cancelUnknown or newProcess mutation. Token factories do not change this. Constructing another independent holder is a different realm, not an escape from S2 in the original holder. There is no production singleton/reset wiring.

| Schedule | Source-derived result |
|---|---|
| R1 success→L1; R2 admit; R1 success/failure/uncertain | R1 is no longer outstanding, so all refuse before writes; R2 stays PENDING/current null and can still complete exactly |
| A.R against B, or B.R against A | Owner mismatch plus different outstanding reference reject; both own states unchanged |
| R success→L; repeat success/failure/uncertain | outstanding null, so refuse and keep exact L |
| R confirmed failure; repeat completion | outstanding null, so refuse; a later request is protected by exact identity too |
| L1 snapshot; next init admitted | Snapshot object remains alive but is not current; fresh matchesCurrent false |
| L1→R2 admit→R2 failure→R3 success/L3 | No assignment restores L1; only new successful tokens can become current |
| Foreign L passed to matchesCurrent | Owner and current-reference predicates reject; shape/value equality is irrelevant |

A success return/currentLineage same-reference result applies before an intervening admission. A snapshot is not an atomic lease extending through a later effect; future integration must freshly recheck at its real effect boundary.

## 3. Completion race and lock proof

Success, failure and uncertain all acquire the same private monitor and evaluate the identical exact predicate before any mutation. For a given R in S1, the first successful linearized transition alone can win:

| First successful transition | State seen by later completion for R | Why losers refuse |
|---|---|---|
| Success | S3, outstanding null | outstanding !== R |
| Confirmed failure | S0, outstanding null | outstanding !== R |
| Uncertain | S2, outstanding R, phase UNCERTAIN | phase != PENDING |

No success/failure or success/uncertain or failure/uncertain double winner is possible. If a new request is admitted after completed success/failure before an old competitor acquires the lock, outstanding is the new R2; the old R1 still fails. Admission competing with completion either refuses while R is outstanding or admits after definitive completion and invalidates the published lineage; no inconsistent observable state follows.

Source monitor proof is sufficient for this small callback-free critical section. Dedicated concurrent completion tests are absent; do not claim those races were dynamically exercised. S2's inability to exit is a source invariant, not merely eight repetitions in T7.

Kotlin synchronized/also constructs do not supply an external callback surface here: bodies are fixed inline local code. Under lock there is no user lambda, SDK/Android operation, C/E/H/O/F call, IO, post, sleep, explicit wait, logging or caller function. Lock acquisition may contend; this is not a claim of lock-free execution. Tokens are created locally and final classes have no overridable user hook.

## 4. Token opacity, issue visibility and retention

**Private constructors YES; same-module issue access YES; actual authority fabrication NO.** S16/25 internal companion issue(holder) is callable from code in the same Kotlin module. Therefore “nobody except the holder can construct a token” would be inaccurate. The tokens are opaque identities, not cryptographically unforgeable objects; source-private constructors do not erase the internal construction helper.

Concrete same-module non-authority analysis, without executing a probe:

- fakeR = InitRequest.issue(holder) is a fresh object. In S0/S3 outstanding is null; in S1/S2 outstanding is a distinct admitted R. fakeR cannot pass outstanding === fakeR. Calling admit afterwards creates another new R, never adopts fakeR.
- fakeL = Lineage.issue(holder) may pass belongsTo, but current is null or a distinct successfully published L. matchesCurrent(fakeL) remains false. No API accepts a lineage for publication or restores a supplied token.
- Factories cannot write holder lock/outstanding/phase/current, cannot disarm uncertainty and cannot replace an accepted request. Constructing many ignored tokens does not grow holder state; the caller would own those objects.

**Verdict on issue: non-authoritative construction helper; no concrete holder authority defect.** Merely making the factories narrower is not selected work. A future consumer that treats token type/belongsTo alone as authority would violate the required matchesCurrent contract; no such product consumer exists now.

Tokens strongly retain the issuing holder as realm identity (S12/21). Retaining an old token can keep the holder, its lock and its one current/outstanding token alive. Holder does not retain a history of old tokens and owns no Activity, Context, SDK/raw object, O/H/C/E/F/root/view/callback/Throwable. This is constant-size holder retention, not zero retention and not vendor/app-wide leak freedom. Process lifetime storage is still unwired.

S31 Diagnostic holds only RequestPhase and Boolean. Generated data-class copy/equality can produce equal-looking diagnostics, but no holder authority API accepts Diagnostic. It cannot complete/admit/deliver or authorize HostIngress. Token factory companions have no global holder field; no lazy production instance is introduced.

Holder has no imports and no Android/SDK/app-core dependency in any field/signature/call. Exact success is independent of requesting Activity survival, as D179 requires. This is not permission to mutate a stale Activity. Lineage success changes no C state: production C remains UNKNOWN_BASELINE, never FREE/CLEAN due to this holder.

## 5. Sixteen-test mapping and bounded evidence

Numbers below follow actual file order. Assertions were read, not inferred from names. Source proof supplements each finite test and structural reflection.

| Test | Lines | Actual stimulus and assertions |
|---|---|---|
| T1 initial |12–16|Fresh holder; current null and diagnostic NONE/false. Does not reflect private outstanding; source confirms it.|
| T2 exact success |18–27|Admit R; pending/null; success L; assertSame current, matches true and NONE/true.|
| T3 overlap |29–36|Second admit null while first pending; current null; completing first still succeeds, proving it was not replaced.|
| T4 foreign requests |38–55|Two pending holders; all three completion kinds applied both cross directions; phases/current unchanged; both originals still complete.|
| T5 duplicate success |57–66|One success; repeat all three completion forms; all refuse; exact published L remains current.|
| T6 failure/retry |68–80|Definitive failure; null/NONE; duplicate success/failure/uncertain refuse; new R distinct and completes.|
| T7 uncertainty |82–94|markUncertain true; eight rounds of admit/success/failure/uncertain refuse; null and UNCERTAIN/false retained.|
| T8 reinit |96–108|L1 current then R2 admit immediately gives null/old false/PENDING; R2 success is distinct L2 and old stays false.|
| T9 stale request |110–121|R1 success then R2 pending; all three R1 completion kinds refuse; pending/null preserved; R2 success works.|
| T10 no revival |123–135|L1→R2 admit→failure→R3 success; L1 false at each checked stage; L3 distinct/current.|
| T11 snapshot |137–144|Retain local published L; new admit; local object still nonnull but matches false.|
| T12 foreign lineage |146–155|Two published Ls; reciprocal foreign matches false; both own matches true.|
| T13 no host |157–163|Success uses only holder + request; matches true/NONE. Source/signature inspection, not this ordinary success alone, proves no host dependency.|
| T14 token shape |165–176|Non-synthetic declared constructors checked private; no Long/String/UUID fields; published token rejected by a new holder. It does not test same-module issue fabrication or every possible reflective bypass.|
| T15 local shape |178–198|Field types exclude named app/SDK types, collections/maps/queues, Throwable/Function; holder parameters exclude Function. No dynamic effect counters; full source inspection supplies no-external-call proof.|
| T16 admission workers |200–223|Two actual threads, one shared holder, ready/go CountDownLatch, two result slots; join and no-live-worker assertions; exactly one nonnull result, pending/null, winner still completes. No sleep.|

**T16 qualification:** it is genuinely a two-thread start-barrier harness, not two sequential calls on the test thread. However T208 calls admitInit only if go.await(5 seconds) returns true. A worker timeout leaves its result null, indistinguishable from an admission refusal; worker exceptions are not propagated into the main test either. Source-permitted harness schedule: first worker counts ready then times out while second is delayed; second counts ready within the main ready wait and is released; only second calls admit and wins; final assertions can pass. Thus a green T16 alone does **not** prove that both workers actually attempted admission in that run. There is no evidence that this occurred in the recorded CI.

This is limited stimulus-accounting debt and corrects any reading of D180 as guaranteed two executed attempts. The holder's one-winner property is independently closed by the source lock proof and T3's refusal/preservation checks. It does not establish a concrete residual holder bug or justify a source repair/extra selected task here. Future harness hardening could assert both workers reached and returned from admission and propagate worker failures; no test is changed or rerun in D181.

Direct dynamic coverage absent: completion pair races, same-module fabricated issue tokens. Source-only proofs in §§3–4 are sufficient under this immutable callback-free state model. No evidence is claimed for real Android scheduling, vendor init ordering, SDK completion finality, Activity death or GC timing. Snapshot/retention reflection is not physical SDK proof.

## 6. Counts, CI and structural product scan

Fresh source @Test inventory: holder16, helper18, O24, H42, C46, E36; C/E82. Android614→630, relevant569→585, unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36); FuelStationEvidenceAdmission24 remains relevant. No new D181 tests or executions. No separate local focused/relevant run exists.

Independently retrieved exact [run36239031049](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36239031049), attempt1, job108395976438 and full job log:

| Evidence | Verified result |
|---|---|
| Run/job head and checkout |2edfb2e10464d7c47aff025b0ddd290fd89c985e; checkout log prints exact SHA|
| Model contracts |479 tests,479 pass,0 fail|
| Android full unit |:app:testDebugUnitTest executed, BUILD SUCCESSFUL at11:32:47 UTC; successful job step|
| Debug build |BUILD SUCCESSFUL at11:33:16 UTC; successful job step|
| Artifact upload |FAIL at11:33:16 UTC: Artifact storage quota has been hit|
| Overall |run and job completed, FAILURE; not a green workflow|

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** Job log does not individually enumerate 16 holder test results; 16 is fresh source inventory, with passing full Android unit evidence. No D181 rerun/build/provider/device/SDK call, quota remedy or secret read.

| Product surface | Fresh state |
|---|---|
| C/E/F/holder product callers |0/0/0/0; C/E/F references among dormant cores do not constitute product wiring|
| MainActivity / KNApplication holder-helper-epoch refs |0/0|
| Production holder singleton / init mediation |none / unwired|
| HostIngress / six-interface proxy |0/0|
| Raw delegate families / direct Activity setters |17 /6 (M3291–3456 and3227–3232)|
| INIT / NEW_DESTINATION / direct starts |1 /1 /0+0 (M3261/3255)|
| Factories |legacy3 + dormant B1 =4 (M725/761/3171; BOnlyRealFactoryBridge121)|
| Production ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED|
| App-wide once / SDK idle |OPEN, NOT ENFORCED / NOT PROVEN|
| Real-call authorization |NO|
| G6-ACTIVE / G6-EXEC |OPEN /OPEN|
| planning_dispatch / Fuel |false /OFF|
| Version |0.5.21 /code50|

## 7. Source-backed successor decision

Choose **PROCESS SDK-LINEAGE INIT-SITE MEDIATION PLACEMENT / EVIDENCE AUDIT ONLY**. D180 closes a missing dormant type, not the production source of authenticated lineage needed by D179's trusted endpoint assembly.

| Required ingredient | Current source versus accepted future contract |
|---|---|
| 1. Holder type |Now implemented and sound; no product calls.|
| 2. One process-owned production instance |Absent. KNApplication onCreate only super→KNSDK.install/log; no holder field or accessor. D166 selects process ownership, not one instance per Activity/root.|
| 3. Admission before external initialize |Absent. M1074 checks per-A sdkInitialized; M1092 calls KNSDK.initializeWithAppKey without exact request admission; M1155 can retry while Boolean false.|
| 4. Old L/E/endpoint invalidation before SDK call |Absent. Holder invalidates L internally when actually used; product has no holder/E/endpoint mediation. D166/D179 require a guarded lane order and no external gap authorizing old attachments.|
| 5. Accepted process completion publication |Absent. M1098 completion posts/runs Activity closure; M1112 sets its Boolean, no accepted request token or successful process-lineage publication.|
| 6. Stale requesting Activity rejection |Absent at that seam. M1113–1114 mutates captured O and attaches view without exact H/current-attachment gate. Holder's host-independent success cannot supply that check.|

A source-permitted overlapping/stale schedule remains: A requests init with Boolean false; another invocation or B requests before completion; old A completion later reaches its closure and may set sdkInitialized/O/view. The new dormant class has no caller and cannot alter that schedule. This is a placement gap, not a D180 holder defect or a claimed executed SDK incident.

D166 already specifies process success may survive requesting Activity death and must be separated from Activity delivery. D179 already specifies final route-success pairing requires an established lineage and its issuer. The next narrow audit must make these seams concrete: single process owner placement and lifetime; accepted admission/invalidation before vendor expression; exact request capture and outcome mapping; confirmed finished failure versus uncertain outcome (including any synchronous completion/throw ordering supported by actual evidence); publication ordering/thread boundary; original-H guarded delivery and later eligible B attachment without A retarget. It must not assume SDK error/return/cancel labels prove finality without evidence, or replace unknown outcomes with completeFailure.

Immediate HostIngress implementation would still consume a made-up/test lineage or leave the process integration truth unresolved. An init-site audit is the smallest prerequisite to fix that composition boundary before later implementation; it is not an instruction to wire the holder now or a repeat of the broader D166 clean-baseline/start/delegate redesign. No smaller failing core API was found. D179's attachment/view/proxy decisions stay in place.

## 8. Exactly one next task and STOP

**NEXT EXACT TASK: GPT-6 Astra / Medium — PROCESS SDK-LINEAGE INIT-SITE MEDIATION PLACEMENT / EVIDENCE AUDIT ONLY.**

Selected, not started. No Kotlin/test modifications, actual init-site mediation, production holder/global, HostIngress/proxy/view token, C/E/H/O/F changes, clean issuer/FREE, adapter/coordinator/B/readiness/permit, Fuel/planning_dispatch, SDK/provider/device/APK, AWS/secrets, or MASTER/PHASE changes. D179 and D180 historical files remain unchanged. This audit and three authoritative prefixes are the only documentation changes; ASRA_DECISIONS unchanged because no new durable architecture beyond accepted D166/D179 is introduced. Commit SHA and reverified remote main are reported at closeout. STOP.
