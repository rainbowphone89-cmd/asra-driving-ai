# D199 — Post-D198 dormant prepared marker / typed evidence custody and one-time assembly core audit

Date: 2026-09-27 KST. GPT-6 Astra / Medium. INDEPENDENT DESIGN / EVIDENCE AUDIT ONLY.

## 1. Verdict and evidence boundary

**Verdict A. Concrete residual D198 source defect: NO.** Final source satisfies D197's bounded trusted-original-owner custody / one-shot assembly contract. D196's marker tuple1 + independently current typed tuple2 substitution blocker is **design + implementation + independent audit CLOSED**, bounded to this core and its accepted placement preconditions. This does not close endpoint publication, actual raw Android pairing, app integration or SDK execution.

The audit independently checked executable control flow, exact referenced cores, actual test stimuli/assertions, commit/blob history and final CI logs. It does not promote every D197 case into executed test coverage. The corrections and limitations in §§2,5 supersede broader D198 prose; historical D198 remains unchanged. They reveal no supported final-source failing schedule, so they are not a source-defect Verdict B.

First gate directly matched remote main **d2a440d50b3a2154ab1701f6e1e657e4f931d902**. Required documents were retrieved in the prescribed order, followed by PreparedEvidence/test, C/E/F/H/Holder/V/O/Pco/S and M/A seams. Untruncated tree: 40 main Kotlin files, 33 test sources, no AGENTS.md. Fresh annotation inventory and whole-main reference searches were read-only. D199 adds0 tests, runs0 tests/builds/CI, makes0 Kotlin/test/product changes. No SDK/provider/device, secrets/AWS/quota, clean issuer or runtime activation.

Source anchors below refer to final implementation **07f1cff25ea5709c93eadd0386f627b6ac883199**, identical in the checked input main:
P = LegacyGuidancePreparedEvidence.kt; PT = matching Test.kt; C = LegacyGuidanceOwnership; E = LegacyGuidanceDelegateEpoch; F = LegacyGuidanceFirstStartAssociation; H = LegacyHostGeneration; L = LegacySdkLineageHolder; V = LegacyViewAttachmentIdentity; O = ActiveGuidanceSnapshot; Pco = AppWideFactoryAdmission; S = LegacyTerminalSettlementAdapter; M/A = MainActivity/KNApplication. Core/test paths use app/android/app/src/main or src/test/kotlin/com/rainbowphone89/asra/action/.

## 2. Direct Git history and scope — correction of D198 prose

Exact single-parent chain verified by commit reads:

899bf8c6538ba0fdb8d9eb7629ed334c2810aa33
→ e7265719c8f91d49b7f9f58259669a02258a727f
→ 11c1150e896a290a1a00fc23a8554dda3bc865d9
→ 07f1cff25ea5709c93eadd0386f627b6ac883199
→ d2a440d50b3a2154ab1701f6e1e657e4f931d902.

| Delta | Actual files and change |
| --- | --- |
| 899bf8c→e726571 | Exactly two ADDED files: P and PT. Initial PT already contains20 @Test methods. |
| e726571→11c1150 | PT ONLY. Adds claimAndRetireRaceHasNoEscapingAssemblyExecutor, one @Test. No P edit. |
| 11c1150→07f1cff | PT ONLY. Adds modeledRawPublicationFailureRetiresPreparationBeforeLaunchEscapes and transferredOutputDoesNotAuthorizeAfterDownstreamHostLoss, two @Tests. |
| 899bf8c→07f1cff | Direct compare contains exactly P and PT, both added. No pre-existing core/product blob changed. |
| 07f1cff→d2a440d | Exactly D198 provenance, ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS, PHASE_5_FUEL_DETOUR_CONTRACT; documentation only. |

P's blob is **70131f189b4b888f2869572e5de1c6d573e15aa0** at both initial and final implementation; direct raw content equality also passed. Final PT blob is **8e656099c2ba63fad87acce4e98c6934a3bae6cd**. Production source unchanged across corrections: **YES**. Corrective-test-only history: **YES**.

