export const PROVIDER_CLOUD_CONTRACT_VERSION = "fuel-provider-cloud-evidence.v1";

export const LIVE_CLOUD_REGISTRY = Object.freeze({
  live_enabled: false,
  approved_profiles: Object.freeze([]),
});

export const Decision = Object.freeze({
  ADMIT_SIMULATED: "ADMIT_SIMULATED",
  DENY: "DENY",
  REPLAY_STATUS: "REPLAY_STATUS",
  REQUEST_MISMATCH: "REQUEST_MISMATCH",
  RESULT_EXPIRED: "RESULT_EXPIRED",
  QUOTA_UNAVAILABLE: "QUOTA_UNAVAILABLE",
  COST_UNKNOWN: "COST_UNKNOWN",
  PARTIAL: "PARTIAL",
});

export const AttemptState = Object.freeze({
  PLANNED: "PLANNED",
  RESERVED: "RESERVED",
  DISPATCH_COMMITTED: "DISPATCH_COMMITTED",
  SETTLED_KNOWN: "SETTLED_KNOWN",
  SETTLED_UNCERTAIN: "SETTLED_UNCERTAIN",
  RELEASED: "RELEASED",
});

const OPS = Object.freeze({
  OPINET_NEARBY: {
    device: new Set(["schema_version","operation","nonce","context_generation","purpose","point","accuracy_m","sample_age_ms","origin_revision","product","search_scope"]),
    provider: new Set(["katec_x","katec_y","radius","product","sort","format"]),
  },
  OPINET_DETAIL: {
    device: new Set(["schema_version","operation","nonce","context_generation","purpose","station_handles","product"]),
    provider: new Set(["uni_ids","format"]),
  },
  G3_OPERATING: {
    device: new Set(["schema_version","operation","nonce","context_generation","purpose","station_handle","product","date_scope"]),
    provider: new Set(["station_id","product","date_scope"]),
  },
  G4_TRANSFORM: {
    device: new Set(["schema_version","operation","nonce","context_generation","purpose","station_handle","address_or_crs_tuple"]),
    provider: new Set(["address_or_crs_tuple"]),
  },
  G6_ROUTE: {
    device: new Set(["schema_version","operation","nonce","context_generation","purpose","origin","heading","origin_age_ms","station_ingress","station_egress","final_destination","remaining_stops","route_options","pair_revision"]),
    provider: new Set(["origin","destination","waypoints","route_options","departure_context"]),
  },
  STATUS: {
    device: new Set(["schema_version","operation","nonce","context_generation","purpose","request_handle"]),
    provider: new Set([]),
  },
});

const FORBIDDEN_FIELDS = new Set([
  "transcript","raw_audio","audio","user_range","knsdk_state","full_sdk_object","travelled_trace",
  "provider_url","provider_headers","provider_key","certkey","secret_arn","authorization",
  "retry_policy","billing_count","raw_provider_response","model_payload","route_history",
]);

const RIGHTS_ACTIONS = ["commercial","display","cache","derived","join","redistribution","retention"];
const SAFE_REASONS = new Set([
  "PROVIDER_DISABLED","AUTH_REQUIRED","REPLAY_REJECTED","REQUEST_MISMATCH","PURPOSE_DENIED",
  "RIGHTS_UNKNOWN","ENTITLEMENT_UNKNOWN","INPUT_LIMIT","FANOUT_LIMIT","QUOTA_UNAVAILABLE",
  "QUOTA_EXHAUSTED","ATTEMPT_UNCERTAIN","CIRCUIT_OPEN","PROVIDER_TIMEOUT","PROVIDER_SCHEMA",
  "CACHE_EXPIRED","EVIDENCE_STALE","COST_UNKNOWN","CONTEXT_CHANGED","RESULT_EXPIRED",
  "RIGHTS_DENIED","RETENTION_UNAPPROVED","LIVE_REGISTRY_EMPTY","AUTH_INVALID","TERMS_REVOKED",
]);

