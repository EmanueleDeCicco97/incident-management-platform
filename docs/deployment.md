# Deployment

## Docker Compose

The local stack contains Angular/Nginx, Incident Service, Notification Service, PostgreSQL and a single Kafka KRaft broker on the dedicated `incident-network`.

Angular calls relative `/api` URLs. Nginx resolves `incident-service` through Docker DNS and proxies browser requests. The browser therefore never needs to resolve an internal container hostname.

## Kubernetes

Stateless workloads (`frontend`, `incident-service`, `notification-service`) use Deployments. PostgreSQL and Kafka use StatefulSets with PVCs. Configuration is split between ConfigMap and Secret. Incident Service probes use Spring Boot Actuator liveness/readiness endpoints.

The included manifests define a self-hosted reference deployment for local and development clusters. Production environments should add high availability, backups, replication, controlled upgrades, stronger secret management and preferably managed/operator-based PostgreSQL and Kafka.
