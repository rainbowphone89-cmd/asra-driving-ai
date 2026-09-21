import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  DEPLOYMENT_COMPATIBILITY_CONTRACT_VERSION,MODEL_SCHEMA_VERSION,MODEL_PATH,FUEL_PATH,CAPABILITIES_PATH,
  LIVE_DEPLOYMENT_CONFIG,CompatibilityStatus,validateModel13Envelope,rejectProviderEnvelopeOnInterpret,
  negotiateCapabilities,validateClientSelection,validateCapabilitiesCache,validateOperationRequestEnvelope,
  validateOperationResponseEnvelope,classifySchemaEvolution,validateOldSerializerProjection,classifyHttpFailure,
  evaluateFeatureFlags,dispatchFence,validateDeploymentManifest,validatePinnedBundle,validateCanaryStrategy,
  nextRolloutEpoch,validateRollbackPlan,validateLedgerRecord,writerFence,stableBudgetKey,validateReplayAcrossVersions,
  validateMigration,FakeMigrationCheckpoint,retainRevocation,validateEvidenceVersions,invalidateClientState,
  validateConsentBinding,resetClientLifecycle,evaluateLegacyAndroidBehavior,evaluateFutureClientOldServer,
  evaluatePlatformParity,projectMeterForConsumer,sanitizeCompatibilityDiagnostic,defaultOfflineCompatibility,
} from "../src/providers/deployment-compatibility-contract.mjs";
import { LIVE_CLOUD_REGISTRY } from "../src/providers/provider-cloud-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";
import { LIVE_IDENTITY_REGISTRY } from "../src/providers/station-identity-contract.mjs";
import { LIVE_PRICE_REGISTRY } from "../src/providers/price-qualification-contract.mjs";
import { LIVE_DETOUR_REGISTRY } from "../src/providers/detour-contract.mjs";

const fx=name=>JSON.parse(fs.readFileSync(new URL("./fixtures/fuel-compatibility/"+name,import.meta.url),"utf8"));
const nav=fx("model-1.3-navigate.json"), toilet=fx("model-1.3-toilet.json"), uns=fx("model-1.3-unsupported.json"), android=fx("android-v0.5.11-parser.json"), fuel=fx("fuel-01-02-physical.json");

const client={
  capabilities_version:"capabilities.v1",client_supported_versions:["fuel-source.v1.0"],
  client_supported_bundles:{"bundle-a":{wire_version:"fuel-source.v1.0",evidence_versions:{g2:"g2.v1",g3:"g3.v1"},capabilities:["PRICE","OPEN"]}},
  platform:"android",app_version:"0.6.0",build_id:"build-1",local_broker_contract_version:"broker.v1",nonce:"n1"
};
const registry={
  environment:"dev",account_scope:"acct-a",allowed_builds:["build-1"],preference:["bundle-a"],
  bundles:{"bundle-a":{wire_version:"fuel-source.v1.0",required_evidence_versions:{g2:"g2.v1",g3:"g3.v1"},required_capabilities:["PRICE","OPEN"],feature_state:"DISABLED",deployment_revision:"dep-1",rollout_epoch:5,capability_revision:"cap-1"}}
};
const scope={authenticated:true,environment:"dev",account_scope:"acct-a"};