D198 provenance calls 11c1150 a “reserve-uncertainty/source and race-test correction.” That wording is inaccurate. RESERVE_UNKNOWN and its unconditional Throwable propagation at P318–325 already exist in e726571. No corrective production behavior change occurred. Reserve-uncertainty evidence is source inspection of the original/final same blob; only the claim/retire race test was added in corrective1. Initial20→intermediate21→final23 is actual history, not a predicted count.

## 3. Executable contract audit

### Preparation, claim and persistent shape (requested audits4–29)

| Property | Source finding and judgment |
| --- | --- |
| EarlyEvidence | P19–27 exactly root/process/generation/holder/lineage/viewIdentity/viewToken, all val. No raw host/O/W/trip/guidance/function. |
| Factory prechecks | P351–357 checks ORDINARY_LAUNCH, L belongsTo Holder, T belongsTo V, T matches H/L, Holder.matchesCurrent, V.matchesCurrent before C.prepare. Trusted preparation owner separately supplies original H CURRENT, raw pairing, producer and lane; factory has no raw host/O with which to prove them. |
| Early issuance/prepare | P359–363 mints ROOT/SDK_LINEAGE/HOST_GENERATION/VIEW_ATTACHMENT in stored C and has one lexical C.prepare, no loop/retry. C106–115 arbitrates exact current preparation. |
| Attempt shape | P334–347 compares realm/mode/four exact marker references/roles; no sealedIdentity/disarmed/cleanupFailed access. This is pure shape, not currentness. |
| Refusal/construction | P364 refuses with no handle/key. P365–376 best-effort exact disarm after successful prepare but construction failure, then propagates. No automatic cleanupSucceeded or general OOM recovery. |
| Adoption | Private P constructor; sole production handle construction P371. No fromAttempt/adopt/wrap/rebind/copyFrom surface. |
| RawCaptureKey | P34–38: private constructor, zero instance fields, no equals/serialization/resolver/back-reference. Internal issuer is called only by prepare in main source; tests can mint unmatched impostors. This is trusted-module composition, not hostile same-module security. |
| Handle durable state | P8–17 and128–133: C/Attempt/mode/four markers/early/key plus one lock, phase, binding, assembly claim, retired and outcome. No source/candidate/raw payload field. |
| Claim chronology | P has no beginLaunch. PT85→88→96 prepares, calls actual H.beginLaunch, then binds. D197 product raw-slot timing remains an owner precondition; fixture allocates its combined claim-containing RawSlot after beginLaunch. |
| Claim marker/binding | P139–151 checks claim.hostGeneration/root by identity, mints LAUNCH_CLAIM outside lock, commits once in PREPARED&&!retired. Duplicate same/different claim refuses; unused candidate marker never changes binding. Binding shape does not prove current H. |
| Local phases/outcomes | P55–60 and state writers implement exact six phases and four diagnostic outcomes. inspect has enum/Boolean fields only. No reason reopens a preparation. |
| AssemblyClaim | P62–68 has only handle identity. P154–163 allocates exact token/result then commits READY→CLAIMED. Other states refuse. |
| Not a lease/retirement | P165–181 checks exact stored claim, CLAIMED/RUNNING, !retired. PREPARED/READY/CLAIMED retirement terminalizes PRE_SEAL. RUNNING only marks retired; executor retains eventual cleanup. TERMINAL/TRANSFERRED/repeated retire returns ALREADY_TERMINAL. |
| Same-claim double assemble | P264–268 atomically compares CLAIMED/exact stored claim/owner/!retired, then RUNNING. Second caller Refused before capture, reserve, consume or cleanup; cannot retire winner. |
| Source/input/output retention | P75–105 invocation-local PreparationView/FinalCandidate/source; P107–118 output has exactly Binding, EarlyEvidence, ClaimBinding, mode, key. No stored function/source/candidate or mutable handle back-reference in output. |
| Exact comparison | P206–221 compares proposed C/Attempt/mode/four markers/key/binding and every EarlyEvidence field. Equal-role remints and any tuple2 dimension refuse before P296. No wrapper-identity-only shortcut. |

