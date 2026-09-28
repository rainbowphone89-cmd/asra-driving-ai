# D230 — Post-R1–R5 accepted-final exact pair/scope/compose prerequisite design audit

Date: 2026-09-28 UTC. Repository: rainbowphone89-cmd/asra-driving-ai.
Input remote main verified: `684f9487ff137e7bf3c8247af6c4283111d42a68`.
Scope: design/evidence/documentation only. Source0; test0; Gradle0; CI rerun0; SDK execution0.

## 1. Verdict and exact boundary

**Verdict A — dormant implementability YES, bounded; smaller concrete prerequisite blocker NO.** Existing P/HI/F/C/H operations support one synchronous accepted-body composition attempt and exact no-entry disposal. The private integration must include raw-transfer bookkeeping and retirement changes as part of that same slice; merely inserting compose before today's finally is incorrect.

**Install boundary decision A:** an independent dormant pair/scope/claimAssembly/compose slice is possible **only with mandatory exact endpoint detach before the accepted scope closes whenever no separately authorized same-stack successor owns it**. For the selected next slice there is no install/arm successor, so every Attached endpoint is deliberately disposed on that stack. Attached is a real intermediate result, not a retained, usable guidance endpoint after handler exit. No six-slot install primitive is needed to revoke/detach an endpoint that this slice never installs. This conclusion does not certify SDK slot cleanup or C FREE.

A future active continuation would have to install/arm on this same accepted stack, then satisfy the separately reviewed C.enter/vendor boundary. It cannot keep scope active asynchronously or install later. That continuation is outside the selected slice. Pair/endpoint survival after handler exit is a conditional future ownership contract, not an outcome authorized here.

D215 R1–R5 **CLOSED bounded preserved**. No new defect is attributed to the closed cores. The absent private integration must not weaken their guards, add a second core ledger, infer cleanup success, or manufacture a current tuple.

## 2. Evidence and limits

All source anchors below refer to input main. M = MainActivity.kt under app/android/app/src/main/kotlin/com/rainbowphone89/asra; P/HI/F/C/E/H = LegacyGuidancePreparedEvidence / HostIngress / FirstStartAssociation / Ownership / DelegateEpoch / HostGeneration in its action directory. O is ActiveGuidanceObservationState. L/V are the existing lineage/view identities.

Read current authoritative prefixes; D229 §8; focused D212 pair/scope/publication and D213 accepted-final/raw/retention/cleanup clauses; D209 pair/scope/port/composition clauses. Reused exact unchanged source cached during D229: D229's committed diff was documentation only. Additionally inspected F/C/E and the actual sharedGuidance acquisition sites. No whole-history review or test execution.

| Evidence | Source conclusion |
| --- | --- |
| M938–990 final handler; M992–1064 fixed final checks; M1067–1070 body | Genuine accepted visit enters the body synchronously; the body currently only increments acceptedCount; finally retires. Count is diagnostic, not a transferable grant. |
| M1073–1109 retire | Sets retired; detaches capsule; retires P, disarms C, drains exact H/O debt, clears exact custody slot and raw capsule. Null capsule at M1082 returns early. |
| M1129–1156 | Existing private pair, lexical scope and initially empty slots; no issuer wired. |
| M4480–4519 | Exact pair/endpoint identity, active producer, composing-only publication, one-way publication-used and conditional drop. |
| P75–104,154–202,263–329 | Exact PreparationView/ClaimBinding/AssemblyClaim, claim-before-external-source, one raw candidate, transfer and sealed/reserve-unknown outcomes. |
| HI66–125,154–161; basic/fresh/installFresh/armFresh/detach | HI owns strong raw capsule after transfer. Compose only publishes; no delegate setters or arm. Detach revokes/disarms, clears capsule and invokes exact drop. |
| F.Binding.reserve; F.associate/coreCurrent/fresh | Seal/reserve does not enter C. First-start requires consumed C plus installed/armed epoch and current H/O pending exact trip. |
| C118–159; E.reserveBySealing/revoke/noEntryCleanupReceipt | Disarm/revoke are denial, not cleanup receipts. C.cleanupSucceeded would grant FREE and is prohibited here. E cleanup needs separately reported six-slot and original-launch/producer facts. |
| M1410 and M4190–4205 | Existing SDK acquisition is KNSDK.sharedGuidance(); old product path selects once then writes six delegates. This audit neither invokes nor migrates that path. |

