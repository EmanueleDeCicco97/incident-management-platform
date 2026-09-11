package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import java.time.Instant;
public record HistoryResponse(Long id, String action, String oldValue, String newValue, UserSummary performedBy, Instant timestamp) {}
