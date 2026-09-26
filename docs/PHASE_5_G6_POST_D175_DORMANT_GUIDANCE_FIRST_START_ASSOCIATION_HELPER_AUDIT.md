# D-176 — Post-D175 dormant guidance first-start association-only helper audit

Date: 2026-09-26. GPT-6 Astra / Medium. DESIGN / EVIDENCE AUDIT ONLY.

## Verdict and evidence boundary

**Verdict B. Concrete residual D175 helper defect YES: the explicitly required inherited-original-O-monitor entry rejection is missing.** The helper can acquire C/E/H and invoke its external read/freshness callbacks while its caller still owns O. This contradicts D172 §3 step 1 and the helper's own outside-monitor callback contract. This is a source-derived failing schedule, not an executed deadlock or SDK experiment. No source/test repair was performed.

Other association/history paths reviewed below are bounded sound under the existing trusted original-object assembly, private claim custody, same serialized delivery lane and monitor-free entry premises. Passing historical tests/compilation does not close the missing entry guard. D173's counter-exhaustion false-success repair remains intact. This audit does not reopen D166/D167/D172 design or promote dormant code to product authority.

## 1. Gate, ancestry, scope and reading

Remote main was independently read as `d9f2115d042ab7ea678632c9c625e0bbaba5a2cf`. Parent edges and recursive, untruncated tree contents confirm:

| Commit | Actual scope |
|---|---|
| `18ce9c1d7febb1bc462e260cbf5a33071352aecd` | D174 baseline |
| `83ca9503ce6b35fc5845b313b81a98d249a33715` | Adds only helper source (189 lines) and helper test (363 lines) |
| `aec8940dd4016cb304622021f63997c329cb7df0` | Adds 31 lines to that helper test only; exact final implementation/test head |
| `d9f2115d042ab7ea678632c9c625e0bbaba5a2cf` | Adds D175 provenance and prefixes three authoritative docs only |

The final implementation adds exactly one production-source file, `LegacyGuidanceFirstStartAssociation.kt`. All pre-existing C/E/H/O, MainActivity, KNApplication, adapter, coordinator, B, workflow, model/version source blobs remain unchanged. The cumulative tree has the two new Kotlin paths and four documentation paths, no removed paths.

Read in the requested order: MASTER, PHASE, current handoff, Fuel contract, D166, D167, D172, D174, D175 provenance, helper source/test, E source/tests, C source/tests, H source/tests, O and relevant tests, then MainActivity seams read-only. ASRA_TEST_STATUS, complete main/test Kotlin inventory and final CI evidence were also examined. MASTER/PHASE and historical evidence are not edited.

Source anchors below refer to the exact final implementation tree. S = `action/LegacyGuidanceFirstStartAssociation.kt`; ST = its test; C = `LegacyGuidanceOwnership.kt`; E = `LegacyGuidanceDelegateEpoch.kt`; H = `LegacyHostGeneration.kt`; O = `ActiveGuidanceSnapshot.kt`. Main sources are under `app/android/app/src/main/kotlin/com/rainbowphone89/asra/`; tests use the corresponding test tree.

## 2. Concrete defect: inherited O monitor

D172 §3 step 1 explicitly requires: “Reject an inherited O monitor at entry rather than creating O→H nesting.” D172 also excludes embedding this helper in O.capture and asks for evidence against that enclosing-capture route. This is a specified defensive rejection requirement, not a new demand to support arbitrary off-lane callers.

S60–64 goes straight from the fixed binding to E.claimFirstStart. There is no `Thread.holdsLock(original.owner)` entry check or equivalent. O's synchronized methods lock the original owner object; reentrant method return cannot release an outer caller acquisition.

### Exact failing schedule

Use an otherwise eligible actual C/E/H/O tuple and truthful fresh/read callbacks on the agreed delivery thread:

1. Caller enters `synchronized(original.owner)`, or calls associate from the callback of existing synchronized `O.capture { ... }` (O1851–1857).
2. S64 claims E: UNCLAIMED → IN_PROGRESS while the outer O acquisition remains held. E's C consumed query and E lock already run under inherited O.
3. S75–76 check C/E. S85 calls H.effectAtDelivery while O is still held: concrete O→H acquisition, before H.bind is reached.
4. S89 invokes readAppFreshness while O is held.
5. S100 calls O.beginLiveEvent reentrantly; its return releases only that nested acquisition.
6. S102 invokes readObservation with `Thread.holdsLock(original.owner) == true`.
7. If still current, S111 H.bind again acquires H under O, then the ordinary H→O mutation reenters O. The single-thread invocation can complete successfully; finally balances its event depth but cannot unlock the caller's outer monitor.

Thus the bad-entry path is accepted and consumes a claim instead of refusing before authority/read work. It introduces the prohibited reverse lock edge and breaks the read-lock boundary; an observed deadlock is not needed to establish the source defect. No malicious callback, reflection, identity substitution, second thread or off-lane loss is needed. An actual deadlock with a competing H→O thread was neither run nor claimed.

ST13 proves only monitor-free entry. It does not enclose associate in synchronized(O) or O.capture. The missing deterministic regression follows a concrete source omission; the verdict is not based solely on missing coverage.

### Minimum repair, selected but not implemented

Before E.claimFirstStart or any C/E/H acquisition, external callback or O mutation, refuse if the calling thread already holds the exact original O monitor. Use a bounded preclaim refusal; do not consume/reject an E claim that has not been obtained. Required results: E remains UNCLAIMED; helper read/freshness callbacks0, helper O begin/end0, H bind0, O association0 and C START0.

Limit the successor to helper source and deterministic fake tests: direct synchronized(original.owner), actual O.capture wrapper (whose read callback is invoked twice, each helper entry must refuse), plus normal outside-monitor control. Check the relevant counters/state without inducing a multithreaded deadlock. Existing D167 lane and no inherited private C/E/H monitor premises remain integration preconditions. No C/E/H/O redesign, production reflection, broader lock API, proxy or product wiring is selected.

## 3. Audit facets 2–29