D229's inherited implementation evidence remains D228 source `ec649b4e774307e97c7d6a593f78ebde34815e2b`, run36359562793/job108733896391 attempt1: model479/479, Android unit/Kotlin compile and debug build PASS; artifact quota failure, workflow FAILURE. That evidence does not execute this proposed composition integration. All new sequences below are **design/source conclusions with implementation and executed evidence OPEN**.

## 3. Sole issuer, exact pair and lexical scope

Only the **actual acceptedFinalBody invocation**, while finalVisiting is held by the admitted visit and the fixed owner is live, may issue a pair. No acceptedCount observer, later callback, supplied true, SDK getter, current route/flags, W lookup, P.inspect, or WorkStep alone can issue it. acceptedCount stays diagnostic, including if later composition fails.

Pair contents are sufficient: exact owner's rawCaptureKey, root, H claim, preselected mode, weak exact W and trip, publicationUsed. O is fixed by original A and checked by the port/core; guidance belongs to the raw candidate, not the descriptor. Pair fields cannot be refreshed from a successor/current lookup. Key/root/claim use reference identity; mode uses the fixed enum value. W/trip weak promotion must equal the originals.

Pair lifetime differs from scope lifetime. HI's strong raw capsule keeps W/trip alive while attached; pair weak references impose identity checks without becoming another durable raw owner. Weak-null denies; weak fields do not erase HI's strong raw custody. Pair can survive scope only with a separately legitimate endpoint owner. In the selected no-entry slice it is removed by exact detach/cleanup before exit.

AcceptedLaunchScope(pair) has only exact pair, active and composing. Create and install on the original lane inside the accepted body, activate there, never export to callbacks/Handler/Thread/executor/coroutine/queue/timer or a field for later invocation. The existing A scope slot is a lexical gate, not an async lifetime extension. Finally sets composing=false and active=false on **that scope**, then clears A.acceptedProducerSlot only if it is that exact scope. A stale cleanup never clears a successor.

## 4. Exact chronology and slot publication

The order corrects the illustrative prompt: P itself calls source.capture from inside HI.compose/P.assemble, so guidance acquisition belongs there, after composing opens; it is not eagerly acquired before compose.

| Step | Same accepted stack action | Authority and failure boundary |
| --- | --- | --- |
| 1 | Existing final eligibility passes and exact accepted visit is claimed; enter acceptedFinalBody | Preserve R1 final checks/R2–R5 guards. Do not reconstitute later from diagnostics. |
| 2 | Freeze fixed P/key/binding/early/A/O/W/trip/root/mode and owner identity; check exact live owner, original lane and absence of inherited O monitor | No current replacement; no external operation under owner/O locks. Known loss denies. |
| 3 | Require pair, scope and endpoint slots empty; construct pair and scope locally | An occupied slot is not cleanup authority over its owner. Construction/allocation failure is no-entry. |
| 4 | Publish exact pair slot, then exact scope slot and active=true | All field-only on original lane, immediately before claimAssembly; no widget/getter/reentrant call between installation and claiming. Scope allocation can precede publication to reduce partial state. |
| 5 | P.claimAssembly once: READY→CLAIMED | Must precede new guidance/widget/raw external seams. Refusal ends this attempt; no second claim or new pair. |
| 6 | Construct private same-owner source and port(original A,pair), invocation-local | Construction selects no guidance and invokes no external code. |
| 7 | Set exact scope.composing=true; call HI.compose synchronously | Only this call window admits publishExact. |
| 8 | P elects RUNNING, passes exact expected/bound/assembly claim to source.capture | Source validates fixed evidence, then obtains guidance once and constructs candidate. P performs repeated exact validation/reserve. |
| 9 | P calls source.consumeCapture on the same candidate | Atomic one-shot removal of old durable raw custody; transfer irrevocable. Pair and active scope remain. |
| 10 | HI builds its raw capsule, checks unpublished INSTALL freshness, publishes, checks published freshness | Pair/scope must already be installed. publicationUsed changes only at actual port publication. |
| 11 | Receive compose result; clear composing in finally | Handle throw/reserve-unknown as well as the four result types. No retry. |
| 12 | Adopt exact returned binding/endpoint obligation before further work; selected slice detaches any Attached endpoint on this stack | No endpoint may be forgotten in A slot. Future separately authorized install/arm would have to happen while scope is still active. |
| 13 | Close scope active=false, conditional exact-clear; clear only exact leftover pair where no endpoint owns it | dropExact may already have removed slots; outer finally remains idempotent. |
| 14 | Retire owner local producers plus exact no-entry obligations; clear raw remnants and exact custody slot | Cleanup must work even after capsule transfer. H debt is conditional/exact and cannot clean a successor. |
| 15 | Handler exit | No active scope; no live endpoint in the selected slice; C remains denied, never FREE/entered; no root settlement. |

