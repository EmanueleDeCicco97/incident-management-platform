package com.emanuele.incidentmanagement.incidentservice.auth.dto;
import jakarta.validation.constraints.NotBlank;
public record LoginRequest(@NotBlank String usernameOrEmail, @NotBlank String password) {}
