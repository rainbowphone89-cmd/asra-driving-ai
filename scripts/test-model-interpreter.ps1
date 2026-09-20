$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$smoke = Join-Path $repoRoot 'backend\scripts\smoke.mjs'

if (-not (Test-Path -LiteralPath $smoke)) {
    throw "Model interpreter smoke script not found: $smoke"
}

$node = Get-Command node -ErrorAction SilentlyContinue
if (-not $node) {
    throw 'Node.js was not found in PATH. Install Node.js 20+ before this smoke test.'
}

Write-Host "===== ASRA MODEL INTERPRETER LIVE SMOKE =====" -ForegroundColor Cyan
Write-Host "The OpenAI API key is entered locally and is never printed." -ForegroundColor DarkGray

$secure = Read-Host "OpenAI API key 붙여넣고 Enter" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)

try {
    $apiKey = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)

    if ([string]::IsNullOrWhiteSpace($apiKey)) {
        throw 'OpenAI API key is empty.'
    }

    $env:OPENAI_API_KEY = $apiKey
    $apiKey = $null

    Write-Host ""
    Write-Host "[1] SIMPLE / COLLOQUIAL =====" -ForegroundColor Cyan
    & node $smoke "영주역 좀 가줘"
    if ($LASTEXITCODE -ne 0) {
        throw "Simple model-interpreter smoke failed with exit code $LASTEXITCODE"
    }

    Write-Host ""
    Write-Host "[2] CONTEXTUAL / HESITATION =====" -ForegroundColor Cyan
    & node $smoke "음 그 저기 있잖아 그 풍기에 있는 풍기역으로 가자"
    if ($LASTEXITCODE -ne 0) {
        throw "Contextual model-interpreter smoke failed with exit code $LASTEXITCODE"
    }

    Write-Host ""
    Write-Host "===== MODEL INTERPRETER LIVE SMOKE PASS =====" -ForegroundColor Green
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
    Remove-Item Env:OPENAI_API_KEY -ErrorAction SilentlyContinue
}
