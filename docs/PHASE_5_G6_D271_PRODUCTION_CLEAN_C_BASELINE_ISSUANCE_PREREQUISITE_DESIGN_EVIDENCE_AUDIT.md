# D271 — Production clean C baseline / issuance prerequisite design and evidence audit

Date: 2026-09-29 KST. Model/task: GPT-6 Astra / Medium; design/evidence audit only.
Starting remote main independently matched `ce9425a3f4e7cfab6364480a927ce2a6e3037a8c`. All current source reads use that immutable head.

## 1. Verdict and separate readiness

**A — DORMANT ISSUER DESIGN READY.** Narrow SDK-free issuer support can be implemented and tested without connecting a product caller. **Dormant issuer implementation READY / YES. Production startup issuance activation BLOCKED / NO. Atomic enablement with complete product start/delegate/callback mediation remains required / YES.** No source is implemented here, and production C stays UNKNOWN_BASELINE.

Required reads completed in order: MASTER, PHASE, current handoff, D270, D166, D164, D163. Current KNApplication, C, manifest and targeted MainActivity/inventory reads follow. D270's accepted INIT/FIRST/custody bounds are inherited, not re-audited. No SDK bytes, external vendor search, runtime probe or CI run was used.

D166's old missing proxy/ingress *design* is no longer the whole blocker: bounded dormant proxy/slots/FIRST/preparation/recovery/INIT support now exists. Their existence does not mediate the still-reachable raw product paths. Therefore D166's distinction between landing dormant support and enabling production issuance still applies.

## 2. Fresh-process source evidence and placement (questions1–2)

Current KNApplication.kt7–11 has no fields with effectful initialization, custom attachBaseContext or startup helper: onCreate executes super.onCreate() at9, KNSDK.install(this, "$filesDir/knsdk") at10, then logging. Its companion only holds a constant TAG. onTerminate calls vendor termination later; it is not clean evidence.

Current app manifest selects .KNApplication and one launcher .MainActivity. App-declared ContentProvider0, Service0, Receiver0, alternate android:process0, custom initializer0. The two queries entries are visibility declarations, not app services. The untruncated tree contains no AGENTS.md or other app manifest/source-set override; all45 main Kotlin files were fetched and scanned (main Java0). No app initializer or static/init block invokes an app guidance start: matching init blocks validate data invariants; the two raw product start sites are in later MainActivity UI delivery. KNApplication has no guidance producer field initialization. No app source-defined earlier producer was found.

**Earliest selected truthful ASRA-controlled issuance point: immediately after KNApplication.super.onCreate(), before KNSDK.install.** This remains a bounded source contract for a fresh actual process, not proof that every dependency/merged-manifest/vendor initializer is absent or pure. Dependency initializers, framework internals and remote work were not inspected. Future enabled-build review must revalidate topology and earlier app-owned producers; unproved earlier app guidance means fail closed.

CLEAN means only: this fresh ASRA process has no prior app-owned guidance attempt/owner at this issuance point. It does not mean SDK/network/provider/factory idle, KNSDK initialized, no guidance object, no vendor-internal work, async drain, B permit or readiness. SDK init success is neither needed to issue this baseline nor allowed to reissue it. L/H/V can be absent at issuance; they are required later before prepare/entry.

## 3. Current C and canonical lifetime (questions3,6,8)

Ownership91 initializes production UNKNOWN_BASELINE; prepare106–115 requires FREE. Ownership263–270 defines one lazy canonical dormantProduction() and an explicitly isolated clean test factory. Production clean-promotion API currently **NONE**. UNKNOWN cannot honestly prepare today.

Freeze **one production process → one canonical C**, always the object returned by dormantProduction(). Issuance promotes that object in place. It must not construct/reassign a second production realm, use isolatedCleanTestRealm, create an Activity realm, or replace a realm on SDK reinit. No persisted token/import or same-process reset is introduced.

If startup first accesses the lazy singleton, construction must complete as UNKNOWN, then the narrowly placed issuer may perform UNKNOWN→FREE. Reading the accessor/inspect before issuance is not itself contamination: no guidance attempt is made and state stays UNKNOWN. A rejected prepare on UNKNOWN also creates no lease and does not itself prove vendor escape. However an unexpected pre-bootstrap product mutation/prepare path violates the approved ordering and requires the enabled integration to keep admission closed; a null result cannot certify that surrounding raw effects did not happen. Marker allocation is not clean evidence. The proposed issuer cannot discover historical raw SDK calls: it relies on audited placement and all-writer mediation, not a caller-supplied Boolean.

