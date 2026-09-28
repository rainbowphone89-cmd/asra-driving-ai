# D238 — Accepted Attached endpoint, same-stack six-slot install/arm and onward ownership prerequisite design audit

Date: 2026-09-28 UTC / Asia-Seoul.
Repository: rainbowphone89-cmd/asra-driving-ai.
Verified input main: `ec03630d355c98a6aaef7219bcf58f191d37d10c`.
D236 implementation: `efb87a262a208ec8d41dd1bacab3885837ff5474`.
Scope: design/evidence/documentation only. Source0/test0/Gradle0/CI rerun0/SDK-device execution0.

## 1. Verdict, preserved closure and evidence scope

**Verdict A. Smaller concrete prerequisite API/test/ownership blocker: NO, bounded.** Existing types support exact original guidance → one proxy → one invocation-local SDK SlotPort → install receipt → separate arm → same-stack onward cleanup-ownership publication. The missing private owner disposition and local-only retirement branch are part of this integration slice, not a separate core prerequisite.

D236/D237 closure and R1–R5 CLOSED bounded remain preserved. D236 correctly disposes every successful Attached endpoint under its selected no-entry contract. Retaining an armed endpoint requires changing that selected success contract explicitly; current disposal/retirement must not simply be left in place. This audit makes no implementation change and no new execution claim.

Read current handoff prefix, full D237 audit/D236 provenance, D230 compose-success/pair/scope/retention sections, requested MainActivity/HI/Slots/Epoch/Proxy/SdkSlotPort paths, all specified core test files and D236 appended owner tests. Additional narrow P.retire and C diagnostic/seal/disarm/consumed-state inspection resolved post-transfer reference and pending-state questions. No whole-history review. Current recursive tree has no AGENTS.md.

Anchors refer to current source, identical to the pinned D236 implementation for these files: M=MainActivity.kt; HI=LegacyGuidanceHostIngress.kt; S=LegacyGuidanceDelegateSlots.kt; E=LegacyGuidanceDelegateEpoch.kt; Proxy=LegacyGuidanceDelegateProxy.kt; Port=LegacyGuidanceSdkSlotPort.kt. MainActivity and action files are under app/android/app/src/main/kotlin/com/rainbowphone89/asra.

**Two important qualifications:**
1. Exact pre-entry callbacks are not always harmless no-ops. HI WeakIngress.entry detaches the exact unexpected producer and poisons its PREPARED C interval. Effects remain denied; successful survival until future entry is conditional.
2. E itself retains its exact InstallReceipt as existing install evidence. The accepted owner needs only an invocation-local receipt variable and must add no durable receipt/SlotPort/proxy field. “Receipt need not become durable” does not erase the existing E.installReceipt field.

## 2. Current pipeline and exact identity source

Freeze these separate operations, not a combined install-and-arm API:

```text
proxy = LegacyGuidanceDelegateProxy(endpoint.weakIngress)
port = LegacyGuidanceSdkSlotPort(exactCapturedGuidance, proxy)
installed = LegacyGuidanceDelegateSlots.install(endpoint, port)
Installed(receipt) -> LegacyGuidanceDelegateSlots.arm(endpoint, port, receipt)
```

Refused/false/throw never authorizes onward transfer. No direct MainActivity six-setter implementation or cleanup loop.

M1208's captured FinalCandidate remains in acceptedFinalBody's lexical scope through compose return. M1230 reads guidance once; M1232–1233 stores that exact KNDriveGuidance reference in the candidate. On Attached, the same source candidate was consumed and reconciled by HI77–125 before constructing its RawCapsule. The accepted stack may borrow captured.guidance as the exact KNGuidance/KNDriveGuidance object for the SlotPort. Check the expected candidate/preparation/raw tuple and consumed state, use a checked concrete cast if needed by the Any-typed field, and deny on mismatch. Do not reacquire KNSDK.sharedGuidance or guidanceAccess.read, resolve a “current” guidance, or add a durable guidance field.

Proxy17 implements the six real interfaces with one immutable ingress field. Construct one proxy from the returned endpoint.weakIngress, use that same object for every delegate property. Proxy.binding/proxyKey are ingress-derived identities; no A/O/W/trip/Activity payload field is needed.

