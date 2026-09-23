# Phase 5 G6 — D-110 post-D-109 next-slice design / evidence audit

Date: 2026-09-23. Guarded remote main: `68f13f2cad00ed9e7241e70146cd11db9e8c88ef`. D-109 implementation: `2ef97def01222adc8df85bf55aaf5645b84f6e0f`. Version 0.5.21/code50. **AUDIT / DOCUMENTATION COMPLETE; implementation, tests and SDK execution NOT RUN.**

## 1. Verdict and single earliest blocker

Select **A: offline private S-free B-only mechanics input/profile implementation and focused tests, with zero planning dispatch**. The remaining earliest dependency is an owner-issued, purpose-specific input capability between the valid D-107/D-109 live lease and any future B factory adapter. The current lease has no frozen factory-purpose, start-construction recipe, explicit submitted zero-vias or csId policy. Neither a scalar lease record nor full Fuel PlanningRequestRecord is a substitute.

D-109 closes the smaller cached-O retirement/repopulation prerequisite for its tested scope. The source review below found no additional concrete earlier stale-input blocker. This is a bounded audit conclusion, not exhaustive concurrency or physical proof. O-constructor defaults and callback-object uncertainty do not prevent encoding a no-dispatch scalar recipe; they remain required evidence before an executable adapter/positive SDK claim.

Ordered dependencies: **selected profile implementation/tests (§9)** → concrete profile-bound O/D construction/readback suitability review → real B-only adapter/context/lifetime design and disabled implementation review → exact source/executable/environment-bound call authorization → separately authorized bounded B factory characterization. Later configuration application, routing, V/S and interpretation remain separate. Only the first item is NEXT EXACT TASK.

Generic O/D evidence can be researched independently (and is reviewed here). Final suitability acceptance must consume the exact frozen profile/recipe; it is not necessary to finish that acceptance before implementing an inert profile. Likewise a paper call-scope constraint can precede adapter work, but executable authorization must follow reviewable actual code/policy and provenance. No call is authorized here.

## 2. D-109 reconciliation and remaining predicates

| Evidence / predicate | Result and limit |
|---|---|
| Earlier physical D-079/D-083/D-084/D-088/D-091 | Preserve bounded PASS; no durable SDK session identity or planning promotion. |
| D-093/D-094/D-095 | Supported D reconstruction, O representation and config mechanics PASS; factory suitability and effective context unproved. |
| D-097 | Offline S admission PASS; toy fixture unapproved; neither current nor synthetic S is needed for B-only factory. |
| D-101/D-103/D-105 | Request/operation/single-owner fake protocol PASS bounded; no real adapter. Full request still requires `station`; DEFAULT/CURRENT_LIVE still reject. |
| D-107/D-109 live lease | Exact current owner, retained record, bound active trip/raw singleton route, supported O/D/config/options, exact no-waypoint states and finite deadline. Only `LIVE_INPUT_LEASE_VALID_DIAGNOSTIC_ONLY`. |
| D-109 O retirement | Event entry clears old cached O/envelope before copying; failed copy cannot feed a NEW lease. Current private event/lineage ticket alone can publish O. Old lease never revives. |
| B-only input capability | **Missing; earliest selected dependency.** Not full Fuel request, SDK call authority, recommendation or readiness. |
| Actual O/D factory suitability | OPEN; constructor round-trip is insufficient. Review concrete graph/recipe before invocation; acceptance by factory is later measured evidence. |
| Real adapter / callback boundary | Missing; completion thread, KNTrip thread-affinity and post-callback/queue-hop lifetime UNKNOWN. |
| Exact call authorization / executable | OPEN, later. Upload quota does not block profile work. |
| Same context / atomicity | SAME_CONTEXT_UNPROVEN / atomicity=UNPROVEN, unchanged. |

D-109 remains **SOURCE / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota**. Run [35855370536](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35855370536), job `107162461345`, was rechecked at exact implementation head: model contracts PASS, Android unit PASS, debug compile PASS, artifact upload FAIL. No rerun or quota remediation.

Focused LivePlanningInputLeaseTest: **27 PASS / 0 FAIL** (16 retained D-107 + 11 D-109). Preserved D-105/D-103 35, D-101 29, D-093 16, D-094 15, D-095 26, D-097 24, observer 21; combined relevant cases **193 PASS / 0 FAIL**. These counts derive from the exact compiled @Test inventory plus the successful Android unit step, **not an individual testcase-by-testcase CI transcript**. No tests were run by this audit.

## 3. Smaller-prerequisite search against actual source

