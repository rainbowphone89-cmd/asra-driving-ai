export const AVAILABILITY_CONTRACT_VERSION = "fuel-station-availability-evidence.v1";

export const LIVE_AVAILABILITY_REGISTRY = Object.freeze({
  enabled: false,
  approvedProfiles: Object.freeze([]),
});

export const AvailabilityState = Object.freeze({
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

export const OperationalState = Object.freeze({
  ACCEPTING_FUEL_SERVICE: "ACCEPTING_FUEL_SERVICE",
  CLOSED: "CLOSED",
  TEMPORARILY_CLOSED: "TEMPORARILY_CLOSED",
  MAINTENANCE: "MAINTENANCE",
  PRODUCT_UNAVAILABLE: "PRODUCT_UNAVAILABLE",
  UNKNOWN: "UNKNOWN",
});

const CLOSURE_STATES = new Set([
  OperationalState.CLOSED,
  OperationalState.TEMPORARILY_CLOSED,
  OperationalState.MAINTENANCE,
  OperationalState.PRODUCT_UNAVAILABLE,
]);

const SAFE_ERROR_CODES = new Set([
  "AUTH_MISSING",
  "AUTH_DENIED",
  "QUOTA_EXHAUSTED",
  "RATE_LIMITED",
  "NETWORK_ERROR",
  "TIMEOUT",
  "HTTP_5XX",
  "INVALID_RESPONSE",
  "SCHEMA_UNSUPPORTED",
  "SOURCE_UNAVAILABLE",
]);

const DAY_MS = 86_400_000;
const SEOUL_OFFSET_MS = 9 * 60 * 60 * 1000;

function isObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function unique(values) {
  return [...new Set(values)];
}

function unknown(status = EvidenceStatus.UNVERIFIED, reasons = [], extra = {}) {
  return {
    state: AvailabilityState.UNKNOWN,
    status,
    satisfied: null,
    reasons: unique(reasons),
    authorization: false,
    ...extra,
  };
}

function supported(extra = {}) {
  return {
    state: AvailabilityState.SUPPORTED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    reasons: [],
    authorization: false,
    ...extra,
  };
}

function notSupported(reasons, extra = {}) {
  return {
    state: AvailabilityState.NOT_SUPPORTED,
    status: EvidenceStatus.VERIFIED,
    satisfied: false,
    reasons: unique(reasons),
    authorization: false,
    ...extra,
  };
}

function conflict(reasons, extra = {}) {
  return unknown(EvidenceStatus.CONFLICT, reasons, extra);
}

function stale(reasons, extra = {}) {
  return unknown(EvidenceStatus.STALE, reasons, extra);
}

function finiteNonnegative(value) {
  return Number.isFinite(value) && value >= 0;
}

function validEpoch(value) {
  return Number.isFinite(value) && Math.abs(value) <= 8.64e15;
}

function parseDate(date) {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(String(date ?? ""));
  if (!match) return null;
  const y = Number(match[1]);
  const m = Number(match[2]);
  const d = Number(match[3]);
  const probe = new Date(Date.UTC(y, m - 1, d));
  if (
    probe.getUTCFullYear() !== y ||
    probe.getUTCMonth() !== m - 1 ||
    probe.getUTCDate() !== d
  ) return null;
  return { y, m, d };
}

function parseHm(value) {
  const match = /^([01]\d|2[0-3]):([0-5]\d)$/.exec(String(value ?? ""));
  if (!match) return null;
  return { h: Number(match[1]), min: Number(match[2]) };
}

export function seoulCivilToEpochMs(date, time = "00:00", dayOffset = 0) {
  const dp = parseDate(date);
  const tp = parseHm(time);
  if (!dp || !tp || !Number.isInteger(dayOffset) || Math.abs(dayOffset) > 2) return null;
  return Date.UTC(dp.y, dp.m - 1, dp.d + dayOffset, tp.h, tp.min) - SEOUL_OFFSET_MS;
}

export function epochMsToSeoulDate(epochMs) {
  if (!validEpoch(epochMs)) return null;
  return new Date(epochMs + SEOUL_OFFSET_MS).toISOString().slice(0, 10);
}

export function isoWeekdayForSeoulDate(date) {
  const midnight = seoulCivilToEpochMs(date, "00:00");
  if (midnight === null) return null;
  const sundayZero = new Date(midnight + SEOUL_OFFSET_MS).getUTCDay();
  return sundayZero === 0 ? 7 : sundayZero;
}

export function normalizeScheduleInterval(date, interval, zoneId) {
  if (zoneId !== "Asia/Seoul") {
    return { valid: false, reasons: ["ZONE_UNSUPPORTED"] };
  }
  if (!parseDate(date) || !isObject(interval)) {
    return { valid: false, reasons: ["SCHEDULE_INTERVAL_INVALID"] };
  }

  if (interval.mode === "ALL_DAY") {
    if (interval.authoritative_all_day !== true) {
      return { valid: false, reasons: ["ALL_DAY_UNQUALIFIED"] };
    }
    return {
      valid: true,
      startEpochMs: seoulCivilToEpochMs(date, "00:00"),
      endEpochMs: seoulCivilToEpochMs(date, "00:00", 1),
      reasons: [],
    };
  }

  if (interval.mode !== "INTERVAL") {
    return { valid: false, reasons: ["SCHEDULE_INTERVAL_MODE_INVALID"] };
  }
  const open = parseHm(interval.open);
  const close = parseHm(interval.close);
  if (!open || !close) {
    return { valid: false, reasons: ["SCHEDULE_CIVIL_TIME_INVALID"] };
  }

  const dayOffset = interval.end_day_offset;
  if (!Number.isInteger(dayOffset) || ![0, 1].includes(dayOffset)) {
    return { valid: false, reasons: ["SCHEDULE_END_DAY_OFFSET_INVALID"] };
  }
  const startEpochMs = seoulCivilToEpochMs(date, interval.open);
  const endEpochMs = seoulCivilToEpochMs(date, interval.close, dayOffset);
  if (startEpochMs === null || endEpochMs === null || endEpochMs <= startEpochMs) {
    return { valid: false, reasons: ["SCHEDULE_INTERVAL_NONPOSITIVE"] };
  }

  return { valid: true, startEpochMs, endEpochMs, reasons: [] };
}

export function validateAvailabilityProfile(profile, { allowSynthetic = false } = {}) {
  if (!isObject(profile) || profile.approved !== true) {
    return { valid: false, reasons: ["AVAILABILITY_PROFILE_UNAPPROVED"] };
  }
  if (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic) {
    return { valid: false, reasons: ["SYNTHETIC_PROFILE_NOT_LIVE"] };
  }
  if (profile.zone_id !== "Asia/Seoul") {
    return { valid: false, reasons: ["ZONE_UNSUPPORTED"] };
  }
  if (
    !finiteNonnegative(profile.max_schedule_age_ms) ||
    !finiteNonnegative(profile.max_operation_age_ms) ||
    !finiteNonnegative(profile.max_clock_uncertainty_ms)
  ) {
    return { valid: false, reasons: ["PROFILE_NUMERIC_POLICY_INVALID"] };
  }
  return { valid: true, reasons: [] };
}

export function validateBinding(binding) {
  if (!isObject(binding)) return { valid: false, reasons: ["BINDING_MISSING"] };
  const reasons = [];
  if (!binding.station_id) reasons.push("STATION_ID_UNQUALIFIED");
  if (!binding.product) reasons.push("PRODUCT_SCOPE_UNQUALIFIED");
  if (!binding.access_mode) reasons.push("ACCESS_SCOPE_UNQUALIFIED");
  if (!binding.entrance_id) reasons.push("ENTRANCE_UNQUALIFIED");
  if (binding.identity_state !== "MATCHED") reasons.push("IDENTITY_NOT_MATCHED");
  if (binding.ambiguous === true) reasons.push("IDENTITY_AMBIGUOUS");
  return { valid: reasons.length === 0, reasons };
}

function scheduleFreshness(schedule, nowEpochMs, profile) {
  if (!validEpoch(schedule?.source_as_of_epoch_ms)) {
    return unknown(EvidenceStatus.UNVERIFIED, ["SCHEDULE_SOURCE_TIME_MISSING"]);
  }
  if (schedule.source_as_of_epoch_ms > nowEpochMs + profile.max_clock_uncertainty_ms) {
    return conflict(["SCHEDULE_SOURCE_TIME_FUTURE"]);
  }
  if (nowEpochMs >= schedule.source_as_of_epoch_ms + profile.max_schedule_age_ms) {
    return stale(["SCHEDULE_STALE"]);
  }
  return supported();
}

function operationFreshness(operation, nowEpochMs, profile) {
  if (!validEpoch(operation?.observed_at_epoch_ms)) {
    return unknown(EvidenceStatus.UNVERIFIED, ["OPERATION_SOURCE_TIME_MISSING"]);
  }
  if (operation.observed_at_epoch_ms > nowEpochMs + profile.max_clock_uncertainty_ms) {
    return conflict(["OPERATION_SOURCE_TIME_FUTURE"]);
  }
  if (nowEpochMs >= operation.observed_at_epoch_ms + profile.max_operation_age_ms) {
    return stale(["OPERATION_STALE"]);
  }
  return supported();
}

function dateIsCovered(schedule, date) {
  return (
    typeof schedule?.effective_from === "string" &&
    typeof schedule?.effective_to === "string" &&
    date >= schedule.effective_from &&
    date <= schedule.effective_to
  );
}

function calendarStatusForDate(schedule, calendar, date) {
  if (!dateIsCovered(schedule, date)) {
    return { known: false, reasons: ["SCHEDULE_EFFECTIVE_RANGE_MISSING"] };
  }
  if (!calendar || calendar.complete !== true || !calendar.covered_from || !calendar.covered_to) {
    return { known: false, reasons: ["HOLIDAY_CALENDAR_INCOMPLETE"] };
  }
  if (date < calendar.covered_from || date > calendar.covered_to) {
    return { known: false, reasons: ["HOLIDAY_CALENDAR_HORIZON_MISSING"] };
  }
  const isHoliday = Array.isArray(calendar.holidays) && calendar.holidays.includes(date);
  if (!isHoliday) return { known: true, isHoliday: false, reasons: [] };

  if (!schedule.holiday_rule) {
    return { known: false, reasons: ["HOLIDAY_RULE_MISSING"] };
  }
  if (!["CLOSED", "SAME_AS_NORMAL", "EXPLICIT"].includes(schedule.holiday_rule)) {
    return { known: false, reasons: ["HOLIDAY_RULE_INVALID"] };
  }
  return { known: true, isHoliday: true, reasons: [] };
}

function intervalsForDate(schedule, calendar, date) {
  const cal = calendarStatusForDate(schedule, calendar, date);
  if (!cal.known) return { known: false, intervals: [], reasons: cal.reasons };

  const exceptions = Array.isArray(schedule.exceptions) ? schedule.exceptions : [];
  const relevant = exceptions.filter((e) => e?.date === date);
  const fullClosure = relevant.some((e) => e.type === "CLOSED_ALL_DAY");
  if (fullClosure) {
    return { known: true, intervals: [], reasons: ["DATE_EXCEPTION_CLOSED"] };
  }

  const replacement = relevant.find((e) => e.type === "REPLACEMENT");
  let templates = null;

  if (replacement) {
    templates = replacement.intervals;
  } else if (cal.isHoliday && schedule.holiday_rule === "CLOSED") {
    templates = [];
  } else if (cal.isHoliday && schedule.holiday_rule === "EXPLICIT") {
    const holiday = Array.isArray(schedule.holiday_intervals)
      ? schedule.holiday_intervals.find((h) => h.date === date)
      : null;
    if (!holiday) return { known: false, intervals: [], reasons: ["HOLIDAY_INTERVAL_MISSING"] };
    templates = holiday.intervals;
  } else {
    const weekday = isoWeekdayForSeoulDate(date);
    templates = Array.isArray(schedule.weekly_intervals)
      ? schedule.weekly_intervals.filter((i) => i.weekday === weekday)
      : [];
  }

  if (!Array.isArray(templates)) {
    return { known: false, intervals: [], reasons: ["SCHEDULE_INTERVALS_MISSING"] };
  }

  const normalized = [];
  for (const interval of templates) {
    const result = normalizeScheduleInterval(date, interval, schedule.zone_id);
    if (!result.valid) return { known: false, intervals: [], reasons: result.reasons };
    normalized.push([result.startEpochMs, result.endEpochMs]);
  }
  return { known: true, intervals: normalized, reasons: [] };
}

function collectScheduleIntervals(schedule, calendar, startEpochMs, endEpochMs) {
  if (!validEpoch(startEpochMs) || !validEpoch(endEpochMs) || endEpochMs < startEpochMs) {
    return { known: false, intervals: [], reasons: ["QUERY_INTERVAL_INVALID"] };
  }

  const startDate = epochMsToSeoulDate(startEpochMs);
  const endDate = epochMsToSeoulDate(endEpochMs);
  if (!startDate || !endDate) return { known: false, intervals: [], reasons: ["QUERY_DATE_INVALID"] };

  const dates = new Set([startDate, endDate]);
  const previousStart = epochMsToSeoulDate(seoulCivilToEpochMs(startDate, "00:00") - 1);
  if (previousStart) dates.add(previousStart);

  let cursor = seoulCivilToEpochMs(startDate, "00:00");
  const endMidnight = seoulCivilToEpochMs(endDate, "00:00");
  while (cursor !== null && endMidnight !== null && cursor <= endMidnight) {
    dates.add(epochMsToSeoulDate(cursor));
    cursor += DAY_MS;
  }

  const intervals = [];
  for (const date of dates) {
    const current = intervalsForDate(schedule, calendar, date);
    if (!current.known) {
      return { known: false, intervals: [], reasons: current.reasons };
    }
    intervals.push(...current.intervals);
  }

  // Closures apply to the actual civil date and clip overnight spillover.
  const closureDates = Array.isArray(schedule.exceptions)
    ? schedule.exceptions.filter((e) => e?.type === "CLOSED_ALL_DAY").map((e) => e.date)
    : [];
  let clipped = intervals;
  for (const date of closureDates) {
    const dayStart = seoulCivilToEpochMs(date, "00:00");
    const dayEnd = seoulCivilToEpochMs(date, "00:00", 1);
    if (dayStart === null || dayEnd === null) continue;
    const next = [];
    for (const [s, e] of clipped) {
      if (e <= dayStart || s >= dayEnd) {
        next.push([s, e]);
      } else {
        if (s < dayStart) next.push([s, dayStart]);
        if (e > dayEnd) next.push([dayEnd, e]);
      }
    }
    clipped = next;
  }

  clipped.sort((a, b) => a[0] - b[0]);
  return { known: true, intervals: clipped, reasons: [] };
}

function intervalWhollyOpen(intervals, lower, upper) {
  return intervals.some(([start, end]) => lower >= start && upper < end);
}

function intervalIntersects(intervals, lower, upper) {
  return intervals.some(([start, end]) => Math.max(start, lower) <= Math.min(end, upper));
}

function validateScope(record, binding) {
  return (
    record?.station_id === binding.station_id &&
    record?.product === binding.product &&
    record?.access_mode === binding.access_mode &&
    record?.service_scope === "FUEL_SERVICE"
  );
}

function overlappingOperations(operations, binding, lower, upper) {
  const relevant = [];
  for (const op of Array.isArray(operations) ? operations : []) {
    if (!validateScope(op, binding)) continue;
    if (!validEpoch(op.effective_from_epoch_ms)) continue;
    const end = validEpoch(op.effective_to_epoch_ms) ? op.effective_to_epoch_ms : Infinity;
    if (Math.max(op.effective_from_epoch_ms, lower) <= Math.min(end, upper)) {
      relevant.push(op);
    }
  }
  return relevant;
}

function operationAssessment({
  operations,
  binding,
  lower,
  upper,
  nowEpochMs,
  profile,
  requireForwardCoverage = false,
}) {
  if (!Array.isArray(operations) || operations.length === 0) {
    return unknown(EvidenceStatus.UNVERIFIED, ["OPERATION_EVIDENCE_MISSING"]);
  }

  const relevant = overlappingOperations(operations, binding, lower, upper);
  const staleReasons = [];
  const conflictReasons = [];
  const current = [];

  for (const op of relevant) {
    const fresh = operationFreshness(op, nowEpochMs, profile);
    if (fresh.status === EvidenceStatus.CONFLICT) {
      conflictReasons.push(...fresh.reasons);
      continue;
    }
    if (fresh.status === EvidenceStatus.STALE) {
      staleReasons.push(...fresh.reasons);
      continue;
    }
    if (fresh.status !== EvidenceStatus.VERIFIED) continue;
    if (op.complete_snapshot !== true || op.sequence_gap === true) {
      return unknown(EvidenceStatus.UNVERIFIED, ["OPERATION_COVERAGE_INCOMPLETE"]);
    }
    if (
      requireForwardCoverage &&
      (!validEpoch(op.forecast_valid_until_epoch_ms) || op.forecast_valid_until_epoch_ms <= upper)
    ) {
      return unknown(EvidenceStatus.UNVERIFIED, ["FORWARD_OPERATION_HORIZON_INSUFFICIENT"]);
    }
    current.push(op);
  }

  if (conflictReasons.length > 0) return conflict(conflictReasons);
  if (current.length === 0) {
    if (staleReasons.length > 0) return stale(staleReasons);
    return unknown(EvidenceStatus.UNVERIFIED, ["OPERATION_EVIDENCE_MISSING"]);
  }

  const closures = current.filter((op) => CLOSURE_STATES.has(op.state));
  const opens = current.filter((op) => op.state === OperationalState.ACCEPTING_FUEL_SERVICE);

  // Explicit authorized reopening can clear a referenced closure only.
  const unclearedClosures = closures.filter((closure) => {
    return !opens.some(
      (open) =>
        open.reopens_record_id === closure.record_id &&
        open.complete_snapshot === true &&
        open.version > closure.version,
    );
  });

  if (unclearedClosures.length > 0 && opens.length > 0) {
    return conflict(["OPERATION_STATE_CONFLICT"]);
  }
  if (unclearedClosures.length > 0) {
    return notSupported(["AUTHORIZED_OPERATIONAL_CLOSURE"]);
  }
  if (opens.length > 0) {
    const coverage = opens.some((open) => {
      const end = validEpoch(open.effective_to_epoch_ms) ? open.effective_to_epoch_ms : Infinity;
      return open.effective_from_epoch_ms <= lower && end >= upper;
    });
    if (!coverage) return unknown(EvidenceStatus.UNVERIFIED, ["OPERATION_WINDOW_NOT_COVERED"]);
    return supported();
  }

  return unknown(EvidenceStatus.UNVERIFIED, ["OPERATION_STATE_UNKNOWN"]);
}

function unresolvedPastClosure(operations, binding, nowEpochMs) {
  const closures = (Array.isArray(operations) ? operations : []).filter(
    (op) =>
      validateScope(op, binding) &&
      CLOSURE_STATES.has(op.state) &&
      validEpoch(op.effective_to_epoch_ms) &&
      op.effective_to_epoch_ms < nowEpochMs,
  );
  if (closures.length === 0) return false;

  return closures.some((closure) => {
    return !(Array.isArray(operations) ? operations : []).some(
      (op) =>
        validateScope(op, binding) &&
        op.state === OperationalState.ACCEPTING_FUEL_SERVICE &&
        op.reopens_record_id === closure.record_id &&
        op.complete_snapshot === true &&
        op.version > closure.version,
    );
  });
}

function validateScheduleSubject(schedule, binding) {
  if (
    schedule?.station_id !== binding.station_id ||
    schedule?.product !== binding.product ||
    schedule?.access_mode !== binding.access_mode ||
    schedule?.service_scope !== "FUEL_SERVICE"
  ) {
    return { valid: false, reasons: ["SCHEDULE_SCOPE_MISMATCH"] };
  }
  if (schedule.zone_id !== "Asia/Seoul") {
    return { valid: false, reasons: ["ZONE_UNSUPPORTED"] };
  }
  return { valid: true, reasons: [] };
}

function scheduleAssessment({
  schedule,
  calendar,
  binding,
  lower,
  upper,
  nowEpochMs,
  profile,
}) {
  if (!schedule) return unknown(EvidenceStatus.UNVERIFIED, ["SCHEDULE_MISSING"]);
  const subject = validateScheduleSubject(schedule, binding);
  if (!subject.valid) return unknown(EvidenceStatus.UNVERIFIED, subject.reasons);

  const fresh = scheduleFreshness(schedule, nowEpochMs, profile);
  if (fresh.status !== EvidenceStatus.VERIFIED) return fresh;

  if (schedule.complete !== true) {
    return unknown(EvidenceStatus.UNVERIFIED, ["SCHEDULE_INCOMPLETE"]);
  }

  const intervals = collectScheduleIntervals(schedule, calendar, lower, upper);
  if (!intervals.known) return unknown(EvidenceStatus.UNVERIFIED, intervals.reasons);

  if (intervalWhollyOpen(intervals.intervals, lower, upper)) {
    return supported({ diagnostic: "SCHEDULE_OPEN", intervals: intervals.intervals });
  }
  if (intervalIntersects(intervals.intervals, lower, upper)) {
    return notSupported(["QUERY_INTERVAL_CROSSES_CLOSING_OR_BREAK"], {
      diagnostic: "SCHEDULE_PARTIAL",
      intervals: intervals.intervals,
    });
  }
  return notSupported(["SCHEDULE_CLOSED"], {
    diagnostic: "SCHEDULE_CLOSED",
    intervals: intervals.intervals,
  });
}

function profileGate(profile, allowSyntheticProfile) {
  if (!LIVE_AVAILABILITY_REGISTRY.enabled && !allowSyntheticProfile) {
    return unknown(EvidenceStatus.UNVERIFIED, ["APPROVED_AVAILABILITY_REGISTRY_EMPTY"]);
  }
  const validated = validateAvailabilityProfile(profile, { allowSynthetic: allowSyntheticProfile });
  if (!validated.valid) return unknown(EvidenceStatus.UNVERIFIED, validated.reasons);
  return supported();
}

export function evaluateOpenNow({
  profile,
  allowSyntheticProfile = false,
  binding,
  schedule,
  calendar,
  operations,
  nowLowerEpochMs,
  nowUpperEpochMs,
  nowEpochMs,
}) {
  const gate = profileGate(profile, allowSyntheticProfile);
  if (gate.status !== EvidenceStatus.VERIFIED) return gate;

  const bound = validateBinding(binding);
  if (!bound.valid) return unknown(EvidenceStatus.UNVERIFIED, bound.reasons);

  if (
    !validEpoch(nowLowerEpochMs) ||
    !validEpoch(nowUpperEpochMs) ||
    !validEpoch(nowEpochMs) ||
    nowUpperEpochMs < nowLowerEpochMs
  ) {
    return unknown(EvidenceStatus.UNVERIFIED, ["NOW_INTERVAL_INVALID"]);
  }

  const scheduleResult = scheduleAssessment({
    schedule,
    calendar,
    binding,
    lower: nowLowerEpochMs,
    upper: nowUpperEpochMs,
    nowEpochMs,
    profile,
  });

  if (
    scheduleResult.state === AvailabilityState.NOT_SUPPORTED &&
    scheduleResult.status === EvidenceStatus.VERIFIED
  ) return scheduleResult;
  if (scheduleResult.status !== EvidenceStatus.VERIFIED) return scheduleResult;

  if (unresolvedPastClosure(operations, binding, nowEpochMs)) {
    return unknown(EvidenceStatus.UNVERIFIED, ["CLOSURE_REOPEN_UNPROVEN"]);
  }

  const operation = operationAssessment({
    operations,
    binding,
    lower: nowLowerEpochMs,
    upper: nowUpperEpochMs,
    nowEpochMs,
    profile,
  });

  if (operation.status !== EvidenceStatus.VERIFIED) return operation;
  if (operation.state === AvailabilityState.NOT_SUPPORTED) return operation;

  return supported({
    basis: "NOW_OPERATIONAL",
    diagnostic: scheduleResult.diagnostic,
  });
}

export function buildArrivalWindow(context) {
  const keys = [
    "departure_lower_epoch_ms",
    "departure_upper_epoch_ms",
    "travel_duration_lower_ms",
    "travel_duration_upper_ms",
    "entrance_access_upper_ms",
    "queue_upper_ms",
    "fuel_service_upper_ms",
  ];
  if (!isObject(context)) return { valid: false, reasons: ["ARRIVAL_CONTEXT_MISSING"] };
  for (const key of keys) {
    if (!finiteNonnegative(context[key])) {
      return { valid: false, reasons: ["ARRIVAL_BOUND_MISSING_OR_INVALID"] };
    }
  }
  if (
    context.departure_upper_epoch_ms < context.departure_lower_epoch_ms ||
    context.travel_duration_upper_ms < context.travel_duration_lower_ms
  ) {
    return { valid: false, reasons: ["ARRIVAL_BOUND_REVERSED"] };
  }

  const values = [
    context.departure_lower_epoch_ms + context.travel_duration_lower_ms,
    context.departure_upper_epoch_ms + context.travel_duration_upper_ms,
  ];
  if (values.some((v) => !validEpoch(v))) {
    return { valid: false, reasons: ["ARRIVAL_INSTANT_OVERFLOW"] };
  }
  const low = values[0];
  const high =
    values[1] +
    context.entrance_access_upper_ms +
    context.queue_upper_ms +
    context.fuel_service_upper_ms;
  if (!validEpoch(high) || high < low) {
    return { valid: false, reasons: ["ARRIVAL_INSTANT_OVERFLOW"] };
  }

  if (
    context.route_binding_valid !== true ||
    !context.route_revision ||
    !context.origin_revision ||
    !context.entrance_id
  ) {
    return { valid: false, reasons: ["ARRIVAL_ROUTE_BINDING_INVALID"] };
  }

  return {
    valid: true,
    arrivalLowEpochMs: low,
    serviceWindowHighEpochMs: high,
    reasons: [],
  };
}

export function evaluateOpenAtArrival({
  profile,
  allowSyntheticProfile = false,
  binding,
  schedule,
  calendar,
  operations,
  arrivalContext,
  nowEpochMs,
}) {
  const gate = profileGate(profile, allowSyntheticProfile);
  if (gate.status !== EvidenceStatus.VERIFIED) return gate;

  const bound = validateBinding(binding);
  if (!bound.valid) return unknown(EvidenceStatus.UNVERIFIED, bound.reasons);

  const window = buildArrivalWindow(arrivalContext);
  if (!window.valid) return unknown(EvidenceStatus.UNVERIFIED, window.reasons);

  const scheduleResult = scheduleAssessment({
    schedule,
    calendar,
    binding,
    lower: window.arrivalLowEpochMs,
    upper: window.serviceWindowHighEpochMs,
    nowEpochMs,
    profile,
  });

  if (
    scheduleResult.state === AvailabilityState.NOT_SUPPORTED &&
    scheduleResult.status === EvidenceStatus.VERIFIED
  ) return scheduleResult;
  if (scheduleResult.status !== EvidenceStatus.VERIFIED) return scheduleResult;

  const operation = operationAssessment({
    operations,
    binding,
    lower: window.arrivalLowEpochMs,
    upper: window.serviceWindowHighEpochMs,
    nowEpochMs,
    profile,
    requireForwardCoverage: true,
  });

  if (operation.status !== EvidenceStatus.VERIFIED) return operation;
  if (operation.state === AvailabilityState.NOT_SUPPORTED) return operation;

  return supported({
    basis: "ARRIVAL_CONDITIONAL",
    window_low_epoch_ms: window.arrivalLowEpochMs,
    window_high_epoch_ms: window.serviceWindowHighEpochMs,
  });
}

export function evaluateAvailabilityBundle(input) {
  return {
    contract_version: AVAILABILITY_CONTRACT_VERSION,
    open_now: evaluateOpenNow(input),
    open_at_arrival: evaluateOpenAtArrival(input),
    authorization: false,
  };
}

export function sanitizeAvailabilityError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "SOURCE_UNAVAILABLE";
  return {
    code,
    message: "Station availability source unavailable (" + code + ").",
    retryable: false,
  };
}

export function normalizeTrustedAvailabilityObservation(raw, {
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
