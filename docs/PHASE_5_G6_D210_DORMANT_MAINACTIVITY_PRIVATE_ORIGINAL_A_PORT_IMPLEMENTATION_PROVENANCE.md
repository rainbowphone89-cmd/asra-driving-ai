# D210 — Dormant MainActivity-private Original-A port implementation provenance

Date: 2026-09-27. Input remote main `f77a372ef04b4113c32da42cc5c4891e9e91cfa2`; final implementation `b006252f15ce18853fce65090ec53e06985191f6`. D209 design/evidence audit is [the frozen contract](PHASE_5_G6_D209_DORMANT_ORIGINAL_A_PORT_CHECKPOINT_DESIGN_AUDIT.md). This document records bounded source and execution evidence, not product activation.

## Effective scope

Comparison of input to implementation shows exactly two paths: `app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt` (455 additions, zero deletions) and new `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOriginalAPortTest.kt` (434 additions). The MainActivity changes are imports plus inactive private state and a private non-inner `LegacyGuidanceOriginalAPort`. No old product body, actual delegate, KNApplication, Gradle, P/C/E/F/H/L/V/O or other source/test file changed.

The pair fixes the exact root/claim/key/mode and weak W/trip references. The port fixes A, uses the original pair and raw-free pending voice revision, checks the real main Looper, authenticates exact local/publication/producer/parent identity, publishes once and drops only its own endpoint. The port does not retain a callback payload or Checkpoint in a field. No new core API, lock hierarchy, ledger, token history, SDK lifecycle call, C FREE, reinit or product caller was added. The dormant tests use mocks, not SDK constructors/INIT/NEW/provider/device entry.

## Implemented seams and bounded fake evidence

| Boundary | Source behavior and selected execution evidence |
| --- | --- |
| First start | Fixed guidance/trip, copied goal/vias/config with guarded getter and iterator/toString seams; final trip reread. P/F/E/H/O fake custody reaches BOUND and original W forwarding. Getter throw and final trip replacement deny association. |
| Location | Copied primary coordinate and origin/matched presence, no raw output. Missing primary does not forward; reentrant loss during getter denies; valid copied coordinate reaches O ticket completion and exact W forwarding. |
| Delivery | 17 named exact-W callback mappings, routeChanged g-only, source-level Checkpoint before/after each W seam. Fake tests cover route families, typed references, route/progress, replacement W, and loss inside a W call preventing later presentation. |
| Presentation | Started, route/error and ended writes are individually guarded; route error fake now supplies a typed code and verifies continued endpoint lifetime. History and presentation remain separate. Terminal forwarding follows authorized O end without a new BOUND requirement in the core. |
| Voice | shouldVoice is a fail-closed Boolean view query; will uses raw-free identity revision, captured TTS/focus/utterance/recognizer and pending revision between port calls. TTS stop and recognizer/focus replacement fakes deny stale forwarding/clear. Finish only forwards exact W; no unproved local release. |
| Custody | Exact publish/drop, successor slot preservation, irreversible endpoint detach and declared-field check for A/pair/revision only. No forced-GC or full transitive retention claim. |

The dedicated file contains 14 `@Test` methods. These are representative deterministic schedules and source checks, not a claim that every D209 §11 getter/effect/reentry permutation was dynamically exercised. In particular, positive focus-abandonment under Android/Robolectric linkage, every UI widget microstep, every SDK getter, same-view reattach and bounded two-worker interleavings need independent scrutiny or later evidence. The source-level per-seam guards are separate from executed-case coverage.

Initial fixture iterations failed Android unit and one diagnostic iteration failed test Kotlin compilation; those heads are superseded, not PASS evidence. The final exact-head [run 36319008376](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36319008376/job/108619087993), job 108619087993, completed model 479/479 PASS, Android unit/compile PASS including the 14 tests, debug build PASS. Artifact upload returned `Failed to CreateArtifact: Artifact storage quota has been hit`; workflow conclusion FAILURE. Separate local focused/full Gradle runs were unavailable because the local execution server was disconnected. No artifact-quota rerun was made.

## Authority and next boundary

Original product callbacks/launch/lifecycle/listeners still use their prior path. The new private slots have no product writer/caller. Accepted-producer integration, exact view lifecycle detach, all pre-existing voice/UI writers' revision and Looper mediation, actual delegate migration and clean-baseline/app-wide once enforcement remain OPEN ADAPTER. Actual Kakao INIT/NEW synchronous callback, Android/audio/recognizer/device behavior and bounded two-worker evidence remain OPEN EXECUTED EVIDENCE. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; Fuel OFF; no C FREE, active reinit or Fuel/B/readiness change.

D210 closeout changes only this provenance and the minimum authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md. The documentation SHA is reported at completion; no self-referential SHA is embedded.

**Exactly one NEXT EXACT TASK: POST-D210 DORMANT MAINACTIVITY-PRIVATE ORIGINAL-A PORT / CHECKPOINT INDEPENDENT AUDIT ONLY.** Independently inspect the effective two-file delta, D209 seam matrix versus source and test bodies, and inherited exact-head CI. Documentation only; no source/test edit, CI rerun or product wiring. Selected, not started. STOP.
