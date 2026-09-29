# D272 — Dormant production clean C one-shot issuer core provenance

Date: 2026-09-29. GPT-6 Sol / Medium. Starting remote main: `9d6b5d0b2e62e5a4485bfd37ac523283111b9d9b`. Base `ce9425a3f4e7cfab6364480a927ce2a6e3037a8c` → start was one commit, exactly four docs-only paths; no source/test/Gradle/Manifest changes. D271 contract is the sole implementation authority.

## Bounded result

Dormant SDK-free one-shot bootstrap core and sixteen deterministic unit test cases added to the existing C source/test. No startup product caller was added. Production `dormantProduction()` remains a lazy canonical UNKNOWN_BASELINE realm in the actual product. A future enabled startup integration, all-writer mediation and product policy review remain separate gates; this code does not authorize INIT/NEW/vendor entry.

The nested `BaselineIssueResult` is `ISSUED` or `REFUSED`, a diagnostic outcome only. The internal companion `issueProductionCleanBaselineAtStartup(): BaselineIssueResult` accepts no arguments, resolves the existing canonical dormant singleton and calls its private `issueCleanBaselineAtStartupOnce()`. The latter synchronizes on C's existing lock, performs no external call, and uses a constant-size per-realm `bootstrapDecisionSpent` latch: production-like UNKNOWN starts unspent, existing isolated clean test realm starts spent. On the first decision it spends the latch before any acceptance predicate or return, including defensive refusal. Acceptance requires UNKNOWN_BASELINE, current null, reuseConsumed false, every start/host/lineage/throw/return/end history false, and lastRoute null. Success mutates only phase to FREE. Refusal preserves all ownership facts and is permanently repeated. Cleanup and lifecycle never reopen the latch. At most one racing invocation can issue.

`isolatedUnknownBootstrapForTest()` returns a distinct test-only fixture with a fixed owned UNKNOWN realm and no-argument `issueAtStartup()` invoking that identical private routine. It has no foreign target input. Existing `isolatedCleanTestRealm()` still starts FREE, bootstrap unavailable. No general receiver promotion/reset/force-free/new-production-realm API or Android/SDK dependency was introduced. No test invokes the global production issuer.

Sixteen new cases (62–77) cover initial issuance, duplicate refusal, PREPARED/CONSUMED/disarmed refusal, no-entry cleanup back to FREE without reissue, lifecycle/end/cancel/lineage loss, distinct realms, foreign marker/token exclusion, clean fixture, no-reset surface, untouched canonical production singleton, two-thread latch race without sleep, repeated refusal, read-only inspection before issuance, and rejected UNKNOWN prepare followed by valid first issuance. Existing cases01–61 remain; case22 was renamed to reflect the legitimate dormant issuer, with its safety assertions retained and additional forbidden names. First-decision defensive refusal is source-reviewed because no reachable ordinary transition can dirty an unspent UNKNOWN realm; no corruption backdoor was added.

## Product and verification boundary

KNApplication/MainActivity changes0 and issuer product callers0. Raw MainActivity six delegate assignments, legacy INIT1 and NEW1 remain; direct startWithTrip/startWithoutTrip0/0; enterInit product callers0. No INIT, FIRST or NEW changes. Production startup issuance activation BLOCKED; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN. Unit/compile/assemble local execution was unavailable in this Work environment (no Android Gradle/Kotlin toolchain); no local PASS is claimed. CI exact-head results are recorded in the authoritative status prefix after publication; vendor/native/device execution0.

D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Exactly one NEXT EXACT TASK: **GPT-6 Astra / Medium — POST-D272 DORMANT PRODUCTION CLEAN C ONE-SHOT UNKNOWN→FREE ISSUER CORE INDEPENDENT AUDIT ONLY**. Not started. STOP.

## Exact-head CI closeout

Implementation commit `e688cd2abb6e7c4071ba25427c6e61d948e8aadf`: run36588510546/job109475141928, attempt1. Model contracts, Android full unit, main/test Kotlin compile and debug assemble SUCCESS. Artifact upload FAILED on storage quota; overall workflow FAILURE. No rerun or individual focused run; no vendor/device execution. This closeout adds documentation only with [skip ci].
