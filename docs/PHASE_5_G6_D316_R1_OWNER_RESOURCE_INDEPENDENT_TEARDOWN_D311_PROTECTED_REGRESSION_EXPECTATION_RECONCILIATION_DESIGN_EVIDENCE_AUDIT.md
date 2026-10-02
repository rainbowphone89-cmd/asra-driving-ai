# D316-R1 — Owner-resource independent teardown / D311 protected regression expectation reconciliation

Date: 2026-10-02 Asia/Seoul. Requested development profile: GPT-6.1 Sol / High.
Scope: DESIGN / EVIDENCE AUDIT ONLY. Starting remote main: 91a369efe71fc402cded5ff14e93a9269dc1e0ac.

## 1. Verdict and exact starting gate

**A — RECONCILED / D316 RESUME READY bounded. Selected Candidate A — narrow resource-sub-contract supersession.**

The D316 blocker is real and is exactly one protected resource-failure expectation conflict. It is now resolved as a future contract/explicit test-edit authorization. No source/helper/test implementation occurs here. D316 implementation remains unperformed/not PASS; its narrow pre-implementation blocker is reconciled at this docs closeout. D316-C1 is NOT STARTED; D317 is NOT STARTED.

Fresh remote main matched before mutation. Starting sole parent 43c530ccf86e34d785063fa72e0ddda0c5f9a9f0; tree a222689a050915a48e3e0bd8198f1e7c7197f20b; exact message: docs: record D316 protected resource regression blocker before atomic cutover [skip ci]. Parent→start compare ahead1/behind0/commit1, docs4 only: D316 blocked provenance +108/-0; HANDOFF/TEST_STATUS/FUEL_CONTRACT each +18/-0; deletion0 and source/test/config/policy/workflow delta0. Recursive tree untruncated, no AGENTS.md.

Read order: MASTER → PHASE MODEL → CURRENT_HANDOFF → D316 blocked provenance → D315 → D314 → D313 → D312 → D311 → D310 → D309 → D307/D304 relevant contracts. Actual current MainActivity resource/interface/native-port/cleanup/voice-focus/raw-destroy bodies and all named D311 test bodies inspected at exact start. No closed audit, unit suite or CI was restarted.

Actual MainActivity blob db45ddb6e8024138549fa0e628ebd7788a969776.
Actual protected test blob 4a72c1d3d04a29ec0f55a0d319095f1a774cd7b4.
M/T below are starting MainActivity/DormantNativeGenuineLifecycleEffectAdapterTest.kt 1-based lines. Source/test/config/workflow/Gradle/Manifest/policy edits0; unit/build/CI/device/vendor/contact/research/AWS-provider-secret execution0.

## 2. Exact conflict, historical truth and authority precedence

M1202–1210 destroyCleanup currently calls speech cancel→destroy→unconditional null, TTS stop→general focus helper→shutdown→null. A cancel throw exits before speech destroy/clear and later resources. Current raw onDestroy M2993–3008 also short-circuits its sequence; it is not newly endorsed.

T350–360 cleanupThrowSurfacesWithoutFabricatingCompletion calls actual native resource port with captured speech and exact cancel failure. T356 preserves exact failure; T357 requires the same speech still in field; T358 cancel1; T359 destroy0. D311 provenance §5 (line99) expressly records that ordinary cleanup throw can leave later resources uncleared, no transactional success receipt/retry. D312 test row15 accepts exact retained recognizer/cancel1/destroy0 in that historical domain.

D315 §5 deliberately strengthens the future shared owner-resource helper: ordinary failure cannot suppress remaining independent teardown; clear only captured own references, preserve successors, report failure after attempts. Original D316 PART4 repeats this stronger contract and requires D311 destroy resource binding to delegate to the helper. Its old-test compile-only exception cannot cover this runtime expectation migration; D316 correctly stopped before edits.

