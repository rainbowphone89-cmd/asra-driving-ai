# Phase 5 G6 — D-108 post-D-107 next-slice design / evidence audit

Date: 2026-09-23. Guarded remote main: `72dbc132eb97e92f1c156e05e05015af8fda4dce`. D-107 implementation: `3a4f547ca472e91e5bd8cd582f04ace2ca1041fe`. Version 0.5.21/code50. **AUDIT / DOCUMENTATION COMPLETE; implementation, tests and SDK execution NOT RUN.**

## 1. Verdict — one smaller prerequisite

Select **G: location-event origin retirement and guarded repopulation, with zero planning dispatch**. The earliest blocker is a concrete untested distinction between retiring an OLD lease and preventing a NEW lease from using pre-event O after location copying fails. B-only profile work must consume trustworthy current O, so it follows this smaller repair.

This does not withdraw D-107's **SOURCE / TEST / CI UNIT+COMPILE PASS bounded**, its 16 focused / 182 combined historical PASS, or old-lease permanent invalidation. It identifies a fresh-admission case outside those assertions. No new test failure or physical failure is claimed. The source counterexample and exact successor are in §§3 and 10.

S is irrelevant to the first B-only factory input. An explicit private S-free profile remains necessary before that call, but is not the earliest dependency found. No full Fuel request becomes S-optional. No real call, fixture approval, artifact remediation or physical task is selected.

## 2. Evidence reconciliation and remaining predicate matrix

| Evidence / predicate | Bounded result and limit |
|---|---|
| D-079 / D-083 / D-084 / D-088 | Preserve prior bounded physical PASS. D-088 sticky continuity loss is app-local evidence, not durable SDK session identity. |
| D-093 D / D-094 O / D-095 config | Supported reconstruction / representation / configuration mechanics PASS; not factory suitability, routeability or hidden arrival equivalence. |
| D-097 S | Offline scoped admission PASS; toy fixture remains unapproved for SDK calls and is not current S. |
| D-101 | Offline exact attempt/request/lease authority and deadline PASS; DEFAULT/CURRENT_LIVE full request still rejects. |
| D-103 / D-105 | Fake async protocol and one owner-lifetime component PASS; no real adapter, callback object or live B request. |
| D-106 | Required live authority before real planning, including origin invalidation/repopulation and event-before-copy handling. |
| D-107 | Private live lease, exact trip/raw singleton route, issuance A/B binding, D/O/config/options/stops, deadlines/counters and tested invalidations PASS bounded. Preflight reads current SDK observation once and compares against retained authority; do not describe it as a new SDK atomic snapshot or an additional two-read preflight. |
| Old lease after failed location copy | Tested rejected; no revival. |
| Fresh issuance after failed location copy | **OPEN — earliest blocker:** cached pre-event location survives the catch path; §3. |
| Explicit B-only profile | Missing. D-107 record lacks B input-purpose/csId/vias submission policy and execution authority. Full PlanningRequestRecord requires S. |
| Actual O/D submission suitability | Active-session origin is useful candidate provenance; complete concrete input review/readback remains required before execution. Runtime acceptance remains unproved. |
| Real adapter / callback context / lifetime | Missing / UNKNOWN; fake executor cannot stand in for it. |
| Exact call authorization | Missing; this audit grants none. |
| Artifact archival | D-107 upload failed due quota; no archived D-107 APK claimed. Does not block the selected source/test repair. |
| Physical live lease or factory behavior | NOT RUN; later evidence only. |
| Same context / SDK atomicity | SAME_CONTEXT_UNPROVEN / atomicity=UNPROVEN. |

Historical suites: D-107 16; D-105/D-103 35; D-101 29; D-093 16; D-094 15; D-095 26; D-097 24; observer 21 = **182 PASS / 0 FAIL**. They were reviewed, not rerun.

