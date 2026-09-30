# D295 — Original-A all-canvas-writer placement and placeholder-loss ownership design/evidence audit

## 1. Verdict, scope and immutable baseline

**A — IMPLEMENTATION READY bounded.** The current source supports one fixed original-A F/R/V/G bundle and a separate dormant placeholder mediator using the existing closed cores. The inventory, placement, old-retirement/refusal, bootstrap-empty and loss/terminal contracts below are frozen for that bounded successor. This is design/evidence only; all-writer live migration and production activation remain NO.

Starting/fresh verified remote main: 65b6456d5a550e3e3c6d30b9036c095cb9382f87. Actual Git commit parent: 189f127aa61be113345768f0ffc5677b623ac149; actual tree: 6fe7abe7509422cba04055105e1ef45e176a4fb6. Fresh parent→head compare: ahead1/behind0/commit1, D294 audit +216/-0 and CURRENT_HANDOFF/ASRA_TEST_STATUS/FUEL_CONTRACT each +11/-0; exactly docs4, source/test/config/policy deletion0. No start mismatch. GPT-6.1 Sol / High.

Read order: MASTER_DEVELOPMENT_PLAN → PHASE_MODEL_EXECUTION_PLAN → current authoritative HANDOFF prefix → D294 → D293 → D292 → D291 → D290 → D288 → D287, then current implementation and narrowly relevant actual core/test bodies. D293 CLOSED bounded after D294, D290 CLOSED after D291, D287 CLOSED after D288 and all prior bounded closures are preserved. D295 uses their APIs and ownership boundaries, without reopening their implementation/CI audits.

## 2. Evidence boundary and complete writer inventory

Fresh recursive actual tree: 455 entries, untruncated; no AGENTS.md. Independently fetched all49 current Android main Kotlin files and verified inspection bytes against fresh Git blob identities. The only non-Kotlin main entries are AndroidManifest.xml and values strings/styles XML; no Java/native/layout writer source is present. Searched all child mutation spellings (removeAllViews, removeView/At/Views/InLayout, addView/InLayout), FrameLayout references, canvasHost definitions/aliases, transport/helper boundaries, callbacks and catch paths. Read each target-canvas alias and its consumers; counting does not depend on literal canvasHost alone.

M denotes app/android/app/src/main/kotlin/com/rainbowphone89/asra/MainActivity.kt at the starting SHA; core/test filenames below resolve under the adjacent action directories. Counts concern app-owned navigation-canvas child replacement, the remove/add domain of D293: **3 writer families, 4 direct effect methods, 6 direct mutation sites**. Specifically live2 methods/families with4 sites; dormant1 transport family with2 methods/2 sites. D293 orchestration is a wrapper over that dormant transport, not an additional physical writer. Android/Kakao internal behavior is not claimed inventoried.

| writer | source line/function | target canvas identity | reachable/live 여부 | entry owner | current G mediation 여부 | current V/record awareness 여부 | failure/catch path | required future owner |
|---|---|---|---|---|---|---|---|---|
| A: raw navigation attach | M3082–3101; remove3088/add3089 | this A.canvasHost read afresh at each effect | live; success callback3076 | original A callback/try block | NO | raw assign3087 only; no V/record | catch3094–3100 calls raw placeholder, including later UI/log failure | fixed bundle; accepted r/L; D293 under same G |
| A: raw placeholder | M3104–3113; remove3111/add3112 | this A.canvasHost read afresh at each effect | live; seven callers §3 | caller's A; no explicit custody | NO | none; does not clear naviView | own effects uncaught; attach catch can propagate placeholder failure | fixed bundle; exact r; bootstrap-empty or runtime predicate; same G |
| B: dormant native remove | M611 NativeDormantPhysicalViewTransport.remove | passed exact FrameLayout captured by adapter704 | production body dormant; native construction/product caller0 | D293 synchronous outer adapter | YES through adapter's acquired g | outer adapter/D287/D290 aware; transport not authority | adapter catches/refuses and owns terminal; residue may remain | invocation-local native transport, fixed bundle D293 |
| B: dormant native add | M612–614 NativeDormantPhysicalViewTransport.add | same passed exact canvas | same dormant family; caller0 | same D293 adapter | same G | same outer ownership | same adapter terminal | same original-A attach owner |
| B: wrapper/alias, no extra effect | M600–803 adapter; capture704/remove772/add774 | invocation-local exact canvas, field identity rechecked | adapter product caller0 | accepted R/r/F/A/O and fixed V/G | exact acquired permit | pending/record/token/barrier checks | exact selected bookkeeping→R→G | existing D293 unchanged |
| B: read-only canvas aliases/helpers | M315–334,362–363,454–455,1069–1070,1108,1571–1605,1648,1665–1684,1776–1777,5505 | local canvas/AcceptedContext.canvas or original.canvasHost | dormant custody/root/pair helpers; no child mutator | exact original root/record/pair | no independent physical write | freshness/parent checks only | parent getter may escape; no remove/add | preserve original identity; no new writer |
| C: fixture transport | DormantPhysicalViewInstallAdapterTest.kt306–337 | test Fixture.canvas, Physical.children list | test-only Proxy remove/add simulation | isolated fixture | real adapter exercised against simulated effects | fixture assertions/real dormant helpers | injected throw/loss/reentry | no product owner; excluded from main counts |
| C: fake canvas/presentation examples | LegacyViewAttachmentIdentityTest and LegacyViewMutationExclusionTest | fake/test containers | test-only modeled effects | test owner | core/fixture-specific | proves bounded core behavior only | test stimuli | not proof of a new production placeholder mediator |
| D: root/panel/rows/searchResults | M2252,2339–2394,3724–5044 | root, panel, fuelRow/container, searchResults | live other UI | original A UI | not navigation-child replacement | not applicable | their existing UI callbacks | separately authorized UI; excluded from nav count |
| setup/decoration boundary | M2247–2251 createDrivingShell | new root and new canvas; background color | live shell setup, before first child writer | onCreate | currently none | just-created canvas | no replace/remove/add children | future bundle already exists; decoration not a fifth replacement method |

