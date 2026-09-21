# PHASE 5 — FUEL-G8 Deployment Compatibility / Versioning / Old-Client Safety Contract


## G8-C archive/golden provenance subset — CLOSED PASS, 2026-09-22

See [G8-C Android v0.5.11 CI provenance](PHASE_5_G8C_ANDROID_V0_5_11_CI_PROVENANCE.md).

The actual GitHub Actions artifact from run `35623630208` / artifact `10650184913` was downloaded before expiry and verified against GitHub's archive digest. The inner APK was independently hashed and its compiled package/version/signing-certificate identity was extracted. Exact workflow/source/parser/schema blobs were pinned at workflow head `3c891c2131bf19af88fb2f4ed1be4a7c98791fda`.

Verified identities:
- archive SHA-256 `885d91ab285bea53b0f62087a26efa0d2909cf1fa6518efe4268c566f1acee2c`;
- APK SHA-256 `d8111bce40cd7840dc92995ce08c370409189d05f1f230e789efeb0dbdfe84ea`;
- package `com.rainbowphone89.asra`;
- versionName `0.5.11`, versionCode `40`;
- debug signing certificate SHA-256 `19d8bcc279f398bd49a6a587c37846ae9b42d5c122d66179dbade259ad474e0c`.

The exact ZIP bytes were preserved in the user's private persistent Library at `/ASRA/G8-C-Archive/ASRA-G8C-v0.5.11-CI-35623630208.zip`, then re-retrieved and re-hashed to the same archive digest.

Current GitHub connector tooling has no supported binary release-asset/file-reference upload path, so the repository stores the provenance manifest rather than falsely claiming the 48 MB ZIP / 70 MB APK is repo-local. If a future supported binary asset/LFS path is available, copy the preserved original bytes; do not rebuild and substitute.

This closes only the **archive/golden-provenance subset**. Full G8-C remains OPEN because historical physically installed FUEL-01/FUEL-02 APK byte identity is not established and D-045 active-trip client behavior is not implemented/certified. G8-X remains OPEN.

No Android/backend behavior, AWS resource, provider interaction or live activation changed.



## D-045 active-trip policy compatibility amendment — docs only

D-045 extends the bounded Fuel applicability contract from standalone navigation into active-trip waypoint mutation. This is a **breaking local-policy/client behavior change** and is not covered by the existing standalone D-041/D-043 offline PASS.

A future certified client/bundle must explicitly support:
- current active-trip snapshot and destination/remaining-stop lineage,
- complete baseline/via comparison and detour revisions,
- D-043 pre-fuel DTE screen without relabelling REACHABILITY,
- D-041 operating claim semantics on the via candidate,
- proposal-bound natural local confirmation grammar,
- atomic waypoint mutation and post-mutation verification that the original final destination is preserved.

Old v0.5.x clients and current standalone-only offline policy cores remain fail-closed for this branch. No feature flag/server negotiation may silently widen them into active-trip execution. New policy/broker versioning and G8-C/X acceptance evidence are required before physical activation.

No runtime bundle, flag, endpoint, AWS resource or execution permission is introduced here.


## D-043 range-fallback compatibility amendment — docs only

The future range-informed fallback changes local applicability/disclosure semantics and is therefore a breaking safety-policy change for the local broker/app build, just like D-041. It must use an exact certified policy/bundle version; old v0.5.x clients retain the stricter floor and must not be auto-enabled.

A compatible future client must distinguish:
- VERIFIED `SUPPORTED_BY_ESTIMATE` from the calibrated G1 evaluator,
- UNKNOWN `REACHABILITY`,
- the non-evidence diagnostic `WITHIN_USER_REPORTED_DTE`.

Unknown/unsupported versions or policy flags block the fallback. The diagnostic cannot travel through an ignored model enum/metadata extension or be interpreted as VERIFIED evidence. Disclosure/confirmation must bind report, route, identity, operating-policy, backend and response generations; rollback/version change invalidates pending fallback consent.

All implementation results remain `execution_authorized=false` until later G8-C/X physical/client gates. G1-B..G stay OPEN; no registry, endpoint, AWS resource, negotiation bundle or live switch is created by this amendment.


## D-041 applicability-policy compatibility amendment — docs only

[G3 §17](PHASE_5_FUEL_OPERATING_AVAILABILITY_CONTRACT.md) selects a bounded ordinary flow with disclosed unknown operating states. Future changing of the local required floor/disclosure/consent semantics is a **breaking safety-policy change**: new exact local-broker/applicability version and certified bundle/build mapping, explicit regression/rollback testing and disclosure-generation binding are required. Existing provider evidence truth schemas need not be weakened or relabelled. Unknown policy or unsupported old client stays blocked.

Do not transmit this policy through an ignored enum, optional metadata extension, model 1.3 field or feature flag. Server negotiation cannot remove a locally mandatory predicate. For the new certified branch the policy defines applicability in advance; validated request requirements can only add constraints. Requirement changes invalidate pending proposals/consent even when record payloads are identical. Rollback restores the legacy strict policy, invalidates all pending newer consent and preserves quota/replay liabilities.

G8-C/X retain physical warning/confirmation and old-client acceptance work; offline tests do not close them. G3 source-free UNKNOWN makes no G3 provider call/rights grant. G1/G2/G4/G5/G6/G7/G8 live gates, all OFF defaults, /v1/interpret and model schema 1.3 are unchanged. No runtime implementation, new bundle registration, endpoint or ledger is created here.

## D-043 offline compatibility verification — 2026-09-22

`fuel-range-fallback-applicability.v1` is now implemented and CI-tested as an offline policy contract only. It distinguishes the non-evidence `WITHIN_USER_REPORTED_DTE` diagnostic from true G1 REACHABILITY, fails closed on unknown policy/client controls, binds disclosure/confirmation to revisions/generation, and never emits execution authority.

