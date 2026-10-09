import test from 'node:test';
import assert from 'node:assert/strict';
import { safeSmokeEvents, summarizeSmoke } from '../scripts/c1-repair-smoke-evidence.mjs';
const prefix = 'a'.repeat(64) + ':';
function fixtures() {
  const original = { pk: { S: prefix + 'ASRA-C1-20261009-ONE-SMOKE' }, version: { N: '3' }, data: { S: 'original-private-evidence' } };
  const ledger = { version: 3, reconnects: 0, reserved_seconds: 120, leases: [{ nonce: 'private-nonce', lease_id: 'private-lease', session_id: 'private-provider-session', state: 'CONFIRMED', reason: 'explicit_close', created_at_ms: 1000, expires_at_ms: 121000, finalized_at_ms: 26000, reserved_seconds: 120, client_reported_usage_seconds: 25 }] };
  const item = () => ({ pk: { S: prefix + 'asra-c1-commentary-repair-20261009-v1' }, version: { N: String(ledger.version) }, data: { S: JSON.stringify(ledger) } });
  const events = [{ metadata: 'SESSION_STARTED MONOTONIC_MS=1000' }, { metadata: 'FINALIZATION=CONFIRMED REASON=explicit_close MONOTONIC_MS=26000 USAGE_SECONDS=25.0' }, { metadata: 'STATE=CLOSED' }];
  const stop = { force_stop_pass: true, monitor_incomplete: false, local_elapsed_seconds: 48 };
  return { original, ledger, item, events, stop };
}
test('safe metadata is bound to new process/device clock and excludes captions, IDs and unexpected enums', () => {
  const line = (meta, epoch = 1000.5, pid = 42) => `${epoch} ${pid} 43 I ASRA.C1: ${meta}`;
  const input = ['STATE=LISTENING', 'SESSION_STARTED MONOTONIC_MS=5', 'FINALIZATION=CONFIRMED REASON=explicit_close MONOTONIC_MS=10 USAGE_SECONDS=25.0',
    'CAPTION=private-caption', 'delegation_id=private-id', 'STATE=LISTENING raw_secret', 'STATE=NEW_STATE', 'TRANSPORT_FAILURE=private-secret',
    'FINALIZATION=CONFIRMED REASON=private-secret MONOTONIC_MS=10 USAGE_SECONDS=25'].map(v => line(v));
  input.push(line('STATE=CLOSED', 999.9), line('STATE=CLOSED', 1000.5, 41));
  const result = safeSmokeEvents(input, 1000, 42);
  assert.equal(result.length, 3); assert.equal(JSON.stringify(result).includes('private'), false);
  assert.throws(() => safeSmokeEvents(input, NaN, 42));
  assert.throws(() => safeSmokeEvents(input, 1000, 0));
});
test('single confirmed explicit close plus matching ledger is accounting evidence, never audible or invoice PASS', () => {
  const f = fixtures(); const summary = summarizeSmoke(f.original, structuredClone(f.original), f.item(), f.events, f.stop);
  assert.equal(summary.session_accounting_pass, true);
  assert.equal(summary.spoken_acceptance, 'USER_OBSERVATION_REQUIRED');
  assert.equal(summary.invoice_reconciled, false); assert.equal(summary.retry_or_relaunch_permitted, false);
  const text = JSON.stringify(summary);
  for (const secret of ['private-', prefix, 'lease_id', 'session_id']) assert.equal(text.includes(secret), false);
});
test('original ledger or fixed key mismatch aborts even with otherwise confirmed metadata', () => {
  const f = fixtures(); const after = structuredClone(f.original); after.data.S += 'changed';
  assert.throws(() => summarizeSmoke(f.original, after, f.item(), f.events, f.stop), /Original ledger changed/);
  const item = f.item(); item.pk.S = f.original.pk.S;
  assert.throws(() => summarizeSmoke(f.original, f.original, item, f.events, f.stop), /Repair key mismatch/);
});
test('duplicate sessions, reconnects, incomplete finish, mismatched usage and bound/stop failures never pass', () => {
  const cases = [f => f.events.push(f.events[0]), f => f.ledger.leases.push(structuredClone(f.ledger.leases[0])),
    f => { f.ledger.reconnects = 1; }, f => { f.ledger.leases[0].state = 'INCOMPLETE'; },
    f => { f.ledger.leases[0].reason = 'duration_cap'; }, f => { f.ledger.leases[0].client_reported_usage_seconds = 26; },
    f => { f.ledger.leases[0].client_reported_usage_seconds = 61; }, f => { f.ledger.leases[0].expires_at_ms++; },
    f => { f.ledger.reserved_seconds = 15; }, f => { f.stop.force_stop_pass = false; },
    f => { f.stop.monitor_incomplete = true; }, f => { f.stop.local_elapsed_seconds = 91; },
    f => f.events.push({ metadata: 'STATE=ERROR' }), f => f.events.push({ metadata: 'BUDGET_FINALIZATION_REPORT=INCOMPLETE' })];
  for (const mutate of cases) { const f = fixtures(); mutate(f); assert.equal(summarizeSmoke(f.original, f.original, f.item(), f.events, f.stop).session_accounting_pass, false); }
  const f = fixtures(); assert.equal(summarizeSmoke(f.original, f.original, null, [], f.stop).session_accounting_pass, false);
});
