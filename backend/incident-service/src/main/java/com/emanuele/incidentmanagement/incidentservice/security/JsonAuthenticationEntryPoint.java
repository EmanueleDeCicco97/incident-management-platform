package com.emanuele.incidentmanagement.incidentservice.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;

@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(json(401, "Unauthorized", "Authentication is required", request.getRequestURI()));
    }

    private String json(int status, String error, String message, String path) {
        return "{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
            + ",\"error\":\"" + escape(error) + "\",\"message\":\"" + escape(message)
            + "\",\"path\":\"" + escape(path) + "\",\"correlationId\":\"" + escape(MDC.get("correlationId")) + "\"}";
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
