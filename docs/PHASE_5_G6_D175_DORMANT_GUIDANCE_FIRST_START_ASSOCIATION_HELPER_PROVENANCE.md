# D-175 — Dormant guidance first-start association-only helper provenance

Date: 2026-09-26 KST. GPT-6 Sol / Medium. Source/test implementation; production integration remains dormant.

## Result and exact scope

Implementation verdict: **PASS bounded, conditional on the exact final CI result recorded below.** The first remote main gate matched `18ce9c1d7febb1bc462e260cbf5a33071352aecd`; its parent is D173 closeout `b7e124c997c8febf328e33d55a8c50e39b3d950e`, and its four changed files are documentation only. The D172/D174 selected helper design was implemented without modifying C/E/H/O, MainActivity, KNApplication, any adapter/coordinator/B code, workflow, model or version.

Implementation ancestry:
- `83ca9503ce6b35fc5845b313b81a98d249a33715`: adds exactly `action/LegacyGuidanceFirstStartAssociation.kt` and `action/LegacyGuidanceFirstStartAssociationTest.kt`.
- `aec8940dd4016cb304622021f63997c329cb7df0`: test-only addition of the artificial post-receipt history bracket. This is the exact final implementation/test head and CI subject.

The new `internal object LegacyGuidanceFirstStartAssociation` has no retained mutable instance state, monitor, registry, queue, Activity/view/SDK/host/O field or stored invocation closure. Its `Binding.reserve` seals one C Attempt/Identity in the same E reservation call and carries that fixed quartet. Failed sealing returns null; no API accepts a caller-selected E or StartClaim, or retargets the tuple. `Original` carries the original H process/generation/opaque LaunchClaim/root/host/O/trip plus guidance/view/lineage raw evidence only on the caller's synchronous invocation stack. The trusted app freshness callback authenticates those original raw objects; C marker identity alone is not claimed to certify a Kakao callback. The helper never retains an Original or callback. An Outcome contains only a bounded code and optional H refusal/effect enum, no raw graph, StartClaim, Throwable or delivery capability.

## Exact synchronous order

1. `E.claimFirstStart()` is the first mutation inside associate. A null claim returns CLAIM_REFUSED with SDK read0, O begin0, H bind0, C START0. The private claim remains local to the call.
2. With the claim held, `C.matchesConsumedAttempt`, E.inspect IN_PROGRESS/armed/installed/no loss/revoke/end/cleanup failure, exact H.effectAtDelivery CURRENT and the invocation-local app freshness callback are checked. C/E/H are checked again after the callback to contain its possible reentry. Stale pre-begin evidence permanently rejects the exact E claim without O begin.
3. `original.owner.beginLiveEvent("GUIDANCE_START_ENTRY")` opens the original event scope; every following path runs `original.owner.endLiveEvent()` once in finally regardless of later H staleness.
4. `readObservation` runs outside C/E/H/O monitors and supplies app-side ActiveGuidanceSdkObservation. Throws are caught and permanently rejected. Trip must be readable/present/non-null and identical by `===` to the original. Goal must be VALUE and supported scalar projection complete, including nested read states. Vias VALUE is iterated and copied into an ordinary list of supported scalar POIs; READ_ERROR/UNSUPPORTED reject. SDK_NULL retains its state and only O's original explicit-empty manifest accepts it. routePriority/routeAvoidOptions READ_ERROR reject; readable contradictions reach O and return false; SDK_NULL/UNSUPPORTED retain bounded unknown meaning. Remaining diagnostics alone do not reject.
5. Copied goal/vias/configuration wrappers and typed immutable scalar projections are frozen before entering H/O. No vendor collection/equality object is passed under H/O. Post-read C/E/H and original app guidance/view/lineage freshness are rechecked after the final external read/copy seam. Callback refusal or throw permanently rejects before destructive H/O association.
6. Exact `H.ProcessOwner.bind` uses the original generation/claim/root/host/O. Its fixed mutation only checks `O.isCurrentPendingLaunch(number, originalTrip)` and, if true, calls `O.onGuidanceStarted` with the frozen data. No supplied getter, user callback, E/C operation, post, UI or forwarding occurs under H→O.
7. H Refused maps to HOST_REFUSED with bounded H reason; MUTATION_FAILED maps separately. Applied(false), including D173 final observation exhaustion, maps to ASSOCIATION_FALSE. H's existing retireOnFalse retires the exact LaunchClaim. All pre-association failures call E.rejectFirstStart with existing REQUIRED_READ_FAILED or ASSOCIATION_FALSE reason; no C START or retry.
8. Applied(true) is followed immediately, without callback/getter/log/post/freshness seam, by `E.recordAssociationSucceeded(privateStartClaim)`. Receipt refusal returns RECEIPT_REFUSED without C START. Receipt acceptance alone permits `C.observe(exactAttempt, exactIdentity, START_OBSERVED)` outside E/H/O locks; its Boolean flows unchanged into `E.commitStartHistory`. Observe false becomes OBSERVE_FAILED. An unexpected observed=true/commit=false revokes further ingress and returns HISTORY_COMMIT_FAILED without inventing rollback. Committed history returns HISTORY_COMMITTED, which is not presentation authority.
9. Finally closes exactly the captured O event. There is no forwarding/UI/audio/recognizer/root/B/Fuel interface or SDK import in the helper.

