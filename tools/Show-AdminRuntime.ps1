param([switch]$Follow)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $projectRoot
$Host.UI.RawUI.WindowTitle=$(if($Follow){'Hankki - Tomcat 9 live logs (8095 / 8096)'}else{'Hankki - Maven, Git and runtime status'})
Write-Host "Project: $projectRoot" -ForegroundColor Cyan
Write-Host ('Branch: '+(git branch --show-current))
Write-Host ('Commit: '+(git rev-parse --short HEAD))
& java -version 2>&1 | ForEach-Object {Write-Host $_}
$reports=@(Get-ChildItem -Path 'target-admin/surefire-reports/TEST-*.xml' -ErrorAction SilentlyContinue | ForEach-Object {[xml](Get-Content -LiteralPath $_.FullName -Raw)})
if($reports.Count) {
    Write-Host ('Last Maven test run: tests={0}, failures={1}, errors={2}' -f
        ($reports.testsuite.tests|Measure-Object -Sum).Sum,($reports.testsuite.failures|Measure-Object -Sum).Sum,($reports.testsuite.errors|Measure-Object -Sum).Sum)
}
Write-Host 'Application: http://127.0.0.1:8095/hankki/index'
Write-Host 'Admin: http://127.0.0.1:8095/hankki/admin/dashboard (closed until login contracts are configured)'
Write-Host 'Read-only TEST DATA: http://127.0.0.1:8096/admin-fixture/admin/dashboard'
if(-not $Follow){git status --short; return}
Write-Host 'Live logs below. Ctrl+C stops this viewer; Tomcat keeps running.' -ForegroundColor Yellow
$positions=@{}
while($true) {
    foreach($server in @('tomcat','fixture-tomcat')) {
        foreach($name in @('stdout.log','stderr.log')) {
            $file=Join-Path $projectRoot "target-admin/$server/logs/$name"
            if(-not(Test-Path -LiteralPath $file)){continue}
            $lines=@(Get-Content -LiteralPath $file -ErrorAction SilentlyContinue)
            $start=if($positions.ContainsKey($file) -and $positions[$file] -le $lines.Count){$positions[$file]}else{[Math]::Max(0,$lines.Count-20)}
            for($index=$start;$index -lt $lines.Count;$index++) {
                $line=$lines[$index]
                if($line -match '(?i)(password|passwd|secret|credential|jdbc:|jdbcUrl|username\s*[=:])'){$line='[Database configuration detail hidden]'}
                Write-Host "[$server/$name] $line"
            }
            $positions[$file]=$lines.Count
        }
    }
    Start-Sleep -Seconds 1
}
