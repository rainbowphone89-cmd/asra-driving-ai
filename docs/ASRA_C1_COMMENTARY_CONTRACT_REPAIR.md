## Governing C1 final evidence reconciliation / closeout — 2026-10-09 KST

**A — ASRA-C1 OVERALL PASS BOUNDED. ASRA-C1 = PASS bounded.**
**C2 = NOT STARTED. Production activation = NO. V1 complete = NO.**
Closeout only; STOP. No further executable task or successor slice is started.

Reviewed exact main `56136ff267a73e6ab8a7d7076508abe29becb8e0`, tree
`82d723a6fb4e582f5430ce25574757fefa2dbc7e`. This additive decision
supersedes earlier C1-only PENDING / overall NOT ATTESTED statements below and
in the historical implementation/architecture/status text. It preserves their
original dated evidence, failures and limitations; it does not change past
measurements or upgrade unrelated navigation/map/iOS acceptance.

### Decision and evidence standard

The C1 acceptance condition is a bounded parked-device foreground conversation:
conversation home, server-owned credential, first greeting, natural Korean,
five-plus turns with session context and real interruption, truthful unavailable
capability handling, bounded admission and explicit close, with no C1 dispatch
to tools/navigation/KNSDK. It does not require all evidence to be collected in
one newly repeated session, an implementation of weather/navigation, or a
persistent sideband supervisor under the governing C1 lifecycle override.

**Structural non-reachability plus existing physical observations satisfies the
no-navigation/KNSDK-dispatch condition for this frozen C1 conversation path.**
Counter absence is a measurement limitation, not a remaining bounded C1 blocker:
the actual code paths have no navigation action sink and the user observed the
conversation-only home. Tests alone are not treated as physical voice evidence,
and absence of visible navigation alone is not treated as proof of absent SDK
calls; the source-path review is the decisive additional evidence.

| Evidence | Finding / acceptance contribution |
| --- | --- |
| Original physical C1, retained original APK | User confirms no map on default home, actual connection/first greeting/natural Korean, five-plus user turns, remembered earlier content, real barge-in and memory after interruption, explicit end and no crash/ANR. Retained metadata: CONFIRMED / explicit_close / 130 seconds client-reported usage / CLOSED. |
| Original unsupported weather failure | Retained as historical failure: “잠시만” followed by silence. It is not rewritten into an original-smoke PASS. |
| Separate repair physical C1 | Existing scoped repair PASS preserved: heard truthful weather-unavailable reply, changed topic, heard continued conversation, no silence/error; one admission and one started event, CONFIRMED explicit close, 24 seconds client-reported usage, admission/local stop bounds PASS and original item unchanged. |
| Frozen Android provenance | Retained original build 1afa17a8f80fd14cea03b6e0ee39465fb1931dbf to repair APK source e55fa658e02749502b31c967d4bf6a12a97589ac changes only NativeLiveMedia.unavailable on Android. Greeting, conversation UI/session/context/interruption/media/lifecycle/navigation isolation stay unchanged. From e55 to reviewed main, Android inputs have no changes. Original multi-turn/interruption evidence therefore remains applicable; it is not claimed to have been repeated in the short repair session. |
| Current source / deterministic contracts | Native unavailable result uses session.commentary.append with unchanged opaque delegation ID; exact Live allowlist includes commentary, greeting instructions append and close; greeting remains session.instructions.append. Permission, foreground ownership, generation gates, duration/idle/close, network failure/reconnect bounds, auth/admission and finalization are covered by existing tests. |
| Build / CI / custody | Accepted exact e55 Windows signed APK and signature/package/install/hash readbacks; CI 37910860670 model contracts 526/526, Windows bridge parse/signer parser, full Android unit and debug build PASS. Overall CI FAIL remains upload-only CreateArtifact storage quota exceeded; no CI rerun for quota. |

### Navigation / KNSDK structural review at the reviewed source