canvasHost is a private late field152, assigned only2249. root.addView(canvasHost)2252 adds the canvas to root, not a child to canvas. The shell's color setup is explicitly accounted for, not treated as an old-attachment replacement. No passed FrameLayout escapes to another main-source mutator; AcceptedContext.canvas is used for exact/parent checks, not add/remove. D287 finish reads parent once and publishes logical fields; D290 retirement has no canvas effect. No independent lifecycle-triggered canvas writer discovered. SDK callback and attach catch reach the two live methods above, rather than adding new methods to the count.

## 3. All seven placeholder call sites and actually reachable states

| call site | actual entry/reachability | current entry state and loss exposure | future ownership class |
|---|---|---|---|
| M2253 initial shell | onCreate2158 evaluates createDrivingShell before setContentView returns | canvas created2249/root-added2252; raw null; no SDK submission yet | shared-G PRE_RESUME_EMPTY; not an unguarded exception |
| M2164 onCreate permission unavailable | shell completed, TTS initialized, fine-location permission absent | initial placeholder already present; raw null; this branch does not initialize SDK | synchronous PRE_RESUME_EMPTY while fresh H; same fixed bundle/G |
| M3040 initialize permission unavailable | initialize3035 from onCreate2161, locate3118 or permission-result3154; permission rechecked | sdkInitialized false at guard; serialized shown product path has raw null; prior placeholder/partial placeholder child may exist | fresh original UI request; pre-submit bootstrap only in onCreate, otherwise runtime |
| M3047 native key missing | same initialization entries; key check before submission | raw null in shown product path; immutable missing BuildConfig key prevents this A's SDK submissions | same distinction; no synthetic L |
| M3052 authentication pending | same entries, immediately before initialize3054 | raw null in shown serialized pre-submit path; prior placeholder may be present; earlier init request may still be pending | short display r/g; end before asynchronous request; no G retained |
| M3072 authentication failure | initialize completion3060 → runOnUiThread3061 | earlier success can have assigned raw; callback can be delayed past pause/stop/destroy or another init | exact accepted original request/r; runtime check; never bootstrap merely because H is inactive |
| M3100 attach failure | catch3094 after constructor/config/raw assign/remove/add/map/UI/log stages | raw may be old/null before assignment, new after3087; canvas old/empty/partly replaced/new; placeholder leaves raw unchanged | independently eligible later placeholder invocation after D293 terminal, not raw catch fallback |

initialize has only sdkInitialized3036 guard, not an in-flight request latch. Source permits multiple submissions while false and later queued completions in either order; no vendor timing/frequency claim. sdkInitialized is initially false178 and has only a true write3074, preceding the sole live raw assignment3087. Therefore ordinary serialized pre-submit branches3040/3047/3052 do not have an earlier success raw: it would have made the entry guard return. Immutable BuildConfig key also rules out a prior successful submission followed by key-missing in the same A. Arbitrary external reentry is not invented as actual state evidence. After a prior success the already queued error branch still has no sdkInitialized/currentness check, so auth-failure3072 can remove a raw navigation child and leave its raw field. onCreate's first two states are genuine bootstrap; SDK callback and attach catch can meet lifecycle loss and raw-only/physical residue.

**Current live valid V-published record, D287 pending frame, D290 barrier, and record-only states are unreachable through these live calls:** the dormant producers have product caller0. Those states are future mediated/test-fixture cases in §§6–9, not invented current-live evidence. Current raw navigation children are not “valid published attachments” under the dormant record contract. ensurePermissionAndLocate and granted permission result reach initialization indirectly; permission denial uses showError and is not an eighth placeholder caller. No other actual caller discovered.

## 4. Concrete identity mapping and existing API evidence

| notation | actual current type/constructor | lifetime and scope | evidence/limit |
|---|---|---|---|
| X | LegacyGuidanceProcessContext.dormantProduction() | canonical dormant process context | context9–30 holds process custody/admission, canonical H ProcessOwner, canonical lineage holder; isolatedForTest distinct; resolves no clean authority |
| F | LegacyActivityHostCustody.attachOriginal(X,A,O) | one fixed original-A custody | F10–49 attaches one H generation; comment43 fixes publication after super.onCreate; no canvas needed |
| H/process | F.generation: LegacyHostGeneration; F.context.hostOwner: LegacyHostGeneration.ProcessOwner | H fixed for this A; ProcessOwner shared by X | F15; H97 initial ATTACHED_INACTIVE; lifecycle clear/activate/invalidate preserve generation identity |
| R | LegacySdkInitPresentationCustody.bindOriginal(F,A,O) | one fixed original presentation core | R14–40 weak original A/O and exact F; trusted placement required, not self-authentication of F's weak slots |
| r | R.Attempt returned by begin() | short exact presentation interval | R42–72; supersession replaces r; matches checks issuer/current/F/A/O only, not H/L/lane/process success/delivery consumption |
| V | LegacyViewAttachmentIdentity() | one fixed A navigation attachment core | V66–120 begin/commit/abort/exact retire; p and t belong to issuer/H/L; no placeholder token domain |
| p / t | V.Attempt / V.Token | pending navigation install / published navigation attachment | D287 frame carries exact p; published record carries exact t/H/L; placeholder issues neither |
| G | LegacyViewMutationExclusion() | one fixed A/canvas exclusion core | G10–38 single active Permit, immediate busy refusal, exact release; loss does not release |
| g | G.Permit from tryAcquire() | one synchronous accepted writer stack | issuer/current identity; no callback retention/queue/retry |
| holder / L | F.context.lineageHolder; LegacySdkLineageHolder.Lineage | canonical process holder / exact SDK lineage interval | holder82–115 only exact accepted request success mints L; currentLineage is snapshot, not request/currentness authorization |
| O | A.activeGuidanceObservation | original A's observation owner, field174 | already initialized before onCreate; no-O rule before every canonical H call |

