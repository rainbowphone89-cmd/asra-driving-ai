# D249 — Armed/PREPARED endpoint / exact installed-proxy recovery / six-slot cleanup custody design audit

Date: 2026-09-28. Requested model/reasoning: GPT-6 Astra / Medium.
Scope: design/evidence audit and documentation only. Source0/test0/Gradle0/test execution0/build0/CI rerun0. No recovery, cleanup wiring, C.enter, INIT/NEW or FIRST implementation.

## 1. Verdict, authority and limits

**Verdict A bounded. Direct dormant implementation blocker NO; smaller prerequisite NO.** Six physical references can recover the existing exact proxy under the current app source's one-proxy-per-endpoint construction invariant. Select per-slot trusted OriginalAPort operations (family C below), with SDK-specific code outside HI, and an invocation-local reconstructed SDK SlotPort. No durable proxy/port field or new cleanup-only raw-custody primitive is required.

This is not an implementation PASS, guaranteed reclamation on every failure, a physical atomic snapshot, arbitrary-writer protection, or product activation permission. Incomplete recovery leaves debt. A six-slot same-key replacement cannot be historically distinguished by these reads under arbitrary future writers; current bounded constructor/writer proof is essential.

Initial main verified exactly: `fd7e021d85fc85506fc3380dc91f2628472b3dd9` (D248).
D247 implementation: `2b270a0c2669183fea08becaee8e289c24e74d06`.
Authority: CURRENT_HANDOFF top D248 prefix, D248 audit, D247 provenance, D241 installed-proxy and D244 recovery/cleanup contracts. D210/D211 not resumed or reread.
Repository tree contains no AGENTS.md. Source references below are to this immutable input. All 44 production Kotlin files were inventoried for proxy construction and delegate-field references/writes; targeted source and four existing test files were inspected. No new SDK execution or binary inspection; existing typed SDK tests are source evidence of testability, not a new test run.

Abbreviations: HI=LegacyGuidanceHostIngress; M=MainActivity; C=LegacyGuidanceOwnership; E=LegacyGuidanceDelegateEpoch; Slots=LegacyGuidanceDelegateSlots. Action files reside under app/android/app/src/main/kotlin/com/rainbowphone89/asra/action; tests under the corresponding src/test tree.

## 2. Current durable custody and production inventory

| Location | Current source evidence | Consequence |
| --- | --- | --- |
| M1335 | Sole production constructor invocation: LegacyGuidanceDelegateProxy(endpoint.weakIngress) | One proxy made within successful same-call compose/install stack |
| Proxy17–26 | Class declaration; six actual SDK interfaces; single private WeakIngress field | Declaration is not a second construction site; binding/key/detached are ingress-derived |
| M1325–1346 | Exact captured G cast, consumed capture, original pair/scope/publication, exact returned endpoint/binding; local proxy and SDK SlotPort, install then arm then onward publication | Old slotPort belongs only to original final-visit invocation |
| M1183–1215 / 1221 onward / HI.compose | Exact onward transfer, one-use assembly/capture, one publication; no call creating a proxy from a parked endpoint | No supported same-endpoint proxy reconstruction/reinstallation path |
| SDK SlotPort47–52 | Six writes of its fixed proxy in setOwn | Dormant installation writer; main lane and !proxy.detached |
| SDK SlotPort60–65 | Six null writes in clearOwn after exact reference check | Existing own-only cleanup writer |
| M4561–4566 | Six direct writes of this@MainActivity | Legacy foreign writer; not another same-ingress proxy constructor |
| HI RawCapsule66, WeakIngress, OriginalPair, E | Capsule stores original G but no proxy; WeakIngress has weak endpoint/binding/key; E has markers/receipt, no physical proxy | After successful handoff the six actual SDK fields retain the proxy; no application-side durable proxy owner |
| SDK SlotPort8–9 | Private G plus known proxy required by constructor | Existing constructor cannot discover proxy; read returns classification, not physical candidate |

Inventory totals: **1 production proxy construction call; 18 explicit delegate assignments in 3 groups of 6** (proxy/null/MainActivity), in two writer files. No other production Kotlin file references those delegate properties or the proxy class; no production Java file in the tree. Test constructors/writers are excluded. Third-party SDK internals, reflection/native code outside this app source and future edits are not certified by this inventory.

The original one-use assembly plus one publication and sole constructor path establish a bounded historical identity argument: a healthy exact endpoint cannot acquire a second legitimate same-WeakIngress proxy through current app code. A new endpoint has a new ProxyKey even if someone could reuse a binding; exact key reference defeats that case. Same binding alone never authenticates endpoint domain.

