export const DEPLOYMENT_COMPATIBILITY_CONTRACT_VERSION = "fuel-deployment-compatibility.v1";
export const MODEL_SCHEMA_VERSION = "1.3";
export const MODEL_PATH = "/v1/interpret";
export const FUEL_PATH = "/v1/fuel-source";
export const CAPABILITIES_PATH = "/v1/fuel-source/capabilities";

export const LIVE_DEPLOYMENT_CONFIG = Object.freeze({
  provider_flow_enabled: false,
  recommendation_enabled: false,
  confirmation_enabled: false,
  navigation_enabled: false,
  rollout_epoch: null,
  capability_revision: null,
  certified_bundles: Object.freeze([]),
});

export const CompatibilityStatus = Object.freeze({
  COMPATIBLE: "COMPATIBLE",
  INCOMPATIBLE: "INCOMPATIBLE",
  DISABLED: "DISABLED",
  STALE: "STALE",
  UNKNOWN: "UNKNOWN",
  REJECTED: "REJECTED",
  SETTLEMENT_ONLY: "SETTLEMENT_ONLY",
});

const CRITICAL_EXTENSION_KEYS = new Set([
  "execution_authorized","dispatch_allowed","rights","entitlement","policy",
  "evidence","price","reachability","open_now","open_at_arrival","detour",
]);

function plain(v){ return v!==null && typeof v==="object" && !Array.isArray(v); }
function uniq(a){ return [...new Set(a)]; }
function result(status,reasons=[],extra={}){
  return {
    contract_version: DEPLOYMENT_COMPATIBILITY_CONTRACT_VERSION,
    status,
    dispatch_allowed:false,
    execution_authorized:false,
    reasons:uniq(reasons),
    ...extra,
  };
}
function reject(reason,extra={}){ return result(CompatibilityStatus.REJECTED,[reason],extra); }
function incompatible(reason,extra={}){ return result(CompatibilityStatus.INCOMPATIBLE,[reason],extra); }
function unknown(reason,extra={}){ return result(CompatibilityStatus.UNKNOWN,[reason],extra); }
function stale(reason,extra={}){ return result(CompatibilityStatus.STALE,[reason],extra); }

export function validateModel13Envelope(value){
  if(!plain(value)) return {valid:false,reasons:["MODEL_ENVELOPE_NOT_OBJECT"]};
  const allowed=new Set([
    "schema_version","action_type","destination_query","locality_hint","scenario",
    "needs_terra","reason_code","model_used","escalated","attempts","usage",
  ]);
  const required=[...allowed];
  const missing=required.filter(k=>!(k in value));
  const extra=Object.keys(value).filter(k=>!allowed.has(k));
  if(value.schema_version!==MODEL_SCHEMA_VERSION) return {valid:false,reasons:["MODEL_SCHEMA_VERSION_CHANGED"]};
  if(missing.length) return {valid:false,reasons:["MODEL_REQUIRED_FIELD_MISSING"]};
  if(extra.length) return {valid:false,reasons:["MODEL_EXTRA_FIELD"]};
  if(!["NAVIGATE_TO","RESOLVE_SCENARIO","UNSUPPORTED"].includes(value.action_type)) return {valid:false,reasons:["MODEL_ACTION_ENUM_CHANGED"]};
  return {valid:true,reasons:[]};
}

