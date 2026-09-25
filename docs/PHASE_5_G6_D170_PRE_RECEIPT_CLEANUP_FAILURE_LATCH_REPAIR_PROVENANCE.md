# D-170 — Dormant guidance delegate-epoch pre-receipt cleanup failure-latch repair provenance

Date: 2026-09-26 KST. GPT-6 Sol / Medium. Narrow SOURCE / OFFLINE TEST / CI review.

## Scope and selected defect

Authoritative remote main before edits matched `50349841baf01b6fd5adf52bd5223b05fdf4b89d`. The mandatory documents/source/tests were fetched at that revision in the exact required order. The D169 audit established the single defect: a second report of FOREIGN_PRESENT, GETTER_FAILED, CLEAR_SETTER_FAILED or READBACK_FAILED for an already-confirmed slot was discarded before cleanupFailed could latch, even while the aggregate receipt was still pending.

Implementation commit **`d113ed772d97aa834ff0bde24b90e81ac8d57838`**, parent **50349841baf01b6fd5adf52bd5223b05fdf4b89d**, changes only `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateEpoch.kt` and `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceDelegateEpochTest.kt`. Its tree is `a97f7951a837147cd0add2f2171e1cc48160fe97`. No ownership source/test, MainActivity, KNApplication, bridge, host, adapter, coordinator, B, workflow, model, version or product code changed.

## Exact repair and boundaries

In recordCleanup, the original `!revoked` and already-published cleanupReceipt guards still reject as before. For a revoked epoch with no aggregate receipt, the four explicit failure outcomes are now handled **before** the slot's duplicate-success bit check: each sets `cleanupFailed=true` and returns false, including when the same slot was previously confirmed. Once true, the flag cannot become false; noEntryCleanupReceipt still refuses. CONFIRMED_NULL and eligible EXACT_OWN_DETACHED retain their existing bit-setting, false-on-duplicate semantics. The attempted-ownership check for EXACT_OWN_DETACHED remains in place; none of the other masks, ingress, arm, first-start, ongoing, ended, voice, ownership transitions, monitor boundaries or authority change. An event after an aggregate receipt remains rejected by the original guard; this slice makes no new post-receipt lifetime policy.

Result for the D169 schedule: revoke → exact C.disarm → successful slot X → same-slot explicit failure before aggregate receipt → finish other five slots, original launch cleanup and producer retirement → cleanupFailed=true and noEntryCleanupReceipt=null. The core consumes only trusted reported cleanup outcomes. No physical SDK getter, setter or actual proxy is executed or authenticated.

## Evidence and counts

Three new `@Test` cases 34–36 extend all existing33 epoch tests unchanged. ET34 iterates six actual slot transitions × two valid successful-cleanup shapes × four explicit failures = **48 reported-evidence scenarios**, with fully attempted installed slots before EXACT_OWN_DETACHED. Every case asserts the failure return is false, sticky cleanupFailed, later successful/null report cannot cure the failure, other five slots complete, original launch and producer evidence complete, exact no-entry disarm present, and aggregate receipt null. ET35 asserts repeated successful cleanup remains false-on-duplicate with cleanupFailed=false, for both shapes and each slot, and clean receipt still issues. ET36 uses the existing two-thread CountDownLatch racing harness for same-slot success vs GETTER_FAILED for each slot; either monitor ordering latches failure and denies a receipt. It uses no sleeps. Earlier ET26 still exercises failure-first then later null. These are deterministic SDK-free fake reports, not actual setter throws or vendor callback provenance.

Counts: epoch **33→36**, ownership **46 unchanged** (original42+query4), combined focused **82**; D168 Android `@Test`588→**591**, relevant543→**546**, unrelated Fuel45 unchanged. The exact implementation tree was checked for only the two allowed Kotlin paths. The Work execution image has no Gradle installation/wrapper or Android SDK and cannot fetch the private repository through the shell proxy; local focused/relevant/full Gradle or debug runs were unavailable. CI on the exact committed head supplies the full Android unit and debug build evidence below. A separate focused/relevant-only Gradle invocation was **not executed**; full CI unit success covers their cases without a separate result claim.

## Exact-head CI

Android Foundation push [run 36171494745](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36171494745), job `108191858378`, head `d113ed772d97aa834ff0bde24b90e81ac8d57838`: decoded job log Model interpreter **479/479 PASS, 0 FAIL**; Test Android unit contracts **PASS** (BUILD SUCCESSFUL); Build debug APK **PASS** (BUILD SUCCESSFUL); Upload debug APK **FAIL** with `Failed to CreateArtifact: Artifact storage quota has been hit`; overall workflow **FAILURE**. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** No quota remediation or repeated run.

## Dormancy and next audit

Read-only source inventory preserves LegacyGuidanceOwnership and LegacyGuidanceDelegateEpoch product callers **0**; MainActivity/KNApplication/host/observation/adapter/coordinator/B epoch refs **0**. Six direct Activity delegate setters, INIT1, NEW_DESTINATION1, direct startWithTrip0/startWithoutTrip0, factories legacy3+dormant B1=4. Canonical production ownership UNKNOWN_BASELINE; product no-reuse NOT ENFORCED; app-wide once OPEN / NOT ENFORCED; SDK idle NOT PROVEN; real-call authorization NO. G6-ACTIVE OPEN, G6-EXEC OPEN, planning_dispatch=false, Fuel OFF, versionName0.5.21/versionCode50, MASTER/PHASE v1.5 unchanged. This core remains dormant, and the D169 audit/D168 provenance remain historical evidence.

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D-170 PRE-RECEIPT CLEANUP FAILURE LATCH REPAIR DESIGN / EVIDENCE AUDIT ONLY.** Independently check failure precedence, all six slots/four failure outcomes/two successful shapes, race linearization, duplicate-success behavior, post-receipt boundary, no-entry proof, preserved original ingress/ownership contracts and fake/CI evidence. No automatic SDK proxy or production wiring.
