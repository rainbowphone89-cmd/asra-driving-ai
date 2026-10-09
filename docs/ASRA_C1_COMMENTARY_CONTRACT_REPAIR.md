# C1 spoken unavailable-result contract repair — 2026-10-09 KST

Verdict: SOURCE + DETERMINISTIC CONTRACT TESTS PASS. Repaired APK assembly,
DEV deployment and repaired physical audio acceptance NOT RUN. C1 overall PASS
NOT ATTESTED. Production activation NO; V1 complete NO; C2 NOT STARTED.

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

## One immutable repair-verification identity — DESIGN ONLY / NOT ACTIVATED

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

This document does NOT activate a new identity, change runtime configuration,
implement verification routing, rebuild/install an APK, invoke a paid session or
authorize C2. Runtime identity/admission preparation is still required before
issuing an executable physical Start command.

## Next bounded gate

Review CI/full Android build for this minimal repair and prepare the separate
one-shot verification path above. No original Prepare/ResumePrepare/Start rerun.
C1 overall PASS stays NOT ATTESTED until actual repaired spoken-response acceptance.

