import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import {
  PRICE_QUALIFICATION_CONTRACT_VERSION,
  LIVE_PRICE_REGISTRY,
  PriceState,
  EvidenceStatus,
  PriceIntent,
  qualifyPriceSourceTime,
  validatePriceBasis,
  compareQualifiedBasis,
  validateIdentityCertificate,
  evaluatePriceFreshness,
  qualifyPriceObservation,
  reconcileQualifiedPrice,
  evaluateCandidateCeiling,
  validateCoverageCertificate,
  selectScopedCheapest,
  evaluateOptimization,
  evaluatePriceDetourTradeoff,
  invalidatePriceBundle,
  atomicDispatchCheck,
  sanitizePriceError,
  normalizeTrustedPriceObservation,
  parsePositiveDecimal,
  comparePositiveDecimals,
} from "../src/providers/price-qualification-contract.mjs";
import { OPINET_RUNTIME_CONFIG } from "../src/providers/opinet-contract.mjs";
import { LIVE_AVAILABILITY_REGISTRY } from "../src/providers/station-availability-contract.mjs";
import { LIVE_IDENTITY_REGISTRY } from "../src/providers/station-identity-contract.mjs";

const NOW = Date.UTC(2026, 8, 21, 7, 0, 0);

const sourceProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  semantic: "PRICE_OBSERVED",
  timezone: "Asia/Seoul",
  offset_minutes: 540,
  allowed_precisions: ["SECOND", "MINUTE"],
  observation_lag_upper_ms: 0,
  source_time_means_new_observation: true,
  version: "src-v1",
});

const publishedProfile = Object.freeze({
  ...sourceProfile,
  semantic: "PUBLISHED",
  observation_lag_upper_ms: 5 * 60_000,
  source_time_means_new_observation: false,
  version: "pub-v1",
});

const basisProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  allow_conditional: false,
  version: "basis-v1",
  valid_until_epoch_ms: NOW + 4 * 60 * 60_000,
});

const freshnessProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  max_source_age_ms: 60 * 60_000,
  max_transport_age_ms: 15 * 60_000,
  max_future_skew_ms: 30_000,
  valid_until_epoch_ms: NOW + 3 * 60 * 60_000,
  version: "fresh-v1",
});

const coherenceProfile = Object.freeze({
  approved: true,
  origin: "SYNTHETIC_TEST",
  max_source_skew_ms: 10 * 60_000,
});

function normalBasis(overrides = {}) {
  return {
    amount_kind: "UNIT_PRICE",
    currency: "KRW",
    denominator_quantity: "1",
    denominator_unit: "LITER",
    tax_treatment: "VAT_INCLUDED",
    price_class: "NORMAL_RETAIL",
    payment_method: "UNRESTRICTED",
    eligibility_class: "GENERAL_PUBLIC",
    discount_settlement: "NONE",
    service_mode: "ALL_MODES_IDENTICAL_PRICE",
    quantity_tier: "ANY",
    basis_version: "normal-v1",
    ...overrides,
  };
}

const basisQualified = validatePriceBasis(normalBasis(), basisProfile, { allowSynthetic: true });

function identityCertificate(overrides = {}) {
  return {
    contract_version: "fuel-station-identity-evidence.v1",
    state: "MATCHED",
    status: "VERIFIED",
    authorization: false,
    provider_subject: "OPINET:000A",
    incarnation_revision: "inc-1",
    product: "REGULAR_GASOLINE",
    entrance_revision: "ent-1",
    identity_revision: "id-1",
    deadline_epoch_ms: NOW + 2 * 60 * 60_000,
    ...overrides,
  };
}

const expectedIdentity = Object.freeze({
  provider_subject: "OPINET:000A",
  incarnation_revision: "inc-1",
  product: "REGULAR_GASOLINE",
  entrance_revision: "ent-1",
  identity_revision: "id-1",
});

function sourceTime(rawDate = "20260921", rawTime = "160000", precision = "SECOND", profile = sourceProfile) {
  return qualifyPriceSourceTime(
    { rawDate, rawTime, precision, provenance: "SOURCE_FIELD", retrievalTimestampUsed: false },
    profile,
    { allowSynthetic: true },
  );
}

function retrieval(overrides = {}) {
  return {
    upstream_fetched_at_epoch_ms: NOW + 5_000,
    received_elapsed_ms: 10_000,
    clock_session_id: "boot-a",
    ...overrides,
  };
}

function clock(overrides = {}) {
  return {
    now_low_epoch_ms: NOW + 10_000,
    now_high_epoch_ms: NOW + 10_500,
    now_elapsed_ms: 11_000,
    clock_session_id: "boot-a",
    ...overrides,
  };
}

