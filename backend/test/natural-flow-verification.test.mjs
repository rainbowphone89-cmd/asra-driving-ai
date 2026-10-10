import test from 'node:test';
import assert from 'node:assert/strict';
import { liveVerificationConfig, MVP_LATENCY_REPAIR_ID, MVP_WEATHER_OPTIONAL_ID, MVP_DETERMINISTIC_ID, MVP_NATURAL_FLOW_ID, createLiveService, MemoryLiveLedger } from '../src/live-session.mjs';

const historical = {
  ASRA_C1_SMOKE_ID: 'ASRA-C1-20261009-ONE-SMOKE',
  ASRA_C1_REPAIR_VERIFICATION_ID: 'asra-c1-commentary-repair-20261009-v1',
  ASRA_PRODUCT_MVP_ID: 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE',
  ASRA_PRODUCT_MVP_REPAIR_ID: MVP_LATENCY_REPAIR_ID,
  ASRA_PRODUCT_MVP_REPAIR_SOURCE: '760fe00296910584b1638e1792c1d3683bd2d033',
  ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID: MVP_WEATHER_OPTIONAL_ID,
  ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE: 'db5ebea9afd47e794035d3dfdb605e04cd3125e4',
  ASRA_PRODUCT_MVP_DETERMINISTIC_ID: MVP_DETERMINISTIC_ID,
  ASRA_PRODUCT_MVP_DETERMINISTIC_SOURCE: 'b91a97dcb1609b346ed8b27eea4326cf9ca42497'
};
const staged = { ...historical, ASRA_PRODUCT_MVP_NATURAL_FLOW_ID: MVP_NATURAL_FLOW_ID,
  ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE: 'a'.repeat(40) };

test('new natural flow verification stays inactive until separate flags are supplied; its identity is selected separately while every historical field and inactive config remain unchanged', () => {
  const before = structuredClone(staged);
  assert.deepEqual(liveVerificationConfig(staged), {
    smokeId: MVP_NATURAL_FLOW_ID, repairVerification: false, productMvp: true, productRepair: true
  });
  assert.deepEqual(staged, before);
  assert.equal(liveVerificationConfig(historical).smokeId, MVP_DETERMINISTIC_ID);
  assert.notEqual(MVP_NATURAL_FLOW_ID, MVP_DETERMINISTIC_ID);
  assert.notEqual(MVP_NATURAL_FLOW_ID, MVP_WEATHER_OPTIONAL_ID);
  assert.notEqual(MVP_NATURAL_FLOW_ID, MVP_LATENCY_REPAIR_ID);
  assert.notEqual(MVP_NATURAL_FLOW_ID, historical.ASRA_PRODUCT_MVP_ID);
});

test('new activation refuses reused identities, missing source, malformed source and changed historical bindings', () => {
  for (const id of [historical.ASRA_C1_SMOKE_ID, historical.ASRA_C1_REPAIR_VERIFICATION_ID,
    historical.ASRA_PRODUCT_MVP_ID, MVP_LATENCY_REPAIR_ID, MVP_WEATHER_OPTIONAL_ID, MVP_DETERMINISTIC_ID, 'arbitrary-repair']) {
    assert.throws(() => liveVerificationConfig({ ...staged, ASRA_PRODUCT_MVP_NATURAL_FLOW_ID: id }), /invalid_natural_flow_verification_config/);
  }
  for (const source of [undefined, '', 'main', 'A'.repeat(40), 'a'.repeat(39)]) {
    assert.throws(() => liveVerificationConfig({ ...staged, ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE: source }), /invalid_natural_flow_verification_config/);
  }
  assert.throws(() => liveVerificationConfig({ ...historical, ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE: 'a'.repeat(40) }));
  for (const key of Object.keys(historical)) {
    assert.throws(() => liveVerificationConfig({ ...staged, [key]: 'changed' }), /invalid_natural_flow_verification_config/);
  }
});

test('new identity permits one create only even on provider failure, refuses reconnect and does not mutate consumed historical ledgers', async () => {
  const consumed = new Map(Object.values(historical).filter(v => !/^[a-f0-9]{40}$/.test(v)).map(id =>
    [id, { version: 4, reserved_seconds: 600, reconnects: 0, leases: [{ state: 'CONFIRMED', usage_seconds: 33 }] }]));
  const before = structuredClone(consumed);
  const config = liveVerificationConfig(staged);
  assert.equal(consumed.has(config.smokeId), false);
  const ledger = new MemoryLiveLedger(); let paid = 0;
  const service = createLiveService({ ...config, ledger, apiKey: 'fixture-key', devToken: 'fixture-dev',
    now: () => 1000000, uuid: () => 'fixture-lease', fetchImpl: async () => { paid++; throw new Error('fixture-provider-failure'); } });
  const body = { sdp: 'v=0\r\nm=audio 1 UDP/TLS/RTP/SAVPF 111\r\nm=application 1 UDP/DTLS/SCTP webrtc-datachannel\r\n', request_nonce: '1234567890abcdef' };
  const invoke = b => service.handle({ path: '/v1/live/session', authorization: 'Bearer fixture-dev', body: b });
  assert.equal((await invoke(body)).status, 502);
  const evidence = structuredClone(ledger.value);
  assert.equal((await invoke({ ...body, request_nonce: '2234567890abcdef' })).status, 409);
  assert.equal((await invoke({ ...body, request_nonce: '3234567890abcdef', reconnect: true, previous_request_nonce: body.request_nonce })).status, 409);
  assert.equal(paid, 1); assert.deepEqual(ledger.value, evidence); assert.deepEqual(consumed, before);
});