Claim binding and assembly locks safely publish the write-once binding; assembler first acquires the same lock for admission. No later writer replaces it. A valid caller cannot revive CLAIMED/READY after a terminal outcome.

### Validation, reserve and transfer (requested audits30–60)

P233 rejects inherited exact O monitor before H query; P225–228 tests currentRunning before and after each validation/source operation and discards the returned value if retirement won. Calls happen outside prepared lock. These are snapshots, not an atomic lock spanning external cores.

The full validate order P238–260 is exactly H.effectAtDelivery(stored process/H/claim/root,candidate host/O) CURRENT → stored Holder.matchesCurrent(L) → stored V.matchesCurrent(T,H,L) → H.checkBoundTrip with exact owner identity and O.isCurrentPendingLaunch(number,candidate.trip) → source.matches → H/L/V/H again → local current. H78–82/179–194 preserves the deterministic H→O edge; O1719–1724 compares pending launch generation and exact trip without mutation. No arbitrary AssemblySource function is passed into H.

PT103–153 checks actual private source slot/key/O/W/T/current pair/raw field/parent/trip/guidance/mode/lane and current accepted action. activeProducer is set only while the real same-adapter ORDINARY_GUIDANCE_EFFECT handler executes (PT157–186); S claims the exact step before handler and transfers after handler return, while Pco.finishRoot refuses live steps. No inspect count or fabricated currentRoot query. The fake trip slot is assigned during fixture setup, not inside a real factory-success reducer; it demonstrates independent exact-slot comparison, not production one-assignment enforcement. guidance is selected once into candidate, then compared by reference; core never re-resolves sharedGuidance or derives trip from guidance.trip.

P282–294 mints only late TRIP/GUIDANCE/DELEGATE_EPOCH, checks roles/realm and original attempt shape, constructs internal Identity with original mode/ROOT/LINEAGE/HOST/VIEW plus bound CLAIM. Marker/shape helpers are payload-free local allocation/comparison (C103), not arbitrary external callbacks. There are zero direct C.seal calls and exactly one lexical F.Binding.reserve at P296. P294 is the final local gate; no source callback intervenes.

F13–18 calls E86–90, which seals C before E/Binding allocations. Null reserve at P298 ends PRE_SEAL, meaning no returned Binding for this executor; C may remain blocked and FREE is not inferred. If reserve throws while no Binding returned, P318–325 terminalizes RESERVE_UNKNOWN, best-effort disarms exact Attempt and propagates the original Throwable. No invented E, cleanupSucceeded or retry. This was present in the initial blob.

Returned Binding is retained in invocation-local binding (P296 onwards) until successful transfer. P301 repeats exactly the same full validate on the same candidate, E uninstalled/unarmed. P304–305 preallocates raw-free evidence/result while cleanup ownership remains local. P306 brackets one consumeCapture; false/throw/retirement takes sealed cleanup and does not restore slot. P309–314 atomically commits TRANSFERRED only for exact RUNNING claim and !retired under local lock, then returns the preallocated result.

sealedFailure P195–203 terminalizes SEALED_CLEANUP while preserving retired, releases lock, revokes exact E, disarms exact C.Attempt, returns exact Binding. E144–146 and C124–126 are bounded denial operations with no injected user code. No cleanup success/FREE/root settlement occurs. P315–329 routes ordinary post-Binding exceptions through that denial, ordinary pre-Binding source failures to PRE_SEAL; VirtualMachineError/ThreadDeath propagate after attempted denial/classification. No reliable recovery from a failing VM or repeatedly failing allocation is claimed. A fatal interruption before/inside the exception path can leave state blocked; that is not evidence of ordinary safe cleanup.

No valid path returns READY/CLAIMED after executor failure. No raw capture is stored/restored by core. Internal output/claim constructors and companion helpers do not authenticate hostile in-module fabrication; accepted production call sites plus exact stored identity checks are the D197 boundary.

