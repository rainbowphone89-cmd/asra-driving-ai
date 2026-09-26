# D-182 — Process SDK-lineage init-site mediation placement / evidence audit

Date: 2026-09-26. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict, scope and provenance

**Verdict B. Concrete init-site composition prerequisite YES; new D180 holder defect NO.** Process ownership and future source placement can be fixed, but direct completion-to-holder wiring is not justified across the external invocation-return boundary. The available API result documentation does not establish that a synchronous completion makes a subsequent invocation throw impossible or harmless. D180 intentionally makes an accepted completion irreversible. Its caller must classify evidence before committing it; it cannot repair premature publication afterward with markUncertain on the closed token.

The earliest smaller prerequisite is an SDK/Android-free invocation-return/completion settlement design, ahead of product wiring. This is distinct from repeating holder-state or broad D166/D167 audits. Requirements and unsafe schedules are in §5; remaining selection/commit races and contradictory-late-event limits must be explicitly closed in that smaller design before implementation. Host/view/epoch integration remains a later product activation prerequisite, not an additional selected task.

First remote main was exactly `7fbc8987c83dfacd7cf48d6c35af7cf8765445f9`. Fresh commit and untruncated recursive-tree comparisons independently verify:

`96b12000f4c16fa0c3aed13ab97b2a1797eefbb5 → 2edfb2e10464d7c47aff025b0ddd290fd89c985e → 288d0b1e164ef1d9af41aef147db7713ad032c2b → 7fbc8987c83dfacd7cf48d6c35af7cf8765445f9`.

D180 implementation added exactly LegacySdkLineageHolder.kt and its test. D180 closeout changed exactly four docs. D181 changed exactly its audit plus ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT; all other blobs unchanged. No AGENTS.md in current tree. Mandatory documents/source were read in the specified order, then H/C/E/O/F and full main/test inventories were inspected read-only. No test, build, CI rerun or SDK/provider execution.

Anchors use M=MainActivity.kt; A=KNApplication.kt; S=action/LegacySdkLineageHolder.kt; H=action/LegacyHostGeneration.kt; C=action/LegacyGuidanceOwnership.kt; E=action/LegacyGuidanceDelegateEpoch.kt; O=action/ActiveGuidanceSnapshot.kt. All source anchors refer to the verified input main. Proposed API names below do not exist in product source.

## 2. Current source truth

| Surface | Verified current behavior |
|---|---|
| Application / manifest | Authored main manifest names .KNApplication and .MainActivity; no android:process attribute. A8–11 calls super.onCreate then KNSDK.install(this, filesDir path), then log. No holder. A14–16 calls SDK termination hook and super. This is not a merged-manifest or cross-process proof. |
| Activity ownership | M153 owns O, M157 owns sdkInitialized=false, M158 owns mutable naviView. No exact process request or initializing sentinel. |
| Init entry sites | onCreate M187–203 invokes init at199 after permission check; ensurePermissionAndLocate M1153–1177 can invoke at1156 while Boolean false; permission result M1183–1197 invokes at1192. |
| Init order | M1074 Boolean return;1076 permission check;1082–1086 local key check;1089–1090 UI;1092 external initialize;1098 completion;1099 runOnUiThread. Nonnull error writes log/UI/placeholder. Success M1112–1114 sets Boolean, mutates O, attaches view. |
| Lifecycle | onStart206/onResume220/onPause236/onStop252 bracket O discontinuity and SDK lifecycle calls controlled by Boolean at211/225/243/257; resume/pause also operate view. onDestroy267–282 clears presentation resources and calls super; no process request cancellation/finality evidence. |
| View | M1122 constructs KNNaviView,1125 publishes field,1126–1127 replaces children,1128 resumes map. Catch1132–1138 and placeholder1142–1150 may remove children while retaining naviView. Field identity alone is not attachment validity. |
| Future guidance seam | M3133 captures view;3135 gates Boolean/location/view;3153 begins scalar O launch;3171 factory;3192 pending-trip bind;3201 route main delivery;3202 scalar check;3217 guidance lookup;3227–3232 six Activity delegate setters;3255 NEW_DESTINATION;3261 INIT. No established L/V/H pairing here. |
| Holder | S42 admission clears current L and records exact pending R under private lock;54 success;64 confirmed failure;75 uncertain;85 current snapshot;87 exact current check;95 pending predicate. No production instance, current-request getter, reset, SDK call or host dependency. |

