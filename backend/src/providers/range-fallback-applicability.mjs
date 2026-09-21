export const RANGE_FALLBACK_POLICY_VERSION = "fuel-range-fallback-applicability.v1";

export const RangeFallbackStatus = Object.freeze({
  ELIGIBLE_DIAGNOSTIC: "ELIGIBLE_DIAGNOSTIC",
  BLOCKED: "BLOCKED",
  EXCLUDED: "EXCLUDED",
});

const REQUIRED_EVIDENCE = Object.freeze([
  "REAL_PLACE",
  "FEATURE_MATCH",
  "IDENTITY",
  "ROUTE",
]);

function isObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function unique(values) {
  return [...new Set(values)];
}

function baseDecision(status, reasons, extra = {}) {
  return {
    contract_version: RANGE_FALLBACK_POLICY_VERSION,
    status,
    reasons: unique(reasons),
    diagnostic_proposal_eligible: false,
    consent_eligible: false,
    execution_authorized: false,
    ...extra,
  };
}

function blocked(reasons, extra = {}) {
  return baseDecision(RangeFallbackStatus.BLOCKED, reasons, extra);
}

function excluded(reasons, extra = {}) {
  return baseDecision(RangeFallbackStatus.EXCLUDED, reasons, extra);
}

function evidenceSatisfied(record) {
  return isObject(record) && record.status === "VERIFIED" && record.satisfied === true;
}

function validPositiveFinite(value) {
  return Number.isFinite(value) && value > 0;
}

function validateCurrentReport(report) {
  const reasons = [];
  if (!isObject(report)) return ["RANGE_REPORT_MISSING"];
  if (report.source !== "USER_REPORTED") reasons.push("RANGE_SOURCE_UNSUPPORTED");
  if (report.confirmed !== true) reasons.push("RANGE_REPORT_NOT_CONFIRMED");
  if (report.current_request !== true) reasons.push("RANGE_REPORT_NOT_CURRENT_REQUEST");
  if (report.recalled === true) reasons.push("RANGE_REPORT_RECALLED");
  if (report.nonnumeric === true) reasons.push("RANGE_REPORT_NONNUMERIC");
  if (!validPositiveFinite(report.normalized_m)) reasons.push("RANGE_REPORT_DISTANCE_INVALID");
  if (!Number.isInteger(report.revision) || report.revision < 1) reasons.push("RANGE_REPORT_REVISION_INVALID");
  return reasons;
}

function validateRoute(route, report, contextGeneration) {
  const reasons = [];
  if (!isObject(route)) return ["ROUTE_MISSING"];
  if (!validPositiveFinite(route.driving_distance_m)) reasons.push("ROUTE_DISTANCE_INVALID");
  if (!route.station_subject_id) reasons.push("ROUTE_STATION_BINDING_MISSING");
  if (route.report_revision !== report.revision) reasons.push("ROUTE_REPORT_REVISION_MISMATCH");
  if (route.context_generation !== contextGeneration) reasons.push("ROUTE_CONTEXT_GENERATION_MISMATCH");
  if (route.fresh !== true) reasons.push("ROUTE_NOT_FRESH");
  if (route.directed_to_qualified_entrance !== true) reasons.push("ROUTE_ENTRANCE_UNQUALIFIED");
  return reasons;
}

function classifyExistingReachability(record) {
  if (!isObject(record)) return { kind: "UNKNOWN", reasons: [] };
  if (record.status === "CONFLICT") return { kind: "EXCLUDE", reasons: ["G1_REACHABILITY_CONFLICT"] };
  if (record.status === "VERIFIED" && record.state === "NOT_SUPPORTED_BY_ESTIMATE") {
    return { kind: "EXCLUDE", reasons: ["G1_VERIFIED_NOT_SUPPORTED"] };
  }
  if (
    record.status === "VERIFIED" &&
    record.state === "SUPPORTED_BY_ESTIMATE" &&
    record.satisfied === true
  ) {
    return { kind: "STRICT", reasons: ["STRICT_REACHABILITY_AVAILABLE"] };
  }
  return { kind: "UNKNOWN", reasons: [] };
}

