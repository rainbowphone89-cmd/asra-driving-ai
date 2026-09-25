# D-159 — Failed inactive clear host-generation repair provenance

Date: 2026-09-25. Model requested: GPT-6 Sol / Medium. Scope: dormant SDK-free host guard source, ten deterministic JVM fake tests, exact-head CI and documentation only.

## Verdict and exact counterexample

**D-158 reactivation source defect repaired within the dormant host generation.** Before this change, ACTIVE with R1/C1 followed by `markInactive` whose clear threw retired C1 and removed the clear receipt, but `markActive` on the same original host returned `Applied(Unit)`. This reopened claim-null CURRENT and fresh `beginLaunch` despite uncertain owner cleanup.

Implementation head: `2c2ee41c870723722971eacec22f2ad8600969fe`. Only `LegacyHostGeneration.kt` and `LegacyHostGenerationTest.kt` changed in this implementation commit. The guard now holds a private `lifecycleClearFailed` fact, initially false, set when non-permanent clear throws or the original weak owner is missing. The same monitor guards state, claims, receipt and this failure fact. No method resets it. Successful later clear can publish truthful evidence of that later clear, but the fact continues to block `markActive`, `beginLaunch`, `bind`, `fail`, `checkBoundTrip` and CURRENT effects. Refusal/effect after poison is `CLEANUP_UNKNOWN` while inactive. The permanent invalidate path retains its absorbing semantics; successful destroy can publish its truthful receipt; release retains whole-generation disposal semantics. Neither a diagnostic Boolean permission nor a recovery API was added.

## Deterministic evidence

| New test | Result |
|---|---|
| Failed inactive clear, C1, fresh begin | INACTIVE, claim retired, receipt absent, reactivation refused, C1 and claim-null effect CLEANUP_UNKNOWN, begin/bind/fail mutation counters zero. |
| Partial owner clear then throw | Owner counter advances once, no completed receipt, no reactivation or new begin callback. |
| Fresh inactive first activation | Exact original host activates normally. |
| Clean pause/resume | C1 retired, old effect stale after clear; fresh C2 is CURRENT. |
| Prior successful pause then later failed pause | Earlier marker cleared at second transition; poison blocks resume, CURRENT and new begin. |
| Failure then later successful inactive clear | Later receipt may be truthful; poison still blocks resume, claim-null CURRENT and new begin. |
| Repeated activation | Three exact-host attempts refused; state remains inactive. |
| Destroy after poison | Truthful permanent clear leads to absorbing INVALIDATED; no revival. |
| Release after poison | Whole generation RELEASED; activation/effect/begin inert. |
| Missing weak owner on inactive clear | Explicit WeakReference.clear(), no GC timing; OWNER_UNAVAILABLE, no receipt, subsequent activation/CURRENT refused. |

The existing 30 D-157 tests are retained. The new count is 10, focused host tests 40; preserved relevant baseline 454, combined relevant 464; Android `@Test` inventory 509 including unrelated Fuel 45. No Android instrumentation, SDK/provider or device was executed by the new fake tests. Kotlin production guard still imports only `WeakReference`; no Android, SDK or B dependency was added. Existing callback and monitor discipline is unchanged.

## Exact implementation-head CI

Run **36140188953**, job **108087831645**, exact head `2c2ee41c870723722971eacec22f2ad8600969fe`.

Model contracts **479/479 PASS, 0 FAIL**; Android full unit **PASS**; debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** No CI rerun after documentation.

## Product and evidence boundaries

Product host caller **0**; MainActivity/KNApplication/adapter/coordinator/B guard refs **0**. Product adapter caller **0**, production readiness/B permit issuers **0/0**. Factory expressions remain legacy **3** plus dormant B **1** = **4**. These are structural unchanged-file counts inherited from D-158; only the two host guard paths changed.

App-wide once **OPEN / NOT ENFORCED**; Android recreation, delegate release, escaped SDK continuation cancellation and SDK reinit survival **NOT PROVEN**; SDK idle **NOT PROVEN**; real-call authorization **NO**. Release still disposes the **whole shared generation**, never a per-root context. Same-adapter contract, staged null/false NON-AUTHORITATIVE, capture-only terminal tails and prior bounded repairs are unchanged. MASTER/PHASE v1.5, versionName **0.5.21**, versionCode **50**, `planning_dispatch=false`, Fuel **OFF**. G6-ACTIVE **OPEN**, G6-EXEC **OPEN**.

## NEXT EXACT TASK

**GPT-6 Astra / Medium — POST-D-159 FAILED-INACTIVE-CLEAR HOST-GUARD REPAIR DESIGN / EVIDENCE AUDIT ONLY.** Independently audit D-158 counterexample closure, fresh activation, normal resume, monotonic failure and old/new receipts, preserved 30 regressions and remaining host guard defects. Decide whether delegate/escaped-SDK continuation ownership or renewed three-site placement audit is the smallest subsequent prerequisite. Do not wire MainActivity automatically.
