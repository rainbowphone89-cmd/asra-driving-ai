export const DETOUR_CONTRACT_VERSION = "fuel-detour-evidence.v1";

export const LIVE_DETOUR_REGISTRY = Object.freeze({
  enabled: false,
  approvedRouteProfiles: Object.freeze([]),
  approvedFreshnessProfiles: Object.freeze([]),
  approvedUncertaintyProfiles: Object.freeze([]),
});

export const ComparisonStatus = Object.freeze({
  NOT_APPLICABLE: "NOT_APPLICABLE",
  UNKNOWN: "UNKNOWN",
  PENDING: "PENDING",
  INCOMPARABLE: "INCOMPARABLE",
  CONFLICT: "CONFLICT",
  STALE: "STALE",
  ERROR: "ERROR",
  NEGATIVE_DELTA_REVIEW_REQUIRED: "NEGATIVE_DELTA_REVIEW_REQUIRED",
  QUALIFIED_ESTIMATE: "QUALIFIED_ESTIMATE",
});

export const EvidenceStatus = Object.freeze({
  VERIFIED: "VERIFIED",
  UNVERIFIED: "UNVERIFIED",
  STALE: "STALE",
  CONFLICT: "CONFLICT",
  ERROR: "ERROR",
});

const SAFE_ERROR_CODES = new Set([
  "AUTH_DENIED",
  "QUOTA_EXHAUSTED",
  "RATE_LIMITED",
  "NETWORK_ERROR",
  "TIMEOUT",
  "HTTP_5XX",
  "PROVIDER_ERROR",
  "PARTIAL_BATCH",
  "INVALID_RESPONSE",
]);

const INVALIDATION_EVENTS = new Set([
  "G1_REVISION_CHANGED",
  "G3_REVISION_CHANGED",
  "G4_REVISION_CHANGED",
  "G5_REVISION_CHANGED",
  "ACTIVE_REROUTE",
  "ORIGIN_MOVED",
  "DESTINATION_EDITED",
  "REMAINING_STOPS_EDITED",
  "ROUTE_PROGRESS_CHANGED",
  "HEADING_CHANGED",
  "OPTIONS_CHANGED",
  "TRAFFIC_CONTEXT_CHANGED",
  "PROVIDER_PROFILE_CHANGED",
  "CLOCK_SESSION_CHANGED",
  "CANCELLED",
  "PROCESS_RESET",
]);

function plainObject(v) {
  return v !== null && typeof v === "object" && !Array.isArray(v);
}

function uniq(v) {
  return [...new Set(v)];
}

function baseResult(comparison_status, evidence_status, reasons = [], extra = {}) {
  return {
    contract_version: DETOUR_CONTRACT_VERSION,
    comparison_status,
    evidence_status,
    detour_seconds: null,
    detour_distance_m: null,
    execution_authorized: false,
    reasons: uniq(reasons),
    ...extra,
  };
}

function unknown(reasons = [], extra = {}) {
  return baseResult(ComparisonStatus.UNKNOWN, EvidenceStatus.UNVERIFIED, reasons, extra);
}
function incomparable(reasons = [], extra = {}) {
  return baseResult(ComparisonStatus.INCOMPARABLE, EvidenceStatus.UNVERIFIED, reasons, extra);
}
function conflict(reasons = [], extra = {}) {
  return baseResult(ComparisonStatus.CONFLICT, EvidenceStatus.CONFLICT, reasons, extra);
}
function stale(reasons = [], extra = {}) {
  return baseResult(ComparisonStatus.STALE, EvidenceStatus.STALE, reasons, extra);
}
function errorResult(reasons = [], extra = {}) {
  return baseResult(ComparisonStatus.ERROR, EvidenceStatus.ERROR, reasons, extra);
}
function pending(reasons = [], extra = {}) {
  return baseResult(ComparisonStatus.PENDING, EvidenceStatus.UNVERIFIED, reasons, extra);
}

function safeInt(v) {
  return Number.isSafeInteger(v);
}

function safeNonnegativeInt(v) {
  return safeInt(v) && v >= 0;
}

function sameArray(a, b) {
  return Array.isArray(a) && Array.isArray(b) && a.length === b.length && a.every((v,i)=>v===b[i]);
}