| Reviewed source/test | Precise conclusion and limit |
| --- | --- |
| AndroidManifest.xml | Normal MAIN/LAUNCHER is ConversationActivity. MainActivity is a separate non-exported legacy activity; default launch does not enter it. |
| ConversationHomeTest.C1_A01_defaultHomeIsConversationWithoutMap | Robolectric constructs the actual activity with KNApplication, verifies ASRA_CONVERSATION_HOME, recursively rejects KNNavi views and asserts navigationInstalled is false. This is deterministic home/isolation evidence, not a physical SDK counter. The companion test rejects legacy SpeechRecognizer/TextToSpeech fields. |
| ConversationSessionTest.C1_A15_navigationUtteranceHasOnlyCaptionEffect | A navigation utterance is passed through transcript handling without an extra broker create, media close or finalization. Actual ConversationSession.transcript only updates bounded captions and the observer; its Media/Broker interfaces and class contain no navigation/KNSDK action hook. This fixture test is corroboration, not an end-to-end action-count measurement. |
| ConversationActivity actual input/output path | Transcript deltas call session.transcript and render TextViews/orb. session.delegation.created forwards only the delegation ID to session.unavailable; it cannot dispatch model tool arguments or destinations. Other handled events concern start/audio/usage/close/error; unknown events are ignored. The only HTTP invocations are /v1/live/session and /v1/live/session/finish; there is no legacy interpreter/action route or SDK invocation. |
| NativeLiveMedia / ConversationSession | Audio uses native WebRTC. Delegation handling emits the fixed unavailable commentary and does not search, query GPS/weather or execute navigation. State/generation, close and lifecycle callbacks operate on media and Live accounting, not KNSDK. |
| KNApplication and legacy MainActivity | navigationInstalled initially false; no Application startup KNSDK install. KNSDK.install is lazy inside installForLegacyNavigation, called by legacy MainActivity.onCreate. ConversationActivity has no call to it. onTerminate forwards to KNSDK only if navigation was installed. |
| Explicit developer escape boundary | The title long-press handler refuses developer entry while session.active(). Outside an active conversation, an explicit long-press plus legacy-menu selection can enter MainActivity. That separate opt-in legacy mode is outside this C1 conversation acceptance. Do not claim app-wide non-reachability for every UI action or removal of legacy navigation. |

The accepted scope excludes intentional legacy developer-mode entry, prior
legacy-navigation scenarios, arbitrary platform/library internals and future
C2-C5 action bridges. Within the actual frozen C1 speech/transcript/delegation/
foreground-lifecycle path, there is no route to application navigation dispatch
or KNSDK installation/action. The original map-free-home observation and repair
unavailable-response observation are consistent with that isolation.

### Measurements and remaining limits — preserved, not fabricated

| Field / limit | Honest status |
| --- | --- |
| NAVIGATION_EXECUTION_COUNT | NOT_COLLECTED in original physical smoke; no measured value is asserted. |
| KNSDK_ACTION_COUNT | NOT_COLLECTED in original physical smoke; no measured value is asserted. |
| No C1 navigation/KNSDK action dispatch | ATTESTED_STRUCTURAL_NON_REACHABILITY within the above frozen conversation-path boundary, corroborated by deterministic tests and physical home/voice observations. This is not a measured counter result. |
| Delegation receipt/send/ack in physical trace | NOT_CAPTURED; source event-contract proof and heard unavailable behavior are separate. The precise original-silence causal execution and the event path producing the repair utterance are not upgraded into trace-attested facts. |
| Reported usage / billing | Original 130 seconds and repair 24 seconds are retained separately as client finalization evidence. They are not invoice reconciliation or an orphan-proof cost cap. |
| Physical coverage | Parked connected Android device and described foreground behaviors only; permission/network/expiry/lifecycle cases also have deterministic coverage, not newly claimed physical fault injection. No all-device/Bluetooth/iOS/driving/background/hotword/navigation-audio or production acceptance is added. |

**No additional unpaid evidence is required for this bounded C1 verdict; B is
not selected. No additional paid verification is permitted or performed.**
The former original weather failure is resolved for acceptance by the separately
verified minimal repair while the original evidence remains immutable.

### Preservation and terminal state

Repair identity `asra-c1-commentary-repair-20261009-v1` is **CONSUMED**;
original smoke identity/ledger/custody and repair row/markers/summaries stay
immutable. Keep the app force-stopped. Do not reopen/reconnect/relaunch, create
another GPT-Live session, clear/reset/reuse either ledger, rotate identities,
rerun deployment/installation/physical scripts or overwrite local evidence.
No tool/weather/location/navigation implementation is added.

Closeout writes only additive Markdown prefixes to ASRA_CURRENT_HANDOFF.md,
ASRA_TEST_STATUS.md and this C1 evidence document; all earlier bodies are retained
exactly. No source/test/script/config/workflow, AWS, device, CI or paid operation
is part of closeout. C2 is NOT STARTED and receives no implementation or spending
authorization from this PASS. Production activation NO; V1 complete NO. **STOP.**

---

# C1 spoken unavailable-result contract repair — 2026-10-09 KST

