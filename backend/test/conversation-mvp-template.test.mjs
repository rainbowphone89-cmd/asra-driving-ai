import test from 'node:test';
import assert from 'node:assert/strict';
import { productTemplate,MVP_ID } from '../scripts/conversation-mvp-template.mjs';
test('DEV product patch preserves consumed identities, retained ledger and unrelated resources',()=>{
 const permission={Type:'AWS::Lambda::Permission',Properties:{SourceArn:{'Fn::Sub':['arn:fixture/POST/v1/interpret',{}]}}};
 const original={Resources:{ModelInterpreterFunction:{Type:'AWS::Lambda::Function',Properties:{Runtime:'nodejs24.x',Handler:'index.handler',Timeout:20,Code:{ZipFile:'old'},Environment:{Variables:{ASRA_SECRET_ARN:'reference',ASRA_C1_BUDGET_TABLE:{Ref:'C1LiveBudget'},ASRA_C1_SMOKE_ID:'ASRA-C1-20261009-ONE-SMOKE',ASRA_C1_REPAIR_VERIFICATION_ID:'asra-c1-commentary-repair-20261009-v1'}}}},ModelInterpreterApi:{Properties:{Body:{paths:{'/v1/interpret':{post:{integration:'unchanged'}}}}}},ModelInterpreterApidevStage:{Properties:{StageName:'dev'}},C1LiveBudget:{DeletionPolicy:'Retain',UpdateReplacePolicy:'Retain'},ModelInterpreterFunctionInterpretPermission:permission}};
 const before=structuredClone(original),updated=productTemplate(original);
 assert.deepEqual(original,before);assert.equal(updated.Resources.ModelInterpreterFunction.Properties.Environment.Variables.ASRA_PRODUCT_MVP_ID,MVP_ID);
 assert.deepEqual(updated.Resources.C1LiveBudget,before.Resources.C1LiveBudget);assert.deepEqual(updated.Resources.ModelInterpreterFunctionInterpretPermission,permission);
 assert.equal(updated.Resources.ModelInterpreterFunction.Properties.Timeout,28);assert.ok(updated.Resources.ModelInterpreterApi.Properties.Body.paths['/v1/brain/delegate']);
 assert.throws(()=>productTemplate(updated),/do_not_rearm/);
});
