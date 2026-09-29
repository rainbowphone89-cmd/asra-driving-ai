# D280 — D277 obligation22 / original-owner lock and calling-context reconciliation audit

Date: 2026-09-30 Asia/Seoul. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.
Starting remote main: `62bf0841dadc17f53f73b1007affca0fa6b3fe37`, independently matched before reads/changes.

## 1. Verdict and formal authority

**A — CONTRACT RECONCILED — CALLER/INTEGRATION PRECONDITION. D278 CLOSED bounded without source repair.**

Question1 classification is **D: the D277 matrix mixed the dormant facade evidence scope with the future integration boundary**. The selected responsibility after reconciliation is Option A: the future MainActivity/lifecycle adapter owns immediate rejection before custody entry. These are different labels: question1 describes the documentation mismatch; final Verdict A selects its resolution.

D277 §8 and D156–D160 history consistently describe a trusted internal core/caller boundary. D277 §9 item22 over-assigned a future caller gate to the dormant facade's deterministic test list. D279 correctly refused to silently reinterpret it. D280 now explicitly corrects that assignment using the authorized reconciliation scope. No existing text is deleted or rewritten. D279's finding that F/H lack runtime rejection and its lack of direct test evidence remain true; only the responsibility/closure consequence is superseded. D278's old claim that nineteen tests cover all22 must now be read as bounded core evidence plus a separately OPEN integration gate, not twenty-two facade runtime guarantees.

**Authoritative superseding clarification:**

> D277 §9 obligation22 is reclassified from a D278 facade runtime-rejection test obligation to a future MainActivity/lifecycle integration gate. LegacyActivityHostCustody assumes serialized original-Activity-lane entry with no inherited exact original-owner JVM monitor. Before each of its six H-transition methods, the trusted adapter must verify its own fixed O_A and actual original main lane, reject Thread.holdsLock(O_A), and call contiguously without external/O-acquisition seams. Rejection invokes no custody H-transition method, performs no H transition and no direct O fallback; it supplies no activation, clearing or lifecycle-completion receipt. Callback purity remains a trusted exact-owner constraint. Neither facade nor H is claimed to runtime-enforce arbitrary invalid callers.

D278 closure uses D279's already completed independent implementation/test/CI audit plus this historical responsibility resolution. It is not derived from aggregate tests alone. No concrete supported-domain defect remains established. The product gate remains OPEN and mandatory before activation.

## 2. Start condition, reads and exact wording

Fresh comparison `6b25cbb1751cb11b8b5acab93f95f861b11fddc9` → starting main: **ahead1 / behind0, exactly docs4**, source/test/Gradle/Manifest/workflow0. D279 audit +184/-0; CURRENT_HANDOFF/TEST_STATUS/FUEL_CONTRACT +12/-0 each. Unexpected diff NO. Untruncated current tree: no AGENTS.md.

Read order: MASTER → PHASE PLAN → CURRENT_HANDOFF → D279 → D277 → D278 → D157 provenance → post-D157 audit(D158) → D159 repair provenance → post-D159 audit(D160) → original host/lifecycle design(D156) → F → H → FT → HT → targeted M → O synchronization shape. D274 §3 canonical H/L/V chronology was consulted only for placement philosophy and selecting the successor. No broad historical/SDK audit or CI re-fetch/rerun.

F = action/LegacyActivityHostCustody.kt; H = action/LegacyHostGeneration.kt; FT/HT = corresponding tests; M = MainActivity.kt; O = action/ActiveGuidanceSnapshot.kt. Main source prefix: app/android/app/src/main/kotlin/com/rainbowphone89/asra/; tests use src/test. Anchors refer to starting main.

