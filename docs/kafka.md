# Kafka

Main topic: `incident-events`. Dead-letter topic: `incident-events-dlt`.

Events are keyed by `incidentId`, which preserves ordering for the same incident inside one Kafka partition. The payload is a dedicated `IncidentEvent`, not a JPA entity.

Fields include `eventId`, `schemaVersion`, `eventType`, `incidentId`, title, priority, status, actor, timestamp and correlation ID.

Notification Service uses group `notification-service`. On `INCIDENT_CREATED`, it sends an opening email to the deduplicated addresses in the configured `ADMIN` and `OPERATOR` lists. Other incident events go to the configured `ADMIN`, `OPERATOR` and `VIEWER` lists. SMTP or message-processing failures are retried with exponential backoff by `DefaultErrorHandler`; exhausted records are published to `incident-events-dlt` by `DeadLetterPublishingRecoverer`.

The delivery model is at-least-once, so duplicate emails are possible if a delivery succeeds but Kafka does not commit the offset. Email sending is not exactly-once.

## Email configuration

Configure `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS_ENABLE` and `MAIL_FROM` for the SMTP provider. Set `NOTIFICATION_RECIPIENTS_ADMIN`, `NOTIFICATION_RECIPIENTS_OPERATOR` and `NOTIFICATION_RECIPIENTS_VIEWER` to comma- or semicolon-separated email addresses. At least one recipient address is required; invalid role names or addresses prevent the service from starting.

Docker Compose starts Mailpit for local development. Emails are captured at `http://localhost:8025` and are not delivered to external mailboxes. The default role recipients use the reserved `.test` domain.

The email includes the event type, incident ID and title, priority, status, actor, timestamp and correlation ID when present. Notification events are emitted after the incident transaction commits, including creation, update, deletion, assignment, status/priority/resolution changes, comments, closure/reopening and SLA violations.

## Failure handling

Retry and DLT handling apply to processing failures, such as exceptions raised by a notification adapter or malformed/non-processable records. Failures are diagnosed through consumer logs, correlation IDs and the dead-letter topic.


## Kafka UI

The Docker Compose environment includes Kafbat UI for local Kafka inspection. It is available at `http://localhost:8082` and connects to the broker through the Docker network using `kafka:9092`.

Use it to inspect:

- `incident-events` and `incident-events-dlt`;
- message payloads, keys, partitions and offsets;
- the `notification-service` consumer group and consumer lag;
- broker and topic metadata.

This component is intended as a development/diagnostic tool and is not part of the business flow itself.