Reviewed guarded-main ActiveGuidanceSnapshot.kt, LivePlanningInputLeaseTest.kt and MainActivity read/bridge paths. Relevant local source/test/evidence blobs matched the remote Git tree; current MASTER/PHASE v1.4 and DECISIONS were read remotely because their local mirrors were stale. No AGENTS.md existed in the guarded tree.

- `beginLocationCopyEvent` retires authority and clears `latestLocation`/`lastEnvelope` before the external copy seam. `completeLocationCopyEvent` checks exact private ticket, event, full header, BOUND state and valid primary-route conversion. Failure leaves O absent. Nested event clears ticket; stale completion cannot publish; exact-ticket finally cannot erase newer O.
- The copy ticket is consumed before `onLocation` advances location/observation lineage. **Do not require that consumed ticket to remain live in a profile.** The resulting private current lease binds the accepted scalar O and full resulting lineage. ANY subsequent event retires it. A profile must inherit that private relation, not copy the old ticket or infer authority from its numeric fields.
- `issueLivePlanningInputLease` uses the same monitor, private exclusive attempt, two frozen reads, exact references/scalars and clock checks. Preflight uses one current frozen read against retained private authority, bracketed by clocks/ownership checks; it is not a new SDK atomic snapshot.
- O source/converted scalars, conversion policy, D projection/policy, config/options, clock epoch, creation/deadline and all lineage already exist. No missing immutable field or deadline identity requires a prior repair. The direct `onLocation` seam remains trusted completed-observation/test behavior, not a public route to manufacture a profile.
- Missing profile-to-owner handoff and issuance race control are intrinsic acceptance conditions of the selected new capability, not a separate prerequisite. Keep it inside the existing owner; do not add an unguarded intermediate DTO-to-authority conversion or second lock.
- O constructor behavior can be represented as an exact versioned recipe without asserting unobserved defaults or routeability. Later construction characterization can refine/reject that recipe before execution. No need to invent a start destinationType, link ID, heading, address or provider ID to implement profile ownership.

## 4. Pinned and rolling evidence; concrete O/D graph

Static-only inspection of the unchanged public [1.12.8-hotfix02 AAR](https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/com/kakaomobility/knsdk/knsdk_ui/1.12.8-hotfix02/knsdk_ui-1.12.8-hotfix02.aar): 31,732,161 bytes; SHA-256 `685b39530506e18a26679dc0263ea3b31682179906ea3ede8bb6968b26ea457f`; classes.jar SHA-256 `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6`. Both rechecked in this audit. No SDK class loaded or executed. The D-093 provenance's AAR hash contains a transcription error; use the verified hash here and in D-092, not that malformed hash. Its classes.jar hash and bounded test evidence are preserved.

Pinned public descriptors confirm KNBaseSDK factory `(KNPOI, KNPOI, List, String, Function2) -> void`; KNPOI coordinate constructor/default bridge, position/poiId/RPFlag/indoor getters, typed linkFilterType/destinationType getters/setters; and KNTrip start/goal/vias getters. The compiled scalar constructor also has indoor/link-filter parameters with Kotlin defaults; the existing D-093 six-source-argument call uses the pinned default bridge. Internal/mangled fields are not approved APIs for this work.

