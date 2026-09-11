package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import jakarta.validation.constraints.*;
public record IncidentUpdateRequest(
    @NotBlank @Size(max=180) String title,
    @NotBlank @Size(max=10000) String description,
    @NotBlank @Size(max=80) String category) {}
