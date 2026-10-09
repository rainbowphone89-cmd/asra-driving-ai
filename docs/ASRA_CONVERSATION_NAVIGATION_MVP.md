# ASRA conversation → real world → navigation MVP

## Current narrow latency repair — 2026-10-09

The 219-second product smoke is **PHYSICAL FAIL; MVP READY NO**. This repair is authorized only to reduce latency/Responses round trips. No architecture restart, C2/C3/C4 split, C1 rerun, fuel/toilet module, iOS or production work.

Preserved failed evidence: exact Windows head ee09439b52a38e33beb733a3f626ab9ecdcb726c / tree abc7369901c24446c77293cca3e9aaa03466d1c0; full Android units, signed build and same-signer install/readback PASS. APK C:\Users\PC2306\Downloads\ASRA-kakao-debug-v0.6.1-conversation-mvp.apk, bytes 120218274, SHA256 19BF4E9C57E31DF2D7C4F901111C50EE620FFA50FF5C25786D446D96795547B0, signer f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239. Version 0.6.1-conversation-mvp / code 52.

The user heard repeated acknowledgements but received no real place or guidance. Collect records CONFIRMED/background, usage_seconds 219.0. AWS retained ledger independently confirms brain_steps_count 14 and information-1 count 2. Delegation → Android → backend Brain ran; no-delegation is not the diagnosis. GPS/weather outputs and crash/ANR are not physically attested. No first/second place, rejection/explanation flow or navigation PASS is inferred from ledger/logs.

Implemented narrow fast path:
- Current device GPS and server current time precede real-provider work, without a Sol tool-selection round trip.
- Three bounded nearby Kakao scenic-category searches run alongside reverse-area/current-weather retrieval. Weather uses one source-cited web-search Responses call; all real places then share one multi-destination Kakao ETA request while weather is still in flight. A 25-second whole-read deadline cancels outstanding jobs; no automatic paid retry.
- Exactly one final gpt-6.1-sol Responses request consumes the bundle and retained constraints/rejections. It has no function tools/continuation loop, and returns only an allowed candidate ID and explanation. GPS, real provider IDs/coordinates, fresh evidence and actual ETA are validated; completed source-cited weather is HMAC-bound to the active lease/location and expiry.
- First recommendation: at most 2 paid Responses calls (weather + final). Warm-cache rejection/explanation: 1 final call each. Cached evidence is session-only, short-lived, and filters every rejected ID. Explanation locks the exact second candidate.
- Settled natural approval of the already bound candidate takes the local path with **0 Brain calls**. Existing exact/currentness/one-shot capability, local audio close, Action Layer validation and actual guidance-start screen gate are retained.
- New speech still invalidates an in-flight result; stale results cannot bind or send commentary. Brain work no longer blocks the live broker/finalization executor.
- Safe stage markers include turn revision and DELEGATION_RECEIVED, CONTEXT_READY, WEATHER_READY YES/NO, PLACE_COUNT, ETA_READY, CANDIDATE_BOUND, COMMENTARY_SENT, NAV_HANDOFF. They contain no transcript/GPS/provider response/credentials. Sent markers are not physical observations.

Deterministic local validation: backend **546/546 PASS** (535 existing + 11 repair tests), zero skipped. Java 17 compiler module compiles the actual read-batch/task/handoff core; executable checks pass parallel search/weather overlap, exactly one batched ETA, whole-deadline cancellation, rejected/stale candidate refusal and exact approval consumption. Full Android/Robolectric tests and signed APK build are **pending Windows**, not claimed locally. Seven new Android tests cover batch scheduling, provider/deadline failure, actual Activity recommendation→rejection→explanation→zero-Brain approval, stale final suppression and unbound approval refusal. The existing Windows ModelInterpreterClient fixture isolation is unchanged.

Next gate: scripts/ASRA-Conversation-MVP-Latency-Repair-Bridge.ps1 Prepare on the commit containing this repair. New APK %USERPROFILE%\Downloads\ASRA-kakao-debug-v0.6.2-conversation-mvp-latency.apk; package com.rainbowphone89.asra, code 53, same signer. Original 0.6.1 APK/custody/failed evidence are preserved. Prepare runs the full Android unit suite, builds/signs and updates without uninstall/data clearing, verifies installed readback, and leaves APP_LAUNCH=NO / PAID_GPT_LIVE_SESSION=NO.

Only **after Prepare PASS**: apply the exact-source DEV runtime through backend/scripts/conversation-mvp-latency-template.mjs and read it back; then one separately authorized parked smoke. Proposed separate identity ASRA-CONVERSATION-MVP-LATENCY-REPAIR-20261009-ONE-SMOKE is **not activated yet**. Backend and bridge enforce one shot, no reconnect/rearm. State/custody/start.used use a new ConversationMvpLatencyRepair directory. Original C1, C1 commentary repair and original MVP IDs, ledger rows, original start.used and 219-second failure remain untouched. The CF repair changes Lambda code and two new repair identity/source environment fields only; existing resources/routes/retained table are unchanged.