| Authority | Exact wording / conclusion |
| --- | --- |
| D277 §9 item22 | “Inherited O lock/invalid calling context cannot perform H transition; no external work inside deterministic clear” |
| D277 §8 caller precondition | “Contract is serialized original Activity lane. Do not add Android/Looper, scheduler/thread creation or locks spanning framework/SDK callbacks. No inherited O monitor when entering H. The source-level facade cannot authenticate Android's main lane or prove the caller actually completed SDK work: the future adapter must check actual results and place completion as §4 specifies. A token or caller Boolean is not SDK evidence.” |
| D277 §3 | “No owner-held call into H; caller must not enter while Thread.holdsLock(O_A).” |
| D157 Process/host/claim model | “Lock order is **host guard → short deterministic owner mutation (future observation monitor)**, never inverse.” |
| D157 runtime limit | “Mutation callbacks are trusted **only** for exact synchronized owner state; this public Kotlin function type cannot enforce the caller's discipline at runtime.” |
| D158 §6 | Short trusted lambdas accepted; exact source placement must ensure no external effect. Reentrant guard mutation is excluded, not made safe by JVM reentrancy. |
| D159 provenance | Failed-clear poison repair retained callback/monitor discipline unchanged. No invalid-context guard added. |
| D160 §5 | Trusted short synchronous exact owner operations retained; reentry, SDK/UI/post/wait/external callbacks excluded; function type cannot enforce discipline. |
| D156 §5 | H guard→observation monitor; observation synchronized methods must not call H. Future integration preserves this order. |

Thus history does not require H to inspect all hostile caller contexts. It requires trusted placement to obey and enforce the order at app integration. D277 §9 does not supply a new invalid-context result API or an explicit change to H's scope.

F KDoc7–8 says serialized original Activity lane, short synchronous original-owner mutations and no framework/SDK work. It does **not explicitly repeat** “no inherited original O monitor.” The standalone KDoc is incomplete as a full calling contract; the controlling D277 §3/§8 and this authoritative clarification make that precondition explicit. No assertion that the code already runtime-checks it is made; no source/KDoc edit is required in this docs-only reconciliation.

## 3. Exact monitor meaning and inversion — questions 2–7,13–15

O_A is the exact ActiveGuidanceObservationState created as M171 val, not Activity, view, custody lock or a substitute owner. O472 defines the class; beginLaunch1677, bindPendingTrip1710, isCurrentPendingLaunch1720, failPendingLaunch1761 and onLifecycleDiscontinuity1861 are instance members with preceding @Synchronized. The relevant lock is the JVM monitor of that exact O_A.

