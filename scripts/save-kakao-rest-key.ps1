$ErrorActionPreference = 'Stop'

$gradleDir = Join-Path $env:USERPROFILE '.gradle'
$gradleProps = Join-Path $gradleDir 'gradle.properties'

New-Item -ItemType Directory -Path $gradleDir -Force | Out-Null

$secure = Read-Host "ASRA Kakao REST API Key를 붙여넣고 Enter" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)

try {
    $key = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
}
finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
}

if ([string]::IsNullOrWhiteSpace($key)) {
    throw "REST API Key가 비어 있습니다."
}

$lines = @()
if (Test-Path -LiteralPath $gradleProps) {
    $lines = @(Get-Content -LiteralPath $gradleProps)
}

$lines = @(
    $lines | Where-Object {
        $_ -notmatch '^\s*ASRA_KAKAO_REST_API_KEY\s*='
    }
)

$lines += "ASRA_KAKAO_REST_API_KEY=$key"

$utf8 = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllLines($gradleProps, $lines, $utf8)

$key = $null

Write-Host ""
Write-Host "SAVED:" $gradleProps -ForegroundColor Green
Write-Host "Kakao REST API Key 값은 출력하지 않았습니다."