A later code change adding another same-ingress constructor/writer invalidates this historical proof and needs review before use. Source visibility 'internal' is not a security boundary against arbitrary new same-module code.

## 3. Frozen healthy recovery contract

HI captures a single original private capsule c. A named synchronous trusted OriginalAPort call receives only c.guidance; no sharedGuidance/AcceptedGuidanceAccess/current resolver, current A.naviView replacement, or reconstructed raw tuple is permitted.

Use E.Slot order STATE, LOCATION, ROUTE, SAFETY, VOICE, CITS, mapping respectively to guideStateDelegate, locationGuideDelegate, routeGuideDelegate, safetyGuideDelegate, voiceGuideDelegate, citsGuideDelegate.

Recovery succeeds only when:

1. All six getters actually execute on the main lane and return successfully.
2. Each value is nonnull, and all six physical values are reference-identical (`===`) to the first value. No equals, majority, mask-only or marker-only substitute.
3. Trusted SDK code verifies candidate is LegacyGuidanceDelegateProxy.
4. candidate.binding === exact endpoint.weakIngress.binding === HI evidence.binding.
5. candidate.proxyKey === endpoint.weakIngress.proxyKey, and candidate.proxyKey.binding === exact binding.
6. !candidate.detached, endpoint not detached, original same capsule and all D247 checks survive each individual getter and finalization.
7. The authenticated SDK adapter uses exactly c.guidance (as KNGuidance) and the physically obtained object to construct LegacyGuidanceSdkSlotPort.
8. HI checks returned port binding/key and matchesOriginal(c.guidance), with another complete freshness bracket before same-stack continuation. The trusted factory must construct only from that supplied candidate, without a getter, setter or new proxy.
9. No earlier failure in the invocation is erased. A successful result is usable only inside that invocation; it is not an exported proxy/raw/port capability, durable receipt or entry authorization.

Reusing D247 semantics requires same-capsule checks around the complete existing private observation, or a private same-capsule refactoring that preserves every predicate. Never expose the checker as a lease. Every physical getter has the chronology **freshness → one getter → freshness**; after the last getter and the fixed authentication/factory seam, complete freshness is checked again. Inherited original O monitor is refused before H; no C/E/HI/H/O lock is held over SDK/OriginalAPort calls. Existing H→O fixed pending predicates remain unchanged.

SlotPort matchesOriginal is a lane/reference check, not guidance reacquisition. Candidate marker/property authentication is app-owned field-derived work, not six concealed SDK getters.

**New-proxy-is-not-recovery:** allocating LegacyGuidanceDelegateProxy(endpoint.weakIngress), even with the same key, yields a different physical identity. This is forbidden in recovery. A port built with that new object classifies old slots FOREIGN.

**Partial observations:** 5 same + null, 5 same + foreign, 5 same + getter throw, or two proxies with identical binding/key all fail this recovery contract. They may show physical objects and marker membership but do not certify one unanimously installed historical object. The conservative selected slice constructs no cleanup port from such a prefix and clears zero fields. An authenticated prefix must not silently become an alternate cleanup-only capability.

**Full same-key replacement:** an adversarial test can create p2 from the same ingress and replace all six fields. Six reads and binding/key tests necessarily accept p2's structural identity; there is no retained p1 reference to distinguish them. Under current app issuance this is not a legitimate reachable second construction. Do not write a test expecting historical rejection that the design cannot implement. Test and document this limitation, while mixed p1/p2 must fail. Arbitrary replacement safety remains outside the bounded proof and behind writer mediation.

## 4. Placement comparison and selected trusted transfer

| Family | SDK-free HI / raw custody | Freshness / lane / authentication | Cleanup, tests and authority | Decision |
| --- | --- | --- | --- | --- |
| A HI reads SDK fields directly | Loses SDK-free architecture; raw stays local | Can bracket but embeds vendor casts/fields in HI | Easy physical access; unnecessary SDK coupling | Reject |
| B Monolithic OriginalAPort recovery | HI can stay SDK-free; original G passed | Cannot let HI revalidate between six getters without a new callback/checkpoint mechanism | Hides required seams; broader control handoff | Reject unbracketed form |
| C One physical read at a time via trusted port | HI remains SDK-free; passes fixed G only to named same-stack operations | HI controls each bracket; port enforces real Looper lane; typed authentication in fixed factory | Existing fake OriginalAPort and real typed tests usable; no durable session needed | **Selected smallest** |
| D Invocation-local SDK recovery session | SDK-free interface possible, G retained only locally | Can expose one read at a time and typed finish | Feasible but extra close/state/interface machinery; no demonstrated necessity | Valid alternative, not selected |
| E Durable proxy retrofit | Adds proxy ownership to endpoint/pair/other durable object | Avoids discovery but does not itself prove slot ownership/freshness | Changes D239 retention contract and adds authority lifetime | Reject convenience retrofit |

