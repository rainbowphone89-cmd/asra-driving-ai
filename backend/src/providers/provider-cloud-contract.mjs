export const PROVIDER_CLOUD_CONTRACT_VERSION = "fuel-provider-cloud-evidence.v1";

export const LIVE_CLOUD_REGISTRY = Object.freeze({
  enabled: false,
  approvedProfiles: Object.freeze([]),
});

export const CloudDecision = Object.freeze({
  ADMITTED_OFFLINE: "ADMITTED_OFFLINE",
  BLOCKED: "BLOCKED",
  UNKNOWN: "UNKNOWN",
  DISABLED: "DISABLED",
});

export const CostStatus = Object.freeze({
  KNOWN: "KNOWN",
  ESTIMATED_WITH_APPROVED_BOUND: "ESTIMATED_WITH_APPROVED_BOUND",
  UNKNOWN: "UNKNOWN",
  PARTIAL: "PARTIAL",
  PENDING_RECONCILIATION: "PENDING_RECONCILIATION",
});

export const AttemptState = Object.freeze({
  PLANNED: "PLANNED",
  RESERVED: "RESERVED",
  DISPATCH_COMMITTED: "DISPATCH_COMMITTED",
  SETTLED_KNOWN: "SETTLED_KNOWN",
  SETTLED_UNCERTAIN: "SETTLED_UNCERTAIN",
  RELEASED: "RELEASED",
});

export const ProviderOperation = Object.freeze({
  OPINET_NEARBY: "OPINET_NEARBY",
  OPINET_DETAIL: "OPINET_DETAIL",
  KAKAO_FUEL_SEARCH: "KAKAO_FUEL_SEARCH",
  IDENTITY_RESOLUTION: "IDENTITY_RESOLUTION",
  OPERATING_STATUS: "OPERATING_STATUS",
  ROUTE_OBSERVATION: "ROUTE_OBSERVATION",
  CANCEL_STATUS: "CANCEL_STATUS",
});

const COMMON_KEYS = new Set([
  "schema_version",
  "operation",
  "nonce",
  "context_generation",
  "purpose",
]);

const OPERATION_KEYS = Object.freeze({
  OPINET_NEARBY: new Set([
    "point",
    "accuracy_m",
    "sample_age_ms",
    "origin_revision",
    "product",
    "search_radius_m",
    "search_scope",
  ]),
  OPINET_DETAIL: new Set([
    "station_handles",
    "product",
  ]),
  KAKAO_FUEL_SEARCH: new Set([
    "point",
    "accuracy_m",
    "sample_age_ms",
    "origin_revision",
    "product",
    "search_radius_m",
    "search_scope",
    "query_enum",
  ]),
  IDENTITY_RESOLUTION: new Set([
    "candidate_address",
    "crs_tuple",
    "station_handle",
  ]),
  OPERATING_STATUS: new Set([
    "station_handle",
    "product",
    "date_from",
    "date_to",
  ]),
  ROUTE_OBSERVATION: new Set([
    "origin",
    "heading",
    "origin_sample_age_ms",
    "station_ingress",
    "station_egress",
    "destination",
    "remaining_stops",
    "route_options",
    "pair_revision",
    "request_generation",
  ]),
  CANCEL_STATUS: new Set([
    "request_handle",
    "request_generation",
  ]),
});

const REQUIRED_KEYS = Object.freeze({
  OPINET_NEARBY: ["point","accuracy_m","sample_age_ms","origin_revision","product","search_radius_m","search_scope"],
  OPINET_DETAIL: ["station_handles","product"],
  KAKAO_FUEL_SEARCH: ["point","accuracy_m","sample_age_ms","origin_revision","product","search_radius_m","search_scope","query_enum"],
  IDENTITY_RESOLUTION: ["candidate_address","crs_tuple","station_handle"],
  OPERATING_STATUS: ["station_handle","product","date_from","date_to"],
  ROUTE_OBSERVATION: ["origin","heading","origin_sample_age_ms","station_ingress","station_egress","destination","remaining_stops","route_options","pair_revision","request_generation"],
  CANCEL_STATUS: ["request_handle","request_generation"],
});

const FORBIDDEN_KEYS = new Set([
  "transcript",
  "raw_audio",
  "range",
  "range_input",
  "knsdk_state",
  "full_sdk_object",
  "travelled_trace",
  "travelled_path",
  "route_path",
  "provider_url",
  "url",
  "host",
  "headers",
  "authorization",
  "api_key",
  "certkey",
  "secret",
  "secret_arn",
  "provider_secret",
  "model_payload",
  "provider_payload",
  "source_authority",
  "quota_override",
  "cost_override",
  "entitlement_override",
]);

const DIAGNOSTIC_KEYS = new Set([
  "event",
  "operation",
  "environment",
  "logical_request_id",
  "session_alias",
  "policy_epoch",
  "adapter_epoch",
  "reason",
  "status",
  "attempt_index",
  "reserved_units",
  "attempted_units",
  "settled_units",
  "cache_outcome",
  "latency_ms",
  "response_bytes",
  "cost_status",
  "endpoint_alias",
]);