**AUTHORITATIVE SUPERSESSION:** D311 remains CLOSED bounded historically for the implementation independently audited at D312. For D316 and later live composition ONLY, D316-R1 supersedes the narrow short-circuit owner-resource teardown failure sub-contract: ordinary resource failures no longer prevent later independently eligible attempts. Historical D311/D312 evidence stays truthful and immutable. Their framework, bridge, SDK, map, fixed-event/port latch, H/L and release-order contracts are unchanged. No claim that the historical audit was wrong; no whole-D311 reopening or new authority/core.

D315 readiness A remains authoritative with this explicit reconciliation and exact test exception. The selected precedence comes from the later D315 live resource-safety requirement and this user-directed adjudication, not from arbitrarily rewriting tests to obtain PASS.

## 3. Mandatory candidate comparison

| Candidate | D315 independent teardown satisfied? | D311 historical closure truth preserved? | Duplicate cleanup risk | Successor-safe? | New authority state required? | Test edit required? | MainActivity-only implementation? | D304 change required? | D307 change required? | Complexity | Selected/rejected reason |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| A narrow D311 resource supersession | YES within one shared helper | YES; historical bounded semantics identified | None from automatic retry; each captured step once | YES; capture-first, identity-conditional clears | NO; invocation-local refs/failure aggregation only | YES; one explicitly named existing body plus new integration tests | YES for production; two test files | NO | NO | Small bounded local helper | SELECTED; preserves failure visibility and strengthens continuation/ownership |
| B preserve D311 short-circuit | NO; later independent resources may remain untouched | YES | No retry, but omitted steps remain omitted | NO for current unconditional clears under reentry; strengthening separately would still not solve continuation | NO | No incompatible-body edit; would revise D315 policy | YES technically, but required contract not met | NO | NO | Small code, unresolved safety gap | REJECTED; no evidence that short-circuit is a safety requirement; loses D315 teardown protection |
| C outer continuation after D304 | Not established without exact progress receipt | YES for old binding | Whole-helper retry duplicates cancel/prefix; retained field cannot prove stopped step | Not established without shared captured identities/progress | YES for general safe continuation; exact progress receipt beyond current label | YES; extra composition/progress coverage | Not established within frozen helper-only scope | Progress exposure would alter existing boundary; not authorized | NO inherent need | High; per-step progress and reentry coordination | REJECTED; enteredEffects proves entry, not internal progress; whole retry violates no-retry accounting |
| D test-specific split | Product/test equivalence NO | Would obscure evidence | Unreliable distinct behavior | Not a valid shared guarantee | Test flag/mock branch/hook, prohibited | Artificial pass | No legitimate bounded implementation | No legitimate supported change | NO inherent need | Added divergent paths | REJECTED; no mock/reflection/BuildConfig/test-mode semantic branch |

B loses the reason for null-bundle and partial-resource safety. C cannot infer a stopped step from current fields after external reentry/failure, and a new resource progress ledger would enlarge the scope unnecessarily. A expresses the requirement with local synchronous ownership bookkeeping, not a lifecycle/SDK authorization state.

## 4. Exact future owner-resource algorithm

This is a design algorithm, not a source edit. Future production remains MainActivity.kt only.

1. Capture all current owned references before the first resource effect: speech S, TTS T, focus request F and initialized audioManager M (or absent). Do not reread a successor as a new cleanup target. Original resource fields: M199/200/209; manager lateinit M175.
2. If S exists: attempt S.cancel; attempt S.destroy even after an ordinary cancel failure; after destroy attempt, clear speech field only if current field === S. Captured old S remains the target even if a successor was installed.
3. If T exists: attempt T.stop, retaining ordinary failure.
4. If F exists and captured M exists: attempt M.abandonAudioFocusRequest(F). If manager absent, do not create/query a substitute or make a physical abandon attempt.
5. Regardless of ordinary abandon failure or unavailable manager, clear focus field only if current field === F. Preserve a successor request.
6. If T exists: attempt T.shutdown even after earlier ordinary failure; clear TTS field only if current field === T. Preserve a successor TTS.
7. After all eligible independent attempts/conditional clears, throw the exact first ordinary failure if any; otherwise return Unit normally. No retry of any resource step within this invocation.

