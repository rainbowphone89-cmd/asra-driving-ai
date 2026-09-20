# ASRA V1 — Android Phase 3 Voice Status

Date: 2026-09-20
Track: Android-first
Status: **ANDROID PHASE3 BASELINE CLOSED PASS / ADVANCED EDGE CASES DEFERRED**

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

Status: **PHYSICAL PASS**

v0.3.2 adds callback-based timing instrumentation without changing voice behavior:
- button tap → SpeechRecognizer ready,
- end-of-speech → final STT result,
- final STT result → TextToSpeech audible-start callback,
- end-of-speech → audible TTS start.

The values are shown in the existing status/voice UI and are intended for 3 quick physical-device samples. They are a local platform baseline only; they are not the final ASRA useful-response latency because no LLM, semantic validation, destination search, or navigation action is included yet. The M3 overlap/preemption event remains unobserved and deferred, not passed.

## Next exact task

Physical baseline captured. User-reported speech-end→STT samples: 147, 123, 138 ms. Three additional video-recorded samples: mic-ready 87/77/73 ms; speech-end→STT 111/142/130 ms; STT→TTS audible start 13/17/13 ms; speech-end→audible TTS 124/159/144 ms. Across all six STT samples, mean ≈132 ms with 111–147 ms range. These are local Android callback timings and are not the final ASRA end-to-end voice latency.


## Milestone 5 — user barge-in interruption

Status: **PHYSICAL PASS**

v0.3.3 adds a narrow interruption behavior required by the Phase3 plan:
- if ASRA local TTS is still speaking when the user initiates another voice test, the current TTS is stopped immediately,
- the previous utterance id is cleared,
- the app then starts a fresh SpeechRecognizer cycle,
- navigation voice still has higher priority than this user barge-in path,
- no speech-to-navigation action and no LLM/API call is added.

Physical PASS requires: long first acknowledgement is audibly cut off by the second voice-button press, the second spoken phrase is recognized, and a new acknowledgement is spoken.

## Next exact task

Physical PASS: while the first ASRA TTS was still speaking, a second voice-I/O action immediately stopped it, recognized a new sentence, and produced a new TTS acknowledgement.


## Milestone 6 — Android audio focus baseline

Status: **PHYSICAL PASS**

v0.3.4 adds explicit Android audio-focus ownership around ASRA TTS:
- ASRA requests `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` immediately before speaking,
- speech uses `USAGE_ASSISTANCE_NAVIGATION_GUIDANCE` + `CONTENT_TYPE_SPEECH`,
- focus is abandoned on TTS completion, TTS error, user barge-in, navigation-voice preemption, and Activity destruction,
- permanent/transient focus loss stops ASRA TTS,
- focus denial prevents ASRA from speaking over the current focus owner,
- no speech-to-navigation execution and no LLM/API call is added.

Physical PASS requires another media source on the phone to duck/lower while ASRA TTS speaks and recover when ASRA releases focus, plus normal ASRA TTS with no competing media.

## Next exact task

Physical PASS: background audio ducked while ASRA TTS was active, recovered after TTS ended, and ASRA TTS remained normal with no competing media. Android Phase3 baseline exit is complete. Navigation-prompt overlap remains NOT OBSERVED; Bluetooth/HFP/A2DP, calls, background/screen-off, noisy cabin, and other real-driving edge cases are deferred to later Phase8 regression rather than being falsely marked PASS.


## Android Phase3 exit

Status: **PASS — ANDROID BASELINE TRACK**

Physical evidence covers microphone permission, Korean STT, TTS, guidance coexistence baseline, local latency, user barge-in, and Android audio focus/media ducking. M3 provider overlap was not observed and is deferred. Bluetooth/HFP/A2DP, calls, background/screen-off, noisy-cabin robustness, and large scenario benchmarking remain Phase8/late-Phase3 regression items. No LLM or speech-to-navigation execution occurred in Phase3.
