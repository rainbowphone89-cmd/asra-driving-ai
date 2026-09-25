# D-172 — Guidance first-start association-only helper placement / evidence audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## Verdict and evidence boundary

**Verdict B — concrete helper-design blocker YES: O.onGuidanceStarted can return true after its final counter-exhaustion invalidation has cleared the association it just made. Existing O APIs sufficient as-is: NO for the required success-result contract; an O state-machine split is still unnecessary.** The helper placement/order below is selected conditionally, but implementation must wait for this smaller Boolean-result repair. No implemented ingress, production lane guarantee, SDK provenance, presentation permission or runtime authorization is claimed.

The first remote-main gate matched **14a7c854ee97b7562261e75428843325895dc061**. Its parent is **832735d3a5da35863c565cda9320b7093159997c**; its four changes are documentation only. The latter has parent **d113ed772d97aa834ff0bde24b90e81ac8d57838**, the expected two-file D170 implementation. Mandatory documents were fetched in prescribed order at the guarded immutable head; current authoritative prefixes and relevant historical contracts were read, followed by O/H/C/E, related tests and MainActivity seams. Fresh complete tree is untruncated with no AGENTS.md. Fresh scan covers all34 main Kotlin files and27 test-source Kotlin files (26 Test.kt plus one fixture).

Notation: O = action/ActiveGuidanceSnapshot.kt; H = action/LegacyHostGeneration.kt; C = action/LegacyGuidanceOwnership.kt; E = action/LegacyGuidanceDelegateEpoch.kt; M = MainActivity.kt. Anchors refer to guarded head. Source deductions, inherited CI, and future requirements are separate. No Kotlin/test edits, test/build/CI execution, SDK/provider/device work, AWS/secrets/quota action or product wiring occurred.

D166 bootstrap/no-reuse/start mediation and D167 proxy/weak endpoint choices remain unchanged. In particular, all app H/claim/V/L transitions, E loss/end/revoke, and O mutation participating in this future protocol must use the same app delivery lane. Unexpected off-lane ingress rejects without queueing raw payloads or waiting. Current raw app does not enforce that protocol. This audit does not silently use the raw app as evidence of an already serialized production integration.

## 0. Earliest concrete blocker: false successful association at counter exhaustion

This is separate from E's association-true/loss publication window. It happens **inside the deterministic O mutation on the selected serialized lane**, with no SDK callback, worker, race, foreign identity or retarget needed.

Source chain: O1782 calls invalidate("MATCHING_GUIDANCE_START"); O2315–2318 invalidate calls advanceCounter(observationGeneration). At a value >= Long.MAX_VALUE - 1, O2237–2242 advanceCounter calls failLiveCounters and returns null. O2245–2264 failLiveCounters sets liveCounterExhausted=true, continuity=LOST, guidanceStartObserved=false, pendingLaunch=null, boundGuidance=null, latestLocation=null, routeBindingOpen=false and retires local live state. invalidate then returns, but **O1783 unconditionally returns true**. H's Applied(true) therefore retains the exact LaunchClaim. E has no knowledge of O's internal counter failure and can accept association receipt and activate presentation after a true C.observe.

Exact source-derived deterministic schedule (NOT run in D172):

| Step | Exact state / call | Source consequence |
|---|---|---|
| 1 | Valid original H/opaque LaunchClaim/O pending launch and exact trip; installed, armed, consumed E, no loss/end/revoke | All normal first-start identity predicates pass |
| 2 | With no live lease/attempt/open event, use existing O.seedLiveCountersForTest to set only observation=Long.MAX_VALUE-2; leave other counters safely small | Valid test seam constraints at O1637–1669; pending launch/trip and H claim are preserved |
| 3 | E.claimFirstStart succeeds, O.beginLiveEvent opens scope | observationGeneration advances to Long.MAX_VALUE-1 without exhausting; pending launch remains valid |
| 4 | Read valid matching copied trip/goal/vias/options; post-read freshness and H checks pass | No external loss or required-read failure |
| 5 | H.bind calls isCurrentPendingLaunch=true, then onGuidanceStarted | Safe live-event/guidance counters advance; O temporarily sets BOUND/start=true and pending=null |
| 6 | Final invalidate at O1782 tries advancing the observation counter already at MAX-1 | failLiveCounters clears BOUND/start evidence, but onGuidanceStarted still returns true |
| 7 | H receives true | Applied(true), exact LaunchClaim retained despite failed final association state |
| 8 | Naive helper reports E association success, C START, E commit | C history and E ACTIVE can be created although O returned with LOST/no bound guidance |
| 9 | finally endLiveEvent | Balances depth only; cannot repair the false-success report |