const LOW_CARDINAL_METRIC_KEYS = new Set([
  "provider",
  "operation",
  "environment",
  "status",
  "reason",
  "cost_status",
  "cache_outcome",
]);

const SAFE_ERROR_CODES = new Set([
  "PROVIDER_DISABLED",
  "AUTH_REQUIRED",
  "REPLAY_REJECTED",
  "REQUEST_MISMATCH",
  "PURPOSE_DENIED",
  "RIGHTS_UNKNOWN",
  "ENTITLEMENT_UNKNOWN",
  "INPUT_LIMIT",
  "FANOUT_LIMIT",
  "QUOTA_UNAVAILABLE",
  "QUOTA_EXHAUSTED",
  "ATTEMPT_UNCERTAIN",
  "CIRCUIT_OPEN",
  "PROVIDER_TIMEOUT",
  "PROVIDER_SCHEMA",
  "CACHE_EXPIRED",
  "EVIDENCE_STALE",
  "COST_UNKNOWN",
  "CONTEXT_CHANGED",
  "RESULT_EXPIRED",
  "SOURCE_UNAVAILABLE",
  "NETWORK_ERROR",
  "AUTH_DENIED",
  "RATE_LIMITED",
]);

function plainObject(v) {
  return v !== null && typeof v === "object" && !Array.isArray(v);
}

function uniq(v) {
  return [...new Set(v)];
}

function block(reasons, extra = {}) {
  return {
    decision: CloudDecision.BLOCKED,
    dispatch_allowed: false,
    execution_authorized: false,
    reasons: uniq(reasons),
    ...extra,
  };
}

function admitted(extra = {}) {
  return {
    decision: CloudDecision.ADMITTED_OFFLINE,
    dispatch_allowed: false,
    execution_authorized: false,
    reasons: [],
    ...extra,
  };
}

function unknown(reasons, extra = {}) {
  return {
    decision: CloudDecision.UNKNOWN,
    dispatch_allowed: false,
    execution_authorized: false,
    reasons: uniq(reasons),
    ...extra,
  };
}

function jsonByteLength(value) {
  return Buffer.byteLength(JSON.stringify(value), "utf8");
}

function maxDepth(value, depth = 0) {
  if (value === null || typeof value !== "object") return depth;
  const next = depth + 1;
  if (Array.isArray(value)) {
    return value.reduce((m, v) => Math.max(m, maxDepth(v, next)), next);
  }
  return Object.values(value).reduce((m, v) => Math.max(m, maxDepth(v, next)), next);
}

function inspectBounds(value, profile, state = { arrays: 0, strings: 0 }) {
  if (typeof value === "string") {
    if (value.length > profile.max_string_chars) state.strings += 1;
    return state;
  }
  if (Array.isArray(value)) {
    if (value.length > profile.max_array_items) state.arrays += 1;
    for (const item of value) inspectBounds(item, profile, state);
    return state;
  }
  if (plainObject(value)) {
    for (const item of Object.values(value)) inspectBounds(item, profile, state);
  }
  return state;
}

function scanForbidden(value, path = "$", hits = []) {
  if (Array.isArray(value)) {
    value.forEach((v, i) => scanForbidden(v, path + "[" + i + "]", hits));
    return hits;
  }
  if (!plainObject(value)) return hits;
  for (const [key, val] of Object.entries(value)) {
    if (FORBIDDEN_KEYS.has(key)) hits.push(path + "." + key);
    scanForbidden(val, path + "." + key, hits);
  }
  return hits;
}

function commonEnvelopeValid(envelope) {
  return (
    envelope.schema_version === PROVIDER_CLOUD_CONTRACT_VERSION &&
    typeof envelope.nonce === "string" &&
    envelope.nonce.length > 0 &&
    Number.isSafeInteger(envelope.context_generation) &&
    envelope.context_generation >= 0 &&
    typeof envelope.purpose === "string" &&
    envelope.purpose.length > 0
  );
}

function allowedKeysForOperation(operation) {
  const op = OPERATION_KEYS[operation];
  if (!op) return null;
  return new Set([...COMMON_KEYS, ...op]);
}