GitHub Actions `35623630208` passed at `3c891c2131bf19af88fb2f4ed1be4a7c98791fda`: backend **479 PASS / 0 FAIL**, Android unit PASS, debug build/upload PASS.

This does not register a live bundle or change old-client behavior. G8-C/X and all live deployment/activation gates remain OPEN.

Status: DESIGN FROZEN / FUEL-G8-A OFFLINE EVALUATOR CI PASS / LIVE DEPLOYMENT AND ACTIVATION BLOCKED.
Baseline main: fafb6f2bc1f1ce233372e90b1e29fc264432ba0e; reviewed 2026-09-21.
Astra Medium design; subsequent Sol Medium offline implementation. Not runtime model attestation.

## 1. Scope and verified capability gaps

Preserve /v1/interpret, Model Interpreter schema 1.3, generic RESOLVE_SCENARIO, local Evidence Broker, toilet/FUEL-01/FUEL-02 physical CLOSED PASS and G2-A..G7-A offline PASS. G1 live registry EMPTY; every live fuel registry/provider DISABLED; real REACHABILITY UNKNOWN/UNVERIFIED; recommendation/confirmation/navigation disabled.

Current backend server.mjs and lambda.mjs expose only /health and POST /v1/interpret. Shared model response schema uses const 1.3 and additionalProperties=false. Provider schemas are separate non-model offline contracts; their presence in a deployed package would not register an endpoint. G7 core has fake in-memory replay/quota stores, no durable record format/version migration or live transport.

Android current build is v0.5.11/versionCode 40. ModelInterpreterClient posts transcript only and parses schemaVersion, but the inspected validator does not enforce that version. Its scenario parser drops unknown evidence/ranking enum strings through mapNotNull; it rejects unknown access policy. MainActivity routes known actions and displays schemaVersion. Consequently “old client ignores unknown fields” is NOT proof of safe semantic forward compatibility. Do not introduce new safety requirements/enums through that old parser. Existing local fuel mandatory floor and empty reachability policy preserve current safe-block behavior; do not claim all future malformed schemas are already rejected.

Current ScenarioEvidenceRecord has no backend deployment epoch/schema tuple; future provider-aware broker binding is an implementation gate, not present behavior. No current Android fuel provider capability discovery/client exists. iOS tree is a deferred foundation; no fuel wire parity established.

CI run 35595802898 SUCCESS at 7138306676d00def6a17add2ea9df08b2995ea6d: 359 backend PASS / 0 FAIL plus Android unit/build/upload. Comparison to baseline main changes docs only. Existing workflow path filters exclude docs-only commits.

AWS Core metadata only: Seoul asra-model-interpreter-dev UPDATE_COMPLETE, Lambda Active/Successful, configuration version $LATEST, aliases list empty. No provider endpoint is declared by current template. No secret values, logs, environment values or invocation inspected. G8 makes no code/Android/AWS changes.

## 2. Independent version domains

| Domain | Frozen identifier/rule |
|---|---|
| Existing model action/response | 1.3 at POST /v1/interpret; unchanged request, enums, required/null semantics, response and existing error behavior |
| Fuel transport namespace | POST /v1/fuel-source; distinct from model path and schema |
| Fuel discovery bootstrap | POST /v1/fuel-source/capabilities with capabilities.v1 envelope |
| Fuel operation wire | fuel-source.v1.0 initial exact identifier; independent of Android marketing version |
| Embedded evidence | Explicit per-family exact contract_version and schema artifact hash; G1 local and G2–G7 independent |
| Implementation | git SHA, package digest, published Lambda version and deployment_revision |
| Activation/control | Monotonically advancing rollout_epoch, flag_epoch, kill_epoch and profile epochs; rollback never decreases/reuses them |
| Persistent state | ledger_schema_version, replay_schema_version, state_machine_version, writer_epoch and minimum reader/writer requirements |
| Telemetry | meter_schema_version and diagnostic_schema_version; independent consumer compatibility |

Versions are opaque registered identifiers, not strings that can be parsed into “latest”. Numeric comparison of app versions, schema suffixes or Git SHA is not compatibility proof. The server registry lists exact certified version bundles; unknown identifier means unsupported. A provider payload must never be re-labelled model schema 1.3 or passed to the interpreter.

The proposed /v1/fuel-source path in G2/G7 remains; G8 adds the negotiation envelope without silently extending G7's strict device DTO. A later gateway validates the outer envelope and passes only the validated operation payload to a selected compatible G7 adapter. Existing offline v1 DTO/schema stays immutable. No adapter may drop a safety-critical field or translate ADMIT_SIMULATED into permission.

## 3. Bootstrap capability negotiation

Use authenticated POST discovery, no location/transcript/station/route fields. Current v0.5.x clients do not call it and require no new fields on /v1/interpret.

Discovery request: capabilities_version=capabilities.v1; client_supported_versions as a bounded nonempty list of exact fuel wire identifiers; client_supported_bundles as a bounded map from bundle ID to exact evidence-family versions; platform, app_version, build_id, local_broker_contract_version, random nonce and session context. Declared version/build is compatibility metadata, not authentication. Identity/env/account scope comes from verified auth/config, never a client-supplied provider account.

Server response: capabilities_version, echoed nonce/context, server_supported_versions, certified bundle descriptors with required capability/evidence versions, selected_version/selected_bundle or null, negotiation_status, feature_state, deployment_revision, rollout_epoch, capability_revision, env/account-scope alias, issued_at/expires_at plus qualified clock policy and safe reasons. No secrets, provider accounts, internal URLs or station data. execution_authorized=false always; “supported” means parse/serialize support, not live source evidence or access.

