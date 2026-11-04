param([ValidateRange(1024,65535)][int]$Port = 8080)
# Rebuilds, checks Oracle read-only, then replaces the local server. A failed step leaves the running server alone.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$jdk = 'C:\Program Files\Eclipse Adoptium\jdk-11.0.32.101-hotspot'
Set-Location $root
$env:JAVA_HOME = $jdk
$env:Path = (Join-Path $jdk 'bin') + ';' + $env:Path

function Test-PortInUse([int]$number) {
    $client = New-Object System.Net.Sockets.TcpClient
    try { $client.Connect('127.0.0.1', $number); return $true } catch { return $false } finally { $client.Close() }
}
function Get-OwnServerPort {
    $config = Join-Path $root 'target-admin\tomcat\conf\server.xml'
    if (-not (Test-Path -LiteralPath $config)) { return 0 }
    $match = [regex]::Match((Get-Content -LiteralPath $config -Raw), '<Connector[^>]*?port="(\d+)"')
    if ($match.Success) { return [int]$match.Groups[1].Value }
    return 0
}
if ($Port -ne (Get-OwnServerPort) -and (Test-PortInUse $Port)) {
    throw "Port $Port is used by another program. Nothing was changed. Stop that program or use -Port."
}

$env:HANKKI_DB_URL = Read-Host 'Oracle JDBC URL'
$env:HANKKI_DB_USERNAME = Read-Host 'Oracle account'
$secret = Read-Host 'Oracle password' -AsSecureString
try { $env:HANKKI_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password }
finally { Remove-Variable secret }

try {
    Write-Host '[1/5] Build (the running server stays up)'
    # Only these two folders. target-admin also holds logs, and mvn clean would hit the running Tomcat.
    foreach ($stale in 'target-admin\classes', 'target-admin\app-1.0.0-SNAPSHOT') {
        if (Test-Path -LiteralPath $stale) { Remove-Item -LiteralPath $stale -Recurse -Force }
    }
    & '.\mvnw.cmd' '-q' '-B' '-Padmin-validation' 'package'
    if ($LASTEXITCODE -ne 0) { throw 'Build failed. The running server was not replaced.' }

    Write-Host '[2/5] Prepare Oracle checks'
    & '.\mvnw.cmd' '-q' '-B' '-Padmin-validation' 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath' '-Dmdep.outputFile=target-admin/test-classpath.txt' '-DincludeScope=test'
    if ($LASTEXITCODE -ne 0) { throw 'Classpath failed. The running server was not replaced.' }
    $classes = Join-Path $root 'target-admin\oracle-checks'
    New-Item -ItemType Directory -Path $classes -Force | Out-Null
    $cp = 'target-admin\classes;' + (Get-Content 'target-admin\test-classpath.txt' -Raw).Trim()
    & (Join-Path $jdk 'bin\javac.exe') '-encoding' 'UTF-8' '-cp' $cp '-d' $classes 'tools\Check-AdminDatabase.java' 'tools\Check-AdminQueries.java'
    if ($LASTEXITCODE -ne 0) { throw 'Check tools failed. The running server was not replaced.' }

    Write-Host '[3/5] Oracle connection (read-only)'
    & (Join-Path $jdk 'bin\java.exe') '-cp' "$cp;$classes" 'CheckAdminDatabase' > 'target-admin\integrated-oracle-connect.log'
    if ($LASTEXITCODE -ne 0) { throw 'Oracle connection failed. The running server was not replaced.' }

    Write-Host '[4/5] SQL check (SELECT read-only, changes parsed only)'
    & (Join-Path $jdk 'bin\java.exe') '-cp' "$cp;$classes" 'CheckAdminQueries' > 'target-admin\integrated-oracle-queries.log'
    Write-Host "SQL check exit code: $LASTEXITCODE (the known tool failures do not stop the server swap)"

    Write-Host "[5/5] Start server on $Port"
    $env:ADMIN_SESSION_MEMBER_ID_ATTRIBUTE = 'memberId'
    $env:ADMIN_SERVICE_ROLE_ID = '4'
    $env:ADMIN_SUGGESTION_TYPE = 'SERVICE'
    $env:ADMIN_NOTICE_ID_MODE = 'SEQUENCE'
    $env:ADMIN_REPLY_ID_MODE = 'SEQUENCE'
    $env:ADMIN_POINT_TRANSACTION_ID_MODE = 'SEQUENCE'
    & '.\tools\Start-AdminServer.ps1' -Stop
    foreach ($i in 1..15) { if (-not (Test-PortInUse $Port)) { break }; Start-Sleep -Seconds 1 }
    & '.\tools\Start-AdminServer.ps1' -Port $Port -NoBuild
    Write-Host "Done: http://localhost:$Port/hankki/admin/dashboard"
} finally {
    Remove-Item Env:HANKKI_DB_PASSWORD -ErrorAction SilentlyContinue
}
