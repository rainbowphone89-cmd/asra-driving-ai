# D274 — Production pre-beginLaunch canonical C admission / atomic writer mediation design and evidence audit

Date: 2026-09-30 Asia/Seoul. GPT-6 Astra / Medium. Design/evidence and documentation only.
Starting remote main: `0c2eb892ea0301a41b40711db8d7756acd05dc3f`, independently matched before work. The interrupted response containing that SHA was not a completed D274 audit. No earlier D274 commit or result is adopted.

## 1. Verdict and evidence boundary

**A — DESIGN READY bounded.** The pre-beginLaunch admission/custody chronology is implementable using the existing dormant prepared evidence, original-root custody, host claim, accepted final capture, proxy/epoch, FIRST and INIT boundaries. **Writer-mediation placement design READY / YES; production activation READY / NO; implemented product writer mediation CLOSED / NO.** Required production integrations are concrete implementation work, not proof already supplied by dormant classes.

The smallest next implementation is the fixed process-context identity composition in §10. Do not duplicate the already implemented prepare→claim→async custody state machine. This document does not select full MainActivity migration, startup issuance, L/H/V wiring or vendor activation as that next task.

Mandatory authority reads: MASTER → PHASE PLAN → CURRENT_HANDOFF → D273 → D271 → D166, then bounded D239/D240, D242/D243, D245/D247/D248, D249/D250/D251, D252, D267/D269/D270 and D272/D273 support. Completed same-session reads were retained across the interrupted turn; pinned source was fetched again for this audit. No broad historical or SDK bytecode re-audit. All 45 Android main Kotlin files were fetched at the starting head, with no failed fetch. Untruncated tree has no AGENTS.md. No tests, build, CI, SDK, native, provider, device or emulator were run. Reading source references to BuildConfig keys is not reading their secret values.

Source shorthand: M = MainActivity.kt; C = action/LegacyGuidanceOwnership.kt; P = LegacyGuidancePreparedEvidence.kt; H = LegacyHostGeneration.kt; L = LegacySdkLineageHolder.kt; V = LegacyViewAttachmentIdentity.kt; HI = LegacyGuidanceHostIngress.kt; E = LegacyGuidanceDelegateEpoch.kt; F = LegacyGuidanceFirstStartAssociation.kt; O = ActiveGuidanceSnapshot.kt; Pco = AppWideFactoryAdmission.kt. Anchors below are at the starting head. Inherited bounded support is not new runtime evidence.

## 2. Current product chronology and earliest admission (questions 1–3, 16–17)

| Current source | Actual chronology / authority consequence |
| --- | --- |
| M4422–4449 and4452–4459 | Candidate/POI and optional waypoint capture, or deterministic goal, feed the common start function. These are input construction; mutable POI/list values must be privately copied/frozen for a future request. |
| M4462–4484 | Read current location and naviView; sdk/current/view precheck; build start POI. Invalid readiness currently writes status/location/UI at4472–4474. This is not a root/H/L/V admission check. |
| **M4486** | **First launch-owner mutation in the common valid launch: activeDestinationName assignment.** |
| M4487–4496 | Capture selected priority; O.beginLaunch4489 copies requested priority/avoid and invalidates earlier observation authority. Its Long result is not an H LaunchClaim. |
| M4497–4504 | guidanceActive=false, interaction controls and route-pending status mutate. |
| M4506–4536 | Thread escape → makeTripWithStart4507 → callback; bindPendingTrip4528 → trip.routeWithPriority4533. |
| M4537–4568 | UI delivery → pending scalar/trip check4538 → route failure/empty handling → sharedGuidance4553 → six direct Activity setters4563–4568. |
| M4570–4586 | Premature guidanceActive=true, stop-button4571, waypoint clear4573, controls; route summary and “start preparation” text. No accepted FIRST yet. |
| M4588–4604 | Read mutable safeDrivingAfterCancel4589; raw NEW4591 or raw INIT4597. There is no C.prepare/seal/enter. |
| M4606–4619 | Normal return resets safeDrivingAfterCancel; throw attempts pending-owner failure and UI reset. Neither return nor throw proves start/terminal state. |
| M4627–4793 | 17 direct Activity callback families update O/view/UI/audio. This is not the dormant exact Proxy→WeakIngress chain. |

