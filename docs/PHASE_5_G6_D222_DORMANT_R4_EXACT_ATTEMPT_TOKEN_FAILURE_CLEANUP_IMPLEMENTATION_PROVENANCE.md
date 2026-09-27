# G6 D222 — dormant custody attachment R4 exact attempt/token failure cleanup provenance

## Outcome, scope and pins

**R4 repair PASS bounded; exact pending-attempt and returned-token failure ownership YES for the dormant attachment transaction.** This implementation does not establish a physical product attachment caller or cross-core atomic lease. Input remote main was checked first and equalled `f07add80301fbd4afb36c82841c6f0d55c0a9630`. D215 R4 and D221's single selected task supplied the defect/scope; D220/D221 R3 guards remain the lock contract.

Final implementation `67a2355b74b5d4ae5b7539796fddf675c9ab79c9` is the exact-head source/test result. Compare from input: only `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` **+63/−26** in its dormant attachment helper, and `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/OriginalRootLaunchCustodyTest.kt` **+194/−0**. All 30 preexisting @Test bodies are byte-identical; ten tests were appended, total 40. Source prefix before attachment finish and suffix from CustodyLaunchInputs onward compare identical; owner/worker/final and product launch/callback/lifecycle/voice/delegate bodies are unchanged. V/H/L/P/O/C/S/Pco cores, KNApplication and Gradle are unchanged. Intermediate `03965f453a2b84bac6a7819f302a20991f76b084` is not final PASS evidence.

## Exact transaction and result ownership

M's `finishDormantCustodyAttachment` captures one pending record after its existing lane check. Until `commitAttached(exact attempt)` returns Attached, its failure-safe finally calls `identity.abort(pending.attempt)`; after Attached it records that exact returned token in an invocation local and any failure calls `identity.retireExact(exact token)`. Cleanup clears MainActivity's pending slot only if `pendingCustodyAttachment === pending`. It does not clear a foreign/successor attachment record on failure, select a current token, retry commit, mint another attempt, call `invalidateOwnerInterval`, or schedule deferred work. An abort/retireExact REFUSED is bounded refusal, not success or authority to clean a successor. On full success, the final exact pending check precedes slot clear and record publication; token ownership transfers to that record and the finally path does not retire it.

The private `attachmentFresh` checks exact original activity/observation/view weak identities, original active O/current W/canvas identity, Holder/L current and exact V pending attempt or exact returned token. It rejects `Thread.holdsLock(exactObservation)` immediately before read-only `pending.process.effectAtDelivery(pending.generation, null, null, exact activity, exact O)`; only CURRENT passes. It makes no H→O callback. H CURRENT is a snapshot, so the same fixed identities are checked again after each external `view.parent` getter. There is no Activity/O/W/current-token substitution. Both first and second parent checks have pre/post freshness checks. The second applies to the exact returned token before publication.

A parent/H/Holder/V ordinary Throwable becomes false after exact cleanup. VirtualMachineError/ThreadDeath rethrow through finally, which still attempts exact cleanup. Core abort/retireExact are local synchronized methods and finally additionally clears only the same pending slot even if a cleanup call throws. No fatal error is swallowed. The off-lane early false before capturing pending remains the original lane contract; the authorized main-lane transaction owns cleanup.

| D215 R4 schedule | Source consequence after D222 |
| --- | --- |
| First parent throw/mismatch, weak W/O loss or failed pre-commit freshness/H | No token issued; exact attempt abort attempted, exact pending slot conditionally cleared, no record publication. |
| Commit Refused | Exact abort attempted even if another party already consumed/changed the attempt; exact slot clears only if unchanged; no token or record is fabricated. |
| Second parent throw/mismatch, H or other post-commit loss | Exact returned token retireExact attempted, pending slot conditional clear, no record publication. |
| Delayed old cleanup after successor | Old abort/retireExact is identity-conditional in V and slot clear is reference-conditional in M; successor pending/current token and published record remain intact. |
| Inherited original O at attachment H snapshot | Guard returns false before H, then exact attempt/token cleanup under the appropriate transaction phase; no launch claim debt is created. |

## Deterministic tests and their limits

The added ten @Test bodies use real V/H/Holder and mock only the parent getter; original 30 stay unchanged.

1. First-parent throw: false, no pending/record/current token, old attempt no longer pending, next begin/finish succeeds.
2. Second-parent throw after real commit: getter count two, no returned current token or record/pending; next begin/finish succeeds.
3. Weak W and weak O cleared deterministically, each exact attempt aborted and next attachment succeeds; no GC timing claim.
4. A consumed stale attempt is cleaned without a record; this particular case fails at pre-commit exact freshness and does not itself enter `commitAttached`.
5. H inactive before first parent and H loss inside first parent: pre/post H check denies respectively; parent getter count distinguishes them; exact attempt cleaned.
6. H loss at second parent after commit: exact token retired, record not published.
7. Inherited original O during finish: exact guard denies and attempt is cleaned. No H invocation spy is used; H-call0 follows source guard.
8. Old first-parent failure with reentrant successor pending attempt: old abort becomes REFUSED/inert; new pending record and V attempt survive.
9. Old second-parent failure with reentrant same-W successor token/record: old retireExact REFUSED/inert; successor current token, record and slot state survive.
10. Controlled H-monitor snapshot race: another thread consumes the exact V attempt while finish waits for H's read-only monitor, after the first parent. The resumed H snapshot is CURRENT but `commitAttached` refuses; pending/record/token are absent and next begin/finish succeeds. The test uses a bounded wait and joins the worker; it provides actual commit-refusal execution, without a canned V/H result.

No test proves a universal two-worker runtime, GC collection, SDK physical installation or broad atomicity across independent H/L/V and Activity. The independent source structure has only exact abort/retireExact cleanup; structural assertion counts are not substituted for this source reading.

## CI, remaining defects and next task

Final [run 36336023830/job 108666910312](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36336023830/job/108666910312), attempt1, fetched/checked out `67a2355b74b5d4ae5b7539796fddf675c9ab79c9`. Model interpreter **479/479 PASS**; full Android unit/Kotlin compile **PASS**; debug build **PASS**. Artifact upload failed only for storage quota, yielding overall workflow **FAILURE**. No quota-only rerun. The earlier `03965f45…` run 36335686097 is intermediate, not the exact final implementation evidence.

R1 final last-parent freshness, R2 worker raw retention/interchangeable body and R5 P/H returned-result adoption race remain OPEN. R3 bounded inherited-O custody guard is preserved, including new attachment-side H entries guarded against inherited O. Actual product physical attachment wiring, outside-O product drain handoff, real callbacks and device/provider execution remain OPEN. No OriginalPair/AcceptedLaunchScope, P.claimAssembly/HostIngress.compose, endpoint, delegate/slot install, C.enter, INIT/NEW or C FREE/root settlement was added. Product stays Fuel OFF, planning_dispatch=false, G6-ACTIVE OPEN, G6-EXEC OPEN, real-call authorization NO, C UNKNOWN_BASELINE, once/no-reuse NOT ENFORCED.

**Exactly one NEXT EXACT TASK: POST-D222 R4 EXACT ATTEMPT-TOKEN FAILURE CLEANUP INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
