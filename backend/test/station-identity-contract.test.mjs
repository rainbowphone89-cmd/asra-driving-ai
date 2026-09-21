import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  IDENTITY_CONTRACT_VERSION,
  LIVE_IDENTITY_REGISTRY,
  ProviderNamespace,
  IdentityState,
  EvidenceStatus,
  SupportState,
  providerSubject,
  normalizeTypedAddress,
  compareSameTypeAddresses,
  assessAddressEquivalence,
  addressFingerprint,
  validateCrsProfile,
  validatePrecomputedCoordinateObservation,
  computeControlResidualReport,
  qualifyControlReport,
  evaluateFacilityIdentity,
  evaluateEntranceBinding,
  evaluateRouteApproach,
  composeStationBinding,
  assessBindingExpiry,
  dependencyInvalidation,
  reconcileStationSnapshots,
  bindDependentEvidence,
  validateConsentBinding,
  bindingFingerprint,
  normalizeTrustedIdentityObservation,
  sanitizeIdentityError,
} from "../src/providers/station-identity-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";

const NOW = Date.UTC(2026, 8, 21, 8, 30, 0);

const opinet = providerSubject(ProviderNamespace.OPINET, "000A01", "inc-1");
const kakao = providerSubject(ProviderNamespace.KAKAO_LOCAL, "000A01", "place-v1");

const identityProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  generation: "id-policy-1",
});

const addressAuthority = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  version: "addr-1",
});

const crsProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  source_definition: "SYNTHETIC_SOURCE_GRID",
  datum: "SYNTHETIC_DATUM",
  ellipsoid: "SYNTHETIC_ELLIPSOID",
  projection: "SYNTHETIC_TM",
  linear_unit: "METER",
  axis_order: "EAST_NORTH",
  axis_directions: "EAST_NORTH",
  supported_area_id: "SYNTHETIC_DOMAIN_A",
  operation_version: "synthetic-op-1",
  target_crs: "WGS84_LON_LAT",
});

const controlPolicy = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  version: "control-policy-1",
  max_residual_m: 2,
  max_rmse_m: 1.5,
  max_abs_bias_m: 1,
  threshold_origin: "SYNTHETIC_REVIEWED_POLICY",
});

const entranceProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
});

const approachProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
});

function road(overrides = {}) {
  return {
    type: "ROAD",
    raw: "대한민국  테스트도  테스트시  합성로 12-3",
    country: "대한민국",
    region1: "테스트도",
    region2: "테스트시",
    legal_dong: "합성동",
    legal_dong_code: "L001",
    admin_dong: "합성행정동",
    admin_dong_code: "A001",
    road_name: "합성로",
    building_main: "12",
    building_sub: "3",
    mountain: false,
    underground: false,
    ...overrides,
  };
}

function lot(overrides = {}) {
  return {
    type: "LOT",
    raw: "대한민국 테스트도 테스트시 합성동 100-2",
    country: "대한민국",
    region1: "테스트도",
    region2: "테스트시",
    legal_dong: "합성동",
    legal_dong_code: "L001",
    admin_dong: "합성행정동",
    admin_dong_code: "A001",
    lot_main: "100",
    lot_sub: "2",
    mountain: false,
    underground: false,
    ...overrides,
  };
}

function officialRelation(overrides = {}) {
  return {
    relation_id: "rel-1",
    left_fingerprint: addressFingerprint(normalizeTypedAddress(lot()).address),
    right_fingerprint: addressFingerprint(normalizeTypedAddress(road()).address),
    complete: true,
    effective: true,
    ambiguous: false,
    cardinality: "ONE_TO_ONE",
    expires_at_epoch_ms: NOW + 86_400_000,
    ...overrides,
  };
}

function coordinate(overrides = {}) {
  return {
    source_x: 1000,
    source_y: 2000,
    source_axis_order: "EAST_NORTH",
    source_unit: "METER",
    target_lon: 127.123,
    target_lat: 36.456,
    operation_version: "synthetic-op-1",
    supported_area_id: "SYNTHETIC_DOMAIN_A",
    coordinate_revision: "coord-1",
    ...overrides,
  };
}