Port7 stores exactly original KNGuidance and proxy for the synchronous operation. Its matchesOriginal uses reference identity and main lane, read classifies NULL/EXACT_OWN/FOREIGN/READ_FAILED, setOwn checks lane and detached, and clearOwn compares actual identity before clearing. Endpoint/epoch/proxy/receipt never retain this port. It remains live through install, immediate arm and any same-stack failure cleanup, then becomes releasable.

## 3. Install and arm source semantics

| Stage | Exact current behavior and evidence limit |
| --- | --- |
| Identity admission, S45–49 | install requires port.proxyKey.binding===port.binding and exact endpoint weak proxyKey/binding. This early mismatch refusal is outside finally and performs no cleanup of a foreign port/endpoint. Trusted integration constructs exact objects before calling. |
| Preflight, S53–57 | endpoint.installFresh before/after reads; all six must report NULL_SLOT. State/location/route/safety/voice/CITS order follows Slot.values. |
| Writes, S59–72 | Freshness and immediate NULL read; recordSetterAttempt before the setter; attempted flag before setOwn; fresh post-setter and recordSetterReturn; separate exact readback and recordInstallReadback. A throwing setter may already have written. |
| Finish, S73–81 | Full six EXACT_OWN reread with freshness, final installFresh, E.finishInstall receipt, then armFresh. Installed means six reported attempted/returned/verified bits and installComplete; arm has not yet been performed. |
| Arm, S93–105 | Same endpoint binding/proxyKey, not already armed; armFresh, six actual EXACT_OWN rereads bracketed by armFresh, final armFresh then E.arm(exact receipt). |
| Epoch, E133–143 | finishInstall requires all six masks, no installing slot/revocation/cleanup failure and not armed. arm requires receipt belongsTo this epoch and ===stored receipt, not revoked/cleanupFailed/already armed. On success installed+armed, not revoked/cleanupFailed at decision; surrounding freshness excludes loss/start changes. |
| Failure, S82–89/S106–112 | Entered transaction failing to succeed detaches and sweeps via cleanup as applicable. Arm's identity/already-armed early return is outside finally. Never use a repeat arm or foreign call as cleanup authority. |
| Cleanup, S117 onward | Requires exact binding/port/proxyKey and revoked epoch. Sweeps all six, including untouched/possibly-written setters; exact-own compare/clear/readback, preserves foreign, records per-slot outcomes. Failed/foreign observations remain sticky even if later null. Nonclean result disarms/marks C cleanupFailed. |

Sequential SDK properties are **not an atomic six-field transaction**. Receipt proves reported exact reads, not that independent writers cannot mutate another field later. An observed foreign/read failure is sticky. No assertion is made that an unobserved foreign mutation is detected instantaneously. The bounded original-lane/trusted adapter contract, denial before entry, and later exact evidence requirements remain necessary.

## 4. Armed is not entered; callback reentry is fail-closed

E95 active() means installed+armed+not revoked/cleanupFailed/lost, but does not itself consume C. E196 claimFirstStart first requires ownership.matchesConsumedAttempt. claimDelivery/deliveryStillCurrent/voicePermission/claimEnd/endEffectsStillCurrent likewise require consumed C, with additional start/presentation claims for effects.

HI.basic requires consumed C for FIRST/DELIVERY/TERMINAL. HI.started separately checks exact guidance, inherited-O absence and consumed tuple. FIRST/DELIVERY do not require producerCurrent; they do require their own epoch phase/association/current originals. This is phase separation, not authorization to execute first-start now.

Actual pre-entry behavior, HI421 onward:
- Off-lane, detached or wrong-guidance ingress: denied without forwarding.
- Exact original guidance on app lane while C is PREPARED/unconsumed and epoch unrevoked: WeakIngress.entry detaches PRE_ENTRY_FAILURE, then ownership.cleanupFailed(attempt), and returns without first/delivery/voice/terminal effects.
- Thus a synchronous callback during a setter can detach before the setter returns. A late write still needs Slots' outer sweep. A callback after arm and before future entry can destroy the pending interval and leave inert SDK proxy references.
- Voice returns false; no START observation, association execution, UI/voice forwarding or terminal effect is authorized before entry.
- Post-handoff pre-entry callback does not promise SDK field cleanup: HI.detach does not sweep six slots. The old local SlotPort is gone. Residual proxy slots are inert through detached WeakIngress and C denial; no automatic recovery, retry, clean receipt or FREE is claimed.

