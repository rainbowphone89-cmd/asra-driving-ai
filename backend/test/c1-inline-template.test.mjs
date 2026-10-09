import test from 'node:test';
import assert from 'node:assert/strict';
import { Script } from 'node:vm';
import { createRequire } from 'node:module';
import { createHash } from 'node:crypto';
import { inlineBundle, patchTemplate, addedIds } from '../scripts/c1-inline-template.mjs';
import { repairTemplate, assertRepairChangeSet, asciiTemplateJson, decodeAsciiTemplate, assertAsciiRecovery } from '../scripts/c1-repair-template.mjs';
import { REPAIR_VERIFICATION_ID } from '../src/live-session.mjs';

// Matches the user metadata and observed processed DEV resource structure; contains no secrets.
function deployed() {
  const integration = { httpMethod: 'POST', type: 'aws_proxy', payloadFormatVersion: '2.0', uri: { 'Fn::Sub': 'arn:${AWS::Partition}:apigateway:${AWS::Region}:lambda:path/2015-03-31/functions/${ModelInterpreterFunction.Arn}/invocations' } };
  const permission = path => ({ Type: 'AWS::Lambda::Permission', Properties: { Action: 'lambda:InvokeFunction', FunctionName: { Ref: 'ModelInterpreterFunction' }, Principal: 'apigateway.amazonaws.com', SourceArn: { 'Fn::Sub': ['arn:${AWS::Partition}:execute-api:${AWS::Region}:${AWS::AccountId}:${__ApiId__}/${__Stage__}/' + path, { __ApiId__: { Ref: 'ModelInterpreterApi' }, __Stage__: '*' }] } } });
  return { AWSTemplateFormatVersion: '2010-09-09', Description: 'Existing DEV', Parameters: { SecretArn: { Type: 'String' } }, Outputs: { ApiBaseUrl: { Value: { 'Fn::Sub': 'https://${ModelInterpreterApi}.execute-api.${AWS::Region}.${AWS::URLSuffix}/dev' } } }, Resources: {
    ModelInterpreterFunction: { Type: 'AWS::Lambda::Function', Properties: { Code: { ZipFile: 'exports.handler = old;' }, FunctionName: 'asra-model-interpreter-dev', Runtime: 'nodejs24.x', Handler: 'index.handler', Role: { 'Fn::GetAtt': ['ModelInterpreterFunctionRole', 'Arn'] }, Timeout: 20, MemorySize: 256, Environment: { Variables: { ASRA_SECRET_ARN: { Ref: 'SecretArn' }, ASRA_LUNA_MODEL: 'gpt-5.6-luna', ASRA_TERRA_MODEL: 'gpt-5.6-terra' } } } },
    ModelInterpreterFunctionRole: { Type: 'AWS::IAM::Role', Properties: { AssumeRolePolicyDocument: { Version: '2012-10-17', Statement: [{ Effect: 'Allow', Action: ['sts:AssumeRole'], Principal: { Service: ['lambda.amazonaws.com'] } }] }, Policies: [{ PolicyName: 'existing', PolicyDocument: { Version: '2012-10-17', Statement: [{ Effect: 'Allow', Action: ['secretsmanager:GetSecretValue'], Resource: { Ref: 'SecretArn' } }] } }] } },
    ModelInterpreterApi: { Type: 'AWS::ApiGatewayV2::Api', Properties: { Body: { openapi: '3.0.1', info: { title: 'DEV', version: '1.0' }, paths: { '/health': { get: { 'x-amazon-apigateway-integration': structuredClone(integration), responses: {} } }, '/v1/interpret': { post: { 'x-amazon-apigateway-integration': structuredClone(integration), responses: {} } } } } } },
    ModelInterpreterApidevStage: { Type: 'AWS::ApiGatewayV2::Stage', Properties: { ApiId: { Ref: 'ModelInterpreterApi' }, StageName: 'dev', AutoDeploy: true } },
    ModelInterpreterFunctionHealthPermission: permission('GET/health'),
    ModelInterpreterFunctionInterpretPermission: permission('POST/v1/interpret')
  } };
}

