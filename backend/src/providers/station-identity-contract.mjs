export const STATION_IDENTITY_CONTRACT_VERSION = "fuel-station-identity-evidence.v1";

export const LIVE_IDENTITY_REGISTRY = Object.freeze({
  enabled: false,
  approvedIdentityProfiles: Object.freeze([]),
  approvedCrsProfiles: Object.freeze([]),
  approvedEntranceProfiles: Object.freeze([]),
});

export const MatchState = Object.freeze({
  MATCHED: "MATCHED",
  UNMATCHED: "UNMATCHED",
  AMBIGUOUS: "AMBIGUOUS",
  CONFLICT: "CONFLICT",
});

export const EvidenceStatus = Object.freeze({
  VERIFIED: "VERIFIED",
  UNVERIFIED: "UNVERIFIED",
  STALE: "STALE",
  CONFLICT: "CONFLICT",
});

export const ApproachState = Object.freeze({
  SUPPORTED: "SUPPORTED",
  NOT_SUPPORTED: "NOT_SUPPORTED",
  UNKNOWN: "UNKNOWN",
});

const SAFE_ERROR_CODES = new Set([
  "IDENTITY_UNAVAILABLE",
  "CRS_UNQUALIFIED",
  "ADDRESS_UNQUALIFIED",
  "ENTRANCE_UNQUALIFIED",
  "ROUTE_UNQUALIFIED",
  "RIGHTS_REVOKED",
  "SOURCE_UNAVAILABLE",
]);

function isObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function unique(values) {
  return [...new Set(values)];
}

function unverified(state = MatchState.UNMATCHED, reasons = [], extra = {}) {
  return {
    state,
    status: EvidenceStatus.UNVERIFIED,
    satisfied: null,
    authorization: false,
    reasons: unique(reasons),
    ...extra,
  };
}

function conflict(reasons = [], extra = {}) {
  return {
    state: MatchState.CONFLICT,
    status: EvidenceStatus.CONFLICT,
    satisfied: null,
    authorization: false,
    reasons: unique(reasons),
    ...extra,
  };
}

function stale(reasons = [], extra = {}) {
  return {
    state: MatchState.UNMATCHED,
    status: EvidenceStatus.STALE,
    satisfied: null,
    authorization: false,
    reasons: unique(reasons),
    ...extra,
  };
}

function matched(extra = {}) {
  return {
    state: MatchState.MATCHED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    authorization: false,
    reasons: [],
    ...extra,
  };
}

export function providerSubject(namespace, id, incarnation = "current") {
  const ns = String(namespace ?? "");
  const value = String(id ?? "");
  const inc = String(incarnation ?? "");
  if (!ns || !value || !inc || ns.length > 80 || value.length > 160 || inc.length > 120) {
    throw new Error("Invalid provider subject.");
  }
  return { namespace: ns, id: value, incarnation: inc, subject: ns + ":" + value + "@" + inc };
}

export function normalizeText(value) {
  if (typeof value !== "string") return null;
  return value.normalize("NFC").replace(/\s+/g, " ").trim();
}

const ADDRESS_FIELDS = [
  "country",
  "region",
  "city",
  "district",
  "legal_dong",
  "admin_dong",
  "road_name",
  "building_main",
  "building_sub",
  "lot_main",
  "lot_sub",
  "mountain",
  "underground",
];

export function canonicalAddress(address) {
  if (!isObject(address)) return { valid: false, reasons: ["ADDRESS_NOT_OBJECT"] };
  if (!["ROAD", "LOT"].includes(address.type)) {
    return { valid: false, reasons: ["ADDRESS_TYPE_INVALID"] };
  }
  const normalized = { type: address.type, raw: address.raw ?? null };
  for (const key of ADDRESS_FIELDS) {
    const value = address[key];
    if (typeof value === "string") normalized[key] = normalizeText(value);
    else if (typeof value === "boolean" || value === null || value === undefined) normalized[key] = value ?? null;
    else if (Number.isSafeInteger(value)) normalized[key] = String(value);
    else normalized[key] = null;
  }
  return { valid: true, address: normalized, reasons: [] };
}