**ARMED != ENTERED != ACTIVE PRODUCT; ARMED does not authorize FIRST START.** This separation permits a dormant install/arm structural slice. It does not promise a robust indefinitely parked production interval in the presence of unexpected callbacks.

## 5. Pair, scope, composing and exact chronology

M LegacyGuidanceOriginalAPort.matchesLocal/parentMatches/checkpoint gates need the exact pair plus endpoint/current A/W relation. Pair must survive with a successful endpoint. launchProducerCurrent requires exact active scope/pair/key/root/claim/trip/mode, but does not require composing. publishExact requires both active and composing.

HI235 fresh requires producerCurrent only for INSTALL/ARM. Therefore:
- pair and scope are already published by genuine D236 accepted issuance;
- composing=true brackets compose/publication only;
- after receiving and adopting the exact Attached endpoint/binding, set composing=false in a compose-only finally;
- keep scope.active=true and its exact slot through proxy/port construction, install, receipt and arm;
- on successful onward ownership publication, close scope.active/composing and conditionally clear only that scope slot;
- preserve exact originalPairSlot and endpointPublicationSlot;
- no async scope, deferred install, repeat arm, remint or posted continuation.

FIRST/DELIVERY may later operate without accepted scope only if their separate consumed/association/currentness contracts are satisfied. No such execution or entry expression is designed here.

Frozen sequence:

| Step | Operation | Cleanup owner |
| --- | --- | --- |
| 1 | Genuine admitted D236 capture/consume/compose, adopt Attached and Binding immediately | Accepted owner NO_ENTRY |
| 2 | Close composing only; borrow exact captured guidance; construct one proxy and local SDK port | Accepted owner |
| 3 | install(endpoint,port); require Installed(exact receipt) | Accepted owner; Slots owns physical write/cleanup operations |
| 4 | Separate arm(endpoint,port,receipt); require true | Still accepted owner; arm alone does not transfer |
| 5 | Immediate post-arm evidence fence in §6, no further SDK/parent seam | Still accepted owner |
| 6 | One-way field-only cleanup disposition publication under owner lock | Ownership moves to exact already-published A/pair/endpoint |
| 7 | Nested local finally closes exact scope; no pair/endpoint disposal | Onward endpoint owns retained interval |
| 8 | Existing final-handler finally calls disposition-aware retire | Local producers/custody slot retire only on success; D236 no-entry otherwise |

## 6. Success linearization matrix and post-arm freshness

Select **design family B**: private owner-local one-way disposition, semantic states NO_ENTRY (default) and ONWARD_ARMED_TRANSFERRED. Names may differ in implementation. This state chooses cleanup responsibility only; it cannot be consulted as callback/entry permission, exposed as an Activity armed flag, supplied by a caller, reset or reused.

The sole publication point is the same accepted stack **after arm returned true and the immediate post-arm fence succeeded**, then owner-lock field-only comparison/publication. Installation, a receipt, armed diagnostic alone, acceptedCount or Attached alone is insufficient.

| Required relation | How established / final use |
| --- | --- |
| Exact owner admission | Existing genuine finalVisiting/SUCCESS/accepted once, !retired, correct disposition and original lane; repeat field-only owner decision under lock. |
| Fixed source/candidate | Same captured/preparation/A/O/W/trip/guidance, readAttempted once, consumed=true/rawConsumed=true/capsule=null. No reacquisition. |
| Exact publication | A.originalPairSlot===pair; endpointPublicationSlot===returned endpoint; scope exact/active/pair exact; composing=false; pair.publicationUsed true. |
| Fixed A attachment | Original A/O/W/canvas references, custody record and owner slot still exact; no replacement/resolver. Field checks repeat after arm before publication. |
| Exact proxy/port/binding | One proxy from endpoint.weakIngress; port binding/proxyKey exact; matchesOriginal of that same captured guidance established before operations. Concrete immutable relations persist. |
| Installation and arm | Installed receipt and arm==true from this one invocation, not reconstructed from diagnostics. |
| Epoch/endpoint | Immediately outside owner lock inspect installed+armed, !revoked, !cleanupFailed, lossMask0, start UNCLAIMED, presentation NOT_STARTED; weakIngress.detached false. Snapshot veto only, not a lease. |
| C pending state | Exact binding ownership/attempt/identity from compose; C still PREPARED, !reuseConsumed, !preparationDisarmed, !cleanupFailed, no host/lineage loss. Recheck existing diagnostic outside owner lock. No enter/observe/FREE call. |
| H/O/L/V/parent | Reuse the final successful armFresh inside arm: exact H CURRENT/O pending trip/L/V and parent bracketing, immediately before field-only E.arm. No new raw external seam is allowed between that evidence and the marker. |
| Six slots | Reuse arm's six actual EXACT_OWN readbacks as sequential evidence; do not claim they are globally atomic or a durable slot lease. |
| No competing cleanup | No endpoint disposal attempted/confirmed, no unresolved cleanup, no H cleanup debt/drain in progress/result, owner not already retired; compare own fields under lock. |
| Publication | Under owner lock only local field comparisons and one-way disposition write; release composeEndpoint's old-owner reference as an ownership transfer to the already exact A slot, not as a disposal confirmation. No external operation inside. |

