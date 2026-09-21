import {
  mapOpinetProductCode,
  parsePositiveDecimal,
  comparePositiveDecimals,
} from "./opinet-contract.mjs";

export { parsePositiveDecimal, comparePositiveDecimals };

export const PRICE_QUALIFICATION_CONTRACT_VERSION = "fuel-price-qualification-evidence.v1";

export const LIVE_PRICE_REGISTRY = Object.freeze({
  enabled: false,
  approvedSourceProfiles: Object.freeze([]),
  approvedFreshnessProfiles: Object.freeze([]),
  approvedBasisProfiles: Object.freeze([]),
  approvedCoverageProfiles: Object.freeze([]),
});

export const PriceState = Object.freeze({
  QUALIFIED: "QUALIFIED",
  UNKNOWN: "UNKNOWN",
  STALE: "STALE",
  CONFLICT: "CONFLICT",
});

export const EvidenceStatus = Object.freeze({
  VERIFIED: "VERIFIED",
  UNVERIFIED: "UNVERIFIED",
  STALE: "STALE",
  CONFLICT: "CONFLICT",
});

export const PriceIntent = Object.freeze({
  ORDINARY: "ORDINARY",
  CHEAPEST: "CHEAPEST",
  PRICE_CEILING: "PRICE_CEILING",
  CHEAPEST_AND_CEILING: "CHEAPEST_AND_CEILING",
  PRICE_DETOUR_TRADEOFF: "PRICE_DETOUR_TRADEOFF",
});

const SAFE_ERROR_CODES = new Set([
  "AUTH_MISSING",
  "AUTH_DENIED",
  "QUOTA_EXHAUSTED",
  "RATE_LIMITED",
  "NETWORK_ERROR",
  "TLS_ERROR",
  "TIMEOUT",
  "HTTP_5XX",
  "HTTP_200_ERROR_PAYLOAD",
  "INVALID_RESPONSE",
  "SCHEMA_UNSUPPORTED",
  "SOURCE_UNAVAILABLE",
  "STALE_CONTEXT",
  "CONFLICT",
]);

const REQUIRED_BASIS_FIELDS = [
  "amount_kind",
  "currency",
  "denominator_quantity",
  "denominator_unit",
  "tax_treatment",
  "price_class",
  "payment_method",
  "eligibility_class",
  "discount_settlement",
  "service_mode",
  "quantity_tier",
  "basis_version",
];

const INVALIDATION_EVENTS = new Set([
  "PRICE_OBSERVATION_ACCEPTED",
  "IDENTITY_REVISION_CHANGED",
  "ROUTE_REVISION_CHANGED",
  "ORIGIN_REVISION_CHANGED",
  "HEADING_REVISION_CHANGED",
  "OPTIONS_REVISION_CHANGED",
  "RANGE_REVISION_CHANGED",
  "INPUT_REVISION_CHANGED",
  "PRODUCT_REVISION_CHANGED",
  "BASIS_REVISION_CHANGED",
  "CEILING_REVISION_CHANGED",
  "OBJECTIVE_REVISION_CHANGED",
  "DOMAIN_REVISION_CHANGED",
  "G1_ELIGIBILITY_CHANGED",
  "G3_ELIGIBILITY_CHANGED",
  "CLOCK_SESSION_CHANGED",
  "SOURCE_PROFILE_REVOKED",
  "BASIS_PROFILE_REVOKED",
  "FRESHNESS_PROFILE_REVOKED",
  "RIGHTS_REVOKED",
  "CANCELLED",
  "PROCESS_RESET",
]);

function plainObject(value) {
  return value !== null && typeof value === "object" && !Array.isArray(value);
}

function unique(values) {
  return [...new Set(values)];
}

function unknown(reasons = [], extra = {}) {
  return {
    state: PriceState.UNKNOWN,
    status: EvidenceStatus.UNVERIFIED,
    satisfied: null,
    authorization: false,
    reasons: unique(reasons),
    ...extra,
  };
}

function stale(reasons = [], extra = {}) {
  return {
    state: PriceState.STALE,
    status: EvidenceStatus.STALE,
    satisfied: null,
    authorization: false,
    reasons: unique(reasons),
    ...extra,
  };
}

function conflict(reasons = [], extra = {}) {
  return {
    state: PriceState.CONFLICT,
    status: EvidenceStatus.CONFLICT,
    satisfied: null,
    authorization: false,
    reasons: unique(reasons),
    ...extra,
  };
}

function qualified(extra = {}) {
  return {
    state: PriceState.QUALIFIED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    authorization: false,
    reasons: [],
    ...extra,
  };
}

function finiteNonnegative(value) {
  return Number.isFinite(value) && value >= 0;
}

function validEpoch(value) {
  return Number.isFinite(value) && Math.abs(value) <= 8.64e15;
}