Verdict: contract repair gates accepted; exact e55 signed repair APK BUILD PASS.
Separate immutable server verification policy and strict DEV-only bridge implemented.
DEV minimal update PASS at e0d4f7ce26bd4654b434d2cf5e954828c08c91e4.
Repair APK install/readback PASS; one controlled repair physical session,
spoken unavailable reply, continued conversation and explicit-close accounting
PASS. Repair verification COMPLETE; immutable identity CONSUMED, do not rerun.
C1 overall PASS NOT ATTESTED. Production activation NO; V1 complete NO;
C2 NOT STARTED.

## Final bounded repair acceptance — PASS, 2026-10-09 KST

Provenance: user supplied RunSmoke console output and direct hearing/interaction
observation in this Work conversation. Execution source
5348a5ba491c813e41ca57741d62c16d73da4f54; tree
57faff2141740370dbc10b15217ac58107fc72e6. Frozen APK source remains e55;
deployed reviewed server runtime remains the e0 repair bundle. This closure is
documentation only: no runtime edit, redeploy, build, install, launch or CI rerun.

| Acceptance | Retained result |
| --- | --- |
| First greeting | Heard by user |
| Unsupported current weather request | User asked today's Yeongju weather; heard that weather is not supported yet |
| Conversation after unavailable result | User changed topic; assistant replied asking what to talk about and continued |
| Silence / error | None reported by user; safe_metadata_clean=true |
| Explicit conversation end | User tapped conversation end within 60 seconds; explicit_close_confirmed=true |
| Fixed repair identity | asra-c1-commentary-repair-20261009-v1; repair_item_present=true; CONSUMED |
| Sole admission / started event | admitted_lease_count=1; session_started_event_count=1 |
| Repair ledger | CONFIRMED; client_reported_usage_seconds=24 |
| Admission / local stop bounds | admission_bounds_pass=true; local_stop_bound_pass=true |
| Accounting contract | session_accounting_pass=true |
| Original ledger | original_ledger_preserved=true; full original item unchanged |
| App after collection | APP_FORCE_STOPPED |
| Retry / relaunch / C2 | retry_or_relaunch_permitted=false; c2_started=false |

The harness's static spoken_acceptance=USER_OBSERVATION_REQUIRED field separates
machine accounting from hearing evidence. The subsequent user report above
satisfies that requirement; it is not necessary or permitted to overwrite the
immutable local smoke-summary.json to change its field. This confirms the
bounded repaired unavailable-response behavior, not weather lookup support.
No tools, weather, location or navigation implementations were added.

Source/deterministic evidence continues to establish session.commentary.append
with the original delegation ID, its Live allowlist entry, and the unchanged
greeting session.instructions.append. The physical metadata has no delegation
receipt/send/ack trace; it does not independently prove which client event path
produced this utterance. Do not upgrade that causal claim. Reported usage 24
seconds is client finalization evidence; invoice_reconciled=false remains true.

RunSmoke preflight succeeded after independently verifying the retained
pre-repair installed original hash, the retained and actual installed repair
hashes, frozen custody, exact full DEV template/source contract, resource/key
identities, original row preservation and repair-row absence. This reconciles
the earlier omitted original-hash `if` line without repeating installation.

Preserve original identity/ledger/custody/APK and both unexecuted bad-plan and
corrected deployment evidence. Preserve the consumed repair row and all separate
immutable build/deployment/installation/launch/preflight/events/stop/ledger/
summary records under the existing repair directory. Do not remove markers,
reset/reuse either row, rotate the identity, reconnect, reopen the app or run
RunSmoke/Deploy/DeployAscii/ResumeDeploy again. No original Prepare/ResumePrepare/
Start/Collect command is needed. No additional physical session is authorized.

Execution-source CI run 37910860670 is complete: model contracts, Windows bridge
parse, Android unit tests and debug APK build all PASS. Workflow overall FAIL is
separately recorded as APK upload CreateArtifact storage quota exceeded; logs
confirm that sole failure. Do not rerun CI for quota. Earlier accepted CI quota
failures retain their separate classification.

Close this repair task with scoped PASS. This record does not newly attest
overall C1, production activation or V1 completion, and does not start C2.

## Encoding blocker and one bounded ASCII deployment recovery

DeployAscii completed PASS; do not rerun DeployAscii, Deploy or ResumeDeploy.
Both prior attempts stopped before execution. Preserve their worktrees, change
set, resume audit and all template observations; never delete or overwrite them.
The retained ASCII-escaped AWS query established that the stored candidate Code
is exactly reviewed Code with every non-ASCII character replaced by `?`.
This is stored candidate corruption, not merely a console display difference;
the precise lossy submission boundary has not been isolated. Do not execute it.

