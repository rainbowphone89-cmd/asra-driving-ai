export const STATION_IDENTITY_CONTRACT_VERSION = "fuel-station-identity-evidence.v1";

export const LIVE_IDENTITY_REGISTRY = Object.freeze({
  enabled: false,
  approvedAddressProfiles: Object.freeze([]),
  approvedCrsProfiles: Object.freeze([]),
  approvedEntranceProfiles: Object.freeze([]),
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

export const ApproachState = Object.freeze({
  SUPPORTED: "SUPPORTED",
  NOT_SUPPORTED: "NOT_SUPPORTED",
  UNKNOWN: "UNKNOWN",
  CONFLICT: "CONFLICT",
});

const SAFE_ERROR_CODES = new Set([
  "SOURCE_UNAVAILABLE",
  "IDENTITY_UNAVAILABLE",
  "ADDRESS_UNAVAILABLE",
  "CRS_UNAVAILABLE",
  "ENTRANCE_UNAVAILABLE",
  "ROUTE_UNAVAILABLE",
  "STALE_CONTEXT",
  "CONFLICT",
]);

function plainObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function unique(values) {
  return [...new Set(values)];
}

function normalizeText(value) {
  if (typeof value !== "string") return null;
  return value.normalize("NFC").trim().replace(/\s+/gu, " ");
}

export function namespacedSubject(namespace, id) {
  const ns = normalizeText(namespace);
  const rawId = typeof id === "string" ? id : "";
  if (!ns || !rawId || rawId.length > 160 || /[\u0000-\u001f]/u.test(rawId)) {
    throw new Error("Invalid namespaced subject.");
  }
  return ns + ":" + rawId;
}

export function normalizeTypedAddress(address) {
  if (!plainObject(address)) return { valid: false, reasons: ["ADDRESS_NOT_OBJECT"] };
  const kind = address.kind;
  if (!["ROAD", "LOT"].includes(kind)) {
    return { valid: false, reasons: ["ADDRESS_KIND_INVALID"] };
  }

  const normalized = {
    kind,
    admin_code: normalizeText(address.admin_code),
    legal_dong_code: normalizeText(address.legal_dong_code),
    admin_dong_code: normalizeText(address.admin_dong_code),
    road_code: normalizeText(address.road_code),
    road_name: normalizeText(address.road_name),
    main_number: address.main_number ?? null,
    sub_number: address.sub_number ?? null,
    lot_main: address.lot_main ?? null,
    lot_sub: address.lot_sub ?? null,
    mountain: address.mountain === true ? true : address.mountain === false ? false : null,
    underground: address.underground === true ? true : address.underground === false ? false : null,
    raw: typeof address.raw === "string" ? address.raw : null,
  };

  const reasons = [];
  if (!normalized.admin_code) reasons.push("ADMIN_CODE_MISSING");
  if (kind === "ROAD") {
    if (!normalized.road_code || normalized.main_number == null) reasons.push("ROAD_COMPONENT_MISSING");
  } else {
    if (!normalized.legal_dong_code || normalized.lot_main == null) reasons.push("LOT_COMPONENT_MISSING");
  }
  return { valid: reasons.length === 0, value: normalized, reasons };
}

function sameNullableStrict(a, b) {
  return a === b;
}

export function compareSameTypeAddress(leftRaw, rightRaw) {
  const left = normalizeTypedAddress(leftRaw);
  const right = normalizeTypedAddress(rightRaw);
  if (!left.valid || !right.valid) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: unique([...left.reasons, ...right.reasons]) };
  }
  if (left.value.kind !== right.value.kind) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["ADDRESS_KIND_DIFFERENT"] };
  }

  const a = left.value;
  const b = right.value;
  const common = a.admin_code === b.admin_code;
  if (!common) return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["ADMIN_CODE_DIFFERENT"] };

  if (a.kind === "ROAD") {
    const eq =
      a.road_code === b.road_code &&
      a.main_number === b.main_number &&
      sameNullableStrict(a.sub_number, b.sub_number) &&
      sameNullableStrict(a.underground, b.underground);
    return {
      equivalent: eq,
      status: eq ? EvidenceStatus.VERIFIED : EvidenceStatus.UNVERIFIED,
      reasons: eq ? [] : ["ROAD_COMPONENT_DIFFERENT"],
    };
  }

  const eq =
    a.legal_dong_code === b.legal_dong_code &&
    a.lot_main === b.lot_main &&
    sameNullableStrict(a.lot_sub, b.lot_sub) &&
    sameNullableStrict(a.mountain, b.mountain);
  return {
    equivalent: eq,
    status: eq ? EvidenceStatus.VERIFIED : EvidenceStatus.UNVERIFIED,
    reasons: eq ? [] : ["LOT_COMPONENT_DIFFERENT"],
  };
}