M's Boolean is also read for navigation readiness, search/start and lifecycle calls (including M437,658,1250,1746,2219,2505,2996,3135). Reinterpreting only its assignment changes these consumers; it is not a harmless rename.

## 3. Exactly one owner and access placement

| Candidate | Decision |
|---|---|
| A. KNApplication instance strong ownership | **SELECTED.** One fixed pure holder field in the framework-created Application for this app process, retained through Activity recreation. Matches current install owner and D166 process realm. |
| B. Companion/static holder | Reject unnecessary second lifetime/access surface; easy to expose global replacement/test reset. No advantage over existing Application owner. |
| C. Separate runtime owner under Application | Viable if later independently needed, but extra owner layer is not needed merely to hold this state. Do not add one now. |
| D. MainActivity field | Invalid as constructor/owner: recreation creates a second realm and permits overlap. A local reference to the exact Application-owned instance is valid, a new holder is not. |
| E. Root/service locator/SDK singleton lookup | Root-specific lifetime is wrong; mutable/latest lookup can substitute realm. Vendor state is not ASRA issuer identity. |

Future exact creation: a **private final instance field initialized during KNApplication construction, before onCreate/install**. Holder construction is pure and needs no Context or SDK. Access after ordinary Application startup does not make install success a lineage. No late lazy replacement, setter, reset, public factory or production test-clean path. Process death destroys the in-memory realm; no onTerminate reset. Tests may construct separate holders only in isolated fake realms.

Future narrow identity accessor: `internal val sdkLineageHolder: LegacySdkLineageHolder get() = fixedSdkLineageHolder`, with private final backing field. MainActivity obtains `(application as KNApplication).sdkLineageHolder` once and passes that exact issuer to the trusted mediator/attachment assembler. This exposes a fixed identity, not a guarantee that arbitrary same-module code cannot call holder methods. The production placement contract restricts mutations to the single reviewed init mediator; consumer call-site scans must enforce that. No Activity constructs/replaces a holder.

A separate dormant settlement wrapper may receive a holder in its constructor for testing. Event handlers must not accept replacement holders or find a latest holder. Future production wrapper uses this same fixed field; no second production realm inside wrapper. No holder stores Activity/O/root/view/error/closure.

KNSDK.install ≠ initializeWithAppKey ≠ accepted lineage success ≠ clean C issuance. Only accepted exact request success can publish L; no install return, enum, Boolean or Application existence mints it.

## 4. Admission, lane, fast path and reinit

Future entry is a fresh **main Looper identity** action using D179's selected predicate. Off-lane caller has no carried permission: refuse or enqueue only an untrusted request for complete main-lane reevaluation. H transitions, admission, authority retirement and external initialize expression share that lane; holder thread safety does not authorize off-lane product admissions.

Local checks and argument preparation occur before admission: fine permission, nonempty configured key, initialized Application placement, original eligible host, and all SDK argument values/closure allocation. Do not fetch secrets as audit evidence. Local denial performs zero admit and zero vendor call, and does not invalidate an otherwise healthy L. Permission loss can separately disable host/use rights; retaining historical process-init L is not permission to use SDK without current prerequisites. Explicit reinit refusal likewise must not pretend an init was attempted.

Ordinary ensure behavior:
1. Fresh host/lane/local checks.
2. Read current L. If nonnull, take ALREADY_CURRENT path; **no admit/no initialize**. Later attachment still requires fresh matchesCurrent(L).
3. If no L, admit exact R. Null means REQUEST_BLOCKED and vendor-call count zero, whether pending or UNCERTAIN. Never infer retry permission from sdkInitialized=false or diagnostic status.
4. Accepted R already makes old L unavailable. Complete required deterministic authority invalidation before crossing the vendor call expression.
5. Invoke once outside every holder/H/C/E/O/settlement lock, with precomputed arguments and exact R closure. Invocation result alone never means initialized.

