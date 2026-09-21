export const OPINET_CONTRACT_VERSION = "fuel-station-price-evidence.v1";
export const OPINET_PROVIDER = "OPINET";
export const OPINET_RUNTIME_CONFIG = Object.freeze({
  enabled: false,
  approvedEntitlement: null,
  approvedFreshnessPolicy: null,
  approvedIdentityPolicy: null,
});

export const FuelProduct = Object.freeze({
  REGULAR_GASOLINE: "REGULAR_GASOLINE",
  PREMIUM_GASOLINE: "PREMIUM_GASOLINE",
  DIESEL: "DIESEL",
  AUTOMOTIVE_LPG: "AUTOMOTIVE_LPG",
});

export const PRODUCT_CODE_TO_FUEL = Object.freeze({
  B027: FuelProduct.REGULAR_GASOLINE,
  B034: FuelProduct.PREMIUM_GASOLINE,
  D047: FuelProduct.DIESEL,
  K015: FuelProduct.AUTOMOTIVE_LPG,
});

export const RequestIntent = Object.freeze({
  ORDINARY: "ORDINARY",
  CHEAPEST: "CHEAPEST",
  PRICE_CEILING: "PRICE_CEILING",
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

export const ProviderOutcome = Object.freeze({
  OK: "OK",
  EMPTY: "EMPTY",
  PARTIAL: "PARTIAL",
  UNAVAILABLE: "UNAVAILABLE",
  INVALID: "INVALID",
  QUOTA_BLOCKED: "QUOTA_BLOCKED",
});

const REQUEST_KEYS = new Set([
  "contract_version",
  "request_id",
  "context_generation",
  "requested_product",
  "intent",
  "declared_search_scope",
  "price_ceiling",
]);

const FORBIDDEN_DEVICE_KEYS = new Set([
  "url",
  "certkey",
  "authorization",
  "provider_key",
  "raw_audio",
  "exact_location_history",
  "extra_telemetry",
]);

const SAFE_ERROR_CODES = new Set([
  "AUTH_MISSING",
  "AUTH_DENIED",
  "PROVIDER_ERROR",
  "QUOTA_EXHAUSTED",
  "RATE_LIMITED",
  "TIMEOUT",
  "NETWORK_ERROR",
  "TLS_ERROR",
  "HTTP_5XX",
  "OVERSIZE_RESPONSE",
  "REDIRECT_BLOCKED",
  "INVALID_RESPONSE",
  "BUDGET_UNAVAILABLE",
]);

function plainObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

export function mapOpinetProductCode(code) {
  return PRODUCT_CODE_TO_FUEL[String(code ?? "")] ?? null;
}

export function providerStationSubject(stationId) {
  const id = String(stationId ?? "");
  if (!id || id.length > 128 || /[\u0000-\u001f]/u.test(id)) {
    throw new Error("Invalid Opinet station id.");
  }
  return OPINET_PROVIDER + ":" + id;
}

export function validateSourceRequestContext(value) {
  if (!plainObject(value)) {
    return { valid: false, reasons: ["REQUEST_NOT_OBJECT"] };
  }

  const keys = Object.keys(value);
  const extra = keys.filter((key) => !REQUEST_KEYS.has(key));
  const forbidden = keys.filter((key) => FORBIDDEN_DEVICE_KEYS.has(key));
  const reasons = [];

  if (extra.length > 0) reasons.push("UNEXPECTED_REQUEST_FIELD");
  if (forbidden.length > 0) reasons.push("FORBIDDEN_DEVICE_PROVIDER_FIELD");
  if (value.contract_version !== OPINET_CONTRACT_VERSION) {
    reasons.push("CONTRACT_VERSION_MISMATCH");
  }
  if (
    typeof value.request_id !== "string" ||
    value.request_id.length < 1 ||
    value.request_id.length > 120
  ) {
    reasons.push("REQUEST_ID_INVALID");
  }
  if (!Number.isSafeInteger(value.context_generation) || value.context_generation < 0) {
    reasons.push("CONTEXT_GENERATION_INVALID");
  }
  if (!Object.values(FuelProduct).includes(value.requested_product)) {
    reasons.push("REQUESTED_PRODUCT_INVALID");
  }
  if (!Object.values(RequestIntent).includes(value.intent)) {
    reasons.push("INTENT_INVALID");
  }
  if (!plainObject(value.declared_search_scope)) {
    reasons.push("SEARCH_SCOPE_INVALID");
  }

  if (value.intent === RequestIntent.PRICE_CEILING) {
    const ceiling = value.price_ceiling;
    if (
      !plainObject(ceiling) ||
      parsePositiveDecimal(ceiling.amount_decimal) === null ||
      ceiling.currency !== "KRW" ||
      ceiling.unit !== "LITER"
    ) {
      reasons.push("PRICE_CEILING_INVALID");
    }
  } else if (value.price_ceiling != null) {
    reasons.push("UNEXPECTED_PRICE_CEILING");
  }

  return { valid: reasons.length === 0, reasons };
}

export function parsePositiveDecimal(value, { maxIntegerDigits = 12, maxFractionDigits = 6 } = {}) {
  if (typeof value !== "string") return null;
  const text = value.trim();
  const match = /^(\d+)(?:\.(\d+))?$/.exec(text);
  if (!match) return null;

  const integer = match[1];
  const fraction = match[2] ?? "";
  if (integer.length > maxIntegerDigits || fraction.length > maxFractionDigits) {
    return null;
  }

  const normalizedInteger = integer.replace(/^0+(?=\d)/, "");
  const normalizedFraction = fraction.replace(/0+$/, "");
  const canonical = normalizedFraction
    ? normalizedInteger + "." + normalizedFraction
    : normalizedInteger;

  const numeric = Number(canonical);
  if (!Number.isFinite(numeric) || numeric <= 0) return null;

  return {
    canonical,
    integerDigits: normalizedInteger.length,
    fractionDigits: normalizedFraction.length,
  };
}

function decimalParts(value) {
  const parsed = parsePositiveDecimal(value);
  if (!parsed) return null;
  const [whole, frac = ""] = parsed.canonical.split(".");
  return {
    digits: BigInt(whole + frac),
    scale: frac.length,
  };
}

export function comparePositiveDecimals(left, right) {
  const a = decimalParts(left);
  const b = decimalParts(right);
  if (!a || !b) throw new Error("Comparable positive decimal required.");
  const scale = Math.max(a.scale, b.scale);
  const av = a.digits * (10n ** BigInt(scale - a.scale));
  const bv = b.digits * (10n ** BigInt(scale - b.scale));
  return av === bv ? 0 : av < bv ? -1 : 1;
}

export function normalizeDecodedObservation(decoded, {
  sourceKind = "SYNTHETIC_TEST",
  fetchedAtEpochMs = null,
  entitlementVersion = null,
  adapterVersion = "offline-v1",
} = {}) {
  if (!plainObject(decoded)) {
    return { outcome: ProviderOutcome.INVALID, reasons: ["DECODED_OBSERVATION_NOT_OBJECT"] };
  }

  const stationId = typeof decoded.station_id === "string" ? decoded.station_id : "";
  let subject = null;
  try {
    subject = providerStationSubject(stationId);
  } catch {
    return { outcome: ProviderOutcome.INVALID, reasons: ["STATION_ID_INVALID"] };
  }

  const station = {
    station_id: stationId,
    subject,
    name: typeof decoded.name === "string" ? decoded.name : null,
    lot_address: typeof decoded.lot_address === "string" ? decoded.lot_address : null,
    road_address: typeof decoded.road_address === "string" ? decoded.road_address : null,
    x_raw: typeof decoded.x_raw === "string" ? decoded.x_raw : null,
    y_raw: typeof decoded.y_raw === "string" ? decoded.y_raw : null,
    crs: "OPINET_KATEC_UNQUALIFIED",
    lpg_yn: typeof decoded.lpg_yn === "string" ? decoded.lpg_yn : null,
  };

  const rows = Array.isArray(decoded.product_rows) ? decoded.product_rows : [];
  if (rows.length > 64) {
    return { outcome: ProviderOutcome.INVALID, reasons: ["PRODUCT_ROWS_OVERSIZE"] };
  }

  const productRows = rows.map((row) => {
    const code = String(row?.product_code ?? "");
    const amount = parsePositiveDecimal(String(row?.amount_decimal ?? ""));
    return {
      provider_product_code: code,
      mapped_product: mapOpinetProductCode(code),
      amount_decimal: amount?.canonical ?? null,
      currency: typeof row?.currency === "string" ? row.currency : null,
      unit: typeof row?.unit === "string" ? row.unit : null,
      price_basis: typeof row?.price_basis === "string" ? row.price_basis : null,
      raw_date: typeof row?.raw_date === "string" ? row.raw_date : null,
      raw_time: typeof row?.raw_time === "string" ? row.raw_time : null,
      reasons: [
        ...(mapOpinetProductCode(code) ? [] : ["UNSUPPORTED_PRODUCT_CODE"]),
        ...(amount ? [] : ["PRICE_AMOUNT_INVALID"]),
      ],
    };
  });

  return {
    outcome: ProviderOutcome.OK,
    observation: {
      contract_version: OPINET_CONTRACT_VERSION,
      provider: OPINET_PROVIDER,
      adapter_version: adapterVersion,
      source_kind: sourceKind,
      endpoint_alias: decoded.endpoint_alias ?? "DETAIL_DECODED_FIXTURE",
      station,
      product_rows: productRows,
      fetched_at_epoch_ms: Number.isSafeInteger(fetchedAtEpochMs) ? fetchedAtEpochMs : null,
      entitlement_version: entitlementVersion,
      trusted_source_kind: sourceKind,
    },
    reasons: [],
  };
}

function validDateParts(year, month, day, hour, minute, second) {
  if (
    month < 1 || month > 12 ||
    day < 1 || day > 31 ||
    hour < 0 || hour > 23 ||
    minute < 0 || minute > 59 ||
    second < 0 || second > 59
  ) return false;

  const probe = new Date(Date.UTC(year, month - 1, day, hour, minute, second));
  return (
    probe.getUTCFullYear() === year &&
    probe.getUTCMonth() === month - 1 &&
    probe.getUTCDate() === day &&
    probe.getUTCHours() === hour &&
    probe.getUTCMinutes() === minute &&
    probe.getUTCSeconds() === second
  );
}

export function qualifyProviderSourceTime({ rawDate, rawTime }, policy) {
  if (
    !policy ||
    policy.approved !== true ||
    policy.timezone !== "Asia/Seoul" ||
    policy.semantic !== "PROVIDER_REFERENCE_TIME"
  ) {
    return { status: EvidenceStatus.UNVERIFIED, epochMs: null, reasons: ["SOURCE_TIME_POLICY_UNAPPROVED"] };
  }

  if (!/^\d{8}$/.test(String(rawDate ?? "")) || !/^\d{6}$/.test(String(rawTime ?? ""))) {
    return { status: EvidenceStatus.UNVERIFIED, epochMs: null, reasons: ["SOURCE_TIME_MALFORMED"] };
  }

  const d = String(rawDate);
  const t = String(rawTime);
  const year = Number(d.slice(0, 4));
  const month = Number(d.slice(4, 6));
  const day = Number(d.slice(6, 8));
  const hour = Number(t.slice(0, 2));
  const minute = Number(t.slice(2, 4));
  const second = Number(t.slice(4, 6));

  if (!validDateParts(year, month, day, hour, minute, second)) {
    return { status: EvidenceStatus.UNVERIFIED, epochMs: null, reasons: ["SOURCE_TIME_MALFORMED"] };
  }

  const epochMs = Date.UTC(year, month - 1, day, hour - 9, minute, second);
  return {
    status: EvidenceStatus.VERIFIED,
    epochMs,
    timezone: "Asia/Seoul",
    semantic: policy.semantic,
    reasons: [],
  };
}

export function evaluateFreshness({
  sourceTimeEpochMs,
  fetchedAtEpochMs,
  receivedAtElapsedMs,
  nowEpochMs,
  nowElapsedMs,
  clockSessionId,
  currentClockSessionId,
  identityDeadlineEpochMs = null,
  termsDeadlineEpochMs = null,
}, policy) {
  if (
    !policy ||
    policy.approved !== true ||
    !Number.isFinite(policy.maxSourceAgeMs) ||
    !Number.isFinite(policy.maxRetrievalAgeMs) ||
    !Number.isFinite(policy.maxFutureSkewMs)
  ) {
    return { status: EvidenceStatus.UNVERIFIED, satisfied: null, deadlineEpochMs: null, reasons: ["FRESHNESS_POLICY_UNAPPROVED"] };
  }

  const nums = [sourceTimeEpochMs, fetchedAtEpochMs, receivedAtElapsedMs, nowEpochMs, nowElapsedMs];
  if (nums.some((v) => !Number.isFinite(v))) {
    return { status: EvidenceStatus.UNVERIFIED, satisfied: null, deadlineEpochMs: null, reasons: ["FRESHNESS_TIME_MISSING"] };
  }
  if (!clockSessionId || clockSessionId !== currentClockSessionId) {
    return { status: EvidenceStatus.UNVERIFIED, satisfied: null, deadlineEpochMs: null, reasons: ["CLOCK_SESSION_UNQUALIFIED"] };
  }
  if (nowElapsedMs < receivedAtElapsedMs) {
    return { status: EvidenceStatus.CONFLICT, satisfied: null, deadlineEpochMs: null, reasons: ["ELAPSED_TIME_REVERSED"] };
  }
  if (sourceTimeEpochMs > nowEpochMs + policy.maxFutureSkewMs) {
    return { status: EvidenceStatus.CONFLICT, satisfied: null, deadlineEpochMs: null, reasons: ["SOURCE_TIME_FUTURE"] };
  }

  const deadlines = [
    sourceTimeEpochMs + policy.maxSourceAgeMs,
    fetchedAtEpochMs + policy.maxRetrievalAgeMs,
  ];
  if (Number.isFinite(identityDeadlineEpochMs)) deadlines.push(identityDeadlineEpochMs);
  if (Number.isFinite(termsDeadlineEpochMs)) deadlines.push(termsDeadlineEpochMs);
  const deadlineEpochMs = Math.min(...deadlines);

  const retrievalElapsedAge = nowElapsedMs - receivedAtElapsedMs;
  if (retrievalElapsedAge >= policy.maxRetrievalAgeMs || nowEpochMs >= deadlineEpochMs) {
    return { status: EvidenceStatus.STALE, satisfied: null, deadlineEpochMs, reasons: ["PRICE_STALE"] };
  }

  return { status: EvidenceStatus.VERIFIED, satisfied: true, deadlineEpochMs, reasons: [] };
}

export function assessIdentityEvidence({
  requestedStationId,
  returnedStationId,
  duplicateConflict = false,
  candidateCount = 0,
  addressQualified = false,
  coordinateQualified = false,
  branchCompatible = false,
  entranceResolved = false,
  policy = null,
  allowSyntheticPolicy = false,
}) {
  if (!requestedStationId || !returnedStationId) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["STATION_ID_MISSING"] };
  }
  if (String(requestedStationId) !== String(returnedStationId)) {
    return { state: IdentityState.CONFLICT, status: EvidenceStatus.CONFLICT, reasons: ["STATION_ID_MISMATCH"] };
  }
  if (duplicateConflict) {
    return { state: IdentityState.CONFLICT, status: EvidenceStatus.CONFLICT, reasons: ["DUPLICATE_PROVIDER_DETAIL_CONFLICT"] };
  }
  if (candidateCount > 1) {
    return { state: IdentityState.AMBIGUOUS, status: EvidenceStatus.UNVERIFIED, reasons: ["MULTIPLE_CROSS_PROVIDER_MATCHES"] };
  }
  if (candidateCount < 1) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["NO_CROSS_PROVIDER_MATCH"] };
  }
  if (
    !policy ||
    policy.approved !== true ||
    (policy.origin === "SYNTHETIC_TEST" && !allowSyntheticPolicy)
  ) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: ["IDENTITY_POLICY_UNAPPROVED"] };
  }

  const missing = [];
  if (!addressQualified) missing.push("ADDRESS_IDENTITY_UNQUALIFIED");
  if (!coordinateQualified) missing.push("COORDINATE_IDENTITY_UNQUALIFIED");
  if (!branchCompatible) missing.push("BRANCH_IDENTITY_UNQUALIFIED");
  if (!entranceResolved) missing.push("ENTRANCE_UNRESOLVED");
  if (missing.length > 0) {
    return { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED, reasons: missing };
  }

  return {
    state: IdentityState.MATCHED,
    status: EvidenceStatus.VERIFIED,
    reasons: [],
    identityDeadlineEpochMs: Number.isFinite(policy.validUntilEpochMs) ? policy.validUntilEpochMs : null,
  };
}

