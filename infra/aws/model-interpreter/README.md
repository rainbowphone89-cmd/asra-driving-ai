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

## One-command development deploy

Prerequisites on the Windows PC:
- AWS CLI authenticated to the intended ASRA AWS account
- AWS SAM CLI
- an OpenAI Project API key with required Responses API/model access

Run from `C:\ASRA`:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\deploy-model-interpreter-aws.ps1
```

The script:
1. checks AWS authentication,
2. securely prompts locally for the OpenAI API key,
3. generates a random development bearer token,
4. creates/updates `asra/model-interpreter/dev` in Secrets Manager,
5. SAM-builds and deploys the stack,
6. health-checks the HTTPS endpoint,
7. writes only the HTTPS endpoint + temporary backend token into the local user Gradle properties,
8. runs two live model interpretation calls.

Do not paste OpenAI API keys or the generated development token into chat.
