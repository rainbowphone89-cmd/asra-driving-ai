# G6 D219 — post-D218 cleanup debt / drain primitive independent audit

## Decision and pins

**Verdict A — bounded D217 primitive contract satisfied; concrete primitive residual blocker NO.** This is an independent source, 26-test-body, and existing CI evidence audit only. No implementation, test, Gradle, CI, product, or runtime action was taken. Full R3 and R1/R2/R4/R5 remain OPEN. In particular, this verdict does not establish an outside-O caller, complete H-entry guards, or eventual cleanup.

Repository: `rainbowphone89-cmd/asra-driving-ai`. Remote main was checked first and equalled expected `a45d35ad2cc02b3f6835b1c08dae69dea919e996`. D217 design: `3b08f26b5f4a30d8582e87cbae776517592e83ce`; D218 final implementation: `6bf7739b305c1e6f326afec1d2f9b4c48d1dca5c`; D218 closeout input main: `a45d35ad2cc02b3f6835b1c08dae69dea919e996`. Source abbreviations below: M = MainActivity.kt; H = LegacyHostGeneration.kt; O = ActiveGuidanceSnapshot.kt; P = LegacyGuidancePreparedEvidence.kt; C = LegacyGuidanceOwnership.kt; T = OriginalRootLaunchCustodyTest.kt.

