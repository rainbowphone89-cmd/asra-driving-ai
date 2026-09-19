$ErrorActionPreference = 'Stop'

Write-Host "===== ASRA — KAKAO ANDROID REGISTRATION INFO =====" -ForegroundColor Cyan

$packageName = 'com.rainbowphone89.asra'
$keystore = Join-Path $env:USERPROFILE '.android\debug.keystore'

$keytool = $null
if ($env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME 'bin\keytool.exe'
    if (Test-Path -LiteralPath $candidate) {
        $keytool = $candidate
    }
}
if (-not $keytool) {
    $cmd = Get-Command keytool.exe -ErrorAction SilentlyContinue
    if ($cmd) { $keytool = $cmd.Source }
}
if (-not $keytool) {
    throw 'keytool.exe를 찾지 못했습니다. JDK 17 JAVA_HOME을 확인하세요.'
}

if (-not (Test-Path -LiteralPath $keystore)) {
    throw "Android debug keystore를 찾지 못했습니다: $keystore"
}

$tempCert = Join-Path $env:TEMP ("asra-debug-cert-" + $PID + ".cer")
try {
    & $keytool -exportcert -alias androiddebugkey -keystore $keystore -storepass android -keypass android -file $tempCert | Out-Null

    if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $tempCert)) {
        throw 'debug certificate export에 실패했습니다.'
    }

    $certBytes = [System.IO.File]::ReadAllBytes($tempCert)
    $sha1 = [System.Security.Cryptography.SHA1]::Create()
    try {
        $digest = $sha1.ComputeHash($certBytes)
    } finally {
        $sha1.Dispose()
    }

    $keyHash = [Convert]::ToBase64String($digest)

    Write-Host ""
    Write-Host "PACKAGE_NAME=$packageName" -ForegroundColor Green
    Write-Host "DEBUG_KEY_HASH=$keyHash" -ForegroundColor Green
    Write-Host ""
    Write-Host "이 두 값은 Kakao Developers Android 플랫폼 등록에 사용합니다."
    Write-Host "Native App Key 값은 이 스크립트가 출력하거나 저장하지 않습니다."
}
finally {
    Remove-Item -LiteralPath $tempCert -Force -ErrorAction SilentlyContinue
}