export function assessPriceEvidence({
  row,
  requestedProduct,
  identity,
  sourceTime,
  freshness,
  requiredBasis = null,
  sourceKind = "SYNTHETIC_TEST",
  allowSynthetic = false,
}) {
  const reasons = [];

  if (!row || row.mapped_product !== requestedProduct) reasons.push("PRODUCT_MISMATCH_OR_MISSING");
  const amount = row ? parsePositiveDecimal(row.amount_decimal) : null;
  if (!amount) reasons.push("PRICE_AMOUNT_INVALID");
  if (!row?.currency || !row?.unit || !row?.price_basis) reasons.push("PRICE_BASIS_MISSING");
  if (
    requiredBasis &&
    (
      row?.currency !== requiredBasis.currency ||
      row?.unit !== requiredBasis.unit ||
      row?.price_basis !== requiredBasis.price_basis
    )
  ) reasons.push("PRICE_BASIS_INCOMPARABLE");
  if (identity?.state !== IdentityState.MATCHED || identity?.status !== EvidenceStatus.VERIFIED) {
    reasons.push("IDENTITY_NOT_VERIFIED");
  }
  if (sourceTime?.status !== EvidenceStatus.VERIFIED) reasons.push("SOURCE_TIME_NOT_VERIFIED");
  if (freshness?.status === EvidenceStatus.STALE) {
    return { status: EvidenceStatus.STALE, satisfied: null, reasons: ["PRICE_STALE"], amount_decimal: amount?.canonical ?? null };
  }
  if (freshness?.status === EvidenceStatus.CONFLICT) {
    return { status: EvidenceStatus.CONFLICT, satisfied: null, reasons: freshness.reasons, amount_decimal: amount?.canonical ?? null };
  }
  if (freshness?.status !== EvidenceStatus.VERIFIED) reasons.push("FRESHNESS_NOT_VERIFIED");
  if (sourceKind === "SYNTHETIC_TEST" && !allowSynthetic) reasons.push("SYNTHETIC_SOURCE_NOT_LIVE");
  if (sourceKind !== "SYNTHETIC_TEST" && sourceKind !== "AUTHENTICATED_PROVIDER") {
    reasons.push("SOURCE_PROVENANCE_UNTRUSTED");
  }

  if (reasons.length > 0) {
    return { status: EvidenceStatus.UNVERIFIED, satisfied: null, reasons, amount_decimal: amount?.canonical ?? null };
  }

  return {
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    reasons: [],
    amount_decimal: amount.canonical,
  };
}

