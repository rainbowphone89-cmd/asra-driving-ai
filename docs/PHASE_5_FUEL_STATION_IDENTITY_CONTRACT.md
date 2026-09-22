# PHASE 5 — FUEL-G4 Station Identity / Coordinate / Entrance Binding Contract v1

## D-077 — physical v0.5.17 KNSDK entrance route-target preservation PASS (bounded), 2026-09-22

Physical v0.5.17 route-plan-only probe completed successfully.

Observed:
- mode = `FUEL_ENTRANCE_ROUTE_TARGET`;
- exact Fuel-around sample match;
- POI center KATEC `314873,544012`;
- provider guide name `입구`;
- entrance/goal KATEC `314863,544022`;
- goal poiId `16471499`;
- synthetic fixed start KATEC `314217,544415`;
- KNTrip goal KATEC `314863,544022`;
- KNTrip goal poiId `16471499`;
- `target_preserved=true`;
- route status SUCCESS;
- route count = 1;
- route distance = 1,045 m;
- route duration = 291 s;
- destination_on_left = false;
- has_other_side_route = true;
- `guidance_started=false`;
- `execution=OFF`.

### Bounded decision

For the single bounded sample, the provider-declared Fuel entrance KNPOI survives KNTrip creation and route calculation without silent replacement:
- entrance coordinate preserved exactly;
- poiId preserved exactly;
- route computation succeeds;
- guidance was never started.

Therefore:
- **sample G4 route-target preservation = CLOSED PASS (bounded)**;
- **sample route-plan connectivity to the provider entrance = CLOSED PASS (bounded)**.

Official KNRoute semantics define `isDestinationOnLeftSide=false` as destination on the route's right side and `hasTheOtherSideRoute=true` as an opposite-side route existing. This directional signal is retained as evidence; it is not converted into legal ingress/egress authority.

Global G4-ENTRY and G4-ROUTE remain OPEN because legal/restriction/directional access, broader coverage and active-guidance mutation are not yet qualified.

Next serial evidence target moves to G6: preserve an original final destination while inserting this exact entrance KNPOI as a via in a route-plan-only O→S→D trip.

## D-076 — verified local-key v0.5.17 no-guidance route-target APK ready, 2026-09-22

User pulled current main and built v0.5.17 through the credential-safe local Windows builder.

Observed local build:
- BUILD PASS;
- SIGNATURE PASS;
- APK Signature Scheme v2=true;
- APK Signature Scheme v3=true;
- one signer;
- output `ASRA-kakao-debug-v0.5.17.apk`;
- output size **71,246,086 bytes**;
- Kakao key values not printed;
- `MODEL_INTERPRETER_CONFIGURED=True`.

Independent verification of the supplied APK:
- size: **71,246,086 bytes**;
- SHA-256: `3cbfc62fd14e07e163582e40bc6089d4de4e285e00ec39f2f68957c4b6c38089`;
- package: `com.rainbowphone89.asra`;
- versionName: `0.5.17`;
- versionCode: `46`;
- compileSdkVersion: 36;
- AndroidManifest.xml SHA-256: `c6b5262541208059f1ee3d512957cda07c86278db078076951b06bea3991e161`;
- classes.dex SHA-256: `366c7823a51cdb8b186b72b9849676f88bf360247ff6d8fa28edc62563505237`;
- route-target probe markers `target_preserved=`, `route_count=`, `destination_on_left=`, `has_other_side_route=`, and `guidance_started=false` are present in the DEX set.

APK Signing Block v2 signer:
- subject/issuer: `C=US,O=Android,CN=Android Debug`;
- certificate SHA-256: `f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239`;
- certificate SHA-1: `d62f98aa9bf2dd3721a8c61b65200454df010505`;
- public-key SHA-256: `9313ebdae7d568eac4887aa551613d83fe8d4faa9ab0bb5073bb1ca55a876f70`;
- serial: 1.

The signer certificate matches the verified credentialed local-key APK lineage, so v0.5.17 is eligible for in-place update installation.

Supplied idsig:
- size: **570,755 bytes**;
- SHA-256: `9c91741f142e711d57f228cccd3bfdc79be6845b435144c766eb16269bd40fad`.

This is now the authoritative credentialed physical-test artifact for the no-guidance route-target preservation probe.

No v0.5.17 physical route result has yet been observed. G4-ENTRY global / G4-ROUTE global remain OPEN and Fuel execution remains OFF.

## D-074 — physical KNSDK Fuel-specific around search returns explicit entrance guide point, 2026-09-22

Physical v0.5.16 `reqPoiSearchAround` probe completed successfully on the credentialed Android test device.

Probe mode:
- `AROUND_DIESEL_OILST`
- category = OilSt (10)
- fuel = Diesel
- fixed non-user sample KATEC area
- execution OFF

### Physical result

Observed provider result:
- class = `com.kakaomobility.knsdk.api.objects.KNPoiSearchAroundResult`
- `status=SUCCESS`
- `around_status=EXACT_MATCH`
- current returned item count = 30
- `around_end=false`
- exact sample match count = 1
- name = `서광주유소`
- lot address = `서울 강남구 역삼동 834-47`
- road address = `서울 강남구 역삼로 142`
- `around_poi_id=16471499`
- facility/POI KATEC = `314873,544012`
- guide count = 1
- guide 0 name = `입구`
- guide 0 KATEC = `314863,544022`
- guide 0 RPFlag = empty
- converted KNPOI KATEC = `314863,544022`
- converted KNPOI poiId = `16471499`
- converted KNPOI RPFlag = empty
- converted KNPOI link filter = `KNPOILinkFilterType_None`
- `execution=OFF`

### Critical evidence

The Fuel-specific KNSDK result distinguishes:
1. **facility POI point** = `314873,544012`
2. **provider-declared entrance guide point** = `314863,544022`

The matched item's own `toKNPOI()` output uses the entrance guide point, not the facility centroid:
`KNPOI.pos == guide_0_katec == 314863,544022`.

This is materially stronger than:
- generic Local POI coordinates;
- generic REST route snapping;
- REST point-correction, which returned no entrance correction for this sample;
- generic KNSDK keyword search, which had no guide/arrival metadata.

### Bounded G4 entrance decision

For the **single bounded sample station**, KNSDK has now provided explicit provider-native entrance evidence:
- exact facility subject preserved;
- fuel-specific station search;
- unique exact facility match;
- guide name explicitly `입구`;
- dedicated entrance coordinate distinct from facility centroid;
- converted KNPOI automatically targets that entrance coordinate;
- same provider-native poiId is preserved.

Therefore:

- **Sample G4-ENTRY = CLOSED PASS (bounded sample only).**
- **Sample SDK-native entrance target binding = CLOSED PASS.**

This does **not** prove:
- universal entrance availability for all stations;
- ingress vs egress legality/direction;
- one-way carriageway suitability;
- temporary barriers/restrictions;
- pump-lane accessibility;
- production error tolerance;
- final KNSDK route mutation/preservation.

`rpFlag` being empty is not treated as a failure because the provider supplies an explicit named entrance guide and the converted KNPOI position is already bound to that guide coordinate. RPFlag remains unset and must not be synthesized.

Global G4-ENTRY and G4-ROUTE remain OPEN until broader policy/coverage and route-target execution behavior are qualified.

## D-075 — v0.5.17 no-guidance KNSDK route-target preservation probe CI PASS, 2026-09-22

D-074 physically established a provider-declared Fuel entrance guide for the bounded sample:
- POI center KATEC `314873,544012`;
- one guide named `입구`;
- entrance-guide KATEC `314863,544022`;
- converted KNPOI uses the entrance coordinate and poiId `16471499`.

Android v0.5.17 / versionCode 46 now performs a **route-plan-only** verification:
1. repeat Diesel OilSt `reqPoiSearchAround`;
2. exact-match the bounded sample;
3. preserve the returned KNSDK-native entrance KNPOI;
4. create a KNTrip from a fixed non-user Seoul synthetic start point;
5. verify `KNTrip.goal` still carries the exact entrance coordinate and poiId;
6. call `routeWithPriority(Recommand, avoid=0)`;
7. report route count/distance/duration plus destination-side indicators;
8. never call `initWithGuidance`, `startWithTrip`, `guideNewDestinations`, or another guidance-start API.

The probe explicitly emits:
- target/guide/goal KATEC and poiId;
- `trip_goal_katec`;
- `trip_goal_poi_id`;
- `target_preserved`;
- route success/count/distance/duration;
- `destination_on_left`;
- `has_other_side_route`;
- `guidance_started=false`;
- `execution=OFF`.

This is designed to qualify KNSDK target preservation without beginning navigation.

Official KNSDK documentation confirms `KNTrip` retains `start/goal/vias` and provides asynchronous `routeWithPriority`; guidance start is a separate API surface.

GitHub Actions run `35682120136`: SUCCESS.
- backend 479 PASS / 0 FAIL;
- Android unit/compile PASS;
- debug APK build PASS;
- artifact upload PASS.

CI artifact:
- `ASRA-debug-v0.5.17`;
- artifact id `10674693728`;
- archive SHA-256 `7973ebf28f423ec8bc69689c960ece83567d1d94208b7044160408a1af2f7f04`.

Credentialed physical target-preservation output remains pending.

Global G4-ENTRY remains OPEN for legal/directional/restriction authority.
Global G4-ROUTE remains OPEN pending this physical route-plan result and later legal connectivity evidence.
Fuel execution remains OFF.

## D-074 — physical KNSDK Fuel around-search yields provider-declared entrance guide, 2026-09-22

Credentialed physical v0.5.16 `reqPoiSearchAround` probe completed for:
- category = OilSt (10);
- fuel = Diesel;
- fixed bounded sample area;
- execution OFF.

Observed:
- `status=SUCCESS`;
- result class `KNPoiSearchAroundResult`;
- exact sample match count = 1;
- name `서광주유소`;
- lot address `서울 강남구 역삼동 834-47`;
- road address `서울 강남구 역삼로 142`;
- around POI ID = **16471499**;
- POI KATEC = **314873,544012**;
- guide count = **1**;
- guide 0 name = **입구**;
- guide 0 KATEC = **314863,544022**;
- guide 0 RPFlag = blank/unset;
- converted KNPOI KATEC = **314863,544022**;
- converted KNPOI poiId = **16471499**;
- converted KNPOI rpFlag = blank/unset;
- converted KNPOI link filter = None;
- execution OFF.

### Bounded sample findings

1. **Local↔KNSDK ID equivalence is empirically proven for this sample only.**
   Kakao Local place ID `16471499` and KNSDK Fuel-around POI ID `16471499` match for the exact same facility. Do not generalize this to all POIs without separate evidence.

2. **Provider-declared entrance-coordinate evidence = PASS for the bounded sample.**
   KNSDK's Fuel-specific POI record contains a guide explicitly named `입구` with its own coordinate.

3. **KNSDK target conversion preserves the entrance guide coordinate.**
   The source POI center is `314873,544012`, while the produced KNPOI is `314863,544022`, exactly matching the provider-declared entrance guide rather than the POI center.

