# D283 — Post-D282 dormant original-A SDK-init presentation interval custody independent audit

Date: 2026-09-30 Asia/Seoul. Requested review profile: GPT-6 Astra / Medium. AUDIT ONLY.
Starting remote main: `400370db8880773f988017770b15f7a686f86459`, fetched and matched before audit.

## 1. Verdict

**A — PASS bounded. D282 presentation custody CLOSED bounded. No concrete source/test defect found against D281 §10.** This closes the dormant local freshness core only. Factory authenticity, actual Activity lane/lifecycle, inherited-O rejection, real H/L freshness and physical view installation remain caller/integration obligations. Production activation NO; explicit active reinit NOT AUTHORIZED.

No source/test repair was made. Source/test/Gradle/Manifest/workflow changes0; tests/build/CI run or rerun0; vendor/device execution0.

## 2. Independent commit checks and reads

| Compare | Result |
| --- | --- |
| `a5d65b97b196c66a806acc10555f7e7463732e84` → `d6964ea8dbce06bbae331ffd33cd0b144d0982f8` | ahead1/behind0, one commit, exactly new source1 (+74) and new test1 (+184); no existing source/test modified; Gradle/Manifest/workflow0. |
| `d6964ea8dbce06bbae331ffd33cd0b144d0982f8` → `400370db8880773f988017770b15f7a686f86459` | ahead1/behind0, one docs-only commit: D282 provenance +43; CURRENT_HANDOFF/TEST_STATUS/FUEL_CONTRACT +8 each, deletions0. Commit explicitly [skip ci]. |

Unexpected diff **NO**. All existing F/X/H/L/P/S/V/ActiveGuidanceSnapshot sources and their existing tests are unchanged; MainActivity and KNApplication unchanged. Closeout is not a second implementation/CI run.

Read MASTER → PHASE MODEL PLAN → latest CURRENT_HANDOFF → D282 provenance → D281 → D280, then presentation/F/X/L/S/P/H/V, all nine presentation test bodies and targeted F/P/S/L test bodies, then relevant MainActivity and KNApplication. D274 §3 alone was consulted for prerequisite ordering. Fresh untruncated tree has no AGENTS.md. All48 current main Kotlin files were fetched successfully for named-symbol/product-call inventory; no broad historical re-audit or vendor/platform research.

Immutable-input anchors below use:
- R: action/LegacySdkInitPresentationCustody.kt; RT: matching test.
- F: LegacyActivityHostCustody; X: LegacyGuidanceProcessContext; H: LegacyHostGeneration; L: LegacySdkLineageHolder; S: LegacySdkInitInvocationSettlement; P: LegacySdkInitMediationSupport; V: LegacyViewAttachmentIdentity.
- M: MainActivity.kt; A: KNApplication.kt. Main prefix `app/android/app/src/main/kotlin/com/rainbowphone89/asra/`; tests use `src/test`. FT/PT/ST/LT name corresponding test files.
- D282's R is presentation custody; this audit does not use that shorthand as a process InitRequest.

## 3. Shape, trust and retention — Q1–8,21,23–24,32–33,35

R14–22 is an internal, default-final class with a private constructor. Its sole supported custody-construction surface is companion `bindOriginal(custody: LegacyActivityHostCustody, originalHost: Any, originalOwner: Any): LegacySdkInitPresentationCustody` (34–39). No overload, resolver, replacement, holder/H/L/result/error argument or reattachment path.

**Factory limitation:** R11–12 explicitly says binding and owner-level invalidation are trusted original-Activity placement operations and that the Any arguments are not authenticated against F's weak slots. This is exactly D281 §10.1's accepted premise, not an extra guarantee. A same-module caller could pass unrelated objects; a true local match would then validate that supplied tuple, not prove it is a genuine Activity/F association. Future adapter must establish and preserve exact originals. This is not a hostile-module security boundary.

| Meaningful R field | Mutability / meaning |
| --- | --- |
| custody: LegacyActivityHostCustody | private val; exact fixed F identity, no setter/rebinding |
| hostRef | private val WeakReference(originalHost) |
| ownerRef | private val WeakReference(originalOwner) |
| monitor | private val Any; one local lock |
| current: Attempt? | only mutable authority/orchestration slot; at most one current Attempt |

