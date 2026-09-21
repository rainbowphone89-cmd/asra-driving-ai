export const OPERATING_APPLICABILITY_POLICY_VERSION = "fuel-operating-applicability.v1";

export const ApplicabilityStatus = Object.freeze({
  ELIGIBLE_DIAGNOSTIC: "ELIGIBLE_DIAGNOSTIC",
  BLOCKED: "BLOCKED",
  HOLD_EXCLUDE: "HOLD_EXCLUDE",
});

export const OperatingPredicateState = Object.freeze({
  OPEN: "OPEN",
  CLOSED: "CLOSED",
  UNKNOWN: "UNKNOWN",
});

export const OperatingEvidenceStatus = Object.freeze({
  VERIFIED: "VERIFIED",
  UNVERIFIED: "UNVERIFIED",
  STALE: "STALE",
  CONFLICT: "CONFLICT",
});

const MANDATORY_EVIDENCE = Object.freeze([
  "REAL_PLACE",
  "FEATURE_MATCH",
  "RANGE_INPUT",
  "DRIVING_ETA",
  "REACHABILITY",
  "IDENTITY",
  "ROUTE",
]);

const ALLOWED_OPTIONAL_FAILURES = new Set(["TIMEOUT", "SOURCE_UNAVAILABLE", "NETWORK_ERROR"]);
const WHOLE_FLOW_FAILURES = new Set(["AUTH_DENIED", "AUTH_MISSING", "RIGHTS_DENIED", "CONTROL_UNAVAILABLE", "POLICY_UNAVAILABLE"]);

function isObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function unique(values) {
  return [...new Set(values)];
}

function blocked(reasons, extra = {}) {
  return {
    contract_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    status: ApplicabilityStatus.BLOCKED,
    reasons: unique(reasons),
    required_predicates: [],
    disclosures_required: [],
    consent_eligible: false,
    diagnostic_proposal_eligible: false,
    execution_authorized: false,
    ...extra,
  };
}

function hold(reasons, extra = {}) {
  return {
    contract_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    status: ApplicabilityStatus.HOLD_EXCLUDE,
    reasons: unique(reasons),
    required_predicates: [],
    disclosures_required: [],
    consent_eligible: false,
    diagnostic_proposal_eligible: false,
    execution_authorized: false,
    ...extra,
  };
}

function predicateRecord(record) {
  if (!isObject(record)) {
    return {
      state: OperatingPredicateState.UNKNOWN,
      status: OperatingEvidenceStatus.UNVERIFIED,
      subject_match: false,
    };
  }
  return {
    state: Object.values(OperatingPredicateState).includes(record.state) ? record.state : OperatingPredicateState.UNKNOWN,
    status: Object.values(OperatingEvidenceStatus).includes(record.status) ? record.status : OperatingEvidenceStatus.UNVERIFIED,
    subject_match: record.subject_match !== false,
    unresolved_negative_history: record.unresolved_negative_history === true,
    negative_history_continuity_lost: record.negative_history_continuity_lost === true,
    qualified_negative: record.qualified_negative === true,
    source_failure: record.source_failure ?? null,
    source_optional: record.source_optional !== false,
    failure_isolated: record.failure_isolated === true,
  };
}

function evidenceSatisfied(record) {
  return isObject(record) && record.status === "VERIFIED" && record.satisfied === true;
}

