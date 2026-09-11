# Architecture

## Goals

The platform follows a small, explicit service architecture focused on incident lifecycle management, data consistency, observability and asynchronous integration. The Incident Service owns the domain and PostgreSQL. Notification Service reacts asynchronously to domain events and has no direct database or HTTP dependency on Incident Service.

```mermaid
flowchart LR
  Browser -->|HTTP| Nginx[Angular / Nginx]
  Nginx -->|/api| Incident[Incident Service]
  Incident -->|JPA| DB[(PostgreSQL)]
  Incident -->|IncidentEvent| Kafka[(Kafka)]
  Kafka --> Notification[Notification Service]
  Kafka --> DLT[incident-events-dlt]
```

## Request flow

`HTTP -> correlation filter -> JWT authentication -> controller -> validation -> service -> repository -> Hibernate -> PostgreSQL`.

Controllers translate HTTP concerns. Services own business rules and transactions. Repositories own data access. JPA entities never cross the API boundary.

## Consistency trade-off

Events are registered for publication after a successful database commit. This avoids publishing an event for a rolled-back transaction, but does not make the DB commit and Kafka send atomic. A future evolution is the Transactional Outbox Pattern.

## Scalability note

The scheduled SLA checker currently assumes a single active scheduler instance. With multiple Incident Service replicas, a distributed lock or a dedicated scheduler would be required to avoid duplicate scheduled work. Kafka events themselves should remain safe under at-least-once delivery.