4. The POI-center→entrance displacement is about **14.1 m** in the KATEC plane. This is strongly consistent with D-056's independent Kakao road-route terminal observation of about 14.6 m from the POI centroid and zero spread across four approach origins.

### Gate consequence

This is materially stronger than generic POI geometry and satisfies a **bounded sample provider-declared entrance-coordinate evidence PASS**.

However, the frozen global G4-ENTRY gate remains OPEN because it additionally requires authoritative vehicle-ingress/egress direction, directed carriageway, legal/restricted-access and effective restriction evidence. A provider label `입구` is not by itself road-authority/legal-access certification.

Global G4-ROUTE also remains OPEN until KNSDK route computation is shown to preserve this exact KNPOI target and terminal approach without silently replacing the entrance.

Next evidence task: route-plan-only KNSDK probe using the exact Fuel-around KNPOI, with no guidance start.

## D-073 — verified local-key v0.5.16 Fuel around-search APK ready, 2026-09-22

User pulled current main and built v0.5.16 through the credential-safe local Windows builder.

Observed local build:
- BUILD PASS;
- SIGNATURE PASS;
- APK Signature Scheme v2=true;
- APK Signature Scheme v3=true;
- one signer;
- output `ASRA-kakao-debug-v0.5.16.apk`;
- output size **71,246,086 bytes**;
- Kakao key values not printed;
- `MODEL_INTERPRETER_CONFIGURED=True`.

Independent verification of the supplied APK:
- size: **71,246,086 bytes**;
- SHA-256: `8438ecad7906e0171fefeb6a24406feeba79488d3c001b6f31c2a8bd33539085`;
- package: `com.rainbowphone89.asra`;
- versionName: `0.5.16`;
- versionCode: `45`;
- compileSdkVersion: 36;
- AndroidManifest.xml SHA-256: `31f0eb0babb160b14f8c835911c1e2841a5a287c826db8258d0fdd786a078c3a`;
- classes.dex SHA-256: `366c7823a51cdb8b186b72b9849676f88bf360247ff6d8fa28edc62563505237`;
- Fuel-around markers `AROUND_DIESEL_OILST`, `around_poi_id=`, `knpoi_poi_id=`, `knpoi_rp_flag=` are present in `classes3.dex`.

APK Signing Block v2 signer:
- subject/issuer: `C=US,O=Android,CN=Android Debug`;
- certificate SHA-256: `f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239`;
- certificate SHA-1: `d62f98aa9bf2dd3721a8c61b65200454df010505`;
- public-key SHA-256: `9313ebdae7d568eac4887aa551613d83fe8d4faa9ab0bb5073bb1ca55a876f70`;
- serial: 1.

The signer certificate matches the verified credentialed local-key APK lineage, so v0.5.16 is eligible for in-place update installation.

Supplied idsig:
- size: **570,755 bytes**;
- SHA-256: `53b0c75c2de3a7c726c4419ced9a6b2e9cfe263c2cb10ccf2bcd32aa77ff9d6f`.

This is now the authoritative credentialed physical-test artifact for the Fuel-specific KNSDK around-search evidence step.

No v0.5.16 physical `reqPoiSearchAround` output has yet been observed. G4-ENTRY/global G4-ROUTE remain OPEN and Fuel execution remains OFF.

## D-072 — v0.5.16 KNSDK diesel OilSt around-search probe CI PASS, 2026-09-22

D-071 established that generic KNSDK keyword search provides exact facility identity but no usable arrival metadata for the bounded sample:
- `poiId=null`;
- `rpFlag=*` (official default / no RPFlag code set);
- linkFilter=None;
- linkId=-1.

The bounded evidence path therefore moved to KNSDK's Fuel-specific nearby POI API.

### v0.5.16 implementation

Android v0.5.16 / versionCode 45 uses:
- KNSDK `reqPoiSearchAround`;
- category code `10` (OilSt);
- fuel `KNCarFuel_Diesel`;
- fixed non-user sample KATEC center around the already qualified sample facility;
- bounded 3 km half-span MBR.

The probe reports only the exact matched bounded facility and:
- around total/count/end/extends index;
- exact facility name/lot/road;
- around POI ID;
- around KATEC;
- guide count;
- each bounded guide's name/KATEC/RPFlag;
- converted KNPOI KATEC/poiId/rpFlag/linkFilterType;
- execution OFF.

No route/trip is created and no guidance mutation occurs.

### SDK documentation/runtime note

Public KNSDK documentation currently describes the `reqPoiSearchAround` search point as `FloatPoint`.

Inspection of the bundled KNSDK 1.12.8-hotfix02 binary in the verified local APK shows the actual compiled runtime signature uses:
`DoublePoint` for the search point and `MBR` for bounds.

v0.5.16 is implemented against the compiled SDK signature that CI successfully validated.

The bundled SDK result model also exposes:
- `KNPoiSearchAroundResult.getPoiList/getTotalCnt/getEnd/getExtendsIdx`;
- `KNPoiAroundData.getName/getAddr/getRnaddr/getPoiId/getX/getY/getGuideList/toKNPOI`;
- guide `getName/getX/getY/getRpFlag`.

GitHub Actions run `35679202906`: SUCCESS.
- backend 479 PASS / 0 FAIL;
- Android unit/compile PASS;
- debug APK build PASS;
- artifact upload PASS.

CI artifact:
- `ASRA-debug-v0.5.16`;
- artifact id `10674875253`;
- archive SHA-256 `b3452a8619402092dcf74bc13919f34181934645fcf0b2d4d6e73695c49f318c`.

Credentialed physical output remains pending.

G4-ENTRY/global G4-ROUTE remain OPEN and Fuel execution remains OFF.

## D-071 — physical v0.5.15 confirms generic reqSearch has no POI ID or explicit RPFlag, 2026-09-22

Physical v0.5.15 result for the exact bounded sample:

- `status=SUCCESS`
- `bridge_status=EXACT_MATCH`
- search total = 20
- page count = 10
- `is_end=false`
- exact match count = 1
- name = `서광주유소`
- lot address = `서울 강남구 역삼동 834-47`
- road address = `서울 강남구 역삼로 142`
- search KATEC = `314873,544012`
- KNPOI KATEC = `314873,544012`
- `poi_id=null`
- `rp_flag=*`
- destination type = `KNPOIDestinationType_Destination`
- link filter = `KNPOILinkFilterType_None`
- link id = `-1`
- guide-point probe unavailable
- `execution=OFF`

### Official RPFlag interpretation

Current Kakao Mobility routing documentation defines `*` as the RPFlag default used when no RPFlag code is configured; unit attributes remain unset (`-1`).

Therefore `rp_flag=*` is **not** an entrance/arrival-link witness.

`poi_id=null` also means this generic reqSearch result cannot be used as the ID input to `reqPoiDetail(idList)`.

### Next provider-native Fuel path

KNSDK exposes `reqPoiSearchAround`, specifically designed for nearby category POIs and parameterized by vehicle fuel. Current public docs identify:
- Oil station category = 10;
- diesel fuel enum = `KNCarFuel_Diesel`.

Inspection of the bundled KNSDK 1.12.8-hotfix02 binary in the verified physical APK additionally shows:
- runtime `reqPoiSearchAround` result type = `KNPoiSearchAroundResult`;
- result exposes `getPoiList/getTotalCnt/getEnd/getExtendsIdx`;
- POI item type `KNPoiAroundData` exposes:
  `getName/getAddr/getRnaddr/getPoiId/getX/getY/getGuideList/getOilPrice/toKNPOI`;
- guide type exposes `getName/getX/getY/getRpFlag`.

This is materially better aligned with Fuel entrance evidence than generic keyword search.

Next task: bounded fixed-coordinate diesel OilSt `reqPoiSearchAround` probe for the same sample area, execution OFF.

G4-ENTRY/global G4-ROUTE remain OPEN.

## D-070 — verified local-key v0.5.15 KNPOI-property APK ready, 2026-09-22

User pulled current main and built v0.5.15 through the credential-safe local Windows builder.

Observed local build:
- BUILD PASS;
- SIGNATURE PASS;
- APK Signature Scheme v2=true;
- APK Signature Scheme v3=true;
- one signer;
- output `ASRA-kakao-debug-v0.5.15.apk`;
- output size **71,246,086 bytes**;
- Kakao key values not printed;
- `MODEL_INTERPRETER_CONFIGURED=True`.

Independent verification of the supplied APK:
- size: **71,246,086 bytes**;
- SHA-256: `de431ab68b23ec0e2e105efb3bc9e22fae22bc543c03be5391c5a350e7143100`;
- package: `com.rainbowphone89.asra`;
- versionName: `0.5.15`;
- versionCode: `44`;
- compileSdkVersion: 36;
- AndroidManifest.xml SHA-256: `4ba5ab6aab84b117920120baba6d81ee46954e1a7145c8a3de73672d3514424c`;
- classes.dex SHA-256: `366c7823a51cdb8b186b72b9849676f88bf360247ff6d8fa28edc62563505237`;
- v0.5.15 markers `poi_id=`, `rp_flag=`, `bridge_status=EXACT_MATCH`, and `link_filter_type=` are present in `classes3.dex`.

APK Signing Block v2 signer:
- subject/issuer: `C=US,O=Android,CN=Android Debug`;
- certificate SHA-256: `f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239`;
- certificate SHA-1: `d62f98aa9bf2dd3721a8c61b65200454df010505`;
- serial: 1.

The signer certificate matches the previously verified credentialed local-key APK lineage, so v0.5.15 is eligible for in-place update installation.

Supplied idsig:
- size: **570,755 bytes**;
- SHA-256: `b3f7f062866a4e008cf363c5fbe2d62c1a7065369562abaa76a352943599c776`.

This is now the authoritative credentialed physical-test artifact for reading official KNPOI `pos/poiId/rpFlag/linkFilterType` values.

No v0.5.15 physical output has yet been observed. G4-ENTRY/global G4-ROUTE remain OPEN and Fuel execution remains OFF.

## D-069 — v0.5.15 official KNPOI property probe CI PASS, 2026-09-22

D-068 established a unique physical KNSDK facility match but no usable arrival-link witness through the previously inspected generic fields.

Current official KNSDK reference identifies `KNPOI` first-class properties:
- `pos: IntPoint`;
- `poiId: String?`;
- `rpFlag: String?`;
- `linkFilterType: KNPOILinkFilterType`.

Official RPFlag documentation defines RPFlag as route-planning arrival-link behavior for a destination.

Android v0.5.15 / versionCode 44 changes the exact-match probe to read these official properties directly from the matched KNSearchPOI's own converted KNPOI:
- `knpoi_katec` from `KNPOI.pos`;
- `poi_id` from `KNPOI.poiId`;
- `rp_flag` from `KNPOI.rpFlag`;
- `link_filter_type` from `KNPOI.linkFilterType`.

The previous reflected destination/link-ID lines remain only as secondary diagnostics. No RPFlag is synthesized or mutated.

