# D326-R3-I2-R1-R2 — Pre-provider dispatch linearization independent re-audit provenance

Recorded by **D326-R3-I2-R1-R3 — POST-I2-R1-R2 PASS PROVENANCE CLOSEOUT ONLY**, 2026-10-05 KST. Additive docs-only closeout, GPT-6.1 Sol / Medium.

**Independent audit verdict: D326-R3-I2-R1-R2 = A / PASS bounded. D326-R3-I2-R1-R2 = CLOSED PASS bounded. Concrete residual defect found = NO.**

## Evidence authority and closeout boundary

This document records the already-completed independent Work audit result supplied in the closeout instruction. The retrieved prior completed Work report (2026-10-04T16:35:48Z) corroborates A / PASS bounded, audited main/tree, repair head, CI identifiers, both provider orderings and concrete residual defect NO. The authoritative master plan, phase/model plan, current handoff, test status, I1-R3 repair provenance and fuel evidence contract were read at the exact starting main.

No source audit, implementation, test execution, build, CI trigger/rerun, APK download/build/install, device/ADB/phone action, AWS action or real provider/vendor call was performed in this closeout. Statements below are the completed independent audit's findings, not newly executed verification. Remote Git/doc readback and docs-only publication checks are the only verification in this task.

| Audited object | Exact identity |
| --- | --- |
| Audited final remote main / closeout starting main | `20745c6c27c35ccaccee639fe0d6af9d1ec2b6b6` |
| Audited tree / starting tree | `1045fb54692f808a2707729b3e13b1434c489a94` |
| I1-R3 repair | `0ed860735ab332235dd120ff9017b5c5422538a1` |
| Repair tree | `f7bc341b4e2eacc077b09004a3c53f30c5a23897` |

Starting remote main and tree matched exactly. The publication contract requires the same main immediately before the single non-force fast-forward; a differing main means STOP, without reset/rebase/overwrite. Final docs commit/tree and remote readback are reported externally after publication; no future self-SHA is invented in this document.

## Chronological defect, repair and independent closure

1. **D326-R3-I2-R1 = B / CONCRETE IMPLEMENTATION DEFECT** remains the original historical finding. R3-T06 error-setter repair passed, but the worker's matchesCurrent check released the holder lock before provider dispatch. Canonical lineage revocation could win in that gap before queued action cancellation, and provider search could still begin. That audit made no repository mutation.
2. **D326-R3-I1-R3** repaired the residual pre-provider boundary, preserving the earlier I1 and I1-R2 histories. [Repair provenance](PHASE_5_G6_D326_R3_I1_R3_PRE_PROVIDER_DISPATCH_LINEARIZATION_REPAIR_PROVENANCE.md) remains unchanged, including its original independent-audit NOT STARTED checkpoint.
3. **D326-R3-I2-R1-R2 = A / PASS bounded** independently confirmed the atomic admission and separate result/UI custody. The residual I2-R1 TOCTOU is independently **CLOSED within this scope**. This supersedes the old pending-audit status prospectively; it does not rewrite the original B finding or repair report.
4. **D326-R3-I2-R1-R3** records that completed PASS in exactly docs4. No broad audit, implementation or physical work is restarted.

## Exact independently verified semantics

| Order | Provider invocation | Effects after subsequent revocation |
| --- | --- | --- |
| CASE A: canonical revocation wins before Dispatch admission | **0** | No dispatch authority granted |
| CASE B: Dispatch READY -> COMMITTED admission wins first | **exactly 1** | stale result delivery0; stale UI mutation0; same-token second execution0; future token for revoked lineage0 |

The linearization boundary is READY -> COMMITTED admission under the canonical holder private lock, not a reusable readiness snapshot or the later transport entry time. The already-admitted operation runs in that same execute invocation outside the holder lock. Dispatch admission does **not** grant result/UI delivery authority; delivery independently rechecks currentness.

## Completed independent audit confirmations

- Canonical revocation write occurs under the exact holder private lock.
- Dispatch READY -> COMMITTED occurs under that same lock.
- prepareDispatch grants no authority by itself.
- No reusable Boolean/permit escapes.
- The same execute invocation owns the admitted operation.
- Provider/network operation runs outside the holder lock.
- The same Dispatch is one-shot.
- Operation throw still consumes the token.
- Concurrent same-token execute has exactly one winner.
- Revoked/foreign/old lineage fails closed.
- Holder existing canonical state inventory remains intact.
- No additional holder-side approval registry exists.
- MainActivity Current Location search has no bypass provider path found.
- Dispatch admission does not grant result/UI delivery authority.
- Result/UI delivery independently rechecks currentness.
- Both new R3-T19 tests meaningfully exercise the exact two orderings.
- No assertion weakening found.
- Concrete residual defect found = **NO**.

The completed audit accepted the actual-composition revoke-first regression with old guards already passed and queued cancellation deliberately unprocessed, and the admission-first regression with later canonical revocation and blocked stale delivery/UI. No tests were rerun to record these findings.

## Audited Git compares

