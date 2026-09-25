# D-166 — Production guidance clean-baseline / all start-entry mediation placement audit

Date: 2026-09-26 KST. Model/task policy: GPT-6 Astra / Medium, audit/documentation only.

## Verdict and evidence boundary

**B — ONE CONCRETE PLACEMENT PREREQUISITE REMAINS: the immutable delegate-epoch proxy / callback-ingress ownership contract.** Its entry, first-start association, forwarding and partial-install retirement rules must be specified together before production clean issuance can be enabled. This is a placement blocker, **not a new D164 transition-core defect**. Merely assigning a future proxy a position between seal and ENTER does not supply these rules.

Remote main was checked before modification and matched **e47d952713b28a26251af7ac97a866e7fd907830**. All source anchors below refer to that immutable revision. The required plans, current handoff, D165/D164/D163/D162/D161/D156/D155 evidence, four cores, MainActivity, KNApplication, manifest, observation, B files and status/decision documents were read in the requested order. A fresh inventory then covered all 33 main Kotlin files. No app Java, Dart, JS/TS or native C/C++ source appears in this tree. Historical tests/CI are preserved evidence; no test/build/CI, SDK/provider, device or proprietary-bytecode execution was performed for D166.

Evidence labels: **S** = current repository source; **H** = inherited pinned audit/provenance evidence, not independently re-executed here; **P** = selected future placement requirement, not current enforcement. Source shorthand under app/android/app/src/main/kotlin/com/rainbowphone89/asra/: **M** MainActivity.kt; **A** KNApplication.kt; **O** action/ActiveGuidanceSnapshot.kt; **C** action/LegacyGuidanceOwnership.kt; **Hst** action/LegacyHostGeneration.kt; **T** action/LegacyTerminalSettlementAdapter.kt; **Pco** action/AppWideFactoryAdmission.kt. Manifest means app/android/app/src/main/AndroidManifest.xml. Line anchors aid review; named functions are authoritative.

## 1. Bootstrap, clean authority and rollout

**Earliest truthful ASRA-controlled point: KNApplication.onCreate immediately after super.onCreate and before KNSDK.install.** A9–10 currently proceeds directly from super to install. Manifest selects .KNApplication, declares one .MainActivity launcher and no separate app process. Current product starts/delegate assignments occur only in later MainActivity route UI delivery. No source path installs an app guidance delegate or starts guidance before Application startup. This is an application-source/manifest conclusion, not a claim about a merged dependency manifest, vendor internals or every possible Android initializer.

Choose issuance **before install**, once, on the exact canonical realm. Install is not a guidance-start expression and its successful return is unnecessary evidence for app clean ownership. CLEAN asserts only that this freshly bootstrapped ASRA process had no earlier app guidance attempt/owner. It asserts neither SDK idle, successful installation/initialization, network idle, drain, coordinator quiescence nor B readiness. A process may be FREE while no SDK lineage or view yet exists; prepare still cannot proceed without those later identities.

Current C245–252 has one lazy production singleton permanently UNKNOWN_BASELINE; no production promotion exists. A **new one-shot bootstrap API/support seam is necessary later**, but no D166 source change is made. Select a one-time UNKNOWN-to-FREE transition on this same canonical singleton, not a replacement instance or reusable clean constructor. Its only trusted product entry must be the Application startup sequence above. Close the issuance window after that sequence, including failure; no late retry, Activity issuance, reinit issuance, consumed reset or second same-process realm. Any unmediated/earlier attempt invalidates issuance and must leave admission closed.

The authority is the closed, audited startup call graph plus complete start/delegate mediation. A Boolean, UUID, timestamp or counter cannot certify it. Under the accepted same-module trusted integration scope, a separately general-purpose capability subsystem is **not necessary**: a narrowly encapsulated startup-only entry with one-shot state and enforced call-site restrictions suffices. An opaque one-use capability may encode this narrow boundary during implementation, but is not evidence by itself; minting it from an arbitrary Activity would be invalid. The implementation must demonstrate that its startup window cannot be reopened. This defines the future API obligation without claiming current code enforces it.

**Atomic enablement YES:** canonical production FREE and complete start/delegate/callback mediation must be present together in the first enabled build. Dormant support APIs and disabled mediation can land separately while production remains UNKNOWN. Turning on bootstrap while either raw start remains reachable is forbidden: raw guidance could escape while the core still says FREE. No intermediate build may claim enforcement. This is not authorization to wire any stage now.

The test factory can remain in main source under D165's trusted seam: moving it is not a newly required hardening prerequisite. Required enablement evidence is zero product callers, no alternate clean realm, and no direct Attempt internal writes outside core/allowed tests. Source visibility alone is not security against hostile same-module callers or reflection.

