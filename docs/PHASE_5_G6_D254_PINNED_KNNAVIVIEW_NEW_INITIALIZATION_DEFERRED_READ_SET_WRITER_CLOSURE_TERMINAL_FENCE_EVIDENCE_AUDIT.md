# D254 — Pinned KNNaviView NEW initialization / deferred read-set / writer closure / terminal fence evidence audit

Date: 2026-09-29 Asia/Seoul (2026-09-28 UTC).
Scope: static evidence audit and four documentation files only. No implementation or SDK execution.

## 1. Verdict and authoritative boundary

**Verdict B. NEW remains BLOCKED: YES. Direct NEW implementation blocker: YES. Smaller prerequisite: YES.**

INIT remains **READY bounded as established by D252**, for its authenticated exact canonical-priority / SDK_NULL constructor-argument recipe. This is bounded one-expression dispatch readiness, not certification of durable W→G custody for later NEW, and not implementation authorization.

Starting remote main verified exactly `4a08e093a291efb10573a2184b41feec65c3aabc`. Every repository read and the documentation parent are pinned to that commit. MASTER → PHASE → CURRENT_HANDOFF were read in order, followed by D253, D252, relevant D241 pinned-evidence sections and targeted current MainActivity source. No post-pin historical/branch/unreachable D254/D255 result was searched, copied or reused. The base recursive tree is untruncated and contains no AGENTS.md or AAR/JAR artifact. Dormant authority/core files did not need another audit: D253's app-level findings are retained.

**D253 §11 evidence closure was attempted but NOT achieved.** Its seven obligations are addressed below with explicit evidence limits; this document does not turn an acquisition failure into completed bytecode inspection. No new static SDK bytes were inspected. No getter visibility, exact field name, instruction offset, all-path postcondition, complete writer set or terminal rule is invented.

Evidence classes:
- **CURRENT SOURCE:** MainActivity.kt at the authoritative pin, under app/android/app/src/main/kotlin/com/rainbowphone89/asra (M line anchors).
- **INHERITED PINNED RECORD:** D241's recorded exact-binary inspection, as bounded by D252/D253. Not a fresh hash verification.
- **UNRESOLVED:** facts requiring missing pinned bytes, metadata, helper/native contracts or exact continuation identity.
- **CONDITIONAL:** logical safety obligations; neither an implemented adapter nor vendor guarantees.

## 2. Exact artifact acquisition and checksum

Required coordinate: `com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02`.

Exact attempted URL:
https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar

Expected SHA-256:
`685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`

One D254 curl request used --fail --location, connect timeout10 seconds and total limit40 seconds. It failed with exit28, **Proxy CONNECT aborted due to timeout**, zero transferred bytes. The output AAR does not exist. A bounded search of scratch and /tmp found no matching AAR/classes.jar/KNNaviView.class; /root/.gradle/caches is absent. No other version, similar binary, cached historical D254/D255 output or CI downloader was substituted. No secret or credential was read.

**Exact AAR acquired this audit: NO. SHA-256 verification: NOT PERFORMABLE, not MATCH and not MISMATCH.**
D241 records 31,732,161 bytes and the expected AAR hash; recorded class hashes are KNNaviView `d0bbafd199743ccaa317af6fec80b1653d076ef98a377c7c93fab2b3fc72ce50` and n2/e `3fb31f2b5a24327b51ab5416dd419c9ec7e6a89e755da408d9474ae68c44ea2a`. Those records do not supply the bytes or complete disassembly missing here.

## 3. getGuidance accessibility

| Required check | Finding |
| --- | --- |
| Existence of JVM call target | INHERITED PINNED RECORD: n2/e invokes W.getGuidance on success. |
| Exact getter JVM access flags | UNRESOLVED. D241's public-final0x0011 evidence is for INIT/NEW, not this getter. Do not transfer those flags. |
| Kotlin Metadata visibility | UNRESOLVED; no metadata bytes available. |
| External-module Kotlin property/getter support | UNPROVEN; internal SDK invocation does not establish supported external Kotlin access. No Kotlin compile was run. |
| Annotations, ACC_SYNTHETIC, internal or other access constraints | UNRESOLVED; neither presence nor absence asserted. |
| Supported receipt from getter | NONE established. Even lawful access would provide a momentary observation without writer/lifetime exclusion. |

No reflection, private accessor, Java visibility bridge or metadata workaround is proposed. D253's public-reference omission is not upgraded to a prohibition. Getter access may later prove possible; that alone cannot unblock NEW.

## 4. W read-set and writer closure

W means the exact physical KNNaviView instance; G means exact guidance identity.

