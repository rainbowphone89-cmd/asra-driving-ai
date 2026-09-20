$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$template = Join-Path $repoRoot 'infra\aws\model-interpreter\template.yaml'
$gradleProps = Join-Path $env:USERPROFILE '.gradle\gradle.properties'
$stackName = 'asra-model-interpreter-dev'
$secretName = 'asra/model-interpreter/dev'
$region = if ($env:AWS_REGION) { $env:AWS_REGION } else { 'ap-northeast-2' }

Write-Host "===== ASRA MODEL INTERPRETER — AWS DEPLOY =====" -ForegroundColor Cyan
Write-Host "REGION=$region"
Write-Host "STACK=$stackName"
Write-Host "OpenAI key/token values will not be printed." -ForegroundColor DarkGray

if (-not (Get-Command aws -ErrorAction SilentlyContinue)) { throw 'AWS CLI was not found in PATH.' }
if (-not (Get-Command sam -ErrorAction SilentlyContinue)) { throw 'AWS SAM CLI was not found in PATH.' }
if (-not (Test-Path -LiteralPath $template)) { throw "SAM template not found: $template" }

Write-Host ""
Write-Host "[1] AWS AUTH CHECK =====" -ForegroundColor Cyan
$callerArn = (& aws sts get-caller-identity --region $region --query 'Arn' --output text).Trim()
if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($callerArn)) { throw 'AWS authentication check failed.' }
Write-Host "AWS_AUTH_OK=True"

Write-Host ""
Write-Host "[2] OPENAI PROJECT KEY =====" -ForegroundColor Cyan
$openAiSecure = Read-Host "OpenAI API key 붙여넣고 Enter" -AsSecureString
$openAiPtr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($openAiSecure)
$secretFile = Join-Path $env:TEMP ('asra-model-interpreter-secret-' + [guid]::NewGuid().ToString('N') + '.json')

try {
    $openAiKey = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($openAiPtr)
    if ([string]::IsNullOrWhiteSpace($openAiKey)) { throw 'OpenAI API key is empty.' }

    Write-Host ""
    Write-Host "[3] GENERATE DEV TOKEN =====" -ForegroundColor Cyan
    $bytes = New-Object byte[] 32
    [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
    $devToken = [Convert]::ToBase64String($bytes).TrimEnd('=').Replace('+','-').Replace('/','_')

    @{ OPENAI_API_KEY = $openAiKey; ASRA_BACKEND_DEV_TOKEN = $devToken } | ConvertTo-Json -Compress | Set-Content -LiteralPath $secretFile -Encoding UTF8
    $openAiKey = $null
    $secretFileUri = 'file://' + ($secretFile -replace '\\','/')

    Write-Host ""
    Write-Host "[4] CREATE/UPDATE SECRET =====" -ForegroundColor Cyan
    $secretArn = (& aws secretsmanager describe-secret --secret-id $secretName --region $region --query 'ARN' --output text 2>$null)
    if ($LASTEXITCODE -eq 0 -and $secretArn -and $secretArn -ne 'None') {
        & aws secretsmanager put-secret-value --secret-id $secretName --secret-string $secretFileUri --region $region --output json | Out-Null
        if ($LASTEXITCODE -ne 0) { throw 'Failed to update Secrets Manager secret.' }
    } else {
        $secretArn = (& aws secretsmanager create-secret --name $secretName --description 'ASRA Phase4 Model Interpreter development secrets' --secret-string $secretFileUri --region $region --query 'ARN' --output text).Trim()
        if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($secretArn)) { throw 'Failed to create Secrets Manager secret.' }
    }
    Remove-Item -LiteralPath $secretFile -Force -ErrorAction SilentlyContinue
    Write-Host "SECRET_READY=True"

    Write-Host ""
    Write-Host "[5] SAM BUILD =====" -ForegroundColor Cyan
    $buildDir = Join-Path $repoRoot '.aws-sam\build'
    & sam build --template-file $template --build-dir $buildDir
    if ($LASTEXITCODE -ne 0) { throw 'sam build failed.' }

    Write-Host ""
    Write-Host "[6] SAM DEPLOY =====" -ForegroundColor Cyan
    & sam deploy --template-file (Join-Path $buildDir 'template.yaml') --stack-name $stackName --region $region --capabilities CAPABILITY_IAM --resolve-s3 --no-confirm-changeset --no-fail-on-empty-changeset --parameter-overrides "SecretArn=$secretArn"
    if ($LASTEXITCODE -ne 0) { throw 'sam deploy failed.' }

    Write-Host ""
    Write-Host "[7] RESOLVE HTTPS ENDPOINT =====" -ForegroundColor Cyan
    $apiBaseUrl = (& aws cloudformation describe-stacks --stack-name $stackName --region $region --query "Stacks[0].Outputs[?OutputKey=='ApiBaseUrl'].OutputValue | [0]" --output text).Trim()
    if (-not $apiBaseUrl -or -not $apiBaseUrl.StartsWith('https://')) { throw 'Could not resolve HTTPS API URL.' }
    Write-Host "API_BASE_URL=$apiBaseUrl"

    Write-Host ""
    Write-Host "[8] HEALTH CHECK =====" -ForegroundColor Cyan
    $health = Invoke-RestMethod -Uri "$apiBaseUrl/health" -Method Get
    Write-Host "HEALTH_OK=$($health.ok)"

    Write-Host ""
    Write-Host "[9] WRITE ANDROID DEBUG CONFIG =====" -ForegroundColor Cyan
    if (-not (Test-Path -LiteralPath $gradleProps)) { throw "Gradle properties not found: $gradleProps" }
    $lines = @(Get-Content -LiteralPath $gradleProps | Where-Object { $_ -notmatch '^ASRA_MODEL_INTERPRETER_URL=' -and $_ -notmatch '^ASRA_MODEL_INTERPRETER_DEV_TOKEN=' })
    $lines += "ASRA_MODEL_INTERPRETER_URL=$apiBaseUrl"
    $lines += "ASRA_MODEL_INTERPRETER_DEV_TOKEN=$devToken"
    $lines | Set-Content -LiteralPath $gradleProps -Encoding ASCII
    Write-Host "ANDROID_BACKEND_CONFIGURED=True"

    Write-Host ""
    Write-Host "[10] LIVE AWS MODEL TEST =====" -ForegroundColor Cyan
    $headers = @{ Authorization = "Bearer $devToken"; "Content-Type" = "application/json" }
    foreach ($phrase in @('영주역 좀 가줘','음 그 저기 있잖아 그 풍기에 있는 풍기역으로 가자')) {
        $body = @{ transcript = $phrase } | ConvertTo-Json -Compress
        $result = Invoke-RestMethod -Uri "$apiBaseUrl/v1/interpret" -Method Post -Headers $headers -Body $body
        Write-Host "---"
        Write-Host "ACTION_TYPE=$($result.action_type)"
        Write-Host "DESTINATION_QUERY=$($result.destination_query)"
        Write-Host "LOCALITY_HINT=$($result.locality_hint)"
        Write-Host "MODEL_USED=$($result.model_used)"
        Write-Host "ESCALATED=$($result.escalated)"
        Write-Host "TOTAL_TOKENS=$($result.usage.total_tokens)"
    }

    Write-Host ""
    Write-Host "===== AWS MODEL INTERPRETER DEPLOY PASS =====" -ForegroundColor Green
    Write-Host "OpenAI key and dev token were not printed."
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($openAiPtr)
    Remove-Item -LiteralPath $secretFile -Force -ErrorAction SilentlyContinue
    $openAiKey = $null
    $devToken = $null
}
