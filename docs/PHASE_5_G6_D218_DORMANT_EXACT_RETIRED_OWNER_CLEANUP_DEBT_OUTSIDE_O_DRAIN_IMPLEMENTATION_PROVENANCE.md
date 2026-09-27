# G6 D218 — Dormant exact retired-owner cleanup debt / outside-O drain primitive provenance

## 1. Bounded verdict and pins

**Primitive implementation PASS, bounded.** The D217 owner-scoped debt, local denial and explicit zero-argument synchronous drain now exist in dormant custody. This is **not full R3 closure**: the other custody H entry sites have not received inherited-O guards. D215 R1/R2/R4/R5 remain unfixed; actual product handoff/liveness is open.

Repository `rainbowphone89-cmd/asra-driving-ai`. Task mode: GPT-6 Sol / Medium.
- Input D217 docs main: `3b08f26b5f4a30d8582e87cbae776517592e83ce`.
- First implementation: `72d89efa0612d706ca60f3b3031ebb785d89bb7a`, succeeded unit/build steps but superseded by stronger successor test. Its run36332705201/job108657583166 is intermediate evidence only.
- **Final implementation:** `6bf7739b305c1e6f326afec1d2f9b4c48d1dca5c`.
- Final [run36332984215/job108658368757](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36332984215/job/108658368757), attempt1.
- Frozen boundary: [D217 R3 design/evidence audit](PHASE_5_G6_D217_R3_INHERITED_O_MONITOR_EXACT_CLEANUP_POST_MONITOR_DRAIN_DESIGN_AUDIT.md). D216 remains NO-CHANGE SAFE STOP; it did not implement R1-R5.

Compare input→final implementation: exactly MainActivity.kt +148/-15 and OriginalRootLaunchCustodyTest.kt +152/-0. All production edits are inside the pre-existing D214 dormant block. The unchanged prefix before that block and suffix after it compare exactly with input MainActivity; six setters, 17 callbacks, product launch/lifecycle/voice/delegate bodies have not changed. All original 18 test bodies compare exactly; eight new methods yield 26 in that file.

## 2. Concrete source change

In MainActivity.OriginalRootLaunchCustody only:
- New `ExactHostCleanupDebt` is a private nested owner-scoped record with exact owner stamp, H process/generation, root, LaunchClaim and H-created original-owner marker. It contains no strong Activity/O/W/trip/driver/guidance, callback packet, lambda, resolver or successor. Fixed owner/attachment weak A/O references already existed before D218. No static/global debt registry or lookup was added.
- Finite acquisition state `NOT_STARTED → ACQUIRING → EXACT_RESULT` or `CLOSED_NO_CLAIM` is separate from cleanup `PENDING → ATTEMPTING → terminal diagnostic`. `markHostClaimAcquiring` is called before H.beginLaunch. In the normal adopted path, `offerReturnedHostClaim` identifies the one returned claim. A second offer of the same exact claim is idempotent; a different claim cannot overwrite debt. An ACQUIRING retired owner returns AWAITING_RESULT from an early drain and can subsequently accept a private exact result offer. The actual H-return-before-adoption failure branch is **not** wired to this offer: R5 remains open.
- `retire()` irrevocably publishes retired, detaches capsule, captures exact P/claim and clears command/reply/final-gate authority under owner lock. Gate.fail, P.retire and C.disarm(exact attempt) execute after releasing owner lock. A known adopted claim is recorded as exact debt. `drainExactHostCleanup()` is invoked synchronously on the retirement stack: under inherited exact O it returns PENDING_MONITOR without entering H; on an outside-O stack it attempts the exact cleanup. Raw capsule clear is in a finally tail. A later caller may explicitly invoke the same private zero-argument method on this exact retired owner.
- Drain first checks irreversible retirement, debt identity and one-shot state. It promotes only the existing original weak O and weak A to invocation locals. Missing originals return terminal BLOCKED_UNAVAILABLE; no current Activity/O lookup or substitution. `Thread.holdsLock(exactO)` preserves PENDING_MONITOR, including a nested inherited monitor after an inner synchronized exit. Only an outside-O caller reserves ATTEMPTING under owner lock; H is called after the lock is released. A second/concurrent drain cannot call H again.
- The single H call is existing ProcessOwner.fail(fixed H, exact claim, fixed root, original A/O) with an invocation-local callback that verifies exact O and calls O.failPendingLaunch(H-supplied launch number). No callback reenters owner or stores raw objects. H performs its own exact currentClaim/root/owner checks. Newer claim yields CLAIM_RETIRED refusal before O mutation.
- Applied(true) records EXACT_PENDING_CLEARED for that call. Applied(false) records NOT_CLEARED; Refused records stale/other diagnostic plus the exact Refusal reason; exception records FAILED_UNKNOWN. These outcomes do not authorize C.cleanupSucceeded, C FREE, root/S settlement, pair/scope/entry or SDK idle. No timeout/retry/post/thread/global queue was added.
- No drain leaves the owner denied and exact debt pending. H/O may still retain pending state; blocked cleanup is never presented as successful or as general raw retention release.