| Logical W value | Reader established by inherited evidence | Backing field / accessor proof |
| --- | --- | --- |
| Guidance reference | n2/e success reads W.getGuidance before startWithTrip | Getter name recorded; field name, descriptor, getter body and visibility UNRESOLVED. |
| Route priority | n2/e uses W's then-current priority before startWithTrip | Actual backing field/accessor and null/default normalization UNRESOLVED. |
| Avoid options | n2/e uses W's then-current avoid before startWithTrip | Actual backing field/accessor and boxing/default behavior UNRESOLVED. |

This is the **minimum known logical mutable read-set**, not an exhaustive exact-field closure. INIT also stores trip according to D241, but available excerpts do not establish whether n2/e reads W.trip or a captured trip. Do not silently add it as a proven W read or assume it is absent. Complete callback capture fields, transitive reads and any aliases are UNRESOLVED.

### Complete enumeration of presently established semantic writers, with completeness limit

| Operation | Established writes | Evidence limit |
| --- | --- | --- |
| initWithGuidance | Supplied guidance, trip, priority and avoid stored on W | INHERITED; exact putfield targets, write ordering, branches and all throw paths missing. Current caller M4596–4601 confirmed. |
| guideNewDestinations | Priority and avoid stored on W before routeWithPriority submission | INHERITED; no assertion that these are its only effects or that it cannot write guidance/trip in an unrecorded branch. Current caller M4590–4594 confirmed. |

These are all **positively established** W read-set writer entry points in the available evidence. **Complete reachable SDK writer set: NOT ESTABLISHED.** This is not a claim that there are only two writers.

| Required writer-closure surface | D254 disposition |
| --- | --- |
| guideCancel (M4310) | App call confirmed; internal W-field effects OPEN. Return sets a UI mode hint at M4313, not SDK join. |
| KNNaviView callback handlers | All17 source forwarding paths confirmed; bodies and transitive writes OPEN. |
| Lifecycle/view handlers, constructor and UI handlers | W construction/attachment and app lifecycle calls confirmed; field defaults, UI listener writes and transitive SDK effects OPEN. |
| n2/e success/error/helper/exception paths | Deferred reads inherited; any internal writes, cleanup, reentrancy or follow-on scheduling OPEN. |
| Synthetic accessors, nested/helper classes, inherited reachable methods | No class inventory or field-reference scan available; OPEN. |
| Native/JNI, request pool, coroutine/actor dispatch, unresolved callees | OPEN/UNRESOLVED; no “no native writer” conclusion. |
| Different W sharing G/native singleton | Distinct Java object fields alone do not prove isolated effects; OPEN. |

Current source anchors are used only to delimit entry surfaces, not to repeat D253's custody design:
- M175 stores nullable naviView. M2457 creates KNNaviView, M2460 replaces the app slot, M2461–2463 replaces children/resumes map. This does not destroy SDK-held old-W references.
- M180/M4248–4253 supply currentRoutePriority; M4486 snapshots it. M4812 fixes TEST_AVOID_OPTIONS=0; both legacy operations pass0. UI priority writes are future argument producers, not direct W field writes. No arbitrary avoid change is claimed.
- M4468 captures W, M4532 routes before vendor entry, M4537 checks current pending O. That app request/callback is distinct from NEW's internal route request/callback.
- M4552 resolves sharedGuidance and M4562–4567 assign guideStateDelegate, locationGuideDelegate, routeGuideDelegate, safetyGuideDelegate, voiceGuideDelegate and citsGuideDelegate. These are G delegate writes, not proof of W guidance/options custody.
- Other sharedGuidance sites M450 (accepted access) and M1772 (snapshot probe) do not establish a stored-W initialization receipt.
- M1555–1617 forwards Activity/map/app-state lifecycle, including handleDidBecomeActive, handleWillResignActive and handleDidEnterBackground. onDestroy has no exact NEW cancel-and-join receipt.

The17 W callback forwarding operations at M4626–4791 are:
guidanceGuideStarted; guidanceCheckingRouteChange; guidanceRouteUnchanged; guidanceRouteUnchangedWithError; guidanceOutOfRoute; guidanceRouteChanged; guidanceDidUpdateIndoorRoute; guidanceGuideEnded; guidanceDidUpdateRoutes; guidanceDidUpdateLocation; guidanceDidUpdateRouteGuide; guidanceDidUpdateSafetyGuide; guidanceDidUpdateAroundSafeties; shouldPlayVoiceGuide; willPlayVoiceGuide; didFinishPlayVoiceGuide; didUpdateCitsGuide.
Dormant OriginalAPort forwards the corresponding17 via gated viewCall (M4895–4918, M5050–5105). App gates do not prove the SDK bodies read-only. Callback suppression is not proposed as a way to obtain closure.

