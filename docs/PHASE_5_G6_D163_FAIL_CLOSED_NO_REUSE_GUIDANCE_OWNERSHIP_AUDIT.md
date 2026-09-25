# D-163 — Fail-closed no-reuse guidance ownership design/evidence audit

Date: 2026-09-26 Asia/Seoul. Requested model: GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## 1. Verdict and scope

**A — FAIL-CLOSED NO-REUSE OWNERSHIP CONTRACT SUFFICIENTLY DEFINED for a dormant SDK-free core.** This is an evidence/development gate, **not acceptable final V1 navigation policy and not current product enforcement**. Concrete design blocker for that narrow core: **NO**. Production reuse/drain/reattachment blocker: **YES, unchanged**. [D/E]

Select the conservative accounting option: after ambiguous vendor entry, the exact ORDINARY_GUIDANCE_EFFECT remains live/uncertain, including after exact START_OBSERVED. Add a separate conceptual process guidance admission barrier because a live root alone does not prevent another ordinary guidance start. No root obligation transfer, adapter/coordinator modification or proxy implementation is selected. [A/D]

**At most one independently admitted potentially escaped guidance-start attempt per OS process.** INIT and NEW_DESTINATION share that single slot. Proven pre-entry local failures do not consume it. SDK-internal retry/start descendants remain within the original interval; this does not assert that the SDK calls startWithTrip only once. No same-process event currently restores consumed ownership to FREE. [D, based on D162 B/E]

First remote-main read before any file write matched `c292374003bac0ba96362c37748483ff6c9b9bd4`. This is the source baseline. MASTER → PHASE → CURRENT_HANDOFF → D162 → D161 → D160 → D156 → D155 → D154 → host → adapter → coordinator → ordinary MainActivity → observation were read in that order. D145/D152 accounting sections were then checked for the root-settlement decision. D162 queue/bytecode work was not repeated. No new SDK artifact inspection, external contract search or runtime evidence is claimed.

Labels: **A** current repository source; **B** exact pinned static evidence inherited from D162; **C** official contracts already bounded by D162; **D** selected conceptual ASRA contract/inference; **E** unproved/unknown. D163 adds D policy, not a C vendor guarantee. No tests/build/CI, source/test edits, production wiring, SDK/provider/device/APK execution, readiness/permit, B/S/Fuel/AWS/secrets/quota or version/runtime-model change occurred.

## 2. Source evidence and fresh start inventory

All **32 main Kotlin source files** in the untruncated guarded repository tree were fetched/scanned; no additional main Java source or AGENTS.md was found. Count invocation expressions, not log strings or method declarations. [A]

| Entry | Exact product expression | Count |
|---|---|---:|
| NEW_DESTINATION | `MainActivity.kt:3255`, `view.guideNewDestinations(...)` | 1 |
| INIT | `MainActivity.kt:3261`, `view.initWithGuidance(...)` | 1 |
| Direct startWithTrip | No product source invocation | 0 |
| Direct startWithoutTrip | No product source invocation | 0 |
| Factory, legacy | MainActivity:725,761,3171 | 3 |
| Factory, dormant B | BOnlyRealFactoryBridge:121 | 1 |

Both guidance expressions are branches of `startGuidanceWithGoalPoi`. All future wrapper paths, including any newly added direct SDK start, must enter the same process boundary. SDK-internal n2.e/retry calls are inherited descendants, not additional app admission sites. The inventory does not prove the current raw app has a clean ownership baseline. [A/B/D]

Key current anchors:

- `AppWideFactoryAdmission.beginLegacyRoot` permits new roots whenever LEGACY_ALLOWED; it does not require zero existing roots. `finishRoot` refuses while the root still has steps/calls. `tryReserve` requires CLOSING, zero roots/steps/calls and no uncertainEver. It knows no guidance ownership interval. [A]
- `LegacyTerminalSettlementAdapter.Operation` requires accepted response, normal submission return, handler completion and actual queued execution/return before finishing a step. ORDINARY_GUIDANCE_EFFECT has no successor stage. TerminalTail is published only after successful coordinator settlement and never calls finishRoot itself. Staged null/false remain non-authoritative. [A]
- `LegacyHostGeneration` guards exact process/root/launch/host/owner and retires claims on lifecycle clear. Pause/resume does not revive an old launch claim; D159's failed-clear fact is absorbing. It is not an SDK work cancellation boundary. [A]
- MainActivity:3150–3162 changes destination/observation/UI before factory work; `beginLaunch` at3153 invalidates the old bound guidance observation. ActiveGuidanceSnapshot:1677–1706 confirms that mutation. A guidance rejection only at3255/3261 would be too late to protect the old observation. [A]
- MainActivity:3227–3232 installs raw Activity delegates. Its current started bridge forwards at ActiveGuidanceSnapshot:2479 even if association failed. D163 does not repair these known placement blockers. [A]