Publishing pair earlier in worker/route phases would expose a descriptor without the genuine accepted scope and is rejected. Publishing after compose starts breaks HI.matchesLocal/producerCurrent before publication. Construction does not itself confer permission: source/core freshness still gates every external seam.

## 5. Guidance and the private AssemblySource

**Guidance decision:** use the existing synchronous `KNSDK.sharedGuidance()` acquisition, once, in the actual accepted source.capture invocation after successful AssemblyClaim. M4190 demonstrates the raw source and M1410 the existing initialized guard; there is no demonstrated per-A guidance field to invent. The operation is process SDK access performed by the fixed original-A accepted owner, not proof that the SDK object itself is exclusive to A.

Before and immediately after that single external getter, revalidate the same fixed owner/P/claim/key/early/A/O/W/trip/mode, original lane, pair and lexical scope, H current/pending exact trip and L/V. Preserve inherited-O guards around H; no owner/O monitor held across getter/H/widget calls. The post-getter check must not rely on pre-getter booleans. Null, ordinary throw or known loss denies capture; fatal failure propagates after available cleanup. A final widget seam requires fresh exact checks afterwards as R1 teaches. No repeated sharedGuidance read as a “match” check; subsequent matching uses the captured identity and fresh original evidence.

This supports bounded source identity custody, not an atomic SDK/lineage lease or production readiness proof. Deterministic tests must control the existing getter, count exactly one acquisition and inject reentry/null/throw; they do not call the real SDK. No current-guidance registry, new core API, port-constructor getter or durable pair guidance field is needed. **Separate guidance prerequisite NO.**

| Source operation | Exact responsibility |
| --- | --- |
| Creation | Private owner method only on admitted body stack; fixes original P and AssemblyClaim. No arbitrary public tuple/source constructor; no storage in driver/queue or P. |
| capture(expected,bound,assemblyClaim) | At most once; require this elected claim and bound object, exact P/key/attempt/mode/markers/early/claim identities. P constructs expected internally, so bind that first exact PreparationView object after verifying its fields; do not invent a pre-existing expected instance. Freeze original A/O/W/trip from owned capture, select guidance once under fresh checks; construct one FinalCandidate using that exact expected. |
| matches(candidate) | Require candidate identity, captured expected identity, bound/assembly identity, original fixed raw values and pre-consumption state; repeat current evidence/physical checks with seam guards. Never recapture guidance or use diagnostics to authorize. P calls it during validation before consume. |
| consumeCapture(candidate) | Same candidate only, once; atomically verify owner transfer state and exact capture, register transfer, sever owner durable A/O/W/trip/driver/inputs raw edges, return true only once. Must not clear pair/scope. No getter or external call under transfer lock. |
| finally | Clear source-held candidate/guidance references; the source never escapes. After consumption no source.matches retry is required by the cores. |

Raw order: custody capsule → borrowed invocation-local candidate → irrevocable consumeCapture → HI raw capsule. Before consumption candidate aliases raw objects on this stack but is not a second durable owner. After consumption any raw bridge is invocation-local until HI allocation/return; owner must not regain raw even when compose later fails. Clearing a capsule object also clears raw aliases held by prior callbacks that point at that capsule. Driver/input/command retention is ended as part of owner retirement; R2 execute-only continuation remains intact.

## 6. Retirement, H/O and transferred ownership

