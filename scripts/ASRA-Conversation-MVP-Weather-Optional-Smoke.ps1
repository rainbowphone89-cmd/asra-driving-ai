param(
    [Parameter(Mandatory=$true)][ValidateSet('Start','Collect')][string]$Mode,
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{40}$')][string]$ExpectedSha
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$package = 'com.rainbowphone89.asra'
$mvpId = 'ASRA-CONVERSATION-MVP-WEATHER-OPTIONAL-20261010-ONE-SMOKE'
$stateDir = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpWeatherOptionalSmoke'
$custody = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpWeatherOptionalPrepare\custody.json'
$apk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.6.3-conversation-mvp-weather-optional.apk'
function Check-Exit([string]$message) { if ($LASTEXITCODE -ne 0) { throw $message } }
$head = (& git -C $repo rev-parse HEAD).Trim(); Check-Exit 'Cannot read HEAD.'
if ($head -ne $ExpectedSha) { throw "HEAD_MISMATCH=$head" }
if (& git -C $repo status --porcelain --untracked-files=no) { throw 'Tracked local changes exist; do not overwrite them.' }
if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$sdk = if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { $env:ANDROID_HOME }
$adb = Join-Path $sdk 'platform-tools\adb.exe'
if (-not (Test-Path -LiteralPath $adb)) { throw 'Existing ADB was not found.' }
$devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' }); Check-Exit 'ADB device query failed.'
if ($devices.Count -ne 1) { throw 'Exactly one connected Android device is required.' }
New-Item -ItemType Directory -Force -Path $stateDir | Out-Null
if (-not (Test-Path -LiteralPath $custody)) { throw 'Prepare has not completed.' }
$record = Get-Content -LiteralPath $custody -Raw | ConvertFrom-Json
if ($record.head -ne $ExpectedSha -or (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $record.apk_sha256) { throw 'Prepared APK/source changed.' }
if ($Mode -eq 'Start') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'WEATHER_OPTIONAL_ALREADY_RELEASED. Do not delete the marker or retry.' }
    $configured = @(& aws lambda get-function-configuration --function-name asra-model-interpreter-dev --region ap-northeast-2 --query 'Environment.Variables.[ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_ID,ASRA_PRODUCT_MVP_WEATHER_OPTIONAL_SOURCE]' --output text --no-cli-pager)
    Check-Exit 'DEV backend configuration could not be checked. No launch.'
    $fields = (($configured -join ' ').Trim() -split '\s+')
    if ($fields.Count -ne 2 -or $fields[0] -ne $mvpId -or $fields[1] -ne $ExpectedSha) { throw 'EXACT_DEV_WEATHER_OPTIONAL_NOT_READY. No launch.' }
    $startTime = @(& $adb shell "date '+%m-%d %H:%M:%S.000'"); Check-Exit 'Device time query failed.'
    if ($startTime.Count -ne 1 -or $startTime[0] -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000\s*$') { throw 'DEVICE_LOG_TIME_UNAVAILABLE. No launch.' }
    $marker = [IO.File]::Open((Join-Path $stateDir 'start.used'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
    $marker.Dispose()
    $startTime[0].Trim() | Set-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Encoding ASCII
    & $adb shell am start -n "$package/com.rainbowphone89.asra.live.ConversationActivity" | Out-Null; Check-Exit 'Single MVP launch failed. Do not retry or delete the release marker.'
    Write-Host 'ONE_MVP_WEATHER_OPTIONAL_SMOKE_RELEASED=YES; ALL_PRIOR_IDENTITIES_REUSED=NO'
    Write-Host 'While parked: request a one-hour drive, reject the first place, ask why the second is good, then approve the exact current place naturally.'
    exit 0
}
if (-not (Test-Path -LiteralPath (Join-Path $stateDir 'start.used'))) { throw 'No weather optional physical session was released.' }
$startTime = (Get-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Raw).Trim()
if ($startTime -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000$') { throw 'Invalid saved device log time.' }
$logs = @(& $adb shell "logcat -d -T '$startTime' -s ASRA.MVP:I ASRA.Kakao:I"); Check-Exit 'Read-only smoke log query failed.'
$logs | Where-Object { $_ -match 'TURN=\d+ (?:DELEGATION_RECEIVED|CONTEXT_READY|WEATHER_READY=(?:YES|NO)|PLACE_COUNT=\d+|ETA_READY|CANDIDATE_BOUND|COMMENTARY_SENT|NAV_HANDOFF|BUNDLE_FAIL=(?:CONTEXT|WEATHER_REQUEST|PLACE|ETA|FINAL_SELECTION))|STATE=|FINALIZATION=|CONVERSATION_EXACT_CANDIDATE_VALIDATED=|CONVERSATION_KAKAO_NAVIGATION_STARTED=' }
Write-Host "EXACT_HEAD=$ExpectedSha; APK_SHA256=$($record.apk_sha256); APK_SIGNER=$($record.signer)"
Write-Host 'PHYSICAL_VOICE_WEATHER_PLACE_NAVIGATION_AND_CRASH_RESULT=USER_OBSERVATION_REQUIRED'
