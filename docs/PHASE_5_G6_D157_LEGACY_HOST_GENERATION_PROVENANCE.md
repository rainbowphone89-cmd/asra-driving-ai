# D-157 — SDK-free legacy host-generation guard provenance

Date: 2026-09-25. Scope: exactly one dormant Kotlin/JVM host-generation boundary and deterministic fake lifecycle tests. The authoritative [D156 design/evidence audit](PHASE_5_G6_LEGACY_ROOT_HOST_GENERATION_LIFECYCLE_AUDIT.md) controls the boundaries; no production Activity/SDK wiring was performed.

## Result

**Verdict: bounded SDK-free SOURCE / FAKE TEST / CI UNIT+COMPILE PASS.** The implementation serializes exact original-host/owner/launch-claim mutation and invalidation. It does not prove actual Android recreation, delegate release, SDK-owned continuation cancellation, SDK reinitialization survival, app-wide once or real SDK call authorization.

First directly guarded main: `68f28dcb238747d296b4c2ce84ae15c2b116f429`, matched before editing. Stage A created only:

- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyHostGeneration.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyHostGenerationTest.kt`

First implementation commit `f953f2b9f4c0f163ff007a500cac22ba5524c6a9` encountered a Kotlin compiler error due to a line break after `return@synchronized` in `clearLifecycle`; CI run `36136126495` job `108074511421` stopped at Android unit compilation. A one-line source-only correction produced the **exact final implementation/test head `1c4235a9b54c728615ed4e225172bdf077929214`**. There were no test changes after the first source/test commit.

Final exact-head CI: [Android Foundation run 36136417338](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36136417338), job `108075468011`. Model contracts **479/479 PASS, 0 FAIL**; Android full unit **PASS**; debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**. Quota was not remediated. The docs-only stage does not rerun CI.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Preserved relevant baseline **424**, D157 new focused `@Test` **30**, combined relevant **454**; full Android `@Test` **499** (= prior 469 + 30), unrelated Fuel **45**. The 30 cases below use JVM fake host/owner objects, not Android instrumentation. CI successfully executed the full Android unit suite; its workflow does not emit a per-test aggregate count, so annotation inventory is reported separately from the passing Gradle task.

## Process/host/claim model

`ProcessOwner` has no host registry. A fresh owner instance models a fresh process realm; only its own generations are accepted. `attach(host, owner)` creates a distinct opaque generation with an initial `ATTACHED_INACTIVE` state. The generation retains weak host and original-owner references and a separate strong opaque owner marker, not the host or owner graph. An exact `AppWideFactoryAdmission.LegacyRoot` and the returned launch generation are bound to a fresh reference-identity `LaunchClaim`. Numeric generation alone cannot authorize work. All eligibility uses identity (`===`), the exact original weak referents and one short host monitor.

State transitions: `INACTIVE→ACTIVE→INACTIVE` for the same surviving generation; `ACTIVE/INACTIVE→INVALIDATED` irrevocably. `markInactive` retires the current claim and performs the explicitly supplied deterministic original-owner discontinuity. `markActive` cannot revive a retired claim. `invalidate` marks the token invalid and retires its current claim **before** clearing the original owner under the same monitor; completed clearing records a private fresh marker. A throw or missing weak owner leaves ineligibility intact without fabricating a clearing receipt. Repeated destroy does not run owner clearing twice. `release` removes both weak slots and the current claim and makes all late access inert.

A new successful guarded begin retires the old claim before calling the deterministic owner begin mutation, then publishes a fresh claim only on valid positive launch generation. A failed/thrown begin leaves no usable claim. `bind`, `fail`, and read-only bound-trip predicate require the exact current claim/root/owner/host. They never invoke the supplied owner mutation for a stale claim. Fail retires its claim; a rejected bind retires its claim; a false read-only predicate does not. This preserves the special risk in current `bindPendingTrip`/`failPendingLaunch`, which invalidate authority before checking generation.

Lock order is **host guard → short deterministic owner mutation (future observation monitor)**, never inverse. No SDK, provider, routing, guidance, posting, UI, external callback, TerminalTail observer, sleep, wait or join is part of the core's own critical section. Mutation callbacks are trusted **only** for exact synchronized owner state; this public Kotlin function type cannot enforce the caller's discipline at runtime. No supplied fake in these tests performs an external effect under the guard. `effectAtDelivery` returns a diagnostic for the **actual** execution point, including CURRENT, HOST_STALE_CLEARED, CLEANUP_UNKNOWN, UNAVAILABLE and identity/claim refusals. CURRENT is not a transferable lease or permission to perform a later effect. No SDK readiness, B permit, process SDK-lineage authorization or delivery settlement is issued.

Only a completed exact lifecycle clear **after** that claim's creation yields HOST_STALE_CLEARED for an old ordinary claim. Weak-owner disappearance or a throwing clear yields unavailable/unknown, never cleanup success. G4 needs no launch claim; an actually delivered action can observe HOST_STALE_CLEARED and perform an app-level diagnostic no-op. Host invalidation alone does not deliver the action or settle an adapter obligation.

This core is dormant: product caller **0**; MainActivity/KNApplication/adapter/coordinator/B references **0**. Same SDK lineage remains a separate placement prerequisite; no fake SDK lineage marker becomes readiness. Future MainActivity placement must never carry CURRENT to another turn, perform external effects while holding the monitor, or infer SDK cancellation from a token change.

## Deterministic fake test map

| D156 case | New `@Test` evidence |
|---|---|
| 1 | active A callback mutates exact A fake owner. |
| 2 | invalidate before callback prevents bind. |
| 3 | callback wins; exactly one mutation then clear. |
| 4 | invalidation wins; callback mutates zero times. |
| 5 | B created after A destroy never receives A callback mutation. |
| 6 | G4 actually delivered stale diagnostic observes HOST_STALE_CLEARED; enqueue alone does not. |
| 7 | well-formed ordinary success after completed clear is stale eligibility with zero binds; malformed classification stays outside core. |
| 8 | ordinary error after destroy skips harmful fail, including against B. |
| 9 | queued route callback delivered after destroy does not start guidance. |
| 10 | queued guidance effect delivered after destroy assigns no fake delegates/effect. |
| 11 | pause/resume uses same generation and retires old claim. |
| 12 | resume does not restore old launch; new root can get fresh claim. |
| 13 | repeated destroy/activate/inactive cannot revive generation or clear twice. |
| 14 | two roots share invalidation without a root registry. |
| 15 | invalidating A leaves same-process B independent. |
| 16 | structural fields contain two WeakReference slots and no strong fake host/owner fields; deterministic weak detach, no GC timing. |
| 17 | accepted-but-dropped fake action has zero deliveries. |
| 18 | throwing/rejected fake submission has zero completed effects. |
| 19 | fresh process owner rejects old generation and claim. |
| 20 | fake SDK-lineage change with owner discontinuity cannot revive old claim; SDK lineage itself is not authorized by this guard. |
| 21 | capture-only fake terminal notification leaves guard unchanged; release happens separately. |
| 22 | newer launch rejects old bind/fail before owner mutation; new claim still works. |
| 23 | false read-only bound-trip predicate does not invoke harmful fail or retire current claim. |
| 24 | deterministic missing original-owner referent without receipt is unavailable/unknown. |
| 25 | throwing lifecycle clear invalidates first; no fabricated receipt. |
| 26 | immediate and queued fake action both check when actually executed. |
| 27 | fake external effect runs after guard unlock; reentrant invalidation makes second check stale. |
| 28 | terminal release clears slots; late duplicate cannot repopulate or mutate. |
| 29 | foreign token/owner/root rejected by reference identity. |
| 30 | fake escaped SDK continuation still fires after invalidation; app reentry rejected but SDK work not canceled. |

Latches in cases 3/4 coordinate **before** host calls; none wait inside the host monitor. Test 16 clears WeakReference explicitly via test reflection without `System.gc()`, sleep or GC timing. These tests establish fixed fake orderings, not all possible Android runtime schedules. No adapter/coordinator state machine was copied or modified.

## Structural and product boundary scan

Production core has zero imports/references to `android.*`, Activity, View, Handler, Looper, KNSDK, KNTrip, KNRoute, KNPOI, KNError, KNGuidance, KNNaviView or BOnly classes. A source scan found no SDK/Android/B identifiers in the new production file. Its direct host/owner fields are weak; `ProcessOwner` holds no host registry. The launch claim strongly holds only its host-generation object, exact ledger root, opaque marker, last-clear marker and scalar launch number. The generation does not store an owner-mutation lambda. Tests structurally inspect this property. Java/Kotlin reflection is not treated as a hostile security boundary.

MainActivity host-guard refs **0**; KNApplication **0**; adapter **0**; coordinator **0**; B refs **0**. Factory expressions unchanged: legacy MainActivity **3**, dormant B **1**, total **4**. No source/test file outside the two new paths changed. `versionName=0.5.21`, `versionCode=50`, MASTER/PHASE **v1.5**, `planning_dispatch=false`, Fuel **OFF**.

The Android guard caller count is **0**. App-wide once **OPEN / NOT ENFORCED**; real Activity recreation **NOT PROVEN**; escaped SDK continuation cancellation **NOT PROVEN**; delegate release **NOT PROVEN**; SDK reinit survival **NOT PROVEN**; SDK idle **NOT PROVEN**; real-call authorization **NO**. Existing D143/D147/D150/D153 adapter/coordinator behavior remains untouched; D155 KNTrip retention remains bounded to exact root within the same process and SDK initialization lineage, with ASRA-selected main-thread route/guidance policy. Staged null/false remains NON-AUTHORITATIVE. TerminalTail remains capture-only.

G6-ACTIVE **OPEN**; G6-EXEC **OPEN**. This is a dormant guard with deterministic fake evidence only.

## NEXT EXACT TASK

**GPT-6 Astra / Medium — POST-D-157 LEGACY HOST GENERATION / LIFECYCLE GUARD DESIGN / EVIDENCE AUDIT ONLY.**

Independently assess token/process isolation, supersession, callback/invalidation ordering, clearing receipt, weak retention, the trusted callback boundary, lifecycle throw, SDK continuation limit and any concrete residual guard defect. Then determine the one smallest prerequisite (delegate/SDK-owned continuation handling or renewed three-site placement audit). No automatic MainActivity integration, SDK/provider execution or production authorization.
