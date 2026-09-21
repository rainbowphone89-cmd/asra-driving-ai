# PHASE 5 — FUEL-G3 Station Operating Availability Contract v1

## FUEL-G6 dependency clarification — 2026-09-21

See frozen [FUEL-G6 detour contract](PHASE_5_FUEL_DETOUR_CONTRACT.md) for active-route lineage, complete baseline/via comparison, destination/remaining-stop preservation, traffic context and refresh/consent invalidation. This does not grant live authority or reopen completed offline tests.

OPEN_AT_ARRIVAL binds the same G6 via pre-fuel prefix, departure and G4 entrance. Route refresh invalidates arrival-bearing bundles; OPEN_NOW remains independent. G3 revision changes invalidate the bound G6 request bundle without fabricating new raw route observations.


## Continuity — FUEL-G4 design, 2026-09-21

[FUEL-G4 station identity contract](PHASE_5_FUEL_STATION_IDENTITY_CONTRACT.md) now specializes cross-provider identity, address equivalence, qualified CRS/control points, vehicle entrance/directed approach and revision binding. Existing offline core and CI PASS remain unchanged. G4 design does not qualify a real station association: all live sources remain DISABLED, numerical spatial/time policies unapproved and G1 registry EMPTY. Apply G4's dependency contract before any future live price/operating/route association. Prior implementation descriptions below retain their historical scope; CURRENT_HANDOFF owns the only active next task.


Date: 2026-09-21
Inspected main: 9aec185e4f91662fa299dbe4d6185cf385c4405e
Status: **DESIGN FROZEN / FUEL-G3-A OFFLINE EVALUATOR CI PASS / AUTHORITATIVE LIVE SOURCE NOT QUALIFIED / G3 LIVE GATE OPEN**
Design role: Astra Medium per execution plan; not a runtime model-execution attestation.

## 1. Scope and decision

Specialize the opening predicates in [FUEL architecture](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md) without redesigning generic RESOLVE_SCENARIO/Evidence Broker. Preserve toilet, FUEL-01, FUEL-02 CLOSED PASS and FUEL-G2-A offline CI PASS. [G1](PHASE_5_FUEL_REACHABILITY_POLICY.md) numeric policy stays OPEN/registry EMPTY; actual REACHABILITY UNKNOWN/UNVERIFIED. [G2](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md) live Opinet remains DISABLED.

Freeze two distinct predicates: OPEN_NOW and OPEN_AT_ARRIVAL. A published schedule is a plan, not proof pumps are operating. Select a future station/operator-authorized schedule plus operational-status/exception source, subject to the qualification gates below. No currently qualified nationwide live source, API entitlement or station-specific operating record has been established for ASRA.

All fields, algorithms, intervals and tests below are ASRA design decisions unless identified as official findings. This Work creates docs only: no provider implementation, Android wiring, source outreach/application, secrets access, AWS deployment, recommendation or navigation.

## 2. Authoritative source inventory — findings and realistic candidates

Public sources reviewed on 2026-09-21. A website's existence does not prove a licensable feed or current operational truth.

