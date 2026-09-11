package com.emanuele.incidentmanagement.incidentservice.user.dto;
import com.emanuele.incidentmanagement.incidentservice.user.model.UserRole;
import jakarta.validation.constraints.*;
public record CreateUserRequest(
    @NotBlank @Size(min=3,max=80) String username,
    @NotBlank @Email @Size(max=160) String email,
    @NotBlank @Size(min=8,max=100) String password,
    @NotBlank @Size(max=80) String firstName,
    @NotBlank @Size(max=80) String lastName,
    @NotNull UserRole role) {}