export function assessOfficialAddressRelation({
  left,
  right,
  relation,
  nowEpochMs,
  allowSynthetic = false,
}) {
  const l = normalizeTypedAddress(left);
  const r = normalizeTypedAddress(right);
  if (!l.valid || !r.valid) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["ADDRESS_UNQUALIFIED"] };
  }

  if (l.value.kind === r.value.kind) return compareSameTypeAddress(left, right);

  if (
    !plainObject(relation) ||
    relation.approved !== true ||
    (relation.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["OFFICIAL_ADDRESS_RELATION_MISSING"] };
  }
  if (
    relation.left_kind !== l.value.kind ||
    relation.right_kind !== r.value.kind ||
    relation.one_to_one !== true ||
    relation.scope_complete !== true
  ) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["OFFICIAL_ADDRESS_RELATION_AMBIGUOUS"] };
  }
  if (
    Number.isFinite(relation.valid_from_epoch_ms) &&
    nowEpochMs < relation.valid_from_epoch_ms
  ) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["OFFICIAL_ADDRESS_RELATION_NOT_EFFECTIVE"] };
  }
  if (
    Number.isFinite(relation.valid_until_epoch_ms) &&
    nowEpochMs >= relation.valid_until_epoch_ms
  ) {
    return { equivalent: false, status: EvidenceStatus.STALE, reasons: ["OFFICIAL_ADDRESS_RELATION_STALE"] };
  }
  return { equivalent: true, status: EvidenceStatus.VERIFIED, reasons: [], relation_id: relation.relation_id ?? null };
}

export function assessAdminAlias({
  oldCode,
  newCode,
  crosswalk,
  nowEpochMs,
  allowSynthetic = false,
}) {
  if (oldCode === newCode) return { equivalent: true, status: EvidenceStatus.VERIFIED, reasons: [] };
  if (
    !plainObject(crosswalk) ||
    crosswalk.approved !== true ||
    (crosswalk.origin === "SYNTHETIC_TEST" && !allowSynthetic) ||
    crosswalk.old_code !== oldCode ||
    crosswalk.new_code !== newCode
  ) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["ADMIN_CROSSWALK_MISSING"] };
  }
  if (Number.isFinite(crosswalk.effective_from_epoch_ms) && nowEpochMs < crosswalk.effective_from_epoch_ms) {
    return { equivalent: false, status: EvidenceStatus.UNVERIFIED, reasons: ["ADMIN_CROSSWALK_NOT_EFFECTIVE"] };
  }
  return { equivalent: true, status: EvidenceStatus.VERIFIED, reasons: [] };
}

export function validateGeometryObservation(observation) {
  if (!plainObject(observation)) return { valid: false, reasons: ["GEOMETRY_MISSING"] };
  const reasons = [];
  if (!Number.isFinite(observation.x) || !Number.isFinite(observation.y)) reasons.push("GEOMETRY_NONFINITE");
  if (!observation.axis_order) reasons.push("AXIS_ORDER_MISSING");
  if (!observation.unit) reasons.push("UNIT_MISSING");
  if (!observation.crs_definition_id) reasons.push("CRS_DEFINITION_MISSING");
  if (Math.abs(observation.x ?? 0) > 1e12 || Math.abs(observation.y ?? 0) > 1e12) reasons.push("GEOMETRY_OVERFLOW");
  return { valid: reasons.length === 0, reasons };
}

