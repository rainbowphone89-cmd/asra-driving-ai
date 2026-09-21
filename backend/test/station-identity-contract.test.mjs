import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  STATION_IDENTITY_CONTRACT_VERSION,
  LIVE_IDENTITY_REGISTRY,
  MatchState,
  EvidenceStatus,
  ApproachState,
  providerSubject,
  canonicalAddress,
  addressFingerprint,
  compareSameTypeAddress,
  assessAddressEquivalence,
  validateCrsProfile,
  assessControlReport,
  validatePrecomputedTransform,
  evaluateFacilityIdentity,
  evaluateEntranceBinding,
  evaluateApproachBinding,
  composeStationBinding,
  reconcileIdentitySnapshot,
  sanitizeIdentityError,
  normalizeTrustedIdentityRecord,
} from "../src/providers/station-identity-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";

const NOW = Date.UTC(2026,8,21,8,30,0);

const opinet = providerSubject("OPINET","000123","inc-1");
const kakao = providerSubject("KAKAO_LOCAL","000123","inc-1");

const road = {
  type:"ROAD", raw:"서울특별시 테스트구 테스트로 12-3",
  country:"대한민국", region:"서울특별시", city:"테스트구", district:"테스트동",
  road_name:"테스트로", building_main:"12", building_sub:"3", underground:false,
};

const lot = {
  type:"LOT", raw:"서울특별시 테스트구 테스트동 45-6",
  country:"대한민국", region:"서울특별시", city:"테스트구", district:"테스트동",
  legal_dong:"테스트동", lot_main:"45", lot_sub:"6", mountain:false,
};

const crosswalk = {
  approved:true, origin:"SYNTHETIC_TEST", complete:true, ambiguous:false,
  relation_id:"rel-1",
  left_fingerprint:addressFingerprint(canonicalAddress(road).address),
  right_fingerprint:addressFingerprint(canonicalAddress(lot).address),
  expires_at_epoch_ms:NOW+3600_000,
};

const crsProfile = {
  approved:true, origin:"SYNTHETIC_TEST", profile_id:"crs-1",
  source_crs_id:"SYNTHETIC_GRID_A", target_crs_id:"WGS84",
  datum:"SYNTHETIC_DATUM", ellipsoid:"SYNTHETIC_ELLIPSOID",
  projection:"SYNTHETIC_TM", axis_order:"XY", unit:"METRE",
  operation_version:"op-1", area_id:"area-1", control_report_id:"ctrl-1",
  ballpark_fallback:false, expires_at_epoch_ms:NOW+3600_000,
};

const controlReport = {
  approved:true, origin:"SYNTHETIC_TEST", report_id:"ctrl-1",
  independent_controls:true, held_out_controls:true,
  rmse_m:1.2, max_residual_m:2.5, mean_east_m:0.2, mean_north_m:-0.1,
  approved_thresholds:{max_rmse_m:2.0,max_residual_m:4.0},
  hidden_bias:false, hidden_outlier:false, domain_gap:false,
  expires_at_epoch_ms:NOW+3600_000,
};