function parseProviderCivil(rawDate, rawTime, offsetMinutes) {
  if (!/^\d{8}$/.test(String(rawDate ?? "")) || !/^\d{6}$/.test(String(rawTime ?? ""))) {
    return null;
  }
  const d = String(rawDate);
  const t = String(rawTime);
  const year = Number(d.slice(0, 4));
  const month = Number(d.slice(4, 6));
  const day = Number(d.slice(6, 8));
  const hour = Number(t.slice(0, 2));
  const minute = Number(t.slice(2, 4));
  const second = Number(t.slice(4, 6));
  const utcProbe = new Date(Date.UTC(year, month - 1, day, hour, minute, second));
  if (
    utcProbe.getUTCFullYear() !== year ||
    utcProbe.getUTCMonth() !== month - 1 ||
    utcProbe.getUTCDate() !== day ||
    utcProbe.getUTCHours() !== hour ||
    utcProbe.getUTCMinutes() !== minute ||
    utcProbe.getUTCSeconds() !== second
  ) return null;
  return Date.UTC(year, month - 1, day, hour, minute, second) - offsetMinutes * 60_000;
}

export function qualifyPriceSourceTime({
  rawDate,
  rawTime,
  precision,
  provenance = "SOURCE_FIELD",
  retrievalTimestampUsed = false,
}, profile, { allowSynthetic = false } = {}) {
  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return unknown(["SOURCE_TIME_PROFILE_UNAPPROVED"]);
  }
  if (retrievalTimestampUsed || provenance !== "SOURCE_FIELD") {
    return unknown(["RETRIEVAL_TIME_NOT_SOURCE_TIME"]);
  }
  if (!["PRICE_OBSERVED", "PRICE_EFFECTIVE", "REPORTED", "PUBLISHED"].includes(profile.semantic)) {
    return unknown(["SOURCE_TIME_SEMANTIC_UNQUALIFIED"]);
  }
  if (!Number.isInteger(profile.offset_minutes)) {
    return unknown(["SOURCE_TIME_ZONE_UNQUALIFIED"]);
  }
  if (!["SECOND", "MINUTE"].includes(precision)) {
    return unknown(["SOURCE_TIME_PRECISION_UNQUALIFIED"]);
  }
  if (!Array.isArray(profile.allowed_precisions) || !profile.allowed_precisions.includes(precision)) {
    return unknown(["SOURCE_TIME_PRECISION_UNAPPROVED"]);
  }

  const base = parseProviderCivil(rawDate, rawTime, profile.offset_minutes);
  if (base === null) return unknown(["SOURCE_TIME_MALFORMED"]);

  let precisionWidthMs = precision === "SECOND" ? 1000 : 60_000;
  let lagUpperMs = 0;
  if (["REPORTED", "PUBLISHED"].includes(profile.semantic)) {
    if (!finiteNonnegative(profile.observation_lag_upper_ms)) {
      return unknown(["UNDERLYING_OBSERVATION_LAG_UNQUALIFIED"]);
    }
    lagUpperMs = profile.observation_lag_upper_ms;
  }

  const sourceLow = base - lagUpperMs;
  const sourceHigh = base + precisionWidthMs - 1;
  return qualified({
    semantic: profile.semantic,
    timezone: profile.timezone ?? null,
    source_interval_low_epoch_ms: sourceLow,
    source_interval_high_epoch_ms: sourceHigh,
    precision,
    source_profile_version: profile.version ?? null,
    source_time_means_new_observation: profile.source_time_means_new_observation === true,
  });
}

export function validatePriceBasis(basis, profile, { allowSynthetic = false } = {}) {
  if (!plainObject(basis)) return unknown(["PRICE_BASIS_MISSING"]);
  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return unknown(["PRICE_BASIS_PROFILE_UNAPPROVED"]);
  }

  const missing = REQUIRED_BASIS_FIELDS.filter((field) => basis[field] == null || basis[field] === "");
  if (missing.length > 0) return unknown(["PRICE_BASIS_DIMENSION_MISSING"]);

  if (
    basis.amount_kind !== "UNIT_PRICE" ||
    basis.currency !== "KRW" ||
    basis.denominator_unit !== "LITER" ||
    String(basis.denominator_quantity) !== "1"
  ) {
    return unknown(["PRICE_BASIS_UNIT_OR_AMOUNT_KIND_UNQUALIFIED"]);
  }

  const comparableKinds = new Set([
    "NORMAL_RETAIL",
    "UNCONDITIONAL_PROMOTION",
    "CONDITIONAL_MEMBER",
    "CONDITIONAL_CARD",
    "CONDITIONAL_COUPON",
    "TAX_EXEMPT",
  ]);
  if (!comparableKinds.has(basis.price_class)) {
    return unknown(["PRICE_CLASS_UNQUALIFIED"]);
  }

  if (
    basis.price_class !== "NORMAL_RETAIL" &&
    profile.allow_conditional !== true
  ) {
    return unknown(["CONDITIONAL_PRICE_NOT_IN_APPROVED_COHORT"]);
  }

  const key = REQUIRED_BASIS_FIELDS.map((field) => field + "=" + String(basis[field])).join("|");
  return qualified({
    basis_key: key,
    basis,
    basis_profile_version: profile.version ?? null,
  });
}