Reviewed Lambda UTF-8 bytes 33480; SHA256
1eee28250dccefdb23d3c7af5585a0e54fca7dad6ef11a557756ba049313bb63.
Bad stored candidate bytes 33086; SHA256
9427f08f239f1c2b4cd29f5f0f16ad27d7ce5fadebb39d828f44d46547346d00.
Retained active bytes 31694; SHA256
0fed38556ede96aabd4dc90fa238ab8d6fbf2d0833ede9582101008c6584d79f.
ASCII observation confirmed active unchanged from retained before-template.

`DeployAscii` uses the existing retained directory and a separate CreateNew
ascii-recovery-audit.json. It requires immutable prior evidence, original APK/
custody/resource identities and original row unchanged, repair row absent, old
bad plan still available and unchanged, exact repair source/review equality, and
the full candidate differing only by the observed question-mark conversion.
It serializes every non-ASCII UTF-16 code unit as a JSON Unicode escape, asserts
full lossless JSON roundtrip and the actual ASCII wire <=51200-byte limit, then
creates ONE corrected deployment change set under the SAME fixed smoke identity.
The old bad change set remains retained and is never executed or deleted.
This is a new deployment plan, not another smoke identity or paid attempt.

Template reads run AWS CLI directly through Node using the observed ASCII-safe
to_string([TemplateBody]) query; any non-ASCII response fails closed. PowerShell
does not decode Lambda text. Before execution the corrected candidate must match
the entire retained reviewed template exactly, plus the existing narrow Code/
Environment and optional unchanged API ARN propagation gate. Post-deployment
full readback, resource identity, health/auth/invalid SDP, original-row equality
and repair-row absence gates still apply. No Android/runtime module changes,
rebuild, install, valid Live create or app launch are part of this recovery.
An audit/attempt marker blocks blind reruns; all new records are separate and
immutable. One PowerShell block is issued only after changed-source tests and
Windows Parser gate pass. Prior accepted CI artifact quota failure remains
separate; do not rerun it for quota. Physical spoken acceptance subsequently
completed PASS as recorded above.

## Retained successful DEV deployment and repair installation

Windows user output on 2026-10-09 attests ASCII wire 42364 bytes, lossless
roundtrip, old bad plan preserved, full corrected candidate and post-deployment
template readback PASS. Change-set contract: one Lambda Code/Environment Modify,
one unchanged API ARN propagation, replacements zero. DEV minimal update PASS;
original ledger/APK/custody/resource identities preserved PASS; health/legacy auth/
Live auth/invalid SDP PASS; repair row ABSENT. Install NOT RUN; app NOT LAUNCHED;
paid repair Live sessions zero; C2 NOT STARTED. No raw deployment identifiers or
credentials are copied here. Retained deployment-attempt/deployment.json evidence
and every earlier failed-plan/observation file must remain immutable.

Changed-source CI run 37906323247 completed: model contracts, Windows bridge
parse, Android unit contracts and debug APK build PASS. Logs confirm overall FAIL
only at APK artifact upload: CreateArtifact storage quota exceeded. Record this
separately; do not rerun CI for quota. The frozen Windows e55 signed APK remains
the only installation candidate; neither CI APK nor a rebuilt APK is substituted.

The installation block verifies exact APK hash/size/package/version/signer, pulls the
currently installed base APK into a new immutable evidence filename and verifies
original hash and same signer, records a separate CreateNew installation-attempt,
uses adb install -r once (no uninstall/clear), force-stops the app and pulls the
installed base for byte/hash readback, then writes separate installation.json.
Build/deployment custody records stay unchanged. Installation does not launch an
activity or send a valid Live request. After successful installation only, prepare
fresh DEV/template/key absence readbacks and the single immutable launch marker.
No original bridge mode, ledger reset/reuse, rearm or C2 is authorized.

Windows installation output on 2026-10-09: adb install -r Success; installed
repair base readback SHA256 matches frozen repair APK; signer/package/version
PASS; original APK/custody PASS; app NOT LAUNCHED; paid repair sessions zero.
Separate read-only installation-attempt.json and installation.json were emitted.
The pasted transcript omits the pre-install original-hash `if` line despite the
reported successful command execution. Do not infer that omitted check passed:
RunSmoke independently hashes the retained pre-repair installed base against the
frozen original, hashes the retained repair installed base, and pulls/hashes the
current installed APK before any launch. A mismatch stops without a paid create.
The subsequent successful RunSmoke preflight reconciled these hashes.