export function rejectProviderEnvelopeOnInterpret(value){
  if(plain(value) && ("wire_version" in value || "bundle_id" in value || "evidence_results" in value)) {
    return reject("PROVIDER_MODEL_CONFLATION");
  }
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function negotiateCapabilities(request, registry, scope){
  if(!plain(request) || request.capabilities_version!=="capabilities.v1") return incompatible("BOOTSTRAP_VERSION_UNSUPPORTED");
  if(!Array.isArray(request.client_supported_versions) || request.client_supported_versions.length===0) return incompatible("CLIENT_SUPPORTED_VERSIONS_MISSING");
  if(!plain(request.client_supported_bundles)) return incompatible("CLIENT_SUPPORTED_BUNDLES_MISSING");
  if(!plain(registry) || !Array.isArray(registry.preference) || !plain(registry.bundles)) return unknown("SERVER_REGISTRY_UNAVAILABLE");
  if(scope?.authenticated!==true) return reject("AUTH_SCOPE_REQUIRED");
  if(scope.environment!==registry.environment || scope.account_scope!==registry.account_scope) return reject("SCOPE_MISMATCH");
  if(!registry.allowed_builds?.includes(request.build_id)) return reject("CLIENT_BUILD_NOT_ALLOWED");

  for(const bundleId of registry.preference){
    const server=registry.bundles[bundleId];
    const client=request.client_supported_bundles[bundleId];
    if(!server || !client) continue;
    if(!request.client_supported_versions.includes(server.wire_version)) continue;
    if(client.wire_version!==server.wire_version) continue;
    const reqFamilies=server.required_evidence_versions??{};
    const famOk=Object.entries(reqFamilies).every(([k,v])=>client.evidence_versions?.[k]===v);
    if(!famOk) continue;
    const knownCaps=new Set(client.capabilities??[]);
    if((server.required_capabilities??[]).some(c=>!knownCaps.has(c))) continue;
    return result(server.feature_state==="DISABLED"?CompatibilityStatus.DISABLED:CompatibilityStatus.COMPATIBLE,[],{
      selected_version:server.wire_version,
      selected_bundle:bundleId,
      feature_state:server.feature_state,
      deployment_revision:server.deployment_revision,
      rollout_epoch:server.rollout_epoch,
      capability_revision:server.capability_revision,
      server_supported_versions:uniq(Object.values(registry.bundles).map(x=>x.wire_version)),
    });
  }
  return incompatible("NO_COMMON_CERTIFIED_BUNDLE",{selected_version:null,selected_bundle:null});
}

export function validateClientSelection(selection, offered){
  if(!plain(selection) || !selection.selected_version || !selection.selected_bundle) return incompatible("SELECTION_MISSING");
  if(!offered.client_supported_versions?.includes(selection.selected_version)) return reject("SERVER_SELECTED_UNOFFERED_VERSION");
  const b=offered.client_supported_bundles?.[selection.selected_bundle];
  if(!b || b.wire_version!==selection.selected_version) return reject("SERVER_SELECTED_UNOFFERED_BUNDLE");
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function validateCapabilitiesCache(entry,current){
  if(!plain(entry)) return stale("CAPABILITY_CACHE_MISSING");
  const keys=["backend_origin","environment","auth_realm","account_scope","principal","session","platform","build_id","local_broker_version","offered_set_hash"];
  if(keys.some(k=>entry[k]!==current[k])) return stale("CAPABILITY_CACHE_PARTITION_MISMATCH");
  if(entry.rollout_epoch!==current.rollout_epoch || entry.capability_revision!==current.capability_revision) return stale("CAPABILITY_CACHE_EPOCH_STALE");
  if(!Number.isFinite(entry.expires_at_epoch_ms) || current.now_epoch_ms>=entry.expires_at_epoch_ms) return stale("CAPABILITY_CACHE_EXPIRED");
  if(current.clock_continuity!==true) return stale("CAPABILITY_CACHE_CLOCK_UNKNOWN");
  return result(CompatibilityStatus.COMPATIBLE,[],{cache_valid:true});
}

const REQUEST_FIELDS=new Set([
  "wire_version","bundle_id","negotiation_handle","expected_deployment_revision",
  "expected_rollout_epoch","expected_capability_revision","context_generation",
  "idempotency_nonce","operation_payload",
]);
const RESPONSE_FIELDS=new Set([
  "wire_version","bundle_id","logical_request_id","context_generation","nonce_commitment",
  "deployment_revision","rollout_epoch","capability_revision","response_generation",
  "profile_epoch_refs","outcome","evidence_results","coverage","error","metadata_extensions",
]);

export function validateOperationRequestEnvelope(value){
  if(!plain(value)) return reject("REQUEST_NOT_OBJECT");
  const unknown=Object.keys(value).filter(k=>!REQUEST_FIELDS.has(k));
  if(unknown.length) return reject("UNKNOWN_REQUEST_FIELD");
  if(!value.wire_version || !value.bundle_id || !value.negotiation_handle || !plain(value.operation_payload)) return reject("REQUEST_REQUIRED_FIELD_MISSING");
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function validateOperationResponseEnvelope(value, expected){
  if(!plain(value)) return reject("RESPONSE_NOT_OBJECT");
  const unknown=Object.keys(value).filter(k=>!RESPONSE_FIELDS.has(k));
  if(unknown.length) return reject("UNKNOWN_RESPONSE_SEMANTIC_FIELD");
  if(value.wire_version!==expected.wire_version || value.bundle_id!==expected.bundle_id) return incompatible("RESPONSE_VERSION_BUNDLE_MISMATCH");
  if(value.deployment_revision!==expected.deployment_revision || value.rollout_epoch!==expected.rollout_epoch || value.capability_revision!==expected.capability_revision) return stale("RESPONSE_EPOCH_STALE");
  const ext=value.metadata_extensions??{};
  if(!plain(ext)) return reject("EXTENSION_CONTAINER_INVALID");
  for(const [k,v] of Object.entries(ext)){
    if(CRITICAL_EXTENSION_KEYS.has(k) || v?.critical===true) return reject("CRITICAL_EXTENSION_REJECTED");
  }
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function classifySchemaEvolution(change){
  if(!plain(change)) return reject("EVOLUTION_DESCRIPTOR_INVALID");
  if(change.kind==="INTERNAL_REFACTOR") return result(CompatibilityStatus.COMPATIBLE,[],{wire_change:false,deployment_change:true});
  if(change.kind==="HARMLESS_METADATA_EXTENSION") return result(CompatibilityStatus.COMPATIBLE,[],{wire_change:false,extension_only:true});
  const breakingKinds=new Set(["ADD_REQUIRED_FIELD","REMOVE_FIELD","RENAME_FIELD","TYPE_CHANGE","UNIT_CHANGE","NULL_CHANGE","DEFAULT_CHANGE","MEANING_CHANGE","ENUM_GROWTH","SAFETY_REQUIREMENT","TIGHTEN_VALIDATION"]);
  if(breakingKinds.has(change.kind)) return incompatible("BREAKING_SCHEMA_CHANGE",{requires_new_exact_version:true});
  if(change.kind==="ADD_OPTIONAL_SEMANTIC_FIELD") return incompatible("NEW_EXACT_SCHEMA_REQUIRED",{requires_new_exact_version:true});
  return unknown("EVOLUTION_KIND_UNKNOWN");
}

export function validateOldSerializerProjection(projection){
  if(!plain(projection) || projection.drops_safety_requirement===true || projection.drops_unknown_cost===true || projection.drops_mandatory_evidence===true) return reject("LOSSY_OLD_SERIALIZER_PROJECTION");
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function classifyHttpFailure({status,typed_code=null,attempt_may_exist=false,well_formed=true}){
  if(!well_formed) return result(CompatibilityStatus.UNKNOWN,["MALFORMED_PROVIDER_ERROR"],{station_negative:false});
  if(status===404) return result(CompatibilityStatus.UNKNOWN,["PROVIDER_ENDPOINT_ABSENT"],{station_negative:false});
  if(status===410) return stale("PROVIDER_ENDPOINT_RETIRED",{station_negative:false});
  if(status===409) return stale(typed_code??"NEGOTIATION_STALE",{rediscovery_allowed:true,automatic_dispatch:false});
  if(status===426) return incompatible("PROTOCOL_UPGRADE_REQUIRED");
  if(status===503) return result(CompatibilityStatus.DISABLED,[typed_code??"PROVIDER_DISABLED"],{station_negative:false});
  if(status===429) return result(CompatibilityStatus.UNKNOWN,["QUOTA_OR_ADMISSION_THROTTLED"],{station_negative:false});
  if(status>=500 || status===0) return result(CompatibilityStatus.UNKNOWN,["INDETERMINATE_PROVIDER_FAILURE"],{attempt_uncertain:attempt_may_exist,station_negative:false});
  return result(CompatibilityStatus.UNKNOWN,["PROVIDER_FLOW_UNAVAILABLE"],{station_negative:false});
}

export function evaluateFeatureFlags(control,scope){
  if(!plain(control) || control.read_ok!==true) return result(CompatibilityStatus.DISABLED,["FLAG_CONTROL_UNAVAILABLE"]);
  if(control.environment!==scope.environment || control.account_scope!==scope.account_scope) return reject("FLAG_SCOPE_MISMATCH");
  if(!control.allowed_builds?.includes(scope.build_id)) return reject("FLAG_BUILD_MISMATCH");
  if(control.kill_switch===true) return result(CompatibilityStatus.DISABLED,["KILL_SWITCH_ACTIVE"],{kill_epoch:control.kill_epoch});
  const featureState=control.provider_flow===true ? "SUPPORTED_BUT_DISABLED_BY_DOWNSTREAM" : "DISABLED";
  return result(control.provider_flow===true?CompatibilityStatus.COMPATIBLE:CompatibilityStatus.DISABLED,[],{
    feature_state:featureState,
    recommendation_enabled:control.recommendation===true,
    confirmation_enabled:control.confirmation===true,
    navigation_enabled:control.navigation===true,
    flag_epoch:control.flag_epoch,
    kill_epoch:control.kill_epoch,
  });
}

export function dispatchFence(worker,control){
  if(!plain(worker)||!plain(control)||control.read_ok!==true) return reject("DISPATCH_FENCE_UNAVAILABLE");
  if(worker.rollout_epoch!==control.rollout_epoch || worker.kill_epoch!==control.kill_epoch || control.kill_switch===true) return stale("DISPATCH_FENCE_REJECTED");
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function validateDeploymentManifest(manifest){
  if(!plain(manifest)) return reject("MANIFEST_MISSING");
  const required=[
    "source_sha","source_tree","artifact_digest","schema_hashes","endpoint_map","client_build_allow_list",
    "published_function_version","deployment_revision","runtime_version","runtime_management_mode","region",
    "environment","reader_versions","writer_versions","settlement_versions","state_epoch","control_epoch",
    "profile_epochs","migration_plan_id","rollback_target","ci_runs","fixture_hashes","iam_resource_diff",
  ];
  if(required.some(k=>manifest[k]==null || manifest[k]==="")) return reject("MANIFEST_INCOMPLETE");
  if(manifest.published_function_version==="$LATEST" || manifest.alias_only===true) return reject("MANIFEST_DEPLOYMENT_ID_UNQUALIFIED");
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function validatePinnedBundle(responses){
  if(!Array.isArray(responses)||responses.length===0) return reject("BUNDLE_RESPONSES_MISSING");
  const first=responses[0];
  const keys=["deployment_revision","rollout_epoch","bundle_id","wire_version","comparison_generation"];
  for(const r of responses){
    if(keys.some(k=>r[k]!==first[k])) return stale("MIXED_DEPLOYMENT_OR_GENERATION_BUNDLE");
  }
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function validateCanaryStrategy(strategy){
  if(!plain(strategy)) return reject("CANARY_PLAN_MISSING");
  if(strategy.kind==="WEIGHTED_RANDOM" && strategy.session_affinity_proven!==true) return unknown("CANARY_SESSION_AFFINITY_UNPROVEN");
  if(strategy.kind==="EXPLICIT_DEV_COHORT" && strategy.auth_controlled===true && strategy.manifest_pinned===true) return result(CompatibilityStatus.COMPATIBLE,[]);
  return unknown("CANARY_PLAN_UNQUALIFIED");
}

export function nextRolloutEpoch(previous){
  if(!Number.isSafeInteger(previous)||previous<0) throw new Error("Invalid rollout epoch.");
  return previous+1;
}

export function validateRollbackPlan(plan){
  if(!plain(plan)) return reject("ROLLBACK_PLAN_MISSING");
  if(plan.kill_switch_off_before_switch!==true || plan.new_rollout_epoch<=plan.old_rollout_epoch) return reject("ROLLBACK_CONTROL_EPOCH_INVALID");
  if(plan.restore_pre_spend_snapshot===true || plan.delete_recreate_ledger===true || plan.reset_quota===true || plan.reset_replay===true) return reject("ROLLBACK_STATE_RESET_FORBIDDEN");
  if(plan.target_can_read_current_ledger!==true){
    return result(CompatibilityStatus.SETTLEMENT_ONLY,["ROLLBACK_LEDGER_READER_INCOMPATIBLE"],{flow_enabled:false});
  }
  if(plan.target_disabled_verified!==true) return reject("ROLLBACK_TARGET_NOT_DISABLED");
  return result(CompatibilityStatus.COMPATIBLE,[],{flow_enabled:false,state_retained:true});
}

export function validateLedgerRecord(record,worker){
  if(!plain(record)) return reject("LEDGER_RECORD_MISSING");
  const required=["record_kind","ledger_schema_version","state_machine_version","min_reader","min_writer","writer_epoch","attempt_id","account_budget_key","quota_units"];
  if(required.some(k=>record[k]==null)) return result(CompatibilityStatus.DISABLED,["LEDGER_INCOMPATIBLE"],{budget_frozen:true});
  if(!worker.readable_versions?.includes(record.ledger_schema_version)) return result(CompatibilityStatus.DISABLED,["LEDGER_READER_INCOMPATIBLE"],{budget_frozen:true});
  if(!worker.known_states?.includes(record.state)) return result(CompatibilityStatus.DISABLED,["LEDGER_STATE_UNKNOWN"],{budget_frozen:true});
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function writerFence(record,worker){
  if(record.writer_epoch!==worker.expected_writer_epoch) return stale("LEDGER_WRITER_EPOCH_CHANGED");
  if(!worker.writable_versions?.includes(record.ledger_schema_version)) return reject("LEDGER_WRITER_INCOMPATIBLE");
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function stableBudgetKey({provider_account,product,quota_window}){
  return [provider_account,product,quota_window].join("|");
}

export function validateReplayAcrossVersions(previous,next){
  if(previous.nonce!==next.nonce) return result(CompatibilityStatus.COMPATIBLE,[],{new_nonce:true});
  if(previous.principal!==next.principal || previous.session!==next.session) return reject("REPLAY_SCOPE_MISMATCH");
  if(previous.body_commitment===next.body_commitment && previous.context_generation===next.context_generation) return result(CompatibilityStatus.COMPATIBLE,[],{deduplicated:true,new_dispatch:false});
  return reject("REQUEST_MISMATCH");
}

export function validateMigration(record,plan){
  if(!plain(record)||!plain(plan)) return reject("MIGRATION_INPUT_MISSING");
  if(["RESERVED","DISPATCH_COMMITTED","SETTLED_UNCERTAIN"].includes(record.state) && plan.rewrite_inflight===true) return reject("INFLIGHT_REWRITE_FORBIDDEN");
  if(record.state==="RESERVED" && plan.release_reserved===true && plan.fenced_proof_undispatched!==true) return reject("RESERVED_RELEASE_PROOF_REQUIRED");
  if(["DISPATCH_COMMITTED","SETTLED_UNCERTAIN"].includes(record.state)) return result(CompatibilityStatus.SETTLEMENT_ONLY,["INFLIGHT_HELD_FOR_SETTLEMENT"],{refund_allowed:false});
  if(plan.one_to_one!==true || plan.counter_conserved!==true || plan.attempt_identity_preserved!==true || !plan.migration_id) return reject("TERMINAL_MIGRATION_NOT_LOSSLESS");
  return result(CompatibilityStatus.COMPATIBLE,[],{migration_id:plan.migration_id});
}

export class FakeMigrationCheckpoint {
  constructor(){ this.done=new Set(); this.counts=new Map(); }
  apply(id,delta){
    if(this.done.has(id)) return {applied:false,duplicate:true,total:this.counts.get(id)??delta};
    this.done.add(id);this.counts.set(id,delta);return {applied:true,duplicate:false,total:delta};
  }
}

export function retainRevocation(current,rollbackProfile){
  if(current?.revoked===true) return {revoked:true,source:"CURRENT_CONTROL"};
  return {revoked:rollbackProfile?.revoked===true,source:"ROLLBACK_PROFILE"};
}

export function validateEvidenceVersions(required,current){
  for(const [family,version] of Object.entries(required??{})){
    if(current?.[family]!==version) return reject("EVIDENCE_VERSION_UNKNOWN",{family});
  }
  return result(CompatibilityStatus.COMPATIBLE,[]);
}

export function invalidateClientState(state,event){
  const invalidating=new Set([
    "BACKEND_REVISION_CHANGED","ROLLOUT_EPOCH_CHANGED","CAPABILITY_REVISION_CHANGED","PROFILE_REVOKED",
    "APP_DOWNGRADE","APP_REINSTALL","PROCESS_RESTART","NEW_SESSION","CLOCK_CONTINUITY_LOST",
    "G1_REVISION_CHANGED","G3_REVISION_CHANGED","G4_REVISION_CHANGED","G5_REVISION_CHANGED","G6_REVISION_CHANGED",
  ]);
  if(invalidating.has(event)) return {...state,capability:null,evidence:null,proposal:null,ranking:null,consent:null,requires_new_confirmation:true};
  return {...state};
}

export function validateConsentBinding(consent,current){
  const fields=["backend_revision","rollout_epoch","response_generation","proposal_revision","identity_revision","route_revision","price_revision"];
  if(!plain(consent)||fields.some(k=>consent[k]!==current[k])) return stale("CONSENT_BINDING_STALE",{requires_new_confirmation:true});
  return result(CompatibilityStatus.COMPATIBLE,[],{requires_new_confirmation:false});
}

export function resetClientLifecycle(localState){
  return {
    ...localState,
    capability:null,
    evidence:null,
    proposal:null,
    ranking:null,
    consent:null,
    server_budget_reset:false,
  };
}

export function evaluateLegacyAndroidBehavior({fixture,serverEmitsNewModelEnum=false}){
  if(!plain(fixture)||fixture.provenance!=="CURRENT_SOURCE_EMULATION") return unknown("ANDROID_DECODER_PROVENANCE_OPEN");
  return {
    status:CompatibilityStatus.COMPATIBLE,
    unknown_enum_filtering:fixture.unknown_enum_filtering===true,
    server_must_not_widen_model_13:true,
    safe_to_emit_new_model_enum:serverEmitsNewModelEnum?false:false,
    dispatch_allowed:false,
    execution_authorized:false,
    reasons:[],
  };
}

export function evaluateFutureClientOldServer({provider_endpoint_status,model_legacy_ok=true}){
  if(!model_legacy_ok) return reject("MODEL_LEGACY_REGRESSION");
  if([404,410,503].includes(provider_endpoint_status)) return result(CompatibilityStatus.DISABLED,["PROVIDER_FLOW_UNAVAILABLE"],{model_legacy_ok:true});
  return unknown("OLD_SERVER_PROVIDER_STATE_UNKNOWN",{model_legacy_ok:true});
}

export function evaluatePlatformParity(androidVector,iosVector){
  if(!plain(androidVector)||!plain(iosVector)) return unknown("PLATFORM_PARITY_FIXTURE_MISSING");
  const keys=["wire_version","bundle_id","fail_closed","mandatory_evidence_floor"];
  if(keys.some(k=>androidVector[k]!==iosVector[k])) return incompatible("PLATFORM_PARITY_MISMATCH");
  return result(CompatibilityStatus.COMPATIBLE,[],{physical_ios_parity_proven:false});
}

export function projectMeterForConsumer(event,consumer){
  if(!plain(event)||!plain(consumer)) return unknown("METER_COMPATIBILITY_UNKNOWN");
  if(!consumer.supported_schema_versions?.includes(event.meter_schema_version)) return unknown("METER_SCHEMA_UNSUPPORTED",{accounting_complete:false});
  const unknownMonetary=(event.components??[]).some(c=>c.monetary===true && !consumer.supported_component_types?.includes(c.type));
  if(unknownMonetary) return unknown("METER_MONETARY_COMPONENT_UNKNOWN",{accounting_complete:false,total:null});
  const projection={meter_schema_version:event.meter_schema_version,known_components:(event.components??[]).filter(c=>consumer.supported_component_types?.includes(c.type))};
  return result(CompatibilityStatus.COMPATIBLE,[],{accounting_complete:true,projection});
}

export function sanitizeCompatibilityDiagnostic(input={}){
  return {
    event: typeof input.event==="string"?input.event.slice(0,64):"COMPAT_EVENT",
    status: typeof input.status==="string"?input.status.slice(0,40):null,
    wire_version: typeof input.wire_version==="string"?input.wire_version.slice(0,64):null,
    bundle_id: typeof input.bundle_id==="string"?input.bundle_id.slice(0,64):null,
    deployment_revision: typeof input.deployment_revision==="string"?input.deployment_revision.slice(0,80):null,
    reason: typeof input.reason==="string"?input.reason.slice(0,80):null,
  };
}

export function defaultOfflineCompatibility(){
  return result(CompatibilityStatus.DISABLED,["LIVE_REGISTRY_EMPTY"],{
    live_enabled:false,
    provider_flow_enabled:false,
    model_schema_version:MODEL_SCHEMA_VERSION,
  });
}
