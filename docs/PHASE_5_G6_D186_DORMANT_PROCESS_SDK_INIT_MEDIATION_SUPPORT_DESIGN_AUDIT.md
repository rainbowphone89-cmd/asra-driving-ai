# D-186 — Dormant process SDK init mediation support design audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict and first gate

**Verdict B. Concrete mediation-support prerequisite YES: the ordinary healthy-lineage-or-admit decision is not atomic in the current holder API.** The exact supplied success-between-read-and-admit schedule is reachable. Select the smaller **atomic SDK-lineage current-or-admit holder API design/evidence audit**. Do not authorize mediation-support implementation or continue a full mediator design around the unsafe composition.

**No new D180 holder or D184 settlement defect within their accepted contracts.** admitInit intentionally supports invalidation/reinit; settlement correctly publishes an exact accepted result. Their composition cannot treat an earlier null snapshot as permission for ordinary admission. D182 §4's logical fast-path requirement remains; its separate-call sketch needs a missing atomic boundary. D185's reducer verdict and D182 §5 closure remain valid.

First remote main matched `0ad78337b24b8e3527e1104f80d527dc9e024bf6`. Independently fetched commits and untruncated recursive trees verify:

`28e071824901d473a61cb8ea9ce65632b605f980 → 5d8411bc6f87670ee4f02a4096158e87e7658680 → ef340ac83be94d49c949f34660614f951713cea2 → 0ad78337b24b8e3527e1104f80d527dc9e024bf6`.

Full blob-map deltas: D184 implementation adds exactly settlement source/test; D184 closeout exactly four docs; D185 exactly its audit and the three authoritative-prefix docs. No other blobs change. No AGENTS.md in current tree. Mandatory current documents and historical contracts/source were retrieved in the requested order; their superseded next-task text remains historical. Fresh source inventory covers37 main Kotlin and30 test-source files.

Anchors at input main (source identical to exact implementation): **H**=action/LegacySdkLineageHolder.kt; **S**=action/LegacySdkInitInvocationSettlement.kt; **HT/ST**=matching tests; **M**=MainActivity.kt; **A**=KNApplication.kt under app/android/app/src/main/kotlin/com/rainbowphone89/asra/. D186 executes no test/build/CI/SDK/provider/device work and modifies no Kotlin/test.

## 2. Earliest concrete failing schedule

Initial reachable state: H has exact pending R1/current=null. Its sole settlement S1 has already recorded a normal invocation return and is RETURNED_WAITING. This is supported by S68–74 and ST423–440's worker-completion case. No duplicate custody, foreign token, reflection, forced reinit or simultaneous main-lane admissions is needed.

| Step | Ordinary ensure A, on main lane | Existing exact completion, on worker | Holder |
|---|---|---|---|
|0|—|S1 waiting for completion|PENDING R1; current null|
|1|H.currentLineage() at85 takes/releases H.lock; returns null|—|PENDING R1|
|2|Paused between calls|S1.recordCompletion(SUCCESS): S59→101→H54|Exact R1 accepted|
|3|—|H57–59 clears outstanding, sets NONE, publishes fresh L1; releases H.lock|NONE; current L1|
|4|H.admitInit() at42 takes H.lock|—|outstanding null, so admission allowed|
|5|H45 clears current, then creates/publishes R2/PENDING|—|L1 invalidated; R2 pending|
|6|Ensure receives R2 and could open a second ordinary invocation|S1's accepted success report still contains L1|matchesCurrent(L1)=false|

This violates ordinary ensure's **healthy current L → ALREADY_CURRENT, no admission/no initialize** rule. The mutation already occurs at step5 even if no subsequent SDK call runs. If the adapter acts on R2, it accidentally reinitializes rather than using the healthy interval. This is a source-permitted future composition failure, not a measured vendor incident or an existing wired product regression.

An operation-level linearizability argument is decisive: if ensure linearized before R1 success, it must return BLOCKED because R1 was pending; if it linearized after success, it must return CURRENT(L1). ADMITTED(R2) is valid at neither point. Individually synchronized H calls do not make the composite decision linearizable.

H.currentLineage is a read-only snapshot. H.admitInit checks only outstanding!=null; it intentionally does not refuse current L. H's private lock cannot be acquired by support through its public API. S has only its own monitor→H.lock edge and no support monitor/reference.

## 3. Why candidate workarounds do not close this contract