export function projectProviderRequest(envelope, profile, { allowSynthetic = false } = {}) {
  if (!plainObject(envelope)) return block(["REQUEST_NOT_OBJECT"]);
  if (!Object.values(ProviderOperation).includes(envelope.operation)) return block(["OPERATION_UNKNOWN"]);
  if (!commonEnvelopeValid(envelope)) return block(["COMMON_ENVELOPE_INVALID"]);
  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["REQUEST_PROFILE_UNAPPROVED"]);
  if (
    !Number.isSafeInteger(profile.max_body_bytes) ||
    !Number.isSafeInteger(profile.max_depth) ||
    !Number.isSafeInteger(profile.max_array_items) ||
    !Number.isSafeInteger(profile.max_string_chars) ||
    !Number.isSafeInteger(profile.max_fanout)
  ) return unknown(["REQUEST_LIMIT_POLICY_UNCONFIGURED"]);

  if (envelope.compressed === true) return block(["COMPRESSED_BODY_REJECTED"]);
  if (jsonByteLength(envelope) > profile.max_body_bytes) return block(["INPUT_LIMIT"]);
  if (maxDepth(envelope) > profile.max_depth) return block(["INPUT_LIMIT"]);

  const bounded = inspectBounds(envelope, profile);
  if (bounded.arrays > 0 || bounded.strings > 0) return block(["INPUT_LIMIT"]);

  const forbidden = scanForbidden(envelope);
  if (forbidden.length > 0) return block(["FORBIDDEN_FIELD"]);

  const allowed = allowedKeysForOperation(envelope.operation);
  const unexpected = Object.keys(envelope).filter((k) => !allowed.has(k));
  if (unexpected.length > 0) return block(["UNEXPECTED_FIELD"]);

  const required = REQUIRED_KEYS[envelope.operation];
  if (required.some((k) => envelope[k] == null)) return block(["REQUIRED_FIELD_MISSING"]);

  if (Array.isArray(envelope.station_handles) && envelope.station_handles.length > profile.max_fanout) {
    return block(["FANOUT_LIMIT"]);
  }
  if (Array.isArray(envelope.remaining_stops) && envelope.remaining_stops.length > profile.max_fanout) {
    return block(["FANOUT_LIMIT"]);
  }

  const providerPayload = {};
  switch (envelope.operation) {
    case ProviderOperation.OPINET_NEARBY:
      Object.assign(providerPayload, {
        point: envelope.point,
        product: envelope.product,
        search_radius_m: envelope.search_radius_m,
        search_scope: envelope.search_scope,
      });
      break;
    case ProviderOperation.OPINET_DETAIL:
      Object.assign(providerPayload, {
        station_handles: envelope.station_handles,
        product: envelope.product,
      });
      break;
    case ProviderOperation.KAKAO_FUEL_SEARCH:
      Object.assign(providerPayload, {
        point: envelope.point,
        product: envelope.product,
        search_radius_m: envelope.search_radius_m,
        search_scope: envelope.search_scope,
        query_enum: envelope.query_enum,
      });
      break;
    case ProviderOperation.IDENTITY_RESOLUTION:
      Object.assign(providerPayload, {
        candidate_address: envelope.candidate_address,
        crs_tuple: envelope.crs_tuple,
        station_handle: envelope.station_handle,
      });
      break;
    case ProviderOperation.OPERATING_STATUS:
      Object.assign(providerPayload, {
        station_handle: envelope.station_handle,
        product: envelope.product,
        date_from: envelope.date_from,
        date_to: envelope.date_to,
      });
      break;
    case ProviderOperation.ROUTE_OBSERVATION:
      Object.assign(providerPayload, {
        origin: envelope.origin,
        heading: envelope.heading,
        station_ingress: envelope.station_ingress,
        station_egress: envelope.station_egress,
        destination: envelope.destination,
        remaining_stops: envelope.remaining_stops,
        route_options: envelope.route_options,
        pair_revision: envelope.pair_revision,
      });
      break;
    case ProviderOperation.CANCEL_STATUS:
      Object.assign(providerPayload, {
        request_handle: envelope.request_handle,
        request_generation: envelope.request_generation,
      });
      break;
  }

  return admitted({
    operation: envelope.operation,
    provider_payload: providerPayload,
    purpose: envelope.purpose,
    context_generation: envelope.context_generation,
    nonce: envelope.nonce,
  });
}

export function validateInterpreterEnvelope(envelope) {
  if (!plainObject(envelope)) return block(["MODEL_ENVELOPE_INVALID"]);
  const forbidden = scanForbidden(envelope);
  const explicit = ["point","origin","destination","route","evidence","station","provider_response","range_input","knsdk_state"];
  const hits = [...forbidden, ...explicit.filter((k) => Object.prototype.hasOwnProperty.call(envelope, k))];
  if (hits.length > 0) return block(["MODEL_DATA_PLANE_VIOLATION"]);
  if (typeof envelope.transcript !== "string") return block(["MODEL_TRANSCRIPT_MISSING"]);
  return admitted({ model_payload: { transcript: envelope.transcript } });
}

export function validateProviderTarget(target, approved) {
  if (!plainObject(target) || !plainObject(approved)) return block(["PROVIDER_TARGET_UNAPPROVED"]);
  if (target.scheme !== "https") return block(["PLAINTEXT_OR_SCHEME_REJECTED"]);
  if (target.redirect === true) return block(["REDIRECT_REJECTED"]);
  if (target.host !== approved.host) return block(["HOST_NOT_ALLOWLISTED"]);
  if (target.port != null && target.port !== 443) return block(["PORT_NOT_ALLOWLISTED"]);
  if (target.userinfo || target.fragment) return block(["URL_COMPONENT_REJECTED"]);
  if (["PRIVATE","LOOPBACK","LINK_LOCAL"].includes(target.ip_class)) return block(["PRIVATE_TARGET_REJECTED"]);
  return admitted({ endpoint_alias: approved.endpoint_alias });
}

