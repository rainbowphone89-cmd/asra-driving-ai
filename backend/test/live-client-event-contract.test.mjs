import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { runInNewContext } from 'node:vm';
import { createLiveService, MemoryLiveLedger } from '../src/live-session.mjs';

// Source-expression contract checks, not Android/WebRTC runtime or physical audio tests.
// Evaluate the exact JSONObject expression shipped by NativeLiveMedia, with deterministic
// JSON builder/clock substitutes. No duplicated outgoing event implementation.
const native = readFileSync(new URL('../../app/android/app/src/main/java/com/rainbowphone89/asra/live/NativeLiveMedia.java', import.meta.url), 'utf8');
function eventExpression(method) {
  const start = native.indexOf('@Override public void ' + method + '(');
  assert.ok(start >= 0, 'missing native method');
  const end = native.indexOf('\n    @Override', start + 1);
  const body = native.slice(start, end < 0 ? undefined : end);
  const matches = [...body.matchAll(/send\((new JSONObject\(\)[\s\S]*?)\);/g)];
  assert.equal(matches.length, 1, 'expected one outgoing JSONObject expression');
  return matches[0][1];
}
function nativeEvent(method, delegationId = 'item_repair_123') {
  class JSONObject {
    static NULL = null;
    value = {};
    put(key, value) { this.value[key] = value; return this; }
  }
  const result = runInNewContext(eventExpression(method), {
    JSONObject, generation: 7, delegationId, SystemClock: { elapsedRealtime: () => 12345 },
  }, { timeout: 100 });
  return JSON.parse(JSON.stringify(result.value));
}
const offer = 'v=0\r\nm=audio 9 UDP/TLS/RTP/SAVPF 111\r\nm=application 9 UDP/DTLS/SCTP webrtc-datachannel\r\n';
function fixture() {
  const ledger = new MemoryLiveLedger(), calls = [];
  const service = createLiveService({ ledger, apiKey: 'test-key', devToken: 'test-token', now: () => 1000,
    uuid: () => 'test-lease',
    fetchImpl: async (url, init) => {
      calls.push(JSON.parse(init.body));
      return new Response(JSON.stringify({ session: { id: 'test-live' }, transport: { type: 'webrtc', sdp: offer } }), { status: 201 });
    },
  });
  const request = (body, path = '/v1/live/session') => service.handle({ path, body, authorization: 'Bearer test-token' });
  return { ledger, calls, request };
}
test('C1 repair: greeting remains session-wide instructions, never commentary', () => {
  const event = nativeEvent('greeting');
  assert.equal(event.type, 'session.instructions.append');
  assert.equal(event.delegation_id, null);
  assert.equal(event.event_id, 'asra-greeting-7');
  assert.match(event.content, /먼저 인사/);
  assert.deepEqual(Object.keys(event).sort(), ['content', 'delegation_id', 'event_id', 'type']);
});
test('C1 repair: unavailable result is spoken commentary with exact opaque delegation ID', () => {
  for (const id of ['item_repair_123', 'item_"quoted"\\opaque', 'item_한글-123']) {
    const event = nativeEvent('unavailable', id);
    assert.equal(event.type, 'session.commentary.append');
    assert.equal(event.delegation_id, id);
    assert.match(event.event_id, /^asra-unavailable-7-/);
    assert.match(event.content, /연결되지 않았/);
    assert.doesNotMatch(event.content, /잠시만|조회 중|확인 중/);
    assert.deepEqual(Object.keys(event).sort(), ['content', 'delegation_id', 'event_id', 'type']);
  }
});
test('C1 repair: provider request permits exactly greeting, spoken result and close', async () => {
  const f = fixture();
  assert.equal((await f.request({ sdp: offer, request_nonce: 'repair-contract-nonce-0001' })).status, 201);
  const session = f.calls[0].session;
  const allowlist = session.client.data_channel.allowed_client_events;
  assert.deepEqual(allowlist, ['session.instructions.append', 'session.commentary.append', 'session.close']);
  for (const method of ['greeting', 'unavailable', 'closeCommand']) assert.ok(allowlist.includes(nativeEvent(method).type));
  assert.equal(session.model, 'gpt-live-1');
  assert.deepEqual(session.delegation, { type: 'client' });
  assert.equal(session.store, false);
  assert.equal(session.tools, undefined);
  assert.equal(session.delegation.responses, undefined);
});
test('C1 repair: explicit-close restart is smoke_already_started, no extra call or ledger write', async () => {
  const f = fixture(), nonce = 'repair-contract-nonce-0001';
  const first = await f.request({ sdp: offer, request_nonce: nonce });
  assert.equal((await f.request({ request_nonce: nonce, lease_id: first.body.lease_id,
    finalization: 'CONFIRMED', reason: 'explicit_close', usage_seconds: 130 }, '/v1/live/session/finish')).status, 200);
  const before = await f.ledger.read();
  assert.deepEqual(await f.request({ sdp: offer, request_nonce: 'repair-contract-nonce-0002' }),
    { status: 409, body: { error: 'smoke_already_started' } });
  assert.equal(f.calls.length, 1);
  assert.deepEqual(await f.ledger.read(), before);
  assert.equal(before.reserved_seconds, 600);
  assert.equal(before.leases[0].client_reported_usage_seconds, 130);
});

