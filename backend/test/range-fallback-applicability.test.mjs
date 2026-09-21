import fs from "node:fs";
import test from "node:test";
import assert from "node:assert/strict";
import {
  RANGE_FALLBACK_POLICY_VERSION,
  RangeFallbackStatus,
  evaluateRangeFallbackApplicability,
  evaluateRangeFallbackDisclosure,
  evaluateRangeFallbackConfirmation,
  rangeFallbackInvalidated,
  defaultOfflineRangeFallbackPolicy,
} from "../src/providers/range-fallback-applicability.mjs";

function verified() {
  return { status: "VERIFIED", satisfied: true };
}

function base() {
  return {
    policy_version: RANGE_FALLBACK_POLICY_VERSION,
    policy_certified: true,
    client_policy_supported: true,
    flags_present: true,
    context_generation: 7,
    context: {
      flow_kind: "STANDALONE",
      urgent: false,
      low_fuel_warning: false,
      warning_or_unsupported_scope: false,
      active_trip_state: "ABSENT",
      price_constrained: false,
      cheapest_requested: false,
      ceiling_requested: false,
      reserve_assumes_successful_purchase: false,
    },
    requirements: {
      reachability: false,
      affirmative_reachability: false,
    },
    report: {
      source: "USER_REPORTED",
      confirmed: true,
      current_request: true,
      recalled: false,
      nonnumeric: false,
      normalized_m: 80000,
      revision: 3,
    },
    mandatory_evidence: {
      REAL_PLACE: verified(),
      FEATURE_MATCH: verified(),
      IDENTITY: verified(),
      ROUTE: verified(),
    },
    reachability: {
      state: "UNKNOWN",
      status: "UNVERIFIED",
      satisfied: null,
    },
    route: {
      station_subject_id: "station-1",
      driving_distance_m: 10000,
      report_revision: 3,
      context_generation: 7,
      fresh: true,
      directed_to_qualified_entrance: true,
    },
  };
}

test("D043-01 ordinary route inside raw DTE is diagnostic-only", () => {
  const r = evaluateRangeFallbackApplicability(base());
  assert.equal(r.status, RangeFallbackStatus.ELIGIBLE_DIAGNOSTIC);
  assert.equal(r.within_user_reported_dte, true);
  assert.equal(r.reachability_state, "UNKNOWN");
  assert.equal(r.reachability_verified, false);
  assert.equal(r.execution_authorized, false);
});

test("D043-02 route outside raw DTE excludes without unreachable claim", () => {
  const i = base();
  i.route.driving_distance_m = 80001;
  const r = evaluateRangeFallbackApplicability(i);
  assert.equal(r.status, RangeFallbackStatus.EXCLUDED);
  assert.equal(r.physical_unreachable_claim, false);
});

test("D043-03 exact equality passes raw-estimate screen but remains unknown", () => {
  const i = base();
  i.route.driving_distance_m = 80000;
  const r = evaluateRangeFallbackApplicability(i);
  assert.equal(r.status, RangeFallbackStatus.ELIGIBLE_DIAGNOSTIC);
  assert.equal(r.reachability_state, "UNKNOWN");
});

test("D043-04 explicit reachability requirement blocks fallback", () => {
  const i = base();
  i.requirements.reachability = true;
  assert.equal(
    evaluateRangeFallbackApplicability(i).status,
    RangeFallbackStatus.BLOCKED,
  );
});

test("D043-05 urgent, warning, unsupported, recalled or nonnumeric input blocks", () => {
  const cases = [];
  for (const key of [
    "urgent",
    "low_fuel_warning",
    "warning_or_unsupported_scope",
  ]) {
    const i = base();
    i.context[key] = true;
    cases.push(i);
  }
  const recalled = base();
  recalled.report.recalled = true;
  cases.push(recalled);
  const nonnumeric = base();
  nonnumeric.report.nonnumeric = true;
  cases.push(nonnumeric);
  const old = base();
  old.report.current_request = false;
  cases.push(old);

  for (const i of cases) {
    assert.equal(
      evaluateRangeFallbackApplicability(i).status,
      RangeFallbackStatus.BLOCKED,
    );
  }
});

