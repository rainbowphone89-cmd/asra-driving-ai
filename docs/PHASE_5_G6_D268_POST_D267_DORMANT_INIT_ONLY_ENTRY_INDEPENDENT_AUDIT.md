# D268 — Post-D267 dormant INIT-only entry independent audit

Date: 2026-09-29. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: independent source/test/CI evidence audit and documentation only. No source/test/Gradle/Manifest/workflow/backend/contracts changes; no tests/builds/CI reruns or vendor/native/device/emulator execution.

## 1. Verdict and authority

**Verdict B — REPAIR REQUIRED.** One concrete D252 contract defect: the two post-vendor C.observe Boolean results are discarded, so the wrapper has no required fail-closed invariant diagnostic for observation rejection. This is a defensive contract omission, **not evidence of a reachable ordinary exact-tuple C corruption, duplicate vendor invocation or failed Android build**. The remaining audited INIT mechanics pass within the existing serialized, trusted-port bounds.

Starting remote main independently matched `d28c6edb68cbc88afc479d377a20b5ed3bdc527f`. All source reads are pinned to that head. Mandatory reads completed in order: MASTER, PHASE, current handoff prefix, D267, D252, D251, D250. Targeted source and tests follow; no broad historical or SDK bytecode re-audit.

Exact GitHub compare:
- Base: `3e144d5c4b31f64013e2506bed8416051836627b`.
- Head: `d28c6edb68cbc88afc479d377a20b5ed3bdc527f`.
- Status ahead, ahead_by=1, exactly that one commit, parent=base.
- Unexpected files/commits: **NO**. Gradle/Manifest/workflow/backend/contracts delta=0.

Paths below are repository-relative. Source prefix S=`app/android/app/src/main/kotlin/com/rainbowphone89/asra/`; test prefix T=`app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/`.

| Exact D267 file | Added/deleted |
| --- | --- |
| S/MainActivity.kt | +7/-0 |
| S/action/LegacyGuidanceHostIngress.kt (HI) | +47/-0 |
| S/action/LegacyGuidanceSdkInitEntry.kt (I) | +63/-0 |
| T/LegacyGuidanceHostIngressTest.kt | +199/-5 |
| T/LegacyGuidanceSdkInitEntryTest.kt | +82/-0 |
| docs/ASRA_CURRENT_HANDOFF.md | +10/-0 |
| docs/ASRA_TEST_STATUS.md | +10/-0 |
| docs/PHASE_5_FUEL_DETOUR_CONTRACT.md | +10/-0 |
| docs/PHASE_5_G6_D267_DORMANT_INIT_ONLY_C_ENTER_VENDOR_ENTRY_FIRST_START_IMPLEMENTATION_PROVENANCE.md | +25/-0 |

C/E/F/H/O/Proxy/Slots denote existing Ownership/DelegateEpoch/FirstStartAssociation/HostGeneration/ActiveGuidanceSnapshot/DelegateProxy/DelegateSlots. Line references are D267 head.

## 2. Dormancy, exact recipe and typed preparation

Inventory of all 45 src/main Kotlin files (no Java; recursive tree untruncated, no AGENTS.md) finds **enterInit production callers=0**; only its declaration exists. One production OriginalAPort implementation is MainActivity's private final LegacyGuidanceOriginalAPort. Its addition is an import and prepareExactInit bridge (M4853–4857). The only production InitPlan implementation is final LegacyGuidanceSdkInitEntry with private constructor; no plan cache or second creator found. The interface itself is not sealed: assurance relies on trusted production construction, as D252 permits, not security against arbitrary same-module implementations.

Legacy M4590/M4596 calls moved by the import to M4591/M4597 but are textually unchanged. sharedGuidance, direct six delegates, safeDrivingAfterCancel and existing legacy throw handling are unchanged. New product/NEW wiring=0; Fuel/planning activation=0.