Activity recreation, Activity B, SDK reinitialization/release, view replacement, guidance end, stop/cancel, timeout and weak-reference loss never reissue. CONSUMED never returns to FREE. Existing cleanupSucceeded accepts only the exact disarmed PREPARED no-entry lease with no cleanupFailed debt; it retires that lease to FREE in the **same previously clean realm**. It does not reopen bootstrap or prove external cleanup by itself. D250 recovery/slot cleanup alone is not a new full-release receipt. Actual process death removes the old in-memory domain; a distinct actual new process may establish its own baseline under the same preconditions. No process-restart UX, secondary-process workaround or D264/D265 vendor premise is approved.

## 4. Selected minimal API and authority (questions4–7,18)

DESIGN ONLY; no API below exists in this commit.

Compare three shapes:
- Public/general receiver markClean(): reject; arbitrary realm/late clean assertions are too broad.
- Opaque bootstrap token: can encode identity/one-use but adds mint/custody surfaces; the token itself cannot prove fresh startup.
- **Select a companion-controlled, narrow internal startup-only seam**, consistent with D166's trusted same-module integration boundary. No general capability subsystem is needed.

Freeze production entry name/signature:
`LegacyGuidanceOwnership.issueProductionCleanBaselineAtStartup(): BaselineIssueResult`
with result enum `ISSUED` / `REFUSED`.
The seam is internal, has no realm/token/Boolean/raw object/Android/callback argument, and resolves only the existing canonical dormantProduction(). The actual realm mutation routine is private, not a publicly callable receiver extension or force-free function. Accessor lookup remains read-only and never issues implicitly.

Private per-realm bootstrap decision state is constant-size, initialized unspent only for an UNKNOWN realm. Under the existing C lock, with no external calls:
1. Refuse if the bootstrap decision was already spent.
2. Irrevocably spend the decision on its first attempt, including refusal.
3. Accept only UNKNOWN_BASELINE, current==null and reuseConsumed==false; defensively require untouched history/loss facts.
4. On acceptance set phase=FREE only, return ISSUED. Do not mint an Attempt/Identity, clear flags, allocate markers, change existing owners or run cleanup.
5. On refusal preserve all ownership phase/history/current facts and return REFUSED; the decision stays spent.

The existing clean-test factory starts FREE with bootstrap already unavailable. Cleanup never clears the decision. FREE/PREPARED/CONSUMED cannot promote; no new ownership Phase is introduced. Two racing issuer calls serialize: at most one ISSUED. Production enablement is still startup/main-sequence only; race tests prove local one-shot mechanics, not legitimate concurrent production issuance.

Only the future reviewed KNApplication site after super and before install may call this seam. In the next dormant slice its caller count is **0** in KNApplication/MainActivity and the reachable product. Source call-site restrictions and one-shot state are the authority boundary; Kotlin internal visibility is not a security boundary against arbitrary same-module code or reflection. The core does not use wall-clock/stack inspection to guess startup. A first late call is prohibited by the integration contract and must be absent from the audited call graph; the method alone cannot certify when it was invoked. Exact placement, canonical identity, absence of earlier producers, zero alternate calls and no later reopening are the evidence.

Failure policy: REFUSED or any failure of the bootstrap sequence keeps **production guidance admission closed**, with no second same-onCreate call, Activity retry, post-install retry, delayed job or SDK-init retry. No fallback to raw starts/test realm/new realm is permitted in an enabled integration. A refusal after an already issued FREE/PREPARED/CONSUMED state does not reset it or falsely relabel it UNKNOWN; the invocation grants no new authority, and the erroneous bootstrap sequence cannot open product admission. Ordinary SDK initialization retry is a separate lifecycle question and never an issuance retry. If the sole startup site is skipped, UNKNOWN persists; no late repair call is allowed. An exception before canonical construction completes supplies no clean receipt and likewise has no automatic retry.

This is implementation-ready local behavior under a frozen trusted caller contract, not a runtime detector of unknown historical bypass.

## 5. Raw bypass inventory and meaning (questions9–10,12–14)

M = current MainActivity.kt. Counts are invocation/assignment sites, not declarations or mentions.