**Current unconditional retire conflict YES.** HI.basic checks H.effectAtDelivery and H.checkBoundTrip against the original O pending launch during INSTALL/ARM/FIRST. F.associate subsequently requires that pending launch before binding. DELIVERY requires the bound launch. Current owner retirement invokes C.disarm and H.fail/O.failPendingLaunch through exact debt. Doing that while treating Attached as retained success makes it ineligible. P.retire returning ALREADY_TERMINAL for TRANSFERRED does not prevent the independent C/H destruction.

There is a second concrete integration trap: simply setting owner.capsule=null during consume makes today's M1082 early return skip remaining producer/debt/custody-slot work. Leaving the raw capsule full instead violates single durable raw ownership. Neither is an acceptable shortcut.

**Private explicit outcome/obligation state is required in the integration.** Existing capsule-null/retired/acceptedCount fields are insufficient to distinguish raw consumed from endpoint adopted and from no-entry debt outstanding. This is local custody bookkeeping, not a new core permission primitive. It is inseparable from the consume/result wiring and need not be implemented as a separate preceding prerequisite.

Freeze distinct facts: raw still owned vs consumed; exact elected assembly; returned binding if available; exact Attached endpoint if adopted; no-entry/disposal still owed vs a separately established onward owner. Initialize no-entry obligation before external assembly; set consumed at the actual consume linearization; adopt returned result before any later seam. No state can be set to “success” from count/tuple or mere return from the guidance getter. Final cleanup must not depend on a non-null raw capsule. Keep weak original A/O and raw-free exact H debt as today; a short-lived local A may perform same-lane exact slot cleanup. Unknown/blocked debt stays denied and explicitly outstanding; never claim successful cleanup from a false/no-op return.

| Outcome ownership | Contract |
| --- | --- |
| No-entry / any failure / selected Attached disposal | Retire exact producers, P as applicable, C disarm, exact H/O debt, raw remnants and exact A slots. If a binding exists revoke its epoch; if endpoint exists detach it first. Do not duplicate P's assembly decisions or fabricate E/C cleanup receipts. |
| Raw consumed, no endpoint yet | Source/HI call locals carry raw; the original accepted invocation still owns no-entry cleanup debt independent of capsule. HI/P own their documented denial steps; caller finishes original-launch cleanup. |
| Attached returned, active scope | A.endpointPublicationSlot→HI→RawCapsule is the durable raw owner. Pair stays exact. Original H/O pending claim remains current until a deliberate detach/no-entry cleanup or legitimate future onward transfer. |
| Hypothetical legitimate onward transfer | Old owner retires only its local commands/gate/custody slot; must not disarm C, fail H/O, detach endpoint or erase valid pair/raw. Requires separately established same-stack downstream ownership, not Attached alone. Not enabled by selected next slice. |

Current slice always chooses exact no-entry disposal after Attached. Endpoint.detach(PRE_ENTRY_FAILURE) revokes/disarms, empties HI capsule and calls OriginalAPort.dropExact. Then original owner drains exact H/O debt and retires producers. Detach does not itself fail H/O or certify six SDK slots clean. Retire does not itself detach HI. Both responsibilities are required in that order; repeated calls may be denial-idempotent but do not prove success. Never hold O or owner lock across H/port/SDK operations.

## 7. Compose result matrix

P states refer to this exact elected attempt. A Refused from a foreign/duplicate claim is not permission to clean someone else's winner.

| Result | P | C / binding / epoch | Pair + scope + endpoint | Raw and H/O | Owner retirement |
| --- | --- | --- | --- | --- | --- |
| Refused | Lane refusal can leave CLAIMED; P election refusal leaves its actual state unchanged | No new binding promised; exact owned C disarm on no-entry | Exact leftover pair/scope removed; no own published endpoint expected; preserve foreign slots | Unconsumed raw remains owner; exact H/O debt belongs to original owner | READY/CLAIMED owned P.retire→TERMINAL PRE_SEAL; no cleanup of another elected winner |
| FailedPreSeal | TERMINAL PRE_SEAL | No returned binding; C may remain PREPARED until caller disarms; refusal to reserve is not proof of clean baseline | Exact pair/scope clear; endpoint absent | Owner raw retained until clear; original H/O no-entry cleanup | Existing no-entry duties, independent of whether P.retire is already terminal |
| SealedNeedsCleanup(binding) | P sealed failure TERMINAL/SEALED_CLEANUP; HI failure after P transfer can leave P TRANSFERRED | Exact binding epoch revoked, exact C disarmed by P/HI; PREPARED remains blocked, not FREE | HI may already detach/drop created endpoint; caller clears exact remnants and scope | Before consume owner raw; after consume call-local raw/HI capsule (cleared by detach). Original H/O debt still caller's | Adopt exact binding obligation; finish original no-entry cleanup; retain unknown debt without success inference |
| Attached(endpoint) | TRANSFERRED | Sealed PREPARED C, uninstalled/unarmed epoch; not entered | Exact endpoint published, publicationUsed=true; pair + active scope remain at return | HI sole durable raw; H/O pending exact trip must remain until deliberate disposal/onward owner | Selected slice: detach before closing scope, then no-entry retire. Future legitimate onward owner would require distinct local-only retire |