| Candidate | Exact qualification |
|---|---|
| Recheck current immediately before admit | Any finite final read can return null before worker success; success then occurs before admit. Same steps2–5 remain. |
| Recheck current after admit | admit has already cleared L1 and installed R2. current now null. matchesCurrent(L1), if caller even has L1, is false. Detection cannot undo invalidation. |
| Close R2 as no-entry failure after detecting a race | May release R2 but cannot restore L1; holder has no restore/adopt API. The forbidden invalidation already happened. No speculative rollback is a solution. |
| Main-lane-only ensure calls | Serializes competing ensures, not S worker publication. D183/D184 explicitly allow worker process completion. |
| Wrap only ensure in a support-local monitor | Worker S1 never acquires that monitor. Schedule above runs while A holds it. |
| synchronized(holder) | Locks the holder object, not its private H33 lock. No protection against H/S operations. |
| inspect diagnostics, polling or a “not initializing” flag | A snapshot is not a reservation; source exposes no atomic compare-and-admit predicate or operation bound to that diagnostic. Flags would need a new complete ownership/publication protocol; no authority follows from diagnostic shape. |
| Expose private lock / reflection | Outside supported API and not a permissible composition. |

**Do not overstate the local-lock conclusion.** A newly imposed common gate can mathematically serialize a system if *every* relevant admission and publication is guaranteed to enter that same gate. For example, private ports around all S completion/return/throw calls plus the whole ensure operation could exclude this race without editing S. That is not what an ensure-local lock proves. It requires sole holder-wide custody, one shared gate for every support instance, no preexisting unwrapped S1 and no bypassing holder writer. Current fixed-holder construction/per-invocation exclusive custody does not establish those stronger holder-wide facts; an existing accepted S1 can still publish independently. Fresh-holder-before-all-work confinement is an additional premise, not a current API guarantee.

Similarly, an algorithm combining H.inspect's atomic NONE/no-lineage observation with a lock excluding *all admissions* can use an invariant that no outstanding completion exists at that instant. It can work under that stronger closed admission domain. It does not cover independently admitted/current accepted writers and cannot be justified as “double-checking fixes it.” Neither alternative is claimed impossible in every redesigned system; neither is selected as a smaller support-local solution to the required supplied-holder schedule. Adding global gate ownership, routing all publishers, a registry or a second ledger would expand the composition contract. An atomic operation at the existing state owner covers accepted H/S publishers directly, with no extra cross-object coordination.

**Selected prerequisite YES:** one additive holder decision under its existing lock. This avoids silently strengthening D183 worker/custody premises or routing accepted process completion through host/lane checks. No new lock or registry is proposed.

## 4. Minimum conceptual holder prerequisite — not implemented or fully API-frozen

Conceptual name: **ensureLineageOrAdmit()**, with disjoint bounded outputs **CURRENT(exact L), ADMITTED(exact R), BLOCKED**. Concrete Kotlin result representation, visibility and regression matrix belong to the one selected successor. No nullable pair with contradictory L/R is intended.

| Reachable state on acquiring H.lock | Required result | Mutation |
|---|---|---|
| NONE, outstanding null, current exact L |CURRENT(L)|0; preserve exact L|
| NONE, outstanding null, current null |ADMITTED(fresh exact R)|Set outstanding R/PENDING; current stays null|
| PENDING, outstanding exact R, current null |BLOCKED|0|
| UNCERTAIN, outstanding exact R, current null |BLOCKED|0|

The decision and any issuance are one critical section under H's existing lock. It never clears a lineage published before it linearizes. In its ADMITTED branch current is already null; any explicit assignment to null is redundant, not permission to invalidate a healthy L. The existing admitInit remains the distinct invalidating primitive with unchanged semantics; ordinary ensure must not fall back to it after a BLOCKED/CURRENT result. True reinit is still separately unauthorized.

No external function/callback, SDK/Android/host work, reset, replacement holder, token adoption, “latest request,” force flag or second phase ledger. Existing exact success/failure/uncertainty and matchesCurrent remain unchanged. CURRENT returns only a snapshot; ADMITTED yields exact process custody, not vendor or host permission. Holder result R would later be encapsulated by the support Admission; it is not a reason to expose raw R to the Android adapter.