## 4. Schedule, retention and lock proofs

| Schedule | Exhaustive source consequence |
| --- | --- |
| tuple1 markers/handle plus coherent current tuple2 | Any different root/process/H/Holder/L/V/T fails P217–220; C/Attempt/marker/key/claim changes fail P210–216. P279 short-circuits before reserve. Even if every tuple2 currentness check could pass, none can bypass the earlier comparison. |
| Keep tuple1 typed values but supply raw A2/O2 | H exact host/O identity refuses. Wrong W/parent/current field is the trusted private-source comparison; false reporting is outside the accepted boundary. |
| Same W, T1→T2 under same H/L | Candidate T2 fails immutable comparison; candidate T1 fails V.matchesCurrent after replacement. Same W does not rescue either. |
| Retire before claim / after claim before assemble | P154 or P264 refuses, source/reserve0. |
| Retire during capture/pre-seal validation | Next P225–228/P279 fence refuses and terminalizes PRE_SEAL; no reserve after detected loss. |
| Retire after P294 final snapshot, before/during seal | Seal may legally occur. Binding null/throw has respective refusal/unknown handling. Returned Binding hits P301 local refusal and sealed cleanup, never transfer. No cross-core atomic seal0 promise. |
| Reserve returns, retirement during second validation | P301/P225–228 refuses, exact Binding revoked/disarmed and returned for cleanup. |
| Consume returns true, retire before/at final commit | P228 or P310 denies; capture stays consumed, exact sealed cleanup. If commit wins lock first, transfer is legitimate. |
| Transfer then retire | ALREADY_TERMINAL; recipient must perform fresh original H/L/V/raw/producer/mode checks before endpoint publication. Output is no lease. |
| Duplicate route / reused exact AssemblyClaim | READY election plus CLAIMED→RUNNING election allows one executor. Loser cannot invoke source or clean winner. |
| Old handle/key/claim/output versus successor | No registry/current lookup/overwrite API. Old C.disarm checks exact current Attempt; raw cleanup is original owner's exact slot/key comparison; output exposes no reset/retarget method. |

Durable graph: P→C/Attempt/markers/typed early/bound claim/key/local assembly identity; output→Binding/E/C and typed early/bound claim/key. H retains weak host/O wrappers and independent identity markers; L/V retain bounded identity state, V can transitively retain another current/pending typed interval as already qualified in D195. There is no new strong path to raw A/O/W/trip/guidance. Ephemeral candidate/source on the call stack can strongly retain raw data until unwind. Reflection supplements direct source/transitive review; it does not prove general SDK leak freedom.

Exactly one prepared arbitration lock, P128. All synchronized blocks perform local identity checks/state/allocations only. bindClaim's C marker allocation is before the lock; admission releases before source/H/L/V/F; sealedFailure releases before E/C. Existing H→deterministic O remains the only relevant nested cross-core edge; O monitor entry is refused, no O.capture wrapper. No Android/Kakao import, HostIngress/proxy/delegate implementation, registry/history/queue or raw durable collection was added.

## 5. Independent test evidence map, including limitations

T identifiers below are the actual final test methods/lines, not cases inferred from method names.