HI384 supplies c.view/c.guidance/c.trip from the same captured private RawCapsule, plus exact binding and detached options. HI387–389 checks reference identity of the plan's three raw objects, options object and binding before recovery. M's bridge passes those objects unchanged. I45–61:
- requires Identity.mode INIT and configuration-argument state SDK_NULL;
- casts supplied W/G/trip to KNNaviView/KNGuidance/KNTrip, retains those same objects;
- allows exactly KNRoutePriority_Recommand, KNRoutePriority_Time, KNRoutePriority_Distance, KNRoutePriority_HighWay, KNRoutePriority_WideWay, KNRoutePriority_Preferred, then uses exact valueOf;
- performs no alias, trim, case-fold, ordinal/numeric/toString/UI/default fallback;
- copies routeAvoidOptions into a nonnullable Int field before entry;
- performs no sharedGuidance/current-view/current-trip/fallback lookup.

Wrong type/name/configuration yields null before C.enter; a preparation Exception is caught by HI and denied. SDK_NULL is original request-construction argument evidence, not proof of trip.routeConfig null. Options come only from O1748–1757 through exact H→O pending generation/trip capture in HI288–307.

Mode consistency is established by immutable OriginalPair.mode (M1492–1498), existing assembly checks (including M1122/M1270 and HI158–177), exact pair/publication identity, evidence.mode INIT, I Identity.mode INIT, and C's exact Attempt/Identity match. No producer-scope revival or current UI mode selection occurs.

**Preparation verdict: PASS bounded.** Casts, enum decoding, configuration/mode selection, option capture, Int extraction and typed plan construction all precede C.enter. Based on source/JVM type semantics, the immediate vendor argument evaluation loads final references and a primitive Int; no post-enter cast, nullable unbox or enum conversion is required. No new classfile examination or build was performed in D268.

## 3. HI chronology, recovery and final seams

HI371–395 order is explicit:
1. one capsule capture;
2. INIT mode;
3. preEntryCoreCurrent;
4. preEntryPendingCurrent;
5. D242 exact requested options;
6. SDK_NULL admission;
7. typed prepare under ordinary-Exception denial;
8. raw/options/binding exact plan getters;
9. recoverExactInstalledCleanupPort(c);
10. preEntryRecoveryFresh, coreCurrent, pendingCurrent, coreCurrent;
11. plan.enterAndInvoke on the same synchronous stack.

HI320–341 retains D250's per-slot fresh→physical getter→fresh loop; nonnull unanimous reference identity across all six fields is necessary. SDK recovery maps STATE/LOCATION/ROUTE/SAFETY/VOICE/CITS to guideStateDelegate/locationGuideDelegate/routeGuideDelegate/safetyGuideDelegate/voiceGuideDelegate/citsGuideDelegate (SDK SlotPort83–88). Factory and returned-port checks authenticate same G, actual Proxy, binding/key/key.binding and !detached. There is no prefix sweep, cached recovery receipt, durable recovered port, proxy replacement or success-path cleanup.

The post-recovery checks cover exact PREPARED C, installed/armed/loss-free/unrevoked E with UNCLAIMED/NOT_STARTED, same capsule, lane/no inherited O, exact H claim and pending O trip, current L/V, pair/publication and parent. Additional core/pending checks are observational in the real MainActivity port. The final coreCurrent does include lane/matchesLocal calls after a pending read; it is not a universally seam-free or atomic snapshot. The actual fixed port only reads Looper and original fields/weak references here, and performs no O/delegate mutation or callbacks. Hence it respects D252's trusted observational final-check premise. A reentrant arbitrary fake port or concurrent writer is outside that bound; it must not be advertised as all-writer exclusion. D250's same-ingress p2 and non-atomic six-read limits are retained.

**Recovery/final freshness verdict: PASS bounded**, with all-writer mediation still OPEN. Interface dispatch to enterAndInvoke happens before the selected implementation's C.enter. It introduces no dispatch between a successful enter and vendor entry.

## 4. Exact enter, refusal and post-entry effects

