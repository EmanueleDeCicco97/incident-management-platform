package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentStatus;
import jakarta.validation.constraints.NotNull;
public record ChangeStatusRequest(@NotNull IncidentStatus status) {}
