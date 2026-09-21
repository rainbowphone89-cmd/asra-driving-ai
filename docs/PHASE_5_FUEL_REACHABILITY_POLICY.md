# PHASE 5 — FUEL-G1 Reachability Policy & Freshness Contract v1


## D-045 active-trip applicability amendment

D-043's range-informed diagnostic is extended to the **primary active-trip fuel-stop flow** defined by [G6 D-045](PHASE_5_FUEL_DETOUR_CONTRACT.md), without changing true REACHABILITY semantics.

For an active trip, the relevant bounded DTE comparison is the qualified driving distance from the current origin to the selected fuel-station entrance (the pre-fuel prefix of the complete O→S→remaining-stops→D route), compared with the current confirmed USER_REPORTED DTE. Passing this screen means only **WITHIN_USER_REPORTED_DTE=true**. It does not prove arrival or justify a reachability guarantee.

The earlier D-043 rule that active-trip requests cannot use the range-informed fallback is superseded for this primary waypoint-preserving flow. Active-trip use is allowed only when G6 proves the current-trip snapshot, original destination/remaining-stop preservation, comparison context, station ingress/egress, via-route continuity and execution binding required by the named active-trip contract.

No new B/C/U/Q value is introduced. G1-B..G remain OPEN. Explicit questions asking whether the car can definitely reach the station still require full affirmative G1 evidence and otherwise remain UNKNOWN.

Ordinary driver speech need not include a technical reachability disclaimer every time. The user-facing contract is to avoid false guarantees and, when useful, anchor the proposal to factual route/DTE information. Internal evidence remains UNKNOWN/UNVERIFIED even when the conversational UX simply says "가까운 주유소가 있어" or gives the current road distance.


## D-043 — bounded ordinary range-informed fallback; G1-B..G remain OPEN

**Architecture decision: full VERIFIED REACHABILITY remains unavailable without G1-B..G, but those numeric calibration gates are not a universal blocker to a narrowly scoped ordinary navigation fallback.**

MASTER Phase 5 requires user-provided remaining range to inform fuel-station navigation; it does not require ASRA to claim a manufacturer-grade guarantee that the vehicle will reach the station. Kia's official DTE semantics describe the displayed value as an estimate that can differ from actual driving distance and vary with driving/vehicle conditions. Therefore this fallback never promotes the raw display to VERIFIED REACHABILITY and never invents B/C/U/Q values.

For a future certified **ordinary, non-urgent, standalone fuel-destination** branch only:

1. Keep the existing G1 evaluator and `SUPPORTED_BY_ESTIMATE` semantics unchanged for affirmative reachability claims.
2. Allow `REACHABILITY = UNKNOWN/UNVERIFIED` to be **non-blocking only for proposal/navigation applicability**, not for a statement that a station is reachable.
3. Require a current-request, explicitly confirmed `USER_REPORTED` numeric DTE from the already-supported G1-A display scope. Recalled/old readings, `---`, low-fuel/warning/abnormal-recognition states, unsupported scope, contradictory input or report edits do not qualify.
4. Require qualified REAL_PLACE, requested-fuel FEATURE_MATCH, station identity/entrance and a fresh directed driving route/distance under the applicable G4/G7/G8 boundaries. Route distance must be positive and finite.
5. Compute only the diagnostic `WITHIN_USER_REPORTED_DTE = route_distance_m <= reported_dte_m`. This is an **eligibility screen**, not reachability evidence. A candidate outside the raw display estimate is excluded from this fallback but is not labelled physically unreachable.
6. Among otherwise-qualified fallback candidates inside the raw display estimate, use the shortest driving ETA/distance objective. Do not create a reachability score or trade extra distance for price. Price may be displayed only when independently qualified; cheapest/price-ceiling requests keep their existing stricter branch.
7. D-041 operating-availability policy remains independent. UNKNOWN opening status needs its own disclosure; qualified closure/conflict vetoes still apply.
8. Before local confirmation, disclose both facts clearly: the dashboard range is an estimate and **ASRA has not verified actual reachability**; state the reported DTE and current road-route distance without saying "갈 수 있다", "안전하다", "충분하다" or equivalent.
9. Confirmation is generation/revision-bound. New request, input edit, route/identity change, warning/urgency, restart/cancel, or relevant policy/backend revision invalidates the proposal/disclosure/consent.
10. If the user explicitly asks for an affirmative reachability judgment ("이 연료로 갈 수 있어?", equivalent validated requirement), the fallback is not applicable: full G1 evidence is still required and the answer remains UNKNOWN until G1-B..G close.
11. Active-trip detour, urgent/low-fuel-warning, unsupported/nonnumeric DTE, price-constrained/cheapest/ceiling, or any branch that assumes successful refuelling does not inherit this exception.
12. A future VERIFIED `NOT_SUPPORTED_BY_ESTIMATE` or G1 conflict always excludes the candidate; the fallback never overrides stronger qualified negative evidence.

No arbitrary percentage/km safety buffer is introduced. The raw DTE comparison is deliberately one-sided: it can reject candidates that lie outside the user's own current estimate, but it cannot prove candidates inside it are reachable.

This decision does **not** close G1-B/C/D/E/F/G. They remain OPEN for any affirmative reachability claim and for a future calibrated `SUPPORTED_BY_ESTIMATE` profile. The approved live registry remains EMPTY and the 58-live-gate inventory is unchanged. Existing Android v0.5.11 keeps its strict safe-block behavior until a separately versioned/tested policy implementation is certified under G8.

### D-043 next offline implementation slice

**GPT-5.6 Sol Medium — pure offline range-fallback applicability/disclosure core + contract tests only.** Consume typed local report/route/requirement facts; emit proposal-eligibility, exclusion and disclosure/consent decisions with `execution_authorized=false`. Do not modify the existing calibrated G1 evaluator, Android broker, model schema 1.3, endpoint, AWS template or live registry.

Planned cases must include:
- ordinary same-request confirmed DTE + route inside raw DTE + G1 UNKNOWN → diagnostic proposal only, reachability disclosure required;
- route distance greater than raw DTE → exclude fallback, no "unreachable" claim;
- exact equality → may pass the raw-estimate screen but still UNKNOWN reachability;
- explicit reachability requirement → block fallback;
- `---`/warning/urgent/unsupported/recalled input → block fallback;
- report edit/new request/restart/cancel/route or identity revision change → invalidate prior disclosure/consent;
- known VERIFIED NOT_SUPPORTED or G1 conflict → exclude;
- active trip / cheapest / ceiling / price-constrained → no ordinary exception;
- D-041 opening UNKNOWN → both disclosures compose without turning either UNKNOWN into VERIFIED;
- missing/failed disclosure, early/mismatched confirmation, unknown policy/client version → block;
- all-default runtime stays disabled and every result remains `execution_authorized=false`.


## Current G1-B official-manual reading result — D-042

**G1-B OPEN: no sufficient applicable OEM numeric overestimate bound obtained.** §16 records newly readable official YP 2018/2019 DTE originals, page-specific non-B numbers and the remaining cover/edition limitation. §15's earlier inaccessible-body finding is historical; its independent-reference calibration proposal remains unexecuted. G1-A remains CLOSED; B..G OPEN; live registry EMPTY. D-041 offline core/461-test PASS preserved; no runtime change.

## D-043 offline range-fallback core implementation verification — 2026-09-22

Implemented:
- `backend/src/providers/range-fallback-applicability.mjs`
- `backend/test/range-fallback-applicability.test.mjs`
- `shared/contracts/fuel-range-fallback-applicability.schema.json`