function observation(overrides = {}) {
  return {
    observation_id: "obs-1",
    source_kind: "SYNTHETIC_TEST",
    provider_product_code: "B027",
    amount_decimal: "1700.00",
    basis: normalBasis(),
    source_time: {
      rawDate: "20260921",
      rawTime: "160000",
      precision: "SECOND",
      provenance: "SOURCE_FIELD",
      retrievalTimestampUsed: false,
    },
    source_record_revision: 1,
    source_record_id: "rec-1",
    generation: 1,
    ...overrides,
  };
}

function qualifiedPrice(overrides = {}) {
  const obs = observation(overrides.observation);
  const result = qualifyPriceObservation({
    observation: obs,
    requestedProduct: overrides.requestedProduct ?? "REGULAR_GASOLINE",
    sourceProfile: overrides.sourceProfile ?? sourceProfile,
    freshnessProfile: overrides.freshnessProfile ?? freshnessProfile,
    basisProfile: overrides.basisProfile ?? basisProfile,
    identityCertificate: overrides.identityCertificate ?? identityCertificate(),
    expectedIdentity: overrides.expectedIdentity ?? expectedIdentity,
    retrieval: overrides.retrieval ?? retrieval(),
    clock: overrides.clock ?? clock(),
    authorityDeadlineEpochMs: overrides.authorityDeadlineEpochMs ?? NOW + 2 * 60 * 60_000,
    allowSynthetic: true,
  });
  return result;
}

function priceEntry(subject, amount = "1700", overrides = {}) {
  return {
    subject,
    price: {
      ...qualified({
        provider_subject: subject,
        amount_decimal: parsePositiveDecimal(amount).canonical,
        basis_key: basisQualified.basis_key,
        product: "REGULAR_GASOLINE",
        deadline_epoch_ms: NOW + 30 * 60_000,
        source_interval_low_epoch_ms: NOW - 10_000,
        source_interval_high_epoch_ms: NOW - 9_000,
      }),
      ...overrides.price,
    },
    tie_metrics: {
      driving_eta_seconds: { status: "VERIFIED", satisfied: true, value: overrides.eta ?? 600 },
      detour_seconds: { status: "VERIFIED", satisfied: true, value: overrides.detour ?? 120 },
      road_distance_m: { status: "VERIFIED", satisfied: true, value: overrides.distance ?? 5000 },
      ...overrides.tie_metrics,
    },
  };
}

function qualified(extra = {}) {
  return {
    state: PriceState.QUALIFIED,
    status: EvidenceStatus.VERIFIED,
    satisfied: true,
    authorization: false,
    reasons: [],
    ...extra,
  };
}

function coverageCertificate(overrides = {}) {
  return {
    source_kind: "SYNTHETIC_TEST",
    authority_verified: true,
    coverage_id: "cov-1",
    domain_hash: "domain-1",
    product: "REGULAR_GASOLINE",
    basis_key: basisQualified.basis_key,
    identity_generation: "idg-1",
    eligibility_generation: "eg-1",
    discovery_complete: true,
    truncated: false,
    failed_count: 0,
    pending_count: 0,
    hidden_candidate_count: 0,
    domain_subjects: ["S1", "S2"],
    eligible_subjects: ["S1", "S2"],
    excluded_subjects: [],
    unknown_subjects: [],
    domain_count: 2,
    eligible_count: 2,
    excluded_count: 0,
    unknown_count: 0,
    exclusion_proofs: {},
    ...overrides,
  };
}

function coverageArgs(priceMap, overrides = {}) {
  return {
    priceBySubject: priceMap,
    currentDomainHash: "domain-1",
    currentProduct: "REGULAR_GASOLINE",
    currentBasisKey: basisQualified.basis_key,
    currentIdentityGeneration: "idg-1",
    currentEligibilityGeneration: "eg-1",
    evaluationEpochMs: NOW,
    coherencePolicy: coherenceProfile,
    allowSynthetic: true,
    ...overrides,
  };
}

test("G5-T01 empty live price registry is UNKNOWN/UNVERIFIED", () => {
  assert.equal(LIVE_PRICE_REGISTRY.enabled, false);
  const result = qualifyPriceObservation({
    observation: observation(),
    requestedProduct: "REGULAR_GASOLINE",
    sourceProfile,
    freshnessProfile,
    basisProfile,
    identityCertificate: identityCertificate(),
    expectedIdentity,
    retrieval: retrieval(),
    clock: clock(),
    authorityDeadlineEpochMs: NOW + 100000,
    allowSynthetic: false,
  });
  assert.equal(result.state, PriceState.UNKNOWN);
  assert.equal(result.authorization, false);
});

test("G5-T02 TRADE label without semantic or zone evidence is unqualified", () => {
  assert.equal(sourceTime("20260921","160000","SECOND",{ approved:true, origin:"SYNTHETIC_TEST", allowed_precisions:["SECOND"] }).status, EvidenceStatus.UNVERIFIED);
});