## One controlled RunSmoke and immutable collection

RunSmoke is a new repair-only mode; never invoke original Prepare/ResumePrepare/
Start/Collect or any deployment mode again. It verifies frozen source, APK and
custody/installation/deployment records, retained original installed APK hash,
current actual installed APK hash, exact DEV full template/source/readback,
stack/account/endpoint/table/resource identities, original ledger unchanged,
fixed distinct token-derived repair key and its consistent-read absence.
It writes separate immutable launch preflight and CreateNew launch-once.json.
Any existing preflight/launch evidence blocks blind reruns; no file is removed
or reset. No Dynamo item is created by the bridge; the sole app create uses the
already deployed fixed one-create-only server admission. No identity is rotated.

Before the only am start invocation, a separate PowerShell job must signal that
its 85-second force-stop watchdog is armed. The parent monitors for at most 90
seconds and force-stops in finally. On CLOSED it permits 20 seconds for the
existing finish request; on ERROR, transport failure or multiple started events
it stops immediately, never retries/reopens. Keep PowerShell and USB connected.
OS scheduling, USB loss or killing the host can defeat a local watchdog; this
is not an orphan-safe provider billing cap. Existing client close/75-second
lease and server 120-second admission bounds remain unchanged.

Safe ASRA.C1 epoch logs are filtered by prelaunch device time and new process ID
using exact enum/metadata allowlists before any log file is written. Captions,
SDP, raw provider/delegation IDs, credentials and arbitrary errors are excluded.
Existing log buffers are not cleared. Separate immutable smoke-events/stop,
original/repair ledger readbacks and smoke-summary.json preserve the one result.
Terminal output contains only counts/booleans/state/client-reported usage; no
raw ledger IDs. Accounting PASS requires one started event, one confirmed
explicit-close lease, matching usage <=60 seconds, 120-second admission with
zero reconnects, unchanged original item, CLOSED, clean metadata and local
stop/monitor bound PASS. Missing/duplicate/mismatched/failure evidence remains
incomplete and never authorizes another attempt. Audible unsupported reply and
continued conversation still require user observation; accounting/append
evidence is not audible PASS or invoice reconciliation.

Changed-source deterministic contracts 526/526 PASS; focused contracts 47/47
PASS, including safe log boundaries,
redaction, single confirmed accounting, original/key mismatch and all duplicate/
finish/usage/stop/boundary rejection cases. Android and backend runtime modules
are unchanged; the installed e55 APK and deployed e0 server bundle remain fixed.
Windows bridge Parser CI gate must pass before issuing RunSmoke.

## Current executable preparation and frozen custody

APK source e55fa658e02749502b31c967d4bf6a12a97589ac; tree
98705a49b1d7cbfad069ac8c92d1d91f78020160. CI run 37882422850 passed model
contracts, Windows bridge parse, Android unit tests and debug assembly. The
workflow overall failure is separately classified as APK artifact upload storage
quota only (CreateArtifact storage quota exceeded). The user accepted the test
and build gates. Do not rerun that CI run to address artifact quota.

Windows exact-source detached worktree C:\\ASRA-C1-commentary-repair-e55fa658
built the new signed APK without changing tracked source or replacing the original:
C:\\Users\\PC2306\\AppData\\Local\\ASRA\\C1-Repair\\asra-c1-commentary-repair-20261009-v1\\ASRA-c1-commentary-repair-e55fa658.apk
120201890 bytes; SHA256
081a33a5990bbfef51c4ab1c801b8f73b2d2b96fec4f93adeb36de814ce5d3e4.
Signature verification v2/v3 PASS, one signer. Exact signer digest/package/version
and installed APK readback PASS from the subsequent Windows output above; no
physical audio PASS is inferred. Original APK/custody hashes preserved PASS. Local build-custody
remains a build record; subsequent immutable records do not overwrite it.

The server policy preparation changes no Android/build input relative to e55.
`ASRA_C1_SMOKE_ID` remains ASRA-C1-20261009-ONE-SMOKE. Only server environment
`ASRA_C1_REPAIR_VERIFICATION_ID=asra-c1-commentary-repair-20261009-v1` selects the
distinct token-hash-prefix + repair-identity Dynamo key. An invalid configured
identity fails closed, without falling back to the original key. Clients cannot
select a smoke key. No original table/item deletion, reset or initialization exists.

