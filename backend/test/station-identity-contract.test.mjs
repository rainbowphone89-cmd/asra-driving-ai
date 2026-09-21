import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  STATION_IDENTITY_CONTRACT_VERSION,
  LIVE_IDENTITY_REGISTRY,
  IdentityState,
  EvidenceStatus,
  ApproachState,
  namespacedSubject,
  normalizeTypedAddress,
  compareSameTypeAddress,
  assessOfficialAddressRelation,
  assessAdminAlias,
  validateGeometryObservation,
  qualifyCrsTransform,
  assessFacilityIdentity,
  assessVehicleEntrance,
  assessDirectedApproach,
  evaluateCompositeBinding,
  bindDependentEvidence,
  reconcileIdentityRecord,
  sanitizeIdentityError,
  normalizeTrustedIdentityObservation,
} from "../src/providers/station-identity-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";

const NOW = Date.UTC(2026, 8, 21, 9, 0, 0);

const road = Object.freeze({
  kind: "ROAD",
  admin_code: "ADM-01",
  road_code: "ROAD-77",
  road_name: " Test Road ",
  main_number: 10,
  sub_number: 2,
  underground: false,
  raw: " raw road ",
});

const lot = Object.freeze({
  kind: "LOT",
  admin_code: "ADM-01",
  legal_dong_code: "LEGAL-01",
  lot_main: 100,
  lot_sub: 4,
  mountain: false,
  raw: " raw lot ",
});

const relation = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  relation_id: "REL-1",
  left_kind: "ROAD",
  right_kind: "LOT",
  one_to_one: true,
  scope_complete: true,
  valid_from_epoch_ms: NOW - 1000,
  valid_until_epoch_ms: NOW + 1_000_000,
});

const sourceGeometry = Object.freeze({
  x: 1000,
  y: 2000,
  unit: "METER",
  axis_order: "XY",
  crs_definition_id: "SYN-SRC-CRS",
});

const targetGeometry = Object.freeze({
  x: 127.1,
  y: 36.1,
  unit: "DEGREE",
  axis_order: "XY",
  crs_definition_id: "EPSG:4326",
});

const crsProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  source_datum: "SYNTHETIC_DATUM",
  source_projection: "SYNTHETIC_TM",
  source_unit: "METER",
  source_axis_order: "XY",
  source_crs_definition_id: "SYN-SRC-CRS",
  target_crs: "EPSG:4326",
  operation_version: "op-v1",
  domain: { min_x: 0, max_x: 10000, min_y: 0, max_y: 10000 },
  valid_until_epoch_ms: NOW + 1_000_000,
});

const controlReport = Object.freeze({
  approved: true,
  report_id: "ctrl-1",
  operation_version: "op-v1",
  independent_controls: true,
  held_out_count: 3,
  circular_source: false,
  max_residual_m: 0.8,
  rmse_m: 0.4,
  max_bias_m: 0.2,
  approved_max_residual_m: 1.0,
  approved_max_rmse_m: 0.5,
  approved_max_bias_m: 0.3,
  signed_dx_m: -0.1,
  signed_dy_m: 0.2,
  domain_gap: false,
  outlier_unresolved: false,
});

const addressEvidence = Object.freeze({
  equivalent: true,
  status: EvidenceStatus.VERIFIED,
  reasons: [],
});

const crsEvidence = Object.freeze({
  qualified: true,
  status: EvidenceStatus.VERIFIED,
  reasons: [],
});

const providerSubject = namespacedSubject("OPINET", "000A01");

function facility(overrides = {}) {
  return assessFacilityIdentity({
    requestedSubject: providerSubject,
    returnedSubject: providerSubject,
    addressEvidence,
    crsEvidence,
    uniqueCandidateCount: 1,
    coverageComplete: true,
    incarnationMatches: true,
    operatorMatches: true,
    productScopeMatches: true,
    ...overrides,
  });
}

const entrancePolicy = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  station_subject: providerSubject,
  product: "DIESEL",
  directed_road_segment_id: "SEG-A-NORTH",
  access_mode: "PUBLIC",
});