| Facet | Independent source verdict and limits |
|---|---|
| 2 — Binding authority | S6–20 private constructor and reserveBySealing fix C, exact Attempt/Identity and E in one reservation. Seal failure gives null. No caller-selected E/StartClaim, scalar reconstruction or retarget API. Original raw objects still require truthful trusted assembly; C markers do not intrinsically authenticate Kakao objects. |
| 3 — StartClaim first | S64 is the first authoritative mutation. Null returns CLAIM_REFUSED before either external callback, O begin, H bind/O started or C START. E's locked one-shot state denies duplicate/reentry/competing claimants. This correct claim-first property does not substitute for the missing nonmutating O-monitor entry guard. |
| 4 — Private custody | Claim remains invocation-local (including the local reject closure), never in Binding/Original/Outcome or supplied to a callback. No resume/reset/replacement API. E stores its own exact token. Another caller-created token is not that reference; reflection/internal corruption is outside this contract. |
| 5 — Pre-begin freshness | S74–97: C exact consumed → E installed/armed, !revoked/cleanupFailed, lossMask0, IN_PROGRESS, !ENDED → exact H CURRENT → app callback → C/E recheck → H recheck. Callback E revoke/loss/end or H retirement is detected. O-only pending supersession need not be detected here: H mutation's isCurrentPendingLaunch rejects it. A new H launch also retires the old claim. |
| 6 — Trusted callback | Exceptions mean false. Helper does not store callback or Original. Caller can retain raw references or lie about guidance/view/lineage freshness; prevention/authentication of malicious trusted app code is not promised. Correct original assembly, truthful evidence and lane/no-retarget semantics remain accepted premises. |
| 7 — Begin exhaustion | YES, S100 may exhaust O's live counter and helper may still run S102 read: begin returns Unit. O clears pending state and becomes LOST; isCurrentPendingLaunch fails, with D173's final !liveCounterExhausted predicate also preventing false success. H false retires; E rejects; C history0. This may be an unnecessary read, not a demonstrated authority defect. D167/D172 require read0 after failed claim, not after this successfully claimed but exhausted begin, and require balancing exhausted begin. No new O status API is selected. |
| 8 — Finally | S101–144 covers read throw, freeze failure, postfresh, H refusal/false/mutation failure, receipt refusal, observe/commit failures and success. Each ordinary path after completed S100 begin ends the exact captured O once at S143. Begin itself precedes try; current begin is local scalar/state work without supplied callback. No guarantee against fatal interruption/VM failure inside begin is inferred. |
| 9 — Lock graph | Normal monitor-free entry: C call returns; E call returns; H check returns; app callback; C/E/H checks return; O begin returns; read/copy; fresh; H→O bind; E receipt returns; C observe returns; E commit returns; O end. Helper owns no monitor across external seams. Inherited O violates that graph exactly as §2 proves. Therefore unconditional “read outside all monitors” is NOT accepted. |
| 10 — Required reads | S153–188 requires trip VALUE/present/non-null/exact === original, goal VALUE/non-null/supportedProjectionComplete. O56–63 requires x/y VALUE, readable poiId/rpFlag/linkFilterType/destinationType (VALUE or SDK_NULL per O2344–2345), and indoorInfo SDK_NULL. Every VALUE via must satisfy the same projection; SDK_NULL is preserved and only the original explicit-empty manifest matches; READ_ERROR/UNSUPPORTED vias reject. Priority/avoid READ_ERROR reject; readable contradictions fail O. SDK_NULL/UNSUPPORTED remain unknown, not provider-default proof. Remaining diagnostics do not establish owner authority or alone reject. |
| 11 — Detachment | Type graph inspected, not inferred from copy names: final app data classes with val scalar Read wrappers; enum/Int/String/Boolean fields, POI scalar reads, route projection's 19 scalar Read fields and configuration's four typed wrappers. Shared immutable leaves in shallow copies are safe. Vias is the mutable collection seam: size/iteration/POI copying occur outside helper-owned H/O, producing an ordinary detached list. Custom/lazy list work may throw/reenter there; freeze catch and postfresh contain it on valid entry. Raw trip is compared by identity, never vendor equals; raw route/passedVias are not passed to association. No transitive vendor-backed mutable projection reaches the deterministic H→O mutation. |
| 12 — Post-read freshness | S109 repeats the same C/E/H/app/recheck sequence after freeze's last external seam. Reported loss/revoke/end during read prevents association; END latches ENDED while claim stays IN_PROGRESS, enabling permanent rejection. App-only stale evidence relies on truthful callback. |
| 13 — H mutation | S111–118 contains exact owner cast/identity, isCurrentPendingLaunch(number, original.trip), then onGuidanceStarted(frozen). No supplied getter/callback, C/E, forwarding/post/wait/UI/audio. Ordinary nested order H→O. Existing O local lease/B invalidation may run transitively; no new B authorization or dispatch is added. Inherited O is the separate §2 defect. |
| 14 — H false | H179–195 uses retireOnFalse on the exact current LaunchClaim. S126 maps Applied(false) to ASSOCIATION_FALSE and rejects E without C history. MAX-2 test uses actual helper→H→O, not a fabricated Boolean; D173 guard remains. |
| 15 — Early retained H | Pre-H failures can leave H CURRENT; D172 expressly permits this. E permanently REJECTED prevents first-start retry, presentation/delivery and history in mediated flow. H CURRENT is not presentation. Future D166 atomic enablement must mediate every raw bridge/start path together; current raw paths are not claimed enforced. No stale H.fail cleanup probe is added. |
| 16 — H refusals | S119–128 maps MUTATION_FAILED separately; other Result.Refused → HOST_REFUSED with reason. Normal lane has no external seam between final CURRENT and bind. Tests mostly exercise pre-bind effect refusal, not an actual post-final-check bind Refused. Defensive mapping is source evidence, not runtime branch coverage. |
| 17 — True → receipt | Applied(true) → S131 E.recordAssociationSucceeded with only result branching between. No getter, callback/freshness/log hook, post/yield/UI or C operation. Agrees with D167 same-lane premise. Artificial off-lane loss can still refuse receipt; no general concurrent completed-history guarantee. |
| 18 — Receipt refusal | False → RECEIPT_REFUSED via reject; C START0, no retry/forwarding. Revoked/loss/ENDED flags can deny receipt while exact start stays IN_PROGRESS, so E.rejectFirstStart succeeds. Wrong-token/wrong-phase failures are unreachable under the local custody invariant, not alternative success. |
| 19 — C order | S133–134 observes START only after accepted E receipt with Binding's unchanged exact tuple. Outside helper-owned E/H/O monitors. Bad inherited O entry is again the explicit exception requiring repair. |
| 20 — Observe false | S135 passes actual false into E.commitStartHistory; E transitions ASSOCIATED→REJECTED with OBSERVE_FAILED. S136 reports OBSERVE_FAILED; no presentation/retry/FREE/reuse. C's exact monotonic CONSUMED tuple makes false defensive under ordinary accepted flow. |
| 21 — Commit failure | If C observed=true but E commit=false, S137–140 revokes and reports HISTORY_COMMIT_FAILED. C history is already written; no rollback is claimed. Exact private ASSOCIATED token and no reset/competing holder make this unreachable normally; loss/end/revoke do not erase ASSOCIATED. |
| 22 — History semantics | HISTORY_COMMITTED is association history only. No delivery/UI/presentation permission, SDK drain, route/navigation success, root settlement or Fuel authorization. Outcome is not accepted as an input token anywhere. |
| 23 — Post-receipt loss | E permits exact historical commit after receipt despite HOST/VIEW/CLAIM/LINEAGE loss, END or REVOKE; presentation remains non-ACTIVE and claimDelivery null. ST14 directly composes actual cores for this bracket, bypassing helper. It does not discover a hidden callback seam inside helper. |
| 24 — Pre-association loss | ST06 injects reported E loss/end/revoke during read; postfresh rejects before destructive association. END preserves IN_PROGRESS until rejection and latches ENDED. This proves fake reported state transitions, not physical Activity lifecycle detection. |
| 25 — Ignored reject Boolean | All reject callsites are before accepted association receipt. Local exact token is still IN_PROGRESS; E loss/revoke/end do not change that start phase. No external callback possesses the token needed to associate/commit/reject it. Thus reject succeeds under this invariant, including denied receipt due flags. No reachable accepted-flow false-rejection Outcome found. |
| 26 — Outcome | Only Code, optional H.Refusal/H.Effect enums. No token/Attempt/Identity/Binding/Original/O/Activity/view/SDK/Throwable/closure and no reinput authority API. |
| 27 — Object retention | Source object has no mutable app state, lock field/use, registry, queue or retained host/O/view/SDK reference. Nested Binding/Original types do not create object fields. ST15's historical JVM reflection checks no nonsynthetic nonstatic fields and no direct StartClaim/O Outcome field; it is narrower than transitive source inspection. Kotlin INSTANCE is expected, not a retained app graph. No new bytecode build or runtime inspection was performed. |
| 28 — Invocation retention | Original/raw graph, Frozen and supplied/local closures are invocation-bounded; helper does not store them in its object, Outcome, C or E. E has its pre-existing core references/token, not newly retained Original. Caller retention is an explicit trusted-caller limit. |
| 29 — Effects | New helper contains no view forwarding, UI, guidanceActive/safeDrivingAfterCancel write, audio/TTS, recognizer, root settlement, B authorization/dispatch, Fuel or waypoint mutation. Allowed C/E state and original O bookkeeping/association remain. “B0” does not deny existing local invalidation transitively performed inside O. |

