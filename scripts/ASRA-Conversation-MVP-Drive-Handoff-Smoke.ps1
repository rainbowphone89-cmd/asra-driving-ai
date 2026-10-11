param(
    [Parameter(Mandatory=$true)][ValidateSet('VerifyInstalled','Start','Collect')][string]$Mode,
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{40}$')][string]$ExpectedBackendSha,
    [Parameter(Mandatory=$true)][ValidatePattern('^[A-Za-z0-9+/]{43}=$')][string]$ExpectedCodeSha256
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$androidSha = '5939d2d59d06c02d21aef995ae6244fbbc690679'
$mvpId = 'ASRA-CONVERSATION-MVP-DRIVE-HANDOFF-20261011-ONE-SMOKE'
$oldId = 'ASRA-CONVERSATION-MVP-NATURAL-FLOW-PROVIDER-RECOVERY-20261010-ONE-SMOKE'
$package = 'com.rainbowphone89.asra'
$expectedHash = '8E40801DDAF4F30E1AB14E310AFDD14AE4AF8B53B381468A916C0FDA916A3CB0'
$expectedSigner = 'f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239'
$stateDir = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpDriveHandoffSmoke'
$recoveryCustody = Join-Path $stateDir 'custody.json'
function Check-Exit([string]$message) { if ($LASTEXITCODE -ne 0) { throw $message } }
function Hash-Text([string]$value) {
    $sha = [Security.Cryptography.SHA256]::Create()
    try { return ([BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($value)))).Replace('-','') }
    finally { $sha.Dispose() }
}
$head = (& git -C $repo rev-parse HEAD).Trim(); Check-Exit 'Cannot read HEAD.'
if ($head -ne $ExpectedBackendSha) {
    & git -C $repo merge-base --is-ancestor $ExpectedBackendSha HEAD
    Check-Exit 'Expected backend source is not an ancestor. STOP.'
    & git -C $repo diff --quiet $ExpectedBackendSha HEAD -- backend
    Check-Exit 'Backend source changed. STOP.'
}
$changes = @(& git -C $repo status --porcelain --untracked-files=no); Check-Exit 'Cannot inspect repository.'
if ($changes.Count) { throw 'Tracked changes exist. STOP.' }
$originalAndroidTree = (& git -C $repo rev-parse "${androidSha}:app/android").Trim(); Check-Exit 'Cannot read accepted Android tree.'
$currentAndroidTree = (& git -C $repo rev-parse 'HEAD:app/android').Trim(); Check-Exit 'Cannot read current Android tree.'
if ($originalAndroidTree -ne $currentAndroidTree) { throw 'ANDROID_SOURCE_CHANGED. Use normal exact-head Prepare. No launch.' }
& git -C $repo diff --quiet $androidSha HEAD -- scripts/build-android-kakao-debug.ps1
Check-Exit 'Android build source changed. Use normal Prepare. No launch.'
$custodyPath = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpDriveHandoffPrepare\custody.json'
$record = Get-Content -LiteralPath $custodyPath -Raw | ConvertFrom-Json
$apk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.6.6-conversation-mvp-drive-handoff.apk'
if ($record.head -ne $androidSha -or $record.signer -ne $expectedSigner -or $record.apk_sha256 -ne $expectedHash -or
    $record.bytes -ne 120218274 -or (Get-Item -LiteralPath $apk).Length -ne $record.bytes -or
    (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $expectedHash) { throw 'ACCEPTED_APK_CUSTODY_MISMATCH. No launch.' }
$oldDir = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpProviderRecoverySmoke'
foreach ($marker in @('start.used','collect.used')) {
    if (-not (Test-Path -LiteralPath (Join-Path $oldDir $marker))) { throw 'PRIOR_CONSUMED_MARKER_MISSING. Do not recreate/reset it.' }
}
if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$sdk = if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { $env:ANDROID_HOME }
$adb = Join-Path $sdk 'platform-tools\adb.exe'
$devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' }); Check-Exit 'ADB device query failed.'
if ($devices.Count -ne 1) { throw 'Exactly one Android device is required.' }
if ($Mode -eq 'VerifyInstalled') { & $adb shell am force-stop $package; Check-Exit 'Could not stop app. No activation.' }
$paths = @(& $adb shell pm path $package); Check-Exit 'Installed package query failed.'
$base = @($paths | Where-Object { $_ -match '^package:.*base\.apk\s*$' })
if ($base.Count -ne 1) { throw 'Installed APK is ambiguous.' }
$pull = Join-Path $env:TEMP ('asra-drive-handoff-' + [guid]::NewGuid().ToString('N') + '.apk')
try {
    & $adb pull ($base[0] -replace '^package:','').Trim() $pull | Out-Null; Check-Exit 'Installed APK readback failed.'
    if ((Get-FileHash -LiteralPath $pull -Algorithm SHA256).Hash -ne $expectedHash) { throw 'INSTALLED_APK_HASH_MISMATCH. No launch.' }
} finally { Remove-Item -LiteralPath $pull -Force -ErrorAction SilentlyContinue }
$account = @(& aws sts get-caller-identity --region ap-northeast-2 --query Account --output text --no-cli-pager)
Check-Exit 'AWS authentication check failed. No launch.'
if (($account -join '').Trim() -ne '068542298465') { throw 'WRONG_AWS_ACCOUNT. No launch.' }
$rawConfig = @(& aws lambda get-function-configuration --function-name asra-model-interpreter-dev --region ap-northeast-2 --output json --no-cli-pager)
Check-Exit 'DEV configuration check failed. No launch.'
$config = ($rawConfig -join "`n") | ConvertFrom-Json
$vars = $config.Environment.Variables
if ($config.State -ne 'Active' -or $config.LastUpdateStatus -ne 'Successful' -or
    $config.CodeSha256 -ne $ExpectedCodeSha256 -or
    $vars.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID -ne $oldId -or
    $vars.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE -ne 'e0d25e666f2bca1acd4e8ac7ba49361dc1859172' -or
    $vars.ASRA_PRODUCT_MVP_NATURAL_FLOW_ID -ne 'ASRA-CONVERSATION-MVP-NATURAL-FLOW-20261010-ONE-SMOKE' -or
    $vars.ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE -ne 'fa328bbb66f4a28bd10d4397e32a472aec0d1314') { throw 'DEV_NATURAL_FLOW_BINDING_MISMATCH. No launch.' }
$rawLedger = @(& aws dynamodb scan --table-name $vars.ASRA_C1_BUDGET_TABLE --consistent-read --region ap-northeast-2 --output json --no-cli-pager)
Check-Exit 'Retained ledger check failed. No launch.'
$ledger = ($rawLedger -join "`n") | ConvertFrom-Json
$newRows = @($ledger.Items | Where-Object { $_.pk.S.EndsWith(':' + $mvpId) })
$oldRows = @($ledger.Items | Where-Object { $_.pk.S.EndsWith(':' + $oldId) })
if ($oldRows.Count -ne 1) { throw 'PRIOR_NATURAL_FLOW_ROW_MISSING. STOP.' }
$old = $oldRows[0].data.S | ConvertFrom-Json
if ($oldRows[0].version.N -ne '3' -or $old.leases.Count -ne 1 -or $old.leases[0].state -ne 'CONFIRMED' -or
    $old.leases[0].reason -ne 'explicit_close' -or -not $old.leases[0].session_id -or
    $old.leases[0].client_reported_usage_seconds -ne 117 -or $old.reserved_seconds -ne 600 -or
    $old.reconnects -ne 0 -or $old.brain_steps_count -ne 0) { throw 'PRIOR_117S_EVIDENCE_CHANGED. STOP.' }
$historical = @($ledger.Items | Where-Object { -not $_.pk.S.EndsWith(':' + $mvpId) })
if ($historical.Count -ne 8) { throw 'RETAINED_LEDGER_SET_CHANGED. STOP.' }
$historicalHash = Hash-Text ((@($historical | ForEach-Object { $_.pk.S + '|' + $_.version.N + '|' + $_.data.S } | Sort-Object)) -join "`n")
New-Item -ItemType Directory -Force -Path $stateDir | Out-Null
if ($Mode -eq 'VerifyInstalled') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'DRIVE_HANDOFF_ALREADY_RELEASED. No reset or retry.' }
    if ($newRows.Count) { throw 'DRIVE_HANDOFF_IDENTITY_ALREADY_CONSUMED. STOP.' }
    foreach ($key in @('ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID','ASRA_PRODUCT_MVP_DRIVE_HANDOFF_SOURCE','ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ANDROID_SOURCE')) {
        if ($vars.PSObject.Properties.Name -contains $key) { throw 'NEW_IDENTITY_ALREADY_ACTIVATED. STOP.' }
    }
    @{backend_sha=$ExpectedBackendSha;android_sha=$androidSha;apk_sha256=$expectedHash;signer=$expectedSigner;
      backend_code_sha256=$config.CodeSha256;historical_ledger_sha256=$historicalHash} | ConvertTo-Json | Set-Content -LiteralPath $recoveryCustody -Encoding UTF8
    Write-Host 'ANDROID_SOURCE_UNCHANGED=PASS; ACCEPTED_5939_APK_CUSTODY=PASS; INSTALLED_APK_READBACK=PASS'
    Write-Host 'PRIOR_117S_IDENTITY=CONSUMED; NEW_IDENTITY_ROW=ABSENT; ALL_PRIOR_MARKERS_PRESERVED=YES'
    Write-Host "BACKEND_HEAD=$ExpectedBackendSha; APK_SHA256=$expectedHash"
    Write-Host 'ANDROID_REBUILD=NO; REINSTALL=NO; APP_LAUNCH=NO; PAID_GPT_LIVE_SESSION=NO; NEXT=DEV_IDENTITY_ACTIVATION_AND_READBACK'
    exit 0
}
$accepted = Get-Content -LiteralPath $recoveryCustody -Raw | ConvertFrom-Json
if ($accepted.backend_sha -ne $ExpectedBackendSha -or $accepted.android_sha -ne $androidSha -or $accepted.apk_sha256 -ne $expectedHash -or
    $accepted.backend_code_sha256 -ne $config.CodeSha256 -or $accepted.historical_ledger_sha256 -ne $historicalHash -or
    $accepted.signer -ne $expectedSigner -or
    $vars.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ID -ne $mvpId -or
    $vars.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_SOURCE -ne $ExpectedBackendSha -or
    $vars.ASRA_PRODUCT_MVP_DRIVE_HANDOFF_ANDROID_SOURCE -ne $androidSha) { throw 'EXACT_RECOVERY_READBACK_MISMATCH. No launch.' }
