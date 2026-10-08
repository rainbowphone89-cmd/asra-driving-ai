$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
$androidRoot = Join-Path $repoRoot 'app\android'

$secretGradleHome = Join-Path $env:USERPROFILE '.gradle'
$secretProps = Join-Path $secretGradleHome 'gradle.properties'

$asraLocalRoot = Join-Path $env:LOCALAPPDATA 'ASRA'
$toolRoot = Join-Path $asraLocalRoot 'Tools'
$buildGradleHome = Join-Path $asraLocalRoot 'KakaoGradleCache'

$gradleVersion = '9.5.0'
$gradleHome = Join-Path $toolRoot "gradle-$gradleVersion"
$gradle = Join-Path $gradleHome 'bin\gradle.bat'

$builtApk = Join-Path $androidRoot 'app\build\outputs\apk\debug\app-debug-unsigned.apk'
$buildVersion = [regex]::Match((Get-Content (Join-Path $androidRoot 'app\build.gradle.kts') -Raw), 'versionName\s*=\s*"([A-Za-z0-9._-]+)"').Groups[1].Value
if (-not $buildVersion) { throw 'Cannot determine APK version.' }
$outApk = Join-Path $env:USERPROFILE "Downloads\ASRA-kakao-debug-v$buildVersion.apk"
$tempAlignedApk = Join-Path $asraLocalRoot "ASRA-kakao-debug-v$buildVersion-aligned.apk"

Write-Host "===== ASRA — KAKAO ANDROID DEBUG BUILD =====" -ForegroundColor Cyan

if (-not (Test-Path -LiteralPath $secretProps)) {
    throw "Gradle secret properties not found: $secretProps"
}

$propLines = @(Get-Content -LiteralPath $secretProps)

$keyLine = $propLines |
    Where-Object { $_ -match '^\s*ASRA_KAKAO_NATIVE_APP_KEY\s*=\s*\S+' } |
    Select-Object -First 1

if (-not $keyLine) {
    throw 'ASRA_KAKAO_NATIVE_APP_KEY is not configured in the user Gradle properties.'
}

$userLine = $propLines |
    Where-Object { $_ -match '^\s*ASRA_KAKAO_USER_KEY\s*=\s*\S+' } |
    Select-Object -First 1

$restKeyLine = $propLines |
    Where-Object { $_ -match '^\s*ASRA_KAKAO_REST_API_KEY\s*=\s*\S+' } |
    Select-Object -First 1

$modelInterpreterUrlLine = $propLines |
    Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_URL\s*=\s*\S+' } |
    Select-Object -First 1

$modelInterpreterTokenLine = $propLines |
    Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_DEV_TOKEN\s*=\s*\S+' } |
    Select-Object -First 1

$nativeKey = ($keyLine -split '=', 2)[1].Trim()
$userKey = if ($userLine) { ($userLine -split '=', 2)[1].Trim() } else { 'asra-debug-user' }
$restKey = if ($restKeyLine) { ($restKeyLine -split '=', 2)[1].Trim() } else { '' }
$modelInterpreterUrl = if ($modelInterpreterUrlLine) { ($modelInterpreterUrlLine -split '=', 2)[1].Trim() } else { '' }
$modelInterpreterToken = if ($modelInterpreterTokenLine) { ($modelInterpreterTokenLine -split '=', 2)[1].Trim() } else { '' }

if ([string]::IsNullOrWhiteSpace($nativeKey)) {
    throw 'ASRA_KAKAO_NATIVE_APP_KEY is empty.'
}