function classifyPredicate(name, raw, required) {
  const record = predicateRecord(raw);

  if (!record.subject_match) {
    return { name, record, disposition: "IGNORE_SCOPE_MISMATCH", reasons: ["OPERATING_SUBJECT_SCOPE_MISMATCH"] };
  }
  if (record.status === OperatingEvidenceStatus.CONFLICT) {
    return { name, record, disposition: "HOLD", reasons: [`${name}_CONFLICT`] };
  }
  if (record.unresolved_negative_history || record.negative_history_continuity_lost) {
    return { name, record, disposition: "HOLD", reasons: [`${name}_NEGATIVE_HISTORY_UNRESOLVED`] };
  }
  if (record.qualified_negative || (record.status === OperatingEvidenceStatus.VERIFIED && record.state === OperatingPredicateState.CLOSED)) {
    return { name, record, disposition: "EXCLUDE", reasons: [`${name}_QUALIFIED_CLOSED`] };
  }
  if (record.status === OperatingEvidenceStatus.VERIFIED && record.state === OperatingPredicateState.OPEN) {
    return { name, record, disposition: "OPEN", reasons: [] };
  }

  if (record.source_failure) {
    if (WHOLE_FLOW_FAILURES.has(record.source_failure)) {
      return { name, record, disposition: "BLOCK", reasons: [`${name}_${record.source_failure}`] };
    }
    if (!(record.source_optional && record.failure_isolated && ALLOWED_OPTIONAL_FAILURES.has(record.source_failure))) {
      return { name, record, disposition: "BLOCK", reasons: [`${name}_OPTIONAL_FAILURE_NOT_ISOLATED`] };
    }
  }

  if (required) {
    return { name, record, disposition: "BLOCK", reasons: [`${name}_REQUIRED_BUT_NOT_VERIFIED_OPEN`] };
  }

  return {
    name,
    record,
    disposition: "DISCLOSE_UNKNOWN",
    reasons: record.status === OperatingEvidenceStatus.STALE ? [`${name}_STALE`] : [`${name}_UNKNOWN`],
  };
}

export function evaluateOperatingApplicability(input) {
  if (!isObject(input)) return blocked(["INPUT_INVALID"]);
  if (input.policy_version !== OPERATING_APPLICABILITY_POLICY_VERSION || input.policy_certified !== true) {
    return blocked(["POLICY_VERSION_UNSUPPORTED"]);
  }
  if (input.client_policy_supported !== true || input.flags_present !== true) {
    return blocked(["CLIENT_OR_POLICY_CONTROL_UNSUPPORTED"]);
  }

  const context = isObject(input.context) ? input.context : {};
  if (context.flow_kind !== "STANDALONE") return blocked(["ORDINARY_EXCEPTION_NOT_APPLICABLE"]);
  if (context.urgent === true || context.warning_or_unsupported_scope === true) return blocked(["URGENT_OR_UNSUPPORTED_CONTEXT"]);
  if (context.active_trip_state !== "ABSENT") return blocked(["ACTIVE_TRIP_BRANCH_REQUIRED"]);
  if (context.price_constrained === true || context.cheapest_requested === true || context.ceiling_requested === true) {
    return blocked(["PRICE_CONSTRAINED_BRANCH_REQUIRED"]);
  }
  if (context.reserve_assumes_successful_purchase === true) return blocked(["RESERVE_ASSUMES_SUCCESSFUL_PURCHASE"]);

  const evidence = isObject(input.mandatory_evidence) ? input.mandatory_evidence : {};
  const missing = MANDATORY_EVIDENCE.filter((key) => !evidenceSatisfied(evidence[key]));
  if (missing.length > 0) return blocked(missing.map((key) => `MANDATORY_${key}_NOT_VERIFIED`));

  const req = isObject(input.requirements) ? input.requirements : {};
  const nowRequired = req.open_now === true || req.validated_extra_open_now === true;
  const arrivalRequired = req.open_at_arrival === true || req.validated_extra_open_at_arrival === true;

  const now = classifyPredicate("OPEN_NOW", input.operating?.open_now, nowRequired);
  const arrival = classifyPredicate("OPEN_AT_ARRIVAL", input.operating?.open_at_arrival, arrivalRequired);

  for (const result of [now, arrival]) {
    if (result.disposition === "HOLD" || result.disposition === "EXCLUDE") {
      return hold(result.reasons, { excluded_predicate: result.name });
    }
    if (result.disposition === "BLOCK") {
      return blocked(result.reasons, { blocked_predicate: result.name });
    }
  }

  const disclosures = [];
  if (now.disposition === "DISCLOSE_UNKNOWN") disclosures.push("OPEN_NOW_UNKNOWN");
  if (arrival.disposition === "DISCLOSE_UNKNOWN") disclosures.push("OPEN_AT_ARRIVAL_UNKNOWN");

  const requiredPredicates = [];
  if (nowRequired) requiredPredicates.push("OPEN_NOW");
  if (arrivalRequired) requiredPredicates.push("OPEN_AT_ARRIVAL");

  return {
    contract_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    status: ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC,
    reasons: unique([...now.reasons, ...arrival.reasons]),
    required_predicates: requiredPredicates,
    disclosures_required: disclosures,
    operating_states: {
      open_now: now.disposition === "OPEN" ? "VERIFIED_OPEN" : "UNKNOWN",
      open_at_arrival: arrival.disposition === "OPEN" ? "VERIFIED_OPEN" : "UNKNOWN",
    },
    consent_eligible: false,
    diagnostic_proposal_eligible: true,
    execution_authorized: false,
  };
}