Capture-first avoids retargeting to a successor installed during an earlier effect. Conditional identity clears occur after the captured resource's selected attempts, not unconditional nulling or latest-reference cleanup. Nullable absence is genuine absence; it does not authorize replacement/create work. Snapshot/aggregation is stack-local only: no durable latch, resource registry, receipt, new authority or global test hook. General abandonAsraTtsAudioFocus M5614–5619 remains unchanged for unrelated voice flows; the lifecycle helper must directly use captured manager/request because the general helper's field reread/unconditional clear and runCatching are not the new exact-ownership/failure policy.

**Failure aggregation:** First ordinary Throwable becomes primary. Every later distinct ordinary Throwable is appended through primary.addSuppressed(later) in resource attempt order; never self-suppress and never duplicate the same later object by identity. Invocation-local identity checks suffice. Fresh test F1–F5 must have deterministic suppressed [F2,F3,F4,F5]. Existing suppressed entries, if any, are preserved; no claim to erase a Throwable's prior history. Suppression APIs may have disabled suppression/fatal allocation behavior; the contract is to attempt the specified distinct additions, with no fatal recovery guarantee. Test fixtures use ordinary fresh suppressible failures. VMError means VirtualMachineError; it and ThreadDeath escape immediately, without ordinary aggregation or promised later resource work/clear. No finally-based “continue cleanup after fatal” guarantee.

Location helper is separate: if initialized capture the current controller locally and stop once, otherwise absent. Ordinary/fatal stop failure surfaces; no create/request/UI. There is no multi-step continuation conflict here.

| Resource step | Captured object | After prior ordinary failure? | Ordinary failure handling | Fatal handling | Successor-safe clear predicate | Primary/suppressed position | Physical success claim? | D304 label relation |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| speech cancel | S | YES if S exists | Record, continue | Immediate escape | No clear here | Earliest eligible failure | NO | Within one destroyCleanup effect |
| speech destroy | Same S | YES | Record, continue | Immediate escape | Clear deferred to next local step | After cancel | NO | Same effect |
| speech field clear | Same S | YES after destroy attempt | Local identity mutation only | No promised execution after earlier fatal | current speech === S | Not a vendor failure seam | NO | Same effect, no new label |
| TTS stop | T captured at entry | YES if T exists | Record, continue | Immediate escape | No clear here | After speech failures | NO | Same effect |
| audio focus abandon | F and captured M | YES if both exist | Record, continue | Immediate escape | Clear deferred | After TTS stop | NO; return code not cleanup receipt | Same effect |
| focus field clear | F | YES even ordinary abandon failure/M absent | Local identity mutation only | No fatal continuation guarantee | current request === F | No new external failure position | NO | Same effect |
| TTS shutdown | Same T | YES if T exists | Record, continue | Immediate escape | Clear deferred | Last resource failure position | NO | Same effect |
| TTS field clear | Same T | YES after shutdown attempt | Local identity mutation only | No fatal continuation guarantee | current TTS === T | No new external failure position | NO | Same effect, then report primary |

The helper proves only bounded attempts and exact own-field bookkeeping, not speech/TTS/audio-focus physical release, OS drain, SDK cleanup or H clean state. Even all normal returns do not create a physical-success receipt.

## 5. D304 composition, complements, fallback and release

D304 remains byte-equivalent. M1252–1256 records the effect label BEFORE invocation and stores an ordinary escaped failure. Its single destroyCleanup M1523 therefore encloses the complete shared resource transaction. If any eligible resource step ordinarily fails, helper finishes remaining eligible attempts and throws one primary with suppressed causes; D304 records that primary as ONE resource-effect failure. Other lifecycle failures can separately occur; do not promise a globally single failure list or always ENTERED_FAILED: actual disposition priority is STALE first, then failures→ENTERED_FAILED, otherwise existing predicates.