```mermaid
flowchart TD
  X["X: canonical process context"] --> P["Shared process custody and H ProcessOwner"]
  X --> LH["Canonical lineage holder"]
  A["Original A and O"] --> B["Private fixed per-A bundle"]
  B --> F["F: ActivityHostCustody"]
  F --> P
  F --> H["H: one original generation"]
  F --> LH
  B --> R["R: presentation custody"]
  R --> F
  R --> r["r: exact presentation interval"]
  B --> V["V: navigation attachment identity"]
  V --> PT["p or t: exact H/L identity"]
  LH --> L["L: accepted SDK lineage"]
  L --> PT
  H --> PT
  B --> G["G: canvas mutation exclusion"]
  G --> g["g: synchronous writer permit"]
```

Actual narrowly read test bodies support these API claims: F oneCustodyRetainsOneGenerationAcrossAllTransitions, twoCustodiesShareOneProcessOwnerButNotGenerationOrOwner, freshGenerationCannotBeginBeforeResume, firstResumeClearsBeforeActivationAndDuplicateCompletionIsStale, destroyInvalidatesWithoutReleaseAndDuplicateDoesNotClearTwice; X productionAccessIsStableAndUsesExistingCanonicalOwners and isolatedContextsAreFullyDistinctAndCannotChangeCanonicalReferences; R fixedOriginalCustodyAndRepeatedFreshnessDoNotTouchHostOrLineage, twoActivitiesShareProcessButNeverRetargetOriginalPresentation, lifecycleInvalidationCannotReviveOldIntervalEvenWithSameHostGeneration; G presentationSupersessionAndViewInvalidationDoNotReleaseGuard, hostLossDoesNotReleaseGuard, staleAndForeignCleanupCannotReleaseSuccessor; V exactRetireAndRepeatedInvalidationDoNotTouchSuccessor and placeholderAndStaleRawReferenceAreNotAuthority; H freshInactiveGenerationStillAcceptsFirstActivation and bCreatedAfterADestroyCannotAcceptACallback; L freshProcessHasNoLineageOrRequest and exactSuccessRequiresNoHostOrAppReference. The V placeholder example is a modeled fake-owner algorithm, not production mediator coverage. No new tests executed and no fresh per-class CI claim.

## 5. Frozen one-A placement, earliest creation and shared G

Future live placement: **immediately after super.onCreate2150 and before createDrivingShell/setContentView2158**, publish one private immutable original-A owner bundle in one private Activity slot. It contains exact weak A/O and fixed F/R/V/G, not raw navigation objects, a transport, callback registry, current/latest resolver, new lease or a second barrier. Construct F with trusted same X/A/O, then R with that exact F/A/O, then V and G. All constructors can run without canvasHost; O field174 already exists. No split shell required by these APIs. No construction at SDK success, per writer, per resume, or per shell replacement.

The once-publisher refuses a second bundle and is original-main-lane/trusted-placement only. The private factory binds A/O consistently because R itself does not authenticate bindOriginal's arbitrary arguments against F. Caller supplies accepted original identities, never opportunistically combines existing unrelated F/R/V/G. X is canonical only at this placement; isolated X is test-only. Do not mint process admission/clean receipt/L or activate H at construction.

One A holds the same F/H, R, V and G throughout its lifetime. New A after recreation gets new F/H/R/V/G/O, sharing only canonical X/process/holder. An old callback captures its old A/bundle/request/r; it has no accessor to a current/new Activity bundle. Bundle identity in its original slot, weak A/O, actual lane and exact canvas are independently checked at entry and every seam. Per-invocation r/g are not stored as permanent bundle authority; attach additionally has local p and published t. F.ResumeInvocation belongs only to lifecycle resume completion. L is an accepted interval, not Activity-fixed state: carry accepted L from exact request/current result or the selected old record and verify holder.matchesCurrent; never fetch “latest L/H” to repair a stale invocation.

**Same exact G is required for attach, all placeholders including bootstrap, and any later navigation-child writer.** Attach-held g makes nested placeholder busy, and placeholder-held g makes nested attach busy. tryAcquire once; busy physical0/old-retirement0/no release of occupied permit. No queue/retry/reset, no automatic release on R/H/V/L loss. Status/search/panel UI does not need this navigation-canvas G, but still needs its own applicable presentation eligibility and is not authorized by G.

## 6. Bootstrap-empty versus runtime placeholder eligibility

Choose bootstrap option A: include initial placeholder in shared-G domain; **no pre-custody/unmediated exception**. Construct all four fixed cores before the first placeholder. G alone is insufficient even when empty: exact original bundle/F/R/r/A/O, actual main lane, no inherited O monitor, exact captured canvas, logical empty and H mode are required. F/R/V are readily available early and prevent a separate bootstrap exclusion domain.