The weak-reference objects can naturally lose referents; they are not extra lifecycle/result ledgers. Constructor parameters originalHost/originalOwner are not properties. No duplicate strong raw original field. No destroyed/active/delivered/consumed/phase/retry/result state. R never constructs F/X/ProcessOwner/L; F11/15 and X12–13 preserve one context and generation association.

Attempt (25–30) is a non-inner default-final nested class with private constructor and one private val issuer. `belongsTo` uses ===. `issue` is the narrowly internal helper explicitly permitted by D281. Issuing a same-module standalone token does not install it in current, so construction alone is not a matching interval. No scalar, UUID, timestamp, InitRequest, Lineage, Admission, Invocation, CompletionPort, EventResult, CompletionKind, error, raw host/O/view or SDK object field.

**Retention graph:** a retained old Attempt strongly retains its issuer R; R retains F; F retains X and H, with X retaining canonical process cores. A stale token can therefore extend those objects' lifetime, and may indirectly see the issuer's one newer current token. R/F/H original host/O slots are weak (R19–20, F17–18, H94–96); H ProcessOwner has no host registry. D282 adds no raw Activity/O/SDK strong field or stored callback path. This is not a claim that a token retains nothing, that arbitrary existing process-core state is empty, or that callers may retain unlimited tokens without memory cost. The core's own state is constant-size; caller token history is outside it.

RT146–176 verifies R final/private constructor signature, exact five instance-field names/types, weak field types, final Attempt and issuer-only instance fields, excluding compiler static/synthetic mechanics. It runs50 successful begin/match/retire cycles then checks empty interval/no L. It does not directly assert Attempt constructor privacy, Kotlin internal visibility, val finality, absence of all method side effects, transitive heap shape, GC collection or leak freedom; source inspection supplies shape/behavior evidence. Final/private source is not a reflection-proof security claim. RT's only mutation by reflection is WeakReference.clear for deterministic loss; custody reflection is read-only, and it never sets current or manufactures an unsupported process schedule. Production test hooks/backdoors0.

## 4. Exact operations and lock boundary — Q9–20,22,25–31

| Method | Verified source behavior and limits |
| --- | --- |
| begin R43–50 | Under monitor, missing host OR owner clears current and returns null. Otherwise local Attempt.issue(this), store that same reference, return it. Second success replaces old identity. No real-lane, H, permission or SDK-admission assertion; weak availability is a snapshot, not a lifetime lease. |
| matches R53–61 | issuer===this AND current===attempt AND custody===expectedCustody AND hostRef.get()===originalHost AND ownerRef.get()===originalOwner. Arguments are non-null Any, so lost referents cannot match. No equals/user getter/callback/H/L lookup. Writes0, repeatable true is deliberate. |
| retireExact R64–67 | Foreign issuer or noncurrent reference: false, mutation0. Exact current: null/true. Duplicate false. An old R1 cleanup cannot clear R2. |
| invalidateOriginalInterval R70–73 | Empty false, otherwise null/true. Later begin permitted if weak originals remain. Trusted fresh owner/lifecycle operation, not a stale callback cleanup API. No permanent destroyed mirror. |

R's monitor encloses only weak get/null/reference checks, direct final local identity helpers, local allocation and current assignment. The call to Attempt.belongsTo is a final local identity comparison; Attempt.issue constructs only a local token. No nested F/H/L/P/S/O/V monitor or external/caller code. `also` is immediate local assignment, not a retained function. Fatal allocation recovery is outside the frozen contract.

| New-core operation/dependency inventory | Count |
| --- | --- |
| F lifecycle / context.hostOwner / H operations | 0 / 0 / 0 |
| L operations | 0 |
| P/S production-source references or calls | 0 |
| O mutations | 0 |
| V imports/fields/calls | 0 / 0 / 0 |
| SDK/Android dependencies | 0; only java.lang.ref.WeakReference import |
| Process request/result/error field or method dependencies | 0 |
| Stored callback/notifier/queue/scheduler/executor | 0 |
| Once-delivery state/authority | 0; words about consumption/once in comments explicitly deny it |