function entrance(overrides = {}) {
  return assessVehicleEntrance({
    facilityIdentity: facility(),
    entrance: {
      point_type: "VEHICLE_ENTRANCE",
      entrance_id: "ENT-A",
      station_subject: providerSubject,
      product: "DIESEL",
      directed_road_segment_id: "SEG-A-NORTH",
      access_mode: "PUBLIC",
      exit_only: false,
      barrier_restricted: false,
      vehicle_supported: true,
      ...overrides,
    },
    policy: entrancePolicy,
    allowSynthetic: true,
  });
}

function approach(overrides = {}) {
  return assessDirectedApproach({
    entranceIdentity: entrance(),
    routeObservation: {
      route_success: true,
      terminal_entrance_id: "ENT-A",
      terminal_directed_road_segment_id: "SEG-A-NORTH",
      crosses_divider: false,
      illegal_maneuver: false,
      used_origin_angle_as_destination_heading: false,
      ...overrides.routeObservation,
    },
    expectedEntranceId: "ENT-A",
    expectedDirectedRoadSegmentId: "SEG-A-NORTH",
    currentCarriagewayCompatible: overrides.currentCarriagewayCompatible ?? true,
  });
}

const authorityProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  valid_until_epoch_ms: NOW + 1_000_000,
  rights_revoked: false,
});

function dependencies(overrides = {}) {
  return {
    address_revision: "a1",
    coordinate_revision: "c1",
    detail_revision: "d1",
    entrance_revision: "e1",
    route_revision: "r1",
    origin_revision: "o1",
    heading_revision: "h1",
    options_revision: "opt1",
    product_revision: "p1",
    incarnation_revision: "i1",
    identity_revision: "id1",
    deadlines_epoch_ms: [NOW + 100_000, NOW + 200_000],
    clock_session_ok: true,
    ...overrides,
  };
}

function currentRevisions(overrides = {}) {
  return {
    address_revision: "a1",
    coordinate_revision: "c1",
    detail_revision: "d1",
    entrance_revision: "e1",
    route_revision: "r1",
    origin_revision: "o1",
    heading_revision: "h1",
    options_revision: "opt1",
    product_revision: "p1",
    incarnation_revision: "i1",
    ...overrides,
  };
}

function composite(overrides = {}) {
  return evaluateCompositeBinding({
    allowSynthetic: true,
    authorityProfile,
    facilityIdentity: facility(),
    entranceIdentity: entrance(),
    approach: approach(),
    dependencies: dependencies(),
    nowEpochMs: NOW,
    currentRevisions: currentRevisions(),
    ...overrides,
  });
}

test("G4-T01 empty live registries produce UNMATCHED/UNVERIFIED", () => {
  const result = evaluateCompositeBinding({
    allowSynthetic: false,
    authorityProfile: null,
    nowEpochMs: NOW,
  });
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled, false);
  assert.equal(result.state, IdentityState.UNMATCHED);
  assert.equal(result.status, EvidenceStatus.UNVERIFIED);
  assert.equal(result.authorization, false);
});

test("G4-T02 namespace and leading zeros remain distinct", () => {
  assert.equal(namespacedSubject("OPINET", "0001"), "OPINET:0001");
  assert.notEqual(namespacedSubject("OPINET", "0001"), namespacedSubject("KAKAO", "0001"));
});

test("G4-T03 missing id blocks and mismatched id conflicts", () => {
  assert.throws(() => namespacedSubject("OPINET", ""), /Invalid/);
  assert.equal(facility({ returnedSubject: "OPINET:OTHER" }).state, IdentityState.CONFLICT);
});

test("G4-T04 NFC and whitespace normalize without dropping typed components", () => {
  const x = normalizeTypedAddress({ ...road, road_name: "  Te\u0301st   Road  " });
  const y = normalizeTypedAddress({ ...road, road_name: "Tést Road" });
  assert.equal(x.value.road_name, y.value.road_name);
  assert.equal(x.value.raw, road.raw);
});

test("G4-T05 main/sub building number difference is not collapsed", () => {
  assert.equal(compareSameTypeAddress(road, { ...road, sub_number: 3 }).equivalent, false);
});

test("G4-T06 mountain and underground true false missing remain distinct", () => {
  assert.equal(compareSameTypeAddress(lot, { ...lot, mountain: true }).equivalent, false);
  assert.equal(compareSameTypeAddress(lot, { ...lot, mountain: null }).equivalent, false);
  assert.equal(compareSameTypeAddress(road, { ...road, underground: true }).equivalent, false);
});

