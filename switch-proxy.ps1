# Proxy Configuration Switcher
# This script helps you quickly switch between proxy and non-proxy modes

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("enable", "disable")]
    [string]$Mode
)

$envFile = "..\..\..env"

if (-not (Test-Path $envFile)) {
    Write-Error ".env file not found at $envFile"
    exit 1
}

$content = Get-Content $envFile

if ($Mode -eq "enable") {
    Write-Host "Enabling proxy configuration..." -ForegroundColor Green
    
    $newContent = $content | ForEach-Object {
        if ($_ -match "^#\s*HTTP_PROXY_HOST=") {
            $_ -replace "^#\s*", ""
        } elseif ($_ -match "^#\s*HTTP_PROXY_PORT=") {
            $_ -replace "^#\s*", ""
        } elseif ($_ -match "^#\s*HTTP_NON_PROXY_HOSTS=") {
            $_ -replace "^#\s*", ""
        } else {
            $_
        }
    }
    
    $newContent | Set-Content $envFile
    Write-Host "✓ Proxy enabled: 10.50.225.222:3128" -ForegroundColor Green
    Write-Host "  Restart the application for changes to take effect" -ForegroundColor Yellow
    
} elseif ($Mode -eq "disable") {
    Write-Host "Disabling proxy configuration..." -ForegroundColor Green
    
    $newContent = $content | ForEach-Object {
        if ($_ -match "^HTTP_PROXY_HOST=" -and $_ -notmatch "^HTTP_PROXY_HOST=\s*$") {
            "# $_"
        } elseif ($_ -match "^HTTP_PROXY_PORT=" -and $_ -notmatch "^HTTP_PROXY_PORT=\s*$") {
            "# $_"
        } elseif ($_ -match "^HTTP_NON_PROXY_HOSTS=") {
            "# $_"
        } else {
            $_
        }
    }
    
    $newContent | Set-Content $envFile
    Write-Host "✓ Proxy disabled" -ForegroundColor Green
    Write-Host "  Restart the application for changes to take effect" -ForegroundColor Yellow
}

Write-Host "`nCurrent .env proxy settings:" -ForegroundColor Cyan
Get-Content $envFile | Select-String "HTTP_PROXY"