## 4. Fifteen-test stimulus/assertion matrix (audit 30)

Fixtures compose actual isolated-test C, E reservation/setter evidence/arming, actual H opaque claim and actual O pending launch; copied fake observations and app-freshness callbacks replace SDK/lifecycle input. No clean production issuer is inferred.

| Test / ST lines | Actual stimulus and assertion scope |
|---|---|
| HT01 113–141 | Prepared/incomplete, armed-but-not-consumed and consumed-but-unarmed fixtures refuse; read/freshness0, UNCLAIMED/no C history, final event inactive; eligible control succeeds. No direct begin-call counter: zero begin also relies on source control flow. |
| HT02 143–159 | Actual nested associate from read callback loses; later duplicate loses. Total read1 and committed winner. Freshness integer-division assertion is weaker than an exact count; do not overclaim it. |
| HT03 161–177 | Actual two-thread executor plus latches holds first winner at read while second attempts and refuses. Exactly one reader/winner. Forces this ordering, not symmetric races or Android delivery serialization. |
| HT04 179–199 | Ten cases: read throw; trip read error, absent/null combined, wrong reference; outer goal error and nested poiId error; vias error/unsupported; priority/avoid errors. E REJECTED, no C, H CURRENT, event balanced. Not every nested projection/null variant is independently exercised. |
| HT05 201–221 | SDK_NULL vias succeeds for explicit empty, rejects nonempty; readable priority OTHER contradicts. Remaining distance READ_ERROR/time UNSUPPORTED do not reject success. Not an exhaustive unknown-option matrix. |
| HT06 223–241 | Seven during-read cases: four E loss reports plus false app freshness, guidance stale, revoke, end. FRESHNESS_REFUSED, E REJECTED, no C, H CURRENT, balanced. Fake report injection, not real lifecycle. |
| HT07 243–249 | Prebegin app freshness false: no read, permanent E rejection, no C, event inactive/H CURRENT. |
| HT08 251–264 | Real H/O launch supersession during read; HOST_REFUSED/CLAIM_RETIRED, read1, no C, balanced. |
| HT09 266–288 | Actual inactive/wrong-host/superseded-claim/wrong-root H inputs produce pre-bind HOST_REFUSED with nonCURRENT effect and reads0. Not coverage of H.bind Refused after its final helper check. |
| HT10 290–296 | Readable goal x=999 contradiction reaches actual O: ASSOCIATION_FALSE, H retired, E rejected/no C. |
| HT11 298–312 | Actual O counter seeds MAX-2/MAX-3 through helper/H/O: false vs committed, H retirement/current, E/C and presentation facts, balanced. Does not directly assert the LOST field; existing O tests supply that boundary evidence. |
| HT12 314–333 | Trace PRE/READ/POST/RETURN; callback assertions see E IN_PROGRESS/C history false and event off/on; final C/E/H facts. Not a literal ten-internal-event trace. No product UI counters; API/source absence supplies zero-effect evidence. |
| HT13 335–351 | Test reflection obtains private C/E lock and H monitor; read asserts holdsLock false for all four including O, final success validates assertions were not merely swallowed as read failure. Only normal outside-monitor invocation; inherited-O entry is absent. |
| HT14 353–382 | Artificial post-receipt bracket directly calls E claim, O begin, actual H/O bind, E receipt; injects each of four losses/end/revoke; C observe/E commit succeed but presentation nonACTIVE/delivery null; finally balances. Bypasses helper intentionally. |
| HT15 384–393 | Reflection inspects singleton/Outcome field structure. Narrow direct-field evidence, complemented by transitive source/type analysis; no full arbitrary object-graph leak proof. |