I25–37 owns the full fixed operation:
- C.enter(binding.attempt, binding.identity) false returns ENTER_REFUSED immediately, vendor0; no detach/revoke/cleanup/disarm/remint/retry.
- True is followed by the exact view.initWithGuidance(guidance, trip, priority, avoid) at I29. No SDK getter/setter other than that expression, callback, resolver, H/O/L/V lookup, parent/local check, logging/UI/posting or arbitrary closure occurs in the successful gap. Meaningful external seam count=0.
- C145–152 atomically moves PREPARED→CONSUMED before invoking vendor outside the C lock; repeat/reentrant enter cannot win again.
- Ordinary Exception from the vendor expression attempts AMBIGUOUS_THROW; normal completion attempts NORMAL_RETURN. Neither path performs PREPARED restoration, cleanupSucceeded, H.fail/O.failPendingLaunch, detach/revoke, retry or second INIT.
- Uncaught non-Exception Error/fatal failure propagates from this wrapper, with C already consumed; it is not converted to RETURNED or used to reopen C. Fatal termination does not promise an observation record.

The last two result labels have the defect below; return/throw are never proof of active navigation or quiescence.

## 5. Finding D268-F1 — ignored C.observe Boolean

**Location:** I31–33 (throw) and I35–37 (normal return).
**Required:** D252 §7 explicitly requires unexpected observation rejection to be reported fail-closed as an invariant/wrong-tuple diagnostic, not hidden under a normal verified label.
**Actual:** both Boolean results are discarded. The wrapper always returns THREW_AMBIGUOUS or RETURNED after its corresponding observe call, regardless of acceptance. There is no alternate invariant result/exception handling.

Independent reachability review:
- After successful exact enter, C.phase is CONSUMED and current remains the exact Attempt. Private current/phase writes exist only in prepare, cleanupSucceeded and enter. prepare needs FREE; cleanupSucceeded and disarm need PREPARED; none can replace or release consumed current.
- Binding owns immutable val C/Attempt/Identity references; Identity fields are immutable. The plan stores that same binding and uses it for enter and observe.
- Attempt.sealedIdentity has internal mutable visibility, but the full production inventory finds its only assignment in C.seal, which requires PREPARED and initially null. No post-enter app writer was found. This is a source invariant, not protection against reflection or arbitrary same-module mutation.
- Host/lineage loss changes flags; view/claim disarm on consumed state refuses; endpoint detach can revoke/lose E and clear the capsule but cannot replace C's tuple.
- Reentrant FIRST, route/end callbacks, duplicate START and ordinary vendor exceptions do not transition C out of CONSUMED or replace the plan binding.
- A wrong tuple supplied before enter fails the exact enter; no supported production rebinding between the successful enter and observe exists.
- Fatal/non-ordinary failure is not a supported false-observe schedule or recoverable success; no such schedule is invented.

Therefore **no ordinary supported exact-tuple schedule reaching observe=false was found**. This supports the ordinary history behavior, but does not implement the separately explicit D252 defensive branch. The omission is concrete and visible in both source paths; test non-occurrence cannot waive that requirement. **Question9=B; overall Verdict B.** Severity/scope is bounded invariant diagnostics, not demonstrated normal-path vendor safety failure. F135–141 already checks its own START observation Boolean; that does not repair the entry wrapper's separate return/throw observations.

Smallest repair is only to consume/check those two Boolean results and expose a distinct fail-closed invariant outcome when false, preserving CONSUMED and all no-retry/no-rollback/no-cleanup rules. Focused synthetic rejection tests must distinguish this defensive scenario from ordinary reachability. Do not change C transitions, FIRST, vendor expression, entry gap, NEW or product wiring. No repair was made here.

## 6. FIRST and schedules

Unchanged source chain: Proxy34–38 checks main lane → HI WeakIngress602–621 checks exact consumed binding/key/capsule G → HI469–490 builds same-c Original and calls F → E claims IN_PROGRESS → F checks freshness, opens O event, reads/freezes original observation → H.bind runs exact pending O association → E records association → C START_OBSERVED → E commits history → HI forwards/presents only for HISTORY_COMMITTED and valid delivery. H/O binding does not precede FIRST. Duplicate/reentrant E claim is refused while IN_PROGRESS/ASSOCIATED/COMMITTED.

In the table X=CONSUMED; U=UNCLAIMED/NOT_STARTED; K=COMMITTED (ACTIVE only while eligible). All successful-entry rows have one total vendor expression, no retry, and no D250 cleanup. H/O states assume no additional unlisted event; independent loss can change them.