This is source proof, not a newly executed fake test or evidence that a real process accumulated 64-bit event counts. The existing counter-seeding seam makes a deterministic future regression possible without astronomical work. The first-start API contract and existing overflow guards do not exclude independently exhausted observation counters. Imposing a new hidden “counters sufficiently small” precondition would evade the selected fail-closed contract. Existing LivePlanningInputLeaseTest.observerAndLeaseCounterExhaustionFailClosedWithoutWrap tests lease/event/launch exhaustion, not this final onGuidanceStarted observation invalidation.

Why this blocks this helper: H/E/C cannot distinguish a returned true with a surviving association from this true with internally erased state. The public isCurrentPendingLaunch predicate is false for both successful BOUND and failed LOST; it cannot repair that ambiguity. O.capture requires additional SDK reads under O's monitor and may mutate continuity, so it is not a safe association-success receipt or a minimum replacement predicate. The helper must not inspect private fields, repeat association, introduce a second O ledger or treat H claim retention as O proof.

This is **not** D167's accepted completed-association→later external loss retaining history: O has already cleared its start and binding before its own Boolean operation completes. No E loss/end/revoke was reported, so current E can even activate presentation. The helper never forwarding by itself does not make an incorrect success receipt acceptable to the later proxy.

**Minimum prerequisite:** keep O's existing failLiveCounters behavior and make onGuidanceStarted report false if its association has been invalidated/exhausted before return, including the final invalidate. Preserve normal true, all existing false/destructive mismatch semantics, counter no-wrap/absorbing failure and the public API shape. No state-machine split, epoch receipt relaxation, H/C change, counter reset or SDK integration.

Future narrow regression: reproduce the above with real O and existing counter seed; assert false, LOST/no start/bound evidence and balanced event scope. Under actual H.bind, assert Applied(false) and exact claim retirement. Contrast the last non-exhausting observation boundary and ordinary success with exact claim preserved. Retain guidance/event counter exhaustion and mismatch regressions. If checking E/C downstream, execute real conditional orchestration in the test harness and assert no association receipt/C START/presentation on false; do not claim a production helper exists. No test or repair is performed here.

## 1. Existing bridge cannot be the future protocol

O2461–2482: beginLiveEvent → SDK read → onGuidanceStarted → unconditional forward → Boolean return → finally endLiveEvent. There is no post-read H/E gate. M3292–3299 checks false only after that forwarding has happened. Even forward={} cannot insert the missing recheck or return exact ingress identity.

O1740–1783 onGuidanceStarted is destructive: invalidateLiveAuthority first; retired-trip refusal; exact pending trip/goal/stops/options checks; mismatch calls loseContinuity; success advances guidanceEpoch, sets guidanceStartObserved, transitions PENDING→BOUND, records boundGuidance/start configuration, clears pendingLaunch, resets location/route and opens route binding. O2321–2332 loseContinuity clears pending/bound/start/route/location evidence. Neither this method nor bindPendingTrip/failPendingLaunch is a harmless eligibility probe.

**Wholesale reuse of guidanceStartedEvent: NO.** Keep its existing product behavior unchanged in this documentation task. Do not rewrite the current bridge while implementing the later dormant helper unless separately authorized.

## 2. Placement comparison and selected API shape

| Candidate | Source-backed assessment |
|---|---|
| New orchestration inside ActiveGuidanceObservationState | Would mix E/C/H identity and lifetime with the existing observation state and its retained fields; no need for private O access because required methods already exist |
| Another class beside ActiveGuidanceReadOnlyCallbackBridge in ActiveGuidanceSnapshot.kt | Mechanically possible, but gives the large observation file a new cross-core orchestration dependency; the old bridge's forward-oriented surface is deliberately unsuitable |
| Separate action helper between exact H and O | **Selected.** Existing internal visibility permits calling begin/end, public O association/pending predicate, internal H/C/E without Android/SDK imports; independently testable and does not split O |

Future file: **app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceFirstStartAssociation.kt**.
Future declaration: **internal object LegacyGuidanceFirstStartAssociation**, with one internal synchronous **associate** entry point. No constructor dependencies, mutable singleton state, monitor, registry or retained host fields.

