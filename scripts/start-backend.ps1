# Start backend (requires: docker compose up -d)
# Usage: .\scripts\start-backend.ps1

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\dev-env.ps1"

$backendDir = Join-Path $ProjectRoot "backend"
Set-Location $backendDir

$rootEnvFile = Join-Path $ProjectRoot ".env"
if (Test-Path $rootEnvFile) {
    Get-Content $rootEnvFile | ForEach-Object {
        if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
            $name = $matches[1].Trim()
            $value = $matches[2].Trim()
            [Environment]::SetEnvironmentVariable($name, $value, "Process")
        }
    }
}

$envFile = Join-Path $backendDir ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        if ($_ -match '^\s*([^#][^=]+)=(.*)$') {
            $name = $matches[1].Trim()
            $value = $matches[2].Trim()
            [Environment]::SetEnvironmentVariable($name, $value, "Process")
        }
    }
    Write-Host "Loaded $envFile"
} elseif (-not $env:AI_DASHSCOPE_API_KEY) {
    Write-Warning "AI_DASHSCOPE_API_KEY not set. Create backend\.env from backend\.env.example"
}

Write-Host ""
Write-Host "Starting Spring Boot (profile=dev)..."
mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
