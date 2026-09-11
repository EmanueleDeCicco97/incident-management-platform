package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentPriority;
import jakarta.validation.constraints.NotNull;
public record ChangePriorityRequest(@NotNull IncidentPriority priority) {}