Independent D217→D218 implementation compare is exactly two files: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` **+148/−15** and `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt` **+152/−0**. M's prefix before dormant custody and suffix after dormant original-A ingress are byte-identical; the existing launch/callback/lifecycle/voice/delegate bodies were not changed. T's 18 previous @Test bodies compare unchanged; eight new bodies bring the file to 26. No product caller is installed; dormant boundary remains.

## Source audit: authority, graph, and state

M407–459 confines the private, non-inner owner and its private debt to one original-root custody owner. The debt has exactly five strong fields: fresh owner stamp, original fixed process/H generation, exact root, exact LaunchClaim, and the H-created claim owner marker (M426–433). No field holds Activity, O, W, trip, driver, guidance, callback payload, Checkpoint, AssemblySource, lambda/resolver, successor owner, or a global/history collection. The preexisting attachment's A/O/W references and owner's A are weak; the separate raw capsule is detached and cleared on retirement. H's original host/observation are weak (H94–96); the fixed callback and promoted exact A/O exist only as invocation locals during a drain. This source graph supports bounded debt retention, not a GC timing guarantee, and does not close the separate R2 retained-worker-closure issue.

State transition audit (M519–595, M598–663, M921–957):

| State / event | Source-backed transition and consequence |
| --- | --- |
| NOT_STARTED | `markHostClaimAcquiring` changes it to ACQUIRING once, immediately before H.beginLaunch; retirement before acquisition closes it to CLOSED_NO_CLAIM. |
| ACQUIRING, early drain | Retired owner with no debt returns AWAITING_RESULT without reserving an attempt or recording terminal result. An exact later offer can still create debt. H refusal closes to CLOSED_NO_CLAIM. |
| Exact returned claim | `offerReturnedHostClaim` checks fixed H generation/root, accepts the already adopted live claim or places an exact returned result in retired-owner debt, then marks EXACT_RESULT. The same claim may be offered idempotently; a different claim cannot overwrite existing debt. |
| EXACT_RESULT without debt | Normal while the owner is live and holds its adopted claim. On a retired owner it is an inconsistent state: drain returns diagnostic FAILED_UNKNOWN without fabricating cleanup. |
| Pending debt | Inherited exact O monitor returns PENDING_MONITOR before reservation/H; missing original A/O returns terminal BLOCKED_UNAVAILABLE without H. Otherwise only the owner-lock winner sets `hostCleanupAttempting=true` and enters H. Concurrent and later drains return ALREADY_ATTEMPTED. |
| Attempt completion | `finally` publishes refusal/result and clears attempting even if a Throwable occurs. VirtualMachineError/ThreadDeath are rethrown after FAILED_UNKNOWN publication; generic Throwable is reported FAILED_UNKNOWN. Neither exception means success. |

The actual M539–548 sequence is H.beginLaunch → result → owner-lock adoption → offer. If retire wins after H returns but before M545, M545 returns false before calling `offerReturnedHostClaim`; the returned claim can therefore remain unoffered by that production path. The primitive can accept an exact returned result, but **actual R5 return/adoption race wiring is OPEN**, as D217/D218 already qualified. T's reflected/manual offer proves the primitive, not the actual race handoff. No R5 repair was made here.

M921–956 retirement sets irreversible `retired` under owner lock, detaches gate and capsule, captures exact P and adopted claim, publishes adopted-claim debt, clears command/reply fields, then releases owner lock before gate.fail, P.retire, exact C.disarm, drain, exact original-lane A-slot conditional clear, and finally capsule.clear. P.retire and C.disarm are local P/C operations with no H/O callback, no C.cleanupSucceeded and no C FREE. Gate/P/C/H/O are not invoked while owner lock is held. A second retire returns. The `capsule ?: return` inside the owner lock would skip outside-lock cleanup if a never-retired owner could already have null capsule. In the reachable source lifecycle the capsule is initialized when the owner is created and only this first retirement nulls it under the same lock; no source schedule to reach that branch was found. The branch does not support a concrete residual primitive defect.

M619–633 promotes only the original weak O then checks `Thread.holdsLock(exactO)` before reservation and H. Reentrant/nested ownership remains detectable. PENDING_MONITOR retains pending debt and no terminal result; an explicit later same-owner outside-O call can drain. The check is about this calling thread's monitor ownership, not a guarantee that some future caller will appear. If either weak original is unavailable, BLOCKED_UNAVAILABLE is terminal and H call0; no current-Activity/O substitution, successor lookup, retry, timer or queue occurs. No-drain leaves retired denial/accepted0, H/O possibly pending, C PREPARED/disarmed and blocked. This is safe denial, not liveness completion.

The winning call uses only debt.process/generation/claim/root and promoted original A/O (M638–641). The callback checks original O identity and invokes `O.failPendingLaunch(number)` with H's supplied number; it does not reacquire the owner lock or store raw custody. H.mutate validates process, owner, fixed H/root/claim and current claim under H.monitor before its O callback (H179–195). O's synchronized fail clears only the matching pending number (O1744–1753). Applied(true) maps EXACT_PENDING_CLEARED; Applied(false) NOT_CLEARED; CLAIM_RETIRED/HOST_STALE_CLEARED REFUSED_STALE; other refusals REFUSED_OTHER; Throwable FAILED_UNKNOWN. All are bounded diagnostics, never C.cleanupSucceeded, C FREE, root settlement, producer capability, pair/scope, or SDK idle. A stale old claim cannot clear a newer H claim/O pending trip.

Within D218's added primitive/retire delta, there is no Handler.post, runOnUiThread, coroutine, executor, new thread, timer, polling/retry, global cleanup queue or static debt registry. This search excludes unrelated preexisting product code.

## Test-body audit and evidence limits

All 26 @Test bodies were read, not inferred from names. The existing 18 bodies are byte-identical to the D217 base and exercise final success/error/invalid evidence, duplicate/late arrivals, factory/route ambiguity, W/token/tau and generation changes, forgeries, one wrong-lane thread, staged dispatch/throw, route classification, and prohibited direct product fields. They establish inherited broad dormant custody coverage, not all monitor entry guards or arbitrary two-worker runtime.

| New body (T line) | D217 case | Classification and direct assertion boundary |
| --- | --- | --- |
| 386–408 | Inherited O local denial/debt | **EXECUTED** in inherited D218 CI; real synchronized(O) retirement leaves retired/capsule detached, gate failed, accepted0, H current claim still present, P retired/C disarmed, late arrival inert. H call0 follows source ordering and unchanged current claim, not an H invocation spy. |
| 410–422 | Outside-O exact drain | **EXECUTED**; same retired owner drains to EXACT_PENDING_CLEARED once; H current claim removed, duplicate inert. The test's O `isCurrentPendingLaunch` check starts false because this fixture did not bind a trip; the applied result and source H/O path establish the exact pending-clear call. |
| 424–433 | Nested O | **EXECUTED**; inner monitor exit still PENDING_MONITOR while outer O is held, then exact drain after outer exit. |
| 435–460 | Successor isolation | **EXECUTED**; newer claim and actually bound newer O pending trip survive old drain, as do successor owner slot and V token; old result REFUSED_STALE/CLAIM_RETIRED, duplicate inert. This is stronger than refusal alone. |
| 462–475 | No drain | **EXECUTED**; retired accepted0, debt/result pending, H old claim present, C PREPARED/disarmed, no pair/scope/endpoint. O pending possibility follows source; that particular body does not assert O pending. |
| 477–492 | Missing weak originals | **EXECUTED**; explicitly cleared weak A/O yield BLOCKED_UNAVAILABLE and inert duplicate, with H claim present and no replacement. This is deterministic weak-ref removal, not GC proof or an H invocation spy. |
| 494–513 | ACQUIRING/awaiting/offer | **EXECUTED for the primitive; OPEN EXECUTED EVIDENCE for actual R5 production race**. Reflection forces ACQUIRING after real H return, early drain AWAITING_RESULT, manual exact offer, rejects foreign root/claim, then drains once. Actual M545 early return does not offer. |
| 515–533 | Structure | **EXECUTED**; checks direct debt fields and zero-arg method/absence of named queue or registry, plus pending monitor. Source graph audit above is necessary beyond this structural test. |

The exact-head D218 CI is [run 36332984215, job 108658368757](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36332984215/job/108658368757), attempt 1. Its checkout fetches `6bf7739b305c1e6f326afec1d2f9b4c48d1dca5c`; model interpreter **479/479 PASS**, Android `:app:testDebugUnitTest` full unit/Kotlin compile **PASS**, and `:app:assembleDebug` **PASS**. `actions/upload-artifact@v4` failed due artifact storage quota, hence job/workflow **FAILURE** despite test/build pass. Earlier `72d89efa0612d706ca60f3b3031ebb785d89bb7a` run is intermediate only. D219 did not rerun CI and supplies no new execution evidence.

**OPEN evidence:** all eight custody H-entry guards including inherited-O begin and final effect/checkBoundTrip; actual R5 returned-claim/adoption handoff; real outside-O product caller and callback lane; arbitrary two-worker runtime and GC guarantees. R1/R2/R4/R5 remain unresolved. No product wiring, pair/scope, compose/install/entry, C FREE/root settlement, SDK/provider/device runtime proof is authorized by this audit.

Product state remains Fuel OFF, planning_dispatch=false, G6-ACTIVE OPEN, G6-EXEC OPEN, real-call authorization NO, C UNKNOWN_BASELINE, once/no-reuse NOT ENFORCED.

## Exactly one NEXT EXACT TASK

**DORMANT ORIGINAL-ROOT LAUNCH CUSTODY / R3 INHERITED-O H-ENTRY GUARD INTEGRATION + DETERMINISTIC TESTS ONLY.** The bounded debt/drain prerequisite is present; source still has unguarded custody H entries under a potentially inherited O monitor. This selection does not start that task or imply product handoff, and must preserve the explicit outside-O drain limitation and separate R5 gap. STOP.