Existing onCreate is before D166 H becomes active. Future onCreate may request setup, but cannot fabricate H CURRENT; eligible ensure must be reevaluated after matching onResume activation (or a later eligible user/permission event). No saved onCreate permission becomes a launch claim. This is a real integration behavior change and is not implemented here.

No current explicit trusted reinit trigger is present. Future ordinary entry supports **first init / confirmed-failure retry only**, and must use existing current L. No public forceReinit API. Genuine reinit with active attachments is disabled until an explicitly reviewed product condition and complete invalidation port exist.

For eventual authorized reinit: prepare all local data → fresh lane/host/action authority → admit R, old L atomically unavailable → C exact lineage loss/disarm; exact E loss/revoke; retire endpoint raw capsule and V authority → only then vendor expression. D179 retirement details remain authoritative: E refusal precedes any external delegate getter/setter; C PREPARED needs exact no-entry cleanup; CONSUMED never becomes FREE due to reinit; UNKNOWN_BASELINE stays unknown. No callback/log/post/yield/SDK cleanup between these local authority transitions. If required external cleanup is not established, refuse vendor entry; do not label a no-op hook sufficient.

Fast-path race: reading L is only a snapshot. If any authorized admission invalidates L before attachment, fresh matchesCurrent(L) rejects. Lane serialization and fresh checks immediately before each external assembly/effect prevent snapshot-based delayed permission; reentrant SDK/view calls require another check afterward before remaining effects.

## 5. Earliest blocker: invocation outcome versus completion

### Concrete unsafe schedules

| Schedule in naive wiring | Defect in composition |
|---|---|
| R admitted → synchronous success → completeSuccess(R) publishes L → initialize throws | markUncertain(R) returns false because R closed. L remains usable despite unresolved invocation outcome. No public evidence found proving this throw impossible or irrelevant. |
| R admitted → synchronous failure → completeFailure(R) releases request → nested/competing retry R2 → original initialize throws | R2 may enter while original invocation has not finished. Old markUncertain(R) cannot protect R2 or restore R1's pending state. |
| Completion arrives on worker before caller records return | Merely posting A delivery or using a thread-safe holder does not order process publication against the call's return/throw. |
| Callback writes UI inline, UI throws through vendor invocation | A broad catch can misclassify an app delivery failure as vendor failure, after already publishing process success. Separate process settlement from all UI/log/getter effects. |

These are permitted adversarial schedules in the absence of stronger evidence, not observed vendor incidents. **The holder correctly rejects late mutation of a completed token. Do not change S to destroy a published L or reopen a finished R.** Completion-first dominance would be acceptable only under an explicitly justified bounded finality contract; the retrieved documentation does not settle precedence against a subsequent synchronous throw. “Result after completion” supports API result classification, not that stronger theorem.

### Required smaller boundary, not yet an implementation contract

Select an SDK/Android-free per-invocation settlement boundary around the exact holder/R. Required properties:

- Callback before invocation settlement records a bounded result candidate; it does not close R, publish L, release retry, invoke UI, or run an arbitrary continuation.
- Normal return with no callback leaves R pending. Normal return plus an accepted completion can settle once. Callback after normal return must not be lost in a publication/removal gap.
- External throw while R remains unsettled must win conservatively as UNCERTAIN; any staged success/failure is not published. Subsequent exact callbacks cannot release uncertainty.
- Callback/return/throw classification and winner selection need an explicit linearization proof. Avoid a decision selected under one lock but committed later while another event can select a contradictory outcome.
- Reentrant callbacks, worker callbacks waiting for the lock, duplicate/contradictory callbacks before settlement, and return-first/callback-first schedules must be specified. No SDK, UI, user lambda, wait or post under a core lock.
- A terminal exact request event must never mutate a newer request. No registry/history, replacement holder, process-global queue or competing lineage ledger.
- Late contradictory completion **after** committed publication cannot be undone through S. The smaller audit must state a defensible accepted API-outcome bound versus detected violation handling; it must not silently claim exactly-once vendor behavior or use a new holder/reset to escape. Precommit ambiguity can become UNCERTAIN; postcommit ambiguity cannot truthfully be reported as a successful markUncertain on closed R.