Private PRE_RESUME_EMPTY entry is restricted to synchronous shell/onCreate and pre-SDK-submit negative UI within that onCreate flow. It requires trusted bundle identity/R.matches plus no navigation raw/record/current t/pending/barrier/root/pair/scope/endpoint. Immediately no-O → canonical H.effectAtDelivery(F.generation,null,null,A,O) must return INACTIVE before and after every seam. It must not activate H, request a lineage or pretend to obtain D290's CURRENT-only GENUINE_EMPTY result. H.effect197–218 returns INACTIVE before weak A/O checks: **INACTIVE alone is not authentication**; the trusted factory, original slot, weak identities and R.matches supply the independent original association checks. Initial H is inactive without completed clear; start/pause/stop/resume-clear returns stale-cleared or cleanup-unknown, destroy permanently refuses. PRE_RESUME_EMPTY is not a general inactive/lost-Activity bypass.

Runtime permission/key/pending/error/fallback placeholder requires the same fixed original tuple, exact r/g/lane/canvas and canonical **H CURRENT**. All known p/barrier must be absent. GENUINE_EMPTY requires raw/record/t/root/pair/scope/endpoint absent; no L is required for negative UI that neither publishes a navigation token nor touches SDK. If retiring a valid record, capture its exact H/L/V/t and require holder.matchesCurrent(oldL) through selected retirement and all remaining physical seams; never substitute new L. Thus L is optional only in the no-navigation-obligation branch, not a way to erase stale lineage debt.

R/r is required because asynchronous SDK-status presentation can supersede without changing H: old error must not remove a later accepted success. A fresh synchronous original UI request may begin its own short negative-display r; delayed callbacks use only their accepted request's existing r, never begin a fresh interval to revive themselves. Helper never calls R.begin. Authentication-pending display consumes a separate short display interval before the actual accepted SDK request begins its own r; do not pass a consumed display r to later success. The exact SDK settlement/current-request consumer rules remain downstream D281 integration, not redesigned here. Callback delivery can be off-thread or already on UI; source establishes runOnUiThread, not vendor thread/timing. Even inline pre-resume completion is not bootstrap entry: runtime attach/error refuses until independently eligible; no fake H activation, automatic retry or adapter queue.

V.currentToken()==null alone does not prove hidden pending absence: V exposes no general pending inspection. The bounded owner premise is therefore explicit: fixed V is private; every legitimate begin goes through D287's synchronous paired frame protocol, with no external seam between issued p and frame publication. Main source contains no other product V.begin producer; future atomic gate must preserve that sole-producer premise. Known pending is refused, never stolen. A manufactured hidden p/direct hostile mutation outside that placement is not certified empty by this design; it must be prevented by the private producer gate, not “repaired” with broad abort/invalidate. No core API extension is required within this bounded domain.

## 7. Placeholder old-retirement, pending/debt and residue ownership

After authenticated r acceptance, acquire same G before capture/deny/external/physical work. Recheck full tuple and exact canvas after acquisition. Capture only existing D290 result; never infer validity from raw/parent alone. Existing pending or barrier yields refusal with physical0 and preserves exact owner/debt/foreign fields. Current pending owner alone may clean its own p/frame through existing exact cleanup. Placeholder never begins V, aborts someone else's p, calls V.invalidateOwnerInterval, steals a g, scans for latest token, clears root/debt, restores raw, or settles C/L.

For valid published old navigation attachment, placeholder is a new outer owner using the existing private D290 APIs. It does not invoke D293 as a callable “front half”: D293 owns its new navigation p/transport/finish/terminal and cannot turn into a TextView installer. Sequence under one g:
1. Full runtime freshness; capture exact old record/raw/t/H/L and actual NO_ENTRY/ONWARD provenance through captureDormantOldCustodyRetirement(F,V).
2. denyDormantOldCustodyRetirement(ticket); require same-ticket DeniedPendingCleanup and confirmed exact barrier/local denial. This is irreversible selected logical denial, not completion.
3. With exact old record/raw/token guard, V.matchesCurrent(oldT,oldH,oldL) and V.retireExact(oldT)==RETIRED are required **before** conditional clearing of only record===ticket.record and naviView===captured oldRaw; no external seam in that local step. No new p/t.
4. Recheck original tuple/G/H/oldL/canvas and exact barrier. Call completeDormantOldCustodyRetirement(ticket,null) once. Existing optional-p signature and fields matcher support selected absence without a new install frame. Require same-ticket RetiredExact and actual old root/pair/scope/endpoint/barrier absence, not merely a result name.
5. Recheck raw/record/t/pending empty and full eligibility before each placeholder effect. No navigation token is issued for TextView; V is navigation-idle after success.

If loss follows local denial, pure exact owned token denial/conditional old-field clearing may finish like the preserved D292 denial-only path; external completion and physical continuation cannot be licensed by that cleanup. If selected token/record/frame is replaced, exact operation refuses and preserves successor. Unresolved completion/foreign substitution leaves the exact barrier/debt; no fallback physical remove. Existing attachment-only published record with no root/pair/endpoint yields MISSING_ENDPOINT_PROVENANCE at capture: preserve healthy t/record/raw/canvas, refuse. Same-raw rebind and attachment-only replacement remain downstream, not bypassed for a placeholder.

Runtime genuine empty uses existing D290 GENUINE_EMPTY plus full outer eligibility; bootstrap uses §6's narrower fresh-empty predicate without fabricating that receipt. In either case physically present unauthorized children do not become navigation authority. Checked remove→add under shared G can remove residue when all logical obligations are absent. This is bounded child replacement, **not SDK cleanup complete, physical history clean, H settled or process/L success**. Raw-only/record-only ambiguity is not residue-only: refuse and preserve it until its proper owner resolves it.