The weak-slot tests clear host/owner separately, then assert old match false, begin null, retire false and invalidation false. No System.gc/sleep/timing. Separate A/B fixtures share X/L/ProcessOwner, but allocate distinct F/H/presentation objects and raw host/O; cross-match and cross-retire are rejected, both rightful intervals survive. Direct assertions do not enumerate every inequality; fixture allocations plus F/R source supply distinct F/R/weak-object evidence.

The key RT122–143 schedule uses the real unchanged P over f.context.lineageHolder: ensure→Admitted→openInvocation→Opened; invalidate presentation; CompletionPort.success→STAGED with no current L; recordReturned→COMMITTED_SUCCESS with nonnull exact current L; matchesCurrent(L) true, old presentation false, next ensure Current. P57–65 constructs one S/port/invocation; P87–88 stages through S42–49; S68–75/95–104 and L82–87 publish only after normal return. PT240–253 and ST101–112 directly support that same legal synchronous schedule. LT18–26/57–65 confirm current exactness and inert duplicate completion. No fake EventResult injection or vendor invocation. Local invalidation does not poison/retract process L.

RT40–51 models delayed R1 presentation versus newer R2 with local tokens alone: old match and retire false, newer survives. It does not claim actual delayed vendor failure delivery, retain raw error or implement notification.

## 5. Nine test bodies → D281 T1–T17 — Q34

Test aliases (all nine bodies read):
- A: fixedOriginalCustodyAndRepeatedFreshnessDoNotTouchHostOrLineage (RT22–38).
- B: secondBeginSupersedesFirstAndStaleFailureCannotRetireSuccessor (40–52).
- C: wrongCustodyHostAndOwnerRefuseWithoutChangingRightfulInterval (54–62).
- D: twoActivitiesShareProcessButNeverRetargetOriginalPresentation (64–84).
- E: lifecycleInvalidationCannotReviveOldIntervalEvenWithSameHostGeneration (86–100).
- F: clearedWeakHostRefMakesOldTokenStaleAndNewBeginUnavailable (102–110).
- G: clearedWeakOwnerRefMakesOldTokenStaleAndNewBeginUnavailable (112–120).
- H: processSuccessSurvivesLocalPresentationInvalidation (122–144).
- I: exactAttemptAndCustodyHaveOnlyBoundedWeakLocalState (146–177).

| D281 obligation | Direct D282 assertion | Source / inherited supplement | Limit |
| --- | --- | --- | --- |
| T1 fixed F/X/H | A28–37 same F/X/owner and unchanged H/L diagnostics | R15 val; F11/15 fixed X/H; FT48–61 same generation across lifecycle | Diagnostic equality alone is not identity proof; immutable fields supplement |
| T2 fresh begin/match | A32–34 nonnull token, exact match true | R43–60 reference issuance/checks | Fake Any originals; factory authenticity external |
| T3 second begin | B42–46 different tokens, old false/new true | R48 replaces only current; no H/L call | No process retry/admission evidence |
| T4 wrong F | C58 false then rightful C61 true | R59 identity check | Does not validate factory's original binding |
| T5 wrong host | C59 false then C61 true | R60 === weak host | No physical Activity assertion |
| T6 wrong O | C60 false then C61 true | R60 === weak owner | No O state or monitor proof |
| T7 foreign token | D76–83 cross-match/retire false, rightful true | R59/65 issuer/current; exact final token | Supported module contract, not reflection security |
| T8 retire old/new | B47–51 old false/new valid, exact true then false | R64–67 exact cleanup only | No external cleanup effect |
| T9 invalidate | E90–97 true, old false, duplicate false, new nonnull/true | R70–73 no permanent state | Owner-level invalidation requires trusted placement |
| T10 same-H lifecycle model | E93/98 same H; E96 old still false | FT174–188 real core destroy prevents reactivation; H112–113 rejects INVALIDATED | No Android lifecycle or future product destroy check claimed |
| T11 weak host | F105–109 clear, stale, begin null, empty | R44–46; no production hook | Deterministic slot loss, not real GC timing |
| T12 weak O | G115–119 analogous assertions | R44–46 | Does not prove Activity/O lifetime |
| T13 shared process, separate A/B | D70–83 same X/L/owner, distinct H/tokens; no retarget | Fixture13–16 creates distinct originals/F/R; FT64–77 | Not real Activity recreation |
| T14 process success after invalidation | H131–143 staged then exact current L while local token stale | Unchanged P/S/L chain; PT240–253, ST101–112, LT18–26 | No vendor call, UI delivery or live callback evidence |
| T15 delayed R1/new R2 | B45–48 old false/retire false, second remains true | R local-only state and exact retire | Delayed failure modeled only as token freshness |
| T16 repeatable match | A33–34 true twice | R58–61 writes0 | Does not enforce once delivery |
| T17 bounded structure | I148–176 field whitelist, weak types, issuer-only final token,50 cycles | R/F/H source; FT306–329 weak custody inventory | Reflection not full heap proof;50 cycles not leak proof |

