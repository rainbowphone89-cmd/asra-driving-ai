# PHASE 5 — FUEL-G1 Reachability Policy & Freshness Contract v1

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

No vehicle-specific OEM material or empirical calibration is supplied for the actual user vehicle. An illustrative Mazda manual describes DTE as approximate, dependent on fuel-economy information, and says low-fuel warnings take precedence over an apparently sufficient display. This supports treating DTE as conditional; it gives ASRA no transferable numeric margin. [Official 2020 CX-30 manual, Distance-to-empty](https://www.mazdausa.com/static/manuals/2020/cx-30/contents/05020810.html).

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
