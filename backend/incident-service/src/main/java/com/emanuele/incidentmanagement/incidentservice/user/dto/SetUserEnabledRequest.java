package com.emanuele.incidentmanagement.incidentservice.user.dto;
import jakarta.validation.constraints.NotNull;
public record SetUserEnabledRequest(@NotNull Boolean enabled) {}
