$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$androidRoot = Join-Path $repoRoot 'app\android'
$globalGradleHome = Join-Path $env:USERPROFILE '.gradle'
$globalProps = Join-Path $globalGradleHome 'gradle.properties'
$toolRoot = Join-Path $env:LOCALAPPDATA 'ASRA\Tools'
$gradleVersion = '9.5.0'
$gradleHome = Join-Path $toolRoot "gradle-$gradleVersion"
$gradle = Join-Path $gradleHome 'bin\gradle.bat'
$builtApk = Join-Path $androidRoot 'app\build\outputs\apk\debug\app-debug.apk'
$outApk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.1.2.apk'

Write-Host "===== ASRA — KAKAO ANDROID DEBUG BUILD =====" -ForegroundColor Cyan

if (-not (Test-Path -LiteralPath $globalProps)) {
    throw "Gradle secret properties not found: $globalProps"
}

$keyLine = Get-Content -LiteralPath $globalProps |
    Where-Object { $_ -match '^\s*ASRA_KAKAO_NATIVE_APP_KEY\s*=\s*\S+' } |
    Select-Object -First 1

if (-not $keyLine) {
    throw 'ASRA_KAKAO_NATIVE_APP_KEY is not configured in the user Gradle properties.'
}

if (-not (Test-Path -LiteralPath $gradle)) {
    Write-Host "Gradle 9.5.0 tools are missing. Bootstrapping through the Phase1 verifier..."
    powershell -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'verify-phase1-foundation.ps1')
    if (-not (Test-Path -LiteralPath $gradle)) {
        throw "Gradle executable not found at $gradle"
    }
}

if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) {
    $defaultSdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
    if (Test-Path -LiteralPath $defaultSdk) {
        $env:ANDROID_HOME = $defaultSdk
        $env:ANDROID_SDK_ROOT = $defaultSdk
    }
}

if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) {
    throw 'Android SDK was not found.'
}

# Use the standard per-user Gradle home. It already contains the private Kakao key
# and is outside the removable D: workspace.
$env:GRADLE_USER_HOME = $globalGradleHome

# Stop only Gradle daemons associated with this Gradle installation/user home.
& $gradle --stop | Out-Null

Remove-Item -LiteralPath $builtApk -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath $outApk -Force -ErrorAction SilentlyContinue

& $gradle --no-daemon -p $androidRoot :app:assembleDebug --stacktrace
if ($LASTEXITCODE -ne 0) {
    throw "Android Kakao debug build failed with exit code $LASTEXITCODE"
}

if (-not (Test-Path -LiteralPath $builtApk)) {
    throw "Fresh APK was not produced: $builtApk"
}

Copy-Item -LiteralPath $builtApk -Destination $outApk -Force

Write-Host ""
Write-Host "BUILD PASS" -ForegroundColor Green
Get-Item -LiteralPath $outApk | Select-Object FullName, Length, LastWriteTime
Get-FileHash -Algorithm SHA256 -LiteralPath $outApk
Write-Host "Kakao Native App Key value was not printed."
