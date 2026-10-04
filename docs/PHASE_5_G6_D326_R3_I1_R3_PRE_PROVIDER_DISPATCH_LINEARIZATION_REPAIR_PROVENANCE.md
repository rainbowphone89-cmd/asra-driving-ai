# D326-R3-I1-R3 — Pre-provider dispatch linearization repair provenance

**PASS bounded — source, deterministic regressions, full unit/build and normal exact-head CI. Independent D326-R3-I2-R1-R2 NOT STARTED. Physical product regression PASS remains NO; production activation NO.**

## Authoritative input and exact publication

- Starting remote main `ca96f915f6576a1e336ef8da02e28f4e57129580`; tree `cd48cc556c99dfc906610a87085ee33c6f4f95fa`. Exact remote main/tree checked before implementation and main rechecked immediately before non-force publication.
- Mandatory master development plan, phase/model plan, newest handoff/test status, I1 and I1-R2 provenance, supplied I2-R1 B finding, and exact current dispatch/holder/settlement/test boundaries read. Repository recursive tree untruncated; AGENTS.md absent. Existing Android source/config/test cache verified against every exact-base Git blob before reuse (120 files); docs copies also verified against exact-base Git blobs.
- Supplied **D326-R3-I2-R1 verdict B — CONCRETE IMPLEMENTATION DEFECT** remains historical. It passed the R3-T06 error setter repair but found the residual R3-T18/T19 TOCTOU: worker returns from synchronized matchesCurrent, canonical contradiction revokes the lineage before queued action cancellation, then worker enters provider search after revocation. Its repository mutation/commit/push/device/AWS/provider/vendor counts were0. This source repair does not retroactively change that verdict or claim independent audit closure.
- I1 `5bdb45555c7683cccde44d73769fed5b9c68683a` and I1-R2 `25bf482d7901fc619adb312e48971c010cba3235` retained. Neither implementation nor broad I2/D313/D319/D293/D322 audit restarted.
- ONE repair commit `0ed860735ab332235dd120ff9017b5c5422538a1`, tree `f7bc341b4e2eacc077b09004a3c53f30c5a23897`, sole parent starting main. Exact message `fix: linearize current-location search dispatch with lineage revocation`; no skip-ci. Non-force fast-forward/readback PASS; compare ahead1/behind0/commit1. Remote recursive tree and four exact blob identities matched.

| Scope | Exact repository path | Repair blob | Diff |
|---|---|---|---|
| Production | app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt | 2e1b9c9da21590cc5d204d3d675fecd5d5b82c94 | +9/-2 |
| Production | app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt | 15d5cacb5c754dec574c30fddfcff14df7c4c1e2 | +41/-0 |
| Test | app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/CurrentLocationMapBootstrapIntegrationTest.kt | ede534f6141439fb9d73fd7373ef40a9a19f7515 | +87/-0 |
| Test | app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolderTest.kt | 3ad07c8369a725763c98a6c3a763558b22323a68 | +81/-2 |

No other production/test/config/workflow/Gradle/Manifest/backend/AWS file changed. D313 canonical init, D319 lifecycle, D293 body, D322 ordering/loss hooks, location policy, map attach graph and guidance authority unchanged. R3-T06 production and original assertions unchanged; token purity coverage was extended, not weakened.

## Atomic design and exact two orders

LegacySdkLineageHolder.Dispatch is a private-constructor, opaque process-only execution obligation. It stores ONLY immutable exact owner/lineage identities and its phase READY/COMMITTED/DENIED. The holder gains no new fields, collections or retained operations; all existing exact holder-state inventory/ensure/settlement tests remain intact. Token construction grants nothing. A foreign lineage bound to another holder cannot execute; there is no API for rebinding an existing obligation to a different holder or lineage.

Each immutable CurrentLocationSearch creates one unadmitted dispatch obligation in addition to retaining exact generation/search revision/draft/location/query/holder/lineage. Existing worker generation/revision/draft and early lineage guards remain. The early matchesCurrent check is expressly NOT the effect authority: Dispatch.execute performs the atomic decision.

Under the SAME private owner.lock used by canonical notifySettled revocation and current-lineage transitions, execute verifies READY, exact lineage ownership/current identity, outstanding==null and !revoked, then transitions **READY -> COMMITTED**. This is the sole irrevocable dispatch-admission linearization point. The admitted operation executes synchronously in this SAME execute invocation AFTER releasing the lock; no approved Boolean/transferable permit is returned to a caller for later use, no callback/operation is retained by the token, and no second execution is possible even after a throw. Internal decision data does not replace the token's one-time consumed state.

