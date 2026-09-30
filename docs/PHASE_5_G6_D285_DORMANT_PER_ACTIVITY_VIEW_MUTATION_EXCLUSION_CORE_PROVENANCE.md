# D285 — Dormant per-Activity view mutation-exclusion core provenance

Date: 2026-09-30 Asia/Seoul. GPT-6 Sol / Medium. Implementation plus deterministic JVM fake tests only.

## Gate and scope

Starting remote main matched exactly `396d77265fa622b6af4b8f154fb83282c15430e9`. Compare from `95c736ff60cf9ad828a78fbcaac6262ae9be72ed`: ahead1/behind0, exactly D284 audit and three authoritative docs, source/test/Gradle/Manifest/workflow0. Mandatory documents and current cores/tests were read in requested order; MainActivity was inspected only for zero product callers and unchanged raw chronology. No AGENTS.md in untruncated input tree.

Implementation `4457fc370a1ce6d1e537e0f03b353725db72f226` adds exactly:

- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyViewMutationExclusion.kt`
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyViewMutationExclusionTest.kt`

No existing production core, MainActivity, KNApplication, test, Gradle, Manifest, workflow, raw install or presentation path was edited. This is dormant and has zero product callers.

## Contract and structural evidence

`internal final LegacyViewMutationExclusion` has only private `monitor: Any` and nullable `current: Permit?`. Nested, non-inner final Permit has a private constructor and only immutable issuing guard. A companion factory creates a fresh exact reference and holds no instance state. `tryAcquire()` acquires if empty, otherwise returns null without mutation or wait. `owns(permit)` is a repeatable exact issuer/current snapshot. `releaseExact(permit)` clears only its current exact permit; duplicate, stale and foreign release return false. The next acquisition creates a distinct permit. These three monitor-protected operations do only local reference work, never caller callbacks or external Android work.

Permit is exclusion-slot ownership only. It does not prove Activity/lane, H/L/R/V freshness, process result, UI permission or attachment. No Activity, O, raw view, SDK, other core, result/error, history, counter, queue, registry, thread or main-lane object is retained. Source has zero H/L/R/V typed dependencies and zero Android/vendor imports; no function-taking wrapper, stored callback, wait/queue/retry/scheduler API or unconditional release. Logical H/L/R/V/E/C loss never releases G; future outer acquired invocation must release its exact permit in finally after effects and cleanup. A refused nested invocation owns no permit and cannot release another's slot.

## Deterministic fake evidence

Eleven `@Test` methods cover T1–T20 by grouping. They test fresh/nested/repeated/exact/stale/foreign acquisition and release, A/B independence, 128 distinct sequential intervals, reflection shape, fake lane refusal before acquire, unchanged isolated F/H/L/R/V fixture loss, R supersession, V invalidation, H pause, reentrant fake add with nested raw count0 and old commit refusal, fake constructor/config/remove/add/parent failure cleanup, and postcommit token retirement with guard still held. Every acquired fake outer path releases in finally. Reflection checks declared instance fields, issuer, constructor and method surface; it cannot establish GC/leak freedom. Fake lane is not Android main-lane evidence; fake view failures are not vendor/device evidence.

No production clean issuer, active reinit or SDK/vendor/device call was made. Physical installation, old endpoint ordering, exact pairing, consumer migration and product activation remain downstream obligations. Current MainActivity still publishes `naviView` before remove/add; this slice does not repair that defect.

## CI and execution

Android Foundation run [36666343647](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36666343647), job `109731719785`, exact implementation head `4457fc370a1ce6d1e537e0f03b353725db72f226`: backend model tests SUCCESS; `:app:testDebugUnitTest` SUCCESS (includes 11 new source `@Test` plus existing V/R/F tests); `:app:compileDebugKotlin` and `:app:compileDebugUnitTestKotlin` executed successfully within that Gradle invocation; `:app:assembleDebug` SUCCESS. Explicit standalone focused Gradle commands were not run. Upload debug APK FAILED with `Failed to CreateArtifact: Artifact storage quota has been hit`; artifact list empty and workflow overall FAILURE solely at upload. No rerun. The local environment has Java but no `kotlinc` or `gradle`; local focused, full unit, compile and assemble commands were not executed. Vendor/device execution0. CI source/test commit does not use `[skip ci]`; this docs-only closeout does.

## Preserved states and successor

D282 CLOSED bounded after D283; D278 CLOSED bounded after D280; D275/D272/D268-F1 and D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE/EXEC OPEN; real-call authorization NO; production activation NO; explicit active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

Exactly one NEXT EXACT TASK, not started: **GPT-6 Astra / Medium — POST-D285 DORMANT PER-ACTIVITY VIEW MUTATION-EXCLUSION CORE INDEPENDENT AUDIT ONLY**.