GitHub Actions run `35677573188`: SUCCESS.
- backend 479 PASS / 0 FAIL;
- Android unit/compile PASS;
- debug APK build PASS;
- artifact upload PASS.

CI artifact:
- `ASRA-debug-v0.5.15`;
- artifact id `10673532558`;
- archive SHA-256 `9b7437cb99dd9cb27c15570a7c232aac1fa2cb9a049766e2087d60fd65d4093e`.

As with prior versions, the CI artifact is compile/regression evidence only. Credentialed physical testing must use the local-key builder, now outputting `ASRA-kakao-debug-v0.5.15.apk`.

G4-ENTRY/global G4-ROUTE remain OPEN pending the physical `poi_id/rp_flag/pos` values.

## D-068 — physical v0.5.14 exact bridge PASS, but no usable arrival-link metadata observed, 2026-09-22

Physical v0.5.14 concise probe result:

- `status=SUCCESS`
- `bridge_status=EXACT_MATCH`
- search total = 20
- page count = 10
- `is_end=false`
- exact match count = 1
- name = `서광주유소`
- lot address = `서울 강남구 역삼동 834-47`
- road address = `서울 강남구 역삼로 142`
- search KATEC = `314873,544012`
- guide-point count probe = `-1`
- reflected KNPOI KATEC probe = `null,null`
- destination type = `KNPOIDestinationType_Destination`
- link filter type = `KNPOILinkFilterType_None`
- link id = `-1`
- `execution=OFF`

### Bounded interpretation

Facility identity remains a strong bounded PASS. The KNSDK-native result is unique and exactly matches the already qualified facility subject.

However, the observed converted KNPOI does **not** carry a usable arrival-link witness through the currently inspected fields:
- link id is the sentinel `-1`;
- link filter is `None`;
- no guide-point collection was obtained.

Do not interpret the exact facility match as G4-ENTRY or route authorization.

The `knpoi_katec=null,null` line is treated as an instrumentation limitation, not proof that KNPOI has no position. Current official KNPOI reference exposes `pos`, `poiId`, `rpFlag` and `linkFilterType` as first-class properties. `rpFlag` is the route option used to describe arrival-link behavior.

### Next evidence task

Read the exact matched KNPOI's official properties directly:
- `pos`;
- `poiId`;
- `rpFlag`;
- `linkFilterType`.

Do not infer or synthesize RPFlag. If a real `poiId` is present, it may become the input for official `KNSDK.reqPoiDetail(idList)` in the subsequent step.

G4-ENTRY and global G4-ROUTE remain OPEN; execution remains OFF.

## D-067 — verified local-key v0.5.14 concise target-bridge APK ready, 2026-09-22

User pulled the D-066 handoff and built v0.5.14 through the credential-safe local builder.

Observed local build:
- BUILD PASS;
- SIGNATURE PASS;
- APK Signature Scheme v2=true;
- APK Signature Scheme v3=true;
- one signer;
- output `ASRA-kakao-debug-v0.5.14.apk`;
- output size **71,246,086 bytes**;
- Kakao key values not printed;
- `MODEL_INTERPRETER_CONFIGURED=True`.

Independent verification of the supplied APK:
- size: **71,246,086 bytes**;
- SHA-256: `8ed971f75ad24f72ec65e462e7edaa63b4f9a1df70f7a92fce347ec0bd1959d4`;
- package: `com.rainbowphone89.asra`;
- versionName: `0.5.14`;
- versionCode: `43`;
- minSdk: 26;
- targetSdk: 36;
- compileSdk: 36;
- APK signer certificate SHA-256: `f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239`;
- signer subject/issuer: `C=US,O=Android,CN=Android Debug`;
- signer serial: 1.

The signer certificate matches the previously verified credentialed local-key v0.5.12/v0.5.13 APK lineage, so v0.5.14 is eligible for in-place update installation.

The supplied APK contains the concise D-066 diagnostic markers including:
- `bridge_status=EXACT_MATCH`;
- `link_filter_type=`;
- `link_id=`.

Supplied idsig:
- size: **570,755 bytes**;
- SHA-256: `d9b039b3b8d1841d5f79819dbc30711469451993f5b0edd37ea09f9444cf01f2`.

This is now the authoritative credentialed physical-test artifact for the concise KNSDK target-bridge probe.

No v0.5.14 physical output has yet been observed. G4-ENTRY/global G4-ROUTE remain OPEN and Fuel execution remains OFF.

## D-066 — concise exact-match KNSDK target-bridge probe implemented in v0.5.14, 2026-09-22

D-065 established that the physical KNSDK search returns the exact bounded sample facility and that the matched KNSearchPOI can be converted to a KNPOI carrying KNSDK destination/link metadata.

To avoid another long structural dump, Android v0.5.14 / versionCode 43 replaces the user-visible 140-line structure output with a concise exact-match bridge summary.

The probe now:
- reads KNSearchResult place result;
- reports total count / current page count / isEnd;
- selects only candidates whose name + lot address + road address exactly match the bounded sample:
  - `서광주유소`
  - `서울 강남구 역삼동 834-47`
  - `서울 강남구 역삼로 142`;
- reports exact-match count;
- reports KNSearchPOI KATEC position and guide-point count;
- converts the exact matched KNSearchPOI to its own SDK-native KNPOI;
- reports KNPOI KATEC, destination type, link filter type and a bounded link-id object summary;
- never constructs a trip or starts/mutates navigation;
- keeps `execution=OFF`.

This directly tests whether the SDK-native target contains stable route-link metadata while preserving the exact facility subject.

GitHub Actions run `35676333892`: SUCCESS.
- backend: 479 PASS / 0 FAIL;
- Android unit/compile: PASS;
- debug APK build: PASS;
- artifact upload: PASS.

CI artifact:
- `ASRA-debug-v0.5.14`;
- artifact id `10673600331`;
- archive SHA-256 `d49e1dda92c337b57d52c54aeefb079affe8007d705397c9e06b4f0bb8306f24`.

As before, the CI artifact is compile/regression evidence only; credentialed physical testing must use the local-key builder, now outputting `ASRA-kakao-debug-v0.5.14.apk`.

G4-ENTRY/global G4-ROUTE remain OPEN until the concise physical target metadata is observed and route-target behavior is separately qualified.

## D-065 — physical KNSearchResult structure proves an SDK-native facility→KNPOI bridge, 2026-09-22

All 39 physical v0.5.13 screenshots were reviewed in sequence.

### Root result structure

The physical KNSDK `reqSearch("서광주유소")` response is:

- class `com.kakaomobility.knsdk.api.objects.KNSearchResult`;
- fields: `a:KNSearchResultObject, b:KNSearchResultObject`;
- methods include `getAddressResult():KNSearchResultObject` and `getPlaceResult():KNSearchResultObject`.

The place result object observed:
- class `KNSearchResultObject`;
- fields `a:boolean, b:int, c:ArrayList`;
- methods `getPoiList():List, getTotalCnt():int, isEnd():boolean`;
- observed `isEnd=false`;
- observed total count `20`;
- first-page collection count `10`.

### KNSearchPOI structure

Each place item is `com.kakaomobility.knsdk.common.objects.KNSearchPOI`.

Observed fields:
- `a:String`;
- `b:IntPoint`;
- `c:String`;
- `d:String`;
- `e:List`.

Observed methods:
- `getAddress():String`;
- `getGuidePoints():List`;
- `getName():String`;
- `getPos():IntPoint`;
- `getRnAddress():String`;
- internal/public-release `toKNPoi...():KNPOI`.

### Exact bounded sample candidate

The first place candidate observed on-device is the already-bound sample facility:

- name: `서광주유소`;
- lot address: `서울 강남구 역삼동 834-47`;
- road address: `서울 강남구 역삼로 142`.

These exactly match the previously qualified Kakao Local sample and are compatible with Opinet `A0010207 / SK서광주유소` under D-055's brand-field rule.

Therefore a **bounded KNSDK-native facility candidate identity PASS** is established for the sample. This removes the need to assume that Kakao Local `place.id=16471499` equals any KNSDK internal POI identifier.

### SDK-native route-target object

For the sample KNSearchPOI, the physical structure probe confirms `toKNPoi...()` returns:
`com.kakaomobility.knsdk.common.objects.KNPOI`.

Observed KNPOI methods include:
- `getAddress():String`;
- `getDestinationType():KNPOIDestinationType`;
- `getIndoorInfo()`;
- `getLinkFilterType():KNPOILinkFilterType`;
- **`getLinkId...()`**;
- `getX():int`;
- `getY():int`;
- zero-point and float-point helpers.

This is the first direct physical evidence that an exact matched KNSDK search candidate can be converted into an SDK-native KNPOI carrying KNSDK route-link metadata.

### Architectural consequence

Do **not** bridge by copying Kakao Local IDs into KNSDK.

For the bounded Fuel path, the safer bridge is now:
1. Opinet candidate + product evidence;
2. cross-provider facility identity via name/address/geometry;
3. KNSDK-native search of that same facility;
4. exact KNSearchPOI match on facility evidence;
5. use that candidate's own `toKNPoi()` output so KNSDK-native destination/link metadata is preserved.

The raw numeric link ID/rp semantics and actual route-target behavior are still not yet qualified. G4-ENTRY/global G4-ROUTE remain OPEN and execution remains OFF.

## D-064 — verified local-key v0.5.13 physical APK ready, 2026-09-22

User pulled current main and built v0.5.13 through the credential-safe local Windows builder.

Observed build:
- BUILD PASS;
- SIGNATURE PASS;
- APK Signature Scheme v2 = true;
- APK Signature Scheme v3 = true;
- one signer;
- output `ASRA-kakao-debug-v0.5.13.apk`;
- output size **71,246,086 bytes**;
- Kakao key values were not printed;
- `MODEL_INTERPRETER_CONFIGURED=True`.

The user supplied the generated APK and idsig. Independent artifact verification:

### APK
- size: **71,246,086 bytes**
- SHA-256: `4b664b4ac3c46e365f2ead581b7856ef796c80678923105f3ecf3f5fbb73442f`
- package: `com.rainbowphone89.asra`
- versionName: `0.5.13`
- versionCode: `42`
- compileSdkVersion: `36`
- ZIP entries: 4,631
- AndroidManifest.xml SHA-256: `564d002b4f2f891bf82ca640510a1f20b0153b2b9e985188c0eb3f2b909062cb`
- classes.dex SHA-256: `366c7823a51cdb8b186b72b9849676f88bf360247ff6d8fa28edc62563505237`
- resources.arsc SHA-256: `d71db75b39c8798cea53cdf54825745678abcd215d5f1b83f281e91d0dce0b9c`
- v0.5.13 structural-probe marker `structural_probe=NONE` is present in `classes3.dex`;
- obsolete v0.5.12 marker `public_probe_fields=NONE` is absent.

### Signing identity
APK Signing Block v2 signer certificate:
- subject/issuer: `C=US,O=Android,CN=Android Debug`
- certificate SHA-256: `f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239`
- serial: 1.