function routeTotals(route, numericPolicy) {
  if (!plainObject(route)) return { valid:false, reasons:["ROUTE_MISSING"] };
  if (route.duration_unit !== "SECOND" || route.distance_unit !== "METER") {
    return { valid:false, reasons:["ROUTE_UNIT_MISMATCH"] };
  }
  if (!safeNonnegativeInt(route.total_seconds) || !safeNonnegativeInt(route.total_meters)) {
    return { valid:false, reasons:["ROUTE_TOTAL_INVALID"] };
  }
  if (route.total_seconds > Number.MAX_SAFE_INTEGER || route.total_meters > Number.MAX_SAFE_INTEGER) {
    return { valid:false, reasons:["ROUTE_TOTAL_OVERFLOW"] };
  }
  if (Array.isArray(route.sections)) {
    let seconds=0, meters=0;
    for (const section of route.sections) {
      if (!safeNonnegativeInt(section.seconds) || !safeNonnegativeInt(section.meters)) {
        return { valid:false, reasons:["ROUTE_SECTION_INVALID"] };
      }
      seconds += section.seconds;
      meters += section.meters;
      if (!Number.isSafeInteger(seconds) || !Number.isSafeInteger(meters)) {
        return { valid:false, reasons:["ROUTE_SECTION_OVERFLOW"] };
      }
    }
    if (seconds !== route.total_seconds || meters !== route.total_meters) {
      if (!plainObject(numericPolicy) || numericPolicy.approved !== true) {
        return { valid:false, conflict:false, reasons:["TOTAL_SECTION_ROUNDING_POLICY_UNAPPROVED"] };
      }
      const ds=Math.abs(seconds-route.total_seconds);
      const dm=Math.abs(meters-route.total_meters);
      if (
        !safeNonnegativeInt(numericPolicy.allowed_total_section_rounding_seconds) ||
        !safeNonnegativeInt(numericPolicy.allowed_total_section_rounding_meters)
      ) {
        return { valid:false, conflict:false, reasons:["TOTAL_SECTION_ROUNDING_POLICY_UNAPPROVED"] };
      }
      if (
        ds > numericPolicy.allowed_total_section_rounding_seconds ||
        dm > numericPolicy.allowed_total_section_rounding_meters
      ) {
        return { valid:false, conflict:true, reasons:["TOTAL_SECTION_DISCREPANCY"] };
      }
    }
  }
  return { valid:true, reasons:[] };
}

export function validateActiveTrip(active) {
  if (!plainObject(active)) return unknown(["ACTIVE_STATE_MISSING"]);
  if (active.trip_state === "NONE") {
    return baseResult(ComparisonStatus.NOT_APPLICABLE, EvidenceStatus.UNVERIFIED, ["NO_ACTIVE_TRIP_CONFIRMED"]);
  }
  if (active.trip_state !== "ACTIVE") return unknown(["ACTIVE_STATE_UNKNOWN"]);
  const required=[
    "navigation_session_id","trip_id","active_route_id","active_route_revision",
    "route_progress_revision","destination_subject","destination_revision",
    "destination_entrance_id","destination_approach_id","origin_revision",
    "heading_revision","options_revision","vehicle_revision","provider_version",
    "map_version","traffic_context_id","departure_epoch_ms","clock_session_id"
  ];
  const missing=required.filter(k=>active[k]==null || active[k]==="");
  if (missing.length) return unknown(["ACTIVE_SNAPSHOT_INCOMPLETE"]);
  if (active.lineage_proven !== true) return unknown(["ACTIVE_ROUTE_LINEAGE_UNPROVEN"]);
  if (!Array.isArray(active.remaining_stops)) return unknown(["ACTIVE_REMAINING_STOPS_MISSING"]);
  return { valid:true, active, execution_authorized:false, reasons:[] };
}

export function validateBaselineLineage(active, baseline) {
  if (!plainObject(baseline)) return unknown(["BASELINE_MISSING"]);
  if (baseline.route_semantics !== "REMAINING_ACTIVE_ROUTE") {
    return conflict(["BASELINE_NOT_REMAINING_ACTIVE_ROUTE"]);
  }
  if (baseline.lineage_proven !== true) return unknown(["CURRENT_ROUTE_BASELINE_UNPROVEN"]);
  const same=
    baseline.navigation_session_id===active.navigation_session_id &&
    baseline.trip_id===active.trip_id &&
    baseline.active_route_id===active.active_route_id &&
    baseline.active_route_revision===active.active_route_revision &&
    baseline.route_progress_revision===active.route_progress_revision &&
    baseline.origin_revision===active.origin_revision;
  if (!same) return stale(["BASELINE_ACTIVE_REVISION_MISMATCH"]);
  return { valid:true,reasons:[] };
}