export function validateAuthProof(proof, expected, nowEpochMs) {
  if (!plainObject(proof) || !plainObject(expected)) return block(["AUTH_REQUIRED"]);
  if (proof.token_type === "STATIC_DEV") return block(["AUTH_REQUIRED"]);
  if (proof.verified !== true) return block(["AUTH_REQUIRED"]);
  if (
    proof.issuer !== expected.issuer ||
    proof.audience !== expected.audience ||
    proof.scope !== expected.scope ||
    proof.principal !== expected.principal ||
    proof.session !== expected.session
  ) return block(["AUTH_REQUIRED"]);
  if (!Number.isFinite(proof.expires_at_epoch_ms) || nowEpochMs >= proof.expires_at_epoch_ms) return block(["AUTH_REQUIRED"]);
  return admitted({ principal: proof.principal, session: proof.session });
}

export function validateBoundProof(proof, expected) {
  if (!plainObject(proof) || proof.verified !== true) return block(["REPLAY_REJECTED"]);
  const keys = ["method","path","body_commitment","nonce","context_generation","principal","session"];
  if (keys.some((k) => proof[k] !== expected[k])) return block(["REQUEST_MISMATCH"]);
  return admitted();
}

export function validateKeyedCommitment(record) {
  if (!plainObject(record)) return block(["REPLAY_REJECTED"]);
  if (record.keyed !== true || typeof record.commitment !== "string" || !record.commitment) return block(["REPLAY_REJECTED"]);
  if (record.plain_coordinate_digest === record.commitment) return block(["REPLAY_REJECTED"]);
  if ("coordinates" in record || "point" in record || "route" in record) return block(["REPLAY_REJECTED"]);
  return admitted();
}

export class FakeReplayStore {
  constructor({ available = true } = {}) {
    this.available = available;
    this.records = new Map();
  }

  begin({ principal, session, nonce, body_commitment, context_generation, method, path }) {
    if (!this.available) return block(["REPLAY_STORE_UNAVAILABLE"]);
    const key = principal + "|" + nonce;
    const existing = this.records.get(key);
    const next = { principal, session, nonce, body_commitment, context_generation, method, path, status: "PENDING" };
    if (!existing) {
      this.records.set(key, next);
      return admitted({ replay_state: "NEW", new_reservation_allowed: true });
    }
    const sameBody = existing.body_commitment === body_commitment && existing.method === method && existing.path === path;
    if (!sameBody) return block(["REQUEST_MISMATCH"]);
    if (existing.session !== session || existing.context_generation !== context_generation) return block(["REPLAY_REJECTED"]);
    return admitted({ replay_state: "DUPLICATE", new_reservation_allowed: false, status_only: true });
  }

  complete(principal, nonce, status = "COMPLETED") {
    const key = principal + "|" + nonce;
    const existing = this.records.get(key);
    if (existing) existing.status = status;
  }

  exportDurable() {
    return [...this.records.values()].map(({ body_commitment, ...rest }) => ({
      ...rest,
      body_commitment,
    }));
  }
}

export function evaluatePurposeConsent(profile, purpose) {
  if (!plainObject(profile) || profile.approved !== true) return block(["PURPOSE_DENIED"]);
  if (profile.user_decision !== "ALLOW") return block(["PURPOSE_DENIED"]);
  if (!Array.isArray(profile.allowed_purposes) || !profile.allowed_purposes.includes(purpose)) return block(["PURPOSE_DENIED"]);
  return admitted({ purpose_profile_version: profile.version ?? null });
}

export function evaluateRights(profile, action, { allowSynthetic = false } = {}) {
  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    profile.authority_verified !== true ||
    profile.revoked === true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["RIGHTS_UNKNOWN"]);
  const value = profile.permissions?.[action];
  if (value !== "ALLOWED") return value === "DENIED" ? block(["RIGHTS_DENIED"]) : unknown(["RIGHTS_UNKNOWN"]);
  if (action === "DISPLAY" && profile.attribution_required === true && profile.attribution_present !== true) {
    return block(["ATTRIBUTION_REQUIRED"]);
  }
  return admitted({ rights_epoch: profile.epoch ?? null });
}

export function evaluateEntitlement(profile, operation, { allowSynthetic = false } = {}) {
  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    profile.authority_verified !== true ||
    profile.issued_to_asra !== true ||
    profile.revoked === true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["ENTITLEMENT_UNKNOWN"]);
  if (!Array.isArray(profile.allowed_operations) || !profile.allowed_operations.includes(operation)) return block(["ENTITLEMENT_UNKNOWN"]);
  return admitted({
    entitlement_epoch: profile.epoch ?? null,
    ip_requirement: profile.ip_requirement ?? "UNKNOWN",
  });
}

export function inferStaticEgressRequirement(entitlementProfile) {
  if (entitlementProfile?.approved === true && entitlementProfile?.issued_to_asra === true && entitlementProfile?.ip_requirement === "STATIC_REQUIRED") {
    return { required: true, reason: "ISSUED_ENTITLEMENT_REQUIRES_STATIC_EGRESS" };
  }
  return { required: false, reason: "NOT_INFERRED" };
}