function plain(v){ return v!==null && typeof v==="object" && !Array.isArray(v); }
function uniq(a){ return [...new Set(a)]; }
function safeReason(r){ return SAFE_REASONS.has(r)?r:"PROVIDER_SCHEMA"; }
function deny(reason, extra={}) {
  return {
    contract_version: PROVIDER_CLOUD_CONTRACT_VERSION,
    decision: Decision.DENY,
    dispatch_allowed: false,
    execution_authorized: false,
    reasons: [safeReason(reason)],
    ...extra,
  };
}
function admitted(extra={}) {
  return {
    contract_version: PROVIDER_CLOUD_CONTRACT_VERSION,
    decision: Decision.ADMIT_SIMULATED,
    dispatch_allowed: false,
    execution_authorized: false,
    reasons: [],
    ...extra,
  };
}
function depth(value, level=0){
  if(level>64) return level;
  if(Array.isArray(value)) return value.reduce((m,v)=>Math.max(m,depth(v,level+1)),level);
  if(plain(value)) return Object.values(value).reduce((m,v)=>Math.max(m,depth(v,level+1)),level);
  return level;
}
function stringTooLong(value,max){
  if(typeof value==="string") return [...value].length>max;
  if(Array.isArray(value)) return value.some(v=>stringTooLong(v,max));
  if(plain(value)) return Object.values(value).some(v=>stringTooLong(v,max));
  return false;
}
function arrayTooLong(value,max){
  if(Array.isArray(value)){
    if(value.length>max) return true;
    return value.some(v=>arrayTooLong(v,max));
  }
  if(plain(value)) return Object.values(value).some(v=>arrayTooLong(v,max));
  return false;
}
function containsForbidden(value){
  if(!plain(value)) return false;
  for(const [k,v] of Object.entries(value)){
    if(FORBIDDEN_FIELDS.has(k)) return true;
    if(plain(v)&&containsForbidden(v)) return true;
    if(Array.isArray(v)&&v.some(x=>plain(x)&&containsForbidden(x))) return true;
  }
  return false;
}
function stable(value){
  if(Array.isArray(value)) return "["+value.map(stable).join(",")+"]";
  if(plain(value)) return "{"+Object.keys(value).sort().map(k=>JSON.stringify(k)+":"+stable(value[k])).join(",")+"}";
  return JSON.stringify(value);
}
export function opaqueCommitment(value, keyedAlias="test-key-alias"){
  const s=keyedAlias+"|"+stable(value);
  let h=2166136261;
  for(let i=0;i<s.length;i++){ h^=s.charCodeAt(i); h=Math.imul(h,16777619); }
  return "kc:"+((h>>>0).toString(16).padStart(8,"0"));
}

export function projectDeviceRequest(input, limits){
  if(!plain(input)) return deny("PROVIDER_SCHEMA");
  const op=OPS[input.operation];
  if(!op) return deny("PROVIDER_SCHEMA");
  const keys=Object.keys(input);
  if(keys.some(k=>FORBIDDEN_FIELDS.has(k))) return deny("PROVIDER_SCHEMA");
  if(keys.some(k=>!op.device.has(k))) return deny("PROVIDER_SCHEMA");
  if(containsForbidden(input)) return deny("PROVIDER_SCHEMA");
  if(!plain(limits) || !Number.isInteger(limits.max_bytes) || !Number.isInteger(limits.max_depth) || !Number.isInteger(limits.max_array) || !Number.isInteger(limits.max_string)){
    return deny("INPUT_LIMIT");
  }
  const bytes=Buffer.byteLength(JSON.stringify(input));
  if(bytes>limits.max_bytes || depth(input)>limits.max_depth || stringTooLong(input,limits.max_string) || arrayTooLong(input,limits.max_array)){
    return deny("INPUT_LIMIT");
  }
  if(!input.purpose) return deny("PURPOSE_DENIED");
  const projected={};
  for(const key of op.device) if(key in input) projected[key]=input[key];
  return admitted({operation:input.operation,device_projection:projected});
}

export function buildProviderProjection(operation, normalized){
  const op=OPS[operation];
  if(!op) return deny("PROVIDER_SCHEMA");
  const projected={};
  for(const k of op.provider) if(k in normalized) projected[k]=normalized[k];
  return admitted({operation,provider_projection:projected});
}

export function validatePurposeConsent({purposeProfile,userAllowed=true}){
  if(!plain(purposeProfile) || purposeProfile.approved!==true) return deny("PURPOSE_DENIED");
  if(userAllowed!==true) return deny("PURPOSE_DENIED",{preserve_existing_navigation:true});
  return admitted({purpose_profile_version:purposeProfile.version??null});
}

