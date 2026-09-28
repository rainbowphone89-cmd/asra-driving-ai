# D236 — Dormant accepted-final exact pair, lexical scope and assembly-compose integration retry provenance

Date: 2026-09-28 UTC.
Repository: rainbowphone89-cmd/asra-driving-ai.
Verified input: `47217ce494bccdd15af6d3bc1938d04cdf88f9d5`.
Final implementation: `efb87a262a208ec8d41dd1bacab3885837ff5474`.
Earlier intermediate `57a3530ec75dc2e95f3c7bddf73bb6ce3c0e2795` failed test Kotlin compilation because finalParentSeam placed its lambda before a trailing optional Int. The final SHA corrects that test signature; only final SHA is PASS evidence.
Verdict: **PASS bounded source/offline unit/compile/build**, artifact upload quota-only failure.

## Scope and contract

Input→final compare contains only:
- MainActivity.kt **+253/−13**, inside private dormant owner/source/result/retirement support plus one type import;
- OriginalRootLaunchCustodyTest.kt **+375/−19**.

Core source, Gradle, KNApplication, product launch/callback code unchanged. D230 sole accepted-body chronology, D234 fixed real access and D231 §8's three cleanup lessons were combined. D232 Shadow and D231 static interception are superseded; neither is present.

The genuine final S handler first passes existing R1 final eligibility, then sets finalVisiting for the same stack. acceptedFinalBody increments acceptedCount once as a diagnostic visit, fixes its original cap/P/key/claim/binding/early/A/O/W/trip/canvas/root/mode/access and refuses occupied pair/scope/endpoint slots. It constructs the exact weak-W/trip OriginalPair and AcceptedLaunchScope, publishes pair then scope, activates scope, and calls P.claimAssembly once with no external getter between publication and claim. A refused claim closes only its own scope/pair, never remints or reads. Source and OriginalAPort are invocation-local; scope.composing brackets the one synchronous HI.compose call.

The private AssemblySource binds P's exact expected PreparationView and assembly claim, tests pre-read freshness, invokes **guidanceAccess.read() at its sole owner call site**, and independently retests the same exact owner/cap/P/key/claim/binding/early/A/O/W/trip/pair/scope/H CURRENT/O pending/L/V/physical parent after read. It holds neither owner nor O monitor across external calls. Null/ordinary throw/loss fails closed. matches checks the same candidate/expected/bound/assembly/raw reference identities and fresh originals without rereading. consumeCapture checks the same candidate once, verifies freshness and P's live assembly before the owner-local lock, then atomically records rawConsumed and severs capsule. The old cap raw fields clear outside the lock; no rollback if HI later refuses. Pair/scope carry weak raw references. One returned KNDriveGuidance becomes the candidate guidance; the access itself remains stateless. This is bounded single-owner source authority, not an SDK-global atomic lease.

Result handling:
- Refused and FailedPreSeal: no fabricated returned binding or endpoint; exact local close/no-entry retirement.
- SealedNeedsCleanup(binding): exact binding is stored as raw-free denied obligation; cleanupUnresolved records incomplete proof. No fake E receipt or C FREE.
- Attached(endpoint): exact endpoint and binding are adopted before another external seam; selected slice synchronously calls detach(PRE_ENTRY_FAILURE) before scope close, never installs/arms/enters.
- Reserve unknown: core exceptional decision is inherited; no binding fabrication or retry. The test models TERMINAL/RESERVE_UNKNOWN because there is no deterministic allocation-failure seam.

Disposition is **not slot erasure**. detach true confirms bounded raw disposition; a surviving exact A slot may then be conditionally cleared as stale field cleanup. detach false/ordinary throw retains the exact composeEndpoint obligation and cleanupUnresolved, with no automatic retry. endpointDisposalAttempted prevents repeated fallback attempts. Retire discovers an own published endpoint when a result could not be returned, and attempts any previously unattempted owned endpoint before H/O. Returned composeBinding is never unconditionally nulled, even after disposal; it is typed denied/retained bookkeeping, not future permission.