| Test | Method / PT line |
| --- | --- |
| T1 | factoryAndClaimChronologyFixTypedTupleAndExactMarkers /220 |
| T2 | prepareRefusalsAndAttemptShapeAreExact /237 |
| T3 | earlyFactoryChecksRootLineageAndAttachmentBeforeCPrepare /258 |
| T4 | modeledRawPublicationFailureRetiresPreparationBeforeLaunchEscapes /283 |
| T5 | exactProducerRawPairAndBindingTransferOnce /310 |
| T6 | transferredOutputDoesNotAuthorizeAfterDownstreamHostLoss /333 |
| T7 | claimSubstitutionsAndForeignClaimNeverReplaceOriginal /346 |
| T8 | everyOfferedTupleDimensionMustMatchTheStoredPreparation /359 |
| T9 | sameRawNewTokenAndSameHostLineageNewViewCannotRescue /399 |
| T10 | privateRawChecksEachRejectBeforeReserve /412 |
| T11 | hostLineageViewAndProducerLossAreIndependentPreSealRefusals /428 |
| T12 | ownerAndClaimRetirementBeforeAssemblyFailClosed /455 |
| T13 | lossDuringCaptureAndFirstOrSecondMatchStopsTheNextEffect /473 |
| T14 | postSealConsumptionLossAndThrowKeepExactCleanupOwner /494 |
| T15 | secondValidationThrowAfterRealSealRevokesTheReturnedEpoch /511 |
| T16 | originalOwnerOnlyClearsItsExactCaptureWithoutClearingSuccessor /526 |
| T17 | reserveNullAndPreSealSourceThrowAreTerminalWithoutE /540 |
| T18 | inheritedObservationMonitorRefusesBeforeHQueryAndReserve /552 |
| T19 | actualDuplicateSameAssemblyClaimHasExactlyOneExecutor /564 |
| T20 | twoClaimsRaceWithAccountedWorkersAndNoSleep /602 |
| T21 | claimAndRetireRaceHasNoEscapingAssemblyExecutor /636 |
| T22 | tripSlotAndOClaimMustBothBeCurrentWithoutHarmfulProbe /689 |
| T23 | durableFieldsContainNoRawGraphOrRegistryAndNoProductImports /699 |

Important assertion limit: C.phase remains PREPARED even after successful seal (C118–120). A test asserting PREPARED does **not** by itself prove reserve0 or unsealed. Below, no-reserve conclusions use P's short-circuit/control-flow proof as well as test result/counter evidence. There is no injectable reserve counter.

