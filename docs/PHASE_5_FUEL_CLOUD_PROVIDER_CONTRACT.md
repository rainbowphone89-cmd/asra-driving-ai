# PHASE 5 — FUEL-G7 Cloud / Provider Privacy, Rights, Security, Quota and Cost Contract

## FUEL-G8 versioning refinement — 2026-09-21

See [FUEL-G8 deployment compatibility](PHASE_5_FUEL_DEPLOYMENT_COMPATIBILITY_CONTRACT.md). G7-A core/schema/72 tests remain unchanged and CI PASS. G8's proposed outer negotiation envelope is separate from G7's strict device DTO; it must not be appended to that DTO without an explicitly versioned adapter. No live route/ledger format exists yet.

Future account budget/replay identities survive deploy/app/credential changes. Rollback never clears uncertain attempts, revives old rights/entitlement epochs or restores pre-spend data. In-flight state rewrite is prohibited by the initial migration policy; compatible settlement-only processing remains necessary. All G7 live rights/privacy/auth/quota/cost gates remain OPEN.


Status: DESIGN FROZEN / FUEL-G7-A OFFLINE CORE CI PASS / LIVE ACCEPTANCE OPEN / NO DEPLOYMENT.
Reviewed 2026-09-21 at main 36de37dfa2e1b0787160570dffc3232e28fdf013.
Astra Medium design; subsequent Sol Medium offline implementation per phase execution plan. This is not runtime model attestation.

## 1. Decision and verified baseline

Preserve generic RESOLVE_SCENARIO, Android Evidence Broker and local execution authority. This contract governs transport admission, data handling and accounting, not evidence truth. Transport/authentication success cannot satisfy G1–G6. All live fuel profiles/providers remain EMPTY/DISABLED; REACHABILITY UNKNOWN/UNVERIFIED; recommendation/confirmation/navigation disabled.

Toilet/FUEL-01/FUEL-02 physical CLOSED PASS and G2-A through G6-A offline PASS survive. G6's 64 cases are implemented, not pending. GitHub run 35589672581 SUCCESS at 1b98c113fe4d495cd1fae686f9dbbb2879d53da3; backend 287 PASS / 0 FAIL plus Android unit/build/upload. Comparison to inspected main changes docs only.

Inspected backend Lambda exposes /health and /v1/interpret only. Runtime secret resolver serves OpenAI key/internal DEV token; provider modules are offline evaluators. SAM template uses HTTP API, Node.js 24 Lambda, scoped model secret permission, log retention 14 days and API throttling. These existing numbers are not G7 provider policies. No fuel endpoint, distributed quota ledger or production authentication exists. Existing transcript extraction/logging is not a tested G7 separation boundary and must not be silently repurposed.

AWS Core read-only metadata confirms Seoul asra-model-interpreter-dev stack UPDATE_COMPLETE; Lambda Active/Successful, nodejs24.x, no VPC attachment. No environment value, secret value or application log retrieved; no resource modification.

## 2. Data planes and ownership

Future fuel namespace: /v1/fuel-source with typed operation aliases; DESIGN ONLY, not registered. Choose separate provider Lambda/role/package from the model Lambda, even if a later deployment shares HTTP API infrastructure. Provider role must not read OpenAI secret; model role must not read provider secrets or provider request storage. No model SDK/tool call in provider package. No provider payload automatically inserted into interpreter messages, retry context, traces or support prompts.

| Plane | Direction and purpose | Excluded |
|---|---|---|
| Interpreter | Device spoken command text → current Model Interpreter → OpenAI → structured proposal → local validation | GPS samples, route/path, candidate objects, provider responses, evidence, user range objects, SDK state |
| Fuel evidence | Device typed minimal request → authenticated deterministic backend → allow-listed provider → validated observations → device broker | Raw audio, transcript, free-form model output, credentials from device, execution commands |
| Navigation | Device-local evidence/confirmation → existing KNSDK, subject to future closed execution gates | Backend permission to stop, replace or mutate current navigation |
| Control accounting | Backend → durable quota/replay/meter records | Exact location, address, provider station-interest lists, route, transcript |
| SDK provider | Existing device↔Kakao SDK operation under applicable SDK terms | New cloud upload authorization or proof that SDK data stays entirely on device |