export function compareQualifiedBasis(left, right) {
  if (
    left?.status !== EvidenceStatus.VERIFIED ||
    right?.status !== EvidenceStatus.VERIFIED ||
    !left.basis_key ||
    !right.basis_key
  ) {
    return { comparable: false, reasons: ["PRICE_BASIS_NOT_QUALIFIED"] };
  }
  return left.basis_key === right.basis_key
    ? { comparable: true, reasons: [] }
    : { comparable: false, reasons: ["PRICE_BASIS_INCOMPARABLE"] };
}

export function validateIdentityCertificate(certificate, expected) {
  if (!plainObject(certificate)) return unknown(["G4_CERTIFICATE_MISSING"]);
  const reasons = [];
  if (certificate.contract_version !== "fuel-station-identity-evidence.v1") reasons.push("G4_CONTRACT_VERSION_MISMATCH");
  if (certificate.state !== "MATCHED" || certificate.status !== "VERIFIED") reasons.push("G4_IDENTITY_NOT_MATCHED");
  if (certificate.authorization !== false) reasons.push("G4_AUTHORIZATION_SHAPE_INVALID");
  if (certificate.provider_subject !== expected.provider_subject) reasons.push("G4_SUBJECT_MISMATCH");
  if (certificate.incarnation_revision !== expected.incarnation_revision) reasons.push("G4_INCARNATION_MISMATCH");
  if (certificate.product !== expected.product) reasons.push("G4_PRODUCT_MISMATCH");
  if (certificate.entrance_revision !== expected.entrance_revision) reasons.push("G4_ENTRANCE_REVISION_MISMATCH");
  if (certificate.identity_revision !== expected.identity_revision) reasons.push("G4_IDENTITY_REVISION_MISMATCH");
  if (!Number.isFinite(certificate.deadline_epoch_ms)) reasons.push("G4_DEADLINE_MISSING");
  if (reasons.length > 0) return unknown(reasons);
  return qualified({
    provider_subject: certificate.provider_subject,
    incarnation_revision: certificate.incarnation_revision,
    identity_revision: certificate.identity_revision,
    entrance_revision: certificate.entrance_revision,
    deadline_epoch_ms: certificate.deadline_epoch_ms,
  });
}