The original D281 text also mentions destroy integration predicate refusal. That is a downstream F/H/product placement gate, not a destroyed flag in R: inherited H/FT establish permanent H invalidity; no actual Android/product predicate implementation or test is represented as completed here. This preserves D281 §10.6 and D280's explicit caller boundary rather than silently replacing an integration guarantee with aggregate CI.

## 6. Product inventory and unchanged scope — Q36–38

All48 main Kotlin source files were retrieved at the starting head. Counts below are static sites classified by product reachability, not runtime invocation totals. The docs-only D283 change preserves their blobs.

| Surface | Product count / evidence |
| --- | --- |
| Presentation custody | 0; only its own declaration/factory/helpers in main source |
| ProcessContext | 0; dormant accessor/isolated factory definitions only |
| ActivityHostCustody | 0; own assembly and new dormant presentation type reference are not product integration |
| Canonical L holder | 0; X's dormant and isolated allocations, P and dormant M references do not wire product |
| P/S mediation/settlement | 0; S construction inside unused P is dormant |
| V attachment | 0; M239/279 begin/finish helpers have no caller |
| Startup clean issuer | 0; Ownership301 definition only |
| enterInit | 0; HostIngress371 definition only |
| Raw initializeWithAppKey | 1, M2428 |
| sdkInitialized writes | 2 including M175 declaration=false; exactly one later assignment M2448=true |
| O.onSdkReinitialized | 1 product call, M2449 |
| KNNaviView constructor | 1 product site, M2458 |
| Direct Activity delegate setters | 6, M4563–4568 |
| Legacy raw INIT / NEW | 1 / 1, M4597 / M4591 |
| Direct startWithTrip / startWithoutTrip | 0 / 0 |

A whole-source `view.initWithGuidance` search has two hits: product M4597 and the existing dormant fixed SDK expression in LegacyGuidanceSdkInitEntry29. The latter is not a second product INIT. Similarly dormant M H/L/V helper operations are not reported as zero references; their product callers remain zero.

A still calls KNSDK.install after super.onCreate, with no X/P/S/R wiring. M2409–2453 still uses Boolean guard/raw initialize and a UI-thread closure; success sets Boolean, notifies raw O and attaches. M2456–2486 constructs/publishes raw view, removes/adds children and may install a placeholder, without canonical R/H/L/V attachment composition. Those facts are residual placement work, not a D282 core defect.

## 7. Independently retrieved historical CI — Q39

[Android Foundation run36614424085](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36614424085), build job109563681581, attempt1. Run metadata head and checkout log both exactly `d6964ea8dbce06bbae331ffd33cd0b144d0982f8`.

| Evidence | Observed |
| --- | --- |
| Model interpreter contracts | SUCCESS; log tests479 / pass479 / fail0 |
| Android command | `gradle -p app/android :app:testDebugUnitTest --stacktrace`, no --tests filter |
| compileDebugKotlin | Executed at18:47:58 UTC during unit command, no UP-TO-DATE marker |
| compileDebugUnitTestKotlin | Executed at18:48:43 UTC |
| testDebugUnitTest | Executed; BUILD SUCCESSFUL in1m54s at18:49:03 UTC |
| assembleDebug | BUILD SUCCESSFUL in25s at18:49:28 UTC; compilation then UP-TO-DATE |
| Upload debug APK | FAILURE at18:49:29 UTC: Artifact storage quota has been hit |
| Overall build job / workflow | FAILURE, failing executed step is upload only |

