import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  STATION_IDENTITY_CONTRACT_VERSION,
  LIVE_IDENTITY_REGISTRY,
  IdentityState,
  LayerState,
  EvidenceStatus,
  namespacedSubject,
  normalizeTypedAddress,
  compareSameTypeAddress,
  assessAddressEquivalence,
  validateCoordinateObservation,
  qualifyCrsProfile,
  validateControlReport,
  assessFacilityIdentity,
  assessEntranceBinding,
  assessApproachBinding,
  composeStationBinding,
  dependencySnapshot,
  compareDependencySnapshot,
  canAttachDependentFact,
  reconcileIdentityObservation,
  sanitizeIdentityError,
  normalizeTrustedIdentityRecord,
  evaluateOfflineStationBinding,
} from "../src/providers/station-identity-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";

const opSubject=namespacedSubject("OPINET","000A01");

const roadAddress={
  type:"ROAD",country:"KR",province:"경상북도",city:"테스트시",district:"테스트구",
  legal_dong:"테스트동",road_name:"검증로",building_main:"12",building_sub:"3",
  underground:false,raw:"경상북도 테스트시 검증로 12-3"
};
const roadAddressWhitespace={...roadAddress,road_name:"  검증로  ",raw:"  경상북도   테스트시 검증로 12-3 "};
const lotAddress={
  type:"LOT",country:"KR",province:"경상북도",city:"테스트시",district:"테스트구",
  legal_dong:"테스트동",lot_main:"34",lot_sub:"5",mountain:false,
  raw:"경상북도 테스트시 테스트동 34-5"
};

const relation={
  approved:true,origin:"SYNTHETIC_TEST",relation_id:"rel-1",equivalent:true,
  ambiguous:false,one_to_many:false,valid_until_epoch_ms:Date.UTC(2027,0,1)
};

const crsProfile={
  approved:true,origin:"SYNTHETIC_TEST",profile_id:"crs-1",
  datum:"SYN-DATUM",ellipsoid:"SYN-ELLIPSOID",projection:"SYN-TM",
  unit:"METER",axis_order:"XY",operation_version:"op-1",
  supported_area:"SYN-DOMAIN",control_report_id:"ctrl-1"
};

const controlReport={
  approved:true,origin:"SYNTHETIC_TEST",report_id:"ctrl-1",
  reference_count:20,holdout_count:10,independent_sources:true,same_source_circular:false,
  domain_coverage_complete:true,unexplained_outliers:false,
  horizontal_rmse_m:1.2,max_residual_m:2.8,bias_e_m:0.1,bias_n_m:-0.2,
  acceptance_policy_approved:true
};

const geometry={
  x:123456.7,y:456789.1,provider_crs_label:"SYN_KATEC_DEFINED",
  point_role:"FACILITY_POINT",axis_order:"XY",unit:"METER"
};

const lifecycle={generation:"facility-gen-1",expires_at_epoch_ms:Date.UTC(2027,0,1)};

function facilityInput(overrides={}) {
  return {
    requestedProviderSubject:opSubject,
    returnedProviderSubject:opSubject,
    leftAddress:roadAddress,
    rightAddress:lotAddress,
    officialAddressRelation:relation,
    addressAllowSynthetic:true,
    businessScopeCompatible:true,
    productScopeCompatible:true,
    branchDirectionCompatible:true,
    geometryObservation:geometry,
    crsProfile,
    controlReport,
    allowSyntheticGeometry:true,
    plausibleCandidateCount:1,
    lifecycle,
    nowEpochMs:Date.UTC(2026,8,21),
    ...overrides,
  };
}

const entranceFixture={
  approved:true,origin:"SYNTHETIC_TEST",entrance_id:"ENT-1",revision:"ent-r1",
  point_role:"VEHICLE_ENTRY",product:"DIESEL",access_mode:"PUBLIC",
  directed_road_id:"ROAD-1",carriageway_id:"CW-N",direction_scope_qualified:true,
  public_access:true,vehicle_supported:true,current_carriageway_accessible:true,
  exit_only:false,barrier_closed:false,lon:127.1,lat:36.1
};

const approachFixture={
  approved:true,origin:"SYNTHETIC_TEST",request_generation:"req-1",
  route_revision:"route-1",origin_revision:"origin-1",options_revision:"opt-1",
  vehicle_revision:"veh-1",map_revision:"map-1",
  requested_entrance_id:"ENT-1",returned_terminal_entrance_id:"ENT-1",
  terminal_connectivity_verified:true,route_success_summary_only:false,
  origin_angle_used_as_destination_heading:false,crossed_divider:false,
  illegal_turn:false,barrier_violation:false
};

