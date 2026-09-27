# D194 — Dormant exact view-attachment identity / lifetime core provenance

Date: 2026-09-27 KST. GPT-6 Sol / Medium. One dormant implementation and deterministic fake-test slice.

## 1. Result and exact scope

**Implementation PASS bounded by source, deterministic fake tests and exact-head CI unit+compile evidence.** Initial remote main exactly `4ffe7be7dd842436324d610f8385857b1a87aa07`, with checked ancestry `40c1e34a3752fb94862be3270dc61159ce8e695a → ad4c223fa4ffdfa2ca926aad58ad8ee11ec2b627 → 500d5fac3e1fa807e5a5161c55175dca90e4e255 → 4ffe7be7dd842436324d610f8385857b1a87aa07`. D193 changed exactly its audit and three authoritative docs. No preexisting V file or AGENTS.md in the untruncated tree. Required documents, H/L and M read in order. M is read-only.

Initial implementation commit `2f6d458c9fc86ced56b49323213c63bf0fb2122d` adds exactly two files. Its run36292577643/job108545358957 reached the Android unit test compilation step and failed because the test-only nested FakeA invoked the outer test class's `attached()` helper (initial test line211 unresolved reference); no build/upload succeeded on that initial SHA. The one-file test correction `ba965281494b47e52df42e9b103cb43268695c29` handles the CommitResult inside FakeA. The effective D193→final implementation-head delta remains exactly the following two added files:
- `app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyViewAttachmentIdentity.kt` (**V**)
- `app/android/app/src/test/kotlin/com/rainbowphone89/asra/action/LegacyViewAttachmentIdentityTest.kt` (**VT**).

Every preexisting blob, including H/L and tests, MainActivity, KNApplication, C/E/O/F, adapter/coordinator/B, workflow/model/version and historical documents, remains byte-identical. A new SDK-free decision core exists; no actual view attachment, SDK callback or runtime authority was introduced.

## 2. Source contract and state proof

V61–63 contains **exactly three instance fields**: one private `lock=Any()`, one nullable `pending: Attempt` and one nullable `current: Token`. No phase, destroyed bit, registry, history, counter, global owner or raw slot. IDLE=null/null; PENDING=P/null; ATTACHED=null/T. V66–125 has no transition publishing pending and current together.

Both nested, non-inner final handles retain exactly three immutable typed references: owner V, LegacyHostGeneration and LegacySdkLineageHolder.Lineage (V10–44). Constructors are private, stateless internal issue helpers construct only. `Attempt.issueToken()` copies its H/L to a fresh Token only after V's exact pending/owner check at V86; constructing a handle alone never makes it current. `===` governs owner, pending/current, H and L. Forged same-module handles with identical binding are refused (VT281), as are foreign-core handles (VT269). No scalar, equals/hashCode, raw View, Activity, Context, SDK, endpoint, callback or Attempt reference in Token.

The bounded results are BeginResult.Begun(exact P)/Blocked, CommitResult.Attached(exact T)/Refused and AbortResult.ABORTED/REFUSED, RetireResult.RETIRED/REFUSED, InvalidateResult.INVALIDATED/ALREADY_EMPTY. No diagnostic API or nullable dual-payload mutation result.

| API and source | Exact transition / refusal |
|---|---|
|beginAttachment V66–76|Under sole lock, pending first refuses without allocation/mutation; otherwise allocate P and Begun, then clear old current and publish P together. Replacement T is stale before return/physical removal; failure cannot restore it.|
|matchesPending V79–82|Read-only owner + exact pending + stored H/L identity snapshot. No H/Holder call.|
|commitAttached V85–94|Exact owner and pending P only. Allocate T/Attached before clearing P and publishing T in same lock. Foreign/stale/duplicate Refused with mutation0.|
|abort V96–99|Exact P clears pending to IDLE; old/foreign/duplicate Refused and newer P/T untouched.|
|currentToken V101|Synchronized T/null snapshot, not a lease.|
|matchesCurrent V104–107|Read-only exact owner/current/H/L snapshot; does not query H or Holder.|
|retireExact V110–113|Exact T only; old delayed T cannot clear newer P/T.|
|invalidateOwnerInterval V120–125|Fresh trusted owner operation clears pending and current atomically, or ALREADY_EMPTY; stale P commit refuses. The source warns that delayed cleanup must instead abort/retire exact handle.|

Construct accepted objects before state publication under the lock. Only local allocation/reference checks and state mutation run there; no function-taking V API, callback, IO/log/wait/post, external code or nested core lock. No H.ProcessOwner/H query or Holder query. One private V lock → local state → release, so no V→H/L/C/E/O/F/endpoint cross-core lock edge. Kotlin method thread safety does not permit off-main product UI mutation.