Repair-only admission: CAS reserves 120 seconds before the sole provider call;
any existing repair state rejects another create. Provider rejection, unknown
outcome, expiry, explicit close, new request nonce and new Lambda/app process
cannot rearm it. Reconnect admission zero, automated provider retry zero. The
returned client lease is at most 75 seconds, shortened by broker elapsed time;
the unchanged Android tick closes 15 seconds before that deadline and permits
15 seconds of close grace. Target connected duration <=60 seconds; local deadline
<=90 seconds including close grace; server reservation/expiry <=120 seconds.
These do not prove an orphan-safe provider invoice cap. The existing retry UI
can appear on network failure, but must not be tapped; server rejects any retry.
The original default 600/1200-second/two-reconnect policy remains unchanged.

`scripts/ASRA-C1-Repair-Bridge.ps1 -Mode Deploy` is a distinct update path:
force-stop the one attached device; assert frozen APK/original custody; capture
the existing confirmed 130-second original row; assert repair row absent; generate
an inline <=51200-byte processed-template patch; inspect validation events and
a direct-code/environment-only, no-Replacement existing-Lambda change set; execute it;
compare full processed template and all resource physical identities; check
health/auth/invalid SDP; compare original row byte fields and require repair row
still absent. Only Lambda code plus one fixed environment variable may change.
The original API, IAM, table, stage, token, smoke setting and resource identities
are preserved. No valid Live-create request, install or activity launch is sent.
Evidence files and deployment-attempt/deployment records use CreateNew and read-only
attributes. On failure, preserve files and stop; do not rerun/rearm blindly.

CloudFormation validation used by this path: deterministic JSON/resource-diff tests,
AWS validate-template, change-set validation via describe-events, exact change-set
scope and deployed-template readback. cfn-lint/cfn-guard are not installed in this
executor; their checks are NOT claimed. No unrelated security/resource changes
or dependency installation are added to this minimal repair.

Local deterministic suite after ASCII recovery: 522/522 PASS; inline/template
tests 12/12 PASS; no external provider calls. Bundled Lambda tests intercept Dynamo
commands and prove only the fixed repair key is touched, the original item stays
identical, and invalid configuration touches neither key. Tests cover CAS concurrency,
server restart, all terminal/failure/expiry states, no reconnect, exact bounds,
unknown client fields, original-policy preservation and strict template/no-rearm.
This is server/source evidence, not physical spoken-result acceptance.

The new preparation commit requires Windows bridge parse validation (CI/local
Parser). A push-triggered CI run validates changed verification source; it is not
a rerun of 37882422850 for the storage quota issue. No new CI APK is needed for
this verification: the Windows e55 APK above remains the only install candidate.

The planned gates completed: fresh source/APK/original hash/DEV/key absence
readbacks + CreateNew launch-once marker -> ONE parked short session -> automatic
force-stop and immutable safe collection. No further executable gate remains
for this repair identity.
Never invoke original Prepare/ResumePrepare/Start. Never relaunch/reconnect after
the one attempt, rotate identities or clear custody/ledger. Do not start C2.

## Retained DEV change-set stop and narrow recovery

The Windows Deploy at preparation source 39b888743e22fee4a7b641f8ceb8e1091a9d7564
stopped BEFORE execute-change-set. Original custody and ledger preflight passed;
repair row absent; template 41773 bytes; validation events had no findings.
Retained plan status CREATE_COMPLETE, execution AVAILABLE, changes count TWO:
ModelInterpreterFunction Modify/False, only Code and Environment with Static /
DirectModification / Never; ModelInterpreterApi Modify/False, only Body with
Dynamic / ResourceAttribute / Never. No installation/activity launch occurred.

The bridge's exactly-one-resource assumption was too strict: CloudFormation can
report intrinsic-function reference propagation even when the referring API
template is unchanged. Official ResourceChangeDetail semantics:
https://docs.aws.amazon.com/AWSCloudFormation/latest/APIReference/API_ResourceChangeDetail.html
ResourceAttribute is a Fn::GetAtt reference; Dynamic means the referenced value
cannot be resolved before execution. This metadata alone is not proof of no API
definition change; the full template and precise CausingEntity must also match.

Corrected gate admits exactly one direct Lambda Code/Environment modification,
plus at most one API Body propagation only when its definition is identical,
CausingEntity is exactly ModelInterpreterFunction.Arn, evaluation Dynamic, source
ResourceAttribute, recreation Never, and replacement False for both. It rejects
direct API edits, unknown/missing causes, other targets/resources, duplicates,
replacements, unavailable plans, and candidate/source mismatches. Four deterministic
regressions cover the observed two-resource shape and rejection boundaries.