D162 supplies the exact escape and residual facts: INIT reaches startWithTrip's actor submit; NEW_DESTINATION reaches routeWithPriority's pool submit; old n2.e can start after stop, and dismiss can precede retry. No available all-descendant drain or immutable vendor attempt id is established. These are authoritative inputs here. [B/E]

## 3. Meaning of FREE, preparation and the irreversible seam

### Clean baseline and FREE

FREE means, **for this guidance ownership model only**: a process-rooted canonical realm has a proved clean installation baseline, no live preparation lease and no consumed entry. It does not mean SDK idle, zero factory work, B readiness or permission to call the SDK. An independent AppWideFactoryAdmission exclusion may still prohibit admission. [D]

A truthful baseline requires all of: actual fresh OS-process ownership domain; one canonical realm shared across Activities; exact SDK initialization lineage identity; no earlier unmediated pending/active guidance start or delegate owner; all product start/admission/delegate-installation seams mediated from before the first such operation; and callback provenance checks before forwarding. An app attaching this core midway through existing raw navigation must **not** claim FREE. Unknown/contaminated baseline is fail-closed POISONED_NO_REUSE with no invented exact owner. [D/E]

Constructing another object in the **same** process is not a reset. A future dormant production accessor must return one canonical process instance; isolated test realms simulate distinct processes only and are forbidden as product substitutes. No Activity-created realm, SDK-reinit-created realm, persisted token, currentActivity registry, reset(), setFree(), clearPoison(), admin reset or force-unpoison API. [D]

For the selected dormant slice, the unused canonical production instance starts **UNKNOWN_BASELINE / no acquisition**, because this build still contains raw starts. Clean-realm construction is available only as an explicitly isolated fake-process fixture; it is not a product clean-baseline issuer. No API promotes the unknown production instance to clean or replaces it at runtime. A future reviewed fresh-process bootstrap may establish a clean production realm before any raw entry, but that is outside D164 wiring scope. This distinguishes a fresh simulated realm's FREE state from an unjustified lazy initialization in a running app. [D]

### Preparation before observable launch mutation

The future ordinary launch path must reserve a reversible preparation lease **after existing root/initial-step admission and before beginLaunch, delegate replacement, destination flags or other live-owner mutation**. A denied preparation leaves the existing observation/owner untouched and must not begin factory work for that denied launch. Exact root/registered-step cleanup still follows the existing adapter/host protocol. [A/D]

Preparation is a lease, not a vendor entry capability. Root, process, SDK lineage, host-generation and attachment marker are fixed first. Because launch claim, KNTrip and shared guidance are obtained later, their opaque exact identities are bound once to this same preparation before ENTERING. Mode INIT/NEW_DESTINATION is fixed before entry; no retarget of a sealed attempt. Failed/partial preparation is disarmed, exact cleanup completed, then retired; a later try gets a fresh token. No earlier asynchronous producer may enter through a retired token. [D]

PREPARED can be returned to FREE only if entry never committed, all delayed app entry paths are revoked by the exact token, and required tracked local cleanup completed. A missing/throwing cleanup leaves a disarmed preparation blocking; it does not establish SDK escape or set reuseConsumed. Earlier factory/route obligations stay owned by their root even if this guidance lease is eventually retired. Free guidance capacity is not root completion. [D]

### Consume boundary

Define a single linearized **enter** transition, after final exact host/claim/lineage/view/guidance/trip checks and argument preparation, directly before the lexical vendor expression. Under the core's short lock: validate exact current sealed preparation, mark `entryCommitted=true` and `reuseConsumed=true`, publish ENTERING, and return a one-shot entry decision. No vendor/host/user closure runs under the core lock. A duplicate/reentrant/racing enter must not grant a second invocation. [D]

In real future placement, entry and the immediately following SDK call are main-confined with no queue, arbitrary hook, recheck capable of silently reusing the token, or permission cached across turns between them. INIT commits before calling `view.initWithGuidance` (which can submit startWithTrip); NEW_DESTINATION commits before calling `view.guideNewDestinations` (which can submit routeWithPriority). Direct startWithTrip, if ever added, has the same rule. Waiting until method return is too late. INIT restore/display branches are not a proved reusable bypass; the reviewed start path is guarded conservatively at entry. [B/D]

Once the ambiguous entry seam is committed, the fact is absorbing even if the SDK call later throws, no callback arrives, or execution is interrupted before a normal return. `reuseConsumed` means **may have escaped**, not a claim that escape occurred. A source-proved local argument/preflight failure or rejected main submission **before this seam** remains PREPARED and may retire after cleanup. For current view APIs no inspected public throw is an exact no-submission receipt; a caught vendor exception cannot be used to undo ENTERING. Future proof of a special synchronous no-submission API branch would need a separate review; no rollback/reset is specified here. [D/E]

This early conservative marker can consume a slot without actual submission if interrupted at the seam. That is explicit liveness loss, not a false clean assertion. The selected wrapper must finish all rejectable local preparation before committing so ordinary proven pre-entry failures are never unnecessarily poisoned. [D]

## 4. Minimal conceptual state/fact model

