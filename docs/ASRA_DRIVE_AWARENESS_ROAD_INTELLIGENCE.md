# ASRA — DRIVE AWARENESS / ROAD INTELLIGENCE

Status: **PLANNED / INACTIVE**  
Activation: **NONE**  
Implementation authority: **NONE**  
Current Phase / NEXT EXACT TASK impact: **NONE**  
Source/API details below: **RESEARCH REQUIRED / VALIDATION REQUIRED unless separately evidenced**

## 1. Purpose and product direction

ASRA may later expand from a voice-controlled navigation assistant into an AI Driving Agent that can understand the active trip and selectively notice meaningful route-ahead conditions.

This planned capability does **not** replace Kakao Map or Kakao Navi.

Kakao remains responsible for the map/route/navigation foundation. Public-road data is considered only as an additional evidence layer over ASRA's existing active-guidance and route-observation contracts.

Conceptual future pipeline:

Kakao Route
→ ASRA Active Guidance / Route Observation
→ Public Road Data Evidence
→ Evidence Validation
→ Eligibility / Relevance
→ Decision
→ optional user voice intervention
→ only if separately authorized, navigation action through existing safety contracts

No public-data observation directly authorizes navigation mutation.

## 2. Two product axes

### 2.1 COMMAND AI

The user explicitly asks ASRA to act.

Examples:
- "주유소 찾아줘."
- "집으로 가자."
- "휴게소 들러."

This remains governed by the existing Natural Language → Structured Action Schema → Validation/Safety → Tool execution boundary.

### 2.2 DRIVE AWARENESS

During an active trip, ASRA may later observe approved route-ahead evidence even when the user did not ask a direct question.

Potential domains:
- ROAD: congestion, accident evidence, construction, control, VMS;
- SAFETY: known icing-risk segments, accident-prone areas, relevant weather evidence;
- NEED: fuel, EV charging, rest areas, roadside facilities.

Drive Awareness is **not** "always speak when data exists." Every possible intervention must pass separate relevance/eligibility/decision gates. Alert fatigue is a first-class product risk.

## 3. A — LIVE ROAD INTELLIGENCE

Candidate sources for future investigation, not validated integrations:
- Korea Expressway Corporation traffic-flow information;
- Ministry of Land, Infrastructure and Transport or related public road traffic-flow information;
- Korea Expressway Corporation VMS display information;
- accident / construction / road-control information;
- actual travel-time information between toll/road sections.

Research goal: determine whether active-route-ahead evidence can reliably describe:
- congestion;
- accident evidence;
- construction;
- lane/road control;
- weather-related road notices;
- abnormal travel-time increase.

All listed source names/capabilities require current API/terms/coverage/freshness validation before use.

A single API response must not automatically become a definitive user-facing incident claim.

Required conceptual boundary:

SOURCE
→ OBSERVATION
→ EVIDENCE
→ RELEVANCE
→ DECISION

## 4. B — ROAD SAFETY INTELLIGENCE

Candidate future datasets:
- registered recurrent icing-risk segments;
- traffic-accident concentration areas;
- hazardous roads/segments;
- future validated pavement/weather public evidence.

Research pattern:

active route
∩ route-ahead corridor
∩ known risk segment
∩ relevant live weather/temperature evidence
→ bounded claim candidate

A registered risk segment is not proof of a live hazardous condition.

Examples of distinct claims:

**KNOWN / REGISTERED**
"앞 구간은 상습 결빙 관리구간입니다."

**LIVE**
"앞 도로가 현재 결빙되어 있습니다."

**PREDICTED**
"현재 조건상 결빙 가능성이 있습니다."

The LIVE claim requires independent qualified live evidence. PREDICTED must remain explicitly predictive.

## 5. C — DRIVER REST / ROADSIDE NEEDS

Candidate future data:
- drowsy-driver/rest pull-off areas;
- highway rest areas;
- rest-area facilities;
- vehicle maintenance facilities;
- validated air-pressure/air-gun or similar roadside equipment data.

Possible future observable-fact interaction may combine:
- continuous driving duration;
- active route;
- route-ahead facility;
- detour cost.

ASRA must not claim the driver is drowsy without sensor/evidence support.

Preferred pattern:
"2시간 이상 연속 운전 중이며 11km 앞에 졸음쉼터가 있습니다."

The continuous-driving duration and route-ahead facility must themselves be valid observations.

Facility database presence does not prove current availability.

## 6. D — ASRA ENERGY

Current FUEL scope remains unchanged.

Long-term abstraction candidate:

ASRA ENERGY
├─ FUEL
└─ CHARGE

Potential EV research fields:
- charger location;
- charger type;
- charging capacity;
- operator;
- hours;
- access restrictions;
- reported charger status;
- reported status-update timestamp.

All EV source behavior/coverage/status semantics remain VALIDATION REQUIRED.

A last reported charger state does not guarantee arrival-time availability.

This future abstraction should reuse proven provider/evidence/candidate/routing/decision patterns where appropriate, without weakening claim-specific gates.

No EV implementation is activated by this plan.

## 7. E — FUEL MULTI-SOURCE EVIDENCE

Future research may examine whether public highway fuel/price data can supplement current Fuel evidence.