export function evaluatePriceFreshness({
  sourceTime,
  retrieval,
  clock,
  identityDeadlineEpochMs,
  basisDeadlineEpochMs,
  authorityDeadlineEpochMs,
}, policy, { allowSynthetic = false } = {}) {
  if (
    !plainObject(policy) ||
    policy.approved !== true ||
    (policy.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) {
    return unknown(["PRICE_FRESHNESS_POLICY_UNAPPROVED"]);
  }
  if (
    !finiteNonnegative(policy.max_source_age_ms) ||
    !finiteNonnegative(policy.max_transport_age_ms) ||
    !finiteNonnegative(policy.max_future_skew_ms)
  ) {
    return unknown(["PRICE_FRESHNESS_NUMERIC_POLICY_UNQUALIFIED"]);
  }
  if (sourceTime?.status !== EvidenceStatus.VERIFIED) return unknown(["SOURCE_TIME_NOT_QUALIFIED"]);
  if (!plainObject(retrieval) || !validEpoch(retrieval.upstream_fetched_at_epoch_ms) || !Number.isFinite(retrieval.received_elapsed_ms)) {
    return unknown(["RETRIEVAL_EVIDENCE_MISSING"]);
  }
  if (
    !plainObject(clock) ||
    !validEpoch(clock.now_low_epoch_ms) ||
    !validEpoch(clock.now_high_epoch_ms) ||
    clock.now_high_epoch_ms < clock.now_low_epoch_ms ||
    !Number.isFinite(clock.now_elapsed_ms) ||
    !clock.clock_session_id ||
    clock.clock_session_id !== retrieval.clock_session_id
  ) {
    return unknown(["CLOCK_MAPPING_UNQUALIFIED"]);
  }
  if (clock.now_elapsed_ms < retrieval.received_elapsed_ms) {
    return conflict(["MONOTONIC_TIME_REVERSED"]);
  }

  let sourceLow = sourceTime.source_interval_low_epoch_ms;
  let sourceHigh = sourceTime.source_interval_high_epoch_ms;
  if (!validEpoch(sourceLow) || !validEpoch(sourceHigh) || sourceHigh < sourceLow) {
    return unknown(["SOURCE_INTERVAL_INVALID"]);
  }

  if (sourceLow > clock.now_high_epoch_ms + policy.max_future_skew_ms) {
    return conflict(["SOURCE_TIME_DEFINITELY_FUTURE"]);
  }

  if (sourceHigh > clock.now_high_epoch_ms) {
    if (sourceLow <= clock.now_high_epoch_ms + policy.max_future_skew_ms) {
      sourceHigh = clock.now_high_epoch_ms;
      if (sourceHigh < sourceLow) sourceLow = sourceHigh;
    } else {
      return conflict(["SOURCE_TIME_DEFINITELY_FUTURE"]);
    }
  }

  const deadlines = [
    sourceLow + policy.max_source_age_ms,
    retrieval.upstream_fetched_at_epoch_ms + policy.max_transport_age_ms,
    identityDeadlineEpochMs,
    basisDeadlineEpochMs,
    authorityDeadlineEpochMs,
    policy.valid_until_epoch_ms,
  ].filter(Number.isFinite);

  if (deadlines.length < 3) {
    return unknown(["PRICE_DEADLINE_DEPENDENCY_MISSING"]);
  }
  const deadline = Math.min(...deadlines);
  const transportAge = clock.now_elapsed_ms - retrieval.received_elapsed_ms;
  if (
    transportAge >= policy.max_transport_age_ms ||
    clock.now_high_epoch_ms >= deadline
  ) {
    return stale(["PRICE_STALE"], {
      deadline_epoch_ms: deadline,
      source_age_upper_ms: clock.now_high_epoch_ms - sourceLow,
    });
  }

  return qualified({
    deadline_epoch_ms: deadline,
    source_age_upper_ms: clock.now_high_epoch_ms - sourceLow,
    source_interval_low_epoch_ms: sourceLow,
    source_interval_high_epoch_ms: sourceHigh,
    freshness_profile_version: policy.version ?? null,
  });
}

export function qualifyPriceObservation({
  observation,
  requestedProduct,
  sourceProfile,
  freshnessProfile,
  basisProfile,
  identityCertificate,
  expectedIdentity,
  retrieval,
  clock,
  authorityDeadlineEpochMs,
  allowSynthetic = false,
}) {
  if (!LIVE_PRICE_REGISTRY.enabled && !allowSynthetic) {
    return unknown(["APPROVED_PRICE_REGISTRY_EMPTY"]);
  }
  if (!plainObject(observation)) return unknown(["PRICE_OBSERVATION_MISSING"]);
  if (observation.source_kind === "SYNTHETIC_TEST" && !allowSynthetic) {
    return unknown(["SYNTHETIC_PRICE_NOT_LIVE"]);
  }
  if (!["SYNTHETIC_TEST", "AUTHENTICATED_PROVIDER"].includes(observation.source_kind)) {
    return unknown(["PRICE_SOURCE_PROVENANCE_UNTRUSTED"]);
  }

  const mapped = mapOpinetProductCode(observation.provider_product_code);
  if (!mapped || mapped !== requestedProduct) return unknown(["PRICE_PRODUCT_MISMATCH_OR_UNSUPPORTED"]);

  const amount = parsePositiveDecimal(observation.amount_decimal);
  if (!amount) return unknown(["PRICE_AMOUNT_INVALID"]);

  const basis = validatePriceBasis(observation.basis, basisProfile, { allowSynthetic });
  if (basis.status !== EvidenceStatus.VERIFIED) return basis;

  const identity = validateIdentityCertificate(identityCertificate, expectedIdentity);
  if (identity.status !== EvidenceStatus.VERIFIED) return identity;

  const sourceTime = qualifyPriceSourceTime(
    observation.source_time,
    sourceProfile,
    { allowSynthetic },
  );
  if (sourceTime.status !== EvidenceStatus.VERIFIED) return sourceTime;

  const freshness = evaluatePriceFreshness({
    sourceTime,
    retrieval,
    clock,
    identityDeadlineEpochMs: identity.deadline_epoch_ms,
    basisDeadlineEpochMs: basisProfile.valid_until_epoch_ms,
    authorityDeadlineEpochMs,
  }, freshnessProfile, { allowSynthetic });

  if (freshness.status === EvidenceStatus.CONFLICT) return freshness;
  if (freshness.status === EvidenceStatus.STALE) return freshness;
  if (freshness.status !== EvidenceStatus.VERIFIED) return freshness;

  return qualified({
    observation_id: observation.observation_id ?? null,
    provider_subject: identity.provider_subject,
    incarnation_revision: identity.incarnation_revision,
    identity_revision: identity.identity_revision,
    entrance_revision: identity.entrance_revision,
    product: mapped,
    amount_decimal: amount.canonical,
    basis_key: basis.basis_key,
    basis: basis.basis,
    source_time: sourceTime,
    source_interval_low_epoch_ms: freshness.source_interval_low_epoch_ms,
    source_interval_high_epoch_ms: freshness.source_interval_high_epoch_ms,
    deadline_epoch_ms: freshness.deadline_epoch_ms,
    source_record_revision: observation.source_record_revision ?? null,
    source_record_id: observation.source_record_id ?? null,
    correction_of_revision: observation.correction_of_revision ?? null,
    correction_authoritative: observation.correction_authoritative === true,
    generation: observation.generation ?? null,
  });
}

export function reconcileQualifiedPrice(previous, next) {
  if (!previous) return { state: "ACCEPT", active: next, invalidate_price_bundle: true, reasons: [] };
  if (!next) return { state: "REJECT", active: previous, invalidate_price_bundle: false, reasons: ["NEXT_PRICE_MISSING"] };

  const streamA = [previous.provider_subject, previous.incarnation_revision, previous.product, previous.basis_key].join("|");
  const streamB = [next.provider_subject, next.incarnation_revision, next.product, next.basis_key].join("|");
  if (streamA !== streamB) return { state: "REJECT", active: previous, invalidate_price_bundle: false, reasons: ["PRICE_STREAM_KEY_CHANGED"] };

  if (
    next.correction_authoritative === true &&
    next.correction_of_revision != null &&
    next.correction_of_revision === previous.source_record_revision
  ) {
    return { state: "ACCEPT_CORRECTION", active: next, invalidate_price_bundle: true, reasons: [] };
  }

  const sameInterval =
    next.source_interval_low_epoch_ms === previous.source_interval_low_epoch_ms &&
    next.source_interval_high_epoch_ms === previous.source_interval_high_epoch_ms;

  if (sameInterval) {
    const cmp = comparePositiveDecimals(next.amount_decimal, previous.amount_decimal);
    if (cmp !== 0) return { state: "CONFLICT", active: null, invalidate_price_bundle: true, reasons: ["SAME_SOURCE_TIME_AMOUNT_CONFLICT"] };
    return { state: "DUPLICATE", active: previous, invalidate_price_bundle: false, reasons: ["SOURCE_AGE_UNCHANGED"] };
  }

  if (next.source_interval_high_epoch_ms < previous.source_interval_low_epoch_ms) {
    return { state: "OBSOLETE", active: previous, invalidate_price_bundle: false, reasons: ["OLDER_SOURCE_OBSERVATION"] };
  }

  const overlaps =
    next.source_interval_low_epoch_ms <= previous.source_interval_high_epoch_ms &&
    previous.source_interval_low_epoch_ms <= next.source_interval_high_epoch_ms;
  if (overlaps) {
    return { state: "CONFLICT", active: null, invalidate_price_bundle: true, reasons: ["OVERLAPPING_SOURCE_INTERVALS_UNORDERED"] };
  }

  if (next.source_interval_low_epoch_ms > previous.source_interval_high_epoch_ms) {
    return { state: "REPLACE", active: next, invalidate_price_bundle: true, reasons: ["NEW_QUALIFIED_OBSERVATION"] };
  }

  return { state: "CONFLICT", active: null, invalidate_price_bundle: true, reasons: ["PRICE_ORDERING_UNRESOLVED"] };
}

export function evaluateCandidateCeiling(price, ceiling) {
  if (price?.status === EvidenceStatus.STALE) return stale(["PRICE_STALE"]);
  if (price?.status === EvidenceStatus.CONFLICT) return conflict(price.reasons ?? ["PRICE_CONFLICT"]);
  if (price?.status !== EvidenceStatus.VERIFIED || price?.satisfied !== true) return unknown(["PRICE_NOT_QUALIFIED"]);
  if (!plainObject(ceiling)) return unknown(["PRICE_CEILING_MISSING"]);

  const amount = parsePositiveDecimal(ceiling.amount_decimal);
  if (!amount) return unknown(["PRICE_CEILING_INVALID"]);
  if (
    ceiling.currency !== "KRW" ||
    ceiling.denominator_unit !== "LITER" ||
    String(ceiling.denominator_quantity) !== "1" ||
    ceiling.product !== price.product ||
    ceiling.basis_key !== price.basis_key ||
    ceiling.comparison !== "LTE"
  ) {
    return unknown(["PRICE_CEILING_SCOPE_AMBIGUOUS_OR_INCOMPARABLE"]);
  }

  const passes = comparePositiveDecimals(price.amount_decimal, amount.canonical) <= 0;
  return {
    state: PriceState.QUALIFIED,
    status: EvidenceStatus.VERIFIED,
    satisfied: passes,
    authorization: false,
    amount_decimal: price.amount_decimal,
    ceiling_amount_decimal: amount.canonical,
    reasons: [],
  };
}

function uniqueStrings(values) {
  if (!Array.isArray(values) || values.some((v) => typeof v !== "string" || !v)) return null;
  const set = new Set(values);
  if (set.size !== values.length) return null;
  return set;
}

export function validateCoverageCertificate(certificate, {
  priceBySubject = new Map(),
  currentDomainHash,
  currentProduct,
  currentBasisKey,
  currentIdentityGeneration,
  currentEligibilityGeneration,
  evaluationEpochMs,
  coherencePolicy,
  allowSynthetic = false,
} = {}) {
  if (!plainObject(certificate)) return unknown(["COVERAGE_CERTIFICATE_MISSING"]);
  if (
    certificate.source_kind === "SYNTHETIC_TEST" &&
    !allowSynthetic
  ) return unknown(["SYNTHETIC_COVERAGE_NOT_LIVE"]);
  if (certificate.authority_verified !== true) return unknown(["COVERAGE_AUTHORITY_UNVERIFIED"]);
  if (certificate.domain_hash !== currentDomainHash) return unknown(["COVERAGE_DOMAIN_REVISION_MISMATCH"]);
  if (certificate.product !== currentProduct) return unknown(["COVERAGE_PRODUCT_MISMATCH"]);
  if (certificate.basis_key !== currentBasisKey) return unknown(["COVERAGE_BASIS_MISMATCH"]);
  if (certificate.identity_generation !== currentIdentityGeneration) return unknown(["COVERAGE_IDENTITY_GENERATION_MISMATCH"]);
  if (certificate.eligibility_generation !== currentEligibilityGeneration) return unknown(["COVERAGE_ELIGIBILITY_GENERATION_MISMATCH"]);
  if (!validEpoch(evaluationEpochMs)) return unknown(["COVERAGE_EVALUATION_TIME_INVALID"]);
  if (
    certificate.discovery_complete !== true ||
    certificate.truncated === true ||
    certificate.failed_count !== 0 ||
    certificate.pending_count !== 0 ||
    certificate.hidden_candidate_count !== 0
  ) return unknown(["COVERAGE_DISCOVERY_INCOMPLETE"]);

  const d = uniqueStrings(certificate.domain_subjects);
  const e = uniqueStrings(certificate.eligible_subjects);
  const x = uniqueStrings(certificate.excluded_subjects);
  const u = uniqueStrings(certificate.unknown_subjects);
  if (!d || !e || !x || !u) return unknown(["COVERAGE_IDS_INVALID_OR_DUPLICATE"]);

  const union = new Set([...e, ...x, ...u]);
  if (union.size !== d.size || [...d].some((id) => !union.has(id))) {
    return unknown(["COVERAGE_PARTITION_MISMATCH"]);
  }
  if ([...e].some((id) => x.has(id) || u.has(id)) || [...x].some((id) => u.has(id))) {
    return unknown(["COVERAGE_PARTITIONS_OVERLAP"]);
  }
  if (
    certificate.domain_count !== d.size ||
    certificate.eligible_count !== e.size ||
    certificate.excluded_count !== x.size ||
    certificate.unknown_count !== u.size
  ) return unknown(["COVERAGE_COUNT_MISMATCH"]);

  const exclusionProofs = certificate.exclusion_proofs ?? {};
  for (const id of x) {
    const proof = exclusionProofs[id];
    if (
      !plainObject(proof) ||
      proof.status !== EvidenceStatus.VERIFIED ||
      proof.satisfied !== true ||
      !Number.isFinite(proof.deadline_epoch_ms) ||
      evaluationEpochMs >= proof.deadline_epoch_ms
    ) return unknown(["COVERAGE_EXCLUSION_UNQUALIFIED"]);
  }

  if (u.size > 0) return unknown(["COVERAGE_ELIGIBILITY_UNKNOWN"]);

  const times = [];
  for (const id of e) {
    const price = priceBySubject.get(id);
    if (
      price?.status !== EvidenceStatus.VERIFIED ||
      price?.satisfied !== true ||
      price.basis_key !== currentBasisKey ||
      price.product !== currentProduct ||
      !Number.isFinite(price.deadline_epoch_ms) ||
      evaluationEpochMs >= price.deadline_epoch_ms
    ) return unknown(["COVERAGE_ELIGIBLE_PRICE_MISSING_OR_UNQUALIFIED"]);
    times.push(price.source_interval_low_epoch_ms);
  }

  if (
    !plainObject(coherencePolicy) ||
    coherencePolicy.approved !== true ||
    (coherencePolicy.origin === "SYNTHETIC_TEST" && !allowSynthetic) ||
    !finiteNonnegative(coherencePolicy.max_source_skew_ms)
  ) return unknown(["COVERAGE_TIME_COHERENCE_POLICY_UNAPPROVED"]);

  if (times.length > 1 && Math.max(...times) - Math.min(...times) > coherencePolicy.max_source_skew_ms) {
    return unknown(["COVERAGE_PRICE_TIME_INCOHERENT"]);
  }

  return qualified({
    coverage_id: certificate.coverage_id ?? null,
    domain_subjects: [...d],
    eligible_subjects: [...e],
    excluded_subjects: [...x],
    unknown_subjects: [],
    empty_eligible_set: e.size === 0,
    complete: true,
  });
}

function metricQualified(entry, field) {
  const metric = entry?.tie_metrics?.[field];
  return plainObject(metric) && metric.status === EvidenceStatus.VERIFIED && metric.satisfied === true && Number.isFinite(metric.value);
}

export function selectScopedCheapest(entries, { tieObjective = "DRIVING_ETA" } = {}) {
  if (!Array.isArray(entries) || entries.length === 0) {
    return { state: "NO_ELIGIBLE_CANDIDATE", winner: null, tied_subjects: [], authorization: false, reasons: [] };
  }
  for (const entry of entries) {
    if (entry?.price?.status !== EvidenceStatus.VERIFIED || entry?.price?.satisfied !== true) {
      return { state: "UNKNOWN", winner: null, tied_subjects: [], authorization: false, reasons: ["PRICE_NOT_QUALIFIED"] };
    }
  }

  let min = entries[0].price.amount_decimal;
  for (const entry of entries.slice(1)) {
    if (comparePositiveDecimals(entry.price.amount_decimal, min) < 0) min = entry.price.amount_decimal;
  }
  let tied = entries.filter((entry) => comparePositiveDecimals(entry.price.amount_decimal, min) === 0);
  if (tied.length === 1) {
    return { state: "SCOPED_MINIMUM", winner: tied[0], tied_subjects: [tied[0].subject], tied_price: min, authorization: false, reasons: [] };
  }

  const objective = tieObjective === "DETOUR" ? "detour_seconds" : "driving_eta_seconds";
  if (tied.some((entry) => !metricQualified(entry, objective))) {
    return { state: "TIEBREAK_UNQUALIFIED", winner: null, tied_subjects: tied.map((x) => x.subject).sort(), tied_price: min, authorization: false, reasons: ["PRIMARY_TIE_METRIC_MISSING"] };
  }
  const minObjective = Math.min(...tied.map((x) => x.tie_metrics[objective].value));
  tied = tied.filter((x) => x.tie_metrics[objective].value === minObjective);
  if (tied.length === 1) {
    return { state: "SCOPED_MINIMUM", winner: tied[0], tied_subjects: [tied[0].subject], tied_price: min, authorization: false, reasons: [] };
  }

  if (tied.some((entry) => !metricQualified(entry, "road_distance_m"))) {
    return { state: "TIEBREAK_UNQUALIFIED", winner: null, tied_subjects: tied.map((x) => x.subject).sort(), tied_price: min, authorization: false, reasons: ["ROAD_DISTANCE_TIE_METRIC_MISSING"] };
  }
  const minDistance = Math.min(...tied.map((x) => x.tie_metrics.road_distance_m.value));
  tied = tied.filter((x) => x.tie_metrics.road_distance_m.value === minDistance);
  if (tied.length === 1) {
    return { state: "SCOPED_MINIMUM", winner: tied[0], tied_subjects: [tied[0].subject], tied_price: min, authorization: false, reasons: [] };
  }

  tied.sort((a, b) => String(a.subject).localeCompare(String(b.subject)));
  return { state: "SCOPED_MINIMUM", winner: tied[0], tied_subjects: tied.map((x) => x.subject), tied_price: min, authorization: false, reasons: ["DETERMINISTIC_SUBJECT_TIE_BREAK"] };
}

export function evaluateOptimization({
  intent,
  coverage,
  priceEntries,
  ceiling = null,
  tieObjective = "DRIVING_ETA",
}) {
  if (intent === PriceIntent.ORDINARY) {
    return {
      state: "ORDINARY_PRICE_OPTIONAL",
      recommendation_ready: false,
      winner: null,
      authorization: false,
      reasons: [],
    };
  }

  if (coverage?.status !== EvidenceStatus.VERIFIED || coverage?.complete !== true) {
    return {
      state: "UNKNOWN",
      recommendation_ready: false,
      winner: null,
      authorization: false,
      reasons: ["COMPLETE_COVERAGE_REQUIRED"],
    };
  }

  let entries = priceEntries;
  const ceilingResults = new Map();

  if ([PriceIntent.PRICE_CEILING, PriceIntent.CHEAPEST_AND_CEILING].includes(intent)) {
    for (const entry of priceEntries) {
      const result = evaluateCandidateCeiling(entry.price, ceiling);
      ceilingResults.set(entry.subject, result);
      if (result.status !== EvidenceStatus.VERIFIED) {
        return {
          state: "UNKNOWN",
          recommendation_ready: false,
          winner: null,
          authorization: false,
          ceiling_results: ceilingResults,
          reasons: ["CEILING_RESULT_UNRESOLVED"],
        };
      }
    }
    entries = priceEntries.filter((entry) => ceilingResults.get(entry.subject).satisfied === true);
    if (entries.length === 0) {
      return {
        state: "NO_QUALIFYING_CANDIDATE",
        recommendation_ready: false,
        winner: null,
        authorization: false,
        ceiling_results: ceilingResults,
        reasons: [],
      };
    }
    if (intent === PriceIntent.PRICE_CEILING) {
      return {
        state: "CEILING_DOMAIN_QUALIFIED",
        recommendation_ready: false,
        winner: null,
        qualifying_subjects: entries.map((x) => x.subject).sort(),
        authorization: false,
        ceiling_results: ceilingResults,
        reasons: [],
      };
    }
  }

  if ([PriceIntent.CHEAPEST, PriceIntent.CHEAPEST_AND_CEILING].includes(intent)) {
    const minimum = selectScopedCheapest(entries, { tieObjective });
    return {
      ...minimum,
      recommendation_ready: false,
      ceiling_results: ceilingResults,
      authorization: false,
    };
  }

  return {
    state: "UNKNOWN",
    recommendation_ready: false,
    winner: null,
    authorization: false,
    reasons: ["INTENT_UNSUPPORTED"],
  };
}

export function evaluatePriceDetourTradeoff(entries, preference = null) {
  const vectors = (Array.isArray(entries) ? entries : []).map((entry) => ({
    subject: entry.subject,
    price: entry.price?.amount_decimal ?? null,
    detour_seconds: entry.tie_metrics?.detour_seconds?.value ?? null,
  }));
  if (!preference) {
    return { state: "PREFERENCE_REQUIRED", vectors, winner: null, authorization: false, reasons: ["NO_ARBITRARY_WEIGHTED_SCORE"] };
  }
  return { state: "PREFERENCE_NOT_IMPLEMENTED_OFFLINE", vectors, winner: null, authorization: false, reasons: ["EXPLICIT_PREFERENCE_CONTRACT_REQUIRED"] };
}

export function invalidatePriceBundle(bundle, event) {
  if (!plainObject(bundle)) return { active: false, consent_valid: false, reasons: ["BUNDLE_MISSING"] };

  if (event === "DUPLICATE_REFETCH") {
    return { ...bundle, source_deadline_unchanged: true, consent_valid: bundle.consent_valid === true, reasons: ["SOURCE_AGE_UNCHANGED"] };
  }
  if (event === "REFRESH_STARTED") {
    return { ...bundle, active: false, consent_valid: false, refresh_pending: true, reasons: ["PRICE_REFRESH_SUSPENDS_PROPOSAL"] };
  }
  if (event === "REFRESH_FAILED" || event === "REFRESH_PARTIAL") {
    return { ...bundle, active: false, consent_valid: false, reasons: ["PRICE_REFRESH_FAILED_NO_OLD_POSITIVE_RESTORE"] };
  }
  if (INVALIDATION_EVENTS.has(event)) {
    return { ...bundle, active: false, consent_valid: false, reasons: ["PRICE_BUNDLE_INVALIDATED"] };
  }
  return { ...bundle, active: false, consent_valid: false, reasons: ["UNKNOWN_INVALIDATION_EVENT"] };
}

export function atomicDispatchCheck({
  requestGenerationMatches,
  inputRevisionMatches,
  identityRevisionMatches,
  routeRevisionMatches,
  priceGenerationMatches,
  coverageGenerationMatches,
  policyGenerationMatches,
  deadlinesFresh,
  consentSnapshotMatches,
}) {
  const checks = [
    requestGenerationMatches,
    inputRevisionMatches,
    identityRevisionMatches,
    routeRevisionMatches,
    priceGenerationMatches,
    coverageGenerationMatches,
    policyGenerationMatches,
    deadlinesFresh,
    consentSnapshotMatches,
  ];
  return {
    allowed: checks.every((v) => v === true),
    authorization: false,
    reasons: checks.every((v) => v === true) ? ["OFFLINE_CORE_NEVER_DISPATCHES"] : ["ATOMIC_DISPATCH_MISMATCH"],
  };
}

export function sanitizePriceError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "SOURCE_UNAVAILABLE";
  return {
    code,
    message: "Fuel price source unavailable (" + code + ").",
    retryable: false,
  };
}

export function normalizeTrustedPriceObservation(raw, {
  trustedAdapter = false,
  sourceKind = "SYNTHETIC_TEST",
}) {
  if (!trustedAdapter) {
    return {
      trusted: false,
      source_kind: "UNTRUSTED",
      authority_verified: false,
      reasons: ["CALLER_CANNOT_ASSERT_PRICE_AUTHORITY"],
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