Conceptual signature shape, not implementation: associate(fixedEpochBinding, exactOriginalInvocation, readObservation, readAppFreshness) → Outcome. The binding supplies the same E, C, Attempt and sealed Identity used at reserveBySealing; it is fixed for the invocation, never inferred from inspect().phase or rebuilt from scalar generations. The invocation supplies exact H.ProcessOwner/H generation, opaque nonnull H.LaunchClaim, exact LegacyRoot, original host, original ActiveGuidanceObservationState, exact original trip reference and original guidance/view/lineage identity evidence. Future trusted endpoint/context assembly must pair the raw references with the app markers once, as D166 §3 specifies; markers alone do not authenticate raw objects. No public arbitrary-tuple factory, currentActivity lookup, B fallback or alternate realm.

Arguments and copied observations exist only on the synchronous stack. The object retains nothing. In particular no raw host, Activity, view, trip, guidance, O, closure or invocation container is put in an Outcome, E, C, global list or deferred action. A later real proxy still holds only its weak exact-A endpoint; this helper does not implement that endpoint. No need to create a reusable host-owning helper instance.

readObservation is an invocation-local outside-lock SDK-read seam, whose implementation remains outside this file. readAppFreshness is an invocation-local read of app-owned lane/attachment/lineage evidence, not a vendor getter, mutation or forwarding function. It reports exact original identities, never chooses replacements. Both seams may be faked; neither is retained or invoked from H.bind. Copied collections must be detached ordinary lists of immutable scalar projections, not lazy vendor-backed lists or arbitrary implementations whose equality runs SDK/user code under H/O.

Outcome has a private constructor and an exact epoch/StartClaim association when a claim exists; failure before claim explicitly has no StartClaim. Suggested small code set: CLAIM_REFUSED, REQUIRED_READ_FAILED, FRESHNESS_REFUSED, HOST_REFUSED, ASSOCIATION_FALSE, MUTATION_FAILED, RECEIPT_REFUSED, OBSERVE_FAILED, HISTORY_COMMIT_FAILED, HISTORY_COMMITTED. Preserve H.Refusal or an app-freshness reason as bounded detail, plus separate associationSucceeded/historyCommitted facts where needed. No raw Throwable graph or SDK payload. Outcome is **not a delivery token**. Another host/B cannot feed it into association or obtain presentation from its status.

The helper privately owns the newly minted StartClaim until it completes. It never supplies that claim to the read/freshness callbacks and never accepts a caller-provided StartClaim to resume. This matters because there is currently no public E.startStillCurrent(claim) method: the exact claim is known by local custody, one-shot allocation and no replacement/reset path, while E.inspect supplies immediate local status/flags. Under the selected lane, check IN_PROGRESS, installed/armed, !revoked, !cleanupFailed, lossMask=0 and !ENDED immediately before mutation. This is not general authority from a diagnostic snapshot or permission to carry it across a post. A new E query is not required for this narrowly confined helper; broad concurrent/resumable use would require another design.

Allowed side effects: claim/reject/association/history state, original-owner event bookkeeping and exact guarded O association. No forwarding parameter exists. No view callback, guidanceActive, safeDrivingAfterCancel, UI/button/text/audio/TTS mutation, ordinary route/location handler, TerminalTail, root settlement, readiness, permit, FREE or reuse transition.

## 3. Exact future order