| Schedule | C/history | E and H/O | Evidence |
| --- | --- | --- | --- |
| Return, no START | X + NORMAL_RETURN | U; pending | HI test1028; typed test16 |
| Synchronous START→return | X + START_OBSERVED + NORMAL_RETURN | K; exact O BOUND | HI test1090; source composition |
| Throw before START | X + AMBIGUOUS_THROW | U; pending | HI test1102; typed test39 |
| START→throw | X + START_OBSERVED + AMBIGUOUS_THROW | K/BOUND retained | HI test1112–1122 |
| Return→later START | X + both histories | pending→K/BOUND if current | HI test1125 |
| Throw→later START | X + both histories | pending→K/BOUND if current | HI test1103–1110 |
| Duplicate START | original history retained | no second claim/H.bind | HI1096–1099; E196–201 |
| Reentrant START inside reader | original claim completes once | one read, K/BOUND | HI1156–1163 |
| FIRST freshness failure | X; return observation retained, no new START history | REJECTED/no active presentation; H/O actual pending or lost state | HI1135–1145; F reject rules |
| Post-entry host loss | X + hostLost; existing history retained | E loss/HI detached; later callback denied; actual H/O lifecycle state | HI1147–1153; HI435–448 |

FIRST required-read/freshness/H refusal rejects the claimed start as applicable; H.bind false retires exact H claim and O rejection can lose continuity. Do not label all failures PENDING or BOUND. F checks observed Boolean and history commit; observe=false rejects history, unexpected observed=true/commit=false revokes E. Those defensive branches are source-reviewed, not newly executed. Neither FIRST failure nor wrapper throw automatically retries vendor.

**FIRST chronology verdict: PASS bounded from source plus component tests**, subject to F1 for the wrapper's post-vendor observation diagnostic. There is no new FIRST shortcut.

## 7. Denial ownership and blocked NEW

HI's local deny calls the unchanged D250 helper, which freshly recovers rather than reusing successful-path observations. It refuses missing capsule/off-lane/inherited O before ownership mutation. Only exact C.disarm(true) authorizes detach and potential cleanup. Incomplete recovery on a disarm win leaves debt and clears no prefix; complete recovery plus revoked E enables own-only six-slot cleanup. C stays PREPARED/disarmed, not FREE. False disarm preserves consumed/foreign winning state. Cleanup rereads exact physical ownership and preserves foreign slots; failures are sticky debt.

These rules apply to NEW mode, bad options, failed prepare, failed recovery and final freshness denial. Rejecting an exact NEW preparation may intentionally disarm that owned no-entry attempt; it does not confer NEW authorization or clean a consumed winner. A failed first recovery can be followed by a wholly fresh successful denial recovery; this is not reuse of a partial proof.

D267 adds no NEW plan, guideNewDestinations call, extra INIT seeding, direct G.startWithTrip or NEW→INIT fallback. HI377 denies NEW before plan preparation/entry; typed prepare independently denies non-INIT. **D267 NEW C.enter=0; NEW vendor=0; added direct G.startWithTrip=0.** Existing legacy NEW call still exists outside this dormant boundary. NEW BLOCKED is unchanged.

## 8. Test preservation, coverage and limits

Direct base/head full-file comparison: the entire original LegacyGuidanceHostIngressTest class is byte-for-byte preserved, all **51 @Test bodies/assertions** intact. Head has 61 annotations: 51 existing +10 new tests in LegacyGuidanceInitEntryTest. New SDK InitEntry file has3; total new13 source tests. No removed/skipped/relaxed assertion.

All five deleted fixture lines were examined: four replace hardcoded INIT in prepare/candidate/matching/producer checks with entryMode defaulting to INIT; one changes SDK observation priority/avoid from RECOMMEND/0 to supplied requestedOptions. Default behavior is unchanged. The only original custom-options fixture use is the parked-options test, which does not call the SDK observation helper/FIRST. **Test weakening=NO.**