## 2. Bootstrap placement table

This table describes the **conditional future enabled design**, not today's raw app. Today C remains UNKNOWN throughout; raw M3255/M3261 and M3227–3232 remain reachable. In the table, raw start is NO only if the complete mediation gate is satisfied. F/P/Cn mean FREE/PREPARED/CONSUMED; H/V/L mean exact host/view/SDK-lineage identities. A pre-entry failure may leave P blocked until cleanup is proved.

| Point | Ownership phase | Clean authority | L known? | H known? | V known? | Raw start possible? | Mutation allowed? | Evidence/placement |
|---|---|---|---|---|---|---|---|---|
| Process created | UNKNOWN | None yet | No | No | No | No authorized path | No owner mutation | Manifest, C245–252 S |
| Application.onCreate before install | UNKNOWN → F once | Exact fresh startup only | No | No | No | No | Bootstrap only | A9–10; new seam P |
| After KNSDK.install | F | Existing startup fact; not install return | No | No | No | No | Installation bookkeeping only | A10 S/P |
| MainActivity.onCreate | F | No new issuance | Usually no | New inactive H | No | No | Attach original owner; shell setup | M187–199, Hst.attach P |
| SDK init requested | F, or existing P/Cn | Unchanged | Current lineage unavailable during reinit | H may exist | Old V ineligible | No | Exact process init request only | M1073–1098 P |
| SDK init success | F, disarmed P or Cn | No new clean authority | New exact L after accepted success | Recheck requesting H | Not yet new V | No | Process L publication; owner mutation only if exact H | M1111–1114 P |
| naviView attached | F, or blocked prior phase | Unchanged | Yes | Exact H | New V | No | Exact current-host attachment | M1120–1131 P |
| First ordinary request | F | Existing baseline | Required | Active/current required | Required | No | Input preparation; root registration, no launch mutation | M3126–3149 P |
| PREPARED | P | One reversible lease | Bound | Bound | Bound | No | Attempt's own launch may begin | Before M3150 P |
| beginLaunch | P | Same attempt | Bound/current | Bound/current | Bound/current | No | Guarded exact original owner and launch claim | M3153, O1677, Hst.beginLaunch |
| Factory | P | Same attempt | Required current | May later invalidate | Bound | No | Tracked factory/route work; no start assertion | M3170–3197, D155/H |
| Route success | P | Same attempt | Recheck | Recheck at delivery | Recheck | No | Exact trip/guidance resolution; copy scalar evidence | M3201–3222 |
| Seal | P, bind once | Complete exact identity | Exact | Exact | Exact | No | Seal marker tuple only | C118–121 P |
| Delegate ownership | P, ingress disabled | Sealed immutable epoch | Exact | Exact | Exact | No | Controlled install only; unresolved ingress contract | M3227–3232, D161/H |
| ENTER | P → Cn | One-shot consumption | Final check | Final check | Final check | No | Only selected vendor expression follows | C145–153 P |
| Vendor call | Cn | Never a second entry | Sealed/current at entry | Same owner | Same view | No | Exact INIT or NEW expression | M3261 or M3255 P |
| Post-entry | Cn permanently | No reset authority | Can become invalid | Can be lost | Can detach | No | Qualified diagnostics/ingress only | C156–218; root stays live/uncertain |

## 3. Root, host, view and lineage placement

Ordinary start order is **root admission → initial step registration → watchRoot → original root/host context → guidance prepare → guarded beginLaunch → factory escape**. Keep the admitted initial producer alive through prepare; a marker alone does not prove a root is registered. The exact insertion is after the current location/sdk/view/input prechecks and before M3150 activeDestinationName, M3153 beginLaunch, M3161 guidanceActive, launch UI changes and M3170 Thread escape. Prefer moving mutation behind successful prepare over speculative mutation plus rollback. Denial leaves the existing owner's destination, observation, navigation controls and waypoint ownership untouched; a separate refusal message is allowed.

Input construction/search-selection presentation before the common function is not current guidance authority. Destination/launch association, guidanceActive and pending-waypoint consumption are owner-related mutations; status/location/button text is presentation but must not falsely announce a denied launch or overwrite another owner's UI. Put launch presentation behind the same accepted, current-host boundary. O.beginLaunch invalidates live authority before establishing the new pending launch: detecting no-reuse denial afterwards is too late.

Select one stable process HostGeneration.ProcessOwner. Create each Activity's inactive host generation after super.onCreate and before callbacks/work escape; the field-initialized observation owner already exists. Activate only after the matching onResume discontinuity completes, with current-host checks. Pause/stop/destroy retire eligibility; a later resume does not revive an old launch claim. Do not release a whole Activity generation merely because one root finishes. Host, observation and view references in long-lived contexts/proxies must be weak/detachable; SDK payload lifetime stays in D155's separately owned same-lineage slots.