**Selected insertion: after read-only validation and immutable input/options/mode snapshot, immediately before M4486.** Move priority/options capture before that boundary as read-only preparation. Root registration and initial obligation are part of the admission transaction at this point, not a prior untracked launch. Required order:

input snapshot → current exact attachment/active H/L/V check → mode freeze/NEW refusal → exact Pco ordinary root + initial step + watchRoot + original custody publication → P.prepare using canonical C → guarded H.beginLaunch/O.beginLaunch → P.bindClaim → exact pending intent/UI → tracked worker/factory.

**C.prepare success before launch-owner mutation: YES.** Root/initial-step/watch/custody bookkeeping necessarily precedes prepare because P needs the exact registered root. This bounded provisional bookkeeping is the explicit exception to “no mutation before prepare”; it does not change destination/O/claim/UI, consume waypoint or submit work. A failed setup must retire the exact unsubmitted obligation/root where proven, or retain debt. It cannot escape a factory or become a launch claim. No blanket permission for arbitrary root/claim mutation is granted.

Prepare refusal: destination0, O.beginLaunch0, guidanceActive0, Thread/factory0, delegates0, vendor0, waypoint consumption0. Existing navigation/owner UI remains intact. An authority-free refusal message is allowed in a separate request-status presentation; the current readiness-failure global UI overwrites are not approved as unconditional new-owner effects.

UI classes: immutable request intent/input is pre-admission A; destination association/O/pending ownership and input consumption are B, requiring exact admission/current owner; guidanceActive=true, stop-button and “actually started” assertions are C, requiring accepted FIRST. Pending route text is A in meaning but must still be scoped to the admitted current request to avoid overwriting another owner. No rollback-based substitute for admission.

## 3. What is already implemented, and what is missing (questions 3–7, 26–27)

Current **reachable product availability before beginLaunch**: registered guidance root NO; canonical C custody NO; H generation/opaque claim NO; L token NO; V token NO. Raw sdkInitialized/current/naviView booleans/references do exist but are not substitutes. The current safeDrivingAfterCancel value is readable, but only an early frozen candidate until fully mediated.

Existing dormant source already supplies the required order:
- M537–550 registers exact ordinary root and initial worker, installs watchRoot, then prepareAndClaim.
- M578–621 builds exact P.EarlyEvidence, calls P.prepare at584, adopts the returned handle before another seam, then H.beginLaunch598 and P.bindClaim611.
- H165–176 invokes deterministic O.beginLaunch under the H→O order and creates the opaque LaunchClaim only after a positive result. O1677–1706 itself returns a scalar and invalidates old live authority.
- P.prepare checks L/V ownership/currentness and creates C role markers; C135–144 accepts only FREE. P does not independently certify Pco root registration or active H. The trusted original producer must supply those facts. The selected integration adds the active-H precheck at admission and retains H's guarded mutation recheck.
- Private createDormantOriginalRootCustody1480 has no product caller; begin/finishDormantCustodyAttachment239/279 have no caller. Dormant support cannot establish current product identities.

**One registered admitted request ↔ one C Attempt.** P.rootMarker is paired by custody with that exact Pco.LegacyRoot reference in EarlyEvidence, not a marker reconstructed from a scalar or marker.equals. ClaimBinding pairs the later exact H claim with its C claim marker. C markers do not wrap or independently authenticate raw SDK objects. A failed request never retargets its attempt to another root/H/L/V/mode. Root finishing does not imply C release; C FREE does not imply coordinator quiescence/B permission.

