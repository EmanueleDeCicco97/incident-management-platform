package com.emanuele.incidentmanagement.incidentservice.kafka;
import com.emanuele.incidentmanagement.incidentservice.incident.model.*;
import java.time.Instant;
import java.util.UUID;
public record IncidentEvent(UUID eventId, int schemaVersion, String eventType, Long incidentId, String incidentTitle,
    IncidentPriority priority, IncidentStatus status, String user, Instant timestamp, String correlationId) {}
