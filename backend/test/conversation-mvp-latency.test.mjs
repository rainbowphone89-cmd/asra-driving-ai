import test from 'node:test';
import assert from 'node:assert/strict';
import { bundledInformation, bundledSelection } from '../src/conversation-brain.mjs';
import { createLiveService, MemoryLiveLedger, liveVerificationConfig, MVP_LATENCY_REPAIR_ID } from '../src/live-session.mjs';
import { latencyRepairTemplate } from '../scripts/conversation-mvp-latency-template.mjs';
import { productTemplate } from '../scripts/conversation-mvp-template.mjs';

const now=()=>1000000;
const base={mode:'context_bundle',lease_id:'lease',request_nonce:'1234567890abcdef',delegation_id:'first',
 request:'오늘 날씨 좋은데 한 시간 정도 드라이브 갈 만한 데 없어?',revision:1,history:[],rejected:[],constraints:['한 시간 정도 드라이브'],
 location:{longitude:128.6,latitude:36.8,accuracy_m:30,captured_at_ms:999000,administrative_area:'fixture region'}};
const candidate=id=>({provider:'KAKAO_LOCAL',id,name:'실제 '+id,longitude:128.6,latitude:36.8,obtained_at_ms:999000,address:'provider address',category:'공원',duration_seconds:1200,distance_m:12000});
const response=output=>({ok:true,json:async()=>({status:'completed',output})});
const message=text=>({type:'message',content:[{type:'output_text',text}]});
const weather=()=>response([{type:'web_search_call',status:'completed'},{type:'message',content:[{type:'output_text',text:'현재 출처에서 확인한 날씨.',annotations:[{type:'url_citation',url:'https://weather.example/current'}]}]}]);
const selected=(id,explanation='공원으로 분류된 곳이라 산책하기 좋아. 영업과 주차 상태는 확인하지 못했어.')=>response([message(JSON.stringify({candidate_id:id,explanation}))]);
const args={apiKey:'server-key',signingKey:'dev-signing',now,reserve:async()=>{}};
test('no weather token admits real-provider selection once and is never verified weather',async()=>{
 let charges=0,observed;
 const body={...base,candidates:[candidate('first-place')],current_information_available:true,
   information:{available:true,content:'맑고 20도'}};
 const r=await bundledSelection({...args,body,reserve:async()=>charges++,fetchImpl:async(url,o)=>{
   observed=JSON.parse(o.body);return selected('first-place','공원으로 분류된 실제 장소야.');}});
 assert.equal(charges,1);assert.equal(r.current_information_available,false);assert.equal(r.candidate_id,'first-place');
 assert.match(r.content,/20분/);assert.match(r.content,/날씨.*확인하지 못했지만/);assert.doesNotMatch(r.content,/맑|20도/);
 const context=JSON.parse(observed.input.at(-1).content);assert.equal(context.current_information.available,false);
});
test('missing or null token is optional but any supplied malformed token still fails before admission',async()=>{
 let charges=0;
 for(const value of [undefined,null]){
   const r=await bundledSelection({...args,body:{...base,candidates:[candidate('first-place')],information_token:value},reserve:async()=>charges++,fetchImpl:async()=>selected('first-place','실제 공원 후보야.')});
   assert.equal(r.current_information_available,false);
 }
 for(const value of ['',false,{},'tampered'])await assert.rejects(bundledSelection({...args,body:{...base,candidates:[candidate('first-place')],information_token:value},reserve:async()=>charges++}));
 assert.equal(charges,2);
});
test('without weather token no model weather claim can become spoken verified information',async()=>{
 for(const explanation of ['날씨가 맑아서 좋아.','기온은 20도야.','여기는 20 도야.']){
   await assert.rejects(bundledSelection({...args,body:{...base,candidates:[candidate('first-place')]},fetchImpl:async()=>selected('first-place',explanation)}),/unverified_weather_claim/);
 }
});
test('missing weather cannot weaken provider, current location, ETA, rejection or exact candidate checks',async()=>{
 let charges=0;
 for(const b of [
  {...base,location:null,candidates:[candidate('first-place')]},
  {...base,candidates:[{...candidate('first-place'),provider:'MODEL'}]},
  {...base,candidates:[{...candidate('first-place'),duration_seconds:undefined}]},
  {...base,candidates:[candidate('first-place')],rejected:['first-place']},
  {...base,candidates:[candidate('first-place')],current_candidate_id:'second-place'}
 ])await assert.rejects(bundledSelection({...args,body:b,reserve:async()=>charges++}));
 assert.equal(charges,0);
});
test('weather still pending at real ETA can reach final selection and cannot attach a late result',async()=>{
 const ledger=new MemoryLiveLedger();ledger.value={version:1,reserved_seconds:600,reconnects:0,leases:[{nonce:base.request_nonce,lease_id:'lease',state:'ACTIVE',expires_at_ms:2000000}]};
 let release,weatherEntered;const started=new Promise(r=>weatherEntered=r),blocked=new Promise(r=>release=r);
 const service=createLiveService({ledger,apiKey:'key',devToken:'dev',productMvp:true,now,fetchImpl:async(url,o)=>{
   if(JSON.parse(o.body).tools.length){weatherEntered();await blocked;return weather();}return selected('first-place','공원으로 분류된 곳이야.');}});
 const weatherRequest=service.handle({path:'/v1/brain/information',body:base,authorization:'Bearer dev'});
 try{
  await started;
  const final=await service.handle({path:'/v1/brain/delegate',body:{...base,candidates:[candidate('first-place')]},authorization:'Bearer dev'});
  assert.equal(final.status,200);assert.equal(final.body.candidate_id,'first-place');assert.equal(final.body.current_information_available,false);
  assert.deepEqual(ledger.value.leases[0].brain_steps.map(k=>k.split(':').at(-1)),['bundle-information','bundle-final']);
 }finally{release();await weatherRequest;}
});
test('pre-admission validation isolates initial malformed context and preserves strict future fix refusal',async()=>{
 let charges=0;
 for(const patch of [{history:null},{constraints:null},{revision:0},{location:{...base.location,captured_at_ms:now()+1}}]){
  await assert.rejects(bundledInformation({...args,body:{...base,...patch},reserve:async()=>charges++}));
 }
 assert.equal(charges,0);
});
test('a newly created session first drive reaches final selection even if information is unavailable',async()=>{
 const ledger=new MemoryLiveLedger();let selections=0;
 const service=createLiveService({ledger,apiKey:'key',devToken:'dev',productMvp:true,productRepair:true,now,uuid:()=> 'fresh-lease',fetchImpl:async(url,o)=>{
  if(url.endsWith('/live/sessions'))return {ok:true,status:201,json:async()=>({session:{id:'fixture-live'},transport:{type:'webrtc',sdp:'v=0\r\nm=audio 1 UDP/TLS/RTP/SAVPF 111\r\n'}})};
  selections++;const request=JSON.parse(o.body);assert.deepEqual(request.tools,[]);return selected('first-place','실제 공원 후보야.');
 }});
 const created=await service.handle({path:'/v1/live/session',authorization:'Bearer dev',body:{request_nonce:base.request_nonce,sdp:'v=0\r\nm=audio 1 UDP/TLS/RTP/SAVPF 111\r\nm=application 1 UDP/DTLS/SCTP webrtc-datachannel\r\n'}});
 assert.equal(created.status,201);
 const first={...base,lease_id:created.body.lease_id,location:{...base.location,captured_at_ms:now()},candidates:[{...candidate('first-place'),obtained_at_ms:now()}]};
 const result=await service.handle({path:'/v1/brain/delegate',body:first,authorization:'Bearer dev'});
 assert.equal(result.status,200);assert.equal(result.body.candidate_id,'first-place');assert.equal(result.body.current_information_available,false);
 assert.equal(selections,1);assert.deepEqual(ledger.value.leases[0].brain_steps,['first:bundle-final']);
});
test('pre-admission first-turn error classification exposes only the fixed context category',async()=>{
 const ledger=new MemoryLiveLedger();ledger.value={version:1,reserved_seconds:600,reconnects:0,leases:[{nonce:base.request_nonce,lease_id:'lease',state:'ACTIVE',expires_at_ms:2000000}]};
 let paid=0;const service=createLiveService({ledger,apiKey:'key',devToken:'dev',productMvp:true,now,fetchImpl:async()=>{paid++;return selected('first-place','실제 공원 후보야.');}});
 for(const patch of [{history:null},{constraints:null},{location:{...base.location,captured_at_ms:now()+1}}]){
  const r=await service.handle({path:'/v1/brain/information',authorization:'Bearer dev',body:{...base,...patch}});
  assert.equal(r.status,424);assert.deepEqual(r.body,{error:'brain_request_unavailable',weather_fail:'CONTEXT'});
 }
 assert.equal(paid,0);assert.equal(ledger.value.leases[0].brain_steps,undefined);
 const r=await service.handle({path:'/v1/brain/delegate',authorization:'Bearer dev',body:{...base,candidates:[candidate('first-place')]}});
 assert.equal(r.status,200);assert.equal(paid,1);
});
test('no-weather final response has no KNSDK or navigation execution capability',async()=>{
 for(const output of [response([{type:'function_call',name:'start_knsdk'}]),selected('invented')]){
  await assert.rejects(bundledSelection({...args,body:{...base,candidates:[candidate('first-place')]},fetchImpl:async()=>output}));
 }
 const r=await bundledSelection({...args,body:{...base,candidates:[candidate('first-place')]},fetchImpl:async()=>selected('first-place','실제 공원 후보야.')});
 assert.deepEqual(r.tools,[]);assert.deepEqual(Object.keys(r).sort(),['candidate_id','content','current_information_available','delegation_id','tools']);
});
async function context(fetchImpl=async()=>weather()){
 const w=await bundledInformation({...args,body:base,fetchImpl});
 return {...base,candidates:[candidate('first-place'),candidate('second-place')],information_token:w.information_token};
}
test('first drive needs exactly one weather Responses and one final selection, no function/tool round trips',async()=>{
 const calls=[],charges=[];
 const fetchImpl=async(url,options)=>{const b=JSON.parse(options.body);calls.push(b);return calls.length===1?weather():selected('first-place');};
 const a={...args,reserve:async(...v)=>charges.push(v.at(-1)),fetchImpl};
 const w=await bundledInformation({...a,body:base});
 const r=await bundledSelection({...a,body:{...base,candidates:[candidate('first-place')],information_token:w.information_token}});
 assert.equal(calls.length,2);assert.deepEqual(charges,['bundle-information','bundle-final']);
 assert.equal(calls[0].max_tool_calls,1);assert.equal(calls[0].tool_choice,'required');
 assert.deepEqual(calls[1].tools,[]);assert.equal(calls[1].text.format.type,'json_schema');
 assert.equal(calls[1].model,'gpt-6.1-sol');assert.equal(calls[1].store,false);assert.equal(r.candidate_id,'first-place');
 assert.match(r.content,/실제 first-place/);assert.match(r.content,/20분/);assert.equal(r.current_information_available,true);
});
test('rejection and explanation reuse signed weather, each has one final call and retains original constraint/exact second place',async()=>{
 const b=await context();let count=0,observed;
 const fetchImpl=async(url,options)=>{count++;observed=JSON.parse(options.body);return selected('second-place');};
 const second={...b,delegation_id:'second',revision:2,request:'거긴 많이 가봤어. 다른 데.',rejected:['first-place'],candidates:[candidate('second-place')]};
 assert.equal((await bundledSelection({...args,body:second,fetchImpl})).candidate_id,'second-place');
 assert.match(JSON.stringify(observed.input),/한 시간 정도 드라이브/);assert.match(JSON.stringify(observed.input),/first-place/);
 const third={...second,delegation_id:'third',revision:3,request:'거긴 뭐가 좋아?',current_candidate_id:'second-place'};
 assert.equal((await bundledSelection({...args,body:third,fetchImpl})).candidate_id,'second-place');assert.equal(count,2);
});
test('forged/malformed/stale/rejected/no-ETA candidates are refused before any paid final call',async()=>{
 const b=await context();let charges=0;
 for(const change of [{provider:'MODEL'},{id:'first-place',obtained_at_ms:1},{latitude:91},{duration_seconds:undefined},{duration_seconds:-1}]){
  await assert.rejects(bundledSelection({...args,body:{...b,candidates:[{...candidate('first-place'),...change}]},reserve:async()=>charges++}));
 }
 await assert.rejects(bundledSelection({...args,body:{...b,rejected:['first-place']},reserve:async()=>charges++}));
 await assert.rejects(bundledSelection({...args,body:{...b,candidates:[candidate('first-place'),candidate('first-place')]},reserve:async()=>charges++}));
 assert.equal(charges,0);
});
test('model cannot invent a candidate, replace current exact candidate, or emit executable tools',async()=>{
 const b=await context();
 for(const output of [selected('invented'),selected('first-place'),response([{type:'function_call',name:'start_knsdk'}]),response([message('invalid-json')])]){
  await assert.rejects(bundledSelection({...args,body:{...b,current_candidate_id:'second-place'},fetchImpl:async()=>output}));
 }
});
test('weather requires completed web search and actual citation, failed evidence never becomes a weather claim',async()=>{
 for(const output of [response([message('맑고 20도야')]),response([{type:'web_search_call',status:'completed'},message('맑아')]),{ok:false,body:{cancel:async()=>{}}}]){
  const b=await context(async()=>output);
  const r=await bundledSelection({...args,body:b,fetchImpl:async()=>selected('first-place','공원으로 분류돼 있어.')});
  assert.equal(r.current_information_available,false);assert.match(r.content,/날씨는 실제 출처에서 확인하지 못/);assert.doesNotMatch(r.content,/맑|20도/);
 }
});
test('signed weather cannot cross leases, locations, expiry or be tampered with; no paid final admission',async()=>{
 const b=await context();let charges=0;
 for(const changed of [{lease_id:'different'},{request_nonce:'different'},{location:{...base.location,longitude:130}},{information_token:b.information_token+'x'}]){
  await assert.rejects(bundledSelection({...args,body:{...b,...changed},reserve:async()=>charges++}));
 }
 await assert.rejects(bundledSelection({...args,now:()=>1120001,body:{...b,location:{...base.location,captured_at_ms:1120000},candidates:[{...candidate('first-place'),obtained_at_ms:1120000}]},reserve:async()=>charges++}));
 assert.equal(charges,0);
});
test('unverified weather in model explanation is blocked and valid commentary always fits live 1000-character cap',async()=>{
 const b=await context(async()=>response([message('no citations')]));
 await assert.rejects(bundledSelection({...args,body:b,fetchImpl:async()=>selected('first-place','날씨가 맑아서 좋아.')}),/unverified_weather_claim/);
 const long=await context(async()=>response([{type:'web_search_call',status:'completed'},{type:'message',content:[{type:'output_text',text:'관측 '.repeat(200),annotations:[{type:'url_citation',url:'https://weather.example/current'}]}]}]));
 const r=await bundledSelection({...args,body:{...long,candidates:[{...candidate('first-place'),name:'장'.repeat(200)}]},fetchImpl:async()=>selected('first-place','설'.repeat(300))});
 assert.ok(r.content.length<=1000);assert.match(r.content,/장{200}/);
});
test('none suitable remains explicitly unbound; only provider evidence enters binding response',async()=>{
 const b=await context();const r=await bundledSelection({...args,body:b,fetchImpl:async()=>selected(null,'원래 시간 조건에 맞는 곳을 찾지 못했어.')});
 assert.equal(r.candidate_id,null);assert.match(r.content,/조건에 맞/);assert.equal(r.tools.length,0);
 assert.equal('longitude' in r,false);assert.equal('start_knsdk' in r,false);
});
test('bundle admission remains durable: no auth/inactive/duplicate request can cause paid retry',async()=>{
 const ledger=new MemoryLiveLedger();ledger.value={version:1,reserved_seconds:600,reconnects:0,leases:[{nonce:base.request_nonce,lease_id:'lease',state:'ACTIVE',expires_at_ms:2000000}]};
 let paid=0;const service=createLiveService({ledger,apiKey:'key',devToken:'dev',productMvp:true,now,fetchImpl:async(url,options)=>{paid++;return JSON.parse(options.body).tools.length?weather():selected('first-place');}});
 const invoke=(path,body,authorization='Bearer dev')=>service.handle({path,body,authorization});
 assert.equal((await invoke('/v1/brain/information',base,'Bearer wrong')).status,401);
 assert.equal((await invoke('/v1/brain/information',{...base,lease_id:'wrong'})).status,424);assert.equal(paid,0);
 const w=await invoke('/v1/brain/information',base);assert.equal(w.status,200);
 assert.equal((await invoke('/v1/brain/information',base)).status,424);
 const final={...base,candidates:[candidate('first-place')],information_token:w.body.information_token};
 assert.equal((await invoke('/v1/brain/delegate',final)).status,200);assert.equal((await invoke('/v1/brain/delegate',final)).status,424);assert.equal(paid,2);
});
test('separate latency identity cannot rearm any historical identity or reconnect after failed create',async()=>{
 const env={ASRA_PRODUCT_MVP_REPAIR_ID:MVP_LATENCY_REPAIR_ID,ASRA_PRODUCT_MVP_ID:'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE',ASRA_C1_SMOKE_ID:'ASRA-C1-20261009-ONE-SMOKE',ASRA_C1_REPAIR_VERIFICATION_ID:'asra-c1-commentary-repair-20261009-v1'};
 const config=liveVerificationConfig(env);assert.equal(config.smokeId,MVP_LATENCY_REPAIR_ID);assert.equal(config.productRepair,true);
 assert.throws(()=>liveVerificationConfig({...env,ASRA_PRODUCT_MVP_REPAIR_ID:env.ASRA_PRODUCT_MVP_ID}));
 const ledger=new MemoryLiveLedger();let paid=0;
 const service=createLiveService({ledger,apiKey:'key',devToken:'dev',productMvp:true,productRepair:true,now,uuid:()=> 'lease',fetchImpl:async()=>{paid++;throw new Error('network');}});
 const body={sdp:'v=0\r\nm=audio 1 UDP/TLS/RTP/SAVPF 111\r\nm=application 1 UDP/DTLS/SCTP webrtc-datachannel\r\n',request_nonce:'1234567890abcdef'};
 const invoke=b=>service.handle({path:'/v1/live/session',authorization:'Bearer dev',body:b});
 assert.equal((await invoke(body)).status,502);const evidence=structuredClone(ledger.value);
 assert.equal((await invoke({...body,request_nonce:'2234567890abcdef',reconnect:true,previous_request_nonce:body.request_nonce})).status,409);
 assert.equal((await invoke({...body,request_nonce:'3234567890abcdef'})).status,409);assert.equal(paid,1);assert.deepEqual(ledger.value,evidence);
});
test('repair template changes code and distinct repair flag/source only, retaining old MVP/C1/ledger/routes',()=>{
 const original={Resources:{ModelInterpreterFunction:{Type:'AWS::Lambda::Function',Properties:{Runtime:'nodejs24.x',Handler:'index.handler',Timeout:28,Code:{ZipFile:'old'},Environment:{Variables:{ASRA_SECRET_ARN:'reference',ASRA_C1_BUDGET_TABLE:{Ref:'C1LiveBudget'},ASRA_C1_SMOKE_ID:'ASRA-C1-20261009-ONE-SMOKE',ASRA_C1_REPAIR_VERIFICATION_ID:'asra-c1-commentary-repair-20261009-v1'}}}},
 ModelInterpreterApi:{Properties:{Body:{paths:{'/v1/interpret':{post:{integration:'unchanged'}}}}}},ModelInterpreterApidevStage:{Properties:{StageName:'dev'}},
 C1LiveBudget:{DeletionPolicy:'Retain',UpdateReplacePolicy:'Retain'},ModelInterpreterFunctionInterpretPermission:{Type:'AWS::Lambda::Permission',Properties:{SourceArn:{'Fn::Sub':['arn:fixture/POST/v1/interpret',{}]}}}}};
 const deployed=productTemplate(original),before=structuredClone(deployed),next=latencyRepairTemplate(deployed,'e'.repeat(40));
 assert.deepEqual(deployed,before);
 for(const [id,r] of Object.entries(before.Resources))if(id!=='ModelInterpreterFunction')assert.deepEqual(next.Resources[id],r);
 const a=before.Resources.ModelInterpreterFunction.Properties.Environment.Variables,b=next.Resources.ModelInterpreterFunction.Properties.Environment.Variables;
 for(const [key,value] of Object.entries(a))assert.deepEqual(b[key],value);
 assert.equal(b.ASRA_PRODUCT_MVP_REPAIR_ID,MVP_LATENCY_REPAIR_ID);assert.throws(()=>latencyRepairTemplate(next,'e'.repeat(40)),/do_not_rearm/);
});