## 5. Coverage debt and source-only branches (audit 31)

Required before advancing beyond this helper: deterministic inherited-O entry refusal regressions alongside the minimum guard repair in §2. Current passing monitor test does not prove this requirement.

RECEIPT_REFUSED (loss/ended/revoked but IN_PROGRESS), OBSERVE_FAILED, HISTORY_COMMIT_FAILED, actual H.bind post-final-check Refused/MUTATION_FAILED and helper-entry begin exhaustion are not all directly stimulated through helper. Their mappings/state invariants were traced above. Most cannot be forced in ordinary exact-tuple/private-custody/same-lane flow without introducing a new callback, fault or unsupported interleaving. Do not add production hooks merely to force them.

D167's requested defensive observe-false fake remains acknowledged coverage debt; D175 provenance already distinguishes source-only defensive branches. It is not a second demonstrated source defect or an automatic B. Begin exhaustion may warrant an additional composition regression, but currently source and inherited O boundary evidence show no false authority, and it does not become a separate NEXT task. No actual SDK getter, Activity lifecycle, proxy, HostIngress, production serialization, drain/idle or device execution is proven.

## 6. Counts and independently checked final CI (audit 32)

Fresh inventory at guarded main: 35 main Kotlin files; 28 test-source Kotlin files (27 Test.kt plus fixture). Helper15; O24/H42/C46/E36; C/E focused82 unchanged. Android @Test611; unrelated Fuel45 (FuelInputEvidence9 + FuelReachability36); relevant566. FuelStationEvidenceAdmission24 remains in relevant count.