- **Revocation first:** canonical holder lock transition sets revoked; later execute decision sees it, transitions READY->DENIED and returns no result. Provider invocation0; no empty-result delivery is synthesized.
- **Admission first:** READY->COMMITTED commits this exact operation while lineage is current. Subsequent revocation cannot cancel that already-admitted obligation; its one provider invocation may finish. A repeated execution of this token or a future token with the revoked lineage is denied. This admission is distinct from a mere readiness snapshot and from the later HTTP entry time.

Actual provider/network execution, arbitrary operation callbacks, main-queue waiting and blocking waits **never occur under the holder lock**. No lock is exposed by production. Existing result delivery independently rechecks custody and fails closed after revocation. Worker accesses no new Android/UI/native lifecycle state; guidance remains disabled.

## Deterministic actual-composition regressions and sensitivity

Both new tests compose the actual Current Location button/canonical callback/settlement/notification/worker and delivery source. Existing native/provider fixtures are mocked. The captured actual worker's exact dispatch obligation is spied ONLY at its execute boundary; the REAL Dispatch.execute decision runs. No production test-hook field or sleep was added.

| Test | Controlled ordering / assertions | Result |
|---|---|---|
| R3T19RevocationWinsAtPostCheckPreAdmissionBoundaryProviderZero | Worker passes all old guards including matchesCurrent and reaches execute. Canonical contradiction is injected BEFORE real admission. Queued cancellation deliberately not processed; generation/revision/draft remain exact/current. Boundary1/provider0/result candidate0/status unchanged. | PASS |
| R3T19AdmissionWinsBeforeRevocationProviderOneResultAndUiZero | Real execute admits first; wrapped operation then invokes canonical contradiction BEFORE transport entry. Callback asserts holder lock not held. Already-admitted provider1; nested same-token and future revoked-token operations0; repeated captured worker adds no call. Actual delivery attempted BEFORE queued cancellation is rejected; actual queued delivery also rejected. Candidate0, status/location setter writes0, stale result/UI effects0. | PASS |

Sensitivity: temporarily remove ONLY the Dispatch admission decision, keeping the old worker matchesCurrent check and deterministic seam. The first new test then fails EXACTLY `expected:<0> but was:<1>`: canonical revocation wins in the post-check/pre-provider gap and provider escapes. Vulnerable source, failed log/XML and repaired snapshot preserved; repaired source restored in finally before validation/publication. Vulnerable code NOT committed. Repaired new two tests then PASS. This is a test-sensitivity experiment, not a production activation.

Holder additions prove exact current one-time execution without changing init state; foreign/old/invalidated/denied-token exclusion; canonical-revocation-first denial; admission-first completion with no duplicate/future call; operation outside lock with another thread acquiring holder authority; throw consumed/no retry; concurrent execution single winner; exact token field inventory/private constructors/process purity. Existing holder fields and no-callback holder-method assertions retained unchanged.

## Local validation, ordered gates and preserved evidence

JDK17.0.20.1+1 / Gradle9.5.0 / Android SDK36, verified existing dependency cache, normal tasks with --offline; existing Byte Buddy javaagent supplied by JAVA_TOOL_OPTIONS for Mockito. No init-script/task/workflow bypass or tracked build configuration change. Final full suite unfiltered.

| Ordered gate / log | Tests/classes | Result |
|---|---|---|
| new-toctou-01, new-toctou-02 | 2/1 each | PASS |
| old-boundary-sensitivity | 1/1 | EXPECTED failure1: provider expected0/actual1 |
| new-toctou-repaired | 2/1 | PASS |
| r3-t18-t19 | 11/1 | PASS |
| r3-t06 | 4/1 | PASS |
| holder-focused | 33/1 | PASS |
| focused-i1 | 56/4 | PASS |
| affected-i1 | 272/11 | PASS |
| android-full-unit: unfiltered :app:testDebugUnitTest | 1441/60 | PASS |
| android-assemble: :app:assembleDebug | — | PASS |