## 5. INIT control flow and initialization postcondition

INHERITED: INIT has descriptor (KNGuidance, KNTrip, KNRoutePriority, int):void; it is final, non-native with Code. It stores supplied guidance/trip/options, branches on current guidance state, and only one branch calls G.startWithTrip. This is the entire usable recorded control-flow granularity.

| Question | Honest conclusion |
| --- | --- |
| When each W G/trip/priority/avoid field is written | Writes recorded; exact relative instruction ordering, guards and dominance over each return are UNRESOLVED. |
| Throw before assignment | No exact throw-site/exception-table inventory; cannot claim every throw means uninitialized or no effects. |
| Throw after assignment | Cannot exclude partial/full stores followed by failure or scheduled work; cannot issue a receipt from generic catch. |
| Normal-return branches | START is not guaranteed. All-return W→G/options postcondition cannot be reconstructed from a prose summary. |
| Branch-specific postcondition | UNRESOLVED; no invented guidance-state branch names or values. |
| Earliest honest adapter initialization issuance | No concrete issuance point proven. It would require an exact all-admitted-path postcondition plus control of intervening and later writers; current call history is insufficient. |
| Durable ownership from normal return alone | NO. Even a future proven momentary equality would not itself exclude subsequent SDK/app retarget. |

D252 READY bounded concerns selecting the exact INIT expression with the original arguments, not using its return as a transferable deferred-NEW initialization receipt. These conclusions therefore do not reopen or enlarge D252. No extra INIT seeding or consumed-C reuse is allowed.

## 6. NEW / n2/e ordering and unresolved paths

Only the following partial order is supported by D241/D252's record:
1. NEW stores W priority/avoid.
2. It submits trip.routeWithPriority with callback n2/e.
3. On a successful callback path, W.getGuidance and W's then-current priority/avoid are read before startWithTrip.
4. startWithTrip constructs an operation and dispatches via z/r0.a / reqOperationWithGuidanceActor (inherited evidence).

The recorded narrative places guidance lookup before use of the current options, but supplies no instruction trace proving the exact priority-versus-avoid load order, intermediate checks, repeated loads, or no later read. Do not represent the partial order as a fresh exact bytecode trace.

| Requested path fact | Status |
| --- | --- |
| NEW guidance assignment | Not established; absence not proven. NEW has no G argument. |
| Callback captures | W is reachable by the callback because it is read; exact constructor/capture fields, trip provenance and capture-vs-load choices UNRESOLVED. |
| Submission ordering | Options stores precede submission in inherited record; allocation/validation/throw ordering around it UNRESOLVED. |
| Success path | Deferred W guidance/options → startWithTrip established at summary level; exact null branches/instructions UNRESOLVED. |
| Error path | Route error handling recorded; whether every error path omits all W reads/writes, schedules nothing and terminates uniquely UNRESOLVED. |
| Exception path | Exception handlers, post-submission throws, partially executed callbacks and follow-on effects UNRESOLVED. |
| Queueing | Deferred route result and subsequent actor dispatch possible in inherited evidence; no complete queue/request-pool call graph. |
| Repeated callback invocation | Neither exactly-once nor repeatability proven. Must not assume once-only from a callback object's shape. |
| Last read of one invocation | Exact last instruction UNRESOLVED; reads before start in the described success path do not prove that no later reads exist. |
| No future invocation can read | NOT PROVEN even if one invocation's last read were independently identified. Producer re-invocation and queued work require separate proof. |

No test stub that captures immutable options at entry can fill these missing vendor facts. No such test was added or executed.

## 7. Exact terminal / cancel-and-join evidence

A usable rule must identify the exact submitted NEW and issue a supported observable receipt only after all its relevant W reads have ended, including queued/repeated callbacks and transitive work. It must exclude later reads and not certify another request. **No supported exact rule is established in available evidence.** “None” here means none evidenced for authorization, not a disassembled proof that no hidden implementation mechanism exists.

