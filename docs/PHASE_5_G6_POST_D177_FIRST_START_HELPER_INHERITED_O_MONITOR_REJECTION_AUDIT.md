# D-178 — Post-D177 first-start helper inherited-O-monitor rejection audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## Verdict

**A — D176 inherited-O defect repaired YES; concrete residual D177 defect NO within the accepted dormant trusted-integration contract.** The exact original O monitor is checked before first-start authority or core monitor acquisition. Both direct synchronized(O) and actual O.capture reentry are rejected; valid monitor-free entry remains usable with the same fixture. D177 adds no new retained authority or effect surface.

This closes the specific D176 missing entry guard. It does not certify arbitrary lock graphs, malicious callbacks, production serialization, SDK idle, or product integration. All D176 bounded qualifications on the unchanged helper remain in force.

## 1. Independent gate, ancestry and scope

The first remote-main read matched `75818e6ce54b28da31dd93597bd9a5789aa89dec`. Commit parents independently establish:

`f8a1a29456dc2f24483a03c1498d6859a1475ad9 → a583ca319b9f2cc18ab549258ed534bb026fb1f5 → 75818e6ce54b28da31dd93597bd9a5789aa89dec`.

| Commit | Verified change |
|---|---|
| `a583ca319b9f2cc18ab549258ed534bb026fb1f5` | Exactly helper source and helper test. Source: enum constant plus comment/entry guard only, 3 added/1 removed line. Test: 59 added lines, no deletions, containing three new tests. |
| `75818e6ce54b28da31dd93597bd9a5789aa89dec` | D177 provenance plus authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT only. |

Full recursive trees at D176 and D177 main are untruncated. The cumulative difference is those two Kotlin files and four docs, with no removed path. Therefore C/E/H/O, MainActivity, KNApplication, adapter/coordinator/B, workflow/version/model source blobs are unchanged. No AGENTS.md exists in the tree.

Mandatory documents and sources were fetched at the guarded main in the specified order and relevant sections reviewed. D166 was additionally read for successor selection. A fresh complete main/test source inventory, workflow/build configuration and exact D177 CI logs were inspected. No Kotlin/test edit, test/build/CI rerun, new JVM experiment, SDK/provider/device execution or AWS action occurred.

Anchors use the exact D177 implementation tree. S = `LegacyGuidanceFirstStartAssociation.kt`; T = `LegacyGuidanceFirstStartAssociationTest.kt`; O = `ActiveGuidanceSnapshot.kt`; E/C/H = `LegacyGuidanceDelegateEpoch.kt` / `LegacyGuidanceOwnership.kt` / `LegacyHostGeneration.kt`. Main action sources live under `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/`; tests use the corresponding test directory.

## 2. Exact guard and runtime semantics (audits 2–4, 14–16, 21)

S64 is the first executable source statement in associate:

```kotlin
if (Thread.holdsLock(original.owner)) return Outcome.of(Code.ENTRY_MONITOR_REFUSED)
```

S65 reads binding.epoch and S66 calls E.claimFirstStart only after the guard. Original is a final Kotlin class with a constructor val owner (S24–35), no custom/overridable getter, supplier, delegate or mutable retargeting. Evaluating the parameter/reference is not authority mutation. No C/E/H/O call, callback/logger, post/wait, reflection or StartClaim construction precedes S64. Ordinary JVM argument checks and bounded Outcome/enum allocation are not application authority or C/E/H/O monitor operations.

Primary semantic references checked during this audit:

- [Java 17 Thread.holdsLock](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html#holdsLock(java.lang.Object)): a current-thread ownership query on the specified object's monitor, not a lock/try-lock operation.
- [Kotlin JVM Synchronized](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.jvm/-synchronized/): a member's generated synchronized method uses the receiver instance monitor.
- [JLS 17.1](https://docs.oracle.com/javase/specs/jls/se17/html/jls-17.html#jls-17.1): repeated acquisitions by one thread are reentrant; each release balances only one acquisition.

Thus the predicate neither acquires the original O monitor nor waits for another thread to release that monitor. This is monitor-ownership semantics, not a hard real-time latency/VM-safepoint guarantee. O.capture, beginLiveEvent and onGuidanceStarted are ordinary instance members annotated @Synchronized, so original.owner is exactly their receiver monitor. O's class monitor, H's private monitor and another O instance are different objects.

ENTRY_MONITOR_REFUSED (S38) is distinct from CLAIM_REFUSED, FRESHNESS_REFUSED, HOST_REFUSED and ASSOCIATION_FALSE. It reports invalid invocation context before claim acquisition; it is not an E permanent rejection, association-failure history, automatic retry authorization or resume token. Re-invocation must independently satisfy the normal contract. Outcome remains exactly Code plus optional H.Refusal/H.Effect enums (S43–53), with no owner, claim, Binding, Original, callback or Throwable.

The guard is deliberately exact-O-only. Holding an unrelated object's or another O's monitor does not itself trigger this code. Absence of inherited private C/E/H monitors and agreed lane serialization remain integration premises. No global lock manager or universal deadlock prevention is claimed.

Without the guard, reentrant O methods would not release the caller's outer O acquisition; H checks would create O→H and reads would run under O. Reentrancy never made that old path safe. D177 stops before the first C/E/H access. Its three new tests are single-thread deterministic ownership tests; they do not execute an O→H/H→O two-thread deadlock. They are sufficient for this entry-rejection contract. The old concurrent claimant test is a separate preserved decision-core test, not a new deadlock experiment.

## 3. Bad-entry zero effects and exact-state evidence (audits 5–8, 17–18)

For a true S64 predicate, the sole branch returns Outcome.of immediately. No try/finally has been entered, so no endLiveEvent runs on this path.

| Call/effect inside refused helper | Count and evidence |
|---|---|
| E.claimFirstStart / E.rejectFirstStart / E.inspect | 0 / 0 / 0 — source early return before S65–66 and local helper bodies |
| C.matchesConsumedAttempt / C.observe | 0 / 0 — source; exact C history remains false in fake |
| H.effectAtDelivery / H.bind | 0 / 0 — source; exact H claim remains CURRENT |
| O.beginLiveEvent / O.endLiveEvent / O.onGuidanceStarted | 0 / 0 / 0 — source; fake event inactive and pending launch preserved |
| readObservation / readAppFreshness | 0 / 0 — directly measured fixture counters T95/T102 |
| Presentation/history mutation, forwarding/UI/audio/root/B/Fuel | 0 — early return and no such new surface |

T114–131 actually creates an armed, consumed eligible fixture, synchronizes on f.owner and asserts holdsLock true before associate. Inside that block it checks ENTRY_MONITOR_REFUSED, reads0, freshness0, E.UNCLAIMED, C startObserved false, H CURRENT for the same process/generation/claim/root/host/owner and O.isCurrentPendingLaunch(exact generation, exact trip)==true, plus inactive live event. It repeats E/H/O/event checks after outer lock release.

Fixture.enter (T72–81) installs/arms E and consumes C without a start claim. E's initial start and E196–202 allocation path show UNCLAIMED before this call; assertions show it remains so afterward. H effect uses all the same fixture references (T108). O1719–1725 verifies PENDING, exact launch number and trip reference identity, rather than merely nonnull pending data.

**Evidence qualification:** T directly measures only the two callback counters; it does not instrument every core call or O.begin/end count. Inactive event alone would not exclude a balanced begin/end pair, and pending state alone would not exclude every local mutation. The unambiguous source early return supplies zero-call proof, with state assertions corroborating preservation. No extra production instrumentation is needed to close this defect.

The test's own post-return assertions call E.inspect, C.inspect, H.effectAtDelivery and O queries while the test still holds O. Those are test-harness observations in a deterministic single thread, not calls executed by the rejected helper. Accordingly the audit does not claim the entire test block has zero core acquisitions or contains no O→H observation edge. The production helper path is the subject of the zero-call proof.

## 4. Actual O.capture and its qualification (audits 9–11)

O1851–1859 is a real synchronized member: header before → readSdk at1855 → middle header → readSdk at1857 → after header. T133–155 invokes that exact method, not a stand-in lock wrapper. Each callback asserts holdsLock(f.owner), increments entryAttempts, calls the fixture's real Helper.associate, records its Code and returns an app-owned fake observation.

After capture the test asserts exactly two attempts and the exact two-element list [ENTRY_MONITOR_REFUSED, ENTRY_MONITOR_REFUSED], helper reads0/freshness0, E UNCLAIMED, C START false, H CURRENT, exact O pending launch true and inactive helper event. The fake observation construction performed by capture's callback is distinct from the helper's readObservation callback, which never runs.

**Whole O state untouched is NOT claimed.** Existing capture performs its own clock/header/projection and diagnostic work. In particular O1961 assigns lastEnvelope, and O2014 sets lastSnapshotExists; other capture states can update invalidation diagnostics. The regression proves the nested helper does not consume first-start authority or destroy the original pending launch/claim. Capture's normal diagnostics are not helper mutation, association success, a post-bind proof or permission to use capture as the helper's valid enclosing entry. No assertions on capture's returned status are required for this repair.

## 5. Same fixture, normal path and lock graph (audits 12–13, 20)

T157–170 holds O for a first invocation and expects ENTRY_MONITOR_REFUSED, releases that monitor, asserts holdsLock false and E UNCLAIMED, then calls the same Fixture.associate again without reset. Binding, Original, C Attempt/Identity, E, H claim and O pending launch are all the same val references. It asserts HISTORY_COMMITTED, reads1, freshness2, C START true, E COMMITTED and balanced event.

Text comparison against D176 source confirms that deleting only the new enum member/comment/guard reconstructs the old source exactly. For guard=false, every old executable operation is preserved. No normal-entry false refusal or new lock/authority regression was found. Another thread holding O does not make holdsLock true for this caller; this query is not a new admission protocol for arbitrary concurrent product delivery.

Normal entry, under the existing no-inherited-C/E/H premise:

1. Non-acquiring exact O ownership query; E.claimFirstStart performs C consumed query outside E's lock.
2. Sequential C/E/H checks return before app freshness; callback followed by C/E/H rechecks.
3. O begin returns before read/copy/freeze; fresh checks repeat after the final external seam.
4. H.bind owns H only while invoking the fixed deterministic O pending/association methods: H→O.
5. H returns; E receipt, C START, E history commit, O finally-end execute sequentially.

Bad entry: holdsLock(O)==true → bounded return. No helper-owned O→H acquisition starts on that path. The helper never carries one of its own C/E/H/O monitors across a supplied callback. A trusted/malicious callback can execute unrelated lock-taking code on its own; the helper does not authenticate all behavior inside caller-supplied code. Reentrant helper entry while that callback holds the exact original O is independently rejected by the same guard.

Existing fixed Binding/private claim custody, required-read validation and detachment, freshness checks, H false retirement, D173 MAX-2 propagation, immediate true→E receipt, receipt-before-C order, history-only Outcome, loss/end/revoke semantics, event balancing and retention bounds remain as qualified by D176. Defensive source-only branches documented there are not newly claimed covered by these three tests.

## 6. Prior tests and fresh counts (audits 19, 22)

The fixture text is unchanged. From the first prior test `claimBeforeBeginAndReadForPreparedAndUnarmed` to file end, text is byte-for-byte identical to D176. Thus all fifteen existing methods are preserved, not renamed/replaced to force a count. They retain claim-first, reentrant/competing claimant, read/state failures, SDK_NULL stops, freshness loss, H rejection/retirement, D173 counter boundaries, success order, monitor-free reads, artificial post-receipt history and structural retention checks.

Fresh complete inventory at D177 main:

| Count | Actual |
|---|---|
| Main Kotlin / test-source Kotlin | 35 / 28 (27 Test.kt + one fixture) |
| Helper old + new | 15 + 3 = 18 |
| O / H / C / E | 24 / 42 / 46 / 36 |
| C/E focused | 82, unchanged |
| Android @Test | 614 |
| Unrelated Fuel | 45 = FuelInputEvidence9 + FuelReachability36 |
| Relevant | 569; FuelStationEvidenceAdmission24 remains relevant |

These are source inventory counts, not a claim of a separately run 18-test or 569-test command.

## 7. Independent exact implementation CI

Subject: `a583ca319b9f2cc18ab549258ed534bb026fb1f5`.
[Run 36234899913](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36234899913); job `108384778570`.

Run/job head, checkout fetch ref and printed checkout HEAD independently match the exact subject. Workflow invokes `:app:testDebugUnitTest` and `:app:assembleDebug`; no focused filter is applied. The helper's JUnit4 source is in the normal test source set; no build-file exclusion was found.

| Evidence | Verified result |
|---|---|
| Model contracts | 479 tests, 479 pass, 0 fail |
| Android full unit | PASS; BUILD SUCCESSFUL in 1m35s at10:11:11 UTC |
| Debug build | PASS; BUILD SUCCESSFUL in27s at10:11:39 UTC |
| Artifact upload | FAIL at10:11:40 UTC, “Artifact storage quota has been hit” |
| Overall run/job | completed / failure |
| Local focused/relevant-only run | None; not claimed |
| D178 execution | No tests/build/CI rerun |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

The full unit step's success supports the unchanged15 plus new3 helper regression at that head. The job log does not enumerate individual JUnit methods; no separate focused report or newly executed proof is invented. Post-job Gradle success does not replace either unit/build evidence or the workflow failure. No quota changes or retry occurred.

## 8. Fresh product structural scan

All35 main Kotlin files were fetched/scanned at guarded main, alongside the complete test tree and build/workflow configuration.

| Surface | State |
|---|---|
| C / E / helper product callers | 0 / 0 / 0. Only C/E/helper core references exist, no product integration |
| MainActivity / KNApplication helper/epoch refs | 0 / 0 |
| Actual six-interface proxy / HostIngress | 0 / 0 |
| Activity direct delegate setters | 6, MainActivity3227–3232 |
| INIT / NEW_DESTINATION expressions | 1 / 1, MainActivity3261 /3255 |
| Direct startWithTrip / startWithoutTrip | 0 / 0 |
| Factory expressions | Legacy MainActivity725/761/3171 =3; dormant BOnlyRealFactoryBridge121 =1; total4 |
| Canonical production ownership | UNKNOWN_BASELINE |
| Product no-reuse | NOT ENFORCED |
| App-wide once | OPEN / NOT ENFORCED |
| SDK idle | NOT PROVEN |
| Real-call authorization | NO |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch / Fuel | false / OFF |
| Version | 0.5.21 / code50 |

MainActivity still implements all six delegate interfaces itself and assigns this@MainActivity to their slots; no separate proxy class was found. MainActivity153–158 owns O, its old bridge and mutable naviView. Started callback3291–3301 still invokes the old bridge with Activity closures. KNApplication still performs its existing KNSDK installation, not clean issuance or endpoint assembly. Counts are structural evidence, not production runtime authorization.

## 9. Exactly one smallest remaining prerequisite

**NEXT EXACT TASK: GPT-6 Astra / Medium — WEAK EXACT-A HOSTINGRESS BOUNDARY DESIGN / EVIDENCE AUDIT ONLY.**

Reason for this choice, using existing decisions rather than restarting them:

- D167 §2 already selects a proxy retaining only core identities and one weak reference to A's exact HostIngress; promotion is invocation-local on the app delivery lane, with permanent detach and no B retarget.
- D172 §2 leaves assembly of Helper.Binding plus Original raw H/O/claim/root/host/trip/guidance/view/lineage to a trusted future endpoint; markers alone do not authenticate that pairing.
- Current H weak host/owner storage is a host mutation guard, not that callback endpoint. Current helper is stateless and accepts raw Original only for one call; it supplies no weak endpoint ownership, lane admission or detach API.
- Fresh source shows no HostIngress/proxy, while MainActivity still owns the raw callback/bridge/view seams. Therefore immediate product placement or whole proxy implementation would have to invent endpoint resolution and lifecycle custody during implementation.

The single selected audit should close only that endpoint boundary: exact-A construction and ownership graph; weak proxy reference and invocation-local promotion; mapping of fixed markers to original raw objects; lane/attachment/lineage and before/after-external-seam checks; permanent detach/no retarget; delegation into the already accepted first-start helper without retaining Original/callbacks or carrying O locks. Specify bounded deterministic fake evidence for missing/stale endpoint, view/lineage/claim loss, detach/reentry and exact-identity mismatch, and delimit history versus delivery permission. It must choose an implementable dormant scope without implementing it.

This is an outstanding integration prerequisite, not a new D177 source defect. It is narrower than six-interface proxy/ordinary/end/voice implementation or renewed whole production wiring. Existing D166 atomic clean/start/delegate mediation and no-reuse constraints remain unchanged. No clean issuer, MainActivity/KNApplication activation, new SDK research/execution or new architecture outside that boundary is selected.

## 10. Documentation scope and STOP

This audit adds this document and authoritative prefixes to ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md only. D176 audit, D177 provenance and all historical evidence remain unchanged. MASTER/PHASE and ASRA_DECISIONS remain unchanged: no new durable architecture replaces the previously selected endpoint contract.

Commit documentation with [skip ci], independently verify remote main and the four contents, then STOP. The selected successor is not started by this audit.