All repaired PASS gates failure0/error0/skip0. Existing named R3-T06 setter tests and R3-T18/T19 current/revoked/stale-generation/revision/draft/result-lineage tests retained and passed. No assertion weakening/ignore/disable/filter hiding. Logs and per-run XML/JSON summaries, including intentional sensitivity failure, preserved in task work cache; log digests appended below.

## Normal exact-head CI and closeout boundary

[Android Foundation run37216103784](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37216103784), [build job111476815298](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37216103784/job/111476815298), push event, attempt1, exact repair head `0ed860735ab332235dd120ff9017b5c5422538a1`: run/job completed-success. Model interpreter contracts479/pass479/fail0; Android unit PASS; Build debug APK PASS; required Upload debug APK PASS. CI reruns0/blind reruns0; workflow unchanged.

Artifact11308572091, ASRA-debug-v0.5.21,48973224 bytes, archive digest `sha256:24011ee932468f34627b6bc008b9853deac8edf3bd44cf6e4f0089c9cc15bb63`, exact workflow_run.head_sha matched. No artifact/APK download, install or device execution; archive digest is not asserted as an APK digest.

Only AFTER CI PASS, this new provenance plus additive prefixes in ASRA_CURRENT_HANDOFF.md / ASRA_TEST_STATUS.md / PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md form one docs4 [skip ci] closeout with repair as sole parent. Existing historical suffixes are preserved byte-for-byte, including I1/I1-R2 history. Final docs SHA/main reported externally after exact readback; this document does not claim its own future SHA. This repair report is not the independent re-audit.

Device0/APK install0/ADB0/phone0/AWS0/real provider0/real vendor0/physical regression0. **Physical product regression PASS remains NO; production activation NO.** Existing Fuel OFF/planning_dispatch=false/cadence UNKNOWN/synthetic UNAPPROVED/active reinit NOT AUTHORIZED/G6-ACTIVE-G6-EXEC OPEN/real-call NO and qualified historical physical states retained.

**Exactly one NEXT EXACT TASK: D326-R3-I2-R1-R2 — GPT-6.1 Sol / High — POST-I1-R3 INDEPENDENT RE-AUDIT OF RESIDUAL PRE-PROVIDER DISPATCH / CANONICAL LINEAGE LINEARIZATION ONLY / REVOKE-BEFORE-DISPATCH => PROVIDER0 / DISPATCH-BEFORE-REVOKE => PROVIDER1 + RESULT EFFECTS0 / R3-T18/T19 CLOSURE / READ-ONLY SOURCE / TEST / CI AUDIT / NO PHYSICAL EXECUTION.**

Independent next task NOT STARTED. Separate independent Work required after external review of this repair/CI/docs closeout. STOP.

## Preserved log SHA256

| Log | SHA256 |
|---|---|
| affected-i1.log | 46b038b4b790bc08e5d57e51e62cb20cac041c428b944f245e91dc7bb97affa0 |
| android-assemble.log | 7cbda1b068ce19a92d4e76c839296043cbc4cd9b19a8b03827ce986292fb55aa |
| android-full-unit.log | 71dc369b75390beb4a3e7e7e2e3f41b7327caba48d3524dda4dbd381c36ebe2e |
| ci-job.log | 59cbe48215c2f19d1b420227eaa99081312046cc4c1ba25e44a91947f5609e02 |
| focused-i1.log | b8bab87a946ca4524b7001d3b00334ea21bd7064ac888bb8c579f88a6f0f34f6 |
| holder-focused.log | 530e9682d6644979fc2d0259249861358562bed9f5cfd3af4cd38a5f74f028ac |
| new-toctou-01.log | e8f210e7ea28909daf369ba7b0d5e19d986f68eb78cb3b4c174587f9371d6b01 |
| new-toctou-02.log | 67a5a170ebabc51603f1b824012c8b2b224495132736f236d3c39fe927498ddd |
| new-toctou-repaired.log | f620290c6103a3ce0e93d1edd23348de918ff9bf24e7dc27082cdef2d8b472fa |
| old-boundary-sensitivity.log | f2c8bf83e45237d80152f1c21047e261cb2c84ce8d2f4ef30805c0e5f47ead24 |
| r3-t06.log | d113530221090ab91536f43004f5cfa9271abb8d7e334f7826bbf099fcf90da9 |
| r3-t18-t19.log | 104e5d2e3ac761f7be559a9b59a08a3e57294f1cf940e74866fabb998f680588 |