export function qualifyCrsTransform({
  sourceGeometry,
  targetGeometry,
  profile,
  controlReport,
  nowEpochMs,
  allowSynthetic = false,
}) {
  const source = validateGeometryObservation(sourceGeometry);
  const target = validateGeometryObservation(targetGeometry);
  if (!source.valid || !target.valid) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: unique([...source.reasons, ...target.reasons]) };
  }

  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["CRS_PROFILE_UNAPPROVED"] };
  }

  const required = ["source_datum","source_projection","source_unit","source_axis_order","target_crs","operation_version"];
  const missing = required.filter((key) => !profile[key]);
  if (missing.length > 0) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["CRS_DEFINITION_INCOMPLETE"] };
  }

  if (
    sourceGeometry.unit !== profile.source_unit ||
    sourceGeometry.axis_order !== profile.source_axis_order ||
    sourceGeometry.crs_definition_id !== profile.source_crs_definition_id
  ) {
    return { qualified: false, status: EvidenceStatus.CONFLICT, reasons: ["SOURCE_GEOMETRY_PROFILE_CONFLICT"] };
  }
  if (targetGeometry.crs_definition_id !== profile.target_crs) {
    return { qualified: false, status: EvidenceStatus.CONFLICT, reasons: ["TARGET_GEOMETRY_PROFILE_CONFLICT"] };
  }
  if (
    plainObject(profile.domain) &&
    (
      sourceGeometry.x < profile.domain.min_x ||
      sourceGeometry.x > profile.domain.max_x ||
      sourceGeometry.y < profile.domain.min_y ||
      sourceGeometry.y > profile.domain.max_y
    )
  ) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["SOURCE_OUTSIDE_APPROVED_DOMAIN"] };
  }

  if (
    !plainObject(controlReport) ||
    controlReport.approved !== true ||
    controlReport.operation_version !== profile.operation_version ||
    controlReport.independent_controls !== true ||
    controlReport.held_out_count < 1 ||
    controlReport.circular_source === true
  ) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["CONTROL_REPORT_UNQUALIFIED"] };
  }

  if (
    !Number.isFinite(controlReport.max_residual_m) ||
    !Number.isFinite(controlReport.rmse_m) ||
    !Number.isFinite(controlReport.max_bias_m) ||
    !Number.isFinite(controlReport.approved_max_residual_m) ||
    !Number.isFinite(controlReport.approved_max_rmse_m) ||
    !Number.isFinite(controlReport.approved_max_bias_m)
  ) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["CONTROL_THRESHOLD_UNAPPROVED"] };
  }

  if (controlReport.domain_gap === true || controlReport.outlier_unresolved === true) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["CONTROL_REPORT_DOMAIN_OR_OUTLIER_GAP"] };
  }
  if (
    controlReport.max_residual_m > controlReport.approved_max_residual_m ||
    controlReport.rmse_m > controlReport.approved_max_rmse_m ||
    Math.abs(controlReport.max_bias_m) > controlReport.approved_max_bias_m
  ) {
    return { qualified: false, status: EvidenceStatus.UNVERIFIED, reasons: ["CONTROL_REPORT_THRESHOLD_FAILED"] };
  }

  if (Number.isFinite(profile.valid_until_epoch_ms) && nowEpochMs >= profile.valid_until_epoch_ms) {
    return { qualified: false, status: EvidenceStatus.STALE, reasons: ["CRS_PROFILE_STALE"] };
  }

  return {
    qualified: true,
    status: EvidenceStatus.VERIFIED,
    reasons: [],
    transform_evidence_id: controlReport.report_id ?? null,
    residual_report: {
      signed_dx_m: controlReport.signed_dx_m ?? null,
      signed_dy_m: controlReport.signed_dy_m ?? null,
      rmse_m: controlReport.rmse_m,
      max_residual_m: controlReport.max_residual_m,
    },
  };
}

