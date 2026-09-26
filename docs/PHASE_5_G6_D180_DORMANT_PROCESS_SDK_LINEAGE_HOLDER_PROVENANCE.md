# D-180 — Dormant process SDK-lineage identity / init-request holder provenance

Date: 2026-09-26 KST. GPT-6 Sol / Medium. One bounded implementation slice.

## Result and scope

**Implementation PASS bounded.** The exact implementation commit is `2edfb2e10464d7c47aff025b0ddd290fd89c985e`, parent D179 `96b12000f4c16fa0c3aed13ab97b2a1797eefbb5`. Fresh guarded remote main matched D179 before changes. D179 parent follows `a583ca319b9f2cc18ab549258ed534bb026fb1f5 → 75818e6ce54b28da31dd93597bd9a5789aa89dec → acfe22b91cb6cb2051f1afabe46f9875af959acc → 96b12000f4c16fa0c3aed13ab97b2a1797eefbb5`. D179 changed exactly its four documentation paths.

Implementation diff contains exactly two new files:

- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolder.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacySdkLineageHolderTest.kt`

No existing source/test file was edited. New holder product callers0; no MainActivity/KNApplication field/companion singleton, SDK invocation, proxy, HostIngress or view attachment implementation. No C/E/H/O/F, adapter/coordinator/B, MASTER/PHASE or version changes.

## State and API

`internal class LegacySdkLineageHolder` models one fresh in-memory process realm. Its only mutable state under one private lock is outstanding `InitRequest?`, request phase NONE/PENDING/UNCERTAIN and current `Lineage?`. `inspect()` returns only phase and lineageAvailable; diagnostics grant no effect authority.

| API | Exact rule |
|---|---|
| `admitInit(): InitRequest?` | With no outstanding request, atomically clear old current lineage and create one new exact PENDING request. PENDING or UNCERTAIN refuses without changing state. The returned token alone does not invoke SDK initialization. |
| `completeSuccess(request): Lineage?` | Only same-holder, exact outstanding PENDING request succeeds once, clears outstanding and publishes one fresh opaque lineage. Success does not identify an Activity/view or establish guidance CLEAN. |
| `completeFailure(request): Boolean` | Only definitive exact PENDING completion clears outstanding/current, allowing a later admission. No lineage issued. |
| `markUncertain(request): Boolean` | Only exact PENDING transitions to absorbing UNCERTAIN, preserving the outstanding request and unavailable lineage. No success/failure/reset/recovery path from UNCERTAIN. |
| `currentLineage(): Lineage?` | Read-only snapshot; null during PENDING/UNCERTAIN. |
| `matchesCurrent(lineage): Boolean` | Same-holder exact reference identity, current token and no outstanding request; must be called fresh at a later effect. |
| `inspect(): Diagnostic` | Constant-size non-authoritative phase/availability only. |

Token constructors are private; each token retains only its issuing holder, no raw SDK/app graph. An internal issuance method constructs tokens, but a fabricated token cannot become current without the holder's exact private outstanding/current state. No scalar, UUID, string or equals/hashCode path grants identity; authorization compares `===`. Inert stale tokens may retain their holder while a caller retains them; holder has no list/history of issued tokens and no Activity/Context/root/O/H/C/E/view/guidance/trip/callback/Throwable/payload reference.

The ordering is admission-invalidates-old-lineage before external future init expression, not on success. A stale req1 cannot clear/poison/complete req2, foreign holder tokens cannot affect either realm, duplicate completion cannot alter a published lineage. A local snapshot L1 fails `matchesCurrent` immediately after req2 admission. Definitive failure then permits req3; UNCERTAIN remains blocking regardless of repeated completion attempts. No timeout/cancel/reset method exists. New independent test holder instances do not confer production reset or C FREE.

Every transition performs only fixed local field checks/writes under the private monitor. No function-taking API, SDK/Android import, cross-core call, logging, IO, waiting or external code under the lock. The future integration still must own exactly one process instance, serialize actual vendor init admission/call/completion, invalidate existing C/E/attachments before vendor init, and separately gate stale Activity delivery. None is implemented here.

## Evidence

The new test file has **16 @Test** methods. Deterministic sequential schedules cover initial unavailable; exact success; overlap; foreign request both ways; duplicate success; definitive failure/retry; absorbing UNCERTAIN; reinit invalidation; stale req1 against pending req2; no old lineage revival; snapshot recheck; foreign lineage; success without host; no scalar construction path; constant-size/no external-type field/API shape; and a two-thread CountDownLatch admission competition with exactly one winner. No sleep, test-only token forging API or real SDK. The source itself supplies the lock-linearization proof for success/failure/uncertain races; a flaky second completion race was not added. These fakes do not prove Android init concurrency or vendor behavior.

No local focused/relevant/full build ran because this Work workspace has no Gradle/Android SDK or kotlinc. Exact SHA GitHub Actions [run 36239031049](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36239031049), job `108395976438`: checkout `2edfb2e10464d7c47aff025b0ddd290fd89c985e`; model contract **479/479 PASS, 0 FAIL**; `:app:testDebugUnitTest` **BUILD SUCCESSFUL**; debug APK build **BUILD SUCCESSFUL**; artifact upload **FAIL**, “Artifact storage quota has been hit”; overall workflow/job **FAILURE**. No quota rerun. **SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.** CI full-unit success is not a separately executed local focused test.

Fresh implementation @Test count: holder16; helper18; O24/H42/C46/E36, C/E82; Android630, relevant585, unrelated Fuel45. Current product scan remains C/E/F/holder callers0/0/0/0, HostIngress/proxy0/0, MainActivity/KNApplication lineage/helper/epoch refs0/0, 17 raw delegate families, six direct Activity setters, INIT1/NEW_DESTINATION1, direct starts0/0, factories legacy3 + dormant B1 =4. Canonical production ownership UNKNOWN_BASELINE, product no-reuse NOT ENFORCED, app-wide once OPEN / NOT ENFORCED, SDK idle NOT PROVEN, real-call authorization NO, G6-ACTIVE OPEN, G6-EXEC OPEN, planning_dispatch=false, Fuel OFF, version0.5.21/code50. Implementing an inert type has not made production lineage evidence available.

## Next exact task and stop

**GPT-6 Astra / Medium — POST-D180 DORMANT PROCESS SDK-LINEAGE HOLDER DESIGN / EVIDENCE AUDIT ONLY.** Independently inspect the exact implementation/test head, state transitions and CI, especially token issuer/API opacity, overlapping admission, stale and uncertain cases, constant-size graph and remaining concrete defect. Do not auto-start HostIngress or production wiring. This closeout adds provenance plus minimal authoritative prefixes only; D179 and older evidence remain historical. STOP.
