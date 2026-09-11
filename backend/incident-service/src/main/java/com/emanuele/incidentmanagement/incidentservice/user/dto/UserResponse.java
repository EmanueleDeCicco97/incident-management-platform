package com.emanuele.incidentmanagement.incidentservice.user.dto;
import com.emanuele.incidentmanagement.incidentservice.user.model.UserRole;
import java.time.Instant;
public record UserResponse(Long id, String username, String email, String firstName, String lastName, UserRole role, boolean enabled, Instant createdAt, Instant updatedAt) {}