1. Verify invocation-local off-lane/identity/outer-lock preconditions without SDK getters or O mutation. Exact original host/claim/root/owner and app V/L must be current. A caller must not invoke this entry from inside an H/O/C/E monitored callback. In particular do not embed it inside O.capture: that existing method reads SDK under O's monitor (O1848–1856). Reject an inherited O monitor at entry rather than creating O→H nesting.
2. Call **E.claimFirstStart()**. Its C exact-consumed query runs before E.lock (E197–204). Failure means SDK getters0, begin/end0, H.bind0, O mutation0, C START0, forwarding0. Concurrent/duplicate/reentrant contenders get no second claim or wait.
3. Keep exact successful claim private; validate local IN_PROGRESS and original app freshness immediately before beginning. Call captured **O.beginLiveEvent("GUIDANCE_START_ENTRY")**; open the try/finally scope on that exact O. Begin increments depth, clears current copy ticket, advances live-event sequence, retires live lease/profile operations and invalidates observation generation (O1574–1584). It is mutation, so putting it before StartClaim is forbidden.
4. Invoke readObservation outside E/C/H/O monitors. Freeze the needed scalars/list projections outside monitors. The event remains open across every getter, so reentrant planning cannot issue a half-observed live lease.
5. Validate required reads; recheck E's private current claim/local state, C's exact fixed consumed tuple and original app H/claim/root/owner/V/L/guidance facts after the last external read/copy seam. No diagnostic permission may survive another seam. Read or freshness failure permanently closes the first claim, with no association/C START.
6. Call **H.ProcessOwner.bind** with exact original generation, opaque LaunchClaim, root, host and O. The fixed internal mutation checks **O.isCurrentPendingLaunch(claim.launchGeneration, exactOriginalTrip)** and, only if true, calls **O.onGuidanceStarted** with the frozen trip/goal/vias/configuration. No getter, forwarding, post, wait, arbitrary client lambda or E/C operation belongs inside this mutation.
7. Refused/false/throw: typed permanent rejection; no C START. H false/throw retirement semantics below apply. Preserve any already-made original O mutation; no rollback and no B mutation.
8. Applied(true): immediately call **E.recordAssociationSucceeded(the private exact claim)** after H.bind has released its monitor, with no external seam in between. Current E represents this receipt by exact claim plus ASSOCIATED state, not a separate receipt class.
9. Only after receipt acceptance, call **C.observe(exactAttempt, exactIdentity, START_OBSERVED)** outside E/H/O monitors. Do not reselect a token or use NORMAL_RETURN to probe authority.
10. Call **E.commitStartHistory(claim, observed)**. observed=false yields OBSERVE_FAILED, no presentation/retry; true may commit exact history even if loss/end/revoke has subsequently latched. An unexpected commit refusal remains failure; preserve the fact that C may already contain history, revoke further ingress, and do not claim rollback.
11. Return claim-bound outcome; **finally O.endLiveEvent() exactly once** for each successful begin, on the originally captured O even if host has since gone stale. No H reacquisition is needed for balancing.
12. Future proxy/HostIngress, outside this helper and after its finally, must independently recheck actual E/H/claim/V/L and obtain eligible delivery before presentation. HISTORY_COMMITTED alone grants none.

Failure mapping into current E: required read failure uses REQUIRED_READ_FAILED; H/freshness/association/mutation refusals permanently reject an IN_PROGRESS claim using ASSOCIATION_FALSE with richer cause retained in Outcome. After ASSOCIATED, use commitStartHistory(false) for failed C observation. A defensive unexpected state cannot be reopened; revoke and preserve uncertainty. Do not enlarge E's enum just to duplicate helper diagnostic causes.

## 4. Required SDK read validation

M450–498 reads guidance.trip, routes, goal, vias, passedVias, route configuration/options and remaining diagnostics. M599–611 converts caught Throwable into READ_ERROR. Checking only an outer exception is insufficient.

| Input | Future first-association rule |
|---|---|
| Trip | tripReadState VALUE, tripPresent true, nonnull tripLocalReference === captured original trip; guidance argument tied to original guidance marker. Mutable trip equality is not callback provenance |
| Goal | Outer VALUE; readable supported scalar target projection, including coordinates and nullable identifying fields; no nested READ_ERROR. Compare with the original pending manifest through O, not with a reconstructed destination |
| Vias | VALUE: detached ordered scalar POIs, readable supported projections, exact manifest list match through O. SDK_NULL: accepted only when O's recorded stopsExplicitlyEmpty is true. READ_ERROR and UNSUPPORTED do not establish vias evidence and reject before destructive association |
| Requested options actually used by O | routePriority and routeAvoidOptions (O1756–1758; M587–588). READ_ERROR rejects. Present values must match the original pending requested values; disagreement returns ASSOCIATION_FALSE. SDK_NULL/UNSUPPORTED have no value to contradict and remain the explicitly bounded unknown/default evidence accepted by D167/O; they do not prove the provider applied a default |
| Other configuration | routeConfiguration/useMultiRoute are stored in the start configuration but are not matching predicates in onGuidanceStarted. Preserve their read states; do not assert a complete effective configuration or broaden association into live-planning admission |
| Passed vias, routes/key, remaining diagnostics | Not additional owner-identity predicates of onGuidanceStarted. No live-route envelope is minted. A failed route read that removes option evidence must retain the resulting unknown/read-error distinction, never synthesize matching values. Remaining distance/time failure alone is not owner mismatch |