D304 framework/end protection M1526–1553 remains unchanged. Resource failure does not mean framework/end succeeded; each remains its own attempted effect with existing truthful accounting. A fatal escape may still execute existing protected finally work, but is not a normal-return receipt and guarantees no later resource completion or outer release.

**T35:** If normally returned result.enteredEffects contains destroyCleanup, outer complement MUST NOT retry, even if helper threw. Within that ordinary returned effect, all independently eligible internal steps were already attempted. The label proves entry/attempt accounting only, not clean resources, H or release permission.

**T34:** If D304 normally returned without destroyCleanup label, outer caller may attempt the same captured-owner helper once, contain/report an ordinary failure and never dispatch a second super. No need to resume guessed internal progress: there was no recorded resource-effect attempt. No complement after non-return/fatal escape; no fabricated terminal result.

Bundle-null/pre-D304 port-failure DESTROY uses the SAME helper directly, then protected owner framework dispatcher exactly once. Ordinary helper failure cannot suppress framework attempt; helper itself has no super, bridge/O/H/F/R/V/G/L/provenance/SDK/map/canvas/readiness. Bundle-null path supplies no D304 loss receipt and therefore no D307 release.

D307 remains byte-equivalent. Only after FULL NORMAL D304 DESTROY return may outer caller attempt fresh exact permanent-loss release with wrapper captured before forwarding. Cleanup failure neither grants nor denies release; release independently checks exact original/lane/no-O/slot/owner/wrapper, no active turn, H INVALIDATED and not released, then revoke/own clear/exact release. NOT_ACCEPTED ordinarily lacks permanent loss; mere resource attempts do not create it. Returned ENTERED_FAILED can still allow negative release if exact predicates pass. SPENT remains absorbing. No release inside helper/port/bridge/framework/H callback/finally before return, no release after fatal non-return, no reset or clean-SDK inference.

## 6. Mandatory failure schedules

Symbols C/D/P/A/Q = captured speech cancel/destroy, TTS stop, focus abandon, TTS shutdown; each eligible effect at most once. All capture S/T/F/M first. “Own clear” means identity-conditional S/F/T clearing after selected attempts, never a successor clear. Failures F1–F5 follow C/D/P/A/Q. Unless stated all resources exist and no successor.
L=one D304 destroyCleanup label when D304 invoked the helper. Framework=D304 existing protected attempt; bundle-null framework belongs to exclusive fallback. Release never derives from a row's cleanup outcome.

