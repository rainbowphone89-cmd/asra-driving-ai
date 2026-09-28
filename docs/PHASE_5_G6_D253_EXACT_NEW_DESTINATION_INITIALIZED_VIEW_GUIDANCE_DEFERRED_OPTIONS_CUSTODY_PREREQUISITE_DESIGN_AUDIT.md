# D253 — Exact NEW-destination initialized-view guidance / deferred options custody prerequisite audit

Date: 2026-09-29 Asia/Seoul (2026-09-28 UTC). Requested model/reasoning: GPT-6 Astra / Medium.
Scope: source/design/evidence and documentation only. Source0/test0/Gradle0; test/build executions0; CI reruns0; vendor executions0; FIRST changes0; writer rollout0.

## 1. Verdict and exact input

**Verdict B. NEW remains BLOCKED: YES. Direct NEW implementation blocker YES; smaller prerequisite YES.** Current code has no exact initialized W→G receipt, no exclusive fence over every relevant same-W writer, and no demonstrated terminal receipt for NEW's internal deferred continuation. A never-reuse policy is a conditional containment design, not a source-proven closure of these missing premises.

INIT remains D252 READY bounded for the authenticated exact null-configuration-argument recipe; it is neither implemented nor selected for implementation. Combined INIT/NEW implementation remains blocked. No silent mode drop, extra INIT seeding, G.startWithTrip substitution or UI authority is accepted.

Remote main independently verified as `b4ac45cfcd8995d71c7d1d67048850796db4ef13` before work. Reads pinned to that commit. Read current handoff, D252, only D241's relevant recorded binary/custody sections, current M/V/HI/C/E/O/F source. Inventoried all 44 src/main Kotlin files; no Java or AGENTS.md in the untruncated tree. No broad historical re-audit.

Evidence labels:
- SOURCE: pinned current application source; anchors below refer to this input.
- INHERITED BINARY: D241/D252 recorded inspection of knsdk_ui 1.12.8-hotfix02, not newly reverified bytes.
- PRIMARY REFERENCE: current official Kotlin KNNaviView API page, not proof of exact pinned bytecode or absence of undocumented internals.
- DESIGN/CONDITIONAL: proposed safety requirements, not implemented or tested.

Additional binary access was justified narrowly by unresolved getter visibility/Kotlin metadata, complete W field-writer set, and last-read/terminal-path questions. A single download attempt from the exact Maven AAR URL failed with curl28 / Proxy CONNECT timeout before data arrived. No new AAR/classfile inspection succeeded, no SDK code ran, no CI was used as a downloader. Do not confuse an attempted inspection with completed evidence.

## 2. Frozen missing authority

One exact NEW interval requires W, G, trip, canonical typed priority, avoid, endpoint/binding/attempt and initialized-view evidence. D242 preserves options; D247 proves momentary parked facts; D250 proves six actual delegates and owns no-entry denial only after exact disarm. None prevents a later writer from changing W's internal guidance/priority/avoid.

INHERITED BINARY: guideNewDestinations writes view priority/avoid, submits trip.routeWithPriority, then n2/e later reads W.getGuidance and W's then-current priority/avoid before startWithTrip. NEW does not receive G. This premise stays frozen; an exact pre-call tuple is insufficient across deferred work.

A correct design must prevent conflicting writes **before they reach W**, not merely reject FIRST, revoke E, notice O supersession or observe changed route configuration afterward. The wrong vendor start could already have occurred. No app-side marker can manufacture a missing SDK completion guarantee.

## 3. Initialized W→G evidence candidates

