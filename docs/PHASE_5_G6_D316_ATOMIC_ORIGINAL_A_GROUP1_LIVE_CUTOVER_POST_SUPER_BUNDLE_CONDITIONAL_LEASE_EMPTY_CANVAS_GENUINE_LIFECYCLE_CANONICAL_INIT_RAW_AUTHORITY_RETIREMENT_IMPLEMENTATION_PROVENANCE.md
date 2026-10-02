# D316 — Atomic original-A Group1 live cutover implementation provenance: BLOCKED before implementation

Date: 2026-10-02 Asia/Seoul. Requested profile: GPT-6.1 Sol / Medium.
Starting remote main: 43c530ccf86e34d785063fa72e0ddda0c5f9a9f0.
Scope: requested IMPLEMENTATION / DETERMINISTIC INTEGRATION TESTS / PROVENANCE ONLY; actual result is a pre-implementation protected-regression conflict and docs-only closeout.

## 1. Verdict and starting gate

**BLOCKED — D316 independent owner-resource teardown conflicts with a protected existing D311 regression expectation, while D316 permits old-test modification only for an actual compile defect.**

Implementation commits0; corrective commits0; production source edits0; test edits0; new integration test file0. No incomplete/mixed-authority production state was created or pushed. D316 implementation PASS is NOT established. D317 is NOT STARTED and is not selected. This is not an observed compile/test/CI failure; it is an exact source/test/required-behavior contradiction found before implementation.

Fresh main matched first. 6fbbe72c0cdc42c35aa9a5ca335c3d55f76438d1 → start verified ahead1/behind0/commit1, exactly docs4: D315 +383/-0; HANDOFF/TEST_STATUS/FUEL_CONTRACT each +23/-0; deletion0 and source/test/config/policy/workflow delta0; [skip ci]. Sole parent matches; starting tree dcf0fbf72326e12d24a82f871a03c3b91da18abd; untruncated recursive tree; no AGENTS.md.

Mandatory repository read order fetched at exact start: MASTER → PHASE MODEL → CURRENT_HANDOFF → D315 → D314 → D313 → D312 → D311 → D310 → D309 → D308/D307 → D306 → D305/D304 → D303 → D299/D298 → D297/D296 → D295 → D294/D293 → D281 → D280/D279/D278/D277. Actual MainActivity and actual D313/D311/D307 test sources fetched. Closed audits were not rerun. Fresh all53 main-file identities (50 Kotlin/3 XML) matched HEAD before reusing cached source bytes.

## 2. Exact blocking evidence

Production path: app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt.
Starting blob: db45ddb6e8024138549fa0e628ebd7788a969776.
Current D311 resource binding M1202–1210 invokes recognizer cancel, then destroy, then clears its field; a thrown cancel exits before destroy/clear. D304 records ordinary effect failure and protects framework/bridge terminals. No new helper has been written.

Protected test path: app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/DormantNativeGenuineLifecycleEffectAdapterTest.kt.
Starting blob: 4a72c1d3d04a29ec0f55a0d319095f1a774cd7b4.
Exact test: cleanupThrowSurfacesWithoutFabricatingCompletion, lines350–360.
It installs exact speech, configures cancel to throw an IllegalStateException, calls the actual native DESTROY port resource effect, then asserts:
- line356: the same failure surfaces;
- line357: speechRecognizer is still the same captured speech reference;
- line358: cancel called once;
- line359: destroy never called.

D316 PART4 independently requires the new shared destroy helper to attempt remaining teardown after ordinary failure: cancel → destroy → conditional exact own clear, then TTS stop → exact owned focus abandon/clear → TTS shutdown/clear, with ordinary failure reported after remaining attempts. D316 D311 RESOURCE BINDING requires the native destroyCleanup to delegate to that helper.

D316 EXPECTED PRODUCTION FILE SCOPE says: “Do not modify old tests unless an actual compile defect proves necessary.” PART26 requires existing tests/assertions preserved; CI failure policy forbids weakening assertions to make cutover pass. The discovered assertion conflict is a runtime behavior expectation, not a compile defect.