export function evaluateRangeFallbackApplicability(input) {
  if (!isObject(input)) return blocked(["INPUT_INVALID"]);
  if (
    input.policy_version !== RANGE_FALLBACK_POLICY_VERSION ||
    input.policy_certified !== true
  ) {
    return blocked(["POLICY_VERSION_UNSUPPORTED"]);
  }
  if (input.client_policy_supported !== true || input.flags_present !== true) {
    return blocked(["CLIENT_OR_POLICY_CONTROL_UNSUPPORTED"]);
  }

  const context = isObject(input.context) ? input.context : {};
  if (context.flow_kind !== "STANDALONE") {
    return blocked(["ORDINARY_FALLBACK_NOT_APPLICABLE"]);
  }
  if (
    context.urgent === true ||
    context.low_fuel_warning === true ||
    context.warning_or_unsupported_scope === true
  ) {
    return blocked(["URGENT_WARNING_OR_UNSUPPORTED_CONTEXT"]);
  }
  if (context.active_trip_state !== "ABSENT") {
    return blocked(["ACTIVE_TRIP_BRANCH_REQUIRED"]);
  }
  if (
    context.price_constrained === true ||
    context.cheapest_requested === true ||
    context.ceiling_requested === true
  ) {
    return blocked(["PRICE_CONSTRAINED_BRANCH_REQUIRED"]);
  }
  if (context.reserve_assumes_successful_purchase === true) {
    return blocked(["RESERVE_ASSUMES_SUCCESSFUL_PURCHASE"]);
  }

  const requirements = isObject(input.requirements) ? input.requirements : {};
  if (
    requirements.reachability === true ||
    requirements.affirmative_reachability === true
  ) {
    return blocked(["AFFIRMATIVE_REACHABILITY_REQUIRES_FULL_G1"]);
  }

  const reportReasons = validateCurrentReport(input.report);
  if (reportReasons.length > 0) return blocked(reportReasons);

  const evidence = isObject(input.mandatory_evidence)
    ? input.mandatory_evidence
    : {};
  const missing = REQUIRED_EVIDENCE.filter(
    (key) => !evidenceSatisfied(evidence[key]),
  );
  if (missing.length > 0) {
    return blocked(missing.map((key) => `MANDATORY_${key}_NOT_VERIFIED`));
  }

  const existing = classifyExistingReachability(input.reachability);
  if (existing.kind === "EXCLUDE") return excluded(existing.reasons);
  if (existing.kind === "STRICT") {
    return blocked(existing.reasons, { strict_reachability_available: true });
  }

  const contextGeneration = input.context_generation;
  if (!Number.isInteger(contextGeneration) || contextGeneration < 0) {
    return blocked(["CONTEXT_GENERATION_INVALID"]);
  }

  const routeReasons = validateRoute(
    input.route,
    input.report,
    contextGeneration,
  );
  if (routeReasons.length > 0) return blocked(routeReasons);

  const routeDistance = input.route.driving_distance_m;
  const reportedDte = input.report.normalized_m;

  if (routeDistance > reportedDte) {
    return excluded(["OUTSIDE_USER_REPORTED_DTE"], {
      within_user_reported_dte: false,
      reported_dte_m: reportedDte,
      route_distance_m: routeDistance,
      physical_unreachable_claim: false,
    });
  }

  return {
    contract_version: RANGE_FALLBACK_POLICY_VERSION,
    status: RangeFallbackStatus.ELIGIBLE_DIAGNOSTIC,
    reasons: [],
    diagnostic_proposal_eligible: true,
    within_user_reported_dte: true,
    reported_dte_m: reportedDte,
    route_distance_m: routeDistance,
    reachability_state: "UNKNOWN",
    reachability_verified: false,
    disclosures_required: [
      "DTE_IS_ESTIMATE",
      "ACTUAL_REACHABILITY_NOT_VERIFIED",
    ],
    ranking_objective: "SHORTEST_DRIVING_ETA_DISTANCE",
    consent_eligible: false,
    execution_authorized: false,
  };
}

