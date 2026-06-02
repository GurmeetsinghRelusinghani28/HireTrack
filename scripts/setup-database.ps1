# HireTrack — create MySQL database and tables (Windows)
param(
    [string]$MysqlUser = "root"
)

$schema = Join-Path $PSScriptRoot "..\src\main\resources\schema.sql"
if (-not (Test-Path $schema)) {
    Write-Error "schema.sql not found at $schema"
    exit 1
}

Write-Host "HireTrack database setup"
Write-Host "You will be prompted for MySQL password (user: $MysqlUser)"
Write-Host ""

& mysql -u $MysqlUser -p -e "source $($schema -replace '\\','/')"

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "Done. Next steps:"
    Write-Host "  1. Edit src\main\resources\config.properties — set db.password"
    Write-Host "  2. mvn compile"
    Write-Host "  3. mvn exec:java `"-Dexec.mainClass=com.hiretrack.api.ApiServer`""
    Write-Host "  4. Open http://localhost:8080/"
}