export function validateDestinationPreservation(active, via, {
  destinationEquivalenceCertificate=null,
  insertionPolicy=null,
}={}) {
  if (!plainObject(via)) return unknown(["VIA_ROUTE_MISSING"]);
  if (via.complete_route !== true || via.has_station_to_destination_continuation !== true) {
    return conflict(["VIA_ROUTE_INCOMPLETE_TO_FINAL_DESTINATION"]);
  }
  if (via.connected_sections !== true) return conflict(["VIA_SECTIONS_DISCONNECTED"]);
  if (via.target_snap_proven !== true) return unknown(["TARGET_SNAP_EQUIVALENCE_UNPROVEN"]);

  const sameSubject = via.destination_subject===active.destination_subject;
  const sameRevision = via.destination_revision===active.destination_revision;
  const sameEntrance = via.destination_entrance_id===active.destination_entrance_id;
  const sameApproach = via.destination_approach_id===active.destination_approach_id;
  if (!(sameSubject && sameRevision && sameEntrance && sameApproach)) {
    const cert=destinationEquivalenceCertificate;
    if (!(plainObject(cert) && cert.approved===true && cert.covers_original_constraints===true)) {
      return conflict(["FINAL_DESTINATION_OR_APPROACH_CHANGED"]);
    }
  }
  if (!sameArray(via.remaining_stops,active.remaining_stops)) {
    return conflict(["REMAINING_STOPS_NOT_PRESERVED"]);
  }
  if (
    !plainObject(insertionPolicy) ||
    insertionPolicy.approved!==true ||
    insertionPolicy.allowed_index!==0 ||
    via.insertion_index!==0
  ) return unknown(["VIA_INSERTION_POLICY_UNQUALIFIED"]);
  if (via.station_target_type!=="G4_VEHICLE_ENTRANCE") return unknown(["STATION_TARGET_NOT_QUALIFIED_ENTRANCE"]);
  if (via.station_ingress_qualified!==true) return unknown(["STATION_INGRESS_UNQUALIFIED"]);
  if (via.station_egress_qualified!==true) return unknown(["STATION_EGRESS_UNQUALIFIED"]);
  if (via.illegal_maneuver===true || via.opposite_carriageway===true) return conflict(["VIA_ACCESS_OR_DIRECTION_CONFLICT"]);
  return { valid:true,reasons:[] };
}

function contextKey(c) {
  if (!plainObject(c)) return null;
  const keys=[
    "provider","api","decoder_version","profile_version","routing_engine_version",
    "map_version","traffic_mode","traffic_context_id","departure_epoch_ms","priority",
    "toll_option","highway_option","avoid_option","road_event_mode","vehicle_type",
    "vehicle_restriction_revision","fuel_type","hipass_mode","heading_revision",
    "origin_revision","alternatives_mode"
  ];
  if (keys.some(k=>c[k]==null || c[k]==="")) return null;
  return keys.map(k=>k+"="+String(c[k])).join("|");
}

export function compareRouteContext(baselineContext, viaContext, equivalenceCertificate=null) {
  const a=contextKey(baselineContext), b=contextKey(viaContext);
  if (!a || !b) return incomparable(["ROUTE_CONTEXT_DEFAULT_OR_FIELD_UNQUALIFIED"]);
  if (a===b) {
    if (
      baselineContext.context_authority_proven!==true ||
      viaContext.context_authority_proven!==true
    ) return unknown(["TRAFFIC_CONTEXT_AUTHORITY_UNPROVEN"]);
    return { comparable:true,reasons:[] };
  }
  if (
    plainObject(equivalenceCertificate) &&
    equivalenceCertificate.approved===true &&
    equivalenceCertificate.covers_full_context===true
  ) return { comparable:true,reasons:[] };
  return incomparable(["ROUTE_CONTEXT_INCOMPARABLE"]);
}

