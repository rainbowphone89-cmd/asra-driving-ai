import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  OPINET_CONTRACT_VERSION,
  OPINET_RUNTIME_CONFIG,
  FuelProduct,
  RequestIntent,
  IdentityState,
  EvidenceStatus,
  ProviderOutcome,
  mapOpinetProductCode,
  providerStationSubject,
  validateSourceRequestContext,
  parsePositiveDecimal,
  comparePositiveDecimals,
  normalizeDecodedObservation,
  qualifyProviderSourceTime,
  evaluateFreshness,
  assessIdentityEvidence,
  assessPriceEvidence,
  assessOperatingAvailability,
  evaluateCoverage,
  selectCheapestQualified,
  reconcilePriceObservation,
  bindPriceToRouteCandidate,
  sanitizeProviderError,
  OfflineProviderBudget,
  executeFakeProviderAttempt,
  coverageRecord,
} from "../src/providers/opinet-contract.mjs";

const syntheticIdentityPolicy = {
  approved: true,
  origin: "SYNTHETIC_TEST",
  validUntilEpochMs: Date.UTC(2026, 8, 22),
};

const syntheticTimePolicy = {
  approved: true,
  timezone: "Asia/Seoul",
  semantic: "PROVIDER_REFERENCE_TIME",
};

const syntheticFreshnessPolicy = {
  approved: true,
  maxSourceAgeMs: 60 * 60 * 1000,
  maxRetrievalAgeMs: 10 * 60 * 1000,
  maxFutureSkewMs: 30 * 1000,
};

function row({
  code = "B027",
  amount = "1700",
  currency = "KRW",
  unit = "LITER",
  basis = "OPINET_REPORTED_NORMAL_RETAIL",
  rawDate = "20260921",
  rawTime = "160000",
} = {}) {
  return {
    provider_product_code: code,
    mapped_product: mapOpinetProductCode(code),
    amount_decimal: parsePositiveDecimal(amount)?.canonical ?? null,
    currency,
    unit,
    price_basis: basis,
    raw_date: rawDate,
    raw_time: rawTime,
  };
}

function matchedIdentity(overrides = {}) {
  return assessIdentityEvidence({
    requestedStationId: "000A",
    returnedStationId: "000A",
    candidateCount: 1,
    addressQualified: true,
    coordinateQualified: true,
    branchCompatible: true,
    entranceResolved: true,
    policy: syntheticIdentityPolicy,
    allowSyntheticPolicy: true,
    ...overrides,
  });
}

function verifiedTime(rawDate = "20260921", rawTime = "160000") {
  return qualifyProviderSourceTime({ rawDate, rawTime }, syntheticTimePolicy);
}

function fresh(sourceEpochMs, overrides = {}) {
  return evaluateFreshness({
    sourceTimeEpochMs: sourceEpochMs,
    fetchedAtEpochMs: sourceEpochMs + 1_000,
    receivedAtElapsedMs: 10_000,
    nowEpochMs: sourceEpochMs + 2_000,
    nowElapsedMs: 11_000,
    clockSessionId: "boot-a",
    currentClockSessionId: "boot-a",
    identityDeadlineEpochMs: sourceEpochMs + 20_000,
    termsDeadlineEpochMs: sourceEpochMs + 30_000,
    ...overrides,
  }, syntheticFreshnessPolicy);
}

function verifiedPrice(overrides = {}) {
  const source = verifiedTime();
  const identity = matchedIdentity();
  const freshness = fresh(source.epochMs);
  return assessPriceEvidence({
    row: row(),
    requestedProduct: FuelProduct.REGULAR_GASOLINE,
    identity,
    sourceTime: source,
    freshness,
    requiredBasis: {
      currency: "KRW",
      unit: "LITER",
      price_basis: "OPINET_REPORTED_NORMAL_RETAIL",
    },
    sourceKind: "SYNTHETIC_TEST",
    allowSynthetic: true,
    ...overrides,
  });
}

test("G2-T01 selected product mappings are exact", () => {
  assert.equal(mapOpinetProductCode("B027"), FuelProduct.REGULAR_GASOLINE);
  assert.equal(mapOpinetProductCode("B034"), FuelProduct.PREMIUM_GASOLINE);
  assert.equal(mapOpinetProductCode("D047"), FuelProduct.DIESEL);
  assert.equal(mapOpinetProductCode("K015"), FuelProduct.AUTOMOTIVE_LPG);
});