Rolling official references accessed 2026-09-23: [KNPOI](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html), [KNSDK](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html), [KNTrip](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html), [Android UI driving](https://developers.kakaomobility.com/guide/android-ui/driving), [Android release notes](https://developers.kakaomobility.com/guide/android/release.html). They support parameter names and general usage; they are not archived hotfix documentation. Factory-specific thread/lifetime searches supplied no applicable guarantee; unrelated search results were discarded. Inspected class metadata showed no applicable MainThread/WorkerThread/ThreadSafe contract. KNBaseSDK's separate `inUiThread` token is not a factory guarantee.

Freeze this **submission recipe**, not an assertion of SDK acceptance:

| Part | Recipe and required later evidence |
|---|---|
| O start | Fresh KNPOI using fixed non-authoritative `B_ORIGIN_DIAGNOSTIC`, exact D-094 converted Int x/y, null address, null poiId and null RPFlag constructor input; pinned default indoor/link-filter path, no start setters. Bind recipe `B_ORIGIN_CONSTRUCTOR_RECIPE_V1`. |
| O readback | Exact x/y and null poiId/address; expected RPFlag `"*"` is supported by D-093's pinned constructor test, not preserved source-O RPFlag. Characterize remaining constructor-default linkFilterType/destinationType/indoor projection before first call and compare that frozen projection later. Do not infer semantic meaning from enum names. |
| D goal | Fresh D-093 reconstruction: exact x/y, poiId state/value, exact supported VALUE RPFlag (including empty), typed linkFilterType/destinationType, indoor SDK_NULL only; fixed diagnostic name/null address. No active POI copy or private linkId access. |
| Vias | Profile explicitly represents zero submitted vias. At later invocation create one fresh private empty MutableList-compatible instance, never active vias or a shared mutable singleton. No null-as-empty substitution. |
| csId | Null; the fourth String is csId, not config. Do not fabricate transId or directly construct KNTrip to bypass the factory. |
| Config/options | Exact captured config, priority, avoidOptions and useMultiRoute bind provenance only; none is applied by these factory arguments. No setter is authorized. |

O is not D: it has position-copy mechanics, not an observed arrival-target RPFlag. Null RPFlag constructor input becoming `"*"` is known normalization behavior, not proof of origin direction/link/heading semantics. D-094 error bounds are numeric KATEC-domain bounds, not metres/accuracy. Additional offline constructor characterization belongs to concrete suitability review after the profile is frozen; it need not precede inert scalar capability tests. If that review requires changing the recipe, version it and invalidate old profiles; do not silently alter a live profile.

D's supported reconstruction round-trip does not establish factory acceptance of every ID/flag combination, hidden arrival/link equivalence or suitability of a particular active O/D payload. Later review must bind the actual admitted projection, recipe and supported-domain restrictions, reject missing/unsupported evidence, and define exactly what callback readback can claim. No route request is required merely to pre-prove factory acceptance. No current S, synthetic S approval or new provider acquisition is part of B suitability.

## 5. Exact private profile and preflight contract

Use a distinct internal scalar `BFactoryMechanicsInput` and opaque private capability; policy `B_FACTORY_MECHANICS_INPUT_V1`, scope `SDK_REQUEST_MECHANICS_B_FACTORY_ONLY`. These identifiers are fixed owner policy, not caller-selectable strings granting authority. The type represents input eligibility only; `planning_dispatch=false`, execution authority false, Fuel OFF.

Minimum immutable record: live policy/version and lease generation; SDK 1.12.8-hotfix02; exact source/converted/error O and D-094 policy; O constructor recipe/version; exact D supported projection and D-093 policy; explicit zero vias and csId-null policy; exact no-waypoint states/counts/provenance; full config/options and policy as unapplied provenance; process/launch/bound-guidance/observation/guidance/route/location/progress/lifecycle lineage; inherited clock epoch, original creation time, engineering budget and **unchanged deadline**. No S. No new TTL, grace or deadline extension. A-remain need not be duplicated into this factory profile; it stays non-arithmetic lease metadata. No SDK refs or owner tokens in the record.

Private relation: observer owner → exact current live lease/token/retained record → exact current profile token/retained record. Only that owner issues it after current live preflight, checking presented lease handle and record identity, never value equality alone. Keep SDK trip/route refs solely in the existing private lease. Public diagnostic DTO, copied record, Boolean, epoch, arbitrary coordinates or matching policy text cannot mint a capability. Test-injected reads remain internal fixtures; no arbitrary caller reader becomes production authority.

YES, profile needs its own private preflight. Under the same monitor, require exact profile handle/token/record and parent lease/record identity; no event processing or competing attempt; supported fixed policies; live preflight success including exact trip/raw singleton route, O/D/config/options/no-waypoint/lineage; unchanged inherited clock/deadline; and final same-profile/same-lease ownership before positive return. Detached `B_FACTORY_INPUT_VALID_DIAGNOSTIC_ONLY` output remains non-authoritative and must not say currently-owned after leaving the owner.

Issuance/preflight must have an exclusive private attempt before any clock/read/test seam. Reject reentry without superseding an outer attempt; explicit events still invalidate. After each external seam recheck attempt, parent lease, event and profile identities; publish only in the same guarded turn. Target catch/finally cleanup to the captured exact attempt/profile, never a replacement. Reuse live preflight checks without letting its return escape the owner as a permission token. No extra SDK object construction is needed by this profile layer.

Maintain at most one current profile. A valid explicit new profile issuance supersedes the old profile under its still-current parent lease; a new lease invalidates all prior profiles. A failed current issuance cannot resurrect the prior profile. Foreign/stale requests cannot erase the current profile. Opaque unique object identity plus existing nonwrapping lease generation suffices; no new numeric profile counter is required. If implementation nevertheless adds one, it must be owner-lifetime nonwrapping and tested at exhaustion.

ANY location (even equal stationary coordinates), route/check/unchanged/progress, lifecycle/stop/reset/new launch, exact input/reference mismatch, deadline/clock failure, counter exhaustion or parent supersession permanently invalidates profile eligibility. Wire retirement at the existing owner retirement paths; also check parent identity at every use. No refresh-in-place, O-only swap, delayed revival or automatic issuance. After an event, obtain a completely new lease and profile from a later admissible observation.

Full Fuel `PlanningRequestRecord.station` stays required; no CURRENT_LIVE enablement, D-097 admission, V, recommendation or fake coordinator start. The D-103/D-105 fake flow advances B→route→V and must not be attached. Future adapter may reuse its ownership principles, not its automatic flow.

## 6. Deferred real adapter, callbacks and maximum claim

Callback completion thread, KNTrip thread-affinity, lifetime after callback return and safety across a queue hop remain UNKNOWN. Guidance delegates and reverse-geocoding thread options do not resolve them. They do not block a scalar no-dispatch profile; they block an unreviewed real invocation/positive readback. Choosing main as app policy alone does not prove SDK safety.

Future adapter must choose and review an admissible execution/inspection context, construct independent O/D/list from immutable scalars **before final preflight**, then in one owner submission turn: final live/profile preflight → install exact private operation/once-only authority → last event/deadline check → synchronous invocation. No uncontrolled queue hop, suspension or external seam after final validation. Events during construction invalidate the candidate; no swapping in fresh O. Do not hold the owner while waiting/joining for async completion.

Do not capture a raw KNTrip and inspect it later across an unapproved thread hop. Unexpected callback context produces a typed scalar failure, with no positive getters/readback or queued raw object. Only after an admissible context is established may permitted fields be copied before callback return. A separately authorized thread/timing/presence characterization could later narrow evidence if needed; no such experiment is selected or authorized here. Observing one callback never proves arbitrary lifetime/thread safety.

Operation policy must correlate exact owner/lease/profile/run/side=B/operation/once-only token; stale and duplicate callbacks drop. Synchronous callback success is provisional until invocation returns normally; callback-then-throw fails only captured current operation. No retry, recursive successor, route or V transition. No raw KNTrip in public diagnostics.

| Nullable callback shape | Future adapter policy, not a claim all shapes occur |
|---|---|
| error=null, trip!=null | Candidate only, subject to authority/context/deadline/alias/readback checks |
| error!=null, trip=null | Failure |
| both non-null | Failure unless separately documented otherwise; no partial success |
| both null | Malformed failure |

Pinned KNTrip start/goal/vias getters support a future comparison in an approved context: exact O x/y plus frozen constructor projection; exact supported D fields/read states; readable **non-null empty** vias. Null result after empty submission is mismatch/UNKNOWN until separately evidenced; active-trip null-vias tolerance is not factory-output permission. Missing/read-error fields block the full positive label.

Maximum conditional success: `B_FACTORY_DISTINCT_TRIP_AND_INPUT_READBACK_DIAGNOSTIC_ONLY`, requiring `returned B !== exact bound active trip`, current authority and complete supported readback. Reject observed returned POI/position/list alias to active objects where safely observable; never mutate active objects to test aliasing. Hidden graph independence remains UNKNOWN. If only top-level identity is readable, report that narrower observation and withhold the full label. No route-planned, config-applied, same-context, detour, active-baseline, recommendation or Fuel-ready claim.

## 7. Later authorization, provenance and physical boundary

Exact B-only call authorization follows profile tests, concrete input review and actual disabled adapter review/implementation. It must bind profile/live policy versions, construction/readback and callback policy, exact source commit, executable build/signing/installed hash/version, initialized SDK/environment, deadline/session condition and disposition of unknown cost/quota/network behavior. Proposed ceiling: one app-level makeTripWithStart invocation total, no automatic retry. This is not evidence of one network request or a monetary cap.

Prohibited in that future factory-only scope: V, routeConfig/useMultiRoute setters, routeWithPriority, provider/search/Opinet, direct KNTrip bypass, guidance/waypoint mutation, Fuel. No authority is granted by this audit or a future profile-valid status.

Artifact quota restoration is **not** needed before the next profile slice. Before real device execution, an approved provenance path must establish exact source/build/signing/installed hash/version. GitHub artifact upload itself is optional if another approved path supplies that evidence; the failed D-109 upload does not. No storage changes, deletions, purchase or upload-only reruns are selected.

Minimum physical test for selected profile slice: **none**. Source/profile tests cannot become device SDK evidence. Eventual separately authorized execution would use the established stationary ordinary no-waypoint Android session and exact valid lease/profile, accepting conservative invalidation without retry. It is not scheduled here.

Fresh B remains distinct from current active remaining path A. A-remain remains `SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY / A_UNCOMPARABLE_TO_FRESH_PLANS`; no arithmetic or numeric B/V. Shared traffic/data revision, map/engine revision, departure epoch, effective options and directional origin remain unestablished. Heading/time/accuracy UNKNOWN; null vias/passedVias globally UNKNOWN outside bounded explicit-empty continuity. Local generations/brackets do not prove SDK atomicity.

## 8. Required decision table

| Question | YES/NO |
|---|---|
| Current provider-native S required before next slice? | NO |
| Routeable synthetic S required before next slice? | NO |
| S-free private B-only profile required before first factory call? | YES |
| Is B-only profile the earliest remaining dependency? | YES |
| O/D input-suitability evidence required before first factory call? | YES |
| Can O/D suitability wait until profile is frozen? | YES |
| Real SDK adapter required before first factory call? | YES |
| Can real adapter work wait until profile is frozen? | YES |
| Callback thread/object-lifetime boundary resolved? | NO |
| Does callback uncertainty block next slice? | NO |
| Explicit B-only SDK call authorization required before first call? | YES |
| Does call authorization need to precede next slice? | NO |
| Artifact quota must be fixed before next slice? | NO |
| Physical evidence required before next slice? | NO |
| Real SDK execution required next slice? | NO |

## 9. Exact minimum next implementation and evidence

Implement only §5 private scalar B-only profile/handle, same-owner issuance/preflight/retirement and focused offline tests. Freeze §4 recipe constants as scalar policy; do not add an O constructor adapter or real SDK executor. Existing D/O/config validators used by live preflight remain unchanged. Source scope: observer owner and a small internal action-layer profile type if useful, focused tests, necessary provenance/status/contract/handoff documentation. No MainActivity/UI or automatic issuer, backend, full-request schema/policy weakening, fake/live connection, S work, SDK factory/setter/route/provider calls, version change, local APK/install/physical/AWS/secrets/quota/Drive Awareness/voice/learning work.

| Minimum future test group | Acceptance condition |
|---|---|
| Positive | Exact current simulated D-109/D-107 private lease + exact retained record issues/preflights one S-free scalar profile under same owner; no SDK refs |
| Identity / scope | Foreign/fabricated/stale handle, equal copied/tampered lease or profile, arbitrary policy/coordinates/DTO cannot mint authority; full station-required DEFAULT/CURRENT_LIVE rejection preserved |
| Inputs / recipe | Exact O/D/config/priority/avoid/useMultiRoute/policy/SDK/lineage/no-waypoint binding; zero submitted vias and null csId; null↔empty source stop transition rejected; provenance never claims applied options |
| Events | ANY identical/new/failed/nested location, unchanged route check, route/progress/lifecycle/stop/reset/new launch permanently invalidate; later new lease/profile only; no O swap or old revival |
| Races / failure | Reentry at clock/read seams rejects; event during issuance/preflight prevents publication; deterministic supersession; stale catch/finally cannot target replacement; no second owner/lock |
| Time / exhaustion | Same inherited deadline/budget/epoch, before/exact/after deadline, rollback/epoch change, no TTL extension; existing counter exhaustion; any newly introduced counter cannot wrap |
| Output / isolation | Sanitized diagnostics omit coordinates/IDs/refs/tokens/raw exceptions and detached current-authority claims; no S/V/fake auto-run/setter/route/provider/guidance/Fuel dispatch |
| Regression / CI | Preserve all 193 relevant existing cases and report actual new totals; distinguish model/unit/compile/upload/overall CI outcomes; no predicted PASS count or quota remediation |

Tests are future requirements, **NOT RUN** in this audit. No physical evidence or real SDK execution is required by this slice.

## 10. Documentation scope and remaining OPEN

Changed only this audit, CURRENT_HANDOFF, TEST_STATUS and FUEL_DETOUR_CONTRACT. No new general product policy requires ASRA_DECISIONS changes: this specializes D-108's already proposed B-only boundary. MASTER/PHASE v1.4, Learning/Data Flywheel and Drive Awareness remain unchanged; Drive Awareness PLANNED / INACTIVE.

After future profile PASS, actual O/D constructor/readback suitability, real adapter/context/lifetime and operation authority, exact call authorization/executable provenance, real factory evidence, later config/route/V/S and context/physical/production qualification remain OPEN. No bounded prior PASS is reopened.

**G6-ACTIVE=OPEN. G6-EXEC=OPEN. planning_dispatch=false. Fuel waypoint mutation=OFF. Fuel execution=OFF. SAME_CONTEXT_UNPROVEN. atomicity=UNPROVEN.** Stop after documentation commit and remote-main verification; CURRENT_HANDOFF owns exactly one active successor.