test('inline bundle is deterministic and index.handler passes health/auth/malformed without network or ledger', async () => {
  const bundle = inlineBundle();
  assert.equal(bundle, inlineBundle());
  assert.ok(Buffer.byteLength(bundle) < 40000);
  const realRequire = createRequire(import.meta.url);
  let paidCalls = 0; let ledgerCalls = 0;
  const context = { exports: {}, Buffer, performance, structuredClone, AbortSignal,
    process: { env: { ASRA_SECRET_ARN: 'fixture-only', ASRA_C1_BUDGET_TABLE: 'fixture-budget', ASRA_C1_SMOKE_ID: 'fixture-smoke' } },
    console: { log() {}, error() {} },
    fetch: async () => { paidCalls++; throw new Error('Provider network forbidden'); },
    require(specifier) {
      if (specifier === '@aws-sdk/client-secrets-manager') return { GetSecretValueCommand: class {}, SecretsManagerClient: class { async send() { return { SecretString: JSON.stringify({ OPENAI_API_KEY: 'fixture-key', ASRA_BACKEND_DEV_TOKEN: 'fixture-token' }) }; } } };
      if (specifier === '@aws-sdk/client-dynamodb') return { DynamoDBClient: class { async send() { ledgerCalls++; throw new Error('Ledger not needed by probes'); } }, GetItemCommand: class {}, PutItemCommand: class {} };
      return realRequire(specifier);
    }
  };
  new Script(bundle).runInNewContext(context);
  const request = (path, method = 'POST', authorization, body = '{}') => context.exports.handler({ rawPath: '/dev' + path, requestContext: { stage: 'dev', http: { method } }, headers: { authorization }, body });
  const health = await request('/health', 'GET');
  assert.equal(health.statusCode, 200);
  assert.equal(JSON.parse(health.body).service, 'asra-model-interpreter');
  for (const path of ['/v1/interpret', '/v1/live/session', '/v1/live/session/finish']) {
    assert.equal((await request(path)).statusCode, 401);
  }
  for (const body of ['{', JSON.stringify({ sdp: 'invalid', request_nonce: '00000000-0000-0000-0000-000000000000' })]) {
    const response = await request('/v1/live/session', 'POST', 'Bearer fixture-token', body);
    assert.equal(response.statusCode, 400);
    assert.equal(JSON.parse(response.body).error, 'invalid_live_request');
  }
  assert.equal((await request('/v1/interpret', 'POST', 'Bearer fixture-token', '{"transcript":""}')).statusCode, 400);
  assert.equal((await request('/unrecognized')).statusCode, 404);
  assert.equal(paidCalls, 0); assert.equal(ledgerCalls, 0);
});

test('processed-template patch preserves legacy identities, stage, role, auth boundary and limits C1 IAM', () => {
  const original = deployed(); const snapshot = structuredClone(original);
  const updated = patchTemplate(original);
  assert.deepEqual(original, snapshot);
  for (const id of Object.keys(original.Resources).filter(id => !['ModelInterpreterFunction', 'ModelInterpreterApi'].includes(id))) assert.deepEqual(updated.Resources[id], original.Resources[id]);
  for (const path of ['/health', '/v1/interpret']) assert.deepEqual(updated.Resources.ModelInterpreterApi.Properties.Body.paths[path], original.Resources.ModelInterpreterApi.Properties.Body.paths[path]);
  const fn = updated.Resources.ModelInterpreterFunction.Properties;
  assert.equal(fn.Handler, 'index.handler'); assert.equal(fn.Runtime, 'nodejs24.x');
  assert.deepEqual(fn.Role, original.Resources.ModelInterpreterFunction.Properties.Role);
  assert.deepEqual(fn.Environment.Variables.ASRA_SECRET_ARN, { Ref: 'SecretArn' });
  assert.equal(fn.Environment.Variables.ASRA_C1_SMOKE_ID, 'ASRA-C1-20261009-ONE-SMOKE');
  assert.deepEqual(Object.keys(updated.Resources).filter(id => !original.Resources[id]), addedIds);
  assert.deepEqual(updated.Resources.C1LiveBudgetPolicy.Properties.PolicyDocument.Statement[0].Action, ['dynamodb:GetItem', 'dynamodb:PutItem']);
  assert.deepEqual(updated.Resources.C1LiveBudgetPolicy.Properties.PolicyDocument.Statement[0].Resource, { 'Fn::GetAtt': ['C1LiveBudget', 'Arn'] });
  assert.equal(updated.Resources.C1LiveBudget.DeletionPolicy, 'Retain');
  assert.equal(updated.Resources.C1LiveBudget.UpdateReplacePolicy, 'Retain');
  assert.ok(Buffer.byteLength(JSON.stringify(updated)) <= 51200);
  assert.throws(() => patchTemplate(updated), /already present/);
});