Selection algorithm:
1. Validate bootstrap shape/version and auth/scope before provider work.
2. Intersect client's exact supported versions/bundles with server's certified list and client-build allow-list.
3. Choose using a versioned server preference list, not lexicographic/numeric maximum; client validates selection was explicitly offered and locally implemented.
4. No complete common bundle → selected=null, INCOMPATIBLE; no provider work, spend reservation or auto-upgrade/downgrade.
5. A compatible bundle with feature_state=DISABLED is valid discovery, not an enabled feature.
6. Bind selection to session, deployment/rollout/capability/profile epochs and expiry in an opaque server-verifiable negotiation handle. Handle is not an execution token and must not contain location.
7. Operation request must echo selected version/bundle, handle, expected deployment_revision/rollout_epoch/capability_revision, context generation and G7 idempotency nonce with its typed payload. Server rechecks current control state before reservation/dispatch.

Discovery advertises only applicable certified bundles. Unknown extra advertised version strings can be ignored as offers, never selected; unknown required capability in a selected bundle rejects the whole bundle. Server cannot automatically enable a capability the client did not explicitly offer/implement. Mandatory evidence cannot be negotiated away to create an intersection.

Unknown bootstrap version: bounded fixed error format if possible, no negotiation guessing. Bootstrap v1 itself is frozen; incompatible bootstrap changes need a separate versioned discovery namespace. Do not auto-follow provider/base URLs in discovery.

## 4. Wire envelope and strict evolution

Operation request: wire_version, bundle_id, negotiation_handle, expected deployment/rollout/capability tuple, context_generation, idempotency_nonce, operation_payload. Exact operation payload is validated under its declared G7-compatible DTO version. Reject unrecognized request properties at every semantic level, including credential/URL/policy fields. Bounds are explicit in the future schema; missing limit configuration fails closed.

Operation response: wire_version, bundle_id, logical_request_id, echoed context/nonce commitment, deployment_revision, rollout_epoch, capability_revision, response_generation, profile_epoch_refs, outcome, evidence schema references/typed results, coverage, typed error/null and metadata_extensions. No execution action or authorization. Binding tuple is validated before evidence decode or display. Every response must use the exact negotiated writer schema; 200 alone is not success.

| Change | Contract rule |
|---|---|
| New optional semantic field | New exact schema identifier (at least minor) and certified serializer; never emit to old exact-version reader |
| New required field, field removal/rename/type/unit/null/default/meaning change | Breaking schema major; new certified bundle, and /v2/fuel-source for breaking transport envelope |
| New outcome/status/evidence/operation enum value | Breaking for old exact schema; cannot append under same version or map unknown to success |
| New safety constraint or mandatory evidence | Breaking semantics; cannot hide in optional extension or strip for old clients |
| Tightened range/validation requirement | Compatibility review; if previously valid traffic changes meaning/acceptance, new version/bundle and explicit retirement policy |
| Harmless prose/docs/internal refactor | No wire version change if canonical contract/hash unchanged; deployment revision still changes |
| Optional diagnostic extension | Only inside metadata_extensions under predeclared bounded data-only extension grammar; ignore for safety/authority/ranking/accounting |
| Unknown response field outside extension container | Reject complete result, invalidate pending fuel bundle |
| Unknown extension with critical=true or execution/policy semantics | Reject; extensions cannot carry critical semantics |
| Old serializer projection | Explicit tested per-version serializer only; cannot drop requirements, unknown costs or evidence to claim compatibility |

metadata_extensions starts empty; adding an entry is allowed without semantic change only if registered as nonessential non-PII diagnostics, bounded by frozen grammar, and old readers ignore it without logging raw values. Capability extensions cannot grant rights or activate features. Existing G2–G7 additionalProperties=false schemas are not relaxed by this new container.

Known explicit unsupported feature remains unavailable. Unknown optional meter data has different accounting rules in section 12; never reuse diagnostic “ignore” for monetary liabilities. A model schema 1.4 is NOT created or approved here. If needed later, design it independently with new parser/validator gates and an explicit old 1.3 serializer; never overwrite 1.3 in place.

## 5. HTTP and unavailable semantics

Keep /v1/interpret current status/error behavior unchanged. New fuel API uses versioned typed errors; missing/non-JSON/oversized/unknown error envelopes become local PROVIDER_FLOW_UNAVAILABLE, not station evidence.

| Status/situation | New fuel interpretation | Client rule |
|---|---|---|
| 200 discovery, DISABLED | Server understands bundle but flow disabled | Do not call provider or open confirmation |
| 200 operation | Validate complete envelope, outcome, current tuple and each evidence schema | No implicit VERIFIED |
| 400 | Malformed/unknown request shape | Stop; no guessing newest schema |
| 401/403 | Missing auth or denied scope/purpose/client allow-list | No credential bypass, no station assertion |
| 404 absent path | Provider API unavailable/possibly undisclosed | Keep existing model/toilet/local fuel behavior; no closed/unreachable claim |
| 410 retired endpoint/version | Endpoint/version deliberately retired | Invalidate capability/pending evidence; no alternate URL guessing |
| 409 VERSION_UNSUPPORTED / NEGOTIATION_STALE / EPOCH_MISMATCH | Application version/context conflict | Rediscover once under bounded policy when allowed; never auto-dispatch |
| 426 encountered | Protocol upgrade requirement, not ordinary JSON schema bump | Fail closed; no automatic protocol downgrade/upgrade or app installation |
| 429 | Admission/quota throttled | G7 quota/circuit rules; no retry storm |
| 503 PROVIDER_DISABLED / LEDGER_INCOMPATIBLE / CONTROL_UNAVAILABLE | Backend cannot admit fuel flow | No station-negative evidence; preserve navigation |
| Other 5xx/network/timeout | Indeterminate flow failure; attempt may exist | Keep same idempotency identity for status, preserve uncertain accounting |

