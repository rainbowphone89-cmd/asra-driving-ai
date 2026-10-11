# Drive-handoff physical closeout — 2026-10-12 KST

Verdict: PARTIAL SUCCESS. Natural local approval to actual Kakao guidance is user-attested PASS. Full conversation/navigation MVP READY remains NO.

## Frozen sources and accepted APK

- Backend/source and bridge: 7356e3560162e417fa7f9609e3fa32bc330490ca, tree 5c55278fe2dacd209c83b2ec0ec6c12f1533d9ac.
- Product Android: 5939d2d59d06c02d21aef995ae6244fbbc690679 (two drive relevance/immediate handoff repairs).
- Accepted APK: v0.6.6-conversation-mvp-drive-handoff, version code 57.
- APK SHA256: 8E40801DDAF4F30E1AB14E310AFDD14AE4AF8B53B381468A916C0FDA916A3CB0.
- Signer: f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239.
- DEV CodeSha256: rooWZ9a3paZ6Z+1mRKF7tgt+XWhaYHaMqkov9RbSrLw=.
- Prior gates retained: Windows full suite 1569/1569, signed build/install/readback PASS; backend 593/593; bridge CI 38111007515 PASS.
- VerifyInstalled passed; subsequent DEV activation/readback changed only the three distinct verification flags. No Android rebuild/reinstall or code redeployment occurred during activation.

## One-shot retained ledger

Identity: ASRA-CONVERSATION-MVP-DRIVE-HANDOFF-20261011-ONE-SMOKE.
CONSUMED permanently. One lease, ledger version 3, reserved_seconds 600, reconnects 0.
LIVE_CREATE_RESULT=SUCCESS; UPSTREAM_HTTP_STATUS=201; LIVE_CREATE_DURATION_MS=2357.
Final state CONFIRMED / explicit_close; client-reported usage 33 seconds.
This is a new 33-second drive-handoff session, separate from the earlier 33-second latency FAIL.
The row contains no Brain admission/count fields; this is the existing zero-use representation, not per-turn Android timing evidence.

The initial Collect invocation stopped at expired AWS authentication before collect.used was created.
After reauthentication, the pending Collect completed once. Its ALL_PRIOR_LEDGERS_UNCHANGED=PASS confirms the custody digest of the eight historical rows was preserved.
AWS consistent-read now contains nine rows: the same eight prior rows plus this single new identity.
All original MVP219s, latency33s, weather-optional100s, deterministic155s, provider-recovery117s, original C1, C1 commentary repair and inconclusive natural-flow startup records remain intact.
Start and completed Collect must not be repeated. No reset/rearm/delete/reconnect, new identity, or extra paid session is authorized by this closeout.

## Physical observations and limits

| Item | Result and evidence |
| --- | --- |
| GPT-Live startup/conversation | PASS — retained HTTP201 plus user heard greeting and recommendations |
| First drive destination relevance | User-observed park recommendation; hair salon/unrelated business was not recommended in this attempt |
| Weather independence | User heard honest weather-unavailable wording while receiving recommendations; verified weather remains unavailable |
| Alternative after rejection | SEMANTIC FAIL — 구성공원 followed by 구성공원 1주차장; another provider POI does not establish a genuinely different destination |
| Natural approval to navigation | USER-ATTESTED PASS — conversation ended, transitioned directly to real Kakao map/navigation guidance screen |
| Local explanation | NOT TESTED in this attempt; the earlier117s explanation PASS is preserved separately |
| Target duration/current GPS/provider binding | No retained per-turn evidence in this Collect to independently attest them or the actual spoken ETA |
| Android NAV_HANDOFF / Action Layer / guidance callback markers | NOT RETAINED in pasted Collect output; do not claim the markers were measured |
| Crash/ANR | NOT INDEPENDENTLY VERIFIED by this collection |

No Android state/stage lines were returned in the pasted Collect output. The reason is unknown; do not assume log buffer eviction, lack of delegation, lack of handoff, or recreate the physical session to obtain them.
The user's actual guidance-screen observation is positive navigation evidence and remains distinct from instrumented callback/count evidence.
This attempt does not regress the successful navigation path merely because full MVP acceptance remains incomplete.

## Remaining scope

Retain the working recommendation/cache/explanation/approval/Action Layer/KNSDK code.
The observed remaining recommendation issue is rejection at destination level: a park and its own parking POI should not count as two independent drive destinations.
No such repair or new physical verification is implemented/activated by this closeout. Do not redesign the architecture, reopen C1, or rerun consumed identities.

ASRA CONVERSATION -> REAL WORLD -> NAVIGATION: navigation transition observed working; full MVP READY = NO.
Production activation = NO. V1 complete = NO.