Retirement no longer returns early when capsule is null after transfer. It retires the exact gate/continuation/commands/P, disarms the own C attempt, publishes/drains existing exact H debt under inherited-O rules and conditionally clears its own custody slot using weak original A. Nested finally closes composing/active and exact own pair/scope fields even if disposal fails fatally; fatal exceptions propagate, while ordinary detach failure remains an unresolved obligation. Foreign/successor slots are preserved. Endpoint disposition precedes H/O cleanup. Existing R3 debt/drain, R5 returned-result adoption, R2 execute-only worker, R1 final freshness and R4 attachment transaction bodies are preserved. This does not assert all cleanup obligations resolved, C FREE, root settlement, full SDK slot cleanup or GC freedom.

## Deterministic evidence and test migration

The prior 70 bodies become 85 tests: 15 appended. **66 of 70 bodies are byte-identical**. The exact four updated/replaced bodies are:
1. #53 finalBaselineReadsParentOnlyTwiceAndAcceptsOnce now asserts two original final parent reads plus one accepted-source pre-read (three total), one guidance fake read and no duplicate reissue; the final original post-parent denial tests #54–59 remain unchanged.
2. #60 productionFactoryFixesRealAccessWithoutCallingGetter uses createViaOuterFactory and inspects real singleton without starting it.
3. #66 now asserts create read0, accepted capture read1, retirement adds read0.
4. #70 now asserts accepted diagnostic count1, null capture/pre-seal, lexical exact close, no endpoint and one read.

The fixture's default create uses its local GuidanceFake Proxy through exact private Companion.create with the current exact attachment record, retaining Activity lane/attachment/W/H/L/V/root/P preparation validation. Prior #1–59 therefore retain custody assertions but now run with a fake guidance transport; they are no longer normal outer-factory test evidence. The separate createViaOuterFactory covers fixed RealAcceptedGuidanceAccess identity without invoking its read. No private constructor bypass, global fake controller, real SDK getter, Shadow, static mock, new dependency, device or provider.

Fifteen appended tests cover: genuine positive P RUNNING witness at read, exact pair/key/root/claim/mode/weak W/trip and active/composing scope, one fake read, P TRANSFERRED, rawConsumed/old cap clear, one-way publicationUsed, actual HI Attached publication and confirmed synchronous disposal before local close; occupied pair/scope/endpoint preservation and read0; preclaimed P refusal; ordinary throw and null pre-seal; synchronous O-trip mutation rejected after one read; pre-publish and post-publish H loss with no raw rollback; modeled detach false/ordinary throw retaining exact endpoint and closing local scope with one attempt; fallback disposal before H debt drain; modeled capsule-null retirement; exact returned binding retained; foreign/successor preservation; later diagnostic non-reissue; and explicit modeled reserve-unknown denial. Critical fake/mocked callback witnesses are asserted outside the callback. Test-only modeled endpoint/phase seams are not claims of native failures or actual allocation failure.

R1–R5 remain **CLOSED bounded**. No new accepted callback async, installFresh/armFresh, delegate setter, ownership.enter/C.enter, INIT/NEW, cleanupSucceeded, noEntryCleanupReceipt, C FREE or root settlement is added. Product caller and real driver remain absent.

## Exact final CI and evidence boundary

Final [run36381177466/job108797071378](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36381177466/job/108797071378), attempt1 checks out `efb87a262a208ec8d41dd1bacab3885837ff5474`. Model interpreter **479/479 PASS**. Production/test Kotlin compile, Android full `:app:testDebugUnitTest` and `:app:assembleDebug` **PASS**. APK upload **FAIL** solely due GitHub artifact storage quota; overall workflow FAILURE. No quota-only rerun. The compact Gradle log does not enumerate an Android test total; 85 is source test count under a successful full-unit task, not a fabricated log count.

Boundary limits: tests qualify this dormant exact fake path, not real KNSDK/native behavior, physical attachment, arbitrary scheduling/GC, six-slot cleanup receipt, actual reserve allocation failure or active product entry. A modeled failed detach retains unresolved exact endpoint identity; this is truthful debt and no entitlement to retry/install. D230 chronology and D231 exceptional obligations continue to govern review.

Fuel OFF; planning_dispatch=false; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED. Product pair/scope/compose/endpoint/install/arm/entry0; INIT/NEW0; C FREE/root settlement0.

**Exactly one NEXT EXACT TASK: POST-D236 DORMANT ACCEPTED-FINAL EXACT PAIR / LEXICAL SCOPE / ASSEMBLY-COMPOSE INTEGRATION RETRY INDEPENDENT AUDIT ONLY.** Selected, not started. STOP.
