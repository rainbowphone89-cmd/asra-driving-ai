# PHASE 5 — FUEL G1-A Vehicle / Display / Support-Domain Evidence

Status: **G1-A CLOSED — NARROW TEST-VEHICLE SCOPE ONLY / G1-B..G OPEN / LIVE POLICY REGISTRY EMPTY**

Evidence review date: 2026-09-21  
Baseline: live-gate sequencing audit at `3cdcba4da2aa5ea6ff55e14fb19d2ac724026851`

## 1. Purpose and non-goals

This dossier closes only existing gate **G1-A supported vehicle/display/domain** for the physical Android fuel test vehicle.

It does **not**:
- establish dashboard accuracy,
- establish a source-overestimate bound,
- approve depletion, route uncertainty, reserve or freshness numbers,
- populate the runtime reachability policy registry,
- prove a station is reachable,
- authorize recommendation, confirmation or navigation.

G1-B through G1-G remain OPEN.

## 2. Actual test-vehicle evidence supplied by the owner

Nonsecret configuration supplied for this test vehicle:
- OEM: Kia
- model family as supplied: The New Carnival / YP
- supplied type/model identifier: `YP9ABF-T-9`
- supplied model/type-year label: `2019`
- supplied calendar/year descriptor: `2018`
- powertrain: 2.2 diesel
- dashboard field reported for ASRA: numeric **remaining driving distance** in km
- physical parked display observation supplied in this task: fuel-pump icon with numeric `469 km`

The photograph itself is not copied into GitHub. The repository records only the minimum redacted observation above; incidental vehicle/location/owner information is not retained.

The `2019` type/model label and the supplied `2018` year descriptor are preserved as two separate owner-supplied attributes. This dossier does not silently reinterpret either one.

## 3. OEM source chain

### 3.1 Official Kia manual portal

Kia's official customer-support page links to the vehicle owner's-manual download service:
- https://www.kia.com/kr/customer-service/center/default
- https://ownersmanual.kia.com/

Kia's FAQ also states that lost manuals / used-vehicle manuals can be viewed through Kia Members.

### 3.2 Official YP-family applicability support

Kia's official navigation/software vehicle list includes:
- `카니발 2018` with YP_18MY identifiers, and
- `The New 카니발` with YP_PE identifiers.

Source:
- https://update.kia.com/KR/KO/updateNoticeView/li1Ysq
- https://update.kia.com/KR/KO/updateNoticeView/yM6wQJ

This supports the supplied vehicle's placement in the Kia Carnival YP generation/facelift family. It does not by itself validate every trim/type-code detail.

### 3.3 Exact old-Carnival manual locators

Official Kia owner's-manual host locators identified for the relevant adjacent model-year manuals:
- 2018 Carnival locator: https://ownersmanual.kia.com/docview/download/pdf/9a63d340-e198-4b62-ae51-daeac839776e/OM_FULL
- 2019 Carnival locator: https://ownersmanual.kia.com/docview/download/pdf/38580ed0-49b3-47b6-88e1-165feb7947e1/OM_FULL

The current research tools could not machine-fetch those two legacy PDF bodies reliably, so **no page-specific numeric low-range/refuel threshold is imported from them**. The URLs are retained as model-year OEM locators only.

### 3.4 Kia OEM display semantics

Current Kia combustion-vehicle owner's-manual pages define `주행 가능 거리` as the distance that can be driven using the fuel remaining in the fuel tank and explicitly warn that the value can differ from actual driving distance because it varies with driving conditions and variable fuel economy.

Example official Kia section:
- https://ownersmanual.kia.com/docview/webhelp/doc/d01577c9-7b0c-4916-ab44-2c4522c54b90/topics/chapter3_14_8.html

The physical test vehicle shows the same semantic cues used for this narrow scope: a fuel-pump symbol, a numeric distance, and km units. Because the test vehicle is a 2.2 diesel combustion vehicle rather than EV/hybrid, this dossier treats the observed field as a **diesel fuel-tank remaining-driving-distance estimate**, not combined battery+fuel energy.

The OEM warning is material: the displayed value is an estimate, not a guaranteed or calibrated physical remaining distance.

## 4. Narrow supported domain

G1-A is CLOSED only for the following support domain:

- the specific physical Kia The New Carnival YP test vehicle identified above,
- 2.2 diesel powertrain,
- the physically observed cluster/display family,
- a **numeric** remaining-driving-distance value expressed in km with the fuel-pump cue,
- user manually transcribes that displayed number into ASRA,
- observation/readback is performed while safely stopped/parked,
- requested ASRA fuel product = `DIESEL`,
- provenance remains `USER_REPORTED`,
- `vehicle_sensor_verified=false`.

The support domain is deliberately **instance-narrow**. It is not a blanket approval for every Carnival YP, every `YP9ABF-T-9`, every 2018/2019 trim, gasoline variants, or other cluster/software versions.

## 5. Explicit out-of-domain cases

The following remain unsupported and must evaluate UNKNOWN / require new evidence:

- low-fuel warning-state semantics not directly qualified for this exact display,
- nonnumeric `---` or blank range display,
- interpreting fuel-gauge bars, liters or percent as range,
- display after abnormal fuel recognition, battery disconnect/low-voltage condition or other warning/diagnostic state,
- a value copied from trip/odometer/destination distance rather than remaining-driving-distance,
- moving-vehicle freshness/continuity assumptions,
- any gasoline, LPG, hybrid or EV variant,
- any combined fuel+battery range,
- any other vehicle instance or display/software family unless separately matched,
- any numeric accuracy/margin/reserve/TTL conclusion.

No numeric threshold from another Kia manual is generalized into this profile.

## 6. Existing ASRA mapping

For this scope:
- dashboard value -> existing `USER_REPORTED` range input,
- unit -> km,
- fuel product -> `DIESEL`,
- range report confirmation -> verifies the transcription only,
- physical truth / accuracy -> unverified,
- REACHABILITY -> remains UNKNOWN/UNVERIFIED until G1-B..G close.

## 7. Verdict

**G1-A CLOSED — narrow physical test-vehicle/display scope only.**

Closure reason:
1. the owner supplied the real configuration,
2. a parked physical display shows a numeric fuel-pump-linked km range value,
3. official Kia sources support the Carnival YP family context,
4. official Kia combustion-vehicle manual semantics identify this class of display as fuel-tank-based remaining driving distance and warn that it is variable/not guaranteed,
5. unsupported warning/low-range/other-powertrain cases are explicitly excluded rather than guessed.

This verdict creates **no numeric live policy**. `EmptyFuelReachabilityPolicyRegistry` remains the runtime state; positive live REACHABILITY is still impossible.

## 8. Remaining G1 gates

- G1-B source overestimate bound: OPEN
- G1-C elapsed depletion/continuity: OPEN
- G1-D route/access uncertainty: OPEN
- G1-E reserve: OPEN
- G1-F freshness/time bounds: OPEN
- G1-G statistical/operational approval: OPEN

The independent G3-S authoritative operating-source blocker also remains OPEN.
