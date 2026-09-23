# Phase 5 G6 — D-113 B-origin constructor projection provenance

Date: 2026-09-23. Guarded starting main: `041053fbbb685e2dd0c3e2859ca2d5e762ff14e0`. Implementation head: `5e6ef42efc3def8584a651cb6e9ffd0715a91f5c`. Version remains 0.5.21/code50.

## Verdict

**SOURCE / TEST / CI UNIT+COMPILE PASS bounded; workflow overall FAILURE due artifact upload quota.**

D-113 implements only the offline pinned-SDK `B_ORIGIN_CONSTRUCTOR_RECIPE_V1` projection characterizer selected by D-112. It constructs one ephemeral fresh KNPOI through the public six-source-argument constructor and reads only public typed fields. There is no factory, KNTrip, route, provider, guidance, waypoint or Fuel integration. The result retains no SDK object and grants no live/profile/call authority.

Positive label: `B_ORIGIN_CONSTRUCTOR_PROJECTION_MATCHED_DIAGNOSTIC_ONLY`.

## Architecture and exact recipe

Immutable input is only Int x/y plus the fixed recipe version. Construction uses:

- name: `B_ORIGIN_DIAGNOSTIC`;
- x/y: exact supplied Int values;
- address: null;
- poiId: null;
- RPFlag constructor input: null;
- indoorInfo and linkFilterType: pinned Kotlin default bridge;
- no setters, copy constructor, Parcel, JSON, reflection, private/mangled link access or active-object reuse.

The adapter compares a copied public projection against the exact frozen expectation. Constructor exception, getter/projection exception, unsupported recipe version or any field mismatch returns a typed sanitized rejection. It does not repair a mismatch. Internal seams exist only for deterministic failure tests; the positive test executes the real pinned class.

## Actual pinned runtime projection

Against the unchanged public `knsdk_ui:1.12.8-hotfix02` class:

| Field | Actual result |
|---|---|
| pos.x / pos.y | exact supplied Int values |
| address | null |
| poiId | null |
| RPFlag | `"*"` |
| indoorInfo | null |
| linkFilterType | `KNPOILinkFilterType_None` |
| destinationType | `KNPOIDestinationType_Destination` |

Ordinary positive, zero and negative Int values round-tripped exactly. Int.MIN_VALUE/Int.MAX_VALUE and mixed boundary combinations also round-tripped exactly without clamp or normalization. These are constructor mechanics only, not physically routeable KATEC claims.

Two equal-scalar constructions produced distinct KNPOI references and distinct public position references. Input data remained unchanged on success and failure. Constructor and getter exceptions rejected with fixed typed reasons and without raw exception text. Deterministic mismatches for x, y, address, poiId, RPFlag, indoor, linkFilterType and destinationType all rejected fail-closed.

Detached diagnostics contain no coordinates, object identity/hash or raw exception. They state `planning_dispatch=false`, `execution_authorized=false`, `factory_acceptance_proven=false`, `routeability_proven=false`, `SAME_CONTEXT_UNPROVEN`, `atomicity=UNPROVEN` and Fuel OFF.

No semantic meaning is inferred from enum names. Origin-road linkage, heading, lane, carriageway, accuracy, timestamp, routeability, factory acceptance, returned trip, same context, route quality, detour and recommendation remain unproved.

## Tests and regressions

Focused D-113 compiled inventory: **13 PASS / 0 FAIL** in the successful Android unit step.

Preserved relevant inventories in the same successful unit step:

| Suite | Result |
|---|---:|
| D-111/D-109/D-107 | **39 PASS / 0 FAIL** |
| D-105/D-103 | **35 PASS / 0 FAIL** |
| D-101 | **29 PASS / 0 FAIL** |
| D-093 | **16 PASS / 0 FAIL** |
| D-094 | **15 PASS / 0 FAIL** |
| D-095 | **26 PASS / 0 FAIL** |
| D-097 | **24 PASS / 0 FAIL** |
| observer | **21 PASS / 0 FAIL** |
| Relevant combined | **218 PASS / 0 FAIL** |

As with D-111, these are exact compiled `@Test` inventories plus the successful Android unit step, not a testcase-by-testcase CI transcript.

Changed/new D-113 files contain one permitted KNPOI constructor and zero `makeTripWithStart`, KNTrip construction, `routeWithPriority`, routeConfig/useMultiRoute setter, provider/search, Opinet/Kakao REST, guidance/waypoint mutation, Fuel activation or `planning_dispatch=true`.

## CI

GitHub Actions run [35873838009](https://github.com/rainbowphone89-cmd/asra-driving-ai/actions/runs/35873838009) at exact implementation head `5e6ef42efc3def8584a651cb6e9ffd0715a91f5c`:

- model contracts: PASS;
- Android unit: PASS;
- debug APK compile: PASS;
- artifact upload: FAIL due repository storage quota;
- overall workflow: FAILURE.

No quota remediation, rerun, local APK build, install or physical test. Automatic debug compilation is not device evidence.

## Evidence composition and remaining boundary

D-113's exact O projection plus preserved D-093 supported D reconstruction, D-111 explicit zero-vias/fresh-list policy and nullable csId type policy satisfy the D-112 offline evidence label `B_FACTORY_INPUT_OBJECT_GRAPH_OFFLINE_ELIGIBLE`. This is evidence composition only: D-111 remains scalar and no O/D/list is constructed during profile issuance.

It does not prove `makeTripWithStart` acceptance. The next earliest dependency is a real B-only adapter/context/lifetime **design/evidence audit**, including construction timing relative to final profile preflight, no object reuse/retention, callback context and KNTrip lifetime unknowns, once-only operation ownership and the boundary before exact executable/call authorization. No adapter implementation or SDK planning call is authorized yet.

Current S and synthetic S remain unnecessary for B-only mechanics. Active KNTrip remains untouched; fresh B != active A; A-remain remains non-arithmetic. G6-ACTIVE OPEN. G6-EXEC OPEN. `planning_dispatch=false`. Fuel waypoint mutation/execution OFF. SAME_CONTEXT_UNPROVEN. atomicity=UNPROVEN.