export function assessOperatingAvailability() {
  return {
    open_now: { status: EvidenceStatus.UNVERIFIED, satisfied: null, reasons: ["NO_AUTHORITATIVE_OPENING_SOURCE"] },
    open_at_arrival: { status: EvidenceStatus.UNVERIFIED, satisfied: null, reasons: ["NO_AUTHORITATIVE_OPENING_SOURCE"] },
  };
}

export function evaluateCoverage({
  intent,
  scopeComplete = false,
  truncated = false,
  failedCount = 0,
  relevantPriceAssessments = [],
  ceiling = null,
}) {
  const verifiedPrices = relevantPriceAssessments.filter(
    (value) => value?.status === EvidenceStatus.VERIFIED && value?.satisfied === true,
  );
  const anyUnknown = relevantPriceAssessments.some(
    (value) => value?.status !== EvidenceStatus.VERIFIED || value?.satisfied !== true,
  );

  if (intent === RequestIntent.ORDINARY) {
    return {
      recommendationBlockedByPrice: false,
      priceClaimAllowed: verifiedPrices.length > 0,
      cheapestClaimAllowed: false,
      ceilingClaim: null,
      reasons: [],
    };
  }

  if (
    truncated ||
    failedCount > 0 ||
    !scopeComplete ||
    relevantPriceAssessments.length === 0 ||
    anyUnknown
  ) {
    return {
      recommendationBlockedByPrice: true,
      priceClaimAllowed: false,
      cheapestClaimAllowed: false,
      ceilingClaim: null,
      reasons: ["PRICE_COVERAGE_INCOMPLETE"],
    };
  }

  if (intent === RequestIntent.CHEAPEST) {
    return {
      recommendationBlockedByPrice: false,
      priceClaimAllowed: true,
      cheapestClaimAllowed: true,
      ceilingClaim: null,
      reasons: [],
    };
  }

  if (intent === RequestIntent.PRICE_CEILING) {
    const ceilingAmount = parsePositiveDecimal(ceiling?.amount_decimal);
    if (!ceilingAmount || ceiling?.currency !== "KRW" || ceiling?.unit !== "LITER") {
      return {
        recommendationBlockedByPrice: true,
        priceClaimAllowed: false,
        cheapestClaimAllowed: false,
        ceilingClaim: null,
        reasons: ["PRICE_CEILING_INVALID"],
      };
    }
    const comparisons = verifiedPrices.map((p) => comparePositiveDecimals(p.amount_decimal, ceilingAmount.canonical));
    return {
      recommendationBlockedByPrice: false,
      priceClaimAllowed: true,
      cheapestClaimAllowed: false,
      ceilingClaim: {
        status: EvidenceStatus.VERIFIED,
        satisfied: comparisons.every((value) => value <= 0),
      },
      reasons: [],
    };
  }

  return {
    recommendationBlockedByPrice: true,
    priceClaimAllowed: false,
    cheapestClaimAllowed: false,
    ceilingClaim: null,
    reasons: ["INTENT_INVALID"],
  };
}

