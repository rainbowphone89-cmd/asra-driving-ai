# PHASE 5 G6 D262 — Product-controlled process transition / persisted destination-intent contract

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / High. Documentation/design only.

## 1. Decisions and scope of freeze

| Decision | Result |
| --- | --- |
| Product-controlled process transition | **B / CONDITIONAL**; no approved automatic restart mechanism |
| Persisted destination-intent contract | **DESIGNABLE** at the SDK-free logical/transactional level |
| Reconstructed-trip contract | **TECHNICALLY VALID WITH MAJOR DELTA**, only under an explicitly changed semantic contract |
| Stale persisted/external ingress admission | **BLOCKED for complete end-to-end closure**; app-visible admission rules are designable below |
| New-session destination change | **CONDITIONAL**, not architecturally approved |
| PRODUCT SEMANTIC APPROVAL REQUIRED | **YES** |
| Current NEW | **BLOCKED** |
| INIT | **D252 READY bounded**, unchanged |
| Direct implementation blocker / smaller prerequisite | **YES / YES** |

One deep candidate only: **current app process self-termination with a previously registered OS-held AlarmManager/PendingIntent reentry request, followed by ordinary startup only if the old hosting process has actually died**. This is the candidate evaluated, not an approved API recipe. Death is a public platform capability; deterministic, correctly ordered fresh relaunch is **NOT ESTABLISHED**. No alarm kind, launch flags, permission rollout, delay, service or code sequence is selected.

This document conditionally freezes P0–P11 logical safety/ordering requirements and failure semantics. It does not freeze a deployable process-control mechanism. It does not complete P12–P15 ownership/C/INIT/FIRST contracts. D259 same-G and D260 independent in-process fresh-G solutions remain rejected.

Starting remote main checked first and matched **eff9948c5f63d4cacb35db90885db40aaf93c116**. MASTER → PHASE → CURRENT_HANDOFF → D261 → relevant D260 sections read in order. No post-pin/branch/unreachable D262 searched, copied or reused. Current tree contains no AGENTS.md. D261's pinned SDK facts are inherited explicitly; no fresh AAR acquisition, hash verification, bytecode audit or vendor execution is claimed in D262.

## 2. Evidence and present product topology

Repository source at the starting SHA:
- AndroidManifest.xml: .KNApplication and exported MAIN/LAUNCHER .MainActivity; no android:process, service/provider/receiver or exact-alarm permission declaration in the app manifest. No dedicated navigation process.
- KNApplication.onCreate: super → KNSDK.install with filesDir/knsdk. onTerminate forwards handleWillTerminate; this is not a production death callback.
- MainActivity startup/lifecycle@1522–1617: UI/location/TTS startup, SDK initialization when permitted, foreground/background/map forwarding, local speech/TTS cleanup.
- initialize@2408–2453 and W attach@2455–2475: completion sets sdkInitialized, attaches KNNaviView and displays map-ready/navigation-not-started.
- destination/trip creation@4421–4559: WGS84 target/via conversion to KATEC integer coordinates; lastLocation origin; currentRoutePriority and TEST_AVOID_OPTIONS; makeTripWithStart, pending-launch generation checks, route result checks and sharedGuidance acquisition. These are current in-memory paths, not a durable transition protocol.

Only these relevant sections were used. No W/G writer re-audit or historical re-planning. BuildConfig credential symbol references were read as source; no secret values read. No Gradle/merged-manifest build; exact supported OS/target matrix is not newly established. Transitive SDK/native/remote topology remains D261 OPEN.

