# D-169 — Post-D168 dormant guidance delegate-epoch / callback-ingress core audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## Verdict and evidence scope

**B — concrete residual D168 core defect YES: a cleanup failure reported for an already-confirmed slot is dropped before aggregate cleanup receipt publication.** The exact-consumed ownership query and bounded ingress decisions otherwise satisfy the inspected contracts with the qualifications below. The earliest selected blocker is this pre-receipt cleanup failure-latch hole, not production placement. No source/test repair, test/build/CI rerun, SDK/provider/device/APK execution, wiring, quota remediation or AWS/secret work occurred.

The first remote-main guard matched **0d4dac298cbd5a034b4a653313929a21da423570**. Mandatory reading followed the requested sequence: MASTER, PHASE, current handoff, Fuel contract, D167, D168, D166, D165, ownership source, epoch source, ownership tests, epoch tests. Current sections and relevant inherited contracts were read; prior entries remain historical. A fresh untruncated tree contained no AGENTS.md.

Independent GitHub commit reads confirm ancestry **a867adec2f7f8dafac5f2453f385c203b4d84041 → 482993214c4402bbe29cc61785e483b4400e36c3 → 0d4dac298cbd5a034b4a653313929a21da423570**. Implementation changes exactly the four permitted Kotlin source/test files. Ownership source diff adds only the six-line query; ownership test diff adds 69 lines and deletes none, preserving all42 existing tests. Documentation closeout changes exactly D168 provenance and the three authoritative prefix documents. Implementation tree **1b5440de51c5c1f52d651df009abec050c1ed845**; documentation tree **ddb1fc8ba20d84ceb761942f58d413970d693c90**.

Source notation: C = LegacyGuidanceOwnership.kt, E = LegacyGuidanceDelegateEpoch.kt, CT/ET = corresponding test files, in app/android/app/src/{main,test}/kotlin/com/rainbowphone89/asra/action. Anchors refer to the checked main. Source deductions below are not newly executed tests.

## 1. Concrete cleanup blocker and exact schedule

E158–179, recordCleanup, rejects a call before examining its outcome when **detachedConfirmedMask already contains the slot bit** (E159). Therefore an incoming FOREIGN_PRESENT, GETTER_FAILED, CLEAR_SETTER_FAILED or READBACK_FAILED does not set cleanupFailed for an already-confirmed slot. E184–192, noEntryCleanupReceipt, subsequently sees all bits and cleanupFailed=false and can publish a success receipt.

D167 §8 requires foreign/failed/unverifiable cleanup to withhold FREE and failure accounting to be sticky. A per-slot successful observation is not aggregate retirement of the attempt. The following schedule remains entirely before that aggregate receipt; it requires neither a fabricated disarm nor direct private-state mutation:

| Step | Truthful reported operation | Current source result |
|---|---|---|
| 1 | Reserve the exact PREPARED epoch; installation may be partial or complete | No entry consumed |
| 2 | E.revoke; exact C.disarm succeeds; E.recordNoEntryDisarm | Revoked, entry permanently impossible |
| 3 | Complete a slot's verified-null cleanup and recordCleanup(STATE, CONFIRMED_NULL) | STATE detached bit set; cleanupFailed=false |
| 4 | Before aggregate completion, an additional inspection of that same slot fails; report recordCleanup(STATE, GETTER_FAILED) | false at E159; failure is NOT latched |
| 5 | Resolve other five slots, original launch cleanup and producer retirement truthfully | All six bits, all other prerequisites true |
| 6 | Request noEntryCleanupReceipt | Non-null receipt despite the reported cleanup failure |

Step4 may instead report FOREIGN_PRESENT, CLEAR_SETTER_FAILED or READBACK_FAILED with the same ledger defect. The getter-failure example needs no assumption that another writer changed the slot. It is a violation of the selected conservative failed-cleanup evidence rule, not a claim that a previously null physical slot is necessarily occupied.

This is **not** the accepted D165 case of a failure arriving after C.cleanupSucceeded retired an old attempt: aggregate epoch receipt and C.cleanupSucceeded have not occurred. Nor is it the accepted trusted-wrapper boundary that permits the core to trust a reported successful read: both the successful read and subsequent failure can be faithfully reported. A wrapper could independently remember the error and never ask for a receipt, but that would mask the defective core failure ledger; E's own receipt must preserve the documented sticky failure. No contract forbids pre-publication reinspection or defines the first successful per-slot report as irrevocable acceptance of all later evidence.

Impact: false-positive app no-entry cleanup evidence; a later caller using this receipt as its cleanup criterion could report C.cleanupSucceeded and restore FREE despite known unresolved/failed cleanup. This is a dormant source defect with product callers0, not evidence that current product has performed such a release. Consumed ownership still cannot become FREE.

