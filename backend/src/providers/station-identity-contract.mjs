export const IDENTITY_CONTRACT_VERSION = "fuel-station-identity-evidence.v1";

export const LIVE_IDENTITY_REGISTRY = Object.freeze({
  enabled: false,
  approvedIdentityProfiles: Object.freeze([]),
  approvedCrsProfiles: Object.freeze([]),
  approvedEntranceProfiles: Object.freeze([]),
});

export const ProviderNamespace = Object.freeze({
  OPINET: "OPINET",
  KAKAO_LOCAL: "KAKAO_LOCAL",
  INTERNAL_SITE: "INTERNAL_SITE",
});

export const IdentityState = Object.freeze({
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

export const SupportState = Object.freeze({
  SUPPORTED: "SUPPORTED",
  NOT_SUPPORTED: "NOT_SUPPORTED",
  UNKNOWN: "UNKNOWN",
});

const SAFE_ERROR_CODES = new Set([
  "SOURCE_UNAVAILABLE",
  "INVALID_INPUT",
  "PROFILE_UNAPPROVED",
  "CRS_UNQUALIFIED",
  "IDENTITY_AMBIGUOUS",
  "IDENTITY_CONFLICT",
  "ROUTE_UNQUALIFIED",
]);

const ADDRESS_TYPES = new Set(["ROAD", "LOT"]);

function isObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function validEpoch(value) {
  return Number.isFinite(value) && Math.abs(value) <= 8.64e15;
}

function uniq(values) {
  return [...new Set(values)];
}

function idUnknown(reasons, status = EvidenceStatus.UNVERIFIED, extra = {}) {
  return {
    state: IdentityState.UNMATCHED,
    status,
    satisfied: null,
    reasons: uniq(reasons),
    authorization: false,
    ...extra,
  };
}

function idAmbiguous(reasons, extra = {}) {
  return {
    state: IdentityState.AMBIGUOUS,
    status: EvidenceStatus.UNVERIFIED,
    satisfied: null,
    reasons: uniq(reasons),
    authorization: false,
    ...extra,
  };
}

function idConflict(reasons, extra = {}) {
  return {
    state: IdentityState.CONFLICT,
    status: EvidenceStatus.CONFLICT,
    satisfied: null,
    reasons: uniq(reasons),
    authorization: false,
    ...extra,
  };
}

function idMatched(extra = {}) {
  return {
    state: IdentityState.MATCHED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    reasons: [],
    authorization: false,
    ...extra,
  };
}

function supportUnknown(reasons, status = EvidenceStatus.UNVERIFIED, extra = {}) {
  return {
    state: SupportState.UNKNOWN,
    status,
    satisfied: null,
    reasons: uniq(reasons),
    authorization: false,
    ...extra,
  };
}

function supportNo(reasons, extra = {}) {
  return {
    state: SupportState.NOT_SUPPORTED,
    status: EvidenceStatus.VERIFIED,
    satisfied: false,
    reasons: uniq(reasons),
    authorization: false,
    ...extra,
  };
}

function supportYes(extra = {}) {
  return {
    state: SupportState.SUPPORTED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    reasons: [],
    authorization: false,
    ...extra,
  };
}

function collapseWhitespace(value) {
  return String(value ?? "")
    .normalize("NFC")
    .replace(/\s+/gu, " ")
    .trim();
}

export function providerSubject(namespace, id, incarnation = "current") {
  if (!Object.values(ProviderNamespace).includes(namespace)) {
    throw new Error("Invalid provider namespace.");
  }
  const opaqueId = String(id ?? "");
  const inc = String(incarnation ?? "");
  if (
    !opaqueId ||
    !inc ||
    opaqueId.length > 160 ||
    inc.length > 120 ||
    /[\u0000-\u001f]/u.test(opaqueId + inc)
  ) {
    throw new Error("Invalid provider subject.");
  }
  return {
    namespace,
    id: opaqueId,
    incarnation: inc,
    key: namespace + ":" + opaqueId + "@" + inc,
  };
}

export function normalizeTypedAddress(address) {
  if (!isObject(address) || !ADDRESS_TYPES.has(address.type)) {
    return { valid: false, reasons: ["ADDRESS_TYPE_INVALID"] };
  }

  const normalized = {
    type: address.type,
    raw: typeof address.raw === "string" ? address.raw : null,
    country: collapseWhitespace(address.country),
    region1: collapseWhitespace(address.region1),
    region2: collapseWhitespace(address.region2),
    legal_dong: address.legal_dong == null ? null : collapseWhitespace(address.legal_dong),
    legal_dong_code: address.legal_dong_code == null ? null : String(address.legal_dong_code),
    admin_dong: address.admin_dong == null ? null : collapseWhitespace(address.admin_dong),
    admin_dong_code: address.admin_dong_code == null ? null : String(address.admin_dong_code),
    road_name: address.road_name == null ? null : collapseWhitespace(address.road_name),
    building_main: address.building_main == null ? null : String(address.building_main),
    building_sub: address.building_sub == null ? null : String(address.building_sub),
    lot_main: address.lot_main == null ? null : String(address.lot_main),
    lot_sub: address.lot_sub == null ? null : String(address.lot_sub),
    mountain: address.mountain === true ? true : address.mountain === false ? false : null,
    underground: address.underground === true ? true : address.underground === false ? false : null,
  };

  const reasons = [];
  if (!normalized.country || !normalized.region1 || !normalized.region2) {
    reasons.push("ADDRESS_ADMIN_SCOPE_INCOMPLETE");
  }

  if (address.type === "ROAD") {
    if (!normalized.road_name || normalized.building_main === null) {
      reasons.push("ROAD_ADDRESS_COMPONENT_MISSING");
    }
    if (normalized.lot_main !== null || normalized.lot_sub !== null) {
      reasons.push("ROAD_ADDRESS_CONTAINS_LOT_COMPONENT");
    }
  } else {
    if (normalized.lot_main === null) {
      reasons.push("LOT_ADDRESS_COMPONENT_MISSING");
    }
    if (
      normalized.road_name !== null ||
      normalized.building_main !== null ||
      normalized.building_sub !== null
    ) {
      reasons.push("LOT_ADDRESS_CONTAINS_ROAD_COMPONENT");
    }
  }

  return { valid: reasons.length === 0, address: normalized, reasons };
}

function componentEqual(a, b) {
  return a === b;
}

export function compareSameTypeAddresses(leftRaw, rightRaw) {
  const left = normalizeTypedAddress(leftRaw);
  const right = normalizeTypedAddress(rightRaw);
  if (!left.valid || !right.valid) {
    return { equal: false, reasons: ["ADDRESS_INVALID"] };
  }
  if (left.address.type !== right.address.type) {
    return { equal: false, reasons: ["ADDRESS_TYPE_MISMATCH"] };
  }

  const shared = [
    "country",
    "region1",
    "region2",
    "legal_dong",
    "legal_dong_code",
    "admin_dong",
    "admin_dong_code",
    "mountain",
    "underground",
  ];
  const typed = left.address.type === "ROAD"
    ? ["road_name", "building_main", "building_sub"]
    : ["lot_main", "lot_sub"];

  const mismatches = [...shared, ...typed].filter(
    (key) => !componentEqual(left.address[key], right.address[key]),
  );
  return {
    equal: mismatches.length === 0,
    reasons: mismatches.length === 0 ? [] : ["ADDRESS_COMPONENT_MISMATCH"],
    left: left.address,
    right: right.address,
  };
}

export function assessAddressEquivalence({
  left,
  right,
  officialRelation = null,
  authorityProfile = null,
  nowEpochMs = null,
  allowSynthetic = false,
}) {
  const l = normalizeTypedAddress(left);
  const r = normalizeTypedAddress(right);
  if (!l.valid || !r.valid) return idUnknown(["ADDRESS_INVALID"]);

  if (l.address.type === r.address.type) {
    const same = compareSameTypeAddresses(left, right);
    return same.equal
      ? idMatched({ relation: "SAME_TYPE_EQUAL" })
      : idUnknown(same.reasons);
  }

  if (
    !authorityProfile ||
    authorityProfile.approved !== true ||
    (authorityProfile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return idUnknown(["OFFICIAL_ADDRESS_RELATION_UNAPPROVED"]);
  }

  if (!isObject(officialRelation)) {
    return idUnknown(["OFFICIAL_ADDRESS_RELATION_MISSING"]);
  }
  if (officialRelation.ambiguous === true || officialRelation.cardinality === "ONE_TO_MANY") {
    return idAmbiguous(["OFFICIAL_ADDRESS_RELATION_AMBIGUOUS"]);
  }
  if (officialRelation.complete !== true || officialRelation.effective !== true) {
    return idUnknown(["OFFICIAL_ADDRESS_RELATION_INCOMPLETE"]);
  }
  if (
    Number.isFinite(nowEpochMs) &&
    Number.isFinite(officialRelation.expires_at_epoch_ms) &&
    nowEpochMs >= officialRelation.expires_at_epoch_ms
  ) {
    return idUnknown(["OFFICIAL_ADDRESS_RELATION_STALE"], EvidenceStatus.STALE);
  }

  const leftKey = officialRelation.left_fingerprint;
  const rightKey = officialRelation.right_fingerprint;
  if (
    leftKey !== addressFingerprint(l.address) ||
    rightKey !== addressFingerprint(r.address)
  ) {
    return idConflict(["OFFICIAL_ADDRESS_RELATION_SUBJECT_MISMATCH"]);
  }

  return idMatched({
    relation: "OFFICIAL_ROAD_LOT_EQUIVALENCE",
    relation_id: officialRelation.relation_id ?? null,
    expires_at_epoch_ms: officialRelation.expires_at_epoch_ms ?? null,
  });
}

export function addressFingerprint(address) {
  const parsed = address.type ? { valid: true, address } : normalizeTypedAddress(address);
  if (!parsed.valid) return null;
  const a = parsed.address;
  return JSON.stringify([
    a.type,
    a.country,
    a.region1,
    a.region2,
    a.legal_dong,
    a.legal_dong_code,
    a.admin_dong,
    a.admin_dong_code,
    a.road_name,
    a.building_main,
    a.building_sub,
    a.lot_main,
    a.lot_sub,
    a.mountain,
    a.underground,
  ]);
}

export function validateCrsProfile(profile, { allowSynthetic = false } = {}) {
  if (!isObject(profile) || profile.approved !== true) {
    return { valid: false, reasons: ["CRS_PROFILE_UNAPPROVED"] };
  }
  if (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic) {
    return { valid: false, reasons: ["SYNTHETIC_CRS_NOT_LIVE"] };
  }
  const required = [
    "source_definition",
    "datum",
    "ellipsoid",
    "projection",
    "linear_unit",
    "axis_order",
    "axis_directions",
    "supported_area_id",
    "operation_version",
    "target_crs",
  ];
  const missing = required.filter((key) => !profile[key]);
  if (missing.length > 0) return { valid: false, reasons: ["CRS_PROFILE_INCOMPLETE"] };
  if (profile.target_crs !== "WGS84_LON_LAT") {
    return { valid: false, reasons: ["CRS_TARGET_UNSUPPORTED"] };
  }
  return { valid: true, reasons: [] };
}

export function validatePrecomputedCoordinateObservation(observation, profile, {
  allowSynthetic = false,
} = {}) {
  const profileResult = validateCrsProfile(profile, { allowSynthetic });
  if (!profileResult.valid) return idUnknown(profileResult.reasons);
  if (!isObject(observation)) return idUnknown(["COORDINATE_OBSERVATION_MISSING"]);

  const numbers = [
    observation.source_x,
    observation.source_y,
    observation.target_lon,
    observation.target_lat,
  ];
  if (numbers.some((value) => !Number.isFinite(value))) {
    return idUnknown(["COORDINATE_NONFINITE"]);
  }
  if (
    observation.source_axis_order !== profile.axis_order ||
    observation.source_unit !== profile.linear_unit
  ) {
    return idConflict(["COORDINATE_AXIS_OR_UNIT_MISMATCH"]);
  }
  if (observation.operation_version !== profile.operation_version) {
    return idUnknown(["COORDINATE_OPERATION_VERSION_MISMATCH"]);
  }
  if (observation.supported_area_id !== profile.supported_area_id) {
    return idUnknown(["COORDINATE_OUTSIDE_APPROVED_DOMAIN"]);
  }
  if (
    observation.target_lon < -180 ||
    observation.target_lon > 180 ||
    observation.target_lat < -90 ||
    observation.target_lat > 90
  ) {
    return idUnknown(["TARGET_GEOGRAPHIC_RANGE_INVALID"]);
  }
  return idMatched({
    coordinate_revision: observation.coordinate_revision ?? null,
    operation_version: profile.operation_version,
  });
}

function sqrt(value) {
  return Math.sqrt(value);
}

export function computeControlResidualReport(points) {
  if (!Array.isArray(points) || points.length === 0) {
    return { valid: false, reasons: ["CONTROL_POINTS_MISSING"] };
  }
  const residuals = [];
  for (const point of points) {
    if (
      !Number.isFinite(point.expected_east_m) ||
      !Number.isFinite(point.expected_north_m) ||
      !Number.isFinite(point.observed_east_m) ||
      !Number.isFinite(point.observed_north_m)
    ) {
      return { valid: false, reasons: ["CONTROL_POINT_NONFINITE"] };
    }
    const east = point.observed_east_m - point.expected_east_m;
    const north = point.observed_north_m - point.expected_north_m;
    residuals.push({
      id: String(point.id ?? ""),
      east_m: east,
      north_m: north,
      horizontal_m: sqrt(east * east + north * north),
      role: point.role ?? null,
      source_family: point.source_family ?? null,
      domain_cell: point.domain_cell ?? null,
    });
  }
  const sumSq = residuals.reduce((sum, item) => sum + item.horizontal_m ** 2, 0);
  const meanEast = residuals.reduce((sum, item) => sum + item.east_m, 0) / residuals.length;
  const meanNorth = residuals.reduce((sum, item) => sum + item.north_m, 0) / residuals.length;
  return {
    valid: true,
    residuals,
    horizontal_rmse_m: sqrt(sumSq / residuals.length),
    mean_east_m: meanEast,
    mean_north_m: meanNorth,
    max_horizontal_m: Math.max(...residuals.map((item) => item.horizontal_m)),
    reasons: [],
  };
}

export function qualifyControlReport(report, policy, { allowSynthetic = false } = {}) {
  if (
    !isObject(policy) ||
    policy.approved !== true ||
    (policy.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return idUnknown(["CONTROL_POLICY_UNAPPROVED"]);
  }
  if (!isObject(report) || !Array.isArray(report.points)) {
    return idUnknown(["CONTROL_REPORT_MISSING"]);
  }
  if (report.held_out_complete !== true) {
    return idUnknown(["HELD_OUT_SET_MISSING"]);
  }
  if (report.independent_source !== true) {
    return idUnknown(["CONTROL_SOURCE_NOT_INDEPENDENT"]);
  }
  if (report.domain_coverage_complete !== true) {
    return idUnknown(["CONTROL_DOMAIN_GAP"]);
  }
  if (report.outliers_reviewed !== true || report.bias_reviewed !== true) {
    return idUnknown(["CONTROL_BIAS_OR_OUTLIER_UNREVIEWED"]);
  }
  if (
    !Number.isFinite(policy.max_residual_m) ||
    !Number.isFinite(policy.max_rmse_m) ||
    !Number.isFinite(policy.max_abs_bias_m)
  ) {
    return idUnknown(["CONTROL_THRESHOLD_UNAPPROVED"]);
  }
  if (policy.threshold_origin === "EMPIRICAL_MAX_ONLY") {
    return idUnknown(["CONTROL_THRESHOLD_NOT_SAFETY_JUSTIFIED"]);
  }

  const metric = computeControlResidualReport(report.points);
  if (!metric.valid) return idUnknown(metric.reasons);

  const maxBias = Math.max(Math.abs(metric.mean_east_m), Math.abs(metric.mean_north_m));
  if (
    metric.max_horizontal_m > policy.max_residual_m ||
    metric.horizontal_rmse_m > policy.max_rmse_m ||
    maxBias > policy.max_abs_bias_m
  ) {
    return idUnknown(["CONTROL_ACCEPTANCE_FAILED"], EvidenceStatus.UNVERIFIED, { metric });
  }

  return idMatched({
    metric,
    control_report_id: report.report_id ?? null,
    control_policy_version: policy.version ?? null,
  });
}

export function evaluateFacilityIdentity({
  identityProfile,
  allowSyntheticProfile = false,
  requestedOpinetSubject,
  returnedOpinetSubject,
  kakaoSubject,
  opAddress,
  kakaoAddress,
  officialAddressRelation = null,
  addressAuthorityProfile = null,
  coordinateObservation,
  crsProfile,
  controlReport,
  controlPolicy,
  uniqueness = null,
  scope = null,
  lifecycle = null,
  nowEpochMs = null,
}) {
  if (!LIVE_IDENTITY_REGISTRY.enabled && !allowSyntheticProfile) {
    return idUnknown(["APPROVED_IDENTITY_REGISTRY_EMPTY"]);
  }
  if (
    !isObject(identityProfile) ||
    identityProfile.approved !== true ||
    (identityProfile.origin === "SYNTHETIC_TEST" && !allowSyntheticProfile)
  ) {
    return idUnknown(["IDENTITY_PROFILE_UNAPPROVED"]);
  }

  if (!requestedOpinetSubject || !returnedOpinetSubject || !kakaoSubject) {
    return idUnknown(["PROVIDER_SUBJECT_MISSING"]);
  }
  if (requestedOpinetSubject.namespace !== ProviderNamespace.OPINET) {
    return idUnknown(["REQUESTED_SUBJECT_NAMESPACE_INVALID"]);
  }
  if (
    requestedOpinetSubject.key !== returnedOpinetSubject.key
  ) {
    return idConflict(["OPINET_SUBJECT_MISMATCH"]);
  }
  if (kakaoSubject.namespace !== ProviderNamespace.KAKAO_LOCAL) {
    return idUnknown(["KAKAO_SUBJECT_NAMESPACE_INVALID"]);
  }

  if (lifecycle?.conflict === true) return idConflict(["LIFECYCLE_CONFLICT"]);
  if (lifecycle?.active !== true || lifecycle?.incarnation_current !== true) {
    return idUnknown(["LIFECYCLE_UNQUALIFIED"]);
  }
  if (
    Number.isFinite(nowEpochMs) &&
    Number.isFinite(lifecycle.expires_at_epoch_ms) &&
    nowEpochMs >= lifecycle.expires_at_epoch_ms
  ) {
    return idUnknown(["IDENTITY_STALE"], EvidenceStatus.STALE);
  }

  if (!isObject(scope)) return idUnknown(["BUSINESS_SCOPE_MISSING"]);
  if (
    scope.product_compatible !== true ||
    scope.operator_compatible !== true ||
    scope.branch_compatible !== true ||
    scope.direction_compatible !== true
  ) {
    return idConflict(["BUSINESS_SCOPE_CONFLICT"]);
  }
  if (scope.co_located_unresolved === true) {
    return idAmbiguous(["COLOCATED_BUSINESS_UNRESOLVED"]);
  }

  const address = assessAddressEquivalence({
    left: opAddress,
    right: kakaoAddress,
    officialRelation: officialAddressRelation,
    authorityProfile: addressAuthorityProfile,
    nowEpochMs,
    allowSynthetic: allowSyntheticProfile,
  });
  if (address.state === IdentityState.CONFLICT) return address;
  if (address.state === IdentityState.AMBIGUOUS) return address;
  if (address.state !== IdentityState.MATCHED) return address;

  const coordinate = validatePrecomputedCoordinateObservation(
    coordinateObservation,
    crsProfile,
    { allowSynthetic: allowSyntheticProfile },
  );
  if (coordinate.state !== IdentityState.MATCHED) return coordinate;

  const controls = qualifyControlReport(
    controlReport,
    controlPolicy,
    { allowSynthetic: allowSyntheticProfile },
  );
  if (controls.state !== IdentityState.MATCHED) return controls;

  if (!isObject(uniqueness) || uniqueness.complete !== true) {
    return idUnknown(["UNIQUENESS_COVERAGE_INCOMPLETE"]);
  }
  if (uniqueness.plausible_count > 1) {
    return idAmbiguous(["MULTIPLE_PLAUSIBLE_STATIONS"]);
  }
  if (uniqueness.plausible_count !== 1) {
    return idUnknown(["NO_UNIQUE_STATION"]);
  }

  return idMatched({
    facility_generation: identityProfile.generation ?? null,
    facility_expires_at_epoch_ms: lifecycle.expires_at_epoch_ms ?? null,
    dependencies: {
      opinet_subject: requestedOpinetSubject.key,
      kakao_subject: kakaoSubject.key,
      address_relation: address.relation_id ?? address.relation,
      coordinate_revision: coordinate.coordinate_revision,
      crs_operation_version: coordinate.operation_version,
      control_report_id: controls.control_report_id,
      control_policy_version: controls.control_policy_version,
      lifecycle_revision: lifecycle.revision ?? null,
    },
  });
}

export function evaluateEntranceBinding({
  entranceProfile,
  allowSyntheticProfile = false,
  facility,
  entrance,
  requestedProduct,
  requestedAccessMode,
  vehicleClass,
  nowEpochMs = null,
}) {
  if (
    !isObject(entranceProfile) ||
    entranceProfile.approved !== true ||
    (entranceProfile.origin === "SYNTHETIC_TEST" && !allowSyntheticProfile)
  ) {
    return supportUnknown(["ENTRANCE_PROFILE_UNAPPROVED"]);
  }
  if (facility?.state !== IdentityState.MATCHED || facility?.status !== EvidenceStatus.VERIFIED) {
    return supportUnknown(["FACILITY_NOT_MATCHED"]);
  }
  if (!isObject(entrance)) return supportUnknown(["ENTRANCE_EVIDENCE_MISSING"]);

  if (
    entrance.point_role !== "VEHICLE_ENTRANCE" ||
    entrance.vehicle_usable !== true ||
    entrance.ingress === false
  ) {
    return supportUnknown(["VEHICLE_ENTRANCE_UNQUALIFIED"]);
  }
  if (entrance.exit_only === true) return supportNo(["EXIT_ONLY"]);
  if (entrance.barrier_closed === true) return supportNo(["BARRIER_BLOCKED"]);
  if (entrance.public_customer_access === false) return supportNo(["PUBLIC_ACCESS_RESTRICTED"]);
  if (
    Array.isArray(entrance.supported_vehicle_classes) &&
    !entrance.supported_vehicle_classes.includes(vehicleClass)
  ) return supportNo(["VEHICLE_CLASS_UNSUPPORTED"]);

  if (
    entrance.product !== requestedProduct ||
    entrance.access_mode !== requestedAccessMode
  ) {
    return supportUnknown(["ENTRANCE_SERVICE_SCOPE_MISMATCH"]);
  }
  if (
    !entrance.entrance_id ||
    !entrance.directed_road_id ||
    !entrance.carriageway_id ||
    !Number.isFinite(entrance.lon) ||
    !Number.isFinite(entrance.lat)
  ) {
    return supportUnknown(["ENTRANCE_TOPOLOGY_INCOMPLETE"]);
  }
  if (
    Number.isFinite(nowEpochMs) &&
    Number.isFinite(entrance.expires_at_epoch_ms) &&
    nowEpochMs >= entrance.expires_at_epoch_ms
  ) {
    return supportUnknown(["ENTRANCE_STALE"], EvidenceStatus.STALE);
  }

  return supportYes({
    entrance_id: entrance.entrance_id,
    entrance_revision: entrance.revision ?? null,
    carriageway_id: entrance.carriageway_id,
    directed_road_id: entrance.directed_road_id,
    route_target: { lon: entrance.lon, lat: entrance.lat },
    expires_at_epoch_ms: entrance.expires_at_epoch_ms ?? null,
  });
}

export function evaluateRouteApproach({
  approachProfile,
  allowSyntheticProfile = false,
  facility,
  entrance,
  route,
  expectedRequestKey,
  expectedOriginRevision,
  expectedOptionsRevision,
  expectedVehicleRevision,
  expectedHeadingRevision,
}) {
  if (
    !isObject(approachProfile) ||
    approachProfile.approved !== true ||
    (approachProfile.origin === "SYNTHETIC_TEST" && !allowSyntheticProfile)
  ) {
    return supportUnknown(["APPROACH_PROFILE_UNAPPROVED"]);
  }
  if (facility?.state !== IdentityState.MATCHED) return supportUnknown(["FACILITY_NOT_MATCHED"]);
  if (entrance?.state !== SupportState.SUPPORTED) return supportUnknown(["ENTRANCE_NOT_SUPPORTED"]);
  if (!isObject(route)) return supportUnknown(["ROUTE_OBSERVATION_MISSING"]);

  if (route.summary_only === true) return supportUnknown(["TERMINAL_APPROACH_NOT_PROVEN"]);
  if (route.used_origin_angle_as_destination_heading === true) {
    return supportUnknown(["DESTINATION_HEADING_PROOF_UNSUPPORTED"]);
  }
  if (
    route.request_key !== expectedRequestKey ||
    route.origin_revision !== expectedOriginRevision ||
    route.options_revision !== expectedOptionsRevision ||
    route.vehicle_revision !== expectedVehicleRevision ||
    route.heading_revision !== expectedHeadingRevision
  ) {
    return supportUnknown(["ROUTE_CONTEXT_STALE_OR_MISMATCH"]);
  }
  if (route.requested_entrance_id !== entrance.entrance_id) {
    return supportUnknown(["ROUTE_TARGET_ENTRANCE_MISMATCH"]);
  }
  if (route.returned_terminal_entrance_id !== entrance.entrance_id) {
    return supportNo(["TERMINAL_PATH_WRONG_ENTRANCE"]);
  }
  if (route.crosses_divider === true) return supportNo(["ILLEGAL_DIVIDER_CROSSING"]);
  if (route.exit_only_terminal === true) return supportNo(["EXIT_ONLY_TERMINAL"]);
  if (route.barrier_blocked === true) return supportNo(["TERMINAL_BARRIER_BLOCKED"]);
  if (route.legal_connectivity_verified !== true || route.direction_compatible !== true) {
    return supportUnknown(["TERMINAL_CONNECTIVITY_UNVERIFIED"]);
  }
  if (route.terminal_path_complete !== true) {
    return supportUnknown(["TERMINAL_PATH_INCOMPLETE"]);
  }

  return supportYes({
    route_revision: route.route_revision ?? null,
    request_key: route.request_key,
    entrance_id: entrance.entrance_id,
  });
}

export function composeStationBinding({ facility, entrance, approach }) {
  if (facility?.state === IdentityState.CONFLICT) {
    return idConflict(["FACILITY_CONFLICT", ...(facility.reasons ?? [])]);
  }
  if (facility?.state === IdentityState.AMBIGUOUS) {
    return idAmbiguous(["FACILITY_AMBIGUOUS", ...(facility.reasons ?? [])]);
  }
  if (facility?.state !== IdentityState.MATCHED) {
    return idUnknown(["FACILITY_UNMATCHED", ...(facility?.reasons ?? [])], facility?.status ?? EvidenceStatus.UNVERIFIED);
  }
  if (entrance?.state === SupportState.NOT_SUPPORTED) {
    return idUnknown(["ENTRANCE_NOT_SUPPORTED", ...(entrance.reasons ?? [])]);
  }
  if (entrance?.state !== SupportState.SUPPORTED) {
    return idUnknown(["ENTRANCE_UNKNOWN", ...(entrance?.reasons ?? [])], entrance?.status ?? EvidenceStatus.UNVERIFIED);
  }
  if (approach?.state === SupportState.NOT_SUPPORTED) {
    return idUnknown(["APPROACH_NOT_SUPPORTED", ...(approach.reasons ?? [])]);
  }
  if (approach?.state !== SupportState.SUPPORTED) {
    return idUnknown(["APPROACH_UNKNOWN", ...(approach?.reasons ?? [])], approach?.status ?? EvidenceStatus.UNVERIFIED);
  }

  return idMatched({
    facility_generation: facility.facility_generation ?? null,
    entrance_revision: entrance.entrance_revision ?? null,
    route_revision: approach.route_revision ?? null,
  });
}

export function assessBindingExpiry({
  nowEpochMs,
  clockSessionId,
  currentClockSessionId,
  deadlines = [],
}) {
  if (!validEpoch(nowEpochMs)) return idUnknown(["CLOCK_MAPPING_INVALID"]);
  if (!clockSessionId || clockSessionId !== currentClockSessionId) {
    return idUnknown(["CLOCK_SESSION_CHANGED"]);
  }
  if (!Array.isArray(deadlines) || deadlines.length === 0 || deadlines.some((d) => !validEpoch(d))) {
    return idUnknown(["IDENTITY_DEADLINE_UNKNOWN"]);
  }
  const deadline = Math.min(...deadlines);
  if (nowEpochMs >= deadline) {
    return idUnknown(["IDENTITY_STALE"], EvidenceStatus.STALE, { deadline_epoch_ms: deadline });
  }
  return idMatched({ deadline_epoch_ms: deadline });
}

export function dependencyInvalidation(change) {
  const map = {
    RELOCATION: ["FACILITY", "ENTRANCE", "APPROACH", "PRICE", "OPEN_NOW", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "CONSENT"],
    OPERATOR_CHANGE: ["FACILITY", "PRICE", "OPEN_NOW", "OPEN_AT_ARRIVAL", "CONSENT"],
    ID_REUSE: ["FACILITY", "ENTRANCE", "APPROACH", "PRICE", "OPEN_NOW", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "CONSENT"],
    ADDRESS_REVISION: ["FACILITY", "ENTRANCE", "APPROACH", "PRICE", "OPEN_NOW", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "CONSENT"],
    COORDINATE_REVISION: ["FACILITY", "ENTRANCE", "APPROACH", "PRICE", "OPEN_NOW", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "CONSENT"],
    ENTRANCE_REVISION: ["ENTRANCE", "APPROACH", "OPEN_NOW", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "REACHABILITY", "DETOUR", "CONSENT"],
    ROUTE_REVISION: ["APPROACH", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "REACHABILITY", "DETOUR", "CONSENT"],
    ORIGIN_REVISION: ["APPROACH", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "REACHABILITY", "DETOUR", "CONSENT"],
    HEADING_REVISION: ["APPROACH", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "REACHABILITY", "DETOUR", "CONSENT"],
    OPTIONS_REVISION: ["APPROACH", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "REACHABILITY", "DETOUR", "CONSENT"],
    VEHICLE_REVISION: ["APPROACH", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "REACHABILITY", "DETOUR", "CONSENT"],
    POLICY_REVOKED: ["FACILITY", "ENTRANCE", "APPROACH", "PRICE", "OPEN_NOW", "OPEN_AT_ARRIVAL", "DRIVING_ETA", "CONSENT"],
    REQUEST_CANCELLED: ["APPROACH", "CONSENT"],
  };
  return Object.freeze([...(map[change] ?? [])]);
}

export function reconcileStationSnapshots(previous, next) {
  if (!previous) return { state: "ACCEPT", snapshot: next, reasons: [] };
  if (!next) return { state: "REJECT", snapshot: previous, reasons: ["NEXT_SNAPSHOT_MISSING"] };

  if (
    previous.subject_key !== next.subject_key ||
    previous.incarnation !== next.incarnation
  ) {
    return { state: "REJECT", snapshot: previous, reasons: ["SUBJECT_OR_INCARNATION_CHANGED"] };
  }
  if (next.revision < previous.revision) {
    return { state: "OBSOLETE", snapshot: previous, reasons: ["OLDER_REVISION"] };
  }
  if (
    next.revision === previous.revision &&
    next.content_hash !== previous.content_hash
  ) {
    return { state: "CONFLICT", snapshot: null, reasons: ["EQUAL_REVISION_CONTENT_CONFLICT"] };
  }
  return { state: "ACCEPT", snapshot: next, reasons: [] };
}

export function bindDependentEvidence({
  composite,
  evidenceBinding,
  currentBinding,
}) {
  if (composite?.state !== IdentityState.MATCHED || composite?.status !== EvidenceStatus.VERIFIED) {
    return { bound: false, reasons: ["COMPOSITE_IDENTITY_NOT_MATCHED"] };
  }
  const fields = [
    "facility_generation",
    "entrance_revision",
    "route_revision",
    "product",
    "incarnation",
  ];
  const mismatches = fields.filter((key) => evidenceBinding?.[key] !== currentBinding?.[key]);
  if (mismatches.length > 0) {
    return { bound: false, reasons: ["DEPENDENCY_BINDING_MISMATCH"] };
  }
  return { bound: true, reasons: [] };
}

export function validateConsentBinding(consent, currentBinding) {
  if (!isObject(consent) || consent.accepted !== true) {
    return { valid: false, reasons: ["CONSENT_MISSING"] };
  }
  if (consent.binding_fingerprint !== bindingFingerprint(currentBinding)) {
    return { valid: false, reasons: ["CONSENT_BINDING_CHANGED"] };
  }
  return { valid: true, reasons: [] };
}

export function bindingFingerprint(binding) {
  return JSON.stringify([
    binding?.facility_generation ?? null,
    binding?.entrance_revision ?? null,
    binding?.route_revision ?? null,
    binding?.product ?? null,
    binding?.incarnation ?? null,
  ]);
}

export function normalizeTrustedIdentityObservation(raw, {
  trustedAdapter = false,
  sourceKind = "SYNTHETIC_TEST",
} = {}) {
  if (!trustedAdapter) {
    return {
      trusted: false,
      source_kind: "UNTRUSTED",
      authority_verified: false,
      reasons: ["CALLER_CANNOT_ASSERT_AUTHORITY"],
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

export function sanitizeIdentityError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "SOURCE_UNAVAILABLE";
  return {
    code,
    message: "Station identity source unavailable (" + code + ").",
    retryable: false,
  };
}
