import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';
import { Script } from 'node:vm';
import { gzipSync } from 'node:zlib';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const modules = ['model-interpreter.mjs', 'runtime-secret.mjs', 'live-ledger.mjs', 'conversation-brain.mjs', 'live-session.mjs', 'lambda.mjs'];
const external = new Set(['node:crypto', 'node:fs/promises', 'node:path', '@aws-sdk/client-secrets-manager']);
const smokeId = 'ASRA-C1-20261009-ONE-SMOKE';
export const addedIds = ['C1LiveBudget', 'C1LiveBudgetPolicy', 'ModelInterpreterFunctionLiveSessionPermission', 'ModelInterpreterFunctionLiveFinishPermission'];
export const changedIds = ['ModelInterpreterFunction', 'ModelInterpreterApi'];
function assert(ok, message) { if (!ok) throw new Error(message); }

// Deliberately supports only the checked C1 module grammar; fail on new import/export forms.
// Per-module closures preserve scope, and no filesystem discovery can include .env or credentials.
export function inlineBundle(sourceRoot = resolve(root, 'src')) {
  const chunks = ['"use strict";\nconst __c1 = Object.create(null);'];
  for (const name of modules) {
    let source = readFileSync(resolve(sourceRoot, name), 'utf8').replace(/\r\n/g, '\n');
    const exports = [];
    source = source.replace(/^import\s+\{([^}]+)\}\s+from\s+['"]([^'"]+)['"];\s*$/gm, (_, bindings, specifier) => {
      assert(/^[\w,\s]+$/.test(bindings), 'Unsupported C1 import bindings');
      let target;
      if (specifier.startsWith('./')) {
        const dependency = specifier.slice(2);
        assert(modules.indexOf(dependency) >= 0 && modules.indexOf(dependency) < modules.indexOf(name), 'Unsupported C1 dependency');
        target = `__c1[${JSON.stringify(dependency)}]`;
      } else {
        assert(external.has(specifier), 'Unsupported C1 external dependency');
        target = `require(${JSON.stringify(specifier)})`;
      }
      return `const {${bindings}} = ${target};`;
    });
    source = source.replace(/^export\s+((?:async\s+)?function|class|const)\s+(\w+)/gm, (_, declaration, name) => {
      exports.push(name); return `${declaration} ${name}`;
    });
    source = source.replace(/import\('@aws-sdk\/client-dynamodb'\)/g, "Promise.resolve().then(() => require('@aws-sdk/client-dynamodb'))");
    assert(!/^\s*(?:import|export)\s/m.test(source) && !/\bimport\s*\(/.test(source), 'Unsupported C1 module syntax');
    chunks.push(`__c1[${JSON.stringify(name)}] = (() => {\n${source}\nreturn { ${exports.join(', ')} };\n})();`);
  }
  chunks.push('exports.handler = __c1["lambda.mjs"].handler;\n');
  const bundle = chunks.join('\n');
  new Script(bundle, { filename: 'index.js' });
  assert(Buffer.byteLength(bundle) < 4 * 1024 * 1024, 'Lambda ZipFile size exceeded');
  // Keep the existing CloudFormation TemplateBody/ASCII transport bounded as product tools grow.
  // Only locally compiled, allowlisted source enters this deterministic loader.
  return '// ASRA 한글 원문 보존\n' + 'eval(require("node:zlib").gunzipSync(Buffer.from(' +
    JSON.stringify(gzipSync(Buffer.from(bundle), { level:9 }).toString('base64')) + ',"base64")).toString("utf8"));\n';
}

