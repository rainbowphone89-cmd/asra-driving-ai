# G6 D223 — post-D222 R4 exact attempt/token failure cleanup independent audit

## Verdict, scope and pins

**Verdict A; concrete residual R4 implementation blocker NO within the bounded dormant attachment transaction.** D215's known attachment failure schedules now retain exact cleanup ownership. This is independent source/test-body/existing-CI audit and documentation only; no source/test/Gradle edit or new execution occurred. Physical product attachment, general runtime scheduling, GC and cross-core atomic leases remain unproved.

Expected remote main `490f5b04f2f4fdfb23f1a083aa7a4d90c1f9b0fb` was checked first and matched. Input D221: `f07add80301fbd4afb36c82841c6f0d55c0a9630`. Final D222 implementation: `67a2355b74b5d4ae5b7539796fddf675c9ab79c9`. Closeout: `490f5b04f2f4fdfb23f1a083aa7a4d90c1f9b0fb`.

Independent GitHub compare from D221 to D222 is exactly MainActivity.kt **+63/−26**, OriginalRootLaunchCustodyTest.kt **+194/−0**. M's prefix before attachment finish and suffix from CustodyLaunchInputs onward are byte-identical to input, preserving product launch/callback/lifecycle/voice/delegate and dormant owner/worker/final bodies. Current T contains the complete D220 final test file except closing class brace as an identical prefix: existing 30 bodies preserved, ten appended, 40 total. No physical product caller/addView/removeAllViews/lifecycle hook was added. V/H/L and other cores are unchanged.

Read scope: current handoff, D222 provenance, relevant D221 residual/R4 choice and D215 R4 section, exact attachment code, full V, H effect semantics, Holder matching, fixture and all 40 test bodies. M = MainActivity.kt; T = OriginalRootLaunchCustodyTest.kt; V = LegacyViewAttachmentIdentity; H = LegacyHostGeneration; L = LegacySdkLineageHolder. Line numbers refer to D222 final source.

## Ownership and failure-path audit

M273 captures exactly one pending record whose immutable fields (M203–213) fix weak A/O/W, process/H, Holder/L, identity and attempt. M277–280 promotes original O/W and captures the canvas. `this` is accepted only when pending.activity.get() is that exact Activity; no successor/current-object resolver is used.

| Phase / event | Actual source behavior and conclusion |
| --- | --- |
| Before successful commit | returnedToken is null and published false. Any return/ordinary throw in try reaches finally M304–314 and calls only `pending.identity.abort(pending.attempt)`. |
| Weak W/O, wrong activity/O/W, canvas absent/change | Early return or attachmentFresh denial reaches exact attempt cleanup; no successful record publication. |
| First parent mismatch/throw, Holder/L or V pending loss, H loss, inherited O | False/throw reaches the same pre-commit exact attempt cleanup. |
| commitAttached Refused | M285–286 returns false with returnedToken still null, so finally attempts exact abort. REFUSED is not interpreted as success or authority to find another attempt/token. |
| Attached(token) returned | M287 immediately stores that token as local cleanup ownership, before record construction or post-commit checks. Later false/throw retires only that token. |
| Second parent mismatch/throw or post-commit freshness loss | `retireExact(returnedToken)` M308; no currentToken lookup or replacement. |
| Successful publication | M296 checks the same pending reference; M297 clears it, M298 publishes exact record, M299 sets published. Finally skips cleanup. Ownership transfers from invocation to exact record. |
| Failed old invocation vs newer pending/record | M312–313 clears pending only when identical to the captured record. Failed invocation never writes custodyAttachmentRecord; no foreign record is nulled. |

The off-lane/no-pending returns before M273 preserve the existing lane boundary rather than claim cleanup ownership off lane. Once captured on the supported lane, cleanup is finally-owned. Ordinary Throwable caught at M301–303 yields false. VirtualMachineError/ThreadDeath are rethrown through finally; cleanup is still attempted. Nested finally performs conditional pending-slot clearing even if abort/retireExact itself throws. Core V operations currently perform only local synchronized reference transitions, but the source structure does not rely on that to omit the slot-clearing tail. No cleanup result is promoted to C FREE, successful settlement, SDK idle or a downstream capability.

## Freshness, parent seams and R3