if (-not (Test-Path -LiteralPath $gradle)) {
    throw "Gradle executable not found at $gradle. Run verify-phase1-foundation.ps1 once first."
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

New-Item -ItemType Directory -Path $buildGradleHome -Force | Out-Null

# Keep Gradle caches isolated from C:\Users\<user>\.gradle.
# The user .gradle directory is used only as the secret source.
$env:GRADLE_USER_HOME = $buildGradleHome

# Pass project properties through environment variables so the secret is not
# copied into the isolated Gradle cache and is not printed on the command line.
$env:ORG_GRADLE_PROJECT_ASRA_KAKAO_NATIVE_APP_KEY = $nativeKey
$env:ORG_GRADLE_PROJECT_ASRA_KAKAO_USER_KEY = $userKey
$env:ORG_GRADLE_PROJECT_ASRA_KAKAO_REST_API_KEY = $restKey
$env:ORG_GRADLE_PROJECT_ASRA_MODEL_INTERPRETER_URL = $modelInterpreterUrl
$env:ORG_GRADLE_PROJECT_ASRA_MODEL_INTERPRETER_DEV_TOKEN = $modelInterpreterToken
$env:ORG_GRADLE_PROJECT_ASRA_MANUAL_DEBUG_SIGNING = 'true'

$modelInterpreterConfigured =
    -not [string]::IsNullOrWhiteSpace($modelInterpreterUrl) -and
    -not [string]::IsNullOrWhiteSpace($modelInterpreterToken)

$nativeKey = $null
$userKey = $null
$restKey = $null
$modelInterpreterUrl = $null
$modelInterpreterToken = $null

# Clean only the isolated journal in case a previous interrupted ASRA build left it damaged.
$journal = Join-Path $buildGradleHome 'caches\journal-1'
Remove-Item -LiteralPath $journal -Recurse -Force -ErrorAction SilentlyContinue

& $gradle --stop | Out-Null

Remove-Item -LiteralPath $builtApk -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath $outApk -Force -ErrorAction SilentlyContinue
Remove-Item -LiteralPath $tempAlignedApk -Force -ErrorAction SilentlyContinue

try {
    & $gradle --no-daemon -p $androidRoot :app:assembleDebug --stacktrace

    if ($LASTEXITCODE -ne 0) {
        throw "Android Kakao debug build failed with exit code $LASTEXITCODE"
    }

    if (-not (Test-Path -LiteralPath $builtApk)) {
        throw "Fresh unsigned APK was not produced: $builtApk"
    }

    $sdkRoot = if ($env:ANDROID_SDK_ROOT) {
        $env:ANDROID_SDK_ROOT
    }
    elseif ($env:ANDROID_HOME) {
        $env:ANDROID_HOME
    }
    else {
        Join-Path $env:LOCALAPPDATA 'Android\Sdk'
    }

    $buildTools = Get-ChildItem -LiteralPath (Join-Path $sdkRoot 'build-tools') -Directory -ErrorAction Stop |
        Sort-Object { [version]$_.Name } -Descending |
        Select-Object -First 1

    if (-not $buildTools) {
        throw "Android build-tools were not found under $sdkRoot"
    }

    $zipalign = Join-Path $buildTools.FullName 'zipalign.exe'
    $apksigner = Join-Path $buildTools.FullName 'apksigner.bat'
    $debugKeystore = Join-Path $env:USERPROFILE '.android\debug.keystore'

    foreach ($requiredPath in @($zipalign, $apksigner, $debugKeystore)) {
        if (-not (Test-Path -LiteralPath $requiredPath)) {
            throw "Required signing file was not found: $requiredPath"
        }
    }

    & $zipalign -f -P 16 4 $builtApk $tempAlignedApk
    if ($LASTEXITCODE -ne 0) {
        throw "zipalign failed with exit code $LASTEXITCODE"
    }

    & $apksigner sign `
        --ks $debugKeystore `
        --ks-key-alias androiddebugkey `
        --ks-pass pass:android `
        --key-pass pass:android `
        --out $outApk `
        $tempAlignedApk

    if ($LASTEXITCODE -ne 0) {
        throw "APK signing failed with exit code $LASTEXITCODE"
    }

    & $apksigner verify --verbose $outApk
    if ($LASTEXITCODE -ne 0) {
        throw "APK signature verification failed with exit code $LASTEXITCODE"
    }

    Write-Host ""
    Write-Host "BUILD PASS" -ForegroundColor Green
    Write-Host "SIGNATURE PASS" -ForegroundColor Green
    Get-Item -LiteralPath $outApk | Select-Object FullName, Length, LastWriteTime
    Get-FileHash -Algorithm SHA256 -LiteralPath $outApk
    Write-Host "Kakao key values were not printed."
    Write-Host "MODEL_INTERPRETER_CONFIGURED=$modelInterpreterConfigured"
    if (-not $restKeyLine) {
        Write-Host "NOTE: ASRA_KAKAO_REST_API_KEY is not configured; destination search will be disabled in this APK." -ForegroundColor Yellow
    }
}
finally {
    Remove-Item -LiteralPath $tempAlignedApk -Force -ErrorAction SilentlyContinue
    Remove-Item Env:ORG_GRADLE_PROJECT_ASRA_KAKAO_NATIVE_APP_KEY -ErrorAction SilentlyContinue
    Remove-Item Env:ORG_GRADLE_PROJECT_ASRA_KAKAO_USER_KEY -ErrorAction SilentlyContinue
    Remove-Item Env:ORG_GRADLE_PROJECT_ASRA_KAKAO_REST_API_KEY -ErrorAction SilentlyContinue
    Remove-Item Env:ORG_GRADLE_PROJECT_ASRA_MODEL_INTERPRETER_URL -ErrorAction SilentlyContinue
    Remove-Item Env:ORG_GRADLE_PROJECT_ASRA_MODEL_INTERPRETER_DEV_TOKEN -ErrorAction SilentlyContinue
    Remove-Item Env:ORG_GRADLE_PROJECT_ASRA_MANUAL_DEBUG_SIGNING -ErrorAction SilentlyContinue
}