Mint VIEW_ATTACHMENT only when the exact view is installed for the exact current host and lineage. Replacement/detach invalidates it; B gets a distinct marker. A nonnull naviView precheck is necessary but current source has no marker or generation validation. Never rebind the prepared attempt to a replacement view.

Choose a **tiny process-owned SDK-free lineage holder**, separate from individual roots: roots cannot decide which initialization is globally current. It holds an opaque current lineage and at most one exact outstanding init request identity, not an unbounded registry or second obligation ledger. Future initialization admission must serialize requests; sdkInitialized currently lacks an initializing sentinel, so overlapping requests cannot be assumed impossible. Mark the old lineage unavailable on reinit admission, invalidate old attempts, and publish one new marker only for the exact accepted successful request. Do not merely drop a stale callback while claiming overlapping vendor initialization side effects have been undone. If serialized initialization completion is uncertain, keep lineage unavailable.

Initialization completion has two boundaries: accepted process request may publish process L even if its requesting Activity died; **it must not attach/mutate A or mint an attachment for B through A's captured closure**. Main delivery must independently validate the original host before O.onSdkReinitialized, sdkInitialized/UI state and view installation. A stale/unaccepted request publishes nothing. A subsequent eligible B must obtain the established process lineage via a fresh guarded attachment, not inherit A's callbacks. This is a defined placement requirement, not a second independently selected audit task.

Init failure before any guidance leaves process F, with no usable new lineage; a serialized retry can support the first attempt. Init success does not consume guidance. Reinit while F replaces lineage, not realm; while P it disarms and requires exact no-entry cleanup; while Cn it makes delivery lineage-invalid and never restores F. Activity recreation while clean F can support B's first attempt with new H/V; P-A destruction requires completed exact cleanup first; Cn-A destruction permanently denies B's new start.

Each root context owns one ROOT marker paired by reference with its exact coordinator root, and one LAUNCH_CLAIM marker paired with the returned opaque host launch claim. Scalar launchGeneration is diagnostic, not claim identity. Trip marker is paired with exact callback KNTrip in the D155 payload slot; guidance marker with the exact shared guidance selected at final delivery. No marker wraps SDK objects, no marker-keyed equals/hash authority and no growing global mapping registry. Equality-looking markers cannot substitute for exact references.

## 4. Mode timing and both start branches

Fresh scan: safeDrivingAfterCancel is initialized false at M162, set true only after guideCancel normal return at M2978, read only at M3253, and reset false only after start-method normal return at M3271. Lifecycle, ended/resetGuidanceState and route/factory callbacks have no direct write. The raw app admits overlapping work and has no freeze over the asynchronous interval: another pending/older flow can change this field before a queued final effect. Current pending-observation checks may reject that flow; a changing Boolean is not proof that a stale vendor entry necessarily succeeds.

Under a **fully clean, sole PREPARED first attempt**, there is no prior escaped interval to cancel, guidanceActive remains false until an accepted start, and overlapping requests are denied before mutation. Thus the ordinary source-derived first attempt starts INIT; raw prior-owner schedules are excluded only after full mediation, not by coordinator root admission alone. Pco permits multiple legacy roots. NEW normally follows a prior start/cancel and is denied by strict consumption; a test supporting NEW does not prove a legitimate first-product NEW baseline.

The D156 conflict is **YES if early mode is blindly reused**. Select option **B**: capture a proposed mode at prepare, then at valid same-A final effect **read/fix the current mode again and require it to equal the prepared mode**, together with supported clean-state provenance. On mismatch, disarm and perform exact no-entry cleanup; retire this launch before any later independently admitted request. No mutation/reseal of the old token and no automatic retry loop. This is sufficient without changing D164 mode binding. Recheck after delegate installation/external effects and choose the branch before ENTER; no mode reread between ENTER and vendor expression. Cancel return alone does not certify safety mode or release of a previous ownership interval.

