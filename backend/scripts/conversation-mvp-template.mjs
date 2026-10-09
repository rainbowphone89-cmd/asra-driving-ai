import { readFileSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { inlineBundle } from './c1-inline-template.mjs';
import { asciiTemplateJson } from './c1-repair-template.mjs';

export const MVP_ID='ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE';
function assert(ok,message){if(!ok)throw new Error(message);}
export function productTemplate(original){
 const t=structuredClone(original),r=t.Resources,fn=r?.ModelInterpreterFunction;
 assert(!t.Transform&&!t.Globals&&fn?.Type==='AWS::Lambda::Function'&&fn.Properties.Runtime==='nodejs24.x'&&fn.Properties.Handler==='index.handler','existing_processed_dev_required');
 assert(r.ModelInterpreterApidevStage?.Properties.StageName==='dev'&&r.C1LiveBudget?.DeletionPolicy==='Retain'&&r.C1LiveBudget?.UpdateReplacePolicy==='Retain','retained_dev_ledger_required');
 const env=fn.Properties.Environment.Variables;
 assert(env.ASRA_SECRET_ARN&&env.ASRA_C1_BUDGET_TABLE&&env.ASRA_C1_SMOKE_ID==='ASRA-C1-20261009-ONE-SMOKE'&&env.ASRA_C1_REPAIR_VERIFICATION_ID==='asra-c1-commentary-repair-20261009-v1','original_and_consumed_repair_configuration_required');
 assert(!env.ASRA_PRODUCT_MVP_ID,'mvp_already_configured_do_not_rearm');
 fn.Properties.Code={ZipFile:inlineBundle()};fn.Properties.Timeout=28;env.ASRA_PRODUCT_MVP_ID=MVP_ID;
 const paths=r.ModelInterpreterApi.Properties.Body.paths;
 for(const [path,id] of [['/v1/brain/delegate','ConversationBrainDelegatePermission'],['/v1/brain/information','ConversationBrainInformationPermission']]){
  assert(!paths[path]&&!r[id],'brain_route_already_exists');
  paths[path]=structuredClone(paths['/v1/interpret']);r[id]=structuredClone(r.ModelInterpreterFunctionInterpretPermission);
  const sub=r[id].Properties.SourceArn['Fn::Sub'];assert(Array.isArray(sub)&&sub[0].endsWith('/POST/v1/interpret'),'legacy_permission_shape_required');
  sub[0]=sub[0].replace('/POST/v1/interpret','/POST'+path);
 }
 for(const id of Object.keys(original.Resources))if(!['ModelInterpreterFunction','ModelInterpreterApi'].includes(id))assert(JSON.stringify(r[id])===JSON.stringify(original.Resources[id]),'unrelated_resource_changed');
 for(const key of Object.keys(original).filter(k=>k!=='Resources'))assert(JSON.stringify(t[key])===JSON.stringify(original[key]),'unrelated_template_section_changed');
 asciiTemplateJson(t);return t;
}
if(process.argv[1]&&resolve(process.argv[1])===fileURLToPath(import.meta.url)){
 const [input,output]=process.argv.slice(2);assert(input&&output,'Usage: node conversation-mvp-template.mjs deployed.json mvp.json');
 writeFileSync(output,asciiTemplateJson(productTemplate(JSON.parse(readFileSync(input,'utf8')))),{mode:0o600,flag:'wx'});
 console.log('MVP_TEMPLATE=PASS; ORIGINAL_REPAIR_LEDGER_CONFIGURATION_PRESERVED=YES');
}
