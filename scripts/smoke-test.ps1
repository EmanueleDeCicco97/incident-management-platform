param(
    [string]$AdminPassword = $env:BOOTSTRAP_ADMIN_PASSWORD
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($AdminPassword)) {
    $envFile = Join-Path $PSScriptRoot "..\.env"
    if (Test-Path $envFile) {
        $line = Get-Content $envFile | Where-Object { $_ -match '^BOOTSTRAP_ADMIN_PASSWORD=' } | Select-Object -First 1
        if ($line) {
            $AdminPassword = $line.Substring($line.IndexOf('=') + 1)
        }
    }
}

if ([string]::IsNullOrWhiteSpace($AdminPassword)) {
    throw "BOOTSTRAP_ADMIN_PASSWORD is not configured. Pass -AdminPassword or configure it in .env."
}

$loginBody = @{ usernameOrEmail = "admin"; password = $AdminPassword } | ConvertTo-Json
$login = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/login" -ContentType "application/json" -Body $loginBody
$headers = @{ Authorization = "Bearer $($login.token)"; "X-Correlation-ID" = "smoke-$([guid]::NewGuid())" }
$incidentBody = @{ title = "Smoke test incident"; description = "Created by scripts/smoke-test.ps1"; priority = "HIGH"; category = "APPLICATION" } | ConvertTo-Json
$incident = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/incidents" -Headers $headers -ContentType "application/json" -Body $incidentBody
$loaded = Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/incidents/$($incident.id)" -Headers $headers
Write-Host "Smoke test OK. Incident #$($loaded.id): $($loaded.title)"