Repair-only `-Mode ResumeDeploy` retains the SAME unexecuted change-set ID and
all existing review/evidence files. It does NOT create another change set or
overwrite/reset custody, ledger or identity. It requires exactly one retained
review directory and read-only files; compares the active stack to retained
before-template, checks resource IDs and original row against snapshots, requires
repair row absent, refreshes plan/validation into CreateNew evidence files, reads
the actual change-set template and compares it to the retained reviewed template,
then binds that template to the unchanged server bundle and corrected gate.
Only after these gates pass may it write the one deployment-attempt marker and
execute the retained plan. Existing attempt/deployment/launch markers reject this
recovery. A resume-audit marker prevents blind repeats even after a read-only
preflight failure. Old evidence remains untouched. Post-deployment gates and the
fixed one-create-only physical protocol remain unchanged; C2 NOT STARTED.

This recovery changes the bridge, template/change-set verifier, tests and this
record only. Android, APK build inputs and every server runtime module remain
byte-identical to preparation source 39b88874; the retained 41773-byte candidate
and exact-e55 signed repair APK remain the deployment/install candidates.

## Historical e55 contract-repair evidence and frozen protocol

The following records the initial contract repair and unactivated verification
design at e55. The current executable preparation above supersedes only its
"preparation not implemented" status, preserving all original evidence and limits.

## Starting authority and causal limit

Starting main c9f3ae294a1444570079028dc4d69204d040352d, tree
d5bc595cccbfe64dd47dfc9b9a7625d77063d7ba matched before repair.
Current handoff/test-status governing prefixes were read; historical bodies are preserved.

Official contract:
https://developers.openai.com/api/docs/guides/live-delegation
Client delegation results that should be spoken use session.commentary.append
and preserve the original delegation.id as delegation_id.
Session-wide greeting instructions use session.instructions.append with
delegation_id null. Instructions can steer/interrupt the live model; assigning
a delegation ID does not turn an instruction into a spoken backend result.

The old NativeLiveMedia.unavailable used instructions.append, and the backend
allowlist excluded commentary.append. This is a confirmed source contract
mismatch and a plausible explanation for the user-observed "잠시만" then silence.
The retained safe state log has no delegation receipt/send/ack trace, so it
does not prove that this exact branch executed during the weather question.
Do not overstate the runtime root cause or infer spoken success from an append ack.

## Minimal repair

- NativeLiveMedia.unavailable now sends session.commentary.append with the exact
  received delegationId; the content states that current-information/location/
  weather/place/navigation capabilities are unavailable and ordinary conversation
  remains possible. No "checking" promise or fabricated current fact is returned.
- Existing greeting instructions.append expression/content remains byte-identical.
- Live session client-event allowlist is exactly instructions.append,
  commentary.append, close. Model, client delegation, store:false, bearer auth,
  ledger/admission/finish policy, transport and no-tool scope are unchanged.
- Existing C1-B08 expectation is updated; four focused regression checks are added.

No tool, weather, location, place, Responses or navigation implementation is added.
No existing smoke identity, Dynamo item or local custody record is modified.

## Deterministic evidence

Command:
node --test backend/test/live-session.test.mjs backend/test/live-client-event-contract.test.mjs

Before source repair: new tests 2 PASS / 2 FAIL. Failures identify the outgoing
instructions event and missing commentary allowlist permission respectively.
After repair: 19/19 PASS, zero failed/skipped tests, no external provider calls.

Native checks evaluate the exact Java JSONObject event-construction expressions
with a deterministic fluent JSON-builder/clock substitute. They test actual
source expressions and preserve opaque IDs including quotes, backslashes and Korean.
They are SOURCE EXPRESSION tests, not Java compilation, Android/WebRTC tests,
provider acknowledgments or proof of audible output.

Backend tests execute createLiveService with intercepted provider requests.
They check the exact three-event allowlist, unchanged model/client/no-tool contract,
and explicit-close -> a different nonce -> 409 smoke_already_started.
The rejected restart performs no extra provider call and leaves the complete
ledger snapshot unchanged, including its 600-second reservation and 130-second
client-reported usage. This explains restart rejection by policy; the actual
second device attempt's server error code was not captured.

## Retained original physical evidence — never reset or overwrite

