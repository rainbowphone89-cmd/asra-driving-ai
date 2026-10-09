import test from 'node:test';
import assert from 'node:assert/strict';
import { createLiveService, MemoryLiveLedger, liveVerificationConfig, REPAIR_VERIFICATION_ID } from '../src/live-session.mjs';
const offer = 'v=0\r\nm=audio 9 UDP/TLS/RTP/SAVPF 111\r\nm=application 9 UDP/DTLS/SCTP webrtc-datachannel\r\n';
const original = 'ASRA-C1-20261009-ONE-SMOKE';
function fixture({ ledger = new MemoryLiveLedger(), fetchImpl, repairVerification = true } = {}) {
  let time = 1000, calls = 0;
  const service = createLiveService({ ledger, repairVerification, apiKey: 'fixture-key', devToken: 'fixture-token', now: () => time,
    fetchImpl: async (...args) => { calls++; return fetchImpl ? fetchImpl(...args) : new Response(JSON.stringify({ session: { id: 'fixture-session' }, transport: { type: 'webrtc', sdp: offer } }), { status: 201 }); } });
  const request = (nonce = 'fixture-request-0001', extra = {}, path = '/v1/live/session') => service.handle({ authorization: 'Bearer fixture-token', path, body: { sdp: offer, request_nonce: nonce, ...extra } });
  const finish = (lease, finalization, reason) => service.handle({ path: '/v1/live/session/finish', authorization: 'Bearer fixture-token', body: { request_nonce: 'fixture-request-0001', lease_id: lease.body.lease_id, finalization, reason, ...(finalization === 'CONFIRMED' ? { usage_seconds: 12 } : {}) } });
  return { ledger, request, finish, calls: () => calls, advance: () => { time += 121000; } };
}
test('only absent repair config uses original identity; invalid config fails closed', () => {
  assert.deepEqual(liveVerificationConfig({ ASRA_C1_SMOKE_ID: original }), { smokeId: original, repairVerification: false });
  assert.deepEqual(liveVerificationConfig({ ASRA_C1_SMOKE_ID: original, ASRA_C1_REPAIR_VERIFICATION_ID: REPAIR_VERIFICATION_ID }), { smokeId: REPAIR_VERIFICATION_ID, repairVerification: true });
  for (const id of ['', original, REPAIR_VERIFICATION_ID + '-2', 'client-selected']) assert.throws(() => liveVerificationConfig({ ASRA_C1_SMOKE_ID: original, ASRA_C1_REPAIR_VERIFICATION_ID: id }));
  assert.throws(() => liveVerificationConfig({ ASRA_C1_SMOKE_ID: 'other', ASRA_C1_REPAIR_VERIFICATION_ID: REPAIR_VERIFICATION_ID }));
});
test('repair reserves <=120 seconds, local lease <=75 seconds, reconnects zero; original remains 600/2', async () => {
  for (const repairVerification of [true, false]) {
    const f = fixture({ repairVerification }); const r = await f.request(); assert.equal(r.status, 201);
    assert.equal(r.body.max_duration_ms, repairVerification ? 75000 : 600000);
    assert.equal(r.body.reconnects_max, repairVerification ? 0 : 2);
    assert.equal((await f.ledger.read()).reserved_seconds, repairVerification ? 120 : 600);
  }
});
test('concurrent valid requests admit one; request-selected identity and invalid SDP do not write or pay', async () => {
  const f = fixture();
  assert.equal((await f.request(undefined, { sdp: 'invalid' })).status, 400);
  assert.equal((await f.request(undefined, { smoke_id: original })).status, 400);
  assert.equal(await f.ledger.read(), null); assert.equal(f.calls(), 0);
  const results = await Promise.all([f.request(), f.request('fixture-request-0002')]);
  assert.equal(results.filter(r => r.status === 201).length, 1); assert.equal(f.calls(), 1);
});
for (const state of ['active', 'expired', 'confirmed', 'incomplete', 'rejected', 'provider-5xx', 'unknown']) test('one-create survives new service and ' + state + '; rejected attempts preserve evidence', async () => {
  const fetchImpl = ['rejected', 'provider-5xx'].includes(state) ? async () => new Response('', { status: state === 'rejected' ? 403 : 503 }) : state === 'unknown' ? async () => { throw new Error('unknown outcome'); } : undefined;
  const f = fixture({ fetchImpl }); const first = await f.request();
  if (state === 'expired') f.advance();
  if (state === 'confirmed') await f.finish(first, 'CONFIRMED', 'explicit_close');
  if (state === 'incomplete') await f.finish(first, 'INCOMPLETE', 'network_failure');
  const before = await f.ledger.read(); const next = fixture({ ledger: f.ledger }); next.advance();
  for (const extra of [{}, { reconnect: true, previous_request_nonce: 'fixture-request-0001' }]) {
    assert.deepEqual(await next.request('fixture-request-0002', extra), { status: 409, body: { error: 'smoke_already_started' } });
  }
  assert.equal(next.calls(), 0); assert.deepEqual(await f.ledger.read(), before); assert.equal(f.calls(), 1);
});
test('reconnect cannot be first repair admission', async () => {
  const f = fixture(); assert.equal((await f.request(undefined, { reconnect: true })).body.error, 'reconnect_not_admitted');
  assert.equal(f.calls(), 0); assert.equal(await f.ledger.read(), null);
});
test('an existing repair row is never reused even if empty', async () => {
  const ledger = new MemoryLiveLedger();
  await ledger.compareAndSet(0, { version: 1, reserved_seconds: 0, reconnects: 0, leases: [] });
  const before = await ledger.read(); const f = fixture({ ledger });
  assert.equal((await f.request()).body.error, 'smoke_already_started');
  assert.equal(f.calls(), 0); assert.deepEqual(await ledger.read(), before);
});
