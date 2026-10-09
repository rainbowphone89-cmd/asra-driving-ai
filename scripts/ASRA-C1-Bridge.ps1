param(
    [ValidateSet('Prepare','ResumePrepare','Start','Collect')][string]$Mode = 'Prepare',
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-f0-9]{40}$')][string]$ExpectedSha
)
$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
$region = 'ap-northeast-2'
$stackName = 'asra-model-interpreter-dev'
$package = 'com.rainbowphone89.asra'
$stateDir = Join-Path $env:LOCALAPPDATA 'ASRA\C1'
$custodyFile = Join-Path $stateDir 'custody.json'
$apk = Join-Path $env:USERPROFILE 'Downloads\ASRA-kakao-debug-v0.6.0-c1.apk'
function Check-Exit([string]$message) { if ($LASTEXITCODE -ne 0) { throw $message } }
function Assert-Head {
    $head = (& git -C $repo rev-parse HEAD).Trim(); Check-Exit 'Git HEAD could not be read.'
    if ($head -ne $ExpectedSha) { throw "HEAD_MISMATCH=$head" }
    $dirty = & git -C $repo status --porcelain --untracked-files=no
    if ($dirty) { throw 'Tracked local changes exist. Stop without overwriting them.' }
}
function Read-SignerDigest([object[]]$lines) {
    $digests = @($lines | ForEach-Object {
        $line = [string]$_
        if ($line -match '^\s*(?:Signer #\d+|V\d+(?:\.\d+)? Signer):? certificate SHA-256 digest:\s*([a-fA-F0-9]{64})\s*$') {
            $Matches[1].ToLowerInvariant()
        }
    } | Select-Object -Unique)
    if ($digests.Count -ne 1) { throw 'SIGNER_DIGEST_MISSING_OR_AMBIGUOUS. No install performed.' }
    return $digests[0]
}
function Find-Adb {
    $command = Get-Command adb -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    $sdk = if ($env:ANDROID_SDK_ROOT) {$env:ANDROID_SDK_ROOT} elseif ($env:ANDROID_HOME) {$env:ANDROID_HOME} else {Join-Path $env:LOCALAPPDATA 'Android\Sdk'}
    $path = Join-Path $sdk 'platform-tools\adb.exe'
    if (-not (Test-Path $path)) { throw 'ADB was not found.' }
    return $path
}
function Assert-Device([string]$adb) {
    $devices = @(& $adb devices | Where-Object { $_ -match '^\S+\s+device$' })
    if ($devices.Count -ne 1) { throw 'Exactly one authorized Android device is required.' }
}
function Status-Only([string]$url, [hashtable]$headers, [int]$expected, [string]$body='{}', [string]$expectedError='unauthorized') {
    try {
        $r = Invoke-WebRequest -UseBasicParsing -Uri $url -Method Post -Headers $headers -ContentType 'application/json' -Body $body -TimeoutSec 25
        $code = [int]$r.StatusCode; $content = $r.Content
    } catch {
        if (-not $_.Exception.Response) { throw 'HTTP verification failed without a status.' }
        $code = [int]$_.Exception.Response.StatusCode
        $content = $_.ErrorDetails.Message
        if (-not $content) {
            $reader = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
            try { $content = $reader.ReadToEnd() } finally { $reader.Dispose() }
        }
    }
    if ($code -ne $expected) { throw "HTTP_GATE_FAILED expected=$expected observed=$code" }
    try { $payload = $content | ConvertFrom-Json } catch { throw 'HTTP gate returned an invalid JSON body.' }
    if ($payload.error -ne $expectedError) { throw 'HTTP gate returned an unexpected error contract.' }
}
function Deploy-C1 {
    if (-not (Get-Command aws -ErrorAction SilentlyContinue)) { throw 'AWS CLI is required.' }
    $stacks = (& aws cloudformation describe-stacks --stack-name $stackName --region $region --output json --no-cli-pager | ConvertFrom-Json).Stacks; Check-Exit 'Cannot read the existing ASRA DEV stack.'
    if ($stacks.Count -ne 1 -or $stacks[0].StackStatus -notin @('CREATE_COMPLETE','UPDATE_COMPLETE','UPDATE_ROLLBACK_COMPLETE')) { throw 'DEV stack is not in a stable state.' }
    $stage = Join-Path $env:TEMP ('asra-c1-deploy-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Force -Path $stage | Out-Null
    try {
        $rawText = & aws cloudformation get-template --stack-name $stackName --template-stage Processed --region $region --output json --no-cli-pager
        Check-Exit 'Cannot read the existing processed DEV template.'
        $raw = ($rawText -join "`n") | ConvertFrom-Json
        $deployed = if ($raw.TemplateBody -is [string]) { $raw.TemplateBody | ConvertFrom-Json } else { $raw.TemplateBody }
        $inputTemplate = Join-Path $stage 'deployed.json'
        $tempTemplate = Join-Path $stage 'c1.json'
        $utf8 = New-Object Text.UTF8Encoding($false)
        [IO.File]::WriteAllText($inputTemplate, ($deployed | ConvertTo-Json -Depth 100 -Compress), $utf8)
        & node (Join-Path $repo 'backend\scripts\c1-inline-template.mjs') $inputTemplate $tempTemplate
        Check-Exit 'Inline C1 bundle/template reconciliation failed. No DEV mutation performed.'
        & aws cloudformation validate-template --template-body "file://$tempTemplate" --region $region --no-cli-pager | Out-Null
        Check-Exit 'Inline DEV template validation failed.'
        $parameters = @($stacks[0].Parameters | ForEach-Object { @{ParameterKey=$_.ParameterKey; UsePreviousValue=$true} })
        $parameterFile = Join-Path $stage 'parameters.json'
        [IO.File]::WriteAllText($parameterFile, (ConvertTo-Json -InputObject $parameters -Compress), $utf8)
        $changeName = 'asra-c1-' + [guid]::NewGuid().ToString('N')
        & aws cloudformation create-change-set --stack-name $stackName --change-set-name $changeName --change-set-type UPDATE --template-body "file://$tempTemplate" --parameters "file://$parameterFile" --capabilities CAPABILITY_IAM --region $region --no-cli-pager | Out-Null
        Check-Exit 'C1 DEV change set creation failed.'
        & aws cloudformation wait change-set-create-complete --stack-name $stackName --change-set-name $changeName --region $region --no-cli-pager
        Check-Exit 'C1 DEV change set did not validate. No execution performed.'
        $planText = & aws cloudformation describe-change-set --stack-name $stackName --change-set-name $changeName --region $region --output json --no-cli-pager
        Check-Exit 'C1 DEV change set could not be inspected.'
        $plan = ($planText -join "`n") | ConvertFrom-Json
        $validationText = & aws cloudformation describe-events --change-set-name $plan.ChangeSetId --region $region --output json --no-cli-pager
        Check-Exit 'C1 pre-deployment validation events could not be read. No execution performed.'
        $validation = ($validationText -join "`n") | ConvertFrom-Json
        if (@($validation.OperationEvents | Where-Object { $_.EventType -eq 'VALIDATION_ERROR' }).Count -gt 0) { throw 'C1 change set has validation findings. No execution performed.' }
        $adds = @('C1LiveBudget','C1LiveBudgetPolicy','ModelInterpreterFunctionLiveSessionPermission','ModelInterpreterFunctionLiveFinishPermission')
        $mods = @('ModelInterpreterFunction','ModelInterpreterApi')
        $changes = @($plan.Changes | ForEach-Object { $_.ResourceChange })
        if ($changes.Count -ne 6 -or $plan.Status -ne 'CREATE_COMPLETE' -or $plan.ExecutionStatus -ne 'AVAILABLE') { throw 'Unexpected C1 change set. No execution performed.' }
        foreach ($change in $changes) {
            if ($change.Action -eq 'Add' -and $change.LogicalResourceId -in $adds) { continue }
            if ($change.Action -eq 'Modify' -and $change.LogicalResourceId -in $mods -and $change.Replacement -eq 'False') { continue }
            throw 'Unexpected resource change or replacement. No execution performed.'
        }
        if (@($changes.LogicalResourceId | Select-Object -Unique).Count -ne 6) { throw 'Duplicate resource change. No execution performed.' }
        Assert-Head
        & aws cloudformation execute-change-set --stack-name $stackName --change-set-name $changeName --region $region --no-cli-pager | Out-Null
        Check-Exit 'C1 DEV change set execution failed.'
        & aws cloudformation wait stack-update-complete --stack-name $stackName --region $region --no-cli-pager
        Check-Exit 'C1 DEV stack update did not complete. Do not launch a paid session.'
        $base = (& aws cloudformation describe-stacks --stack-name $stackName --region $region --query "Stacks[0].Outputs[?OutputKey=='ApiBaseUrl'].OutputValue | [0]" --output text --no-cli-pager).Trim(); Check-Exit 'DEV URL could not be read.'
        if (-not $base.StartsWith('https://')) { throw 'Invalid DEV URL.' }
        $health = Invoke-RestMethod -Uri "$base/health" -TimeoutSec 20
        if (-not $health.ok -or $health.service -ne 'asra-model-interpreter') { throw 'Health contract changed.' }
        Status-Only "$base/v1/interpret" @{} 401
        Status-Only "$base/v1/live/session" @{} 401
        Status-Only "$base/v1/live/session/finish" @{} 401
        $props = Join-Path $env:USERPROFILE '.gradle\gradle.properties'
        $lines = @(Get-Content -LiteralPath $props)
        $tokenLine = $lines | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_DEV_TOKEN\s*=\s*\S+' } | Select-Object -First 1
        $urlLine = $lines | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_URL\s*=\s*\S+' } | Select-Object -First 1
        if (-not $tokenLine -or -not $urlLine) { throw 'Existing backend Gradle configuration is missing.' }
        if (($urlLine -split '=',2)[1].Trim().TrimEnd('/') -ne $base.TrimEnd('/')) { throw 'APK backend URL differs from the existing DEV stack.' }
        $token = ($tokenLine -split '=',2)[1].Trim()
        try { Status-Only "$base/v1/live/session" @{ Authorization = "Bearer $token" } 400 '{"sdp":"invalid","request_nonce":"00000000-0000-0000-0000-000000000000"}' 'invalid_live_request' }
        finally { $token = $null; $tokenLine = $null; $lines = $null }
        Write-Host 'DEV_DEPLOYMENT=PASS'
        Write-Host 'HEALTH_LEGACY_AUTH_LIVE_AUTH_INVALID_SDP=PASS'
        Write-Host 'PAID_PROVIDER_CALLS=0'
    } finally { Remove-Item -LiteralPath $stage -Recurse -Force -ErrorAction SilentlyContinue }
}
New-Item -ItemType Directory -Force -Path $stateDir | Out-Null
Assert-Head
if ($Mode -in @('Prepare','ResumePrepare')) {
    $apkSourceHead = $ExpectedSha
    if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    if ($Mode -eq 'ResumePrepare') {
        $apkSourceHead = '1afa17a8f80fd14cea03b6e0ee39465fb1931dbf'
        $retainedHash = 'febbbfaa1d8ecdbf4f645ca772e7822945f55772b8f03a3dcb6cd78924f3c9a9'
        if (-not (Test-Path -LiteralPath $apk) -or (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $retainedHash) { throw 'Retained C1 APK custody mismatch. No rebuild or deployment performed.' }
        & git -C $repo merge-base --is-ancestor $apkSourceHead $ExpectedSha; Check-Exit 'Retained build source is not an ancestor.'
        & git -C $repo diff --quiet $apkSourceHead $ExpectedSha -- app/android backend scripts/build-android-kakao-debug.ps1
        Check-Exit 'APK/backend/build inputs changed since the retained validated build. Resume refused.'
        Write-Host "RETAINED_VALIDATED_BUILD_HEAD=$apkSourceHead"
        Write-Host 'RETAINED_APK_RUNTIME_SOURCE_IDENTITY=PASS; REBUILD=NO'
    } else {
    $gradle = Join-Path $env:LOCALAPPDATA 'ASRA\Tools\gradle-9.5.0\bin\gradle.bat'
    if (-not (Test-Path $gradle)) { throw 'Existing ASRA Gradle installation was not found.' }
    $env:GRADLE_USER_HOME = Join-Path $env:LOCALAPPDATA 'ASRA\KakaoGradleCache'
    if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    & npm --prefix (Join-Path $repo 'backend') test; Check-Exit 'Backend/bundle tests failed. No DEV deployment allowed.'
    & $gradle --no-daemon -p (Join-Path $repo 'app\android') :app:testDebugUnitTest --console=plain; Check-Exit 'Full Android unit suite failed. No paid session allowed.'
    & (Join-Path $repo 'scripts\build-android-kakao-debug.ps1')
    }
    if (-not (Test-Path $apk)) { throw 'Exact local signed C1 APK was not produced.' }
    Assert-Head
    $adb = Find-Adb; Assert-Device $adb
    $sdk = if ($env:ANDROID_SDK_ROOT) {$env:ANDROID_SDK_ROOT} else {$env:ANDROID_HOME}
    $tools = Get-ChildItem (Join-Path $sdk 'build-tools') -Directory | Sort-Object { [version]$_.Name } -Descending | Select-Object -First 1
    $signer = Join-Path $tools.FullName 'apksigner.bat'
    $cert = @(& $signer verify --print-certs $apk); Check-Exit 'C1 signature verification failed.'
    $newCert = Read-SignerDigest $cert
    if ($newCert -notmatch '^[a-fA-F0-9]{64}$') { throw 'C1 signer digest invalid.' }
    $oldPath = @(& $adb shell pm path $package | Where-Object { $_ -match 'base\.apk$' })
    if ($oldPath.Count -ne 1) { throw 'Existing installed ASRA base APK was not found. No uninstall will be performed.' }
    $oldApk = Join-Path $stateDir 'installed-base.apk'
    try {
        & $adb pull ($oldPath[0].Trim() -replace '^package:','') $oldApk | Out-Null; Check-Exit 'Cannot inspect installed signer.'
        $oldCert = @(& $signer verify --print-certs $oldApk); Check-Exit 'Installed signature verification failed.'
        $oldDigest = Read-SignerDigest $oldCert
        if ($oldDigest -ne $newCert) { throw 'SIGNER_LINEAGE_MISMATCH. No install or uninstall performed.' }
    } finally { Remove-Item -LiteralPath $oldApk -Force -ErrorAction SilentlyContinue }
    $aapt = Join-Path $tools.FullName 'aapt.exe'
    $badging = @(& $aapt dump badging $apk); Check-Exit 'C1 APK metadata inspection failed.'
    $packageLine = $badging | Where-Object { $_ -match "^package: name='com\.rainbowphone89\.asra' versionCode='51' versionName='0\.6\.0-c1'" }
    if (-not $packageLine) { throw 'C1 APK package/version mismatch.' }
    $admittedApkHash = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash
    Deploy-C1
    Assert-Head
    if ((Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $admittedApkHash) { throw 'APK changed after signer gate. No install performed.' }
    & $adb shell am force-stop $package; Check-Exit 'Cannot stop ASRA before installation.'
    & $adb install -r $apk; Check-Exit 'Same-signer update failed.'
    $hash = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash
    @{ head=$ExpectedSha; apk_source_head=$apkSourceHead; apk_sha256=$hash; apk_bytes=(Get-Item -LiteralPath $apk).Length; package=$package; version="0.6.0-c1"; version_code=51; signer_sha256=$newCert; prepared=$true; started=$false } | ConvertTo-Json | Set-Content -LiteralPath $custodyFile -Encoding UTF8
    Write-Host "IMPLEMENTATION_HEAD=$ExpectedSha"
    Write-Host "APK_PATH=$apk"
    Write-Host ("APK_BYTES=" + (Get-Item -LiteralPath $apk).Length)
    Write-Host "APK_PACKAGE=$package; VERSION=0.6.0-c1; VERSION_CODE=51"
    Write-Host "APK_SHA256=$hash"
    Write-Host "SIGNER_SHA256=$newCert"
    Write-Host 'FULL_ANDROID_UNIT_ASSEMBLE_SIGNED_INSTALL=PASS'
    Write-Host 'C1_READY_FOR_PARKED_PHYSICAL_SMOKE'
    Write-Host 'APP_NOT_LAUNCHED; PAID_LIVE_SESSIONS=0'
    exit
}
if (-not (Test-Path $custodyFile)) { throw 'Run Prepare first.' }
$custody = Get-Content -LiteralPath $custodyFile -Raw | ConvertFrom-Json
if (-not $custody.prepared -or $custody.head -ne $ExpectedSha -or (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash -ne $custody.apk_sha256) { throw 'C1 custody mismatch.' }
$adb = Find-Adb; Assert-Device $adb
if ($Mode -eq 'Start') {
    if ($custody.started) { throw 'Smoke already launched. Use the in-app network retry only after a real transport failure; do not reset the budget.' }
    $custody.started=$true; $custody | ConvertTo-Json | Set-Content -LiteralPath $custodyFile -Encoding UTF8
    Write-Host 'PARKED_DEVICE_ONLY; MAX_CUMULATIVE_LIVE_DURATION=20_MINUTES; NO_NAVIGATION'
    & $adb shell am start -W -n "$package/.live.ConversationActivity"; Check-Exit 'C1 launch failed.'
    Write-Host 'Listen for the first greeting; speak five turns; interrupt by speaking; then tap conversation end.'
    exit
}
$logs = @(& $adb logcat -d -v brief -s 'ASRA.C1:I' '*:S'); Check-Exit 'C1 metadata collection failed.'
$safe = @($logs | Where-Object { $_ -match '(STATE=|TRANSPORT_FAILURE=|SESSION_STARTED MONOTONIC_MS=|FINALIZATION=|BUDGET_FINALIZATION_REPORT=)' })
$safe | ForEach-Object { Write-Host $_ }
$seconds = 0.0; $confirmed = 0
foreach ($line in $safe) { if ($line -match 'FINALIZATION=CONFIRMED.*USAGE_SECONDS=([0-9.]+)') { $seconds += [double]::Parse($Matches[1],[Globalization.CultureInfo]::InvariantCulture); $confirmed++ } }
if ($confirmed -gt 0) { Write-Host "CONFIRMED_USAGE_SECONDS=$seconds"; Write-Host ('VOICE_COST_FROM_REPORTED_USAGE_USD=' + ($seconds / 60.0 * 0.05).ToString('F6',[Globalization.CultureInfo]::InvariantCulture)) }
else { Write-Host 'FINAL_USAGE=INCOMPLETE_OR_NOT_YET_COLLECTED; COST_NOT_ZERO_ATTESTED' }
Write-Host 'FIRST_GREETING_MULTI_TURN_CONTEXT_BARGE_IN_NO_HALLUCINATION=USER_OBSERVATION_REQUIRED'
Write-Host 'C1_PASS=NOT_YET_ATTESTED; C2_NOT_STARTED; PRODUCTION_ACTIVATION=NO; V1_COMPLETE=NO'