Required race proof for the future operation:
- Against success: operation first sees pending→BLOCKED; success first publishes L→CURRENT exact L. Never ADMITTED.
- Against confirmed failure: operation first sees pending→BLOCKED; failure first closes→ADMITTED may win. Two competing ordinary decisions can issue at most one new R while no intervening definitive completion occurs.
- Against uncertainty: both orders→BLOCKED (pending before, uncertain after).
- Against another fresh ordinary decision: first ADMITTED, second BLOCKED until a legitimate completion; if success intervenes, second CURRENT; if definitive failure intervenes, a later distinct admission is valid.
- Against legacy explicit admit: same-lock ordering must preserve legacy semantics and snapshots must recheck. No promise that CURRENT(L) survives a later legitimate invalidating admission.

These are prerequisite requirements, not a D186 holder implementation or a claim the missing method exists.

## 5. Mediation-support design status after the first blocker

Per the requested stop rule, **no complete implementable mediation-support API or implementation successor is approved**. The following records inherited constraints and conditional candidates so deferred items are not misreported as closed. It does not build a fake-safe mediator around the read/admit race.

| Requested surface | Conditional boundary / status |
|---|---|
| Future file/class |Candidate `action/LegacySdkInitMediationSupport.kt` / `LegacySdkInitMediationSupport`; absent today, full API deferred.|
| Fixed ownership |One supplied exact holder; future product uses D182's fixed KNApplication-owned holder. No factory/setter/replacement/latest lookup/per-call holder; isolated test holders allowed. No singleton created by support.|
| Ordinary result |Required ALREADY_CURRENT(L), ADMITTED(Admission), BLOCKED; cannot implement by currentLineage→admit. Dependent on atomic prerequisite.|
| Healthy / pending / uncertain |Healthy preserves L and calls vendor0; pending/uncertain BLOCKED/vendor0. First init and exact confirmed-failure retry only.|
| Admission shape |Prefer encapsulated exact Admission over raw R or an immediately created settlement. Raw R private; no arbitrary holder mutation exposed. Concrete construction/visibility deferred.|
| Admission phase |Candidate PRE_ENTRY→INVOCATION_OPENED or CLOSED_NO_ENTRY, never reset/reopen. Refused/exceptional close reporting must be explicit in later full design.|
| Exclusive settlement custody |Exactly one open may create one S for owned R. Raw settlement/raw R should not be offered for unrelated completion. Handle arbitration is separate from missing holder decision.|
| Construction point |After no-entry preparation, immediately before external seam. Do not construct INVOKING at initial admission if ordinary local preparation remains. Exact port/closure allocation failure boundary deferred.|
| No-entry close |Only provably PRE_ENTRY with vendor0/no callback escape: one exact completeFailure(R), terminal handle even on refusal; no L restore, C FREE or internal retry. Once opened, this route is forbidden.|
| Close/open race |One Admission monitor could serialize these local choices. Close wins: mark terminal and perform one H failure while locked, then open refuses. Open wins: transfer custody once, close refuses forever. This local feasibility does not repair fast-path admission.|
| Open result |Prefer bounded Invocation privately owning one S; exact return/refusal/exception shape deferred. No duplicate S state machine.|
| Completion surface |Prefer completion-only port exposing recordCompletion(CompletionKind), separated from caller's returned/thrown outcome surface. No KNError/string/Throwable/A reference. Final type selection deferred.|
| External seam |Actual SDK expression outside every support/Admission/S/H/core monitor; no support.invoke(lambda), delivery callback or arbitrary retirement port.|
| Catch scope |Only external expression and its synchronous minimal completion. recordReturned, UI/O/view/log/getter/post bodies must remain outside that catch.|
| Normal return |recordReturned after the vendor try/catch. Its own unexpected failure must not be relabeled SDK throw. Fatal internal failure is outside normal recovery.|
| Entered throw |Use S.recordThrown→uncertainty; no no-entry failure or reset after open. Conservative opened boundary cannot be relabeled vendor0 merely from a throw.|
| Process consumption |Surface existing bounded S.EventResult or equally narrow process report; no giant all-purpose authority enum or cached L.|
| Success L |Only actual winning success may surface exact L; fresh issuer.matchesCurrent plus separate H/V/C/E gates at later use. No UI/O/view or automatic A→B delivery.|
| Failure / waiting / uncertainty |Failure allows later independently admitted retry, never automatic/recursive ensure. Waiting keeps pending; uncertainty absorbing. No polling/timeout/reset.|
| Host loss |No A in support. Host death alone does not call failure/uncertain/cancel; exact process completion must still be allowed.|
| Active reinit / retirement |No force/replace/reinitialize flag, no no-op retireOldAuthorities callback. Real C/E/endpoint/V retirement and active reinit stay later integration.|
| Main lane |Future Android adapter enforces fresh main-lane/host/local prerequisites before decision and external entry. Pure support does not implement Looper or prove eligibility.|
| Retention |Support fixed holder/minimal local synchronization only; handles may retain exact process holder/R/S/ports. No A/Context/SDK/view/H/O/C/E/F/error/user lambda, registry, queue or history. No vendor retention bound.|