export function selectCheapestQualified(entries) {
  if (!Array.isArray(entries) || entries.length === 0) return null;
  for (const entry of entries) {
    if (
      entry?.price?.status !== EvidenceStatus.VERIFIED ||
      entry?.price?.satisfied !== true ||
      entry?.identity?.state !== IdentityState.MATCHED
    ) {
      return null;
    }
  }
  return [...entries].sort((a, b) => {
    const byPrice = comparePositiveDecimals(a.price.amount_decimal, b.price.amount_decimal);
    if (byPrice !== 0) return byPrice;
    return String(a.stationSubject).localeCompare(String(b.stationSubject));
  })[0];
}

export function reconcilePriceObservation(previous, next) {
  if (!previous) return { state: "ACCEPT", observation: next, reasons: [] };
  if (!next) return { state: "REJECT", observation: previous, reasons: ["NEXT_OBSERVATION_MISSING"] };

  if (
    previous.stationSubject !== next.stationSubject ||
    previous.product !== next.product
  ) {
    return { state: "REJECT", observation: previous, reasons: ["SUBJECT_OR_PRODUCT_CHANGED"] };
  }

  if (next.sourceTimeEpochMs < previous.sourceTimeEpochMs) {
    return { state: "OBSOLETE", observation: previous, reasons: ["OLDER_ASYNC_RESPONSE"] };
  }

  if (
    next.sourceTimeEpochMs === previous.sourceTimeEpochMs &&
    comparePositiveDecimals(next.amount_decimal, previous.amount_decimal) !== 0
  ) {
    return { state: "CONFLICT", observation: null, reasons: ["EQUAL_SOURCE_TIME_AMOUNT_CONFLICT"] };
  }

  return { state: "ACCEPT", observation: next, reasons: [] };
}

