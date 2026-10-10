import test from 'node:test';
import assert from 'node:assert/strict';
import { bundledSelection } from '../src/conversation-brain.mjs';
import { createLiveService, MemoryLiveLedger } from '../src/live-session.mjs';

const now=()=>1000000;
const candidate={provider:'KAKAO_LOCAL',id:'actual',name:'실제 공원',longitude:128.6,latitude:36.8,obtained_at_ms:999000,
  address:'실제 주소',category:'공원',duration_seconds:1200,distance_m:12000};
const base={mode:'context_bundle',lease_id:'lease',request_nonce:'1234567890abcdef',delegation_id:'first',request:'거긴 뭐가 좋아?',revision:1,
  history:[],rejected:[],constraints:['한 시간 드라이브'],location:{longitude:128.6,latitude:36.8,accuracy_m:30,captured_at_ms:999000},
  candidates:[candidate],current_candidate_id:'actual',enrichment_only:true};
const response=text=>({ok:true,json:async()=>({status:'completed',output:[{type:'message',content:[{type:'output_text',text}]}]})});
function fixture(fetchImpl){
  const ledger=new MemoryLiveLedger();ledger.value={version:1,reserved_seconds:600,reconnects:0,leases:[{nonce:base.request_nonce,lease_id:'lease',state:'ACTIVE',expires_at_ms:2000000}]};
  return {ledger,service:createLiveService({ledger,apiKey:'fixture',devToken:'dev',productMvp:true,now,fetchImpl})};
}
const invoke=(service,body=base,path='/v1/brain/delegate')=>service.handle({path,body,authorization:'Bearer dev'});

test('optional weather context failure is separate from three admitted final enrichment provider failures',async()=>{
  const {service,ledger}=fixture(async()=>({ok:false,body:{cancel:async()=>{}}}));
  const weather=await invoke(service,{...base,location:null},'/v1/brain/information');
  assert.deepEqual(weather.body,{error:'brain_request_unavailable',weather_fail:'CONTEXT'});
  for(let i=0;i<3;i++){
    const r=await invoke(service,{...base,delegation_id:'final-'+i});
    assert.deepEqual(r.body,{error:'brain_request_unavailable',final_fail:'PROVIDER'});
  }
  assert.equal(ledger.value.leases[0].brain_steps.length,3);
  assert.ok(ledger.value.leases[0].brain_steps.every(k=>k.endsWith(':bundle-final')));
});
test('valid optional explanation can only select wording assembled from verified provider facts',async()=>{
  let request;
  const {service}=fixture(async(url,o)=>{
    request=JSON.parse(o.body);const allowed=request.text.format.schema.properties.explanation.enum;
    assert.equal(allowed.length,2);assert.ok(allowed[0].includes('20분'));assert.ok(allowed[0].includes('12.0km'));
    return response(JSON.stringify({candidate_id:'actual',explanation:allowed[0]}));
  });
  const r=await invoke(service);assert.equal(r.status,200);assert.equal(r.body.candidate_id,'actual');
  assert.equal(r.body.current_information_available,false);assert.deepEqual(r.body.tools,[]);
  assert.deepEqual(request.tools,[]);assert.equal(request.model,'gpt-6.1-sol');
});
test('optional null candidate never removes local authority and is classified validation',async()=>{
  const {service,ledger}=fixture(async()=>response(JSON.stringify({candidate_id:null,explanation:'없어'})));
  const r=await invoke(service);assert.equal(r.body.final_fail,'VALIDATION');assert.equal(ledger.value.leases[0].brain_steps.length,1);
});
test('optional malformed JSON and extra schema fields are separately classified schema',async()=>{
  for(const text of ['{',JSON.stringify({candidate_id:'actual',explanation:'공원',extra:true})]){
    const {service}=fixture(async()=>response(text));assert.equal((await invoke(service)).body.final_fail,'SCHEMA');
  }
});
test('optional incomplete result is classified incomplete without provider payload',async()=>{
  const {service}=fixture(async()=>({ok:true,json:async()=>({status:'incomplete',output:[]})}));
  assert.deepEqual((await invoke(service)).body,{error:'brain_request_unavailable',final_fail:'INCOMPLETE'});
});
test('optional network/timeout failure is classified provider and never exposes exception text',async()=>{
  const {service}=fixture(async()=>{throw new Error('sensitive fixture payload');});
  assert.deepEqual((await invoke(service)).body,{error:'brain_request_unavailable',final_fail:'PROVIDER'});
});
test('unsupported explanation claims and changed candidate fail validation after admission',async()=>{
  for(const selection of [{candidate_id:'invented',explanation:'공원'},...['주차 가능해.','경치가 아름다워.','오늘 맑아.','24시간 영업해.'].map(explanation=>({candidate_id:'actual',explanation}))]){
    const {service}=fixture(async()=>response(JSON.stringify(selection)));assert.equal((await invoke(service)).body.final_fail,'VALIDATION');
  }
});
test('optional enrichment retains provider ETA rejection and signed weather binding validation before admission',async()=>{
  for(const patch of [{rejected:['actual']},{candidates:[{...candidate,provider:'MODEL'}]},
    {candidates:[{...candidate,duration_seconds:undefined}]},{information_token:'tampered'}]){
    let paid=0;const {service,ledger}=fixture(async()=>{paid++;return response('{}');});
    const r=await invoke(service,{...base,...patch});assert.equal(r.status,424);assert.equal(paid,0);
    assert.equal(ledger.value.leases[0].brain_steps,undefined);
  }
});
test('backend enrichment cannot emit executable navigation instructions or KNSDK tools',async()=>{
  const result=await bundledSelection({body:base,apiKey:'fixture',signingKey:'key',reserve:async()=>{},now,fetchImpl:async(url,o)=>{
    const allowed=JSON.parse(o.body).text.format.schema.properties.explanation.enum;
    return response(JSON.stringify({candidate_id:'actual',explanation:allowed[1]}));
  }});
  assert.deepEqual(Object.keys(result).sort(),['candidate_id','content','current_information_available','delegation_id','tools']);
  assert.deepEqual(result.tools,[]);assert.ok(!('longitude' in result));assert.ok(!('execution' in result));
});