| Same input: captured speech.cancel throws ordinary failure | Protected D311 test requires | D316 required shared helper entails |
| --- | --- | --- |
| destroy attempt |0|1, remaining independent step |
| same owned speech field | Retained | Conditional clear after attempt, absent successor |
| original failure | Same failure surfaces | Same first failure reported after remaining attempts |
| D311 native binding | Current short-circuit body | Delegate to independently continuing helper |
| Old-test edit authority | Only actual compile defect | Runtime expectation change would be necessary |

The old never-destroy assertion and required continuing helper cannot both hold for this same actual native port call. An implementation that follows D316 would therefore contradict the preserved assertion. This conclusion is static and deterministic from the exact bodies; no suite was executed and no failure run is invented.

## 3. Why no scope workaround was selected

No test-only/global hook, mock-specific branch, alternate cleanup mode, provenance reset or different native behavior for tests was introduced. Keeping D311 short-circuit cleanup while only null-bundle fallback continues would violate the explicit shared-helper/native-delegation requirement. Removing or weakening the old assertion without authorization would violate the old-test preservation rule. Stopping independent cleanup after cancel would violate D316 resource safety.

This is one narrowly identified **resource-regression expectation reconciliation**, not another dormant authority/core prerequisite. No defect in D304/D307/D313 state machines or D311 framework/bridge/SDK/map mappings is asserted. Their bounded closures remain preserved. D315 readiness A remains the recorded authoritative source-composition conclusion; this newly inspected protected-test conflict prevents D316 from satisfying all implementation success criteria under its current bounds.

The next design task must adjudicate this exact expectation and the explicitly permitted surgical test scope before implementation resumes. It must preserve failure visibility, one resource-attempt accounting, successor-safe field clears and full-return-only release; it must not turn the change into an authority/core redesign.

## 4. Actual current reachability — migration NOT performed

| Surface | Current exact source inventory | Result in D316 |
| --- | --- | --- |
| sdkInitialized |24 occurrences: declaration1/read22/true write1 | Unchanged; canonical false-only target not implemented |
| Raw init helper | Definition1/callers3: onCreate, locate, permission | Still reachable |
| SDK init expression | Raw1 + dormant native D3131 |2 source expressions; canonical product caller0 |
| Four Activity SDK lifecycle methods | Raw live4 + dormant D3114 |8 expressions; raw family unchanged |
| Raw map | Resume2/pause1 |3 live expressions unchanged |
| Raw placeholder | Definition1/callers7 | Still reachable |
| Raw attach | Definition1/caller1 | Still reachable; live KNNaviView constructor1 |
| Canvas child mutations | Raw attach2/raw placeholder2; dormant D2932/D2962 |4 live +4 dormant sites unchanged |
| D296 bundle publication | Definition1/product caller0 | No live post-super wiring |
| D307 issue/scope/release | Definitions1 each/product caller0 | No new issuer or release |
| D307 spend | Definition1/dormant D313 internal call1 | Product reachability0 |
| D304 forward / D311 native factory | Definition1/product caller0 each | No live lifecycle migration |
| D313 native entry | Definition1/product caller0 | No resume-tail/locate/permission migration |
| D293 / D296 placeholder | Definition1/product caller0 each | Exclusion preserved |

All Group1 target details remain frozen by D315, but none is claimed implemented: post-super X/bundle/lease adjacency, Policy-A empty canvas, five D304/D311 routes, null-bundle framework/resource fallback, resource complements, full-return destroy release, three fresh D313 triggers, R1 raw-family deletion and false-only Boolean invariant. Existing raw runtime code is unchanged; it is not newly certified safe or authorized for production.

Group2/Group3 code remains unchanged. The future fail-closed false-only partition has not become reachable yet because the old raw true writer still exists. D293/D296 remain dormant. No new readiness/attachment/result UI, synthetic lifecycle, forced recreation or runtime rollback path was added.

## 5. Test, execution, CI and artifact evidence

