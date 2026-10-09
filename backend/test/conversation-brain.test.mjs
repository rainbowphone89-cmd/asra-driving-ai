import test from 'node:test';
import assert from 'node:assert/strict';
import { brainStep, currentInformation, boundedLocation, BRAIN_TOOLS } from '../src/conversation-brain.mjs';
import { createLiveService, MemoryLiveLedger, liveVerificationConfig } from '../src/live-session.mjs';

const now=()=>1000000;
const context={lease_id:'lease',request_nonce:'1234567890abcdef',delegation_id:'opaque-id',request:'한 시간 드라이브',revision:1,history:[],rejected:[],location:{longitude:128.6,latitude:36.8,accuracy_m:30,captured_at_ms:999000}};
const ok=output=>({ok:true,json:async()=>({status:'completed',output})});
const message=text=>({type:'message',content:[{type:'output_text',text}]});
const call=(name,args)=>({type:'function_call',call_id:'call-1',name,arguments:JSON.stringify(args)});
test('bounded GPS excludes metadata and refuses stale, future, malformed fixes',()=>{
 assert.deepEqual(boundedLocation({...context.location,secret:'omit'},now()),context.location);
 for(const location of [{...context.location,captured_at_ms:1},{...context.location,captured_at_ms:1000001},{...context.location,latitude:91},{...context.location,accuracy_m:-1}])assert.equal(boundedLocation(location,now()),null);
});
test('delegation uses exact backend model, server credential, stateless Responses tools',async()=>{
 let observed;const r=await brainStep({body:context,apiKey:'server-key',signingKey:'sign',now,reserve:async()=>{},fetchImpl:async(url,options)=>{observed={url,body:JSON.parse(options.body)};return ok([call('search_real_places',{query:'영주 드라이브'})]);}});
 assert.equal(observed.url,'https://api.openai.com/v1/responses');assert.equal(observed.body.model,'gpt-6.1-sol');assert.equal(observed.body.store,false);
 assert.equal(r.delegation_id,'opaque-id');assert.equal(r.tools[0].name,'search_real_places');assert.ok(r.continuation);
 assert.deepEqual(BRAIN_TOOLS.map(x=>x.name),['get_current_location_context','get_current_time_context','get_current_information','search_real_places','get_driving_eta','prepare_navigation_destination']);
});
test('signed continuation preserves rejected IDs and tool call relation, rejects tampering',async()=>{
 const reserve=async()=>{};const r=await brainStep({body:{...context,rejected:['first']},apiKey:'key',signingKey:'sign',now,reserve,fetchImpl:async()=>ok([call('search_real_places',{query:'다른 곳'})])});
 let observed;const b={...context,continuation:r.continuation,tool_results:[{call_id:'call-1',result:{candidates:[{id:'second'}]}}]};
 const final=await brainStep({body:b,apiKey:'key',signingKey:'sign',now,reserve,fetchImpl:async(url,options)=>{observed=JSON.parse(options.body);return ok([message('다른 실제 후보를 확인했어.')]);}});
 assert.match(JSON.stringify(observed.input),/first/);assert.match(JSON.stringify(observed.input),/second/);assert.equal(final.tools.length,0);
 await assert.rejects(brainStep({body:{...b,continuation:r.continuation+'x'},apiKey:'key',signingKey:'sign',now,reserve}),/invalid_continuation/);
 await assert.rejects(brainStep({body:{...b,tool_results:[{call_id:'wrong',result:{}}]},apiKey:'key',signingKey:'sign',now,reserve}),/invalid_tool_results/);
});
test('weather without completed actual web search AND citations is unavailable',async()=>{
 const reserve=async()=>{};const r=await brainStep({body:context,apiKey:'key',signingKey:'sign',now,reserve,fetchImpl:async()=>ok([call('get_current_information',{query:'현재 위치 오늘 날씨'})])});
 const body={...context,continuation:r.continuation,query:'현재 위치 오늘 날씨'};
 const unavailable=await currentInformation({body,apiKey:'key',signingKey:'sign',now,reserve,fetchImpl:async()=>ok([message('맑고 20도야')])});assert.equal(unavailable.available,false);
 const verified=await currentInformation({body,apiKey:'key',signingKey:'sign',now,reserve,fetchImpl:async()=>ok([{type:'web_search_call',status:'completed'},{type:'message',content:[{type:'output_text',text:'확인한 실제 날씨',annotations:[{type:'url_citation',url:'https://weather.example/observation'}]}]}])});assert.equal(verified.available,true);assert.equal(verified.sources.length,1);
});
test('new MVP identity leaves consumed repair identity separate',()=>{
 const config=liveVerificationConfig({ASRA_PRODUCT_MVP_ID:'ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE',ASRA_C1_REPAIR_VERIFICATION_ID:'asra-c1-commentary-repair-20261009-v1'});
 assert.equal(config.productMvp,true);assert.equal(config.repairVerification,false);assert.notEqual(config.smokeId,'asra-c1-commentary-repair-20261009-v1');
});
test('brain cannot charge without active lease; duplicate step cannot charge twice',async()=>{
 const ledger=new MemoryLiveLedger();ledger.value={version:1,reserved_seconds:600,reconnects:0,leases:[{nonce:context.request_nonce,lease_id:'lease',state:'ACTIVE',expires_at_ms:2000000}]};let charged=0;
 const service=createLiveService({ledger,apiKey:'key',devToken:'dev',productMvp:true,now,fetchImpl:async()=>{charged++;return ok([message('실제 결과')]);}});
 const invoke=b=>service.handle({path:'/v1/brain/delegate',authorization:'Bearer dev',body:b});
 assert.equal((await invoke({...context,lease_id:'wrong'})).status,424);assert.equal(charged,0);
 assert.equal((await invoke(context)).status,200);assert.equal((await invoke(context)).status,424);assert.equal(charged,1);
 assert.equal((await service.handle({path:'/v1/brain/delegate',authorization:'Bearer wrong',body:context})).status,401);
});
test('backend refuses unknown executable tool and incomplete model results',async()=>{
 for(const response of [ok([call('start_knsdk',{x:1})]),{ok:true,json:async()=>({status:'incomplete',output:[message('완료')]})}])
 await assert.rejects(brainStep({body:context,apiKey:'key',signingKey:'sign',now,reserve:async()=>{},fetchImpl:async()=>response}));
});
test('a direct model weather claim without verified current tool evidence is replaced',async()=>{
 const r=await brainStep({body:{...context,request:'오늘 날씨 어때?'},apiKey:'key',signingKey:'sign',now,reserve:async()=>{},fetchImpl:async()=>ok([message('맑고 20도야')])});
 assert.match(r.content,/확인하지 못/);assert.doesNotMatch(r.content,/20도|맑/);
});
