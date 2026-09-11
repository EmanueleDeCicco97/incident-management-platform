package com.emanuele.incidentmanagement.incidentservice.user.dto;
import com.emanuele.incidentmanagement.incidentservice.user.model.UserRole;
import jakarta.validation.constraints.NotNull;
public record ChangeRoleRequest(@NotNull UserRole role) {}
