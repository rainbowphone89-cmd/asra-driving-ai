# D-153 — SDK-free terminal completion notification and tracked close-refusal cleanup provenance

Date: 2026-09-25. Scope: narrow adapter implementation and deterministic fake tests. Guarded starting remote main `bcb157a64b7545f9fa2f6f043b830e22a4c231b9`. Authoritative placement: [D152 audit](PHASE_5_G6_THREE_SITE_LEGACY_INTEGRATION_PLACEMENT_AUDIT.md) §6/§10.

## Source and bounded verdict

D153 source/test implementation head: **794e7848041bdc99c3c630f6d55df1eea3d080fe**. Changed source/test files:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapter.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyTerminalSettlementAdapterTest.kt`

The adapter adds `TerminalTail(root: LegacyRoot, reason: TerminalReason)` with fixed reasons `ZERO_CHILD_SETTLED` and `CLOSE_REFUSED_AFTER_CLEANUP`. `watchRoot(exactRoot, exactInitialStep, captureOnlyObserver)` binds the initial step on the same stable adapter. An adapter-local identity map carries that exact root to each coordinator-created child before external dispatch; it is not a global root registry. It accepts a trusted exact registered root/step pair; incorrect cross-adapter/mispaired caller input is outside the bounded placement contract. No SDK payload, Activity, permit or readiness enters the terminal result. A root-local one-shot marker is set before observer delivery, including failing delivery.

For normal zero-child `Operation`, notification is selected only after normal lexical return, first accepted reducer, handler return, any queue enqueue normal return and actual execution, and successful `finishCallback`/`finishStep` transfer of exactly zero children. That transfer removes the exact coordinator parent. Child-producing transfers only propagate root identity and dispatch descendants; no terminal notification. The final descendant emits the original root exactly once. Observer delivery runs outside operation, dispatch and coordinator locks. The adapter never calls `finishRoot`; the capture-only tail owner calls `finishRoot(tail.root)` later. Observer throws are swallowed one-shot, no tail captured by the failed observer in the fake, with the root still in the coordinator and reservation blocked. No removed step is recreated, no unrelated step is marked uncertain, and no retry is inferred.

On a close-refused actual factory commitment, the new predeclared `onNoInvocationCleanup` is owned before commitment. The claimed WorkStep stays live during handler and optional one-shot `CleanupQueue`; both enqueue normal return and actual action execution are required. Only then `finishStep(step, emptyList())` removes the parent, followed by `CLOSE_REFUSED_AFTER_CLEANUP` notification. Handler/queue/action throw or missing queued execution retains exact live or uncertain step. The factory expression is never invoked on refusal. `ordinaryWorker` passes the same predeclared cleanup through its enter/start-return barrier. The immediate factory null and staged factory/async null or worker false remain NON-AUTHORITATIVE; notification is the separate evidence. Non-close commit misuse still marks uncertainty; no commit-reason redesign.

## Deterministic fake test evidence

15 new D153 `@Test` methods were added. Old42 adapter tests remain. Focused total57; preserved relevant409 → combined relevant424; full Android `@Test` source454+15=469, unrelated Fuel45. These counts are from exact repository source annotations and inherited baseline, not a fabricated runtime test summary. Exact-head full Android unit passed in CI.

| Case | Bounded observed result |
|---|---|
| Callback before submission return | Parent still live, notification0 inside submit; after return parent removed and notification1. |
| Return before callback / absent callback | No tail until accepted zero-child callback; absent callback leaves root and call blocking. |
| Delayed queue / duplicate delivery | Notification0 until actual action; action once, tail once after enqueue return. |
| Synchronous action during enqueue | No notification before enqueue and handler return; one tail after all barriers. |
| Action then enqueue throws / missing action | Uncertainty or live step; tail0, reservation blocked. |
| MALFORMED_NULL / CONTRADICTORY | Uncertain, tail0. |
| Reducer/handler throw and callback-then-submit-throw | Uncertain, tail0; no early signal. |
| Child-producing G4 chain | Search, first factory, baseline and second factory: tail0. Final diagnostic settles zero children: original G4 root tail1. |
| Staged factory child | Public null remains non-authoritative; after dispatch normal return and staged terminal settlement, tail1. |
| D147 dispatch throw | Exact child uncertain, tail0. |
| Close before G4 factory #1/#2 | SDK submission count0; cleanup one; exact G4 tail after step removal. |
| Ordinary close-before-commit fake pending cleanup | SDK submission0, step live during delayed cleanup; action once; tail after step removal and queue return. |
| Missing refused-entry cleanup action | Step remains live, no tail, root finish/reservation blocked. |
| Cleanup handler/enqueue/action throw; action then enqueue throw | Exact step uncertain, no tail, root finish/reservation blocked. |
| Observer throws before capture | One delivery attempt, no captured tail or retry, removed parent but exact root still live and reservation blocked. |
| Observer reentry and R1/R2 | Old ingress inert, one R1 tail cannot finish active R2; only R2's own eventual tail permits finishing R2. |
| Worker start throw / body then start throw | Worker uncertain, no terminal signal. |

All old D147 exact-child throw targeting and D150 atomic returned-empty gate tests passed in the same full Android unit suite. Same-adapter mediation remains the accepted bounded placement precondition.

## Exact implementation-head CI and structural boundary

CI run **36114333892**, job **108004750574**, head **794e7848041bdc99c3c630f6d55df1eea3d080fe**:
- Model interpreter contracts **479/479 PASS, 0 FAIL**.
- Android full unit **PASS**.
- Debug build **PASS**.
- Artifact upload **FAIL — storage quota**.
- Overall workflow **FAILURE**.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

No artifact quota remediation and no CI rerun after the docs-only closeout. The initial implementation commit was followed by a test-only adjustment to make failed observer delivery explicitly capture no tail; the CI above belongs to the final exact implementation head.

Structural invariant from the two-file-only source/test diff: adapter product caller0, MainActivity integration0, KNApplication refs0, B bridge/gate/readiness refs0, readiness issuer0, B permit issuer0. Factory expressions remain MainActivity legacy3 + dormant B1 =4; no makeTripWithStart added. App-wide once **OPEN / NOT ENFORCED**; KNTrip cross-return lifetime **NOT PROVEN**; Activity recreation safety **NOT PROVEN**; SDK idle **NOT PROVEN**; real-call authorization **NO**. G6-ACTIVE **OPEN**; G6-EXEC **OPEN**; planning_dispatch=false; Fuel OFF; versionName0.5.21/code50; MASTER/PHASE v1.5.

D153 proves only SDK-free app-accounting terminal notification and tracked no-invocation cleanup in the deterministic fake/same-adapter contract. It does not prove MainActivity placement, SDK terminality, network/server idle, active A, readiness, B authorization, payload lifetime or lifecycle host safety.

## NEXT EXACT TASK

**GPT-6 Astra / Medium — POST-D-153 TERMINAL COMPLETION NOTIFICATION / TRACKED CLOSE-REFUSAL CLEANUP DESIGN / EVIDENCE AUDIT ONLY.**

Independently audit notification-after-settlement, child suppression, refused-entry cleanup barriers, missing/throw behavior, exact-root/cross-root and observer failure, D147/D150 preservation and any concrete residual defect. Select the next smallest prerequisite only then: payload/lifetime evidence, lifecycle-host guard evidence, or renewed three-site placement audit. No implementation or production wiring in that audit.