test("G2-T02 unsupported codes are not aliased", () => {
  for (const code of ["C004", "K105", "UNKNOWN"]) {
    assert.equal(mapOpinetProductCode(code), null);
  }
});

test("G2-T03 opaque station ids preserve leading characters", () => {
  assert.equal(providerStationSubject("000A01"), "OPINET:000A01");
});

test("G2-T04 missing id or detail mismatch fails closed", () => {
  assert.throws(() => providerStationSubject(""), /Invalid/);
  const result = assessIdentityEvidence({
    requestedStationId: "A",
    returnedStationId: "B",
    candidateCount: 1,
  });
  assert.equal(result.state, IdentityState.CONFLICT);
});

test("G2-T05 duplicate incompatible provider detail conflicts", () => {
  assert.equal(matchedIdentity({ duplicateConflict: true }).state, IdentityState.CONFLICT);
});

test("G2-T06 same name but unqualified address does not join", () => {
  const result = matchedIdentity({ addressQualified: false });
  assert.equal(result.state, IdentityState.UNMATCHED);
});

test("G2-T07 conflicting coordinates or branch does not join", () => {
  assert.equal(matchedIdentity({ coordinateQualified: false }).state, IdentityState.UNMATCHED);
  assert.equal(matchedIdentity({ branchCompatible: false }).state, IdentityState.UNMATCHED);
});

test("G2-T08 qualified unique synthetic identity can match", () => {
  const result = matchedIdentity();
  assert.equal(result.state, IdentityState.MATCHED);
  assert.equal(result.status, EvidenceStatus.VERIFIED);
});

test("G2-T09 multiple cross-provider candidates stay ambiguous", () => {
  assert.equal(matchedIdentity({ candidateCount: 2 }).state, IdentityState.AMBIGUOUS);
});

test("G2-T10 unqualified CRS geometry cannot join", () => {
  const result = matchedIdentity({ coordinateQualified: false });
  assert.ok(result.reasons.includes("COORDINATE_IDENTITY_UNQUALIFIED"));
});

test("G2-T11 unresolved entrance blocks route binding", () => {
  const result = matchedIdentity({ entranceResolved: false });
  assert.ok(result.reasons.includes("ENTRANCE_UNRESOLVED"));
});

test("G2-T12 positive decimal normalization compares exactly", () => {
  assert.equal(parsePositiveDecimal("01700.5000").canonical, "1700.5");
  assert.equal(comparePositiveDecimals("1700.50", "1700.5"), 0);
  assert.equal(comparePositiveDecimals("1700.49", "1700.5"), -1);
});

test("G2-T13 invalid price amounts are unavailable", () => {
  for (const value of [null, "", "0", "-1", "NaN", "1e309", "99999999999999999999"]) {
    assert.equal(parsePositiveDecimal(value), null);
  }
});

test("G2-T14 missing or unequal price basis is incomparable", () => {
  assert.equal(verifiedPrice({ row: row({ unit: null }) }).status, EvidenceStatus.UNVERIFIED);
  assert.ok(
    verifiedPrice({ row: row({ currency: "USD" }) }).reasons.includes("PRICE_BASIS_INCOMPARABLE"),
  );
});

test("G2-T15 missing product row is not inventory proof", () => {
  const source = verifiedTime();
  const price = assessPriceEvidence({
    row: null,
    requestedProduct: FuelProduct.AUTOMOTIVE_LPG,
    identity: matchedIdentity(),
    sourceTime: source,
    freshness: fresh(source.epochMs),
    sourceKind: "SYNTHETIC_TEST",
    allowSynthetic: true,
  });
  assert.equal(price.status, EvidenceStatus.UNVERIFIED);
});

test("G2-T16 nearby price without source time is not fresh price evidence", () => {
  const price = assessPriceEvidence({
    row: row(),
    requestedProduct: FuelProduct.REGULAR_GASOLINE,
    identity: matchedIdentity(),
    sourceTime: { status: EvidenceStatus.UNVERIFIED },
    freshness: { status: EvidenceStatus.UNVERIFIED },
    sourceKind: "SYNTHETIC_TEST",
    allowSynthetic: true,
  });
  assert.equal(price.status, EvidenceStatus.UNVERIFIED);
});