| Schedule | Steps attempted | Fields cleared/preserved | Primary | Suppressed | D304 label | Outer retry? | Framework effect | D307 relation |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
|1 cancel fails/destroy succeeds | C,D,P,A,Q | Own clear S/F/T | F1 | None if rest normal | L if called | NO | Existing protected attempt | Fresh predicates after full normal return only |
|2 cancel succeeds/destroy fails | C,D,P,A,Q | Own clear despite D failure | F2 | None | Same | NO | Same | Same |
|3 cancel+destroy fail | C,D,P,A,Q | Own clear | F1 | F2 | Same | NO | Same | Same |
|4 speech failure/TTS normal | C,D,P,A,Q | Own clear; later teardown occurs | First speech failure | Later distinct failures only | Same | NO | Same | Same |
|5 speech failure+TTS stop failure | C,D,P,A,Q | Own clear; Q still attempted | F1 | F3 (if D/A/Q normal) | Same | NO | Same | Same |
|6 focus abandon failure | C,D,P,A,Q | F clears conditionally despite throw | F4 | None | Same | NO | Same | Same; not physical focus release |
|7 TTS shutdown failure | C,D,P,A,Q | T clears conditionally despite throw | F5 | None | Same | NO | Same | Same |
|8 all5 fail | C,D,P,A,Q once | Own clear S/F/T | F1 | F2,F3,F4,F5 in order | Same; primary recorded once | NO | Same | Same, no clean receipt |
|9 successor speech during C | Captured C,D,P,A,Q | Preserve S2; no effects on S2 | First ordinary if any | Attempt-order distinct | Same | NO | Same | Independent; successor not release authority |
|10 successor speech during D | Same captured steps | Preserve S2 | Same | Same | Same | NO | Same | Independent |
|11 successor TTS during P | Same captured steps; Q on old T | Preserve T2 | Same | Same | Same | NO | Same | Independent |
|12 successor focus before clear | A targets captured old F/M | Preserve F2; never abandon F2 | Same | Same | Same | NO | Same | Independent |
|13 manager uninitialized | C,D,P,Q; A absent | Conditional old F clear; no manager created | First of C/D/P/Q | Eligible attempt order | Same | NO | Same | No physical-abandon claim |
|14 resources all absent | No resource effects | Nulls remain; no created resources | None | None | L if D304 chose effect | NO | Same | Only exact H/lease predicates |
|15 all helper effects normal | C,D,P,A,Q | Own clear | None | None | L | NO | Same | No cleanup-success grant |
|16 helper throws after all attempts via D304 | All eligible steps before throw | Conditional clears already done | Primary captured in D304 | Attached to primary | L remains | NO per T35 | Existing protected framework/end | Attempt only after normal D304 return and fresh predicates |
|17 bundle-null helper ordinary throw | All eligible steps before throw | Own/successor rules same | Primary reported/contained by outer | Attached to primary | No D304 label | NO | Fallback protected dispatcher once | NO D304 permanent-loss proof; release0 |
|18 fatal at C/D/P/A/Q | Prior prefix then fatal seam; no later guarantee | Prior completed clears only; no promised postfatal clears | Fatal itself immediately escapes | No ordinary aggregation of fatal | L if D304 had entered | NO; no complement after non-return | Existing finally may attempt; success not guaranteed | No full-return release |
|19 same Throwable repeats | Eligible C/D/P/A/Q once | Own/successor rules same | First exact object | No self/identity duplicate suppression | L if called | NO | Ordinary protection | Fresh independent predicates |
|20 successor TTS during Q | Q still old T | Preserve T2 after Q | First ordinary if any | Attempt-order distinct | L if called | NO | Ordinary protection | Independent |

Fatal tests in the later task may use safely injected representative VirtualMachineError/ThreadDeath objects with resource mocks, never real VM exhaustion; if actual override injection cannot be safe, use source evidence and state its limit. No fatal/unit execution in D316-R1.

## 7. Exact surgical test-edit authorization and placement

Protected file: app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/DormantNativeGenuineLifecycleEffectAdapterTest.kt.

**During resumed D316-C1 ONLY, authorize exactly one existing body/name change:**
cleanupThrowSurfacesWithoutFabricatingCompletion →
**cleanupThrowContinuesIndependentTeardownWithoutFabricatingCompletion**.

Replace its retained-reference/destroy0 expectations with: exact first cancel failure still surfaces; cancel exactly1; destroy exactly1; captured speech field null absent successor; independent TTS stop/focus abandon/shutdown also attempted exactly1 if installed; old fields conditionally cleared; no retry/no fake success receipt. Use real native factory/port/resource mocks, preserve existing failure-injection purpose, assert failure identity and order. This is replacement with stronger explicit contract, not deletion/disablement of the obligation. Local resource fixture/assertion changes may occur INSIDE this body only. No additional existing test body is authorized for runtime/mechanical edits by this reconciliation; no such need was found.

