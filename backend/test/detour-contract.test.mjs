import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  DETOUR_CONTRACT_VERSION,
  LIVE_DETOUR_REGISTRY,
  ComparisonStatus,
  EvidenceStatus,
  validateActiveTrip,
  validateBaselineLineage,
  validateDestinationPreservation,
  compareRouteContext,
  evaluateRouteFreshness,
  conservativeDeltaBounds,
  evaluateDetour,
  evaluateHardDetourCeiling,
  preFuelPrefixForReachability,
  invalidateDetourBundle,
  evaluateCandidateCoverage,
  rankLeastDetour,
  robustCompareIntervals,
  priceDetourTradeoff,
  atomicExecutionRecheck,
  sanitizeDetourError,
  normalizeTrustedDetourObservation,
} from "../src/providers/detour-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";
import { LIVE_IDENTITY_REGISTRY } from "../src/providers/station-identity-contract.mjs";
import { LIVE_PRICE_REGISTRY } from "../src/providers/price-qualification-contract.mjs";

const NOW=Date.UTC(2026,8,21,10,0,0);

const routeProfile=Object.freeze({
  approved:true,
  origin:"SYNTHETIC_TEST",
  version:"route-v1",
});

const freshnessPolicy=Object.freeze({
  approved:true,
  origin:"SYNTHETIC_TEST",
  max_source_age_ms:60*60_000,
  max_retrieval_age_ms:30*60_000,
  valid_until_epoch_ms:NOW+2*60*60_000,
});

const uncertaintyPolicy=Object.freeze({
  approved:true,
  origin:"SYNTHETIC_TEST",
  claim_scope:"DRIVE_ONLY_REMAINING_ROUTE",
});

const numericPolicy=Object.freeze({
  approved:true,
  origin:"SYNTHETIC_TEST",
  allowed_total_section_rounding_seconds:0,
  allowed_total_section_rounding_meters:0,
});

const insertionPolicy=Object.freeze({
  approved:true,
  origin:"SYNTHETIC_TEST",
  allowed_index:0,
});

function active(overrides={}){
  return {
    trip_state:"ACTIVE",
    navigation_session_id:"nav-1",
    trip_id:"trip-1",
    active_route_id:"route-active",
    active_route_revision:"ar-1",
    route_progress_revision:"progress-1",
    destination_subject:"DEST:1",
    destination_revision:"dest-1",
    destination_entrance_id:"D-ENT-1",
    destination_approach_id:"D-APP-1",
    remaining_stops:["STOP:1","STOP:2"],
    origin_revision:"origin-1",
    heading_revision:"head-1",
    options_revision:"opt-1",
    vehicle_revision:"veh-1",
    provider_version:"provider-v1",
    map_version:"map-v1",
    traffic_context_id:"traffic-1",
    departure_epoch_ms:NOW,
    clock_session_id:"boot-a",
    lineage_proven:true,
    ...overrides,
  };
}

function context(overrides={}){
  return {
    provider:"KAKAO",
    api:"SYNTHETIC_ROUTE",
    decoder_version:"dec-1",
    profile_version:"route-v1",
    routing_engine_version:"eng-1",
    map_version:"map-v1",
    traffic_mode:"TIME_DEPENDENT",
    traffic_context_id:"traffic-1",
    departure_epoch_ms:NOW,
    priority:"RECOMMENDED",
    toll_option:"DEFAULT",
    highway_option:"DEFAULT",
    avoid_option:"NONE",
    road_event_mode:"DEFAULT",
    vehicle_type:"PASSENGER",
    vehicle_restriction_revision:"vr-1",
    fuel_type:"GASOLINE",
    hipass_mode:"UNKNOWN_FALSE",
    heading_revision:"head-1",
    origin_revision:"origin-1",
    alternatives_mode:"SINGLE",
    context_authority_proven:true,
    ...overrides,
  };
}

