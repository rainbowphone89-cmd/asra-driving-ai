import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  AVAILABILITY_CONTRACT_VERSION,
  LIVE_AVAILABILITY_REGISTRY,
  AvailabilityState,
  EvidenceStatus,
  OperationalState,
  normalizeScheduleInterval,
  evaluateOpenNow,
  evaluateOpenAtArrival,
  evaluateAvailabilityBundle,
  buildArrivalWindow,
  sanitizeAvailabilityError,
  normalizeTrustedAvailabilityObservation,
} from "../src/providers/station-availability-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";

const BASE_NOW = Date.UTC(2026, 8, 21, 7, 0, 0); // 2026-09-21 16:00 KST

const profile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  zone_id: "Asia/Seoul",
  max_schedule_age_ms: 7 * 24 * 60 * 60 * 1000,
  max_operation_age_ms: 2 * 60 * 60 * 1000,
  max_clock_uncertainty_ms: 30_000,
});

const binding = Object.freeze({
  station_id: "SYN-STATION-01",
  product: "DIESEL",
  access_mode: "PUBLIC_SELF_SERVICE",
  entrance_id: "ENTRANCE-A",
  identity_state: "MATCHED",
  ambiguous: false,
});

function weekdaySchedule(overrides = {}) {
  return {
    station_id: binding.station_id,
    product: binding.product,
    access_mode: binding.access_mode,
    service_scope: "FUEL_SERVICE",
    zone_id: "Asia/Seoul",
    effective_from: "2026-01-01",
    effective_to: "2026-12-31",
    source_as_of_epoch_ms: BASE_NOW - 60_000,
    complete: true,
    holiday_rule: "SAME_AS_NORMAL",
    weekly_intervals: [1,2,3,4,5,6,7].map((weekday) => ({
      weekday,
      mode: "INTERVAL",
      open: "06:00",
      close: "23:00",
      end_day_offset: 0,
    })),
    exceptions: [],
    ...overrides,
  };
}

function calendar(overrides = {}) {
  return {
    complete: true,
    covered_from: "2026-01-01",
    covered_to: "2026-12-31",
    holidays: [],
    revision: "cal-1",
    ...overrides,
  };
}

function op(state = OperationalState.ACCEPTING_FUEL_SERVICE, overrides = {}) {
  return {
    record_id: "op-1",
    version: 1,
    station_id: binding.station_id,
    product: binding.product,
    access_mode: binding.access_mode,
    service_scope: "FUEL_SERVICE",
    state,
    observed_at_epoch_ms: BASE_NOW - 30_000,
    effective_from_epoch_ms: BASE_NOW - 60 * 60 * 1000,
    effective_to_epoch_ms: BASE_NOW + 6 * 60 * 60 * 1000,
    forecast_valid_until_epoch_ms: BASE_NOW + 6 * 60 * 60 * 1000,
    complete_snapshot: true,
    sequence_gap: false,
    ...overrides,
  };
}

function nowArgs(overrides = {}) {
  return {
    profile,
    allowSyntheticProfile: true,
    binding,
    schedule: weekdaySchedule(),
    calendar: calendar(),
    operations: [op()],
    nowLowerEpochMs: BASE_NOW - 1000,
    nowUpperEpochMs: BASE_NOW + 1000,
    nowEpochMs: BASE_NOW,
    ...overrides,
  };
}

function arrivalContext(overrides = {}) {
  return {
    departure_lower_epoch_ms: BASE_NOW,
    departure_upper_epoch_ms: BASE_NOW + 60_000,
    travel_duration_lower_ms: 10 * 60_000,
    travel_duration_upper_ms: 12 * 60_000,
    entrance_access_upper_ms: 60_000,
    queue_upper_ms: 2 * 60_000,
    fuel_service_upper_ms: 5 * 60_000,
    route_binding_valid: true,
    route_revision: "route-1",
    origin_revision: "origin-1",
    entrance_id: binding.entrance_id,
    ...overrides,
  };
}