New focused integration file: NOT CREATED.
D315 T01–T40: NOT IMPLEMENTED / NOT EXECUTED for D316. Existing D311 assertion above is inspected evidence, not a new executed test or an implementation test mapping.
Regression weakening0; old test bytes unchanged. No existing tests/assertions were changed or skipped.
Local Gradle command unavailable; no attempt to install or alter toolchain/config. This is not the deciding blocker.

Unit0; main Kotlin compile0; test Kotlin compile0; build0; debug assemble0; new CI0; APK0; device0; vendor0; external research0; AWS/provider/secret0; vendor contact0. No failed or final D316 CI run/job/head exists; artifact metadata NOT APPLICABLE. Prior independently closed CI evidence was not rerun or used as D316 validation.

Only documentation is committed with [skip ci]. No intentionally partial production commit and no corrective implementation history. Documentation readback must prove source/test/core/config/workflow and every non-doc blob unchanged.

## 6. Scope and preserved states

Expected later production scope remains MainActivity.kt ONLY plus one new focused integration test file. KNApplication, Manifest, Gradle, workflow/config/policy, closed X/L/P/S/F/H/R/V/G and D304/D307/D313 semantics remain unchanged. The next reconciliation is not authorization for edits to those surfaces.

Cold fully cutover process remains mandatory for eventual future device/live evidence. D316 code has not been created; no hot-history migration/reset/operational deployment is attempted. Runtime raw fallback authorization NO; Git/deployment rollback remains operationally separate. D303 A-only, no synthetic late-first-init catch-up. Map may remain absent without future genuine lifecycle; no liveness fiction.

Preserved: Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE; D315 readiness A authoritative with the present D316 protected-test blocker recorded; D313 CLOSED bounded after D314; D311 CLOSED bounded after D312; D310 atomic boundary authoritative; D309 Policy A authoritative; D307 CLOSED bounded after D308; D304 CLOSED bounded after D305; D306 A authoritative; D303 A-only; D302 NO SEND; D301 DRAFT ONLY / NOT SENT (response NOT RECEIVED; matrix NO ROW SELECTED); D300 cadence UNKNOWN/verdict D; synthetic replay UNAPPROVED; D299 safety frozen; D298 logical frozen; D296 CLOSED after D297; D293 CLOSED after D294; D290 CLOSED after D291; D287 CLOSED after D288; INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED; D266 separately DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED.

No vendor email/DevTalk/ticket/form/issue/chat/phone/login/recipient/browser/send. D301/D266 unchanged, not merged/reactivated. D315/D314/D313/D312/D311/D310/D309/D308/D307/D304 protected docs preserved. Source and protected test exact starting blobs remain unchanged.

## 7. Documentation closeout and exact next task

Docs4 only: this BLOCKED provenance plus additive newest prefixes after H1 in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT. Historical bodies preserved. Starting gate, documentation sole parent/tree/ahead1/behind0/docs4-only/deletion0/non-doc0, exact new readbacks and protected blobs are verified after push. No implementation or CI claim is created.

Exactly one NEXT EXACT TASK:

**D316-R1 — GPT-6.1 Sol / High — D316 OWNER-RESOURCE INDEPENDENT-TEARDOWN / D311 PROTECTED REGRESSION EXPECTATION RECONCILIATION — DESIGN / EVIDENCE AUDIT ONLY.**

Resolve only the conflict between ordinary-failure independent owner teardown and cleanupThrowSurfacesWithoutFabricatingCompletion's retained-reference/never-destroy assertions. Decide whether those precise legacy assertions are superseded for the explicit resource extraction, and define the smallest explicitly authorized surgical regression update with stronger continuation/successor/failure checks. No source/test edits, cutover, core redesign, new helper implementation, CI/device/vendor execution or D317 audit in this reconciliation. Preserve all other assertions/contracts. After resolution, issue a bounded continuation of D316; do not restart closed prerequisite audits.

D316 implementation BLOCKED. D317 NOT STARTED. STOP after this documentation closeout.
