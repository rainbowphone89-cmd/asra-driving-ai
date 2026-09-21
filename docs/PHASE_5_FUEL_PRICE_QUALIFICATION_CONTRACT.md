# PHASE 5 — FUEL-G5 Price Qualification / Freshness / Comparable Basis / Optimization Contract v1

## FUEL-G6 dependency clarification — 2026-09-21

See frozen [FUEL-G6 detour contract](PHASE_5_FUEL_DETOUR_CONTRACT.md) for active-route lineage, complete baseline/via comparison, destination/remaining-stop preservation, traffic context and refresh/consent invalidation. This does not grant live authority or reopen completed offline tests.

Active-trip price tie/tradeoff uses qualified G6 DETOUR in a common baseline cohort, never station distance. Keep price/detour vectors separate; missing/partial route evidence cannot silently remove candidates or choose nearest. Price refresh invalidates price-bearing ranking/consent even if the raw route history is unchanged.


Date: 2026-09-21
Inspected main: 940ca6c27565db51338b7e4bd045e3b93119d265
Status: **DESIGN FROZEN / FUEL-G5-A OFFLINE EVALUATOR CI PASS / LIVE PRICE QUALIFICATION OPEN**
Design role: Astra Medium per execution plan; not a runtime model-execution attestation.

## 1. Scope and decision

Specialize [FUEL architecture](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md) and [Opinet G2](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md). Preserve [G1 reachability](PHASE_5_FUEL_REACHABILITY_POLICY.md), [G3 availability](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md), [G4 binding](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md), generic RESOLVE_SCENARIO and local Evidence Broker.

Freeze separate raw observation, qualified reported-price evidence, comparable cohort, per-candidate ceiling assessment and complete-domain optimization assessment. A qualified price is a time-qualified reported amount, not a guaranteed future pump price, open station, reachable station or executable recommendation.

Toilet/FUEL-01/FUEL-02 CLOSED PASS and G2-A/G3-A/G4-A offline CI PASS remain unchanged. G1 registry EMPTY; G3/G4 live registries and Opinet transport DISABLED. Actual REACHABILITY UNKNOWN/UNVERIFIED. No implementation, credentials, Android/AWS changes, fuel recommendation/confirmation/navigation.

All normative rules below are ASRA design decisions. Official findings are explicitly linked; missing provider semantics remain OPEN rather than fabricated.

## 2. Authoritative findings and exact source-time limit

Public official pages rechecked on the date above; selected authenticated API endpoints were not called.