Use orthogonal facts rather than eight independent mutable lifecycle enums. Required control phases: FREE, PREPARED and CONSUMED; ENTERING is the initial consumed submission phase. Distinct facts are `entryCommitted/reuseConsumed`, normal-return/ambiguous-entry observation, `startObserved`, host/attachment loss, lineage invalidation and baseline contamination. Inspect output is diagnostic, never permission. [D]

| Required state name | Precise interpretation | Distinct state needed? |
|---|---|---|
| FREE | Clean baseline, no preparation, reuseConsumed=false | Yes, admission phase |
| PREPARED | One exact reversible lease; may be bound or disarmed-cleanup-pending; not entered | Yes, blocks concurrent admission without consuming |
| ENTERING | Entry committed; vendor return unknown; reuseConsumed=true | Submission fact on consumed phase |
| ESCAPED_UNRESOLVED | May-escape interval, no exact start observation; descendants unclosed | Diagnostic projection of consumed facts |
| START_OBSERVED_UNDRAINED | Exact interval's start seen; consumed remains true | Monotonic startObserved fact |
| ACTIVE_OWNED_UNDRAINED | Same start-observed interval and current valid original attachment permits bounded ongoing delivery | Delivery classification, not drain or a new owner |
| HOST_LOST_UNRESOLVED | Consumed interval lost/retired its original host attachment | Absorbing loss fact for that attachment; no B rebind |
| POISONED_NO_REUSE | Ambiguous entry, incompatible lineage or contaminated baseline; reuse forbidden | Reason/diagnostic facts; not a second release protocol |
| PROCESS_DEAD | Domain no longer executes; no in-process transition callback required | External lifetime boundary, not a core reset method |

`startObserved` can coexist with host loss/poison; a late exact observation may record history without permitting UI, success settlement or reattachment. ACTIVE must not override host loss, lineage mismatch or uncertain provenance. No start/ended event clears a fact. A disarmed PREPARED lease with missing cleanup is not relabeled as known SDK escape. [D]

### Exact token identities, SDK-free retention

| Identity | Role |
|---|---|
| Process realm + realm-minted preparation/attempt reference | Required: reject foreign/replayed tokens and enforce one consumed interval |
| SDK initialization lineage | Required: reject cross-initialization object use; never resets process consumption |
| Shared guidance identity + exact KNTrip identity | Required for sealed entry tuple and conditional event attribution; not transId/value equality |
| Exact root + exact launch claim | Required to bind ownership/accounting to the original obligation; launch scalar alone is diagnostic |
| Host-generation + view attachment identity | Required to reject B takeover and stale forwarding; not permission by themselves |
| INIT / NEW_DESTINATION mode | Required fixed admission classification; both consume same slot |
| Delegate ownership epoch | Realm-minted once for the exact attempt; derived from that owner, never independently reissued to B |
| Names, coordinates, timestamps, counters, reason text | Optional bounded diagnostics; no authority |

The future core stores only opaque app-owned identity markers without getters, lambdas, SDK/Android imports or paths back to Activity/view/SDK graphs. It must **not** store raw KNTrip/KNGuidance/KNNaviView merely under type Any. Integration is responsible for exact referential mapping and freshness; fake markers cannot prove real SDK provenance. Process ledger retains a constant-size owner record/tombstone, not a root-context/Activity graph or growing callback registry. D155 payload retention remains root-local and same-lineage where actually needed. Root identity markers do not grant root release authority. [D]

Preparation fields have bind-once semantics; a wrong/rebound tuple is refused and never changes the owner. Exact-current token membership is necessary even if all supplied identity values happen to match a retired attempt. Cleared/rejected preparations cannot later enter, observe a start, or alter a newer owner. Concurrent prepare/enter/cancel-cleanup outcomes are linearized under one core lock; no external call is made there. [D]

## 5. Event transition table

Every row is selected design [D], with drain insufficiency inherited [B/E]. Wrong/foreign/retired tokens are refused without changing a legitimate owner. “Same” preserves consumed facts and original ownership.

