$ErrorActionPreference = 'Stop'

# Let Compose parse .env (including quotes and interpolation) instead of duplicating its parser.
$configurationJson = & docker compose --project-directory $PSScriptRoot -f (Join-Path $PSScriptRoot 'compose.yaml') config --format json
if ($LASTEXITCODE -ne 0) {
    throw 'Could not resolve the Compose configuration. Check Docker Compose and the module .env file.'
}
$configuration = ($configurationJson -join "`n") | ConvertFrom-Json
$mysql = $configuration.services.mysql
$portBindings = @($mysql.ports | Where-Object { $_.target -eq 3306 })
if ($portBindings.Count -ne 1 -or [string]$portBindings[0].published -notmatch '^\d+$' -or
        [int]$portBindings[0].published -lt 1 -or [int]$portBindings[0].published -gt 65535) {
    throw 'Expected one fixed published MySQL port between 1 and 65535.'
}
if ([string]::IsNullOrWhiteSpace($mysql.environment.MYSQL_DATABASE) -or
        [string]::IsNullOrWhiteSpace($mysql.environment.MYSQL_USER) -or
        [string]::IsNullOrWhiteSpace($mysql.environment.MYSQL_PASSWORD)) {
    throw 'The resolved Compose configuration must contain a database, user, and application password.'
}

# Compose serializes literal dollar signs as $$ so its output can be parsed as Compose input again.
$database = [Uri]::EscapeDataString($mysql.environment.MYSQL_DATABASE.Replace('$$', '$'))
$port = $portBindings[0].published
$env:JDBC_USER = $mysql.environment.MYSQL_USER.Replace('$$', '$')
$env:JDBC_PASSWORD = $mysql.environment.MYSQL_PASSWORD.Replace('$$', '$')
$env:JDBC_URL = "jdbc:mysql://localhost:$port/${database}?sslMode=DISABLED&allowPublicKeyRetrieval=true"
Write-Output 'JDBC variables loaded into this PowerShell process. Connection details were not printed.'
