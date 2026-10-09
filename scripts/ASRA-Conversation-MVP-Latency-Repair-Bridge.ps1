param(
    [ValidateSet('Prepare','Start','Collect')][string]$Mode = 'Prepare',
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{40}$')][string]$ExpectedSha
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$package = 'com.rainbowphone89.asra'
$mvpId = 'ASRA-CONVERSATION-MVP-LATENCY-REPAIR-20261009-ONE-SMOKE'
$stateDir = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpLatencyRepair'
$custody = Join-Path $stateDir 'custody.json'
$apk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.6.2-conversation-mvp-latency.apk'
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
if ($Mode -eq 'Prepare') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'Latency repair physical session was already released. Do not reuse it.' }
    $gradle = Join-Path $env:LOCALAPPDATA 'ASRA\Tools\gradle-9.5.0\bin\gradle.bat'
    if (-not (Test-Path -LiteralPath $gradle)) { throw 'Existing Gradle installation is missing.' }
    $env:GRADLE_USER_HOME = Join-Path $env:LOCALAPPDATA 'ASRA\KakaoGradleCache'
    $props = @(Get-Content -LiteralPath (Join-Path $env:USERPROFILE '.gradle\gradle.properties'))
    $names = @('ASRA_KAKAO_NATIVE_APP_KEY','ASRA_KAKAO_REST_API_KEY','ASRA_MODEL_INTERPRETER_URL','ASRA_MODEL_INTERPRETER_DEV_TOKEN')
    try {
        foreach ($name in $names) {
            $line = $props | Where-Object { $_ -match ('^\s*' + $name + '\s*=\s*\S+') } | Select-Object -First 1
            if (-not $line) { throw "MISSING_LOCAL_CONFIGURATION=$name" }
            [Environment]::SetEnvironmentVariable('ORG_GRADLE_PROJECT_' + $name, ($line -split '=',2)[1].Trim(), 'Process')
        }
        $line = $null; $props = $null
        & $gradle --no-daemon -p (Join-Path $repo 'app\android') :app:testDebugUnitTest --console=plain
        Check-Exit 'Full Android unit suite failed. No install or paid session.'
    } finally { foreach ($name in $names) { [Environment]::SetEnvironmentVariable('ORG_GRADLE_PROJECT_' + $name, $null, 'Process') } }
    $reports = @(Get-ChildItem -LiteralPath (Join-Path $repo 'app\android\app\build\test-results\testDebugUnitTest') -Filter 'TEST-*.xml')
    $total=0; $failed=0; $errors=0; $skipped=0
    foreach ($report in $reports) {
        [xml]$results = Get-Content -LiteralPath $report.FullName -Raw
        $total += [int]$results.testsuite.tests; $failed += [int]$results.testsuite.failures
        $errors += [int]$results.testsuite.errors; $skipped += [int]$results.testsuite.skipped
    }
    if ($total -lt 1525 -or $failed -or $errors -or $skipped) { throw 'FULL_ANDROID_UNIT_RESULTS_NOT_PASS' }
    foreach ($required in @('ConversationMvpLatencyTest','ConversationReadBatchTest')) {
        if (-not ($reports | Where-Object { $_.Name -eq "TEST-com.rainbowphone89.asra.live.$required.xml" })) { throw "MISSING_REPAIR_TEST_REPORT=$required" }
    }
    & (Join-Path $repo 'scripts\build-android-kakao-debug.ps1'); Check-Exit 'Exact-head signed build failed.'
    $tools = Get-ChildItem -LiteralPath (Join-Path $sdk 'build-tools') -Directory | Sort-Object { [version]$_.Name } -Descending | Select-Object -First 1
    $signer = Join-Path $tools.FullName 'apksigner.bat'
    $cert = @(& $signer verify --print-certs $apk); Check-Exit 'APK signer verification failed.'
    $digests = @($cert | ForEach-Object { if ([string]$_ -match '^\s*(?:Signer #\d+|V\d+(?:\.\d+)? Signer):? certificate SHA-256 digest:\s*([a-fA-F0-9]{64})\s*$') { $Matches[1].ToLowerInvariant() } } | Select-Object -Unique)
    if ($digests.Count -ne 1 -or $digests[0] -ne 'f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239') { throw 'SIGNER_LINEAGE_MISMATCH. No install.' }
    $aapt = Join-Path $tools.FullName 'aapt.exe'
    $badging = @(& $aapt dump badging $apk); Check-Exit 'APK package metadata failed.'
    if (-not ($badging | Where-Object { $_ -match "^package: name='com.rainbowphone89.asra' versionCode='53' versionName='0.6.2-conversation-mvp-latency'" })) { throw 'APK_PACKAGE_VERSION_MISMATCH. No install.' }
    $hash = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash
    & $adb install -r $apk; Check-Exit 'Same-signer APK update failed.'
    & $adb shell am force-stop $package; Check-Exit 'Could not keep app stopped.'
    $path = @(& $adb shell pm path $package); Check-Exit 'Installed package path failed.'
    $base = @($path | Where-Object { $_ -match '^package:.*base\.apk\s*$' })
    if ($base.Count -ne 1) { throw 'Installed base APK is ambiguous.' }
    $pull = Join-Path $env:TEMP ('asra-mvp-latency-' + [guid]::NewGuid().ToString('N') + '.apk')
    try {
        & $adb pull ($base[0] -replace '^package:','').Trim() $pull | Out-Null; Check-Exit 'Installed APK readback failed.'
        if ((Get-FileHash -LiteralPath $pull -Algorithm SHA256).Hash -ne $hash) { throw 'INSTALLED_APK_HASH_MISMATCH' }
    } finally { Remove-Item -LiteralPath $pull -Force -ErrorAction SilentlyContinue }
    @{head=$ExpectedSha;apk_sha256=$hash;bytes=(Get-Item -LiteralPath $apk).Length;signer=$digests[0]} | ConvertTo-Json | Set-Content -LiteralPath $custody -Encoding UTF8
    Write-Host "EXACT_HEAD=$ExpectedSha"
    Write-Host "ANDROID_TESTS=$total; FAILURES=$failed; ERRORS=$errors; SKIPPED=$skipped"
    Write-Host 'FULL_ANDROID_UNIT_SUITE=PASS; SIGNED_APK=PASS; SAME_SIGNER_INSTALL_READBACK=PASS'
    Write-Host "APK_PATH=$apk"
    Write-Host "APK_SHA256=$hash"
    Write-Host "APK_SIGNER=$($digests[0])"
    Write-Host 'APP_LAUNCH=NO; PAID_GPT_LIVE_SESSION=NO; NEXT=DEV_LATENCY_REPAIR_UPDATE_AND_READBACK'
    exit 0
}
if (-not (Test-Path -LiteralPath $custody)) { throw 'Prepare has not completed.' }
$record = Get-Content -LiteralPath $custody -Raw | ConvertFrom-Json
if ($record.head -ne $ExpectedSha -or (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $record.apk_sha256) { throw 'Prepared APK/source changed.' }
if ($Mode -eq 'Start') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'LATENCY_REPAIR_ALREADY_RELEASED. Do not delete the marker or retry.' }
    $configured = @(& aws lambda get-function-configuration --function-name asra-model-interpreter-dev --region ap-northeast-2 --query 'Environment.Variables.[ASRA_PRODUCT_MVP_REPAIR_ID,ASRA_PRODUCT_MVP_REPAIR_SOURCE]' --output text --no-cli-pager)
    Check-Exit 'DEV backend configuration could not be checked. No launch.'
    $fields = (($configured -join ' ').Trim() -split '\s+')
    if ($fields.Count -ne 2 -or $fields[0] -ne $mvpId -or $fields[1] -ne $ExpectedSha) { throw 'EXACT_DEV_LATENCY_REPAIR_NOT_READY. No launch.' }
    $startTime = @(& $adb shell "date '+%m-%d %H:%M:%S.000'"); Check-Exit 'Device time query failed.'
    if ($startTime.Count -ne 1 -or $startTime[0] -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000\s*$') { throw 'DEVICE_LOG_TIME_UNAVAILABLE. No launch.' }
    $marker = [IO.File]::Open((Join-Path $stateDir 'start.used'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
    $marker.Dispose()
    $startTime[0].Trim() | Set-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Encoding ASCII
    & $adb shell am start -n "$package/com.rainbowphone89.asra.live.ConversationActivity" | Out-Null; Check-Exit 'Single MVP launch failed. Do not retry or delete the release marker.'
    Write-Host 'ONE_MVP_LATENCY_REPAIR_SMOKE_RELEASED=YES; C1_AND_PRIOR_MVP_IDENTITIES_REUSED=NO'
    Write-Host 'While parked: request a one-hour drive, reject the first place, ask why the second is good, then approve the exact current place naturally.'
    exit 0
}
if (-not (Test-Path -LiteralPath (Join-Path $stateDir 'start.used'))) { throw 'No latency repair physical session was released.' }
$startTime = (Get-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Raw).Trim()
if ($startTime -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000$') { throw 'Invalid saved device log time.' }
$logs = @(& $adb shell "logcat -d -T '$startTime' -s ASRA.MVP:I ASRA.Kakao:I"); Check-Exit 'Read-only smoke log query failed.'
$logs | Where-Object { $_ -match 'TURN=\d+ (?:DELEGATION_RECEIVED|CONTEXT_READY|WEATHER_READY=(?:YES|NO)|PLACE_COUNT=\d+|ETA_READY|CANDIDATE_BOUND|COMMENTARY_SENT|NAV_HANDOFF)|STATE=|FINALIZATION=|CONVERSATION_EXACT_CANDIDATE_VALIDATED=|CONVERSATION_KAKAO_NAVIGATION_STARTED=' }
Write-Host "EXACT_HEAD=$ExpectedSha; APK_SHA256=$($record.apk_sha256); APK_SIGNER=$($record.signer)"
Write-Host 'PHYSICAL_VOICE_WEATHER_PLACE_NAVIGATION_AND_CRASH_RESULT=USER_OBSERVATION_REQUIRED'

