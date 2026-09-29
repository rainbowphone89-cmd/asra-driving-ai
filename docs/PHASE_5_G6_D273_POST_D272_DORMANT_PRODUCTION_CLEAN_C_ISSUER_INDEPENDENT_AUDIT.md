# D273 — Post-D272 dormant production clean C issuer independent audit

Date: 2026-09-30 Asia/Seoul. GPT-6 Astra / Medium. Audit/documentation only.
Starting remote main independently matched `2095f77596d8e6c08c021839d2c1298724906875`. Source and inventory evidence below is pinned to that final closeout head.

## 1. Verdict, authority and exact commit shape

**A — PASS bounded. D272 dormant issuer core CLOSED bounded. Concrete source/test defect found: NO.** The private one-shot contract, isolated fixture and source-supported test obligations meet D271. This closure does not activate production startup or settle writer mediation.

Mandatory order: MASTER → PHASE → current handoff → D272 → D271 → D270 → D164 → relevant D163 ownership/no-reset/test bounds → C → C tests → KNApplication → targeted MainActivity start/delegate/callback sections. No historical SDK/custody re-audit.

| Compare | Verified shape |
| --- | --- |
| Design/base `9d6b5d0b2e62e5a4485bfd37ac523283111b9d9b` → implementation `e688cd2abb6e7c4071ba25427c6e61d948e8aadf` | ahead1 / behind0; source1, test1, docs4 |
| Implementation → docs/CI closeout `2095f77596d8e6c08c021839d2c1298724906875` | ahead1 / behind0; docs4 only; source/test0 |

Implementation paths: app/android/app/src/main/kotlin/com/rainbowphone89/asra/action/LegacyGuidanceOwnership.kt (+40/-0); corresponding src/test/kotlin/.../LegacyGuidanceOwnershipTest.kt (+182/-2); docs/ASRA_CURRENT_HANDOFF.md, docs/ASRA_TEST_STATUS.md, docs/PHASE_5_FUEL_DETOUR_CONTRACT.md (+10/-0 each); docs/PHASE_5_G6_D272_DORMANT_PRODUCTION_CLEAN_C_ONE_SHOT_ISSUER_CORE_PROVENANCE.md (+21/-0). Closeout modifies the same four docs (+7/-0 each prefix, +4/-0 provenance). Unexpected diff NO; Gradle/Manifest/workflow0. KNApplication, MainActivity, D267/D269 INIT and FIRST/NEW source unchanged.

C = LegacyGuidanceOwnership.kt; T = LegacyGuidanceOwnershipTest.kt; M = MainActivity.kt. Line numbers refer to closeout head.

## 2. Core contract audit (questions1–10,18,23–26)

| Contract | Direct evidence and verdict |
| --- | --- |
| Result | C15 contains only ISSUED/REFUSED, no payload/method authority. No production consumer maps it into Attempt, permission, receipt, active proof or reset. PASS bounded diagnostic only. |
| Production signature / canonical binding | C301–302 internal zero-argument companion method resolves private lazy dormant directly. C292 and accessor295 use that same val; calling the accessor function is not necessary to preserve identical canonical object identity. No target/token/Boolean/Android/SDK argument; no replacement. PASS. |
| Private routine / lock | C108–123 private member synchronizes on existing lock C91. Reads/writes app fields and enum values only; external callback, Android, SDK/vendor and coordinator effects0. No public/internal general-receiver promotion. PASS. |
| Bootstrap initialization | C92–93: false constructor argument → UNKNOWN + unspent; true → FREE + spent. Canonical292 and UNKNOWN fixture127 use false; isolated clean310 uses true. PASS. |
| First decision | Spent branch109–110 refuses. First unspent decision writes true at112, before predicates113–115 or either return117/120. Defensive failure remains spent. Latch occurrences are initialization93, read109 and write112 only; no cleanup/lifecycle reset. PASS. |
| Acceptance | Exactly UNKNOWN, current null, reuseConsumed false, startObserved/hostLost/lineageInvalid/ambiguousThrow/normalReturn/guidanceEnded false, lastRoute null. No D271 predicate omitted. PASS. |
| Success mutation | One ownership write: phase=FREE at119. Counting bootstrap itself, first success has two writes: spent=true plus phase=FREE. current replacement, Attempt/Identity/marker mint, history/loss clearing, cleanup and vendor effects0. PASS. |
| Refusal preservation | Already-spent refusal writes nothing; first defensive refusal writes only the decision latch. No current/phase/Attempt/history/loss mutation. PREPARED, disarmed, CONSUMED and exact owner retained. PASS. |
| Cleanup / consumed | Unchanged cleanup158–165 writes current=null and FREE only for exact disarmed PREPARED without failed-cleanup debt. It never reopens bootstrap. enter174–182 commits CONSUMED/reuseConsumed; no consumed-to-FREE path. PASS. |
| Reads / rejected UNKNOWN prepare | Accessor295, inspect267–271 and fixture ownership getter do not issue. prepare135–144 rejects UNKNOWN before Attempt creation or any write; local marker allocation does not spend latch. PASS, not permission for late production issuance. |
| SDK-free / reset | C has no imports and no Android/KNSDK/KNNaviView/KNGuidance/KNTrip dependency. No reset/clearPoison/setFree/forceFree/rearm/unconsume/newProductionRealm/processDied/reopenBaseline or realm.issueClean surface. Existing unrelated FuelInputEvidence.reset is not a C reset. PASS. |
| INIT/FIRST/NEW | No changed implementation paths other than C. Existing no-reuse transitions and dormant INIT/FIRST behavior remain unchanged. NEW BLOCKED. |