export function validateAuthProof(proof, expected){
  if(!plain(proof) || proof.static_dev_token===true) return deny("AUTH_REQUIRED");
  const fields=["issuer","audience","signature_valid","not_expired","scope","principal","session","method","path","body_commitment","nonce","context_generation"];
  if(fields.some(k=>proof[k]==null)) return deny("AUTH_INVALID");
  if(
    proof.issuer!==expected.issuer || proof.audience!==expected.audience ||
    proof.signature_valid!==true || proof.not_expired!==true ||
    proof.scope!==expected.scope || proof.principal!==expected.principal ||
    proof.session!==expected.session || proof.method!==expected.method ||
    proof.path!==expected.path || proof.body_commitment!==expected.body_commitment ||
    proof.nonce!==expected.nonce || proof.context_generation!==expected.context_generation
  ) return deny("AUTH_INVALID");
  return admitted({principal_alias:expected.principal,session_alias:expected.session});
}

export function validatePinnedTransport(request, policy){
  if(!plain(policy) || policy.approved!==true) return deny("PROVIDER_DISABLED");
  if(!plain(request)) return deny("PROVIDER_SCHEMA");
  if(request.client_supplied_url || request.client_supplied_headers || request.client_supplied_secret_ref) return deny("PROVIDER_SCHEMA");
  if(request.scheme!=="https" || request.redirected===true || request.host!==policy.host || request.port!==443) return deny("PROVIDER_SCHEMA");
  if(request.private_address===true || request.loopback===true || request.link_local===true || request.dns_rebinding===true) return deny("PROVIDER_SCHEMA");
  return admitted({endpoint_alias:policy.endpoint_alias});
}

export function evaluateRights(rights, action, nowEpochMs){
  if(!plain(rights) || rights.approved!==true || rights.revoked===true) return deny("RIGHTS_UNKNOWN");
  if(Number.isFinite(rights.valid_until_epoch_ms) && nowEpochMs>=rights.valid_until_epoch_ms) return deny("TERMS_REVOKED");
  if(!RIGHTS_ACTIONS.includes(action)) return deny("RIGHTS_UNKNOWN");
  const state=rights.permissions?.[action];
  if(state==="ALLOWED") return admitted({rights_profile_version:rights.version??null});
  if(state==="DENIED") return deny("RIGHTS_DENIED");
  return deny("RIGHTS_UNKNOWN");
}

export function evaluateEntitlement(entitlement, operation){
  if(!plain(entitlement) || entitlement.approved!==true || entitlement.revoked===true) return deny("ENTITLEMENT_UNKNOWN");
  if(!Array.isArray(entitlement.operations) || !entitlement.operations.includes(operation)) return deny("ENTITLEMENT_UNKNOWN");
  if(entitlement.reset_semantics_known!==true || entitlement.failure_accounting_known!==true) return deny("ENTITLEMENT_UNKNOWN");
  return admitted({entitlement_epoch:entitlement.epoch});
}

export function sanitizeDiagnostic(input={}){
  const reason=safeReason(input.reason??"PROVIDER_SCHEMA");
  return {
    event: typeof input.event==="string"?input.event.slice(0,64):"PROVIDER_EVENT",
    operation: typeof input.operation==="string"?input.operation.slice(0,64):null,
    environment: typeof input.environment==="string"?input.environment.slice(0,32):null,
    logical_request_id: typeof input.logical_request_id==="string"?input.logical_request_id.slice(0,80):null,
    session_ref: typeof input.session_ref==="string"?input.session_ref.slice(0,80):null,
    policy_epoch: typeof input.policy_epoch==="string"?input.policy_epoch.slice(0,64):null,
    reason,
    attempt_index: Number.isInteger(input.attempt_index)?input.attempt_index:null,
    reserved_units: Number.isInteger(input.reserved_units)?input.reserved_units:null,
    attempted_units: Number.isInteger(input.attempted_units)?input.attempted_units:null,
    settled_units: Number.isInteger(input.settled_units)?input.settled_units:null,
    cache_outcome: ["HIT","MISS","BYPASS",null].includes(input.cache_outcome)?input.cache_outcome:null,
    cost_status: ["KNOWN","ESTIMATED_WITH_APPROVED_BOUND","UNKNOWN","PENDING_RECONCILIATION","PARTIAL",null].includes(input.cost_status)?input.cost_status:null,
  };
}

export function lowCardinalityMetricLabels(input={}){
  return {
    provider_alias: typeof input.provider_alias==="string"?input.provider_alias.slice(0,40):null,
    endpoint_alias: typeof input.endpoint_alias==="string"?input.endpoint_alias.slice(0,40):null,
    outcome: typeof input.outcome==="string"?input.outcome.slice(0,40):null,
    environment: typeof input.environment==="string"?input.environment.slice(0,20):null,
  };
}