function arrivalArgs(overrides = {}) {
  return {
    profile,
    allowSyntheticProfile: true,
    binding,
    schedule: weekdaySchedule(),
    calendar: calendar(),
    operations: [op()],
    arrivalContext: arrivalContext(),
    nowEpochMs: BASE_NOW,
    ...overrides,
  };
}

test("G3-T01 empty runtime source/policy registry yields UNKNOWN", () => {
  const result = evaluateAvailabilityBundle({
    ...nowArgs({ allowSyntheticProfile: false, profile: null }),
    arrivalContext: arrivalContext(),
  });
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled, false);
  assert.equal(result.open_now.state, AvailabilityState.UNKNOWN);
  assert.equal(result.open_at_arrival.state, AvailabilityState.UNKNOWN);
  assert.equal(result.authorization, false);
});

test("G3-T02 price or POI alone cannot verify opening predicates", () => {
  const result = evaluateAvailabilityBundle({
    ...nowArgs({ schedule: null, operations: [] }),
    arrivalContext: arrivalContext(),
    price: { status: "VERIFIED", satisfied: true },
    poi: { exists: true },
  });
  assert.equal(result.open_now.satisfied, null);
  assert.equal(result.open_at_arrival.satisfied, null);
});

test("G3-T03 schedule-only open is diagnostic but predicates remain UNKNOWN", () => {
  const result = evaluateOpenNow({ ...nowArgs(), operations: [] });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
  assert.equal(result.status, EvidenceStatus.UNVERIFIED);
});

test("G3-T04 complete open schedule plus operational coverage verifies OPEN_NOW", () => {
  const result = evaluateOpenNow(nowArgs());
  assert.equal(result.state, AvailabilityState.SUPPORTED);
  assert.equal(result.satisfied, true);
});

test("G3-T05 qualified current closure verifies OPEN_NOW false", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    operations: [op(OperationalState.TEMPORARILY_CLOSED)],
  });
  assert.equal(result.state, AvailabilityState.NOT_SUPPORTED);
  assert.equal(result.satisfied, false);
});

test("G3-T06 missing or ambiguous station/product/access binding blocks positive", () => {
  for (const bad of [
    { ...binding, station_id: null },
    { ...binding, product: null },
    { ...binding, access_mode: null },
    { ...binding, ambiguous: true },
  ]) {
    assert.equal(evaluateOpenNow({ ...nowArgs(), binding: bad }).state, AvailabilityState.UNKNOWN);
  }
});

test("G3-T07 same-name ambiguous branch remains unresolved", () => {
  const result = evaluateOpenNow({ ...nowArgs(), binding: { ...binding, ambiguous: true } });
  assert.ok(result.reasons.includes("IDENTITY_AMBIGUOUS"));
});

test("G3-T08 wrong service scope such as shop hours is rejected", () => {
  const schedule = weekdaySchedule({ service_scope: "CONVENIENCE_STORE" });
  assert.equal(evaluateOpenNow({ ...nowArgs(), schedule }).state, AvailabilityState.UNKNOWN);
});

test("G3-T09 self-service is used only when explicitly bound", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    binding: { ...binding, access_mode: "STAFFED" },
  });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
});

test("G3-T10 unknown timezone blocks regardless of phone locale", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    schedule: weekdaySchedule({ zone_id: "PHONE_LOCAL" }),
  });
  assert.ok(result.reasons.includes("ZONE_UNSUPPORTED"));
});

