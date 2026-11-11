# Runs the Oracle lock wait check. It writes nothing. Needs a finished build in target-admin.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
Set-Location $root
. (Join-Path $PSScriptRoot 'AdminDbConfig.ps1')
$classpathFile = 'target-admin\test-classpath.txt'
if (-not (Test-Path -LiteralPath $classpathFile)) { throw 'Run tools\Restart-AdminServer.ps1 first.' }

Set-AdminDbEnvironment

try {
    $classes = Join-Path $root 'target-admin\oracle-checks'
    New-Item -ItemType Directory -Path $classes -Force | Out-Null
    $cp = 'target-admin\classes;' + (Get-Content $classpathFile -Raw).Trim()
    & (Join-Path $jdk 'bin\javac.exe') '-encoding' 'UTF-8' '-cp' $cp '-d' $classes 'tools\Check-AdminLockWait.java'
    if ($LASTEXITCODE -ne 0) { throw 'Check tool failed to compile.' }
    & (Join-Path $jdk 'bin\java.exe') '-cp' "$cp;$classes" 'CheckAdminLockWait' '--read-only-locks' | Tee-Object -FilePath 'target-admin\lock-wait.log'
    if ($LASTEXITCODE -ne 0) { throw 'Lock wait check failed. See target-admin\lock-wait.log.' }
} finally {
    Remove-Item Env:HANKKI_DB_PASSWORD -ErrorAction SilentlyContinue
}