| Mediation component | INIT | NEW_DESTINATION |
|---|---|---|
| Preparation point | Before M3150; after exact root/initial/watch/context | Same; deny if prior process escape |
| Mode decision | Propose INIT early; final same-host read must still select INIT | Propose NEW early; final read plus independently eligible baseline must still select NEW; current cancel-after-start does not qualify |
| Root marker | Context's exact registered ordinary root | Same |
| Launch claim binding | After guarded beginLaunch, before factory escape | Same |
| SDK lineage marker | Process current successful lineage bound at prepare | Same |
| Guidance marker | Exact sharedGuidance at valid route delivery | Same, despite implicit vendor use of shared guidance |
| Trip marker | Exact factory trip in D155 slot, revalidated at delivery | Same |
| Host marker | Original active H, bound at prepare | Same |
| View marker | Original attached V, bound at prepare | Same |
| Delegate epoch | Immutable per-attempt marker minted after trip/guidance resolution, before seal/install | Same; no transfer/reuse |
| Seal point | Full claim/L/guidance/trip/H/V/epoch tuple; after route result and final-mode agreement, before six setters | Same |
| Final freshness | Exact root producer, current claim/H/V/L/trip/guidance, mode unchanged, complete own epoch installation; recheck after external work | Same |
| ENTER point | Successful one-shot enter immediately before M3261 expression | Successful one-shot enter immediately before M3255 expression |
| Vendor expression | view.initWithGuidance(guidance, trip, priority, avoid) | view.guideNewDestinations(trip, priority, avoid) |
| Normal return | NORMAL_RETURN diagnostic only; remain consumed/live | Same |
| Ambiguous throw | AMBIGUOUS_THROW; consumed, exact effect/root uncertain | Same |
| Pre-entry cleanup | Disarm, retire producer/epoch, exact original launch clear receipt, settle actual tracked work, then cleanupSucceeded | Same |
| Post-entry cleanup | Detach/invalidate only within exact ownership; never cleanupSucceeded/FREE or terminal root success | Same |

A single reviewed helper containing both vendor expressions is the selected future bypass-control location; two style variants are not needed. Evaluate branch, receivers and arguments before entry. ENTER runs outside SDK effects; on success the selected expression follows synchronously, outside core/host locks, with no queue, post, callback, logging/UI effect, new lookup or mode read between them. Try/catch is compatible if it does not insert such work. Failure before the actual expression after ENTER is still consumed under conservative policy; caller cannot infer no escape from a thrown exception.

## 5. The one remaining blocker: delegate epoch and callback ingress

The desired position is **PREPARED → complete seal → install immutable-epoch proxies with ingress disabled → final freshness/installation validation → ENTER → exact vendor call**. The sealed epoch identifies one attempt, never B. It does not hold a raw delegate or confer event origin by itself. Six setters are not an atomic vendor transaction. D161's pinned evidence permits compare-before-detach but shows both captured-delegate and delivery-time-slot lookup paths, plus additional judgeOverSpeedAlert old-view retention. No six-slot clear proves SDK drain or old-view collection.

**Concrete counterexample to entry-only wrapping:** retain M3227–3232 direct Activity assignment, add prepare/seal/ENTER around start, destroy A, then deliver an already queued callback to A. M3419–3435 can still change TTS/audio/recognizer/UI, while M3292 calls an observation bridge that forwards even after failed start association. Consumed no-reuse blocks B's next start but does not stop those stale host effects. No bootstrap API or mode repair resolves this.

Simply replacing Activity with a proxy that first calls C.classifyDelivery also does not define the first start: C205–218 returns UNKNOWN until START_OBSERVED; O1740 association must be accepted before recording that event, and O2461–2480 forwards even when association returns false. Calling the bridge first to establish the flag is too late. The **special first-start ingress, duplicate arbitration, exact pending association, and separately guarded forwarding** must be designed explicitly. They must also cover callbacks during partial installation, after disarm, synchronously during vendor invocation before normal return, after ended, and after host/lineage loss. D163's no-reuse sole-interval premise can support attribution, but is not an implemented callback reducer.

Therefore callback mediation is a **separate design prerequisite before enabling the same complete integration invariant**, not a later cleanup after enabling clean/start-only mediation. This audit defines its required position and rejection obligations; it does not pretend to finish the 17-family ingress protocol. The next narrow audit must settle accepted first-start vs ongoing-event handling and partial-install cleanup receipts together, without reopening the accepted core or hunting for a new SDK drain API.

Current 17 implemented callbacks are: started; checking route change; unchanged; unchanged with error; out of route; route changed; indoor route; ended; routes; location; route guide; safety guide; around safeties; shouldPlayVoiceGuide; willPlayVoiceGuide; didFinishPlayVoiceGuide; CITS (M3291–3456). Before every bridge/reducer/view/UI/audio action, require exact immutable owner/epoch/claim/H/V/L eligibility at actual delivery. A post-queue check is required even if ingress was previously checked; external calls may invalidate/reenter, so revalidate before the next host effect. Rejected voice permission must not inherit current M3413's default true. No proxy may strongly capture Activity/view/observation closures or retarget to a replacement Activity.

guidanceActive=true at M3234 is **not acceptable as “started” evidence** before the call. Select moving that meaning to exact accepted START_OBSERVED, subject to current-owner validation; requested/pending presentation must remain distinct. M3271's normal-return reset of safeDrivingAfterCancel is not accepted as navigation/safety-state success. Move/reset only at a qualified same-owner state transition (candidate: accepted start), whose callback reducer is part of the remaining prerequisite. Under strict policy the field cannot authorize a second start anyway. No field rename, behavior change or callback implementation occurs here.

