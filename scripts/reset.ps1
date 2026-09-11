$ErrorActionPreference = "Stop"
Write-Warning "This removes PostgreSQL and Kafka local volumes."
docker compose down -v
