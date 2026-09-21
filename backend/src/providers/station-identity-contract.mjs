export const STATION_IDENTITY_CONTRACT_VERSION = "fuel-station-identity-evidence.v1";

export const LIVE_IDENTITY_REGISTRY = Object.freeze({
  enabled: false,
  approvedAddressProfiles: Object.freeze([]),
  approvedCrsProfiles: Object.freeze([]),
  approvedEntranceProfiles: Object.freeze([]),
  approvedApproachProfiles: Object.freeze([]),
});

export const IdentityState = Object.freeze({
  MATCHED: "MATCHED",
  UNMATCHED: "UNMATCHED",
  AMBIGUOUS: "AMBIGUOUS",
  CONFLICT: "CONFLICT",
});

export const LayerState = Object.freeze({
  SUPPORTED: "SUPPORTED",
  NOT_SUPPORTED: "NOT_SUPPORTED",
  UNKNOWN: "UNKNOWN",
});

export const EvidenceStatus = Object.freeze({
  VERIFIED: "VERIFIED",
  UNVERIFIED: "UNVERIFIED",
  STALE: "STALE",
  CONFLICT: "CONFLICT",
});

function isObject(v) {
  return v !== null && typeof v === "object" && !Array.isArray(v);
}

function normalizeText(v) {
  return typeof v === "string" ? v.normalize("NFC").replace(/\s+/g, " ").trim() : null;
}

function unique(values) {
  return [...new Set(values)];
}

function result(state, status, satisfied, reasons = [], extra = {}) {
  return {
    state,
    status,
    satisfied,
    reasons: unique(reasons),
    authorization: false,
    ...extra,
  };
}

function unmatched(reasons, extra={}) {
  return result(IdentityState.UNMATCHED, EvidenceStatus.UNVERIFIED, null, reasons, extra);
}

function ambiguous(reasons, extra={}) {
  return result(IdentityState.AMBIGUOUS, EvidenceStatus.UNVERIFIED, null, reasons, extra);
}

function conflict(reasons, extra={}) {
  return result(IdentityState.CONFLICT, EvidenceStatus.CONFLICT, null, reasons, extra);
}

function matched(extra={}) {
  return result(IdentityState.MATCHED, EvidenceStatus.VERIFIED, true, [], extra);
}

function layerUnknown(reasons, status=EvidenceStatus.UNVERIFIED, extra={}) {
  return result(LayerState.UNKNOWN, status, null, reasons, extra);
}

function layerUnsupported(reasons, extra={}) {
  return result(LayerState.NOT_SUPPORTED, EvidenceStatus.VERIFIED, false, reasons, extra);
}

function layerSupported(extra={}) {
  return result(LayerState.SUPPORTED, EvidenceStatus.VERIFIED, true, [], extra);
}

export function namespacedSubject(namespace, id) {
  if (typeof namespace !== "string" || !namespace || typeof id !== "string" || !id) {
    throw new Error("Invalid namespaced subject.");
  }
  if (/[\u0000-\u001f]/u.test(namespace) || /[\u0000-\u001f]/u.test(id)) {
    throw new Error("Invalid namespaced subject.");
  }
  return namespace + ":" + id;
}

export function normalizeTypedAddress(address) {
  if (!isObject(address)) return null;
  return {
    type: address.type ?? null,
    country: normalizeText(address.country),
    province: normalizeText(address.province),
    city: normalizeText(address.city),
    district: normalizeText(address.district),
    legal_dong: normalizeText(address.legal_dong),
    administrative_dong: normalizeText(address.administrative_dong),
    road_name: normalizeText(address.road_name),
    building_main: address.building_main ?? null,
    building_sub: address.building_sub ?? null,
    lot_main: address.lot_main ?? null,
    lot_sub: address.lot_sub ?? null,
    mountain: address.mountain ?? null,
    underground: address.underground ?? null,
    raw: typeof address.raw === "string" ? address.raw : null,
  };
}