Exact error: `Failed to CreateArtifact: Artifact storage quota has been hit. Unable to upload any new artifacts. Usage is recalculated every 6-12 hours.`

No rerun, no local or separately filtered focused command, no individual nine-test XML retrieval or claim. Nine source @Test methods reside in the normal unit source set and the unfiltered suite passed; aggregate logs alone are not per-method XML evidence. Relevant existing tests are likewise covered by aggregate suite evidence, with targeted source assertions reviewed above. The docs closeout `400370d...` is [skip ci], docs-only, not a second implementation validation. This audit only retrieved existing metadata/logs. No artifact availability, APK install, SDK callback, vendor/device execution or runtime activation is inferred.

## 8. Forty-question disposition index

| Questions | Finding / anchor |
| --- | --- |
| Q1–3 | Final/internal/private, sole trusted bindOriginal; authenticity limitation accepted and explicit, §3 |
| Q4–8 | Exact five R fields, fixed F, weak originals, opaque issuer-only token, only current mutable authority, §3 |
| Q9–12 | Missing weak ref clears; fresh token supersedes; all five identities required; matches repeatable, §4 |
| Q13 | Only local interval freshness, never process/H/L/lane/UI/once authority, §§3–4/9 |
| Q14–16 | Exact old/foreign/duplicate retire inert; invalidate reusable, no destroyed mirror, §4 |
| Q17–19 | Deterministic weak loss and A/B isolation, §§4–5 |
| Q20–22 | Legal unchanged process success survives local invalidation; process results not retained; stale R1 rejected, §4 |
| Q23–24 | Once-delivery authority0; callback/notifier/queue0, §§3–4 |
| Q25–30 | H/L/P/S/O/V operations0, SDK/Android dependencies0, §4 |
| Q31–33 | Local-only monitor; issuer→F/X/H retention accurately stated; reflection/50-cycle limits, §§3–4 |
| Q34–35 | Nine bodies mapped to17 obligations with limitations; only weak clear mutation by reflection, §§3/5 |
| Q36–38 | Existing files unchanged, zero product integration, fresh raw inventory qualified, §§2/6 |
| Q39 | Exact implementation-head historical CI verified; upload-only failure; no rerun/XML overclaim, §7 |
| Q40 | Bounded evidence only; integration/product guarantees remain open, §9 |

## 9. Evidence boundary, preserved states and next prerequisite

D282 proves local original-A tuple freshness, exact supersession, stale cleanup protection, weak raw-original retention shape and process-result independence. It does not prove actual Android association/factory authenticity, Android main lane, H CURRENT, no inherited O lock, actual SDK callback delivery, immediate async UI, current L at real delivery, V physical attachment, once delivery, live KNSDK integration, explicit reinit or product activation. D280's real caller lane/no-inherited-exact-O checks remain mandatory and OPEN; R.matches never substitutes for them.

D278 CLOSED bounded after D280; D275/D272/D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

**Earliest remaining selected prerequisite:** D274 §3 requires current canonical H/L before V physical installation/commit and forbids reconstructing V from a raw view. D281 §§6–7 supplies L/original-A presentation ordering but explicitly leaves V placement open; D282/D283 now supply/close the local presentation identity prerequisite. M's live attach/placeholder path still does not own an exact canonical attachment interval, while M239/279 helpers remain uncalled. Therefore the next bounded design review is per-Activity V custody/physical-installation placement under same F/X/H/L plus presentation identity. Lifecycle forwarding/catch-up, immediate asynchronous notification and atomic product migration remain later/open; none is silently implemented or authorized by this selection.

Exactly one NEXT EXACT TASK:

**GPT-6 Astra / Medium — PER-ACTIVITY EXACT VIEW ATTACHMENT / CANONICAL H+L+PRESENTATION CUSTODY AND PHYSICAL INSTALLATION PLACEMENT DESIGN / EVIDENCE AUDIT ONLY**

Status NOT STARTED. This selects the dependency only; it does not perform its design, wire SDK/H/L/V/C, activate delegates/INIT/NEW, or reopen closed cores without new concrete evidence.

## 10. Documentation closeout

Only this new audit and newest prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. All previous text preserved. Commit uses [skip ci]. Exact final commit/main is reported after successful remote verification; no self-referential future SHA is invented here. STOP.
