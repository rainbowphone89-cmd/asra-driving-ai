# D-184 — Dormant SDK init invocation/completion settlement core provenance

Date: 2026-09-26 KST. GPT-6 Sol / Medium. One bounded implementation slice.

## Result and exact scope

**Implementation PASS bounded by source, tests and exact-head CI unit/compile evidence; overall workflow FAILURE due artifact storage quota.** First remote main matched `28e071824901d473a61cb8ea9ce65632b605f980`. The reviewed ancestry `2edfb2e10464d7c47aff025b0ddd290fd89c985e → 288d0b1e164ef1d9af41aef147db7713ad032c2b → 7fbc8987c83dfacd7cf48d6c35af7cf8765445f9 → 0a93da33475b8b8554dd821d68a533da201e85bc → 28e071824901d473a61cb8ea9ce65632b605f980` was read from GitHub commits and untruncated trees. D183 changed exactly its audit and three authoritative docs. No AGENTS.md in the current tree.

Exact implementation commit: `5d8411bc6f87670ee4f02a4096158e87e7658680`, parent D183. Exact tree diff adds only:

- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkInitInvocationSettlement.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkInitInvocationSettlementTest.kt`

GitHub exact-ref content comparison confirms both files; all existing source/test/docs/workflow/model/version blobs are unchanged, including LegacySdkLineageHolder.kt. No production holder instance or SDK invocation has been wired. The new class remains dormant support only.

The contract implemented is D183 §§3–8. This is process API-result settlement, not host/view/guidance authority, process clean issuance, physical SDK idle or product G6 enablement. D183's late contradictory callback policy is bounded diagnostic only.

## Core state and exact API

Internal class `LegacySdkInitInvocationSettlement(holder, request)` fixes one issuing LegacySdkLineageHolder and one exact admitted InitRequest. Construction stores references and begins INVOKING/NONE, with zero holder mutation. One trusted future caller must grant one settlement exclusive completion custody for this invocation; the constructor itself does not prove pending status or prevent another wrongly constructed settlement. A foreign/fabricated token cannot pass the holder's exact pending predicate.

| API | Scope |
|---|---|
| `recordCompletion(CompletionKind)` | SUCCESS/FAILURE only; stage if INVOKING or commit once if RETURNED_WAITING |
| `recordReturned()` | Normal-return report; commits a staged result or waits with no completion |
| `recordThrown()` | Ambiguous external escape report; commits uncertainty while unsettled |
| `inspect()` | Immutable phase/candidate diagnostic; grants no authority |

Phases: INVOKING, RETURNED_WAITING, COMMITTED_SUCCESS, COMMITTED_FAILURE, COMMITTED_UNCERTAIN, HOLDER_REFUSED. Candidate: NONE, SUCCESS, FAILURE, CONFLICT. Each terminal path clears candidate. EventResult has phase, bounded disposition STAGED/WAITING/COMMITTED/HOLDER_REFUSED/DUPLICATE/CONTRADICTION/IGNORED, protocolViolation Boolean and optional exact Lineage. The sole nonnull Lineage is returned by the event that actually wins holder.completeSuccess(exact R); no cached L on late reports. No scalar/request lookup or Lineage→settlement link.

INVOKING success/failure completion stages without holder call; identical pre-return candidate is DUPLICATE with no violation; opposite candidate becomes absorbing CONFLICT. Return with NONE waits, SUCCESS/FAILURE commits its exact matching holder method, CONFLICT commits markUncertain with violation=true. Throw from INVOKING discards every candidate and commits uncertainty, with violation=true only for an already conflicting candidate. RETURNED_WAITING first completion commits success/failure; second return is inert duplicate; subsequent thrown report is invalid caller sequence and conservatively commits uncertainty with violation=true. Terminal same result is inert duplicate, opposite result diagnostic contradiction, uncertain/refused ignores later completion/outcome events. No reset, timeout, cancellation or recovered retry API.

## Lock and holder-refusal proof

A private monitor surrounds each event's local state decision and the **entire exact holder call**. The only nesting is settlement monitor→unchanged holder lock. The holder's completeSuccess/completeFailure/markUncertain implementations are fixed short synchronized predicates/writes and no external callbacks, Android/SDK/host effects or reverse reference to settlement. No COMMITTING window exists. A callback waiting to enter the settlement cannot change a chosen result after holder commit selection but before the process result publication.

Before any holder call, the settlement publishes an internal terminal HOLDER_REFUSED fallback and clears candidate. This is hidden until the monitor releases. Null/false holder return leaves that terminal result, with no second completion attempt, adoption, new request or inferred holder state. Accepted result replaces fallback with corresponding COMMITTED phase. Unexpected fatal JVM/resource exception is not a recoverable transaction and no rollback/catch/retry API was introduced.

An independent holder reader may see its committed L/failure/uncertainty just before the outer settlement monitor releases. That is valid: the selection is fixed, and no competing settlement event can change it. Neither API promises an atomic joint snapshot of the two objects. Lock acquisition can contend; no lock-free claim.

No SDK/Android, KNError/Throwable, Activity/Context, O/H/C/E/F, function-taking API, logging, IO, post, wait, sleep, execution lambda or user callback in this core or under either monitor. Direct completion closure in future wiring is required to classify nullness then call recordCompletion; that wiring is absent.

## Schedule and test evidence

27 new source `@Test` methods cover D183's 30 **case groups**, with grouped variants and separate actual worker races. Mapping below is assertions/stimulus inspection, not a claim of 30 separate methods. T references are design case groups.

| D183 group | New test stimulus and assertion |
|---|---|
| T1–T3 | Fresh constructor INVOKING/NONE and holder PENDING; staged SUCCESS/FAILURE leave holder pending and overlap denied |
| T4–T5 | Normal-return commit produces exact holder L or closes confirmed failure only then permits new admission |
| T6–T8 | Success-then-throw, failure-then-throw, throw-first all produce absorbing UNCERTAIN; late completions ignored |
| T9–T11 | Return without callback stays RETURNED_WAITING/PENDING; return-first SUCCESS/FAILURE commits on first callback |
| T12 | Actual two-thread callback/return race with SUCCESS and FAILURE variants; both methods execute and one report commits |
| T13 | Actual two-thread callback/throw race with both candidate kinds; uncertainty always wins |
| T14 | Both pre-return contradiction orders and two concurrent opposite callback workers finish before return; CONFLICT→UNCERTAIN |
| T15 | Same pre-return duplicate idempotent in both kinds; no early holder release |
| T16–T18 | Postcommit same-kind duplicate returns no L; opposite-kind violation leaves holder unchanged; uncertainty ignores late completion |
| T19–T21 | Old terminal while R2 pending, old nonterminal after external exact close, foreign and same-module fabricated request, all three holder-refusal targets; R2/real holder unchanged |
| T22–T24 | Structural exact field/type/signature checks; no function-taking API; source call-graph proof establishes no external call under monitor; fake work is outside core |
| T25–T26 | Worker completion after return publishes process L; exact event L matches immediate holder current, later admission invalidates old snapshot |
| T27–T28 | Synchronous fake failure attempts admission inside callback before return and after return, counting both; only latter admitted |
| T29–T30 | Completion fixture captures settlement only; repeated late events leave same fixed field graph and no authority growth |
| Additional | RETURNED_WAITING→thrown commits uncertainty with violation; committed terminal outcome reports never reopen |

The shared two-thread harness uses a start barrier, increments attempted and completed counters for both workers, stores both nonnull results, captures and rethrows worker failures, fails timeouts, and joins/asserts no live worker; no sleep. It corrects the D181 T16 stimulus-accounting limitation. The race tests establish both executed methods and final state but do not force both lock orders in one run; deterministic callback-first/return-first tests plus monitor/source proof close that limitation. Static source inspection, not a fake event's observed result alone, is the no-external-under-lock proof.

The reflection test checks five expected instance fields (fixed holder/R, monitor, phase, candidate) and no forbidden SDK/Android/host/Throwable/collection/function field or function-taking signature. Reflection does not prove every transitive JVM path or vendor retention; complete short source is the controlling structural proof. A vendor-retained callback may retain one constant-size settlement; ASRA owns no growing registry, but vendor retention of arbitrarily many old closures is outside this claim. Diagnostic/EventResult are immutable app-owned reports; they cannot grant process/host authority.

## Tests, CI and bounds

No local focused/holder/full Android test or debug build was runnable in this Work scratch: it has no `kotlinc`, `gradle` or configured Android SDK. No local PASS is claimed. New settlement source tests27. Android `@Test` 630→657; relevant585→612; unrelated Fuel45 unchanged (FuelInputEvidence9 + FuelReachability36). Holder16/helper18/O24/H42/C46/E36 (C/E82) unchanged. FuelStationEvidenceAdmission24 remains relevant.

Independently retrieved exact-head [run36243745939](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36243745939), attempt1, job108408962933 and complete job log. Checkout printed `5d8411bc6f87670ee4f02a4096158e87e7658680`. Model contract log:479 tests,479 pass,0 fail. `:app:testDebugUnitTest` executed and Android full-unit step succeeded, `BUILD SUCCESSFUL in 1m 29s`. Debug build step succeeded, `BUILD SUCCESSFUL in 25s`. Upload debug APK failed with `Artifact storage quota has been hit`. Run/job conclusion FAILURE. Job log does not individually enumerate the 27 new test methods; 27 is fresh source inventory, supported by the passing full Android unit step. No separate local focused/holder run and no CI rerun.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

D180 inherited `2edfb2e10464d7c47aff025b0ddd290fd89c985e`, run36239031049/job108395976438: model479/479 PASS0FAIL, Android full unit PASS, debug PASS, artifact storage-quota FAIL, workflow FAILURE. These older results cannot be substituted for D184 implementation CI.

## Fresh product scan and scope

| Surface | Exact implementation-head state |
|---|---|
| LegacySdkLineageHolder type / product caller / production instance |exists /0 /0 |
| Settlement class / product caller |exists /0 |
| MainActivity holder/settlement refs; KNApplication holder/settlement refs |0/0;0/0 |
| C/E/F product callers; HostIngress/proxy |0/0/0;0/0 |
| Raw callbacks / direct Activity delegate setters |17 /6 |
| INIT / NEW_DESTINATION / direct SDK starts |1 /1 /0+0 |
| Factories |legacy MainActivity3 + dormant B bridge1 =4 |
| Production ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once / SDK idle |OPEN / NOT ENFORCED; NOT PROVEN |
| Real-call authorization |NO |
| G6-ACTIVE / G6-EXEC |OPEN / OPEN |
| planning_dispatch / Fuel / version |false / OFF /0.5.21 code50 |

D179–D183 historical documents, MASTER/PHASE, holder/C/E/H/O/F, MainActivity/KNApplication, adapter/coordinator/B, workflow and model/version remain unchanged in implementation commit. No actual SDK/provider/device/APK, product wiring, clean issuer/FREE, B permit/readiness, Fuel/planning, AWS/secrets.

## Exactly one successor and STOP

**NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D184 DORMANT SDK INIT INVOCATION/COMPLETION SETTLEMENT CORE DESIGN / EVIDENCE AUDIT ONLY.**

Independently audit exact implementation/test head, D183 state and lock proof, T1–T30 coverage and CI scope; determine whether any concrete residual core defect precedes future process init placement. Selected, not started. No production wiring or real-call authorization. D184 closeout changes only this provenance and three authoritative prefixes; historical D179–D183, MASTER/PHASE/DECISIONS and source/test remain byte-identical. Documentation commit SHA and final verified remote main are reported at closeout. STOP.