export function bindPriceToRouteCandidate({ priceAssessment, identityAssessment }) {
  if (
    priceAssessment?.status !== EvidenceStatus.VERIFIED ||
    priceAssessment?.satisfied !== true ||
    identityAssessment?.state !== IdentityState.MATCHED ||
    identityAssessment?.status !== EvidenceStatus.VERIFIED
  ) {
    return { bound: false, reasons: ["PRICE_OR_IDENTITY_NOT_QUALIFIED"] };
  }
  return { bound: true, reasons: [] };
}

export function sanitizeProviderError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "PROVIDER_ERROR";
  return {
    code,
    message: "Opinet provider unavailable (" + code + ").",
    retryable: false,
  };
}

export class OfflineProviderBudget {
  constructor(limit) {
    if (!Number.isSafeInteger(limit) || limit < 0) throw new Error("Invalid provider budget limit.");
    this.limit = limit;
    this.used = 0;
  }

  reserve() {
    if (this.used >= this.limit) {
      return { reserved: false, used: this.used, remaining: 0 };
    }
    this.used += 1;
    return { reserved: true, used: this.used, remaining: this.limit - this.used };
  }
}

export async function executeFakeProviderAttempt({ budget, transport, request }) {
  const reservation = budget.reserve();
  if (!reservation.reserved) {
    return {
      outcome: ProviderOutcome.QUOTA_BLOCKED,
      error: sanitizeProviderError({ code: "BUDGET_UNAVAILABLE" }),
      reservation,
    };
  }

  try {
    const response = await transport.send(request);
    return {
      outcome: ProviderOutcome.OK,
      response,
      reservation,
    };
  } catch (error) {
    return {
      outcome: ProviderOutcome.UNAVAILABLE,
      error: sanitizeProviderError(error),
      reservation,
    };
  }
}

export function coverageRecord({
  declaredScope,
  receivedCount,
  evaluatedCount,
  failedCount,
  excludedCount,
  missingPriceCount,
  truncated = false,
  completenessKnown = false,
}) {
  const values = [receivedCount, evaluatedCount, failedCount, excludedCount, missingPriceCount];
  if (values.some((v) => !Number.isSafeInteger(v) || v < 0)) {
    throw new Error("Coverage counts must be nonnegative integers.");
  }
  return {
    declared_scope: declaredScope,
    discovery_completeness: completenessKnown ? "KNOWN" : "UNKNOWN",
    received_count: receivedCount,
    evaluated_count: evaluatedCount,
    failed_count: failedCount,
    excluded_count: excludedCount,
    missing_price_count: missingPriceCount,
    truncation_flag: Boolean(truncated),
  };
}