## 8. Frozen synchronous physical/result/terminal contract

Use one separate private invocation-local placeholder effect port for test injection and native TextView preparation/remove/add; do not alter D293's KNNaviView transport or combine both adapters. Preparation constructs/configures only the local TextView with original A/message. That compound local stage may throw/reenter; hold g and perform full postcheck before any canvas effect. Params are invocation-local and bracketed too. No durable placeholder raw/transport/result cache.

Sequence after empty/retired proof: full freshness → prepare/configure TextView → full freshness → params/precheck → remove(capturedCanvas) → full freshness → add(capturedCanvas,localTextView,params) → full freshness → one parent read localTextView.parent===capturedCanvas → full freshness → local DISPLAYED disposition. Each canonical H check is immediately preceded by Thread.holdsLock(O)==false; no O lock is held across H or Android/SDK/parent seams. Local slot/R/G/empty/canvas checks surround H, and the selected old L remains checked if applicable. Any identity/loss/throw stops the next effect. No caller log/UI/SDK effect is hidden inside these checks.

Already-entered remove/add may finish despite loss. Before remove loss gives physical0. During/after remove loss may leave empty canvas: suppress add. During/after add throw/loss may leave a placeholder or other unauthorized child: no DISPLAYED, no compensating remove, no automatic retry/restoration. Parent mismatch/throw likewise yields refusal/residue. No rollback of already-entered Android effects is claimed.

Minimal private dispositions: NOT_ACCEPTED (no helper ownership, mutation0; caller retains its own r), REFUSED (accepted r; includes busy/debt/uncertain physical effect without granting continuation), DISPLAYED (returned add plus exact parent/full postcheck at that synchronous boundary). No public extra enum/receipt hierarchy is needed. Ordinary throws map to refusal; fatal VM/ThreadDeath propagate after terminal attempts, without transactional fatal guarantees. Terminal failure must not return DISPLAYED.

On every accepted exit: selected exact old-obligation bookkeeping → R.retireExact(accepted r) once → G.releaseExact(locally acquired g) once if acquired. Nested finally ensures G release is attempted despite bookkeeping/R retirement throw. NOT_ACCEPTED neither retires foreign r nor releases g; busy retires accepted r but owns no g. Stale r/g cannot retire/release successors. No raw canvas effect after release. DISPLAYED is only observed physical placement at the checked point, not SDK clean/navigation-ready, a V future lease, lifecycle settlement, whole-retirement history or replay authorization.

## 9. Mandatory matrices

These matrices specify the **future mediated domain**, not current live V/debt reachability. B = PRE_RESUME_EMPTY; C = runtime H CURRENT; E = strict logical-empty predicate; O = exact selected old retirement (§7). F/R/V/G are fixed original bundle identities. NOT_ACCEPTED transfers nothing; REFUSED consumes accepted r and releases only own acquired g.

### A. Writer ownership matrix

| writer | exact entry context | possible old attachment state | F required? | R/r required? | V required? | G required? | barrier/pending checks | allowed physical effects | refusal result | downstream owner |
|---|---|---|---|---|---|---|---|---|---|---|
| bootstrap placeholder | synchronous original shell before SDK; B | newly created, E | yes; fresh inactive H | yes; short display r | fixed; no p/t/record | same G | both absent; E | checked TextView prepare/remove/add/parent | NOT_ACCEPTED/REFUSED | fixed bundle/placeholder helper |
| permission placeholder | onCreate B or fresh runtime C | E or selected valid old O; ambiguous raw refuses | yes | fresh UI r, not revived callback | fixed; E/O checks | same G | refuse existing; own O must complete | same after E/O | same; debt refuses | original permission UI owner |
| key-missing placeholder | pre-submit B or C | E/O/residue; raw ambiguity refuses | yes | short fresh negative UI r | same; no new token | same G | same | same | same | original initialization UI owner |
| auth-pending placeholder | pre-submit B or C | E/O; current raw is not authority | yes | display r ends before accepted SDK request r | same | same G | same | same; no async G retention | same | original request/display owner |
| auth-failure placeholder | accepted original SDK callback; C only | E/O/residue; stale/attachment-only refuses | yes | exact captured accepted request r | same | same G | same | same only current winner | same | downstream exact SDK settlement consumer |
| SDK-success attach | accepted SDK result or separately eligible Current(L); C | genuine empty or D290-supported old | yes | exact accepted r | existing D287 p/t publication | same G | existing D293 rules | unchanged D293 navigation effects/finish | existing D293 dispositions | fixed bundle + SDK consumer |
| attach-failure placeholder | new independently eligible invocation after attach terminal; C | exact post-cleanup E/residue or unresolved debt | yes | own eligible r; no reuse/revival | E/O; never new p/t | fresh same-G acquisition | debt/pending refuse | separate checked TextView sequence | same; no raw fallback | fresh original presentation owner |
| other discovered navigation writer | dormant native remove/add via D293 only; no extra live family | outer adapter state | outer F | outer r | outer V | outer same G | outer adapter owns | its selected passed-canvas remove/add | outer adapter result | invocation-local transport, not authority |

### B. Placeholder failure/loss matrix

“keep” means preserve originals and all foreign successors; “0” means verified absent, never blindly reset. t/record/raw = navigation identities, not physical TextView. R* = accepted exact-r terminal; G* = release only own acquired g after R*. Every retry column is NO, including refusal. O-path success retires only the selected old identities and proves the selected barrier cleared.