**Post-arm rule:** do not call endpoint.armFresh after success: HI.basic explicitly rejects armed==true in ARM phase. Do not call D236 acceptedFresh either: it requires !rawConsumed/capsule present and P assembly CLAIMED/RUNNING, which are no longer true. No new core post-arm permission API is needed.

For this minimal continuation, the fence adds current owner/A/pair/scope/endpoint field checks plus epoch/C diagnostic vetoes and the detached atomic flag, all outside the transfer lock except repeated local fields. It reuses arm's final H/O/L/V/parent evidence because E.arm and immediate bookkeeping introduce no SDK getter/setter/parent callback seam. No extra six SDK reads or extra parent getter are required. This is a bounded immediate handoff, not “all checks are current forever.”

If implementation inserts any new reentrant raw seam after arm (logging with raw getters, widget query, callback, or new slot read), this frozen minimal evidence reuse is no longer applicable. It must remove that seam or explicitly fence it with the same fixed-original post-seam checks before transfer; never blindly reuse the earlier arm result. Asynchronous H/L/V loss between checks and marker can still leave an ineligible retained endpoint. It grants no entry/effect authority; later consumer must independently validate its exact facts. Arbitrary scheduler/global lease safety is not claimed.

## 7. Retirement design and durable owner

Current conflict is exact: M1275 disposes Attached, M1293–1300 disposes again as needed and clears pair, and M997/M1305–1360 finally retires endpoint/P/C/H/O/pair. P.retire on TRANSFERRED returns ALREADY_TERMINAL, but independent C.disarm/H drain still destroys eligibility. Removing only one detach call cannot solve this.

Select disposition-aware retire rather than a returned Boolean: retire is called from many exceptional/reentrant paths, not just runFinal's handler. All must consult the same irreversible cleanup ownership decision. Keep the outer finally and make its behavior correct.

| Resource | After successful onward publication |
| --- | --- |
| Owner retired/commands | Mark locally retired; revoke/null final gate, workerContinuation, factoryReply, routeReply, routeCommand/finalCommand and unneeded local producer references. Gate.fail is a gate-local flag operation, not C/H failure; call outside owner lock. |
| Accepted scope | Always set composing=false/active=false; clear A.acceptedProducerSlot only ===exact scope, even on exception. |
| Custody slot | Clear A.originalRootCustodySlot only ===this. Do not retain it forever as the endpoint owner. Delayed commands remain denied by retired state. |
| Pair and endpoint | Preserve exact A pair/endpoint slots. Drop old owner's composeEndpoint strong reference at transfer/local retirement; A endpoint slot now owns the raw capsule graph. |
| P | Already TRANSFERRED. HI carries AssembledEvidence with binding/early/claim/mode/key; it does not need the original P handle. Local prepared reference may be dropped without P.retire/C.disarm. No P reuse/reset. |
| Other typed owner fields | key/early/claim/ClaimBinding may be released after exact local cleanup or left as raw-free diagnostics; no permission can be rebuilt. Keep the one-way disposition. Retaining raw-free composeBinding as transferred evidence is safe; never label it unresolved no-entry debt or use it for later cleanup/entry. Failure binding obligations must remain as D237 requires. |
| H/O | Preserve exact pending launch. Do not create a new ExactHostCleanupDebt, call H.fail/O.failPendingLaunch or drainExactHostCleanup on the transferred owner's behalf. |
| C/epoch/slots | Preserve sealed PREPARED, unconsumed/undisarmed C and armed/unrevoked epoch plus exact proxy fields. No cleanup/noEntry receipt/START/FREE/root settlement. |