| Candidate | Classification | What it does and does not establish |
| --- | --- | --- |
| Prior exact initWithGuidance invocation | Historical attempted write | Fixed W/G args are evidence of the call. Inherited bytecode records assignment behavior, but a complete path/throw/return proof and subsequent writer coverage are not recorded. Current legacy call creates no exact receipt. |
| INIT normal return | Historical return | Not automatically a durable initialization receipt or START guarantee. Must prove relevant postcondition on every admitted return and absence of later retarget. |
| Current W guidance getter | Momentary observation, access not yet confirmed for app Kotlin | Even a successful === G result only proves that instant; cannot fence deferred state. |
| App-owned initialized-view receipt | Missing | No current type/token issued solely after authenticated W/G initialization and invalidated/fenced for every relevant writer. |
| OriginalPair | Insufficient for initialization | M1491 onward contains key/root/claim/mode/weak W/trip/publicationUsed; no G initialization fact or writer reservation. |
| V attachment Token | Attachment-interval identity only | V commits a trusted report of physical attachment with H/L markers; no guidance, recipe or deferred vendor state. |
| Six-slot exact proxy installation | Installed delegate identity on G | Does not prove which G is stored in W or reserve W's options. |
| FIRST/HISTORY_COMMITTED | Exact app start association/history | F binds original trip/owner from SDK observation; it carries no NEW route invocation ID or n2/e completion claim and does not inspect W.guidance. |
| safeDrivingAfterCancel | Mutable UI/history hint; insufficient | Set after guideCancel return and reset elsewhere. Neither exact W/G receipt nor route-drain proof. |

**Current initialized receipt exists: NO.** The missing primitive is authenticated initialization evidence coupled to a writer exclusion contract, not merely a class named InitializedViewGuidance.

A future genuinely supported prior INIT might supply evidence only after proving its exact assignment/postcondition and guarding all subsequent mutation. A post-INIT exact guidance read could corroborate current association if legally accessible, but without a writer fence it remains a snapshot. Synchronous START can corroborate G/trip association, not W's stable stored-G identity or absence of outstanding SDK work. No issuance rule is authorized yet; do not add an extra INIT solely to mint a token.

### Getter accessibility: explicitly unresolved

D241 records n2/e invoking W.getGuidance, so a JVM getter used by SDK code exists. That alone does not establish Kotlin external-module visibility: access flags, Kotlin Metadata visibility and annotations must be checked on the exact pinned class. No current src/main code calls W.guidance/getGuidance, and no compile test was run.