function sameValue(a, b, field) {
  return a[field] === b[field];
}

export function compareSameTypeAddress(left, right) {
  const a = canonicalAddress(left);
  const b = canonicalAddress(right);
  if (!a.valid || !b.valid) return unverified(MatchState.UNMATCHED, ["ADDRESS_INVALID"]);
  if (a.address.type !== b.address.type) {
    return unverified(MatchState.UNMATCHED, ["ADDRESS_TYPE_DIFFERENT"]);
  }

  const required = a.address.type === "ROAD"
    ? ["country","region","city","district","road_name","building_main","building_sub","underground"]
    : ["country","region","city","district","legal_dong","lot_main","lot_sub","mountain"];

  for (const field of required) {
    if (!sameValue(a.address, b.address, field)) {
      return unverified(MatchState.UNMATCHED, ["ADDRESS_COMPONENT_MISMATCH:" + field]);
    }
  }
  return matched({ relation: "SAME_TYPE_EXACT" });
}

export function assessAddressEquivalence({ left, right, officialCrosswalk = null, allowSynthetic = false }) {
  const same = compareSameTypeAddress(left, right);
  if (same.state === MatchState.MATCHED) return same;

  const a = canonicalAddress(left);
  const b = canonicalAddress(right);
  if (!a.valid || !b.valid) return unverified(MatchState.UNMATCHED, ["ADDRESS_INVALID"]);
  if (a.address.type === b.address.type) return same;

  if (!isObject(officialCrosswalk) || officialCrosswalk.approved !== true) {
    return unverified(MatchState.UNMATCHED, ["OFFICIAL_ADDRESS_CROSSWALK_MISSING"]);
  }
  if (officialCrosswalk.origin === "SYNTHETIC_TEST" && !allowSynthetic) {
    return unverified(MatchState.UNMATCHED, ["SYNTHETIC_CROSSWALK_NOT_LIVE"]);
  }
  if (officialCrosswalk.complete !== true || officialCrosswalk.ambiguous === true) {
    return unverified(
      officialCrosswalk.ambiguous ? MatchState.AMBIGUOUS : MatchState.UNMATCHED,
      [officialCrosswalk.ambiguous ? "ADDRESS_RELATION_AMBIGUOUS" : "ADDRESS_RELATION_INCOMPLETE"],
    );
  }
  if (
    officialCrosswalk.left_fingerprint !== addressFingerprint(a.address) ||
    officialCrosswalk.right_fingerprint !== addressFingerprint(b.address)
  ) {
    return conflict(["ADDRESS_CROSSWALK_SUBJECT_MISMATCH"]);
  }
  return matched({
    relation: "OFFICIAL_CROSS_TYPE",
    relation_id: officialCrosswalk.relation_id ?? null,
    expires_at_epoch_ms: officialCrosswalk.expires_at_epoch_ms ?? null,
  });
}

export function addressFingerprint(address) {
  return JSON.stringify({
    type: address.type,
    country: address.country ?? null,
    region: address.region ?? null,
    city: address.city ?? null,
    district: address.district ?? null,
    legal_dong: address.legal_dong ?? null,
    admin_dong: address.admin_dong ?? null,
    road_name: address.road_name ?? null,
    building_main: address.building_main ?? null,
    building_sub: address.building_sub ?? null,
    lot_main: address.lot_main ?? null,
    lot_sub: address.lot_sub ?? null,
    mountain: address.mountain ?? null,
    underground: address.underground ?? null,
  });
}