test("G2-T17 malformed or unqualified source time is unverified", () => {
  assert.equal(
    qualifyProviderSourceTime({ rawDate: "20261340", rawTime: "250000" }, syntheticTimePolicy).status,
    EvidenceStatus.UNVERIFIED,
  );
  assert.equal(
    qualifyProviderSourceTime({ rawDate: "20260921", rawTime: "160000" }, null).status,
    EvidenceStatus.UNVERIFIED,
  );
});

test("G2-T18 approved Seoul mapping crosses UTC date boundary correctly", () => {
  const time = qualifyProviderSourceTime(
    { rawDate: "20260921", rawTime: "003000" },
    syntheticTimePolicy,
  );
  assert.equal(new Date(time.epochMs).toISOString(), "2026-09-20T15:30:00.000Z");
});

test("G2-T19 future source time outside uncertainty conflicts", () => {
  const now = Date.UTC(2026, 8, 21, 7, 0, 0);
  const result = evaluateFreshness({
    sourceTimeEpochMs: now + 60_000,
    fetchedAtEpochMs: now,
    receivedAtElapsedMs: 1000,
    nowEpochMs: now,
    nowElapsedMs: 1100,
    clockSessionId: "a",
    currentClockSessionId: "a",
  }, syntheticFreshnessPolicy);
  assert.equal(result.status, EvidenceStatus.CONFLICT);
});

test("G2-T20 exact earliest deadline is stale and just before remains verified", () => {
  const source = Date.UTC(2026, 8, 21, 7, 0, 0);
  const policy = {
    ...syntheticFreshnessPolicy,
    maxRetrievalAgeMs: 2 * 60 * 60 * 1000,
  };
  const deadline = source + policy.maxSourceAgeMs;
  const base = {
    sourceTimeEpochMs: source,
    fetchedAtEpochMs: source,
    receivedAtElapsedMs: 1000,
    clockSessionId: "a",
    currentClockSessionId: "a",
  };
  assert.equal(
    evaluateFreshness({ ...base, nowEpochMs: deadline - 1, nowElapsedMs: 1001 }, policy).status,
    EvidenceStatus.VERIFIED,
  );
  assert.equal(
    evaluateFreshness({ ...base, nowEpochMs: deadline, nowElapsedMs: 1001 }, policy).status,
    EvidenceStatus.STALE,
  );
});

test("G2-T21 refetch does not reset old source age", () => {
  const source = Date.UTC(2026, 8, 21, 7, 0, 0);
  const result = evaluateFreshness({
    sourceTimeEpochMs: source,
    fetchedAtEpochMs: source + 3_590_000,
    receivedAtElapsedMs: 10_000,
    nowEpochMs: source + 3_600_000,
    nowElapsedMs: 11_000,
    clockSessionId: "a",
    currentClockSessionId: "a",
  }, syntheticFreshnessPolicy);
  assert.equal(result.status, EvidenceStatus.STALE);
});

test("G2-T22 missing policy or clock mapping never means indefinitely fresh", () => {
  const source = Date.UTC(2026, 8, 21, 7, 0, 0);
  assert.equal(
    evaluateFreshness({
      sourceTimeEpochMs: source,
      fetchedAtEpochMs: source,
      receivedAtElapsedMs: 1,
      nowEpochMs: source,
      nowElapsedMs: 2,
      clockSessionId: "a",
      currentClockSessionId: "a",
    }, null).status,
    EvidenceStatus.UNVERIFIED,
  );
  assert.equal(
    evaluateFreshness({
      sourceTimeEpochMs: source,
      fetchedAtEpochMs: source,
      receivedAtElapsedMs: 1,
      nowEpochMs: source,
      nowElapsedMs: 2,
      clockSessionId: "a",
      currentClockSessionId: "b",
    }, syntheticFreshnessPolicy).status,
    EvidenceStatus.UNVERIFIED,
  );
});

test("G2-T23 price evidence never proves operating hours", () => {
  const availability = assessOperatingAvailability();
  assert.equal(availability.open_now.status, EvidenceStatus.UNVERIFIED);
  assert.equal(availability.open_at_arrival.status, EvidenceStatus.UNVERIFIED);
});

test("G2-T24 ordinary request may omit optional price claim without cheapest downgrade", () => {
  const coverage = evaluateCoverage({
    intent: RequestIntent.ORDINARY,
    scopeComplete: false,
    relevantPriceAssessments: [],
  });
  assert.equal(coverage.recommendationBlockedByPrice, false);
  assert.equal(coverage.cheapestClaimAllowed, false);
});

