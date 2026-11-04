# Keeps the Oracle URL, account and password for the local tools.
# Stored outside the repository. Windows DPAPI ties the password to this Windows account on this PC.
$script:AdminDbConfigFile = Join-Path $env:LOCALAPPDATA 'Hankki\admin-db.clixml'
$script:AdminDbLoadedFromFile = $false

function Set-AdminDbEnvironment {
    if (Test-Path -LiteralPath $script:AdminDbConfigFile) {
        $saved = Import-Clixml -LiteralPath $script:AdminDbConfigFile
        $env:HANKKI_DB_URL = $saved.Url
        $env:HANKKI_DB_USERNAME = $saved.User
        $env:HANKKI_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $saved.Password).Password
        $script:AdminDbLoadedFromFile = $true
        Write-Host 'Using saved Oracle settings.'
        return
    }
    $env:HANKKI_DB_URL = Read-Host 'Oracle JDBC URL'
    $env:HANKKI_DB_USERNAME = Read-Host 'Oracle account'
    $secret = Read-Host 'Oracle password' -AsSecureString
    try { $env:HANKKI_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password }
    finally { Remove-Variable secret }
}

# Call only after a successful Oracle connection, so a typo is never kept.
function Save-AdminDbEnvironment {
    if ($script:AdminDbLoadedFromFile) { return }
    $folder = Split-Path -Parent $script:AdminDbConfigFile
    New-Item -ItemType Directory -Path $folder -Force | Out-Null
    [PSCustomObject]@{
        Url = $env:HANKKI_DB_URL
        User = $env:HANKKI_DB_USERNAME
        Password = ConvertTo-SecureString $env:HANKKI_DB_PASSWORD -AsPlainText -Force
    } | Export-Clixml -LiteralPath $script:AdminDbConfigFile
    Write-Host 'Oracle settings saved for next time.'
}

# Saved values that stop working are removed, so the next run asks again.
function Clear-AdminDbConfig {
    if (Test-Path -LiteralPath $script:AdminDbConfigFile) {
        Remove-Item -LiteralPath $script:AdminDbConfigFile -Force
        Write-Host 'Saved Oracle settings removed. The next run will ask again.'
    }
}
