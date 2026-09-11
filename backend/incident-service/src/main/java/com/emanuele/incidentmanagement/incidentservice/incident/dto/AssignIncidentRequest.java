package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import jakarta.validation.constraints.NotNull;
public record AssignIncidentRequest(@NotNull Long userId) {}
