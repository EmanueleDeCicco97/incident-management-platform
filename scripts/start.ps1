$ErrorActionPreference = "Stop"
if (-not (Test-Path .env)) { Copy-Item .env.example .env; Write-Host "Created .env from .env.example" }
docker compose up --build -d
docker compose ps
Write-Host "Frontend: http://localhost:4200"
Write-Host "Swagger: http://localhost:8080/swagger-ui.html"
Write-Host "Kafka UI: http://localhost:8082"