export function assessFacilityIdentity({
  requestedSubject,
  returnedSubject,
  addressEvidence,
  crsEvidence,
  uniqueCandidateCount,
  coverageComplete,
  incarnationMatches = true,
  operatorMatches = true,
  productScopeMatches = true,
}) {
  if (!requestedSubject || !returnedSubject) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["PROVIDER_ID_MISSING"] };
  }
  if (requestedSubject !== returnedSubject) {
    return { state: IdentityState.CONFLICT, status: EvidenceStatus.CONFLICT, reasons: ["PROVIDER_ID_MISMATCH"] };
  }
  if (coverageComplete !== true) {
    return { state: IdentityState.AMBIGUOUS, status: EvidenceStatus.UNVERIFIED, reasons: ["CANDIDATE_COVERAGE_INCOMPLETE"] };
  }
  if (!Number.isInteger(uniqueCandidateCount) || uniqueCandidateCount < 1) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["NO_CANDIDATE"] };
  }
  if (uniqueCandidateCount > 1) {
    return { state: IdentityState.AMBIGUOUS, status: EvidenceStatus.UNVERIFIED, reasons: ["MULTIPLE_PLAUSIBLE_CANDIDATES"] };
  }
  if (!incarnationMatches || !operatorMatches || !productScopeMatches) {
    return { state: IdentityState.CONFLICT, status: EvidenceStatus.CONFLICT, reasons: ["INCARNATION_OPERATOR_OR_PRODUCT_CONFLICT"] };
  }
  if (addressEvidence?.status !== EvidenceStatus.VERIFIED || addressEvidence?.equivalent !== true) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["ADDRESS_NOT_VERIFIED"] };
  }
  if (crsEvidence?.status !== EvidenceStatus.VERIFIED || crsEvidence?.qualified !== true) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["COORDINATE_NOT_VERIFIED"] };
  }
  return { state: IdentityState.MATCHED, status: EvidenceStatus.VERIFIED, reasons: [] };
}

export function assessVehicleEntrance({
  facilityIdentity,
  entrance,
  policy,
  allowSynthetic = false,
}) {
  if (facilityIdentity?.state !== IdentityState.MATCHED || facilityIdentity?.status !== EvidenceStatus.VERIFIED) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["FACILITY_IDENTITY_NOT_MATCHED"] };
  }
  if (!plainObject(entrance)) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["ENTRANCE_MISSING"] };
  }
  if (entrance.point_type !== "VEHICLE_ENTRANCE") {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["ENTRANCE_POINT_TYPE_UNQUALIFIED"] };
  }
  if (
    !plainObject(policy) ||
    policy.approved !== true ||
    (policy.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["ENTRANCE_POLICY_UNAPPROVED"] };
  }
  const reasons=[];
  if (entrance.station_subject !== policy.station_subject) reasons.push("ENTRANCE_STATION_MISMATCH");
  if (entrance.product !== policy.product) reasons.push("ENTRANCE_PRODUCT_MISMATCH");
  if (entrance.directed_road_segment_id !== policy.directed_road_segment_id) reasons.push("DIRECTION_BINDING_MISMATCH");
  if (entrance.access_mode !== policy.access_mode) reasons.push("ACCESS_MODE_MISMATCH");
  if (entrance.exit_only === true) reasons.push("EXIT_ONLY");
  if (entrance.barrier_restricted === true) reasons.push("BARRIER_RESTRICTED");
  if (entrance.vehicle_supported !== true) reasons.push("VEHICLE_UNSUPPORTED");
  if (reasons.length > 0) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons };
  }
  return {
    state: IdentityState.MATCHED,
    status: EvidenceStatus.VERIFIED,
    entrance_id: entrance.entrance_id,
    reasons: [],
  };
}

