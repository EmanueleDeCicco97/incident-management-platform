package com.emanuele.incidentmanagement.notificationservice.kafka;
import java.time.Instant;
import java.util.UUID;
public record IncidentEvent(UUID eventId,int schemaVersion,String eventType,Long incidentId,String incidentTitle,String priority,String status,String user,Instant timestamp,String correlationId) {}