export function validateCrsProfile(profile, { allowSynthetic = false } = {}) {
  if (!isObject(profile) || profile.approved !== true) {
    return unverified(MatchState.UNMATCHED, ["CRS_PROFILE_UNAPPROVED"]);
  }
  if (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic) {
    return unverified(MatchState.UNMATCHED, ["SYNTHETIC_CRS_PROFILE_NOT_LIVE"]);
  }
  const fields = [
    "source_crs_id","target_crs_id","datum","ellipsoid","projection","axis_order",
    "unit","operation_version","area_id","control_report_id"
  ];
  const missing = fields.filter((key) => !profile[key]);
  if (missing.length > 0) {
    return unverified(MatchState.UNMATCHED, missing.map((key) => "CRS_FIELD_MISSING:" + key));
  }
  if (profile.source_crs_id === "KATEC_GUESSED_ALIAS") {
    return unverified(MatchState.UNMATCHED, ["CRS_ALIAS_GUESSED"]);
  }
  if (profile.ballpark_fallback === true) {
    return unverified(MatchState.UNMATCHED, ["BALLPARK_TRANSFORM_FORBIDDEN"]);
  }
  return matched({
    crs_profile_id: profile.profile_id ?? null,
    expires_at_epoch_ms: profile.expires_at_epoch_ms ?? null,
  });
}

export function assessControlReport(report, { allowSynthetic = false } = {}) {
  if (!isObject(report) || report.approved !== true) {
    return unverified(MatchState.UNMATCHED, ["CONTROL_REPORT_UNAPPROVED"]);
  }
  if (report.origin === "SYNTHETIC_TEST" && !allowSynthetic) {
    return unverified(MatchState.UNMATCHED, ["SYNTHETIC_CONTROL_REPORT_NOT_LIVE"]);
  }
  if (report.independent_controls !== true || report.held_out_controls !== true) {
    return unverified(MatchState.UNMATCHED, ["INDEPENDENT_OR_HELDOUT_CONTROL_MISSING"]);
  }
  if (
    !Number.isFinite(report.rmse_m) ||
    !Number.isFinite(report.max_residual_m) ||
    !Number.isFinite(report.mean_east_m) ||
    !Number.isFinite(report.mean_north_m)
  ) {
    return unverified(MatchState.UNMATCHED, ["CONTROL_METRIC_INVALID"]);
  }
  if (!isObject(report.approved_thresholds)) {
    return unverified(MatchState.UNMATCHED, ["CONTROL_THRESHOLD_POLICY_MISSING"]);
  }
  if (
    report.hidden_bias === true ||
    report.hidden_outlier === true ||
    report.domain_gap === true
  ) {
    return unverified(MatchState.UNMATCHED, ["CONTROL_REPORT_INCOMPLETE"]);
  }
  const t = report.approved_thresholds;
  if (
    !Number.isFinite(t.max_rmse_m) ||
    !Number.isFinite(t.max_residual_m) ||
    report.rmse_m > t.max_rmse_m ||
    report.max_residual_m > t.max_residual_m
  ) {
    return unverified(MatchState.UNMATCHED, ["CONTROL_THRESHOLD_EXCEEDED"]);
  }
  return matched({
    control_report_id: report.report_id ?? null,
    signed_residual: {
      mean_east_m: report.mean_east_m,
      mean_north_m: report.mean_north_m,
      rmse_m: report.rmse_m,
      max_residual_m: report.max_residual_m,
    },
    expires_at_epoch_ms: report.expires_at_epoch_ms ?? null,
  });
}

export function validatePrecomputedTransform(observation, crsAssessment, controlAssessment) {
  if (
    crsAssessment?.state !== MatchState.MATCHED ||
    controlAssessment?.state !== MatchState.MATCHED
  ) {
    return unverified(MatchState.UNMATCHED, ["TRANSFORM_PROFILE_OR_CONTROL_UNQUALIFIED"]);
  }
  if (!isObject(observation)) {
    return unverified(MatchState.UNMATCHED, ["TRANSFORM_OBSERVATION_MISSING"]);
  }
  const numeric = [
    observation.source_x, observation.source_y,
    observation.target_lon, observation.target_lat,
    observation.forward_residual_m, observation.inverse_residual_m,
  ];
  if (numeric.some((v) => !Number.isFinite(v))) {
    return unverified(MatchState.UNMATCHED, ["TRANSFORM_NUMERIC_INVALID"]);
  }
  if (
    observation.axis_swapped === true ||
    observation.unit_mismatch === true ||
    observation.out_of_area === true ||
    observation.operation_version !== observation.expected_operation_version
  ) {
    return unverified(MatchState.UNMATCHED, ["TRANSFORM_OBSERVATION_UNQUALIFIED"]);
  }
  return matched({
    target_lon: observation.target_lon,
    target_lat: observation.target_lat,
    observation_id: observation.observation_id ?? null,
  });
}