export class FakeReplayStore {
  constructor(){ this.map=new Map(); this.available=true; }
  checkAndPut({key,commitment,session,principal,status="PENDING"}){
    if(!this.available) return {ok:false,reason:"REPLAY_REJECTED"};
    const old=this.map.get(key);
    if(!old){ const rec={commitment,session,principal,status}; this.map.set(key,rec); return {ok:true,state:"NEW",record:rec}; }
    if(old.commitment!==commitment) return {ok:false,reason:"REQUEST_MISMATCH"};
    if(old.session!==session || old.principal!==principal) return {ok:false,reason:"REPLAY_REJECTED"};
    return {ok:true,state:"DUPLICATE",record:old};
  }
  complete(key,resultRetained=true){ const r=this.map.get(key); if(r){r.status="COMPLETE";r.result_retained=resultRetained;} }
}

export function replayDecision(store,args){
  if(!store?.available) return deny("REPLAY_REJECTED");
  const r=store.checkAndPut(args);
  if(!r.ok) return r.reason==="REQUEST_MISMATCH"
    ? {...deny("REQUEST_MISMATCH"),decision:Decision.REQUEST_MISMATCH}
    : deny("REPLAY_REJECTED");
  if(r.state==="DUPLICATE"){
    if(r.record.status==="COMPLETE" && r.record.result_retained===false) return {...deny("RESULT_EXPIRED"),decision:Decision.RESULT_EXPIRED};
    return {
      contract_version:PROVIDER_CLOUD_CONTRACT_VERSION,decision:Decision.REPLAY_STATUS,
      dispatch_allowed:false,execution_authorized:false,reasons:[],status:r.record.status,
    };
  }
  return admitted({replay_state:"NEW"});
}

export class FakeQuotaLedger {
  constructor(){ this.windows=new Map(); this.attempts=new Map(); this.available=true; this.ownerCounter=0; }
  configureWindow(key,{remaining,reset_known=true,timezone_known=true,burst_known=true,external_usage_known=true,money_remaining=null}){
    this.windows.set(key,{remaining,reset_known,timezone_known,burst_known,external_usage_known,money_remaining});
  }
  reserve({attempt_id,window_key,units,money_bound=0,session_budget=null,session_used=0,owner=null}){
    if(!this.available) return {ok:false,reason:"QUOTA_UNAVAILABLE"};
    if(this.attempts.has(attempt_id)) return {ok:true,duplicate:true,attempt:this.attempts.get(attempt_id)};
    const w=this.windows.get(window_key);
    if(!w || !w.reset_known || !w.timezone_known || !w.burst_known || !w.external_usage_known) return {ok:false,reason:"QUOTA_UNAVAILABLE"};
    if(!Number.isInteger(units)||units<0 || !Number.isFinite(money_bound)||money_bound<0) return {ok:false,reason:"QUOTA_UNAVAILABLE"};
    if(w.remaining<units) return {ok:false,reason:"QUOTA_EXHAUSTED"};
    if(w.money_remaining!=null && w.money_remaining<money_bound) return {ok:false,reason:"COST_UNKNOWN"};
    if(session_budget!=null && session_used+money_bound>session_budget) return {ok:false,reason:"COST_UNKNOWN"};
    w.remaining-=units;
    if(w.money_remaining!=null) w.money_remaining-=money_bound;
    const attempt={attempt_id,window_key,units,money_bound,state:AttemptState.RESERVED,owner:owner??("owner-"+(++this.ownerCounter)),fence:this.ownerCounter,settled:false};
    this.attempts.set(attempt_id,attempt);
    return {ok:true,attempt};
  }
  dispatchCommit(attempt_id,owner){
    const a=this.attempts.get(attempt_id);
    if(!a || a.owner!==owner || a.state!==AttemptState.RESERVED) return {ok:false,reason:"ATTEMPT_UNCERTAIN"};
    a.state=AttemptState.DISPATCH_COMMITTED;
    return {ok:true,attempt:a};
  }
  settleKnown(attempt_id,{charged_units,cost_amount_decimal=null}={}){
    const a=this.attempts.get(attempt_id);
    if(!a) return {ok:false};
    if(a.settled) return {ok:true,duplicate:true,attempt:a};
    a.state=AttemptState.SETTLED_KNOWN;a.settled=true;a.charged_units=charged_units;a.cost_amount_decimal=cost_amount_decimal;
    return {ok:true,attempt:a};
  }
  settleUncertain(attempt_id){
    const a=this.attempts.get(attempt_id);
    if(!a) return {ok:false};
    if(a.settled) return {ok:true,duplicate:true,attempt:a};
    a.state=AttemptState.SETTLED_UNCERTAIN;a.settled=true;return {ok:true,attempt:a};
  }
  release(attempt_id,owner){
    const a=this.attempts.get(attempt_id), w=a?this.windows.get(a.window_key):null;
    if(!a || a.owner!==owner || a.state!==AttemptState.RESERVED) return {ok:false,reason:"ATTEMPT_UNCERTAIN"};
    a.state=AttemptState.RELEASED;
    if(w){w.remaining+=a.units;if(w.money_remaining!=null)w.money_remaining+=a.money_bound;}
    return {ok:true,attempt:a};
  }
}