export function patchTemplate(original, bundle = inlineBundle()) {
  const t = structuredClone(original);
  assert(!t.Transform && !t.Globals, 'Expected existing processed template');
  const r = t.Resources;
  const fn = r?.ModelInterpreterFunction;
  const api = r?.ModelInterpreterApi;
  const role = r?.ModelInterpreterFunctionRole;
  const stage = r?.ModelInterpreterApidevStage;
  assert(fn?.Type === 'AWS::Lambda::Function' && fn.Properties.Runtime === 'nodejs24.x' && fn.Properties.Handler === 'index.handler', 'Unexpected DEV Lambda contract');
  assert(typeof fn.Properties.Code?.ZipFile === 'string' && Object.keys(fn.Properties.Code).length === 1, 'Expected existing ZipFile deployment');
  assert(JSON.stringify(fn.Properties.Role) === JSON.stringify({'Fn::GetAtt': ['ModelInterpreterFunctionRole', 'Arn']}), 'Unexpected DEV role binding');
  assert(role?.Type === 'AWS::IAM::Role', 'Missing existing DEV role');
  assert(api?.Type === 'AWS::ApiGatewayV2::Api' && api.Properties.Body?.paths, 'Expected existing inline API definition');
  assert(stage?.Type === 'AWS::ApiGatewayV2::Stage' && stage.Properties.StageName === 'dev' && stage.Properties.ApiId?.Ref === 'ModelInterpreterApi', 'Unexpected DEV stage');
  const paths = api.Properties.Body.paths;
  for (const [path, method] of [['/health', 'get'], ['/v1/interpret', 'post']]) {
    const integration = paths[path]?.[method]?.['x-amazon-apigateway-integration'];
    assert(integration?.type === 'aws_proxy' && integration.payloadFormatVersion === '2.0' && JSON.stringify(integration.uri).includes('ModelInterpreterFunction.Arn'), 'Unexpected legacy API integration');
  }
  // This bridge prepares this slice once. Never recreate/reset an existing ledger.
  assert(addedIds.every(id => !r[id]) && !paths['/v1/live/session'] && !paths['/v1/live/session/finish'], 'C1 resources already present; inspect existing deployment before retry');
  fn.Properties.Code = { ZipFile: bundle };
  const vars = fn.Properties.Environment?.Variables;
  assert(vars?.ASRA_SECRET_ARN && !vars.ASRA_C1_BUDGET_TABLE && !vars.ASRA_C1_SMOKE_ID, 'Unexpected DEV environment');
  vars.ASRA_C1_BUDGET_TABLE = { Ref: 'C1LiveBudget' };
  vars.ASRA_C1_SMOKE_ID = smokeId;
  r.C1LiveBudget = { Type: 'AWS::DynamoDB::Table', DeletionPolicy: 'Retain', UpdateReplacePolicy: 'Retain', Properties: {
    BillingMode: 'PAY_PER_REQUEST', AttributeDefinitions: [{ AttributeName: 'pk', AttributeType: 'S' }],
    KeySchema: [{ AttributeName: 'pk', KeyType: 'HASH' }], SSESpecification: { SSEEnabled: true },
    Tags: [{ Key: 'Project', Value: 'ASRA' }, { Key: 'Environment', Value: 'dev' }, { Key: 'Component', Value: 'c1-live-budget' }]
  }};
  r.C1LiveBudgetPolicy = { Type: 'AWS::IAM::Policy', Properties: {
    PolicyName: { 'Fn::Sub': '${AWS::StackName}-c1-live-budget' }, Roles: [{ Ref: 'ModelInterpreterFunctionRole' }],
    PolicyDocument: { Version: '2012-10-17', Statement: [{ Effect: 'Allow', Action: ['dynamodb:GetItem', 'dynamodb:PutItem'], Resource: { 'Fn::GetAtt': ['C1LiveBudget', 'Arn'] } }] }
  }};
  for (const [path, id] of [['/v1/live/session', addedIds[2]], ['/v1/live/session/finish', addedIds[3]]]) {
    paths[path] = structuredClone(paths['/v1/interpret']);
    r[id] = structuredClone(r.ModelInterpreterFunctionInterpretPermission);
    assert(r[id]?.Type === 'AWS::Lambda::Permission', 'Missing legacy invoke permission');
    const source = r[id].Properties.SourceArn;
    assert(Array.isArray(source?.['Fn::Sub']) && source['Fn::Sub'][0].endsWith('/POST/v1/interpret'), 'Unexpected legacy permission contract');
    source['Fn::Sub'][0] = source['Fn::Sub'][0].replace('/POST/v1/interpret', '/POST' + path);
  }
  // All existing resources other than the two deliberate edits remain byte-equivalent JSON.
  for (const [id, resource] of Object.entries(original.Resources)) {
    if (!changedIds.includes(id)) assert(JSON.stringify(resource) === JSON.stringify(r[id]), 'Existing resource unexpectedly changed');
  }
  for (const key of Object.keys(original).filter(key => key !== 'Resources')) {
    assert(JSON.stringify(original[key]) === JSON.stringify(t[key]), 'Existing template section unexpectedly changed');
  }
  assert(Buffer.byteLength(JSON.stringify(t)) <= 51200, 'C1 template exceeds 51200-byte TemplateBody limit; no deployment performed');
  return t;
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const [input, output] = process.argv.slice(2);
  assert(input && output, 'Usage: node c1-inline-template.mjs deployed.json c1.json');
  const template = patchTemplate(JSON.parse(readFileSync(input, 'utf8')));
  writeFileSync(output, JSON.stringify(template), { mode: 0o600 });
  console.log('INLINE_C1_TEMPLATE_BYTES=' + Buffer.byteLength(JSON.stringify(template)));
  console.log('EXISTING_API_ROLE_STAGE_LEGACY_PRESERVED=PASS');
}
