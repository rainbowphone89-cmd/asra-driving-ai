import fs from "node:fs";
import test from "node:test";
import assert from "node:assert/strict";
import {
  OPERATING_APPLICABILITY_POLICY_VERSION,
  ApplicabilityStatus,
  evaluateOperatingApplicability,
  evaluateDisclosureDelivery,
  evaluateLocalConfirmation,
  invalidationRequired,
  acceptLateResponse,
  defaultOfflineOperatingPolicy,
} from "../src/providers/operating-applicability-policy.mjs";

function verified() {
  return { status: "VERIFIED", satisfied: true };
}

function base(overrides = {}) {
  return {
    policy_version: OPERATING_APPLICABILITY_POLICY_VERSION,
    policy_certified: true,
    client_policy_supported: true,
    flags_present: true,
    context: {
      flow_kind: "STANDALONE",
      urgent: false,
      warning_or_unsupported_scope: false,
      active_trip_state: "ABSENT",
      price_constrained: false,
      cheapest_requested: false,
      ceiling_requested: false,
      reserve_assumes_successful_purchase: false,
    },
    mandatory_evidence: {
      REAL_PLACE: verified(),
      FEATURE_MATCH: verified(),
      RANGE_INPUT: verified(),
      DRIVING_ETA: verified(),
      REACHABILITY: verified(),
      IDENTITY: verified(),
      ROUTE: verified(),
    },
    requirements: { open_now: false, open_at_arrival: false },
    operating: {
      open_now: { state: "UNKNOWN", status: "UNVERIFIED", subject_match: true },
      open_at_arrival: { state: "UNKNOWN", status: "UNVERIFIED", subject_match: true },
    },
    ...overrides,
  };
}

test("D041-01 ordinary standalone unknown/unknown is diagnostic-eligible with two disclosures", () => {
  const r = evaluateOperatingApplicability(base());
  assert.equal(r.status, ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC);
  assert.deepEqual(r.disclosures_required, ["OPEN_NOW_UNKNOWN", "OPEN_AT_ARRIVAL_UNKNOWN"]);
  assert.equal(r.execution_authorized, false);
  assert.equal(r.consent_eligible, false);
});

test("D041-02 either explicitly required operating predicate UNKNOWN blocks", () => {
  for (const key of ["open_now", "open_at_arrival"]) {
    const i = base();
    i.requirements[key] = true;
    assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.BLOCKED);
  }
});

test("D041-03 NOW verified open and optional ARRIVAL unknown discloses only ARRIVAL", () => {
  const i = base();
  i.operating.open_now = { state: "OPEN", status: "VERIFIED", subject_match: true };
  const r = evaluateOperatingApplicability(i);
  assert.equal(r.status, ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC);
  assert.deepEqual(r.disclosures_required, ["OPEN_AT_ARRIVAL_UNKNOWN"]);
});

test("D041-04 ARRIVAL verified open but NOW qualified closed excludes", () => {
  const i = base();
  i.operating.open_at_arrival = { state: "OPEN", status: "VERIFIED", subject_match: true };
  i.operating.open_now = { state: "CLOSED", status: "VERIFIED", subject_match: true, qualified_negative: true };
  assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.HOLD_EXCLUDE);
});

test("D041-05 conflict, unresolved closure, or lost negative continuity holds", () => {
  for (const open_now of [
    { state: "UNKNOWN", status: "CONFLICT", subject_match: true },
    { state: "UNKNOWN", status: "STALE", subject_match: true, unresolved_negative_history: true },
    { state: "UNKNOWN", status: "UNVERIFIED", subject_match: true, negative_history_continuity_lost: true },
  ]) {
    const i = base();
    i.operating.open_now = open_now;
    assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.HOLD_EXCLUDE);
  }
});

test("D041-06 expired positive is stale unknown and requires renewed warning", () => {
  const i = base();
  i.operating.open_now = { state: "OPEN", status: "STALE", subject_match: true };
  const r = evaluateOperatingApplicability(i);
  assert.equal(r.status, ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC);
  assert.ok(r.disclosures_required.includes("OPEN_NOW_UNKNOWN"));
  assert.ok(r.reasons.includes("OPEN_NOW_STALE"));
});

