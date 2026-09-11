package com.emanuele.incidentmanagement.incidentservice.incident.dto;
import java.time.Instant;
public record CommentResponse(Long id, UserSummary author, String content, Instant createdAt) {}
