import test from 'node:test';
import assert from 'node:assert/strict';
import { createLiveService, MemoryLiveLedger, liveVerificationConfig, MVP_PROVIDER_RECOVERY_ID,
  MVP_NATURAL_FLOW_ID, MVP_DETERMINISTIC_ID, MVP_WEATHER_OPTIONAL_ID, MVP_LATENCY_REPAIR_ID } from '../src/live-session.mjs';

const natural = {
  ASRA_C1_SMOKE_ID: 'ASRA-C1-20261009-ONE-SMOKE',
  ASRA_C1_REPAIR_VERIFICATION_ID: 'asra-c1-commentary-repair-20261009-v1',
  ASRA_PRODUCT_MVP_ID: 'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE',
  ASRA_PRODUCT_MVP_REPAIR_ID: MVP_LATENCY_REPAIR_ID,
  ASRA_PRODUCT_MVP_REPAIR_SOURCE: '760fe00296910584b1638e1792c1d3683bd2d033',
  ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID: MVP_WEATHER_OPTIONAL_ID,
  ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE: 'db5ebea9afd47e794035d3dfdb605e04cd3125e4',
  ASRA_PRODUCT_MVP_DETERMINISTIC_ID: MVP_DETERMINISTIC_ID,
  ASRA_PRODUCT_MVP_DETERMINISTIC_SOURCE: 'b91a97dcb1609b346ed8b27eea4326cf9ca42497',
  ASRA_PRODUCT_MVP_NATURAL_FLOW_ID: MVP_NATURAL_FLOW_ID,
  ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE: 'fa328bbb66f4a28bd10d4397e32a472aec0d1314'
};
const recovery = { ...natural, ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID: MVP_PROVIDER_RECOVERY_ID,
  ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE: 'a'.repeat(40) };
const offer = 'v=0\r\nm=audio 1 UDP/TLS/RTP/SAVPF 111\r\nm=application 1 UDP/DTLS/SCTP webrtc-datachannel\r\n';
const body = { sdp: offer, request_nonce: '1234567890abcdef' };
function fixture(fetchImpl) {
  const ledger = new MemoryLiveLedger(); let time = 1000000, calls = 0;
  const service = createLiveService({ ...liveVerificationConfig(recovery), ledger,
    apiKey: 'fixture-private-key', devToken: 'fixture-dev', now: () => time, uuid: () => 'fixture-lease',
    fetchImpl: async (...args) => { calls++; return fetchImpl({ advance: ms => time += ms }, ...args); } });
  return { ledger, calls: () => calls, advance: ms => time += ms,
    invoke: (b = body) => service.handle({ path: '/v1/live/session', authorization: 'Bearer fixture-dev', body: b }) };
}
function metadata(lease) {
  return Object.fromEntries(Object.entries(lease).filter(([key]) => ['LIVE_CREATE_RESULT', 'UPSTREAM_HTTP_STATUS', 'LIVE_CREATE_DURATION_MS'].includes(key)));
}

test('recovery selects a distinct fixed row, preserves all historical bindings, and remains inactive without both flags', () => {
  const before = structuredClone(natural);
  assert.equal(liveVerificationConfig(natural).smokeId, MVP_NATURAL_FLOW_ID);
  assert.deepEqual(liveVerificationConfig(recovery), { smokeId: MVP_PROVIDER_RECOVERY_ID,
    repairVerification: false, productMvp: true, productRepair: true });
  assert.deepEqual(natural, before);
  assert.ok(!Object.values(natural).includes(MVP_PROVIDER_RECOVERY_ID));
  for (const key of Object.keys(recovery)) {
    assert.throws(() => liveVerificationConfig({ ...recovery, [key]: 'changed' }));
    assert.throws(() => liveVerificationConfig({ ...recovery, [key]: undefined }));
  }
  for (const id of Object.values(natural)) assert.throws(() => liveVerificationConfig({ ...recovery, ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID: id }));
});