The v0.5.13 signer certificate hash is identical to the previously verified credentialed v0.5.12 local-key APK. Therefore the physical device should be able to update v0.5.12→v0.5.13 in place under the same debug signing identity.

### idsig
- size: **570,755 bytes**
- SHA-256: `d82d871b016a0ce2bb5cd9822cc1d02e3ab847f8235bc6749ca3317413e04e54`

This APK is now the authoritative credentialed physical-test artifact for D-063's KNSearchResult structure probe.

No physical v0.5.13 KNSearchResult structure output has yet been observed. G4-ENTRY/G4-ROUTE remain OPEN and Fuel execution remains OFF.

## D-063 — v0.5.13 bounded KNSearchResult structural probe CI PASS, 2026-09-22

D-062 physically proved credentialed KNSDK-native `reqSearch("서광주유소")` succeeds and returns `com.kakaomobility.knsdk.api.objects.KNSearchResult`, while the v0.5.12 allow-listed getter probe failed to expose internal result members.

Android v0.5.13 / versionCode 42 replaces that narrow getter-only reflection with a bounded structural probe that:
- records class name;
- records declared/public field names and types;
- records zero-argument method names and return types;
- recursively enters only KNSDK result objects, arrays and iterable collections;
- emits only bounded primitive/string/enum values from those objects;
- caps line count and string length;
- never emits a raw object dump;
- never constructs a trip or mutates guidance;
- keeps `execution=OFF`.

GitHub Actions run `35674255589` completed SUCCESS:
- backend: **479 PASS / 0 FAIL**;
- Android unit/compile: PASS;
- debug APK build: PASS;
- artifact upload: PASS.

CI artifact:
- name `ASRA-debug-v0.5.13`;
- artifact id `10672486647`;
- archive SHA-256 `b518ae8b25f7eb796c7315bf7cd4b02477c1fb4df7b0f0c450f5f57e222efe80`.

As with v0.5.12, the CI artifact does not carry the user's Kakao credentials and is not the physical-test artifact. The local-key builder now outputs `ASRA-kakao-debug-v0.5.13.apk`.

Next physical evidence goal: reveal the actual KNSearchResult member/container structure and, if present, SDK-native poiId/rpFlag/name/address/KATEC values without navigation execution.

## D-062 — credentialed KNSDK-native search PHYSICAL PASS; result-structure extraction incomplete, 2026-09-22

The locally credentialed v0.5.12 APK was installed and KNSDK initialized successfully on the physical Android device.

Observed before probe:
- Kakao map rendered;
- status: `KAKAO 지도 준비됨 · 길안내 미시작`.

After one stationary tap of `G4 · KNSDK POI 진단`:
- status: `G4 · KNSDK POI 검색 응답 확보`;
- diagnostic `G4_KNSDK_POI_PROBE`;
- `status=SUCCESS`;
- query: `서광주유소`;
- fixed sample KATEC point: `314872,544012`;
- returned class: `com.kakaomobility.knsdk.api.objects.KNSearchResult`;
- `execution=OFF`.

This is the first **physical KNSDK-native reqSearch PASS** for the G4 sample evidence path.

The current allow-listed getter reflection produced `public_probe_fields=NONE`. That means the search result object structure was not extracted by the v0.5.12 probe; it does **not** mean the KNSDK result itself was empty.

### Next diagnostic rule

Do not widen into raw object dumps.

The next probe will:
- print the KNSearchResult class structure (declared/public field names and zero-arg method names/types);
- recursively inspect only bounded KNSDK result objects/collections;
- emit primitive/string/enum values only from those bounded result objects;
- cap count/string length;
- keep `execution=OFF`.

Purpose: discover the SDK's actual result container/member names so poiId/rpFlag/name/address/KATEC evidence can be extracted without guessing.

G4-ENTRY and global G4-ROUTE remain OPEN. Local REST place ID↔KNSDK poiId remains UNPROVEN.

## D-061 — local-key v0.5.12 physical APK build PASS; credentialed KNSDK probe artifact ready, 2026-09-22

User pulled current main and executed the repository's credential-safe local build path:
`scripts/build-android-kakao-debug.ps1`.

Observed local build result:
- Android compile/build: PASS;
- APK signature verification: PASS;
- v2 signature: true;
- v3 signature: true;
- one signer;
- output: `%USERPROFILE%\Downloads\ASRA-kakao-debug-v0.5.12.apk`;
- output size: **71,246,086 bytes**;
- Kakao key values were not printed;
- Model Interpreter configuration present: `MODEL_INTERPRETER_CONFIGURED=True`.

The user then supplied the exact generated APK for verification.

Verified supplied local APK:
- size: **71,246,086 bytes**;
- SHA-256: `4bd601c103064232a7d2219ef7fa467a1c7677d8e353473b697af141a69886ae`;
- ZIP entries: 4,631;
- AndroidManifest.xml SHA-256: `22d0ec094cff90ac7e67ba641510093b29e35f268119d1edf686336304595e3d`;
- classes.dex SHA-256: `366c7823a51cdb8b186b72b9849676f88bf360247ff6d8fa28edc62563505237`;
- resources.arsc SHA-256: `d71db75b39c8798cea53cdf54825745678abcd215d5f1b83f281e91d0dce0b9c`.

Supplied idsig:
- size: 570,755 bytes;
- SHA-256: `672caa5bf5aed4979adef7a12d684a0dd391889f6b6bdb4364b5fc8422aed84b`.

This is the **credentialed physical-test artifact**. It is intentionally different from the CI artifact because the local build injects the user's local Kakao/model properties and uses the local Android debug signing identity.

No physical KNSDK `reqSearch` result has been observed yet. G4-ENTRY/G4-ROUTE remain OPEN and Fuel execution remains OFF.

## D-060 — v0.5.12 physical probe blocked by CI artifact missing Kakao Native App Key, 2026-09-22

Physical screenshots of the installed v0.5.12 CI artifact showed:
- device-local WGS84 location available;
- UI probe control present;
- status `G4 · KNSDK 초기화 필요`;
- diagnostic `G4_KNSDK_POI_PROBE / status=BLOCKED_SDK_NOT_READY / execution=OFF`;
- destination/waypoint/route controls remained disabled.

This is an **artifact configuration failure**, not a KNSDK-native POI search result.

Repository inspection explains the state:
- `app/android/app/build.gradle.kts` reads `ASRA_KAKAO_NATIVE_APP_KEY` from Gradle properties with empty-string fallback;
- GitHub Actions `.github/workflows/android-foundation.yml` does not inject Kakao Native/REST keys;
- therefore the CI debug APK is valid for compile/regression evidence but is not a credentialed physical KNSDK artifact.

The existing local build script `scripts/build-android-kakao-debug.ps1` intentionally reads the user's already configured `~/.gradle/gradle.properties`, passes Kakao/model settings only through process environment, builds unsigned debug, and signs with the user's local Android debug keystore. Its output filename has now been updated to `ASRA-kakao-debug-v0.5.12.apk`.

Do not count the screenshot as a failed KNSDK search or G4 evidence failure. The physical search did not execute because SDK initialization never occurred.

Next task: rebuild v0.5.12 locally with the existing Kakao Native key and rerun the same one-button physical probe. Fuel execution remains OFF.

## D-059 — KNSDK-native POI diagnostic implemented in v0.5.12; physical evidence pending, 2026-09-22

After D-058 showed no usable REST `building_entrance` / `parking` correction for the bounded sample station, the next identity/access evidence path was moved to KNSDK-native POI discovery rather than guessing a Local→SDK ID mapping.

### Official SDK basis

KNSDK 1.12.8-hotfix02 exposes:
- `reqSearch` for KNSDK-native place search,
- `reqPoiDetail` for KNSDK-native POI detail,
- `reqPoiSearchAround` for category/fuel-aware nearby POI search,
- `KNPOI.poiId` and `KNPOI.rpFlag` arrival-link surfaces.

The public evidence still does not establish that Kakao Local REST `place.id` equals KNSDK `poiId`. D-058's no-assumption rule remains.

### v0.5.12 diagnostic implementation

Android v0.5.12 / versionCode 41 adds one non-executing button:

`G4 · KNSDK POI 진단`

Behavior:
- requires initialized KNSDK;
- calls KNSDK `reqSearch` for `서광주유소`;
- uses the fixed non-user sample KATEC point near the already-bounded sample facility;
- request type = place-name search;
- prints only a bounded, allow-listed reflection of public result getters related to ID/POI/name/address/x/y/position/rp/flag/items/results;
- never constructs a trip from the result;
- never mutates guidance;
- `execution=OFF`.

This implementation is an evidence probe only. It does not authorize Local→KNSDK ID mapping, entrance binding, route authorization or live Fuel execution.

### CI verification

Initial CI run `35672589889` failed only because Kotlin named arguments were written without the SDK's compiled `a*` prefixes. The compiler confirmed the actual method expects `aKeyword/aPageNo/aPageSize/aRequest/aX/aY`.

After correction, compile/build validation passed, and final v0.5.12 run `35672953026` passed:
- backend Node tests: **479 PASS / 0 FAIL**;
- Android unit/compile: PASS;
- debug APK assemble: PASS;
- artifact upload: PASS.

Artifact:
- name: `ASRA-debug-v0.5.12`
- artifact id: `10670994477`
- GitHub archive SHA-256: `e041ecba3c8efdd4f2a4c4deacc0dff7a16924216b440d530c7f7099dcfd49f2`
- inner APK size: `70,857,007` bytes
- inner APK SHA-256: `7499ba4f7dfc002fc567bb6ac0dbb88aef47cc0bdd45bf7470a0f105286baeb3`

### Current evidence boundary

KNSDK-native POI search physical output is still PENDING. Until the device shows the actual result fields:
- G4-ENTRY remains OPEN;
- global G4-ROUTE remains OPEN;
- Local place ID↔KNSDK POI ID relationship remains UNPROVEN;
- rpFlag applicability remains UNPROVEN;
- Fuel execution remains OFF.

## D-058 — Kakao point-correction negative result; Local place ID must not be assumed to equal KNSDK POI ID, 2026-09-22

The bounded sample facility `KAKAO_LOCAL:16471499` was tested through Kakao Mobility automobile directions from two synthetic origins under three destination modes: no correction, `building_entrance`, and `parking`.

Observed for both origins:
- no-correction mode: `correction_result` absent;
- `building_entrance`: `correction_result=none`;
- `parking`: `correction_result=none`;
- corrected destination shift from the Local POI point: ~0.8 m in every case;
- final road remained `역삼로14길`;
- corrected-target spread across origins: 0 m.

Therefore this facility has **no provider-declared building-entrance or parking correction through the tested Kakao REST route path**. Do not reinterpret `none` as entrance evidence.

### KNSDK arrival-link surface

Current official KNSDK reference shows:
- `KNPOI(name, x, y, address, poiId, rpFlag)`;
- `KNPOI.poiId` = POI identifier;
- `KNPOI.rpFlag` = route option;
- `setRpFlagType(KNPOIRPFlagType)` / `resetRpFlagType(...)`;
- SDK map POI events return a `Long poiId` plus KATEC coordinate.

