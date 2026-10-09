import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { isDeepStrictEqual } from 'node:util';
import { REPAIR_VERIFICATION_ID } from '../src/live-session.mjs';

const originalId = 'ASRA-C1-20261009-ONE-SMOKE';
const state = '(?:IDLE|REQUESTING_PERMISSION|CONNECTING|CONNECTED|GREETING|LISTENING|ASSISTANT_SPEAKING|INTERRUPTED|CLOSING|CLOSED|ERROR)';
const reason = '(?:explicit_close|background|permission_lost|idle_timeout|duration_cap|network_failure|provider_closed|error)';
const transport = '(?:ice_failed|ice_disconnected|data_channel_closed|data_channel_invalid_json|local_sdp_failed|sdp_offer_failed|remote_sdp_failed)';
const number = '\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?';
const safe = new RegExp('^(?:STATE=' + state + '|TRANSPORT_FAILURE=' + transport +
  '|SESSION_STARTED MONOTONIC_MS=\\d+|FINALIZATION=(?:CONFIRMED|INCOMPLETE) REASON=' + reason +
  ' MONOTONIC_MS=\\d+(?: USAGE_SECONDS=' + number + ')?|BUDGET_FINALIZATION_REPORT=INCOMPLETE)$');
export function safeSmokeEvents(lines, sinceEpoch, processId) {
  if (!Number.isFinite(sinceEpoch) || sinceEpoch < 0 || !Number.isSafeInteger(processId) || processId <= 0) throw new Error('Invalid log boundary');
  const result = [];
  for (const line of lines) {
    const m = /^\s*(\d+\.\d+)\s+(\d+)\s+\d+\s+I\s+ASRA\.C1\s*:\s*(.*)$/.exec(line);
    if (!m || Number(m[1]) < sinceEpoch || Number(m[2]) !== processId || !safe.test(m[3])) continue;
    result.push({ epoch: Number(m[1]), metadata: m[3] });
  }
  return result;
}
export function summarizeSmoke(originalBefore, originalAfter, repairItem, events, stop) {
  if (!originalBefore || !isDeepStrictEqual(originalBefore, originalAfter)) throw new Error('Original ledger changed');
  const key = originalBefore.pk?.S;
  if (typeof key !== 'string' || !new RegExp('^[a-f0-9]{64}:' + originalId + '$').test(key)) throw new Error('Unexpected original key');
  const expectedKey = key.slice(0, 65) + REPAIR_VERIFICATION_ID;
  if (repairItem && repairItem.pk?.S !== expectedKey) throw new Error('Repair key mismatch');
  const ledger = repairItem ? JSON.parse(repairItem.data.S) : null;
  const leases = ledger?.leases;
  const started = events.filter(e => /^SESSION_STARTED /.test(e.metadata)).length;
  const confirmedLogs = events.filter(e => /^FINALIZATION=CONFIRMED REASON=explicit_close /.test(e.metadata));
  const l = Array.isArray(leases) && leases.length === 1 ? leases[0] : null;
  const seconds = typeof l?.client_reported_usage_seconds === 'number' && Number.isFinite(l.client_reported_usage_seconds) ? l.client_reported_usage_seconds : null;
  const logSeconds = confirmedLogs.length === 1 ? Number(/ USAGE_SECONDS=(\S+)$/.exec(confirmedLogs[0].metadata)?.[1]) : NaN;
  const bounds = !!l && ledger.reconnects === 0 && ledger.reserved_seconds === 120 && l.reserved_seconds === 120 &&
    Number(repairItem.version.N) === ledger.version && l.expires_at_ms - l.created_at_ms === 120000;
  const cleanLog = !events.some(e => e.metadata === 'STATE=ERROR' || /^TRANSPORT_FAILURE=|^BUDGET_FINALIZATION_REPORT=/.test(e.metadata));
  const finish = !!l && l.state === 'CONFIRMED' && l.reason === 'explicit_close' && Number.isFinite(l.finalized_at_ms) &&
    seconds !== null && seconds >= 0 && seconds <= 60 && confirmedLogs.length === 1 && logSeconds === seconds;
  const localBound = stop?.force_stop_pass === true && stop.monitor_incomplete === false &&
    Number.isFinite(stop.local_elapsed_seconds) && stop.local_elapsed_seconds >= 0 && stop.local_elapsed_seconds <= 90;
  return {
    repair_identity: REPAIR_VERIFICATION_ID, original_ledger_preserved: true,
    repair_item_present: !!repairItem, admitted_lease_count: Array.isArray(leases) ? leases.length : 0,
    session_started_event_count: started,
    ledger_state: ['ACTIVE', 'CONFIRMED', 'INCOMPLETE'].includes(l?.state) ? l.state : 'UNKNOWN',
    explicit_close_confirmed: finish, admission_bounds_pass: bounds,
    client_reported_usage_seconds: seconds, safe_metadata_clean: cleanLog, local_stop_bound_pass: localBound,
    session_accounting_pass: started === 1 && finish && bounds && cleanLog && localBound && events.some(e => e.metadata === 'STATE=CLOSED'),
    spoken_acceptance: 'USER_OBSERVATION_REQUIRED', invoice_reconciled: false,
    retry_or_relaunch_permitted: false, c2_started: false
  };
}
if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const [mode, ...paths] = process.argv.slice(2);
  if (mode === '--events') {
    console.log(JSON.stringify(safeSmokeEvents(readFileSync(0, 'utf8').split(/\r?\n/), Number(paths[0]), Number(paths[1]))));
  } else if (mode === '--summary') {
    if (paths.length !== 5) throw new Error('Summary paths required');
    console.log(JSON.stringify(summarizeSmoke(...paths.map(p => JSON.parse(readFileSync(p, 'utf8'))))));
  } else throw new Error('Unknown smoke evidence mode');
}