The offline core implements only the D-043 applicability/disclosure decision. It keeps true REACHABILITY UNKNOWN unless the existing calibrated G1 evaluator independently verifies it. It accepts only current-request confirmed USER_REPORTED numeric DTE, requires verified station/fuel/identity/route facts, applies the raw `route_distance <= reported_DTE` screen without a safety-margin claim, excludes stronger G1 negative/conflict evidence, blocks explicit reachability/urgent/warning/active-trip/price-constrained branches, and binds disclosure/confirmation to revisions/generation. Every output remains `execution_authorized=false`.

GitHub Actions run `35623630208`: **SUCCESS**.
- backend Node tests: **479 PASS / 0 FAIL**
- Android unit regressions: PASS
- Android debug build/upload: PASS

This closes the **D-043 offline engineering slice only**. It does not close G1-B..G or populate the live reachability registry. No Android runtime wiring, AWS/provider endpoint, live registry activation or physical fuel navigation occurred.

## D-041 applicability clarification — no numerical policy change

[G3 §17](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md) allows optional/unknown operating evidence only for a future certified ordinary non-urgent standalone station-destination branch. The older universal opening-floor sentence below remains applicable to existing code/strict branches and historical tests. REACHABILITY is still mandatory and cannot be replaced by disclosure or consent.

G1 reserve/support-domain approval must explicitly cover a journey with no assumption of successful refuelling at the target; a profile approved under a replenishment assumption is inapplicable. No return/alternative-station guarantee or new numerical allowance is introduced. G1-A stays narrowly CLOSED, B..G OPEN, registry EMPTY, actual REACHABILITY UNKNOWN/UNVERIFIED. Existing equations/calibration/TTL and test PASS are untouched.

## Continuity note — FUEL-G2 design, 2026-09-21

FUEL-02 v0.5.11 CLOSED PASS in sections 13–14 is preserved. [Opinet source design](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md) is now frozen without implementation. It does not approve any G1 numeric parameter or add a runtime profile: registry EMPTY, actual REACHABILITY UNKNOWN/UNVERIFIED. Price/identity success cannot bypass G1. Earlier prospective FUEL-02 task and pending-test language below are historical; CURRENT_HANDOFF alone defines the next task.


Date: 2026-09-21
Inspected main: 559acb9e20466493b54c3c5daaacf379981a1056
Status: **DESIGN FROZEN / FUEL-02 CLOSED PASS / NUMERIC POLICY UNAPPROVED / LIVE GATE OPEN**
Role: Astra Medium architecture, subsequent Sol Medium implementation per execution plan. This is not runtime model attestation.

## 1. Scope and decision

### G1-A physical scope closure — 2026-09-21

[G1-A evidence dossier](PHASE_5_FUEL_G1A_VEHICLE_SCOPE_EVIDENCE.md) closes vehicle/display/support-domain matching only for the specific physical Kia The New Carnival YP 2.2 diesel test vehicle and its observed numeric km remaining-driving-distance display. The report remains USER_REPORTED and sensor-unverified.

No B/C/U/Q number, reserve, TTL, warning threshold or calibration is approved. Runtime approved registry remains EMPTY and actual REACHABILITY remains UNKNOWN/UNVERIFIED. G1-B..G remain OPEN.


This specializes sections 4–5 and 8 of [FUEL architecture](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md). Preserve generic RESOLVE_SCENARIO, local Evidence Broker, mandatory evidence floor, toilet CLOSED PASS and FUEL-01 v0.5.10 CLOSED PASS. No Android/backend/schema implementation, provider integration, recommendation, navigation or AWS deployment occurs here.

Freeze deterministic interfaces, unknown handling, dependency invalidation and test expectations. Do NOT freeze unsupported numerical parameters. The approved live policy registry is EMPTY. Therefore actual USER_REPORTED input can verify the report but cannot currently produce VERIFIED REACHABILITY. A synthetic test policy must never enter the runtime registry.

## 2. Current capability and semantics

At inspected main, FuelInputEvidence.kt supports positive finite km/m values, typed fuel, revision-bound readback and USER_REPORTED provenance. RANGE_INPUT verifies that the user confirmed those fields; vehicle_sensor_verified remains false. It does not prove dashboard transcription accuracy, physical remaining fuel, or eventual arrival.

The existing observedAtEpochMillis is input staging time, not a measured dashboard observation time. The gate uses confirmation time for the report evidence. expiresAtEpochMillis=null currently makes isCurrent return true. This is acceptable only within the already non-executing FUEL-01 boundary; it is NOT evidence of freshness for FUEL-02. Existing positive report facts are preserved, but cannot bootstrap a fresh reachability input.

DeviceLocationController obtains a one-shot location and removes updates after delivery. Its cached-fix age and request timeout are location UX settings, not fuel TTLs. There is no continuous motion/engine/consumption evidence. No approved OEM/vehicle profile or calibrated bound exists in this repository.

Supported interpretation for a future matched policy: a user's transcription of the vehicle dashboard's remaining driving distance for the stated energy scope at a bounded observation time. Keep original value/unit, normalized meters and fuel product. km/m are distance units, not measurement accuracy.

Reject trip odometer, distance to destination, subjective guesses, liters/percent converted using guessed economy, and unknown display meaning. A fuel product selection alone does not establish vehicle compatibility or fuel-only range. EV-only, combined fuel/battery and hybrid displays require an explicitly matching profile; never assume fuel-only. Unknown vehicle/display/domain blocks evaluation. MASTER does not require automatic telemetry or add OBD to V1.

## 3. Evidence-backed policy profile

A locally allow-listed, immutable policy version must contain:

| Field | Required evidence / rule |
|---|---|
| Scope | OEM, model/year/variant, powertrain, relevant software/display semantics, fuel/energy scope and supported operating domain; unknown scope is not a match |
| Provenance | Source documents, calibration protocol/dataset version, assessor, approval date, validity/revocation and limitations |
| Source error model | Nonnegative source_overestimate_bound in meters with coverage/domain and independent reference definition |
| Depletion model | Nonnegative upper bound on since-report loss of supported range, including stationary engine/accessory consumption where applicable |
| Route error model | Nonnegative route_uncertainty_allowance for supported route provider/version, access and origin uncertainty |
| Reserve | Approved reserve-distance rule and documented operational objective; not an error substitute |
| Time policy | Maximum observation age, readback delay, route/location ages, continuity requirements and clock mapping uncertainty |
| Applicability | Required context fields, warning exclusions and how each field is evidenced; no extrapolation or nearest-profile fallback |
| Statistical limits | Prespecified coverage/confidence/risk criteria and validation result; none is currently approved |

Bounds may be conservative functions of evidenced context rather than constants. Every selected function must have a finite, justified result. Absent, unapproved, expired, revoked, unmatched or out-of-domain policy yields UNKNOWN. A public owner manual is not automatically a numeric calibration certificate.

## 4. Four separate quantities

### source_overestimate_bound (B)

B bounds how much the reported dashboard range may exceed the independently justified usable-range reference at observation, within the profile's future operating domain. The profile defines the reference endpoint (including OEM warning/usable-energy semantics), display rounding, supported transcription protocol and relevant route/traffic/load/climate conditions. Do not assume a dashboard zero represents a physical empty tank.

Readback reduces transcription mistakes but cannot bound an arbitrary false report. The result remains expressly conditional on the report being truthful and within protocol. Contradictory reports, display ambiguity or known implausibility fail closed. Do not label the source sensor-verified.

No universal percentage or distance is approved. Unknown B is not zero, nor may a user reserve replace B. Model confidence and two successive dashboard estimates cannot establish B.

