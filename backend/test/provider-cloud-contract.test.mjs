import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  PROVIDER_CLOUD_CONTRACT_VERSION,
  LIVE_CLOUD_REGISTRY,
  CloudDecision,
  CostStatus,
  AttemptState,
  ProviderOperation,
  projectProviderRequest,
  validateInterpreterEnvelope,
  validateProviderTarget,
  validateAuthProof,
  validateBoundProof,
  validateKeyedCommitment,
  FakeReplayStore,
  evaluatePurposeConsent,
  evaluateRights,
  evaluateEntitlement,
  inferStaticEgressRequirement,
  credentialEpochCheck,
  FakeCircuit,
  FakeAtomicQuotaLedger,
  validateQuotaProfile,
  evaluateWindowReservation,
  authorizeRetry,
  planFanout,
  evaluateCoverageAfterProviderWork,
  assessCost,
  meterProviderDataUnits,
  evaluateCacheEntry,
  invalidateFuelBundle,
  processWithdrawal,
  providerFailureIsolation,
  projectDiagnostic,
  validateMetricDimensions,
  sanitizeCloudError,
  makeOpaqueIds,
  evaluateCloudAdmission,
} from "../src/providers/provider-cloud-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";
import { LIVE_IDENTITY_REGISTRY } from "../src/providers/station-identity-contract.mjs";
import { LIVE_PRICE_REGISTRY } from "../src/providers/price-qualification-contract.mjs";
import { LIVE_DETOUR_REGISTRY } from "../src/providers/detour-contract.mjs";

const limits={
  approved:true,origin:"SYNTHETIC_TEST",
  max_body_bytes:10000,max_depth:8,max_array_items:8,max_string_chars:256,max_fanout:4,
};

function common(operation,extra={}){
  return {
    schema_version:PROVIDER_CLOUD_CONTRACT_VERSION,
    operation,nonce:"n-1",context_generation:1,purpose:"FUEL_ASSISTANCE",
    ...extra,
  };
}

function nearby(extra={}){
  return common(ProviderOperation.OPINET_NEARBY,{
    point:{lat:36.1,lon:128.1},accuracy_m:10,sample_age_ms:1000,origin_revision:"o1",
    product:"DIESEL",search_radius_m:5000,search_scope:"NEARBY",...extra,
  });
}

function detail(extra={}){
  return common(ProviderOperation.OPINET_DETAIL,{station_handles:["OPINET:1"],product:"DIESEL",...extra});
}

function operating(extra={}){
  return common(ProviderOperation.OPERATING_STATUS,{station_handle:"OPINET:1",product:"DIESEL",date_from:"2026-09-21",date_to:"2026-09-21",...extra});
}

function identity(extra={}){
  return common(ProviderOperation.IDENTITY_RESOLUTION,{
    candidate_address:{road:"A"},crs_tuple:{x:"1",y:"2",crs:"X"},station_handle:"OPINET:1",...extra
  });
}

function route(extra={}){
  return common(ProviderOperation.ROUTE_OBSERVATION,{
    origin:{lat:36.1,lon:128.1},heading:90,origin_sample_age_ms:1000,
    station_ingress:{id:"E1"},station_egress:{id:"X1"},destination:{id:"D1"},
    remaining_stops:[{id:"S1"}],route_options:{priority:"RECOMMENDED"},
    pair_revision:"p1",request_generation:1,...extra,
  });
}