The [official Kotlin KNNaviView reference](https://developers.kakaomobility.com/reference/android-ui-ref-kotlin/class-KNNaviView), reviewed in D253, documents INIT/NEW/cancel and callback forwarding but does not expose a guidance property/getGuidance entry in the retrieved page. Omission is not proof that access is impossible. **Reliable direct production Kotlin access: UNPROVEN**, not asserted YES or impossible. No reflection or private accessor workaround is selected. The lifetime blocker remains even if access is later established.

## 4. Exact application writer / reader inventory

M=app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt. Other core source files are under action/.

| Source / operation | Class | Guidance / priority / avoid consequence |
| --- | --- | --- |
| M4596–4601 view.initWithGuidance | Legacy direct writer | INHERITED BINARY: stores supplied G/trip/priority/avoid on the same W. No NEW custody owner check. |
| M4590–4594 view.guideNewDestinations | Legacy direct writer | INHERITED BINARY: stores priority/avoid and initiates deferred reader on W. No owner fence. |
| M4468 captures view=naviView; M4532 route callback then M4537 exact O pending check | Legacy deferred caller | Checks O generation/trip, not W/G deferred ownership. Captured W can outlive replacement; check does not cancel older internal NEW continuation. |
| M4552 sharedGuidance | Legacy argument resolver | Supplies guidance for INIT. Different G is conditional on actual SDK object change; no claim every launch returns a different G. |
| M4562–4567 six delegate assignments | Legacy direct G delegate writer | Changes callback routing on G, not proven W internal guidance/options writer. Separate activation gate; can invalidate proxy evidence. |
| M180 currentRoutePriority default; M4248–4253 cycling; M4486 capture | UI scalar writer/read | Not a direct W write. Changes future legacy INIT/NEW arguments. guidanceActive guard is UI state, not deferred ownership. |
| M179 safeDrivingAfterCancel=false; M4313=true; M4606=false; dormant original-A presentation M5144=false | UI/mode selector writes | Not W guidance assignment. M4588 chooses which legacy vendor operation runs; never initialization authority. |
| M4812 TEST_AVOID_OPTIONS=0; M4593/M4600 pass it | Fixed legacy avoid producer | Both current legacy call sites use 0. No demonstrated arbitrary UI avoid setter or legacy 0→different value path. A future exact recipe may differ; a legacy call would then overwrite it with 0. |
| M175 naviView initially null; M2455–2464 creates W, assigns M2460, replaces canvas children | Lifecycle/attachment writer | Changes app-selected W, not proof the old object or deferred callback is destroyed. No initialized receipt. |
| M1555–1617 lifecycle callbacks | Lifecycle effects | O discontinuity, SDK app-state/map lifecycle calls; no explicit NEW drain/join receipt. onDestroy does not prove old W unreachable from SDK work. |
| M4310 guideCancel | App SDK operation, internal effects incompletely inventoried | Return sets safe-driving hint. Not classified as harmless to all relevant SDK state without pinned body analysis. No deferred drain evidence. |
| M4626 onward callback forwarding and original-A viewCall forwarding | App calls into SDK view handlers | Such calls reach W methods. Their relevant field-write effects are not established by D241's limited excerpts; must be included in SDK write-set closure, not assumed read-only. |
| Future named trusted INIT/NEW adapter | Design only, not installed | Must be exclusive entry to relevant app mutations, preserving exact domain and stale-writer denial. |
| n2/e deferred callback | SDK deferred reader | INHERITED BINARY: reads stored W guidance/priority/avoid before startWithTrip; error path handles route error. |
| Other SDK/internal/native/reflection writers | Unclosed evidence set | Current app source inventory cannot establish absence. No claim SDK independently retargets on every callback; no opposite guarantee either. |

All main Kotlin files were searched for INIT/NEW names, KNNaviView access, guidance/priority/avoid accessors/assignments, currentRoutePriority, safeDrivingAfterCancel and naviView assignment. No additional explicit application calls to INIT/NEW, no direct W guidance/priority/avoid setter, and no initialized/deferred receipt were found. Reads of KNRoute.priority/avoidOptions and KNTrip.routeConfig elsewhere are not W's mutable fields; fake planning metadata is not a W writer.

Known app mutation entry points are narrow enough to mediate practically, but **current coverage is zero at the two legacy INIT/NEW call sites**, and SDK call effects are not exhaustively closed. No broad all-app rollout is selected. Immediate semantic writer subset: same-W INIT and NEW, any subsequently verified field setter, and any callback/cancel/lifecycle view operation proved to mutate the same read-set. View replacement must revoke admission of old identities while retaining old-domain non-reuse; it must not erase a outstanding fence.

## 5. Retarget counterexamples, with exact qualifications

### Same guidance, changed priority is already enough

1. Grant initially exact W/G1/trip1/options1 and a hypothetical admitted NEW1.
2. NEW1 submits internal route1; its n2/e has not yet read W state.
3. Another app request reaches M4590 or M4596 on the same captured W with selectedRoutePriority2. This path has no C/W-custody check. Current UI cycling supplies differing priorities in eligible UI states; no probability or guaranteed UI timing is claimed.
4. The later internal reader for route1 sees priority2 rather than priority1. It may use the wrong options even if G remains G1.
5. O supersession may refuse app callbacks; it does not stop SDK n2/e from issuing startWithTrip.

An app route callback already passed M4537 before NEW1 starts; subsequent H/O changes cannot recall that SDK work. The new app request can be current for its own generation while the old SDK continuation still exists.

### Guidance/avoid variations

M4596 can store the guidance returned by M4552. If it differs from G1, the deferred reader can use G2. This is a conditional identity counterexample; G change is not needed for the priority race. Avoid is currently always 0 at legacy sites: an options1.avoid≠0 future exact request could be overwritten by 0; two current 0-valued legacy launches do not demonstrate a nonzero avoid change. Direct SDK option writers remain unverified, not invented.

A replacement of naviView with W2 does not itself modify W1's stored fields, but W1's pending continuation still exists if it retains W1. Already captured legacy closures can still call W1. Forgetting its custody owner on replacement would allow stale writes.

**Required prevention:** admission denial before every conflicting operation reaches W, including stale captured references and successor launches. Detecting a mismatch, rejecting FIRST, revoking E or replacing the Activity slot afterward cannot repair the earlier vendor decision.

## 6. Smallest plausible custody domain and adapter (conditional)

Natural read/write exclusion domain is the **exact physical W**, not one endpoint: endpoint replacement on the same W must not create a fresh unfenced owner. A narrow trusted per-view adapter could retain W and the associated G privately, while an SDK-free core holds app-issued exact domain/G/trip/binding/attempt/attachment markers and copied options. No raw global registry is forced by current evidence; do not add one. Marker authenticity and one-owner-per-same-W construction must themselves be enforced by trusted placement.

Conceptual obligations, not frozen class/API/state names:
- distinguish no authenticated initialization from initialized-and-admissible, reserved before NEW, and non-reusable/in-flight-or-uncertain;
- acquire exclusive exact W admission on the original lane **before C.enter**, before any plan seam capable of allowing a conflicting writer and before NEW's own state writes;
- reserve exact recipe/attempt and reject all conflicting same-W writers, including another NEW, INIT, direct property writes and any SDK-method writer proved relevant;
- release JVM monitor before any SDK operation; use short synchronized decisions or serialized-lane decisions for logical ownership, never a monitor spanning asynchronous work;
- after successful enter keep ownership through normal return, throw, callback, app loss and uncertainty; C remains consumed;
- pre-enter failure may relinquish only a reservation proven never to have submitted or mutated vendor state, under exact owner identity. This is not post-entry cancellation or a native completion receipt;
- no queued retry, timeout, generic arbitrary write callback or secondary entered Boolean;
- stale tokens never reopen or release a successor; dropping the endpoint/pair/V token must not drop the fence for still-reachable W.

C remains the one-shot entry authority; it does not serialize independent legacy writers. Pair/key/V/H/O markers reject stale callers and corroborate exact interval but cannot replace physical writer exclusion. D242 copied options remain available; the problem is W being overwritten, not losing the copied values.

Different W has distinct view fields but may share G, trip, SDK singleton/native state and delegates. Per-W exclusion is the smallest local read-set domain, **not proof that W2 NEW is independently admissible**. No new C realm or fresh FREE is minted for another view. Cross-view shared-G safety remains a separate explicit prerequisite/gate.

No core implementation is ready: FREE/HELD/TERMINAL state names with a release transition would falsely freeze semantics before initialization provenance, field-writer closure and a terminal/no-reuse rule are proven. A conditional adapter concept is supportable; an unconditional release-capable custody core is not.

## 7. Lifetime termination candidates

The needed fact is: this particular submitted NEW can no longer perform a future relevant W guidance/priority/avoid read. App eligibility is different.

| Candidate signal | Source-backed usable terminal receipt? | Bounded finding |
| --- | --- | --- |
| guideNewDestinations normal return | NO | Deferred internal callback can still be pending. |
| Exception from NEW | NO | No proved all-throw-path guarantee of no submission/no late work; D252 ambiguous history preserved. |
| guidanceGuideStarted / FIRST HISTORY_COMMITTED | NO | Exact app association, not n2/e invocation identity, callback multiplicity or drain. |
| Public route callback / route success | NO | May be the app's earlier route request or unrelated guidance route event; no link to completion of NEW's private callback. |
| H/O bind | NO | App-owned observation mutation, no vendor queue join. |
| Guidance ended | NO | An observation about guidance, not all pending route work. |
| View/Activity detach, V retirement, H/O loss | NO | Denies effects/admission; does not remove SDK-held references or cancel internal work. |
| New launch request | NO | Potential conflict, never a receipt for old work. |
| Timeout | NO | Time is not completion. No timer-based release. |
| App cancellation / guideCancel return | NO | No recorded exact NEW continuation cancel-and-join guarantee. |
| SDK release return | NO | No proven exact deferred reader drain; C.observe(SDK_RELEASE_RETURN) is shape-only. |
| routeWithPriority callback completion | Not available as a supported exact app receipt | Hypothetical verified completion of the exact internal invocation after its last read would be useful, but wrapper API supplies no such callback/token and inherited evidence does not prove no re-invocation or queued work. |
| Actual old W becomes unreachable from every app/SDK continuation | Logically no future access, but not app-observable proof here | Activity onDestroy/slot replacement/weak reference alone does not prove this. Cannot use GC assumptions as a release operation. |
| Actual process death | Ends that process's in-memory execution, not a reusable in-process receipt | No old owner survives to grant reuse. Does not certify new-process clean native baseline. |
| Exact terminal continuation receipt | NONE identified | Need source-backed issuance/identity/no-later-read contract; must not invent it. |

INHERITED BINARY establishes that the listed W reads precede a startWithTrip invocation on a successful n2/e path. If a START were proven causally from that exact invocation, it would imply those preceding reads occurred for that invocation. Current FIRST has no n2/e request ID, and recorded excerpts do not establish complete no-read-after/no-loop/no-second-callback guarantees. Therefore START cannot release custody. Do not claim “every START means the route callback drained.”

SDK-internal write assumption is also unclosed: D241 inspected selected methods, not every bytecode write to the backing fields or every inherited/helper/native path. App fencing cannot stop an independent SDK retarget. A future proof must show relevant internal writes either belong to the same fixed invocation and preserve its tuple, or are excluded for the lifetime. No undocumented guarantee is assumed.

## 8. Conservative non-reuse and INIT relationship

**Never retarget W after NEW could avoid needing a release receipt, conditionally.** If all relevant app writes are fenced and the pinned SDK cannot independently change the read-set inconsistently, it could be safe to keep that exact W permanently unavailable for new writes for its remaining in-memory lifetime. It need not assert that deferred work has finished.

Not selected as a completed solution:
- SDK writer closure and initialization issuance remain unproven.
- Owner/tombstone must survive endpoint, V, Activity slot and lifecycle loss while stale references/SDK work can still reach W. A weak-only owner or removing the map entry on detach would lose the fence.
- Abandonment may preserve physical W state yet still permit a late native start; it is not cancellation, resource reclamation, safe shared-G reuse or permission for a new view to interfere.
- View “destruction” in app code is not evidence that the object can no longer be read. Actual process death is a boundary, not a reset API.
- Resource/liveness costs and legitimate callback effects must be considered; do not blindly block every callback and break existing HI forwarding.

A future exact prior INIT is a possible initialization producer, not an extra seeding call. Its normal return would require a verified assignment/postcondition and exclusive writer coverage; a lawful post-call getter can only strengthen the observation. FIRST does not grant durable W ownership.

**C-mode constraint:** current C.prepare requires FREE, and a successful trusted INIT consumes its realm permanently; no supported consumed→FREE transition exists. Thus INIT→NEW on the same C realm/attempt is not authorized even if a view receipt were later proven. Initialization history cannot remint C. A potential receipt producer/adoption path must identify independently valid admission; legacy safe-driving state is not a substitute. D253 records this constraint without widening scope into C reuse.

| Transition | Custody finding |
| --- | --- |
| INIT → NEW same W/G | Conditional only after authentic initialized evidence, no conflicting outstanding work, complete fence and separately valid C admission; currently BLOCKED. |
| NEW → NEW same W/G, even identical options | Deny while pending/uncertain; no queue. Same values do not prove same operation or safe repeated native start. |
| NEW → INIT same W or different G | Deny while pending/uncertain. A retargeting INIT is exactly the counterexample. |
| NEW → different trip/options on same W | Deny absent proven terminal release; options-copy availability changes nothing. |
| Different W, same G | Not automatically independent; shared G/native/delegate constraints remain. |
| Different W/G | May be a distinct field domain, but no automatic C/process authorization or clean baseline. |
| Old W abandoned | Keep no-reuse fence if adopted; no drain claim and no stale token resurrection. |

No new mode policy drops NEW or substitutes another operation.

## 9. Failure / custody matrix

This is a conditional design obligation matrix, not an implemented owner or executed SDK test.
I=initialization evidence missing; R=reservation before submission; U=submitted/in-flight-or-uncertain; A=app-ineligible but still non-reusable; T=exact terminal receipt (currently unavailable).
Current NEW eligibility is BLOCKED in every row. “Vendor count” describes the modeled admitted interval or conflicting call; D253 actual execution count is always0. X means C CONSUMED; history never rolls back.

| # / case | Required custody condition | Writer allowed/denied | Future NEW eligibility | C effect | Modeled vendor count | Safe release proven? |
| --- | --- | --- | --- | --- | --- | --- |
| 1 No initialized W→G evidence | I | NEW denied | blocked | unchanged/pre-entry denial only | 0 | no held interval to release |
| 2 Exact current getter only | I/observation | NEW denied without other premises | blocked | unchanged | 0 | NO |
| 3 NEW begins exact tuple | R→U before expression | only reserved exact operation allowed | subsequent NEW denied | X if enter wins | 1 | NO |
| 4 Second NEW before continuation | U | conflicting NEW denied before W | blocked | original X retained | second0, total1 | NO |
| 5 INIT same W during NEW | U | INIT denied | blocked | original X retained | conflicting0 | NO |
| 6 INIT different G same W | U | INIT denied | blocked | original X retained | conflicting0 | NO |
| 7 Legacy G writer bypass | U breached | must fence; current legacy path bypasses | unsafe/blocked | X not repair | may add1 if bypass allowed | NO |
| 8 Priority replacement | U | relevant mutation denied | blocked | X retained | conflicting0 when fenced | NO |
| 9 Avoid replacement | U | relevant mutation denied; current legacy avoid=0 qualification applies | blocked | X retained | conflicting0 when fenced | NO |
| 10 naviView replaced | U→A for old admission | W2 assignment not itself W1 mutation; old-W writes still denied | old W blocked; W2 separately unproven | no reset | +0 | NO |
| 11 V retired | U→A | retarget still denied | blocked | no reset; existing loss applies | +0 | NO |
| 12 H/O superseded | U→A | successor same-W write denied | blocked | X retained | conflicting0 when fenced | NO |
| 13 C consumed exact | U remains | C match not writer permission | blocked | X unchanged | +0 | NO |
| 14 Normal return | U remains | conflicts denied | blocked | NORMAL_RETURN | total1 | NO |
| 15 Throw | U/uncertain remains | conflicts denied | blocked | AMBIGUOUS_THROW | total1 | NO |
| 16 Synchronous START | U remains | callback under existing HI gates, not retarget permission | blocked | START_OBSERVED if F commits | total1 | NO |
| 17 Delayed START | U/A remains | existing freshness decides effects | blocked | history if valid | total1 | NO |
| 18 No START ever | U remains | conflicts denied indefinitely under candidate policy | blocked | X retained | total1 | NO; no timeout |
| 19 Lifecycle detach | A | app effects denied as existing; no reopening writers | blocked | consumed loss/history retained | +0 | NO |
| 20 Guidance ended | U/A | not permission to overwrite W | blocked | GUIDANCE_ENDED history if exact | +0 | NO |
| 21 App cancellation | U/A | relevant mutation effects require proof; return never releases | blocked | no rollback | separate cancel may run only under its authority | NO |
| 22 SDK release | U/A/unknown | no automatic writer admission | blocked | shape-only history | no extra NEW | NO |
| 23 Process/view destruction | A until actual liveness ends | no stale reuse | blocked/no live same-domain admission | no FREE | no extra NEW | view event NO; actual process death ends execution, not receipt |
| 24 Hypothetical exact terminal receipt | T only if future supported proof | release rule not defined today | no current authorization | X still X | total1 | NONE available |
| 25 Duplicate stale writer after supposed end | no fake T; retain U/A fence | stale identity always denied, including against successor | blocked | winner preserved | conflicting0 | NO current release rule |

Pre-enter reservation rollback can only concern proven unsubmitted/unmutated local admission, not cancellation after enter. A false enter preserves the legitimate winner; it cannot release another owner's U state. Matrix release decisions never grant FREE/root settlement.

## 10. Deterministic evidence strategy

Existing Mockito/Robolectric final non-native view method mocking remains available (D241/D252 evidence). A future conditional per-W adapter/core test can queue a deterministic continuation that deliberately reads mutable W-model fields **when released later**, rather than capturing immutable G/options at submission.

Required adversarial schedules:
- baseline without fence: NEW1 pending, INIT/NEW2 replaces stored values, then release deferred reader and observe the wrong tuple;
- fence present: conflicting INIT, second NEW, priority/avoid writes and stale captured-view callers are rejected before any field mutation;
- vendor return with no callback; throw after enqueue then delayed callback; synchronous START and delayed START; none releases owner;
- view replacement/V retirement/H/O supersession/detach invalidate effects but keep old-W writer denial;
- no callback forever does not enable timeout or retry;
- exact initialization observation without authenticated issuance/writer coverage cannot admit;
- duplicate/stale release never opens a successor; different W with shared G is not assumed independent.

These tests can establish app-state/exclusion logic under explicit fake SDK assumptions. They cannot prove actual n2/e callback count, all real field writes, a hidden cancellation/join guarantee or native lifecycle. Real bytecode field-write/control-flow evidence must define the adapter obligations first. No tests or vendor calls were executed now; no mock-only “NEW ready” claim.

## 11. Required next evidence: smaller than another broad custody audit

The smallest next task is one **pinned SDK read-set/write-set and terminal-fence evidence audit**. It is selected before a receipt core or writer-boundary implementation because those APIs' admissible issuance and lifetime semantics remain undecidable from recorded excerpts.

Required concrete output, not a broad product redesign:
1. Obtain exactly knsdk_ui 1.12.8-hotfix02 AAR and verify known SHA256 685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f. Inspect static bytes only.
2. Resolve KNNaviView.getGuidance access flags/Kotlin metadata and whether supported Kotlin property access is valid; no reflection workaround.
3. Identify actual fields/backing accessors for guidance, priority, avoid and enumerate every reachable writer in the pinned relevant classes/helpers, including INIT/NEW/cancel and callback/lifecycle handlers. Mark native/unresolved calls rather than claiming closure.
4. Trace exact INIT assignment/return/throw paths to state what initialization fact, if any, a later trusted adapter could report.
5. Trace n2/e success/error/exception/control-flow paths, W read ordering, possible repeat invocation/queued continuations, and any app-observable exact terminal/cancel-and-join contract. Separate one callback's last read from proof that no callback can run again.
6. Decide whether a supported terminal rule exists; otherwise assess the fully fenced never-retarget-W alternative against the complete known internal writer set. If proof still cannot be established, keep NEW blocked and report the exact missing SDK contract.
7. Do not implement C.enter/INIT/NEW, a receipt/core, writer rollout, test or Gradle changes; no CI or vendor execution. Do not initiate vendor contact or send messages without authorization.

This is narrower than the current app-custody design: it asks for the unresolved vendor facts needed to choose a truthful initialization/lifetime contract. A blocked download in D253 is disclosed, not converted into affirmative evidence. Current absence of an app receipt and legacy bypasses are established findings and need not be re-audited from scratch.

## 12. Product status, publication and one NEXT

D242/D245/D247/D250/D251 remain CLOSED bounded. R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded.
INIT remains READY bounded only as D252 design; NEW remains BLOCKED.
Dormant production C.enter0; INIT implementation0; NEW implementation0; FIRST changes0; C FREE/root settlement0.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged.
Product writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

D250's existing CI unit/compile/build PASS bounded, artifact-quota overall FAILURE remains inherited evidence only; no D253 run. No device/native execution evidence or clean baseline is added.

Only this D253 audit and minimum top prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md change. Historical content preserved, docs-only [skip ci]. Documentation SHA and remote-main verification are reported externally after publication.

Exactly one NEXT EXACT TASK:

**PINNED KNNAVIVIEW NEW / EXACT INITIALIZATION AND DEFERRED READ-SET / WRITER-CLOSURE AND TERMINAL-FENCE EVIDENCE AUDIT ONLY**

Selected, not started. STOP.