CI [35796814681](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35796814681), job `106977907099`, was rechecked directly. Logs identify the exact D-107 implementation SHA. Model contracts, Android unit contracts and debug APK compilation succeeded. Upload debug APK failed with artifact-storage-quota exhaustion. **Workflow overall: FAILURE due upload step.** Never summarize this as CI SUCCESS or a source/test/compile failure. No rerun, deletion, storage purchase or settings change occurred.

## 3. Earliest blocker: old lease retirement does not retire O as a new input

Source at the guarded SHA: [ActiveGuidanceSnapshot.kt](https://github.com/rainbowphone89-cmd/asra-driving-ai/blob/72dbc132eb97e92f1c156e05e05015af8fda4dce/app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/ActiveGuidanceSnapshot.kt), functions `beginLiveEvent`, `locationEvent`, `onLocation`, `freezeLive`, `validateLive`; [focused test](https://github.com/rainbowphone89-cmd/asra-driving-ai/blob/72dbc132eb97e92f1c156e05e05015af8fda4dce/app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LivePlanningInputLeaseTest.kt), `locationCopyFailureStillForwardsOnceAndNeverRestoresOldLease`.

Static trace, NOT executed in this audit:

1. Matching launch/start plus a valid location has populated `latestLocation=O0`. Other D-107 inputs are supported and stable.
2. `locationEvent` calls `beginLiveEvent` before copying. This retires the current lease/attempt, advances event/observation authority and enters event processing, but does not clear `latestLocation`.
3. `copyObservation()` throws an operational Exception. Evaluation never reaches `onLocation`; the bridge catches it, forwards once, and closes event processing in finally.
4. The old handle rejects as D-107 tested. However, `latestLocation` is still O0 and launch/start binding remains BOUND.
5. A later explicit `issueLivePlanningInputLease` with unchanged supported SDK reads can pass: both `freezeLive` calls take O0 from the cache with the NEW observation generation. `validateLive` checks coordinate admission, not whether a successful post-event location copy supplied those coordinates. Preflight can then match that new record.

The test asserts forwarding once, gate closed and rejection of the OLD handle only. It does not attempt a NEW issuance after the failed copy. MainActivity normally maps individual getter failures into read states, which may already block coordinate admission; this does not eliminate the bridge's explicit throwing-copy path or prove recovery safe. This is a source-level failure-mode gap, not a claim that a physical SDK getter has thrown.

One related ordering obligation belongs to the same O-repopulation repair: copying happens outside a single continuous owner turn. An outer copy that completes after a nested/later invalidating event must not overwrite that event's missing/new O. Merely clearing O at entry without correlating the eventual copy is insufficient. Use an owner-issued location-copy ticket bound to the existing event/lineage sequence, not a second lock or caller sequence. This is not a redesign of all live ownership.

The selected invariant is: **after ANY location event begins, pre-event O is unavailable to new admission; only a successfully copied observation still belonging to the current event/lineage may repopulate O.** Old leases remain permanently dead even when equal coordinates later return. This specializes D-106's existing freshness/repopulation requirement; it grants no new planning policy.

## 4. Ordered dependency chain and candidate decision

1. **Selected only:** §10 location-event O retirement/repopulation and focused no-dispatch regressions.
2. Reassess then establish a private S-free B-only mechanics input profile, including its O-constructor projection and offline bindings.
3. Review the actual live O/D graph and real factory adapter/context/lifetime boundary against that concrete profile. No S review for a B-only submission.
4. Freeze exact method/budget/environment/artifact/callback/cost authorization against reviewable implementation and evidence.
5. Only after those gates, separately authorize one bounded B factory characterization; setters and routing remain later.
6. Separate own-trip config/readback, route mechanics, V/S and interpretation/physical/production qualification remain later claim-specific work.

Only item 1 is NEXT EXACT TASK; items 2–6 are dependency ordering, not bundled or authorized work. The adapter must be concrete enough for authorization review before the authorization can become executable. A paper authorization cannot repair an absent input or callback boundary.

| Candidate | Decision |
|---|---|
| S-free profile | Required before first B call, after selected repair. |
| O/D suitability | Required for the actual submitted graph; candidate provenance already exists, not a new provider/route search task. |
| Adapter/main-thread/lifetime | Required before real execution; insufficiently resolved, not needed for the selected repair. |
| Exact call authorization | Required after concrete input/adapter review; no call granted now. |
| S fixture/current S | Later V/current-station obligations, not B factory prerequisites. |
| Upload quota | Later artifact availability issue, not a logical source/profile blocker. |
| Smaller prerequisite | **SELECTED: §3 cached-origin recovery gap.** |

## 5. B-only profile — necessary later, not a full Fuel request

Choose a narrower private `BFactoryMechanicsInput`, not optional S on `PlanningRequestRecord`. A distinct proposed profile policy is `B_FACTORY_MECHANICS_INPUT_V1`, scope `SDK_REQUEST_MECHANICS_B_FACTORY_ONLY`, with `S_REQUIRED=false`. These are design identifiers, not implemented or caller-selectable promotion tokens. They are distinct from `D101_REQUEST_BOUNDARY_V2`, D-097 admission and `D107_LIVE_INPUT_LEASE_V1`.

The live observer owner must issue it only from the exact current private lease handle AND retained record identity, under the same guard. Bind lease generation/policy, copied source/converted O and conversion policy, exact admitted D projection/reconstruction policy, explicit zero vias, `csId=null`, full config/priority/avoid/useMultiRoute provenance, SDK version, all lineage/no-waypoint facts and the unchanged finite lease deadline. Never extend the deadline. A scalar record, equal copy, status string, public epoch or caller policy cannot mint authority. No live SDK reader supplied by an arbitrary profile caller may substitute for the trusted production adapter.

The profile authorizes INPUT PREPARATION ONLY. It neither admits CURRENT_LIVE full Fuel requests nor satisfies S, starts the existing fake pair, creates V, grants a setter/route call, recommends, or enables Fuel. The existing fake state machine automatically advances from B creation toward routing/V and therefore must not be invoked as the B-only execution path. Later real integration reuses D-103 authority semantics, not that unmodified automatic sequence.

Later profile tests would cover exact owner/lease/record, no S, exact O/D/config/options, explicit empty vias/null csId, tamper/foreign/stale/invalidated/superseded/deadline rejection, all zero-dispatch flags and unchanged full-request rejection. They are NOT the selected implementation/tests; §10 is.

## 6. O/D suitability and possible independent B input graph

Already-active primary-route O and active final D are better grounded candidates than arbitrary toy points: no fabricated POI ID or synthetic S is necessary. This is an inference from their provenance, not proof of routability after conversion/reconstruction. No actual D-107 physical lease payload was captured here. Suitability review before the first call must bind the concrete payload/profile and reject unreadable/unsupported facts; it need not pre-prove successful routing through a separate route request. Factory acceptance is itself future characterization evidence, and cannot prove routing.

Supported candidate graph, conditional on that review:

| Part | Exact construction / limit |
|---|---|
| B.start | New KNPOI and new position from the exact D-094 Int O; fixed diagnostic name, null address/poiId, SDK constructor default RPFlag path. Record/read back the actual constructor projection; D-093 already shows null RPFlag input yields `"*"`, not null. Do not represent O as a copied POI with a preserved null flag. |
| B.goal | New D-093 reconstruction from exact copied x/y, poiId state/value, RPFlag, typed linkFilterType/destinationType and indoor SDK_NULL. No active KNPOI reuse, copy constructor, JSON/Parcel, reflection or mangled linkId access. |
| B.vias | Scalar profile is immutable zero vias. SDK signature requires a MutableList-compatible argument: create a fresh private empty list for this invocation. Do not assume a shared Kotlin empty singleton is independently owned or mutable. Never mutate it after handoff. |
| B.csId | Null. Argument four is csId, never config. No transId is required from the caller to makeTripWithStart. Do not use direct KNTrip construction to invent one. |
| Options | Bind as requested provenance only. Factory parameters do not apply the captured config/priority/avoid/useMultiRoute. No setters in this first-call scope. |

The [official Android driving guide](https://developers.kakaomobility.com/guide/android-ui/driving) shows coordinate-based KNPOI start/goal construction with optional address. The [KNPOI reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNPOI.html) exposes the name/x/y constructor with nullable address/ID/RPFlag. This supports a coordinate-only start candidate without inventing a provider ID. It does not define heading, carriageway, measurement time or accuracy for that start.

Do not set destinationType to Origin merely because the enum exists or its name sounds suitable. Freeze/read back the supported constructor behavior in the later profile evidence; no undocumented interpretation of default destination/link fields. O has position-copy semantics only. No synthetic name/address becomes route identity.

D-093 proves exact supported constructor/getter round-trip, including distinct null/empty/nonempty poiId and exact empty/nonempty RPFlag; source RPFlag null rejects. Indoor-present/unreadable extensions reject; typed enum mapping has no fallback. Those mechanics are necessary but not a guarantee that every such ID/flag combination is factory-suitable. Faithfully copied active D can be submitted only under a reviewed supported-projection characterization claim. Hidden arrival/link equivalence remains UNKNOWN; pinned mangled linkId methods do not license reproducing hidden state. No stronger arrival-target preservation or active-navigation-only semantic equivalence is claimed from construction or future factory readback.

New input objects must share no mutable POI/position/list with active guidance or a future V graph. Future V separately reconstructs O/D and admits S. S has **no relevance to the first B-only factory call** and remains unapproved/deferred.

## 7. Factory signature, readback and maximum positive claim

The [KNSDK reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNSDK.html) and pinned `KNBaseSDK` surface agree: start KNPOI, goal KNPOI, nullable vias list, nullable String **csId**, completion `(KNError?, KNTrip?) -> Unit`. No main-thread/completion-thread promise or exclusive error/trip combination is established there. Nullability alone permits representing all four combinations; it does not prove the SDK produces each.

| Callback shape | Future fail-closed action |
|---|---|
| error absent, trip present | Candidate only; exact authority/deadline/context/alias/input checks still required. |
| error present, trip absent | Fail current operation. |
| both present | Fail current operation; never accept partial success. |
| both absent | Fail malformed completion. |

The [KNTrip reference](https://developers.kakaomobility.com/reference/android-ref-kotlin/class-KNTrip.html) and pinned getters expose start, goal and vias. Within an approved callback inspection context, verify exact converted Int O plus the frozen start projection, exact supported D fields/read states, and a readable non-null empty vias list. If SDK normalizes empty vias to null, record mismatch/UNKNOWN; no implicit null-as-empty promotion. Stop after correlated factory return and this readback. No routeConfig/useMultiRoute setter or routeWithPriority is required for that limited observation.

Require exact `returnedTrip !== boundActiveTrip` while the live lease is still current. This proves only distinct top-level trip identity. It does not prove deep SDK graph independence. Caller-created input independence is a precondition; accessible returned POI/position/list aliases must be rejected where checked, and unobservable internal sharing remains UNKNOWN. No mutation-based alias test on active objects. The maximum suggested label is `B_FACTORY_DISTINCT_TRIP_AND_INPUT_READBACK_DIAGNOSTIC_ONLY`, not an unqualified independent-graph claim. It proves no route, applied config, baseline equivalence, same context, detour, recommendation or Fuel execution.

## 8. Real adapter, submission turn and transient callback objects

Invocation context, factory completion thread and KNTrip thread-affinity/lifetime remain **UNKNOWN** in inspected public/pinned evidence. Android factory/KNTrip references, driving guide and Android release notes were checked, including factory-specific thread searches. Guidance-delegate guarantees, reverse-geocoding's separate `inUiThread` option and existing MainActivity background-thread usage are not factory guarantees. Absence of a documented requirement is not proof of unrestricted threading.

Later choose an explicit application execution context (main is a possible conservative app policy, not an SDK requirement established here). The real adapter must be reviewed/implemented with no invocation capability enabled before authorization. It needs a private owner port to the live lease; MainActivity must not become a second authority owner. No raw SDK object may be published or queued for later inspection merely because a closure retains its JVM reference.

Freeze this ordering constraint for that later design:

1. Arrive on the approved execution context; obtain exact immutable profile scalars and construct independent O/D/list objects privately. Constructor/readback failure abandons the candidate.
2. After construction, enter the shared owner submission turn and perform FINAL live lease/profile/deadline preflight. Construction precedes this final preflight so intervening location/route/lifecycle events reject the whole candidate. Do not refresh only O or extend authority.
3. Install the exact private D-103-style run/side=B/operation=TRIP_CREATE/nonce/once-only slot and invocation state; make a last exact owner/event/deadline check, then invoke the single approved factory call synchronously in that turn. No queue hop, suspension, logging callback, user seam or additional object construction after final validation. Never hold the owner while joining another thread or waiting for async completion.
4. Reconcile normal return versus invocation exception. A synchronous callback is provisional; callback-then-throw discards provisional success and fails only the captured still-current operation. No retry or next route/V stage.

The precise final preflight-to-call boundary and production read adapter still require implementation review; a returned `VALID_DIAGNOSTIC_ONLY` DTO is not itself a dispatch capability.

**Callback policy:** do not choose raw-reference queue-and-revalidate (that cannot establish object stability). Allow a later characterization to observe callback thread/timing and null/reference facts within the callback, without reading SDK getters on an unapproved context. A callback on an unexpected thread fails eligibility and queues only a scalar failure through the exact once-only operation capability; no KNTrip capture across the hop. Immediate supported-field inspection is permissible only after the adapter review defines an admissible callback context. If that cannot be established, no positive input-readback/independence claim is available; a separately authorized thread/presence-only characterization may be considered then. No such experiment is authorized now. Merely observing one callback does not prove lifetime on arbitrary future threads/hops.

When inspection is admissible, copy permitted scalar facts before callback return, validate exact current live lease and operation under the owner, and retain only a provisional scalar envelope. Preserve D-103 semantics: exact lease/profile/run/side/operation/nonce, once-only reservation, targeted stale/duplicate drop, finite deadline, live invalidation, nonrecursive reconciliation, callback-then-throw failure, no revival. Do not create a competing callback protocol or feed real objects into the fake executor. Same-thread reentry must obey the issuing gate; cross-thread handling must not deadlock the submission owner. Unknown safe handling blocks positive characterization until resolved, not the selected no-dispatch repair.

## 9. Authorization, artifact, environment and interpretation boundaries

A later explicit `SDK_REQUEST_MECHANICS_B_FACTORY_ONLY` authorization must bind the exact live lease policy, B profile version, approved graph-construction policy, adapter/callback policy, tested source/artifact, initialized pinned SDK and environment. Proposed maximum is **one app-level makeTripWithStart invocation total**, no automatic retry, no V, no routeConfig/useMultiRoute setter, no routeWithPriority, no direct KNTrip factory bypass, no search/provider/Opinet and no active guidance/waypoint mutation. Fuel stays OFF. It must include deadline/session conditions and failure/cost disposition. This audit is not that authorization.

Existing Cost Ledger §2 leaves embedded SDK request metering/entitlement and internal requests/retries unresolved. Separate factory cost, quota consumption, network behavior and method-specific terms are not established by available project evidence; UNKNOWN, not free/offline/one network request. A future authorization can explicitly accept this uncertainty for one app invocation under a reviewed account/environment/cost boundary; a fixed invocation count alone cannot prove a monetary cap or legal entitlement. No vendor contact, billing action or current-price claim is made here.

The intended later experiment remains tied to actual live O/D, not an offline synthetic substitute. A local JVM unit harness can test admission and adapter control flow but cannot supply an initialized active guidance session. The smallest intended real environment is a debug Android runtime with supported initialized pinned KNSDK, a stationary ordinary no-waypoint session, exact valid lease and explicit one-shot activation. A physical device is the established project environment; no device work is scheduled now. SDK method-execution evidence and observed physical continuity/behavior must be recorded separately even if the eventual single session supplies both. Any location event, even stationary/equal, invalidates permanently; conservative invalidation/timeout is acceptable and authorizes no retry.

D-107 unit/compile PASS stands without a successful upload. GitHub artifact quota is not a prerequisite to docs or no-dispatch source/tests, and that storage service need not be the only possible future provenance channel. Before a device call, an exact executable linked to reviewed source/build/signing/environment and verified installed hash/version must be available through an approved provenance path. Present failed upload supplies no such archived APK. If the future path relies on Actions upload, it must be restored then with separate authorization; no deletion/settings/storage/rerun work now.

Fresh B remains a separate O→D calculation candidate, never active remaining path A. A-remain is `SDK_REPORTED_ACTIVE_REMAINING_DIAGNOSTIC_ONLY / A_UNCOMPARABLE_TO_FRESH_PLANS`; no arithmetic. No numeric B/V. Traffic model/data revision, map/routing-engine revision, departure epoch, effective server options and directional origin remain unestablished. Constructor/full config capture and stable owner brackets cannot supply these. SAME_CONTEXT_UNPROVEN and atomicity=UNPROVEN remain; heading/time/accuracy UNKNOWN. Null vias/passedVias remain globally UNKNOWN outside the existing narrow explicit-empty continuous-binding predicate.

## 10. Exact minimum selected implementation and tests

Implement only **location-event O retirement and guarded repopulation** in the existing observer/bridge. No B profile, full-request change, real adapter, UI/automatic issuer or planning call.

- At location-event entry under the existing observer monitor, retire lease/attempt, enter processing and clear cached primary-route observation/envelope BEFORE any copy/getter/forward seam. O must remain unavailable after copy failure.
- Give the copy an internal owner-issued event/lineage ticket using existing nonwrapping authority. Publish copied location only if that ticket still owns the current event/lineage and the relevant continuity. A nested/later location, route/progress, lifecycle, stop/reset or new launch must prevent an older copy from restoring O. A stale completion/failure/finally must not clear a newer successfully copied O or its later lease. No second lock, caller-generated authority, clock grace or SDK identity inference.
- Preserve the event-processing gate across copy and forwarding, nested-event retirement, normal forwarding exactly once and finally cleanup. Forwarding failure cannot revive old authority. Valid new copied coordinates may allow a later explicit NEW lease only; no old lease revival, no automatic issuance.
- Preserve direct observer-update test behavior where it represents a completed valid observation, typed read-state rejection and all existing supported D/O/config/no-waypoint policies. Do not fabricate heading, time or accuracy. MainActivity remains a forwarding/read adapter; change it only if strictly required by this location-copy seam.

| Minimum future test group | Required observation |
|---|---|
| Failed copy after valid O | Old preflight rejects AND a NEW issuance after event completion rejects without a new successful location observation; no stale O record returned. |
| Failure without old lease | Cached O alone cannot become a newly issued lease after copy failure. Test both normal forwarding and forwarding Exception. |
| During event | Reentrant issue/preflight from copy and forward reject; forwarding once and gate cleanup remain correct. |
| Recovery | Later successful current-event location copy permits a NEW explicit lease with correct O/lineage; old handle still rejects even for equal coordinates. |
| Nested / delayed copy | Deterministic nested and latch-controlled delayed outer copy with newer location or route/progress/lifecycle/new launch; stale copy cannot overwrite newer O or restore missing O. No sleep-based probabilistic test. |
| Stale failure cleanup | Older copy failure/completion cannot retire or overwrite a newer accepted observation/lease. |
| Boundary regression | Existing deadlines, counter exhaustion, singleton refs, stop states, continuity, full DEFAULT/CURRENT_LIVE rejection and no fake/live linkage remain. Preserve all 182 prior cases and report actual totals. |
| Static/CI | Zero added factory/setter/route/provider/guidance/Fuel dispatch. Report unit/compile and artifact-upload conclusions separately; no quota remediation. |

Only observer/bridge location handling, necessary focused tests and provenance/status/handoff documentation belong to this future slice. No unrelated general lease hardening bundle, backend, version change, SDK upgrade, local APK, install, physical test, AWS/secrets, fixture approval, current S or Fuel work. Minimum future physical test for this selected slice: **none**. Report actual test evidence; no predicted PASS count.

## 11. Required decision table

| Question | YES / NO |
|---|---|
| Current provider-native S required before next slice? | NO |
| Routeable synthetic S fixture required before next slice? | NO |
| S-free B-only profile required before first factory call? | YES |
| O/D input-suitability evidence required before first factory call? | YES — concrete supported-input review, not prior routing success |
| Real SDK adapter required before first factory call? | YES |
| Callback thread/object-lifetime boundary resolved already? | NO |
| Explicit B-only SDK call authorization required before first factory call? | YES |
| Artifact upload quota must be fixed before next slice? | NO |
| Physical evidence required before next slice? | NO |
| Real SDK execution required next slice? | NO |

## 12. Evidence inventory, documentation scope and remaining OPEN

MASTER/PHASE v1.4 and CURRENT_HANDOFF read first after direct SHA guard; D-107 provenance/source/tests/MainActivity/observer, CI, D-106 §§2–9, D-105/D-103/D-101, request/fake-coordinator source, contract/decisions/status and pinned/public evidence reviewed. Relevant local source/test/provenance/handoff/status/contract blobs were checked against the guarded remote tree and matched. No AGENTS.md was present in that tree. MASTER/PHASE and decisions were read directly from the guarded remote revision.

Pinned classes.jar SHA-256 rechecked: `c3392ca5b7d0c5bdec284818c43f612fa5d70e95fe590429fb49fffbd916e2e6` for KNSDK 1.12.8-hotfix02. Static class-file descriptor inspection confirmed KNBaseSDK factory, KNPOI public constructor/projection setters, KNTrip start/goal/vias/config/useMultiRoute getters and route signature. No SDK class or method was executed. Public pages linked in §§6–8 plus [Android release notes](https://developers.kakaomobility.com/guide/android/release.html) were accessed 2026-09-23; they are rolling documentation, not asserted hotfix archives. One Android tutorial URL failed retrieval and supplies no evidence. Pinned signatures and existing bounded constructor tests supply version-specific support; signatures do not establish network behavior, thread guarantees or runtime success.

Changed documentation only: this audit, CURRENT_HANDOFF, TEST_STATUS and FUEL_DETOUR_CONTRACT. No new general product policy requires a DECISIONS change; §10 enforces the existing origin-invalidation rule. MASTER v1.4, PHASE PLAN v1.4 and ASRA_LEARNING_DATA_FLYWHEEL are unchanged. No implementation, test run, local build/APK, install, physical experiment, provider/SDK execution, secrets, AWS or artifact settings action occurred.

After future §10 PASS: B-only profile, concrete O/D suitability, production adapter/dispatch authority, callback context/lifetime, exact call authorization/executable provenance and real factory evidence remain OPEN. Config application/routing, V and S, same-context/numeric/physical/production qualification remain later. Existing 182 PASS is historical evidence, not an exhaustive proof of untested recovery paths.

**G6-ACTIVE=OPEN. G6-EXEC=OPEN. planning_dispatch=false. Fuel waypoint mutation=OFF. Fuel execution=OFF. SAME_CONTEXT_UNPROVEN. atomicity=UNPROVEN.** CURRENT_HANDOFF owns exactly one active successor. Stop after documentation commit and remote-main verification.