export function evaluateRangeFallbackDisclosure(decision, receipt) {
  if (
    !isObject(decision) ||
    decision.contract_version !== RANGE_FALLBACK_POLICY_VERSION
  ) {
    return blocked(["DECISION_VERSION_INVALID"]);
  }
  if (decision.status !== RangeFallbackStatus.ELIGIBLE_DIAGNOSTIC) {
    return blocked(["DECISION_NOT_DISCLOSABLE"]);
  }
  if (
    !isObject(receipt) ||
    receipt.delivered !== true ||
    receipt.interrupted === true
  ) {
    return blocked(["DISCLOSURE_NOT_COMPLETELY_DELIVERED"]);
  }

  const expected = [...decision.disclosures_required].sort();
  const delivered = Array.isArray(receipt.disclosures)
    ? [...new Set(receipt.disclosures)].sort()
    : [];
  if (JSON.stringify(expected) !== JSON.stringify(delivered)) {
    return blocked(["DISCLOSURE_SET_MISMATCH"]);
  }

  for (const key of [
    "generation",
    "report_revision",
    "route_revision",
    "identity_revision",
    "policy_revision",
  ]) {
    if (
      receipt[key] === undefined ||
      receipt[key] === null ||
      receipt[key] === ""
    ) {
      return blocked(["DISCLOSURE_REVISION_BINDING_MISSING"]);
    }
  }

  return {
    contract_version: RANGE_FALLBACK_POLICY_VERSION,
    status: RangeFallbackStatus.ELIGIBLE_DIAGNOSTIC,
    reasons: [],
    diagnostic_proposal_eligible: true,
    disclosures_required: expected,
    consent_eligible: true,
    disclosure_receipt: {
      generation: receipt.generation,
      report_revision: receipt.report_revision,
      route_revision: receipt.route_revision,
      identity_revision: receipt.identity_revision,
      policy_revision: receipt.policy_revision,
      operating_revision: receipt.operating_revision ?? null,
      disclosures: delivered,
    },
    execution_authorized: false,
  };
}

export function evaluateRangeFallbackConfirmation(
  disclosureDecision,
  confirmation,
) {
  if (
    !isObject(disclosureDecision) ||
    disclosureDecision.consent_eligible !== true
  ) {
    return blocked(["DISCLOSURE_CONSENT_NOT_ELIGIBLE"]);
  }
  if (
    !isObject(confirmation) ||
    confirmation.explicit !== true ||
    confirmation.accepted !== true
  ) {
    return blocked(["EXPLICIT_CONFIRMATION_REQUIRED"]);
  }

  const receipt = disclosureDecision.disclosure_receipt;
  for (const key of [
    "generation",
    "report_revision",
    "route_revision",
    "identity_revision",
    "policy_revision",
    "operating_revision",
  ]) {
    if ((confirmation[key] ?? null) !== (receipt[key] ?? null)) {
      return blocked(["CONFIRMATION_REVISION_MISMATCH"]);
    }
  }

  return {
    contract_version: RANGE_FALLBACK_POLICY_VERSION,
    status: RangeFallbackStatus.ELIGIBLE_DIAGNOSTIC,
    reasons: [],
    confirmation_accepted_offline: true,
    execution_authorized: false,
  };
}

export function rangeFallbackInvalidated(previous, current) {
  if (!isObject(previous) || !isObject(current)) return true;
  if (
    current.restart === true ||
    current.cancelled === true ||
    current.new_request === true
  ) {
    return true;
  }

  const keys = [
    "generation",
    "report_revision",
    "route_revision",
    "identity_revision",
    "operating_revision",
    "policy_revision",
    "backend_revision",
    "session_id",
  ];
  return keys.some(
    (key) => (previous[key] ?? null) !== (current[key] ?? null),
  );
}

export function defaultOfflineRangeFallbackPolicy() {
  return Object.freeze({
    contract_version: RANGE_FALLBACK_POLICY_VERSION,
    live_enabled: false,
    diagnostic_only: true,
    execution_authorized: false,
  });
}
