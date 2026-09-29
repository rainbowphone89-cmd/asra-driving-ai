# D269 — INIT post-vendor observation rejection fail-closed repair provenance

Date: 2026-09-29. Starting GitHub remote main: `a3216e7dfed2dc5538f456aaa7341b5899e0276a`.
Scope: D268-F1 only, in dormant INIT. The starting head differs from D268 by one authoritative docs-only commit; source/test/Gradle were unchanged. D268 Verdict B identified discarded Boolean returns from both post-vendor C.observe calls. D252 §7 requires a distinct fail-closed invariant diagnostic.

## Exact repair

- `LegacyGuidanceHostIngress.InitEntryResult` adds `INVARIANT_OBSERVATION_REJECTED`. It is a diagnostic result, not authority to restore C, retry, clean up, release, or claim vendor quiescence.
- `LegacyGuidanceSdkInitEntry.enterAndInvoke` branches on the Boolean for `AMBIGUOUS_THROW` and `NORMAL_RETURN`. Accepted observations retain `THREW_AMBIGUOUS` and `RETURNED`; rejected observations return the new distinct result. The ordinary vendor Exception remains swallowed as the pre-existing ambiguous throw handling. Non-Exception fatal failure behavior is unchanged.
- Exact successful C.enter→W.initWithGuidance adjacency, fixed typed arguments and the C false refusal remain unchanged. No additional pre-entry seam, vendor expression, external getter, rollback, disarm, cleanup, remint, retry, FIRST, NEW, or product wiring was added. C remains CONSUMED once entry wins even when observation rejects.

| Entry/observation schedule | Wrapper result | C consequence |
| --- | --- | --- |
| C.enter false | ENTER_REFUSED; vendor0 | No new consumption |
| INIT normal return, observe true | RETURNED | CONSUMED; NORMAL_RETURN recorded |
| INIT ordinary Exception, observe true | THREW_AMBIGUOUS | CONSUMED; AMBIGUOUS_THROW recorded |
| INIT normal return, observe false | INVARIANT_OBSERVATION_REJECTED | CONSUMED; no NORMAL_RETURN record |
| INIT ordinary Exception, observe false | INVARIANT_OBSERVATION_REJECTED | CONSUMED; no AMBIGUOUS_THROW record |

The false rows are defensive diagnostics, not evidence that an ordinary supported exact-tuple production schedule reaches them.

## Focused synthetic coverage and execution boundary

The original three typed adapter test bodies are preserved. Two new mock-only tests inject a test-only `sealedIdentity = null` after successful C.enter inside the mocked vendor method, separately for normal return and ordinary throw. They assert the distinct invariant result, absence of the corresponding successful observation history, CONSUMED/reuseConsumed retention, no preparation disarm or slot cleanup, epoch not revoked, second entry refusal, and exactly one mocked INIT invocation. This mutation is a synthetic test of the fail-closed branch, not a production writer or a cleanup/recovery proposal. No real SDK/native/vendor navigation executes in these tests.

Local Gradle tests/compile/build were not run in this Work environment. The normal source/test commit is intended to trigger existing CI; its exact-head result must be inspected separately, with any artifact-upload quota failure separated from unit/compile/build outcomes. No CI rerun or device/emulator/vendor execution was requested.

## Retained bounds

INIT D252 design READY bounded; dormant D267 implementation now has the narrow D268-F1 defensive repair, pending independent D269 audit. NEW BLOCKED. D266 vendor clarification DEFERRED BY USER / NOT SENT; D264 candidate STILL UNRESOLVED; D265 vendor premise UNRESOLVED. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Changes are two production Kotlin files, one test Kotlin file, and four docs including this provenance. Gradle/Manifest/workflow/backend/contracts changes0. No product activation, NEW entry, actual vendor call, or direct G.startWithTrip substitution. Historical prefixes are preserved.

Exactly one NEXT EXACT TASK: **POST-D269 INIT POST-VENDOR C.OBSERVE(FALSE) FAIL-CLOSED REPAIR INDEPENDENT AUDIT ONLY**. Follow-up NOT STARTED. STOP.