for (const status of [400, 403, 429, 500, 502, 503]) {
  test(`HTTP ${status} retains only exact safe status/duration and never reads private provider error body or retries`, async () => {
    let readBody = 0;
    const f = fixture(async ({ advance }) => {
      advance(6378);
      return { status, ok: false, body: { cancel: async () => {} },
        json: async () => { readBody++; throw new Error('PRIVATE_BODY'); },
        text: async () => { readBody++; return 'PRIVATE_BODY fixture-private-key SDP'; } };
    });
    assert.equal((await f.invoke()).status, status >= 500 ? 502 : 424);
    assert.deepEqual(metadata(f.ledger.value.leases[0]), { LIVE_CREATE_RESULT: status >= 500 ? 'PROVIDER_5XX' : 'PROVIDER_4XX',
      LIVE_CREATE_DURATION_MS: 6378, UPSTREAM_HTTP_STATUS: status });
    assert.equal(f.ledger.value.reserved_seconds, 15);
    assert.equal(f.ledger.value.leases[0].session_id, null);
    const before = structuredClone(f.ledger.value);
    f.advance(10000000);
    for (const reconnect of [false, true]) assert.equal((await f.invoke({ ...body, request_nonce: '2234567890abcdef', reconnect,
      ...(reconnect ? { previous_request_nonce: body.request_nonce } : {}) })).status, 409);
    assert.deepEqual(f.ledger.value, before); assert.equal(f.calls(), 1); assert.equal(readBody, 0);
    assert.ok(!JSON.stringify(metadata(f.ledger.value.leases[0])).includes('PRIVATE'));
  });
}

test('network unknown omits HTTP status, retains full reservation, sanitizes raw errors, bounds duration and refuses every retry', async () => {
  const f = fixture(async ({ advance }) => { advance(100000); throw new Error('PRIVATE_ERROR fixture-private-key'); });
  assert.equal((await f.invoke()).status, 502);
  assert.deepEqual(metadata(f.ledger.value.leases[0]), { LIVE_CREATE_RESULT: 'NETWORK_UNKNOWN', LIVE_CREATE_DURATION_MS: 60000 });
  assert.equal(f.ledger.value.reserved_seconds, 600);
  const before = structuredClone(f.ledger.value);
  assert.equal((await f.invoke({ ...body, request_nonce: '2234567890abcdef' })).status, 409);
  assert.equal(f.calls(), 1); assert.deepEqual(f.ledger.value, before);
  assert.ok(!JSON.stringify(f.ledger.value).includes('PRIVATE_ERROR'));
});

test('HTTP 201 valid contract records startup success without adding private fields to startup metadata', async () => {
  const f = fixture(async ({ advance }) => { advance(450); return new Response(JSON.stringify({ session: { id: 'fixture-session' },
    transport: { type: 'webrtc', sdp: offer } }), { status: 201 }); });
  const r = await f.invoke(); assert.equal(r.status, 201); assert.equal(r.body.reconnects_max, 0);
  assert.deepEqual(metadata(f.ledger.value.leases[0]), { LIVE_CREATE_RESULT: 'SUCCESS', LIVE_CREATE_DURATION_MS: 450, UPSTREAM_HTTP_STATUS: 201 });
  assert.ok(!JSON.stringify(metadata(f.ledger.value.leases[0])).includes('fixture-session'));
  assert.equal((await f.invoke()).status, 409); assert.equal(f.calls(), 1);
});

for (const status of [200, 201]) test(`HTTP ${status} incomplete creation contract is NETWORK_UNKNOWN with numeric status retained`, async () => {
  const f = fixture(async ({ advance }) => { advance(-100); return new Response('{}', { status }); });
  assert.equal((await f.invoke()).status, 502);
  assert.deepEqual(metadata(f.ledger.value.leases[0]), { LIVE_CREATE_RESULT: 'NETWORK_UNKNOWN', LIVE_CREATE_DURATION_MS: 0, UPSTREAM_HTTP_STATUS: status });
  assert.equal(f.ledger.value.reserved_seconds, 600); assert.equal(f.calls(), 1);
});

test('separate recovery admission cannot mutate any consumed historical ledger', async () => {
  const historical = new Map(Object.values(natural).filter(v => !/^[a-f0-9]{40}$/.test(v)).map(id => [id,
    { version: 2, reserved_seconds: 15, reconnects: 0, leases: [{ state: 'INCOMPLETE', reason: 'provider_failure', session_id: null }] }]));
  const before = structuredClone(historical);
  assert.equal(historical.has(liveVerificationConfig(recovery).smokeId), false);
  const f = fixture(async () => new Response('private', { status: 503 }));
  await f.invoke(); assert.deepEqual(historical, before);
});