Guard the old owner's no-entry helpers as well as retire: a later disposeOwnEndpoint fallback must not rediscover and detach the transferred A slot; a later explicit drain must not recreate or discharge transferred H debt. Return a truthful not-owned/no-action diagnostic, not a successful cleanup report. Do not alter R3's no-entry inherited-O/debt semantics. A retire/reentry that wins before the marker leaves NO_ENTRY/retired and vetoes transfer; no resurrection.

Before marker, including arm==true but final evidence/owner check failure, accepted invocation remains no-entry cleanup owner. After marker, disposition is never rolled back: subsequent local finally/outer catch retires only local producers. An exception after marker does not authorize the old owner to destroy the transferred interval. Keep the marker→scope-close tail field-only with nested finally; fatal conditions are source-ordering obligations, not a promise of successful VM recovery.

A.endpointPublicationSlot + exact OriginalPair + endpoint.weakIngress.binding/proxyKey supply sufficient durable original identity. **New durable onward token: NO.** A future separately authorized original-A step would locate those exact slots, binding attempt/identity and pair key/root/claim/mode/W/trip and check current A/O/W, H/L/V, epoch/not detached; absence/mismatch/poison denies. This describes discoverability only, not a new entry algorithm, vendor invocation or delayed install permission.

## 8. Failure cleanup ownership and report observability

Until marker, keep the exact local port available for slot disposition. Slots performs physical identity reads/clears; MainActivity must never duplicate direct SDK setter logic.

Ordinary install Refused or arm false through their transaction body runs internal synchronous detach/cleanup. Caller must not infer allClean from those return types. Preserve exact binding and unresolved diagnostic facts; then close local scope/pair and execute D236 no-entry retirement. Returned mismatched-port/already-armed early refusals do not run that finally; exact single-shot construction makes these unreachable normally, and caller still owns its own failure cleanup, never a foreign port.

**Post-arm loss / exceptions outside the Slots call require an outer slot-cleanup responsibility.** Successful arm has no failure finally to run later. Keep a local “slot work started / caller still owns cleanup” fact from before install until the marker. On any no-transfer exit, ensure endpoint denial/disposition attempt and a bounded synchronous S.cleanup(exact binding, exact port) sweep while the port exists. A single outer unwind sweep may repeat the core's internal sweep; it is deliberate exact cleanup of possible late writes, not reinstall/rearm, endpoint retry authorization or a background cleanup loop. Record its CleanupReport if obtained and sticky epoch/C failure; no false success when it throws. D236 endpointDisposalAttempted still bounds the owner's own detach attempts.

Use nested finally so a detach exception cannot by itself skip available slot sweep/local scope close/H debt retirement; establish epoch revocation through existing denial operations before calling S.cleanup. If denial or sweep is incomplete/fatal, preserve exact endpoint/binding uncertainty, propagate fatal, close possible local fields and never mark onward/clean. This is future integration ordering, not a newly demonstrated defect in the closed no-entry D236 slice.

**CleanupReport API shape blocker: NO. Later SlotPort retention required: NO for this bounded slice.** Success is decided only by Installed+arm+exact fence. Failure remains denied without a full-clean receipt; E stores sticky per-slot cleanup evidence and binding preserves exact realm/epoch identity. A caller-owned post-arm unwind can directly obtain S.cleanup's existing report. No new install/arm result type is required. After synchronous best-effort sweep, unknown/foreign/failed remnants stay inert/denied and are not retried or released. This verdict does not promise later recovery or reclamation; requiring such recovery/FREE would be a separate task needing its own raw-source/cleanup design.

E.noEntryCleanupReceipt requires revoked epoch, no consumed tuple, recorded no-entry disarm, all six detached confirmations, originalLaunchCleaned, producersRetired, no sticky failure. This slice needs no such receipt and must not synthesize these facts. Even allClean=true from slot sweep is not original-launch/producer proof. Success arm path must not issue a cleanup receipt.

## 9. Cleanup ownership matrix

Rows split into publication/raw/slot facts and authority/cleanup facts to keep all resources explicit. “Close own” always means identity-conditional, foreign preserved. “Unresolved” never means clean.