Exact subject `aec8940dd4016cb304622021f63997c329cb7df0`; [run 36216949428](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36216949428), job `108334687503`. Run head and checkout fetch/printed HEAD independently agree with that SHA.

| Evidence | Result |
|---|---|
| Model contracts | 479 tests, 479 PASS, 0 FAIL |
| Android full unit | PASS; BUILD SUCCESSFUL at 04:11:31 |
| Debug build | PASS; BUILD SUCCESSFUL at 04:11:59 |
| Artifact upload | FAIL at 04:12:00; “Artifact storage quota has been hit” |
| Run/job conclusion | FAILURE |
| Separate focused run | None; no focused/relevant-only execution claim |

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

These are inherited D175 results, not D176 test execution or a defect-free verdict. No CI/test/build was rerun, no quota action taken.

## 7. Fresh product structure

| Item | State |
|---|---|
| C / E / helper product callers | 0 / 0 / 0; dormant core/helper references are not product integration |
| MainActivity / KNApplication helper or epoch references | 0 / 0 |
| H/O/adapter/coordinator/B helper or epoch integration | 0 |
| Actual Kakao six-interface proxy / HostIngress | 0 / 0 |
| Activity direct delegate setters | 6 (MainActivity3227–3232) |
| INIT / NEW_DESTINATION | 1 / 1 (3261 / 3255) |
| Direct startWithTrip / startWithoutTrip | 0 / 0 |
| Factory expressions | Legacy MainActivity725/761/3171 = 3; dormant BOnlyRealFactoryBridge121 = 1; total4 |
| Canonical production ownership | UNKNOWN_BASELINE |
| Product no-reuse | NOT ENFORCED |
| App-wide once | OPEN / NOT ENFORCED |
| SDK idle | NOT PROVEN |
| Real-call authorization | NO |
| G6-ACTIVE / G6-EXEC | OPEN / OPEN |
| planning_dispatch / Fuel | false / OFF |
| Version | 0.5.21 / code50 |

MainActivity guidance read and current raw start bridge were inspected read-only. Structural dormancy does not prove app-wide exclusivity, runtime idle or future atomic mediation.

## 8. Documentation scope and exactly one successor

This audit adds this document and authoritative prefixes to ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT only. D175 provenance and older evidence remain byte-for-byte historical. No new durable design decision replaces D172's existing guard requirement; ASRA_DECISIONS, MASTER and PHASE are unchanged.

**Exactly one NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT FIRST-START HELPER INHERITED-O-MONITOR ENTRY REJECTION REPAIR + DETERMINISTIC FAKE TESTS ONLY.**

Selected, not started. Scope is the minimum helper/test repair described in §2. No HostIngress/proxy/product wiring, clean issuer, ordinary/end/voice implementation, SDK/provider/device, B permit/readiness, Fuel, AWS/secrets/quota, model/version or planning activation is authorized by this audit. Publish documentation with [skip ci], verify remote main, then STOP.