Selected conceptual operations (names are design labels, not added APIs):
- **readInstalledDelegateForRecovery(originalGuidance, slot)**: trusted OriginalAPort receives HI's exact opaque G, checks real main lane, casts to KNGuidance, reads exactly one mapped field and returns its opaque object/null; an ordinary getter exception is explicitly distinguished as failure by the caller. No loop, resolver, setter, callback retention or property caching.
- **makeExactRecoveredCleanupPort(originalGuidance, candidate, exactBinding, exactProxyKey)**: fixed trusted SDK operation checks lane, type, candidate binding/key/key.binding/!detached and constructs SDK SlotPort with those exact two references. No SDK getter inside this factory and no new proxy. HI validates returned port's markers and original G.
- HI keeps candidate reference, count, G and port in private synchronous locals and consumes any cleanup port before returning. Public-facing result, if needed, is metadata/report only. The port must not escape as a reusable recovery token.

SDK code may be tiny named helpers next to LegacyGuidanceSdkSlotPort, delegated by M.LegacyGuidanceOriginalAPort, so typed behavior is directly testable without instantiating MainActivity. This is reuse of the existing trusted port seam, not a new vendor facade. No generic guidance getter, generic raw borrower, user-supplied callback or durable field in OriginalAPort/HI/WeakIngress/M/pair/E/C/global registry.

Current M OriginalAPort4836–4839 checks Looper; matchesLocal4841–4847 compares exact original A/O/pair/key/W/trip/publication without accepted-scope dependence. parentMatches4860–4861 checks original W parent. dropExact4875–4881 preserves foreign publication. These support the selected attachment without reviving retired AcceptedLaunchScope.

Off-lane means **zero physical reads/writes**, fail closed, no posting and no inline fallback on another thread. In the selected new boundary it also means no attempted owner mutation; retain unresolved status. Caller-owned lexical references end on return/throw (finally as necessary), with no asynchronous handoff.

## 5. Denial ownership and cleanup order

D247 returning null is observation failure only, not permission to detach an already-consumed winner. HI.detach by itself is NOT a conditional PREPARED-only transition: it marks detached and revokes E before its C.disarm result is considered. A separate check-then-detach alone would leave a race.

**Use the existing exact C.disarm(attempt) Boolean as the no-entry decision.** C125–127 and enter145 onward serialize on the same C lock. After healthy recovery and before intentional detach, exact disarm returning true proves this attempt did not enter and prevents any later enter on it. This is an existing mutating C primitive, not a freshness lease or a new prerequisite.

Frozen successful-recovery/no-entry cleanup chronology:

1. Exact parked freshness, original same c.
2. Six bracketed physical reads and full candidate authentication while capsule exists.
3. Retain original G/recovered proxy/reconstructed port only in current invocation.
4. If this invocation is deliberately denying entry, call exact C.disarm(b.attempt). Continue owned denial only on true; if false, refuse ownership and leave the live winner/other denial owner alone. No SDK/port callbacks between this decision and detach.
5. endpoint.detach(PRE_ENTRY_FAILURE), then verify exact E revoked. detach's repeated disarm can return false because step4 already disarmed it; that does not undo the won no-entry decision.
6. Slots.cleanup(exact binding, recovered port), on main lane.
7. Inspect all outcomes and allClean; false remains unresolved. Existing failures remain sticky.
8. Even allClean is only six-slot physical evidence. No C.cleanupSucceeded, FREE, root settlement, H.fail/O cleanup, originalLaunchCleaned or producersRetired receipt is introduced.
9. Dispose locals; do not reinstall/rearm/reuse.

If C becomes CONSUMED during recovery, discard recovery eligibility, perform no detach/E revoke/cleanup owned by this new attempt, and preserve the existing C/E/endpoint winner. If C.enter and the final C.disarm compete after recovery, the C lock determines the winner: enter first → disarm false/no cleanup; disarm first → future enter false/owned cleanup. No new C method is necessary. This race must be tested using existing test-only C.enter, never by adding production entry wiring.

