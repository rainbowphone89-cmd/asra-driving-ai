param(
    [ValidateSet('Deploy','ResumeDeploy','DeployAscii','RunSmoke')][string]$Mode = 'Deploy',
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{40}$')][string]$ExpectedSha
)
$ErrorActionPreference = 'Stop'
$env:AWS_CLI_FILE_ENCODING = 'UTF-8'
$repo = Split-Path -Parent $PSScriptRoot
$region = 'ap-northeast-2'
$stackName = 'asra-model-interpreter-dev'
$repairId = 'asra-c1-commentary-repair-20261009-v1'
$sourceHead = 'e55fa658e02749502b31c967d4bf6a12a97589ac'
$sourceTree = '98705a49b1d7cbfad069ac8c92d1d91f78020160'
$originalId = 'ASRA-C1-20261009-ONE-SMOKE'
$originalHash = 'FEBBBFAA1D8ECDBF4F645CA772E7822945F55772B8F03A3DCB6CD78924F3C9A9'
$repairHash = '081A33A5990BBFEF51C4AB1C801B8F73B2D2B96FEC4F93ADEB36DE814CE5D3E4'
$stateDir = Join-Path $env:LOCALAPPDATA ('ASRA\C1-Repair\' + $repairId)
$originalApk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.6.0-c1.apk'
$originalCustody = Join-Path $env:LOCALAPPDATA 'ASRA\C1\custody.json'
$repairApk = Join-Path $stateDir 'ASRA-c1-commentary-repair-e55fa658.apk'
$utf8 = New-Object Text.UTF8Encoding($false)
function Check-Exit([string]$message) { if ($LASTEXITCODE -ne 0) { throw $message } }
function Assert-Head {
    $head = (& git -C $repo rev-parse HEAD).Trim(); Check-Exit 'Cannot read verification source.'
    if ($head -ne $ExpectedSha) { throw 'Verification source HEAD mismatch.' }
    if (& git -C $repo status --porcelain --untracked-files=no) { throw 'Tracked verification source changes exist.' }
    & git -C $repo merge-base --is-ancestor $sourceHead $ExpectedSha; Check-Exit 'Repair APK source is not an ancestor.'
    & git -C $repo diff --quiet $sourceHead $ExpectedSha -- app/android scripts/build-android-kakao-debug.ps1
    Check-Exit 'Android/build inputs changed. Do not replace the frozen APK.'
}
function Write-Once([string]$path, [string]$content) {
    $stream = [IO.File]::Open($path, [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
    try { $bytes = $utf8.GetBytes($content); $stream.Write($bytes, 0, $bytes.Length) } finally { $stream.Dispose() }
    (Get-Item -LiteralPath $path).IsReadOnly = $true
}
function Get-AwsJson([string[]]$arguments) {
    $lines = & aws @arguments --region $region --output json --no-cli-pager
    Check-Exit 'AWS read or planning operation failed. No launch authorized.'
    return (($lines -join "`n") | ConvertFrom-Json)
}
function Save-ProcessedTemplate([string]$path, [string]$changeSet='') {
    $arguments = @('--read-ascii',$path)
    if ($changeSet) { $arguments += $changeSet }
    & node (Join-Path $repo 'backend\scripts\c1-repair-template.mjs') @arguments
    Check-Exit 'ASCII-safe template read failed. No execution or launch.'
    (Get-Item -LiteralPath $path).IsReadOnly = $true
}
function Resource-Identity([object]$resources) {
    $ids = @($resources.StackResources | Sort-Object LogicalResourceId | ForEach-Object {
        [ordered]@{ logical=$_.LogicalResourceId; physical=$_.PhysicalResourceId; type=$_.ResourceType }
    })
    return (ConvertTo-Json -InputObject $ids -Depth 10 -Compress)
}
function Get-Ledger([string]$keyFile, [string]$table) {
    $r = Get-AwsJson @('dynamodb','get-item','--table-name',$table,'--key',("file://" + $keyFile),'--consistent-read')
    return $r.Item
}
function Assert-SameLedger([object]$expected, [object]$observed) {
    if (-not $observed -or $observed.pk.S -cne $expected.pk.S -or $observed.version.N -cne $expected.version.N -or $observed.data.S -cne $expected.data.S) {
        throw 'Original ledger changed. Stop and preserve evidence.'
    }
}
function Assert-Custody {
    if ((Get-FileHash -LiteralPath $originalApk -Algorithm SHA256).Hash -ne $originalHash -or
        (Get-FileHash -LiteralPath (Join-Path $stateDir 'original-retained.apk') -Algorithm SHA256).Hash -ne $originalHash -or
        (Get-FileHash -LiteralPath $repairApk -Algorithm SHA256).Hash -ne $repairHash) { throw 'Frozen APK custody mismatch.' }
    $build = Get-Content -Raw -LiteralPath (Join-Path $stateDir 'build-custody.json') | ConvertFrom-Json
    if ($build.repair_identity -ne $repairId -or $build.apk_source_head -ne $sourceHead -or $build.apk_source_tree -ne $sourceTree -or
        $build.apk_sha256 -ne $repairHash -or $build.apk_bytes -ne 120201890 -or $build.installed -ne $false -or $build.started -ne $false -or
        (Get-FileHash -LiteralPath $originalCustody -Algorithm SHA256).Hash -ne $build.original_custody_sha256 -or
        (Get-FileHash -LiteralPath (Join-Path $stateDir 'original-custody-preserved.json') -Algorithm SHA256).Hash -ne $build.original_custody_sha256) {
        throw 'Original/repair custody mismatch. No reset or overwrite permitted.'
    }
}
function Find-Adb {
    $command = Get-Command adb -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    $sdk = if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } elseif ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    $path = Join-Path $sdk 'platform-tools\adb.exe'
    if (-not (Test-Path -LiteralPath $path)) { throw 'ADB required to prevent an unintended app launch.' }
    return $path
}
function Status-Only([string]$url, [hashtable]$headers, [int]$expected, [string]$body='{}', [string]$errorCode='unauthorized') {
    try {
        $r = Invoke-WebRequest -UseBasicParsing -Uri $url -Method Post -Headers $headers -ContentType 'application/json' -Body $body -TimeoutSec 25
        $code = [int]$r.StatusCode; $content = $r.Content
    } catch {
        if (-not $_.Exception.Response) { throw 'HTTP gate failed without a status.' }
        $code = [int]$_.Exception.Response.StatusCode
        $content = $_.ErrorDetails.Message
        if (-not $content) {
            $reader = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
            try { $content = $reader.ReadToEnd() } finally { $reader.Dispose() }
        }
    }
    if ($code -ne $expected) { throw 'Unexpected HTTP gate status.' }
    if (($content | ConvertFrom-Json).error -ne $errorCode) { throw 'Unexpected HTTP gate error contract.' }
}
if ($Mode -eq 'RunSmoke') {
    Assert-Head
    Assert-Custody
    & git -C $repo diff --quiet 'e0d4f7ce26bd4654b434d2cf5e954828c08c91e4' $ExpectedSha -- backend/src backend/scripts/c1-inline-template.mjs
    Check-Exit 'Frozen server runtime changed. No launch.'
    if (-not (Get-Command aws -ErrorAction SilentlyContinue) -or -not (Get-Command node -ErrorAction SilentlyContinue)) { throw 'Existing AWS CLI and Node required.' }
    foreach ($name in @('launch-preflight.json','launch-active-template.json','launch-installed-base.apk','launch-once.json','smoke-events.json','smoke-summary.json')) {
        if (Test-Path -LiteralPath (Join-Path $stateDir $name)) { throw 'Smoke evidence already exists. Do not rerun/reset/rearm.' }
    }
    foreach ($name in @('deployment.json','installation.json','installation-attempt.json','pre-repair-installed-base.apk','repair-installed-base.apk')) {
        if (-not (Get-Item -LiteralPath (Join-Path $stateDir $name)).IsReadOnly) { throw 'Installation/deployment evidence must be immutable.' }
    }
    $deployment = Get-Content -Raw -LiteralPath (Join-Path $stateDir 'deployment.json') | ConvertFrom-Json
    $installation = Get-Content -Raw -LiteralPath (Join-Path $stateDir 'installation.json') | ConvertFrom-Json
    foreach ($record in @($deployment,$installation)) {
        if ($record.repair_identity -ne $repairId -or $record.verification_head -ne 'e0d4f7ce26bd4654b434d2cf5e954828c08c91e4' -or $record.apk_source_head -ne $sourceHead -or $record.apk_sha256 -ne $repairHash -or $record.started -ne $false) { throw 'Frozen deployment/installation record mismatch.' }
    }
    if ($deployment.original_preserved -ne $true -or $deployment.repair_item_absent -ne $true -or $installation.installed -ne $true -or $installation.installed_apk_readback -ne $true -or $installation.signer_sha256 -ne 'f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239') { throw 'Installation gates not attested.' }
    if ((Get-FileHash -LiteralPath (Join-Path $stateDir 'pre-repair-installed-base.apk') -Algorithm SHA256).Hash -ne $originalHash -or (Get-FileHash -LiteralPath (Join-Path $stateDir 'repair-installed-base.apk') -Algorithm SHA256).Hash -ne $repairHash) { throw 'Retained installed original/repair hash mismatch. No launch.' }
    $stage = $deployment.stage
    $stages = @(Get-ChildItem -LiteralPath $stateDir -Directory -Filter 'dev-update-*' | Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'ascii-change-set.json') })
    if ($stages.Count -ne 1 -or $stages[0].FullName -ne $stage) { throw 'Expected one retained successful ASCII deployment stage.' }
    $adb = Find-Adb
    $devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' }); Check-Exit 'Device inspection failed.'
    if ($devices.Count -ne 1) { throw 'Exactly one parked device required.' }
    $deviceSerial = ($devices[0] -split '\s+')[0]
    & $adb -s $deviceSerial shell am force-stop com.rainbowphone89.asra; Check-Exit 'Preflight force-stop failed.'
    $paths = @(& $adb -s $deviceSerial shell pm path com.rainbowphone89.asra | Where-Object { $_ -match '^package:.*base\.apk\s*$' }); Check-Exit 'Installed APK inspection failed.'
    if ($paths.Count -ne 1) { throw 'Expected one installed base APK.' }
    $installedCopy = Join-Path $stateDir 'launch-installed-base.apk'
    & $adb -s $deviceSerial pull ($paths[0].Trim() -replace '^package:','') $installedCopy | Out-Null; Check-Exit 'Launch APK evidence pull failed.'
    (Get-Item -LiteralPath $installedCopy).IsReadOnly = $true
    if ((Get-FileHash -LiteralPath $installedCopy -Algorithm SHA256).Hash -ne $repairHash) { throw 'Actual installed APK changed. No launch.' }
    $caller = Get-AwsJson @('sts','get-caller-identity')
    $stacks = (Get-AwsJson @('cloudformation','describe-stacks','--stack-name',$stackName)).Stacks
    $plan = Get-Content -Raw -LiteralPath (Join-Path $stage 'ascii-change-set.json') | ConvertFrom-Json
    if ($stacks.Count -ne 1 -or $stacks[0].StackStatus -ne 'UPDATE_COMPLETE' -or $stacks[0].StackId -ne $plan.StackId -or ($stacks[0].StackId -split ':')[4] -ne $caller.Account) { throw 'Stable reviewed DEV stack required.' }
    $resources = Get-AwsJson @('cloudformation','describe-stack-resources','--stack-name',$stackName)
    $identities = Get-Content -Raw -LiteralPath (Join-Path $stage 'resource-identities-before.json')
    if ((Resource-Identity $resources) -cne $identities) { throw 'DEV resource identities changed.' }
    $table = $deployment.table
    $tables = @($resources.StackResources | Where-Object { $_.LogicalResourceId -eq 'C1LiveBudget' -and $_.PhysicalResourceId -eq $table -and $_.ResourceType -eq 'AWS::DynamoDB::Table' })
    $base = @($stacks[0].Outputs | Where-Object { $_.OutputKey -eq 'ApiBaseUrl' })
    if ($tables.Count -ne 1 -or $base.Count -ne 1 -or $base[0].OutputValue.TrimEnd('/') -ne $deployment.dev_base) { throw 'DEV table/endpoint mismatch.' }
    $active = Join-Path $stateDir 'launch-active-template.json'
    Save-ProcessedTemplate $active
    $helper = Join-Path $repo 'backend\scripts\c1-repair-template.mjs'
    & node $helper --verify (Join-Path $stage 'reviewed-repair.json') $active; Check-Exit 'DEV full template changed. No launch.'
    & node $helper --plan (Join-Path $stage 'deployed-before.json') (Join-Path $stage 'reviewed-repair.json') (Join-Path $stage 'ascii-change-set.json'); Check-Exit 'Frozen repair source/review mismatch.'
    $originalKeyFile = Join-Path $stage 'original-key.json'
    $repairKeyFile = Join-Path $stage 'repair-key.json'
    $originalBefore = Get-Content -Raw -LiteralPath (Join-Path $stage 'original-ledger-before.json') | ConvertFrom-Json
    Assert-SameLedger $originalBefore (Get-Ledger $originalKeyFile $table)
    if (Get-Ledger $repairKeyFile $table) { throw 'Repair identity already consumed. No launch or reset.' }
    $tokenLines = @(Get-Content -LiteralPath (Join-Path $env:USERPROFILE '.gradle\gradle.properties') | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_DEV_TOKEN\s*=\s*\S+' })
    if ($tokenLines.Count -ne 1) { throw 'Expected existing DEV configuration.' }
    $sha = [Security.Cryptography.SHA256]::Create()
    try { $prefix = ([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes(($tokenLines[0] -split '=',2)[1].Trim())))).Replace('-','').ToLowerInvariant() + ':' } finally { $sha.Dispose(); $tokenLines=$null }
    $oldKey = Get-Content -Raw -LiteralPath $originalKeyFile | ConvertFrom-Json
    $newKey = Get-Content -Raw -LiteralPath $repairKeyFile | ConvertFrom-Json
    if ($oldKey.pk.S -cne ($prefix + $originalId) -or $newKey.pk.S -cne ($prefix + $repairId)) { throw 'Fixed original/repair key mismatch.' }
    $prefix=$null
    Write-Once (Join-Path $stateDir 'launch-preflight.json') (@{repair_identity=$repairId; verification_head=$ExpectedSha; deployment_head=$deployment.verification_head; original_installed_hash=$originalHash; repair_installed_hash=$repairHash; template_exact=$true; original_preserved=$true; repair_item_absent=$true; utc=[DateTime]::UtcNow.ToString('o')} | ConvertTo-Json -Compress)
    $epochLines = @(& $adb -s $deviceSerial shell date +%s); Check-Exit 'Device log boundary inspection failed.'
    if ($epochLines.Count -ne 1 -or $epochLines[0].Trim() -notmatch '^\d+$') { throw 'Expected device epoch seconds.' }
    $sinceEpoch = $epochLines[0].Trim()
    $evidenceHelper = Join-Path $repo 'backend\scripts\c1-repair-smoke-evidence.mjs'
    $appProcessId = $null
    function Read-SmokeEvents {
        if (-not $appProcessId) { return }
        $raw = @(& $adb -s $deviceSerial logcat -d -v epoch -s 'ASRA.C1:I' '*:S'); Check-Exit 'Safe metadata read failed.'
        $filtered = @($raw | & node $evidenceHelper --events $sinceEpoch $appProcessId); Check-Exit 'Metadata allowlist filter failed.'
        return (($filtered -join "`n") | ConvertFrom-Json)
    }
    Assert-Head
    Assert-Custody
    Assert-SameLedger $originalBefore (Get-Ledger $originalKeyFile $table)
    if (Get-Ledger $repairKeyFile $table) { throw 'Repair identity consumed before launch.' }
    Write-Once (Join-Path $stateDir 'launch-once.json') (@{repair_identity=$repairId; verification_head=$ExpectedSha; apk_sha256=$repairHash; device_epoch=$sinceEpoch; parent_deadline_seconds=90; watchdog_seconds=85; retry_permitted=$false; utc=[DateTime]::UtcNow.ToString('o')} | ConvertTo-Json -Compress)
    Write-Host 'PARKED_DEVICE_ONLY; ONE_LAUNCH_ONLY; NO_RETRY_REOPEN_OR_NAVIGATION'
    Write-Host 'AFTER_GREETING: ASK_ONE_WEATHER_QUESTION; HEAR_UNAVAILABLE_REPLY; SAY_LETS_TALK_ABOUT_SOMETHING_ELSE; TAP_CONVERSATION_END_WITHIN_60_SECONDS'
    $watchdog = $null; $launchFailed=$false; $stopFailed=$false
    $clock = [Diagnostics.Stopwatch]::StartNew()
    try {
        $watchdog = Start-Job -ScriptBlock { param($binary,$serial) 'WATCHDOG_ARMED'; Start-Sleep -Seconds 85; & $binary -s $serial shell am force-stop com.rainbowphone89.asra; if ($LASTEXITCODE -ne 0) { throw 'Watchdog stop failed.' } } -ArgumentList $adb,$deviceSerial
        $armed=$false
        while ($clock.Elapsed.TotalSeconds -lt 10) {
            if (@(Receive-Job -Job $watchdog -Keep) -contains 'WATCHDOG_ARMED') { $armed=$true; break }
            if ($watchdog.State -eq 'Failed') { break }
            Start-Sleep -Milliseconds 200
        }
        if (-not $armed) { throw 'Watchdog did not arm. No launch.' }
        $launch = @(& $adb -s $deviceSerial shell am start -W -n 'com.rainbowphone89.asra/.live.ConversationActivity'); Check-Exit 'Controlled launch failed. Do not retry.'
        if (@($launch | Where-Object { $_ -match '^Status:\s*ok\s*$' }).Count -ne 1) { throw 'Launch status not confirmed. Do not retry.' }
        Write-Host 'CONTROLLED_REPAIR_LAUNCH=OK; LOCAL_WATCHDOG_ACTIVE'
        $closedAt=$null
        while ($clock.Elapsed.TotalSeconds -lt 90) {
            if (-not $appProcessId) {
                $ids = @(& $adb -s $deviceSerial shell pidof com.rainbowphone89.asra)
                if ($ids.Count -eq 1 -and $ids[0].Trim() -match '^\d+$') { $appProcessId=$ids[0].Trim() }
            }
            $events = @(Read-SmokeEvents | Where-Object { $null -ne $_ })
            if (@($events | Where-Object { $_.metadata -like 'SESSION_STARTED *' }).Count -gt 1 -or @($events | Where-Object { $_.metadata -eq 'STATE=ERROR' -or $_.metadata -like 'TRANSPORT_FAILURE=*' }).Count -gt 0) { break }
            if ($null -eq $closedAt -and @($events | Where-Object { $_.metadata -eq 'STATE=CLOSED' }).Count -gt 0) { $closedAt=$clock.Elapsed.TotalSeconds }
            if ($null -ne $closedAt -and $clock.Elapsed.TotalSeconds - $closedAt -ge 20) { break }
            if ($watchdog.State -eq 'Completed' -or $watchdog.State -eq 'Failed') { break }
            Start-Sleep -Seconds 2
        }
    } catch { $launchFailed=$true; Write-Host 'CONTROLLED_LAUNCH_OR_MONITOR=INCOMPLETE; NO_RETRY' }
    finally {
        & $adb -s $deviceSerial shell am force-stop com.rainbowphone89.asra | Out-Null
        $stopFailed=($LASTEXITCODE -ne 0)
        if ($watchdog) { Stop-Job -Job $watchdog; Remove-Job -Job $watchdog }
        Write-Once (Join-Path $stateDir 'smoke-stop.json') (@{force_stop_pass=(-not $stopFailed); monitor_incomplete=$launchFailed; local_elapsed_seconds=[Math]::Round($clock.Elapsed.TotalSeconds,3); utc=[DateTime]::UtcNow.ToString('o')} | ConvertTo-Json -Compress)
    }
    $events = @(Read-SmokeEvents | Where-Object { $null -ne $_ })
    $eventsFile = Join-Path $stateDir 'smoke-events.json'
    Write-Once $eventsFile (ConvertTo-Json -InputObject $events -Depth 10 -Compress)
    $originalAfter = Get-Ledger $originalKeyFile $table
    $repairAfter = Get-Ledger $repairKeyFile $table
    $originalFile = Join-Path $stateDir 'smoke-original-ledger-after.json'
    $repairFile = Join-Path $stateDir 'smoke-repair-ledger-after.json'
    Write-Once $originalFile (ConvertTo-Json -InputObject $originalAfter -Depth 100 -Compress)
    Write-Once $repairFile (ConvertTo-Json -InputObject $repairAfter -Depth 100 -Compress)
    Assert-SameLedger $originalBefore $originalAfter
    Assert-Custody
    $summary = @(& node $evidenceHelper --summary (Join-Path $stage 'original-ledger-before.json') $originalFile $repairFile $eventsFile (Join-Path $stateDir 'smoke-stop.json')); Check-Exit 'Smoke evidence contract failed. Preserve all files.'
    Write-Once (Join-Path $stateDir 'smoke-summary.json') ($summary -join "`n")
    Write-Host ($summary -join "`n")
    Write-Host 'APP_FORCE_STOPPED; DO_NOT_REOPEN_RETRY_OR_RESET; SPOKEN_ACCEPTANCE=USER_OBSERVATION_REQUIRED; C2=NOT_STARTED'
    if ($stopFailed -or $launchFailed) { throw 'Controlled smoke incomplete. Preserve evidence; no retry.' }
    exit
}
Assert-Head
Assert-Custody
if (-not (Get-Command aws -ErrorAction SilentlyContinue) -or -not (Get-Command node -ErrorAction SilentlyContinue)) { throw 'Existing AWS CLI and Node are required.' }
foreach ($name in @('deployment-attempt.json','deployment.json','launch-once.json')) {
    if (Test-Path -LiteralPath (Join-Path $stateDir $name)) { throw 'Repair deployment or launch marker already exists. Do not rerun/rearm.' }
}
$adb = Find-Adb
$devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' }); Check-Exit 'Cannot inspect device.'
if ($devices.Count -ne 1) { throw 'Exactly one authorized parked Android device required.' }
& $adb shell am force-stop com.rainbowphone89.asra; Check-Exit 'Cannot stop ASRA before repair activation.'
Write-Host 'APP_FORCE_STOPPED; DO_NOT_OPEN_APP_UNTIL_CONTROLLED_REPAIR_LAUNCH'
$caller = Get-AwsJson @('sts','get-caller-identity')
$stacks = (Get-AwsJson @('cloudformation','describe-stacks','--stack-name',$stackName)).Stacks
if ($stacks.Count -ne 1 -or $stacks[0].StackStatus -notin @('CREATE_COMPLETE','UPDATE_COMPLETE','UPDATE_ROLLBACK_COMPLETE') -or
    ($stacks[0].StackId -split ':')[4] -ne $caller.Account) { throw 'Expected stable DEV stack/account required.' }