const purpose={approved:true,user_decision:"ALLOW",allowed_purposes:["FUEL_ASSISTANCE"],version:"p1"};
const rights={approved:true,authority_verified:true,origin:"SYNTHETIC_TEST",revoked:false,permissions:{DISPLAY:"ALLOWED",CACHE:"ALLOWED",JOIN:"ALLOWED",REDISTRIBUTE:"DENIED"},attribution_required:false,epoch:"r1"};
const entitlement={approved:true,authority_verified:true,origin:"SYNTHETIC_TEST",issued_to_asra:true,revoked:false,allowed_operations:Object.values(ProviderOperation),epoch:"e1",ip_requirement:"UNKNOWN"};
const auth={verified:true,issuer:"iss",audience:"aud",scope:"fuel",principal:"u1",session:"s1",expires_at_epoch_ms:2000,token_type:"OIDC"};
const expectedAuth={issuer:"iss",audience:"aud",scope:"fuel",principal:"u1",session:"s1"};
const quotaProfile={approved:true,origin:"SYNTHETIC_TEST",reset_semantics_known:true,reset_timezone_known:true,failure_accounting_known:true,burst_semantics_known:true,external_usage_known:true,epoch:"q1"};
const retryProfile={approved:true,origin:"SYNTHETIC_TEST",max_total_attempts:2,retryable_errors:["TIMEOUT"]};

function admittedRequest(env=nearby()){return projectProviderRequest(env,limits,{allowSynthetic:true});}
function knownCost(amount="1"){return {status:CostStatus.KNOWN,amount_decimal:amount};}
function admission(extra={}){
  return evaluateCloudAdmission({
    allowSynthetic:true,
    requestProjection:admittedRequest(),
    purposeDecision:evaluatePurposeConsent(purpose,"FUEL_ASSISTANCE"),
    rightsDecision:evaluateRights(rights,"DISPLAY",{allowSynthetic:true}),
    entitlementDecision:evaluateEntitlement(entitlement,ProviderOperation.OPINET_NEARBY,{allowSynthetic:true}),
    authDecision:validateAuthProof(auth,expectedAuth,1000),
    replayDecision:{decision:CloudDecision.ADMITTED_OFFLINE},
    quotaDecision:validateQuotaProfile(quotaProfile,{allowSynthetic:true}),
    costDecision:knownCost(),
    retentionConfigured:true,
    ...extra,
  });
}

test("G7-T01 nearby minimum envelope carries point/product/scope only",()=>{
  const r=admittedRequest();
  assert.equal(r.decision,CloudDecision.ADMITTED_OFFLINE);
  assert.deepEqual(Object.keys(r.provider_payload).sort(),["point","product","search_radius_m","search_scope"].sort());
  assert.equal("transcript" in r.provider_payload,false);
});

test("G7-T02 detail-only request omits current point",()=>{
  const r=admittedRequest(detail());
  assert.equal("point" in r.provider_payload,false);
});

test("G7-T03 operating request carries station/product/date, not ETA",()=>{
  const r=admittedRequest(operating());
  assert.deepEqual(Object.keys(r.provider_payload).sort(),["date_from","date_to","product","station_handle"].sort());
});

test("G7-T04 identity transform has no vehicle location",()=>{
  const r=admittedRequest(identity());
  assert.equal("point" in r.provider_payload,false);
  assert.equal("origin" in r.provider_payload,false);
});

test("G7-T05 route request excludes travelled trail/full SDK object",()=>{
  const r=admittedRequest(route());
  assert.equal(r.decision,CloudDecision.ADMITTED_OFFLINE);
  assert.equal("travelled_trace" in r.provider_payload,false);
  assert.equal("full_sdk_object" in r.provider_payload,false);
});

test("G7-T06 unproven active baseline export is blocked by forbidden path field",()=>{
  assert.equal(admittedRequest(route({route_path:[1,2,3]})).decision,CloudDecision.BLOCKED);
});

test("G7-T07 provider payload in model envelope is rejected",()=>{
  assert.equal(validateInterpreterEnvelope({transcript:"hello",provider_payload:{x:1}}).decision,CloudDecision.BLOCKED);
});

test("G7-T08 transcript in provider envelope is rejected",()=>{
  assert.equal(admittedRequest(nearby({transcript:"fuel please"})).decision,CloudDecision.BLOCKED);
});