| D197 | Actual stimulus/assertion | Source supplement and limitation |
| --- | --- | --- |
| P1 | T1 fixes READY/early/markers/claim identity; T5 transfers. | P349–376 has sole handle/key publication; no runtime allocation count. |
| P2 | T2 occupied and dormant UNKNOWN C return Refused. | P364 returns before key/handle; no launch in core. |
| P3 | T2 foreign realm against original Attempt returns false. | P341 exact realm and private factory; foreign Attempt permutation not separately executed. |
| P4 | T2/T8 remint ROOT; T8 substitute typed root; refusal. | P212/P217; PREPARED alone is not no-seal evidence. |
| P5 | T2/T8 HOST remint/process/H changes refuse. | P213/217–218 plus H identity; wrong raw host not an isolated test. |
| P6 | T3 wrong Holder; T8 marker/Holder/L replacements refuse. | P212/218–219 and L115; no late adoption. |
| P7 | T3 wrong V, T8 marker/V, T9 new T refuse. | P213/219–220; full foreign-token matrix not dynamically enumerated. |
| P8 | T2 mode shape and T8 candidate mode fail. | P211/P341; no remode. |
| P9 | T5 transfer with original tuple, exact output references. | P206–221 and P292 preserve all identity fields. |
| P10 | T23 direct durable fields reject O/source/function/collections/imported classes. | Source and H/L/V graph supplement reflection; Any-typed raw fields require source review. |
| P11 | Fixture RawSlot stores exact key/W/T; T5 passes/consumes once. | PT95 occurs after beginLaunch; full product publication chronology is not this fake. |
| P12 | T8 wrong key/O and T16 foreign-key slot refuse. | H host/source identity covers wrong A; arbitrary hostile source outside contract. |
| P13 | T9 retains W, replaces T, refuses. | P220 + V.matchesCurrent. |
| P14 | T8 raw candidate and T10 currentPairView change refuse. | PT110–112 actual equality; no physical view. |
| P15 | T10 null capture refuses. | No core reinstall path; fake mutable slot is test infrastructure. |
| P16 | T23 no collection/map fields. | Full P source has no lookup/registry/current-A selector. |
| P17 | Fixture prepare→real H.beginLaunch→bind; T1 READY. | P itself never starts launch; physical no-external-seam placement still future. |
| P18 | T7 is same-H/wrong-root, despite its method name. | Foreign-H bind is source-proven by P140; not a dedicated executed case. |
| P19 | T7 new root/new H claim bind refuses and original preserved. | P140 exact root. |
| P20 | T7 different claim refuses. | Also violates root; same-root different claim refusal follows phase check P145, not isolated test. |
| P21 | T1 identical duplicate bind refuses, READY unchanged. | P145 prevents replacement. |
| P22 | T7 supersedes H claim; old assemble fails before matches. | P239 exact current H; retired-handle bind phase proof P145. |
| P23 | T12 obtains opaque claim, current true then false after retire. | P154–168. |
| P24 | T20 two ready/go workers yield one Claimed and one Refused. | Same lock READY→CLAIMED; attempted/completed2. |
| P25 | T12 retire-before-claim Refused, capture0. | P155 cannot reach executor/reserve. |
| P26 | T12 claim→retire→assemble Refused, capture0. | P264 refuses before source. |
| P27 | T13 retire in capture/first matches: FailedPreSeal, consume0, no retry. | P225–228 stops next operation/reserve. |
| P28 | T21 actual claim/retire race; terminal, capture0; T12 deterministic both orders. | Both threads accounted and no executor escapes. |
| P29 | T20 one claim; T19 winner blocked in capture, reused-claim loser Refused. | capture1/consume1 plus P264→RUNNING proves one lexical reserve maximum. |
| P30 | T8 individual tuple dimensions fail. | No complete independently current domain2 fixture; exhaustive conjunction P210–220 closes coherent tuple2 before reserve. |
| P31 | T9 same H/L with new T fails. | Old T stays stored and V refuses it. |
| P32 | T8 issues new successful L then proposes it; refusal. | P219 immutable L; L115 current exact reference. |
| P33 | T8 process/new H substitutions refuse. | Replacement H is not made fully CURRENT in that fake; P217–218 rejects even if current. |
| P34 | T8 newly admitted root substitution refuses. | P217 exact root, no current-root selector. |
| P35 | T7 duplicate/new-root claim refuses and old claim becomes stale. | No isolated candidate ClaimBinding substitution test; P214 exact bound reference closes it. |
| P36 | T8/T10 mode altered, FailedPreSeal. | P211 and PT130/114. |
| P37 | T2/T8 equal-role marker remints fail. | P212–213 uses reference equality, not C.Marker.equals. |
| P38 | T11 inactive H; T8 wrong O; T7 superseded claim refuse. | H197–217 exhaustively rejects wrong host/released/process; not every H state newly tested. |
| P39 | T11 pending reinit removes L, refuses. | T8 new L; L115–116 denies unavailable/foreign. |
| P40 | T11 retireExact V and T9 new token refuse. | T3 wrong V plus source identity; not every token state executed. |
| P41 | T8/T10 key/raw/pair/field/parent/lane mutations independently fail. | Token tests T9; capture's full physical checks remain trusted owner contract. |
| P42 | T22 wrong root trip slot with O match and O pending loss both fail. | PT113 and P251–255 are separate predicates; fake slot is mutable for negative probes. |
| P43 | T5 guidanceSelections1; T10 null selection; T8 wrong guidance fails. | PT132–136/PT113 retains one reference; no actual SDK getter. |
| P44 | T8 wrong trip/guidance and T16 wrong slot fail, consume0 where asserted. | P279–280/PT exactSlot show before-reserve refusal; no direct reserve counter. |
| P45 | T13 loss at capture/first/second matches stops consume; T11 initial H/L/V loss. | No hook at each H/L/V call; each checked bracket and short-circuit order are source proof. |
| P46 | T1 verifies claim marker role; T5 successful assembly. | P142/P283–293 source proves chronology; tests do not instrument marker allocations. |
| P47 | No injected late marker/Identity supplier. | P283–289 owns mint/role validation; wrong caller-supplied late marker path absent. |
| P48 | T5 output attempt/C/early/key exact; T1 early markers. | P292–293 constructs every Identity component; T5 does not assert every identity field. |
| P49 | T5 real Binding/E, T19 one capture/consume success. | One reserve site and one RUNNING winner; no fake Binding. |
| P50 | T17 externally disarms C, assembly FailedPreSeal/no consume. | P296–298 null path, no retry/FREE; separately presealed fixture not present. |
| P51 | Structural review: zero direct ownership.seal in P. | F→E→C remains existing reservation path. |
| P52 | T5 output E unarmed/uninstalled and C PREPARED. | E defaults, F reserve and absence of enter prove no consumption; phase alone does not mean unsealed. |
| P53 | T13 second matches retires after real reserve, exact revoked/disarmed cleanup. | T14 retires at consume hook before raw removal; exact consume→retire schedule is source proof, not a dynamic companion. |
| P54 | T14/T15 exact Attempt/C Binding, E revoked, C disarmed. | T16 proves raw successor slot only; full C/E successor cleanup is exact-attempt source proof. |
| P55 | Failure tests reject further claim; no Transferred. | No backward transition/unseal/remint retry in P. |
| P56 | T5 consume1/clear1/null slot/TRANSFERRED. | P306–314 final lock commit. |
| P57 | T19 losing same-claim call Refused, total capture1/consume1; T5 later claim Refused. | Loser has no source/cleanup branch. |
| P58 | T5 success removes once; T16 stale cleanup preserves successor. | Ordinary failure capture clearing remains owner responsibility; not all owner failure clear paths executed. |
| P59 | T23 output fields checked. | P107–118 exact source plus accepted typed transitive graph; reflection alone insufficient. |
| P60 | T5 early/bound/key/C/Attempt identities; T6 root identity. | Remaining typed values follow same retained EarlyEvidence and P304; no individual assertion for every field. |
| P61 | T6 H loss gives non-CURRENT; E still unarmed/uninstalled. | There is no actual fake endpoint/publication method; fresh-check predicate modeled only. Output methods grant no callback permission. |
| P62 | T23 one field named lock; T19 loser returns while winner waits in capture. | Source inventory confirms only one arbitration lock and no external call under it. |
| P63 | T13 capture/matches reenter retire without deadlock. | inspect reentry not separately stimulated; local-only monitor proof. |
| P64 | T13 reentrant capture/matches loss; T14 consume hook retirement. | No worker race around consume/final commit. P228/P309–313 exhaustively arbitrate both orders; no physical effect claim. |
| P65 | T19–T21 count both attempts/completions and outcomes. | Winner success maximum follows local elections; assertion failure inside adapter body cannot silently pass (see below). |
| P66 | T23 collection/map absence. | P's fixed field set has no queue/history/reset/retry counter. |
| P67 | T23 type checks; source has no imports. | Ephemeral Candidate Any/O explicitly excluded from durable bound. |
| P68 | T16 stale key cleanup preserves replacement slot; T6 stale output lacks current H. | Full successor output scenarios not dynamically built; exact keys/attempts/no lookup give source isolation. |
| P69 | T20/T21 ready/go, attempted/completed, per-worker results/errors, timeout/join/no-alive/no-sleep. T19 uses entered/release for forced overlap. | Different equivalent harness for T19; no missing-worker success. |