## 6. Exact pre-entry cleanup and failures

Cleanup means **this exact attempt never entered** and all app-owned preparation effects are retired. First disarm and stop all its future entry producers; then retire its ingress/epoch and owned delegate writes where any occurred, and clear only the exact original pending observation through Hst's claim-bound fail or an already completed lifecycle-clear receipt. O.failPendingLaunch invalidates live authority before its generation check (O1728–1730), so it must never be used as a harmless stale probe. O.bindPendingTrip likewise mutates authority before a stale test. Missing/failed/ambiguous cleanup stays blocked; do not fabricate cleanupSucceeded from host disappearance, weak-reference loss, null payload, failed return or an incomplete clear.

Only after exact cleanup can C.cleanupSucceeded restore F. This does not settle factory/route/queue obligations. T/Pco must separately finish their accepted callbacks/handlers/queues and revoke all producers before finishRoot. A host lifecycle receipt can establish exact original observation clearing; it cannot certify delegate detachment, vendor drain or root completion. Partial setter installation requires exact-own compare-detach and ingress revocation; until the next audit defines adequate receipt semantics, **FREE is withheld on uncertain delegate cleanup**.

In the table, “local tracked” means only actually terminal no-entry stages, after their own adapter protocol; no fabricated completion or staged-return interpretation. “Retry” always means a later new root/claim with fresh prechecks, not reuse of the token. Each pre-entry row assumes no earlier ENTER unless noted.

| Failure/event | Entry occurred? | Consumed? | Exact cleanup target | FREE possible? | Root stage settlement? | Host mutation allowed? | Next attempt? |
|---|---|---|---|---|---|---|---|
| Prepare denied | No new entry | Prior state unchanged | New unsubmitted root bookkeeping only; never existing attempt | No new transition | Local unsubmitted stages only | No launch-owner mutation | Only if existing realm later legitimately F |
| beginLaunch failure | No | No | Own partial launch via exact claim/receipt; unknown partial mutation blocks | Yes only proved cleanup | Local tracked | Exact original owner only | After F/current H/V/L |
| Factory failure | No guidance entry | No | Own pending launch, payload slot, producers | Yes after cleanup | Factory callback/handler/queue must really settle; ambiguous throw blocks root | Exact owner/receipt | After F, still subject to coordinator/root restrictions |
| Trip bind stale | No | No | Original pending claim or lifecycle receipt; no blind bind/fail probe | Conditional | Local tracked; retain uncertain work | No stale owner mutation | Only after clean retirement |
| Route failure/empty | No | No | Exact launch and route payload/context | Conditional | Route/error-effect path tracked | Exact owner only | Conditional |
| Host lost | No if still P; possibly yes if Cn | No in P; sticky yes in Cn | Original H/claim/epoch; not B | P only, completed receipts | Local P tracked; escaped stays live | No old-host UI/audio; exact lifecycle accounting only | P cleanup only |
| View replaced | No if still P | No in P | Old V/epoch/claim; never new attachment | Conditional | Local tracked | No forwarding to replacement | New V only after F |
| SDK reinit | No if P; possible if Cn | P no; Cn yes | Old L attempt/claim/epoch; invalidate first | P cleanup only | Escaped never settles by reinit | Current exact host only for new attachment | Only F plus accepted new L |
| guidance null | No | No | Exact pending launch/payload, before setters | Yes after cleanup | Local tracked | Exact owner only | After F |
| Delegate install failure | No planned vendor entry | No if ENTER not won | Revoke epoch; compare-detach only exact owned slots; exact launch | Only with complete no-entry/own-install cleanup; unknown blocks | Retain any uncertain step; no setter-return inference | No stale/new-owner mutation | Withhold until receipts sufficient |
| Mode changed | No | No | Disarm entire old attempt; exact launch/epoch cleanup | Conditional | Local tracked | Exact cleanup only, no token rebind | Fresh request only after F |
| Seal failure | No from this failure | No if exact attempt P | Exact original preparation; do not touch another token | Conditional | Local tracked | Exact cleanup only | After F |
| ENTER refusal | Not by this refusal; duplicate may follow prior entry | Inspect exact prior state; never assume no | Clean only proved P; Cn duplicate has no release path | P only; never Cn | Escaped stays live | No duplicate effect | Never after Cn |
| Vendor throw, no proved non-submission | May have escaped | YES (ENTER already won) | Diagnostic/invalidation only | NO | Exact guidance effect/root live, uncertain | Qualified current-owner effects only | NO |
| Vendor normal return | Invoked; async outcome unknown | YES | No no-entry cleanup | NO | Live/uncertain even after START_OBSERVED | Qualified ingress only | NO |

