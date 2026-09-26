# D-190 — Dormant process SDK init mediation support design audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict, evidence boundary and input

**Verdict A. Concrete mediation-support blocker NO within the private-custody/trusted-placement contract below.** D186 §§5–7 can now be completed using D187–D189's audited atomic holder decision and the unchanged D183–D185 settlement. The dormant support is implementable; it is not implemented or compiled by D190. No new holder primitive, matchesPending query, support-wide gate, duplicated reducer or production authority is required.

First gate matched remote main `20e730ff250318f48a137195585a505d53ffd5a2`. Fresh commit parents and untruncated recursive blob maps verify:
`cd55baf61e427766d89e4d35cbd34c57d88378ee → b6d89545596d9cdde515deaa6416dfa695049f7a → 0ebf4489ea7b6f1e1226f1f757ebb5706b6999eb → 20e730ff250318f48a137195585a505d53ffd5a2`.
D188 implementation changes exactly Holder source/test; D188 closeout exactly four docs; D189 exactly its audit and ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. All other blobs unchanged across each delta. No AGENTS.md in input tree. Mandatory documents/source read in supplied order; current source inventory covers37 main Kotlin and30 test-source files.

Source anchors at input main: **Holder**=action/LegacySdkLineageHolder.kt, **S**=action/LegacySdkInitInvocationSettlement.kt, **M**=MainActivity.kt, **A**=KNApplication.kt under app/android/app/src/main/kotlin/com/rainbowphone89/asra/. Holder67–79 is the atomic decision; Holder82–109 exact completions; Holder115–124 exact current/pending checks. S42–93 is the event reducer, S95–120 terminal exact commits. D190 defines composition, not a redesign of these bodies. Historical D186's B verdict remains correct for its earlier input; this document closes its deferred design after the atomic prerequisite.

## 2. Selected file, ownership and support operation