function deadlineStatus(deadlines, nowEpochMs) {
  const finite = deadlines.filter((v) => Number.isFinite(v));
  if (finite.length === 0) return unverified(MatchState.UNMATCHED, ["EXPIRY_POLICY_MISSING"]);
  const deadline = Math.min(...finite);
  if (!Number.isFinite(nowEpochMs)) return unverified(MatchState.UNMATCHED, ["EVALUATION_TIME_INVALID"]);
  if (nowEpochMs >= deadline) return stale(["IDENTITY_EVIDENCE_STALE"], { deadline_epoch_ms: deadline });
  return matched({ deadline_epoch_ms: deadline });
}

export function evaluateFacilityIdentity({
  leftSubject,
  rightSubject,
  returnedLeftId = null,
  returnedRightId = null,
  addressEvidence,
  transformEvidence,
  businessScopeCompatible = false,
  productScopeCompatible = false,
  branchDirectionCompatible = false,
  candidateCount = 0,
  coverageComplete = false,
  lifecycleConflict = false,
  equalRevisionConflict = false,
  nowEpochMs,
  deadlines = [],
  allowSynthetic = false,
}) {
  if (!LIVE_IDENTITY_REGISTRY.enabled && !allowSynthetic) {
    return unverified(MatchState.UNMATCHED, ["APPROVED_IDENTITY_REGISTRY_EMPTY"]);
  }
  if (!leftSubject || !rightSubject) return unverified(MatchState.UNMATCHED, ["SUBJECT_MISSING"]);
  if (
    returnedLeftId !== null && returnedLeftId !== leftSubject.id ||
    returnedRightId !== null && returnedRightId !== rightSubject.id
  ) {
    return conflict(["PROVIDER_ID_MISMATCH"]);
  }
  if (lifecycleConflict || equalRevisionConflict) return conflict(["SUBJECT_LIFECYCLE_CONFLICT"]);
  if (candidateCount > 1) return unverified(MatchState.AMBIGUOUS, ["MULTIPLE_PLAUSIBLE_STATIONS"]);
  if (candidateCount < 1 || coverageComplete !== true) {
    return unverified(MatchState.UNMATCHED, ["UNIQUENESS_NOT_PROVEN"]);
  }
  if (addressEvidence?.state !== MatchState.MATCHED) {
    return unverified(
      addressEvidence?.state === MatchState.AMBIGUOUS ? MatchState.AMBIGUOUS : MatchState.UNMATCHED,
      ["ADDRESS_EQUIVALENCE_UNQUALIFIED"],
    );
  }
  if (transformEvidence?.state !== MatchState.MATCHED) {
    return unverified(MatchState.UNMATCHED, ["GEOMETRY_UNQUALIFIED"]);
  }
  if (!businessScopeCompatible || !productScopeCompatible || !branchDirectionCompatible) {
    return unverified(MatchState.UNMATCHED, ["BUSINESS_PRODUCT_BRANCH_SCOPE_MISMATCH"]);
  }
  const age = deadlineStatus([
    ...deadlines,
    addressEvidence.expires_at_epoch_ms,
    transformEvidence.expires_at_epoch_ms,
  ], nowEpochMs);
  if (age.status !== EvidenceStatus.VERIFIED) return age;

  return matched({
    facility_binding_id: leftSubject.subject + "<->" + rightSubject.subject,
    deadline_epoch_ms: age.deadline_epoch_ms,
  });
}

