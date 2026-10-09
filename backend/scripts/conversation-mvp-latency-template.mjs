import { readFileSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { inlineBundle } from './c1-inline-template.mjs';
import { asciiTemplateJson } from './c1-repair-template.mjs';
import { MVP_LATENCY_REPAIR_ID } from '../src/live-session.mjs';

function assert(ok,message){if(!ok)throw new Error(message);}
/** Activate only after exact-source Windows Prepare; historical ledger resources/IDs are immutable. */
export function latencyRepairTemplate(original,sourceSha){
 const t=structuredClone(original),fn=t.Resources?.ModelInterpreterFunction,env=fn?.Properties?.Environment?.Variables;
 assert(/^[a-f0-9]{40}$/.test(sourceSha),'exact_source_required');
 assert(!t.Transform&&!t.Globals&&fn?.Type==='AWS::Lambda::Function'&&fn.Properties.Runtime==='nodejs24.x'&&fn.Properties.Handler==='index.handler','existing_processed_dev_required');
 assert(t.Resources.ModelInterpreterApidevStage?.Properties.StageName==='dev'&&t.Resources.C1LiveBudget?.DeletionPolicy==='Retain'&&t.Resources.C1LiveBudget?.UpdateReplacePolicy==='Retain','retained_dev_ledger_required');
 assert(env?.ASRA_SECRET_ARN&&env.ASRA_C1_BUDGET_TABLE&&env.ASRA_C1_SMOKE_ID==='ASRA-C1-20261009-ONE-SMOKE'&&env.ASRA_C1_REPAIR_VERIFICATION_ID==='asra-c1-commentary-repair-20261009-v1'&&env.ASRA_PRODUCT_MVP_ID==='ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE','consumed_identities_required');
 assert(!env.ASRA_PRODUCT_MVP_REPAIR_ID&&!env.ASRA_PRODUCT_MVP_REPAIR_SOURCE,'latency_repair_already_configured_do_not_rearm');
 assert(t.Resources.ModelInterpreterApi.Properties.Body.paths['/v1/brain/delegate']&&t.Resources.ModelInterpreterApi.Properties.Body.paths['/v1/brain/information'],'existing_brain_routes_required');
 fn.Properties.Code={ZipFile:inlineBundle()};
 env.ASRA_PRODUCT_MVP_REPAIR_ID=MVP_LATENCY_REPAIR_ID;env.ASRA_PRODUCT_MVP_REPAIR_SOURCE=sourceSha;
 for(const id of Object.keys(original.Resources))if(id!=='ModelInterpreterFunction')assert(JSON.stringify(t.Resources[id])===JSON.stringify(original.Resources[id]),'unrelated_resource_changed');
 for(const key of Object.keys(original).filter(k=>k!=='Resources'))assert(JSON.stringify(t[key])===JSON.stringify(original[key]),'unrelated_template_section_changed');
 asciiTemplateJson(t);return t;
}
if(process.argv[1]&&resolve(process.argv[1])===fileURLToPath(import.meta.url)){
 const [input,output,sourceSha]=process.argv.slice(2);
 assert(input&&output,'Usage after Windows Prepare: node conversation-mvp-latency-template.mjs deployed.json repair.json exact-sha');
 writeFileSync(output,asciiTemplateJson(latencyRepairTemplate(JSON.parse(readFileSync(input,'utf8')),sourceSha)),{mode:0o600,flag:'wx'});
 console.log('LATENCY_REPAIR_TEMPLATE=PASS; ALL_CONSUMED_IDENTITIES_AND_LEDGER_PRESERVED=YES');
}
