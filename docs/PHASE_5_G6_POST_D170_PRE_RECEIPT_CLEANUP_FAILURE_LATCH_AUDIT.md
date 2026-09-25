# D-171 — Post-D170 pre-receipt cleanup failure-latch repair audit

Date: 2026-09-26 KST. GPT-6 Astra / Medium. AUDIT / DOCUMENTATION ONLY.

## Verdict and immutable evidence

**A — D169 defect repaired YES; concrete residual D170 cleanup/authority/race defect NO in the accepted bounded trusted-reported-evidence scope.** D170 preserves the deliberately unchanged post-receipt boundary. This does not prove physical SDK cleanup, future slot immutability, SDK drain, current production ownership, or actual callback containment.

First remote-main gate matched **832735d3a5da35863c565cda9320b7093159997c**. Mandatory reads were fetched at that exact head in the user-prescribed order: MASTER, PHASE, current handoff, Fuel contract, D167, D168, D169, D170, epoch source/test, ownership source/test. Previously read unchanged files were compared with their new fetches; relevant current sections and the repair source/tests were inspected. A fresh untruncated tree has no AGENTS.md.

Independent commit objects confirm **50349841baf01b6fd5adf52bd5223b05fdf4b89d → d113ed772d97aa834ff0bde24b90e81ac8d57838 → 832735d3a5da35863c565cda9320b7093159997c**. The implementation commit changes exactly LegacyGuidanceDelegateEpoch.kt (+9/-7) and LegacyGuidanceDelegateEpochTest.kt (+66/-0), tree **a97f7951a837147cd0add2f2171e1cc48160fe97**. Documentation closeout changes only D170 provenance and three authoritative prefixes, tree **cb70d8d41117beadb22e237ae27a2748da9fcd94**. All33 prior epoch tests and all46 ownership tests remain unchanged. No ownership source/test, MainActivity/KNApplication, host, observation, adapter/coordinator, B, workflow/version/model code changed.

This audit writes no Kotlin or tests, runs no test/build/CI or SDK/provider/device code, and performs no AWS/secrets/quota work. Source notation: E/ET = LegacyGuidanceDelegateEpoch.kt / Test.kt; C/CT = LegacyGuidanceOwnership.kt / Test.kt, under app/android/app/src/{main,test}/kotlin/com/rainbowphone89/asra/action.

## 1. Failure precedence and authority

E158–175 recordCleanup now evaluates:

1. Not revoked or aggregate cleanupReceipt already present: false, as before.
2. FOREIGN_PRESENT, GETTER_FAILED, CLEAR_SETTER_FAILED, READBACK_FAILED: set cleanupFailed=true, return false, with no detached-bit veto.
3. CONFIRMED_NULL: reject only a duplicate success bit; otherwise record it.
4. EXACT_OWN_DETACHED: reject duplicate success; require attempted bit or poison; otherwise record the detached bit.

Thus any one of the four explicit failure reports that linearizes while revoked and before aggregate receipt publication poisons cleanup, including all already-confirmed slots. No code assigns cleanupFailed=false after construction. Installation failures and invalid exact-own cleanup may also set it true; no success clears it. E186–194 noEntryCleanupReceipt checks cleanupFailed alongside revoked, exact no-entry disarm evidence, all63 detached bits, original-launch cleanup and producer retirement. All-success masks, launch cleanup, retirement or disarm cannot erase a prior failure. C.cleanupSucceeded is never called by E.

The D169 counterexample now yields failure-return=false, cleanupFailed=true and receipt=null. The change is limited to this omission: duplicate successful reports remain false and do not create failure, pre-revoke reports still reject, and an already-issued aggregate receipt still closes recording.

## 2. ET34 — six × two × four

ET34 creates a fresh Fixture inside the innermost loop for each of six Slot values, each prior success shape (CONFIRMED_NULL / EXACT_OWN_DETACHED), and each explicit failure outcome. This is **48 actual state-transition schedules**, not enum-size counting. Fixture.install loops all six attempted→returned→EXACT_OWN readbacks and publishes install completion. Therefore each EXACT_OWN_DETACHED first report has the required attempted bit; no malformed setup is being counted.

Every body asserts revoke, exact C.disarm and recordNoEntryDisarm success; first cleanup success true; initial cleanupFailed false; same-slot failure false; cleanupFailed true; later CONFIRMED_NULL duplicate false; each remaining slot successfully reports EXACT_OWN_DETACHED; detached mask63; original launch cleaned and producers retired true; aggregate receipt null and C still PREPARED.

Qualification: the same-slot post-failure attempt is specifically CONFIRMED_NULL. The test does not separately attempt later same-slot EXACT_OWN_DETACHED for every failure; the unchanged successful-outcome code plus absence of any reset supplies that source proof. Nor does ET34 move disarm to every possible temporal position. E's receipt guard and unchanged C disarm serialization supply the corresponding no-entry proof. The test is reported cleanup evidence, not real slot operations or actual throwing setters.