export function assessDirectedApproach({
  entranceIdentity,
  routeObservation,
  expectedEntranceId,
  expectedDirectedRoadSegmentId,
  currentCarriagewayCompatible,
}) {
  if (entranceIdentity?.state !== IdentityState.MATCHED) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, reasons: ["ENTRANCE_NOT_MATCHED"] };
  }
  if (!plainObject(routeObservation) || routeObservation.route_success !== true) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, reasons: ["TERMINAL_PATH_EVIDENCE_MISSING"] };
  }
  if (
    routeObservation.terminal_entrance_id !== expectedEntranceId ||
    routeObservation.terminal_directed_road_segment_id !== expectedDirectedRoadSegmentId
  ) {
    return { state: ApproachState.NOT_SUPPORTED, status: EvidenceStatus.VERIFIED, reasons: ["TERMINAL_PATH_WRONG_ENTRANCE_OR_DIRECTION"] };
  }
  if (routeObservation.crosses_divider === true || routeObservation.illegal_maneuver === true) {
    return { state: ApproachState.NOT_SUPPORTED, status: EvidenceStatus.VERIFIED, reasons: ["ILLEGAL_OR_DIVIDER_CROSSING_APPROACH"] };
  }
  if (routeObservation.used_origin_angle_as_destination_heading === true) {
    return { state: ApproachState.UNKNOWN, status: EvidenceStatus.UNVERIFIED, reasons: ["DESTINATION_HEADING_PROOF_UNSUPPORTED"] };
  }
  if (currentCarriagewayCompatible !== true) {
    return { state: ApproachState.NOT_SUPPORTED, status: EvidenceStatus.VERIFIED, reasons: ["CURRENT_CARRIAGEWAY_INCOMPATIBLE"] };
  }
  return { state: ApproachState.SUPPORTED, status: EvidenceStatus.VERIFIED, reasons: [] };
}

export function evaluateCompositeBinding({
  allowSynthetic = false,
  authorityProfile,
  facilityIdentity,
  entranceIdentity,
  approach,
  dependencies,
  nowEpochMs,
  currentRevisions,
  consentRevision = null,
  requestCancelled = false,
}) {
  if (!LIVE_IDENTITY_REGISTRY.enabled && !allowSynthetic) {
    return {
      state: IdentityState.UNMATCHED,
      status: EvidenceStatus.UNVERIFIED,
      authorization: false,
      reasons: ["APPROVED_IDENTITY_REGISTRY_EMPTY"],
    };
  }
  if (
    !plainObject(authorityProfile) ||
    authorityProfile.approved !== true ||
    (authorityProfile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["AUTHORITY_PROFILE_UNAPPROVED"] };
  }
  if (authorityProfile.rights_revoked === true) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["AUTHORITY_RIGHTS_REVOKED"] };
  }
  if (requestCancelled) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["REQUEST_CANCELLED"] };
  }
  if (Number.isFinite(authorityProfile.valid_until_epoch_ms) && nowEpochMs >= authorityProfile.valid_until_epoch_ms) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.STALE, authorization: false, reasons: ["AUTHORITY_PROFILE_STALE"] };
  }

  const dep = dependencies ?? {};
  const revisions = currentRevisions ?? {};
  const revisionPairs = [
    ["address_revision","address_revision"],
    ["coordinate_revision","coordinate_revision"],
    ["detail_revision","detail_revision"],
    ["entrance_revision","entrance_revision"],
    ["route_revision","route_revision"],
    ["origin_revision","origin_revision"],
    ["heading_revision","heading_revision"],
    ["options_revision","options_revision"],
    ["product_revision","product_revision"],
    ["incarnation_revision","incarnation_revision"],
  ];
  for (const [keyA,keyB] of revisionPairs) {
    if (dep[keyA] != null && revisions[keyB] != null && dep[keyA] !== revisions[keyB]) {
      return { state: IdentityState.UNMATCHED, status: EvidenceStatus.STALE, authorization: false, reasons: ["DEPENDENCY_REVISION_CHANGED"] };
    }
  }

  const deadlines = Array.isArray(dep.deadlines_epoch_ms)
    ? dep.deadlines_epoch_ms.filter(Number.isFinite)
    : [];
  if (deadlines.length === 0) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["DEPENDENCY_DEADLINE_UNKNOWN"] };
  }
  if (nowEpochMs >= Math.min(...deadlines)) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.STALE, authorization: false, reasons: ["DEPENDENCY_STALE"] };
  }

  if (dep.clock_session_ok !== true) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["CLOCK_SESSION_UNQUALIFIED"] };
  }
  if (facilityIdentity?.status === EvidenceStatus.CONFLICT) {
    return { state: IdentityState.CONFLICT, status: EvidenceStatus.CONFLICT, authorization: false, reasons: ["FACILITY_CONFLICT"] };
  }
  if (facilityIdentity?.state === IdentityState.AMBIGUOUS) {
    return { state: IdentityState.AMBIGUOUS, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["FACILITY_AMBIGUOUS"] };
  }
  if (
    facilityIdentity?.state !== IdentityState.MATCHED ||
    entranceIdentity?.state !== IdentityState.MATCHED ||
    approach?.state !== ApproachState.SUPPORTED
  ) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, authorization: false, reasons: ["FACILITY_ENTRANCE_APPROACH_INCOMPLETE"] };
  }

  if (consentRevision != null && dep.identity_revision != null && consentRevision !== dep.identity_revision) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.STALE, authorization: false, reasons: ["CONSENT_IDENTITY_REVISION_STALE"] };
  }

  return {
    state: IdentityState.MATCHED,
    status: EvidenceStatus.VERIFIED,
    authorization: false,
    identity_revision: dep.identity_revision ?? null,
    reasons: [],
  };
}