| entry/stage | old token | record | naviView | pending | barrier | g | canvas physical state | next effect | retry? | success/receipt allowed? |
|---|---|---|---|---|---|---|---|---|---|---|
| entry invalid | keep | keep | keep | keep | keep | none owned | unchanged | none; caller owns r | NO | NOT_ACCEPTED only |
| G busy | keep | keep | keep | keep | keep | occupied foreign kept | unchanged | R* only | NO | REFUSED; physical0 |
| existing pending | keep | keep | keep | exact pending kept | keep | own G* if acquired | unchanged | terminal only; no steal/abort | NO | REFUSED |
| retirement barrier | keep | keep | keep | keep | exact debt kept | own G* | unchanged | terminal only | NO | REFUSED; no cleanup receipt |
| valid old attachment | exact-retire only after deny | conditional same record→0 | conditional same raw→0 | must0 | selected B→0 only confirmed complete | held through O, R*,G* | unchanged until O complete | checked prepare/remove/add | NO | DISPLAYED only entire O+physical postcheck; attachment-only refuses |
| genuine empty | 0 | 0 | 0 | 0 by bounded producer premise | 0 | held; then R*,G* | may contain prior placeholder | checked remove/add | NO | only checked DISPLAYED |
| residue-only | 0 | 0 | 0 | 0 | 0 | held; then R*,G* | unauthorized child may remain until remove | checked remove/add | NO | DISPLAYED, not SDK/history clean |
| view construction failure | E/O cleared identities stay0 | 0; successor kept | 0; successor kept | 0; successor kept | O debt preserved if incomplete | R*,G* | no canvas effect entered | none | NO | REFUSED; no DISPLAYED |
| loss before remove | owned exact denial only, no broad reset | conditional own only | conditional own only | foreign kept | debt kept if unresolved | R*,G* | unchanged | remove0/add0 | NO | REFUSED |
| remove throws/loss | retired t stays denied | own absent, foreign kept | own absent, foreign kept | foreign kept | foreign/debt kept | R*,G* | old/partial/empty; effect may finish | add0 | NO | REFUSED; physical uncertain |
| loss before add | no token revival | absent/foreign preserved | absent/foreign preserved | foreign kept | foreign/debt kept | R*,G* | may be empty | add0 | NO | REFUSED; empty allowed |
| add throws/loss | no placeholder token | absent/foreign preserved | absent/foreign preserved | foreign kept | foreign/debt kept | R*,G* | may contain unauthorized placeholder/residue | parent/other effect0 on lost check | NO | REFUSED; no rollback receipt |
| success | no nav t | 0 | 0 | 0 | 0, selected O completion proved | held through postcheck; R*,G* | exact TextView parent==captured canvas | terminal only | NO | DISPLAYED physical snapshot only |
| delayed old callback | successor kept | successor kept | successor kept | successor kept | successor kept | no stolen permit | unchanged | none; no R.begin revival | NO | NOT_ACCEPTED/REFUSED, no display |
| Activity destroyed/recreated | old denied by rightful lifecycle; new kept | new/foreign kept | new/foreign kept | exact owner cleanup only | old debt not erased | loss never releases g; stack owns G* | entered effect may finish only on captured old canvas | next effect0; new canvas untouched | NO | no old-A DISPLAYED |

## 10. SDK callback, lifecycle and attach-catch placement facts

Current onCreate2149–2166: super → location controller → audio manager → setContentView(createDrivingShell()) → TTS → SDK initialization or permission placeholder. DeviceLocationController construction does not request location or perform a canvas write. First child writer occurs inside shell2253, before SDK initialization. Current callback3060 captures this original MainActivity; runOnUiThread3061 supplies UI dispatch but no request/destroyed/lifecycle freshness gate. Success writes sdkInitialized3074, calls O.onSdkReinitialized3075 and raw attach3076. It can run after supersession/loss; vendor completion thread is not asserted.

Future SDK request entry captures the bundle already published by that original onCreate and its exact original O/request/r. UI delivery must authenticate that same slot/bundle/F/R/r/A/O, actual lane/no-O, runtime H, accepted exact holder/L and exact canvas before D293 entry; SDK process settlement and O notification ordering remain separately reviewed downstream. It cannot look up new/current A, mint fresh r in delayed callback, use raw sdkInitialized as H/L authority, or infer permission from UI-thread dispatch. No SDK-init implementation/core added in D295.

Current lifecycle: onStart2168, onResume2182, onPause2198, onStop2214 and onDestroy2229 call callback-bridge beginExternalEvent, then observation discontinuity, then super/applicable raw SDK/map resume/pause/foreground/background or location/TTS cleanup; finally endExternalEvent. None calls F/R/V/G. Observation discontinuity alone therefore does not automatically clear H, invalidate R/V, or release G in current live code.

Future owner boundary only: original serialized start/pause/stop performs applicable F clearForStart/Pause/Stop; resume starts with prepareResume and becomes active only through exact completeResume after required super/applicable SDK/map/event bridge completion; destroy uses F.destroy with permanent original H invalidation. The fresh lifecycle owner revokes applicable original R interval and navigation eligibility at its logical loss boundary before later external effects. F's clear callback is short local original-O bookkeeping, never framework/SDK work; exact obligation/debt resolution is not assumed by V invalidation. Stale callback may only clean its own identities; no broad invalidate. Logical H/R/V loss never releases G, never poisons process C/L automatically and never substitutes a new H. Full lifecycle/SDK wiring remains downstream; those gates must exist before live activation.