The same serialized app delivery lane from D167/D172 is still a caller/integration precondition. The helper does not implement a proxy, HostIngress, off-lane concurrency handling or production lane enforcement. H.bind true→E receipt contains no external seam. An artificial off-lane loss before receipt can still make current E refuse; this is not supported production completed-association history.

## Test evidence and limits

The new test file has **15 @Test methods**. Fixtures use actual C.isolatedCleanTestRealm **in tests only**, role markers, prepare, Binding.reserve, six reported setter attempts/returns/exact readbacks, finishInstall, arm, C.enter, real H.ProcessOwner and opaque claim, actual O beginLaunch/bindPendingTrip and copied fake observations.

| Group | Direct evidence |
|---|---|
| Claim first | PREPARED, armed but not consumed, consumed but unarmed deny before read/begin; duplicate/reentrant loser reads0; artificial two-thread claimant contention has one reader/winner. The thread race tests C/E core arbitration, not production off-lane delivery. |
| Required reads | Throw; trip READ_ERROR/absent/wrong reference; goal outer/nested failure; vias READ_ERROR/UNSUPPORTED; two option READ_ERROR cases all reject before H mutation, E REJECTED, C START false and balanced scope. |
| Association semantics | SDK_NULL vias with explicit-empty succeeds; nonempty rejects; readable option contradiction rejects; remaining distance/time READ_ERROR/UNSUPPORTED alone permits normal association. |
| Freshness and H | Read-time E HOST/VIEW/CLAIM/LINEAGE loss, guidance stale, revoke and end all stop before association; pre-begin stale reads0. Actual H claim supersession during read is caught. Actual inactive/wrong host/retired claim/wrong root states map to HOST_REFUSED before read. A genuine H.bind Refused after the final H CURRENT check is a defensive source mapping, with no same-lane interleaving seam to force it; no fake hook is inserted inside H. |
| D173 boundary | MAX-2 through actual helper→H.bind→O returns ASSOCIATION_FALSE, H CLAIM_RETIRED, E REJECTED, C START false, presentation NOT_STARTED. MAX-3 returns HISTORY_COMMITTED, exact H CURRENT, E COMMITTED, C START true. |
| Order/locks/effects | Callback trace sees precheck before event, read within event, postcheck after read; terminal E/C/H facts and source order establish bind→receipt→observe→commit→finally. Test-only reflection checks copied read runs while no C/E/H/O monitor is held; source checks H→O only. No production trace hook, forwarding/effect callback or raw retained field is added. |
| Artificial post-receipt bracket | Test directly composes actual H/O/E/C, accepts E receipt, then injects each E HOST/VIEW/CLAIM/LINEAGE loss or end/revoke before C.observe/commit. Exact history commits but presentation remains non-ACTIVE and claimDelivery null. This is a controlled core bracket, not a callback seam in the production helper. |

The suite does not execute actual Kakao getter/callback, Android Activity lifecycle, a six-interface proxy, product lane serialization, physical SDK drain/idle or presentation. No production helper caller exists. Defensive OBSERVE_FAILED/HISTORY_COMMIT_FAILED/RECEIPT_REFUSED paths are source-mapped; fixed exact C/E tuple and no allowed same-lane external seam make some of them unreachable in a normal fake success run without injecting an unsupported callback/reflection fault. No fake result is promoted to real runtime authorization.

## Counts and exact final-head CI

Fresh tree: 35 main Kotlin files, 28 test-source Kotlin files (27 Test.kt plus one fixture). New helper tests15; old O24, H42, C46, E36 unchanged. Android @Test **611** (596+15), unrelated Fuel45, relevant566. C/E-focused82 unchanged. No separate local focused/relevant-only run: this Work image has no Gradle/Android SDK. Source/test commit(s) preceded this documentation closeout.

Exact final implementation SHA: `aec8940dd4016cb304622021f63997c329cb7df0`. [CI run](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36216949428) / job `108334687503`: checkout exact `aec8940dd4016cb304622021f63997c329cb7df0`; Model contracts 479/479 PASS, 0 FAIL; Android full unit PASS; debug build PASS; artifact upload FAIL — storage quota; overall workflow FAILURE. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**. The earlier intermediate head `83ca9503ce6b35fc5845b313b81a98d249a33715` has a separate CI run; its passing unit/build steps do not substitute for the final head.

## Product state and successor

Fresh structural comparison against D174 shows exactly the two new helper source/test paths before docs. All original main/test Kotlin blobs are unchanged. C/E/helper **product callers0/0/0**; MainActivity/KNApplication helper/epoch refs0; actual Kakao proxy0 and HostIngress0. Direct Activity delegate setters6; INIT1/NEW_DESTINATION1; direct startWithTrip0/startWithoutTrip0; legacy factories3+dormant B1=4. Canonical production ownership UNKNOWN_BASELINE; product no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO. G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF; versionName0.5.21/code50. MASTER/PHASE unchanged.

Exactly one NEXT EXACT TASK: **GPT-6 Astra / Medium — POST-D175 DORMANT GUIDANCE FIRST-START ASSOCIATION-ONLY HELPER DESIGN / EVIDENCE AUDIT ONLY.** This task is selected but not started. No implementation follow-on, SDK/provider/device, AWS/secrets/quota action, quota rerun, production wiring or real-call permission is inferred from this helper. STOP.
