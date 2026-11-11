param([string]$TomcatHome='C:\dev\apache-tomcat-9.0.122',[ValidateRange(1024,65535)][int]$Port=8096,[switch]$Stop)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path -Parent $PSScriptRoot
$serverBase=Join-Path $projectRoot 'target-admin\fixture-tomcat'
$pidFile=Join-Path $serverBase 'server.pid'
if(Test-Path -LiteralPath $pidFile){
    $fixturePid=[int](Get-Content -LiteralPath $pidFile -Raw).Trim()
    $candidate=Get-CimInstance Win32_Process -Filter "ProcessId = $fixturePid" -ErrorAction SilentlyContinue
    if($candidate -and $candidate.Name -eq 'java.exe' -and $candidate.CommandLine.Contains("-Dcatalina.base=$serverBase")){
        if($Stop){Stop-Process -Id $fixturePid;Wait-Process -Id $fixturePid -Timeout 5 -ErrorAction SilentlyContinue;Remove-Item -LiteralPath $pidFile;return}
        throw 'The fixture server is already running.'
    }
}
if($Stop){Write-Output 'No matching fixture server found.';return}
if(Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue){throw 'Port occupied.'}
$javaExe=(Get-Command java).Source
$previousJavaHome=$env:JAVA_HOME
Push-Location $projectRoot
try{
    $env:JAVA_HOME=Split-Path -Parent (Split-Path -Parent $javaExe)
    & '.\mvnw.cmd' '-q' '-Padmin-validation' 'test-compile' 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath' '-Dmdep.outputFile=target-admin/test-classpath.txt' '-DincludeScope=test'
    if($LASTEXITCODE -ne 0){throw 'Test fixture compilation failed.'}
}finally{$env:JAVA_HOME=$previousJavaHome;Pop-Location}
foreach($folder in @('conf','logs','temp','work','webapps')){New-Item -ItemType Directory -Path (Join-Path $serverBase $folder) -Force | Out-Null}
$webRoot=Join-Path $serverBase 'webapps\admin-fixture'
$classes=Join-Path $webRoot 'WEB-INF\classes'
$libs=Join-Path $webRoot 'WEB-INF\lib'
New-Item -ItemType Directory -Path $classes,$libs -Force | Out-Null
Copy-Item -Path (Join-Path $projectRoot 'src\main\webapp\*') -Destination $webRoot -Recurse -Force
Copy-Item -Path (Join-Path $projectRoot 'target-admin\classes\*'),(Join-Path $projectRoot 'target-admin\test-classes\*') -Destination $classes -Recurse -Force
$classpath=(Get-Content -LiteralPath (Join-Path $projectRoot 'target-admin\test-classpath.txt') -Raw).Trim()
foreach($jar in $classpath.Split(';')){if($jar.EndsWith('.jar') -and (Split-Path -Leaf $jar) -notmatch '^(javax.servlet-api|javax.servlet.jsp-api|javax.websocket-api)-'){Copy-Item -LiteralPath $jar -Destination $libs -Force}}
$utf8=New-Object System.Text.UTF8Encoding($false)
[IO.File]::WriteAllText((Join-Path $webRoot 'WEB-INF\web.xml'),@'
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee" version="4.0">
<servlet><servlet-name>fixture</servlet-name><servlet-class>com.hankki.app.admin.AdminRenderFixtureServlet</servlet-class><load-on-startup>1</load-on-startup></servlet>
<servlet-mapping><servlet-name>fixture</servlet-name><url-pattern>/admin/*</url-pattern></servlet-mapping>
</web-app>
'@,$utf8)
Copy-Item -LiteralPath (Join-Path $TomcatHome 'conf\web.xml') -Destination (Join-Path $serverBase 'conf\web.xml') -Force
[IO.File]::WriteAllText((Join-Path $serverBase 'conf\context.xml'),'<Context><JarScanner><JarScanFilter tldSkip="*" tldScan="jstl-*.jar" pluggabilitySkip="*"/></JarScanner></Context>',$utf8)
[IO.File]::WriteAllText((Join-Path $serverBase 'conf\server.xml'),"<Server port='-1'><Service name='Fixture'><Connector address='127.0.0.1' port='$Port' protocol='HTTP/1.1' URIEncoding='UTF-8'/><Engine name='Fixture' defaultHost='localhost'><Host name='localhost' appBase='webapps' unpackWARs='false' autoDeploy='false'/></Engine></Service></Server>",$utf8)
$arguments=@('-Dfile.encoding=UTF-8','--add-opens=java.base/java.io=ALL-UNNAMED',"`"-Dcatalina.home=$TomcatHome`"","`"-Dcatalina.base=$serverBase`"",'-cp',"`"$(Join-Path $TomcatHome 'bin\bootstrap.jar');$(Join-Path $TomcatHome 'bin\tomcat-juli.jar')`"",'org.apache.catalina.startup.Bootstrap','start')
$process=Start-Process -FilePath $javaExe -ArgumentList $arguments -WindowStyle Hidden -PassThru -WorkingDirectory $projectRoot -RedirectStandardOutput (Join-Path $serverBase 'logs\stdout.log') -RedirectStandardError (Join-Path $serverBase 'logs\stderr.log')
[IO.File]::WriteAllText($pidFile,[string]$process.Id,$utf8)
Write-Output "Read-only, test-data UI: http://127.0.0.1:$Port/admin-fixture/admin/dashboard"
