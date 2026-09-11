# Docker

The root `docker-compose.yml` orchestrates the complete local environment. Individual Dockerfiles stay next to the components they build so each build context is easy to understand.

Services communicate through the dedicated `incident-network`. Browser traffic reaches Angular/Nginx on port 4200; Nginx proxies relative `/api` requests to `incident-service:8080`.
