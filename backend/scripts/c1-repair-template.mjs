import { readFileSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { isDeepStrictEqual } from 'node:util';
import { inlineBundle, addedIds } from './c1-inline-template.mjs';
import { REPAIR_VERIFICATION_ID } from '../src/live-session.mjs';

function assert(ok, message) { if (!ok) throw new Error(message); }
const equal = (a, b) => JSON.stringify(a) === JSON.stringify(b);
export function repairTemplate(original, bundle = inlineBundle()) {
  const t = structuredClone(original);
  const r = t.Resources;
  const fn = r?.ModelInterpreterFunction;
  assert(!t.Transform && !t.Globals, 'Expected processed DEV template');
  assert(fn?.Type === 'AWS::Lambda::Function' && fn.Properties.Runtime === 'nodejs24.x' && fn.Properties.Handler === 'index.handler', 'Unexpected Lambda');
  assert(typeof fn.Properties.Code?.ZipFile === 'string' && Object.keys(fn.Properties.Code).length === 1, 'Expected inline Lambda');
  assert(equal(fn.Properties.Role, { 'Fn::GetAtt': ['ModelInterpreterFunctionRole', 'Arn'] }), 'Unexpected role');
  assert(addedIds.every(id => r[id]), 'Existing C1 resources required');
  assert(r.C1LiveBudget.Type === 'AWS::DynamoDB::Table' && r.C1LiveBudget.DeletionPolicy === 'Retain' && r.C1LiveBudget.UpdateReplacePolicy === 'Retain', 'Ledger retention required');
  assert(r.ModelInterpreterApidevStage?.Properties.StageName === 'dev', 'DEV only');
  for (const [path, method] of [['/health', 'get'], ['/v1/interpret', 'post'], ['/v1/live/session', 'post'], ['/v1/live/session/finish', 'post']]) {
    const i = r.ModelInterpreterApi?.Properties.Body?.paths?.[path]?.[method]?.['x-amazon-apigateway-integration'];
    assert(i?.type === 'aws_proxy' && i.payloadFormatVersion === '2.0' && JSON.stringify(i.uri).includes('ModelInterpreterFunction.Arn'), 'Existing API binding required');
  }
  const env = fn.Properties.Environment?.Variables;
  assert(env?.ASRA_SECRET_ARN && env.ASRA_C1_SMOKE_ID === 'ASRA-C1-20261009-ONE-SMOKE' && equal(env.ASRA_C1_BUDGET_TABLE, { Ref: 'C1LiveBudget' }), 'Original smoke configuration required');
  assert(!Object.hasOwn(env, 'ASRA_C1_REPAIR_VERIFICATION_ID'), 'Repair already configured; do not rearm');
  fn.Properties.Code = { ZipFile: bundle };
  env.ASRA_C1_REPAIR_VERIFICATION_ID = REPAIR_VERIFICATION_ID;
  const restored = structuredClone(t);
  restored.Resources.ModelInterpreterFunction.Properties.Code = structuredClone(original.Resources.ModelInterpreterFunction.Properties.Code);
  delete restored.Resources.ModelInterpreterFunction.Properties.Environment.Variables.ASRA_C1_REPAIR_VERIFICATION_ID;
  assert(equal(restored, original), 'Only Lambda code and fixed repair environment may change');
  assert(Buffer.byteLength(JSON.stringify(t)) <= 51200, 'Inline template exceeds 51200 bytes');
  return t;
}
export function assertRepairChangeSet(original, updated, plan) {
  assert(isDeepStrictEqual(repairTemplate(original), updated), 'Reviewed template differs from exact repair source');
  assert(plan.Status === 'CREATE_COMPLETE' && plan.ExecutionStatus === 'AVAILABLE', 'Change set unavailable');
  const changes = plan.Changes?.map(c => c.ResourceChange);
  assert(plan.Changes?.every(c => c.Type === 'Resource'), 'Unexpected change category');
  assert(Array.isArray(changes) && changes.length >= 1 && changes.length <= 2 && changes.every(Boolean), 'Unexpected change count');
  const fn = changes.find(c => c.LogicalResourceId === 'ModelInterpreterFunction');
  const api = changes.find(c => c.LogicalResourceId === 'ModelInterpreterApi');
  assert(fn && changes.every(c => c === fn || c === api), 'Only Lambda and its API reference propagation allowed');
  for (const c of changes) {
    assert(c.Action === 'Modify' && c.Replacement === 'False' && isDeepStrictEqual(c.Scope, ['Properties']), 'Unexpected action/replacement/scope');
    assert(c.Details?.length > 0 && c.Details.every(d => d.Target?.Attribute === 'Properties' && d.Target.RequiresRecreation === 'Never'), 'Unexpected target/recreation');
  }
  assert(fn.ResourceType === 'AWS::Lambda::Function' && fn.Details.length === 2, 'Unexpected Lambda change');
  assert(isDeepStrictEqual(fn.Details.map(d => d.Target.Name).sort(), ['Code', 'Environment']), 'Only code/environment may change');
  assert(fn.Details.every(d => d.Evaluation === 'Static' && d.ChangeSource === 'DirectModification' && !d.CausingEntity), 'Unexpected Lambda cause');
  if (api) {
    assert(api.ResourceType === 'AWS::ApiGatewayV2::Api' && api.Details.length === 1, 'Unexpected API change');
    const d = api.Details[0];
    assert(d.Target.Name === 'Body' && d.Evaluation === 'Dynamic' && d.ChangeSource === 'ResourceAttribute' && d.CausingEntity === 'ModelInterpreterFunction.Arn', 'Only Lambda ARN reference propagation allowed');
    assert(isDeepStrictEqual(original.Resources.ModelInterpreterApi, updated.Resources.ModelInterpreterApi), 'API definition must stay identical');
  }
  return { lambda: 1, apiReferencePropagation: api ? 1 : 0 };
}
if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const [input, output] = process.argv.slice(2);
  if (input === '--plan') {
    const [, before, reviewed, plan] = process.argv.slice(2);
    assert(before && reviewed && plan, 'Before/reviewed/plan paths required');
    const result = assertRepairChangeSet(...[before, reviewed, plan].map(p => JSON.parse(readFileSync(p, 'utf8'))));
    console.log('REPAIR_CHANGE_SET_CONTRACT=PASS; LAMBDA_MODIFY=1; API_ARN_REFERENCE_PROPAGATION=' + result.apiReferencePropagation + '; REPLACEMENTS=0');
    process.exit(0);
  }
  if (input === '--verify') {
    const [, expected, observed] = process.argv.slice(2);
    assert(expected && observed, 'Expected and observed template paths required');
    assert(isDeepStrictEqual(JSON.parse(readFileSync(expected, 'utf8')), JSON.parse(readFileSync(observed, 'utf8'))), 'Deployed template differs from reviewed repair');
    console.log('DEPLOYED_REPAIR_TEMPLATE_READBACK=PASS');
    process.exit(0);
  }
  assert(input && output, 'Usage: node c1-repair-template.mjs deployed.json repair.json');
  const t = repairTemplate(JSON.parse(readFileSync(input, 'utf8')));
  writeFileSync(output, JSON.stringify(t), { mode: 0o600, flag: 'wx' });
  console.log('REPAIR_INLINE_TEMPLATE_BYTES=' + Buffer.byteLength(JSON.stringify(t)));
  console.log('ORIGINAL_SMOKE_API_IAM_TABLE_STAGE_PRESERVED=PASS');
}
