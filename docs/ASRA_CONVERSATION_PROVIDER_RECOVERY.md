# Natural-flow provider recovery verification — 2026-10-10 KST

## Corrected physical verdict

Product source fa328bbb66f4a28bd10d4397e32a472aec0d1314, tree f1e5f9f5db78a95d76f3ac38cdc0643962555244.
The natural-flow attempt is **INCONCLUSIVE — GPT-LIVE PROVIDER STARTUP FAILURE**, not PRODUCT LOGIC FAIL.
First CONNECTING 19:06:20.171 → ERROR 19:06:26.549: 6378 ms. Second CONNECTING 19:06:35.520 → ERROR 19:06:36.598: 1078 ms.
No CONNECTED, session.started, delegation, Brain admission or NAV_HANDOFF. AWS retained row: version2, INCOMPLETE/provider_failure, reserved_seconds15, session_id null, reconnect0. The 15-second reservation is not confirmed audio usage or a cost attestation. Exact upstream HTTP status was not retained.
Collect completed once. Old natural-flow identity ASRA-CONVERSATION-MVP-NATURAL-FLOW-20261010-ONE-SMOKE and both local markers remain consumed. The second attempt did not admit another lease. No reset/delete/reuse/reconnect or old Start/Collect repeat is allowed.
Preserve original 219s / latency33s / weather100s / deterministic155s evidence and all C1 identities. The fa328 explanation/approval/duration repairs remain physically untested because this attempt never reached them.

## Narrow server change

Only live-session.mjs startup metadata and a separate inactive recovery config branch change at runtime. Real Kakao discovery, batched ETA, deterministic selection, cached alternatives, synchronous explanations, local approval, duration ranking, Action Layer, audio closure and KNSDK handoff remain byte-identical to fa328. Android app/android tree and build source are unchanged.

Each admitted create retains only these additional startup fields in its existing lease:

- LIVE_CREATE_RESULT: SUCCESS / PROVIDER_5XX / PROVIDER_4XX / NETWORK_UNKNOWN.
- UPSTREAM_HTTP_STATUS: integer100..599 only when an HTTP response exists.
- LIVE_CREATE_DURATION_MS: integer0..60000, measured around provider creation; a received response fixes its duration before ledger work.

No diagnostic body, SDP, session ID, request, key, raw error or additional log framework. Existing protocol session ID needed for transport/lease management is unchanged and is never printed by diagnostics. A valid HTTP201 creation response is startup SUCCESS; WebRTC still waits for session.started through the unchanged Android implementation. An incomplete/unknown response retains the full reservation and forbids automatic retry. Error response bodies are discarded unread.
Official contract: https://developers.openai.com/api/reference/resources/live/methods/create

## Separate one-shot identity and gates

ASRA-CONVERSATION-MVP-NATURAL-FLOW-PROVIDER-RECOVERY-20261010-ONE-SMOKE is distinct from every prior identity. Both ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID and ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE flags must be present; source is the exact new backend commit. All old flags remain unchanged, especially natural-flow source fa328. The existing productRepair gate permits one create, zero reconnects, and no expiry/failure rearm. The new row must remain absent until the single physical create.

Backend deterministic suite and focused startup tests must pass. CI parses the new PowerShell script. For this exact recovery commit with parent fa328 and an unchanged Android/contracts/build tree, CI reuses the already accepted Android gate rather than rebuilding. Other commits retain normal Android CI.

Deploy/read back exact backend code only while old consumed identity remains selected. Windows scripts/ASRA-Conversation-MVP-Provider-Recovery.ps1 -Mode VerifyInstalled then verifies accepted APK custody/hash and installed base.apk readback, verifies old markers/rows, force-stops without launching, and saves separate recovery custody. No Gradle/build/sign/install/data-clear/uninstall operation.
Accepted APK: version0.6.5-conversation-mvp-natural-flow/code56; 120218274 bytes; SHA256 1DDFA46711F48BA1D7421EC55BED620971A3FDCCA6224D5DC95BED016CA4751A; signer f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239. Its 1555 Android tests and signed install/readback already passed.
Only after VerifyInstalled output passes: activate the two new flags using an environment-only DEV change, read back exact config/code, verify all seven old rows unchanged and new row absent, then release Start ONCE. Start rechecks installed custody, source/config/code, historical row digest and new-row absence. Immediately before launch, check https://status.openai.com/api/v2/summary.json: relevant API/Realtime/Audio degradation or active relevant incident blocks launch before creating start.used. An unavailable/unrecognized status check also blocks launch. Public status is reported health, not a guarantee of a successful create. No OpenAI paid preflight.

If connected, test the exact four natural-flow turns through actual guidance. On startup error stop immediately, do not press reconnect. A repeated5xx is another provider startup failure and must not cause a third identity. Collect once reads only sanitized startup fields and existing safe device markers. Real guidance callback plus all required physical observations is necessary for MVP READY. Production activation NO; V1 complete NO; MVP READY NO until then.

Same Work chat · GPT-6.1 Sol · Reasoning Medium.
