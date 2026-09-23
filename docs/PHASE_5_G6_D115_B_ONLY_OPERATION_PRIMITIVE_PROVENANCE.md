# Phase 5 G6 — D-115 observer-owned fake B-only operation primitive provenance

Date: 2026-09-23. Guarded initial main: `891e0e06fef6e2af1cf9b4511f486658661c6bf2`. Final implementation commit: `4a9f56067491aba90005c1dc1f98b8f2d8e7288c`. Version 0.5.21/code50 unchanged. MASTER/PHASE v1.5 and GPT-6 model policy unchanged.

## Verdict and scope

**SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.** Only D-114 §8 is implemented. `ActiveGuidanceObservationState` now owns one private, exact-profile B/TRIP_CREATE fake operation; `BOnlyFakeOperation.kt` defines neutral immutable callback facts, a nonblocking atomic first-response mailbox, fake-only executor interface and sanitized detached results. Concrete executors exist solely in `BOnlyFakeOperationTest.kt`. There is no real SDK factory adapter, invocation path, MainActivity connection, SDK POI/trip construction, route/V successor or automatic entry.

The previous D-113 offline O/D/list/csId eligibility remains bounded and unchanged; this source never constructs that graph and does not establish factory acceptance. No current or synthetic S is required. Full Fuel request still requires station S and rejects DEFAULT/CURRENT_LIVE.

## Exact owner and operation protocol

The retained authority chain is the single observer monitor → exact current D-107 live lease/token/record → exact D-111 B profile/token/record → private `BOperation` with a fresh opaque object token and exact handle identity. No numeric operation nonce was introduced. A caller-provided status, Boolean, copied record, generation, side or operation cannot mint authority. Side and operation are fixed B/TRIP_CREATE. The owner retains `consumedBProfile` until supersession/parent retirement so a terminal result cannot trigger another invocation for the same profile.

`startBOnlyFakeOperation` checks exact private handles and retained record identity, then executes the existing D-111 profile preflight inside the same reentrant observer monitor. After successful preflight it installs an operation and consumes the profile. A final clock/owner/event/deadline check is the last external seam; it then marks invocation consumed and invokes the injected fake executor synchronously in that owner turn. No post-check queue, UI callback or graph construction exists. The monitor is released when the fake invocation returns or throws; it never waits for an asynchronous callback.

The operation's mailbox uses atomic first-response reservation, accepts only copied immutable Booleans (error present, trip present, active top-level alias, context approved), and never acquires the observer monitor in callback ingress. Synchronous completion stays provisional while invocation is active. Normal return permits owner reconciliation; an invocation Exception after a provisional callback discards it and fails the exact still-current operation as `INVOCATION_EXCEPTION`. Throw-before-callback also retires the mailbox so a late response drops. Async completion requires an explicit fake owner drain; it cannot publish from callback ingress. The first response wins, including an error or malformed response. Duplicate/stale completion drops and cannot rescue a failed first result.

The neutral callback policy is: no error + trip present = fake diagnostic candidate, subject to exact authority/context/nonalias/deadline checks; error only = `FACTORY_ERROR`; error + trip = `ERROR_WITH_TRIP`; neither = `MALFORMED_NULL_RESPONSE`. Alias and context refusal fail `ACTIVE_TRIP_ALIAS` or `CONTEXT_NOT_APPROVED`. These are fake-only control-flow facts, not observations of actual KNTrip behavior. The positive result is `B_FACTORY_OPERATION_FAKE_COMPLETE_DIAGNOSTIC_ONLY / FAKE_STATE_MACHINE_ONLY`, never real factory acceptance.

Before fake invocation and at owner reconciliation, the unchanged parent epoch/deadline is enforced with `now < deadline`; there is no callback grace or new time budget. Exact deadline, rollback, epoch mismatch and clock exceptions fail closed. No callback can remain pending beyond the inherited deadline once an owner drain/timeout occurs. ANY existing owner event (including equal location and unchanged route), parent/profile supersession, clock/counter failure and lifecycle/reset/new launch retire operation usability. A stale callback, timeout or old catch/finally cannot clear or fail a newer operation. Terminal results and detached diagnostics grant no authority.