export function evaluateEntranceBinding({
  facility,
  entrance,
  vehicleEntryAuthority = false,
  productScopeCompatible = false,
  directedRoadQualified = false,
  accessAllowed = null,
  pointRole = null,
  currentCarriagewayCompatible = null,
  nowEpochMs,
  deadlines = [],
  allowSynthetic = false,
}) {
  if (!allowSynthetic && !LIVE_IDENTITY_REGISTRY.enabled) {
    return unverified(MatchState.UNMATCHED, ["APPROVED_ENTRANCE_REGISTRY_EMPTY"]);
  }
  if (facility?.state !== MatchState.MATCHED) {
    return unverified(MatchState.UNMATCHED, ["FACILITY_NOT_MATCHED"]);
  }
  if (!isObject(entrance) || !entrance.entrance_id) {
    return unverified(MatchState.UNMATCHED, ["ENTRANCE_MISSING"]);
  }
  if (!vehicleEntryAuthority) {
    return unverified(MatchState.UNMATCHED, ["VEHICLE_ENTRY_AUTHORITY_MISSING"]);
  }
  if (pointRole !== "VEHICLE_ENTRANCE") {
    return unverified(MatchState.UNMATCHED, ["POINT_ROLE_NOT_VEHICLE_ENTRANCE"]);
  }
  if (!productScopeCompatible || !directedRoadQualified) {
    return unverified(MatchState.UNMATCHED, ["ENTRANCE_SCOPE_OR_ROAD_UNQUALIFIED"]);
  }
  if (accessAllowed === false) {
    return {
      state: MatchState.UNMATCHED,
      status: EvidenceStatus.VERIFIED,
      satisfied: false,
      authorization: false,
      reasons: ["ENTRANCE_ACCESS_NOT_SUPPORTED"],
    };
  }
  if (accessAllowed !== true || currentCarriagewayCompatible === null) {
    return unverified(MatchState.UNMATCHED, ["ENTRANCE_ACCESS_UNKNOWN"]);
  }
  if (currentCarriagewayCompatible === false) {
    return {
      state: MatchState.UNMATCHED,
      status: EvidenceStatus.VERIFIED,
      satisfied: false,
      authorization: false,
      reasons: ["CURRENT_CARRIAGEWAY_INACCESSIBLE"],
    };
  }
  const age = deadlineStatus([...deadlines, entrance.expires_at_epoch_ms], nowEpochMs);
  if (age.status !== EvidenceStatus.VERIFIED) return age;

  return matched({
    entrance_id: entrance.entrance_id,
    directed_road_id: entrance.directed_road_id ?? null,
    deadline_epoch_ms: age.deadline_epoch_ms,
  });
}

export function evaluateApproachBinding({
  facility,
  entrance,
  routeObservation,
  requestedTarget,
  currentRequestId,
  routeRevision,
  originRevision,
  headingRevision,
  optionsRevision,
  nowEpochMs,
  deadlines = [],
}) {
  if (facility?.state !== MatchState.MATCHED) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["FACILITY_NOT_MATCHED"] };
  }
  if (entrance?.state !== MatchState.MATCHED) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["ENTRANCE_NOT_MATCHED"] };
  }
  if (!isObject(routeObservation)) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["ROUTE_TERMINAL_EVIDENCE_MISSING"] };
  }
  if (routeObservation.summary_only === true) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["ROUTE_SUMMARY_INSUFFICIENT"] };
  }
  if (routeObservation.origin_angle_used_as_destination_heading === true) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["ORIGIN_ANGLE_NOT_DESTINATION_PROOF"] };
  }
  if (
    routeObservation.request_id !== currentRequestId ||
    routeObservation.target_id !== requestedTarget ||
    routeObservation.route_revision !== routeRevision ||
    routeObservation.origin_revision !== originRevision ||
    routeObservation.heading_revision !== headingRevision ||
    routeObservation.options_revision !== optionsRevision
  ) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["ROUTE_CONTEXT_MISMATCH"] };
  }
  if (
    routeObservation.snaps_across_divider === true ||
    routeObservation.wrong_entrance === true ||
    routeObservation.legal_connectivity === false
  ) {
    return { state: ApproachState.NOT_SUPPORTED, status: EvidenceStatus.VERIFIED, satisfied: false, authorization: false, reasons: ["TERMINAL_APPROACH_NOT_SUPPORTED"] };
  }
  if (
    routeObservation.terminal_path_verified !== true ||
    routeObservation.legal_connectivity !== true ||
    routeObservation.entrance_id !== entrance.entrance_id
  ) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, satisfied: null, authorization: false, reasons: ["TERMINAL_APPROACH_UNQUALIFIED"] };
  }
  const age = deadlineStatus([...deadlines, routeObservation.expires_at_epoch_ms], nowEpochMs);
  if (age.status !== EvidenceStatus.VERIFIED) {
    return { state: ApproachState.UNKNOWN, status: age.status, satisfied: null, authorization: false, reasons: age.reasons };
  }
  return {
    state: ApproachState.SUPPORTED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    authorization: false,
    reasons: [],
    deadline_epoch_ms: age.deadline_epoch_ms,
  };
}

