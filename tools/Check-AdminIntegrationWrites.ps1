# Runs the rollback-only Oracle write check. Needs a finished build in target-admin.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
Set-Location $root
$classpathFile = 'target-admin\test-classpath.txt'
if (-not (Test-Path -LiteralPath $classpathFile)) { throw 'Run tools\Restart-AdminServer.ps1 first.' }

$env:HANKKI_DB_URL = Read-Host 'Oracle JDBC URL'
$env:HANKKI_DB_USERNAME = Read-Host 'Oracle account'
$secret = Read-Host 'Oracle password' -AsSecureString
try { $env:HANKKI_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password }
finally { Remove-Variable secret }

try {
    $classes = Join-Path $root 'target-admin\oracle-checks'
    New-Item -ItemType Directory -Path $classes -Force | Out-Null
    $cp = 'target-admin\classes;' + (Get-Content $classpathFile -Raw).Trim()
    & (Join-Path $jdk 'bin\javac.exe') '-encoding' 'UTF-8' '-cp' $cp '-d' $classes 'tools\Check-AdminIntegrationWrites.java'
    if ($LASTEXITCODE -ne 0) { throw 'Check tool failed to compile.' }
    & (Join-Path $jdk 'bin\java.exe') '-cp' "$cp;$classes" 'CheckAdminIntegrationWrites' '--rollback-only' | Tee-Object -FilePath 'target-admin\integration-writes.log'
    if ($LASTEXITCODE -ne 0) { throw 'Rollback check failed. See target-admin\integration-writes.log.' }
} finally {
    Remove-Item Env:HANKKI_DB_PASSWORD -ErrorAction SilentlyContinue
}