| Surface | Current count / location | Meaning |
| --- | --- | --- |
| Raw direct Activity delegates | 6, M4563–4568 | guideState/location/route/safety/voice/cits each assigns this@MainActivity, outside C/E |
| Legacy INIT | 1, M4597 | raw view.initWithGuidance in ordinary product path |
| Legacy NEW | 1, M4591 | raw view.guideNewDestinations in same path |
| Additional dormant INIT expression | 1, SdkInitEntry29 | guarded typed implementation; not a second active product caller |
| Direct app KNGuidance.startWithTrip / startWithoutTrip | 0 / 0 | SDK descendants not counted as app call sites |
| enterInit product calls | 0 | HI371 declaration only; no MainActivity call |
| C.dormantProduction product calls | 0 | definition only; MainActivity/KNApplication calls0 |
| isolatedCleanTestRealm product calls | 0 | no product use as baseline/reset |
| Alternate production C construction | 0 | only private canonical UNKNOWN plus isolated test constructor definitions |
| External main Attempt field writes | 0 | sealedIdentity/disarmed/cleanupFailed assignments remain C-local |
| Additional SDK slot assignments | 6 proxy + 6 null in SdkSlotPort47–65 | dormant authenticated install/own-cleanup support; not six additional raw Activity installs |

MainActivity **does** now have C type/import/parameter references in dormant custody support; “product accessor callers0” must not be mislabeled “all C references0.” Other classes' dormantProduction methods are unrelated coordinator/B accessors and are not C callers.

M4444 and4459 feed startGuidanceWithGoalPoi4462. It mutates activeDestinationName4486, O.beginLaunch4489 and UI before Thread4506 / factory4507; route submission4533 queues the final UI path. That path resolves sharedGuidance4553, writes six delegates, then directly calls INIT/NEW with no canonical C admission. Late insertion only at the vendor expression would not mediate earlier launch/owner mutations.

Inventory also checked aliases/method references and reflective paths. No additional named start alias/reflection writer was found. M2195–2234 reflects zero-argument POI getter prefixes/toKNPOI; M2334–2385 filters zero-argument diagnostic getters/return types and invokes them, without an explicit path to these parameterized guidance starts. M764 invokes a supplied dormant body, not a newly found SDK start producer. This is source reachability evidence; arbitrary vendor getter purity and vendor-owned internal starts are not asserted.

**Why activation NO:** if C is issued FREE while the raw route remains reachable, M4591/4597 can escape guidance without consuming C, and six direct delegates can bypass epoch/callback authority. A later guarded path could still see FREE, contradicting clean/no-reuse accounting. Existing pending-launch checks are not C admission. Hence production issuance and complete start/delegate/callback mediation must be enabled atomically in one reviewed build; no intermediate FREE+raw-writer build is valid.

Residual writer mediation means integration of the common product admission before launch/factory/owner mutation, canonical C and exact root/claim/L/H/V relations, controlled six-slot epoch ownership, actual callback forwarding checks, reviewed INIT entry and elimination of raw start fallbacks/aliases. It also retains lifecycle/cleanup/currentness bounds. No silent NEW disable or NEW→INIT substitution is authorized; product handling remains a separately approved boundary.

Closed bounded support retained: D242 options, D245 matcher, D247 freshness, D250/D251 recovery/no-entry custody, dormant proxy/slot ownership and FIRST composition, D252/D267/D269/D270 INIT. These do not close whole-product writer mediation, clean issuance activation, SDK drain/reuse or V1 policy.

Select sequence A at design level: dormant issuer core/tests → independent audit → separately reviewed writer/product mediation → final atomic startup enable only after all gates and policy authorization. Only the first implementation slice is selected below, not this whole sequence as parallel tasks.

## 6. Future source regression gates (question12)

Before production enablement require semantic source inventory, not only regex counts:
- issuer product caller exactly1, only KNApplication's approved immediate post-super/pre-install location; duplicate/late callers0;
- during dormant implementation, issuer product callers0 (including KNApplication/MainActivity); actual runtime realm remains UNKNOWN;
- isolatedCleanTestRealm and any new isolated bootstrap fixture product callers0;
- alternate production realm constructors/replacements0; no new clean-production factory;
- external product Attempt field writers0, no reset/forceFree/reopen path;
- raw reachable start/delegate/callback bypasses0 under the enabled contract, with aliases/helpers/reflection and topology rechecked;
- accessor reads never issue; all product consumers use the same canonical realm.
No CI gate or source gate is implemented here.

## 7. SDK-free deterministic implementation matrix (question17)

Use a narrowly named **isolatedUnknownBootstrapForTest()** fixture creator, internal and explicitly test-only, if required. It owns one distinct UNKNOWN simulated realm and exposes its fixed ownership plus a no-argument issueAtStartup operation using the same private decision routine. It must accept no target realm, token, clean Boolean or production singleton; it cannot replace/promote canonical production C. Do not mutate the global production singleton during unit tests. Existing isolatedCleanTestRealm remains unchanged as an already-clean, issuance-unavailable fixture.

These are future test obligations, not executed results:

| # | Scenario | Required evidence |
| --- | --- | --- |
| 1 | Isolated production-like UNKNOWN → exact simulated startup issue | ISSUED, same object FREE, no Attempt/history/SDK effects |
| 2 | Second call in FREE | REFUSED; original facts retained |
| 3 | Issuance after legitimate PREPARED | REFUSED; owner/identity unchanged |
| 4 | Issuance after CONSUMED | REFUSED; consumed/reuseConsumed retained |
| 5 | Disarmed PREPARED before cleanup | REFUSED; cleanup debt not erased |
| 6 | Proven no-entry cleanupSucceeded | same realm FREE; issuer still REFUSED, old token inert |
| 7 | Activity/reinit/view/end/cancel-shaped operations | no issuing entry on those APIs; phase/latch not reopened |
| 8 | Distinct simulated process2 | its own UNKNOWN→FREE once; process1 unchanged |
| 9 | Foreign realm/token | issuer has no foreign target/token input; two fixtures issue only their own realms; existing foreign Attempt/marker operations refused |
| 10 | Existing clean-test realm | starts FREE, cannot claim new bootstrap issuance; product caller inventory0 |
| 11 | API surface | no reset/forceFree/newProductionRealm/public receiver promotion; no Android/vendor/raw object/callback dependency |
| 12 | Dormant production inventory | issuer and isolated fixture product calls0; accessor repeatedly returns same UNKNOWN canonical object |
| 13 | Two-thread duplicate issuer | exactly one ISSUED; no sleep/vendor execution |
| 14 | Refusal repeated after spent decision | REFUSED again, phase/history unchanged; additionally source-review that any defensive first-decision rejection spends the decision before returning |
| 15 | Accessor/inspect before issuance | UNKNOWN unchanged; later exact fixture startup may issue once |
| 16 | Rejected UNKNOWN prepare | no lease/phase change; not falsely recorded as vendor escape; does not waive product ordering precondition |

No bootstrap capability token was selected, so do not invent a token parser/mint API just for case9. Foreign-target exclusion is structural plus isolated-fixture/reference tests. Actual Android timing and all-writer coverage are source/integration gates, not fabricated SDK-free runtime tests. Non-UNKNOWN refusal is exercised after normal issue/prepare/consume sequences, and through an already-clean isolated fixture where appropriate; do not add a mutable production backdoor to corrupt phase or reopen the latch solely to force an otherwise unreachable defensive branch. Test seams remain forbidden in product callers.

## 8. Issuance is not INIT authorization or V1 policy (questions15–16,19–20)

FREE only enables the first legitimate prepare. INIT still requires exact root, launch claim, SDK lineage, guidance, trip, host, view, delegate epoch; D242 copied options; PREPARED/seal; complete six-slot proof; final freshness; exact C.enter and immediate fixed vendor expression. Clean issuance emits no vendor permission/receipt and no FIRST association.

NEW remains BLOCKED; D264 candidate STILL UNRESOLVED and D265 vendor premise UNRESOLVED; D266 clarification DEFERRED BY USER / NOT SENT. No extra INIT, bypass, secondary-process strategy or product restart is authorized.

Strict same-process no-reuse denies another independently admitted potentially escaped start after the first, including failed/ended attempts and host replacement. D163/D166's final-V1 policy limitation remains: this does not satisfy general second destination/reroute/reattachment requirements. A technically issuable baseline is not approval to ship that policy. Product once/no-reuse stays NOT ENFORCED today, and production enablement needs more than local issuer readiness.

## 9. Preserved states and documentation

D268-F1 CLOSED bounded. INIT D252 READY bounded + D267 dormant implementation + D269 repair + D270 PASS bounded. D242/D245/D247/D250/D251 and R1–R5 CLOSED bounded. Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; product once/no-reuse NOT ENFORCED; writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO.

Only this audit and new authoritative prefixes in ASRA_CURRENT_HANDOFF.md, ASRA_TEST_STATUS.md and PHASE_5_FUEL_DETOUR_CONTRACT.md change. Prior history is preserved. Source/test/Gradle/Manifest/workflow/backend/contracts changes0. Test/build/CI run/rerun/vendor/native/device/emulator/provider executions0; vendor contact0. Commit [skip ci]. Implementation and activation are not performed.

## 10. Exactly one NEXT EXACT TASK

**GPT-6 Sol / Medium — DORMANT PRODUCTION CLEAN C ONE-SHOT UNKNOWN→FREE ISSUER CORE + DETERMINISTIC TESTS ONLY**

Implement only the frozen SDK-free canonical one-shot issuer support and focused isolated tests. KNApplication/MainActivity issuer callers0; actual production remains UNKNOWN; no product wiring, mediation rollout, NEW or activation. This successor is selected, **NOT STARTED**. STOP.