export function compareSameTypeAddress(a, b) {
  const left=normalizeTypedAddress(a), right=normalizeTypedAddress(b);
  if (!left || !right) return { equivalent:false, reasons:["ADDRESS_MISSING"] };
  if (left.type !== right.type) return { equivalent:false, reasons:["ADDRESS_TYPE_DIFFERS"] };
  const fields = left.type === "ROAD"
    ? ["country","province","city","district","legal_dong","road_name","building_main","building_sub","underground"]
    : ["country","province","city","district","legal_dong","lot_main","lot_sub","mountain"];
  const reasons=[];
  for (const key of fields) {
    if (left[key] == null || right[key] == null) {
      reasons.push("ADDRESS_COMPONENT_MISSING:" + key);
      continue;
    }
    if (String(left[key]) !== String(right[key])) reasons.push("ADDRESS_COMPONENT_DIFFERS:" + key);
  }
  return { equivalent:reasons.length===0, reasons, left, right };
}

export function assessAddressEquivalence({
  left,
  right,
  officialRelation=null,
  allowSynthetic=false,
}) {
  const sameType=compareSameTypeAddress(left,right);
  if (sameType.equivalent) return layerSupported({ basis:"SAME_TYPE_COMPONENT_EQUALITY" });
  if (left?.type === right?.type) return layerUnknown(sameType.reasons);

  if (!officialRelation) return layerUnknown(["OFFICIAL_ROAD_LOT_RELATION_MISSING"]);
  if (
    officialRelation.approved !== true ||
    (officialRelation.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) return layerUnknown(["ADDRESS_RELATION_UNAPPROVED"]);
  if (officialRelation.ambiguous === true || officialRelation.one_to_many === true) {
    return { ...layerUnknown(["ADDRESS_RELATION_AMBIGUOUS"]), state:IdentityState.AMBIGUOUS };
  }
  if (officialRelation.equivalent !== true) return layerUnsupported(["OFFICIAL_RELATION_DISTINCT"]);

  return layerSupported({
    basis:"OFFICIAL_ROAD_LOT_RELATION",
    relation_id:officialRelation.relation_id ?? null,
    valid_until_epoch_ms:officialRelation.valid_until_epoch_ms ?? null,
  });
}

export function validateCoordinateObservation(obs) {
  if (!isObject(obs)) return { valid:false, reasons:["COORDINATE_MISSING"] };
  const reasons=[];
  if (!Number.isFinite(obs.x) || !Number.isFinite(obs.y)) reasons.push("COORDINATE_NONFINITE");
  if (!obs.provider_crs_label) reasons.push("CRS_LABEL_MISSING");
  if (!obs.point_role) reasons.push("POINT_ROLE_MISSING");
  if (obs.axis_order !== "XY") reasons.push("AXIS_ORDER_UNQUALIFIED");
  if (obs.unit && !["METER","DEGREE"].includes(obs.unit)) reasons.push("UNIT_UNSUPPORTED");
  return { valid:reasons.length===0, reasons };
}

export function qualifyCrsProfile(profile,{allowSynthetic=false}={}) {
  if (!isObject(profile) || profile.approved !== true) return layerUnknown(["CRS_PROFILE_UNAPPROVED"]);
  if (profile.origin==="SYNTHETIC_TEST" && !allowSynthetic) return layerUnknown(["SYNTHETIC_CRS_PROFILE_NOT_LIVE"]);
  const required=["datum","ellipsoid","projection","unit","axis_order","operation_version","supported_area","control_report_id"];
  const missing=required.filter((k)=>profile[k]==null);
  if (missing.length) return layerUnknown(missing.map((k)=>"CRS_FIELD_MISSING:"+k));
  if (!["METER","DEGREE"].includes(profile.unit)) return layerUnknown(["CRS_UNIT_UNSUPPORTED"]);
  return layerSupported({ profile_id:profile.profile_id ?? null });
}

export function validateControlReport(report,{allowSynthetic=false}={}) {
  if (!isObject(report) || report.approved !== true) return layerUnknown(["CONTROL_REPORT_UNAPPROVED"]);
  if (report.origin==="SYNTHETIC_TEST" && !allowSynthetic) return layerUnknown(["SYNTHETIC_CONTROL_REPORT_NOT_LIVE"]);
  const reasons=[];
  if (!Number.isSafeInteger(report.reference_count) || report.reference_count < 1) reasons.push("CONTROL_REFERENCE_SET_MISSING");
  if (!Number.isSafeInteger(report.holdout_count) || report.holdout_count < 1) reasons.push("CONTROL_HOLDOUT_SET_MISSING");
  if (report.independent_sources !== true) reasons.push("CONTROL_INDEPENDENCE_MISSING");
  if (report.same_source_circular === true) reasons.push("CONTROL_CIRCULAR");
  if (report.domain_coverage_complete !== true) reasons.push("CONTROL_DOMAIN_GAP");
  if (report.unexplained_outliers === true) reasons.push("CONTROL_OUTLIER_UNRESOLVED");
  if (!Number.isFinite(report.horizontal_rmse_m)) reasons.push("CONTROL_RMSE_INVALID");
  if (!Number.isFinite(report.max_residual_m)) reasons.push("CONTROL_MAX_RESIDUAL_INVALID");
  if (!Number.isFinite(report.bias_e_m) || !Number.isFinite(report.bias_n_m)) reasons.push("CONTROL_BIAS_INVALID");
  if (report.acceptance_policy_approved !== true) reasons.push("CONTROL_THRESHOLD_POLICY_UNAPPROVED");
  if (reasons.length) return layerUnknown(reasons);
  return layerSupported({
    report_id:report.report_id ?? null,
    horizontal_rmse_m:report.horizontal_rmse_m,
    max_residual_m:report.max_residual_m,
  });
}

export function assessFacilityIdentity({
  requestedProviderSubject,
  returnedProviderSubject,
  leftAddress,
  rightAddress,
  officialAddressRelation=null,
  addressAllowSynthetic=false,
  businessScopeCompatible=false,
  productScopeCompatible=false,
  branchDirectionCompatible=false,
  geometryObservation=null,
  crsProfile=null,
  controlReport=null,
  allowSyntheticGeometry=false,
  plausibleCandidateCount=0,
  lifecycle=null,
  nowEpochMs=Date.now(),
}) {
  if (!requestedProviderSubject || !returnedProviderSubject) return unmatched(["PROVIDER_SUBJECT_MISSING"]);
  if (requestedProviderSubject !== returnedProviderSubject) return conflict(["PROVIDER_SUBJECT_MISMATCH"]);
  if (lifecycle?.revoked===true) return unmatched(["STATION_INCARCERATION_REVOKED"]);
  if (Number.isFinite(lifecycle?.expires_at_epoch_ms) && nowEpochMs >= lifecycle.expires_at_epoch_ms) {
    return result(IdentityState.UNMATCHED,EvidenceStatus.STALE,null,["IDENTITY_EXPIRED"]);
  }
  if (lifecycle?.relocated===true || lifecycle?.id_reused===true || lifecycle?.operator_changed===true) {
    return unmatched(["STATION_LIFECYCLE_REQUALIFICATION_REQUIRED"]);
  }
  if (plausibleCandidateCount > 1) return ambiguous(["MULTIPLE_PLAUSIBLE_FACILITIES"]);
  if (plausibleCandidateCount < 1) return unmatched(["NO_UNIQUE_FACILITY_CANDIDATE"]);

  const address=assessAddressEquivalence({
    left:leftAddress,right:rightAddress,officialRelation:officialAddressRelation,allowSynthetic:addressAllowSynthetic
  });
  if (address.state===IdentityState.AMBIGUOUS) return ambiguous(address.reasons);
  if (address.status!==EvidenceStatus.VERIFIED || address.satisfied!==true) return unmatched(address.reasons);

  if (!businessScopeCompatible) return unmatched(["BUSINESS_SCOPE_UNQUALIFIED"]);
  if (!productScopeCompatible) return unmatched(["PRODUCT_SCOPE_UNQUALIFIED"]);
  if (!branchDirectionCompatible) return unmatched(["BRANCH_DIRECTION_UNQUALIFIED"]);

  const geometry=validateCoordinateObservation(geometryObservation);
  if (!geometry.valid) return unmatched(geometry.reasons);
  const crs=qualifyCrsProfile(crsProfile,{allowSynthetic:allowSyntheticGeometry});
  if (crs.status!==EvidenceStatus.VERIFIED) return unmatched(crs.reasons);
  const controls=validateControlReport(controlReport,{allowSynthetic:allowSyntheticGeometry});
  if (controls.status!==EvidenceStatus.VERIFIED) return unmatched(controls.reasons);

  return matched({
    layer:"FACILITY",
    facility_generation:lifecycle?.generation ?? null,
    address_basis:address.basis ?? null,
    crs_profile_id:crs.profile_id ?? null,
    control_report_id:controls.report_id ?? null,
  });
}

export function assessEntranceBinding({
  facility,
  entrance,
  requestedProduct,
  requestedAccessMode,
  allowSynthetic=false,
}) {
  if (facility?.state!==IdentityState.MATCHED || facility?.status!==EvidenceStatus.VERIFIED) {
    return layerUnknown(["FACILITY_NOT_MATCHED"]);
  }
  if (!isObject(entrance)) return layerUnknown(["ENTRANCE_EVIDENCE_MISSING"]);
  if (entrance.origin==="SYNTHETIC_TEST" && !allowSynthetic) return layerUnknown(["SYNTHETIC_ENTRANCE_NOT_LIVE"]);
  if (entrance.approved!==true) return layerUnknown(["ENTRANCE_PROFILE_UNAPPROVED"]);
  if (!["VEHICLE_ENTRY","VEHICLE_ENTRY_EXIT"].includes(entrance.point_role)) {
    return layerUnknown(["POINT_ROLE_NOT_VEHICLE_ENTRY"]);
  }
  if (entrance.product!==requestedProduct) return layerUnknown(["ENTRANCE_PRODUCT_SCOPE_MISMATCH"]);
  if (entrance.access_mode!==requestedAccessMode) return layerUnknown(["ENTRANCE_ACCESS_SCOPE_MISMATCH"]);
  if (!entrance.entrance_id || !entrance.directed_road_id || !entrance.carriageway_id) {
    return layerUnknown(["ENTRANCE_TOPOLOGY_INCOMPLETE"]);
  }
  if (entrance.exit_only===true) return layerUnsupported(["ENTRANCE_EXIT_ONLY"]);
  if (entrance.barrier_closed===true) return layerUnsupported(["ENTRANCE_BARRIER_CLOSED"]);
  if (entrance.public_access===false) return layerUnsupported(["ENTRANCE_PUBLIC_ACCESS_DENIED"]);
  if (entrance.vehicle_supported===false) return layerUnsupported(["VEHICLE_CLASS_UNSUPPORTED"]);
  if (entrance.current_carriageway_accessible===false) return layerUnsupported(["CURRENT_CARRIAGEWAY_INACCESSIBLE"]);
  if (entrance.direction_scope_qualified!==true) return layerUnknown(["DIRECTION_SCOPE_UNQUALIFIED"]);
  if (!Number.isFinite(entrance.lon) || !Number.isFinite(entrance.lat)) return layerUnknown(["ENTRANCE_COORDINATE_INVALID"]);

  return layerSupported({
    entrance_id:entrance.entrance_id,
    entrance_revision:entrance.revision ?? null,
    carriageway_id:entrance.carriageway_id,
  });
}

export function assessApproachBinding({
  facility,
  entrance,
  approach,
  allowSynthetic=false,
}) {
  if (facility?.state!==IdentityState.MATCHED) return layerUnknown(["FACILITY_NOT_MATCHED"]);
  if (entrance?.state!==LayerState.SUPPORTED) return layerUnknown(["ENTRANCE_NOT_SUPPORTED"]);
  if (!isObject(approach)) return layerUnknown(["APPROACH_EVIDENCE_MISSING"]);
  if (approach.origin==="SYNTHETIC_TEST" && !allowSynthetic) return layerUnknown(["SYNTHETIC_APPROACH_NOT_LIVE"]);
  if (approach.approved!==true) return layerUnknown(["APPROACH_PROFILE_UNAPPROVED"]);
  if (approach.route_success_summary_only===true) return layerUnknown(["ROUTE_SUMMARY_INSUFFICIENT"]);
  if (approach.origin_angle_used_as_destination_heading===true) return layerUnknown(["ORIGIN_ANGLE_NOT_DESTINATION_HEADING"]);
  if (approach.requested_entrance_id!==entrance.entrance_id) return layerUnknown(["ROUTE_TARGET_ENTRANCE_MISMATCH"]);
  if (approach.returned_terminal_entrance_id!==entrance.entrance_id) return layerUnsupported(["ROUTE_TERMINAL_WRONG_ENTRANCE"]);
  if (approach.crossed_divider===true) return layerUnsupported(["ROUTE_CROSSES_DIVIDER"]);
  if (approach.illegal_turn===true) return layerUnsupported(["ROUTE_ILLEGAL_APPROACH"]);
  if (approach.barrier_violation===true) return layerUnsupported(["ROUTE_BARRIER_VIOLATION"]);
  const required=["request_generation","route_revision","origin_revision","options_revision","vehicle_revision","map_revision"];
  if (required.some((k)=>!approach[k])) return layerUnknown(["APPROACH_GENERATION_INCOMPLETE"]);
  if (approach.terminal_connectivity_verified!==true) return layerUnknown(["TERMINAL_CONNECTIVITY_UNVERIFIED"]);
  return layerSupported({
    route_revision:approach.route_revision,
    requested_entrance_id:approach.requested_entrance_id,
  });
}

export function composeStationBinding({
  facility,
  entrance,
  approach,
  uniquenessComplete=true,
  coverageComplete=true,
}) {
  if (facility?.state===IdentityState.CONFLICT) return conflict(facility.reasons);
  if (facility?.state===IdentityState.AMBIGUOUS) return ambiguous(facility.reasons);
  if (!coverageComplete) return ambiguous(["CANDIDATE_COVERAGE_INCOMPLETE"]);
  if (!uniquenessComplete) return ambiguous(["FACILITY_UNIQUENESS_UNPROVEN"]);
  if (facility?.state!==IdentityState.MATCHED) return unmatched(facility?.reasons ?? ["FACILITY_UNMATCHED"]);
  if (entrance?.state===LayerState.NOT_SUPPORTED) return unmatched(entrance.reasons,{facility_state:facility.state});
  if (entrance?.state!==LayerState.SUPPORTED) return unmatched(entrance?.reasons ?? ["ENTRANCE_UNKNOWN"]);
  if (approach?.state===LayerState.NOT_SUPPORTED) return unmatched(approach.reasons,{facility_state:facility.state});
  if (approach?.state!==LayerState.SUPPORTED) return unmatched(approach?.reasons ?? ["APPROACH_UNKNOWN"]);
  return matched({
    layer:"COMPOSITE",
    entrance_id:entrance.entrance_id ?? null,
    route_revision:approach.route_revision ?? null,
  });
}

export function dependencySnapshot({
  facilityGeneration,
  addressRevision,
  coordinateRevision,
  crsProfileRevision,
  controlReportRevision,
  entranceRevision,
  routeRevision,
  originRevision,
  headingRevision,
  optionsRevision,
  vehicleRevision,
  requestGeneration,
  product,
  accessMode,
}) {
  return Object.freeze({
    facilityGeneration,addressRevision,coordinateRevision,crsProfileRevision,controlReportRevision,
    entranceRevision,routeRevision,originRevision,headingRevision,optionsRevision,vehicleRevision,
    requestGeneration,product,accessMode,
  });
}

export function compareDependencySnapshot(previous,current) {
  if (!previous || !current) return { reusable:false, invalidated:["SNAPSHOT_MISSING"] };
  const invalidated=[];
  for (const key of Object.keys(previous)) {
    if (previous[key]!==current[key]) invalidated.push(key);
  }
  return { reusable:invalidated.length===0, invalidated };
}

export function canAttachDependentFact({
  binding,
  factType,
  factSnapshot,
  currentSnapshot,
}) {
  if (binding?.state!==IdentityState.MATCHED || binding?.status!==EvidenceStatus.VERIFIED) {
    return { allowed:false,reasons:["COMPOSITE_BINDING_NOT_MATCHED"] };
  }
  const cmp=compareDependencySnapshot(factSnapshot,currentSnapshot);
  if (!cmp.reusable) return { allowed:false,reasons:["DEPENDENCY_REVISION_MISMATCH"],invalidated:cmp.invalidated };
  if (!["PRICE","OPEN_NOW","OPEN_AT_ARRIVAL","DRIVING_ETA","REACHABILITY","DETOUR"].includes(factType)) {
    return { allowed:false,reasons:["DEPENDENT_FACT_TYPE_UNSUPPORTED"] };
  }
  return { allowed:true,reasons:[] };
}

export function reconcileIdentityObservation(previous,next) {
  if (!previous) return { state:"ACCEPT",observation:next,reasons:[] };
  if (!next) return { state:"REJECT",observation:previous,reasons:["NEXT_OBSERVATION_MISSING"] };
  if (previous.subject!==next.subject) return { state:"REJECT",observation:previous,reasons:["SUBJECT_CHANGED"] };
  if (next.revision < previous.revision) return { state:"OBSOLETE",observation:previous,reasons:["OLDER_REVISION"] };
  if (next.revision===previous.revision && JSON.stringify(next.payload)!==JSON.stringify(previous.payload)) {
    return { state:"CONFLICT",observation:null,reasons:["EQUAL_REVISION_PAYLOAD_CONFLICT"] };
  }
  if (next.supersedes_revision!=null && next.supersedes_revision!==previous.revision) {
    return { state:"REJECT",observation:previous,reasons:["SUPERSESSION_CHAIN_INVALID"] };
  }
  return { state:"ACCEPT",observation:next,reasons:[] };
}

export function sanitizeIdentityError(errorLike) {
  const safeCodes=new Set([
    "IDENTITY_UNAVAILABLE","CRS_UNAVAILABLE","ADDRESS_RELATION_UNAVAILABLE",
    "ENTRANCE_UNAVAILABLE","ROUTE_TOPOLOGY_UNAVAILABLE","SOURCE_REVOKED",
    "SCHEMA_INVALID","BUDGET_UNAVAILABLE"
  ]);
  const code=safeCodes.has(errorLike?.code)?errorLike.code:"IDENTITY_UNAVAILABLE";
  return { code, message:"Station identity evidence unavailable ("+code+").", retryable:false };
}

export function normalizeTrustedIdentityRecord(raw,{trustedAdapter=false,sourceKind="SYNTHETIC_TEST"}={}) {
  if (!trustedAdapter) {
    return { trusted:false,source_kind:"UNTRUSTED",authority_verified:false,reasons:["CALLER_CANNOT_ASSERT_AUTHORITY"] };
  }
  return {
    trusted:true,
    source_kind:sourceKind,
    authority_verified:sourceKind==="AUTHENTICATED_PROVIDER",
    record:raw,
    reasons:[],
  };
}

export function evaluateOfflineStationBinding(input) {
  if (!LIVE_IDENTITY_REGISTRY.enabled && input?.allowSynthetic!==true) {
    return {
      contract_version:STATION_IDENTITY_CONTRACT_VERSION,
      facility:unmatched(["APPROVED_IDENTITY_REGISTRY_EMPTY"]),
      entrance:layerUnknown(["APPROVED_ENTRANCE_REGISTRY_EMPTY"]),
      approach:layerUnknown(["APPROVED_APPROACH_REGISTRY_EMPTY"]),
      composite:unmatched(["APPROVED_IDENTITY_REGISTRY_EMPTY"]),
      authorization:false,
    };
  }
  const facility=assessFacilityIdentity(input.facilityInput);
  const entrance=assessEntranceBinding({ facility, ...input.entranceInput });
  const approach=assessApproachBinding({ facility, entrance, ...input.approachInput });
  const composite=composeStationBinding({facility,entrance,approach,...(input.compositeOptions??{})});
  return {
    contract_version:STATION_IDENTITY_CONTRACT_VERSION,
    facility,entrance,approach,composite,authorization:false,
  };
}
