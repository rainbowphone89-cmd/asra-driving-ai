# ASRA V1 — Android Phase 3 Voice Status

Date: 2026-09-20
Track: Android-first
Status: **MILESTONE 1 IMPLEMENTED / BUILD+PHYSICAL TEST PENDING**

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

PASS proves microphone permission + platform STT plumbing + TTS output on the physical Android device. It does not prove navigation command execution, which belongs to Phase4, nor audio coexistence during guidance, which is a later Phase3 milestone.

## Next exact task

Sync C:\ASRA from main, build/install v0.3.0, perform the non-guidance Korean voice I/O physical test, and report the recognized phrase plus whether TTS was audible.