Harness review: T19 captures worker Throwable, releases its latch in finally, joins with a bound, asserts no alive thread, counts2 attempts/completions, verifies winner transfer and loser refusal. T20/T21 use per-worker slots with join happens-before, propagate stored errors and assert counts2. T21 need not force one ordering; T12 supplies deterministic both-order companions. S catches handler Throwables, but PT174 sets ran=true only after body returns successfully; PT184 then fails if an assertion/propagated worker failure was swallowed by S. These guards prevent a green result from a missing or failing body. No Thread.sleep. These are controlled JVM decisions, not concurrent Android-effect permission.

T4 explicitly models owner retirement/disarm after prepare before any beginLaunch/async escape. It does not inject an actual allocation or private product-slot failure and uses no fully active product host. T6 demonstrates a fresh H refusal predicate after transfer, not implemented HostIngress publication. PT.matchOverride exists but is never assigned a true override in tests; actual matches uses exactSlot. Parent/lane are fake facts. No real Binding internal allocation throw, real JVM OOM, Android raw pair, SDK guidance, endpoint publication or product producer placement is dynamically proved. None is automatically a core source defect under the accepted contract.

## 6. Final CI, counts and historical qualification

Fresh GET of existing run36297840386/job108559885219 and decoded job logs:
- checkout fetch and git log show exact 07f1cff25ea5709c93eadd0386f627b6ac883199;
- model tests479, pass479, fail0;
- :app:testDebugUnitTest executed, BUILD SUCCESSFUL;
- :app:assembleDebug executed, BUILD SUCCESSFUL;
- Upload debug APK failed: “Artifact storage quota has been hit”;
- run attempt1 completed with conclusion failure.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

