$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$androidRoot = Join-Path $repoRoot 'app\android'
$gradleVersion = '9.5.0'

# Keep source on D:\ASRA, but keep Gradle binaries/caches on the Windows local disk.
$asraLocalRoot = Join-Path $env:LOCALAPPDATA 'ASRA'
$toolRoot = Join-Path $asraLocalRoot 'Tools'
$gradleUserHome = Join-Path $asraLocalRoot 'GradleCache'
$gradleZip = Join-Path $toolRoot "gradle-$gradleVersion-bin.zip"
$gradleHome = Join-Path $toolRoot "gradle-$gradleVersion"
$expectedSha256 = '553c78f50dafcd54d65b9a444649057857469edf836431389695608536d6b746'

Write-Host "ASRA Phase1 foundation verification" -ForegroundColor Cyan

foreach ($path in @($toolRoot, $gradleUserHome)) {
    if (-not (Test-Path -LiteralPath $path)) {
        New-Item -ItemType Directory -Path $path -Force | Out-Null
    }
}

$env:GRADLE_USER_HOME = $gradleUserHome

if (-not (Test-Path -LiteralPath $gradleHome)) {
    if (-not (Test-Path -LiteralPath $gradleZip)) {
        Invoke-WebRequest "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip" -OutFile $gradleZip
    }

    $actualSha256 = (Get-FileHash -Algorithm SHA256 -LiteralPath $gradleZip).Hash.ToLowerInvariant()
    if ($actualSha256 -ne $expectedSha256) {
        Remove-Item -LiteralPath $gradleZip -Force -ErrorAction SilentlyContinue
        throw "Gradle archive checksum mismatch. Expected $expectedSha256, received $actualSha256"
    }

    Expand-Archive -LiteralPath $gradleZip -DestinationPath $toolRoot -Force
}

$gradle = Join-Path $gradleHome 'bin\gradle.bat'
if (-not (Test-Path -LiteralPath $gradle)) {
    throw "Gradle executable not found at $gradle"
}

if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) {
    $defaultSdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
    if (Test-Path -LiteralPath $defaultSdk) {
        $env:ANDROID_HOME = $defaultSdk
        $env:ANDROID_SDK_ROOT = $defaultSdk
    }
}

if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) {
    throw 'Android SDK was not found. Install Android SDK Platform 36.'
}

python -m json.tool (Join-Path $repoRoot 'shared\contracts\canonical-location.schema.json') | Out-Null

# --no-daemon avoids reusing a damaged daemon process on removable/exFAT-backed workspaces.
& $gradle --no-daemon -p $androidRoot :app:assembleDebug --stacktrace
if ($LASTEXITCODE -ne 0) {
    throw "Android build failed with exit code $LASTEXITCODE"
}

Write-Host "PASS: JSON contract parsed and Android debug APK built." -ForegroundColor Green
Write-Host "APK: $(Join-Path $androidRoot 'app\build\outputs\apk\debug\app-debug.apk')"
Write-Host "NOT RUN: Android physical device, iOS Xcode/Codemagic/TestFlight, Kakao SDK."
