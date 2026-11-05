param([string]$TomcatHome='C:\dev\apache-tomcat-9.0.122',[string]$AntHome)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path -Parent $PSScriptRoot
Push-Location $projectRoot
try {
    if (-not $AntHome) {
        $ant = Get-ChildItem -Path 'C:\dev\sts-3.9.18.RELEASE\plugins\org.apache.ant_*\lib\ant.jar' -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $ant) { throw 'Specify -AntHome with lib/ant.jar and lib/ant-launcher.jar.' }
        $AntHome = Split-Path -Parent $ant.DirectoryName
    }
    $output = Join-Path $projectRoot ('target-admin\jspc-' + [DateTime]::UtcNow.Ticks)
    New-Item -ItemType Directory -Path $output -Force | Out-Null
    $classpath="$TomcatHome\lib\*;$TomcatHome\bin\tomcat-juli.jar;target-admin\app-1.0.0-SNAPSHOT\WEB-INF\lib\*;target-admin\classes;$AntHome\lib\ant.jar;$AntHome\lib\ant-launcher.jar"
    & (Get-Command java).Source '-Dfile.encoding=UTF-8' '-cp' $classpath 'org.apache.jasper.JspC' '-uriroot' 'src\main\webapp' '-d' $output '-compile'
    if ($LASTEXITCODE -ne 0) { throw 'JSP compilation failed.' }
    Write-Output ('Compiled JSP classes: ' + @(Get-ChildItem -LiteralPath $output -Recurse -Filter '*.class').Count)
} finally { Pop-Location }