426 is reserved for actual protocol upgrade with required Upgrade header, per [RFC 9110](https://www.rfc-editor.org/rfc/rfc9110.html#section-15.5.22); schema incompatibility uses the ASRA 409 error above. 404/410 concern the endpoint representation, not station existence. Client UI wording must distinguish “주유소 정보를 확인할 수 없음” from “주유소가 닫힘/도달 불가”.

Do not periodically probe absent/retired endpoints or degrade cheapest to nearest. Existing old clients never need fuel endpoint availability to interpret commands. A new client receiving an old server response with no G8 envelope cannot repurpose it as fuel evidence.

## 6. Capability cache, client lifecycle and flags

Capabilities are request/session memory hints, not durable permissions. Require qualified expiry/clock mapping and current epoch for every use; no numeric TTL approved. Cache partition: exact backend origin/environment/auth realm and account-scope alias, principal/session, platform/app build, local broker version and offered version set. No cross-env/account/app cache reuse. no-store HTTP responses by default. At expiry, unknown clock, logout or mismatch discard. Cached compatible/enabled state alone cannot authorize dispatch or local execution; server always rechecks flags/rights/epochs.

App downgrade/version/build change, reinstall, new session, restore-from-backup, process restart or lost clock continuity → discard capability handles, raw fuel responses, pending proposals and consent; negotiate fresh. Do not migrate old evidence to new app with inferred defaults. Client reset never resets server account quota/replay; previous uncertain attempts remain held. Reuse a valid idempotency/status identity only through authenticated server recovery, not local nonce reuse after reinstall. Provider-aware client must treat the endpoint as optional and leave original local navigation intact.

Flags are server-owned, versioned and default OFF on missing/unreadable/unknown config. Scope tuple: environment + provider account/entitlement epoch + product/operation + wire bundle + certified platform/build + cohort. No DEV flag inheritance to beta/production, no account-wide wildcard implied by one successful test. app_version string alone is spoofable; auth/app assurance from G7 is independent.

Layered switches: provider_flow, provider_operation, evidence_family, recommendation, confirmation, navigation. All OFF now; enabling transport never enables evidence qualification or any execution switch. Discovery may advertise implemented-but-disabled capabilities with execution_authorized=false. Flags are not rights/entitlement/calibration evidence.

Kill switch is separate from deploy artifact and read through a fail-closed authoritative control record at admission and dispatch. Advance kill/control epoch, block new dispatches, invalidate negotiation/proposals. A stale warm worker must fail its dispatch fence; inability to read state denies. Already sent requests may finish and consume quota; do not claim instantaneous cancellation. Local client execution cannot rely on an indefinitely cached kill state; final execution/revocation protocol remains a separate OPEN gate (section 10).

## 7. Deployment identity, mixed workers and canary

Future provider deployment uses immutable published Lambda versions behind an alias, with deployment_revision mapped to package digest, function version and manifest. API integration targets alias/qualified version, never $LATEST. Alias name is mutable and therefore not sufficient evidence identity. Existing model Lambda is not retrofitted in this Work.

Official AWS references: [published versions](https://docs.aws.amazon.com/lambda/latest/dg/configuration-versions.html) preserve code and most configuration, while runtime management can update runtime versions; manifest must include runtime-management policy. [Aliases](https://docs.aws.amazon.com/lambda/latest/dg/configuration-aliases.html) can move between versions. [Weighted aliases](https://docs.aws.amazon.com/lambda/latest/dg/configuring-alias-routing.html) distribute requests probabilistically; they do not promise session affinity.

Selected first canary strategy: explicit DEV test cohort routed to a dedicated qualified provider revision, not random per-request weighted rollout. Cohort routing is server/auth-controlled. One logical request, comparison cohort and evidence bundle pins one deployment revision/rollout epoch/schema bundle. If a worker cannot serve it, return EPOCH_MISMATCH before new spend. Do not splice discovery/details/baseline/via responses across revisions.

A later weighted alias is admissible only if both revisions share exact certified wire/ledger reader-writer semantics, respect same account fences and no duplicate upstream shadow calls. Different worker revision still invalidates/pins bundles per this contract; routing must prevent negotiation livelock. No live A/B duplication to “compare” results without separately reserved quota/rights/privacy approval.

rollout_epoch advances on every cutover/rollback even when code digest returns to old value. Old deployment responses arriving after advancement are historical only. Never infer newer from a string or accept lower epoch after a rollback. Region/account control origin is authenticated; untrusted server headers alone cannot establish authority.

## 8. Rollout prerequisites and rollback runbook contract

Stages: OFFLINE_ONLY → DEV_DEPLOYED_DISABLED → DEV_SYNTHETIC_COHORT → DEV_LIVE_LIMITED (only after all applicable live gates) → separately reviewed BETA → separately reviewed PRODUCTION. Each transition explicit; CI PASS/discovery success/flag change cannot promote another stage. This Work remains OFFLINE_ONLY.

DEV deployment prerequisite: immutable manifests, preserved model 1.3 golden tests, disabled defaults, ledger/replay compatibility, auth/privacy controls, rollback target and retained resources, budget/telemetry consumer compatibility, no live key required for disabled stub. DEV live additionally requires all operation-specific G1–G7 gates, actual entitlement/rights/cost, calibrated evidence and local broker tests. Beta/production require production auth, legal notices, real-device evidence and release gates; a DEV token is insufficient. iOS remains deferred until planned catch-up/parity.

Canary admission needs a named cohort, manifest-pinned versions, maximum authorized cost/quota, start/stop conditions, compatible durable readers/writers and verified model/toilet regression. Canary percentage, soak duration, error thresholds and budgets are not invented; they require a recorded approved plan. Any integrity/privacy leak, unexpected dispatch/execution, lost quota/replay state, wrong version serialization or change to existing navigation is a hard stop independent of statistical thresholds. Performance/availability regressions use approved baseline-derived thresholds.

Rollback:
1. Set fuel kill/dispatch switches OFF and advance control/rollout epoch using authoritative fencing; stop admitting work.
2. Classify in-flight attempts. Only proven never-dispatched reservations may be released; DISPATCH_COMMITTED/uncertain attempts stay counted and settle through a compatible settlement-only worker.
3. Invalidate capability handles, current evidence bundles, proposal/ranking/consent and provider result caches. Preserve source history only where licensed; do not publish old cached authorization.
4. Verify target binary can read current records/control/profile epochs and cannot reset counters. If incompatible, retain disabled compatibility facade/settlement worker; do not activate the old binary against unknown state.
5. Repoint provider alias to certified rollback target or disabled stub. Do not roll back/delete the ledger or restore pre-spend backup. Existing model/API route remains unchanged.
6. Verify old/new-client safe unavailable behavior, budget conservation, duplicate replay handling, no model/toilet regression and payload-free telemetry. Keep flow OFF until explicit re-admission.

“Immediate rollback” means the ability to promptly stop new fuel admission and switch to a safe disabled target; no promise of zero-time revocation or safe immediate resumption with an arbitrarily old binary. Code rollback does not undo provider charges, data sent, revocations, retention obligations or in-flight effects. Existing KNSDK guidance must not be cancelled or replaced.

## 9. Durable ledger/replay compatibility and migration

G7 fake stores are fixtures, not existing DynamoDB data. Future persisted records require strict typed headers:
record_kind, ledger/replay schema version, state_machine_version, min_reader/min_writer identifiers, writer_deployment_revision, writer_epoch/fence, stable account/window/request/attempt identity, rights/entitlement references, unit/currency semantics and immutable creation generation. No location/route/transcript. Existing offline objects must not be copied into production without validation.

Worker capability manifest lists exact readable, writable and settlement-only record/state-machine versions. Before admission, transactionally check current store/control schema epoch and account state. Unknown header/version/state/unit/currency or missing epoch → LEDGER_INCOMPATIBLE and freeze affected account budget; do not skip record, map to PLANNED, release or assume zero. An old worker must fail its condition if a new writer epoch takes over.

Stable provider-account/window budget identity MUST NOT include deploy revision/app version/credential rotation as a new independent budget. Replay dedup namespace spans deployments and negotiated schema changes. Bind canonical operation/body commitment/version/context under the logical request; same nonce with changed version/payload returns mismatch rather than dispatching again. New app session cannot launder old attempts into new spend.

Migration protocol:
- Expand supported readers/settlers first; keep old writer format until every allowed rollback target can safely read/settle it.
- Validate new typed format and lossless state/unit/identity mapping offline. No lossy downcast of unknown liabilities, profile revocation or critical fields.
- Stop new account admission, fence workers and reconcile counts before schema writer cutover.
- In-flight RESERVED/DISPATCH_COMMITTED/uncertain records are **not rewritten in place** in the initial policy. Drain/settle compatible old format; uncertain records remain held in old format behind compatibility reader/settler. Never wait for an uncertain record and then delete it as “expired”.
- Terminal-record copy/transform is permitted only with deterministic one-to-one identity, immutable migration ID, source+target reconciliation, account counter conservation, idempotent transaction/checkpoint and tested rollback reader. No double charging/refund when both representations exist; one authoritative record/fence.
- If any account still needs an unsupported active/uncertain format, keep that account OFF and old settlement path available. Do not reset it to migrate.
- Retire old readers only after replay horizons, unresolved liabilities and rollback retention requirements are explicitly cleared. Restore-from-backup cannot reduce spent/uncertain counters; reconciliation required before any reactivation.

[DynamoDB transactions](https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/transaction-apis.html) are a future mechanism, not a proof the fake store is durable. Application idempotency must outlive service retry-token windows. Table retention/replacement guards are required; [CloudFormation DeletionPolicy](https://docs.aws.amazon.com/AWSCloudFormation/latest/TemplateReference/aws-attribute-deletionpolicy.html) alone is not a complete backup/replacement/rollback strategy.

Rights/entitlement/profile schema and epochs are independently checked. Rolling code back never restores revoked rights, old secret epoch, older quota allocation or stale calibration. Supported historical profile reference may be used only to settle an existing attempt, not admit new work.

## 10. Evidence, broker and consent invalidation

Each future local provider evidence bundle binds:
environment/account scope; app build/local broker version; wire/evidence bundle versions and schema hashes; deployment_revision/rollout_epoch/capability_revision/response_generation; request/session/context/nonce; rights/entitlement/credential-policy epochs; G1 range/report/calibration, G3 NOW/ARRIVAL/window, G4 station/incarnation/entrance/approach, G5 price/basis/coverage, G6 origin/route/baseline/via/traffic/options; local ranking/proposal/consent revisions and all source/clock deadlines.

Backend change, rollout rollback, profile revocation, app downgrade, negotiation refresh or any relevant G1–G6 revision change invalidates pending provider-dependent proposal AND consent. Identical amounts/totals/JSON payload with a different generation/version still requires reevaluation and a new explicit local confirmation. Source observations may remain historical; cached VERIFIED labels are not portable authorization. No “same station so old yes still counts”.

Local broker must validate whole selected bundle and mandatory floor before using records; unknown required enum/version blocks the bundle, never silently drops the requirement. Independent harmless optional diagnostics cannot affect eligibility. Existing old broker has no such binding; new provider evidence must not be injected into it until a later tested adapter exists.

Before future KNSDK execution: fresh authenticated control/epoch recheck, all evidence/revision/deadline checks and local atomic compare-and-apply under the G6 execution contract. A remote control read followed by offline execution is not globally atomic: rollback can occur between them. A bounded, revocable execution permit/serialization policy and its network/race behavior remain OPEN; no lease duration or instantaneous revocation guarantee invented. Until that protocol and local SDK mutation evidence are qualified, confirmation/navigation remain disabled even for a compatible client. G8 cannot retrofit cancellation into old apps and does not interrupt already-running guidance.

## 11. Client/server compatibility matrix

“Old” is an exact certified build/source fixture, not every v0.5.x binary. Preserve documented physical evidence; missing archived build/provenance remains a release gate.

| Client | Server/state | Required behavior / evidence status |
|---|---|---|
| Toilet v0.5.9 historical cohort | Existing model or future provider added separately | Existing 1.3 behavior and explicit confirmation unchanged; provider never forced |
| FUEL-01 v0.5.10 | Provider absent/disabled/new version | Local report/readback/revision behavior preserved; no new fuel authorization |
| FUEL-02 v0.5.11 / code 40 | Provider absent/disabled/new version | Empty registry, UNKNOWN reachability, blocked execution remain; no discovery required |
| Any older/unqualified Android build | New provider server | No allow-list entry, no provider activation; model legacy contract preserved where historically supported |
| Future provider-aware Android | Old server, 404/410 or disabled | Bounded unavailable, no retry loop, no station-negative claim, no navigation mutation |
| Future provider-aware Android | New server with no common exact bundle | Incompatible and blocked; never assume latest |
| Future provider-aware Android | Matching server, flags OFF | Capability support only; no dispatch/execution |
| Future provider-aware Android | Matching server, all hypothetical gates closed | Only explicit scoped flow; local evidence/consent gates still independent |
| Newer client | Rollback server lacking its version/state reader | Safe unavailable; do not downcast evidence or erase replay |
| Downgraded/reinstalled/restarted client | Any server | Fresh session/discovery, no restored consent; account budgets preserved |
| Current iOS foundation | Any provider server | No fuel capability claimed/activated; parity not PASS |
| Future iOS catch-up | Matching/older/newer/rollback/mixed server | Same golden schemas, mandatory evidence and invalidation rules; platform/build allow-list independent of Android |
| Android+iOS share account | Same provider quota | One parent budget/replay policy, no platform-based duplicated allowance |

Golden fixture provenance must record exact Git commit/blob hashes, app versionCode/versionName or iOS build, schema hashes and expected parser/planner outcome. Synthetic legacy parser snapshots are labelled emulations and cannot replace actual Android decoder tests or physical APK regression. Historical APK identity/tests need reconciliation before live compatibility certification; do not assert v0.5.9 behaves exactly like current v0.5.11.

## 12. Telemetry and old consumers

Keep existing model_call/model_interpretation telemetry unchanged. New fuel meters use a separate versioned stream/category and bounded payload-free diagnostic shape. G7 log redaction remains absolute across all versions; schema failures must not log the offending raw body, token, station, address or coordinates.

Meter contract includes event ID, attempt/logical ID, account scope alias, writer revision, schema version, immutable endpoint/unit/currency/tariff identifiers and known/uncertain amounts. Old dashboards receive only an explicit tested projection whose totals remain complete. A new optional nonmonetary diagnostic field may be ignored in its approved extension container. Unknown price component/unit/currency/billing-status/new meter schema → accounting INCOMPLETE/UNKNOWN, no zero substitution or apparently complete old total.

Consumer reader manifest must be compatible before a producer emits its new meter format. If not, preserve the existing durable attempt journal, stop new live admission and quarantine only validated payload-free metadata with bounded reasons; never dump arbitrary unknown JSON to logs/storage. Deduplicate immutable event IDs across versions and replays. Rollback retains a compatible consumer/settler until newer events reconcile; old dashboard availability is not permission to discard spend. Cost alerts and kill switches cannot depend on an old dashboard silently ignoring fields.

## 13. CI and deployment evidence

Existing CI already runs Node tests, Android unit tests and debug build; G8 does not change it here. Next offline suite uses no AWS/provider credentials. Required contract CI gates before later deployment:
- schema validation for exact request/response/error/bootstrap/manifest versions; strict required/null/enum/extension rules;
- golden model 1.3 NAVIGATE_TO/RESOLVE_SCENARIO/UNSUPPORTED plus usage/error fixtures; shared schema and current Android parser/planner behavior pinned;
- current and archived Android compatibility fixtures, including unknown enum filtering as a regression warning; never widen server 1.3 because a parser tolerates it;
- forward-failure tests, old/new serializers, no shared model/provider payload path;
- rolling worker/replay/quota interleavings, migration/rollback/counter conservation and cold-start simulations;
- disabled flags, cross-scope cache rejection and revision/consent invalidation;
- payload-free telemetry and old-consumer unknown-cost behavior.
Offline simulation PASS is not AWS alias routing, DynamoDB concurrency, auth, real-device or iOS parity proof.

Deployment manifest (nonsecret, later artifact) must contain source SHA/tree, artifact digest, schema/bundle hashes, endpoint map, client build allow-list, published function/alias mapping, runtime+management version, region/environment, read/write/settlement compatibility sets, state/control/profile epochs, migration plan ID, rollback target+proof, CI runs/fixtures, IAM/resource diff, quota/cost/retention policy references and acceptance approvals. No secrets or precise user data. Git HEAD alone is not deployed evidence. Runtime /health must not be reinterpreted as provider readiness; provider readiness checks inspect disabled state separately.

## 14. Exact future AWS change classes and acceptance gates

No resource change is authorized now. Later proposed resources, all ASRA DEV-scoped, subject to G7 cost/security review:
- new provider Function and published Version(s), stable disabled/DEV Alias and restricted invoke permissions; separate package/runtime IAM role from model;
- a separate provider HTTP API with routes/integration for /v1/fuel-source and its capabilities path targeting provider alias, scoped auth and payload-free access settings. This selects isolation from the existing model API settings/URL; exact resource IDs belong to the later reviewed change set;
- one retained DynamoDB control ledger with schema/control/fence records, resource replacement protection and narrowly scoped access; no location store;
- provider Secrets Manager reference/secret only in a later separately authorized acquisition step; no need for live provider secret in disabled/synthetic deployment;
- separate bounded log group and compatible metrics/alarms; deployment artifacts/manifest storage with G7 retention/cost review;
- migration/settlement compatibility worker only if required by an approved migration, not a default new always-on service.

No NAT/static egress/EC2/RDS, new account/key, model schema bump, Android wiring or production resources. Future ChangeSet must prove no model endpoint/function mutation and no ledger replacement/destruction. Alias rollback alone cannot satisfy these checks.

| Gate | Required evidence |
|---|---|
| G8-W wire | Frozen strict schemas + exact serializers + model 1.3 preservation |
| G8-C client | Certified build matrix, archived golden provenance, future broker version validation |
| G8-N negotiation | Scoped authenticated version/bundle intersection, current capability/control checks |
| G8-F flags | OFF defaults, env/account/entitlement/build isolation, authoritative kill/fences |
| G8-L ledger | Reader/writer/settler manifests, lossless migration and counter/replay preservation |
| G8-R rollback | Tested disabled target, in-flight settlement, mixed-version and retained-state drills |
| G8-T telemetry | Version-aware cost consumers, no unknown-as-zero, no payload logs |
| G8-D deployment | Immutable manifest, exact reviewed resource diff, current CI and DEV-only staged plan |
| G8-X execution | Future local broker/atomic execution and remote revocation race protocol |
| G1–G7 | All applicable source/calibration/rights/privacy/auth/quota/cost gates still OPEN |

None closes by this design commit. Offline G8 work is allowed; live deployment/activation/execution remains blocked.

## 15. Synthetic compatibility matrix — PLANNED / NOT EXECUTED

Each case asserts dispatch_allowed=false and execution_authorized=false in the selected offline slice. Positive cases mean simulated compatibility only.

| ID | Case | Expected |
|---|---|---|
| G8-T01 | Legacy model 1.3 NAVIGATE_TO golden | Unchanged schema/serializer |
| G8-T02 | Legacy scenario/toilet golden | No new provider enums/fields |
| G8-T03 | Legacy UNSUPPORTED/usage/error golden | Existing model contract preserved |
| G8-T04 | Provider schema sent on interpret path | Reject design adapter; no conflation |
| G8-T05 | Missing client_supported_versions | No implicit latest |
| G8-T06 | Exact common bundle | Select registry preference, not highest string |
| G8-T07 | No common version | INCOMPATIBLE; no reservation |
| G8-T08 | Common wire but missing evidence family | Reject whole bundle |
| G8-T09 | Server selects unoffered version | Client rejects |
| G8-T10 | Unknown bootstrap version | No parsing fallback |
| G8-T11 | Unknown advertised extra version | Ignore offer, never select |
| G8-T12 | Unknown required capability | Reject selected bundle |
| G8-T13 | Supported but feature disabled | Discovery is not activation |
| G8-T14 | Client build not allow-listed | No provider flow |
| G8-T15 | Spoofed build metadata without auth | No authorization |
| G8-T16 | Wrong environment/account handle | Reject |
| G8-T17 | Expired/missing freshness policy capability | No enablement |
| G8-T18 | Cache across build/platform/session | Reject partition mismatch |
| G8-T19 | Stale capability after rollback | Invalidate and renegotiate |
| G8-T20 | Opaque handle used as execution token | Reject |
| G8-T21 | Unknown request top-level field | Reject |
| G8-T22 | Unknown response semantic field | Reject complete result |
| G8-T23 | Approved harmless metadata extension | Ignore safely without logging |
| G8-T24 | Critical field in extension | Reject |
| G8-T25 | New required field same version | Breaking-change check fails |
| G8-T26 | Enum growth under old writer version | Compatibility check fails |
| G8-T27 | Changed unit/null/default meaning | Breaking-change check fails |
| G8-T28 | Explicit old serializer drops safety requirement | Reject projection |
| G8-T29 | Internal-only refactor | Wire unchanged; deployment tuple changes |
| G8-T30 | Absent provider endpoint 404 | Flow unavailable, not station closed |
| G8-T31 | Retired endpoint 410 | Invalidate; no guessed URL |
| G8-T32 | Disabled endpoint 503 | No station-unreachable evidence |
| G8-T33 | 409 negotiation/epoch mismatch | Bounded rediscovery; no automatic dispatch |
| G8-T34 | 426 received | Stop; no protocol or schema guessing |
| G8-T35 | 5xx/timeout after possible attempt | Preserve uncertain spend/idempotency |
| G8-T36 | Malformed/HTML/error envelope | Bounded unavailable; no raw log |
| G8-T37 | Missing flag/control read failure | OFF |
| G8-T38 | DEV flag seen in beta/production | Reject |
| G8-T39 | Another account entitlement flag | Reject |
| G8-T40 | Transport flag ON alone | Evidence/execution still blocked |
| G8-T41 | Kill switch with stale warm worker | Dispatch fence rejects |
| G8-T42 | Already-sent call after kill | Settle/hold; no refund or cancellation claim |
| G8-T43 | Unqualified $LATEST/alias-only identity | Manifest rejected |
| G8-T44 | Same wire different deployment responses | Do not splice evidence bundle |
| G8-T45 | Mixed baseline/via generations | Reject comparison |
| G8-T46 | Probabilistic canary without affinity contract | Cannot promise session pinning |
| G8-T47 | New response after rollback | Reject retired epoch |
| G8-T48 | Rollback same old binary digest | New rollout epoch still invalidates |
| G8-T49 | Rollback compatible target | State retained; disabled verification first |
| G8-T50 | Rollback target cannot read current ledger | Stay OFF/settlement-only facade |
| G8-T51 | Rollback restoring pre-spend snapshot | Forbidden |
| G8-T52 | Delete/recreate table on rollback | Forbidden |
| G8-T53 | Unknown ledger schema/header/state | Freeze affected budget |
| G8-T54 | New worker reads supported old attempt | Exact certified state semantics |
| G8-T55 | Old worker writes after epoch change | Conditional fence rejects |
| G8-T56 | Deployment revision creates new budget key | Reject duplicated allowance |
| G8-T57 | Credential rotation creates new budget | Reject |
| G8-T58 | Replay same nonce across versions | Dedup or mismatch, never new dispatch |
| G8-T59 | New schema same nonce different commitment | REQUEST_MISMATCH |
| G8-T60 | In-flight record rewritten by migration | Forbidden initial policy |
| G8-T61 | Reserved undispatched release | Only fenced proof permits release |
| G8-T62 | DISPATCH_COMMITTED/uncertain migration | Hold/compatible settle, no rewrite/refund |
| G8-T63 | Terminal migration one-to-one | Conserve counters and attempt identities |
| G8-T64 | Dual representations duplicate settlement | No double refund/debit |
| G8-T65 | Migration interrupted/restarted | Idempotent checkpoint, no count loss |
| G8-T66 | Rolled-back rights/profile epoch | Revocation persists |
| G8-T67 | Unknown G1/G3/G4/G5/G6 version | No broker admission (parameterized) |
| G8-T68 | Backend revision changes proposal | Invalidate proposal/ranking |
| G8-T69 | Backend generation changes consent | Require new confirmation even same payload |
| G8-T70 | Current Android unknown enum filtering fixture | Record actual behavior; server must not widen 1.3 |
| G8-T71 | v0.5.10 report revision fixture | Preserve input/readback safe block |
| G8-T72 | v0.5.11 empty registry fixture | UNKNOWN reachability; no provider activation |
| G8-T73 | Future client vs old server | Safe unavailable; no model/toilet regression |
| G8-T74 | Client downgrade/reinstall/process restart | Discard capability/evidence/consent; budgets persist |
| G8-T75 | Future iOS same wire vectors | Identical fail-closed rules, parity still pending |
| G8-T76 | Unknown meter nonmonetary extension | Safe ignore only approved extension |
| G8-T77 | Unknown cost component/unit/schema | INCOMPLETE/UNKNOWN; never zero |
| G8-T78 | Old telemetry consumer under new producer | Block unsupported production emission/admission |
| G8-T79 | Privacy canaries in version/error paths | No payload/secret/location logs |
| G8-T80 | All-default offline configuration | No live dispatch/execution; prior suites preserved |

## 16. One minimum Sol offline slice

**FUEL-G8-A — pure deployment/wire compatibility evaluator + non-model schema + G8-T01..G8-T80.** Suggested files:

- `backend/src/providers/deployment-compatibility-contract.mjs`: exact negotiation/bundle selection, strict envelope/evolution checks, scoped capabilities/flag decisions, manifest/reader-writer compatibility, rollback/migration-plan validation and revision invalidation; injected fake clocks/control/ledger snapshots only.
- `shared/contracts/fuel-deployment-compatibility.schema.json`: offline compatibility decisions/manifests and synthetic envelope descriptors, explicitly separate from existing model 1.3 and G7 DTO.
- `backend/test/deployment-compatibility-contract.test.mjs` and synthetic golden fixtures under `backend/test/fixtures/fuel-compatibility/`: 80 cases and parameterized variants, immutable legacy schema/blob provenance.

Preserve all prior executable schemas/tests and empty live registries. Live flags false, dispatch_allowed=false, execution_authorized=false regardless of simulated compatible result. No actual server endpoint, Android/iOS decoder, AWS adapter, migration job, secret resolver, live auth, rollout flag service or deployment workflow change. Do not modify old model parser to make fixtures pass or label a JS emulator Android physical verification.

Run existing Node+Android CI after that implementation. If historical decoder provenance cannot be obtained, label that matrix row OPEN rather than invent an APK/parser. Offline fixture validation can proceed and must not claim G8-C/G8-X live acceptance. CURRENT_HANDOFF contains the only active NEXT EXACT TASK; stop this design Work after its docs commit.

## 17. FUEL-G8-A implementation verification

The authorized offline deployment/wire compatibility slice is implemented without endpoint registration or cloud deployment.

Executable artifacts:
- `backend/src/providers/deployment-compatibility-contract.mjs`,
- `backend/test/deployment-compatibility-contract.test.mjs`,
- `shared/contracts/fuel-deployment-compatibility.schema.json`,
- synthetic fixtures under `backend/test/fixtures/fuel-compatibility/`.

The evaluator preserves Model Interpreter schema 1.3 as a separate version domain, implements exact bundle negotiation, strict envelope/evolution rules, scoped flags, capability-cache invalidation, manifest/deployment qualification, rollback/state conservation, ledger/replay compatibility, migration fencing, evidence/consent invalidation, client lifecycle reset and telemetry-consumer compatibility. It always leaves dispatch_allowed=false and execution_authorized=false.

Fixture provenance is intentionally bounded:
- model 1.3 goldens are synthetic contract fixtures,
- current Android parser behavior is a source emulation, not archived APK/physical proof,
- prior FUEL-01/FUEL-02 physical behavior is summarized from existing closed evidence.

G8-T01..G8-T80 are executable. Final CI run `35605214142` passed:
- 439 backend tests / 439 pass / 0 fail,
- all existing Android unit regressions,
- Android debug build/upload.

This closes **FUEL-G8-A offline engineering only**. G8-W/C/N/F/L/R/T/D/X remain OPEN and no live deployment/activation compatibility is claimed.

## 18. D-041 applicability-policy offline compatibility verification — 2026-09-21

The new `fuel-operating-applicability.v1` decision contract is implemented only as an offline certified-policy candidate. It is not registered as a live negotiated bundle, Android broker contract, server feature flag or provider endpoint.

The implementation fails closed on unknown policy/client support or absent controls, keeps explicit operating requirements additive, binds disclosure and confirmation to generation/revisions, invalidates on restart or relevant input/route/identity/operating/policy/backend change, and keeps every result `execution_authorized=false`. Qualified closures/conflicts are never downgraded to optional UNKNOWN. Price/POI/route evidence cannot be promoted to operating evidence.

GitHub Actions run `35616843404` succeeded at `0db97f9057b04fc828ef27289d64b730b00a5aa3`: backend **461 PASS / 0 FAIL**, Android unit PASS and debug build/upload PASS. G8-C/X remain OPEN because no Android runtime adapter, physical disclosure/confirmation test, authenticated negotiation, feature activation or execution-race protocol exists. All live flags/registries remain OFF.