| # / schedule | Endpoint / pair / scope | Proxy and six values | InstallReceipt |
| --- | --- | --- | --- |
| 1 Compose Attached, not yet installed | Endpoint+pair published; scope active, composing closes | Local one proxy/port may be constructed; no write yet | None |
| 2 Install Refused before setter | Endpoint denied/disposition attempted; close own pair/scope; retain exact endpoint if disposition unknown | No own write; NULL/foreign/read-failed preflight; sweep all as applicable, never clear foreign | None |
| 3 Install Refused after partial writes | Same no-entry disposition/local close | Prefix/possibly-written slots swept by exact port; own clear only; foreign/failed sticky | None normally; may have transient finish receipt before later freshness refusal, not returned as success |
| 4 Installed then arm false | Deny/dispose and close own pair/scope | Six proxy values may exist; arm finally and bounded unwind sweep remove own/preserve foreign | Exact local receipt discarded; E may retain its evidence |
| 5 Arm+fence+marker succeeds | Endpoint+pair persist; scope closes and slot clears | Six reported exact fields retain same proxy; port local ends | Local variable released; E stored receipt remains |
| 6 Reentrant detach during install | Detached endpoint loses raw/publication; exact scope finally closes even if drop already cleared slot | Setter may write after nested detach; outer sweep required; proxies denied | No usable success receipt |
| 7 Slot becomes foreign and is observed | Endpoint denied; own pair/scope close | Foreign untouched; other exact own fields swept; sticky failure even if foreign later removed | Never onward authority |
| 8 Setter throws after possible write | Endpoint denial/disposition then local close | attempted bit already set; all-six sweep handles possibly-written field | No successful install result |
| 9 Getter/readback fails | Endpoint denied; own pair/scope close | READ_FAILED is sticky; remaining fields swept; unknown field not presumed null | No usable onward result |
| 10 Post-arm exact loss before marker | No transfer; endpoint denial then own pair/scope close | Owner's local port must perform S.cleanup; arm's success finally did not do it | Local receipt provides no cleanup/entry permission |
| 11 Exception/fatal after arm before scope close | Before marker: row10. After marker: pair/endpoint transferred, local scope finally only | Before: local sweep attempted. After: old owner does not clear transferred six fields | No new durable owner receipt |

| # | Epoch / P | C / H-O | OriginalRootLaunchCustody / next cleanup owner |
| --- | --- | --- | --- |
| 1 | Uninstalled/unarmed; P TRANSFERRED | Sealed PREPARED/unconsumed; exact pending H/O | NO_ENTRY retains obligation until actual marker |
| 2 | Revoked when denial completes; possible cleanupFailed; P TRANSFERRED | C disarm, sticky failure if appropriate; original exact H/O drain | Slots+local port physical cleanup, owner D236 launch/local cleanup |
| 3 | Attempt/return/verification masks record reached prefix; revoked, unknown failure retained; P TRANSFERRED | C denied, never FREE; exact H/O drain | Same, including potential write despite throw |
| 4 | installComplete may remain true; armed false on normal failure; revoked/possible cleanupFailed; P TRANSFERRED | C denied; exact H/O drain | Same; no repeat arm |
| 5 | installComplete=true/armed=true/start UNCLAIMED/not revoked or failed at handoff; P remains TRANSFERRED | C PREPARED/sealed/not disarmed/not consumed; H/O exact pending preserved | One-way onward state; local-only retire and custody-slot release; retained endpoint owns interval |
| 6 | Revoked; P TRANSFERRED | Disarmed; exact unexpected pre-entry callback additionally C.cleanupFailed; H/O owner drain | Nested denial does not discharge outer possible late-write duty |
| 7 | Sticky epoch cleanupFailed; P TRANSFERRED | C denied/cleanupFailed; H/O exact drain | Typed unresolved obligation retained; no later port or recovery promised |
| 8 | Revoked; cleanupFailed depends on actual sweep, throw alone not proof of failed cleanup; P TRANSFERRED | Denied; H/O exact drain | Caller retains obligation until synchronous sweep attempt; no fake receipt |
| 9 | Sticky epoch/C cleanup failure; P TRANSFERRED | Denied; H/O exact drain | No onward, best-effort all-six sweep, exact debt |
| 10 | May still show armed=true but revoked after denial; P TRANSFERRED | C disarm; exact H/O drain | Accepted invocation owns post-arm failure until marker, must sweep |
| 11 | Before marker: denial, raw/slot uncertainty if fatal. After marker: preserve transferred state subject to endpoint's own later loss | Before: no-entry; after: do not disarm or fail H/O from old owner | Nested finally; fatal propagates; no assertion fatal cleanup completed |