Select chronology A: **prepare → guarded beginLaunch → exact returned claim adoption/bind → later seal**. Chronology B is rejected because O.beginLaunch invalidates existing owner authority before C admission. Returned P or H claims that arrive during retirement remain exact cleanup obligations (M625–646,662 onward); they may not be silently dropped.

Canonical access: one process-scoped trusted composition owns the fixed reference returned by C.dormantProduction(), the existing canonical Pco, one H.ProcessOwner and one L holder. Lookup grants no admission and never issues a baseline. Activity keeps only its own H/V/attachment and per-request custody, not an Activity C realm. A per-request local reference may capture that same process context; global “latest attempt” lookup is forbidden. Late closures carry their original custody and cannot acquire a successor.

Mode: freeze INIT iff the current trusted mode candidate is INIT (currently safeDrivingAfterCancel=false), before prepare; true means NEW candidate and explicit admission refusal while preserving current navigation/input. No NEW→INIT fallback, extra INIT seed or silent disable. Revalidate the captured mode against the trusted owner before accepted final compose and immediately before initiating the fixed enterInit operation; all mode writers must be serialized on the same app lane. Before a mode writer changes the candidate it must retire/disarm any incompatible PREPARED request (or invalidate its exact endpoint), including reentrant callbacks during final getters; a pre-call Boolean comparison alone is insufficient. Final C/E freshness then rejects that request without adding a seam after enter. M4314,4607 and dormant5151 show the current mutation sites. A mismatch retires/disarms the old pre-entry request, with exact cleanup or debt; it never edits Attempt.mode or automatically retries. A fresh user request can be considered only if all gates allow it. No fresh mode lookup may be inserted between C.enter and INIT.

L/H/V lifecycle schedule:
- H: one process owner, distinct inactive generation per Activity/O after super.onCreate and before work/callback escape; mark active only after the corresponding resume/discontinuity handling. Pause/stop clear eligibility and exact owner state through H; destroy invalidates/releases that generation. Resume cannot revive its old claim.
- L: one process holder serializes init admission; explicit reinit invalidates old L before external init. Exact accepted success publishes a new L; uncertain completion blocks. Publication of process L and permission to mutate/attach the requesting Activity are separate: a dead A's completion cannot attach to B.
- V: one Activity attachment domain, begin invalidates old V before physical replacement; commit only after same W is installed/published under current H/L with parent checks. Placeholders/removal paths (M2485 as well as2462), failure, detach and reinit also invalidate eligibility. Never remint V merely from naviView!=null.
- Recreate: new H/V, same process C/Pco/L owner; no new C realm/issuance. Before enter, loss denies further effects and requires exact no-entry cleanup. After enter, C stays CONSUMED forever, including SDK reinit/release/cancel/end and Activity B.

Current M1523–1618 lifecycle and M2409–2486 SDK init/attachment do not use these holders. Their eventual wiring is mandatory residual work; the next small context slice does not perform it.

## 4. Async producers, guidance capture and full seal (questions 8–12, 18–20)

Reuse OriginalRootLaunchCustody and P rather than introduce a second global attempt registry. Immutable identity spine: fixed process context; original registered root/initial obligation; original A/O/W attachment; frozen mode and copied inputs/options; exact P handle/Attempt/rawCaptureKey/EarlyEvidence; later single H claim binding; later single trip reference and accepted G. Raw references remain scoped/detachable as in the existing capsule; this is not a permanent process cache of Activities or vendor objects.

Factory/route/queued-main closures carry named original commands/replies and exact parent/child/invocation identities. M757–1017 validates worker/route/final command ownership; the final arrival gate requires arrival plus successful enqueue return and one consumption. P claimAssembly is one-shot and retirement brackets external assembly seams. A reference retained by a late closure is not authority. No fresh Attempt at final callback, latest global lookup, scalar-only admission, equality retarget or successor mutation.