Current map resume3090 is runCatching, so its own error is swallowed; status/updateInteraction/log can still throw in the same outer attach try and invoke catch. Future D293 finish is the raw/record/t publication boundary. Map/UI/log is a separate postcommit presentation slice; failure there does not universally retire healthy publication or authorize placeholder removal. Preserve healthy attachment on R-only supersession as established D292/D294.

Future attach-failure catch cannot restore old raw or call raw placeholder inside D293. D293 terminates its selected cleanup, accepted r and acquired g. A separate original presentation owner may initiate a later **independently eligible** placeholder request with own r and new acquisition of the same G; not reuse ended g/r, not retry a stale refused SDK result, not erase unresolved debt. No “fallback implies current” rule and no automatic fallback/retry.

NativeDormantPhysicalViewTransport has product construction0. Future attach supplies a new invocation-local instance to unchanged D293; no field needed. Stateless singleton is not inherently a foreign identity capability, but adds no benefit and is not selected. Transport is a synchronous effect implementation, never fixed F/R/V/G authority or a durable raw object cache.

## 11. Atomic completeness gate and selected migration order

Select Option A: dormant fixed-owner factory/slot and placeholder mediator → independent audit → separately reviewed SDK/lifecycle/consumer prerequisites → one atomic reachable attach+all-placeholder migration. This is an order/boundary, not multiple NEXT tasks. The upcoming dormant slice must leave product construction/caller0; actual onCreate/lifecycle/callback/live writer paths unchanged, so no intermediate reachable mixed mediation.

Before declaring global writer mediation CLOSED, refresh all-main-source alias/wrapper/callback/catch inventory and prove: raw attach and raw placeholder bodies cannot be reached as bypass writers; all seven callers, bootstrap, error/catch and SDK success route through the same original bundle and same exact G; sole private V-begin producer/frame premise holds; every direct native remove/add is reached only through checked outer owners with captured canvas; no alternate G/lifecycle writer/raw catch/reentrant backdoor exists. Any future new writer must meet that same gate. Attach-only, placeholder-only, success-only or unsupported bootstrap exception rollout is forbidden. Documentation prefixes and dormant helper fields do not themselves close this gate.

Live atomic unit also requires SDK-request/lifecycle entry ownership and postcommit boundaries reviewed beforehand; D295 does not certify those integrations ready. Rollback must keep the entire live writer routing unit together, never restore one raw bypass while another writer remains mediated. Dormant successor is reversible because current product paths remain unchanged.

## 12. Exactly one NEXT EXACT TASK and bounded acceptance obligations

**D296 — DORMANT FIXED ORIGINAL-A F/R/V/G OWNER BUNDLE AND PLACEHOLDER-LOSS MEDIATOR IMPLEMENTATION / PROVENANCE — NOT STARTED.**

Smallest selected slice: private original-A immutable bundle and once-publication factory/slot plus separate private synchronous placeholder mediator/typed disposition/effect port/local predicates/terminal glue and deterministic tests. The future live insertion location is frozen (§5), but the factory and helper have **product construction/caller0** in D296. No onCreate insertion or reachable consumer change; no attach/placeholder/lifecycle/SDK callback/map/UI migration, no same-raw rebind/attachment-only repair, no D293/helper/core edits, no process provider/vendor/device/activation. Trusted sole-producer placement is part of the private design, not a new generic V inspection API. First-clear/destroy must remain incapable of returning to PRE_RESUME_EMPTY; no private bootstrap entry exposure to async callbacks is allowed. No smaller core-contract prerequisite is required for this bounded slice.

Tests must invoke actual new private helper through the established isolated-X/reflection/Proxy/Robolectric style rather than duplicate its algorithm. Required concrete outcomes: same-A once factory versus new-A distinct F/H/R/V/G with same X; mismatched original bundle/F/R/A/O and off-lane/O-lock rejection0; bootstrap fresh-INACTIVE/no-L success and post-start/clear/destroy rejection; old callback cannot use bootstrap or new-A; R supersession without H change suppresses next effect and exact terminal preserves successor; both nested writer directions G busy physical0; no automatic release under R/H/V/L loss.
Retirement tests must exercise actual D290 supported NO_ENTRY/ONWARD ticket→deny→exact t retirement→conditional raw/record absence→complete(null)→placeholder; exact retirement precedes clearing/physical work; same-ticket result and actual slot/barrier absence checked; attachment-only/raw-only/record-only/pending/debt/foreign substitution preserve/refuse; no V.begin or new p/t. Hidden/direct unauthorized V producer is outside supported placement and must not be normalized with broad abort.
Physical tests cover prepare/params/remove/add/parent pre/post loss/reentry/ordinary throw, exact canvas substitution, unchanged-before-remove, empty-after-remove, residue-after-add, no next effect/retry/restore, and held g through terminal. Actual helper success shows no navigation token/raw/record and only checked DISPLAYED. Bookkeeping/R-retire failure still attempts own G release; NOT_ACCEPTED/busy/accepted ownership distinguished; no foreign cleanup. Native TextView tests may use Robolectric; no Kakao constructor/device call required. Existing assertions stay unchanged. Implementation's appropriate checks/CI belong to that separately authorized task, not this audit.

## 13. Preserved state, evidence limitations and documentation closeout

Development v1.6 ACTIVE; GPT-6.1 runtime DOCUMENTED ONLY / NOT ACTIVE; D293 CLOSED bounded after D294; D290 CLOSED after D291; D287 CLOSED after D288; prior bounded closures preserved; INIT D252 READY bounded; D267/D269/D270 PASS bounded; NEW BLOCKED; D266 DEFERRED BY USER / NOT SENT; D264 STILL UNRESOLVED; D265 UNRESOLVED; Fuel OFF; planning_dispatch=false; production C UNKNOWN_BASELINE; once/no-reuse NOT ENFORCED; global writer mediation OPEN; G6-ACTIVE OPEN; G6-EXEC OPEN; real-call authorization NO; production activation NO; active reinit NOT AUTHORIZED; strict one-escape insufficient for final V1.