**New continuation/successor/multi-failure tests belong in the new file**
app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt.
Do not add them by modifying unrelated existing D311 bodies. Placement selected once. Required new obligations:
- Successor S2 installed deterministically during old S.cancel and separately old S.destroy; captured old methods complete, S2 survives and receives no cleanup effect.
- T2 installed during captured T.stop and separately shutdown; old T shutdown attempted, T2 survives/unacted.
- F2 installed reentrantly before old request clear, including during captured abandon; old F/M targeted, F2 survives/unabandoned.
- All5 fresh ordinary failures: exact F1 primary, exact suppressed [F2,F3,F4,F5], exact attempts/order/conditional clears. Repeated same failure objects do not self-suppress/duplicate.
- Partial manager/nullable resources; missing-label versus entered-failed-label complements; bundle-null ordinary failure still protects framework; normal-return-only independent release. Retain D315 T01–T40 and original D316 integration/evidence split.
No GC timing, production-owner reset/global transport hook/Mockito-specific product branch/real vendor execution. Source obligation count is not @Test/executed count.

| Inspected existing D311 body | Actual assertions / compatibility after supersession | Future edit authority |
| --- | --- | --- |
| nativeDestroyNullAndSpeechOnlyAndTtsOnlyArePartialSetupSafe T322–335 | All absent; speech C before D, null field; TTS P before Q, null field; manager absent. New helper preserves all | **Byte-equivalent; edit0** |
| nativeDestroyOwnedAudioRequestHandlesAbsentManagerAndExactPresentManager T338–348 | Absent manager conditional request clear; present exact manager abandon1/clear. New capture/direct helper preserves all | **Byte-equivalent; edit0** |
| actualNativeCleanupFailuresStillReachD304ProtectedFrameworkAndEnd T362–384 | Same stop/TTS first failure, framework1/end1/depth0; STOP background1. Continuing TTS shutdown adds no conflict with asserted facts | **Byte-equivalent; edit0** |
| nativeDestroyHasNoReleaseAndFullD304TerminalPrecedesIndependentRelease T446–460 | Null resource cleanup; release false in cleanup/framework/end, COMPLETED/depth0/turn null, after-return exact release true | **Byte-equivalent; edit0** |
| nativeLocationUninitializedAndInitializedStopHaveNoCreationOrRetry T308–320 | Explicit independent port calls: absent0; normal stop then throwing stop, total2, exact ordinary failure. At-most-once per event does not forbid later explicit independent calls | **Byte-equivalent; edit0; conflict NO** |
| All framework/bridge/SDK/map/H/L/reentry/stale/no-SDK/release-order bodies | Not resource-sub-contract supersession | **Byte-equivalent; edit0** |

LocationStop conflict: **NO**; no location-test supersession/edit authorized. MainActivity D311 source changes remain limited to locationStop→shared owner stop helper and destroyCleanup→shared owner destroy helper. NativeGenuineLifecycleEffectPort state/event/framework/bridge/SDK/map bodies stay unchanged. D304/D307/D313/closed cores and KNApplication stay unchanged.

**Replacement old-test rule for D316-C1:** Existing regression tests remain immutable EXCEPT the exactly named body whose asserted resource runtime behavior is explicitly superseded here. Its edit must migrate/strengthen failure visibility plus continuation, ownership and no-retry evidence; enumerate exact old/new assertions in provenance. No general “tests may change” permission, unrelated assertion removal, skips or weakened coverage. An unexpected other regression mismatch is reported as a new precise blocker rather than silently widening this exception.

D317 classification is **REGRESSION EXPECTATION MIGRATION**, not REGRESSION WEAKENING, ONLY if the old behavior is explicitly superseded, exact failure visibility preserved, new stronger assertions/source agree, successors and failure order covered, all unrelated old bodies unchanged and all failed/final CI history retained. Removing failed assertions or merely lowering counts to obtain PASS would still be weakening and is forbidden.

## 8. Q1–Q50

