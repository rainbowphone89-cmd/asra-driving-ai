import { randomUUID, timingSafeEqual } from 'node:crypto';
import { brainStep, currentInformation, PRODUCT_INSTRUCTIONS } from './conversation-brain.mjs';

export const LIVE_INSTRUCTIONS = '너는 ASRA, 차분하고 자연스러운 한국어 대화 동반자야. 짧게 말하고 사용자가 끼어들면 말을 멈추고 들어. 이전 대화와 정정을 기억해. 현재 정보, GPS, 날씨, 장소 검색과 내비 실행은 이 C1에 연결되지 않았어. 확인하지 않은 사실이나 도구 사용을 주장하지 말고 필요하면 다음 단계에서 연결된다고 짧게 설명해. 도구나 백엔드 작업을 요청하지 마.';
const fail = (status, error) => ({ status, body: { error } });
function authorized(expected, header) {
  const a = Buffer.from(expected || '');
  const b = Buffer.from(typeof header === 'string' && header.startsWith('Bearer ') ? header.slice(7) : '');
  return a.length > 0 && a.length === b.length && timingSafeEqual(a, b);
}
export function validOffer(sdp) {
  return typeof sdp === 'string' && Buffer.byteLength(sdp) <= 65536 &&
    /^v=0\r?\n/.test(sdp) && /(?:^|\n)m=audio /.test(sdp) &&
    /(?:^|\n)m=application /.test(sdp) && !sdp.includes('\u0000');
}
export const REPAIR_VERIFICATION_ID = 'asra-c1-commentary-repair-20261009-v1';
export const MVP_LATENCY_REPAIR_ID = 'ASRA-CONVERSATION-MVP-LATENCY-REPAIR-20261009-ONE-SMOKE';
export const MVP_WEATHER_OPTIONAL_ID = 'ASRA-CONVERSATION-MVP-WEATHER-OPTIONAL-20261010-ONE-SMOKE';
export const MVP_DETERMINISTIC_ID = 'ASRA-CONVERSATION-MVP-DETERMINISTIC-20261010-ONE-SMOKE';
export const MVP_NATURAL_FLOW_ID = 'ASRA-CONVERSATION-MVP-NATURAL-FLOW-20261010-ONE-SMOKE';
export const MVP_PROVIDER_RECOVERY_ID = 'ASRA-CONVERSATION-MVP-NATURAL-FLOW-PROVIDER-RECOVERY-20261010-ONE-SMOKE';
export const MVP_DRIVE_HANDOFF_ID = 'ASRA-CONVERSATION-MVP-DRIVE-HANDOFF-20261011-ONE-SMOKE';
export function liveVerificationConfig(env) {
  if (env.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID !== undefined || env.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_SOURCE !== undefined ||
      env.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ANDROID_SOURCE !== undefined) {
    const previous = { ...env };
    delete previous.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID;
    delete previous.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_SOURCE;
    delete previous.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ANDROID_SOURCE;
    const recovery = liveVerificationConfig(previous);
    if (env.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID !== MVP_DRIVE_HANDOFF_ID ||
        !/^[a-f0-9]{40}$/.test(env.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_SOURCE || '') ||
        env.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ANDROID_SOURCE !== '5939d2d59d06c02d21aef995ae6244fbbc690679' ||
        recovery.smokeId !== MVP_PROVIDER_RECOVERY_ID ||
        env.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE !== 'e0d25e666f2bca1acd4e8ac7ba49361dc1859172') {
      throw new Error('invalid_drive_handoff_verification_config');
    }
    return { ...recovery, smokeId: MVP_DRIVE_HANDOFF_ID };
  }
  if (env.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID !== undefined || env.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE !== undefined) {
    const previous = { ...env };
    delete previous.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID;
    delete previous.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE;
    const natural = liveVerificationConfig(previous);
    if (env.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID !== MVP_PROVIDER_RECOVERY_ID ||
        !/^[a-f0-9]{40}$/.test(env.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE || '') ||
        natural.smokeId !== MVP_NATURAL_FLOW_ID ||
        env.ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE !== 'fa328bbb66f4a28bd10d4397e32a472aec0d1314') {
      throw new Error('invalid_provider_recovery_verification_config');
    }
    return { ...natural, smokeId: MVP_PROVIDER_RECOVERY_ID };
  }
  // Inactive until the new exact-source Windows/DEV gates pass and its separate flags are added.
  if (env.ASRA_PRODUCT_MVP_NATURAL_FLOW_ID !== undefined || env.ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE !== undefined) {
    if (env.ASRA_PRODUCT_MVP_NATURAL_FLOW_ID !== MVP_NATURAL_FLOW_ID ||
        !/^[a-f0-9]{40}$/.test(env.ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE || '') ||
        env.ASRA_PRODUCT_MVP_DETERMINISTIC_ID !== MVP_DETERMINISTIC_ID ||
        env.ASRA_PRODUCT_MVP_DETERMINISTIC_SOURCE !== 'b91a97dcb1609b346ed8b27eea4326cf9ca42497' ||
        env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID !== MVP_WEATHER_OPTIONAL_ID ||
        env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE !== 'db5ebea9afd47e794035d3dfdb605e04cd3125e4' ||
        env.ASRA_PRODUCT_MVP_REPAIR_ID !== MVP_LATENCY_REPAIR_ID ||
        env.ASRA_PRODUCT_MVP_REPAIR_SOURCE !== '760fe00296910584b1638e1792c1d3683bd2d033' ||
        env.ASRA_PRODUCT_MVP_ID !== 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE' ||
        env.ASRA_C1_SMOKE_ID !== 'ASRA-C1-20261009-ONE-SMOKE' || env.ASRA_C1_REPAIR_VERIFICATION_ID !== REPAIR_VERIFICATION_ID) {
      throw new Error('invalid_natural_flow_verification_config');
    }
    return { smokeId: MVP_NATURAL_FLOW_ID, repairVerification: false, productMvp: true, productRepair: true };
  }
  if (env.ASRA_PRODUCT_MVP_DETERMINISTIC_ID !== undefined || env.ASRA_PRODUCT_MVP_DETERMINISTIC_SOURCE !== undefined) {
    if (env.ASRA_PRODUCT_MVP_DETERMINISTIC_ID !== MVP_DETERMINISTIC_ID ||
        !/^[a-f0-9]{40}$/.test(env.ASRA_PRODUCT_MVP_DETERMINISTIC_SOURCE || '') ||
        env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID !== MVP_WEATHER_OPTIONAL_ID ||
        env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE !== 'db5ebea9afd47e794035d3dfdb605e04cd3125e4' ||
        env.ASRA_PRODUCT_MVP_REPAIR_ID !== MVP_LATENCY_REPAIR_ID ||
        env.ASRA_PRODUCT_MVP_REPAIR_SOURCE !== '760fe00296910584b1638e1792c1d3683bd2d033' ||
        env.ASRA_PRODUCT_MVP_ID !== 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE' ||
        env.ASRA_C1_SMOKE_ID !== 'ASRA-C1-20261009-ONE-SMOKE' || env.ASRA_C1_REPAIR_VERIFICATION_ID !== REPAIR_VERIFICATION_ID) {
      throw new Error('invalid_deterministic_verification_config');
    }
    return { smokeId: MVP_DETERMINISTIC_ID, repairVerification: false, productMvp: true, productRepair: true };
  }
  if (env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID !== undefined || env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE !== undefined) {
    if (env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID !== MVP_WEATHER_OPTIONAL_ID ||
        !/^[a-f0-9]{40}$/.test(env.ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE || '') ||
        env.ASRA_PRODUCT_MVP_REPAIR_ID !== MVP_LATENCY_REPAIR_ID ||
        env.ASRA_PRODUCT_MVP_REPAIR_SOURCE !== '760fe00296910584b1638e1792c1d3683bd2d033' ||
        env.ASRA_PRODUCT_MVP_ID !== 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE' ||
        env.ASRA_C1_SMOKE_ID !== 'ASRA-C1-20261009-ONE-SMOKE' || env.ASRA_C1_REPAIR_VERIFICATION_ID !== REPAIR_VERIFICATION_ID) {
      throw new Error('invalid_weather_optional_verification_config');
    }
    return { smokeId: MVP_WEATHER_OPTIONAL_ID, repairVerification: false, productMvp: true, productRepair: true };
  }
  if (env.ASRA_PRODUCT_MVP_REPAIR_ID !== undefined) {
    if (env.ASRA_PRODUCT_MVP_REPAIR_ID !== MVP_LATENCY_REPAIR_ID || env.ASRA_PRODUCT_MVP_ID !== 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE' ||
        env.ASRA_C1_SMOKE_ID !== 'ASRA-C1-20261009-ONE-SMOKE' || env.ASRA_C1_REPAIR_VERIFICATION_ID !== REPAIR_VERIFICATION_ID) throw new Error('invalid_product_repair_config');
    return { smokeId: MVP_LATENCY_REPAIR_ID, repairVerification: false, productMvp: true, productRepair: true };
  }
  if (env.ASRA_PRODUCT_MVP_ID !== undefined) {
    if (env.ASRA_PRODUCT_MVP_ID !== 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE') throw new Error('invalid_product_verification_config');
    return { smokeId: env.ASRA_PRODUCT_MVP_ID, repairVerification: false, productMvp: true };
  }
  const repair = env.ASRA_C1_REPAIR_VERIFICATION_ID;
  if (repair === undefined) return { smokeId: env.ASRA_C1_SMOKE_ID, repairVerification: false };
  if (repair !== REPAIR_VERIFICATION_ID || env.ASRA_C1_SMOKE_ID !== 'ASRA-C1-20261009-ONE-SMOKE') {
    throw new Error('invalid_repair_verification_config');
  }
  return { smokeId: REPAIR_VERIFICATION_ID, repairVerification: true };
}
// No audio, SDP, captions, provider body or secrets are retained in this ledger.
export class MemoryLiveLedger {
  value = null;
  async read() { return structuredClone(this.value); }
  async compareAndSet(version, value) {
    if ((this.value?.version || 0) !== version) return false;
    this.value = structuredClone(value); return true;
  }
}
export function createLiveService({ ledger, apiKey, devToken, fetchImpl = fetch, now = Date.now, uuid = randomUUID, repairVerification = false, productMvp = false, productRepair = false }) {
  if (typeof repairVerification !== 'boolean') throw new Error('invalid_verification_policy');
  async function mutate(fn) {
    for (let i = 0; i < 8; i++) {
      const old = await ledger.read() || { version: 0, reserved_seconds: 0, reconnects: 0, leases: [] };
      const next = structuredClone(old);
      const result = fn(next);
      if (result?.status) return result;
      next.version = old.version + 1;
      if (await ledger.compareAndSet(old.version, next)) return result;
    }
    return fail(409, 'budget_busy');
  }
  async function create(body) {
    if (!apiKey) return fail(503, 'openai_not_configured');
    if (!validOffer(body?.sdp) || !/^[a-zA-Z0-9-]{16,80}$/.test(body?.request_nonce || '') ||
        (body.reconnect !== undefined && typeof body.reconnect !== 'boolean') ||
        Object.keys(body).some(k => !['sdp', 'request_nonce', 'reconnect', 'previous_request_nonce'].includes(k))) return fail(400, 'invalid_live_request');
    const leaseId = uuid();
    const startedAt = now();
    const admission = await mutate(state => {
      // This fixed verification can admit one create only, even after failure or expiry.
      // Check before editing an expired lease so rejected attempts never rewrite evidence.
      if ((repairVerification || productRepair) && (state.version > 0 || state.leases.length || state.reserved_seconds || state.reconnects)) return fail(409, 'smoke_already_started');
      if ((repairVerification || productRepair) && body.reconnect === true) return fail(409, 'reconnect_not_admitted');
      if (state.leases.some(l => l.nonce === body.request_nonce)) return fail(409, 'request_replayed');
      const last = state.leases.at(-1);
      if (last && last.state === 'ACTIVE' && now() < last.expires_at_ms) return fail(409, 'session_active');
      if (last && last.state === 'ACTIVE') { last.state = 'INCOMPLETE'; last.reason = 'lease_expired'; }
      if (body.reconnect === true) {
        if (!last || last.nonce !== body.previous_request_nonce || last.state !== 'INCOMPLETE' ||
            !['network_failure', 'provider_failure', 'lease_expired'].includes(last.reason)) return fail(409, 'reconnect_not_admitted');
        if (state.reconnects >= 2) return fail(429, 'reconnect_budget_exhausted');
        state.reconnects++;
      } else if (last) return fail(409, 'smoke_already_started');
      const seconds = repairVerification ? 120 : Math.min(600, 1200 - state.reserved_seconds);
      if (seconds < 30) return fail(429, 'voice_budget_exhausted');
      state.reserved_seconds += seconds;
      state.leases.push({ nonce: body.request_nonce, lease_id: leaseId, state: 'ACTIVE', created_at_ms: startedAt,
        expires_at_ms: startedAt + seconds * 1000, reserved_seconds: seconds, session_id: null });
      return { seconds, remaining: (repairVerification ? 120 : 1200) - state.reserved_seconds };
    });
    if (admission.status) return admission;
    const providerStartedAt = now();
    let upstreamStatus;
    let responseDuration;
    // Only these three sanitized startup fields are added to the existing lease.
    // No response body, SDP, session ID, request, credential or error message enters metadata.
    const startup = result => {
      const elapsed = responseDuration ?? now() - providerStartedAt;
      const metadata = { LIVE_CREATE_RESULT: result,
        LIVE_CREATE_DURATION_MS: Number.isFinite(elapsed) ? Math.max(0, Math.min(60000, Math.trunc(elapsed))) : 60000 };
      if (Number.isInteger(upstreamStatus) && upstreamStatus >= 100 && upstreamStatus <= 599) metadata.UPSTREAM_HTTP_STATUS = upstreamStatus;
      return metadata;
    };
    try {
      const response = await fetchImpl('https://api.openai.com/v1/live/sessions', {
        method: 'POST', headers: { Authorization: `Bearer ${apiKey}`, 'Content-Type': 'application/json' },
        body: JSON.stringify({ session: { model: 'gpt-live-1', delegation: { type: 'client' }, store: false,
          instructions: productMvp ? PRODUCT_INSTRUCTIONS : LIVE_INSTRUCTIONS, client: { data_channel: {
            allowed_client_events: ['session.instructions.append', 'session.commentary.append', 'session.close'], allowed_server_events: 'all'
          } } }, transport: { type: 'webrtc', sdp: body.sdp } }), signal: AbortSignal.timeout(12000),
      });
      upstreamStatus = response.status;
      responseDuration = now() - providerStartedAt;
      if (!response.ok) {
        await response.body?.cancel().catch(() => {});
        // A rejected creation has no connected session. Keep the 15-second initialization reservation.
        const retryable = response.status >= 500;
        await mutate(s => { const l = s.leases.find(x => x.lease_id === leaseId); l.state = 'INCOMPLETE'; l.reason = retryable ? 'provider_failure' : 'provider_rejected';
          Object.assign(l, startup(retryable ? 'PROVIDER_5XX' : upstreamStatus >= 400 ? 'PROVIDER_4XX' : 'NETWORK_UNKNOWN'));
          s.reserved_seconds -= l.reserved_seconds - 15; l.reserved_seconds = 15; return {}; });
        return fail(retryable ? 502 : 424, 'live_provider_rejected');
      }
      if (response.status !== 201) throw new Error('invalid_provider_contract');
      const data = await response.json();
      const id = data?.session?.id; const answer = data?.transport?.sdp;
      if (typeof id !== 'string' || id.length > 200 || typeof answer !== 'string' || answer.length > 65536 ||
          !answer.startsWith('v=0') || data.transport.type !== 'webrtc' || id.includes(apiKey) || answer.includes(apiKey)) throw new Error('invalid_provider_contract');
      const saved = await mutate(s => { const l = s.leases.find(x => x.lease_id === leaseId); l.session_id = id;
        Object.assign(l, startup('SUCCESS')); return {}; });
      if (saved.status) throw new Error('ledger_unavailable');
      return { status: 201, body: { session_id: id, sdp: answer, lease_id: leaseId,
        expires_at_ms: startedAt + admission.seconds * 1000,
        max_duration_ms: Math.max(0, (repairVerification ? 75000 : admission.seconds * 1000) - (now() - startedAt)),
        remaining_budget_seconds: admission.remaining, reconnects_max: repairVerification || productRepair ? 0 : 2 } };
    } catch {
      // Unknown provider outcome retains the entire reservation. Never report zero cost or retry automatically.
      await mutate(s => { const l = s.leases.find(x => x.lease_id === leaseId); l.state = 'INCOMPLETE'; l.reason = 'network_failure';
        Object.assign(l, startup('NETWORK_UNKNOWN')); return {}; }).catch(() => {});
      return fail(502, 'live_creation_incomplete');
    }
  }
  async function finish(body) {
    if (!body || !['CONFIRMED', 'INCOMPLETE'].includes(body.finalization) ||
        Object.keys(body).some(k => !['request_nonce', 'lease_id', 'finalization', 'reason', 'usage_seconds'].includes(k)) ||
        !['explicit_close', 'background', 'permission_lost', 'idle_timeout', 'duration_cap', 'network_failure', 'provider_closed', 'error'].includes(body.reason) ||
        typeof body.request_nonce !== 'string' || typeof body.lease_id !== 'string' ||
        (body.finalization === 'CONFIRMED' && (!Number.isFinite(body.usage_seconds) || body.usage_seconds < 0))) return fail(400, 'invalid_finalization');
    return mutate(s => {
      const l = s.leases.find(x => x.lease_id === body.lease_id && x.nonce === body.request_nonce);
      if (!l) return fail(404, 'lease_not_found');
      if (l.finalized_at_ms) return { status: 200, body: { recorded: true, duplicate: true } };
      l.state = body.finalization; l.reason = body.reason; l.finalized_at_ms = now();
      if (body.finalization === 'CONFIRMED') l.client_reported_usage_seconds = body.usage_seconds;
      // A client report never refunds voice reservations. It is evidence, not trusted billing attestation.
      return { recorded: true };
    }).then(r => r.status ? r : ({ status: 200, body: r }));
  }
  async function reserveBrain(leaseId, nonce, delegation, step) {
    if (!productMvp) throw new Error('brain_not_enabled');
    const result = await mutate(s => {
      const lease = s.leases.find(l => l.lease_id === leaseId && l.nonce === nonce);
      if (!lease || lease.state !== 'ACTIVE' || now() >= lease.expires_at_ms) return fail(409, 'lease_not_active');
      const key = delegation + ':' + step;
      lease.brain_steps ||= [];
      if (lease.brain_steps.includes(key)) return fail(409, 'brain_request_replayed');
      if (lease.brain_steps.length >= 40) return fail(429, 'brain_budget_exhausted');
      lease.brain_steps.push(key);
      return {};
    });
    if (result.status) throw new Error(result.body.error);
  }
  return { async handle({ path, authorization, body }) {
    if (!authorized(devToken, authorization)) return fail(401, 'unauthorized');
    if (path === '/v1/live/session') return create(body);
    if (path === '/v1/live/session/finish') return finish(body);
    if (path === '/v1/brain/delegate' || path === '/v1/brain/information') {
      if (!productMvp) return fail(404, 'not_found');
      try {
        const run = path.endsWith('/information') ? currentInformation : brainStep;
        return { status:200, body:await run({body,apiKey,signingKey:devToken,reserve:reserveBrain,fetchImpl,now}) };
      } catch(error) {
        const failure=fail(424, 'brain_request_unavailable');
        // Separate optional weather and enrichment outcomes. Fixed enums only.
        if(body?.mode==='context_bundle'){
          if(path.endsWith('/information'))failure.body.weather_fail=['invalid_bundle_context','current_location_required'].includes(error?.message)?'CONTEXT':'REQUEST';
          else failure.body.final_fail=error?.message==='brain_incomplete'?'INCOMPLETE':
            error instanceof SyntaxError||error?.message==='invalid_bundle_schema'?'SCHEMA':
            ['invalid_bundle_context','current_location_required','invalid_bundle_candidates','invalid_bundle_candidate','current_candidate_missing',
             'invalid_bundle_selection','invalid_bundle_explanation','unverified_weather_claim','stale_information_context','invalid_continuation','commentary_too_large'].includes(error?.message)?'VALIDATION':'PROVIDER';
        }
        return failure;
      }
    }
    return fail(404, 'not_found');
  } };
}