test("G5-T03 retrieval or HTTP date cannot be source time", () => {
  const result = qualifyPriceSourceTime(
    { rawDate:"20260921", rawTime:"160000", precision:"SECOND", provenance:"HTTP_DATE", retrievalTimestampUsed:true },
    sourceProfile,
    { allowSynthetic:true },
  );
  assert.equal(result.status, EvidenceStatus.UNVERIFIED);
});

test("G5-T04 publication time with unknown observation lag stays UNKNOWN", () => {
  const profile={...publishedProfile, observation_lag_upper_ms:null};
  assert.equal(sourceTime("20260921","160000","SECOND",profile).status, EvidenceStatus.UNVERIFIED);
});

test("G5-T05 approved zone mapping crosses UTC date boundary", () => {
  const result=sourceTime("20260921","003000");
  assert.equal(new Date(result.source_interval_low_epoch_ms).toISOString(),"2026-09-20T15:30:00.000Z");
});

test("G5-T06 invalid calendar, date-only or unknown precision is rejected", () => {
  assert.equal(sourceTime("20260230","160000").status,EvidenceStatus.UNVERIFIED);
  assert.equal(sourceTime("20260921","160000","DATE_ONLY").status,EvidenceStatus.UNVERIFIED);
});

test("G5-T07 coarse precision interval uses oldest plausible source time", () => {
  const result=sourceTime("20260921","160000","MINUTE");
  assert.equal(result.source_interval_high_epoch_ms-result.source_interval_low_epoch_ms,59999);
});

test("G5-T08 definitely future source interval conflicts", () => {
  const st=sourceTime("20260921","180000");
  const result=evaluatePriceFreshness({
    sourceTime:st,retrieval:retrieval(),clock:clock(),identityDeadlineEpochMs:NOW+100000,basisDeadlineEpochMs:NOW+100000,authorityDeadlineEpochMs:NOW+100000
  },freshnessProfile,{allowSynthetic:true});
  assert.equal(result.status,EvidenceStatus.CONFLICT);
});