| Event | Transition / fact change | Accounting and forwarding consequence |
|---|---|---|
| prepare | FREE → PREPARED, one lease; otherwise refuse | Before beginLaunch/live-owner mutation; existing root still tracked |
| guard reject | PREPARED → disarmed; after exact no-entry cleanup → FREE | Local supported error/stale accounting only; no SDK entry |
| proved pre-escape local failure | Same disarm/cleanup retirement | No reuse consumption; failure/cleanup throw is not completion |
| vendor entry begins | Sealed eligible PREPARED → ENTERING; consumed=true atomically | Exactly one enter decision; root effect live |
| normal vendor return | ENTERING → ESCAPED_UNRESOLVED, preserving earlier start fact | No drain/settlement; synchronous start-before-return cannot free |
| ambiguous throw | ENTERING/consumed → POISONED_NO_REUSE; ambiguity sticky | Exact effect uncertain/live; no ERROR_ONLY invention |
| route success | Same; does not itself set startObserved | No release; n2.e/inner start may remain |
| route error | Same | Dialog/retry descendants remain old interval; no terminal failure |
| empty/null | Same | Missing terminal evidence; no fabricated EMPTY settlement |
| START_OBSERVED | Valid sealed owner + clean exclusive provenance → startObserved=true | Diagnostic success only; live effect remains; raw callback insufficient |
| routes callback | Same | Exact eligible original-owner delivery only; not startup fence |
| host pause | Suspend forwarding; D156 launch retirement cannot be reversed by resume | PREPARED can disarm/clean up; consumed remains. Old launch cannot restart on resume |
| host destroy | PREPARED: disarm/cleanup if no entry; consumed: hostLost=true | No host B substitution. Pre-entry cleanup may allow later first real attempt |
| guidance ended | Same; may record ended observation | May stop current UI presentation; no release or start restart |
| stop return | Same | End-control return is not drain; no root success/failure receipt |
| cancel return | Same | Includes guideCancel; late old start can still follow |
| SDK reinit | Invalidate old lineage/forwarding; consumed stays process-wide | No new realm. PREPARED with proved no entry may retire after cleanup; no automatic FREE |
| KNSDKRelease return | Same consumed fact; old lineage invalid for use | Global clearing is not join; no reinit/reuse permission |
| missing callback | Same indefinitely | Outstanding; no timeout closure |
| process death | Old domain ceases; no terminal outcome synthesized | New actual process may construct a clean realm; no old-token restoration |

Pause is not a transfer to B and does not stop SDK work. D163 grants no new same-host resume/launch resurrection beyond D156: after lifecycle discontinuity retires the original claim, original app effects require independently supported active-owner eligibility, which this slice does not establish. Retaining interval identity is not permission to restore observation. [A/D/E]

## 6. Admission table

“First” means one exact clean, sealed, guarded entry; “eligible” always also requires existing coordinator, host, lineage and main-placement checks. “B host” means Activity B; “B reservation” means the experiment. In-process core eligibility is not an actual reservation/permit. Process restart is an external lifetime fact, **not a selected UX action**. [D]

| State | New guidance start? | Same-owner active callbacks? | NEW_DESTINATION? | B host takeover? | Delegate owner change? | Root may settle? | B reservation? | Process restart? | Evidence |
|---|---|---|---|---|---|---|---|---|---|
| FREE | First preparation eligible | No owned active interval | Only as first clean attempt, prerequisites proved | First acquisition possible, not old-owner takeover | First installation only after reservation/checks | Local roots by existing rules | Only eligibility; full exclusion still required | Not needed for clean first attempt | A/D |
| PREPARED | Only exact lease may enter once | No active start yet | Only if lease mode is NEW | No | Only exact first installation; rollback tracked | Local no-entry cleanup only | No | Not required if cleanup succeeds | D |
| ENTERING | No further entry | Reentrant exact event validation only | No second attempt | No | No handover | No | No | Actual new process needed for fresh capacity | B/D |
| ESCAPED_UNRESOLVED | No | No active success assumed; exact diagnostic/error handling only | No | No | No handover | No | No | Same | B/D |
| START_OBSERVED_UNDRAINED | No | Yes, conditional on original eligible host/epoch | No | No | No handover | No | No | Same | B/D |
| ACTIVE_OWNED_UNDRAINED | No | Yes, conditional | No | No | No handover | No | No | Same | D |
| HOST_LOST_UNRESOLVED | No | No app forwarding to lost/B attachment | No | No | No handover; guarded detach is not release | No for escaped effect | No | Same | A/B/D |
| POISONED_NO_REUSE | No | Only if original exact started owner still independently eligible; otherwise no | No | No | No handover | No for consumed obligation | No | Same | D/E |
| PROCESS_DEAD | No execution | No execution | No execution | No execution | No execution | No artificial finalization | No execution | New process starts a distinct realm | D |

FREE is unavailable when an active safety/drive owner predates the mechanism. NEW_DESTINATION appearing as a possible first mode is a core modeling allowance, not proof that current product safety-mode setup meets clean-baseline requirements. A real first NEW_DESTINATION path must separately prove its preexisting guidance state has no incompatible prior interval; otherwise deny. No hidden startWithoutTrip or implicit init can be used to evade the one-slot rule. [D/E]

### Narrow operation admission: do not block unrelated work by name