test("D041-07 wrong-subject negative does not bind this station", () => {
  const i = base();
  i.operating.open_now = { state: "CLOSED", status: "VERIFIED", subject_match: false, qualified_negative: true };
  assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC);
});

test("D041-08 mandatory identity uncertainty still blocks", () => {
  const i = base();
  i.operating.open_now = { state: "CLOSED", status: "VERIFIED", subject_match: false, qualified_negative: true };
  i.mandatory_evidence.IDENTITY = { status: "UNVERIFIED", satisfied: null };
  assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.BLOCKED);
});

test("D041-09 G1 unknown, urgency, unsupported scope, and reserve purchase assumption block", () => {
  const cases = [];
  const g1 = base();
  g1.mandatory_evidence.REACHABILITY = { status: "UNVERIFIED", satisfied: null };
  cases.push(g1);
  const urgent = base();
  urgent.context.urgent = true;
  cases.push(urgent);
  const unsupported = base();
  unsupported.context.warning_or_unsupported_scope = true;
  cases.push(unsupported);
  const reserve = base();
  reserve.context.reserve_assumes_successful_purchase = true;
  cases.push(reserve);
  for (const i of cases) assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.BLOCKED);
});

test("D041-10 active trip unknown/present and cheapest/ceiling remain on existing branches", () => {
  for (const patch of [
    { active_trip_state: "UNKNOWN" },
    { active_trip_state: "PRESENT" },
    { cheapest_requested: true },
    { ceiling_requested: true },
    { price_constrained: true },
  ]) {
    const i = base();
    Object.assign(i.context, patch);
    assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.BLOCKED);
  }
});

test("D041-11 validated extra opening requirement cannot be stripped", () => {
  const i = base();
  i.requirements.validated_extra_open_now = true;
  assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.BLOCKED);
});

test("D041-12 complete disclosure becomes consent-eligible but never execution-authorized", () => {
  const d = evaluateOperatingApplicability(base());
  const r = evaluateDisclosureDelivery(d, {
    delivered: true,
    interrupted: false,
    disclosures: ["OPEN_NOW_UNKNOWN", "OPEN_AT_ARRIVAL_UNKNOWN"],
    generation: "g1",
    policy_revision: "p1",
    identity_revision: "i1",
    route_revision: "r1",
    operating_revision: "o1",
  });
  assert.equal(r.consent_eligible, true);
  assert.equal(r.execution_authorized, false);
});

test("D041-13 missing, interrupted, or mismatched warning blocks consent", () => {
  const d = evaluateOperatingApplicability(base());
  for (const receipt of [
    { delivered: false },
    {
      delivered: true,
      interrupted: true,
      disclosures: d.disclosures_required,
      generation: "g1",
      policy_revision: "p1",
      identity_revision: "i1",
      route_revision: "r1",
    },
    {
      delivered: true,
      interrupted: false,
      disclosures: ["OPEN_NOW_UNKNOWN"],
      generation: "g1",
      policy_revision: "p1",
      identity_revision: "i1",
      route_revision: "r1",
    },
  ]) {
    assert.equal(evaluateDisclosureDelivery(d, receipt).status, ApplicabilityStatus.BLOCKED);
  }
});

test("D041-14 early or revision-mismatched confirmation blocks", () => {
  const d = evaluateOperatingApplicability(base());
  assert.equal(evaluateLocalConfirmation(d, { explicit: true, accepted: true }).status, ApplicabilityStatus.BLOCKED);

  const disclosure = evaluateDisclosureDelivery(d, {
    delivered: true,
    interrupted: false,
    disclosures: d.disclosures_required,
    generation: "g1",
    policy_revision: "p1",
    identity_revision: "i1",
    route_revision: "r1",
    operating_revision: "o1",
  });
  const bad = {
    explicit: true,
    accepted: true,
    generation: "g2",
    policy_revision: "p1",
    identity_revision: "i1",
    route_revision: "r1",
    operating_revision: "o1",
  };
  assert.equal(evaluateLocalConfirmation(disclosure, bad).status, ApplicabilityStatus.BLOCKED);
});

