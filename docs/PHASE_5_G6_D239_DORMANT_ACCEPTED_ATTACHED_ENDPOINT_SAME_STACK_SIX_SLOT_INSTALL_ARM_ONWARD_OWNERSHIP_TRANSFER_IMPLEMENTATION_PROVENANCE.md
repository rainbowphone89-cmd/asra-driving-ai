# D239 — Dormant accepted Attached endpoint install/arm onward ownership implementation provenance

Date: 2026-09-28 UTC.
Repository: rainbowphone89-cmd/asra-driving-ai.
Verified input remote main: `280f5961ea0f1fc585d6ab5e6814400126c7097f`.
Final implementation: `db708bf3ad05de54d30a89b1b537b6777ae6ad46`.
Verdict: **PASS bounded source, model, Android unit/Kotlin and debug build.** Workflow overall FAILURE solely at artifact upload quota.

## Scope and exact chronology

Input→final implementation compare: only `MainActivity.kt` (+133/−24) and `OriginalRootLaunchCustodyTest.kt` (+260/−10). Production changes are inside the private dormant OriginalRootLaunchCustody and its imports. Core source, Gradle, KNApplication and product launch/callback bodies unchanged. Existing R1–R5 remain CLOSED bounded.

The accepted source still claims before capture, reads the exact KNDriveGuidance once through its fixed guidanceAccess, consumes the same candidate and adopts the returned Attached endpoint/binding before the next external seam. Compose alone brackets `scope.composing=true`; it is false while the scope remains active for install/arm. One WeakIngress proxy and one invocation-local LegacyGuidanceSdkSlotPort use that captured guidance. The single `Slots.install` returns Installed(receipt) before the separate single `Slots.arm`; receipt, proxy and port add no owner field. No second SDK guidance read, retry, async dispatch or product caller was added.

The private one-way cleanup disposition has precisely `NO_ENTRY` (default) and `ONWARD_ARMED_TRANSFERRED`. Arm true alone does not transfer. The immediate fence inspects the exact epoch (installed, armed, unrevoked, clean, lossMask0, start UNCLAIMED, presentation NOT_STARTED) and C (PREPARED, unconsumed, undisarmed, clean, no host/lineage loss) outside the owner lock. It reuses arm's last six slot readbacks and H/O/L/V/parent freshness; it does not call armFresh again or add an SDK/parent seam. The final owner-lock field comparison requires !retired, finalVisiting, NO_ENTRY, rawConsumed/capsule null, exact composeEndpoint/binding, no disposal/unresolved/H debt, exact A custody/pair/scope/endpoint slots, active noncomposing exact scope, exact pair key/root/claim/mode/weak W/trip/publication latch, exact endpoint binding and undetached ingress. Only then it writes ONWARD_ARMED_TRANSFERRED and releases the old composeEndpoint alias.

After publication, lexical scope closes and its A slot clears. Exact pair, endpoint and six same-proxy SDK fields survive; the endpoint capsule remains live. The final handler's ordinary retire clears local gate/continuation/commands/raw and own custody slot, without P.retire, C.disarm, H/O drain, endpoint disposal or pair clearance. Duplicate old-owner retire/dispose/drain sees the same disposition; drain returns ONWARD_NOT_OWNER, never a cleanup success. A successor field replacement is left untouched. C remains sealed PREPARED/unconsumed, H/O exact pending, epoch installed/armed/unrevoked. `claimFirstStart` remains null before C.enter.

Before the marker, including arm true followed by veto, NO_ENTRY remains cleanup owner. The accepted invocation keeps the exact port locally, denies the endpoint/C, runs one bounded `Slots.cleanup(binding, port)` all-six sweep, records any nonclean report as unresolved, then closes scope and uses D236 no-entry retirement. Slots may already have swept on install/arm failure; this outer sweep addresses late writes, not a retry. Foreign fields are preserved. No CleanupReport is treated as C FREE, original-launch receipt or root settlement. A fatal detach still executes the local sweep via nested finally.

## Deterministic tests and qualifications

Owner source count: **85→91 @Test**. Of the original 85 bodies, 83 remain unchanged; the D236 positive Attached-disposal contract is replaced by the onward success assertion, and the exact binding test now records the legitimate Slots-first detach/false subsequent owner detach as denied unresolved obligation, not a confirmed disposal receipt. Six focused tests were appended. Typed KNDriveGuidance Mockito accessors have six fixture-local backing values, including null cleanup. The positive genuine accepted chain checks read1, scope active/noncomposing during SDK property access, six identical proxy properties, endpoint capsule, pair/endpoint survivors, scope closure, epoch/C/H state, first-start denial, duplicate old-owner cleanup, successor preservation and no durable owner SlotPort/proxy/receipt field. Negative tests cover foreign install preflight, actual setter write-then-throw, arm reread foreign, setter-time exact pre-entry callback poisoning and late-write sweep, and callback after successful arm before entry. One post-arm marker veto test **models** the armed pre-marker owner snapshot by reflection because there is no natural external seam after arm; it tests the exact endpoint-slot replacement veto and a local core cleanup sweep, while the actual same-stack outer failure finally is source-proven. It does not claim execution of a natural arm-return→marker race.

An exact unexpected pre-entry callback can detach the endpoint and poison C; effects/START stay denied. After an onward handoff it can drop pair/endpoint publication while inert proxy SDK fields remain, and the old owner does not reacquire cleanup. This slice neither guarantees indefinite parked survival nor physical vendor lifecycle cleanup.

## Exact-head CI and limits

Intermediate `348962d5f114441c822907289a2482238c887664` failed production Kotlin compilation (`x.key` typo). Intermediate `3671fd78ca07d7e6e8afee22317685b7685685a0` compiled and ran 914 Android tests with one inherited assertion expecting a disposal confirmation after Slots-first detach; both are excluded from PASS evidence.

Final [run 36387296412 / job 108815264480](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36387296412/job/108815264480), attempt 1, checked out exact `db708bf3ad05de54d30a89b1b537b6777ae6ad46`: model **479/479 PASS**, Android full unit and Kotlin compilation **PASS**, debug build **PASS**. APK artifact upload **FAIL** because GitHub artifact storage quota was hit; overall workflow **FAILURE**. No quota-only rerun. These are bounded offline/CI claims, not SDK device or active product proof.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Production C UNKNOWN_BASELINE and once/no-reuse NOT ENFORCED. No C.enter, vendor INIT/NEW, START authorization, C FREE or root settlement was added; product delegate install/arm/entry remain dormant. R1 final admission, R2 execute-only worker, R3 inherited-O no-entry debt, R4 attachment transaction and R5 returned P/H adoption remain CLOSED bounded.

**Exactly one NEXT EXACT TASK: POST-D239 DORMANT ACCEPTED ATTACHED ENDPOINT / SAME-STACK SIX-SLOT INSTALL-ARM / ONWARD OWNERSHIP TRANSFER INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
