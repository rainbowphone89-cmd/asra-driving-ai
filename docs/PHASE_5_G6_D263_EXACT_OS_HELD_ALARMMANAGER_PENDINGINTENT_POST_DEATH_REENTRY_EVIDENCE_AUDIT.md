# PHASE 5 G6 D263 — OS-held AlarmManager/PendingIntent post-death reentry evidence

Date: 2026-09-29 KST. Requested model/reasoning: GPT-6 Astra / Medium. Official Android evidence and current configuration inspection only.

## 1. Decision

**C / NOT SUPPORTED for the required post-death fresh-process reentry composition. D262 selected AlarmManager/PendingIntent transition candidate REJECTED.**

This is a bounded rejection of pre-registering a time-based reentry request followed by current-process termination. It is not a claim that AlarmManager cannot launch an app, or that all process-boundary architectures are impossible.

| Obligation | Result |
| --- | --- |
| OS-held alarm/token survives ordinary creator-process death | SUPPORTED bounded, while registration/token remains valid and device/package conditions permit |
| Fresh process creation | CONDITIONAL: eligible component delivery with no existing target process; not guaranteed by alarm registration |
| Background visible Activity/task foreground launch | CONDITIONAL; exact all-version AlarmManager sender privilege path remains UNRESOLVED |
| P6 actual death before P7 fresh startup | NOT SUPPORTED by the selected mechanism |
| Required Alarm/PendingIntent reentry composition | NOT SUPPORTED |
| D262 candidate | REJECTED; not APPROVABLE or merely awaiting a larger fixed delay |
| Current NEW / INIT | BLOCKED / D252 READY bounded |
| Direct implementation blocker / smaller prerequisite | YES / YES |

The decisive defect is a permitted early-delivery execution and loss of the sole trigger, even if visible Activity launch were allowed. Resolving BAL alone would not repair this defect.

## 2. Authority, inspection and source set

Starting remote main was verified first and matched exactly **dbe21eddc71ec3964be027d6bb101393ab2ef204**. MASTER → PHASE → CURRENT_HANDOFF → relevant D262 → relevant D261 → app Gradle → app Manifest read in order. No later/branch/unreachable D263 was searched, copied or reused. Current pinned tree has no AGENTS.md.

Fresh source inspection:
- app/android/app/build.gradle.kts: **minSdk26 / targetSdk36 / compileSdk36**.
- app/android/app/src/main/AndroidManifest.xml: only INTERNET, ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION and RECORD_AUDIO permissions.
- Neither SCHEDULE_EXACT_ALARM nor USE_EXACT_ALARM declared. No foreground-service permission, Service, BroadcastReceiver or android:process declaration in this app manifest.
- .KNApplication and exported MAIN/LAUNCHER .MainActivity use the default process. This is app-source evidence, not a merged/transitive manifest assertion.
- D261/D262 startup and SDK/external-boundary findings inherited; no new SDK bytecode inspection or secret value read.

Official sources inspected on 2026-09-29; section identifiers below bind claims to public documentation:

| ID | Official source and scoped section |
| --- | --- |
| A1 | [AlarmManager reference](https://developer.android.com/reference/android/app/AlarmManager): class overview, set, setWindow, setExact, setExactAndAllowWhileIdle, setAlarmClock, OnAlarmListener |
| A2 | [Schedule alarms](https://developer.android.com/develop/background-work/services/alarms): inexact/exact timing, permission types, non-repeating/repeating alarms |
| A3 | [PendingIntent reference](https://developer.android.com/reference/android/app/PendingIntent): lifetime, identity, getActivity/getBroadcast/getService, flags |
| A4 | [Processes and threads](https://developer.android.com/guide/components/processes-and-threads): absent-process startup versus existing-process reuse |
| A5 | [Activity security / BAL](https://developer.android.com/guide/components/activities/secure-bal): exceptions, creator/sender distinction, privilege chain, StrictMode |
| A6 | [Android 14 target behavior](https://developer.android.com/about/versions/14/behavior-changes-14): additional background-start restrictions |
| A7 | [Android 15 target behavior](https://developer.android.com/about/versions/15/behavior-changes-15): secured background launches and task foregrounding |
| A8 | [Android 15 all-app behavior](https://developer.android.com/about/versions/15/behavior-changes-all): package stopped state |
| A9 | [ActivityOptions reference](https://developer.android.com/reference/android/app/ActivityOptions): creator/sender setters, API36 modes |
| A10 | [Android 16 target behavior](https://developer.android.com/about/versions/16/behavior-changes-16) and [all-app behavior](https://developer.android.com/about/versions/16/behavior-changes-all): scoped additional-change check |
| A11 | [Android 14 exact-alarm changes](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms): default denial, permission eligibility |
| A12 | [Android 8 background execution limits](https://developer.android.com/about/versions/oreo/background): service constraints |
| A13 | [FGS background-start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start): API31+ restrictions, API34 while-in-use permissions |
| A14 | [Process reference](https://developer.android.com/reference/android/os/Process): killProcess capability |

Search results unrelated to the question were excluded. Only official Android sources establish platform claims. Current live docs contain API37/future material; it is excluded from D263 acceptance. A5 has an internally inconsistent future task-hijacking paragraph; version-specific A7 and A9 control the scoped conclusions. No AOSP implementation snapshot, device observation or cross-OEM runtime result is claimed.

## 3. Short component screen — one deep candidate

| PendingIntent form | Evidence screen | Disposition |
| --- | --- | --- |
| getActivity | Direct Activity action; avoids adding an intermediate component, but neither freshness nor visible launch is automatic | **Only deep candidate** |
| getBroadcast | Can deliver to a receiver and start its process if needed; subsequent Activity launch remains BAL-controlled | Not a restriction bypass; no current app receiver; no deep design |
| getService | Service action does not promise visible MainActivity; API26 background service limits and API31+ FGS restrictions apply | No current service/FGS permissions; no deep design |

A3 defines the component actions; A4 defines process assignment. A12 supplies background service limits. A13 adds background FGS restrictions and, on API34+, creation-time enforcement for while-in-use location/microphone access subject to documented exemptions. An exact-alarm FGS exemption is not a universal location/audio or Activity-launch grant. ASRA's current foreground location/audio needs cannot be assumed to survive a service trampoline. No receiver/service architecture, permissions or flags sequence is proposed.

## 4. Survival is not ordering or visibility

A1 allows OS scheduling outside app lifetime and clears alarms on shutdown/reboot. A3 makes the token usable after its creator process is killed. This supports **ordinary-death survival**, not delivery after a particular death event.

A4 starts a process when required and reuses an existing app process. For this default-process topology, an accepted direct Activity delivery can therefore execute in the old process if it still exists. Creating a task or Activity does not require a fresh VM.

Separate facts:
1. OS registration/token existence: retained scheduling capability.
2. Component delivery: an action accepted for the target.
3. Process creation: needed only if the target process is absent.
4. Visible Activity/task foreground: separate platform eligibility and UI state.
5. D262 authority: ledger and process-realm admission, not supplied by any of 1–4 alone.

Ordinary own-process kill capability (A14) is not package force-stop. D263 does not invoke either. Android15 cancels pending intents when the package enters stopped state; user action is required to leave that state (A8). Force-stop therefore cannot serve as this candidate's restart mechanism. Do not infer ordinary process death sets FLAG_STOPPED.

Reboot/power loss can leave D262 durable intent without an alarm: disk commit is not durable OS registration. No BOOT_COMPLETED recovery is designed. Uninstall/data clearing are outside the preservation premise; neither ledger nor token continuity is assumed.

## 5. Direct Activity BAL: creator, sender and system roles

A5 establishes API29+ BAL restrictions and a system-sent PendingIntent exception, with notification taps as an example. It also requires an effective privilege chain. Those statements do not establish an unconditional contract for every AlarmManager launch, every app state and every supported release.

A6: on Android14, a sender targeting API34+ must explicitly opt in when contributing its own BAL privileges via PendingIntent.send or equivalent. The relevant API is ActivityOptions.setPendingIntentBackgroundActivityStartMode.

A7: on Android15, target35+ creators no longer delegate BAL privileges by default, and task foregrounding is restricted. A9's setPendingIntentCreatorBackgroundActivityStartMode controls creator delegation. ASRA target36 falls within both relevant target thresholds on those runtimes. Creator delegation and sender delegation are separate, not a mandatory assertion that both must always opt in.

For this candidate, **ASRA creates; AlarmManager/system sends**. ASRA does not call send at delivery and cannot be credited with supplying that sender's options. Conversely, ASRA's targetSdk is not the system sender's targetSdk. A1's scheduling contract does not expose a public sender-BAL-options parameter or specify an all-version privilege contribution for this exact use. The inspected official material leaves that specific path UNRESOLVED. Neither automatic denial nor automatic permission is asserted.

Opt-in is a delegation setting, not proof that the relevant party has a qualifying privilege at delivery. Prior foreground destination selection is not an indefinitely preserved BAL lease. No duration tying that earlier interaction to arbitrary delayed alarm delivery was established. Current visibility/system exception/other eligibility must be evaluated at launch; no numeric grace period invented. Visible-launch result remains CONDITIONAL.

A9 adds API36 ALLOW_IF_VISIBLE and ALLOW_ALWAYS modes and deprecates ALLOWED. The former limits delegation to visibility; the latter covers broader privileges, including privileged contexts. Neither is a death fence. A5 documents Android16 blocked-BAL StrictMode diagnostics. Beyond these identified changes, **relevant additional change not identified in scoped official docs** A10; no claim of exhaustive platform absence. No diagnostic or option was enabled.

## 6. Exact versus inexact scheduling

| Surface | Bounded timing evidence from A1/A2 | D263 implication |
| --- | --- | --- |
| set | Inexact, not before requested trigger; delivery may be deferred/batched | Clock threshold, not death condition |
| setWindow | Windowed inexact; target31+ small windows generally clipped to ten minutes, with documented accommodation possible | No fresh-process guarantee |
| setExact | Nearly precise, subject to power constraints | Precision does not order termination |
| setExactAndAllowWhileIdle | Nearly precise with idle support; restrictions still apply | No join/death receipt |
| setAlarmClock | Highly visible critical clock alarm semantics | No evidence ASRA qualifies; not selected |

D262 needs eventual eligible reentry plus safe admission, not a mathematically exact timestamp. Inexactness alone need not violate authority safety; latency/UX and eventual-delivery prerequisites remain separate. **Exact-alarm permission is not the smallest prerequisite** and cannot repair ordering.

For PendingIntent exact alarms on relevant API31+ runtimes, permission/exemption requirements apply. A11 documents Android14+ default denial for affected new target33+ installs, distinct from existing grants/exemptions. A2 distinguishes user-granted/revocable SCHEDULE_EXACT_ALARM from automatically granted, limited-use USE_EXACT_ALARM. A11 identifies calendar/alarm-clock eligibility; ASRA eligibility is not established. App manifest declares neither. No permission addition requested or designed. The listener overload is not an alternative: A1 requires its requester to remain running.

## 7. P6-before-P7 counterexample and epoch defense

This is a contract-composition inference from A1–A4 and D262, not a runtime trace:

- Old process commits intent and registers one non-repeating alarm.
- Before actual termination completes, the trigger time passes. The process may have been delayed before its termination call.
- If delivery is eligible, Android can dispatch the Activity into that still-live default process.
- With D262's once-per-process epoch discipline, admission detects the old realm and denies navigation authority.
- The delivered non-repeating alarm supplies no second scheduled event solely because app admission failed.
- Old process then dies; no supported subsequent fresh delivery follows from that consumed trigger.

If early Activity delivery is blocked by BAL instead, this also does not establish eventual visible reentry. These are possible failure histories, not predictions of which one a specific device will take.

| Delivery relative to death | Platform premise | Authority consequence |
| --- | --- | --- |
| Before termination invocation | Allowed by time scheduling; no death predicate | Same old realm possible |
| During termination progress / still alive | No public join ordering established | Cannot credit as post-death startup |
| After actual death | Can cause fresh startup if delivery permitted and target absent | Still needs ledger/startup/semantic gates |
| No delivery | Cancellation, reboot, restrictions or other failure can intervene | Committed intent may remain stranded |

No public AlarmManager/PendingIntent primitive inspected means “deliver only after creator death.” PendingIntent does not require the creator to be dead. A fixed minimum delay, exact timestamp, registration return or launch callback cannot turn this into such a primitive.

The product requirement is **fresh-realm execution safety plus supported eventual fresh reentry**. It need not demand that every rejected hint occur after P6. Epoch/ledger checks can defend safety at the design level, assuming full gate coverage; they do not repair liveness. D262 gates are not implemented, and full SDK/external coverage is still BLOCKED.

Early rejection does not instruct AlarmManager to retry. A reusable token might remain valid without ONE_SHOT, but it is not an armed alarm. With ONE_SHOT the sent token is canceled. A further attempt would require another registration/delivery mechanism; safe re-arm by a process about to die is not established and is not designed here. Merely repeating the same reasoning with a longer delay is rejected.

Different once-per-real-process epochs provide app-side realm evidence under D262 assumptions. They are not forensic proof of old death or external-effect cancellation; another process, incorrect epoch regeneration or stale association would invalidate the inference. Activity recreation never resets the epoch.

## 8. Token identity, consumption and duplicate limits

A3: operation kind, requestCode and Intent.filterEquals fields participate in identity; extras alone do not distinguish tokens. Explicit targeting narrows recipients. Immutability limits sender modification, not creator UPDATE_CURRENT. UPDATE_CURRENT replaces extras on the same token; CANCEL_CURRENT replaces the token after cancellation; ONE_SHOT cancels it after send. API31+ mutability declaration and API34 mutable-implicit restrictions matter. No flags recipe is selected.

A1: the same scheduled IntentSender replaces its prior alarm; inexact deliveries may batch/reorder, and recurring missed events can accumulate. These are not end-to-end request-generation or exactly-once guarantees.

A single non-repeating registration and a ONE_SHOT PendingIntent are distinct. The first limits scheduled occurrences; the second limits token sends. Neither means “one successfully authorized navigation in one fresh process.” D263 does not invent OS duplicates, nor assume their absence across multiple registrations, ordinary launches, retries, or task restoration. Process creation itself does not certify unique adoption.

D262 latest-wins/CAS remains the app authority concept. PendingIntent is only a wake/reentry hint; current authoritative values come from the ledger. Token validity, immutable extras or a matching requestCode does not authenticate the latest request or close C/FIRST.

## 9. Runtime matrix for current min26 / target36 / compile36

| Runtime API | Relevant behavior for current ASRA | Required composition result |
| --- | --- | --- |
| 26–28 | OS-held PendingIntent supported; API26 background-service limits; API29 BAL rules not retroactive | NOT SUPPORTED: early old-process delivery remains possible |
| 29–33 | API29+ BAL; on31+ exact permission/mutability and background FGS restrictions become relevant | NOT SUPPORTED; visibility conditional, ordering absent |
| 34 | Sender target34+ delegation rule; exact-alarm default-denial changes; while-in-use FGS checks | NOT SUPPORTED; exact AlarmManager sender path unclosed |
| 35 | Creator target35+ default non-delegation/task foreground limits; stopped-state token cancellation | NOT SUPPORTED; creator option alone insufficient |
| 36 | Prior relevant rules plus API36 explicit BAL modes/diagnostics | NOT SUPPORTED; no death-triggered reentry contract |

target36 does not make later runtime APIs or rules exist on API26. Low-version feasibility would not approve the entire V1 scope. Ordinary-death token survival is bounded SUPPORTED throughout; fresh process and visible Activity remain CONDITIONAL. Every row fails the selected composition independently of exact timing permission.

## 10. Final disposition and preserved constraints

D262 AlarmManager/PendingIntent candidate **REJECTED**. P6-before-P7 and required reentry **C / NOT SUPPORTED**. Background visible launch **CONDITIONAL**, exact system-sender path **UNRESOLVED**. Do not extend this result to a universal impossibility theorem.

D262 persisted-intent contract remains DESIGNABLE without redesign. Reconstructed trip remains TECHNICALLY VALID WITH MAJOR DELTA under changed semantics; PRODUCT SEMANTIC APPROVAL REQUIRED YES; origin policy UNAPPROVED/BLOCKING. Broader new-session architecture is not approved. SDK/external stale effect closure remains BLOCKED. No implementation contract is issued.

NEW BLOCKED; INIT D252 READY bounded; direct implementation blocker YES; smaller prerequisite YES.
D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.
Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Source/test/Gradle/Manifest changes=0. Test/build/compile/CI/vendor/native/device/emulator executions=0. Bytecode analysis NO. Alarm registration, process kill, background launch, provider/Fuel/AWS/secret access and Kakao contact=0. No persistence, C/FIRST/proxy, INIT/NEW, service, flags or permission implementation/design rollout.

Exactly four docs-only changes: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Existing histories retained with latest authoritative prefixes. Commit [skip ci]; final commit and remote main verified separately.

## 11. Exactly one NEXT EXACT TASK

**EXACT DEDICATED NAVIGATION PROCESS / SUPPORTED TERMINATION-RECREATE BOUNDARY EVIDENCE ONLY**

Determine only whether an Android-supported dedicated navigation-process boundary can provide evidence of actual old-process termination before supported recreation, with a surviving controller and bounded ordinary foreground reentry. Establish the pinned SDK's supported secondary-process initialization/storage/resource premise as part of that single boundary feasibility decision; absence of support remains blocking.

This selects a prerequisite to examine, not an architecture approval. No deep alternative audit, manifest/service/process/IPC implementation, persisted-intent redesign, SDK writer re-audit, product semantic approval, C/FIRST or INIT/NEW work is authorized. Do not revive the rejected alarm-delay candidate.

Selected, **NOT STARTED**. STOP.