function controls(overrides = {}) {
  return {
    report_id: "control-report-1",
    held_out_complete: true,
    independent_source: true,
    domain_coverage_complete: true,
    outliers_reviewed: true,
    bias_reviewed: true,
    points: [
      {
        id: "P1",
        expected_east_m: 100,
        expected_north_m: 100,
        observed_east_m: 100.5,
        observed_north_m: 99.5,
        role: "HELD_OUT",
        source_family: "INDEPENDENT_A",
        domain_cell: "NW",
      },
      {
        id: "P2",
        expected_east_m: 200,
        expected_north_m: 300,
        observed_east_m: 199.5,
        observed_north_m: 300.5,
        role: "HELD_OUT",
        source_family: "INDEPENDENT_B",
        domain_cell: "SE",
      },
    ],
    ...overrides,
  };
}

function facilityArgs(overrides = {}) {
  return {
    identityProfile,
    allowSyntheticProfile: true,
    requestedOpinetSubject: opinet,
    returnedOpinetSubject: opinet,
    kakaoSubject: kakao,
    opAddress: lot(),
    kakaoAddress: road(),
    officialAddressRelation: officialRelation(),
    addressAuthorityProfile: addressAuthority,
    coordinateObservation: coordinate(),
    crsProfile,
    controlReport: controls(),
    controlPolicy,
    uniqueness: { complete: true, plausible_count: 1 },
    scope: {
      product_compatible: true,
      operator_compatible: true,
      branch_compatible: true,
      direction_compatible: true,
      co_located_unresolved: false,
    },
    lifecycle: {
      active: true,
      incarnation_current: true,
      conflict: false,
      revision: "life-1",
      expires_at_epoch_ms: NOW + 86_400_000,
    },
    nowEpochMs: NOW,
    ...overrides,
  };
}

function facility(overrides = {}) {
  return evaluateFacilityIdentity(facilityArgs(overrides));
}

function entrance(overrides = {}) {
  return {
    entrance_id: "ENTRANCE-A",
    revision: "entry-1",
    point_role: "VEHICLE_ENTRANCE",
    vehicle_usable: true,
    ingress: true,
    exit_only: false,
    barrier_closed: false,
    public_customer_access: true,
    supported_vehicle_classes: ["PASSENGER_CAR"],
    product: "DIESEL",
    access_mode: "PUBLIC_SELF_SERVICE",
    directed_road_id: "ROAD-DIR-A",
    carriageway_id: "CW-A",
    lon: 127.1234,
    lat: 36.4567,
    expires_at_epoch_ms: NOW + 86_400_000,
    ...overrides,
  };
}

function entranceResult(overrides = {}) {
  return evaluateEntranceBinding({
    entranceProfile,
    allowSyntheticProfile: true,
    facility: facility(),
    entrance: entrance(overrides),
    requestedProduct: "DIESEL",
    requestedAccessMode: "PUBLIC_SELF_SERVICE",
    vehicleClass: "PASSENGER_CAR",
    nowEpochMs: NOW,
  });
}

function route(overrides = {}) {
  return {
    summary_only: false,
    used_origin_angle_as_destination_heading: false,
    request_key: "req-1:station:entrance-a",
    origin_revision: "origin-1",
    options_revision: "options-1",
    vehicle_revision: "vehicle-1",
    heading_revision: "heading-1",
    requested_entrance_id: "ENTRANCE-A",
    returned_terminal_entrance_id: "ENTRANCE-A",
    crosses_divider: false,
    exit_only_terminal: false,
    barrier_blocked: false,
    legal_connectivity_verified: true,
    direction_compatible: true,
    terminal_path_complete: true,
    route_revision: "route-1",
    ...overrides,
  };
}

function approachResult(overrides = {}) {
  return evaluateRouteApproach({
    approachProfile,
    allowSyntheticProfile: true,
    facility: facility(),
    entrance: entranceResult(),
    route: route(overrides),
    expectedRequestKey: "req-1:station:entrance-a",
    expectedOriginRevision: "origin-1",
    expectedOptionsRevision: "options-1",
    expectedVehicleRevision: "vehicle-1",
    expectedHeadingRevision: "heading-1",
  });
}