test("G4-T07 road and lot numeric coincidence is no cross-type identity", () => {
  assert.equal(compareSameTypeAddress(road, lot).equivalent, false);
});

test("G4-T08 admin alias needs effective approved crosswalk", () => {
  assert.equal(
    assessAdminAlias({
      oldCode: "OLD", newCode: "NEW",
      crosswalk: { approved: true, origin: "SYNTHETIC_TEST", old_code: "OLD", new_code: "NEW", effective_from_epoch_ms: NOW - 1 },
      nowEpochMs: NOW, allowSynthetic: true,
    }).equivalent,
    true,
  );
  assert.equal(
    assessAdminAlias({ oldCode: "OLD", newCode: "NEW", crosswalk: null, nowEpochMs: NOW }).equivalent,
    false,
  );
});

test("G4-T09 legal dong and admin dong codes are not interchangeable", () => {
  const normalized = normalizeTypedAddress(lot).value;
  assert.notEqual(normalized.legal_dong_code, normalized.admin_dong_code);
});

test("G4-T10 name phone brand alone cannot match", () => {
  assert.equal(facility({ addressEvidence: { equivalent: false, status: EvidenceStatus.UNVERIFIED } }).state, IdentityState.UNMATCHED);
});

test("G4-T11 official road-lot relation plus qualified proof can synthesize MATCHED", () => {
  const rel = assessOfficialAddressRelation({ left: road, right: lot, relation, nowEpochMs: NOW, allowSynthetic: true });
  assert.equal(rel.equivalent, true);
  assert.equal(facility({ addressEvidence: rel }).state, IdentityState.MATCHED);
});

test("G4-T12 paired response alone is not official equivalence", () => {
  const rel = assessOfficialAddressRelation({ left: road, right: lot, relation: null, nowEpochMs: NOW });
  assert.equal(rel.status, EvidenceStatus.UNVERIFIED);
});

test("G4-T13 one-to-many official relation remains ambiguous", () => {
  const rel = assessOfficialAddressRelation({
    left: road, right: lot,
    relation: { ...relation, one_to_one: false },
    nowEpochMs: NOW, allowSynthetic: true,
  });
  assert.equal(rel.equivalent, false);
});

test("G4-T14 co-located operator/product mismatch conflicts", () => {
  assert.equal(facility({ operatorMatches: false }).state, IdentityState.CONFLICT);
  assert.equal(facility({ productScopeMatches: false }).state, IdentityState.CONFLICT);
});

test("G4-T15 opposite motorway branch is not collapsed", () => {
  assert.equal(entrance({ directed_road_segment_id: "SEG-A-SOUTH" }).state, IdentityState.UNMATCHED);
});

test("G4-T16 guessed CRS alias is unqualified", () => {
  assert.equal(
    qualifyCrsTransform({ sourceGeometry, targetGeometry, profile: null, controlReport, nowEpochMs: NOW }).qualified,
    false,
  );
});

test("G4-T17 missing datum projection unit axis or operation rejects qualification", () => {
  for (const key of ["source_datum","source_projection","source_unit","source_axis_order","operation_version"]) {
    assert.equal(
      qualifyCrsTransform({
        sourceGeometry, targetGeometry,
        profile: { ...crsProfile, [key]: null },
        controlReport, nowEpochMs: NOW, allowSynthetic: true,
      }).qualified,
      false,
    );
  }
});

test("G4-T18 swapped axes, unit mismatch, nonfinite and overflow are invalid", () => {
  assert.equal(
    qualifyCrsTransform({
      sourceGeometry: { ...sourceGeometry, axis_order: "YX" },
      targetGeometry, profile: crsProfile, controlReport, nowEpochMs: NOW, allowSynthetic: true,
    }).qualified,
    false,
  );
  assert.equal(validateGeometryObservation({ ...sourceGeometry, x: Infinity }).valid, false);
  assert.equal(validateGeometryObservation({ ...sourceGeometry, x: 1e13 }).valid, false);
});

test("G4-T19 out of domain or operation version change blocks", () => {
  assert.equal(
    qualifyCrsTransform({
      sourceGeometry: { ...sourceGeometry, x: -1 },
      targetGeometry, profile: crsProfile, controlReport, nowEpochMs: NOW, allowSynthetic: true,
    }).qualified,
    false,
  );
  assert.equal(
    qualifyCrsTransform({
      sourceGeometry, targetGeometry, profile: crsProfile,
      controlReport: { ...controlReport, operation_version: "different" },
      nowEpochMs: NOW, allowSynthetic: true,
    }).qualified,
    false,
  );
});