| Official source | Finding | Limit for G5 |
|---|---|---|
| [Station detail API](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1) | OIL_PRICE contains PRODCD, PRICE, TRADE_DT, TRADE_TM. Time fields are labeled reference date/time. Example has yyyyMMdd / HHmmss strings. Selected road fuels: B027 regular gasoline, B034 premium gasoline, D047 diesel, K015 automotive butane | No exact sale/report/observation/publication/effective-time definition, explicit timezone, precision/rounding guarantee, unchanged-price behavior or correction sequence established. Examples are not normative time guarantees |
| [Collection method](https://www.opinet.co.kr/user/dopds/dopDs_3.do) | VAN collection of product unit prices from credit-card terminals; direct reporting also described | Collection channel does not prove a customer card discount or define TRADE time semantics |
| [Publication schedule](https://www.opinet.co.kr/user/dopds/dopDs_4.do) | Card-terminal reflection slots: 01, 02, 09, 12, 16, 19 hours. Homepage/ARS direct edits described as reflected immediately | Publication schedule is not a per-station freshness SLA, source timestamp definition, clock-zone attestation or promise of new observations in every slot |
| [Published disclosure basis](https://www.opinet.co.kr/user/dopds/dopDs_2.do) | Describes normal station selling prices excluding discounts/surcharges under special transaction conditions | Context for a normal-retail profile, not proof of every API product's payment/service/tax fields. No personalized discount inference |
| [Average-price display](https://www.opinet.co.kr/user/dopospdrg/dopOsPdrgSelect.do) | Displays won/liter and VAT-inclusive average station prices | An average is not station evidence. API endpoint/product unit/tax/service/payment mapping still needs qualification, including automotive LPG |

**Exact current decision:** TRADE_DT/TRADE_TM retain semantic kind PROVIDER_REFERENCE_UNQUALIFIED. ASRA cannot presently certify which real-world event they measure. source_as_of=null for live qualified evaluation until an approved endpoint/product profile defines that event and its relation to price validity. Raw source fields may be retained transiently without promoting them to a current price. Asia/Seoul is a proposed domestic mapping, not a verified default.

No claim is made that the missing semantics are unavailable anywhere. Obtain KNOC authoritative field documentation or an authorized clarification plus sanitized wire evidence in a later acquisition task. Public pages establish interface context; they are not live station-price evidence. Model/web/user price assertions and screenshots cannot become authenticated observations.

## 3. Evidence objects and trust boundary

Proposed non-model contract; no schema or action type changed here.

| Record | Required fields and meaning |
|---|---|
| PriceObservation | observation ID, OPINET opaque subject/incarnation, endpoint/schema/adapter/entitlement references, exact provider product code, raw amount/time fields, immutable source record/revision if supplied, trusted acquisition provenance |
| SourceTime | semantic kind, raw civil values, explicit zone/offset and mapping version, precision/rounding, source interval lower/upper, clock/error basis, publication/effective times only if separately supplied |
| Retrieval | request start/end, proxy fetched_at, upstream versus local cache provenance, device received monotonic instant/clock session, transport delay bounds; never source time |
| PriceBasis | amount kind, currency, denominator quantity/unit, tax/fees, normal/conditional class, payment method/eligibility, service mode, conditional terms version, effective scope, qualification policy reference |
| BoundPrice | observation + G4 composite certificate reference, both provider IDs/incarnations, product/access/entrance, identity/address/coordinate/operator revisions, status/satisfied, evaluated time/deadline and reason codes |
| PricePolicy | approved source-time/unit/basis/freshness/clock/reconciliation/cohort policy versions, supporting documents, applicable endpoint/product/domain, expiry/revocation |
| CandidateCoverage | immutable domain definition/hash, provider discovery generation/completeness, unique subjects, exclusions with evidence, pending/failed/truncated/unknown counts, cohort and eligibility versions |
| OptimizationAssessment | intent/ceiling/objective version, coverage ID, complete bound observation/dependency set, comparable cohort, evaluation epoch, eligibility and time coherence, diagnostic result and invalidation generation, authorization=false |

Trusted adapters and an allow-listed registry establish authority. A caller's source_kind, approved=true, VERIFIED flag, identity state or coverageComplete boolean is not sufficient. Validate required dependency references, versions and scope; null means unknown, not “use current.” Synthetic approval exists only under explicit test context and never registers a live profile.

G4's authorization=false is an execution boundary, not a reason to reject a valid synthetic identity certificate in offline tests. A valid identity certificate still cannot confer price-source authority.

## 4. Amount, units, exact product and basis

### Decimal and units

Target canonical amount is an exact positive decimal string representing KRW per one LITER, only when endpoint/product metadata proves that mapping. KRW identifies currency; LITER identifies volume denominator, not a tank fill, kilogram or total bill. Preserve raw precision and source rounding rules. No foreign-exchange, density kg↔liter, tax addition or price-per-tank conversion.

Use bounded integer-coefficient/decimal-scale arithmetic or existing exact decimal comparison; never floating-point epsilon, integer truncation or display rounding to decide order/equality/ceiling. Source transport numbers require a lossless decoder or validated exact representation before normalization. Existing G2 helper digit limits are engineering bounds, not a provider precision certificate; record a pinned schema profile before live adoption.

Missing/null/blank/zero/negative/nonfinite/exponent-or-locale-ambiguous/overflow/unsupported-precision inputs produce no usable retail amount. Zero is unavailable/invalid under this contract, never free fuel. An expressly free promotion would require a new qualified price type outside this slice. Do not replace missing amounts with averages, previous-station values, infinity or zero.

### Product binding

| Requested fuel | Exact selected Opinet code |
|---|---|
| REGULAR_GASOLINE | B027 |
| PREMIUM_GASOLINE | B034 |
| DIESEL | D047 |
| AUTOMOTIVE_LPG | K015 |

Keep both enums and product-mapping version; reject mismatch even if amounts equal. C004 is not vehicle fuel here; unknown codes and Top20 K105 are not silently mapped. LPG_YN/brand/category does not establish a requested product price. The observation binds to the same provider incarnation, product and G4 business/product scope. No gasoline/premium interchange and no vehicle compatibility inference.

### Comparable payment/service basis

First candidate live profile: OPINET_REPORTED_NORMAL_RETAIL only, subject to G5-B qualification. Conditional prices are typed and fail closed, not implemented as discounts calculated by ASRA.

| Dimension | Required distinction / rule |
|---|---|
| Price class | Normal retail vs immediate unconditional promotion vs member/card/coupon/other conditional amount vs tax-exempt price. Unknown is not normal |
| Payment | Cash/card/unrestricted only when documented; exact card/program conditions where relevant. VAN collection is not proof of payment eligibility |
| Discount settlement | Pump discount vs later statement credit/cashback/points. Future benefits cannot be subtracted from pump unit price |
| Eligibility | Membership tier, issuer/product, spend requirement, cap, minimum quantity, date window and stacking. No guessed discount or user claim elevated to source truth |
| Service | SELF_SERVICE, FULL_SERVICE, or a documented identical-price/all-modes scope. Unknown mode is not interchangeable; mixed sites require product/pump scope |
| Taxes/fees | Same qualified VAT/tax/exemption/mandatory fee treatment. Do not add VAT again or compare net-of-tax with gross |
| Quantity | Same volume denominator and applicable quantity tier. No per-fill promotion converted to unit price without a separately approved contract |

Comparison requires exact canonical basis tuple equality under an approved mapping, not just the same price_basis string. Every dimension must be qualified or expressly not applicable according to source semantics. Two unknown values are not comparable. A general unrestricted basis must be evidenced; missing payment restrictions cannot be treated as unrestricted.

Different basis cohorts cannot be ranked against each other. If the request's comparison domain includes an unresolved or incompatible basis, block its single cheapest claim rather than silently exclude it. A narrower cohort requires an explicit revised domain/intent; no post-hoc narrowing to the known cheap subset. Prices qualified in their own basis may remain observations, but fail a different cohort's comparison predicate. No future personalized card/member service is selected in this Work.

## 5. Time normalization and freshness

### Exact semantics required before qualification

A PriceSourceProfile must state whether source_as_of is PRICE_OBSERVED, PRICE_EFFECTIVE, REPORTED, or PUBLISHED and document how that event bounds the age of the actual reported price. Publish time alone is insufficient when underlying observation delay is unknown. Where source time is report/publication, require an evidenced upper bound to underlying observation age; otherwise freshness remains UNKNOWN. Do not rename TRADE to “last sale.”

Separately preserve source observation, effective_from/to, published_at, proxy fetched_at and device receipt. Missing values remain null. A future effective price is not current price even if known and published today.

Require explicit IANA zone/offset agreement, valid calendar date/time, precision and rounding/truncation semantics. Epoch conversion never uses server/device locale. Date-only, minute-only or malformed values cannot be padded to favorable seconds. Coarse precision can become a conservative interval only under an approved source profile; first live profile accepts no unknown precision. Keep raw precision even when normalized.

Let S=[S_low,S_high] be the qualified underlying observation-time interval after source precision, clock uncertainty and any documented reporting lag. Let N=[N_low,N_high] be bounded current time. Bound generation must use a common qualified timeline.

- If bounds/zone/semantic mapping are absent: UNVERIFIED, not fresh.
- No unapproved future-skew allowance. A raw time ahead of the local clock can be accepted only when approved uncertainty mapping yields a physically consistent interval.
- If S_low > N_high, the claimed past observation is definitely future: CONFLICT/null. Never clamp its age to zero.
- If intervals overlap because of qualified uncertainty, restrict to causally possible observation times; use the oldest plausible time for age. If consistency cannot be established, UNVERIFIED.
- Reboot, clock rollback, lost UTC↔monotonic mapping or unbounded network delay invalidates active freshness. Monotonic time including sleep ages the record; wallclock changes cannot extend it.

### Freshness computation and no reset

Approved policy supplies max_source_age, retrieval/transport age, source-delay/clock bounds, comparison-time coherence, terms and policy validity. **No numeric value is approved here.** Every value requires source or measured evidence plus reviewed use-case acceptance; a frequent publisher is not a guarantee prices cannot change.

age_upper = N_high - S_low, with valid causal bounds.
source_deadline = S_low + approved_max_source_age.
The usable deadline is the earliest of source, genuine upstream retrieval, G4 binding, price basis/effective interval, authority/rights and policy deadlines, all conservatively clock-mapped. The bound request bundle additionally includes route/input/G1/G3 deadlines. At now_upper >= deadline the price is STALE. A positive age test never bypasses other gates.

Local cache reads/device receipt/HTTP Date/retry cannot refresh source age or upstream acquisition time. A genuine new upstream fetch can update retrieval evidence only; it cannot move source_deadline when source fields are unchanged. Same amount with newer source time qualifies as a new observation only if provider semantics prove the timestamp means a new price observation/attestation; routine publication-time churn is not a fresh observation.

Cadence is an input to a later refresh budget, not TTL. Do not derive “four hours,” “today,” or a polling interval from the listed slots. A provider outage never extends deadline. All cohort prices must be fresh at one evaluation epoch AND satisfy a separately approved source-time comparability/skew policy. Individual freshness alone does not establish a simultaneous market snapshot.

Future claim is limited to qualified reported prices as of their stated source times. Current PRICE does not promise the same pump price at arrival; a future guaranteed price would need separately qualified validity evidence and is outside scope.

## 6. Qualification and evidence status

PRICE VERIFIED/true requires all conjunctively:
1. Trusted approved provider/endpoint/product profile, rights/entitlement valid.
2. Exact positive amount, qualified currency/denominator/tax/payment/service basis and supported wire precision.
3. Qualified source-time semantics/zone/precision/delay mapping and approved freshness policy.
4. Fresh G4 composite certificate for exact provider subject/incarnation/product/entrance with all required revisions present and current.
5. No relevant conflict, correction gap, invalidation, expired dependency or request-generation mismatch.
6. Bounded current time and deterministic recorded assessment with earliest deadline/provenance.

This verifies a reported price; PRICE itself is not a ceiling result.

| Price state | Evidence projection | Use |
|---|---|---|
| QUALIFIED | VERIFIED / true | May participate only in matching basis/intent/context |
| UNKNOWN | UNVERIFIED / null | Missing/unqualified amount/time/basis/identity/policy; no price claim |
| STALE | STALE / null | Previously meaningful but beyond a required deadline; no current ranking |
| CONFLICT | CONFLICT / null | Relevant qualified incompatible assertions; no convenient winner |

Keep all reasons; diagnostic priority CONFLICT, STALE, UNVERIFIED. Untrusted inputs are rejected, not treated as authoritative contradictions. Missing or malformed evidence does not yield VERIFIED/false about price existence. A valid price above a ceiling remains PRICE VERIFIED/true while PRICE_CEILING is VERIFIED/false.

## 7. Reconciliation and asynchronous ordering

Price stream key = provider namespace + station incarnation + product + qualified basis identity. Source record ID/revision and timestamp semantics define ordering; retrieval order never does.

- Same station/product/source time with different amounts for the same or unresolved basis is CONFLICT, regardless of later retrieval. Do not min(), average or overwrite.
- Explicitly different qualified basis records are separate offers, not contradictory normal-price updates. They remain incomparable across cohorts. Never invent a basis difference to hide a conflict.
- Same time and exact canonical amount/basis is a duplicate; no source-age reset.
- Older source observation cannot overwrite a newer accepted observation. Reject it as OBSOLETE for active state, retaining bounded reason metadata only.
- Overlapping imprecise time intervals without authoritative ordering cannot be ordered by their midpoint or retrieval time; differing same-stream values are blocked pending reconciliation.
- A genuinely newer source time can replace a nonconflicting earlier observation only after complete qualification and current generation checks. Identical amount does not permit silent consent carryover.
- Conflict remains latched until an authoritative correction/supersession or documented complete-current-state protocol resolves the conflicting records. Merely waiting, fetching one side again or receiving an unrelated later value cannot erase it.
- Authoritative correction to an older effective period is a versioned correction event, not an obsolete network response. Require explicit source semantics/references; any affected current assessment/bundle is invalidated and requalified. No invented sequence numbers.
- Missing/partial product rows are not deletion or confirmation of last price. Preserve original observation as historical; stop current use if required update coverage/freshness cannot be proven.
- Request/context/product/identity revision mismatch always discards an asynchronous attachment. A late response cannot restore cancelled consent. Failed new data cannot roll state back to an older positive.

## 8. Intent and claim semantics

No intent handling here starts a recommendation or changes the model schema. The later implementation uses a separate typed non-model intent contract.

| Intent | PRICE rule | Allowed conclusion |
|---|---|---|
| ORDINARY: 주유소 찾아줘 | Optional unless price condition/preference is explicitly included | Missing price alone is not a mandatory non-price failure; no cheapest/savings/ceiling claim. Every mandatory fuel floor still required |
| CHEAPEST: 가장 싼 주유소 | Mandatory for every relevant candidate under complete qualified domain/cohort | Only lowest qualified reported unit price within the explicitly stated domain; never national/global cheapest |
| PRICE_CEILING: 1700원 이하 | Mandatory for candidate-specific constraint plus recommendation contract below | Exact amount <= typed ceiling; no lowest-price implication |
| CHEAPEST plus ceiling | Preserve objective and constraint together | Among completely evaluated eligible candidates satisfying ceiling, minimize comparable price; no dropped clause |

A bare “1700원 이하” does not by itself establish product, per-liter versus total amount, normal versus conditional basis or scope. Bind to explicit context or clarify in a later UI flow; no silent unit inference. The typed example ceiling is amount_decimal="1700", currency=KRW, denominator=1 LITER, comparison=LTE, requested product and basis reference. Equality passes, 1700.01 fails; compare exact source amount before display formatting. Invalid/zero/negative/ambiguous ceilings are rejected.

Per-candidate PRICE_CEILING:
- qualified matching-basis price p <= C → VERIFIED/true;
- qualified matching-basis p > C → VERIFIED/false;
- missing/stale/conflicting/incomparable price → corresponding nonpositive status/null.

A station can individually satisfy a ceiling without proving anything about other stations. Nevertheless, preserve G2's conservative initial request-level price-constrained recommendation gate: **both CHEAPEST and PRICE_CEILING requests require complete declared candidate coverage before a recommendation assessment is ready**. This avoids silently choosing a nonoptimal ETA/detour alternative from incomplete qualifying results. Per-candidate truth is kept separate from this request gate.

An empty complete eligible set yields NO_ELIGIBLE_CANDIDATE, no winner and no “no stations exist” claim. For ceiling filtering, NO_QUALIFYING_CANDIDATE requires every eligible candidate's matching-basis ceiling outcome known false. Incomplete data yields UNKNOWN, not “none under 1700.”

A cheapest failure never becomes nearest/fastest. An explicitly requested alternative is a new intent/context generation, followed later by separate local navigation confirmation. No model fallback or user assertion can turn an unknown price into evidence.

## 9. Complete candidate coverage contract

Define domain D before inspecting prices: geographic/route corridor definition, provider universe, query/pagination/filter version, product, customer/service/payment cohort, travel constraints and evaluation epoch. Record its snapshot/hash and justified discovery completeness. “All returned rows” is not “all stations in this region.”

Coverage certificate must show:
- qualified provider coverage for the declared universe, all applicable pages/queries completed, no hidden cap/truncation or missing partitions;
- exact deduplication by G4 subject/incarnation; ambiguous duplicates cannot be discarded to improve coverage;
- every D candidate partitioned into E (all mandatory non-price eligibility VERIFIED/true), X (definitively excluded by current bound evidence), or U (eligibility unresolved);
- U empty for a complete optimization result; unknown reachability/opening/identity is not an exclusion;
- every E member has a current comparable price; a missing/stale/conflicting price cannot move a member to X;
- common coherent evaluation epoch and unchanged scope/request/product/basis/eligibility/identity generations;
- counts and IDs reconcile with no omissions, duplicates or in-progress requests; caller counts alone are not authority.

Formally, D = E disjoint-union X disjoint-union U. Complete optimization requires discovery_complete AND U empty AND all relevant E prices qualified/comparable/time-coherent AND no relevant failure/truncation. If E nonempty, min(price(E)) is a scoped reported-unit-price result only.

Known ineligible X candidates need no usable price, because independent fresh evidence excludes them. Their exclusion must remain valid and auditable. If exclusion expires, they return to U and invalidate the result. Any potentially eligible member missing price blocks cheapest; optional ordinary PRICE does not override this rule.

A bounded provider-universe claim is permitted only if that universe was declared and its enumeration completeness proven. It cannot be renamed “all nearby stations.” Top20, price-sorted nearby search, arbitrary top N, result caps or a successful final page without source coverage proof do not establish real-world completeness. Do not shrink D after errors to manufacture a winner. A user-selected narrower domain requires a new request, fresh coverage and transparent limitations.

Current G1 registry is EMPTY and G3/G4 sources disabled, so actual E membership/optimization cannot be qualified even if a price appears numerically low.

## 10. Ordering, ties and independent evidence

Retain vector: product/basis/source time/price qualification; G1 conditional reachability; G3 NOW/ARRIVAL; G4 binding; DRIVING_ETA; DETOUR; coverage. Never collapse price/detour/reachability into a weighted score, invented fuel-saving estimate or implicit exchange rate.

For a CHEAPEST diagnostic, exact minimum price is the primary objective. For equal exact prices, use the already-declared non-price objective only if available and comparable for every tied candidate: same-context added drive time for an active trip with qualified DETOUR, otherwise qualified driving ETA; then road distance to the bound entrance; finally deterministic namespaced subject/incarnation order. State tied minimum price explicitly. No epsilon ties or rounded-display ties.

No missing tie field becomes zero. If a required tie metric is unresolved, return the equal-price set with TIEBREAK_UNQUALIFIED and no preferred candidate. A fixed code-point ID order may serialize that set but cannot claim a faster/better choice. Deterministic ID tie resolution is allowed only after all required metrics tie under complete evidence, not to hide a missing route.

If the request explicitly seeks price–detour tradeoffs rather than pure cheapest, preserve the nondominated vector and require an explicit preference; no unique “best” assertion from an arbitrary score. Do not estimate total savings without purchase quantity, incremental consumption, toll and tax evidence. This Work adds no such collection.

PRICE cannot prove OPEN_NOW, OPEN_AT_ARRIVAL, stock, REACHABILITY, DRIVING_ETA or DETOUR. Those facts cannot refresh PRICE. Correctly verified cheapest among unsafe/unreachable/closed candidates is not a fuel recommendation. A route or ETA change may leave the provider observation intact but invalidates the request-bound assessment and any prior consent.

## 11. Invalidation and consent

Observation storage and active authority are separate. Immutable historical observations may remain only within approved retention; no old active positive is restored automatically.

| Event | Required action |
|---|---|
| New accepted source price/time/revision/basis, even same amount | Increment price assessment generation; invalidate cohort/ranking/price-bearing proposal/consent; recompute before presenting |
| Duplicate refetch only | Do not refresh source age; recheck deadlines. Starting a refresh of a pending price-bearing proposal suspends its authorization until atomic revalidation; no automatic consent restoration |
| Price refresh failure/partial response | No deadline extension or old-positive fallback; current request optimization stays blocked pending qualified recovery |
| G4 subject/incarnation/operator/address/coordinate/entrance revision, relocation or ID reuse | Detach price from Kakao candidate, invalidate all bound price/open/route/ranking/consent; new incarnation cannot inherit price |
| Route/origin/heading/options/movement revision | Invalidate active price bundle, coverage eligibility, ETA/detour/arrival/reachability/ranking/consent; raw same-station observation may be rebound only after full revalidation |
| Range/input/fuel/product/basis/ceiling/objective/domain revision | New request generation; no old constraints, price cohort or consent reused |
| G1/G3 eligibility changes, clock session, source/basis/freshness/rights policy revocation or expiry | Invalidate dependent result/bundle and pending consent |
| Cancel/reset/process death or mismatched asynchronous response | Destroy active proposal/consent; discard late attachment |

For ordinary requests with no price claim, absent price does not invalidate an otherwise independently valid non-price fact. Once price is displayed or used in a proposal, changes require the price-bearing proposal to be rebuilt and confirmed again. No runtime proposals are enabled here.

Future local dispatch must atomically check current request/input/B/R/price/coverage/policy generations and deadlines against the confirmed snapshot. Evidence changed after confirmation means NOT_ALLOWED; re-evaluate and obtain new explicit local confirmation. Readback of range and assent to a price alternative are not navigation consent.

## 12. Fail-closed outcomes

| Condition | Result |
|---|---|
| Missing entitlement/authority/semantic/basis/freshness policy | UNKNOWN/UNVERIFIED; no live price qualification |
| Auth denial, quota/rate limit, network/TLS/timeout/5xx | Provider unavailable; affected fresh request/optimization blocked, no infinite retry or old-positive resurrection |
| HTTP 200 error/unknown schema/malformed amount/time | Invalid, not successful price |
| Missing product/price row or zero | Unknown, never 0 KRW or no station/product exists |
| Different basis or unknown basis dimension | No comparison/ceiling result in requested cohort |
| Same-stream equal-time different amount | CONFLICT, no cheapest selection |
| Stale observation or invalid G4 attachment | No active qualified price |
| Truncated/partial discovery, unknown eligibility or missing E price | Complete-domain cheapest/initial ceiling recommendation blocked |
| Qualified price but missing mandatory non-price facts | Price does not authorize recommendation/confirmation/navigation |
| Model/web/user data asserts price, coverage or authority | Reject authority promotion |
| Old async callback after revision/cancel | Discard, no consent restoration |

Use bounded reason enums; errors/logs never contain keys, authorization, raw provider URL/query/body, user transcript, address, coordinates or travel-interest trail. No key request/lookup in this Work. Future provider secret stays server-side per G2; no new location flow, account, resource, subscription or retry policy approved.

## 13. Synthetic contract matrix — PLANNED, NOT EXECUTED

Invented station IDs, amounts, times and policies are test-only, never defaults or calibrated evidence. Test clocks/provenance/identity/coverage injected; no network or credentials.

| ID | Case | Expected outcome |
|---|---|---|
| G5-T01 | Empty live price policy registry | UNKNOWN/UNVERIFIED, authorization false |
| G5-T02 | TRADE label without semantic/zone evidence | source_as_of unqualified |
| G5-T03 | Retrieval/HTTP Date supplied as source time | Reject |
| G5-T04 | Publication-only time with unknown observation lag | Freshness UNKNOWN |
| G5-T05 | Approved synthetic zone across UTC date boundary | Correct interval, device locale irrelevant |
| G5-T06 | Invalid calendar/time, date-only or unknown precision | No guessed instant |
| G5-T07 | Qualified coarse precision/rounding interval | Oldest plausible time used |
| G5-T08 | Definitely future source interval | CONFLICT, no zero-age clamp |
| G5-T09 | Bounded clock overlap vs missing uncertainty policy | Causal conservative evaluation / UNKNOWN |
| G5-T10 | Same source time refetched/cache hit/retry | Source deadline unchanged |
| G5-T11 | Same amount newer publication vs proven new observation | No reset / qualified new observation only |
| G5-T12 | Before / at / after earliest deadline | Other gates apply / STALE / STALE |
| G5-T13 | Clock rollback/sleep/reboot/session loss | No validity extension; invalidate unknown mapping |
| G5-T14 | Cadence exists but TTL/lag policy absent | No freshness VERIFIED |
| G5-T15 | Exact positive decimal equivalent formatting | Equal canonical amount |
| G5-T16 | Fractional ordering/ceiling/display rounding | Exact comparison preserved |
| G5-T17 | Missing/null/blank/zero/negative/nonfinite/overflow | No usable amount, never free |
| G5-T18 | Locale/exponent/unsupported precision/lossy wire number | Reject or require qualified lossless decoding |
| G5-T19 | KRW/LITER missing; kg or total-fill amount | No implicit unit/conversion |
| G5-T20 | Each selected exact product code, mismatched request | Exact positives only; mismatch blocks |
| G5-T21 | C004/unknown/K105/category/brand substitute | Unsupported, no alias |
| G5-T22 | Same qualified normal-retail basis tuple | Comparable in synthetic cohort |
| G5-T23 | Cash/card/member/coupon/tax/service mismatch | No cross-basis comparison |
| G5-T24 | Both bases unknown or same opaque basis label | Not sufficient for comparability |
| G5-T25 | Card-terminal provenance or user card claim | No discount eligibility proof |
| G5-T26 | Self/full/mixed service unresolved | No implicit equal service basis |
| G5-T27 | Later cashback/points/min-quantity promotion | No subtraction from normal unit price |
| G5-T28 | Same stream/source time unequal amounts | CONFLICT, no min/average |
| G5-T29 | Same time/value duplicate | No source-age reset |
| G5-T30 | Older response arrives after newer | OBSOLETE, latest retained |
| G5-T31 | Overlapping time intervals, no revision order | Unresolved/conflict, no midpoint ordering |
| G5-T32 | Authoritative correction/supersession vs later fetch | Requalify / conflict remains |
| G5-T33 | Newer valid observation with same amount | Invalidate price-bearing proposal/consent |
| G5-T34 | Different qualified basis offers at same time | Separate offers, not normal-price overwrite |
| G5-T35 | Wrong G4 subject/product/incarnation/missing revision | No candidate price attachment |
| G5-T36 | Relocation/operator/ID reuse with same name | Invalidate bound price and consent |
| G5-T37 | Ordinary request with missing price | No price claim; mandatory fuel floor still blocks |
| G5-T38 | Cheapest with any E missing/stale/conflicting price | Block cheapest, no nearest fallback |
| G5-T39 | Typed ceiling exact equality / fraction above | PRICE true; ceiling true / false |
| G5-T40 | Ambiguous ceiling unit/product/basis | Clarification-required diagnostic, no inference |
| G5-T41 | Individual ceiling passes but coverage incomplete | Candidate truth retained; request recommendation blocked |
| G5-T42 | Complete E all over ceiling vs incomplete E | No qualifying candidate / UNKNOWN |
| G5-T43 | Cheapest plus ceiling | Preserve both conditions |
| G5-T44 | Complete synthetic D/E/X/U, comparable fresh prices | Scoped minimum assessment only, authorization false |
| G5-T45 | Unknown eligibility, expired exclusion or hidden candidate | Coverage incomplete |
| G5-T46 | Fresh independently excluded X lacks price | Does not create missing E price; proof required |
| G5-T47 | Top20/cap/partial page/failed detail | No complete cheapest claim |
| G5-T48 | Post-hoc known-price subset replaces declared domain | Reject scope substitution |
| G5-T49 | Missing IDs/duplicate/incorrect coverage counts | Certificate invalid |
| G5-T50 | Individually fresh prices fail temporal coherence | No optimization |
| G5-T51 | Empty complete domain/eligible set | No winner, no nonexistence assertion |
| G5-T52 | Equal exact price and all tie metrics qualified | Declared tie order; tied price disclosed |
| G5-T53 | Missing tie metric / display-rounded equal prices | Unresolved tie / actual decimal order |
| G5-T54 | Price-vs-detour tradeoff without preference | Vector/set only, no arbitrary score |
| G5-T55 | Price positive but G1/G3/G4 unavailable | No cross-predicate promotion or execution |
| G5-T56 | Route/input/basis/scope revision changes | Bundle/ranking/consent invalidated |
| G5-T57 | Refresh while consent pending, failure or duplicate | Suspended; no automatic restoration |
| G5-T58 | Auth/quota/network/HTTP-200 error | Bounded unavailable/invalid; no freshness reset |
| G5-T59 | Cancel plus late callback / atomic dispatch mismatch | Discard/block |
| G5-T60 | Model/web/user sets VERIFIED/complete/approved | Reject trust escalation |
| G5-T61 | Synthetic profile passed to live path | Registry remains empty/disabled |
| G5-T62 | Secret/location/raw-error canaries | No leakage in diagnostics |
| G5-T63 | Existing 159 backend cases + Android regression | Preserve prior PASS contracts |
| G5-T64 | Offline imports/evaluation without secrets/network | No transport/route/SDK registration |

## 14. OPEN gates and collection plan

| Gate | Evidence required; current status |
|---|---|
| G5-S source semantics | KNOC endpoint/product TRADE event definition, precision/zone, unchanged-value and correction behavior; OPEN |
| G5-B basis | Endpoint/product KRW/unit/tax/normal-payment/service semantics and conditional scope; OPEN |
| G5-F freshness | Documented cadence plus measured/reporting lag and outage behavior, approved age/clock/future-skew/transport/effective bounds; OPEN, no numbers |
| G5-C comparison coverage | Qualified domain discovery completeness, eligibility partition, price cohort and time-coherence policy; OPEN |
| G5-U updates | Source ordering/correction/reconciliation and valid complete-snapshot semantics; OPEN |
| G5-I binding | Live G4 certificate lifecycle and request dependency closure; OPEN |
| G5-R rights/cost | Existing G2 entitlement/derived comparison/cache/display/retention/quota gates; OPEN |
| G1/G3/G4/G7 | Unchanged live calibration/source/identity/privacy gates; no closure from G5 design |

Later authorized collection: obtain source-owned semantic documentation and redacted wire fixtures for changed and unchanged prices, each product/basis, out-of-order corrections, missing rows and failures. Correlate documented event times with authorized observations across publication boundaries, clock changes and outages. Record uncertainty and actual publication/observation lags; a limited sample maximum cannot prove a universal bound. Review acceptable comparison age/coherence against the stated reported-price use case and source limitations. No unsafe driving, secret exposure, bulk scraping or silent tariff acceptance.

No G5 live freshness VERIFIED until source semantics and cadence/lag policy are qualified. A missing provider guarantee can remain a blocker; synthetic tests cannot supply it. This task performs no acquisition contact, subscription, credentialed price polling or calibration.

## 15. One minimum Sol slice and compatibility

Select **FUEL-G5-A offline price qualification/cohort/coverage evaluator + non-model schema + G5-T01..G5-T64** in existing Node backend.

Suggested files:
- backend/src/providers/price-qualification-contract.mjs
- backend/test/price-qualification-contract.test.mjs
- shared/contracts/fuel-price-qualification-evidence.schema.json

Implement pure already-decoded observation validation, exact decimal/basis/product checks, qualified time-interval/deadline handling, immutable update/conflict reducer, G4-bound revisions, per-candidate ceiling and request coverage/optimization diagnostics. Inject source profiles/clock/certificates/coverage; registry EMPTY/DISABLED and authorization=false always. No live HTTP client, wire decoder, secret resolver, model schema, Android, AWS, recommendation engine/dispatch or display.

G2 already supplies decimal helpers and elementary freshness/coverage/reconciliation tests. Reuse pure helpers where compatible, but its string basis and boolean coverage/identity inputs do not establish G5 authority. G2 evaluateCoverage's every-price ceiling summary is not G5's per-candidate ceiling contract. G2's ID-only tie helper is not a complete context-bound optimization result. Keep these existing offline behaviors and tests; implement the specialized G5 contract separately, testing explicit projections with fakes rather than changing legacy semantics or silently wiring it into runtime.

A G4 MATCHED enum alone lacks required subject/revision/time proof for G5: the injected binding wrapper must carry and validate the full G4 contract dependencies. No caller booleans stand in for certificates. Positive test outputs are deterministic diagnostics only.

Later Sol Work runs the 64-case matrix plus existing backend and Android regression/build CI, updates evidence and stops. No physical test is required for an offline slice. CURRENT_HANDOFF holds the only active next task.

## 16. Verification boundary

Latest main matched supplied 940ca6c. Twelve requested documents retrieved in order, current handoff/contract changes and relevant G2/G4 code/schema inspected. No AGENTS.md in repository tree. Existing CI 35583326083 SUCCESS at 2b706affeffc4a8527104ae33b2b00695af47e9f; comparison to inspected main is docs-only. Existing 159 backend tests and Android unit/build PASS preserved. G5 tests are planned, not executed. Documentation-only changes do not trigger current workflow path filters.

AWS Core successfully read only STS identity, existing CloudFormation stack and Lambda metadata: account 068542298465, ap-northeast-2, asra-model-interpreter-dev UPDATE_COMPLETE, Lambda Active/Successful. No secret-value/log reads, invocations, provider calls, deployment or mutation.

## 17. FUEL-G5-A implementation verification

The authorized offline price qualification/cohort/coverage slice is implemented without live provider access.

Executable artifacts:
- `backend/src/providers/price-qualification-contract.mjs`,
- `backend/test/price-qualification-contract.test.mjs`,
- `shared/contracts/fuel-price-qualification-evidence.schema.json`.

The runtime price registry remains EMPTY/DISABLED. Synthetic source, basis, freshness, identity and coverage approvals require explicit test context and cannot establish live price authority.

Implemented mechanics include typed source-time intervals, exact decimal/product/basis validation, G4 revision-bound certificates, earliest-deadline freshness, immutable update/conflict reconciliation, per-candidate ceiling truth, complete D/E/X/U coverage, coherent scoped cheapest assessment, qualified tie handling and price-bearing bundle invalidation. Optimization outputs remain diagnostics only with authorization=false.

G5-T01..G5-T64 are executable. Initial CI run `35587252450` found two fixture-only deadline errors (T10/T12): retrieval expiry was earlier than the source-age boundary that the cases intended to isolate. The fixtures were corrected; production freshness logic remained conservative and unchanged.

Final CI run `35587350090` passed:
- 223 backend tests / 223 pass / 0 fail,
- all existing Android unit regressions,
- Android debug build/upload.

This closes **FUEL-G5-A offline engineering only**. G5-S/B/F/C/U/I/R remain OPEN. No actual price is qualified, no cheapest/ceiling recommendation is authorized, and no live source-time/timezone/freshness/payment-basis/domain-completeness claim is made.
