# Troubleshooting

## Backend cannot reach PostgreSQL

**SYMPTOM**: Incident Service fails startup with connection refused or authentication errors.  
**CAUSE**: wrong `DB_URL`, credentials, container not healthy, or reused volume with old password.  
**DIAGNOSIS**: `docker compose ps`; `docker compose logs postgres incident-service`; inspect `.env`.  
**SOLUTION**: correct variables. For disposable local data, `docker compose down -v` and restart.

## Kafka broker unreachable

**SYMPTOM**: producer/consumer logs repeated bootstrap connection failures.  
**CAUSE**: wrong listener/hostname or Kafka still starting.  
**DIAGNOSIS**: `docker compose logs kafka`; run Kafka topics CLI in the broker container.  
**SOLUTION**: inside Docker use `kafka:9092`; from the host use `localhost:29092`.

## Consumer does not process events

**SYMPTOM**: Incident Service publishes but Notification Service has no log.  
**CAUSE**: consumer group offsets, deserialization failure, wrong topic, or consumer down.  
**DIAGNOSIS**: inspect notification logs and `incident-events-dlt`; list consumer groups.  
**SOLUTION**: fix payload/config, restart consumer, or reset offsets only in a disposable local development environment.

## JWT expired or invalid

**SYMPTOM**: API returns HTTP 401.  
**CAUSE**: expired token, changed JWT secret, malformed Bearer header.  
**DIAGNOSIS**: log in again; never print the token in application logs.  
**SOLUTION**: obtain a new JWT. Keep a stable secret while a local stack is running.

## Docker port already occupied

**SYMPTOM**: bind error for 4200, 8080, 8081, 5432 or 29092.  
**CAUSE**: another application/container uses the host port.  
**DIAGNOSIS**: `docker ps`; on Windows `Get-NetTCPConnection -LocalPort 8080`.  
**SOLUTION**: stop the conflicting process or change only the host-side Compose mapping.

## Flyway migration failed

**SYMPTOM**: startup stops in Flyway validation/migration.  
**CAUSE**: edited an already-applied migration, incompatible schema, or failed SQL.  
**DIAGNOSIS**: inspect Incident Service logs and `flyway_schema_history`.  
**SOLUTION**: do not rewrite applied migrations; create a new versioned migration. Reset the DB only for disposable local data.

## Angular returns 502 for /api

**SYMPTOM**: UI loads but API calls fail with 502.  
**CAUSE**: Nginx cannot resolve/reach Incident Service or backend is unhealthy.  
**DIAGNOSIS**: `docker compose ps` and frontend/backend logs.  
**SOLUTION**: verify both containers share `incident-network` and backend health is UP.
