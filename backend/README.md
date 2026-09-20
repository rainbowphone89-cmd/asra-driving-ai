# ASRA Model Interpreter Backend

This directory contains the Phase 4 model-interpreter control-plane service.

## Safety boundary

The backend does **not** execute navigation. It only converts a spoken-command transcript into a strict structured proposal.

```
speech transcript
  -> ASRA backend
  -> Luna (simple intent/parameters)
  -> optional Terra escalation
  -> strict structured interpretation
  -> Android local validator
  -> Kakao candidate resolution
  -> explicit user confirmation
  -> device-local navigation execution
```

OpenAI API keys stay on the backend and must never be placed in the Android APK or Git repository.

Only the spoken-command text is sent to this interpreter. Current GPS coordinates, Kakao provider candidates, route objects and raw microphone audio are not sent by this service.

## Environment

- `OPENAI_API_KEY` — required server-side secret.
- `ASRA_BACKEND_DEV_TOKEN` — required temporary development bearer token.
- `ASRA_LUNA_MODEL` — optional; defaults to `gpt-5.6-luna`.
- `ASRA_TERRA_MODEL` — optional; defaults to `gpt-5.6-terra`.
- `HOST` — optional; defaults to `127.0.0.1`.
- `PORT` — optional; defaults to `8787`.

## Commands

```powershell
npm --prefix backend test
node backend/scripts/smoke.mjs "영주역 좀 가줘"
node backend/src/server.mjs
```

The smoke command requires `OPENAI_API_KEY` in the environment. Do not paste API keys into chat, source files or GitHub.