P RUNNING retirement merely sets retired and leaves executor to reject/finish; caller cannot declare PRE_SEAL if reserve might already be in flight. P's checked hooks revalidate after seams.

**Reserve unknown is an exceptional fifth path, not a normal result:** P sets RESERVE_UNKNOWN and disarms then rethrows when reservation may have sealed but no Binding was returned (F/E allocation can follow C seal). No binding may be invented from diagnostics. Caller closes exact local state, disposes any exact endpoint it actually owns, and drains original H/O debt; C stays denied/unknown. No retry, new pair, new reserve, C.cleanupSucceeded/FREE or root settlement.

SealedNeedsCleanup is an obligation, not “failure finished.” E.noEntryCleanupReceipt requires revoked epoch, actual disarm, all six slot cleanup facts, original launch cleaned and producers retired. This slice neither installs slots nor claims that untouched SDK slots are null; it must not synthesize those reports or claim an E receipt. Revoked endpoint/raw release and original no-entry cleanup are bounded facts. Full SDK cleanup evidence and any future release of C are separate, ungranted boundaries.

## 8. Original-A port consistency and install/arm boundary

| Port method | Required publication/ownership relationship |
| --- | --- |
| matchesLocal | Exact A/O, pair/key, weak W/trip, current A.naviView and endpoint slot (null before publication, exact HI afterwards). Pair must exist before first HI freshness check. |
| launchProducerCurrent | Active exact A scope and pair plus exact key/root/claim/trip/mode. Requires no guidance selection or composing bit. Applies INSTALL/ARM; cannot be revived after close. |
| parentMatches | Fixed W parent===fixed original canvasHost; external getter bracketed by HI fresh/basic and by capture validation. No replacing W. |
| publishExact | Original lane, exact pair/key, empty endpoint, scope active AND composing, exact weak W/trip and unused publication latch. Then latch and endpoint field-only publication. |
| dropExact | Only exact endpoint; conditional pair/scope removal. Outer owner finally must still deactivate its local scope because drop only clears slot. Foreign successor fields survive. |

publicationUsed stays false if publication never reached markPublished; it is never reset even on failure. Once marked it stays true after post-publish failure/detach/discard. An unused failed pair is still terminal for this attempt: no reuse/remint/retry authorization.

HI.compose contains no six-slot installation or epoch.arm. HI.installFresh/armFresh require fresh(...INSTALL/ARM), which calls producerCurrent. Scope exit blocks both. Active callbacks later use the retained pair and HI/evidence, not an active accepted scope, but only after separately completed install/arm/C entry/first-start prerequisites. Storing an uninstalled Attached endpoint after scope exit creates no future install entitlement.

Decision A is therefore narrowly practical: integrate compose and dispose with existing detach; retain no successful endpoint for later install. There is no need to implement a six-slot ownership primitive simply to exercise this dormant bounded attempt. If a future task instead requires retained active success, its same-stack install/arm, entry and failure cleanup must be reviewed together before allowing survival.

Attached followed by failed next required step always leaves cleanup with the accepted invocation until an exact successor has actually adopted it. It must call endpoint.detach(PRE_ENTRY_FAILURE or exact loss reason), preserve any additional slot-cleanup obligation if setters were ever attempted, and perform original no-entry cleanup. Dropping a local reference, clearing A slot directly or allowing scope finally to forget endpoint is forbidden.

## 9. Retention graph by stage

“Stack” below is invocation-local and must unwind; it is never queued/stored. Typed markers, weak A/O/W/trip and raw-free debt are distinguished from raw owners.