test('reconciliation refuses incompatible stack or oversized template before mutation', () => {
  for (const mutate of [
    t => { t.Resources.ModelInterpreterFunction.Properties.Handler = 'src/lambda.handler'; },
    t => { t.Resources.ModelInterpreterFunction.Properties.Code = { S3Bucket: 'other' }; },
    t => { t.Resources.ModelInterpreterFunction.Properties.Role = 'other'; },
    t => { t.Resources.ModelInterpreterApidevStage.Properties.StageName = 'prod'; },
    t => { t.Resources.ModelInterpreterApi.Properties.Body.paths['/health'].get['x-amazon-apigateway-integration'].uri = 'other'; },
    t => { t.Description = 'x'.repeat(51200); }
  ]) { const t = deployed(); mutate(t); assert.throws(() => patchTemplate(t)); }
});

test('repair changes existing Lambda code and fixed environment only; refuses rearming', () => {
  const original = patchTemplate(deployed(), 'original frozen code');
  const before = structuredClone(original); const updated = repairTemplate(original);
  assert.deepEqual(original, before);
  const env = updated.Resources.ModelInterpreterFunction.Properties.Environment.Variables;
  assert.equal(env.ASRA_C1_SMOKE_ID, 'ASRA-C1-20261009-ONE-SMOKE');
  assert.equal(env.ASRA_C1_REPAIR_VERIFICATION_ID, REPAIR_VERIFICATION_ID);
  updated.Resources.ModelInterpreterFunction.Properties.Code = before.Resources.ModelInterpreterFunction.Properties.Code;
  delete env.ASRA_C1_REPAIR_VERIFICATION_ID;
  assert.deepEqual(updated, before);
  assert.throws(() => repairTemplate(repairTemplate(original)), /already configured/);
  for (const mutate of [
    t => { t.Resources.ModelInterpreterFunction.Properties.Environment.Variables.ASRA_C1_SMOKE_ID = 'new'; },
    t => { t.Resources.C1LiveBudget.DeletionPolicy = 'Delete'; },
    t => { delete t.Resources.ModelInterpreterApi.Properties.Body.paths['/v1/live/session']; },
    t => { t.Description = 'x'.repeat(51200); }
  ]) { const t = structuredClone(original); mutate(t); assert.throws(() => repairTemplate(t)); }
});

test('bundled Lambda selects distinct fixed Dynamo key and never touches original item', async () => {
  const realRequire = createRequire(import.meta.url);
  const prefix = realRequire('node:crypto').createHash('sha256').update('fixture-token').digest('hex') + ':';
  const oldKey = prefix + 'ASRA-C1-20261009-ONE-SMOKE';
  const newKey = prefix + REPAIR_VERIFICATION_ID;
  const oldItem = { data: { S: JSON.stringify({ version: 3, leases: [{ state: 'CONFIRMED' }], reserved_seconds: 600 }) } };
  const items = new Map([[oldKey, structuredClone(oldItem)]]), touched = [];
  let providerCalls = 0;
  class GetItemCommand { constructor(input) { this.input = input; } }
  class PutItemCommand { constructor(input) { this.input = input; } }
  const offer = 'v=0\r\nm=audio 9 UDP/TLS/RTP/SAVPF 111\r\nm=application 9 UDP/DTLS/SCTP webrtc-datachannel\r\n';
  const context = { exports: {}, Buffer, performance, structuredClone, AbortSignal,
    process: { env: { ASRA_SECRET_ARN: 'fixture-secret', ASRA_C1_BUDGET_TABLE: 'fixture-table', ASRA_C1_SMOKE_ID: 'ASRA-C1-20261009-ONE-SMOKE', ASRA_C1_REPAIR_VERIFICATION_ID: REPAIR_VERIFICATION_ID } },
    console: { log() {}, error() {} },
    fetch: async () => { providerCalls++; return new Response(JSON.stringify({ session: { id: 'fixture-live' }, transport: { type: 'webrtc', sdp: offer } }), { status: 201 }); },
    require(specifier) {
      if (specifier === '@aws-sdk/client-secrets-manager') return { GetSecretValueCommand: class {}, SecretsManagerClient: class { async send() { return { SecretString: JSON.stringify({ OPENAI_API_KEY: 'fixture-key', ASRA_BACKEND_DEV_TOKEN: 'fixture-token' }) }; } } };
      if (specifier === '@aws-sdk/client-dynamodb') return { GetItemCommand, PutItemCommand, DynamoDBClient: class { async send(command) {
        const input = command.input; const key = input.Key?.pk.S || input.Item?.pk.S; touched.push(key);
        if (command instanceof GetItemCommand) { assert.equal(input.ConsistentRead, true); return { Item: structuredClone(items.get(key)) }; }
        if (input.ConditionExpression === 'attribute_not_exists(pk)') assert.equal(items.has(key), false);
        else assert.equal(items.get(key).version.N, input.ExpressionAttributeValues[':old'].N);
        items.set(key, structuredClone(input.Item)); return {};
      } } };
      return realRequire(specifier);
    }
  };
  new Script(inlineBundle()).runInNewContext(context);
  const request = nonce => context.exports.handler({ rawPath: '/v1/live/session', requestContext: { http: { method: 'POST' } }, headers: { authorization: 'Bearer fixture-token' }, body: JSON.stringify({ sdp: offer, request_nonce: nonce }) });
  assert.equal((await request('fixture-request-0001')).statusCode, 201);
  const snapshot = structuredClone(items.get(newKey));
  assert.equal((await request('fixture-request-0002')).statusCode, 409);
  assert.equal(providerCalls, 1); assert.ok(touched.every(key => key === newKey));
  assert.deepEqual(items.get(oldKey), oldItem); assert.deepEqual(items.get(newKey), snapshot);
  context.process.env.ASRA_C1_REPAIR_VERIFICATION_ID = 'invalid';
  const count = touched.length;
  assert.equal((await request('fixture-request-0003')).statusCode, 503);
  assert.equal(touched.length, count); assert.equal(providerCalls, 1);
});

