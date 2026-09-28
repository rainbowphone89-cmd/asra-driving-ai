# D250 — Dormant armed/PREPARED exact installed-proxy recovery and six-slot cleanup custody provenance

Date: 2026-09-28. Requested model/reasoning: GPT-6 Sol / Medium.
Input main `e3c59540b3e9fe51b09043c84a9e509ee0909346`, verified before mutation.
Implementation: [`238b00a42e9cea361e21667a8ea3cf20b74e0e4f`](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/238b00a42e9cea361e21667a8ea3cf20b74e0e4f).
One-line deterministic test correction: [`047dd74895133824e51893c5169665adddfba612`](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/047dd74895133824e51893c5169665adddfba612).
Final exact-head [CI run 36433923385 / job 108966832359, attempt 1](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36433923385/job/108966832359).

## Result and exact scope

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.** Checkout is the exact final implementation SHA `047dd74895133824e51893c5169665adddfba612`. Model479/pass479/fail0; Android full :app:testDebugUnitTest, compileDebugKotlin, compileDebugUnitTestKotlin and :app:assembleDebug PASS. Artifact upload alone failed `Failed to CreateArtifact: Artifact storage quota has been hit`. No quota-only rerun.

The initial run 36433395122/job108965048585 at `238b00a42e9cea361e21667a8ea3cf20b74e0e4f` compiled and ran the Android tests, with one failing **new test assertion**: when STATE is foreign, the first physical read sets it as candidate and the second read detects mismatch. That path requires two reads, not one. The test expected count was corrected to `maxOf(2, changed.ordinal + 1)`; production source was not altered for this fix. The final exact-head run above passes the full test and build gates. Neither run generated a downloadable APK because the final upload quota gate failed.

Exactly five implementation files changed: production `LegacyGuidanceHostIngress.kt`, `LegacyGuidanceSdkSlotPort.kt`, `MainActivity.kt`; tests `LegacyGuidanceHostIngressTest.kt`, `LegacyGuidanceSdkSlotPortTest.kt`. No changes to C/E/Proxy/Slots/H/O/F/Gradle/KNApplication or legacy custody outside two OriginalAPort overrides/import. Test body accounting from direct input/final source comparison: HostIngress old34 exact-preserved34, new17, final51; SDK SlotPort old6 exact-preserved6, new6, final12; Proxy old4 unchanged, Slots old19 unchanged. Four-file total source @Test: 86. This is a source count, not a separately enumerated Android class total from the successful CI log.

## Implemented recovery boundary

HI remains SDK-free. Its new `InstalledDelegateRecoveryRead.Value(value: Any?)` versus `Failed` separates physical null from getter failure. OriginalAPort adds exactly two named synchronous operations: `readInstalledDelegateForRecovery(originalGuidance, slot)` and `makeExactRecoveredCleanupPort(originalGuidance, candidate, exactBinding, exactProxyKey)`. M's private original-A implementation only delegates those calls to the typed SDK helper; it does not cache a recovery object.

The helper lives beside SDK SlotPort. It checks real Looper main lane before any physical access, casts only the exact supplied original G to KNGuidance, reads exactly one of guideStateDelegate/locationGuideDelegate/routeGuideDelegate/safetyGuideDelegate/voiceGuideDelegate/citsGuideDelegate per respective E.Slot; ordinary Exception and off-lane are Failed. Its factory requires main lane, exact KNGuidance, an already physically recovered LegacyGuidanceDelegateProxy, !detached, exact binding/key/key.binding. It constructs `LegacyGuidanceSdkSlotPort(G, candidate)` without a physical getter and without a new Proxy.

HI's private `preEntryRecoveryFresh(c)` observes the same capsule, live exact PREPARED C, installed+armed and UNCLAIMED/NOT_STARTED E, exact H→O pending trip, L/V, local pair/publication and parent. It uses D247's existing facts and original parent/pending bracket pattern, with no route-options copy or producer scope. Every slot has fresh → one physical read → fresh; a failure stops the loop immediately. Exactly six nonnull `===` references are needed. The factory/returned port is checked against exact binding/key/key.binding and matchesOriginal(G), then freshly bracketed before continuation. No partial candidate, majority, marker equality, raw G export, guidance reacquisition, new proxy, durable proxy/port state or async work was added.

A full six-slot p2 created from the same WeakIngress passes the same binding/key authentication; the real-field test states this historical limit. Current production has one proxy construction per endpoint and no legitimate p2 path. Future arbitrary writers remain outside the proof.

The private, uncalled production orchestrator `denyPreEntryAndCleanupRecoveredSlots()` keeps G/proxy/port only in its call. It refuses off-lane/inherited O/capsule-null before ownership mutation. On healthy recovery, existing exact C.disarm(true) wins no-entry ownership, immediately followed by endpoint.detach(PRE_ENTRY_FAILURE); E revoked is required before unchanged Slots.cleanup(binding,port). A false disarm preserves any CONSUMED winner. On incomplete recovery, successful exact disarm can deny the endpoint and latch C.cleanupFailed without inventing E outcomes or clearing a prefix. On an unclean report, existing Slots cleanup preserves foreign values and latches debt. A clean report proves six physical slots only; C remains PREPARED/disarmed. No C.cleanupSucceeded, FREE, H.fail, O/root settlement or epoch no-entry receipt.

## Deterministic evidence and limits

Real SDK-field tests: six typed physical mappings, Value(null) versus Failed on ordinary getter throw, off-main zero Mockito G interaction, factory wrong G/candidate/binding/key/detached/off-main refusal, exact physically recovered candidate acceptance, full same-ingress p2 limitation, setOwn refusal and exact clear after detach.

HI fixture tests: six healthy reads/one port/owned denial/all six clears; every null/foreign and getter failure position, two physical proxy identities, representative C/O/H/L/V/local/parent loss between getters, callback detach, CONSUMED during read and before disarm, disarm-first versus enter-first, off-lane/inherited O/capsule lost, foreign replacement during cleanup, cleanup getter and clear failure, no durable proxy field. Existing 40 primary test bodies remain exact; Proxy/Slots test files remain unchanged.

This is a dormant, bounded structural path. It has no production caller or vendor dispatch, no new production C.enter, INIT/NEW, FIRST, install/arm, or real-call authorization. It does not establish arbitrary concurrent writer safety or full H/O/root reclamation. MainActivity's legacy direct six-slot writer remains; product writer mediation OPEN.

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. G6-ACTIVE OPEN, G6-EXEC OPEN, real-call authorization NO.

## Documentation closeout

This provenance plus minimum prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md are docs-only [skip ci]. The documentation SHA and remote main verification appear in the final report rather than being self-embedded in the commit.

Exactly one NEXT EXACT TASK: **POST-D250 DORMANT ARMED/PREPARED ENDPOINT / EXACT INSTALLED-PROXY RECOVERY / SIX-SLOT CLEANUP CUSTODY INDEPENDENT AUDIT ONLY**. Selected, not started. STOP.