For a readable but wrong trip/goal/vias/option, fail closed. Exact-trip mismatch can be rejected before H.bind; readable goal/stop/option contradiction may be delegated to the fixed O association so its established continuity-loss behavior is retained. Outcome distinguishes unreadable input from false association.

No new requirement that all diagnostic fields be VALUE. No SDK_NULL-vias-to-empty conversion without the original explicit-empty manifest. Unsupported POI identity fields are not substituted with empty strings. Current supportedProjectionComplete (O56–63) provides the supported target predicate; equality of two READ_ERROR wrappers must never count as identity proof.

## 5. Post-read guards and H result mapping

**Before association:** exact private StartClaim/E IN_PROGRESS and active local flags; exact C consumed tuple; original H process/generation active; exact LaunchClaim/current root; original host and O; original V attachment and SDK L; original guidance/trip mapping; not ended/revoked/lost. V is required even for association because E identifies one attachment, not merely for later painting. H.bind performs the final atomic H/current-claim/root/host/owner check. App V/L facts are checked on the same lane immediately beforehand. No scalar claim reconstruction or null-claim bypass.

**Only later presentation:** COMMITTED/ACTIVE delivery grant; separately current host/view callback endpoint; recheck after external view call before each UI/audio/flag effect. First-start helper does not need route/location ordinary tokens, voice state, B readiness, SDK idle or root terminality. isCurrentPendingLaunch is a pre-bind predicate only; it correctly returns false after PENDING→BOUND and must never be an ongoing active-callback predicate.

| H result | Helper mapping | O association call | H claim |
|---|---|---|---|
| Refused identity/host/owner/process/root/current claim | HOST_REFUSED with exact H reason | 0 | Refusal itself does not universally retire a still-current claim; preexisting lifecycle/supersession may already have retired it. Never retire a different valid claim |
| Applied(false), including pending predicate false | ASSOCIATION_FALSE | 0 if pending predicate false; otherwise exactly1 returning false | Retired by H.mutate |
| Refused(MUTATION_FAILED) | MUTATION_FAILED | May be partially executed | Retired by H.mutate; unknown partial O work retained |
| Applied(true) | Record exact association receipt, then history path | Exactly1 | Original opaque LaunchClaim preserved |

Read/freshness refusal before H.bind rejects the E claim but does not fabricate H retirement. No automatic H.fail cleanup is inserted: it mutates O and is not a stale-state probe. Explicit lifecycle/claim retirement remains the original owner's separate responsibility. Loss of V/L alone need not null H.currentClaim; E and exact attachment/lineage gates still deny all effects.

H172–189 mutate verifies eligible identities and currentClaim under monitor, invokes the deterministic mutation, retires on false or exception, retains on true. O has no H import or call. H→O is the documented order (H5–8); no new O→H path is needed. O's association/invalidations call scalar state work and local operation retirement, not monotonicNanos/liveClock, SDK readers, Activity callbacks or the test CAS hook. B operation retirement here closes existing local mailboxes/phase/comparator state; it is not a B request or permit.

## 6. Association-true/loss window: source proof and limit

E207–212 recordAssociationSucceeded currently refuses an exact IN_PROGRESS claim if revoked, lossMask != 0 or ENDED. E221–235 commitStartHistory accepts an already ASSOCIATED exact claim across subsequent loss/end/revoke and does not activate presentation then.

Therefore **arbitrary-thread H.bind(true) → E.lose → recordAssociationSucceeded would lose the unrecorded receipt**. D169 documented that conservative boundary. It must not be described as supported all-thread completed-association history. This audit does not change it.

For the **selected serialized app lane**, the proposed segment from the last freshness check through H.bind → recordAssociationSucceeded → C.observe → commitStartHistory contains no SDK read, external callback, queue, yield, logging callback, wait or test hook. The fixed H mutation invokes only current O methods on detached data. H release is not a message-loop pump. C.observe and E methods execute bounded core state work without supplied code. Merely releasing H or acquiring E does not run another same-lane task. Local retire helpers likewise do not invoke a callback. Thus a lane-delivered HOST/VIEW/CLAIM/LINEAGE loss cannot interleave in the true→receipt gap; a queued loss runs before that segment or after it. A synchronous nested loss can occur during SDK getters/freshness seams, where the post-read guard stops association, not during the fixed deterministic association.