This unresolved exact settlement/commit and late-violation contract is why D182 does not select wrapper implementation yet. Waiting for invocation return can conservatively resolve the demonstrated synchronous throw schedule without SDK execution, but stating that idea alone is not a complete concurrency design. No repeated broad placement audit is needed.

## 6. Desired mapping and wrapper responsibility

Preferred future shape is **B: dormant SDK-free settlement/mediation support with a later tiny Android/Kakao wiring seam**, not ad hoc MainActivity try/catch. Dependencies: fixed holder; exact admitted R per invocation; small copied outcome values; an explicit external invocation seam and separate result delivery outside locks. No Android Context/Activity, raw KNError, O, SDK object, “current Activity” supplier, replacement-holder callback or arbitrary mutation callback inside core state. A production adapter owns error conversion and lane checks; errors' code/msg/toString getters must not precede safety-critical classification. Arbitrary external/invalidation ports are not trusted merely because they are lambdas.

Small diagnostics may be ALREADY_CURRENT, REQUEST_ACCEPTED, REQUEST_BLOCKED, SUCCESS_PROCESS_LINEAGE, CONFIRMED_FAILURE, UNCERTAIN, STALE_EVENT, STALE_HOST_DELIVERY. They confer no authority. R/L remain exact opaque objects, and L always needs issuer.matchesCurrent.

| Event | Required future interpretation |
|---|---|
| Definitive local denial before admit | No request, no old-L change, vendor0. |
| Admitted, definitive local failure before entering any external expression | Exact completeFailure(R) is valid zero-vendor-call evidence; old L stays invalid. Must separately leave affected attachments fail-closed; do not restore old L/FREE. |
| Vendor expression entered and throws | Exact markUncertain(R) while unsettled unless pinned evidence proves definitively no escape. Conservative default includes completion-then-throw via staging. No automatic completeFailure. |
| Null completion + normal invocation return, no unresolved conflict | Candidate API success; accepted exact completeSuccess(R) returns L, then separately attempt host delivery. |
| Nonnull completion + normal invocation return, no unresolved conflict | Candidate definitively completed API failure; completeFailure(R) can permit retry. This is API-finality evidence only, never physical drain/release/idle or C FREE. |
| Normal return without callback | Pending, not success/failure. |
| Timeout/no callback, cancel label | Not definite failure. Retain pending; if a future trusted policy declares knowledge irretrievably lost, only conservative uncertainty, never retry/reset. No timeout policy implemented/selected. |
| Exact completion knowledge lost or precommit contradictory/ambiguous result | UNCERTAIN; absorbing holder behavior. Cannot manufacture a replacement R. |
| A stale/dead, view lost | Host delivery refusal only; do not discard exact process completion or infer SDK cancellation/uncertainty from host loss. |
| Stale/foreign/duplicate settled R | Holder refuses mutation. No latest-request lookup or retarget. Postcommit contradiction limitations remain explicit (§5). |

The precise conservative external boundary is **before invoking the external seam**, after precomputed arguments. Once control may enter vendor/wrapper-supplied external code, do not claim zero side effects merely because no return occurred. Local code provably preceding that boundary can be definite no-call failure. An exception in invalidation must be separated from vendor throw; any ambiguous external escape is uncertainty. No catch spans later UI delivery and relabels its exception as a new SDK outcome.

Synchronized local holder publication can safely execute on callback thread, **after the settlement boundary authorizes it**, without Android/H/O calls. If callback was staged, the normal-return thread may publish instead. D179 product admission/invalidation remains main-lane; exact asynchronous publication is the narrow process-state exception and never authorizes an off-main effect. It must not be nested inside a host-freshness closure that may skip it.

## 7. Process result versus original-host delivery

Exact SDK completion captures only the fixed issuer and its exact admitted R in the process path; never scalar ID or “current outstanding” lookup. The process path survives A death. A separate delivery handle may weakly reference original A with exact original H/O identity; no strong Activity-bound closure retained as process authority and no currentActivity/B fallback. A-local delivery eligibility also belongs to the captured init/presentation interval: retire it on host loss, newer attempt or attachment supersession. The same H becoming active again does not revive an old delivery; a resumed A may instead perform a fresh current-L ensure. This local interval supplements host-only H checking without becoming process authority.

