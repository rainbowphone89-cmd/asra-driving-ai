$ErrorActionPreference = 'Stop'
$tokens = $null; $errors = $null
$ast = [System.Management.Automation.Language.Parser]::ParseFile((Join-Path $PSScriptRoot 'ASRA-C1-Bridge.ps1'), [ref]$tokens, [ref]$errors)
if ($errors.Count -gt 0) { throw 'C1 bridge syntax invalid.' }
$function = $ast.FindAll({ param($node) $node -is [System.Management.Automation.Language.FunctionDefinitionAst] -and $node.Name -eq 'Read-SignerDigest' }, $false)
if (@($function).Count -ne 1) { throw 'Expected one signer parser.' }
. ([scriptblock]::Create($function.Extent.Text))
$digest = 'f2423bba6f524d9365a515747e1b0339d85fa91a01a908e8a9d55350466e1239'
foreach ($prefix in @('Signer #1','V3.0 Signer:','V3.1 Signer:')) {
    if ((Read-SignerDigest @("$prefix certificate SHA-256 digest: $digest")) -ne $digest) { throw 'Signer output format regression.' }
}
if ((Read-SignerDigest @("Signer #1 certificate SHA-256 digest: $($digest.ToUpperInvariant())")) -ne $digest) { throw 'Digest case regression.' }
if ((Read-SignerDigest @("V3.0 Signer: certificate SHA-256 digest: $digest", "V3.1 Signer: certificate SHA-256 digest: $digest")) -ne $digest) { throw 'Same-certificate scheme output regression.' }
$invalid = @(
    @{ Lines = @('Verifies') },
    @{ Lines = @('Signer #1 certificate SHA-256 digest: abc') },
    @{ Lines = @("Signer #1 certificate SHA-1 digest: $digest") },
    @{ Lines = @("Signer #1 certificate SHA-256 digest: $digest", ('Signer #2 certificate SHA-256 digest: ' + ('0' * 64))) }
)
foreach ($case in $invalid) {
    $rejected = $false
    try { Read-SignerDigest $case.Lines | Out-Null } catch { $rejected = $true }
    if (-not $rejected) { throw 'Missing, malformed or conflicting signer was admitted.' }
}
Write-Host 'SIGNER_PARSER_REGRESSIONS=9/9_PASS'
