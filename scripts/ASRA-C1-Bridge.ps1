param(
    [ValidateSet('Prepare','Start','Collect')][string]$Mode = 'Prepare',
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
function Status-Only([string]$url, [hashtable]$headers, [int]$expected, [string]$body='{}') {
    try { $r = Invoke-WebRequest -UseBasicParsing -Uri $url -Method Post -Headers $headers -ContentType 'application/json' -Body $body -TimeoutSec 25; $code = [int]$r.StatusCode }
    catch { if (-not $_.Exception.Response) { throw 'HTTP verification failed without a status.' }; $code = [int]$_.Exception.Response.StatusCode }
    if ($code -ne $expected) { throw "HTTP_GATE_FAILED expected=$expected observed=$code" }
}
function Deploy-C1 {
    if (-not (Get-Command aws -ErrorAction SilentlyContinue)) { throw 'AWS CLI is required.' }
    $stacks = (& aws cloudformation describe-stacks --stack-name $stackName --region $region --output json --no-cli-pager | ConvertFrom-Json).Stacks; Check-Exit 'Cannot read the existing ASRA DEV stack.'
    if ($stacks.Count -ne 1 -or $stacks[0].StackStatus -notin @('CREATE_COMPLETE','UPDATE_COMPLETE','UPDATE_ROLLBACK_COMPLETE')) { throw 'DEV stack is not in a stable state.' }
    $secretArn = ($stacks[0].Parameters | Where-Object ParameterKey -eq 'SecretArn').ParameterValue
    if (-not $secretArn) { throw 'Existing SecretArn parameter was not found.' }
    $raw = & aws cloudformation get-template --stack-name $stackName --template-stage Processed --region $region --output json --no-cli-pager | ConvertFrom-Json; Check-Exit 'Cannot read the existing packaged DEV template.'
    $deployed = if ($raw.TemplateBody -is [string]) { $raw.TemplateBody | ConvertFrom-Json } else { $raw.TemplateBody }
    $bucket = $deployed.Resources.ModelInterpreterFunction.Properties.Code.S3Bucket
    if ($bucket -isnot [string] -or -not $bucket) { throw 'Existing artifact S3 bucket could not be resolved. No new bucket will be created.' }
    $stage = Join-Path $env:TEMP ('asra-c1-deploy-' + [guid]::NewGuid().ToString('N'))
    try {
        $backend = Join-Path $stage 'backend'; New-Item -ItemType Directory -Force -Path $backend | Out-Null
        Copy-Item -LiteralPath (Join-Path $repo 'backend\src') -Destination $backend -Recurse
        Copy-Item -LiteralPath (Join-Path $repo 'backend\package.json') -Destination $backend
        # Stage an explicit source allowlist. Never package local .env, recordings or credential files.
        $template = Get-Content -LiteralPath (Join-Path $repo 'infra\aws\model-interpreter\template.yaml') -Raw
        $template = [regex]::Replace($template, '(?m)^      CodeUri:.*$', "      CodeUri: '" + ($backend -replace '\\','/') + "'")
        $tempTemplate = Join-Path $stage 'template.yaml'; $packaged = Join-Path $stage 'packaged.yaml'
        [IO.File]::WriteAllText($tempTemplate, $template, (New-Object Text.UTF8Encoding($false)))
        & aws cloudformation validate-template --template-body "file://$tempTemplate" --region $region --no-cli-pager | Out-Null; Check-Exit 'DEV template validation failed.'
        & aws cloudformation package --template-file $tempTemplate --s3-bucket $bucket --s3-prefix "asra-c1/$ExpectedSha" --output-template-file $packaged --region $region --no-cli-pager | Out-Null; Check-Exit 'DEV artifact packaging failed.'
        & aws cloudformation deploy --template-file $packaged --stack-name $stackName --capabilities CAPABILITY_IAM --parameter-overrides "SecretArn=$secretArn" --region $region --no-fail-on-empty-changeset --no-cli-pager; Check-Exit 'DEV deployment failed.'
        $base = (& aws cloudformation describe-stacks --stack-name $stackName --region $region --query "Stacks[0].Outputs[?OutputKey=='ApiBaseUrl'].OutputValue | [0]" --output text --no-cli-pager).Trim(); Check-Exit 'DEV URL could not be read.'
        if (-not $base.StartsWith('https://')) { throw 'Invalid DEV URL.' }
        $health = Invoke-RestMethod -Uri "$base/health" -TimeoutSec 20
        if (-not $health.ok -or $health.service -ne 'asra-model-interpreter') { throw 'Health contract changed.' }
        Status-Only "$base/v1/interpret" @{} 401
        Status-Only "$base/v1/live/session" @{} 401
        $props = Join-Path $env:USERPROFILE '.gradle\gradle.properties'
        $lines = @(Get-Content -LiteralPath $props)
        $tokenLine = $lines | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_DEV_TOKEN\s*=\s*\S+' } | Select-Object -First 1
        $urlLine = $lines | Where-Object { $_ -match '^\s*ASRA_MODEL_INTERPRETER_URL\s*=\s*\S+' } | Select-Object -First 1
        if (-not $tokenLine -or -not $urlLine) { throw 'Existing backend Gradle configuration is missing.' }
        if (($urlLine -split '=',2)[1].Trim().TrimEnd('/') -ne $base.TrimEnd('/')) { throw 'APK backend URL differs from the existing DEV stack.' }
        $token = ($tokenLine -split '=',2)[1].Trim()
        try { Status-Only "$base/v1/live/session" @{ Authorization = "Bearer $token" } 400 '{"sdp":"invalid","request_nonce":"00000000-0000-0000-0000-000000000000"}' }
        finally { $token = $null; $tokenLine = $null; $lines = $null }
        Write-Host 'DEV_DEPLOYMENT=PASS'
        Write-Host 'HEALTH_LEGACY_AUTH_LIVE_AUTH_INVALID_SDP=PASS'
        Write-Host 'PAID_PROVIDER_CALLS=0'
    } finally { Remove-Item -LiteralPath $stage -Recurse -Force -ErrorAction SilentlyContinue }
}
New-Item -ItemType Directory -Force -Path $stateDir | Out-Null
Assert-Head
if ($Mode -eq 'Prepare') {
    $gradle = Join-Path $env:LOCALAPPDATA 'ASRA\Tools\gradle-9.5.0\bin\gradle.bat'
    if (-not (Test-Path $gradle)) { throw 'Existing ASRA Gradle installation was not found.' }
    $env:GRADLE_USER_HOME = Join-Path $env:LOCALAPPDATA 'ASRA\KakaoGradleCache'
    if (-not $env:ANDROID_HOME -and -not $env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    & $gradle --no-daemon -p (Join-Path $repo 'app\android') :app:testDebugUnitTest --console=plain; Check-Exit 'Full Android unit suite failed. No paid session allowed.'
    & (Join-Path $repo 'scripts\build-android-kakao-debug.ps1')
    if (-not (Test-Path $apk)) { throw 'Exact local signed C1 APK was not produced.' }
    Assert-Head
    Deploy-C1
    $adb = Find-Adb; Assert-Device $adb
    $sdk = if ($env:ANDROID_SDK_ROOT) {$env:ANDROID_SDK_ROOT} else {$env:ANDROID_HOME}
    $tools = Get-ChildItem (Join-Path $sdk 'build-tools') -Directory | Sort-Object { [version]$_.Name } -Descending | Select-Object -First 1
    $signer = Join-Path $tools.FullName 'apksigner.bat'
    $cert = @(& $signer verify --print-certs $apk); Check-Exit 'C1 signature verification failed.'
    $newCert = ($cert | Select-String 'Signer #1 certificate SHA-256 digest:' | Select-Object -First 1).ToString().Split(':')[-1].Trim()
    $oldPath = @(& $adb shell pm path $package | Where-Object { $_ -match 'base\.apk$' })
    if ($oldPath.Count -ne 1) { throw 'Existing installed ASRA base APK was not found. No uninstall will be performed.' }
    $oldApk = Join-Path $stateDir 'installed-base.apk'
    try {
        & $adb pull ($oldPath[0].Trim() -replace '^package:','') $oldApk | Out-Null; Check-Exit 'Cannot inspect installed signer.'
        $oldCert = @(& $signer verify --print-certs $oldApk); Check-Exit 'Installed signature verification failed.'
        $oldDigest = ($oldCert | Select-String 'Signer #1 certificate SHA-256 digest:' | Select-Object -First 1).ToString().Split(':')[-1].Trim()
        if ($oldDigest -ne $newCert) { throw 'SIGNER_LINEAGE_MISMATCH. No install or uninstall performed.' }
    } finally { Remove-Item -LiteralPath $oldApk -Force -ErrorAction SilentlyContinue }
    & $adb shell am force-stop $package; Check-Exit 'Cannot stop ASRA before installation.'
    & $adb install -r $apk; Check-Exit 'Same-signer update failed.'
    $hash = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash
    @{ head=$ExpectedSha; apk_sha256=$hash; signer_sha256=$newCert; prepared=$true; started=$false } | ConvertTo-Json | Set-Content -LiteralPath $custodyFile -Encoding UTF8
    Write-Host "IMPLEMENTATION_HEAD=$ExpectedSha"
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