test("D043-06 active-trip and price-constrained branches do not inherit fallback", () => {
  for (const patch of [
    { active_trip_state: "UNKNOWN" },
    { active_trip_state: "PRESENT" },
    { price_constrained: true },
    { cheapest_requested: true },
    { ceiling_requested: true },
  ]) {
    const i = base();
    Object.assign(i.context, patch);
    assert.equal(
      evaluateRangeFallbackApplicability(i).status,
      RangeFallbackStatus.BLOCKED,
    );
  }
});

test("D043-07 verified NOT_SUPPORTED and G1 conflict exclude", () => {
  for (const reachability of [
    {
      state: "NOT_SUPPORTED_BY_ESTIMATE",
      status: "VERIFIED",
      satisfied: false,
    },
    { state: "UNKNOWN", status: "CONFLICT", satisfied: null },
  ]) {
    const i = base();
    i.reachability = reachability;
    assert.equal(
      evaluateRangeFallbackApplicability(i).status,
      RangeFallbackStatus.EXCLUDED,
    );
  }
});

test("D043-08 verified strict reachability does not get relabelled as fallback", () => {
  const i = base();
  i.reachability = {
    state: "SUPPORTED_BY_ESTIMATE",
    status: "VERIFIED",
    satisfied: true,
  };
  const r = evaluateRangeFallbackApplicability(i);
  assert.equal(r.status, RangeFallbackStatus.BLOCKED);
  assert.equal(r.strict_reachability_available, true);
});

test("D043-09 mandatory station/identity/route evidence remains required", () => {
  for (const key of ["REAL_PLACE", "FEATURE_MATCH", "IDENTITY", "ROUTE"]) {
    const i = base();
    i.mandatory_evidence[key] = {
      status: "UNVERIFIED",
      satisfied: null,
    };
    assert.equal(
      evaluateRangeFallbackApplicability(i).status,
      RangeFallbackStatus.BLOCKED,
    );
  }
});

test("D043-10 route must be fresh, entrance-bound and report/context-bound", () => {
  const mutations = [
    (i) => {
      i.route.fresh = false;
    },
    (i) => {
      i.route.directed_to_qualified_entrance = false;
    },
    (i) => {
      i.route.report_revision = 99;
    },
    (i) => {
      i.route.context_generation = 99;
    },
    (i) => {
      i.route.driving_distance_m = 0;
    },
  ];

  for (const mutate of mutations) {
    const i = base();
    mutate(i);
    assert.equal(
      evaluateRangeFallbackApplicability(i).status,
      RangeFallbackStatus.BLOCKED,
    );
  }
});

test("D043-11 disclosure states estimate and unverified reachability", () => {
  const r = evaluateRangeFallbackApplicability(base());
  assert.deepEqual(r.disclosures_required, [
    "DTE_IS_ESTIMATE",
    "ACTUAL_REACHABILITY_NOT_VERIFIED",
  ]);
  assert.equal(r.ranking_objective, "SHORTEST_DRIVING_ETA_DISTANCE");
});

test("D043-12 complete disclosure becomes consent-eligible offline only", () => {
  const d = evaluateRangeFallbackApplicability(base());
  const r = evaluateRangeFallbackDisclosure(d, {
    delivered: true,
    interrupted: false,
    disclosures: d.disclosures_required,
    generation: "g1",
    report_revision: 3,
    route_revision: "r1",
    identity_revision: "i1",
    policy_revision: "p1",
    operating_revision: "o1",
  });
  assert.equal(r.consent_eligible, true);
  assert.equal(r.execution_authorized, false);
});