test("G8-T01 legacy NAVIGATE_TO golden stays model 1.3",()=>{assert.equal(validateModel13Envelope(nav.payload).valid,true);assert.equal(nav.payload.schema_version,"1.3");});
test("G8-T02 legacy toilet golden has no provider fields",()=>{assert.equal(validateModel13Envelope(toilet.payload).valid,true);assert.equal("wire_version" in toilet.payload,false);});
test("G8-T03 legacy unsupported golden preserves usage/error contract",()=>{assert.equal(validateModel13Envelope(uns.payload).valid,true);assert.equal(uns.payload.action_type,"UNSUPPORTED");});
test("G8-T04 provider schema on interpret path rejected",()=>{assert.equal(rejectProviderEnvelopeOnInterpret({wire_version:"fuel-source.v1.0"}).status,CompatibilityStatus.REJECTED);});
test("G8-T05 missing client versions gives incompatible",()=>{assert.equal(negotiateCapabilities({...client,client_supported_versions:[]},registry,scope).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T06 exact common bundle follows registry preference",()=>{const r=negotiateCapabilities(client,registry,scope);assert.equal(r.selected_bundle,"bundle-a");});
test("G8-T07 no common version blocks",()=>{assert.equal(negotiateCapabilities({...client,client_supported_versions:["x"]},registry,scope).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T08 missing evidence family rejects bundle",()=>{const c=structuredClone(client);delete c.client_supported_bundles["bundle-a"].evidence_versions.g3;assert.equal(negotiateCapabilities(c,registry,scope).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T09 server cannot select unoffered version",()=>{assert.equal(validateClientSelection({selected_version:"x",selected_bundle:"bundle-a"},client).status,CompatibilityStatus.REJECTED);});
test("G8-T10 unknown bootstrap version has no fallback",()=>{assert.equal(negotiateCapabilities({...client,capabilities_version:"capabilities.v9"},registry,scope).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T11 unknown advertised extra version ignored",()=>{const r=negotiateCapabilities({...client,client_supported_versions:["fuel-source.v1.0","future.x"]},registry,scope);assert.equal(r.selected_version,"fuel-source.v1.0");});
test("G8-T12 unknown required capability rejects",()=>{const reg=structuredClone(registry);reg.bundles["bundle-a"].required_capabilities.push("FUTURE");assert.equal(negotiateCapabilities(client,reg,scope).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T13 compatible but disabled stays disabled",()=>{assert.equal(negotiateCapabilities(client,registry,scope).status,CompatibilityStatus.DISABLED);});
test("G8-T14 unallowlisted client build blocks",()=>{assert.equal(negotiateCapabilities({...client,build_id:"other"},registry,scope).status,CompatibilityStatus.REJECTED);});
test("G8-T15 spoofed build without auth blocks",()=>{assert.equal(negotiateCapabilities(client,registry,{...scope,authenticated:false}).status,CompatibilityStatus.REJECTED);});
test("G8-T16 wrong env/account scope rejects",()=>{assert.equal(negotiateCapabilities(client,registry,{authenticated:true,environment:"prod",account_scope:"acct-a"}).status,CompatibilityStatus.REJECTED);});
test("G8-T17 stale capability policy does not enable",()=>{assert.equal(validateCapabilitiesCache({},{now_epoch_ms:1}).status,CompatibilityStatus.STALE);});
test("G8-T18 cache cross build/platform/session rejected",()=>{const e={backend_origin:"b",environment:"d",auth_realm:"r",account_scope:"a",principal:"p",session:"s",platform:"android",build_id:"1",local_broker_version:"b1",offered_set_hash:"h",rollout_epoch:1,capability_revision:"c",expires_at_epoch_ms:10};assert.equal(validateCapabilitiesCache(e,{...e,build_id:"2",now_epoch_ms:1,clock_continuity:true}).status,CompatibilityStatus.STALE);});
test("G8-T19 stale capability after rollback rejected",()=>{const e={backend_origin:"b",environment:"d",auth_realm:"r",account_scope:"a",principal:"p",session:"s",platform:"android",build_id:"1",local_broker_version:"b1",offered_set_hash:"h",rollout_epoch:1,capability_revision:"c",expires_at_epoch_ms:10};assert.equal(validateCapabilitiesCache(e,{...e,rollout_epoch:2,now_epoch_ms:1,clock_continuity:true}).status,CompatibilityStatus.STALE);});
test("G8-T20 opaque handle is not execution token",()=>{assert.equal(defaultOfflineCompatibility().execution_authorized,false);});
test("G8-T21 unknown request field rejected",()=>{assert.equal(validateOperationRequestEnvelope({wire_version:"v",bundle_id:"b",negotiation_handle:"h",operation_payload:{},extra:1}).status,CompatibilityStatus.REJECTED);});
test("G8-T22 unknown response semantic field rejects",()=>{assert.equal(validateOperationResponseEnvelope({wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c",extra:1},{wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c"}).status,CompatibilityStatus.REJECTED);});
test("G8-T23 harmless metadata extension ignored",()=>{const r=validateOperationResponseEnvelope({wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c",metadata_extensions:{trace_hint:{value:"ok"}}},{wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c"});assert.equal(r.status,CompatibilityStatus.COMPATIBLE);});
test("G8-T24 critical extension rejected",()=>{const r=validateOperationResponseEnvelope({wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c",metadata_extensions:{x:{critical:true}}},{wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c"});assert.equal(r.status,CompatibilityStatus.REJECTED);});
test("G8-T25 new required field same version is breaking",()=>{assert.equal(classifySchemaEvolution({kind:"ADD_REQUIRED_FIELD"}).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T26 enum growth is breaking",()=>{assert.equal(classifySchemaEvolution({kind:"ENUM_GROWTH"}).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T27 unit/null/default/meaning changes break",()=>{for(const kind of ["UNIT_CHANGE","NULL_CHANGE","DEFAULT_CHANGE","MEANING_CHANGE"])assert.equal(classifySchemaEvolution({kind}).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T28 lossy old serializer rejected",()=>{assert.equal(validateOldSerializerProjection({drops_safety_requirement:true}).status,CompatibilityStatus.REJECTED);});
test("G8-T29 internal refactor keeps wire but changes deployment",()=>{const r=classifySchemaEvolution({kind:"INTERNAL_REFACTOR"});assert.equal(r.wire_change,false);assert.equal(r.deployment_change,true);});
test("G8-T30 404 is unavailable not station closed",()=>{const r=classifyHttpFailure({status:404});assert.equal(r.station_negative,false);});
test("G8-T31 410 invalidates without guessed URL",()=>{assert.equal(classifyHttpFailure({status:410}).status,CompatibilityStatus.STALE);});
test("G8-T32 503 disabled is not unreachable evidence",()=>{assert.equal(classifyHttpFailure({status:503,typed_code:"PROVIDER_DISABLED"}).station_negative,false);});
test("G8-T33 409 allows bounded rediscovery only",()=>{const r=classifyHttpFailure({status:409,typed_code:"EPOCH_MISMATCH"});assert.equal(r.rediscovery_allowed,true);assert.equal(r.automatic_dispatch,false);});
test("G8-T34 426 does not guess upgrade",()=>{assert.equal(classifyHttpFailure({status:426}).status,CompatibilityStatus.INCOMPATIBLE);});
test("G8-T35 5xx possible attempt remains uncertain",()=>{assert.equal(classifyHttpFailure({status:500,attempt_may_exist:true}).attempt_uncertain,true);});
test("G8-T36 malformed error is bounded unavailable",()=>{assert.equal(classifyHttpFailure({status:500,well_formed:false}).status,CompatibilityStatus.UNKNOWN);});
test("G8-T37 missing flag read defaults off",()=>{assert.equal(evaluateFeatureFlags(null,{}).status,CompatibilityStatus.DISABLED);});
test("G8-T38 DEV flag in prod rejected",()=>{assert.equal(evaluateFeatureFlags({read_ok:true,environment:"dev",account_scope:"a",allowed_builds:["b"]},{environment:"prod",account_scope:"a",build_id:"b"}).status,CompatibilityStatus.REJECTED);});
test("G8-T39 other account flag rejected",()=>{assert.equal(evaluateFeatureFlags({read_ok:true,environment:"dev",account_scope:"a",allowed_builds:["b"]},{environment:"dev",account_scope:"x",build_id:"b"}).status,CompatibilityStatus.REJECTED);});
test("G8-T40 transport flag alone never enables execution",()=>{const r=evaluateFeatureFlags({read_ok:true,environment:"dev",account_scope:"a",allowed_builds:["b"],provider_flow:true,recommendation:false,confirmation:false,navigation:false},{environment:"dev",account_scope:"a",build_id:"b"});assert.equal(r.navigation_enabled,false);});
test("G8-T41 stale worker rejected by kill fence",()=>{assert.equal(dispatchFence({rollout_epoch:1,kill_epoch:1},{read_ok:true,rollout_epoch:2,kill_epoch:2,kill_switch:true}).status,CompatibilityStatus.STALE);});
test("G8-T42 already sent call after kill is not refunded by compatibility",()=>{assert.equal(defaultOfflineCompatibility().dispatch_allowed,false);});
test("G8-T43 $LATEST/alias-only manifest rejected",()=>{assert.equal(validateDeploymentManifest({published_function_version:"$LATEST"}).status,CompatibilityStatus.REJECTED);});
test("G8-T44 same wire mixed deployments cannot splice",()=>{assert.equal(validatePinnedBundle([{deployment_revision:"a",rollout_epoch:1,bundle_id:"b",wire_version:"v",comparison_generation:1},{deployment_revision:"c",rollout_epoch:1,bundle_id:"b",wire_version:"v",comparison_generation:1}]).status,CompatibilityStatus.STALE);});
test("G8-T45 mixed baseline/via generations rejected",()=>{assert.equal(validatePinnedBundle([{deployment_revision:"a",rollout_epoch:1,bundle_id:"b",wire_version:"v",comparison_generation:1},{deployment_revision:"a",rollout_epoch:1,bundle_id:"b",wire_version:"v",comparison_generation:2}]).status,CompatibilityStatus.STALE);});
test("G8-T46 random canary without affinity unproven",()=>{assert.equal(validateCanaryStrategy({kind:"WEIGHTED_RANDOM",session_affinity_proven:false}).status,CompatibilityStatus.UNKNOWN);});
test("G8-T47 response from retired rollout epoch rejected",()=>{assert.equal(validateOperationResponseEnvelope({wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:1,capability_revision:"c"},{wire_version:"v",bundle_id:"b",deployment_revision:"d",rollout_epoch:2,capability_revision:"c"}).status,CompatibilityStatus.STALE);});
test("G8-T48 rollback to same binary still increments epoch",()=>{assert.equal(nextRolloutEpoch(5),6);});
test("G8-T49 compatible rollback retains state disabled",()=>{const r=validateRollbackPlan({kill_switch_off_before_switch:true,new_rollout_epoch:2,old_rollout_epoch:1,restore_pre_spend_snapshot:false,delete_recreate_ledger:false,reset_quota:false,reset_replay:false,target_can_read_current_ledger:true,target_disabled_verified:true});assert.equal(r.state_retained,true);assert.equal(r.flow_enabled,false);});
test("G8-T50 incompatible rollback target becomes settlement-only",()=>{assert.equal(validateRollbackPlan({kill_switch_off_before_switch:true,new_rollout_epoch:2,old_rollout_epoch:1,target_can_read_current_ledger:false}).status,CompatibilityStatus.SETTLEMENT_ONLY);});
test("G8-T51 pre-spend snapshot restore forbidden",()=>{assert.equal(validateRollbackPlan({kill_switch_off_before_switch:true,new_rollout_epoch:2,old_rollout_epoch:1,restore_pre_spend_snapshot:true,target_can_read_current_ledger:true,target_disabled_verified:true}).status,CompatibilityStatus.REJECTED);});
test("G8-T52 delete/recreate ledger rollback forbidden",()=>{assert.equal(validateRollbackPlan({kill_switch_off_before_switch:true,new_rollout_epoch:2,old_rollout_epoch:1,delete_recreate_ledger:true,target_can_read_current_ledger:true,target_disabled_verified:true}).status,CompatibilityStatus.REJECTED);});
test("G8-T53 unknown ledger schema freezes budget",()=>{assert.equal(validateLedgerRecord({ledger_schema_version:"x"},{readable_versions:["y"],known_states:[]}).status,CompatibilityStatus.DISABLED);});
test("G8-T54 new worker reads certified old state exactly",()=>{const rec={record_kind:"attempt",ledger_schema_version:"v1",state_machine_version:"sm1",min_reader:"r1",min_writer:"w1",writer_epoch:1,attempt_id:"a",account_budget_key:"k",quota_units:1,state:"RESERVED"};assert.equal(validateLedgerRecord(rec,{readable_versions:["v1"],known_states:["RESERVED"]}).status,CompatibilityStatus.COMPATIBLE);});
test("G8-T55 old writer fenced after epoch change",()=>{assert.equal(writerFence({writer_epoch:2,ledger_schema_version:"v1"},{expected_writer_epoch:1,writable_versions:["v1"]}).status,CompatibilityStatus.STALE);});
test("G8-T56 deployment revision not part of budget key",()=>{assert.equal(stableBudgetKey({provider_account:"a",product:"p",quota_window:"w",deployment_revision:"x"}),stableBudgetKey({provider_account:"a",product:"p",quota_window:"w",deployment_revision:"y"}));});
test("G8-T57 credential rotation not part of budget key",()=>{assert.equal(stableBudgetKey({provider_account:"a",product:"p",quota_window:"w",credential:"1"}),stableBudgetKey({provider_account:"a",product:"p",quota_window:"w",credential:"2"}));});
test("G8-T58 same nonce across versions dedups",()=>{assert.equal(validateReplayAcrossVersions({nonce:"n",principal:"p",session:"s",body_commitment:"c",context_generation:1,version:"v1"},{nonce:"n",principal:"p",session:"s",body_commitment:"c",context_generation:1,version:"v2"}).deduplicated,true);});
test("G8-T59 same nonce changed commitment mismatches",()=>{assert.equal(validateReplayAcrossVersions({nonce:"n",principal:"p",session:"s",body_commitment:"a",context_generation:1},{nonce:"n",principal:"p",session:"s",body_commitment:"b",context_generation:1}).status,CompatibilityStatus.REJECTED);});
test("G8-T60 in-flight migration rewrite forbidden",()=>{assert.equal(validateMigration({state:"DISPATCH_COMMITTED"},{rewrite_inflight:true}).status,CompatibilityStatus.REJECTED);});
test("G8-T61 reserved release requires fenced undispatched proof",()=>{assert.equal(validateMigration({state:"RESERVED"},{rewrite_inflight:false,release_reserved:true,fenced_proof_undispatched:false}).status,CompatibilityStatus.REJECTED);});
test("G8-T62 dispatched/uncertain stays settlement-only no refund",()=>{const r=validateMigration({state:"SETTLED_UNCERTAIN"},{rewrite_inflight:false});assert.equal(r.status,CompatibilityStatus.SETTLEMENT_ONLY);assert.equal(r.refund_allowed,false);});
test("G8-T63 terminal one-to-one migration conserves identity/count",()=>{assert.equal(validateMigration({state:"SETTLED_KNOWN"},{one_to_one:true,counter_conserved:true,attempt_identity_preserved:true,migration_id:"m1"}).status,CompatibilityStatus.COMPATIBLE);});
test("G8-T64 duplicate migration checkpoint is idempotent",()=>{const m=new FakeMigrationCheckpoint();assert.equal(m.apply("x",1).applied,true);assert.equal(m.apply("x",1).duplicate,true);});
test("G8-T65 interrupted migration restart retains checkpoint",()=>{const m=new FakeMigrationCheckpoint();m.apply("x",2);assert.equal(m.apply("x",2).total,2);});
test("G8-T66 rollback never restores revoked rights",()=>{assert.equal(retainRevocation({revoked:true},{revoked:false}).revoked,true);});
test("G8-T67 unknown G1/G3/G4/G5/G6 version blocks broker",()=>{assert.equal(validateEvidenceVersions({g1:"1",g3:"1",g4:"1",g5:"1",g6:"1"},{g1:"1",g3:"1",g4:"x",g5:"1",g6:"1"}).status,CompatibilityStatus.REJECTED);});
test("G8-T68 backend revision invalidates proposal/ranking",()=>{const r=invalidateClientState({proposal:{},ranking:{},consent:{}}, "BACKEND_REVISION_CHANGED");assert.equal(r.proposal,null);assert.equal(r.ranking,null);});
test("G8-T69 generation change invalidates consent even same payload",()=>{assert.equal(validateConsentBinding({backend_revision:"a",rollout_epoch:1,response_generation:1,proposal_revision:"p",identity_revision:"i",route_revision:"r",price_revision:"x"},{backend_revision:"a",rollout_epoch:1,response_generation:2,proposal_revision:"p",identity_revision:"i",route_revision:"r",price_revision:"x"}).requires_new_confirmation,true);});
test("G8-T70 current Android unknown-enum behavior recorded, not certified safe",()=>{const r=evaluateLegacyAndroidBehavior({fixture:android,serverEmitsNewModelEnum:true});assert.equal(r.unknown_enum_filtering,true);assert.equal(r.safe_to_emit_new_model_enum,false);});
test("G8-T71 v0.5.10 report safe block fixture preserved",()=>{assert.equal(fuel.fuel01.execution_blocked,true);assert.equal(fuel.fuel01.report_revision_binding,true);});
test("G8-T72 v0.5.11 empty registry fixture preserved",()=>{assert.equal(fuel.fuel02.live_registry,"EMPTY");assert.equal(fuel.fuel02.reachability_state,"UNKNOWN");});
test("G8-T73 future client old server is safely unavailable",()=>{const r=evaluateFutureClientOldServer({provider_endpoint_status:404,model_legacy_ok:true});assert.equal(r.status,CompatibilityStatus.DISABLED);assert.equal(r.model_legacy_ok,true);});
test("G8-T74 downgrade/reinstall/restart clears local state but not budget",()=>{const r=resetClientLifecycle({capability:{},evidence:{},proposal:{},consent:{}});assert.equal(r.consent,null);assert.equal(r.server_budget_reset,false);});
test("G8-T75 future iOS vector must match wire/fail-closed semantics",()=>{const a={wire_version:"v",bundle_id:"b",fail_closed:true,mandatory_evidence_floor:"f"};const r=evaluatePlatformParity(a,{...a});assert.equal(r.status,CompatibilityStatus.COMPATIBLE);assert.equal(r.physical_ios_parity_proven,false);});
test("G8-T76 unknown nonmonetary extension can be ignored only by supported schema",()=>{const r=projectMeterForConsumer({meter_schema_version:"m1",components:[{type:"BASE",monetary:false}]},{supported_schema_versions:["m1"],supported_component_types:["BASE"]});assert.equal(r.accounting_complete,true);});
test("G8-T77 unknown monetary component remains incomplete never zero",()=>{const r=projectMeterForConsumer({meter_schema_version:"m1",components:[{type:"NEW_COST",monetary:true}]},{supported_schema_versions:["m1"],supported_component_types:["BASE"]});assert.equal(r.accounting_complete,false);});
test("G8-T78 old telemetry consumer blocks unsupported schema",()=>{assert.equal(projectMeterForConsumer({meter_schema_version:"m2",components:[]},{supported_schema_versions:["m1"],supported_component_types:[]}).status,CompatibilityStatus.UNKNOWN);});
test("G8-T79 version/error diagnostics contain no payload canaries",()=>{const s=JSON.stringify(sanitizeCompatibilityDiagnostic({event:"ERR",status:"X",wire_version:"v",reason:"bad",secret:"SECRET",lat:36.8,transcript:"fuel"}));for(const x of ["SECRET","36.8","fuel"])assert.equal(s.includes(x),false);});
test("G8-T80 all-default offline config never dispatches/executes",()=>{assert.equal(LIVE_DEPLOYMENT_CONFIG.provider_flow_enabled,false);assert.equal(LIVE_CLOUD_REGISTRY.live_enabled,false);assert.equal(OPINET_RUNTIME_CONFIG.enabled,false);assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled,false);assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);assert.equal(LIVE_PRICE_REGISTRY.enabled,false);assert.equal(LIVE_DETOUR_REGISTRY.enabled,false);const r=defaultOfflineCompatibility();assert.equal(r.dispatch_allowed,false);assert.equal(r.execution_authorized,false);assert.equal(MODEL_PATH,"/v1/interpret");assert.equal(FUEL_PATH,"/v1/fuel-source");assert.equal(CAPABILITIES_PATH,"/v1/fuel-source/capabilities");const schema=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-deployment-compatibility.schema.json",import.meta.url),"utf8"));assert.equal(schema.properties.contract_version.const,DEPLOYMENT_COMPATIBILITY_CONTRACT_VERSION);});