$base = @($stacks[0].Outputs | Where-Object { $_.OutputKey -eq 'ApiBaseUrl' })
if ($base.Count -ne 1 -or -not $base[0].OutputValue.StartsWith('https://')) { throw 'DEV URL unavailable.' }
$base = $base[0].OutputValue.TrimEnd('/')
$resourcesBefore = Get-AwsJson @('cloudformation','describe-stack-resources','--stack-name',$stackName)
$budget = @($resourcesBefore.StackResources | Where-Object { $_.LogicalResourceId -eq 'C1LiveBudget' -and $_.ResourceType -eq 'AWS::DynamoDB::Table' })
if ($budget.Count -ne 1) { throw 'Existing C1 Dynamo ledger required.' }
$table = $budget[0].PhysicalResourceId
if ($Mode -eq 'Deploy') {
    $stage = Join-Path $stateDir ('dev-update-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $stage | Out-Null
} else {
    $candidates = @(Get-ChildItem -LiteralPath $stateDir -Directory -Filter 'dev-update-*' | Where-Object {
        Test-Path -LiteralPath (Join-Path $_.FullName 'change-set.json')
    })
    if ($candidates.Count -ne 1) { throw 'Exactly one retained unexecuted repair change set required.' }
    $stage = $candidates[0].FullName
    foreach ($name in @('deployed-before.json','reviewed-repair.json','change-set.json','validation-events.json','original-key.json','repair-key.json','original-ledger-before.json','resource-identities-before.json')) {
        $item = Get-Item -LiteralPath (Join-Path $stage $name)
        if (-not $item.IsReadOnly) { throw 'Retained review/evidence file is not immutable.' }
    }
    $auditName = if ($Mode -eq 'DeployAscii') { 'ascii-recovery-audit.json' } else { 'resume-audit.json' }
    if (Test-Path -LiteralPath (Join-Path $stage $auditName)) { throw 'Recovery audit already exists. Preserve it; do not rerun blindly.' }
    if ($Mode -eq 'DeployAscii') {
        foreach ($name in @('resume-audit.json','ascii-template-observation.json')) {
            if (-not (Get-Item -LiteralPath (Join-Path $stage $name)).IsReadOnly) { throw 'Retained encoding evidence must be immutable.' }
        }
    }
    Write-Once (Join-Path $stage $auditName) (@{repair_identity=$repairId; verification_head=$ExpectedSha; retained_plan_source_head='39b888743e22fee4a7b641f8ceb8e1091a9d7564'; utc=[DateTime]::UtcNow.ToString('o')} | ConvertTo-Json -Compress)
}
$inputTemplate = Join-Path $stage 'deployed-before.json'
$repairTemplate = Join-Path $stage 'reviewed-repair.json'
$helper = Join-Path $repo 'backend\scripts\c1-repair-template.mjs'
if ($Mode -eq 'Deploy') {
    Save-ProcessedTemplate $inputTemplate
    & node $helper $inputTemplate $repairTemplate; Check-Exit 'Strict existing-C1 template reconciliation failed.'
    (Get-Item -LiteralPath $repairTemplate).IsReadOnly = $true
} else {
    $activeTemplate = Join-Path $stage $(if ($Mode -eq 'DeployAscii') { 'ascii-active-before.json' } else { 'resume-active-template.json' })
    Save-ProcessedTemplate $activeTemplate
    & node $helper --verify $inputTemplate $activeTemplate; Check-Exit 'Active DEV template changed since retained review. No execution.'
}
$originalKeyFile = Join-Path $stage 'original-key.json'
$repairKeyFile = Join-Path $stage 'repair-key.json'
$token = $null
try {
    $lines = @(Get-Content -LiteralPath (Join-Path $env:USERPROFILE '.gradle\gradle.properties'))
    $tokenLines = @($lines | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_DEV_TOKEN\s*=\s*\S+' })
    $urlLines = @($lines | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_URL\s*=\s*\S+' })
    if ($tokenLines.Count -ne 1 -or $urlLines.Count -ne 1 -or ($urlLines[0] -split '=',2)[1].Trim().TrimEnd('/') -ne $base) { throw 'Existing APK/DEV configuration mismatch.' }
    $token = ($tokenLines[0] -split '=',2)[1].Trim()
    $sha = [Security.Cryptography.SHA256]::Create()
    try { $prefix = ([BitConverter]::ToString($sha.ComputeHash($utf8.GetBytes($token)))).Replace('-','').ToLowerInvariant() + ':' } finally { $sha.Dispose() }
    if ($Mode -eq 'Deploy') {
        Write-Once $originalKeyFile (@{pk=@{S=($prefix + $originalId)}} | ConvertTo-Json -Compress)
        Write-Once $repairKeyFile (@{pk=@{S=($prefix + $repairId)}} | ConvertTo-Json -Compress)
    } else {
        $oldKey = Get-Content -Raw -LiteralPath $originalKeyFile | ConvertFrom-Json
        $newKey = Get-Content -Raw -LiteralPath $repairKeyFile | ConvertFrom-Json
        if ($oldKey.pk.S -cne ($prefix + $originalId) -or $newKey.pk.S -cne ($prefix + $repairId)) { throw 'Retained immutable ledger key mismatch.' }
    }
    $originalBefore = Get-Ledger $originalKeyFile $table
    if (-not $originalBefore) { throw 'Original immutable ledger not found. No repair activation.' }
    $oldState = $originalBefore.data.S | ConvertFrom-Json
    if ($oldState.leases.Count -ne 1 -or $oldState.leases[0].state -ne 'CONFIRMED' -or $oldState.leases[0].reason -ne 'explicit_close' -or $oldState.leases[0].client_reported_usage_seconds -ne 130) { throw 'Original evidence differs from retained explicit-close smoke.' }
    if (Get-Ledger $repairKeyFile $table) { throw 'Repair identity already consumed. Stop without resetting.' }
    if ($Mode -eq 'Deploy') {
        Write-Once (Join-Path $stage 'original-ledger-before.json') ($originalBefore | ConvertTo-Json -Depth 100 -Compress)
        Write-Once (Join-Path $stage 'resource-identities-before.json') (Resource-Identity $resourcesBefore)
        & aws cloudformation validate-template --template-body "file://$repairTemplate" --region $region --no-cli-pager | Out-Null
        Check-Exit 'Repair CloudFormation template validation failed.'
        $parameters = @($stacks[0].Parameters | ForEach-Object { @{ParameterKey=$_.ParameterKey; UsePreviousValue=$true} })
        $parameterFile = Join-Path $stage 'parameters.json'
        Write-Once $parameterFile (ConvertTo-Json -InputObject $parameters -Compress)
        $changeName = 'asra-c1-commentary-repair-' + [guid]::NewGuid().ToString('N')
        $created = Get-AwsJson @('cloudformation','create-change-set','--stack-name',$stackName,'--change-set-name',$changeName,'--change-set-type','UPDATE','--template-body',("file://" + $repairTemplate),'--parameters',("file://" + $parameterFile),'--capabilities','CAPABILITY_IAM')
        & aws cloudformation wait change-set-create-complete --stack-name $stackName --change-set-name $created.Id --region $region --no-cli-pager
        Check-Exit 'Repair change set failed. Do not execute or launch.'
        $planId = $created.Id
        $planFile = Join-Path $stage 'change-set.json'
        $validationFile = Join-Path $stage 'validation-events.json'
    } else {
        $retainedLedger = Get-Content -Raw -LiteralPath (Join-Path $stage 'original-ledger-before.json') | ConvertFrom-Json
        Assert-SameLedger $retainedLedger $originalBefore
        $retainedResources = Get-Content -Raw -LiteralPath (Join-Path $stage 'resource-identities-before.json')
        if ($retainedResources -cne (Resource-Identity $resourcesBefore)) { throw 'Original resource identities changed since retained review.' }
        $retainedPlan = Get-Content -Raw -LiteralPath (Join-Path $stage 'change-set.json') | ConvertFrom-Json
        if ($retainedPlan.StackId -ne $stacks[0].StackId -or $retainedPlan.ChangeSetName -notlike 'asra-c1-commentary-repair-*') { throw 'Retained change set does not belong to expected DEV repair.' }
        $planId = $retainedPlan.ChangeSetId
        if ($Mode -eq 'DeployAscii') {
            $badPlan = Get-AwsJson @('cloudformation','describe-change-set','--stack-name',$stackName,'--change-set-name',$planId)
            if ($badPlan.ChangeSetId -ne $planId -or $badPlan.StackId -ne $stacks[0].StackId -or $badPlan.Status -ne 'CREATE_COMPLETE' -or $badPlan.ExecutionStatus -ne 'AVAILABLE') { throw 'Retained bad plan state changed. Stop.' }
            Write-Once (Join-Path $stage 'ascii-retained-bad-plan.json') ($badPlan | ConvertTo-Json -Depth 100 -Compress)
            $observationPath = Join-Path $stage 'ascii-template-observation.json'
            $observation = Get-Content -Raw -LiteralPath $observationPath | ConvertFrom-Json
            if ($observation.change_set_id -ne $planId) { throw 'Encoding evidence change set mismatch.' }
            $badTemplate = Join-Path $stage 'ascii-retained-bad-template.json'
            Save-ProcessedTemplate $badTemplate $planId
            $wireTemplate = Join-Path $stage 'ascii-reviewed-repair-wire.json'
            & node $helper --ascii-recovery $inputTemplate $repairTemplate $observationPath $badTemplate $activeTemplate $wireTemplate
            Check-Exit 'Exact-source encoding recovery rejected. No new plan.'
            (Get-Item -LiteralPath $wireTemplate).IsReadOnly = $true
            & aws cloudformation validate-template --template-body "file://$wireTemplate" --region $region --no-cli-pager | Out-Null
            Check-Exit 'ASCII repair template validation failed.'
            $parameterFile = Join-Path $stage 'ascii-parameters.json'
            $parameters = @($stacks[0].Parameters | ForEach-Object { @{ParameterKey=$_.ParameterKey; UsePreviousValue=$true} })
            Write-Once $parameterFile (ConvertTo-Json -InputObject $parameters -Compress)
            $changeName = 'asra-c1-commentary-repair-ascii-' + [guid]::NewGuid().ToString('N')
            $created = Get-AwsJson @('cloudformation','create-change-set','--stack-name',$stackName,'--change-set-name',$changeName,'--change-set-type','UPDATE','--template-body',("file://" + $wireTemplate),'--parameters',("file://" + $parameterFile),'--capabilities','CAPABILITY_IAM')
            Write-Once (Join-Path $stage 'ascii-created-change-set.json') ($created | ConvertTo-Json -Depth 100 -Compress)
            & aws cloudformation wait change-set-create-complete --stack-name $stackName --change-set-name $created.Id --region $region --no-cli-pager
            Check-Exit 'ASCII change set failed. Preserve evidence; do not rerun.'
            $planId = $created.Id
            $planFile = Join-Path $stage 'ascii-change-set.json'
            $validationFile = Join-Path $stage 'ascii-validation-events.json'
        } else {
            $planFile = Join-Path $stage 'resume-change-set.json'
            $validationFile = Join-Path $stage 'resume-validation-events.json'
        }
    }
    $plan = Get-AwsJson @('cloudformation','describe-change-set','--stack-name',$stackName,'--change-set-name',$planId)
    if ($plan.ChangeSetId -ne $planId -or $plan.StackId -ne $stacks[0].StackId -or $plan.StackName -ne $stackName) { throw 'Live change set identity mismatch.' }
    Write-Once $planFile ($plan | ConvertTo-Json -Depth 100 -Compress)
    $validation = Get-AwsJson @('cloudformation','describe-events','--change-set-name',$planId)
    Write-Once $validationFile ($validation | ConvertTo-Json -Depth 100 -Compress)
    if (@($validation.OperationEvents | Where-Object { $_.EventType -eq 'VALIDATION_ERROR' }).Count -gt 0) { throw 'Repair change set validation findings. No execution.' }
    $candidateTemplate = Join-Path $stage $(if ($Mode -eq 'Deploy') { 'change-set-template.json' } elseif ($Mode -eq 'DeployAscii') { 'ascii-change-set-template.json' } else { 'resume-change-set-template.json' })
    Save-ProcessedTemplate $candidateTemplate $planId
    & node $helper --verify $repairTemplate $candidateTemplate; Check-Exit 'CloudFormation change-set template differs from retained review.'
    & node $helper --plan $inputTemplate $repairTemplate $planFile; Check-Exit 'Repair change-set contract rejected. No execution.'
    Assert-Head
    Assert-Custody
    Assert-SameLedger $originalBefore (Get-Ledger $originalKeyFile $table)
    if (Get-Ledger $repairKeyFile $table) { throw 'Repair identity consumed before activation. No execution.' }
    Write-Once (Join-Path $stateDir 'deployment-attempt.json') (@{repair_identity=$repairId; verification_head=$ExpectedSha; stage=$stage; change_set_id=$planId; utc=[DateTime]::UtcNow.ToString('o')} | ConvertTo-Json -Compress)
    Write-Host 'REVIEWED_CHANGE_SET=DIRECT_LAMBDA_CODE_ENV_ONLY; OPTIONAL_API_ARN_REFERENCE_PROPAGATION; REPLACEMENTS=0'
    & aws cloudformation execute-change-set --stack-name $stackName --change-set-name $planId --region $region --no-cli-pager | Out-Null
    Check-Exit 'Repair DEV execution failed. Preserve evidence; do not rerun or open app.'
    & aws cloudformation wait stack-update-complete --stack-name $stackName --region $region --no-cli-pager
    Check-Exit 'Repair DEV update incomplete. Preserve evidence; do not open app.'
    $afterTemplate = Join-Path $stage 'deployed-after.json'
    Save-ProcessedTemplate $afterTemplate
    & node $helper --verify $repairTemplate $afterTemplate; Check-Exit 'Deployed repair template readback differs.'
    $resourcesAfter = Get-AwsJson @('cloudformation','describe-stack-resources','--stack-name',$stackName)
    if ((Resource-Identity $resourcesBefore) -cne (Resource-Identity $resourcesAfter)) { throw 'DEV resource identity changed. Stop.' }
    $health = Invoke-RestMethod -Uri "$base/health" -TimeoutSec 20
    if (-not $health.ok -or $health.service -ne 'asra-model-interpreter') { throw 'Health contract changed.' }
    foreach ($path in @('/v1/interpret','/v1/live/session','/v1/live/session/finish')) { Status-Only ($base + $path) @{} 401 }
    Status-Only "$base/v1/live/session" @{Authorization="Bearer $token"} 400 '{"sdp":"invalid","request_nonce":"00000000-0000-0000-0000-000000000000"}' 'invalid_live_request'
    $originalAfter = Get-Ledger $originalKeyFile $table
    Assert-SameLedger $originalBefore $originalAfter
    if (Get-Ledger $repairKeyFile $table) { throw 'Repair identity consumed during non-paid gates. Stop.' }
    Write-Once (Join-Path $stage 'original-ledger-after.json') ($originalAfter | ConvertTo-Json -Depth 100 -Compress)
    Assert-Custody
    Write-Once (Join-Path $stateDir 'deployment.json') (@{repair_identity=$repairId; verification_head=$ExpectedSha; apk_source_head=$sourceHead; apk_sha256=$repairHash; stage=$stage; table=$table; dev_base=$base; original_preserved=$true; repair_item_absent=$true; installed=$false; started=$false; utc=[DateTime]::UtcNow.ToString('o')} | ConvertTo-Json -Compress)
    Write-Host 'REPAIR_DEV_MINIMAL_UPDATE=PASS'
    Write-Host 'ORIGINAL_LEDGER_APK_CUSTODY_RESOURCE_IDENTITIES_PRESERVED=PASS'
    Write-Host "REPAIR_IDENTITY=$repairId; ONE_CREATE_ONLY; SERVER_RESERVATION=120_SECONDS; CLIENT_LEASE=75_SECONDS; RECONNECTS=0"
    Write-Host 'HEALTH_LEGACY_AUTH_LIVE_AUTH_INVALID_SDP=PASS; REPAIR_LEDGER_ITEM=ABSENT'
    Write-Host 'INSTALL=NOT_RUN; APP_NOT_LAUNCHED; PAID_LIVE_SESSIONS=0; C2=NOT_STARTED'
} finally {
    $token=$null; $tokenLines=$null; $urlLines=$null; $lines=$null; $prefix=$null
}
