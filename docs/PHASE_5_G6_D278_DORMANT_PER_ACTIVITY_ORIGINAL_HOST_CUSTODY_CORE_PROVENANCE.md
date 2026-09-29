# D278 — Dormant per-Activity original host custody core provenance

Date: 2026-09-30 Asia/Seoul. GPT-6 Sol / Medium.
Starting authoritative remote main: `4ad97111c5a4d72779019b932180970de6ada399`. Previous D277 diff from `dcf40c9683b9be5ba790e40e9794f5cebb203c8d`: ahead1 / behind0, exactly docs4 only. D277 §8–9 is the frozen scope.

## Bounded implementation

One SDK/Android-free internal final `LegacyActivityHostCustody` with private constructor, trusted `attachOriginal(context, originalHost, originalOwner)`. Constructor invokes exactly one `context.hostOwner.attach(originalHost, originalOwner)`; immutable `context` and `generation` expose the exact process composition and original H generation. It never constructs a ProcessOwner or replaces its generation. Original host/owner have only two WeakReference fields; there is no process-level registry, request/core mirror, raw view/guidance/trip, SDK object or stored callback.

One opaque `ResumeInvocation` references its exact custody, with no host/O/SDK/generation/scalar value. The sole mutable facade orchestration fact is `pendingResume`, guarded by a small local lock. `clearForStart`, `clearForPause`, `clearForStop` revoke pending resume and call the same H generation's markInactive. `destroy` revokes it and invokes invalidate; no release wrapper. All four forward a transient callback only after the H-provided owner is exactly the original weak referent. Missing/foreign owner throws inside the H callback and cannot mint a normal clear receipt. The callback is not retained.

`prepareResume` publishes a fresh pending invocation identity before calling H.markInactive, then returns Prepared only if that exact invocation still owns the pending slot and H returned Applied. A later event may revoke the token even during the clear. `completeResume` consumes only that exact custody's pending token, resolves the weak original host/owner, and calls H.markActive under the same short local decision lock without an external seam. Stale/foreign/duplicate invocation never calls markActive. `abandonResume` only revokes its exact pending token; stale R1 cannot cancel R2. A successfully completed H clear of an already permanently INVALIDATED generation is idempotent at H level and may yield a transient Prepared token; completeResume still returns H's HOST_STALE_CLEARED/CLEANUP_UNKNOWN refusal, never activation. A token is not H/C/L/V/SDK authority.

Lock discipline: clear callback executes inside H's existing monitor and **outside** the facade's local lock. Completion holds local lock then calls H.markActive, which performs no owner callback. No source path holds H and then enters the local lock. Future Android adapter must serialize lifecycle entry on its original main lane; no Android lane or actual super/SDK/map completion is proved by this dormant facade. This bounded facade cannot enforce exactly one instance per arbitrary Activity globally without a registry; the future write-once Activity slot remains necessary.

No C ownership method, Pco root/call/step method, L holder method, V import/field, H release, vendor/Android import, product callback or startup issuance is introduced. Existing H, context, O, C/Pco/L/V and all existing tests remain unchanged. MainActivity and KNApplication unchanged. Product caller0; raw delegates6, legacy INIT/NEW1/1 and direct guidance starts0/0 remain.

## Deterministic tests and execution boundary

New `LegacyActivityHostCustodyTest` uses isolated UNKNOWN ProcessContext instances and fake original host/owners. Nineteen grouped `@Test` cases cover D277's 22 obligations: fixed A/B generations, initial ineligibility, exact first resume, claim retirement and clean pause/resume, sticky failed/partial clear, permanent destroy/no release, foreign token, distinct start/stop clears, external-failure abandonment, stale R1 and R2, missing weak referents, C/L state unchanged, reflection structural scope. The tests inspect H state inside exact fake clear and use deterministic WeakReference.clear() for unavailable-owner paths. Tests deliberately do not invoke global production clean issuer, SDK, Android, vendor or device. They are fake contract evidence, not Android lifecycle integration evidence.

Local Work toolchain has no gradle or kotlinc; focused/H/context/full unit/compile/assemble **NOT RUN locally**. The implementation commit is intentionally **without [skip ci]**. Record only existing exact implementation-head CI results once available; separate Android unit/compile/assemble from artifact upload and overall workflow. Do not relabel source inspection as test execution.

## Preserved state and exactly one successor

D275 CLOSED bounded; D272 CLOSED bounded; D268-F1 CLOSED bounded; INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO. Strict one-escape remains insufficient for final V1.

Exactly one NEXT EXACT TASK: **GPT-6 Astra / Medium — POST-D278 DORMANT PER-ACTIVITY ORIGINAL HOST CUSTODY CORE INDEPENDENT AUDIT ONLY**. No independent audit has been started here. STOP.
