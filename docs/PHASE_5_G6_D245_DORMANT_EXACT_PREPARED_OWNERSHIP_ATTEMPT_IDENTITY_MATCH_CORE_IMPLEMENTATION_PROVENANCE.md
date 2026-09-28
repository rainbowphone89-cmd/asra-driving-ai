# D245 — Dormant exact-PREPARED ownership Attempt/Identity match core implementation provenance

Date: 2026-09-28. Requested model/reasoning: GPT-6 Sol / Medium.
Input main: `6e07b51a9d17c6500694b48bbdeb66ab66b21de2` (verified before changes).
Implementation: [`eb46482aaec3dc1ecd98f3a5638098719b69502c`](https://github.com/rainbowphone89-cmd/asra-driving-ai/commit/eb46482aaec3dc1ecd98f3a5638098719b69502c).
CI: [Android Foundation run 36398661793](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36398661793), job 108851013076, exact checkout `eb46482aaec3dc1ecd98f3a5638098719b69502c`.

## Bounded result

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE+BUILD PASS bounded; overall workflow FAILURE due artifact storage quota.** Model interpreter contracts 479/479 PASS. Android full `:app:testDebugUnitTest` PASS, including Kotlin production and unit-test compilation. `:app:assembleDebug` PASS. APK upload failed solely with `Failed to CreateArtifact: Artifact storage quota has been hit`; no quota-only rerun. This is a dormant C core observation, not product entry permission or real-call authorization.

Exactly two implementation files changed: `LegacyGuidanceOwnership.kt` (+12/−0) and `LegacyGuidanceOwnershipTest.kt` (+173/−0). The existing 46 `@Test` bodies are exact-preserved; 15 tests appended, total 61. No MainActivity, HI, SDK, Gradle, custody, vendor, or entry path changed. The existing `enter` and `matchesConsumedAttempt` bodies remain unchanged. Production call sites: zero.

The single new API is `internal fun matchesPreparedAttempt(attempt: Attempt, identity: Identity): Boolean`. One `synchronized(lock)` section reuses `prepared(attempt)`, requires `!attempt.disarmed` and a nonnull sealed identity, then reuses `matches(attempt, identity)` and `same(attempt.sealedIdentity!!, identity)`. It writes no state and adds no cache/token/lease. A true value is a momentary C-local observation and may become stale on lock release. A distinct Identity wrapper with the same exact marker references succeeds; equal-looking distinct markers fail.

Appended deterministic cases cover exact sealed PREPARED repeat reads, wrapper equivalence, unsealed denial and subsequent sealing, disarm/host/lineage loss, failed cleanup, FREE/retired A, stale A versus newly PREPARED B, CONSUMED distinction, foreign realm and UNKNOWN_BASELINE denial, each of nine tuple dimensions, equal-looking impostor, nonmutating repeated reads with one entry, read→disarm, and read→enter. No timing sleeps or device/vendor execution.

D244's direct HI PRE_ENTRY implementation remains blocked pending independent review of this prerequisite. HI PRE_ENTRY0. R1 CLOSED bounded; R2 CLOSED bounded; R3 CLOSED bounded; R4 CLOSED bounded; R5 CLOSED bounded, with custody source untouched. Fuel OFF; planning_dispatch=false; product C remains UNKNOWN_BASELINE; G6 ACTIVE / G6 EXEC OPEN; real-call authorization NO.

Exactly one NEXT EXACT TASK: **POST-D245 DORMANT EXACT-PREPARED OWNERSHIP ATTEMPT/IDENTITY MATCH CORE INDEPENDENT AUDIT ONLY**. STOP.