| Operation | FREE/PREPARED | Consumed/unresolved interval | Boundary |
|---|---|---|---|
| G4 diagnostic factories/routes | Existing app-wide/root rules | Not blocked solely by guidance barrier | Must remain G4: no shared guidance start/owner/delegate mutation; no new runtime authorization |
| Pure ordinary route planning | Independent planning may remain possible | Only on separately owned payload with no active observation supersession or guidance action | Current startGuidanceWithGoalPoi is not such a detached planner |
| Current ordinary launch flow | Reserve before beginLaunch, not just at last SDK call | Refuse before beginLaunch and destination/owner changes | Prevents old observation being invalidated by a launch that cannot start |
| INIT/NEW_DESTINATION | Exact sealed first lease only | Block independent new request, including same Activity | Both share one consumed interval |
| Activity B delegate acquisition | No takeover of PREPARED owner | Block, even if same guidance/trip is visible | Looking like A's objects does not prove safe reattachment |
| Active callbacks/UI/audio | No active success assumed before start | Exact original eligible owner may continue | Validation before observation/view/audio; no stale voice authority |
| Existing interval end control | Subject to existing reviewed owner checks | May request end/cancel; no reset/clean receipt | Not permission for new start; cannot promise pending SDK work stopped |
| New app-requested reroute/restart | Requires separate operation contract | No new restart/start capability granted | Existing SDK-owned reroute descendants remain original interval; do not generalize this audit into action authorization |
| B experiment reservation | Full coordinator exclusion + guidance FREE | Block | B factory-only behavior does not waive guidance quiescence |
| SDK reinit/release | Separate lifecycle action, not granted by this core | Does not clear consumed; invalidate old lineage eligibility | May make ongoing work fail; no fresh ownership domain proved |
| Process teardown | Allowed lifecycle fact | Allowed lifecycle fact | Not a product recovery workflow selected here |

## 7. Root versus process ownership; selected settlement policy

Root accounting tracks exact submitted app obligations, cleanup and queued handler completion. Process guidance ownership records the permanent non-reuse interval and continuing active-owner epoch. They overlap: the root still owns unclosed startup work, while the process record prevents any other start/experiment from assuming that work cannot act. A barrier does not cancel, enumerate or take physical control of vendor descendants. [A/D]

| Option | Benefit | Limitation / decision |
|---|---|---|
| Keep escaped effect/root live only | Existing coordinator denies B reservation while root/step remain | **Insufficient alone**: LEGACY_ALLOWED admits another ordinary root. Requires separate guidance barrier [A/D] |
| Separate process barrier + keep escaped effect live | Blocks later ordinary guidance as well as B without redefining settlement | **SELECTED**, smallest compatible dormant design [D] |
| Transfer residual uncertainty to a process sink on exact START_OBSERVED, then SUCCESS | In principle, a permanently denying sink can account for an unknown set of descendants without enumerating each | Not selected: changes root responsibility and needs explicit transfer receipt/ordering, post-transfer callback containment, composite B exclusion and proof of no unowned gap. Current AsyncStep graph has no such transfer [A/D/E] |

D145 permits bounded app-authoritative settlement where one-shot ingress makes all later authoritative continuations inert or accounts for them. It does not permit declaring SDK-owned old-view mutations inert when ASRA cannot intercept them. D152 effect responsibility includes the whole queued guidance body; D161/D162 leave escaped startup descendants unresolved. A process-wide poison flag is sufficient to deny reuse, **but is not itself evidence of an accepted transfer/settlement of that existing step**. Do not change the meaning of SUCCESS to “start seen” silently. [A/B/D]

An atomic sink contract is conceptually possible as a future different design: sink would need to accept irrevocable responsibility before root release, keep original identity, never advertise drain and block all replacement/admission paths regardless of root life. This audit chooses not to add that protocol because no root-liveness improvement restores usable second-destination behavior, and the requested next slice needs no adapter/coordinator changes. Lack of a selected transfer is a documented restriction, not a gap blocking the chosen conservative core. [D]

| Case | May settle ORDINARY_GUIDANCE_EFFECT? | Exact rule |
|---|---|---|
| PRE-ESCAPE LOCAL FAILURE | **YES**, after exact tracked cleanup | Supported local ERROR_ONLY or evidenced STALE/no-op path; normal handler/queue/submission barriers still apply. If step not yet exists, settle actual earlier stage, never invent one |
| ESCAPED + NO START | **NO** | Missing/error/empty evidence remains live; ambiguous throw marks uncertainty |
| EXACT START OBSERVED | **NO** | Diagnostic success and current-owner delivery only; no residual handoff selected |
| HOST LOST | **NO after entry** | Before entry only: disarm, prove no entry and complete exact cleanup, then local settlement may occur |
| GUIDANCE ENDED | **NO after entry** | Ended is not a startup drain receipt |

TerminalTail for an escaped effect never fires under this selected contract, because no terminal response is supplied to that effect. Earlier local terminal branches may emit their truthful tail after existing barriers; tail/root finish cannot clear process ownership. The future core must not call coordinator finishRoot/finishStep or adapter ResponseSink. Tests can observe root-finish-shaped events as inert diagnostics, never enable completion. [A/D]

If a later separately reviewed design ever permits root completion with a consumed barrier, B reservation must check **AppWideFactoryAdmission AND LegacyGuidanceOwnership** with a single admission/exclusion ordering. Even in this strict design, future B wiring must verify both; it must not rely on incidental forever-live roots alone. [D]

### Ownership table: no unowned gap