function baseline(overrides={}){
  return {
    status:"SUCCESS",
    route_semantics:"REMAINING_ACTIVE_ROUTE",
    lineage_proven:true,
    navigation_session_id:"nav-1",
    trip_id:"trip-1",
    active_route_id:"route-active",
    active_route_revision:"ar-1",
    route_progress_revision:"progress-1",
    origin_revision:"origin-1",
    pair_generation:1,
    comparison_generation:1,
    total_seconds:1800,
    total_meters:20000,
    duration_unit:"SECOND",
    distance_unit:"METER",
    sections:[{seconds:900,meters:10000},{seconds:900,meters:10000}],
    source_time_epoch_ms:NOW-10_000,
    source_time_proven:true,
    retrieved_at_epoch_ms:NOW-5_000,
    received_elapsed_ms:10_000,
    clock_session_id:"boot-a",
    deadline_epoch_ms:NOW+40*60_000,
    uncertainty_seconds:{low:1750,high:1850},
    uncertainty_meters:{low:19800,high:20200},
    ...overrides,
  };
}

function via(overrides={}){
  return {
    status:"SUCCESS",
    complete_route:true,
    has_station_to_destination_continuation:true,
    connected_sections:true,
    target_snap_proven:true,
    destination_subject:"DEST:1",
    destination_revision:"dest-1",
    destination_entrance_id:"D-ENT-1",
    destination_approach_id:"D-APP-1",
    remaining_stops:["STOP:1","STOP:2"],
    insertion_index:0,
    station_target_type:"G4_VEHICLE_ENTRANCE",
    station_ingress_qualified:true,
    station_egress_qualified:true,
    illegal_maneuver:false,
    opposite_carriageway:false,
    pair_generation:1,
    comparison_generation:1,
    total_seconds:2100,
    total_meters:23000,
    duration_unit:"SECOND",
    distance_unit:"METER",
    sections:[{seconds:700,meters:8000},{seconds:700,meters:7500},{seconds:700,meters:7500}],
    source_time_epoch_ms:NOW-9_000,
    source_time_proven:true,
    retrieved_at_epoch_ms:NOW-4_000,
    received_elapsed_ms:10_100,
    clock_session_id:"boot-a",
    deadline_epoch_ms:NOW+40*60_000,
    pre_fuel_prefix_seconds:600,
    pre_fuel_prefix_meters:7000,
    uncertainty_seconds:{low:2040,high:2160},
    uncertainty_meters:{low:22700,high:23300},
    ...overrides,
  };
}

function now(overrides={}){
  return {epoch_ms:NOW+1_000,elapsed_ms:11_000,clock_session_id:"boot-a",...overrides};
}

function pick(overrides,key,fallback){
  return Object.prototype.hasOwnProperty.call(overrides,key) ? overrides[key] : fallback;
}

function evalDetour(overrides={}){
  return evaluateDetour({
    active:pick(overrides,"active",active()),
    baseline:pick(overrides,"baseline",baseline()),
    via:pick(overrides,"via",via()),
    baselineContext:pick(overrides,"baselineContext",context()),
    viaContext:pick(overrides,"viaContext",context()),
    allowSynthetic:true,
    routeProfile:pick(overrides,"routeProfile",routeProfile),
    freshnessPolicy:pick(overrides,"freshnessPolicy",freshnessPolicy),
    uncertaintyPolicy:pick(overrides,"uncertaintyPolicy",uncertaintyPolicy),
    numericPolicy:pick(overrides,"numericPolicy",numericPolicy),
    now:pick(overrides,"now",now()),
    destinationEquivalenceCertificate:pick(overrides,"destinationEquivalenceCertificate",null),
    insertionPolicy:pick(overrides,"insertionPolicy",insertionPolicy),
  });
}

test("G6-T01 complete qualified pair yields exact separate deltas",()=>{
  const r=evalDetour();
  assert.equal(r.comparison_status,ComparisonStatus.QUALIFIED_ESTIMATE);
  assert.equal(r.evidence_status,EvidenceStatus.VERIFIED);
  assert.equal(r.detour_seconds,300);
  assert.equal(r.detour_distance_m,3000);
  assert.equal(r.execution_authorized,false);
});

test("G6-T02 confirmed no active trip is NOT_APPLICABLE with null",()=>{
  const r=evalDetour({active:active({trip_state:"NONE"})});
  assert.equal(r.comparison_status,ComparisonStatus.NOT_APPLICABLE);
  assert.equal(r.detour_seconds,null);
});