Only neutral facts cross the callback boundary. The result's sanitized diagnostic and its `toString` exclude coordinates, destination IDs, SDK references, opaque tokens/identity hashes, raw exception text and thread IDs. All results declare `planning_dispatch=false`, `execution_authorized=false`, `factory_acceptance_proven=false`, Fuel OFF, SAME_CONTEXT_UNPROVEN and atomicity UNPROVEN.

## Tests and static verification

The new focused test file contains **22 compiled `@Test` cases**, and the exact-implementation Android unit step succeeded. They cover exact/foreign/copied/tampered/stale input, single consumption and same-turn preflight, preflight/event zero-invocation, synchronous provisional return, delayed/other-thread callback ingress, simultaneous duplicates and malformed-first, callback-then-throw/throw-before-callback, full nullable matrix, alias/context refusal, all event families, parent/profile supersession, deadline/rollback/epoch/exception/no-callback timeout, reentrant/concurrent starts, no retry/route/V and sanitized output. The other-thread test waits only after the start turn returns; source-level atomic mailbox design provides the nonblocking owner boundary. It is not physical SDK thread evidence.

Preserved relevant inventories: D-113 13; D-111/D-109/D-107 39; D-105/D-103 35; D-101 29; D-093 16; D-094 15; D-095 26; D-097 24; observer 21 = **218**. Combined with the new 22 = **240 relevant cases / 0 FAIL**, by unchanged compiled `@Test` inventory plus successful Android unit execution, **not a testcase-by-testcase CI transcript**. No focused direct local harness or APK test was run.

Tree comparison from guarded main to implementation shows exactly three changed/new files: `ActiveGuidanceSnapshot.kt`, `BOnlyFakeOperation.kt`, `BOnlyFakeOperationTest.kt`. Static scan of changed/new source and tests finds zero new `makeTripWithStart`, real KNSDK executor, KNPOI/KNTrip construction, `routeWithPriority`, routeConfig/useMultiRoute setter, provider/search, Opinet/Kakao REST, guidance/waypoint mutation, Fuel activation or `planning_dispatch=true`. This check is bounded to changed files; historical Phase2 navigation code is untouched.

## CI and intermediate correction

Initial implementation `6c5c3b73528cdf76933baae2e03306ea7ea86d8a`, run [35881158269](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35881158269), had model PASS but Android unit compile FAIL: three new calls passed B profile record to `liveClockValid`, which requires the inherited live lease record. Corrected these calls and sanitized `toString` in the final implementation; this intermediate run does not qualify a PASS.

Final exact-head [run 35881465689](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35881465689), job 107250699201 at `4a9f56067491aba90005c1dc1f98b8f2d8e7288c`:

| Step | Result |
|---|---|
| Model interpreter contracts | PASS |
| Android `:app:testDebugUnitTest` | PASS; `BUILD SUCCESSFUL in 1m 20s` |
| Debug APK compile | PASS; `BUILD SUCCESSFUL in 26s` |
| Artifact upload | FAIL — logged `Artifact storage quota has been hit` |
| Whole workflow | FAILURE |

No quota remediation, APK download/install or physical evidence. D-113 run 35873838009 remains model/unit/compile PASS bounded, upload quota FAIL, overall FAILURE; its 13/218 inventory evidence remains unchanged.

## Remaining gates and one successor

The next single slice is a **post-D-115 operation primitive source/CI design/evidence audit**. It must independently inspect same-owner handoff, reentry, mailbox races, invalidation and deadline semantics before selecting the next prerequisite. The later disabled real adapter, its post-implementation review, exact one-call authorization with executable provenance and separately authorized `makeTripWithStart` characterization remain unstarted. Static pinned callback main posting does not prove KNTrip getter affinity or post-callback lifetime; no raw KNTrip queue hop or getter readback is approved.

G6-ACTIVE OPEN. G6-EXEC OPEN. planning_dispatch=false. Fuel waypoint mutation/execution OFF. Active KNTrip untouched; fresh B != active A; A-remain non-arithmetic; SAME_CONTEXT_UNPROVEN; atomicity UNPROVEN. Configuration/options remain UNAPPLIED_PROVENANCE_ONLY. Drive Awareness PLANNED / INACTIVE.