**Minimum repair slice:** in E.recordCleanup, latch failure outcomes for a revoked, not-yet-receipted epoch before successful-slot duplicate suppression. Preserve harmless duplicate-success policy, all-six requirements, exact-own detach checks, one receipt, revoke-first ordering and post-entry denial. Do not alter C transitions/query or broaden the core into SDK integration. Define already-published receipt handling separately as the existing completed-transaction boundary; no retrospective revocation mechanism is demanded by this finding.

Minimum deterministic evidence for that slice: each of the four failure outcomes after prior successful confirmation but before receipt, for all six slots; assert sticky failure and absent receipt despite later success reports. Retain existing failure-first→later-null and clean-success cases, incomplete evidence, attempted-then-throw metadata and post-entry denial. Test stimulus must be described as reported-evidence state unless an actual external fake throwing operation is executed. No repair/test was performed in D169.

## 2. Ownership query and immutable identity

C.matchesConsumedAttempt is read-only under the existing C monitor: phase CONSUMED, current === attempt, exact realm, sealed identity and every same reference/mode. PREPARED unsealed/sealed both false; exact current consumed true before START_OBSERVED. Foreign realm, retired/noncurrent attempt, different mode, root, claim, lineage, guidance, trip, host, view or delegateEpoch are false, including value-equal distinct Marker instances. Host loss and lineage invalidation preserve the historical identity fact. No assignment or external callback exists in the query. The six-line-only source diff changes no D164 transition.

CT43 covers pre/post seal, entry before start and diagnostics unchanged. CT44 varies all nine tuple dimensions. CT45 covers foreign/retired tokens and explicit equals-looking root. CT46 applies host and lineage loss together, then checks true and unchanged diagnostics; individual-loss persistence is established by source, not two separate new cases. The query is not forwarding permission, host freshness, SDK provenance or start acceptance.

E.reserveBySealing uses the existing one-shot C.seal on exact PREPARED ownership, then constructs immutable private vals for realm/attempt/identity. It does not call enter. An already sealed token refuses reservation; callers must use this reservation seam to perform seal, not pre-seal separately. Identity components are final app-owned role markers. No B/new-host retarget method or value-equality authority exists. D165's accepted same-module transition-API trust boundary persists: Attempt's internal mutable implementation fields and internal token construction helpers are not security isolation against deliberate same-module misuse. No external product writes or legitimate retarget path were found.

## 3. Installation, arm and no-entry concurrency

Exactly six Slot enum values STATE/LOCATION/ROUTE/SAFETY/VOICE/CITS map into masks0..63. Attempt precedes the future external setter; normal return is distinct from exact-own readback. One verified sequential prefix progresses at a time. An attempted setter with no recorded return retains its bit; cleanup requires all six detached bits regardless of the attempted mask. Thus attempted-then-throw metadata is not dropped by prefix accounting. NULL readback stops progression and issues no receipt. FOREIGN/READ_FAILED on the pending installation slot sets sticky failure. Six attempted+returned+verified bits publish one exact stored install receipt; a foreign or fabricated different receipt object cannot arm it.

Installation receipts represent reported getter facts, not atomic SDK publication or independently proven freshness. The trusted wrapper must perform final six-slot/host/claim/view/lineage checks and stop on known loss; core receipt/arm methods alone do not authenticate such external checks. Local loss remains absorbing for effective ingress. Disabled/partial/armed-PREPARED callbacks fail. Arm succeeds once with the stored exact receipt; duplicate arm refuses. All positive callback claims also require C exact consumed. No markEntered or other post-enter mutation is required before the future vendor expression.

C.disarm versus C.enter is serialized on C's lock. Disarm first permanently prevents enter; then a truthful recordNoEntryDisarm stabilizes the negative consumed observation even across its unlocked gap before E's lock. Enter first makes C.disarm fail; consumed remains true and both epoch no-entry methods refuse. A caller merely observing consumed=false and reporting disarm without actually establishing it violates the explicit evidence precondition; that misuse is not a newly identified TOCTOU. After successful old cleanup, old entry fails current identity even if another preparation exists. These schedules are source proof; no new combined epoch/disarm race test was run.

E permits accumulating some cleanup metadata before disarm (ET27 does so), but cannot issue the aggregate receipt without reported exact disarm and the consumed veto. This does not validate that order for production: the D167 wrapper order remains revoke → disarm → inspect/detach → launch cleanup → producer retirement → receipt. The core never calls C.cleanupSucceeded itself. Aside from §1, initial foreign/failure reports stick despite later null, and missing any slot/launch/producer/disarm evidence denies the receipt. Post-entry detachment never frees C; cleaned epochs stay revoked.

## 4. First-start, loss schedules, ordinary/end/voice

