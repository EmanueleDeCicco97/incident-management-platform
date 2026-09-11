package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import jakarta.validation.constraints.*;
public record ResolutionRequest(@NotBlank @Size(max=10000) String resolution) {}