test("G2-T25 cheapest or ceiling request blocks on any relevant unknown price", () => {
  const unknown = { status: EvidenceStatus.UNVERIFIED, satisfied: null };
  for (const intent of [RequestIntent.CHEAPEST, RequestIntent.PRICE_CEILING]) {
    const coverage = evaluateCoverage({
      intent,
      scopeComplete: true,
      relevantPriceAssessments: [verifiedPrice(), unknown],
      ceiling: { amount_decimal: "1800", currency: "KRW", unit: "LITER" },
    });
    assert.equal(coverage.recommendationBlockedByPrice, true);
  }
});

test("G2-T26 truncated or failed coverage blocks complete-domain cheapest", () => {
  for (const values of [
    { truncated: true, failedCount: 0 },
    { truncated: false, failedCount: 1 },
  ]) {
    const coverage = evaluateCoverage({
      intent: RequestIntent.CHEAPEST,
      scopeComplete: true,
      relevantPriceAssessments: [verifiedPrice()],
      ...values,
    });
    assert.equal(coverage.cheapestClaimAllowed, false);
  }
});

test("G2-T27 deterministic tie only for comparable qualified prices", () => {
  const entries = [
    { stationSubject: "OPINET:B", identity: matchedIdentity(), price: verifiedPrice() },
    { stationSubject: "OPINET:A", identity: matchedIdentity(), price: verifiedPrice() },
  ];
  assert.equal(selectCheapestQualified(entries).stationSubject, "OPINET:A");
  assert.equal(
    selectCheapestQualified([
      entries[0],
      { ...entries[1], price: { status: EvidenceStatus.UNVERIFIED, satisfied: null } },
    ]),
    null,
  );
});

test("G2-T28 auth/provider failures are sanitized with no raw text or retry", () => {
  const error = sanitizeProviderError({
    code: "AUTH_DENIED",
    message: "SECRET_CANARY private-address",
  });
  assert.equal(error.code, "AUTH_DENIED");
  assert.equal(error.retryable, false);
  assert.equal(JSON.stringify(error).includes("SECRET_CANARY"), false);
});

test("G2-T29 quota exhaustion blocks without guessed reset", async () => {
  const budget = new OfflineProviderBudget(0);
  const result = await executeFakeProviderAttempt({
    budget,
    request: { id: 1 },
    transport: { send: async () => ({ ok: true }) },
  });
  assert.equal(result.outcome, ProviderOutcome.QUOTA_BLOCKED);
});

test("G2-T30 attempted timeout consumes budget and cannot overspend", async () => {
  const budget = new OfflineProviderBudget(1);
  const transport = {
    async send() {
      const error = new Error("raw timeout SECRET_CANARY");
      error.code = "TIMEOUT";
      throw error;
    },
  };
  const first = await executeFakeProviderAttempt({ budget, transport, request: {} });
  const second = await executeFakeProviderAttempt({ budget, transport, request: {} });
  assert.equal(first.outcome, ProviderOutcome.UNAVAILABLE);
  assert.equal(second.outcome, ProviderOutcome.QUOTA_BLOCKED);
  assert.equal(budget.used, 1);
});

test("G2-T31 network family failures stay bounded and sanitized", () => {
  for (const code of ["NETWORK_ERROR", "TLS_ERROR", "HTTP_5XX", "OVERSIZE_RESPONSE", "REDIRECT_BLOCKED"]) {
    const safe = sanitizeProviderError({ code, message: "CANARY_COORD_128.123" });
    assert.equal(safe.code, code);
    assert.equal(JSON.stringify(safe).includes("128.123"), false);
  }
});

test("G2-T32 empty and partial coverage remain distinct", () => {
  const empty = coverageRecord({
    declaredScope: { radius_m: 1000 },
    receivedCount: 0,
    evaluatedCount: 0,
    failedCount: 0,
    excludedCount: 0,
    missingPriceCount: 0,
    completenessKnown: true,
  });
  const partial = coverageRecord({
    declaredScope: { radius_m: 1000 },
    receivedCount: 3,
    evaluatedCount: 2,
    failedCount: 1,
    excludedCount: 0,
    missingPriceCount: 1,
    completenessKnown: false,
  });
  assert.equal(empty.discovery_completeness, "KNOWN");
  assert.equal(partial.discovery_completeness, "UNKNOWN");
});