R = exact root/adapter context and ledger; P = canonical process record; H = original weak/detachable host access. P stores identity markers only, not R/H object graphs. A root can remain ledger-live even if a callback closure is collected; that is not completion. [A/D]

| State | ORDINARY_GUIDANCE_EFFECT | Root | Pending identity | Remaining SDK descendants | Active callbacks | Delegate epoch | Host attachment | B/quiescence blocker |
|---|---|---|---|---|---|---|---|---|
| FREE | None for new attempt; unrelated local work may exist | Existing coordinator | None current | Clean baseline excludes prior guidance interval only | None owned | None | No process host owner | Existing coordinator alone; FREE is not idle |
| PREPARED | R when stage reached; earlier stages retain their own obligations | R/ledger | Exact preparation in P, bind-once R relation | No guidance entry; earlier factory/route still owned by R | None active | Reserved original epoch | H via host guard | P prepared + existing R obligations |
| ENTERING | R live | R/ledger | Sealed P identity | Unknown set belongs to original interval, R startup responsibility retained | Only exact event ingress | Same original epoch | H if valid | P consumed + R |
| ESCAPED_UNRESOLVED | R live/uncertain | R/ledger | Same | R owns unresolved startup obligation; P blocks all reuse | Not presumed active | Same | H or detached | P + R |
| START_OBSERVED_UNDRAINED | R still live | R/ledger | Same + start fact | No transfer; same unresolved startup ownership | P original active epoch + fresh H checks | Same | Original eligible H only | P + R |
| ACTIVE_OWNED_UNDRAINED | R still live | R/ledger | Same | R startup + P continuing exclusion | Same active interval, not a new token | Same | Original eligible H only | P + R |
| HOST_LOST_UNRESOLVED | R live/uncertain | R/ledger | P tombstone remains | R obligation/P exclusion survive host death | No forwarding to lost/B host | Old epoch retained as identity, not executable host | Cleared/unavailable; no substitution | P + R |
| POISONED_NO_REUSE | R if attributable escape; none invented for contaminated baseline | R where present | Original exact identity or explicit unknown-baseline reason | Conservatively covered by P denial; known R obligation never removed | Only independently eligible original interval | Never reassigned | No rescue via B | P regardless of R existence |
| PROCESS_DEAD | Memory domain gone, no synthetic settle | Same | Old tokens gone | Old in-memory continuations gone; remote work not claimed canceled | None in dead process | Gone | Gone | New process re-establishes its own baseline |

## 8. Attribution, active delivery and lifecycle limits

**Conditional attribution under a proved clean one-ever policy: YES to the sole ownership interval, not to a unique physical SDK invocation.** If no older/unmediated producer exists, exactly one sealed attempt ever entered, and the event matches exact guidance/trip/lineage/delegate epoch, an event can be associated with that interval even without vendor attempt id. All retry descendants belong to it. Duplicate callbacks remain possible; setting startObserved is idempotent, not proof of exactly-once start. [D, bounded by B/E]

The core cannot verify that premise from marker equality. Matching mutable guidance.trip alone is insufficient. Integration must supply the provenance proof, reject foreign/lost identities before effects, and never infer a clean baseline from current slots or a newly allocated core. Current production raw calls do not satisfy these conditions, so **current exact event attribution remains unproved**. Callback association with the interval never proves drain or permits root SUCCESS. [A/D/E]

Same original eligible Activity can receive its own active route/location/safety/voice/end callbacks and update its own UI. This is continuation, not reuse. End observation can stop presentation without freeing ownership. A host check is fresh at actual delivery; core snapshots are not host capabilities. Voice/observation effects cannot precede checks. Failure/retirement at the D156 guard is not bypassed by a consumed attempt token. [D]

Activity A destruction makes the original app attachment unusable; B cannot acquire or replace delegates even with identical guidance/trip references. Compare-before-detach of an original slot, where separately supported, is cleanup only, not drain or transfer. Host invalidation does not invalidate vendor n2.e/listeners; they may still mutate old objects. This no-reuse policy contains cross-owner reuse; it does not promise cancellation, no leak, old-view inertness or crash freedom. [B/D/E]

## 9. Reset and race boundaries

| Candidate reset | Restores consumed ownership to FREE? |
|---|---|
| START_OBSERVED / routes / normal method return | NO |
| guidanceGuideEnded / route error / empty result | NO |
| Dialog dismiss / listener return / safety mode | NO |
| stop / cancelRoute / guideCancel return | NO |
| Activity destroy / host invalidation / weak-reference collection | NO |
| Root finish / TerminalTail | NO |
| SDK initialization of a new lineage / KNSDKRelease return | NO |
| Timeout / elapsed idle-looking interval / manual admin/debug action | NO |
| New core/realm allocated in the same process | NO; invalid placement/bypass |
| Actual old process death, then new process baseline | Only currently supported fresh in-memory domain; not an in-process reset |

The no-reuse latch is **process-scoped**, not SDK-lineage-scoped. Same-process reinit invalidates payload use but cannot remove old closures. No poison/token is persisted across actual process death; fresh memory does not prove server/network work canceled. No app restart product workaround is chosen. [B/D/E]