## 3. Duplicate success and failure-first progress

ET35 uses two fresh fixtures, one for each successful shape. In each, all six slots actually perform first-success=true then same-success duplicate=false, with cleanupFailed=false asserted after every duplicate. Full launch/producer/disarm evidence then yields a non-null receipt. This preserves the original duplicate-success return semantics.

**After cleanupFailed, later successful slot evidence is safe bounded cleanup-progress metadata: YES.** For a previously unconfirmed slot, a truthful CONFIRMED_NULL or eligible EXACT_OWN_DETACHED can still set a bit and return true. That Boolean means this report was recorded; it does not mean aggregate cleanup succeeded, grants recovery, resets failure, authorizes a new attempt or permits C.cleanupSucceeded. E25/26-era tests (ET25/26) already separate these facts: foreign/failed report first, later null accepted as local progress, failure remains true, aggregate receipt null. Continuing exact-own cleanup may remove references despite overall failure; it is not a recovery operation.

A caller interpreting recordCleanup=true, detachedMask63, or launch/producer flags alone as permission to call C.cleanupSucceeded would bypass the documented aggregate-receipt protocol. E cannot prevent arbitrary trusted-module misuse of C. The repaired source itself contains no such call or false aggregate grant. Receipt-null after a latched failure is permanent for that epoch, even if physical cleanup later appears successful.

## 4. Same-slot concurrency and evidence limit

ET36 iterates all six slots and calls the existing race harness with CONFIRMED_NULL against GETTER_FAILED on that same slot. Executors.newFixedThreadPool(2) creates two worker tasks; ready CountDownLatch(2) and go CountDownLatch(1) release both after both have arrived. Future.get joins both before checking final state. No sleep exists. Five-second waits are deadlock/failure bounds, not timing-based expected ordering. Both recordCleanup calls linearize on E.lock.

| Monitor order before aggregate receipt | Result |
|---|---|
| Failure first | failure sets cleanupFailed=true/returns false; subsequent first success records its bit/returns true; failure stays true |
| Success first, then failure | success records bit/returns true; failure bypasses duplicate-success checks and sets cleanupFailed=true/returns false |

ET36 asserts success=true, failure=false, cleanupFailed=true, remaining slots/launch/producers complete and receipt=null. It is real concurrency, not sequential duplicate calls. It does **not force or identify both monitor acquisition orders in every run**, uses GETTER_FAILED/CONFIRMED_NULL only, and has no concurrent receipt requester. Both-order safety follows from source serialization; ET34 covers all explicit outcomes after success and existing ET25/26 cover failure-first. Do not promote ET36 into exhaustive scheduler coverage or a physical cleanup race test.

## 5. Aggregate receipt versus failure publication

Assume all successful evidence is present, the epoch is revoked, and truthful exact disarm has made entry permanently impossible. noEntryCleanupReceipt checks C outside E.lock; the historical negative consumed result is stable because exact disarm succeeded. It then checks/publishes the receipt under E.lock. recordCleanup reports failures under that same lock.

| Epoch-lock linearization | Verdict |
|---|---|
| Failure report first; receipt later | cleanupFailed=true before receipt guard; receipt=null |
| Receipt first; failure report later | exact aggregate receipt published; later failure report returns false at cleanupReceipt guard and does not newly latch failure |

**Matches D170 pre-receipt reported-failure contract: YES.** “Reported before receipt” here refers to the state-transition linearization under E.lock, not when a thread was launched or when an external failure physically occurred. A recordCleanup call invoked but still waiting for E.lock has not yet committed its report. The core cannot know an external error that was observed but not reported.

**Wrapper must complete/account for all known or in-flight cleanup operations and reports before requesting aggregate receipt: YES.** This follows from D167 §8 complete all-six inspection/cleanup, exact launch cleanup and all preparation producers retired, and its selected serialized app delivery lane. It also follows from D169's explicit distinction between pre-publication failure evidence and already-completed aggregate retirement. A wrapper must prevent a still-running or queued slot/cleanup report from arriving after it claims completion. For synchronous lane-confined operations, finish each operation and record its result before finalization; if a future wrapper uses workers, join or otherwise prove their retirement and process their reports before finalization. This is logical completion ordering, not permission to block the Android main thread or introduce a new worker model.

**Separate cleanup-reporting-closed/finalize core phase required now: NO concrete blocker.** Under the accepted truthful, fully retired wrapper protocol, no legitimate unaccounted operation remains when it asks for the receipt. Adding a core “closed” Boolean could not authenticate unreported physical errors by itself. A future wrapper unable to establish that ordering would violate the premise and need a separately reviewed protocol; this audit does not declare such a wrapper safe. The raw app currently calls neither core. The receipt/failure competition above is source analysis, not a newly run test.

Post-publication failure rejection is intentionally unchanged and accepted only as the completed-transaction boundary. It does not prove all future physical SDK failures impossible, invalidate a real later error, establish SDK drain/idle, or authorize blindly reusing physical SDK state. No new post-receipt recovery/revocation policy is selected.

