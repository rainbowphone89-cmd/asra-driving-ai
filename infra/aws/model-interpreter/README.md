# ASRA AWS Model Interpreter Deployment

ASRA uses AWS for the Phase4 model-interpreter control plane.

## Development architecture

```
Android STT transcript
  -> API Gateway HTTP API (HTTPS)
  -> Lambda Node.js 24
  -> Secrets Manager
  -> OpenAI Responses API
     -> GPT-5.6 Luna
     -> optional GPT-5.6 Terra escalation
  -> strict structured interpretation
  -> Android local validator
  -> Kakao candidate search
  -> explicit confirmation
  -> device-local KNSDK execution
```

The OpenAI API key stays in AWS Secrets Manager and is never embedded in the Android APK.

The temporary Android-to-backend development bearer token is also stored in the same AWS secret. It is development-only because a static token inside an APK can be extracted; replace it with real app/user authentication before external beta.

## AWS resources

- API Gateway HTTP API
- Lambda (`nodejs24.x`)
- Secrets Manager
- CloudWatch Logs
- CloudFormation/SAM

Default development region: `ap-northeast-2`.

## Development deployment

The deployed DEV stack is managed from the checked-in SAM/CloudFormation template through AWS Core. A local Windows AWS CLI or SAM CLI installation is not required for the current workflow.

The OpenAI Project API key and temporary development bearer token are entered directly in AWS Secrets Manager as the JSON keys `OPENAI_API_KEY` and `ASRA_BACKEND_DEV_TOKEN`. Runtime verification resolves the secret only inside AWS; secret values must not be returned to Work, logs, GitHub, or command output.

The DEV API endpoint is intentionally not published in this repository. Retrieve it from the deployment output in the authorized AWS account and distribute it only to intended testers. The endpoint is not a credential; access must still be protected by authentication, throttling, and monitoring.

For Android v0.4.5, place only `ASRA_MODEL_INTERPRETER_URL` and `ASRA_MODEL_INTERPRETER_DEV_TOKEN` in the local user Gradle properties. The OpenAI key remains server-side.

Do not paste OpenAI API keys or the generated development token into chat.