export function credentialEpochCheck(workerEpoch, currentEpoch, revoked = false) {
  if (revoked) return block(["AUTH_REQUIRED"]);
  if (workerEpoch !== currentEpoch) return block(["CONTEXT_CHANGED"]);
  return admitted({ credential_epoch: currentEpoch });
}

export class FakeCircuit {
  constructor() {
    this.state = "CLOSED";
    this.halfOpenOwner = null;
  }
  open(reason = "CIRCUIT_OPEN") {
    this.state = "OPEN";
    this.reason = reason;
  }
  halfOpen() {
    this.state = "HALF_OPEN";
    this.halfOpenOwner = null;
  }
  reserveProbe(owner) {
    if (this.state !== "HALF_OPEN") return block(["CIRCUIT_OPEN"]);
    if (this.halfOpenOwner && this.halfOpenOwner !== owner) return block(["CIRCUIT_OPEN"]);
    this.halfOpenOwner = owner;
    return admitted({ probe_owner: owner });
  }
}

function addMap(target, key, amount) {
  target.set(key, (target.get(key) ?? 0) + amount);
}

function cloneMap(map) {
  return new Map(map);
}

export class FakeAtomicQuotaLedger {
  constructor({
    accountLimits = {},
    sessionLimit = Number.MAX_SAFE_INTEGER,
    moneyLimitMinor = Number.MAX_SAFE_INTEGER,
    available = true,
    snapshot = null,
  } = {}) {
    this.accountLimits = { ...accountLimits };
    this.sessionLimit = sessionLimit;
    this.moneyLimitMinor = moneyLimitMinor;
    this.available = available;
    this.accountUsed = snapshot?.accountUsed ? new Map(snapshot.accountUsed) : new Map();
    this.sessionUsed = snapshot?.sessionUsed ? new Map(snapshot.sessionUsed) : new Map();
    this.moneyUsed = snapshot?.moneyUsed ?? 0;
    this.attempts = snapshot?.attempts ? new Map(snapshot.attempts.map(([k,v]) => [k,{...v,units:{...v.units}}])) : new Map();
  }

  reserve({ attempt_id, owner, session_id, units, money_minor = 0, window_id = "default" }) {
    if (!this.available) return block(["QUOTA_UNAVAILABLE"]);
    if (!attempt_id || !owner || !session_id || !plainObject(units)) return block(["QUOTA_UNAVAILABLE"]);
    const existing = this.attempts.get(attempt_id);
    if (existing) {
      if (existing.owner !== owner) return block(["ATTEMPT_FENCE_OWNED"]);
      return admitted({ reservation_state: existing.state, duplicate: true, fence_token: existing.fence_token });
    }
    const entries = Object.entries(units);
    if (entries.some(([,v]) => !Number.isSafeInteger(v) || v < 0)) return block(["QUOTA_UNAVAILABLE"]);
    if (!Number.isSafeInteger(money_minor) || money_minor < 0) return block(["COST_UNKNOWN"]);

    const nextAccount = cloneMap(this.accountUsed);
    let totalUnits = 0;
    for (const [endpoint, amount] of entries) {
      const key = window_id + "|" + endpoint;
      const current = nextAccount.get(key) ?? 0;
      const limit = this.accountLimits[endpoint];
      if (!Number.isSafeInteger(limit)) return block(["QUOTA_UNAVAILABLE"]);
      if (current + amount > limit) return block(["QUOTA_EXHAUSTED"]);
      nextAccount.set(key, current + amount);
      totalUnits += amount;
    }
    const currentSession = this.sessionUsed.get(session_id) ?? 0;
    if (currentSession + totalUnits > this.sessionLimit) return block(["QUOTA_EXHAUSTED"]);
    if (this.moneyUsed + money_minor > this.moneyLimitMinor) return block(["COST_UNKNOWN"]);

    this.accountUsed = nextAccount;
    addMap(this.sessionUsed, session_id, totalUnits);
    this.moneyUsed += money_minor;
    const fence_token = attempt_id + "::" + owner;
    const record = {
      attempt_id,
      owner,
      session_id,
      units: { ...units },
      money_minor,
      window_id,
      total_units: totalUnits,
      state: AttemptState.RESERVED,
      fence_token,
      settled_units: null,
    };
    this.attempts.set(attempt_id, record);
    return admitted({ reservation_state: record.state, fence_token, duplicate: false });
  }

  dispatchCommit(attempt_id, fence_token) {
    const r = this.attempts.get(attempt_id);
    if (!r || r.fence_token !== fence_token || r.state !== AttemptState.RESERVED) return block(["ATTEMPT_FENCE_OWNED"]);
    r.state = AttemptState.DISPATCH_COMMITTED;
    return admitted({ attempt_state: r.state });
  }