export function bindDependentEvidence({
  composite,
  priceSubject,
  openSubject,
  routeSubject,
  expectedSubject,
  productRevisionMatches = true,
  incarnationRevisionMatches = true,
}) {
  if (
    composite?.state !== IdentityState.MATCHED ||
    composite?.status !== EvidenceStatus.VERIFIED ||
    priceSubject !== expectedSubject ||
    openSubject !== expectedSubject ||
    routeSubject !== expectedSubject ||
    productRevisionMatches !== true ||
    incarnationRevisionMatches !== true
  ) {
    return { bound: false, reasons: ["DEPENDENT_EVIDENCE_SUBJECT_OR_REVISION_MISMATCH"] };
  }
  return { bound: true, reasons: [] };
}

export function reconcileIdentityRecord(previous, next) {
  if (!previous) return { state: "ACCEPT", record: next, reasons: [] };
  if (!next) return { state: "REJECT", record: previous, reasons: ["NEXT_RECORD_MISSING"] };
  if (previous.subject !== next.subject) return { state: "REJECT", record: previous, reasons: ["SUBJECT_CHANGED"] };

  if (next.revision < previous.revision) {
    return { state: "OBSOLETE", record: previous, reasons: ["OLDER_REVISION"] };
  }
  if (next.revision === previous.revision) {
    const comparable = JSON.stringify({ ...previous, received_at: null }) === JSON.stringify({ ...next, received_at: null });
    if (!comparable) return { state: "CONFLICT", record: null, reasons: ["EQUAL_REVISION_CONFLICT"] };
  }
  if (next.supersedes_revision != null && next.supersedes_revision !== previous.revision) {
    return { state: "REJECT", record: previous, reasons: ["SUPERSESSION_CHAIN_INVALID"] };
  }
  return { state: "ACCEPT", record: next, reasons: [] };
}

export function sanitizeIdentityError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "IDENTITY_UNAVAILABLE";
  return {
    code,
    message: "Station identity evidence unavailable (" + code + ").",
    retryable: false,
  };
}

export function normalizeTrustedIdentityObservation(raw, {
  trustedAdapter = false,
  sourceKind = "SYNTHETIC_TEST",
}) {
  if (!trustedAdapter) {
    return {
      trusted: false,
      source_kind: "UNTRUSTED",
      authority_verified: false,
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