M256–263 checks pending-slot identity, exact weak A/O/W, original activeGuidanceObservation/current naviView, initialized and unchanged captured canvas, Holder/L current, and exact V pending attempt or returned token. M264 checks `Thread.holdsLock(observation)` before the sole new H entry M266–267. When held, the helper returns false without H; the caller's finally performs phase-appropriate exact V cleanup. No attachment launch debt is created.

H receives fixed pending generation, null claim/root, original Activity and O. H.effect validates original host/owner and active/released/clearing state; only CURRENT passes. This is a read-only snapshot with no H→O callback. No external seam occurs between the inherited-O guard and the H call. Existing owner-side D220 guards and D218 debt/drain remain byte-identical, so this attachment addition preserves bounded R3.

First seam: `attachmentFresh` M281 → exact view.parent M282 → `attachmentFresh` M283 → commit. Second seam: token-aware `attachmentFresh` M291 → parent M292 → token-aware `attachmentFresh` M293 → publication. A reentrant H/L/V/weak/raw/slot loss caused by either getter and returning the original canvas is rejected by the corresponding post-seam check. A thrown getter follows the exact cleanup phase. Same W alone cannot validate a replaced attempt/token.

These snapshots are not an atomic H/L/V/Activity lease. An unrelated concurrent mutation can occur after any snapshot; this audit does not assert linearizable multi-core publication. The bounded contract here is exact cleanup plus checks around the identified external parent seams on the main-lane attachment transaction. No stronger cross-core guarantee is inferred from test success.

## V exactness and successor isolation

Full V source confirms `abort(attempt)` checks owner and `pending === attempt`; `retireExact(token)` checks owner and `current === token`. Refusal leaves the successor untouched. Begin/commit allocate opaque exact identities. L.matchesCurrent also matches the issuing holder and absence of an outstanding init request; it is a snapshot, not a lease.

New tests install real successor V identities in controlled parent callbacks. The first explicitly consumes old attempt and replaces the Activity pending field to model the later transaction; old failure leaves successor pending reference and matchesPending true. The second, after old commit, begins/finishes a real same-W successor using reentrant parent reads; old failure leaves exactly that newer record/token, current-token identity and matchesCurrent true, pending null. Reflection is fixture setup for the stale-old cleanup schedule, not evidence that the product installs successors this way or resists malicious reflection.

Source search in the changed attachment region finds only `abort(pending.attempt)` and `retireExact(returnedToken)` for cleanup. No invalidateOwnerInterval, currentToken selection, generic resolver/global registry, retry/remint, post/thread/coroutine/executor/timer or cleanup loop was introduced into production. The controlled thread and bounded polling in T are test-only.

## Forty test bodies and classification

All 40 bodies were read. Existing 30 retain their previous boundaries: #1 normal accepted-once chain; #2 error handler/no acceptance; #3 empty/contradictory routes; #4 replacement factory refusal; #5 inline-then-throw; #6 ambiguous submissions; #7 same-W/new token; #8 narrow re-run of X final command (not coherent tuple substitution); #9 duplicate/late arrival (not live successor); #10 one wrong-lane thread; #11 staged dispatch throw; #12 worker throw/contradictory factory; #13 stale/duplicate route; #14 individual evidence forgeries; #15 pre-arrival W/token/L/H loss; #16 redundant old retirement/new token; #17 route classification throw; #18 direct field/slot structure only; #19–26 D218 pending/drain/nesting/successor/no-drain/weak-loss/manual-offer/structure; #27–30 D220 begin/factory/final inherited-O denial and actual factory-guard successor debt. These are inherited EXECUTED cases, with the narrow qualifications from D221 preserved. #25's manual offer is not actual R5 race closure.

