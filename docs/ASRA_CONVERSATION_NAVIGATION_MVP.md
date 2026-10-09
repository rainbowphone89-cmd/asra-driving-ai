# ASRA conversation → real world → navigation MVP

One implementation task, authorized 2026-10-09. Starting main e328968c376e9cdd75eba99b652806c318ee673f / tree a044ad90e816598ef64cb8f79b5c1273be6c0a5c.

C1 PASS bounded and consumed commentary repair remain historical, unchanged. This product task authorizes a separate DEV MVP identity and one new parked product smoke; it does not reuse/reset either C1 ledger item. Production activation NO; V1 complete NO. **MVP READY NO until physical flow passes.**

Implemented: same GPT-Live client delegation → authenticated existing backend → gpt-6.1-sol Responses → generic location/time/current web information/Kakao place/ETA/proposal tools. OpenAI key stays in the existing server runtime secret. Android executes Kakao tools through existing adapters, and validates provider evidence locally. Current information requires actual completed web search and cited sources; failures return unavailable. Speech results use the original delegation ID and existing commentary path.

Session-only history, retained time/preference constraints, rejected provider IDs, current exact candidate and revisions. No permanent memory. Foreground/capture-energy/transcript-timestamp/currentness gates and a complete explicit approval prevent partial, changed, rejected or stale destinations. A consumed in-process capability is re-resolved to the exact Kakao ID/name/coordinates, admitted through VoiceActionValidator and the existing MvpVoiceNavigationSession/Action Layer. Backend has no KNSDK execution tool. Duplicate brain steps are durably admitted once and capped at 40; each Responses request has a token/time cap. No billing-total guarantee is asserted.

GPT-Live local audio is closed before handoff. The existing navigation host prepares the route behind a conversation cover; accepted actual guidance-start callback reveals KNNaviView. No additional confirmation when the current exact place already has a settled explicit “거기로 가자”. No navigation-audio coexistence expansion.

Local/CI backend tests: **535/535 PASS**. CI 37920013157 / job 113785418936 passed full Android unit tests, Windows bridge parse/signer parser and assembleDebug. Overall CI FAIL is solely the known CreateArtifact storage quota; no quota retry. A final one-line capture-onset invalidation repair follows that CI without a second CI request; exact final source still requires the Windows full unit suite and signed build in Prepare. Local environment has a JRE but no javac/Android SDK/Gradle; no local Android PASS is claimed. Signed exact-head Windows APK/install and one physical smoke follow with scripts/ASRA-Conversation-MVP-Bridge.ps1, one PowerShell block at a time. Prepare never launches a paid session. Start is a single consumed release. Old C1/repair bridge and custody must not be reused.

DEV stack asra-model-interpreter-dev UPDATE_COMPLETE; Lambda Active / LastUpdateStatus Successful, timeout 28 seconds. Deployed processed template exactly matches the validated MVP template; separate ASRA-CONVERSATION-MVP-20261009-ONE-SMOKE flag confirmed, original C1/repair configuration retained. No OpenAI provider call or physical session has been started.

Physical acceptance: real current location/weather and first real place → rejection retained/different second real place → explanation retains context → explicit current-place approval without redundant confirmation → actual Kakao guidance, no crash/ANR. None is yet attested.

API references: https://developers.openai.com/api/docs/guides/live-delegation ; https://developers.openai.com/api/docs/guides/function-calling ; https://developers.openai.com/api/docs/models/gpt-6.1-sol .