**Retention qualification:** a held P/T strongly holds typed H and L. H has weak host/O wrappers and may have bounded SDK-free claim/root marker state; L holds its owning Holder and bounded process identity state. V itself holds at most one P or T and retains no stale list. A stale caller-retained T can keep V plus its current handle reachable; this per-owner graph is still constant-size. Do not claim transitive H is an empty marker or global vendor retention is bounded. Source/reflection VT610 and repeated interval VT639 support this bound; reflection alone is not a transitive proof.

## 3. Fake physical placement and adversarial outcomes

VT11–255 implements **test-only** Evidence (real dormant H/L tokens with fake host/owner), FakeA, FakeView/Canvas, exact private raw/Token pair, fake lane and non-reentrant busy guard. No Android/SDK import in V or fixture. FakeA.install reports attachment only after add, exact parent reference, H/L/pending rechecks, raw publication and commit; map resume is separate. It holds busy through external callbacks/abort/cleanup/final publication and releases in finally. Logical loss clears V immediately even during an external fake add; nested physical installation refuses while busy. These test constructs do not exist in product.

Physical fake assertions are deliberate modeled assumptions, not evidence that Android view.parent, Activity main lane or vendor callbacks already obey them. Core accepts trusted reported evidence; it cannot verify canvas membership or caller freshness. Fake H effect and Holder.matchesCurrent are performed **outside V**, and do not add source dependencies or production wiring.

Key cases:
- VT440 loops six after-begin failure stages, and explicitly tests BEFORE_BEGIN leaves old authority intact; known failure aborts exact P, no T or old restoration. Cleanup failure does not mint a Token. It does not inject a VM/OOM failure.
- VT482 intentionally leaves stale raw after placeholder. Raw reference survives; Token is absent/stale, guarded use and fake endpoint assembly refuse. Current M1125 publishes before add, M1149 removes without clearing naviView; D194 leaves that **real source defect unchanged**.
- VT513 pause/host loss with same H object and same physically present raw view; fresh rebind allocates T2, old T1 remains stale. VT522 does likewise with a distinct H reference. This is attachment identity only, not guidance/SDK reuse authorization.
- VT535 invalidates old L/current/pending and binds a later L only to fresh P/T. Active reinit is only a fake; D191 product support still does not authorize live active reinit.
- VT581 invalidates P inside fake add and refuses nested raw install while busy; outer commit fails and later new install is independent. VT599 records that an already-entered fake effect occurred but no next effect/publication follows loss. No core cancellation can undo that entered effect.
- VT391/414 pair both deterministic commit/abort and commit/invalidate orders with actual accounted races. Commit-first then invalidate may produce two successful API results, but final T is stale; invalidation-first refuses commit. VT381 tests actual two-begin one winner. The fixture does not claim scheduler fairness or deterministic acquisition order in an uncontrolled race.

## 4. Complete D193 T1–T47 evidence map

VT anchors are test methods at the immutable implementation. Groups are requirements, not one method each. The 28 @Test methods combine dynamic fake outcomes and the V source proof identified above.

| Group | Actual test / source support |
|---|---|
|T1–T5|VT256 fresh/null, exact begin, pending Blocked, commit and current exact; V66–107|
|T6|VT269 foreign Token refusal|
|T7|VT323 stale and VT269 foreign Attempt; VT281 same-module forged Attempt|
|T8|VT256 duplicate commit; V85|
|T9–T10|VT296 exact abort, later fresh P, duplicate/stale refused|
|T11–T14|VT309 old T retired at begin, abort no restore, T3 distinct, old false; V66–76|
|T15|VT504 same fake raw object with distinct token; VT513 rebind same object|
|T16|VT458 fake physical remove observes stale old T before removal|
|T17|VT482 placeholder with deliberately stale raw field, zero authority|
|T18|VT440 construct/after-begin/remove/add/parent/after-raw failures, BEFORE_BEGIN qualification and cleanup-failure; FakeA.install VT143–195|
|T19|VT391 both sequential orders + actual commit/abort race|
|T20|VT417 both sequential orders + actual commit/invalidate race, final idle|
|T21|VT323 invalidated P1 later refused while P2 survives|
|T22|VT513 host pause invalidates T immediately|
|T23|VT513 same-H reactivation; VT522 distinct-H rebind, both new T|
|T24|VT535 lineage loss invalidates current and pending|
|T25|VT535 fresh L requires fresh P/T|
|T26–T27|VT351 wrong typed H and L do not match P/T|
|T28–T29|VT492 raw without current paired T and current T with wrong raw refuse|
|T30|VT369 snapshot then invalidation/new Token, old fails fresh match|
|T31|FakeA private Pairing VT74–91, V has no raw/global map; source qualification|
|T32|VT550 new A/V rejects old P/T; VT269 foreign core|
|T33|VT610 structural reflection + V full source, H/L transitive qualification §2|
|T34|VT610 exact instance fields + VT639 repeated cycles; V61–63 source|
|T35–T36|V complete API and one-lock source proof; fake external reentry VT469/578 occurs only after V methods return. Reflection is supplemental, not lock instrumentation.|
|T37|VT381 actual two-begin race with one Begun/one Blocked|
|T38|VT337 repeated retire/refusal and ALREADY_EMPTY, newer T immune|
|T39|VT550 fake destroy closes pending/current/pair/raw, new-A isolation; V has no destroyed bit|
|T40–T41|VT482/489 fake assembly refuses missing/stale V and requires raw/H/L/root/claim facts|
|T42|VT482 intentional stale naviView analog and guarded rejection|
|T43|VT458 retirement before remove; VT469 pending nested begin Blocked and nested raw guard refusal|
|T44|VT504 same object physical remove/readd distinct T|
|T45|VT563 map-resume failure leaves current T until optional placeholder retires before remove|
|T46|VT572 off-lane fake refusal; VT581 busy reentry+loss; VT599 entered effect/next effect. No Looper or guard field in V.|
|T47|VT223–253 race helper: ready/go, attempted/completed=2, separate slots, first Throwable propagation, failing ready/go/join timeout, finally go release, bounded joins/no live worker/no sleep. One race does not establish both orders; VT391/417 include deterministic orders.|