**Producer retirement distinction:** before transfer, retirement revokes P/assembly and detaches/disarms owned obligations, so late producers cannot seal or enter. After successful install/arm, D239's explicit ONWARD_ARMED_TRANSFERRED transition (M1184–1217) transfers the exact pair/endpoint to the original Activity. Old producer retirement1401–1442 then intentionally does not disarm or clear the transferred interval. The parked endpoint can later enter through its own D247 facts; this is not authority retained by the retired producer. Root bookkeeping may settle independently, but root finish alone never transfers/reopens authority. Loss of H/L/V/pair or explicit endpoint disposal defeats the onward owner. Requiring a dead acceptedProducerSlot for parked entry would incorrectly undo D239/D247.

Trip is obtained once from the exact accepted factory reply, bound through H to O (M818–875); route work uses that reference. G is absent at prepare. At accepted final body M1221 onward, P.claimAssembly selects one lexical capture; M1278 reads sharedGuidance once via RealAcceptedGuidanceAccess451, bracketed by acceptedFresh, and the same candidate is used for P assembly/HI compose and actual slot port. The raw M4553 arbitrary final lookup is replaced, not treated as authority. Do not reacquire G for install or entry.

**Seal point:** accepted final route success, after exact root/claim/H/L/V/trip/G and copied pending options relation are validated, inside P.assemble → F.Binding.reserve → E.reserveBySealing → C.seal. Full tuple = mode/root/claim/L/G/trip/H/V/E. P validates the exact early spine and original capture before and after reserve. Options remain exact O pending-manifest metadata and must be retrieved again at final entry; they are not an extra C marker or a lease. Seal occurs before any six-slot install and never retargets. Pre-seal refusal means vendor0; sealed failure denies the exact binding and leaves explicit cleanup/debt.

Failure matrix:
| Schedule before entry | Required disposition |
| --- | --- |
| Prepare refusal / initial obligation never submitted | No owner/UI/factory mutation; retire only proven unsubmitted own bookkeeping. No C lease assumed if result absent; allocation/exception ambiguity remains debt. |
| Prepared, factory success | Exact trip adoption + H-bound O bind; remain PREPARED; register successor before retiring parent obligation. |
| Factory error/null/contradictory/ordinary throw | Retire producer eligibility, exact no-entry C disarm when owned, original H/O cleanup where provable; no automatic FREE. Throw/uncertain escape may leave Pco uncertainty even if guidance vendor never entered. |
| Route error/empty/stale/queued late delivery | Same exact no-entry discipline; no final seal/entry from rejected producer. Use read-only exact checks before H.fail/O.fail; failPendingLaunch is not a freshness probe (it invalidates live authority before its comparison). |
| Host/lineage/view loss | Invalidate relevant identity and deny ingress/producers; preserve exact old debt. Never clear successor W/O/inputs or retarget to replacement H/L/V. |
| Partial seal/install/unknown cleanup | Detach/revoke and disarm as owned; complete six physical compare-own cleanup including throwing setter; foreign/read/clear uncertainty blocks, not “clean.” |
| C.enter already won | No PREPARED cleanup/retry/rollback; preserve winner and permanent CONSUMED. |

C.cleanupSucceeded requires stable proof that this exact attempt never entered, all own producer authority retired or otherwise conclusively denied, original H/O launch cleanup complete, and every installed slot/endpoint obligation clean. For sealed epochs retain E's no-entry-disarm, all-six, original-launch-cleaned and producers-retired conditions. D250 allClean alone is insufficient. Pre-seal with no slots still needs original claim/producer settlement proof; no invented epoch receipt. Current dormant retire does not automatically call cleanupSucceeded, and this design does not pretend it does. Unknown or failed cleanup stays blocked/debt. SDK factory/native drain is not proved by an app callback; guidance C cleanup does not erase independent Pco uncertainty.

## 5. Delegate / callback / FIRST / final INIT placement (questions 13–15, 20–23)