test("G6-T03 unknown active state is UNKNOWN not NOT_APPLICABLE",()=>{
  assert.equal(evalDetour({active:active({trip_state:"UNKNOWN"})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T04 active trip missing snapshot field is UNKNOWN",()=>{
  assert.equal(evalDetour({active:active({active_route_id:null})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T05 original whole trip baseline is rejected",()=>{
  assert.equal(evalDetour({baseline:baseline({route_semantics:"ORIGINAL_WHOLE_TRIP"})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T06 fresh alternate same destination without lineage remains unproven",()=>{
  assert.equal(evalDetour({baseline:baseline({lineage_proven:false})}).reasons.includes("CURRENT_ROUTE_BASELINE_UNPROVEN"),true);
});

test("G6-T07 different trip/session/progress is STALE",()=>{
  for(const patch of [{trip_id:"other"},{navigation_session_id:"other"},{route_progress_revision:"other"}]){
    assert.equal(evalDetour({baseline:baseline(patch)}).comparison_status,ComparisonStatus.STALE);
  }
});

test("G6-T08 different final destination is CONFLICT",()=>{
  assert.equal(evalDetour({via:via({destination_subject:"DEST:OTHER"})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T09 same facility different final entrance conflicts absent equivalence",()=>{
  assert.equal(evalDetour({via:via({destination_entrance_id:"OTHER"})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T10 different final approach/carriageway conflicts",()=>{
  assert.equal(evalDetour({via:via({destination_approach_id:"OTHER"})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T11 omitted existing stop conflicts",()=>{
  assert.equal(evalDetour({via:via({remaining_stops:["STOP:1"]})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T12 reordered existing stops conflicts",()=>{
  assert.equal(evalDetour({via:via({remaining_stops:["STOP:2","STOP:1"]})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T13 arbitrary insertion index unsupported",()=>{
  assert.equal(evalDetour({via:via({insertion_index:1})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T14 missing station-to-destination continuation conflicts",()=>{
  assert.equal(evalDetour({via:via({has_station_to_destination_continuation:false})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T15 current-to-station summary only is UNKNOWN",()=>{
  assert.equal(evalDetour({via:via({complete_route:false})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T16 geometric distance cannot become route authority",()=>{
  const r=evalDetour({via:via({status:"SUCCESS",duration_unit:"GEOMETRIC_SECOND"})});
  assert.equal(r.comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T17 POI centroid as vehicle entry is UNKNOWN",()=>{
  assert.equal(evalDetour({via:via({station_target_type:"POI_CENTROID"})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T18 ingress qualified but unknown egress is UNKNOWN",()=>{
  assert.equal(evalDetour({via:via({station_egress_qualified:false})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T19 opposite carriageway or illegal turn conflicts",()=>{
  assert.equal(evalDetour({via:via({opposite_carriageway:true})}).comparison_status,ComparisonStatus.CONFLICT);
  assert.equal(evalDetour({via:via({illegal_maneuver:true})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T20 disconnected via sections conflicts",()=>{
  assert.equal(evalDetour({via:via({connected_sections:false})}).comparison_status,ComparisonStatus.CONFLICT);
});

test("G6-T21 unproven target snap is UNKNOWN",()=>{
  assert.equal(evalDetour({via:via({target_snap_proven:false})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T22 different priority is INCOMPARABLE",()=>{
  assert.equal(evalDetour({viaContext:context({priority:"SHORTEST"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T23 different toll highway avoid are INCOMPARABLE",()=>{
  for(const patch of [{toll_option:"NO_TOLL"},{highway_option:"NO_HIGHWAY"},{avoid_option:"FERRIES"}]){
    assert.equal(evalDetour({viaContext:context(patch)}).comparison_status,ComparisonStatus.INCOMPARABLE);
  }
});

test("G6-T24 different road-event or traffic mode is INCOMPARABLE",()=>{
  assert.equal(evalDetour({viaContext:context({road_event_mode:"DIFFERENT"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
  assert.equal(evalDetour({viaContext:context({traffic_mode:"STATIC"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T25 different vehicle fuel or Hi-Pass is INCOMPARABLE",()=>{
  assert.equal(evalDetour({viaContext:context({vehicle_type:"TRUCK"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
  assert.equal(evalDetour({viaContext:context({fuel_type:"DIESEL"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
  assert.equal(evalDetour({viaContext:context({hipass_mode:"TRUE"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T26 different heading or origin revision is STALE/INCOMPARABLE",()=>{
  assert.equal(evalDetour({baseline:baseline({origin_revision:"old"})}).comparison_status,ComparisonStatus.STALE);
  assert.equal(evalDetour({viaContext:context({heading_revision:"other"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T27 unknown effective defaults are INCOMPARABLE",()=>{
  assert.equal(evalDetour({viaContext:context({toll_option:null})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T28 different provider/map/model without equivalence is INCOMPARABLE",()=>{
  assert.equal(evalDetour({viaContext:context({provider:"OTHER"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
  assert.equal(evalDetour({viaContext:context({map_version:"map-v2"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T29 different traffic snapshots are INCOMPARABLE",()=>{
  assert.equal(evalDetour({viaContext:context({traffic_context_id:"traffic-2"})}).comparison_status,ComparisonStatus.INCOMPARABLE);
});

test("G6-T30 same request time/hash without authority remains UNKNOWN",()=>{
  assert.equal(evalDetour({viaContext:context({context_authority_proven:false})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T31 qualified common time-dependent context allows different route segment arrival times",()=>{
  assert.equal(evalDetour().comparison_status,ComparisonStatus.QUALIFIED_ESTIMATE);
});

test("G6-T32 retrieval substituted for source time is UNKNOWN",()=>{
  assert.equal(evalDetour({baseline:baseline({source_time_proven:false})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T33 missing freshness policy is UNKNOWN",()=>{
  assert.equal(evalDetour({freshnessPolicy:null}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T34 exact expiry deadline is STALE",()=>{
  const b=baseline({deadline_epoch_ms:NOW+1000});
  assert.equal(evalDetour({baseline:b,now:now({epoch_ms:NOW+1000})}).comparison_status,ComparisonStatus.STALE);
});

test("G6-T35 refetch same source snapshot does not reset source age",()=>{
  const p={...freshnessPolicy,max_retrieval_age_ms:2*60*60_000};
  const b1=baseline({retrieved_at_epoch_ms:NOW-5000});
  const b2=baseline({retrieved_at_epoch_ms:NOW+50000});
  const a=evaluateRouteFreshness(b1,now(),p,{allowSynthetic:true});
  const b=evaluateRouteFreshness(b2,now(),p,{allowSynthetic:true});
  assert.equal(a.deadline_epoch_ms,b.deadline_epoch_ms);
});

test("G6-T36 clock rollback/restart invalidates freshness",()=>{
  assert.equal(evalDetour({now:now({elapsed_ms:9000})}).comparison_status,ComparisonStatus.STALE);
  assert.equal(evalDetour({now:now({clock_session_id:"new"})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T37 via succeeds but baseline stale gives STALE",()=>{
  assert.equal(evalDetour({baseline:baseline({deadline_epoch_ms:NOW})}).comparison_status,ComparisonStatus.STALE);
});

test("G6-T38 baseline succeeds via timeout gives ERROR",()=>{
  assert.equal(evalDetour({via:via({status:"TIMEOUT"})}).comparison_status,ComparisonStatus.ERROR);
});

test("G6-T39 auth quota network failures give ERROR no fallback",()=>{
  for(const status of ["AUTH_ERROR","QUOTA_ERROR","NETWORK_ERROR"]) assert.equal(evalDetour({via:via({status})}).comparison_status,ComparisonStatus.ERROR);
});

test("G6-T40 partial candidate batch blocks optimum",()=>{
  assert.equal(evaluateCandidateCoverage({complete:false,sameBaselineCohort:true,candidateIds:["A"]}).complete,false);
});

test("G6-T41 late previous generation cannot overwrite current",()=>{
  assert.equal(evalDetour({baseline:baseline({pair_generation:1}),via:via({pair_generation:2})}).comparison_status,ComparisonStatus.STALE);
});

test("G6-T42 mixed comparison generations reject publish",()=>{
  assert.equal(evalDetour({baseline:baseline({comparison_generation:1}),via:via({comparison_generation:2})}).comparison_status,ComparisonStatus.STALE);
});

test("G6-T43 refresh starts with pending consent and invalidates it",()=>{
  const r=invalidateDetourBundle({active:true,consent_valid:true},"REFRESH_STARTED");
  assert.equal(r.pending,true); assert.equal(r.consent_valid,false);
});

test("G6-T44 refresh completes same totals is new generation/new consent",()=>{
  const r=invalidateDetourBundle({active:true,consent_valid:true},"REFRESH_COMPLETED_SAME_TOTALS");
  assert.equal(r.new_generation,true); assert.equal(r.consent_valid,false);
});

test("G6-T45 wrong units are rejected",()=>{
  assert.equal(evalDetour({via:via({distance_unit:"KILOMETER"})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T46 negative/nonfinite/overflow totals rejected",()=>{
  for(const bad of [-1,Infinity,Number.MAX_SAFE_INTEGER+1]){
    assert.equal(evalDetour({via:via({total_seconds:bad})}).comparison_status,ComparisonStatus.UNKNOWN);
  }
});

test("G6-T47 qualified zero-length leg is allowed and missing is not filled",()=>{
  const r=evalDetour({via:via({
    sections:[{seconds:0,meters:0},{seconds:1050,meters:11500},{seconds:1050,meters:11500}],
  })});
  assert.equal(r.comparison_status,ComparisonStatus.QUALIFIED_ESTIMATE);
  assert.equal(evalDetour({via:via({sections:[{seconds:null,meters:0}]})}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T48 total vs sections discrepancy conflicts unless approved rounding accounts",()=>{
  assert.equal(evalDetour({via:via({sections:[{seconds:1,meters:1}]})}).comparison_status,ComparisonStatus.CONFLICT);
  const p={...numericPolicy,allowed_total_section_rounding_seconds:2099,allowed_total_section_rounding_meters:22999};
  assert.equal(evalDetour({via:via({sections:[{seconds:1,meters:1}]}),numericPolicy:p}).comparison_status,ComparisonStatus.QUALIFIED_ESTIMATE);
});

test("G6-T49 positive and zero signed deltas retain exact values",()=>{
  assert.equal(evalDetour({via:via({total_seconds:1800,total_meters:20000,sections:[{seconds:1800,meters:20000}]})}).detour_seconds,0);
  assert.equal(evalDetour().detour_seconds,300);
});

test("G6-T50 negative seconds only requires review",()=>{
  const r=evalDetour({via:via({total_seconds:1700,total_meters:23000,sections:[{seconds:1700,meters:23000}]})});
  assert.equal(r.comparison_status,ComparisonStatus.NEGATIVE_DELTA_REVIEW_REQUIRED);
  assert.equal(r.detour_seconds,-100);
});

test("G6-T51 negative meters only or both retains signed diagnostics",()=>{
  const r=evalDetour({via:via({total_seconds:2100,total_meters:19000,sections:[{seconds:2100,meters:19000}]})});
  assert.equal(r.comparison_status,ComparisonStatus.NEGATIVE_DELTA_REVIEW_REQUIRED);
  assert.equal(r.detour_distance_m,-1000);
});

test("G6-T52 missing uncertainty claim policy is UNVERIFIED",()=>{
  const r=evalDetour({uncertaintyPolicy:null});
  assert.equal(r.comparison_status,ComparisonStatus.UNKNOWN);
  assert.equal(r.detour_seconds,300);
});

test("G6-T53 approved joint intervals use conservative subtraction bounds",()=>{
  assert.deepEqual(conservativeDeltaBounds({low:10,high:12},{low:20,high:25}),{low:8,high:15});
  const r=evalDetour();
  assert.deepEqual(r.detour_seconds_bounds,{low:190,high:410});
});

test("G6-T54 hard inclusive detour ceiling uses approved upper bound",()=>{
  const r=evalDetour();
  assert.equal(evaluateHardDetourCeiling(r,{max_seconds:r.detour_seconds_bounds.high}).satisfied,true);
  assert.equal(evaluateHardDetourCeiling(r,{max_seconds:r.detour_seconds_bounds.high-1}).satisfied,false);
});

test("G6-T55 dwell/queue cannot hide inside drive-only claim scope",()=>{
  assert.equal(evalDetour({uncertaintyPolicy:{...uncertaintyPolicy,claim_scope:"TOTAL_TRIP_WITH_DWELL"}}).comparison_status,ComparisonStatus.UNKNOWN);
});

test("G6-T56 G1 uses pre-fuel prefix rather than full via",()=>{
  const p=preFuelPrefixForReachability(via());
  assert.equal(p.qualified,true); assert.equal(p.meters,7000); assert.notEqual(p.meters,23000);
});

test("G6-T57 G1/G3 revision update invalidates bundle and consent",()=>{
  assert.equal(invalidateDetourBundle({active:true,consent_valid:true},"G1_REVISION_CHANGED").consent_valid,false);
  assert.equal(invalidateDetourBundle({active:true,consent_valid:true},"G3_REVISION_CHANGED").consent_valid,false);
});

test("G6-T58 G4 incarnation/entrance change invalidates via downstream bundle",()=>{
  assert.equal(invalidateDetourBundle({active:true,consent_valid:true},"G4_REVISION_CHANGED").active,false);
});

test("G6-T59 G5 identical-price refresh/ranking revision invalidates consent",()=>{
  assert.equal(invalidateDetourBundle({active:true,consent_valid:true},"G5_REVISION_CHANGED").consent_valid,false);
});

test("G6-T60 active reroute motion destination edit invalidate pair/ranking",()=>{
  for(const e of ["ACTIVE_REROUTE","ORIGIN_MOVED","DESTINATION_EDITED"]) assert.equal(invalidateDetourBundle({active:true,consent_valid:true},e).active,false);
});

test("G6-T61 price-detour tradeoff stays vector/set with no weighted score",()=>{
  const r=priceDetourTradeoff([{subject:"A",price:{amount_decimal:"1700"},detour:{detour_seconds:300,detour_distance_m:3000}}]);
  assert.equal(r.state,"PREFERENCE_REQUIRED"); assert.equal(r.winner,null);
});

test("G6-T62 equal metrics or overlapping uncertainty remains tied/unresolved",()=>{
  const a={subject:"A",assessment:evalDetour()};
  const b={subject:"B",assessment:evalDetour()};
  const cov=evaluateCandidateCoverage({complete:true,sameBaselineCohort:true,candidateIds:["A","B"]});
  const rank=rankLeastDetour([a,b],{coverage:cov});
  assert.deepEqual(rank.tied_subjects,["A","B"]);
  assert.equal(robustCompareIntervals(a.assessment,b.assessment).state,"OVERLAP_UNRESOLVED");
});

test("G6-T63 incomplete coverage/different cohort blocks ranking",()=>{
  for(const cov of [
    evaluateCandidateCoverage({complete:false,sameBaselineCohort:true,candidateIds:["A"]}),
    evaluateCandidateCoverage({complete:true,sameBaselineCohort:false,candidateIds:["A"]}),
  ]) assert.equal(rankLeastDetour([{subject:"A",assessment:evalDetour()}],{coverage:cov}).state,"UNKNOWN");
});

test("G6-T64 self-issued authority/live path/atomic mismatch never authorizes execution",()=>{
  assert.equal(LIVE_DETOUR_REGISTRY.enabled,false);
  assert.equal(OPINET_RUNTIME_CONFIG.enabled,false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled,false);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
  assert.equal(LIVE_PRICE_REGISTRY.enabled,false);
  assert.equal(evaluateDetour({live:true,active:active()}).execution_authorized,false);
  const fake=normalizeTrustedDetourObservation({verified:true},{trustedAdapter:false,sourceKind:"AUTHENTICATED_PROVIDER"});
  assert.equal(fake.authority_verified,false);
  const checks={};
  for(const key of [
    "request_revision","objective_revision","fuel_revision","range_revision","trip_revision",
    "route_progress_revision","destination_revision","origin_revision","heading_revision",
    "options_revision","vehicle_revision","traffic_revision","g4_revision","pair_generation",
    "g1_revision","g3_revision","g5_revision","ranking_revision","proposal_revision","consent_revision","clock_session_revision"
  ]) checks[key]={snapshot:"1",current:"1"};
  checks.deadlines_fresh=true; checks.refresh_in_progress=false;
  assert.equal(atomicExecutionRecheck(checks).allowed,false);
  const source=fs.readFileSync(new URL("../src/providers/detour-contract.mjs",import.meta.url),"utf8");
  assert.equal(source.includes("fetch("),false);
  assert.equal(source.includes("https://"),false);
  assert.equal(process.env.OPINET_CERTKEY,undefined);
  const schema=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-detour-evidence.schema.json",import.meta.url),"utf8"));
  assert.equal(schema.properties.contract_version.const,DETOUR_CONTRACT_VERSION);
  assert.equal(JSON.stringify(sanitizeDetourError({code:"NETWORK_ERROR",message:"SECRET 36.8 128.6"})).includes("SECRET"),false);
});
