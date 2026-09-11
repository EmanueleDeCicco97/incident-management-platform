# Kafka

Main topic: `incident-events`. Dead-letter topic: `incident-events-dlt`.

Events are keyed by `incidentId`, which preserves ordering for the same incident inside one Kafka partition. The payload is a dedicated `IncidentEvent`, not a JPA entity.

Fields include `eventId`, `schemaVersion`, `eventType`, `incidentId`, title, priority, status, actor, timestamp and correlation ID.

Notification Service uses group `notification-service`. Consumer failures are retried with exponential backoff by `DefaultErrorHandler`; exhausted records are published to `incident-events-dlt` by `DeadLetterPublishingRecoverer`.

The delivery model is at-least-once, so consumers must tolerate duplicate delivery and notification adapters should be designed with idempotency in mind.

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