## 6. Regression, locks and retention

The complete implementation patch changes only recordCleanup's failure precedence and relocates the duplicate bit checks into the two success branches. C.prepare/seal/enter/disarm/cleanupSucceeded/cleanupFailed/matchesConsumedAttempt/observe and production baseline are byte-identical. E's immutable realm/attempt/identity, install masks, arm, arm-plus-consumed ingress, first START, association, observation commit, sticky loss, ordinary token, ended latch, voice decisions and root/B exclusions are unchanged.

recordCleanup executes only reference-free enum/bit/Boolean state work under E.lock: external callback0, SDK getter/setter0, Activity/view operation0, C monitor acquisition0. All calls to consumed() elsewhere remain before their E synchronized block. reserveBySealing calls C.seal before constructing E, and C has no callback into E. There is no reverse nested E-under-C path in these sources.

ET36's ready/go waits happen in the test harness before the core call, and Future.get is on the caller after tasks are submitted; no latch wait is inserted under the epoch lock. No new deadlock path. Source field graph remains one realm/Attempt/Identity of app markers, bounded masks/scalars and tokens/receipts with back-references only to E. No retained raw Activity/view/Kakao/observation graph or unbounded registry. This uses source shape/transitive fields, not reflection-name assertions alone. Root settlement, TerminalTail and B/readiness authority remain0.

## 7. Counts, historical CI and fresh product scan

Fresh reads of all34 main Kotlin files and27 test Kotlin files confirm ownership46, epoch36, combined focused82, Android @Test591, unrelated Fuel45 (FuelInputEvidenceTest9 + FuelReachabilityTest36), relevant546. FuelStationEvidenceAdmissionTest remains relevant. ET34 reported combinations, ET35 duplicate-success regression, ET36 synchronized same-slot race do not prove real Kakao getters/setters, actual delegate callbacks, SDK drain, physical Activity lifecycle or all future integration schedules.

Independent run/job/log reads: implementation **d113ed772d97aa834ff0bde24b90e81ac8d57838**, [run36171494745](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36171494745), job **108191858378**. Checkout log fetches that exact SHA and prints it as HEAD. Model contracts479/479 PASS,0 FAIL; Android full unit PASS; debug APK build PASS; Upload debug APK FAIL with “Artifact storage quota has been hit”; overall workflow completed FAILURE. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** Local separate focused/relevant-only Gradle PASS does not exist; full CI unit covers those classes. Nothing was rerun in this audit.

Fresh source references: C appears only in C and dormant E; E appears only in E. Thus C/E product callers0. MainActivity/KNApplication/host/observation/adapter/coordinator/B epoch refs0. Six direct this@MainActivity delegate assignments remain M3227–3232. INIT initWithGuidance1 at3261, NEW guideNewDestinations1 at3255, direct startWithTrip0/startWithoutTrip0. Legacy factories M725/761/3171=3; dormant BOnlyRealFactoryBridge121=1; total4.

Canonical production UNKNOWN_BASELINE; product no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO; G6-ACTIVE OPEN; G6-EXEC OPEN; planning_dispatch=false; Fuel OFF; versionName0.5.21/versionCode50 and MASTER/PHASE v1.5 unchanged. No physical or product authorization is inferred from this acceptance.

## 8. Exactly one next prerequisite

**NEXT EXACT TASK: GPT-6 Astra / Medium — GUIDANCE FIRST-START ASSOCIATION-ONLY ORCHESTRATION HELPER PLACEMENT / EVIDENCE AUDIT ONLY.**

Rationale: D167 already selected a new association-only orchestration helper and ruled out reusing the current guidanceStartedEvent wholesale. Fresh read confirms ActiveGuidanceSnapshot.kt2461–2482 still performs SDK read → destructive onGuidanceStarted → forward regardless of bound result, with no intervening epoch/host recheck. LegacyHostGeneration.ProcessOwner.bind and effectAtDelivery exist but are not product wired. The dormant epoch now supplies bounded claims/receipts; the next smallest concrete integration prerequisite is mapping that one first-start helper to the exact original host/claim/observation and result boundaries. This is a known integration prerequisite, not another newly found D170 core defect.

That single audit must reuse D167's accepted decisions and define precise begin/read/recheck/association/history/finally placement, handling failed/missing inputs and loss/reentry at external seams, with the existing host/observation methods. It must identify the minimum future API/helper slice and its deterministic evidence; it must not reopen bootstrap/no-reuse policy or silently advance to six real delegate wiring, weak HostIngress implementation, actual SDK proxy, clean issuance, ordinary/voice orchestration, MainActivity changes or runtime execution. No helper is implemented or new design audit started by D171.

Documentation-only changes are this new audit plus minimal current prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. D169 audit and D170 provenance are untouched historical evidence. No new durable architectural decision: ASRA_DECISIONS and plans remain unchanged. Final documentation SHA and fresh remote-main verification are reported in closeout. STOP.