**Evidence limits:** VT's H/L freshness and canvas observations are fakes, not Android physical proof. Test-only pair/guard cannot prevent future unmediated product writers. Source proves absence of external work/cross-core calls inside V lock; no dynamic private-lock exposure is added. Atomic result snapshots can become stale after return; a caller must recheck at every future actual effect boundary. Fatal allocation/VM failure has no recovery promise. No actual SDK/provider/view operation, callback ingress, current/synthetic S or device evidence follows.

## 5. Verification, counts and product state

Actual V tests: **28 @Test**. Fresh static @Test inventory after implementation: Support34, Holder27, Settlement27, helper18, O24, H42, C46, E36/C·E82; Android **730** (702+28), relevant **685** (657+28), unrelated Fuel **45** (9+36). Static annotation counts are not CI's separate executed test count.

Local focused V/H/L, full Android unit and debug build: **NOT RUN**; execution workspace has Java but no Gradle/kotlinc/Android SDK or complete local checkout. No local PASS is claimed.

CI exact implementation `ba965281494b47e52df42e9b103cb43268695c29`: [run36292727528](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36292727528), job108545773416, attempt1. Retrieved completed run/job and decoded job log afresh. Checkout fetch/log prints the exact SHA. Model contracts479/479 PASS,0 FAIL; `:app:testDebugUnitTest` PASS/BUILD SUCCESSFUL; `:app:assembleDebug` PASS/BUILD SUCCESSFUL. Artifact upload FAIL, exact log `Failed to CreateArtifact: Artifact storage quota has been hit`; run completed FAILURE. No quota rerun. CI unit task success establishes compilation/execution of the final 28-test file as part of the full Android suite, but the log does not enumerate each method separately. Static 730 is annotation inventory, not a separate CI test-total line.

**SOURCE / OFFLINE TEST / CI UNIT+COMPILE PASS bounded; overall workflow FAILURE due artifact storage quota.**

Structural product scan at implementation: V class exists with typed dormant V→H/L references, actual app product caller0; M/A V refs0/0; HostIngress/proxy0/0; production Holder/Support instance0, Support app caller0, C/E/F app callers0/0/0. Raw callbacks17, direct Activity setters6, INIT/NEW1/1, direct SDK starts0/0, factories M3+dormant B1=4. Ownership UNKNOWN_BASELINE, no-reuse NOT ENFORCED, app-wide once OPEN / NOT ENFORCED, SDK idle NOT PROVEN. G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; planning_dispatch=false; Fuel OFF; version0.5.21/code50. Source has no MainActivity/KNApplication V field, raw pair, busy guard, naviView fix, SDK use, HostIngress/proxy, delegate/endpoint, Holder/H mutation or new production FREE.

## 6. Closeout and one successor

D194 closeout changes exactly this provenance and minimum authoritative prefixes in ASRA_CURRENT_HANDOFF, ASRA_TEST_STATUS and PHASE_5_FUEL_DETOUR_CONTRACT. D179–D193 historical docs and MASTER/PHASE/DECISIONS stay untouched. Closeout commit uses [skip ci], then remote main and exact scope/content are reverified.

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — POST-D194 DORMANT EXACT VIEW-ATTACHMENT IDENTITY / LIFETIME CORE DESIGN / EVIDENCE AUDIT ONLY.** Review this source and fake evidence independently. Do not begin next task or product wiring in D194. STOP.