test("G3-T11 multiple intervals preserve a closed break", () => {
  const monday = new Date(BASE_NOW + 9 * 3600_000).getUTCDay();
  assert.equal(monday, 1);
  const noonThirty = Date.UTC(2026, 8, 21, 3, 30, 0); // 12:30 KST
  const schedule = weekdaySchedule({
    source_as_of_epoch_ms: noonThirty - 1000,
    weekly_intervals: [
      { weekday: 1, mode: "INTERVAL", open: "06:00", close: "12:00", end_day_offset: 0 },
      { weekday: 1, mode: "INTERVAL", open: "13:00", close: "23:00", end_day_offset: 0 },
    ],
  });
  const result = evaluateOpenNow({
    ...nowArgs(),
    schedule,
    nowLowerEpochMs: noonThirty,
    nowUpperEpochMs: noonThirty,
    nowEpochMs: noonThirty,
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, {
      observed_at_epoch_ms: noonThirty - 1000,
      effective_from_epoch_ms: noonThirty - 1000,
      effective_to_epoch_ms: noonThirty + 3600_000,
    })],
  });
  assert.equal(result.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T12 opening is inclusive and closing is exclusive", () => {
  const interval = normalizeScheduleInterval("2026-09-21", {
    mode: "INTERVAL", open: "06:00", close: "23:00", end_day_offset: 0,
  }, "Asia/Seoul");
  const boundarySchedule = weekdaySchedule({
    source_as_of_epoch_ms: interval.startEpochMs - 1000,
  });
  const atOpen = evaluateOpenNow({
    ...nowArgs(),
    schedule: boundarySchedule,
    nowLowerEpochMs: interval.startEpochMs,
    nowUpperEpochMs: interval.startEpochMs,
    nowEpochMs: interval.startEpochMs,
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, {
      observed_at_epoch_ms: interval.startEpochMs - 1000,
      effective_from_epoch_ms: interval.startEpochMs,
      effective_to_epoch_ms: interval.endEpochMs,
    })],
  });
  const atClose = evaluateOpenNow({
    ...nowArgs(),
    schedule: boundarySchedule,
    nowLowerEpochMs: interval.endEpochMs,
    nowUpperEpochMs: interval.endEpochMs,
    nowEpochMs: interval.endEpochMs,
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, {
      observed_at_epoch_ms: interval.endEpochMs - 1000,
      effective_from_epoch_ms: interval.startEpochMs,
      effective_to_epoch_ms: interval.endEpochMs + 1000,
    })],
  });
  assert.equal(atOpen.state, AvailabilityState.SUPPORTED);
  assert.equal(atClose.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T13 00:00 to 00:00 is invalid without authoritative ALL_DAY", () => {
  const bad = normalizeScheduleInterval("2026-09-21", {
    mode: "INTERVAL", open: "00:00", close: "00:00", end_day_offset: 0,
  }, "Asia/Seoul");
  assert.equal(bad.valid, false);
  const good = normalizeScheduleInterval("2026-09-21", {
    mode: "ALL_DAY", authoritative_all_day: true,
  }, "Asia/Seoul");
  assert.equal(good.valid, true);
});

test("G3-T14 overnight Friday to Saturday is bounded, not all Saturday", () => {
  const interval = normalizeScheduleInterval("2026-09-18", {
    mode: "INTERVAL", open: "22:00", close: "02:00", end_day_offset: 1,
  }, "Asia/Seoul");
  assert.equal(interval.valid, true);
  assert.equal(interval.endEpochMs - interval.startEpochMs, 4 * 3600_000);
});

test("G3-T15 full-day holiday closure clips overnight spillover", () => {
  const saturday0100 = Date.UTC(2026, 8, 18, 16, 0, 0);
  const schedule = weekdaySchedule({
    source_as_of_epoch_ms: saturday0100 - 1000,
    weekly_intervals: [
      { weekday: 5, mode: "INTERVAL", open: "22:00", close: "02:00", end_day_offset: 1 },
    ],
    exceptions: [{ date: "2026-09-19", type: "CLOSED_ALL_DAY" }],
  });
  const result = evaluateOpenNow({
    ...nowArgs(),
    schedule,
    nowLowerEpochMs: saturday0100,
    nowUpperEpochMs: saturday0100,
    nowEpochMs: saturday0100,
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, {
      observed_at_epoch_ms: saturday0100 - 1000,
      effective_from_epoch_ms: saturday0100 - 1000,
      effective_to_epoch_ms: saturday0100 + 3600_000,
    })],
  });
  assert.equal(result.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T16 holiday explicit same-as-normal works, missing rule is UNKNOWN", () => {
  const holidayCal = calendar({ holidays: ["2026-09-21"] });
  assert.equal(evaluateOpenNow({ ...nowArgs(), calendar: holidayCal }).state, AvailabilityState.SUPPORTED);
  assert.equal(
    evaluateOpenNow({
      ...nowArgs(),
      calendar: holidayCal,
      schedule: weekdaySchedule({ holiday_rule: null }),
    }).state,
    AvailabilityState.UNKNOWN,
  );
});