export function reservePlanAtomically(ledger,plan){
  if(!ledger?.available) return deny("QUOTA_UNAVAILABLE");
  const reservations=[];
  for(const item of plan){
    const r=ledger.reserve(item);
    if(!r.ok){
      for(const prev of reservations) ledger.release(prev.attempt.attempt_id,prev.attempt.owner);
      return deny(r.reason);
    }
    reservations.push(r);
  }
  return admitted({reservations:reservations.map(r=>({attempt_id:r.attempt.attempt_id,units:r.attempt.units,money_bound:r.attempt.money_bound}))});
}

export function handleCrashState(ledger,attempt_id,phase){
  const a=ledger.attempts.get(attempt_id);
  if(!a) return deny("ATTEMPT_UNCERTAIN");
  if(phase==="BEFORE_DISPATCH_COMMIT" && a.state===AttemptState.RESERVED) return {action:"RELEASE_ALLOWED",execution_authorized:false};
  if([AttemptState.DISPATCH_COMMITTED,AttemptState.SETTLED_UNCERTAIN].includes(a.state)) return {action:"HOLD_UNCERTAIN",execution_authorized:false,reasons:["ATTEMPT_UNCERTAIN"]};
  return {action:"RECONCILE",execution_authorized:false,reasons:["ATTEMPT_UNCERTAIN"]};
}

export function planRetry({retryProfile,previousAttempt,nowEpochMs}){
  if(!plain(retryProfile)||retryProfile.approved!==true) return deny("CIRCUIT_OPEN");
  if(!Number.isInteger(retryProfile.max_total_attempts)||retryProfile.max_total_attempts<1) return deny("CIRCUIT_OPEN");
  if(previousAttempt.index>=retryProfile.max_total_attempts) return deny("CIRCUIT_OPEN");
  if(nowEpochMs>=retryProfile.deadline_epoch_ms) return deny("CIRCUIT_OPEN");
  if(previousAttempt.error_class==="AUTH" || previousAttempt.error_class==="RIGHTS" || previousAttempt.error_class==="SCHEMA") return deny("CIRCUIT_OPEN");
  return admitted({retry_index:previousAttempt.index+1,new_reservation_required:true});
}

export function planHalfOpenProbe({circuit,probeAlreadyReserved=false}){
  if(circuit!=="HALF_OPEN") return deny("CIRCUIT_OPEN");
  if(probeAlreadyReserved) return deny("CIRCUIT_OPEN");
  return admitted({single_probe:true,new_reservation_required:true});
}

export function planFanout({discovery=0,detail=0,local_search=0,transform=0,operating=0,baseline=0,via=0,refresh_generations=1,max_candidates,limits}){
  const vals=[discovery,detail,local_search,transform,operating,baseline,via,refresh_generations,max_candidates];
  if(vals.some(v=>!Number.isInteger(v)||v<0) || !plain(limits)) return deny("FANOUT_LIMIT");
  if(via>max_candidates || max_candidates>limits.max_candidates) return deny("FANOUT_LIMIT");
  const route_calls=(baseline+via)*refresh_generations;
  if(route_calls>limits.max_route_calls || detail>limits.max_detail_calls || discovery>limits.max_discovery_calls) return deny("FANOUT_LIMIT");
  return admitted({
    vector:{DISCOVERY:discovery,DETAIL:detail,LOCAL_SEARCH:local_search,TRANSFORM:transform,OPERATING:operating,ROUTE_BASELINE:baseline*refresh_generations,ROUTE_VIA:via*refresh_generations},
    partial_domain: via<max_candidates,
  });
}

