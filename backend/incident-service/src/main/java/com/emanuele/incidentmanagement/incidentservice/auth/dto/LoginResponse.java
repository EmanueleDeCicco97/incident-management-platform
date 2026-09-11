package com.emanuele.incidentmanagement.incidentservice.auth.dto;
import com.emanuele.incidentmanagement.incidentservice.user.dto.UserResponse;
public record LoginResponse(String token, String tokenType, long expiresInSeconds, UserResponse user) {}