| New test / lines | EXECUTED observation | SOURCE-PROVEN or OPEN qualification |
| --- | --- | --- |
| 31 First parent throw / T621–634 | False; pending/record/current token absent; exact attempt no longer pending; next real begin/finish succeeds | Finally's exact abort is source-proven; no abort invocation spy. |
| 32 Second parent throw / T636–652 | Two getter calls; current token/pending/record absent; next transaction succeeds | Source sequencing proves commit precedes second getter and token-specific retirement follows. |
| 33 Weak W and O / T654–667 | Each weak ref explicitly cleared; false, no attempt/token/slots, next transaction succeeds | Deterministic weak loss, not GC collection proof. |
| 34 Consumed attempt / T669–679 | Exact V.abort first, then false and stale pending cleared; next transaction succeeds | Fails pre-commit V freshness. It is NOT the actual commit-refusal branch witness. |
| 35 H loss before/during first getter / T681–698 | False and cleanup; during case observes one getter callback | Before-parent subcase does not instrument getter, so its zero reads variable alone is not a getter-count witness; source order proves early H denial. |
| 36 H loss during second getter / T700–712 | Two reads, false, no current token/record/pending | Source token ownership and post-seam H check explain exact cleanup. |
| 37 Inherited original O / T714–724 | Under synchronized(O), false and exact pending/current/record absent | H call0 is SOURCE-PROVEN by M264, not a direct invocation counter. Post-commit inherited-O hit is source coverage, not separately executed. |
| 38 Old pre-commit vs successor pending / T726–742 | Actual successor V attempt and Activity pending reference remain | Old abort's REFUSED/inert effect follows V exact identity; reflection models installation. |
| 39 Old token vs same-W successor / T744–765 | Four parent reads, new exact record/current token/matchesCurrent retained, pending null | Old retireExact refusal follows real V exactness; no old-token revival from same W. |
| 40 Host snapshot/commit-refusal race / T768–807 | Worker holds real H monitor; bounded BLOCKED observation, real old-attempt abort, false/one parent read/no publication, worker terminates and next transaction succeeds | Intended path is post-parent H wait after V snapshot, then CURRENT and commit Refused. Source supports that schedule. No commit invocation/result spy or blocked-monitor identity assertion exists; Thread.State.BLOCKED alone is not an exact program-counter witness. Precise branch-entry evidence is therefore qualified, rather than citing #34 as commit-refusal execution. |

The #40 source schedule genuinely reaches commit refusal if the observed blocking is at the intended H entry: post-parent V.matchesPending has passed, H monitor is held by worker, worker aborts exact attempt, H resumes CURRENT, then M285's real commit refuses. The test execution asserts the resulting denial/cleanup and includes that controlled mechanism, but does not directly count commit calls. This evidence limitation is not a concrete R4 source defect; the actual refusal branch always reaches exact finally cleanup.

**OPEN EXECUTED EVIDENCE** includes individual A/O/W/canvas mismatch, L-loss, parent mismatch, fatal-error and cleanup-throw permutations not directly stimulated by the new cases. Their cleanup paths are SOURCE-PROVEN, not falsely reported as executed. No test establishes physical SDK install/product lifecycle, general two-worker safety, universal GC, cross-core atomic lease or hostile reflection resistance.

## Residual separation and one next task

R1 last-parent final eligibility and R2 delayed-worker raw capture/interchangeable command body remain unchanged/OPEN. R3's bounded original-O guards remain preserved in owner and new attachment H snapshot.

**R5 remains OPEN and is the earliest remaining source prerequisite.** Current M562–566 obtains P.prepare's returned handle then can return on retired/capsule loss before adoption, leaving that returned P/C result without invocation-owned cleanup. M581–590 obtains H.beginLaunch's result, can return at M587 before claim adoption and offerReturnedHostClaim, leaving its exact claim unoffered. Owner publication permits the off-lane retirement schedule already identified in D215. D218 supplies the debt primitive and D220 guards H entry, but neither automatically wires these returned-result obligations.

This acquisition stage precedes worker continuation (R2) and final eligibility (R1). Select only exact P/H returned-result cleanup ownership through successful owner adoption, with deterministic boundary schedules and preservation of R3/debt/successor rules. No R1/R2 repair is included and no task was started.

## Existing CI and documentation closeout

Independent compare, run metadata, job steps and decoded logs confirm [run 36336023830/job 108666910312](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36336023830/job/108666910312), attempt1, checked out `67a2355b74b5d4ae5b7539796fddf675c9ab79c9`; model479/479 PASS; Android full unit/Kotlin compile PASS; debug build PASS. Artifact upload failed for storage quota; overall workflow FAILURE. `03965f453a2b84bac6a7819f302a20991f76b084` is intermediate only. This is inherited D222 execution, not D223 execution; no rerun.

D223 modifies only this audit and minimal prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md, using [skip ci]. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. No physical attach/lifecycle integration, pair/scope, assembly/compose, delegate/slot install, C.enter, INIT/NEW, C FREE/root settlement or SDK/provider/device execution.

**Exactly one NEXT EXACT TASK: DORMANT ORIGINAL-ROOT LAUNCH CUSTODY / R5 EXACT RETURNED P-H RESULT ADOPTION CLEANUP + DETERMINISTIC TESTS ONLY.** Selected, not started. STOP.