  releaseUndispatched(attempt_id, fence_token, proved_unsent = false) {
    const r = this.attempts.get(attempt_id);
    if (!r || r.fence_token !== fence_token) return block(["ATTEMPT_FENCE_OWNED"]);
    if (r.state !== AttemptState.RESERVED || proved_unsent !== true) return block(["ATTEMPT_UNCERTAIN"]);
    for (const [endpoint, amount] of Object.entries(r.units)) {
      const key = r.window_id + "|" + endpoint;
      this.accountUsed.set(key, (this.accountUsed.get(key) ?? 0) - amount);
    }
    this.sessionUsed.set(r.session_id, (this.sessionUsed.get(r.session_id) ?? 0) - r.total_units);
    this.moneyUsed -= r.money_minor;
    r.state = AttemptState.RELEASED;
    return admitted({ attempt_state: r.state });
  }

  settleKnown(attempt_id, charged_units) {
    const r = this.attempts.get(attempt_id);
    if (!r) return block(["QUOTA_UNAVAILABLE"]);
    if ([AttemptState.SETTLED_KNOWN,AttemptState.SETTLED_UNCERTAIN,AttemptState.RELEASED].includes(r.state)) {
      return admitted({ attempt_state: r.state, idempotent: true });
    }
    if (r.state !== AttemptState.DISPATCH_COMMITTED) return block(["ATTEMPT_UNCERTAIN"]);
    r.state = AttemptState.SETTLED_KNOWN;
    r.settled_units = charged_units;
    return admitted({ attempt_state: r.state, idempotent: false });
  }

  settleUncertain(attempt_id) {
    const r = this.attempts.get(attempt_id);
    if (!r) return block(["QUOTA_UNAVAILABLE"]);
    if (r.state === AttemptState.SETTLED_UNCERTAIN) return admitted({ attempt_state: r.state, idempotent: true });
    if (r.state !== AttemptState.DISPATCH_COMMITTED) return block(["ATTEMPT_UNCERTAIN"]);
    r.state = AttemptState.SETTLED_UNCERTAIN;
    return admitted({ attempt_state: r.state });
  }

  cancel(attempt_id, fence_token) {
    const r = this.attempts.get(attempt_id);
    if (!r) return block(["QUOTA_UNAVAILABLE"]);
    if (r.state === AttemptState.RESERVED) return this.releaseUndispatched(attempt_id, fence_token, true);
    if (r.state === AttemptState.DISPATCH_COMMITTED) return this.settleUncertain(attempt_id);
    return admitted({ attempt_state: r.state, idempotent: true });
  }

  leaseExpired(attempt_id) {
    const r = this.attempts.get(attempt_id);
    if (!r) return block(["QUOTA_UNAVAILABLE"]);
    if (r.state === AttemptState.DISPATCH_COMMITTED) return this.settleUncertain(attempt_id);
    return block(["ATTEMPT_UNCERTAIN"]);
  }

  snapshot() {
    return {
      accountUsed: [...this.accountUsed.entries()],
      sessionUsed: [...this.sessionUsed.entries()],
      moneyUsed: this.moneyUsed,
      attempts: [...this.attempts.entries()].map(([k,v]) => [k,{...v,units:{...v.units}}]),
    };
  }
}