test("G7-T09 raw audio/range/KNSDK extras are rejected",()=>{
  for(const key of ["raw_audio","range_input","knsdk_state"]){
    assert.equal(admittedRequest(nearby({[key]:"x"})).decision,CloudDecision.BLOCKED);
  }
});

test("G7-T10 unknown operation/schema/extra key are rejected",()=>{
  assert.equal(admittedRequest({...nearby(),operation:"UNKNOWN"}).decision,CloudDecision.BLOCKED);
  assert.equal(admittedRequest({...nearby(),schema_version:"bad"}).decision,CloudDecision.BLOCKED);
  assert.equal(admittedRequest({...nearby(),unexpected:"x"}).decision,CloudDecision.BLOCKED);
});

test("G7-T11 missing purpose/consent profile blocks dispatch",()=>{
  assert.equal(evaluatePurposeConsent(null,"FUEL_ASSISTANCE").decision,CloudDecision.BLOCKED);
});

test("G7-T12 user denial blocks fuel but has no navigation command",()=>{
  const r=evaluatePurposeConsent({...purpose,user_decision:"DENY"},"FUEL_ASSISTANCE");
  assert.equal(r.decision,CloudDecision.BLOCKED);
  assert.equal(providerFailureIsolation().navigation_command,null);
});

test("G7-T13 client provider URL/header/key/secret fields are rejected",()=>{
  for(const key of ["provider_url","headers","api_key","secret_arn"]) assert.equal(admittedRequest(nearby({[key]:"x"})).decision,CloudDecision.BLOCKED);
});

test("G7-T14 redirect/plaintext/alternate/private target rejected",()=>{
  const ok={host:"api.example.com",endpoint_alias:"OPINET_NEARBY"};
  for(const target of [
    {scheme:"http",host:"api.example.com",ip_class:"PUBLIC"},
    {scheme:"https",host:"evil.example",ip_class:"PUBLIC"},
    {scheme:"https",host:"api.example.com",ip_class:"PRIVATE"},
    {scheme:"https",host:"api.example.com",ip_class:"PUBLIC",redirect:true},
  ]) assert.equal(validateProviderTarget(target,ok).decision,CloudDecision.BLOCKED);
});