Exact order: full seal+epoch reserve → HI compose/publication → one exact six-interface Proxy → install six initially null slots with per-seam freshness/readbacks → finishInstall receipt → fresh physical six recheck → arm → explicit onward transfer → same exact endpoint enterInit.

M1315–1348 already embodies the dormant compose/install/arm portion. Direct MainActivity assignments must be removed from the enabled path, not installed first and overwritten. Partial active proxy/Activity mixture is forbidden. Slots cleanup never blindly nulls foreign owners and sweeps all six even after a throwing setter.

All 17 families must have only Proxy→WeakIngress→exact HI ingress:
started; checking route; unchanged; unchanged-with-error; out-of-route; route-changed; indoor-route; ended; routes-updated; location; route-guide; safety-guide; around-safeties; voice-query; voice-will; voice-finished; CITS. Effects include O history/location/progress/end, exact W forwarding, route/status/controls, TTS/audio focus/recognizer and navigationVoiceActive. No parallel raw Activity callback body may mutate those effects; voice refusal is fail closed, not the raw null-view true default. Lifecycle and app cancel effects also require original ownership handling, not another callback bypass.

Final freshness: frozen mode/pair identity → HI D247 exact C/E/H/L/V and original pair/publication → H→O exact pending trip/options copy → canonical typed INIT plan (SDK_NULL configuration only; supported typed priority/avoid, W/G/trip casts before entry) → D250 six actual getter recovery with freshness before/after every seam and unanimous same authenticated proxy → final D247 H/O/C/E/parent facts → fixed typed plan C.enter → **immediate exact W.initWithGuidance(G,trip,priority,avoid)**. External gap seams0. No new global lookup/options decoding/UI work in that gap. Root/claim identity remains the original transferred pair; a finished producer is not required to revive.

FIRST is ready before enter: installed/armed exact epoch + published endpoint + same H/O/tuple. A synchronous START inside INIT sees C already CONSUMED. HI469–491 → F: one E claim → copied observation/freshness outside monitors → H.bind/O.onGuidanceStarted → association receipt → C.START_OBSERVED → E history commit → revalidated exact W forwarding/presentation. Duplicate FIRST cannot re-associate. Current dormant presentStarted5147–5157 already delays guidanceActive=true and safeDrivingAfterCancel=false until this chain; raw4570/4607 behavior must not survive migration. RETURNED/THREW/INVARIANT diagnostics never mean navigation started, terminal or retry permission.

Waypoint/input: capture exact request-owned input identity/revision plus immutable values before admission; do not clear global pendingWaypoint at4573. Commit/consume only after accepted FIRST and fresh request ownership, comparing the captured pending input identity/revision. Preserve any newer input, and preserve captured input on prepare/factory/route refusal. This needs a later product input-binding integration; existing pair currently does not supply that consumption contract. It is a defined implementation obligation, not a claim that clearing by waypointName is safe.

Replace raw INIT4597 with the exact endpoint enterInit boundary; vendor call remains only in its guarded typed plan. Denial has vendor0 and no raw fallback/dual call. Raw NEW4591 must become unreachable in enabled build; NEW candidate receives explicit refusal before owner mutation, preserving navigation and pending input. No INIT substitution or NEW architecture re-audit. App cancel, lifecycle, attach/placeholder/reinit and route-option producers must participate in the same owner/currentness rules and never free CONSUMED C.

## 6. Fresh bypass inventory

Counts are main-source sites and reachable product invocations, distinguished from definitions/dormant support. The entire 45-file main Kotlin inventory was checked for the named symbols, with targeted call-chain review; this is bounded app source evidence, not vendor-internal writer proof.