test("D043-13 missing, interrupted or mismatched disclosure blocks", () => {
  const d = evaluateRangeFallbackApplicability(base());
  for (const receipt of [
    { delivered: false },
    {
      delivered: true,
      interrupted: true,
      disclosures: d.disclosures_required,
    },
    {
      delivered: true,
      interrupted: false,
      disclosures: ["DTE_IS_ESTIMATE"],
      generation: "g",
      report_revision: 3,
      route_revision: "r",
      identity_revision: "i",
      policy_revision: "p",
    },
  ]) {
    assert.equal(
      evaluateRangeFallbackDisclosure(d, receipt).status,
      RangeFallbackStatus.BLOCKED,
    );
  }
});

test("D043-14 confirmation must match disclosure revisions", () => {
  const d = evaluateRangeFallbackApplicability(base());
  const disclosure = evaluateRangeFallbackDisclosure(d, {
    delivered: true,
    interrupted: false,
    disclosures: d.disclosures_required,
    generation: "g1",
    report_revision: 3,
    route_revision: "r1",
    identity_revision: "i1",
    policy_revision: "p1",
    operating_revision: "o1",
  });

  const ok = evaluateRangeFallbackConfirmation(disclosure, {
    explicit: true,
    accepted: true,
    generation: "g1",
    report_revision: 3,
    route_revision: "r1",
    identity_revision: "i1",
    policy_revision: "p1",
    operating_revision: "o1",
  });
  assert.equal(ok.confirmation_accepted_offline, true);
  assert.equal(ok.execution_authorized, false);

  const bad = evaluateRangeFallbackConfirmation(disclosure, {
    explicit: true,
    accepted: true,
    generation: "g2",
    report_revision: 3,
    route_revision: "r1",
    identity_revision: "i1",
    policy_revision: "p1",
    operating_revision: "o1",
  });
  assert.equal(bad.status, RangeFallbackStatus.BLOCKED);
});

test("D043-15 revisions, restart, cancel or new request invalidate", () => {
  const prev = {
    generation: "g",
    report_revision: 1,
    route_revision: "r",
    identity_revision: "i",
    operating_revision: "o",
    policy_revision: "p",
    backend_revision: "b",
    session_id: "s",
  };

  for (const key of Object.keys(prev)) {
    assert.equal(
      rangeFallbackInvalidated(prev, {
        ...prev,
        [key]: String(prev[key]) + "2",
      }),
      true,
    );
  }
  assert.equal(rangeFallbackInvalidated(prev, { ...prev, restart: true }), true);
  assert.equal(
    rangeFallbackInvalidated(prev, { ...prev, cancelled: true }),
    true,
  );
  assert.equal(
    rangeFallbackInvalidated(prev, { ...prev, new_request: true }),
    true,
  );
});

test("D043-16 unknown policy/client or missing flags fail closed", () => {
  for (const patch of [
    { policy_version: "unknown" },
    { policy_certified: false },
    { client_policy_supported: false },
    { flags_present: false },
  ]) {
    const i = base();
    Object.assign(i, patch);
    assert.equal(
      evaluateRangeFallbackApplicability(i).status,
      RangeFallbackStatus.BLOCKED,
    );
  }
});

test("D043-17 defaults are offline and cannot execute", () => {
  const r = defaultOfflineRangeFallbackPolicy();
  assert.equal(r.live_enabled, false);
  assert.equal(r.diagnostic_only, true);
  assert.equal(r.execution_authorized, false);
});

test("D043-18 schema pins offline version and forbids execution authorization", () => {
  const schema = JSON.parse(
    fs.readFileSync(
      new URL(
        "../../shared/contracts/fuel-range-fallback-applicability.schema.json",
        import.meta.url,
      ),
      "utf8",
    ),
  );
  assert.equal(
    schema.properties.contract_version.const,
    RANGE_FALLBACK_POLICY_VERSION,
  );
  assert.equal(schema.properties.execution_authorized.const, false);
  assert.equal(schema.additionalProperties, false);
});