## 7. Fresh bypass inventory and required structural gates

Counts below distinguish declarations, internal dormant support and reachable product calls. MainActivity/KNApplication use none of the host/adapter/coordinator/guidance cores. Inventory scans covered names, method references, helper calls, reflection dispatch, B bridge and app retry paths, not tests as product code.

| Surface | Current exact evidence/count | Future enabled requirement |
|---|---|---|
| INIT expression | M3261: 1 | Only reviewed helper, immediate successful ENTER |
| NEW expression | M3255: 1 | Same; prior consumed attempt denied before factory |
| Direct startWithTrip / startWithoutTrip | 0 / 0 | No unmediated additions |
| Common app start function | startGuidanceWithGoalPoi, called by candidate M3108 and deterministic M3123 | All ordinary routes funnel through early prepare; wrapper proof covers both expressions |
| guideStateDelegate assignment | M3227, this@MainActivity: 1 | Exact proxy epoch only |
| locationGuideDelegate assignment | M3228: 1 | Same |
| routeGuideDelegate assignment | M3229: 1 | Same |
| safetyGuideDelegate assignment | M3230: 1 | Same |
| voiceGuideDelegate assignment | M3231: 1 | Same |
| citsGuideDelegate assignment | M3232: 1 | Same |
| Other/null app assignments to six slots | 0 | Only reviewed exact-own install/detach paths |
| isolatedCleanTestRealm invocation | Product 0; D165 test fixture static expression1; definition C251 | Product0 enforced; no use as issuer/reset |
| Guidance dormantProduction invocation | Product0; D165 test expressions4; definition C248 | One canonical production access path; startup only issuance |
| Coordinator dormantProduction invocation | T150 isolated-probe guard1, dormant support; reachable product0; definition Pco234 | Canonical shared coordinator; no isolated product instance |
| B gate dormantProduction invocation | BOnlyRealFactoryBridge119: 1 dormant constructor; definition BOnlyExperimentGate56; MainActivity/KNApplication0 | No D166 changes/enablement |
| Attempt internal writes | C120 sealedIdentity; C125/180/192 disarmed; C141 cleanupFailed. External main writes0 | Transition APIs only; no external direct writes/alternate token mint authority |
| SDK initialize expression / success block | M1092 / M1111–1114: 1 / 1 | Exact serialized process request and current-host attachment checks |
| Host-generation product callers | 0; MainActivity/KNApplication refs0 | One process owner, per-host generation and exact guarded delivery |
| Adapter product callers | 0 | Same adapter instance mediates active gated child lineage |
| Coordinator product callers | 0 | Every factory/start producer behind exact registered root; G4 included for factory exclusion |
| Guidance ownership product callers | 0; host/adapter/coordinator/B ownership refs0 | Canonical realm only; no alternative owner |
| Legacy factory expressions | M725, M761, M3171: 3 | Existing three-site integration still pending |
| Dormant B factory expression | BOnlyRealFactoryBridge121: 1; total4 | No B enablement |
| Production readiness / B permit issuer | 0 / 0 | Still 0; this audit grants neither |

No method reference or helper introduces another app start. Reflection at M859–898 selects zero-argument POI getter prefixes/toKNPOI; M915–1065 scans zero-argument getters/selected return types for G4 structural diagnostics. It has no explicit route to either parameterized view start, nor an invocation selection for the named direct guidance starts. This is source reachability evidence, not a claim that every arbitrary vendor getter is pure. B bridge makes a trip only and has no guidance-start expression. SDK-internal start descendants/error-dialog retries inherited from D161/D162 are obligations of the admitted interval, **not extra independently app-admitted expressions**; strict consumption does not cancel those descendants. judgeOverSpeedAlert is an extra vendor-owned attachment, not a seventh app delegate assignment or app start site.

Before future clean enablement require CI/source gates for zero product clean-test calls, external token writes, alternate process owners/realms, raw guidance starts and direct Activity delegate installs. Verify exact lexical/semantic placement in the reviewed helper and ingress paths, including aliases/references/reflection/new wrappers; counts alone are regression alarms, not proofs. Scan initialization/attachment paths as well. Add meaningful deterministic schedule evidence when an implementation is separately authorized; no such tests are written or run in D166.

## 8. Composite coordinator + guidance exclusion

**A separate cross-lock coordinator is not required by the selected future producer-lifetime contract.** Neither local FREE alone nor coordinator reservation alone is sufficient. No new B/readiness API is designed or enabled here.