preparationDisarmed and cleanupFailed are projections of current Attempt fields (C269–270), not separate realm fields. current==null is an explicit acceptance predicate; no current attempt can have those flags at successful issuance. This explains their bound without inventing additional clearing or accepting a dirty PREPARED realm.

A dirty-but-unspent UNKNOWN realm is not constructible through the supported C transitions: prepare requires FREE; seal/disarm/cleanup/enter need the current PREPARED owner; observe needs CONSUMED; host/lineage changes require current; marker/read methods change no relevant fact. The defensive first-refusal predicate is therefore source-order evidence, not a directly executed test branch. This is sufficient for D271's expressly bounded obligation. No production corruption hook or reflection write was added or used.

## 3. Isolated fixture and trust boundary (questions11–13,19–20)

C126–129 defines an internal nested class with an internal zero-argument constructor. Its unqualified val ownership and fun issueAtStartup are default-public members within that internal type. ownership is fixed at construction to a newly allocated UNKNOWN realm; there is no target argument/setter and no access to replace the companion dormant val. The no-argument method calls the exact private routine on that fixed own realm. The factory C305–306 is internal and test-named; direct fixture construction is also possible within the trusted module, always with a fresh isolated realm and no supplied target.

This is **not a security boundary against arbitrary same-module misuse or reflection**. Source call-graph restrictions and product callers0 are the evidence. The seam is in main source but is not wired as a product reset path. Factory and direct fixture constructor occurrences were both inventoried.

Existing isolatedCleanTestRealm remains FREE and spent. Case71 observes FREE/no reuse, unchanged diagnostic and absence of issueAtStartup on the ownership receiver. It does **not** execute the private routine against the clean realm or directly observe the private latch. Its unavailable-bootstrap conclusion is supplemented by C93/309–310 and absence of an exposed receiver/foreign-target issuance API. No additional targetable seam is warranted to fabricate that observation.

## 4. Existing tests and sixteen-case matrix (questions14–17)

Full base/current test files and the complete implementation patch were compared. Removing new cases62–77 and reversing only the two case22 edits reconstructs the base file byte-for-byte. All original cases01–61 remain, no skips, removed assertions or relaxed expected states. **Test weakening NO.**

The two removed lines are exactly:
1. case22NoResetSurfaceOrProductionCleanIssuer → case22NoResetSurfaceAndProductionRemainsUnknownWithoutActivation.
2. The previous forbidden-name list ending in processdied is continued to add newproductionrealm and reopenbaseline.
The UNKNOWN and BLOCKED assertions remain. Source @Test count61→77.