test("G7-T15 oversize/deep/compressed/long payload is bounded",()=>{
  assert.equal(projectProviderRequest(nearby({product:"x".repeat(300)}),limits,{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
  assert.equal(projectProviderRequest({...nearby(),compressed:true},limits,{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
  const tiny={...limits,max_body_bytes:10};
  assert.equal(projectProviderRequest(nearby(),tiny,{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
});

test("G7-T16 absent/exceeded fanout policy blocks",()=>{
  assert.equal(projectProviderRequest(detail(),{...limits,max_fanout:null},{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
  assert.equal(projectProviderRequest(detail({station_handles:["1","2","3","4","5"]}),limits,{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
});

test("G7-T17 invalid auth dimensions reject",()=>{
  for(const patch of [{issuer:"x"},{audience:"x"},{verified:false},{expires_at_epoch_ms:999},{scope:"x"}]){
    assert.equal(validateAuthProof({...auth,...patch},expectedAuth,1000).decision,CloudDecision.BLOCKED);
  }
});

test("G7-T18 static DEV token is insufficient",()=>{
  assert.equal(validateAuthProof({...auth,token_type:"STATIC_DEV"},expectedAuth,1000).decision,CloudDecision.BLOCKED);
});

test("G7-T19 client principal/session claim mismatch rejected",()=>{
  assert.equal(validateAuthProof({...auth,principal:"other"},expectedAuth,1000).decision,CloudDecision.BLOCKED);
});

test("G7-T20 duplicate nonce/body yields one new reservation and status-only replay",()=>{
  const s=new FakeReplayStore();
  const req={principal:"u",session:"s",nonce:"n",body_commitment:"k1",context_generation:1,method:"POST",path:"/v1/fuel"};
  assert.equal(s.begin(req).new_reservation_allowed,true);
  const second=s.begin(req);
  assert.equal(second.new_reservation_allowed,false); assert.equal(second.status_only,true);
});

test("G7-T21 same nonce different body is REQUEST_MISMATCH",()=>{
  const s=new FakeReplayStore();
  s.begin({principal:"u",session:"s",nonce:"n",body_commitment:"a",context_generation:1,method:"POST",path:"/x"});
  assert.ok(s.begin({principal:"u",session:"s",nonce:"n",body_commitment:"b",context_generation:1,method:"POST",path:"/x"}).reasons.includes("REQUEST_MISMATCH"));
});

test("G7-T22 replay with new session/context is rejected",()=>{
  const s=new FakeReplayStore();
  s.begin({principal:"u",session:"s1",nonce:"n",body_commitment:"a",context_generation:1,method:"POST",path:"/x"});
  assert.equal(s.begin({principal:"u",session:"s2",nonce:"n",body_commitment:"a",context_generation:1,method:"POST",path:"/x"}).decision,CloudDecision.BLOCKED);
});

test("G7-T23 method/path/body proof tampering rejects",()=>{
  const expected={method:"POST",path:"/x",body_commitment:"a",nonce:"n",context_generation:1,principal:"u",session:"s"};
  assert.equal(validateBoundProof({verified:true,...expected,path:"/y"},expected).decision,CloudDecision.BLOCKED);
});

test("G7-T24 replay store unavailable blocks dispatch",()=>{
  assert.equal(new FakeReplayStore({available:false}).begin({}).decision,CloudDecision.BLOCKED);
});

test("G7-T25 self-issued rights/entitlement authority rejected",()=>{
  assert.equal(evaluateRights({approved:true,authority_verified:false,origin:"CLIENT",permissions:{DISPLAY:"ALLOWED"}},"DISPLAY",{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
  assert.equal(evaluateEntitlement({approved:true,authority_verified:false,origin:"CLIENT",issued_to_asra:true,allowed_operations:[ProviderOperation.OPINET_NEARBY]},ProviderOperation.OPINET_NEARBY,{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
});

test("G7-T26 internal and provider IDs remain distinct namespaces",()=>{
  const ids=makeOpaqueIds({logical_request_id:"lr-1",attempt_id:"a-1",session_alias:"s-1",provider_request_id:"p-9"});
  assert.equal(ids.internal_is_provider_id,false); assert.notEqual(ids.logical_request_id,ids.provider_request_id);
});

test("G7-T27 replay commitment rejects plain enumerable coordinate digest",()=>{
  assert.equal(validateKeyedCommitment({keyed:true,commitment:"abc",plain_coordinate_digest:"abc"}).decision,CloudDecision.BLOCKED);
});

test("G7-T28 cross-user cache/response partition mismatch rejected",()=>{
  const entry={provider:"P",account_alias:"A",terms_revision:"T",product:"D",basis:"B",station_incarnation:"I",app_expiry_epoch_ms:2000,rights_current:true,evidence_fresh:true};
  assert.equal(evaluateCacheEntry(entry,{...entry,account_alias:"OTHER"},1000).decision,CloudDecision.BLOCKED);
});

test("G7-T29 secret/raw error canaries do not leak",()=>{
  const out=JSON.stringify(sanitizeCloudError({code:"NETWORK_ERROR",message:"SECRET certkey=123 36.8,128.6"}));
  for(const c of ["SECRET","123","36.8","128.6"]) assert.equal(out.includes(c),false);
});

test("G7-T30 encoded/nested sensitive extras are rejected by allow-list",()=>{
  assert.equal(admittedRequest(nearby({extra:{url:"https%3A%2F%2Fevil"}})).decision,CloudDecision.BLOCKED);
});

test("G7-T31 diagnostics/metric labels exclude payload and high-cardinality IDs",()=>{
  const d=projectDiagnostic({event:"x",operation:"OP",coordinates:"36,128",station_id:"S",reason:"R"});
  assert.equal("coordinates" in d,false); assert.equal("station_id" in d,false);
  assert.equal(validateMetricDimensions({provider:"P",station_id:"S"}).decision,CloudDecision.BLOCKED);
});

test("G7-T32 public free label alone leaves rights unresolved",()=>{
  assert.equal(evaluateRights({approved:false,public_free:true},"DISPLAY").decision,CloudDecision.UNKNOWN);
});

test("G7-T33 premium fee/IP statement without issued agreement is no entitlement",()=>{
  assert.equal(evaluateEntitlement({approved:true,authority_verified:false,issued_to_asra:false,ip_requirement:"STATIC_REQUIRED",allowed_operations:[ProviderOperation.OPINET_DETAIL]},ProviderOperation.OPINET_DETAIL).decision,CloudDecision.UNKNOWN);
});

test("G7-T34 general plan without issued IP requirement does not infer NAT",()=>{
  assert.equal(inferStaticEgressRequirement({approved:true,issued_to_asra:true,ip_requirement:"UNKNOWN"}).required,false);
});

test("G7-T35 attribution-required display without attribution is blocked",()=>{
  const p={...rights,attribution_required:true,attribution_present:false};
  assert.equal(evaluateRights(p,"DISPLAY",{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
});

test("G7-T36 cache-only permission cannot authorize join/redistribution",()=>{
  const p={...rights,permissions:{CACHE:"ALLOWED",JOIN:"UNKNOWN",REDISTRIBUTE:"DENIED"}};
  assert.equal(evaluateRights(p,"JOIN",{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
  assert.equal(evaluateRights(p,"REDISTRIBUTE",{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
});

test("G7-T37 revoked rights invalidate access/cache",()=>{
  assert.equal(evaluateRights({...rights,revoked:true},"CACHE",{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
  assert.equal(invalidateFuelBundle({active:true,consent_valid:true},"RIGHTS_REVOKED").active,false);
});

test("G7-T38 wrong tariff/provider component yields COST_UNKNOWN",()=>{
  assert.equal(assessCost([{status:CostStatus.UNKNOWN,amount_decimal:null}]).status,CostStatus.UNKNOWN);
});

test("G7-T39 credential rotation epoch blocks stale warm worker",()=>{
  assert.equal(credentialEpochCheck("old","new").decision,CloudDecision.BLOCKED);
});

test("G7-T40 revoked credential opens circuit and no previous-key fallback",()=>{
  const c=new FakeCircuit(); c.open("AUTH_DENIED");
  assert.equal(c.state,"OPEN"); assert.equal(credentialEpochCheck("x","x",true).decision,CloudDecision.BLOCKED);
});

test("G7-T41 key change cannot reset parent quota counter",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{DETAIL:2},sessionLimit:10,moneyLimitMinor:100});
  l.reserve({attempt_id:"a1",owner:"w",session_id:"s",units:{DETAIL:1},money_minor:0});
  l.reserve({attempt_id:"a2",owner:"w",session_id:"s",units:{DETAIL:1},money_minor:0});
  assert.equal(l.reserve({attempt_id:"a3",owner:"w",session_id:"s",units:{DETAIL:1},money_minor:0,key_alias:"new"}).decision,CloudDecision.BLOCKED);
});

test("G7-T42 competing last-unit reservations admit at most one",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{DETAIL:1}});
  assert.equal(l.reserve({attempt_id:"a1",owner:"w1",session_id:"s",units:{DETAIL:1}}).decision,CloudDecision.ADMITTED_OFFLINE);
  assert.equal(l.reserve({attempt_id:"a2",owner:"w2",session_id:"s",units:{DETAIL:1}}).decision,CloudDecision.BLOCKED);
});

test("G7-T43 account+endpoint+session+money reservation is all-or-nothing",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:2,B:2},sessionLimit:2,moneyLimitMinor:5});
  const before=l.snapshot();
  const r=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:2,B:1},money_minor:1});
  assert.equal(r.decision,CloudDecision.BLOCKED);
  assert.deepEqual(l.snapshot().accountUsed,before.accountUsed);
});

test("G7-T44 reservation store timeout blocks blind send",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:1},available:false});
  assert.equal(l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}}).decision,CloudDecision.BLOCKED);
});

test("G7-T45 two workers same attempt have single fenced owner",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:2}});
  const a=l.reserve({attempt_id:"a",owner:"w1",session_id:"s",units:{A:1}});
  assert.equal(a.decision,CloudDecision.ADMITTED_OFFLINE);
  assert.equal(l.reserve({attempt_id:"a",owner:"w2",session_id:"s",units:{A:1}}).decision,CloudDecision.BLOCKED);
});

test("G7-T46 crash before dispatch can release only proved unsent/fenced reservation",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:1}});
  const a=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  assert.equal(l.releaseUndispatched("a",a.fence_token,true).attempt_state,AttemptState.RELEASED);
});

test("G7-T47 dispatch commit before network becomes uncertain on crash with no refund",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:1}});
  const a=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  l.dispatchCommit("a",a.fence_token);
  assert.equal(l.settleUncertain("a").attempt_state,AttemptState.SETTLED_UNCERTAIN);
  assert.equal(l.accountUsed.get("default|A"),1);
});

test("G7-T48 timeout after send is uncertain and not replay-reserved",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:2}});
  const a=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  l.dispatchCommit("a",a.fence_token); l.settleUncertain("a");
  assert.equal(l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}}).duplicate,true);
});

