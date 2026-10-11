import test from 'node:test';
import assert from 'node:assert/strict';
import { liveVerificationConfig, MVP_DRIVE_HANDOFF_ID, MVP_PROVIDER_RECOVERY_ID, createLiveService, MemoryLiveLedger } from '../src/live-session.mjs';

const prior = {
  ASRA_C1_SMOKE_ID:'ASRA-C1-20261009-ONE-SMOKE',
  ASRA_C1_REPAIR_VERIFICATION_ID:'asra-c1-commentary-repair-20261009-v1',
  ASRA_PRODUCT_MVP_ID:'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE',
  ASRA_PRODUCT_MVP_REPAIR_ID:'ASRA-CONVERSATION-MVP-LATENCY-REPAIR-20261009-ONE-SMOKE',
  ASRA_PRODUCT_MVP_REPAIR_SOURCE:'760fe00296910584b1638e1792c1d3683bd2d033',
  ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID:'ASRA-CONVERSATION-MVP-WEATHER-OPTIONAL-20261010-ONE-SMOKE',
  ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE:'db5ebea9afd47e794035d3dfdb605e04cd3125e4',
  ASRA_PRODUCT_MVP_DETERMINISTIC_ID:'ASRA-CONVERSATION-MVP-DETERMINISTIC-20261010-ONE-SMOKE',
  ASRA_PRODUCT_MVP_DETERMINISTIC_SOURCE:'b91a97dcb1609b346ed8b27eea4326cf9ca42497',
  ASRA_PRODUCT_MVP_NATURAL_FLOW_ID:'ASRA-CONVERSATION-MVP-NATURAL-FLOW-20261010-ONE-SMOKE',
  ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE:'fa328bbb66f4a28bd10d4397e32a472aec0d1314',
  ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID:MVP_PROVIDER_RECOVERY_ID,
  ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE:'e0d25e666f2bca1acd4e8ac7ba49361dc1859172'
};
const next = { ...prior, ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID:MVP_DRIVE_HANDOFF_ID,
  ASRA_PRODUCT_MVP_DRIVE_HANDOFF_SOURCE:'b'.repeat(40),
  ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ANDROID_SOURCE:'5939d2d59d06c02d21aef995ae6244fbbc690679' };
const offer = 'v=0\r\nm=audio 1 UDP/TLS/RTP/SAVPF 111\r\nm=application 1 UDP/DTLS/SCTP webrtc-datachannel\r\n';
const request={sdp:offer,request_nonce:'1234567890abcdef'};
function fixture(response){
  const ledger=new MemoryLiveLedger();let calls=0,time=1000000;
  const service=createLiveService({...liveVerificationConfig(next),ledger,apiKey:'fixture-key',devToken:'fixture-dev',now:()=>time,uuid:()=>'fixture-lease',
    fetchImpl:async()=>{calls++;return response();}});
  return {ledger,calls:()=>calls,advance:()=>time+=10000000,
    invoke:(body=request,path='/v1/live/session')=>service.handle({path,authorization:'Bearer fixture-dev',body})};
}
test('new verification flags are inactive by default and never rewrite prior bindings',()=>{
  const before=structuredClone(prior);
  assert.equal(liveVerificationConfig(prior).smokeId,MVP_PROVIDER_RECOVERY_ID);
  assert.deepEqual(liveVerificationConfig(next),{smokeId:MVP_DRIVE_HANDOFF_ID,repairVerification:false,productMvp:true,productRepair:true});
  assert.deepEqual(prior,before);
  assert.ok(!Object.values(prior).includes(MVP_DRIVE_HANDOFF_ID));
});
test('all new flags and accepted Android binding are mandatory',()=>{
  for(const key of Object.keys(next)){
    assert.throws(()=>liveVerificationConfig({...next,[key]:undefined}),key);
    assert.throws(()=>liveVerificationConfig({...next,[key]:'changed'}),key);
  }
});
test('no historical fixed identity may be selected through the new branch',()=>{
  for(const id of Object.values(prior))assert.throws(()=>liveVerificationConfig({...next,ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID:id}));
});
test('fresh identity admits only one create and zero reconnects even after explicit close',async()=>{
  const f=fixture(()=>new Response(JSON.stringify({session:{id:'fixture-session'},transport:{type:'webrtc',sdp:offer}}),{status:201}));
  const created=await f.invoke();assert.equal(created.status,201);assert.equal(created.body.reconnects_max,0);
  assert.equal((await f.invoke({request_nonce:request.request_nonce,lease_id:created.body.lease_id,finalization:'CONFIRMED',reason:'explicit_close',usage_seconds:1},'/v1/live/session/finish')).status,200);
  const before=structuredClone(f.ledger.value);f.advance();
  for(const reconnect of [false,true])assert.equal((await f.invoke({...request,request_nonce:'2234567890abcdef',reconnect,...(reconnect?{previous_request_nonce:request.request_nonce}:{})})).status,409);
  assert.deepEqual(f.ledger.value,before);assert.equal(f.calls(),1);
});
test('reconnect is refused before first create without any provider call or ledger write',async()=>{
  const f=fixture(()=>{throw Error('must not call');});
  assert.equal((await f.invoke({...request,reconnect:true,previous_request_nonce:'2234567890abcdef'})).status,409);
  assert.equal(f.calls(),0);assert.equal(f.ledger.value,null);
});
test('provider failure cannot rearm new identity or alter retained history',async()=>{
  const f=fixture(()=>new Response('private',{status:503}));
  assert.equal((await f.invoke()).status,502);const before=structuredClone(f.ledger.value);f.advance();
  assert.equal((await f.invoke({...request,request_nonce:'2234567890abcdef'})).status,409);
  assert.deepEqual(f.ledger.value,before);assert.equal(f.calls(),1);
});
test('unknown startup outcome cannot be retried',async()=>{
  const f=fixture(()=>{throw Error('fixture network');});
  assert.equal((await f.invoke()).status,502);const before=structuredClone(f.ledger.value);f.advance();
  assert.equal((await f.invoke({...request,request_nonce:'2234567890abcdef'})).status,409);
  assert.equal(f.ledger.value.reserved_seconds,600);assert.equal(f.calls(),1);assert.deepEqual(f.ledger.value,before);
});
test('separate new ledger admission leaves consumed 117 second and earlier ledgers untouched',async()=>{
  const historical=new Map(Object.values(prior).filter(v=>!v.match(/^[a-f0-9]{40}$/)).map(id=>[id,{version:3,reserved_seconds:600,reconnects:0,leases:[{state:'CONFIRMED',reason:'explicit_close',client_reported_usage_seconds:117}]}]));
  const before=structuredClone(historical);assert.equal(historical.has(liveVerificationConfig(next).smokeId),false);
  const f=fixture(()=>new Response('private',{status:503}));await f.invoke();assert.deepEqual(historical,before);
});