**Concrete true/loss API prerequisite: NO under this contract.** Do not insert a “check freshness” callback, observer hook or diagnostic logger between Applied(true) and receipt publication; that would create precisely the missing window. Do not enable worker-thread H/O/E mutation and call it the same protocol. Off-lane writers are an integration violation, not lane serialization supplied by E's synchronized keyword. Raw product still has unmediated paths (for example M3192 bindPendingTrip on factory callback); this is why no product enforcement is claimed.

Completed exact association history can remain after later loss: receipt exists before the next allowed loss seam; E.commit supports loss after receipt, and C retains exact historical START regardless of current host/lineage. Where fakes deliberately inject loss after receipt but before observe/commit, history survives while delivery is denied. This is a robustness bracket, not evidence that production has such an external seam. A fake “loss inside association” via an arbitrary mutation callback is outside the selected production mutation body; distinguish it from real read reentry.

## 7. Loss schedules and claim lifetime

The table applies independently to **HOST, VIEW, CLAIM and LINEAGE**, with dimension-specific H retirement below. “O association0” does not erase begin/end bookkeeping or an independent lifecycle clear. “History1” means conditional on accepted true association and successful fixed C.observe; it never means presentation. The helper's forwarding count is0 in every row.

| Loss point | O association | C START history | Presentation after loss | Retry | Claims |
|---|---|---|---|---|---|
| A before StartClaim | 0 | 0 | NO | No admission while loss; E loss absorbing | No StartClaim; H lifetime follows loss kind |
| B after claim, before begin | 0; no begin if detected there | 0 | NO | NO | E reject; H not automatically retired by helper |
| C during SDK read | 0; scope open then finally closes | 0 | NO | NO | E reject; no reentrant second claim |
| D after read, before H.bind | 0 when recheck sees loss | 0 | NO | NO | E reject; H refusal may already reflect retirement |
| E inside deterministic H association | Same-lane interleaving unavailable. Loss-before wins refusal; association-before completes its segment | 0 on refusal; otherwise1 | NO once loss processed | NO | H false/throw retires; true preserves until real loss |
| F immediately after H.bind true | No allowed same-lane seam before receipt; O1 already completed | Normal contiguous path1 | NO once later loss processed | NO | Exact E claim; H true retained |
| G before epoch receipt | Same no-seam result as F. Artificial off-lane loss makes current E refuse receipt; no rollback | 0 if receipt refused | NO | NO | E permanently blocked/rejected, not reset |
| H after receipt, before C.observe | O1 retained |1 permitted on exact tuple despite loss | NO | NO | E may commit history; H lifetime independent |
| I after C.observe, before commit | O1 retained | Already1; never undone | NO | NO | commit true may retain history; defensive failure no recovery |
| J after history commit | O1 historical; independent lifecycle may later clear O |1 remains | NO; final delivery guard rejects | NO | No duplicate association; E loss absorbing |

B and D are meaningful pre-mutation checks; on a real no-seam lane a queued loss cannot spontaneously interleave there either. They are tested by delivering it at the preceding allowed seam or by explicit core brackets, without pretending a post/yield was added.

| Loss kind | Required app handling | H LaunchClaim retirement |
|---|---|---|
| HOST | Publish E.HOST loss before further effects; exact H inactivity/invalidation/clear; C host-loss history as appropriate | H clearLifecycle sets currentClaim=null; missing host reference alone may only make H unavailable, not manufacture clear receipt |
| VIEW | E.VIEW loss; original attachment unusable forever for this epoch; never retarget to new V | Not automatic in H; retained claim does not override E/V refusal |
| CLAIM | E.CLAIM loss when exact original claim retired/superseded | Already retired/replaced through H; never recover via scalar generation |
| LINEAGE | E.LINEAGE loss and exact C lineage invalidation; no raw guidance rebind | Not automatically removed by C/E; H claim alone grants no L authority |

E.revoke is absorbing. claimEnd latches ENDED before terminal effects, including before first-start completion. During read, end/revoke blocks association; after recorded true receipt, history can finish without reopening presentation. No ended callback implementation is assigned to this helper. A truly external effect already executed cannot be undone; no history before association true, no duplicate retry, no root success/FREE.

## 8. Lock graph and finally