No new provider session/DEV deployment/physical test has been run in this repair turn. Actual physical speed and full product PASS remain unverified. Production activation NO; V1 complete NO. Continue in the same Work chat, GPT-6.1 Sol, Reasoning Medium. One PowerShell block at a time: Prepare output evaluation → exact-source DEV update/readback → Start once → user observations → Collect once → verdict.

Earlier sections below are retained historical implementation/evidence; this section governs the current next gate.

One implementation task, authorized 2026-10-09. Starting main e328968c376e9cdd75eba99b652806c318ee673f / tree a044ad90e816598ef64cb8f79b5c1273be6c0a5c.

C1 PASS bounded and consumed commentary repair remain historical, unchanged. This product task authorizes a separate DEV MVP identity and one new parked product smoke; it does not reuse/reset either C1 ledger item. Production activation NO; V1 complete NO. **MVP READY NO until physical flow passes.**

Implemented: same GPT-Live client delegation → authenticated existing backend → gpt-6.1-sol Responses → generic location/time/current web information/Kakao place/ETA/proposal tools. OpenAI key stays in the existing server runtime secret. Android executes Kakao tools through existing adapters, and validates provider evidence locally. Current information requires actual completed web search and cited sources; failures return unavailable. Speech results use the original delegation ID and existing commentary path.

Session-only history, retained time/preference constraints, rejected provider IDs, current exact candidate and revisions. No permanent memory. Foreground/capture-energy/transcript-timestamp/currentness gates and a complete explicit approval prevent partial, changed, rejected or stale destinations. A consumed in-process capability is re-resolved to the exact Kakao ID/name/coordinates, admitted through VoiceActionValidator and the existing MvpVoiceNavigationSession/Action Layer. Backend has no KNSDK execution tool. Duplicate brain steps are durably admitted once and capped at 40; each Responses request has a token/time cap. No billing-total guarantee is asserted.

GPT-Live local audio is closed before handoff. The existing navigation host prepares the route behind a conversation cover; accepted actual guidance-start callback reveals KNNaviView. No additional confirmation when the current exact place already has a settled explicit “거기로 가자”. No navigation-audio coexistence expansion.

Local/CI backend tests: **535/535 PASS**. CI 37920013157 / job 113785418936 passed full Android unit tests, Windows bridge parse/signer parser and assembleDebug. Overall CI FAIL is solely the known CreateArtifact storage quota; no quota retry. A final one-line capture-onset invalidation repair follows that CI without a second CI request; exact final source still requires the Windows full unit suite and signed build in Prepare. Local environment has a JRE but no javac/Android SDK/Gradle; no local Android PASS is claimed. Signed exact-head Windows APK/install and one physical smoke follow with scripts/ASRA-Conversation-MVP-Bridge.ps1, one PowerShell block at a time. Prepare never launches a paid session. Start is a single consumed release. Old C1/repair bridge and custody must not be reused.

DEV stack asra-model-interpreter-dev UPDATE_COMPLETE; Lambda Active / LastUpdateStatus Successful, timeout 28 seconds. Deployed processed template exactly matches the validated MVP template; separate ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE flag confirmed, original C1/repair configuration retained. No OpenAI provider call or physical session has been started.

Physical acceptance: real current location/weather and first real place → rejection retained/different second real place → explanation retains context → explicit current-place approval without redundant confirmation → actual Kakao guidance, no crash/ANR. None is yet attested.

API references: https://developers.openai.com/api/docs/guides/live-delegation ; https://developers.openai.com/api/docs/guides/function-calling ; https://developers.openai.com/api/docs/models/gpt-6.1-sol .

## Windows Prepare test isolation repair — 2026-10-09

Prepare on a64265087751ad40d677c73cb8c3845d4ff507b3 executed 1518 Android unit tests: 1515 passed, uxT06/uxT07/uxT09 failed at the search-entry latch (line 744). The generated Windows BuildConfig had both MODEL_INTERPRETER_URL and MODEL_INTERPRETER_DEV_TOKEN configured. Source inspection shows these fixture tests inherited the real ModelInterpreterClient: configured builds dispatch interpretation asynchronously over HTTPS, while unconfigured builds use the deterministic local parser. The fixture did not isolate this dependency and awaited search before servicing the model-result UI callback.

The test-only repair constructs this fixture's MainActivity with a mocked ModelInterpreterClient whose isConfigured() is explicitly false. It retains the existing local-parser, search, exact-candidate, confirmation, TTS, pause and duplicate-launch assertions and the original timeouts; no tests are skipped. This fixture makes no remote model call regardless of developer configuration. Runtime/client/server/bridge source is unchanged; accepted DEV deployment requires no update. The earlier CI PASS remains historical evidence, not verification of this follow-up.

Prepare stopped before signed APK build/install, app launch or GPT-Live release. Full exact-head Windows units, signed build and same-signer install/readback remain pending on the repair commit. No C1/MVP identity is reset or reused. MVP READY NO; Production activation NO; V1 complete NO. Continue with Prepare only; Start remains blocked until Prepare passes.
