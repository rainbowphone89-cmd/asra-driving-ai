# Phase 5 G6 — D-103 offline fake async planning coordinator provenance

Date: 2026-09-22  
Status: SOURCE / TEST / CI PASS (bounded)  
Implementation head: `1c482d47c1d40af07d2b97d369db0ac6cee2129b`  
GitHub Actions: [35754776064](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35754776064) — **SUCCESS**  
Version: `0.5.21`, versionCode `50` (unchanged)

## Verdict

D-103 implements only the offline fake-executor planning-operation/callback coordinator frozen by D-102 §§4–8/10. It is owned by the existing D-101 `PlanningRequestCoordinator`, uses the same injected owner guard and requires the exact current private handle/record/lease relation. D-101's synchronous `Attempt` remains separate.

The positive result is bounded to `PAIR_MECHANICS_COMPLETE` with evidence `FAKE_STATE_MACHINE_ONLY`. It proves the tested fake state-machine, ownership and callback-reconciliation mechanics only. It is not a real KNTrip/KNRoute, planning, route-quality, active-baseline, same-context, recommendation or execution PASS.

## Private operation authority and sequence

One owner-lifetime nonwrapping operation nonce and one opaque operation object bind the current run, request generation, expected B/V side, expected create/route operation and exact state. The callback closure captures that object; caller-supplied numeric generation/side data cannot manufacture authority. The current expected object installs before fake invocation.

An immediate callback reserves its slot once and stores only a neutral fake response envelope. It cannot recursively issue the next operation while the invocation frame or drain is active. Normal invocation return permits the iterative drain to validate and advance exactly once. If invocation throws after a synchronous callback, the provisional response is discarded and the still-owned exact request fails `INVOCATION_EXCEPTION`; no successor operation starts.

The only positive order is:

1. B fake trip creation;
2. B fake preparation/readback and exact shape check;
3. B fake route response;
4. V fake trip creation;
5. V fake preparation/readback and exact shape check;
6. V fake route response;
7. final D-101 preflight;
8. `PAIR_MECHANICS_COMPLETE / FAKE_STATE_MACHINE_ONLY`.

B uses copied O→D with an empty stop list. V uses the same copied O/final D/configuration/useMultiRoute and exactly one copied S. B and V receive independent opaque fake trip tokens. Active-trip alias, B/V alias, wrong owned-trip route binding, any O/D/S/config/useMultiRoute mismatch, null/error/malformed response or fake preparation/readback exception fails current only.

Every route metadata entry must be well formed with readable priority and avoid options. Exactly one route must match the request-bound priority + avoid pair. Zero match, multiple matches or any unreadable entry fails; well-formed nonmatches may coexist. Accepted metadata and response lists are copied. There is no first/shortest/fastest fallback and no distance/time field or arithmetic.

## Invalidation, time and failure behavior

D-103 attaches fake-run retirement to D-101 invalidation, request retirement and counter-failure paths without exposing the lease. Operation failure targets only an exact still-current handle/record/lease. Old catch/finally/callback/timeout work cannot fail or clear a replacement.

The same finite D-101 monotonic deadline and clock epoch are rechecked before every issue, during completion validation and before final publication. Exact deadline expiry, backward time or epoch change invalidates. ANY location update, unchanged route check and every other frozen D-101 event immediately retire pending authority and clear side results. Late callbacks are duplicate-first or stale drops and never revive a run. Completion followed by invalidation becomes unusable.

Operational `Exception` is sanitized as typed invocation/callback failure only while captured exact ownership remains. Fatal VM `Error` is not caught. Operation nonce exhaustion is terminal for the coordinator lifetime and does not wrap or reset through a new request. Existing D-101 request/attempt/event exhaustion behavior remains covered by preserved regressions.

## Verification

The local pinned Kotlin/JUnit harness compiled the changed production/test source against KNSDK `1.12.8-hotfix02` classes and executed:

| Suite | Result |
|---|---:|
| D-103 fake async coordinator | **27 PASS / 0 FAIL** |
| D-101 request boundary | **29 PASS / 0 FAIL** |
| D-093 supported D | **16 PASS / 0 FAIL** |
| D-094 origin conversion | **15 PASS / 0 FAIL** |
| D-095 route configuration | **26 PASS / 0 FAIL** |
| D-097 S admission | **24 PASS / 0 FAIL** |
| ActiveGuidanceSnapshot observer | **21 PASS / 0 FAIL** |
| Combined actual harness total | **158 PASS / 0 FAIL** |

D-103 coverage includes synchronous and delayed callbacks, a deterministic other-thread callback, installed authority/nonrecursive drain, duplicates and malformed-first no-revival, all four invocation-throw and callback-then-throw positions, callback/preparation exceptions, reentrant start/admission/preflight/invalidation, every frozen event, ANY-location and unchanged-route invalidation at all four waits, supersession and stale timeout, deadline/clock edges, final-preflight invalidation, active/B/V aliases, B/V shape/config/useMultiRoute mismatch, route null/error/malformed/zero/one/multiple match cases, caller list mutation, operation-nonce exhaustion, post-completion invalidation and sanitized diagnostics.

Static inspection of D-103 changes found no `makeTripWithStart`, `routeWithPriority`, KNTrip/KNRoute construction, provider/search/Opinet call, MainActivity wiring, guidance/waypoint mutation, numeric route arithmetic, `planning_dispatch=true`, execution authorization or Fuel activation. The only KNSDK imports remain D-101's existing typed priority/avoid validation.

GitHub Actions run 35754776064 passed model-interpreter contracts (**479 PASS / 0 FAIL**), Android unit contracts, debug compilation and artifact upload. Automatic artifact `ASRA-debug-v0.5.21`, ID `10706874492`, 48,594,116 bytes, digest `sha256:b5eed02821af7b5936b345e71d7669f5ef1f6ac3a26bd6aaea67e92bf999668d`, is a workflow by-product only. No local APK, installation or physical evidence was produced.

## Preserved boundaries and remaining OPEN

No real executor or live entry point exists. Default/current/live D-101 admission still rejects. The active KNTrip is never touched. The D-097 synthetic fixture remains test-only and is not approved for SDK route calls. Trusted live observer-owner/private-lease integration, unique active-route authority, reviewed routeable fixture/call scope, real factory/config/route/alias/callback behavior, current provider-native S, physical mechanics and all interpretation/execution qualifications remain OPEN.

Fresh B is not the current active remaining baseline. A-remain is independent non-arithmetic diagnostic metadata. Shared traffic/map/engine revision, departure epoch, effective options and directional origin remain unproved. Heading/time/accuracy remain UNKNOWN. `SAME_CONTEXT_UNPROVEN`, `atomicity=UNPROVEN`, G6-ACTIVE OPEN, G6-EXEC OPEN, `planning_dispatch=false`, Fuel waypoint mutation OFF and Fuel execution OFF remain unchanged.

The v1.4 master/phase additions and `ASRA_LEARNING_DATA_FLYWHEEL.md` were read and preserved unchanged; no conversational-learning or data-flywheel implementation was included in D-103.