```mermaid
flowchart TD
  Helper["Association helper: no monitor"]
  C["C monitor: exact query / history"]
  E["E monitor: claim / receipt / commit"]
  H["H monitor: exact bind"]
  O["O monitor: deterministic state"]
  Helper --> C
  Helper --> E
  Helper --> H
  Helper --> O
  H --> O
```

Edges are acquisitions, not simultaneous ownership by Helper. C and E calls return before the next acquisition; E's consumed query releases C before E.lock. No E→H long operation or nested C↔E acquisition. SDK read runs between completed monitor calls, outside all four. External view/UI under helper locks0; SDK read under E0/C0/H0/O0. H→O is the only H/O nested edge; O→H0 on this selected call graph. Existing O.capture is explicitly excluded as an enclosing invocation; existing unrelated read APIs are not being certified lock-free.

begin/end touch the captured O directly after guarded eligibility; H invalidation afterwards does not change which owner must be balanced. finally runs for read throw, required-read rejection, post-read refusal, H refusal/false/mutation throw, receipt refusal, observe false, commit failure and loss/end/revoke. Count successful begin calls and require exactly one end for each, including counter-exhaustion return from begin. Before claim/begin refusal means no end. No second end in a catch. Fatal interruption/process death cannot be turned into evidence of a completed finally.

Finally only reduces the original event depth (O1631–1634). It cannot forward, query a replacement host, retry, invent C success, settle a root or free reuse. Reentrant read testing must show live planning is blocked until this scope closes.

## 9. Existing O methods and evidence qualification

| O API | Use in the selected helper |
|---|---|
| beginLiveEvent / endLiveEvent | Existing balanced exact-owner bookkeeping, after StartClaim; do not route final end through freshness-refusable H |
| isCurrentPendingLaunch | Read-only exact generation/trip predicate inside H.bind before mutation; never post-bind active permission |
| onGuidanceStarted | Existing deterministic association with frozen data; false/throw is permanent first rejection |
| bindPendingTrip | Existing earlier trip preparation only; invalidates live authority before checking, so never use as recheck |
| failPendingLaunch | Existing explicit original launch failure only; invalidates before checking, so never use as stale probe |

Existing methods provide the required normal first-start association boundary, but §0 disproves sufficiency of their current success Boolean at final observation-counter exhaustion. Thus existing O API sufficient as-is: NO; after the narrow result repair, no new O API or state split is indicated. Observation state itself fails closed; its returned success indication does not. No SDK snapshot/capture call is a suitable post-bind workaround.

Existing test review: ET08 competes real two-thread StartClaims, ET09 invokes fake reentry, ET11/12 split association/history, ET14/15 bracket the receipt with all four losses, ET20 ends after recorded association, CT43–46 establish exact consumed query. These do not test a real O/H/helper chain or force loss in the no-seam region. H tests cover exact identity, lifecycle refusal, claim preservation/retirement source rules and monitor-free external effects; O/LivePlanningInputLease tests cover destructive continuity and event balancing. Those are ingredients, not executed helper evidence. No test was rerun.

## 10. Future deterministic fake matrix

Deferred helper evidence after the §0 prerequisite, not the selected immediate successor: one future helper test file; no promised @Test count. Use actual H/O/E/C with app-owned fake identities and copied observations where possible. Test-only controlled refusal seams may exercise otherwise unreachable defensive observe/commit branches; label those injected evidence, do not mutate production Attempt internals or enable a test-clean realm in product.

