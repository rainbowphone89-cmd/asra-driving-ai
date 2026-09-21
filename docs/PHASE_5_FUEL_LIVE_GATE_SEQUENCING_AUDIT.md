# PHASE 5 FUEL — Live Gate Closure Sequencing Audit


## D-045 correction — primary first physical target is active-trip waypoint insertion

D-044's standalone first-test classification remains a valid secondary branch, but it is **not the primary product target**. The Phase 5 fuel target is now aligned with MASTER's natural-language waypoint/route-modification scope and G6's original purpose:

**active KNSDK guidance → natural fuel request → qualified fuel stop inserted as next waypoint → original destination preserved.**

For this primary active-trip topology:
- G1-B..G remain OPEN/non-blocking for affirmative reachability not claimed.
- G3-S/R/I/C/O/F/A remain OPEN/non-blocking when operation is not required and remains UNKNOWN.
- G2-P and all G5 price gates remain OPEN/non-blocking when no price/cheapest claim is made.
- **All nine G6 live gates become applicable/blocking**, because active-trip state, original destination preservation, comparison context, timing, station access, numeric detour, ranking, atomic execution and route rights are now part of the product action.
- Therefore the current primary-path classification is **37 blocking proof families / 21 OPEN-but-nonblocking families**, while the global inventory remains **58 OPEN**. This is applicability, not closure.

Primary selection objective is **smallest qualified additional driving burden to the existing trip**, not nearest POI alone. Use detour time first, then detour distance, with a stable final tie-breaker. The complete via plan must preserve the original final destination and remaining stops.

The first physical Android Fuel target is revised accordingly:
1. Start real navigation to D.
2. Driver says naturally, e.g. **"아스라야, 주행거리 80km밖에 안 남았는데 주유소 들려야겠다."**
3. Resolve current trip state, current confirmed USER_REPORTED DTE and actual fuel candidates.
4. Compare complete O→S→remaining-stops→D routes; DTE screen uses the pre-fuel O→S driving prefix only and never becomes VERIFIED reachability.
5. Select the smallest qualified detour candidate.
6. Speak a short conversational proposal. If operating status is verified, state it; if unknown, say so briefly. Do not recite internal gate/status terminology.
7. User confirms naturally against the current bound proposal.
8. Atomically mutate KNSDK guidance once so S is the next stop and original D remains the final destination.
9. Verify the selected station/entrance and final destination after mutation.

Natural confirmation may include bounded local forms such as `응`, `그래`, `거기로 가`, `들렀다 가자`; no fixed magic sentence is required. Free-form model output still never directly executes KNSDK.

The standalone branch remains useful when there is positively no active guidance, but it no longer defines the primary Phase 5 Fuel PASS.

D-044's selected immediate G8-C archive/provenance task remains valid and time-sensitive; this D-045 correction changes the later live critical path, not that archive preservation need.


## Current audit — D-044: shortest bounded ordinary path after D-041 / D-043

Audited main: `a8df641f45215b5774b6b8b1b6d170b7e4924daf`.
Scope: sequencing/evidence audit only; no new feature, gate, implementation or activation. This section supersedes historical universal G1/G3 dependencies below. CURRENT_HANDOFF owns the one active successor task.

**Decision:** the first physical target is an ordinary, non-urgent, standalone **range-informed station-destination navigation** test, not VERIFIED reachability, successful refuelling, cheapest selection, active-trip detour or all-Phase5 PASS. G1-B..G and positive G3 evidence acquisition are not prerequisites for this exact D-043/D-041 branch. Actual station/product/identity/entrance/directed-route evidence and applicable G7/G8 controls remain prerequisites. Current Kakao + Opinet documentation supplies useful fields but does **not yet prove the complete mandatory bundle**. Deploying a proxy or obtaining a key alone will not solve G4.

Inventory remains **58 OPEN**, with G1-A CLOSED only for the already-recorded physical Kia YP 2.2 diesel display scope. No OPEN gate is closed by this audit. No manual packet, OEM numeric calibration or operating-source enquiry is required for the bounded branch. KNOC enquiry remains HOLD / NOT SENT.

### A. Verified repository and AWS baseline

The 15 requested documents were retrieved in order at the audited HEAD. Handoff's next task matches this audit. No AGENTS.md was found in the recursive tree. Implementation baseline `3c891c2131bf19af88fb2f4ed1be4a7c98791fda` → audited main changes only four documentation files. GitHub run [35623630208](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35623630208) was independently rechecked: completed / success at that implementation SHA. Recorded **479 backend PASS / 0 FAIL**, Android unit/build PASS are preserved; no tests were rerun and no new CI or physical PASS is claimed.

Inspected existing Android Local search, driving ETA, scenario broker, MainActivity, Gradle configuration, offline range-fallback core, SAM template and CI:
- v0.5.11 / versionCode 40 has existing Kakao native-app and REST configuration paths. Existing physical toilet/navigation evidence supports reusing the integration/account as a starting point; it is not proof of every future fuel permission.
- Local results contain provider ID/category/address/point; no typed diesel inventory or qualified vehicle entrance. Synthetic coordinate-derived fallback IDs in generic search cannot become stable fuel identity.
- Existing multi-destination ETA client returns duration/distance summaries, not a G4 entrance/connectivity certificate. Generic restroom address normalization is not a fuel identity join.
- D-041/D-043 pure backend evaluators always leave execution unauthorized. They are not wired to an Android fuel provider flow. In particular, an integration must compose the certified applicability policies explicitly; it must not feed fictitious VERIFIED reachability into an older operating-policy input.
- Current `guidanceActive` bookkeeping alone is not certified proof of ABSENT active-trip state across restart/recovery. Unknown SDK state blocks the bounded branch.
- Model schema 1.3 and POST /v1/interpret stay unchanged. Toilet/FUEL-01/FUEL-02 physical CLOSED PASS and G2–G8 offline PASS are preserved.

AWS Core inspected only identity and existing `asra-model-interpreter-dev` stack resources/routes/aliases in `ap-northeast-2`: stack UPDATE_COMPLETE; existing HTTP API has only GET /health and POST /v1/interpret; Lambda aliases empty; inspected stack contains no Fuel endpoint or DynamoDB ledger. These are scoped metadata observations, not account-wide resource absence, fresh Lambda health/auth proof or fuel readiness. API Gateway AuthorizationType NONE does not override Lambda application authentication. No invocation, environment/configuration payload, log or secret-value read occurred.

### B. Every OPEN gate: applicability to the selected minimum topology

The counted topology is **Opinet general station/product source + Kakao Local/Routing + existing native KNSDK**, with the already-frozen separate G7/G8 provider boundary. It is a candidate topology awaiting source qualification, not an approved live configuration. “Blocking” below means the applicable bounded proof within a gate is required; it does not demand unrelated production, full-country or future-migration claims be closed before a limited DEV test.

