# Database

PostgreSQL is exclusively owned by `incident-service`. Flyway owns schema evolution; Hibernate is configured with `ddl-auto=validate` so application startup fails when mappings and migrations disagree.

Main tables: `app_user`, `incident`, `incident_comment`, `incident_history`.

`incident.version` is used by JPA `@Version` for optimistic locking. This prevents silent lost updates when two users modify the same incident concurrently.

`assigned_to_id` is nullable. `created_by_id`, comment authors and history actors are foreign keys to `app_user`.

Statuses and priorities are persisted as readable strings instead of enum ordinals.