A later pre-entry callback after successful handoff is an additional conditional loss case: existing WeakIngress detaches, revokes/disarms and poisons C, pair/endpoint publication drops, SDK slots may retain detached proxy. No old owner cleanup mode is resurrected, no port is durably stored, and future entry must deny. Physical lifecycle/complete later cleanup ownership is not made product-ready by this slice.

## 10. Retention graph and reference release

| Durable edge after successful handoff | Purpose / limit |
| --- | --- |
| A.originalPairSlot → exact pair | root/key/claim/mode and weak W/trip; no guidance field |
| A.endpointPublicationSlot → HI → RawCapsule | Strong exact A/O/W/trip/guidance/OriginalAPort; OriginalAPort retains original A and pair |
| guidance's six delegate fields → same Proxy | Physical SDK properties retain one delegate identity; inherited real-property tests support adapter behavior, not native lifecycle proof |
| Proxy → WeakIngress → weak HI target | WeakIngress also owns binding/proxyKey/detached flag; proxy does not strongly retain endpoint/raw Activity |
| HI evidence / WeakIngress → Binding → epoch/C attempt identity | Typed exact interval identity; E internally retains install receipt, not SlotPort/raw guidance |
| H/O pending tuple and C sealed PREPARED | Required facts remain pending for a separately authorized future step, not consumed now |
| Old custody owner | Locally retired, capsule null, command/reply/gate/continuation references released, custody slot cleared; composeEndpoint released. Remaining weak/typed diagnostics confer no authority |
| No durable edge | SlotPort, source, candidate, accepted context, local proxy/receipt variables and lexical scope need no new long-lived storage |

This graph is sufficient for conditional future callback routing once separately authorized gates are met. It is not a transitive GC/leak theorem or an assertion SDK fields can never be replaced.

## 11. Existing evidence and deterministic next-slice testability

Source counts in the inspected test files: Slots19, actual SDK SlotPort6, Proxy4, HostIngress14; owner85 total with D236 integration15. These are source inventories, not a new execution run or a fabricated aggregate Android log count.

| Inherited test source | Evidence reused / qualification |
| --- | --- |
| LegacyGuidanceDelegateSlotsTest | Exact six identities and separate arm, prefix0–6 refusal, foreign preservation, attempted masks, nested detach/late write outer cleanup, final reread loss, read/clear failures, sticky transient foreign/getter failures, arm reread loss, producer loss, all-six sweep. The test named setterWritesThenThrows uses fake onSet before FakeSlots assignment at the throwing slot; do not mislabel that particular fake body as proof of actual post-write throw. |
| LegacyGuidanceSdkSlotPortTest | Six real typed properties using one proxy, foreign/null clear refusal, off-lane rejection before SDK access, transient read/foreign sticky failure, real-property install/arm, and actual setter callRealMethod followed by throw with cleanup. Mockito CALLS_REAL_METHODS bypasses KNGuidance constructor and exercises delegate accessors only. |
| LegacyGuidanceDelegateProxyTest | Six interfaces, one durable WeakIngress field, 17 typed callback forwarding, main-lane checks, wrong guidance/detach/weak-null denial. Positive callback tests use existing entered fixture; they do not authorize entry in the next owner slice. |
| LegacyGuidanceHostIngressTest | Same candidate transfer/publication/disposal, publication/producer/parent loss, explicit pre-entry unexpected producer poisoning, consumed-path callback freshness and observer monitor denial. |
| D236 owner appended15 | Genuine accepted capture/read/consume/Attached disposal, occupied slots, preclaim, null/throw/mutation, publication loss, modeled false/throw disposition, capsule-null retirement, binding/successor/non-reissue/reserve unknown. They currently prove deliberate disposal, not onward armed survival. |