export function composeStationBinding({ facility, entrance, approach, mixedDependency = false, consentGenerationMatches = true }) {
  if (mixedDependency) {
    return conflict(["MIXED_DEPENDENCY_GENERATION"], { composite_state: MatchState.UNMATCHED });
  }
  if (!consentGenerationMatches) {
    return unverified(MatchState.UNMATCHED, ["CONSENT_IDENTITY_GENERATION_STALE"]);
  }
  if (facility?.status === EvidenceStatus.CONFLICT || entrance?.status === EvidenceStatus.CONFLICT) {
    return conflict(["COMPOSITE_DEPENDENCY_CONFLICT"]);
  }
  if (
    facility?.state !== MatchState.MATCHED ||
    entrance?.state !== MatchState.MATCHED ||
    approach?.state !== ApproachState.SUPPORTED
  ) {
    const ambiguous = facility?.state === MatchState.AMBIGUOUS || entrance?.state === MatchState.AMBIGUOUS;
    return unverified(ambiguous ? MatchState.AMBIGUOUS : MatchState.UNMATCHED, ["COMPOSITE_BINDING_INCOMPLETE"]);
  }
  return matched({
    composite_state: MatchState.MATCHED,
  });
}

export function reconcileIdentitySnapshot(previous, next) {
  if (!previous) return { state: "ACCEPT", snapshot: next, invalidates: [] };
  if (!next) return { state: "REJECT", snapshot: previous, invalidates: [] };

  if (previous.subject !== next.subject) {
    return { state: "REJECT", snapshot: previous, invalidates: ["ALL_BOUND_FACTS"] };
  }
  if (next.revision < previous.revision) {
    return { state: "OBSOLETE", snapshot: previous, invalidates: [] };
  }
  if (next.revision === previous.revision && JSON.stringify(next.payload) !== JSON.stringify(previous.payload)) {
    return { state: "CONFLICT", snapshot: null, invalidates: ["PRICE","OPEN_NOW","OPEN_AT_ARRIVAL","DRIVING_ETA","CONSENT"] };
  }
  if (next.revision > previous.revision && JSON.stringify(next.payload) !== JSON.stringify(previous.payload)) {
    return { state: "ACCEPT", snapshot: next, invalidates: ["PRICE","OPEN_NOW","OPEN_AT_ARRIVAL","DRIVING_ETA","CONSENT"] };
  }
  return { state: "ACCEPT", snapshot: next, invalidates: [] };
}

export function sanitizeIdentityError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "IDENTITY_UNAVAILABLE";
  return {
    code,
    message: "Station identity evidence unavailable (" + code + ").",
    retryable: false,
  };
}

export function normalizeTrustedIdentityRecord(raw, { trustedAdapter = false, sourceKind = "SYNTHETIC_TEST" } = {}) {
  if (!trustedAdapter) {
    return {
      trusted: false,
      source_kind: "UNTRUSTED",
      authority_verified: false,
      record: null,
      reasons: ["CALLER_CANNOT_ASSERT_IDENTITY_AUTHORITY"],
    };
  }
  return {
    trusted: true,
    source_kind: sourceKind,
    authority_verified: sourceKind === "AUTHENTICATED_PROVIDER",
    record: raw,
    reasons: [],
  };
}