function repairPlan(withApi = true) {
  const detail = name => ({ Target: { Attribute: 'Properties', Name: name, RequiresRecreation: 'Never' }, Evaluation: 'Static', ChangeSource: 'DirectModification' });
  const fn = { LogicalResourceId: 'ModelInterpreterFunction', ResourceType: 'AWS::Lambda::Function', Action: 'Modify', Replacement: 'False', Scope: ['Properties'], Details: [detail('Code'), detail('Environment')] };
  const api = { LogicalResourceId: 'ModelInterpreterApi', ResourceType: 'AWS::ApiGatewayV2::Api', Action: 'Modify', Replacement: 'False', Scope: ['Properties'], Details: [{ Target: { Attribute: 'Properties', Name: 'Body', RequiresRecreation: 'Never' }, Evaluation: 'Dynamic', ChangeSource: 'ResourceAttribute', CausingEntity: 'ModelInterpreterFunction.Arn' }] };
  return { Status: 'CREATE_COMPLETE', ExecutionStatus: 'AVAILABLE', Changes: (withApi ? [api, fn] : [fn]).map(ResourceChange => ({ Type: 'Resource', ResourceChange })) };
}
test('repair change-set accepts one direct Lambda code/environment change', () => {
  const before = patchTemplate(deployed(), 'frozen baseline'); const updated = repairTemplate(before);
  assert.deepEqual(assertRepairChangeSet(before, updated, repairPlan(false)), { lambda: 1, apiReferencePropagation: 0 });
});
test('unchanged API definition permits only dynamic Lambda ARN propagation', () => {
  const before = patchTemplate(deployed(), 'frozen baseline'); const updated = repairTemplate(before); const plan = repairPlan();
  assert.equal(plan.Changes.length, 2); // Regression: an exactly-one-resource gate would reject this valid dependency report.
  assert.deepEqual(assertRepairChangeSet(before, updated, plan), { lambda: 1, apiReferencePropagation: 1 });
  assert.deepEqual(updated.Resources.ModelInterpreterApi, before.Resources.ModelInterpreterApi);
});
test('repair change-set refuses direct API edits, other dependencies, replacement, duplicates and stale status', () => {
  const before = patchTemplate(deployed(), 'frozen baseline'); const updated = repairTemplate(before);
  for (const mutate of [
    p => { p.Status = 'FAILED'; }, p => { p.ExecutionStatus = 'EXECUTE_COMPLETE'; },
    p => { p.Changes.push(structuredClone(p.Changes[1])); }, p => { p.Changes = [p.Changes[0]]; },
    p => { p.Changes[0].ResourceChange.Action = 'Add'; },
    p => { p.Changes[0].ResourceChange.LogicalResourceId = 'C1LiveBudget'; },
    p => { p.Changes[0].ResourceChange.Replacement = 'Conditional'; },
    p => { p.Changes[1].ResourceChange.Replacement = 'True'; },
    p => { p.Changes[0].Type = 'Other'; },
    p => { p.Changes[0].ResourceChange.Scope.push('Tags'); },
    p => { p.Changes[0].ResourceChange.Details[0].ChangeSource = 'DirectModification'; },
    p => { p.Changes[0].ResourceChange.Details[0].Evaluation = 'Static'; },
    p => { p.Changes[0].ResourceChange.Details[0].CausingEntity = 'OtherFunction.Arn'; },
    p => { delete p.Changes[0].ResourceChange.Details[0].CausingEntity; },
    p => { p.Changes[0].ResourceChange.Details[0].Target.Name = 'Name'; },
    p => { p.Changes[0].ResourceChange.Details[0].Target.RequiresRecreation = 'Always'; },
    p => { p.Changes[1].ResourceChange.Details[0].Target.Name = 'Role'; },
    p => { p.Changes[1].ResourceChange.Details[0].Evaluation = 'Dynamic'; },
    p => { p.Changes[1].ResourceChange.Details.push(structuredClone(p.Changes[1].ResourceChange.Details[0])); }
  ]) { const p = repairPlan(); mutate(p); assert.throws(() => assertRepairChangeSet(before, updated, p)); }
});
test('change-set gate binds reviewed template to exact server source and preserved API', () => {
  const before = patchTemplate(deployed(), 'frozen baseline');
  for (const mutate of [
    t => { t.Resources.ModelInterpreterApi.Properties.Body.paths['/v1/live/session'].post.responses = { '201': { description: 'changed' } }; },
    t => { t.Resources.ModelInterpreterFunction.Properties.Environment.Variables.ASRA_C1_SMOKE_ID = 'changed'; },
    t => { t.Resources.ModelInterpreterFunction.Properties.Code.ZipFile += '\n// changed'; }
  ]) { const t = repairTemplate(before); mutate(t); assert.throws(() => assertRepairChangeSet(before, t, repairPlan())); }
});