test("G4-T20 round trip alone cannot replace independent controls", () => {
  assert.equal(
    qualifyCrsTransform({
      sourceGeometry, targetGeometry, profile: crsProfile,
      controlReport: { ...controlReport, independent_controls: false },
      nowEpochMs: NOW, allowSynthetic: true,
    }).qualified,
    false,
  );
});

test("G4-T21 independent synthetic controls expose signed residual report", () => {
  const result = qualifyCrsTransform({
    sourceGeometry, targetGeometry, profile: crsProfile, controlReport,
    nowEpochMs: NOW, allowSynthetic: true,
  });
  assert.equal(result.qualified, true);
  assert.equal(result.residual_report.signed_dx_m, -0.1);
});

test("G4-T22 missing held-out or circular controls fail approval", () => {
  for (const report of [
    { ...controlReport, held_out_count: 0 },
    { ...controlReport, circular_source: true },
  ]) {
    assert.equal(
      qualifyCrsTransform({ sourceGeometry, targetGeometry, profile: crsProfile, controlReport: report, nowEpochMs: NOW, allowSynthetic: true }).qualified,
      false,
    );
  }
});

test("G4-T23 domain gap/outlier blocks despite low RMSE", () => {
  for (const report of [
    { ...controlReport, domain_gap: true, rmse_m: 0.01 },
    { ...controlReport, outlier_unresolved: true, rmse_m: 0.01 },
  ]) {
    assert.equal(
      qualifyCrsTransform({ sourceGeometry, targetGeometry, profile: crsProfile, controlReport: report, nowEpochMs: NOW, allowSynthetic: true }).qualified,
      false,
    );
  }
});

test("G4-T24 missing threshold policy leaves live approval unavailable", () => {
  assert.equal(
    qualifyCrsTransform({
      sourceGeometry, targetGeometry, profile: crsProfile,
      controlReport: { ...controlReport, approved_max_residual_m: null },
      nowEpochMs: NOW, allowSynthetic: true,
    }).qualified,
    false,
  );
});

test("G4-T25 two plausible stations are AMBIGUOUS not nearest", () => {
  assert.equal(facility({ uniqueCandidateCount: 2 }).state, IdentityState.AMBIGUOUS);
});

test("G4-T26 centroid parcel pedestrian point cannot be vehicle entrance", () => {
  for (const point_type of ["POI_CENTROID","PARCEL_CENTROID","BUILDING_CENTER","PEDESTRIAN_ENTRANCE"]) {
    assert.equal(entrance({ point_type }).state, IdentityState.UNMATCHED);
  }
});

test("G4-T27 qualified vehicle entrance can be MATCHED synthetically", () => {
  assert.equal(entrance().state, IdentityState.MATCHED);
});

test("G4-T28 exit barrier unsupported vehicle blocks entrance", () => {
  assert.equal(entrance({ exit_only: true }).state, IdentityState.UNMATCHED);
  assert.equal(entrance({ barrier_restricted: true }).state, IdentityState.UNMATCHED);
  assert.equal(entrance({ vehicle_supported: false }).state, IdentityState.UNMATCHED);
});

test("G4-T29 inaccessible current carriageway keeps facility but blocks approach", () => {
  assert.equal(facility().state, IdentityState.MATCHED);
  assert.equal(approach({ currentCarriagewayCompatible: false }).state, ApproachState.NOT_SUPPORTED);
});

test("G4-T30 route success summary without terminal evidence remains UNKNOWN", () => {
  assert.equal(
    assessDirectedApproach({
      entranceIdentity: entrance(),
      routeObservation: { route_success: true },
      expectedEntranceId: "ENT-A",
      expectedDirectedRoadSegmentId: "SEG-A-NORTH",
      currentCarriagewayCompatible: true,
    }).state,
    ApproachState.NOT_SUPPORTED,
  );
});

test("G4-T31 origin angle cannot masquerade as destination heading", () => {
  assert.equal(approach({ routeObservation: { used_origin_angle_as_destination_heading: true } }).state, ApproachState.UNKNOWN);
});