### since-report consumption equivalent (C)

C is an upper bound, in the same supported-distance basis, on depletion from the earliest possible observation through evaluation. Include waiting/idling and other energy use; zero GPS displacement does not prove zero consumption. Never subtract straight-line displacement or the drop between two DTE displays as if it were measured depletion.

Selected first-slice strategy: invalidate on vehicle movement or loss of qualified continuity; do not implement a moving-vehicle consumption estimator. Even a qualified stationary interval needs an approved time/engine-state depletion bound. Engine state unknown cannot imply engine off. If no such bound covers the whole interval, C is unknown.

A fresh actual dashboard observation followed by new readback creates a new report revision. Reconfirming an old value or receiving a route response does not refresh observation time.

### route_uncertainty_allowance (U)

U covers supported underestimation of road distance to the actual station entrance, including qualified origin/access uncertainty. Use a successful authoritative driving route with route ID/context, origin, resolved station/entrance, fuel compatibility, request/result time, distance, ETA and constraints. Straight-line radius and a successful route response alone do not establish U.

Unresolved identity, entrance/access direction, failed route, changed origin or incompatible road constraints invalidate the route; do not hide these behind a larger allowance. Future driving consumption variability must be covered by the source/reference domain, not silently converted from ETA to meters. Document component coverage to avoid omissions or double counting.

### reserve_distance (Q)

Q is a separate operational reserve after the trip under the same distance basis. Its minimum needs applicable OEM guidance plus an explicit, reviewed reserve objective and scoped energy-to-distance evidence where conversion is needed. Neither low-fuel lamp behavior nor a generic owner-manual warning supplies a universal km reserve.

User preference may increase an approved minimum, never reduce or replace it. Missing Q does not mean zero. Known low-fuel warnings or conditions excluded by the profile prevent a positive result; this contract does not advise driving through a warning based on the app.

## 5. Computation and three states

With all prerequisites in section 8 valid at one evaluation instant:

```text
R_lower = max(0, reported_range_m - B_m - C_m)
D_required = driving_distance_to_station_m + U_m + Q_m
slack_m = R_lower - D_required
```

Use checked arithmetic and explicit units. Report range and driving distance must be positive finite values; bounds finite/nonnegative and justified even if zero. Round lower available range down and required distances/allowances up at declared precision. Reject overflow, NaN, Infinity, unit ambiguity and negative bounds; no epsilon that turns a deficit into support. Equality after conservative rounding satisfies the inequality, because reserve is already included.

| State | Meaning | Broker status / satisfied |
|---|---|---|
| UNKNOWN | Missing, unqualified, invalidated or conflicting prerequisite; arithmetic conclusion unavailable | UNVERIFIED / null; STALE / null for expired evidence; CONFLICT / null for contradictory evidence |
| NOT_SUPPORTED_BY_ESTIMATE | Complete valid evidence, R_lower < D_required | VERIFIED / false |
| SUPPORTED_BY_ESTIMATE | Complete valid evidence, R_lower >= D_required | VERIFIED / true |

VERIFIED verifies the scoped deterministic predicate, not guaranteed arrival or physical sensor truth. NOT_SUPPORTED means this estimate does not support the trip, not proof that reaching it is physically impossible. UNKNOWN dominates numerical comparison: incomplete evidence must not produce VERIFIED false either. Retain all reason codes; for a single diagnostic status use CONFLICT before STALE before UNVERIFIED.

Display conditional source/age and separate available/required/bounds; never “guaranteed reachable.” Price and detour cannot improve reachability or be folded into its score. Opening/price are separately gated facts.

## 6. Freshness contract

Separate immutable report acknowledgment from current usability. RANGE_INPUT may remain VERIFIED as a historical USER_REPORTED fact; the reachability evaluator additionally requires report_freshness=FRESH and usable_for_reachability=true. A report's VERIFIED status alone never satisfies REACHABILITY.

Future local record requirements (design fields, not a wire-schema change):

- report revision, request/session ID, original value/unit/fuel/energy semantics and profile scope;
- observation earliest/latest monotonic time from a defined capture protocol; staging and confirmation times separately; uncertainty and provenance of observation time;
- elapsed-time clock session, policy version, location/route/context generations and dependency evidence IDs;
- computed validity deadline, invalidation generation/reasons and evaluated time.

Capture protocol proposal: begin a new local read operation while safely parked; user reads the current display and confirms that it was observed within that operation. The operation start is the conservative earliest observation. The report remains user asserted, not independently observed. Old recalled readings or uncertain observation intervals cannot be made fresh using button time. Protocol suitability and maximum reading delay require calibration approval.