Current boundaries:
- do not change the current Opinet contract;
- do not add a new provider now;
- do not bypass G3-S or any current Fuel gate;
- do not designate a public dataset as fallback or authoritative before validating source authority, duplication, freshness, coverage, update cadence, terms and conflict handling.

Multi-source evidence must preserve provenance and source-specific claim scope.

Conflicting evidence remains a conflict/unknown until a defined rule resolves it.

## 8. F — CCTV / VISION — LONG-TERM RESEARCH ONLY

Potential long-term research:

CCTV / frame
→ vision observation
→ traffic / weather / road-condition candidate observation
→ independent evidence cross-check
→ decision

Current rules:
- CCTV location metadata is not the same thing as an accessible live-video API;
- do not assume stream/frame access;
- do not implement vision inference now;
- do not make V1 depend on this capability;
- do not treat a camera's existence as evidence of a current road condition.

Status: **RESEARCH ONLY**.

## 9. First future validation slice

If Drive Awareness is later activated for research, the preferred first validation slice is limited to:

1. real-time road traffic-flow / road-event evidence;
2. VMS;
3. registered recurrent icing-risk segments.

Primary validation question:

> Can ASRA reliably discover meaningful road-event/risk evidence within a bounded route-ahead region and associate that evidence with the current active route without overclaiming what the source proves?

This is a research question only and creates no current task.

## 10. Validation checklist

Before any source is implemented, validate at least:

- API/source availability;
- terms of use / processing rights;
- call quota;
- cost;
- nationwide/road-type coverage;
- update frequency;
- evidence timestamp;
- source freshness and stale-data handling;
- coordinate/reference system;
- road/link identifier;
- directionality;
- route-polyline projection feasibility;
- duplicate/conflicting evidence;
- source authority;
- error semantics;
- unavailable/offline behavior;
- fail-open/fail-closed behavior;
- speech/intervention threshold;
- retention/privacy requirements;
- operational observability.

Do not write unverified real-time or accuracy claims into product behavior.

## 11. Canonical road/link mapping research

Different public sources may use different location/link identifiers.

Research whether a suitable national-standard road-link identifier can become a canonical mapping layer between:
- Kakao-derived active-route geometry/observations;
- public traffic/VMS/risk datasets;
- route-ahead corridor relevance.

Questions to validate:
- identifier availability and licensing;
- versioning/revision behavior;
- one-to-many/many-to-one mappings;
- directionality;
- coordinate transformations;
- link splitting/merging over time;
- stale-map mismatch;
- confidence and unresolved mapping behavior.

No canonical mapping implementation is approved yet.

## 12. Claim taxonomy — mandatory future safety rule

Keep at least these claim classes distinct:

### KNOWN / REGISTERED
A source states that a segment/entity is registered or historically categorized in a certain way.

### LIVE
Qualified current evidence supports a condition now.

### PREDICTED
Current conditions/model evidence support only a possibility or forecast.

Never promote KNOWN to LIVE or PREDICTED to LIVE without the required evidence.

Examples:
- VMS contains an accident message ≠ ASRA independently confirms the accident state;
- CCTV location exists ≠ live video is accessible;
- facility database lists a service ≠ service is currently usable;
- charger last status ≠ charger will be free/working on arrival.

The bounded-confidence / unknown-permitted philosophy used by FUEL remains the default.

## 13. Relevance, intervention and alert fatigue

Evidence existence does not imply speech.

A future intervention gate should consider:
- whether evidence intersects the active route or a bounded route-ahead corridor;
- directionality;
- distance/time ahead;
- severity;
- evidence age/confidence;
- duplication with Kakao/navigation guidance;
- whether the user has already heard/acknowledged the event;
- whether speaking now would interrupt more important navigation audio;
- whether the information changes a safe driving decision.

Safety/turn-by-turn retains priority over optional proactive information.

Repeated low-value alerts should be suppressed through explicit relevance rules, not by discarding evidence provenance.

## 14. Relationship to current FUEL contracts

This capability does not alter Phase 5 FUEL.

Specifically:
- current provider/evidence/eligibility/decision contracts remain authoritative;
- Opinet is not replaced;
- no public fuel dataset becomes a fallback now;
- no Drive Awareness source can bypass current station identity/entrance/route/evidence gates;
- G6-ACTIVE/G6-EXEC and Fuel execution state are unaffected;
- future ASRA ENERGY is only a possible generalization after separate validation.

## 15. Current non-goals

Not authorized by this plan:
- Android implementation;
- backend implementation;
- AWS changes;
- API-key acquisition;
- secret changes/reads;
- provider live calls;
- public-data polling;
- route mutation;
- navigation-engine replacement;
- EV charging implementation;
- CCTV vision inference;
- proactive user speech;
- current-phase reprioritization;
- a new Phase number.

## 16. Status and activation rule

Overall capability status: **PLANNED**.

Individual source/API behavior: **RESEARCH REQUIRED / VALIDATION REQUIRED**.

It may become ACTIVE only after an explicit future handoff selects a bounded validation task, the relevant source/rights/coverage/freshness/linkage evidence is reviewed, and the normal ASRA phase/owner/evidence gates authorize implementation.

Until then, CURRENT_HANDOFF's existing NEXT EXACT TASK remains the sole active task.