Future entry/host/B integration must linearize these schedules; the dormant core only proves its local state transitions:

1. Concurrent prepares: exactly one lease; loser cannot beginLaunch or change delegates. [D]
2. PREPARED cancel/host loss versus enter: cancellation disarms first → enter refuses and cleanup can retire; enter wins → consumed permanently and later cleanup cannot free. [D]
3. Duplicate/late queued entry: exact retired/entered token never grants again, including after a new preparation. [D]
4. Inline started then vendor throw: startSeen may exist, but ambiguous throw still retains consumption/root uncertainty. [D]
5. B check versus prepare: a Boolean FREE snapshot is insufficient. Future integration closes ordinary admission and serializes the final guidance-FREE check with all main-confined prepare/enter transitions before publishing the existing coordinator reservation. No external callback/queue between check and reservation; a PREPARED lease blocks it. New root admission after exclusion is refused; preexisting roots remain tracked. This joint placement must be reviewed before B wiring. [A/D]
6. Same-process reinit/Activity B: neither can mint a clean realm or rebind exact markers. [D]

No scheduler, route engine, second root ledger, Activity registry or SDK facade belongs in the core. Its local admission decision does not call SDK, issue readiness or create B permits. No cross-lock callback is needed: root/host integration remains outside and later. [D]

## 10. Product viability and liveness cost

| User behavior after first potentially escaped attempt | Strict policy result |
|---|---|
| Continue already-started navigation with original eligible host | Conditionally YES; current-owner callbacks only |
| Start a second destination, same host | NO |
| guideNewDestinations after first INIT | NO |
| Second initWithGuidance / restart guidance after ended | NO |
| Retry a new app start after failed/missing first start | NO; internal old retry may still exist under original interval |
| Recreate Activity and attach B to current navigation | NO supported transfer |
| Resume a retired launch after lifecycle discontinuity | NO; no D156 claim revival |
| Start new guidance through SDK release/reinit in same process | NO |
| Start another independent session without process death | NO under current evidence |
| Use actual new process for fresh capacity | Fresh baseline possible; not an authorized user-facing restart workaround |

Maximum independent potentially escaped attempts is **1 per process**, including failed first entry. Preparations with proved no entry can fail and retry without consuming that limit. Multiple SDK-internal requests/callbacks may occur inside the one interval. At most one escaped guidance root is retained by this mechanism; denying later launches early prevents accumulating new guidance roots. Other unrelated roots still follow their own ledger/liveness rules. Missing pre-entry cleanup can separately block a preparation. [D]

**Safe as a dormant evidence gate: YES, within its clean-baseline/token contract. Acceptable as final V1 policy: NO.** MASTER explicitly includes destination/waypoint/route modification and continuing navigation. One-start-per-process and unsupported recreation do not meet mainstream navigation needs. Static model correctness is not product readiness. Stronger evidence/architecture is required before production reuse, but not before writing and testing this isolated denial core. [A/D/E]

Longer-term unresolved product requirement: a vendor-supported exact drain/cancel/proven-reattach contract, a genuinely isolated fresh SDK ownership domain, or another evidence-backed strategy. These are unresolved alternatives, not additional active tasks. No physical probe, process-restart UX, SDK replacement or architecture implementation is selected here. [D/E]

## 11. Next slice specification and deterministic fake matrix

**Exactly one NEXT EXACT TASK: D-164 — GPT-6 Sol / Medium — DORMANT SDK-FREE LEGACY GUIDANCE OWNERSHIP / NO-REUSE CORE IMPLEMENTATION + DETERMINISTIC FAKE TESTS ONLY.**

Potential source/test locations: `action/LegacyGuidanceOwnership.kt` and corresponding test. D163 does not create them or execute any test. Next-slice boundaries: SDK/Android-free markers, private realm-bound attempt tokens, reversible PREPARED cleanup, one-shot enter, monotonic consumed/start/loss facts, original-owner delivery classification and diagnostic B eligibility. No raw SDK/Activity/owner closures. No MainActivity/KNApplication/proxy/host/adapter/coordinator/observation/B integration change; all product callers remain0. No runtime/provider/device authority. [D]

The implementation may choose idiomatic API names, but must implement the state/identity/race rules here, expose no consumed reset or obligation-transfer API, and must not manufacture real-event attribution. Root-settlement behavior remains outside the core: no success response/finish call is emitted. A denied acquisition must be side-effect-free for the existing exact owner. Production singleton isolation and fake realm creation must be explicit; fake realm construction is not a product reset path. [D]

Minimum future fake evidence (not executed in D163):