export function evaluateRouteFreshness(route, now, policy, {allowSynthetic=false}={}) {
  if (
    !plainObject(policy) ||
    policy.approved!==true ||
    (policy.origin==="SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["ROUTE_FRESHNESS_POLICY_UNAPPROVED"]);
  if (
    !safeNonnegativeInt(policy.max_source_age_ms) ||
    !safeNonnegativeInt(policy.max_retrieval_age_ms)
  ) return unknown(["ROUTE_FRESHNESS_NUMERIC_POLICY_UNQUALIFIED"]);
  if (!plainObject(route) || !safeInt(route.source_time_epoch_ms) || !safeInt(route.retrieved_at_epoch_ms) || !safeInt(route.received_elapsed_ms)) {
    return unknown(["ROUTE_TIME_EVIDENCE_MISSING"]);
  }
  if (!plainObject(now) || !safeInt(now.epoch_ms) || !safeInt(now.elapsed_ms) || !now.clock_session_id) {
    return unknown(["CLOCK_MAPPING_UNQUALIFIED"]);
  }
  if (route.clock_session_id!==now.clock_session_id) return unknown(["CLOCK_SESSION_MISMATCH"]);
  if (now.elapsed_ms < route.received_elapsed_ms) return stale(["MONOTONIC_TIME_REVERSED"]);
  if (route.source_time_proven!==true) return unknown(["RETRIEVAL_NOT_SOURCE_TIME"]);
  const deadlines=[
    route.source_time_epoch_ms+policy.max_source_age_ms,
    route.retrieved_at_epoch_ms+policy.max_retrieval_age_ms,
    route.deadline_epoch_ms,
    policy.valid_until_epoch_ms,
  ].filter(safeInt);
  if (deadlines.length<3) return unknown(["ROUTE_DEADLINE_UNKNOWN"]);
  const deadline=Math.min(...deadlines);
  if (now.epoch_ms>=deadline) return stale(["ROUTE_STALE"],{deadline_epoch_ms:deadline});
  return {fresh:true,status:EvidenceStatus.VERIFIED,deadline_epoch_ms:deadline,reasons:[]};
}

export function conservativeDeltaBounds(baselineBounds, viaBounds) {
  if (
    !plainObject(baselineBounds) || !plainObject(viaBounds) ||
    !Number.isFinite(baselineBounds.low) || !Number.isFinite(baselineBounds.high) ||
    !Number.isFinite(viaBounds.low) || !Number.isFinite(viaBounds.high) ||
    baselineBounds.high<baselineBounds.low || viaBounds.high<viaBounds.low
  ) return null;
  return {
    low: viaBounds.low-baselineBounds.high,
    high: viaBounds.high-baselineBounds.low,
  };
}

export function evaluateDetour({
  active,
  baseline,
  via,
  baselineContext,
  viaContext,
  live=false,
  allowSynthetic=false,
  routeProfile=null,
  freshnessPolicy=null,
  uncertaintyPolicy=null,
  numericPolicy=null,
  now=null,
  destinationEquivalenceCertificate=null,
  insertionPolicy=null,
}={}) {
  if (live && LIVE_DETOUR_REGISTRY.enabled!==true) return unknown(["APPROVED_DETOUR_REGISTRY_EMPTY"]);
  if (!live && !allowSynthetic) return unknown(["SYNTHETIC_DETOUR_CONTEXT_NOT_ALLOWED"]);

  const activeResult=validateActiveTrip(active);
  if (activeResult.comparison_status===ComparisonStatus.NOT_APPLICABLE) return activeResult;
  if (activeResult.valid!==true) return activeResult;

  if (
    !plainObject(routeProfile) || routeProfile.approved!==true ||
    (routeProfile.origin==="SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["ROUTE_PROFILE_UNAPPROVED"]);

  const lineage=validateBaselineLineage(active,baseline);
  if (lineage.valid!==true) return lineage;

  if (baseline?.status==="TIMEOUT" || via?.status==="TIMEOUT") return errorResult(["ROUTE_TIMEOUT"]);
  if (baseline?.status==="AUTH_ERROR" || via?.status==="AUTH_ERROR") return errorResult(["ROUTE_AUTH_ERROR"]);
  if (baseline?.status==="QUOTA_ERROR" || via?.status==="QUOTA_ERROR") return errorResult(["ROUTE_QUOTA_ERROR"]);
  if (baseline?.status==="NETWORK_ERROR" || via?.status==="NETWORK_ERROR") return errorResult(["ROUTE_NETWORK_ERROR"]);
  if (baseline?.status!=="SUCCESS" || via?.status!=="SUCCESS") return errorResult(["ROUTE_PAIR_INCOMPLETE"]);

  const preservation=validateDestinationPreservation(active,via,{destinationEquivalenceCertificate,insertionPolicy});
  if (preservation.valid!==true) return preservation;

  const context=compareRouteContext(baselineContext,viaContext,routeProfile.context_equivalence_certificate ?? null);
  if (context.comparable!==true) return context;

  if (baseline.pair_generation!==via.pair_generation) return stale(["PAIR_GENERATION_MISMATCH"]);
  if (baseline.comparison_generation!==via.comparison_generation) return stale(["COMPARISON_GENERATION_MISMATCH"]);

  const bf=evaluateRouteFreshness(baseline,now,freshnessPolicy,{allowSynthetic});
  if (bf.status!==EvidenceStatus.VERIFIED) return bf;
  const vf=evaluateRouteFreshness(via,now,freshnessPolicy,{allowSynthetic});
  if (vf.status!==EvidenceStatus.VERIFIED) return vf;

  const bt=routeTotals(baseline,numericPolicy);
  const vt=routeTotals(via,numericPolicy);
  if (!bt.valid || !vt.valid) {
    if (bt.conflict || vt.conflict) return conflict(uniq([...(bt.reasons??[]),...(vt.reasons??[])]));
    return unknown(uniq([...(bt.reasons??[]),...(vt.reasons??[])]));
  }

  const detourSeconds=via.total_seconds-baseline.total_seconds;
  const detourMeters=via.total_meters-baseline.total_meters;
  if (!Number.isSafeInteger(detourSeconds) || !Number.isSafeInteger(detourMeters)) {
    return conflict(["DETOUR_ARITHMETIC_OVERFLOW"]);
  }
  if (detourSeconds<0 || detourMeters<0) {
    return baseResult(
      ComparisonStatus.NEGATIVE_DELTA_REVIEW_REQUIRED,
      EvidenceStatus.UNVERIFIED,
      ["NEGATIVE_DELTA_REVIEW_REQUIRED"],
      {detour_seconds:detourSeconds,detour_distance_m:detourMeters},
    );
  }

  if (
    !plainObject(uncertaintyPolicy) ||
    uncertaintyPolicy.approved!==true ||
    (uncertaintyPolicy.origin==="SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["DETOUR_UNCERTAINTY_POLICY_UNAPPROVED"],{detour_seconds:detourSeconds,detour_distance_m:detourMeters});
  if (uncertaintyPolicy.claim_scope!=="DRIVE_ONLY_REMAINING_ROUTE") {
    return unknown(["DETOUR_CLAIM_SCOPE_MISMATCH"],{detour_seconds:detourSeconds,detour_distance_m:detourMeters});
  }

  const secondsBounds=conservativeDeltaBounds(baseline.uncertainty_seconds,via.uncertainty_seconds);
  const metersBounds=conservativeDeltaBounds(baseline.uncertainty_meters,via.uncertainty_meters);
  if (!secondsBounds || !metersBounds) {
    return unknown(["DETOUR_UNCERTAINTY_BOUNDS_MISSING"],{detour_seconds:detourSeconds,detour_distance_m:detourMeters});
  }

  const deadline=Math.min(bf.deadline_epoch_ms,vf.deadline_epoch_ms);
  return {
    contract_version:DETOUR_CONTRACT_VERSION,
    comparison_status:ComparisonStatus.QUALIFIED_ESTIMATE,
    evidence_status:EvidenceStatus.VERIFIED,
    detour_seconds:detourSeconds,
    detour_distance_m:detourMeters,
    detour_seconds_bounds:secondsBounds,
    detour_distance_m_bounds:metersBounds,
    deadline_epoch_ms:deadline,
    pair_generation:baseline.pair_generation,
    comparison_generation:baseline.comparison_generation,
    execution_authorized:false,
    reasons:[],
  };
}

export function evaluateHardDetourCeiling(assessment, {max_seconds=null,max_meters=null}={}) {
  if (assessment?.comparison_status!==ComparisonStatus.QUALIFIED_ESTIMATE || assessment?.evidence_status!==EvidenceStatus.VERIFIED) {
    return unknown(["DETOUR_NOT_QUALIFIED"]);
  }
  const checks=[];
  if (max_seconds!=null) {
    if (!safeNonnegativeInt(max_seconds)) return unknown(["DETOUR_CEILING_INVALID"]);
    checks.push(assessment.detour_seconds_bounds.high<=max_seconds);
  }
  if (max_meters!=null) {
    if (!safeNonnegativeInt(max_meters)) return unknown(["DETOUR_CEILING_INVALID"]);
    checks.push(assessment.detour_distance_m_bounds.high<=max_meters);
  }
  if (!checks.length) return unknown(["DETOUR_CEILING_MISSING"]);
  return {
    status:EvidenceStatus.VERIFIED,
    satisfied:checks.every(Boolean),
    execution_authorized:false,
    reasons:[],
  };
}

export function preFuelPrefixForReachability(via) {
  if (!plainObject(via) || !safeNonnegativeInt(via.pre_fuel_prefix_seconds) || !safeNonnegativeInt(via.pre_fuel_prefix_meters)) {
    return {qualified:false,reasons:["PRE_FUEL_PREFIX_MISSING"]};
  }
  return {
    qualified:true,
    seconds:via.pre_fuel_prefix_seconds,
    meters:via.pre_fuel_prefix_meters,
    reasons:[],
  };
}

export function invalidateDetourBundle(bundle,event) {
  if (!plainObject(bundle)) return {active:false,consent_valid:false,reasons:["BUNDLE_MISSING"]};
  if (event==="REFRESH_STARTED") return {...bundle,active:false,pending:true,consent_valid:false,reasons:["REFRESH_INVALIDATES_CONSENT"]};
  if (event==="REFRESH_COMPLETED_SAME_TOTALS") return {...bundle,active:false,pending:false,consent_valid:false,new_generation:true,reasons:["NEW_PAIR_GENERATION_REQUIRES_NEW_CONSENT"]};
  if (INVALIDATION_EVENTS.has(event)) return {...bundle,active:false,consent_valid:false,reasons:["DETOUR_BUNDLE_INVALIDATED"]};
  return {...bundle,active:false,consent_valid:false,reasons:["UNKNOWN_INVALIDATION_EVENT"]};
}

export function evaluateCandidateCoverage({
  complete,
  sameBaselineCohort,
  pendingCount=0,
  failureCount=0,
  unknownCount=0,
  candidateIds=[],
}={}) {
  if (
    complete!==true || sameBaselineCohort!==true ||
    pendingCount!==0 || failureCount!==0 || unknownCount!==0
  ) {
    return {complete:false,status:EvidenceStatus.UNVERIFIED,execution_authorized:false,reasons:["DETOUR_COVERAGE_INCOMPLETE"]};
  }
  if (!Array.isArray(candidateIds) || new Set(candidateIds).size!==candidateIds.length) {
    return {complete:false,status:EvidenceStatus.UNVERIFIED,execution_authorized:false,reasons:["DETOUR_COVERAGE_IDS_INVALID"]};
  }
  return {complete:true,status:EvidenceStatus.VERIFIED,execution_authorized:false,reasons:[]};
}

export function rankLeastDetour(entries,{coverage,objective="LEAST_ADDED_TIME"}={}) {
  if (coverage?.status!==EvidenceStatus.VERIFIED || coverage?.complete!==true) {
    return {state:"UNKNOWN",winner:null,tied_subjects:[],execution_authorized:false,reasons:["COMPLETE_DETOUR_COVERAGE_REQUIRED"]};
  }
  if (!Array.isArray(entries) || !entries.length) {
    return {state:"NO_ELIGIBLE_CANDIDATE",winner:null,tied_subjects:[],execution_authorized:false,reasons:[]};
  }
  if (entries.some(e=>e.assessment?.comparison_status!==ComparisonStatus.QUALIFIED_ESTIMATE)) {
    return {state:"UNKNOWN",winner:null,tied_subjects:[],execution_authorized:false,reasons:["DETOUR_METRIC_UNQUALIFIED"]};
  }
  if (!["LEAST_ADDED_TIME","LEAST_ADDED_DISTANCE"].includes(objective)) {
    return {state:"UNKNOWN",winner:null,tied_subjects:[],execution_authorized:false,reasons:["DETOUR_OBJECTIVE_UNQUALIFIED"]};
  }

  const first=objective==="LEAST_ADDED_TIME"?"detour_seconds":"detour_distance_m";
  const second=objective==="LEAST_ADDED_TIME"?"detour_distance_m":"detour_seconds";
  let min=Math.min(...entries.map(e=>e.assessment[first]));
  let tied=entries.filter(e=>e.assessment[first]===min);
  if (tied.length>1) {
    min=Math.min(...tied.map(e=>e.assessment[second]));
    tied=tied.filter(e=>e.assessment[second]===min);
  }
  tied.sort((a,b)=>String(a.subject).localeCompare(String(b.subject)));
  return {
    state:"SCOPED_MINIMUM",
    winner:tied[0],
    tied_subjects:tied.map(e=>e.subject),
    execution_authorized:false,
    reasons:tied.length>1?["DETERMINISTIC_DISPLAY_ORDER_ONLY"]:[],
  };
}

export function robustCompareIntervals(a,b,metric="seconds") {
  const key=metric==="meters"?"detour_distance_m_bounds":"detour_seconds_bounds";
  const x=a?.[key], y=b?.[key];
  if (!plainObject(x)||!plainObject(y)) return {state:"UNKNOWN",reasons:["UNCERTAINTY_INTERVAL_MISSING"]};
  if (x.high<y.low) return {state:"A_ROBUSTLY_LOWER",reasons:[]};
  if (y.high<x.low) return {state:"B_ROBUSTLY_LOWER",reasons:[]};
  return {state:"OVERLAP_UNRESOLVED",reasons:["UNCERTAINTY_INTERVALS_OVERLAP"]};
}

export function priceDetourTradeoff(entries,preference=null) {
  const vectors=(Array.isArray(entries)?entries:[]).map(e=>({
    subject:e.subject,
    price:e.price?.amount_decimal??null,
    detour_seconds:e.detour?.detour_seconds??null,
    detour_distance_m:e.detour?.detour_distance_m??null,
  }));
  if (!preference) return {state:"PREFERENCE_REQUIRED",vectors,winner:null,execution_authorized:false,reasons:["NO_ARBITRARY_WEIGHTED_SCORE"]};
  return {state:"PREFERENCE_NOT_IMPLEMENTED_OFFLINE",vectors,winner:null,execution_authorized:false,reasons:["EXPLICIT_PREFERENCE_CONTRACT_REQUIRED"]};
}

export function atomicExecutionRecheck(checks) {
  if (!plainObject(checks)) return {allowed:false,execution_authorized:false,reasons:["ATOMIC_RECHECK_MISSING"]};
  const required=[
    "request_revision","objective_revision","fuel_revision","range_revision",
    "trip_revision","route_progress_revision","destination_revision",
    "origin_revision","heading_revision","options_revision","vehicle_revision",
    "traffic_revision","g4_revision","pair_generation","g1_revision",
    "g3_revision","g5_revision","ranking_revision","proposal_revision",
    "consent_revision","clock_session_revision"
  ];
  const ok=required.every(k=>checks[k]?.snapshot===checks[k]?.current && checks[k]?.snapshot!=null);
  const fresh=checks.deadlines_fresh===true && checks.refresh_in_progress!==true;
  return {
    allowed:false,
    execution_authorized:false,
    reasons:ok&&fresh?["OFFLINE_CORE_NEVER_EXECUTES"]:["ATOMIC_RECHECK_MISMATCH"],
  };
}

export function sanitizeDetourError(errorLike) {
  const code=SAFE_ERROR_CODES.has(errorLike?.code)?errorLike.code:"PROVIDER_ERROR";
  return {code,message:"Detour route evidence unavailable ("+code+").",retryable:false};
}

export function normalizeTrustedDetourObservation(raw,{trustedAdapter=false,sourceKind="SYNTHETIC_TEST"}={}) {
  if (!trustedAdapter) return {trusted:false,source_kind:"UNTRUSTED",authority_verified:false,reasons:["CALLER_CANNOT_ASSERT_ROUTE_AUTHORITY"]};
  return {
    trusted:true,
    source_kind:sourceKind,
    authority_verified:sourceKind==="AUTHENTICATED_PROVIDER",
    record:raw,
    reasons:[],
  };
}