First START claims under E's lock only when installed, armed, exact consumed, not revoked/lost/ended and UNCLAIMED. One winner changes it to IN_PROGRESS; all duplicate or reentrant claims fail before wrapper reads/association. Required read failure or association false changes it to permanently REJECTED. True association advances only to ASSOCIATED; no presentation or C history is automatically written. Caller must separately C.observe then report its result to commitStartHistory. False observe result rejects permanently; true commits history. The core does not execute or authenticate the external association.

For each HOST/VIEW/CLAIM/LINEAGE dimension:

| Loss point | Bounded source result |
|---|---|
| Before first claim | active=false; no claim |
| After claim, before association or during required reads | Local loss prevents accepting association result; wrapper must recheck before any external mutation |
| During external association, before success receipt is recorded | recordAssociationSucceeded refuses after loss; no presentation. Existing destructive external mutation is not rolled back |
| Immediately after external true but before recording its receipt | Conservatively refuses receipt if loss already recorded; does not claim to recover this unrecorded history gap |
| After recorded true receipt, before C.observe/history commit | Exact history may commit; presentation denied |
| After history commit, before next effect | Fresh delivery/token check denies; no presentation resurrection |

The unrecorded-success gap above is a conservative evidence limit, not an unsafe forwarding grant. D167 permits completed exact history to remain; it does not license new association after loss. A future wrapper must preserve its exact association result and distinguish loss-before-mutation from completed mutation. ET14/15 bracket the epoch receipt; they do not execute a real association with each of the five loss timings. End/revoke before a recorded association also rejects it; after ASSOCIATED, history can commit without reopening delivery. No source-traced loss schedule grants presentation again.

Ordinary claim requires COMMITTED/ACTIVE and one outstanding token; release does not manufacture another identity or undo loss. Reentry/busy rejects. deliveryStillCurrent rechecks consumed and exact stored token plus current local flags; wrapper must also revalidate actual original H/claim/V/L after each external seam on the serialized app lane. These snapshots are not durable arbitrary-thread UI permission.

claimEnd latches ENDED before returning, clears the ordinary token, and grants only a same-epoch terminal token. End-before-start has presentationEffects=false and cannot reset UI/observation; it prevents later START. End during association blocks later presentation while recorded true history may commit. Duplicate end and later start/ordinary/voice cannot resurrect presentation; terminal effects require endEffectsStillCurrent. Neither E nor ended changes C to FREE or proves SDK drain.

voicePermission returns DENIED before start, while busy, after revoke/loss/end, or without exact consumed. Only exact locally active returns MAY_QUERY_CURRENT_HOST. Actual view answer, final host freshness, delivery-lane guard and voice/local revision checks are still external requirements. No utterance id, finish ordering or newer-audio clear authority is invented. ET23 tests denied generic decisions, not real will/finish callbacks or UI counters.

## 5. Monitor and transitive retention audit

All calls of E.consumed (recordNoEntryDisarm, noEntryCleanupReceipt, claimFirstStart, claimDelivery, deliveryStillCurrent, voicePermission, claimEnd, endEffectsStillCurrent) occur before their synchronized(lock) block. reserveBySealing calls C before E exists. C has no callback into E. Therefore ownership monitor nested inside epoch monitor =0, and no C↔E lock inversion path exists in these sources.

Actual field/source graph was read: E holds one C, one Attempt, one Identity, a plain lock, fixed masks/scalars/enums and bounded current tokens/receipts. Tokens refer back to E; Identity and Attempt reach only app markers/C and bounded state. C's standard singleton initializer stores no Activity closure. There is no SDK/Android import, raw Activity/view/Kakao object, observation closure, arbitrary callback field, event list/map or growing registry. External callbacks, vendor operations and Activity/view calls under E lock =0. Root settlement, TerminalTail, B reservation/readiness authority =0. Inline local also/let/synchronized bodies are fixed implementation code, not external callbacks. This conclusion is source inspection, not reflection-field-name evidence or a proof about vendor-retained graphs outside these cores.

## 6. All37 new-test evidence map and qualifications

No tests were executed in this audit. Historical CI is separate from the following stimulus review.

