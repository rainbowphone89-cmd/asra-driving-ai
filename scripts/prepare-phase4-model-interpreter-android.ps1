$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$gradleProps = Join-Path $env:USERPROFILE '.gradle\gradle.properties'
$buildScript = Join-Path $repoRoot 'scripts\build-android-kakao-debug.ps1'
$apiBaseUrl = 'https://pvbdn6ptwk.execute-api.ap-northeast-2.amazonaws.com/dev'

Write-Host "===== ASRA PHASE4 v0.4.5 MODEL INTERPRETER ANDROID PREP =====" -ForegroundColor Cyan

if (-not (Test-Path -LiteralPath $gradleProps)) {
    throw "Gradle properties not found: $gradleProps"
}

if (-not (Test-Path -LiteralPath $buildScript)) {
    throw "Android build script not found: $buildScript"
}

Write-Host ""
Write-Host "[1] BACKEND HEALTH =====" -ForegroundColor Cyan
$health = Invoke-RestMethod -Uri "$apiBaseUrl/health" -Method Get -TimeoutSec 10

if (-not $health.ok) {
    throw 'ASRA Model Interpreter health check did not return ok=true.'
}

Write-Host "HEALTH_OK=True"
Write-Host "API_BASE_URL=$apiBaseUrl"

Write-Host ""
Write-Host "[2] DEV TOKEN — LOCAL SECURE INPUT =====" -ForegroundColor Cyan
Write-Host "AWS Secrets Manager > asra/model-interpreter/dev 에서 ASRA_BACKEND_DEV_TOKEN 값만 복사하세요." -ForegroundColor Yellow
Write-Host "그 값을 아래 숨김 입력창에 붙여넣으세요. 채팅/GitHub에는 붙여넣지 마세요." -ForegroundColor Yellow

$secure = Read-Host "ASRA_BACKEND_DEV_TOKEN 붙여넣고 Enter" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)

try {
    $devToken = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)

    if ([string]::IsNullOrWhiteSpace($devToken)) {
        throw 'ASRA_BACKEND_DEV_TOKEN is empty.'
    }

    Write-Host ""
    Write-Host "[3] UPDATE USER GRADLE PROPERTIES =====" -ForegroundColor Cyan

    $lines = @(Get-Content -LiteralPath $gradleProps)
    $lines = @($lines | Where-Object {
        $_ -notmatch '^\s*ASRA_MODEL_INTERPRETER_URL\s*=' -and
        $_ -notmatch '^\s*ASRA_MODEL_INTERPRETER_DEV_TOKEN\s*='
    })

    $lines += "ASRA_MODEL_INTERPRETER_URL=$apiBaseUrl"
    $lines += "ASRA_MODEL_INTERPRETER_DEV_TOKEN=$devToken"

    $lines | Set-Content -LiteralPath $gradleProps -Encoding ASCII

    $devToken = $null
    Write-Host "MODEL_INTERPRETER_LOCAL_CONFIGURED=True"

    Write-Host ""
    Write-Host "[4] BUILD v0.4.5 =====" -ForegroundColor Cyan
    & $buildScript

    if ($LASTEXITCODE -ne 0) {
        throw "Android v0.4.5 build failed with exit code $LASTEXITCODE"
    }
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
    $devToken = $null
}