Required order: (1) exact Pco.beginExclusion closes all new legacy admissions; (2) settle all pre-close roots and their actual steps/calls, including no-entry cleanup; (3) prove zero roots/steps/calls under this still-closed exclusion; (4) read canonical guidance locally FREE; (5) call Pco.tryReserve with the same exclusion, which rechecks zero obligations and uncertainty under its own lock and publishes the reservation. Reservation publication is the coordinator linearization point. Guidance FREE is stable across (4)–(5) **only because no legitimate prepare producer remains**, not because two independent snapshots are atomic.

This proof requires more than checking a live-root Boolean then releasing it: every product prepare must execute under the root's still-live initial producer on the serialized app admission lane; root completion on that lane first permanently retires all prepare/entry producers and their queued continuations. Keep the initial step registered through the prepare call. Never finishRoot while a thread has merely passed a live-root check and can later call prepare. A queued late task must validate its permanently retired producer token at execution and cannot call C.prepare. Root context references surviving closure are not authority. All root types, including G4, remain covered by coordinator zero obligations; G4 does not acquire guidance ownership.

This is a bounded integration ordering proof using existing coordinator close/zero-reservation mechanics; **current raw app does not implement it**. Without producer retirement/serialization the check-then-race remains and a cross-lock-free claim would be false. Unknown/PREPARED/CONSUMED guidance blocks even when roots appear zero. Escaped roots conservatively stay live under D163, but the explicit guidance check remains mandatory; do not rely on that root policy as the only barrier.

| Schedule | Can B reserve? | Why / exact stabilizing condition |
|---|---|---|
| A: close before ordinary root admission | Only if all roots/steps/calls zero, no uncertainty and guidance F | New root fails under close; no prior registered producer exists; final exact tryReserve still required |
| B: admitted root not yet prepared | NO while root/initial producer lives | Close does not revoke this admitted root; it may still prepare. Wait for real retirement, not guidance F snapshot |
| C: root PREPARED | NO | Root obligations and guidance P both block; disarm alone does not free |
| D: root CONSUMED | NO | Guidance monotonic consumed and escaped root live/uncertain, including after started/ended/reinit |
| E: local failure cleanup in progress | NO | P/cleanup and root producers remain; no clearing merely because vendor entry was not reached |
| F: guidance F after all roots gone | YES conditionally | All producers retired before root removal; close remains; canonical F cannot become P; tryReserve checks exact exclusion/zero/uncertainty |
| G: illegal late prepare after root close | NO authority; reject before C.prepare | Exact registered producer is retired; direct core call/test-clean realm violates structural contract. If possible, the whole stable-F proof fails |

The accepted same-adapter gated-lineage precondition remains; staged factory null, asyncStep null and ordinaryWorker false remain NON-AUTHORITATIVE, never cleanup/denial/terminal evidence. D150 empty-gate repair and D147 dispatch-throw protection are unchanged, not reimplemented or re-tested.

## 9. Decision table

Answers referring to future placement are conditional requirements, never current product enforcement.

| Question | Decision |
|---|---|
| Concrete placement blocker? | YES: delegate-epoch proxy/callback-ingress contract; no new core defect |
| KNApplication earliest source-supported bootstrap? | YES, after super and before install |
| Clean issuance before MainActivity feasible? | YES |
| Clean tied to SDK idle? | NO |
| Current production realm can become FREE? | NO |
| New clean issuer required / one-shot? | YES / YES; canonical startup-only API |
| Issuer + full mediation atomic enablement? | YES; dormant preparatory commits possible |
| Product clean-test factory callers? | 0 |
| Move/harden test factory before integration required? | NO within D165 trusted scope; structural prohibition required |
| Current start inventory INIT/NEW/direct? | 1 / 1 / 0 startWithTrip + 0 startWithoutTrip |
| Common function covers current app starts? | YES, source scope |
| PREPARE before destination / beginLaunch / factory? | YES / YES / YES |
| G4 guidance policy affected? | NO; coordinator factory obligations still apply |
| H / V / L known before prepare? | YES required for all three; currently unwired |
| Full seal only after trip/guidance known? | YES, plus exact host claim and epoch |
| Early fixed mode conflicts with D156 late-read? | YES if blindly reused; final compare + disarm resolves it |
| safeDrivingAfterCancel can change across raw async interval? | YES; clean sole-first-attempt excludes prior-owner schedule, not raw app |
| Mode/core repair required? | NO; choose option B exact retirement on mismatch |
| Delegate proxy required before clean enablement? | YES |
| Direct Activity delegates acceptable? | NO |
| Ingress ownership checks before forwarding? | YES, before observation/UI/audio too |
| Callback mediation separate prerequisite? | YES, one selected narrow design audit before full enablement |
| guidanceActive=true before vendor as started acceptable? | NO; accepted start association required |
| Method-return safeDrivingAfterCancel reset acceptable? | NO as successful start/safety-state evidence |
| Immediate ENTER before each expression feasible? | YES; branch/arguments/freshness resolved first |
| Raw app bypass structurally eliminable? | YES for enumerated app source; not a vendor-drain guarantee |
| Coordinator close + zero roots stabilizes prepare producers? | YES only with retire-before-finish producer contract and zero steps/calls |
| Separate cross-lock composite required? | NO under that explicit contract; current integration absent |
| Guidance F alone / Pco alone grants B? | NO / NO |
| Product no-reuse enforced now? | NO |
| Strict one-escape acceptable final V1? | NO |
| Useful Phase-5 evidence integration? | YES, bounded first-attempt safety/evidence; not permission to wire now |
| Placement verdict | B |