The primitive does not add a real product caller, physical attachment owner, lifecycle handoff, real driver or automatic outer monitor-exit hook. It does not claim all other H calls are protected. H begin/effect/bind/check elsewhere remain under D215 R3 until separately repaired.

## 3. Deterministic test evidence

Existing 18 original bodies remain verbatim. Eight new private-boundary tests execute with real H/O/P/C; fake transport controls only dormant driver, and reflection accesses the fixed private owner. No test fakes an H success result or waits for a deadlock.

| Added test stimulus | Actual bounded assertion |
| --- | --- |
| Inherited O with staged final gate | Retire and drain inside synchronized(exactO): retired, capsule null, gate failed, accepted0, debt pending; after exit H still has old claim and O pending trip; P retired, C exact attempt disarmed. |
| Outside-O drain | Same retired owner clears exact H/O pending once; second call ALREADY_ATTEMPTED; C remains PREPARED. |
| Nested O | Leaving inner synchronized(O) still yields PENDING_MONITOR; after outer exit exact one-shot cleanup succeeds. |
| Successor | Old debt held, new V token/owner/H claim and actual new O-bound pending trip created; old drain records CLAIM_RETIRED, leaves successor slot/token/H claim/pending trip intact; duplicate drain inert. |
| No drain | Debt outcome remains null; retired owner accepted0; H claim pending, C PREPARED/disarmed; no pair/scope/endpoint. |
| Original weak A or O missing | Exact weak reference cleared deterministically; BLOCKED_UNAVAILABLE, no H claim mutation/replacement, second attempt inert. |
| ACQUIRING gap model | Private reflection models returned claim not yet adopted, without production R5 wiring. Early drain AWAITING_RESULT; later same exact result offer accepted and drained once; different owner claim refused. |
| Structure | Debt fields have no strong raw A/O/W/trip/driver/guidance or lambda; drain has zero arguments; no per-owner cleanup queue/registry field. |

Coverage limit: R3-A begin under O and R3-B final effect/check under O remain future full-R3 integration evidence; this slice tests the retirement/debt/drain primitive. R5-P/H actual controlled return-adoption races are future work. The structural assertion does not establish general GC freedom or hostile reflection resistance.

## 4. Exact-head CI and qualification

At final SHA `6bf7739b305c1e6f326afec1d2f9b4c48d1dca5c`, the workflow metadata and checkout log show the exact commit fetched and checked out. Run36332984215/job108658368757, attempt1:
- Model interpreter `# tests 479`, `# pass 479`.
- Full unfiltered `gradle -p app/android :app:testDebugUnitTest --stacktrace`: `:app:compileDebugKotlin`, `:app:testDebugUnitTest`, BUILD SUCCESSFUL in 2m02s. This includes the 18 preserved and eight new methods; the log does not enumerate a total Android method count.
- Debug APK build: BUILD SUCCESSFUL in 28s.
- Upload debug APK: `Failed to CreateArtifact: Artifact storage quota has been hit`.
- **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** No quota rerun.

The earlier run36332705201/job108657583166 checked out `72d89efa0612d706ca60f3b3031ebb785d89bb7a` and also passed model/Android/debug with quota upload failure. Its test did not yet assert the successor O pending trip, so it is not the final implementation PASS evidence. No device, vendor/provider, APK deployment or SDK call occurred.

## 5. Unchanged authority and one next task

Product caller 0; real driver 0; pair/scope 0; compose/endpoint 0; delegate migration/Slots install/arm 0; C.enter/INIT/NEW 0. Pco/S/P/H/L/V/O/C core source and tests, HostIngress/OriginalAPort, KNApplication and Gradle unchanged. No C FREE or finishRoot.

OPEN ADAPTER: actual physical attachment/lifecycle/view removal; real callback-lane and voice/UI writer mediation; caller-owned outside-O handoff; pair/scope/compose and delegate/entry integration; clean baseline/C FREE/app-wide once.
OPEN EXECUTED EVIDENCE: independent primitive audit; full inherited-O H-entry guards; D215 R1/R2/R4/R5 schedules; real SDK request/callback identity, two-worker/device/audio/runtime and GC claims.

Product state: Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; SAME_CONTEXT/atomicity UNPROVEN.

Only this provenance and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md complete D218. Docs-only [skip ci]; final documentation SHA and verified remote main are reported after publication.

**Exactly one NEXT EXACT TASK: POST-D218 CLEANUP DEBT / DRAIN PRIMITIVE INDEPENDENT AUDIT ONLY.** Independently inspect the finite state, lock path, debt retention graph, exact H/O and successor behavior, test bodies and exact-head CI; documentation only. Do not automatically integrate all R3 entries or restart R1-R5 repair. Selected, not started. STOP.