export function costRecord({components,aws_components=[]}){
  let known=0; let anyUnknown=false; let anyPending=false;
  const out=[];
  for(const c of [...components,...aws_components]){
    if(!plain(c) || !["KNOWN","UNKNOWN","PENDING_RECONCILIATION","ESTIMATED_WITH_APPROVED_BOUND"].includes(c.status)){anyUnknown=true;continue;}
    out.push({meter:c.meter,status:c.status,amount_decimal:c.amount_decimal??null,currency:c.currency??null,units:c.units??null});
    if(c.status==="KNOWN" && c.amount_decimal!=null) known+=Number(c.amount_decimal);
    else if(c.status==="UNKNOWN") anyUnknown=true;
    else if(c.status==="PENDING_RECONCILIATION") anyPending=true;
  }
  const status=anyUnknown?"PARTIAL":anyPending?"PENDING_RECONCILIATION":"KNOWN";
  return {status,known_subtotal_decimal:String(known),components:out,total_decimal:status==="KNOWN"?String(known):null,execution_authorized:false};
}

export function meterEvent(input){
  return {
    event_id: input.event_id,
    logical_request_id: input.logical_request_id,
    attempt_id: input.attempt_id,
    provider_alias: input.provider_alias,
    endpoint_alias: input.endpoint_alias,
    quota_units_reserved: input.quota_units_reserved??0,
    quota_units_charged: input.quota_units_charged??null,
    quota_units_uncertain: input.quota_units_uncertain??null,
    billable_units: input.billable_units??null,
    billing_status: input.billing_status??"UNKNOWN",
    cache_outcome: input.cache_outcome??"MISS",
    retry_index: input.retry_index??0,
    duration_ms: input.duration_ms??null,
  };
}

export function evaluateCacheEntry(entry,{nowEpochMs,rightsProfile,currentPartitions,currentRevisions}){
  if(!plain(entry)) return deny("CACHE_EXPIRED");
  if(!plain(rightsProfile)||rightsProfile.approved!==true||rightsProfile.permissions?.cache!=="ALLOWED") return deny("RIGHTS_UNKNOWN");
  if(entry.partition_provider!==currentPartitions.provider || entry.partition_account!==currentPartitions.account || entry.partition_terms!==currentPartitions.terms || entry.partition_product!==currentPartitions.product) return deny("CONTEXT_CHANGED");
  if(nowEpochMs>=entry.application_expiry_epoch_ms || nowEpochMs>=entry.evidence_expiry_epoch_ms || nowEpochMs>=entry.rights_expiry_epoch_ms) return deny("CACHE_EXPIRED");
  if(entry.identity_revision!==currentRevisions.identity || entry.route_revision!==currentRevisions.route || entry.price_revision!==currentRevisions.price) return deny("CONTEXT_CHANGED");
  if(entry.source_time_known!==true) return deny("EVIDENCE_STALE");
  return admitted({cache_hit:true,upstream_attempts:0});
}

export function retentionDecision({policy,record,nowEpochMs,withdrawn=false}){
  if(!plain(policy)||policy.approved!==true) return deny("RETENTION_UNAPPROVED");
  if(withdrawn && record.category==="ELIGIBLE_LINK") return {action:"DELETE_NOW",accessible:false,execution_authorized:false};
  if(nowEpochMs>=record.application_expiry_epoch_ms) return {action:"BLOCK_ACCESS_AND_PURGE",accessible:false,execution_authorized:false};
  return {action:"RETAIN_UNTIL_APPROVED_HORIZON",accessible:true,execution_authorized:false};
}

export function providerFailureIsolation({activeNavigation,providerFailure}){
  return {
    fuel_enrichment_active:false,
    pending_fuel_consent_valid:false,
    navigation_command: activeNavigation ? "NO_MUTATION" : "NONE",
    provider_failure:providerFailure,
    execution_authorized:false,
  };
}

export function qualifyAdmission({
  live=false,
  allowSynthetic=false,
  auth,
  purpose,
  rights,
  entitlement,
  quota,
  cost,
  retention,
}){
  if(live && LIVE_CLOUD_REGISTRY.live_enabled!==true) return deny("LIVE_REGISTRY_EMPTY");
  if(!live && !allowSynthetic) return deny("PROVIDER_DISABLED");
  for(const check of [auth,purpose,rights,entitlement,quota,retention]){
    if(check?.decision!==Decision.ADMIT_SIMULATED) return deny(check?.reasons?.[0]??"PROVIDER_DISABLED");
  }
  if(cost?.status==="PARTIAL" || cost?.status==="UNKNOWN") return {...deny("COST_UNKNOWN"),decision:Decision.COST_UNKNOWN};
  return admitted({admission_only:true});
}