| Question | Answer |
| --- | --- |
| Q1 Blocker real? | YES; same native effect cannot both destroy0/retain and continue destroy/conditional clear. |
| Q2 Exactly one narrow conflict? | YES; resource short-circuit expectation, no other contract defect established. |
| Q3 Historical D311 valid? | YES bounded for its then-frozen implementation audited by D312. |
| Q4 D315 stronger later behavior? | YES deliberate independent-teardown requirement in §5. |
| Q5 Later composition can supersede? | YES selected narrow prospective supersession, explicit here. |
| Q6 Reopen framework/bridge/SDK/map? | NO. |
| Q7 Cancel failure still destroy? | YES captured S.destroy once after ordinary failure. |
| Q8 Speech clear after attempt? | YES iff field === captured S. |
| Q9 Speech successor? | Preserve S2, no retargeted effect/clear. |
| Q10 Stop failure still focus? | YES if captured F/M eligible. |
| Q11 Stop failure still shutdown? | YES captured T.shutdown once. |
| Q12 TTS successor? | Clear only current === captured T; preserve T2. |
| Q13 Manager uninitialized? | Skip physical abandon; no creation/substitution. |
| Q14 Focus clear? | YES identity-conditional after ordinary failure/M absence. |
| Q15 Focus successor? | Preserve F2; abandon only captured F/M. |
| Q16 Primary rule? | First ordinary Throwable exact identity. |
| Q17 Later failures? | addSuppressed distinct objects in attempt order, no self/duplicates. |
| Q18 Continuing fabricates success? | NO; first failure still thrown after attempts, no physical receipt. |
| Q19 D304 one effect failure? | YES one destroyCleanup primary carrying suppressed; other effects may have separate failures. |
| Q20 Retry entered cleanup? | NO even entered-failed. |
| Q21 Missing label? | After full normal D304 return only, owner helper once; no second super. |
| Q22 Same helper null bundle? | YES, protected framework outside helper; no D304 release proof. |
| Q23 New authority/core? | NO; local captures/identity clears/aggregation only. |
| Q24 D304 modification? | NO. |
| Q25 D307 modification? | NO. |
| Q26 Port state modification? | NO. |
| Q27 Exact test must change? | cleanupThrowSurfacesWithoutFabricatingCompletion only. |
| Q28 Rename? | YES to cleanupThrowContinuesIndependentTeardownWithoutFabricatingCompletion. |
| Q29 Stronger replacements? | Same failure; cancel1/destroy1/conditional own clear/later independent attempts/no retry. |
| Q30 Other D311 tests? | Named five bodies and all unrelated bodies remain byte-equivalent per §7. |
| Q31 Successor tests? | YES deterministic speech/TTS/focus replacement schedules. |
| Q32 Multi-failure order test? | YES F1 primary, suppressed F2–F5 exact order plus repeated identity checks. |
| Q33 Placement? | New AtomicOriginalAGroup1LiveCutoverIntegrationTest.kt; no other existing body edit. |
| Q34 Location conflict? | NO; explicit independent call test compatible with per-event accounting. |
| Q35 Immutability exception? | YES named resource-runtime contract migration, not compile-only. |
| Q36 Weakening? | NO only under explicit stronger migration criteria; no blanket exemption. |
| Q37 D317 judgment? | Compare source + exact old/new assertions + unchanged unrelated bodies + all CI history. |
| Q38 Historical docs edit? | NO. |
| Q39 D311/D312 immutable? | YES exact historical bodies/blobs preserved. |
| Q40 D315 readiness? | A remains authoritative with this resource reconciliation. |
| Q41 Otherwise ready? | YES bounded frozen Group1; implementation/tests/CI remain unperformed. |
| Q42 Restart from scratch? | NO. |
| Q43 Resume from blocked main? | YES continuation begins at final D316-R1 docs main. |
| Q44 MainActivity-only production? | YES; test files2 (new integration + exactly named old body migration). |
| Q45 Cores unchanged? | YES closed X/L/P/S/F/H/R/V/G/D304/D307/D313 unchanged. |
| Q46 Successors without GC? | YES synchronous deterministic resource-mock stimuli, exact field identity assertions. |
| Q47 Real vendor/device required? | NO for bounded implementation/tests; authorization remains NO. |
| Q48 Exact test authority? | Only named existing body/name plus new integration resource obligations; §7 controls. |
| Q49 Resolution ready? | YES A — RECONCILED / D316 RESUME READY bounded. |
| Q50 Exactly next? | D316-C1 as §10; NOT STARTED. |