| Compare | Ahead / behind / commits | Exact scope |
| --- | --- | --- |
| `ca96f915f6576a1e336ef8da02e28f4e57129580` -> `0ed860735ab332235dd120ff9017b5c5422538a1` | ahead1 / behind0 / commit1 | Exactly production2 + test2 |
| `0ed860735ab332235dd120ff9017b5c5422538a1` -> `20745c6c27c35ccaccee639fe0d6af9d1ec2b6b6` | ahead1 / behind0 / commit1 | Exactly docs4 |

The production files were MainActivity.kt and LegacySdkLineageHolder.kt; the test files were CurrentLocationMapBootstrapIntegrationTest.kt and LegacySdkLineageHolderTest.kt. These are audited repair scope identities, not changes in this closeout.

## Existing audited CI and artifact source custody

| Evidence | Recorded independent audit result |
| --- | --- |
| [Run37216103784](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37216103784) | SUCCESS; attempt1 |
| [Job111476815298](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/37216103784/job/111476815298) | SUCCESS |
| Exact source head | `0ed860735ab332235dd120ff9017b5c5422538a1` |
| Model contracts | 479 PASS |
| Android unit | PASS |
| APK build | PASS |
| Artifact upload | PASS |
| Artifact | 11308572091 |
| Artifact name | ASRA-debug-v0.5.21 |
| Artifact workflow head | `0ed860735ab332235dd120ff9017b5c5422538a1` |

This CI ran on the **repair source head**, not the audited docs head or this later docs-only closeout head. CI is not expected/required for this docs-only commit. Required message: `docs: close D326-R3 atomic dispatch independent re-audit [skip ci]`. No workflow changes, trigger or rerun are authorized here. Artifact identity is not local-key signer evidence or a current physical regression PASS.

## Exact docs-only publication scope and history preservation

Exactly these four documents:

1. New: `docs/PHASE_5_G6_D326_R3_I2_R1_R2_PRE_PROVIDER_DISPATCH_LINEARIZATION_INDEPENDENT_REAUDIT.md`.
2. Additive top prefix only: `docs/ASRA_CURRENT_HANDOFF.md`.
3. Additive top prefix only: `docs/ASRA_TEST_STATUS.md`.
4. Additive top prefix only: `docs/PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md`.

Each existing document title and complete historical suffix are preserved byte-for-byte. Original I2-R1 B finding, I1-R3 repair history and I2-R1-R2 independent PASS are chronological history. Historical NEXT/NOT STARTED entries below the newest prefix remain historical checkpoints.

Exactly one commit, sole parent `20745c6c27c35ccaccee639fe0d6af9d1ec2b6b6`; non-force fast-forward only. Expected closeout compare ahead1/behind0/commit1, exactly docs4. Source/test/config/workflow/Gradle/Manifest changes0. Exact parent/tree/scope and remote file readback are checked after publication; no CI expected/required.

## Bounded closure and unchanged execution gates

| Gate / claim | Current status |
| --- | --- |
| D326-R3-I2-R1-R2 | CLOSED PASS bounded |
| Residual pre-provider dispatch TOCTOU | CLOSED bounded |
| R3-T06 | CLOSED bounded |
| R3-T18/T19 repaired boundary | independently CLOSED bounded |
| Physical product regression PASS | **NO** |
| Physical Group3 PASS | **NO** |
| Production activation | **NO** |

Device0 / ADB0 / phone0 / AWS0 / real provider0 / real vendor0 / install0 / app launch0 / physical execution0. Fuel OFF; planning_dispatch=false; cadence UNKNOWN; synthetic UNAPPROVED; active reinit NOT AUTHORIZED; G6-ACTIVE/G6-EXEC OPEN; real-call authorization NO.

This source/test/CI audit closure does not establish physical map/bootstrap/navigation behavior or authorize any physical execution.

## Current-source local-key APK provenance must be refreshed

Historical D325 physical-eligible APK was built from `d1563d6bcfd5410b206d1c0c08572875a690d61c`. Current Android source has advanced through D326-R3-I1, D326-R3-I1-R2 and D326-R3-I1-R3. Do **not** reuse the old D325 APK as current-source evidence.

A **new exact-final-main local-key APK provenance** is required before any new physical Current Location regression sample. Its custody must bind the then-current final main source, package/version, expected signer lineage, APK SHA256, optional fresh idsig and Current Location R3 source. No build or installation occurs in this docs closeout.

## Exactly one NEXT EXACT TASK

**D326-R3-P1 — GPT-6.1 Sol / Medium — POST-INDEPENDENT-AUDIT FINAL-MAIN LOCAL-KEY ANDROID APK PROVENANCE REFRESH / SECRET-SAFE WINDOWS BUILD / CURRENT FINAL-MAIN SOURCE CUSTODY / PACKAGE + VERSION / EXPECTED SIGNER LINEAGE / APK SHA256 / OPTIONAL FRESH IDSIG CUSTODY / CURRENT-LOCATION R3 SOURCE BINDING**

**NEW Work task after docs closeout. NOT STARTED. BUILD / ARTIFACT PROVENANCE ONLY.**

NO INSTALL / NO ADB / NO DEVICE EXECUTION / NO APP LAUNCH / NO PHYSICAL TEST / NO AWS / NO REAL PROVIDER/VENDOR CALL.

STOP.