test("D041-15 matched local confirmation remains offline-only", () => {
  const d = evaluateOperatingApplicability(base());
  const disclosure = evaluateDisclosureDelivery(d, {
    delivered: true,
    interrupted: false,
    disclosures: d.disclosures_required,
    generation: "g1",
    policy_revision: "p1",
    identity_revision: "i1",
    route_revision: "r1",
    operating_revision: "o1",
  });
  const r = evaluateLocalConfirmation(disclosure, {
    explicit: true,
    accepted: true,
    generation: "g1",
    policy_revision: "p1",
    identity_revision: "i1",
    route_revision: "r1",
    operating_revision: "o1",
  });
  assert.equal(r.confirmation_accepted_offline, true);
  assert.equal(r.execution_authorized, false);
});

test("D041-16 relevant revision changes or restart invalidate consent and late responses", () => {
  const prev = {
    input_revision: "a",
    route_revision: "r",
    identity_revision: "i",
    operating_revision: "o",
    policy_revision: "p",
    backend_revision: "b",
    generation: "g",
    session_id: "s",
  };
  for (const key of Object.keys(prev)) {
    const next = { ...prev, [key]: prev[key] + "2" };
    assert.equal(invalidationRequired(prev, next), true);
    assert.equal(acceptLateResponse(prev, next), false);
  }
  assert.equal(invalidationRequired(prev, { ...prev, restart: true }), true);
});

test("D041-17 isolated optional timeout can become unknown; auth/rights/control failure cannot", () => {
  const timeout = base();
  timeout.operating.open_now = {
    state: "UNKNOWN",
    status: "UNVERIFIED",
    subject_match: true,
    source_failure: "TIMEOUT",
    source_optional: true,
    failure_isolated: true,
  };
  assert.equal(evaluateOperatingApplicability(timeout).status, ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC);

  for (const code of ["AUTH_DENIED", "AUTH_MISSING", "RIGHTS_DENIED", "CONTROL_UNAVAILABLE", "POLICY_UNAVAILABLE"]) {
    const i = base();
    i.operating.open_now = {
      state: "UNKNOWN",
      status: "UNVERIFIED",
      subject_match: true,
      source_failure: code,
      source_optional: true,
      failure_isolated: true,
    };
    assert.equal(evaluateOperatingApplicability(i).status, ApplicabilityStatus.BLOCKED);
  }
});

test("D041-18 old client, unknown policy/version, uncertified policy, or absent flags blocks", () => {
  for (const patch of [
    { client_policy_supported: false },
    { policy_version: "unknown" },
    { policy_certified: false },
    { flags_present: false },
  ]) {
    assert.equal(evaluateOperatingApplicability(base(patch)).status, ApplicabilityStatus.BLOCKED);
  }
});

test("D041-19 price, POI, or road-route success cannot be promoted into opening proof", () => {
  const i = base({ price_verified: true, poi_verified: true, road_route_verified: true });
  const r = evaluateOperatingApplicability(i);
  assert.deepEqual(r.disclosures_required, ["OPEN_NOW_UNKNOWN", "OPEN_AT_ARRIVAL_UNKNOWN"]);
});

test("D041-20 qualified closed target excludes only that target decision", () => {
  const closed = base();
  closed.operating.open_now = { state: "CLOSED", status: "VERIFIED", subject_match: true, qualified_negative: true };
  assert.equal(evaluateOperatingApplicability(closed).status, ApplicabilityStatus.HOLD_EXCLUDE);
  assert.equal(evaluateOperatingApplicability(base()).status, ApplicabilityStatus.ELIGIBLE_DIAGNOSTIC);
});

test("D041-21 offline defaults never activate runtime", () => {
  const r = defaultOfflineOperatingPolicy();
  assert.equal(r.live_enabled, false);
  assert.equal(r.diagnostic_only, true);
  assert.equal(r.execution_authorized, false);
});

test("D041-22 schema pins offline version and forbids execution authorization", () => {
  const schema = JSON.parse(
    fs.readFileSync(
      new URL("../../shared/contracts/fuel-operating-applicability.schema.json", import.meta.url),
      "utf8",
    ),
  );
  assert.equal(schema.properties.contract_version.const, OPERATING_APPLICABILITY_POLICY_VERSION);
  assert.equal(schema.properties.execution_authorized.const, false);
  assert.equal(schema.additionalProperties, false);
});