Current ASRA Android code constructs destination/via `KNPOI` using only name, KATEC coordinates and address. It does **not** pass a POI ID or rpFlag.

However, no official evidence has yet established that a Kakao Local REST `place.id` and a KNSDK map/search `poiId` are the same namespace or are safely interchangeable. Do not set `KNPOI.poiId = Kakao Local place.id` by inference.

### Gate consequence

- sample REST point-correction entrance evidence = negative / unavailable;
- G4-ENTRY remains OPEN;
- G4-ROUTE remains OPEN globally;
- KNSDK POI/rpFlag bridge is a new evidence dependency, not yet implementation authority;
- current Android runtime drops any possible SDK arrival-link identity because it has no qualified KNSDK POI ID/rpFlag source.

Next evidence task: establish or falsify Local-place-ID ↔ KNSDK-POI-ID equivalence using official Kakao documentation or a bounded SDK observation before any runtime plumbing.

## D-057 — Kakao official destination point-correction is the next entrance-evidence path, 2026-09-22

After D-056 terminal convergence, current Kakao Mobility official routing documentation was rechecked.

The automobile directions API now explicitly supports destination/waypoint `point_correction` values:
- `none`: no guide-point correction;
- `building_entrance`: building entrance;
- `parking`: parking-lot entrance.

Official response contracts also expose `correction_result` for corrected destination/waypoint guide points.

### Architectural consequence

This is stronger and more relevant than inferring an entrance from a generic POI centroid or generic route terminal.

For the bounded sample station, the next evidence task is therefore:
1. hold the same confirmed facility subject fixed;
2. route to the same source POI coordinate under three correction modes: none / building_entrance / parking;
3. capture only sanitized destination correction_result, corrected destination coordinates, final guide/road terminal, and distances between corrected targets / prior terminal / POI;
4. repeat from multiple synthetic origins only as needed to determine whether the corrected target is stable.

Interpretation:
- a returned `building_entrance` or `parking` correction_result is provider-declared guide-point correction evidence;
- it is materially stronger G4-ENTRY evidence than generic route snap;
- it still does not prove station-operator legal ingress/egress, pump access, restrictions or KNSDK preservation by itself.

No route authorization follows until the corrected point is bound to this facility and directional/access constraints are separately resolved.

## D-056 — sample Kakao terminal-approach convergence PASS; entrance authority still OPEN, 2026-09-22

A live sanitized Kakao automobile-directions probe was run for the bounded sample facility `OPINET:A0010207 ↔ KAKAO_LOCAL:16471499` using four synthetic non-user origins north/south/east/west of the facility.

All four routes returned `result_code=0` / route success.

Observed terminal behavior:
- final named road: `역삼로14길` for 4/4 origins;
- final guide: `name=목적지`, `type=101`, `guidance=목적지` for 4/4 origins;
- final guide residual to the sample POI target: **14.6 m** for 4/4;
- last road-end residual to the sample POI target: **14.6 m** for 4/4;
- terminal-road variants: 1;
- maximum terminal-point spread across the four origins: **0 m**.

Route totals varied by origin as expected, while the terminal road/guide point converged exactly.

### Bounded decision

This establishes a **sample terminal-approach convergence PASS** for Kakao Routing:
- route requests from materially different approach directions converge to one adjacent named road and one terminal guide point;
- the terminal guide and final road endpoint are internally consistent;
- the route endpoint is distinct from the POI coordinate by 14.6 m, demonstrating that routing is snapping to a road-access point rather than blindly terminating at the POI centroid.

This is useful G4-ROUTE evidence, but it is **not** authoritative entrance proof.

The probe does not establish:
- that the 14.6 m terminal point is the station's legal vehicle entrance,
- ingress vs egress role,
- one-way/carriageway direction compatibility,
- barrier/restriction state,
- pump-access geometry,
- operator/road-authority certification,
- KNSDK target preservation.

Therefore:
- sample TERMINAL_APPROACH = PASS (bounded);
- G4-ROUTE global = OPEN;
- G4-ENTRY = OPEN;
- ENTRANCE_VERIFIED = NO;
- ROUTE_AUTHORIZED = NO;
- Fuel execution remains OFF.

## D-055 — sample Opinet↔Kakao facility identity bounded PASS; entrance remains OPEN, 2026-09-22

A live sanitized identity probe was performed for official sample Opinet station `A0010207`.

Observed Opinet detail:
- UNI_ID: `A0010207`
- name: `SK서광주유소`
- road address: `서울 강남구 역삼로 142`
- lot address: `서울 강남구 역삼동 834-47`

Kakao official address search:
- exactly one result for the road address;
- canonical road address remained `서울 강남구 역삼로 142`.

Kakao fuel-place keyword/category search around the KTM-transformed Opinet point:
- exactly one candidate;
- Kakao place ID `16471499`;
- place name `서광주유소`;
- road address exact match;
- lot address exact match;
- category includes `SK주유소`;
- KTM candidate-point residual: **0.2 m**.

### Name compatibility decision

Literal name equality is false because Opinet includes the brand prefix `SK` in `SK서광주유소` while Kakao exposes the place name as `서광주유소` and independently carries the SK brand in category metadata.

Under the frozen G4 rule requiring **compatible name/branch/brand evidence**, this is not treated as a conflicting-name case:
- base facility name is compatible,
- brand evidence is present and consistent,
- both road and lot addresses are exact,
- geometry strongly corroborates the same premises,
- the Kakao fuel candidate is unique in the bounded search.

Therefore the sample relation:

`OPINET:A0010207 ↔ KAKAO_LOCAL:16471499`

is accepted as a **bounded sample facility-identity PASS**.

This does not establish a universal provider crosswalk, ID lifetime guarantee, production tolerance, or global G4-ID/ADDR/CRS/CONTROL closure.

### Entrance / route boundary

The Kakao place coordinate is still only a place/POI coordinate. The probe did not establish:
- vehicle entrance,
- ingress/egress direction,
- carriageway,
- legal/restricted access,
- pump-access geometry,
- route terminal snap,
- KNSDK route-target preservation.

Therefore:
- sample FACILITY_IDENTITY = PASS (bounded evidence only)
- G4-ENTRY = OPEN
- G4-ROUTE = OPEN
- ROUTE_AUTHORIZED = false
- Fuel execution remains OFF.

## D-054 — KATEC→KTM empirical candidate discrimination PASS; G4-CRS/CONTROL remain OPEN, 2026-09-22

A sanitized local control-point probe was executed against five Opinet-published address+KATEC controls spanning Seoul, Chungju and Gumi. The existing Kakao REST key was loaded locally without exposure.

### Address controls

Kakao official address search returned exactly one result for all five published road addresses, with the returned address string matching the queried road address.

### Coordinate-system discrimination

Each Opinet KATEC pair was submitted to Kakao's official transcoord API under every supported input enum and converted to WGS84. Residual was measured to the Kakao address-search WGS84 point.

Aggregate results:

| Kakao input candidate | Valid controls | Mean residual | Max residual | Disposition |
|---|---:|---:|---:|---|
| KTM | 5/5 | 5.9 m | 7.8 m | **Empirical candidate PASS** |
| WKTM | 5/5 | 363.0 m | 369.3 m | Reject for this profile |
| WTM | 5/5 | 148,956.3 m | 149,971.3 m | Reject |
| TM | 5/5 | 149,213.1 m | 150,226.6 m | Reject |
| CONGNAMUL / WCONGNAMUL | 5/5 | ~226 km | >239 km | Reject |
| UTM / WUTM | 5/5 | ~3,622 km | >3,622 km | Reject |
| WGS84 | 5/5 | ~9,938 km | >13,878 km | Reject |
| BESSEL | invalid/NaN geometry appeared | unusable | unusable | Reject; invalid geometry, never rank NaN as best |

Per-control KTM residuals were 4.6 m, 7.0 m, 7.8 m, 4.9 m and 5.0 m.

### Bounded decision

This is strong empirical evidence that **Kakao `input_coord=KTM` is the only viable transform candidate for the observed Opinet KATEC controls**. It is now permitted as a **candidate transform profile for subsequent bounded G4 identity evidence collection**.

It does **not** close G4-CRS or G4-CONTROL globally because the frozen contract requires more than empirical fit:
- authoritative KNOC CRS definition / exact operation mapping remains missing;
- these controls are provider-published address+coordinate observations, not independently surveyed controls;
- no independent held-out/survey set, forward+inverse independent validation, approved live error threshold or full operating-domain proof exists.

Therefore:
- G4 KATEC→KTM **candidate discrimination = PASS**;
- G4-CRS = OPEN;
- G4-CONTROL = OPEN;
- no numeric live authorization threshold is adopted from the observed maximum.

### Next identity use

For the next bounded station-identity probe, KTM-transformed geometry may be used only as corroborating evidence together with Opinet UNI_ID/name/road-address detail and a unique Kakao place ID/name/road-address candidate. Geometry alone cannot create identity, and the resulting facility match still cannot create a vehicle entrance or route authorization.

## D-053 — G4 live control-point acquisition frontier, 2026-09-22

D-052 completed the bounded G2 live source/wire prerequisite. G4 is now the serial Fuel blocker.

### Current official-source facts rechecked

- Opinet nearby/detail/TOP20 surfaces label station coordinates only as **KATEC**.
- Kakao Local coordinate conversion accepts `WGS84, WCONGNAMUL, CONGNAMUL, WTM, TM, KTM, UTM, BESSEL, WKTM, WUTM`; it does **not** expose a `KATEC` enum.
- Therefore ASRA must not assume `KATEC == KTM`, `KATEC == TM`, or map Opinet numbers to an EPSG code by name similarity.
- Opinet's official API examples provide usable control observations with both addresses and KATEC coordinates. Current published examples include:
  - SK서광주유소, 서울 강남구 역삼로 142, KATEC (314871.8, 544012.0)
  - 충주주유소, 충북 충주시 중원대로 3506, KATEC (392585.72340, 485368.42860)
  - 대성산업(주) 충주주유소, 충북 충주시 충원대로 725, KATEC (392804.0, 487722.0)
  - (주)영덕 금릉주유소, 충북 충주시 충원대로 737, KATEC (392792.27617, 487828.34181)
  - 오일드림주유소, 경북 구미시 구미중앙로25길 38, KATEC (430907.87942, 392046.92503)

These are documentation control points, not live station-identity certifications.

### Exact next evidence task

Use the existing locally stored `ASRA_KAKAO_REST_API_KEY` only, without printing it, to:
1. resolve each published Opinet road address with Kakao's official address API to WGS84;
2. feed each Opinet KATEC pair through every Kakao-supported input coordinate enum to WGS84;
3. compute residual metres from each transformed point to Kakao's address WGS84 point;
4. report only sanitized residuals/counts/returned address strings and candidate enum names;
5. identify whether one single Kakao enum behaves consistently across Seoul / Chungju / Gumi controls.