| Stage | Durable strong graph | Stack-only aliases / end condition |
| --- | --- | --- |
| 1 Before accepted body | A custody slot→owner→custody capsule→A/O/W/driver/inputs/trip; owner→typed evidence/commands | Final handler uses exact capsule/driver locals; guidance absent |
| 2 Pair/scope active | Same raw owner; A pair slot→pair(typed + weak W/trip); A scope slot→scope→pair | Exact fixed tuple/pair/scope/P claim locals; port if made is stack-local |
| 3 Source capture | Still only custody capsule durably owns raw | source→one candidate→A/O/W/trip/guidance; HI wrapped candidate local. Guidance selected once; no durable source edge |
| 4 After consumeCapture | Old capsule emptied/severed; owner retains raw-free/weak obligations only | Candidate is transfer bridge until HI capsule allocation; failures unwind raw locals; never restore old raw |
| 5 After Attached | A endpoint slot→HI→RawCapsule→A/O/W/trip/guidance/port; port→original A + pair | Source/candidate/result locals released; pair weak raw descriptors persist, active scope lexical |
| 6 After scope exit | Selected slice: HI detached, endpoint/pair/scope exact slots empty; owner raw cleared. Future authorized active path only: A→HI raw graph + pair could remain | No active or escaped scope; no selected-slice endpoint survivor |
| 7 After no-entry failure | No own endpoint/raw/pair/scope. Owner may retain only typed exact unresolved cleanup debt + weak originals if cleanup was blocked | No raw-bearing callback/source/driver retention; foreign successor slots untouched; C denial persists |

The unavoidable temporary same-stack aliases during consume→HI allocation are not two durable custody owners. Object reachability is not measured here; these are explicit source/design edges, not GC claims. Keep R2's commands free of captured cap/driver/Activity closures.

## 10. Failure matrix and exact cleanup owner

Abbreviations: local clear = close exact scope and conditional own pair/scope/custody slots only; H cleanup = original owner’s guarded exact H.fail/O.failPendingLaunch debt; denial = exact C.disarm, never FREE; dispose = exact HI.detach plus owner duties. No row authorizes successor cleanup.

| Failure point | Pair/scope / A slots | P/C | H/O and raw owner | Endpoint / required owner action |
| --- | --- | --- | --- | --- |
| Pair slot occupied | Do not replace or clear occupied pair; no own scope | Own READY P retire/denial only | Original owner raw + exact H cleanup | Do not touch foreign endpoint |
| Scope slot occupied | Do not replace; avoid publishing partial own pair, or exact-clear only own partial pair | Own READY retire/denial | Original owner raw/H cleanup | Foreign scope/endpoint survive |
| Endpoint slot occupied | Refuse before own publication; preserve occupant | Own READY retire/denial | Own raw/H debt only | Never use occupied endpoint as result |
| Pair/scope construction/publication loss | Local clear of any exact partial install | READY may retire→PRE_SEAL; denial | Own raw/H cleanup | No own HI yet |
| claimAssembly refused | Local clear; no remint | Preserve actual P election owner; clean only this exact original owner's obligations | Own raw/H cleanup when legitimately owned | No tuple-only rescue |
| After CLAIMED, before compose | Local clear | CLAIMED retire→TERMINAL PRE_SEAL; denial | Own raw/H cleanup | No endpoint |
| Guidance null/throw/known loss | Local clear | P capture failure pre-seal; fatal propagates after finally | Own raw until retire; single local g discarded | No endpoint |
| Capture refused | Local clear | RUNNING→PRE_SEAL; denial | Own raw/H cleanup | No endpoint |
| matches failed | Local clear | Pre-reserve PRE_SEAL; post-reserve SEALED_CLEANUP + revoke/denial | Own raw until consumed; exact H debt remains | Handle actual phase/result, never infer |
| consumeCapture false | Local clear | Sealed cleanup; revoke/denial | If transfer did not occur, owner retains raw; if reentry/throw followed recorded consume, transfer never rolls back | No expected published endpoint; exact consume state controls local release |
| P pre-seal failure | Local clear | P terminal; caller disarms C | Owner clears raw/H | No returned binding to invent |
| Reserve unknown | Local clear, no retry | RESERVE_UNKNOWN; exact C disarmed, no cleanup success | Owner raw/H cleanup; retain uncertainty | No made binding/epoch recovery from inspect |
| Sealed cleanup needed | Clear exact remnants, scope close | Actual returned binding revoked/disarmed | Owner H debt; consumed raw never recaptured | HI may already have detached; caller adopts remaining obligation |
| publishExact refusal | Own pair/scope cleanup; foreign endpoint preserved | P TRANSFERRED; HI failed revokes/disarms | HI temporary capsule detached; original H cleanup | HI.failed detaches made endpoint even if never published |
| Post-publish freshness loss | dropExact clears own endpoint/pair/scope; close local scope too | P TRANSFERRED, revoked epoch/denial | HI raw cleared; original H cleanup | HI.failed exact detach; used=true forever |
| Attached, next step failed or no authorized next step | Exact detach/drop, then local clear | P TRANSFERRED; revoke/denial | HI clears raw; original owner cleans H/O | Accepted invocation owns disposal; no forgetting endpoint |
| Scope close | active/composing false and identity-clear | Does not itself settle P/C | Must already choose onward ownership or no-entry disposal | Selected slice always disposal; later install/arm prohibited |
| Owner retire | Exact custody-slot clear independent of capsule-null; commands/gate retired | Do not replay assembly; no-entry disarm or future proven local-only mode | Guarded debt; never blindly fail successor; clear any owned raw | Never run old no-entry cleanup against a legitimately retained endpoint |
| Cleanup blocked/unknown/throws | Preserve foreign fields; clear exact fields only when original lane allows | Denial persists; no cleanupSucceeded | Exact unresolved debt remains explicit; no raw resurrection | Do not report success from detach false/exception or missing original; no automatic retry/entry |