Coverage is narrower than the D267 narrative might suggest:
- New HI tests execute real HI/C/E/F/H/O with Any raw objects, fake slots and a fake InitPlan. onInit invokes WeakIngress directly. They cover the listed schedules, exact-state outcomes and blocked NEW, but do not execute the real typed INIT expression or Proxy in that same test.
- The three Robolectric SDK tests use ordinary Mockito final-method mocks and the actual typed prepare/enterAndInvoke. They verify exact mocked W/G/trip/priority/avoid, consumed state inside the mocked expression, second invocation refusal, throw observation, wrong types and invalid names/configuration. Their W/G/trip mocks are separate from the Any objects in the fixture used to mint binding; they isolate the adapter and do not prove end-to-end capsule identity/FIRST.
- The six-name HI loop actually asserts fake recipe admission and vendor count for each string; it does **not** execute real KNRoutePriority.valueOf for all six. Real typed tests exercise Recommand and Time. Production allowlist/valueOf source supports all six; no new requirement for six separate typed tests is invented.
- The test named enterRefusalPreservesConsumedOrDisarmedWinner injects disarm only. Typed second invocation plus existing D250 consumed-winner tests/source support consumed refusal.
- New stale parent and foreign VOICE-slot tests are representative. Existing D247/D250 tests cover pair/H/O/L/V and recovery losses, but not every case through the new entry.
- Existing F tests cover host refusal, association false, counter failure, duplicate/reentrant claims and artificial post-association loss. No new end-to-end typed INIT→Proxy→FIRST callback-then-throw test, wrapper observe(false) test, or complete invariant-history-failure injection is present.
- Existing Proxy tests cover typed main-lane forwarding separately. Their CALLS_REAL_METHODS guidance use concerns field/accessor fixture behavior, not initWithGuidance/start navigation. New D267 tests use no CALLS_REAL_METHODS vendor navigation. Real vendor/native/device/emulator navigation execution=0.

These are evidence limits, not fabricated test PASS counts or a second broad repair scope. Source composition supports ordinary callback integration; F1 remains the single selected repair.

## 9. Independently fetched existing CI

Workflow at head: `.github/workflows/android-foundation.yml`.
[Run36523847378 / job109262388090](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36523847378/job/109262388090), head and checkout both `d28c6edb68cbc88afc479d377a20b5ed3bdc527f`; existing push run, attempt1. Workflow, run, job and decoded log were independently fetched; no rerun.

| Gate | Result and log |
| --- | --- |
| Test Android unit contracts | SUCCESS; gradle -p app/android :app:testDebugUnitTest --stacktrace |
| compileDebugKotlin | executed 04:57:53 UTC; successful unit build |
| compileDebugUnitTestKotlin | executed 04:58:47 UTC; successful unit build |
| testDebugUnitTest | executed 04:59:07; BUILD SUCCESSFUL in 2m8s |
| Build debug APK | SUCCESS; gradle -p app/android :app:assembleDebug --stacktrace |
| assembleDebug | executed 04:59:36; BUILD SUCCESSFUL in 28s |
| Upload debug APK | FAILURE 04:59:37; Artifact storage quota has been hit |
| Job / overall workflow | FAILURE because upload quota |

**ANDROID UNIT / COMPILE / BUILD PASS bounded; workflow overall FAILURE due artifact storage quota.** No successful artifact upload/download is claimed. New test source count is not a separately enumerated CI class-result report; no focused command was independently run in D268. CI success does not discharge the missing defensive diagnostic contract.

## 10. Preserved state and publication

D266 vendor clarification DEFERRED BY USER / NOT SENT; D264 candidate STILL UNRESOLVED; D265 vendor premise UNRESOLVED. NEW BLOCKED. INIT D252 READY bounded design; D267 dormant implementation audited with F1 REPAIR REQUIRED, not activation-ready. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

D268 changes only this audit and new authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. History remains intact. Commit uses [skip ci]. No source repair, test/build execution or CI rerun. Publication SHA and final remote main are reported after commit.

## 11. Exactly one NEXT EXACT TASK

**D267 INIT RETURN/THROW C.OBSERVE(FALSE) FAIL-CLOSED INVARIANT DIAGNOSTIC REPAIR ONLY**

Check both post-vendor observation results and distinguish rejection from RETURNED/THREW_AMBIGUOUS, with focused defensive tests. Preserve the immediate enter/vendor gap, consumed state, FIRST history and no rollback/retry/cleanup. No other improvement or product/NEW activation is bundled. Selected, not started. STOP.