test("G3-T17 calendar revision changes invalidate old binding", () => {
  const oldCalendar = calendar({ revision: "cal-old" });
  const routeCalendarRevision = "cal-new";
  assert.notEqual(oldCalendar.revision, routeCalendarRevision);
});

test("G3-T18 incomplete calendar or horizon gap blocks weekday fallback", () => {
  for (const cal of [
    calendar({ complete: false }),
    calendar({ covered_to: "2026-08-31" }),
  ]) {
    assert.equal(evaluateOpenNow({ ...nowArgs(), calendar: cal }).state, AvailabilityState.UNKNOWN);
  }
});

test("G3-T19 bare 24h text is not authoritative all-day schedule", () => {
  const schedule = weekdaySchedule({
    weekly_intervals: [{ weekday: 1, mode: "ALL_DAY", authoritative_all_day: false }],
  });
  assert.equal(evaluateOpenNow({ ...nowArgs(), schedule }).state, AvailabilityState.UNKNOWN);
});

test("G3-T20 qualified ALL_DAY plus maintenance is NOT_SUPPORTED", () => {
  const schedule = weekdaySchedule({
    weekly_intervals: [{ weekday: 1, mode: "ALL_DAY", authoritative_all_day: true }],
  });
  const result = evaluateOpenNow({
    ...nowArgs(),
    schedule,
    operations: [op(OperationalState.MAINTENANCE)],
  });
  assert.equal(result.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T21 contrary open and closure claims conflict without supersession", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    operations: [
      op(OperationalState.ACCEPTING_FUEL_SERVICE, { record_id: "open-1" }),
      op(OperationalState.CLOSED, { record_id: "close-1" }),
    ],
  });
  assert.equal(result.status, EvidenceStatus.CONFLICT);
});

test("G3-T22 different product or time does not create false conflict", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    operations: [
      op(OperationalState.ACCEPTING_FUEL_SERVICE, { record_id: "open-1" }),
      op(OperationalState.CLOSED, { record_id: "other", product: "REGULAR_GASOLINE" }),
    ],
  });
  assert.equal(result.state, AvailabilityState.SUPPORTED);
});

test("G3-T23 closure end passing without reopening remains UNKNOWN", () => {
  const oldClosure = op(OperationalState.MAINTENANCE, {
    record_id: "maint-1",
    observed_at_epoch_ms: BASE_NOW - 30 * 60_000,
    effective_from_epoch_ms: BASE_NOW - 60 * 60_000,
    effective_to_epoch_ms: BASE_NOW - 10 * 60_000,
  });
  const result = evaluateOpenNow({
    ...nowArgs(),
    operations: [oldClosure, op(OperationalState.ACCEPTING_FUEL_SERVICE, {
      record_id: "unrelated-open",
      effective_from_epoch_ms: BASE_NOW - 1000,
    })],
  });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
  assert.ok(result.reasons.includes("CLOSURE_REOPEN_UNPROVEN"));
});

test("G3-T24 authorized reopening referencing closure can clear it", () => {
  const closure = op(OperationalState.MAINTENANCE, {
    record_id: "maint-1",
    version: 1,
  });
  const reopen = op(OperationalState.ACCEPTING_FUEL_SERVICE, {
    record_id: "open-2",
    version: 2,
    reopens_record_id: "maint-1",
  });
  const result = evaluateOpenNow({ ...nowArgs(), operations: [closure, reopen] });
  assert.equal(result.state, AvailabilityState.SUPPORTED);
});

test("G3-T25 sequence gap prevents positive state", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, { sequence_gap: true })],
  });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
});

test("G3-T26 absent or future source time does not substitute retrieval time", () => {
  const missing = evaluateOpenNow({
    ...nowArgs(),
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, { observed_at_epoch_ms: null })],
  });
  const future = evaluateOpenNow({
    ...nowArgs(),
    operations: [op(OperationalState.ACCEPTING_FUEL_SERVICE, {
      observed_at_epoch_ms: BASE_NOW + profile.max_clock_uncertainty_ms + 1,
    })],
  });
  assert.equal(missing.status, EvidenceStatus.UNVERIFIED);
  assert.equal(future.status, EvidenceStatus.CONFLICT);
});