If another callback has already detached the endpoint:
- Before complete recovery authentication/post-check: prefix candidates are evidence only, no cleanup port is created, no further recovery getters, unresolved debt.
- After complete recovery plus ownership of no-entry denial was established: existing local G/proxy/port can survive capsule clearing and sweep exact-own fields; detached proxy is valid cleanup identity.
- A caller that only has a completed recovery observation but did not win disarm must not infer no-entry ownership from diagnostic flags. Conservative refusal is allowed; no duplicate owner takeover is required.

SDK SlotPort.setOwn checks mainLane && !proxy.detached; clearOwn checks mainLane and actual(slot) === proxy, not !detached. Thus intentionally detached exact proxy can be cleared but cannot be reinstalled. Existing Slots.cleanup requires exact binding, key.binding, revoked E; it performs read, another read on EXACT_OWN, clearOwn's own physical check, and post-clear read. Foreign/null/read-failed fields never invoke clearOwn as own. Sweep proceeds across all six despite a per-slot failure.

## 6. Lost freshness, debt, foreign writes and retry

**D247 fails before recovery:** no raw physical getter reads, even 'just for cleanup'. If on the correct lane and this exact invocation wins C.disarm, it may detach its endpoint without proxy recovery and record unresolved C cleanupFailed; it cannot fabricate clean slot outcomes. If disarm false, do not claim denial ownership. No cleanup-only raw-custody primitive is selected; incomplete physical reclamation is an explicit supported failure result.

**D247 fails between getters or after the last getter but before final success:** stop reading. Even a plausible already-seen proxy remains invocation-local evidence only. Do not finish/fabricate a port or use the prefix after denial. This stricter policy avoids any need for a weaker freshness/raw read contract. Zero new physical cleanup reads after failed incomplete recovery.

**Capsule already null:** no recovery of G, no fallback to sharedGuidance, no new proxy. Already detached effects stay denied and physical debt may remain. Recovery cannot make the capsule reappear.

**After full recovery and owned intentional denial:** D247 will fail by design, because C is disarmed and E revoked. Cleanup is now governed by existing exact SlotPort + revoked E + won no-entry custody, not by a parked eligibility recheck. This is not weakening D247; acquisition was completed while fresh, and only restrictive own-removal follows. A post-denial cleanup must not require !proxy.detached or a live capsule.

**Foreign preservation:** a replacement before cleanup or one observable at its rereads is preserved; clear only the reference-identical recovered proxy. Foreign presence/read failure/clear failure prevents allClean and remains sticky through E.recordCleanup. Slots also latches C.cleanupFailed when its report is not clean. Where no authenticated port exists, leave unresolved explicitly and use only an actually owned exact C failure latch; do not label unread slots CONFIRMED_NULL, invent getter failures for unexecuted getters, or claim an E cleanup receipt.

**Concurrency qualification:** main-lane physical access and inherited pinned field-only accessor behavior support existing check-then-clear. These checks are not CAS. Arbitrary concurrent writers, a newly reentrant getter that returns an old value after replacing itself, or a setter that installs foreign state inside the final check/write gap are not solved by current SlotPort. No claim of absolute foreign preservation against such a writer. The production all-writer/lifecycle mediation gate remains OPEN and must close before activation; no extra lock around SDK calls is proposed.

**Retry:** no recovery retry loop, rearm, reinstall, current-guidance fallback, new proxy or retarget. A fully completed read-only recovery observation may be repeated only as a fresh invocation from the beginning while still eligible; never reuse its locals. Off-lane or inherited-monitor refusal may be followed by a distinct correctly invoked attempt, not posting by this boundary. Once owned denial/loss occurs, same-endpoint eligibility is permanently denied. Only an already-owned same-stack port can optionally repeat own-only cleanup; sticky debt is never reset by a later null. Cross-invocation debt reclamation and settlement are not authorized here.

## 7. Exact recovery matrix

All rows refer to the proposed dormant boundary, not newly executed behavior. R=full authenticated recovery; F=failed/no usable port. Eligibility means only parked observation, never vendor permission.
D = this invocation wins existing exact C.disarm, then detaches/revokes E; C stays PREPARED/disarmed (and unresolved cleanup is latched when owned). If disarm fails, do not perform D; preserve the winning owner/state. U = unresolved physical/overall cleanup evidence. Every row forbids FREE/root settlement.