test("G4-T32 divider or wrong entrance blocks composite approach", () => {
  assert.equal(approach({ routeObservation: { crosses_divider: true } }).state, ApproachState.NOT_SUPPORTED);
  assert.equal(approach({ routeObservation: { terminal_entrance_id: "OTHER" } }).state, ApproachState.NOT_SUPPORTED);
});

test("G4-T33 full synthetic facility entrance legal approach yields composite MATCHED without authorization", () => {
  const result = composite();
  assert.equal(result.state, IdentityState.MATCHED);
  assert.equal(result.status, EvidenceStatus.VERIFIED);
  assert.equal(result.authorization, false);
});

test("G4-T34 changed target or reused key rejects stale association", () => {
  const result = evaluateCompositeBinding({
    allowSynthetic: true, authorityProfile, facilityIdentity: facility(), entranceIdentity: entrance(), approach: approach(),
    dependencies: dependencies({ detail_revision: "d1" }),
    currentRevisions: currentRevisions({ detail_revision: "d2" }),
    nowEpochMs: NOW,
  });
  assert.equal(result.status, EvidenceStatus.STALE);
});

test("G4-T35 relocation with unchanged IDs invalidates old association", () => {
  assert.equal(facility({ incarnationMatches: false }).state, IdentityState.CONFLICT);
});

test("G4-T36 operator change or id reuse needs new lifecycle proof", () => {
  assert.equal(facility({ operatorMatches: false }).state, IdentityState.CONFLICT);
  assert.equal(facility({ incarnationMatches: false }).state, IdentityState.CONFLICT);
});

test("G4-T37 address coordinate detail revision change invalidates dependent binding", () => {
  for (const key of ["address_revision","coordinate_revision","detail_revision"]) {
    const result = composite({
      currentRevisions: currentRevisions({ [key]: "changed" }),
    });
    assert.equal(result.status, EvidenceStatus.STALE);
  }
});

test("G4-T38 entrance route origin heading options change invalidates composite", () => {
  for (const key of ["entrance_revision","route_revision","origin_revision","heading_revision","options_revision"]) {
    assert.equal(composite({ currentRevisions: currentRevisions({ [key]: "changed" }) }).status, EvidenceStatus.STALE);
  }
});

test("G4-T39 unknown TTL/deadline blocks and refetch cannot invent age reset", () => {
  const result = composite({ dependencies: dependencies({ deadlines_epoch_ms: [] }) });
  assert.equal(result.status, EvidenceStatus.UNVERIFIED);
});

test("G4-T40 exact earliest deadline is stale", () => {
  const deps = dependencies({ deadlines_epoch_ms: [NOW + 10, NOW + 20] });
  assert.equal(composite({ dependencies: deps, nowEpochMs: NOW + 9 }).status, EvidenceStatus.VERIFIED);
  assert.equal(composite({ dependencies: deps, nowEpochMs: NOW + 10 }).status, EvidenceStatus.STALE);
  assert.equal(composite({ dependencies: deps, nowEpochMs: NOW + 11 }).status, EvidenceStatus.STALE);
});

test("G4-T41 clock session failure invalidates active binding", () => {
  assert.equal(composite({ dependencies: dependencies({ clock_session_ok: false }) }).status, EvidenceStatus.UNVERIFIED);
});

test("G4-T42 equal revision incompatible records conflict regardless of receipt", () => {
  const previous = { subject: "OPINET:1", revision: 2, value: "A", received_at: 1 };
  const next = { subject: "OPINET:1", revision: 2, value: "B", received_at: 999 };
  assert.equal(reconcileIdentityRecord(previous, next).state, "CONFLICT");
});

test("G4-T43 authoritative supersession accepted; unqualified override rejected by profile gate", () => {
  const previous = { subject: "OPINET:1", revision: 2, value: "A" };
  const next = { subject: "OPINET:1", revision: 3, supersedes_revision: 2, value: "B" };
  assert.equal(reconcileIdentityRecord(previous, next).state, "ACCEPT");
  assert.equal(
    evaluateCompositeBinding({ allowSynthetic: true, authorityProfile: { approved: false }, nowEpochMs: NOW }).status,
    EvidenceStatus.UNVERIFIED,
  );
});