**Actual SDK SlotPort deterministic testability: YES, source-backed; no separate production testability prerequisite.** D236's plain KNDriveGuidance Mockito mock returns null getters by default and does not automatically persist setter values, so it cannot be used unchanged for a positive slot install test. Configure fixture-local typed backing variables with doAnswer setter writes (including null for cleanup) and getter answers for all six inherited delegate properties. Return that exact concrete KNDriveGuidance through existing GuidanceFake once. Actual LegacyGuidanceSdkSlotPort and actual one Proxy then exercise real adapter logic. Existing KNGuidance CALLS_REAL_METHODS tests are an alternative evidence pattern for field accessors; the concrete KNDriveGuidance six-field configured integration has not yet been executed.

Failure injection is fixture-only: getter throws/transient foreign, setter writes then throws, nested proxy callback/detach, field replacement, clear failure; no Shadow/static SDK getter interception, no new dependency or production injection boundary. Assertions/counters must be outside callbacks so downstream catches cannot hide failure.

The next implementation needs focused accepted-owner integration evidence, not duplication of every Slots core invariant:
1. Positive actual admitted source, one read, exact concrete guidance/proxy/port, six same proxy fields, separate install/arm and final marker; closed scope but retained pair/endpoint/H/O/C, locally retired old owner/custody slot cleared.
2. Existing read0/denial/one-shot/R1–R5 tests preserved or explicitly updated only where new successful tail legitimately supersedes disposal. D236 positive disposal tests need truthful new success/failure coverage, not silent assertion deletion.
3. Partial setter write-throw and arm failure through actual SDK port; no transfer, all-six cleanup attempt before exact H/O no-entry cleanup, foreign/sticky failure preserved.
4. Setter-time exact pre-entry proxy callback: effects0/voice false, detached/poisoned, outer late-write sweep. After-arm pre-entry callback: conditional survival loss and future ineligibility, never effect delivery.
5. Scope composing=false during install/arm; active through arm; scope false/slot null afterwards, pair still required.
6. Reentrant retirement/owner-slot or record loss before marker denies transfer; post-arm loss/exception invokes explicit local slot sweep. No SDK accessor/fake callback hidden assertion.
7. Delayed duplicate retire/dispose/drain on successfully transferred old owner preserves exact pair/endpoint/slots/C/H/O; successor identity remains untouched.
8. No second guidance read, install/arm retry, durable SlotPort/proxy/raw candidate field, C.enter/vendor entry/START/FREE/root settlement. Fatal schedules source-proven unless actually modeled and asserted.

No new tests are written or run by D238. Inherited final CI remains D236 run36381177466/job108797071378 at efb87a262a208ec8d41dd1bacab3885837ff5474, as independently pinned by D237: model479/479, full Android unit/Kotlin/debug PASS; artifact quota upload FAIL, workflow FAILURE. This does not execute the proposed onward integration.

## 12. Product gates, limits and exactly one next task

D222 physical attachment/lifecycle remains dormant; OriginalAPort product UI/voice writer migration remains OPEN; production C UNKNOWN_BASELINE cannot mint a clean attempt. These are product activation gates, not smaller blockers to isolated clean-realm dormant structural tests of install/arm/ownership. Real SDK callback behavior and physical slot retention are not certified by fake/property tests.

R1 final admission, R2 execute-only worker, R3 inherited-O debt discipline, R4 attachment transaction and R5 exact returned P/H adoption remain CLOSED bounded. Proposed later owner orchestration must preserve those paths; D238 source changes0.

No C.enter expression or implementation, vendor INIT/NEW, association execution, callback activation, physical lifecycle/voice/UI migration, C FREE or root settlement is designed or implemented. Future discoverability only was assessed; it does not authorize that step.

**Exactly one NEXT EXACT TASK: DORMANT ACCEPTED ATTACHED ENDPOINT / SAME-STACK SIX-SLOT INSTALL-ARM / ONWARD OWNERSHIP TRANSFER + DETERMINISTIC TESTS ONLY.**

Selected, not started. Bound the implementation to private dormant accepted-owner integration and focused deterministic tests using existing Proxy/SdkSlotPort/Slots/Epoch/HI contracts, including mandatory post-arm failure slot sweep and one-way local-only retirement. Install/arm plus onward ownership must then receive its own independent audit before any entry continuation.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Activated product delegate install0/arm0/C.enter0/INIT/NEW0/C FREE/root settlement0. Product caller/real driver remain absent.

Documentation only: this D238 audit and minimum additive authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md; historical sections preserved. Commit [skip ci], final main reverified and reported. **STOP.**