D295 source/test/core/config/policy changes0; new tests/build/CI run/rerun0; AWS/secret/provider/vendor/device execution0. Established D294 CI closure preserved without fresh CI reaudit. This design proves source-owned placement/ownership boundaries, not Android transactionality, vendor internals, device timing, global writer activation or final V1 closure. New mediator behavior remains unimplemented; existing fake/core tests are supporting API evidence only. D296 NOT STARTED.

Closeout is exactly new D295 audit plus additive prefixes in CURRENT_HANDOFF, ASRA_TEST_STATUS and FUEL_CONTRACT, docs4 only [skip ci]. Historical bodies byte-preserved. Final remote SHA/parent/actual tree/compare/stats/docs4 exact readback are verified after publication and reported in the task's final response; this parent-anchored document does not embed a self-referential commit SHA.

## 14. Q1–Q30 final disposition

| question | frozen answer and evidence |
|---|---|
| Q1 exact writer count | 3 child-replacement families / 4 direct effect methods / 6 mutation sites: live2 methods4 sites plus dormant transport2 methods2 sites (§2). Setup decoration/other UI/read-only wrappers explicitly inventoried separately. |
| Q2 live writers | attachNavigationViewSafely3082–3101 and showCanvasPlaceholder3104–3113. |
| Q3 dormant writers | NativeDormantPhysicalViewTransport.remove611 and add612–614, same family through D293; product construction/caller0. |
| Q4 first writer | shell2253, after canvas creation/root-add but before setContentView completes and before SDK init. |
| Q5 fixed creation | one private bundle published immediately after super.onCreate, before shell/setContentView; F(X,A,O), R(F,A,O), V(), G(); no canvas constructor dependency. |
| Q6 lifetime-fixed | F/H, R, V, G and trusted original weak A/O association; X/process/holder shared; L not Activity-fixed. |
| Q7 per-invocation token | accepted r and acquired g; attach has p then published t; lifecycle has exact ResumeInvocation; placeholder has no p/t. |
| Q8 one G | YES, exactly one original-A/canvas mutation G, shared by every legitimate child writer. |
| Q9 bootstrap G exception | NO exception selected; same G plus strict synchronous PRE_RESUME_EMPTY, trusted original/R checks and fresh INACTIVE H. |
| Q10 runtime G | YES; busy physical0, no queue/retry/steal. |
| Q11 placeholder R/r | YES for original presentation freshness/supersession; caller accepts interval, helper never begins; exact r terminal; R alone not H/L/UI authority. |
| Q12 placeholder V token | NO new token or p; TextView physical presence separate from navigation-idle V. |
| Q13 valid retirement before physical | YES: supported capture/deny, exact old t retirement before conditional raw/record clear, complete(ticket,null), actual absence/full freshness; attachment-only refusal preserved. |
| Q14 barrier physical write | NO; unresolved debt/foreign substitution preserves barrier and refuses all remove/add. |
| Q15 pending steal/abort | NO; busy/known pending refuses; rightful owner exact cleanup only, no latest/broad hidden-p reset. |
| Q16 residue-only remove | YES with strict logical empty, exact original freshness/shared G; not SDK/history-clean receipt. |
| Q17 loss after remove continue add | NO; already-entered remove may finish, empty canvas allowed, suppress next add. |
| Q18 add failure retry | NO; residue allowed, no automatic retry/compensating remove/restore. |
| Q19 placeholder success | Checked returned add, exact local TextView parent and full postcheck at synchronous boundary, terminal complete; no nav token/SDK-ready/lifecycle/lease/history receipt. |
| Q20 attach catch owner | D293 ends its r/g/cleanup; only later independently eligible original presentation owner can invoke separate helper, never raw fallback or stale-callback r revival. |
| Q21 SDK callback bundle | Capture from its original onCreate-published bundle at accepted request entry; exact request/r/L and original slot checked on UI delivery. |
| Q22 old A gets new bundle | NO; weak/exact original association and captured bundle, no current Activity resolver; recreation gets distinct cores. |
| Q23 lifecycle releases G | NO; owner performs logical loss, acquired stack alone releases exact g in terminal. |
| Q24 exact canvas | Capture once at invocation entry after initialization; recheck A.canvasHost===captured at every seam, never retarget to latest canvas. |
| Q25 partial gate | Refreshed all-source inventory proves both live families, all7 callers/catches/bootstrap/native wrappers same bundle/G with no raw bypass and sole paired V producer; atomic reachable routing only (§11). |
| Q26 native transport provision | Invocation-local NativeDormantPhysicalViewTransport for unchanged D293; no authority field/static owner cache required. |
| Q27 D293 change needed | NO. Separate placeholder outer owner composes existing D290/D287 semantics without changing D293. |
| Q28 closed core API change | NO within trusted original private producer/placement bound; no placeholder V token or generic pending inspection invented. |
| Q29 smaller prerequisite | No separate core-contract repair/evidence prerequisite for the selected dormant slice. Live SDK/lifecycle/consumer integration remains separately reviewed before atomic routing. |
| Q30 next implementation ready | YES bounded D296 private bundle+placeholder mediator/tests, product construction/caller0, NOT STARTED; full live migration/activation not authorized or certified. |