The original Windows ResumePrepare output attested:
retained APK source 1afa17a8f80fd14cea03b6e0ee39465fb1931dbf;
REBUILD=NO; DEV_DEPLOYMENT=PASS; health/legacy/live auth/invalid SDP PASS;
paid provider calls during preparation 0; same-signer adb install -r Success.
APK C:\\Users\\PC2306\\Downloads\\ASRA-kakao-debug-v0.6.0-c1.apk;
120201890 bytes; SHA256
febbbfaa1d8ecdbf4f645ca772e7822945f55772b8f03a3dcb6cd78924f3c9a9;
signer f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239;
com.rainbowphone89.asra, 0.6.0-c1/code51.

User observation: map absent on default conversation home; actual connection,
first greeting, natural Korean, 5+ turns, session memory, real interruption and
post-interruption memory positive. User reports explicit end and no crash/ANR.
Weather query: "잠시만" then no answer; unsupported-capability handling NOT PASS.

Collect: session.started, connected/greeting/listening/speaking/interrupted;
FINALIZATION=CONFIRMED REASON=explicit_close USAGE_SECONDS=130.0; STATE=CLOSED.
Reported-usage estimate USD 0.108333 is not invoice reconciliation.
A later different app process logged CONNECTING -> ERROR; user confirms reopening
after termination. No extra session.started/confirmed usage was shown in that attempt.
Navigation/KNSDK execution counters were not collected; source has no action path.
Do not invent measured zero counters or promote partial evidence to overall C1 PASS.

Original uploaded evidence:
붙여넣은 텍스트(1)(20261009-034540).txt
and the Windows/user observations retained in this Work conversation.

## Archived initial immutable repair-verification design

Fixed identity: asra-c1-commentary-repair-20261009-v1
Do not generate a new identity per launch, increment the suffix after failure,
reuse the original identity, or delete/reset/overwrite either identity's record.

A physical verification remains needed before claiming the spoken failure fixed.
Prerequisites:
1. Full Android unit/assembly/signature/custody checks for the repaired source.
   The old APK cannot contain this Java repair; a new build is required for this
   verification only. Retain the original APK under a separate immutable filename
   and retain original custody.json and original Collect evidence.
2. A separately reviewed DEV update path for an already C1-deployed stack.
   Existing Prepare/ResumePrepare expects the INITIAL six-resource change set;
   do not rerun it or weaken its checks to perform this repair.
   Preserve existing API/IAM/table identities and original smoke configuration.
3. A server-selected, fixed repair-verification identity that addresses a distinct
   Dynamo pk (existing token-hash prefix + fixed repair identity). It must never
   be client-selected or derived from a request nonce. Preserve the original row.
4. Before activation, implement/verify one-create-only admission for this identity:
   zero reconnect admissions, zero automated retries or renewals; any attempted
   creation consumes this one verification opportunity, including provider failure.
   Do not weaken the original identity's current policy.
5. Separate immutable repair custody/evidence path, fixed source/APK hashes and
   the one launch marker. A fresh app process must not bypass server admission.
   No change to the original ledger is needed or permitted.

Single-session protocol after these prerequisites pass:
- Parked device; target <=60 seconds connected, local deadline <=90 seconds
  including close grace. Server lease/admission bounded <=120 seconds, one session.
  Treat these as conservative admission/local bounds, not an orphan-proof invoice cap.
- Hear greeting; ask one unsupported current-fact question, such as today's
  Yeongju weather. Hear a truthful capability-unavailable reply without fabricated
  weather or a promise to check. Say "그럼 다른 이야기 하자" and verify conversation
  continues. No real tool/action may execute.
- Explicit close -> collect finalization/usage. Receipt/send/ack metadata, if added,
  must use safe event types/counts/booleans only; no raw delegation/session IDs,
  captions, SDP, credentials or audio. An append ack alone is not audible PASS.
- On silence, transport failure, provider rejection, missing final usage or a
  second-create request: stop, retain evidence and classify failure/incomplete.
  Do not reset, reconnect, relaunch for another paid attempt or invent zero cost.

At the initial design stage this section did not activate a new identity or
implement runtime routing. The separate immutable policy, DEV update and APK
installation, controlled RunSmoke/collection and audible acceptance have since
completed as recorded above. The identity is consumed. C2 is not authorized.

## Closed repair verification — no further executable gate

CI test/build, DEV minimal update, installation/readback, independent preflight,
one physical unavailable-response/continued-conversation acceptance and confirmed
explicit-close accounting are complete. Repair acceptance PASS. Preserve all
records; no reset/reuse/reopen/retry, deployment or original bridge rerun.
No additional overall C1/V1/production attestation is made. C2 NOT STARTED.