| Case / T lines | Actual assertions / bounded assessment |
| --- | --- |
| 62 / 661–668 | UNKNOWN, ISSUED, then full FREE Diagnostic with every history/loss/debt false and route null. PASS; current absence/no allocation is source-derived, because Diagnostic has no current field. |
| 63 / 670–676 | First ISSUED, second REFUSED, entire diagnostic unchanged. PASS. |
| 64 / 678–687 | Issue, exact sealed PREPARED, REFUSED, diagnostic unchanged and same Attempt/identity still matches. PASS. |
| 65 / 689–699 | Enter, REFUSED, diagnostic retained, same consumed Attempt matches, reuseConsumed true. PASS. |
| 66 / 701–712 | Exact sealed attempt disarmed, refusal, diagnostic unchanged/disarmed true, entry false. PASS for disarmed no-entry debt; cleanupFailed=true is not created by this case, and preservation of that branch is source-derived. |
| 67 / 714–726 | Disarm + successful exact cleanup, FREE, refusal with unchanged diagnostic, old entry false. PASS. |
| 68 / 728–742 | Consumed end/cancel/release observations, host loss and lineage invalidation, refusal and full diagnostic retention. PASS for local lifecycle-shaped facts; no real Activity/view/timeout simulation claimed. |
| 69 / 744–753 | Distinct realm references; issuing A leaves B UNKNOWN; B issues independently; both FREE. PASS. |
| 70 / 755–770 | Fixture issue method exists once with0 args; issuing A does not issue B; foreign root preparation null; B rejects A token; B then issues. PASS combined with source exact-realm checks. B's foreign enter rejection occurs while UNKNOWN and alone would not distinguish phase rejection from token rejection; unchanged cases21/55 independently cover cross-realm tokens in clean/PREPARED realms. |
| 71 / 772–779 | FREE/no reuse, no ownership.receiver issueAtStartup, unchanged diagnostic. PASS structural + source supplement as §3; no direct clean-latch runtime assertion claimed. |
| 72 / 781–793 | Receiver/companion forbidden-name inventory; production companion issuer shape0 args; no issueClean receiver. PASS with source review. Exact JVM name matching alone would not exhaust Kotlin internal name mangling or arbitrary synonyms; repository source inventory supplies that limit. |
| 73 / 795–800 | Same canonical reference across accessors, UNKNOWN and BLOCKED. PASS; no issuer invocation. |
| 74 / 802–808 | Two calls on one fixed fixture, exactly1 ISSUED +1 REFUSED and FREE. PASS. |
| 75 / 810–819 | Consumed ambiguousThrow fact, three REFUSED, full diagnostic retention. PASS. |
| 76 / 821–829 | Same fixed fixture realm, repeat UNKNOWN reads, later ISSUED/FREE. PASS. |
| 77 / 831–838 | Valid local markers, prepare null on UNKNOWN, remains UNKNOWN, later first ISSUED/FREE. PASS; production ordering is not waived. |

case74 uses the unchanged race helper T48–61: two executor workers count down ready then await the same go latch; caller waits both ready before release, obtains both results with bounded waits and shuts down. Both lambdas reference the same fixture and therefore compete on the same C lock/private routine. Sleep0. It does not guarantee hardware simultaneity, nor need to: serialization enforces exactly one local issuance for any interleaving. It is not evidence of legitimate concurrent production bootstrap.

## 5. Repository and product inventory (questions2,11–12,19–24)

Fresh recursive final-head tree:421 entries, truncated=false, AGENTS.md0. Reference inventory fetched155 non-doc source/test/config/readme files, including all45 Android main Kotlin and all41 Android unit-test Kotlin files, main Java0; fetch failures0. Source-only secret-provider module was inspected for references without reading any runtime secret or executing it. Aliases, constructor/factory sites, method references and relevant reflective invocation paths were considered; this is bounded source evidence, not protection against arbitrary future code.