| Case | Recovery / eligibility | C / E / endpoint | Clearable slots | Foreign preservation | Debt | Retry |
| --- | --- | --- | --- | --- | --- | --- |
| 1 Six same exact live proxy | R / observed eligible | Read-only unchanged; if selected denial then D | After D, only current === recovered proxy | Existing rereads/clearOwn | Physical clean possible; H/O/root obligations remain | Fresh observation only while live; no retry after D |
| 2 One null (including 5 same) | F / denied | D only if won | None; no prefix port | All remaining objects untouched | U; null is not proof of other slots | No automatic recovery retry |
| 3 One foreign | F / denied | D only if won | None | Foreign untouched; no majority | U | No resurrection |
| 4 Two proxy identities, same binding/key | F / denied | D only if won | None | Both identities untouched | U | No majority or choosing one |
| 5 Six same-binding replacement proxy | Same key p2 structurally passes; different key fails; historical p1 proof unavailable outside invariant | No legitimate same-key replacement path in current source; test p2 is outside issuance proof | Within bounded R+D, only observed p2; no p1 assertion | Other objects untouched; arbitrary writer safety not proven | Historical identity unproven under arbitrary writer | New writer requires review, not runtime guessing |
| 6 Recovery getter throws | F / denied; no later recovery getter | D only if won | None | No unknown field clear | U; actual throw recorded as failed observation | No retry in invocation |
| 7 Off-main lane | F / denied before SDK | Unchanged by this boundary | None | Zero SDK access | Existing debt unchanged/unknown | Separate proper-lane call only; no posting |
| 8 D247 loss before first getter | F / denied, reads0 | D if won/on-lane; consumed winner untouched | None | No raw cleanup read | U | No weaker cleanup-only read |
| 9 D247 loss between getters | F / denied; prefix discarded | D if won; other denial owner preserved | None | Prefix never cleared | U | No resume from prefix |
| 10 Callback detaches during getter | F / denied at post-check | Existing callback denied E/endpoint, C disarmed/possibly failure-latched | None with incomplete recovery | No further recovery access | U; capsule lost | No reacquisition |
| 11 C becomes CONSUMED during recovery | F / denied for this attempt | C remains CONSUMED; no new detach/revoke/drop; existing E/endpoint state preserved | None | Winner slots untouched | No new debt ownership assumed | Duplicate remains refused |
| 12 Capsule already null | F / denied, reads0 | Existing detached/revoked state retained | None | No fallback/clear | U | No same-endpoint resurrection |
| 13 R then slot becomes foreign | R historical observation; no cached eligibility | D must be won before cleanup | Other current exact-own slots only | Changed slot preserved by cleanup checks | FOREIGN_PRESENT; allClean false, sticky | Owned same-stack sweep only; no reset |
| 14 R then endpoint detach | Eligibility gone | If own D won, E revoked/C disarmed; otherwise owner not assumed | Complete local port usable only with owned denial | Exact-own checks still apply when proxy detached | Per CleanupReport; no settlement | No recovery after capsule loss |
| 15 Cleanup getter fails | Prior R, eligibility already denied | D retained; E/C failure latch | Other readable current exact-own slots | Unread slot never cleared | GETTER_FAILED (or post-clear READBACK_FAILED); allClean false | Same-stack own-only possible, sticky debt |
| 16 Cleanup clear/setter fails | Prior R, eligibility already denied | D retained; E/C failure latch | Continue other exact-own slots | Foreign at last check causes failure, not overwrite | CLEAR_SETTER_FAILED; even write-then-throw unresolved | Same-stack own-only possible, no clean-reset |

For row5, 'same binding' without exact same key is a straightforward authentication failure. For rows8–10 the presence of c/G in a stack local alone confers no incomplete-recovery cleanup rights. For row14 a detach between the final getter and final freshness check is row10/F, not a completed R.

## 8. Testability and exact current source counts

| Current source file | Actual @Test count |
| --- | ---: |
| LegacyGuidanceSdkSlotPortTest.kt | 6 |
| LegacyGuidanceDelegateProxyTest.kt | 4 |
| LegacyGuidanceDelegateSlotsTest.kt | 19 |
| LegacyGuidanceHostIngressTest.kt | 34 |
| Total | 63 |

Counts were recounted from exact input file contents, not copied from historical docs or CI totals. No tests added, edited or run in D249.