| Group | Required future evidence |
|---|---|
| Claim first | Disabled/PREPARED/foreign/off-lane/current-lost refusal gives SDK read0/begin0/bind0/history0; concurrent winner exactly1; duplicate/reentrant read callback attempt does not read or begin |
| Required reads | Actual throwing fake getter; outer and nested goal/vias READ_ERROR; wrong trip; SDK_NULL vias empty versus nonempty manifest; unsupported vias; contradictory options; option unknown/default explicitly distinguished; diagnostic remain error alone does not reject |
| Freshness | For each HOST/VIEW/CLAIM/LINEAGE loss in read/freshness seam: O association0, no C history, reject once, no B mutation, finally balanced. Exact wrong process/root/owner/claim refused |
| H false/throw | Pending predicate false and actual O contradiction; H claim retired; deterministic fake mutation failure is separately labeled, no arbitrary production callback installed |
| Success | Actual O association exactly1, pending→bound, H exact claim remains usable in effectAtDelivery; receipt before observe before commit; no scalar replacement |
| Defensive history | Inject observe=false and commit refusal; no forwarding/retry/rollback/FREE; distinguish C history already written from E commit failure |
| Loss ordering | Every dimension pre-mutation versus post-receipt; post-receipt history allowed/presentation denied; queued same-lane loss does not execute inside bind→receipt segment. Artificial off-lane gap demonstrates current refusal, not supported production semantics |
| End/revoke | Reentrant end/revoke during read stops association; post-receipt end/revoke allows only history; ENDED absorbing; later duplicate no retry. “During deterministic association” is no external seam in production, not a fake hook promoted to product fact |
| Finally | Every named failure/success branch and reentrant read balances exact original owner1:1; original host invalidation cannot skip end; no claim means0:0; observation live planning blocked during scope |
| Locks/retention | Assert fake SDK/read callbacks outside E/C/H/O monitors; no enclosing O capture route; inspect fixed H→O lambda and transitive local retire work; no stored closures/raw graphs; returned Outcome contains only bounded identity/status |
| Zero effects | Helper forwarding/UI/audio/root/B counts always0; view attachment and lineage refusal cannot retarget; current raw bridge behavior unchanged |

A deterministic throwing mutation seam, if needed for coverage, must remain test-only and model only owner-state failure; do not expose a general production H mutation hook. Source inspection is still necessary because same-thread reentry alone does not prove a Java monitor was absent. Fakes do not establish actual Kakao callbacks, SDK drain, physical lifecycle or vendor provenance.

## 11. Fresh product inventory and inherited tests

| Surface | Fresh state |
|---|---|
| C product caller / E product caller / first-start helper |0 /0 /0, helper unimplemented |
| MainActivity / KNApplication E references |0 /0 |
| H/O/adapter/coordinator/B epoch wiring |0 |
| Direct Activity delegate setters |6, M3227–3232 |
| INIT / NEW_DESTINATION |1 /1, M3261 /3255 |
| Direct startWithTrip / startWithoutTrip |0 /0 |
| Legacy / dormant B / total factory expressions |3 /1 /4, M725/761/3171 and BOnlyRealFactoryBridge121 |
| Canonical production guidance ownership |UNKNOWN_BASELINE |
| Product no-reuse / app-wide once |NOT ENFORCED / OPEN, NOT ENFORCED |
| SDK idle / real-call authorization |NOT PROVEN / NO |
| G6-ACTIVE / G6-EXEC |OPEN / OPEN |
| planning_dispatch / Fuel |false / OFF |
| versionName / versionCode |0.5.21 /50 |

Fresh counts unchanged: C46, E36, combined focused82; Android @Test591; unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36); relevant546. FuelStationEvidenceAdmission remains relevant. No helper tests exist or were run.

Inherited D170/D171 exact-head CI: d113ed772d97aa834ff0bde24b90e81ac8d57838; run36171494745/job108191858378; Model479/479 PASS,0 FAIL; Android full unit PASS; debug build PASS; artifact upload FAIL — storage quota; overall workflow FAILURE. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** This audit does not rerun or newly claim independent CI execution; no separate local focused/relevant-only PASS.

## 12. Exactly one successor and STOP

**NEXT EXACT TASK: GPT-6 Sol / Medium — OBSERVATION FIRST-START ASSOCIATION COUNTER-EXHAUSTION FALSE-SUCCESS REPAIR + DETERMINISTIC FAKE TESTS ONLY.**

Repair only O.onGuidanceStarted's false-success counter-exhaustion result and add the narrow deterministic evidence in §0. Source scope is ActiveGuidanceSnapshot.kt; relevant observation/host fake test files may cover the actual H.bind result without modifying H source. Preserve normal O association/mismatch semantics and all existing tests. No association helper implementation yet; no actual six-interface proxy/HostIngress, MainActivity/KNApplication wiring, clean issuer, SDK imports/operations, ordinary/end/voice implementation, H/C/E source change, adapter/coordinator/B changes, readiness/permit, Fuel or runtime activation. Preserve D167 no-reuse/serialization assumptions and D170 cleanup repair. The successor is selected, not started.

Documentation changes: this audit and minimal authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. D167–D171 evidence stays untouched. No new long-term product architectural decision; ASRA_DECISIONS, MASTER and PHASE unchanged. Commit SHA and verified remote main are reported at closeout. STOP.
