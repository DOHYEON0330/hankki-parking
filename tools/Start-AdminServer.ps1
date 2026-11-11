param(
    [string]$TomcatHome = 'C:\dev\apache-tomcat-9.0.122',
    [ValidateRange(1024,65535)][int]$Port = 8080,
    [switch]$Stop,
    [switch]$NoBuild
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$serverBase = Join-Path $projectRoot 'target-admin\tomcat'
$pidFile = Join-Path $serverBase 'server.pid'
if (Test-Path -LiteralPath $pidFile) {
    $serverPid = [int](Get-Content -LiteralPath $pidFile -Raw).Trim()
    $candidate = Get-CimInstance Win32_Process -Filter "ProcessId = $serverPid" -ErrorAction SilentlyContinue
    if ($candidate -and $candidate.Name -eq 'java.exe' -and $candidate.CommandLine.Contains("-Dcatalina.base=$serverBase")) {
        if ($Stop) { Stop-Process -Id $serverPid; Wait-Process -Id $serverPid -Timeout 5 -ErrorAction SilentlyContinue; Remove-Item -LiteralPath $pidFile; return }
        throw 'This server is running. Use -Stop before rebuilding.'
    }
}
if ($Stop) { Write-Output 'No matching admin server is running.'; return }
if (Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue) { throw 'Port occupied. No existing server was stopped.' }
$javaExe = (Get-Command java -ErrorAction Stop).Source
$jdkRoot = Split-Path -Parent (Split-Path -Parent $javaExe)
$serverInfo = & $javaExe '-cp' (Join-Path $TomcatHome 'lib\catalina.jar') 'org.apache.catalina.util.ServerInfo'
if (-not ($serverInfo -match 'Apache Tomcat/9\.')) { throw 'Tomcat 9 is required.' }
if (-not $NoBuild) {
    Push-Location $projectRoot
    $previousJavaHome = $env:JAVA_HOME
    try { $env:JAVA_HOME = $jdkRoot; & '.\mvnw.cmd' '-q' '-Padmin-validation' 'package'; if ($LASTEXITCODE -ne 0) { throw 'Build failed.' } }
    finally { $env:JAVA_HOME = $previousJavaHome; Pop-Location }
}
$war = Join-Path $projectRoot 'target-admin\app-1.0.0-SNAPSHOT.war'
if (-not (Test-Path -LiteralPath $war)) { throw 'Build with mvnw -Padmin-validation package first.' }
foreach ($folder in @('conf','logs','temp','work','webapps')) { New-Item -ItemType Directory -Path (Join-Path $serverBase $folder) -Force | Out-Null }
Copy-Item -LiteralPath $war -Destination (Join-Path $serverBase 'webapps\hankki.war') -Force
Copy-Item -LiteralPath (Join-Path $TomcatHome 'conf\web.xml') -Destination (Join-Path $serverBase 'conf\web.xml') -Force
$utf8 = New-Object System.Text.UTF8Encoding($false)
[IO.File]::WriteAllText((Join-Path $serverBase 'conf\context.xml'), '<Context><JarScanner><JarScanFilter tldSkip="*" tldScan="jstl-*.jar" pluggabilitySkip="*"/></JarScanner></Context>', $utf8)
[IO.File]::WriteAllText((Join-Path $serverBase 'conf\server.xml'), @"
<?xml version="1.0" encoding="UTF-8"?>
<Server port="-1"><Service name="HankkiAdmin"><Connector address="127.0.0.1" port="$Port" protocol="HTTP/1.1" URIEncoding="UTF-8"/><Engine name="HankkiAdmin" defaultHost="localhost"><Host name="localhost" appBase="webapps" unpackWARs="false" autoDeploy="false" deployOnStartup="true"/></Engine></Service></Server>
"@, $utf8)
$arguments = @('-Dfile.encoding=UTF-8','--add-opens=java.base/java.io=ALL-UNNAMED',"`"-Dcatalina.home=$TomcatHome`"","`"-Dcatalina.base=$serverBase`"","`"-Djava.io.tmpdir=$(Join-Path $serverBase 'temp')`"",'-cp',"`"$(Join-Path $TomcatHome 'bin\bootstrap.jar');$(Join-Path $TomcatHome 'bin\tomcat-juli.jar')`"",'org.apache.catalina.startup.Bootstrap','start')
$process = Start-Process -FilePath $javaExe -ArgumentList $arguments -WindowStyle Hidden -PassThru -WorkingDirectory $projectRoot -RedirectStandardOutput (Join-Path $serverBase 'logs\stdout.log') -RedirectStandardError (Join-Path $serverBase 'logs\stderr.log')
[IO.File]::WriteAllText($pidFile,[string]$process.Id,$utf8)
Write-Output "Local server started: http://127.0.0.1:$Port/hankki/admin/dashboard"
Write-Output 'Authentication contracts and a matching Oracle schema are required. No login bypass is provided.'