This is only **coordinate-system candidate qualification**. Even a low-residual consistent enum does not by itself close facility identity or entrance binding; G4 still requires unique station/place association and vehicle-access evidence.

No provider secrets are committed, no live Fuel recommendation/navigation is enabled.

## FUEL-G6 dependency clarification — 2026-09-21

See frozen [FUEL-G6 detour contract](PHASE_5_FUEL_DETOUR_CONTRACT.md) for active-route lineage, complete baseline/via comparison, destination/remaining-stop preservation, traffic context and refresh/consent invalidation. This does not grant live authority or reopen completed offline tests.

G6 requires the G4 qualified entrance/approach plus separately evidenced service access and lawful egress to the preserved final destination. Facility identity or nearby route geometry is insufficient. G4 revision changes invalidate via/detour and downstream bundles.


## Continuity — FUEL-G5 design, 2026-09-21

G4-A implementation and G4-T01..G4-T54 CI PASS in §15 remain authoritative. [FUEL-G5 price qualification contract](PHASE_5_FUEL_PRICE_QUALIFICATION_CONTRACT.md) consumes the full G4 subject/incarnation/product/identity/address/coordinate/operator/entrance revision contract. MATCHED alone cannot qualify a price attachment. Identity/lifecycle changes invalidate bound price/coverage/ranking/consent; no raw price transfer to a new incarnation. G4 live registry remains EMPTY/DISABLED; no new identity implementation or provider proof. CURRENT_HANDOFF owns the next task.


Date: 2026-09-21
Inspected main: 8b0df301f71584d358c70a4121065800b5b1fdce
Status: **DESIGN FROZEN / LIVE QUALIFICATION OPEN / NO IMPLEMENTATION**
Design role: Astra Medium per execution plan; not a runtime model-execution attestation.

## 1. Scope and frozen decision

Specialize [FUEL architecture](PHASE_5_FUEL_ARCHITECTURE_EVIDENCE_CONTRACT.md), [G2](PHASE_5_FUEL_OPINET_SOURCE_CONTRACT.md) identity and [G3](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md) binding. Preserve generic RESOLVE_SCENARIO and local Evidence Broker. Toilet/FUEL-01/FUEL-02 CLOSED PASS, G2-A offline PASS and G3-A G3-T01..G3-T52 PASS remain unchanged.

A station record, physical site, operating business, product service, vehicle entrance and directed route approach are different subjects. Freeze separate **facility identity**, **entrance binding**, and **route approach** assessments. Only their complete qualified composition is a route-bound station identity. An internal facility match cannot be exported as G2's route-candidate MATCHED while entrance/approach is unresolved.

No identity authority, CRS alias, numeric distance tolerance, live TTL or route-snap tolerance is approved by this design. G1 registry remains EMPTY, real REACHABILITY UNKNOWN/UNVERIFIED, Opinet transport DISABLED, operating source DISABLED. Recommendation, confirmation and fuel navigation remain disabled. No provider/Android/AWS implementation.

## 2. Official findings versus open qualification

Public documentation reviewed on the date above; no credentialed provider requests or control-point measurements performed. Findings below concern published interfaces, not authenticated ASRA entitlement.