“Device-local” below means not uploaded to ASRA fuel backend. It does NOT assert the navigation SDK never communicates with Kakao. Official [SDK product description](https://developers.kakaomobility.com/product/navisdk.html) describes provider map/route functions and location mode; SDK network/data handling needs its own applicable review.

STT may contain a place/address spoken by the user under the existing interpreter purpose. This is distinct from appending machine location/route data. Never serialize provider state into transcript. A future strict interpreter envelope must reject provider/location/route fields, not merely ignore them. G7 does not claim arbitrary text can be proven free of location meaning or change the existing interpreter here.

## 3. Per-operation minimization contract

Common device envelope: schema_version, operation enum, client idempotency nonce, opaque context generation, purpose enum and operation-specific fields. Auth in header, never URL. Backend creates/binds its logical_request_id/session_id and policy versions after authentication. Client cannot set source authority, quota/cost, entitlement, provider account or endpoint. Consent receipt reference is a separate authenticated privacy record, not spoken navigation confirmation.

All fields are bounded and explicit; reject unexpected keys. Coordinate precision/age/accuracy must meet the applicable G4/G6 policy; arbitrary rounding is neither anonymization nor an approved safety transform.

| Operation | Device → ASRA minimum | ASRA → provider minimum | Local-only / return boundary |
|---|---|---|---|
| Opinet nearby discovery | Current WGS84 point, accuracy/sample age+origin revision, product, bounded declared search radius/scope | Qualified KATEC x/y, radius, product, sort/format fixed by operation, server credential | No destination/trip/range/transcript. Return bounded typed station fields/provenance/coverage only. CRS gate remains OPEN. |
| Opinet detail/price | Bounded namespaced station IDs or request-bound opaque handles, product, context | UNI_ID + format + credential; product filtering local if endpoint returns multiple rows | No current position needed. Drop unrelated products/contact fields unless justified by G4 purpose. |
| Kakao fuel place discovery | Bounded fuel category/query constructed from enum plus necessary search point/scope | Local API's required query/category/point/radius/page; server credential | No STT sentence, final destination or route. Search result is not verified join. |
| Station identity/address resolution | Prefer local G4 comparison of provider snapshots obtained for this request; if official resolver needed, exact candidate address/CRS tuple only | Only authorized address or coordinate transformation fields | No current vehicle point for station-coordinate transform; no trip. Return typed authority/revision evidence. |
| G3 operating source | Station handle/product and bounded calendar date horizon only when required | Station/source ID, product/date scope required by approved source | Evaluate exact ETA/service window locally. No current point, range or final destination. No source selected now. |
| G6 route observation | Current O/heading/age, qualified station ingress/egress targets, preserved final D/remaining stops and effective route options, request/pair revisions | Required O/D/ordered via target coordinates and supported options/departure context; credential | Raw SDK object/full travelled trail excluded. Return only licensed route totals/sections needed for local preservation/access proof, timing, context and coverage. |
| G1 reachability | No additional cloud request | None | USER_REPORTED range, confirmation, consumption/calibration and reachability evaluation stay local. |
| Cancellation/status | Request handle and generation | No provider cancellation assumed | Cancel relevance/pending work; no refund of uncertain sent attempts; never cancel KNSDK. |

New fuel Local/Routing REST credentials are server-side only. Existing toilet/SDK integration is preserved, not silently migrated. Native SDK app identifiers required on-device are not a license to embed a server REST/admin/Opinet credential. Audit key categories before later wiring; do not retrofit an impossible “all SDK identifiers secret” rule.

No full travelled route/path upload is selected. For active-trip G6, device retains A and compares qualified B/V observations locally. Backend-originated route observations cannot attest device active-lineage by themselves. O/D/stops/options may be necessary for a route request, but do not prove the same active path. If qualified baseline lineage requires exporting an SDK path not covered here, block active-trip G6 and reopen purpose/rights/minimization review; do not upload it implicitly or weaken G6. Detail-only requests should not carry nearby-search location again.

Provider receives only its own required identifiers, never the cross-provider join table or ASRA account/session IDs unless an independently approved API requirement exists. Opinet/Kakao can still infer geographic interest from submitted point/station/endpoints and see ASRA egress IP. Removing user IDs does not anonymize those requests.

## 4. Rights and entitlement matrix

DOCUMENTED describes public pages, not ASRA account entitlement. OPEN means no applicable grant established. DISALLOWED is the default execution policy until relevant rights are resolved. Version-pin terms URL/date/hash and any account-specific grant; expire/revoke profiles on change. Public-document review does not require contacting providers to continue offline engineering.

| Source/product | Documented scope | ASRA commercial/display/cache/derived/join/redistribution position |
|---|---|---|
| Opinet general | General APIs listed free; 300 calls/day; application/key procedure published. Nearby and ID detail listed. | Monetized use needs applicable permission/arrangement; display/attribution scope must be recorded. Cache, derived cheapest comparison, cross-provider join and redistribution/retention remain OPEN for ASRA. |
| Opinet premium | Paid bulk basic/change/price offerings; 1,500 calls/day; agreement-based support possible; key up to three registered server IPs. | Not selected/applied. Actual fee, waiver, permitted database construction, downstream use and storage require issued agreement; no free-waiver assumption. |
| Kakao Local/Map REST | Public search/address/transform APIs and platform terms; cache policy restricts purpose and requires keeping data current. | Standard API use is documented; proposed cross-provider fuel join, reusable backend cache, price overlay/derived display and redistribution require exact applicable scope review. No blanket prohibition or blanket grant inferred. |
| Kakao Mobility Routing | Public automobile/via/multi-destination products, quotas and overage prices. | Route request access does not establish SDK path export, cross-provider composition, storage, derived detour display or redistribution rights. Applicable app/product terms/agreements OPEN. |
| KNSDK | Device embedded navigation with product-specific setup and quota. | Preserve existing tests; they are not commercial/privacy clearance. SDK extraction, third-party enrichment, branding, retention and telemetry scope OPEN. |
| G3 operator/status, G4 address/CRS/entrance authority | Candidate sources differ; no selected licensed live source | Separate access/commercial/display/cache/derivation/join/redistribution grants and quota/cost required for each; web access is not scraping permission. |

Primary sources, rechecked 2026-09-21:
- [Opinet service/plans](https://www.opinet.co.kr/user/custapi/custApiInfo.do): public plan counts/fees/IP distinction above, not reset/burst/error-accounting proof. [Copyright notice on official guide](https://www.opinet.co.kr/user/custapi/custApiGruide.do): prior arrangement/permission for monetized benefit and attribution; supports keeping licensing OPEN.
- [Kakao service terms](https://developers.kakao.com/terms/ko/site-terms), especially information-use and IP provisions, and [operating policy](https://developers.kakao.com/terms/ko/site-policies), including cache purpose/currentness and unauthorized resale restrictions. Read with product-specific permissions; caching restriction is not a cross-provider database license.
- [Map usage policy](https://developers.kakao.com/docs/ko/kakaomap/common): free quota depends on developer account's first activated Map app; later apps/overage require applicable paid setup. ASRA eligibility has not been verified.
- [Kakao quota](https://developers.kakao.com/docs/ko/getting-started/quota) aggregates app use and distinguishes API limits; [Mobility pricing](https://developers.kakaomobility.com/price/) publishes Routing/SDK overage tiers. Account resets/burst, billable failure and agreements still need exact qualification.

Do not use an average-price public dataset license for station-level Opinet data; do not scrape/tiling-enumerate to substitute for premium. A paid key does not itself close rights. ASRA will not publish a joined database, expose raw provider API responses, redistribute feeds or train models on provider data under this design. End-user display is also a licensed use, not automatically exempt from redistribution terms.

RightsProfile fields: provider/product/endpoints/environment, account-scope alias, permitted purposes/users/territory, commercial/display/attribution, normalization/derivation/cheapest/join, cache location/period, onward transfer/redistribution, retention/deletion, SDK/server export constraints, grant source/version/effective period, revocation state and reviewer. Each permission is ALLOWED/DENIED/UNKNOWN, with evidence; UNKNOWN blocks that operation. No model/device can create a profile.

## 5. Secrets, authentication and request integrity

Provider credential material lives only in separate AWS Secrets Manager secrets by provider/environment/account. Proposed logical alias asra/opinet/dev is not created. Runtime configuration holds ARN/reference plus permitted version-stage; never plaintext deployment env/outputs, Git, APK, fixture, chat or logs. Use least-privilege runtime retrieval for exact assigned secret ARN and any necessary narrowly scoped KMS permission. No agent GetSecretValue/BatchGetSecretValue. Model and provider roles cannot read each other's secrets.

Resolve AWSCURRENT at the application runtime boundary; pin an attempt to a credential-version reference and entitlement epoch. Do not store raw secret/version identifiers in public errors or cost labels; use nonsecret profile alias/epoch. Rotation is provider-specific: issue replacement via authorized owner, validate without disclosure, switch stage/profile, invalidate warm credential caches and revoke old credential under approved overlap policy. No guessed rotation period or automatic AWSPREVIOUS fallback. Authentication failure opens credential circuit; no cycling keys to bypass limits. Revoked epoch workers cannot start new attempts. In-flight uncertainty remains charged to the account across rotation; new key never resets shared quota.

Client authentication contract: verified short-lived token with issuer/audience/signature/expiry/scope and server-derived principal/environment, plus app/device assurance as risk input where supported. Identity provider choice and token/clock/revocation policy remain OPEN. Existing shared DEV bearer is not production/external-beta authentication and is not approved for precise-location fuel proxy access. A package name or static APK secret is not client identity.

Replay/integrity:
- TLS with certificate/hostname verification; reject plaintext and redirect.
- Server-bound principal/session and a server-issued nonce/challenge or approved proof-of-possession scheme. Bind proof to method, path, canonical body digest, nonce, issued/expiry interval and context generation.
- Atomic replay record keyed by principal/session/idempotency nonce. Same nonce+same body returns pending/completed-status without new provider dispatch; same nonce+different body rejects tampering. If sensitive result was discarded, return RESULT_EXPIRED rather than replaying a provider call.
- Keyed body commitment (not plain hash of enumerable coordinates) retained only for the approved replay window; treat it as pseudonymous personal data. No coordinates in durable replay entries.
- Clock/replay-store failure or unknown lifetime policy blocks dispatch. Recheck rights/auth/cancellation immediately before dispatch.
- Tokens authenticate a principal, not physical truth of GPS or user evidence. A malicious authenticated client cannot mint VERIFIED facts, profiles, price or quota settlement.

Device supplies no provider URL/host/path, headers, API key, secret ARN, redirect, HTTP verb, billing count or retry policy. Server maps operation to a pinned exact HTTPS host/path/method and validated fields. Reject alternate ports, userinfo, fragments, redirects, private/loopback/link-local targets and DNS rebinding; future adapter must test resolved-address checks and pinned destinations through connection. Do not forward inbound headers to provider. Provider strings are data, never instructions/URLs to fetch.

Bound body bytes, string/codepoint lengths, numeric range, array size, nesting, decompression, response bytes, pagination, total elapsed time and fan-out before expensive work. Engineering ceilings may be selected/tested in a later profile; unconfigured ceiling blocks admission, not unlimited. Validate IDs against request-bound discovery/allowance; arbitrary station-ID enumeration is not allowed.

## 6. Diagnostics and identifiers

Positive allow-list serialization, not a best-effort blacklist:
event enum, operation alias, environment, random logical_request_id, scoped pseudonymous session reference, policy/adapter epoch, bounded reason/status class, attempt index, reserved/attempted/settled units, cache outcome, duration bucket or measured latency, response byte count and cost-status enum. No free-form upstream message/stack/request object. Provider correlation IDs require separate bounded non-location metadata classification; otherwise omit. Internal request IDs never masquerade as provider IDs.

logical_request_id is cryptographically random per logical operation; retries preserve it and get distinct attempt_id. session_id is random, authenticated-principal scoped, rotated on session termination/reauth/environment change; not derived from GPS, advertising ID, phone or provider station. Persist only a keyed scope alias where accounting requires it. User/day/month costing uses access-controlled rotating pseudonyms and aggregate rollups; pseudonymous is not anonymous. No cross-model/provider trace join by default. Never send internal IDs upstream unless separately justified.

CloudWatch/app/access logs, tracing/APM, proxy error handlers, SDK diagnostics, CI, DLQs and alerts must exclude exact coordinates, addresses, station-interest IDs, paths, routes, transcript/audio, auth headers/cookies, full query/URL and raw response. Opinet GET contains certkey: suppress the entire query and headers before errors/traces, including encoded/nested values. Record endpoint alias only. No inbound event dumps; no full API execution data tracing. Disable payload-bearing async queues/DLQs/crash dumps/profilers. Low-cardinality metrics must not use user/request/station IDs as dimensions. Redaction canaries test normal, malformed, timeout, parser and SDK exception paths. No real secret used in tests.

Bounded reason codes include PROVIDER_DISABLED, AUTH_REQUIRED, REPLAY_REJECTED, REQUEST_MISMATCH, PURPOSE_DENIED, RIGHTS_UNKNOWN, ENTITLEMENT_UNKNOWN, INPUT_LIMIT, FANOUT_LIMIT, QUOTA_UNAVAILABLE, QUOTA_EXHAUSTED, ATTEMPT_UNCERTAIN, CIRCUIT_OPEN, PROVIDER_TIMEOUT, PROVIDER_SCHEMA, CACHE_EXPIRED, EVIDENCE_STALE, COST_UNKNOWN, CONTEXT_CHANGED and RESULT_EXPIRED. A reason is not an assertion that a station is closed or unreachable.

## 7. Account-wide quota reservation contract

API Gateway throttling is best effort and cannot serve as a provider spend ceiling ([AWS HTTP API throttling](https://docs.aws.amazon.com/apigateway/latest/developerguide/http-api-throttling.html)). Lambda memory/reserved concurrency also cannot enforce a durable account quota.

QuotaProfile must pin provider/account/product scope, any key/app/environment aggregates, unit-per-operation formula, reset period/timezone/calendar and boundary uncertainty, burst/concurrency limits, failed/uncertain attempt accounting, remaining entitlement, approved ASRA allocation and externally consumed allowance. Unknown required terms → no live admission. Public 300/day is not 300/user; do not derive per-second limits or presume midnight KST. DEV and production share a quota parent if provider does; rotations also share it.

All callers sharing quota must be accounted for, including existing SDK/toilet/direct calls. If no authoritative remaining allocation/reconciliation exists, fuel cannot assume the published total is available. Reserve an explicitly authorized fuel allocation only after verified provider policy permits accounting separation; never starve ongoing navigation deliberately. No quota evasion via extra apps/accounts/IPs.

Use one durable serialized account ledger across workers with conditional transactions for account/product/window, principal/session budget, request idempotency and attempt transitions. One primary Region; no independent multi-region counters. A store timeout cannot authorize a call: read/reconcile transaction identity first or fail closed.

Attempt states:
PLANNED → RESERVED → DISPATCH_COMMITTED → SETTLED_KNOWN or SETTLED_UNCERTAIN.
RESERVED → RELEASED only with durable evidence no dispatch committed and a fenced owner cannot later send.

Reserve worst-case quota and money for the bounded plan before provider work; staged discovery then detail/via planning is allowed, but each expansion needs an atomic additional reservation and original coverage must retain unavailable candidates. Reservation+transition is durable before the network send. DISPATCH_COMMITTED means “may have been sent”; crash before actual send still conservatively holds units. Retry is a distinct new attempt requiring new reservation, never reuse a spent attempt. A timeout after send, connection ambiguity, unknown settlement or process crash consumes/holds worst-case budget until authoritative reconciliation; no automatic refund.

A fencing token prevents concurrent workers taking the same attempt; abandoned dispatched attempts are not resent by recovery. Exactly-once external HTTP execution is not promised. If fencing ownership/send state cannot be proved, mark uncertain and stop. Settlement and reconciliation are idempotent compare-and-set operations; duplicate events cannot double refund/debit.

Cancellation releases only proven undispatched allocations; expiry of a lease does not refund dispatched/uncertain units. Daily window transition requires qualified reset semantics. Calls spanning reset reserve conservatively in every possible charged window or do not dispatch. Neither key change nor process restart resets counters. Durable records cannot be deleted while needed to prevent replay/overspend; reconcile privacy deletion separately without resurrecting budget.

## 8. Retry, fan-out and failure isolation

Initial live policy (if later authorized): zero automatic provider retries until endpoint error, charge and reset semantics plus a finite policy are approved. This is a conservative ASRA restriction, not a claimed provider requirement. Later retry profile defines maximum total attempts, deadline, backoff/jitter, Retry-After parsing/bounds and per-account circuit state. No speculative default burst/reset/backoff numbers. SDK/library automatic retries must be disabled or surfaced as reserved attempts. Never retry auth/rights/schema failures blindly.

Provider quota/auth failures open the relevant account/product circuit; transient failure circuit thresholds/recovery require an approved policy. Half-open probes are reserved, metered, bounded and single-owner. Unknown recovery time never schedules unlimited probing. User retry/new nonce remains subject to principal/account budgets.

Plan budget vector:
discovery pages D; station details H; Local search L; transforms X; operating-source calls O; baseline B; candidate vias N; approved refresh generations F; additional attempts R by endpoint. Limits apply to calls and data units; batched API request != necessarily one billing/quota unit.

For one G6 comparison generation with a common valid baseline, route call count is B + N, normally B=1 only if qualified provider semantics permit reuse; refresh repeats the full required cohort. A provider maximum waypoints/results is not an ASRA candidate allowance. Choose maximum N satisfying every endpoint/account/session money+quota reservation and latency/response bound, after fixed discovery/baseline costs. If N is capped, expose partial domain; no global cheapest/least-detour claim or hidden dropping of unknown candidates. G6 freshness may require a new baseline, not a cached cheaper calculation.

Provider failure cancels only fuel enrichment/proposal and pending fuel consent. It must not call stopGuidance, replace destination, clear active KNSDK route or block navigation audio. No geometric/model fallback evidence. Existing guidance may continue subject to SDK's own behavior; ASRA cannot guarantee provider-independent SDK availability. Recommendation/execution stays false even if a transport plan is synthetically admitted.

## 9. Cache, expiry, retention and crash boundary

Default: no durable provider-content cache; no exact-location/route/trip-history database; no background polling. Request-scoped ephemeral observations are permitted only under an approved processing right. No cross-invocation location globals, /tmp files, response persistence, route queues or crash replay. Clear request references on completion/cancellation; managed runtime memory cannot be claimed forensically zeroed. Crash/restart loses transient evidence and consent relevance; new request revalidates, while durable quota/replay state survives.

A future cache requires an approved RightsProfile and retention policy before use. Separate:
- station-content key = provider/account-entitlement partition, endpoint/schema/product/basis/station incarnation, terms/adapter revision; no user origin in a shared station cache;
- location/route cache = DISABLED; future request-private ephemeral key binds principal/session, origin/heading, D/stops/entrance/options/traffic/departure/revisions and purpose. No cross-user route cache or enumerable plain location hash;
- credential cache = separate process-private version/epoch, bounded by approved rotation policy; not provider content;
- accounting/replay records = no payload, use scoped opaque IDs/commitments, independent expiry.

Cache residence/license expiry and evidence freshness are separate deadlines. Serving requires current rights plus all G1–G6 dependency/source/clock deadlines; take earliest. Cache hit/refetch/retry cannot reset source age, restore stale positive evidence or revive confirmation. No stale-while-revalidate positive fuel evidence. Missing timestamp/policy remains UNKNOWN even on a recent hit. Revocation/identity change purges or makes content inaccessible and invalidates consumers.

| Data class | Selected retention boundary |
|---|---|
| Exact O/D/stops/heading, candidate interests, raw provider response | Request memory only; no durable storage by default; discard after validation/response or cancellation/deadline |
| Travelled trace / full SDK path | Not collected by G7 |
| Minimal typed observations on device | Current request/evidence lifetime; existing SDK storage subject to separate review |
| Non-location replay/quota attempts | Durable until approved replay/reset/reconciliation need ends; explicit deletion job and horizon required before live |
| Pseudonymous security/cost records | Approved minimum purpose-specific retention and access roles; aggregate then remove linkability |
| Provider-content cache | Disabled until licensed retention/expiry approved |
| Legal retention record | Separate minimal regulated record only if legal review requires it; never assume raw path retention |

No fabricated retention days. Existing model log retention 14 days is not imported as a fuel privacy policy. Missing mandatory retention/deletion configuration blocks live activation. DynamoDB TTL is asynchronous cleanup, not timely deletion or access enforcement; application expiry and explicit purge/verification are required ([AWS TTL](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/TTL.html)). Backups/exports/replicas need separate retention/access/purge proof; do not create them silently.

Withdrawal/deletion immediately stops new processing and invalidates pending fuel evidence/consent, then deletes eligible transient/pseudonymous records; retain only reviewed legal/security/accounting minima without coordinates. Do not erase account quota counters to permit fresh spend. Provider-side retention, AWS service logs and statutory records must be disclosed/reviewed; ASRA cannot promise their instant erasure. Legal retention conflict with “ephemeral only” blocks live flow until resolved.

## 10. Minimal AWS topology decision — design only

Candidate selected for later live review: API Gateway HTTP API → separate synchronous provider Lambda → authorized HTTPS providers; Secrets Manager for isolated credentials; minimal CloudWatch metadata; one DynamoDB on-demand control ledger for quota/replay/cost state. Region ap-northeast-2. No provider payload in control ledger.

DynamoDB fits the fixed account/request/attempt key access and conditional atomic updates; [transactions](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/transaction-apis.html) support all-or-nothing state changes. An existing proven transactional service could replace it only if it meets the same durable concurrency invariants without new fixed infrastructure; none established here. HTTP API+Lambda+Secrets+logs alone lacks the required shared ledger. Offline slice uses an injected transactional fake, not an AWS client.

No NAT Gateway/EC2/RDS, dedicated cache cluster, provisioned concurrency, queues or static IP by default. Non-VPC Lambda supports the proposed public HTTPS path; a [VPC internet design](https://docs.aws.amazon.com/lambda/latest/dg/configuration-vpc-internet.html) is a separate decision. Opinet premium's registered-IP requirement is evidence for reviewing fixed egress only if premium is selected. General plan/account issued conditions must be checked first. If required fixed IP cannot be supplied under an approved cost/security design, block that provider; do not buy NAT silently.

Separate deployment role from runtime role; provider role limited to assigned secret/control-table/log group, no model secret, broad IAM, arbitrary S3 or deployment rights. Separate environment and entitlement scopes; no wildcard cross-project resource access. Server allow-list is an application control, not a claim that IAM blocks arbitrary internet egress. Network enforcement needs a documented additional control if threat assessment requires it.

Auth issuer integration, least privilege, kill switch, shared-ledger race/crash tests, payload-free observability and exact pricing/retention must be reviewed before any stack proposal. This Work creates no topology resources and does not edit the existing model template.

## 11. Cost and meter model

Account provider quota, provider billable units, user/session allocation and AWS usage are separate dimensions. Every attempt emits an idempotent meter event, including timeout, retry, auth/provider failure and circuit probe. Cache hit records zero upstream **attempts** if none occurred, not zero total cost; gateway/Lambda/store/log costs may remain. Never convert unknown failure billing into free use.

Meter dimensions: nonsecret provider/account alias, endpoint operation DISCOVERY/DETAIL/LOCAL_SEARCH/TRANSFORM/OPERATING/ROUTE_BASELINE/ROUTE_VIA, logical/attempt ID, quota units reserved/charged/uncertain, billable units known/unknown, initial/retry/timeout/cache outcome, tariff version/currency and attribution. No provider station IDs, coordinates, addresses, routes, user text or direct identity. Restricted principal/session cost attribution uses pseudonyms and a separate short-lived mapping, not CloudWatch metric labels.

Cost record statuses: KNOWN, ESTIMATED_WITH_APPROVED_BOUND, UNKNOWN, PENDING_RECONCILIATION. Store amount as exact decimal or null; a known subtotal with unknown components is PARTIAL, never total zero. Public free tier can produce provider marginal cost zero only with verified entitlement/remaining allocation; does not erase fixed fees/AWS costs. Unknown price/contract fee/tax/billing-failure rule blocks live spend unless an independently approved enforceable upper bound covers it; no bound approved now.

Public reference prices (not ASRA quotes): Mobility publishes overage automobile 8 KRW/request, multi-waypoint 16, multi-destination 20 within the shown volume tiers; SDK overage modes 1 KRW/request. Exact tier, taxes, account paid enablement and request-unit applicability require verification before use. Local price/free eligibility is separately documented; do not apply Mobility tariff to Local or SDK. Premium Opinet/custom G3/G4 fees remain UNKNOWN. Sources: [Mobility price](https://developers.kakaomobility.com/price/), [Kakao quota/rates](https://developers.kakao.com/docs/ko/getting-started/quota).

For an admitted plan:
provider_units[e] = sum of reserved attempts times qualified quota/billable units for endpoint e.
provider_cost = sum tariff_e(billable_units_e, account tier/free allocation) + applicable fixed agreement fees.
trip_plan_cost = discovery/detail/transform/operating + sum over refresh generations of baseline + N via + reserved retries.
These are formulas, not a promise every endpoint charges per HTTP request. Dedup/cache savings are recognized only after proven no dispatch and lawful reuse.

AWS variable meters: HTTP requests/egress; Lambda invocations and duration×memory including authorizer/rotation work; Secrets Manager API reads; CloudWatch ingestion/storage/query/custom metrics; control-ledger reads/writes/transactions/storage; KMS/transfer if applicable. Fixed/time-based liabilities: secrets held, retained storage, any contract minimum and any later static egress resources. Separate amortized fixed allocation from per-request marginal cost. Source references: [API Gateway](https://aws.amazon.com/api-gateway/pricing/), [Lambda](https://aws.amazon.com/lambda/pricing/), [Secrets Manager](https://aws.amazon.com/secrets-manager/pricing/), [CloudWatch](https://aws.amazon.com/cloudwatch/pricing/), [DynamoDB](https://aws.amazon.com/dynamodb/pricing/). Seoul/account-specific rate card and discounts not resolved here.

Keep USD/KRW and taxes explicit; no unapproved FX conversion. Versioned tariff snapshots, cost caps and alerts must precede live spend. Alerts/AWS budgets are advisory/delayed, not a hard cap; atomic admission bounds provider work but rejected traffic and control requests can still incur AWS costs. Abuse controls/log caps and aggregate reconciliation are required; no absolute zero-overrun AWS guarantee.

No additional live provider/AWS runtime spend introduced by this Work. Existing resource costs continue. Subsequent offline CI runner cost is separate. Account totals reconcile against authoritative provider/AWS billing; per-user/session allocation must not duplicate shared baseline/cache cost. Unknown reconciliation never refunds uncertain quota automatically.

## 12. Legal/privacy OPEN gates

This is a technical design, not legal clearance. Official law entry points checked: [개인정보 보호법](https://www.law.go.kr/법령/개인정보보호법), [위치정보의 보호 및 이용 등에 관한 법률](https://www.law.go.kr/법령/위치정보의보호및이용등에관한법률). The tool did not expose usable current article text; no article-specific obligation, exemption or statutory duration is asserted from that retrieval.

Before precise-location live flow, qualified Korean review must determine:
- ASRA/provider/AWS controller, processor and third-party recipient roles per operation; SDK's separate processing;
- whether location-information/location-based-service registration/reporting applies, and applicable exceptions, based on actual business and architecture;
- lawful collection/use/provision basis, notices/consent and withdrawal, including precise origin and destination interests;
- any mandatory collection/use/provision confirmation records and legally required retention versus data-minimization/deletion;
- overseas transfer/processing/support/subprocessors, even with Seoul region, and the separate STT/OpenAI flow;
- minors/guardian requirements, access/correction/deletion requests, security safeguards and incident response;
- actual published privacy/location terms matching the final flow, provider terms and durable accounting data.

No statutory retention is guessed; neither “ephemeral” nor pseudonymization creates an exemption. Existing mic/GPS permission, model consent or a spoken navigation yes does not authorize a new cloud/provider purpose. Denial returns fuel unavailable and preserves existing guidance. Legal gate is a live-flow blocker, not an offline engineering blocker.

## 13. Live acceptance gates and fail-closed composition

| Gate | Closure evidence |
|---|---|
| G7-D data flow | Field-level schema, no provider→LLM path, exact route export scope, SDK boundary and purpose approval |
| G7-R rights | Product/account-specific grants, attribution, commercial/display/cache/derivation/join/redistribution/retention review |
| G7-E entitlement | Actual authorized endpoints, quota unit/scope/reset/burst/failure semantics, IP requirements and tariff |
| G7-P privacy/legal | Reviewed roles/notices/consent/legal records/retention/transfer and tested deletion |
| G7-S security | Production auth/replay/proof policy, credential rotation/revocation, least privilege, allow-list/SSRF and redaction tests |
| G7-Q quota | Durable atomic reserve/dispatch/settle, shared SDK/direct-call accounting, crash/reset/uncertain-call proof |
| G7-C cost | Approved tariffs or bounded liability, account/session caps, all meters and invoice reconciliation |
| G7-O operations | Disabled-by-default deployment, kill switch, bounded circuits, no KNSDK interruption, payload-free diagnostics |
| G1–G6 evidence | Their independent source/calibration/identity/freshness/context/execution gates remain OPEN |

Admission requires every applicable gate, current profile and explicit bounded plan; positive admission is still not evidence or execution permission. Missing auth/purpose/rights/entitlement/quota/cost/retention → typed unavailable before dispatch. Partial batch/unknown billing/timeouts → retain coverage and uncertain cost; block relevant optimality claims. Revocation/refresh/context change invalidates bound proposal/consent; cached old positive facts cannot rescue it. No fallback to geometry, model reasoning, another credential, average prices or silent nearest ranking.

## 14. Synthetic matrix — PLANNED / NOT EXECUTED

All fixtures synthetic; no real credentials, coordinates, station IDs or provider traffic. Each case asserts no live dispatch/execution authority, bounded reasons and privacy-safe output. Positive fixtures admit only a simulated plan under injected test profiles.

| ID | Case | Expected |
|---|---|---|
| G7-T01 | Nearby minimum envelope | Only required point/product/scope; no route/transcript |
| G7-T02 | Detail-only request | No current point forwarded |
| G7-T03 | G3 station/date request | Exact ETA evaluated locally |
| G7-T04 | G4 station transform | No vehicle location leakage |
| G7-T05 | G6 O/D/stops request | No travelled trail/full SDK object |
| G7-T06 | Unproven active baseline export | Block; no implicit path upload |
| G7-T07 | Provider payload in model envelope | Reject; no model dispatch |
| G7-T08 | Transcript in provider envelope | Reject |
| G7-T09 | Raw audio/range/KNSDK state extras | Reject parameterized forbidden fields |
| G7-T10 | Unknown operation/schema/extra key | Reject |
| G7-T11 | Missing purpose/consent profile | No dispatch |
| G7-T12 | User denies cloud purpose | Fuel unavailable; guidance unchanged |
| G7-T13 | Client sets provider URL/headers/key/secret ARN | Reject |
| G7-T14 | Redirect/plaintext/alternate host/private IP | Reject without leaking credential |
| G7-T15 | Oversize/deep/compressed/long payload | Bound before processing |
| G7-T16 | Array/page/fan-out limit absent/exceeded | Block |
| G7-T17 | Invalid auth issuer/audience/signature/expiry/scope | Reject (parameterized) |
| G7-T18 | Static DEV token for live fuel | Not sufficient |
| G7-T19 | Client claims another principal/session | Reject |
| G7-T20 | Same nonce and same body duplicate | One reservation/dispatch; status-only replay |
| G7-T21 | Same nonce different body | REQUEST_MISMATCH |
| G7-T22 | Replay with new session/token context | Reject stale binding |
| G7-T23 | Changed path/method/body proof | Reject tampering |
| G7-T24 | Replay-store/clock policy unavailable | No dispatch |
| G7-T25 | Self-issued VERIFIED/profile/entitlement | Reject authority |
| G7-T26 | Random internal ID vs provider ID | Namespaces preserved |
| G7-T27 | Enumerable coordinate digest | No plain durable hash |
| G7-T28 | Cross-user response/cache handle | Reject |
| G7-T29 | Secret query/header/raw error canaries | No leaks in all outputs |
| G7-T30 | Encoded/nested secret/location canaries | Allow-list only |
| G7-T31 | Trace/access log/metric label canaries | No payload or high-cardinality identity |
| G7-T32 | Opinet free label alone | Rights unresolved |
| G7-T33 | Premium fee/IP without issued agreement | No entitlement |
| G7-T34 | General plan without IP requirement | No NAT inferred |
| G7-T35 | Copyright/attribution missing | Display blocked |
| G7-T36 | Cache-only right used for join/redistribution | Denied/unknown action blocked |
| G7-T37 | Revoked/changed terms | Invalidate current access/cache |
| G7-T38 | Wrong provider-product tariff | COST_UNKNOWN |
| G7-T39 | Credential rotation epoch | Warm stale reference cannot new-dispatch |
| G7-T40 | Revoked key/auth failure | Circuit opens; no previous-key fallback |
| G7-T41 | Key change quota reset attempt | Parent counter preserved |
| G7-T42 | Competing last-unit reservations | At most admissible budget commits |
| G7-T43 | Account+endpoint+session+money atomicity | All-or-nothing admission |
| G7-T44 | Reservation transaction timeout | Reconcile or block; no blind send |
| G7-T45 | Two workers same attempt | Single fenced owner |
| G7-T46 | Crash before dispatch-commit | Release only proved undispatched/fenced |
| G7-T47 | Crash after dispatch-commit before network | Count uncertain, no automatic refund |
| G7-T48 | Timeout after actual send | Count uncertain; no replay resend |
| G7-T49 | Duplicate settlement/refund | Idempotent, no double credit |
| G7-T50 | Cancel reserved vs dispatched | Release only proved unsent units |
| G7-T51 | Lease expiry on uncertain attempt | No quota refund |
| G7-T52 | Cold start/restart | Ledger persists, sensitive state absent |
| G7-T53 | Unknown reset/timezone/burst | No guessed admission |
| G7-T54 | Attempt straddles quota window | Conservative reservation or block |
| G7-T55 | Shared direct SDK usage unknown | No assumed free budget |
| G7-T56 | Quota exhausted/provider 429 | Stop fan-out/circuit, no key hopping |
| G7-T57 | Implicit library retry | Reject/unreserved attempts forbidden |
| G7-T58 | Bounded authorized retry | New attempt reservation within deadline |
| G7-T59 | Half-open concurrent probes | Single reserved probe |
| G7-T60 | B+N vias and refresh | Exact per-endpoint vector reservation |
| G7-T61 | Provider billing per data unit | Do not assume one HTTP call=one unit |
| G7-T62 | Candidate cap/partial detail/route failures | Coverage incomplete, no optimum claim |
| G7-T63 | Missing price/unknown fee | Null/UNKNOWN, never zero |
| G7-T64 | Known subtotal plus unknown component | PARTIAL total |
| G7-T65 | Cache hit | Zero upstream attempts, AWS cost still accounted |
| G7-T66 | Stale cache/unknown source time/refetch | No positive freshness reset |
| G7-T67 | Identity/route/price revision refresh | Invalidate bound bundle/consent |
| G7-T68 | Cache cross-account/terms/product partition | Reject mismatch |
| G7-T69 | TTL pending physical deletion | Application blocks expired access |
| G7-T70 | Withdrawal/delete with uncertain spend | Remove eligible links; preserve reviewed accounting minima |
| G7-T71 | Provider failure during active navigation | No stop/replace/mutate command |
| G7-T72 | Empty live registries/default production mode | Always DISABLED; offline plan only |

## 15. One minimum Sol slice

**FUEL-G7-A — offline cloud admission/privacy/quota/cost contract core**, with:

- `backend/src/providers/provider-cloud-contract.mjs`: pure request field projection/rejection, rights/profile admission, privacy-safe diagnostic projection, quota reservation/dispatch/settlement state transitions, retry/fan-out planning and exact cost-status accounting using injected transactional store/clock/profile fakes.
- `shared/contracts/fuel-provider-cloud-evidence.schema.json`: non-model typed request-plan/decision/reason/meter shapes with strict limits; credentials and raw payloads absent from serialized diagnostics/accounting.
- `backend/test/provider-cloud-contract.test.mjs`: G7-T01..G7-T72 including interleaved concurrency/crash/replay simulations and privacy canaries.

Keep module live_enabled=false and execution_authorized=false. Approved live profile registry EMPTY; synthetic profile injection confined to test mode with untrusted authority rejection. No actual HTTP client/API route/auth issuer/crypto protocol implementation, key resolver, AWS SDK persistence adapter/template, Android wiring, provider cache or scheduling. Proof/issuer/nonce results are typed simulated verifier outputs, not a claim real auth is implemented. Fake atomic store tests prove state-machine expectations, not AWS concurrency/deletion/security conformance.

Reuse existing Node test runner and compatible G2–G6 utilities; no new framework. Run existing backend+Android CI after this later implementation; update evidence without relabeling live gates as PASS. Numeric synthetic limits are test fixtures, not provider policies or approved production privacy horizons.

CURRENT_HANDOFF owns exactly one active NEXT EXACT TASK. This Work stops after committing documentation.

## 16. FUEL-G7-A implementation verification

The authorized offline admission/privacy/quota/cost slice is implemented without AWS/provider deployment.

Executable artifacts:
- `backend/src/providers/provider-cloud-contract.mjs`,
- `backend/test/provider-cloud-contract.test.mjs`,
- `shared/contracts/fuel-provider-cloud-evidence.schema.json`.

Runtime live cloud admission remains disabled. Synthetic auth/rights/entitlement/quota/cost profiles and fake transactional stores are test-only and cannot establish live authority.

Implemented contract behavior covers operation-field minimization, forbidden payload rejection, purpose/consent, simulated auth/proof binding, pinned transport policy, rights/entitlement gates, privacy-safe diagnostics, replay/idempotency, atomic quota reservation, fenced attempt transitions, uncertain-attempt accounting, retries/fan-out, endpoint-vector cost accounting, cache partition/expiry, retention/withdrawal and active-navigation failure isolation.

G7-T01..G7-T72 are executable. Final CI run `35595802898` passed:
- 359 backend tests / 359 pass / 0 fail,
- all existing Android unit regressions,
- Android debug build/upload.

This closes **FUEL-G7-A offline engineering only**. It does not close provider commercial/data rights, actual entitlement/reset/failure billing, production auth/replay/crypto, legal location review, durable AWS transaction/deletion conformance, live tariff/cost bounds or any G1–G6 source/calibration gate. No live HTTP route/client, credentials, AWS mutation or fuel execution is claimed.