Future file: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitMediationSupport.kt`.
Selected class: `internal class LegacySdkInitMediationSupport(private val holder: LegacySdkLineageHolder)`.

The support has exactly one instance field: fixed Holder. No support monitor, setter, factory, holder replacement/latest lookup, current handle, registry, list, map, callback, queue or history. The future reviewed production owner is D182's exact KNApplication-owned process Holder. No production instance/field is created now. Isolated fake holders are allowed. Two support instances sharing the same Holder are correct because admission/publication serialize in Holder; a support singleton is not a correctness prerequisite. Future placement should use one reviewed instance and prohibit unrelated direct custody bypass.

`fun ensure(): EnsureResult` calls `holder.ensureLineageOrAdmit()` **exactly once**, then directly maps its disjoint result. No preliminary current/inspect read, legacy admitInit, fallback, loop, reset or hidden vendor call.

| Holder result | Support result | Meaning / side effects |
|---|---|---|
| Current(exact L) | Current(same L) | Snapshot only; no mutation/new R/Admission/S/vendor/host effect. Fresh Holder.matchesCurrent(L) is still required at later attachment/use, with independent host/local-interval gates. No lease. |
| Admitted(exact R) | Admitted(one Admission(Holder,R)) | R is immediately encapsulated, never returned to adapter. Initial Admission PRE_ENTRY. No S or vendor call yet. |
| Blocked | payload-free Blocked | Pending/uncertain both block; no token, Admission, S, vendor, retry or reason-based authority. Holder.inspect remains diagnostic only. |

After Holder returns Admitted and releases its lock, Admission/result construction is local and fixed. Exact R has not escaped, no S exists, and no legitimate other actor can complete R. Competing ordinary ensure sees pending and blocks. This allocation gap preserves custody under the selected contract. Fatal allocation failure after admission can leave R pending indefinitely; no rollback/reset/liveness promise. No user callback runs in that gap.

## 3. Exact API and construction visibility

All types below are nested **non-inner**, final except sealed result bases, effectively internal through the enclosing internal class. Results use ordinary classes, not data-class copying. Constructor-only assembly is internal and trusted, as with existing core constructors; adapter operations receive no raw R/S. Raw R/S assembly parameters are retained privately, never exported as result payloads or operational getters. Same-module construction misuse is explicitly outside the accepted path (§7), not cryptographic isolation.

| Type | Fixed representation / callable surface |
|---|---|
| EnsureResult | sealed class with private base constructor; Current internal constructor(val lineage: Holder.Lineage), Admitted internal constructor(val admission: Admission), object Blocked |
| AdmissionPhase | enum PRE_ENTRY, INVOCATION_OPENED, CLOSED_NO_ENTRY, HOLDER_REFUSED |
| CloseResult | enum CLOSED, HOLDER_REFUSED, REFUSED |
| OpenResult | sealed class with private base constructor; Opened internal constructor(val invocation: Invocation), object Refused |
| Admission | internal constructor(private val holder: Holder, private val request: Holder.InitRequest); private val monitor=Any(); private var phase=PRE_ENTRY. Methods inspect(): AdmissionPhase, closeNoEntry(): CloseResult, openInvocation(): OpenResult. |
| Invocation | internal constructor(private val settlement: S, val completionPort: CompletionPort); recordReturned(): S.EventResult, recordThrown(): S.EventResult, inspect(): S.Diagnostic |
| CompletionPort | internal constructor(private val settlement: S); success(): S.EventResult, failure(): S.EventResult |

“Holder” and “S” in this table are document abbreviations for the existing classes, not new type aliases required in source. No other instance fields. No function-taking API, raw request/requestId/token/outstanding getter, Holder getter, raw settlement getter, phase/candidate cache, error object, lineage cache or SDK method. CompletionPort goes directly to S, not through Invocation. Invocation construction is restricted to Admission.openInvocation, which supplies the **same S** to port and facade. Internal assembly constructors are not Android adapter entry points. Structural review must verify these constructor sites and no mismatched facade/port pair or unrelated handle construction.

`inspect()` returns only diagnostic phase (Admission) or unchanged S diagnostic (Invocation); no authority. A separate Duplicate close/open status is unnecessary: Refused covers all non-PRE_ENTRY operations, and inspect supplies diagnostics.

## 4. Admission state, exact no-entry close and open

Only PRE_ENTRY is undecided. INVOCATION_OPENED, CLOSED_NO_ENTRY and HOLDER_REFUSED are terminal for the close/open decision. There is no reset/reopen/automatic retry. Admission may continue physically retaining its private R after open; its terminal phase makes the no-entry method inert. Exclusive active completion custody transfers to S, not to a second Admission path.

### 4.1 closeNoEntry

Precondition: caller proves the external expression was never entered and no completion callback escaped. Local deterministic preparation failure while PRE_ENTRY qualifies. Host death alone is not that proof or a process event.

Under Admission.monitor:
1. If phase is not PRE_ENTRY, return REFUSED; **Holder call0**.
2. Set phase=HOLDER_REFUSED as terminal fallback **before** the exact Holder call.
3. Call Holder.completeFailure(private exact R) once.
4. If true, set CLOSED_NO_ENTRY and return CLOSED; otherwise retain HOLDER_REFUSED and return HOLDER_REFUSED.

CLOSED means exact failure accepted, Holder S0/NONE with no current lineage; later independently eligible ensure may admit fresh R. It encodes no retry command. HOLDER_REFUSED means no claim about actual Holder state, no fallback/adoption/markUncertain/second attempt. REFUSED means already decided. Duplicate close after any terminal outcome is inert, including after a later unrelated R is admitted. If an unexpected internal/fatal failure escapes after the fallback assignment, no normal recovery/retry is promised.

### 4.2 openInvocation

Under the **same** Admission.monitor:
1. If phase is not PRE_ENTRY, return OpenResult.Refused before constructing S.
2. Construct exactly one S(Holder,private R).
3. Construct one CompletionPort(S).
4. Construct one Invocation(S,the same port).
5. Construct OpenResult.Opened(invocation).
6. Only after all fixed local construction succeeds, assign phase=INVOCATION_OPENED.
7. Return that preconstructed Opened; monitor releases before caller receives it.

S construction stores fixed references/default state and acquires no S/Holder lock or external callback. Other constructors only retain fixed references. There is no ordinary user-provided/fallible work between selection and publication, no partially published object and no Holder query/call. The phase assignment is the open decision point. Allocation/VM/resource failure has no normal liveness/retry/reset contract; no transactional OOM machinery. Phase-last avoids claiming a published facade before construction completes; it is not an exception-recovery API.

Two open calls: one Opened and one Refused, exactly one published S under ordinary execution. Close/open: whichever acquires the Admission decision first wins; close selects terminal fallback plus one failure attempt and open refuses, or open publishes one S and close forever refuses. **No legitimate schedule combines exact no-entry failure closure with a live published S from the same Admission.** With fatal unreturned local allocations, count claims concern successful ordinary operations, not VM recovery.

Open creates custody only; no vendor or host work. It does not guarantee the caller invokes the vendor, nor mechanically prevent a malicious caller from invoking it twice. The future trusted adapter must enter one external expression at most once per successful Opened and report its one actual outcome. This is a placement obligation, not an SDK capability issued by the support.

## 5. Invocation/CompletionPort and unchanged settlement semantics

Select the narrow Invocation facade over returning raw S. Raw S would unnecessarily combine completion and outcome surfaces in the vendor closure and weaken reviewable custody separation. Port-only retention also avoids retaining Invocation/Admission/Support.

CompletionPort.success directly returns S.recordCompletion(SUCCESS); failure directly returns S.recordCompletion(FAILURE). Invocation.recordReturned and recordThrown directly return corresponding S methods; inspect directly delegates. No new monitor, reducer, candidate, cached result or lineage. Existing S.EventResult is returned unchanged: phase, disposition, protocolViolation and nullable exact winning lineage. COMMITTED_SUCCESS/FAILURE/UNCERTAIN are **phase** values; COMMITTED/STAGED/WAITING/HOLDER_REFUSED/etc. are dispositions, not newly invented support states.

Reference-null classification of the vendor completion error happens in the future external adapter: conceptually `error === null`, without equality override/getters. Only success/failure crosses into the port. No raw KNError, Throwable, error code/msg/toString, logging, UI or user callback enters support/S. Port work has no intentional ordinary app-error source; fatal core allocation/VM escapes remain outside recovery guarantees. No callback or action is taken from inspect.

Only a winning success event carries L; later duplicates do not reconstruct/cache it. Consumers treat even winning L as a snapshot requiring fresh currentness. S's postcommit contradictions remain diagnostic-only; support must not relabel them failure, uncertainty, retirement or retry.

## 6. Future external adapter composition — design, no live wiring

Before ensure, future adapter establishes main-lane, fresh original-host eligibility and local permission/key/preconditions. It must finish **all ordinary fallible argument/configuration/precondition preparation before open**. Preparation that happens after Admitted but before open and definitively fails uses closeNoEntry with proven vendor0/no escaped callback. There is no prepared SDK callback before custody opens. Preparation may be done earlier where practical.

Selected composition:
- Current: vendor0; later use checks exact L plus host/lane/local interval afresh.
- Blocked: vendor0; no loop/poll/retry.
- Admitted: finish PRE_ENTRY preparation; open; continue only on Opened.
- Read already-created invocation and local `port = invocation.completionPort`.
- Trivially allocate/capture a completion closure containing **port only**. It reference-classifies its parameter, calls port.success/failure and returns Unit. Capture the local port, not an expression through outer invocation. No capture of Activity, Support, Admission, O, host generation H, view or host-delivery lambda.
- Immediately enter the external SDK expression with already prepared arguments, **outside all core locks**.
- Its narrow try/catch encloses only that expression and any synchronous minimal port call caused by it. On an entered external throw, call invocation.recordThrown once in the catch, then exit that invocation path. Do not closeNoEntry/completeFailure/retry.
- After a normal external return, leave the try/catch; only then call invocation.recordReturned.
- Later process-result interpretation or separately eligible host delivery is outside that catch and all core locks. A failure of recordReturned must never be caught and relabeled as external throw.

No support.invoke(lambda) or function-taking retirement seam. No UI, runOnUiThread body, O mutation, attachment, logging/error getter or result handling in the external catch's try body or synchronous completion closure. That would let an app exception masquerade as a vendor throw. The catch classification is for an entered external expression; no recovery promise is made for fatal VM/resource failures.

**Post-open/pre-vendor gap verdict: no required ordinary recoverable operation remains.** It contains only final reference reads, trivial closure capture and immediate entry. All ordinary checks/getters/config construction are before open. Unexpected/fatal failure in this gap never grants close/reset/retry and cannot be fabricated into a proven entered outcome. A future implementation that adds ordinary fallible work here fails this design and requires review; D190 is not evidence that current MainActivity already meets it.

| Invocation schedule | Exact process result and delivery boundary |
|---|---|
| Synchronous success then normal return | Port event STAGED, Holder pending, no success delivery. After try/catch, recordReturned commits success/exact L; only then separate host attempt may be considered. |
| Normal return then asynchronous success | recordReturned WAITING/RETURNED_WAITING; later worker port commits success independently of host. No immediate host delivery is required for process correctness. |
| Synchronous failure then normal return | Port event STAGED, no early retry; recordReturned commits failure. Later independent ensure may admit; no automatic retry. |
| Staged success/failure then entered throw | recordThrown commits uncertainty, not the candidate; no success/failure delivery or retry. |
| Normal return with no completion | Admission remains INVOCATION_OPENED, S RETURNED_WAITING, Holder pending. No timeout, polling, synthetic failure or retry. Later exact port may complete. |
| Conflicting pre-return completions | Existing S stages conflict; normal return commits uncertainty. No support reinterpretation. |
| Late duplicate/contradiction | Existing S policy unchanged; no rollback of a committed result. |

**Process/host separation:** host death alone invokes no support operation, close, thrown report, failure or uncertainty. Never guard process completion/returned/thrown reporting with a host-current predicate. Stale host can reject only later delivery; process S may still publish L.

D183 §7 already selects a completion closure with no UI/O/logging/user delivery callback, even after the port call returns. D190 preserves it: the minimal vendor callback ignores the returned bounded event after recording it, and later independently scheduled eligible ensure can observe current L (D182 §7). No automatic A→B notification or async host-delivery liveness promise is added. A future independently reviewed notification, if introduced outside this closure/catch, may only request untrusted main-lane delivery **after** a process event returns, with fresh original-host/current-L/local interval checks. It cannot gate process settlement or add a support callback/registry. Synchronous recordReturned events can be consumed by the adapter after the catch under the same delivery checks. This is sufficient for dormant support and avoids sneaking host state into the port.

D183's historical provably local unpublished-S abandonment exception does not broaden this support: close is strictly PRE_ENTRY **before** open, with no post-open abandonment API.

## 7. Private custody, stale handles and race proof

**Supported stale-before-open verdict NO**, except the Admission's own serialized close path. Holder67–79 admits exact R once; the mapping passes it only to Admission. No S exists until open, and no operational result/getter reveals R. Other ordinary ensures and legacy admitInit see outstanding R and cannot mutate/replace it. Exact completions require reference identity and pending state (Holder123–124); a fabricated/foreign token does not substitute. Only close or open can advance normal custody and their one monitor arbitrates. No legitimate independent actor can stale the R before open.

**matchesPending prerequisite NO.** No supported-path need exists; a standalone query would itself have a check-to-call gap and would not authorize external entry.

Kotlin same-module callers can deliberately retain a raw Holder result, directly complete R or construct extra handles/S using trusted constructors. This is a custody/placement violation, not cryptographic isolation. Required future source scan: product atomic caller only reviewed support; direct Holder completion callers only reviewed support/S; Admission construction only support.ensure; Invocation/CompletionPort/S construction for support-owned R only reviewed open; no raw-R escape or unrelated bypass. Existing input has no product caller, so no current concrete violating caller is found.

Defensive stale behavior is still defined: externally closed R before close → terminal HOLDER_REFUSED; externally closed R before open → open may still succeed because it deliberately performs no Holder check; later S exact commit → HOLDER_REFUSED without changing newer R. **This protects Holder state, not vendor invocation safety under bypass.** Trusted placement remains required. No open HolderRefused result is needed; open returns only Opened/Refused.

| Competing operations | Linearized outcome |
|---|---|
| Two supports, fresh shared Holder, no intervening completion | One Admitted, one Blocked; no double R, no support-wide lock. |
| close / ensure | Ensure before exact failure sees pending→Blocked; successful failure before ensure permits fresh Admitted R2. If another ensure wins first, remaining ensures block. No auto-retry. |
| open / ensure | Open does not modify Holder pending; ensure Blocked. A later genuine S completion may independently change this result. |
| S success / ensure | Ensure first Blocked; success first Current(exact L). Never Admitted absent a distinct later invalidation/failure interval. |
| S confirmed failure / ensure | Ensure first Blocked; failure first permits fresh Admitted. Old port cannot complete new R. |
| uncertainty / ensure | Pending before, uncertain after: Blocked in both orders, absorbing for Holder lifetime. |
| Current snapshot / later legacy invalidation | Snapshot can become stale; fresh matchesCurrent refuses. Ordinary support never invokes legacy invalidation itself. |

No active reinit/force/replacement/reinitialize flag or retireOldAuthorities callback. Confirmed-failure first-init retry is distinct from active-lineage retirement. D182 §8 remains binding: actual C/E/endpoints/V retirement and complete relevant lifecycle/view/start/delegate mediation precede production enablement. No no-op retirement or UNKNOWN_BASELINE→FREE promotion.

## 8. Complete lock and retention graphs

| Entry | Locks / edge |
|---|---|
| support.ensure | Holder.lock only during atomic decision; mapping/Admission allocation after it releases |
| Admission.inspect | Admission.monitor only |
| Admission.closeNoEntry | Admission.monitor → Holder.lock |
| Admission.openInvocation | Admission.monitor only; fixed S/port/facade/result construction acquires no S or Holder lock |
| Invocation outcome/inspect; port completion | Direct S delegation; S.monitor, then Holder.lock only for existing exact commit; no facade/port monitor |
| External expression and host effect | No support/Admission/S/Holder/host-generation H/C/E/O/F lock held; future caller placement must establish this |

No Holder→Admission, Holder→S, S→Admission or Admission→S.monitor edge; no cycle. Constructing S under Admission.monitor is not acquiring S.monitor. Source call graph plus bounded constructors prove the core portion; a reentrant fake alone cannot prove every private monitor is absent. Future adapter must not wrap open-and-vendor in an unrelated core/host lock.

Retention, with arrows indicating direct references:
- Support → fixed Holder only.
- Admission → fixed Holder, private exact R, private monitor, small phase; no outer Support.
- Invocation → private S and immutable CompletionPort; no Admission.
- CompletionPort → private S directly; no Invocation/back-edge.
- S → fixed Holder/R, monitor, phase/candidate; no cached L.
- Holder → its lock, at most one outstanding R/current L and request phase; tokens → owning Holder.
- Ephemeral result wrappers → their one L/Admission/Invocation payload as applicable. Winning EventResult may carry L; not retained in support/S.

No Activity/Context/SDK object/view/O/host-generation H/C/E/F/raw error/Throwable/host callback. No reverse process registry, global list, history or queue. Constant-size per support/handle/core, not a claim of globally bounded vendor retention: vendor can retain old port closures. Old ports retain only process graph and obey S's terminal policy.

## 9. Future deterministic fake matrix — case groups, not tests run

No predicted @Test count. Use real unchanged Holder/S and test-only external fake vendors/adapter composition. Do not add production injection hooks, function-taking SDK API, overridable reducer, private-lock getter or counter fields merely to measure construction. Where exact zero calls/one S cannot be observed through API, combine source branch/construction proof with resulting-state and one-winner assertions; do not claim a runtime spy was used.

| Case | Required evidence |
|---|---|
| T1 | Fresh support.ensure → Admitted(Admission), exact Holder pending. |
| T2 | Second ensure while R pending → Blocked. |
| T3 | Healthy Holder → Current exact same L, no Admission. |
| T4 | Uncertain Holder → Blocked. |
| T5 | Confirmed failure then independently eligible ensure → fresh R admission. |
| T6 | Success vs support.ensure: deterministic before/after plus actual race; only Blocked/Current, never Admitted. |
| T7 | Two support instances sharing fresh Holder → one Admitted, one Blocked. |
| T8 | Current snapshot invalidated later through explicit legacy fixture → fresh matchesCurrent false. |
| T9 | Initial Admission.inspect = PRE_ENTRY. |
| T10 | closeNoEntry accepted → CLOSED, CLOSED_NO_ENTRY, Holder S0; no S constructed. |
| T11 | Duplicate close REFUSED, Holder call0 by source; newer R unaffected. |
| T12 | Deliberately stale/bypassed close → HOLDER_REFUSED terminal, no fallback. |
| T13 | open → Opened, INVOCATION_OPENED, one Invocation. |
| T14 | Second open Refused before S construction. |
| T15 | Open then close → REFUSED, pending/settlement custody intact. |
| T16 | Close then open → Refused, no S. |
| T17 | Actual close/open race exactly one winner; deterministic close-first/open-first companion cases. |
| T18 | Two-open race one Opened/one Refused, one S by result plus construction proof. |
| T19 | Ensure while Admission PRE_ENTRY → Blocked, including concurrent schedule. |
| T20 | Ensure after no-entry close may admit fresh R; close itself never retries. |
| T21 | Invocation/port refer to same one S; source field/construction proof plus shared-event behavior. |
| T22 | Port success before return → STAGED, Holder still pending. |
| T23 | Port failure before return → STAGED, Holder still pending. |
| T24 | recordReturned after success → committed exact current L. |
| T25 | recordReturned after failure → committed failure/S0. |
| T26 | recordThrown after staged completion → uncertainty, no L/retry. |
| T27 | External fake returns without callback → WAITING, pending. |
| T28 | Later worker port completion after return commits process result. |
| T29 | Synchronous-success fake: STAGED inside external expression, COMMITTED_SUCCESS only after returned report. |
| T30 | Synchronous-failure fake: no early retry; COMMITTED_FAILURE after returned report. |
| T31 | Completion-then-throw fake commits uncertainty, no success/failure delivery. |
| T32 | External fake outside core locks: source call graph/bounded structure plus reentrant schedules; no lock exposure and no dynamic-only claim. |
| T33 | External fake throw → recordThrown exactly once, no returned/close path. |
| T34 | Test-only composition fixture injects returned-report failure outside external try; it is not relabeled external throw. No production report hook/S subclass; source placement is part of proof. |
| T35 | Local preparation failure before open → closeNoEntry, vendor0, S0. |
| T36 | After open no-entry close is refused even before fake vendor entry. |
| T37 | Host-death fixture changes no process state; later exact completion still accepted. |
| T38 | Rejecting host-delivery fixture does not suppress process settlement; delivery is later/separate. |
| T39 | Completion closure captures local port only, not Activity/O/view/host H/Invocation or delivery closure; fixture/source proof, not production GC proof. |
| T40 | Support results/Admission operations expose no raw R; trusted assembly constructor inputs are not output/getter leaks. |
| T41 | Facade exposes no raw S; only bounded S.EventResult/Diagnostic. |
| T42 | Fields SDK/Android/host-free and exactly bounded as §8. |
| T43 | No accumulating registry/history/queue/current-handle cache. |
| T44 | No production function-taking invocation API; functions allowed only in test fixtures. |
| T45 | No force-reinit/legacy admit surface or retirement callback. |
| T46 | Current path vendor0, preserves L. |
| T47 | Blocked path vendor0, preserves pending/uncertain state. |
| T48 | Deliberate stale/bypassed R → S HOLDER_REFUSED, newer R preserved; no vendor-safety claim. |
| T49 | Failure does not auto-ensure/retry. |
| T50 | Uncertainty absorbing; repeated ensure blocked. |
| T51 | Multiple late port/outcome events preserve D183 S policy, including diagnostic-only contradictions. |
| T52 | All concurrency harness accounting below; no sleep. |

For T12/T48, a test may deliberately obtain a known isolated raw R and use the ordinary internal assembly constructor, then complete R directly to model unsupported bypass. This is explicit misuse evidence, not a test-only production API or permitted adapter path. It must not require exposing Admission.request or mutating private fields.

Harness: CountDownLatch/barrier; count attempted and completed operations; non-null per-worker result slots; propagate worker Throwable; fail timeout; bounded joins; assert no worker alive; no sleep. Account every result/failure, not just winner counters. Pair actual races with deterministic orders: one uncontrolled race is not evidence both orders ran. T32 combines static lock proof and reentrant schedules; T34 tests the external composition rule, not a claim that ordinary S.recordReturned intentionally throws.

## 10. Fresh product scan and inherited implementation evidence

Input scans cover all37 main and30 test-source Kotlin files. Holder type exists and atomic method declaration at67 is its only main-source occurrence; Holder references confined to Holder/S. S appears only at its own declaration; support name absent. C/E/F references remain confined to their dormant core cluster, no product caller. No HostIngress/proxy source implementation. MainActivity/KNApplication have no Holder/atomic/S/support reference.

| Product surface | Input and D190 outcome |
|---|---|
| Holder type / atomic API | exists / exists |
| Atomic product caller / production Holder instance | 0 / 0 |
| Settlement type / product caller | exists / 0 |
| Mediation support class / caller | 0 / 0 |
| M and A Holder/atomic/S/support refs | 0 each |
| C/E/F product callers; HostIngress/proxy | 0/0/0; 0/0 |
| Raw callbacks / setters | 17 / 6 |
| INIT / NEW; direct startUpdateLocation/startGuidance | 1 / 1; 0 / 0 |
| Factory expressions | M3 + dormant B1 =4 |
| Ownership / no-reuse | UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once / SDK idle | OPEN / NOT ENFORCED; NOT PROVEN |
| Real-call authorization | NO |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch / Fuel / version | false / OFF / 0.5.21 code50 |

Anchors: M725/761/3171 and BOnlyRealFactoryBridge121 factories; M1074 Boolean guard,1092 init,1098 completion,1099 UI posting,1112 sdkInitialized,1113 O notification,1114 attachment; M1122 view NEW; setters3227–3232; view wrapper starts3255/3261; callbacks3291–3456. M187–280 lifecycle includes init from onCreate199 before future host-generation activation, with other init calls1156/1192. A only installs SDK and handles termination; no process Holder/support field. This design does not bless the current raw callback, Boolean, onCreate placement or view/start wrappers. Direct-start counts do not mean no SDK effects.

Static @Test counts: Holder27, settlement27, helper18, O24, host H42, C46, E36, C/E82; Android668, current relevant623, unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36). These are source annotation counts, not D190 execution results.

Inherited implementation head `b6d89545596d9cdde515deaa6416dfa695049f7a`; D189 independently verified run36257096548/job108445830491: model479/479 PASS,0 FAIL; Android full unit PASS; debug build PASS; artifact upload FAIL due storage quota; overall workflow FAILURE. D190 does not rerun or claim a new focused run/build/CI. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** This inherited statement is not compile/test evidence for the absent mediation support.

## 11. Scope, one successor and STOP

D190 changes exactly this new audit and new authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. Existing text and D179–D189 historical docs remain unchanged. MASTER/PHASE PLAN/DECISIONS unchanged; this concretizes accepted process composition, with no new product architecture/activation decision.

**Exactly one NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT PROCESS SDK INIT MEDIATION SUPPORT IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Implement only the dormant support contract and corresponding fake evidence in that separate future task. Holder/S remain unchanged. No live KNApplication field, MainActivity migration, KNSDK adapter, sdkInitialized replacement, raw callback/lifecycle migration, HostIngress/proxy/V, clean issuer/FREE, active reinit, C/E/H/O/F, adapter/coordinator/B, planning/Fuel, SDK/provider/device/APK, current/synthetic S, AWS/secrets or quota work is approved. D182 §8 remains authoritative. No test/build/CI rerun in D190. Documentation commit uses [skip ci]; remote main and exact four-document scope are reverified at closeout. Selected successor is not started. STOP.