test("G7-T49 duplicate settlement is idempotent with no double credit",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:1}});
  const a=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  l.dispatchCommit("a",a.fence_token);
  assert.equal(l.settleKnown("a",1).idempotent,false);
  assert.equal(l.settleKnown("a",1).idempotent,true);
  assert.equal(l.accountUsed.get("default|A"),1);
});

test("G7-T50 cancel reserved releases, dispatched becomes uncertain",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:2}});
  const a=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  assert.equal(l.cancel("a",a.fence_token).attempt_state,AttemptState.RELEASED);
  const b=l.reserve({attempt_id:"b",owner:"w",session_id:"s",units:{A:1}});
  l.dispatchCommit("b",b.fence_token);
  assert.equal(l.cancel("b",b.fence_token).attempt_state,AttemptState.SETTLED_UNCERTAIN);
});

test("G7-T51 lease expiry on dispatched/uncertain attempt does not refund",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:1}});
  const a=l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  l.dispatchCommit("a",a.fence_token);
  assert.equal(l.leaseExpired("a").attempt_state,AttemptState.SETTLED_UNCERTAIN);
  assert.equal(l.accountUsed.get("default|A"),1);
});

test("G7-T52 cold restart preserves ledger but no sensitive payload state",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:2}});
  l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}});
  const restarted=new FakeAtomicQuotaLedger({accountLimits:{A:2},snapshot:l.snapshot()});
  assert.equal(restarted.accountUsed.get("default|A"),1);
  assert.equal(JSON.stringify(restarted.snapshot()).includes("36.1"),false);
});