## 9. Preserved states and evidence limits

This is a source-contract adjudication, not implemented cleanup or executed test result. All current raw paths remain unchanged/live; canonical live cutover has not occurred. No stronger physical teardown guarantee, real SDK contract, arbitrary async/reentrant resource protocol, GC/whole-heap/stress/fatal recovery or operational readiness is inferred. Resource test stimuli model deterministic field replacement without creating a production test-specific branch. No source/test/runtime/core edit in D316-R1 itself, including the authorized future D311 test body.

D316 was BLOCKED up to this reconciliation closeout; narrow blocker now reconciled/continuation READY bounded, while implementation PASS remains NOT ESTABLISHED. D315 overall atomic scope unchanged. Historical D311 closure remains CLOSED bounded after D312; supersession is prospective resource-only, not historical invalidation.

Preserved: Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE; D315 readiness A authoritative except explicit resource reconciliation; D313 CLOSED bounded after D314; D311 CLOSED bounded after D312 historically; D310 atomic boundary authoritative; D309 Policy A authoritative; D307 CLOSED bounded after D308; D304 CLOSED bounded after D305; D306 A authoritative; D303 A-only; D302 NO SEND; D301 DRAFT ONLY / NOT SENT (response NOT RECEIVED; matrix NO ROW SELECTED); D300 cadence UNKNOWN/verdict D; synthetic replay UNAPPROVED; D299 safety frozen; D298 logical frozen; D296 CLOSED after D297; D293 CLOSED after D294; D290 CLOSED after D291; D287 CLOSED after D288; INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED; D266 separately DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED.

Unit/build/CI/APK/device/vendor/contact/external research/AWS-provider-secret0. No vendor email/DevTalk/ticket/form/issue/chat/phone/login/recipient/browser/send. No D316-C1/D317 execution. D316 blocked provenance, D315/D314/D313/D312/D311 historical docs and protected test, D301/D266 remain unchanged. Docs4 [skip ci] only; three newest prefixes additive after H1 with historical bytes preserved. Final remote/sole-parent/tree/compare/docs4/deletion0/non-doc0/new-and-protected readbacks verified after push.

## 10. Exactly one NEXT EXACT TASK

**D316-C1 — GPT-6.1 Sol / Medium — RESUME D316 ATOMIC ORIGINAL-A GROUP1 LIVE CUTOVER AFTER D316-R1 RESOURCE-REGRESSION RECONCILIATION — IMPLEMENTATION / DETERMINISTIC INTEGRATION TESTS ONLY.**

This is a CONTINUATION of D316, not a restart from D315. Starting main must be the final verified D316-R1 docs closeout SHA. It inherits ALL D315/original D316 frozen Group1 scope except the original compile-only old-test rule is replaced by the exact surgical resource-test migration authorization in §7. No redesign or repeated closed prerequisite audits.

D316-C1 must produce the complete atomic Group1 MainActivity production state in its first implementation commit (no [skip ci]); implement shared captured-owner independent cleanup; migrate only the named existing D311 resource body/name; add the new focused integration file and preserve all other old tests; run required meaningful focused/regression/full unfiltered unit/main+test compile/assemble/existing CI; preserve every failed/final head/run and artifact evidence. Production activation remains NO; cold fully migrated process is only a future evidence condition, not execution here. Select D317 only after implementation/test/CI PASS bounded. No source/core/config/workflow scope expansion, raw runtime fallback, new Activity/recreate, SDK notifier/map attach/placeholder activation, provenance reset or global test hook.

D316-C1 NOT STARTED. D317 NOT STARTED. STOP after D316-R1 documentation closeout.