test('ASCII wire retains frozen Lambda bytes and all Unicode JSON values', () => {
  const bundle = inlineBundle();
  assert.equal(Buffer.byteLength(bundle), 33480);
  assert.equal(createHash('sha256').update(bundle).digest('hex'), '1eee28250dccefdb23d3c7af5585a0e54fca7dad6ef11a557756ba049313bb63');
  const template = repairTemplate(patchTemplate(deployed(), 'old'));
  template.Description = '한국어 "quoted" \\ path\n😀\u2028\u2029';
  const wire = asciiTemplateJson(template);
  assert.match(wire, /\\u[0-9a-f]{4}/);
  assert.equal(/[^\x00-\x7F]/.test(wire), false);
  assert.deepEqual(JSON.parse(wire), template);
  assert.equal(JSON.parse(wire).Resources.ModelInterpreterFunction.Properties.Code.ZipFile, bundle);
  assert.throws(() => asciiTemplateJson({ text: '한'.repeat(9000) }), /ASCII wire template exceeds/);
});

test('ASCII query accepts object/string body and rejects unsafe or unexpected transport', () => {
  const template = { Resources: {}, text: '한국어😀' };
  const response = value => JSON.stringify(JSON.stringify([value]).replace(/[^\x00-\x7F]/g,
    c => '\\u' + c.charCodeAt(0).toString(16).padStart(4, '0')));
  assert.deepEqual(decodeAsciiTemplate(response(template)), template);
  assert.deepEqual(decodeAsciiTemplate(response(JSON.stringify(template))), template);
  for (const value of ['"한"', '[]', JSON.stringify('[]'), JSON.stringify('[{},{}]'), JSON.stringify('[null]')]) {
    assert.throws(() => decodeAsciiTemplate(value));
  }
});

test('encoding recovery admits only retained question-mark corruption and unchanged active stack', () => {
  const original = patchTemplate(deployed(), 'frozen baseline');
  const reviewed = repairTemplate(original);
  const candidate = structuredClone(reviewed);
  candidate.Resources.ModelInterpreterFunction.Properties.Code.ZipFile = inlineBundle().replace(/[^\x00-\x7F]/g, '?');
  const evidence = { transport: 'ASCII_ESCAPED_JSON', candidate, active: original };
  assert.deepEqual(JSON.parse(assertAsciiRecovery(original, reviewed, evidence, candidate, original)), reviewed);
  for (const mutate of [
    a => { a[1].Resources.ModelInterpreterFunction.Properties.Code.ZipFile += '\n'; },
    a => { a[2].transport = 'UTF-8'; },
    a => { a[3].Resources.ModelInterpreterFunction.Properties.Code.ZipFile += '?'; },
    a => { a[3].Resources.ModelInterpreterApi.Properties.Body.info.title = 'changed'; },
    a => { a[4].Resources.ModelInterpreterFunction.Properties.Environment.Variables.ASRA_C1_REPAIR_VERIFICATION_ID = REPAIR_VERIFICATION_ID; }
  ]) {
    const args = structuredClone([original, reviewed, evidence, candidate, original]);
    mutate(args); assert.throws(() => assertAsciiRecovery(...args));
  }
});