Exclusive handle custody can ensure R remains pending before open only in the trusted no-bypass path. Same-module direct holder completion can still close R; a stale handle's S then reaches HOLDER_REFUSED. This protects holder authority but **does not authorize invoking SDK using a stale handle**. A standalone matchesPending query would have its own check-to-call gap, so no extra query is selected merely for style. Future placement must prohibit direct bypass and cover stale-handle refusal semantics; this does not displace the earlier atomic-decision prerequisite.

D183's provably local unpublished-settlement abandonment exception is historical. The candidate support boundary deliberately restricts no-entry close to before open; exact construction/allocation handling is not settled by inventing a post-open rollback here. No stronger core guarantee is asserted.

## 6. Required schedules — process outcomes only, effects/host authority zero

Rows about missing support are obligations/conditional analysis, not executed evidence or a passed full API design.

| # | Schedule | Audit result / required future outcome |
|---|---|---|
|1|Two ordinary ensures from fresh state|Existing raw admit is one-winner while outstanding; full ordinary decision still needs atomic prerequisite. Future first ADMITTED, other BLOCKED unless a genuine completion intervenes.|
|2|Ensure while R pending|BLOCKED at decision; success racing between separate calls is row4's failure.|
|3|Ensure while R uncertain|BLOCKED indefinitely; no timeout/reset.|
|4|Ensure races exact S success|Current composite can wrongly ADMIT and invalidate L; earliest blocker. Future atomic result BLOCKED or CURRENT only.|
|5|Ensure races exact S failure|Before failure BLOCKED; after failure may ADMIT one new R. No auto-retry by completion.|
|6|Ensure races uncertainty|BLOCKED in either ordering.|
|7|Two no-entry closes|Conditional handle serialization: exactly one H attempt, duplicate inert. Full reporting deferred.|
|8|No-entry close races open|Conditional single phase lock: one winner only; no failure-close plus live S custody.|
|9|Two opens|One newly constructed S/Invocation only; second refuses.|
|10|Open then close|No-entry route permanently refuses.|
|11|Stale handle after independent R close|Custody bypass; exact H refuses old settlement commit, newer R preserved. This is not proof vendor entry is safe.|
|12|Vendor retains port after local owner disappears|Port may retain bounded S/holder/R, process completion remains possible; no host retention requirement.|
|13|Success then ordinary ensure|CURRENT exact L, no admission. Current sequential calls work only if no intervening publication race; atomic guarantee required.|
|14|Confirmed failure then ensure|New exact R may be admitted, no reused old R.|
|15|Uncertainty then ensure|BLOCKED.|
|16|L snapshot then later legitimate invalidation|Fresh matchesCurrent false; no delayed host permission or rollback.|

## 7. Future fake evidence status

**No implementable full mediation-support contract was closed, so the requested38 support case groups remain deferred requirements, not an implementation test plan or predicted @Test count.** Groups1–9/35 depend first on atomic decision;10–15/25–27/33/38 concern the later handle/custody protocol;16–24/28/32/34 concern later external-seam composition using unchanged S;29–31/36–37 cover later structure/authority. These groups have not been added or run.

The selected smaller audit must define deterministic evidence for:
1. Exact current L returned with zero mutation and no new R.
2. Fresh holder admits exact pending R; second operation blocked.
3. Pending and uncertainty refuse without mutation.
4. Success-before-decision returns exact L; decision-before-success blocks; no healthy L invalidation.
5. Failure-before-decision allows new exact R; decision-before-failure blocks.
6. Both uncertainty orders block.
7. Competing fresh decisions have one admission without intervening completion.
8. Prior success L remains same/current through repeated ordinary decisions.
9. Later legacy invalidating admission makes a held snapshot fail fresh matchesCurrent.
10. Existing admitInit reinit behavior, exact completion/stale/foreign/refusal and absorbing uncertainty remain unchanged.
11. Bounded result/fields, no SDK/Android/host/function/history/new-lock/reset surface.
12. If concurrency fixtures are used: both attempted and completed calls counted, results accounted, exceptions propagated, timeouts fail, workers joined/no alive; no sleep and no inference that one race ran both orders.