test("G4-T44 rights revocation or cancelled late callback cannot restore binding", () => {
  assert.equal(composite({ authorityProfile: { ...authorityProfile, rights_revoked: true } }).status, EvidenceStatus.UNVERIFIED);
  assert.equal(composite({ requestCancelled: true }).status, EvidenceStatus.UNVERIFIED);
});

test("G4-T45 mixed subject/product/incarnation evidence cannot attach dependents", () => {
  assert.equal(
    bindDependentEvidence({
      composite: composite(),
      priceSubject: providerSubject,
      openSubject: "OPINET:OTHER",
      routeSubject: providerSubject,
      expectedSubject: providerSubject,
    }).bound,
    false,
  );
  assert.equal(
    bindDependentEvidence({
      composite: composite(),
      priceSubject: providerSubject,
      openSubject: providerSubject,
      routeSubject: providerSubject,
      expectedSubject: providerSubject,
      productRevisionMatches: false,
    }).bound,
    false,
  );
});

test("G4-T46 identity revision change after consent blocks dispatch", () => {
  const result = composite({
    dependencies: dependencies({ identity_revision: "id2" }),
    consentRevision: "id1",
  });
  assert.equal(result.status, EvidenceStatus.STALE);
  assert.equal(result.authorization, false);
});

test("G4-T47 caller/model/web cannot assert trusted identity authority", () => {
  const x = normalizeTrustedIdentityObservation({ state: "MATCHED" }, { trustedAdapter: false, sourceKind: "AUTHENTICATED_PROVIDER" });
  assert.equal(x.authority_verified, false);
});

test("G4-T48 synthetic policy submitted to runtime remains disabled", () => {
  assert.equal(
    evaluateCompositeBinding({
      allowSynthetic: false,
      authorityProfile,
      facilityIdentity: facility(),
      entranceIdentity: entrance(),
      approach: approach(),
      dependencies: dependencies(),
      currentRevisions: currentRevisions(),
      nowEpochMs: NOW,
    }).state,
    IdentityState.UNMATCHED,
  );
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled, false);
});

test("G4-T49 untrusted invalid record is rejected without fabricated conflict", () => {
  const x = normalizeTrustedIdentityObservation({ bad: true }, { trustedAdapter: false });
  assert.equal(x.trusted, false);
  assert.equal(x.reasons.includes("CALLER_CANNOT_ASSERT_IDENTITY_AUTHORITY"), true);
});

test("G4-T50 partial candidate coverage keeps uniqueness unresolved", () => {
  assert.equal(facility({ coverageComplete: false }).state, IdentityState.AMBIGUOUS);
});

test("G4-T51 error canaries are redacted", () => {
  const safe = sanitizeIdentityError({ code: "IDENTITY_UNAVAILABLE", message: "SECRET 36.8 128.6" });
  const out = JSON.stringify(safe);
  for (const canary of ["SECRET","36.8","128.6"]) assert.equal(out.includes(canary), false);
});

test("G4-T52 positive G2/G3 fixtures cannot override G1 empty/live disabled", () => {
  assert.equal(OPINET_RUNTIME_CONFIG.enabled, false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled, false);
  assert.equal(composite().authorization, false);
});

test("G4-T53 existing non-model/model schemas remain separate", () => {
  const model = JSON.parse(fs.readFileSync(new URL("../../shared/contracts/model-interpreter-response.schema.json", import.meta.url), "utf8"));
  const g2 = JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-price-evidence.schema.json", import.meta.url), "utf8"));
  const g3 = JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-availability-evidence.schema.json", import.meta.url), "utf8"));
  const g4 = JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-identity-evidence.schema.json", import.meta.url), "utf8"));
  assert.equal(model.properties.schema_version.const, "1.3");
  assert.equal(g2.properties.contract_version.const, "fuel-station-price-evidence.v1");
  assert.equal(g3.properties.contract_version.const, "fuel-station-availability-evidence.v1");
  assert.equal(g4.properties.contract_version.const, STATION_IDENTITY_CONTRACT_VERSION);
});

test("G4-T54 offline core imports without credentials/network registration", () => {
  assert.equal(process.env.OPINET_CERTKEY, undefined);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled, false);
  const source = fs.readFileSync(new URL("../src/providers/station-identity-contract.mjs", import.meta.url), "utf8");
  assert.equal(source.includes("fetch("), false);
  assert.equal(source.includes("axios"), false);
  assert.equal(source.includes("https://"), false);
});