MASTER v1.5 includes destination/waypoint/route modification and ongoing navigation; PHASE v1.5 Phase5 requires real scenario gates, not a one-attempt shipping UX. A future strict envelope can prevent overlapping starts and establish first-attempt evidence while factory/host placement progresses. This is useful bounded development work, but does not complete Phase5, authorize runtime calls or satisfy V1 reuse/reattachment. Do not implement a large temporary product integration before resolving its one callback-ingress dependency. Renewed three-site factory placement remains downstream; G4 diagnostic factories remain outside guidance no-reuse denial.

## 10. Exactly one NEXT EXACT TASK

**GPT-6 Astra / Medium — PRODUCTION GUIDANCE DELEGATE-EPOCH PROXY / CALLBACK-INGRESS OWNERSHIP CONTRACT — DESIGN / EVIDENCE AUDIT ONLY.**

Smallest scope: define the immutable per-attempt proxy/epoch protocol at the already selected seal/install/ENTER boundary and the 17 current callback entry points. Resolve first START_OBSERVED acceptance before ongoing classification without invoking the existing always-forward bridge prematurely; cover duplicate/reentrant/missing callbacks, PREPARED/installing/disarmed/CONSUMED states, accepted-start vs ended semantics, actual-delivery host/view/claim/lineage validation, false voice rejection and pre-entry partial-install cleanup receipts. No second SDK drain search, no core redesign unless a concrete necessity is demonstrated, and no renewed whole three-site audit yet.

Minimum evidence: source-anchored 17-family ingress/effect matrix; exact first-start association sequence; schedules for partial six-slot install, callback before/within vendor return, duplicate started, association false, callback after disarm/host loss/reinit/end, and stale captured proxy vs current-slot lookup; exact-own compare-detach and cleanup failure rules; no strong Activity capture or proxy retargeting; inherited D161 judgeOverSpeedAlert/SDK-descendant limitations preserved; one A/B verdict and one successor. All of this remains audit/documentation only, no tests/build/CI or SDK/provider/device execution, no source changes or product/B/readiness/permit enablement.

This is smaller than implementation: bootstrap, mode reconciliation and composite exclusion have bounded placement requirements above; the unresolved concrete gap is how callback authority is admitted before existing irreversible observation/host effects. No other NEXT task is selected.

## 11. Preserved status and documentation provenance

Historical implementation/test head **dfe03aca536788bbfb5294d0c38c9bdc6161f530**. Run **36156053531**, job **108140749531**: Model **479/479 PASS, 0 FAIL**; Android full unit **PASS**; Debug build **PASS**; artifact upload **FAIL — storage quota**; overall workflow **FAILURE**.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** This is historical D164 evidence, not a D166 test result. D164 focused42; relevant506; Android @Test551; unrelated Fuel45. D165 qualifications about test33 (not actual recursion), test25 (no actual root-finish event) and test42 (direct field check only) remain intact.

Current production ownership/host/adapter/coordinator callers **0**; MainActivity/KNApplication references to those integrations **0**; production readiness issuer **0**, B permit issuer **0**. Factories legacy3 + dormant B1 =4; guidance INIT1/NEW1/direct0+0; delegates six current direct-Activity setters, other/null assignments0. App-wide once **OPEN / NOT ENFORCED**; SDK idle **NOT PROVEN**; real-call authorization **NO**; G6-ACTIVE **OPEN**; G6-EXEC **OPEN**. planning_dispatch=false; Fuel OFF; version0.5.21/code50; MASTER/PHASE v1.5 unchanged.

Changed documents: this audit, ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Status prefixes supersede historical next-task text below them. ASRA_DECISIONS is unchanged: this refines the accepted bounded integration requirements without changing V1 or authorizing a new product policy. Source/test/build/workflow files are unchanged. The docs-only commit is identifiable by the commit containing this file; its SHA and fresh remote-main verification are reported in the closeout rather than inserting a self-referential hash. STOP after that verification.