test("G7-T53 unknown reset/timezone/burst/external use blocks quota profile",()=>{
  for(const key of ["reset_semantics_known","reset_timezone_known","burst_semantics_known","external_usage_known"]){
    assert.equal(validateQuotaProfile({...quotaProfile,[key]:false},{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
  }
});

test("G7-T54 attempt straddling reset requires conservative all-window policy",()=>{
  assert.equal(evaluateWindowReservation({straddles_reset:true},{straddle_policy:"BLOCK"}).decision,CloudDecision.BLOCKED);
  assert.equal(evaluateWindowReservation({straddles_reset:true},{straddle_policy:"RESERVE_ALL_POSSIBLE_WINDOWS"}).decision,CloudDecision.ADMITTED_OFFLINE);
});

test("G7-T55 unknown shared SDK/direct use means no assumed free quota",()=>{
  assert.equal(validateQuotaProfile({...quotaProfile,external_usage_known:false},{allowSynthetic:true}).decision,CloudDecision.UNKNOWN);
});

test("G7-T56 quota exhausted/provider 429 stops fanout and opens circuit",()=>{
  const l=new FakeAtomicQuotaLedger({accountLimits:{A:0}});
  assert.equal(l.reserve({attempt_id:"a",owner:"w",session_id:"s",units:{A:1}}).decision,CloudDecision.BLOCKED);
  const c=new FakeCircuit(); c.open("RATE_LIMITED"); assert.equal(c.state,"OPEN");
});

test("G7-T57 implicit library retry without policy is forbidden",()=>{
  assert.equal(authorizeRetry({retryProfile:null,previousAttemptCount:1,nowEpochMs:1,deadlineEpochMs:10,errorCode:"TIMEOUT"},{allowSynthetic:true}).decision,CloudDecision.BLOCKED);
});

test("G7-T58 bounded authorized retry requires new reservation",()=>{
  const r=authorizeRetry({retryProfile,previousAttemptCount:1,nowEpochMs:1,deadlineEpochMs:10,errorCode:"TIMEOUT"},{allowSynthetic:true});
  assert.equal(r.requires_new_reservation,true);
});

test("G7-T59 half-open probes are single-owner",()=>{
  const c=new FakeCircuit(); c.halfOpen();
  assert.equal(c.reserveProbe("w1").decision,CloudDecision.ADMITTED_OFFLINE);
  assert.equal(c.reserveProbe("w2").decision,CloudDecision.BLOCKED);
});

test("G7-T60 baseline plus N vias and refresh reserves exact endpoint vector",()=>{
  const r=planFanout({via_count:3,refresh_generations:1,candidate_cap:3});
  assert.equal(r.reservation_vector.ROUTE_BASELINE,2);
  assert.equal(r.reservation_vector.ROUTE_VIA,6);
});

test("G7-T61 provider billing data units are separate from HTTP attempt count",()=>{
  const r=meterProviderDataUnits({http_attempts:1,billable_units:5,billable_unit_known:true});
  assert.equal(r.http_attempts,1); assert.equal(r.billable_units,5);
});

test("G7-T62 candidate cap/partial failures mark coverage incomplete",()=>{
  assert.equal(evaluateCoverageAfterProviderWork({candidate_cap_applied:true}).complete,false);
  assert.equal(evaluateCoverageAfterProviderWork({detail_failures:1}).complete,false);
  assert.equal(evaluateCoverageAfterProviderWork({route_failures:1}).complete,false);
});

test("G7-T63 missing fee is UNKNOWN not zero",()=>{
  const r=assessCost([{status:CostStatus.UNKNOWN,amount_decimal:null}]);
  assert.equal(r.status,CostStatus.UNKNOWN); assert.equal(r.amount_decimal,null);
});

test("G7-T64 known subtotal plus unknown component is PARTIAL",()=>{
  const r=assessCost([knownCost("1.25"),{status:CostStatus.UNKNOWN,amount_decimal:null}]);
  assert.equal(r.status,CostStatus.PARTIAL); assert.equal(r.known_subtotal_decimal,"1.25");
});

test("G7-T65 cache hit has zero upstream attempts but AWS cost can remain",()=>{
  const entry={provider:"P",account_alias:"A",terms_revision:"T",product:"D",basis:"B",station_incarnation:"I",app_expiry_epoch_ms:2000,rights_current:true,evidence_fresh:true};
  const r=evaluateCacheEntry(entry,{...entry},1000);
  assert.equal(r.upstream_attempts,0);
  assert.equal(assessCost([{status:CostStatus.UNKNOWN,amount_decimal:null}]).status,CostStatus.UNKNOWN);
});

test("G7-T66 stale cache/refetch never resets evidence freshness",()=>{
  const entry={provider:"P",account_alias:"A",terms_revision:"T",product:"D",basis:"B",station_incarnation:"I",app_expiry_epoch_ms:2000,rights_current:true,evidence_fresh:false,retrieved_at:1999};
  assert.ok(evaluateCacheEntry(entry,{...entry},1000).reasons.includes("EVIDENCE_STALE"));
});

test("G7-T67 identity/route/price revision refresh invalidates bound consent",()=>{
  for(const e of ["IDENTITY_REVISION_CHANGED","ROUTE_REVISION_CHANGED","PRICE_REVISION_CHANGED"]) assert.equal(invalidateFuelBundle({active:true,consent_valid:true},e).consent_valid,false);
});

test("G7-T68 cache is partitioned by account/terms/product",()=>{
  const e={provider:"P",account_alias:"A",terms_revision:"T",product:"D",basis:"B",station_incarnation:"I",app_expiry_epoch_ms:2000,rights_current:true,evidence_fresh:true};
  for(const patch of [{account_alias:"X"},{terms_revision:"X"},{product:"X"}]) assert.equal(evaluateCacheEntry(e,{...e,...patch},1000).decision,CloudDecision.BLOCKED);
});

test("G7-T69 application blocks expired cache even while physical deletion pending",()=>{
  const e={provider:"P",account_alias:"A",terms_revision:"T",product:"D",basis:"B",station_incarnation:"I",app_expiry_epoch_ms:1000,rights_current:true,evidence_fresh:true,physical_delete_pending:true};
  assert.equal(evaluateCacheEntry(e,{...e},1000).decision,CloudDecision.BLOCKED);
});

test("G7-T70 withdrawal deletes eligible links but preserves reviewed accounting minimum",()=>{
  const r=processWithdrawal([
    {record_id:"loc",kind:"LOCATION",coordinates:"36,128"},
    {record_id:"acct",kind:"ACCOUNTING_MINIMUM",amount_decimal:"1",meter:"A",linkable_user:"u"},
  ],{retain_accounting_minimum:true});
  assert.equal(r.new_processing_allowed,false);
  assert.equal(r.records[0].action,"DELETE");
  assert.equal(r.records[1].record.linkable_user,null);
});

test("G7-T71 provider failure never issues navigation mutation command",()=>{
  const r=providerFailureIsolation();
  assert.equal(r.navigation_command,null); assert.equal(r.stop_guidance,false); assert.equal(r.replace_destination,false);
});

test("G7-T72 default production registry is DISABLED and offline plan never dispatches",()=>{
  assert.equal(LIVE_CLOUD_REGISTRY.enabled,false);
  assert.equal(OPINET_RUNTIME_CONFIG.enabled,false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled,false);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
  assert.equal(LIVE_PRICE_REGISTRY.enabled,false);
  assert.equal(LIVE_DETOUR_REGISTRY.enabled,false);
  assert.equal(evaluateCloudAdmission({live:true}).decision,CloudDecision.DISABLED);
  const r=admission();
  assert.equal(r.plan_admitted,true); assert.equal(r.dispatch_allowed,false); assert.equal(r.execution_authorized,false);
  const schema=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-provider-cloud-evidence.schema.json",import.meta.url),"utf8"));
  assert.equal(schema.properties.contract_version.const,PROVIDER_CLOUD_CONTRACT_VERSION);
  const source=fs.readFileSync(new URL("../src/providers/provider-cloud-contract.mjs",import.meta.url),"utf8");
  assert.equal(source.includes("fetch("),false); assert.equal(source.includes("https://"),false);
  assert.equal(process.env.OPINET_CERTKEY,undefined);
});