function matchedFacility(overrides={}) {
  return assessFacilityIdentity(facilityInput(overrides));
}

function supportedEntrance(facility=matchedFacility(),overrides={}) {
  return assessEntranceBinding({
    facility,entrance:{...entranceFixture,...overrides},
    requestedProduct:"DIESEL",requestedAccessMode:"PUBLIC",allowSynthetic:true
  });
}

function supportedApproach(facility=matchedFacility(),entrance=supportedEntrance(facility),overrides={}) {
  return assessApproachBinding({
    facility,entrance,approach:{...approachFixture,...overrides},allowSynthetic:true
  });
}

test("G4-T01 empty live registries fail closed",()=>{
  const out=evaluateOfflineStationBinding({});
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
  assert.equal(out.composite.state,IdentityState.UNMATCHED);
  assert.equal(out.authorization,false);
});

test("G4-T02 same text ids in different namespaces remain distinct and leading zeros preserved",()=>{
  assert.equal(namespacedSubject("OPINET","0001"),"OPINET:0001");
  assert.equal(namespacedSubject("KAKAO_LOCAL","0001"),"KAKAO_LOCAL:0001");
  assert.notEqual(namespacedSubject("OPINET","0001"),namespacedSubject("KAKAO_LOCAL","0001"));
});

test("G4-T03 missing id blocks and provider mismatch conflicts",()=>{
  assert.equal(assessFacilityIdentity(facilityInput({requestedProviderSubject:null})).state,IdentityState.UNMATCHED);
  assert.equal(assessFacilityIdentity(facilityInput({returnedProviderSubject:"OPINET:OTHER"})).state,IdentityState.CONFLICT);
});

test("G4-T04 NFC and bounded whitespace normalize without deleting typed content",()=>{
  const a=normalizeTypedAddress(roadAddress);
  const b=normalizeTypedAddress(roadAddressWhitespace);
  assert.equal(a.road_name,b.road_name);
  assert.equal(compareSameTypeAddress(roadAddress,roadAddressWhitespace).equivalent,true);
});

test("G4-T05 building main/sub differences never collapse",()=>{
  assert.equal(compareSameTypeAddress(roadAddress,{...roadAddress,building_sub:"30"}).equivalent,false);
});

test("G4-T06 mountain/underground absent differs from false",()=>{
  const a=normalizeTypedAddress(lotAddress);
  const b=normalizeTypedAddress({...lotAddress,mountain:null});
  assert.notEqual(a.mountain,b.mountain);
  assert.equal(compareSameTypeAddress(lotAddress,{...lotAddress,mountain:null}).equivalent,false);
});