function addressMatch() {
  return assessAddressEquivalence({left:road,right:lot,officialCrosswalk:crosswalk,allowSynthetic:true});
}
function transformMatch(overrides={}) {
  const crs=validateCrsProfile(crsProfile,{allowSynthetic:true});
  const controls=assessControlReport(controlReport,{allowSynthetic:true});
  return validatePrecomputedTransform({
    observation_id:"obs-1", source_x:100, source_y:200,
    target_lon:127.1,target_lat:37.2,forward_residual_m:1,inverse_residual_m:1,
    axis_swapped:false,unit_mismatch:false,out_of_area:false,
    operation_version:"op-1",expected_operation_version:"op-1",...overrides
  },crs,controls);
}
function facility(overrides={}) {
  return evaluateFacilityIdentity({
    leftSubject:opinet,rightSubject:kakao,returnedLeftId:opinet.id,returnedRightId:kakao.id,
    addressEvidence:addressMatch(),transformEvidence:transformMatch(),
    businessScopeCompatible:true,productScopeCompatible:true,branchDirectionCompatible:true,
    candidateCount:1,coverageComplete:true,lifecycleConflict:false,equalRevisionConflict:false,
    nowEpochMs:NOW,deadlines:[NOW+3600_000],allowSynthetic:true,...overrides
  });
}
function entrance(overrides={}) {
  return evaluateEntranceBinding({
    facility:facility(), entrance:{entrance_id:"ent-1",directed_road_id:"road-1",expires_at_epoch_ms:NOW+3600_000},
    vehicleEntryAuthority:true,productScopeCompatible:true,directedRoadQualified:true,
    accessAllowed:true,pointRole:"VEHICLE_ENTRANCE",currentCarriagewayCompatible:true,
    nowEpochMs:NOW,deadlines:[NOW+3600_000],allowSynthetic:true,...overrides
  });
}
function routeObs(overrides={}) {
  return {
    request_id:"req-1",target_id:"ent-1",route_revision:"r1",origin_revision:"o1",
    heading_revision:"h1",options_revision:"opt1",summary_only:false,
    origin_angle_used_as_destination_heading:false,snaps_across_divider:false,
    wrong_entrance:false,legal_connectivity:true,terminal_path_verified:true,
    entrance_id:"ent-1",expires_at_epoch_ms:NOW+3600_000,...overrides
  };
}
function approach(overrides={}) {
  return evaluateApproachBinding({
    facility:facility(),entrance:entrance(),routeObservation:routeObs(),
    requestedTarget:"ent-1",currentRequestId:"req-1",
    routeRevision:"r1",originRevision:"o1",headingRevision:"h1",optionsRevision:"opt1",
    nowEpochMs:NOW,deadlines:[NOW+3600_000],...overrides
  });
}

test("G4-T01 empty live registries block composite",()=>{
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
  const f=evaluateFacilityIdentity({leftSubject:opinet,rightSubject:kakao,allowSynthetic:false});
  assert.equal(f.state,MatchState.UNMATCHED);
  assert.equal(f.authorization,false);
});

test("G4-T02 namespaces and leading zeros remain distinct",()=>{
  assert.notEqual(opinet.subject,kakao.subject);
  assert.equal(opinet.id,"000123");
});

test("G4-T03 missing ID blocks and returned mismatch conflicts",()=>{
  assert.throws(()=>providerSubject("OPINET",""),/Invalid/);
  assert.equal(facility({returnedLeftId:"DIFFERENT"}).state,MatchState.CONFLICT);
});

test("G4-T04 NFC and whitespace normalize without losing raw",()=>{
  const a={...road,raw:"  서울  ",road_name:"테스트\u1100\u1161"};
  const b={...road,raw:"서울",road_name:"테스트가"};
  assert.equal(compareSameTypeAddress(a,b).state,MatchState.MATCHED);
  assert.notEqual(canonicalAddress(a).address.raw,null);
});

test("G4-T05 main/sub differences do not collapse",()=>{
  assert.equal(compareSameTypeAddress(road,{...road,building_sub:"30"}).state,MatchState.UNMATCHED);
});

test("G4-T06 mountain/underground true false missing remain distinct",()=>{
  assert.equal(compareSameTypeAddress(lot,{...lot,mountain:true}).state,MatchState.UNMATCHED);
  assert.equal(compareSameTypeAddress(lot,{...lot,mountain:null}).state,MatchState.UNMATCHED);
  assert.equal(compareSameTypeAddress(road,{...road,underground:true}).state,MatchState.UNMATCHED);
});

test("G4-T07 road and lot equal digits are not cross-type identity",()=>{
  const sameDigits={...lot,lot_main:"12",lot_sub:"3"};
  assert.equal(assessAddressEquivalence({left:road,right:sameDigits}).state,MatchState.UNMATCHED);
});

test("G4-T08 official effective crosswalk only",()=>{
  assert.equal(addressMatch().state,MatchState.MATCHED);
  assert.equal(assessAddressEquivalence({left:road,right:lot}).state,MatchState.UNMATCHED);
});

test("G4-T09 legal and administrative dong are not interchangeable",()=>{
  const a={...lot,admin_dong:"행정동A"};
  const b={...lot,legal_dong:"행정동A"};
  assert.equal(compareSameTypeAddress(a,b).state,MatchState.UNMATCHED);
});