test("G4-T01 empty live registries block composite identity", () => {
  const f = evaluateFacilityIdentity({
    ...facilityArgs(),
    allowSyntheticProfile: false,
  });
  const composite = composeStationBinding({
    facility: f,
    entrance: supportUnknownFixture(),
    approach: supportUnknownFixture(),
  });
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled, false);
  assert.equal(composite.state, IdentityState.UNMATCHED);
  assert.equal(composite.authorization, false);
});

test("G4-T02 namespaces keep same text ids distinct and leading zeros", () => {
  const a = providerSubject(ProviderNamespace.OPINET, "000123", "i1");
  const b = providerSubject(ProviderNamespace.KAKAO_LOCAL, "000123", "i1");
  assert.notEqual(a.key, b.key);
  assert.equal(a.id, "000123");
});

test("G4-T03 missing id blocks and provider mismatch conflicts", () => {
  assert.throws(() => providerSubject(ProviderNamespace.OPINET, "", "i1"));
  const mismatch = facility({
    returnedOpinetSubject: providerSubject(ProviderNamespace.OPINET, "DIFFERENT", "inc-1"),
  });
  assert.equal(mismatch.state, IdentityState.CONFLICT);
});

test("G4-T04 NFC and whitespace-only variations preserve typed equality", () => {
  const composed = "가";
  const decomposed = "\u1100\u1161";
  const a = road({ road_name: composed + "   로", raw: composed + "  로" });
  const b = road({ road_name: decomposed + " 로", raw: decomposed + " 로" });
  const result = compareSameTypeAddresses(a, b);
  assert.equal(result.equal, true);
  assert.notEqual(a.raw, b.raw);
});

test("G4-T05 building main/sub difference does not collapse", () => {
  assert.equal(compareSameTypeAddresses(road(), road({ building_sub: "30" })).equal, false);
});

test("G4-T06 mountain and underground tri-state remain distinct", () => {
  assert.equal(compareSameTypeAddresses(lot({ mountain: true }), lot({ mountain: false })).equal, false);
  assert.equal(compareSameTypeAddresses(lot({ mountain: null }), lot({ mountain: false })).equal, false);
  assert.equal(compareSameTypeAddresses(road({ underground: null }), road({ underground: false })).equal, false);
});

test("G4-T07 road building digits never equal lot digits across address types", () => {
  const cross = assessAddressEquivalence({
    left: lot({ lot_main: "12", lot_sub: "3" }),
    right: road({ building_main: "12", building_sub: "3" }),
    officialRelation: null,
    authorityProfile: null,
  });
  assert.equal(cross.state, IdentityState.UNMATCHED);
});

test("G4-T08 admin alias/rename needs effective official crosswalk", () => {
  const noRelation = assessAddressEquivalence({
    left: lot({ region1: "테스트도구명" }),
    right: road({ region1: "테스트도신명" }),
    officialRelation: null,
    authorityProfile: null,
  });
  assert.equal(noRelation.state, IdentityState.UNMATCHED);

  const l = lot({ region1: "테스트도구명" });
  const r = road({ region1: "테스트도신명" });
  const relation = {
    ...officialRelation(),
    left_fingerprint: addressFingerprint(normalizeTypedAddress(l).address),
    right_fingerprint: addressFingerprint(normalizeTypedAddress(r).address),
  };
  assert.equal(
    assessAddressEquivalence({
      left: l,
      right: r,
      officialRelation: relation,
      authorityProfile: addressAuthority,
      nowEpochMs: NOW,
      allowSynthetic: true,
    }).state,
    IdentityState.MATCHED,
  );
});

test("G4-T09 legal dong and administrative dong codes are not interchangeable", () => {
  assert.equal(
    compareSameTypeAddresses(
      road({ legal_dong_code: "L1", admin_dong_code: "A1" }),
      road({ legal_dong_code: "A1", admin_dong_code: "L1" }),
    ).equal,
    false,
  );
});

test("G4-T10 same address/name/phone/brand alone is insufficient", () => {
  const result = facility({
    uniqueness: { complete: false, plausible_count: 1 },
  });
  assert.equal(result.state, IdentityState.UNMATCHED);
});

test("G4-T11 full official road-lot relation plus qualified proof can MATCH synthetically", () => {
  assert.equal(facility().state, IdentityState.MATCHED);
});