SdkSlotPortTest.fixture already mocks actual KNGuidance with Mockito.CALLS_REAL_METHODS, bypassing vendor constructor and exercising the six typed property accessors under Robolectric. Its existing cases demonstrate one proxy in all fields, detached clear, foreign/null preservation, worker verifyNoInteractions, getter throw/sticky failure, installed/armed real-field sweep, and write-then-throw. Proxy tests verify six interfaces, only WeakIngress durable field, seventeen callbacks, worker denial, wrong guidance/detach/weak-null. Slots tests cover every prefix, final/arm rereads, partial failure sweep and sticky foreign/read debt. HI fixture has armOnly, producer=false, exact binding/C/E/H/O/L/V, local and parent hooks and reflection access to the private D247 observation.

Required future deterministic tests:
- Six actual typed fields return one exact proxy; repeated metadata observations do not consume C or change E.
- Every null/foreign position; two proxy identities sharing one ingress/key; wrong binding and same-binding/different endpoint key.
- Full same-ingress p2 replacement explicitly demonstrates the bounded historical limitation, not fictitious detection.
- Every recovery getter position throws, loses H/O/L/V/pair/parent, disarms C or detaches endpoint; getter counters prove no next read, port creation or prefix cleanup.
- Off-lane Mockito.verifyNoInteractions on G; inherited O refuses before H/SDK. No posting.
- Mockito getter answers can call exact proxy callbacks while C is PREPARED: post-getter checks detect callback-owned detach/capsule drop.
- Test-only enter during a getter and immediately before denial: no detach/revoke/clear of consumed winner. Ordered C.disarm-first versus C.enter-first schedules prove ownership, without production C.enter wiring.
- R + won disarm + detach cleans six exact fields; setOwn after detach refuses; no G resolver or new proxy.
- Foreign replacement before first cleanup read, between rereads and before clearOwn's final getter; replacement is preserved within existing field-only/main-lane assumptions.
- Cleanup read/clear throw and write-then-throw continue the sweep, retain failure, never call C.cleanupSucceeded or settle root.
- Reflective/type/source checks show no durable proxy/port/G recovery cache; success exposes only metadata/report. Old tests remain preserved.

No new vendor abstraction is needed. Existing mock/answer hooks and named trusted-port additions can model these schedules. They do not simulate arbitrary atomicity of six physical fields or prove real device/vendor lifecycle behavior.

## 9. Product state and implementation boundary

Dormant structural implementability is **YES bounded**; product writer mediation remains **OPEN**. Legacy direct MainActivity writers do not block this isolated dormant recovery slice, but they and SDK-internal/lifecycle writers must be accounted for before product activation. Current production C remains UNKNOWN_BASELINE, so this audit does not claim the installed/armed synthetic interval is live in the product.

R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded. D247/D248 parked freshness prerequisite CLOSED bounded. No new finding reopens D239/D240 or D247/D248.

Fuel OFF; planning_dispatch=false; product once/no-reuse NOT ENFORCED; version0.5.21/code50 unchanged. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Inherited D247 CI evidence remains as D248 reported: implementation 2b270a0c2669183fea08becaee8e289c24e74d06, run36404534577/job108869974446 attempt1, model479/479, Android unit/Kotlin/debug PASS, artifact storage quota FAIL, overall FAILURE. Not rerun or independently re-executed in this audit.

Future implementation is only private parked recovery, fixed SDK per-slot adapter operations, invocation-local cleanup custody/owned denial composition and deterministic tests. No C.enter implementation/integration, INIT/NEW, FIRST, route-option conversion, production call site enabling, accepted scope revival, durable proxy field, writer-mediation rollout, H/O/root settlement or FREE bundled.

## 10. Documentation and exactly one next task

Changed docs only:
- docs/PHASE_5_G6_D249_ARMED_PREPARED_ENDPOINT_EXACT_INSTALLED_PROXY_RECOVERY_SIX_SLOT_CLEANUP_CUSTODY_DESIGN_AUDIT.md
- docs/ASRA_CURRENT_HANDOFF.md (minimum authoritative prefix)
- docs/ASRA_TEST_STATUS.md (same prefix)
- docs/PHASE_5_FUEL_DETOUR_CONTRACT.md (same prefix)

The documentation commit is a child of the verified D248 main, with [skip ci]. Its concrete SHA and post-publication remote-main verification are reported externally rather than self-embedded in that same commit.

Exactly one NEXT EXACT TASK:

**DORMANT ARMED/PREPARED ENDPOINT / EXACT INSTALLED-PROXY RECOVERY / SIX-SLOT CLEANUP CUSTODY IMPLEMENTATION + DETERMINISTIC TESTS ONLY**

Selected, not started. STOP.