| Existing OPEN gates | Count | Bounded first-test applicability |
|---|---:|---|
| G1-B/C/D/E/F/G | 6 | OPEN, non-blocking for this diagnostic-only branch. Mandatory again for affirmative reachability. No B/reserve/consumption/TTL is invented. Current-report validity, unit conversion, continuity/revision invalidation and explicit uncertainty remain required. |
| G2-E/R/W | 3 | Blocking for actual selected Opinet station/product entitlement, permitted use and qualified wire/product evidence. A public example is not actual account/wire evidence. |
| G2-P | 1 | OPEN, non-blocking when no monetary price, payment-basis or price ranking is consumed/displayed. Exact requested product mapping remains mandatory under G2-W/G4; this is not a fuel-type waiver. |
| G3-S/R/I/C/O/F/A | 7 | OPEN, positive operating-proof acquisition non-blocking when no source is used and both predicates are UNKNOWN. Qualified closure/conflict, unresolved negative history and lost negative continuity still HOLD/EXCLUDE. Optional-source outage cannot waive auth/rights/control failure. |
| G4-ID/ADDR/CRS/CONTROL/ENTRY/ROUTE/TIME/RIGHTS | 8 | Blocking applicable station/coordinate/access evidence for the cross-provider topology. No name/address/proximity-only join, KATEC alias assumption, centroid-as-entrance or arbitrary residual threshold. Road↔lot conversion evidence is conditional on actually making that conversion; a same-form address comparison still needs the remaining independent G4 evidence. |
| G5-S/B/F/C/U/I/R | 7 | OPEN, non-blocking for no-price/no-ceiling/no-cheapest branch. Do not display incidental Opinet prices. Product evidence time/currentness cannot be laundered by treating price freshness as irrelevant. Shared identity and source rights still apply. |
| G6-ACTIVE/DEST/CONTEXT/TIME/ACCESS/NUMERIC/RANK/EXEC/RIGHTS | 9 | OPEN, active-trip/detour proof non-blocking only after active trip is positively ABSENT. DETOUR is NOT_APPLICABLE with null metrics, not zero. Ordinary route/access freshness, SDK rights, local confirmation and execution are still required through G4/G7/G8; no blanket route-rights waiver. |
| G7-D/R/E/P/S/Q/C/O | 8 | Blocking selected-flow privacy/rights/account/auth/quota/cost/operations proofs; see D. No G3/price/baseline/via acquisition needs to be purchased for this branch. |
| G8-W/C/N/F/L/R/T/D/X | 9 | Blocking bounded client/wire/control/ledger/rollback/telemetry/deployment/execution proofs; see D. Archive-only or offline tests do not close the whole gate. |
| **Total** | **58** | **28 applicable blocking proof families; 30 OPEN but claim-specific/non-blocking for this selected branch. These are not closure counts.** |

G4 and G7/G8 compound gates can remain globally OPEN while a strictly scoped, reviewed first-test certificate covers every applicable obligation. Inapplicable operations must be disabled and enumerated, not silently excused. If topology changes, recompute applicability explicitly; do not subtract gates based on imagined single-provider access. D-041/D-043 never relax REAL_PLACE, FEATURE_MATCH, identity, entrance or directed driving route.

### C. Minimum source set, actual capability and residual uncertainty

Only official documentation was used for provider conclusions. No provider API was invoked; examples were read as documentation.

| Required fact | Minimum proposed source/evidence | Current qualification limit |
|---|---|---|
| REAL_PLACE | Actual Kakao stable place ID and station category, with current qualified Opinet station detail corroboration | POI existence alone cannot prove product, operating state or entrance. Nonempty names and fabricated address IDs do not qualify. |
| Requested fuel FEATURE_MATCH | Opinet station-bound exact product record/filter; first test requests DIESEL / D047 | Need issued/source semantics and authorized wire establishing what product presence means, its currentness and revision binding. A historic price row, LPG_YN=N or generic “주유소” is insufficient. No stock/OPEN/successful-purchase claim. |
| Station identity | G4 unique Opinet UNI_ID ↔ Kakao place ID / incarnation binding, address plus independently qualified geometry and branch/product disambiguation | No qualified crosswalk/certificate exists. Co-located LPG/fuel sites and opposite carriageways must not collapse. |
| Coordinate / vehicle entrance | G4 source CRS definition + qualified transform/control evidence + station-specific legal vehicle ingress and direction | KATEC label is not a datum/projection/axis certificate. Kakao search point is not entrance proof. No qualified entrance source is established. |
| Directed driving route / ETA | Licensed Kakao road route to that qualified entrance, current origin/options and revision; final SDK target/snap preservation | Current summary distance alone cannot close terminal-connectivity or SDK target equivalence. Car-fuel routing parameter describes vehicle fuel, not station fuel. |