test("G4-T12 Kakao paired/reverse relation alone is not official equivalence", () => {
  const result = facility({
    addressAuthorityProfile: null,
    officialAddressRelation: { paired_by_kakao: true },
  });
  assert.equal(result.state, IdentityState.UNMATCHED);
});

test("G4-T13 one-to-many address relation remains ambiguous", () => {
  const result = facility({
    officialAddressRelation: officialRelation({ cardinality: "ONE_TO_MANY", ambiguous: true }),
  });
  assert.equal(result.state, IdentityState.AMBIGUOUS);
});

test("G4-T14 co-located operators/product split remains ambiguous", () => {
  const result = facility({
    scope: {
      product_compatible: true,
      operator_compatible: true,
      branch_compatible: true,
      direction_compatible: true,
      co_located_unresolved: true,
    },
  });
  assert.equal(result.state, IdentityState.AMBIGUOUS);
});

test("G4-T15 same brand opposite motorway branch conflicts", () => {
  const result = facility({
    scope: {
      product_compatible: true,
      operator_compatible: true,
      branch_compatible: false,
      direction_compatible: false,
      co_located_unresolved: false,
    },
  });
  assert.equal(result.state, IdentityState.CONFLICT);
});

test("G4-T16 guessed KATEC alias is unqualified", () => {
  const guessed = { ...crsProfile, approved: false, source_definition: "KATEC_EQUALS_KTM_GUESS" };
  assert.equal(validateCrsProfile(guessed, { allowSynthetic: true }).valid, false);
});

test("G4-T17 incomplete datum/projection/unit/axis rejects CRS", () => {
  for (const key of ["datum", "projection", "linear_unit", "axis_order"]) {
    const p = { ...crsProfile, [key]: null };
    assert.equal(validateCrsProfile(p, { allowSynthetic: true }).valid, false);
  }
});