| Source | Verified finding | Qualification limit |
|---|---|---|
| [Opinet detail](https://www.opinet.co.kr/user/custapi/openApiInfoDtl.do?apiId=1) | UNI_ID station code; VAN_ADR lot address; NEW_ADR road address; GIS_X_COOR/GIS_Y_COOR labeled KATEC; LPG_YN distinguishes station/charging/combined | This page does not specify datum, ellipsoid, projection parameters, axis directions or units sufficiently to certify a transform. No lifetime ID guarantee, operator crosswalk or vehicle entrance field established |
| [Kakao Local](https://developers.kakao.com/docs/ko/local/dev-guide) | Place id is a string. Address responses pair road/lot objects with structured number/mountain/underground fields. transcoord accepts named input/output systems, including KTM and WGS84, but not KATEC; angular x/y are longitude/latitude | Provider address pairing is not an official operator crosswalk. A KTM enum does not prove equivalence to Opinet KATEC. Place coordinates have no documented vehicle-entrance guarantee |
| [Kakao multi-destination routing](https://developers.kakaomobility.com/guide/navi-api/destinations.html) | POST /v1/destinations/directions accepts destination x longitude, y latitude, and caller-defined key. Response identifies key, result and distance/duration summary | key is request correlation, not Kakao place ID. Published response lacks terminal road/entrance proof; success cannot qualify last-meter approach |
| [Kakao single-destination routing](https://developers.kakaomobility.com/guide/navi-api/directions.html) | Destination is coordinate pair with optional name. Origin angle specifies initial heading; detailed roads/guides are available when summary=false | Origin heading is not destination entry direction. Detailed route data is a qualification candidate, not an attestation of legal/physical pump access |
| [Address-based industry support service](https://business.juso.go.kr/) | Official address service is an acquisition candidate; root retrieved but detailed API guide routes were not retrievable in this review | Current field dictionary, official road/lot relations, effective dates, building identifiers, coordinate semantics, entitlement and rights remain OPEN. No unverified Juso field or entrance claim adopted |

The old Mobility /docs/navi-api/directions/ link returned 404; current official navigation links led to the /guide/ pages above. Failed address-guide retrieval does not prove a service absent. Do not fill gaps with blogs, web summaries, model-generated aliases or a best-looking map overlay. Website documentation is authority for interface semantics only, never a station-specific identity observation.

## 3. Subjects, namespaces and typed evidence

Proposed non-model records; not executable schemas in this Work.

| Record | Required semantics |
|---|---|
| ProviderSubject | provider namespace, opaque provider ID string, record/incarnation revision; preserve case and leading zeros; OPINET and KAKAO_LOCAL are disjoint |
| StationSnapshot | subject, raw and typed name/brand/branch/address, product/operator/site scope, coordinate observation, source/retrieval times, source revision or explicitly local observed-content revision |
| AddressEquivalence | both complete typed addresses, official relation/source record, effective interval, normalization/crosswalk version, scope (building/parcel/address relation), ambiguity/completeness |
| CoordinateObservation | raw numeric representation, provider CRS label, qualified CRS profile reference or null, point-role, source accuracy/precision basis, coordinate revision |
| FacilityIdentity | both provider subjects/incarnations, station/operator/product scope, address equivalence and geometry dependencies, uniqueness proof, lifecycle/time/policy references, state/status/reasons |
| EntranceBinding | entrance subject/revision, bound facility and service, qualified vehicle entry point/geometry, ingress/egress, connected directed road/carriageway, restrictions/effective times, source authority and spatial error basis |
| ApproachBinding | entrance revision, origin/heading uncertainty, route/provider/map/options/vehicle/request generations, requested target, returned terminal-path evidence, allowed direction/connectivity, freshness |
| BindingAssessment | contract/policy version, facility/entrance/approach states, composite state, status/satisfied, dependency IDs/revisions, evaluated time, expires_at, reasons, authorization=false |

Use trusted adapter/registry provenance; a JSON field saying VERIFIED or AUTHENTICATED is not proof. Source revision and local content hash are distinct: a hash detects received change, not authoritative chronology, completeness or absence of unseen change. Missing source revision requires a qualified alternative change/freshness protocol.

UNI_ID is the price subject; Kakao place ID identifies its POI record. Neither is a legal business identifier or an entrance ID. Do not convert one into the other, strip namespace, parse IDs as numbers, or assume persistence across closure/relocation. Internal site IDs only index proved associations, never create authority.

A relation can be many-to-many at a physical site. Multiple independent operators/products at the same address remain separate businesses. A combined Opinet station record or one broad Kakao POI is insufficient to allocate a price or hours record to a particular concession without explicit source scope. If that scope cannot be uniquely bound, return AMBIGUOUS.

## 4. Address canonicalization and equivalence

DESIGN: retain original source strings alongside lossless typed components. Canonicalization never invents an address or supplies missing specificity.

- Apply Unicode NFC and bounded whitespace normalization for comparison. Do not erase punctuation that separates numbers, branch names or direction.
- Preserve country, province/metropolitan region, city/district, legal dong/ri, administrative dong when supplied, road identity/name, building main/sub number, lot main/sub number, mountain flag, underground flag and detailed building/unit scope.
- Road building number and lot number are distinct types, even when their digits coincide. Main/sub order is significant; 12-3 differs from 123 and 12-30.
- Missing, unknown, explicitly absent and numeric zero are separate. Normalize empty sub-number only according to a pinned provider field contract; never turn unknown mountain/underground into false.
- Preserve raw number spelling; typed numeric equivalence requires a documented parser and no loss of sub-number or identifier semantics. Reject malformed/overflow fields.
- Province abbreviations/administrative renames require an authoritative versioned, effective-dated crosswalk. Do not copy toilet-specific aliases into fuel as blanket proof. Legal and administrative dong codes are not interchangeable.
- Postal code, phone, building name and brand are corroboration only. Missing name/branch data blocks compatibility where necessary; conflicting branch/direction cannot be deleted as a stop word.

Selected authority for road↔lot equivalence: a qualified Korean address-administration relation supplied by the address authority or its licensed official distribution, bound to both full addresses and an effective version. Obtain current official schema and provenance before approval. Building/parcel relations can be one-to-many; an official paired relation proves only that relation, not that every business on the parcel is one station.

Kakao paired address responses and Opinet road/lot fields may corroborate or nominate the official relation. They do not self-certify administrative equivalence or operator identity. Reverse-geocoding both points to one address is not an independent proof. Without the approved official relation, different address types cannot positively join. Same-type canonical equality is necessary address support, but never sufficient station identity.

For exact same addresses, still require independently qualified geometry, consistent current business/product/branch scope and a unique disambiguated association. Name/brand similarity, identical phone, one address, proximity, first search result or user selection cannot independently or jointly bypass missing mandatory proof.

## 5. CRS and transformation qualification

Current raw profile: **OPINET_KATEC_UNQUALIFIED**. Datum, projection, axis directions and units are UNKNOWN for ASRA approval. Do not select an EPSG code from the word KATEC, number magnitude, common Internet examples or a successful round trip. No KTM/KATEC, UTM-K/KATEC, WTM/TM alias is approved.

A live CRSProfile must pin:

1. Provider endpoint/schema and written authoritative CRS definition/version.
2. Reference frame/datum realization, ellipsoid, coordinate epoch when applicable (or evidenced not applicable).
3. Projection method and all parameters: origin/central meridian, latitude origin, scale, false easting/northing and relevant zone; angular/linear units.
4. Provider field-to-axis order, axis directions, dimension, numerical precision, missing-value conventions and supported area.
5. Target CRS definition and endpoint axis convention; never infer API order from EPSG axis order.
6. Coordinate operation/version, parameter/grid provenance, library/data version/checksums, area/accuracy limits and unsupported transformations. No ballpark fallback.
7. Independent control-point report, reviewed residual/error policy, approval owner/date/expiry and revocation.

Official possible path: once KNOC's actual definition and Kakao's accepted input definition are proven equivalent, use Kakao Local transcoord with that explicitly qualified enum and explicit output_coord=WGS84. Otherwise require a separately qualified transformation from the actual Opinet CRS to the target. **No complete Opinet→Kakao path is approved today.** Official availability of transcoord alone does not close the missing source definition.

ASRA's proposed geographic interchange uses explicit WGS84 longitude/latitude decimal degrees, with endpoint-specific serialization and range/finite checks. Pin exact provider interpretation/accuracy before live use. Retain raw coordinates and provenance; do not relabel untransformed KATEC as geographic or swap axes heuristically. Test negative/zero values according to qualified domain, not generic “positive coordinate” rules. Out-of-area, unknown epoch/grid, unsupported operation or invalid values block the geometry dependency.

## 6. Independent control points and residual validation

This is a collection/approval plan, not completed calibration.

- First acquire the provider CRS definition. Qualify a geographically distributed reference set with both coordinates referring to the SAME physical control point in independently established frames. Suitable evidence may include licensed official geodetic records or a qualified survey tied to documented control, with measured uncertainty, epoch and acquisition procedure.
- Provider POI coordinates versus a phone marker are not geodetic controls. Geocoding the same address twice, two wrappers using the same transform, screenshots and hand-picked “looks right” points are not independent ground truth.
- Separate transform qualification from provider point-quality validation and from entrance survey. A centroid-to-entrance offset is not transform error.
- Predeclare supported area, sampling/coverage rationale and acceptance criteria. Include spatial extremes and relevant island/region boundaries; do not extrapolate into untested regions. Keep tuning/reference and held-out validation sets separate. Test adversarial close facilities/opposite carriageways for identity/access discrimination.
- Forward tests compare transformed source controls to independent target controls. Inverse tests compare independently supplied target controls to independent source controls. Round-trip tests cover serialization/order/unit/numerical stability but can pass with the same wrong datum both ways.
- At each point report signed east/north residual, horizontal magnitude, reference uncertainty, source precision and domain. Summaries include count, spatial distribution, bias, horizontal RMSE, prespecified quantiles, maximum and uncertainty/confidence coverage. Reject unexplained outliers; never silently trim them.
- Use a qualified metric evaluation frame/geodesic computation; never compare degree differences against meter limits. Version computation method and arithmetic precision.

For residuals eE_i/eN_i: r_i = sqrt(eE_i² + eN_i²), horizontal_RMSE = sqrt(sum(r_i²)/n). These are diagnostics, not automatic safety bounds. Finite sample maximum or RMSE is not a universal worst-case error.

Approval must distinguish transformation error, provider point uncertainty, feature-role offset, entrance measurement uncertainty and routing map/snap error, including dependencies/correlation and quantization. Do not sum unrelated confidence radii as a proven bound or let a huge radius hide the wrong site.

The threshold policy needs a stated false-association risk/coverage target, independent holdout evidence, supported geometry types and a reviewer-approved error budget consistent with actual facility/carriageway separation. Overlapping plausible associations remain AMBIGUOUS even inside a threshold. A tolerance may reject an association; proximity passing it never proves identity. No 50 m/100 m/universal distance, sample count, confidence target or TTL is approved here. Until approval the live geometry evaluator cannot return qualified.

## 7. Vehicle entrance, carriageway and actual routing target

Entrance evidence must identify a vehicle-usable entry serving the matched business/product, its surveyed/licensed geometry and CRS/accuracy, source authority, effective dates, ingress versus egress, public/customer restrictions, connected road and directed carriageway, permitted turns, barrier/gate restrictions and relevant vehicle/time scope. Qualified sources may be station/operator plans plus road-authority or licensed routing topology; both private-site and public-road authority must cover their portions. No actual feed is qualified.

A POI centroid, parcel centroid, building door, pedestrian entrance, geocoded address or recent price cannot satisfy this contract. A provider calling a field “entrance” still requires vehicle/service/direction semantics. Do not assume an address-service entrance is a car access point.

Highway direction must bind to explicit road/carriageway and branch identity, not a guessed interpretation of 상행/하행 labels. The two sides may have related names and one mailing address. Prevent opposite-side pumping sites, exit-only ramps, staff access roads and illegal median crossing from becoming eligible. The same station may have several valid entrances: select only an evidenced route-compatible entrance; unresolved alternatives remain ambiguous.

**Proposed future route target:** qualified vehicle-entry/access coordinate, serialized as destination x=longitude and y=latitude; preserve the Kakao place ID separately in the local binding. The current multi-destination key must correlate uniquely to the request generation, station and entrance snapshot; index reuse across requests is not identity.

Current Android KakaoDrivingEtaClient sends PlaceCandidate coordinates and receives summary distance/time. That proven toilet path is unchanged and does not supply fuel entrance proof. Future fuel must not pass the Opinet raw point or an unqualified Kakao centroid through this helper as an entrance.

A future detailed route must prove the terminal directed path connects legally to the bound entrance under the same origin/heading/options/vehicle/time context. Preserve requested target and returned destination/path separately; even identical coordinates do not prove connectivity. No snap-to-nearest assumption. Missing direction, topology, terminal coverage or unknown snap semantics yields unresolved approach. Public single-route road details are a candidate, not currently qualified proof of this requirement.

If the route ends across a divider, behind a barrier, on an exit-only point or at another service concession, reject approach. A known inaccessible approach does not prove the facility is a different station: retain internal facility result, mark route approach NOT_SUPPORTED and composite UNMATCHED. Unknown access yields approach UNKNOWN. An alternative legal route needs fresh distance/ETA/G1/G3 evaluation and new confirmation; no silent target/waypoint substitution.

No destination-angle guarantee is inferred from origin angle. If provider/API/SDK cannot preserve or attest the required target/approach, the live fuel execution gate remains OPEN. Future KNSDK handoff must qualify that the accepted route-target/approach survives its routing semantics; a replan or changed entrance invalidates pre-dispatch consent. No SDK wiring here.

## 8. Lifecycle, freshness and invalidation

Each observation carries source record/version, source_as_of interval, retrieved_at, effective interval, approved age/change-coverage policy and bounded clock mapping. Receipt time is not source time; unchanged refetch cannot extend age. No identity/entrance TTL default is approved. Deadline is the earliest required dependency deadline; now >= deadline is stale. Unknown deadline/clock/source semantics gives UNVERIFIED, not infinite validity.

| Event | Required invalidation |
|---|---|
| Relocation or coordinate/address correction | Revoke old association; new station-detail/address/coordinate generation; full requalification even if IDs unchanged |
| Permanent closure / ID retirement | Tombstone old incarnation within approved retention; no transfer to a same-name nearby record |
| Operator/brand ownership change | Invalidate operating-business/product/price/hours and composite binding; unchanged site does not prove continuity |
| ID reused, merged or split | New incarnation only after authoritative lifecycle evidence; conflicting history remains blocked |
| Administrative address rename | Require effective-dated official equivalence; rebind all dependents before reuse, never assume relocation or continuity |
| Entrance/carriageway/topology/restriction change | Revoke entrance/approach and route-bound facts; facility evidence may survive independently |
| CRS/transform/control-point/threshold policy changed or revoked | Requalify all derived geometry and affected bindings; no old approved flag reuse |
| New product, origin, heading, movement, route/options or vehicle revision | Invalidate route approach, combined eligibility and consent; independently valid station observations remain historical |
| Request cancel/reset/process death, policy/source authority/rights revocation | Clear active binding and consent; late callbacks cannot restore them |
| Equal-version conflicting payload / version gap / partial source stream | Conflict or unknown coverage; receipt order cannot choose a winner |

A source-level authoritative supersession/reconciliation is required to clear qualified conflict; a newer retrieval or user “yes” cannot. Reject out-of-order responses against request, incarnation and dependency generations. If a provider lacks authoritative revision ordering, use its approved complete-snapshot and freshness protocol; never fabricate a sequence.

## 9. Dependency contract and atomic evaluation

Frozen binding key B consists of provider subjects/incarnations + facility/address/coordinate revisions + CRS/operation/policy revisions + entrance/carriageway revision. Route key R adds origin/heading/options/vehicle/route/map/time/request generations. Product/access mode and observation IDs are explicit.

| Dependent fact | Binding required / effect of change |
|---|---|
| PRICE | Exact Opinet incarnation/product/price basis and B for attachment to Kakao candidate. Identity change invalidates bound price; immutable original Opinet observation may remain unbound |
| OPEN_NOW | Exact station incarnation/product/service/access/entrance and B; identity change invalidates attachment and assessment. Price never supplies it |
| OPEN_AT_ARRIVAL | B + R + bounded arrival/service window and G3 source/policy revisions; route change invalidates |
| DRIVING_ETA | B + R + requested target and qualified approach; summary for another/unknown entrance is unusable |
| REACHABILITY / DETOUR | New qualified pre-refuelling route and current G1/report/context; no G4 result changes EMPTY G1 registry |
| Ranking / local confirmation | Complete immutable evidence bundle plus B/R/report/request generation; any relevant change destroys pending consent |

No circular proof: geometry/address establishes facility; authoritative entrance binds facility to road; route approach qualifies route; ETA then feeds G1 and G3 arrival. Reachability is not a prerequisite to proving identity. Price/operating facts cannot vote identity into existence.

A later broker must check exact dependency versions and current time atomically before presenting and again before dispatch. Equal IDs without equal revisions are insufficient. Losing one required dependency makes the composed binding unusable. Never join facts from different incarnations into a favorable snapshot. This design grants no confirmation or navigation permission.

## 10. Fail-closed state machine

Apply the four states at facility and composite layers with layer/reason explicit; entrance/approach use SUPPORTED / NOT_SUPPORTED / UNKNOWN diagnostics.

| State | Meaning | Current evidence projection |
|---|---|---|
| MATCHED | Exactly one fully qualified association for the declared layer/scope, fresh complete proof, no contradiction | VERIFIED / true for that scoped identity only |
| UNMATCHED | No qualified association, missing evidence, proven distinct subject, or unusable approach; retain distinct reason | UNVERIFIED / null; STALE / null when previously usable evidence expired. Does not assert station nonexistent |
| AMBIGUOUS | Multiple plausible associations or unresolved co-location/product/entrance/direction scope | UNVERIFIED / null |
| CONFLICT | Relevant qualified records contradict ID/address/geometry/lifecycle/branch/direction and no authoritative resolution | CONFLICT / null |

Evaluation order: validate input/provenance → collect relevant qualified contradictions → check multiplicity/scope → require complete approved dependencies → fresh unique MATCHED. Retain all reasons; CONFLICT dominates AMBIGUOUS, then UNMATCHED. Invalid/untrusted text is rejected, not promoted into an authoritative conflict. Known wrong pairs do not become ambiguous merely because many were searched.

All states are recomputed from a versioned snapshot. MATCHED immediately transitions to a blocked state on invalidation; no sticky positive cache. Recovery requires full evidence under a new generation. Expired/conflicting proof cannot become current just because the rival source disappeared. Incomplete search/disambiguation coverage blocks positive uniqueness; “one returned candidate” is not proof no competing business exists.

Do not add a global navigation authorization field to model output. Offline assessment authorization is always false, including synthetic MATCHED. Future local broker would still require the entire fuel floor and explicit consent.

## 11. Synthetic contract matrix — PLANNED, NOT EXECUTED

Use fictitious IDs/addresses/geometries and explicitly test-only policies. Numerical fixture values demonstrate mechanics only; no real station, city, current coordinate, CRS alias or live tolerance is packaged.

| ID | Case | Expected result |
|---|---|---|
| G4-T01 | Empty live authority/CRS/identity/entrance registries | Composite UNMATCHED/UNVERIFIED; authorization false |
| G4-T02 | Same text ID in different namespaces; leading zeros | Distinct subjects; strings preserved |
| G4-T03 | Missing ID or requested/returned provider ID mismatch | Missing blocks; qualified mismatch CONFLICT |
| G4-T04 | NFC/whitespace only variation | Lossless typed equivalence; raw retained |
| G4-T05 | Main/sub building or lot number differs | No canonical collapse |
| G4-T06 | Mountain/underground true, false, absent, unknown | Remain distinct; missing never false |
| G4-T07 | Road number equals lot digits | No cross-type identity |
| G4-T08 | Admin alias/rename with vs without effective official crosswalk | Qualified relation only / blocked |
| G4-T09 | Legal dong vs administrative dong | No code interchange |
| G4-T10 | Same address/name/phone/brand only | No positive join |
| G4-T11 | Official full road-lot relation plus remaining qualified proof | Synthetic facility MATCHED |
| G4-T12 | Kakao paired response/reverse geocode alone | No official equivalence or station proof |
| G4-T13 | One-to-many parcel/building relation | Ambiguous until exact scope resolved |
| G4-T14 | Co-located operators/gasoline-LPG split | No price/hours transfer |
| G4-T15 | Same name/brand but opposite motorway branch | No direction collapse |
| G4-T16 | Guessed KATEC=KTM/EPSG alias | CRS unqualified |
| G4-T17 | Missing datum/projection/unit/axis/epoch applicability | Qualification rejected |
| G4-T18 | Swapped axes, degree-meter mismatch, nonfinite/overflow | Invalid geometry; no heuristic repair |
| G4-T19 | Out-of-area, missing grid, operation version changed | No fallback transform |
| G4-T20 | Round trip succeeds but independent controls fail | Qualification rejected |
| G4-T21 | Forward and inverse independent synthetic controls | Correct signed residual/metric report |
| G4-T22 | Held-out set missing, same-source circular controls | Approval rejected |
| G4-T23 | Bias/outlier/domain gap hidden by low RMSE | Cannot qualify |
| G4-T24 | Threshold/policy absent or empirical max only | Live approval remains unavailable |
| G4-T25 | Two plausible stations overlap uncertainty region | AMBIGUOUS, not nearest |
| G4-T26 | Centroid/parcel/building/pedestrian point labeled entrance | Vehicle binding rejected |
| G4-T27 | Qualified vehicle entry + business/product/directed road scope | Synthetic entrance support |
| G4-T28 | Exit-only, barrier, restricted access, unsupported vehicle | Approach NOT_SUPPORTED or UNKNOWN; no authorization |
| G4-T29 | Same facility, inaccessible current carriageway | Facility retained; composite blocked |
| G4-T30 | Route success summary only | Terminal approach UNKNOWN |
| G4-T31 | Origin angle treated as destination heading | Reject unsupported proof |
| G4-T32 | Route terminal path snaps across divider/other entrance | Composite blocked |
| G4-T33 | Full synthetic unique facility/entrance/legal approach proof | Composite MATCHED/VERIFIED; authorization false |
| G4-T34 | Changed requested target or reused key from another request | Reject stale association |
| G4-T35 | Relocation with unchanged IDs | Revoke association and all bound dependents |
| G4-T36 | Closure/reopening/operator change/ID reuse | New lifecycle proof required; old incarnation unusable |
| G4-T37 | Address/coordinate/detail revision changes | Bound price/open/route/consent invalidated |
| G4-T38 | Entrance/route/origin/heading/options changes | Recompute approach/arrival/reachability/bundle |
| G4-T39 | Refetch same old source; unknown source time/TTL | No age reset; unknown blocks |
| G4-T40 | Just before / at / after earliest deadline | Other gates still apply / STALE / STALE |
| G4-T41 | Clock rollback/reboot/unbounded time mapping | Invalidate active binding |
| G4-T42 | Equal revision incompatible records; newer receipt only | CONFLICT; no convenient winner |
| G4-T43 | Authoritative supersession vs unqualified user override | Reevaluate new generation / reject |
| G4-T44 | Source rights/profile revoked; late callback after cancel | Discard; cannot restore binding |
| G4-T45 | Mixed product/incarnation/B/R evidence bundle | No price/open/ETA attachment |
| G4-T46 | Identity changes after consent before dispatch | Consent invalid; dispatch blocked |
| G4-T47 | Model/web/user sets MATCHED/authenticated flags | No authority promotion |
| G4-T48 | Synthetic policy submitted to runtime | Runtime remains disabled/empty |
| G4-T49 | Invalid/untrusted record alongside qualified evidence | Reject input without inventing authoritative contradiction |
| G4-T50 | Partial candidate coverage / hidden second business | Uniqueness unresolved |
| G4-T51 | Secret/location/raw-error canaries | Only bounded redacted reasons |
| G4-T52 | G2/G3 positive fixture while G1 EMPTY | Actual reachability unknown; fuel execution blocked |
| G4-T53 | Existing G2 42/G3 52 cases and Android regressions | Preserve existing contracts |
| G4-T54 | No credentials/network; import offline core | Tests complete offline; no provider/route registration |

## 12. Unresolved gates and evidence collection

| Gate | Closure evidence; current state |
|---|---|
| G4-ID | Provider ID lifecycle and branch/operator/product crosswalk, unique binding and update coverage; OPEN |
| G4-ADDR | Current authoritative road/lot schema, effective crosswalk, scoped relation, entitlement/rights; OPEN |
| G4-CRS | KNOC exact CRS definition and proven target/operation mapping; OPEN, no alias selected |
| G4-CONTROL | Independent surveyed controls, held-out results, reviewed domain/accuracy/error budget and thresholds; OPEN, no measurements |
| G4-ENTRY | Licensed/operator/road-authority vehicle entrance and directed carriageway/restriction evidence; OPEN |
| G4-ROUTE | Provider terminal-path/snap semantics, legal connectivity and future KNSDK target preservation; OPEN |
| G4-TIME | ID/address/coordinate/entrance source-time/change/expiry/reconciliation policy; OPEN, no numeric TTL |
| G4-RIGHTS | Cross-provider association/derived data/cache/display/retention and actual quotas/fees; OPEN |
| Existing G1/G2/G3/G5/G7 | All live gates remain OPEN; no synthetic suite can close them |

Later acquisition must collect source-authorized redacted documentation/fixtures, verified official address relations and independently acquired control/entrance/topology evidence. No provider contact, application, contract acceptance, paid work, surveying or live API request in this Work. User confirmation cannot substitute for any missing source authority.

Potential costs: licensed crosswalk/topology, survey/calibration, provider transformations/routing/geocoding, source change monitoring and CI. Amounts unknown; no subscription or resource authorized. Existing AWS costs continue. Future location/provider data flow needs G7 review; no extra user GPS/trail sent to models or stored in diagnostics. Do not publish proprietary datasets or keys with calibration evidence; use permissioned artifacts and nonsecret provenance references. Operational logs expose bounded reason/version/count metrics, not raw address/coordinates/route/secret.

## 13. One minimum Sol implementation slice

Select **FUEL-G4-A offline identity/entrance binding evaluator + non-model schema + G4-T01..G4-T54** using the existing Node test framework.

Suggested files: backend/src/providers/station-identity-contract.mjs, backend/test/station-identity-contract.test.mjs, shared/contracts/fuel-station-identity-evidence.schema.json.

Implement typed already-decoded evidence validation, conservative address component comparison, evidence-backed equivalence references, CRS/control-report qualification checks, layered facility/entrance/approach state machine, dependency/expiry/lifecycle invalidation and sanitized reasons. Consume precomputed transform/terminal-path observations from injected test fixtures; do not implement real transformation, geocoding, surveying or provider transport. Approval registry empty and live path disabled. Synthetic approval is opt-in test-only; caller-supplied approval booleans cannot confer authority.

Keep this module separate from current G2/G3 runtime interfaces. Their existing boolean/synthetic identity inputs are test scaffolding, not live G4 certificates. Test projections/adapters with fakes where useful, without activating production wiring or weakening old tests. No model schema, Android, AWS, credentials, HTTP routes, recommendation/confirmation/navigation. Run G4 matrix and existing backend/Android regression CI in the later Sol Work; no physical test is needed for this pure offline slice. CURRENT_HANDOFF owns the sole active next task.

## 14. Verification record

Supplied main confirmed; requested documents fetched in order; tree, G2/G3 identity boundaries, Android ETA helper and workflow inspected. No AGENTS.md found. GitHub Actions 35577277958 completed SUCCESS at 279fc0038cfb2359249d9f9d9f2381f3e104a018; comparison to inspected main changes docs only. Existing 105-backend-test and Android regression/build PASS evidence preserved. G4's 54 cases are PLANNED, not executed. Docs-only changes do not trigger the path-filtered workflow.

AWS Core successfully read identity/stack/function metadata only: account 068542298465, ap-northeast-2, existing asra-model-interpreter-dev UPDATE_COMPLETE, Lambda Active/Successful. No secrets/log values, invocations, AWS changes, provider implementation or deployments.

## 15. FUEL-G4-A implementation verification

The authorized offline identity/entrance slice is implemented without live provider or transformation access.

Executable artifacts:
- `backend/src/providers/station-identity-contract.mjs`,
- `backend/test/station-identity-contract.test.mjs`,
- `shared/contracts/fuel-station-identity-evidence.schema.json`.

Runtime live identity registry remains EMPTY/DISABLED. Synthetic approvals are explicit test-only inputs and cannot establish live authority.

Implemented mechanics cover typed provider subjects, conservative address components, official crosswalk references, CRS/control-report qualification, facility/entrance/approach state layering, revisions/deadlines/lifecycle invalidation, dependent evidence binding, consent invalidation and sanitized errors. Real transforms, geocoding, surveys and provider routes are intentionally absent; tests consume injected precomputed observations.

G4-T01..G4-T54 are executable. Final CI run `35583326083` passed:
- 159 backend tests / 159 pass / 0 fail,
- all existing Android unit regressions,
- Android debug build/upload.

This closes **FUEL-G4-A offline engineering only**. G4-ID/ADDR/CRS/CONTROL/ENTRY/ROUTE/TIME/RIGHTS remain OPEN. No live identity association, coordinate transform or vehicle entrance is claimed.