Official source observations:
- [Kakao Local REST](https://developers.kakao.com/docs/ko/local/dev-guide), category/keyword response and CategoryGroupCode: OL7 includes stations and charging facilities; documented place ID, addresses and point support discovery. No station-specific diesel field or certified vehicle-ingress object is established by that response. Its geometric search distance cannot substitute for road distance.
- [Opinet nearby](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=3): product filter D047, station UNI_ID and KATEC coordinates are documented. Nearby distance is not driving-route evidence. [Opinet detail](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1): ID-bound addresses, KATEC point and product records are documented; timestamp labels alone do not certify current product availability, entrance or operating status. No price values are needed in the first-test UI.
- [Kakao automobile route](https://developers.kakaomobility.com/guide/navi-api/directions): detailed road/guide response is a potential access-validation input, not a documented station-entrance attestation. Origin angle is not destination ingress direction. [Multi-destination route](https://developers.kakaomobility.com/guide/navi-api/destinations) defines returned metres/seconds and caller key; that key is not a provider place identity.
- [KNSDK Android setup](https://developers.kakaomobility.com/guide/android/start) describes native app registration and initialization. Existing ASRA paths/physical evidence mean a new Kakao account is **not automatically required**. [SDK product scope](https://developers.kakaomobility.com/product/navisdk.html) does not establish an entitled station/product/entrance feed; this audit does not certify a Kakao-only solution.

**Answer: Kakao + Opinet are the minimum presently documented candidate providers, but public fields/current repository evidence are insufficient to declare that they satisfy the full fallback today.** First unresolved source frontier is G2 product semantics/rights plus G4 CRS/independent controls/identity/entrance/terminal binding. No additional paid provider is selected. An official resolver/operator/road-authority dataset becomes necessary only if those providers cannot supply the applicable proof; then source/rights feasibility must be resolved before transport investment. This is not permission to manufacture entrance proof or to request an unrelated service.

Minimum planned flow (existing G7/G8 boundaries, no implementation here):
1. STT command → existing model interpreter → schema 1.3 proposal. No station/route/GPS/DTE data appended to model requests.
2. Device keeps DTE, readback, negative-history continuity and local confirmation. New authenticated non-model provider flow carries only the requested product, minimum search origin/scope, request generation and necessary operation fields.
3. Separate ASRA provider proxy → bounded Opinet discovery/detail and Kakao search/route operations; keys server-side. Detail needs station ID, not current vehicle point. Route needs current origin and qualified station target/options, not a previous destination or full travelled path. Return minimized typed, versioned evidence.
4. Device validates source/identity/entrance/route, computes diagnostic, renders both uncertainty disclosures, obtains new local confirmation and invokes existing native KNSDK only after atomic recheck. SDK's own provider communication is distinct from uploading to ASRA.
5. No G3 request, price optimizer, G6 baseline/via, raw-response cache, route-history store or extra model is needed.

Reuse the existing Kakao app/account only where applicable entitlement, package/signature and scope are verified. Source code configuration references are not secret values and do not prove account permissions. Do not retrieve keys to audit this. Existing toilet direct-REST integration stays unchanged; new fuel REST use follows G7 server-side credential policy, not a copied BuildConfig secret pattern.

[Opinet service plans](https://www.opinet.co.kr/user/custapi/custApiInfo.do) list general API free access/application and 300 calls/day; premium bulk/change services are not selected. Public plan numbers do not establish reset/burst/error charging or ASRA entitlement. An authorized Opinet credential is required for later live use, but this audit found no entitlement evidence and did not inspect credentials: first reconcile existing nonsecret account evidence before deciding any new application is necessary. Native Kakao capability is not Opinet entitlement.

The official Opinet copyright notice on those pages requires appropriate permission for commercial benefit and attribution. [Kakao operating policy](https://developers.kakao.com/terms/ko/site-policies) restricts unauthorized information reuse and caching; it is not a blanket cross-provider join grant. DEV display/join/normalization/ephemeral processing must be mapped to exact applicable terms, even without durable provider cache. No public “free” label closes G7-R. Do not confuse public Routing documentation with [partner-only APIs](https://developers.kakaomobility.com/affiliate/); no partner account is assumed necessary for the currently selected public operations.

### D. Applicable G7/G8 closure, owners and stages

| Gate | Required for this first-test scope | Who can supply it / what can wait |
|---|---|---|
| G7-D | Exact selected-operation allow-list; DTE/local consent and model/provider isolation; minimum origin/target fields only | Agent prepares and verifies. No active-trip export schema needed. |
| G7-R | Opinet station/product and Kakao discovery/route/SDK display, association and retention rights for this DEV use | Agent extracts exact grants. Accountable rights review/vendor grant only where public/issued terms leave a real gap. No G3/cheapest/detour license acquisition. |
| G7-E | Existing Kakao app access plus actual selected Opinet entitlement, account-scoped quotas/reset/burst/uncertain attempt/IP conditions | Agent reads accessible nonsecret metadata; account owner only for inaccessible authenticated approval/terms. No automatic new Kakao app, premium or static IP. |
| G7-P | Reviewed actual precise-location flow, purpose/consent, controller/recipient roles, lawful retention/deletion and transfer applicability | Agent produces data map/tests; accountable operator/qualified legal reviewer supplies unresolved legal conclusions. OS location permission is not new-cloud-purpose consent. No guessed blanket private-DEV exemption or legal registration requirement. |
| G7-S | Actual authenticated scoped client, replay/body binding, allow-listed destinations, least privilege, rotation/revocation and payload-free errors/logs | Agent implements/verifies later. Existing internal model DEV bearer alone does not satisfy the frozen fuel auth contract. Native SDK identifiers remain separately classified. |
| G7-Q | Durable atomic account/session reservation, dispatch fence and uncertain-attempt conservation; shared SDK/direct usage accounted | Agent later tests actual store. One-user test does not waive restart/race/replay semantics. |
| G7-C | Approved known tariff or enforceable bounded liability, per-operation attempt/timeout/retry meters, AWS retained/variable costs and caps | Agent computes/reconciles; accountable cost approval only when required. Unknown price is not zero. First-test spend must be bounded before calls; later invoice evidence cannot be fabricated in advance. |
| G7-O | OFF defaults, kill/circuit, provider failure isolation from existing guidance | Agent drills under separately authorized DEV scope. No provider failure may stop current KNSDK guidance. |
| G8-W | Real separate provider serializers; schema 1.3 untouched; unknown enum/version fail-closed | Agent later implements/tests against pinned old inputs. |
| G8-C | Actual archived old-client provenance and future bounded client/broker certification | Agent archives/hashes available GitHub binaries; physical tester later proves real UI/client behavior. JS parser emulation is not APK proof. |
| G8-N | Authenticated exact bundle negotiation including D-041/D-043 applicability versions and deployment/profile epochs | Agent later verifies. Discovery is not permission. No old-client automatic upgrade. |
| G8-F | Scoped DEV/account/build allow-list, OFF by default, authoritative kill/fences | Agent later verifies on real control boundary. Entitlement cannot be manufactured by flag. |
| G8-L | First ledger schema with exact readers/writers/settlers, restart/replay/budget conservation | Agent later verifies real retained store. No future schema migration need be performed; unknown/new states blocked, no in-flight rewriting or reset-on-deploy. |
| G8-R | Compatible disabled rollback target, in-flight settlement and mixed/restarted-worker tests | Agent later drills. No refund of uncertain spend or restore of old budget snapshot. |
| G8-T | Versioned payload-free diagnostics and complete cost consumer behavior | Agent tests unknown cost/schema, never payload logging. No non-existent dashboard infrastructure required. |
| G8-D | Immutable source/artifact/schema/build manifest, reviewed isolated resource diff, fresh CI and scoped DEV rollout | Agent prepares/deploys only in a later authorized task. Production/beta/iOS activation remains OFF. |
| G8-X | Real local broker composition, disclosure/confirmation, remote-control race and atomic revision checks | Agent implements later; physical tester confirms same candidate/entrance/route and no early execution. |

For the selected proxy, preserve G7/G8's minimal future topology: separate HTTP API + Lambda/version/alias, provider Secrets Manager references, bounded CloudWatch, **one retained on-demand DynamoDB control ledger** for replay/quota/metering. This audit creates none. Avoiding price/G3/G6 does not erase the durable control requirement. No NAT, EC2, RDS or static egress unless issued provider requirements justify them. Existing model stack is not repurposed. Exact prices, retention horizons and deploy diff require later verification; this is not cost approval.

Future meters are discovery + detail + required identity/transform + current-to-station route + SDK usage, plus explicitly reserved refresh/retry attempts. There is no baseline + N via term for standalone. Candidate cap must be fixed within approved remaining quota/cost before dispatch; no number is invented here. Unknown billing retains an uncertain reservation. Public provider maxima are not approved ASRA fan-out limits. A single qualified candidate can suffice for a bounded navigation test; no exhaustive nearest/cheapest claim is required.

Unavoidable human/external facts are limited to actual provider grants that are not otherwise available, owner-only authentication/acceptance/secret entry if acquisition is later needed, accountable unresolved legal/cost approval and the physical user's current DTE/readback/confirmation/device observations. Agent must do accessible GitHub/AWS/document extraction, manifests, CI, implementation and deployment verification itself in the corresponding later tasks. No user action is needed for the selected next archive task. No enquiry, new account or manual packet is requested now.

### E. Shortest dependency path, with parallel work

There is no justified calendar-duration estimate or guaranteed end-to-end closure date: the source-authority gaps are real. This is the shortest dependency path under the **existing** contracts, not a promise that missing G4 evidence exists.

1. **Establish selected-source feasibility and permissions**: G2-R and G4-ID/ADDR/CRS/CONTROL/ENTRY/ROUTE/TIME/RIGHTS documentary authority; product semantics and existing Kakao entitlement review; G7-D/R/P/C preflight. Resolve source feasibility before purchasing access or building live transport. Keep G3 enquiry/calibration/price/detour off this path.
2. **Qualify scoped access and collection**: reuse permitted Kakao capabilities; reconcile actual Opinet entitlement and acquire only missing authorized access in a separately approved task. Fix real quota/cost/auth/retention profiles (G2-E, G7-E/S/Q/C). Vendor involvement is conditional on missing grants/semantics, not an automatic errand.
3. **Build the bounded disabled implementation** after scope authorization: reuse offline cores; implement non-model provider adapters/control ledger + exact G8 wire/negotiation, and Android policy/broker/disclosure/confirmation composition. Parallelize backend/control and Android fixture-driven work after stable source/contract prerequisites. Do not reimplement the completed evaluators. All live flags stay OFF.
4. **Validate CI and isolated disabled DEV deployment**: G8-W/C/N/F/L/R/T/D, G7 controls; actual auth/privacy/ledger/rollback tests before provider dispatch. Then separately authorize capped evidence collection with fuel execution still OFF.
5. **Collect and qualify real station/product/identity/entrance/road-route evidence**: G2-W and remaining real G4 proofs; reject failures without substitutions. Associate actual terminal target with SDK planning. No fake profile injectors may qualify live evidence. G8-X planning/disclosure/race tests can run without starting guidance.
6. **Authorize only the certified test build/session** once applicable proofs are present; run the physical test below. Freeze its actual DTE, source/bundle/revision manifest and redacted result evidence. Only this step may yield a bounded first-navigation PASS; nothing in this audit enables it.

Dependencies without a false cyclic “full live PASS before first call”: documentary grant/protocol approval → OFF deployment/control proof → capped collection with execution OFF → source qualification → test-scoped execution. Physical-only G4-ROUTE/G8-X obligations are completed by the controlled terminal test after all pre-execution checks; final PASS waits for them.

Parallelizable before live access: G8-C archive provenance, exact public/account-document rights mapping, G4 source/CRS/entrance qualification planning, G7 privacy/cost preflight. After source definitions stabilize: offline client integration and server controls. G1 calibration, G3 source acquisition, G5 price and G6 active-trip work are **deferred claim tracks**, not prerequisites or extra tasks in this Work.

```mermaid
flowchart TD
  A["G2/G4 source and rights proof"] --> B["G7 scoped access and controls"]
  B --> C["Disabled implementation and DEV proof"]
  P["G8-C archived client provenance"] --> C
  C --> D["Capped real evidence qualification"]
  D --> E["G8-X physical confirmation and navigation"]
```

### F. Exact first physical Android fuel test — definition only, NOT EXECUTED

**Preconditions:** authorized DEV build/bundle and all applicable pre-execution proofs above; same supported physical Kia YP 2.2 diesel scope; safely parked with ordinary fuel state and no low-fuel warning/urgent request; current accurate location under qualified policy; SDK active guidance positively ABSENT. No test requires driving, refuelling, induced warning, depletion or OBD.

1. Say **“경유 주유소 찾아줘.”** Expect existing schema 1.3 ordinary FUEL proposal with requested DIESEL and no opening/reachability/price/active-trip constraint. Unexpected or extra requirements fail closed; do not strip them.
2. Read the **actual current displayed numeric DTE R km**, enter USER_REPORTED / km / DIESEL in the same request, review its readback and explicitly confirm it. R is a recorded test input, **not a preset number**; historical 469 km is not reusable. Keep vehicle_sensor_verified=false.
3. Build a bounded real candidate cohort under approved quota. Require stable REAL_PLACE, exact diesel FEATURE_MATCH, unique G4 station/entrance identity and qualified current directed road route. Filter using unrounded canonical metres: route distance d <= 1000×R; equality qualifies only for the diagnostic, never safety. Exclude d > R after unit normalization; missing evidence or veto never gets a geometric/model fallback.
4. Select among qualified current in-estimate candidates by shortest driving ETA, then road distance, then stable provider-ID tie-break; compare only compatible request/options/generation. Describe it as a candidate from the checked set, not a nationwide/nearby exhaustive optimum. Partial/unqualified candidates are omitted with coverage disclosed; no “nearest” superlative. No price is displayed, used for rank or traded for extra distance.
5. Read/show the selected actual name, requested diesel, **user-reported R km** and **road-route d km** with truthful display rounding. Deliver: **“사용자께서 입력한 계기판 주행가능거리는 R km이고, 이 주유소까지 도로 경로 거리는 d km입니다. 계기판 수치는 추정값이며 실제 도달 가능 여부는 확인하지 못했습니다. 영업 여부 확인 불가. 도착 시 운영 여부 확인 불가.”** State both operating unknowns separately when unproven. No “갈 수 있다/안전하게 도달/연료 충분/영업 중” wording. State **“확인한 후보 중 선택한 주유소이며 주유 성공을 보장하지 않습니다.”**
6. After the complete uninterrupted disclosure, ask **“이 주유소로 길안내를 시작할까요?”** Require a new local **“이 주유소로 안내 시작해.”** bound to the displayed candidate, current report/identity/entrance/route/operating/policy/backend/session/control revisions. Earlier “네”, range readback consent or model text is not execution consent.
7. Immediately recheck those revisions, absence of active guidance, source validity, no negative/conflict, warnings-complete and current kill/entitlement state. If SDK planning/snap/recalculation changes target or the compared route, invalidate and re-evaluate/reconfirm; do not execute a different path using old consent.
8. Expected result: actual device-local KNSDK route/guidance starts **once**, for the same qualified station entrance and legal approach; real route/guidance UI and authoritative SDK callback/state agree. No simulation or mere successful function return. No navigation before consent. Record physical evidence of target/route/disclosures/confirmation and build/epoch provenance with sensitive content redacted. Starting verified real guidance while safely parked suffices for this first navigation-start test; arrival, actual fuel purchase and reachability remain unproven.

**Negative/block conditions:** urgent or warning state; explicit reachability/open/price condition; unsupported/recalled/nonnumeric/unconfirmed DTE; d>R; unknown/unverified active-trip status or active guidance; missing/mismatched diesel or place/identity/entrance/route; unsupported CRS, stale/revised origin/route/input or out-of-order response; operating closure/conflict/unresolved negative history; missing/interrupted warning or early/stale confirmation; unknown version/client/policy, revoked rights/kill, auth/quota/cost failure, provider timeout or malformed evidence. Every case forbids fuel execution and does not interrupt an already-running navigation session. A source-free operating UNKNOWN alone is not a failure. Test denied cases separately without creating actual road hazards.

The result label must remain **bounded ordinary Android fuel navigation-start PASS**. It cannot close G1-B..G/G3, prove current fuel stock or successful purchase, or certify cheapest/active-trip/iOS/whole V1.

### G. First closable bounded slice and one successor

No full source-dependent live gate can truthfully be closed now. **Select the already-existing G8-C archive/golden-provenance subset**, not a new gate/evaluator. It is a required parallel prerequisite with immediately available tool evidence and a real expiry deadline.

GitHub artifact metadata rechecked for run 35623630208:
- artifact ID `10650184913`, name `ASRA-debug-v0.5.11`, expired=false;
- API-reported archive digest `sha256:885d91ab285bea53b0f62087a26efa0d2909cf1fa6518efe4268c566f1acee2c`;
- expiration `2026-09-28T16:10:09Z`.
This is metadata only: bytes were not downloaded/archived in this audit, and that digest is **not asserted to be the inner APK hash**.

Closure evidence for the next bounded slice: actual downloaded archive verified against reported digest; inner APK SHA-256, Android package/version and signing-certificate fingerprint; pinned implementation/workflow/schema/Android parser blobs; durable private GitHub asset location plus retrieval/hash recheck; row distinguishing CI-built v0.5.11 from the historically installed FUEL-01/FUEL-02 APKs. Preserve originals, no rebuilding-and-calling-it-archived, SDK reverse engineering or credential extraction. Archive only artifacts permitted by existing dependency/distribution terms; keep access private. If bytes/rights are unavailable, report the exact unresolved row, never substitute source emulation. A manifest alone is not runtime golden verification.

The workflow contains no provider credential injection and uses seven-day artifact retention; source configuration alone is not a secret-scan or physical-build match. Handle any unexpectedly sensitive material without output/publication. Full G8-C client certification and G8-X remain OPEN after archive-only success. Source qualification remains the main serial frontier; archiving does not bypass it.

**Single successor (also CURRENT_HANDOFF):** GPT-5.6 Sol Medium — G8-C의 기존 Android v0.5.11 실제 CI APK를 만료 전에 보존하고 archive/golden provenance manifest만 확정한다. run 35623630208 / artifact 10650184913을 직접 내려받아 archive digest와 내부 APK SHA-256·package/version·서명 인증서 지문·source/schema/parser blob을 대조하고, 같은 private GitHub 저장소의 지속 보존 위치에 보존한다. 이전 FUEL-01/FUEL-02 실기기 APK와 동일하다고 추정하지 않으며 미확보 행은 OPEN으로 기록한다. 기존 offline evaluator 재구현, Android/backend 변경, AWS/provider 호출·배포·활성화 없이 종료한다.

Recommended model: **GPT-5.6 Sol / Medium**, a bounded artifact/provenance engineering task. No user action is required in advance. Stop this audit after the documentation commit.

---

## Historical audit material — superseded applicability and successor choices

The text below retains the original strict-flow inventory and evidence history. Any original “all 59 OPEN”, universal G1/G3 prerequisite or old next-task statement is historical. Current inventory/applicability/ordering is defined exclusively above: 58 OPEN, with 28 applicable blocking proof families and 30 claim-specific non-blocking families for the selected bounded topology.


> Current applicability: D-041 / [G3 §17](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md). The original strict-flow map/critical path below is historical for its universal G3 requirement; use the bounded ordinary branch update immediately below. No gate closure or runtime activation.

Date: 2026-09-21
Audited main: `243e204b91cd3f45ab746149d1136eac5bfe53e9`
Original audit status: **AUDIT COMPLETE / ALL 59 LIVE SUBGATES OPEN / NO ACTIVATION**
Current status after addenda: **G1-A narrow scope CLOSED / 58 LIVE SUBGATES OPEN / G3-S OPEN, qualified source NONE / NO ACTIVATION**
Scope: sequencing and evidence ownership only. This is not FUEL-G9, a new implementation slice, or a live PASS.

## Current bounded ordinary branch — D-041, 2026-09-21

Inventory remains **58 OPEN / G1-A narrow scope CLOSED**. The seven G3 subgates S/R/I/C/O/F/A remain OPEN. Their acquisition of positive operating evidence is conditional/non-blocking for an ordinary non-urgent standalone flow that explicitly discloses both states as unknown. Do not subtract seven and label “51 remaining gates” as a closure count. These seven are still blockers for their operating claims, and qualified negative/conflict vetoes cannot be waived.

Revised logical critical path for that branch:
1. Preserve G1-A scope; qualify G1-B..G, with reserve/support-domain review not assuming a successful purchase at the target.
2. Qualify actual selected G2/G4 station/product/entrance/route evidence and applicable G7 rights/privacy/auth/quota/cost. No source/coordinate/identity gate is waived.
3. Separately version/test the local applicability/disclosure/consent contract under G8. Old clients retain their stricter floor; missing/unknown policy blocks. Offline diagnostics cannot activate execution.
4. After applicable G7/G8 permissions and separate implementation/deployment authorization, collect real evidence under existing admission/rollback/ledger restrictions. No such authorization is supplied here.
5. Compose ordinary standalone mandatory REAL_PLACE/FEATURE_MATCH/RANGE_INPUT/DRIVING_ETA/REACHABILITY bundle; both operating statuses remain explicit UNKNOWN/UNVERIFIED if unproven. No qualified closure, unresolved negative hold or conflict; no active trip, price/operating condition or urgent/unsupported risk.
6. Physically verify separate visible/spoken unknown disclosures, warning-complete generation, explicit local confirmation and final atomic recheck before any future bounded station-destination execution PASS. Such a PASS is not VERIFIED service availability or guaranteed refuelling; original fuel scenario/range/rights acceptance still applies.

G3 source work may be deferred; KNOC enquiry stays HOLD. G1 calibration and G2/G4/G7 documentary qualification remain independent parallelizable work only when separately scoped. G5/G6 strict request branches retain their previous prerequisites; no cheapest/active-trip fallback. Existing numerical policies remain unapproved and all live registries disabled.

Original dependency tables and diagrams below continue to describe strict operating-claim flows. Their G3→positive-bundle edge is **conditional** under D-041, not an unconditional edge for the bounded ordinary flow. Shared rights apply only to data actually used; source-free UNKNOWN is not source entitlement.

## 1. Verified baseline and audit limits

MASTER → PHASE MODEL PLAN → CURRENT HANDOFF → G1–G8/baseline → scenario/test/decisions/cost documents were retrieved at the pinned main in the requested order. No AGENTS.md exists in its recursive tree.

GitHub Actions [35605214142](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35605214142) is completed/success at `c2cf8f7b5add4353b8cae2c394a5dc7bcd14e969`. Compare from that SHA to audited main contains only six docs changes. Recorded 439 backend PASS/0 FAIL plus Android regression/build PASS therefore remain applicable to the unchanged code. This audit did not rerun tests or create new device evidence. G8 archived APK proof is not supplied by current-source emulation or synthetic goldens.

Toilet/FUEL-01/FUEL-02 CLOSED PASS preserved. Model Interpreter 1.3 and /v1/interpret unchanged. G1 registry EMPTY; all live fuel sources/registries DISABLED; actual REACHABILITY UNKNOWN/UNVERIFIED. Fuel recommendation, confirmation and navigation remain disabled.

AWS Core read only existing Seoul stack metadata and model Lambda aliases: asra-model-interpreter-dev UPDATE_COMPLETE; aliases empty. These narrow reads do not certify account-wide absence of other resources, provider readiness, runtime auth, a deployed ledger or rollback safety. Repository/current handoff record no deployed fuel provider endpoint. No AWS write, invocation, log/secret-value retrieval, provider request, account application or vendor communication occurred.

This audit uses frozen source findings as dependency evidence, not renewed claims of current commercial entitlement. No legal clearance, provider availability or guaranteed acquisition date is asserted.

## Post-audit closure update — G1-A, 2026-09-21

G1-A is now **CLOSED for one narrow physical test-vehicle/display domain**. The owner supplied Kia The New Carnival YP / `YP9ABF-T-9`, 2.2 diesel, 2019 type/model label with 2018 year descriptor, and a parked dashboard observation showing a fuel-pump-linked numeric `469 km` remaining-driving-distance display. Official Kia source matching and explicit exclusions are recorded in [G1-A vehicle scope evidence](PHASE_5_FUEL_G1A_VEHICLE_SCOPE_EVIDENCE.md).

This reduces the current OPEN inventory from 59 to **58**. It does not close G1-B..G, populate the runtime registry or qualify REACHABILITY.

The next project-critical existential check is **G3-S actual authoritative station-operating source feasibility/authority evidence**. It can be researched from public/official sources without provider activation. No account/key/application or live call is authorized.

## Source feasibility update — G3-S, 2026-09-21

[G3-S official-source evidence](PHASE_5_FUEL_G3S_SOURCE_FEASIBILITY_EVIDENCE.md) records **OPEN / qualified source NONE**. This completed research does not close a gate: current inventory remains 58 OPEN with G1-A narrow scope CLOSED.

Public Opinet and government catalogue evidence concerns prices/facilities/administrative licensing; no reviewed source establishes station-specific fuel schedule plus current closure/reopen/exception authority and complete temporal semantics. Public websites and inaccessible leads do not provide access or operational completeness proof. This is a bounded evidence gap, not proof that every private source is unavailable.

The positive-fuel critical path remains blocked by G3-S independently of G1 numeric calibration. G3-R/I/C/O/F/A and all other live gates retain their original dependencies. Existing source enquiry draft is in the dossier; no enquiry has been sent. No new gate or engineering slice is introduced.

Sections 2–8 retain the original audit's historical sequencing perspective; current status and successor task are stated in the addenda and final section.

## 2. What is and is not closable now

**First selected existing gate: G1-A — supported vehicle/display/domain.** It is the earliest bounded prerequisite that can be pursued without buying provider access, enabling transport, designing another offline evaluator, or collecting numerical safety margins. The actual vehicle/display is absent from repository evidence; tools cannot truthfully infer it. One minimal factual user input is unavoidable (section 7). OEM document matching and evidence recording are agent work.

G1-A closure means a documented, actually matched *scope* for later qualification. It does not approve an executable numeric policy, populate the live registry, establish any bound or prove reachability. G1-B..G remain OPEN. If the actual display meaning cannot be established, G1-A also remains OPEN. The choice is an actionable closure target, not a claim that a gate has already closed or will necessarily close.

G3-S source acquisition is a separate **existential blocker** on every positive fuel route: no source providing qualified station-specific operating/exception data is currently established. A general Opinet key will not resolve it. Feasibility/rights work for G3 should run in parallel when separately authorized; do not invest in live transport on an assumption that an operating feed will appear.

No complete live fuel acceptance gate can be marked PASS from current CI alone. Tools-only work in the inventory means externally supplied facts are not intrinsically needed for that engineering proof after prerequisites; it does not authorize that future implementation/deployment in this Work.

## 3. Complete OPEN inventory, owner and action

All 59 rows are **OPEN**, including where an offline mechanical subset is implemented. Cross-references to G1–G8 in the source tables are dependencies, not extra unnamed feature gates.

Classification:
- **T**: agent with GitHub/AWS/document tools can produce/verify the engineering or documentary evidence after prerequisites. Current task still prohibits implementation/deployment.
- **P**: actual provider/account entitlement or authorized account evidence required.
- **V**: vendor/operator/authority confirmation, data grant or contract required; public exact authoritative evidence can satisfy a fact if it actually exists.
- **L**: legal/privacy/data-rights review by a competent reviewer and accountable operator, not an LLM legal approval.
- **C**: independent real-vehicle/route/control-point calibration or qualified measurements.
- **A**: Android physical-device evidence.
- **U**: unavoidable owner/user fact, consent or accountable approval. This additional marker does not make vendor/legal/calibration work a chore assigned to the user.

Agent drafts, researches public official documentation, extracts exact grants, prepares redacted evidence manifests and performs tool-accessible checks. Provider supplies its own authority/semantics; counsel supplies legal conclusions; qualified assessors supply calibration/approval; a physical tester supplies device observations. Do not ask the user to copy files, run available tool checks or relay secrets.

| Existing gate | Class | Remaining closure evidence | Owner / concrete action | Prerequisite or shared evidence |
|---|---|---|---|---|
| G1-A | **CLOSED** | Narrow physical test-vehicle/display scope matched and documented | See [G1-A evidence dossier](PHASE_5_FUEL_G1A_VEHICLE_SCOPE_EVIDENCE.md); no numeric reachability policy | 없음 |
| G1-B | V,C | 독립 reference와 source overestimate bound | OEM 검증 specification 또는 자격 있는 calibration 수행·검토; 단순 DTE 차이 금지 | G1-A, G7-P/C |
| G1-C | C,T | stationary depletion·continuity 근거 | 시험 담당이 조건별 소비/관찰 단절 근거 수집; agent가 재현 분석 | G1-A, G7-P/C |
| G1-D | V,C | 실제 drivable route/access 오차 bound | route 권한/독립 측정과 qualified entrance에 대한 오차 검증 | G4-CRS/CONTROL/ENTRY/ROUTE, G7-R/E/P |
| G1-E | V,C | scoped reserve 목적·최소치·변환 승인 | OEM 제한+독립 검토로 결정; 사용자 선호/임의 km는 승인 근거 아님 | G1-A/B/C/D |
| G1-F | C,T | 관찰/readback/route/location/clock freshness 수치 | 실측 시간·소비·clock 불확실성에서 도출 | G1-B/C/D/E |
| G1-G | C,T | risk/coverage/sample/holdout와 운영 승인 | 자격 있는 검토자가 profile 한정 승인; agent는 증거·재현성 확인 | G1-A/B/C/D/E/F |
| G2-E | P,V | ASRA 실제 endpoint/product entitlement·quota/IP | 계정 권한자가 신청/조건 수락; vendor가 발급 조건 확정; agent가 nonsecret 증거 검사 | G2-R, G7-P/C 사전 허용 |
| G2-R | V,L,T | 선택 station API의 use-specific 권리 | agent는 정확한 약관/공개 grant 매핑; 불명확 권리는 vendor 서면 답변·권한자 계약/법률검토 | 없음; G7-R과 공동 dossier |
| G2-W | P,T | authorized success/empty/error pinned wire | 나중에 승인된 수집/원본 provenance/비밀제거; synthetic 교체 금지 | G2-E/R, G7 수집 허용, G8 disabled DEV 증거 |
| G2-P | V,P | endpoint/product 금액·단위·세금·payment | vendor 의미 확인+허가된 wire 대조; G5-B와 공동 증거 | G2-E/R/W |
| G3-S | V,P,T | 실제 operator authority·coverage·access·wire | 운영자/chain의 해당 branch 권한과 실제 제공 방식 증명; agent가 서류/예제 검증 | 문서 수집은 독립; 실제 접근은 G3-R, G7 허용 |
| G3-R | V,L,P | 운영정보 derived/cache/display/join·요금 | 제공자 권한/계약 담당과 검토; 무료 웹 열람은 불충분 | source 후보 G3-S; 공동 acquisition, 순환 승인 없음 |
| G3-I | V,T | station/product/access/entrance binding | agent 검증, source owner lifecycle 자료 | G3-S, G4-ID/ENTRY/ROUTE |
| G3-C | V,T | effective hours/holiday/overnight/exception | source-owned dictionary/complete examples+calendar 권한·범위 | G3-S/R |
| G3-O | V,P,T | 실제 pump/product·closure/reopen update coverage | 운영자 원천 및 누락/heartbeat/gap 검증; schedule만으로 폐쇄 금지 | G3-S/R/I |
| G3-F | V,C,T | source time·age/latency/gap expiry 근거 | 제공자 보장과 허가된 관측; 임의 TTL 금지 | G3-C/O, G7 수집 허용 |
| G3-A | V,C,A | arrival/service horizon과 불확실성 | 실제 ETA·출발·접근/queue/service bound 및 미래 효력 증거 | G3-I/C/O/F, G4-ROUTE, route/clock 근거 |
| G4-ID | V,P,T | namespaced IDs/incarnation/branch lifecycle | 제공자 authoritative crosswalk·변경/재사용 자료; agent unique binding 검사 | G2-E/R/W, G4-RIGHTS |
| G4-ADDR | V,P,T | official road/lot equivalence | 공식 주소 relation/schema·효력일·권리 확보 후 대조 | G4-RIGHTS |
| G4-CRS | V,T | KNOC datum/projection/axis/unit·target operation | 원천 정의와 공식 transform 경로 증명; alias 추정 금지 | G4-RIGHTS |
| G4-CONTROL | V,C,T | 독립 controls·holdout residual·threshold 승인 | 측량/독립 reference 담당 수집; agent forward/inverse/residual 분석 | G4-CRS, G7-P/C |
| G4-ENTRY | V,P,C | vehicle entrance/방향/통행제한 | 운영자/도로권한/허가 데이터로 centroid와 분리 | G4-ID/ADDR/CRS/CONTROL, G4-RIGHTS |
| G4-ROUTE | V,P,A | snap/terminal legal connectivity·SDK target | route vendor 의미·허가된 검증+향후 device target 보존 | G4-ENTRY, G7/G8 제한 DEV 준비 |
| G4-TIME | V,C,T | ID/address/coordinate/entrance time·변경·expiry | source별 관찰/효력/갱신/정정 semantics 및 근거 있는 expiry·reconciliation 검증; 임의 TTL 금지 | G4-ID/ADDR/CRS/ENTRY, 실제 source 권한 |
| G4-RIGHTS | V,L,P | association/derived/cache/display/retention | source별 서면 권리 및 실제 quota/cost 범위 검토 | 없음; G7-R/E/C 공동 dossier |
| G5-S | V,P | TRADE event/zone/precision/corrections | KNOC 공식 의미와 허가된 변경/미변경 예제 | G2-E/R/W |
| G5-B | V,P | KRW/unit/tax/payment/service basis | G2-P 공유; product·basis exact scope | G2-P |
| G5-F | V,C,T | cadence/lag·approved age/clock/coherence | 제공자 의미+허가된 관측/승인; retrieval 대체 금지 | G5-S/U, G7 수집 허용 |
| G5-C | V,P,T | 전체 discovery/eligibility/price cohort | provider completeness+E/X/U reconciliation와 실제 qualified evidence | G1 승인, G3/G4/G5-F/I, discovery 권리/범위 |
| G5-U | V,P,T | ordering/correction/complete snapshots | source-owned 순서/정정 semantics와 관측 | G2-W, G5-S |
| G5-I | T | live identity lifecycle와 price attachment | agent 실제 G4 certificate·revision 교차검증 | G4 live binding, G5-S/B/F/U |
| G5-R | V,L,P | price comparison/cache/display 권리·비용 | G2-R/G7-R/E/C 증거 재사용, inferred grant 금지 | G2-R/E |
| G6-ACTIVE | V,A | SDK remaining snapshot/stop-progress lineage | SDK 공식 semantics 및 실기기 atomic snapshot/REST 연계 | G6-RIGHTS, G7-D/P, G8-C/X |
| G6-DEST | V,A | 같은 final target/entrance/stops 보존 | 실제 SDK/provider target-snap·순서 비교 | G6-ACTIVE, G4-ROUTE |
| G6-CONTEXT | V,P,T | 공통 traffic/map/model/options | provider의 비교 가능한 snapshot authority; 동시 요청만으로 불충분 | G6-RIGHTS, route entitlement |
| G6-TIME | V,C,T | route source/computation time·expiry | provider 의미와 승인 freshness/clock profile | G6-CONTEXT |
| G6-ACCESS | V,C,A | ingress/service/egress continuation | qualified entrance와 합법적인 출차/후속구간 검증 | G4-ENTRY/ROUTE, G3 service scope |
| G6-NUMERIC | V,C,T | units/total/rounding·uncertainty claim | complete-route reconcile와 qualified 불확실성 검토 | G6-CONTEXT/TIME/ACCESS |
| G6-RANK | T | complete feasible domain·목적·비교 | 실제 동등-context cohort 검증; vector 유지 | G1/G3/G4, G6-DEST/NUMERIC, 조건부 G5-C |
| G6-EXEC | T,A | atomic recheck·destination mutation/recovery | 향후 구현+실기기 성공/실패/UNKNOWN 상태 확인 | G6-ACTIVE/DEST/ACCESS/RANK, G8-X, 최종 acceptance |
| G6-RIGHTS | V,L,P | route export/cache/comparison/derived rights | SDK+REST 각각 권리/위치처리/비용 | G7-R/E/P/C 공동 dossier |
| G7-D | T,L,V | field flow·목적·SDK export·LLM 격리 | agent 실제 selected-flow allow-list 감사; 권한자는 목적 승인 | 선택 source/operation, G7-R/P; active export는 G6-RIGHTS |
| G7-R | V,L,P | 모든 적용 provider 권리 | G2-R/G3-R/G4-RIGHTS/G5-R/G6-RIGHTS 모아 operation별 승인 | source 후보; 계정 신청 전 권리 경로 확인 |
| G7-E | P,V | 실제 endpoint quota/reset/burst/IP/tariff | 발급 조건 검증; shared SDK/direct account 사용 포함 | G7-R, G2-E 및 selected-source entitlement |
| G7-P | L,U,T | 법률/역할/동의/retention/transfer·deletion | 법률 전문가/운영 책임자 판단; agent 구현증거 검사; 사용자는 본인 동의만 | field-flow 초안 및 목적, selected rights; deletion 실증은 제한 DEV |
| G7-S | T,P | 실제 auth/replay/rotation/IAM/SSRF/redaction | 향후 agent 구현·검증; 계정권한 필요한 승인만 사람 | G7-D/P, approved auth/entitlement; G8-N/F |
| G7-Q | T,V,P | durable atomic budget·uncertain/crash | 실제 ledger 경쟁/재시작/공유사용 대조 | G7-E/C/S, G8-L |
| G7-C | T,V,P,U | tariff/bounded liability·caps·invoice | agent meter 계산/대사; vendor 요금·권한자 비용한도 승인 | G7-E, 선택 topology; 관측 후 invoice reconciliation |
| G7-O | T,A | kill/circuit·navigation 불간섭 | 제한 DEV fault drills+최종 Android 증거 | G7-S/Q/C, G8-F/R/D |
| G8-W | T | 실제 endpoint serializers+model1.3 보존 | 향후 runtime golden/strict-schema 연계 검증; offline suite만으로 닫지 않음 | 승인된 endpoint 구현 범위 |
| G8-C | T,A | certified clients·archived provenance·broker | agent GitHub artifacts/hash/source 검사; 향후 실제 APK/device 검증 | archive 확보; future broker 구현은 후속 승인 |
| G8-N | T | 실제 authenticated exact negotiation | runtime scope/control/version 실패 검증 | G8-W/C, G7-S auth 근거 |
| G8-F | T | 실제 OFF/isolation/kill/fencing | env/account/build/entitlement 실제 negative drills | G8-N, G7-E, control state |
| G8-L | T | reader/writer/settler·보존 migration | 실제 retained ledger에서 counters/replay 보존 검증 | ledger 설계/권한, G7-P/E/C, G8-W |
| G8-R | T | rollback/inflight/mixed-version drill | compatible disabled target+settlement+counter 보존 | G8-L/F, immutable versions |
| G8-T | T | 실제 telemetry consumers/redaction | old/new consumers 및 unknown cost·no payload 실증 | G7-C/S, meter versions |
| G8-D | T,U | manifest/resource diff/current CI/staged DEV | agent change set 검토·검증; 사람은 필요한 비용/배포 권한만 | G8-W/C/N/F/L/R/T 준비와 G7 사전 gates; 최종은 disabled DEV 증거 |
| G8-X | T,A | local atomic broker/remote revocation race | 실제 client/control protocol+device race/restart 증거 | G8-C/N/F/R, G1~G6 적용 evidence, 별도 실행 승인 |

### Source traceability

Inventory is normalized from the following existing OPEN tables; historical planned-test headings do not override each document's later implementation verification:
- [G1 §11](PHASE_5_FUEL_REACHABILITY_POLICY.md): 7; [G2 §12](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md): 4.
- [G3 §13](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md): 7; [G4 §12](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md): 8, including G4-TIME.
- [G5 §14](PHASE_5_FUEL_PRICE_QUALIFICATION_CONTRACT.md): 7; [G6 §12](PHASE_5_FUEL_DETOUR_CONTRACT.md): 9.
- [G7 §13](PHASE_5_FUEL_CLOUD_PROVIDER_CONTRACT.md): 8; [G8 §14/17](PHASE_5_FUEL_DEPLOYMENT_COMPATIBILITY_CONTRACT.md): 9.
- [Architecture baseline](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md), [test status](ASRA_TEST_STATUS.md), [cost ledger](ASRA_COST_LEDGER.md) retain umbrella gates and historical evidence.

Total 7+4+7+8+7+9+8+9 = 59 distinct existing subgates. Shared parent references are not additional closures. G4-TIME applies to every live binding/attachment even where a row abbreviates the dependency as “G4 live binding.”

### Shared acquisition and acceptance dependencies

Rights rows reference the same operation-specific dossier instead of demanding duplicate contracts. Public source facts, proposed purpose and draft fields can be reviewed together before an account exists. Issued account conditions then bind entitlement; semantic documents may be acquired without live requests. A vendor-provided authorized example can qualify wire evidence without ASRA sending a live HTTP call, provided provenance and actual format are established.

Some acceptance rows are composite. G7-P includes legal review **and** implemented deletion; G7-C includes tariff/budget approval **and** observed reconciliation; G8-D includes pre-deployment manifest/diff **and** actual deployed evidence. Split proof collection into preflight, restricted verification and final closure; do not mark the whole row CLOSED after its paperwork subset. This avoids a circular demand for a deployed-system test before any disabled test deployment is permitted.

G7-S/G8-N share an auth prerequisite rather than requiring each final PASS before starting the other. G8-L/G7-Q share approved durable state semantics; implement/test them in a later isolated disabled verification stage, preserving counters. G8-X/G6-ACTIVE similarly permit source/SDK inspection first, but full execution qualification waits for final integration. No cyclic reference grants premature live admission.

## 4. Dependency map and stage barriers

The arrows show prerequisite flow, not estimated duration. Nodes are work groups within existing gates, not new gates.

```mermaid
flowchart TD
  S["G1-A actual scope"] --> C["G1-B to G numeric qualification"]
  R["G2/G3/G4 rights and source authority"] --> I["G4 identity, CRS and entrance"]
  R --> O["G3 schedule and operations"]
  I --> C
  I --> A["G3 arrival and route evidence"]
  O --> A
  R --> P["G7 purpose, entitlement and budgets"]
  P --> D["G7/G8 disabled DEV verification"]
  D --> V["Authorized evidence-only collection"]
  I --> V
  O --> V
  V --> A
  V --> C
  C --> B["Complete local evidence bundle"]
  A --> B
  D --> B
  B --> X["G8-X local recheck and physical fuel PASS"]
```

The map groups qualification and validation: source/CRS documents may precede deployment; measurements requiring provider traffic can only follow authorized evidence-only collection. No live fuel recommendation is admitted during that collection. Disabled DEV proof can use synthetic sources with no credentials, but does not substitute for real provider evidence.

Optional request branches:

```mermaid
flowchart TD
  E["Qualified ordinary standalone evidence"] --> F["Standalone explicit-confirmation test"]
  E --> P["G2-P and G5 price qualification"]
  P --> Q["G5 complete comparable cohort"]
  Q --> H["Cheapest or ceiling physical test"]
  E --> D["G6 active baseline, context and destination"]
  D --> M["G6 mutation and recovery"]
  M --> T["Active-trip detour physical test"]
```

The ordinary branch cannot silently satisfy a cheapest/ceiling/active-trip request. Such requests stay blocked until their branches close. G5 PRICE remains unqualified without source-time/payment/freshness proof. G6 DETOUR is NOT_APPLICABLE/null only after positively confirming no active trip; unknown active state blocks that assumption.

## 5. Minimum critical path to real Android fuel PASS

This is a **logical critical path**, not a timed project schedule: source procurement/calibration duration is unknown, so no invented calendar critical-path duration is given.

1. **Identify support scope (G1-A)** and establish feasible authoritative operating/identity sources and use rights in parallel. If no G3 operating source or no defensible G1 numeric profile is obtainable, positive fuel PASS is blocked regardless of engineering progress. Keep unsupported profiles fail-closed; do not relax the mandatory floor.
2. **Complete acquisition preflight:** applicable G2/G3/G4 source authority and rights, G7 purpose/privacy legal basis, exact entitlement/quota/tariff and bounded cost approvals. G4 CRS/road-lot/entrance authority must be explicit. No speculative provider activation or secret creation. G1 measurement protocol/privacy/cost approval is also required before calibration.
3. **Later separately authorized restricted engineering/verification:** implement only missing runtime adapters/auth/durable controls/client bindings, using existing offline cores. Close the applicable G7/G8 preflight subsets; certify archive provenance/builds, exact serializers, OFF controls, version/ledger/rollback plans. A disabled DEV deployment requires a reviewed isolated resource diff and explicit scoped authority. Test actual ledger concurrency/rollback/replay/old clients with no live provider traffic first. CI, /health, account existence or a feature flag is never source evidence.
4. **Separately authorized non-executing source qualification:** only after rights/auth/privacy/quota/cost admission, obtain bounded real evidence and qualify G2 wire/product, G4 unique identity/CRS/control/entry/route and G3 schedule/current-status/freshness. Close G1-B..G numeric profile and G3-A arrival uncertainty/horizon using their independent evidence. Source-specific positive tests and negative outage/conflict/stale tests are required. Qualify real driving ETA to the proved entrance; geometric proximity is no substitute.
5. **Compose a fresh ordinary standalone local bundle:** REAL_PLACE, FEATURE_MATCH, confirmed RANGE_INPUT, OPEN_NOW, OPEN_AT_ARRIVAL, DRIVING_ETA and REACHABILITY all VERIFIED/satisfied/fresh/same revisions. Preserve USER_REPORTED and conditional-estimate limitations. No active trip is positively established. PRICE optional/unavailable is explicitly disclosed and excluded from claims; DETOUR is null/NOT_APPLICABLE, not zero. Use a qualified declared non-price objective; do not claim globally fastest/cheapest without the relevant coverage. Test data availability cannot be manufactured by hardcoding a station, city or coordinate; a source-limited supported domain must be explicit and driven by current records.
6. **Close execution compatibility and real-device acceptance:** G8-X broker/version/epoch binding and local atomic recheck; explicit new local confirmation; KNSDK target/entrance preservation; evidence refresh/expiry/cancel/reroute/input edits/late responses/restart/kill-switch and provider failure isolation. Stage the positive and negative tests on the exact future signed build. Capture redacted source/dependency revisions, CI/build digest, prompt/request class, consent and observed SDK outcome. No phone manipulation while driving; safe parked/operator-assisted procedures.
7. Record **scoped standalone Android fuel PASS** only after the complete sequence is observed. Existing toilet/FUEL-01/FUEL-02 remain closed. This is not full Phase5/MASTER feature completion, iOS parity, cheapest PASS or active-trip detour PASS. G5 requested-price and G6 active-trip branches must later pass for their claims; iOS remains its scheduled catch-up gate.

G4 route evidence, G3 arrival service horizon and G1 reserve/uncertainty are still required even on the shortest standalone path. Calling price “optional” cannot remove any mandatory fuel evidence. A failed full path may remain a safe-block PASS only, never a positive real-fuel PASS.

## 6. Parallel work and serial blockers

| Can proceed in parallel after separate authorization | Serial dependency / cannot shortcut |
|---|---|
| G1 actual scope/OEM semantics; G3 source feasibility; G2/G4 rights/authority document acquisition | Numeric calibration needs matched scope; operating qualification needs actual source and rights |
| G4 address/CRS source definitions; G8 existing artifact/provenance inventory; G7 field-flow/legal preparation | Positive identity needs qualified controls/entrance/lifecycle; archived hash alone does not certify device behavior |
| G1-B/C reference-protocol preparation; G3-C/O source semantic review | Actual measurements require consent/rights/protocol; G1-D needs qualified route/access |
| G7 quota/cost/account scope dossier; G8 rollback/ledger compatibility evidence plan | Real durable concurrency, replay/rollback and invoices need the eventual permitted runtime/account observations |
| G5 source-time/basis vendor clarification; G6 SDK/traffic/context rights clarification | Cheapest needs complete qualified eligibility/price cohort; active-trip execution needs preserved destination and actual SDK proof |

No G8 archive retrieval, vendor enquiry or calibration was started as an extra next task in this audit. These are identified parallelizable work, not parallel active assignments. No contract/contact/application has been sent.

## 7. First gate closure package — G1-A only

Why this first: it is a prerequisite to every numerical reachability profile, has a small bounded input gap, incurs no provider acquisition, and prevents researching/calibrating the wrong powertrain/display. It does not resolve the independent G3-S bottleneck or promise successful numeric qualification.

**Only unavoidable immediate user action:** identify the actual test vehicle's manufacturer, model, model year, powertrain/variant and which dashboard remaining-distance display is being reported. If not expressible unambiguously, a parked photograph of the display label or the relevant owner-manual page is sufficient supplemental evidence. Do not require VIN, registration, location, account, key, a new range value or driving/calibration. Redact incidental personal details. Existing repository records establish the sample USER_REPORTED 80 km, not the vehicle/display identity; do not ask the user to repeat that input test.

The agent then independently finds and pins the applicable official OEM manual/specification (edition, model-year/market/variant applicability, exact page/section/link and source date), verifies the described display and records one versioned **scope evidence dossier**, not runtime code:
- actual supplied configuration and evidence of applicability; any unverified configuration stays UNKNOWN;
- display identity, unit, definition, fuel-only vs combined-energy meaning, low-fuel/warning precedence and stated limitations;
- supported stationary reporting/use domain and explicit exclusions. Unknown EV/hybrid combined range cannot be relabelled fuel-only;
- mapping to an existing supported requested fuel type, without guessing consumption, capacity or manufacturer-approved compatibility;
- evidence provenance, reviewer/date, revision and unresolved mismatches;
- G1-A verdict and specific reason. Confirmed match closes only scope; insufficient/contradictory sources keep OPEN or mark scope unsupported. A future numeric profile must cite this dossier and separately satisfy G1-B..G.

**Acceptance:** actual configuration is matched to authoritative display semantics and a precisely bounded support domain with no unresolved material ambiguity. Merely naming a vehicle or linking a generic manual is not enough. No numeric source/depletion/route/reserve/freshness value is introduced. Registry stays EMPTY; REACHABILITY UNKNOWN/UNVERIFIED. A closed scope dossier is not an approved live profile.

No other user action is requested now. Future provider acceptance/MFA/private credentials, contractual decisions, legal sign-off, qualified calibration and physical device activity have separate owners and must wait for their bounded task. The agent must not turn this inventory into a list of errands for the user.

## 8. Preserved blockers and stop condition

- G3 source is unqualified; G4 address/CRS/control/entrance/route authority unqualified.
- G5 source-time/basis/freshness unqualified; missing/stale is not zero/fresh.
- G6 SDK baseline/context/destination mutation unqualified; current→station is not detour.
- G7 legal/privacy/auth/rights/quota/cost actual proofs OPEN; no free-API entitlement inference.
- G8 archived old-client golden, actual ledger/mixed-version/rollback and execution race OPEN.
- All 59 subgates remain OPEN after this audit. No offline suite is rerun or rewritten.
- No AWS resource/cost commitment, provider account/key/application, vendor contact, secret read or live HTTP call. Existing deployed resource charges can continue; this audit does not assert zero account cost. Unknown provider/calibration/legal costs remain UNKNOWN.

## NEXT EXACT TASK

**GPT-5.6 Sol Medium — 기존 G3/G8 범위에서 순수 offline operating-applicability/disclosure policy core와 §17.7 contract tests만 구현·CI 검증.** 기존 G3 evaluator·Android·model schema 1.3·endpoint·AWS·live registry는 변경하지 않는다. 모든 결과는 execution_authorized=false이며, 실제 recommendation/confirmation/navigation은 DISABLED 유지. 한국석유공사 문의는 HOLD; 새 명시적 승인 없이 발송 금지.