Official evidence checked on 2026-09-29:
- A1 [Activity reference](https://developer.android.com/reference/android/app/Activity), finish/finishAffinity/finishAndRemoveTask/recreate.
- A2 [Process reference](https://developer.android.com/reference/android/os/Process), killProcess/myPid/getStartElapsedRealtime.
- A3 [System reference](https://developer.android.com/reference/java/lang/System), exit; [Runtime reference](https://developer.android.com/reference/java/lang/Runtime).
- A4 [Processes and threads](https://developer.android.com/guide/components/processes-and-threads).
- A5 [Application reference](https://developer.android.com/reference/android/app/Application).
- A6 [PendingIntent reference](https://developer.android.com/reference/android/app/PendingIntent).
- A7 [AlarmManager reference](https://developer.android.com/reference/android/app/AlarmManager) and [alarm scheduling guide](https://developer.android.com/develop/background-work/services/alarms).
- A8 [Background activity launch/security](https://developer.android.com/guide/components/activities/secure-bal).
- A9 [Intent reference](https://developer.android.com/reference/android/content/Intent).
- S1 [DataStore contract](https://developer.android.com/reference/androidx/datastore/core/DataStore).
- S2 [AtomicFile](https://developer.android.com/reference/android/util/AtomicFile).
- S3 [SharedPreferences.Editor](https://developer.android.com/reference/android/content/SharedPreferences.Editor).
- S4 [App-specific storage](https://developer.android.com/training/data-storage/app-specific).

The Kotlin DataStore reference URL failed retrieval; the Java reference was retrieved. Irrelevant search results were excluded; official pages are the support evidence. Live documentation is not pinned Android implementation evidence for every supported device. Public API availability is distinguished from composition, timing and product support.

## 3. Transition surface screen

Y/N below refers to the stated API contract, not a runtime experiment. No row promises universal behavior under device shutdown, force-stop or permission denial.

| Surface | Actual old-process death | Fresh relaunch / app control | Lifecycle/order and product suitability |
| --- | --- | --- | --- |
| finish / finishAffinity | **No**; Activity/affinity scope | No process restart guarantee; app can request finish | Normal component lifecycle, not a VM drain; callbacks cannot certify SDK death |
| Activity/task removal, finishAndRemoveTask | **No guarantee**; task/UI removal | No new-process requirement | UI-stack operation; insufficient boundary |
| recreate | **No** | Recreates Activity, may use same process | No old singleton/callback exclusion |
| Process.killProcess of own actual process | **Yes as termination capability**, under OS permission rules; invocation is not an external completion receipt | **No relaunch provided**; app can request its own termination | No required onDestroy/onTerminate/commit callback; unsuitable alone |
| System.exit | Terminates current VM; not an Activity reset | **No relaunch**; app initiates VM shutdown | No Android orderly lifecycle/restart contract; not chosen |
| Launcher/startActivity Intent, including task flags | **No** | Can launch/reuse Activity/task; no demand for fresh VM | Delivery can occur before death; NEW_TASK is not new process |
| PendingIntent launch | **No** | OS-held token can survive creator death; launch subject to eligibility | Token/sending/return does not certify P6-before-P7 |
| AlarmManager reentry | **No** | Time-based delivery outside app lifetime, subject to API/permission/power constraints | Time trigger is not process-death trigger; launch legality separate |
| Service restart/reset | **No by itself** | Component lifecycle, not deterministic full navigation-process replacement | No current app service; not a restart guarantee |
| Separate navigation process | Isolation capability exists in Android | No automatic SDK/restart guarantee | Not current topology; not deep-designed |
| System-controlled process death | Actual death gives D261 exclusion | **Not deterministic for current user command**; later launch may happen | No guaranteed final save/callback/relaunch deadline |
| KNSDKRelease + initialize | **No** | Same VM, D261 partial cleanup | Rejected as replacement physical boundary |

Sources A1–A9 support the API distinctions. D261 supplies the retained-work counterexamples and ordinary SDK-startup limits. App-driven death and system-driven death are not interchangeable product mechanisms.

## 4. Single deep candidate and the missing P6→P7 guarantee

Candidate shape: durable request and exact transition attempt exist before any termination; an OS-held reentry request would have to remain valid outside the old process; actual old-process death precedes the **admitted** fresh startup. Current code has none of this mechanism.

Positive support:
- A2 provides own-process termination capability.
- A6 makes a PendingIntent independent of the creator's live Java object.
- A7 allows time-based operations after app process disappearance.
- A4 permits ordinary process startup when a component has work.
These facts make a conditional candidate worth identifying; they do not prove the composition.

Specific unclosed obligations:
1. **Death ordering:** registering an alarm before termination does not tie delivery to completed death. If the old process is delayed before termination, delivery may occur in that same process. A random epoch guard can reject that delivery, but then the only scheduled delivery may be spent. It fixes erroneous admission, not guaranteed later delivery.
2. **No magic delay:** a longer timeout or exact alarm is not proof of death. No measured sleep, timer return or scheduled timestamp is accepted as P6 evidence.
3. **Launch eligibility:** A8 imposes background-start constraints and version/target-sensitive PendingIntent sender/creator rules. A declared opt-in alone is not a universal permission to launch. System-sent exceptions exist; the precise AlarmManager sender/privilege path for this candidate has not been closed.
4. **Alarm capability:** the current app manifest has no exact-alarm permission. A7 distinguishes exact permissions and timing/power restrictions. No claim that ASRA qualifies for an alarm-clock-specific exemption, and no permission/configuration change is authorized.
5. **Durability versus scheduling:** record commit and OS registration are not one atomic transaction. Death between them can strand an intent; stale OS delivery after cancellation can still occur. Registration success does not prove future launch or commit association.
6. **Recovery:** ordinary later user launch may discover a pending record, but manual reopening is not deterministic hands-free destination change and cannot silently replace the requirement.

Thus: **actual-process-death capability YES bounded; deterministic fresh relaunch NO proven guarantee; Android composition verdict B / CONDITIONAL**. Do not promote this to A or to a production self-kill recipe. Simple fixed-delay alarm-then-kill as a complete solution is explicitly rejected. This is not proof that every conceivable Android architecture is impossible.

Dedicated navigation process: **worth considering only if this bounded transition support question closes negatively; SDK secondary-process support remains unproved and no deep design is performed here.**

## 5. SDK-free logical data model

The authoritative durable unit is one app-private, versioned **request ledger snapshot**, with its ordering metadata and active payload in the same transaction. These are logical fields, not concrete classes, storage code or dependency choices.

| Field group | Minimum meaning |
| --- | --- |
| schemaVersion / contractVersion | Explicit format and semantic versions; unknown incompatible version fails closed |
| storeEpoch | App-private ledger namespace; monotonic generation is scoped to this durable store lifetime; not a device boot id |
| requestId / generation | Unique accepted request identity and strictly increasing durable order; never inferred from wall time |
| createdAt / source provenance | Creation timestamp for diagnostics/freshness policy; validated Action Schema/user-request provenance, not raw LLM authority |
| destination | Stable identity + namespace when available (otherwise explicit unavailable), display name, exact coordinate values and coordinate-system/source meaning |
| coordinate representation | Canonical precision and conversion-contract version; preserve exact intended SDK input representation or reproducible authorized conversion, never silently truncate/reproject differently |
| route options | Canonical priority identifier and exact avoid value/set plus mapping-contract version |
| navigation mode | Explicit drive/simulation/etc allowed value; no fallback |
| ordered waypoints | Per-occurrence index, optional namespaced stable id, name, exact coordinates/system; destination stored separately |
| origin/reconstruction policy | Explicit approved policy id/version; required snapshot or fresh-fix constraints; UNAPPROVED is non-admissible |
| vehicle/profile/context | Only route-relevant constraints used by the request, with versions; unsupported/unrepresentable constraints fail closed |
| durable lifecycle/replay state | COMMITTED/ADOPTED/CONSUMED/RETIRED and terminal reason; recovery/attempt metadata separate |
| ledger ordering | high-water generation, active request pointer or cancellation tombstone, transaction revision; no stale-file fallback |
| transition association | transitionAttemptId, writerProcessEpoch, intended process role, bound request/generation, reason, armed/initiated status |
| adoption association | adopting processEpoch, adoptionAttemptId, latest revision claimed; SDK-free identity only |
| retry controls | Persistent transition/reconstruction/recovery counts and policy version; exhaustion/ambiguous-state reason |

Forbidden persistence: KNTrip, KNGuidance, KNNaviView, KNRoute, callback, C, H/O/V, proxy, Activity/context or other live SDK/UI object. **Raw KNTrip persistence = NO.** A checksum/digest can bind bytes/integrity if later selected; it is not by itself authentication. No cryptographic implementation is specified.

## 6. P0–P15 logical order and authority boundary

All phases are requirements for a future authorized contract. Current production implements no D262 transition. Failure means stop forward admission and preserve an accurate recovery status; it does not issue clean C.

| Phase | Requirement / authority gained | Failure behavior |
| --- | --- | --- |
| P0 current navigation active | Existing authority remains under existing contracts; no new transition authority | D262 does not freeze or fence existing SDK writers |
| P1 exact new destination requested | Validate structured request; suspend admission of new transition work while resolving | Ambiguous/invalid request cannot supersede by guessed values |
| P2 durable intent prepared | Immutable SDK-free complete payload and policy checks prepared; **UNCOMMITTED** | No arming or termination |
| P3 atomic durable commit | Ledger transaction establishes payload + new latest generation + prior retirement; **COMMITTED** | No success acknowledgment/arming on uncertain write |
| P4 transition armed | Exact latest request/revision, exclusive transition owner/attempt, supported mechanism and product prerequisites | Any unmet prerequisite leaves unarmed; D262 mechanism currently unmet |
| P5 boundary initiated | Durable initiation intent/attempt recorded before requesting physical operation; no same-attempt retry on unknown outcome | INITIATED is not evidence of death; process must not infer completion from its own marker |
| P6 actual old process dead | D261 bounded old in-process execution exclusion | No marker/timeout/callback substitute |
| P7 fresh ordinary Application startup | New processEpoch once per real process; app admission starts CLOSED; inspect ledger without adopting | Same epoch, unexpected process role, corrupt/unknown record: no transition admission |
| P8 ordinary SDK initialization | Install/init and required permission checks; all possible app-visible SDK ingress stays non-authoritative | Init failure preserves recoverable record; no replay/start |
| P9 stale-ingress qualification | Confirm app ingress gate covers expected sources and unresolved hidden effects do not bypass safety | Missing complete coverage remains blocking; this is not the first moment the gate is installed |
| P10 authenticated adoption | Atomic COMMITTED→ADOPTED claim after prerequisites, exact latest request/transition/epoch checks and approved origin readiness | Losing CAS, cancel/supersede or invalid origin: no reconstruction |
| P11 fresh reconstruction | SDK-created new trip from frozen goal/options/vias and approved origin; each async result revalidates adoption/latest epoch | Error/stale/ambiguous result cannot become entry authority |
| P12 W/G/delegate/proxy preparation | Downstream handoff only: ordinary SDK-owned G/new W, exact request/trip relation | NOT completed here |
| P13 fresh C/attempt prerequisite | Separate clean-baseline/issuance proof required; production UNKNOWN_BASELINE retained | No fresh-process→FREE shortcut |
| P14 INIT candidate entry | Downstream authorized contract only; D252 READY bounded is not wiring permission | Not designed to completion or executed |
| P15 FIRST association | Separate exact attempt/callback association prerequisite | Missing FIRST is not automatic retry permission |

**Early-gate correction:** D261 shows unfinished-trip delivery can be created during initialization. Therefore an app-visible default-deny gate must exist before SDK initialization (and before any app effect ingress); P9 is coverage validation, not late installation. Android may initialize providers before Application.onCreate: uninspected merged/transitive startup is explicitly outside a proved pre-SDK gate and remains blocking. No claim that merely placing code after super.onCreate catches all SDK-internal effects.

W visual attachment can occur as non-authoritative UI after init, as current startup does. It is not P12 authority completion and cannot start a reconstructed trip. P10 requires approved permission/location readiness and an explicit safe origin decision; expensive trip/route effects belong after adoption at P11.

## 7. Commit atomicity and logical lifecycle

Freeze one serialized ledger transaction domain covering payload, active pointer, high-water generation, retirement/cancellation and transition/adoption state. A reader sees a validated old or new whole snapshot, never independently mixed files. Store operations use current durable revision checks; an in-memory cache cannot be the cross-process authority.

S1 demonstrates that Android has a transactional serialized durable read-modify-write contract; S2 provides atomic-file replacement with its own synchronization obligations; S3 distinguishes asynchronous apply from durable commit success. These show **designability**, not selection/installation of DataStore/AtomicFile/SharedPreferences. No specific storage backend or migration is implemented. The chosen future primitive must meet all ledger guarantees; mere apply return, bytes written, stream close or fsync started is not P3.

| Logical state | Meaning |
| --- | --- |
| UNCOMMITTED | Prepared/staging only; no durable acceptance, never replayable |
| COMMITTED | Valid durable latest intent exists; not adopted, no SDK-start authority |
| ADOPTED | One exact process/attempt has a durable reconstruction claim; not navigation success |
| CONSUMED | Non-replayable execution handoff/attempt marker under a later valid contract; not synonymous with FIRST success |
| RETIRED | Terminal cancellation, supersession, rejection, failure or completion reason; never reactivated by an old marker |

ADOPTED and CONSUMED **remain separate**. A downstream start-boundary write ordering/receipt is not finalized here. Until that contract exists, any ADOPTED crash with uncertain downstream progress is recovery-required and cannot automatically return to COMMITTED. CONSUMED cannot be reset to retry just because FIRST was absent.

| Crash/write window | Required result |
| --- | --- |
| Before write begins | New request unaccepted; existing ledger unchanged; no transition for it |
| Partial write / before durable commit | Staging ignored; atomic primitive retains/recoverably exposes whole committed state; corruption stops admission |
| After write but before durable acknowledgment | Old process must not arm from an assumption. Later startup may validate a full committed record; it still needs an armed transition and all adoption gates |
| Durable commit before arming | Pending intent only; ordinary launch does not auto-adopt it as completed transition |
| Arming/OS registration gap | Record may be stranded or OS request orphaned; matching durable state determines admission, not arrival of an Intent |
| INITIATED write before physical death | Ambiguous action outcome if process crashes; never call it a death receipt or auto-repeat termination |
| Lost/corrupt ledger | No previous-file “best guess,” no SDK unfinished-trip fallback; terminal recovery-required |

Process death is never used to infer commit success. Durability claims assume the eventual storage primitive's documented fault model; no arbitrary hardware failure/rollback-proof claim. onTerminate cannot be the commit point.

## 8. requestId, latest-wins and cancellation linearization

- requestId identifies one accepted semantic request, not a callback address. A retry keeps root intent identity but has a new bounded attempt id; a new destination/options decision gets a new requestId.
- generation comes from the ledger's serialized high-water update, not current time, Activity lifetime or SDK transId. New accepted requests and cancellation barriers advance it. Exhaustion/corruption/rollback uncertainty fails closed; no reset into old namespace.
- “Latest” means the most recent **durably accepted** validated user action in this domain. An utterance observed but not committed is not falsely acknowledged as persisted. While a newer action is being validated/committed, local transition admission is held; failure is surfaced, not silently replaced with the older request.
- Payload identity/options are immutable after commit. A supersede transaction commits the newer payload, retires the predecessor and changes the active pointer together. If old records remain physically, only the ledger's latest pointer can nominate a candidate.
- A duplicate command/event id with identical committed payload is idempotent; same id with different content is invalid. Timestamps or lexicographic UUID order never decide winner.
- Cancellation is a durable tombstone/barrier, not deletion that exposes an earlier valid file. Once cancellation is acknowledged, old record/notification/SDK data cannot restore that request.
- All async submission and result acceptance checks the tuple (storeEpoch, requestId, generation, adoptionAttemptId, processEpoch, live ledger state). Checks must be serialized with app cancel/supersede admission; a one-time check before an async call is insufficient.

Race A: request1 committed/armed, then request2 arrives. Before initiation, the old arm must be invalidated and request2 atomically becomes latest before any newly authorized arm. After physical termination has become non-retractable, request2 may change the latest durable intent if its commit completes; no second kill is scheduled. Fresh startup follows latest valid state, never launch extras for request1. If request2 has no valid updated transition association, it waits for explicit recovery/admission instead of borrowing request1's authority.

Race B: after restart while request1 loads, cancellation commits its barrier. Pending adoption fails; an already adopted reconstruction result is rejected. This governs new-request authority; it does not pretend to implement cancellation of a subsequently started SDK session.

Race C: request1 and newer request2 records coexist. Adopt only the valid current ledger revision; never fall back to request1 if request2 is corrupt/cancelled/failed.

There is no atomic transaction between disk and killing a process. Cancel ordered before initiation prevents an authorized transition; cancel after initiation may not prevent the observable interruption. It must still prevent navigation admission once durably recorded. A cancellation arriving after the process is dead cannot have been heard/accepted by that dead process; no false promise of uninterrupted voice intake is made.

## 9. Arming, marker and processEpoch

P4 prerequisites:
1. Exact immutable intent COMMITTED, latest and valid with no partial/unknown storage state.
2. Explicitly approved reconstructed-trip/origin/product semantics and route options mapping.
3. One exact app transition owner for the current process role/epoch and one active attempt.
4. Bound transition reason/requestId/generation/revision; no unaccounted second arm or unresolved prior attempt.
5. Supported death→reentry mechanism and known failure behavior; current evidence does not satisfy this.
6. Persistent replay budget/policy available and no cancel/supersede barrier.
7. A fresh startup can distinguish ordinary open, pending unarmed request, armed reentry and ambiguous recovery without trusting external extras.

A persisted marker is necessary as a logical association for intentional transition; no particular launch-extra mechanism is required. Marker + authenticated latest committed ledger + allowed phase + process-boundary evidence + startup prerequisites are jointly necessary. An exported launcher Intent may carry only a hint; it must never supply or replace authoritative coordinates/options or advance state.

processEpoch is an ASRA-owned opaque instance identity created **once per real process startup**, before app navigation admission; never regenerated on Activity recreate, launch extra or SDK reinit. Store writer/adopter epochs with SDK-free request metadata. Record process name/role and optional OS PID/start-elapsed-realtime for consistency/diagnostics.

PID alone is neither necessary nor sufficient: it can be reused. A2's process-start elapsed time is useful evidence within its time base, not a globally monotonic boot identity. Wall clocks and elapsed values across reboot are not generation counters. A random processEpoch separates object realms probabilistically under correct once-only creation; it does **not** prove the previous process died, especially if multiple processes are possible.

Fresh ordinary startup in the expected single Android process role, a validated prior epoch association and a supported physical mechanism must jointly justify the boundary. Different epoch/process name alone, manually replayed Application startup, timeout, or marker cannot certify P6. Missing/contradictory evidence means recovery-required. No forensic death detector or process enumeration algorithm is designed. This epoch is not a KNSDK external-work cancellation token.

## 10. Stale persisted and external ingress admission

Authentication here means provenance from ASRA's validated user-action path and protected authoritative ledger, not “matching text,” random ids or cryptographic proof invented after the fact. P7 default deny applies before app navigation effects; P9 cannot upgrade incomplete SDK-internal coverage.

| Ingress | Required app-authority rule |
| --- | --- |
| SDK knsdkFoundUnfinishedTrip | **REJECT for navigation authority**. No requestId/generation association; do not adopt/start/convert it into the current request. Equal goal/options are insufficient |
| SDK restored trip logging/quarantine | Optional non-executing diagnostic metadata only, not raw SDK object persistence or later replay. No internal-file deletion/private workaround |
| last-known/location cache | Context only; require approved origin freshness/accuracy/source policy and current adoption association; cache cannot nominate destination |
| Permission result/state | Recheck current permission; result only satisfies a prerequisite for the exact live attempt, never replay authorization |
| Settings PendingIntent result | Correlate to current settings operation/epoch where available and recheck actual setting; stale/unknown result has no navigation authority |
| Notification/launcher Intent extras | Untrusted trigger/hint; cannot choose authoritative record or bypass latest/cancel/adopt. Ordinary launcher access is not user approval of restart semantics |
| savedInstanceState | UI restoration only; never resurrect C, consumed attempt or request authority |
| SharedPreferences/DataStore/files/db | Only designated validated transactional ledger is authority; arbitrary cache/old version/SDK storage is not |
| WorkManager/future indirect job | No present mechanism assumed. If introduced, payload is a hint requiring current ledger/epoch/adoption checks; job delivery is not permission to start |
| OS broadcast | Environment observation only; cannot create/adopt a navigation request |
| Old server result | Require exact new-process operation association and current request/attempt; unattributed/redelivered results rejected, even if values look current |

D261's SDK unfinished-trip branch posts a newly reconstructed trip to a current delegate during initialization. Absence of an app handler today is not a closure guarantee. The proposed reject rule only governs an app-accessible callback; it does not prove the SDK or transitive/native service made no effect before that callback.

Old W/G/n2/e/proxy callback objects cannot cross an actual dead-process heap boundary. A server effect, persistent event, external sound/location/service state can. Rejecting a callback does not roll back external effects or mediate hidden SDK/native writers. Therefore **app-visible admission is DESIGNABLE; complete stale-ingress/effect exclusion remains BLOCKED pending reachable coverage/support evidence**. No fake safety receipt or writer-mediation rollout is created.

## 11. Exact intent, origin, options and waypoints

| Semantic contract | Technical/product finding |
| --- | --- |
| Same exact pre-boundary KNTrip Tnew object | **Not preservable** through actual process death |
| Fresh KNTrip from same authenticated destination/options/ordered waypoint request | Technically valid representation; requires new explicit product contract |
| Same route geometry, ETA, traffic and start context | Not promised by equal inputs or reconstruction |

Reconstruction is **MAJOR DELTA**: process/app restart, speech interruption, map reload/blank period, reacquired context and recalculated route/ETA may be visible. **PRODUCT SEMANTIC APPROVAL REQUIRED: YES.** No silent change to MASTER/product behavior.

Origin comparison:
- Pre-boundary exact snapshot preserves that input but may be stale and behind the vehicle.
- Fresh current location reflects new physical context but changes the origin and requires freshness/accuracy/permission rules.
- Authenticated reconstruction origin is the evidence wrapper for whichever policy is approved, not an alternative location source.
- Implicit SDK default/current is not admissible because it hides origin identity and policy.

**Origin decision: UNAPPROVED / BLOCKING.** The record must carry an explicit approved policy/version and validated origin evidence. Fresh current location is a plausible product choice, not automatically selected. No arbitrary age/accuracy threshold. Without the choice P10/P11 cannot proceed.

Options freeze: exact priority identifier and avoid semantics survive unchanged through a versioned, bijective accepted mapping to pinned SDK values. Do not use ordinal/toString compatibility assumptions across versions; unknown enum, unknown avoid bits, incompatible mapping/version or invalid combination fail closed. No current UI default, currentRoutePriority, TEST_AVOID_OPTIONS or SDK default substitution. D242 exact requested-option evidence remains CLOSED bounded and is not weakened by a persisted string.

Waypoints freeze: immutable ordered occurrences with exact coordinates and optional stable identity; final destination distinct from vias. Duplicates are preserved as distinct occurrences if the validated request allows them; never silently deduplicate, sort or remove a repeated destination/via. Unsupported duplicate semantics fail validation. Replay does not add/remove vias. Fuel waypoint mutation remains OFF.

## 12. Adoption, reconstruction failures and replay

P10 is the durable compare-and-set claim after current SDK init/permission readiness, qualified ingress gate, exact boundary association and approved origin readiness, immediately before P11. It binds a new adoptionAttemptId/processEpoch to the still-latest COMMITTED request. Multiple Activity/Intent deliveries in one process see one claim; they do not trigger duplicate reconstruction.

| Failure/race | Logical disposition |
| --- | --- |
| Init failure / permission or location unavailable before P10 | No adoption; pending record retained as non-executing WAITING/FAILED reason under bounded policy, no self-restart |
| Cancel/new generation before or during claim | CAS loses or claim invalidated; do not submit/admit trip |
| Trip creation failure | ADOPTED failure recorded; no entry. Retry only under explicit persisted policy with fresh attempt and latest checks |
| Crash immediately after adopt | Do not blindly reset ADOPTED to COMMITTED. New epoch observes abandoned/unknown attempt and enters recovery |
| Crash after trip creation before start | Lost trip object not restored; no automatic handoff replay. A known pre-entry recovery requires a separate explicitly authorized attempt and all current gates |
| Progress across downstream start boundary unknown | Non-replayable recovery-required; no inference from missing FIRST |
| FIRST never occurs | Not proof that vendor action never happened; no repeat INIT and no new kill loop |
| CONSUMED/RETIRED record delivered again | No-op/reject for execution; cannot become COMMITTED |
| Duplicate launch before P6 in old epoch | Reject transition adoption; cannot manufacture a new process epoch to pass |
| Duplicate launch after P6 | Consult same ledger claim; no second restart/reconstruction merely because another Intent arrives |

Reconstruction result acceptance must revalidate latest ledger/adoption/epoch and payload association. P11 creates only a candidate trip, not navigation authority. A later authenticated handoff would carry fresh in-memory trip plus SDK-free request/attempt lineage; P12+ must separately establish exact W/G/proxy/C/FIRST conditions.

No exactly-once physical navigation claim is made from disk states: no transaction spans storage and vendor action. CONSUMED semantics are a required downstream non-replay boundary, whose issuance/order remains uncompleted here. ADOPTED alone never licenses retry after uncertain side effects.

Loop guards required: persistent transition-attempt/reconstruction-retry/recovery counts, finite approved max policies, cooldown/expiry where appropriate, terminal FAILED and visible recovery. No numeric limit is invented. Missing policy means no automated retry. Counts survive relaunch; observing pending state never triggers self-kill. No automatic process-restart retry is authorized by this design; a user retry is a newly validated action, not resetting a consumed attempt.

## 13. Integrity and supported-startup handoff

Use app-private internal storage, separate ASRA ledger from SDK files. Validate schema/version, total size/collection/string bounds, coordinate finiteness/range/system, stable-id namespace, ordered occurrence validity, enum/options mapping, generations/revisions and state transitions. Invalid/corrupt/mixed records fail closed; never “repair” using current UI defaults. Backup/import/data-clear must not revive old storeEpoch records; uncertainty requires explicit new request. Current allowBackup=false is helpful configuration, not proof against all rollback or privileged tampering.

App-private storage protects against ordinary other apps under Android's sandbox; root/compromised same-UID code or arbitrary disk rollback are not solved by requestId or a checksum. No secret/crypto/key work here. Keep only necessary intent data; raw voice/location trails and raw SDK object serialization are not required.

Startup handoff: fresh ordinary Application context → process epoch/default-deny app gate → inspect ledger without adoption → ordinary KNSDK install/init and current prerequisite checks → qualified ingress/boundary/origin → atomic P10 adoption → exact P11 reconstruction → **STOP at downstream authority preparation**. Initialization alone does not grant C FREE or entry permission.

## 14. Closure, smallest prerequisite and preservation

Freeze level:
- Logical data/transaction/latest-wins/cancel/replay/admission rules: specified above and **designable**.
- Full product-controlled transition: **CONDITIONAL**, P6→P7 support gap remains.
- Full SDK/external effect mediation: **BLOCKED**, app ingress gate alone insufficient.
- Reconstructed intent: technically coherent with MAJOR DELTA; origin and product acceptance still unapproved.
- Deployable end-to-end contract: **NOT CLOSED**. Do not advance to C clean issuance, proxy/FIRST integration or implementation.

The earliest physical-sequence blocker is the selected candidate's exact post-death reentry contract. It precedes adopting intent and downstream C work. Product/ingress/ownership requirements remain listed constraints, not additional NEXT tasks. Resolving this one next question will not automatically close them.

NEW BLOCKED; INIT D252 READY bounded; direct blocker YES; smaller prerequisite YES.
D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle/Manifest changes=0. Test/build/compile/CI/vendor/native/device executions=0. No restart/kill/relaunch/service/process split/persistence/C/INIT/NEW/proxy/FIRST implementation or runtime experiment. No provider/Fuel/AWS/secret operation or Kakao contact. No new bytecode analysis.

Exactly four docs-only changes: this D262 document, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing histories preserved; newest authoritative prefixes only. Commit [skip ci]; final SHA and remote-main verification reported separately.

## 15. Exactly one NEXT EXACT TASK

**EXACT OS-HELD ALARMMANAGER/PENDINGINTENT REENTRY / POST-DEATH P6-TO-P7 ORDERING AND BACKGROUND-LAUNCH SUPPORT EVIDENCE ONLY**

Resolve only the single selected candidate's missing support premise: whether an OS-held AlarmManager/PendingIntent reentry can be admitted after actual old-hosting-process death with a supported, bounded launch-eligibility and ordering contract for ASRA's Android scope. Distinguish delivery, legal Activity launch, fresh process and actual death; do not repeat the rejected fixed-delay inference.

Require an exact positive supported contract or a bounded negative/blocked result. No broad process alternatives, dedicated-process deep audit, SDK writer re-audit, new persisted-intent redesign, product approval, C/FIRST work or implementation. Do not ask for alarm/launch privileges or execute the mechanism.

Selected, **NOT STARTED**. STOP.