These are case groups only. The failing old composite can be documented with a deterministic read→publish→admit schedule without adding production hooks. Existing HT96–108 intentionally tests legacy invalidation, and ST423–451 tests worker publication and later snapshot invalidation separately. No existing ordinary ensure API/test asserts the missing composite property. Existing green CI therefore does not contradict this finding.

## 8. Fresh source state and inherited CI

Fresh source scans (37 main Kotlin/30 test-source files) confirm holder/settlement exist, mediation support absent. Holder references only in H/S; S declaration has no product caller. C/E/F references are limited to their dormant core cluster. MainActivity/KNApplication have no holder/settlement/mediation reference. H/C/E/O/F were inspected only for unchanged integration premises; none supplies H's missing admission lock.

| Surface | State |
|---|---|
| Holder type / product caller / production instance |exists /0 /0|
| Settlement type / product caller |exists /0|
| Mediation support class / product caller |0 /0|
| MainActivity holder/settlement/mediation refs |0/0/0|
| KNApplication holder/settlement/mediation refs |0/0/0|
| C/E/F product callers / HostIngress / proxy |0/0/0 /0 /0|
| Raw callbacks / Activity delegate setters |17 /6|
| INIT / NEW_DESTINATION / direct startWithTrip/startWithoutTrip |1 /1 /0/0|
| Factories |M725/761/3171 three + dormant B121 one =4|
| Ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED|
| App-wide once |OPEN / NOT ENFORCED|
| SDK idle |NOT PROVEN|
| Real-call authorization |NO|
| G6-ACTIVE / G6-EXEC |OPEN / OPEN|
| planning_dispatch / Fuel / version |false / OFF /0.5.21 code50|

M1074 Boolean guard,1092 external init,1098–1114 Activity delivery and206–282 raw lifecycle paths remain unchanged. A8–11 installs SDK with no holder/support. D166/D179/D182 atomic enablement, original-host/view/epoch mediation and retirement remain prerequisites; dormant support is not a safe live “tracking only” rollout.

Fresh @Test counts: settlement27, holder16, helper18, O24, H42, C46, E36 (C/E82); Android657, relevant612, unrelated Fuel45 (FuelInputEvidence9+FuelReachability36). FuelStationEvidenceAdmission24 remains relevant. D186 added/executed0.

**Inherited evidence, independently checked by D185, not rerun or newly claimed as D186 CI:** exact implementation `5d8411bc6f87670ee4f02a4096158e87e7658680`, [run36243745939](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36243745939), job108408962933: model479/479 PASS0FAIL; full Android unit PASS; debug PASS; artifact storage-quota FAIL; overall workflow FAILURE. No local focused run.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No SDK exactly-once, completion thread, physical drain/idle, lifecycle safety, product lineage enforcement or real-call authorization is established. No new vendor fact or vendor research is needed for the local lock/API counterexample.

## 9. Exactly one successor, documentation scope and STOP

**NEXT EXACT TASK: GPT-6 Astra / Medium — ATOMIC SDK-LINEAGE CURRENT-OR-ADMIT HOLDER API DESIGN / EVIDENCE AUDIT ONLY.**

Close only the additive operation's exact result API, shared-lock decision/linearization, interaction with unchanged invalidating admitInit and exact completion, source-preserving bounds and deterministic fake requirements. Do not design/implement the whole mediation support or wire product. This is smaller than solving holder-wide gate ownership and rerouting all publishers. A separate design is selected because concrete API/compatibility evidence has not been frozen here; no immediate holder implementation is authorized.

D186 changes exactly this audit and minimum prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. D179–D185 history, MASTER, PHASE PLAN, ASRA_DECISIONS and all source/test/workflow/version/model blobs remain unchanged. DECISIONS stays unchanged: this identifies a missing atomic composition primitive, not a new durable product architecture. Commit uses [skip ci]; exact four-file tree/content and remote main are verified after commit and reported at closeout.

No Kotlin/test/holder/settlement/support implementation, MainActivity/KNApplication, production holder, actual KNSDK wiring, HostIngress/proxy/V, C/E/H/O/F, clean issuer/FREE, ordinary/end/voice, adapter/coordinator/B, Fuel/planning/waypoint, SDK/provider/device/APK/AWS/secrets or CI rerun. The successor is selected, not started. STOP.
