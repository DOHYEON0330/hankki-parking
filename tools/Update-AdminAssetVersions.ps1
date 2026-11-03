param([switch]$Check)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path -Parent $PSScriptRoot
$assets=@('/resources/css/admin/admin.css','/resources/css/admin/admin-reference.css','/resources/css/admin/point-management.css','/resources/css/admin/dashboard-metrics.css','/resources/css/admin/admin-account.css','/resources/js/admin/admin.js','/resources/images/admin/logo-mark.svg')
$utf8=New-Object System.Text.UTF8Encoding($false)
$changed=0
foreach($view in Get-ChildItem -LiteralPath (Join-Path $projectRoot 'src\main\webapp\WEB-INF\views\admin') -Recurse -Filter '*.jsp') {
    $source=[IO.File]::ReadAllText($view.FullName)
    $updated=$source
    foreach($asset in $assets) {
        $path=Join-Path $projectRoot ('src\main\webapp'+$asset.Replace('/','\'))
        $version=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.Substring(0,12).ToLowerInvariant()
        $pattern=[Regex]::Escape($asset)+'(?:\?v=[a-f0-9]+)?'
        $updated=[Regex]::Replace($updated,$pattern,($asset+'?v='+$version))
    }
    if($source -ne $updated) {
        $changed++
        if(-not $Check){[IO.File]::WriteAllText($view.FullName,$updated,$utf8)}
    }
}
if($Check -and $changed -gt 0){throw "$changed JSP files have stale asset versions. Run this script without -Check."}
Write-Output "Admin asset version check: $changed stale or updated JSP files."