Success order after §5 settlement: accepted completeSuccess(R) → exact L returned → enqueue/execute untrusted original-A delivery on main → fresh H/current lifecycle and matchesCurrent(L) → deterministic original O mutation → fresh checks before each view/UI effect. If no L accepted, no success delivery. If A is dead/stale, process L survives but A/O/view effects=0.

Failure order: accepted completeFailure(R) → request closed/current L absent → separately gated original-A failure presentation. A newer init may start before delayed failure UI; host-current alone is insufficient to prevent stale error UI on the same surviving A. Future A-local exact attempt/presentation identity must still match the captured R and be retired by newer ensure/success/attachment; it is local UI freshness, not a process request registry or lineage authority. Old failure cannot overwrite newer A/B UI.

H source permits host-only `effectAtDelivery(generation, null, null, originalA, originalO)` and requires ATTACHED_ACTIVE/exact weak identities. H.bind/fail require a launch claim/root and must not be abused by fabricating an init launch. Selected pre-launch O gate is a freshly checked host-only H result **on the shared main lane**, immediately followed by deterministic O.onSdkReinitialized with no external seam; H transitions must be confined to that same lane. O1840–1848 is synchronized local invalidation. This does not claim H has a new arbitrary host-mutation API. If off-lane H writers remain, the snapshot is insufficient and product wiring must refuse until that confinement is established. No H/O monitor surrounds SDK/view/UI calls. Gate failure or O mutation failure denies remaining effects without retracting L.

Future view assembly pairs established exact L/issuer, original A/H and exact newly installed view with D179's new V token **only after successful actual installation and final freshness check**. Retire old V/endpoint before field replacement, removal, placeholder, partial-failure cleanup or lineage loss. No V for failed attach; naviView equality alone is insufficient. External constructor/add/remove/resume steps can reenter; recheck H/L before the next effect and before publishing attachment authority. Missing V support does not block a pure dormant settlement core; it blocks claiming safe product attachment today.

sdkInitialized must cease to decide process init. Future replacement is an exact local attachment record (H/V/L/view), with a Boolean if retained only as derived presentation diagnostic. Current lifecycle SDK forwarding also needs process L plus appropriate active/losing exact-host lane placement, not that Boolean. Blanket active-H checks must not suppress authorized pause/stop cleanup, nor may old A background the newer B. This remains part of eventual lifecycle integration; D182 adds no lifecycle arbiter.

A→B schedule:
- A pending, A destroyed, B created: same holder remains pending; B initialize count0.
- A exact success after destruction: process L can publish; A effects0.
- B's next fresh eligible resume/ensure reads L and attempts its own attachment without initialize. No callback registry, automatic A→B retarget, or queued permission; B need not be notified by A's completion to be safe.
- Public tutorial supports init in one Activity and use in another. It does not establish arbitrary recreation after consumed guidance as a clean/reusable navigation interval. B attach/start remains gated by H/V/C/E conditions; no new init just to overcome an uncertain reuse state.

## 8. Partial wiring and atomic enablement

**Reject option A (wire live init now with no-op invalidation) as a safe dormant-support slice.** It changes observable behavior: pending overlap now refuses, UNCERTAIN permanently prevents retry, and recreated B's false Boolean no longer corresponds to process availability. Leaving raw callbacks and lifecycle paths unchanged can either strand B or let stale A mutate presentation. Merely naming the new state “tracking” does not remove those effects.

Choose **B for production activation**: genuine invalidation/currentness hooks and complete relevant lifecycle/view/start/delegate mediation must precede authoritative use. Absent mediated endpoints does not mean absent raw effects; the 17 raw callbacks and six setters still act independently of L. Clean ownership and full start/delegate enablement remain atomic under D166/D167. Holder success never promotes UNKNOWN_BASELINE to FREE.

A pure unused wrapper or unused fixed-owner support can exist earlier without changing product behavior, but does not close the earliest §5 outcome-mapping prerequisite and is not the selected successor. Future bounded wrapper may support first-init/retry with fake no-attachment invariants; production first-init wiring is still not approved. True reinit with active attachments stays unavailable until exact retirement support, not an arbitrary injected no-op callback.

