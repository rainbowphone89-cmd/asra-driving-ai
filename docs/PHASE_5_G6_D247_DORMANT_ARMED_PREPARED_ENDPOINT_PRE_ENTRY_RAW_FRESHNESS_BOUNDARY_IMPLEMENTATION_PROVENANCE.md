# D247 — Dormant armed/PREPARED endpoint pre-entry raw freshness boundary implementation provenance

Date: 2026-09-28. Requested model/reasoning: GPT-6 Sol / Medium.
Input main `800d886931ded0e0606dc7187d9ba5d07359200a` verified before changes.
Implementation [`2b270a0c2669183fea08becaee8e289c24e74d06`](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/2b270a0c2669183fea08becaee8e289c24e74d06).
Exact-head [Android Foundation run 36404534577, job 108869974446](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36404534577/job/108869974446), attempt1.

## Result and scope

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.** The run checks out exact `2b270a0c2669183fea08becaee8e289c24e74d06`, model tests479/pass479/fail0; compileDebugKotlin, compileDebugUnitTestKotlin, testDebugUnitTest and assembleDebug PASS. Upload debug APK fails only with `Failed to CreateArtifact: Artifact storage quota has been hit`. No quota-only rerun.

Exactly two implementation files: `LegacyGuidanceHostIngress.kt` +60/−0 and `LegacyGuidanceHostIngressTest.kt` +253/−4 (four removed lines are test fixture adaptation, not old test bodies). Old14 @Test bodies exact-preserved, new20 appended, final34 source @Test count. Test fixture adds configurable requested options, parked arm-only, local match hook and private method reflection; no production testing hook.

Production additions are private `preEntryCoreFacts(c)`, `preEntryCoreCurrent(c)`, `preEntryPendingCurrent(c)`, and `preEntryRequestedRouteOptions()`. The boundary has no production caller. RawCapsule and c.guidance/view/trip/host/owner remain private; only a D242 detached `ActiveGuidanceRequestedRouteOptions?` metadata copy is returned. No raw export/getter, guidance reacquisition, new lock/async work, scope recreation, PRE_ENTRY enum or shared Checkpoint change.

The exact non-port facts require same capsule reference, not detached, original lane, no inherited O monitor, D245 exact C matchesPreparedAttempt, installed+armed E with revoked=false/cleanupFailed=false/lossMask0/UNCLAIMED/NOT_STARTED, exact H CURRENT and L/V identity. Each `matchesLocal(c.host,c.owner,c.view,c.trip,this,key)` is bracketed by these facts. This uses the existing published endpoint and pair; accepted producer/current-scope dependency0.

After initial core check, fixed H.checkBoundTrip predicate tests exact owner and copies D242 options under H→O. Only Applied(true) with nonnull local copy proceeds. Then core recheck, parentMatches(c.view) with ordinary Exception denied, core recheck, exact H→O pending-trip check, core recheck, and a final H→O pending-trip check close reentrant O loss at the last local port seam. Metadata is invocation-local and discarded on every refusal. A fixed H predicate can retire a claim if its O read unexpectedly throws, per D244 qualification; no arbitrary caller callback runs there. A successful return is momentary observation, not a lease or vendor permission; later entry must revalidate within its own same-stack operation.

New deterministic cases cover: healthy parked and distinctive exact metadata fields; two fresh copies; unchanged C/E/H and pending O; no producer check; parent seam; local/pair mismatch; publication replacement; parent false/throw; reentrant parent C disarm; H loss; pending O loss; L replacement; V token retirement; detached endpoint; E revoke; C disarm despite armed E; old A versus fresh B current C; inherited O monitor; snapshot loss inside first H predicate; saved copy invalidated by parent O loss; consumed C duplicate denied without detach; reentrant local C loss; and final local O loss. The checker itself does not detach, consume, claim START, mutate epoch, call C.enter/vendor/FIRST/proxy recovery or six-slot cleanup.

## Bounded limits and next

This slice proves only a synchronous parked eligibility observation. No process-wide atomicity or reusable freshness receipt. No proxy recovery or physical six-slot cleanup, C.enter, vendor INIT/NEW, FIRST association, C FREE/root settlement or clean production baseline. MainActivity and custody files unchanged; R1 CLOSED bounded, R2 CLOSED bounded, R3 CLOSED bounded, R4 CLOSED bounded, R5 CLOSED bounded. Fuel OFF, planning_dispatch=false, production C UNKNOWN_BASELINE, product once/no-reuse NOT ENFORCED, G6-ACTIVE OPEN/G6-EXEC OPEN, real-call authorization NO.

Exactly one NEXT EXACT TASK: **POST-D247 DORMANT ARMED/PREPARED ENDPOINT PRE-ENTRY RAW FRESHNESS BOUNDARY INDEPENDENT AUDIT ONLY**. Selected, not started. STOP.