export function evaluateDisclosureDelivery(decision, receipt) {
  if (!isObject(decision) || decision.contract_version !== OPERATING_APPLICABILITY_POLICY_VERSION) {
    return blocked(["DECISION_VERSION_INVALID"]);
  }
  if (decision.status !== ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC) {
    return blocked(["DECISION_NOT_DISCLOSABLE"]);
  }
  if (!isObject(receipt) || receipt.delivered !== true || receipt.interrupted === true) {
    return blocked(["DISCLOSURE_NOT_COMPLETELY_DELIVERED"]);
  }
  const expected = [...decision.disclosures_required].sort();
  const delivered = Array.isArray(receipt.disclosures) ? [...new Set(receipt.disclosures)].sort() : [];
  if (JSON.stringify(expected) !== JSON.stringify(delivered)) return blocked(["DISCLOSURE_SET_MISMATCH"]);
  if (!receipt.generation || !receipt.policy_revision || !receipt.identity_revision || !receipt.route_revision) {
    return blocked(["DISCLOSURE_REVISION_BINDING_MISSING"]);
  }

  return {
    contract_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    status: ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC,
    reasons: [],
    consent_eligible: true,
    disclosure_receipt: {
      generation: receipt.generation,
      policy_revision: receipt.policy_revision,
      identity_revision: receipt.identity_revision,
      route_revision: receipt.route_revision,
      operating_revision: receipt.operating_revision ?? null,
      disclosures: delivered,
    },
    execution_authorized: false,
  };
}

export function evaluateLocalConfirmation(disclosureDecision, confirmation) {
  if (!isObject(disclosureDecision) || disclosureDecision.consent_eligible !== true) {
    return blocked(["DISCLOSURE_CONSENT_NOT_ELIGIBLE"]);
  }
  if (!isObject(confirmation) || confirmation.explicit !== true || confirmation.accepted !== true) {
    return blocked(["EXPLICIT_CONFIRMATION_REQUIRED"]);
  }
  const receipt = disclosureDecision.disclosure_receipt;
  for (const key of ["generation", "policy_revision", "identity_revision", "route_revision", "operating_revision"]) {
    if ((confirmation[key] ?? null) !== (receipt[key] ?? null)) return blocked(["CONFIRMATION_REVISION_MISMATCH"]);
  }

  return {
    contract_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    status: ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC,
    reasons: [],
    confirmation_accepted_offline: true,
    execution_authorized: false,
  };
}

export function invalidationRequired(previous, current) {
  if (!isObject(previous) || !isObject(current)) return true;
  const keys = [
    "input_revision",
    "route_revision",
    "identity_revision",
    "operating_revision",
    "policy_revision",
    "backend_revision",
    "generation",
    "session_id",
  ];
  if (current.restart === true) return true;
  return keys.some((key) => (previous[key] ?? null) !== (current[key] ?? null));
}

export function acceptLateResponse(bound, response) {
  if (!isObject(bound) || !isObject(response)) return false;
  if (invalidationRequired(bound, response)) return false;
  return response.cancelled !== true;
}

export function defaultOfflineOperatingPolicy() {
  return Object.freeze({
    contract_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    live_enabled: false,
    diagnostic_only: true,
    execution_authorized: false,
  });
}