| # | Fake scenario | Required result |
|---:|---|---|
| 1 | Fresh simulated process, proved clean baseline | FREE, no owner, no SDK-idle/B permit claim |
| 2 | Prepare then guard reject, completed exact cleanup | FREE; retired token cannot enter |
| 3 | Local pre-entry throw | No consume; cleanup then FREE |
| 4 | ENTERING ambiguous throw | Consumed, sticky uncertainty |
| 5 | Normal potential escape | Consumed |
| 6 | Normal vendor return | Does not free |
| 7 | Route success | Does not free or settle |
| 8 | Route error | Does not free or invent terminal failure |
| 9 | Exact START_OBSERVED | Does not free |
| 10 | Guidance ended | Does not free |
| 11 | stop/cancel/guideCancel-shaped observations | No release |
| 12 | Host destroy after entry | No release, forwarding to lost host denied |
| 13 | SDK reinit | Consumed across lineage change; old lineage rejected |
| 14 | KNSDKRelease return | No release |
| 15 | Timeout/missing callback | Same outstanding state |
| 16 | New INIT attempt after consume | Refused without owner mutation |
| 17 | New NEW_DESTINATION after consume | Refused, including same host |
| 18 | B ownership/quiescence eligibility | Denied in PREPARED and consumed states |
| 19 | Exact original started/eligible owner callback | Classified separately from new admission; no root settlement |
| 20 | Activity B/foreign attachment replaces owner | Refused |
| 21 | Distinct simulated process2 | Fresh state; foreign process1 token rejected |
| 22 | API/source surface | No reset/clearPoison/setFree/force-unpoison or production fake bypass |
| 23 | Wrong attempt token | Refused, no mutation |
| 24 | Duplicate transitions | Facts idempotent; enter grants at most once, never grants duplicate authority |
| 25 | TerminalTail/root-finish-shaped event | Process ownership unchanged; no root API invoked |
| 26 | Exact local cleanup then later first real attempt | New token can enter once; old token remains inert |
| 27 | Host loss before entry with cleanup proof | No consumption; later clean preparation possible |
| 28 | Host loss after entry | Permanent no-reuse, no B forwarding |
| 29 | Start-observed fact | Diagnostic only, never drain/SUCCESS authority |
| 30 | Process death modeled by distinct realm | No in-process reset; no token persistence/replay |
| 31 | Concurrent prepare/prepare | Exactly one owner lease |
| 32 | Disarm/cleanup versus enter in both orders | Cancel wins: no entry; enter wins: no free |
| 33 | Concurrent/recursive duplicate enter | Exactly one successful decision |
| 34 | Late retired preparation after a newer preparation | Cannot enter or mutate new owner |
| 35 | Synchronous started before normal return, then throw | Start fact may remain; consumed/uncertain remains, no settlement |
| 36 | Cleanup missing/throws before entry | Disarmed PREPARED blocks; consumed stays false; no automatic FREE |
| 37 | Wrong root/claim/trip/guidance/lineage/host/view/mode | Seal/entry/observation rejected as applicable |
| 38 | Partial tuple, rebind or mutable-equality impostor | No entry; exact reference/bind-once semantics |
| 39 | Contaminated/unknown baseline | No first acquisition; no invented owner |
| 40 | Active host loses claim/pauses | Eligibility cannot be restored by start fact; no implicit old-claim revival |
| 41 | Late exact start after permanent host loss | History may be recorded; no forwarding/admission/root release |
| 42 | SDK-free retention/source scan | No Android/SDK imports, raw object graphs, callbacks under lock, product consumers or hidden reset |

These tests prove only local state/identity behavior with fake evidence. They do not prove SDK cancellation, callback attribution in the current app, actual process uniqueness or composite B reservation placement. Those remain explicit integration preconditions; no fake PASS may be promoted into them. [D/E]

This is the smallest next implementation because the denial semantics no longer depend on discovering a vendor terminal event, and require neither existing core changes nor product wiring. Implementation acceptance must show the matrix, immutable identity enforcement and no-reset/zero-caller surface; exact focused/total test counts come from that later source, never predictions in this audit. [D]

## 12. Preserved status and documentation boundary

Historical exact implementation head `2c2ee41c870723722971eacec22f2ad8600969fe`; run `36140188953`; job `108087831645`. Model479/479 PASS, 0 FAIL; Android full unit PASS; debug build PASS; artifact upload FAIL — storage quota; overall workflow FAILURE. Relevant464; Android @Test509; unrelated Fuel45; host40 (30+10). D163 ran none of these.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Product host caller0; product adapter caller0; proposed guidance ownership product caller0 (core not implemented); MainActivity integration0; KNApplication refs0; readiness issuer0; B permit issuer0. Factory legacy3 + dormant B1 = total4. App-wide once **OPEN / NOT ENFORCED**; SDK idle **NOT PROVEN**; real-call authorization **NO**; G6-ACTIVE **OPEN**; G6-EXEC **OPEN**; version0.5.21/code50; planning_dispatch=false; Fuel OFF. No current raw app safety claim.

Documentation changes: this audit; necessary current prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT; a bounded ASRA_DECISIONS entry selecting the **dormant evidence contract only**, explicitly rejecting it as final V1 policy. Earlier historical next tasks are superseded by the sole D164 task above. Commit docs, verify remote main, STOP.