test("G4-T18 swapped axes/degree-meter/nonfinite reject geometry", () => {
  assert.equal(
    validatePrecomputedCoordinateObservation(coordinate({ source_axis_order: "NORTH_EAST" }), crsProfile, { allowSynthetic: true }).state,
    IdentityState.CONFLICT,
  );
  assert.equal(
    validatePrecomputedCoordinateObservation(coordinate({ source_unit: "DEGREE" }), crsProfile, { allowSynthetic: true }).state,
    IdentityState.CONFLICT,
  );
  assert.equal(
    validatePrecomputedCoordinateObservation(coordinate({ target_lon: Infinity }), crsProfile, { allowSynthetic: true }).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T19 out-of-area/missing grid/version change blocks transform observation", () => {
  assert.equal(
    validatePrecomputedCoordinateObservation(coordinate({ supported_area_id: "OTHER" }), crsProfile, { allowSynthetic: true }).state,
    IdentityState.UNMATCHED,
  );
  assert.equal(
    validatePrecomputedCoordinateObservation(coordinate({ operation_version: "old" }), crsProfile, { allowSynthetic: true }).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T20 round-trip alone cannot overcome failed independent controls", () => {
  const bad = qualifyControlReport(
    controls({ independent_source: false, round_trip_ok: true }),
    controlPolicy,
    { allowSynthetic: true },
  );
  assert.equal(bad.state, IdentityState.UNMATCHED);
});

test("G4-T21 forward/inverse synthetic controls produce signed residual metrics", () => {
  const metric = computeControlResidualReport(controls().points);
  assert.equal(metric.valid, true);
  assert.equal(metric.residuals[0].east_m, 0.5);
  assert.equal(metric.residuals[0].north_m, -0.5);
  assert.ok(metric.horizontal_rmse_m > 0);
});

test("G4-T22 held-out missing or circular controls reject approval", () => {
  assert.equal(
    qualifyControlReport(controls({ held_out_complete: false }), controlPolicy, { allowSynthetic: true }).state,
    IdentityState.UNMATCHED,
  );
  assert.equal(
    qualifyControlReport(controls({ independent_source: false }), controlPolicy, { allowSynthetic: true }).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T23 bias/outlier/domain gap blocks despite low RMSE", () => {
  for (const override of [
    { bias_reviewed: false },
    { outliers_reviewed: false },
    { domain_coverage_complete: false },
  ]) {
    assert.equal(
      qualifyControlReport(controls(override), controlPolicy, { allowSynthetic: true }).state,
      IdentityState.UNMATCHED,
    );
  }
});

test("G4-T24 absent or empirical-max-only threshold cannot approve", () => {
  assert.equal(
    qualifyControlReport(controls(), null, { allowSynthetic: true }).state,
    IdentityState.UNMATCHED,
  );
  assert.equal(
    qualifyControlReport(
      controls(),
      { ...controlPolicy, threshold_origin: "EMPIRICAL_MAX_ONLY" },
      { allowSynthetic: true },
    ).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T25 overlapping plausible stations are AMBIGUOUS, not nearest", () => {
  assert.equal(facility({ uniqueness: { complete: true, plausible_count: 2 } }).state, IdentityState.AMBIGUOUS);
});

test("G4-T26 centroid/parcel/pedestrian point cannot be vehicle entrance", () => {
  for (const role of ["POI_CENTROID", "PARCEL_CENTROID", "BUILDING_DOOR", "PEDESTRIAN_ENTRANCE"]) {
    assert.equal(entranceResult({ point_role: role }).state, SupportState.UNKNOWN);
  }
});

test("G4-T27 qualified vehicle entry and directed road scope supports entrance", () => {
  assert.equal(entranceResult().state, SupportState.SUPPORTED);
});

test("G4-T28 exit/barrier/restricted/unsupported vehicle blocks approach candidate", () => {
  for (const changes of [
    { exit_only: true },
    { barrier_closed: true },
    { public_customer_access: false },
    { supported_vehicle_classes: ["TRUCK"] },
  ]) {
    assert.equal(entranceResult(changes).state, SupportState.NOT_SUPPORTED);
  }
});

test("G4-T29 inaccessible current carriageway retains facility but blocks composite", () => {
  const f = facility();
  const e = entranceResult({ exit_only: true });
  const composite = composeStationBinding({ facility: f, entrance: e, approach: supportUnknownFixture() });
  assert.equal(f.state, IdentityState.MATCHED);
  assert.equal(composite.state, IdentityState.UNMATCHED);
});

test("G4-T30 route success summary only leaves terminal approach UNKNOWN", () => {
  assert.equal(approachResult({ summary_only: true }).state, SupportState.UNKNOWN);
});

test("G4-T31 origin angle cannot be reused as destination heading proof", () => {
  assert.equal(
    approachResult({ used_origin_angle_as_destination_heading: true }).state,
    SupportState.UNKNOWN,
  );
});

test("G4-T32 route terminal crossing divider or wrong entrance blocks composite", () => {
  for (const changes of [
    { crosses_divider: true },
    { returned_terminal_entrance_id: "OTHER" },
  ]) {
    const a = approachResult(changes);
    const composite = composeStationBinding({ facility: facility(), entrance: entranceResult(), approach: a });
    assert.equal(composite.state, IdentityState.UNMATCHED);
  }
});

test("G4-T33 full synthetic unique facility/entrance/legal approach MATCHES but never authorizes", () => {
  const composite = composeStationBinding({
    facility: facility(),
    entrance: entranceResult(),
    approach: approachResult(),
  });
  assert.equal(composite.state, IdentityState.MATCHED);
  assert.equal(composite.status, EvidenceStatus.VERIFIED);
  assert.equal(composite.authorization, false);
});

test("G4-T34 changed target or reused request key from another request is stale", () => {
  for (const changes of [
    { requested_entrance_id: "OTHER" },
    { request_key: "reused-from-old-request" },
  ]) {
    assert.equal(approachResult(changes).state, SupportState.UNKNOWN);
  }
});

test("G4-T35 relocation with unchanged ids revokes association", () => {
  const result = facility({
    lifecycle: {
      active: false,
      incarnation_current: false,
      conflict: false,
      revision: "relocated",
      expires_at_epoch_ms: NOW + 1000,
    },
  });
  assert.equal(result.state, IdentityState.UNMATCHED);
  assert.ok(dependencyInvalidation("RELOCATION").includes("PRICE"));
});

test("G4-T36 closure/operator/ID reuse requires new lifecycle", () => {
  assert.equal(facility({ lifecycle: { ...facilityArgs().lifecycle, active: false } }).state, IdentityState.UNMATCHED);
  assert.ok(dependencyInvalidation("OPERATOR_CHANGE").includes("OPEN_NOW"));
  assert.ok(dependencyInvalidation("ID_REUSE").includes("DRIVING_ETA"));
});

test("G4-T37 address/coordinate revisions invalidate bound dependents", () => {
  assert.ok(dependencyInvalidation("ADDRESS_REVISION").includes("CONSENT"));
  assert.ok(dependencyInvalidation("COORDINATE_REVISION").includes("PRICE"));
});

test("G4-T38 entrance/route/origin/heading/options changes recompute route-dependent facts", () => {
  for (const change of ["ENTRANCE_REVISION", "ROUTE_REVISION", "ORIGIN_REVISION", "HEADING_REVISION", "OPTIONS_REVISION"]) {
    const invalidated = dependencyInvalidation(change);
    assert.ok(invalidated.includes("APPROACH"));
    assert.ok(invalidated.includes("CONSENT"));
  }
});

test("G4-T39 refetch or unknown TTL cannot reset source age", () => {
  assert.equal(
    assessBindingExpiry({
      nowEpochMs: NOW,
      clockSessionId: "boot-a",
      currentClockSessionId: "boot-a",
      deadlines: [],
    }).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T40 just before/at/after earliest deadline applies STALE boundary", () => {
  const deadline = NOW + 1000;
  assert.equal(
    assessBindingExpiry({
      nowEpochMs: deadline - 1,
      clockSessionId: "boot-a",
      currentClockSessionId: "boot-a",
      deadlines: [deadline, deadline + 1000],
    }).state,
    IdentityState.MATCHED,
  );
  for (const now of [deadline, deadline + 1]) {
    assert.equal(
      assessBindingExpiry({
        nowEpochMs: now,
        clockSessionId: "boot-a",
        currentClockSessionId: "boot-a",
        deadlines: [deadline, deadline + 1000],
      }).status,
      EvidenceStatus.STALE,
    );
  }
});

test("G4-T41 clock rollback/reboot mapping change invalidates binding", () => {
  assert.equal(
    assessBindingExpiry({
      nowEpochMs: NOW,
      clockSessionId: "boot-a",
      currentClockSessionId: "boot-b",
      deadlines: [NOW + 1000],
    }).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T42 equal revision incompatible records conflict; receipt order cannot choose", () => {
  const previous = { subject_key: opinet.key, incarnation: "inc-1", revision: 2, content_hash: "A" };
  const next = { ...previous, content_hash: "B", retrieved_at: NOW + 999999 };
  assert.equal(reconcileStationSnapshots(previous, next).state, "CONFLICT");
});

test("G4-T43 authoritative supersession may replace generation, user override cannot", () => {
  const previous = { subject_key: opinet.key, incarnation: "inc-1", revision: 1, content_hash: "A" };
  const authoritative = { ...previous, revision: 2, content_hash: "B" };
  assert.equal(reconcileStationSnapshots(previous, authoritative).state, "ACCEPT");
  const untrusted = normalizeTrustedIdentityObservation(
    { revision: 3, matched: true },
    { trustedAdapter: false, sourceKind: "AUTHENTICATED_PROVIDER" },
  );
  assert.equal(untrusted.authority_verified, false);
});

test("G4-T44 revoked rights or late callback cannot restore active binding", () => {
  assert.ok(dependencyInvalidation("POLICY_REVOKED").includes("FACILITY"));
  assert.ok(dependencyInvalidation("REQUEST_CANCELLED").includes("CONSENT"));
});

test("G4-T45 mixed product/incarnation/binding cannot attach price/open/ETA", () => {
  const composite = composeStationBinding({
    facility: facility(),
    entrance: entranceResult(),
    approach: approachResult(),
  });
  const current = {
    facility_generation: composite.facility_generation,
    entrance_revision: composite.entrance_revision,
    route_revision: composite.route_revision,
    product: "DIESEL",
    incarnation: "inc-1",
  };
  assert.equal(
    bindDependentEvidence({
      composite,
      currentBinding: current,
      evidenceBinding: { ...current, product: "REGULAR_GASOLINE" },
    }).bound,
    false,
  );
});

test("G4-T46 identity change after consent invalidates dispatch", () => {
  const current = {
    facility_generation: "f1",
    entrance_revision: "e1",
    route_revision: "r1",
    product: "DIESEL",
    incarnation: "inc-1",
  };
  const consent = { accepted: true, binding_fingerprint: bindingFingerprint(current) };
  assert.equal(validateConsentBinding(consent, current).valid, true);
  assert.equal(validateConsentBinding(consent, { ...current, route_revision: "r2" }).valid, false);
});

test("G4-T47 model/web/user cannot self-assert MATCHED authority", () => {
  const result = normalizeTrustedIdentityObservation(
    { state: "MATCHED", authenticated: true },
    { trustedAdapter: false, sourceKind: "AUTHENTICATED_PROVIDER" },
  );
  assert.equal(result.trusted, false);
});

test("G4-T48 synthetic profile passed to runtime remains disabled", () => {
  assert.equal(
    evaluateFacilityIdentity({ ...facilityArgs(), allowSyntheticProfile: false }).state,
    IdentityState.UNMATCHED,
  );
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled, false);
});

test("G4-T49 invalid/untrusted record is rejected without inventing conflict", () => {
  const result = normalizeTrustedIdentityObservation(
    { malformed: true },
    { trustedAdapter: false, sourceKind: "UNTRUSTED" },
  );
  assert.equal(result.trusted, false);
  assert.equal(result.reasons.includes("CALLER_CANNOT_ASSERT_AUTHORITY"), true);
});

test("G4-T50 partial candidate coverage cannot prove uniqueness", () => {
  assert.equal(
    facility({ uniqueness: { complete: false, plausible_count: 1 } }).state,
    IdentityState.UNMATCHED,
  );
});

test("G4-T51 secret/location/raw-error canaries are sanitized", () => {
  const safe = sanitizeIdentityError({
    code: "SOURCE_UNAVAILABLE",
    message: "SECRET address 36.1,128.1",
  });
  const text = JSON.stringify(safe);
  for (const canary of ["SECRET", "36.1", "128.1"]) assert.equal(text.includes(canary), false);
});

test("G4-T52 G2/G3 synthetic positives cannot close empty live reachability", () => {
  assert.equal(OPINET_RUNTIME_CONFIG.enabled, false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled, false);
  const composite = composeStationBinding({
    facility: facility(),
    entrance: entranceResult(),
    approach: approachResult(),
  });
  assert.equal(composite.authorization, false);
});

test("G4-T53 old G2/G3/model schemas stay separate and readable", () => {
  const g2 = JSON.parse(fs.readFileSync(
    new URL("../../shared/contracts/fuel-station-price-evidence.schema.json", import.meta.url),
    "utf8",
  ));
  const g3 = JSON.parse(fs.readFileSync(
    new URL("../../shared/contracts/fuel-station-availability-evidence.schema.json", import.meta.url),
    "utf8",
  ));
  const model = JSON.parse(fs.readFileSync(
    new URL("../../shared/contracts/model-interpreter-response.schema.json", import.meta.url),
    "utf8",
  ));
  const g4 = JSON.parse(fs.readFileSync(
    new URL("../../shared/contracts/fuel-station-identity-evidence.schema.json", import.meta.url),
    "utf8",
  ));
  assert.equal(g2.properties.contract_version.const, "fuel-station-price-evidence.v1");
  assert.equal(g3.properties.contract_version.const, "fuel-station-availability-evidence.v1");
  assert.equal(model.properties.schema_version.const, "1.3");
  assert.equal(g4.properties.contract_version.const, IDENTITY_CONTRACT_VERSION);
});

test("G4-T54 offline core has no credentials/network/provider registration", () => {
  assert.equal(process.env.OPINET_CERTKEY, undefined);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled, false);
  const source = fs.readFileSync(
    new URL("../src/providers/station-identity-contract.mjs", import.meta.url),
    "utf8",
  );
  assert.equal(source.includes("fetch("), false);
  assert.equal(source.includes("https://"), false);
});

function supportUnknownFixture() {
  return {
    state: SupportState.UNKNOWN,
    status: EvidenceStatus.UNVERIFIED,
    satisfied: null,
    reasons: ["FIXTURE_UNKNOWN"],
    authorization: false,
  };
}