| New tests | Actual stimulus/assertion and limit |
|---|---|
| CT43–46 | Exact-consumed before/after entry, wrong9 tuple values, foreign/retired/equal marker, combined losses; query read-only source supplements diagnostic equality |
| ET01–02 | Sealing reservation, duplicate/foreign/wrong-root refusal, no consumption; no arbitrary retarget attempted |
| ET03–04 | Attempt/return/readback bits and duplicate refusal; NULL blocks prefix |
| ET05–07 | First foreign/read-failure poison, six-bit receipt, foreign receipt rejection, duplicate arm and PREPARED denial |
| ET08 | Real two-thread latch-released first-claim competition, exactly one winner; not exhaustive scheduling |
| ET09 | Actual external local fake-association function reenters claim while IN_PROGRESS; no real O association |
| ET10 | Direct rejection-reason reports, permanent rejection/no history; no getter actually throws |
| ET11–12 | ASSOCIATED before C history; success commit versus injected false observe-result. ET12 does not cause real C.observe to return false |
| ET13 | Sequential start and AMBIGUOUS_THROW/NORMAL_RETURN observations; no throwing vendor function or normal-return-without-start harness |
| ET14–15 | All four losses before/after epoch association receipt, no presentation; not concurrent loss or loss inside a mutating association |
| ET16–17 | Busy/released/stale delivery tokens, VIEW loss; actual fake effect reenters ordinary acquisition. No two-thread ordinary race test |
| ET18–21 | Ended cancels old token, duplicates inert, pre-start no reset grant, recorded association then end permits history only, HOST loss cancels terminal effects |
| ET22–23 | Conditional active voice, busy/claim loss, four lost states and ended deny generic delivery; no actual audio/view permission roundtrip, utterance reducer or off-lane proxy |
| ET24 | Prefix0..6 and attempted-without-return next-slot metadata; reports detach/null outcomes. No slot object, setter invocation, thrown exception or actual compare-clear runs; parity selects write/no-write outcome rather than both for every prefix |
| ET25–26 | Foreign/failure first then later null keeps failure sticky. No success-first→failure-before-receipt case; §1 is untested |
| ET27–29 | Missing disarm, each missing slot/launch/producer, successful no-entry and post-entry refusal. No combined epoch/C concurrent cleanup schedule |
| ET30 | Generic claims after revoke plus one detach report; no real captured proxy callback |
| ET31–32 | Foreign START/delivery tokens rejected; after revoke no START/delivery/end/voice |
| ET33 | Only counts distinct callback-name strings 1+15+1=17. Does not dispatch17 callbacks or prove their gating/wiring |

Existing ownership42 preserved; ownership new4/total46, epoch33, new37, focused79. Fresh27-test-file source count **588 @Test**, unrelated **45** specifically FuelInputEvidenceTest9 + FuelReachabilityTest36, relevant **543**. FuelStationEvidenceAdmissionTest24 remains in relevant scope; do not subtract every file containing Fuel. Baseline506+37=543 and551+37=588.

D168's fake-evidence statements must be read with these limits. Reentrant fake calls alone would not prove absence of a reentrant Java monitor held by the same thread; the no-external-call-under-lock conclusion comes from the full source shape. No broader slot-failure or all17 real callback coverage is accepted merely from test names or count.

## 7. Historical CI and fresh product scan

Fresh run metadata, job steps and decoded logs for implementation **482993214c4402bbe29cc61785e483b4400e36c3**, [run36168660978](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36168660978)/job108182544108 confirm Model479/479 PASS,0 FAIL; Android full unit PASS; debug APK build PASS; Upload debug APK FAIL with “Artifact storage quota has been hit”; workflow completed FAILURE. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** Passing historical CI does not cover §1. No rerun or quota change.

Fresh all34 main Kotlin reads show C references only in C and dormant E; E references only in E. Thus ownership product callers0 and epoch product callers0. MainActivity/KNApplication/LegacyHostGeneration/ActiveGuidanceSnapshot/adapter/coordinator/B epoch refs0. MainActivity3227–3232 still has six direct Activity delegate setters;3255 guideNewDestinations1,3261 initWithGuidance1; direct startWithTrip0/startWithoutTrip0. makeTripWithStart is at MainActivity725/761/3171 (legacy3) and BOnlyRealFactoryBridge121 (dormant B1), total4. No wiring changed.

Canonical production C remains UNKNOWN_BASELINE; product no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO; G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF; versionName0.5.21/versionCode50; MASTER/PHASE v1.5 unchanged. Strict one-escape remains insufficient as final V1 policy. Current S/synthetic S/device evidence is not the successor.

## 8. Exactly one successor and documentation boundary

**NEXT EXACT TASK: GPT-6 Sol / Medium — DORMANT GUIDANCE DELEGATE-EPOCH PRE-RECEIPT CLEANUP FAILURE LATCH REPAIR + DETERMINISTIC FAKE TESTS ONLY.**

Only the defect/minimum evidence in §1 is selected. No automatic implementation begins here, and no SDK proxy/HostIngress/observation helper/clean issuer/product placement is selected ahead of the repair. Preserve C transitions, existing evidence and all runtime restrictions.

Documentation-only changes: this audit plus minimal current prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. D168 provenance remains historical and is qualified here; ASRA_DECISIONS and both plans unchanged. Final documentation SHA and verified remote main are reported at closeout rather than embedded self-referentially. STOP.