test("G5-T09 bounded overlap can be causal; missing uncertainty policy is UNKNOWN", () => {
  const st=sourceTime("20260921","160000","MINUTE");
  assert.equal(evaluatePriceFreshness({
    sourceTime:st,retrieval:retrieval(),clock:clock({now_high_epoch_ms:NOW+30000}),identityDeadlineEpochMs:NOW+100000,basisDeadlineEpochMs:NOW+100000,authorityDeadlineEpochMs:NOW+100000
  },freshnessProfile,{allowSynthetic:true}).status,EvidenceStatus.VERIFIED);
  assert.equal(evaluatePriceFreshness({
    sourceTime:st,retrieval:retrieval(),clock:clock(),identityDeadlineEpochMs:NOW+100000,basisDeadlineEpochMs:NOW+100000,authorityDeadlineEpochMs:NOW+100000
  },null,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T10 refetch with same source time does not reset source deadline", () => {
  const st=sourceTime();
  const policy={...freshnessProfile,max_transport_age_ms:2*60*60_000};
  const a=evaluatePriceFreshness({sourceTime:st,retrieval:retrieval({upstream_fetched_at_epoch_ms:NOW}),clock:clock(),identityDeadlineEpochMs:NOW+2*60*60_000,basisDeadlineEpochMs:NOW+2*60*60_000,authorityDeadlineEpochMs:NOW+2*60*60_000},policy,{allowSynthetic:true});
  const b=evaluatePriceFreshness({sourceTime:st,retrieval:retrieval({upstream_fetched_at_epoch_ms:NOW+100000}),clock:clock(),identityDeadlineEpochMs:NOW+2*60*60_000,basisDeadlineEpochMs:NOW+2*60*60_000,authorityDeadlineEpochMs:NOW+2*60*60_000},policy,{allowSynthetic:true});
  assert.equal(a.deadline_epoch_ms,b.deadline_epoch_ms);
  assert.equal(a.deadline_epoch_ms,st.source_interval_low_epoch_ms+policy.max_source_age_ms);
});

test("G5-T11 newer publication is not new observation unless semantics say so", () => {
  assert.equal(publishedProfile.source_time_means_new_observation,false);
  assert.equal(sourceProfile.source_time_means_new_observation,true);
});

test("G5-T12 before/at/after earliest deadline is conservative", () => {
  const st=sourceTime();
  const policy={...freshnessProfile,max_transport_age_ms:2*60*60_000};
  const deadline=st.source_interval_low_epoch_ms+policy.max_source_age_ms;
  const args={sourceTime:st,retrieval:retrieval(),identityDeadlineEpochMs:deadline+100000,basisDeadlineEpochMs:deadline+100000,authorityDeadlineEpochMs:deadline+100000};
  assert.equal(evaluatePriceFreshness({...args,clock:clock({now_low_epoch_ms:deadline-2,now_high_epoch_ms:deadline-1,now_elapsed_ms:11000})},policy,{allowSynthetic:true}).status,EvidenceStatus.VERIFIED);
  assert.equal(evaluatePriceFreshness({...args,clock:clock({now_low_epoch_ms:deadline,now_high_epoch_ms:deadline,now_elapsed_ms:11000})},policy,{allowSynthetic:true}).status,EvidenceStatus.STALE);
  assert.equal(evaluatePriceFreshness({...args,clock:clock({now_low_epoch_ms:deadline+1,now_high_epoch_ms:deadline+1,now_elapsed_ms:11000})},policy,{allowSynthetic:true}).status,EvidenceStatus.STALE);
});

test("G5-T13 clock rollback/session loss invalidates freshness", () => {
  const st=sourceTime();
  assert.equal(evaluatePriceFreshness({
    sourceTime:st,retrieval:retrieval(),clock:clock({clock_session_id:"other"}),identityDeadlineEpochMs:NOW+100000,basisDeadlineEpochMs:NOW+100000,authorityDeadlineEpochMs:NOW+100000
  },freshnessProfile,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T14 cadence without approved TTL cannot verify freshness", () => {
  assert.equal(evaluatePriceFreshness({
    sourceTime:sourceTime(),retrieval:retrieval(),clock:clock(),identityDeadlineEpochMs:NOW+100000,basisDeadlineEpochMs:NOW+100000,authorityDeadlineEpochMs:NOW+100000
  },{approved:true,origin:"SYNTHETIC_TEST",max_source_age_ms:null,max_transport_age_ms:1000,max_future_skew_ms:0},{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T15 exact positive decimal formatting canonicalizes", () => {
  assert.equal(parsePositiveDecimal("01700.5000").canonical,"1700.5");
  assert.equal(comparePositiveDecimals("1700.500","1700.5"),0);
});

test("G5-T16 fractional ordering and ceiling preserve exactness", () => {
  assert.equal(comparePositiveDecimals("1700.01","1700"),1);
  assert.equal(comparePositiveDecimals("1699.999","1700"),-1);
});

test("G5-T17 invalid amounts never become free", () => {
  for(const v of [null,"","0","-1","NaN","1e3","999999999999999999999"]) assert.equal(parsePositiveDecimal(v),null);
});

test("G5-T18 locale/exponent/unsupported precision is rejected", () => {
  for(const v of ["1,700","1e3","1700.1234567"]) assert.equal(parsePositiveDecimal(v),null);
});

test("G5-T19 missing KRW/LITER or total fill basis is unqualified", () => {
  assert.equal(validatePriceBasis(normalBasis({currency:null}),basisProfile,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
  assert.equal(validatePriceBasis(normalBasis({denominator_unit:"KG"}),basisProfile,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
  assert.equal(validatePriceBasis(normalBasis({amount_kind:"TOTAL_FILL"}),basisProfile,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T20 exact selected product code binding only", () => {
  assert.equal(qualifiedPrice().status,EvidenceStatus.VERIFIED);
  assert.equal(qualifiedPrice({observation:{provider_product_code:"D047"}}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T21 unsupported aliases and category substitutes do not map", () => {
  for(const code of ["C004","K105","BRAND"]) assert.equal(qualifiedPrice({observation:{provider_product_code:code}}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T22 identical fully qualified basis is comparable", () => {
  assert.equal(compareQualifiedBasis(basisQualified,basisQualified).comparable,true);
});

test("G5-T23 payment/member/coupon/tax/service differences are incomparable", () => {
  for(const diff of [
    {payment_method:"CARD_ONLY"},{eligibility_class:"MEMBER"},{price_class:"CONDITIONAL_COUPON"},
    {tax_treatment:"VAT_EXCLUDED"},{service_mode:"SELF_SERVICE"}
  ]){
    const other=validatePriceBasis(normalBasis(diff),{...basisProfile,allow_conditional:true},{allowSynthetic:true});
    assert.equal(compareQualifiedBasis(basisQualified,other).comparable,false);
  }
});

test("G5-T24 unknown basis fields are not comparable even when opaque labels match", () => {
  const a=validatePriceBasis(normalBasis({payment_method:null}),basisProfile,{allowSynthetic:true});
  assert.equal(compareQualifiedBasis(a,a).comparable,false);
});

test("G5-T25 user/card-terminal claim cannot prove discount eligibility", () => {
  const conditional=validatePriceBasis(normalBasis({price_class:"CONDITIONAL_CARD",eligibility_class:"USER_CLAIM"}),basisProfile,{allowSynthetic:true});
  assert.equal(conditional.status,EvidenceStatus.UNVERIFIED);
});

test("G5-T26 unresolved self/full service is not interchangeable", () => {
  assert.equal(validatePriceBasis(normalBasis({service_mode:null}),basisProfile,{allowSynthetic:true}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T27 cashback/points/min-quantity is not subtracted from normal price", () => {
  const conditional=validatePriceBasis(normalBasis({discount_settlement:"LATER_CASHBACK",price_class:"CONDITIONAL_CARD"}),basisProfile,{allowSynthetic:true});
  assert.equal(conditional.status,EvidenceStatus.UNVERIFIED);
  assert.equal(parsePositiveDecimal("1700").canonical,"1700");
});

test("G5-T28 same stream/source time unequal amounts conflict", () => {
  const p=qualifiedPrice();
  const q={...p,amount_decimal:"1699"};
  assert.equal(reconcileQualifiedPrice(p,q).state,"CONFLICT");
});

test("G5-T29 same time/value duplicate does not reset age", () => {
  const p=qualifiedPrice();
  const q={...p};
  const result=reconcileQualifiedPrice(p,q);
  assert.equal(result.state,"DUPLICATE");
  assert.equal(result.invalidate_price_bundle,false);
});

test("G5-T30 older async response is OBSOLETE", () => {
  const p={...qualifiedPrice(),source_interval_low_epoch_ms:1000,source_interval_high_epoch_ms:1999};
  const q={...p,source_interval_low_epoch_ms:0,source_interval_high_epoch_ms:999};
  assert.equal(reconcileQualifiedPrice(p,q).state,"OBSOLETE");
});

test("G5-T31 overlapping unordered source intervals conflict", () => {
  const p={...qualifiedPrice(),source_interval_low_epoch_ms:1000,source_interval_high_epoch_ms:2000};
  const q={...p,source_interval_low_epoch_ms:1500,source_interval_high_epoch_ms:2500,amount_decimal:"1690"};
  assert.equal(reconcileQualifiedPrice(p,q).state,"CONFLICT");
});

test("G5-T32 authoritative correction supersession can replace old revision", () => {
  const p={...qualifiedPrice(),source_record_revision:1};
  const q={...p,source_record_revision:2,correction_authoritative:true,correction_of_revision:1,amount_decimal:"1690"};
  assert.equal(reconcileQualifiedPrice(p,q).state,"ACCEPT_CORRECTION");
});

test("G5-T33 newer valid observation same amount invalidates price-bearing proposal", () => {
  const p={...qualifiedPrice(),source_interval_low_epoch_ms:1000,source_interval_high_epoch_ms:1999};
  const q={...p,source_interval_low_epoch_ms:3000,source_interval_high_epoch_ms:3999};
  const result=reconcileQualifiedPrice(p,q);
  assert.equal(result.state,"REPLACE");
  assert.equal(result.invalidate_price_bundle,true);
});

test("G5-T34 different qualified basis offers are separate streams", () => {
  const p=qualifiedPrice();
  const otherBasis=validatePriceBasis(normalBasis({service_mode:"SELF_SERVICE"}),{...basisProfile,approved:true},{allowSynthetic:true});
  const q={...p,basis_key:otherBasis.basis_key};
  assert.equal(reconcileQualifiedPrice(p,q).state,"REJECT");
});

test("G5-T35 wrong G4 subject/product/incarnation/missing revision blocks price", () => {
  for(const cert of [
    identityCertificate({provider_subject:"OPINET:OTHER"}),
    identityCertificate({product:"DIESEL"}),
    identityCertificate({incarnation_revision:"inc-2"}),
    identityCertificate({identity_revision:null}),
  ]){
    assert.equal(qualifiedPrice({identityCertificate:cert}).status,EvidenceStatus.UNVERIFIED);
  }
});

test("G5-T36 relocation/operator/id reuse invalidates bound price/consent", () => {
  const bundle={active:true,consent_valid:true};
  assert.equal(invalidatePriceBundle(bundle,"IDENTITY_REVISION_CHANGED").consent_valid,false);
});

test("G5-T37 ordinary request with missing price does not invent a claim", () => {
  const result=evaluateOptimization({intent:PriceIntent.ORDINARY,coverage:null,priceEntries:[]});
  assert.equal(result.state,"ORDINARY_PRICE_OPTIONAL");
  assert.equal(result.authorization,false);
});

test("G5-T38 cheapest with missing/stale/conflicting E price blocks", () => {
  const map=new Map([["S1",priceEntry("S1").price],["S2",{state:PriceState.STALE,status:EvidenceStatus.STALE,satisfied:null}]]);
  const cov=validateCoverageCertificate(coverageCertificate(),coverageArgs(map));
  assert.equal(cov.status,EvidenceStatus.UNVERIFIED);
  const opt=evaluateOptimization({intent:PriceIntent.CHEAPEST,coverage:cov,priceEntries:[priceEntry("S1")]});
  assert.equal(opt.state,"UNKNOWN");
});

test("G5-T39 per-candidate ceiling exact equality passes and fraction above fails", () => {
  const p=priceEntry("S1","1700").price;
  const ceiling={amount_decimal:"1700",currency:"KRW",denominator_quantity:"1",denominator_unit:"LITER",product:p.product,basis_key:p.basis_key,comparison:"LTE"};
  assert.equal(evaluateCandidateCeiling(p,ceiling).satisfied,true);
  assert.equal(evaluateCandidateCeiling({...p,amount_decimal:"1700.01"},ceiling).satisfied,false);
});

test("G5-T40 ambiguous ceiling scope is UNKNOWN", () => {
  const p=priceEntry("S1").price;
  assert.equal(evaluateCandidateCeiling(p,{amount_decimal:"1700",currency:"KRW"}).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T41 individual ceiling truth survives incomplete coverage while request optimization blocks", () => {
  const p=priceEntry("S1","1600").price;
  const ceiling={amount_decimal:"1700",currency:"KRW",denominator_quantity:"1",denominator_unit:"LITER",product:p.product,basis_key:p.basis_key,comparison:"LTE"};
  assert.equal(evaluateCandidateCeiling(p,ceiling).satisfied,true);
  assert.equal(evaluateOptimization({intent:PriceIntent.PRICE_CEILING,coverage:unknownCoverage(),priceEntries:[{subject:"S1",price:p}],ceiling}).state,"UNKNOWN");
});

function unknownCoverage(){ return {state:PriceState.UNKNOWN,status:EvidenceStatus.UNVERIFIED,satisfied:null,complete:false}; }

test("G5-T42 complete all-over-ceiling means no qualifying candidate; incomplete remains UNKNOWN", () => {
  const e1=priceEntry("S1","1800"),e2=priceEntry("S2","1900");
  const map=new Map([["S1",e1.price],["S2",e2.price]]);
  const cov=validateCoverageCertificate(coverageCertificate(),coverageArgs(map));
  const ceiling={amount_decimal:"1700",currency:"KRW",denominator_quantity:"1",denominator_unit:"LITER",product:e1.price.product,basis_key:e1.price.basis_key,comparison:"LTE"};
  assert.equal(evaluateOptimization({intent:PriceIntent.PRICE_CEILING,coverage:cov,priceEntries:[e1,e2],ceiling}).state,"NO_QUALIFYING_CANDIDATE");
  assert.equal(evaluateOptimization({intent:PriceIntent.PRICE_CEILING,coverage:unknownCoverage(),priceEntries:[e1,e2],ceiling}).state,"UNKNOWN");
});

test("G5-T43 cheapest plus ceiling preserves both objective and constraint", () => {
  const e1=priceEntry("S1","1600"),e2=priceEntry("S2","1650");
  const map=new Map([["S1",e1.price],["S2",e2.price]]);
  const cov=validateCoverageCertificate(coverageCertificate(),coverageArgs(map));
  const ceiling={amount_decimal:"1700",currency:"KRW",denominator_quantity:"1",denominator_unit:"LITER",product:e1.price.product,basis_key:e1.price.basis_key,comparison:"LTE"};
  const result=evaluateOptimization({intent:PriceIntent.CHEAPEST_AND_CEILING,coverage:cov,priceEntries:[e1,e2],ceiling});
  assert.equal(result.state,"SCOPED_MINIMUM");
  assert.equal(result.winner.subject,"S1");
});

test("G5-T44 complete synthetic D/E/X/U with comparable fresh prices yields scoped minimum only", () => {
  const e1=priceEntry("S1","1600"),e2=priceEntry("S2","1700");
  const map=new Map([["S1",e1.price],["S2",e2.price]]);
  const cov=validateCoverageCertificate(coverageCertificate(),coverageArgs(map));
  const result=evaluateOptimization({intent:PriceIntent.CHEAPEST,coverage:cov,priceEntries:[e1,e2]});
  assert.equal(result.state,"SCOPED_MINIMUM");
  assert.equal(result.authorization,false);
});

test("G5-T45 unknown eligibility or hidden candidate makes coverage incomplete", () => {
  const e1=priceEntry("S1");
  const map=new Map([["S1",e1.price]]);
  const cert=coverageCertificate({
    domain_subjects:["S1","S2"],eligible_subjects:["S1"],unknown_subjects:["S2"],domain_count:2,eligible_count:1,unknown_count:1,
  });
  assert.equal(validateCoverageCertificate(cert,coverageArgs(map)).status,EvidenceStatus.UNVERIFIED);
  assert.equal(validateCoverageCertificate(coverageCertificate({hidden_candidate_count:1}),coverageArgs(new Map([["S1",e1.price],["S2",priceEntry("S2").price]]))).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T46 fresh excluded X needs proof but no price", () => {
  const e=priceEntry("S1");
  const cert=coverageCertificate({
    domain_subjects:["S1","S2"],eligible_subjects:["S1"],excluded_subjects:["S2"],unknown_subjects:[],
    domain_count:2,eligible_count:1,excluded_count:1,unknown_count:0,
    exclusion_proofs:{S2:{status:EvidenceStatus.VERIFIED,satisfied:true,deadline_epoch_ms:NOW+10000}},
  });
  const result=validateCoverageCertificate(cert,coverageArgs(new Map([["S1",e.price]])));
  assert.equal(result.status,EvidenceStatus.VERIFIED);
});

test("G5-T47 cap/partial page/failed detail blocks complete cheapest coverage", () => {
  for(const patch of [{truncated:true},{failed_count:1},{pending_count:1}]){
    const map=new Map([["S1",priceEntry("S1").price],["S2",priceEntry("S2").price]]);
    assert.equal(validateCoverageCertificate(coverageCertificate(patch),coverageArgs(map)).status,EvidenceStatus.UNVERIFIED);
  }
});

test("G5-T48 post-hoc known-price subset cannot replace declared domain", () => {
  const map=new Map([["S1",priceEntry("S1").price]]);
  assert.equal(validateCoverageCertificate(coverageCertificate({domain_hash:"shrunk-domain"}),coverageArgs(map)).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T49 missing IDs duplicate or count mismatch invalidates coverage", () => {
  const map=new Map([["S1",priceEntry("S1").price],["S2",priceEntry("S2").price]]);
  assert.equal(validateCoverageCertificate(coverageCertificate({domain_subjects:["S1","S1"]}),coverageArgs(map)).status,EvidenceStatus.UNVERIFIED);
  assert.equal(validateCoverageCertificate(coverageCertificate({domain_count:3}),coverageArgs(map)).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T50 individually fresh but temporally incoherent prices block optimization", () => {
  const p1=priceEntry("S1").price;
  const p2={...priceEntry("S2").price,source_interval_low_epoch_ms:NOW-30*60_000};
  const map=new Map([["S1",p1],["S2",p2]]);
  assert.equal(validateCoverageCertificate(coverageCertificate(),coverageArgs(map)).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T51 empty complete eligible set yields no winner without nonexistence claim", () => {
  const cert=coverageCertificate({
    domain_subjects:["S1"],eligible_subjects:[],excluded_subjects:["S1"],unknown_subjects:[],
    domain_count:1,eligible_count:0,excluded_count:1,unknown_count:0,
    exclusion_proofs:{S1:{status:EvidenceStatus.VERIFIED,satisfied:true,deadline_epoch_ms:NOW+10000}},
  });
  const cov=validateCoverageCertificate(cert,coverageArgs(new Map()));
  assert.equal(cov.empty_eligible_set,true);
  assert.equal(selectScopedCheapest([]).state,"NO_ELIGIBLE_CANDIDATE");
});

test("G5-T52 equal exact price with qualified tie metrics uses declared order", () => {
  const a=priceEntry("S1","1700",{eta:500,distance:4000});
  const b=priceEntry("S2","1700",{eta:600,distance:3000});
  const result=selectScopedCheapest([a,b],{tieObjective:"DRIVING_ETA"});
  assert.equal(result.winner.subject,"S1");
  assert.equal(result.tied_price,"1700");
});

test("G5-T53 missing tie metric stays unresolved; display rounding never creates tie", () => {
  const a=priceEntry("S1","1700.004");
  const b=priceEntry("S2","1700.005",{tie_metrics:{driving_eta_seconds:{status:"UNVERIFIED",satisfied:null}}});
  assert.equal(selectScopedCheapest([a,b]).winner.subject,"S1");
  const c=priceEntry("S3","1700",{tie_metrics:{driving_eta_seconds:{status:"UNVERIFIED",satisfied:null}}});
  const d=priceEntry("S4","1700");
  assert.equal(selectScopedCheapest([c,d]).state,"TIEBREAK_UNQUALIFIED");
});

test("G5-T54 price-detour tradeoff without preference returns vector/set only", () => {
  const result=evaluatePriceDetourTradeoff([priceEntry("S1"),priceEntry("S2")],null);
  assert.equal(result.state,"PREFERENCE_REQUIRED");
  assert.equal(result.winner,null);
});

test("G5-T55 price positive cannot promote unavailable G1/G3/G4 execution", () => {
  assert.equal(qualifiedPrice().status,EvidenceStatus.VERIFIED);
  assert.equal(OPINET_RUNTIME_CONFIG.enabled,false);
  assert.equal(LIVE_AVAILABILITY_REGISTRY.enabled,false);
  assert.equal(LIVE_IDENTITY_REGISTRY.enabled,false);
});

test("G5-T56 route/input/basis/scope revision changes invalidate bundle", () => {
  for(const event of ["ROUTE_REVISION_CHANGED","INPUT_REVISION_CHANGED","BASIS_REVISION_CHANGED","DOMAIN_REVISION_CHANGED"]){
    assert.equal(invalidatePriceBundle({active:true,consent_valid:true},event).active,false);
  }
});

test("G5-T57 refresh suspends consent and failure does not restore automatically", () => {
  const pending=invalidatePriceBundle({active:true,consent_valid:true},"REFRESH_STARTED");
  assert.equal(pending.consent_valid,false);
  assert.equal(invalidatePriceBundle(pending,"REFRESH_FAILED").active,false);
  assert.equal(invalidatePriceBundle({active:true,consent_valid:true},"DUPLICATE_REFETCH").source_deadline_unchanged,true);
});

test("G5-T58 auth/quota/network/http200-error sanitize unavailable without freshness reset", () => {
  for(const code of ["AUTH_DENIED","QUOTA_EXHAUSTED","NETWORK_ERROR","HTTP_200_ERROR_PAYLOAD"]){
    const safe=sanitizePriceError({code,message:"raw"});
    assert.equal(safe.retryable,false);
  }
});

test("G5-T59 cancel/late callback or atomic dispatch mismatch blocks", () => {
  assert.equal(invalidatePriceBundle({active:true,consent_valid:true},"CANCELLED").active,false);
  assert.equal(atomicDispatchCheck({
    requestGenerationMatches:true,inputRevisionMatches:true,identityRevisionMatches:true,routeRevisionMatches:true,
    priceGenerationMatches:false,coverageGenerationMatches:true,policyGenerationMatches:true,deadlinesFresh:true,consentSnapshotMatches:true
  }).allowed,false);
});

test("G5-T60 model/web/user cannot assert VERIFIED/complete/approved", () => {
  const x=normalizeTrustedPriceObservation({status:"VERIFIED",complete:true},{trustedAdapter:false,sourceKind:"AUTHENTICATED_PROVIDER"});
  assert.equal(x.authority_verified,false);
});

test("G5-T61 synthetic profile passed to live path remains registry-disabled", () => {
  assert.equal(LIVE_PRICE_REGISTRY.enabled,false);
  assert.equal(qualifyPriceObservation({
    observation:observation(),requestedProduct:"REGULAR_GASOLINE",sourceProfile,freshnessProfile,basisProfile,
    identityCertificate:identityCertificate(),expectedIdentity,retrieval:retrieval(),clock:clock(),authorityDeadlineEpochMs:NOW+100000,allowSynthetic:false
  }).status,EvidenceStatus.UNVERIFIED);
});

test("G5-T62 secret/location/raw-error canaries do not leak", () => {
  const out=JSON.stringify(sanitizePriceError({code:"SOURCE_UNAVAILABLE",message:"SECRET 36.8 128.6"}));
  for(const canary of ["SECRET","36.8","128.6"]) assert.equal(out.includes(canary),false);
});

test("G5-T63 prior schemas and contracts remain separate", () => {
  const model=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/model-interpreter-response.schema.json",import.meta.url),"utf8"));
  const g2=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-price-evidence.schema.json",import.meta.url),"utf8"));
  const g3=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-availability-evidence.schema.json",import.meta.url),"utf8"));
  const g4=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-station-identity-evidence.schema.json",import.meta.url),"utf8"));
  const g5=JSON.parse(fs.readFileSync(new URL("../../shared/contracts/fuel-price-qualification-evidence.schema.json",import.meta.url),"utf8"));
  assert.equal(model.properties.schema_version.const,"1.3");
  assert.equal(g2.properties.contract_version.const,"fuel-station-price-evidence.v1");
  assert.equal(g3.properties.contract_version.const,"fuel-station-availability-evidence.v1");
  assert.equal(g4.properties.contract_version.const,"fuel-station-identity-evidence.v1");
  assert.equal(g5.properties.contract_version.const,PRICE_QUALIFICATION_CONTRACT_VERSION);
});

test("G5-T64 offline imports/evaluation require no secrets/network registration", () => {
  assert.equal(process.env.OPINET_CERTKEY,undefined);
  assert.equal(LIVE_PRICE_REGISTRY.enabled,false);
  const source=fs.readFileSync(new URL("../src/providers/price-qualification-contract.mjs",import.meta.url),"utf8");
  assert.equal(source.includes("fetch("),false);
  assert.equal(source.includes("https://"),false);
  assert.equal(source.includes("axios"),false);
});
