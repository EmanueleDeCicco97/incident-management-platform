package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import com.emanuele.incidentmanagement.incidentservice.incident.model.*;
import java.time.Instant;
public record IncidentResponse(Long id, String title, String description, IncidentStatus status, IncidentPriority priority,
    String category, UserSummary assignedTo, UserSummary createdBy, Instant createdAt, Instant updatedAt, Instant assignedAt,
    Instant resolvedAt, Instant closedAt, Instant slaDeadline, boolean slaViolated, String resolution, long version) {}