| Candidate | Safe terminal receipt? | Reason |
| --- | --- | --- |
| guideNewDestinations return | NO | Deferred callback may remain. |
| Thrown exception | NO | No proved all-throw-path no-submission/join guarantee. |
| guidanceGuideStarted | NO | No private NEW request identity/no-later-read contract. |
| FIRST/history | NO | App association/history; not private continuation completion. |
| Route callback | NO | Public/app route event may be a different request; no exact private receipt. |
| Guidance ended | NO | Guidance state is not all pending route-work completion. |
| guideCancel return | NO | No exact NEW cancel-and-join contract established. |
| SDK release return | NO | No proven issuance/identity/drain guarantee. |
| Detach | NO | Changes attachment/effect eligibility, not queued reachability. |
| Activity destruction | NO | SDK references/work may survive; not proof of W unreachability. |
| Timeout | NO | Elapsed time gives no no-later-read fact. |
| routeWithPriority callback completion | NO supported app receipt | A single invocation ending does not prove no repeat or follow-on read; private wrapper supplies no established exact completion token. |
| Request-pool/native completion | UNRESOLVED; unusable | Exact request identity, queue drainage, callback delivery ordering and join boundary unproved. |
| Actual process death | Not an in-process reusable receipt | Ends that process's execution. No live owner can use it to release W; it does not prove a clean new-process/native baseline. |

Normal return, throw, FIRST, H/O bind or any new app marker cannot manufacture this contract. C history remains history; C cannot return CONSUMED to FREE.

## 8. Fully fenced permanent never-retarget-W

**Not approved; feasibility UNPROVEN.** Permanent exclusion can remove the need for a release receipt only if initialization and every relevant writer are closed for the entire reachable lifetime. Those premises are missing.

| Required question | Decision |
| --- | --- |
| Are all relevant app writers fenced enough? | Not proven sufficient. The two legacy sites are unfenced today; hypothetical app-only fencing cannot establish SDK writer exclusion. |
| Can SDK itself later change W guidance/priority/avoid? | UNRESOLVED, not NO. Missing field-reference and reachable writer inventory. |
| Can callbacks/lifecycle/UI/internal helpers write? | UNRESOLVED. Source confirms routes into handlers but not their bodies. |
| Is keeping old-W fence after endpoint/V/Activity replacement enough? | Necessary against stale app references in the conditional design, insufficient without SDK closure and initialization proof. |
| Are different W sharing same G/native singleton independent? | NO independence proof. Separate W fields do not isolate guidance delegates, pending starts or native state. |

Abandonment is not cancellation; a late start may still affect shared G. No permanent-owner core, tombstone registry, release state machine or writer mediation rollout is frozen. Initialization history cannot remint a C realm consumed by INIT. NEW remains blocked even if a lawful getter or app-only fence later becomes available.

## 9. The smallest remaining evidence prerequisite

The missing semantic contract is **exact initialized-W tuple stability through every possible NEW deferred read**: authenticated initialization postcondition, complete relevant writer closure (including SDK callbacks/helpers/native boundaries), and either an exact no-later-read terminal rule or a justified lifetime non-retarget premise. No such contract is proven here.

The immediate smaller prerequisite is a concrete evidence dependency, not another app-custody design round: obtain the **exact AAR bytes with the required SHA-256**. Current recorded excerpts cannot answer metadata, field-reference or all-path questions; missing bytes prevent even that static analysis. Acquisition alone must not be labelled semantic closure or NEW READY. Native boundaries may still remain open after bytes become available.

Acceptance is deliberately narrow: accessible exact artifact, byte count and independently calculated matching SHA-256. Mismatch/unavailability is failure, never a substitute binary. No SDK/class loading, vendor execution, CI retrieval, build, credentials, Kakao contact or implementation. A user-supplied copy of the exact artifact may satisfy acquisition after hashing. This is one selected prerequisite only; no downstream audit/implementation is started or independently queued.

## 10. Preserved state and publication limits

D242/D245/D247/D250/D251 CLOSED bounded. R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED.
Writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.
Version0.5.21/code50 unchanged. INIT READY bounded; NEW BLOCKED.
No C.enter/INIT/NEW/FIRST/receipt/core/permanent-owner implementation, product/SDK wiring, Gradle or tests changed. No AWS/secrets/provider/Fuel/waypoint/planning operation, SDK/native/device/emulator/test/build/APK or CI run/rerun. Test/build/CI/vendor executions=0.

Exactly four docs-only changes: this new audit and latest prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing historical text remains byte-for-byte preserved. Commit uses [skip ci]. Changed-file verification must show source/test/Gradle changes=0 before commit. Documentation SHA and final remote main are reported after publication. No inherited CI result is presented as a D254 run.

## 11. Exactly one NEXT EXACT TASK

**EXACT PINNED KNSDK_UI 1.12.8-hotfix02 AAR ACQUISITION AND SHA-256 VERIFICATION ONLY**

Selected, not started. NEW remains BLOCKED pending evidence; acquisition success alone does not authorize implementation.

STOP.