## 9. Official evidence, limitations and interpretation

Read-only public documentation checked 2026-09-26. No SDK binary execution, app/device experiment, secret access or vendor contact. Facts below are narrower than a runtime guarantee.

| Primary source | Documented fact / evidence limit |
|---|---|
| [KNSDK Kotlin reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html), install and initialize sections | Install registers Application; initialize is required before SDK use; completion reports initialization result; examples distinguish null success/non-null failure. It does not specify thread, exactly-once, overlap, throw precedence or physical drain. Reference signature/example presentation is older/inconsistent with current source arguments; not a pinned binary contract. |
| [Android UI start guide](https://developers.kakaomobility.com/guide/android-ui/start) | Null/non-null result example corroborates API result classification. Guide dependency example1.12.7 differs from repository1.12.8-hotfix02. No source change justified by example version. |
| [Official Android tutorial](https://developers.kakaomobility.com/tutorials/and_01), authentication then NaviActivity | MainActivity initialization success opens NaviActivity which creates/uses navigation view. Supports cross-Activity process design; does not prove arbitrary destroyed-Activity recovery, clean guidance reuse or physical SDK quiescence. UI is marshaled separately in example; actual completion thread remains unspecified. |
| [KNSDKInitState reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/enumerate-KNSDKInitState.html) | Enum is listed, but retrieved page has no member semantics. Historical official staff [Jan2024 response](https://devtalk.kakao.com/t/ui-sdk-c103/134437) discusses initializing/repeated-call behavior for an older reported SDK. Not a pinned1.12.8 guarantee. No runtime query performed. Enum could be diagnostic only, never exact ASRA R/L evidence. |
| [Android Application API](https://developer.android.com/reference/android/app/Application), onCreate/onTerminate | Application startup precedes Activities (content-provider exception); onTerminate is not a production device shutdown callback. Supports fixed process ownership and no reset hook; no cross-process shared-holder claim. |

UNKNOWN: exactly-once completion, callback thread, synchronous callback presence/absence, current pinned overlapping-call serialization/refusal, no-throw guarantee, postcallback throw impossibility, thrown-call zero side effects, failure physical drain, host-destruction cancellation, timeout finality, and blanket recreation/reuse safety. Neither enum nor sample code fills these gaps.

Audit inference: documented completed API error supports a bounded confirmed-failure candidate after normal invocation settlement, without any idle/cleanup conclusion. Stronger completion-over-throw dominance is not established; §5 conservatively delays commitment. All proposed placement rules are ASRA design requirements, not attributed vendor guarantees.

## 10. Future deterministic evidence matrix

**Thirty case groups, not a predicted @Test count and not evidence executed here.** Group5/21/25/30 are later full integration contracts where indicated; smaller settlement tests may model them with isolated tokens without enabling product reinit/attachments.

| # | Required stimulus and observable bound |
|---|---|
|1|Same Application owner yields exact same holder; no replace/set/reset surface.|
|2|No L: exact admit occurs before fake vendor entry; callback receives matching closure.|
|3|Second Activity overlaps pending request: second vendor count0; first R preserved.|
|4|Current-L ensure fast path: vendor init0, no new R/invalidation.|
|5|Eventual authorized reinit: fake vendor observes old L already invalid and all old effect gates retired.|
|6|Completion captures issuer/R by identity; no current-request lookup.|
|7|Old completion during newer R cannot alter new pending state.|
|8|A death does not prevent exact process success.|
|9|Stale A success: process L yes; A/O/view counters0.|
|10|Stale A failure: request closes; UI0.|
|11|B during A pending: B vendor0 despite its local Boolean false.|
|12|B after A success reads same L, eligible fresh attachment, no initialize.|
|13|Synchronous success staged until normal invocation return; no early L/effects.|
|14|Synchronous failure staged; no retry admission before return.|
|15|External throw before callback: uncertainty, no L, retries blocked.|
|16|Success-then-throw and failure-then-throw: no completion commitment; uncertainty.|
|17|Nonnull completed API error + normal return: one failure settlement, retry eligible, no idle claim.|
|18|Ambiguous external throw cannot use completeFailure or reset.|
|19|Admitted definitive pre-call local failure: vendor0, failure accepted, old L not restored.|
|20|Success published then A loses eligibility before queued delivery: UI/O/view0.|
|21|L snapshot then authorized reinit: attachment recheck refuses old L.|
|22|Real worker callback and separately drained main delivery; process and host results independent.|
|23|Recreation creates no second production holder; old request remains blocking.|
|24|Ordinary healthy-L setup never calls admit, even on new Activity.|
|25|No public force reinit; only reviewed explicit path could admit it after retirement prerequisites.|
|26|Vendor seam probes absence of holder/settlement/H/C/E/O locks; reentrant callback does not deadlock.|
|27|Structural state bounded; no request history, callback registry, currentActivity lookup or raw A retention.|
|28|Host refusal cannot suppress process settlement or allow overlapping retry.|
|29|Stale error delivery on B or same A after newer attempt rejected; error getters/UI outside core.|
|30|Exact issuer.matchesCurrent(L), original H and live V checked at actual attachment assembly/effects.|

Additional §5 schedules within these groups: return-first, callback-first, lock-waiting callback, duplicate and contradictory candidate, selected-before-commit race, late settled-event refusal, and callback-thread/app exception separation. No assumed sleeps or GC timing; future concurrent harness must account for each attempted worker and propagate worker failures (D181 T16 caveat retained).

## 11. Fresh structural status and inherited test evidence

Fresh inventory:36 main Kotlin files,29 test-source files; Android @Test630; relevant585; unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36). Holder16/helper18/O24/H42/C46/E36; C/E82. FuelStationEvidenceAdmission24 remains relevant. No D182 tests added/executed.

| Product surface | Current state |
|---|---|
| Holder type / product callers / production instance | Exists /0 /0 |
| MainActivity / KNApplication holder refs |0 /0 |
| C/E/F product callers |0 /0 /0; references inside dormant cores are not product callers |
| HostIngress / proxy |0 /0 |
| Raw callbacks / Activity delegate setters |17 /6 |
| INIT / NEW_DESTINATION / direct SDK starts |1 /1 /0+0 |
| Factory expressions |MainActivity3 (725/761/3171) + dormant B1 (121) =4 |
| Ownership / no-reuse |UNKNOWN_BASELINE / NOT ENFORCED |
| App-wide once / SDK idle |OPEN / NOT ENFORCED; NOT PROVEN |
| Real-call authorization |NO |
| G6-ACTIVE / G6-EXEC |OPEN / OPEN |
| planning_dispatch / Fuel / version |false / OFF /0.5.21 code50 |

D180 inherited exact implementation `2edfb2e10464d7c47aff025b0ddd290fd89c985e`: [run36239031049](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36239031049), job108395976438, model479/479 PASS0FAIL; Android full unit PASS; debug build PASS; artifact storage-quota FAIL; workflow FAILURE. D181 independently verified those logs. D182 relies on that recorded evidence, does not claim new CI verification or a separate focused run.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

## 12. Exactly one successor and STOP

**NEXT EXACT TASK: GPT-6 Astra / Medium — DORMANT SDK INIT INVOCATION-RETURN / COMPLETION SETTLEMENT DESIGN / EVIDENCE AUDIT ONLY.**

Close §5's exact candidate/return/throw linearization, one-shot holder commit, duplicate/contradiction bounds and future fake matrix with the D180 API unchanged. No MainActivity/KNApplication/SDK wiring, singleton creation, H/C/E/O/F change, HostIngress/proxy/view token, clean issuer/FREE, SDK/provider/device, test/build/CI rerun, B/readiness/permit, Fuel/planning/AWS/secrets or runtime activation. This successor is selected, not started.

D182 changes only this audit and authoritative prefixes of ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT. D179–D181, MASTER, PHASE PLAN, ASRA_DECISIONS and all source/tests stay unchanged. Placement refines accepted D166/D179 process ownership; no new independently enabled architecture. Documentation commit and reverified remote main are reported at closeout. STOP.