test("G4-T10 same address/name/phone/brand alone cannot join",()=>{
  assert.equal(facility({transformEvidence:{state:MatchState.UNMATCHED}}).state,MatchState.UNMATCHED);
});

test("G4-T11 official relation plus qualified proof can synthetically match",()=>{
  assert.equal(facility().state,MatchState.MATCHED);
});

test("G4-T12 Kakao paired/reverse alone does not establish official crosswalk",()=>{
  const fake={approved:false,origin:"KAKAO_PAIRED",complete:true};
  assert.equal(assessAddressEquivalence({left:road,right:lot,officialCrosswalk:fake}).state,MatchState.UNMATCHED);
});

test("G4-T13 one-to-many official relation stays ambiguous",()=>{
  const amb={...crosswalk,ambiguous:true};
  assert.equal(assessAddressEquivalence({left:road,right:lot,officialCrosswalk:amb,allowSynthetic:true}).state,MatchState.AMBIGUOUS);
});

test("G4-T14 co-located operators/products do not transfer scope",()=>{
  assert.equal(facility({productScopeCompatible:false}).state,MatchState.UNMATCHED);
});

test("G4-T15 opposite carriageway branch does not collapse",()=>{
  assert.equal(facility({branchDirectionCompatible:false}).state,MatchState.UNMATCHED);
});

test("G4-T16 guessed KATEC alias is unqualified",()=>{
  assert.equal(validateCrsProfile({...crsProfile,source_crs_id:"KATEC_GUESSED_ALIAS"},{allowSynthetic:true}).state,MatchState.UNMATCHED);
});

test("G4-T17 missing CRS fields reject qualification",()=>{
  assert.equal(validateCrsProfile({...crsProfile,datum:null},{allowSynthetic:true}).state,MatchState.UNMATCHED);
});

test("G4-T18 swapped axes/unit mismatch/nonfinite geometry rejected",()=>{
  assert.equal(transformMatch({axis_swapped:true}).state,MatchState.UNMATCHED);
  assert.equal(transformMatch({unit_mismatch:true}).state,MatchState.UNMATCHED);
  assert.equal(transformMatch({target_lon:Infinity}).state,MatchState.UNMATCHED);
});

test("G4-T19 out of area or operation version change has no fallback",()=>{
  assert.equal(transformMatch({out_of_area:true}).state,MatchState.UNMATCHED);
  assert.equal(transformMatch({operation_version:"op-2"}).state,MatchState.UNMATCHED);
});

test("G4-T20 roundtrip success cannot override failed independent controls",()=>{
  const bad=assessControlReport({...controlReport,max_residual_m:10},{allowSynthetic:true});
  assert.equal(bad.state,MatchState.UNMATCHED);
});

test("G4-T21 independent synthetic controls retain signed residual metrics",()=>{
  const result=assessControlReport(controlReport,{allowSynthetic:true});
  assert.equal(result.state,MatchState.MATCHED);
  assert.equal(result.signed_residual.mean_north_m,-0.1);
});

test("G4-T22 missing held-out or circular controls reject approval",()=>{
  assert.equal(assessControlReport({...controlReport,held_out_controls:false},{allowSynthetic:true}).state,MatchState.UNMATCHED);
});

test("G4-T23 hidden bias/outlier/domain gap rejects low RMSE",()=>{
  for(const key of ["hidden_bias","hidden_outlier","domain_gap"]){
    assert.equal(assessControlReport({...controlReport,[key]:true,rmse_m:0.1},{allowSynthetic:true}).state,MatchState.UNMATCHED);
  }
});

test("G4-T24 threshold policy absent cannot qualify",()=>{
  assert.equal(assessControlReport({...controlReport,approved_thresholds:null},{allowSynthetic:true}).state,MatchState.UNMATCHED);
});

test("G4-T25 two plausible stations are AMBIGUOUS not nearest",()=>{
  assert.equal(facility({candidateCount:2}).state,MatchState.AMBIGUOUS);
});

test("G4-T26 centroid/parcel/pedestrian point rejected as entrance",()=>{
  for(const role of ["POI_CENTROID","PARCEL_POINT","PEDESTRIAN_ENTRANCE"]){
    assert.equal(entrance({pointRole:role}).state,MatchState.UNMATCHED);
  }
});