This is existing exact-final implementation evidence, freshly inspected, not a D199 run or proof of every theoretical schedule. Initial run36297544626/job108559068525 and intermediate run36297757221/job108559656394 remain historical, never substitute for final SHA. Local D198 focused/full/debug were NOT RUN; D199 executes none.

Fresh textual annotation scan of all33 test sources: Prepared23, V28, Support34, Holder27, InitInvocationSettlement27, F/helper18, O24, H42, C46, E36, C/E82. LegacyTerminalSettlementAdapter separately has57 tests; do not confuse its name with InitInvocationSettlement27. Android753; unrelated FuelInput9+FuelReachability36=45; relevant708. Counts are source @Test inventory, not a newly parsed753-case JUnit XML report. FuelStationEvidenceAdmission24 remains relevant. D199 adds0/runs0.

## 7. Current product and authority

Whole40-main-source search confirms PreparedEvidence has0 actual app product callers and M/A PreparedEvidence refs0/0. P's calls to C/F/H/Holder/V/O and E through Binding are **dormant core references/callers**, not product integration. C/E/F actual app callers0/0/0; V product caller0; production Holder/Support0/0. HostIngress/proxy classes0/0.

M still owns17 raw callbacks, six Activity-target delegate assignments at3227–3232, INIT1/NEW1 at3261/3255, direct SDK starts0, legacy factories3 at725/761/3171 plus dormant B bridge1 at121 =4. M3133 raw-only view capture, M1125 publication before add/placeholder removal, voice null→true, sdkInitialized Boolean and absent production exact H/L/V/prepared tuple remain unchanged. A only installs/terminates SDK. No product bug above is repaired by this audit.

C production ownership UNKNOWN_BASELINE; no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN. PreparedEvidence PASS grants no callback delivery, SDK call, endpoint attachment, proxy ownership, Android lane, delegate installation, clean baseline, FREE or once authority. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. planning_dispatch=false; Fuel OFF; version0.5.21/code50 unchanged.

## 8. Exactly one successor and closeout

D196 §§5,8 explicitly deferred endpoint/port/proxy constructor and method signatures behind prepared custody. That prerequisite is now closed, but actual AssembledEvidence-to-clearable-raw-capsule transfer, endpoint/port API and thin proxy boundaries still need their previously deferred concrete design. No source-backed basis exists to skip directly to implementation or product wiring.

**NEXT EXACT TASK: GPT-6 Astra / Medium — POST-CUSTODY WEAK EXACT-A HOSTINGRESS / SIX-INTERFACE PROXY DESIGN / EVIDENCE AUDIT ONLY.**

Use actual P.AssembledEvidence with existing L/V/C/E/F/H and retained D167/D179/D196 obligations; freeze the endpoint/port/proxy APIs without reopening prepared custody. This successor is selected, not started.

D199 changes exactly this new audit and minimum current prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical D167–D198, MASTER/PHASE and all source/tests remain unchanged. Commit [skip ci], verify remote main, exact four-doc scope and content, then STOP. Documentation SHA is reported after commit rather than self-embedded.