if ($Mode -eq 'Start') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'DRIVE_HANDOFF_ALREADY_RELEASED. Do not delete marker or retry.' }
    if ($newRows.Count) { throw 'RECOVERY_ROW_NOT_ABSENT. No launch.' }
    try { $provider = Invoke-RestMethod -Uri 'https://status.openai.com/api/v2/summary.json' -TimeoutSec 20 }
    catch { throw 'OPENAI_STATUS_UNAVAILABLE. No launch; identity not consumed.' }
    $relevant = @($provider.components | Where-Object { $_.name -match '^(Realtime|Audio|Responses|Chat Completions|Login)$' })
    if (-not ($relevant | Where-Object { $_.name -eq 'Realtime' })) { throw 'OPENAI_STATUS_CONTRACT_UNKNOWN. No launch.' }
    if (@($relevant | Where-Object { $_.status -ne 'operational' }).Count) { throw 'ACTIVE_RELEVANT_PROVIDER_DEGRADATION. No launch.' }
    $relevantIds = @($relevant | ForEach-Object { $_.id })
    foreach ($incident in @($provider.incidents)) {
        if ($incident.status -in @('resolved','postmortem')) { continue }
        $affected = @($incident.components | ForEach-Object { if ($_ -is [string]) { $_ } else { $_.id } } |
            Where-Object { $_ -is [string] -and -not [string]::IsNullOrWhiteSpace($_) })
        $latestUpdate = @($incident.incident_updates | Select-Object -First 1)
        # The official summary omits component bindings for this unrelated reporting incident.
        # Exclude only its exact name and explicit current API-unaffected statement.
        if (-not @($affected | Where-Object { $_ -in $relevantIds }).Count -and
            $incident.name -ceq 'Delayed Costs data in the Compliance API' -and $latestUpdate.Count -eq 1 -and
            $latestUpdate[0].body -match 'API Platform requests remain unaffected') { continue }
        if (@($affected | Where-Object { $_ -in $relevantIds }).Count -or $incident.name -match '(?i)realtime|gpt.?live|audio' -or
            (-not $affected.Count -and $incident.name -match '(?i)api|platform|login|authentication')) { throw 'ACTIVE_RELEVANT_PROVIDER_INCIDENT. No launch.' }
    }
    Write-Host ('OPENAI_API_REALTIME_STATUS=NO_RELEVANT_INCIDENT_REPORTED; CHECKED_AT_UTC=' + [DateTime]::UtcNow.ToString('o'))
    $startTime = @(& $adb shell "date '+%m-%d %H:%M:%S.000'"); Check-Exit 'Device time query failed.'
    if ($startTime.Count -ne 1 -or $startTime[0] -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000\s*$') { throw 'DEVICE_LOG_TIME_UNAVAILABLE. No launch.' }
    $marker = [IO.File]::Open((Join-Path $stateDir 'start.used'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
    $marker.Dispose()
    $startTime[0].Trim() | Set-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Encoding ASCII
    & $adb shell am start -n "$package/com.rainbowphone89.asra.live.ConversationActivity" | Out-Null; Check-Exit 'One launch failed. Do not retry.'
    Write-Host 'ONE_DRIVE_HANDOFF_SMOKE_RELEASED=YES; ALL_PRIOR_IDENTITIES_REUSED=NO'
    Write-Host 'If connected, test the four natural-flow turns while parked. On startup error STOP; do not press reconnect.'
    exit 0
}
if (-not (Test-Path -LiteralPath (Join-Path $stateDir 'start.used'))) { throw 'Recovery has not been released.' }
if (Test-Path -LiteralPath (Join-Path $stateDir 'collect.used')) { throw 'DRIVE_HANDOFF_ALREADY_COLLECTED. No repeat.' }
if ($newRows.Count -ne 1) { throw 'RECOVERY_LEDGER_NOT_AVAILABLE. STOP.' }
$new = $newRows[0].data.S | ConvertFrom-Json
if ($new.leases.Count -ne 1 -or $new.reconnects -ne 0) { throw 'RECOVERY_ONE_SHOT_CONTRACT_CHANGED. STOP.' }
$lease = $new.leases[0]
$startTime = (Get-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Raw).Trim()
if ($startTime -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000$') { throw 'Invalid device log time.' }
$marker = [IO.File]::Open((Join-Path $stateDir 'collect.used'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
$marker.Dispose()
$logs = @(& $adb shell "logcat -d -T '$startTime' -s ASRA.MVP:I ASRA.Kakao:I"); Check-Exit 'Read-only logs failed.'
$logs | Where-Object { $_ -match 'TURN=\d+ (?:DELEGATION_RECEIVED|CONTEXT_READY|WEATHER_READY=(?:YES|NO)|PLACE_COUNT=\d+|ETA_READY|CANDIDATE_BOUND|COMMENTARY_SENT|NAV_HANDOFF|WEATHER_FAIL=(?:CONTEXT|REQUEST)|FINAL_RESULT=(?:CANDIDATE|NONE)|FINAL_ENRICHMENT=(?:PASS|FALLBACK)|FINAL_FAIL=(?:PROVIDER|INCOMPLETE|SCHEMA|VALIDATION))|STATE=|FINALIZATION=|CONVERSATION_EXACT_CANDIDATE_VALIDATED=|CONVERSATION_KAKAO_NAVIGATION_STARTED=' }
if ($lease.LIVE_CREATE_RESULT -in @('SUCCESS','PROVIDER_5XX','PROVIDER_4XX','NETWORK_UNKNOWN')) { Write-Host "LIVE_CREATE_RESULT=$($lease.LIVE_CREATE_RESULT)" }
if ($lease.UPSTREAM_HTTP_STATUS -is [int] -or $lease.UPSTREAM_HTTP_STATUS -is [long]) { Write-Host "UPSTREAM_HTTP_STATUS=$($lease.UPSTREAM_HTTP_STATUS)" }
if ($lease.LIVE_CREATE_DURATION_MS -is [int] -or $lease.LIVE_CREATE_DURATION_MS -is [long]) { Write-Host "LIVE_CREATE_DURATION_MS=$($lease.LIVE_CREATE_DURATION_MS)" }
Write-Host 'ALL_PRIOR_LEDGERS_UNCHANGED=PASS; PHYSICAL_FLOW_AND_CRASH_RESULT=USER_OBSERVATION_REQUIRED'
)][string]$ExpectedCodeSha256
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$androidSha = '5939d2d59d06c02d21aef995ae6244fbbc690679'
$mvpId = 'ASRA-CONVERSATION-MVP-DRIVE-HANDOFF-20261011-ONE-SMOKE'
$oldId = 'ASRA-CONVERSATION-MVP-NATURAL-FLOW-PROVIDER-RECOVERY-20261010-ONE-SMOKE'
$package = 'com.rainbowphone89.asra'
$expectedHash = '8E40801DDAF4F30E1AB14E310AFDD14AE4AF8B53B381468A916C0FDA916A3CB0'
$expectedSigner = 'f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239'
$stateDir = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpDriveHandoffSmoke'
$recoveryCustody = Join-Path $stateDir 'custody.json'
function Check-Exit([string]$message) { if ($LASTEXITCODE -ne 0) { throw $message } }
function Hash-Text([string]$value) {
    $sha = [Security.Cryptography.SHA256]::Create()
    try { return ([BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($value)))).Replace('-','') }
    finally { $sha.Dispose() }
}
$head = (& git -C $repo rev-parse HEAD).Trim(); Check-Exit 'Cannot read HEAD.'
if ($head -ne $ExpectedBackendSha) {
    & git -C $repo merge-base --is-ancestor $ExpectedBackendSha HEAD
    Check-Exit 'Expected backend source is not an ancestor. STOP.'
    & git -C $repo diff --quiet $ExpectedBackendSha HEAD -- backend
    Check-Exit 'Backend source changed. STOP.'
}
$changes = @(& git -C $repo status --porcelain --untracked-files=no); Check-Exit 'Cannot inspect repository.'
if ($changes.Count) { throw 'Tracked changes exist. STOP.' }
$originalAndroidTree = (& git -C $repo rev-parse "${androidSha}:app/android").Trim(); Check-Exit 'Cannot read accepted Android tree.'
$currentAndroidTree = (& git -C $repo rev-parse 'HEAD:app/android').Trim(); Check-Exit 'Cannot read current Android tree.'
if ($originalAndroidTree -ne $currentAndroidTree) { throw 'ANDROID_SOURCE_CHANGED. Use normal exact-head Prepare. No launch.' }
& git -C $repo diff --quiet $androidSha HEAD -- scripts/build-android-kakao-debug.ps1
Check-Exit 'Android build source changed. Use normal Prepare. No launch.'
$custodyPath = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpDriveHandoffPrepare\custody.json'
$record = Get-Content -LiteralPath $custodyPath -Raw | ConvertFrom-Json
$apk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.6.6-conversation-mvp-drive-handoff.apk'
if ($record.head -ne $androidSha -or $record.signer -ne $expectedSigner -or $record.apk_sha256 -ne $expectedHash -or
    $record.bytes -ne 120218274 -or (Get-Item -LiteralPath $apk).Length -ne $record.bytes -or
    (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $expectedHash) { throw 'ACCEPTED_APK_CUSTODY_MISMATCH. No launch.' }
$oldDir = Join-Path $env:LOCALAPPDATA 'ASRA\ConversationMvpProviderRecoverySmoke'
foreach ($marker in @('start.used','collect.used')) {
    if (-not (Test-Path -LiteralPath (Join-Path $oldDir $marker))) { throw 'PRIOR_CONSUMED_MARKER_MISSING. Do not recreate/reset it.' }
}
if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$sdk = if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { $env:ANDROID_HOME }
$adb = Join-Path $sdk 'platform-tools\adb.exe'
$devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' }); Check-Exit 'ADB device query failed.'
if ($devices.Count -ne 1) { throw 'Exactly one Android device is required.' }
if ($Mode -eq 'VerifyInstalled') { & $adb shell am force-stop $package; Check-Exit 'Could not stop app. No activation.' }
$paths = @(& $adb shell pm path $package); Check-Exit 'Installed package query failed.'
$base = @($paths | Where-Object { $_ -match '^package:.*base\.apk\s*$' })
if ($base.Count -ne 1) { throw 'Installed APK is ambiguous.' }
$pull = Join-Path $env:TEMP ('asra-drive-handoff-' + [guid]::NewGuid().ToString('N') + '.apk')
try {
    & $adb pull ($base[0] -replace '^package:','').Trim() $pull | Out-Null; Check-Exit 'Installed APK readback failed.'
    if ((Get-FileHash -LiteralPath $pull -Algorithm SHA256).Hash -ne $expectedHash) { throw 'INSTALLED_APK_HASH_MISMATCH. No launch.' }
} finally { Remove-Item -LiteralPath $pull -Force -ErrorAction SilentlyContinue }
$account = @(& aws sts get-caller-identity --region ap-northeast-2 --query Account --output text --no-cli-pager)
Check-Exit 'AWS authentication check failed. No launch.'
if (($account -join '').Trim() -ne '068542298465') { throw 'WRONG_AWS_ACCOUNT. No launch.' }
$rawConfig = @(& aws lambda get-function-configuration --function-name asra-model-interpreter-dev --region ap-northeast-2 --output json --no-cli-pager)
Check-Exit 'DEV configuration check failed. No launch.'
$config = ($rawConfig -join "`n") | ConvertFrom-Json
$vars = $config.Environment.Variables
if ($config.State -ne 'Active' -or $config.LastUpdateStatus -ne 'Successful' -or
    $vars.ASRA_PRODUCT_MVP_NATURAL_FLOW_ID -ne $oldId -or $vars.ASRA_PRODUCT_MVP_NATURAL_FLOW_SOURCE -ne $androidSha) { throw 'DEV_NATURAL_FLOW_BINDING_MISMATCH. No launch.' }
$rawLedger = @(& aws dynamodb scan --table-name $vars.ASRA_C1_BUDGET_TABLE --consistent-read --region ap-northeast-2 --output json --no-cli-pager)
Check-Exit 'Retained ledger check failed. No launch.'
$ledger = ($rawLedger -join "`n") | ConvertFrom-Json
$newRows = @($ledger.Items | Where-Object { $_.pk.S.EndsWith(':' + $mvpId) })
$oldRows = @($ledger.Items | Where-Object { $_.pk.S.EndsWith(':' + $oldId) })
if ($oldRows.Count -ne 1) { throw 'PRIOR_NATURAL_FLOW_ROW_MISSING. STOP.' }
$old = $oldRows[0].data.S | ConvertFrom-Json
if ($oldRows[0].version.N -ne '2' -or $old.leases.Count -ne 1 -or $old.leases[0].state -ne 'INCOMPLETE' -or
    $old.leases[0].reason -ne 'provider_failure' -or $old.leases[0].session_id -ne $null -or $old.reserved_seconds -ne 15 -or $old.reconnects -ne 0) { throw 'PRIOR_NATURAL_FLOW_EVIDENCE_CHANGED. STOP.' }
$historical = @($ledger.Items | Where-Object { -not $_.pk.S.EndsWith(':' + $mvpId) })
if ($historical.Count -ne 7) { throw 'RETAINED_LEDGER_SET_CHANGED. STOP.' }
$historicalHash = Hash-Text ((@($historical | ForEach-Object { $_.pk.S + '|' + $_.version.N + '|' + $_.data.S } | Sort-Object)) -join "`n")
New-Item -ItemType Directory -Force -Path $stateDir | Out-Null
if ($Mode -eq 'VerifyInstalled') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'DRIVE_HANDOFF_ALREADY_RELEASED. No reset or retry.' }
    if ($newRows.Count) { throw 'RECOVERY_IDENTITY_ALREADY_CONSUMED. STOP.' }
    @{backend_sha=$ExpectedBackendSha;android_sha=$androidSha;apk_sha256=$expectedHash;signer=$expectedSigner;
      backend_code_sha256=$config.CodeSha256;historical_ledger_sha256=$historicalHash} | ConvertTo-Json | Set-Content -LiteralPath $recoveryCustody -Encoding UTF8
    Write-Host 'ANDROID_SOURCE_UNCHANGED=PASS; ACCEPTED_5939_APK_CUSTODY=PASS; INSTALLED_APK_READBACK=PASS'
    Write-Host 'PRIOR_117S_IDENTITY=CONSUMED; NEW_IDENTITY_ROW=ABSENT; ALL_PRIOR_MARKERS_PRESERVED=YES'
    Write-Host "BACKEND_HEAD=$ExpectedBackendSha; APK_SHA256=$expectedHash"
    Write-Host 'ANDROID_REBUILD=NO; REINSTALL=NO; APP_LAUNCH=NO; PAID_GPT_LIVE_SESSION=NO; NEXT=DEV_IDENTITY_ACTIVATION_AND_READBACK'
    exit 0
}
$accepted = Get-Content -LiteralPath $recoveryCustody -Raw | ConvertFrom-Json
if ($accepted.backend_sha -ne $ExpectedBackendSha -or $accepted.android_sha -ne $androidSha -or $accepted.apk_sha256 -ne $expectedHash -or
    $accepted.backend_code_sha256 -ne $config.CodeSha256 -or $accepted.historical_ledger_sha256 -ne $historicalHash -or
    $vars.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_ID -ne $mvpId -or $vars.ASRA_PRODUCT_MVP_PROVIDER_RECOVERY_SOURCE -ne $ExpectedBackendSha) { throw 'EXACT_RECOVERY_READBACK_MISMATCH. No launch.' }
if ($Mode -eq 'Start') {
    if (Test-Path -LiteralPath (Join-Path $stateDir 'start.used')) { throw 'DRIVE_HANDOFF_ALREADY_RELEASED. Do not delete marker or retry.' }
    if ($newRows.Count) { throw 'RECOVERY_ROW_NOT_ABSENT. No launch.' }
    try { $provider = Invoke-RestMethod -Uri 'https://status.openai.com/api/v2/summary.json' -TimeoutSec 20 }
    catch { throw 'OPENAI_STATUS_UNAVAILABLE. No launch; identity not consumed.' }
    $relevant = @($provider.components | Where-Object { $_.name -match '^(Realtime|Audio|Responses|Chat Completions|Login)$' })
    if (-not ($relevant | Where-Object { $_.name -eq 'Realtime' })) { throw 'OPENAI_STATUS_CONTRACT_UNKNOWN. No launch.' }
    if (@($relevant | Where-Object { $_.status -ne 'operational' }).Count) { throw 'ACTIVE_RELEVANT_PROVIDER_DEGRADATION. No launch.' }
    $relevantIds = @($relevant | ForEach-Object { $_.id })
    foreach ($incident in @($provider.incidents)) {
        if ($incident.status -in @('resolved','postmortem')) { continue }
        $affected = @($incident.components | ForEach-Object { if ($_ -is [string]) { $_ } else { $_.id } } |
            Where-Object { $_ -is [string] -and -not [string]::IsNullOrWhiteSpace($_) })
        $latestUpdate = @($incident.incident_updates | Select-Object -First 1)
        # The official summary omits component bindings for this unrelated reporting incident.
        # Exclude only its exact name and explicit current API-unaffected statement.
        if (-not @($affected | Where-Object { $_ -in $relevantIds }).Count -and
            $incident.name -ceq 'Delayed Costs data in the Compliance API' -and $latestUpdate.Count -eq 1 -and
            $latestUpdate[0].body -match 'API Platform requests remain unaffected') { continue }
        if (@($affected | Where-Object { $_ -in $relevantIds }).Count -or $incident.name -match '(?i)realtime|gpt.?live|audio' -or
            (-not $affected.Count -and $incident.name -match '(?i)api|platform|login|authentication')) { throw 'ACTIVE_RELEVANT_PROVIDER_INCIDENT. No launch.' }
    }
    Write-Host ('OPENAI_API_REALTIME_STATUS=NO_RELEVANT_INCIDENT_REPORTED; CHECKED_AT_UTC=' + [DateTime]::UtcNow.ToString('o'))
    $startTime = @(& $adb shell "date '+%m-%d %H:%M:%S.000'"); Check-Exit 'Device time query failed.'
    if ($startTime.Count -ne 1 -or $startTime[0] -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000\s*$') { throw 'DEVICE_LOG_TIME_UNAVAILABLE. No launch.' }
    $marker = [IO.File]::Open((Join-Path $stateDir 'start.used'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
    $marker.Dispose()
    $startTime[0].Trim() | Set-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Encoding ASCII
    & $adb shell am start -n "$package/com.rainbowphone89.asra.live.ConversationActivity" | Out-Null; Check-Exit 'One launch failed. Do not retry.'
    Write-Host 'ONE_DRIVE_HANDOFF_SMOKE_RELEASED=YES; ALL_PRIOR_IDENTITIES_REUSED=NO'
    Write-Host 'If connected, test the four natural-flow turns while parked. On startup error STOP; do not press reconnect.'
    exit 0
}
if (-not (Test-Path -LiteralPath (Join-Path $stateDir 'start.used'))) { throw 'Recovery has not been released.' }
if (Test-Path -LiteralPath (Join-Path $stateDir 'collect.used')) { throw 'DRIVE_HANDOFF_ALREADY_COLLECTED. No repeat.' }
if ($newRows.Count -ne 1) { throw 'RECOVERY_LEDGER_NOT_AVAILABLE. STOP.' }
$new = $newRows[0].data.S | ConvertFrom-Json
if ($new.leases.Count -ne 1 -or $new.reconnects -ne 0) { throw 'RECOVERY_ONE_SHOT_CONTRACT_CHANGED. STOP.' }
$lease = $new.leases[0]
$startTime = (Get-Content -LiteralPath (Join-Path $stateDir 'start.logtime') -Raw).Trim()
if ($startTime -notmatch '^\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.000$') { throw 'Invalid device log time.' }
$marker = [IO.File]::Open((Join-Path $stateDir 'collect.used'), [IO.FileMode]::CreateNew, [IO.FileAccess]::Write, [IO.FileShare]::None)
$marker.Dispose()
$logs = @(& $adb shell "logcat -d -T '$startTime' -s ASRA.MVP:I ASRA.Kakao:I"); Check-Exit 'Read-only logs failed.'
$logs | Where-Object { $_ -match 'TURN=\d+ (?:DELEGATION_RECEIVED|CONTEXT_READY|WEATHER_READY=(?:YES|NO)|PLACE_COUNT=\d+|ETA_READY|CANDIDATE_BOUND|COMMENTARY_SENT|NAV_HANDOFF|WEATHER_FAIL=(?:CONTEXT|REQUEST)|FINAL_RESULT=(?:CANDIDATE|NONE)|FINAL_ENRICHMENT=(?:PASS|FALLBACK)|FINAL_FAIL=(?:PROVIDER|INCOMPLETE|SCHEMA|VALIDATION))|STATE=|FINALIZATION=|CONVERSATION_EXACT_CANDIDATE_VALIDATED=|CONVERSATION_KAKAO_NAVIGATION_STARTED=' }
if ($lease.LIVE_CREATE_RESULT -in @('SUCCESS','PROVIDER_5XX','PROVIDER_4XX','NETWORK_UNKNOWN')) { Write-Host "LIVE_CREATE_RESULT=$($lease.LIVE_CREATE_RESULT)" }
if ($lease.UPSTREAM_HTTP_STATUS -is [int] -or $lease.UPSTREAM_HTTP_STATUS -is [long]) { Write-Host "UPSTREAM_HTTP_STATUS=$($lease.UPSTREAM_HTTP_STATUS)" }
if ($lease.LIVE_CREATE_DURATION_MS -is [int] -or $lease.LIVE_CREATE_DURATION_MS -is [long]) { Write-Host "LIVE_CREATE_DURATION_MS=$($lease.LIVE_CREATE_DURATION_MS)" }
Write-Host 'ALL_PRIOR_LEDGERS_UNCHANGED=PASS; PHYSICAL_FLOW_AND_CRASH_RESULT=USER_OBSERVATION_REQUIRED'