Use injected elapsedRealtime-based time, including sleep, in the same boot/process session. UTC is audit metadata only, not a clock that can extend TTL. Android documents elapsedRealtime as monotonic and inclusive of sleep; uptimeMillis excludes sleep. [Official SystemClock](https://developer.android.com/reference/android/os/SystemClock).

At evaluation, age_upper = now - observation_earliest. Require ordered nonfuture observation/staging/confirmation times and covered capture delay. Clock/session mismatch, backward/negative intervals or unbounded time uncertainty blocks. Process restart/reboot invalidates live eligibility; no persistence resurrection.

The validity deadline is the earliest of approved report-age, readback, route, location, policy-validity and depletion-domain deadlines, mapped conservatively into the local clock. Policy UTC validity needs a trusted bounded clock mapping; unknown mapping cannot authorize. Expired means now >= deadline. Missing deadline or missing policy means freshness UNKNOWN, never indefinitely fresh. Every evaluation recomputes time-dependent C and slack; passing a TTL does not itself prove reachability. Timers are UI aids; evaluate again on each safety decision.

No numerical TTL, sample interval, motion threshold or reserve is approved here. A shorter TTL cannot compensate for an unknown source bound.

## 7. Invalidation and dependency contract

| Event | Report acknowledgment | Current eligibility / dependent results |
|---|---|---|
| Range/unit/fuel/energy/profile edit, including invalid edit | Old immutable audit fact may remain; active confirmation cleared | Increment revision; clear reachability, ranking and pending consent |
| New actual reading | Requires new readback | New revision/time; no reuse of prior route result without full rebinding/revalidation |
| Time advances | Historical fact retained | Recompute C/age; expire at deadline; no policy means UNKNOWN immediately |
| Vehicle moves | Historical fact retained | Invalidate eligibility and all route-derived results; require fresh report/context |
| Motion continuity unknown, location permission loss, missing monitoring, background/session interruption | Historical fact retained | UNKNOWN; never interpret no callbacks as stationary |
| Process death/reboot/reset/cancel/new request | No automatic active restoration | Clear active eligibility and consent; reject late asynchronous callbacks |
| Route/origin/entrance/candidate/constraints change | Report can remain confirmed if independently still eligible | Invalidate route-derived reachability/detour/ranking/consent; fetch and bind new evidence |
| Refuel, vehicle change, display reset, fuel warning, unsupported operating condition | Earlier fact remains historical | Invalidate profile applicability/report eligibility; re-observation cannot bypass unsupported domain |
| Policy revoked/changed or evidence conflict | Historical fact retained | Invalidate all dependent results; no fallback to previous positive result |

Motion qualification has states MOVED, CONTINUITY_UNKNOWN and QUALIFIED_STATIONARY. The last requires an approved observation protocol covering the interval; current one-shot GPS cannot emit it. Do not invent a movement threshold. Uncertain new fixes require requalification; safe rejection is allowed. GPS accuracy is a statistical estimate (Android specifies the horizontal radius at 68% confidence), not a hard bound or proof of stationary engine state. [Official Location](https://developer.android.com/reference/android/location/Location).

Any dependency invalidation increments a context generation. Async results commit only against matching request/report/policy/context generations. Future execution must revalidate atomically against those generations and current time immediately before dispatch; changed evidence requires new explicit local confirmation. This does not enable FUEL navigation now.

## 8. Exact VERIFIED preconditions and fail-closed floor

All of these are conjunctive, with no model/user-confirmation override:

1. Typed valid report, correct revision readback, supported display/energy semantics and bounded observation interval.
2. Exact approved policy match, unrevoked and valid; required operating-domain context evidenced.
3. Fresh observation/location/route and qualified continuity through evaluation; C covers the complete elapsed interval.
4. B, C, U and Q individually evidenced, applicable, finite and conservative; calibration approval and limitations attached.
5. Resolved real station and correct fuel compatibility/entrance; successful directed driving route from current qualified origin, same context and constraints.
6. No warning/domain exclusion, contradiction, missing dependency, stale generation or invalid arithmetic.
7. Deterministic calculation and result stored with predicate version, dependency references, each component, slack, evaluated time and deadline.

Even SUPPORTED_BY_ESTIMATE does not authorize execution. Retain REAL_PLACE, FEATURE_MATCH, RANGE_INPUT, OPEN_NOW, OPEN_AT_ARRIVAL, DRIVING_ETA and REACHABILITY floor, plus applicable price/detour requirements. Broker positives require satisfied == true. Missing/stale price cannot yield price-optimal claims. Explicit local confirmation remains mandatory after all gates; models only propose actions.

Current runtime has no approved policy and incomplete station/route evidence: REACHABILITY stays UNVERIFIED, confirmation=NOT_ALLOWED, execution=BLOCKED_SCENARIO_EVIDENCE.

## 9. Sol unit / contract test matrix (PLANNED, not executed)

Inject clock, policy registry and evidence providers. Numerical fixtures are synthetic test data only; never production defaults or calibration evidence. No new live provider is needed.

| ID | Fixture / event | Required result |
|---|---|---|
| G1-T01 | Confirmed FUEL-01 report, empty policy registry | RANGE_INPUT report fact preserved; UNKNOWN/UNVERIFIED; execution blocked |
| G1-T02 | Missing/unknown unit, liters, percent, trip-distance semantics | Reject eligibility; no conversion guesses |
| G1-T03 | km and equivalent m, supported synthetic profile | Same conservative result; original unit preserved |
| G1-T04 | Unknown fuel/combined energy/profile mismatch | UNKNOWN, no nearest-profile fallback |
| G1-T05 | Unconfirmed or wrong revision; invalid edit after confirmation | No eligible report; old async result rejected |
| G1-T06 | Each B/C/U/Q absent in turn, including null | UNKNOWN; no zero default |
| G1-T07 | Negative/nonfinite component or arithmetic overflow | UNKNOWN invalid arithmetic |
| G1-T08 | Complete synthetic evidence, exact rounded equality | SUPPORTED_BY_ESTIMATE, VERIFIED/true |
| G1-T09 | Complete evidence, one precision unit below threshold | NOT_SUPPORTED_BY_ESTIMATE, VERIFIED/false |
| G1-T10 | Apparent surplus/deficit but any prerequisite missing | UNKNOWN, never VERIFIED either way |
| G1-T11 | Increase B/C/U/Q or route distance | Cannot improve support/slack |
| G1-T12 | Decrease report range; normalize/round fractional units | Cannot improve support; conservative rounding |
| G1-T13 | Observation unknown; only stage/confirm time available | Freshness UNKNOWN |
| G1-T14 | Old observation reconfirmed or retried | Age not reset |
| G1-T15 | Missing TTL/deadline/policy | Freshness UNKNOWN, no infinite current state |
| G1-T16 | Just before / exactly at / after earliest deadline | Fresh subject to other evidence / STALE / STALE |
| G1-T17 | Sleep, wallclock rollback/forward | Elapsed age advances; no TTL extension |
| G1-T18 | Reboot/process session change; future or reversed times | Invalid eligibility, no restored positive |
| G1-T19 | Time passes inside TTL but C increases enough | Recompute; support may become NOT_SUPPORTED |
| G1-T20 | Same GPS position with unknown engine/continuity | UNKNOWN; C not zero |
| G1-T21 | Motion, lost updates, background, permission denial | Invalidate eligibility and pending consent |
| G1-T22 | Cached one-shot fix / accuracy radius | Cannot qualify stationary interval |
| G1-T23 | Station/entrance/origin/route/constraints changed | Old reachability/detour/consent unusable |
| G1-T24 | Late route response following edit/reset/new request | Generation mismatch discarded |
| G1-T25 | Policy expired/revoked/outside temperature/load domain | UNKNOWN, no fallback |
| G1-T26 | Refuel/display reset/low-fuel warning | Invalidate; no favorable automatic correction |
| G1-T27 | User reserve below approved minimum / above minimum | Cannot lower minimum / increased required distance |
| G1-T28 | Straight-line distance, failed route, unresolved entrance | UNKNOWN even when numerically near |
| G1-T29 | Synthetic support with missing opening or price when required | Mandatory broker gate still blocks; no optimal-price claim |
| G1-T30 | Model claims reachability or omits required evidence | Mandatory local floor unchanged |
| G1-T31 | VERIFIED with satisfied=null; stale/conflicting positive | Cannot satisfy broker requirement |
| G1-T32 | Clock/policy mapping uncertainty and multiple deadlines | Unknown mapping blocks; earliest conservative deadline wins |
| G1-T33 | Evidence changes after confirmation before dispatch | Consent invalidated; no execution |
| G1-T34 | Existing toilet fixtures and FUEL-01 physical contract | Preserve behavior; do not reinterpret CLOSED PASS |
| G1-T35 | Synthetic test policy packaging | Runtime registry remains empty; test fixture cannot authorize live UI |
| G1-T36 | Price/detour altered with reachability inputs fixed | Reachability result unchanged |

## 10. Calibration evidence plan

Historical pre-G1-A design context: no matched vehicle material or empirical calibration had been supplied. G1-A is now narrowly CLOSED; empirical numerical calibration remains absent. Current G1-B findings and primary references are in §15; the unrelated example below is not numerical closure evidence. An illustrative Mazda manual describes DTE as approximate, dependent on fuel-economy information, and says low-fuel warnings take precedence over an apparently sufficient display. This supports treating DTE as conditional; it gives ASRA no transferable numeric margin. [Official 2020 CX-30 manual, Distance-to-empty](https://www.mazdausa.com/static/manuals/2020/cx-30/contents/05020810.html).

| Evidence needed | Collection / acceptance requirement |
|---|---|
| Actual supported scope | Identify model/year/powertrain/display semantics and applicable OEM manual without needing VIN in GitHub. Explicitly establish fuel-only versus combined energy and warning/reference endpoint |
| Source overestimate | OEM validated error specification or qualified controlled calibration against independent usable-energy lower and future-consumption upper references, with measurement uncertainty and operating-domain coverage |
| Elapsed depletion | Qualified measurements of relevant stationary modes, engine/accessory status and time uncertainty; no GPS-distance proxy. Moving depletion remains outside first slice |
| Route allowance | Compare provider road distance/access against independently validated drivable route measurements, same entrance/direction/constraints; cover errors and reject unrouteable cases |
| Reserve | Document applicable OEM restrictions, operational reserve objective, conversion evidence and independent review; user preference alone cannot approve minimum |
| Freshness and continuity | Measure capture/readback delays, observation uncertainty, lifecycle/location gaps and depletion sensitivity. Derive domain-limited deadlines from these data and the error budget |
| Release approval | Prespecified acceptable risk, confidence/coverage and justified sample size; independent holdout results, exclusion rules, versioned approval and revocation triggers |

Ordinary safe trips can collect paired parked dashboard readings, elapsed time, odometer change, operating-condition bands and route-distance deviation. They can expose errors and inform protocol feasibility, but a dashboard delta is not actual consumed fuel and a short trip cannot prove remaining full range. Refueling receipts/average economy alone are not instantaneous usable-energy ground truth. Never treat the largest observed error as a guaranteed future bound.

Do not ask users to run a tank empty or drive into a warning. Any necessary controlled measurements belong to a separately scoped qualified test setting or OEM data acquisition, with protocol, permissions and costs reviewed first. No on-road phone manipulation; observations while parked or by an authorized passenger. No OBD feature is added to ASRA V1 by this plan.

Minimize records: pseudonymous profile/session IDs, units, bounded times, condition categories, approved aggregate distance/error measurements, method/version and assessor. Keep exact trails, addresses, VIN, raw audio, secrets and private raw datasets out of GitHub and model inputs. Public docs hold only redacted aggregate evidence and provenance; any retained private calibration data needs explicit consent/access/retention terms. No collection or paid instrumentation occurs in this Work.

## 11. Unresolved gates and bounded implementation

| Gate | Status / closure evidence |
|---|---|
| G1-A supported vehicle/display/domain | **CLOSED — narrow physical test-vehicle scope only**. See [G1-A vehicle scope evidence](PHASE_5_FUEL_G1A_VEHICLE_SCOPE_EVIDENCE.md). No numeric policy or cross-vehicle generalization. |
| G1-B source bound | OPEN: no approved independent numeric source-error basis |
| G1-C elapsed depletion/continuity | OPEN: no calibrated stationary depletion or qualified monitoring protocol |
| G1-D route uncertainty | OPEN: no calibrated provider/access bound |
| G1-E reserve | OPEN: no approved scoped minimum/objective/conversion |
| G1-F freshness | OPEN: no justified numerical ages/readback/clock-error/continuity limits |
| G1-G statistical/operational approval | OPEN: no approved risk/coverage/sample-size/holdout package |

All must close for the relevant live profile before positive conditional reachability. If usable evidence cannot be obtained within V1 scope, keep that profile unsupported. These gates do not reopen the closed toilet/FUEL-01 work. Existing FUEL-G2–G8 provider/price/privacy/version gates remain unchanged.

The next implementable slice is the fail-closed local evaluator and freshness/invalidation contract with an empty approved registry and synthetic tests only. It may prepare interfaces without enabling a live positive profile, recommendation or fuel navigation. The single active NEXT EXACT TASK is maintained in [CURRENT_HANDOFF](ASRA_CURRENT_HANDOFF.md).

## 12. Verification boundary

This is a design review, not calibration, new CI execution or a physical FUEL-02 PASS. Existing code CI run 35563700306 succeeded at a3d24f2ba0272bcd7e85913cb20f154c93f4e6c8; comparison to inspected main shows documentation-only differences. Current workflow excludes docs-only changes. AWS Core metadata check found the existing Seoul DEV stack UPDATE_COMPLETE and Lambda Active/Successful. No AWS mutation, model invocation, log/secret-value retrieval or new resources.

## 13. FUEL-02 implementation verification

Android v0.5.11 implements the non-executing evaluator/freshness/invalidation slice authorized by this contract.

Runtime:
- approved policy registry is EMPTY,
- no live vehicle/profile numeric policy exists,
- actual USER_REPORTED input cannot yield positive REACHABILITY,
- no recommendation/navigation authority is added.

Tests:
- the full G1-T01..G1-T36 synthetic matrix is implemented,
- one initial T19 fixture error was corrected so both evaluation instants are temporally valid and the synthetic depletion actually crosses the support boundary,
- no evaluator rule was relaxed to make the test pass,
- final GitHub Actions run `35570681032` PASS.

Packaging:
- Android v0.5.11 / versionCode 40,
- artifact `ASRA-debug-v0.5.11`,
- SHA-256 `c8a8514eca7983abea1bb571e8030e9c8867ba311406711202358cff01ef2571`.

Physical safe-block verification remains pending. Numeric gates G1-A..G1-G remain OPEN and unchanged.

## 14. FUEL-02 physical empty-policy verification

Android v0.5.11 physically verifies the intended fail-closed runtime boundary.

Observed:
- runtime registry EMPTY,
- confirmed USER_REPORTED 80 km / diesel input remains sensor-unverified,
- REACHABILITY = UNKNOWN / UNVERIFIED / satisfied=null,
- reason = APPROVED_POLICY_REGISTRY_EMPTY,
- continuity remains unknown,
- RANGE_INPUT is the only verified fuel evidence,
- REAL_PLACE / OPEN_NOW / FEATURE_MATCH / DRIVING_ETA / OPEN_AT_ARRIVAL / REACHABILITY remain missing,
- confirmation NOT_ALLOWED,
- execution BLOCKED_SCENARIO_EVIDENCE,
- no station recommendation or navigation.

Therefore FUEL-02 is CLOSED PASS. This does not close G1-A..G1-G; no live numeric profile exists.

The next project slice moves to FUEL-G2 source-contract design. It may define Opinet/provider semantics but must not use price data as opening-hours evidence or enable execution before the remaining gates are satisfied.

## 15. G1-B source-overestimate feasibility decision — D-042

Date: 2026-09-21. Inspected main: `5741d82b9684424db3eae495ef4600914a482f4f`.
**Verdict B: NO SUFFICIENT AUTHORITATIVE NUMERIC BOUND FOUND. G1-B OPEN.**
No numerical B, calibration dataset or profile is approved. This is an evidence-access/qualification finding, not proof that no internal Kia specification exists.

### 15.1 Frozen subject and exact unanswered question

Keep G1-A CLOSED for the same physical Kia The New Carnival YP 2.2 diesel instance, supplied `YP9ABF-T-9`, supplied 2019 type/model label and 2018 year descriptor. Do not resolve that pair by guessing a different model year. The numeric km fuel-pump-linked display remains USER_REPORTED, vehicle_sensor_verified=false.

Required B is a one-sided upper allowance for the difference between the truthful report at observation and an independently justified usable remaining-distance reference within a declared future operating domain. It is not display resolution, tank capacity, average fuel economy, a dashboard-to-dashboard difference or an unrestricted real-world guarantee.

No applicable OEM number with all of vehicle/display applicability, reference endpoint, units, operating envelope, one-sided meaning and validation coverage was established. An OEM two-sided engineering limit could only support its positive side if its exact measurand/reference/domain truly match; a mean error, RMS, confidence interval of the mean, typical accuracy or unrelated percentage cannot be upgraded to that claim.

### 15.2 Primary-source evidence and access ledger

Public document retrieval only; no authenticated service access, account/key, vendor enquiry or vehicle test. Reviewed 2026-09-21.

| Primary source / exact locator | Result in this review | What it supports / does not support |
|---|---|---|
| [Kia Korea customer support](https://www.kia.com/kr/customer-service/center/default), “사용 설명서 다운로드” | Official page inspected; links to official manual portal | Establishes the legitimate owner-manual access route, no DTE accuracy specification |
| [Official manual portal](https://ownersmanual.kia.com/) | No usable manual body exposed to this research tool | Access limitation, not proof that the manual lacks a bound |
| Previously recorded 2018 locator: [9a63d340… / OM_FULL](https://ownersmanual.kia.com/docview/download/pdf/9a63d340-e198-4b62-ae51-daeac839776e/OM_FULL) | Tool reports inaccessible; PDF body not inspected | Retain as an inherited lead, not a newly verified edition/page or numeric source |
| Previously recorded 2019 locator: [38580ed0… / OM_FULL](https://ownersmanual.kia.com/docview/download/pdf/38580ed0-49b3-47b6-88e1-165feb7947e1/OM_FULL) | Tool reports inaccessible; PDF body not inspected | Same limit; no page-specific values imported |
| G1-A's [prior Kia webhelp semantics locator](https://ownersmanual.kia.com/docview/webhelp/doc/d01577c9-7b0c-4916-ab44-2c4522c54b90/topics/chapter3_14_8.html) | Returned 404 in this review | Historical G1-A record preserved; not claimed freshly reverified |
| [Kia Global Service Way](https://gsw.kia.com/kmc/login.tiles) | Official login/OTP screen; no technical body obtained | Publicly readable service specification not established; no sign-in, application or access-control bypass attempted |
| [Kia Australia manual selector](https://www.kia.com/au/owners/manual.html) | Official model/year/engine selector inspected; rendered content left template placeholders, no selected YP manual | No Australian/Korean equivalence or usable numeric bound established; no VIN supplied |
| [Kia MQ4A 2026 US DTE page](https://ownersmanual.kia.com/full_webhelp/MQ4A/2026/en_US/topics/t00229.html) | Official body inspected: estimated distance, dependence on driving/vehicle conditions; display/refill-related numbers also present | Explicitly **different vehicle/market/year**. Excluded from YP numerical closure. No transfer of its thresholds; estimate warning is not an error bound |
| [NIST tolerance-interval guidance §7.2.6.3](https://www.itl.nist.gov/div898/handbook/prc/section2/prc263.htm) | Distinguishes population-content tolerance limits from confidence limits on parameters; covers one-sided limits | Methodological authority only. It supplies no Kia data, approved risk target or normality assumption |
| [BIPM/JCGM publication catalogue](https://www.bipm.org/en/committees/jc/jcgm/publications) | Lists JCGM 100 uncertainty guide, 106 conformity assessment and GUM-6 measurement-model guidance | References for a qualified measurement uncertainty dossier, not an automotive test approval or numeric B |

Official-source searches also attempted Korean Carnival/DTE and English Carnival/manual/accuracy leads. Search results included unrelated vehicles and nonofficial pages; no blog, forum or search snippet was accepted as closure evidence. Retrieval failures make the review incomplete for legacy source contents; do not claim those contents were exhaustively searched or contain no specification.

### 15.3 Exact missing evidence

Either an applicable manufacturer-authoritative bound with the §15.1 meanings and coverage, **or** all of the following qualified calibration evidence is missing:

- a traceable independent usable-fuel/distance reference for the actual instance, with an explicit safe endpoint and uncertainty;
- paired DTE/reference observations over a documented support envelope and relevant DTE learning/history states;
- a defensible one-sided statistical/physical bound with prespecified coverage/confidence, independent validation and change control;
- assessor-approved applicability and provenance, without assuming fuel can be bought at the target.

The proposed protocol below is not empirical evidence, and cannot close G1-B. G1-C/D/E/F/G remain separately OPEN. The existing numeric registry remains EMPTY even if a future G1-B dossier is accepted.

### 15.4 Minimum safe qualified calibration protocol — design, NOT authorized execution

**Independent reference and endpoint.** Remaining capability is conditional on future duty, not a single intrinsic tank number. Define a restricted future driving domain H and an independently measured fuel inventory at the same observation time. The reference is conservative distance support to a documented **safe retained-fuel endpoint**, before warnings/starvation, under H. The endpoint must be justified by applicable manufacturer/qualified engineering evidence, not chosen in km to make samples pass. A stop imposed by an unknown endpoint yields censored/insufficient evidence.

This reference may deliberately be more conservative than distance-to-empty; document the measurand change. It does not replace G1-E's separate reserve objective. Maintain a component allocation showing which retained fuel/uncertainty is already excluded in B's reference and which additional reserve Q applies; no hidden double counting or omission. D-041 forbids assuming successful refuelling at the destination.

**Absolute usable fuel without dashboard dependence.** A qualified automotive test/metrology facility must demonstrate a legitimate, vehicle-compatible method for establishing fuel inventory and its uncertainty independently of DTE and its fuel sender/ECU estimate. Potential instrumentation is calibrated gravimetric/volumetric accounting under an approved facility procedure, with a known starting inventory and net additions/consumption. Actual practicability for this YP instance is unproven. A method must keep the vehicle safely fueled throughout; no user tank draining, fuel-line intervention, improvised apparatus, intentional warning entry or run-to-empty. If a safe independent inventory cannot be established, no usable reference and no B can be approved.

Account for inaccessible/nonusable fuel, pickup/grade effects, diesel density/temperature if converting mass and volume, return-flow/thermal recirculation in net-consumption measurement, instrument drift/leaks and synchronization. A fuel-level sender value or OBD-reported fuel value is not independent merely because another screen/tool displays it. No OBD integration or V1 feature is introduced.

**Fuel use, distance and refill controls.**
- Measure net fuel consumed with traceable instruments appropriate to the system and an uncertainty budget. Do not equate the fall in dashboard km with fuel use.
- Establish travelled distance using calibrated independent distance instrumentation or a surveyed controlled course; validate odometer/tire circumference effects against it. A route API's predicted distance is not measured travel truth. Document starts/stops, actual path/grade, timing and uncertainty without putting private trip traces in Git.
- Refuel before any low-fuel condition, following an approved safe endpoint. Metered refill quantity/receipt is supplementary evidence of fuel added, not proof of starting residual fuel or available distance.
- Full-to-full records require a justified repeatable fill endpoint, nozzle/foam/tilt/temperature errors, meter calibration and fuel losses; ordinary pump shutoff and nominal tank capacity do not identify absolute usable inventory. No topping-off/overfilling for repeatability.
- Interrupted runs/refuelling censor the remaining-distance outcome. Do not pretend the observed leg reached the reference endpoint or multiply a short-run mean economy by nominal remaining liters.

**Restricted envelope — must be specified and evidenced before measurement.**

| Dimension | Required control/record; unsupported if absent |
|---|---|
| Speed and driving pattern | Bounded speeds, accelerations, stop/start mix and prior driving-history effects on DTE; steady cruising cannot certify urban congestion |
| Road type | Enumerated road/duty classes; measured/surveyed distance and surface; no transfer to untested classes |
| Temperature/weather | Ambient and relevant vehicle/fuel temperature, cold/hot starts, wind/rain/snow when material; include tested bounds and exclusions |
| Load | Actual vehicle/occupant/cargo mass and permissible configuration; no assumed empty-load equivalence or towing |
| HVAC/accessories | Defined operating modes and measurable accessory demand; an HVAC-off sample does not cover unrestricted demand |
| Idling | Bound stationary duration and measured fuel cost separately; unlimited idling permits no positive finite distance guarantee |
| Elevation/grade | Qualified grade/ascent/descent and pickup accessibility; no averaging uphill and downhill to hide a worst-case condition |
| Vehicle state | Tires/pressure, engine/fuel-system condition, approved diesel specification, relevant software/cluster configuration and DTE learning/reset history |

Scope restrictions must later be observable/enforceable without adding an excluded V1 feature. If runtime cannot establish required context, the profile is unsupported; broadening its margin without data is forbidden. No numerical envelope, TTL, stop quantity or sample count is fixed here.

**Observation pairing.** At a safely parked, level, stabilized observation under the approved method, capture the actual DTE km display and original user transcription/readback, engine state and time interval; synchronize independent fuel/reference measurement at that instant. Include display rounding/resolution and capture-delay uncertainty. Any intervening engine use/refuel must be measured/bounded or the pair rejected. Repeated photos from the same tank/trip are correlated, not independent trials. Truthful transcription remains a condition; readback does not bound deliberate/mistaken arbitrary input. No phone manipulation while driving.

**Conservative calculation (method, not a calibrated model).** Let d_i be the reported DTE in meters at t_i. Let R_ref,L,i(H) be a defensible lower reference for the remaining supported driving capability at t_i under H. Then the per-pair upper estimate of overstatement is:

```text
e_U,i = max(0, d_i - R_ref,L,i(H))
```

Any upward report/capture uncertainty not already included must be conservatively allocated before using e_U,i. If distance is reconstructed from measured fuel, a possible measurement-model form is:

```text
R_ref,L(H) = sup { d >= 0 : F_use,U(d, H) <= F_usable,L }
```

F_usable,L is independently supported fuel above the qualified retained-fuel endpoint; F_use,U is an independently validated upper fuel-use function including movement and the bounded associated idle/accessory duty. Monotonicity/domain/unit/uncertainty must be justified. If either is unknown, R_ref,L is unknown, not fabricated from average economy. A simple liters-per-distance formula is only admissible if its consumption envelope actually bounds the declared duty; zero-distance idling cannot disappear in a ratio.

This model is not automatically physical ground truth: both measurement and model discrepancy require qualification. If only a safely completed partial leg is available, that leg can at most support a one-sided censored observation under its realized conditions. It does not measure the untravelled remainder or prove future-domain coverage. Do not extrapolate the missing endpoint.

### 15.5 Statistical coverage, confidence and holdout requirements

Before data collection, an accountable qualified reviewer must specify:
- target population/domain H and what “one observation” means;
- required population coverage p, confidence gamma, risk allocation between measurement/reference/model uncertainty, and acceptance/failure rules;
- independent sampling unit, strata and within-tank/trip correlation treatment, sample-size/power plan, and holdout split;
- candidate model/constant/function selection rules and limits on extrapolation.

No numeric p/gamma or sample count is approved in this Work. These risk choices remain G1-G work; no safety target is inferred from a generic statistics reference.

Estimate a **one-sided upper tolerance/prediction envelope with the selected coverage meaning**, not a confidence interval around mean DTE error. A normal-based method needs justified distribution/tail assumptions; a distribution-free method still needs representative independent sampling and sufficient sample size. For illustration only, if errors were genuinely i.i.d. continuous and a sample maximum were used as an upper tolerance limit, its population-p coverage confidence is 1 - p^n. Thus even this conservative construction needs prespecified p/gamma and sufficient independent n; the largest error in a small convenient sample is not a guarantee. Correlated dashboard readings cannot inflate n. The formula is a mathematical illustration, not an approval to use that estimator.

Holdout must include separate tank/trip/time blocks and relevant envelope boundaries, including changes from economical history to more demanding future duty. Keep holdout untouched during fitting; post-hoc tuning requires fresh validation. Prespecify failure handling, missing/censored samples and multiplicity across strata rather than discarding inconvenient cases. Propagate reference/instrument/systematic uncertainty and model discrepancy; statistical residual coverage alone does not cover an incorrect reference.

Approval dossier must show raw redacted provenance, instrument traceability/uncertainty, reference measurand, each pair, train/holdout separation, bound calculation and units/rounding, failures/exclusions, assessor and validity/revocation. A statistical bound has stated residual risk, not universal guaranteed coverage. If ASRA requires a deterministic bound over all admissible conditions, finite empirical samples alone are insufficient: corresponding physical/OEM support is necessary. B may be a qualified context-dependent function, never an unbounded-context constant.

### 15.6 Unsupported conditions and recalibration

Unsupported: low-fuel/warning/nonnumeric/abnormal-recognition states; other vehicle instances/powertrains; unbounded idling; unmeasured heavy load/towing, severe weather/grade or duty; missing independent inventory/endpoint; unqualified software/learning state; fuel-system fault/leak; or runtime context that cannot be established.

Invalidate the applicable B profile on cluster/DTE algorithm/ECU software or calibration change, relevant fuel sender/tank/pump/injector/engine repair or replacement, tire/distance-system changes, material aging/drift beyond approved scope, fuel specification change, or a holdout/monitoring exceedance. Battery disconnect/display reset or a different recent-use history invalidates applicability unless its recovery/adaptation behavior is already qualified. Freeze the profile until engineering impact review determines whether limited revalidation or full recalibration is required; no favorable automatic retuning.

Invalidating/requalifying B is not closing or implementing C/D/E/F/G. Their same-time freshness, depletion, route allowance, reserve and aggregate approval remain separately required.

### 15.7 Historical next evidence action — current outcome and narrowed follow-up in §16

Obtain **one primary-manual evidence packet** from the actual vehicle's existing official owner manual: cover/edition/publication identification plus the DTE explanation and directly associated caution pages. A safely stationary photograph or existing PDF excerpt is sufficient; no new dashboard value, VIN, registration, location, driving, refuelling experiment or vendor contact is needed.

Why this first: the two inherited legacy locators were inaccessible, and generic/current manuals cannot establish exact numerical applicability. Agent will inspect the packet's provenance/edition and whether any statement is a true B specification; this does not reopen G1-A. A warning-only packet leaves G1-B OPEN. It is not a calibration run or promised closure. The physical/local document is the sole item the connected tools cannot obtain in this review; agent handles interpretation and Git documentation.

Qualified calibration remains a proposed later route only. No lab booking, quote, contact, test execution or expense is authorized here.

### 15.8 Verification and preserved state

Fresh main matched expected 5741d82b9684424db3eae495ef4600914a482f4f. Read required docs in order; no AGENTS.md found. [CI 35616843404](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35616843404) rechecked SUCCESS at implementation baseline 0db97f9057b04fc828ef27289d64b730b00a5aa3. Comparison to starting main contains only four docs changes. Recorded backend 461 PASS/0 FAIL and Android regression/build remain applicable to unchanged code; no new test/calibration/physical PASS is claimed.

D-041 offline core CLOSED PASS and toilet/FUEL-01/FUEL-02 and G2–G8 PASS preserved. G1-A narrow scope CLOSED; G1-B..G OPEN; 58 live gates OPEN; G3-S OPEN/NONE and KNOC enquiry HOLD/NOT SENT. Model schema 1.3 and POST /v1/interpret unchanged. No Fuel endpoint/ledger or live account/key created. G1 registry EMPTY; all live providers DISABLED; REACHABILITY UNKNOWN/UNVERIFIED and recommendation/confirmation/navigation disabled.

Docs only. AWS operations/change NONE; live provider calls/vendor contact NONE; secret access NONE; live activation NONE. Existing AWS charges are not asserted zero. CURRENT_HANDOFF owns the single next task.

## 16. G1-B official YP manual acquisition and reading — D-042 evidence addendum

Date: 2026-09-21. Inspected main: `03b7896e766ffc01a704d42f6e3e646374cf2b28`.
**G1-B OPEN. Official YP 2018/2019 manual bodies acquired for reading through Kia's public Cloud Browser UI; no suitable numeric B found in the inspected DTE passages.**
This supersedes §15's legacy-body access limitation only for the newly read current portal copies. It neither proves absence of a private OEM specification nor closes G1-B by access success.

### 16.1 Acquisition/provenance and packet completeness

Followed [Kia Korea customer support](https://www.kia.com/kr/customer-service/center/default) → its official manual link → Korean model selector → 카니발 → each year. No VIN, account or third-party mirror used.

| Official document | Portal identification / body locator | Relevant inspected pages |
|---|---|---|
| 카니발 (2019), Korean YP owner manual | [Kia selected 2019 PDF UI](https://ownersmanual.kia.com/manual/%EC%B9%B4%EB%8B%88%EB%B0%9C?projCode=YP&year=2019&langCode=ko_KR&countryCode=A99&content=pdfDownload); [official webhelp](https://ownersmanual.kia.com/full_webhelp/YP/2019/ko_KR/index.html); UI-observed file identifier `KIA-YP-ICE-KO-2019-OMFull-PDF-20240621-1.0.pdf`; 490 PDF pages | DTE and its caution **4-78 / PDF 171**; following **4-79 / PDF 172** is smart-key/start-message material, not an extra DTE bound. Fuel-gauge safety **4-67**. Trip overview **4-82**. R2.2 diesel listed in **8-5**. Final index **12** points DTE to 4-78. |
| 카니발 (2018), Korean YP owner manual | [Kia selected 2018 PDF UI](https://ownersmanual.kia.com/manual/%EC%B9%B4%EB%8B%88%EB%B0%9C?projCode=YP&year=2018&langCode=ko_KR&countryCode=A99&content=pdfDownload); [official webhelp](https://ownersmanual.kia.com/full_webhelp/YP/2018/ko_KR/index.html); UI-observed file identifier `KIA-YP-ICE-KO-2018-OMFull-PDF-20240621-1.0.pdf`; 483 PDF pages | DTE and its caution **4-87 / PDF 185**; following average/instantaneous-economy context **4-88 / PDF 186**. Final index **14** points DTE to 4-87. |

PDF ordinals above are the viewer's one-based page numbers, separately distinguished from printed chapter-page labels. Both DTE pages were read as rendered original pages, not search snippets. The 2019 full PDF and 2018 webhelp DTE page were visually inspected as well as reading their text.

**Applicability limits:** portal model/year/project/language identifies genuine Korean YP 2018 and 2019 documents. The 2019 body explicitly includes R2.2 diesel (also gasoline variants); both front matter pages state that all trims/options are covered and some described equipment may be absent. This is not a unique `YP9ABF-T-9`/cluster-software publication match. Keep the owner-supplied 2019 type label and 2018 year descriptor distinct, and do not transfer thresholds to other vehicles or approve a new display scope. G1-A is not reopened.

**Cover/edition limitation:** the online copies begin with a manufacturer/defect-report notice (PDF 1), safety/optional-equipment explanation (PDF 2), and reading guidance (PDF 3); the inspected front matter and final index did not provide the requested original cover/printing-edition/copyright identification. A complete cover-plus-original-edition packet was **not** secured. Model years are identified by Kia's selector/document identifiers, not an independently verified original publication date. The filename's `20240621-1.0` is recorded literally as an online file identifier, **not** asserted to be the owner's 2018/2019 printing date or an OEM accuracy-specification revision. The portal footer's copyright is not the manual's edition.

Both supplied legacy UUID download locators (§15.2) were directly attempted in Cloud Browser and returned `net::ERR_BLOCKED_BY_CLIENT`. The current portal PDF viewer succeeded; its download button did not deliver a file within the observed waits. No claim of a downloaded binary, checksum, complete page-by-page audit or Git PDF archive. This is a browser access limitation, not a Kia bot-block or global-unavailability finding.

[GSW](https://gsw.kia.com/kmc/login.tiles) displayed ID/password and registration controls. Stopped at that public login boundary; no credentials, OTP, registration, payment, contact or protected-document access.

### 16.2 Exact finding and rejected non-B numbers

The two relevant YP DTE passages describe estimated distance from tank fuel and qualitative changes with driving style, road grade and acceleration/deceleration. They warn about abnormal fuel recognition after inclined refuelling or battery disconnection and possible over-recognition at low battery voltage. No numerical magnitude of that overstatement, independent usable-distance endpoint, one-sided error limit, validated operating envelope or coverage is supplied in these passages.

| Observed statement/quantity | Actual meaning | Why not B |
|---|---|---|
| 1–9999 km, both DTE pages | Display range | Not distance-error accuracy or an independent remaining-capability lower reference; do not use 9999 as a trivial substitute bound |
| Below 1 km → nonnumeric dashes, both pages | Display suppression rule | Not proof of physical remaining fuel/distance or a supported warning-domain threshold |
| At least 6 L refuelling recognized, both pages | Refuelling recognition behavior | Not DTE error; no km conversion |
| Low-voltage over-recognition; variable driving-condition warning | Qualitative risk/mechanism | Directional caveat without an upper amount, reference endpoint or coverage |
| 2018 4-88: 300 m calculation-start condition; 0.0–99.9 km/L average-display range; 10 km/h instantaneous-display condition; 0.0–30.0 km/L instantaneous range; 1-second reset control | Economy computation/display/control rules | None establishes future usable-distance lower support or a one-sided DTE bound |
| 2019 8-5: R2.2 diesel fuel capacity 80 L | Nominal capacity in the vehicle-information table | Not actual remaining usable inventory; cannot multiply by economy to manufacture B |
| Illustrated dashboard values, low-fuel behavior, certified/average economy or other-model values | Examples or different measurands | No transfer into B, reserve, TTL or approved registry |

2019 4-67 warns against running out of fuel because of possible fuel/catalyst-system damage; it does not authorize a depletion experiment. No new numerical policy is introduced.

**Verdict:** no applicable OEM numeric overestimate upper bound was obtained. No exact numeric B statement can be cited because none was identified in the inspected relevant original passages. Access to two YP documents is stronger evidence than the previous inaccessible-body finding, but is not exhaustive proof about all Kia material. G1-B remains OPEN; §15.3–15.6's missing independent-reference evidence and proposed qualified calibration requirements remain unchanged and unexecuted.

### 16.3 One next evidence action and preserved state

CURRENT_HANDOFF owns one next task: compare **one actual-vehicle official manual cover/publication-identification packet** against these two retrieved online YP documents, when supplied. Ask only for the missing cover/edition/copyright/model-identification portion, not the already read DTE pages or a new dashboard reading. Existing local PDF or safely stationary document photographs suffice. No VIN, registration, route, driving/refuelling trial or vendor enquiry. A title/edition match alone still does not close B. This addresses the outstanding packet requirement, not G1-A reassessment or a new gate.

Docs-only. Starting main matched expected; required docs were read in order; no AGENTS.md in the tree. Comparison to implementation baseline `0db97f9057b04fc828ef27289d64b730b00a5aa3` changes docs only. Existing recorded CI 35616843404 SUCCESS / backend 461 PASS / 0 FAIL / Android regression-build and D-041/physical/offline PASS are preserved, not rerun or newly claimed.

G1-A narrow CLOSED; G1-B..G OPEN; 58 live gates OPEN; registry EMPTY; REACHABILITY UNKNOWN/UNVERIFIED. All live fuel providers/registries/recommendation/confirmation/navigation remain DISABLED. G3-S OPEN/NONE. Model schema 1.3 and POST /v1/interpret unchanged. No Fuel endpoint/ledger. AWS change/operations NONE; live provider API calls NONE (public Kia document browsing only); vendor/provider contact NONE; secrets/accounts/keys NONE; live activation NONE. KNOC enquiry HOLD/NOT SENT.
