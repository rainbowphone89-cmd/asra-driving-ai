# ASRA V1 — Android Phase 3 Voice Status

Date: 2026-09-20
Track: Android-first
Status: **MILESTONE 1 PHYSICAL PASS / MILESTONE 2 BASELINE PASS / MILESTONE 3 NOT OBSERVED-DEFERRED / MILESTONE 4 LATENCY BASELINE IN PROGRESS**

## Phase 3 scope

Per ASRA_V1_PHASE_MODEL_EXECUTION_PLAN:
- microphone,
- speech input,
- TTS,
- interruption,
- audio session,
- latency,
- navigation-audio priority.

Android-track Phase3 exit still requires physical-device evidence that a voice command works. iOS audio/session parity remains deferred by D-017.

## Milestone 1 — local voice I/O foundation

v0.3.0 intentionally validates device voice plumbing before natural-language navigation actions.

Implemented:
- Android RECORD_AUDIO permission and runtime permission flow,
- Android SpeechRecognizer availability check,
- Korean recognition request (ko-KR),
- partial and final transcript display,
- local Android TextToSpeech initialization in Korean,
- TTS acknowledgement that repeats the recognized phrase,
- recognizer/TTS lifecycle cleanup,
- speech service and TTS service package-visibility queries for Android 11+,
- voice test disabled during active KNSDK guidance for this first milestone.

Not implemented in M1:
- no OpenAI/LLM call,
- no speech-to-navigation execution,
- no destination/waypoint/route mutation from speech,
- no background microphone,
- no Bluetooth/call/screen-off behavior,
- no TBT-vs-AI audio arbitration,
- no voice architecture freeze.

The Android SpeechRecognizer used here is a temporary platform plumbing harness, not the final ASRA STT architecture decision. D-015 allows Phase3 comparison work to begin without a pre-Phase3 comparison blocker.

## Physical gate

Using v0.3.0 while guidance is not active:
1. tap PHASE3 · 음성 I/O 테스트,
2. grant microphone permission if prompted,
3. say a Korean phrase such as "풍기역으로 가자",
4. verify the recognized phrase appears on screen,
5. verify TTS audibly says the acknowledgement containing the recognized phrase.

Physical result: PASS. An initial transient input failure occurred, but retry recognized `풍기역으로 가자`; TTS audibly said the acknowledgement and the UI reported STT recognized / TTS playback requested. Faster delivery occasionally produced `풍경으로 가자`. This is retained as recognition-quality evidence for later robustness/100-scenario testing rather than patched with phrase-specific correction. M1 proves microphone permission + platform STT plumbing + TTS output on the physical Android device. It does not prove navigation command execution, which belongs to Phase4.

## Next exact task

Sync C:\ASRA from main, build/install v0.3.1, start guidance, then run the local voice I/O test while guidance stays active. Confirm STT+TTS work without ending guidance. If a navigation voice prompt overlaps, confirm navigation audio takes priority and ASRA voice can be used again after the prompt.


## Milestone 2 — guidance voice coexistence baseline

Status: **BASELINE PHYSICAL PASS / OVERLAP PREEMPTION PENDING**

v0.3.1 keeps the existing local STT/TTS harness but allows it during active KNSDK guidance. It also adds a narrow native arbitration rule:
- KNSDK `willPlayVoiceGuide` marks navigation voice active,
- active ASRA TextToSpeech is stopped rather than competing with navigation speech,
- active ASRA SpeechRecognizer listening is cancelled when navigation speech begins,
- cancellation caused by navigation priority is not reported as a user-facing STT failure,
- the ASRA voice-test button is re-enabled after `didFinishPlayVoiceGuide`,
- speech still does not execute navigation actions and does not call an LLM.

This is only a coexistence/preemption baseline. Real driving overlap timing, Bluetooth/HFP/A2DP, calls, background/screen-off, late audio chunks, and measured p50/p95 latency remain later Phase3/Phase8 evidence.


## Milestone 3 — navigation-audio preemption physical gate

Status: **NOT OBSERVED / DEFERRED TO REAL-DRIVING QA**

The v0.3.1 code already implements the intended local priority rule. The remaining evidence gap is an actual provider overlap event. While guidance is active, start the ASRA voice I/O flow when a Kakao navigation prompt is likely to occur. PASS requires that an overlapping KNSDK voice prompt remains audible, ASRA SpeechRecognizer/TTS yields rather than competing, and ASRA voice input becomes available again after the KNSDK prompt ends. If no real overlap occurs, the result is simply NOT OBSERVED; do not infer PASS. If overlap occurs and fails, implement the smallest audio arbitration fix.


## Milestone 4 — local voice latency baseline

Status: **IMPLEMENTED / BUILD+PHYSICAL TEST PENDING**

v0.3.2 adds callback-based timing instrumentation without changing voice behavior:
- button tap → SpeechRecognizer ready,
- end-of-speech → final STT result,
- final STT result → TextToSpeech audible-start callback,
- end-of-speech → audible TTS start.

The values are shown in the existing status/voice UI and are intended for 3 quick physical-device samples. They are a local platform baseline only; they are not the final ASRA useful-response latency because no LLM, semantic validation, destination search, or navigation action is included yet. The M3 overlap/preemption event remains unobserved and deferred, not passed.

## Next exact task

Build/install v0.3.2, run three non-guidance Korean voice-I/O trials, and report the four displayed latency values for each trial plus whether STT/TTS still behave normally.
