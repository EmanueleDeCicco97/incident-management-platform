package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import com.emanuele.incidentmanagement.incidentservice.incident.model.IncidentPriority;
import jakarta.validation.constraints.*;
public record IncidentCreateRequest(
    @NotBlank @Size(max=180) String title,
    @NotBlank @Size(max=10000) String description,
    @NotNull IncidentPriority priority,
    @NotBlank @Size(max=80) String category) {}