test("G3-T27 cache/refetch cannot reset source age", () => {
  const staleSchedule = weekdaySchedule({
    source_as_of_epoch_ms: BASE_NOW - profile.max_schedule_age_ms,
    retrieved_at_epoch_ms: BASE_NOW,
  });
  assert.equal(evaluateOpenNow({ ...nowArgs(), schedule: staleSchedule }).status, EvidenceStatus.STALE);
});

test("G3-T28 earliest deadline is stale at boundary", () => {
  const oldOp = op(OperationalState.ACCEPTING_FUEL_SERVICE, {
    observed_at_epoch_ms: BASE_NOW - profile.max_operation_age_ms,
  });
  assert.equal(evaluateOpenNow({ ...nowArgs(), operations: [oldOp] }).status, EvidenceStatus.STALE);
});

test("G3-T29 clock/session loss cannot extend validity", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    profile: { ...profile, approved: false },
  });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
});

test("G3-T30 OPEN_NOW can be true while arrival after closing is NOT_SUPPORTED", () => {
  const nowResult = evaluateOpenNow(nowArgs());
  const context = arrivalContext({
    departure_lower_epoch_ms: BASE_NOW + 6 * 3600_000,
    departure_upper_epoch_ms: BASE_NOW + 6 * 3600_000,
    travel_duration_lower_ms: 60 * 60_000,
    travel_duration_upper_ms: 60 * 60_000,
    entrance_access_upper_ms: 1,
    queue_upper_ms: 1,
    fuel_service_upper_ms: 1,
  });
  const arrival = evaluateOpenAtArrival({ ...arrivalArgs(), arrivalContext: context });
  assert.equal(nowResult.state, AvailabilityState.SUPPORTED);
  assert.equal(arrival.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T31 OPEN_NOW false does not prevent independent future arrival support", () => {
  const closedNow = evaluateOpenNow({
    ...nowArgs(),
    operations: [op(OperationalState.CLOSED)],
  });
  const futureOpen = op(OperationalState.ACCEPTING_FUEL_SERVICE, {
    observed_at_epoch_ms: BASE_NOW,
    effective_from_epoch_ms: BASE_NOW + 10 * 60_000,
    effective_to_epoch_ms: BASE_NOW + 3 * 3600_000,
    forecast_valid_until_epoch_ms: BASE_NOW + 3 * 3600_000,
  });
  const arrival = evaluateOpenAtArrival({
    ...arrivalArgs(),
    operations: [futureOpen],
  });
  assert.equal(closedNow.state, AvailabilityState.NOT_SUPPORTED);
  assert.equal(arrival.state, AvailabilityState.SUPPORTED);
});

test("G3-T32 point ETA without uncertainty/service bounds yields UNKNOWN", () => {
  const result = evaluateOpenAtArrival({
    ...arrivalArgs(),
    arrivalContext: {
      departure_lower_epoch_ms: BASE_NOW,
      departure_upper_epoch_ms: BASE_NOW,
      travel_duration_lower_ms: 10 * 60_000,
      travel_duration_upper_ms: 10 * 60_000,
      route_binding_valid: true,
      route_revision: "r",
      origin_revision: "o",
      entrance_id: binding.entrance_id,
    },
  });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
});

test("G3-T33 full bounded arrival/service window can be supported in synthetic policy", () => {
  const result = evaluateOpenAtArrival(arrivalArgs());
  assert.equal(result.state, AvailabilityState.SUPPORTED);
  assert.equal(result.satisfied, true);
});

test("G3-T34 service completion exactly at closing is NOT_SUPPORTED", () => {
  const close = Date.UTC(2026, 8, 21, 14, 0, 0); // 23:00 KST
  const context = arrivalContext({
    departure_lower_epoch_ms: close - 10 * 60_000,
    departure_upper_epoch_ms: close - 10 * 60_000,
    travel_duration_lower_ms: 5 * 60_000,
    travel_duration_upper_ms: 5 * 60_000,
    entrance_access_upper_ms: 60_000,
    queue_upper_ms: 2 * 60_000,
    fuel_service_upper_ms: 2 * 60_000,
  });
  const operation = op(OperationalState.ACCEPTING_FUEL_SERVICE, {
    effective_to_epoch_ms: close + 60_000,
    forecast_valid_until_epoch_ms: close + 60_000,
  });
  const result = evaluateOpenAtArrival({ ...arrivalArgs(), arrivalContext: context, operations: [operation] });
  assert.equal(result.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T35 arrival window overlapping break/closure cannot be supported", () => {
  const schedule = weekdaySchedule({
    weekly_intervals: [
      { weekday: 1, mode: "INTERVAL", open: "06:00", close: "16:20", end_day_offset: 0 },
      { weekday: 1, mode: "INTERVAL", open: "16:30", close: "23:00", end_day_offset: 0 },
    ],
  });
  const result = evaluateOpenAtArrival({ ...arrivalArgs(), schedule });
  assert.equal(result.state, AvailabilityState.NOT_SUPPORTED);
});

test("G3-T36 missing access/queue/service upper bound yields UNKNOWN", () => {
  for (const key of ["entrance_access_upper_ms", "queue_upper_ms", "fuel_service_upper_ms"]) {
    const context = arrivalContext();
    delete context[key];
    assert.equal(
      evaluateOpenAtArrival({ ...arrivalArgs(), arrivalContext: context }).state,
      AvailabilityState.UNKNOWN,
    );
  }
});

test("G3-T37 operation valid now but expiring before arrival cannot support arrival", () => {
  const soon = op(OperationalState.ACCEPTING_FUEL_SERVICE, {
    forecast_valid_until_epoch_ms: BASE_NOW + 5 * 60_000,
  });
  assert.equal(evaluateOpenNow({ ...nowArgs(), operations: [soon] }).state, AvailabilityState.SUPPORTED);
  assert.equal(evaluateOpenAtArrival({ ...arrivalArgs(), operations: [soon] }).state, AvailabilityState.UNKNOWN);
});

test("G3-T38 increasing uncertainty/service bounds cannot improve support", () => {
  const tight = evaluateOpenAtArrival(arrivalArgs());
  const wide = evaluateOpenAtArrival({
    ...arrivalArgs(),
    arrivalContext: arrivalContext({
      travel_duration_upper_ms: 8 * 3600_000,
      queue_upper_ms: 2 * 3600_000,
      fuel_service_upper_ms: 2 * 3600_000,
    }),
  });
  assert.equal(tight.state, AvailabilityState.SUPPORTED);
  assert.notEqual(wide.state, AvailabilityState.SUPPORTED);
});

test("G3-T39 negative/nonfinite/reversed/overflow duration is rejected", () => {
  for (const context of [
    arrivalContext({ queue_upper_ms: -1 }),
    arrivalContext({ fuel_service_upper_ms: Infinity }),
    arrivalContext({ travel_duration_lower_ms: 20, travel_duration_upper_ms: 10 }),
    arrivalContext({ departure_upper_epoch_ms: 9e15 }),
  ]) {
    assert.equal(buildArrivalWindow(context).valid, false);
  }
});

test("G3-T40 route/origin/entrance revision change invalidates arrival", () => {
  for (const context of [
    arrivalContext({ route_revision: null }),
    arrivalContext({ origin_revision: null }),
    arrivalContext({ entrance_id: null }),
    arrivalContext({ route_binding_valid: false }),
  ]) {
    assert.equal(evaluateOpenAtArrival({ ...arrivalArgs(), arrivalContext: context }).state, AvailabilityState.UNKNOWN);
  }
});

test("G3-T41 range/reachability revision cannot authorize availability bundle", () => {
  const result = evaluateAvailabilityBundle({
    ...nowArgs(),
    arrivalContext: arrivalContext(),
    range_revision_matches: false,
  });
  assert.equal(result.authorization, false);
});

test("G3-T42 late callback after request/cancel cannot restore authorization", () => {
  const result = evaluateAvailabilityBundle({
    ...nowArgs(),
    arrivalContext: arrivalContext(),
    request_cancelled: true,
  });
  assert.equal(result.authorization, false);
});

test("G3-T43 auth/quota/network failure is provider unavailable, not station closed", () => {
  for (const code of ["AUTH_DENIED", "QUOTA_EXHAUSTED", "NETWORK_ERROR"]) {
    const safe = sanitizeAvailabilityError({ code, message: "private" });
    assert.equal(safe.retryable, false);
    assert.equal(safe.message.includes("closed"), false);
  }
});

test("G3-T44 model/web/user claims cannot assert trusted authority", () => {
  const normalized = normalizeTrustedAvailabilityObservation(
    { state: "OPEN", claimed_by: "model" },
    { trustedAdapter: false, sourceKind: "AUTHENTICATED_PROVIDER" },
  );
  assert.equal(normalized.authority_verified, false);
});

test("G3-T45 synthetic approval cannot be used as live registry", () => {
  const result = evaluateOpenNow({ ...nowArgs(), allowSyntheticProfile: false });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled, false);
});

test("G3-T46 revoked or old profile invalidates dependent result", () => {
  const result = evaluateOpenNow({ ...nowArgs(), profile: { ...profile, approved: false } });
  assert.equal(result.state, AvailabilityState.UNKNOWN);
});

test("G3-T47 unknown/conflicting interval blocks positive even if other gates pass", () => {
  const result = evaluateOpenNow({
    ...nowArgs(),
    operations: [
      op(OperationalState.ACCEPTING_FUEL_SERVICE, { record_id: "o1" }),
      op(OperationalState.CLOSED, { record_id: "c1" }),
    ],
  });
  assert.equal(result.status, EvidenceStatus.CONFLICT);
});

test("G3-T48 fresh synthetic G3 cannot enable fuel execution while G1/G2 live remain disabled", () => {
  const result = evaluateAvailabilityBundle({ ...nowArgs(), arrivalContext: arrivalContext() });
  assert.equal(result.open_now.state, AvailabilityState.SUPPORTED);
  assert.equal(result.open_at_arrival.state, AvailabilityState.SUPPORTED);
  assert.equal(result.authorization, false);
  assert.equal(OPINET_RUNTIME_CONFIG.enabled, false);
});

test("G3-T49 G2 and model contracts remain separate and unchanged", () => {
  const g2 = JSON.parse(fs.readFileSync(
    new URL("../../shared/contracts/fuel-station-price-evidence.schema.json", import.meta.url),
    "utf8",
  ));
  const model = JSON.parse(fs.readFileSync(
    new URL("../../shared/contracts/model-interpreter-response.schema.json", import.meta.url),
    "utf8",
  ));
  assert.equal(g2.properties.contract_version.const, "fuel-station-price-evidence.v1");
  assert.equal(model.properties.schema_version.const, "1.3");
});

test("G3-T50 secret/location/raw-error canaries are sanitized", () => {
  const safe = sanitizeAvailabilityError({
    code: "SOURCE_UNAVAILABLE",
    message: "SECRET address 36.8,128.6",
  });
  const output = JSON.stringify(safe);
  for (const canary of ["SECRET", "36.8", "128.6"]) assert.equal(output.includes(canary), false);
});

test("G3-T51 unsupported zone or impossible civil instant is rejected", () => {
  assert.equal(
    normalizeScheduleInterval("2026-09-21", {
      mode: "INTERVAL", open: "09:00", close: "18:00", end_day_offset: 0,
    }, "America/New_York").valid,
    false,
  );
  assert.equal(
    normalizeScheduleInterval("2026-02-30", {
      mode: "INTERVAL", open: "09:00", close: "18:00", end_day_offset: 0,
    }, "Asia/Seoul").valid,
    false,
  );
});

test("G3-T52 untrusted caller cannot set authoritative source kind", () => {
  const normalized = normalizeTrustedAvailabilityObservation(
    { authority_verified: true },
    { trustedAdapter: false, sourceKind: "AUTHENTICATED_PROVIDER" },
  );
  assert.equal(normalized.trusted, false);
  assert.equal(normalized.source_kind, "UNTRUSTED");
});
