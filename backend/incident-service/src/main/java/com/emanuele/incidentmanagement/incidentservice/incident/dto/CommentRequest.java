package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import jakarta.validation.constraints.*;
public record CommentRequest(@NotBlank @Size(max=5000) String content) {}