| Surface | Findings |
| --- | --- |
| issueProductionCleanBaselineAtStartup | Exactly2 textual occurrences: C301 declaration; T790 method-name reflection. Product invocation0; test invocation0; callable reference0. Reflection inspects shape and never invokes it. |
| Private routine | C108 declaration; fixed fixture128 and canonical companion302 are its only calls. |
| Isolated UNKNOWN seam | Factory only C305 definition plus tests; fixture constructor only C306 factory invocation; product integration0. |
| Isolated clean seam | C309 definition plus test fixtures; product invocation0. |
| C dormantProduction | C295 definition, test lookups only. Actual guidance product integration0. Other classes' same-named accessors are unrelated. |
| Alternate C construction | Three intentional private constructor sites: isolated UNKNOWN127, canonical lazy292, isolated clean310. No alternate production factory/replacement. |
| enterInit | HI371 declaration plus test calls; product calls0. |
| KNApplication | Unchanged; super.onCreate at9 → KNSDK.install at10. Issuer/accessor/test-seam calls0. |
| MainActivity | Unchanged; issuer/accessor/test-seam/enterInit calls0. C type references in dormant support do exist; they are not canonical issuance. |
| Raw Activity delegates |6 at M4563–4568. |
| Legacy INIT / NEW |1 /1 at M4597 /4591; separate dormant guarded INIT remains outside this legacy count. |
| Direct startWithTrip / startWithoutTrip |0 /0 across app source. |

The canonical realm is lazy and can remain unconstructed; if resolved by its read-only accessor in this unchanged product, its phase is UNKNOWN_BASELINE. No runtime SDK probe was performed. “Actual production C UNKNOWN” is the source-established default/absence-of-activation conclusion, not a device measurement.

Current M4486 destination mutation and4489 beginLaunch precede factory4507, six delegate assignments and both raw starts. M4627–4793 still contains the17 ordinary callback implementations and observation/view/UI/audio effects; dormant exact ingress is not product activation. These residues keep **production startup activation BLOCKED / writer mediation OPEN**. FREE cannot be enabled separately while those bypasses remain. Existing D271 all-writer/atomic enablement and strict-policy limitations remain binding.

## 6. Independently checked existing CI only

[Run36588510546 / job109475141928](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/36588510546/job/109475141928), attempt1. Run and job head plus checkout log match implementation `e688cd2abb6e7c4071ba25427c6e61d948e8aadf`. The fetched workflow uses unfiltered :app:testDebugUnitTest followed by :app:assembleDebug.

| Existing evidence | Actual result |
| --- | --- |
| Model interpreter contracts | SUCCESS |
| Android unit contracts | SUCCESS |
| compileDebugKotlin | Executed 15:14:50 UTC, successful unit build |
| compileDebugUnitTestKotlin | Executed 15:15:45 UTC, successful unit build |
| testDebugUnitTest | Executed 15:16:05 UTC, BUILD SUCCESSFUL in2m8s |
| assembleDebug | Executed 15:16:35 UTC, BUILD SUCCESSFUL in29s |
| Upload debug APK | FAILURE: Artifact storage quota has been hit |
| Overall workflow/job | FAILURE due artifact upload quota |

**ANDROID UNIT / COMPILE / BUILD PASS bounded; artifact upload FAILURE due quota; overall workflow FAILURE.** No separate focused run or individual XML case-result evidence is claimed. Closeout2095f775 is docs-only [skip ci], not another implementation CI. D273 new test/build/compile/CI/rerun/vendor/native/device/emulator executions0.

## 7. Closure, limits, preserved states and sole successor

D272 core CLOSED bounded, D268-F1 CLOSED bounded. INIT D252 READY bounded + D267/D269 + D270 PASS bounded; NEW BLOCKED. D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded.

Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; production startup activation BLOCKED; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO. Strict one-escape policy remains insufficient for final V1. These local tests/source facts prove no actual fresh-process startup placement, vendor idle/drain, complete writer mediation, second navigation or NEW support.

Smallest selected next prerequisite is the common production admission before beginLaunch/live-owner mutation: current source has those earlier effects before raw starts, so editing only final INIT or issuing FREE first cannot supply the required boundary. Its future design must identify canonical C/root/claim custody and preserve complete six-delegate/callback mediation as a prerequisite to atomic enablement. This audit does not design that integration, authorize enabling it, silently disable NEW or select a product policy.

**Exactly one NEXT EXACT TASK: GPT-6 Astra / Medium — PRODUCTION PRE-BEGINLAUNCH GUIDANCE ADMISSION / CANONICAL C CUSTODY / ATOMIC WRITER-MEDIATION PREREQUISITE DESIGN / EVIDENCE AUDIT ONLY**

Follow-up NOT STARTED. D273 changes only this audit and authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md, PHASE_5_FUEL_DETOUR_CONTRACT.md. Historical text retained; source/test/Gradle/Manifest/workflow/backend/contracts changes0. Commit [skip ci]. STOP.