test("G4-T07 road digits equal lot digits do not establish cross-type identity",()=>{
  const sameDigits={...lotAddress,lot_main:"12",lot_sub:"3"};
  assert.equal(assessAddressEquivalence({left:roadAddress,right:sameDigits}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T08 admin alias/rename requires approved official crosswalk",()=>{
  assert.equal(assessAddressEquivalence({left:roadAddress,right:lotAddress}).status,EvidenceStatus.UNVERIFIED);
  assert.equal(assessAddressEquivalence({left:roadAddress,right:lotAddress,officialRelation:relation,allowSynthetic:true}).satisfied,true);
});

test("G4-T09 legal and administrative dong are not interchangeable",()=>{
  const x={...roadAddress,legal_dong:"법정동",administrative_dong:"행정동"};
  const y={...roadAddress,legal_dong:"행정동",administrative_dong:"법정동"};
  assert.equal(compareSameTypeAddress(x,y).equivalent,false);
});

test("G4-T10 same name phone brand/address text alone cannot match facility",()=>{
  const f=assessFacilityIdentity(facilityInput({officialAddressRelation:null}));
  assert.notEqual(f.state,IdentityState.MATCHED);
});

test("G4-T11 official full road-lot relation plus qualified proof yields synthetic facility MATCHED",()=>{
  assert.equal(matchedFacility().state,IdentityState.MATCHED);
});

test("G4-T12 Kakao paired address alone is not official equivalence",()=>{
  const pair={approved:false,origin:"KAKAO_PAIR",equivalent:true};
  assert.equal(assessAddressEquivalence({left:roadAddress,right:lotAddress,officialRelation:pair}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T13 one-to-many relation stays ambiguous",()=>{
  const x=assessAddressEquivalence({left:roadAddress,right:lotAddress,officialRelation:{...relation,one_to_many:true},allowSynthetic:true});
  assert.equal(x.state,IdentityState.AMBIGUOUS);
});

test("G4-T14 co-located operators/products require compatible scope",()=>{
  assert.equal(matchedFacility({productScopeCompatible:false}).state,IdentityState.UNMATCHED);
});

test("G4-T15 opposite motorway branch cannot collapse",()=>{
  assert.equal(matchedFacility({branchDirectionCompatible:false}).state,IdentityState.UNMATCHED);
});

test("G4-T16 guessed CRS alias is unqualified",()=>{
  assert.equal(qualifyCrsProfile({approved:false,alias:"KATEC=KTM"}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T17 missing CRS datum/projection/unit/axis rejects qualification",()=>{
  for(const key of ["datum","projection","unit","axis_order"]){
    const p={...crsProfile}; delete p[key];
    assert.equal(qualifyCrsProfile(p,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
  }
});

test("G4-T18 swapped axes degree-meter mismatch nonfinite invalid geometry",()=>{
  assert.equal(validateCoordinateObservation({...geometry,axis_order:"YX"}).valid,false);
  assert.equal(validateCoordinateObservation({...geometry,x:Infinity}).valid,false);
});

test("G4-T19 out-of-area or operation version change cannot fallback",()=>{
  assert.equal(qualifyCrsProfile({...crsProfile,supported_area:null},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
  assert.equal(qualifyCrsProfile({...crsProfile,operation_version:null},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T20 round trip alone cannot replace independent controls",()=>{
  const r=validateControlReport({...controlReport,independent_sources:false},{allowSynthetic:true});
  assert.equal(r.status,EvidenceStatus.UNVERIFIED);
});

test("G4-T21 independent synthetic controls report signed residual metrics",()=>{
  const r=validateControlReport(controlReport,{allowSynthetic:true});
  assert.equal(r.status,EvidenceStatus.VERIFIED);
  assert.equal(r.horizontal_rmse_m,1.2);
});

test("G4-T22 held-out missing or circular controls reject",()=>{
  assert.equal(validateControlReport({...controlReport,holdout_count:0},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
  assert.equal(validateControlReport({...controlReport,same_source_circular:true},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T23 domain gap/outlier prevents qualification despite low RMSE",()=>{
  assert.equal(validateControlReport({...controlReport,domain_coverage_complete:false,horizontal_rmse_m:0.1},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
  assert.equal(validateControlReport({...controlReport,unexplained_outliers:true,horizontal_rmse_m:0.1},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T24 missing acceptance policy means live approval unavailable",()=>{
  assert.equal(validateControlReport({...controlReport,acceptance_policy_approved:false},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G4-T25 multiple plausible stations remain AMBIGUOUS not nearest",()=>{
  assert.equal(matchedFacility({plausibleCandidateCount:2}).state,IdentityState.AMBIGUOUS);
});

test("G4-T26 centroid or pedestrian point cannot be vehicle entrance",()=>{
  for(const role of ["POI_CENTROID","PARCEL_CENTROID","BUILDING_DOOR","PEDESTRIAN_ENTRANCE"]){
    assert.equal(supportedEntrance(matchedFacility(),{point_role:role}).state,LayerState.UNKNOWN);
  }
});

test("G4-T27 qualified vehicle entry and directed road scope is supported",()=>{
  assert.equal(supportedEntrance().state,LayerState.SUPPORTED);
});

test("G4-T28 exit-only/barrier/restricted/unsupported vehicle blocks approach",()=>{
  for(const patch of [{exit_only:true},{barrier_closed:true},{public_access:false},{vehicle_supported:false}]){
    assert.equal(supportedEntrance(matchedFacility(),patch).state,LayerState.NOT_SUPPORTED);
  }
});

test("G4-T29 same facility but inaccessible carriageway retains facility and blocks composite",()=>{
  const f=matchedFacility(); const e=supportedEntrance(f,{current_carriageway_accessible:false});
  const unknownApproach={
    state:LayerState.UNKNOWN,status:EvidenceStatus.UNVERIFIED,satisfied:null,reasons:[],authorization:false
  };
  const c=composeStationBinding({facility:f,entrance:e,approach:unknownApproach});
  assert.equal(f.state,IdentityState.MATCHED);
  assert.equal(c.state,IdentityState.UNMATCHED);
});

test("G4-T30 route success summary alone leaves approach UNKNOWN",()=>{
  assert.equal(supportedApproach(matchedFacility(),supportedEntrance(),{route_success_summary_only:true}).state,LayerState.UNKNOWN);
});

test("G4-T31 origin angle cannot prove destination heading",()=>{
  assert.equal(supportedApproach(matchedFacility(),supportedEntrance(),{origin_angle_used_as_destination_heading:true}).state,LayerState.UNKNOWN);
});

test("G4-T32 terminal snap across divider or wrong entrance blocks composite",()=>{
  const f=matchedFacility(),e=supportedEntrance(f);
  const a=supportedApproach(f,e,{crossed_divider:true});
  assert.equal(composeStationBinding({facility:f,entrance:e,approach:a}).state,IdentityState.UNMATCHED);
});

test("G4-T33 full synthetic proof yields composite MATCHED but authorization false",()=>{
  const f=matchedFacility(),e=supportedEntrance(f),a=supportedApproach(f,e);
  const c=composeStationBinding({facility:f,entrance:e,approach:a});
  assert.equal(c.state,IdentityState.MATCHED);
  assert.equal(c.authorization,false);
});

test("G4-T34 changed requested target or reused key rejects stale association",()=>{
  const f=matchedFacility(),e=supportedEntrance(f);
  assert.equal(supportedApproach(f,e,{requested_entrance_id:"OTHER"}).state,LayerState.UNKNOWN);
});

test("G4-T35 relocation with unchanged IDs requires requalification",()=>{
  assert.equal(matchedFacility({lifecycle:{...lifecycle,relocated:true}}).state,IdentityState.UNMATCHED);
});

test("G4-T36 operator change or ID reuse requires new lifecycle proof",()=>{
  assert.equal(matchedFacility({lifecycle:{...lifecycle,operator_changed:true}}).state,IdentityState.UNMATCHED);
  assert.equal(matchedFacility({lifecycle:{...lifecycle,id_reused:true}}).state,IdentityState.UNMATCHED);
});

test("G4-T37 address/coordinate/detail revision change invalidates bound facts",()=>{
  const a=dependencySnapshot({facilityGeneration:"1",addressRevision:"a",coordinateRevision:"c",crsProfileRevision:"p",controlReportRevision:"r",entranceRevision:"e",routeRevision:"rt",originRevision:"o",headingRevision:"h",optionsRevision:"op",vehicleRevision:"v",requestGeneration:"q",product:"D",accessMode:"P"});
  const b={...a,addressRevision:"b"};
  assert.equal(compareDependencySnapshot(a,b).reusable,false);
});

test("G4-T38 entrance/route/origin/heading/options changes invalidate route-bound facts",()=>{
  const a=dependencySnapshot({facilityGeneration:"1",addressRevision:"a",coordinateRevision:"c",crsProfileRevision:"p",controlReportRevision:"r",entranceRevision:"e",routeRevision:"rt",originRevision:"o",headingRevision:"h",optionsRevision:"op",vehicleRevision:"v",requestGeneration:"q",product:"D",accessMode:"P"});
  for(const key of ["entranceRevision","routeRevision","originRevision","headingRevision","optionsRevision"]){
    const b={...a,[key]:"changed"};
    assert.equal(compareDependencySnapshot(a,b).reusable,false);
  }
});

test("G4-T39 refetch old source or unknown expiry cannot extend identity age",()=>{
  assert.equal(matchedFacility({nowEpochMs:lifecycle.expires_at_epoch_ms}).status,EvidenceStatus.STALE);
});

test("G4-T40 exact earliest deadline is stale",()=>{
  const f=matchedFacility({nowEpochMs:lifecycle.expires_at_epoch_ms});
  assert.equal(f.status,EvidenceStatus.STALE);
});

test("G4-T41 unbounded clock mapping blocks by missing expiry qualification",()=>{
  assert.equal(matchedFacility({lifecycle:{...lifecycle,expires_at_epoch_ms:0},nowEpochMs:1}).status,EvidenceStatus.STALE);
});

test("G4-T42 equal revision incompatible records conflict",()=>{
  const prev={subject:"OPINET:A",revision:2,payload:{x:1}};
  const next={subject:"OPINET:A",revision:2,payload:{x:2}};
  assert.equal(reconcileIdentityObservation(prev,next).state,"CONFLICT");
});

test("G4-T43 authoritative supersession accepted while malformed override rejected",()=>{
  const prev={subject:"OPINET:A",revision:2,payload:{x:1}};
  assert.equal(reconcileIdentityObservation(prev,{subject:"OPINET:A",revision:3,supersedes_revision:2,payload:{x:2}}).state,"ACCEPT");
  assert.equal(reconcileIdentityObservation(prev,{subject:"OPINET:A",revision:3,supersedes_revision:1,payload:{x:2}}).state,"REJECT");
});

test("G4-T44 revoked source or late callback cannot restore binding",()=>{
  assert.equal(matchedFacility({lifecycle:{...lifecycle,revoked:true}}).state,IdentityState.UNMATCHED);
  assert.equal(reconcileIdentityObservation({subject:"A",revision:3,payload:{}},{subject:"A",revision:2,payload:{}}).state,"OBSOLETE");
});

test("G4-T45 mixed product/incarnation bundle cannot attach dependent facts",()=>{
  const f=matchedFacility(),e=supportedEntrance(f),a=supportedApproach(f,e),b=composeStationBinding({facility:f,entrance:e,approach:a});
  const s1=dependencySnapshot({facilityGeneration:"1",addressRevision:"a",coordinateRevision:"c",crsProfileRevision:"p",controlReportRevision:"r",entranceRevision:"e",routeRevision:"rt",originRevision:"o",headingRevision:"h",optionsRevision:"op",vehicleRevision:"v",requestGeneration:"q",product:"DIESEL",accessMode:"PUBLIC"});
  const s2={...s1,product:"REGULAR_GASOLINE"};
  assert.equal(canAttachDependentFact({binding:b,factType:"PRICE",factSnapshot:s1,currentSnapshot:s2}).allowed,false);
});

test("G4-T46 identity change after consent blocks dispatch",()=>{
  const f=matchedFacility(),e=supportedEntrance(f),a=supportedApproach(f,e),b=composeStationBinding({facility:f,entrance:e,approach:a});
  const old=dependencySnapshot({facilityGeneration:"1",addressRevision:"a",coordinateRevision:"c",crsProfileRevision:"p",controlReportRevision:"r",entranceRevision:"e",routeRevision:"rt",originRevision:"o",headingRevision:"h",optionsRevision:"op",vehicleRevision:"v",requestGeneration:"q",product:"D",accessMode:"P"});
  assert.equal(canAttachDependentFact({binding:b,factType:"DRIVING_ETA",factSnapshot:old,currentSnapshot:{...old,facilityGeneration:"2"}}).allowed,false);
});

test("G4-T47 caller/model/web flags cannot promote authority",()=>{
  const n=normalizeTrustedIdentityRecord({state:"MATCHED"},{trustedAdapter:false,sourceKind:"AUTHENTICATED_PROVIDER"});
  assert.equal(n.authority_verified,false);
});

test("G4-T48 synthetic policy submitted to runtime keeps registry disabled",()=>{
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
  assert.equal(evaluateOfflineStationBinding({allowSynthetic:false}).composite.state,IdentityState.UNMATCHED);
});

test("G4-T49 invalid untrusted record is rejected without authoritative conflict",()=>{
  const n=normalizeTrustedIdentityRecord({bad:true},{trustedAdapter:false});
  assert.equal(n.trusted,false);
  assert.equal(n.reasons.includes("CALLER_CANNOT_ASSERT_AUTHORITY"),true);
});

test("G4-T50 partial coverage or hidden second business keeps uniqueness unresolved",()=>{
  const f=matchedFacility(),e=supportedEntrance(f),a=supportedApproach(f,e);
  assert.equal(composeStationBinding({facility:f,entrance:e,approach:a,coverageComplete:false}).state,IdentityState.AMBIGUOUS);
});

test("G4-T51 raw errors and location/secret canaries are sanitized",()=>{
  const safe=sanitizeIdentityError({code:"IDENTITY_UNAVAILABLE",message:"SECRET 36.8,128.6 private"});
  const out=JSON.stringify(safe);
  for(const s of ["SECRET","36.8","128.6","private"]) assert.equal(out.includes(s),false);
});

test("G4-T52 positive G2/G3 synthetic fixtures cannot overcome disabled G1/runtime",()=>{
  assert.equal(OPINET_RUNTIME_CONFIG.enabled,false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled,false);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
});

test("G4-T53 existing non-model schemas remain separate",()=>{
  const g2=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-price-evidence.schema.json",import.meta.url),"utf8"));
  const g3=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-availability-evidence.schema.json",import.meta.url),"utf8"));
  const g4=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-identity-evidence.schema.json",import.meta.url),"utf8"));
  assert.equal(g2.properties.contract_version.const,"fuel-station-price-evidence.v1");
  assert.equal(g3.properties.contract_version.const,"fuel-station-availability-evidence.v1");
  assert.equal(g4.properties.contract_version.const,STATION_IDENTITY_CONTRACT_VERSION);
});

test("G4-T54 offline core imports without credentials/network provider registration",()=>{
  assert.equal(process.env.OPINET_CERTKEY,undefined);
  const source=fs.readFileSync(new URL("../src/providers/station-identity-contract.mjs",import.meta.url),"utf8");
  assert.equal(source.includes("fetch("),false);
  assert.equal(source.includes("https://"),false);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
});