export function validateQuotaProfile(profile, { allowSynthetic = false } = {}) {
  if (
    !plainObject(profile) ||
    profile.approved !== true ||
    (profile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) return unknown(["QUOTA_UNAVAILABLE"]);
  if (
    !profile.reset_semantics_known ||
    !profile.reset_timezone_known ||
    !profile.failure_accounting_known ||
    !profile.burst_semantics_known ||
    !profile.external_usage_known
  ) return unknown(["QUOTA_UNAVAILABLE"]);
  return admitted({ quota_profile_epoch: profile.epoch ?? null });
}

export function evaluateWindowReservation(plan, profile) {
  if (!plainObject(plan) || !plainObject(profile)) return block(["QUOTA_UNAVAILABLE"]);
  if (plan.straddles_reset === true && profile.straddle_policy !== "RESERVE_ALL_POSSIBLE_WINDOWS") {
    return block(["QUOTA_UNAVAILABLE"]);
  }
  return admitted({ window_count: plan.straddles_reset ? 2 : 1 });
}

export function authorizeRetry({
  retryProfile,
  previousAttemptCount,
  nowEpochMs,
  deadlineEpochMs,
  errorCode,
}, { allowSynthetic = false } = {}) {
  if (
    !plainObject(retryProfile) ||
    retryProfile.approved !== true ||
    (retryProfile.origin === "SYNTHETIC_TEST" && !allowSynthetic)
  ) return block(["RETRY_NOT_AUTHORIZED"]);
  if (!Number.isSafeInteger(retryProfile.max_total_attempts) || retryProfile.max_total_attempts < 1) return block(["RETRY_NOT_AUTHORIZED"]);
  if (!Array.isArray(retryProfile.retryable_errors) || !retryProfile.retryable_errors.includes(errorCode)) return block(["RETRY_NOT_AUTHORIZED"]);
  if (previousAttemptCount >= retryProfile.max_total_attempts) return block(["RETRY_NOT_AUTHORIZED"]);
  if (!Number.isFinite(deadlineEpochMs) || nowEpochMs >= deadlineEpochMs) return block(["RETRY_NOT_AUTHORIZED"]);
  return admitted({ requires_new_reservation: true, next_attempt_index: previousAttemptCount + 1 });
}

export function planFanout({
  discovery_pages = 0,
  detail_count = 0,
  local_search_count = 0,
  transform_count = 0,
  operating_count = 0,
  via_count = 0,
  refresh_generations = 0,
  retry_units = {},
  candidate_cap,
}) {
  const ints = [discovery_pages,detail_count,local_search_count,transform_count,operating_count,via_count,refresh_generations,candidate_cap];
  if (ints.some((v) => !Number.isSafeInteger(v) || v < 0)) return block(["FANOUT_LIMIT"]);
  if (via_count > candidate_cap || detail_count > candidate_cap) return block(["FANOUT_LIMIT"]);
  const generations = 1 + refresh_generations;
  const vector = {
    DISCOVERY: discovery_pages,
    DETAIL: detail_count,
    LOCAL_SEARCH: local_search_count,
    TRANSFORM: transform_count,
    OPERATING: operating_count,
    ROUTE_BASELINE: generations,
    ROUTE_VIA: generations * via_count,
  };
  for (const [endpoint, units] of Object.entries(retry_units)) {
    if (!Number.isSafeInteger(units) || units < 0) return block(["FANOUT_LIMIT"]);
    vector[endpoint] = (vector[endpoint] ?? 0) + units;
  }
  return admitted({ reservation_vector: vector, candidate_cap });
}

export function evaluateCoverageAfterProviderWork({
  candidate_cap_applied = false,
  detail_failures = 0,
  route_failures = 0,
  pending = 0,
}) {
  const complete = !candidate_cap_applied && detail_failures === 0 && route_failures === 0 && pending === 0;
  return {
    complete,
    optimum_claim_allowed: false,
    execution_authorized: false,
    reasons: complete ? [] : ["COVERAGE_INCOMPLETE"],
  };
}

function parseDecimal(value) {
  if (typeof value !== "string" || !/^(0|[1-9]\d*)(?:\.\d+)?$/.test(value)) return null;
  const [whole, frac = ""] = value.split(".");
  return { whole: BigInt(whole), frac, scale: frac.length };
}

function decimalAdd(values) {
  const parsed = values.map(parseDecimal);
  if (parsed.some((v) => !v)) return null;
  const scale = Math.max(0, ...parsed.map((v) => v.scale));
  let total = 0n;
  for (const v of parsed) total += v.whole * 10n ** BigInt(scale) + BigInt((v.frac + "0".repeat(scale)).slice(0,scale) || "0");
  const s = total.toString().padStart(scale + 1, "0");
  if (scale === 0) return s;
  const whole = s.slice(0,-scale);
  const frac = s.slice(-scale).replace(/0+$/,"");
  return frac ? whole + "." + frac : whole;
}

export function assessCost(components) {
  if (!Array.isArray(components) || components.length === 0) {
    return { status: CostStatus.UNKNOWN, amount_decimal: null, known_subtotal_decimal: null, reasons: ["COST_UNKNOWN"] };
  }
  const known = [];
  let hasUnknown = false;
  for (const c of components) {
    if (!plainObject(c)) { hasUnknown = true; continue; }
    if (c.status === CostStatus.KNOWN || c.status === CostStatus.ESTIMATED_WITH_APPROVED_BOUND) {
      if (parseDecimal(c.amount_decimal)) known.push(c.amount_decimal);
      else hasUnknown = true;
    } else {
      hasUnknown = true;
    }
  }
  const subtotal = known.length ? decimalAdd(known) : null;
  if (hasUnknown) {
    return {
      status: subtotal == null ? CostStatus.UNKNOWN : CostStatus.PARTIAL,
      amount_decimal: null,
      known_subtotal_decimal: subtotal,
      reasons: ["COST_UNKNOWN"],
    };
  }
  return { status: CostStatus.KNOWN, amount_decimal: subtotal, known_subtotal_decimal: subtotal, reasons: [] };
}

export function meterProviderDataUnits({
  http_attempts,
  billable_units,
  billable_unit_known,
}) {
  if (!Number.isSafeInteger(http_attempts) || http_attempts < 0) return unknown(["METER_INVALID"]);
  if (billable_unit_known !== true || !Number.isSafeInteger(billable_units) || billable_units < 0) {
    return unknown(["COST_UNKNOWN"], { http_attempts, billable_units: null });
  }
  return admitted({ http_attempts, billable_units });
}

export function evaluateCacheEntry(entry, current, nowEpochMs) {
  if (!plainObject(entry) || !plainObject(current)) return block(["CACHE_EXPIRED"]);
  const partitionKeys = ["provider","account_alias","terms_revision","product","basis","station_incarnation"];
  if (partitionKeys.some((k) => entry[k] !== current[k])) return block(["CACHE_PARTITION_MISMATCH"]);
  if (!Number.isFinite(entry.app_expiry_epoch_ms) || nowEpochMs >= entry.app_expiry_epoch_ms) return block(["CACHE_EXPIRED"]);
  if (entry.rights_current !== true) return block(["RIGHTS_UNKNOWN"]);
  if (entry.evidence_fresh !== true) return block(["EVIDENCE_STALE"]);
  return admitted({ cache_hit: true, upstream_attempts: 0, source_age_reset: false });
}

export function invalidateFuelBundle(bundle, event) {
  if (!plainObject(bundle)) return { active:false, consent_valid:false, reasons:["BUNDLE_MISSING"] };
  const invalidating = new Set([
    "IDENTITY_REVISION_CHANGED",
    "ROUTE_REVISION_CHANGED",
    "PRICE_REVISION_CHANGED",
    "RIGHTS_REVOKED",
    "TERMS_CHANGED",
    "CONTEXT_CHANGED",
    "WITHDRAWAL",
    "CACHE_EXPIRED",
  ]);
  if (!invalidating.has(event)) return { ...bundle, active:false, consent_valid:false, reasons:["UNKNOWN_INVALIDATION_EVENT"] };
  return { ...bundle, active:false, consent_valid:false, reasons:["BOUND_BUNDLE_INVALIDATED"] };
}

export function processWithdrawal(records, legalPolicy) {
  const result = [];
  for (const record of Array.isArray(records) ? records : []) {
    if (record.kind === "ACCOUNTING_MINIMUM" && legalPolicy?.retain_accounting_minimum === true) {
      const kept = {
        kind: "ACCOUNTING_MINIMUM",
        amount_decimal: record.amount_decimal ?? null,
        meter: record.meter ?? null,
        linkable_user: null,
        coordinates: undefined,
      };
      result.push({ action:"RETAIN_MINIMUM", record: kept });
    } else {
      result.push({ action:"DELETE", record_id: record.record_id ?? null });
    }
  }
  return { new_processing_allowed:false, records:result, execution_authorized:false };
}

export function providerFailureIsolation() {
  return {
    fuel_enrichment_active:false,
    pending_fuel_consent_valid:false,
    navigation_command:null,
    stop_guidance:false,
    replace_destination:false,
    clear_route:false,
    execution_authorized:false,
    reasons:["PROVIDER_FAILURE_ISOLATED"],
  };
}

export function projectDiagnostic(input) {
  if (!plainObject(input)) return {};
  const out = {};
  for (const [k,v] of Object.entries(input)) {
    if (DIAGNOSTIC_KEYS.has(k)) out[k]=v;
  }
  return out;
}

export function validateMetricDimensions(dimensions) {
  if (!plainObject(dimensions)) return block(["METRIC_DIMENSION_INVALID"]);
  const bad = Object.keys(dimensions).filter((k) => !LOW_CARDINAL_METRIC_KEYS.has(k));
  if (bad.length) return block(["METRIC_DIMENSION_HIGH_CARDINALITY"]);
  return admitted();
}

export function sanitizeCloudError(errorLike) {
  const code = SAFE_ERROR_CODES.has(errorLike?.code) ? errorLike.code : "SOURCE_UNAVAILABLE";
  return {
    code,
    message: "Fuel provider unavailable (" + code + ").",
    retryable: false,
  };
}

export function makeOpaqueIds({
  logical_request_id,
  attempt_id,
  session_alias,
  provider_request_id = null,
}) {
  return {
    logical_request_id,
    attempt_id,
    session_alias,
    provider_request_id,
    internal_is_provider_id: false,
  };
}

export function evaluateCloudAdmission({
  live = false,
  allowSynthetic = false,
  requestProjection,
  purposeDecision,
  rightsDecision,
  entitlementDecision,
  authDecision,
  replayDecision,
  quotaDecision,
  costDecision,
  retentionConfigured,
}) {
  if (live && LIVE_CLOUD_REGISTRY.enabled !== true) {
    return {
      decision: CloudDecision.DISABLED,
      dispatch_allowed:false,
      execution_authorized:false,
      reasons:["PROVIDER_DISABLED"],
    };
  }
  if (!live && !allowSynthetic) return unknown(["SYNTHETIC_PROFILE_NOT_ALLOWED"]);

  const decisions=[requestProjection,purposeDecision,rightsDecision,entitlementDecision,authDecision,replayDecision,quotaDecision];
  if (decisions.some((d)=>d?.decision===CloudDecision.BLOCKED)) return block(["ADMISSION_GATE_BLOCKED"]);
  if (decisions.some((d)=>!d || d.decision!==CloudDecision.ADMITTED_OFFLINE)) return unknown(["ADMISSION_GATE_UNKNOWN"]);
  if (!costDecision || ![CostStatus.KNOWN,CostStatus.ESTIMATED_WITH_APPROVED_BOUND].includes(costDecision.status)) return unknown(["COST_UNKNOWN"]);
  if (retentionConfigured!==true) return unknown(["RETENTION_POLICY_UNCONFIGURED"]);

  return admitted({
    plan_admitted:true,
    dispatch_allowed:false,
    execution_authorized:false,
  });
}