Official read-only language references:
- [Java17 Thread.holdsLock](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html#holdsLock(java.lang.Object)): tests current-thread ownership of the supplied object's monitor; null is invalid.
- [Kotlin JVM Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/): synchronized instance members use their receiver's monitor.

This is not coroutine Mutex, ReentrantLock, “any thread owns O”, or Android main-lane detection. Checking a non-null Any original owner works on JVM. SDK/Android-free code can use Thread.holdsLock, but the API alone certifies neither lane nor callback semantics.

Source-derived dangerous schedule (not executed):
1. T1 holds O_A.
2. T2 acquires H monitor and enters a legitimate exact O synchronized mutation, blocking on O_A.
3. T1 calls an H operation while still holding O_A and blocks on H.
4. T1 waits for T2 and T2 waits for T1: O→H / H→O deadlock.

Same-thread monitor reentrancy cannot break this two-thread cycle. Even markActive, which has no owner callback itself, can be T1's H acquisition while T2 is clearing under H. Therefore the no-inherited-O rule includes markActive and completion, and read-only H acquisitions also follow the same caller lock discipline.

Current H enforcement of an O-held rejection: **NO**. F enforcement: **NO**. H checks receiver/host/owner identity, phase, claims and poison under its monitor; none tests current-thread ownership of O. F checks exact token/weak identities, not inherited monitor/lane. D279's invalid-caller example remains source-possible outside supported use.

Supported production adapter domain: exact fixed O/custody, original serialized main lane, no inherited O monitor, no H/custody reentry from clear, and short synchronous typed O operation only. Same-module arbitrary misuse, reflection and malicious callbacks are not an authenticated security domain of these dormant classes. Fail-closed integration still requires real caller checks; documentation alone does not activate product safety.

O-monitor check does not prove absence of SDK/UI/post/wait, future reentry or arbitrary mutation in a lambda. Exact callback body remains a source-reviewed trusted seam. Real main-lane validation belongs to the Android adapter (actual original lane), not a fake JVM thread marker or Boolean authority.

## 4. Facade method classification — questions 4–5,19

| F method | H entry | Future adapter gate |
| --- | --- | --- |
| clearForStart68 / clearForPause71 / clearForStop74 | Shared clearInactive63 → markInactive65 | Required before invoking facade, before pending revocation/local lock |
| prepareResume81 | markInactive84, after publishing pending token | Required before invoking facade, so rejection publishes no token |
| completeResume98 | markActive109, after exact token consumption and weak checks | Required before invoking facade; markActive INCLUDED despite no callback |
| destroy123 | invalidate125 after token revocation | Required before invoking facade |
| abandonResume116 | Local token lock only, no H | Not an H-transition under item22; still no callback reentry/invalid-lane escape hatch |
| revokePending52 / token belongsTo/issue | Pure local token operation, no H | Not separate H transitions or new authority |
| attachOriginal44 / constructor15 | One new generation attachment, not existing H-monitor transition | Existing post-super original-lane/write-once creation contract retained |

No new O getter is needed. MainActivity already owns exact val O_A; future adapter checks that same object which it originally supplied to custody. No ownerRef exposure, latest-owner resolver or replacement identity.

## 5. Current MainActivity caller precedent — questions 8,18

**15 Thread.holdsLock expressions, 13 associated direct dormant H call sites.** Counts are static expressions/sites, not runtime calls. All belong to dormant app integration helpers, not F or H. Exact inventory:

| Current check line(s) | Protected H call / local boundary | Successful-path seam finding |
| --- | --- | --- |
| 272 observation | attachmentFresh → effectAtDelivery274 | Direct, field arguments only; comment273 explicitly says no external seam |
| 593 o | prepare/begin → beginLaunch598 | Only passing branch to H; failure closes/retire and returns |
| 618 o | post-begin effect619 | Direct |
| 712 exactO | cleanup debt → fail730 | Not adjacent: weak A reads/identity validation, local custody lock721–724 and local variables. Lock released before H; no external hook or O acquisition on successful path |
| 839 o | route/trip acceptance effect842 | Direct |
| 851 o | route/trip acceptance bind855 | try entry and field arguments only |
| 867 o | post-bind effect870 | Direct; later O predicate872 is after H call returns |
| 1070 o /1073 o | final freshness effect1071 / checkBoundTrip1074 | Each H call gets its own direct check |
| 1085 o /1088 o | post-parent final freshness effect1086 / checkBoundTrip1089 | Each direct; external parent getter1082 precedes these fresh checks |
| 1117 x.o | acceptedFresh entry/local validation | General prefilter, not alone an immediate H-call proof |
| 1132 x.o /1135 x.o | acceptedFresh.host effect1133 / checkBoundTrip1136 | Short-circuit direct checks immediately before each call |
| 1239 o | final pair/producer publication | General local prefilter; not itself an H call. Later acceptedFresh.host checks protect H calls |

The13 H sites comprise effectAtDelivery7 (274/619/842/870/1071/1086/1133), beginLaunch1(598), fail1(730), bind1(855), checkBoundTrip3(1074/1089/1136). This list excludes raw O.beginLaunch4489 and unrelated gate.fail calls. No new lifecycle-custody product call is present.

On rejecting branches, some helpers call retire(); that is not proof of “no local bookkeeping.” The cleanup path itself checks exactO at712 before any H.fail and reports PENDING_MONITOR. This audit uses the passing check→H paths as lock-boundary precedent, not as a general certification of all cleanup behavior.

The monitor predicate concerns the current thread. In the inspected contiguous path no code acquires O or invokes an external/reentrant seam before H, so it cannot become O-held through another thread's action. Other threads may acquire O; that does not change current-thread holdsLock, and H may still wait for ordinary O work. This reasoning establishes the relevant no-inherited-O fact, not global absence of every deadlock or future external effect. If future refactoring inserts a callback/post/suspension/O acquisition, revalidate at the actual entry point. A prior false check is not a transferable permit.

These checks are **integration-caller precedent**, not evidence for an unimplemented facade-local guard. M235's lane predicate is a distinct Android boundary; O-monitor rejection is not substituted for it.

## 6. Alternatives and selected responsibility — questions 9–12,16–23

| Option | Assessment | Decision |
| --- | --- | --- |
| A downstream caller enforcement | Fits D156–D160 trusted H and D277 §8. Adapter already has exact O and Android lane; no core API/state duplication. Risk: omitted check or later seam; explicit review/test gate at all six entry methods required. | SELECTED |
| B facade runtime guard | JVM-feasible with Any. Must resolve owner and reject before any local pending mutation/lock and H acquisition; null owner cannot be passed to holdsLock. Does not prove main lane or callback purity. Adds a defensive API promise beyond frozen core scope. | Not required for bounded closure |
| C H core guard | Central enforcement could strengthen all H entry checks, including read-only acquisitions, but changes established global semantics and tests. Current clear/active paths resolve owner under H; checking there is too late to prevent O→H acquisition. A pre-monitor design would require careful weak-reference/publication/result handling. | Not justified by history or current caller precedent |
| D separate SDK-free gate | Stateless predicate could test O monitor but not actual Android lane. New token/cache/thread registry would fabricate authority or duplicate state; a one-line caller check already serves the purpose. | Unnecessary; reject new gate/core |

Option B result problem: clear methods return H.Result<Unit>, preparation/completion also use H.Refusal, and H.Refusal has no INVALID_CALLING_CONTEXT. MUTATION_FAILED would falsely imply attempted owner work; CLEANUP_UNKNOWN/WRONG_OWNER would misstate the cause. A dedicated facade wrapper could describe refusal without changing H, but changes several APIs; an exception creates a new exception contract; adding an H enum changes central semantics. None is needed for selected Option A. Missing-owner behavior would also need preservation rather than a null-as-safe shortcut. No alternative API is implemented/frozen as a repair.

For B, a deterministic JVM test could prepare normal state, enter synchronized(owner), call each candidate guarded method and assert no H/pending/clear change. Complete would prepare outside O then attempt completion inside O and assert no activation. No reflection backdoor is needed. These are counterfactual repair tests only; they are **not** required facade tests under the selected contract and were not written or run.

For C, caller/facade boundaries have not been shown insufficient in the supported domain; centrality alone is not evidence. No H repair selected.

Option A safety relies on explicit actual invocation placement, not a comment or disabled JVM assert. Runtime product branch/check must execute in production. Any external step before actual custody entry requires fresh checks afterward. On rejection, adapter must not claim lifecycle clear/invalidation/activation completed, invoke direct O fallback, issue readiness, or complete a rejected resume later. H may remain in its previous state because H transition0 is the required result; this is **not** proof that an invalid event safely performed teardown. Legitimate lifecycle placement must ensure the gate's preconditions and correct framework handling; supported product launch/effect paths cannot accept a rejected invocation as readiness. Invalid-context recovery is not invented here.

## 7. Future evidence gate, not executed

The reclassified item22 remains OPEN at integration until all of these are demonstrated at the real caller:

1. Exact original O_A/custody association: checks use the Activity's fixed O, not a foreign object or custody owner getter. Missing original association refuses before custody invocation.
2. Six method-entry matrix: clearForStart, clearForPause, clearForStop, prepareResume, completeResume, destroy. Under synchronized(exact O), route through the future adapter and verify custody H-transition invocation0, H transition0, clear callback0 and direct O fallback0. Assert truthful unchanged H diagnostics, not invented INACTIVE/receipt.
3. Prepare a resume outside O, then attempt completion through the adapter while O-held: no custody complete call/token consumption/activation, and adapter does not later treat that rejected invocation as completed. Token abandonment, when needed, remains exact and occurs under valid calling discipline; no bare activate fallback.
4. Valid original lane/no O monitor permits the one intended custody invocation. Both first and resumed generations retain existing poison/token semantics; no duplicate clear.
5. Actual Android lane rejection is separately verified at the Android boundary. JVM fake lane decisions may test control flow only; cannot certify Looper reality. No stored thread ID or Boolean grants authority.
6. Static call-site inventory proves no bypass and contiguous check→call, no SDK/UI/post/suspend/owner-acquisition seam. Include completion/markActive; read-only H use also obeys lock order.
7. Callback source remains exact typed O lifecycle mutation only. No arbitrary callback-purity or hostile-module security claim. No fake test that directly calls the unchanged facade under O and expects runtime rejection.

These are future requirements, not a new test execution or implementation task in D280. The only correction to D277's evidence matrix is item22's responsibility; D279's limits for the other21 obligations remain preserved.

## 8. Closure, product state and next prerequisite

D278 **CLOSED bounded** now: fixed original context/H custody, weak host/O retention, exact resume identity and H lifecycle delegation under explicit supported-caller preconditions. **Source repair needed NO.** Current facade/H still runtime-enforce inherited-O rejection NO; main-lane proof NO; arbitrary callback purity proof NO. Future integration gate not closed.

Product counts from D279's complete47-source inventory, preserved by verified docs-only compare; targeted current M scan confirms context/custody/issuer/enterInit refs absent and raw start counts unchanged:
- ProcessContext product0; ActivityHostCustody product0; H lifecycle product0; startup issuer0; enterInit0.
- Direct raw delegates6; legacy INIT/NEW1/1; direct startWithTrip/startWithoutTrip0/0.
- Production activation ready NO; real-call authorization NO; no current runtime behavior change.

D274 §3 requires canonical L admission/publication before V commit under exact H+L. D277 §2 records post-super H custody before SDK initialization; §6 explicitly leaves SDK init/reinit placement unresolved. Current source chronology recorded by those audits is SDK init admission M2428 → success/O reinit2448–2449 → view attachment2450/2458 onward, still without canonical L product integration. D278 closes the H custody core; D277 already fixes H lifecycle placement, now with this explicit caller gate. Thus the earliest remaining **placement** prerequisite is canonical process L initialization/reinitialization and original-A completion placement, before per-Activity V physical attachment binding. Existing dormant L/settlement cores are not reopened. Selecting this order does not begin the L audit or authorize wiring.

Preserved: D275/D272/D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO. Strict one-escape insufficient for final V1. D274 atomic activation boundary remains mandatory.

## 9. Documentation and exactly one successor

Only this new audit plus newest authoritative prefixes in CURRENT_HANDOFF, TEST_STATUS and FUEL_CONTRACT are changed. D277/D278/D279 historical text remains byte-preserved. Source/test/Gradle/Manifest/workflow changes0. Tests/build/CI run or rerun/vendor/native/provider/device/emulator execution0. Documentation uses [skip ci]; exact commit/main verified in final response.

Exactly one NEXT EXACT TASK:

**GPT-6 Astra / Medium — CANONICAL PROCESS-CONTEXT SDK LINEAGE / ORIGINAL-A INITIALIZATION AND REINITIALIZATION PLACEMENT PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY**

Narrow placement of the existing canonical L holder and exact init/reinit request/completion custody in the original-A chronology; preserve process-L publication versus Activity-effect separation. Design/evidence only, no L core redesign, V implementation, H/product/issuer wiring, C.prepare/delegates/INIT/NEW activation or broad historical re-audit. Do not start it here. STOP.