| Surface | Current evidence |
| --- | --- |
| Raw direct Activity delegates | 6, M4563–4568 |
| Raw INIT / raw NEW | 1 / 1, M4597 /4591 |
| Direct app startWithTrip / startWithoutTrip | 0 /0 |
| Additional guarded INIT expression | 1 in LegacyGuidanceSdkInitEntry29, dormant |
| enterInit product callers | 0; HI371 definition |
| Production startup issuer callers | 0; C301 declaration only in main source |
| C.dormantProduction invocation in main source | 0; accessor declaration exists; no canonical product capture |
| Proxy construction | 1 dormant M1337; reachable product0 |
| HI.compose / P.prepare invocation | 1 /1 dormant M1315 /584; reachable product0 /0 |
| createDormantOriginalRootCustody | 1 declaration; caller0 |
| begin/finishDormantCustodyAttachment | each1 declaration; callers0 |
| H.ProcessOwner construction / product attach integration | 0 /0; dormant parameter/type/method use exists |
| L holder construction / product initialization mediation | 0 /0; dormant holder consumers exist |
| V identity construction / product attachment mediation | 0 /0; dormant attachment support exists |
| SDK slot adapter writes | 6 own-proxy +6 compare-own null branches, dormant support, not additional raw Activity installs |
| Current callback families | 17 raw implementations M4627–4793; corresponding dormant mediated port exists |
| Current SDK init / physical attach | M2428 /2458–2464; no product H/L/V identity integration |
| KNApplication | super9 → install10; issuer/accessor calls0 |

No production H/L/V owner can be inferred from tests or a dormant method signature. Existing coordinator/B accessors are not C accessor invocations. No alternate clean C production constructor or latest-attempt registry was found in the reviewed call chain.

## 7. Atomic enablement and intermediate builds (questions 24–25, 28–30)

One reviewed enabled build must include the following **together**, with separately granted execution/product-policy authorization:
1. Sole startup issuer after KNApplication.super.onCreate, before KNSDK.install; fresh-process topology revalidated; failure keeps guidance admission closed without retry.
2. Same canonical process C/Pco/H-owner/L-holder custody, no alternate realms/test fixtures.
3. Actual H lifecycle, serialized L init/reinit and physical V attachment/invalidation integration.
4. Common pre-M4486 request admission, frozen mode/input/options, exact root registration and P.prepare before guarded H/O mutation.
5. Original async producer custody, failure/no-entry debt accounting and exact one-way onward transfer.
6. Sealed epoch, sole exact proxy six-slot install/arm and complete 17-family effect mediation.
7. Same endpoint final INIT entry/freshness and deletion of raw INIT/fallback.
8. Raw NEW prevention with explicit refusal, direct Activity delegate removal, no alternate starts.
9. FIRST-gated owner/UI/input commit; exact cancel/lifecycle/reinit/view/option-writer rules.
10. Source regression gates plus implementation/independent verification for all above; startup placement and dependency/manifest topology rechecked at enablement.

Dormant context/core/adapters/tests may land earlier only when genuinely unreachable by product, issuer caller0 and current raw path unchanged. A feature flag or unused class name alone does not prove dormancy. This is staged landing, not staged partial activation.

| Intermediate state | Decision |
| --- | --- |
| A. Current issuer core exists, caller0 | Safe dormant within existing bounds; raw app still not mediated. |
| B. Context/custody support exists, no product consumer, issuer0 | Safe dormant; lookup never issues. Do not claim product enforcement. |
| C. C issued FREE while raw start/delegate path reachable | **Forbidden.** Raw escape can leave C FREE for another attempt. |
| D. Partial proxy/direct Activity mix | Unreachable preparatory code may exist; active mixed ownership forbidden. |
| E. enterInit product wired while C remains UNKNOWN | prepare/entry deny vendor0; expected product break, not a releasable integration. No raw fallback. |

Strict one-escape means even accepted INIT, normal return, ended, cancel, release, reinit or recreation never permits another escaped attempt in the same C. This remains insufficient for final V1 and is not approved as a finished navigation product. NEW vendor clarification remains deferred; this audit does not reopen it.