test("G4-T27 qualified vehicle entry can support entrance",()=>{
  assert.equal(entrance().state,MatchState.MATCHED);
});

test("G4-T28 exit-only/barrier/restricted access blocks approach authority",()=>{
  assert.equal(entrance({accessAllowed:false}).status,EvidenceStatus.VERIFIED);
  assert.equal(entrance({accessAllowed:null}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T29 same facility inaccessible current carriageway remains blocked",()=>{
  assert.equal(entrance({currentCarriagewayCompatible:false}).satisfied,false);
  assert.equal(facility().state,MatchState.MATCHED);
});

test("G4-T30 route summary success alone leaves approach UNKNOWN",()=>{
  assert.equal(approach({routeObservation:routeObs({summary_only:true})}).state,ApproachState.UNKNOWN);
});

test("G4-T31 origin angle is not destination heading proof",()=>{
  assert.equal(approach({routeObservation:routeObs({origin_angle_used_as_destination_heading:true})}).state,ApproachState.UNKNOWN);
});

test("G4-T32 divider or wrong entrance blocks terminal approach",()=>{
  assert.equal(approach({routeObservation:routeObs({snaps_across_divider:true})}).state,ApproachState.NOT_SUPPORTED);
  assert.equal(approach({routeObservation:routeObs({wrong_entrance:true})}).state,ApproachState.NOT_SUPPORTED);
});

test("G4-T33 full synthetic proof matches composite but authorization false",()=>{
  const result=composeStationBinding({facility:facility(),entrance:entrance(),approach:approach()});
  assert.equal(result.state,MatchState.MATCHED);
  assert.equal(result.authorization,false);
});

test("G4-T34 changed target/request key rejects stale association",()=>{
  assert.equal(approach({requestedTarget:"other"}).state,ApproachState.UNKNOWN);
  assert.equal(approach({currentRequestId:"other"}).state,ApproachState.UNKNOWN);
});

test("G4-T35 relocation with unchanged ID invalidates dependents",()=>{
  const prev={subject:opinet.subject,revision:1,payload:{address:"A"}};
  const next={subject:opinet.subject,revision:2,payload:{address:"B"}};
  const result=reconcileIdentitySnapshot(prev,next);
  assert.ok(result.invalidates.includes("PRICE"));
  assert.ok(result.invalidates.includes("CONSENT"));
});

test("G4-T36 operator change or ID reuse requires new lifecycle proof",()=>{
  assert.equal(facility({lifecycleConflict:true}).state,MatchState.CONFLICT);
});

test("G4-T37 address/coordinate/detail revision invalidates bound facts",()=>{
  const result=reconcileIdentitySnapshot(
    {subject:opinet.subject,revision:1,payload:{coord:"A"}},
    {subject:opinet.subject,revision:2,payload:{coord:"B"}},
  );
  for(const key of ["PRICE","OPEN_NOW","OPEN_AT_ARRIVAL","DRIVING_ETA","CONSENT"]) assert.ok(result.invalidates.includes(key));
});

test("G4-T38 entrance/route/origin/heading/options changes require recompute",()=>{
  for(const [key,value] of [["routeRevision","r2"],["originRevision","o2"],["headingRevision","h2"],["optionsRevision","x2"]]){
    assert.equal(approach({[key]:value}).state,ApproachState.UNKNOWN);
  }
});

test("G4-T39 refetch old source or missing TTL does not reset age",()=>{
  const a=addressMatch();
  const t=transformMatch();
  delete a.expires_at_epoch_ms;
  delete t.expires_at_epoch_ms;
  assert.equal(
    facility({deadlines:[],addressEvidence:a,transformEvidence:t}).status,
    EvidenceStatus.UNVERIFIED,
  );
});

test("G4-T40 at earliest deadline is STALE",()=>{
  assert.equal(facility({nowEpochMs:NOW+3600_000}).status,EvidenceStatus.STALE);
  assert.equal(facility({nowEpochMs:NOW+3600_000-1}).state,MatchState.MATCHED);
});

test("G4-T41 invalid evaluation clock/session mapping blocks active binding",()=>{
  assert.equal(facility({nowEpochMs:NaN}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T42 equal revision incompatible records conflict regardless of receipt",()=>{
  const result=reconcileIdentitySnapshot(
    {subject:opinet.subject,revision:1,payload:{x:1}},
    {subject:opinet.subject,revision:1,payload:{x:2}},
  );
  assert.equal(result.state,"CONFLICT");
});

test("G4-T43 authoritative supersession vs user override",()=>{
  const result=reconcileIdentitySnapshot(
    {subject:opinet.subject,revision:1,payload:{x:1}},
    {subject:opinet.subject,revision:2,payload:{x:2}},
  );
  assert.equal(result.state,"ACCEPT");
  assert.equal(normalizeTrustedIdentityRecord({state:"MATCHED"},{trustedAdapter:false,sourceKind:"AUTHENTICATED_PROVIDER"}).trusted,false);
});

test("G4-T44 rights revoked or late callback cannot restore binding",()=>{
  assert.equal(facility({lifecycleConflict:true}).status,EvidenceStatus.CONFLICT);
  assert.equal(approach({currentRequestId:"cancelled"}).state,ApproachState.UNKNOWN);
});

test("G4-T45 mixed product/incarnation/generation blocks attachment",()=>{
  assert.equal(composeStationBinding({facility:facility(),entrance:entrance(),approach:approach(),mixedDependency:true}).status,EvidenceStatus.CONFLICT);
});

test("G4-T46 identity changes after consent invalidates dispatch",()=>{
  assert.equal(composeStationBinding({facility:facility(),entrance:entrance(),approach:approach(),consentGenerationMatches:false}).state,MatchState.UNMATCHED);
});

test("G4-T47 model/web/user cannot set MATCHED authority",()=>{
  const n=normalizeTrustedIdentityRecord({state:"MATCHED"},{trustedAdapter:false,sourceKind:"AUTHENTICATED_PROVIDER"});
  assert.equal(n.authority_verified,false);
});

test("G4-T48 synthetic policy cannot be used as runtime registry",()=>{
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
  assert.equal(facility({allowSynthetic:false}).state,MatchState.UNMATCHED);
});

test("G4-T49 invalid untrusted record does not invent authoritative contradiction",()=>{
  const n=normalizeTrustedIdentityRecord({bad:true},{trustedAdapter:false});
  assert.equal(n.trusted,false);
  assert.notEqual(n.record?.status,"CONFLICT");
});

test("G4-T50 partial candidate coverage cannot prove uniqueness",()=>{
  assert.equal(facility({coverageComplete:false}).state,MatchState.UNMATCHED);
});

test("G4-T51 secret/location/raw-error canaries are sanitized",()=>{
  const safe=sanitizeIdentityError({code:"SOURCE_UNAVAILABLE",message:"SECRET 36.8 128.6"});
  const s=JSON.stringify(safe);
  for(const v of ["SECRET","36.8","128.6"]) assert.equal(s.includes(v),false);
});

test("G4-T52 G2/G3 synthetic positives do not enable live fuel execution",()=>{
  assert.equal(OPINET_RUNTIME_CONFIG.enabled,false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled,false);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
});

test("G4-T53 prior schemas/regressions remain separate",()=>{
  const g2=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-price-evidence.schema.json",import.meta.url),"utf8"));
  const g3=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-availability-evidence.schema.json",import.meta.url),"utf8"));
  const g4=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-identity-evidence.schema.json",import.meta.url),"utf8"));
  assert.equal(g2.properties.contract_version.const,"fuel-station-price-evidence.v1");
  assert.equal(g3.properties.contract_version.const,"fuel-station-availability-evidence.v1");
  assert.equal(g4.properties.contract_version.const,STATION_IDENTITY_CONTRACT_VERSION);
});

test("G4-T54 offline core imports without credentials/network registration",()=>{
  const source=fs.readFileSync(new URL("../src/providers/station-identity-contract.mjs",import.meta.url),"utf8");
  assert.equal(source.includes("fetch("),false);
  assert.equal(source.includes("https://"),false);
  assert.equal(process.env.OPINET_CERTKEY,undefined);
});