| Candidate / scope | Official finding or investigation result | Authority and entitlement limit / decision |
|---|---|---|
| KNOC Opinet selected station APIs | Detail has identity, facilities and per-product prices; nearby/Top20 have discovery/price fields. Their documented responses contain no hours, current-open, holidays or temporary closure fields. [Detail](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1), [nearby](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=3), [Top20](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=2) | No G3 evidence from selected G2 endpoints. MAINT_YN describes a repair facility, not maintenance downtime. Price/TRADE time is not operational status |
| Opinet premium/custom | Public service page lists bulk basics, changed basics and prices, and offers custom API discussions. It does not establish a current-open feed. [Service catalogue](https://www.opinet.co.kr/user/custapi/custApiInfo.do) | Future candidate only; request schema, coverage, source authority, change delivery, rights and commercial terms before qualification. General key/premium payment does not imply G3 access |
| SK Energy operator network | Enclean's official page links station lookup to SK Energy; current fetch of that route redirects to its homepage. [Official entry](https://www.enclean.com/), [linked network route](https://www.skenergy.com/business/networkgas) | Potential chain/operator source. No machine-readable hours/status or ASRA feed entitlement proven. Customer-service hours on Enclean are NOT station hours. Operator/chain contract and branch authority needed |
| S-OIL operator network | Public site has a station-search entry; inspected gift-voucher finder and terms do not establish station operations data or API. [Official site entry](https://www.s-oilbonus.com/smap/A-Smap-HB-001) | Potential schedule/status agreement for its network only. Voucher seller/member service is not pump operations. No public API/refresh SLA/redistribution right established |
| GS Caltex / HD Hyundai Oilbank | Kixx redirects to energyplus with no inspectable field contract; Oilbankcard returned 403 in this review. [GS entry](https://www.kixx.co.kr/), [HD entry](https://www.oilbankcard.com/) | Candidate operators, not verified source integrations. Cannot assert fields absent or present from failed/dynamic retrieval; no bypass/private endpoint scraping |
| Highway operator / individual station operator | Korea Expressway data portal was not retrievable in this review. [Portal](https://data.ex.co.kr/) | Potential limited motorway/operator schedule and notices source, not a verified nationwide feed. Direction-specific station ID, non-expressway gaps and actual pump scope must be proven |
| Municipal licensing / administrative closure data | LOCALDATA timed out; public-data station search could not be fetched. [Administrative portal](https://www.localdata.go.kr/), [public-data portal](https://www.data.go.kr/) | Not qualified in this review. A later authenticated, effective administrative closure can be negative evidence; an active registration cannot prove open now. No asserted hourly feed, fields, freshness or license |
| Kakao Local | Documented POI responses provide ID/name/category/address/phone/coordinates/place_url; no hours/current-open field. [Local response contract](https://developers.kakao.com/docs/ko/local/dev-guide) | Usable candidate identity source subject to G4, not G3. Kakao Map UI and place_url are not a licensed hours API. Do not scrape/private-call them |
| Kakao separate partnership | Developer operating policy describes partnership enquiry for functions outside public services. [Operating policy](https://developers.kakao.com/terms/ko/site-policies) | Possible contracted source only. Exact field provenance (operator versus user edits), schedule/status semantics, exceptions, timestamp, storage/display/redistribution and ASRA access all OPEN. Public Local key grants no inferred hours entitlement |
| KASI special-day calendar | Official catalogue offers holiday/special-day data, dates and public-institution holiday classification; listed free, unrestricted use, automatic approval, key-based REST/XML. [Official catalogue](https://www.data.go.kr/data/15012690/openapi.do) | Calendar dependency candidate, never station operating evidence. Issued quota/coverage/revisions and correct holiday operation must be validated; anniversary data is not interchangeable with holiday data |

Selected path: qualify one operator-authorized station-specific feed (schedule + exceptions + operational scope), rather than assume national coverage. A directly published official operator page can support a schedule only after provenance/rights/normalization review; a web result/snippet, model summary, unverified screenshot, user report or undated “24 hours” cannot become an authoritative normalized record. No actual operator feed is selected as available today.

Source acquisition checklist for a later separately scoped task: authenticate provider's authority over the specified branches/products; obtain field dictionary and example records; document approved access method, keys, quota, fees, uptime/change-latency semantics, bulk/cache/display/derived-evidence/cross-provider rights, retention and revocation. A contract with a brand must establish authority over franchise operations; brand ownership alone is insufficient. No messages, applications or agreement acceptance were performed here.

## 3. Three layers of facts

| Layer | Meaning | Cannot prove |
|---|---|---|
| PublishedSchedule | Dated/versioned intended service intervals for identified station/product/access mode | Pumps working, stock, unreported closure, future guaranteed service |
| OperationalObservation | Authorized station/operator state at a source observation time: ACCEPTING_FUEL_SERVICE / CLOSED / TEMPORARILY_CLOSED / MAINTENANCE / PRODUCT_UNAVAILABLE / UNKNOWN, with scope and validity | Indefinite continuation or future opening simply because observed open now |
| DerivedAvailability | Deterministic time-window assessment of schedule, exceptions, operational evidence and approved policy | Guaranteed service/arrival, reachability, price, or navigation consent |

A generic “business open” state must not map to ACCEPTING_FUEL_SERVICE unless the provider defines it for the requested fuel service, customer eligibility and access mode. Shop/carwash/repair/cashier hours differ from pump hours. Self-service/unattended availability must be explicitly covered. Operational evidence must address required product/service availability; no invented inventory liters or claim that every pump works.

Qualified schedule-only results may expose an internal diagnostic SCHEDULE_OPEN / SCHEDULE_CLOSED / SCHEDULE_UNKNOWN. SCHEDULE_OPEN never satisfies OPEN_NOW or OPEN_AT_ARRIVAL. A qualified definite closure can disprove the relevant time-window predicate without positive operational evidence; absence of a closure message is not an affirmative open observation.

## 4. Station-specific binding and source contract

Reuse G2's strict qualified identity dependency; do not weaken its address/CRS/unique branch/entrance requirements. Bind operator_station_id → Opinet subject if present → Kakao routing candidate and entrance with versioned evidence. All required provider IDs must be exact for their namespace, not fuzzy name aliases.

Separate station, service scope (fuel product, public/member access, staffed/self-service mode) and physical entrance/carriageway. A chain-wide declaration is usable only if its documented scope explicitly includes the branch and service; no automatic inheritance of chain hours. Station split, relocation, operator change, inconsistent address/coordinate or ambiguous opposite carriageway produces no positive binding.

Proposed non-model DTO families (semantic design, no schema implemented here):

| Record | Required fields |
|---|---|
| AuthorityProfile | provider/authority ID, allowed station/service scope, source method, entitlement/rights reference, schema version, approval/revocation, timestamps/clock mapping, change and forecast coverage policies |
| BoundStation | namespaced IDs, identity assessment ID/version/expiry, entrance/direction and product/access scope |
| PublishedSchedule | record/version, subject, source_as_of, published_at if supplied, retrieved_at, zone ID, tzdb version, effective dates, weekly intervals, explicit closed days, holiday rule, exceptions, completeness scope |
| OperationalObservation | record/version, subject/service scope, typed state, observed_at interval, effective_from/to, received_at, validity basis, heartbeat/sequence or complete snapshot marker, restrictions, forecast/attestation horizon if supplied |
| ExceptionRecord | station/service, closure or replacement hours, effective interval/date, reason class, authority/version, supersedes/clears record ID, publication/observation times; unknown end explicit |
| ArrivalContext | request/context/report/route revisions, station/entrance, route computed time/departure interval, ETA lower/upper, uncertainty policy, access/queue/service upper bounds and provenance |
| AvailabilityPolicy | approved source/clock/TTL/future horizon/holiday/uncertainty/service-window rules with evidence references; no numeric defaults |
| Assessment | predicate, state SUPPORTED/NOT_SUPPORTED/UNKNOWN, status/satisfied, basis NOW_OPERATIONAL or ARRIVAL_CONDITIONAL, query interval, evaluation/deadline, dependency IDs/versions, bounded reasons and authorization=false |

Unknown is null plus reason, never silently empty/closed/open. Empty exception array is meaningful only within an authoritative complete snapshot for the relevant scope/horizon. DTO authority tags are set by trusted adapters/registries, not trusted because a caller or model writes AUTHENTICATED. Synthetic source profiles never authorize live records.

## 5. Schedule/time semantics

Use station civil time with explicit IANA zone. For a Korean station the approved profile can specify Asia/Seoul; never infer the provider timestamp's zone from a phone locale. Store instants in UTC and keep original civil time/offset/precision plus tzdb version. Missing zone, invalid calendar date, ambiguous timestamp interpretation or unbounded clock error blocks affected predicates.

Weekly schedule uses ISO weekdays 1 Monday through 7 Sunday and a stated effective date range. Multiple intervals permit breaks. Intervals are half-open [open, close): exactly close is closed. Open=close is invalid/ambiguous unless a distinct authoritative ALL_DAY encoding is given. Do not reinterpret 00:00–00:00 as 24 hours.

Overnight intervals belong to their starting weekday/date and have an explicit end-day offset. For example, synthetic Friday 22:00 to Saturday 02:00 spans two civil dates; it does not grant all of Saturday. Normalize overnight periods into dated intervals before exception evaluation. Do not infer a next-day offset merely from malformed end < start when the source format does not define that convention.

Holiday semantics are station-specific:
- weekends and public holidays are distinct; substitute/temporary holidays, lunar-date holidays and year transitions require a versioned complete calendar over the query horizon;
- an official calendar classifies dates, not whether a station closes;
- schedule must explicitly define holiday behavior (specific intervals, closed, or certified same as normal). “연중무휴” does not establish pump downtime exceptions or source freshness;
- missing relevant holiday policy/calendar coverage yields UNKNOWN, not normal weekday fallback;
- absence from a partially fetched calendar does not prove a workday. Pagination/completeness and later temporary-holiday amendments matter.

Date-specific exceptions override the weekly/holiday template only when the source schema declares replacement semantics. Apply exceptions to the actual civil-time segment, including overnight spillover into a holiday. A full-day closure removes carryover hours on that date. A replacement opening interval does not revive a separate live maintenance closure. Ambiguous start-day versus calendar-day exception semantics remain UNKNOWN.

“24시간” means only a normalized all-day scheduled interval when authority, station/product scope, effective dates, holiday behavior and exception coverage are known. It does not mean perpetual validity, every product available, cashier staffed, or absence of downtime. All-day labels for an attached convenience store cannot be borrowed by the station.

DST is not assumed for current Korea operation; reject unsupported zones or ambiguous/nonexistent civil instants. If a future approved zone supports transitions, require explicit offset/fold rules and test them. No blanket 24-hour milliseconds arithmetic for civil days.

## 6. Source selection, conflicts and closure precedence

Use all relevant qualified evidence; no majority vote, model confidence or selecting the most convenient positive record.

1. Verify authenticity/subject/service scope and determine whether records actually overlap in time. Different products, dates or service modes are not automatically contradictions.
2. A declared temporary closure/maintenance exception overrides a base schedule's open interval by its defined exception semantics; this expected override is NOT a source conflict.
3. A relevant authoritative restriction (including an effective administrative prohibition if later qualified) cannot be cleared by ordinary “open” status or a third-party schedule.
4. Opposing operational claims for the same subject/scope/time, or inconsistent schedule versions without an explicit supersession rule, yield CONFLICT/null. A new receipt time does not establish which source is correct.
5. Clear a closure only with an authorized reopening/cancellation referencing the affected event, or an approved complete-state replacement with monotonic version and documented authority. ETA passing the predicted repair end is not proof of reopening.
6. An unresolved credible closure cannot expire into a positive open state. Once its current truth is no longer fresh, retain a closure-resolution blocker (UNKNOWN/STALE), not an eternal VERIFIED false. An authoritative restriction with a legally/effectively defined duration is handled by its own approved source contract.
7. Sequence gaps, missing heartbeat, partial update stream or unknown exception completeness prevent positive evidence. A recovery needs an authoritative complete snapshot/reconciliation, not HTTP 200 alone.

Untrusted web snippets/model output/user assertions are not promoted to closure facts either. They can be rejected or trigger a separate recheck, but must not arbitrarily rewrite the qualified registry. A qualified conflict stays blocked until source-level resolution; user confirmation cannot resolve it.

## 7. OPEN_NOW contract

Meaning: evidence supports that the bound station is accepting the requested fuel service throughout the current time uncertainty interval, under the declared policy. It is not a guarantee of service completion or future availability.

Let N = [now_lower, now_upper], derived from a trusted bounded UTC↔monotonic clock mapping.

SUPPORTED / VERIFIED / satisfied=true requires:
- approved source and policy, exact qualified identity/service binding and no revocation/conflict;
- complete effective schedule + holiday/exception interpretation covering N;
- N wholly inside applicable open intervals, with upper endpoint strictly before exclusive closing;
- a fresh qualified ACCEPTING_FUEL_SERVICE observation covering N under its approved current-validity policy, including required product/access mode;
- complete relevant operational/exception update coverage, no closure/maintenance/product restriction;
- all mandatory dependencies valid at evaluation with bounded time uncertainty.

Schedule-only, map-only, price-only, a current POI, provider connectivity or absence of reported closures cannot satisfy this predicate. Do not substitute a recent sale for operational observation.

NOT_SUPPORTED / VERIFIED / satisfied=false is permitted when qualified, current identity-bound evidence definitively excludes any part of the required N interval (e.g. closing boundary or authoritative closure). It means the universal support predicate fails; for an uncertainty interval it does not claim every instant is closed. Missing positive evidence alone yields UNKNOWN, not false.

OPEN_NOW has no route/ETA prerequisite. Its station-specific fact can exist independently of reachability, but the request bundle still cannot authorize execution without all other gates.

## 8. OPEN_AT_ARRIVAL contract

Meaning: a conditional, evidence-backed forecast supports fuel service over all plausible arrival and required service times for the current route/request. It is not a guarantee that no future incident will occur.

Require fresh successful directed route to the bound entrance for the pre-refuelling leg, route revision/options/origin binding, bounded departure delay, an approved ETA-uncertainty model and approved non-driving service allowances. A route's single ETA is not automatically a lower/upper bound. No fixed extra minutes or percentage is invented.

Define using validated finite nonnegative durations with checked arithmetic:

```text
A_low  = departure_lower + travel_duration_lower
A_high = departure_upper + travel_duration_upper
W_low  = A_low
W_high = A_high + entrance_access_upper + queue_upper + fuel_service_upper
W      = [W_low, W_high]
```

Use non-driving access only if it is not already in route travel time. Document coverage to avoid double-counting. Queue/service bounds cannot default to zero. Purchase quantity/service mode may affect required duration; without a justified upper bound, the full-service-window predicate stays UNKNOWN. User-reported range does not supply these bounds. Do not collect payment/quantity or add new V1 functions in this task.

SUPPORTED / VERIFIED / satisfied=true requires:
- exact route/context/service binding and qualified W;
- schedule, holidays and exceptions completely resolved across every date intersecting W;
- every instant in W inside qualified open intervals, with W_high strictly before closing/service cutoff;
- fresh authorized operational evidence plus an approved forward-validity/forecast policy whose support horizon includes all W, without any overlapping closure;
- every supporting dependency's validity covering W, not merely now; uncertainty and source-latency limits respected;
- no unresolved conflicting or gap evidence.

A recent OPEN observation is not permission to extrapolate to arrival; its future support horizon must be evidenced and policy-approved. A future-opening claim needs an explicit qualified future operational attestation/forecast and schedule, not only today's timetable. No such live forecast policy is approved now. Future incident risk must be disclosed as conditional; no promised arrival/service.

Closing handling: at W_high == close, fail the universal support predicate; do not round down ETA to squeeze through. If W overlaps a known closed segment, return NOT_SUPPORTED with reason WINDOW_INTERSECTS_CLOSURE. If bounds/source coverage are unknown, return UNKNOWN; not “closed at arrival.” Very wide uncertainty may make support impossible, which is an honest blocked result.

The predicates are independent: OPEN_NOW can be true while arrival is unknown/false; arrival can conditionally be true for a later opening while now is false, if its separate future evidence is valid. Existing FUEL floor requires BOTH, so neither case authorizes navigation. No policy change to permit waiting at a closed station.

## 9. Freshness, expiry and invalidation

Keep observation time, publication time, effective interval and retrieval time separate. Schedule effective range does not prove the record was recently checked; source freshness does not expand its effective range. HTTP Date/retrieval time cannot replace source_as_of. Date-only observation times remain bounded intervals using the oldest plausible instant; unsupported precision cannot pass.

Separate approved policies for schedule review age, operational heartbeat/change latency, exception completeness, holiday revisions, identity, route age, clock uncertainty and forward forecast horizon. No numeric TTL or service/ETA safety margin approved here. Policies require provider documentation or measured qualified evidence and explicit version/approval.

At evaluation, compute earliest dependency deadline. Now >= deadline is expired. An arrival support horizon must end strictly before every relevant dependency deadline/effective limit, or that dependency must carry a separately evidenced effective/forecast validity covering the horizon. A refresh expected before arrival is not evidence now. Receipt, retry and cache hits never reset source age.

Monotonic elapsed time ages local results; UTC maps external times with bounded uncertainty. Clock jumps, reboot/session changes or lost mapping invalidate derived eligibility. Price freshness and G1 input freshness are separate and cannot refresh G3.

| Change | Invalidation |
|---|---|
| Source status, schedule/exception/holiday version, authority/rights revocation | Both predicates and all dependent candidate/ranking/consent snapshots |
| ID/address/coordinate/branch/product/access/entrance change | Rebind before either predicate can be reused |
| Route/origin/options/departure delay/ETA/service bound change or vehicle movement | Arrival predicate and request bundle/consent; independently fresh same-station OPEN_NOW fact may be retained but rechecked |
| Range/report/reachability revision | Invalidate combined fuel eligibility/ranking/consent and arrival's request binding; a historical station fact does not become vehicle evidence |
| New request/cancel/reset/process death | Destroy active assessment/consent; reject late callbacks |
| Source outage, gap, policy unset or expiry | Affected predicate UNKNOWN/UNVERIFIED or STALE, no old positive resurrection |

Bind async results to request, station, product, identity, route, input, source-snapshot and policy generations. Future Android dispatch must atomically revalidate the complete bundle and explicit local confirmation; no action authorized by this design.

## 10. Status mapping and fail-closed rules

| Assessment | Evidence record |
|---|---|
| All positive conditions met | SUPPORTED, VERIFIED, true, basis and bounded horizon attached |
| Qualified exclusion within known query interval | NOT_SUPPORTED, VERIFIED, false; this is failed interval support, not a global permanent-closure claim |
| Missing/unqualified source/policy/identity/time/ETA/service bounds | UNKNOWN, UNVERIFIED, null |
| Only expired relevant evidence | UNKNOWN, STALE, null |
| Unresolved qualified contradiction | UNKNOWN, CONFLICT, null |

Diagnostic priority: CONFLICT, then STALE, then UNVERIFIED; retain all reasons. Invalid identity cannot yield a closure decision about another station. Missing future-window inputs do not prevent a separately valid negative/positive OPEN_NOW assessment. Network/auth/quota/parse failures are provider unavailability, not station closure.

Missing data has no fallback to price/POI/model/web, 24-hour chain defaults or nearest candidate. Fresh price cannot satisfy either predicate. Verified hours cannot satisfy price, product stock or REACHABILITY. Every blocked fuel request keeps confirmation NOT_ALLOWED and execution BLOCKED_SCENARIO_EVIDENCE; current unrelated navigation remains unaffected.

No positive live G3 records are possible from today's qualified source registry (EMPTY/DISABLED). Testing hypothetical positives does not close a live gate.

## 11. Rights, privacy, cost and operational qualification

Require source-specific permission for access, normalization/derived assertions, end-user display/attribution, refresh, cache, cross-provider identity and any retention. Public website access or a map URL is not permission to scrape. Do not copy a membership website's terms into an assumed data license. No providers contacted or contracts accepted.

Future source calls should use station IDs/date horizons/product scope without raw audio, transcript, user range or complete GPS trail. Prefer fetching station data and evaluating exact ETA locally; sending station/time can still reveal travel intent, so review FUEL-G7 before a new flow. Provider secrets remain server-side in Secrets Manager under existing security boundaries; no creation/read in this Work.

Source feeds/partnerships may have fees and limited station coverage. Calendar catalogue's free label does not establish all operating-data costs. Account quota, polling/change subscriptions, source review/manual onboarding, API/Lambda/log/cache costs remain UNKNOWN until concrete provider choice. No blanket polling per location tick, fixed-cost resources or paid agreement approved.

To qualify a live source, collect a redacted evidence package: station authority and identity proof, complete schema/success/error/update examples, hours versus pump/product semantics, holidays/overnight/24h/exception rules, publication/observation times, heartbeat and gap recovery, closure/reopen lifecycle, source and forecast validity, rights/fee/quota terms, and independent scenario validation. Source numeric policies and ETA/service bounds need justified coverage, not arbitrary defaults. No unsafe driving or running out of fuel to collect evidence.

## 12. Synthetic test matrix — planned, not executed

Tests use explicit fictitious station IDs and approved SYNTHETIC_TEST policies only. No live key, location or provider transport. Times/durations in fixtures are examples, never production policy.

| ID | Case | Expected result |
|---|---|---|
| G3-T01 | Empty runtime source/policy registry | Both UNKNOWN/UNVERIFIED; execution blocked |
| G3-T02 | Recent price/price timestamp or POI alone | Neither opening predicate verified |
| G3-T03 | Qualified schedule-only open | SCHEDULE_OPEN diagnostic; actual predicates UNKNOWN |
| G3-T04 | Complete synthetic open schedule + operational coverage of N | OPEN_NOW VERIFIED/true |
| G3-T05 | Qualified current closure | OPEN_NOW VERIFIED/false |
| G3-T06 | Missing/ambiguous station or product/access binding | No positive or wrong-station negative |
| G3-T07 | Same name opposite carriageway/co-located business | Identity unresolved; no join |
| G3-T08 | Shop/cashier/carwash hours versus pump hours | Wrong scope rejected |
| G3-T09 | Staffed closed but expressly supported self-service | Evaluate exact supported mode; no implicit inheritance |
| G3-T10 | Unknown timezone/device locale differs | Unknown source zone blocks; phone locale irrelevant |
| G3-T11 | Weekday with multiple intervals/break | Break excludes service |
| G3-T12 | At opening / exactly closing | Inclusive opening subject to all evidence / exclusive closing fails |
| G3-T13 | Open=close 00:00 pair | Invalid unless explicit qualified all-day encoding |
| G3-T14 | Overnight Friday→Saturday | Correct dated intervals; no whole-next-day assumption |
| G3-T15 | Full-day holiday closure clips overnight spillover | Closed segment retained |
| G3-T16 | Holiday same-as-normal explicitly approved / missing | Use explicit rule / UNKNOWN |
| G3-T17 | Substitute/temporary holiday calendar revision | Reevaluate and invalidate old consent |
| G3-T18 | Calendar partial/pagination gap/year boundary missing | No weekday fallback |
| G3-T19 | 24h text without exceptions/age/service scope | UNKNOWN, not always open |
| G3-T20 | Qualified ALL_DAY plus maintenance | Closure wins expected override |
| G3-T21 | Closure and contrary live-open of same scope/time | CONFLICT unless explicit authoritative supersession |
| G3-T22 | Different products/times | No false conflict; evaluate requested scope |
| G3-T23 | Closure predicted end passes without reopening | No automatic positive; unresolved blocker |
| G3-T24 | Authorized reopening references closure and complete snapshot | Clear only affected closure; re-evaluate other evidence |
| G3-T25 | Heartbeat/sequence gap, HTTP success without complete state | UNKNOWN; no source revival |
| G3-T26 | Source date/time absent/future/invalid ordering | UNVERIFIED or time CONFLICT; no retrieval substitution |
| G3-T27 | Cache/refetch unchanged source_as_of | Age unchanged |
| G3-T28 | Earliest deadline just before / exactly at / after | Apply other gates / STALE / STALE |
| G3-T29 | Wallclock rollback, sleep, reboot/session reset | No validity extension or restored positive |
| G3-T30 | OPEN_NOW true, arrival after closing | Arrival NOT_SUPPORTED; no execution |
| G3-T31 | OPEN_NOW false, later opening with qualified future attestation | Arrival may independently pass; floor still blocks |
| G3-T32 | Point ETA only / unknown uncertainty bound | Arrival UNKNOWN |
| G3-T33 | Full bounded W inside schedule and forecast coverage | Arrival VERIFIED/true in synthetic policy only |
| G3-T34 | Latest service completion exactly at closing | Arrival NOT_SUPPORTED, no favorable rounding |
| G3-T35 | W overlaps break/closure/holiday | Universal-window support fails |
| G3-T36 | Missing access/queue/service upper bound | Arrival UNKNOWN, no zero default |
| G3-T37 | Current observation valid now but expires before arrival | NOW can pass; ARRIVAL cannot |
| G3-T38 | Increase ETA uncertainty/queue/service bound | Cannot improve support |
| G3-T39 | Negative/nonfinite/reversed/overflow duration or instant | Reject, no computed positive |
| G3-T40 | Route/origin/entrance/product revision changes | Invalidate arrival/bundle/consent |
| G3-T41 | Range/reachability revision changes | No old combined eligibility; G1 unchanged |
| G3-T42 | New request/cancel + late callback | Discard |
| G3-T43 | Auth/quota/network/unknown schema failure | Provider unavailable, not closed station |
| G3-T44 | Model/web/user text claims authorized or 24h | No authority promotion |
| G3-T45 | Synthetic approval provided to runtime evaluation | Reject; live registry remains empty |
| G3-T46 | Source rights revoked or old profile version | Invalidate dependent results |
| G3-T47 | Unknown/conflicting interval with all other gates positive | No positive broker record |
| G3-T48 | Fresh G3 fixture with empty G1 registry/disabled Opinet | Fuel recommendation/confirmation/navigation blocked |
| G3-T49 | Existing G2 42 cases, G1/Android/toilet regressions | Existing contracts preserved |
| G3-T50 | Secret/location/raw-error canaries in fake source failure | Sanitized diagnostics only |
| G3-T51 | Unsupported zone or ambiguous/nonexistent civil instant | Reject; approved explicit mapping only |
| G3-T52 | Untrusted caller sets authority/source kind | No trusted observation created |

## 13. OPEN gates and one minimum implementation slice

| Gate | Closure evidence |
|---|---|
| G3-S source/access | Real station/operator feed or qualified publishing method with authority, coverage, entitlement and wire evidence |
| G3-R rights/cost | Applicable derived-use/cache/display/join terms, quota and actual fees |
| G3-I binding | Qualified station/product/access/entrance identity and update lifecycle under G4 |
| G3-C calendar/schedule | Complete effective schedule/holiday/overnight/24h/exception semantics |
| G3-O operations | Pump/product current status, outage/closure/reopen and complete update coverage |
| G3-F freshness | Justified timestamp/clock/age/latency/expiry policies and gap recovery |
| G3-A arrival | Justified ETA uncertainty, departure/access/queue/service bounds and forward operational support horizon |
| Existing G1/G2/G4/G5/G7 | Remain OPEN as previously recorded; none closes through G3 design |

No public ready-to-use nationwide station operational feed was qualified in this investigation. This is an evidence gap, not a claim that none exists. Live positive operating availability remains blocked; source acquisition cannot be replaced by further synthetic PASS results.

Minimum Sol slice **FUEL-G3-A offline availability evaluator + non-model schema + synthetic matrix** in the existing Node backend. Suggested files: backend/src/providers/station-availability-contract.mjs, backend/test/station-availability-contract.test.mjs, shared/contracts/fuel-station-availability-evidence.schema.json. Reuse existing pure helpers where compatible; do not rework G2 or generic Android/toilet behavior.

Implement typed, already-decoded schedule/status/exception input validation, explicit-zone interval normalization, holiday completeness, conflict/closure lifecycle, separate NOW/ARRIVAL evaluation and revision/expiry checks. Inject clock, immutable source/profile registry, calendar and route/service bounds. Use synthetic approvals only in tests and an empty disabled live registry. No raw-web parser, feed client, routes, keys, Android wiring, new AWS or model schema change. Exercise existing node --test and regression CI. CURRENT_HANDOFF holds the sole active next task.

## 14. Verification boundary

Latest main matched supplied 9aec185. Requested documents read in order; repository tree, G2 core/non-model schema and CI workflow inspected, no AGENTS.md present. Existing CI run 35574456315 SUCCESS at 0e04e2ec1879a2be2c0384ab6eaf2b96ec69d76e; differences to inspected main are documentation-only. Current path-filtered workflow will not run for this docs-only change. G3 tests above are PLANNED, not executed or physical PASS.

AWS Core read-only: account 068542298465, ap-northeast-2, existing asra-model-interpreter-dev stack UPDATE_COMPLETE, Lambda Active/Successful. Successful identity/stack/function metadata API calls only. No secret values/logs, model/provider invocation, infrastructure mutation or new resources.

## 15. FUEL-G3-A implementation verification

The authorized offline evaluator slice is implemented without live provider access.

Executable artifacts:
- `backend/src/providers/station-availability-contract.mjs`,
- `backend/test/station-availability-contract.test.mjs`,
- `shared/contracts/fuel-station-availability-evidence.schema.json`.

The live availability registry is hard-disabled/empty. Synthetic source/profile approval must be explicitly enabled by tests and never grants runtime authority.

Implemented contract behavior includes typed schedules, explicit civil-time intervals, holidays/exceptions, operational observations, closure/reopening/conflict lifecycle, independent OPEN_NOW/OPEN_AT_ARRIVAL, arrival/service-window bounds, freshness/expiry and station/service/entrance binding.

G3-T01..G3-T52 are executable. Final CI run `35577277958` passes 105 backend tests total with 0 failures, plus existing Android unit/build regressions.

Earlier run `35577200975` exposed three fixture-only historical-time mistakes (T11/T12/T15) where the synthetic schedule source timestamp was later than the synthetic evaluation instant. The fixtures were corrected; evaluator safety/freshness logic was not weakened.

This closes **FUEL-G3-A offline engineering only**. G3-S/R/I/C/O/F/A live gates remain OPEN. No actual operating source, nationwide coverage, current-open assertion or arrival guarantee is claimed.


## 16. G3-S source feasibility evidence update — 2026-09-21

See [G3-S source feasibility dossier](PHASE_5_FUEL_G3S_SOURCE_FEASIBILITY_EVIDENCE.md) for official-source matrix, temporal/rights evidence, inaccessible-page limits and exact blockers. **G3-S OPEN; qualified source NONE.** The reviewed public contracts do not establish the required complete operational source. This updates source research only; the frozen evaluator contract and G3-A PASS are unchanged.

MOIS licensing data's administrative business status must not become pump availability. Opinet MAINT_YN indicates a maintenance facility, not operational downtime. Expressway price/company data and brand/operator public finders are not qualified closure/reopen streams. No positive OPEN_NOW or OPEN_AT_ARRIVAL is established; G3-R/I/C/O/F/A remain OPEN.

The dossier includes an unsent source-owner enquiry. No vendor contact, provider account/key, live call, secret retrieval, scraping or implementation occurred. CURRENT_HANDOFF contains the sole next task; no provider is selected or activated.