## 8. Design closure versus residual implementation

The chronology and identity contracts are ready to implement in bounded dormant stages. Residual production writer mediation remains **OPEN**: canonical owners must actually be wired, all lifecycle/attachment/cancel/input writers must obey them, raw starts/delegates/effects must be eliminated together, and final activation must be independently verified and authorized. No Boolean “admitted”, marker allocation, context accessor, source audit or successful holder construction is a substitute.

No new defect is asserted against D272 or the closed D239–D270 dormant bounds. In particular, root registration before prepare is intentional, H claim after prepare is now supported, and onward endpoint transfer after producer retirement is intentional. These resolve the key sequencing questions without repeating the old missing-proxy design audit.

## 9. Preservation and verification

D272 issuer core CLOSED bounded; D268-F1 CLOSED bounded. INIT D252 READY bounded + D267/D269 + D270 PASS bounded. NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.

Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; issuer product callers0; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Production activation ready NO. Strict one-escape remains insufficient for final V1.

D274 modifies only this audit and new prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical content is preserved. Source/test/Gradle/Manifest/workflow/backend changes0. Test/build/CI/rerun/vendor/native/provider/device/emulator executions0. No new test PASS is claimed; verification is source inspection and docs-only diff/publication verification.

## 10. Exactly one NEXT EXACT TASK

**GPT-6 Sol / Medium — DORMANT CANONICAL GUIDANCE PROCESS CONTEXT (CANONICAL C / FACTORY COORDINATOR / HOST OWNER / SDK LINEAGE HOLDER) CORE + DETERMINISTIC TESTS ONLY**

Implementation contract, not implemented here:
- Add one SDK/Android-free internal process-context class, suggested name LegacyGuidanceProcessContext, with private construction and four fixed val references: ownership, admission, hostOwner, lineageHolder.
- Its zero-argument dormantProduction accessor returns one lazy context per actual process. Production construction uses exactly C.dormantProduction() and Pco.dormantProduction(), plus one H.ProcessOwner and one L holder allocated once for that context. Never create another C/Pco production realm.
- No Activity/O/W/G/trip/V token, root, claim, Attempt, “latest”, raw capsule or registry is stored in the context. V stays per Activity attachment domain. No method issues clean baseline, prepares, begins launch, initializes SDK, attaches a view, submits work, installs delegates, invokes vendor, performs cleanup or resets an owner. Context retrieval is identity composition only.
- Do not add a second prepared/admission state machine: future request custody uses existing P and OriginalRootLaunchCustody under §§2–5. The context merely closes missing canonical process dependency custody. MainActivity/KNApplication/lifecycle/product callers remain0 and issuer remains0.
- Provide only a narrowly named isolated test factory owning freshly isolated test dependencies (C existing isolated UNKNOWN fixture ownership, Pco.isolatedTest, fresh H owner/L holder), never a targetable production replacement or clean issuer. It must not expose the UNKNOWN fixture's issuance method through context. No configurable production resolver/Boolean or external callbacks.
- Deterministic tests: repeated production accessor returns identical context and exact canonical C/Pco; production C stays UNKNOWN with rejected prepare; stable H/L references per context; isolated contexts have distinct C/Pco/H/L references and do not affect canonical state; foreign holder/host identities fail existing core checks; API has no issue/reset/prepare/latest/raw-retention surface. Never call the global production issuer in tests; no SDK/Android execution.
- Scope one new context source, its focused unit tests and minimal provenance/status docs. Preserve existing source/test contracts. No MainActivity/KNApplication/Gradle/Manifest changes, no product wiring, no new endpoint/receipt/core rollout, no startup call and no vendor activation. Normal implementation verification belongs to that separately started Sol task; none is run in D274.

This is the earliest missing process identity owner, narrower than rebuilding per-request custody that already exists. Future activation work listed above is not an additional NEXT task. Follow-up NOT STARTED. STOP.