test("G2-T33 stale context response cannot restore consent", () => {
  const previous = {
    stationSubject: "OPINET:A",
    product: FuelProduct.REGULAR_GASOLINE,
    sourceTimeEpochMs: 200,
    amount_decimal: "1700",
  };
  const late = { ...previous, sourceTimeEpochMs: 100, amount_decimal: "1600" };
  assert.equal(reconcilePriceObservation(previous, late).state, "OBSOLETE");
});

test("G2-T34 secret/address/coordinate canaries never enter public errors", () => {
  const safe = sanitizeProviderError({
    code: "PROVIDER_ERROR",
    message: "CERTKEY=SECRET address=private coordinate=128.1",
  });
  const output = JSON.stringify(safe);
  for (const canary of ["SECRET", "private", "128.1"]) assert.equal(output.includes(canary), false);
});

test("G2-T35 device supplied URL/certkey/extra telemetry is rejected", () => {
  const result = validateSourceRequestContext({
    contract_version: OPINET_CONTRACT_VERSION,
    request_id: "r1",
    context_generation: 1,
    requested_product: FuelProduct.DIESEL,
    intent: RequestIntent.ORDINARY,
    declared_search_scope: { radius_m: 1000 },
    price_ceiling: null,
    url: "https://evil.invalid",
    certkey: "SECRET",
    extra_telemetry: "raw",
  });
  assert.equal(result.valid, false);
  assert.ok(result.reasons.includes("FORBIDDEN_DEVICE_PROVIDER_FIELD"));
});

test("G2-T36 model-origin flag cannot promote source provenance", () => {
  const result = normalizeDecodedObservation({
    station_id: "0001",
    evidence_origin: "MODEL",
    product_rows: [{ product_code: "B027", amount_decimal: "1700" }],
  }, { sourceKind: "SYNTHETIC_TEST" });
  assert.equal(result.observation.trusted_source_kind, "SYNTHETIC_TEST");
});

test("G2-T37 runtime stays disabled even when synthetic fixtures pass", () => {
  assert.deepEqual(OPINET_RUNTIME_CONFIG, {
    enabled: false,
    approvedEntitlement: null,
    approvedFreshnessPolicy: null,
    approvedIdentityPolicy: null,
  });
});

test("G2-T38 positive synthetic price cannot imply live reachability", () => {
  assert.equal(verifiedPrice().status, EvidenceStatus.VERIFIED);
  assert.equal(OPINET_RUNTIME_CONFIG.enabled, false);
});

test("G2-T39 existing model contract schema remains unchanged and separate", () => {
  const modelSchema = JSON.parse(
    fs.readFileSync(new URL("../../shared/contracts/model-interpreter-response.schema.json", import.meta.url), "utf8"),
  );
  const fuelSchema = JSON.parse(
    fs.readFileSync(new URL("../../shared/contracts/fuel-station-price-evidence.schema.json", import.meta.url), "utf8"),
  );
  assert.equal(modelSchema.properties.schema_version.const, "1.3");
  assert.equal(fuelSchema.properties.contract_version.const, OPINET_CONTRACT_VERSION);
  assert.equal("provider" in modelSchema.properties, false);
});

test("G2-T40 stale or unverified identity cannot bind price to route candidate", () => {
  assert.equal(
    bindPriceToRouteCandidate({
      priceAssessment: verifiedPrice(),
      identityAssessment: { state: IdentityState.UNMATCHED, status: EvidenceStatus.UNVERIFIED },
    }).bound,
    false,
  );
});

test("G2-T41 equal source time conflicting amount conflicts; older async is obsolete", () => {
  const previous = {
    stationSubject: "OPINET:A",
    product: FuelProduct.REGULAR_GASOLINE,
    sourceTimeEpochMs: 100,
    amount_decimal: "1700",
  };
  assert.equal(
    reconcilePriceObservation(previous, { ...previous, amount_decimal: "1699" }).state,
    "CONFLICT",
  );
  assert.equal(
    reconcilePriceObservation(previous, { ...previous, sourceTimeEpochMs: 99 }).state,
    "OBSOLETE",
  );
});

test("G2-T42 offline suite has no live transport or provider secrets", () => {
  assert.equal(OPINET_RUNTIME_CONFIG.enabled, false);
  assert.equal(process.env.OPINET_CERTKEY, undefined);
  const source = fs.readFileSync(
    new URL("../src/providers/opinet-contract.mjs", import.meta.url),
    "utf8",
  );
  assert.equal(source.includes("fetch("), false);
  assert.equal(source.includes("https://www.opinet.co.kr"), false);
});