An ordinary field-only OriginalAPort.dropExact on the original lane closes this slice's exact publication. HI catches ordinary drop exceptions after permanent denial; that is not proof slot removal succeeded. Any observed mismatch/loss is reported as denied unresolved cleanup, with no active scope or new authorization. Fatal exceptions remain fatal; finally obligations do not convert them to ordinary successful completion.

## 11. Product gates and selected future verification

Production C remains UNKNOWN_BASELINE, so P.prepare cannot magically mint a product attempt. Isolated clean test realms can exercise this dormant structure; they do not establish a clean production realm or C FREE. Physical attachment/lifecycle mediation from D222 remains bounded dormant/open for product; voice/UI writer migration also remains OPEN. Neither supplies a smaller missing operation for the no-entry private composition design. Both remain mandatory activation gates.

Future deterministic evidence must exercise actual accepted-body issuance (and denial for later count observers), exact fixed identities, occupied slots, claim-before-getter reentry, one guidance acquisition, same candidate consume once, before/after-consume failures, reserve unknown, publication/refusal/post-publish loss, Attached disposal before scope close, stale cleanup preserving successors, and raw-cleared retirement with exact H debt. Assert outer terminal counters/state so swallowed callback assertions are not treated as execution proof. Preserve R1–R5 tests and core source; no real SDK/provider/device calls. No such test is written or run in D230.

## 12. Exactly one next task and documentation closeout

**NEXT EXACT TASK: DORMANT ACCEPTED-FINAL EXACT PAIR / LEXICAL SCOPE / ASSEMBLY-COMPOSE INTEGRATION + DETERMINISTIC TESTS ONLY.**

Bound it to private dormant MainActivity custody/source/result/retirement integration and dedicated deterministic tests, retaining existing closed core APIs. Include exact no-entry Attached disposal and transfer-aware retirement in that one slice; no endpoint survives to a later async install. Select once-acquired existing guidance through the private accepted source with controlled test evidence, no real driver/product caller. No install/arm, physical/lifecycle/voice migration, C.enter, INIT/NEW, C FREE/root settlement or Fuel/B activation. This task is **selected, not started**.

D230 changes only this audit and minimal additive authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical text remains. Docs-only commit uses [skip ci]; final publication SHA and remote main are reported after exact comparison and verification.

Product facts unchanged: Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product caller0; real driver0; OriginalPair issuance0; AcceptedLaunchScope issuance0; P.claimAssembly product call0; HI.compose product call0; endpoint0; delegate install/arm0; C.enter0; INIT/NEW0; C FREE/root settlement0. **STOP.**
